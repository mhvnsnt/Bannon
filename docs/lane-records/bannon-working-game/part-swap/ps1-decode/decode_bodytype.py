#!/usr/bin/env python3
"""PS-1: decode BODY_TYPE / HEAD_TYPE jtable twin vectors."""
import struct, collections, json, os
from deep_decode import read_vtable, u32, i32, raw_fields

CAS = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS'

def try_string(d, o):
    if o + 4 > len(d): return None
    n = u32(d, o)
    if n == 0 or n > 4096 or o + 4 + n > len(d): return None
    try: s = d[o+4:o+4+n].decode('utf-8')
    except UnicodeDecodeError: return None
    if all(32 <= ord(c) < 127 for c in s): return s
    return None

def decode_vec(d, vec_pos):
    """vec_pos = position of the u32 count. Returns (count, kind, items)."""
    cnt = u32(d, vec_pos)
    if cnt == 0 or cnt > 100000: return cnt, 'bad', []
    # heuristic: vector of tables if first element offset lands on a sane vtable
    e0pos = vec_pos + 4
    e0 = u32(d, e0pos)
    is_table = False
    try:
        vt, vl, ol, of = read_vtable(d, e0pos + e0)
        if 4 <= vl <= 512 and 4 <= ol <= 8192: is_table = True
    except Exception:
        pass
    if is_table:
        items = []
        for j in range(cnt):
            ep = vec_pos + 4 + 4*j
            tp = ep + u32(d, ep)
            try:
                _, vlen, olen, offs = read_vtable(d, tp)
                items.append({'vlen': vlen, 'olen': olen,
                              'fields': {fi: raw.hex() for fi, raw in raw_fields(d, tp, olen, offs).items()}})
            except Exception as e:
                items.append({'error': str(e)})
        return cnt, 'vec_table', items
    # vector of scalars: try u32s, then u8s
    vals = [u32(d, vec_pos + 4 + 4*j) for j in range(cnt)]
    return cnt, 'vec_u32?', vals

def decode_jtable(fn):
    d = open(fn, 'rb').read()
    root_off = u32(d, 0)
    _, _, _, offs = read_vtable(d, root_off)
    print(f"== {os.path.basename(fn)} size={len(d)} id={d[4:8]!r} root_offs={offs}")
    out = {}
    for fi, fo in enumerate(offs):
        if fo == 0: continue
        fp = root_off + fo
        # field width = next field offset - this, or olen - fo
        present = sorted(o for o in offs if o)
        idx = present.index(fo)
        nxt = present[idx+1] if idx+1 < len(present) else None
        width = (nxt - fo) if nxt else None
        raw = d[fp:fp+(width or 8)]
        if width == 1:
            print(f"  f{fi}: u8 = {raw[0]}")
            out[f'f{fi}'] = raw[0]
            continue
        u = u32(d, fp)
        tgt = fp + u
        s = try_string(d, tgt)
        if s is not None:
            print(f"  f{fi}: STRING {s!r}"); out[f'f{fi}'] = s; continue
        cnt, kind, items = decode_vec(d, tgt)
        print(f"  f{fi}: uoffset->{tgt} count={cnt} kind={kind}")
        out[f'f{fi}'] = {'count': cnt, 'kind': kind}
        if kind == 'vec_table':
            shapes = collections.Counter((x.get('vlen'), x.get('olen')) for x in items if 'vlen' in x)
            print(f"      table shapes: {dict(shapes)}")
            # field value sets
            fvals = collections.defaultdict(collections.Counter)
            for x in items:
                if 'fields' not in x: continue
                for k, v in x['fields'].items():
                    fvals[k][v] += 1
            for k in sorted(fvals, key=int):
                c = fvals[k]
                print(f"      field f{k}: {len(c)} distinct; top {c.most_common(6)}")
            out[f'f{fi}']['items'] = items
        else:
            print(f"      values: {items[:20]}{'...' if len(items) > 20 else ''}")
            out[f'f{fi}']['values'] = items
    return out

bt = decode_jtable(f'{CAS}/jtables/BODY_TYPE.jsfb')
print()
ht = decode_jtable(f'{CAS}/jtables/HEAD_TYPE.jsfb')
json.dump({'BODY_TYPE': bt, 'HEAD_TYPE': ht}, open('body_head_type.json', 'w'), indent=1, default=str)
print("\nwrote body_head_type.json")
