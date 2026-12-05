#!/usr/bin/env python3
"""Read-only hash walk for the round-3 S4 VM survey.
Usage: python3 hashwalk.py <base_dir> [sha1|sha256] [gitblob]
Prints: <hex>\t<size>\t<relpath> per file, sorted by relpath.
Nothing is written to disk on the machine it runs on."""
import os, sys, hashlib

base = sys.argv[1]
algo = sys.argv[2] if len(sys.argv) > 2 else "sha1"
gitblob = len(sys.argv) > 3 and sys.argv[3] == "gitblob"

def file_hash(path, size):
    h = hashlib.new(algo)
    if gitblob:
        h.update(b"blob %d\0" % size)
    with open(path, "rb") as f:
        while True:
            chunk = f.read(1 << 20)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest()

out = []
for root, dirs, files in os.walk(base):
    dirs.sort()
    for name in sorted(files):
        p = os.path.join(root, name)
        rel = os.path.relpath(p, base)
        try:
            size = os.path.getsize(p)
            out.append((rel, file_hash(p, size), size))
        except OSError as e:
            print(f"# ERROR {rel}: {e}", file=sys.stderr)
for rel, hx, size in sorted(out):
    print(f"{hx}\t{size}\t{rel}")
