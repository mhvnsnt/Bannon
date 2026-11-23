#!/usr/bin/env python3
"""Wave 2 — SDB / MyGM-stars name join.

Joins the 936 charIds in inputs/inventory.json against:
  - GMMode_stars.jsfb.json (MyGM stars table, 479 records): f3 = first/short
    name (string, always present), f5 = last name (string for 350, small-int
    marker for 129 = no last name in file), f2 = nickname string (26),
    f14 = hometown SDB id (resolves in ENG.sdb).
  - ENG.strings.json (decoded SDB, 112,310 strings): hometown lookup + name
    existence checks.

Outputs: wave2/output/sdb_name_join.json (one record per charId with the
wave-2 resolved name + source + confidence) and a printed summary.
"""
import json, os
from collections import Counter

W = "/home/hatch/workspace/bannon-2k26-model-audit"
DEC = "/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/decoded"
SDB = f"{W}/wave2/inputs"
os.makedirs(f"{W}/wave2/output", exist_ok=True)

inv = json.load(open(f"{W}/inputs/inventory.json"))["inventory"]
stars = json.load(open(f"{DEC}/GMMode_stars.jsfb.json"))
eng = json.load(open(f"{SDB}/ENG.strings.json"))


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
    star_by_id[cid] = {
        "first": g(r, "f3"),
        "last": g(r, "f5") if isinstance(g(r, "f5"), str) else None,
        "last_raw": g(r, "f5"),
        "nick": g(r, "f2") if isinstance(g(r, "f2"), str) else None,
        "hometown": eng.get(str(g(r, "f14"))) if g(r, "f14") else None,
    }

out = {}
stats = Counter()
mismatches = []
for k, v in inv.items():
    cid = int(k)
    s = star_by_id.get(cid)
    name = v.get("name")
    gm = v.get("gm_short_name")
    rec = {"char_id": cid, "inventory_name": name, "gm_short_name": gm,
           "in_myGM": v.get("in_myGM"), "has_moveset": v.get("has_moveset")}
    if s:
        rec["stars_first"] = s["first"]
        rec["stars_last"] = s["last"]
        rec["stars_nick"] = s["nick"]
        rec["hometown"] = s["hometown"]
        full = (s["first"] or "") + ((" " + s["last"]) if s["last"] else "")
        rec["stars_full"] = full or None
        # validate against inventory name where both exist
        if name and full and name.lower() != full.lower():
            mismatches.append((cid, name, full))
        if not name:
            if s["last"]:
                rec["wave2_name"] = full
                rec["wave2_source"] = "stars_f3+f5"
                stats["unnamed_unmasked_by_stars"] += 1
            else:
                rec["wave2_name"] = s["first"]
                rec["wave2_source"] = "stars_f3_only"
                stats["unnamed_first_only_by_stars"] += 1
        elif s["last"] and name and name.strip().lower() in (s["first"] or "").lower():
            # inventory name was first-name-only; stars adds the last name
            rec["wave2_name"] = full
            rec["wave2_source"] = "stars_last_added"
            stats["firstonly_unmasked_by_stars"] += 1
        else:
            rec["wave2_name"] = name
            rec["wave2_source"] = "inventory"
    else:
        rec["wave2_name"] = name
        rec["wave2_source"] = "inventory" if name else "still_unnamed"
        if not name:
            stats["still_unnamed"] += 1
    out[cid] = rec

# identity-status breakdown using wave-1 categories
named = sum(1 for v in inv.values() if v.get("name"))
unnamed = sum(1 for v in inv.values() if not v.get("name"))
firstonly = 0
for k, v in inv.items():
    if v.get("name"):
        cid = int(k)
        s = star_by_id.get(cid)
        if s and s["last"] and v["name"].strip().lower() == (s["first"] or "").lower():
            firstonly += 1
print("inventory named:", named, "unnamed:", unnamed)
print("stars records:", len(star_by_id))
print("inventory-name == stars-first-only (first-name-only w/ stars last):", firstonly)
print()
print("STATS:", dict(stats))
print()
print("mismatches inventory-name vs stars-full:", len(mismatches))
for m in mismatches[:40]:
    print("  ", m)
print()
print("unnamed charIds that ARE in stars (should be ~0):",
      sum(1 for k, v in inv.items() if not v.get("name") and int(k) in star_by_id))
print("named charIds NOT in stars:",
      sum(1 for k, v in inv.items() if v.get("name") and int(k) not in star_by_id))
print("first-name-only (inventory name, no stars last):")
n = 0
for k, v in inv.items():
    cid = int(k)
    s = star_by_id.get(cid)
    if v.get("name") and s and not s["last"] and v["name"].strip().lower() == (s["first"] or "").lower():
        print("  ", cid, v["name"], "| last_raw:", s["last_raw"], "| hometown:", s["hometown"])
        n += 1
print("  count:", n)

json.dump(out, open(f"{W}/wave2/output/sdb_name_join.json", "w"), indent=1)
print()
print("wrote wave2/output/sdb_name_join.json")
