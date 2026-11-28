#!/usr/bin/env python3
"""Batch C GitHub API helper — Data API + raw downloads, NO local clone.

Token is loaded from ~/workspace/mpersona-scaffold/.env exactly like the
body-morph lane's api_push.py (GITHUB_PERSONAL_ACCESS_TOKEN) and is NEVER
printed or logged. All repo reads/writes go through api.github.com /
raw.githubusercontent.com with that token.

Usage:
  python3 ghapi.py head [branch]            — print branch head SHA + msg
  python3 ghapi.py get <branch> <path> <dest> — raw-download one file
  python3 ghapi.py json <api-path>          — GET an API path, print JSON
"""
import json
import os
import re
import sys
import urllib.error
import urllib.request

REPO = "mhvnsnt/Bannon"


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


TOKEN = load_token()


def api(path, data=None, method="GET"):
    payload = json.dumps(data).encode() if data is not None else None
    req = urllib.request.Request(
        "https://api.github.com" + path, data=payload,
        headers={"Authorization": "Bearer " + TOKEN,
                 "Accept": "application/vnd.github+json",
                 "Content-Type": "application/json",
                 "User-Agent": "muse-hunt72-batchc"},
        method=method)
    with urllib.request.urlopen(req, timeout=600) as resp:
        return json.load(resp)


def raw_download(branch, path, dest):
    url = f"https://raw.githubusercontent.com/{REPO}/{branch}/{path}"
    req = urllib.request.Request(
        url, headers={"Authorization": "Bearer " + TOKEN,
                      "User-Agent": "muse-hunt72-batchc"})
    os.makedirs(os.path.dirname(dest) or ".", exist_ok=True)
    with urllib.request.urlopen(req, timeout=900) as resp, open(dest, "wb") as f:
        while True:
            chunk = resp.read(1 << 20)
            if not chunk:
                break
            f.write(chunk)
    return os.path.getsize(dest)


def branch_head(branch):
    b = api(f"/repos/{REPO}/branches/{branch}")
    return b["commit"]["sha"], b["commit"]["commit"]["tree"]["sha"], \
        b["commit"]["commit"]["message"].split("\n")[0]


if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "head":
        branch = sys.argv[2] if len(sys.argv) > 2 else "muse/web-upgrade"
        sha, tree, msg = branch_head(branch)
        print(f"{branch}: {sha}")
        print(f"tree: {tree}")
        print(f"msg: {msg}")
    elif cmd == "get":
        branch, path, dest = sys.argv[2], sys.argv[3], sys.argv[4]
        n = raw_download(branch, path, dest)
        print(f"downloaded {path} -> {dest} ({n} bytes)")
    elif cmd == "json":
        print(json.dumps(api(sys.argv[2]), indent=2)[:8000])
    else:
        raise SystemExit(f"unknown cmd {cmd}")
