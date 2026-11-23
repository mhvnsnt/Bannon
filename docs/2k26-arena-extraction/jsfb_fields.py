#!/usr/bin/env python3
"""Field-level dumper for WWE 2K26 .jsfb layout files (no schema).
For each table in the root vector, dumps every field as f32/i32/u32 +
string/vector/table interpretation, so layout records (name + x/y/w/h)
can be identified by value patterns.
Usage: python3 jsfb_fields.py <file.jsfb> [max_entries] [only_shape]
"""
import struct, sys, json, collections

def u32(d, o): return struct.unpack_from('<I', d, o)[0]
def i32(d, o): return struct.unpack_from('<i', d, o)[0]
def f32(d, o): return struct.unpack_from('<f', d, o)[0]
def u16(d, o): return struct.unpack_from('<H', d, o)[0]

def read_vtable(d, tpos):
    so = i32(d, tpos)
    vt = tpos - so
    vlen, olen = struct.unpack_from('<HH', d, vt)
    nfields = (vlen - 4) // 2
    offs = struct.unpack_from(f'<{nfields}H', d, vt + 4) if nfields else ()
    return vt, vlen, olen, list(offs)

def try_string(d, o):
    if o + 4 > len(d): return None
    n = u32(d, o)
    if n > 4096 or o + 4 + n > len(d): return None
    try:
        s = d[o+4:o+4+n].decode('utf-8')
    except UnicodeDecodeError:
        return None
    if all(32 <= ord(c) < 127 or c in '\t' for c in s) and n > 0:
        return s
    return None

def main():
    fn = sys.argv[1]
    mx = int(sys.argv[2]) if len(sys.argv) > 2 else 0
    only_shape = sys.argv[3] if len(sys.argv) > 3 else None
    d = open(fn, 'rb').read()
    root_off = u32(d, 0)
    fid = d[4:8].decode('latin1')
    vt, vlen, olen, offs = read_vtable(d, root_off)
    f0 = offs[0] if offs else 0
    vec_pos = root_off + f0
    vec = vec_pos + u32(d, vec_pos)
    count = u32(d, vec)
    print(f"== {fn}: id={fid} root_vec_count={count}")
    n = count if not mx else min(count, mx)
    for i in range(n):
        epos = vec + 4 + 4*i
        tpos = epos + u32(d, epos)
        try:
            vt2, vlen2, olen2, offs2 = read_vtable(d, tpos)
        except Exception as e:
            print(f"[{i}] ERR {e}")
            continue
        shape = f"v{vlen2}/o{olen2}/n{len(offs2)}"
        if only_shape and only_shape not in shape:
            continue
        parts = []
        for fi, fo in enumerate(offs2):
            if fo == 0:
                continue
            fp = tpos + fo
            # scalar interpretations (only if the field looks inline: 4 bytes)
            f = f32(d, fp); iv = i32(d, fp); uv = u32(d, fp)
            # offset interpretation
            interp = ''
            try:
                tgt = fp + uv
                s = try_string(d, tgt)
                if s is not None:
                    interp = f' str="{s[:60]}"'
                elif tgt + 4 <= len(d):
                    cnt = u32(d, tgt)
                    if 0 < cnt <= 100000 and tgt + 4 + 4*cnt <= len(d):
                        interp = f' vec[{cnt}]'
            except Exception:
                pass
            # only show float if it looks like a sane float
            fs = f"{f:.4g}" if abs(f) < 1e6 and f == f else "nan/inf"
            parts.append(f"f{fi}: f32={fs} i32={iv} u32={uv}{interp}")
        print(f"[{i}] {shape} tpos={tpos}")
        for p in parts:
            print(f"    {p}")

if __name__ == '__main__':
    main()
