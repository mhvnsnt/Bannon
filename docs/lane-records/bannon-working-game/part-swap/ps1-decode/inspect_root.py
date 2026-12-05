#!/usr/bin/env python3
"""PS-1: generic FlatBuffer root-table inspector + BodyMorphTypes/region dump."""
import struct, collections, json, os, glob
from deep_decode import read_vtable, root_vector, iter_records_raw, u32, i32, raw_fields

CAS = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS'

def try_string(d, o):
    if o + 4 > len(d): return None
    n = u32(d, o)
    if n == 0 or n > 4096 or o + 4 + n > len(d): return None
    try: s = d[o+4:o+4+n].decode('utf-8')
    except UnicodeDecodeError: return None
    if all(32 <= ord(c) < 127 for c in s):
        return s
    return None

def inspect_root(fn):
    d = open(fn, 'rb').read()
    print(f"== {os.path.basename(fn)} size={len(d)} id={d[4:8]!r}")
    root_off = u32(d, 0)
    print(f"   root offset={root_off}")
    vt, vlen, olen, offs = read_vtable(d, root_off)
    print(f"   root vtable: vlen={vlen} olen={olen} nfields={len(offs)} offs={offs}")
    for fi, fo in enumerate(offs):
        if fo == 0:
            print(f"   f{fi}: ABSENT"); continue
        fp = root_off + fo
        u = u32(d, fp)
        tgt = fp + u
        info = f"   f{fi} @+{fo}: raw={d[fp:fp+8].hex()} u32={u}"
        if 0 < u < len(d) and tgt < len(d):
            s = try_string(d, tgt)
            if s is not None:
                info += f" -> STRING {s!r}"
            else:
                cnt = u32(d, tgt)
                if 0 < cnt <= 100000 and tgt + 4 + 4*cnt <= len(d):
                    # vector? check first element as table
                    e0 = u32(d, tgt+4) if cnt else 0
                    info += f" -> possible vector count={cnt} first_elem_off={e0}"
                try:
                    vt2, vl2, ol2, of2 = read_vtable(d, tgt)
                    if 4 <= vl2 <= 512 and 4 <= ol2 <= 8192:
                        info += f" -> TABLE vlen={vl2} olen={ol2} nfields={len(of2)}"
                except Exception:
                    pass
        print(info)
    return d

for fn in [f'{CAS}/jtables/BODY_TYPE.jsfb', f'{CAS}/jtables/HEAD_TYPE.jsfb',
           f'{CAS}/jtables/CASTextures.jsfb', f'{CAS}/jtables/SkinColors.jsfb']:
    inspect_root(fn)
    print()
