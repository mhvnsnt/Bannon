#!/usr/bin/env python3
"""Probe the 4 WK2 .mdl files that failed conversion (no DUMY in
their own bytes): dump their headers + search the following DIP
bytes for a DUMY (WK1-style package overlap).
Usage: wk2_failed_probe.py DATA.DIP
"""
import sys
sys.path.insert(0, '.')
from dip_extract import parse_table

TARGETS = {'load/e22/090.mdl', 'load/e22/092.mdl',
           'load/e22/400.mdl', 'load/e22/401.mdl'}
with open(sys.argv[1], 'rb') as f:
    d = f.read()
hdr, data_start, records = parse_table(d)
files = [(i, r) for i, r in sorted(records.items()) if r[0] == 255]
off = data_start
for i, (a, b, name, full) in files:
    size = b * 32
    rel = full[len('root/'):] if full.startswith('root/') else full
    if rel in TARGETS:
        blob = d[off:off + size]
        print(f'{rel}: DIP off {off:#x} size {size}')
        print(f'  head: {blob[:32].hex()}')
        print(f'  DUMY={blob.count(b"DUMY")} YOBJ={blob.count(b"YOBJ")} '
              f'RTX3={blob.count(b"RTX3")} EVNT={blob.count(b"EVNT")}')
        nxt = d[off + size:off + size + 0x200000]
        j = nxt.find(b'DUMY')
        if j >= 0:
            print(f'  next DUMY at DIP {off + size + j:#x} '
                  f'(+{j:#x} past file end)')
        else:
            print('  no DUMY in the 2MB after file end')
    off += size
