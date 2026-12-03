"""Generate the iPad status-row overlay from the exact stock 6.1.7 class."""
import hashlib
from zipfile import ZIP_DEFLATED, ZipFile


STOCK_CLASS_SHA256 = '07d10003d9b6a7447ef5ac9528b491726638d50d2007cb4bbf6b5303c91f6a49'


def prepare_status_row_inset(stock_jar, overlay):
    with ZipFile(stock_jar) as archive:
        if 'aCZ.class' not in archive.namelist():
            return False
        stock = archive.read('aCZ.class')
    if hashlib.sha256(stock).hexdigest() != STOCK_CLASS_SHA256:
        return False

    # aCZ.frp wraps the bottom status row with doV.beI(row, left, right, top, bottom).
    # BIPUSH 8 (right) becomes BIPUSH 22, preserving stack maps and all other instructions.
    original = bytes.fromhex('2b 10 08 10 08 03 03 b8 05 6c 3a 07')
    if stock.count(original) != 1:
        raise ValueError('Expected one stock status-row margin')
    inset = original[:4] + bytes([22]) + original[5:]
    with ZipFile(overlay, 'w', compression=ZIP_DEFLATED) as archive:
        archive.writestr('aCZ.class', stock.replace(original, inset, 1))
    return True
