#!/usr/bin/env python3
"""Fast executor: deletes files listed in the dry-run delete-manifest.txt.
Safety: skips any file whose size differs from the manifest or whose mtime is
newer than the manifest itself (modified after verification). Whole-clone
rmtree for the 4 fully-verified Bannon clones. No re-hashing.
"""
import os, shutil, sys

HOME = os.path.expanduser('~')
WS = os.path.join(HOME, 'workspace')
OUT = '/tmp/sweep-verify-canon'
MANIFEST = os.path.join(OUT, 'delete-manifest.txt')
WHOLE = ['bannon-ci-switch', 'bannon-d4b',
         'grok-declined-items/Bannon', 'grok-declined-items/bannon-integration-clone']

ref_mtime = os.path.getmtime(MANIFEST)
print(f'manifest mtime (verification time): {ref_mtime}', flush=True)

entries = []
for line in open(MANIFEST):
    parts = line.rstrip('\n').split('\t')
    if len(parts) >= 2:
        entries.append((int(parts[0]), parts[1]))
print(f'manifest entries: {len(entries)}', flush=True)

deleted = skipped = errors = 0
freed = 0
# whole clones first
for c in WHOLE:
    p = os.path.join(WS, c)
    if not os.path.isdir(p):
        print(f'clone already gone: {c}', flush=True)
        continue
    sz = 0
    for dp, dn, fs in os.walk(p):
        for f in fs:
            try:
                sz += os.path.getsize(os.path.join(dp, f))
            except OSError:
                pass
    try:
        shutil.rmtree(p)
        print(f'RMTREE {c} ({sz / 1048576:.1f} MB)', flush=True)
        freed += sz
        deleted += 1
    except Exception as e:
        print(f'ERROR rmtree {c}: {e}', flush=True)
        errors += 1

for size, rel in entries:
    if any(rel == c or rel.startswith(c + '/') for c in WHOLE):
        continue
    p = os.path.join(WS, rel)
    try:
        st = os.lstat(p)
    except FileNotFoundError:
        continue
    except OSError as e:
        print(f'ERROR stat {rel}: {e}', flush=True)
        errors += 1
        continue
    if st.st_size != size or st.st_mtime > ref_mtime:
        skipped += 1
        continue
    try:
        os.remove(p)
        deleted += 1
        freed += size
    except Exception as e:
        print(f'ERROR remove {rel}: {e}', flush=True)
        errors += 1

# remove now-empty dirs bottom-up (never .git)
for root_rel in ['bannon-canon-push', 'bannon-retarget-plan-push',
                 'grok-declined-items/lane-jp-sourcing/vpw2',
                 'grok-declined-items/lane-jp-sourcing/stage-wh',
                 'grok-declined-items/wh-jp-clone',
                 'bannon-verify-and-complete', 'grok-declined-items']:
    r = os.path.join(WS, root_rel)
    if not os.path.isdir(r):
        continue
    for dirpath, dirnames, filenames in os.walk(r, topdown=False):
        if '.git' in dirpath.split(os.sep):
            continue
        try:
            if not os.listdir(dirpath):
                os.rmdir(dirpath)
        except OSError:
            pass

print(f'DONE deleted={deleted} skipped-changed={skipped} errors={errors} freed={freed / 1048576:.1f} MB', flush=True)
with open(os.path.join(OUT, 'delete-result.txt'), 'w') as f:
    f.write(f'deleted={deleted} skipped_changed={skipped} errors={errors} freed_bytes={freed}\n')
