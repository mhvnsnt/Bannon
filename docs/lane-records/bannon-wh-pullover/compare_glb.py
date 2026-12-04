#!/usr/bin/env python3
"""Compare GLB chunk-by-chunk for the 4 same-size WH-vs-Bannon pairs."""
import hashlib, json, struct

DL = '/home/hatch/workspace/bannon-wh-pullover/dl'

def parse_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, version, total = struct.unpack_from('<III', data, 0)
    assert magic == 0x46546C67, f'{path}: bad magic'
    length_note = '' if len(data) == total else f' (disk {len(data)} vs header {total})'
    off = 12
    chunks = []
    limit = min(total, len(data))
    while off + 8 <= limit:
        clen, ctype = struct.unpack_from('<II', data, off)
        chunks.append((ctype, data[off+8:off+8+clen]))
        off += 8 + clen
    return version, chunks, length_note

PAIRS = [
    ('Cain attire01 rigged', 'wh/cain_a1_rigged.glb', 'bannon/cain_elias_attire01.glb'),
    ('Vain attire01 rigged', 'wh/vain_a1_rigged.glb', 'bannon/vain_abel_attire01.glb'),
    ('Vain attire02 rigged', 'wh/vain_a2_rigged.glb', 'bannon/vain_abel_attire02.glb'),
    ('Vain attire04 rigged', 'wh/vain_a4_rigged.glb', 'bannon/vain_abel_attire04.glb'),
]

for name, wh, bn in PAIRS:
    wv, wc, wn = parse_glb(f'{DL}/{wh}')
    bv, bc, bn_note = parse_glb(f'{DL}/{bn}')
    print(f'=== {name} ===')
    print(f'  versions: WH={wv} Bannon={bv} | chunks: WH={len(wc)} Bannon={len(bc)}')
    if wn: print(f'  WH length note:{wn}')
    if bn_note: print(f'  Bannon length note:{bn_note}')
    wj, wb = wc[0][1], wc[1][1] if len(wc) > 1 else b''
    bj, bb = bc[0][1], bc[1][1] if len(bc) > 1 else b''
    print(f'  JSON: WH {len(wj)} B, Bannon {len(bj)} B, identical={wj == bj}')
    print(f'  BIN:  WH {len(wb)} B, Bannon {len(bb)} B, identical={wb == bb}')
    if wj != bj:
        try:
            wjo = json.loads(wj); bjo = json.loads(bj)
            wkeys = set(wjo.keys()); bkeys = set(bjo.keys())
            print(f'  JSON top keys only-in-WH: {sorted(wkeys - bkeys)}')
            print(f'  JSON top keys only-in-Bannon: {sorted(bkeys - wkeys)}')
            for k in sorted(wkeys & bkeys):
                if wjo[k] != bjo[k]:
                    if k == 'asset':
                        print(f'  asset WH: {json.dumps(wjo[k])}')
                        print(f'  asset BN: {json.dumps(bjo[k])}')
                    elif isinstance(wjo[k], list) and isinstance(bjo[k], list):
                        print(f'  JSON key differs: {k} (list lens WH {len(wjo[k])} vs BN {len(bjo[k])})')
                        # find first differing index
                        for i, (a, b) in enumerate(zip(wjo[k], bjo[k])):
                            if a != b:
                                print(f'    first diff at [{i}]: WH {str(a)[:160]}')
                                print(f'    first diff at [{i}]: BN {str(b)[:160]}')
                                break
                    else:
                        print(f'  JSON key differs: {k}: WH {str(wjo[k])[:160]} vs BN {str(bjo[k])[:160]}')
        except Exception as e:
            print(f'  JSON parse failed: {e}')
    print()
