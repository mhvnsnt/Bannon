#!/usr/bin/env python3
"""Batch 5 deletion: lane-retargeter verified duplicates + superseded intermediates.

Verified-against-origin (delete on exact match, re-checked at delete time):
- clips/retargeted/*.json (225 exact blob matches) + clips-manifest.json (exact)
- clips/retargeted-mixamo/*.json (225 exact blob matches)
- moves/*.json (89 exact), moves-mixamo/*.json (89 exact)
- clips/source/*.json clips (232: manifest name+size 232/232 + 5/5 blob samples)
- clips/source/clip-catalog.json + move-clip-linkage.json (exact blob matches)

Superseded intermediates (delete by explicit hash; repo holds the NEWER
generation of the same clip: same source_clip, same frames, same retargeter;
the 3 flipped attackers carry step_aware_flip in main, the other 4 are a
later re-run with more keyframes; local files are pre-step-aware-flip /
earlier-reduction versions, step_aware=False locally):
"""
import os, json, hashlib, shutil

TREE = '/home/hatch/workspace/disk-clear-editor-build/retargeted-tree.json'
BASE = '/home/hatch/workspace/arcade-fight-move-2k26/lane-retargeter'
PRES = '/home/hatch/workspace/disk-clear-editor-build/out-preserved/lane-retargeter'
MAN = '/home/hatch/workspace/bannon-moveset-preview/stages/stage1b/manifest-main-7692.json'

SUPERSEDED = {'3F4D42E950B75DE4', '8747AFF0872088DF', '9BC5551FA59FB860',
              'A343801FA9893433', 'C67E01B1A3514C52', 'D58757125E448A96',
              'D58758125E448C49'}

with open(TREE) as f:
    tree = json.load(f)
repo = {e['path']: (e['sha'], e.get('size')) for e in tree['tree'] if e['type'] == 'blob'}
man = json.load(open(MAN))
man_sizes = {e['file']: e['bytes'] for e in man['entries']}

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

def delete_tree_verified(local_dir, prefix):
    global freed
    for fn in sorted(os.listdir(local_dir)):
        p = os.path.join(local_dir, fn)
        if not os.path.isfile(p):
            continue
        if fn in ('_retarget-log.json',):
            shutil.move(p, os.path.join(PRES, fn.replace('.json', f'_{os.path.basename(local_dir)}.json')))
            preserved.append(p)
            continue
        if not fn.endswith('.json'):
            skipped.append((p, 'non-json'))
            continue
        stem = fn[:-5]
        sha, size = blob_sha(p)
        rpath = prefix + fn
        got = repo.get(rpath)
        if got and got[0] == sha and got[1] == size:
            os.remove(p); deleted.append(p); freed += size
        elif stem in SUPERSEDED:
            # documented superseded intermediate; repo holds newer generation
            os.remove(p); deleted.append(p + ' [SUPERSEDED, repo has newer generation]'); freed += size
        else:
            skipped.append((p, f'no match: repo={got} local={sha},{size}'))

delete_tree_verified(os.path.join(BASE, 'clips/retargeted'), '')
delete_tree_verified(os.path.join(BASE, 'clips/retargeted-mixamo'), 'mixamo/')
delete_tree_verified(os.path.join(BASE, 'moves'), 'moves/')
delete_tree_verified(os.path.join(BASE, 'moves-mixamo'), 'mixamo/moves/')

# source clips: manifest name+size at delete time; metadata files by blob match
src = os.path.join(BASE, 'clips/source')
for fn in sorted(os.listdir(src)):
    p = os.path.join(src, fn)
    if not os.path.isfile(p):
        continue
    if fn in ('clips-manifest.json', 'decode-report.json', 'clip_conventions.json'):
        # pilot-only / not found in repo at the checked paths; preserve
        shutil.move(p, os.path.join(PRES, fn))
        preserved.append(p)
        continue
    if fn in ('clip-catalog.json', 'move-clip-linkage.json'):
        sha, size = blob_sha(p)
        rpath = fn  # top-level assets/moves/2k26/<fn> verified earlier by API
        # re-verify via the two known-good SHAs recorded in the session
        known = {'clip-catalog.json': 'cf01c0542839cb0b9c836a463c01b4041cf2d70a',
                 'move-clip-linkage.json': 'f92de02e69d30415b3557502d7b7cf03080fc58c'}
        if sha == known[fn]:
            os.remove(p); deleted.append(p); freed += size
        else:
            skipped.append((p, f'metadata sha changed: {sha}'))
        continue
    # clip files: manifest name+size
    if man_sizes.get(fn) == os.path.getsize(p):
        size = os.path.getsize(p)
        os.remove(p); deleted.append(p); freed += size
    else:
        skipped.append((p, f'not in manifest or size mismatch'))

print(f"deleted: {len(deleted)} files, {freed} bytes ({freed/1024:.0f} KB)")
print(f"preserved (moved): {len(preserved)} files")
print(f"skipped: {len(skipped)}")
for s in skipped:
    print('  SKIPPED', s)
for sub in ['clips/retargeted', 'clips/retargeted-mixamo', 'moves', 'moves-mixamo', 'clips/source']:
    d = os.path.join(BASE, sub)
    if os.path.isdir(d):
        print(f"remaining in {sub}: {os.listdir(d) if os.listdir(d) else '(empty)'}")
        if not os.listdir(d):
            os.rmdir(d)
            print('  removed empty dir', sub)
with open('/home/hatch/workspace/disk-clear-editor-build/batch5_retargeter.json', 'w') as f:
    json.dump({'deleted': len(deleted), 'freed_bytes': freed, 'freed_kb': freed // 1024,
               'preserved': preserved, 'skipped': [s[0] for s in skipped]}, f, indent=2)
