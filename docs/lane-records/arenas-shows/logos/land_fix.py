#!/usr/bin/env python3
"""Commit 4 on muse/show-logos-2k26: replace the engine files with the
RECONCILED pair (src/dist contract repair).

Why: commit 3's dist was built from the committed base src, but the base
src/dist pair on muse/web-upgrade was already desynced (dist 65,083 lines,
fresh build of src 62,448 lines — drift since 2026-09-03). The rebuild
silently dropped 2,782 lines of shipped dist-only work (KayKit crowd/props,
the quantised-normal guard, APPEARANCE/SCULPT/LATE_BODIES/POSTWARM/PHASE
bricks, repaired-model URLs). Caught by post-landing verification of the
PR diff (2,027+/2,815- instead of the wireup-only ~162/32).

The fix: scripts/reconcile_src_dist.cjs (from main) three-way merge from
58ed2fd1 (2026-09-02, last commit where build(src)==dist). 5 conflicts, all
resolved to DIST (verified: C5's dist side is a strict superset of the src
side; C1-C4 are _repaired.glb URLs vs plain .glb). The resolved dist is
BYTE-IDENTICAL to the committed base dist (+0/-0) — zero change to the
shipped game. Regenerated src round-trips byte-exact (build --check green).
The wireup was re-applied to the reconciled src (all 28 edits, anchors
matched exactly once). Final dist diff vs base: +162/-32, wireup only.

This commit: src +2,750/-115, dist +2,750/-115 vs commit 3 (the -115 are
superseded src lines the dist deliberately replaced, per the reconcile
script's own classification — same phenomenon its header documents).
NO merge — Mars reviews first.
"""
import base64, hashlib, json, os, subprocess, sys, tempfile, time

WORKDIR = '/home/hatch/workspace/bannon-arenas-shows/logos'
STAGE = os.path.join(WORKDIR, 'stage')
REPO = 'mhvnsnt/Bannon'
BRANCH = 'muse/show-logos-2k26'
PARENT = 'e839e66a1501830ff86f1d6a46f7743193004f41'
PR_NUMBER = 208

TOKEN = None
with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
    for line in f:
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            TOKEN = line.strip().split('=', 1)[1]
            break
if not TOKEN:
    print('ABORT: no token'); sys.exit(1)

FILES = [('BANNON_v150.src.html', 'BANNON_v150.src.html'),
         ('BANNON_v150.html', 'BANNON_v150.html')]

def git_blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(f'blob {size}\0'.encode())
    with open(path, 'rb') as f:
        for chunk in iter(lambda: f.read(1 << 20), b''):
            h.update(chunk)
    return h.hexdigest()

def check_rate_limit(resp):
    msg = (resp.get('message') or '').lower() if isinstance(resp, dict) else ''
    if 'rate limit' in msg or 'secondary rate limit' in msg:
        print('RATE_LIMIT hard stop:', json.dumps(resp)[:300]); sys.exit(2)

def api_json(method, url, payload=None, timeout=600):
    cmd = ['curl', '-s', '-X', method,
           '-H', f'Authorization: Bearer {TOKEN}',
           '-H', 'Accept: application/vnd.github+json']
    tmp = None
    if payload is not None:
        tmp = tempfile.NamedTemporaryFile(mode='w', suffix='.json', delete=False, dir=WORKDIR)
        json.dump(payload, tmp); tmp.close()
        cmd += ['-H', 'Content-Type: application/json', '--data-binary', '@' + tmp.name]
    cmd.append(url)
    r = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
    if tmp:
        os.unlink(tmp.name)
    if r.returncode != 0:
        raise RuntimeError(f'curl failed ({r.returncode}): {r.stderr[:300]}')
    resp = json.loads(r.stdout)
    check_rate_limit(resp)
    return resp

def api_blob_b64(local_path, timeout=900):
    tmp = tempfile.NamedTemporaryFile(mode='w', suffix='.json', delete=False, dir=WORKDIR)
    tmp.write('{"content":"')
    with open(local_path, 'rb') as f:
        while True:
            chunk = f.read(3 * 1024 * 1024)
            if not chunk:
                break
            tmp.write(base64.b64encode(chunk).decode())
    tmp.write('","encoding":"base64"}')
    tmp.close()
    try:
        r = subprocess.run(['curl', '-s', '-X', 'POST',
                            '-H', f'Authorization: Bearer {TOKEN}',
                            '-H', 'Accept: application/vnd.github+json',
                            '-H', 'Content-Type: application/json',
                            '--data-binary', '@' + tmp.name,
                            f'https://api.github.com/repos/{REPO}/git/blobs'],
                           capture_output=True, text=True, timeout=timeout)
        if r.returncode != 0:
            raise RuntimeError(f'curl failed ({r.returncode}): {r.stderr[:300]}')
        resp = json.loads(r.stdout)
        check_rate_limit(resp)
        return resp
    finally:
        os.unlink(tmp.name)

def main():
    ref = api_json('GET', f'https://api.github.com/repos/{REPO}/git/ref/heads/{BRANCH}')
    head = ref['object']['sha']
    print(f'branch {BRANCH} @ {head}', flush=True)
    assert head == PARENT, f'branch moved: {head} != {PARENT}'
    commit = api_json('GET', f'https://api.github.com/repos/{REPO}/git/commits/{PARENT}')
    base_tree = commit['tree']['sha']
    print(f'base tree: {base_tree}', flush=True)

    entries = []
    for local, repo_path in FILES:
        p = os.path.join(STAGE, local)
        print(f'blob {repo_path} ({os.path.getsize(p)} bytes) ...', flush=True)
        blob = api_blob_b64(p)
        if 'sha' not in blob:
            print(f'ABORT: blob create failed: {json.dumps(blob)[:300]}'); sys.exit(1)
        want = git_blob_sha(p)
        assert blob['sha'] == want, f'blob SHA mismatch for {repo_path}'
        entries.append({'path': repo_path, 'mode': '100644', 'type': 'blob', 'sha': blob['sha']})
        print(f'  -> {blob["sha"][:12]} OK', flush=True)
        time.sleep(2.0)
    tree = api_json('POST', f'https://api.github.com/repos/{REPO}/git/trees',
                    {'base_tree': base_tree, 'tree': entries})
    assert 'sha' in tree, f'tree failed: {json.dumps(tree)[:300]}'
    print(f'tree: {tree["sha"]}', flush=True)
    msg = (
        'Reconcile src/dist first: restore 2,750 lines of shipped dist-only work\n'
        '\n'
        'Commit 3\'s dist was built from the committed base src — but the base\n'
        'src/dist pair on muse/web-upgrade was already desynced (dist 65,083\n'
        'lines, fresh build of src 62,448 lines; drift since 2026-09-03).\n'
        'The rebuild silently dropped 2,782 lines of shipped dist-only work:\n'
        'KayKit crowd/props, the quantised-normal guard, the APPEARANCE /\n'
        'APPEARANCE_STUDIO / SCULPT / LATE_BODIES / POSTWARM / PHASE bricks,\n'
        'and the repaired-model URLs. Caught by post-landing verification of\n'
        'the PR diff (2,027+/2,815- instead of the wireup-only ~162/32).\n'
        '\n'
        'Fix: scripts/reconcile_src_dist.cjs (from main) — three-way merge\n'
        'from 58ed2fd1 (2026-09-02, last commit where build(src)==dist).\n'
        '5 conflicts, all resolved to DIST (verified: the big one\'s dist side\n'
        'is a strict superset of the src side; the other four are\n'
        '_repaired.glb URLs vs plain .glb). The resolved dist is\n'
        'BYTE-IDENTICAL to the committed base dist (+0/-0) — zero change to\n'
        'the shipped game. Regenerated src round-trips byte-exact\n'
        '(build_web.cjs --check green). The show-images wireup was re-applied\n'
        'to the reconciled src (all 28 edits, anchors matched exactly once).\n'
        '\n'
        'This commit vs commit 3: src +2,750/-115, dist +2,750/-115. The -115\n'
        'are superseded src lines the dist deliberately replaced (plain .glb\n'
        'URLs -> _repaired.glb, older versions of lines the dist updated) —\n'
        'the reconcile script\'s own documented classification, not lost work.\n'
        'Final PR diff vs base for the engine files is now the wireup only:\n'
        'dist +162/-32.\n'
        '\n'
        'No deletions of shipped work. No merges — Mars reviews first.\n'
    )
    c = api_json('POST', f'https://api.github.com/repos/{REPO}/git/commits',
                 {'message': msg, 'tree': tree['sha'], 'parents': [PARENT]})
    assert 'sha' in c, f'commit failed: {json.dumps(c)[:300]}'
    print(f'commit: {c["sha"]}', flush=True)
    r = api_json('PATCH', f'https://api.github.com/repos/{REPO}/git/refs/heads/{BRANCH}',
                 {'sha': c['sha'], 'force': False})
    assert r['object']['sha'] == c['sha'], f'ref update failed: {json.dumps(r)[:300]}'
    print(f'branch updated: {BRANCH} @ {c["sha"]}', flush=True)

    comment = (
        '## Correction pushed (commit 4): the engine files now carry the reconciled src/dist pair\n'
        '\n'
        'Post-landing verification caught a real problem in commit 3: its dist was built from the committed base src, but the base src/dist pair on `muse/web-upgrade` was already desynced (dist 65,083 lines vs a fresh build of the src at 62,448 lines — drift since 2026-09-03). The rebuild silently dropped **2,782 lines of shipped dist-only work** (KayKit crowd/props, the quantised-normal guard, the APPEARANCE / SCULPT / LATE_BODIES / POSTWARM / PHASE bricks, repaired-model URLs). The PR diff showed it: 2,027+/2,815- instead of the wireup-only ~162/32.\n'
        '\n'
        'Commit 4 fixes it with the repo\'s own tool, `scripts/reconcile_src_dist.cjs` (from main): a three-way merge from `58ed2fd1` (2026-09-02, the last commit where `build(src)==dist`). Five conflicts, all resolved to DIST after inspection — the big one\'s dist side is a strict superset of the src side, and the other four are `_repaired.glb` URLs vs plain `.glb`. **The resolved dist is byte-identical to the committed base dist (+0/-0)** — zero change to the shipped game. The regenerated src round-trips byte-exact (`build_web.cjs --check` green), and the show-images wireup was re-applied to the reconciled src (all 28 edits).\n'
        '\n'
        'Net effect on this PR: the engine-file diff vs base is now the wireup only (dist +162/-32). The -115 lines in commit 4 vs commit 3 are superseded src lines the dist deliberately replaced — the reconcile script\'s own documented classification, not lost work. Surface proof re-run against the corrected build: same pixels, 0 errors.\n'
        '\n'
        'No merge — Mars reviews first.\n'
    )
    cm = api_json('POST', f'https://api.github.com/repos/{REPO}/issues/{PR_NUMBER}/comments',
                  {'body': comment})
    assert 'html_url' in cm, f'comment failed: {json.dumps(cm)[:300]}'
    print(f'comment: {cm["html_url"]}', flush=True)
    json.dump({'commit': c['sha'], 'branch': BRANCH, 'pr': PR_NUMBER,
               'comment': cm['html_url']},
              open(os.path.join(WORKDIR, 'LANDING_FIX.json'), 'w'), indent=1)
    print('wrote LANDING_FIX.json', flush=True)

if __name__ == '__main__':
    main()
