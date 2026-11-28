#!/usr/bin/env python3
"""Lane (b) MODELS — push the 47-officials wiring PR via the Git Data API.

Steps (coordinator tooling pattern — api_merge.py / make_blob.py):
  0. Re-verify head SHA + the 3 base file SHAs IMMEDIATELY before pushing
     (the #309 lesson: the base moves every ~20 min).
  1. Create blobs for the 3 changed files (base64).
  2. Create a tree (base_tree + 3 entries).
  3. Create a commit (single parent = head).
  4. Create branch ref muse/2k26-officials-wireup -> commit.
  5. Create the PR vs muse/web-upgrade.
  6. Verify the 3 blobs on origin (branch tree SHAs == local blob SHAs).
  7. (with --merge) Merge via PUT /pulls/N/merge, retry once on 502.

Usage: push_pr.py [--merge]
"""
import base64
import json
import os
import subprocess
import sys

W = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(W, 'out')
COORD = os.path.expanduser('~/workspace/bannon-merge-coordinator')
REPO = 'repos/mhvnsnt/Bannon'
BRANCH = 'muse/2k26-officials-wireup'
BASE = 'muse/web-upgrade'

FILES = [
    ('src/data/model_sources.json', os.path.join(OUT, 'model_sources.json')),
    ('BANNON_v150.html', os.path.join(OUT, 'BANNON_v150.html')),
    ('BANNON_v150.src.html', os.path.join(OUT, 'BANNON_v150.src.html')),
]

# base file SHAs verified at build time (@ 4f7b0cd9) — re-checked live in step 0
EXPECTED_BASE = {
    'src/data/model_sources.json': '10a0ac811fb4a0904abf93c1b2479a4121cb6f8b',
    'BANNON_v150.html': '250a50353dc72f6be31298ab38f43849c5c21b3e',
    'BANNON_v150.src.html': '965b0fb07d730c58b48fbe4cb8a8ce3e265cef8f',
}

PR_TITLE = '2K26 officials: wire 47 unwired stock models (refs + announcers)'
PR_BODY = """Wiring-only PR (lane (b) MODELS, full 2K26 pull program): the 47 stock
2K26 officials/announcers whose GLBs are already in the repo but have no
roster entries — 5 announcers (Michael Cole, Corey Graves, Mike Rome,
Wade Barrett, Booker T), 41 referees (255/259/260 series + 23 named),
ring bell staff.

- `src/data/model_sources.json`: 171 → 218 characters (pure append — 0
  lines removed, first 171 entries byte-identical).
- `BANNON_v150.html` + `BANNON_v150.src.html`: library 418 → 465 pairs,
  defaults 185 → 232, alts unchanged (all 47 are single-GLB, no alt
  rows); brick + CHAR_TARGET_HEIGHT regen from the merged JSON.
- Method: structural append (#305 pattern) — every existing row preserved
  byte-for-byte, no full regen. Billed target heights from
  tools/scale/scale_table.json (all 47 covered; the BANNON_SCALE_2K
  brick already carries the same values). Scale 1.0 (the bind hook does
  the target scaling). All 47 land as `candidate` with PROPOSAL bios.
- Verified: measurement method reproduces all wired stock attires exactly
  (heights + joint counts); node --check passes on all 265 script blocks
  in both files; no new library dupes; all 47 GLBs present in the tree.
- Known state (follow-up, not this PR): all 119 stock 2K26 GLBs are
  UNTEXTURED (single white material) — textures were never pulled. The
  texture pull + textured re-render is the next step for this lane.

Build script: bannon-full-2k26-pull/models/build_wiring.py (workdir).
"""


def gh(*args, input_json=None, ok_codes=(0,)):
    cmd = [os.path.join(COORD, 'gh.sh'), 'api'] + list(args)
    if input_json is not None:
        cmd += ['--input', '-']
    p = subprocess.run(
        cmd,
        input=json.dumps(input_json) if input_json is not None else None,
        capture_output=True, text=True)
    if p.returncode not in ok_codes:
        print(f"GH FAILED: {' '.join(cmd)}\n{p.stdout}\n{p.stderr}",
              file=sys.stderr)
        sys.exit(1)
    return json.loads(p.stdout) if p.stdout.strip() else {}


def main():
    do_merge = '--merge' in sys.argv

    # ---- 0. re-verify head + base file SHAs ----
    br = gh(f'{REPO}/branches/{BASE}')
    head_sha = br['commit']['sha']
    head_tree = br['commit']['commit']['tree']['sha']
    print(f'head: {head_sha}')
    print(f'head tree: {head_tree}')
    for path, _ in FILES:
        got = gh(f'{REPO}/contents/{path}?ref={BASE}')['sha']
        exp = EXPECTED_BASE[path]
        status = 'OK' if got == exp else 'MOVED!'
        print(f'  base {path}: {got[:12]} {status}')
        if got != exp:
            print(f'FATAL: base moved for {path} — rebuild on the new head '
                  f'before pushing (#309 lesson).', file=sys.stderr)
            sys.exit(2)
    # branch must not already exist
    p = subprocess.run([os.path.join(COORD, 'gh.sh'), 'api',
                        f'{REPO}/branches/{BRANCH}'],
                       capture_output=True, text=True)
    if p.returncode == 0:
        print(f'FATAL: branch {BRANCH} already exists — refusing to '
              f'overwrite.', file=sys.stderr)
        sys.exit(2)
    print(f'branch {BRANCH}: free')

    # ---- 1. blobs ----
    entries = []
    for path, local in FILES:
        with open(local, 'rb') as f:
            data = f.read()
        blob = gh(f'{REPO}/git/blobs', input_json={
            'content': base64.b64encode(data).decode(), 'encoding': 'base64'})
        print(f'blob {path} ({len(data)} B) -> {blob["sha"]}')
        entries.append({'path': path, 'sha': blob['sha'], 'mode': '100644',
                        'type': 'blob'})

    # ---- 2. tree ----
    tree = gh(f'{REPO}/git/trees',
              input_json={'base_tree': head_tree, 'tree': entries})
    print(f'tree: {tree["sha"]}')

    # ---- 3. commit ----
    commit = gh(f'{REPO}/git/commits', input_json={
        'message': ('2K26 officials: wire 47 unwired stock models '
                    '(refs + announcers)\n\n'
                    'model_sources.json 171 -> 218 characters (pure append); '
                    'library 418 -> 465, defaults 185 -> 232 in both HTMLs; '
                    'brick + CHAR_TARGET_HEIGHT regen. Structural append '
                    '(#305 pattern) — no existing row touched. All 47 '
                    'candidates, billed targets from the scale table.'),
        'tree': tree['sha'],
        'parents': [head_sha],
    })
    print(f'commit: {commit["sha"]}')

    # ---- 4. branch ref ----
    gh(f'{REPO}/git/refs', input_json={
        'ref': f'refs/heads/{BRANCH}', 'sha': commit['sha']})
    print(f'branch {BRANCH} -> {commit["sha"]}')

    # ---- 5. PR ----
    pr = gh(f'{REPO}/pulls', input_json={
        'title': PR_TITLE, 'head': BRANCH, 'base': BASE, 'body': PR_BODY})
    pr_number = pr['number']
    print(f'PR #{pr_number}: {pr["html_url"]}')

    # ---- 6. verify blobs on origin ----
    for path, _ in FILES:
        got = gh(f'{REPO}/contents/{path}?ref={BRANCH}')['sha']
        want = next(e['sha'] for e in entries if e['path'] == path)
        assert got == want, (path, got, want)
        print(f'  verified on origin: {path} {got[:12]}')
    pr_state = gh(f'{REPO}/pulls/{pr_number}')
    print(f'PR #{pr_number}: mergeable={pr_state.get("mergeable")} '
          f'state={pr_state["state"]}')

    with open(os.path.join(W, 'pr.json'), 'w') as f:
        json.dump({'pr': pr_number, 'head': head_sha,
                   'commit': commit['sha'], 'branch': BRANCH,
                   'url': pr['html_url']}, f, indent=2)
    print(f'PR #{pr_number} created.')

    if not do_merge:
        print('merge not requested (pass --merge).')
        return
    # ---- 7. merge via endpoint ----
    import time
    for attempt in (1, 2):
        p = subprocess.run(
            [os.path.join(COORD, 'gh.sh'), 'api', '-X', 'PUT',
             f'{REPO}/pulls/{pr_number}/merge', '--input', '-'],
            input=json.dumps({'merge_method': 'merge'}),
            capture_output=True, text=True)
        if p.returncode == 0:
            res = json.loads(p.stdout)
            print(f'merged: sha={res.get("sha")} '
                  f'merged={res.get("merged")}')
            break
        print(f'merge attempt {attempt} failed: {p.stdout} {p.stderr}')
        if attempt == 1:
            print('retrying once...')
            time.sleep(5)
        else:
            sys.exit(1)
    br2 = gh(f'{REPO}/branches/{BASE}')
    print(f'new {BASE} head: {br2["commit"]["sha"]}')
    pr2 = gh(f'{REPO}/pulls/{pr_number}')
    assert pr2['merged_at'] is not None, f'PR #{pr_number} NOT merged!'
    print(f'PR #{pr_number} MERGED at {pr2["merged_at"]}')


if __name__ == '__main__':
    main()
