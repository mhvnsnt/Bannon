#!/usr/bin/env python3
"""Full blob-SHA verification of stage1/out/ retargeted clips vs Bannon main.

Local plain subdirs (grapples_a, grapples_b, other, strikes, submissions, dives)
map to repo assets/moves/2k26/clips-animit-retargeted/<HASH>.json.
Local *-mixamo subdirs map to .../clips-animit-retargeted/mixamo/<HASH>.json.
Tree JSON was fetched from the GitHub API (git/trees, recursive, not truncated).
"""
import os, json, hashlib, sys

TREE = '/home/hatch/workspace/disk-clear-editor-build/retargeted-tree.json'
OUT = '/home/hatch/workspace/bannon-moveset-preview/stages/stage1/out'

with open(TREE) as f:
    tree = json.load(f)
repo = {e['path']: (e['sha'], e.get('size')) for e in tree['tree'] if e['type'] == 'blob'}
print(f"repo blobs in clips-animit-retargeted tree: {len(repo)}")

def blob_sha(path):
    with open(path, 'rb') as fh:
        data = fh.read()
    h = hashlib.sha1()
    h.update(b'blob %d\0' % len(data))
    h.update(data)
    return h.hexdigest(), len(data)

matched, mismatch, missing, nonjson = [], [], [], []
total_bytes_matched = 0
for sub in sorted(os.listdir(OUT)):
    d = os.path.join(OUT, sub)
    if not os.path.isdir(d):
        continue
    is_mixamo = sub.endswith('-mixamo')
    for fn in sorted(os.listdir(d)):
        p = os.path.join(d, fn)
        if not os.path.isfile(p):
            continue
        if not fn.endswith('.json'):
            nonjson.append(p)
            continue
        if fn.startswith('_retarget'):
            nonjson.append(p + ' (log, excluded from repo check)')
            continue
        sha, size = blob_sha(p)
        rpath = ('mixamo/' if is_mixamo else '') + fn
        got = repo.get(rpath)
        if got is None:
            missing.append((p, rpath, sha, size))
        elif got[0] == sha and got[1] == size:
            matched.append(p)
            total_bytes_matched += size
        else:
            mismatch.append((p, rpath, sha, size, got))

print(f"matched: {len(matched)} files, {total_bytes_matched} bytes ({total_bytes_matched/1024:.0f} KB)")
print(f"mismatch: {len(mismatch)}")
for m in mismatch[:20]:
    print('  MISMATCH', m)
print(f"missing from repo: {len(missing)}")
for m in missing[:20]:
    print('  MISSING', m)
print(f"non-json / log files in out/: {len(nonjson)}")
for n in nonjson[:20]:
    print('  NONJSON', n)
# repo files with no local counterpart (informational)
local_rpaths = set()
for sub in sorted(os.listdir(OUT)):
    d = os.path.join(OUT, sub)
    if not os.path.isdir(d):
        continue
    is_mixamo = sub.endswith('-mixamo')
    for fn in sorted(os.listdir(d)):
        if fn.endswith('.json') and not fn.startswith('_retarget'):
            local_rpaths.add(('mixamo/' if is_mixamo else '') + fn)
extra = [r for r in repo if r not in local_rpaths]
print(f"repo files with no local stage1/out counterpart: {len(extra)} (e.g. moves/, manifests)")
print('  sample extra:', extra[:10])
with open('/home/hatch/workspace/disk-clear-editor-build/stage1_out_check.json', 'w') as f:
    json.dump({'matched': len(matched), 'matched_bytes': total_bytes_matched,
               'mismatch': [m[0] for m in mismatch], 'missing': [m[0] for m in missing],
               'nonjson': nonjson, 'repo_extra': len(extra)}, f, indent=2)
