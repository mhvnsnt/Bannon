#!/usr/bin/env python3
"""Extract one method's ISIL block from the KFHLBCLAEBF.txt dump.
Usage: extract_isil.py <MethodName> [out.txt]
Prints the block (from 'Method: ...Name...' to the next 'Method:') to out or stdout.
"""
import sys, re
SRC = '/home/hatch/workspace/mdickie-181-dump/cpp2il_isil/IsilDump/Assembly-CSharp/KFHLBCLAEBF.txt'
name = sys.argv[1]
out = sys.argv[2] if len(sys.argv) > 2 else None
with open(SRC, errors='replace') as f:
    lines = f.readlines()
start = end = None
for i, ln in enumerate(lines):
    if ln.startswith('Method:') and re.search(r'\b' + re.escape(name) + r'\b', ln):
        start = i
        continue
    if start is not None and ln.startswith('Method:'):
        end = i
        break
if start is None:
    print('NOT FOUND:', name); sys.exit(1)
if end is None:
    end = len(lines)
block = ''.join(lines[start:end])
if out:
    open(out, 'w').write(block)
    print(f'{name}: lines {start}-{end} ({end-start} lines) -> {out}')
else:
    print(block)
