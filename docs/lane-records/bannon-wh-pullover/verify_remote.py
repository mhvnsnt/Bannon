#!/usr/bin/env python3
"""Verify the landed files on the remote branch: fetch the branch head tree,
descend to the new dirs, compare blob SHAs against the local expected values."""
import json, os, subprocess

TOKEN = None
with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
    for line in f:
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            TOKEN = line.strip().split('=', 1)[1]
            break

def api(url):
    out = subprocess.run(['curl', '-s', '-H', f'Authorization: Bearer {TOKEN}',
                          '-H', 'Accept: application/vnd.github+json', url],
                         capture_output=True, text=True, timeout=120)
    return json.loads(out.stdout)

EXPECTED = {
    'assets/characters/cain_elias/cain_elias_attire01_rigged_cdn_wh.glb': '5df2af9bfb446555cba1b934c782aaaee6738774',
    'assets/characters/cain_elias/cain_elias_attire01_unrigged_wh.glb': '3d9830de257e3e8d355166bdbb4ec327425ee459',
    'assets/characters/vain_abel/vain_abel_attire01_unrigged_wh.glb': '216176b0b2a5251e89c2bb24c4801b2a14c51278',
    'assets/characters/vain_abel/vain_abel_attire02_unrigged_wh.glb': '81847830efc54cbe16a6c445f1ddc0787cc694c9',
    'assets/characters/vain_abel/vain_abel_attire03_unrigged_wh.glb': '8269731ebe838b7706642263098026bf9b3a335d',
    'assets/characters/vain_abel/vain_abel_attire04_unrigged_wh.glb': 'f3ab7713854ee298854e69128bc6dae7482eb449',
    'customization/parts/no-mercy/faces/Face_Male_03_Undertaker_1D76.png': 'a5271bd3e0fc',
    'customization/parts/no-mercy/faces/Face_Male_67_Kane_1DE2.png': '5bc4ca2b37da',
}

ref = api('https://api.github.com/repos/mhvnsnt/Bannon/git/ref/heads/muse/wh-pullover-cain-vain')
head = ref['object']['sha']
print('branch head:', head)
commit = api(f'https://api.github.com/repos/mhvnsnt/Bannon/git/commits/{head}')
print('commit parents:', commit.get('parents', [{}])[0].get('sha', '')[:12], '| tree:', commit['tree']['sha'][:12])

def get_tree(sha):
    return api(f'https://api.github.com/repos/mhvnsnt/Bannon/git/trees/{sha}')

def descend(tree_sha, parts):
    cur = get_tree(tree_sha)
    for p in parts:
        found = None
        for e in cur.get('tree', []):
            if e['path'] == p:
                found = e; break
        if found is None:
            return None
        if found['type'] != 'tree':
            return found
        cur = get_tree(found['sha'])
    return cur

ok = True
for path, exp in EXPECTED.items():
    parts = path.split('/')
    t = descend(commit['tree']['sha'], parts[:-1])
    hit = None
    if t and isinstance(t, dict) and 'tree' in t:
        for e in t['tree']:
            if e['path'] == parts[-1]:
                hit = e; break
    if hit is None:
        print(f'MISSING {path}'); ok = False; continue
    match = hit['sha'].startswith(exp[:12])
    print(('OK  ' if match else 'BAD ') + f"{hit['sha'][:12]}  {path}")
    if not match:
        ok = False
# also check the docs dir file count
t = descend(commit['tree']['sha'], ['docs', 'model-mapping', 'wh-pullover'])
n = len(t.get('tree', [])) if t else 0
print(f'docs/model-mapping/wh-pullover/: {n} files (expect 9)')
if n != 9:
    ok = False
print('VERIFY:', 'PASS' if ok else 'FAIL')
