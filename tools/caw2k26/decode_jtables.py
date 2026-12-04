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

APPROVAL GATE — CLEARED 2026-11-21 ~06:49: Mars's "keep working on
everything / get it all done" directive explicitly covered running this
decoder against the pulled .jsfb files. The run happened the same morning
(see tools/caw2k26/README.md and docs/2K26-JTABLE-DECODE.md).

FORMAT FINDINGS from that run (2026-11-21, all 54 jtables decoded):
  * The jtable root table has THREE fields: f0 is a 1-byte flag, f1 is the
    vector of rich part records (55-62 fields each), f2 is a same-count
    vector of 1-field wrappers around a 20-slot sub-vector (per-part
    auxiliary data, not dumped). root_vector() picks the richest vector.
  * Part records carry NO names: the only strings are zero/bitmask flag
    fields. f0 = the game's numeric part id (unique when present, ~82%
    of records); f13 = a 64-bit per-part hash (present + unique on 100%
    of the 14,404 main-table records). emit-ts therefore emits ID-only
    entries; real names come from the SDB string pass (join on f13).
  * The 4 bakedfile01 tables differ: CASTextures HAS real names (16 body
    slot names); SkinColors is colour data with sub-tables, no f13.
    Both use the record index as partId (see field-map.json).
  * _MasterLookupList/_List.jsfb is a vector of 74 strings: the jtable
    filenames (63 named, 11 empty slots). 11 referenced jtables are not
    in the local copy (BODY, BODY_HAIR, HEAD, CHECK_HEAD_HAIR,
    FACE_PHOTO_MASK, BODY_DEFORMITY_MASK, MANNEQUIN, HEADTEXTURE,
    FULLBODY_BLEND, STITCH, SKIN_COLOR).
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
    if 0 < u < len(d) and tgt + 4 <= len(d):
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

def root_vectors(d):
    """All root-table fields that are vectors of tables.

    The CAS jtables' root table has THREE fields, not one: f0 is a 1-byte
    flag, f1 is the vector of rich part records (55-62 fields each), and f2
    is a same-count vector of 1-field wrappers around a 20-slot sub-vector
    (per-part auxiliary data). The old code assumed field 0 was the record
    vector and read a uoffset out of the 1-byte flag field, which exploded
    on every jtable. Returns a list of dicts, richest-record vector first.
    """
    root_off = u32(d, 0)
    _, _, _, offs = read_vtable(d, root_off)
    cands = []
    for fi, fo in enumerate(offs):
        if fo == 0:
            continue
        fp = root_off + fo
        if fp + 4 > len(d):
            continue
        u = u32(d, fp)
        tgt = fp + u
        if not (0 < u < len(d) and tgt + 4 <= len(d)):
            continue
        cnt = u32(d, tgt)
        if not (0 < cnt <= 200000 and tgt + 4 + 4 * cnt <= len(d)):
            continue
        # Validate: first few elements must point at sane tables.
        nfields = None
        ok = 0
        for i in range(min(cnt, 4)):
            epos = tgt + 4 + 4 * i
            tpos = epos + u32(d, epos)
            if tpos >= len(d):
                break
            try:
                _, vl, ol, of = read_vtable(d, tpos)
            except Exception:
                break
            if not (4 <= vl <= 1024 and 4 <= ol <= 8192):
                break
            nfields = len(of)
            ok += 1
        if ok:
            cands.append({'field': fi, 'offset': fo, 'vec': tgt,
                          'count': cnt, 'rec_nfields': nfields})
    cands.sort(key=lambda c: -(c['rec_nfields'] or 0))
    return cands

def root_vector(d):
    cands = root_vectors(d)
    if not cands:
        return None, 0, d[4:8].decode('latin1')
    best = cands[0]
    return best['vec'], best['count'], d[4:8].decode('latin1')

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
    try:
        out['root_vectors'] = root_vectors(d)
    except Exception as e:
        out['root_vectors_error'] = str(e)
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

def _is_placeholder_name(s):
    """True for the bitmask/zero strings the classifier picks up ('000000',
    '011100', '1111100000000001') — those are flag fields misread as
    strings, never part names."""
    return bool(re.fullmatch(r'[01]+', s)) or s in ('TBD', '')

def cmd_emit_ts(argv):
    dumpdir, outts = argv[0], argv[1]
    field_map = {}
    if '--field-map' in argv:
        field_map = json.load(open(argv[argv.index('--field-map') + 1]))
    parts = []
    counts = {}
    for dumpfn in sorted(glob.glob(os.path.join(dumpdir, '**', '*.dump.json'),
                                   recursive=True)):
        dump = json.load(open(dumpfn))
        if 'error' in dump: continue
        cat = os.path.basename(dump['file'])[:-5]  # strip .jsfb
        if cat.startswith('_') or dump.get('count', 0) == 0: continue
        fm = field_map.get(cat, {})
        # Field map pins: nameField null = no names in this table (ID-only),
        # idField 'index' = record index is the part id, hashField null =
        # no f13 hash in this table's schema. Defaults are the jtable
        # standard, verified across all 52 main tables on 2026-11-21:
        #   f0  = the game's numeric part id (unique when present, ~82%)
        #   f13 = 64-bit per-part hash (present + unique on 100%)
        #   no string field holds a part name in ANY jtable.
        name_f = fm.get('nameField', 'AUTO')
        id_f = fm.get('idField', 'f0')
        hash_f = fm.get('hashField', 'f13')
        if name_f == 'AUTO':
            # Name = string field with many distinct REAL values. The
            # zero/bitmask strings don't count (see _is_placeholder_name).
            distinct = collections.defaultdict(set)
            for rec in dump['records']:
                for k, v in rec.items():
                    if k.startswith('f') and isinstance(v, dict) and v.get('kind') == 'str':
                        distinct[k].add(v['value'])
            name_f = None
            if distinct:
                best = max(distinct, key=lambda k: len(distinct[k]))
                real = [v for v in distinct[best]
                        if not _is_placeholder_name(v)]
                if len(real) >= max(3, len(dump['records']) // 2):
                    name_f = best
                else:
                    print(f"NOTE {cat}: no name field "
                          f"(best string field {best} has "
                          f"{len(real)} real strings of {len(dump['records'])} "
                          f"records) — emitting ID-only entries")
        n_named = n_idonly = n_pid = n_hash = 0
        for rec in dump['records']:
            name = None
            if name_f:
                nv = rec.get(name_f)
                if (isinstance(nv, dict) and nv.get('kind') == 'str'
                        and not _is_placeholder_name(nv['value'])):
                    name = nv['value']
            pid = None
            if id_f == 'index':
                pid = rec['_index']
            elif id_f:
                iv = rec.get(id_f)
                if isinstance(iv, dict) and iv.get('kind') == 'scalar':
                    pid = iv['value'].get('u32')
            h = None
            if hash_f:
                hv = rec.get(hash_f)
                if isinstance(hv, dict) and hv.get('kind') == 'scalar':
                    h = '%016x' % hv['value'].get('u64', 0)
            parts.append({'category': cat, 'name': name, 'partId': pid,
                          'hash': h, '_rec': rec['_index']})
            if name: n_named += 1
            else: n_idonly += 1
            if pid is not None: n_pid += 1
            if h: n_hash += 1
        counts[cat] = {'records': dump.get('count'), 'named_parts': n_named,
                       'id_only_parts': n_idonly, 'with_partId': n_pid,
                       'with_hash': n_hash}
    # Emit TS. itemId = category prefix + category + '_' + partId (or the
    # f13 hash when the record has no f0). The category MUST be in the id:
    # 931 (prefix, partId) pairs collide across categories that share a
    # prefix (e.g. HEAD_TYPE and HEAD_OTHER both use head_2k26_).
    # Names are null for every table except CASTextures — the jtables carry
    # no part names; the SDB string pass fills them in later.
    lines = [
        '// caw2k26-parts.ts — GENERATED by tools/caw2k26/decode_jtables.py emit-ts.',
        '// Do not hand-edit: re-run the decoder. Decoded 2026-11-21 from the',
        '// 54 2K26 CAS jtables (14,440 records).',
        '//',
        '// ID-ONLY PASS: the jtables carry NO part names — the only strings in',
        '// the part records are zero/bitmask flag fields. Every entry below is',
        '// an ID-only entry (name: null) except CASTextures, whose 16 slot',
        '// names (head, torso, arm_l, ...) are real. Display names show as',
        '// "<Category label> #<partId>" until the SDB string pass resolves',
        '// real names; itemIds are STABLE and do not change when names land.',
        '//',
        '// itemId scheme: <category idPrefix><category lower>_<partId>, e.g.',
        '// hair_2k26_hair_123. The category is part of the id because 931',
        '// (prefix, partId) pairs collide across categories sharing a prefix.',
        '// Records with no f0 part id (~18%) use h + the first 12 hex chars',
        '// of their f13 hash instead, e.g. hair_2k26_hair_h17bda764eb54.',
        '// CAW2K26_PART_HASHES maps every itemId to its full f13 64-bit hash',
        '// (hex) — the stable join key for the SDB name pass.',
        '//',
        '// NOTE: this module imports ./caw2k26 (category table + part type),',
        '// which lands with PR #210 (muse/2k26-boltin-creation). Until that',
        '// PR merges, this file does not compile standalone.',
        "import { caw2k26Category, type Caw2k26Part } from './caw2k26';",
        '',
        'function slug(name: string): string {',
        "    return name.replace(/[^A-Za-z0-9]+/g, '_').replace(/^_+|_+$/g, '').toLowerCase() || 'unnamed';",
        '}',
        '',
        'const RAW: Array<{ category: string; name: string | null; partId?: number; hash?: string; rec: number }> = [',
    ]
    for p in parts:
        name = json.dumps(p['name'])
        pid = f", partId: {p['partId']}" if p['partId'] is not None else ''
        h = f", hash: {json.dumps(p['hash'])}" if p['hash'] else ''
        lines.append(f"    {{ category: {json.dumps(p['category'])}, "
                     f"name: {name}{pid}{h}, rec: {p['_rec']} }},")
    lines += [
        '];',
        '',
        'export const CAW2K26_PARTS: Caw2k26Part[] = RAW.map((p) => {',
        '    const cat = caw2k26Category(p.category);',
        '    const prefix = cat ? cat.idPrefix : `2k26_${p.category.toLowerCase()}_`;',
        '    const label = cat ? cat.label : p.category;',
        '    const suffix = p.name !== null',
        '        ? slug(p.name)',
        '        : p.partId !== undefined',
        '            ? String(p.partId)',
        "            : `h${(p.hash ?? '').slice(0, 12)}`;",
        '    const display = p.name ?? `${label} #${p.partId !== undefined ? p.partId : `rec${p.rec + 1}`}`;',
        '    return {',
        '        itemId: `${prefix}${p.category.toLowerCase()}_${suffix}`,',
        '        name: display,',
        '        category: p.category,',
        '        partId: p.partId,',
        '    };',
        '});',
        '',
        '/** itemId -> full f13 64-bit part hash (16 hex chars). The stable join',
        ' *  key for the SDB name pass; also the source of the h-suffix itemIds',
        ' *  for records with no f0 part id. CASTextures / SkinColors records',
        ' *  have no f13 hash and are absent here. */',
        'export const CAW2K26_PART_HASHES: Record<string, string> = {};',
        'CAW2K26_PARTS.forEach((p, i) => {',
        '    const h = RAW[i].hash;',
        '    if (h) CAW2K26_PART_HASHES[p.itemId] = h;',
        '});',
        '',
        f'export const CAW2K26_PART_COUNT = CAW2K26_PARTS.length; // {len(parts)}',
        '',
    ]
    open(outts, 'w').write('\n'.join(lines))
    print(f"wrote {outts}: {len(parts)} parts across {len(counts)} categories "
          f"({sum(c['named_parts'] for c in counts.values())} named, "
          f"{sum(c['id_only_parts'] for c in counts.values())} ID-only)")
    for cat, c in sorted(counts.items()):
        print(f"  {cat}: {c['named_parts']} named + {c['id_only_parts']} ID-only "
              f"/ {c['records']} records (partId {c['with_partId']}, hash {c['with_hash']})")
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
