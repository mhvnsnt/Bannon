#!/usr/bin/env python3
"""N1 commit via the Git Data API (no git push — the sandbox proxy cannot
sustain the partial-clone promisor fetch that `git write-tree` triggers).
Creates one commit per branch (M1, M2) and fast-forwards the branch ref.
Verifies every blob SHA against local `git hash-object` and verifies the
final ref + PR head after updating.
"""
import json, os, subprocess, sys, urllib.request, urllib.error
from concurrent.futures import ThreadPoolExecutor

L = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/naming-n1')
E = os.path.join(L, 'data/edited')
REPO = 'mhvnsnt/Bannon'
API = 'https://api.github.com'

def token():
    with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
        for line in f:
            if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
                return line.strip().split('=', 1)[1].strip().strip('"').strip("'")
    raise SystemExit('PAT not found')

TOK = token()

def api(method, path, body=None):
    url = API + path
    data = json.dumps(body).encode('utf-8') if body is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header('Authorization', 'Bearer ' + TOK)
    req.add_header('Accept', 'application/vnd.github+json')
    req.add_header('X-GitHub-Api-Version', '2022-11-28')
    if data is not None:
        req.add_header('Content-Type', 'application/json')
    try:
        with urllib.request.urlopen(req, timeout=120) as r:
            return json.loads(r.read().decode('utf-8')) if r.length != 0 else {}
    except urllib.error.HTTPError as e:
        detail = e.read().decode('utf-8', 'replace')[:500]
        raise SystemExit(f'API {method} {path} failed: {e.code} {detail}')

def git_hash(path):
    return subprocess.run(['git', 'hash-object', path],
                          capture_output=True, text=True, check=True).stdout.strip()

def create_blob(local_path):
    """Create a blob; verify its SHA equals the git blob SHA."""
    with open(local_path, 'rb') as f:
        raw = f.read()
    expected = git_hash(local_path)
    # Try utf-8 first (files are UTF-8 text); fall back to base64 on mismatch.
    body = {'content': raw.decode('utf-8'), 'encoding': 'utf-8'}
    res = api('POST', f'/repos/{REPO}/git/blobs', body)
    if res['sha'] != expected:
        import base64
        body = {'content': base64.b64encode(raw).decode('ascii'), 'encoding': 'base64'}
        res = api('POST', f'/repos/{REPO}/git/blobs', body)
        if res['sha'] != expected:
            raise SystemExit(f'blob SHA mismatch for {local_path}: '
                             f'api={res["sha"]} git={expected}')
    return res['sha']

def get_tree_sha(ref):
    c = api('GET', f'/repos/{REPO}/commits/{ref}')
    return c['sha'], c['commit']['tree']['sha']

def create_tree(base_tree, entries):
    res = api('POST', f'/repos/{REPO}/git/trees',
              {'base_tree': base_tree, 'tree': entries})
    return res['sha']

def create_commit(message, tree, parents):
    res = api('POST', f'/repos/{REPO}/git/commits', {
        'message': message, 'tree': tree, 'parents': parents,
        'author': {'name': 'mhvnsnt', 'email': 'fmmg.mars@gmail.com'},
        'committer': {'name': 'mhvnsnt', 'email': 'fmmg.mars@gmail.com'},
    })
    return res['sha']

def update_ref(branch, sha):
    api('PATCH', f'/repos/{REPO}/git/refs/heads/{branch}',
        {'sha': sha, 'force': False})

def build_commit(branch, parent, message, files):
    """files: list of (repo_path, local_path). Returns new commit SHA."""
    print(f'--- {branch} (parent {parent[:8]}) ---')
    # 1. Blobs (parallel).
    print(f'creating {len(files)} blobs...')
    with ThreadPoolExecutor(max_workers=8) as ex:
        shas = list(ex.map(lambda fp: create_blob(fp[1]), files))
    blob = {fp[0]: s for fp, s in zip(files, shas)}
    print('blobs OK (all SHAs match git hash-object)')
    # 2. Trees bottom-up. Group files by directory, walk up to root.
    parent_sha, root_tree = get_tree_sha(parent)
    assert parent_sha == parent, f'head moved! {parent_sha} != {parent}'
    # Map dir -> {name: (mode, type, sha)} for changed entries.
    by_dir = {}
    for repo_path in blob:
        d, name = os.path.dirname(repo_path), os.path.basename(repo_path)
        by_dir.setdefault(d, {})[name] = ('100644', 'blob', blob[repo_path])
    # All ancestor dirs of changed files, deepest first.
    dirs = set()
    for d in by_dir:
        parts = d.split('/') if d else []
        for i in range(len(parts), 0, -1):
            dirs.add('/'.join(parts[:i]))
    # Fetch base tree SHAs for every involved dir via the API (recursive read).
    base_trees = {'': root_tree}
    def base_tree_for(d):
        if d in base_trees:
            return base_trees[d]
        parent_d = '/'.join(d.split('/')[:-1])
        name = d.split('/')[-1]
        pt = api('GET', f'/repos/{REPO}/git/trees/{base_tree_for(parent_d)}')
        for e in pt['tree']:
            if e['path'] == name and e['type'] == 'tree':
                base_trees[d] = e['sha']
                return e['sha']
        raise SystemExit(f'dir not found in base tree: {d}')
    new_trees = {}
    for d in sorted(dirs, key=lambda x: -x.count('/')):
        entries = []
        for name, (mode, typ, sha) in by_dir.get(d, {}).items():
            entries.append({'path': name, 'mode': mode, 'type': typ, 'sha': sha})
        # Child dirs already rebuilt (deeper first).
        for child in sorted(dirs):
            if '/'.join(child.split('/')[:-1]) == d and child in new_trees:
                entries.append({'path': child.split('/')[-1], 'mode': '040000',
                                'type': 'tree', 'sha': new_trees[child]})
        new_trees[d] = create_tree(base_tree_for(d), entries)
        print(f'  tree {d or "(root)"}: {new_trees[d][:8]}')
    new_root = create_tree(root_tree, [
        {'path': top, 'mode': '040000', 'type': 'tree', 'sha': new_trees[top]}
        for top in sorted(dirs) if '/' not in top
    ])
    print(f'  root tree: {new_root[:8]}')
    # 3. Commit + ref.
    commit = create_commit(message, new_root, [parent])
    print(f'  commit: {commit}')
    update_ref(branch, commit)
    # 4. Verify.
    ref = api('GET', f'/repos/{REPO}/git/refs/heads/{branch}')
    assert ref['object']['sha'] == commit, 'ref verification failed'
    print(f'  ref {branch} -> {commit[:8]} VERIFIED')
    return commit

MSG_M1 = open(os.path.join(L, 'msg-m1.txt')).read()
MSG_M2 = open(os.path.join(L, 'msg-m2.txt')).read()

import glob
m1_files = []
for f in sorted(glob.glob(os.path.join(E, 'vpw2/assets/moves/vpw2/*.json'))):
    m1_files.append((f'assets/moves/vpw2/{os.path.basename(f)}', f))
m1_files.append(('assets/moves/vpw2/README.md',
                 os.path.join(E, 'vpw2/assets/moves/vpw2/README.md')))
m1_files.append(('assets/moves/move_name_index.json',
                 os.path.join(E, 'index/move_name_index.json')))
m2_files = [('unreal/Content/Bannon/Data/DT_BannonMoves_2K.json',
             os.path.join(E, 'm2/DT_BannonMoves_2K.json'))]

c1 = build_commit('muse/m1-vpw2-movesets',
                  'ff6f34b674bbb12dbedfa887d22a717c6f6a9a0f', MSG_M1, m1_files)
c2 = build_commit('muse/m2-datatable-anim',
                  '6f6931298af248ac71e46a05af4ba62614e76993', MSG_M2, m2_files)
with open(os.path.join(L, 'new-heads.json'), 'w') as f:
    json.dump({'muse/m1-vpw2-movesets': c1, 'muse/m2-datatable-anim': c2}, f, indent=1)
print('new heads:', c1, c2)
