#!/usr/bin/env python3
"""fetch.py — fetch a shipped GLB from repo main, SHA-verify vs contents API.
Usage: fetch.py <shipped-path> <dst> [ref]"""
import json, subprocess, sys, os

GH = os.path.expanduser("~/workspace/bannon-merge-coordinator/gh.sh")
REPO = "mhvnsnt/Bannon"


def gh_json(endpoint):
    p = subprocess.run([GH, "api", endpoint], capture_output=True, text=True,
                       timeout=120)
    if p.returncode != 0:
        raise RuntimeError(f"gh api {endpoint}: {p.stderr[:300]}")
    return json.loads(p.stdout)


def fetch_blob(shipped, dst, ref="main"):
    meta = gh_json(f"repos/{REPO}/contents/{shipped}?ref={ref}")
    sha = meta["sha"]
    cmd = [GH, "api", "-H", "Accept: application/vnd.github.raw",
           f"repos/{REPO}/contents/{shipped}?ref={ref}"]
    with open(dst, "wb") as f:
        p = subprocess.run(cmd, stdout=f, stderr=subprocess.PIPE, timeout=300)
    if p.returncode != 0:
        raise RuntimeError(f"fetch {shipped}: {p.stderr[:300]}")
    h = subprocess.run(["git", "hash-object", dst], capture_output=True,
                       text=True).stdout.strip()
    if h != sha:
        raise RuntimeError(f"SHA mismatch {shipped}: {h[:8]} vs {sha[:8]}")
    return sha, meta.get("size")


if __name__ == "__main__":
    sha, size = fetch_blob(sys.argv[1], sys.argv[2],
                           sys.argv[3] if len(sys.argv) > 3 else "main")
    print(f"OK {sys.argv[1]} sha={sha[:12]} size={size}")
