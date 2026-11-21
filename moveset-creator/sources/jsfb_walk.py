#!/usr/bin/env python3
"""Generic FlatBuffers structural walker for WWE 2K26 .jsfb files (no schema).

.jsfb = FlatBuffers: u32 root offset, 4-byte file id, root table.
Walks the root vector-of-tables and surveys table shapes + strings.
Usage: python3 jsfb_walk.py <file.jsfb> [max_entries]
Output: JSON summary next to the script + printed digest.
"""
import struct, sys, json, collections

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

def try_string(d, o):
    """If offset o holds a flatbuffers string, return it."""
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

def walk(fn, max_entries=0):
    d = open(fn, 'rb').read()
    root_off = u32(d, 0)
    fid = d[4:8].decode('latin1')
    vt, vlen, olen, offs = read_vtable(d, root_off)
    out = {'file': fn, 'size': len(d), 'file_id': fid, 'root_off': root_off,
           'root_vtable': {'vlen': vlen, 'olen': olen, 'fields': offs}}
    # root field 0 assumed vector of tables
    f0 = offs[0] if offs else 0
    if not f0:
        print(json.dumps(out, indent=1)); return out
    vec_pos = root_off + f0
    vec = vec_pos + u32(d, vec_pos)
    count = u32(d, vec)
    out['root_vector'] = {'at': vec, 'count': count}
    shapes = collections.Counter()
    field_counts = collections.Counter()
    samples = []
    strings_found = []
    n = count if not max_entries else min(count, max_entries)
    for i in range(n):
        epos = vec + 4 + 4*i
        tpos = epos + u32(d, epos)
        try:
            vt2, vlen2, olen2, offs2 = read_vtable(d, tpos)
        except Exception as e:
            shapes[('ERR', str(e))] += 1
            continue
        shapes[(vlen2, olen2, len(offs2))] += 1
        field_counts[len(offs2)] += 1
        if len(samples) < 5:
            # dump raw field values
            fields = []
            for fi, fo in enumerate(offs2):
                if fo == 0:
                    fields.append(None); continue
                fp = tpos + fo
                raw = d[fp:fp+8].hex()
                # try as uoffset -> string/vector/table
                interp = None
                try:
                    tgt = fp + u32(d, fp)
                    s = try_string(d, tgt)
                    if s is not None: interp = ('str', s)
                    elif tgt + 4 <= len(d):
                        cnt = u32(d, tgt)
                        if 0 < cnt <= 100000 and tgt + 4 + 4*cnt <= len(d):
                            interp = ('vec?', cnt)
                except Exception:
                    pass
                fields.append({'f': fi, 'off': fo, 'raw8': raw, 'interp': interp})
            samples.append({'index': i, 'tpos': tpos, 'vlen': vlen2, 'olen': olen2, 'fields': fields})
    out['table_shapes'] = {f"vlen={k[0]},olen={k[1]},nfields={k[2]}": v for k, v in shapes.most_common(20)}
    out['field_count_dist'] = dict(field_counts)
    out['samples'] = samples
    # extract all flatbuffer-style strings in file (len-prefixed, printable)
    strs = []
    o = 0
    while o < len(d) - 5:
        s = try_string(d, o)
        if s is not None and len(s) >= 2:
            strs.append((o, s))
            o += 4 + len(s) + 1
        else:
            o += 1
    out['string_count'] = len(strs)
    out['strings_sample'] = [s for _, s in strs[:50]]
    out['strings_all'] = [s for _, s in strs]
    print(f"== {fn}: size={len(d)} id={fid} root_vec_count={count}")
    print(f"   table shapes (top): {dict(list(shapes.most_common(5)))}")
    print(f"   field-count dist: {dict(field_counts)}")
    print(f"   strings found: {len(strs)}")
    return out

if __name__ == '__main__':
    fn = sys.argv[1]
    mx = int(sys.argv[2]) if len(sys.argv) > 2 else 0
    out = walk(fn, mx)
    js = fn + '.walk.json'
    json.dump(out, open(js, 'w'), indent=1)
    print(f"   wrote {js}")
