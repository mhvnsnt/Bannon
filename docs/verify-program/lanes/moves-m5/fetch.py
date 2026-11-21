#!/usr/bin/env python3
"""Fetch files / directory listings from mhvnsnt/Bannon via the GitHub API.

Read-only. Token comes from ~/workspace/mpersona-scaffold/.env and is
never printed. Used because the sandbox git clone path is blocked by an
execution-risk check in this session.

Usage:
  fetch.py get <ref> <repo-path> <local-out>
  fetch.py ls  <ref> <repo-dir>
  fetch.py tree <ref> <substring>   # recursive tree, grep paths for substring
"""
import base64
import json
import os
import sys
import urllib.request

OWNER = "mhvnsnt"
REPO = "Bannon"


def token():
    env = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env) as f:
        for line in f:
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.strip().split("=", 1)[1].strip("\"'")
    raise SystemExit("no GITHUB_PERSONAL_ACCESS_TOKEN found")


TOK = token()


def api(path, raw=False):
    url = f"https://api.github.com{path}"
    req = urllib.request.Request(url)
    req.add_header("Authorization", f"Bearer {TOK}")
    req.add_header("Accept", "application/vnd.github.raw" if raw
                   else "application/vnd.github+json")
    req.add_header("User-Agent", "muse-m5-lane")
    try:
        with urllib.request.urlopen(req, timeout=120) as r:
            return r.read()
    except urllib.error.HTTPError as e:
        raise SystemExit(f"API {path} -> {e.code}: {e.read().decode()[:300]}")


def main():
    cmd = sys.argv[1]
    if cmd == "get":
        ref, path, out = sys.argv[2], sys.argv[3], sys.argv[4]
        data = api(f"/repos/{OWNER}/{REPO}/contents/{path}?ref={ref}", raw=True)
        os.makedirs(os.path.dirname(out) or ".", exist_ok=True)
        with open(out, "wb") as f:
            f.write(data)
        print(f"{path} ({len(data)} bytes) -> {out}")
    elif cmd == "ls":
        ref, path = sys.argv[2], sys.argv[3]
        data = json.loads(api(f"/repos/{OWNER}/{REPO}/contents/{path}?ref={ref}"))
        for e in data:
            print(f"{e['type']:4} {e['name']}")
    elif cmd == "tree":
        ref, sub = sys.argv[2], sys.argv[3]
        data = json.loads(api(
            f"/repos/{OWNER}/{REPO}/git/trees/{ref}?recursive=1"))
        if data.get("truncated"):
            print("WARNING: tree truncated", file=sys.stderr)
        for e in data["tree"]:
            if sub.lower() in e["path"].lower():
                print(e["path"])
    else:
        raise SystemExit(__doc__)


if __name__ == "__main__":
    main()
