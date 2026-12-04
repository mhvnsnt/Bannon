#!/usr/bin/env python3
"""Parse WWE 2K26 .arenaprofile files (CakeView/Community Creations arena profiles)
into a decoded JSON catalog for Bannon.

Format (reverse-engineered 2026-11-20 from 37 real profiles across 5 mod packs):
  single-line CSV, "ProfileStart,<fields...>;" — 58 fields, or 56 for the
  WM42 pack (which omits the last two fields). CRLF line endings.

Field map (index: meaning [confidence]):
   0  magic "ProfileStart" [certain]
   1  arena slot ID (181-189 byRev, 801-824 ERAS, 990-993 WM42, "" = unslotted) [certain]
   2  base template: DEFAULT / NXT / SMALL VENUE / GM METLIFE [certain]
   3  arena name — literal string, or a u32 string-table id (sequential
      negative ids 4294957xxx, or scattered u32s) [certain-ish; id unresolved]
   4-10  seven u64 asset hashes (opaque; NOT FNV-1a/1 of 2K19 part names) [opaque]
  11-25  six part slots: (slot, hash) pairs; slot 1 carries a 2nd hash [13],
         slot 6 is followed by 2 extra hashes [24][25] [structure certain]
  26  menu image index 1-12 [likely — 2K22 guide lists 12 menu images]
  27  announcer: MIKE ROME / ALICIA TAYLOR / DISABLED [certain]
  28-32  five boolean flags (28 always true; JCW all true) [unknown]
  33  logo style: NONE / CLASSIC WWE LOGO / CURRENT WWE LOGO [certain]
  34  show/brand: RAW / SMACKDOWN / WRESTLEMANIA / PPV / MAIN EVENT [certain]
  35  venue size: NORMAL / LARGE VENUE [certain]
  36  era filter: GOLDEN ERA / NONE [likely]
  37  boolean flag (JCW true) [unknown]
  38  logo position: NONE / TOP RIGHT [likely]
  39-41  three boolean flags (41 true on NG/RTW/WM42/GM) [unknown]
  42  variant-of slot: NIGHT profiles link their AFTERNOON base (991->990,
      992->993); 0 = standalone [certain — verified on both WM42 pairs]
  43  (empty) [unknown]
  44-45  false [unknown]
  46  (empty) [unknown]
  47  boolean (true: EC2026, GM_CONSTRUCT) [unknown]
  48  u64 shared-asset hash (byRev + ERAS sets; empty elsewhere) [opaque]
  49-55  seven boolean flags (54 true on NG/RTW/WM42) [unknown]
  56  number: ERAS=55, JCW=44, else 0; ABSENT in 56-field WM42 variant [unknown]
  57  final boolean (GM true, else false) + ';' terminator; ABSENT in WM42 [unknown]

Usage: python3 arenaprofile_parser.py <profiles-dir> <out.json>
"""
import glob
import json
import os
import sys

EXPECTED_FIELDS = (56, 58)


def parse_profile(text):
    text = text.strip()
    if text.endswith(";"):
        text = text[:-1]
    fields = text.split(",")
    if len(fields) not in EXPECTED_FIELDS:
        raise ValueError(f"unexpected field count {len(fields)} (want 56 or 58)")
    if fields[0] != "ProfileStart":
        raise ValueError(f"bad magic {fields[0]!r}")

    def u64(v):
        return int(v) if v.isdigit() else None

    def boolean(v):
        return True if v == "true" else False if v == "false" else None

    part_slots = []
    # slots at 11,14,16,18,20,22 with hashes at 12,15,17,19,21,23
    for slot_i, hash_i in ((11, 12), (14, 15), (16, 17), (18, 19), (20, 21), (22, 23)):
        part_slots.append({
            "slot": int(fields[slot_i]) if fields[slot_i].isdigit() else None,
            "hash": u64(fields[hash_i]),
        })
    return {
        "slot_id": int(fields[1]) if fields[1].isdigit() else None,
        "template": fields[2] or None,
        "name": fields[3] or None,
        "name_is_id": fields[3].isdigit(),
        "part_hashes": [u64(v) for v in fields[4:11]],
        "part_slots": part_slots,
        "extra_hashes": {"after_slot1": u64(fields[13]),
                         "after_slot6": [u64(fields[24]), u64(fields[25])]},
        "menu_image": int(fields[26]) if fields[26].isdigit() else None,
        "announcer": fields[27] or None,
        "flags_a": [boolean(v) for v in fields[28:33]],
        "logo": fields[33] or None,
        "show": fields[34] or None,
        "venue_size": fields[35] or None,
        "era": fields[36] or None,
        "flag_b": boolean(fields[37]),
        "logo_position": fields[38] or None,
        "flags_c": [boolean(v) for v in fields[39:42]],
        "variant_of_slot": int(fields[42]) if fields[42].isdigit() else None,
        "field_43": fields[43] or None,
        "flags_d": [boolean(v) for v in fields[44:46]],
        "field_46": fields[46] or None,
        "flag_e": boolean(fields[47]),
        "shared_hash": u64(fields[48]),
        "flags_f": [boolean(v) for v in fields[49:56]],
        # 56-field variant (WM42) omits these two:
        "field_56": int(fields[56]) if len(fields) > 56 and fields[56].isdigit() else None,
        "flag_final": boolean(fields[57]) if len(fields) > 57 else None,
        "field_count": len(fields),
        "raw": fields,
    }


def display_name(path, parsed):
    """Best human name: literal name field, else the filename stem."""
    if parsed["name"] and not parsed["name_is_id"]:
        return parsed["name"]
    stem = os.path.basename(path).replace(".arenaprofile", "")
    # strip ERAS _NNN slot suffix and byRev author tags
    import re
    stem = re.sub(r"_\d{3}$", "", stem)
    stem = stem.replace("_byRev", "").replace("byRev", "").replace("&TheImmortal", "")
    stem = stem.replace("_", " ").strip()
    if stem.startswith("MF "):
        stem = stem[3:]
    return stem


def main():
    src_dir, out_path = sys.argv[1], sys.argv[2]
    files = sorted(glob.glob(os.path.join(src_dir, "**", "*.arenaprofile"), recursive=True))
    catalog = {"source": "WWE 2K26 community arena mods (prowrestlingmods.io)",
               "format": ".arenaprofile single-line CSV (ProfileStart, 56/58 fields)",
               "profiles": []}
    for path in files:
        text = open(path, encoding="utf-8", errors="replace").read()
        if not text.strip():
            print(f"SKIP empty: {path}")
            continue
        try:
            parsed = parse_profile(text)
        except ValueError as exc:
            print(f"FAIL {path}: {exc}")
            continue
        pack = os.path.basename(os.path.dirname(os.path.dirname(path)))
        if pack == "raw":
            pack = os.path.basename(os.path.dirname(path))
        catalog["profiles"].append({
            "file": os.path.basename(path),
            "pack": pack,
            "display_name": display_name(path, parsed),
            **parsed,
        })
    with open(out_path, "w", encoding="utf-8") as fh:
        json.dump(catalog, fh, indent=1, ensure_ascii=False)
    print(f"wrote {len(catalog['profiles'])} profiles -> {out_path}")


if __name__ == "__main__":
    main()
