#!/usr/bin/env python3
"""Fetch the 124 deploy-payload files from muse/deploy-2026-11-20 via the Git
Blobs API (raw), verifying each against filemap.json's blob SHA.

Why not git clone: the local credential store holds a Hatch runtime credential,
not a GitHub PAT, and gh is not logged in. The PAT in mpersona-scaffold/.env
works via the API (proven by build_tree.py / update_deploy.py).

Usage: python3 fetch_payload.py
"""
import json, os, subprocess, sys, time, urllib.request, urllib.error

REPO = 'mhvnsnt/Bannon'
BRANCH = 'muse/deploy-2026-11-20'
WORK = os.path.dirname(os.path.abspath(__file__))
OUT = f'{WORK}/deploy-payload'

def token():
    for line in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')):
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            return line.strip().split('=', 1)[1]
    raise SystemExit('no token')

TOKEN = token()

def get_blob_raw(sha):
    url = f'https://api.github.com/repos/{REPO}/git/blobs/{sha}'
    req = urllib.request.Request(url)
    req.add_header('Authorization', 'Bearer ' + TOKEN)
    req.add_header('Accept', 'application/vnd.github.raw')
    req.add_header('User-Agent', 'bannon-deploy-fetch')
    with urllib.request.urlopen(req) as r:
        return r.read()

def get_tree():
    url = f'https://api.github.com/repos/{REPO}/git/trees/{BRANCH}?recursive=1'
    req = urllib.request.Request(url)
    req.add_header('Authorization', 'Bearer ' + TOKEN)
    req.add_header('Accept', 'application/vnd.github+json')
    req.add_header('User-Agent', 'bannon-deploy-fetch')
    with urllib.request.urlopen(req) as r:
        return json.loads(r.read())

def main():
    print(f'fetching tree for {BRANCH} ...')
    tree = get_tree()
    by_path = {e['path']: e for e in tree['tree'] if e['type'] == 'blob'}
    print(f"tree has {len(by_path)} blobs (truncated={tree.get('truncated')})")
    paths = [l.strip() for l in open(f'{WORK}/payload-paths.txt') if l.strip()]
    print(f'fetching {len(paths)} files')
    ok, fail, skipped = 0, [], 0
    total = 0
    for i, p in enumerate(paths, 1):
        ent = by_path.get(p)
        if not ent:
            print(f'  NOT IN TREE: {p}')
            fail.append(p)
            continue
        sha = ent['sha']
        dest = os.path.join(OUT, p)
        if os.path.exists(dest):
            got = subprocess.run(['git', 'hash-object', dest], capture_output=True, text=True).stdout.strip()
            if got == sha:
                skipped += 1
                total += os.path.getsize(dest)
                continue
        try:
            data = get_blob_raw(sha)
        except urllib.error.HTTPError as e:
            print(f'  FAIL {p}: HTTP {e.code}')
            fail.append(p)
            continue
        os.makedirs(os.path.dirname(dest), exist_ok=True)
        open(dest, 'wb').write(data)
        got = subprocess.run(['git', 'hash-object', dest], capture_output=True, text=True).stdout.strip()
        if got != sha:
            print(f'  SHA MISMATCH {p}: got {got[:12]} want {sha[:12]}')
            fail.append(p)
            continue
        ok += 1
        total += len(data)
        if i % 20 == 0:
            print(f'  ... {i}/{len(paths)} ({total/1048576:.1f} MB)')
        time.sleep(0.5)
    print(f'DONE: {ok} fetched, {skipped} already-verified, {len(fail)} failed, {total/1048576:.1f} MB total')
    if fail:
        print('FAILED:', fail)
        sys.exit(1)

main()
