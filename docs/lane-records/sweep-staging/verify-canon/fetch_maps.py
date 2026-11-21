#!/usr/bin/env python3
"""Fetch repo trees and build compact SHA maps for delete-after-verify.
- Bannon: basename -> {blob SHAs} across main, muse/web-upgrade, and all 41 PR head branches
  (only for basenames present in work/already.txt).
- Bannon clone HEAD trees: path -> SHA for f17aabf, 89078a1, 8075e7d2, 790f721c.
- WH: teardown subtree path -> SHA for muse/jp-sourcing and muse/koc2 branches.
Writes compact JSON maps to /tmp/sweep-verify-canon/. No raw trees saved.
"""
import json, os, subprocess, urllib.request, urllib.parse, sys

WORK = os.path.expanduser('~/workspace/sweep-verify-canon/work')
OUT = '/tmp/sweep-verify-canon'
os.makedirs(OUT, exist_ok=True)

TOKEN = subprocess.run(['bash', '-c',
    "grep -m1 '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2- | tr -d '\"'"],
    capture_output=True, text=True).stdout.strip()

def api(path):
    req = urllib.request.Request('https://api.github.com' + path,
        headers={'Authorization': f'Bearer {TOKEN}', 'Accept': 'application/vnd.github+json'})
    return json.load(urllib.request.urlopen(req, timeout=120))

# --- needed basenames from already.txt ---
needed = set()
for line in open(os.path.join(WORK, 'already.txt')):
    p = line.rstrip('\n').split(' ', 1)[1]
    needed.add(os.path.basename(p))
print('needed basenames:', len(needed), flush=True)

bmap = {}  # basename -> set of shas
def add_tree_entries(entries):
    for e in entries:
        if e.get('type') != 'blob':
            continue
        b = os.path.basename(e['path'])
        if b in needed:
            bmap.setdefault(b, set()).add(e['sha'])

# main + web-upgrade from saved trees
for name in ['main', 'webup']:
    d = json.load(open(os.path.join(WORK, f'tree-{name}.json')))
    add_tree_entries(d.get('tree', []))
    print(f'{name}: map size {len(bmap)}', flush=True)

BRANCHES = [
    'ci/self-hosted-light-workflows', 'muse/owner-source-integration', 'muse/owner-multisource',
    'muse/owner-arena-suite', 'docs/sourcing-rule-xbox', 'muse/w1-mdickie-doc-fixes',
    'muse/w1-carry-firemans-slot', 'muse/w1-wireup-count-fixes', 'muse/w5-northstars-wiring',
    'muse/w5-northstars-p5-p9', 'muse/w3-mdickie', 'muse/w3-mdickie-ue', 'muse/w4-2k19-glb',
    'muse/book-match-wiring', 'muse/owner-uvpw-reverse', 'muse/pulled-in-roster',
    'muse/bookchar-numbers', 'muse/m4-wmxix-moves', 'muse/m2-datatable-anim',
    'muse/m1-vpw2-movesets', 'muse/web-upgrade-exertion-plan', 'muse/m5-physics-seam',
    'muse/web-upgrade-regression', 'muse/d4a-bios-a', 'muse/d4b-bios-b', 'muse/l1-canon-landing',
    'muse/web-upgrade-mocapkit', 'muse/k3-tekken-wmxix-koc2-study', 'muse/m3-nomercy-moves',
    'muse/d4c-bios-c', 'muse/k1-aki-move-study', 'muse/w3b-we-match-engine',
    'muse/a1-2k19-arenas', 'muse/k2-2k-move-study', 'muse/model-coverage',
    'muse/s5-physics-wireup', 'muse/model-upgrade-sourcing', 'muse/mod-content-hunt',
    'muse/side-by-side-viewer', 'muse/jhips-root-motion', 'muse/industry-pull',
]
for br in BRANCHES:
    try:
        d = api(f"/repos/mhvnsnt/Bannon/git/trees/{urllib.parse.quote(br, safe='')}?recursive=1")
        add_tree_entries(d.get('tree', []))
        print(f'{br}: {len(d.get("tree", []))} entries, trunc={d.get("truncated")}, map={len(bmap)}', flush=True)
    except Exception as e:
        print(f'{br}: ERROR {e}', flush=True)

json.dump({k: sorted(v) for k, v in bmap.items()}, open(os.path.join(OUT, 'bannon-basename-shas.json'), 'w'))
print('saved bannon-basename-shas.json, basenames:', len(bmap), flush=True)

# --- clone HEAD trees (path -> SHA) ---
for sha in ['f17aabf5253a4f77d3b984439b1d69bd4af4664c', '89078a1e6360ff0fe6baab17584ebd31002cb58f',
            '8075e7d225e3d31712016cfcf7cf32d0280238b4', '790f721c3cab62b7a6dfcc822185d6671f6c6fde']:
    d = api(f"/repos/mhvnsnt/Bannon/git/trees/{sha}?recursive=1")
    m = {e['path']: e['sha'] for e in d.get('tree', []) if e.get('type') == 'blob'}
    json.dump(m, open(os.path.join(OUT, f'headtree-{sha[:12]}.json'), 'w'))
    print(f'headtree {sha[:12]}: {len(m)} blobs, trunc={d.get("truncated")}', flush=True)

# --- WH teardown subtrees ---
def subtree_map(repo, branch, subpath):
    top = api(f"/repos/mhvnsnt/{repo}/git/trees/{urllib.parse.quote(branch, safe='')}")
    # walk down subpath
    cur = top.get('tree', [])
    parts = subpath.split('/')
    sha = None
    for part in parts:
        hit = [e for e in cur if e['path'] == part]
        if not hit:
            return None, f'path part {part} not found under {branch}'
        sha = hit[0]['sha']
        if hit[0]['type'] == 'tree':
            cur = api(f"/repos/mhvnsnt/{repo}/git/trees/{sha}").get('tree', [])
    # fetch the subtree recursively
    d = api(f"/repos/mhvnsnt/{repo}/git/trees/{sha}?recursive=1")
    m = {e['path']: e['sha'] for e in d.get('tree', []) if e.get('type') == 'blob'}
    return (m, d.get('truncated'))

for repo, branch, sub, out in [
    ('western-heart', 'muse/jp-sourcing', 'teardown/virtual-pro-wrestling-2', 'wh-jp-teardown.json'),
    ('western-heart', 'muse/koc2', 'teardown/king-of-colosseum-2', 'wh-koc2-teardown.json'),
]:
    m, trunc = subtree_map(repo, branch, sub)
    if m is None:
        print(f'{branch} {sub}: {trunc}', flush=True)
    else:
        json.dump(m, open(os.path.join(OUT, out), 'w'))
        print(f'{branch} {sub}: {len(m)} blobs, trunc={trunc}', flush=True)
print('DONE', flush=True)
