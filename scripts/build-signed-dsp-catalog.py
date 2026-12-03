#!/usr/bin/env python3
"""Build a static catalog of signed-in-app Nitro DSP from a local 6.1.10 manifest."""

import argparse
import hashlib
import json
import re
import subprocess
import tempfile
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
SYMBOL_FIELDS = {
    'mono_ctor', 'mono_dtor', 'ctor', 'dtor', 'start', 'stop', 'mono_sizeof',
    'sizeof', 'process', 'reset', 'init_value_outports', 'static_init', 'static_deinit',
}
REQUIRED_FIELDS = {'ctor', 'dtor', 'sizeof', 'process'}
UNAVAILABLE_NITRO_HELPERS = {'_nitro_cpp_atan_f64'}
NAME = r'[-A-Za-z$._][-A-Za-z$._0-9]*'
FUNCTION = re.compile(r'^define\s+[^@\n]+@(' + NAME + r')\(', re.MULTILINE)
GLOBAL = re.compile(r'^@(' + NAME + r')\s*=', re.MULTILINE)
TOKEN = re.compile(r';[^\n]*|"[^"\\]*(?:\\.[^"\\]*)*"|@(' + NAME + r')')


def load_catalog(manifest):
    payload = json.loads(manifest.read_text())
    if not isinstance(payload, dict) or type(payload.get('schema')) is not int or payload['schema'] != 1:
        raise ValueError('Expected catalog schema 1')
    if payload.get('bitwig_version') != '6.1.10':
        raise ValueError('Catalog must specify Bitwig version 6.1.10')
    if not isinstance(payload.get('entries'), list) or not payload['entries']:
        raise ValueError('Catalog must contain at least one entry')

    entries = {}
    for entry in payload['entries']:
        if not isinstance(entry, dict):
            raise ValueError('Catalog entries must be objects')
        digest, filename, symbols = (entry.get(field) for field in ('ir_sha256', 'ir_file', 'symbols'))
        if not isinstance(digest, str) or re.fullmatch(r'[0-9a-fA-F]{64}', digest) is None:
            raise ValueError('Each entry needs a 64-digit ir_sha256')
        digest = digest.lower()
        if not isinstance(filename, str) or not filename:
            raise ValueError(f'{digest}: expected ir_file')
        if not isinstance(symbols, dict) or not REQUIRED_FIELDS <= symbols.keys() <= SYMBOL_FIELDS:
            raise ValueError(f'{filename}: expected supported symbols including {", ".join(sorted(REQUIRED_FIELDS))}')
        raw = (manifest.parent / filename).read_bytes()
        if hashlib.sha256(raw).hexdigest() != digest:
            raise ValueError(f'{filename}: IR SHA-256 mismatch (expected {digest})')
        ir = raw.decode('utf-8')
        functions = set(FUNCTION.findall(ir))
        for field, name in symbols.items():
            if not isinstance(name, str) or name not in functions or name.startswith('llvm.'):
                raise ValueError(f'{filename}: {field} must name a defined IR function')

        if digest in entries:
            if entries[digest][2] != symbols:
                raise ValueError(f'{filename}: conflicting symbols for duplicate digest {digest}')
            continue
        entries[digest] = (filename, ir, symbols)
    return sorted(entries.items())


def namespace_ir(digest, ir, symbols):
    definitions = set(FUNCTION.findall(ir)) | set(GLOBAL.findall(ir))
    exported = set(symbols.values())
    renamed = {
        name: f'bw_dsp_{digest}_{index}'
        for index, name in enumerate(sorted(definitions))
        if not name.startswith('llvm.')
    }

    def replace(token):
        name = token.group(1)
        if name in renamed:
            return '@' + renamed[name]
        return token.group()

    # Namespace unlisted helpers too. Preserve LLVM's reserved names, which
    # have special behavior such as registering module constructors.
    return TOKEN.sub(replace, ir), {name: renamed[name] for name in exported}


def catalog_source(entries):
    lines = [
        '#include "SignedDspCatalog.h"',
        '#include <CommonCrypto/CommonDigest.h>',
        '#include <stdint.h>',
        '#include <stdlib.h>',
        '#include <string.h>',
        '',
        'typedef struct {',
        '    unsigned char digest[CC_SHA256_DIGEST_LENGTH];',
        '    BWSignedDspSymbols symbols;',
        '} CatalogEntry;',
        '',
    ]
    for _, symbols in entries:
        lines.extend(f'extern void {name}(void);' for name in sorted(set(symbols.values())))
    lines.append('static const CatalogEntry catalog[] = {')
    for digest, symbols in entries:
        byte_list = ', '.join(f'0x{byte:02x}' for byte in bytes.fromhex(digest))
        lines.extend(['    {', f'        .digest = {{{byte_list}}},', '        .symbols = {'])
        for field, symbol in sorted(symbols.items()):
            member = 'sizeof_' if field == 'sizeof' else field
            lines.append(f'            .{member} = {symbol},')
        lines.extend(['        },', '    },'])
    lines.extend([
        '};',
        '',
        'static int compare_digest(const void *digest, const void *entry) {',
        '    return memcmp(digest, ((const CatalogEntry *)entry)->digest, CC_SHA256_DIGEST_LENGTH);',
        '}',
        '',
        'const BWSignedDspSymbols *BWSignedDspLookup(const void *ir, size_t ir_size) {',
        '    if (ir == NULL || ir_size > UINT32_MAX)',
        '        return NULL;',
        '    unsigned char digest[CC_SHA256_DIGEST_LENGTH];',
        '    CC_SHA256(ir, (CC_LONG)ir_size, digest);',
        '    const CatalogEntry *entry = bsearch(digest, catalog, sizeof(catalog) / sizeof(catalog[0]),',
        '                                        sizeof(catalog[0]), compare_digest);',
        '    return entry == NULL ? NULL : &entry->symbols;',
        '}',
        '',
    ])
    return '\n'.join(lines)


def run(command, description):
    result = subprocess.run(command, capture_output=True, text=True)
    if result.returncode:
        raise ValueError(f'{description}:\n{result.stderr.strip()}')


def build_catalog(manifest, output, sdk, target, *, omit_unavailable_nitro=False):
    entries = load_catalog(manifest)
    clang = ['xcrun', '--sdk', sdk, 'clang', '-target', target]
    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=output.parent, prefix='.dsp-catalog-') as scratch:
        work = Path(scratch)
        descriptors = []
        objects = []
        for index, (digest, (filename, ir, symbols)) in enumerate(entries):
            namespaced, renamed = namespace_ir(digest, ir, symbols)
            source = work / f'entry-{index}.ll'
            obj = source.with_suffix('.o')
            source.write_text(namespaced)
            run(clang + ['-c', '-O2', '-Wno-override-module', str(source), '-o', str(obj)],
                f'{filename}: IR compilation failed')
            if omit_unavailable_nitro:
                imports = subprocess.check_output(
                    ['xcrun', '--sdk', sdk, 'nm', '-uj', str(obj)], text=True,
                )
                missing = UNAVAILABLE_NITRO_HELPERS.intersection(imports.splitlines())
                if missing:
                    print(f"Skipping {symbols['process']} ({digest[:12]}): {', '.join(sorted(missing))}")
                    continue
            descriptors.append((digest, {field: renamed[name] for field, name in symbols.items()}))
            objects.append(str(obj))

        if not descriptors:
            raise ValueError('No DSP entries can be linked with the target dependencies')
        index_source = work / 'catalog.c'
        index_object = index_source.with_suffix('.o')
        index_source.write_text(catalog_source(descriptors))
        run(clang + ['-c', '-O2', '-Wall', '-Wextra', '-Werror', '-I', str(ROOT / 'native'),
                     str(index_source), '-o', str(index_object)], 'Catalog compilation failed')
        objects.insert(0, str(index_object))
        engine_helpers = work / 'SignedDspEngineHelpers.o'
        run(clang + ['-c', '-O2', str(ROOT / 'native/SignedDspEngineHelpers.c'), '-o', str(engine_helpers)],
            'Catalog engine helper compilation failed')
        run(clang + ['-dynamiclib', '-Wl,-undefined,error', *objects, str(engine_helpers),
                     '-o', str(work / 'link-check.dylib')],
            'Catalog link check failed (every DSP dependency must resolve at build time)')
        archive = work / 'catalog.a'
        run(['xcrun', '--sdk', sdk, 'libtool', '-static', '-o', str(archive), *objects],
            'Could not archive catalog')
        archive.replace(output)
    print(f'Built {len(descriptors)} DSP entries in {output}')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('manifest', type=Path)
    parser.add_argument('output_archive', type=Path)
    parser.add_argument('--sdk', default='iphoneos')
    parser.add_argument('--target', default='arm64-apple-ios17.0')
    parser.add_argument('--omit-unavailable-nitro', action='store_true',
                        help='Skip entries that require unavailable Nitro helpers')
    args = parser.parse_args()
    try:
        build_catalog(args.manifest, args.output_archive, args.sdk, args.target,
                      omit_unavailable_nitro=args.omit_unavailable_nitro)
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
        parser.exit(1, f'{error}\n')


if __name__ == '__main__':
    main()
