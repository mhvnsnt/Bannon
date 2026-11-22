#!/usr/bin/env python3
"""Download the 5 unrigged WH GLBs (reuses the pull-over lane's verified
pattern: raw.githubusercontent.com + Bearer PAT, size + git blob SHA-1 check).
Expected SHAs/sizes from ~/workspace/bannon-wh-pullover/download.py."""
import hashlib, os, subprocess, sys

TOKEN = None
with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
    for line in f:
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            TOKEN = line.strip().split('=', 1)[1]
            break
assert TOKEN, "no PAT in .env"

WH_SHA = '244a3c8a2e126496daeee8e2dc9d7e92729ee50f'
DL = '/home/hatch/workspace/bannon-auto-rig/dl'

FILES = [
    ('roster/cain-elias/attires/attire1/model.glb',
     'cain_a1_unrigged.glb', 21711412, '3d9830de257e3e8d355166bdbb4ec327425ee459'),
    ('roster/vainabel/attires/attire1/model.glb',
     'vain_a1_unrigged.glb', 20967888, '216176b0b2a5251e89c2bb24c4801b2a14c51278'),
    ('roster/vainabel/attires/attire2/model.glb',
     'vain_a2_unrigged.glb', 19846172, '81847830efc54cbe16a6c445f1ddc0787cc694c9'),
    ('roster/vainabel/attires/attire3/model.glb',
     'vain_a3_unrigged.glb', 19614052, '8269731ebe838b7706642263098026bf9b3a335d'),
    ('roster/vainabel/attires/attire4/model.glb',
     'vain_a4_unrigged.glb', 20336888, 'f3ab7713854ee298854e69128bc6dae7482eb449'),
]

def git_blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(f'blob {size}\0'.encode())
    with open(path, 'rb') as f:
        for chunk in iter(lambda: f.read(1 << 20), b''):
            h.update(chunk)
    return h.hexdigest()

os.makedirs(DL, exist_ok=True)
fails = []
for rpath, local, exp_size, exp_sha in FILES:
    dest = os.path.join(DL, local)
    url = f'https://raw.githubusercontent.com/mhvnsnt/western-heart/{WH_SHA}/{rpath}'
    r = subprocess.run(['curl', '-sL', '--fail', '-H', f'Authorization: Bearer {TOKEN}',
                        '-o', dest, url], capture_output=True, text=True, timeout=600)
    if r.returncode != 0:
        print(f'FAIL download {rpath}: {r.stderr[:200]}'); fails.append(rpath); continue
    size = os.path.getsize(dest)
    ok = size == exp_size
    got = git_blob_sha(dest)
    if got != exp_sha:
        print(f'SHA MISMATCH {local}: got {got[:12]}, want {exp_sha[:12]}'); ok = False
    print(('OK  ' if ok else 'BAD ') + f'{size:>10}  {local}')
    if not ok:
        fails.append(local)

print('failures:', fails if fails else 'none')
sys.exit(1 if fails else 0)
