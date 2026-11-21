#!/usr/bin/env python3
"""Decode WWE 2K26 CAS jtables (.jsfb / FlatBuffers) into Bannon CAW parts.

Modes:
  survey <dir> [out.json]   Structural survey of every .jsfb in <dir>:
                            record counts (= part counts per category),
                            per-field kind distributions, string samples.
                            RUN THIS FIRST — its output tells you which field
                            holds the part name and which holds the part id.
  dump <dir> <outdir>       Full record dump per table (all fields,
                            classified values) as JSON.
  emit-ts <dumpdir> <out.ts> [--field-map map.json]
                            Generate src/data/caw2k26-parts.ts (the
                            CAW2K26_PARTS array) from a dump. The field map
                            says which field is the name / id / gender per
                            category; without one, the script uses the
                            survey heuristic (most-distinct string field =
                            name, first scalar field = id) and WARNs.

The .jsfb format (proven by the moveset lane on CAMMoveData et al.):
every .jsfb is a Google FlatBuffers buffer — u32 root offset, 4-byte file
id, root table holding a vector of record tables. No schema ships with the
game, so field meanings come from this survey, not from a .fbs file.

Field classification follows moveset-library-2k/work/jsfb_stage2.py
(classify_field): follow a plausible forward uoffset — if it lands on a
length-prefixed printable string it's a string; if it lands on a plausible
count + elements it's a vector; if a vtable reads sane there it's a table;
otherwise it's a scalar (reported as raw bytes + all numeric readings).

APPROVAL GATE: the pulled .jsfb files (vm-data/) were flagged by an
execution-risk check on 2026-11-20 when they were pulled from the VM. Do
NOT run this script against them until Mars / the parent agent approves
processing them. The survey/dump/emit code itself is safe to review —
it only reads bytes and writes JSON/TS next to the output path.
"""
import struct, sys, json, collections, os, re, glob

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

def scalar_readings(d, fp):
    """All numeric readings of the 8 bytes at fp (field width unknown)."""
    raw = d[fp:fp+8]
    out = {'hex': raw.hex()}
    if len(raw) >= 1: out['u8'] = raw[0]
    if len(raw) >= 2: out['u16'] = struct.unpack_from('<H', raw, 0)[0]
    if len(raw) >= 4:
        out['u32'] = struct.unpack_from('<I', raw, 0)[0]
        out['i32'] = struct.unpack_from('<i', raw, 0)[0]
        out['f32'] = struct.unpack_from('<f', raw, 0)[0]
    if len(raw) >= 8:
        out['u64'] = struct.unpack_from('<Q', raw, 0)[0]
    return out

def classify_field(d, tpos, fo):
    """Classify one field. Returns (kind, value)."""
    fp = tpos + fo
    if fp + 4 > len(d): return ('oob', None)
    u = u32(d, fp)
    tgt = fp + u
    if 0 < u < len(d) and tgt < len(d):
        s = try_string(d, tgt)
        if s is not None: return ('str', s)
        cnt = u32(d, tgt)
        if 0 < cnt <= 10000 and tgt + 4 + 4*cnt <= len(d) and u >= 4:
            e0 = u32(d, tgt+4)
            if tgt+4+e0 < len(d) and e0 < len(d):
                try:
                    vt, vl, ol, of = read_vtable(d, tgt+4+e0)
                    if 4 <= vl <= 512 and 4 <= ol <= 4096:
                        return ('vec_table', {'count': cnt, 'vlen': vl,
                                              'olen': ol, 'nfields': len(of)})
                except Exception: pass
            return ('vec_scalar?', cnt)
        try:
            vt, vl, ol, of = read_vtable(d, tgt)
            if 4 <= vl <= 512 and 4 <= ol <= 8192 and vt < len(d):
                return ('table', {'vlen': vl, 'olen': ol, 'nfields': len(of)})
        except Exception: pass
    return ('scalar', scalar_readings(d, fp))

def root_vector(d):
    root_off = u32(d, 0)
    _, _, _, offs = read_vtable(d, root_off)
    if not offs or not offs[0]: return None, 0, d[4:8].decode('latin1')
    vec_pos = root_off + offs[0]
    vec = vec_pos + u32(d, vec_pos)
    return vec, u32(d, vec), d[4:8].decode('latin1')

def iter_records(d, vec, count):
    for i in range(count):
        epos = vec + 4 + 4*i
        if epos + 4 > len(d): break
        tpos = epos + u32(d, epos)
        if tpos >= len(d): continue
        try:
            _, vlen, olen, offs = read_vtable(d, tpos)
        except Exception:
            continue
        yield i, tpos, vlen, olen, offs

def survey_file(fn):
    d = open(fn, 'rb').read()
    vec, count, fid = root_vector(d)
    out = {'file': os.path.basename(fn), 'size': len(d), 'file_id': fid,
           'root_vector_count': count}
    if vec is None:
        out['note'] = 'no root vector (not a table-list file?)'
        return out
    shapes = collections.Counter()
    field_kinds = collections.defaultdict(collections.Counter)
    str_samples = collections.defaultdict(list)
    str_distinct = collections.defaultdict(set)
    scalar_samples = collections.defaultdict(list)
    for i, tpos, vlen, olen, offs in iter_records(d, vec, count):
        shapes[(vlen, olen, len(offs))] += 1
        for fi, fo in enumerate(offs):
            if fo == 0:
                field_kinds[fi]['absent'] += 1
                continue
            k, v = classify_field(d, tpos, fo)
            field_kinds[fi][k] += 1
            if k == 'str':
                str_distinct[fi].add(v)
                if len(str_samples[fi]) < 8: str_samples[fi].append(v)
            elif k == 'scalar' and len(scalar_samples[fi]) < 5:
                scalar_samples[fi].append(v)
    out['table_shapes'] = {f"vlen={k[0]},olen={k[1]},nfields={k[2]}": v
                           for k, v in shapes.most_common(10)}
    fields = {}
    for fi in sorted(field_kinds):
        f = {'kinds': dict(field_kinds[fi])}
        if str_samples.get(fi):
            f['string_samples'] = str_samples[fi]
            f['distinct_strings'] = len(str_distinct[fi])
        if scalar_samples.get(fi):
            f['scalar_samples'] = scalar_samples[fi]
        fields[f'f{fi}'] = f
    out['fields'] = fields
    # Heuristic guess: name field = string field with most distinct values.
    best, bestn = None, -1
    for fi, vals in str_distinct.items():
        if len(vals) > bestn: best, bestn = fi, len(vals)
    if best is not None:
        out['heuristic_name_field'] = f'f{best} ({bestn} distinct strings)'
    return out

def dump_file(fn):
    """Full record dump: every record's every field, classified."""
    d = open(fn, 'rb').read()
    vec, count, fid = root_vector(d)
    recs = []
    if vec is not None:
        for i, tpos, vlen, olen, offs in iter_records(d, vec, count):
            rec = {'_index': i}
            for fi, fo in enumerate(offs):
                if fo == 0:
                    rec[f'f{fi}'] = None
                    continue
                k, v = classify_field(d, tpos, fo)
                rec[f'f{fi}'] = {'kind': k, 'value': v}
            recs.append(rec)
    return {'file': os.path.basename(fn), 'size': len(d), 'file_id': fid,
            'count': count, 'records': recs}

def slug(name):
    s = re.sub(r'[^A-Za-z0-9]+', '_', name).strip('_').lower()
    return s or 'unnamed'

def cmd_survey(argv):
    srcdir, outfn = argv[0], (argv[1] if len(argv) > 1 else None)
    files = sorted(glob.glob(os.path.join(srcdir, '**', '*.jsfb'), recursive=True))
    results = {}
    for fn in files:
        try:
            r = survey_file(fn)
        except Exception as e:
            r = {'file': os.path.basename(fn), 'error': str(e)}
        key = os.path.relpath(fn, srcdir)
        results[key] = r
        cnt = r.get('root_vector_count')
        print(f"{key}: size={r.get('size')} id={r.get('file_id')} records={cnt} "
              f"{r.get('heuristic_name_field', '')} {r.get('error', '')}")
    if outfn:
        json.dump(results, open(outfn, 'w'), indent=1)
        print(f"wrote {outfn} ({len(results)} files)")
    return results

def cmd_dump(argv):
    srcdir, outdir = argv[0], argv[1]
    os.makedirs(outdir, exist_ok=True)
    files = sorted(glob.glob(os.path.join(srcdir, '**', '*.jsfb'), recursive=True))
    for fn in files:
        rel = os.path.relpath(fn, srcdir)
        outp = os.path.join(outdir, rel + '.dump.json')
        os.makedirs(os.path.dirname(outp), exist_ok=True)
        try:
            dump = dump_file(fn)
        except Exception as e:
            dump = {'file': os.path.basename(fn), 'error': str(e)}
        json.dump(dump, open(outp, 'w'), indent=1)
        print(f"{rel}: {dump.get('count')} records -> {outp}")

def cmd_emit_ts(argv):
    dumpdir, outts = argv[0], argv[1]
    field_map = {}
    if '--field-map' in argv:
        field_map = json.load(open(argv[argv.index('--field-map') + 1]))
    # Category -> Bannon id prefix (must match src/data/caw2k26.ts).
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    parts = []
    counts = {}
    for dumpfn in sorted(glob.glob(os.path.join(dumpdir, '**', '*.dump.json'),
                                   recursive=True)):
        dump = json.load(open(dumpfn))
        if 'error' in dump: continue
        cat = os.path.basename(dump['file'])[:-5]  # strip .jsfb
        if cat.startswith('_') or dump.get('count', 0) == 0: continue
        fm = field_map.get(cat, {})
        name_f = fm.get('nameField')
        id_f = fm.get('idField')
        # Heuristic fallback: name = string field with most distinct values.
        if name_f is None:
            distinct = collections.defaultdict(set)
            for rec in dump['records']:
                for k, v in rec.items():
                    if k.startswith('f') and isinstance(v, dict) and v.get('kind') == 'str':
                        distinct[k].add(v['value'])
            if distinct:
                name_f = max(distinct, key=lambda k: len(distinct[k]))
                print(f"WARN {cat}: no field map — guessing name field {name_f} "
                      f"({len(distinct[name_f])} distinct strings)")
        if id_f is None:
            # first scalar field present on most records
            present = collections.Counter()
            for rec in dump['records']:
                for k, v in rec.items():
                    if k.startswith('f') and isinstance(v, dict) and v.get('kind') == 'scalar':
                        present[k] += 1
            if present:
                id_f = present.most_common(1)[0][0]
        n = 0
        for rec in dump['records']:
            nv = rec.get(name_f) if name_f else None
            name = nv['value'] if isinstance(nv, dict) and nv.get('kind') == 'str' else None
            if not name or name == 'TBD':
                continue  # TBD/unnamed records enter as ID-only in a later pass
            iv = rec.get(id_f) if id_f else None
            pid = None
            if isinstance(iv, dict) and iv.get('kind') == 'scalar':
                pid = iv['value'].get('u32')
            parts.append({'category': cat, 'name': name, 'partId': pid,
                          '_rec': rec['_index']})
            n += 1
        counts[cat] = {'records': dump.get('count'), 'named_parts': n}
    # Emit TS. Prefixes come from caw2k26.ts at runtime — the generated file
    # imports the category table and builds itemIds from it.
    lines = [
        '// caw2k26-parts.ts — GENERATED by tools/caw2k26/decode_jtables.py emit-ts.',
        '// Do not hand-edit: re-run the decoder. Part names are verbatim from',
        '// the 2K26 jtables; TBD/unnamed records are skipped (they enter as',
        '// ID-only entries in a later pass, same as the moveset library).',
        "import { caw2k26Category, type Caw2k26Part } from './caw2k26';",
        '',
        'function slug(name: string): string {',
        "    return name.replace(/[^A-Za-z0-9]+/g, '_').replace(/^_+|_+$/g, '').toLowerCase() || 'unnamed';",
        '}',
        '',
        'const RAW: Array<{ category: string; name: string; partId?: number }> = [',
    ]
    for p in parts:
        pid = f", partId: {p['partId']}" if p['partId'] is not None else ''
        lines.append(f"    {{ category: {json.dumps(p['category'])}, "
                     f"name: {json.dumps(p['name'])}{pid} }},")
    lines += [
        '];',
        '',
        'export const CAW2K26_PARTS: Caw2k26Part[] = RAW.map((p) => {',
        '    const cat = caw2k26Category(p.category);',
        '    const prefix = cat ? cat.idPrefix : `2k26_${p.category.toLowerCase()}_`;',
        '    return {',
        '        itemId: `${prefix}${slug(p.name)}`,',
        '        name: p.name,',
        '        category: p.category,',
        '        partId: p.partId,',
        '    };',
        '});',
        '',
        f'export const CAW2K26_PART_COUNT = CAW2K26_PARTS.length; // {len(parts)}',
        '',
    ]
    open(outts, 'w').write('\n'.join(lines))
    print(f"wrote {outts}: {len(parts)} named parts across {len(counts)} categories")
    for cat, c in sorted(counts.items()):
        print(f"  {cat}: {c['named_parts']} named / {c['records']} records")
    json.dump(counts, open(outts + '.counts.json', 'w'), indent=1)

if __name__ == '__main__':
    if len(sys.argv) < 3:
        print(__doc__)
        sys.exit(2)
    mode = sys.argv[1]
    if mode == 'survey':
        cmd_survey(sys.argv[2:])
    elif mode == 'dump':
        cmd_dump(sys.argv[2:])
    elif mode == 'emit-ts':
        cmd_emit_ts(sys.argv[2:])
    else:
        print(f"unknown mode: {mode} (survey|dump|emit-ts)")
        sys.exit(2)
