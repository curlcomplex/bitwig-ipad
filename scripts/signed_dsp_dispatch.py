"""Install the signed-catalog dispatch in a local Bitwig 6.1.10 engine copy."""

import hashlib
import struct
import subprocess
import tempfile
from pathlib import Path

DISPATCH_START = 0x102784CD8
DISPATCH_END = 0x102784F24
NITRO_OPTIMIZER_BRANCH = 0x102784258
NITRO_OPTIMIZER_END = 0x10278430C
RENDER_PORT_LOAD = 0x101BB3F58
RENDER_PORT_GUARD = DISPATCH_START + 0x200
ENGINE_TEXT_SHA256 = "7d8cab29fcdfa3e92a664ac79bf65ed0b65fca41b38d0b661311ef1b2a42961d"
DISPATCH_SHA256 = "1fe4c762e74ed479afcada288bfd8d32e569e86475e70186f4d58f180613f056"


def text_section(image):
    if image[:8] != bytes.fromhex("cffaedfe0c000001"):
        raise ValueError("Expected a thin arm64 Mach-O image")
    command_offset = 32
    command_count = struct.unpack_from("<I", image, 16)[0]
    for _ in range(command_count):
        command, length = struct.unpack_from("<II", image, command_offset)
        if command == 0x19:  # LC_SEGMENT_64
            section_count = struct.unpack_from("<I", image, command_offset + 64)[0]
            for index in range(section_count):
                section = command_offset + 72 + 80 * index
                name, segment = struct.unpack_from("<16s16s", image, section)
                if name.rstrip(b"\0") == b"__text" and segment.rstrip(b"\0") == b"__TEXT":
                    address, size, offset, _, _, relocations = struct.unpack_from(
                        "<QQIIII", image, section + 32
                    )
                    if relocations:
                        raise ValueError("Dispatch text contains unresolved relocations")
                    return address, size, offset
        command_offset += length
    raise ValueError("Mach-O __TEXT,__text section missing")


def install_signed_dsp_dispatch(engine, source):
    """Replace the pinned MCJIT dispatch before the ordinary package signature."""
    image = bytearray(engine.read_bytes())
    address, size, offset = text_section(image)
    text = image[offset:offset + size]
    if hashlib.sha256(text).hexdigest() != ENGINE_TEXT_SHA256:
        raise ValueError("Signed DSP dispatch requires the pinned 6.1.10 ARM64 engine text")

    start = offset + DISPATCH_START - address
    end = offset + DISPATCH_END - address
    optimizer_branch = offset + NITRO_OPTIMIZER_BRANCH - address
    render_port = offset + RENDER_PORT_LOAD - address
    if hashlib.sha256(image[start:end]).hexdigest() != DISPATCH_SHA256:
        raise ValueError("Stock Nitro dispatch bytes differ from the expected layout")
    if struct.unpack_from("<I", image, optimizer_branch)[0] != 0x540005A1:
        raise ValueError("Stock Nitro optimizer branch differs from the expected layout")
    if struct.unpack_from("<I", image, render_port)[0] != 0xF9400100:
        raise ValueError("Stock render-port load differs from the expected layout")

    with tempfile.TemporaryDirectory(prefix="signed-dsp-dispatch-") as directory:
        obj = Path(directory) / "dispatch.o"
        subprocess.run(
            ["xcrun", "--sdk", "iphoneos", "clang", "-target", "arm64-apple-ios17",
             "-march=armv8.1-a", "-x", "assembler", "-c", str(source), "-o", str(obj)], check=True,
        )
        code_image = obj.read_bytes()
        _, code_size, code_offset = text_section(code_image)
        code = code_image[code_offset:code_offset + code_size]

    # The body uses fixed page-relative addresses and must fit on this page.
    if not 0x200 < len(code) <= end - start or (DISPATCH_START & 0xFFF) + len(code) > 4096:
        raise ValueError("Signed DSP dispatch exceeds its pinned instruction range")
    nop = struct.pack("<I", 0xD503201F)
    image[start:end] = code + nop * ((end - start - len(code)) // 4)
    # The optional LLVM optimizer can crash before the signed DSP dispatch.
    # Take the stock path that leaves the module intact for signed execution.
    optimizer_delta = (NITRO_OPTIMIZER_END - NITRO_OPTIMIZER_BRANCH) // 4
    struct.pack_into("<I", image, optimizer_branch, 0x14000000 | optimizer_delta)
    branch_delta = (RENDER_PORT_GUARD - RENDER_PORT_LOAD) // 4
    struct.pack_into("<I", image, render_port, 0x14000000 | (branch_delta & 0x03FFFFFF))
    engine.write_bytes(image)
