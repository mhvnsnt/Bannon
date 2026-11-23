#!/usr/bin/env python3
"""Fetch the wiring files at the CURRENT web-upgrade HEAD (data API, no clone)."""
import base64, json, os, sys, urllib.request

TOKEN = open('/home/hatch/workspace/mpersona-scaffold/.env').read()
TOKEN = [l.split('=',1)[1].strip() for l in TOKEN.splitlines()
         if l.startswith('GITHUB_PERSONAL_ACCESS_TOKEN=')][0]
HEAD = sys.argv[1] if len(sys.argv) > 1 else None
OUT = sys.argv[2] if len(sys.argv) > 2 else 'engine/fresh'
API = 'https://api.github.com/repos/mhvnsnt/Bannon'

def api(path):
    req = urllib.request.Request(API + path, headers={
        'Authorization': f'token {TOKEN}',
        'Accept': 'application/vnd.github+json',
        'User-Agent': 'locomotive-perfected-lane'})
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.load(r)

if not HEAD:
    HEAD = api('/branches/muse/web-upgrade')['commit']['sha']
print('HEAD:', HEAD)
os.makedirs(OUT, exist_ok=True)
FILES = {
    'BANNON_v150.src.html': 'BANNON_v150.src.html',
    'BANNON_v150.html': 'BANNON_v150.html',
    'src/data/model_sources.json': 'model_sources.json',
    'tools/models/gen_model_wiring.py': 'gen_model_wiring.py',
    'scripts/build_web.cjs': 'build_web.cjs',
    'assets/moves/roster_movesets.json': 'roster_movesets.json',
}
for repo_path, local in FILES.items():
    d = api(f'/contents/{repo_path}?ref={HEAD}')
    raw = base64.b64decode(d['content'])
    p = os.path.join(OUT, local)
    open(p, 'wb').write(raw)
    print(f'{repo_path}: {len(raw)} bytes, blob {d["sha"]}')
print('saved to', OUT)
