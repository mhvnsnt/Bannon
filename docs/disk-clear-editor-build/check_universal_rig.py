#!/usr/bin/env python3
"""Match universal-rig local GLBs vs Bannon main assets/characters/ tree.

Repo tree (characters-tree.json, 140 blobs) vs every .glb under
bannon-working-game/universal-rig/ (wave subdirs). Match by blob SHA.
Also reports local basenames with no repo counterpart (NOT-IN main) and
repo blobs with no local counterpart.
"""
import os, json, hashlib
from collections import defaultdict

TREE = '/home/hatch/workspace/disk-clear-editor-build/characters-tree.json'
BASE = '/home/hatch/workspace/bannon-working-game/universal-rig'

with open(TREE) as f:
    tree = json.load(f)
repo_by_sha = {}
repo_by_base = defaultdict(list)
for e in tree['tree']:
    if e['type'] == 'blob':
        repo_by_sha[e['sha']] = (e['path'], e.get('size'))
        repo_by_base[os.path.basename(e['path'])].append((e['path'], e['sha'], e.get('size')))

def blob_sha(path):
    with open(path, 'rb') as fh:
        data = fh.read()
    h = hashlib.sha1()
    h.update(b'blob %d\0' % len(data))
    h.update(data)
    return h.hexdigest(), len(data)

matched, mismatch, notin, broken_links, symlinks = [], [], [], [], []
total_matched = 0
for root, dirs, files in os.walk(BASE):
    for fn in sorted(files):
        if not fn.endswith('.glb'):
            continue
        p = os.path.join(root, fn)
        rel = os.path.relpath(p, BASE)
        if os.path.islink(p):
            if not os.path.exists(p):
                broken_links.append((rel, os.readlink(p)))
                continue
            symlinks.append((rel, os.readlink(p)))
        sha, size = blob_sha(p)
        if sha in repo_by_sha:
            matched.append((rel, repo_by_sha[sha][0], size))
            total_matched += size
        else:
            # same basename in repo but different sha?
            cands = repo_by_base.get(fn, [])
            if cands:
                mismatch.append((rel, size, cands))
            else:
                notin.append((rel, size))
print(f"matched (in main, exact blob): {len(matched)} files, {total_matched} bytes ({total_matched//1024} KB)")
for m in matched:
    print('  MATCH', m)
print(f"same basename in main but DIFFERENT sha: {len(mismatch)}")
for rel, size, cands in mismatch:
    print('  DIFF', rel, size, 'repo:', cands)
print(f"NOT in main (no basename match): {len(notin)} files, {sum(s for _, s in notin)//1024} KB")
for rel, size in notin:
    print('  NOT-IN', rel, size)
print(f"broken symlinks: {len(broken_links)}")
for rel, target in broken_links:
    print('  BROKEN-LINK', rel, '->', target)
print(f"valid symlinks (hash = target content; deleting frees ~0): {len(symlinks)}")
for rel, target in symlinks:
    print('  SYMLINK', rel, '->', target)
with open('/home/hatch/workspace/disk-clear-editor-build/universal_rig_match.json', 'w') as f:
    json.dump({'matched': matched, 'mismatch': [(r, s, c) for r, s, c in mismatch],
               'notin': notin, 'broken_links': broken_links, 'symlinks': symlinks}, f, indent=2)
