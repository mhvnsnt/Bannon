#!/usr/bin/env python3
"""Scan extracted .ymp files for embedded YOBJ (DUMY) sections."""
import glob, sys

root = sys.argv[1] if len(sys.argv) > 1 else '.'
rows = []
for p in sorted(glob.glob(root + '/chara/[0-9][0-9][0-9]/*.ymp')):
    d = open(p, 'rb').read()
    dy = d.find(b'DUMY')
    yj = d.find(b'YOBJ')
    rows.append((p, len(d), dy, yj))
    dy_s = hex(dy) if dy >= 0 else '-'
    yj_s = hex(yj) if yj >= 0 else '-'
    print(f'{p} | {len(d)} | DUMY@{dy_s} | YOBJ@{yj_s}')
with_yobj = sum(1 for r in rows if r[3] >= 0)
print(f'\ntotal chara .ymp: {len(rows)}, with embedded YOBJ: {with_yobj}, without: {len(rows) - with_yobj}')
# also scan all other .ymp (audience, cycle)
other = sorted(glob.glob(root + '/chara/**/*.ymp', recursive=True))
other = [p for p in other if '/chara/0' not in p and not p.split('/')[1].isdigit()]
print('other .ymp files:', len(other))
for p in other[:20]:
    d = open(p, 'rb').read()
    print(f'  {p} | {len(d)} | DUMY@{d.find(bytes("DUMY", "ascii"))}')
