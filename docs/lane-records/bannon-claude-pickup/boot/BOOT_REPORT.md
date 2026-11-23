# Headless Boot Report — muse/claude-pickup-integration (Phase 4)

- **Branch:** muse/claude-pickup-integration @ 8d5526c8c11aaad12697c2e0884fd6351f0067ce (pushed, worktree clean)
- **Engine:** BANNON_v150.html, 80,992 lines, 5,424,670 B
- **Worktree:** ~/workspace/bannon-claude-pickup/worktree/ (sparse checkout)
- **Run 1:** 2026-11-21 ~02:48 EST (07:48 UTC). Run 2 (retry): ~02:55 EST — see §7.
- **Run 3 (Phase 4b):** 2026-11-21 ~03:00–03:23 EST (08:00–08:23 UTC), after adding
  `assets/vendor/` + `assets/js/` (932,372 B) to the sparse checkout — see §10.
  **Run 3 supersedes the §1 verdict: the game BOOTS to a working menu and character
  select.** The fight does not start in this sparse checkout (models unavailable →
  the designed playability gate holds the match for the player's call — §10.4).
- **Load at boot:** 1-min 0.51 at start (threshold 25 — no wait needed); 6.94 at 07:50 after the run.
- **Chromium:** /home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome
  (full Chrome, launched as version 159.0.8154.6), Playwright 1.65.1,
  NODE_PATH=/home/hatch/workspace/bannon-2k-wireup/harness/node_modules
- **Harness:** ~/workspace/bannon-claude-pickup/boot/boot_check.cjs — minimal Playwright script
  modeled on the repo harness tools/harness/play_and_record.cjs (same HTTP serve — file://
  blocks clip fetches per that file's own header — same line-231 Chromium fallback, same
  btnFight → csStart → gameState 'fight' route, same phone viewport 412×915).
  The repo harness itself was NOT used because its loader wait is hardcoded at 90s — too short
  for the 80,993-line engine, whose late bricks can appear 5–10 min after the loader gate;
  this script waits up to 600s for the loader and takes screenshots instead of video.
  BANNON_CHROMIUM was deliberately left UNSET to exercise the line-231 fallback.
  Raw machine-readable evidence: boot_raw.json (run 1), boot_raw_attempt2.json (run 2).

## 1. Verdict: ~~FAILS~~ — SUPERSEDED BY RUN 3 (§10): **BOOTS WITH ISSUES**

> **Run 3 (Phase 4b) verdict: BOOTS WITH ISSUES.** With `assets/vendor/` + `assets/js/`
> in the sparse checkout, the game boots to a real, working menu (gameState `menu`,
> `#btnFight` visible, screenshot-verified) and reaches character select (BANNON vs
> VIPER, full match options). Time to menu: 197.6 s (run 3c; 382.4 s on the
> contention-slowed 3b). **Zero page errors.** The fight does NOT start in this
> checkout: both fighter GLBs 404 (sparse tree — `assets/characters` still not
> checked out, 1,300 MB, forbidden to pull), the char-select screen shows
> "⚠ BANNON — MODEL UNAVAILABLE · ⚠ VIPER — MODEL UNAVAILABLE", and the
> BANNON_PLAYABILITY match-start gate (BANNON_v150.html ~:638–1060) refuses a
> silent start with failed models — it shows a retry / placeholder / back dialog
> and waits for the player's call. That is the engine's *designed* behaviour when
> models fail, not an engine defect; in a full checkout the models would bind and
> the gate would proceed. Whether a fight starts and both fighters bind in a full
> checkout is still **unverified** — this run cannot answer it.
>
> The original §1 text below is kept as the record of runs 1–2 (sparse tree
> WITHOUT the vendor scripts). Everything in it was true of that environment.

The integrated game does **not** reach the menu in this sparse worktree. The page loads,
runs its scripts, and then shows its own failure screen: the engine's line-3378 guard
replaces the body with **"THREE.js failed to load. Check connection and reload."**, and the
boot self-test banner reads **"BOOT FAIL — undefined after load: applyShape, updateWobble
(a script block threw during load — fighters will render as pucks)"**. No menu, no ring,
no fighters, no fight. `gameState` is null, `#btnFight` never becomes visible, so the
fight route was never attempted (per task: do not force it).

**Root cause, exactly:** THREE.js never loads, because BOTH of its supply paths fail in
this environment:

1. **Local vendored scripts 404 (17 files, 932,372 B total).** Every `<script src>` under
   `assets/vendor/` and `assets/js/` 404s because those directories are NOT in this
   worktree's sparse-checkout set — the exact VENDORED SCRIPTS artifact Phases 1–2 already
   recorded (verify_shipping.cjs check 5 fails in this sparse tree for the same reason).
   Re-verified at the current HEAD with `git ls-tree -r -l HEAD -- assets/vendor/
   assets/js/`: **all 17 files exist in the repo tree** (three.min.js 603,445 B,
   GLTFLoader.js 96,550 B, FBXLoader.js 100,686 B, fflate.min.js 30,081 B,
   meshopt_decoder.js 23,379 B, bannon_kaykit.js 20,452 B, SkeletonUtils.js 12,211 B,
   UnrealBloomPass.js 12,612 B, BVHLoader.js 9,250 B, CCDIKSolver.js 9,567 B,
   EffectComposer.js 6,271 B, MaskPass.js 2,193 B, RenderPass.js 1,746 B,
   ShaderPass.js 1,416 B, LuminosityHighPassShader.js 1,228 B, GammaCorrectionShader.js
   679 B, CopyShader.js 606 B). Nothing is missing from the branch — only from this
   checkout.
2. **Every CDN fallback fails with `net::ERR_SSL_PROTOCOL_ERROR`.** The engine retries
   THREE from cdnjs, unpkg and jsdelivr, FBXLoader/fflate/inflate from jsdelivr/unpkg/
   raw.githubusercontent.com, and Rapier from esm.sh — all 13 external requests die with
   the same SSL error (the sandbox proxy blocks direct TLS from Chromium, which the
   harness launches with `--no-proxy-server`). This is systematic across 5 hosts, not
   transient flakiness.
3. **CDN could not have saved the boot anyway.** Only THREE, FBXLoader, fflate and
   inflate have CDN fallbacks; GLTFLoader, SkeletonUtils, CCDIKSolver, meshopt_decoder,
   BVHLoader, all 7 post-processing shaders and bannon_kaykit.js have NO CDN fallback —
   the local vendor files are the only path for them.

**What the coordinator needs to unblock a real boot:** add `assets/vendor/` +
`assets/js/` to the sparse checkout (~0.9 MB — trivial against the ~2G logical headroom;
this is vendor JS, not the 1,300 MB character GLBs the task forbade pulling). This phase
did NOT do that: the task forbade expanding the sparse checkout and forbade repo
modifications, so the unblocker is reported here, not performed. A boot from a full
checkout (or CI) would have all 17 files and is expected to behave differently — but
that is NOT verified by this run.

## 2. Timings

| Milestone | Run 1 |
|---|---|
| Browser launched | 3.8 s |
| domcontentloaded (5.4 MB HTML) | 37.0 s |
| Loader-gate predicate satisfied | 37.2 s |
| Time to menu | **n/a — menu never reached** |

Note: the 37.2 s "loader gate PASSED" is a **FALSE PASS**. The gate predicate (boot
screen hidden + no "loading…" text) is satisfied by the failure screen too — the boot
screen hides and the THREE-failure message contains no "loading" text. The repo harness
shares this predicate, so it would report "loader done" on a failed boot as well.
This run caught the failure only because it also checked `#btnFight` visibility and
`gameState` (null). Any future boot gate should require a menu element, not just the
absence of the loader.

## 3. Console errors — full list with classification

### FATAL (break boot — all cascade from the single THREE-load failure)

**Page errors: 19.** First and root: `THREE missing` (Error at BANNON_v150.html:3379:9,
8.7 s) — the line-3378 guard throwing after the three.min.js 404. Everything after it
is downstream of THREE/fighters never existing:

| # | Time | Error | Location |
|---|---|---|---|
| 1 | 8.7 s | `THREE missing` | BANNON_v150.html:3379:9 — **the root error** |
| 2 | 8.8 s | `V3 is not defined` | :4851:13 |
| 3 | 8.8 s | `THREE is not defined` | :7489:12 (via :7742:3) |
| 4 | 9.2 s | `THREE is not defined` | :11523:20 |
| 5 | 9.2 s | `THREE is not defined` | :14367:17 |
| 6 | 33.3 s | `THREE is not defined` | :18591:12 |
| 7 | 34.1 s | `fighters is not defined` | :22618:26 (`stability`, via `validate` :22627:45) |
| 8 | 34.7 s | `fighters is not defined` | :22777:30 |
| 9 | 34.8 s | `Vert is not defined` | :28275:55 (`v72_install`, via :28753:3) |
| 10 | 34.9 s | `fighters is not defined` | :22777:30 |
| 11 | 34.9 s | `GLOCK is not defined` | :31473:7 (`_enforce`, via `lockGLOCK` :31479:5) |
| 12 | 35.3 s | `THREE is not defined` | :41327:13 (via :41401:3) |
| 13–19 | 35.4–37.6 s | `fighters is not defined` ×7 | :22777:30 (×5), :46088:5 (×2) |

`fighters is not defined` (×9) is the direct reason no match can start: the fighter
array is never created because engine init threw at the THREE guard. `V3`, `Vert` and
`GLOCK` are THREE-dependent globals that never got defined. No page error in the list
has an independent cause — all 19 trace to the missing THREE.js.

**Console errors: 39.** 26× "Failed to load resource: 404", 12× "Failed to load
resource: net::ERR_SSL_PROTOCOL_ERROR", plus 1× the engine's own boot self-test line:
`[BOOT SELF-TEST] BOOT FAIL — undefined after load: applyShape, updateWobble (a script
block threw during load — fighters will render as pucks)` (37.2 s).

**Failed requests: 55** (each local 404 is logged twice — once as HTTP 404, once as
`net::ERR_ABORTED` — so 55 entries = 17 local 404s ×2 + 13 SSL failures + 7 further
local 404s). The 17 local vendor 404s are listed in §1. The 13 SSL failures are the
CDN fallbacks listed in §1. The remaining 7 local 404s are NOISE (below).

### NOISE (asset-load failures — would not break boot on their own)

- `assets/dialogue/bannon_dialogue.json` (404 + SSL fallback) — dialogue data, sparse-tree miss.
- `assets/models/env/mdickie/world/venues.json` (404 + SSL fallback) — venue data, sparse-tree miss.
- `assets/data/godwithin/storylines.json` (404) — story data, sparse-tree miss.
- `assets/icons/icon-192.png` (404) — PWA icon, cosmetic.
- `/health` (404) — health-check endpoint, not a file the game needs.
- `BANNON_mocap_full_data.json`, `BANNON_mocap_full_data__1_.json`,
  `assets/BANNON_mocap_full_data.json` (404 ×3) — mocap data, sparse-tree miss.
- `assets/moves/clips_available.json` (SSL fallback only — the local file exists in the
  sparse tree via assets/moves/, so only its remote fallback attempt failed).
- `https://esm.sh/@dimforge/rapier3d-compat@0.14.0` (SSL) — Rapier physics CDN; would
  matter for the RAPIER ROPES brick in a successful boot, but here it is masked by the
  THREE failure.

No character-GLB failures appeared at all — the game died before any model loading
began, so the expected 1,300 MB streamed-assets noise never materialized.

## 4. Chromium fallback verification — WORKS

Run with **BANNON_CHROMIUM unset**: the line-231 fallback in
tools/harness/play_and_record.cjs resolved on its own to
`/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome` (file exists,
311,672,136 B, executable) and the browser launched as version 159.0.8154.6. The Phase 1
fix is verified working — no env var needed.

## 5. Known follow-ups checked

- **Duplicated BANNON_ARENA_2K brick — CONFIRMED executing twice.** The console shows
  `[BANNON_ARENA_2K] THREE/GLTFLoader missing — brick inert` TWICE (36.9 s and 37.0 s),
  one per copy — matching the duplicate log lines at 75899 + 80616 recorded in PASS3.
  Both copies are inert (THREE missing), so no visible problem beyond the double log in
  this run. `window.BANNON_ARENA_2K` was `undefined` at the menu check (the brick never
  defines it without THREE). Whether the duplication causes a visible/functional problem
  in a successful boot could NOT be verified here — THREE missing masks it.
- **v1/v2 ENTRANCE situation — no visible problem in this run.** `window.BANNON_2K26_ENTRANCE`
  IS defined (the inlined v1 brick from #190) with keys motions, getMotion, titantronFor,
  titantronCount, chaseRange, chaseCount, chaseFiles, pyroSample, motionFor, assign,
  timeline, openEditor — it loaded without error. #201's v2 brick remains a tool file
  only, as recorded. Entrance functionality itself could not be exercised (no menu).
- **HTML syntax checker block-17 failure** — pre-existing, not re-checked in this phase
  (out of scope for a boot run).

## 6. What the screenshots show (own-eyes check)

- **menu.png / menu-attempt1.png** (viewed): a red banner across the top reading
  "BOOT FAIL — undefined after load: applyShape, updateWobble (a script block threw
  during load — fighters will render as pucks). Open SENSES → COPY FULL REPORT and send
  it." Below it the word "reload." (the tail of the THREE-failure message) on a black
  screen. Stray HUD chrome only: an "LB" circle top-left, "MOVES" and "ANIMS" buttons
  right, an "AUTOPILOT • staged 0 • queue 0" pill bottom-left, an orange round button
  bottom-right. **No menu, no ring, no fighters, no background scene.** This is the
  failure screen, not the menu — the file is named menu.png because that is the capture
  point, not because a menu is shown.
- **charselect.png / fight-0s.png** — NOT produced: the fight route was never attempted
  because `#btnFight` was not visible (per task: do not force it).

Oddity noted, not explained: `document.body.innerText` at the menu check contained raw
brick source text (the `// BRICK 117: ADVANCED KINEMATICS…` comment block, line 35537),
although script content is normally excluded from innerText. Some brick appears to
render source into the DOM, or the line-3378 body wipe interacts with the parser in an
unexpected way. Flagged for the coordinator; it does not change the verdict.

## 7. Retry (run 2) — identical failure, determinism confirmed

Run 2 started 5 min after run 1 (per task procedure, to rule out saturation) and
reproduced the failure exactly:

- Same root error first: `THREE missing` at BANNON_v150.html:3379:9 (2.1 s).
- Same counts: console errors 39, failed requests 55, ARENA_2K boot logs 3;
  page errors 18 vs 19 (one fewer `fighters is not defined` repeat — timing jitter in
  a polling loop, immaterial).
- Same state at the menu check: `gameState` null, `#btnFight` not visible, identical
  body text (`THREE.js failed to load…` + BRICK 117 source), `hasEntrance` true.
- **The two screenshots are byte-identical** (sha256
  39b35b24995b418c86588ce9cce4dd204d216a6eaf8c3aa1ddc5632040d3a782 for both
  menu-attempt1.png and menu-attempt2.png).
- Faster only because the page was warm: domcontentloaded 4.7 s (vs 37.0 s cold in
  run 1), failure screen at 4.9 s. Load at retry time: 1-min 2.40.

The failure is deterministic and is NOT saturation. No third run was made.

## 8. Could NOT verify (runs 1–2 list — mostly superseded by run 3, see §11)

- Whether the integrated game boots to the menu in a full checkout (all 17 vendor
  files present) — this run cannot answer that; it only proves the sparse-worktree
  boot fails on the missing vendor files + blocked CDN.
  **ANSWERED by run 3 (§10): it boots to the menu with the vendor files present.**
- Whether a fight starts and both fighters bind — never reached (no menu).
  **Still open after run 3 (§10.4, §11): the gate holds the match because the
  fighter GLBs are missing from this sparse checkout.**
- Whether the duplicated BANNON_ARENA_2K brick causes a visible problem in a working
  boot — masked by the THREE failure.
  **ANSWERED by run 3 (§10.6): no visible/functional harm; only a double log line.**
- Whether the v1 ENTRANCE brick (or the missing v2 inline) causes any problem in play.
  **Still open after run 3 (§10.6): loads cleanly, `play()` never ran (gate).**
- Boot time to menu — no menu was reached, so there is no time to report.
  **ANSWERED by run 3 (§10.3): 197.6 s (3c), 382.4 s (3b, contended).**
- The late-brick streaming behaviour (5–10 min after the loader gate) — the page died
  at ~37 s, before any of it could be observed. **Still open (§11).**

## 9. Bottom line for the coordinator (updated after run 3)

**The branch boots.** With the vendor scripts present, the integrated game reaches
a working menu and character select with zero page errors. The two Phase 4
blockers are resolved: THREE.js loads locally, and the loader gate passes at a
real menu. What remains unverified is the fight itself — and the reason is
environmental, not an engine defect: the fighter GLBs are not in this sparse
checkout, and the engine's playability gate correctly refuses to start a match
with failed models, waiting for the player's retry/placeholder/back choice. To
verify a fight, the next run needs a checkout with the character GLBs (or CI).
Secondary findings for the coordinator: (a) the loader-gate predicate (repo
harness included) false-passes on the failure screen — future boot gates should
require a menu element; (b) the duplicated ARENA_2K brick executes twice but is
harmless on a working boot; (c) the "ARENA: ARENA: RAW_2K" double label is a
separate single-copy cosmetic bug at BANNON_v150.html:75891 (brick prefixes
"ARENA: " onto a span inside a button that already says "ARENA: "); (d) the
harness's failed-request cap (200) hides post-`csStart` failures, and it takes
no post-`csStart` screenshot — both worth fixing in the harness before the
next boot run.

## 10. Run 3 (Phase 4b) — the real boot, after the unblocker

### 10.1 The unblocker (local-only, no repo change)

- Measured first: `git ls-tree -r -l HEAD assets/vendor/ assets/js/` = **932,372 B,
  17 files** — exactly as expected. `git sparse-checkout add assets/vendor/
  assets/js/` applied; worktree grew 1,260,687 → 1,261,598 KB apparent (**+911 KB**,
  not gigabytes). Worktree still clean (`git status` empty), same HEAD 8d5526c8.
  Sparse set now also includes `assets/vendor/` + `assets/js/`; nothing else added
  (`assets/characters`, 1,300 MB, NOT pulled, per task).

### 10.2 Three tries, one boot (3a / 3b / 3c)

Run 3 took three harness executions, all the same boot — the first two died on
harness limits, not on the game:

| Try | Start (UTC) | Outcome |
|---|---|---|
| 3a | 07:57 | `page.goto` timed out at the harness's 180 s limit waiting for `domcontentloaded`. With vendor scripts present the engine actually runs its full init during parse; 180 s was only enough when the engine died early at the THREE guard (runs 1–2). Load 13.5 at the time (another lane's browser was running concurrently). No `boot_raw.json` — the harness died before writing it. |
| 3b | 08:05 (retry after 5 min, per procedure) | **MENU REACHED.** `domcontentloaded` 370.1 s, loader gate PASSED 382.4 s, gameState `menu`, `#btnFight` visible. Then the harness died: `page.screenshot` timed out at the 30 s default (the renderer was saturated — the menu itself reports "0 FPS POTATO" under swiftshader). Again no `boot_raw.json`. Load at start 2.26. |
| 3c | 08:13 (evidence pass) | **Full run, EXIT=0.** Harness hardened first (LOCAL harness file only — not repo code): goto timeout 180 s → 600 s; screenshots wrapped in try/catch with 180 s timeout + `animations:'disabled'`; interim `boot_raw.json` written right after the menu state so menu evidence survives a later failure. |

Each failed harness left its Chromium child running (Playwright child survives
`process.exit`); the strays (PIDs 71675, 85014) were killed by exact PID before the
next try. A second, unrelated Playwright browser (profile `4Es5No`, then `cnt0e7`)
belonging to another lane was running concurrently during 3a/3b — left alone.
(Note: the raw 3a log file was overwritten when 3b's log was copied to the
`boot_run_attempt3.log` name for consistency; 3a's outcome is recorded verbatim
in the table above — `page.goto` timeout at 180 s, EXIT=2 — but the original
3a log file no longer exists. 3b and 3c logs are intact.)

### 10.3 Run 3c timings and state

| Milestone | 3c | 3b (for comparison) |
|---|---|---|
| Browser launched | 2.3 s | 0.8 s |
| domcontentloaded (5.4 MB HTML + vendor JS + full init) | 193.1 s | 370.1 s |
| Loader-gate predicate satisfied | 197.6 s | 382.4 s |
| Menu verified (`gameState='menu'` + `#btnFight` visible + screenshot) | 200.2 s | 385.9 s |
| Character select visible (after `btnFight` click) | 224.5 s | — (died at menu screenshot) |
| `csStart` clicked | 245 s | — |
| Fight | **never reached** (see §10.4) | — |

Load at 3c start: 0.62 (1-min). The 3b/3c time-to-menu gap (382 s vs 198 s) is
contention + warm caches, not nondeterminism in the game: both runs produced the
identical menu body text. Boot to menu takes **~3–6 minutes on this VM** — slow,
but it gets there. Raw evidence: `boot_raw_attempt3.json`,
`boot_run_attempt3.log` (3b), `boot_run_attempt3b.log` (3b duplicate),
`boot_run_attempt3c.log` (3c), `menu-attempt3.png`, `charselect-attempt3.png`.

### 10.4 Why no fight — the playability gate, by design (environment cause)

1. Both fighter GLBs 404 in this sparse tree (`assets/models/BANNON_rigged.glb`
   local 8× + raw.githubusercontent.com fallback 11×, SSL-blocked; `jager_attire01.glb`,
   `MDICKIE_tinted.glb` also 404). The char-select screen shows the engine's own
   banner: **"⚠ BANNON — MODEL UNAVAILABLE · ⚠ VIPER — MODEL UNAVAILABLE"**.
2. `csStart` → `startFight()` is wrapped by the **BANNON_PLAYABILITY match-start
   gate** (BANNON_v150.html ~:638–1060, `installGate` ~:1035). `shouldGate()` is
   true for a real match start. The gate polls every 250 ms for `allSettled`
   (model `bound` / `procedural` / `failed`); when all settle and any `failed`,
   it shows a load-failure dialog — **retry / placeholder / back** — and waits
   for the player's call: "a FAILED fighter needs the player's call, not a
   silent start" (source comment, ~:957). The match never starts until the
   player chooses.
3. The harness waited 60 s on the button route, then called `startFight()`
   directly — but the gate ignores it (`_gateBusy`: "a gate is already open —
   ignore double taps", ~:867), so the fallback waited another 60 s and timed
   out. `gameState` never became `fight`. No errors accompanied this: 0 page
   errors, and only 11 console errors (all resource 404s/SSL) in the whole
   245–463 s window; the page went quiet after 393.2 s.
4. **This is designed behaviour + missing models, not an engine defect.** The
   gate exists precisely to stop invisible-fighter matches (source comment,
   ~:979: "the old code proceeded silently here and the match started
   invisible"). In a full checkout the GLBs would bind and the gate would
   proceed to the bell. The harness as written cannot get past the dialog —
   correctly, since the retry/placeholder/back choice is the player's (and
   choosing placeholder would force procedural bodies, which Mars's rule
   forbids unless deliberately chosen).
5. Caveat: the load-failure dialog itself was NOT screenshotted (the harness
   only captures menu / charselect / fight-0s). The gate explanation is
   grounded in the source path + the failed-model evidence + the silent
   120 s wait, not in a screenshot of the dialog. A future harness run should
   capture a post-`csStart` screenshot to see it directly.

### 10.5 Console errors — all noise, zero fatal (run 3c)

- **Page errors: 0.** No uncaught exceptions anywhere in the boot, menu, or
  char-select flow. (Runs 1–2 had 19/18, all cascading from the THREE failure.)
- **Console errors: 227, in exactly 2 groups:** 209× "Failed to load resource:
  404" + 18× "Failed to load resource: net::ERR_SSL_PROTOCOL_ERROR". Zero
  engine/logic console errors. Every one is a sparse-tree asset miss or a
  sandbox-blocked CDN fallback.
- **Failed requests: 200 recorded (harness cap — the true count is higher).**
  Breakdown of the recorded 200: 99× `assets/moves/clips/CIPHER_FERAL_RUN.json.jgz`
  (a retry storm: the same missing clip re-requested 99× in ~2 s at 159–161 s —
  noisy, not fatal); 17× `assets/portraits/BANNON.png`; 16×
  `assets/models/arena_props/wall.gltf.glb`; 11× BANNON_rigged.glb via
  raw.githubusercontent.com (SSL); 9× crowd `Knight.glb`; 8× BANNON_rigged.glb
  local; 6× `/health`; weapons/desk/ring/arena GLBs, `texmap.json`,
  `bannon_dialogue.json`, `venues.json`, `storylines.json`, mocap JSON,
  `icon-192.png`, Rapier via esm.sh (SSL). The cap was hit at ~226 s, so
  post-`csStart` failures are undercounted in the request list — but console
  errors show only 11 after 245 s, last at 393.2 s.
- The CDN SSL failures (18) are the same sandbox-proxy block as runs 1–2; with
  local vendor files present they no longer matter for boot (THREE loads
  locally). Rapier (esm.sh) is still unreachable — the RAPIER ROPES brick
  cannot load its physics lib in this environment.

### 10.6 The two masked questions — answered

- **Duplicated BANNON_ARENA_2K brick: NO visible/functional harm on a working
  boot.** Both copies execute: `[BANNON_ARENA_2K] live — RAW_2K / SMACKDOWN_2K /
  WRESTLEMANIA_2K / NXT_2K` logged twice (170.7 s and 188.1 s), and the second
  copy overwrites `window.BANNON_ARENA_2K` with an identical object. The arena
  brick then falls back gracefully when its GLBs 404: "2 GLB(s) failed for
  RAW_2K — keeping procedural arena" (arstadium00029, arfloor00062) and
  "texmap fetch failed — PBR fallback only". One arena renders in the
  char-select background; no doubled geometry, no errors, menu unaffected.
  The double log line is the only observable trace of the duplication.
- **"ARENA: ARENA: RAW_2K" is NOT from the duplication.** The menu button's
  HTML already says `ARENA: <span id="arenaName">…</span>` (:2607), and the
  arena brick writes `an.textContent='ARENA: '+window.ARENA_PRESET` (:75891)
  into that span — one copy alone produces the doubled prefix. That line
  exists only in the FIRST copy. It is a pre-existing cosmetic bug in the
  brick, unrelated to the duplication question. (Not fixed here — repo change
  for the parent to decide.)
- **v1 ENTRANCE brick: loads cleanly, function still NOT exercised.**
  `window.BANNON_2K26_ENTRANCE` is defined with all 12 keys (motions,
  getMotion, titantronFor, titantronCount, chaseRange, chaseCount,
  chaseFiles, pyroSample, motionFor, assign, timeline, openEditor), same as
  runs 1–2. Its `play()` path is called from inside `startFight` (~:17319,
  `BANNON_ENTRANCE.play(p1)`, real starts only) — which the playability gate
  never let execute. So entrance functionality remains unverified for a new
  reason (gate, not THREE). #201's v2 brick remains a tool file only.

### 10.7 What the screenshots show (own-eyes check, run 3c)

- **menu-attempt3.png** (viewed): a real, complete main menu. "BANNON" title,
  "FIRE RAT · SCORPIO REIGN · LP3", "BANNON v77" top-right, "BUILD —
  (unstamped source) · 1 FPS POTATO". Buttons: ▶ PLAY, QUICK FIGHT,
  "ARENA: ARENA: RAW_2K" (the double-prefix bug, §10.6), DIFFICULTY:
  VETERAN, OPPONENT: VIPER. CREATION SUITE grid: CREATE, SUPERSTAR, MOVE
  FORGE, MOVESET, MOVESET STUDIO, MOVE SET, MODELS, CREATIVE CTRL, DIRECTOR,
  plus CREATE-A-SHOW / CREATE-A-ARENA pills overlapping the lower tiles and a
  "staged 0 · queue 1" pill — some floating-button overlap at this phone
  viewport, cosmetic. MOVES and ANIMS buttons top-right. This is a working
  menu, not the failure screen.
- **charselect-attempt3.png** (viewed): full character select. PLAYER 1
  BANNON ("The Broken…", Independent · Variable · CANON · ORTHODOX) vs
  PLAYER 2 VIPER, stat bars (PWR/SPD/CHIN/HP), VS header, CREATE/BACK
  buttons. Banner: "⚠ BANNON — MODEL UNAVAILABLE · ⚠ VIPER — MODEL
  UNAVAILABLE". Background: the procedural RAW 2K arena (pink/red, "RAW 2K"
  visible) — the 2K GLB arena fell back to procedural as logged. Roster row:
  BANNON, VIPER, KAGE, BRUTUS, ZE… with solid-colour placeholder portraits
  (portrait PNGs 404). Options: PLAYER vs CPU, ONE ON ONE, Default (Attire
  1), Comeback, None, FIRE PIT, NO LIMIT, SINGLE FALL, KO WIN: OFF, MODEL:
  Default · Bannon · Rigged. The FIGHT button sits bottom-right, partly
  covered by the CREATE-A-ARENA pill (the harness clicks it by id, so the
  overlap did not block the click).
- **fight-attempt3.png — NOT produced:** no match started (gate, §10.4), so
  there was no fight to screenshot.

### 10.8 Loader-gate predicate (secondary finding, unchanged)

In run 3c the gate passed at a REAL menu (verified by gameState + `#btnFight` +
screenshot), so the predicate happened to be right this time — but the Phase 4
finding stands: the predicate ("boot screen hidden + no loading text") also
passes on the failure screen, and the repo harness shares it. Future boot
gates should require a menu element. Reported, not fixed (repo change for the
parent to decide).

## 11. What is still NOT verified (after run 3)

- Whether a fight starts and both fighters bind in a FULL checkout (models
  present) — the gate should proceed, but that is inference from source, not
  a live verification. Needs a checkout with `assets/characters/` + GLBs, or
  CI.
- Whether the v1 ENTRANCE brick's `play()` works in a real match start.
- The load-failure dialog's appearance (not screenshotted — harness gap).
- The late-brick streaming behaviour (5–10 min after the loader gate) — run 3c
  ran 568.7 s total and the page went quiet after ~393 s, but no late-brick
  behaviour was specifically observed.
- Boot time on real hardware: 3–6 min to menu here is dominated by this VM
  (1.5 shared CPUs, swiftshader software rendering, "0 FPS POTATO"); a phone
  or a GPU machine would differ.

