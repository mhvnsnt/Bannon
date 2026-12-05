#!/usr/bin/env python3
"""Spot-check already-landed dotfiles on muse/web-upgrade (NOT main:
web-upgrade->main merge is still pending). 404-safe."""
import os, sys, json, urllib.request, urllib.error
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req, TOKEN, API

TREES = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/_trees")

def listing(repo, branch, path, name):
    out = os.path.join(TREES, name)
    if os.path.exists(out):
        with open(out) as f:
            return json.load(f)
    try:
        d = req(f"/repos/{repo}/contents/{path}?ref={branch}")
    except urllib.error.HTTPError as e:
        return {"_error": f"HTTP {e.code}"}
    with open(out, "w") as f:
        json.dump(d, f, indent=1)
    return d

for repo, branch, path, names in [
    ("mhvnsnt/Bannon", "muse/web-upgrade", "docs/godwithin-sources/we-devilwithin/sources/IngoHHacks_CLWEAR", [".gitignore", ".gitattributes"]),
    ("mhvnsnt/Bannon", "muse/web-upgrade", "tools/pac-toolchain/ooz", [".clang-format", ".editorconfig", ".gitignore", ".gitmodules"]),
    ("mhvnsnt/Bannon", "muse/web-upgrade", "docs/grok-declined-items/lane-jp-sourcing/pulls/VPWStudio", [".gitignore"]),
    ("mhvnsnt/Bannon", "muse/web-upgrade", "docs/expanded-moves-pull/sources/urban-reign-recomp", [".gitignore", ".gitattributes", ".recomp.json"]),
    ("mhvnsnt/Bannon", "muse/web-upgrade", "docs/godwithin-sources/we-devilwithin/sources/MrPrinceYL_devilwithin-coop/rust/.cargo", ["config.toml"]),
]:
    fname = f"{repo.split('/')[1]}-{branch.replace('/', '_')}-{path.replace('/', '_')}.json"
    dd = listing(repo, branch, path, fname)
    if isinstance(dd, dict):
        print(f"SPOT {branch}:{path}: {dd.get('_error', dd.get('message'))}")
    else:
        have = {e["name"] for e in dd}
        found = [n for n in names if n in have]
        print(f"SPOT {branch}:{path}: {len(found)}/{len(names)} present {found}")
