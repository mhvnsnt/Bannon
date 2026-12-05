#!/usr/bin/env python3
"""Moves-grok lane: re-verify all 2,007 dests against the FRESH muse/web-upgrade
docs/ tree right before pushing. Reports absent / same-SHA (skip) / differs
(exclude+flag). Also records the base head SHA and checks the target branch
does not already exist. READ-ONLY. Token never printed."""
import glob
import json
import os
import sys
import urllib.error

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/hunts-docs"))
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from fetch_trees import fetch_subtree  # noqa: E402
from gh_check import req  # noqa: E402

WORK = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-moves-grok")
BATCH = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-hunts-docs/batches")
GITSHAS = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-hunts-docs/gitshas.json")
B = "mhvnsnt/Bannon"
WU = "muse/web-upgrade"
BRANCH = "muse/land-moves-grok-r2"

# Base head + branch-existence check.
b = req(f"/repos/{B}/branches/{WU}")
base_sha = b["commit"]["sha"]
print(f"BASE {WU} head: {base_sha}", flush=True)
try:
    br = req(f"/repos/{B}/branches/{BRANCH}")
    print(f"BRANCH {BRANCH} ALREADY EXISTS at {br['commit']['sha']}", flush=True)
    branch_exists = True
except urllib.error.HTTPError as e:
    if e.code == 404:
        print(f"BRANCH {BRANCH}: free (404)", flush=True)
        branch_exists = False
    else:
        raise

# Fresh docs/ tree.
store = {"trees": {}}
roots = {}
fetch_subtree(B, WU, "docs", "docs@web-upgrade", store["trees"], roots)
docs = store["trees"]["docs@web-upgrade"]
assert docs.get("exists") and not docs.get("truncated"), "docs tree bad/truncated"
files = docs["files"]
print(f"fresh docs/ tree: {len(files)} blobs", flush=True)

# My dests + expected SHAs.
gitshas = json.load(open(GITSHAS))
dests = {}
for f in sorted(glob.glob(os.path.join(BATCH, "m-*.tsv"))):
    for line in open(f):
        line = line.rstrip("\n")
        if not line:
            continue
        src, dest, size = line.split("\t")
        assert dest not in dests, f"DUP DEST {dest}"
        dests[dest] = gitshas[dest]

absent, same, differs = [], [], []
for dest, sha in dests.items():
    if dest not in files:
        absent.append(dest)
    elif files[dest] == sha:
        same.append(dest)
    else:
        differs.append((dest, files[dest], sha))

print(f"dests: {len(dests)} | absent: {len(absent)} | same-SHA (skip): {len(same)} | "
      f"differs (EXCLUDE+flag): {len(differs)}", flush=True)
for d in same:
    print("  SKIP-SAME", d, flush=True)
for d, repo_sha, my_sha in differs:
    print(f"  DIFFERS {d} repo={repo_sha} mine={my_sha}", flush=True)

with open(os.path.join(WORK, "recheck.json"), "w") as f:
    json.dump({"base_sha": base_sha, "branch_exists": branch_exists,
               "docs_blobs": len(files), "dests": len(dests),
               "absent": len(absent), "same": same,
               "differs": [{"dest": d, "repo": r, "mine": m} for d, r, m in differs]},
              f, indent=1)
print("wrote recheck.json", flush=True)
