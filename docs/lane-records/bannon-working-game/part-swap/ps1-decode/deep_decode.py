#!/usr/bin/env python3
"""PS-1 deep decode: raw vtable-level field extraction for 2K26 CAS .jsfb files.

Builds on decode_jtables.py primitives (imported, not rewritten) but extracts
RAW field bytes bounded by the next field offset / olen, so adjacent fields
don't bleed into each other and small-int scalars aren't misread as uoffsets.
"""
import struct, sys, os, json, collections
sys.path.insert(0, '/home/hatch/workspace/bannon-2k26-caw/payload/tools/caw2k26')
import decode_jtables as dj

CAS = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS'

def u32(d, o): return struct.unpack_from('<I', d, o)[0]
def i32(d, o): return struct.unpack_from('<i', d, o)[0]
def u16(d, o): return struct.unpack_from('<H', d, o)[0]

def read_vtable(d, tpos):
    so = i32(d, tpos)
    vt = tpos - so
    vlen, olen = struct.unpack_from('<HH', d, vt)
    nfields = (vlen - 4) // 2
    offs = list(struct.unpack_from(f'<{nfields}H', d, vt + 4)) if nfields else []
    return vt, vlen, olen, offs

def root_vector(d):
    root_off = u32(d, 0)
    _, _, _, offs = read_vtable(d, root_off)
    if not offs or not offs[0]: return None, 0, d[4:8].decode('latin1')
    vec_pos = root_off + offs[0]
    vec = vec_pos + u32(d, vec_pos)
    return vec, u32(d, vec), d[4:8].decode('latin1')

def raw_fields(d, tpos, olen, offs):
    """Return {field_index: raw bytes} bounded by next field start / olen."""
    present = sorted((fo, fi) for fi, fo in enumerate(offs) if fo)
    out = {}
    for k, (fo, fi) in enumerate(present):
        end = present[k+1][0] if k+1 < len(present) else olen
        out[fi] = d[tpos+fo:tpos+end]
    return out

def iter_records_raw(d, vec, count):
    for i in range(count):
        epos = vec + 4 + 4*i
        if epos + 4 > len(d): break
        tpos = epos + u32(d, epos)
        if tpos >= len(d): continue
        try:
            _, vlen, olen, offs = read_vtable(d, tpos)
        except Exception:
            continue
        yield i, tpos, vlen, olen, offs, raw_fields(d, tpos, olen, offs)

def analyze(fn, max_show=12):
    d = open(fn, 'rb').read()
    vec, count, fid = root_vector(d)
    print(f"== {os.path.basename(fn)} size={len(d)} id={fid} records={count}")
    if vec is None:
        print("   no root vector"); return None
    shapes = collections.Counter()
    # per (shape, field): counter of raw bytes, plus first-seen index order
    vals = collections.defaultdict(collections.Counter)
    order = collections.defaultdict(list)  # per (shape,field): list of (idx, raw) first 40
    for i, tpos, vlen, olen, offs, rf in iter_records_raw(d, vec, count):
        shape = (vlen, olen, len(offs))
        shapes[shape] += 1
        for fi in range(len(offs)):
            raw = rf.get(fi)
            key = (shape, fi)
            vals[key][raw] += 1
            if len(order[key]) < 40:
                order[key].append((i, raw))
    for shape, n in shapes.most_common():
        print(f"  shape vlen={shape[0]} olen={shape[1]} nfields={shape[2]}: {n} records")
    for (shape, fi) in sorted(vals):
        c = vals[(shape, fi)]
        distinct = len(c)
        print(f"  shape={shape} f{fi}: {distinct} distinct raw values "
              f"(top {min(max_show, distinct)} shown)")
        for raw, cnt in c.most_common(max_show):
            if raw is None:
                print(f"      ABSENT x{cnt}")
            else:
                extra = ''
                if len(raw) == 4:
                    extra = f" u32={u32(raw,0)} f32={struct.unpack('<f', raw)[0]:.6g}"
                elif len(raw) == 2:
                    extra = f" u16={u16(raw,0)}"
                elif len(raw) == 8:
                    extra = (f" u64={struct.unpack('<Q', raw)[0]} "
                             f"u32s=({u32(raw,0)},{u32(raw,4)})")
                elif len(raw) == 1:
                    extra = f" u8={raw[0]}"
                print(f"      {raw.hex()} x{cnt}{extra}")
    return d, vec, count

if __name__ == '__main__':
    for fn in sys.argv[1:]:
        analyze(fn)
        print()
