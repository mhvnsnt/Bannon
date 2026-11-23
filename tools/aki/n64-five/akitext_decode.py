#!/usr/bin/env python3
"""AkiText decoder + WM2000 move-name mapping (Tier 0b).

AkiText format (from our No Mercy lane's full_pass.py, itself from
VPWStudio's documented format): first u16 BE = table size; u16 BE
pointer table over that many bytes; nonzero pointers are string offsets;
strings are NUL-terminated (Shift-JIS; ASCII subset for English games).

WM2000 keeps its move names in AkiText files 0x0095-0x0097 (and the
category names in 0x0099) instead of inline in menu files like No Mercy.
This script decodes them and tests index mappings against the decoded
movesets (anim_id / damage_index / master_move_id).
"""
import json
import struct
import sys

from aki_extract import AKIRom, parse_filetable_db


def parse_akitext(dec):
    """Return list of (index, ptr, text) in pointer-table order."""
    if len(dec) < 2:
        return []
    table_size = struct.unpack(">H", dec[0:2])[0]
    if table_size > len(dec) or table_size % 2:
        return []
    entries = []
    for i, o in enumerate(range(0, table_size, 2)):
        p = struct.unpack(">H", dec[o:o + 2])[0]
        if not p or p >= len(dec):
            entries.append((i, p, None))
            continue
        j = dec.find(b"\x00", p)
        text = dec[p:j if j >= 0 else len(dec)].decode("shift_jis", "replace")
        entries.append((i, p, text))
    return entries


def main():
    rom = AKIRom("wm2k", sys.argv[1])
    for fid in (0x95, 0x96, 0x97, 0x99):
        dec = rom.get(fid)
        entries = parse_akitext(dec)
        named = [(i, t) for i, p, t in entries if t]
        print(f"0x{fid:02X}: file len {len(dec)}, table entries {len(entries)}, "
              f"non-empty strings {len(named)}")
        for i, t in named[:8]:
            print(f"   [{i}] {t!r}")
        if len(named) > 8:
            print(f"   ... last: [{named[-1][0]}] {named[-1][1]!r}")
        json.dump([{"index": i, "ptr": p, "text": t} for i, p, t in entries],
                  open(f"wm2k-akitext-{fid:02x}.json", "w"), indent=1)


if __name__ == "__main__":
    main()
