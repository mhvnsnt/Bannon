#!/usr/bin/env python3
"""Wave 2 — verification take 3:
 1. TeamsTable nested tables (fix: handle {"table": {...}} wrappers) — dump
    the 106 record + all 40 teams' anchors/members/name SDB ids.
 2. TronSetup f0 vs f1: how often do they differ, and what is f0?
 3. RefereeSelect: how many records have f2 absent (None)?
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
        if "table" in v:
            return flat_value(v["table"])
        if "vecTables" in v:
            recs = v["vecTables"].get("records", [])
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
    if isinstance(v, list):
        return [flat_value(x) for x in v]
    return v


def flat_record(rec):
    f = rec.get("fields", {})
    return {k: flat_value(v) for k, v in f.items()}


def load_records(fn):
    d = json.load(open(f"{DEC}/{fn}"))
    def find_recs(node):
        if isinstance(node, dict):
            if "records" in node and isinstance(node["records"], list):
                return node["records"]
            for v in node.values():
                r = find_recs(v)
                if r is not None:
                    return r
        return None
    raw = find_recs(d["root"])
    if raw is None:
        return [flat_record(d["root"])]
    return [flat_record(r) for r in raw]


def label(cid):
    e = by_id.get(cid)
    if e is None:
        return f"?{cid}"
    if e.get("name"):
        return f"{cid} {e['name']}"
    return f"{cid} [UNNAMED]"


# --- 1. TeamsTable full dump
tt = load_records("Stable_TeamsTable.jsfb.json")
print(f"== TeamsTable: {len(tt)} teams ==")
for r in tt:
    print(" ", json.dumps(r))
    # resolve any big ints as SDB ids
    def walk(o):
        if isinstance(o, int) and o > 100000:
            t = res(o)
            if t:
                print(f"    SDB {o} -> {t!r}")
        elif isinstance(o, dict):
            for v in o.values():
                walk(v)
        elif isinstance(o, list):
            for v in o:
                walk(v)
    walk(r)

# --- 2. TronSetup f0 vs f1
ts = load_records("Entrances_SuperStarTronSetup.jsfb.json")
diff = [(r.get("f0"), r.get("f1")) for r in ts if r.get("f0") != r.get("f1")]
print(f"\n== TronSetup: {len(ts)} records, f0!=f1 in {len(diff)} ==")
for f0, f1 in diff:
    print(f"  f0={label(f0)} f1={label(f1)}")

# --- 3. RefereeSelect f2 absent?
rj = load_records("RefereeSelect.jsfb.json")
none_f2 = [r for r in rj if r.get("f2") is None]
print(f"\n== RefereeSelect: {len(rj)} records, f2 absent (None): {len(none_f2)} ==")
for r in none_f2:
    print("  ", r)
