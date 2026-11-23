#!/usr/bin/env python3
"""Stage 6b: params nested search (Albert stance), 2K26 cover names."""
import json, os

TIER0 = os.path.expanduser("~/workspace/bannon-tier0-moves/aki-n64-five")
LIB2K = os.path.expanduser("~/workspace/bannon-2k26-movesets/out/library")

params = json.load(open(f"{TIER0}/nomercy-movesets-params.json"))
print("top keys:", list(params.keys()))
ms = params.get("movesets", {})
print("movesets entries:", len(ms) if isinstance(ms, dict) else type(ms))
if isinstance(ms, dict):
    for k in ms:
        if "albert" in k.lower() or k == "0x246" or k == "246":
            print("ALBERT MOVESET PARAMS:", k, json.dumps(ms[k], indent=1)[:2500])
    # what do keys look like?
    print("sample keys:", list(ms.keys())[:8])
    # search values for albert
    for k, v in ms.items():
        if "albert" in json.dumps(v).lower()[:300]:
            print("VALUE HIT:", k, json.dumps(v)[:800])
pr = params.get("params", {})
print("params entries:", len(pr) if isinstance(pr, dict) else type(pr))

# 2K26 cover names
lib2 = json.load(open(f"{LIB2K}/2k26-moves.json"))["moves"]
by_name = {}
for rec in lib2:
    if rec.get("display_name"):
        by_name.setdefault(rec["display_name"], rec)
for pat in ["Lateral Press", "Leg Hook", "Jackknife", "Grapevine",
            "Crucifix Pin", "Sunset Flip", "Victory Roll", "Oklahoma Roll",
            "Inside Cradle", "Magistral", "Backslide", "O'Connor Roll",
            "Roll-Up", "Prawn Hold", "Cover"]:
    hits = sorted(n for n in by_name if pat.lower() in n.lower())
    print(f"{pat}: {hits[:8]}")
