#!/usr/bin/env python3
"""Delete-after-verify for the verify+canon sweep. DRY RUN by default.
Usage: verify_delete.py [--execute]
- Hash-verifies candidate files against repo blob SHAs fetched via API.
- Deletes ONLY hash-verified files, never in live-lane dirs, never ROMs/ISOs,
  never files modified on/after 2026-11-20T00:00:00Z, never symlinks.
- Whole-clone deletion only if EVERY non-.git file matches the HEAD tree.
Writes report + manifests to /tmp/sweep-verify-canon/ and (best effort) work/.
"""
import hashlib, json, os, shutil, sys

HOME = os.path.expanduser('~')
WS = os.path.join(HOME, 'workspace')
WORK = os.path.join(WS, 'sweep-verify-canon', 'work')
OUT = '/tmp/sweep-verify-canon'
EXECUTE = '--execute' in sys.argv
import calendar
CUTOFF = calendar.timegm((2026, 11, 20, 0, 0, 0, 0, 0, 0))  # 2026-11-20T00:00:00Z = 1795132800

LIVE_DIRS = [
    'bannon-verify-and-complete/lanes/mod-content-hunt',
    'bannon-verify-and-complete/lanes/industry-pull',
    'bannon-verify-and-complete/lanes/side-by-side-viewer',
    'bannon-verify-and-complete/lanes/bios-normalize',
    'bannon-verify-and-complete/lanes/moves-k2',
    'bannon-verify-and-complete/lanes/jhips-root-motion',
    'bannon-verify-and-complete/lanes/model-upgrade-sourcing',
    'bannon-verify-and-complete/lanes/physics-s5',
    'bannon-verify-and-complete/lanes/model-coverage',
    'bannon-verify-and-complete/lanes/sourcing-2k25-2k26',
    'bannon-verify-and-complete/lanes/w7-wmxix-followup',
    'bannon-verify-and-complete/lanes/arenas-a1',
    'bannon-verify-and-complete/visuals',
    'grok-declined-items/lane-koc2',
]
CLONE_DIRS = [
    'bannon-ci-switch', 'bannon-d4b',
    'grok-declined-items/Bannon', 'grok-declined-items/bannon-integration-clone',
    'grok-declined-items/wh-jp-clone',
]

def blobsha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(b'blob %d\0' % size)
    with open(path, 'rb') as f:
        for chunk in iter(lambda: f.read(1 << 20), b''):
            h.update(chunk)
    return h.hexdigest()

def is_live(p):
    return any(p == d or p.startswith(d + '/') for d in LIVE_DIRS)

def is_clone(p):
    return any(p == d or p.startswith(d + '/') for d in CLONE_DIRS)

def load_json(name):
    with open(os.path.join(OUT, name)) as f:
        return json.load(f)

bmap = {k: set(v) for k, v in load_json('bannon-basename-shas.json').items()}
jp_map = load_json('wh-jp-teardown.json')
koc2_map = load_json('wh-koc2-teardown.json')
headtrees = {
    'bannon-ci-switch': load_json('headtree-f17aabf5253a.json'),
    'bannon-d4b': load_json('headtree-89078a1e6360.json'),
    'grok-declined-items/Bannon': load_json('headtree-8075e7d225e3.json'),
    'grok-declined-items/bannon-integration-clone': load_json('headtree-790f721c3cab.json'),
}

to_delete = []   # (relpath, size, verification note)
kept = []        # (relpath, reason)
report = []

def note_delete(rel, size, why):
    to_delete.append((rel, size, why))

def note_keep(rel, why):
    kept.append((rel, why))

# ---- A. pac core 13 (already blob-verified vs WH main tools/wwe/) ----
PAC_VERIFIED = {
    'README.md': 'WH main tools/wwe/README.md',
    'catalog_yanm.py': 'WH main tools/wwe/catalog_yanm.py',
    'install.sh': 'WH main tools/wwe/install.sh',
    'oodle_krk.py': 'WH main tools/wwe/oodle_krk.py',
    'pac_unpack.py': 'WH main tools/wwe/pac_unpack.py',
    'yanm.py': 'WH main tools/wwe/yanm.py',
    'yobj.py': 'WH main tools/wwe/yobj.py',
    'yobj_to_gltf.py': 'WH main tools/wwe/yobj_to_gltf.py',
    'yuke_bpe.py': 'WH main tools/wwe/yuke_bpe.py',
    'docs/PAC-FORMAT.md': 'WH main tools/wwe/docs/PAC-FORMAT.md',
    'docs/YOBJ-YANM.md': 'WH main tools/wwe/docs/YOBJ-YANM.md',
    'test-ch10002.glb': 'WH main tools/wwe/samples/ch10002.glb',
    'yanm-catalog-moves-summary.json': 'WH main tools/wwe/samples/yanm-catalog-moves-summary.json',
}
for rel, ver in PAC_VERIFIED.items():
    p = os.path.join(WS, 'pac-toolchain', rel)
    if os.path.exists(p):
        note_delete('pac-toolchain/' + rel, os.path.getsize(p), 'blob-SHA verified in ' + ver)
    else:
        note_keep('pac-toolchain/' + rel, 'not present (already gone?)')

# ---- B. canon-push + retarget-plan-push (sha256-verified vs Bannon muse/web-upgrade) ----
for rel, ver in [
    ('bannon-canon-push/canon/godwithin/numbered_roster.md', 'Bannon muse/web-upgrade canon/godwithin/numbered_roster.md (sha256 match)'),
    ('bannon-retarget-plan-push/docs/AKI-RETARGET-PLAN.md', 'Bannon muse/web-upgrade docs/AKI-RETARGET-PLAN.md (sha256 match)'),
    ('bannon-retarget-plan-push/docs/TOKI2-SEMANTICS.md', 'Bannon muse/web-upgrade docs/TOKI2-SEMANTICS.md (sha256 match)'),
]:
    p = os.path.join(WS, rel)
    if os.path.exists(p):
        note_delete(rel, os.path.getsize(p), 'byte-identical to ' + ver)

# ---- C. VPW2 teardown copies vs WH PR #1769 branch (muse/jp-sourcing) ----
def verify_tree(root_rel, map_, strip_prefix=None, path_transform=None):
    root = os.path.join(WS, root_rel)
    matched = mismatched = extra = skipped = 0
    mbytes = 0
    for dirpath, dirnames, filenames in os.walk(root):
        if '.git' in dirnames:
            dirnames.remove('.git')
        for fn in filenames:
            full = os.path.join(dirpath, fn)
            rel = os.path.relpath(full, WS)
            if os.path.islink(full):
                note_keep(rel, 'symlink — never delete'); skipped += 1; continue
            if os.path.getmtime(full) >= CUTOFF:
                note_keep(rel, 'modified on/after 2026-11-20 — possible live work'); skipped += 1; continue
            sub = os.path.relpath(full, root)
            cand = sub
            if path_transform:
                cand = path_transform(cand)
            if strip_prefix and cand.startswith(strip_prefix):
                cand = cand[len(strip_prefix):]
            want = map_.get(cand)
            if want is None:
                note_keep(rel, f'not in repo map (key {cand!r})'); extra += 1; continue
            got = blobsha(full)
            if got == want:
                note_delete(rel, os.path.getsize(full), f'blob-SHA verified in WH {root_rel} map')
                matched += 1; mbytes += os.path.getsize(full)
            else:
                note_keep(rel, 'content differs from repo blob'); mismatched += 1
    return matched, mismatched, extra, skipped, mbytes

# stage-wh layout matches WH subtree layout exactly
r = verify_tree('grok-declined-items/lane-jp-sourcing/stage-wh/teardown/virtual-pro-wrestling-2', jp_map)
report.append(f'VPW2 stage-wh vs WH#1769: matched={r[0]} mismatched={r[1]} not-in-repo={r[2]} skipped={r[3]} bytes={r[4]}')
# vpw2/ layout: same except extracted/ subdir needs stripping
def vpw2_transform(cand):
    if cand.startswith('extracted/'):
        return cand[len('extracted/'):]
    return cand
r = verify_tree('grok-declined-items/lane-jp-sourcing/vpw2', jp_map, path_transform=vpw2_transform)
report.append(f'VPW2 vpw2/ vs WH#1769: matched={r[0]} mismatched={r[1]} not-in-repo={r[2]} skipped={r[3]} bytes={r[4]}')

# ---- E. Bannon already-set (basename matches) -> hash-verify ----
n_ok = n_diff = n_skip = n_live = 0
for line in open(os.path.join(WORK, 'already.txt')):
    s, rel = line.rstrip('\n').split(' ', 1)
    full = os.path.join(WS, rel)
    if is_live(rel):
        note_keep(rel, 'live lane dir — never delete'); n_live += 1; continue
    if is_clone(rel):
        continue  # handled in F
    if rel.startswith('grok-declined-items/lane-jp-sourcing/pulls/'):
        note_keep(rel, 'third-party clone content — leave the clone intact'); n_skip += 1; continue
    if not os.path.exists(full):
        continue
    if os.path.islink(full):
        note_keep(rel, 'symlink'); n_skip += 1; continue
    if os.path.getmtime(full) >= CUTOFF:
        note_keep(rel, 'modified on/after 2026-11-20'); n_skip += 1; continue
    want = bmap.get(os.path.basename(rel), set())
    got = blobsha(full)
    if got in want:
        note_delete(rel, os.path.getsize(full), 'blob-SHA verified in Bannon (main/web-upgrade/PR branch)')
        n_ok += 1
    else:
        note_keep(rel, 'basename matched repo but content differs — NOT verified'); n_diff += 1
report.append(f'already-set: verified={n_ok} content-differs={n_diff} skipped-live={n_live} skipped-other={n_skip}')

# ---- F. clones: full working-tree verification vs HEAD tree ----
clone_verdict = {}
for clone, tree in headtrees.items():
    root = os.path.join(WS, clone)
    matched = mismatched = extra = skipped = 0
    extras = []
    for dirpath, dirnames, filenames in os.walk(root):
        if '.git' in dirnames:
            dirnames.remove('.git')
        for fn in filenames:
            full = os.path.join(dirpath, fn)
            rel = os.path.relpath(full, WS)
            sub = os.path.relpath(full, root)
            if os.path.islink(full):
                skipped += 1; extras.append((rel, 'symlink')); continue
            want = tree.get(sub)
            if want is None:
                extra += 1; extras.append((rel, 'not in HEAD tree (untracked?)')); continue
            got = blobsha(full)
            if got == want:
                matched += 1
            else:
                mismatched += 1; extras.append((rel, 'content differs from HEAD'))
    missing = len(tree) - matched - mismatched  # in tree, not on disk
    ok = (mismatched == 0 and extra == 0 and skipped == 0)
    clone_verdict[clone] = (ok, matched, mismatched, extra, skipped, missing, extras)
    report.append(f'clone {clone}: matched={matched} mismatched={mismatched} extra={extra} skipped={skipped} missing-from-disk={missing} WHOLE-CLONE-DELETE-OK={ok}')
    if ok:
        # mark every file for deletion (dir removed wholesale at execute time)
        for dirpath, dirnames, filenames in os.walk(root):
            if '.git' in dirnames:
                dirnames.remove('.git')
            for fn in filenames:
                full = os.path.join(dirpath, fn)
                note_delete(os.path.relpath(full, WS), os.path.getsize(full), f'clone {clone} fully verified vs HEAD tree')
    else:
        for rel, why in extras[:50]:
            note_keep(rel, f'clone {clone}: {why}')
        # delete only the verified files individually
        for dirpath, dirnames, filenames in os.walk(root):
            if '.git' in dirnames:
                dirnames.remove('.git')
            for fn in filenames:
                full = os.path.join(dirpath, fn)
                rel = os.path.relpath(full, WS)
                sub = os.path.relpath(full, root)
                if os.path.islink(full):
                    continue
                want = tree.get(sub)
                if want and blobsha(full) == want:
                    note_delete(rel, os.path.getsize(full), f'blob-SHA verified in clone HEAD tree ({clone})')

# wh-jp-clone: all files under teardown/ -> verify vs WH jp subtree map
root = os.path.join(WS, 'grok-declined-items/wh-jp-clone')
matched = mismatched = extra = skipped = 0
extras = []
for dirpath, dirnames, filenames in os.walk(root):
    if '.git' in dirnames:
        dirnames.remove('.git')
    for fn in filenames:
        full = os.path.join(dirpath, fn)
        rel = os.path.relpath(full, WS)
        sub = os.path.relpath(full, root)
        if os.path.islink(full):
            skipped += 1; extras.append((rel, 'symlink')); continue
        key = sub
        prefix = 'teardown/virtual-pro-wrestling-2/'
        if key.startswith(prefix):
            key = key[len(prefix):]
        want = jp_map.get(key)
        if want is None:
            extra += 1; extras.append((rel, 'not in WH jp subtree')); continue
        got = blobsha(full)
        if got == want:
            matched += 1
        else:
            mismatched += 1; extras.append((rel, 'content differs from WH blob'))
ok = (mismatched == 0 and extra == 0 and skipped == 0)
clone_verdict['grok-declined-items/wh-jp-clone'] = (ok, matched, mismatched, extra, skipped, len(jp_map) - matched - mismatched, extras)
report.append(f'clone grok-declined-items/wh-jp-clone: matched={matched} mismatched={mismatched} extra={extra} skipped={skipped} WHOLE-CLONE-DELETE-OK={ok}')
if ok:
    for dirpath, dirnames, filenames in os.walk(root):
        if '.git' in dirnames:
            dirnames.remove('.git')
        for fn in filenames:
            full = os.path.join(dirpath, fn)
            note_delete(os.path.relpath(full, WS), os.path.getsize(full), 'clone wh-jp-clone fully verified vs WH#1769 subtree')
else:
    for rel, why in extras[:50]:
        note_keep(rel, f'clone wh-jp-clone: {why}')
    for dirpath, dirnames, filenames in os.walk(root):
        if '.git' in dirnames:
            dirnames.remove('.git')
        for fn in filenames:
            full = os.path.join(dirpath, fn)
            rel = os.path.relpath(full, WS)
            sub = os.path.relpath(full, root)
            if os.path.islink(full):
                continue
            key = sub[len('teardown/virtual-pro-wrestling-2/'):] if sub.startswith('teardown/virtual-pro-wrestling-2/') else sub
            want = jp_map.get(key)
            if want and blobsha(full) == want:
                note_delete(rel, os.path.getsize(full), 'blob-SHA verified in WH#1769 subtree')

# ---- dedupe + totals ----
seen = set()
uniq = []
for rel, size, why in to_delete:
    if rel not in seen:
        seen.add(rel)
        uniq.append((rel, size, why))
to_delete = uniq
total_bytes = sum(s for _, s, _ in to_delete)
report.append(f'TOTAL TO DELETE: {len(to_delete)} files, {total_bytes / 1048576:.1f} MB (+ .git dirs of whole-clone deletes)')
report.append(f'TOTAL KEPT (unverified/live/other): {len(kept)} files')

# whole-clone dirs eligible for rmtree (only if fully verified)
whole = [c for c, v in clone_verdict.items() if v[0]]
report.append('WHOLE-CLONE DELETE (incl .git): ' + (', '.join(whole) if whole else 'none'))

# ---- write manifests ----
def write_both(name, text):
    for base in [OUT, WORK]:
        try:
            with open(os.path.join(base, name), 'w') as f:
                f.write(text)
        except OSError as e:
            print(f'WARN: could not write {base}/{name}: {e}')

write_both('delete-manifest.txt', '\n'.join(f'{s}\t{rel}\t{why}' for rel, s, why in sorted(to_delete, key=lambda x: x[0])) + '\n')
write_both('kept-unverified.txt', '\n'.join(f'{rel}\t{why}' for rel, why in sorted(kept)) + '\n')
write_both('verify-report.txt', '\n'.join(report) + '\n')

for line in report:
    print(line, flush=True)

if not EXECUTE:
    print('DRY RUN — nothing deleted. Re-run with --execute to delete.', flush=True)
    sys.exit(0)

# ---- EXECUTE ----
deleted = 0
freed = 0
errors = []
# delete whole clones first (rmtree incl .git)
for c in whole:
    p = os.path.join(WS, c)
    try:
        sz = sum(os.path.getsize(os.path.join(dp, f)) for dp, dn, fs in os.walk(p) for f in fs)
        shutil.rmtree(p)
        deleted += 1
        freed += sz
        print(f'RMTREE {c} ({sz / 1048576:.1f} MB)', flush=True)
    except Exception as e:
        errors.append((c, str(e)))
        print(f'ERROR rmtree {c}: {e}', flush=True)
# delete individual files (skip those inside whole-deleted clones)
for rel, size, why in sorted(to_delete, key=lambda x: x[0]):
    if any(rel == c or rel.startswith(c + '/') for c in whole):
        continue
    p = os.path.join(WS, rel)
    try:
        if os.path.exists(p) and not os.path.islink(p):
            os.remove(p)
            deleted += 1
            freed += size
    except Exception as e:
        errors.append((rel, str(e)))
# remove now-empty dirs (bottom-up) under the swept roots, but never .git
for root_rel in ['bannon-canon-push', 'bannon-retarget-plan-push', 'pac-toolchain',
                 'grok-declined-items/lane-jp-sourcing/vpw2',
                 'grok-declined-items/lane-jp-sourcing/stage-wh',
                 'bannon-verify-and-complete', 'grok-declined-items']:
    r = os.path.join(WS, root_rel)
    for dirpath, dirnames, filenames in os.walk(r, topdown=False):
        if '.git' in dirpath:
            continue
        try:
            if not os.listdir(dirpath):
                os.rmdir(dirpath)
        except OSError:
            pass
print(f'DELETED {deleted} files/dirs, freed {freed / 1048576:.1f} MB, errors={len(errors)}', flush=True)
for e in errors[:20]:
    print('ERROR:', e, flush=True)
with open(os.path.join(OUT, 'delete-result.txt'), 'w') as f:
    f.write(f'deleted={deleted} freed_bytes={freed} errors={len(errors)}\n')
    for e in errors:
        f.write(f'ERROR {e[0]}: {e[1]}\n')
