#!/usr/bin/env python3
"""Map every DUMY occurrence in a DATA.DIP to its containing DIP file.

Resolves the no-YOBJ .ymp question: the 21 chara .ymp files with no
DUMY inside their own B*32 bytes may have their YOBJ sections in the
following DIP bytes (the package-overlap finding). This scan lists,
for each DUMY, which table file contains it and at what intra-file
offset, so each .ymp can be matched to its YOBJ (or shown to share
one with a neighbour).

Usage: dumy_scan.py DATA.DIP [prefix-filter, e.g. chara/]
"""
import struct, sys
sys.path.insert(0, '.')
from dip_extract import parse_table

dip_path = sys.argv[1]
prefix = sys.argv[2] if len(sys.argv) > 2 else ''
with open(dip_path, 'rb') as f:
    d = f.read()
hdr, data_start, records = parse_table(d)
files = [(i, r) for i, r in sorted(records.items()) if r[0] == 255]
spans = []  # (start, end, relpath)
off = data_start
for i, (a, b, name, full) in files:
    size = b * 32
    rel = full[len('root/'):] if full.startswith('root/') else full
    spans.append((off, off + size, rel))
    off += size

import bisect
starts = [s[0] for s in spans]
i = data_start
n = 0
while True:
    j = d.find(b'DUMY', i)
    if j < 0:
        break
    k = bisect.bisect_right(starts, j) - 1
    s, e, rel = spans[k]
    intra = j - s
    if rel.startswith(prefix):
        # read the YOBJ header counts if this DUMY looks like a model
        base = j + 0x10
        try:
            mc, bc, mtc = struct.unpack_from('<3I', d, base + 0x10)
            tag = f'meshes={mc} bones={bc} mats={mtc}' if (
                0 < mc < 200 and 0 < bc < 500 and 0 < mtc < 100) else 'not-a-model-yobj'
        except struct.error:
            tag = 'truncated'
        print(f'DUMY @{j:#x} in {rel} +{intra:#x} ({intra}) {tag}')
        n += 1
    i = j + 1
print(f'{n} DUMY occurrences under prefix {prefix!r}')
