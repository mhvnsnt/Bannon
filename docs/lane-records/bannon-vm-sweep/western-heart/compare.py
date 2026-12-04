#!/usr/bin/env python3
"""Compare a disk tree against a repo tree (blob-level).

Usage: compare.py <disk_dir> <repo_prefix> <commit> [repo_dir]
  disk_dir    : local path on the VM (e.g. /data/wmxix/wh-push/teardown)
  repo_prefix : path prefix in the repo (e.g. teardown) — '' for root
  commit      : commit SHA to compare against
  repo_dir    : git repo with the commit fetched (default: current dir)

Prints: IDENTICAL / DIFFERS / MISSING-IN-REPO counts, lists of differs+missing,
and EXTRA-IN-REPO count (repo files under prefix not on disk).
"""
import hashlib, os, subprocess, sys

disk_dir = sys.argv[1]
prefix = sys.argv[2]
commit = sys.argv[3]
repo = sys.argv[4] if len(sys.argv) > 4 else "."

def blob_hash(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(b"blob %d\0" % size)
    with open(path, "rb") as f:
        while True:
            chunk = f.read(1 << 20)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest()

# repo side: path -> blob sha
args = ["git", "-C", repo, "ls-tree", "-r", commit]
if prefix:
    args += ["--", prefix]
out = subprocess.run(args, capture_output=True, text=True, check=True).stdout
repo_blobs = {}
for line in out.splitlines():
    meta, path = line.split("\t", 1)
    parts = meta.split()
    if parts[1] == "blob":
        repo_blobs[path] = parts[2]

# disk side
identical, differs, missing = [], [], []
disk_paths = set()
for root, dirs, files in os.walk(disk_dir):
    dirs.sort()
    for name in sorted(files):
        full = os.path.join(root, name)
        rel = os.path.relpath(full, disk_dir)
        rpath = (prefix + "/" + rel) if prefix else rel
        disk_paths.add(rpath)
        try:
            bh = blob_hash(full)
        except OSError as e:
            print(f"READ-ERROR {rpath}: {e}")
            continue
        if rpath not in repo_blobs:
            missing.append(rpath)
        elif repo_blobs[rpath] == bh:
            identical.append(rpath)
        else:
            differs.append(rpath)

extra = sorted(set(repo_blobs) - disk_paths)
print(f"disk={disk_dir} prefix={prefix!r} commit={commit[:12]}")
print(f"IDENTICAL: {len(identical)}  DIFFERS: {len(differs)}  MISSING-IN-REPO: {len(missing)}  EXTRA-IN-REPO: {len(extra)}")
for p in differs:
    print(f"  DIFFERS {p}")
for p in missing:
    print(f"  MISSING {p}")
