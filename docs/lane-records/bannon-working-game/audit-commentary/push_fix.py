#!/usr/bin/env python3
"""Lane (i4d) — follow-up commit on PR #371 branch (muse/working-game-commentary-desk).

Splices the i4c seat-normalization fix (already applied locally by
splice_fix.py to both engine files) as a follow-up commit on the PR branch.
Git Data API (blobs -> tree -> commit -> PATCH ref), camera-lane pattern.
Verifies the branch head + both base file SHAs immediately before pushing,
and aborts if the branch moved. Verifies every blob on origin after.
Does NOT create a PR (PR #371 already exists) and does NOT touch
commentary_teams.json (landed, correct).
"""
import base64
import json
import os
import subprocess
import sys

REPO = 'mhvnsnt/bannon'
BRANCH = 'muse/working-game-commentary-desk'
EXPECTED_HEAD = 'cca64ec1f58b243669068adca1f5a0f6f33cdbd3'  # PR #371 landing commit

# (repo path, local file, expected base blob sha prefix on the PR branch)
FILES = [
    ('BANNON_v150.html', 'BANNON_v150.html', '780b08b68f28'),
    ('BANNON_v150.src.html', 'BANNON_v150.src.html', 'bef947cf86a8'),
]

COMMIT_MSG = """Commentary desk: normalize JSON seat fields so desk GLBs load (i4c fix)

The desk module read key/url/label/height off the seat defs, but
commentary_teams.json seats carry bannon_key/model_url/working_label/
height_m — so Cole/Graves had url undefined, their GLBs never loaded,
and the seats stayed procedural. seatDefs() now maps each JSON seat to
the module's field names (with fallbacks for either shape), so the real
2K26 Cole/Graves GLBs and Callahan's switching suit GLBs load.

No change to commentary_teams.json or the seat/role data.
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
    tmp = '/tmp/desk_fix_payload.json'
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
        sys.exit(f'API {method} {path} FAILED:\n{p.stdout}\n{p.stderr}')
    return out


def main():
    os.chdir(os.path.dirname(os.path.abspath(__file__)))
    # 1. Verify PR #371 is still open and the branch head has not moved.
    pr = api('GET', 'pulls/371')
    print(f'PR #371 state: {pr.get("state")} head: {pr.get("head", {}).get("sha", "")[:12]}')
    if pr.get('state') != 'open':
        sys.exit('PR #371 is not open — aborting')
    br = api('GET', f'branches/{BRANCH}')
    head = br['commit']['sha']
    print(f'branch head: {head}')
    if head != EXPECTED_HEAD:
        sys.exit(f'BRANCH MOVED (expected {EXPECTED_HEAD}, got {head}) — aborting, re-check first')
    base_tree = api('GET', f'git/commits/{head}')['tree']['sha']
    print(f'base tree: {base_tree}')
    # 2. Verify each base file SHA on the PR branch.
    for repo_path, _local, expected in FILES:
        info = api('GET', f'contents/{repo_path}?ref={BRANCH}')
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
    # 5. Create the commit (parent = current branch head).
    commit = api('POST', 'git/commits',
                 {'message': COMMIT_MSG, 'tree': tree['sha'], 'parents': [head]})
    print(f'commit: {commit["sha"]}')
    # 6. Move the branch ref to the new commit (PATCH — the PR stays open).
    api('PATCH', f'git/refs/heads/{BRANCH}', {'sha': commit['sha'], 'force': False})
    print(f'branch: {BRANCH} @ {commit["sha"][:12]}')
    # 7. Verify every blob on origin at the branch ref.
    for repo_path, _local, _expected in FILES:
        info = api('GET', f'contents/{repo_path}?ref={BRANCH}')
        sha = info.get('sha', '')
        if sha != created[repo_path]:
            sys.exit(f'BLOB MISMATCH ON ORIGIN: {repo_path} is {sha[:12]}, created {created[repo_path][:12]}')
        print(f'  origin OK: {repo_path} {sha[:12]}')
    with open('PUSH_FIX_RESULT.json', 'w') as f:
        json.dump({'pr': 371, 'branch': BRANCH, 'commit': commit['sha'],
                   'parent': head, 'blobs': created}, f, indent=2)
    print('OK: follow-up commit pushed + verified on origin')


if __name__ == '__main__':
    main()
