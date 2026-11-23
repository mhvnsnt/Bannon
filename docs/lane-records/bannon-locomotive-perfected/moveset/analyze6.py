#!/usr/bin/env python3
"""Stage 6: stance params, recv pairs, tail-field distributions,
generator metadata meaning, 2K26 cover names."""
import json, os, re
from collections import Counter

WD = os.path.expanduser("~/workspace/bannon-locomotive-perfected/moveset")
AKI = os.path.expanduser("~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five")
TIER0 = os.path.expanduser("~/workspace/bannon-tier0-moves/aki-n64-five")
LIB2K = os.path.expanduser("~/workspace/bannon-2k26-movesets/out/library")

# 1. moveset params: Albert stance?
try:
    params = json.load(open(f"{TIER0}/nomercy-movesets-params.json"))
    print("params type:", type(params))
    s = json.dumps(params)
    print("mentions of Albert/0x246:",
          ("Albert" in s), ("0x246" in s), ("246" in s))
    if isinstance(params, dict):
        print("params keys sample:", list(params.keys())[:10])
        for k in params:
            if "albert" in str(k).lower() or "246" in str(k):
                print("HIT", k, json.dumps(params[k])[:800])
    elif isinstance(params, list):
        for e in params:
            if "albert" in json.dumps(e).lower()[:200]:
                print("HIT", json.dumps(e)[:1000])
except Exception as ex:
    print("params read failed:", ex)

# 2. move_library recv for Albert moves
lib = json.load(open(f"{AKI}/move_library.json"))["moves"]
by_name = {m["display_name"]: m for m in lib}
nm = json.load(open(f"{AKI}/nomercy/albert.json"))["moves"]
recv_found = 0
for m in nm:
    e = by_name.get(m["display_name"])
    if e and (e.get("recv") or e.get("recv_anim_file_id") or e.get("recv_clip")):
        recv_found += 1
        print("recv:", m["display_name"], "->",
              json.dumps({k: e.get(k) for k in e if "recv" in k.lower()}))
print(f"move_library recv entries for Albert moves: {recv_found}/{len(nm)}")
sample = by_name.get("Back Toss 01") or {}
print("move_library entry keys:", list(sample.keys()))
print(json.dumps(sample, indent=1)[:900])

# 3. tail-field distributions across the fill
r = json.load(open(f"{WD}/roster_movesets.json"))
sets = r["sets"]
print()
print("_stance values:", Counter(v.get("_stance") for v in sets.values()))
print("_gait values:", Counter(v.get("_gait") for v in sets.values()))
print("_gaitRun values:", Counter(v.get("_gaitRun") for v in sets.values()))
print("_gaitHurt values:", Counter(v.get("_gaitHurt") for v in sets.values()))
print("_taunts values:", Counter(v.get("_taunts") for v in sets.values()))
print("_style POWERHOUSE entries:",
      [k for k, v in sets.items() if v.get("_style") == "POWERHOUSE"])
print("_pbMajor values:", Counter(v.get("_pbMajor") for v in sets.values()))

# 4. what do _ownedConditional/_skippedConditional mean?
gen = open(os.path.expanduser(
    "~/workspace/bannon-upgrade/tools/moves/gen_roster_movesets.cjs")).read()
for term in ["ownedConditional", "skippedConditional", "_taunts"]:
    idxs = [m.start() for m in re.finditer(re.escape(term), gen)]
    print(f"\n{term}: {len(idxs)} mentions")
    for i in idxs[:3]:
        print("  ...", gen[max(0, i-160):i+160].replace("\n", " ")[:320])

# 5. 2K26 cover moves?
lib2 = json.load(open(f"{LIB2K}/2k26-moves.json"))["moves"]
names = {rec["display_name"] for rec in lib2 if rec.get("display_name")}
for pat in ["Lateral Press", "Leg Hook", "Jackknife", "Grapevine",
            "Crucifix Pin", "Sunset Flip", "Victory Roll", "Oklahoma Roll",
            "Inside Cradle", "Magistral", "Backslide", "O'Connor Roll",
            "Roll-Up", "Roll Up", "Prawn Hold"]:
    hits = sorted(n for n in names if pat.lower() in n.lower())
    print(f"{pat}: {hits[:6]}")
