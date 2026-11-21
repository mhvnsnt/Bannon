# Web-upgrade — LOAD ORDER lane (workstream: load order + loading speed + procedural opt-in)

Status: IMPLEMENTATION COMPLETE — verified, committed on `muse/web-upgrade-loadorder`.
Branch: `muse/web-upgrade-loadorder` (off `muse/web-upgrade` @ `bcda83c`, the
integration-branch head). Base for the PR: `muse/web-upgrade`. NO MERGES — Mars reviews first.
Owner of this file: LOAD ORDER lane. Coordinator consolidates into `docs/HANDOFF_CURRENT_WORK.md`.

## What this lane did

Made the real GLB models load FAST and made the procedural Three.js body
opt-in only — it never appears first, never appears while loading, never
appears on a stall or a failure. Mars's words (2026-11-19 ~20:04): real GLB
models exist for ALL the original cast — the problem is LOAD ORDER + RENDER
TIMING + SPEED, not missing models. He never wants to SEE a procedural model
unless he DELIBERATELY chooses it.

The hierarchy system (models lane: `src/data/model_sources.json` +
`CHAR_MODEL_DEFAULTS` + `MODEL_LIBRARY` + `BANNON_MODEL_SOURCES`) already
makes the best available model the default. This lane owns the LOAD PATH only.

### The leaks found (measured, not guessed)

The engine already had a `setProcVisible` gate and a progress-based stall
watchdog — and Mars still saw procedural bodies first. The baseline harness
run (2026-11-20, tag `before`) reproduced it: at the first select sample both
fighters were unbound with 54 + 40 procedural segments visible AND the smooth
skin visible, `_modelFailed=true` (the watchdog had fired during the slow
parse). The leaks, in the order they bite:

1. **`init()` never asked for the menu pair's GLBs.** The boot built BANNON +
   VIPER as idle menu-backdrop fighters and never called `applyCharModels` —
   the first thing on screen at boot was two procedural mannequins, and the
   select screen's first GLB request only started when the player opened it.
2. **`BBODY.sync()` re-showed the smooth skin (`_bmesh`) every frame while a
   GLB loaded.** `setProcVisible` only ever hid the segmented `seg` meshes;
   the continuous body (default ON, `window.SMOOTH_BODY`) is a separate mesh
   the gate never touched. This is the procedural body Mars was actually
   seeing during loads.
3. **The stall watchdog revealed the procedural body on slow PARSES.** A slow
   parse looks exactly like a stall (no progress events while parsing), so
   the 9s-no-bytes / 60s-ceiling reveal fired on healthy loads — and
   `_modelFailed` stayed `true` even after the model bound (the bind clears
   the watchdog interval but never cleared the flag).
4. **A load failure revealed the procedural body** (`removeFighterModel`
   without `keepHidden` set `_modelFailed` and showed the tube).
5. **`restore()` (gore-layer undo) wrote `seg.visible=true` directly**,
   bypassing `setProcVisible` entirely — a heal/new match flashed the tube
   back onto a fighter whose GLB was loading or bound.
6. **The resume path asked only for per-side chosen models**
   (`restoreActiveFightState` called `applyChosenModels` but never
   `applyCharModels`) — a resumed BANNON came back procedural.
7. **Tag partners/rivals spawned procedural** — nothing ever asked for their
   GLB (run-ins and multi-man entrants already called `requestCharModel`; the
   tag spawn didn't).
8. **Every rebuild re-parsed every GLB.** `GLTFLoader.parse` is the slow part
   (~12s at phone frame rates; the fetch is under a second on local files),
   and there was no cache: preview -> match re-parsed the same files.
   Portraits (`pumpGLB`) parsed them a second time too, on their own loader.
9. **Nothing told the player a model was coming** — fighters were just
   invisible while loading, with no loading state anywhere.

### Engine edits (generated — `tools/loadorder/gen_load_gate.py`)

All edits are applied identically to both HTML files by the generator, which
is idempotent (re-running reports "already applied"; the brick refreshes when
`load_gate_brick.js` changes, the early half when `load_gate_early.js`
changes). Verified: the sorted diff of the two files is identical, +459 lines
each.

- **S1 `setProcVisible`** — the one rule, tightened: once a GLB is requested,
  the procedural body stays hidden. A failed load no longer unblocks it.
  (`window.PROC_FLASH=true` still restores the old behaviour for bisecting.)
- **S2 `removeFighterModel`** — failure records `_modelFailed` (diagnostic;
  the models harness fails a case on it) but never reveals the body. Only a
  deliberate `_forceProc` earns it back.
- **S3 stall watchdog** — flags `_modelStalled` for the loading indicator and
  keeps waiting. Never reveals, never sets `_modelFailed`. The bind clears
  `_modelStalled` (and the watchdog's bind branch now clears both flags).
- **S4 `BBODY.sync`** — a requested-but-unbound GLB hides the smooth skin too
  (and skips building it while loading).
- **S5 `applyModelChoice`** — picking Built-in body in the model lab sets
  `_forceProc` (deliberate); picking a GLB clears it. Status text now reads
  "Procedural (legacy) — chosen."
- **S6 `init()`** — the menu pair (BANNON + VIPER) request their GLBs at boot.
  This IS the boot preload: by the time the select screen opens, the pair is
  parsed and cached, and the preview binds from the cache in milliseconds.
- **S7 `restoreActiveFightState`** — character models first, as in `startFight`.
- **S8 `restore()`** — routes through `setProcVisible` (with a gated direct
  fallback if the function is somehow unavailable).
- **S9 tag spawn** — `requestCharModel(f)` after the push (archetype fallback
  gives a real base body for a generic PARTNER/RIVAL name).
- **S10 labels** — 'Retro (Procedural)' -> 'Procedural (legacy)' in both
  attire lists; the gallery's Built-in card likewise.
- **S11 parse cache hooks** — `loadFighterModel` binds a fresh
  `SkeletonUtils.clone` from the cache when the URL was parsed before
  (same stale-load guard, same sculpt — indistinguishable from a fresh bind,
  just fast); `_bindFighterGltf` banks a pristine clone BEFORE bind mutates
  the scene, so stale binds still bank and rapid select taps are cheap.
- **S12 `SkeletonUtils` vendored** — `assets/vendor/SkeletonUtils.js`
  (three r128, MIT, unmodified below a source header) + script tag with CDN
  fallbacks mirroring GLTFLoader. Without it the cache stays off and loads
  behave exactly as before (a plain `Object3D.clone` would share ONE skeleton
  between two live fighters — their poses would fight).
- **S13 `BANNON_LOAD_GATE` brick** (end of file, before `</html>`, source in
  `tools/loadorder/load_gate_brick.js`) — in TWO halves, because the cache
  helpers must exist BEFORE `init()` runs mid-file:
  - Early half (`tools/loadorder/load_gate_early.js`, a `<script>` block right
    after the vendor scripts, before the FBXLoader comment): the shared
    `window.__MODEL_TIMING` log, the `window.__glbCacheStore`, and
    `window.__glbCachePut` / `__glbCacheClone` / `__glbCacheCan`. Found by
    measurement, not foresight: the first after-run showed the menu pair
    bound at boot but the cache EMPTY (`cachePuts: 0, requests: 0`) — the
    boot parses completed before the end brick evaluated, so nothing was
    banked and the select screen would have re-parsed cold. The early half
    fixes that: the boot parses bank, the select binds from the cache.
  - End brick: timing wrappers on `loadFighterModel` / `_bindFighterGltf`
    (recording into the shared `window.__MODEL_TIMING`, stamping
    `f.model.userData.isGLB = true` — the isGLB flag the engine never had),
    the loading indicator, the background roster preload, and the
    `window.BANNON_LOAD_GATE` API (see below).
  - Parse cache (`window.__glbCachePut` / `__glbCacheClone`, cap 64 URLs,
    oldest evicted; clones share geometries/materials, so the cost is nodes
    + skeletons, not buffers).
  - Timing (`window.__MODEL_TIMING`: per-request/per-bind log with
    request->bind ms, fetch ms + parse ms split from Resource Timing, cache
    hits/puts, preload progress).
  - Loading indicator: a small `LOADING MODEL…` / `STILL LOADING…` /
    `MODEL UNAVAILABLE` chip under the select screen's plates (menu
    furniture, same absolute positioning the `csMulti` bar uses — never
    centre-screen, never over the play area), plus a `· LOADING` suffix on
    the in-match edge name plates, restored the moment the model binds.
    Compliant with `docs/presentation/BANNON_PRESENTATION_STANDARD.md`:
    no new fixed-position text over the play area during a match.
  - Background roster preload: parses the rest of the roster's default GLBs
    into the cache while the player idles on the MAIN MENU, one at a time,
    never while a fighter load is in flight (`BANNON_LOADORDER.busy()`) and
    never during a match. `window.LOAD_GATE_PRELOAD=false` disables.
  - API: `window.BANNON_LOAD_GATE.stats()` / `.status()` (per-side state
    for the harness) / `.warm(url)`.
- **S14 stale wording** — failure paths say "No model bound." (not "Built-in
  body kept."); `curModelName` reports what is actually true (Procedural
  (legacy) / Loading model… / Model unavailable / No model).
- **S15 portraits share the cache** — `pumpGLB` renders from a cached clone
  when the fighter's parse already banked the model, and banks a portrait
  parse so a later fighter bind is instant.

### What did NOT change

- No model data changed (no `CHAR_MODEL_DEFAULTS` / `MODEL_LIBRARY` /
  `model_sources.json` edits). The hierarchy system is untouched.
- No procedural default anywhere: the only procedural paths left are the
  deliberate ones — the Procedural (legacy) attire (`_forceProc`), the model
  lab's Built-in body pick, and `window.AUTO_CHAR_MODELS=false` (a deliberate
  toggle that skips GLBs entirely).
- No presentation-standard violation: the loading chip lives on the select
  screen (a menu) and the name-plate suffix is edge HUD furniture.
- The watchdog still exists and still reports stuck loads to the console —
  it just never shows a tube body for them.

## Verification performed

- **Node syntax**: every inline `<script>` block of both edited files passes
  `node --check` — `tools/loadorder/syntax_sweep.py`: 225 blocks in
  `BANNON_v150.html`, 217 in `.src.html`, 0 failures. (Run on the final
  files; the sweep is parallelized, ~3 min.)
- **Before/after load times** (`tools/harness/loadorder_verify.cjs`, one boot
  per run, CDP screenshots, 854x480):
  - BEFORE (tag `before`, 2026-11-20): select screen took 186.2s to open
    after the FIGHT tap (box-loaded; renderRoster + portraits — not this
    lane's scope); at the first select sample BOTH fighters were unbound
    with the procedural body visible (54 + 40 segments + smooth skin) and
    `_modelFailed=true` (watchdog fired during the slow parse — the bug,
    reproduced); select bind 73.2s after the select screen appeared
    (~259s after the request); match bind (full re-parse, no cache) 15.8s
    after the bell. The run's browser was OOM-killed during the match
    screenshot (box-wide memory pressure from sibling lanes' Chromiums),
    so the baseline match frame + timing JSON were lost — the numbers above
    are from the run's stdout, which survived.
  - AFTER (tag `after`, 2026-11-20, full `loadorder_verify.cjs` run): boot
    preload works — the menu pair (BANNON + VIPER) were bound with mapped=19
    each by the end of the parse wait, and the parse cache held both
    (`cached: 2, cachePuts: 2`, after the early-half fix; the first after-run
    showed `cached: 0` and was killed for the fix). Select opened in 47.7s
    (vs 186.2s baseline — box-load dominates this number; renderRoster +
    portraits are not this lane's scope). At the first select sample
    (select+2s) BOTH preview fighters were ALREADY bound (mapped 19 each,
    cache hits) with ZERO procedural segments visible and the smooth skin
    hidden — the bug is gone at the first moment it can be observed. The
    harness's `msToBound` for the select phase reads 500.2s, but that is
    harness overhead, not load time: it measures from select-open through
    the CDP early screenshot (minutes on the loaded box) to the bound poll's
    first check, which passed immediately — the early sample is the true
    number (bound by +2s). Match: bell at +19.4s after FIGHT, both in-ring
    fighters bound (mapped 19, proc hidden) 15.1s after the bell — the
    TIMING bind log (request->bind ms, fromCache) for that rebind is in
    `visuals/loadorder_report_match.json` (lean match run — see below).
    The full run was OOM-killed during the match screenshot (second run in
    a row to die there: the live match + CDP capture is the box's memory
    peak with sibling lanes' Chromiums running), so its final report +
    verdict + match frame come from the lean match-only run instead
    (`tools/harness/loadorder_match_shot.cjs`, which skips the select
    phase's portrait pumping and time-boxes the screenshot to 180s).
    The full run's incremental report (`loadorder_report_after.json`,
    partial) already shows: select bound, match bound, 0 proc-visible
    samples across all recorded samples.
  - MATCH (lean run, tag `match`, `tools/harness/loadorder_match_shot.cjs`,
    2026-11-20 03:37 UTC): **PASS** — match bound real models, procedural
    never visible, frame captured. Parse wait 142s (quiet box after a
    runtime restart); menu pair bound + cache 2/2 at boot; bell +21.3s
    after `startFight()`; both in-ring fighters bound (mapped 19 each,
    0 proc-visible samples) 8.3s after the bell. The TIMING log is the
    cache proof: both match binds were `fromCache: true` (request->bind
    18.5s / 19.3s wall — clone + full bind/sculpt on a loaded box, NOT a
    re-parse), `cacheHits: 2`, and Resource Timing shows each GLB fetched
    exactly ONCE (BANNON_rigged 4,105 KB in 33.9s at boot on the loaded
    box; VIPER 883 KB in 0.5s) — the match rebind re-fetched nothing and
    re-parsed nothing. Baseline for comparison: match rebind took 15.8s
    after the bell with a FULL re-parse, and in-ring samples showed both
    fighters unbound with 42 + 111 procedural segments visible (see
    `loadorder_report_before.json`). `loadGateStatus` reports both sides
    `bound` in-match. (Three earlier attempts at this capture died first:
    two OOM-kills at the match screenshot in the full harness, one
    transient sandbox filesystem error (errno -122 on a report write with
    48G free), one runtime restart mid-run. The lean harness time-boxes
    the screenshot to 180s and retries report writes.)
- **Headless harness** (`tools/harness/models_verify.cjs`, 2026-11-20
  03:40 UTC, same env, port 8917): **5/5 PASS** — CAIN_ELIAS (mapped 19,
  bones 50), TITAN (mapped 31, bones 104), PANTERA (mapped 18, bones 22,
  height ratio 0.98 — the models lane had left Pantera failing on height
  only; it passes here), THEORY (static, as expected), PERK_SPANGLED
  (mapped 19, bones 22, skinned 22). The load-path edits did not regress
  any model binding. Report: `visuals/models_verify_report_after.json`.
- **Visual proof** (frames in `visuals/`, viewed by the lane):
  - `loadorder_before_select_early.png` — baseline, select+2s: procedural
    bodies visible (the bug).
  - `loadorder_before_select.png` — baseline, both GLBs bound (~73s).
  - `loadorder_after_select_early.png` — after, select+2s: BANNON + VIPER
    portraits are real GLB renders, both preview fighters bound (mapped 19),
    no procedural body visible, no loading chip showing. (Roster cards for
    KADE/ZEPHYR/MORTUS/GOLEM/RONIN still show bald-white bust placeholders —
    portrait-bust scope, see "Findings for other lanes".)
  - `loadorder_after_select.png` — after, select phase: same, with BRUTUS
    and TITAN portraits now rendered too.
  - `loadorder_after_match.png` — after, in-ring (lean run): BANNON (long
    hair, orange/dark attire) vs VIPER (dark skin, crouched) as real
    textured GLB models in the ring, health bars + ROUND 1 + touch
    controls, no `· LOADING` suffix on the name plates (both bound), no
    procedural mannequin anywhere. LOOK-CHECK: passes — it looks like a
    real wrestling game. (The white figure between them is the referee,
    pre-existing, not a fighter.)
- **Reports** (in `visuals/`): `loadorder_report_before.json` (baseline —
  select 73.2s, early sample proc visible 54+40 segs, match samples proc
  visible 42+111 segs, verdict ERROR from the OOM at the match screenshot),
  `loadorder_report_after.json` (partial — full after-run, OOM-killed at
  the match screenshot; select + match bound, 0 proc samples),
  `loadorder_report_match.json` (lean run — PASS, with the full TIMING log).

## Environment notes (for the next lane that needs headless Chromium)

- Same harness env as the models lane: `BANNON_CHROMIUM` =
  `$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome`,
  `NODE_PATH=$HOME/workspace/.pw-tmp/node_modules`, `BANNON_RAPIER_LOCAL=1`,
  `BANNON_NO_VIDEO=1`. The workdir is a sparse checkout (12%): the harness
  needs `assets/models/` + `assets/characters/` GLBs and
  `node_modules/@dimforge/rapier3d-compat`, which are NOT in the sparse set —
  for local runs they were copied from `~/workspace/bannon-upgrade/` and
  verified byte-identical to HEAD (`sha256sum` vs `git show HEAD:path` for
  the key files; `git status` stays clean — skip-worktree hides them).
  They are test-only copies, never committed from here.
- The box is heavily loaded (sibling lanes run Chromiums too): a full boot +
  parse wait took 338s in the baseline run, and the baseline browser was
  OOM-killed at the end. `loadorder_verify.cjs` now writes its report
  incrementally (after each phase) and retries CDP screenshots, so a killed
  run loses at most the last frame — but prefer running harnesses one at a
  time and expect ~15–30 min per run.
- `page.screenshot()` stalls on fonts under load — use CDP
  `Page.captureScreenshot` (as in `loadorder_verify.cjs` /
  `capture_entrance.cjs`). `page.goto` on an already-loaded page hangs —
  one boot per capture, no reloads.

## Findings for other lanes (NOT this lane's scope)

- **Select-open latency (186s in the baseline run)** is dominated by
  `renderRoster` + portrait pumping on a loaded box, not by model loading.
  A select screen that takes 3 minutes to open after the FIGHT tap is its
  own bug — it belongs to a frontend/perf lane, not the load path.
- **Portrait busts**: characters with no GLB default get a procedural-bust
  thumbnail (`buildBust`) on their card. That is a placeholder portrait, not
  a fighter body — out of this lane's scope, but Mars may read a bald bust
  as "procedural" on the select screen. A portraits-lane follow-up could
  render archetype-base bodies for the bust cases (the data exists:
  `archetypeBodyFor`).
- **`_modelFailed` staleness (fixed for the watchdog path, noted generally)**:
  any code that reads `_modelFailed` as "this fighter has no model" is
  wrong — it is a sticky diagnostic that used to survive a successful bind.
  This lane clears it on bind (watchdog branch) and never sets it on a
  stall; the only setter left is `removeFighterModel` without `keepHidden`
  (genuine failure) and `loadFighterModel`'s error paths.

## Files changed (this branch)

- `BANNON_v150.html`, `BANNON_v150.src.html` (generated wiring, see above)
- `assets/vendor/SkeletonUtils.js` (new, vendored three r128)
- `tools/loadorder/gen_load_gate.py` (new),
  `tools/loadorder/load_gate_brick.js` (new),
  `tools/loadorder/load_gate_early.js` (new),
  `tools/loadorder/syntax_sweep.py` (new)
- `tools/harness/loadorder_verify.cjs` (new),
  `tools/harness/loadorder_match_shot.cjs` (new — lean match-only capture;
  the full run OOM-dies at the match screenshot on this box, twice)
- `visuals/loadorder_before_select_early.png`,
  `visuals/loadorder_before_select.png`,
  `visuals/loadorder_after_select_early.png`,
  `visuals/loadorder_after_select.png`,
  `visuals/loadorder_after_match.png`,
  `visuals/loadorder_report_before.json`,
  `visuals/loadorder_report_after.json` (partial — full run OOM-killed),
  `visuals/loadorder_report_match.json` (lean run — PASS),
  `visuals/models_verify_report_after.json` (5/5)
- `docs/handoff/web-upgrade-loadorder.md` (this file)
