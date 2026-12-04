#!/usr/bin/env python3
"""Wave 2 — name join, pass 2: proper unmask counting.

Uses audit_w1.json identity_status (NAMED / FIRST_NAME_ONLY / UNNAMED) as the
wave-1 baseline, then measures what GMMode_stars.jsfb.json adds:
  - FIRST_NAME_ONLY + stars last name  -> UNMASKED (full name recovered)
  - FIRST_NAME_ONLY + no stars last    -> still first-only (mononym or missing)
  - UNNAMED + in stars                 -> (expected 0; stars == MyGM only)
Also dumps every real unmasking + every inventory/stars disagreement worth
a human look (nickname-vs-real-name cases like Road Dogg -> Jesse James).
"""
import json, re
from collections import Counter

W = "/home/hatch/workspace/bannon-2k26-model-audit"
DEC = "/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/decoded"

a1 = json.load(open(f"{W}/output/audit_w1.json"))
E = {x["char_id"]: x for x in a1["entries"]}
inv = json.load(open(f"{W}/inputs/inventory.json"))["inventory"]
stars = json.load(open(f"{DEC}/GMMode_stars.jsfb.json"))


def g(rec, f):
    v = rec["fields"].get(f)
    if v is None:
        return None
    if "str" in v:
        return v["str"]
    return v.get("u32", v.get("u16", v.get("u8")))


star_by_id = {}
for r in stars["root"]["fields"]["f0"]["vecTables"]["records"]:
    cid = g(r, "f0")
    f5 = g(r, "f5")
    star_by_id[cid] = {
        "first": g(r, "f3"),
        "last": f5 if isinstance(f5, str) else None,
        "last_raw": f5,
        "nick": g(r, "f2") if isinstance(g(r, "f2"), str) else None,
    }

def base_name(n):
    """Strip wave-1 markers/era suffixes: 'X (short name only)', 'X 97'."""
    n = re.sub(r"\s*\(short name only\)\s*$", "", n or "")
    n = re.sub(r"\s+\d{2}$", "", n)
    return n.strip()

stats = Counter()
unmasked = []       # (charId, old, new)
still_first = []    # (charId, name, last_raw)
disagree = []       # (charId, inventory, stars) — real-name vs gimmick etc.
for cid, x in sorted(E.items()):
    st = x.get("identity_status")
    s = star_by_id.get(cid)
    name = x.get("name")
    if st == "FIRST_NAME_ONLY":
        if s and s["last"]:
            full = f"{s['first']} {s['last']}"
            unmasked.append((cid, name, full))
            stats["firstonly_unmasked"] += 1
        elif s:
            still_first.append((cid, name, s["last_raw"]))
            stats["firstonly_still_first"] += 1
        else:
            stats["firstonly_not_in_stars"] += 1
    elif st == "UNNAMED":
        stats["unnamed_total"] += 1
        if s:
            stats["unnamed_in_stars"] += 1
    elif st == "NAMED":
        if s and s["last"]:
            full = f"{s['first']} {s['last']}"
            if base_name(name).lower() != full.lower():
                disagree.append((cid, name, full))

print("wave-1 identity counts:", Counter(x.get("identity_status") for x in E.values()))
print()
print("STATS:", dict(stats))
print()
print("=== UNMASKED (%d) ===" % len(unmasked))
for cid, old, new in unmasked:
    print(f"  {cid}: {old!r} -> {new!r}")
print()
print("=== STILL FIRST-ONLY (%d) ===" % len(still_first))
for cid, name, lr in still_first:
    print(f"  {cid}: {name!r} (last_raw={lr})")
print()
print("=== NAMED but stars disagrees (%d) ===" % len(disagree))
for cid, old, new in disagree:
    print(f"  {cid}: {old!r} -> stars: {new!r}")

json.dump({"unmasked": unmasked, "still_first": still_first,
           "disagree": disagree, "stats": dict(stats)},
          open(f"{W}/wave2/output/name_join_pass2.json", "w"), indent=1)
print()
print("wrote wave2/output/name_join_pass2.json")
