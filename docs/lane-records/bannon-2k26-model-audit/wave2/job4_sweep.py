#!/usr/bin/env python3
"""Wave 2 job 4 — sweep:
 1. Cutscene/Lights numeric folders vs the charId list (are they charIds?).
 2. bf02/bf50 catalog odd paths.
 3. The 3 unresolvable RefereeSelect f2 values vs ENG_Orion.
 4. Decoded .jsfb tables: which ones reference the unnamed charIds
    (152 NEW_CHARACTER + 42 ENTRANCE + 7 SYSTEM + 65535)?
 5. SDB secret-content mining: DUMMY/TBD/TEST/CUT/UNUSED + dev-name strings.
"""
import gzip, json, re
from collections import Counter

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
DEC = "/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/decoded"

# --- 1. Lights folders vs charIds
cat = json.load(gzip.open(f"{BASE}/inputs/bakedfile01-catalog.json.gz", "rt"))
lights = sorted({int(n.split("/")[2]) for n in (r["name"] for r in cat)
                 if n.startswith("Cutscene/Lights/") and n.split("/")[2].isdigit()})
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
inv_ids = {e["char_id"] for e in inv["entries"]}
by_id = {e["char_id"]: e for e in inv["entries"]}
in_inv = [x for x in lights if x in inv_ids]
print(f"Cutscene/Lights folders: {len(lights)}; matching inventory charIds: {len(in_inv)}")
print(f"  range {min(lights)}-{max(lights)}; sample: {lights[:20]}")
print(f"  NOT in inventory: {[x for x in lights if x not in inv_ids][:20]}")
# do the lights ids look like cutscene ids instead? check overlap with CutsceneAssembly ids
csa = {int(r["name"].rsplit("/", 1)[-1].split(".")[0])
       for r in cat if r["name"].startswith("Cutscene/CutsceneAssembly/")}
print(f"  overlapping CutsceneAssembly ids: {len(set(lights) & csa)}")
# name a few lights ids
for x in lights[:12]:
    e = by_id.get(x)
    print(f"    Lights/{x}: {e['name'] if e else '(not a charId)'}")

# --- 2. bf02/bf50 odd paths
for bf in ("bakedfile02", "bakedfile50"):
    c2 = json.load(gzip.open(f"{BASE}/inputs/{bf}-catalog.json.gz", "rt"))
    names2 = [r["name"] for r in c2]
    print(f"\n{bf}: {len(c2)} files; top dirs: {Counter(n.split('/')[0] for n in names2).most_common(8)}")
    for kw in ("test", "debug", "dummy", "tbd", "proto", "unused", "old"):
        hits = [n for n in names2 if kw in n.lower()]
        if hits:
            print(f"  {kw}: {len(hits)} e.g. {hits[:3]}")

# --- 3. RefereeSelect unresolvable f2 vs Orion
eng = json.load(open(f"{BASE}/wave2/inputs/ENG.strings.json"))
orion = json.load(open(f"{BASE}/wave2/inputs/ENG_Orion.strings.json"))
refs_raw = json.load(open(f"{DEC}/RefereeSelect.jsfb.json"))
refs = refs_raw if isinstance(refs_raw, list) else refs_raw.get("records", [])
print(f"RefereeSelect shape: {type(refs_raw).__name__}, "
      f"{'records key' if isinstance(refs_raw, dict) else 'plain list'}")
unres = []
for r in refs:
    if not isinstance(r, dict):
        continue
    f2 = r.get("f2")
    if f2 is not None and str(f2) not in eng:
        unres.append(r)
print(f"\nRefereeSelect records: {len(refs)}; f2 not in ENG: {len(unres)}")
for r in unres:
    f2 = r.get("f2")
    print(f"  f2={f2} in Orion: {orion.get(str(f2))!r} full record: {r}")

# --- 4. decoded tables referencing unnamed charIds
unnamed = {e["char_id"] for e in inv["entries"] if e["identity_status"] == "UNNAMED"}
unnamed.add(65535)
import os
print(f"\n== decoded tables mentioning unnamed charIds (n={len(unnamed)}) ==")
for fn in sorted(os.listdir(DEC)):
    if not fn.endswith(".json"):
        continue
    try:
        data = json.load(open(os.path.join(DEC, fn)))
    except Exception as ex:
        print(f"  {fn}: LOAD FAIL {ex}")
        continue
    # collect all ints in the file (recursively, cheaply via text scan of values)
    found = Counter()
    def walk(o):
        if isinstance(o, int) and o in unnamed:
            found[o] += 1
        elif isinstance(o, dict):
            for v in o.values():
                walk(v)
        elif isinstance(o, list):
            for v in o:
                walk(v)
    walk(data)
    if found:
        print(f"  {fn}: {dict(found)}")
    else:
        print(f"  {fn}: (no unnamed charIds)")

# --- 5. SDB secret mining
print("\n== SDB secret-content mining (ENG) ==")
pats = {
    "DUMMY": re.compile(r"DUMMY", re.I),
    "TBD": re.compile(r"\bTBD\b", re.I),
    "TEST": re.compile(r"\bTEST\b", re.I),
    "UNUSED": re.compile(r"UNUSED", re.I),
    "CUT_": re.compile(r"\bCUT\b", re.I),
    "PLACEHOLDER": re.compile(r"PLACEHOLDER", re.I),
    "NOT_IN_GAME": re.compile(r"NOT IN GAME|NOT USED|DO NOT USE", re.I),
    "DEV": re.compile(r"\bDEV\b", re.I),
}
for label, pat in pats.items():
    hits = [(k, v) for k, v in eng.items() if pat.search(v)]
    print(f"  {label}: {len(hits)}")
    for k, v in hits[:15]:
        print(f"    {k}: {v!r}")
# DUMMY strings full census
dummies = sorted(v for v in eng.values() if v.startswith("DUMMY"))
print(f"\n  DUMMY* strings total: {len(dummies)}; distinct: {len(set(dummies))}")
print("  distinct DUMMY strings:", sorted(set(dummies))[:40])
