#!/usr/bin/env python3
"""L2 re-verification fetch: fresh Bannon trees only (WH root recursive fetch
500s after #1814's 44,191-file merge; WH group is excluded from this lane
anyway, so its survey-time entries are carried over untouched).
Reuses fetch_trees.py helpers; writes repo_trees.json in the same shape.
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
SURVEY = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/hunts-docs")
sys.path.insert(0, SURVEY)
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from fetch_trees import fetch_subtree, probe_file  # noqa: E402
from gh_check import req  # noqa: E402

# Start from the survey-time store (keeps WH entries + probes as fallback).
store = json.load(open(os.path.join(SURVEY, "repo_trees.json.survey")))
roots = {}
B = "mhvnsnt/Bannon"
WU = "muse/web-upgrade"
WA = "muse/wrestling-arcade"
NWC = "muse/land-nwc-bw-2026-11-23"

fetch_subtree(B, WU, "docs", "docs@web-upgrade", store["trees"], roots)
fetch_subtree(B, WA, "docs", "docs@wrestling-arcade", store["trees"], roots)
fetch_subtree(B, "main", "docs", "docs@main", store["trees"], roots)
fetch_subtree(B, WU, "assets/branding", "branding@web-upgrade", store["trees"], roots)
fetch_subtree(B, NWC, "assets/branding", "branding@nwc-branch", store["trees"], roots)
# PR-3 repo_styles.css check: creator app tree on wrestling-arcade
fetch_subtree(B, WA, "moveset-creator/app", "creator-app@wrestling-arcade",
              store["trees"], roots)
store["probes"]["nwc-spec@nwc-branch"] = probe_file(B, NWC, "docs/nwc-arena-spec.md")
store["probes"]["nwc-spec@web-upgrade"] = probe_file(B, WU, "docs/nwc-arena-spec.md")
print("probes:", {k: (v[:10] if v else None) for k, v in store["probes"].items()}, flush=True)

# Derive the per-dir views compare.py expects from the fresh docs/ trees.
docs_wu = store["trees"]["docs@web-upgrade"]
assert docs_wu.get("exists") and not docs_wu.get("truncated"), "docs@web-upgrade bad"
files = docs_wu["files"]

def sub(prefix):
    return {p: s for p, s in files.items() if p.startswith(prefix + "/")}

store["trees"]["kishin@web-upgrade"] = {"exists": True, "truncated": False,
                                        "files": sub("docs/kishin-references")}
store["trees"]["fullsweep@web-upgrade"] = {"exists": True, "truncated": False,
                                           "files": sub("docs/full-sweep-2026-11-21")}
for cand in ("docs/hunts/hall-nash-hunt", "docs/hunts/keychain-liger-hunt",
             "docs/hunts/newer-models-round2", "docs/expanded-moves-pull",
             "docs/research-notes", "docs/claude-handoff-pickup",
             "docs/grok-declined-items", "docs/gta-mods", "docs/hunts",
             "docs/joemashups-pull", "docs/nwc-souled-out-study",
             "docs/predecoded-rule-rollout", "docs/predone-rule-repos",
             "docs/sourcing-rule-repos", "docs/github-evaluation",
             "docs/gpu-inventory", "docs/money-machine",
             "docs/concretedragon-itch"):
    got = sub(cand)
    store["trees"][f"cand:{cand}"] = {"exists": bool(got), "truncated": False,
                                      "files": got}
store["trees"]["handoffs@web-upgrade"] = {"exists": True, "truncated": False,
                                          "files": sub("docs/handoffs")}
for tag, key in (("wrestling-arcade", "docs@wrestling-arcade"), ("main", "docs@main")):
    d = store["trees"][key]
    assert d.get("exists") and not d.get("truncated"), f"{key} bad"
    store["trees"][f"handoffs@{tag}"] = {
        "exists": True, "truncated": False,
        "files": {p: s for p, s in d["files"].items()
                  if p.startswith("docs/handoffs/")}}

out = os.path.join(SURVEY, "repo_trees.json")
with open(out, "w") as f:
    json.dump(store, f, indent=1)
print("wrote repo_trees.json (fresh Bannon trees, survey WH entries carried over)",
      flush=True)
# Record the heads these trees came from.
for repo, ref in ((B, WU), (B, WA), (B, "main")):
    b = req(f"/repos/{repo}/branches/{ref}")
    print(f"HEAD {repo}@{ref} {b['commit']['sha']}", flush=True)
