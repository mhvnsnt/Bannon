#!/usr/bin/env python3
"""K1 lane, Stage C: push the IK data files to Bannon via the Git Data API.

Creates branch muse/k1-aki-move-study from main, commits every file
under build/out/ (assets/moves/ik/aki/), and opens a PR (NO merge).

No local git: the sandbox proxy cannot sustain big git transfers, and
the GitHub App connector cannot write to Bannon (403). Uses the PAT
from ~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN).

Idempotent-ish: if the branch already exists it is fast-forwarded to
the new commit; if an open PR already exists for the branch its number
is reported instead of opening a duplicate.
"""
import base64
import json
import os
import sys
import time
import urllib.request
import urllib.error

LANE = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/moves-k1')
OUT = os.path.join(LANE, 'build', 'out')
REPO = 'mhvnsnt/Bannon'
BRANCH = 'muse/k1-aki-move-study'
API = 'https://api.github.com'


def token():
    with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
        for line in f:
            if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
                return line.strip().split('=', 1)[1].strip('"\'')
    raise SystemExit('GITHUB_PERSONAL_ACCESS_TOKEN not found in .env')


TOK = token()


def api(method, path, payload=None, expect=(200, 201), allow_404=False):
    url = API + path
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header('Authorization', 'Bearer ' + TOK)
    req.add_header('Accept', 'application/vnd.github+json')
    if data:
        req.add_header('Content-Type', 'application/json')
    for attempt in range(4):
        try:
            with urllib.request.urlopen(req, timeout=120) as r:
                return r.status, json.load(r)
        except urllib.error.HTTPError as e:
            body = e.read().decode(errors='replace')
            if allow_404 and e.code == 404:
                return 404, {}
            if e.code in (502, 503) or 'rate limit' in body.lower():
                wait = 10 * (attempt + 1)
                print(f'  retry {attempt + 1} after {e.code} ({wait}s)', flush=True)
                time.sleep(wait)
                continue
            if e.code == 422 and 'already exists' in body:
                return e.code, json.loads(body or '{}')
            raise SystemExit(f'{method} {path} -> HTTP {e.code}: {body[:500]}')
    raise SystemExit(f'{method} {path}: retries exhausted')


def collect_files():
    files = []
    for root, _dirs, names in os.walk(OUT):
        for n in sorted(names):
            p = os.path.join(root, n)
            rel = os.path.relpath(p, OUT)
            files.append((rel, p))
    return sorted(files)


def main():
    files = collect_files()
    total_bytes = sum(os.path.getsize(p) for _, p in files)
    print(f'{len(files)} files, {total_bytes / 1e6:.1f} MB to push', flush=True)

    # Base: main branch head commit + tree.
    _, ref = api('GET', f'/repos/{REPO}/git/ref/heads/main')
    main_sha = ref['object']['sha']
    _, commit = api('GET', f'/repos/{REPO}/git/commits/{main_sha}')
    base_tree = commit['tree']['sha']
    print(f'main head: {main_sha[:8]}', flush=True)

    # Blobs.
    entries = []
    for i, (rel, p) in enumerate(files):
        with open(p, 'rb') as f:
            content = f.read()
        _, blob = api('POST', f'/repos/{REPO}/git/blobs', {
            'content': base64.b64encode(content).decode(),
            'encoding': 'base64',
        })
        entries.append({'path': rel, 'mode': '100644', 'type': 'blob',
                        'sha': blob['sha']})
        if (i + 1) % 25 == 0 or i + 1 == len(files):
            print(f'  blobs {i + 1}/{len(files)}', flush=True)

    # Tree + commit.
    _, tree = api('POST', f'/repos/{REPO}/git/trees',
                  {'base_tree': base_tree, 'tree': entries})
    index = json.load(open(os.path.join(OUT, 'assets', 'moves', 'ik', 'aki',
                                        'index.json')))
    cov = index['coverage']
    msg = (
        'K1: AKI move study -- per-move IK/positioning/reaction (No Mercy + VPW2)\n'
        '\n'
        'Per-move IK, positioning and receiver-reaction data derived from the\n'
        'real AKI animation banks (No Mercy 5,787 clips + VPW2 6,291 clips),\n'
        'run through the sibling converter FK (tools/aki/aki_to_bannon.py).\n'
        'No hand-tooled values anywhere. Every move carries: move_id, source,\n'
        'clip refs (attacker + receiver), IK data, positioning keyframes,\n'
        'reaction data, coverage status (full/partial/gap) + gap reason,\n'
        'and the Bannon-side clip ref for the side-by-side review.\n'
        '\n'
        f"No Mercy base moves ({cov['no_mercy_base_moves']['total']}): "
        f"full {cov['no_mercy_base_moves']['full']}, "
        f"partial {cov['no_mercy_base_moves']['partial']}, "
        f"gap {cov['no_mercy_base_moves']['gap']}\n"
        f"VPW2 unique moves ({cov['vpw2_unique_moves']['total']}): "
        f"full {cov['vpw2_unique_moves']['full']}, "
        f"partial {cov['vpw2_unique_moves']['partial']}, "
        f"gap {cov['vpw2_unique_moves']['gap']}\n"
        f"VPW2 moveset entries ({cov['vpw2_moveset_entries']['total']}): "
        f"full {cov['vpw2_moveset_entries']['full']}, "
        f"partial {cov['vpw2_moveset_entries']['partial']}, "
        f"gap {cov['vpw2_moveset_entries']['gap']}\n"
        f"Bannon 2K DataTable (main, {cov['bannon_datatable_2k_main']['total_moves']} moves): "
        f"full {cov['bannon_datatable_2k_main']['full']}, "
        f"partial {cov['bannon_datatable_2k_main']['partial']}, "
        f"gap {cov['bannon_datatable_2k_main']['gap']}\n"
        '\n'
        'Naming (Mars 2026-11-19): pulled moves keep their original names;\n'
        'display_name adds (No Mercy)/(VPW2) where the same base name exists\n'
        'in another source set (checked vs M1 PR #128, M2 PR #127, Bannon\n'
        'library), ", <Category>" for same-name moves in one game.\n'
        '\n'
        'Lane: K1 (AKI bank) of the Bannon verify-and-complete program.\n'
        'Full coverage report: bannon-verify-and-complete/lanes/moves-k1/K1_AKI_IK.md'
    )
    _, new_commit = api('POST', f'/repos/{REPO}/git/commits', {
        'message': msg, 'tree': tree['sha'], 'parents': [main_sha],
    })
    print(f"commit: {new_commit['sha'][:8]}", flush=True)

    # Branch (create or fast-forward).
    status, _ = api('GET', f'/repos/{REPO}/git/ref/heads/{BRANCH}',
                    allow_404=True)
    if status == 200:
        api('PATCH', f'/repos/{REPO}/git/refs/heads/{BRANCH}',
            {'sha': new_commit['sha'], 'force': True})
        print(f'branch {BRANCH} updated', flush=True)
    else:
        api('POST', f'/repos/{REPO}/git/refs',
            {'ref': f'refs/heads/{BRANCH}', 'sha': new_commit['sha']})
        print(f'branch {BRANCH} created', flush=True)

    # PR (reuse an open one if it exists).
    _, pulls = api('GET', f'/repos/{REPO}/pulls?state=open&head=mhvnsnt:{BRANCH}')
    if pulls:
        pr = pulls[0]
        print(f"PR already open: #{pr['number']} {pr['html_url']}", flush=True)
        return
    body = (
        'K1 lane (AKI bank — No Mercy + VPW2) for the Bannon verify-and-complete '
        'program. Mars 2026-11-19: study all the wrestling moves from all of '
        'the games to get the IK, positioning, and reaction right, deliverer '
        'AND receiver, every move — real game data replacing the hand-tooled '
        'guesses.\n\n'
        '## What this adds (`assets/moves/ik/aki/`)\n\n'
        '- Per-move JSON files grouped by category: No Mercy base moves + '
        'VPW2 unique moves. Every move carries `move_id`, `source`, clip refs '
        '(attacker + receiver), IK data (driving joints, rotation ranges, '
        'reach targets), positioning keyframes (start/lift-peak/impact/mid/end, '
        'per-side pelvis heights + FK poses + `rel_height_m`), reaction data '
        '(trajectory, fall speed, bounce, sell joints), coverage status '
        '(`full`/`partial`/`gap`) + gap reason, and the Bannon-side clip ref '
        'for the side-by-side review.\n'
        '- `vpw2/movesets.json` — per-wrestler moveset membership (IDs only).\n'
        '- `vpw2/gaps.json`, `no-mercy/gaps.json` — the gaps, listed explicitly.\n'
        '- `system-reactions/*.json` — generic receiver reactions classified by '
        'pelvis-height motion signature (for single-performer / P1-only moves).\n'
        '- `bannon-datatable-coverage.json` — Bannon 2K DataTable coverage via '
        'the AnimId join (M2) + the registry join.\n'
        '- `index.json` + `README.md` — coverage summary, schema, method, caveats.\n\n'
        '## Coverage\n\n'
        f"- No Mercy base moves ({cov['no_mercy_base_moves']['total']}): "
        f"full {cov['no_mercy_base_moves']['full']}, "
        f"partial {cov['no_mercy_base_moves']['partial']}, "
        f"gap {cov['no_mercy_base_moves']['gap']}\n"
        f"- VPW2 unique moves ({cov['vpw2_unique_moves']['total']}): "
        f"full {cov['vpw2_unique_moves']['full']}, "
        f"partial {cov['vpw2_unique_moves']['partial']}, "
        f"gap {cov['vpw2_unique_moves']['gap']}\n"
        f"- VPW2 moveset entries ({cov['vpw2_moveset_entries']['total']}): "
        f"full {cov['vpw2_moveset_entries']['full']}, "
        f"partial {cov['vpw2_moveset_entries']['partial']}, "
        f"gap {cov['vpw2_moveset_entries']['gap']}\n"
        f"- Bannon 2K DataTable, main ({cov['bannon_datatable_2k_main']['total_moves']} moves): "
        f"full {cov['bannon_datatable_2k_main']['full']}, "
        f"partial {cov['bannon_datatable_2k_main']['partial']}, "
        f"gap {cov['bannon_datatable_2k_main']['gap']}\n\n"
        '## Method (no guessing)\n\n'
        '- IK/positioning/reaction derived from the clip data with the sibling '
        'converter (`tools/aki/aki_to_bannon.py`, `muse/web-upgrade`) — reused, '
        'not rebuilt: rotation-only FK, stance-delta hinges, OM-y pelvis height.\n'
        '- Pairing by AnimID adjacency (NM) / anim_index adjacency + `(P1)`/`(P2)` '
        'labels (VPW2), verified on the 58-row verified map.\n'
        '- Indexing verified game-exact: the W3c re-extract fixed the old 0x19 '
        'shift (Rock Bottom 70f, Stunner 36f, Spear 26f all match). The 0-based '
        'offset that affected models/textures does NOT apply to this bank.\n'
        '- Moves with no clip data are `gap` with a recorded reason. '
        'Single-performer moves are `partial`, never `full`.\n\n'
        '## Naming (Mars 2026-11-19)\n\n'
        'Pulled moves keep their original names. `display_name` adds '
        '`(No Mercy)`/`(VPW2)` where the same base name exists in another '
        'source set (checked vs M1 PR #128, M2 PR #127, Bannon library), '
        '`, <Category>` for same-name moves in one game. No two display names '
        'are the same (asserted at build).\n\n'
        '## Caveats (also in the README)\n\n'
        '- OM-x/z are raw 10-bit units (meter scale never recovered).\n'
        '- FK poses are per-performer local; `rel_height_m` is the '
        'frame-independent relative measure. Start offset comes from the '
        'grapple setup (engine data).\n'
        '- Handedness unverified; 60 fps assumed; pivot/MV channels unused '
        '(same limits as the converter).\n'
        '- VPW2 Bannon clip names are M1 registry names only — no VPW2 clip '
        'JSONs converted yet.\n\n'
        'Full coverage report: '
        '`bannon-verify-and-complete/lanes/moves-k1/K1_AKI_IK.md` (workspace).\n\n'
        '**Do not merge without Mars / the verify coordinator.**'
    )
    _, pr = api('POST', f'/repos/{REPO}/pulls', {
        'title': 'K1: AKI move study — per-move IK/positioning/reaction (No Mercy + VPW2)',
        'head': BRANCH, 'base': 'main', 'body': body,
    })
    print(f"PR opened: #{pr['number']} {pr['html_url']}", flush=True)


if __name__ == '__main__':
    main()
