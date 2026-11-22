#!/usr/bin/env python3
"""Land the 2K26 coverage doc via the GitHub Git Data API.
Branch muse/2k26-boltin-coverage from muse/web-upgrade; PR, no merge.
Reads the PAT from ~/workspace/mpersona-scaffold/.env (never prints it).
Payload: docs/2K26-COVERAGE.md + tools/2k26-coverage/catcak.js +
assets/reference/wwe2k26/bakedfile{00,90}-catalog.json.gz (~35 KB total).
Idempotent-ish: refuses to run if the branch already exists (prints head SHA).
"""
import base64, json, os, sys, urllib.request

OWNER, REPO = 'mhvnsnt', 'Bannon'
BASE = 'muse/web-upgrade'
BRANCH = 'muse/2k26-boltin-coverage'
WORKDIR = os.path.expanduser('~/workspace/bannon-2k26-boltin/coverage/payload')

def get_token():
    env = os.path.expanduser('~/workspace/mpersona-scaffold/.env')
    for line in open(env):
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            return line.strip().split('=', 1)[1]
    raise SystemExit('PAT not found in .env')

TOK = get_token()

def api(method, path, data=None):
    body = json.dumps(data).encode() if data is not None else None
    req = urllib.request.Request('https://api.github.com' + path, data=body, method=method,
        headers={'Authorization': 'Bearer ' + TOK, 'Accept': 'application/vnd.github+json',
                 'Content-Type': 'application/json'})
    try:
        with urllib.request.urlopen(req) as r:
            return json.load(r)
    except urllib.error.HTTPError as e:
        raise SystemExit(f'API {method} {path} -> HTTP {e.code}: {e.read().decode()[:500]}')

def main():
    # 1. base head + branch-exists check
    base = api('GET', f'/repos/{OWNER}/{REPO}/branches/{BASE}')
    base_sha = base['commit']['sha']
    base_tree = base['commit']['commit']['tree']['sha']
    print('base', BASE, '@', base_sha)
    try:
        ex = api('GET', f'/repos/{OWNER}/{REPO}/branches/{BRANCH}')
        print('BRANCH ALREADY EXISTS @', ex['commit']['sha'], '- refusing to re-run')
        return
    except SystemExit as e:
        if '404' not in str(e):
            raise
    # 2. blobs
    files = [
        ('docs/2K26-COVERAGE.md', 'docs/2K26-COVERAGE.md', False),
        ('tools/2k26-coverage/catcak.js', 'tools/2k26-coverage/catcak.js', False),
        ('assets/reference/wwe2k26/bakedfile00-catalog.json.gz',
         'assets/reference/wwe2k26/bakedfile00-catalog.json.gz', True),
        ('assets/reference/wwe2k26/bakedfile90-catalog.json.gz',
         'assets/reference/wwe2k26/bakedfile90-catalog.json.gz', True),
    ]
    tree_items = []
    for repo_path, local_rel, is_bin in files:
        raw = open(os.path.join(WORKDIR, local_rel), 'rb').read()
        if is_bin:
            blob = api('POST', f'/repos/{OWNER}/{REPO}/git/blobs',
                       {'content': base64.b64encode(raw).decode(), 'encoding': 'base64'})
        else:
            blob = api('POST', f'/repos/{OWNER}/{REPO}/git/blobs',
                       {'content': raw.decode('utf-8'), 'encoding': 'utf-8'})
        print('blob', repo_path, blob['sha'], len(raw), 'bytes')
        tree_items.append({'path': repo_path, 'mode': '100644', 'type': 'blob', 'sha': blob['sha']})
    # 3. tree + commit + ref
    tree = api('POST', f'/repos/{OWNER}/{REPO}/git/trees',
               {'base_tree': base_tree, 'tree': tree_items})
    print('tree', tree['sha'])
    commit = api('POST', f'/repos/{OWNER}/{REPO}/git/commits',
                 {'message': '2K26 coverage: measured pulled-vs-total (bf90 catalogued, 7 CAKs still unknown)\n\nMars asked what percentage is missing. Measured against v1.06:\n- Mapped: 52,119 files / 60.71 GB expanded (38.5% of the >=157.53 GB floor)\n- Extracted: 7,100 files / 2.90 GB (<=1.8%)\n- Decoded + verified: ~0.36 GB (<=0.2%)\n- Merged into muse/web-upgrade: 0%\n- 7 CAKs (51/56/57/60/61/80/100, 95.94 GB stored) still unmapped.\n\nIncludes the two new TOC-read catalogs (bf00: 1 file, bf90: 219 .bk2)\nand the read-only cataloger. No CAK extraction was performed.',
                  'tree': tree['sha'], 'parents': [base_sha]})
    print('commit', commit['sha'])
    ref = api('POST', f'/repos/{OWNER}/{REPO}/git/refs',
              {'ref': 'refs/heads/' + BRANCH, 'sha': commit['sha']})
    print('ref', ref['ref'], ref['object']['sha'])
    # 4. PR
    pr = api('POST', f'/repos/{OWNER}/{REPO}/pulls',
             {'title': '2K26 coverage: measured pulled-vs-total — 98% missing by extraction, 0% merged',
              'head': BRANCH, 'base': BASE,
              'body': '''## What this is

Mars asked "what percentage is missing?" — this is the measured answer, not a guess. Full doc: `docs/2K26-COVERAGE.md`.

## Headline (v1.06, expanded-bytes floor ≥157.53 GB)

| Rung | % of the game |
|---|---|
| Mapped (catalogued) | 38.5% of bytes (upper bound) |
| Extracted | ≤1.8% |
| Decoded + verified | ≤0.2% |
| On an open PR branch | <0.1% |
| Merged into `muse/web-upgrade` | **0%** |

## What this lane did

- **Catalogued `bakedfile90`** (TOC read on the sparse VM copy, no extraction): 219 `.bk2` files, 5.45 GB — titantron/show videos + UI movies. Also catalogued `bakedfile00` (1 file). The 8 uncatalogued CAKs are now **7** (51/56/57/60/61/80/100, 95.94 GB stored).
- **Validated the method**: re-read bf01's TOC on its sparse copy — identical to the sourcing catalog (41,298 files, 0 diffs). Torrent `.pck` list == bf00/bf50 catalogs (90/90, 0 size mismatches).
- **Measured every lane's numbers** from the workdirs + the VM extracted subsets + the GitHub API (repo state verified live: 0 PRs ever merged vs `muse/web-upgrade`; models/CAW/movesets branches don't exist).

## Corrections in the doc (worth reading)

- "PR #169/#170 LANDED" meant PRs *opened*, not merged — nothing is merged.
- "973 banked clips" is Bannon's pre-existing clip bank, not 2K26. Playable 2K26 clips in Bannon: 0.
- The 37 `.arenaprofile` files are community mod-pack profiles, not game-extracted data.
- The sweep doc's "50.92 GB" was GiB (54.67 decimal GB).

## What's in here

- `docs/2K26-COVERAGE.md` — the measurement, per-category table, CAK table, evidence trail, what's unknown and why
- `assets/reference/wwe2k26/bakedfile00-catalog.json.gz`, `bakedfile90-catalog.json.gz` — the two new catalogs
- `tools/2k26-coverage/catcak.js` — the read-only TOC cataloger (for the 7 remaining CAKs once VM disk allows)

## Blockers noted

- The 7 unknown CAKs can only be catalogued by extracting them from the FitGirl bins one at a time (13–22 GB free each, proven path via `unarc`). VM disk is at 100% (3.6 MB free) — cannot run today.
- Gitleaks clean (0 leaks) on the payload. No merges — PR for review.
'''})
    print('PR #', pr['number'], pr['html_url'])
    print('HEAD SHA:', commit['sha'])

if __name__ == '__main__':
    main()
