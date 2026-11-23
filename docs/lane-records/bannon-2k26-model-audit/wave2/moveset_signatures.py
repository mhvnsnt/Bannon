#!/usr/bin/env python3
"""Wave 2 — moveset-signature identification for the unnamed slots.

Loads movesets_raw.json (673 movesets x 358 slots). For each moveset, builds
a signature = frozenset of (slot, move_id) pairs + the finisher-region move
ids. Then:
 1. Clusters IDENTICAL movesets (same full signature) — a nameless slot whose
    moveset is byte-identical to a named wrestler's is that wrestler's
    duplicate/era variant (or a shared template).
 2. Reports the unnamed slots' cluster membership: named twin / template
    group / unique.
 3. Reports blob-slot moveset status from the inventory.
"""
import json, hashlib
from collections import defaultdict

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
ms = json.load(open("/home/hatch/workspace/bannon-2k26-movesets/out/movesets_raw.json"))
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
prof = {p["char_id"]: p for p in json.load(open(f"{BASE}/wave2/output/profile_names.json"))}
join = json.load(open(f"{BASE}/wave2/output/profile_name_join.json"))
by_id = {e["char_id"]: e for e in inv["entries"]}

print(f"movesets loaded: {len(ms)}")

# signature: sorted (slot, mid) pairs hashed
sigs = {}
for m in ms:
    pairs = tuple(sorted((s["s"], s["mid"]) for s in m["slots"]))
    sigs[m["char_id"]] = hashlib.md5(repr(pairs).encode()).hexdigest()[:12]

clusters = defaultdict(list)
for cid, sig in sigs.items():
    clusters[sig].append(cid)
multi = {s: c for s, c in clusters.items() if len(c) > 1}
print(f"distinct moveset signatures: {len(clusters)}; multi-member clusters: {len(multi)}")
print(f"movesets in multi clusters: {sum(len(c) for c in multi.values())}")

# name lookup: inventory name if NAMED/FIRST, else profile name if any
def label(cid):
    e = by_id.get(cid)
    if e is None:
        return f"?{cid} (not in inventory)"
    if e["identity_status"] in ("NAMED", "FIRST_NAME_ONLY"):
        return f"{cid} {e['name']}"
    p = prof.get(cid)
    if p and not p.get("blob"):
        for fi in ("f7", "f9", "f11", "f36", "f10"):
            v = p.get(fi)
            if v and v.get("text") and not v["text"].startswith("DUMMY"):
                return f"{cid} [profile: {v['text']}]"
    return f"{cid} [UNNAMED]"


print("\n== multi-member moveset clusters (identical movesets) ==")
for sig, cids in sorted(multi.items(), key=lambda kv: -len(kv[1])):
    print(f"  cluster {sig} n={len(cids)}: " + " | ".join(label(c) for c in sorted(cids)))

# unnamed slots with movesets: which cluster are they in?
unnamed_ids = set()
for e in inv["entries"]:
    if e["identity_status"] == "UNNAMED":
        unnamed_ids.add(e["char_id"])
print("\n== unnamed charIds WITH movesets: cluster status ==")
for cid in sorted(unnamed_ids):
    if cid not in sigs:
        continue
    sig = sigs[cid]
    mates = sorted(c for c in clusters[sig] if c != cid)
    mate_labels = [label(c) for c in mates]
    e = by_id[cid]
    print(f"  {cid} ({e['category']}, {len(ms[[m['char_id'] for m in ms].index(cid)]['slots'])} slots): "
          f"mates={mate_labels if mate_labels else 'UNIQUE'}")

# blob slots moveset status
print("\n== blob (empty profile) slots: moveset status ==")
for cid in sorted(join["unnamed_new_blob"]):
    e = by_id[cid]
    print(f"  {cid}: moveset={e['has_moveset']} slots={e.get('moveset_slots_assigned')} "
          f"titantron={e['has_titantron']} myGM={e['in_myGM']}")

json.dump({s: sorted(c) for s, c in multi.items()},
          open(f"{BASE}/wave2/output/moveset_clusters.json", "w"), indent=1)
print("\nwrote wave2/output/moveset_clusters.json")
