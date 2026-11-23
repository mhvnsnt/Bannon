#!/usr/bin/env python3
"""Deep-parse one CharMoveSetDataTable entry (per-character moveset) and dump
its vectors. Read-only; prints to stdout.
Usage: python3 parse_charmoveset.py [entry_index]"""
import struct, sys, collections

def u32(d,o): return struct.unpack_from('<I',d,o)[0]
def i32(d,o): return struct.unpack_from('<i',d,o)[0]

d = open('CharMoveSetDataTable.jsfb','rb').read()
root = u32(d,0)
so = i32(d,root); vt = root-so
vlen, olen = struct.unpack_from('<HH', d, vt)
offs = struct.unpack_from(f'<{(vlen-4)//2}H', d, vt+4)
vec = root+offs[0]+u32(d, root+offs[0])
count = u32(d, vec)

def vtable(tpos):
    s = i32(d,tpos); v = tpos-s
    vl, ol = struct.unpack_from('<HH', d, v)
    return v, vl, ol, struct.unpack_from(f'<{(vl-4)//2}H', d, v+4)

def dump_table(tpos, label):
    v, vl, ol, o3 = vtable(tpos)
    vals = []
    for fi, fo in enumerate(o3):
        if fo == 0:
            vals.append(None); continue
        p = tpos+fo
        vals.append((fi, fo, d[p:p+8].hex(), u32(d,p)))
    print(f'  {label} olen={ol} nfields={len(o3)} {vals}')
    return ol, o3

idx = int(sys.argv[1]) if len(sys.argv) > 1 else 1
epos = vec+4+4*idx; tpos = epos+u32(d,epos)
v, vl, ol, o2 = vtable(tpos)
cid = u32(d, tpos+o2[0])
fp = tpos+o2[1]; sub = fp+u32(d,fp)
print(f'entry {idx} charId={cid} subtable@{hex(sub)}')
sv, svl, sol, so2 = vtable(sub)
print(f'subtable: vlen={svl} olen={sol} nfields={len(so2)} field_offs={so2}')

def vec_at(field):
    p = sub+so2[field]; tgt = p+u32(d,p); cnt = u32(d,tgt)
    return tgt, cnt

def vec_scalars(tgt, cnt, fmt='<I', sz=4):
    return [struct.unpack_from(fmt, d, tgt+4+i*sz)[0] for i in range(cnt)]

for f in (0, 1, 2, 4, 5):
    tgt, cnt = vec_at(f)
    print(f'f{f}: vector count={cnt} @{hex(tgt)}')
    # try scalar u32 interpretation first
    try:
        sc = vec_scalars(tgt, cnt)
        print(f'   as u32 scalars: {sc[:12]}{"..." if cnt>12 else ""}')
    except Exception as e:
        print(f'   scalar read failed: {e}')
    # try table interpretation (guarded)
    shapes = collections.Counter()
    ok = True
    for i in range(cnt):
        ep = tgt+4+4*i
        try:
            tp = ep+u32(d,ep)
            if tp < 0 or tp >= len(d):
                ok = False; break
            _, vl2, ol2, o3 = vtable(tp)
            shapes[(vl2, ol2, len(o3))] += 1
        except Exception:
            ok = False; break
    if ok:
        print(f'   as tables shapes: {dict(shapes)}')
        for i in range(min(cnt, 6)):
            ep = tgt+4+4*i; tp = ep+u32(d,ep)
            dump_table(tp, f'f{f}[{i}]')
    else:
        print('   NOT a vector of tables')

for f in (3, 6):
    p = sub+so2[f]; tgt3 = p+u32(d,p)
    print(f'f{f} -> {hex(tgt3)} bytes: {d[tgt3:tgt3+64].hex()}')
