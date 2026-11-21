#!/usr/bin/env python3
"""Verify a runner checkout's worktree against its object store WITHOUT git.

Fallback for the 2026-11-20 ~15:25 clear: this job's checkout has NO
.git/index (disk filled mid-checkout; job failed with ENOSPC), so the
index-based survey_work.py cannot run. Instead: parse the pack .idx (v2)
+ loose objects to get the set of repo object SHAs, then check every
worktree file's git blob SHA-1 is in that set. If every file's content
is a repo object, nothing in the worktree is unique to this machine.

Plain reads only; never reads .git/config; no git commands.

Run on the VM via:  ssh ... 'python3 -' < verify_worktree_vs_pack.py
Usage: python3 verify_worktree_vs_pack.py [checkout-path]
"""
import hashlib
import os
import struct
import sys

CHECKOUT = sys.argv[1] if len(sys.argv) > 1 else (
    "/home/ubuntu/actions-runner-ppp/_work/physics-playground-pwa"
    "/physics-playground-pwa")


def parse_idx_v2(path):
    with open(path, "rb") as f:
        data = f.read()
    assert data[:4] == b"\xfftOc", "not a pack idx v2: %s" % path
    version = struct.unpack(">I", data[4:8])[0]
    assert version == 2, "unsupported idx version %d" % version
    fanout = struct.unpack(">256I", data[8:8 + 1024])
    n = fanout[255]
    off = 8 + 1024
    shas = set()
    for i in range(n):
        shas.add(data[off + i * 20:off + (i + 1) * 20].hex())
    return shas


def blob_sha1(path, size):
    h = hashlib.sha1()
    h.update(b"blob %d\x00" % size)
    with open(path, "rb") as f:
        while True:
            chunk = f.read(1 << 20)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest()


def main():
    gitdir = os.path.join(CHECKOUT, ".git")
    objdir = os.path.join(gitdir, "objects")
    packdir = os.path.join(objdir, "pack")

    repo_objects = set()
    idx_files = [f for f in os.listdir(packdir) if f.endswith(".idx")]
    print("pack idx files: %s" % idx_files)
    for idx in idx_files:
        repo_objects |= parse_idx_v2(os.path.join(packdir, idx))
    print("objects in packs: %d" % len(repo_objects))

    loose = 0
    for d in os.listdir(objdir):
        dd = os.path.join(objdir, d)
        if len(d) == 2 and os.path.isdir(dd):
            for f in os.listdir(dd):
                repo_objects.add(d + f)
                loose += 1
    print("loose objects: %d" % loose)
    print("total repo objects known: %d" % len(repo_objects))

    # Walk the worktree (skip .git entirely).
    total = 0
    total_bytes = 0
    in_pack = 0
    not_in_pack = []
    for root, dirs, files in os.walk(CHECKOUT):
        if ".git" in dirs:
            dirs.remove(".git")
        for name in files:
            full = os.path.join(root, name)
            rel = os.path.relpath(full, CHECKOUT)
            try:
                st = os.lstat(full)
            except OSError:
                continue
            total += 1
            total_bytes += st.st_size
            if blob_sha1(full, st.st_size) in repo_objects:
                in_pack += 1
            else:
                not_in_pack.append((rel, st.st_size))

    print("worktree files: %d (%d bytes)" % (total, total_bytes))
    print("files whose blob is a repo object: %d" % in_pack)
    print("files NOT in repo object store: %d" % len(not_in_pack))
    for rel, size in not_in_pack[:30]:
        print("  NOT-IN-REPO %s (%d bytes)" % (rel, size))
    print("SUMMARY total=%d in_repo=%d not_in_repo=%d"
          % (total, in_pack, len(not_in_pack)))


if __name__ == "__main__":
    main()
