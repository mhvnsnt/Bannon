# Bannon — Big Batch 3 build record

Date: 2026-11-23 (overnight run). Owner order: more of the game built at a
time, 100%. Status: WORKSPACE DRAFTS ONLY — nothing merged, nothing live,
nothing appended to the hosted build. The single blocker for landing is the
same as the prior lanes: no local Bannon checkout / no gh auth in this
sandbox (`gh auth status`: not logged in; `~/workspace` is not a git repo).
A VM/git-authed lane runs the append + deploy (RUN_SHEET addendum below).

Work dir: `~/workspace/bannon-big-batch/`
Read first (per task): `bannon-show-mode-systems-100.md`,
`bannon-universe-gm-rosters-shows.md`, `bannon-career-gm-universe-100.md`,
`bannon-arenas-show-worthy-lighting.md`. (`bannon-models-perfected-matches.md`
does not exist — no such file in the workspace.)

## 1. Marker bugs — verified fixed, not just re-stated

Both bugs were fixed by the 2026-11-23 show-mode wiring lane in the
workspace copies; this batch re-proved them against the CURRENT scripts
and extended the coverage:

- Bug 1 (underscore markers): original `append_bricks.py` derived markers
  from filenames (`2K26_MODES`) — matches nothing; re-running would
  double-append the 5 live bricks. Reproduced in simulation (5/5 doubled).
  Patched script appends ONLY Tier 0 on the live-build fixture.
- Bug 2 (Creation prefix): old marker `<!-- BANNON · 2K26 CREATION` is a
  prefix of the live CREATION_EXT header, so CREATION would be skipped
  forever. Reproduced (0 appends). Patched script (em-dash marker) appends
  CREATION exactly once.
- Bug 3 (found this batch): the showmode script's RING_NSIDED placeholder
  marker `<!-- BANNON · RING NSIDED` is NOT in the real ring brick file
  (verified) — the guard would have aborted every run. Fixed with the
  verified marker: the brick's line-2 title string
  `BANNON_RING_NSIDED — six-sided and eight-sided ring GLBs` (the brick's
  first line is a box-drawing comment).
- Bug 4 (found this batch, tests only — the SCRIPT was already correct):
  the ENTRANCE marker. The script (corrected by the marker-fix lane)
  uses the bare prefix `<!-- BANNON · 2K26 ENTRANCE`; the two test suites
  still asserted the old `ENTRANCE v2` form. Verified fresh 2026-11-23:
  `ENTRANCE v2` occurs 0 times in the live build and in every workspace
  copy of the brick (live build + `.live-check/sim/*` copies all read
  `ENTRANCE —`); the bare prefix is a substring of both forms, so the
  script is safe either way, but the tests were proving a marker the
  script no longer uses and would NOT have caught a double-append on the
  real live header. Fixed: all three tests now use the real live headers
  (bare ENTRANCE prefix). The suite now proves the fix against the ACTUAL
  live build, not a v2-flavored fixture.
- Fixture loss (found this batch): the marker-guard fixtures the prior
  lane stored under `/tmp/bsmw` were wiped by the 2026-11-23 service
  restart (ephemeral /tmp) and `test_show_mode_wiring.cjs` failed ENOENT.
  Rebuilt all 7 fixtures from real sources (5 headers verbatim from
  `BANNON_v150.live.html`, TIER0 first line from the verified brick file,
  CREATION header = the em-dash marker from the patched script's table —
  no workspace copy of the CREATION brick exists) in BOTH `/tmp/bsmw`
  and a durable copy `bannon-show-mode-wiring/fixtures-bsmw/` (+ README);
  the test now falls back to the durable dir when /tmp/bsmw is gone.

Tests (all green, this batch):
- `bannon-big-batch/test_batch3_append.py`: **32 passed, 0 failed** —
  both bugs reproduced on the originals, patched scripts append once,
  showmode appends 5 bricks once each, second runs idempotent, deploy
  lists name the moveset JSON, full append-list coverage.
- `bannon-show-mode-wiring/test_append_simulation.py`: **17 passed, 0
  failed** (was 15; +2 Batch 3 checks — the fixture now stages the
  required play brick, and asserts SKIP moveset-creator + WOULD append
  play brick). The fixture fix is in the TEST, not the script: the script
  correctly aborts when a required brick is missing.
- `bannon-show-mode-wiring/test_show_mode_wiring.cjs`: **119 passed, 0
  failed** (unchanged).
- `bannon-big-batch/test_big_batch_play.cjs`: **25 passed, 0 failed** (§3).

Edits made by this batch (all workspace drafts):
- `bannon-show-mode-wiring/append_bricks_showmode.py` — ring marker fixed
  (verified string), +2 entries: moveset-creator (conditional),
  big-batch-play (required). Docstring TBD note corrected.
- `bannon-show-mode-wiring/build_deploy_tree.py` — EXTRA_FILES gains
  `assets/moves/2k26/MOVESET_CREATOR_MOVES.json`.
- `bannon-show-mode-wiring/bundle_apk_assets.cjs` — explicit `add()` for
  the same path (add() silently skips a missing file, so this is safe
  before the JSON lands).
- `bannon-show-mode-wiring/test_append_simulation.py` — fixture stages the
  play brick; +2 checks.
- `bannon-modded-move-packs/render-coup-de-grace.html` — `attglb` /
  `recvglb` query params (defaults now the TEXTURED GLBs, §4); probe
  pages live in `bannon-big-batch/` (probe*.html), the shipped page is
  untouched except those params/defaults.

## 2. Append list — full coverage (what lands, in what order)

Run order on the VM lane (see RUN_SHEET addendum, §6):
1. `append_bricks.py` (patched) — TIER0 (first), SDB, ENTRANCE,
   CHAMPIONSHIPS, MATCHTYPES, CREATION_EXT, MODES. On the live build:
   WOULD append TIER0 only; 6x already-has per engine.
2. `append_bricks_modes.py` (unchanged, already exact) — RENAMES,
   MODE_SCREENS, SETTINGS, HUDS.
3. `append_bricks_creation.py` (patched) — CREATION.
4. `append_bricks_showmode.py` (Batch 3) — SHOW_MODE_WIRING (required),
   HIDDEN_ASSETS (conditional), RING_NSIDED (conditional, PR #391),
   MOVESET_CREATOR (conditional, fragment in this batch),
   BIG_BATCH_PLAY (required, this batch).

New bricks this batch:
- `bannon-big-batch/BANNON_BIG_BATCH_PLAY.html` (18,928 B) — play wiring,
  `window.BANNON_BIG_BATCH_PLAY` (§3). node --check clean.
- `bannon-big-batch/BANNON_MOVESET_CREATOR.html` (132,111 B) — fragment
  converted from the standalone doc
  `bannon-modded-move-packs/BANNON_MOVESET_CREATOR.html` (35 moves, 27
  decoded, 137 clips; script kept verbatim except the fetch path).
  node --check clean. Fetch change: the JSON is now fetched at
  `assets/moves/2k26/MOVESET_CREATOR_MOVES.json` (deployed-game path —
  both deploy lists pick the literal path up; also in EXTRA_FILES).
  The VM lane copies the JSON there from
  `bannon-modded-move-packs/MOVESET_CREATOR_MOVES.json`. If the fetch
  404s the embedded snapshot stands (existing .catch).

Deploy-list audit: every dir the Batch 3 bricks load BY NAME was already
in BOTH lists (Tier 0 JSON dirs, ring GLB dir
`assets/reference/modhunt/glb/rings/`, clips-animit, godwithin, sdb,
props). The only Batch 3 addition is the moveset JSON single file (§1).
OPEN: the Finn/Cass GLBs have no established repo home in any workspace
record (searched list3-work + live-check records — no `assets/characters`
or `assets/models` path on file). The demo serves them from the workspace
(`bannon-list3-work/glb-textured/`). The VM lane must confirm their repo
home before they can be added to either deploy list — do not guess a path.

## 3. Systems wired to play — headless proof (25/25)

Harness: `bannon-big-batch/test_big_batch_play.cjs` (+ results JSON).
Loads the 23 VERBATIM live bricks from `bannon-show-mode-play/bricks/`
plus the four draft engines and the play brick in a Node vm sandbox.
One subtlety found and handled: the four draft engines share top-level
names (`var DATA`, `var API`, `fail`/`missing`) — in ONE context the last
loaded file's globals break the earlier files' methods (career tickWeek
calls `API.earnXP`; sim simShow calls `API.makeCard`). The harness loads
each engine in its OWN vm context (their DATA literals are byte-identical,
sha b2bd591bd014dcb4), cross-links `BANNON_UNIVERSE_SIM` into the GM
context's window, and copies the four APIs into the main sandbox. The
play brick itself only reads globals, so it is unaffected.

Per system (all PLAY in the harness; startFight is stubbed headless, so
rendered live play on a phone still needs phone_play after deploy):

- **Universe week — PLAY (SIM-ONLY as a week).** 7 shows x 5 + THE CRASH
  x 3 = **38/38 matches resolved**, advanceWeek 1 -> 2, next card 8
  matches. Live play is per-show via RUN SHOW, not for the week.
- **RUN SHOW live path — PLAY.** Monday Night NWC match 1 VIPER vs KAGE
  (Singles) -> MATCH_SETUP {p1Name, p2Name, YOU/CPU} -> startFight entry
  reached (1 call, exact setup).
- **GM season — PLAY.** UNLOCKED, GM Cody "Corduroy Kid" Callahan
  (book-confirmed), era Bk5 Act I, 10-person harness roster, 4 weeks x 5
  matches = **20 matches**, standings wins sum to 20, THE CRASH booked as
  the PLE, Ronye signed as a free agent. Roster/ratings/budget are
  HARNESS-SUPPLIED test inputs, labelled so in every return — NOT 2K26
  values, NOT a book roster, NOT owner decisions. Power Cards / Dramas /
  Commissioner Goals refuse MISSING (expected — no 2K26 values in hand).
  Two test bugs found by the harness and fixed in the brick: the 8-person
  roster only yields 4 matches/week (title match consumes 2, rest pair
  up) — roster raised to 10; and the brick read `sum.table` where the
  engine returns `sum.standings`.
- **Career pick-any-character — PLAY.** Two careers: Bannon (Marquis),
  face, 4 weeks, record 3-1, level 2, xp 125; and **Maime (a manager,
  not a protagonist), heel, 4 weeks, 3-1, level 2** — pick-any works,
  MDickie style. Separate from Story Mode and God Within. MyRISE chapter
  contents + Career subtitles refuse MISSING (unextracted .jsfb).
- **God Within / Island — PLAY (enable).** enterGodWithin ->
  enableIsland (Island was ENABLED=false inert) -> BFS Locker Room ->
  My Booth in 6 steps -> rewards 861 rows, factions, islandGM (Hall
  Nighter). Standalone Island entry refuses; quest start refuses MISSING
  (Story_*.jsfb x16 NO SOURCE — expected, not a failure).
- **Refusals (all correct):** Career refuses 'John Cena' (no WWE roster
  names in hand); GM refuses Hall Nighter as a weekly GM (Island-only);
  GM without a budget refuses; runShowLive refuses an unknown show.
- **Tier 0:** `tier0Status()` reports NOT appended in the live build —
  expected until the Batch 3 append runs; nothing invents its values.
- **playAll()** runs all five paths in one call: ok.

## 4. REAL match demo — Finn Bálor 2019 Coup De Grace 2 on Big Cass

Renderer: `bannon-modded-move-packs/render-coup-de-grace.html` (prior
lane's proven page; this batch flipped its defaults to the TEXTURED GLBs
and added model-override params). Clips (decoded 2026-11-22, AnimIT K26):
attacker `3F4D42E950B75DE4` (Coup De Grace 2, 346f, 73 tracks), receiver
`44702D8ACFA6B6F9` (268f, 73 tracks). Models (textured):
`bannon-list3-work/glb-textured/finn_balor_2019.glb` (12 images) and
`big_cass.glb` (11 images). The `glb/` (untextured, 0 images) copies were
used for the first shoot — caught by eye-check, re-shot textured.
Server: `http://127.0.0.1:8931/` rooted at `~/workspace` (left running;
it wedged twice under load and was restarted — the render page loads
slowly under SwiftShader, ~9-30 s/shot; `shoot_patient.py` polls up to
150 s). Every shot: 1280x720, status `applied 72` bones on EACH model,
0 page errors (two transient server drops retried clean).

Eye-checked verdicts (`bannon-big-batch/renders/`, 1280x720):

| Frame | Verdict |
|---|---|
| f000 wide | PASS — Finn (black gear) at the corner, Cass (shirtless, black trunks, tan boots, knee brace) standing; both textured |
| f086 wide | PASS — Finn crouched at the corner, Cass flat on his back, legs up; receiver clip driving him down |
| f150 wide | PASS — Finn at the ropes, Cass flat; climb not yet started |
| f213 wide | PASS — Finn mid-air above Cass, feet down toward his torso: the double-foot-stomp impact pose |
| f213 close | PASS — Finn's feet land on Cass's chest/stomach, Cass flat, arms spread; the money shot |
| f213 side | PASS — same impact from the side; contact reads |
| f213 Elias (receiver = elias.glb, textured) | PASS — the SAME decoded receiver clip plays on Elias (red trunks, long dark hair) with Finn in the identical impact pose, 72 bones applied: the move retargets onto every model |
| f230 / f240 wide | FAIL — Finn essentially invisible (a dark smudge near Cass's feet); see root-motion finding below |
| f260 wide + close | FAIL — Finn half-buried: black torso fragment + detached-looking head on the mat |
| f280 wide | FAIL — only Finn's head visible on the mat |
| f300 wide | FAIL — only Finn's head + shoulder poke above the mat |
| f345 wide | PASS (with caveat) — Finn lying prone on the mat, full body reads; hips are sunk ~0.3 m (see below) |

**Root-motion finding (measured, not guessed).** Attacker clip J_Root
local translation (cm, 2K axes; glTF Y = -t_y/100): f200 (1.5, -135.0,
-133.9) = 1.35 m UP (dive apex); f213 (7.9, -72.6, -217.8) = 0.73 m up
(impact); f220 (5.3, -7.4, -268.1) ≈ mat level (landing); **f230 onward
t_y = +133.3 constant = 1.33 m BELOW the mat, through f345.** Bone
probe (probe2 page, world positions): Finn hips Y -0.53 (f230), -0.33
(f260), -0.40 (f300), -0.31 (f345); head Y -0.35, -0.05, +0.08, +0.35.
Cass's clip is floor-valid throughout (hips Y ≈ +0.10 every frame).
So: the decoded attacker clip plays perfectly through impact, then its
root motion plunges below the floor and never recovers — the raw clip's
tail (f220–f345) is not floor-valid. This is a property of the SOURCE
mod clip, not a render bug (same code path renders f213 and f345
correctly; fnv verified against the decode report's known value).
In-game the move ends/blends at impact (pin/get-up) — the tail must
never play raw. Do NOT "fix" it with a root-Y clamp in the render page:
clamping the root to 0 would float the body ~1 m (hips -0.33 -> +1.0).
The owed work is a moveset-lane decision: end the move at impact, or
repair the tail's root track. The demo as delivered is the impact
sequence (f000–f213, three angles) + the f345 end pose with this caveat
stated — f230–f300 are NOT presented as passing.

## 5. What is still blocked (exact blockers, plain words)

- **Nothing is merged or live.** No local Bannon checkout and no GitHub
  login in this sandbox. A VM/git-authed lane must run the append +
  deploy (RUN_SHEET addendum, §6). Until then Tier 0 values, the four
  modes bricks, Creation, hidden assets, ring, moveset creator and the
  play brick are workspace drafts only, and the live build is still ring
  kit + chop clip 4662 only.
- **No fresh phone_play census.** Rendered live play on a phone is
  unproven for every system in this batch, including the ones that PLAY
  in the headless harness. Needs the hosted build after deploy.
- **GM season needs owner calls to be real:** era snapshot (5 snapshots
  exist; the harness picked Bk5 Act I as a test input), GMs for 8 of 9
  weeklies (only Cody/UNLOCKED is book-confirmed), a real budget (no 2K26
  economy values exist anywhere in hand). The season plays on labelled
  test inputs until those are decided — do not mistake the harness season
  for a book-accurate one.
- **Island quests cannot complete:** Story_*.jsfb (16) have NO SOURCE in
  any extracted subset; ranks/prestige/XP, TowerMode, events, badges/
  boosts, Subtitle_Orion likewise. Enable + walk + rewards work; quest
  start refuses MISSING by design.
- **Coup De Grace 2 tail (f220–f345) sinks the attacker below the mat:**
  source-clip root motion (see §4). Moveset-lane call: end the move at
  impact or repair the tail's root track.
- **Finn/Cass GLB repo home unknown:** no workspace record gives their
  repo path, so they are in neither deploy list. VM lane to confirm.
- **/tmp is full** (512 MB tmpfs, 100% — mostly `/tmp/portpacks-perbank`,
  428 MB, another lane's scratch). I did not delete it. Temp extraction
  files for node --check went to the batch dir instead. The VM lane
  should clear /tmp scratch before long runs.
- **Local HTTP server is flaky under load** (wedged twice; the
  single-threaded `python3 -m http.server` drops connections when
  Chromium fetches the 3–7 MB GLBs). Renders were retried clean; use
  `shoot_patient.py` (150 s poll) for textured shots.

## 6. RUN_SHEET addendum (VM lane — append + deploy Batch 3)

Heads at preparation: main eb352e4, muse/web-upgrade 2ce41ce0 (verify at
run time). Follow `bannon-show-mode-wiring/RUN_SHEET.md` steps 0–5 first
(it covers the base append); this addendum adds the Batch 3 pieces.

1. Copy into the checkout (in addition to the RUN_SHEET files):
   - `bannon-big-batch/BANNON_BIG_BATCH_PLAY.html` ->
     `tools/bricks-2k26/BANNON_BIG_BATCH_PLAY.html`
   - `bannon-big-batch/BANNON_MOVESET_CREATOR.html` ->
     `tools/bricks-2k26/BANNON_MOVESET_CREATOR.html`
   - `bannon-modded-move-packs/MOVESET_CREATOR_MOVES.json` ->
     `assets/moves/2k26/MOVESET_CREATOR_MOVES.json`
   - `bannon-rings-6-8/wiring/BANNON_RING_NSIDED.html` ->
     `tools/bricks-2k26/BANNON_RING_NSIDED.html` (needs PR #391's 7 ring
     GLBs pushed first; else the entry SKIPs loudly — that is fine)
   - Patched: `bannon-show-mode-wiring/append_bricks_showmode.py`,
     `build_deploy_tree.py`, `bundle_apk_assets.cjs` (copy over the repo
     files, or regenerate the patches — the wiring dir's `patches/` are
     stale for these three files after Batch 3; diff against `orig/`).
2. Run the four append scripts in order (RUN_SHEET §4), then:
   `python3 tools/bricks-2k26/append_bricks_showmode.py --check` — expect
   WOULD append x5 bricks x2 engines (wiring, hidden, ring, moveset,
   play) or SKIP for ring/moveset if their files are absent.
3. Verify: `grep -c` each marker in both engine files must be >= 1:
   `BANNON_2K26_TIER0`, `2K26 RENAMES`, `2K26 MODE SCREENS`,
   `2K26 SETTINGS`, `2K26 HUDS`, `BANNON_2K26_CREATION —` (em-dash),
   `SHOW MODE WIRING`, `HIDDEN ASSETS`,
   `BANNON_RING_NSIDED — six-sided`, `MOVESET CREATOR`, `BIG BATCH PLAY`.
   Any marker at 2x in one engine file = double-append: STOP.
4. Deploy-tree check: `python3 tools/hosting/build_deploy_tree.py
   --list` must include `assets/moves/2k26/MOVESET_CREATOR_MOVES.json`;
   `node scripts/bundle_apk_assets.cjs --report` must list it too.
5. Re-run the tests from the checkout:
   `python3 test_batch3_append.py` (needs the batch dir),
   `node test_big_batch_play.cjs` (needs the live-brick snapshot dir —
   re-extract from the NEW live build first and expect
   `tier0Status().present === true` to flip the TIER0-ABSENT-LIVE check;
   update that one expectation when the append lands).
6. Redeploy, then fresh `phone_play` census. Confirm the Finn/Cass GLB
   repo home first (see §2 OPEN) before adding them to the deploy lists.

## 7. Files produced / touched (workspace)

Batch dir `~/workspace/bannon-big-batch/`:
- `BANNON_BIG_BATCH_PLAY.html` — play brick (new)
- `BANNON_MOVESET_CREATOR.html` — moveset-creator fragment (new)
- `test_batch3_append.py` — 32/32
- `test_big_batch_play.cjs` + `test_big_batch_play_results.json` — 25/25
- `shoot_patient.py` — patient screenshot helper (150 s poll)
- `probe-coup-de-grace.html`, `probe2-coup-de-grace.html` — diagnostic
  copies (bone/world-position probes; not shipped)
- `renders/cdg2-f000.png`, `f086`, `f150`, `f213`, `f213-close`,
  `f213-side`, `f213-elias`, `f230`, `f240`, `f260`, `f260-close`,
  `f280`, `f300`, `f345` — 1280x720, eye-checked (§4)
- `http-8931.log` — local server log
- (pre-existing, untouched: `portpacks/raw/` — another lane's work)

Edited elsewhere (workspace drafts only):
- `bannon-show-mode-wiring/append_bricks_showmode.py`,
  `build_deploy_tree.py`, `bundle_apk_assets.cjs`,
  `test_append_simulation.py`, `test_show_mode_wiring.cjs` (ENTRANCE
  marker aligned to the live header; bsmw fallback to durable fixtures)
- `bannon-show-mode-wiring/fixtures-bsmw/` — durable marker-guard
  fixtures (7 `.src` files + README), rebuilt from real headers 2026-11-23
- `bannon-modded-move-packs/render-coup-de-grace.html` (params + textured
  defaults)
