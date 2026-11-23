#!/usr/bin/env python3
"""Stage 2: WM2K cross-check (normalized names), NM slot-index meaning,
2K26 library gap-fillers (Baldo Bomb, pins), schema slot defs."""
import json, os, re
from collections import Counter

WD = os.path.expanduser("~/workspace/bannon-locomotive-perfected/moveset")
AKI = os.path.expanduser("~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five")
LIB2K = os.path.expanduser("~/workspace/bannon-2k26-movesets/out/library")
CLINK = os.path.expanduser("~/workspace/bannon-2k26-clip-link")

nm = json.load(open(f"{AKI}/nomercy/albert.json"))
wm = json.load(open(f"{AKI}/wm2k/albert.json"))

def norm(n):
    n = n.lower()
    n = re.sub(r"^(no mercy |wm2000 )", "", n)
    n = re.sub(r"\s*\d+\s*$", "", n)  # trailing numbers
    n = re.sub(r"[^a-z0-9 ]", "", n)
    return n.strip()

nm_norm = {norm(m["display_name"]): m["display_name"] for m in nm["moves"]}
wm_only, wm_shared = [], []
for m in wm["moves"]:
    (wm_shared if norm(m["display_name"]) in nm_norm else wm_only).append(m)
print(f"WM2K normalized: shared with NM: {len(wm_shared)}, WM2K-only: {len(wm_only)}")
print("WM2K-only (normalized):")
for m in wm_only:
    print(f"  {m['display_name']:42s} | {';'.join(m['categories'])[:50]:50s} | "
          f"{m['bannon_2k_row']} {m['bannon_2k_kind']} | fid {m['anim_file_id']}")
json.dump([m["display_name"] for m in wm_only],
          open(f"{WD}/_wm2k_only_norm.json", "w"), indent=1)

# NM slot-index field: what does 'slots' hold?
print()
print("NM slots field samples:")
slotvals = Counter()
for m in nm["moves"]:
    for s in m.get("slots", []):
        slotvals[s] += 1
print("distinct slot values:", sorted(slotvals.items())[:40])
print("moves with slots != [0]:",
      [m["display_name"] for m in nm["moves"] if m.get("slots") != [0]][:20])

# 2K26 library: Baldo Bomb + pins
print()
lib = json.load(open(f"{LIB2K}/2k26-moves.json"))["moves"]
by_name = {}
for rec in lib:
    if rec.get("display_name"):
        by_name.setdefault(rec["display_name"], []).append(rec)

def show(patterns):
    for pat in patterns:
        hits = [n for n in by_name if pat.lower() in n.lower()]
        print(f"-- '{pat}': {len(hits)} name hits")
        for n in sorted(hits)[:12]:
            for r in by_name[n][:2]:
                s = r["source"]
                print(f"   {n!r} lib={r['library_id']} move_id={s['move_id']} "
                      f"assigned_wrestlers={r['mapping_2k26']['assigned_wrestlers']} "
                      f"slots={r['mapping_2k26']['slot_range']}")

show(["Baldo Bomb", "Baldo", "Small Package", "School Boy", "Schoolboy",
      "Powerbomb", "Sit-Out Powerbomb", "Sitout Powerbomb"])

# clip linkage for candidate move_ids
link = json.load(open(f"{CLINK}/move-clip-linkage.json"))
print()
print("linkage entries:", len(link))
def linkcheck(names):
    for n in names:
        for r in by_name.get(n, []):
            mid = str(r["source"]["move_id"])
            e = link.get(mid)
            if e:
                print(f"  {n} move_id={mid}: status={e.get('status')} "
                      f"clips={len(e.get('clips', []))} file={e.get('clip_file')}")
            else:
                print(f"  {n} move_id={mid}: NO LINKAGE ENTRY")
linkcheck(["Baldo Bomb 1", "Baldo Bomb", "Small Package 1", "School Boy 1"])
