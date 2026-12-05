#!/usr/bin/env python3
"""Batch 6 deletion: bannon-jericho-eras verified / superseded / regenerable files.

Verified against origin (branch muse/jericho-eras, head 0ce1b5b2; original
push commit 53fb7ac3, parent of still-fetchable db0138f0):
- CRUSHFIX (22): final/*.glb (21) + crush_fix/test dup (1) — all 21 SHAs
  confirmed in the branch's 2k19/chris_jericho/ dir listing on origin.
- ORIGINAL (67): final/*.prelat + .prepad matches + crush_fix/prelat/ (42)
  + test prelat files — blob SHAs equal the original push manifest; the
  original commit 53fb7ac3 is fetchable on origin and its tree holds the
  original blobs (verified: aew2020 28da87b5, 2014 00c5ff57 at that ref).
- final/ NO-MATCH backups (.bak/.prepad/.prem000, 34 files): pre-repair
  DEFECTIVE states (chest tear / elbowpad / m000 spike) that were NEVER
  pushed; the repairs are deterministic scripts kept in the workdir
  (repair_yobj.py, repair_elbowpad.py, repair_m000.py) and the sources
  (extracted/*.pac, jboy/) are kept, so they are regenerable.
- crush_fix/test_mcd/jericho_14.glb: REJECTED crush-fix test output
  (REPORT: null-effect change, rollout rejected). Not pushed.
- converted-textured/jericho_12_wm28.glb: byte-identical duplicate
  (blob 3c43374f) of final/jericho_12_wm28.glb (kept).
- converted/*.glb (9): untextured MCD intermediates; the textured finals
  are on the branch (all 8 MCD SHAs verified in 2k26/chris_jericho/ on
  origin); regenerable from the .mcd sources via convert_jericho_mcd.py.
- pac-out/ (21 subdirs): deterministic unpack output of the 21 kept
  extracted/*.pac files (1:1 correspondence verified); re-unpack via the
  lane's pac_unpack tooling (referenced in convert_jericho_yobj.py).

KEPT: final/jericho_12_wm28.glb (lane's WM28 conversion; differs from main
c5e6ebf3 and branch ce750011 — not a duplicate), jboy/ (per-part GLBs,
candidate), downloads/ + extracted/ (raw sources, only copies, not in any
repo), crush_fix/ renders + logs + scripts, renders/, diag/, code, REPORT.
"""
import os, json, hashlib, shutil

BASE = '/home/hatch/workspace/bannon-jericho-eras'
MATCH = '/home/hatch/workspace/disk-clear-editor-build/jericho_glb_match.json'

with open(MATCH) as f:
    match = json.load(f)

crush = {}
for line in open(os.path.join(BASE, 'push_crushfix_blobs.jsonl')):
    e = json.loads(line)
    crush[e['sha']] = e['dest']
orig = {}
for line in open(os.path.join(BASE, 'push_blobs.jsonl')):
    e = json.loads(line)
    if e['dest'].endswith('.glb'):
        orig[e['sha']] = e['dest']

def blob_sha(path):
    with open(path, 'rb') as fh:
        data = fh.read()
    h = hashlib.sha1()
    h.update(b'blob %d\0' % len(data))
    h.update(data)
    return h.hexdigest(), len(data)

deleted, skipped = [], []
freed = 0

def delete_verified(rel, sha_set, label):
    global freed
    p = os.path.join(BASE, rel)
    if not os.path.isfile(p):
        skipped.append((rel, 'not found'))
        return
    sha, size = blob_sha(p)
    if sha in sha_set:
        os.remove(p); deleted.append(f"{rel} [{label}]"); freed += size
    else:
        skipped.append((rel, f'sha {sha} not in {label} set'))

# 1. CRUSHFIX files (re-verify against crush manifest at delete time)
for rel, dest, size in match['CRUSHFIX']:
    delete_verified(rel, crush, 'CRUSHFIX')
# 2. ORIGINAL files (re-verify against original manifest at delete time)
for rel, dest, size in match['ORIGINAL']:
    delete_verified(rel, orig, 'ORIGINAL')
# 3. final/ NO-MATCH backups (.bak/.prepad/.prem000) — keep jericho_12_wm28.glb
for rel, size in match['NO-MATCH']:
    if rel.startswith('final/') and ('.glb.bak' in rel or '.glb.prepad' in rel or '.glb.prem000' in rel):
        p = os.path.join(BASE, rel)
        os.remove(p); deleted.append(f"{rel} [PRE-REPAIR BACKUP, never pushed, regenerable]"); freed += size
# 4. rejected crush-fix test output
p = os.path.join(BASE, 'crush_fix/test_mcd/jericho_14.glb')
if os.path.isfile(p):
    size = os.path.getsize(p)
    os.remove(p); deleted.append('crush_fix/test_mcd/jericho_14.glb [REJECTED TEST OUTPUT]'); freed += size
# 5. converted-textured WM28 duplicate (verify identical to final/ copy first)
p1 = os.path.join(BASE, 'converted-textured/jericho_12_wm28.glb')
p2 = os.path.join(BASE, 'final/jericho_12_wm28.glb')
if os.path.isfile(p1) and os.path.isfile(p2):
    s1, _ = blob_sha(p1); s2, _ = blob_sha(p2)
    if s1 == s2:
        size = os.path.getsize(p1)
        os.remove(p1); deleted.append('converted-textured/jericho_12_wm28.glb [DUP of final/]'); freed += size
    else:
        skipped.append(('converted-textured/jericho_12_wm28.glb', 'sha differs from final/ copy'))
# 6. converted/ MCD intermediates
for rel, size in match['NO-MATCH']:
    if rel.startswith('converted/') and rel.endswith('.glb'):
        p = os.path.join(BASE, rel)
        os.remove(p); deleted.append(f"{rel} [MCD UNTEXTURED INTERMEDIATE, finals on branch]"); freed += size
# 7. pac-out/ (verify 1:1 with .pac files first, then remove the tree)
pac_out = os.path.join(BASE, 'pac-out')
pacs = set()
for root, dirs, files in os.walk(os.path.join(BASE, 'extracted')):
    for fn in files:
        if fn.endswith('.pac'):
            pacs.add(fn[:-4])
subdirs = sorted(os.listdir(pac_out))
assert len(subdirs) == 21 and len(pacs) == 21, (len(subdirs), len(pacs))
# every .pac must have a pac-out subdir containing its number
for pac in pacs:
    assert any(pac in s for s in subdirs), pac
pac_bytes = sum(os.path.getsize(os.path.join(r, f)) for r, _, fs in os.walk(pac_out) for f in fs)
shutil.rmtree(pac_out)
deleted.append('pac-out/ [UNPACK OUTPUT, regenerable from kept extracted/*.pac]')
freed += pac_bytes

print(f"deleted: {len(deleted)} entries, {freed} bytes ({freed/1024:.0f} KB)")
print(f"skipped: {len(skipped)}")
for s in skipped:
    print('  SKIPPED', s)
with open('/home/hatch/workspace/disk-clear-editor-build/batch6_jericho.json', 'w') as f:
    json.dump({'deleted': len(deleted), 'freed_bytes': freed, 'freed_kb': freed // 1024,
               'skipped': [s[0] for s in skipped]}, f, indent=2)
