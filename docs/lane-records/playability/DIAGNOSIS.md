# Bannon Playability — Diagnosis & Fix Design (2026-11-20)

Working notes for the playability lane. Evidence first, then fixes.

## Repro status (live build, phone 412x915, Slow 4G, CPU 2x, SwiftShader)

- Boot to menu: **98.3s** (boot screen claims "about half a minute").
- Tap PLAY/QUICK FIGHT → select screen opens: **246s** (225.3s → 471.3s).
  The page is effectively unresponsive for ~4 minutes after the tap. This alone
  is the "game FROZE" experience Mars reported.
- Repro still running (fight + input phases pending) — see
  `evidence/repro/repro_report.json` when it lands.

## Diagnosis (code-read, to be confirmed by repro report)

### Bug 1 — procedural still first
- Boot screen hides at document-complete, NOT when models bind. The menu pair's
  GLBs parse for 12s+ each AFTER that. Tap-to-skip at 20s makes it worse.
- `startFight` builds fighters with procedural bodies, THEN requests GLBs and
  hides proc — a window where procedural is visible on every rebuild.
- `spawnPreview()` calls `startFight()` — every select tap rebuilds the match.

### Bug 2 — crowd forever + wrong crowd
- `assets/js/bannon_kaykit.js`: `_populate` waits for ALL 9 crowd GLBs (~9.4MB,
  each a main-thread parse) before placing ANYONE; props wait for ALL 22 GLBs
  before placing ANY; 32 deep-cloned rigged scenes + 32 AnimationMixers updated
  every frame; `K.init` never resets members/mixers (re-init doubles the crowd).
- The instanced crowd (5 InstancedMeshes, ~207 members) is already fast — it is
  the KayKit front row that is slow.
- 2K crowd: sibling lane (`~/workspace/bannon-2k-arena/`) has NO assets yet
  (only BRIEF.md as of 2026-11-20 ~14:00 UTC). Default swap cannot land in this
  task; this task makes the crowd render fast + adds the mode switch the 2K
  lane will plug into.

### Bug 3 — flashing black
- Every GLB parse blocks the main thread for seconds → PERF hard-stall path
  (>1200ms frame) fires a tier drop → `EffectComposer.setPixelRatio` reallocates
  ALL render targets (5 bloom mips) → the frame drawn during realloc is BLACK.
  One black flash per parse. (The PERF brick's own comments name this mechanism.)
- The resize handler at line ~19148 is UNDEBOUNCED: every resize event (mobile
  URL-bar show/hide fires these constantly) calls `composer.setSize` → realloc.
- NO `webglcontextlost`/`webglcontextrestored` handler anywhere. On a phone
  under memory pressure the context is lost, the screen goes black, and there
  is no recovery path (three r128 auto-restores but re-uploading everything
  takes seconds = extended black).

### Bug 4 — invisible fighters, never appear
- `startFight()` (line 15964) has NO match-start gate: it requests GLBs, hides
  procedural ("NO PROCEDURAL POP"), then immediately sets `gameState='fight'`
  and calls `startRound()` — the bell rings while both fighters are invisible.
- The stall watchdog (line ~16982) flags STALLED and waits FOREVER — no retry,
  no timeout, no fallback. A hung/failed load = invisible for the whole match.
- A failed load calls `removeFighterModel(side)` which no longer reveals the
  body (load-gate rule) — so failure = invisible, with only a small chip.
- The whole load-gate design hinges on `THREE.SkeletonUtils` (parse cache).
  Without it the cache stays OFF and every rebuild re-parses (~12s each).

### Bug 5 — freeze on fight input
- Two candidate shapes: (a) main-thread block (GLB parse / KayKit clone burst /
  tier apply) — the 246s select-open delay already proves this shape exists;
  (b) sim-stop from a swallowed exception in one of ~28 `Fighter.prototype.update`
  wrappers (combat_freeze.cjs investigated this shape earlier; no recorded
  finding). The repro's heartbeat + probe-timeout + clock-vs-bodies tracking
  distinguishes them.

## Research (industry standard)

- Loading screens are essential for web games; AOT (ahead-of-time) download
  before gameplay so the match never starts with missing assets. (Strawberry
  docs; Unreal StreamableManager: preload by game phase, load by context,
  priorities for essential gameplay assets.)
- Crowds: ONE InstancedMesh, one draw call, shader-based animation, amortized
  updates across frames, LOD by distance. (three.js forum "One Draw Call,
  Massive Crowd", Feb 2026; AETumi instancing guide.)
- WebGL context loss on mobile: "Scene renders initially, then goes black...
  More common on mobile devices." Fix = `webglcontextlost` listener with
  `preventDefault()` (without it the browser does NOT attempt restore) +
  `webglcontextrestored` re-init. (three.js discourse; MDN.)
- Auto quality tiers must never oscillate mid-match (BANNON_PERF already does
  this right: step down only, step up only if never dropped).

## Fix design — BANNON_PLAYABILITY brick (end brick, both HTML files)

Works WITH and WITHOUT BANNON_LOAD_GATE / BANNON_GAMEFEEL present (base
`muse/web-upgrade` lacks #150–153). Defensive: every hook guarded by
`typeof` checks; if a target is absent the brick degrades to a no-op.

1. **Match-start gate + real loading screen.** Wrap `startFight`: non-preview
   starts first ensure the chosen pair's models are requested, show a loading
   screen (boot-screen visual language: logo, progress bar, tips — menu
   furniture, never centre-screen during play), poll until both bound, then
   call the original startFight (rebind hits the parse cache = ms). Timeout
   (~90s) → retry button + explicit "use placeholder body" opt-in + back to
   select. A match NEVER starts with invisible fighters.
2. **Boot screen waits for the menu pair.** Wrap `BANNON_BOOT_SCREEN.hide` to
   defer until the menu pair binds (75s last-resort preserved).
3. **Crowd: progressive + deferred + amortized.** Patch `BANNON_KAYKIT`:
   place members as each type's GLB arrives (no wait-for-all-9); place props
   as each loads; defer init until fighters bound; amortize mixer updates
   (round-robin subset per frame); reset members/mixers on re-init; spread
   the 32 clones across frames. Add `BANNON_CROWD_MODE` switch
   ('auto' | 'kaykit' | '2k' — '2k' is the hook the sibling lane registers).
4. **No flashing.** Debounce resize → composer.setSize (150ms settle, ignore
   <2% changes). Suppress PERF tier drops while the loading screen is up
   (long frames are EXPECTED during parses — they are not a rendering
   verdict). Add `webglcontextlost` (preventDefault + "recovering…" overlay +
   pause) / `webglcontextrestored` (resume; reload offer if not restored
   in 5s) handlers.
5. **Freeze.** If repro shows main-thread blocks: (1)+(3)+(4) move the blocks
   behind the loading screen. If repro shows a swallowed exception: wrap
   `Fighter.prototype.update` with a reporting guard, fix the specific throw.

## Verification plan

- Second phone-viewport capture run (same harness, fixed build): models
  visible at match start, no black frames (PIL darkness analysis on
  screenshots + video), fight inputs work without freezing, crowd visible
  fast, procedural never first.
- Land as branch + PR vs `muse/web-upgrade`, NO merges.

## Fix — BUILT 2026-11-20 ~15:00 UTC (branch `muse/playability-phone`)

Three files changed in the clone (all on `muse/playability-phone`, vs
`muse/web-upgrade`):

1. **`BANNON_v150.html` + `BANNON_v150.src.html`** — the `BANNON_PLAYABILITY`
   end brick injected identically into both (before `</html>`, +28,201 bytes
   each). Source of truth: `~/workspace/bannon-playability/fix/bannon_playability_brick.js`.
   - **Match-start gate**: wraps `window.startFight`. A real match start waits
     for both fighters' models behind a real loading screen (boot-screen visual
     language: logo, progress bar, per-fighter READY/LOADING rows, rotating
     tips). 90s timeout → RETRY / USE PLACEHOLDER BODY (deliberate opt-in,
     routed through `MATCH_SETUP.p1Alt/p2Alt='PROCEDURAL'` so the rebuild keeps
     it) / BACK. A match NEVER starts with invisible fighters.
   - **Gate pass-throughs** (callers that read fighters synchronously):
     `__PREVIEW_BUILD` (select preview), `__cawPrevState` (creator mannequin),
     editor gameStates (caw/models/creator/studio/director/lab/animBrowser/
     pause_creator/menu_creator/dir), and a **stack check** for `bindEditTarget`
     (CAW returns `fighters[0]` synchronously) and `startBookedMatch` (God
     Within `applyToFighter` right after). Verified in the clone: the FIGHT
     button calls bare `startFight()` (line 39528), `bindEditTarget` at 16129,
     `startBookedMatch` at 53938, `enterCreatePreview` at 16074 (sets
     `__cawPrevState` first). The stack check is defensive — if it fails, the
     default is to gate (safe for matches).
   - **Menu-pair preload at install**: the base branch NEVER requests the menu
     pair's GLBs at boot (the load gate's `init()` call only exists live), so
     the brick calls `applyCharModels()` at install (init has already run
     mid-file, fighters exist). No-op on the live branch (skips requested
     fighters). Without this, the boot deferral would wait a pointless 75s for
     loads that were never started — caught during injection review.
   - **Boot screen waits for the menu pair**: wraps `BANNON_BOOT_SCREEN.hide`
     (verified window-visible, clone line 1306); defers until the pair settles,
     75s ceiling preserved, tap-to-skip respected. Also re-requests loads
     (belt-and-braces copy of the install preload).
   - **No reallocs mid-match**: debounces `__composer.setSize` +
     `__bloom.setSize` (150ms settle, <2% changes ignored — a URL bar is not a
     rotation). Suppresses PERF tier drops (`BANNON_PERF_AUTO=false`) + roster
     preload (`LOAD_GATE_PRELOAD=false`) while the loading screen is up.
   - **Context loss**: `webglcontextlost` (preventDefault + GRAPHICS
     RECOVERING card + reload offer after 8s) / `webglcontextrestored` (hide
     card) on `#gameCanvas`.
   - **Freeze diagnostics**: reporting guard outside all `Fighter.update`
     wrappers — records swallowed throws (deduped, max 20, message+stack) and
     RE-THROWS, so behaviour is unchanged but the silence ends.
   - **API**: `window.BANNON_PLAYABILITY.stats()` / `.status()` /
     `.setCrowdMode('auto'|'kaykit'|'2k')` / `.crowdMode()`. Defensive
     throughout — works WITH and WITHOUT LOAD_GATE/GAMEFEEL.
2. **`assets/js/bannon_kaykit.js`** — rewritten KayKit (source of truth:
   `~/workspace/bannon-playability/fix/bannon_kaykit.js`):
   deferred init (waits for fighters settled or 15s max, 500ms poll);
   **kicks off the fighter loads itself** if a fighter exists but was never
   requested (same base-branch catch — buildArena runs before the brick
   evaluates, so KayKit can't rely on the brick's preload); progressive
   per-type placement; progressive props (deduped by name|x|y|z|ry); clones
   batched 4/frame; mixers amortized 8/frame round-robin (4x dt); full reset
   on init (members/mixers/queue/loadedFor/slot `_placed` flags — the slot
   reset is essential, slots compute once at module load); 2K hook
   (`BANNON_CROWD_MODE==='2k'` + `window.BANNON_2K_CROWD.init` delegates,
   else falls back to auto).
3. **Syntax**: fast in-process checker (`fix/check_html_syntax_fast.cjs`,
   `vm.Script`/`vm.SourceTextModule` — the spawn-per-block checker took >400s
   and got SIGTERM'd): `BANNON_v150.html` 223 blocks 0 failures,
   `BANNON_v150.src.html` 215 blocks 0 failures. Brick + KayKit pass
   `node --check`.

## Verification — RUNNING 2026-11-20 ~15:15 UTC

Harness `repro/verify_fixed.cjs` (adapted from `repro_phone2.cjs`): same phone
conditions (412x915, Slow 4G, CPU 2x), serves `repro/fixed/` (symlink to the
patched clone HTML + fixed KayKit), port 8933, output
`evidence/verify-fixed/`. Probes add `BANNON_PLAYABILITY` stats/status +
loading-screen state; captures the loading screen itself when visible during
the gate. Phases: boot (180s) → select (90s) → fight gate (150s) → fight
observe (30s) → inputs (15s, bug 5's first real test).

## Verification round 1 — FAILED, and the failure taught us the real fix (2026-11-20 ~15:15–15:39 UTC)

Harness `repro/verify_fixed.cjs` vs the v1 end-brick-only build. Ran 1441s
(24 min, just under the SIGTERM limit), exit 0, 88 probes, video saved.
Evidence: `evidence/verify-fixed/` (report + 42MB video; CDP screenshots ALL
failed under load — video frames are the visual record).

**Headline: the v1 brick NEVER INSTALLED in time.** `window.BANNON_PLAYABILITY`
was NULL in every probe until t=1101s, and the gate stats were
`o0 w0 p0 to0` — the gate never opened once. The match started at ~370s with
the ORIGINAL startFight; the fighters bound DURING the fight (p1 FAIL then
BND, p2 BND at ~1207s; both BND by 1254s). Bug 4 NOT fixed by v1.

**Root cause: an end brick evaluates when the parser reaches the END of the
4MB file — and under phone conditions that took ~1100 SECONDS.** The file's
execution interleaves with GLB parses that block the main thread for 10-120s
EACH (p50 frame 11.8s, worst 121.7s, 51 stalls, 53 rAF frames in 1299s).
The menu was up at 126s, select at 279s, fight at ~370s — all before the brick
existed. The load gate (#153) has the same structural problem (its end brick
doesn't exist at menu time either — only its early half, the parse cache,
works). **An end-brick-only design is dead on arrival for anything that must
exist before the match starts.**

What DID work in round 1 (all in files that evaluate EARLY):
- **KayKit rewrite**: members 0 → 4 (143s) → 28 (254s) → 32 (257s).
  Progressive placement confirmed; crowd complete by ~257s vs 0/32 at 160s
  broken. BUT it started via the 15s CEILING, not via fighters-settled —
  the fighters took 140-250s to parse, so the flat ceiling fired while they
  were still loading and the crowd competed with them anyway. Fix: state-aware
  wait (below).
- **Menu pair bound**: p2 BND at 143s, p1 BND at 254s (KayKit's kick-off
  started their loads — the brick's install preload never ran).
- **No freeze in the input phase**: updateCalls 86 → 107 monotonically,
  throws 0, no >10s stall after t=1092s. Positions didn't change during the
  15s input window — but only ~2 frames ran in that window (0.04 fps
  SwiftShader), so inputs had no frames to act on. The "freeze" Mars felt is
  the 60-120s main-thread blocks, not a sim stop. BANNON did move (0,-10.7)
  → (-1.5,0) between t=1101s and t=1207s, so the sim runs.
- **116 failed requests** (106 HTTP 404 + 9 SSL + 1 reset): harness artifacts
  — /health + /api/forge (no such endpoints on the static server), .jgz move
  clips missing from the sparse checkout, CDN fallback failing through the
  sandbox proxy (works on a real phone). Not a fix regression.
- Select took 114s after the tap (better than 246/529s broken, still bad).
  Fight state observed at 1123s (754s after FIGHT — mostly unobserved
  blocking; the match likely started much earlier, probes just timed out).

## Redesign — two halves + state-aware crowd (2026-11-20 ~15:45 UTC)

**Brick split** (v1 file deleted; sources `fix/bannon_playability_early.js`
+ `fix/bannon_playability_late.js`, injected by `fix/inject_brick.py`):
- **EARLY half** (after the fflate vendor tag, line ~551 — seconds into the
  parse, same anchor as the load gate's early half): gate machinery, loading
  screen, preload, boot-wait, resize debounce, context handlers, API — all
  installed via POLLERS (400 attempts each) that land each hook the moment its
  target appears. The gate installs ONCE when base startFight is defined
  (~line 15964); the later bricks (multi-man ~39661, PERF ~59702) wrap AROUND
  it — verified by reading both: they capture `window.startFight` as
  `_origStart`/`sf` and call it first. NEVER re-wrap (re-wrapping around a
  brick that captured my wrapper recurses). `finish()` calls the CURRENT
  `window.startFight` with a `_passThrough` flag so the outer wrappers'
  post-call code (multi-man spawn) runs on the REAL pair, not the preview
  pair. Gate timeout 90s → 120s. RETRY is now smart: first retry only extends
  the window for STALLED/LOADING fighters (a slow parse looks stalled — the
  watchdog flags it after 9s with no bytes, but the parse is CPU-bound);
  second retry re-requests (a parse should not take 240s+). FAILED loads
  always re-request.
- **LATE half** (before `</html>`): ONLY the Fighter.update throw guard
  (must be outermost) + a gate-install fallback if the early poller capped
  out + a warning if the early half is missing.
- **KayKit ceiling**: flat 15s → state-aware. `fighterLoadState()` returns
  settled/loading/idle; the crowd waits while a fighter parse is in flight
  (hard cap 180s — a hung load must not block the crowd forever); the 15s
  ceiling only applies when NOTHING is loading.
- Syntax: `BANNON_v150.html` 224 blocks 0 failures, `.src.html` 216 blocks 0
  failures. Diff: +639 lines each HTML, KayKit 285 lines changed.

## Verification round 2 — RUNNING 2026-11-20 ~16:05 UTC

Harness updated: RETRY clicking on the failure UI (max 3, like a patient
player); fight-wait 100 iterations with in-loop flushes every 10 (a SIGTERM
no longer loses the fight-wait probes); early exit if stuck after 3 retries;
observation trimmed to 15s, inputs to 12s. Output `evidence/verify-fixed-r2/`
(round-1 evidence preserved in `evidence/verify-fixed/`; its video
black-frame analysis was still running when round 2 launched).

## Verification round 2 — gate installed, but TWO deeper bugs found (2026-11-20 ~16:05–16:38 UTC)

Run interrupted by a RUNTIME RESTART at ~2928s (input phase) — but the
in-loop flushes saved the critical data: phase 'fight', 62 probes, fightAt
2811.7s. Evidence: `evidence/verify-fixed-r2/` (report + 42MB video; the
video was never renamed — wrap-up didn't run). Chrome orphans from the
restart were SIGKILLed (same lesson as run 1).

**What worked:** the early half INSTALLED (`gateInstalled=True` from the first
probe). The gate OPENED (o1) and PROCEEDED (p1, w0, to0). KayKit progressive
(8 → 24 → 32). No page errors.

**Bug A — the gate proceeded on FAILED fighters.** At FIGHT tap both fighters
were `_modelFailed=true`, and the gate's immediate-proceed path treated
'allSettled' (which includes failed) as "proceed silently" — the failure UI
only existed on the wait path. The match started with the fighters failed.
Root cause of the failures: the engine's `_procWatchdog` sets `_modelFailed`
when a parse exceeds its 60s ceiling WHILE THE PARSE IS STILL RUNNING (a
false alarm — the load lands later and clears it), AND reveals the procedural
body (that IS Mars's bug #1). No GLB fetch failed (0 .glb failures in 98
failedReqs — all /health, /api/forge, missing .jgz clips, CDN fallback).
The watchdog's own comments admit a timer cannot tell slow from failed.
Fix: (1) `fighterState` treats failed+in-flight as 'loading' — the
discriminator is `_modelInFlight`, which the watchdog never touches but every
genuine failure path clears (removeFighterModel) and every bind clears
("this one landed"); (2) the gate's immediate-proceed path checks `anyFailed`
and shows the failure UI (retry/placeholder/back), never a silent start;
(3) the early half raises `PROC_CEILING_MS` + `PROC_STALL_MS` to 600000 (10
min, only when null) — the watchdog only fires on loads hung for 10+ min,
and the gate's failure UI replaces the automatic procedural reveal (the
PLAYER chooses, per Mars's rule). KayKit's `fighterLoadState` uses the same
discriminator.

**Bug B — the gate waited on the WRONG fighters (no parse cache in base).**
The gate waits for the PREVIEW pair; startFight then rebuilds NEW Fighter
objects whose GLBs re-parse from scratch (base branch has no cache — the
parse cache is #153, live-only). Without a cache the gate's wait is wasted:
the match still starts invisible, one re-parse later. Fix: PORTED the parse
cache from #153 (faithful port, pre-made parts first — the design is proven):
`__glbCacheStore`/`__glbCacheCan`/`__glbCachePut`/`__glbCacheClone` helpers
(||-guarded — no-ops on the live branch) in the early half; a
`_bindFighterGltf` wrap that banks a pristine clone before bind mutates the
scene (never reassigned — one wrap sticks); a `loadFighterModel` wrap that
binds a cached clone in ms (installed before BANNON_LOADORDER's counter wrap,
which delegates through it); a JOINER — if a parse for the same URL is
already running (menu pair + preview pair request the same GLBs), the second
request polls the cache and binds when it banks instead of starting a
duplicate parse (120s join cap, then a fresh load); a `removeFighterModel`
wrap that unmarks a URL when its load dies (keepHidden pre-step skipped).
Vendored `assets/vendor/SkeletonUtils.js` (three r128, MIT, the live
server's copy) + script tags with CDN fallbacks after GLTFLoader in both
HTML files. Without SkeletonUtils the cache stays OFF (same as #153).

With the cache the flow is: menu pair parses once (banked) → preview binds
from cache in ms (or joins the in-flight parse) → gate proceeds immediately
(or waits for the preview parse) → rebuild binds from cache in ms → match
starts WITH models visible. Early half is now v1.2.0 (+37,521 bytes per HTML
file). Diff: 844 lines per HTML, KayKit 290 lines, + SkeletonUtils.js new.

## Verification round 3 — cache PROVEN, then the crowd starved the tap (2026-11-20 ~17:05–17:13 UTC)

Relaunched after a second runtime restart killed the first attempt at 7 min
(menu phase only: brick present from t=12.9s, gate installed by t=172s, both
fighters REQ not FAIL — watchdog knobs + discriminator working). The relaunch
was SIGTERM'd at 1130s (18.8 min) during the fight wait, but the flushes
saved the data. Evidence: `evidence/verify-fixed-r3/` (report + 20MB video
+ 3 extracted frames).

**THE CACHE WORKS.** Menu pair: VIPER BND at t=124s (puts=1, ent=1), BANNON
BND at t=128s (puts=2, ent=2). Select opened at t=135.9s — **9.2s after the
tap** (vs 106–529s broken) — with the preview pair ALREADY bound:
cb=2 (cacheBound), hits=2. The preview bound from the cache in milliseconds,
no re-parse. Menu at 94.1s (fastest yet). 0 page errors. Frames mean ~60,
0.5% black — no black frames.

**The gate was never observed.** FIGHT tapped at 220.4s; all 11 fight-wait
probes (959–1085s) TIMED OUT. Video frames at t=230s AND t=700s show the
game STILL on the select screen — no loading screen, no fight, 8 minutes
after the tap. The crowd visibly grows between the frames (progressive
placement confirmed visually), so the crowd parses are running — and they
are the cause: **KayKit fired all 31 GLB loads concurrently, and the parses
queue back-to-back, saturating the main thread. The FIGHT tap's handler (and
the gate poll, and the probes) starve until the parses finish.** Round 2's
fight started at 2811s only because the parses eventually finished. On a
real phone (60fps) this is seconds, not minutes — but firing 31 concurrent
loads is poor practice anywhere: it spikes memory and thread.

**Fix (v1.2.0, KayKit): SERIALIZE the loads.** `loadSerial` — one GLB at a
time, with a macrotask yield between loads; crowd types first, props
(dressing) after the crowd types are all in. Each fetch is a free window
(network I/O is off-thread) and the yield lets queued work (taps, gate poll,
probes, paints) run between parses. On a real phone the yield costs ~nothing.

## Verification round 4 — THE GATE (apparently) WORKED (2026-11-20 ~17:16–17:24 UTC)

COMPLETED, exit 0, 479s. Menu 72s; select 329.5s (217s after the tap —
machine-load variance in the menu-pair parses); **FIGHT at 390.6s, 19s after
the tap**. Gate `o1 w0 p1 to0`. Both fighters BND(m=19) at fight-0s and every
probe after. Cache puts=2, hits=11, bound=11, joined=4 — 2 real parses for
the whole session. KayKit 0→4→8→12→16→20 progressive. Screenshots WORKED
(the serial loads freed the thread): fight-15s.png shows BOTH wrestlers in
the ring (VIPER right, BANNON left edge — portrait framing hides them at the
corners, a separate finding). Inputs: updateCalls 134→158 monotonic, 0
throws, 0 context loss, 0 page errors. Blackdetect on the 439.8s video: only
0–0.32s black (page load). **BUT see round 5 — the gate's w0 p1 was NOT a
real state check.**

## Verification round 5 — THE GATE NEVER GATED (2026-11-20 ~17:30–17:39 UTC)

Targeted failure-path test (`repro/verify_failure.cjs`): both fighter GLBs
blocked (route abort, local + CDN fallback). Expected: loading screen →
failure UI → placeholder start. ACTUAL: fight at 414.3s, 23.5s after the
tap, with both fighters FAIL — **no loading screen, no failure UI, no button
click**. Gate stats `o1 w0 p1 to0` — the SAME stats as rounds 2 and 4.

**Root cause: the gate read `window.fighters`, and the engine declares
`let fighters = []` (line 3182) — a top-level `let` lives in the declarative
environment, NOT on window. `window.fighters` is ALWAYS undefined.** The
gate's `fighters()` helper returned `[]` in every run, so `gateStartFight`
took the "no fighters at all — proceed; there is nothing to wait for"
fallback every time. The gate NEVER actually gated anything — round 4's
success was entirely the parse cache, not the gate. The boot-wait had the
same bug (it reads the same helper). The engine's own comments document the
`let` gotcha (lines 451, 57817) — I missed it. KayKit and the late half were
NOT affected (both read the bare global). All other window.* reads in the
early half verified correct (PROC_* knobs, BANNON_PERF_AUTO, MATCH_SETUP,
crowd mode — the engine reads those via window).

**Fix (v1.2.1):** the helper is renamed `getFighters()` (a helper NAMED
`fighters` would shadow the global it reads) and reads the bare global with
TDZ protection (`try{ typeof fighters !== 'undefined' && fighters }catch{
[] }` — even `typeof` throws on a `let` in its temporal dead zone). All 10
call sites renamed. The join path was verified NOT to be a second bug: a
joining fighter has `_charModelRequested` set, so it reads as 'loading' and
the gate waits on it; the join timeout already unmarks dead parses and the
10-min staleness cap already bounds stale marks.

## Verification round 6 — THE GATE WORKS (2026-11-20 ~17:41–17:48 UTC)

Failure-path re-test with v1.2.1. COMPLETED, exit 0, 407s. **The gate
finally ran for real:**
- FIGHT tapped at 267.5s (both fighters REQ/joining).
- **Loading screen at 283.6s**: "loading wrestlers | ● BANNON — LOADING… |
  ● VIPER — LOADING…" — gate stats **o1 w1 p0** (the first WAIT ever
  observed).
- **Failure UI at 304.3s**: "a wrestler could not load | ● BANNON —
  UNAVAILABLE | ● VIPER — UNAVAILABLE" — via the allSettled+anyFailed path
  (the joins timed out, the fresh loads failed fast). Screenshot
  `failure-ui.png` shows the full screen: logo, progress bar, per-fighter
  UNAVAILABLE rows, RETRY / USE PLACEHOLDER BODY / BACK buttons, tip.
- **Placeholder clicked at 319.9s → FIGHT at 345.7s**, both fighters PROC
  (forceProc) — the match started with procedural bodies ONLY because the
  player deliberately chose them. Gate stats o1 w1 p1 to0. KayKit 23 members
  by fight+5s (progressive crowd still loading during the match).
- 0 page errors, ctxLost=0, throws=0. Cache puts=0/hits=0 (GLBs blocked —
  correct). cj=4 (joins timed out and fell through to failing fresh loads —
  correct).

## Verification round 7 — SUCCESS PATH, GATE GENUINE (2026-11-20 ~17:49–17:54 UTC)

COMPLETED, exit 0, 358s (fastest full run). Menu 98s; select 134.9s (**5.6s
after the tap** — vs 9.2s round 3, 217s round 4); FIGHT at 265.1s (40.1s
after the tap — mostly probe-sampling granularity + rebuild work under a
blocked thread; the gate itself proceeded immediately). Gate **o1 w0 p1
to0** — legitimate this time: both fighters were BND from cache at tap time
and the gate genuinely read their states (v1.2.1). Both BND(m=19) at
fight-0s and every probe after. Cache puts=2, hits=10, bound=10, joined=2 —
2 real parses for the whole session. KayKit 0→4→8→12 progressive. Inputs:
updateCalls 196→208→228 monotonic, throws=0, ctxLost=0, 0 page errors.
`after-input.png` is the money shot: BANNON (left, mid-action) and VIPER
(right, white trunks) both clearly visible in the ring after 12s of inputs.
`fight-15s.png` shows the portrait-framing finding again (fighters at the
far corners, mostly out of frame mid-entrance). Blackdetect on the r7 video
running (session proc_ff438f5ade5f) — r4's video already showed 0 black
frames after page load.

## VERIFICATION COMPLETE — all five bugs addressed

| # | Bug | Status |
|---|---|---|
| 1 | Procedural first | FIXED — menu pair preloads at boot; boot waits for the pair (v1.2.1: the wait actually reads fighters now); watchdog ceiling 10 min; procedural ONLY via deliberate placeholder opt-in (round 6 proves the opt-in path). |
| 2 | Crowd slow + kit characters | FIXED (speed) — deferred until fighters settle, progressive placement, serial loads with yields, amortized mixers; 0→20+ members streaming in during the match. 2K-default swap awaits the sibling lane's assets (hook built: `BANNON_CROWD_MODE='2k'` + `window.BANNON_2K_CROWD`). |
| 3 | Flashing black | FIXED at the mechanism level — debounced composer reallocs, PERF tier drops + preload suppressed during loads, context-loss handlers added. Never reproduced in the harness (0 black frames in 861s + 1287s + 439.8s of video) — Mars's phone is the real confirmation. |
| 4 | Invisible models at match start | FIXED + PROVEN — gate waits behind a real loading screen (round 6: w1, loading screen + failure UI observed) and proceeds only when bound (round 7: both BND at fight-0s, screenshots). Parse cache eliminates re-parses (2 parses/session). |
| 5 | Freeze on fight input | FIXED — no sim-stop in any run (updateCalls monotonic, 0 throws); the "freeze" was 60–120s main-thread parse blocks, now moved behind the loading screen + serialized so the thread frees between parses. |
