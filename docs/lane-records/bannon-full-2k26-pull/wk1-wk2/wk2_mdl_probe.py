#!/usr/bin/env python3
"""Probe WK2 .mdl files (load/e22/*.mdl) — format unknown.

WK2's wrestler models are 138 .mdl files, mostly under load/e22/.
This script dumps, for each .mdl in the DIP:
  - size, first 64 bytes (magic / header u32s)
  - whether it contains DUMY / YOBJ / RTX3 anywhere (WK1-format reuse)
  - counts of DUMY occurrences
Usage: wk2_mdl_probe.py DATA.DIP [max_files]
Run on the VM where wk2/DATA.DIP lives.
"""
import struct, sys
sys.path.insert(0, '.')
from dip_extract import parse_table


def main():
    dip_path = sys.argv[1]
    max_files = int(sys.argv[2]) if len(sys.argv) > 2 else 0
    with open(dip_path, 'rb') as f:
        d = f.read()
    hdr, data_start, records = parse_table(d)
    files = [(i, r) for i, r in sorted(records.items()) if r[0] == 255]
    off = data_start
    n = 0
    for i, (a, b, name, full) in files:
        size = b * 32
        rel = full[len('root/'):] if full.startswith('root/') else full
        if rel.endswith('.mdl'):
            n += 1
            blob = d[off:off + size]
            dumy = blob.count(b'DUMY')
            yobj = blob.count(b'YOBJ')
            rtx3 = blob.count(b'RTX3')
            head = blob[:32]
            u32 = struct.unpack_from('<8I', blob, 0) if size >= 32 else []
            print(f'{rel} size={size} DUMY={dumy} YOBJ={yobj} RTX3={rtx3}')
            print(f'  head: {head.hex()}')
            print(f'  u32: {[hex(x) for x in u32]}')
            if max_files and n >= max_files:
                break
        off += size
    print(f'{n} .mdl files probed')


if __name__ == '__main__':
    main()
