#!/usr/bin/env python3
"""Wave 2 — compact finisher summary.

Reads wave2/output/finisher_ids.json and reports, per target, ONLY the
distinctive finisher/signature move IDs (used by <=10 other charIds).
Mass-default finisher IDs (used by 100+ charIds) are listed separately.
"""
import json
from collections import Counter

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
fin = json.load(open(f"{BASE}/wave2/output/finisher_ids.json"))
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
by_id = {e["char_id"]: e for e in inv["entries"]}
prof = {p["char_id"]: p for p in json.load(open(f"{BASE}/wave2/output/profile_names.json"))}


def label(cid):
    e = by_id.get(cid)
    if e is None:
        return f"?{cid}"
    if e["identity_status"] in ("NAMED", "FIRST_NAME_ONLY"):
        return f"{cid} {e['name']}"
    p = prof.get(cid)
    if p and not p.get("blob"):
        for fi in ("f7", "f9", "f11", "f36", "f10"):
            v = p.get(fi)
            if v and v.get("text") and not v["text"].startswith("DUMMY"):
                return f"{cid} [{v['text']}]"
    return f"{cid} [UNNAMED]"


# mass-default finisher ids across all targets
all_ids = Counter()
for cid, recs in fin.items():
    for r in recs:
        all_ids[r["move_id"]] += 1
print("finisher move IDs by frequency across the 23 targets:")
for mid, n in all_ids.most_common(12):
    print(f"  move {mid}: in {n} targets' finisher slots")

print()
for cid, recs in fin.items():
    cid = int(cid)
    distinctive = [r for r in recs if r["used_by_n"] <= 10]
    mass = [r for r in recs if r["used_by_n"] > 10]
    print(f"== {label(cid)}: {len(recs)} finisher slots, "
          f"{len(distinctive)} distinctive, {len(mass)} mass-default ==")
    for r in distinctive:
        fu = r["finisher_users"]
        print(f"   slot {r['slot']}: move {r['move_id']} used_by={r['used_by_n']}"
              + (f" finisher-users: {', '.join(label(c) for c in fu)}" if fu else " (NO other finisher user)"))
    if not distinctive:
        print("   (all finisher slots are mass-default moves — no identifying finisher)")
