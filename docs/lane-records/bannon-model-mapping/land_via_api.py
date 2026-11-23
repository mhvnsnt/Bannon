#!/usr/bin/env python3
"""Land the model mapping via the GitHub Git Data API (no local git).
Blobs -> tree -> commit -> branch ref -> PR. Never prints the token."""
import json, os, re, sys, urllib.request

W = '/home/hatch/workspace/bannon-model-mapping'
REPO = 'mhvnsnt/Bannon'
BASE_BRANCH = 'muse/web-upgrade'
NEW_BRANCH = 'muse/model-mapping'

# Read PAT from the MPersona .env (same credential the workspace uses for git).
token = None
for line in open('/home/hatch/workspace/mpersona-scaffold/.env'):
    m = re.match(r'GITHUB_PERSONAL_ACCESS_TOKEN=(.+)', line.strip())
    if m:
        token = m.group(1).strip().strip('"').strip("'")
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
    req.add_header('User-Agent', 'bannon-model-mapping-lane')
    with urllib.request.urlopen(req) as r:
        return json.load(r)

files = {
    'docs/model-mapping/MODEL_MAPPING.md': 'MODEL_MAPPING.md',
    'docs/model-mapping/mapping_481.json': 'mapping_481.json',
    'docs/model-mapping/mapping_roster.json': 'mapping_roster.json',
    'docs/model-mapping/mapping_new_canon.json': 'mapping_new_canon.json',
    'docs/model-mapping/build_mapping.py': 'build_mapping.py',
}

# 1. Base branch tip + tree
base = api('GET', f'/repos/{REPO}/branches/{BASE_BRANCH}')
base_sha = base['commit']['sha']
base_tree = base['commit']['commit']['tree']['sha']
print('base branch', BASE_BRANCH, 'tip', base_sha[:12], 'tree', base_tree[:12])

# 2. Blobs
tree_entries = []
for repo_path, local in files.items():
    content = open(os.path.join(W, local), encoding='utf-8').read()
    blob = api('POST', f'/repos/{REPO}/git/blobs',
               {'content': content, 'encoding': 'utf-8'})
    tree_entries.append({'path': repo_path, 'mode': '100644', 'type': 'blob',
                         'sha': blob['sha']})
    print('blob', repo_path, blob['sha'][:12], len(content), 'bytes')

# 3. Tree
tree = api('POST', f'/repos/{REPO}/git/trees',
           {'base_tree': base_tree, 'tree': tree_entries})
print('tree', tree['sha'][:12])

# 4. Commit
commit = api('POST', f'/repos/{REPO}/git/commits',
             {'message': 'Model mapping: everyone gets a real model (481 + roster + book + new canon)\n\nMaps every character to a real model: the 481 canon list re-based on PR #143\n(HIGH 4 / MEDIUM 4 / LOW 127 / UNDECODABLE 344 / PENDING 1 / NONE 1 — 2K26 and\nJOEMASHUPS add zero to the 481, verified by name match), the 59-entry in-game\nroster (34 wired, 9 GLB-not-wired, 6 on PR #157, 10 gaps), the 41 Book 3\ncharacters, and the 29 new-canon people from 2K26 + JOEMASHUPS (Drake Vane =\nRandy Orton confirmed; PAC -> "The Bastard" proposed with the show\ndisambiguation). Gap list + 10-step wiring plan included.',
              'tree': tree['sha'], 'parents': [base_sha]})
print('commit', commit['sha'][:12])

# 5. Branch ref
try:
    ref = api('POST', f'/repos/{REPO}/git/refs',
              {'ref': f'refs/heads/{NEW_BRANCH}', 'sha': commit['sha']})
    print('branch', NEW_BRANCH, 'created')
except urllib.error.HTTPError as e:
    body = e.read().decode()
    if 'already exists' in body:
        print('branch', NEW_BRANCH, 'already exists — NOT force-updating; stop here')
        sys.exit(2)
    raise

# 6. PR
pr_body = """## Model mapping — everyone gets a real model

Maps every character to a real model, so the procedural Three.js models can go away.
Built from PR #143's coverage data, re-based with everything that landed since.

**Headline numbers**

| Population | Total | Has a real model | Wired today | Gap |
|---|---:|---:|---:|---:|
| 481 canon list | 481 | 479 have a source model | 0 wired GLBs | 2 (Raven, Big Show) |
| In-game roster | 59 | 49 | 34 wired | 10 |
| Book 3 roster | 41 | ~28 | 9 have a game GLB | ~13 |
| 2K26 wrestlers / JOEMASHUPS | 10 / 19 | 10 / 19 | 0 (staged / sibling lane) | 0 |

**Key findings**

- The 2K26 full pull and JOEMASHUPS mods add **zero** to the 481 (verified by name match) — they cover 29 NEW people outside the 481.
- The gap is wiring and conversion, not sourcing: 344 KoC2-only wrestlers need the decoder, 127 VPW2-only need OBJ→GLB conversion + rigging, 4 HIGH need a 2K22 `.mdl`→GLB converter.
- 9 roster entries have a GLB in the repo but no `model_sources` in roster.json — wiring is a roster.json edit each.
- Drake Vane = Randy Orton (confirmed by Mars); PAC → "The Bastard" proposed, with the show disambiguation recorded (the wrestler ≠ the show about Bannon).
- Zenith collision flagged: book character Zenith vs v2 suggested name "Zenith" for #328 (Tenzan).

**Files:** `docs/model-mapping/MODEL_MAPPING.md` (the doc + gap list + 10-step wiring plan),
`mapping_481.json`, `mapping_roster.json`, `mapping_new_canon.json`, `build_mapping.py` (regenerator).

No merges — Mars reviews first.
"""
pr = api('POST', f'/repos/{REPO}/pulls',
         {'title': 'Model mapping: everyone gets a real model (481 + roster + book + new canon)',
          'head': NEW_BRANCH, 'base': BASE_BRANCH, 'body': pr_body,
          'maintainer_can_modify': False})
print('PR:', pr.get('html_url'), '| number:', pr.get('number'), '| mergeable:', pr.get('mergeable'))
