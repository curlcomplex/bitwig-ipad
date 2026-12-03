"""Generate the iPad status-row overlay from supported stock classes."""
import hashlib
from dataclasses import dataclass
from struct import pack, unpack_from
from zipfile import ZIP_DEFLATED, ZipFile


@dataclass(frozen=True)
class StatusRowProfile:
    entry: str
    sha256: str
    pool_end: int
    builder_class: int
    spacer_name: int
    spacer_descriptor: int
    stock_gap: str
    stock_margin: str


PROFILES = {
    '6.1.7': StatusRowProfile(
        'aCZ.class', '07d10003d9b6a7447ef5ac9528b491726638d50d2007cb4bbf6b5303c91f6a49',
        34474, 381, 3499, 3303, '2b 14 01 d4 b6 05 5d 57', '2b 10 08 10 08 03 03 b8 05 6c 3a 07',
    ),
    '6.1.10': StatusRowProfile(
        'aCO.class', 'd3d970bac1781f1b40eac7f1b29274268ea57363e22f328694d3a10c4b6ce169',
        34484, 374, 3553, 3303, '2b 14 01 d4 b6 05 58 57', '2b 10 08 10 08 03 03 b8 05 6f 3a 07',
    ),
}


def prepare_status_row_inset(stock_jar, overlay, version='6.1.7'):
    profile = PROFILES[version]
    with ZipFile(stock_jar) as archive:
        try:
            stock = archive.read(profile.entry)
        except KeyError:
            return False
    if hashlib.sha256(stock).hexdigest() != profile.sha256:
        return False

    # Append the flexible spacer method to the exact stock constant pool. Existing
    # references retain their indexes, including those in the stack maps.
    pool_count, = unpack_from('>H', stock, 8)
    flexible_spacer = pool_count + 1
    constants = pack('>BHHBHH', 12, profile.spacer_name, profile.spacer_descriptor,
                     10, profile.builder_class, pool_count)

    # Keep the 20-unit gap before the context and trailing controls
    # but let it expand to fill unused width, even with no context help visible.
    fixed_gap = bytes.fromhex(profile.stock_gap)
    growing_gap = fixed_gap[:5] + pack('>H', flexible_spacer) + fixed_gap[7:]
    stock_margin = bytes.fromhex(profile.stock_margin)
    inset_margin = stock_margin[:4] + bytes([22]) + stock_margin[5:]
    if stock.count(fixed_gap) != 1 or stock.count(stock_margin) != 1:
        raise ValueError('Expected stock status-row spacer and margin')
    patched = stock.replace(fixed_gap, growing_gap, 1).replace(stock_margin, inset_margin, 1)
    patched = (patched[:8] + pack('>H', pool_count + 2)
               + patched[10:profile.pool_end] + constants
               + patched[profile.pool_end:])
    with ZipFile(overlay, 'w', compression=ZIP_DEFLATED) as archive:
        archive.writestr(profile.entry, patched)
    return True
