#!/usr/bin/env python3
"""Land the CAW-templates lane (i1) as a PR vs muse/web-upgrade via the GitHub
Git Data API (blobs -> tree -> commit -> branch -> PR).

Verifies the base head + all base file SHAs immediately before pushing, and
aborts if the base moved (the #303-brick lesson: never push onto a stale base).
Set EXPECTED_HEAD to the live head right before running.
"""
import base64
import json
import os
import subprocess
import sys

REPO = 'mhvnsnt/bannon'
BASE_BRANCH = 'muse/web-upgrade'
BRANCH = 'muse/caw-templates-2k26'
EXPECTED_HEAD = '11329789e2022f1732a84fbb21c566d2ac35766b'  # re-verify at push time

# (repo path, local file, expected base blob sha prefix or None if new)
FILES = [
    ('BANNON_v150.html', 'BANNON_v150.html', 'e1ecf479fc52'),
    ('BANNON_v150.src.html', 'BANNON_v150.src.html', '189ac16fa0d8'),
    ('assets/creation/caw-templates-2k26.json', 'caw-templates-2k26.json', None),
]

COMMIT_MSG = """CAW templates: wire the 200 unnamed 2K26 template slots into Create-A-Wrestler

The 200 unnamed CAW template slots (charIds 3000-3199, audit wave 1) are now
creation starting points in the web-game CAS flow, the WWE way: a template
pick pre-fills a body preset + a moveset preset. Templates stay UNNAMED —
they are not roster characters (no names assigned anywhere).

DATA (assets/creation/caw-templates-2k26.json, 200 templates):
- 100 templates carry a real 2K26 moveset (3000-3099), verbatim from the
  decoded CharMoveSetDataTable.jsfb. Measured: 13 distinct move-content
  variants across the 100 files (content hash over slots + assigned_moves_36
  + curated_109). Two tiers: 3000-3049 standard (106-107 slots, 23 curated),
  3050-3099 expanded (144-146 slots, 34 curated).
- 100 templates are body-only (3100-3199): no moveset in the 2K26 table.
- moveset_bannon per variant: the curated-109 view (Bannon slot -> {2K26
  move_id, display name}), a pure derivation (curated_109 joined to the
  slots list; join verified 0-missing on all 13 variants). move_id joins to
  assets/moves/2k26/animit-move-map.json (210/215 distinct template move_ids
  in the map, all with a known 2K26 clip file) for clip resolution.
- BODY presets are Bannon-side starting points, explicitly marked
  body_source "bannon-derived": the CharMoveSetDataTable rows carry no
  body/gender data, and the 2K26 body-template tables
  (CAS/BodyTypeMatrixData.jsfb, CAS/Defaults/*Archetypes.jsfb,
  CAS/Defaults/*CharacterAppearances.jsfb) are inventoried but not decoded
  yet. The 6 shapes reuse the game's existing template-picker vocabulary.

FLOW (BANNON_v150.html + BANNON_v150.src.html, identical edits):
- NEW BANNON_CAW_TEMPLATES module: loads the JSON (local + CDN fallback);
  apply(charId) writes the body preset to f.shape + the moveset preset to
  localStorage bannon_caw_movesets_v1 (keyed by CAW name key) and records
  provenance in f.spec (cawTemplate / movesetTemplate, DNA-persisted).
- CAW front door template picker now shows all 200 templates in two groups
  (WITH MOVESET 100 / BODY ONLY 100), each tile with archetype + signature
  moves + slot count. Falls back to the 6 legacy shapes if the JSON is
  unreachable (offline download).
- INFO tab: BASE TEMPLATE provenance row (template + sigs + slots + curated).
- startEditor() now opens the editor IDEMPOTENTLY: #cawBtn is a toggle, so a
  template re-pick with the drawer already open used to CLOSE the editor it
  had just filled (caught by the playtest's second pick). The drawer state is
  checked first; the legacy template path benefits from the same fix.
- NOT done here (documented follow-ups): clip resolution — no 2K26 move name
  matches an engine clip name (0/210 vs clips_available.json), so 2K26
  display names are deliberately NOT written into engine slots (the phantom
  filter would drop them); the moveset-fill/clip program resolves
  moveset_bannon to clips. Moveset-editor display of template movesets is
  arcade-side (they own the viewer).

Verified: all 289 inline script blocks in each file pass node --check;
Playwright playtest at 412x915 (playtest_templates.cjs, run on the Oracle VM
against the full deploy asset set) drives the full flow and asserts body +
moveset pre-fill for a moveset template (3000) and a body-only template
(3100) — see the lane report for screenshots.
"""


def token():
    with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
        for line in f:
            if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
                return line.strip().split('=', 1)[1].strip().strip('"').strip("'")
    sys.exit('PAT not found in .env')


def api(method, path, payload=None):
    cmd = ['curl', '-s', '-f', '-X', method,
           '-H', f'Authorization: Bearer {token()}',
           '-H', 'Accept: application/vnd.github+json',
           f'https://api.github.com/repos/{REPO}/{path}']
    if payload is not None:
        tmp = '/tmp/cawtpl_payload.json'
        with open(tmp, 'w') as f:
            json.dump(payload, f)
        cmd += ['-H', 'Content-Type: application/json', '--data-binary', f'@{tmp}']
    p = subprocess.run(cmd, capture_output=True, text=True)
    if p.returncode != 0:
        sys.exit(f'API {method} {path} FAILED:\n{p.stdout}\n{p.stderr}')
    return json.loads(p.stdout) if p.stdout.strip() else {}


def main():
    os.chdir(os.path.dirname(os.path.abspath(__file__)))
    if EXPECTED_HEAD == 'FILL_ME_IN_AT_PUSH_TIME':
        sys.exit('Set EXPECTED_HEAD to the live head before running')
    # 1. Verify the base head has not moved.
    br = api('GET', f'branches/{BASE_BRANCH}')
    head = br['commit']['sha']
    print(f'base head: {head}')
    if head != EXPECTED_HEAD:
        sys.exit(f'BASE MOVED (expected {EXPECTED_HEAD}, got {head}) — aborting, rebase first')
    base_tree = api('GET', f'git/commits/{head}')['tree']['sha']
    print(f'base tree: {base_tree}')
    # 2. Verify each base file SHA (new files must NOT exist on the base).
    for repo_path, _local, expected in FILES:
        if expected is None:
            try:
                api('GET', f'contents/{repo_path}?ref={BASE_BRANCH}')
                sys.exit(f'NEW FILE ALREADY EXISTS ON BASE: {repo_path} — aborting')
            except SystemExit as e:
                if 'ALREADY EXISTS' in str(e):
                    raise
                print(f'  base OK (new file): {repo_path}')
            continue
        info = api('GET', f'contents/{repo_path}?ref={BASE_BRANCH}')
        sha = info.get('sha', '')
        if not sha.startswith(expected):
            sys.exit(f'BASE FILE CHANGED: {repo_path} is {sha[:12]}, expected {expected} — aborting')
        print(f'  base OK: {repo_path} {sha[:12]}')
    # 3. Create blobs.
    entries = []
    for repo_path, local, _expected in FILES:
        with open(local, 'rb') as f:
            data = f.read()
        blob = api('POST', 'git/blobs',
                   {'content': base64.b64encode(data).decode(), 'encoding': 'base64'})
        print(f'  blob: {repo_path} ({len(data)} B) -> {blob["sha"][:12]}')
        entries.append({'path': repo_path, 'mode': '100644', 'type': 'blob',
                        'sha': blob['sha']})
    # 4. Create the tree on top of the base tree.
    tree = api('POST', 'git/trees', {'base_tree': base_tree, 'tree': entries})
    print(f'tree: {tree["sha"]}')
    # 5. Create the commit.
    commit = api('POST', 'git/commits',
                 {'message': COMMIT_MSG, 'tree': tree['sha'], 'parents': [head]})
    print(f'commit: {commit["sha"]}')
    # 6. Create the branch (delete it first if a stale one exists).
    try:
        api('GET', f'git/ref/heads/{BRANCH}')
        api('DELETE', f'git/refs/heads/{BRANCH}')
        print(f'deleted stale branch {BRANCH}')
    except SystemExit:
        pass
    api('POST', 'git/refs', {'ref': f'refs/heads/{BRANCH}', 'sha': commit['sha']})
    print(f'branch: {BRANCH} @ {commit["sha"][:12]}')
    # 7. Verify every blob on origin before opening the PR.
    for repo_path, _local, _expected in FILES:
        info = api('GET', f'contents/{repo_path}?ref={BRANCH}')
        print(f'  origin OK: {repo_path} {info["sha"][:12]} size={info["size"]}')
    # 8. Create the PR.
    pr = api('POST', 'pulls', {
        'title': 'CAW templates: wire the 200 unnamed 2K26 template slots into Create-A-Wrestler',
        'head': BRANCH, 'base': BASE_BRANCH,
        'body': COMMIT_MSG})
    print(f'PR: #{pr["number"]} {pr.get("html_url")}')
    print(f'mergeable: {pr.get("mergeable")}  state: {pr.get("state")}')


if __name__ == '__main__':
    main()
