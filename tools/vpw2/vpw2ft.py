#!/usr/bin/env python3
"""VPW2 ROM file-table access (validated constants from VPWStudio
DefaultGameData.cs, VPW2_NTSC_J block).

ROM: Virtual Pro Wrestling 2 - Oudou Keishou (Japan).z64, 33,554,432 bytes,
SHA-1 82dd25a044689eab57ab362fe10c0da6388c217a.
FileTable @ 0x1310F40 (52,364 bytes = 13,091 u32be entries),
FirstFile @ 0x152DF0. IDs 1-based; low bit of table entry = LZSS flag.
File access: file(fid) = ROM[FIRST + (table[fid-1] & ~1) : FIRST + (table[fid] & ~1)].
WrestlerDefs @ ROM 0x3FBE4 (20-byte records, VPW2 WrestlerDefinition.cs).
DefaultCostume data = file 0x006B (49-byte records, VPW2 DefaultCostumeData.cs).
Default strings (names) = file 0x006C (AkiText).
"""
import os, struct, sys

ROM_PATH = os.environ.get(
    'VPW2_ROM',
    '/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/Virtual Pro Wrestling 2 - Oudou Keishou (Japan).z64')
FT = 0x1310F40
FT_BYTES = 52364
FIRST = 0x152DF0
N_FILES = FT_BYTES // 4 - 1  # 13090 files + end sentinel
WRESTLER_DEFS = 0x3FBE4
DEF_LEN = 20

sys.path.insert(0, '/home/hatch/workspace/no-mercy-reextract/full-rom/tools')
from lzss import asmik_decode  # noqa: E402  (shared AKI LZSS decoder)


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
    """Sanity-check the file table: entries non-decreasing, last = data size."""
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
    # data region: FIRST..FIRST+last must fit in the ROM
    if FIRST + last > len(data):
        return False, f"table end {FIRST + last:#x} exceeds ROM size {len(data):#x}"
    return True, f"table OK: {N_FILES} files, {n_enc} LZSS-encoded, data ends at {FIRST + last:#x}"


if __name__ == '__main__':
    data = load_rom()
    print(f"ROM: {len(data)} bytes")
    ok, msg = validate(data)
    print(msg)
    if not ok:
        sys.exit(1)
    ft = FileTable(data)
    # spot checks
    for fid in (1, 0x6B, 0x6C, 0x53D, 0x15D5, 0x17F0, 0x1A90):
        raw, enc = ft.get(fid)
        print(f"file {fid:04X}: len={len(raw)} encoded={enc} head={raw[:16].hex()}")
