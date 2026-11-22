#!/usr/bin/env python3
"""Stage 2: follow table references in 2K26 .jsfb files.
- CharMoveSetDataTable / CharProfileTable: follow field 1 into the sub-table,
  survey sub-table shapes and vector lengths.
- CAMMoveData: for each entry, classify every field (scalar / string / vector /
  table) by following uoffsets; collect name strings per field index.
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
    if o + 4 > len(d): return None
    n = u32(d, o)
    if n == 0 or n > 512 or o + 4 + n >= len(d): return None
    try: s = d[o+4:o+4+n].decode('utf-8')
    except UnicodeDecodeError: return None
    if all(32 <= ord(c) < 127 for c in s) and d[o+4+n] == 0:
        return s
    return None

def classify_field(d, tpos, fo, olen):
    """Classify a field at table offset fo. Returns (kind, detail)."""
    fp = tpos + fo
    # remaining bytes in table from this field
    # heuristic: if the 4 bytes look like a plausible forward uoffset, follow it
    if fp + 4 > len(d): return ('oob', None)
    u = u32(d, fp)
    tgt = fp + u
    if 0 < u < len(d) and tgt < len(d):
        s = try_string(d, tgt)
        if s is not None: return ('str', s)
        # vector? count plausible and elements in range
        cnt = u32(d, tgt)
        if 0 < cnt <= 10000 and tgt + 4 + 4*cnt <= len(d) and u >= 4:
            # check: vector of tables (each elem a forward uoffset) or scalars
            # peek first element as uoffset
            e0 = u32(d, tgt+4)
            if tgt+4+e0 < len(d) and e0 < len(d):
                # could be table vector; try reading vtable at target
                try:
                    vt, vl, ol, of = read_vtable(d, tgt+4+e0)
                    if 4 <= vl <= 512 and 4 <= ol <= 4096:
                        return ('vec_table', (cnt, vl, ol, len(of)))
                except Exception: pass
            return ('vec_scalar?', cnt)
        # table? first i32 = vtable soffset; vtable must be sane
        try:
            vt, vl, ol, of = read_vtable(d, tgt)
            if 4 <= vl <= 512 and 4 <= ol <= 8192 and vt < len(d):
                return ('table', (vl, ol, len(of)))
        except Exception: pass
    # scalar: report raw bytes (size guess from next field offset or olen)
    return ('scalar', d[fp:fp+8].hex())

def root_vector(d):
    root_off = u32(d, 0)
    _, _, _, offs = read_vtable(d, root_off)
    f0 = offs[0]
    vec_pos = root_off + f0
    vec = vec_pos + u32(d, vec_pos)
    return vec, u32(d, vec)

def subtable_survey(fn, field_idx=1, max_n=0):
    d = open(fn, 'rb').read()
    vec, count = root_vector(d)
    print(f"== {fn}: root count={count}")
    shapes = collections.Counter()
    vec_lens = collections.defaultdict(collections.Counter)
    samples = []
    n = count if not max_n else min(count, max_n)
    for i in range(n):
        epos = vec + 4 + 4*i
        tpos = epos + u32(d, epos)
        _, _, olen, offs = read_vtable(d, tpos)
        # field 0 scalar (id)
        f0raw = None
        if offs and offs[0]:
            fp = tpos + offs[0]
            f0raw = d[fp:fp+4].hex()
        fo = offs[field_idx]
        fp = tpos + fo
        tgt = fp + u32(d, fp)
        try:
            vt, vl, ol, of = read_vtable(d, tgt)
        except Exception as e:
            shapes[('ERR', str(e))] += 1
            continue
        shapes[(vl, ol, len(of))] += 1
        # classify sub-table fields
        sub = []
        for fi, sfo in enumerate(of):
            if sfo == 0:
                sub.append(None); continue
            k, det = classify_field(d, tgt, sfo, ol)
            sub.append((fi, k, det))
            if k.startswith('vec'):
                vec_lens[fi][det if not isinstance(det, tuple) else det[0]] += 1
        if len(samples) < 3:
            samples.append({'index': i, 'id_field0': f0raw, 'sub_tpos': tgt,
                            'vlen': vl, 'olen': ol, 'fields': sub})
    print("   sub-table shapes (vlen,olen,nfields): count")
    for k, v in shapes.most_common(10): print(f"     {k}: {v}")
    print("   vector-length dist per sub-field:")
    for fi in sorted(vec_lens):
        print(f"     field {fi}: {dict(vec_lens[fi].most_common(12))}")
    for s in samples:
        print(f"   sample idx={s['index']} id={s['id_field0']} sub_tpos={s['sub_tpos']} vlen={s['vlen']} olen={s['olen']}")
        for f in s['fields']:
            print(f"      {f}")
    return shapes, vec_lens, samples

def cam_survey(fn, max_n=0):
    d = open(fn, 'rb').read()
    vec, count = root_vector(d)
    print(f"== {fn}: root count={count}")
    field_kinds = collections.defaultdict(collections.Counter)
    name_by_field = collections.defaultdict(list)
    n = count if not max_n else min(count, max_n)
    for i in range(n):
        epos = vec + 4 + 4*i
        tpos = epos + u32(d, epos)
        _, _, olen, offs = read_vtable(d, tpos)
        for fi, fo in enumerate(offs):
            if fo == 0:
                field_kinds[fi]['absent'] += 1
                continue
            k, det = classify_field(d, tpos, fo, olen)
            field_kinds[fi][k] += 1
            if k == 'str' and len(name_by_field[fi]) < 8:
                name_by_field[fi].append(det)
    print("   field index -> kind distribution (first 56 fields):")
    for fi in sorted(field_kinds):
        tot = sum(field_kinds[fi].values())
        top = field_kinds[fi].most_common(4)
        ex = name_by_field.get(fi, [])
        print(f"     f{fi:2d} n={tot:6d} {top}" + (f"  e.g. {ex[:3]}" if ex else ""))
    return field_kinds

if __name__ == '__main__':
    mode = sys.argv[1]
    fn = sys.argv[2]
    mx = int(sys.argv[3]) if len(sys.argv) > 3 else 0
    if mode == 'sub':
        subtable_survey(fn, 1, mx)
    elif mode == 'cam':
        cam_survey(fn, mx)
