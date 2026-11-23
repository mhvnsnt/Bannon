#!/usr/bin/env python3
"""Land the Zenith-collision fix on the existing muse/model-mapping branch
(PR #172) via the GitHub Git Data API (no local git).
Blobs -> tree -> commit -> PATCH branch ref (fast-forward only).
Never prints the token."""
import json, os, re, sys, urllib.request, urllib.error

W = '/home/hatch/workspace/bannon-model-mapping'
REPO = 'mhvnsnt/Bannon'
BRANCH = 'muse/model-mapping'

token = None
for line in open('/home/hatch/workspace/mpersona-scaffold/.env'):
    m = re.match(r'GITHUB_PERSONAL_ACCESS_TOKEN=(.+)', line.strip())
    if m:
        token = m.group(1)
        break
if not token:
    print('ERROR: no GITHUB_PERSONAL_ACCESS_TOKEN in .env')
    sys.exit(1)

def api(method, path, body=None):
    url = f'https://api.github.com{path}'
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header('Authorization', f'Bearer {token}')
    req.add_header('Accept', 'application/vnd.github+json')
    req.add_header('User-Agent', 'bannon-zenith-fix')
    with urllib.request.urlopen(req) as r:
        return json.load(r)

files = {
    'docs/model-mapping/MODEL_MAPPING.md': 'MODEL_MAPPING.md',
    'docs/model-mapping/mapping_481.json': 'mapping_481.json',
    'docs/model-mapping/tenzan-328.md': 'tenzan-328.md',
}

# 1. Current branch tip + tree
branch = api('GET', f'/repos/{REPO}/branches/{BRANCH}')
tip_sha = branch['commit']['sha']
tip_tree = branch['commit']['commit']['tree']['sha']
print('branch', BRANCH, 'tip', tip_sha[:12], 'tree', tip_tree[:12])

# 2. Blobs
tree_entries = []
for repo_path, local in files.items():
    content = open(os.path.join(W, local), encoding='utf-8').read()
    blob = api('POST', f'/repos/{REPO}/git/blobs',
               {'content': content, 'encoding': 'utf-8'})
    tree_entries.append({'path': repo_path, 'mode': '100644', 'type': 'blob',
                         'sha': blob['sha']})
    print('blob', repo_path, blob['sha'][:12], len(content), 'bytes')

# 3. Tree (base = current branch tree, so only these files change)
tree = api('POST', f'/repos/{REPO}/git/trees',
           {'base_tree': tip_tree, 'tree': tree_entries})
print('tree', tree['sha'][:12])

# 4. Commit (parent = current tip => fast-forward)
commit = api('POST', f'/repos/{REPO}/git/commits',
             {'message': 'Zenith collision resolved: Zenith stays with the book character; #328 Tenzan renamed Kazan (draft)\n\nMars\'s ruling 2026-11-20: his book character ALWAYS overwrites suggestion names.\nSo "Zenith" stays with the Book 3 character, and #328 (Hiroyoshi Tenzan) gets a\nnew suggested name: Kazan (Japanese for "volcano" — the violent mountain), DRAFT\npending Mars\'s approval. Tenzan\'s numbers: LP 8, Exp 4, SU 8 (real name Hiroyoshi\nYamamoto, born March 23, 1971, Kyoto — verified; an earlier brief wrongly said\nFeb 5, Kofu). Full draft entry in docs/model-mapping/tenzan-328.md. The v2 canon\nlist itself still says "Zenith" for #328 — needs a follow-up update in the verify\nprogram.',
              'tree': tree['sha'], 'parents': [tip_sha]})
print('commit', commit['sha'][:12])

# 5. Fast-forward the branch ref (no force — parent is the current tip)
ref = api('PATCH', f'/repos/{REPO}/git/refs/heads/{BRANCH}',
          {'sha': commit['sha'], 'force': False})
print('branch', BRANCH, 'updated to', ref['object']['sha'][:12])

# 6. Verify PR #172 still open + mergeable
pr = api('GET', f'/repos/{REPO}/pulls/172')
print('PR #172:', pr.get('state'), '| mergeable:', pr.get('mergeable'),
      '| head:', pr.get('head', {}).get('sha', '')[:12])
