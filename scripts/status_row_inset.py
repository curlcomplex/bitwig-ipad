"""Generate the iPad status-row overlay from the exact stock 6.1.7 class."""
import hashlib
from struct import pack, unpack_from
from zipfile import ZIP_DEFLATED, ZipFile


STOCK_CLASS_SHA256 = '07d10003d9b6a7447ef5ac9528b491726638d50d2007cb4bbf6b5303c91f6a49'
STOCK_CONSTANT_POOL_END = 34474


def prepare_status_row_inset(stock_jar, overlay):
    with ZipFile(stock_jar) as archive:
        if 'aCZ.class' not in archive.namelist():
            return False
        stock = archive.read('aCZ.class')
    if hashlib.sha256(stock).hexdigest() != STOCK_CLASS_SHA256:
        return False

    # Append dXL.BBg:(J)LdZl to the exact stock constant pool. Existing
    # references retain their indexes, including those in the stack maps.
    pool_count, = unpack_from('>H', stock, 8)
    flexible_spacer = pool_count + 1
    constants = pack('>BHHBHH', 12, 3499, 3303, 10, 381, pool_count)

    # In aCZ.frp, keep the 20-unit gap before the context and trailing controls
    # but let it expand to fill unused width, even with no context help visible.
    fixed_gap = bytes.fromhex('2b 14 01 d4 b6 05 5d 57')
    growing_gap = fixed_gap[:5] + pack('>H', flexible_spacer) + fixed_gap[7:]
    stock_margin = bytes.fromhex('2b 10 08 10 08 03 03 b8 05 6c 3a 07')
    inset_margin = stock_margin[:4] + bytes([22]) + stock_margin[5:]
    if stock.count(fixed_gap) != 1 or stock.count(stock_margin) != 1:
        raise ValueError('Expected stock status-row spacer and margin')
    patched = stock.replace(fixed_gap, growing_gap, 1).replace(stock_margin, inset_margin, 1)
    patched = (patched[:8] + pack('>H', pool_count + 2)
               + patched[10:STOCK_CONSTANT_POOL_END] + constants
               + patched[STOCK_CONSTANT_POOL_END:])
    with ZipFile(overlay, 'w', compression=ZIP_DEFLATED) as archive:
        archive.writestr('aCZ.class', patched)
    return True
