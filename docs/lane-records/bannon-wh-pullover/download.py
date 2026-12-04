#!/usr/bin/env python3
"""Download the 10 distinct WH GLBs + small files, and Bannon's 4 same-size
counterparts for the GLB chunk comparison. Verifies size + git blob SHA-1."""
import hashlib, os, subprocess, sys

TOKEN = None
with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
    for line in f:
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            TOKEN = line.strip().split('=', 1)[1]
            break

WH_SHA = '244a3c8a2e126496daeee8e2dc9d7e92729ee50f'
BN_SHA = '2bf2c80ef78430da48fb801d4ad70f38714be147'
DL = '/home/hatch/workspace/bannon-wh-pullover/dl'

# (repo, ref, repo_path, local_path, expected_size, expected_blob_sha)
FILES = [
    # --- 10 distinct WH GLBs ---
    ('mhvnsnt/western-heart', WH_SHA, 'roster/cain-elias/attires/attire1/model-rigged-cdn.glb',
     'wh/cain_a1_rigged_cdn.glb', 16373968, '5df2af9bfb446555cba1b934c782aaaee6738774'),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/cain-elias/attires/attire1/model-rigged.glb',
     'wh/cain_a1_rigged.glb', 27643320, '13dc51480daddbac5ea30d4576ae933cbe7365d2'),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/cain-elias/attires/attire1/model.glb',
     'wh/cain_a1_unrigged.glb', 21711412, '3d9830de257e3e8d355166bdbb4ec327425ee459'),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/attires/attire1/model-rigged.glb',
     'wh/vain_a1_rigged.glb', 30311780, '9691d664aeb9a033c2da6cd618a72e96c94dcb7f'),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/attires/attire1/model.glb',
     'wh/vain_a1_unrigged.glb', 20967888, '216176b0b2a5251e89c2bb24c4801b2a14c51278'),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/attires/attire2/model-rigged.glb',
     'wh/vain_a2_rigged.glb', 29040164, '3877cfbf9f328f76d3b6674b34aed0615a5f0648'),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/attires/attire2/model.glb',
     'wh/vain_a2_unrigged.glb', 19846172, '81847830efc54cbe16a6c445f1ddc0787cc694c9'),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/attires/attire3/model.glb',
     'wh/vain_a3_unrigged.glb', 19614052, '8269731ebe838b7706642263098026bf9b3a335d'),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/attires/attire4/model-rigged.glb',
     'wh/vain_a4_rigged.glb', 29969268, 'a6e87ac762a12063b0aab143553fa8f6e4d94bff'),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/attires/attire4/model.glb',
     'wh/vain_a4_unrigged.glb', 20336888, 'f3ab7713854ee298854e69128bc6dae7482eb449'),
    # --- small WH files (docs + textures) ---
    ('mhvnsnt/western-heart', WH_SHA, 'roster/cain-elias/ATTIRE-SLOTS.md',
     'wh/cain_ATTIRE-SLOTS.md', None, None),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/cain-elias/CANON.md',
     'wh/cain_CANON.md', None, None),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/ATTIRE-SLOTS.md',
     'wh/vain_ATTIRE-SLOTS.md', None, None),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/CANON.md',
     'wh/vain_CANON.md', None, None),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/attires/attire1/tripo-pull-manifest.json',
     'wh/vain_a1_tripo-pull-manifest.json', 1456, None),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/anatomy/PROOF.md',
     'wh/vain_anatomy_PROOF.md', 1053, None),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/anatomy/anatomy-layers.json',
     'wh/vain_anatomy-layers.json', 36345, None),
    ('mhvnsnt/western-heart', WH_SHA, 'roster/vainabel/anatomy/proof.json',
     'wh/vain_anatomy_proof.json', 616, None),
    ('mhvnsnt/western-heart', WH_SHA, 'customization/parts/no-mercy/faces/Face_Male_03_Undertaker_1D76.png',
     'wh/Face_Male_03_Undertaker_1D76.png', 1149, 'a5271bd3e0fc'),
    ('mhvnsnt/western-heart', WH_SHA, 'customization/parts/no-mercy/faces/Face_Male_67_Kane_1DE2.png',
     'wh/Face_Male_67_Kane_1DE2.png', 1012, '5bc4ca2b37da'),
    # --- Bannon same-size counterparts (comparison only) ---
    ('mhvnsnt/Bannon', BN_SHA, 'assets/characters/cain_elias/cain_elias_attire01.glb',
     'bannon/cain_elias_attire01.glb', 27643320, 'be6d30940697e4d38fe2fe1970fdf83809d56bd6'),
    ('mhvnsnt/Bannon', BN_SHA, 'assets/characters/vain_abel/vain_abel_attire01.glb',
     'bannon/vain_abel_attire01.glb', 30311780, '818da35790b9ec43f297669dbf9781ad3df70410'),
    ('mhvnsnt/Bannon', BN_SHA, 'assets/characters/vain_abel/vain_abel_attire02.glb',
     'bannon/vain_abel_attire02.glb', 29040164, '8ced0914adad470164b962764cef8344127b5fa1'),
    ('mhvnsnt/Bannon', BN_SHA, 'assets/characters/vain_abel/vain_abel_attire04.glb',
     'bannon/vain_abel_attire04.glb', 29969268, '64c41bda9efe6076d4f8231ddaf07a82262f3ef5'),
]

def git_blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(f'blob {size}\0'.encode())
    with open(path, 'rb') as f:
        for chunk in iter(lambda: f.read(1 << 20), b''):
            h.update(chunk)
    return h.hexdigest()

fails = []
for repo, ref, rpath, local, exp_size, exp_sha in FILES:
    dest = os.path.join(DL, local)
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    url = f'https://raw.githubusercontent.com/{repo}/{ref}/{rpath}'
    r = subprocess.run(['curl', '-sL', '--fail', '-H', f'Authorization: Bearer {TOKEN}',
                        '-o', dest, url], capture_output=True, text=True, timeout=600)
    if r.returncode != 0:
        print(f'FAIL download {rpath}: {r.stderr[:200]}'); fails.append(rpath); continue
    size = os.path.getsize(dest)
    ok = True
    if exp_size is not None and size != exp_size:
        print(f'SIZE MISMATCH {local}: got {size}, want {exp_size}'); ok = False
    if exp_sha:
        got = git_blob_sha(dest)
        if not got.startswith(exp_sha):
            print(f'SHA MISMATCH {local}: got {got[:12]}, want {exp_sha[:12]}'); ok = False
    print(('OK  ' if ok else 'BAD ') + f'{size:>10}  {local}')
    if not ok:
        fails.append(local)

print()
print('failures:', fails if fails else 'none')
sys.exit(1 if fails else 0)
