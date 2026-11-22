#!/usr/bin/env python3
"""Decode CASBodyAdjustments.jsfb (WWE 2K26, bakedfile01-CAS/) into rows.

The file is a FlatBuffer: root table -> vector of 8,850 records. Each
record has 5 fields:

  f0  body type id   (30 values: 15 male + 15 female 10000-series)
  f1  morph type id  (59 values, same id family as f0)
  f2  step index     (2..11 — 10 steps)
  f4  weight multiplier (f32, 0.2087..1.0)
  f5  adjustment flag (u8, 0/1)

The table is a clean grid: 885 (f0, f1) pairs x 10 steps, zero duplicate
keys, gender-segregated (male body types pair only with male morph
types). It is a WEIGHT-ADJUSTMENT matrix — how much of each morph step
applies for a given body type — NOT vertex geometry: it cannot drive
per-region sliders by itself. The per-region morph geometry lives behind
the 64-bit asset hashes in Body_Morph/<Region>/*.jsfb, which do not
resolve to any extracted file on disk (see docs/2K26-BODY-MORPHS-MELISSA.md).

Usage:
  python3 decode_casbodyadjustments.py <CASBodyAdjustments.jsfb> [out.json]
  Default out: casbodyadjustments_rows.json next to this script.

Verifies the decode as it goes (record count, grid completeness, no
duplicate keys, weight range) and prints a summary. Re-running on the
same source reproduces the same rows byte-for-byte (JSON list of
[f0, f1, f2, f4, f5] rows in file order).
"""
import json, struct, sys, os

def parse_table(d, tpos):
    soff = struct.unpack_from('<i', d, tpos)[0]
    vpos = tpos - soff
    vlen, olen = struct.unpack_from('<HH', d, vpos)
    nfields = (vlen - 4) // 2
    offs = [struct.unpack_from('<H', d, vpos + 4 + 2 * i)[0] for i in range(nfields)]
    return vlen, olen, offs

def u32(d, o): return struct.unpack_from('<I', d, o)[0]
def f32(d, o): return struct.unpack_from('<f', d, o)[0]

def decode(path):
    d = open(path, 'rb').read()
    root = u32(d, 0)
    _, _, offs = parse_table(d, root)
    assert offs[0], "root has no field 0 vector"
    vec = root + offs[0] + u32(d, root + offs[0])
    count = u32(d, vec)
    recs = [vec + 4 + 4 * i + u32(d, vec + 4 + 4 * i) for i in range(count)]
    rows = []
    for r in recs:
        _, _, ro = parse_table(d, r)
        def get(fi, default=0):
            return u32(d, r + ro[fi]) if fi < len(ro) and ro[fi] else default
        f0, f1, f2 = get(0), get(1), get(2)
        f4 = f32(d, r + ro[4]) if len(ro) > 4 and ro[4] else 0.0
        f5 = d[r + ro[5]] if len(ro) > 5 and ro[5] else 0
        rows.append([f0, f1, f2, round(f4, 4), f5])
    return rows

def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(2)
    src = sys.argv[1]
    out = sys.argv[2] if len(sys.argv) > 2 else os.path.join(
        os.path.dirname(os.path.abspath(__file__)), 'casbodyadjustments_rows.json')
    rows = decode(src)
    # verification
    assert len(rows) == 8850, f"expected 8850 rows, got {len(rows)}"
    keys = [(a, b, c) for a, b, c, _, _ in rows]
    assert len(set(keys)) == len(keys), "duplicate (f0,f1,f2) keys"
    pairs = set((a, b) for a, b, _, _, _ in rows)
    assert len(pairs) == 885, f"expected 885 pairs, got {len(pairs)}"
    steps = set(c for _, _, c, _, _ in rows)
    assert steps == set(range(2, 12)), f"unexpected steps: {sorted(steps)}"
    w = [f for _, _, _, f, _ in rows]
    assert min(w) >= 0.0 and max(w) <= 1.0, "weights out of [0,1]"
    json.dump(rows, open(out, 'w'))
    print(f"decoded {len(rows)} rows from {src} -> {out}")
    print(f"  pairs: {len(pairs)}, steps: {sorted(steps)}, "
          f"weights: min {min(w):.4f} max {max(w):.4f}, "
          f"non-1.0 rows: {sum(1 for x in w if x != 1.0)}")

if __name__ == '__main__':
    main()
