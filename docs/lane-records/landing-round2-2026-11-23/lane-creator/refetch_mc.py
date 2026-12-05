#!/usr/bin/env python3
"""L3 re-verification fetch: fresh moveset-creator/ subtree on
muse/wrestling-arcade @ current head, plus the 8 repo data files for the
field-diff, plus the sbs8 files' blob SHAs. Writes fresh_mc_tree.json and
repo_data/ in the lane workdir."""
import base64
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
with open(os.path.join(HERE, "fresh_mc_tree.json"), "w") as f:
    json.dump({"head": head, "files": files}, f, indent=0, sort_keys=True)

# sbs8 files (exclusion re-verification)
for p in ("moveset-creator/make_sbs8.py", "moveset-creator/shot8.js",
          "moveset-creator/shots/v8-measure.json"):
    print("SBS8", p, files.get(p), flush=True)

# 8 data files: fetch repo content for field-diff
os.makedirs(os.path.join(HERE, "repo_data"), exist_ok=True)
data_paths = ["moveset-creator/app/data/roster.json"] + [
    f"moveset-creator/app/data/wrestlers/{n}.json" for n in
    ("akira", "d-lo-brown", "great-muta", "jamal", "keiji-mutoh",
     "shinsuke-nakamura", "vader")]
for p in data_paths:
    blob_sha = files.get(p)
    print("DATA", p, "blob", blob_sha, flush=True)
    if blob_sha is None:
        continue
    b = api(f"/repos/{REPO}/git/blobs/{blob_sha}")
    assert b.get("encoding") == "base64"
    raw = base64.b64decode(b["content"])
    out = os.path.join(HERE, "repo_data", os.path.basename(p))
    with open(out, "wb") as f:
        f.write(raw)
    print("  wrote", out, len(raw), "bytes", flush=True)
print("DONE", flush=True)
