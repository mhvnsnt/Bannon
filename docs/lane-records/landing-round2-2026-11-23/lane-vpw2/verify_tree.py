#!/usr/bin/env python3
"""G4 verify: fetch the moveset-creator/vpw2-renders/ subtree recursively
from the branch head and compare every blob SHA against gitshas.json
(primary method — the PR files endpoint caps at 3,000 and compare at 300).
Also paginates the PR files endpoint and confirms the first 3,000 match
with 0 mismatches. Usage: verify_tree.py <pr-number>"""
import json
import os
import sys

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req  # noqa: E402

WORK = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-vpw2")
REPO = "mhvnsnt/Bannon"
BRANCH = "muse/landing-r2-vpw2"
DEST = "moveset-creator/vpw2-renders"

pr_number = int(sys.argv[1]) if len(sys.argv) > 1 else None

b = req(f"/repos/{REPO}/branches/{BRANCH}")
head = b["commit"]["sha"]
print(f"branch {BRANCH} head: {head}", flush=True)
commit = req(f"/repos/{REPO}/git/commits/{head}")
root = req(f"/repos/{REPO}/git/trees/{commit['tree']['sha']}")
mc = next(e for e in root["tree"] if e["path"] == "moveset-creator")
mc_tree = req(f"/repos/{REPO}/git/trees/{mc['sha']}")
vp = next(e for e in mc_tree["tree"] if e["path"] == "vpw2-renders")
sub = req(f"/repos/{REPO}/git/trees/{vp['sha']}?recursive=1")
print(f"subtree truncated: {sub.get('truncated')}, entries: {len(sub['tree'])}",
      flush=True)
assert not sub.get("truncated"), "vpw2-renders recursive tree TRUNCATED!"
branch_files = {}
for e in sub["tree"]:
    if e["type"] == "blob":
        branch_files[DEST + "/" + e["path"]] = e["sha"]
print(f"branch vpw2-renders blobs: {len(branch_files)}", flush=True)

gitshas = json.load(open(os.path.join(WORK, "gitshas.json")))
missing, mismatch = [], []
for dest, sha in sorted(gitshas.items()):
    if dest not in branch_files:
        missing.append(dest)
    elif branch_files[dest] != sha:
        mismatch.append((dest, sha, branch_files[dest]))
extra = sorted(set(branch_files) - set(gitshas))
ok = len(gitshas) - len(missing) - len(mismatch)
print(f"SUBTREE CHECK: OK {ok}/{len(gitshas)}  missing={len(missing)} "
      f"mismatch={len(mismatch)} extra={len(extra)}")
for m in missing[:20]:
    print("  MISSING", m)
for m in mismatch[:20]:
    print("  MISMATCH", m)
for m in extra[:20]:
    print("  EXTRA", m)

pr_files_ok = pr_files_n = None
if pr_number:
    # Paginated PR files endpoint: confirm first 3,000 match, 0 mismatches.
    n = 0
    bad = []
    page = 1
    while True:
        fl = req(f"/repos/{REPO}/pulls/{pr_number}/files?per_page=100&page={page}")
        if not fl:
            break
        for x in fl:
            n += 1
            if x["filename"] not in gitshas:
                bad.append((x["filename"], "not in manifest"))
            elif x["status"] != "added":
                bad.append((x["filename"], f"status={x['status']}"))
        page += 1
        if n >= 3000:
            break
    pr_files_ok = (len(bad) == 0)
    pr_files_n = n
    print(f"PR FILES CHECK: {n} files paginated, mismatches={len(bad)}")
    for b_ in bad[:20]:
        print("  BAD", b_)
    pr = req(f"/repos/{REPO}/pulls/{pr_number}")
    print(f"PR #{pr_number}: state={pr['state']} merged={pr['merged']} "
          f"mergeable={pr.get('mergeable')} mergeable_state={pr.get('mergeable_state')} "
          f"draft={pr['draft']} commits={pr['commits']} "
          f"+{pr['additions']}/-{pr['deletions']}")
    print(f"base: {pr['base']['ref']} @ {pr['base']['sha']}")
else:
    pr = None

out = {"head": head, "expected": len(gitshas), "ok": ok,
       "missing": missing, "mismatch": mismatch, "extra": extra,
       "branch_blobs": len(branch_files),
       "pr_files_checked": pr_files_n, "pr_files_ok": pr_files_ok}
if pr:
    out.update({"pr": pr_number, "state": pr["state"], "merged": pr["merged"],
                "mergeable": pr.get("mergeable"),
                "mergeable_state": pr.get("mergeable_state"),
                "draft": pr["draft"], "commits": pr["commits"],
                "additions": pr["additions"], "deletions": pr["deletions"],
                "base_ref": pr["base"]["ref"], "base_sha": pr["base"]["sha"]})
with open(os.path.join(WORK, "verify-tree.json"), "w") as f:
    json.dump(out, f, indent=1)
sys.exit(1 if (missing or mismatch or extra or pr_files_ok is False) else 0)
