#!/usr/bin/env python3
"""Stage 3: dump the 2K26 moveset sub-table contents for a few characters.
CharMoveSetDataTable entry = {u16 charId, moveset table}
moveset table fields:
  0: vec of 358 slot tables (5 fields, olen 8)
  1: vec of 5 scalars
  2: vec of 36 scalars
  3: ? (uoffset)
  4: vec of 3 small tables (2 fields)
  5: vec of 2 scalars
  6: ? (uoffset)
"""
import struct, sys, json

def u32(d, o): return struct.unpack_from('<I', d, o)[0]
def i32(d, o): return struct.unpack_from('<i', d, o)[0]
def u16(d, o): return struct.unpack_from('<H', d, o)[0]

def read_vtable(d, tpos):
    so = i32(d, tpos)
    vt = tpos - so
    vlen, olen = struct.unpack_from('<HH', d, vt)
    nfields = (vlen - 4) // 2
    offs = struct.unpack_from(f'<{nfields}H', d, vt + 4) if nfields else ()
    return vt, vlen, olen, list(offs)

def root_vector(d):
    root_off = u32(d, 0)
    _, _, _, offs = read_vtable(d, root_off)
    vec_pos = root_off + offs[0]
    vec = vec_pos + u32(d, vec_pos)
    return vec, u32(d, vec)

def get_entry(d, vec, i):
    epos = vec + 4 + 4*i
    return epos + u32(d, epos)

def follow(d, tpos, fo):
    fp = tpos + fo
    return fp + u32(d, fp)

def dump_char(d, vec, idx, nslots=12):
    tpos = get_entry(d, vec, idx)
    _, _, olen, offs = read_vtable(d, tpos)
    cid = u16(d, tpos + offs[0])
    ms = follow(d, tpos, offs[1])
    _, _, mlen, moffs = read_vtable(d, ms)
    print(f"--- char idx={idx} charId={cid} moveset@={ms} olen={mlen} field_offs={moffs}")
    # field 0: 358 slot tables
    v0 = follow(d, ms, moffs[0])
    cnt0 = u32(d, v0)
    print(f"  f0 slots vec@{v0} count={cnt0}")
    for s in range(min(nslots, cnt0)):
        spos = v0 + 4 + 4*s
        st = spos + u32(d, spos)
        _, vl, ol, soffs = read_vtable(d, st)
        vals = []
        for fi, fo in enumerate(soffs):
            if fo == 0:
                vals.append(None); continue
            fp = st + fo
            # size: next field offset or olen
            nxt = [x for x in soffs if x > fo] + [ol]
            sz = min(nxt) - fo
            raw = d[fp:fp+max(sz,1)]
            if sz == 1: v = raw[0]
            elif sz == 2: v = struct.unpack('<H', raw)[0]
            elif sz == 4: v = struct.unpack('<I', raw)[0]
            elif sz == 8: v = struct.unpack('<Q', raw)[0]
            else: v = raw.hex()
            vals.append(v)
        print(f"    slot[{s}] tpos={st} olen={ol} vlen={vl} fields={vals}")
    # field 1: 5 scalars
    v1 = follow(d, ms, moffs[1])
    c1 = u32(d, v1)
    vals1 = [u32(d, v1+4+4*k) for k in range(c1)]
    print(f"  f1 vec@{v1} count={c1} vals={vals1}")
    # field 2: 36 scalars
    v2 = follow(d, ms, moffs[2])
    c2 = u32(d, v2)
    vals2 = [u32(d, v2+4+4*k) for k in range(c2)]
    print(f"  f2 vec@{v2} count={c2} vals={vals2}")
    # field 3: follow
    f3 = follow(d, ms, moffs[3])
    print(f"  f3 -> @{f3} first32={d[f3:f3+32].hex(' ')}")
    try:
        vt, vl, ol, of = read_vtable(d, f3)
        print(f"      as table: vlen={vl} olen={ol} fields={of}")
    except Exception as e:
        print(f"      not a table: {e}")
    # field 4: 3 tables
    v4 = follow(d, ms, moffs[4])
    c4 = u32(d, v4)
    print(f"  f4 vec@{v4} count={c4}")
    for k in range(c4):
        ep = v4 + 4 + 4*k
        tp = ep + u32(d, ep)
        _, vl, ol, of = read_vtable(d, tp)
        vals = []
        for fi, fo in enumerate(of):
            if fo == 0: vals.append(None); continue
            fp = tp + fo
            nxt = [x for x in of if x > fo] + [ol]
            sz = min(nxt) - fo
            raw = d[fp:fp+max(sz,1)]
            vals.append(struct.unpack('<I', raw)[0] if sz==4 else raw.hex() if sz!=2 else struct.unpack('<H', raw)[0])
        print(f"    f4[{k}] tpos={tp} olen={ol} vlen={vl} fields={vals}")
    # field 5: 2 scalars
    v5 = follow(d, ms, moffs[5])
    c5 = u32(d, v5)
    vals5 = [u32(d, v5+4+4*k) for k in range(c5)]
    print(f"  f5 vec@{v5} count={c5} vals={vals5}")
    # field 6: follow
    f6 = follow(d, ms, moffs[6])
    print(f"  f6 -> @{f6} first32={d[f6:f6+32].hex(' ')}")
    try:
        vt, vl, ol, of = read_vtable(d, f6)
        print(f"      as table: vlen={vl} olen={ol} fields={of}")
    except Exception as e:
        print(f"      not a table: {e}")

d = open(sys.argv[1], 'rb').read()
vec, count = root_vector(d)
print(f"root count={count}")
for idx in [int(x) for x in sys.argv[2:]] or [0]:
    dump_char(d, vec, idx)
