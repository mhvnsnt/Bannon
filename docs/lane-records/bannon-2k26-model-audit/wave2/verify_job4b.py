#!/usr/bin/env python3
"""Wave 2 — field-level verification, take 2 (correct decoded-file accessor).

Decoded .jsfb.json shape:
  {"file","bytes","ident","rootOffset","root": {"$table","$osize",
   "fields": {"f0": {"vecTables": {"count":N,"records":[...]}}}}}
Each record: {"$table","$osize","fields": {"f0": {"u16": v}, "f2": {"u32": v,...}}}
This flattens each record's fields to plain scalars where possible.
"""
import json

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


def flat_value(v):
    """Flatten one decoded field value to a scalar or a compact marker."""
    if isinstance(v, dict):
        if "u16" in v:
            return v["u16"]
        if "u32" in v:
            return v["u32"]
        if "i32" in v:
            return v["i32"]
        if "u8" in v:
            return v["u8"]
        if "str" in v:
            return v["str"]
        if "vecTables" in v:
            vt = v["vecTables"]
            recs = vt.get("records", [])
            return [flat_record(r) for r in recs]
        if "vecU16" in v:
            return v["vecU16"]
        if "vecU32" in v:
            return v["vecU32"]
        if "vecU8" in v:
            return v["vecU8"]
        if "fields" in v:
            return flat_record(v)
        return f"<{','.join(sorted(v.keys()))}>"
    return v


def flat_record(rec):
    f = rec.get("fields", {})
    return {k: flat_value(v) for k, v in f.items()}


def load_records(fn):
    d = json.load(open(f"{DEC}/{fn}"))
    root = d["root"]
    # find the records list: root.fields.<fN>.vecTables.records (first found)
    def find_recs(node):
        if isinstance(node, dict):
            if "records" in node and isinstance(node["records"], list):
                return node["records"]
            for v in node.values():
                r = find_recs(v)
                if r is not None:
                    return r
        return None
    raw = find_recs(root)
    if raw is None:
        # root itself may be the single record
        return [flat_record(root)]
    return [flat_record(r) for r in raw]


# --- 2. StarPhrases for unnamed
sp = load_records("GMMode_DCGs_StarPhrases.jsfb.json")
print(f"== StarPhrases: {len(sp)} records ==")
for r in sp:
    cid = r.get("f0")
    e = by_id.get(cid)
    if e and e["identity_status"] == "UNNAMED":
        print(f"  charId {cid}: {r} -> phrase: {res(r.get('f2'))!r}")

# --- 3. TeamsTable
tt = load_records("Stable_TeamsTable.jsfb.json")
print(f"\n== TeamsTable: {len(tt)} records; sample: {tt[0] if tt else None} ==")
for r in tt:
    vals = [v for v in r.values() if isinstance(v, int)]
    if any(v in (106, 2250, 1238, 556, 480) for v in vals):
        print(f"  team record: {r}")
        for k, v in r.items():
            if isinstance(v, int) and v > 100000:
                t = res(v)
                if t:
                    print(f"    {k}={v} -> {t!r}")

# --- 4. TronSetup for unnamed
ts = load_records("Entrances_SuperStarTronSetup.jsfb.json")
print(f"\n== TronSetup: {len(ts)} records; unnamed charIds with a tron setup ==")
for r in ts:
    cid = r.get("f1")
    e = by_id.get(cid)
    if e and e["identity_status"] == "UNNAMED":
        print(f"  charId {cid}: {r} (inventory has_titantron={e['has_titantron']})")

# --- 5. WeightClassData
wc = load_records("WeightClassData.jsfb.json")
print(f"\n== WeightClassData: {len(wc)} records; sample: {wc[0] if wc else None} ==")
for r in wc:
    vals = [v for v in r.values() if isinstance(v, int)]
    if any(v in (288, 264, 276) for v in vals):
        print(f"  record mentioning 288/264/276: {r}")

# --- 6. TagFinisherData
tf = load_records("Roster_TagFinisherData.jsfb.json")
print(f"\n== TagFinisherData: {len(tf)} records; sample: {tf[0] if tf else None} ==")
for r in tf:
    vals = [v for v in r.values() if isinstance(v, int)]
    if any(v in (500, 488, 476) for v in vals):
        print(f"  record mentioning 500/488/476: {r}")

# --- 7. RefereeSelect unresolvable f2
rj = load_records("RefereeSelect.jsfb.json")
print(f"\n== RefereeSelect: {len(rj)} records ==")
n_unres = 0
for r in rj:
    f2 = r.get("f2")
    if f2 is not None and str(f2) not in eng:
        n_unres += 1
        print(f"  UNRESOLVED f2={f2} in Orion: {orion.get(str(f2))!r} record={r}")
print(f"  total f2-not-in-ENG: {n_unres}")
