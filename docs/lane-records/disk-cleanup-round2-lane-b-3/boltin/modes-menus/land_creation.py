#!/usr/bin/env python3
"""Land the 2K26 bolt-in creation payload as branch muse/2k26-boltin-creation + PR.

API-only landing (no local clone/checkout push — the checkout is blob:none
partial, so the NO-SPARSE-COMMIT LAW says land via the Git Data API):
blobs -> tree on the muse/web-upgrade base -> commit -> ref -> PR.
29 new files + 1 modification (docs/CREATION_SUITE.md, +9 lines, the
2K26 addendum) — no deletions; the compare API is checked afterwards.
Follows land_modes.py (same stream).
"""
import base64, json, os, re, sys, urllib.request, urllib.error

TOKEN = re.search(r'GITHUB_PERSONAL_ACCESS_TOKEN=(\S+)',
                  open('/home/hatch/workspace/mpersona-scaffold/.env').read()).group(1)
REPO = 'mhvnsnt/Bannon'
BASE_BRANCH = 'muse/web-upgrade'
NEW_BRANCH = 'muse/2k26-boltin-creation'
LANDING = '/home/hatch/workspace/bannon-2k26-boltin/modes-menus/gitleaks-stage-creation'
# The ONLY modified file in this PR (everything else is new). The compare
# check below fails the landing if any other file is not 'added'.
ALLOWED_MODIFIED = {'docs/CREATION_SUITE.md'}

def api(method, path, payload=None, _tries=0):
    req = urllib.request.Request(
        'https://api.github.com' + path,
        data=json.dumps(payload).encode() if payload is not None else None,
        headers={'Authorization': 'Bearer ' + TOKEN,
                 'Accept': 'application/vnd.github+json',
                 'X-GitHub-Api-Version': '2022-11-28'},
        method=method)
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            return json.loads(r.read().decode())
    except (urllib.error.HTTPError, ConnectionError, TimeoutError) as e:
        # Retry transient failures (proxy drops, 5xx, rate limits). Blob
        # creation is idempotent (same content -> same SHA), so a retry
        # after a dropped response is safe.
        status = getattr(e, 'code', None)
        transient = status is None or status in (429, 500, 502, 503, 504)
        if transient and _tries < 4:
            import time
            time.sleep(2 * (_tries + 1))
            return api(method, path, payload, _tries + 1)
        raise

# 1. Base SHA (fresh, don't trust the earlier read)
base = api('GET', f'/repos/{REPO}/branches/{BASE_BRANCH}')
base_sha = base['commit']['sha']
print('base', BASE_BRANCH, base_sha)

# 2. Ref must not already exist
try:
    api('GET', f'/repos/{REPO}/git/ref/heads/{NEW_BRANCH}')
    print('ERROR: branch already exists:', NEW_BRANCH)
    sys.exit(1)
except urllib.error.HTTPError as e:
    if e.code != 404:
        raise
    print('branch does not exist yet - good')

# 3. Blobs
files = []
for root, _dirs, names in os.walk(LANDING):
    for n in sorted(names):
        full = os.path.join(root, n)
        rel = os.path.relpath(full, LANDING)
        files.append((rel, full))
files.sort()
print(f'{len(files)} files to land')
entries = []
for rel, full in files:
    with open(full, 'rb') as f:
        content = base64.b64encode(f.read()).decode()
    blob = api('POST', f'/repos/{REPO}/git/blobs',
               {'content': content, 'encoding': 'base64'})
    entries.append({'path': rel, 'mode': '100644', 'type': 'blob',
                    'sha': blob['sha']})
    print('  blob', rel, blob['sha'][:12])

# 4. Tree on the base (29 new entries + 1 modification - nothing deleted)
tree = api('POST', f'/repos/{REPO}/git/trees',
           {'base_tree': base_sha, 'tree': entries})
print('tree', tree['sha'])

# 5. Commit
commit_msg = """2K26 bolt-in (stream 5): complete creation system + the unlock

The COMPLETE 2K26 creation system, 100% - then beyond it: EVERY model
editable, even the in-game models 2K26 locks down - plus our tools and
every other game's creation parts folded in on top (Mars, 2026-11-20).

- CAW payload landed verbatim (54 jtable categories, 12 body-morph
  regions, typed taxonomy, jtable decoder, spec doc).
- Creation brick (BANNON_2K26_CREATION): CAS hub mirroring the real
  CAS_Screens.jsfb layout (24 screens), 54 categories, 31 hairstyles,
  attire slots, other creators routed from one door.
- THE UNLOCK: the editor opens on ANY model (stock, community mod, or
  ours) via bindEditTarget -> sculpt editor -> GNM Face Lab -> DNA save.
  2K26 locks hairstyle, face morph, body morph, attire parts, facial
  hair and gender/NPC/attributes on stock models; Bannon unlocks all
  six (docs/2k26-boltin-creation/UNLOCK.md).
- 6 NEW morph sliders (back, buttocks, armsUpper, armsLower, legsUpper,
  legsLower) - the ones 2K26 has and Bannon lacked - writing real DNA
  shape keys, restyled live.
- Other games folded in: No Mercy mesh-pool index, XIX catalog,
  MDickie/DNA system; VPW2/KoC2 pending (moves only in hand).
- Tests: 43/43 pass (tools/2k26-boltin-creation/test_bricks.cjs).
- Proof: 12 screenshots at 412x915, look-checked - 9 harness +
  3 real engine (local-append capture).

MODIFIED (the only modified file in this PR): docs/CREATION_SUITE.md
(+9 lines - the 2K26 addendum: a §5 bullet + a status-table row).
Everything else is a new file. No deletions.

No .jsfb file was hand-decoded: no community-decoded 2K26 CAS part
tables exist publicly (see COMMUNITY_SOURCES.md). The jtable decoder
is landed but NOT run (needs Mars's approval); part names stay pending.
No model GLBs are wired in (the 119 flipped-UV GLBs flagged by the
render-fix lane, PR #198, stay out until re-converted).
"""
commit = api('POST', f'/repos/{REPO}/git/commits',
             {'message': commit_msg, 'tree': tree['sha'],
              'parents': [base_sha]})
print('commit', commit['sha'])

# 6. Ref
ref = api('POST', f'/repos/{REPO}/git/refs',
          {'ref': 'refs/heads/' + NEW_BRANCH, 'sha': commit['sha']})
print('ref', ref['ref'])

# 7. PR
pr_body = """## What this is

Stream 5 of the 2K26 bolt-in, **creation half** (companion to PR #203, modes/menus/settings/HUDs): the **complete 2K26 creation system, 100%** — then **beyond it**, per Mars's directive (2026-11-20 ~22:22): in Bannon, **every model is editable** — face morph, body morph, hairstyles, facial hair, attire parts — even the in-game models 2K26 locks down. Plus our tools and every other game's creation parts folded in on top. The brick lands as a file under `tools/bricks-2k26/` (the PR #174 pattern); the append-prove lane owns appending it to `BANNON_v150.html` + in-game proof.

## 2K26 creation — what's in (complete list)

- **54 CAS part categories**, all landed with Bannon section/view/target mappings (24 attire, 12 body, 18 face) — from the CAW payload (`assets/creation/wwe2k26-caw-catalog.json`), landed verbatim (it was decoded and verified by the CAW lane but never landed until this PR).
- **24 CAS menu screens** mirroring the real `CAS_Screens.jsfb` layout (onboarding, persona, body template, height/weight, body, body blocks, face, face texture, skin, attire overview, color parts, parts placement, custom images, gimmick, paybacks, attributes, personality, abilities, skills, hit-point ratio, statistics, personal info, import, full-body painting). Each screen names its engine route or its pending reason.
- **Official limits** (200 CAW slots, 40+ body templates, 40 body layers, 60 attire layers/slot, 4 attire slots, 2,000 image slots, two-tone hair, body + face morphing) — from 2K's own Ringside Report.
- **12 body-morph regions** — the 6 Bannon already had, plus the **6 NEW sliders** (back, buttocks, armsUpper, armsLower, legsUpper, legsLower) that write real DNA shape keys and restyle the bound fighter live.
- **31 hairstyles** (the engine's `HAIR_LIST`) + two-tone hair + the GOATEE/MUSTACHE/SIDEBURNS facial-hair categories.
- **Other creators routed from one door:** arena (PR #188's `BANNON_CREATE_ARENA_2K26` when present, else the engine arena hub), show (PR #188), moveset (`openMovesetLib`), Create-A-Move (`openCreator` / `btnHubMoves`), entrance (`BANNON_ENTRANCE_EDITOR`), the engine's own creation suite router.

## Beyond 2K26 — the unlock

See `docs/2k26-boltin-creation/UNLOCK.md`. 2K26 locks hairstyle, face morph, body morph, attire parts, facial hair, and gender/NPC/attributes on its in-game models (grounded in community evidence: Facebook thread, PC trainer, patch notes). Bannon unlocks all six — the editor opens on **any** model (stock, community mod, or ours) via `bindEditTarget` → sculpt editor → GNM Face Lab → DNA save. No CAW slot needed; stock models edit in place and save as DNA recipes.

## Other games' parts (folded in)

No Mercy mesh-pool index (3,570 entries in the repo; 2,700 OBJs referenced in `mhvnsnt/wwe-wrestler-models`), XIX catalog (2,690 rows), MDickie = the DNA system itself. VPW2/KoC2: moves only in hand, no edit-part inventory — pending, nothing claimed. Full record in `assets/creation/bannon-creation-parts-other-games.json`.

## Pending (honest, with reasons)

| Item | Reason |
|---|---|
| Part names/counts per category | The jtable FlatBuffers decode needs Mars's approval to run on the pulled `.jsfb` files (decoder landed, not run). partCount stays null until then. |
| Custom images upload + 2,000-slot library | No image pipeline in the engine yet. |
| Paybacks + hit-point-ratio | No Bannon equivalent yet. |
| Body paint / face paint / makeup layers | Need the jtable part names. |
| VPW2/KoC2 edit parts | No inventory in hand. |
| No Mercy part identification | Most mesh-pool entries are unlabeled; no identity guessed from a file id. |
| GLB morph-target coverage for the 6 new sliders | The DNA keys write on every model; a GLB only morphs where its own morph-target set matches. The 2K26 universal-rig morph mapping is a follow-up. |
| Model GLBs | **Not wired in this PR** — the 119 flipped-UV GLBs (render-fix lane, PR #198) stay out until re-converted. Models are data/references only. |

## How it composes

- **PR #174** (open): the hub reports `BANNON_2K26_CREATION_EXT` (17 systems, 6 editors) when present, and says so honestly when absent. Nothing duplicated.
- **PR #188** (open): arena + show creators open through their bricks when loaded, else fall back to the engine hubs.
- **Engine systems used (all verified by grep on `BANNON_v150.src.html`):** `bindEditTarget`, `openGnmFace` (GNM Face Lab, 38 axes), `openCawFront`, `openMovesetLib`, `openCreationSuite`, `BANNON_DNA.save`, `applyHair` + `HAIR_LIST`, `restyleFighter`, `BANNON_MODEL_SOURCES`.

## Community-first verdict

No community-decoded 2K26 CAS part tables exist publicly (GitHub repos + code, PWM, SmackTalks all searched — see `docs/2k26-boltin-creation/COMMUNITY_SOURCES.md` with evidence labels + sha256). The CAS menu layout comes from the real `CAS_Screens.jsfb` strings; the categories come from our own CAW lane's decoded inventory; the lockdown facts come from published community evidence. **No .jsfb file was hand-decoded for this stream** — the jtable decoder is landed but not run, pending Mars's approval.

## Verification

- `tools/2k26-boltin-creation/test_bricks.cjs`: **43/43 PASS** (Node VM, stubbed engine surfaces incl. GNM/DNA/CAW_FRONT/bindEditTarget; brick categories verified byte-equal to the landed catalog).
- **12 screenshots at 412×915, look-checked** in `docs/2k26-boltin-creation/img/`: 9 harness + 3 real-engine (local-append capture — the brick loads live in the real engine in 52 s; its `status()` reports all 11 hooks. DNA/applyHair/restyleFighter show false in the `file://` capture only because the engine's own THREE load breaks there — all three are verified present in the source by grep, same pre-existing caveat as PR #203's real-engine shots).
- gitleaks: no leaks in the 1.3 MB payload.
- **29 new files + 1 modification** (`docs/CREATION_SUITE.md`, +9 lines — the 2K26 addendum: a §5 bullet + a status-table row). 0 deletions.

NO MERGE — Mars reviews first.
"""
pr = api('POST', f'/repos/{REPO}/pulls',
         {'title': '2K26 bolt-in (stream 5): complete creation system + the unlock (every model editable)',
          'head': NEW_BRANCH, 'base': BASE_BRANCH, 'body': pr_body,
          'maintainer_can_modify': False})
print('PR', pr['number'], pr['html_url'])
print('mergeable:', pr.get('mergeable'), 'state:', pr['state'])

# 8. Verify: compare must show additions only + the one allowed modification
cmp = api('GET', f'/repos/{REPO}/compare/{BASE_BRANCH}...{NEW_BRANCH}')
print('compare: ahead', cmp['ahead_by'], 'behind', cmp['behind_by'],
      'files', len(cmp['files']))
bad = [f for f in cmp['files']
       if not (f['status'] == 'added' or (f['status'] == 'modified' and f['filename'] in ALLOWED_MODIFIED))]
print('unexpected files:', bad if bad else 'NONE - 29 added + 1 allowed modification')
for f in cmp['files']:
    print(' ', f['status'], f['filename'], '+', f['additions'], '-', f['deletions'])
if bad:
    sys.exit(2)

