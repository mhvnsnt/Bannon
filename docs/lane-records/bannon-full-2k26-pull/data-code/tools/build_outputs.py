#!/usr/bin/env python3
"""Build the landed 2K26 decoded-table JSONs for lane (f) data-code.

Reads the workdir dumps (tools/jsfb_dump.py output), the 7 CAK catalogs,
ENG.strings.json (SDB) and the repo's charid-names file, and emits compact
runtime JSONs under stage/ (mirroring repo paths).

Compaction rules (the raw dumps are 81MB of {"i":..,"f":..} wrappers):
  - scalars -> plain ints (4-byte fields keep float ONLY when the float
    reading is finite and the int reading is not a plausible id/hash;
    params files keep both — they are landed separately as probes).
  - u64 hashes -> resolved catalog path when the FNV-1a 64 join hits,
    else the hash as a hex string under *_hash.
  - null fields dropped; _index dropped.
  - vectors of tables -> compacted recursively (depth <= 2 for profiles).
"""
import json, gzip, os, struct, collections

HERE = os.path.dirname(os.path.abspath(__file__))
WORK = os.path.dirname(HERE)
DUMPS = os.path.join(WORK, 'dumps')
STAGE = os.path.join(WORK, 'stage')
os.makedirs(STAGE, exist_ok=True)

CATALOGS = [
    ('bakedfile00', '/home/hatch/workspace/bannon-2k26-boltin/coverage/bakedfile00-catalog.json.gz'),
    ('bakedfile01', '/home/hatch/workspace/bannon-fitgirl-unpack/catalogs/bakedfile01-catalog.json.gz'),
    ('bakedfile02', '/home/hatch/workspace/bannon-fitgirl-unpack/catalogs/bakedfile02-catalog.json.gz'),
    ('bakedfile03', '/home/hatch/workspace/bannon-verify-and-complete/lanes/sourcing-2k25-2k26/bakedfile03-catalog.json.gz'),
    ('bakedfile50', '/home/hatch/workspace/bannon-fitgirl-unpack/catalogs/bakedfile50-catalog.json.gz'),
    ('bakedfile52', '/home/hatch/workspace/bannon-verify-and-complete/lanes/sourcing-2k25-2k26/bakedfile52-catalog.json.gz'),
    ('bakedfile90', '/home/hatch/workspace/bannon-2k26-boltin/coverage/bakedfile90-catalog.json.gz'),
]

def fnv1a64(s):
    h = 14695981039346656037
    for b in s.encode('utf-8'):
        h ^= b
        h = (h * 1099511628211) & 0xFFFFFFFFFFFFFFFF
    return h

def load_catalog_index():
    idx = {}
    stats = {}
    for cak, fn in CATALOGS:
        d = json.load(gzip.open(fn, 'rt'))
        files = d['files'] if isinstance(d, dict) else d
        n = 0
        exp = 0
        for e in files:
            name = e.get('name') or e.get('nativeName')
            if not name:
                continue
            n += 1
            exp += e.get('expandedSize', 0) or 0
            idx.setdefault(fnv1a64(name.lower()), name)
        stats[cak] = {'files': n, 'expanded_bytes': exp,
                      'catalog_gz_bytes': os.path.getsize(fn)}
    return idx, stats

IDX, CATSTATS = load_catalog_index()
print(f'catalog index: {len(IDX)} paths')

def I(v):
    """Plain int out of a dump scalar, else None."""
    if isinstance(v, dict):
        return v.get('i')
    return v

def S(v):
    if isinstance(v, dict) and 'str' in v:
        return v['str']
    return None

def u64_of(v):
    """u64 int out of a scalar or a 12-byte raw (u64 + u32 zero)."""
    if isinstance(v, dict) and 'i' in v:
        return v['i']
    if isinstance(v, dict) and 'raw' in v:
        raw = bytes.fromhex(v['raw'])
        if len(raw) >= 8:
            return struct.unpack_from('<Q', raw, 0)[0]
    return None

def resolve(v):
    """(path or None, hash-hex or None) for a u64 hash field."""
    h = u64_of(v)
    if h is None:
        return None, None
    return IDX.get(h), f'{h:016x}'

def load_dump(rel):
    return json.load(open(os.path.join(DUMPS, rel + '.dump.json')))['records']

def write_stage(rel, obj):
    p = os.path.join(STAGE, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w') as f:
        json.dump(obj, f, indent=1, sort_keys=False)
    print(f'wrote {rel} ({os.path.getsize(p)} B)')
    return p

META = {
    'source_game': 'WWE 2K26 v1.06 (FitGirl)',
    'decoder': 'tools/jsfb/jsfb_dump.py (recursive FlatBuffers walker, no schema)',
    'decoded_date': '2026-11-22',
    'lane': 'bannon-full-2k26-pull/data-code',
}

# ---------------------------------------------------------------- names
# SuperstarLogos f0 = charId*100 for 419/472 rows; charid-names.json (255)
# covers the rest. SDB gives nothing for charIds (no name table in SDB).
NAMES = {}
sl = load_dump('Logo/SuperstarLogos.jsfb')
for r in sl:
    f0 = I(r.get('f0'))
    nm = S(r.get('f1'))
    if f0 is not None and nm and f0 % 100 == 0:
        NAMES[f0 // 100] = nm
try:
    cn = json.load(open(os.path.join(WORK, 'charid-names.json')))
    names_map = cn.get('names') or cn.get('charIds') or {}
    if isinstance(names_map, dict):
        for k, v in names_map.items():
            try:
                NAMES.setdefault(int(k), v if isinstance(v, str) else v.get('name'))
            except (ValueError, TypeError):
                pass
except FileNotFoundError:
    pass
print(f'charId names: {len(NAMES)}')

# ------------------------------------------------------- 1. character assembly
cm = load_dump('Characters/CharacterMapping.jsfb')
ct = load_dump('Characters/CostumesTable.jsfb')
ct_by_uid = {}
for r in ct:
    uid = I(r.get('f0'))
    if uid is not None:
        ct_by_uid[uid] = r
chars = {}
join_stats = {'cm_rows': len(cm), 'ct_rows': len(ct),
              'cm_uid_in_ct': 0, 'cm_uid_missing_ct': 0,
              'base_mcd_resolved': 0, 'base_mcd_total': 0,
              'base_mtls_resolved': 0, 'base_mtls_total': 0,
              'attire_mcd_resolved': 0, 'attire_mcd_total': 0,
              'attire_mtls_resolved': 0, 'attire_mtls_total': 0}
for r in cm:
    cid = I(r.get('f0'))
    uid = I(r.get('f1'))
    attire_idx = I(r.get('f2'))
    if attire_idx is None:
        attire_idx = 0
    if uid in ct_by_uid:
        join_stats['cm_uid_in_ct'] += 1
    else:
        join_stats['cm_uid_missing_ct'] += 1
    att = {'attire': attire_idx, 'costumeUid': uid}
    for field, key, sk in [('f5', 'baseModelMcd', 'base_mcd'),
                           ('f6', 'baseModelMtls', 'base_mtls'),
                           ('f7', 'attireMcd', 'attire_mcd'),
                           ('f8', 'attireMtls', 'attire_mtls')]:
        p, h = resolve(r.get(field))
        join_stats[sk + '_total'] += 1
        if p:
            join_stats[sk + '_resolved'] += 1
            att[key] = p
        elif h:
            att[key + 'Hash'] = h
    # unresolved character/attire-level hashes (Tier 4 CAK assets)
    for field, key in [('f3', 'charHash'), ('f4', 'attireHash')]:
        h = u64_of(r.get(field))
        if h is not None:
            att[key] = f'{h:016x}'
    f12h = u64_of(r.get('f12'))
    if f12h is not None:
        att['extraHash'] = f'{f12h:016x}'
    f10 = I(r.get('f10'))
    if f10 is not None:
        att['flagF10'] = f10
    f11 = I(r.get('f11'))
    if f11 is not None:
        att['flagF11'] = f11
    chars.setdefault(cid, {'charId': cid, 'name': NAMES.get(cid),
                           'attires': []})['attires'].append(att)
for c in chars.values():
    c['attires'].sort(key=lambda a: a['attire'])
out = {'_meta': dict(META, source_file='Characters/CharacterMapping.jsfb',
                     counts={'characters': len(chars), 'attire_rows': len(cm)},
                     field_map={'f0': 'charId', 'f1': 'costumeUid (joins CostumesTable.f0)',
                                'f2': 'attireIndex (absent=0)',
                                'f3': 'char-level u64 hash (unresolved: Tier 4 CAK asset)',
                                'f4': 'attire-level u64 hash (unresolved: Tier 4 CAK asset)',
                                'f5': 'baseModel .mcd (FNV-1a 64 of lowercase path)',
                                'f6': 'baseModel .mtls (FNV-1a 64 of lowercase path)',
                                'f7': 'attire .mcd (FNV-1a 64 of lowercase path)',
                                'f8': 'attire .mtls (FNV-1a 64 of lowercase path)',
                                'f10': 'flag (1 or absent)', 'f11': 'small int (unresolved)',
                                'f12': '12-byte struct: u64 hash + u32 zero'},
                     join_stats=join_stats,
                     note='Path hashes are FNV-1a 64 of the LOWERCASED catalog path. '
                          'Unresolved hashes point at the 7 unmapped CAKs (Tier 4).'),
       'characters': [chars[k] for k in sorted(chars)]}
write_stage('assets/data/wwe2k26-character-assembly.json', out)

# ------------------------------------------------------- 2. costumes
costumes = []
for r in ct:
    uid = I(r.get('f0'))
    row = {'costumeUid': uid, 'charId': I(r.get('f1')),
           'f2': I(r.get('f2')), 'f3': I(r.get('f3'))}
    if isinstance(r.get('f0'), dict) and 'raw' in r['f0']:
        row['costumeUidRaw'] = r['f0']['raw']
        row['costumeUid'] = None
    costumes.append({k: v for k, v in row.items() if v is not None})
out = {'_meta': dict(META, source_file='Characters/CostumesTable.jsfb',
                     counts={'rows': len(ct)},
                     field_map={'f0': 'costumeUid (joins CharacterMapping.f1; 5 rows carry a 6-byte struct instead)',
                                'f1': 'charId', 'f2': 'small int / slot (None, 1-10, or a 11-407 sequence block)',
                                'f3': '1 or absent'},
                     note='1,048 costume UIDs have no CharacterMapping row (CAW/shared/cutscene costumes).'),
       'costumes': costumes}
write_stage('assets/data/wwe2k26-costumes.json', out)

# ------------------------------------------------------- 3. char profiles (compact)
cp = load_dump('Roster/CharProfileTable.jsfb')
profiles = []
for r in cp:
    cid = I(r.get('f0'))
    f1 = r.get('f1')
    prof = {'charId': cid}
    if isinstance(f1, dict) and 'table' in f1:
        t = f1['table']
        prof['kind'] = 'table'
        # top-level scalar fields only (depth 1); nested shapes summarized
        fields = {}
        for k, v in t.items():
            if v is None:
                continue
            if isinstance(v, dict) and 'i' in v and len(v) <= 2:
                fields[k] = v['i']
            elif isinstance(v, dict) and 'vec_scalars' in v:
                fields[k] = {'vec': v['vec_scalars']['count'],
                             'values': v['vec_scalars']['u32'][:32]}
            elif isinstance(v, dict) and 'vec' in v:
                fields[k] = {'vec_table': len(v['vec']) if isinstance(v['vec'], list) else v['vec']}
            elif isinstance(v, dict) and 'table' in v:
                tt = v['table']
                fields[k] = {'table': {kk: (vv.get('i') if isinstance(vv, dict) else vv)
                                       for kk, vv in tt.items() if vv is not None}}
            elif isinstance(v, dict) and 'str' in v:
                fields[k] = v['str']
        prof['fields'] = fields
    elif isinstance(f1, dict) and 'vec_scalars' in f1:
        prof['kind'] = 'vec_scalars'
        prof['count'] = f1['vec_scalars']['count']
        prof['values'] = f1['vec_scalars']['u32']
    elif f1 is None:
        prof['kind'] = 'absent'
    else:
        prof['kind'] = 'other'
    profiles.append(prof)
out = {'_meta': dict(META, source_file='Roster/CharProfileTable.jsfb',
                     counts={'rows': len(cp)},
                     field_map={'f0': 'charId (u16; 65528-65535 are sentinel/CAW ids)',
                                'f1': 'profile blob: nested table (702 rows) or flat u32 vector (220 rows)'},
                     note='Profile-field semantics (attributes/AI) are NOT yet labeled: '
                          'the nested tables carry hashes + small ints + vectors whose '
                          'meaning needs cross-referencing with gameplay. Values here '
                          'are exact; labels are follow-up for the working-game program.'),
       'profiles': profiles}
write_stage('assets/data/wwe2k26-char-profiles.json', out)

# ------------------------------------------------------- 4. props
pd = load_dump('Props/PropsData/PropsData_AssetMap.jsfb')
props = []
pstats = collections.Counter()
for r in pd:
    row = {'propId': I(r.get('f0')), 'name': S(r.get('f2'))}
    if I(r.get('f1')) is not None:
        row['f1'] = I(r.get('f1'))
    if I(r.get('f3')) is not None:
        row['f3'] = I(r.get('f3'))
    for field, key in [('f4', 'mcd'), ('f5', 'mtls'), ('f6', 'jsfb'), ('f7', 'ycl')]:
        p, h = resolve(r.get(field))
        if p:
            row[key] = p
            pstats[key + '_resolved'] += 1
        elif h:
            row[key + 'Hash'] = h
            pstats[key + '_unresolved'] += 1
    for field, key in [('f8', 'hashF8'), ('f9', 'hashF9'), ('f11', 'hashF11'), ('f12', 'hashF12')]:
        h = u64_of(r.get(field))
        if h is not None:
            row[key] = f'{h:016x}'
    if I(r.get('f10')) is not None:
        row['f10'] = I(r.get('f10'))
    f14h = u64_of(r.get('f14'))
    if f14h is not None:
        row['hashF14'] = f'{f14h:016x}'
    props.append({k: v for k, v in row.items() if v is not None})
out = {'_meta': dict(META, source_file='Props/PropsData/PropsData_AssetMap.jsfb',
                     counts={'rows': len(pd)},
                     field_map={'f0': 'propId', 'f1': 'small int', 'f2': 'prop NAME string',
                                'f3': '1 or absent', 'f4': 'prop .mcd (FNV-1a 64 path)',
                                'f5': 'prop .mtls', 'f6': 'prop .jsfb (behavior)',
                                'f7': 'prop .ycl (collision)', 'f8/f9/f11/f12/f14': 'u64 hashes (unresolved: Tier 4)',
                                'f10': 'u32'},
                     join_stats=dict(pstats),
                     note='f4/f5 resolve 808/808; f6 353/353; f7 89/89. The unresolved '
                          'hashes are Tier 4 CAK assets (textures).'),
       'props': props}
write_stage('assets/data/wwe2k26-props.json', out)

# ------------------------------------------------------- 5. arena definitions (32 in hand)
AD_DIR = os.path.join(WORK, 'dumps-arenaDefs')
defs = {}
slot_stats = collections.Counter()
for fn in sorted(os.listdir(AD_DIR)):
    if not fn.endswith('.dump.json'):
        continue
    num = fn[len('ArenaDefinition_'):len('ArenaDefinition_') + 5]
    d = json.load(open(os.path.join(AD_DIR, fn)))
    slots = []
    for r in d['records']:
        slot = {'slot': I(r.get('f0'))}
        f4 = r.get('f4')
        if isinstance(f4, dict) and 'str' in f4:
            slot['variantName'] = f4['str']
        elif I(f4) is not None:
            slot['variant'] = I(f4)
        p, h = resolve(r.get('f5'))
        if p:
            slot['partFile'] = p
        elif h:
            slot['partFileHash'] = h
        f3h = u64_of(r.get('f3'))
        if f3h is not None:
            slot['hashF3'] = f'{f3h:016x}'
        slots.append(slot)
        slot_stats[I(r.get('f0'))] += 1
    defs[num] = {'arenaNumber': int(num), 'slots': slots}
out = {'_meta': dict(META, source_files='Environment/ArenaDefs/ArenaDefinition_*.jsfb (bf03 subset)',
                     counts={'arenas': len(defs)},
                     field_map={'f0': 'slot id (see slot ids below)',
                                'f4': 'variant: small int (28/32/36) or a NAME string (e.g. Modern_PPV1)',
                                'f5': 'part-file hash (FNV-1a 64 of lowercase path)',
                                'f6/f7': 'empty tables (override blocks, unused when empty)'},
                     slot_ids={'3': 'Arena_Preload', '4': 'Barricade', '7': 'variant-name slot (e.g. Modern_PPV1)',
                               '8': 'Ceiling_Lighting', '10': 'Floor', '11': 'Fence',
                               '12': 'Floor_Mattress', '15': 'Global_Illumination (ibl)',
                               '21': 'Skydome', '23': 'Stadium', '26': 'Ring (Ring_Default)'},
                     note='Slot ids earned from the resolved part-file paths (SummerSlam 621 '
                          'sample + cross-arena consistency). Only 32 of 198 ArenaDefinition '
                          'files are extracted (bf03 subset); the rest need bf01 extraction '
                          '(arena-files lane). No positions in these files: part models are '
                          'authored in ring/arena space (see docs/2K26-RING-ASSEMBLY.md).'),
       'arenas': [defs[k] for k in sorted(defs)]}
write_stage('assets/data/wwe2k26-arena-definitions.json', out)

# ------------------------------------------------------- 6. movies
mr = load_dump('Movies/MovieRegistry.jsfb')
tp = load_dump('Movies/SuperstarTronPackages.jsfb')
movies = []
mstats = {'bk2_resolved': 0, 'bk2_unresolved': 0}
for r in mr:
    row = {'movieId': I(r.get('f0')), 'type': I(r.get('f1'))}
    if I(r.get('f3')) is not None:
        row['f3'] = I(r.get('f3'))
    p, h = resolve(r.get('f4'))
    if p:
        row['bk2'] = p
        mstats['bk2_resolved'] += 1
    elif h:
        row['bk2Hash'] = h
        mstats['bk2_unresolved'] += 1
    f6h = u64_of(r.get('f6'))
    if f6h is not None:
        row['hashF6'] = f'{f6h:016x}'
    movies.append({k: v for k, v in row.items() if v is not None})
mrids = {m['movieId'] for m in movies if m.get('movieId') is not None}
tron = []
tstats = {'movie_refs': 0, 'movie_refs_resolved': 0}
for r in tp:
    ids = [I(r.get(f)) for f in ['f1', 'f2', 'f3', 'f4', 'f5']]
    ids = [x for x in ids if x is not None]
    tstats['movie_refs'] += len(ids)
    tstats['movie_refs_resolved'] += sum(1 for x in ids if x in mrids)
    tron.append({'packageId': I(r.get('f0')), 'movieIds': ids})
out = {'_meta': dict(META, source_files='Movies/MovieRegistry.jsfb + Movies/SuperstarTronPackages.jsfb',
                     counts={'movies': len(movies), 'tron_packages': len(tron)},
                     field_map={'registry': {'f0': 'movieId', 'f1': 'type (1-5, 10, 13)',
                                             'f3': 'u32 bank hash', 'f4': '.bk2 video (FNV-1a 64 path)',
                                             'f6': 'u64 hash (unresolved)'},
                                'tron': {'f0': 'packageId', 'f1-f5': '5 movieIds (entrance/victory slots)'}},
                     join_stats={**mstats, **tstats},
                     note='Only 163 .bk2 paths resolve: most titantron videos live in the '
                          'unmapped CAKs (bf90 catalogues 219 .bk2; the rest are Tier 4).'),
       'movies': movies, 'tronPackages': tron}
write_stage('assets/data/wwe2k26-movies.json', out)

# ------------------------------------------------------- 7. logos
logos = {}
for name, rel in [('superstar', 'Logo/SuperstarLogos.jsfb'),
                  ('crowdSigns', 'Logo/CrowdSigns.jsfb'),
                  ('arena', 'Logo/ArenaLogos.jsfb'),
                  ('wweDesigns', 'Logo/WWEDesigns.jsfb')]:
    rows = []
    for r in load_dump(rel):
        row = {'id': I(r.get('f0'))}
        nm = S(r.get('f1'))
        if nm is not None:
            row['nameOrPath'] = nm
        elif I(r.get('f1')) is not None:
            row['f1'] = I(r.get('f1'))
        if I(r.get('f2')) is not None:
            row['f2'] = I(r.get('f2'))
        h = u64_of(r.get('f3'))
        if h is not None:
            p = IDX.get(h)
            if p:
                row['texture'] = p
            else:
                row['textureHash'] = f'{h:016x}'
        f5 = r.get('f5')
        if isinstance(f5, dict) and 'vec_scalars' in f5:
            row['flags13'] = f5['vec_scalars']['u32']
        f6h = u64_of(r.get('f6'))
        if f6h is not None:
            row['hashF6'] = f'{f6h:016x}'
        rows.append({k: v for k, v in row.items() if v is not None})
    logos[name] = rows
out = {'_meta': dict(META, source_files='Logo/*.jsfb (bf02)',
                     counts={k: len(v) for k, v in logos.items()},
                     field_map={'f0': 'logo id (SuperstarLogos: charId*100 for 419/472 rows)',
                                'f1': 'name string (SuperstarLogos/CrowdSigns path) or small int',
                                'f3': 'texture u64 hash (0 resolve: logo textures are Tier 4)',
                                'f5': '13-element u32 vector (flags)', 'f6': '12-byte struct: u64 + u32 zero'},
                     note='SuperstarLogos names 472 superstars and is the best charId->name '
                          'source in hand (419 rows join charId = f0/100).'),
       **logos}
write_stage('assets/data/wwe2k26-logos.json', out)

# ------------------------------------------------------- 8. belts
bd = load_dump('Belts/_Jtables/BeltDataTable.jsfb')
bp = load_dump('Belts/_Jtables/BeltPartsDataTable.jsfb')
belts = []
for r in bd:
    row = {'beltId': I(r.get('f0'))}
    f1 = r.get('f1')
    if isinstance(f1, dict) and 'table' in f1:
        row['f1tableFields'] = len(f1['table'])
        row['f1'] = {k: (v.get('i') if isinstance(v, dict) else v)
                     for k, v in f1['table'].items() if v is not None}
    elif isinstance(f1, dict) and 'vec_scalars' in f1:
        row['f1vec'] = f1['vec_scalars']['u32']
    f2h = u64_of(r.get('f2'))
    if f2h is not None:
        p = IDX.get(f2h)
        row['hashF2'] = p if p else f'{f2h:016x}'
    belts.append({k: v for k, v in row.items() if v is not None})
parts = []
for r in bp:
    row = {'partIndex': I(r.get('f0')), 'f1': I(r.get('f1')), 'f2': I(r.get('f2')),
           'slot': I(r.get('f3')), 'beltId': I(r.get('f6'))}
    for field, key in [('f4', 'hashF4'), ('f5', 'hashF5')]:
        h = u64_of(r.get(field))
        if h is not None:
            p = IDX.get(h)
            row[key] = p if p else f'{h:016x}'
    parts.append({k: v for k, v in row.items() if v is not None})
out = {'_meta': dict(META, source_files='Belts/_Jtables/BeltDataTable.jsfb + BeltPartsDataTable.jsfb',
                     counts={'belts': len(belts), 'parts': len(parts)},
                     field_map={'belt': {'f0': 'beltId (81-206)', 'f1': 'nested table (25 fields) or 52-u32 vector',
                                         'f2': 'u64 hash (unresolved)'},
                                'part': {'f0': 'part index', 'f1/f2': 'u32 hashes',
                                         'f3': 'slot (0/1/2)', 'f4/f5': 'u64 hashes (unresolved: Tier 4)',
                                         'f6': 'beltId (joins BeltDataTable.f0: 40/48)'}},
                     note='Belt model hashes resolve 0/159: belt .mcds live in the unmapped CAKs.'),
       'belts': belts, 'parts': parts}
write_stage('assets/data/wwe2k26-belts.json', out)

# ------------------------------------------------------- 9. misc tables
sdb = json.load(open('/home/hatch/workspace/bannon-decrypted/sdb-hunt/strings/ENG.strings.json'))
misc = {}
# tag finishers (31 rows; move semantics belong to lane (c))
tf = load_dump('Roster/TagFinisherData.jsfb')
misc['tagFinishers'] = [{'moveA': I(r.get('f0')), 'moveB': I(r.get('f1')),
                         'f2': I(r.get('f2')), 'f3': I(r.get('f3'))}
                        for r in tf]
# star phrases (+SDB text join, 59/59)
sp = load_dump('GMMode/DCGs/StarPhrases.jsfb')
phrases = []
for r in sp:
    sid = I(r.get('f2'))
    phrases.append({'charId': I(r.get('f0')), 'f1': I(r.get('f1')),
                    'sdbId': sid, 'text': sdb.get(str(sid)) if sid is not None else None,
                    'name': NAMES.get(I(r.get('f0')))})
misc['starPhrases'] = [{k: v for k, v in p.items() if v is not None} for p in phrases]
# promo mic mapping
pm = load_dump('Promo/PromoMicrophoneMapping.jsfb')
misc['promoMicrophone'] = [{'charId': I(r.get('f0')), 'f1': I(r.get('f1')),
                            'f2': I(r.get('f2'))} for r in pm]
# correlation control (CAW part conflicts)
cc = load_dump('CAS/CorrelationControl.jsfb')
corr = []
for r in cc:
    row = {'f0': I(r.get('f0')), 'category': S(r.get('f1')), 'f3': I(r.get('f3'))}
    f8 = r.get('f8')
    if isinstance(f8, dict) and 'vec_scalars' in f8:
        row['vec2'] = f8['vec_scalars']['u32']
    if I(r.get('f10')) is not None:
        row['f10'] = I(r.get('f10'))
    if I(r.get('f11')) is not None:
        row['f11'] = I(r.get('f11'))
    if I(r.get('f12')) is not None:
        row['f12'] = I(r.get('f12'))
    corr.append({k: v for k, v in row.items() if v is not None})
misc['correlationControl'] = corr
# social media thumbnails
sm = load_dump('Features/MyCAREER/CurrentYear/Common/Data/SocialMediaThumbnails.jsfb')
misc['socialMediaThumbnails'] = [
    {k: (v.get('i') if isinstance(v, dict) and 'i' in v else
         v.get('str') if isinstance(v, dict) and 'str' in v else None)
     for k, v in r.items() if k != '_index' and v is not None} for r in sm]
# battle pass (1 group record + 120 rewards)
bpt = load_dump('BattlePass/BattlePassTable.battlepass.jsfb')
bps = load_dump('BattlePass/BattlePassStyleTable.jsfb')
bpr = bpt[0] if bpt else {}
rewards = []
f10 = bpr.get('f10')
if isinstance(f10, dict) and isinstance(f10.get('vec'), list):
    for e in f10['vec']:
        row = {}
        h = u64_of(e.get('f2'))
        if h is not None:
            row['hashF2'] = f'{h:016x}'
        if I(e.get('f3')) is not None:
            row['f3'] = I(e.get('f3'))
        if I(e.get('f4')) is not None:
            row['f4'] = I(e.get('f4'))
        if I(e.get('f5')) is not None:
            row['f5'] = I(e.get('f5'))
        if I(e.get('f6')) is not None:
            row['f6'] = I(e.get('f6'))
        if I(e.get('f7')) is not None:
            row['tier'] = I(e.get('f7'))
        rewards.append(row)
misc['battlePass'] = {'f0': I(bpr.get('f0')), 'f1': I(bpr.get('f1')),
                      'hashF2': f"{u64_of(bpr.get('f2')):016x}" if u64_of(bpr.get('f2')) else None,
                      'f3': I(bpr.get('f3')), 'timestamp': I(bpr.get('f4')),
                      'timestamp_note': '1765324800 = 2025-12-10T00:00:00Z (season date)',
                      'sdbIds': [I(bpr.get(f)) for f in ['f5', 'f6', 'f7', 'f8', 'f9']],
                      'rewardCount': len(rewards), 'rewards': rewards,
                      'styleTable': [{'f%d' % i: I(r.get('f%d' % i)) for i in range(8)}
                                     for r in bps]}
# hide entrance sub-model data
he = load_dump('Cutscene/ListData/HideEntranceSubModelData.jsfb')
misc['hideEntranceSubModel'] = [
    {k: (v.get('i') if isinstance(v, dict) and 'i' in v else
         v.get('str') if isinstance(v, dict) and 'str' in v else None)
     for k, v in r.items() if k != '_index' and v is not None} for r in he]
# string databases registry (6 languages)
sdbreg = load_dump('Sdb/StringDatabases.jsfb')
misc['stringDatabases'] = [
    {'hashF0': f"{u64_of(r.get('f0')):016x}" if u64_of(r.get('f0')) else None,
     'vecLen': len(r['f1']['vec']) if isinstance(r.get('f1'), dict) and isinstance(r['f1'].get('vec'), list) else None}
    for r in sdbreg]
# cutscene registry (compact: ids + hashes only)
cn = load_dump('Cutscene/CutsceneNoRegistry.jsfb')
cut = []
for r in cn:
    row = {'f0': I(r.get('f0')), 'f1': I(r.get('f1')), 'f2': I(r.get('f2')),
           'f3': I(r.get('f3')), 'f5': I(r.get('f5'))}
    f4 = r.get('f4')
    if isinstance(f4, dict) and 'str' in f4:
        row['f4str'] = f4['str']
    elif isinstance(f4, dict) and 'vec_scalars' in f4:
        row['f4vec'] = f4['vec_scalars']['u32']
    h = u64_of(r.get('f7'))
    if h is not None:
        p = IDX.get(h)
        row['hashF7'] = p if p else f'{h:016x}'
    cut.append({k: v for k, v in row.items() if v is not None})
misc['cutsceneNoRegistry'] = cut
out = {'_meta': dict(META, source_files='Roster/TagFinisherData, GMMode/DCGs/StarPhrases, '
                     'Promo/PromoMicrophoneMapping, CAS/CorrelationControl, '
                     'Features/MyCAREER/.../SocialMediaThumbnails, BattlePass/*, '
                     'Cutscene/ListData/HideEntranceSubModelData, Sdb/StringDatabases, '
                     'Cutscene/CutsceneNoRegistry (all bf02)',
                     counts={k: (len(v) if isinstance(v, list) else 1) for k, v in misc.items()},
                     notes={'tagFinishers': 'move-id pairs; move semantics belong to lane (c) moves',
                            'starPhrases': 'f2 is an SDB id: 59/59 join to ENG.strings.json',
                            'battlePass': 'single group record; timestamp 1765324800 = 2025-12-10'}),
       **misc}
write_stage('assets/data/wwe2k26-misc-tables.json', out)

# ------------------------------------------------------- 10. params + superstar data (probes, as-is)
import shutil
for src, dst in [('dumps/GameplayGroup.probe.json', 'assets/data/wwe2k26-gameplay-params.json'),
                 ('dumps/MotionParameterGroup.probe.json', 'assets/data/wwe2k26-motion-params.json'),
                 ('dumps/SuperstarDataTable.probe.json', 'assets/data/wwe2k26-superstar-data.json')]:
    p = os.path.join(STAGE, dst)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    shutil.copy(os.path.join(WORK, src), p)
    print(f'copied {dst} ({os.path.getsize(p)} B)')

# ------------------------------------------------------- 11. CAK catalog unified
total_files = sum(s['files'] for s in CATSTATS.values())
total_exp = sum(s['expanded_bytes'] for s in CATSTATS.values())
cak_table = [
    {'cak': 'bakedfile00', 'stored_bytes': 249, 'status': 'catalogued', 'files': 1,
     'expanded_bytes': 590559426, 'contents': 'streaming_install.pck external payload'},
    {'cak': 'bakedfile01', 'stored_bytes': 4316569388, 'status': 'catalogued', 'files': 41298,
     'expanded_bytes': 15901019272, 'contents': 'UI, CAS, arena/prop/belt .mcds (1,237), tables'},
    {'cak': 'bakedfile02', 'stored_bytes': 5298173, 'status': 'catalogued', 'files': 197,
     'expanded_bytes': 27436104, 'contents': 'data tables only (.jsfb): CAS, Roster, Arena, Movies, Logo, PropsSet'},
    {'cak': 'bakedfile03', 'stored_bytes': 2044979990, 'status': 'catalogued', 'files': 7800,
     'expanded_bytes': 4442313816, 'contents': 'clips, SDB, Island/Features, ArenaDefs (32 extracted)'},
    {'cak': 'bakedfile50', 'stored_bytes': 6408, 'status': 'catalogued', 'files': 89,
     'expanded_bytes': 26767011578, 'contents': 'sound manifest (89 .pck references)'},
    {'cak': 'bakedfile51', 'stored_bytes': 12886159034, 'status': 'UNMAPPED (FitGirl corrupt as authored)',
     'contents': 'high-res textures (PortIT CakeSource.cs)'},
    {'cak': 'bakedfile52', 'stored_bytes': 2204629526, 'status': 'catalogued', 'files': 2515,
     'expanded_bytes': 7533405096, 'contents': 'pure textures (2,514 .tex + 1 .tdb)'},
    {'cak': 'bakedfile56', 'stored_bytes': 12882660157, 'status': 'UNMAPPED (fg-02, clean, queued post-expansion)'},
    {'cak': 'bakedfile57', 'stored_bytes': 12851758188, 'status': 'UNMAPPED (fg-02, clean, queued post-expansion)'},
    {'cak': 'bakedfile60', 'stored_bytes': 12886739214, 'status': 'UNMAPPED (fg-01, behind bf51 corruption)'},
    {'cak': 'bakedfile61', 'stored_bytes': 12991547947, 'status': 'UNMAPPED (fg-01, behind bf51 corruption)',
     'contents': 'smaller textures; bf100 updates bf61 (PortIT)'},
    {'cak': 'bakedfile80', 'stored_bytes': 9752997791, 'status': 'UNMAPPED (fg-01, behind bf51 corruption)',
     'contents': 'high-res textures (PortIT)'},
    {'cak': 'bakedfile90', 'stored_bytes': 5445182640, 'status': 'catalogued', 'files': 219,
     'expanded_bytes': 5445095828, 'contents': 'video only (219 .bk2: 169 Movies/ + 50 UI/)'},
    {'cak': 'bakedfile100', 'stored_bytes': 22262508919, 'status': 'UNMAPPED (fg-01, clean, extraction aborted on disk)',
     'contents': 'smaller textures; updates bf61 (PortIT)'},
]
out = {'_meta': dict(META, source='7 catalog JSONs (see per-CAK sources)',
                     counts={'catalogued_caks': 7, 'catalogued_files': total_files,
                             'catalogued_expanded_bytes': total_exp,
                             'v106_caks': 14, 'unmapped_caks': 7}),
       'per_cak_sources': {
           'bakedfile00': 'bannon-2k26-boltin/coverage (TOC read, sparse copy)',
           'bakedfile01': 'bannon-fitgirl-unpack/catalogs (FitGirl re-extract, 2026-11-21)',
           'bakedfile02': 'bannon-fitgirl-unpack/catalogs (FitGirl re-extract, 2026-11-21)',
           'bakedfile03': 'bannon-verify-and-complete/lanes/sourcing-2k25-2k26 (FitGirl v1.06)',
           'bakedfile50': 'bannon-fitgirl-unpack/catalogs (FitGirl re-extract, 2026-11-21)',
           'bakedfile52': 'bannon-verify-and-complete/lanes/sourcing-2k25-2k26 (FitGirl v1.06)',
           'bakedfile90': 'bannon-2k26-boltin/coverage (TOC read, sparse copy)'},
       'cak_table_v106': cak_table,
       'dedup_note': 'CAKs overlay (higher number wins per path). Measured across the 7 known '
                     'catalogs: 5,976 paths in >1 CAK; unique known content 56.78 GB '
                     '(bannon-2k26-boltin/coverage/COVERAGE.md).',
       'fifteenth_cak': {
           'question': 'Steam depot 3717071 lists 15 CAKs; v1.06 has 14. What is the 15th?',
           'finding': 'The 15th CAK arrived between the 26 Mar 2026 Steam manifest '
                      '(14 CAKs / 103.41 GiB, build 22507719) and the 15 May 2026 manifest '
                      '(15 CAKs / 107.40 GiB, build 23260913). Patch 1.10 released 14 May 2026, '
                      'the day before the 15-CAK manifest — the 15th CAK is Patch 1.10 content, '
                      'NOT Oct 28 content (the Oct 28 hypothesis is WRONG: the 15th CAK predates '
                      'it by ~5.5 months).',
           'size_estimate': '~4 GiB (Mar->May CAK total delta +3.99 GiB; some may be growth in existing CAKs)',
           'likely_contents': 'Patch 1.10 additions: new Island shop items/bundles, Tiffany Stratton new entrance, Demolition entrance updates, creation-suite data; +2 .pck sound banks (90->92)',
           'number': 'NOT publicly identified (SteamDB file lists are JS-rendered; no GitHub/community source names it; Aurora CAK Foundry v1.7.5 notes confirm 15 CAKs tested on original + v1.14 but do not number it; PortIT globs bakedfile*.cak)',
           'caveat': 'SteamDB has not processed a file list newer than the 25 Aug 2026 manifest (15 CAKs / 113.90 GiB); the current build (18 Nov 2026) file list is unprocessed, so a further CAK after Aug 2026 cannot be ruled out from SteamDB alone.',
           'sources': ['SteamDB depot 3717071 (manifests 26 Mar / 15 May / 25 Aug 2026)',
                       'WWE 2K26 Patch 1.10 notes (14 May 2026, insider-gaming / Operation Sports)',
                       'Aurora CAK Foundry v1.7.5 notes (Patreon: all 15 CAKs, original + v1.14)']}}
write_stage('assets/reference/wwe2k26/cak-catalog-unified.json', out)
print('BUILD DONE')
