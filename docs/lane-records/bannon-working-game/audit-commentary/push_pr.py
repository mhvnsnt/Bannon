#!/usr/bin/env python3
"""Working-game lane (i4) — commentary desk PR vs muse/web-upgrade.

Git Data API (blobs -> tree -> commit -> branch -> PR), camera-lane pattern.
Verifies the base head + all base file SHAs immediately before pushing, and
aborts if the base moved (the #309 lesson). After pushing, verifies every
blob on origin at the new branch ref.
"""
import base64
import json
import os
import subprocess
import sys

REPO = 'mhvnsnt/bannon'
BASE_BRANCH = 'muse/web-upgrade'
BRANCH = 'muse/working-game-commentary-desk'
EXPECTED_HEAD = '56c173ab6e6c4d70acf56359b5e7938e34af7dd5'  # #370 tron-photo merged

# (repo path, local file, expected base blob sha prefix or None if new)
FILES = [
    ('BANNON_v150.html', 'BANNON_v150.html', 'af809a54245e'),
    ('BANNON_v150.src.html', 'BANNON_v150.src.html', '4f25632acb6e'),
    ('assets/data/commentary_teams.json', 'commentary_teams.json', None),
]

COMMIT_MSG = """Commentary desk: Cole / Callahan (switching suits) / Graves at the table

Working-game lane (i4), Mars ~12:03 + ~12:38 correction.

1. ROLES (assets/data/commentary_teams.json, NEW — separate from
   model_sources.json / the roster, which lane i2 owns): the 3-seat desk
   (play-by-play Michael Cole, charId 554; color Cody Callahan; color
   Corey Graves, charId 555), rotation (Wade Barrett Announcer 1454,
   Booker T Announcer 1455), ring announcer Mike Rome (684), referee
   (primary Referee 00 2019, charId 255 — already the BANNON_REF GLB —
   plus all 24 named/generic alternates), GM slots (Adam 944 / Nick 1089 /
   Ava 792 / Anonymous GM 1491 / Stephanie 1496 / Triple H 1494 / Shawn
   1495 — ALL TIER-4, model pending, procedural placeholder per the
   roster-lane rule), ring bell staff (273). Dual-role flags throughout
   (announcers/refs/GMs with movesets can fight; i2 wires the roster).
2. DESK (BANNON_DESK, spliced into both engine files after BANNON_REF):
   the team stands behind the announce desk during matches, procedural
   suited figures first with real-GLB swaps on load (BANNON_REF pattern),
   visible only while fighting, with a gentle idle bob + attention drift
   toward the action. Roles load from the JSON with an inlined fallback.
3. THE SUIT SWITCH: Callahan's TWO suit GLBs preload and the seat flips
   between them — once per new match (showcase bell / fight transition)
   and on demand via window.BANNON_DESK.switchSuit(). Sober = blue plaid
   suit; Stressed = maroon suit + sneakers (both verified visually from
   Blender renders of the actual GLBs).
4. CODY CALLAHAN IS NOT CODY RHODES (Mars ~12:38): the desk Cody is the
   book character (CODY_CALLAHAN, Book 2); Rhodes's 2K26 suit (charId
   1025) stays his entrance alt only and is never wired as a desk model.
   Ash Lane / Brutal Fist are Mars's game repos, not characters — no
   seats (pull-in lane c1284f0b inventories them for Callahan models).

NOT changed: the announce table itself (arena lane owns it — BANNON_DESK
anchors to the existing ANNOUNCE_DESK spawn and exposes setAnchor() for
a future move); the in-ring ref entity; model_sources.json; the roster.
V1 seats stand — the MDickie desk is only ~0.28 m tall; a seated
broadcast desk (taller desk + chairs + seated poses) is arena-side work.

Verified: desk JS node --check clean; JSON valid; all seat GLBs verified
present in the repo bank on muse/web-upgrade at push time. Live
verification (phone 412x915 farm probe: desk visible in a match + suit
switch screenshots) runs on this PR branch next.
"""


def token():
    with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
        for line in f:
            if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
                return line.strip().split('=', 1)[1].strip().strip('"').strip("'")
    sys.exit('PAT not found in .env')


def api(method, path, payload=None, ok404=False):
    cmd = ['curl', '-s', '-X', method,
           '-H', f'Authorization: Bearer {token()}',
           '-H', 'Accept: application/vnd.github+json',
           f'https://api.github.com/repos/{REPO}/{path}']
    tmp = '/tmp/desk_push_payload.json'
    if payload is not None:
        with open(tmp, 'w') as f:
            json.dump(payload, f)
        cmd += ['-H', 'Content-Type: application/json', '--data-binary', f'@{tmp}']
    p = subprocess.run(cmd, capture_output=True, text=True)
    try:
        out = json.loads(p.stdout) if p.stdout.strip() else {}
    except json.JSONDecodeError:
        sys.exit(f'API {method} {path} non-JSON response:\n{p.stdout}\n{p.stderr}')
    if isinstance(out, dict) and out.get('message') in ('Not Found',) and ok404:
        return None
    if isinstance(out, dict) and 'message' in out and 'sha' not in out and 'number' not in out and 'tree' not in out:
        # error payload (rate limit / validation) — fail loudly, do not hammer
        sys.exit(f'API {method} {path} FAILED:\n{p.stdout}\n{p.stderr}')
    return out


def main():
    os.chdir(os.path.dirname(os.path.abspath(__file__)))
    # 1. Verify the base head has not moved.
    br = api('GET', f'branches/{BASE_BRANCH}')
    head = br['commit']['sha']
    print(f'base head: {head}')
    if head != EXPECTED_HEAD:
        sys.exit(f'BASE MOVED (expected {EXPECTED_HEAD}, got {head}) — aborting, rebase first')
    base_tree = api('GET', f'git/commits/{head}')['tree']['sha']
    print(f'base tree: {base_tree}')
    # 2. Verify each base file SHA (new file must NOT exist yet).
    for repo_path, _local, expected in FILES:
        info = api('GET', f'contents/{repo_path}?ref={BASE_BRANCH}', ok404=True)
        if expected is None:
            if info is not None:
                sys.exit(f'NEW FILE ALREADY EXISTS: {repo_path} — aborting')
            print(f'  base OK (new): {repo_path}')
        else:
            sha = info.get('sha', '') if info else ''
            if not sha.startswith(expected):
                sys.exit(f'BASE FILE CHANGED: {repo_path} is {sha[:12]}, expected {expected} — aborting')
            print(f'  base OK: {repo_path} {sha[:12]}')
    # 3. Create blobs.
    entries = []
    created = {}
    for repo_path, local, _expected in FILES:
        with open(local, 'rb') as f:
            data = f.read()
        blob = api('POST', 'git/blobs',
                   {'content': base64.b64encode(data).decode(), 'encoding': 'base64'})
        print(f'  blob: {repo_path} ({len(data)} B) -> {blob["sha"][:12]}')
        created[repo_path] = blob['sha']
        entries.append({'path': repo_path, 'mode': '100644', 'type': 'blob',
                        'sha': blob['sha']})
    # 4. Create the tree on top of the base tree.
    tree = api('POST', 'git/trees', {'base_tree': base_tree, 'tree': entries})
    print(f'tree: {tree["sha"]}')
    # 5. Create the commit.
    commit = api('POST', 'git/commits',
                 {'message': COMMIT_MSG, 'tree': tree['sha'], 'parents': [head]})
    print(f'commit: {commit["sha"]}')
    # 6. Create the branch (delete it first if a stale one exists).
    existing = api('GET', f'git/ref/heads/{BRANCH}', ok404=True)
    if existing is not None:
        api('DELETE', f'git/refs/heads/{BRANCH}')
        print(f'deleted stale branch {BRANCH}')
    api('POST', 'git/refs', {'ref': f'refs/heads/{BRANCH}', 'sha': commit['sha']})
    print(f'branch: {BRANCH} @ {commit["sha"][:12]}')
    # 7. Verify every blob on origin at the new branch ref.
    for repo_path, _local, _expected in FILES:
        info = api('GET', f'contents/{repo_path}?ref={BRANCH}')
        sha = info.get('sha', '')
        if sha != created[repo_path]:
            sys.exit(f'BLOB MISMATCH ON ORIGIN: {repo_path} is {sha[:12]}, created {created[repo_path][:12]}')
        print(f'  origin OK: {repo_path} {sha[:12]}')
    # 8. Create the PR.
    pr = api('POST', 'pulls', {
        'title': 'Commentary desk: Cole / Callahan (switching suits) / Graves at the announce table',
        'head': BRANCH, 'base': BASE_BRANCH,
        'body': COMMIT_MSG})
    print(f'PR: #{pr["number"]} {pr.get("html_url")}')
    print(f'mergeable: {pr.get("mergeable")}  state: {pr.get("state")}')
    with open('PUSH_RESULT.json', 'w') as f:
        json.dump({'pr': pr.get('number'), 'url': pr.get('html_url'),
                   'branch': BRANCH, 'commit': commit['sha'],
                   'base': head, 'blobs': created}, f, indent=2)


if __name__ == '__main__':
    main()
