#!/usr/bin/env python3
"""Download repo files via the Git Data API (no git commands).
Usage: python3 ghfetch.py <repo-path> <dest> [<repo-path> <dest> ...]
Resolves blob SHAs via the Trees API, downloads raw bytes via the Blobs API.
Token from ~/workspace/mpersona-scaffold/.env (never printed)."""
import json
import os
import sys
import urllib.error
import urllib.request

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ghapi import TOKEN, api  # noqa: E402

API = "https://api.github.com"
REPO = "mhvnsnt/Bannon"
REF = "muse/web-upgrade"


def get_blob_sha(path):
    d, _, fname = path.rpartition("/")
    status, tree = api("GET", f"/repos/{REPO}/git/trees/{REF}:{d}" if d else
                       f"/repos/{REPO}/git/trees/{REF}")
    if status != 200:
        raise SystemExit(f"tree lookup failed for {d}: {status} {tree}")
    for t in tree["tree"]:
        if t["path"] == fname:
            return t["sha"], t.get("size")
    raise SystemExit(f"{path} not found on {REF}")


def download_raw(sha, dest):
    url = f"{API}/repos/{REPO}/git/blobs/{sha}"
    req = urllib.request.Request(
        url, headers={"Authorization": f"Bearer {TOKEN}",
                      "Accept": "application/vnd.github.raw",
                      "User-Agent": "muse-d1-lane"})
    with urllib.request.urlopen(req, timeout=300) as resp:
        data = resp.read()
    os.makedirs(os.path.dirname(dest) or ".", exist_ok=True)
    with open(dest, "wb") as f:
        f.write(data)
    return len(data)


def main():
    args = sys.argv[1:]
    assert len(args) % 2 == 0, "pairs of <repo-path> <dest>"
    for i in range(0, len(args), 2):
        path, dest = args[i], args[i + 1]
        sha, size = get_blob_sha(path)
        n = download_raw(sha, dest)
        status = "OK" if size is None or n == size else f"SIZE MISMATCH (want {size})"
        print(f"{status} {path} -> {dest} ({n} bytes, blob {sha[:12]})")


if __name__ == "__main__":
    main()
