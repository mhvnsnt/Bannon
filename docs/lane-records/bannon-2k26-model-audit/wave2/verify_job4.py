#!/usr/bin/env python3
"""Wave 2 — field-level verification for the job-4 leads:
 1. Full OLM_DLC placeholder list from ENG.sdb.
 2. StarPhrases records for the 7 unnamed charIds (f0=charId, f2=SDB id).
 3. TeamsTable entries mentioning 106/2250/1238/556/480 + team-name fields.
 4. TronSetup records for unnamed charIds (f1=charId).
 5. WeightClassData for 288/264/276.
 6. TagFinisherData for 500/488/476.
 7. RefereeSelect dict shape + the 3 unresolvable f2 values vs Orion.
"""
import json, re

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
DEC = "/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/decoded"
eng = json.load(open(f"{BASE}/wave2/inputs/ENG.strings.json"))
orion = json.load(open(f"{BASE}/wave2/inputs/ENG_Orion.strings.json"))
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
by_id = {e["char_id"]: e for e in inv["entries"]}


def res(v):
    if v is None:
        return None
    if str(v) in eng:
        return eng[str(v)]
    if str(v) in orion:
        return "(ORION) " + orion[str(v)]
    return None


# --- 1. OLM_DLC placeholders
olm = sorted((k, v) for k, v in eng.items() if "OLM_DLC" in v)
print(f"== OLM_DLC placeholders: {len(olm)} ==")
for k, v in olm:
    print(f"  {k}: {v!r}")

# --- 2. StarPhrases for unnamed
sp = json.load(open(f"{DEC}/GMMode_DCGs_StarPhrases.jsfb.json"))
recs = sp if isinstance(sp, list) else sp.get("records", sp)
print(f"\n== StarPhrases: {len(recs)} records; unnamed charIds among them ==")
for r in recs:
    if not isinstance(r, dict):
        continue
    cid = r.get("f0")
    e = by_id.get(cid)
    if e and e["identity_status"] == "UNNAMED":
        print(f"  charId {cid}: f2={r.get('f2')} -> {res(r.get('f2'))!r}  full={r}")

# --- 3. TeamsTable
tt = json.load(open(f"{DEC}/Stable_TeamsTable.jsfb.json"))
trecs = tt if isinstance(tt, list) else tt.get("records", tt)
print(f"\n== TeamsTable: {len(trecs)} records; sample keys: "
      f"{list(trecs[0].keys()) if trecs else None} ==")
print("  sample record:", json.dumps(trecs[0])[:400] if trecs else None)
for r in trecs:
    if not isinstance(r, dict):
        continue
    vals = [v for v in r.values() if isinstance(v, int)]
    if any(v in (106, 2250, 1238, 556, 480) for v in vals):
        print(f"  team record mentioning target: {r}")
        # try resolving any big-int fields as SDB ids
        for k, v in r.items():
            if isinstance(v, int) and v > 100000:
                t = res(v)
                if t:
                    print(f"    {k}={v} -> {t!r}")

# --- 4. TronSetup for unnamed
ts = json.load(open(f"{DEC}/Entrances_SuperStarTronSetup.jsfb.json"))
tsrecs = ts if isinstance(ts, list) else ts.get("records", ts)
print(f"\n== TronSetup: {len(tsrecs)} records; unnamed charIds with a tron setup ==")
for r in tsrecs:
    if not isinstance(r, dict):
        continue
    cid = r.get("f1")
    e = by_id.get(cid)
    if e and e["identity_status"] == "UNNAMED":
        print(f"  charId {cid}: {r} (inventory has_titantron={e['has_titantron']})")

# --- 5. WeightClassData
wc = json.load(open(f"{DEC}/WeightClassData.jsfb.json"))
wcrecs = wc if isinstance(wc, list) else wc.get("records", wc)
print(f"\n== WeightClassData: {len(wcrecs)} records; sample: "
      f"{json.dumps(wcrecs[0])[:300] if wcrecs else None} ==")
for r in wcrecs:
    if not isinstance(r, dict):
        continue
    vals = [v for v in r.values() if isinstance(v, int)]
    if any(v in (288, 264, 276) for v in vals):
        print(f"  record mentioning 288/264/276: {r}")

# --- 6. TagFinisherData
tf = json.load(open(f"{DEC}/Roster_TagFinisherData.jsfb.json"))
tfrecs = tf if isinstance(tf, list) else tf.get("records", tf)
print(f"\n== TagFinisherData: {len(tfrecs)} records; sample: "
      f"{json.dumps(tfrecs[0])[:300] if tfrecs else None} ==")
for r in tfrecs:
    if not isinstance(r, dict):
        continue
    vals = [v for v in r.values() if isinstance(v, int)]
    if any(v in (500, 488, 476) for v in vals):
        print(f"  record mentioning 500/488/476: {r}")

# --- 7. RefereeSelect shape + unresolvable f2
rj = json.load(open(f"{DEC}/RefereeSelect.jsfb.json"))
print(f"\n== RefereeSelect top-level keys: {list(rj.keys()) if isinstance(rj, dict) else 'list'} ==")
if isinstance(rj, dict):
    for k, v in rj.items():
        print(f"  {k}: {type(v).__name__} len={len(v) if hasattr(v, '__len__') else v}")
    # find the records list
    recs7 = None
    for k, v in rj.items():
        if isinstance(v, list) and v and isinstance(v[0], dict):
            recs7 = v
            print(f"  records under key {k!r}: {len(v)}")
            break
    if recs7:
        for r in recs7:
            f2 = r.get("f2")
            if f2 is not None and str(f2) not in eng:
                print(f"  UNRESOLVED f2={f2} in Orion: {orion.get(str(f2))!r} record={r}")
