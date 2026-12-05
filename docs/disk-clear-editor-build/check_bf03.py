#!/usr/bin/env python3
"""Verify bannon-decrypted/clips-animit out/ + landing/ vs origin.

- out/: decoded <HASH>.json files — cross-check name+size vs the stage1b
  manifest (manifest-main-7692.json, the record of main's clips-animit/).
- landing/: staged landing set — compare git blob SHA vs land_bf03_blobs.json
  (the BF03 lane's own record of what it landed on branch
  muse/animit-k26-clips, PR #231, commit b81e119a; 48/48 verified by lane).
  landing/ mirrors the repo layout (assets/moves/2k26/..., docs/..., etc.).
"""
import os, json, hashlib

BASE = '/home/hatch/workspace/bannon-decrypted/clips-animit'
MAN = '/home/hatch/workspace/bannon-moveset-preview/stages/stage1b/manifest-main-7692.json'

man = json.load(open(MAN))
man_sizes = {e['file']: e['bytes'] for e in man['entries']}

def blob_sha(path):
    with open(path, 'rb') as fh:
        data = fh.read()
    h = hashlib.sha1()
    h.update(b'blob %d\0' % len(data))
    h.update(data)
    return h.hexdigest(), len(data)

# --- out/ ---
out_dir = os.path.join(BASE, 'out')
out_match = out_nomatch = out_other = 0
out_match_bytes = 0
out_nomatch_list = []
for root, dirs, files in os.walk(out_dir):
    for fn in sorted(files):
        p = os.path.join(root, fn)
        if fn.endswith('.json') and len(fn) == 21 and fn[:-5].isalnum() and fn[:-5].isupper():
            # <16-hex>.json clip file
            if man_sizes.get(fn) == os.path.getsize(p):
                out_match += 1
                out_match_bytes += os.path.getsize(p)
            else:
                out_nomatch += 1
                out_nomatch_list.append((os.path.relpath(p, BASE), os.path.getsize(p), man_sizes.get(fn)))
        else:
            out_other += 1
print(f"out/: manifest name+size match={out_match} ({out_match_bytes//1024} KB), "
      f"no-match={out_nomatch}, other-files={out_other}")
for x in out_nomatch_list[:20]:
    print('  OUT-NOMATCH', x)

# --- landing/ ---
land = json.load(open(os.path.join(BASE, 'land_bf03_blobs.json')))
land_match = land_mismatch = land_missing = land_extra = 0
land_match_bytes = 0
land_mismatch_list = []
for dest, sha in sorted(land.items()):
    p = os.path.join(BASE, 'landing', dest)
    if not os.path.isfile(p):
        land_missing += 1
        continue
    lsha, size = blob_sha(p)
    if lsha == sha:
        land_match += 1
        land_match_bytes += size
    else:
        land_mismatch += 1
        land_mismatch_list.append((dest, lsha, sha, size))
# files in landing/ not in the manifest
landing_files = set()
for root, dirs, files in os.walk(os.path.join(BASE, 'landing')):
    for fn in files:
        landing_files.add(os.path.relpath(os.path.join(root, fn), os.path.join(BASE, 'landing')))
extra = sorted(landing_files - set(land.keys()))
print(f"landing/: blob-SHA match vs land_bf03_blobs.json = {land_match} "
      f"({land_match_bytes//1024} KB), mismatch={land_mismatch}, "
      f"missing={land_missing}, extra-not-in-manifest={len(extra)}")
for x in land_mismatch_list[:20]:
    print('  LAND-MISMATCH', x)
for x in extra[:20]:
    print('  LAND-EXTRA', x, os.path.getsize(os.path.join(BASE, 'landing', x)))
with open('/home/hatch/workspace/disk-clear-editor-build/bf03_check.json', 'w') as f:
    json.dump({'out_match': out_match, 'out_match_kb': out_match_bytes // 1024,
               'out_nomatch': [x[0] for x in out_nomatch_list],
               'land_match': land_match, 'land_match_kb': land_match_bytes // 1024,
               'land_mismatch': [x[0] for x in land_mismatch_list],
               'land_missing': land_missing, 'land_extra': extra}, f, indent=2)
