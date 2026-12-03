#!/usr/bin/env python3
"""Build a signed DSP catalog from local stock Grid modules and optional device caches."""

import argparse
import json
import os
import subprocess
import sys
from pathlib import Path

SOURCES = Path(__file__).resolve().parent
ROOT = SOURCES.parents[2]
DEFAULT_CONFIGURATIONS = [(48000, 560), (48000, 256), (44100, 256)]


def run(*arguments):
    subprocess.run([str(argument) for argument in arguments], check=True)


def merge_manifests(paths, destination):
    entries = {}
    for path in paths:
        for record in json.loads(path.read_text())['entries']:
            digest = record['ir_sha256']
            if digest in entries:
                if entries[digest]['symbols'] != record['symbols']:
                    raise ValueError(f'Conflicting DSP callbacks for digest {digest}')
                continue
            ir = (path.parent / record['ir_file']).resolve()
            entries[digest] = {**record, 'ir_file': os.path.relpath(ir, destination.parent)}
    manifest = {'schema': 1, 'bitwig_version': '6.1.10', 'entries': list(entries.values())}
    destination.write_text(json.dumps(manifest, indent=2) + '\n')


def build(app, output, configurations, device_caches):
    raw_jdk = os.environ.get('BITWIG_JDK_HOME') or os.environ.get('JAVA_HOME')
    java_home = Path(raw_jdk).expanduser() / 'bin' if raw_jdk else Path()
    java, javac = (java_home / name for name in ('java', 'javac'))
    scripts = ROOT / 'scripts'
    output.mkdir(parents=True)
    for name in ('tools', 'home', 'jni'):
        (output / name).mkdir()
    (output / 'jni/libbitwig-jni.dylib').symlink_to(
        app / 'Contents/Frameworks/libbitwig-jni.jnilib'
    )
    overlay = output / 'overlay.jar'
    run(sys.executable, ROOT / 'probe/grid-rate/prepare.py', app, overlay)
    jars = app / 'Contents/Java'
    classpath = os.pathsep.join(map(str, (output / 'tools', overlay, jars / 'bitwig.jar', jars / 'libs.jar')))
    run(javac, '--release', '25', '-cp', classpath, '-d', output / 'tools',
        SOURCES / 'VerifyGridDevices.java', SOURCES / 'GridFactoryCatalog.java')
    one_x = output / 'one-x-classes'
    run(java, '-cp', classpath, 'GridFactoryCatalog', 'prepare-one-x', overlay, one_x)

    extractions = []
    for sample_rate, block_size in configurations:
        for rate in ('4x', '1x'):
            role = f'{rate}-{sample_rate}-{block_size}'
            cache = output / role / 'cache'
            cache.mkdir(parents=True)
            selected_cp = os.pathsep.join((str(one_x), classpath)) if rate == '1x' else classpath
            run(java, '-Xverify:all', '--enable-native-access=ALL-UNNAMED',
                f'-DinstallationRoot={app}', f'-Duser.home={output / "home"}',
                f'-Djava.library.path={output / "jni"}', '-cp', selected_cp,
                'GridFactoryCatalog', app, cache, sample_rate, block_size)
            extractions.append((cache, output / role / 'extracted'))
    for index, cache in enumerate(device_caches):
        extractions.append((cache, output / f'device-{index + 1}'))

    manifests = []
    for cache, extracted in extractions:
        run(sys.executable, scripts / 'export-signed-dsp-catalog.py', cache, extracted)
        manifests.append(extracted / 'manifest.json')
    merged = output / 'manifest.json'
    merge_manifests(manifests, merged)
    run(sys.executable, scripts / 'build-signed-dsp-catalog.py', merged, output / 'catalog-ios.a',
        '--omit-unavailable-nitro')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('stock_bitwig_app', type=Path)
    parser.add_argument('output', type=Path, help='new local output directory')
    parser.add_argument('--configuration', type=int, nargs=2, metavar=('SAMPLE_RATE', 'BLOCK_SIZE'),
                        action='append', help='prewarm 1× and 4× at this compiler configuration')
    parser.add_argument('--device-cache', type=Path, action='append', default=[],
                        help='merge an exact 6.1.10 device Nitro cache with the factory defaults')
    args = parser.parse_args()
    configurations = args.configuration or DEFAULT_CONFIGURATIONS
    if any(sample_rate <= 0 or block_size <= 0 for sample_rate, block_size in configurations):
        parser.error('sample rate and block size must be positive')
    try:
        build(args.stock_bitwig_app.resolve(), args.output.resolve(),
              configurations, args.device_cache)
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
        parser.exit(1, f'{error}\n')


if __name__ == '__main__':
    main()
