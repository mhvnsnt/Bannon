#!/usr/bin/env python3
"""Lane i4e — fetch base files from the CURRENT muse/web-upgrade head, verify blob SHAs."""
import base64
import hashlib
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gh import api

BRANCH = 'muse/web-upgrade'
FILES = {
    'BANNON_v150.html': 'BANNON_v150.html',
    'BANNON_v150.src.html': 'BANNON_v150.src.html',
    'assets/data/commentary_teams.json': 'commentary_teams_HEAD.json',
    'tools/hosting/build_deploy_tree.py': 'build_deploy_tree_HEAD.py',
    'scripts/bundle_apk_assets.cjs': 'bundle_apk_assets_HEAD.cjs',
}


def blob_sha(data: bytes) -> str:
    return hashlib.sha1(b'blob ' + str(len(data)).encode() + b'\0' + data).hexdigest()


def main():
    os.chdir(os.path.dirname(os.path.abspath(__file__)))
    br, st = api('GET', f'branches/{BRANCH}')
    assert st == 200, f'branch fetch failed: {st} {br}'
    head = br['commit']['sha']
    print(f'HEAD {BRANCH} = {head}')
    print(f'  msg: {br["commit"]["commit"]["message"][:80]}')
    print(f'  date: {br["commit"]["commit"]["committer"]["date"]}')
    result = {'head': head, 'files': {}}
    for repo_path, local in FILES.items():
        info, st = api('GET', f'contents/{repo_path}?ref={head}')
        assert st == 200, f'contents {repo_path} failed: {st} {info}'
        # Contents API returns empty content for files >1MB — fetch via git/blobs.
        blob, st = api('GET', f'git/blobs/{info["sha"]}')
        assert st == 200, f'blob {repo_path} failed: {st} {str(blob)[:200]}'
        data = base64.b64decode(blob['content'])
        sha = blob_sha(data)
        assert sha == info['sha'], f'{repo_path}: blob mismatch {sha} != {info["sha"]}'
        with open(local, 'wb') as f:
            f.write(data)
        print(f'  {repo_path}: {len(data)} B sha {sha[:12]} -> {local}')
        result['files'][repo_path] = {'sha': sha, 'size': len(data), 'local': local}
    with open('HEAD_FETCH.json', 'w') as f:
        json.dump(result, f, indent=2)
    print('OK: all base files fetched + blob-verified against head ' + head[:12])


if __name__ == '__main__':
    main()
