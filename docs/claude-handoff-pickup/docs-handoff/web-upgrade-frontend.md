# Handoff — Web Upgrade, Frontend Lane

- **Lane:** frontend (workstream 4 of the Bannon web-game upgrade program)
- **Branch:** `muse/web-upgrade-frontend` (off `muse/web-upgrade` @ `3d085da2`)
- **Date:** 2026-11-19
- **Status:** work complete, verified locally, awaiting coordinator merge. The
  hosting lane runs the live play test — nothing here was verified in a real
  browser against the deployed Pages site.

## What this lane delivered

The upgraded game is now the forefront of the frontend, and the legacy
procedural experience is behind clearly-labeled selectable options:

1. **HUD2K wired into GameClient.** The upgraded HUD is what players see in a
   match — live data from the engine when the bridge is posting, a SIM
   fallback (local health/stamina/momentum only, no invented numbers) when it
   is not. The old bottom vitals panel and the fake 85% opponent bar are gone.
2. **A HUD bridge in the engine (`BANNON_HUD_BRIDGE`).** The engine previously
   had NO message listener at all — GameClient's postMessage syncs went
   nowhere. The new `BANNON_FRONTEND` brick is the first listener: it posts
   live match state to the parent at 10 Hz (change-gated, 1 s heartbeat when
   idle) and accepts `BANNON_SET_MODEL`, `BANNON_SET_MOVESET`,
   `BANNON_HUD_REQUEST`, `SYNC_ARENA`, and `BANNON_START_MATCH`.
3. **Per-wrestler MODEL + MOVESET pickers, separate, mix-and-match.**
   Both in the engine's own select screen (two cyclers next to ATTIRE) and in
   GameClient's rebuilt select screen (59-character roster from
   `src/data/roster.json`). Model picks persist per wrestler in localStorage
   (`bannon_model_pick_<KEY>`), same shape as the moveset brick's store.
   Procedural is always the LAST option, labeled "Retro (Procedural)" /
   "Classic (procedural)".
4. **CreationSuite model + parts mixing.** Whole-model-as-attire per attire
   slot (every rigged model across all 34 characters, grouped by character)
   and a parts-mixing panel across the `PART_SLOTS` slots (only Pantera's
   tail exists in-repo today — the UI is ready for parts as they land).
   Picks persist in the profile (localStorage + Supabase) via the existing
   save path.
5. **Upgraded defaults are the zero-config experience.** Default ring = real
   ring GLB, default physics = Rapier ropes on + AKI clips driving moves,
   default roster = real imported GLB models. Verified live in the harness
   (see below).
6. **Two real engine issues from the models lane, fixed and verified**
   (item 9a/9b): the sculpt height lock and the quantized-mesh vertex path.
   See "Sculpt fixes".
7. **The 16-fighter spawnable roster, verified.** The four Numbered +
   Pantera/Yukihyō + Theory + the 9 canon cast members the models brick had
   skipped are all in the engine's spawnable roster (see "Canon backfill").

## What was wired — detail

### Engine: `BANNON_FRONTEND` brick (new, both engine files)

Canonical source: `tools/frontend/bricks/BANNON_FRONTEND.js`, injected by
`tools/frontend/inject_frontend.py` (idempotent; inserts after the last
`</script>` so it runs after the models brick). Byte-identical in both
engine files. It does four things:

- **Model picks.** Per-wrestler localStorage `bannon_model_pick_<KEY>`,
  boot-restored via `assignCharModel`. `assignCharModel` is wrapped so the
  per-key store stays in sync with `CHAR_MODEL`. Cycle order: DEFAULT →
  rigged source-game models → legacy default (labeled Legacy) → Retro
  (Procedural) last. Statics are listed but never in-ring.
- **Select-screen MODEL + MOVESET cyclers.** Two `.csOpt` rows appended to
  `#csFoot` next to ATTIRE, using the engine's existing CSS classes. The
  select screen's `sel` is IIFE-local, so the brick reads the active
  side/character off the DOM (active plate `.active`, name in `.pnm`) and
  re-renders via MutationObserver on the plates + `#csAttire`. Picking a
  MODEL drives the existing ATTIRE cycler back to Default with real clicks
  (0 clicks in the common case; max 12). When a p3/p4 multi-man slot is
  active (neither plate `.active`), the cyclers dim and ignore clicks.
  MODEL vs ATTIRE: MODEL is the persistent per-character body; ATTIRE is
  the per-match costume; attire wins at spawn when explicitly chosen.
  The MODEL cycler's left margin is measured off the v140 mocap pill's live
  edge every render — the pill is fixed at the viewport's bottom-left and
  otherwise covers the cycler (seen in the run-4 screenshots, fixed before
  run 5; the pill itself is pre-existing engine UI and was not moved).
- **HUD bridge `BANNON_HUD_BRIDGE`.** Posts live match state to the parent
  frame at 10 Hz, change-gated (1 s heartbeat when idle); exposes
  `getState()` / `sendNow()` / `stats()`. Inbound: `BANNON_SET_MODEL`,
  `BANNON_SET_MOVESET`, `BANNON_HUD_REQUEST`, `SYNC_ARENA` (stores
  `customArena` + live-applies `ringModel` via `BANNON_RING_GLB.setSource`
  and `ropePhysics` via `BANNON_ROPES_RAPIER.setEnabled`), and
  `BANNON_START_MATCH` (`{type, p1, p2, p1Control?, p2Control?}` — sets
  `window.MATCH_SETUP` and calls `window.startFight()`, try/catch-guarded).
  `SYNC_SUPERSTAR_DNA` is deliberately NOT handled — the engine has no
  consumer for it.
- **startFight wrap.** Applies a stored `'PROCEDURAL'` model pick by setting
  `setup.p1Alt/p2Alt = 'PROCEDURAL'` before spawn, ONLY when the slot has no
  explicit attire. (The v152 match-rules brick also wraps `startFight`;
  this one is outermost.)

HUD field mappings (all read off real engine state — nothing invented):

- vitality = hp/maxHp; stamina = stamina/maxStamina; specialMeter =
  momentum 0–100.
- finisherMeter = `_finBank` 0–3 (the engine's own 3-stock bank — signature
  at momentum ≥ 50 spends 50 and banks a finisher, max 3; finisher fires at
  momentum ≥ 100 or from the bank). signatureReady = momentum ≥ 50;
  finisherReady = momentum ≥ 100 or bank > 0.
- limbDamage = dislocation only (`_limbDamage._dislocated` is `armL` /
  `armR` / `legL` / `legR` → that limb 100, else 0). The engine tracks NO
  per-limb damage percentages.
- paybackName from `BANNON_PAYBACKS.loadoutOf` + `byId` label (fallback
  `MATCH_SETUP.p1Payback/p2Payback`); paybackReady = has major payback AND
  not fired this match (via `BANNON_PAYBACKS.log()` entries with
  `by === key`) AND momentum ≥ 55 (`fire()`'s floor; one major payback per
  match per fighter).
- cooldownSeconds = `downTimer` while `isDown()`; danger = false (no KO
  match type exists); managers = [] (no in-match manager vitality).

### Engine: moveset brick canonical edit

`tools/aki/bricks/BANNON_MOVESET_SOURCES.js` (canonical source — never
hand-edit the injected brick): `setActiveMoveset` accepts `'CLASSIC'` (the
stored pick meaning no per-game set; `movesetFor` returns null so the
slot/pick falls through to the roster default + procedural moves; persists
and restores; skips the clip warmer). Added a `defaultMoveset(who)`
accessor. Re-injected with `tools/aki/inject_bricks.py` (+22 lines in each
engine file). Baseline verified first: the unmodified injector reproduced
the tree byte-identically.

Moveset cycle order: DEFAULT (labeled "Default · \<source\>" when known) →
other per-game sources → Classic (procedural) last. Source labels:
no_mercy = No Mercy, tekken3 = Tekken 3, tekken5_dw = Tekken 5 · Devil
Within, tekken7 = Tekken 7, tekken8 = Tekken 8, western_heart = Western
Heart.

### Engine: canon backfill (cross-lane fix in the models generator)

A harness probe found 9 of the 12 canon cast members (EDWIN_KENNEDY, JAGER,
MASTER_SENSEI, PABLO, TARZANIAN_DEVIL, WRECK_PATTERSON, KIKO_TANAKA,
VAIN_ABEL, BUFFALO_BILL) had NO `MOVESET_DB` entry: the models brick's
registration loop filters to `status === 'candidate' || 'numbered'` only
(`tools/models/gen_model_wiring.py`), assuming canon members were already
in the engine. Fix, in the generator (canonical source): a
`status === 'canon'` branch backfills the archetype-template `MOVESET_DB`
entry + `ROSTER_SPEC` + a `CHAR_META` entry from model data (label /
faction / bio / archetype + the engine's own neutral colors
0x888888/0xffffff/0xc8987a, since canon members carry no `proc` data). The
`CHAR_META` canon flag honors `engine_canon` where recorded
(MASTER_SENSEI false, WRECK_PATTERSON false, PABLO absent → true). Existing
entries untouched. Also fixed `apply_brick`: the old code only inserted the
brick when absent, so generator edits never reached the engine; it now
replaces the existing brick in place (asserts exactly one match;
idempotent — second run is a no-op). Baseline verified first: the
unmodified generator reproduced the current wiring byte-identically. After
the edit: +29 lines in each engine file.

### Engine: `.src.html` drift sync (item 7)

`.src.html` was missing exactly the 6 `WRESTLING_*` entries in both
CAPTURES (43 vs 37) and PAIRS (38 vs 32). Inserted verbatim blocks from
`BANNON_v150.html`. Verified identical; `node --check` OK. Diff: +18 lines
in `.src.html` only. (One drift remains, out of scope: `.src.html` has no
`BANNON_SCULPT` at all — see "What was NOT done".)

### Engine: sculpt fixes (item 9a/9b — `BANNON_v150.html` ONLY)

`BANNON_SCULPT` does NOT exist in `BANNON_v150.src.html` (0 matches) — the
`.src.html` predates the sculpt system. All other bricks are in both
files. The fixes below are v150-only; porting the whole sculpt system to
`.src.html` is out of scope.

- **9a — height lock.** Added a `lockHeight(out, base, n)` helper: after
  the morph loop, restores the base Y-extent by scaling Y about the base
  min-Y (feet stay planted); girth (X/Z) untouched; skips if extents are
  tiny or the ratio is within 0.999–1.001. Cause (proven by the models
  lane): the sculpt's uniform-about-joint `size` mode pushes head-region
  vertices up; Pantera a2 bound at 2.174 m vs the 1.93 m target (ratio
  1.126) while `fitScale` was proven correct (1.0221). Tolerances were NOT
  widened.
- **9b — quantized path.** `prepare()` detects normalized position
  attributes (Int16→÷32767, Int8→÷127, Uint16→÷65535, Uint8→÷255 — the same
  divisors as the harness), denormalizes into the base cache, and allocates
  a Float32 work buffer; `apply()` morphs in the work buffer and
  re-quantizes with clamping on write-back. New `setBoxFromArray()` helper
  sets boundingBox/boundingSphere from the denormalized array instead of
  r128 `computeBoundingBox()` (which reads raw ints and poisons the box to
  ±32767 — Cain a1 measured 69,772 m via Box3). Interleaved-attribute guard
  (skip mesh + `ST.skipped++`); `computeVertexNormals()` skipped when the
  normal attribute is normalized (r128 writes floats raw, truncating
  quantized normals to 0/±1); `reset()` re-quantizes the base and restores
  the box for quantized meshes.

### React: GameClient (`src/pages/GameClient.tsx`)

- Imports `HUD2K` + `HudState`, `rosterData` from `../data/roster.json`,
  model_sources helpers, moveset index helpers.
- Default iframe URL changed to
  `https://mhvnsnt.github.io/Bannon/BANNON_v150.html` (the bare Pages URL
  serves the stale v116 `index.html`); placeholder updated likewise.
- `REAL_ARENA_DEFAULTS`: `ringModel: 'glb'` + `ropePhysics: true` in all
  three themes (fire/cold/void). `syncArenaToEngine` merges those two
  fields when a saved custom arena lacks them (explicit saved choices
  respected).
- **HUD wiring.** `hudP1`/`hudP2` (`LiveFighterState = HudState &
  {name?, key?}`), `hudLive`, `lastHudAt` ref, `pendingStart` ref.
  `useEffect` message listener accepts ONLY
  `event.source === iframeRef.current?.contentWindow` and
  `type === 'BANNON_HUD'`; a 1 s interval flips `hudLive` false after 3 s
  silence (the bridge heartbeats at 1 s when idle). SIM fallback `simHud`
  is built from local health/stamina/momentum (finisherMeter 0, signature
  ready at momentum ≥ 50, finisher ready at ≥ 100, limbDamage all 0, no
  payback, no managers). `<HUD2K state={hudToShow}/>` renders whenever
  `gameScreen === 'play'` (inside the iframe wrapper, after the iframe).
  The slim opponent bar (top center, name + vitality) renders ONLY when
  live with `hudP2` — no fake number in SIM mode. A HUD LIVE/SIM chip sits
  in the control bar next to the bridge status. Iframe
  `onLoad={handleIframeLoad}`. The old "Bottom HUD: Player Vitals" block
  was removed (61 lines: P1 vitals panel + fake 85% opponent bar).
- **Select screen rebuilt.** The hardcoded 4-character `ROSTER` is gone
  (Bannon/Vortex/The Fiend/Custom Superstar with Unsplash images; Vortex
  and The Fiend are not in `roster.json` at all). New module-level
  `FULL_ROSTER` (59 entries from `src/data/roster.json`), `SelectCard` +
  `PickerRow` components. Defaults: P1 Bannon (index 0), P2 Cain Elias.
  Cards use initial-letter gradient tiles (`tileGradient`, stable hash of
  the id — no fake imagery). Display name = `canon_name ?? name`;
  PROPOSAL badge for candidates; faction chip; numerology chips for the
  Numbered (`LP/EX/SU`); bio truncated to 140 chars (model bio preferred,
  else roster bio). MODEL cycler (`modelOptionsFor`, mirrors the engine
  brick's `modelsFor` exactly: DEFAULT → rigged non-defaults → legacy →
  PROCEDURAL; statics listed greyed below) + MOVESET cycler
  (`movesetOptionsFor`, mirrors `movesetsFor`: DEFAULT → other sources →
  CLASSIC, CLASSIC only for wrestlers WITH registry sources). Picks live
  in `modelPicks`/`movesetPicks` maps keyed by roster id, initialized from
  localStorage, persisted to this origin's localStorage under the engine's
  key names AND posted to the iframe (`BANNON_SET_MODEL` /
  `BANNON_SET_MOVESET`) — GameClient and the iframe are different origins,
  so localStorage is per-origin and the post is what actually reaches the
  engine. The Start Match button calls `startMatch()` (queues
  `pendingStart`, switches to play); `handleIframeLoad` flushes picks for
  both wrestlers, then `syncArenaToEngine()`, then `BANNON_HUD_REQUEST`,
  then `BANNON_START_MATCH` (post order preserved). Attire state
  (`attire1`/`attire2`) was removed: the old roster.json attire color
  names have no engine meaning; the MODEL picker is the body picker and
  the engine's own select screen keeps its attire cycler.
- **Unspawnable 8.** `UNSPAWNABLE_IDS` (`cierra`, `marquis`, `nexus_prime`,
  `mdickie_legend`, `training_dummy`, `vince_m`, `brisk_cj`, `blue_p6`) —
  roster.json entries with no model data and no engine moveset. SelectCard
  shows a "Not in the engine yet" badge; strip tiles dimmed
  (`opacity-30 saturate-0`) with an explanatory title; Start Match
  disabled + `startMatch` guards when either side is unspawnable. The
  harness verify script asserts the 8 stay absent, so the list cannot go
  stale silently.
- **Pre-existing fix (one line).** `isMediaPipeActive` /
  `setIsMediaPipeActive` were referenced 9 times in GameClient (also in
  HEAD) with NO declaration — a runtime ReferenceError. Added the
  `useState(false)` declaration with a comment.

### React: CreationSuite (`src/pages/CreationSuite.tsx`)

- Imports `MODEL_SOURCES`, `PART_SLOTS`, `gameLabel`, `riggedModels`,
  `staticModels` + types from `../data/model_sources`. Added a
  `gameLabel(game)` export to `src/data/model_sources.ts` (covers model
  keys western-heart/drive-storage/No Mercy/AshLanev2 passthrough +
  moveset keys no_mercy/tekken3/tekken5_dw/tekken7/tekken8/western_heart;
  unknown keys pass through).
- `AttireView` += `'model' | 'mixparts'`; new `renderModelPickerPanel`
  (whole-model-as-attire for the ACTIVE attire slot: Sculpted body default
  + every rigged model across all 34 characters grouped by character with
  PROPOSAL badges; statics shown disabled/greyed with "Static — display
  only") and `renderMixPartsPanel` (one part per `PART_SLOTS` slot across
  all characters; only Pantera's tail exists today in slot `accessory`,
  status `static-needs-rig`; empty slots listed in one "No parts in-repo
  yet for: …" line); rows added to the attire parts list with live
  sublabels; `buildView` branches added (`goBack` fallthrough already
  routes new views to `'parts'`).
- Data model: `SuperstarProfile.attireModels?` (slot → GLB path or null) +
  `mixedParts?` (part slot → `"<glb>#<node>"` or `"<glb>"`),
  `FCreationSaveProfile.AttireModels?`/`MixedParts?` in
  `src/data/schemas.ts`, serializer round-trip in both directions (old
  saves → undefined, keep working). Picks ride the existing save path
  (localStorage `customSuperstar` + Supabase). Known gap: the engine has
  no `customSuperstar` consumer, so the picks persist in the profile but
  are not yet applied in-ring — engine-side application is future work.

### Data: moveset index

`tools/frontend/gen_moveset_index.py` + generated
`src/data/moveset_sources_index.ts` (6 wrestlers, 13 sources). Defaults are
read from the moveset brick's DEFAULTS table (Numbered → no_mercy;
Pantera/Yukihyō → tekken3), NOT the registry, so the index cannot disagree
with the engine. Re-run against the in-repo registry after the asset
checkout finished: output identical, and the sibling registry copy is
byte-equal to the in-repo one.

### Harness

- `tools/harness/frontend_verify.cjs` + `tools/harness/frontend_iframe.html`
  — the lane's end-to-end verify (Phase A direct boot, Phase B iframe page
  posting picks + `BANNON_START_MATCH` exactly as GameClient does).
- `tools/harness/hud2k_render.tsx` + `hud2k_input.css` + `hud2k_shot.cjs`
  — standalone HUD2K render check (esbuild bundle, real Tailwind CSS,
  Playwright screenshots).
- `tools/harness/frontend_perf.cjs` — performance pass A/B harness (see
  "Performance pass").
- `tools/harness/harness_lib.cjs` — two fixes (both cross-lane, both
  documented in-code):
  - `BANNON_RAPIER_LOCAL=1` route hook: the engine imports Rapier from
    `https://esm.sh/@dimforge/rapier3d-compat@0.14.0`, which sandboxed
    Chromium can never reach (no internet). When set, `bootGame` routes
    that URL to the local npm package's `rapier.es.js` and the wasm to
    the local `.wasm` (same version the game loads, 0.14.0).
  - `selectAndFight` csStart fix: after the fallback `startFight()`, the
    old code clicked the still-visible FIGHT button — whose handler
    rebuilds `MATCH_SETUP` from the select screen's own picks (default
    BANNON vs VIPER) and restarts the match, clobbering the matchup.
    Proven by a `startFight` spy (three calls: preview, fallback
    CAIN_ELIAS, then csStart's handler BANNON vs VIPER). The fix closes
    the select screen by dropping its `show` class instead. (The close
    button is no good either — its `back()` sets `gameState='menu'`.)

## Verification results

### Syntax sweep — 0 failures

`node --check` over ALL inline `<script>` blocks in BOTH engine files
after the final brick injection (including the mocap-pill fix):
**222 blocks in `BANNON_v150.html` / 214 in `.src.html`, 0 failures.**
Models brick is block 220 (v150) / 212 (.src.html), contains the canon
backfill, 54,990 bytes; frontend brick is block 221/213, 27,151 bytes,
pill fix present in both files.

### Scoped TypeScript check — 0 errors

Scratch config (`/tmp/tsconfig.frontend.json`: jsx react-jsx,
moduleResolution Bundler, strict false to match the repo,
resolveJsonModule, noEmit; the 7 touched files, tsc follows imports
transitively). **0 errors.** Earlier runs: 1 error (`moveLibrary.ts`
missing `assets/moves/bannon_move_library.json` — checkout gap, cleared
when assets landed); `isMediaPipeActive` 9 errors — pre-existing, fixed
with the one-line declaration. (npm install gotcha, for the next lane:
`npm install --no-save` re-resolves from `package.json` each time and
PRUNES previously installed `--no-save` packages — always install
everything in ONE command.)

### frontend_verify — run 6 (final): 40/41 PASS

Run 6 completed all phases including the iframe phase. The single FAIL
is the rope-build flakiness (see "Rope visual finding" below):
`built:false, rapierLive:true, ropes:0, bodies:0` — the build never fired
at menu in this run, exactly as in the dedicated probe. Everything else
passed, including the previously-failing checks: Theory spawns with a
real non-procedural body, and the iframe HUD sample names the right
fighters (`{live:true, p1:"PANTERA", p2:"BANNON"}`).

Run 5 (2026-11-19, after the two harness fixes): **36/37 PASS**, then a
crash at the select-clicked screenshot (Playwright fonts timeout — the
Phase A screenshots are now try/catch-guarded too, and run 6 completed).
The one FAIL was a wrong expectation in the check, not an engine failure
— see "Theory's spawn body" below; the check now asserts the substance
(real, loaded, non-procedural body) and reports which shared body she
gets.

Run 4 (before the two harness fixes): 35/37 PASS. The two FAILs were both
harness bugs, not engine bugs, both fixed and re-proven:

- "Theory vs Bannon match starts — spawned P1 is BANNON": the
  `selectAndFight` csStart clobber (see Harness above). The spy re-run
  after the fix shows exactly 2 `startFight` calls (preview + fallback)
  and spawns CAIN_ELIAS vs BANNON, `gameState=fight`, MATCH_SETUP intact.
- "iframe: HUD sample names the right fighters": the check read `hud[0]`,
  a pre-fight idle sample (the bridge heartbeats from boot; idle fighters
  are the menu preview pair BANNON vs VIPER). Fixed to use the last LIVE
  sample. (The iframe's MATCH_SETUP, gameState, and moveset pick all
  passed in run 4.)

Run 5's passing checks (36): page is the live engine with THREE loaded
(229 scripts); all bricks present (ropes/AKI/movesets/models/frontend/
hud/ring); default ring is the real GLB (`status=glb`); Rapier ropes built
(12 ropes, 108 bodies, `rapierLive`); moveset registry loaded; model
catalogue 34 characters; ROSTER_ALL includes all 16 named fighters (4
Numbered + Pantera/Yukihyō + Theory + 9 canon backfill); roster.json-only
8 still absent (8/8); Pantera models (DEFAULT + 2 rigged + PROCEDURAL);
Pantera movesets (DEFAULT tekken3 + tekken7/tekken5_dw/western_heart/
tekken8 + CLASSIC); Theory default labeled as base body; Theory vs Bannon
match starts (THEORY vs BANNON); HUD bridge `getState()` returns live p1/p2
with the full HudState field set (p1name THEORY, vitality 100) and
`embedded=false` at the top level; select screen opens; MODEL + MOVESET
cyclers visible and cycling (Default → Retro (Procedural)).

Eyes on the frames (my own): the run-4 select-screen screenshots show the
cyclers rendering and working (MODEL click drove ATTIRE to "Retro
(Procedural)" and the preview body swapped to the procedural mannequin),
and show the mocap-pill overlap that was then fixed. The run-5 select
screenshot shows the MODEL cycler sitting fully clear of the LOAD MOCAP
pill. The run-5 Theory-fight frame shows the match live during the
entrance — and the rope web described below.

### Theory's spawn body (check expectation corrected in run 6)

Run 5: Theory spawned as THEORY with `modelUrl:
assets/models/WRECK_PATTERSON.glb`, `forceProc: false`,
`modelFailed: false`, `hasModel: true`. That file IS the engine's shared
default brawler body (`ARCHETYPE_BODY.brawler`). She gets it because her
archetype (`freeAgent`) matches no `ARCHETYPE_BODY` key and
`fighterOptsFor` carries no gender, so the female branch
(`TYNESHIA_repaired.glb`) never fires for roster characters — the code's
own comment says "putting every unmapped woman in a male body is worse
than the procedural rig", but the gender data to avoid it doesn't flow.
This is a data-model gap for the models lane (add gender to the character
data, or auto-rig one of her attires so she gets a real default), not a
frontend failure. The check now asserts the substance: she spawns as
THEORY with a real, loaded, non-procedural body.

### Rope visual finding — for the ropes lane (TOP open item)

**The in-fight rope visual is broken, and it is not a render bug.** The
run-5 Theory-fight frame shows the ropes as a tangled zigzag web, not 12
taut lines. The visuals follow the physics faithfully (`syncVisual`
slaves the verlet nodes to the Rapier translations), so the body
positions ARE the problem. Evidence, all measured in the harness with
the local Rapier route:

- Rope node Y-positions 2.5 s after the bell are already zigzag
  (rope0 max adjacent-node step 0.29–0.36 m; rope5 0.52–0.54 m).
  A settled rope should read ~0.01–0.05 m.
- Fast-forwarding 5 s of simulated physics (correctly stepped at
  1/60 s per `BPHYS.step` call — note: dt=1/120 exactly never steps the
  world, because the accumulator only steps while `acc > 1/120`) does
  NOT settle them: max step 0.58 m (rope0) / 0.91 m (rope5) at T+5 s,
  with nodes wandering chaotically between samples (one node fell to
  y=-0.08, below the mat). This is not a slow-motion sandbox artifact:
  5 s of simulated 60 fps gameplay still zigzags.
- The verlet chains' BASE positions (which the tension springs pull
  toward) are perfectly straight (y constant, 0.84 m even spacing), so
  the chain build is correct — the fault is in the in-game dynamics.
- At the menu, with ropes built, they sit perfectly straight — but the
  physics does not appear to step at menu, so that proves nothing about
  settling.
- The isolated truth harness (`rope_rapier_truth.cjs`, 10/10 PASS,
  0.020 m sag) uses the same `applySprings`, constants, gravity (-30),
  and chain geometry — but builds its own ideal chains in an empty world
  with only a floor. The in-game world (ring colliders, fighters, ref)
  diverges from it somehow. Prime suspects for the ropes lane: a game
  collider overlapping the rope nodes, or the fight-start sequence
  disturbing them — not yet isolated.
- **Rope building itself is flaky at menu.** In one probe run the ropes
  never built despite a 90 s wait (`built: false, ropes: 0,
  stats.builds: 0`, while `inArena` and `rapierLive` were both true).
  `ensureRopes` runs at brick init (when the arena may not exist yet)
  and after arena builds; if nothing calls `BPHYS.world()`,
  `rebuildRing`, or `BANNON_ROPES.update` after that, the ropes stay
  unbuilt until a fight starts. There is no reliable retry/trigger.

Impact on this lane: the frontend keeps Rapier ropes ON as the default
(per the task), and the status checks pass when the build fires — but the
in-fight rope visual is currently broken, so the "upgraded experience"
ships with visibly tangled ropes until the ropes lane fixes the
in-game instability. The coordinator should decide whether that blocks
the merge or ships with the finding attached. This lane did NOT change
the ropes default and did NOT touch the ropes brick.

### models_verify (sculpt fixes) — 5/5 PASS

`tools/harness/models_verify.cjs` (2026-11-19, this lane's run): **5/5
passed.** The models lane's run 7 was 4/5 with Pantera FAIL on height
only (2.174 m vs the 1.93 m target, ratio 1.126). With the height lock +
quantized path:

- CAIN_ELIAS (meshopt+quantized Tripo): 2.129 m vs 2.03 (ratio 1.049),
  50 bones, 19 mapped — the quantized path works (the box was previously
  poisoned to 69,772 m via Box3).
- TITAN: 2.00 m exact (ratio 1.000), 104 bones, 31 mapped.
- PANTERA: **1.891 m vs 1.93 (ratio 0.980)**, 22 bones, 18 mapped — the
  height lock fixed the stretch. Tolerances were NOT widened.
- THEORY (static): 1.70 m exact, 0 bones as expected.
- PERK_SPANGLED (auto-rigged): 1.803 m vs 1.83 (ratio 0.985), 22 bones,
  19 mapped.

### Rope truth — 10/10 PASS

`tools/harness/rope_rapier_truth.cjs` (2026-11-19): 12 ropes, 108 bodies
(84 dynamic + 24 fixed anchors), settle sag 0.020 m, bow 0.214 m, rebound
ok, lean bow 0.279 m.

### HUD2K standalone render — PASS (eyes on)

Rendered HUD2K with a live bridge-shaped state and the SIM fallback state
(esbuild bundle, real Tailwind CSS via the Tailwind CLI, Playwright
screenshots at 1280x800, viewed). LIVE: SIGNATURE READY + FINISHER READY
prompts, finisher meter 2/3 stocks, Vitality 62, Special 80, Stamina 74,
Payback "Resiliency — READY", limb diagram with the left arm red
(dislocated) and the rest green. SIM: no prompts, 0/3 stocks, Vitality
100, Special 0, Stamina 100, no payback chip, all limbs green. All edge
furniture, nothing over the play area — presentation-standard compliant.
Nit (pre-existing component styling, not fixed here): the READY chips wrap
to two lines ("SIGNATURE / READY") — readable, just narrow. Caveat: this
verifies structure/content with the real utilities, not the final app
composition (the React app has no build/serve entry in this repo — see
below).

### JSON validity

`roster.json`, `src/data/roster.json`, `src/data/model_sources.json`,
`assets/moves/moveset_sources.json` — all parse. roster.json: 59 entries;
model_sources: 34 characters.

### Performance pass — measured, no safe win to ship

`tools/harness/frontend_perf.cjs` (A/B: current tree vs base `3d085da2`,
phone viewport 390x844, Rapier served locally for both sides). One run
each — treat single-run deltas as noise; the sandbox shares 1.5 CPUs and
background work from other lanes competes unpredictably. No fps claims —
SwiftShader runs ~1fps.

| metric | A (current) | B (base) |
|---|---|---|
| time to first paint | 1,052 ms | 10,772 ms |
| DOMContentLoaded | 26,323 ms | 31,710 ms |
| load event | 26,739 ms | 31,989 ms |
| loader gate (menu visible) | 302 ms | 203 ms |
| end bricks executed | 26,829 ms | 31,671 ms |
| long tasks during boot | 51 | 56 |
| long-task total time | 32,390 ms | 30,751 ms |
| worst long task | 6,504 ms | 8,408 ms |
| resources fetched | 227 | 230 |
| resource bytes | 16,729 KB | 16,730 KB |
| JS heap after boot | 64.4 MB | 81 MB |
| slowest resource | `models/BANNON_rigged.glb` 4.1 MB, 15.8 s | same file, 14.7 s |

Read this honestly: side A looks ~5 s faster on DCL/load/bricks and
~10 s faster on first paint, but the tree is LARGER (+36 KB, +0.8%) with
more code — a real 5 s speedup from adding a brick is not credible. That
delta is run-to-run noise (CPU contention), and the heap delta is GC
timing. **The defensible conclusion is narrower: this lane adds no
measurable boot cost.** What the numbers DO establish:

- Boot is parse-bound: ~26–32 s to DOMContentLoaded/load, 51–56 long
  tasks totaling ~31–32 s, worst single task 6.5–8.4 s. That is the
  "loads real slow" Mars reports — the 4.3 MB single file with 200+
  inline scripts.
- The menu appears fast (loader gate ~0.2–0.3 s) but the end bricks
  (ropes/AKI/movesets/models/frontend) don't execute until ~27–32 s —
  a player tapping FIGHT in the first ~25 s gets the base game without
  the upgraded systems. Pre-existing, architectural.
- The single slowest resource is the default Bannon model
  (`models/BANNON_rigged.glb`, 4.1 MB, ~15 s); everything else is <1 s.

**No perf change was shipped.** The bottleneck is the single-file
architecture (inline scripts cannot be lazy-loaded without refactoring
the 4 MB file, which is forbidden) and the 4.1 MB default model load
(models/engine territory). No safe, verifiable win exists within this
lane's constraints; attempting one would risk breaking the engine for an
unmeasurable gain. A future lane could split the file or defer the
default model load — that is engine surgery, not frontend work.

### gitleaks + deletions

Gitleaks on the full tree reports 88 hits, but a scoped scan of exactly
the files this lane touched (21 files, 8.85 MB) plus a programmatic
overlap check against the diff hunks shows: **0 real secrets added**.
Of the 54 hits in the touched files, 52 are pre-existing content in the
engine files (lines 30705–40030; this lane's engine edits start at line
55773+ in `.src.html` and 62317+ in `BANNON_v150.html`) — not mine to fix.
The 2 hits on added lines are the same false positive twice
(`generic-api-key` on
`const wasmFile = path.join(rapierDir, 'rapier_wasm3d_bg.wasm');` in
`harness_lib.cjs:228` and `frontend_perf.cjs:69` — a filename, not a
credential).

Zero file deletions: `git diff --no-renames --diff-filter=D` vs base
`3d085da2` is empty. The diff's line-level deletions are the old
GameClient ROSTER, the old bottom vitals block, and replaced brick text —
no file was deleted.

## What was NOT done + why

- **No full GameClient-in-browser visual check.** The React app has NO
  servable entry in this repo — root `index.html` contains no `main.tsx`
  reference or root div (it is the stale v116 engine file); `src/main.tsx`
  imports `react-router-dom` + `./lib/manifesto`; root `package.json` has
  only 8 server deps and root `tsconfig.json` includes only `*.ts`. The
  hosting lane owns serving; the HUD2K standalone render (above) is the
  visual evidence this lane could produce.
- **`.src.html` lacks `BANNON_SCULPT` entirely** (pre-existing drift) and
  has older default URLs (e.g. `CAIN_ELIAS_gear.glb` vs `_repaired`, noted
  by the models lane). Not fixed — porting the whole sculpt system to
  `.src.html` is out of scope. The sculpt fixes are v150-only.
- **`SYNC_SUPERSTAR_DNA` has no engine consumer** (pre-existing dead path).
  CreationSuite model/part picks persist in the profile but are not
  applied in-ring yet — engine-side application is future work.
- **Per-limb damage percentages don't exist in the engine** (only
  dislocation) — HUD2K limb damage shows dislocation only until a
  limb-damage system lands.
- **No KO match type → `danger` always false. No in-match manager
  vitality → `managers` always [].**
- **p3/p4 multi-man slots:** the engine select-screen cyclers dim (the
  active character can't be determined); per-character picks still apply
  at spawn once set from p1/p2.
- **Quick-fight path (no `MATCH_SETUP`):** stored PROCEDURAL picks don't
  apply (only via select-screen / `MATCH_SETUP` paths); GLB picks apply
  everywhere via `CHAR_MODEL`.
- **`driveAttireTo` clicks trigger `spawnPreview` per click** (up to 12,
  heavy but user-initiated; 0 clicks in the common case).
- **The model lab's `assignCharModel(ck, null)` clear is overridden at
  next boot by the per-key restore** (documented behavior — the per-key
  store is the boot record).
- **Rapier loads from the esm.sh CDN at runtime;** in offline/sandboxed
  contexts ropes stay unbuilt. The local-route hook exists only in the
  harness. A vendored Rapier for production is a hosting-lane call.
- **Dive-clip playback gap and submission-clip path gap** (from the
  physics handoff — not this lane). G9 (eyes on the Gore) still needs a
  live look. HUD2K's header notes a future 2K26 two-meter extension
  (5 sig + 5 fin) — the engine has a 3-stock bank, so the 2K25 meter is
  the right fit now.
- **The engine's spawnable roster (143 in the live engine) exceeds the 59
  in `roster.json`** — GameClient offers the curated 59; the extra
  engine-only characters are reachable only through the engine's own
  select screen. `ROSTER_ALL` size is a moving target (late scripts keep
  registering characters: observed 42 → 121 → 143 across runs) — assert
  INCLUSION only, never the total.

## Open items for the hosting lane

1. **Live play test.** This lane verified everything locally in sandboxed
   Chromium. The hosting lane must play the real thing: open
   `https://mhvnsnt.github.io/Bannon/BANNON_v150.html` in a real browser,
   start a match, and confirm the upgraded defaults (ring GLB, Rapier
   ropes, AKI moves, GLB models) with eyes on the game.
2. **Serve GameClient.** The React app needs a build/serve entry (see
   above) before the HUD2K wiring can be seen in the app. Until then, the
   iframe page `tools/harness/frontend_iframe.html` is the reference for
   the parent↔engine message contract.
3. **Live-check assertions** (run in the browser console on the live page,
   after boot + one match start):
   - `BANNON_RING_GLB.info().status === 'glb'`
   - `BANNON_ROPES_RAPIER.status().built === true` (and
     `.ropes === 12`, `.bodies === 108`)
   - `BANNON_MOVESET_SOURCES.loaded() === true`
   - `Object.keys(window.CHAR_MODEL_DEFAULTS || {}).length` is 33+
   - `ROSTER_ALL()` includes `PERK_SPANGLED`, `STONE_CORE`,
     `O_GODD_DAMME`, `WILDEBEEST`, `PANTERA`, `YUKIHYO`, `THEORY`,
     `EDWIN_KENNEDY`, `JAGER`, `MASTER_SENSEI`, `PABLO`,
     `TARZANIAN_DEVIL`, `WRECK_PATTERSON`, `KIKO_TANAKA`, `VAIN_ABEL`,
     `BUFFALO_BILL`
   - `!!window.BANNON_FRONTEND && !!window.BANNON_HUD_BRIDGE`
   - `BANNON_HUD_BRIDGE.getState().live === true` during a match, and
     `BANNON_HUD` messages arrive at the parent frame
   - Select screen: `#csModel` and `#csMoveset` exist, cycle on click,
     and the MODEL cycler sits clear of the LOAD MOCAP pill
   - Pantera a2 binds at ~1.93 m (sculpt height lock) — see
     `tools/harness/models_verify.cjs`
4. **Theory's spawn body.** Theory has no rigged default; she currently
   spawns in the shared brawler body (`assets/models/WRECK_PATTERSON.glb`)
   because the engine's female branch never fires for roster characters
   (see "Theory's spawn body" above). The models lane owns the data-model
   fix (gender in the character data, or an auto-rigged attire). The
   verify script asserts she spawns as THEORY with a real, loaded,
   non-procedural body.

## Files changed

10 tracked files modified (+2231/−163, line-level deletions only — no
file deleted):

- `BANNON_v150.html` +737/−(sculpt fixes, moveset brick, models backfill,
  frontend brick)
- `BANNON_v150.src.html` +644/−(same, minus the sculpt fixes — see drift
  note — plus the CAPTURES/PAIRS sync)
- `src/pages/GameClient.tsx` +623/−(HUD2K wiring, rebuilt select screen,
  unspawnable-8 guards, `isMediaPipeActive` declaration)
- `src/pages/CreationSuite.tsx` +246 (model + mix-parts panels)
- `tools/models/gen_model_wiring.py` +45 (canon backfill + `apply_brick`
  replace-in-place)
- `tools/harness/harness_lib.cjs` +31 (Rapier local route +
  `selectAndFight` csStart fix)
- `tools/aki/bricks/BANNON_MOVESET_SOURCES.js` +22 (`'CLASSIC'` pick +
  `defaultMoveset`)
- `src/data/model_sources.ts` +17 (`gameLabel`)
- `src/types/character.ts` +15 (`attireModels`/`mixedParts`)
- `src/data/schemas.ts` +14 (`AttireModels`/`MixedParts`)

New files (2,176 lines incl. this doc): `docs/handoff/web-upgrade-frontend.md`
(676), `tools/frontend/bricks/BANNON_FRONTEND.js` (570),
`tools/harness/frontend_verify.cjs` (313),
`tools/harness/frontend_perf.cjs` (175),
`tools/frontend/gen_moveset_index.py` (113),
`src/data/moveset_sources_index.ts` (95),
`tools/frontend/inject_frontend.py` (86),
`tools/harness/hud2k_render.tsx` (72),
`tools/harness/frontend_iframe.html` (39),
`tools/harness/hud2k_shot.cjs` (33), `tools/harness/hud2k_input.css` (4).

## Notes for the coordinator

- Two cross-lane fixes live on this branch — please call them out at
  merge: (1) the **canon backfill** in `tools/models/gen_model_wiring.py`
  + the `apply_brick` replace-in-place fix (without it, 9 canon cast
  members had no moveset and generator edits never reached the engine);
  (2) the **`selectAndFight` csStart fix** in
  `tools/harness/harness_lib.cjs` (without it, every skip-select harness
  run films BANNON vs VIPER and fails its own spawn check — the models
  lane's `models_verify.cjs` uses the same helper).
- The `BANNON_RAPIER_LOCAL=1` hook in `harness_lib.cjs` needs
  `@dimforge/rapier3d-compat@0.14.0` in `node_modules/` (installed
  `--no-save`; `node_modules/` is gitignored — reinstall on a fresh
  checkout, in ONE `npm install` command with everything else).
- Canon rule honored throughout: `canon_name` null until Mars approves —
  no canon names, bios, or numbers were invented in code; the 18 roster
  candidates are presented as PROPOSALS ONLY.
