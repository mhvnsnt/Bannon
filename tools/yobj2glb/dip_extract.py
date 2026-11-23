#!/usr/bin/env python3
"""Extract files from a Yuke's PS2 DATA.DIP archive (Wrestle Kingdom 1/2).

Format (reverse-engineered 2026-11-22 from WK1 DATA.DIP):
- Header 0x20 bytes LE u32s: [0] = table byte size (N*0x2C),
  [1] = filesize - 0x1800, [2] = 0x20 (header size), [3] = data start
  (table end padded up to a 0x800 boundary), [4] = 1, rest 0.
- Table: 0x2C-byte records (u32 A, u32 B, char name[36]), LEVEL-ORDER
  (BFS): root, root's children, then each level-1 dir's children in order...
  A==0 -> directory, B = child count. A==255 -> file, B = size in 32-byte
  units (sum(B)*32 == data region size, exact).
- Data: files stored sequentially in record order from header[3], each
  B*32 bytes (sizes already 32-aligned; no per-file padding observed).

Usage: dip_extract.py DATA.DIP OUTDIR [prefix-filter ...]
  With no filters, extracts everything. With filters, extracts only files
  whose path contains any filter string. Writes manifest.json.
"""
import json, os, struct, sys
from collections import deque

STRIDE = 0x2C


def parse_table(d):
    hdr = struct.unpack('<8I', d[:32])
    data_start = hdr[3]

    def rec(i):
        off = 0x20 + i * STRIDE
        a, b = struct.unpack_from('<2I', d, off)
        name = d[off + 8:off + STRIDE].split(b'\x00')[0].decode('ascii', 'replace')
        return a, b, name

    records = {}
    queue = deque()
    a0, b0, n0 = rec(0)
    records[0] = (a0, b0, n0, n0)
    queue.append((0, b0, n0))
    next_idx = 1
    while queue:
        _, count, parent_path = queue.popleft()
        for _ in range(count):
            a, b, name = rec(next_idx)
            full = parent_path + '/' + name
            records[next_idx] = (a, b, name, full)
            if a == 0:
                queue.append((next_idx, b, full))
            next_idx += 1
    return hdr, data_start, records


def main():
    dip_path, outdir = sys.argv[1], sys.argv[2]
    filters = sys.argv[3:]
    with open(dip_path, 'rb') as f:
        d = f.read()
    hdr, data_start, records = parse_table(d)
    print('records:', len(records), '| data_start:', hex(data_start))
    files = [(i, r) for i, r in sorted(records.items()) if r[0] == 255]
    print('files:', len(files), '| sum(B)*32 =', sum(r[1] for _, r in files) * 32,
          '| data region =', len(d) - data_start)
    # offsets in record order
    off = data_start
    manifest = []
    extracted = 0
    for i, (a, b, name, full) in files:
        size = b * 32
        rel = full[len('root/'):] if full.startswith('root/') else full
        if filters and not any(flt in rel for flt in filters):
            off += size
            continue
        out_path = os.path.join(outdir, rel)
        os.makedirs(os.path.dirname(out_path), exist_ok=True)
        with open(out_path, 'wb') as f:
            f.write(d[off:off + size])
        manifest.append({'path': rel, 'offset': off, 'size': size,
                         'magic': d[off:off + 8].hex()})
        extracted += 1
        off += size
    with open(os.path.join(outdir, 'manifest.json'), 'w') as f:
        json.dump({'dip': os.path.basename(dip_path), 'header': [hex(x) for x in hdr],
                   'files': manifest}, f, indent=1)
    print('extracted:', extracted, '->', outdir)
    # magic census
    from collections import Counter
    c = Counter(m['magic'][:8] for m in manifest)
    for magic, n in c.most_common(12):
        print(f'  magic {magic}: {n}')


if __name__ == '__main__':
    main()
