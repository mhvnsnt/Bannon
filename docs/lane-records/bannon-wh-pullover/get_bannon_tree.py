#!/usr/bin/env python3
"""Navigate Bannon's muse/web-upgrade tree to the Cain/Vain attire dirs (no clone)."""
import json, os, subprocess, sys

TOKEN = None
with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
    for line in f:
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            TOKEN = line.strip().split('=', 1)[1]
            break
if not TOKEN:
    print('ABORT: no token'); sys.exit(1)

def api(url):
    out = subprocess.run(['curl', '-s', '-H', f'Authorization: Bearer {TOKEN}',
                          '-H', 'Accept: application/vnd.github+json', url],
                         capture_output=True, text=True, timeout=120)
    if out.returncode != 0:
        raise RuntimeError(f'curl failed: {out.stderr[:200]}')
    return json.loads(out.stdout)

# base ref
ref = api('https://api.github.com/repos/mhvnsnt/Bannon/git/ref/heads/muse/web-upgrade')
base_sha = ref['object']['sha']
print('base muse/web-upgrade @', base_sha)
commit = api(f'https://api.github.com/repos/mhvnsnt/Bannon/git/commits/{base_sha}')
root_tree = commit['tree']['sha']
print('root tree:', root_tree)

def get_tree(sha):
    return api(f'https://api.github.com/repos/mhvnsnt/Bannon/git/trees/{sha}')

def descend(tree_sha, parts):
    """Walk down path parts, return the subtree object for the last part."""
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

def list_blobs(tree_obj, prefix):
    """List all blobs in a (non-recursive) tree object."""
    out = []
    for e in tree_obj.get('tree', []):
        if e['type'] == 'blob':
            out.append((prefix + e['path'], e.get('size'), e['sha']))
    return out

results = {}
for name, parts in [
    ('cain_elias', ['assets', 'characters', 'cain_elias']),
    ('vain_abel', ['assets', 'characters', 'vain_abel']),
    ('assets_models', ['assets', 'models']),
    ('assets_characters', ['assets', 'characters']),
]:
    t = descend(root_tree, parts)
    if t is None:
        print(f'{name}: NOT FOUND'); results[name] = None; continue
    if isinstance(t, dict) and t.get('type') == 'blob':
        print(f'{name}: is a blob, not a tree'); results[name] = t; continue
    blobs = list_blobs(t, '/'.join(parts) + '/')
    subtrees = [e['path'] for e in t.get('tree', []) if e['type'] == 'tree']
    print(f'{name}: {len(blobs)} blobs, {len(subtrees)} subtrees')
    results[name] = {'blobs': blobs, 'subtrees': subtrees, 'truncated': t.get('truncated')}

json.dump({'base_sha': base_sha, 'root_tree': root_tree,
           'cain_elias': results.get('cain_elias'),
           'vain_abel': results.get('vain_abel'),
           'assets_models': results.get('assets_models'),
           'assets_characters': results.get('assets_characters')},
          open('bannon_tree.json', 'w'), indent=1)
print('wrote bannon_tree.json')
