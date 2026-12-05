#!/usr/bin/env python3
"""Compute the #166 diff set from the arcade + merge-base trees (local only)."""
import json, collections

def load(name):
    with open(f"tree-{name}.json") as f:
        d = json.load(f)
    return {e["path"]: e for e in d["tree"] if e["type"] == "blob"}

arc = load("arcade")
base = load("mergebase")

added, modified, deleted = [], [], []
for p, e in arc.items():
    if p not in base:
        added.append(p)
    elif base[p]["sha"] != e["sha"]:
        modified.append(p)
for p in base:
    if p not in arc:
        deleted.append(p)

print(f"arcade blobs: {len(arc)}  merge-base blobs: {len(base)}")
print(f"ADDED: {len(added)}  MODIFIED: {len(modified)}  DELETED: {len(deleted)}")
print(f"DIFF TOTAL: {len(added)+len(modified)+len(deleted)} (PR says changed_files=22090)")

def top(p):
    return p.split("/")[0] if "/" in p else "(root)"

for label, lst in (("ADDED", added), ("MODIFIED", modified), ("DELETED", deleted)):
    c = collections.Counter(top(p) for p in lst)
    print(f"\n{label} by top-level dir:")
    for d, n in c.most_common():
        print(f"  {d}: {n}")

diff = {"added": added, "modified": modified, "deleted": deleted}
with open("diffset.json", "w") as f:
    json.dump(diff, f)

# top-level dirs touched by the diff (for targeted main/webup subtree fetches)
touched = sorted({top(p) for p in added + modified + deleted})
print("\nTOP-LEVEL DIRS TOUCHED:", touched)
with open("touched-dirs.json", "w") as f:
    json.dump(touched, f)
