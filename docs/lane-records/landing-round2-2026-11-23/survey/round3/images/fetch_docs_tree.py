#!/usr/bin/env python3
"""READ-ONLY: fetch Bannon muse/web-upgrade docs/ recursive subtree
(for fight-move evidence dest planning + koc2_mdl_parse.py check)."""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fetch_trees import api, REPO, HERE

root = api(f"/repos/{REPO}/git/trees/muse/web-upgrade")
entry = next((e for e in root["tree"] if e["path"] == "docs" and e["type"] == "tree"), None)
t = api(f"/repos/{REPO}/git/trees/{entry['sha']}?recursive=1")
fn = os.path.join(HERE, "_trees", "tree_docs_webup_c5b5d1ab63.json")
json.dump({"head": "c5b5d1ab632f40aea515916ca81be961fa1dc233", "branch": "muse/web-upgrade",
           "tree": t["tree"], "truncated": t.get("truncated")}, open(fn, "w"))
nblob = sum(1 for e in t["tree"] if e["type"] == "blob")
print(f"docs/: {len(t['tree'])} entries, {nblob} blobs, truncated={t.get('truncated')} -> {fn}")
# koc2_mdl_parse.py check
hits = [e["path"] for e in t["tree"] if "koc2_mdl_parse" in e["path"]]
print("koc2_mdl_parse hits:", hits)
# evidence dirs
ev = sorted({e["path"].split("/")[1] for e in t["tree"] if e["path"].startswith("evidence/")})
print("docs/evidence subdirs:", ev)
print("fight-move anywhere in docs:", [e["path"] for e in t["tree"] if "fight-move" in e["path"]][:10])
