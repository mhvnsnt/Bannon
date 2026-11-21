#!/usr/bin/env python3
"""VPW64 ROM file-table access (validated constants from VPWStudio
DefaultGameData.cs, VPW64_NTSC_J block).

ROM: Virtual Pro Wrestling 64 (Japan).z64, 16,777,216 bytes,
SHA-1 f9e9fa2ed819c3a39db5cb6afeca186f021db5ed.
FileTable @ 0xC7B578 (37,432 bytes = 9,358 u32be entries),
FirstFile @ 0x4AD00. IDs 1-based; low bit of table entry = LZSS flag.
File access: file(fid) = ROM[FIRST + (table[fid-1] & ~1) : FIRST + (table[fid] & ~1)].
WrestlerDefs @ ROM 0x49438 (POINTER TABLE to WrestlerDefinition_Early structs).
BodyTypeDefs @ 0x2FCE4 (44 pointers to BodyModelDef_Early structs).
N64 pointer conversion (Z64Rom.PointerToRom): (ptr & 0x0FFFFFFF) + 0xC00.
"""
import os, struct, sys

ROM_PATH = os.environ.get(
    'VPW64_ROM',
    '/home/hatch/workspace/vpw2-hidden25-renders/roms/Virtual Pro Wrestling 64 (Japan).z64')
FT = 0xC7B578
FT_BYTES = 37432
FIRST = 0x4AD00
N_FILES = FT_BYTES // 4 - 1  # 9357 files + end sentinel
WRESTLER_DEFS = 0x49438
DEF_LEN = 24

sys.path.insert(0, '/home/hatch/workspace/no-mercy-reextract/full-rom/tools')
from lzss import asmik_decode  # noqa: E402  (shared AKI LZSS decoder)


def ptr_to_rom(ptr):
    """Z64Rom.PointerToRom: (ptr & 0x0FFFFFFF) + 0xC00."""
    return (ptr & 0x0FFFFFFF) + 0xC00


class FileTable:
    def __init__(self, data):
        self.data = data

    def entry(self, i):
        v = struct.unpack('>I', self.data[FT + i * 4:FT + i * 4 + 4])[0]
        return (v & 0xFFFFFFFE, bool(v & 1))

    def get(self, fid):
        """Return (raw_bytes, encoded_flag) for 1-based file id."""
        loc, enc = self.entry(fid - 1)
        nloc, _ = self.entry(fid)
        return self.data[FIRST + loc:FIRST + nloc], enc

    def get_decoded(self, fid):
        raw, enc = self.get(fid)
        return asmik_decode(raw) if enc else raw

    def length(self, fid):
        loc, _ = self.entry(fid - 1)
        nloc, _ = self.entry(fid)
        return nloc - loc


def load_rom():
    with open(ROM_PATH, 'rb') as f:
        return f.read()


def validate(data):
    ft = FileTable(data)
    prev = -1
    n_enc = 0
    for i in range(FT_BYTES // 4):
        loc, enc = ft.entry(i)
        if loc < prev:
            return False, f"table not monotonic at entry {i}: {loc} < {prev}"
        if enc:
            n_enc += 1
        prev = loc
    last, _ = ft.entry(FT_BYTES // 4 - 1)
    if FIRST + last > len(data):
        return False, f"table end {FIRST + last:#x} exceeds ROM size {len(data):#x}"
    return True, f"table OK: {N_FILES} files, {n_enc} LZSS-encoded, data ends at {FIRST + last:#x}"


if __name__ == '__main__':
    import hashlib
    data = load_rom()
    print(f"ROM: {len(data)} bytes")
    print(f"SHA-1: {hashlib.sha1(data).hexdigest()}")
    ok, msg = validate(data)
    print(msg)
    if not ok:
        sys.exit(1)
    ft = FileTable(data)
    for fid in (1, 0x263, 0x3AD, 0x7DA, 0x8CC):
        raw, enc = ft.get(fid)
        print(f"file {fid:04X}: len={len(raw)} encoded={enc} head={raw[:16].hex()}")
