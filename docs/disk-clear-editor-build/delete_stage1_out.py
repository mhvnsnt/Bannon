#!/usr/bin/env python3
"""Batch 4 deletion: stage1/out/ retargeted clips verified in Bannon main.

For each .json clip file in stage1/out/ (excluding verify.json and
_retarget-log.json), re-compute the git blob SHA at delete time and delete
ONLY on an exact (sha, size) match against the origin tree fetched earlier
(retargeted-tree.json). Provenance files (verify.json, _retarget-log.json,
BATCH_REPORT.md) are MOVED to the workdir preserved area first, not deleted.
"""
import os, json, hashlib, shutil

TREE = '/home/hatch/workspace/disk-clear-editor-build/retargeted-tree.json'
OUT = '/home/hatch/workspace/bannon-moveset-preview/stages/stage1/out'
PRES = '/home/hatch/workspace/disk-clear-editor-build/out-preserved/stage1'

with open(TREE) as f:
    tree = json.load(f)
repo = {e['path']: (e['sha'], e.get('size')) for e in tree['tree'] if e['type'] == 'blob'}

def blob_sha(path):
    with open(path, 'rb') as fh:
        data = fh.read()
    h = hashlib.sha1()
    h.update(b'blob %d\0' % len(data))
    h.update(data)
    return h.hexdigest(), len(data)

os.makedirs(PRES, exist_ok=True)
deleted, skipped, preserved = [], [], []
freed = 0
for sub in sorted(os.listdir(OUT)):
    d = os.path.join(OUT, sub)
    if not os.path.isdir(d):
        continue
    is_mixamo = sub.endswith('-mixamo')
    for fn in sorted(os.listdir(d)):
        p = os.path.join(d, fn)
        if not os.path.isfile(p):
            continue
        if fn in ('verify.json', '_retarget-log.json') or fn.endswith('.md'):
            dest = os.path.join(PRES, sub)
            os.makedirs(dest, exist_ok=True)
            shutil.move(p, os.path.join(dest, fn))
            preserved.append(p)
            continue
        if not fn.endswith('.json'):
            skipped.append((p, 'non-json, not a clip'))
            continue
        sha, size = blob_sha(p)
        rpath = ('mixamo/' if is_mixamo else '') + fn
        got = repo.get(rpath)
        if got and got[0] == sha and got[1] == size:
            os.remove(p)
            deleted.append(p)
            freed += size
        else:
            skipped.append((p, f'no exact repo match (repo={got}, local={sha},{size})'))

print(f"deleted: {len(deleted)} files, {freed} bytes ({freed/1024:.0f} KB)")
print(f"preserved (moved): {len(preserved)} files")
print(f"skipped: {len(skipped)}")
for s in skipped:
    print('  SKIPPED', s)
# remove now-empty subdirs
for sub in sorted(os.listdir(OUT)):
    d = os.path.join(OUT, sub)
    if os.path.isdir(d) and not os.listdir(d):
        os.rmdir(d)
        print('removed empty subdir', sub)
print('remaining in out/:', os.listdir(OUT) if os.path.exists(OUT) else '(dir gone)')
with open('/home/hatch/workspace/disk-clear-editor-build/batch4_stage1_out.json', 'w') as f:
    json.dump({'deleted': len(deleted), 'freed_bytes': freed, 'freed_kb': freed // 1024,
               'preserved': preserved, 'skipped': [s[0] for s in skipped]}, f, indent=2)
