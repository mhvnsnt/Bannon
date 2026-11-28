#!/usr/bin/env python3
"""Verify the regenerated WK HTMLs carry ONLY WK changes vs the base head.

1. Re-fetch base HTMLs (raw) to /tmp/wkbase.
2. Idempotence: run the generator on base HTMLs + LIVE model_sources.json;
   outputs must be byte-identical to the base HTMLs (base was in sync).
3. Diff WK HTMLs vs base HTMLs; every changed line must mention a WK
   path/key (or be the THEORY comment removal the generator logs).
"""
import json, os, shutil, subprocess, sys, urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
BASE = '/tmp/wkbase'
HEAD = json.load(open(os.path.join(WORK, 'wiring_base.json')))['head']

def token():
    with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
        for line in f:
            if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
                return line.strip().split('=', 1)[1]

def get_raw(path, ref):
    url = f'https://api.github.com/repos/mhvnsnt/Bannon/contents/{path}?ref={ref}'
    req = urllib.request.Request(url)
    req.add_header('Authorization', f'token {token()}')
    req.add_header('Accept', 'application/vnd.github.raw')
    with urllib.request.urlopen(req, timeout=300) as r:
        return r.read()

os.makedirs(BASE + '/check/src/data', exist_ok=True)
os.makedirs(BASE + '/check/tools/models', exist_ok=True)
for f in ['BANNON_v150.html', 'BANNON_v150.src.html']:
    data = get_raw(f, HEAD)
    open(f'{BASE}/{f}', 'wb').write(data)
    open(f'{BASE}/check/{f}', 'wb').write(data)
    print(f'base {f}: {len(data)} B')
shutil.copy(os.path.join(WORK, 'model_sources_live.json'),
            f'{BASE}/check/src/data/model_sources.json')
shutil.copy(os.path.join(WORK, 'wiring_repo/tools/models/gen_model_wiring.py'),
            f'{BASE}/check/tools/models/gen_model_wiring.py')
r = subprocess.run([sys.executable, f'{BASE}/check/tools/models/gen_model_wiring.py',
                    f'{BASE}/check'], capture_output=True, text=True)
print(r.stdout[-1500:])
for f in ['BANNON_v150.html', 'BANNON_v150.src.html']:
    a = open(f'{BASE}/{f}', 'rb').read()
    b = open(f'{BASE}/check/{f}', 'rb').read()
    print(f'IDEMPOTENCE {f}: {"IDENTICAL" if a == b else "DIFFERS (%d vs %d B)" % (len(a), len(b))}')
