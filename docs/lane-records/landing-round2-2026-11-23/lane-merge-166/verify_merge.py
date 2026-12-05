#!/usr/bin/env python3
"""Verify the #166 manual merge blob-by-blob against the refreshed manifest.
Verifies the MERGE COMMIT's tree (immutable), not the branch ref — main may
have moved on since. Also checks PR #166's state.
Usage: python3 verify_merge.py
"""
import sys, json
sys.path.insert(0, '.')
from pr166 import get, REPO

def load_json(fn):
    with open(fn) as f:
        return json.load(f)

def blobs(tree_json, prefix=""):
    out = {}
    for e in tree_json["tree"]:
        if e["type"] == "blob":
            out[(prefix + "/" + e["path"]) if prefix else e["path"]] = e
    return out

mc = load_json("merge-commit.json")
MERGE = mc["merge_commit"]
ROOT = mc["root_tree"]
UNION = mc["union_readme_blob"]
PARENTS = mc["parents"]
created = mc["created_trees"]
heads = load_json("heads.json")
cls = load_json("classification2.json")

failures = []
def check(cond, msg):
    print(("PASS " if cond else "FAIL ") + msg)
    if not cond:
        failures.append(msg)

# 1. Merge commit object
c = get(f"/repos/{REPO}/git/commits/{MERGE}")
check(c["tree"]["sha"] == ROOT, f"commit tree == {ROOT[:12]}")
check([p["sha"] for p in c["parents"]] == PARENTS, "commit parents == [old main, arcade head]")
check(c["message"].startswith("Merge pull request #166 from mhvnsnt/muse/wrestling-arcade"),
      "commit message starts with the PR merge line")
check("superseded by Mars's land-everything round-3 order" in c["message"],
      "commit message records the superseded do-not-merge note")

# 2. Main ref
ref = get(f"/repos/{REPO}/git/refs/heads/main")
print(f"main ref now: {ref['object']['sha']}")
if ref["object"]["sha"] == MERGE:
    check(True, "main ref == merge commit")
else:
    print(f"NOTE: main has moved past the merge commit (now {ref['object']['sha'][:12]}); "
          "verifying the merge commit's tree itself.")

# 3. Root tree entries
root = get(f"/repos/{REPO}/git/trees/{ROOT}")
root_entries = {e["path"]: e for e in root["tree"]}
arc_tree = load_json("tree-arcade.json")
arc_top = {e["path"]: e["sha"] for e in arc_tree["tree"] if e["type"] == "tree" and "/" not in e["path"]}
for d, sha in created.items():
    if "/" not in d:  # top-level mixed dirs only here
        check(root_entries.get(d, {}).get("sha") == sha, f"root entry {d}/ == created tree {sha[:12]}")
for d in ("ts-spaces", "space-versions", "voices"):
    check(root_entries.get(d, {}).get("sha") == arc_top[d], f"root entry {d}/ == arcade subtree {arc_top[d][:12]}")
check(len(root["tree"]) == 267, f"root tree has 267 entries (got {len(root['tree'])})")

# 4. Blob-by-blob verification per touched top dir
# Expected map: old main files + diff overlay (arcade blob / union blob).
arc_blobs = {e["path"]: e for e in arc_tree["tree"] if e["type"] == "blob"}
expected = {}
for d in ("arcade", "docs", "moveset-creator", "tools"):
    old = load_json(f"tree-main-{d}.json")
    for p, e in blobs(old, prefix=d).items():
        expected[p] = e["sha"]
for r in cls:
    p = r["path"]
    if p == "docs/evidence/vm-sweep-2026-11-22-round2/README.md":
        expected[p] = UNION
    else:
        expected[p] = arc_blobs[p]["sha"]
for d in ("ts-spaces", "space-versions", "voices"):
    for p, e in arc_blobs.items():
        if p.split("/")[0] == d:
            expected[p] = e["sha"]

# Fetch the merged subtrees (by immutable SHAs) and compare
merged_shas = dict(created)
for d in ("ts-spaces", "space-versions", "voices"):
    merged_shas[d] = arc_top[d]
actual = {}
for d, sha in sorted(merged_shas.items()):
    if "/" in d:
        continue
    t = get(f"/repos/{REPO}/git/trees/{sha}?recursive=1")
    assert t.get("truncated") in (False, None), f"{d} truncated!"
    actual.update(blobs(t, prefix=d))
    print(f"fetched merged {d}/: {len(t['tree'])} entries")

print(f"expected blobs: {len(expected)}  actual blobs: {len(actual)}")
missing = [p for p in expected if p not in actual]
extra = [p for p in actual if p not in expected]
mismatch = [p for p in expected if p in actual and actual[p]["sha"] != expected[p]]
check(not missing, f"no missing blobs ({len(missing)} missing)" + (f" e.g. {missing[:3]}" if missing else ""))
check(not extra, f"no extra blobs ({len(extra)} extra)" + (f" e.g. {extra[:3]}" if extra else ""))
check(not mismatch, f"no SHA mismatches ({len(mismatch)} mismatched)" + (f" e.g. {mismatch[:3]}" if mismatch else ""))

# Per-dir counts
import collections
for d in ("arcade", "docs", "moveset-creator", "tools", "ts-spaces", "space-versions", "voices"):
    e_n = sum(1 for p in expected if p.split("/")[0] == d)
    a_n = sum(1 for p in actual if p.split("/")[0] == d)
    check(e_n == a_n, f"{d}/: {a_n} blobs (expected {e_n})")

# 5. Union README blob content
b = get(f"/repos/{REPO}/git/blobs/{UNION}")
import base64
content = base64.b64decode(b["content"]).decode()
local = open("union-readme.md").read()
check(content == local, "union README blob content == local union file")
check("preview-clips-harness/" in content and "movement-probe/" in content,
      "union README contains both sides' sections")

# 6. PR #166 state
p = get(f"/repos/{REPO}/pulls/166")
print(f"PR #166: state={p['state']} merged_at={p.get('merged_at')} merge_commit_sha={p.get('merge_commit_sha')}")
check(p.get("merged_at") is not None, "PR #166 marked merged by GitHub")
if p.get("merge_commit_sha"):
    check(p["merge_commit_sha"] == MERGE, f"PR merge_commit_sha == {MERGE[:12]}")

print(f"\n{'ALL CHECKS PASSED' if not failures else f'{len(failures)} FAILURES: ' + '; '.join(failures)}")
with open("verify-result.json", "w") as f:
    json.dump({"merge_commit": MERGE, "failures": failures,
               "expected_blobs": len(expected), "actual_blobs": len(actual),
               "pr_state": p["state"], "pr_merged_at": p.get("merged_at"),
               "pr_merge_commit_sha": p.get("merge_commit_sha"),
               "main_ref": ref["object"]["sha"]}, f, indent=2)
sys.exit(1 if failures else 0)
