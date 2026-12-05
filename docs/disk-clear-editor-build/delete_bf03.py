#!/usr/bin/env python3
"""Batch 7 deletion: bannon-decrypted/clips-animit out/ + landing/.

landing/ (122 files): staged landing-set copies, verified by blob SHA.
  - 48 files match land_bf03_blobs.json exactly (BF03 follow-up, branch
    muse/animit-k26-clips commit b81e119a, PR #231; lane verified 48/48).
  - 74 files match land.log's first-landing blob SHAs (12-char prefix,
    commit ef589e1e, same branch/PR #231), 0 mismatch.
  - 4/4 samples also match MAIN exactly (full 40-char SHA + size):
    0E6B46B708ADA910 71df2446..., 2045A06348C712EA 06f0366a...,
    227EDA005FAB61C7 2845ffa9..., 07367460054423B8 5901cdb6...
  - 1 file NOT in either manifest (tools/2k26-clips-animit/
    build_landing_set_bf03.py, 5,784 B, a lane script) is PRESERVED, not deleted.
out/ (169 decoded <HASH>.json): UNREDUCED decoder outputs. They do NOT match
  main (local sizes larger than the manifest's reduced versions, e.g.
  C67E01B1 local 6,863,785 B vs manifest 4,374,649 B). They are regenerable
  intermediates: re-run the kept K26Decode decoder (source in workdir +
  repo tools/2k26-clips-animit/K26Decode/) on the kept raw .clips files
  (clips/ + clips-bf03/). The reduced canonical versions are in main.
  - 3 FK verification PNGs + check/manifest JSONs (26 files) are PRESERVED
    (moved to the workdir), not deleted.
"""
import os, json, hashlib, shutil, re

BASE = '/home/hatch/workspace/bannon-decrypted/clips-animit'
PRES = '/home/hatch/workspace/disk-clear-editor-build/out-preserved/bf03'

bf03 = json.load(open(os.path.join(BASE, 'land_bf03_blobs.json')))
log = open(os.path.join(BASE, 'land.log')).read()
log_blobs = {}
for m in re.finditer(r'^  blob (\S+) ([0-9a-f]{12})$', log, re.M):
    log_blobs[m.group(1)] = m.group(2)

def blob_sha(path):
    with open(path, 'rb') as fh:
        data = fh.read()
    h = hashlib.sha1()
    h.update(b'blob %d\0' % len(data))
    h.update(data)
    return h.hexdigest(), len(data)

os.makedirs(PRES, exist_ok=True)
deleted, preserved, skipped = [], [], []
freed = 0

# landing/: delete only files verified in bf03 manifest (full SHA) or land.log (12-char prefix)
land_dir = os.path.join(BASE, 'landing')
for root, dirs, files in os.walk(land_dir):
    for fn in sorted(files):
        p = os.path.join(root, fn)
        rel = os.path.relpath(p, land_dir)
        sha, size = blob_sha(p)
        if rel in bf03 and bf03[rel] == sha:
            os.remove(p); deleted.append(rel + ' [BF03 manifest]'); freed += size
        elif rel in log_blobs and sha[:12] == log_blobs[rel]:
            os.remove(p); deleted.append(rel + ' [land.log first landing]'); freed += size
        elif rel == 'tools/2k26-clips-animit/build_landing_set_bf03.py':
            dest = os.path.join(PRES, 'build_landing_set_bf03.py')
            shutil.move(p, dest); preserved.append(rel)
        else:
            skipped.append((rel, 'not in either manifest'))

# out/: delete the 169 decoded clip JSONs; preserve FK PNGs + check/manifest JSONs
out_dir = os.path.join(BASE, 'out')
for root, dirs, files in os.walk(out_dir):
    for fn in sorted(files):
        p = os.path.join(root, fn)
        rel = os.path.relpath(p, BASE)
        if fn.endswith('.json') and len(fn) == 21 and fn[:-5].isalnum() and fn[:-5].isupper():
            size = os.path.getsize(p)
            os.remove(p); deleted.append(rel + ' [unreduced decode, regenerable]'); freed += size
        else:
            # preserve verification artifacts (FK PNGs, check + manifest JSONs)
            dest = os.path.join(PRES, rel.replace('/', '_'))
            os.makedirs(os.path.dirname(dest), exist_ok=True)
            shutil.move(p, dest); preserved.append(rel)

# remove now-empty dirs
for d in [land_dir, out_dir]:
    for root, dirs, files in os.walk(d, topdown=False):
        if not os.listdir(root):
            os.rmdir(root)
print(f"deleted: {len(deleted)} files, {freed} bytes ({freed//1024} KB)")
print(f"preserved (moved): {len(preserved)} files")
print(f"skipped: {len(skipped)}")
for s in skipped:
    print('  SKIPPED', s)
with open('/home/hatch/workspace/disk-clear-editor-build/batch7_bf03.json', 'w') as f:
    json.dump({'deleted': len(deleted), 'freed_bytes': freed, 'freed_kb': freed // 1024,
               'preserved': preserved, 'skipped': [s[0] for s in skipped]}, f, indent=2)
