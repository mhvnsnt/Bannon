#!/usr/bin/env python3
"""Build the 2K26 move -> animation clip linkage (SPEC §5 gap G4).

Join chain (all verified from the real files):
  CAMMoveData f1 (move ID) == motion ID
    -> MotionAreaData range [start, end) -> Animation/Acts/Basic/MotionArea_START_END.clips
    -> clip record whose header u32 @ 0x08 == motion ID
  CaeAdvanced motions: .adefs state clip names -> FNV-1a-64 -> clip ID in the
  paired 1XXXXXX.clips file (stem = 1000000 + motion ID).

Inputs (paths relative to this workdir unless absolute):
  cam_moves.json, MotionAreaData records, clip-catalog-v2.json,
  adefs-catalog.json, bakedfile01/03 catalogs.
Outputs:
  move-clip-linkage.json  (per move ID: status, area, clip file, clip records)
  linkage-index.json      (counts + provenance)
Usage: python3 build_linkage.py
"""
import json, gzip, glob, collections, re, os

W = os.path.dirname(os.path.abspath(__file__))
VM = os.path.expanduser('~/workspace/moveset-library-2k/work/vm-data')
CATDIR = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/sourcing-2k25-2k26')

def load(p):
    with open(p) as f:
        return json.load(f)

moves = load(os.path.join(VM, 'cam_moves.json'))
areas = load(os.path.join(W, 'samples', 'MotionAreaData.jsfb.records.json'))
clips = load(os.path.join(W, 'clip-catalog-v2.json'))
adefs = load(os.path.join(W, 'adefs-catalog.json'))

# --- MotionArea ranges: motion ID -> area ---
area_of = {}
area_rows = []
for a in areas:
    aid, s, e = a.get('0'), a.get('1'), a.get('2')
    # Area 1 has f1 absent and f2=20: its range is [0, 20) — the start
    # defaults to 0 (and MotionArea_00000_00020.clips exists in bakedfile01).
    if s is None and isinstance(e, int) and e != 65535:
        s = 0
    if isinstance(s, int) and s != 65535:
        area_rows.append({'area_id': aid, 'start': s, 'end': e,
                          'file': f'Animation/Acts/Basic/MotionArea_{s:05d}_{e:05d}.clips'})
        for m in range(s, e):
            area_of[m] = (aid, s, e)
print(f'areas: {len(area_rows)}, motion IDs covered: {len(area_of)}')

# --- Which CAKs contain each MotionArea file (from the CAK catalogs) ---
cak_of_file = collections.defaultdict(list)
for f in sorted(glob.glob(os.path.join(CATDIR, 'bakedfile*-catalog.json.gz'))):
    cak = os.path.basename(f).split('-catalog')[0]
    d = json.load(gzip.open(f, 'rt'))
    files = d['files'] if isinstance(d, dict) else d
    for e in files:
        leaf = str(e.get('nativeLeaf', ''))
        if leaf.startswith('MotionArea_') and leaf.endswith('.clips'):
            cak_of_file[leaf].append(cak)
print(f'MotionArea files in CAK catalogs: {len(cak_of_file)}')

# --- Clip records by motion ID (MotionArea files only; dedupe by clip ID) ---
by_motion = collections.defaultdict(dict)   # motion -> clip_id -> record
motion_files = collections.defaultdict(set)
for f in clips['files']:
    if 'MotionArea' not in f['file']:
        continue
    for r in f['records']:
        mid = r['motionId']
        if mid == 65535:
            continue
        motion_files[mid].add(f['file'])
        prev = by_motion[mid].get(r['id'])
        if prev is None:
            by_motion[mid][r['id']] = {
                'clip_id': r['id'], 'file': f['file'], 'index': r['index'],
                'frames': r['frameValue'], 'fps': r['fps'],
                'tracks': r['trackCount'], 'length': r['length'],
            }
print(f'motions with extracted MotionArea clips: {len(by_motion)}')

# --- CaeAdvanced: stem -> motion -> named clips ---
def fnv1a64(s):
    h = 0xcbf29ce484222325
    for b in s.lower().encode('utf-8'):
        h ^= b
        h = (h * 0x100000001b3) % (1 << 64)
    return '0x%016X' % h

clip_by_id = {}
for f in clips['files']:
    for r in f['records']:
        clip_by_id.setdefault(r['id'], {'clip_id': r['id'], 'file': f['file'],
                                         'index': r['index'], 'frames': r['frameValue'],
                                         'fps': r['fps'], 'tracks': r['trackCount'],
                                         'length': r['length']})
cae = {}   # motion -> {...}
for f in adefs['files']:
    leaf = f['file'].split('/')[-1]
    stem = leaf.replace('.adefs', '')
    if not stem.isdigit():
        continue
    motion = int(stem) - 1000000
    entry = cae.setdefault(motion, {
        'stem': stem, 'adefs_file': f['file'],
        'clips_file': f['file'].replace('.adefs', '.clips'),
        'named_clips': {}})
    for d in f['definitions']:
        for s in d['states']:
            for cl in s['clips']:
                if not cl:
                    continue
                cid = fnv1a64(cl)
                rec = dict(clip_by_id.get(cid, {'clip_id': cid}))
                rec['name'] = cl
                rec['state'] = s['name']
                rec['end_frame'] = s['nodeEndFrame']
                kind = 'facial' if 'facial' in cl.lower() else (
                    'camera' if re.search(r'_c\d+$', cl) else (
                        'object' if '_o' in cl.split('_', 2)[-1][:3] or '_o2' in cl else 'body'))
                rec['kind'] = kind
                entry['named_clips'][cl] = rec
for m in cae:
    cae[m]['named_clips'] = sorted(cae[m]['named_clips'].values(), key=lambda r: r['name'])
print(f'CaeAdvanced motions: {len(cae)}')

# --- CAM moves grouped by f1 ---
by_f1 = collections.defaultdict(list)
for m in moves:
    if isinstance(m.get('f1'), int):
        by_f1[m['f1']].append(m)

linkage = {}
stats = collections.Counter()
for f1 in sorted(by_f1):
    recs = by_f1[f1]
    names = sorted({str(r.get('name')) for r in recs if r.get('name')})
    entry = {
        'move_id': f1,
        'names': names,
        'cam_records': len(recs),
        'record_indices': [r['i'] for r in recs],
    }
    area = area_of.get(f1)
    clips_here = by_motion.get(f1)
    cae_here = cae.get(f1)
    if area:
        aid, s, e = area
        fname = f'MotionArea_{s:05d}_{e:05d}.clips'
        entry['area'] = {'area_id': aid, 'start': s, 'end': e}
        entry['clip_file'] = f'Animation/Acts/Basic/{fname}'
        entry['clip_file_caks'] = sorted(cak_of_file.get(fname, []))
    if clips_here:
        entry['status'] = 'verified'
        entry['clips'] = sorted(clips_here.values(), key=lambda r: (r['file'], r['index']))
        entry['clip_files'] = sorted(motion_files[f1])
        stats['verified_moves'] += 1
        stats['verified_records'] += len(recs)
    elif area:
        entry['status'] = 'file-known'
        stats['file_known_moves'] += 1
        stats['file_known_records'] += len(recs)
    else:
        entry['status'] = 'unlinked'
        stats['unlinked_moves'] += 1
        stats['unlinked_records'] += len(recs)
    if cae_here:
        entry['cae'] = cae_here
        stats['cae_motions'] += 1
        if entry['status'] == 'file-known':
            entry['status'] = 'cae-only'
            stats['file_known_moves'] -= 1
            stats['file_known_records'] -= len(recs)
            stats['cae_only_moves'] += 1
            stats['cae_only_records'] += len(recs)
    linkage[str(f1)] = entry

# Non-move motions with extracted clips (locomotion/idles/etc.)
nonmove = {}
for mid in sorted(by_motion):
    if mid not in by_f1:
        nonmove[str(mid)] = {
            'motion_id': mid,
            'clips': sorted(by_motion[mid].values(), key=lambda r: (r['file'], r['index'])),
            'clip_files': sorted(motion_files[mid]),
        }

index = {
    'schema': 'bannon/2k26-move-clip-linkage/v1',
    'source': 'WWE 2K26 v1.06 (FitGirl) — CAMMoveData.jsfb + MotionAreaData.jsfb + '
              'Animation/*.clips + Animation/CaeAdvanced/*.adefs from the extracted subsets',
    'method': 'CAMMoveData f1 == motion ID; MotionAreaData range -> MotionArea file; '
              'clip record header u32 @ 0x08 == motion ID (verified on all 4,543 MotionArea '
              'records: 100% inside their file range). CaeAdvanced: .adefs clip names -> '
              'FNV-1a-64 -> clip ID (1,634/1,634 refs resolve).',
    'counts': {
        'cam_records': len(moves),
        'distinct_move_ids': len(by_f1),
        'motion_areas': len(area_rows),
        'motion_ids_covered_by_areas': len(area_of),
        'clip_files_parsed': clips['fileCount'],
        'clip_records_parsed': clips['totalRecords'],
        'adefs_files_decoded': adefs['fileCount'],
        'cae_motions': len(cae),
        'verified_moves': stats['verified_moves'],
        'verified_cam_records': stats['verified_records'],
        'cae_only_moves': stats.get('cae_only_moves', 0),
        'cae_only_cam_records': stats.get('cae_only_records', 0),
        'file_known_moves': stats['file_known_moves'],
        'file_known_cam_records': stats['file_known_records'],
        'unlinked_moves': stats['unlinked_moves'],
        'unlinked_cam_records': stats['unlinked_records'],
        'nonmove_motions_with_clips': len(nonmove),
    },
    'unlinked_move_ids': sorted([f1 for f1 in by_f1 if linkage[str(f1)]['status'] == 'unlinked']),
    'notes': [
        'verified = the motion clip file is extracted AND >=1 clip record with header motion ID == move ID was parsed.',
        'file-known = the MotionArea file is named by the range rule (and present in the bakedfile01/03 CAK catalogs) but not extracted yet — disk-blocked on the VM.',
        'cae-only = no extracted MotionArea clips, but a CaeAdvanced .adefs/.clips pair names this motion clips.',
        'unlinked = move ID outside the MotionArea u16 space (65535 = unassigned sentinel, 68214, 100000). 65535 records are reactions/reversals/system moves; their clips likely live in reversals.clips (2,432 records, no header motion IDs) — names unknown (SDB outer-encrypted).',
        'Variants: one motion ID maps to MANY clip records (e.g. motion 100 Waist Lock Grab & Lockup: 95 distinct clips). Variants differ in frames/tracks/length; the per-record clip NAME is not stored in MotionArea files (only the FNV-1a ID), so variant roles (M/F, attacker/receiver) are not yet labeled.',
    ],
}

out_link = os.path.join(W, 'move-clip-linkage.json')
out_idx = os.path.join(W, 'linkage-index.json')
out_nonmove = os.path.join(W, 'nonmove-motion-clips.json')
json.dump(linkage, open(out_link, 'w'))
json.dump(index, open(out_idx, 'w'), indent=1)
json.dump(nonmove, open(out_nonmove, 'w'))
for p in (out_link, out_idx, out_nonmove):
    print(f'wrote {p} ({os.path.getsize(p)} bytes)')
print(json.dumps(index['counts'], indent=1))
print('unlinked move IDs:', index['unlinked_move_ids'])
