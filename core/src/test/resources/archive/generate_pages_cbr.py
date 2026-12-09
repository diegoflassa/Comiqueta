"""Writes pages.cbr, the RAR fixture of ComicArchiveReaderTest.

No Java library writes RAR, so the archive is built here byte by byte: RAR 4.x, every file stored (method 0x30,
no compression), which junrar reads. The entries, in archive order, are the same as the ZIP, TAR and 7z archives
the test writes itself. Every page holds the bytes of "page:<name>". Run with: python -I generate_pages_cbr.py
"""
import os
import struct
import zlib

COMIC_INFO = (
    b'<?xml version="1.0" encoding="utf-8"?>'
    b'<ComicInfo><Title>O Quadrinho</Title><Writer>Ana Autora</Writer>'
    b'<Volume>2</Volume><Number>7</Number><Year>1999</Year></ComicInfo>'
)
PAGES = ["Cover.jpg", "a01.jpg", "a10.png", "a2.webp", "000.bmp"]
ENTRIES = [(name, b"page:" + name.encode("ascii")) for name in PAGES] + [
    ("ComicInfo.xml", COMIC_INFO),
    ("notes.txt", b"not a page"),
]
DOS_TIME = (((2026 - 1980) << 9 | 1 << 5 | 1) << 16)  # 2026-01-01 00:00:00


def block(head_type, flags, body):
    """A RAR 4 block: CRC16 (the low half of the CRC32 of everything after it), type, flags, size, body."""
    rest = struct.pack("<BHH", head_type, flags, 7 + len(body)) + body
    return struct.pack("<H", zlib.crc32(rest) & 0xFFFF) + rest


def file_block(name, data):
    encoded = name.encode("ascii")
    body = struct.pack(
        "<IIBIIBBHI",
        len(data),  # PACK_SIZE
        len(data),  # UNP_SIZE
        2,  # HOST_OS: Win32
        zlib.crc32(data) & 0xFFFFFFFF,  # FILE_CRC
        DOS_TIME,  # FTIME
        20,  # UNP_VER: 2.0
        0x30,  # METHOD: stored
        len(encoded),  # NAME_SIZE
        0x20,  # ATTR: archive
    ) + encoded
    return block(0x74, 0x8000, body) + data


def main():
    out = b"Rar!\x1a\x07\x00"  # marker block
    out += block(0x73, 0x0000, struct.pack("<HI", 0, 0))  # archive header
    for name, data in ENTRIES:
        out += file_block(name, data)
    out += block(0x7B, 0x4000, b"")  # end of archive
    target = os.path.join(os.path.dirname(os.path.abspath(__file__)), "pages.cbr")
    with open(target, "wb") as handle:
        handle.write(out)
    print(target, len(out), "bytes")


if __name__ == "__main__":
    main()
