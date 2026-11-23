#!/usr/bin/env python3
"""Fetch large files via the git blob API (contents API returns empty >1MB)."""
import base64, hashlib, json, os, sys, urllib.request

TOKEN = [l.split('=',1)[1].strip() for l in open('/home/hatch/workspace/mpersona-scaffold/.env').read().splitlines()
         if l.startswith('GITHUB_PERSONAL_ACCESS_TOKEN=')][0]
API = 'https://api.github.com/repos/mhvnsnt/Bannon'

def api(path):
    req = urllib.request.Request(API + path, headers={
        'Authorization': f'token {TOKEN}',
        'Accept': 'application/vnd.github+json',
        'User-Agent': 'locomotive-perfected-lane'})
    with urllib.request.urlopen(req, timeout=300) as r:
        return json.load(r)

JOBS = json.loads(sys.argv[1])  # {blob_sha: local_path}
for sha, local in JOBS.items():
    d = api(f'/git/blobs/{sha}')
    raw = base64.b64decode(d['content'])
    # verify the git blob hash
    h = hashlib.sha1(b'blob %d\x00' % len(raw) + raw).hexdigest()
    assert h == sha, f'{local}: hash mismatch {h} != {sha}'
    os.makedirs(os.path.dirname(local), exist_ok=True)
    open(local, 'wb').write(raw)
    print(f'{local}: {len(raw)} bytes, sha OK')
