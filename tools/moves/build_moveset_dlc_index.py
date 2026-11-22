#!/usr/bin/env python3
"""Build moveset_dlc_index.json — DLC + persona 2K26 movesets for Bannon.

Inputs (all read-only, all real game data — nothing invented):
- 2K26 CharMoveSetDataTable decode: bannon-2k26-movesets/out/library/roster-2k26.json
  (673 movesets, slots_assigned + curated_109_filled per charId)
- Stock audit inventory: bannon-2k26-stock-audit/inventory.json (936 charIds, names/years)
- PR #278 index: bannon-movesets-2k26-first/out/moveset_2k26_index.json (33 characters,
  51 charIds) — charIds already covered there are EXCLUDED here (no duplication).

Targets:
- Season 1 DLC: 1503 Mr. Iguana, 1504 El Hijo del Vikingo, 1505 Psycho Clown, 1506 Flammer
- Pre-order pack: 1500 Joe Hendry
- The 1400s persona range (every charId 1400-1500 with a moveset in the decode)
- Every other 2026-only charId with a moveset NOT already in the #278 index.

NOT in v1.06 (listed in the report, NOT in this index — never invented):
- Seasons 2-6 superstars + personas, Street Fighter pack, Persona Card packs, WM42 pack.
"""
import json
import re

W = "/home/hatch/workspace"
OUT = "/home/hatch/workspace/bannon-dlc-personas/movesets/moveset_dlc_index.json"

roster2k = json.load(open(f"{W}/bannon-2k26-movesets/out/library/roster-2k26.json"))
CHAR2K = {w["char_id"]: w for w in roster2k["wrestlers"]}
inventory = json.load(open(f"{W}/bannon-2k26-stock-audit/inventory.json"))["inventory"]
idx278 = json.load(open(f"{W}/bannon-movesets-2k26-first/out/moveset_2k26_index.json"))

covered278 = set()
for ch in idx278["characters"].values():
    for c in ch["char_ids"]:
        covered278.add(c["char_id"])

S1 = {1503: "Mr. Iguana", 1504: "El Hijo del Vikingo",
      1505: "Psycho Clown", 1506: "Flammer"}


def slug(name):
    s = re.sub(r"[^a-z0-9]+", "_", name.lower()).strip("_")
    return s or "unknown"


def pack_for(char_id, inv):
    if char_id in S1:
        return "Ringside Pass Season 1"
    if char_id == 1500:
        return "Joe Hendry Pack (pre-order bonus)"
    if 1400 <= char_id <= 1500:
        name = inv.get("name") or ""
        if "short name only" in name:
            return "Persona (MyFACTION — full name unresolved, SDB name pass pending)"
        return "Persona (era / MyFACTION)"
    return "Post-launch addition (2026-only titantron)"


characters = {}
skipped_covered = []
for char_id in sorted(CHAR2K):
    if char_id in covered278:
        skipped_covered.append(char_id)
        continue
    inv = inventory.get(str(char_id)) or {}
    years = inv.get("years") or []
    in_target = (
        char_id in S1
        or char_id == 1500
        or 1400 <= char_id <= 1500
        or years == [2026]
    )
    if not in_target:
        continue
    w = CHAR2K[char_id]
    name = (inv.get("name") or w.get("name") or f"charId {char_id}")
    name = name.replace(" (short name only)", "")
    key = slug(name)
    if key in characters:
        key = f"{key}_{char_id}"
    characters[key] = {
        "display": name,
        "real": name,
        "pack": pack_for(char_id, inv),
        "char_ids": [{
            "char_id": char_id,
            "name_2k26": inv.get("name") or w.get("name"),
            "slots_assigned": w["slots_assigned"],
            "curated_109_filled": w["curated_109_filled"],
            "moveset_file": w["file"],
        }],
    }

total_slots = sum(
    c["char_ids"][0]["slots_assigned"] for c in characters.values()
)
doc = {
    "_note": ("DLC + persona 2K26 moveset index for Bannon. Every charId is a REAL 2K26 "
              "moveset from CharMoveSetDataTable.jsfb (bf02), decoded in the 673-moveset "
              "library. No invented moves, no guessed names. Covers Ringside Pass Season 1 "
              "DLC, the Joe Hendry pre-order pack, the 1400s persona range, and other "
              "2026-only post-launch additions — EXCLUDING the 51 charIds already in "
              "moveset_2k26_index.json (PR #278). Seasons 2-6, the Street Fighter pack, "
              "the Persona Card packs and the WM42 pack are NOT in the v1.06 snapshot and "
              "are NOT in this index."),
    "generated": "2026-11-21",
    "source": ("WWE 2K26 CharMoveSetDataTable.jsfb (bf02) — 673 movesets; "
               "stock audit inventory (PR #234)"),
    "counts": {
        "characters": len(characters),
        "char_ids": len(characters),
        "slots_assigned": total_slots,
        "skipped_already_in_278_index": len(skipped_covered),
    },
    "characters": characters,
}

with open(OUT, "w") as f:
    json.dump(doc, f, indent=2, sort_keys=False)
    f.write("\n")

print(f"wrote {OUT}")
print(f"characters: {len(characters)}, slots: {total_slots}")
print(f"skipped (already in #278 index): {len(skipped_covered)} -> {sorted(skipped_covered)}")
from collections import Counter
print("by pack:", Counter(c["pack"] for c in characters.values()))
