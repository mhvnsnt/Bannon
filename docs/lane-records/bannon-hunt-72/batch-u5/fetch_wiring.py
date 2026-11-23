#!/usr/bin/env python3
"""Fetch the engine files needed for u5 wiring from web-upgrade head,
via the GitHub Data API (git trees + blobs — works for files >1MB,
which the contents endpoint refuses). Reads the PAT from
~/workspace/mpersona-scaffold/.env. Never prints the token.

Output: <workdir>/wiring/<repo-path>.
"""
import base64
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import importlib.util
spec = importlib.util.spec_from_file_location(
    "ft", os.path.join(os.path.dirname(os.path.abspath(__file__)),
                       "fetch_tools.py"))
ft = importlib.util.module_from_spec(spec)
spec.loader.exec_module(ft)

WORKDIR = os.path.expanduser("~/workspace/bannon-hunt-72/batch-u5")
REF = "b740b8b46efdb1f2914d2aeb47769cbcdb80be89"  # web-upgrade head (merge #296)

WANTED = {
    "": ["BANNON_v150.src.html", "BANNON_v150.html"],
    "src/data": ["model_sources.json"],
    "src/modules": ["canon_model_alias.js"],
    "tools/models": ["gen_model_wiring.py", "merge_wave3h_models.py"],
}


def main():
    for subdir, names in WANTED.items():
        tree_path = f"/repos/mhvnsnt/Bannon/git/trees/{REF}:{subdir}" \
            if subdir else f"/repos/mhvnsnt/Bannon/git/trees/{REF}"
        tree = ft.api_get(tree_path)
        by_name = {t["path"]: t for t in tree.get("tree", [])}
        for name in names:
            entry = by_name.get(name)
            if entry is None:
                print(f"  MISSING {subdir}/{name}")
                continue
            blob = ft.api_get(
                f"/repos/mhvnsnt/Bannon/git/blobs/{entry['sha']}")
            content = base64.b64decode(blob["content"])
            dest = os.path.join(WORKDIR, "wiring",
                                (subdir + "/" if subdir else "") + name)
            os.makedirs(os.path.dirname(dest), exist_ok=True)
            with open(dest, "wb") as f:
                f.write(content)
            print(f"  fetched {subdir}/{name} ({len(content):,} B, "
                  f"sha {entry['sha'][:12]})")


if __name__ == "__main__":
    main()
