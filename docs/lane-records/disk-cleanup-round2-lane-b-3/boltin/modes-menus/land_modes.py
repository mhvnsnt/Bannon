#!/usr/bin/env python3
"""Land the 2K26 bolt-in modes/menus payload as branch muse/2k26-boltin-modes + PR.

API-only landing (no local clone/checkout push — the checkout is blob:none
partial, so the NO-SPARSE-COMMIT LAW says land via the Git Data API):
blobs -> tree on the muse/web-upgrade base -> commit -> ref -> PR.
New entries only, so no deletions are possible; the compare API is checked
afterwards. Follows bannon-2k26-clip-link/land_pr.py.
"""
import base64, json, os, re, sys, urllib.request, urllib.error

TOKEN = re.search(r'GITHUB_PERSONAL_ACCESS_TOKEN=(\S+)',
                  open('/home/hatch/workspace/mpersona-scaffold/.env').read()).group(1)
REPO = 'mhvnsnt/Bannon'
BASE_BRANCH = 'muse/web-upgrade'
NEW_BRANCH = 'muse/2k26-boltin-modes'
LANDING = '/home/hatch/workspace/bannon-2k26-boltin/modes-menus/gitleaks-stage'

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

# 4. Tree on the base (new entries only - nothing deleted)
tree = api('POST', f'/repos/{REPO}/git/trees',
           {'base_tree': base_sha, 'tree': entries})
print('tree', tree['sha'])

# 5. Commit
commit_msg = """2K26 bolt-in (stream 5): all modes/menus/settings/sliders/HUDs as bricks

Every 2K26 mode, menu, setting, slider and HUD variant, wired into
Bannon's engine where the hook exists - with modes renamed to fit
Bannon's universe (proposals for Mars, single reversible rename table)
and every pending item named with its exact unextracted file.

- Modes hub + 12 screens (Universe, Promoter/MyGM, Life in Limbo/MyRISE,
  History/Showcase, Tournament, Training Ground/PC, Promo, Stables,
  God Within/Island fold, Cards, Jukebox, MyStats) - actions call real
  engine functions (BANNON_UNIVERSE/CAREER/STORY/RPG/PROMOS).
- Settings: 28 controls, 18 WIRED live (difficulty, damage, reversal
  window, AI aggression/defense, hardcore/DQ/rope-break, blood, stamina
  mode, run-ins, graphics quality via BANNON_GFX, lower-third, subtitles,
  music), 1 STORED, 9 PENDING shown disabled with reasons.
- HUDs: all 106 layouts (69 ingame + 37 2k22) registered + switchable by
  match setup, 8 live toggles.
- Renames: 18 rows, 12 proposed / 4 kept / 2 not-in-bannon.
- Tests: 73/73 pass (tools/2k26-boltin-modes/test_bricks.cjs).
- Proof: 16 screenshots at 412x915, look-checked - 13 harness + 3 real
  engine (local-append capture; Universe reads live universe data).

No .jsfb file was hand-decoded: no community-decoded .jsfb mode data
exists publicly (GitHub/PWM/SmackTalks searched - see
COMMUNITY_SOURCES.md). Mode data is catalog-derived from PR #174;
settings spec comes from published community guides.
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

Stream 5 of the 2K26 bolt-in: **every 2K26 mode, menu, setting, slider and HUD variant**, wired into Bannon's engine where the hook exists. Bricks land as files under `tools/bricks-2k26/` (the PR #174 pattern); the append-prove lane owns appending them to `BANNON_v150.html` + in-game proof.

## Modes — hub + 12 screens (`BANNON_2K26_MODE_SCREENS`)

| Screen | Status | What it does |
|---|---|---|
| Universe | wired | Week card, sim/play per match, sim whole week, Watch Show, re-book, titles, news, 167 story actions, draft/sign/demands |
| Promoter (MyGM) | wired | 50-week season counter, gate via show economics, 5 power cards with real engine effects, free agents, 30-table backbone |
| Life in Limbo (MyRISE) | wired | Pick your wrestler, career sheet (age/peak/condition/morale/injuries), chapters, quests, Hall of Fame |
| History (Showcase) | partial | Chapter frames + play-a-moment; objectives pending `ShowcaseMaster.jsfb`; Bannon canon picks are Mars's call |
| Tournament | wired | Promo + size (4/8/16), bracket, sim to the end, play rounds |
| The Training Ground (PC) | wired | 13 drills; 5 map onto the 4 training minigames |
| Promo | wired | Speaker + target + type (7 types), cut a promo, promo battle |
| Stables | wired | Teams list, form a team |
| God Within (Island) | wired | The fold explained, Enter / Free roam doors, quests. Deep fold is the God Within lane's work — this is the door, not a duplicate |
| MyFACTION | not in Bannon | Honest panel: no card collector, no live-service shop |
| Jukebox | refs-only | Track list pending `MusicList.jsfb` |
| MyStats | partial | Standings from universe records; per-move stats pending the DB |

## Settings — 18 wired, 1 stored, 9 pending (`BANNON_2K26_SETTINGS`)

WIRED (each does something real): difficulty, damage scale (`DMG_SCALE`), reversal window (wraps `personaModsFor`), AI aggression/defense (wraps `BANNON_AI_DNA.profile`), hardcore rules, DQ, rope break, blood (gates `__spawnBlood`), stamina mode Normal/Infinite, entrance/mid/post run-ins (`BANNON_INTERFERENCE.CFG`), graphics quality (live via `BANNON_GFX.set` — converts PR #170's stored-only row), lower-third, subtitles, music volume, match music. STORED: camera shake. PENDING (disabled, with reasons): Stamina Cost/Recovery (needs an engine refactor — costs are scattered literals), pin kickout ×2 (no exposed minigame params), camera cut, weight detection, held input, button-mash accessibility, auto-reversal prompt. The 38 fine-grained Balancing rates + 31 advanced minigame params fold into the 5 live sliders and are listed in the registry, not shown as dead controls.

**2K defaults are UNKNOWN** — they live in the unextracted `MSC/Global/DefaultOptions.jsfb`. Guide values are recommendations, not defaults, and are not recorded as defaults anywhere.

## HUDs — 106 layouts (`BANNON_2K26_HUDS`)

69 ingame + 37 2k22, registered + switchable by match setup (fighter count, managers, match type — Royal Rumble, Chamber, Iron Man, Inferno, Gauntlet, WarGames, Casket, Ambulance, Dumpster, Underground, Ladder, LMS, I Quit, Cage, 3 Stages of Hell). 8 live toggles. Per-layout pixel positions pending the .jsfb decode.

## Renames — proposals for Mars (`BANNON_2K26_RENAMES`, full table in `docs/2k26-boltin-modes/RENAMES.md`)

MyGM → **Promoter** · MyRISE → **Life in Limbo** · Showcase → **History** · The Island → **God Within** (folded, not separate) · Performance Center → **The Training Ground** · Superstar → **Wrestler** · Create-A-Superstar → **Create-A-Wrestler** · WWE → **Bannon** · Raw/SmackDown/NXT → **AWE/JPCW/NWC**. Kept: Universe, Tournament, Hall of Fame, Cash-In. Not in Bannon: MyFACTION, Ringside Pass. One table, reversible (`setEnabled(false)` restores 2K names).

## How it composes

- **PR #174** (open): screens read `BANNON_2K26_MODES` when present (167 actions, 30 tables, drills, promos), fall back to embedded lists when absent. Nothing duplicated.
- **PR #170** (open): settings delegates to `BANNON_2K26_UI.set` for its keys; mode doors delegate to `BANNON_2K26_UI.openMode` when present, else click the play-menu tiles directly.
- **God Within lane**: owns the deep Island fold; this PR's God Within screen is the door only.

## Community-first verdict

No community-decoded .jsfb mode data exists publicly (GitHub repos + code, PWM, SmackTalks all searched — see `docs/2k26-boltin-modes/COMMUNITY_SOURCES.md` with evidence labels + sha256). Mode data is catalog-derived from CAK file paths (PR #174), not binary-decoded, and **no .jsfb file was hand-decoded for this stream**. The full settings spec comes from published community guides; HUD names come from the UI catalog.

## Notes found along the way

- **PR #174's append script has a marker bug**: it builds markers from filenames (`2K26_MODES`, underscore) but its bricks' comments use spaces (`2K26 MODES`), so its idempotency check never matches and re-running it would double-append. This PR's `append_bricks_modes.py` uses the bricks' real markers (and a distinct filename, so the two PRs don't conflict on the path). The append-prove lane should fix #174's script the same way before it runs.
- **No model GLBs in this PR.** The 119 flipped-UV GLBs flagged by the render-fix lane (PR #198) are not wired anywhere here.
- Panels sit at z-index 100001 — above the engine's dev chrome (99999–100000), so MODES/ANIMS/LOAD MOCAP don't overlap them.

## Verification

- `tools/2k26-boltin-modes/test_bricks.cjs`: **73/73 PASS** (Node VM, stubbed engine surfaces).
- **16 screenshots at 412×915, look-checked** in `docs/2k26-boltin-modes/img/`: 13 harness (built with the REAL PR #174 MODES brick) + 3 real-engine (local-append capture — the Universe screen reads LIVE universe data: Week 1, real roster, real titles). 3 look-check nits fixed (story-action numbers, promo/stables default picks, panel z-index).
- gitleaks: no leaks in the 1.5 MB payload.
- Additions only: 33 new files, 0 deletions, 0 modifications.

NO MERGE — Mars reviews first.
"""
pr = api('POST', f'/repos/{REPO}/pulls',
         {'title': '2K26 bolt-in (stream 5): all modes/menus/settings/sliders/HUDs as bricks',
          'head': NEW_BRANCH, 'base': BASE_BRANCH, 'body': pr_body,
          'maintainer_can_modify': False})
print('PR', pr['number'], pr['html_url'])
print('mergeable:', pr.get('mergeable'), 'state:', pr['state'])

# 8. Verify: compare must show additions only
cmp = api('GET', f'/repos/{REPO}/compare/{BASE_BRANCH}...{NEW_BRANCH}')
print('compare: ahead', cmp['ahead_by'], 'behind', cmp['behind_by'],
      'files', len(cmp['files']))
bad = [f for f in cmp['files'] if f['status'] != 'added']
print('non-added files:', bad if bad else 'NONE - additions only')
for f in cmp['files']:
    print(' ', f['status'], f['filename'], '+', f['additions'], '-', f['deletions'])
