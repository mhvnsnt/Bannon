#!/usr/bin/env python3
"""Rebuild assets/data/wwe2k26-arena-definitions.json with the FULL set.

Lane (e2) arena-files. Extends lane (f)'s #325 file (32 bf03 defs) to all
197 ArenaDefinitions (bf01 189 + bf03 32, 24 overlap; bf03 wins — patch CAK).

Reuses lane (f)'s exact method (data-code/tools/build_outputs.py section 5
+ jsfb_dump.py): dump each .jsfb, resolve the f5 part hash via u64 FNV-1a 64
of the lowercased catalog path against all 7 CAK catalogs.

Inputs (local):
  ~/workspace/2k26-extraction/arena-defs/ArenaDefinition_*.jsfb   (bf03, 32)
  <workdir>/sources/bf01/Environment/ArenaDefs/*.jsfb             (bf01, 189)
Output: <workdir>/stage/assets/data/wwe2k26-arena-definitions.json
Dumps go to <workdir>/decoded/dumps-arenaDefs/ (deleted after landing).
"""
import json, gzip, os, struct, subprocess, sys, collections

WD = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BF03_DIR = '/home/hatch/workspace/2k26-extraction/arena-defs'
BF01_DIR = os.path.join(WD, 'sources', 'bf01', 'Environment', 'ArenaDefs')
DUMP_DIR = os.path.join(WD, 'decoded', 'dumps-arenaDefs')
JSFB_DUMP = '/home/hatch/workspace/bannon-full-2k26-pull/data-code/tools/jsfb_dump.py'
STAGE = os.path.join(WD, 'stage')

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
    for cak, fn in CATALOGS:
        d = json.load(gzip.open(fn, 'rt'))
        files = d['files'] if isinstance(d, dict) else d
        for e in files:
            name = e.get('name') or e.get('nativeName')
            if name:
                idx.setdefault(fnv1a64(name.lower()), name)
    return idx

def I(v):
    if isinstance(v, dict):
        return v.get('i')
    return v

def u64_of(v):
    if isinstance(v, dict) and 'i' in v:
        return v['i']
    if isinstance(v, dict) and 'raw' in v:
        raw = bytes.fromhex(v['raw'])
        if len(raw) >= 8:
            return struct.unpack_from('<Q', raw, 0)[0]
    return None

def main():
    IDX = load_catalog_index()
    print(f'catalog index: {len(IDX)} paths')
    os.makedirs(DUMP_DIR, exist_ok=True)
    # Dump every def (bf01 + bf03) with lane (f)'s dumper.
    sources = {}
    for d, cak in ((BF01_DIR, 'bf01'), (BF03_DIR, 'bf03')):
        for fn in sorted(os.listdir(d)):
            if fn.startswith('ArenaDefinition_') and fn.endswith('.jsfb'):
                num = fn[len('ArenaDefinition_'):len('ArenaDefinition_') + 5]
                sources.setdefault(num, {})[cak] = os.path.join(d, fn)
    print(f'def numbers found: {len(sources)}')
    defs = {}
    stats = collections.Counter()
    for num in sorted(sources):
        # bf03 wins on overlap (patch CAK).
        pick = sources[num].get('bf03') or sources[num]['bf01']
        cak = 'bf03' if 'bf03' in sources[num] else 'bf01'
        out = os.path.join(DUMP_DIR, f'ArenaDefinition_{num}.dump.json')
        r = subprocess.run([sys.executable, JSFB_DUMP, 'dump', pick, out],
                           capture_output=True, text=True)
        if r.returncode != 0:
            print(f'DUMP FAILED {num} ({cak}): {r.stderr[:300]}')
            stats['dump_failed'] += 1
            continue
        d = json.load(open(out))
        slots = []
        for rec in d['records']:
            slot = {'slot': I(rec.get('f0'))}
            f4 = rec.get('f4')
            if isinstance(f4, dict) and 'str' in f4:
                slot['variantName'] = f4['str']
            elif I(f4) is not None:
                slot['variant'] = I(f4)
            h = u64_of(rec.get('f5'))
            if h is not None:
                p = IDX.get(h)
                if p:
                    slot['partFile'] = p
                    stats['resolved'] += 1
                else:
                    slot['partFileHash'] = f'{h:016x}'
                    stats['unresolved'] += 1
            f3h = u64_of(rec.get('f3'))
            if f3h is not None:
                slot['hashF3'] = f'{f3h:016x}'
            slots.append(slot)
            stats['slots'] += 1
        defs[num] = {'arenaNumber': int(num), 'slots': slots}
        stats[f'from_{cak}'] += 1
    print('stats:', dict(stats))
    out_obj = {
        '_meta': {
            'source_game': 'WWE 2K26 v1.06 (FitGirl)',
            'source_files': 'Environment/ArenaDefs/ArenaDefinition_*.jsfb (bf01 + bf03; bf03 wins on overlap)',
            'generated': '2026-11-22',
            'lane': 'bannon-full-2k26-pull/arena-files (extends lane (f) #325, 32 -> 197 defs)',
            'counts': {'arenas': len(defs)},
            'field_map': {'f0': 'slot id (see slot ids below)',
                          'f4': 'variant: small int (28/32/36) or a NAME string (e.g. Modern_PPV1)',
                          'f5': 'part-file hash (FNV-1a 64 of lowercase path)',
                          'f6/f7': 'empty tables (override blocks, unused when empty)'},
            'slot_ids': {'3': 'Arena_Preload', '4': 'Barricade', '7': 'variant-name slot (e.g. Modern_PPV1)',
                         '8': 'Ceiling_Lighting', '10': 'Floor', '11': 'Fence',
                         '12': 'Floor_Mattress', '15': 'Global_Illumination (ibl)',
                         '21': 'Skydome', '23': 'Stadium', '26': 'Ring (Ring_Default)'},
            'join_stats': {'resolved': stats['resolved'], 'unresolved': stats['unresolved'],
                           'slots': stats['slots'], 'from_bf01': stats['from_bf01'],
                           'from_bf03': stats['from_bf03']},
            'note': 'Slot ids earned from the resolved part-file paths (SummerSlam 621 '
                    'sample + cross-arena consistency). FULL SET: all 197 ArenaDefinitions '
                    'in bf01+bf03 (24 numbers exist in both CAKs; the bf03 patch copy is '
                    'used). ArenaData ids 92 and 93 have NO definition in either CAK; '
                    'def 423 has no ArenaData row. Unresolved partFileHash values point '
                    'at Tier 4 CAKs (models/textures not yet extracted). No positions in '
                    'these files: part models are authored in ring/arena space (see '
                    'docs/2K26-RING-ASSEMBLY.md). Raw hashes + refs per def: '
                    'assets/reference/wwe2k26/arenas/wwe2k26-arena-definitions-raw.json.',
        },
        'arenas': [defs[k] for k in sorted(defs)],
    }
    p = os.path.join(STAGE, 'assets/data/wwe2k26-arena-definitions.json')
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w') as f:
        json.dump(out_obj, f, indent=1)
        f.write('\n')
    print(f'wrote {p} ({os.path.getsize(p)} B, {len(defs)} arenas)')

if __name__ == '__main__':
    main()
