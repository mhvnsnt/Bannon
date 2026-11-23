#!/usr/bin/env python3
"""Wave 2 — blob-slot moveset status + empty-moveset census.

Regenerates the tail of moveset_signatures.py output (lost when /tmp was
wiped) and counts how many of the 673 moveset records are EMPTY (0 slots).
Writes to the workdir, never /tmp.
"""
import json

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
ms = {m["char_id"]: m for m in json.load(
    open("/home/hatch/workspace/bannon-2k26-movesets/out/movesets_raw.json"))}
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
join = json.load(open(f"{BASE}/wave2/output/profile_name_join.json"))
by_id = {e["char_id"]: e for e in inv["entries"]}

empty = [cid for cid, m in ms.items() if len(m["slots"]) == 0]
print(f"moveset records: {len(ms)}; EMPTY (0 slots): {len(empty)} -> {sorted(empty)}")
for cid in sorted(empty):
    e = by_id.get(cid)
    print(f"  {cid}: {e['name'] if e else '?'} ({e['identity_status'] if e else '?'})")

print("\nblob (empty profile) slots — moveset status:")
for cid in sorted(join["unnamed_new_blob"]):
    e = by_id[cid]
    m = ms.get(cid)
    print(f"  {cid}: moveset={e['has_moveset']} slots={e.get('moveset_slots_assigned')} "
          f"raw_slots={len(m['slots']) if m else None} "
          f"titantron={e['has_titantron']} myGM={e['in_myGM']}")

# skeleton slots (35) moveset status
print("\nskeleton (olen=92, no data) slots — moveset status:")
census = json.load(open(f"{BASE}/wave2/output/noname_census.json"))
for cid in census["skeleton"]:
    e = by_id[cid]
    print(f"  {cid}: moveset={e['has_moveset']} slots={e.get('moveset_slots_assigned')}")

json.dump({"empty_movesets": sorted(empty)},
          open(f"{BASE}/wave2/output/empty_movesets.json", "w"), indent=1)
print("\nwrote wave2/output/empty_movesets.json")
