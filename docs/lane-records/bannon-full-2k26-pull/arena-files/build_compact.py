#!/usr/bin/env python3
"""Compact WWE 2K26 arena / crowd / creation .jsfb decodes into repo JSON.

Input:  raw jsfb-walk.js outputs (decoded/raw/*.json) + the source .jsfb
        files for full scalar-vector extraction (ArenaData f55/f57).
Output: stage/ tree laid out in repo paths (assets/... docs/... tools/...).

Self-contained (stdlib only). The node walker that produced decoded/raw/
is tools/jsfb-walk.js in this workdir (built on Aurora's jsfb-append-lib);
this script only compacts its output + re-reads two vector fields straight
from the .jsfb bytes, so the compact JSONs are reproducible from the walks.

Usage: python3 build_compact.py [workdir]   (default: this script's dir)
"""
import json, glob, os, struct, sys, collections

WD = os.path.dirname(os.path.abspath(__file__))
if len(sys.argv) > 1:
    WD = os.path.abspath(sys.argv[1])
RAW = os.path.join(WD, 'decoded', 'raw')
STAGE = os.path.join(WD, 'stage')
BF02 = '/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/bf02-full'
ARENA_DEFS = '/home/hatch/workspace/2k26-extraction/arena-defs'
AUD = '/home/hatch/workspace/bannon-real-crowd-arena/audience-2k26/Audience'
BODIES = '/home/hatch/workspace/bannon-crowd-arena-program/crowd-upgrade/bodies/Audience'

def load(name):
    with open(os.path.join(RAW, name + '.json')) as f:
        return json.load(f)

def w(path, obj):
    full = os.path.join(STAGE, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, 'w') as f:
        json.dump(obj, f, indent=1)
        f.write('\n')
    print(f'wrote {path} ({os.path.getsize(full)} B)')

# ---------- generic field flattening ----------
def scal(v):
    """Walker field value -> plain scalar (or None)."""
    if v is None: return None
    if isinstance(v, dict):
        if 'str' in v: return v['str']
        if 'hex' in v and len(v['hex']) == 24:
            # 12-byte field = u64 + 4 zero bytes (lane (f) finding): the
            # walker's 'u32' key only holds the LOW 4 bytes, so unpack the
            # full u64 here instead of losing the upper half.
            raw = bytes.fromhex(v['hex'])
            if raw[8:] == b'\x00\x00\x00\x00':
                return str(struct.unpack_from('<Q', raw, 0)[0])
            return 'hex:' + v['hex']
        for k in ('u32', 'u16', 'u8'):
            if k in v: return v[k]
        if 'u64' in v: return v['u64']  # keep as decimal string
        if 'f64' in v and 'u64' not in v: return v['f64']
        if 'hex' in v: return 'hex:' + v['hex']
        return None
    return v

def pp_scal(v):
    """PostProcess scalar: 4-byte fields are f32 bit patterns in these
    files (e.g. 1065353216 = 1.0). Prefer the walker's f32 reading when it
    is finite, in a sane range, and the int reading is not a small enum."""
    if v is None: return None
    if isinstance(v, dict):
        if 'str' in v: return v['str']
        if 'u16' in v or 'u8' in v:
            return v.get('u16', v.get('u8'))
        if 'u64' in v: return v['u64']
        if 'f32' in v and 'u32' in v:
            import math as _m
            fv = v['f32']
            if _m.isfinite(fv) and abs(fv) < 1e6 and v['u32'] > 65535:
                return round(fv, 4)
            return v['u32']
        if 'hex' in v: return 'hex:' + v['hex']
        return None
    return v

def vec3(table_field):
    """A {table:{fields:{f0,f1,f2}}} position/rotation/scale -> [x,y,z] or None."""
    if not isinstance(table_field, dict): return None
    t = table_field.get('table')
    if not t: return None
    fs = t.get('fields', {})
    if not fs: return [0.0, 0.0, 0.0]
    out = []
    for k in ('f0', 'f1', 'f2'):
        v = fs.get(k)
        if v is None:
            out.append(0.0)
        elif 'f32' in v:
            out.append(round(v['f32'], 4))
        elif 'u32' in v:
            # 6-byte hex-blob rotation fields carry no 'f32' key from the
            # walker, but the u32 bits ARE an f32 (e.g. 0x43340000 = 180.0).
            # Reinterpret; fall back to the raw int if not finite.
            import math as _m
            fv = struct.unpack('<f', struct.pack('<I', v['u32']))[0]
            out.append(round(fv, 4) if _m.isfinite(fv) else v['u32'])
        else:
            out.append(scal(v))
    return out

def u64_of(f5):
    """ArenaDefinition f5: u64 decimal string, either direct or 12-byte hex."""
    if not isinstance(f5, dict): return None
    if 'u64' in f5: return f5['u64']
    h = f5.get('hex')
    if h and len(h) >= 16:
        return str(struct.unpack('<Q', bytes.fromhex(h[:16]))[0])
    return None

# ---------- full scalar-vector extraction from raw .jsfb ----------
def read_vtable(d, tpos):
    so = struct.unpack_from('<i', d, tpos)[0]
    vt = tpos - so
    vlen, olen = struct.unpack_from('<HH', d, vt)
    n = (vlen - 4) // 2
    offs = struct.unpack_from(f'<{n}H', d, vt + 4) if n else ()
    return list(offs)

def full_u32_vector(d, tpos, field):
    """Follow field `field` of the table at tpos as a u32 vector; None if absent/implausible."""
    try:
        offs = read_vtable(d, tpos)
    except Exception:
        return None
    if field >= len(offs) or not offs[field]:
        return None
    pos = tpos + offs[field]
    if pos + 4 > len(d):
        return None
    vec = pos + struct.unpack_from('<I', d, pos)[0]
    if vec + 4 > len(d):
        return None
    count = struct.unpack_from('<I', d, vec)[0]
    if count > 100000 or vec + 4 + count * 4 > len(d):
        return None
    return list(struct.unpack_from(f'<{count}I', d, vec + 4))

# ---------- 1. ArenaData (198 stock arenas) + default list ----------
def build_arena_data():
    d = load('Arena_ArenaData')
    raw = open(os.path.join(BF02, 'Arena', 'ArenaData.jsfb'), 'rb').read()
    recs = d['root']['fields']['f0']['vecTables']['records']
    arenas = []
    vec_stats = collections.Counter()
    for r in recs:
        f = r['fields']
        row = {'id': scal(f.get('f2'))}
        for k in sorted(f.keys(), key=lambda x: int(x[1:])):
            if k in ('f2',):
                continue
            v = f[k]
            if isinstance(v, dict) and 'vecCandidate' in v and k in ('f55', 'f57'):
                # Full vector from the raw bytes — ONLY for f55/f57, the two
                # fields where the walker finds vectors in the large majority
                # of records (167-168/198). f3/f118/f119 vecCandidates in a
                # handful of records are false positives (offset reading of a
                # scalar that lands on table bytes, e.g. a 1,792-long garbage
                # "vector", or f118 aliasing f57's vector) — keep those scalar.
                fv = full_u32_vector(raw, r['$table'], int(k[1:]))
                if fv is not None:
                    row[k] = fv
                    vec_stats[k] += 1
                else:
                    row[k] = scal(v)
            else:
                sv = scal(v)
                if sv is not None:
                    row[k] = sv
        arenas.append(row)
    arenas.sort(key=lambda a: a['id'])
    dl = load('Arena_ArenaList_DefaultDisplayedArenas')
    default_ids = [scal(r['fields']['f0']) for r in
                   dl['root']['fields']['f0']['vecTables']['records']]
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_file': 'bakedfile02/Arena/ArenaData.jsfb (82,312 B, ident Aren)',
        'default_list_source': 'bakedfile02/Arena/ArenaList_DefaultDisplayedArenas.jsfb (240 B, 17 ids)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'count': len(arenas),
        'schema': 'row per stock arena; keys are the FlatBuffers field numbers (f0..f115) — no schema ships with the game, so fields stay numbered and only VERIFIED meanings are named below. u64 values are decimal strings.',
        'verified_fields': {
            'id (f2)': 'arena id — matches ArenaDefinition_NNNNN filenames and the default-displayed list (e.g. 442, 672, 900)',
            'f6': 'variant/base arena id — equals id for 185/198; differs for 13 (e.g. id 422 -> base 901, id 556 -> base 963)',
            'f103': 'second arena-id reference — equals id for 72/198',
            'f50': 'constant 90 in all 172 records that carry it',
            'f70/f71': 'near-constant (255/258; 65535 = absent in 8-9 records)',
            'f55/f57': 'full u32 vectors extracted from the raw bytes (walker only kept an 8-value head); f57 values look like item ids (200001, 1100001, ...)',
        },
        'unverified': 'f0/f22/f23/f25/f74/f75/f77/f78/f80/f81/f99/f102 are u32/u64 hashes (name/part refs, unresolved — the .arenaprofile part-hash set does not intersect). f3/f8/f9/f20/f39/f53/f63/f67/f92 are small-int enums/counters (distributions in docs/2K26-ARENA-CROWD-DATA.md). f8 in {5,7,10,12,15,17}, f9 in 10 values, f39 mostly 60.',
        'note_slots': 'These ids are the GAME-internal arena ids. The community .arenaprofile slot_ids (181-189, 801-824, 990-993 in assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json) are a DIFFERENT numbering (Create-A-Arena custom slots) — zero overlap with this table.',
        'default_displayed_ids': default_ids,
        'arenas': arenas,
    }
    print('ArenaData vectors extracted:', dict(vec_stats))
    w('assets/reference/wwe2k26/arenas/wwe2k26-arena-data.json', out)

# ---------- 2. ArenaDefinitions (32 bf03 in hand + bf01 when pulled) ----------
def one_def(d, num):
    parts = []
    for rec in d['root']['fields']['f0']['vecTables']['records']:
        f = rec['fields']
        f4 = f.get('f4', {})
        parts.append({
            'kind': scal(f.get('f0')),
            'f4': scal(f4),
            'hash': u64_of(f.get('f5', {})),
        })
    refs = []
    for rec in d['root']['fields']['f1']['vecTables']['records']:
        f = rec['fields']
        if not f:
            refs.append(None)
        else:
            refs.append({'hash32': scal(f.get('f0')), 'shared_u64': scal(f.get('f1'))})
    return {'arena_id': num, 'parts': parts, 'refs': refs,
            'f2': scal(d['root']['fields'].get('f2'))}

def build_arena_defs():
    # bf03 set (decoded/raw/) + bf01 set (decoded/raw-defs-bf01/) when present.
    # bf03 is the patch CAK: where both carry a number, bf03 wins for the main
    # entry and the bf01 version is kept ONLY when it differs.
    by_num = {}
    for rawdir, cak in ((RAW, 'bf03'), (os.path.join(WD, 'decoded', 'raw-defs-bf01'), 'bf01')):
        for fn in sorted(glob.glob(os.path.join(rawdir, 'ArenaDef_*.json'))):
            d = json.load(open(fn))
            num = int(os.path.basename(fn).split('_')[-1].split('.')[0])
            entry = one_def(d, num)
            entry['cak'] = cak
            if num not in by_num:
                by_num[num] = entry
            elif cak == 'bf03':
                old = by_num[num]
                if old['parts'] != entry['parts'] or old['refs'] != entry['refs']:
                    entry['bf01_version'] = {'parts': old['parts'], 'refs': old['refs']}
                by_num[num] = entry
            else:
                old = by_num[num]
                if old['parts'] != entry['parts'] or old['refs'] != entry['refs']:
                    old['bf01_version'] = {'parts': entry['parts'], 'refs': entry['refs']}
    defs = [by_num[k] for k in sorted(by_num)]
    n_bf01 = sum(1 for x in defs if x['cak'] == 'bf01')
    n_bf03 = sum(1 for x in defs if x['cak'] == 'bf03')
    n_both_diff = sum(1 for x in defs if 'bf01_version' in x)
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'Environment/ArenaDefs/ArenaDefinition_NNNNN.jsfb (bf01 + bf03 subsets)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'count': len(defs),
        'cak_coverage': {'bf03_main': n_bf03, 'bf01_main': n_bf01,
                         'both_versions_differ': n_both_diff},
        'schema': 'RAW companion to the canonical RESOLVED file assets/data/wwe2k26-arena-definitions.json (lane (f) #325, extended by this lane to the full set — slot -> partFile paths via FNV-1a 64). This file keeps what the resolved file drops: the raw u64 part hashes (decimal strings), the 6 refs[] (hash32, shared_u64) pairs per def, and f2 (= 4 in every def). Per arena: parts[] = the arena geometry/prop part list; kind = part slot kind (u8); f4 = string for kind 7 (crowd texture-set name, e.g. Generic_USA / Modern_RAW1 — names an AudienceTextureParameters file) else a small int (20/28/32/36); hash = u64 part hash (decimal string). refs[] = 6 (hash32, shared_u64) pairs, last 2 usually empty. cak = which CAK the main entry came from (bf03 wins on overlap — it is the patch CAK); bf01_version appears only when the bf01 copy differs.',
        'kind7_note': 'kind 7 is ALWAYS the crowd texture set: 31/31 kind-7 records in the bf03 set carry a string naming an AudienceTextureParameters file. Every def in hand carries exactly one kind-7 record except the 3 smallest defs.',
        'missing': 'ArenaData ids 92 and 93 have NO ArenaDefinition in either CAK (verified against the bf01+bf03 catalogs); def 423 has no ArenaData row.',
        'definitions': defs,
    }
    w('assets/reference/wwe2k26/arenas/wwe2k26-arena-definitions-raw.json', out)

# ---------- 3. PropsSets (88 bf02 + 14 bf03; bf01 adds 106 in PR #2c) ----------
def one_propset(d, name):
    root = d['root']['fields']
    props = []
    f0 = root.get('f0', {})
    if 'vecTables' in f0:
        recs = f0['vecTables']['records']
    elif 'table' in f0:
        # Orion_13228: single nested prop, not a vector — the prop table
        # sits one level deeper (root.f0.table.fields.f0.table).
        inner = f0['table'].get('fields', {}).get('f0', {}).get('table')
        recs = [inner] if inner else [f0['table']]
    else:
        recs = []
    for rec in recs:
        f = rec.get('fields', {})
        props.append({
            'prop': scal(f.get('f0')),
            'hash': scal(f.get('f1')),
            'pos_cm': vec3(f.get('f2')),
            'rot_deg': vec3(f.get('f3')),
            'scale': vec3(f.get('f4')),
            'f6': scal(f.get('f6')),
            'f7': scal(f.get('f7')),
        })
    return {'set': name, 'root_scalar': scal(root.get('f1')),
            'prop_count': len(props), 'props': props}

def build_propsets():
    by_name = {}
    for rawdir, prefix, cak in (
            (RAW, 'Environment_PropsSet_', 'bf02'),
            (os.path.join(WD, 'decoded', 'raw-ps-bf03'), 'Environment_PropsSet_', 'bf03'),
            (os.path.join(WD, 'decoded', 'raw-ps-bf01'), 'Environment_PropsSet_', 'bf01')):
        for fn in sorted(glob.glob(os.path.join(rawdir, 'Environment_PropsSet_*.json'))):
            d = json.load(open(fn))
            name = os.path.basename(fn)[len(prefix):-len('.json')]
            entry = one_propset(d, name)
            entry['cak'] = cak
            if name not in by_name:
                by_name[name] = entry
            elif cak == 'bf03':
                # bf03 is the patch CAK: wins on overlap, bf02/bf01 kept
                # only when different.
                old = by_name[name]
                if old['props'] != entry['props']:
                    entry['older_version'] = {'cak': old['cak'], 'props': old['props']}
                by_name[name] = entry
            else:
                old = by_name[name]
                if old['props'] != entry['props']:
                    old.setdefault('older_versions', []).append(
                        {'cak': cak, 'props': entry['props']})
    sets = [by_name[k] for k in sorted(by_name)]
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'Environment/PropsSet/*.jsfb (bf02 88 files incl. 6 Deprecated_PropSets + bf03 14 files + bf01 106 files)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'count': len(sets),
        'schema': 'per set: props[] = placed arena props. prop = prop catalog id (small int, e.g. 9237/9403); hash = u32 instance hash; pos_cm = [x,y,z] CENTIMETRES (2K units; divide by 100 for metres); rot_deg = [pitch,yaw,roll] degrees (absent field = 0; yaw-only is the common case: 90/180/225/-90); scale = [x,y,z] (usually 1,1,1); f6/f7 = small flags (f6 usually 4). root_scalar = the set file\'s root f1 (22/33/49/94... — meaning unverified). cak = which CAK the main entry came from (bf03 wins on overlap — it is the patch CAK); older_version(s) kept only when the other CAK\'s copy differs.',
        'sets_named': 'PropsSet_NNN = stock arena NNN; PropsSet_CAA_N = Create-A-Arena template sets; PropsSet_CAA_*Announce* (bf03) = Create-A-Arena announce-table variants (single/double, curved/emissive); PropsSet_Gameplay_* = announce-table / brawl-area / chamber variants; PropsSet_MyRise_* / PropsSet_Showcase_* / PropsSet_Orion_* = mode-specific sets.',
        'sets': sets,
    }
    w('assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json', out)

# ---------- 13. Inferno match (bf03 + bf01 comparison) ----------
def build_inferno():
    fn = os.path.join(WD, 'decoded', 'raw-ps-bf03', 'Inferno_Match.json')
    if not os.path.exists(fn):
        print('skip inferno (no walk in hand)')
        return
    d = json.load(open(fn))
    root = {k: compact_value(v) for k, v in d['root']['fields'].items()}
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_file': 'bakedfile03/Environment/Match_Types/Inferno/Inferno_Match.jsfb (23,704 B, ident Game)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'schema': 'Inferno match definition (fire match): root fields compacted generically. f0 = u32 (2053073000); f2 = 4 records (fire-zone defs: u32 hash + 7 sub-records each + small ints); f3 = 4 records (nested setup tables); f6 = 4. Field semantics UNVERIFIED (no schema ships); the bf01 copy is compared in bf01_version when it differs.',
        'root': root,
    }
    fn01 = os.path.join(WD, 'decoded', 'raw-env-bf01', 'Inferno_Match.json')
    if os.path.exists(fn01):
        d01 = json.load(open(fn01))
        root01 = {k: compact_value(v) for k, v in d01['root']['fields'].items()}
        out['source_file'] += ' + bakedfile01 copy (%d B)' % d01.get('bytes', 0)
        if root01 != root:
            out['bf01_version'] = {'bytes': d01.get('bytes'), 'root': root01}
            print('inferno: bf01 copy DIFFERS — bf01_version kept')
        else:
            out['bf01_same_as_bf03'] = True
            print('inferno: bf01 copy identical to bf03')
    w('assets/reference/wwe2k26/arenas/wwe2k26-inferno-match.json', out)

# ---------- 14. CAA arena templates (15, bf01) ----------
def build_caa_templates():
    rawdir = os.path.join(WD, 'decoded', 'raw-env-bf01')
    files = []
    names = set()
    def collect_strings(o):
        if isinstance(o, dict):
            if 'str' in o:
                names.add(o['str'])
            for v in o.values():
                collect_strings(v)
        elif isinstance(o, list):
            for v in o:
                collect_strings(v)
    for fn in sorted(glob.glob(os.path.join(rawdir, 'CAA_*.json'))):
        d = json.load(open(fn))
        name = os.path.basename(fn)[len('CAA_'):-len('.json')]
        collect_strings(d['root'])
        files.append({'template': name, 'ident': d.get('ident'),
                      'bytes': d.get('bytes'),
                      'root': {k: compact_value(v) for k, v in
                               d['root']['fields'].items()}})
    if not files:
        print('skip CAA templates (no walks in hand)')
        return
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'bakedfile01/Environment/CAA_ArenaDefs/*.jsfb (15 files)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'count': len(files),
        'schema': 'Create-A-Arena template definitions: one file per CAA part category (CeilingLight, ConstructionLightSettings, Crowd, CrowdPit, Entrance, IBL, LED_Apron, LED_CornerPost, MatchLightSettings, MenuImage, RingsideLayout, Sign, Skydome, Spotlight, Stadium). Root fields compacted generically — field semantics UNVERIFIED (no schema ships with the game). template_names = every string the 15 files carry (the CAA template/venue preset names, e.g. CAA_Classic, CAA_ECW_OneNightStand, CAA_Fleet_Center2017 - Day/Evening/Night) — the creator-consumable part. The creator lane maps the numeric fields against the CAA editor.',
        'template_names': sorted(names),
        'templates': files,
    }
    w('assets/reference/wwe2k26/arenas/wwe2k26-caa-arena-templates.json', out)

# ---------- 15. GameAreaCollisions (21, bf01) ----------
def build_game_area_collisions():
    rawdir = os.path.join(WD, 'decoded', 'raw-env-bf01')
    files = []
    for fn in sorted(glob.glob(os.path.join(rawdir, 'GAC_*.json'))):
        d = json.load(open(fn))
        name = os.path.basename(fn)[len('GAC_'):-len('.json')]
        files.append({'file': name, 'ident': d.get('ident'),
                      'bytes': d.get('bytes'),
                      'root': {k: compact_value(v) for k, v in
                               d['root']['fields'].items()}})
    if not files:
        print('skip GameAreaCollisions (no walks in hand)')
        return
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'bakedfile01/Environment/GameAreaCollisions/GameAreaCollision_Arena_*.jsfb (21 files)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'count': len(files),
        'schema': 'Per-arena gameplay-area collision volumes: one file per arena number (GameAreaCollision_Arena_NNNNN) + Default. Root fields compacted generically — field semantics UNVERIFIED (no schema ships); the sibling arena program maps the volume shapes (boxes/capsules + transforms) against the arena geometry. Arena numbers match ArenaData ids (00023, 00031, ... 00983) plus Default.',
        'files': files,
    }
    w('assets/reference/wwe2k26/arenas/wwe2k26-game-area-collisions.json', out)

# ---------- 16. EnvironmentSetup (2, bf01) ----------
def build_environment_setup():
    rawdir = os.path.join(WD, 'decoded', 'raw-env-bf01')
    files = []
    for fn in sorted(glob.glob(os.path.join(rawdir, 'EnvSetup_*.json'))):
        d = json.load(open(fn))
        name = os.path.basename(fn)[len('EnvSetup_'):-len('.json')]
        files.append({'file': name, 'ident': d.get('ident'),
                      'bytes': d.get('bytes'),
                      'root': {k: compact_value(v) for k, v in
                               d['root']['fields'].items()}})
    if not files:
        print('skip EnvironmentSetup (no walks in hand)')
        return
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'bakedfile01/Environment/EnvironmentSetup/*.jsfb (ArenaPlayerObjects, PropsPositions)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'count': len(files),
        'schema': 'Arena environment setup: ArenaPlayerObjects (player/entrance object placement) + PropsPositions (prop placement table). Root fields compacted generically — field semantics UNVERIFIED (no schema ships); positions are expected in 2K centimetre units like the PropsSets, to be confirmed by the sibling arena program.',
        'files': files,
    }
    w('assets/reference/wwe2k26/arenas/wwe2k26-environment-setup.json', out)

# ---------- 17. ParticleSet (2, bf01) ----------
def build_particle_sets():
    rawdir = os.path.join(WD, 'decoded', 'raw-env-bf01')
    files = []
    for fn in sorted(glob.glob(os.path.join(rawdir, 'ParticleSet_*.json'))):
        d = json.load(open(fn))
        name = os.path.basename(fn)[len('ParticleSet_'):-len('.json')]
        files.append({'file': name, 'ident': d.get('ident'),
                      'bytes': d.get('bytes'),
                      'root': {k: compact_value(v) for k, v in
                               d['root']['fields'].items()}})
    if not files:
        print('skip ParticleSet (no walks in hand)')
        return
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'bakedfile01/Environment/ParticleSet/ParticleSet_*.jsfb (322, 950)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'count': len(files),
        'schema': 'Per-arena particle-effect sets (ParticleSet_322, ParticleSet_950 — arena numbers match ArenaData ids). Root fields compacted generically — field semantics UNVERIFIED (no schema ships); emitter refs / effect hashes to be mapped by the sibling arena program (pyro / atmosphere).',
        'files': files,
    }
    w('assets/reference/wwe2k26/arenas/wwe2k26-particle-sets.json', out)

# ---------- 18. Arena_Common + ColorOverrides (bf01) ----------
def build_arena_common():
    rawdir = os.path.join(WD, 'decoded', 'raw-env-bf01')
    files = []
    for stem in ('Arena_Common', 'ColorOverrides'):
        fn = os.path.join(rawdir, stem + '.json')
        if not os.path.exists(fn):
            continue
        d = json.load(open(fn))
        files.append({'file': stem, 'ident': d.get('ident'),
                      'bytes': d.get('bytes'),
                      'root': {k: compact_value(v) for k, v in
                               d['root']['fields'].items()}})
    if not files:
        print('skip Arena_Common/ColorOverrides (no walks in hand)')
        return
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'bakedfile01/Environment/ArenaDefs/Arena_Common.jsfb + ColorOverrides.jsfb',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'count': len(files),
        'schema': 'Shared arena definitions: Arena_Common (the common arena part list every ArenaDefinition builds on — nearly EMPTY in the shipped game: f0=72, f2=4, six empty ref records, 100 B total) + ColorOverrides (per-arena color overrides: 3 vectors of 7/2/4 records). Root fields compacted generically — field semantics UNVERIFIED (no schema ships).',
        'files': files,
    }
    w('assets/reference/wwe2k26/arenas/wwe2k26-arena-common.json', out)

# ---------- 4. CreateShow menus (6) ----------
def build_create_show():
    tables = []
    for fn in sorted(glob.glob(os.path.join(RAW, 'CreateShow_*.json'))):
        d = json.load(open(fn))
        name = os.path.basename(fn)[len('CreateShow_'):-len('.json')]
        rows = []
        for rec in d['root']['fields']['f0']['vecTables']['records']:
            f = rec['fields']
            row = {k: scal(v) for k, v in f.items() if k != 'f6'}
            rows.append(row)
        tables.append({'table': name, 'ident': d.get('ident'), 'bytes': d.get('bytes'),
                       'row_count': len(rows), 'rows': rows})
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'bakedfile02/CreateShow/*MenuAssetData.jsfb (6 files)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'schema': 'Create-A-Show menu asset tables: each row is one menu pick. f0 = menu item id (small int); f1 = u32 asset hash; f4 = flag (usually 1); other f-fields are per-table scalars. f6 (a 10-slot sub-vector) is ALL NULL in all 831 rows across all 6 tables, so it is dropped here — the slots are empty in the shipped game.',
        'note': 'The matching *Data.jsfb files (CommentaryData, EtcDesignData, MatchUpScreenAsset, NameplateData, ReplayData, ShowLoadData, CopyrightData, NameplateAnimeData) live in bakedfile03 — NOT in hand (see BLOCKED.md).',
        'tables': tables,
    }
    w('assets/creation/wwe2k26-create-show-menus.json', out)

# ---------- 5. Crowd defs (4) ----------
def build_crowd_defs():
    defs = []
    for name in ['Crowd00', 'Crowd_japanese', 'Crowd_mexican', 'Crowd_no_kids']:
        d = load(f'Aud_AudienceDefs_{name}')
        rf = d['root']['fields']
        bodies = []
        for rec in rf['f0']['vecTables']['records']:
            f = rec['fields']
            bodies.append({
                'body': scal(f.get('f7')),
                'weight': f.get('f1', {}).get('f32'),
                'height_min_cm': f.get('f5', {}).get('f32'),
                'height_max_cm': f.get('f6', {}).get('f32'),
                'hash_a': scal(f.get('f2')),
                'hash_b': scal(f.get('f3')),
                'hash_c': u64_of(f.get('f4', {})),
                'f8': scal(f.get('f8')),
            })
        props = []
        for rec in rf['f1']['vecTables']['records']:
            f = rec['fields']
            props.append({
                'hash': u64_of(f.get('f0', {})),
                'f1': scal(f.get('f1')),
                'prop': scal(f.get('f2')),
                'texture': scal(f.get('f3')),
                'f4': scal(f.get('f4')),
                'f5': scal(f.get('f5')),
            })
        refs = []
        for rec in rf['f2']['vecTables']['records']:
            f = rec['fields']
            refs.append([u64_of(f.get('f0', {})), u64_of(f.get('f1', {})),
                         u64_of(f.get('f2', {}))])
        acts = []
        for rec in rf['f3']['vecTables']['records']:
            f = rec['fields']
            acts.append({k: scal(v) for k, v in f.items()})
        defs.append({'def': name, 'bodies': bodies, 'props': props,
                     'hash_triples': refs, 'acts': acts})
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'bakedfile01/Audience/AudienceDefs/Crowd*.jsfb (4 files, extracted 2026-11-20)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'schema': 'bodies[] = the 14 Audience bodies as this crowd uses them: body name (M_00..M_06, F_00..F_03, C_00..C_02), weight = f32 selection weight (7.0 everywhere in Crowd00), height_min/max_cm = f32 height range (165-185 for men in Crowd00), hash_a/b/c = u64 refs (unresolved). props[] = crowd hand props: board (sign, texture No01_color), FoamHand (FoamHand_%02i_color), Camera, Mobile. acts[] = 57 crowd animation-act rows (fields opaque; f0 = index 1..57, f1 = 5150 const). hash_triples = 3 unexplained u64 triples per def.',
        'regional_note': 'Crowd_japanese and Crowd_mexican differ from Crowd00 in body weights/heights and texture sets (the _jap/_mex HEAD TEXTURES they point at are NOT in hand — Tier 4 CAKs, see BLOCKED.md). Crowd_no_kids drops C_00..C_02.',
        'defs': defs,
    }
    w('assets/reference/wwe2k26/audience/wwe2k26-crowd-defs.json', out)

# ---------- 6. AudienceTextureParameters (43) ----------
def compact_table(t):
    """Walker nested table -> plain dict of scalars / nested compactions."""
    if not isinstance(t, dict):
        return t
    if 'table' in t:
        return compact_table(t['table'])
    if 'fields' in t:
        return {k: compact_value(v) for k, v in t['fields'].items()}
    if 'vecTables' in t:
        return [compact_table(r) if r else None for r in t['vecTables']['records']]
    return scal(t)

def compact_value(v):
    if isinstance(v, dict):
        if 'vecTables' in v:
            return [compact_table(r) if r else None for r in v['vecTables']['records']]
        if 'table' in v or 'fields' in v:
            return compact_table(v)
        return scal(v)
    return v

def build_texture_params():
    files = []
    for fn in sorted(glob.glob(os.path.join(RAW, 'Aud_AudienceTextureParameters_*.json'))):
        d = json.load(open(fn))
        name = os.path.basename(fn)[len('Aud_AudienceTextureParameters_'):-len('.json')]
        if name == 'compositecolors':
            continue
        rows = []
        for rec in d['root']['fields']['f0']['vecTables']['records']:
            rows.append({k: compact_value(v) for k, v in rec['fields'].items()})
        files.append({'file': name, 'ident': d.get('ident'), 'bytes': d.get('bytes'),
                      'row_count': len(rows), 'rows': rows})
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'bakedfile01 + bakedfile03 / Audience/AudienceTextureParameters/*.jsfb (42 files in hand)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'schema': 'Per crowd-texture set (one file per show/era/region, e.g. modern_raw1, japan, old_wcw_ecw, pnk_200): 46 rows; each row = one texture slot: f0 = u32 slot hash, f1 = u64 texture hash (or u32), f2 = 12 variant sub-records (nested tables with small-int selectors — preserved structurally, semantics unverified). hschool rows have 2 fields (no f2). ArenaDefinition kind-7 records name these files.',
        'files': files,
    }
    w('assets/reference/wwe2k26/audience/wwe2k26-audience-texture-params.json', out)

# ---------- 7. Composite colors (166) ----------
def build_colors():
    d = load('Aud_AudienceTextureParameters_compositecolors')
    colors = []
    for rec in d['root']['fields']['f0']['vecTables']['records']:
        f = rec['fields']
        idx = scal(f.get('f0'))
        rgb = vec3(f.get('f1'))
        if isinstance(idx, str):
            idx = None  # walker string misread on a couple of rows
        colors.append({'index': idx, 'rgb': [int(round(c)) if isinstance(c, float) else c for c in rgb] if rgb else None})
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_file': 'bakedfile01/Audience/AudienceTextureParameters/compositecolors.jsfb (4,064 B, ident Colo)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'count': len(colors),
        'schema': 'Crowd shirt/composite color palette: index -> [R,G,B] (0-255). Two rows have a walker string-misread for the index (null here — position in the array is the index).',
        'colors': colors,
    }
    w('assets/reference/wwe2k26/audience/wwe2k26-audience-composite-colors.json', out)

# ---------- 8. LegacyActLookup (590) ----------
def build_act_lookup():
    d = load('Aud_Animation_LegacyActLookup')
    entries = []
    for rec in d['root']['fields']['f0']['vecTables']['records']:
        f = rec['fields']
        inner = compact_table(f.get('f1', {}))
        entries.append({'hash': scal(f.get('f0')), 'act': inner})
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_file': 'bakedfile01/Audience/Animation/LegacyActLookup.jsfb (21,304 B, ident Lega)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'count': len(entries),
        'schema': 'Crowd animation-act lookup: hash (u32/u64, action id) -> act {f0: 5000 const, f1: group, f2: index}. Group/index are small ints; 590 entries.',
        'entries': entries,
    }
    w('assets/reference/wwe2k26/audience/wwe2k26-legacy-act-lookup.json', out)

# ---------- 9. textureRefs (14 bodies) ----------
def build_texture_refs():
    bodies = []
    for fn in sorted(glob.glob(os.path.join(RAW, 'Aud_*_textureRefs.json'))):
        d = json.load(open(fn))
        body = os.path.basename(fn)[len('Aud_'):-len('_textureRefs.json')]
        refs = []
        for rec in d['root']['fields']['f0']['vecTables']['records']:
            f = rec['fields']
            refs.append([scal(f.get('f0')), scal(f.get('f1'))])
        bodies.append({'body': body, 'ref_count': len(refs), 'refs': refs})
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'bakedfile01/Audience/<Body>/textureRefs.jsfb (14 bodies; Child_00 from bannon-real-crowd-arena, all 14 from the crowd-upgrade lane\'s bodies/ pull)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'schema': 'Per body: refs[] = [u32 hash, u64 hash] pairs — the body\'s texture references (material/texture hash pairs, unresolved to names; the .mtls files carry the names, e.g. c_00_h0_color). 39 refs per body.',
        'bodies': bodies,
    }
    w('assets/reference/wwe2k26/audience/wwe2k26-audience-texture-refs.json', out)

# ---------- 10. Entrance + victory lists ----------
def build_entrance_lists():
    if not os.path.exists(os.path.join(RAW, 'Entrances_EntranceListData.json')):
        print('skip entrance lists (raw walks deleted after landing; already in repo)')
        return
    e = load('Entrances_EntranceListData')
    groups = []
    for k in sorted(e['root']['fields'].keys(), key=lambda x: int(x[1:])):
        v = e['root']['fields'][k]
        inner = v.get('table', {}).get('fields', {}).get('f0', {})
        if 'vecTables' in inner:
            rows = [{kk: compact_value(vv) for kk, vv in r['fields'].items()}
                    for r in inner['vecTables']['records']]
            groups.append({'group': k, 'row_count': len(rows), 'rows': rows})
        else:
            groups.append({'group': k, 'scalar': scal(inner)})
    v = load('Entrances_VictoryListData')
    vinner = v['root']['fields']['f0']['table']['fields']['f0']
    vrows = [{kk: compact_value(vv) for kk, vv in r['fields'].items()}
             for r in vinner['vecTables']['records']]
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'bakedfile02/Entrances/EntranceListData.jsfb (375,016 B, ident Entr) + VictoryListData.jsfb (30,736 B, ident Vict)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'schema': 'Group files: each root field is one list. EntranceListData groups f0..f8: f0 is a scalar (4); f1/f2/f3 are three DIFFERENT 2,080-row lists (entrance motion refs — u32 hash + u16 flags; NOT identical to each other); f4 = 76 rows, f5 = 9 rows, f6 = 88 rows (u64 refs), f7 = 304 rows (entrance setup ids), f8 = 631 rows (entrance/victory clip refs). VictoryListData: one 606-row list (f1 = 949807537 const, f3 = u64, f4-f7 = small-int move ids). Field semantics unverified (no schema ships); hashes are u32/u64, joinable against the CAK catalogs via FNV-1a 64 where they are path hashes. Companion: SuperStarTronSetup.jsfb (tron setup per superstar) is the creator lane\'s wwe2k26-tron-setup.json; Movies/SuperstarTronPackages (524) is lane (f) assets/data/wwe2k26-movies.json.',
        'entrance_groups': groups,
        'victory_rows': vrows,
        'victory_row_count': len(vrows),
    }
    w('assets/reference/wwe2k26/entrances/wwe2k26-entrance-lists.json', out)

# ---------- 11. CAS screens ----------
def build_cas_screens():
    if not os.path.exists(os.path.join(RAW, 'UI_CAS_Screens.json')):
        print('skip CAS screens (raw walk deleted after landing; already in repo)')
        return
    d = load('UI_CAS_Screens')
    rf = d['root']['fields']
    groups = []
    for k in sorted(rf.keys(), key=lambda x: int(x[1:])):
        v = rf[k]
        if 'vecTables' in v:
            rows = [{kk: compact_value(vv) for kk, vv in r['fields'].items()}
                    for r in v['vecTables']['records'] if r]
            groups.append({'group': k, 'row_count': len(rows), 'rows': rows})
        else:
            groups.append({'group': k, 'value': compact_value(v)})
    names = []
    for r in rf['f0']['vecTables']['records']:
        f = r['fields'].get('f0', {}).get('table', {}).get('fields', {})
        s = f.get('f10', {}).get('str')
        if s:
            names.append(s)
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_file': 'bakedfile02/UI/Screens/CAS/CAS_Screens.jsfb (159,872 B, ident CasS)',
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'schema': 'Create-A-Superstar screen definitions. Group f0 = 199 screens: each row is one screen (f0 = u32 hash, f1 = u64 hash, f10 = screen NAME string e.g. Arena_InfoBox / cas_info_pl..., f11 = u8 flags). Groups f1-f15 are small supporting tables (f1 = 5 rows incl. group names like CAS / GRP_Regular_Lighting; f2 = 1 row; f3/f4 = 8 rows; f5 = 2; f6 = 6; f7 = 20; f8 = 13 empty rows; f9-f15 = single nested tables). Screen names are the creator-consumable part: they name the CAS editor screens the 2K26 creator shows. Field semantics beyond the names are unverified.',
        'screen_names': names,
        'screen_name_count': len(names),
        'groups': groups,
    }
    w('assets/creation/wwe2k26-cas-screens.json', out)

# ---------- 12. PostProcess (per-arena lighting/grade settings) ----------
def pp_compact_table(t):
    if not isinstance(t, dict):
        return t
    if 'table' in t:
        return pp_compact_table(t['table'])
    if 'fields' in t:
        return {k: pp_compact_value(v) for k, v in t['fields'].items()}
    if 'vecTables' in t:
        return [pp_compact_table(r) if r else None for r in t['vecTables']['records']]
    return pp_scal(t)

def pp_compact_value(v):
    if isinstance(v, dict):
        if 'vecTables' in v:
            return [pp_compact_table(r) if r else None for r in v['vecTables']['records']]
        if 'table' in v or 'fields' in v:
            return pp_compact_table(v)
        return pp_scal(v)
    return v

def build_postprocess():
    files = []
    for rawdir, cak in ((os.path.join(WD, 'decoded', 'raw-pp'), 'bf03'),
                        (os.path.join(WD, 'decoded', 'raw-pp-bf01'), 'bf01')):
        for fn in sorted(glob.glob(os.path.join(rawdir, 'PostProcess_*.json'))):
            d = json.load(open(fn))
            name = os.path.basename(fn)[:-len('.json')]
            rows = {k: pp_compact_value(v) for k, v in d['root']['fields'].items()}
            files.append({'file': name, 'cak': cak, 'ident': d.get('ident'),
                          'bytes': d.get('bytes'), 'settings': rows})
    # bf03 wins on overlap (patch CAK); keep the bf01 version only if different.
    by_name = {}
    for f in files:
        n = f['file']
        if n not in by_name:
            by_name[n] = f
        elif f['cak'] == 'bf03':
            old = by_name[n]
            if old['settings'] != f['settings']:
                f['bf01_settings'] = old['settings']
            by_name[n] = f
        else:
            old = by_name[n]
            if old['settings'] != f['settings']:
                old['bf01_settings'] = f['settings']
    out_files = [by_name[k] for k in sorted(by_name)]
    caks = sorted(set(f['cak'] for f in out_files))
    out = {
        'source_game': 'WWE 2K26 v1.06 (FitGirl)',
        'source_files': 'Environment/PostProcess/PostProcess_*.jsfb (%s)' % (
            'bf01 + bf03 subsets' if len(caks) > 1 else f'{caks[0]} subset only — bf01 extension pending'),
        'generated': '2026-11-22',
        'lane': 'bannon-full-2k26-pull/arena-files',
        'count': len(out_files),
        'cak_coverage': {c: sum(1 for f in out_files if f['cak'] == c) for c in caks},
        'schema': 'Per-arena post-processing / lighting-grade settings (ident Sett). One file per arena number (PostProcess_NNNNN) + 7 named files (MaliceInterior, ORION, ORION_CAS, ORION_CAS_BOOTHS, ORION_RingOfAnarchy, ORION_RingOfShadows, ORION_RingOfTradition). settings = the nested FlatBuffers tables, compacted: 4-byte fields are f32 bit patterns, decoded as floats where plausible (e.g. 1.0, 0.1); u8 triples are RGB colors (f10.f1 in 00023 = [200,200,250], ORION = [21,31,58] — the ambient/fog color); f7 = 5 sub-tables of 6 slots (color-grade / light-channel slots, semantics unverified); f11 (ORION only) carries extra grade blocks. cak = which CAK the main entry came from (bf03 wins on overlap); bf01_settings appears only when the bf01 copy differs. No schema ships with the game — field meanings are UNVERIFIED beyond the color triples; the sibling arena program should treat this as raw grade data to map experimentally.',
        'files': out_files,
    }
    w('assets/reference/wwe2k26/arenas/wwe2k26-arena-postprocess.json', out)

if __name__ == '__main__':
    build_arena_data()
    build_arena_defs()
    build_propsets()
    build_create_show()
    build_crowd_defs()
    build_texture_params()
    build_colors()
    build_act_lookup()
    build_texture_refs()
    build_entrance_lists()
    build_cas_screens()
    build_postprocess()
    build_inferno()
    build_caa_templates()
    build_game_area_collisions()
    build_environment_setup()
    build_particle_sets()
    build_arena_common()
    print('done.')
