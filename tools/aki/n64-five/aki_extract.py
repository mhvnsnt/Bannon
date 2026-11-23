#!/usr/bin/env python3
"""AKI N64 file-table reader + moveset/animation extractor (Tier 0b).

Reads all six AKI N64 wrestling games with ONE reader, parameterized by
per-game constants. Written fresh for the Bannon Tier-0 moves pull
(2026-11-20); format facts from:
- Marty Monero, "How a move works in the AKI wrestling games" (2026-09-11):
  animation = 4 B header + 98 B frames, 19 bones, world-space rotations;
  skeleton identical in all six games; moveset slot value +
  first_move_animation_id = animation file id.
- VPWStudio (MIT) ProgStructures/DefaultGameData.cs: per-game FirstFile /
  FileTable offsets, FirstAnimationFileID, FirstMoveAnimationID, and the
  bit-packing table locations for WM2K / VPW2 / No Mercy (read-only
  reference — nothing from that repo is run, built, or imported here).
- W2 lane MOVESET-FORMAT.md (VPW2 bit-packed moveset, cracked 2026-11-19):
  MSB-first bitstream, movegroup records, MasterMoveMods.
- No Mercy re-extract lane (full-rom/tools/): 1-based file IDs, entry =
  (location & ~1) | encoded-bit, file at FIRST + location.

File-table format (all six games): array of u32 BE at FileTable offset;
entry i (0-based) is file fid i+1. Location = entry & ~1 (offset relative
to FirstFile); encoded flag = entry & 1 (Asmik LZSS, byte0 == 0x00 +
BE decompressed size). Length = next entry's location - this entry's.

Usage:
  aki_extract.py survey <game> <rom>     # file-table sanity + moveset sizes
  aki_extract.py movesets <game> <rom> <out.json>   # extract moveset/params files
  aki_extract.py anims <game> <rom> <outdir>        # extract raw anim files + manifest
  aki_extract.py twinmap <game> <rom> <refgame> <refrom> <out.json>
      # hash bone streams, match against the reference game's named anims
Games: worldtour, vpw64, revenge, wm2k, vpw2, nomercy
"""
import hashlib
import json
import os
import struct
import sys

GAMES = {
    # FirstFile, FileTable, entries, FirstAnim, FirstMoveAnim, MoveDamage, MoveAnimVals
    "worldtour": dict(first_file=0x39500, file_table=0x7C1C70, entries=5499,
                      first_anim=0x0B55, first_move_anim=0x0D82,
                      move_damage=None, move_anim_vals=None, version="NTSC_U_11"),
    "vpw64": dict(first_file=0x4AD00, file_table=0xC7B578, entries=9358,
                  first_anim=0x1347, first_move_anim=0x1575,
                  move_damage=None, move_anim_vals=None, version="NTSC_J"),
    "revenge": dict(first_file=0xDAC50, file_table=0xCE2752, entries=7658,
                    first_anim=0x0E39, first_move_anim=0x110B,
                    move_damage=None, move_anim_vals=None, version="NTSC_U"),
    "wm2k": dict(first_file=0x144AA0, file_table=0x11778BE, entries=10312,
                 first_anim=0x1609, first_move_anim=0x19DB,
                 move_damage=0x03AD, move_anim_vals=0x03AE, version="NTSC_U"),
    "vpw2": dict(first_file=0x152DF0, file_table=0x1310F40, entries=13091,
                 first_anim=0x1A90, first_move_anim=0x2056,
                 move_damage=0x0277, move_anim_vals=0x0278, version="NTSC_J"),
    "nomercy": dict(first_file=0x1BD150, file_table=0x16C31D8, entries=19462,
                    first_anim=0x2DD9, first_move_anim=0x3322,
                    move_damage=0x01EF, move_anim_vals=0x01F0, version="NTSC_U_11"),
}

# Bit-packing tables (WM2K / VPW2 / No Mercy only — the early three games
# do not use the bit-packed moveset format; their moveset files hold plain
# slot values). Offsets + byte lengths from VPWStudio DefaultGameData.cs.
BITPACK = {
    "wm2k": dict(main=(0x3D7A0, 258), wrestling=(0x3C700, 1590),
                 combo=(0x3CD38, 1600), shoot=(0x3D378, 1050),
                 first_entries=(0x3D8A4, 258), movemods=(0x3D9A8, 3272),
                 pointers=(0x3E670, 516)),
    "vpw2": dict(main=(0x3E530, 268), wrestling=(0x3D4E0, 1530),
                 combo=(0x3DADC, 1550), shoot=(0x3E0EC, 1080),
                 first_entries=(0x3E63C, 266), movemods=(0x3E748, 3908),
                 pointers=(0x3F68C, 532)),
    "nomercy": dict(main=(0x44EE4, 278), wrestling=(0x44270, 1580),
                    combo=(0x4489C, 1600), shoot=None,
                    first_entries=(0x44FF8, 276), movemods=(0x45110, 4080),
                    pointers=(0x46100, 552)),
}


def asmik_decode(raw):
    """Asmik LZSS: byte0 == 0x00 marker, bytes1-3 BE decompressed size."""
    if not raw or raw[0] != 0x00:
        return raw
    file_len = struct.unpack(">I", raw[:4])[0]
    out = bytearray()
    ip, cmd, n = 4, 0, len(raw)
    while len(out) < file_len:
        cmd >>= 1
        if cmd < 2:
            if ip >= n:
                break
            cmd = raw[ip] | 0x0100
            ip += 1
        if cmd & 1:
            if ip >= n:
                break
            out.append(raw[ip])
            ip += 1
        else:
            if ip + 1 >= n:
                break
            p, l = raw[ip], raw[ip + 1]
            ip += 2
            p |= ((l << 4) & 0x0F00)
            l &= 0x0F
            p = (p + 0x12) & 0x0FFF
            c = len(out) & 0x0FFF
            p -= c
            if p >= 0:
                p -= 0x1000
            p += len(out)
            for _ in range(l + 3):
                out.append(out[p] if p >= 0 else 0)
                p += 1
    return bytes(out)


class AKIRom:
    def __init__(self, game, rom_path):
        self.game = game
        self.cfg = GAMES[game]
        self.data = open(rom_path, "rb").read()
        ft = self.cfg["file_table"]
        n = self.cfg["entries"]
        self.table = struct.unpack(f">{n}I",
                                   self.data[ft:ft + n * 4])

    def entry(self, fid):
        """(location, encoded) for 1-based fid; location relative to FirstFile."""
        v = self.table[fid - 1]
        return (v & 0xFFFFFFFE, bool(v & 1))

    def raw(self, fid):
        """Raw (still LZSS-encoded if flagged) file bytes."""
        loc, enc = self.entry(fid)
        nloc, _ = self.entry(fid + 1) if fid < self.cfg["entries"] else (len(self.data) - self.cfg["first_file"], False)
        first = self.cfg["first_file"]
        return self.data[first + loc:first + nloc], enc

    def get(self, fid):
        """Decoded file bytes."""
        raw, enc = self.raw(fid)
        return asmik_decode(raw) if enc else raw

    def length(self, fid):
        loc, _ = self.entry(fid)
        nloc, _ = self.entry(fid + 1) if fid < self.cfg["entries"] else (len(self.data) - self.cfg["first_file"], False)
        return nloc - loc


def parse_filetable_db(path):
    """Parse a VPWStudio FileTableDB .txt into {fid: (type, label)}."""
    db = {}
    import re
    for line in open(path, encoding="utf-8", errors="replace"):
        s = line.strip()
        if not s or s.startswith("#"):
            continue
        m = re.match(r"([0-9A-Fa-f]{2,})=([A-Za-z0-9_]+);(.*)$", s)
        if m:
            db[int(m.group(1), 16)] = (m.group(2), m.group(3))
    return db


def cmd_survey(game, rom_path):
    rom = AKIRom(game, rom_path)
    cfg = rom.cfg
    print(f"{game} ({cfg['version']}): ROM {len(rom.data)} bytes")
    # monotonicity
    mono = all((rom.table[i] & ~1) <= (rom.table[i + 1] & ~1)
               for i in range(cfg["entries"] - 1))
    print(f"file table: {cfg['entries']} entries, monotonic: {mono}")
    print(f"table[0]={rom.table[0]:#x} table[last]={rom.table[-1]:#x}")
    # animation files: check lengths are 4 + 98k
    fa = cfg["first_anim"]
    ok = bad = 0
    for fid in range(fa, fa + 200):
        raw, enc = rom.raw(fid)
        if enc:
            raw = asmik_decode(raw)
        if len(raw) >= 4 and (len(raw) - 4) % 98 == 0:
            ok += 1
        else:
            bad += 1
            if bad <= 3:
                print(f"  anim {fid:04X}: len {len(raw)} NOT 4+98k (enc={enc})")
    print(f"first 200 anim files: {ok} well-formed, {bad} not")
    return rom


def cmd_movesets(game, rom_path, db_path, out_path):
    rom = AKIRom(game, rom_path)
    db = parse_filetable_db(db_path)
    movesets = [fid for fid, (t, label) in db.items()
                if "Wrestler Moveset" in label or "[Moveset]" in label
                or "hidden wrestler moveset" in label or "Default CAW Moveset" in label]
    params = [fid for fid, (t, label) in db.items()
              if "Wrestler Params" in label or "[Params]" in label
              or "hidden wrestler params" in label or "Default CAW Params" in label]
    print(f"{game}: {len(movesets)} moveset files, {len(params)} params files")
    out = {"game": game, "version": rom.cfg["version"], "rom": os.path.basename(rom_path),
           "movesets": [], "params": []}
    for fid in sorted(movesets):
        data = rom.get(fid)
        out["movesets"].append({"file_id": f"0x{fid:x}", "label": db[fid][1],
                                "len": len(data), "hex": data.hex()})
    for fid in sorted(params):
        data = rom.get(fid)
        out["params"].append({"file_id": f"0x{fid:x}", "label": db[fid][1],
                              "len": len(data), "hex": data.hex()})
    json.dump(out, open(out_path, "w"), indent=1)
    lens = {}
    for m in out["movesets"]:
        lens[m["len"]] = lens.get(m["len"], 0) + 1
    print(f"moveset lengths: {lens}")
    plens = {}
    for p in out["params"]:
        plens[p["len"]] = plens.get(p["len"], 0) + 1
    print(f"params lengths: {plens}")
    print(f"wrote {out_path}")


def cmd_anim_manifest(game, rom_path, db_path, out_path):
    """Manifest of every animation file: fid, frames, bone-stream sha256."""
    rom = AKIRom(game, rom_path)
    db = parse_filetable_db(db_path)
    anims = sorted(fid for fid, (t, label) in db.items() if t == "AkiAnimation")
    print(f"{game}: {len(anims)} AkiAnimation files in DB")
    out = {"game": game, "version": rom.cfg["version"], "anims": []}
    bad = 0
    for fid in anims:
        data = rom.get(fid)
        if len(data) < 4 or (len(data) - 4) % 98 != 0:
            bad += 1
            continue
        frames = (len(data) - 4) // 98
        bone = hashlib.sha256(data[4:]).hexdigest()
        out["anims"].append({"fid": f"0x{fid:x}", "label": db[fid][1],
                             "frames": frames, "len": len(data),
                             "bone_sha256": bone,
                             "header": data[:4].hex()})
    print(f"well-formed: {len(out['anims'])}, bad: {bad}")
    json.dump(out, open(out_path, "w"), indent=1)
    print(f"wrote {out_path}")


def main():
    cmd = sys.argv[1]
    if cmd == "survey":
        cmd_survey(sys.argv[2], sys.argv[3])
    elif cmd == "movesets":
        cmd_movesets(sys.argv[2], sys.argv[3], sys.argv[4], sys.argv[5])
    elif cmd == "anims":
        cmd_anim_manifest(sys.argv[2], sys.argv[3], sys.argv[4], sys.argv[5])
    else:
        print(__doc__)


if __name__ == "__main__":
    main()
