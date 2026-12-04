#!/usr/bin/env python3
"""Update muse/deploy-2026-11-20 with the syntax-fixed HTML + src.

Minimal follow-up to build_tree.py: creates 2 new blobs (fixed dist + fixed
src), a new tree (2 entries onto the deploy tree), a commit parented on the
deploy commit, and PATCHes the ref. Verifies the blobs on the branch.

Usage: python3 update_deploy.py
"""
import base64, json, os, sys, time, urllib.request, urllib.error

REPO = 'mhvnsnt/Bannon'
BRANCH = 'muse/deploy-2026-11-20'
WORK = os.path.dirname(os.path.abspath(__file__))
PREV_COMMIT = '7f5c83f79cb6422e4d690dbcba2a3d1390e0a6a7'
PREV_TREE = '3390192dffc9eec4b1497d40c6a2845a1dc08830'

def token():
    for line in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')):
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            return line.strip().split('=', 1)[1]
    raise SystemExit('no token')

TOKEN = token()

def api(method, path, data=None, expect=None):
    url = 'https://api.github.com/repos/' + REPO + path
    body = json.dumps(data).encode() if data is not None else None
    req = urllib.request.Request(url, data=body, method=method)
    req.add_header('Authorization', 'Bearer ' + TOKEN)
    req.add_header('Accept', 'application/vnd.github+json')
    req.add_header('User-Agent', 'bannon-deploy-update')
    try:
        with urllib.request.urlopen(req) as r:
            raw = r.read()
            return json.loads(raw) if raw else {}
    except urllib.error.HTTPError as e:
        body = e.read().decode(errors='replace')
        raise RuntimeError(f'API {method} {path} -> HTTP {e.code}: {body}')

def main():
    files = {
        'BANNON_v150.html': f'{WORK}/merge/out/BANNON_v150.html',
        'BANNON_v150.src.html': f'{WORK}/merge/out/BANNON_v150.src.html',
    }
    created = {}
    for path, local in files.items():
        data = open(local, 'rb').read()
        r = api('POST', '/git/blobs', {'content': base64.b64encode(data).decode(), 'encoding': 'base64'})
        created[path] = r['sha']
        print(f'  blob {path}: {len(data)}B -> {r["sha"][:12]}')
        time.sleep(3)
    tree = [{'path': p, 'mode': '100644', 'type': 'blob', 'sha': s} for p, s in created.items()]
    r = api('POST', '/git/trees', {'base_tree': PREV_TREE, 'tree': tree})
    tree_sha = r['sha']
    print(f'  tree created: {tree_sha[:12]}')
    msg = (
        'Deploy 2026-11-20: fix 4 merge-introduced JS syntax errors\n\n'
        'The harness (run 1) proved the merged engine never booted: 4 parse\n'
        'errors the 3-way merge introduced (base + PRs all parse clean):\n'
        '  - duplicate const/let hl (kept let: hl is reassigned)\n'
        '  - two default: clauses in one switch (kept the _clipDriving version)\n'
        '  - duplicate const _calm (kept the _clipDriving version)\n'
        '  - two missing commas after WRESTLING_CHOKESLAM_6 entries (block 190)\n'
        'Syntax now 239/239 blocks clean in both files; src re-derived from\n'
        'the fixed dist; build_web.cjs --check GREEN; bricks + gitleaks clean.\n'
    )
    r = api('POST', '/git/commits', {'message': msg, 'tree': tree_sha, 'parents': [PREV_COMMIT]})
    commit = r['sha']
    print(f'  commit created: {commit}')
    r = api('PATCH', f'/git/refs/heads/{BRANCH}', {'sha': commit, 'force': False})
    print(f'  ref {BRANCH} updated -> {commit[:12]}')
    # verify
    for path, sha in created.items():
        r = api('GET', f'/contents/{path}?ref={BRANCH}')
        assert r['sha'] == sha, f'{path} mismatch: {r["sha"]} != {sha}'
        print(f'  {path}: branch blob {r["sha"][:12]} == created blob OK')
    json.dump({'commit': commit, 'tree': tree_sha, 'blobs': created},
              open(f'{WORK}/deploy-commit-fixed.json', 'w'), indent=1)
    print(f'DEPLOY BRANCH UPDATED: {BRANCH} @ {commit[:12]}')

main()
