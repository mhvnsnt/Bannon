#!/usr/bin/env python3
"""Verify the VPW2 staging tree matches western-heart muse/jp-sourcing
exactly (file list + git blob SHA1 of every file), then generate
FILES-SHA256.txt (sha256sum format, paths relative to the VPW2 tree
root, sorted) for all 28,321 files.

The FILE-TABLE-CATALOGUE.md content is taken from the W1-fixed evidence
copy, so the manifest is accurate for the tree as committed (the
catalogue fix lands in the same commit as the manifest).
"""
import hashlib
import os
import subprocess
import sys

WH = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/w1-fixes/wh')
STAGE = os.path.expanduser('~/workspace/grok-declined-items/lane-jp-sourcing/stage-wh/teardown/virtual-pro-wrestling-2')
FIXED_CATALOGUE = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/w1-fixes/evidence/wh/FILE-TABLE-CATALOGUE.md')
PREFIX = 'teardown/virtual-pro-wrestling-2/'
OUT = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/w1-fixes/evidence/wh/FILES-SHA256.txt')


def git_blob_sha1(data):
    h = hashlib.sha1()
    h.update(b'blob %d\0' % len(data))
    h.update(data)
    return h.hexdigest()


def main():
    # 1. Branch tree: path -> blob SHA.
    out = subprocess.run(['git', 'ls-tree', '-r', 'origin/muse/jp-sourcing',
                          '--', PREFIX], cwd=WH, capture_output=True,
                         text=True, check=True).stdout
    branch = {}
    for line in out.splitlines():
        meta, path = line.split('\t', 1)
        _mode, typ, sha = meta.split(' ')
        assert typ == 'blob', path
        branch[path[len(PREFIX):]] = sha
    print(f"branch files: {len(branch)}")

    # 2. Walk the staging tree; verify + hash.
    local = {}
    manifest = []
    weird = []
    for root, _dirs, files in os.walk(STAGE):
        for name in files:
            full = os.path.join(root, name)
            rel = os.path.relpath(full, STAGE)
            if ' ' in rel or '\n' in rel or '\\' in rel:
                weird.append(rel)
            with open(full, 'rb') as f:
                data = f.read()
            local[rel] = git_blob_sha1(data)
            manifest.append((rel, hashlib.sha256(data).hexdigest()))
    print(f"local files: {len(local)}")
    print(f"filenames with spaces/backslashes: {len(weird)}")

    missing = sorted(set(branch) - set(local))
    extra = sorted(set(local) - set(branch))
    mismatched = sorted(p for p in set(branch) & set(local)
                        if branch[p] != local[p])
    print(f"missing locally: {len(missing)} {missing[:5]}")
    print(f"extra locally: {len(extra)} {extra[:5]}")
    print(f"blob SHA mismatches: {len(mismatched)} {mismatched[:5]}")
    if missing or extra or mismatched:
        print("ERROR: staging tree does not match the branch; refusing to generate.")
        sys.exit(1)
    print("VERIFIED: staging tree is byte-identical to the branch (all blob SHAs match).")

    # 3. Swap in the fixed catalogue content for the manifest.
    fixed = open(FIXED_CATALOGUE, 'rb').read()
    manifest = [(rel, hashlib.sha256(fixed).hexdigest()
                 if rel == 'FILE-TABLE-CATALOGUE.md' else sha)
                for rel, sha in manifest]
    manifest.sort(key=lambda t: t[0])
    with open(OUT, 'w', encoding='utf-8') as f:
        for rel, sha in manifest:
            f.write(f"{sha}  {rel}\n")
    print(f"wrote {OUT}: {len(manifest)} lines, "
          f"{os.path.getsize(OUT)} bytes")


if __name__ == '__main__':
    main()
