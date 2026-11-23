#!/usr/bin/env python3
"""Fetch the CURRENT muse/web-upgrade BANNON_v150.html + BANNON_v150.src.html
into api_tree/ via the Git Data API, and record the base SHA.

The contents API caps at 1 MB, and the engine HTMLs are ~5.5 MB each, so
this goes through the blob API: branch -> root tree (blob SHAs for the two
root-level HTMLs) -> blobs (base64, up to 100 MB).

Writes api_tree/BASE_SHA.txt (the web-upgrade HEAD this tree was built
from). api_push.py aborts if web-upgrade has moved past it — re-run this
script + build_api_tree.py and push again.

Usage: python3 fetch_base.py
"""
import base64
import json
import os
import re
import urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
TREE = os.path.join(WORK, "api_tree")
BASE_BRANCH = "muse/web-upgrade"
WANT = ["BANNON_v150.html", "BANNON_v150.src.html"]


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


TOKEN = load_token()


def api(path):
    req = urllib.request.Request(
        "https://api.github.com" + path,
        headers={"Authorization": "Bearer " + TOKEN,
                 "Accept": "application/vnd.github+json",
                 "User-Agent": "muse-customize-lane"})
    with urllib.request.urlopen(req, timeout=600) as resp:
        return json.load(resp)


def main():
    os.makedirs(TREE, exist_ok=True)
    head = api(f"/repos/mhvnsnt/Bannon/branches/{BASE_BRANCH}")
    base_sha = head["commit"]["sha"]
    tree_sha = head["commit"]["commit"]["tree"]["sha"]
    print(f"base {BASE_BRANCH}: {base_sha}")
    tree = api(f"/repos/mhvnsnt/Bannon/git/trees/{tree_sha}")
    by_path = {e["path"]: e["sha"] for e in tree["tree"]}
    for name in WANT:
        sha = by_path.get(name)
        assert sha, f"{name} not in the root tree"
        blob = api(f"/repos/mhvnsnt/Bannon/git/blobs/{sha}")
        assert blob.get("encoding") == "base64", blob.get("encoding")
        raw = base64.b64decode(blob["content"])
        out = os.path.join(TREE, name)
        with open(out, "wb") as f:
            f.write(raw)
        print(f"  {name}: {len(raw)} bytes (blob {sha[:12]})")
    with open(os.path.join(TREE, "BASE_SHA.txt"), "w") as f:
        f.write(base_sha + "\n")
    print("BASE_SHA.txt written — now run build_api_tree.py")


if __name__ == "__main__":
    main()
