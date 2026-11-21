#!/usr/bin/env python3
"""Fetch specific files from a branch via the GitHub Git Data API (raw bytes).
Usage: fetch_branch_files.py <branch> <outdir> <path> [<path> ...]
Token from ~/workspace/mpersona-scaffold/.env. Never prints the token.
Prints only path + size + git blob sha for each file.
"""
import hashlib
import json
import os
import sys
import urllib.error
import urllib.request

API = "https://api.github.com"
REPO = "mhvnsnt/Bannon"


def load_token():
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("token not found")


TOKEN = load_token()


def api_json(method, path):
    req = urllib.request.Request(
        API + path,
        headers={"Authorization": f"Bearer {TOKEN}",
                 "Accept": "application/vnd.github+json",
                 "User-Agent": "muse-pr198-fix"},
        method=method)
    with urllib.request.urlopen(req, timeout=180) as resp:
        return json.loads(resp.read().decode("utf-8"))


def api_raw(path):
    req = urllib.request.Request(
        API + path,
        headers={"Authorization": f"Bearer {TOKEN}",
                 "Accept": "application/vnd.github.raw",
                 "User-Agent": "muse-pr198-fix"},
        method="GET")
    with urllib.request.urlopen(req, timeout=300) as resp:
        return resp.read()


def main():
    branch, outdir, paths = sys.argv[1], sys.argv[2], sys.argv[3:]
    br = api_json("GET", f"/repos/{REPO}/branches/{branch}")
    tip = br["commit"]["sha"]
    print(f"branch {branch} tip {tip}")
    commit = api_json("GET", f"/repos/{REPO}/git/commits/{tip}")
    root_tree = commit["tree"]["sha"]
    print(f"root tree {root_tree}")

    tree_cache = {}

    def get_tree(sha):
        if sha not in tree_cache:
            tree_cache[sha] = api_json("GET", f"/repos/{REPO}/git/trees/{sha}")["tree"]
        return tree_cache[sha]

    def resolve(path):
        parts = path.split("/")
        tree_sha = root_tree
        for i, part in enumerate(parts):
            entries = get_tree(tree_sha)
            hit = next((e for e in entries if e["path"] == part), None)
            if hit is None:
                return None
            if i == len(parts) - 1:
                return hit
            if hit["type"] != "tree":
                return None
            tree_sha = hit["sha"]
        return None

    for path in paths:
        hit = resolve(path)
        if hit is None:
            print(f"MISSING: {path}")
            continue
        if hit["type"] != "blob":
            print(f"NOT A BLOB: {path} ({hit['type']})")
            continue
        data = api_raw(f"/repos/{REPO}/git/blobs/{hit['sha']}")
        # Verify the git blob hash locally.
        h = hashlib.sha1(b"blob %d\x00" % len(data) + data).hexdigest()
        assert h == hit["sha"], f"blob hash mismatch for {path}: {h} != {hit['sha']}"
        dest = os.path.join(outdir, path)
        os.makedirs(os.path.dirname(dest), exist_ok=True)
        with open(dest, "wb") as f:
            f.write(data)
        print(f"OK {path} {len(data)} bytes sha {hit['sha']}")


if __name__ == "__main__":
    main()
