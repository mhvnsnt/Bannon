#!/usr/bin/env python3
"""Verify lane-retargeter outputs vs Bannon main (retargeted tree, already fetched).

- clips/retargeted/<hash>.json       -> clips-animit-retargeted/<hash>.json
- clips/retargeted-mixamo/<hash>.json -> clips-animit-retargeted/mixamo/<hash>.json
- moves/<moveId>.json                -> clips-animit-retargeted/moves/<moveId>.json
- moves-mixamo/<moveId>.json         -> clips-animit-retargeted/mixamo/moves/<moveId>.json
- clips/retargeted/clips-manifest.json -> clips-animit-retargeted/clips-manifest.json
Full blob-SHA + size comparison against retargeted-tree.json.
"""
import os, json, hashlib

TREE = '/home/hatch/workspace/disk-clear-editor-build/retargeted-tree.json'
BASE = '/home/hatch/workspace/arcade-fight-move-2k26/lane-retargeter'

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

checks = [
    ('clips/retargeted', ''),
    ('clips/retargeted-mixamo', 'mixamo/'),
    ('moves', 'moves/'),
    ('moves-mixamo', 'mixamo/moves/'),
]
total_matched = 0
total_bytes = 0
for local_sub, prefix in checks:
    d = os.path.join(BASE, local_sub)
    matched, mismatch, missing, other = [], [], [], []
    for fn in sorted(os.listdir(d)):
        p = os.path.join(d, fn)
        if not os.path.isfile(p):
            continue
        if fn in ('_retarget-log.json',):
            other.append((p, 'log'))
            continue
        sha, size = blob_sha(p)
        rpath = prefix + fn
        got = repo.get(rpath)
        if got is None:
            missing.append((p, rpath))
        elif got[0] == sha and got[1] == size:
            matched.append(p)
            total_bytes += size
        else:
            mismatch.append((p, rpath, sha, size, got))
    print(f"{local_sub}: matched={len(matched)} mismatch={len(mismatch)} missing={len(missing)} other={len(other)}")
    for m in mismatch[:10]:
        print('  MISMATCH', m)
    for m in missing[:10]:
        print('  MISSING', m)
    for o in other[:10]:
        print('  OTHER', o)
    total_matched += len(matched)
print(f"TOTAL matched: {total_matched} files, {total_bytes} bytes ({total_bytes/1024:.0f} KB)")
with open('/home/hatch/workspace/disk-clear-editor-build/retargeter_check.json', 'w') as f:
    json.dump({'matched': total_matched, 'matched_bytes': total_bytes}, f, indent=2)
