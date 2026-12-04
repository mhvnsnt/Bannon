#!/usr/bin/env python3
"""Fetch the 4 wiring base files from muse/web-upgrade HEAD (raw bytes)
and record wiring_base.json (head + git blob SHAs)."""
import hashlib, json, os, urllib.request

OWNER, REPO, BASE = 'mhvnsnt', 'Bannon', 'muse/web-upgrade'
WORK = os.path.dirname(os.path.abspath(__file__))

def token():
    with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
        for line in f:
            if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
                return line.strip().split('=', 1)[1]
    raise SystemExit('no token')

TOK = token()

def get_raw(path, ref):
    url = f'https://api.github.com/repos/{OWNER}/{REPO}/contents/{path}?ref={ref}'
    req = urllib.request.Request(url)
    req.add_header('Authorization', f'token {TOK}')
    req.add_header('Accept', 'application/vnd.github.raw')
    with urllib.request.urlopen(req, timeout=300) as r:
        return r.read()

def blob_sha(data):
    h = hashlib.sha1()
    h.update(f'blob {len(data)}\0'.encode())
    h.update(data)
    return h.hexdigest()

def main():
    # live head
    req = urllib.request.Request(
        f'https://api.github.com/repos/{OWNER}/{REPO}/branches/{BASE}')
    req.add_header('Authorization', f'token {TOK}')
    req.add_header('Accept', 'application/vnd.github+json')
    with urllib.request.urlopen(req, timeout=60) as r:
        head = json.loads(r.read())['commit']['sha']
    print('live head:', head)
    files = {
        'src/data/model_sources.json': 'wiring_repo/src/data/model_sources.json',
        'tools/models/gen_model_wiring.py': 'wiring_repo/tools/models/gen_model_wiring.py',
        'BANNON_v150.html': 'wiring_repo/BANNON_v150.html',
        'BANNON_v150.src.html': 'wiring_repo/BANNON_v150.src.html',
    }
    shas = {}
    for repo_path, local in files.items():
        data = get_raw(repo_path, head)
        lp = os.path.join(WORK, local)
        os.makedirs(os.path.dirname(lp), exist_ok=True)
        open(lp, 'wb').write(data)
        shas[repo_path] = blob_sha(data)
        print(f'  {repo_path}: {len(data)} B, blob {shas[repo_path][:12]}')
    # fresh live copy for build_wiring.py
    src = open(os.path.join(WORK, 'wiring_repo/src/data/model_sources.json'), 'rb').read()
    open(os.path.join(WORK, 'model_sources_live.json'), 'wb').write(src)
    base = {'head': head, 'shas': {
        'model_sources': shas['src/data/model_sources.json'],
        'v150': shas['BANNON_v150.html'],
        'src': shas['BANNON_v150.src.html'],
        'gen': shas['tools/models/gen_model_wiring.py'],
    }}
    json.dump(base, open(os.path.join(WORK, 'wiring_base.json'), 'w'), indent=1)
    print('wiring_base.json written')

if __name__ == '__main__':
    main()
