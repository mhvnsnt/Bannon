#!/usr/bin/env python3
"""Memoized structural probe for 2K26 GROUP .jsfb files (params).

Group files (GameplayGroup, MotionParameterGroup, MovieDataTable,
SuperstarDataTable) are NOT root-vector files: the root table itself
holds many sections (vectors/tables). A naive recursive dump explodes:
FlatBuffers shares subtrees, so memoize by table position and cap depth.

Output: per-root-field kind + counts + float/int samples (params are
mostly float vectors). No full expansion.
"""
import struct, sys, json, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from jsfb_dump import u32, i32, u16, read_vtable, try_string

def f32(d, o):
    return struct.unpack_from('<f', d, o)[0]

def probe_table(d, tpos, depth, max_depth, memo):
    if tpos in memo:
        return {'$ref': tpos}
    _, vlen, olen, offs = read_vtable(d, tpos)
    out = {}
    memo.add(tpos)
    for fi, fo in enumerate(offs):
        if fo == 0:
            out[f'f{fi}'] = None
            continue
        out[f'f{fi}'] = probe_field(d, tpos, offs, olen, fi, fo, depth, max_depth, memo)
    return out

def probe_field(d, tpos, offs, olen, fi, fo, depth, max_depth, memo):
    fp = tpos + fo
    if fp + 4 > len(d):
        return {'raw': 'oob'}
    u = u32(d, fp)
    tgt = fp + u
    if 0 < u < len(d) and tgt < len(d):
        s = try_string(d, tgt)
        if s is not None:
            return {'str': s}
        cnt = u32(d, tgt)
        if 0 < cnt <= 100000 and tgt + 4 + 4*cnt <= len(d) and u >= 4:
            # vector of tables?
            try:
                e0 = u32(d, tgt+4)
                read_vtable(d, tgt+4+e0)
                if cnt > 1:
                    read_vtable(d, tgt+8+u32(d, tgt+8))
                if depth >= max_depth:
                    return {'vec_table': {'count': cnt}}
                elems = []
                for k in range(min(cnt, 200)):
                    ep = tgt + 4 + 4*k
                    tp = ep + u32(d, ep)
                    try:
                        elems.append(probe_table(d, tp, depth+1, max_depth, memo))
                    except Exception as e:
                        elems.append({'raw': f'err:{e}'})
                return {'vec_table': {'count': cnt, 'elems': elems}}
            except Exception:
                pass
            # vector of scalars: f32 + u32 samples (params are floats)
            n = min(cnt, 64)
            floats = [round(f32(d, tgt+4+4*k), 4) for k in range(n)]
            ints = [u32(d, tgt+4+4*k) for k in range(n)]
            return {'vec_f32': {'count': cnt, 'f32_sample': floats,
                                'u32_sample': ints}}
        try:
            read_vtable(d, tgt)
            if depth >= max_depth:
                return {'table': {'$ref': tgt}}
            return {'table': probe_table(d, tgt, depth+1, max_depth, memo)}
        except Exception:
            pass
    # scalar: width from vtable gaps
    nxt = [x for x in offs if x > fo] + [olen]
    sz = min(nxt) - fo
    if sz == 1:
        return {'i': d[fp]}
    if sz == 2:
        return {'i': u16(d, fp)}
    if sz == 4:
        return {'i': u32(d, fp), 'f': round(f32(d, fp), 4)}
    if sz == 8:
        return {'i': struct.unpack_from('<Q', d, fp)[0]}
    return {'raw': d[fp:fp+sz].hex()}

def main():
    fn = sys.argv[1]
    max_depth = int(sys.argv[2]) if len(sys.argv) > 2 else 3
    outfn = sys.argv[3] if len(sys.argv) > 3 else None
    d = open(fn, 'rb').read()
    root_off = u32(d, 0)
    fid = d[4:8].decode('latin1')
    memo = set()
    root = probe_table(d, root_off, 0, max_depth, memo)
    out = {'file': os.path.basename(fn), 'size': len(d), 'file_id': fid,
           'root': root, 'memo_tables': len(memo)}
    print(f"{fn}: root {len(root)} fields, {len(memo)} distinct tables memoized")
    if outfn:
        json.dump(out, open(outfn, 'w'), indent=1)
        print(f"wrote {outfn}")
    else:
        print(json.dumps(out, indent=1)[:6000])

if __name__ == '__main__':
    main()
