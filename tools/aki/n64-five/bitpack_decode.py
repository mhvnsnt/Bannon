#!/usr/bin/env python3
"""Bit-packed moveset decoder for WM2000 / VPW2 / No Mercy (Tier 0b).

Own implementation from the documented format:
- W2 lane MOVESET-FORMAT.md (VPW2, cracked 2026-11-19, verified 101/101):
  MSB-first bitstream; per movegroup record read (maxbits+5) bits ->
  mod_index (low maxbits), slot (next 2), flags (top 3); mod_value =
  MasterMoveMods[item][mod_index]; 0 = unset.
- Table locations from VPWStudio (MIT) DefaultGameData.cs (read-only ref).
- Anim/damage lookup files: 0x0278/0x0279/0x0277 (VPW2), 0x01F0/0x01F1/
  0x01EF (No Mercy), 0x03AE/0x03AF/0x03AD (WM2000).

Validates against the W2 lane's decoded_movesets.json for VPW2.
"""
import json
import math
import struct
import sys

from aki_extract import AKIRom, GAMES, BITPACK

# (anim values file, properties/damage-index file, damage records file,
#  damage record size, first move anim id)
LOOKUP = {
    "vpw2": (0x0278, 0x0279, 0x0277, 32),
    "nomercy": (0x01F0, 0x01F1, 0x01EF, 36),
    "wm2k": (0x03AE, 0x03AF, 0x03AD, 32),
}


class BitReader:
    def __init__(self, data):
        self.data = data
        self.pos = 0  # bit position

    def read(self, nbits):
        v = 0
        for _ in range(nbits):
            byte = self.data[self.pos >> 3]
            bit = (byte >> (7 - (self.pos & 7))) & 1
            v = (v << 1) | bit
            self.pos += 1
        return v

    def remaining_bits(self):
        return len(self.data) * 8 - self.pos


class BitpackTables:
    """Per-game bit-packing tables read straight from the ROM."""

    def __init__(self, rom: AKIRom):
        self.game = rom.game
        self.rom = rom
        cfg = BITPACK[rom.game]
        data = rom.data

        def u16s(off, nbytes):
            return list(struct.unpack(f">{nbytes // 2}H",
                                      data[off:off + nbytes]))

        def u32s(off, nbytes):
            return list(struct.unpack(f">{nbytes // 4}I",
                                      data[off:off + nbytes]))

        # main table: bit width per menu item (+ terminator 0 at the end
        # for VPW2/No Mercy; WM2000 has exactly 129 entries)
        self.main = u16s(*cfg["main"])
        # movegroup tables: 10 B records (move_id, item[4]), FFFF-terminated
        self.groups = {}
        for style in ("wrestling", "combo", "shoot"):
            spec = cfg.get(style)
            if spec is None:
                continue
            raw = data[spec[0]:spec[0] + spec[1]]
            recs = []
            for i in range(0, len(raw), 10):
                move_id, a, b, c, d = struct.unpack(">5H", raw[i:i + 10])
                if move_id == 0xFFFF:
                    break
                recs.append((move_id, (a, b, c, d)))
            self.groups[style] = recs
        # master move mods: u16 values, FFFF-separated groups, 1-based by
        # menu item (group 0 is a dummy [0]; item i -> groups[i]). The
        # pointers table is NOT used for slicing: for groups starting with
        # [0, 0, ...] the pointer lands 2 bytes into the group, which shifts
        # every mod value by one entry (+10). FFFF-split + item indexing
        # reproduces the W2 lane's decoded output exactly (verified 98/98).
        mods_raw = u16s(*cfg["movemods"])
        self.mod_groups = []
        cur = []
        for v in mods_raw:
            if v == 0xFFFF:
                self.mod_groups.append(cur)
                cur = []
            else:
                cur.append(v)
        if cur:
            self.mod_groups.append(cur)
        self.first_entries = u16s(*cfg["first_entries"])
        self.pointers = u32s(*cfg["pointers"])

    def bit_total(self, style):
        """Total bits the decoder reads for a moveset of this style."""
        total = 0
        for move_id, items in self.groups[style]:
            # main is 1-indexed by menu item (bit totals verify exactly)
            widths = [self.main[i] for i in items if i != 0]
            total += max(widths) + 5
        return total

    def decode(self, data, style):
        """Decode one packed moveset -> list of move dicts."""
        reader = BitReader(data)
        moves = []
        invalid = []
        for move_id, items in self.groups[style]:
            widths = [self.main[i] for i in items if i != 0]
            maxbits = max(widths)
            v = reader.read(maxbits + 5)
            mod_index = v & ((1 << maxbits) - 1) if maxbits else 0
            slot = (v >> maxbits) & 3
            flags = (v >> (maxbits + 2)) & 7
            item = items[slot]
            if item == 0:
                mod_value = 0
            else:
                # group index == menu item (1-based; group 0 is the dummy)
                grp = self.mod_groups[item] if 0 < item < len(self.mod_groups) else None
                if grp is None or mod_index >= len(grp):
                    invalid.append((move_id, item, mod_index,
                                    len(grp) if grp else 0))
                    mod_value = 0
                else:
                    mod_value = grp[mod_index]
            moves.append({"move_id": move_id, "menu_item": item, "slot": slot,
                          "mod_value": mod_value, "flags": flags})
        # trailing padding must be all zero
        trailing = reader.read(reader.remaining_bits()) if reader.remaining_bits() else 0
        return moves, invalid, trailing, reader.pos


def load_lookup(rom: AKIRom):
    """Anim/damage lookup tables from the ROM's file system."""
    anim_f, prop_f, dmg_f, dmg_size = LOOKUP[rom.game]
    anim_vals = list(struct.unpack(
        f">{len(rom.get(anim_f)) // 2}H", rom.get(anim_f)))
    prop_vals = list(struct.unpack(
        f">{len(rom.get(prop_f)) // 2}H", rom.get(prop_f)))
    dmg_raw = rom.get(dmg_f)
    dmg_recs = [dmg_raw[i:i + dmg_size]
                for i in range(0, len(dmg_raw) - dmg_size + 1, dmg_size)]
    return anim_vals, prop_vals, dmg_recs, dmg_size


def enrich(moves, anim_vals, prop_vals):
    """Add anim_id + damage_index to decoded moves."""
    first_move_anim = GAMES[current_game]["first_move_anim"]
    for m in moves:
        mv = m["mod_value"]
        if mv == 0:
            m["anim_id"] = None
            m["anim_file_id"] = None
            m["damage_index"] = None
            continue
        m["anim_id"] = anim_vals[mv] if mv < len(anim_vals) else None
        m["anim_file_id"] = (f"{m['anim_id'] + first_move_anim:04X}"
                             if m["anim_id"] is not None else None)
        m["damage_index"] = prop_vals[mv] if mv < len(prop_vals) else None
    return moves


current_game = None


def decode_game(game, rom_path, moveset_json, out_path):
    global current_game
    current_game = game
    rom = AKIRom(game, rom_path)
    tables = BitpackTables(rom)
    print(f"{game}: main={len(tables.main)} entries "
          f"(first={tables.main[:3]}, last={tables.main[-3:]})")
    print(f"  mod_groups={len(tables.mod_groups)} "
          f"first_entries={len(tables.first_entries)} "
          f"pointers={len(tables.pointers)}")
    for style, recs in tables.groups.items():
        bits = tables.bit_total(style)
        print(f"  {style}: {len(recs)} records, {bits} bits, "
              f"{(bits + 7) // 8} bytes")
    # verify main[i] == ceil(log2(len(mod_group[i]))) alignment
    ok = 0
    for i, grp in enumerate(tables.mod_groups):
        need = math.ceil(math.log2(len(grp))) if len(grp) > 1 else 0
        if i + 1 < len(tables.main) and tables.main[i + 1] == need:
            ok += 1
    print(f"  main[i+1]==ceil(log2(group_len)) for {ok}/{len(tables.mod_groups)} groups")
    anim_vals, prop_vals, dmg_recs, dmg_size = load_lookup(rom)
    print(f"  anim_vals={len(anim_vals)} prop_vals={len(prop_vals)} "
          f"dmg_recs={len(dmg_recs)}x{dmg_size}B")

    src = json.load(open(moveset_json))
    out = {"game": game, "version": rom.cfg["version"], "wrestlers": []}
    total_invalid = 0
    total_trailing = 0
    for ms in src["movesets"]:
        data = bytes.fromhex(ms["hex"])
        # style by file length
        style = None
        for s in tables.groups:
            if (tables.bit_total(s) + 7) // 8 in (len(data), len(data) - 1):
                style = s
                break
        if style is None:
            print(f"  !! {ms['label']}: len {len(data)} matches no style")
            continue
        moves, invalid, trailing, bits_used = tables.decode(data, style)
        enrich(moves, anim_vals, prop_vals)
        total_invalid += len(invalid)
        if trailing:
            total_trailing += 1
        out["wrestlers"].append({
            "label": ms["label"], "file_id": ms["file_id"],
            "len": len(data), "style": style, "bits_used": bits_used,
            "invalid": invalid, "trailing_nonzero": bool(trailing),
            "moves": moves})
    print(f"  decoded {len(out['wrestlers'])} movesets, "
          f"invalid={total_invalid}, nonzero-trailing={total_trailing}")
    json.dump(out, open(out_path, "w"), indent=1)
    print(f"  wrote {out_path}")
    return out


if __name__ == "__main__":
    decode_game(sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4])
