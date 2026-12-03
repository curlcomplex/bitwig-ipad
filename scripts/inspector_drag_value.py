"""Build the iPad Inspector drag display overlay from original Bitwig 6.1.10."""
import argparse
from pathlib import Path
import subprocess
import tempfile
from zipfile import ZIP_DEFLATED, ZipFile
from bitwig_source import sha256


STOCK_SHA256 = '813083ba09c3fa86f7d75062987413bac824d7a8544fc2ccebba6d53b534298e'
SOURCES = Path(__file__).resolve().parents[1] / 'probe/grid-rate/6.1.10/inspector-drag-value'


def supported(stock_jar):
    return sha256(stock_jar) == STOCK_SHA256


def prepare_inspector_drag_value(java_dir, output, jdk_bin):
    stock = java_dir / 'bitwig.jar'
    classpath = f'{stock}:{java_dir / "libs.jar"}'
    with tempfile.TemporaryDirectory(dir=output.parent) as scratch:
        work = Path(scratch)
        subprocess.run([jdk_bin / 'javac', '--release', '25', '-cp', classpath, '-d', work,
                        SOURCES / 'InspectorDragValue.java', SOURCES / 'PatchInspectorDragValue.java'],
                       check=True)
        with ZipFile(stock) as archive:
            for name in ('dtg', 'dqv'):
                (work / f'{name}.stock').write_bytes(archive.read(f'{name}.class'))
        subprocess.run([jdk_bin / 'java', '-cp', f'{work}:{classpath}', 'PatchInspectorDragValue',
                        work], check=True)
        with ZipFile(output, 'w', compression=ZIP_DEFLATED) as archive:
            for entry in ('dtg.class', 'dqv.class', 'InspectorDragValue.class'):
                archive.write(work / entry, entry)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('java_dir', type=Path)
    parser.add_argument('output', type=Path)
    parser.add_argument('jdk_bin', type=Path)
    args = parser.parse_args()
    if not supported(args.java_dir / 'bitwig.jar'):
        parser.error('Expected original Bitwig Studio 6.1.10')
    prepare_inspector_drag_value(args.java_dir, args.output, args.jdk_bin)
