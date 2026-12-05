#!/usr/bin/env python3
"""show_record.py — print the scan record for one or more slugs (or shipped paths).

Usage: show_record.py <slug-or-shipped> [...]
Prints gate C1/C2/C3 + values, probe flag/bands, poke status/count/
regions/diagnosis/worst garments, and any existing eyecheck verdict.
"""
import json, sys, csv, os

WD = os.path.dirname(os.path.abspath(__file__))
rows = {}
for l in open(os.path.join(WD, "results_merged.jsonl")):
    r = json.loads(l)
    rows[r["shipped"]] = r
slug2ship = {}
for r in csv.DictReader(open(os.path.join(WD, "render_list.csv"))):
    slug2ship[r["slug"]] = r["shipped"]
# slugs for the 2 unflagged files
slug2ship["pablo__pablo_minotaur"] = "assets/characters/pablo/pablo_minotaur.glb"
slug2ship["2k26__tank_shackle__tank_shackle"] = "assets/models/2k26/tank_shackle/tank_shackle.glb"
eye = {}
for l in open(os.path.join(WD, "eyecheck.jsonl")):
    e = json.loads(l)
    eye[e["shipped"]] = e


def show(key):
    ship = slug2ship.get(key, key)
    r = rows.get(ship)
    if not r:
        print(f"{key}: NO SCAN ROW")
        return
    g = r["gate"]
    c1d, c2d, c3d = g["c1_detail"], g["c2_detail"], g["c3_detail"]
    c1v = f"taper={c1d.get('taper')} dip={c1d.get('dip')} H={c1d.get('H')}" if "taper" in c1d else str(c1d)
    c2v = f"frac={c2d.get('shoulder_frac')}" if "shoulder_frac" in c2d else str(c2d)
    c3v = f"min={c3d.get('min_sum')} max={c3d.get('max_sum')} nbad={c3d.get('n_bad')}" if "min_sum" in c3d else str(c3d)
    print(f"== {ship}")
    print(f"   C1 {g['c1']} [{c1v}]  C2 {g['c2']} [{c2v}]  C3 {g['c3']} [{c3v}]")
    print(f"   probe {r['probe']['flag']} max={r['probe']['max_above_150']} worst={r['probe']['worst_band']}")
    p = r["poke"]
    if p["status"] == "EXPOSED":
        print(f"   poke EXPOSED n={p['n_exposed']} regions={p['regions']} diag={p['diagnosis']} worst={p['worst_garments']}")
    else:
        print(f"   poke {p['status']} {p.get('reason','')}")
    if ship in eye:
        print(f"   EYE: {eye[ship]['verdict']} fix={eye[ship]['fix']} :: {eye[ship]['notes'][:200]}")


for k in sys.argv[1:]:
    show(k)
