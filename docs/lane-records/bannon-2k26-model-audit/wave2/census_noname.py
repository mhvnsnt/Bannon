#!/usr/bin/env python3
"""Wave 2 — census the 85 unnamed slots whose profiles carry no name.

Sub-classes:
  - skeleton (olen=92, no h/w, f52=1): reserved empty slots
  - partial dummy (some DUMMY_* fields present)
  - f12 handle only (e.g. @TBDWrestling)
  - real body (height + weight present, no name) -> moveset-signature targets
Also census f12 handles across ALL profiles for other TBD/placeholder handles.
"""
import json
from collections import Counter

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
prof = {p["char_id"]: p for p in json.load(open(f"{BASE}/wave2/output/profile_names.json"))}
join = json.load(open(f"{BASE}/wave2/output/profile_name_join.json"))
by_id = {e["char_id"]: e for e in inv["entries"]}

noname = join["unnamed_new_no_name"]
print(f"no-name unnamed: {len(noname)}")
groups = {"skeleton": [], "partial_dummy": [], "handle_only": [], "real_body": [], "other": []}
for cid in noname:
    p = prof[cid]
    h, w = p.get("height_cm"), p.get("weight_lbs")
    f12 = (p.get("f12") or {}).get("text")
    dummy_fields = [fi for fi in (7, 8, 9, 10, 11, 36)
                    if (p.get(f"f{fi}") or {}).get("text", "").startswith("DUMMY")]
    if dummy_fields:
        groups["partial_dummy"].append((cid, dummy_fields, f12))
    elif f12:
        groups["handle_only"].append((cid, f12, h, w))
    elif h is not None and w is not None:
        groups["real_body"].append((cid, h, w, p.get("f39"), p.get("olen")))
    elif p.get("olen") == 92 and h is None and w is None:
        groups["skeleton"].append(cid)
    else:
        groups["other"].append((cid, h, w, p.get("olen"), p.get("f39"), p.get("f52")))
for g, items in groups.items():
    print(f"\n== {g}: {len(items)} ==")
    for it in items:
        print("  ", it)

# movesets for the real-body + handle_only + partial_dummy groups
print("\n== moveset status for non-skeleton no-name slots ==")
for g in ("partial_dummy", "handle_only", "real_body", "other"):
    for it in groups[g]:
        cid = it[0]
        e = by_id[cid]
        print(f"  {cid} ({g}): moveset={e['has_moveset']} slots={e.get('moveset_slots_assigned')} "
              f"titantron={e['has_titantron']} myGM={e['in_myGM']} model={e['model_status']}")

# f12 handle census across all profiles
print("\n== all f12 handles containing TBD/DUMMY/TEST/PLACEHOLDER ==")
for cid, p in sorted(prof.items()):
    f12 = (p.get("f12") or {}).get("text")
    if f12 and any(k in f12.upper() for k in ("TBD", "DUMMY", "TEST", "PLACEHOLDER", "XXX", "TODO")):
        print(f"  {cid}: {f12!r}")
# distinct f12 count + how many profiles lack f12 entirely
n_f12 = sum(1 for p in prof.values() if (p.get("f12") or {}).get("text"))
print(f"\nprofiles with an f12 handle: {n_f12}/{len(prof)}")

# save
json.dump({g: [list(x) if isinstance(x, tuple) else x for x in items]
           for g, items in groups.items()},
          open(f"{BASE}/wave2/output/noname_census.json", "w"), indent=1)
print("\nwrote wave2/output/noname_census.json")
