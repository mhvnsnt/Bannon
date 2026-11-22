#!/usr/bin/env python3
"""Survey a GitHub Actions runner checkout WITHOUT git commands.

Replicates the 2026-11-20 12:33 clear's method (see
~/workspace/ppp-workdir-clear/WORKLOG.md): parse .git/index v2 directly
(plain read), walk the worktree excluding .git, compare stat + git blob
SHA-1 against index entries, and check dist/ contents against the tracked
set. Plain reads only; never reads .git/config (token lives there).

Run on the VM via:  ssh ... 'python3 -' < survey_work.py
Usage: python3 survey_work.py [checkout-path]
"""
import hashlib
import os
import struct
import sys

CHECKOUT = sys.argv[1] if len(sys.argv) > 1 else (
    "/home/ubuntu/actions-runner-ppp/_work/physics-playground-pwa"
    "/physics-playground-pwa")


def parse_index(path):
    data = open(path, "rb").read()
    assert data[:4] == b"DIRC", "not a git index"
    version, n = struct.unpack(">II", data[4:12])
    assert version in (2, 3), "unsupported index version %d" % version
    off = 12
    entries = {}
    for _ in range(n):
        (ctime_s, ctime_n, mtime_s, mtime_n, dev, ino, mode, uid, gid,
         size) = struct.unpack(">10I", data[off:off + 40])
        sha = data[off + 40:off + 60].hex()
        flags = struct.unpack(">H", data[off + 60:off + 62])[0]
        p = off + 62
        if flags & 0x4000:  # v3 extended flags
            p += 2
        end = data.index(b"\x00", p)
        pathname = data[p:end].decode("utf-8", "surrogateescape")
        entry_len = ((end - off) + 1 + 7) // 8 * 8
        entries[pathname] = {"size": size, "sha": sha, "mtime_s": mtime_s}
        off += entry_len
    return entries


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


def resolve_head(gitdir):
    head = open(os.path.join(gitdir, "HEAD")).read().strip()
    if head.startswith("ref:"):
        ref = head[4:].strip()
        refpath = os.path.join(gitdir, ref)
        if os.path.exists(refpath):
            return ref, open(refpath).read().strip()
        packed = os.path.join(gitdir, "packed-refs")
        if os.path.exists(packed):
            for line in open(packed):
                if line.startswith("#") or line.startswith("^"):
                    continue
                sha, name = line.strip().split(" ", 1)
                if name == ref:
                    return ref, sha
        return ref, "UNRESOLVED"
    return "(detached)", head


def main():
    gitdir = os.path.join(CHECKOUT, ".git")
    ref, head_sha = resolve_head(gitdir)
    print("HEAD: %s -> %s" % (ref, head_sha))

    index = parse_index(os.path.join(gitdir, "index"))
    print("tracked files in index: %d" % len(index))

    # Walk the worktree (skip .git entirely).
    on_disk = {}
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
            on_disk[rel] = (full, st)

    missing = [p for p in index if p not in on_disk]
    untracked = [p for p in on_disk if p not in index]
    print("missing from worktree: %d" % len(missing))
    for p in missing[:20]:
        print("  MISSING %s" % p)

    stat_mismatch = []
    modified = []
    for p, meta in index.items():
        if p not in on_disk:
            continue
        full, st = on_disk[p]
        if st.st_size != meta["size"] or int(st.st_mtime) != meta["mtime_s"]:
            stat_mismatch.append(p)
    print("stat mismatches (size/mtime vs index): %d" % len(stat_mismatch))
    for p in stat_mismatch[:20]:
        print("  STAT %s" % p)

    # Definitive check: blob SHA-1 of every tracked file.
    for p, meta in index.items():
        if p not in on_disk:
            continue
        full, st = on_disk[p]
        if blob_sha1(full, st.st_size) != meta["sha"]:
            modified.append(p)
    print("truly modified tracked files (blob SHA-1): %d" % len(modified))
    for p in modified[:20]:
        print("  MODIFIED %s" % p)

    print("untracked files: %d" % len(untracked))
    non_dist = [p for p in untracked if not p.startswith("dist/")]
    print("untracked NOT under dist/: %d" % len(non_dist))
    for p in non_dist[:20]:
        print("  UNTRACKED %s" % p)

    # dist/ vs tracked set: every dist file's content must exist among tracked blobs.
    tracked_hashes = {m["sha"] for m in index.values()}
    dist_files = [p for p in untracked if p.startswith("dist/")]
    dist_only = []
    for p in dist_files:
        full, st = on_disk[p]
        if blob_sha1(full, st.st_size) not in tracked_hashes:
            dist_only.append(p)
    print("dist/ files: %d ; dist-only content (not in tracked set): %d"
          % (len(dist_files), len(dist_only)))
    for p in dist_only[:20]:
        print("  DIST-ONLY %s" % p)

    print("SUMMARY missing=%d stat_mismatch=%d modified=%d untracked=%d "
          "non_dist_untracked=%d dist_only=%d"
          % (len(missing), len(stat_mismatch), len(modified),
             len(untracked), len(non_dist), len(dist_only)))


if __name__ == "__main__":
    main()
