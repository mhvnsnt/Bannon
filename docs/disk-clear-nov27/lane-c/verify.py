#!/usr/bin/env python3
"""Lane C verification: git blob SHA-1 of local files vs origin tree maps.
Reads files only (no execution of lane content, no git inside lane dirs).
Usage: verify.py <tree.tsv>... --dir <path> [--dir <path>...] [--out <report.tsv>]
Tree TSV format: sha<TAB>size<TAB>path (coordinator repo_tree.tsv).
Output TSV: status<TAB>sha<TAB>size<TAB>local_path<TAB>origin_path
status: IN_TREE | NOT_IN_TREE
"""
import hashlib
import os
import sys

def blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(b"blob %d\x00" % size)
    with open(path, "rb") as f:
        while True:
            chunk = f.read(1 << 20)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest(), size

def load_trees(tree_files):
    sha2path = {}
    for tf in tree_files:
        with open(tf, "r", encoding="utf-8", errors="replace") as f:
            for line in f:
                parts = line.rstrip("\n").split("\t")
                if len(parts) >= 3:
                    sha2path.setdefault(parts[0], parts[2])
    return sha2path

def main():
    args = sys.argv[1:]
    trees, dirs, out = [], [], None
    i = 0
    while i < len(args):
        if args[i] == "--dir":
            dirs.append(args[i + 1]); i += 2
        elif args[i] == "--out":
            out = args[i + 1]; i += 2
        else:
            trees.append(args[i]); i += 1
    sha2path = load_trees(trees)
    print(f"loaded {len(sha2path)} origin blobs from {trees}", file=sys.stderr)
    rows = []
    n_in = n_not = 0
    bytes_in = bytes_not = 0
    for d in dirs:
        for root, subdirs, files in os.walk(d):
            # never descend into .git (clone objects are origin content by definition)
            if ".git" in subdirs:
                subdirs.remove(".git")
            if "__pycache__" in subdirs:
                subdirs.remove("__pycache__")
            for fn in files:
                p = os.path.join(root, fn)
                try:
                    sha, size = blob_sha(p)
                except OSError as e:
                    rows.append(("ERROR", "-", 0, p, str(e)))
                    continue
                if sha in sha2path:
                    rows.append(("IN_TREE", sha, size, p, sha2path[sha]))
                    n_in += 1; bytes_in += size
                else:
                    rows.append(("NOT_IN_TREE", sha, size, p, ""))
                    n_not += 1; bytes_not += size
    if out:
        with open(out, "w", encoding="utf-8") as f:
            for r in rows:
                f.write("\t".join(str(x) for x in r) + "\n")
    print(f"IN_TREE: {n_in} files, {bytes_in/1048576:.1f} MB", file=sys.stderr)
    print(f"NOT_IN_TREE: {n_not} files, {bytes_not/1048576:.1f} MB", file=sys.stderr)

if __name__ == "__main__":
    main()
