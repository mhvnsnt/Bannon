#!/usr/bin/env python3
"""Replace the HANDOFF_CURRENT_WORK.md blob in `git ls-tree` output.
Reads ls-tree lines on stdin, writes them to stdout with the blob SHA
replaced by $BLOB2. Used by the coordinator to build a tree without a
working tree (blob:none clone)."""
import os
import sys

blob2 = os.environ['BLOB2']
for line in sys.stdin:
    line = line.rstrip('\n')
    if not line:
        continue
    meta, name = line.split('\t', 1)
    if name == 'HANDOFF_CURRENT_WORK.md':
        mode, typ, _sha = meta.split(' ')
        meta = f'{mode} {typ} {blob2}'
    print(f'{meta}\t{name}')
