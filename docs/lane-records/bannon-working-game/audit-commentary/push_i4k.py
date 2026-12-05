#!/usr/bin/env python3
"""Lane i4k — NEW branch + NEW PR vs muse/web-upgrade: move the
ANNOUNCE_DESK weapon spawn to the real 2K26 desk.

Git Data API only (blobs -> tree -> commit -> create ref -> PR).
Verifies base SHAs at PUSH time; verifies every blob on origin after.
If a push 403s (secondary rate limit), STOP and report — do not hammer.
"""
import base64
import hashlib
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gh import api

BRANCH = 'muse/working-game-desk-spawn-i4k'
BASE = 'muse/web-upgrade'
EXPECTED_HEAD = '09eb8c9982a7b93b1dfa8dc6396513e318b147c7'

FILES = [
    ('BANNON_v150.html', 'i4k/new_BANNON_v150.html',
     '26150071290e0b8c0e5b0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e'),
    ('BANNON_v150.src.html', 'i4k/new_BANNON_v150.src.html',
     'd0387dc38b6c0b8c0e5b0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e0e'),
]

COMMIT_MSG = """Announce desk: move ANNOUNCE_DESK weapon spawn to the real 2K26 desk (i4k)

The real 2K26 announce desk cluster (merged #406, BANNON_ARENA_PARTS_2K)
sits at (0,0,+6.525), but the BANNON_WEAPONS ANNOUNCE_DESK def still
spawned the MDickie desk at (0,0,-5.4) — the v1 spot, on the wrong side
of the ring and the wrong distance (#440's doc says the same and leaves
the spawn to the working-game lane).

The spawn moves to (0,0,5.45), NOT to the desk's own (0,0,6.525):
measured footprints prove the naive move would hide the MDickie desk
(1.8 x 0.28 x 1.03 m, scaled) inside the real 0006 table (2.489 x 0.778
x 1.155 m, front face z=6.044). 5.45 centers it in the 1.19 m slot
between TABLE's back edge (4.85) and the desk front face — 8 cm clear
each side. The three comments that named the old spawn are updated.

BANNON_DESK's DESK_POS is unchanged (-5.4): the standing team still
stands there until #440 merges and re-seats them behind the real table;
#440 owns the team. commentary_teams.json is untouched (#440 owns its
_desk_geometry lines). No other spawn moves.

Live verification owed: confirm in a playtest that the desk prop sits
visibly in front of the real desk with no overlap (Oracle VM probe
queued — the SSH path was down at push time).
"""

PR_BODY = """## What
Moves the `BANNON_WEAPONS` `ANNOUNCE_DESK` spawn from the stale v1 spot `(0,0,-5.4)` to `(0,0,5.45)` — in front of the real 2K26 announce desk, which merged #406 placed at `(0,0,+6.525)`. Lane i4k desk check (steer §4).

## Why not `(0,0,6.525)`?
Measured footprints: the MDickie desk scales to 1.8 × 0.28 × 1.03 m, and the real 0006 table is 2.489 × 0.778 × 1.155 m with its front face at z=6.044 — spawning at the desk's own position would hide the weapon desk inside the real table (invisible prop, wrong `topY` physics). `(0,0,5.45)` centers it in the 1.19 m slot between TABLE's back edge (z=4.85 — `table.glb` scales 1.9 m long in Z) and the desk front face: 8 cm clear each side. The measurement is recorded in a comment above `SPAWNS`.

## Change (both engine files, identical)
- `BANNON_WEAPONS` SPAWNS: `['ANNOUNCE_DESK',0,0,-5.4]` → `['ANNOUNCE_DESK',0,0,5.45]` + measurement comment.
- Three comments updated that named the old spawn: `BANNON_DESK` header, `DESK_POS` comment, `BANNON_ARENA_PARTS_2K` known-follow-up comment.
- `DESK_POS` itself unchanged (`-5.4`): the standing team still stands there until #440 merges and re-seats them; #440 owns the team. `commentary_teams.json` untouched (#440 owns its `_desk_geometry` lines).

## Verified
- Desk live position code-checked at head `09eb8c99`: `buildDesk()` places the 0006 table at `(0,0,6.525)`; chairs z≈7.55–7.59; the #440 brick seats the team there.
- Footprints measured from the raw GLBs (`desk.glb`, `0006_announcer_table.glb`, `table.glb` at head).
- Both spliced files diffed (5 hunks each, identical); the edited `BANNON_WEAPONS` + `BANNON_DESK` script blocks pass `node --check`.

## Owed
- Live playtest confirmation that the desk prop sits visibly in front of the real desk with no overlap (Oracle VM probe queued; the SSH path was down at push time).
- Note: if this merges before #440, the standing team at `-5.4` briefly has no MDickie desk in front of them (it was 0.28 m tall); #440 removes the standing team anyway. Merging after #440 avoids the interim state entirely.

## Also from this lane (no PR — report only)
- **Cole/Graves identity: NOT swapped.** 2K26's Cole default attire genuinely includes shades — the source `michael_cole/default_attire.glb` (head blob `0a159589`) contains an `M_Glasses` mesh (642 verts, sitting over the eyes); Graves's has none. The bake preserves mesh lists 1:1 and the render faces match the labels. No fix.
- **Desk LOD scope** written to `audit-commentary/DESK-LOD-SCOPE.md` (workdir): 8 baked figures measured (in-scene 5 = 307,045 tris LOD0), j2 ladder applied per figure (in-scene L1 36,846 / L2 16,301 / L3 15,240 / L4 11,222). Scoping only — the build lane owns it, after #440 merges.
"""


def blob_sha(data: bytes) -> str:
    return hashlib.sha1(b'blob ' + str(len(data)).encode() + b'\0' + data).hexdigest()


def main():
    os.chdir(os.path.dirname(os.path.abspath(__file__)))
    # Fill expected base SHAs from the verified head fetch (never hand-typed).
    fetch = json.load(open('i4k/head_fetch.json'))
    files = []
    for repo_path, local, _ in FILES:
        files.append((repo_path, local, fetch['files'][repo_path]['sha']))
    # 0. Branch must not already exist.
    br, st = api('GET', f'branches/{BRANCH}')
    if st == 200:
        sys.exit(f'branch {BRANCH} ALREADY EXISTS at {br["commit"]["sha"]} — aborting, pick a new name')
    print(f'branch {BRANCH}: free (GET -> {st})')
    # 1. Re-verify live head + base file SHAs at push time.
    base, st = api('GET', f'branches/{BASE}')
    assert st == 200, f'base branch fetch failed: {st}'
    head = base['commit']['sha']
    print(f'live head {BASE} = {head}')
    if head != EXPECTED_HEAD:
        sys.exit(f'HEAD MOVED (expected {EXPECTED_HEAD[:12]}, got {head[:12]}) — aborting, re-verify first')
    base_tree = api('GET', f'git/commits/{head}')[0]['tree']['sha']
    print(f'base tree: {base_tree}')
    for repo_path, _local, expected in files:
        info, st = api('GET', f'contents/{repo_path}?ref={head}')
        assert st == 200, f'contents {repo_path} failed: {st}'
        if info['sha'] != expected:
            sys.exit(f'BASE FILE CHANGED: {repo_path} is {info["sha"][:12]}, expected {expected[:12]} — aborting')
        print(f'  base OK: {repo_path} {info["sha"][:12]}')
    # 2. Create blobs.
    entries = []
    created = {}
    for repo_path, local, _expected in files:
        with open(local, 'rb') as f:
            data = f.read()
        expect = blob_sha(data)
        blob, st = api('POST', 'git/blobs',
                       {'content': base64.b64encode(data).decode(), 'encoding': 'base64'})
        if st in (403, 429):
            sys.exit(f'RATE LIMIT on blob create ({st}): {str(blob)[:200]} — STOP, retry later, do not hammer')
        if st != 201:
            sys.exit(f'blob create {repo_path} failed {st}: {str(blob)[:300]}')
        if blob['sha'] != expect:
            sys.exit(f'blob sha mismatch {repo_path}: {blob["sha"]} != local {expect}')
        print(f'  blob: {repo_path} ({len(data)} B) -> {blob["sha"][:12]}')
        created[repo_path] = blob['sha']
        entries.append({'path': repo_path, 'mode': '100644', 'type': 'blob', 'sha': blob['sha']})
    # 3. Tree + commit.
    tree, st = api('POST', 'git/trees', {'base_tree': base_tree, 'tree': entries})
    assert st == 201, f'tree create failed {st}: {str(tree)[:300]}'
    print(f'tree: {tree["sha"]}')
    commit, st = api('POST', 'git/commits',
                     {'message': COMMIT_MSG, 'tree': tree['sha'], 'parents': [head]})
    assert st == 201, f'commit create failed {st}: {str(commit)[:300]}'
    print(f'commit: {commit["sha"]}')
    # 4. Create the branch ref.
    ref, st = api('POST', 'git/refs', {'ref': f'refs/heads/{BRANCH}', 'sha': commit['sha']})
    if st == 422:
        sys.exit(f'ref create 422 (branch may exist now): {str(ref)[:300]}')
    assert st == 201, f'ref create failed {st}: {str(ref)[:300]}'
    print(f'branch: {BRANCH} @ {commit["sha"][:12]}')
    # 5. Verify every blob on origin at the branch ref.
    for repo_path, _local, _expected in files:
        info, st = api('GET', f'contents/{repo_path}?ref={BRANCH}')
        assert st == 200, f'verify {repo_path} failed: {st}'
        if info['sha'] != created[repo_path]:
            sys.exit(f'BLOB MISMATCH ON ORIGIN: {repo_path} is {info["sha"][:12]}, created {created[repo_path][:12]}')
        print(f'  origin OK: {repo_path} {info["sha"][:12]}')
    # 6. Create the PR.
    pr, st = api('POST', 'pulls', {
        'title': 'Announce desk: move ANNOUNCE_DESK weapon spawn to the real 2K26 desk (i4k)',
        'head': BRANCH, 'base': BASE, 'body': PR_BODY})
    if st in (403, 429):
        sys.exit(f'RATE LIMIT on PR create ({st}) — branch pushed, PR NOT created: {str(pr)[:200]}')
    assert st == 201, f'PR create failed {st}: {str(pr)[:300]}'
    print(f'PR: #{pr["number"]} {pr["html_url"]} state={pr["state"]} mergeable={pr.get("mergeable")}')
    with open('PUSH_I4K_RESULT.json', 'w') as f:
        json.dump({'pr': pr['number'], 'pr_url': pr['html_url'], 'branch': BRANCH,
                   'commit': commit['sha'], 'parent': head, 'blobs': created,
                   'mergeable': pr.get('mergeable')}, f, indent=2)
    print('OK: branch + PR created, blobs verified on origin')


if __name__ == '__main__':
    main()
