#!/usr/bin/env python3
"""PS-1: raw-field dumps of CASPartCategories / CASPartTags / CASFacialParts."""
import struct, json, collections
from deep_decode import read_vtable, root_vector, iter_records_raw, u32

CAS = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS'

def try_string(d, o):
    if o + 4 > len(d): return None
    n = u32(d, o)
    if n == 0 or n > 512 or o + 4 + n > len(d): return None
    try: s = d[o+4:o+4+n].decode('utf-8')
    except UnicodeDecodeError: return None
    if all(32 <= ord(c) < 127 for c in s) and d[o+4+n] == 0:
        return s
    return None

def dump(fn, outfn, resolve_strings=True):
    d = open(fn, 'rb').read()
    vec, count, fid = root_vector(d)
    print(f"== {fn.split('/')[-1]} size={len(d)} id={fid} records={count}")
    recs = []
    for i, tpos, vlen, olen, offs, rf in iter_records_raw(d, vec, count):
        rec = {'i': i, 'shape': (vlen, olen, len(offs))}
        for fi, raw in sorted(rf.items()):
            # try uoffset -> string / vector
            val = {'raw': raw.hex()}
            if len(raw) >= 4:
                u = u32(raw, 0)
                tgt = tpos + offs[fi] + u
                if 0 < u < len(d) and tgt < len(d):
                    s = try_string(d, tgt)
                    if s is not None:
                        val['str'] = s
                    else:
                        cnt = u32(d, tgt)
                        if 0 < cnt <= 10000 and tgt + 4 + 4*cnt <= len(d):
                            # vector: try table elements
                            try:
                                e0 = u32(d, tgt+4)
                                vt, vl, ol, of = read_vtable(d, tgt+4+e0)
                                if 4 <= vl <= 512 and 4 <= ol <= 4096:
                                    val['vec_table'] = {'count': cnt, 'vlen': vl, 'olen': ol, 'nfields': len(of)}
                                else:
                                    val['vec_scalar?'] = {'count': cnt}
                            except Exception:
                                val['vec_scalar?'] = {'count': cnt}
                        else:
                            try:
                                vt, vl, ol, of = read_vtable(d, tgt)
                                if 4 <= vl <= 512 and 4 <= ol <= 8192:
                                    val['table'] = {'vlen': vl, 'olen': ol, 'nfields': len(of)}
                            except Exception:
                                pass
            if len(raw) == 1: val['u8'] = raw[0]
            elif len(raw) == 2: val['u16'] = struct.unpack('<H', raw)[0]
            elif len(raw) == 4:
                val['u32'] = u32(raw, 0)
                val['f32'] = struct.unpack('<f', raw)[0]
            elif len(raw) == 8: val['u64'] = struct.unpack('<Q', raw)[0]
            rec[f'f{fi}'] = val
        recs.append(rec)
    json.dump(recs, open(outfn, 'w'), indent=1)
    print(f"  wrote {outfn} ({len(recs)} records)")
    return recs

cats = dump(f'{CAS}/CASPartCategories.jsfb', 'caspartcategories_raw.json')
print("\nCASPartCategories raw (all 99):")
for r in cats:
    f = {k: (v.get('str', v.get('u16', v.get('u32', v.get('u8', v.get('raw')))))) for k, v in r.items() if k.startswith('f')}
    print(f"  {r['i']:2d} shape={r['shape']} {f}")
