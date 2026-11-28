#!/usr/bin/env python3
"""Find where the DIP data layout drifts from record-order/B*32.

Ground truth anchors: every .ypc file starts with 'DUMY'. Scan the DIP
for all DUMY occurrences, compare against the predicted starts of .ypc
files under the record-order layout, and report the delta pattern.
"""
import struct, sys
sys.path.insert(0, '.')
from dip_extract import parse_table

dip_path = sys.argv[1]
with open(dip_path, 'rb') as f:
    d = f.read()
hdr, data_start, records = parse_table(d)
files = [(i, r) for i, r in sorted(records.items()) if r[0] == 255]
# predicted offsets under record-order layout
pred = {}
off = data_start
for i, (a, b, name, full) in files:
    size = b * 32
    rel = full[len('root/'):] if full.startswith('root/') else full
    pred[rel] = (off, size)
    off += size

# all DUMY positions in the DIP data region
dumys = []
i = data_start
while True:
    j = d.find(b'DUMY', i)
    if j < 0:
        break
    dumys.append(j)
    i = j + 1
print('DUMY occurrences in data region:', len(dumys))
dumy_set = set(dumys)

ypc = sorted([rel for rel in pred if rel.endswith('.ypc')])
print('.ypc files:', len(ypc))
match = 0
mismatch = []
for rel in ypc:
    off, size = pred[rel]
    if off in dumy_set:
        match += 1
    else:
        mismatch.append((rel, off))
print('.ypc starting with DUMY at predicted offset:', match)
print('mismatched:', len(mismatch))
# for the first mismatches, find the nearest DUMY
for rel, off in mismatch[:15]:
    near = [x for x in dumys if abs(x - off) < 0x200000]
    near.sort(key=lambda x: abs(x - off))
    print(f'  {rel} pred={hex(off)} nearest DUMY: {[hex(x) + "(%+d)" % (x - off) for x in near[:3]]}')
# drift pattern: for each .ypc in record order, delta to nearest DUMY
print()
print('--- drift over record order (every 40th .ypc) ---')
for k, rel in enumerate(ypc):
    if k % 40 != 0:
        continue
    off, size = pred[rel]
    near = min(dumys, key=lambda x: abs(x - off))
    print(f'  [{k:3d}] {rel[:60]:60s} pred={hex(off)} nearest delta={near - off:+#x}')
