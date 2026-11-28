#!/usr/bin/env python3
"""Parse the Yuke's PS2 DATA.DIP directory table (BFS/level-order).

Table: header 0x20 bytes, then 0x2C-byte records (u32 A, u32 B, name[36]).
A==0 -> directory, B = child count. A==255 -> file, B = size (bytes?).
Records are LEVEL-ORDER: root, then root's children, then the children of
each level-1 dir in order, etc.
"""
import struct, sys
from collections import deque

path = sys.argv[1]
with open(path, 'rb') as f:
    d = f.read()

hdr = struct.unpack('<8I', d[:32])
print('header:', [hex(x) for x in hdr])
print('file size:', len(d), hex(len(d)))

STRIDE = 0x2C


def rec(i):
    off = 0x20 + i * STRIDE
    a, b = struct.unpack_from('<2I', d, off)
    name = d[off + 8:off + STRIDE].split(b'\x00')[0].decode('ascii', 'replace')
    return a, b, name


# BFS: queue of (record_index, path). Children of a dir occupy the next
# B records AFTER all previously queued dirs' children are laid out —
# i.e. level-order: read sequentially, appending dir children counts.
records = {}  # idx -> (a, b, name, path)
queue = deque()
a0, b0, n0 = rec(0)
records[0] = (a0, b0, n0, n0)
queue.append((0, b0, n0))
next_idx = 1
while queue:
    parent_idx, count, parent_path = queue.popleft()
    for _ in range(count):
        a, b, name = rec(next_idx)
        full = parent_path + '/' + name
        records[next_idx] = (a, b, name, full)
        if a == 0:
            queue.append((next_idx, b, full))
        next_idx += 1

total = next_idx
print('total records:', total, '| table ends at:', hex(0x20 + total * STRIDE))
print('header[3] (data start?):', hex(hdr[3]))
files = [r for r in records.values() if r[0] == 255]
dirs = [r for r in records.values() if r[0] == 0]
print('dirs:', len(dirs), 'files:', len(files))
print('sum of file B values:', sum(r[1] for r in files))
print('data region size (filesize - hdr[3]):', len(d) - hdr[3])

print()
print('--- top-level dirs ---')
for idx in sorted(records):
    a, b, name, full = records[idx]
    if full.count('/') == 0 and idx != 0:
        print(f'  {name:12s} children={b}')

print()
print('--- chara subtree ---')
chara = sorted([r for r in records.values() if r[3].startswith('root/chara')],
               key=lambda r: r[3])
print('chara entries:', len(chara))
for r in chara[:60]:
    print(f'  A={r[0]:3d} B={r[1]:7d} {r[3]}')

# extension census
from collections import Counter
exts = Counter()
for r in files:
    ext = r[3].rsplit('.', 1)[-1] if '.' in r[3] else '(none)'
    exts[ext] += 1
print()
print('--- file extensions ---')
for ext, c in exts.most_common(20):
    print(f'  .{ext}: {c}')

# data layout test: sequential from hdr[3], size B
print()
print('--- data layout test (first 8 files, align=1) ---')
off = hdr[3]
for r in sorted(files, key=lambda r: [k for k, v in records.items() if v is r][0])[:8]:
    print(f'  {r[3]:40s} B={r[1]:7d} @{off:#x} magic={d[off:off+16]!r}')
    off += r[1]

# save full listing
with open('/tmp/dip_list.txt', 'w') as f:
    for idx in sorted(records):
        a, b, name, full = records[idx]
        f.write(f'{idx}\t{a}\t{b}\t{full}\n')
print()
print('full listing saved to /tmp/dip_list.txt')
