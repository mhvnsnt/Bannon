#!/usr/bin/env python3
"""Lane (c) v2: full-decode all in-hand AnimIT MotionArea banks.

Driver (Python) runs K26Decode --decodebank per bank, then a Node worker
(process_bank.js) classifies + rounds + stages skeleton clips in one fast
pass (Node JSON is ~3x Python here; the Python rounder projected ~9h).

Resume: report checkpointed per bank in staging/decode-report-full.json.
Re-run after a restart resumes from the last completed bank. Staged
rounding is deterministic, so re-processing a bank overwrites identical
bytes. Cross-bank duplicate hashes keep the FIRST bank's staged file.
"""
import json, os, shutil, subprocess, sys, time

# .NET runtime lives user-local (survives VM restarts; apt installs don't).
os.environ['DOTNET_ROOT'] = '/home/hatch/workspace/.dotnet-extract/usr/lib/dotnet'

WORK = os.path.dirname(os.path.abspath(__file__))
ANIMIT = '/home/hatch/workspace/bannon-decrypted/clips-animit'
K26 = os.path.join(ANIMIT, 'K26Decode/bin/Release/net8.0/K26Decode')
CLIPLINK = '/home/hatch/workspace/bannon-2k26-clip-link/samples'
FETCH = '/home/hatch/workspace/bannon-working-game/combat/fetch'
STAGE = os.path.join(WORK, 'staging', 'rounded')
TMPROOT = os.path.join(WORK, 'staging', 'tmp')
REPORT_PATH = os.path.join(WORK, 'staging', 'decode-report-full.json')
SKEL_JSON = os.path.join(WORK, 'staging', 'skel-hashes.json')
NAMES_JSON = os.path.join(WORK, 'staging', 'motion-names.json')
os.makedirs(STAGE, exist_ok=True)
os.makedirs(TMPROOT, exist_ok=True)

BANKS = [
    (os.path.join(CLIPLINK, 'MotionArea_00023_00028.clips'), 'MotionArea_00023_00028.clips', 'bakedfile01'),
    (os.path.join(CLIPLINK, '1008407.clips'), '1008407.clips', 'bakedfile03'),
    (os.path.join(ANIMIT, 'clips-bf03/MotionArea_04020_04050.clips'), 'MotionArea_04020_04050.clips', 'bakedfile03'),
    (os.path.join(ANIMIT, 'clips-bf03/MotionArea_11700_11750.clips'), 'MotionArea_11700_11750.clips', 'bakedfile03'),
    (os.path.join(ANIMIT, 'clips-bf03/MotionArea_15400_15430.clips'), 'MotionArea_15400_15430.clips', 'bakedfile03'),
    (os.path.join(ANIMIT, 'clips-bf03/MotionArea_11750_11800.clips'), 'MotionArea_11750_11800.clips', 'bakedfile03'),
    (os.path.join(ANIMIT, 'clips-bf03/MotionArea_18150_18200.clips'), 'MotionArea_18150_18200.clips', 'bakedfile03'),
    (os.path.join(ANIMIT, 'clips-bf03/MotionArea_04650_05000.clips'), 'MotionArea_04650_05000.clips', 'bakedfile03'),
    (os.path.join(ANIMIT, 'clips/MotionArea_00760_00975.clips'), 'MotionArea_00760_00975.clips', 'bakedfile03'),
    (os.path.join(ANIMIT, 'clips/MotionArea_01000_01300.clips'), 'MotionArea_01000_01300.clips', 'bakedfile03'),
    (os.path.join(ANIMIT, 'clips/MotionArea_00028_00154.clips'), 'MotionArea_00028_00154.clips', 'bakedfile01'),
    (os.path.join(ANIMIT, 'clips-bf03/MotionArea_50000_50369.clips'), 'MotionArea_50000_50369.clips', 'bakedfile03'),
    (os.path.join(ANIMIT, 'clips/MotionArea_50375_50990.clips'), 'MotionArea_50375_50990.clips', 'bakedfile03'),
]

def fnv1a64(s):
    h = 0xcbf29ce484222325
    for b in s.encode('utf-8'):
        h ^= b
        h = (h * 0x100000001b3) & 0xFFFFFFFFFFFFFFFF
    return '%016X' % h

def log(*a):
    print('[%s] %s' % (time.strftime('%H:%M:%S'), ' '.join(str(x) for x in a)), flush=True)

# one-time sidecar files
if not os.path.exists(SKEL_JSON):
    skel = json.load(open(os.path.join(ANIMIT, 'animit/app/Porter/engine/data/skeleton_ref_26.json')))
    json.dump({fnv1a64(n): n for n in skel}, open(SKEL_JSON, 'w'))
    log('skeleton hashes:', len(skel))
if not os.path.exists(NAMES_JSON):
    linkage = json.load(open(os.path.join(FETCH, 'move-clip-linkage.json')))
    names = {}
    for mid, v in linkage.items():
        nm = (v.get('names') or [''])[0]
        names[mid] = nm if nm and nm != 'TBD' else 'motion %s' % mid
    nonmove = json.load(open(os.path.join(FETCH, 'nonmove-motion-clips.json')))
    for mid in nonmove:
        names.setdefault(mid, 'non-move motion %s' % mid)
    json.dump(names, open(NAMES_JSON, 'w'))
    log('motion names:', len(names))

report = {'banks': {}, 'clips': [], 'seen_hashes': []}
if os.path.exists(REPORT_PATH):
    report = json.load(open(REPORT_PATH))
    log('resuming: %d banks done, %d clips recorded' % (len(report['banks']), len(report['clips'])))
seen = set(report['seen_hashes'])

for path, src_file, archive in BANKS:
    if src_file in report['banks'] and report['banks'][src_file].get('done'):
        log('SKIP (done):', src_file)
        continue
    if not os.path.exists(path):
        log('MISSING BANK FILE:', path)
        report['banks'][src_file] = {'done': False, 'error': 'file missing: ' + path}
        continue
    tmp = os.path.join(TMPROOT, src_file.replace('.clips', ''))
    shutil.rmtree(tmp, ignore_errors=True)
    os.makedirs(tmp, exist_ok=True)
    t0 = time.time()
    log('decoding:', src_file)
    r = subprocess.run([K26, '--decodebank', path, tmp],
                       capture_output=True, text=True, timeout=7200)
    man_path = os.path.join(tmp, 'manifest.json')
    if not os.path.exists(man_path):
        log('NO MANIFEST for', src_file, 'rc=', r.returncode, 'stderr=', r.stderr[-500:])
        report['banks'][src_file] = {'done': False, 'error': 'no manifest, rc=%s' % r.returncode}
        shutil.rmtree(tmp, ignore_errors=True)
        with open(REPORT_PATH, 'w') as f:
            json.dump(report, f, indent=1)
        continue
    frag_path = os.path.join(TMPROOT, src_file.replace('.clips', '') + '.frag.json')
    r2 = subprocess.run(['node', os.path.join(WORK, 'process_bank.js'), tmp, man_path,
                         STAGE, SKEL_JSON, NAMES_JSON, src_file, archive, frag_path],
                        capture_output=True, text=True, timeout=7200)
    if r2.returncode != 0 or not os.path.exists(frag_path):
        log('WORKER FAILED for', src_file, 'rc=', r2.returncode, 'stderr=', r2.stderr[-800:])
        report['banks'][src_file] = {'done': False, 'error': 'worker failed rc=%s' % r2.returncode}
        shutil.rmtree(tmp, ignore_errors=True)
        with open(REPORT_PATH, 'w') as f:
            json.dump(report, f, indent=1)
        continue
    frag = json.load(open(frag_path))
    stats = frag['stats']
    # cross-bank dedup: keep first bank's staged file
    for e in frag['clips']:
        if e['clip_hash'] in seen:
            if e['class'] == 'skeleton':
                p = os.path.join(STAGE, e['clip_hash'] + '.json')
                if os.path.exists(p):
                    os.remove(p)
                stats['skeleton'] -= 1
                stats['bytes'] -= e.get('bytes', 0)
            elif e['class'] == 'non-skeleton':
                stats['non_skeleton'] -= 1
            elif e['class'] == 'partial':
                stats['partial'] -= 1
            elif e['class'] == 'failed':
                stats['failed'] -= 1
            stats['duplicate'] += 1
            e['class'] = 'duplicate'
            e['reason'] = 'same hash in an earlier bank'
            e.pop('bytes', None)
        else:
            seen.add(e['clip_hash'])
        report['clips'].append(e)
    report['banks'][src_file] = stats
    report['seen_hashes'] = sorted(seen)
    report['totals'] = {
        'entries': sum(b.get('entries') or 0 for b in report['banks'].values()),
        'skeleton': sum(b.get('skeleton', 0) for b in report['banks'].values()),
        'non_skeleton': sum(b.get('non_skeleton', 0) for b in report['banks'].values()),
        'partial': sum(b.get('partial', 0) for b in report['banks'].values()),
        'duplicate': sum(b.get('duplicate', 0) for b in report['banks'].values()),
        'failed': sum(b.get('failed', 0) for b in report['banks'].values()),
        'bytes': sum(b.get('bytes', 0) for b in report['banks'].values())}
    with open(REPORT_PATH, 'w') as f:
        json.dump(report, f, indent=1)
    shutil.rmtree(tmp, ignore_errors=True)
    if os.path.exists(frag_path):
        os.remove(frag_path)
    log('  done %s: skeleton=%d non-skel=%d partial=%d dup=%d failed=%d (%.1f MB staged, %.0fs)' % (
        src_file, stats['skeleton'], stats['non_skeleton'], stats['partial'],
        stats['duplicate'], stats['failed'], stats['bytes'] / 1e6, time.time() - t0))

log('ALL BANKS DONE:', json.dumps(report.get('totals')))
