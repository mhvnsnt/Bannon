#!/usr/bin/env python3
"""Lane i4g — NEW branch + NEW PR vs muse/web-upgrade with the desk seat fix.

PR #371 already MERGED (2026-11-22T19:57:54Z) — do NOT touch its branch.
New branch muse/working-game-commentary-desk-fix off live head 3e65f2ab.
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

BRANCH = 'muse/working-game-commentary-desk-fix'
BASE = 'muse/web-upgrade'
EXPECTED_HEAD = '3e65f2ab738e2092cc42db92bf7c7c60ca4258ad'

FILES = [
    ('BANNON_v150.html', 'BANNON_v150.html', '72ebf50cde5c80994d0303bc81545ec0fa75b30d'),
    ('BANNON_v150.src.html', 'BANNON_v150.src.html', 'fb5bafea4236699a71e4a50b382a232336e21c39'),
]

COMMIT_MSG = """Commentary desk: normalize JSON seat fields so desk GLBs load (i4g)

The desk module read key/url/label/height off the seat defs, but
assets/data/commentary_teams.json seats carry bannon_key/model_url/
working_label/height_m — so Cole/Graves had url undefined, their GLBs
never loaded, and the seats stayed procedural. seatDefs() now maps each
JSON seat to the module's field names (with fallbacks for either shape),
so the real 2K26 Cole/Graves GLBs and Callahan's switching suit GLBs load.

Deploy check (Claude #355 rule): the JSON path and all four desk GLB URLs
are LITERAL in the engine HTML (fetch + FALLBACK_SEATS), so both
build_deploy_tree.py (REF_RE) and bundle_apk_assets.cjs (JSON matchAll /
wired-model scan) already ship them — no WHOLE_DIRS change needed, and
assets/data as a whole (~9 MB of reference/audit JSON) is deliberately
not added.

No change to commentary_teams.json or the seat/role data. Ash Lane +
Brutal Fist stay unassigned under _ash_brutal. Cody Callahan is the book
character (CODY_CALLAHAN), not Cody Rhodes (charId 1025).
"""

PR_BODY = """## What
Re-splice of the i4c seat-normalization fix onto the current `muse/web-upgrade` head (3e65f2ab). PR #371 landed the desk; this fixes the field-name mismatch it shipped with: the module read `key/url/label/height` but `assets/data/commentary_teams.json` seats use `bannon_key/model_url/working_label/height_m`, so Cole/Graves had `url` undefined, their GLBs never loaded, and the seats stayed procedural.

## Change
- `BANNON_v150.html` + `BANNON_v150.src.html`: `seatDefs()` normalizes each JSON seat to the module's field names (fallbacks for either shape); `switch` passes through so Callahan's sober/stressed suit attires keep working.

## Verified
- FIXED module diffed against the live JSON at head 3e65f2ab: all 3 seats normalize (Cole 2K26 GLB, Callahan sober + switch attires, Graves 2K26 GLB).
- Deploy check (Claude #355): JSON path + all 4 desk GLB URLs are literal in the engine HTML, so both `build_deploy_tree.py` and `bundle_apk_assets.cjs` already ship them — no `WHOLE_DIRS` change. `assets/data` as a whole is ~9 MB of reference/audit JSON and is deliberately not added.
- No change to `commentary_teams.json`. Ash Lane + Brutal Fist stay unassigned under `_ash_brutal` (pending Mars). Cody Callahan = book character, not Rhodes charId 1025.
- Live probe (`probe_desk.cjs`) to follow after merge/deploy.
"""


def blob_sha(data: bytes) -> str:
    return hashlib.sha1(b'blob ' + str(len(data)).encode() + b'\0' + data).hexdigest()


def main():
    os.chdir(os.path.dirname(os.path.abspath(__file__)))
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
    for repo_path, _local, expected in FILES:
        info, st = api('GET', f'contents/{repo_path}?ref={head}')
        assert st == 200, f'contents {repo_path} failed: {st}'
        if info['sha'] != expected:
            sys.exit(f'BASE FILE CHANGED: {repo_path} is {info["sha"][:12]}, expected {expected[:12]} — aborting')
        print(f'  base OK: {repo_path} {info["sha"][:12]}')
    # 2. Create blobs.
    entries = []
    created = {}
    for repo_path, local, _expected in FILES:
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
    for repo_path, _local, _expected in FILES:
        info, st = api('GET', f'contents/{repo_path}?ref={BRANCH}')
        assert st == 200, f'verify {repo_path} failed: {st}'
        if info['sha'] != created[repo_path]:
            sys.exit(f'BLOB MISMATCH ON ORIGIN: {repo_path} is {info["sha"][:12]}, created {created[repo_path][:12]}')
        print(f'  origin OK: {repo_path} {info["sha"][:12]}')
    # 6. Create the PR.
    pr, st = api('POST', 'pulls', {
        'title': 'Commentary desk: normalize JSON seat fields so desk GLBs load (i4g)',
        'head': BRANCH, 'base': BASE, 'body': PR_BODY})
    if st in (403, 429):
        sys.exit(f'RATE LIMIT on PR create ({st}) — branch pushed, PR NOT created: {str(pr)[:200]}')
    assert st == 201, f'PR create failed {st}: {str(pr)[:300]}'
    print(f'PR: #{pr["number"]} {pr["html_url"]} state={pr["state"]} mergeable={pr.get("mergeable")}')
    with open('PUSH_I4G_RESULT.json', 'w') as f:
        json.dump({'pr': pr['number'], 'pr_url': pr['html_url'], 'branch': BRANCH,
                   'commit': commit['sha'], 'parent': head, 'blobs': created,
                   'mergeable': pr.get('mergeable')}, f, indent=2)
    print('OK: branch + PR created, blobs verified on origin')


if __name__ == '__main__':
    main()
