#!/usr/bin/env python3
"""Prepare an exact locally installed Grid compatibility class overlay."""
import argparse
import hashlib
import os
from pathlib import Path
import subprocess
import tempfile
import zipfile

SOURCE = Path(__file__).resolve().parent
BITWIG_JARS = {
    '6024752847797eb41e6fbc91e081211937931cc452a695ab78226321cefdac8d': '6.1.7',
    '813083ba09c3fa86f7d75062987413bac824d7a8544fc2ccebba6d53b534298e': '6.1.10',
}
DEVICE_CLASSES = 'com/bitwig/flt/document/core/master/device/'
MASTER_CLASSES = 'com/bitwig/flt/document/core/master/'
PATCHED = {
    '6.1.7': (DEVICE_CLASSES + 'AiR', DEVICE_CLASSES + 'utt', DEVICE_CLASSES + 'nWI',
              MASTER_CLASSES + 'CmH', 'TLG', 'aKf'),
    '6.1.10': (DEVICE_CLASSES + 'cIw', DEVICE_CLASSES + 'OnC', DEVICE_CLASSES + 'mcM',
               MASTER_CLASSES + 'nB3', 'uVJ', 'aJP'),
}


def java_sources(directory, version):
    sources = {path.name: path for path in directory.glob('*.java')}
    sources.update((path.name, path) for path in (directory / version).glob('*.java'))
    return tuple(sources[name] for name in sorted(sources))


def prepare(java_dir, destination, *, patchbay=False):
    original = java_dir / 'bitwig.jar'
    libraries = java_dir / 'libs.jar'
    digest = hashlib.sha256()
    with original.open('rb') as source:
        for chunk in iter(lambda: source.read(1024 * 1024), b''):
            digest.update(chunk)
    version = BITWIG_JARS.get(digest.hexdigest())
    if version is None:
        raise ValueError('Expected an original Bitwig Studio 6.1.7 or 6.1.10 Java archive')
    replacements = {Path(name).name: name + '.class' for name in PATCHED[version]}
    if destination.exists() or destination.is_relative_to(java_dir.parent):
        raise ValueError('Choose a new staging path outside the Bitwig installation')
    if patchbay and any(character in str(destination) for character in '\t\r\n'):
        raise ValueError('Patchbay staging paths cannot contain tabs or newlines')
    destination.parent.mkdir(parents=True, exist_ok=True)
    classpath = f'{original}:{libraries}'
    jdk = os.environ.get('BITWIG_JDK_HOME') or os.environ.get('JAVA_HOME')
    java = str(Path(jdk).expanduser() / 'bin' / 'java') if jdk else 'java'
    javac = str(Path(jdk).expanduser() / 'bin' / 'javac') if jdk else 'javac'
    with tempfile.TemporaryDirectory(dir=destination.parent, prefix='.grid-rate-') as scratch:
        work = Path(scratch)
        tools = work / 'tools'
        tools.mkdir()
        subprocess.run([javac, '--release', '25', '-cp', classpath, '-d', str(tools),
                        *map(str, java_sources(SOURCE, version))], check=True)
        with zipfile.ZipFile(original) as jar:
            for name, entry in replacements.items():
                (work / f'{name}.stock').write_bytes(jar.read(entry))
        for patch in ('PatchGridSourceSelection', 'PatchGridPolicy', 'PatchGridGraph', 'PatchGridDocument', 'PatchGridInspector'):
            subprocess.run([java, '-cp', f'{tools}:{classpath}', patch, str(work)], check=True)

        if patchbay:
            bundle = work / 'patchbay'
            bundle.mkdir()
            (work / 'classes').rename(bundle / 'classes')
            helper_archive(bundle / 'grid-helper.jar', tools)
            mappings = ''.join(f'{entry.removesuffix(".class")}\t{destination / "classes" / entry}\n'
                               for entry in replacements.values())
            (bundle / 'replacement-map.tsv').write_text(mappings, encoding='utf-8')
            bundle.rename(destination)
        else:
            output = work / 'overlay.jar'
            helper_archive(output, tools, work / 'classes', replacements.values())
            destination.hardlink_to(output)


def helper_archive(path, tools, classes=None, replacements=()):
    with zipfile.ZipFile(path, 'w', compression=zipfile.ZIP_DEFLATED) as archive:
        for entry in replacements:
            archive.write(classes / entry, entry)
        for helper in sorted(tools.glob('Grid*.class')):
            archive.write(helper, helper.name)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('bitwig_app', type=Path)
    parser.add_argument('output', type=Path)
    parser.add_argument('--patchbay', action='store_true',
                        help='prepare a desktop replacement-map directory and helper JAR')
    args = parser.parse_args()
    try:
        prepare(args.bitwig_app.resolve() / 'Contents' / 'Java', args.output.resolve(), patchbay=args.patchbay)
    except (OSError, ValueError, subprocess.CalledProcessError, zipfile.BadZipFile) as error:
        parser.error(str(error))


if __name__ == '__main__':
    main()
