#!/usr/bin/env python3
"""Fetch WH roster/cain-elias + roster/vainabel subtrees directly (bypass truncation)
and check Bannon for the No Mercy face textures."""
import json, os, subprocess, sys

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

def get_tree(repo, sha):
    return api(f'https://api.github.com/repos/{repo}/git/trees/{sha}')

def descend(repo, tree_sha, parts):
    cur = get_tree(repo, tree_sha)
    for p in parts:
        found = None
        for e in cur.get('tree', []):
            if e['path'] == p:
                found = e; break
        if found is None:
            return None
        if found['type'] != 'tree':
            return found
        cur = get_tree(repo, found['sha'])
    return cur

# --- WH main ref ---
ref = api('https://api.github.com/repos/mhvnsnt/western-heart/git/ref/heads/main')
wh_sha = ref['object']['sha']
print('WH main @', wh_sha)
commit = api(f'https://api.github.com/repos/mhvnsnt/western-heart/git/commits/{wh_sha}')
wh_root = commit['tree']['sha']

for name, parts in [('cain-elias', ['roster', 'cain-elias']),
                    ('vainabel', ['roster', 'vainabel'])]:
    t = descend('mhvnsnt/western-heart', wh_root, parts)
    if t is None:
        print(name, ': NOT FOUND'); continue
    print(f'--- WH roster/{name}/ ---')
    for e in t.get('tree', []):
        print(' ', e['type'], e['path'], e.get('sha', '')[:12])
    # descend into attires/
    att = descend('mhvnsnt/western-heart', wh_root, parts + ['attires'])
    if att and isinstance(att, dict) and 'tree' in att:
        for a in att['tree']:
            if a['type'] == 'tree':
                sub = get_tree('mhvnsnt/western-heart', a['sha'])
                files = [(x['path'], x.get('size'), x['sha'][:12]) for x in sub.get('tree', []) if x['type'] == 'blob']
                print(f'  attires/{a["path"]}/: {files}')

# --- Bannon: No Mercy face textures? ---
b = json.load(open('/home/hatch/workspace/bannon-wh-pullover/bannon_tree.json'))
broot = b['root_tree']
for parts in [['teardown', 'wwf-no-mercy', 'extracted', 'textures'],
              ['customization', 'parts', 'no-mercy', 'faces']]:
    t = descend('mhvnsnt/Bannon', broot, parts)
    if t is None:
        print('Bannon', '/'.join(parts), ': NOT FOUND'); continue
    if isinstance(t, dict) and t.get('type') == 'blob':
        print('Bannon', '/'.join(parts), ': is a blob'); continue
    hits = [e for e in t.get('tree', []) if 'Undertaker' in e['path'] or 'Kane' in e['path']]
    print(f'Bannon {"/".join(parts)}/: {len(t.get("tree", []))} entries, Undertaker/Kane hits: {len(hits)}')
    for e in hits:
        print('  ', e['path'], e.get('size'), e['sha'])
    print('   truncated:', t.get('truncated'))
