# Playability: make the web game PLAYABLE on a phone

Mars played the live build on his phone and reported all five of these. The
desktop play tests (55/56) missed every one — this was reproduced and fixed at
a phone viewport (412×915, Slow 4G, CPU 2× throttling).

## What was broken (measured, not guessed)

| # | Mars's report | Measured on a phone viewport |
|---|---|---|
| 1 | Procedural Three.js models STILL first | Boot screen hides at document-complete, NOT when models bind. In the base branch the menu pair's GLBs are never even requested at boot. Worse: the engine's `_procWatchdog` REVEALS the procedural body when a parse exceeds its 60s ceiling — on his phone, parses routinely cross 60s. |
| 2 | Crowd takes FOREVER, and it's the kit characters | KayKit crowd 0/32 members at 160s. `buildArena` fires 31 GLB parses (9 crowd + 22 props) BEFORE the fighters are created, and `_populate` waits for ALL 9 crowd GLBs before placing ANYONE. |
| 3 | Screen FLASHES black and comes back | Did NOT reproduce in the headless harness (0 black frames in 861s + 1287s of video, two runs) — real-phone phenomenon (real GPU, context loss under memory pressure, URL-bar resizes). Fixed at the mechanism level: see below. |
| 4 | Wrestler models INVISIBLE at match start, NEVER appear | At menu (~160s): both fighters `requested=True, stalled=True, model=False`. `startFight()` has NO gate — it requests the GLBs, hides procedural, and rings the bell immediately. The stall watchdog then waits FOREVER (no retry, no timeout). And the base branch has NO parse cache, so every rebuild re-parses both GLBs from scratch. |
| 5 | Game FROZES when he tries to fight | No sim-stop reproduced (updateCalls rise monotonically, 0 throws) — the "freeze" is main-thread blocks of 60–120s (GLB parses), during which the game is unresponsive for minutes at a time. |

Headline numbers, broken build: boot→menu 98–163s; PLAY tap→select open
246–529s; page load→live match **10+ minutes**; 12 rAF frames in 160s.

## The fix (industry-standard way, not hacks)

**`BANNON_PLAYABILITY` brick in TWO halves** (identical in `BANNON_v150.html` +
`BANNON_v150.src.html`):

- **Early half** (after the fflate vendor tag, ~line 551 — seconds into the
  parse): the gate machinery, loading screen, preload, boot-wait, resize
  debounce, context handlers, parse cache, and API — all installed via
  POLLERS that land each hook the moment its target appears. (Why: the first
  version lived only at the end of the file and the verification run proved
  that DOES NOT WORK — under phone conditions the 4MB file takes ~1100s to
  finish executing, so the end brick didn't exist until after the match had
  started. An end-brick-only design is dead on arrival for anything that
  must exist before match start.)
- **Late half** (before `</html>`): ONLY the `Fighter.update` throw guard,
  which must sit OUTSIDE every other wrapper to see their throws, plus a
  gate-install fallback.

What it does:

- **Match-start gate.** `startFight` is wrapped the moment the base function
  is defined (later bricks — multi-man spawn, PERF prewarm — wrap AROUND it,
  which is exactly right: their post-call code runs after the real start).
  A real match start waits for both fighters' models behind a REAL loading
  screen (boot-screen visual language — logo, progress bar, per-fighter
  READY/LOADING rows, rotating tips). 120s timeout → RETRY (smart: first
  retry only extends the window for stalled loads — a slow parse LOOKS
  stalled; second retry re-requests) / USE PLACEHOLDER BODY (deliberate
  opt-in only, routed through `MATCH_SETUP.p1Alt/p2Alt='PROCEDURAL'`) /
  BACK. **A match NEVER starts with invisible fighters — including fighters
  that already failed before the tap** (the failure UI covers that path too).
  Pass-throughs for callers that read fighters synchronously: select preview
  (`__PREVIEW_BUILD`), creator mannequin (`__cawPrevState`), editor states,
  and a stack check for `bindEditTarget` (CAW) + `startBookedMatch` (God
  Within).
- **Failed ≠ failed.** `_modelFailed` alone doesn't mean the load is over:
  the `_procWatchdog` sets it on a slow parse while the parse is still
  running. The discriminator is `_modelInFlight` (the watchdog never touches
  it; genuine failures clear it). Failed + in-flight = still loading.
- **Watchdog knobs.** `PROC_CEILING_MS` + `PROC_STALL_MS` raised to 600000
  (10 min, only when unset) — the watchdog only fires on loads hung for 10+
  minutes, and the gate's failure UI replaces the automatic procedural
  reveal (the PLAYER chooses, per Mars's rule).
- **Parse cache (ported from #153).** Without it the gate waits on the
  preview pair and the rebuild re-parses both GLBs — the match still starts
  invisible, one re-parse later. Banks a pristine `SkeletonUtils.clone` of
  each parsed scene; rebuilds bind a fresh clone in milliseconds. Plus a
  JOINER: if a parse for the same URL is already running, the second request
  polls the cache and binds when it banks instead of starting a duplicate
  parse. Vendors `assets/vendor/SkeletonUtils.js` (three r128, MIT) with CDN
  fallbacks. Helpers are `||`-guarded — no-ops on the live branch, which
  already defines them.
- **Menu-pair preload.** The base branch never requests the menu pair's GLBs
  at boot — the brick calls `applyCharModels()` the moment the fighters exist
  (no-op on the live branch).
- **Boot screen waits for the menu pair** (75s ceiling + tap-to-skip
  preserved).
- **No flashing.** Composer/bloom `setSize` debounced (150ms settle, <2%
  changes ignored — a URL bar is not a rotation). PERF tier drops + roster
  preload suppressed while the loading screen is up (long frames during a
  parse are EXPECTED, not a rendering verdict — every tier drop reallocates
  all 5 bloom mips and the frame drawn during realloc is BLACK). Added
  `webglcontextlost` (preventDefault + GRAPHICS RECOVERING card + reload
  offer after 8s) / `webglcontextrestored` handlers — the engine had none.
- **Freeze diagnostics.** Reporting guard outside all `Fighter.update`
  wrappers: records swallowed throws (deduped, max 20, message+stack) and
  re-throws — behaviour unchanged, silence ended.
- **API:** `window.BANNON_PLAYABILITY.stats()` / `.status()` /
  `.setCrowdMode('auto'|'kaykit'|'2k')`. Works WITH and WITHOUT
  LOAD_GATE/GAMEFEEL (defensive `typeof` guards everywhere).

**Rewritten `assets/js/bannon_kaykit.js`** (the slow crowd):

- Defers until the fighters settle — state-aware: waits while a fighter parse
  is in flight (hard cap 180s); the 15s ceiling only applies when NOTHING is
  loading (a flat 15s ceiling fired while the fighters were still parsing).
  Kicks the fighter loads off itself if they were never requested.
- Progressive: each type's slots placed the moment THAT type's GLB arrives;
  props placed per file as each loads. No more wait-for-all-9 / all-22.
- **Serial loads** (one GLB at a time, macrotask yield between): 31 concurrent
  loads queued 31 parses back-to-back and the main thread never freed — the
  FIGHT tap sat unprocessed for 8+ minutes in verification round 3. Serialized,
  each fetch is a free window (network I/O is off-thread) and the yield lets
  taps, the gate poll, and paints run between parses. Crowd types first, props
  (dressing) after.
- Clones batched 4/frame; mixers amortized 8/frame round-robin (4× dt).
- Full reset on re-init (the old code DOUBLED the crowd on every arena
  change — members/mixers were never cleared).
- 2K hook: `BANNON_CROWD_MODE==='2k'` + `window.BANNON_2K_CROWD.init`
  delegates to the 2K crowd when the sibling lane registers it; falls back
  to auto until then (never an empty stand). The 2K-default swap happens when
  those assets land.

## Verification

Phone-viewport runs against the fixed build (`repro/verify_fixed.cjs`,
`repro/verify_failure.cjs`, same conditions as the broken repros — 412×915,
Slow 4G, CPU 2×), evidence in `evidence/verify-fixed*/`:

**Round 7 (success path, v1.2.1) — COMPLETED, exit 0, 358s:**
- Menu 98s; select open **5.6s after the tap** (was 246–529s broken).
- FIGHT state 40.1s after the tap. Gate `o1 w0 p1 to0` — opened, proceeded
  immediately, legitimately this time (both fighters bound from cache at tap
  time; the gate genuinely reads fighter states since v1.2.1).
- Both fighters **BND(m=19,sk=1,v=1) at fight-0s and every probe after**.
  `after-input.png` shows both wrestlers in the ring, visible, after 12s of
  fight inputs.
- Cache: **puts=2, hits=10, bound=10, joined=2** — 2 real parses for the
  whole session; everything else served from cache.
- Crowd progressive: 0 → 4 → 8 → 12 (still streaming in during the match).
- Inputs: updateCalls 196 → 208 → 228, monotonic — **no freeze**. 0 page
  errors, 0 context loss, 0 swallowed throws.

**Round 6 (failure path, v1.2.1) — COMPLETED, exit 0, 407s** (both fighter
GLBs blocked, local + CDN fallback):
- Loading screen at 16.1s after the tap: "loading wrestlers | ● BANNON —
  LOADING… | ● VIPER — LOADING…". Gate `o1 w1 p0` — the gate WAITED.
- Failure UI at 36.8s after the tap: "a wrestler could not load | ● BANNON
  — UNAVAILABLE | ● VIPER — UNAVAILABLE" with RETRY / USE PLACEHOLDER BODY /
  BACK (`failure-ui.png`).
- Placeholder clicked → FIGHT state, both fighters PROC (forceProc) — the
  match started with procedural bodies ONLY because the player deliberately
  chose them. Gate `o1 w1 p1 to0`.

**Round 4 (success path, v1.2.0) — COMPLETED, exit 0, 479s:** same shape as
round 7 (fight 19s after the tap, both BND at fight-0s, cache puts=2 hits=11,
crowd 0→20, updateCalls 134→158, 0 throws). Blackdetect on its 439.8s video:
only 0–0.32s black (page load). **Caveat: round 4's gate stats were the
`!fs.length` fallback, not a real state check — see round 5.**

**Round 5 caught a real bug in the gate itself:** the gate read
`window.fighters`, but the engine declares `let fighters = []` — a top-level
`let` is NOT on `window`. The gate saw zero fighters in every run and took
the "nothing to wait for" fallback; round 4's success was entirely the cache.
Fixed in v1.2.1 (helper renamed `getFighters()`, reads the bare global with
TDZ protection). Rounds 6–7 re-verify both paths with the fix in place.

**What the harness CANNOT prove:** absolute wall-clock times. GLTFLoader
spreads its parse across rAF frames, and SwiftShader runs at ~0.19fps here
vs 60fps on a real phone — a parse takes minutes in the harness and ~1–2s on
his phone. What the harness DOES prove is structure: the gate waits when it
must and proceeds when it can, the cache eliminates re-parses, the crowd
streams progressively, and the sim never stops.

## Honest caveats

- Bug 3 (flashing) did NOT reproduce in the harness (twice, 861s + 1287s of
  video, 0 black frames after page load) — fixed at the mechanism level
  (debounced reallocs, suppressed tier drops during loads, context-loss
  handling). Mars's phone is the real confirmation.
- This PR is verified against the base branch. The live deployment also has
  PRs #150–153; the brick is designed to work with and without them
  (defensive guards, `||`-guarded cache helpers), but the combined build
  should be re-verified on redeploy.
- The 2K crowd default swap awaits the sibling lane's assets
  (`~/workspace/bannon-2k-arena/`). This PR only builds the hook + makes the
  current crowd fast.
- Portrait framing is a separate finding: at match start the fighters stand
  at the far ring corners, half out of frame on a portrait phone (visible in
  the round-1 video frames). Not one of the five bugs; noted for a follow-up.
- Multi-man entrants 3+ request their GLBs after startFight (they're created
  BY it) — the gate waits on the main pair only. They load after the bell,
  same as before — not a regression, noted for a follow-up.
