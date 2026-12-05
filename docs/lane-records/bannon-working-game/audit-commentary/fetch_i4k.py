#!/usr/bin/env python3
"""Lane i4k: fetch head blobs (GLBs + engine) via contents/blobs API, blob-SHA verified."""
import base64
import hashlib
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gh import api

BRANCH = 'muse/web-upgrade'
FILES = {
    'assets/models/2k26/michael_cole/default_attire.glb': 'i4k/head_cole_default.glb',
    'assets/models/2k26/corey_graves/default_attire.glb': 'i4k/head_graves_default.glb',
    'BANNON_v150.html': 'i4k/head_BANNON_v150.html',
    'BANNON_v150.src.html': 'i4k/head_BANNON_v150.src.html',
    'assets/data/commentary_teams.json': 'i4k/head_commentary_teams.json',
}


def blob_sha(data: bytes) -> str:
    return hashlib.sha1(b'blob ' + str(len(data)).encode() + b'\0' + data).hexdigest()


def main():
    os.chdir(os.path.dirname(os.path.abspath(__file__)))
    os.makedirs('i4k', exist_ok=True)
    br, st = api('GET', f'branches/{BRANCH}')
    assert st == 200, f'branch fetch failed: {st} {br}'
    head = br['commit']['sha']
    print(f'HEAD {BRANCH} = {head}')
    print(f"  msg: {br['commit']['commit']['message'][:100]}")
    result = {'head': head, 'files': {}}
    for repo_path, local in FILES.items():
        info, st = api('GET', f'contents/{repo_path}?ref={head}')
        assert st == 200, f'contents {repo_path} failed: {st} {info}'
        blob, st = api('GET', f'git/blobs/{info["sha"]}')
        assert st == 200, f'blob {repo_path} failed: {st} {str(blob)[:200]}'
        data = base64.b64decode(blob['content'])
        sha = blob_sha(data)
        assert sha == info['sha'], f'{repo_path}: blob mismatch {sha} != {info["sha"]}'
        with open(local, 'wb') as f:
            f.write(data)
        print(f'  {repo_path}: {len(data)} B sha {sha[:12]} -> {local}')
        result['files'][repo_path] = {'sha': sha, 'size': len(data), 'local': local}
    with open('i4k/head_fetch.json', 'w') as f:
        json.dump(result, f, indent=2)
    print('OK')


if __name__ == '__main__':
    main()
