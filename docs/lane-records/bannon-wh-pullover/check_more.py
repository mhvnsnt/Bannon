#!/usr/bin/env python3
"""Check WH vainabel/anatomy + Bannon teardown/ + assets/models/face/ for the textures."""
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

# WH anatomy
ref = api('https://api.github.com/repos/mhvnsnt/western-heart/git/ref/heads/main')
commit = api(f'https://api.github.com/repos/mhvnsnt/western-heart/git/commits/{ref["object"]["sha"]}')
wh_root = commit['tree']['sha']
t = descend('mhvnsnt/western-heart', wh_root, ['roster', 'vainabel', 'anatomy'])
print('--- WH roster/vainabel/anatomy/ ---')
if t is None:
    print('NOT FOUND')
else:
    for e in t.get('tree', []):
        print(' ', e['type'], e['path'], e.get('size', ''), e.get('sha', '')[:12])

# WH cain-elias: any other subtrees? (already know: ATTIRE-SLOTS.md, CANON.md, attires/)
# Check WH roster/ root for other cain/vain dirs
t = descend('mhvnsnt/western-heart', wh_root, ['roster'])
print('--- WH roster/ top-level (cain/vain/undertaker/kane matches) ---')
for e in t.get('tree', []):
    if any(k in e['path'].lower() for k in ('cain', 'vain', 'abel', 'elias', 'undertaker', 'kane')):
        print(' ', e['type'], e['path'])

# Bannon teardown?
b = json.load(open('/home/hatch/workspace/bannon-wh-pullover/bannon_tree.json'))
broot = b['root_tree']
t = descend('mhvnsnt/Bannon', broot, ['teardown'])
print('--- Bannon teardown/ ---')
if t is None:
    print('NOT FOUND at root')
else:
    print('entries:', [e['path'] for e in t.get('tree', [])][:20])
t = descend('mhvnsnt/Bannon', broot, ['assets', 'models', 'face'])
print('--- Bannon assets/models/face/ ---')
if t is None:
    print('NOT FOUND')
else:
    hits = [e for e in t.get('tree', []) if 'Undertaker' in e['path'] or 'Kane' in e['path']]
    print('entries:', len(t.get('tree', [])), '| Undertaker/Kane hits:', [(e['path'], e.get('size'), e['sha'][:12]) for e in hits])
