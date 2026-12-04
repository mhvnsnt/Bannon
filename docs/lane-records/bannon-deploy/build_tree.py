#!/usr/bin/env python3
"""Build muse/deploy-2026-11-20 via the Git Data API (no git CLI).

Steps:
  1. Resolve every union file to its final blob SHA:
     - merged files (HTML x2, JSON x8, text x5): create NEW blobs from merge/out/
     - rule-resolved: 10 easy-moves clips + aki_to_bannon.py -> #158; exertion_truth.cjs -> #163
     - everything else: the (single / identical) blob SHA from filemap.json
  2. Fetch modes for the changed files (recursive tree per branch, fallback per-dir).
  3. Create tree (base_tree = muse/web-upgrade tree) + commit + ref.
  4. Verify the pushed branch (HTML blob SHAs, file count).
"""
import base64, json, os, sys, time, urllib.request, urllib.error

WORK = os.path.expanduser('~/workspace/bannon-deploy')
REPO = 'mhvnsnt/Bannon'
BASE_SHA = '2bf2c80ef78430da48fb801d4ad70f38714be147'
BASE_TREE = 'e79b804b1aa181b1429ec776202ae781493ff156'
BRANCH = 'muse/deploy-2026-11-20'

TOKEN = None
def api(method, path, payload=None):
    url = f'https://api.github.com/repos/{REPO}{path}'
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method,
        headers={'Authorization': f'Bearer {TOKEN}', 'Accept': 'application/vnd.github+json',
                 'Content-Type': 'application/json'})
    try:
        with urllib.request.urlopen(req) as r:
            body = r.read()
            return json.loads(body) if body else {}
    except urllib.error.HTTPError as e:
        body = e.read().decode(errors='replace')[:500]
        raise RuntimeError(f'API {method} {path} -> HTTP {e.code}: {body}')

# merged files: repo path -> local merged output
MERGED = {
    'BANNON_v150.html': 'merge/out/BANNON_v150.html',
    'BANNON_v150.src.html': 'merge/out/BANNON_v150.src.html',
    'assets/moves/bannon_move_library.json': 'merge/out/json/assets__moves__bannon_move_library.json',
    'assets/moves/clips_available.json': 'merge/out/json/assets__moves__clips_available.json',
    'assets/moves/combat_clip_map.json': 'merge/out/json/assets__moves__combat_clip_map.json',
    'assets/moves/fbx_move_map.json': 'merge/out/json/assets__moves__fbx_move_map.json',
    'assets/moves/move_clip_map.json': 'merge/out/json/assets__moves__move_clip_map.json',
    'roster.json': 'merge/out/json/roster.json',
    'src/data/roster.json': 'merge/out/json/src__data__roster.json',
    'src/data/model_sources.json': 'merge/out/json/src__data__model_sources.json',
    'src/data/model_sources.ts': 'merge/out/text/src__data__model_sources.ts',
    'tools/mocap/auto_map_moves.cjs': 'merge/out/text/tools__mocap__auto_map_moves.cjs',
    'tools/mocap/map_combat_moves.cjs': 'merge/out/text/tools__mocap__map_combat_moves.cjs',
    'tools/models/gen_model_wiring.py': 'merge/out/text/tools__models__gen_model_wiring.py',
    'tools/models/patch_roster.py': 'merge/out/text/tools__models__patch_roster.py',
}
# rule-resolved multi-PR files: repo path -> winning PR
WINNERS = {
    'tools/aki/aki_to_bannon.py': '158',
    'tools/harness/exertion_truth.cjs': '163',
}
EASY_CLIPS_WINNER = '158'  # #156 vs #158 clips -> #158 (converter v3.1)

def resolve_blobs():
    fmap = json.load(open(f'{WORK}/filemap.json'))
    resolved = {}  # path -> (sha, source_pr_or_merged)
    for path, prs in fmap.items():
        if path in MERGED:
            continue  # created as new blob below
        if path in WINNERS:
            pr = WINNERS[path]
            resolved[path] = (prs[pr], f'PR#{pr} (rule)')
            continue
        if path.startswith('assets/moves/clips/') and '158' in prs and len(prs) > 1:
            resolved[path] = (prs['158'], 'PR#158 (rule)')
            continue
        shas = set(prs.values())
        assert len(shas) == 1, f'{path}: {len(shas)} distinct blobs, no rule! PRs {sorted(prs)}'
        pr = sorted(prs)[0]
        resolved[path] = (prs[pr], f'PR#{pr}' + (f' (+{len(prs)-1} identical)' if len(prs) > 1 else ''))
    return resolved

def fetch_modes(resolved):
    """Get the git mode for each resolved file from its source PR branch.
    Tries the recursive tree per branch (1 call/branch); falls back to 100644
    with a warning if truncated (modes are near-universally 100644 in this repo;
    nothing in the deploy is executed via its mode bit)."""
    branches = json.load(open(f'{WORK}/branches.json'))
    # map source PR -> branch ref
    pr_branch = {pr: v[0] for pr, v in branches.items()}
    # which branches do we need trees for?
    need = {}
    for path, (sha, src) in resolved.items():
        pr = src.split()[0].replace('PR#', '').split(' ')[0]
        need.setdefault(pr_branch[pr], []).append(path)
    modes = {}
    for branch, paths in need.items():
        try:
            t = api('GET', f'/git/trees/{branch}?recursive=1')
        except Exception as e:
            print(f'  WARN: recursive tree for {branch} failed ({e}); defaulting to 100644')
            for p in paths:
                modes[p] = '100644'
            continue
        if t.get('truncated'):
            print(f'  WARN: recursive tree for {branch} truncated; defaulting to 100644')
            for p in paths:
                modes[p] = '100644'
            continue
        by_path = {e['path']: e for e in t['tree']}
        for p in paths:
            e = by_path.get(p)
            modes[p] = e['mode'] if e else '100644'
            if e and e['mode'] != '100644':
                print(f'  NOTE: {p} mode={e["mode"]} (branch {branch})')
    return modes

def create_blobs():
    import time
    created = {}
    for path, local in MERGED.items():
        full = os.path.join(WORK, local)
        data = open(full, 'rb').read()
        assert b'<<<<<<<' not in data, f'{path}: STILL HAS CONFLICT MARKERS'
        b64 = base64.b64encode(data).decode()
        r = api('POST', '/git/blobs', {'content': b64, 'encoding': 'base64'})
        created[path] = r['sha']
        print(f'  blob {path}: {len(data)}B -> {r["sha"][:12]}')
        time.sleep(3)  # secondary rate-limit insurance (burst limit hit 2026-11-20 01:54Z)
    return created

def main():
    global TOKEN
    TOKEN = open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')).read()
    TOKEN = [l for l in TOKEN.splitlines() if l.startswith('GITHUB_PERSONAL_ACCESS_TOKEN=')][0].split('=', 1)[1]
    print('=== STEP 1: resolve blobs ===')
    resolved = resolve_blobs()
    print(f'  {len(resolved)} files resolved to existing blobs')
    print('=== STEP 2: create blobs for merged files ===')
    ckpt_blobs = f'{WORK}/deploy-blobs.json'
    if os.path.exists(ckpt_blobs):
        created = json.load(open(ckpt_blobs))
        print(f'  RESUMED {len(created)} created blobs from {ckpt_blobs}')
    else:
        created = create_blobs()
        json.dump(created, open(ckpt_blobs, 'w'), indent=1)
    print('=== STEP 3: fetch modes ===')
    ckpt_modes = f'{WORK}/deploy-modes.json'
    if os.path.exists(ckpt_modes):
        modes = json.load(open(ckpt_modes))
        print(f'  RESUMED {len(modes)} modes from {ckpt_modes}')
    else:
        modes = fetch_modes(resolved)
        json.dump(modes, open(ckpt_modes, 'w'), indent=1)
    print('=== STEP 4: create tree (chunked) ===')
    tree = []
    for path, (sha, src) in resolved.items():
        tree.append({'path': path, 'mode': modes.get(path, '100644'), 'type': 'blob', 'sha': sha})
    for path, sha in created.items():
        tree.append({'path': path, 'mode': '100644', 'type': 'blob', 'sha': sha})
    print(f'  tree entries: {len(tree)} (base_tree {BASE_TREE[:12]})')
    # GitHub 422-times-out on a single 544-entry tree POST against this repo's
    # 10,390-entry base tree (2026-11-21). Chain small chunks instead: each POST
    # applies ~100 entries onto the previous chunk's tree.
    base = BASE_TREE
    CHUNK = 100
    for i in range(0, len(tree), CHUNK):
        chunk = tree[i:i + CHUNK]
        r = api('POST', '/git/trees', {'base_tree': base, 'tree': chunk})
        base = r['sha']
        print(f'  chunk {i // CHUNK + 1}: {len(chunk)} entries -> tree {base[:12]}')
        time.sleep(2)
    tree_sha = base
    print(f'  tree created: {tree_sha}')
    print('=== STEP 5: create commit ===')
    msg = ('Deploy 2026-11-20: merge 25 landed PRs into one verified playable build\n\n'
           'Integration branch off muse/web-upgrade (2bf2c80e). Merges, in order:\n'
           '#153 load order, #171 playability, #150 theory, #151 game-feel,\n'
           '#152 retarget, #155 variants, #156 easy moves, #158 converter v3,\n'
           '#157 coverage, #159 rope fix, #160-163 exertion a/b/c/e, #170 UI,\n'
           '#177 2K crowd, #178 2K26 scale, #181 UI themes, #182 menu layouts,\n'
           '#154 hosting, #169 clip link, #172 model mapping, #179 WH pull-over,\n'
           '#180 sweep docs, #183 build queue.\n\n'
           'Follow-up heads (re-merged 2026-11-21): #181 muse/ui-themes @ 5241ffcf\n'
           '(8th theme `we`, current Wrestling Empire v1.8.0), #182 muse/menu-layouts\n'
           '@ d6daf8fa (8th layout `we`), #183 muse/build-queue @ 33a97f78 (Trap Shinobi\n'
           'correction: name-only Jaleel White, ninja is the real character).\n\n'
           'Merge notes: HTML bricks combined via 3-way merge (all 19 bricks kept,\n'
           'layouts brick last after themes brick); move maps + rosters merged\n'
           'key-wise with counts recomputed; 10 easy-moves clips take converter\n'
           'v3.1 (#158); exertion_truth.cjs takes #163 (latest phase — phases 2/3\n'
           'and 4 scenario harnesses remain in PRs #161/#162).\n\n'
           'src/dist contract: BANNON_v150.html is a build output of .src.html +\n'
           'src/modules (editor.js). The merged pair was desynced (73,784 vs 71,146\n'
           'lines, inherited from the web-upgrade base); reconciled by regenerating\n'
           'the src from the dist after proving every src-only line was superseded\n'
           'by a newer dist version (114 src-only lines: 105 in the 58ed2fd base,\n'
           '9 with _repaired/newer dist counterparts). The dist is unchanged.\n'
           'node scripts/build_web.cjs --check is GREEN on this pair (73,784 lines).\n\n'
           'No merges to main or muse/web-upgrade — Mars reviews the PRs separately.')
    c = api('POST', '/git/commits', {
        'message': msg, 'tree': tree_sha, 'parents': [BASE_SHA],
        'author': {'name': 'Muse', 'email': 'muse@users.noreply.github.com'},
        'committer': {'name': 'Muse', 'email': 'muse@users.noreply.github.com'}})
    print(f'  commit created: {c["sha"]}')
    print('=== STEP 6: create ref ===')
    try:
        api('POST', '/git/refs', {'ref': f'refs/heads/{BRANCH}', 'sha': c['sha']})
        print(f'  ref {BRANCH} created -> {c["sha"][:12]}')
    except RuntimeError as e:
        if 'Reference already exists' in str(e):
            print(f'  ref {BRANCH} already exists — updating it')
            api('PATCH', f'/git/refs/heads/{BRANCH}', {'sha': c['sha'], 'force': True})
        else:
            raise
    json.dump({'commit': c['sha'], 'tree': tree_sha, 'created_blobs': created},
              open(f'{WORK}/deploy-commit.json', 'w'), indent=1)
    print('=== STEP 7: verify ===')
    br = api('GET', f'/git/ref/heads/{BRANCH}')
    assert br['object']['sha'] == c['sha'], 'ref points elsewhere!'
    t = api('GET', f'/git/trees/{c["sha"]}?recursive=0')
    by_path = {e['path']: e for e in t['tree']}
    for fn in ['BANNON_v150.html', 'BANNON_v150.src.html']:
        e = by_path[fn]
        assert e['sha'] == created[fn], f'{fn} blob mismatch on branch!'
        print(f'  {fn}: branch blob {e["sha"][:12]} == created blob OK')
    print(f'DEPLOY BRANCH READY: {BRANCH} @ {c["sha"][:12]}')

if __name__ == '__main__':
    main()
