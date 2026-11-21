#!/usr/bin/env python3
"""Replace the `docs` subtree and insert the handoff doc in `git ls-tree`
output, keeping git tree order. Reads ls-tree lines on stdin, writes them
to stdout. $BLOB1 = handoff doc blob, $NEW_DOCS_TREE = new docs tree.
Used by the coordinator to build a tree without a working tree."""
import os
import sys

blob1 = os.environ['BLOB1']
docs_tree = os.environ['NEW_DOCS_TREE']
entries = []
for line in sys.stdin:
    line = line.rstrip('\n')
    if not line:
        continue
    meta, name = line.split('\t', 1)
    mode, typ, sha = meta.split(' ')
    if name == 'docs' and typ == 'tree':
        sha = docs_tree
    entries.append((mode, typ, sha, name))
entries.append(('100644', 'blob', blob1,
                'HANDOFF_MUSE_OWNER_SOURCE_INTEGRATION_PROGRESS.md'))


def key(e):
    _mode, typ, _sha, name = e
    return name + ('/' if typ == 'tree' else '')


entries.sort(key=key)
for mode, typ, sha, name in entries:
    print(f'{mode} {typ} {sha}\t{name}')
