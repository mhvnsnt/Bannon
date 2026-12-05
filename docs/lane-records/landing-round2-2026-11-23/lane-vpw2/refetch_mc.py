#!/usr/bin/env python3
"""G4 re-verification fetch: fresh moveset-creator/ subtree on
muse/wrestling-arcade @ current head. Writes fresh_mc_tree.json."""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
SURVEY = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/creator")
sys.path.insert(0, SURVEY)
from repo_tree import api, get_branch_sha, get_tree  # noqa: E402

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/wrestling-arcade"

head = get_branch_sha(BRANCH)
print("HEAD", BRANCH, head, flush=True)
commit = api(f"/repos/{REPO}/git/commits/{head}")
root = get_tree(commit["tree"]["sha"])
mc = next((e for e in root["tree"] if e["path"] == "moveset-creator"), None)
assert mc, "moveset-creator/ not in root tree"
print("moveset-creator subtree sha:", mc["sha"], flush=True)
sub = get_tree(mc["sha"], recursive=True)
print("truncated:", sub.get("truncated"), "entries:", len(sub["tree"]), flush=True)
assert not sub.get("truncated"), "moveset-creator recursive tree truncated!"
files = {}
for e in sub["tree"]:
    if e["type"] == "blob":
        files["moveset-creator/" + e["path"]] = e["sha"]
print("blob files:", len(files), flush=True)
vpw2 = [p for p in files if p.startswith("moveset-creator/vpw2-renders/")]
print("vpw2-renders/ files in repo:", len(vpw2), flush=True)
with open(os.path.join(HERE, "fresh_mc_tree.json"), "w") as f:
    json.dump({"head": head, "files": files}, f, indent=0, sort_keys=True)
print("DONE", flush=True)
