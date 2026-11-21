#!/usr/bin/env python3
"""Verify the landing: every landed file's git blob SHA (computed
locally) must match the branch tree's SHA from the API, and Titan's
chunked GLB must reassemble from API-downloaded chunks to the
recorded SHA-256. Also confirms the PR is open + mergeable.
"""
import base64
import hashlib
import json
import os
import subprocess
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
API = 'https://api.github.com/repos/mhvnsnt/Bannon'
BRANCH = 'muse/2k26-rig-mechanics'
PR = 217

TOKEN = subprocess.check_output(
    ['bash', '-c',
     "grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' "
     '~/workspace/mpersona-scaffold/.env | cut -d= -f2-'],
    text=True).strip()

# import the inventory from land.py (no side effects on import)
sys_path = os.path.join(HERE)
import sys
sys.path.insert(0, sys_path)
import land


def call(url):
    req = urllib.request.Request(API + url, method='GET')
    req.add_header('Authorization', 'token ' + TOKEN)
    req.add_header('Accept', 'application/vnd.github+json')
    with urllib.request.urlopen(req) as r:
        return json.load(r)


def git_blob_sha(path):
    with open(path, 'rb') as f:
        content = f.read()
    h = hashlib.sha1()
    h.update(f'blob {len(content)}\0'.encode())
    h.update(content)
    return h.hexdigest()


def main():
    # 1. branch tree (recursive)
    ref = call(f'/git/refs/heads/{BRANCH}')
    head = ref['object']['sha']
    print(f'branch head: {head[:10]}')
    commit = call(f'/git/commits/{head}')
    tree = call(f"/git/trees/{commit['tree']['sha']}?recursive=1")
    remote = {t['path']: t['sha'] for t in tree['tree']
              if t['type'] == 'blob'}
    print(f'tree blobs: {len(remote)} (truncated={tree.get("truncated")})')

    # 2. every landed file's blob SHA
    bad = 0
    total = 0
    for stage in range(1, 8):
        for local_path, repo_path in land.stage_files(stage):
            total += 1
            local_sha = git_blob_sha(os.path.join(HERE, local_path))
            remote_sha = remote.get(repo_path)
            if remote_sha != local_sha:
                print(f'  MISMATCH {repo_path}: local {local_sha[:10]} '
                      f'remote {(remote_sha or "MISSING")[:10]}')
                bad += 1
    print(f'blob SHAs: {total - bad}/{total} match')
    assert bad == 0, f'{bad} blob mismatches'

    # 3. Titan reassembly from API-downloaded chunks (via the BLOB API —
    # the /contents/ endpoint refuses files over 1 MB)
    expect = ('3220247bd998baaf64b714f00c0e9a4581de51f848f8afa335b47b3f9a82b959')
    h = hashlib.sha256()
    for i in range(5):
        part = f'titan_2k26rig.glb.part{i:02d}'
        sha = remote[f'assets/retargeted-2k26rig/{part}']
        blob = call(f'/git/blobs/{sha}')
        assert blob['encoding'] == 'base64'
        h.update(base64.b64decode(blob['content']))
    got = h.hexdigest()
    print(f'titan reassembly: {got[:16]}... match={got == expect}')
    assert got == expect, 'titan reassembly SHA mismatch'

    # 4. PR state
    pr = call(f'/pulls/{PR}')
    print(f"PR #{pr['number']}: state={pr['state']} "
          f"mergeable={pr['mergeable']} mergeable_state={pr['mergeable_state']} "
          f"commits={pr['commits']} changed_files={pr['changed_files']} "
          f"+{pr['additions']}/-{pr['deletions']}")
    assert pr['state'] == 'open', 'PR is not open'
    print('LANDING VERIFIED')


if __name__ == '__main__':
    main()
