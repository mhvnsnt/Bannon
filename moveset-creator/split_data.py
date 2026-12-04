#!/usr/bin/env python3
"""Split moveset-data.json into roster.json + library.json for fast first paint.

- roster.json: meta + categories + wrestlers (~130KB) — loads first, renders the
  roster picker immediately.
- library.json: moves dict (~780KB) — loads in the background; the move browser
  waits for it (brief inline "loading" only if opened early).
Regen: re-run after build_data.py regenerates moveset-data.json, then re-copy
both files into app/data/ before deploying.
Usage: python3 split_data.py
"""
import json, os

SRC = os.path.expanduser("~/workspace/moveset-creator/data/moveset-data.json")
OUT = os.path.expanduser("~/workspace/moveset-creator-v2/app/data")
os.makedirs(OUT, exist_ok=True)

d = json.load(open(SRC))
roster = {"meta": d["meta"], "categories": d["categories"], "wrestlers": d["wrestlers"]}
library = {"moves": d["moves"]}
json.dump(roster, open(os.path.join(OUT, "roster.json"), "w"), separators=(",", ":"))
json.dump(library, open(os.path.join(OUT, "library.json"), "w"), separators=(",", ":"))

for f in ("roster.json", "library.json"):
    p = os.path.join(OUT, f)
    print(f, os.path.getsize(p), "bytes")
# sanity: counts match the source
assert len(roster["wrestlers"]) == 47, len(roster["wrestlers"])
assert len(library["moves"]) == 4719, len(library["moves"])
assert len(roster["categories"]) == 14
# every slotted move id resolves in the library
missing = set()
for w in roster["wrestlers"]:
    for mid in list(w["slots"].values()) + list(w.get("unslotted") or []):
        if mid not in library["moves"]:
            missing.add(mid)
assert not missing, missing
print("OK: 47 wrestlers, 4719 moves, all slot/unslotted ids resolve")
