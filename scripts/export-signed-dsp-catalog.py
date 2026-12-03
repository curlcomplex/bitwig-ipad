#!/usr/bin/env python3
"""Extract exact local Bitwig 6.1.10 cache IR and callback names for signed DSP."""

import argparse
import hashlib
import json
import re
import struct
from pathlib import Path

CACHE_VERSION = '6.1.10 - cbeae014e98837276fda94e175f5c63e66770d79'
CACHE_SCHEMA = 2427
FIELDS = (
    'mono_ctor', 'mono_dtor', 'ctor', 'dtor', 'start', 'stop', 'mono_sizeof',
    'sizeof', 'process', 'reset', 'init_value_outports',
)
CACHE_KEY = re.compile(r'[0-9A-F]{64}')
SYMBOL = re.compile(rb'[-A-Za-z$._][-A-Za-z$._0-9]*')
DEFINITION = re.compile(rb'^define [^@\n]+@(' + SYMBOL.pattern + rb')\(', re.MULTILINE)
REQUIRED_FIELDS = {'ctor', 'dtor', 'sizeof', 'process'}


def decode_entry(path):
    raw = path.read_bytes()
    if len(raw) < 4 or struct.unpack_from('>I', raw)[0] != CACHE_SCHEMA:
        raise ValueError(f'{path}: unexpected compiler cache schema')
    values = []
    offset = 4
    for _ in range(2 + len(FIELDS)):
        if len(raw) - offset < 4:
            raise ValueError(f'{path}: truncated cache field length')
        count = struct.unpack_from('>I', raw, offset)[0]
        offset += 4
        if count > len(raw) - offset:
            raise ValueError(f'{path}: truncated cache field contents')
        values.append(raw[offset:offset + count])
        offset += count

    key, ir, *callbacks = values
    if key != path.name.encode('ascii') or not ir.startswith(b'source_filename'):
        raise ValueError(f'{path}: invalid cache identity or IR')
    ir.decode('utf-8')
    defined = set(DEFINITION.findall(ir))
    symbols = {}
    for field, value in zip(FIELDS, callbacks, strict=True):
        if value:
            if not SYMBOL.fullmatch(value):
                raise ValueError(f'{path}: invalid {field} symbol')
            if value in defined:
                symbols[field] = value.decode('ascii')
    if not REQUIRED_FIELDS <= symbols.keys():
        raise ValueError(f'{path}: missing required DSP callback')
    for field in ('static_init', 'static_deinit'):
        name = f'__nitro_{field}'
        if name.encode('ascii') in defined:
            symbols[field] = name
    return ir, symbols


def export_catalog(cache, output):
    entries = {}
    partitions = sorted(
        version.parent for version in cache.glob('*/version')
        if version.read_text().strip() == CACHE_VERSION
    )
    if not partitions:
        raise ValueError(f'{cache}: no pinned Bitwig 6.1.10 compiler cache partitions')

    output.mkdir(parents=True, exist_ok=True)
    for partition in partitions:
        for path in sorted(partition.iterdir()):
            if not path.is_file() or not CACHE_KEY.fullmatch(path.name):
                continue
            ir, symbols = decode_entry(path)
            digest = hashlib.sha256(ir).hexdigest()
            filename = f'{digest}.ll'
            entry = {'ir_sha256': digest, 'ir_file': filename, 'symbols': symbols}
            if digest in entries:
                if entry != entries[digest]:
                    raise ValueError(f'{path}: conflicting metadata for an identical IR digest')
                continue
            (output / filename).write_bytes(ir)
            entries[digest] = entry

    if not entries:
        raise ValueError(f'{cache}: compiler cache contains no DSP entries')
    manifest = {'schema': 1, 'bitwig_version': '6.1.10', 'entries': list(entries.values())}
    (output / 'manifest.json').write_text(json.dumps(manifest, indent=2) + '\n')
    print(f'Exported {len(entries)} compiler entries from {len(partitions)} partitions to {output}')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('nitro_cache', type=Path)
    parser.add_argument('output', type=Path)
    args = parser.parse_args()
    try:
        export_catalog(args.nitro_cache, args.output)
    except (OSError, ValueError) as error:
        parser.exit(1, f'{error}\n')


if __name__ == '__main__':
    main()
