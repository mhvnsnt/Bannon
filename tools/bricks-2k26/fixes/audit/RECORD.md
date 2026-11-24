# Bannon audit fixes — RECORD

**Lane:** audit fix-authoring (subagent f5ff2165). **Scope:** audit items ONLY
(M0/C/F/B/R per §6 of `~/workspace/bannon-audit-all-broken.md`). The
playability/performance fixes staging is owned by the fix coordinator lane
and was NOT touched. Clip hunting is owned by Lane H / the clips
coordinator and was NOT done here.

**Base:** `~/workspace/bannon-audit-live/BANNON_v150.live.html` (83,977 lines,
5,614,597 B, md5 `0618d0393f373a2964d370ae9e124fc9`).

**Bar (same as the fixes lane):** HEADLESS-PROVEN. Every fragment's decision
logic is tested in Node with stubs; the runtime installs are tested with a
stubbed window; the splice asserts every anchor exactly once and verifies
the output. No repo writes, no pushes, no merges. Workspace only, NOT live.

## Counts

- **Authored and headless-proven: 35 fixes** — 13 fragments + 76 text edits
  + 2 span deletions, applied by `splice_audit_fixes.py` to
  `BANNON_v150.auditfix.html` (+ `.src.html` twin).
- **Test harness: 187/187 pass** (`test_audit_fixes.cjs`): 13 fragment
  syntax checks + 80 pure-logic checks + 40 runtime-install checks + 54
  splice/output checks.
- **Whole-engine compile check:** all 287 `<script>` blocks in the spliced
  output pass per-block `node --check` (0 failures; base: 274 blocks, 0
  failures). An earlier `vm.Script` pass flagged the pre-existing RAPIER
  loader block (`<script type="module">`, top-level `await`, legal in a
  module) — a check artifact, since `node --check` passes it in both
  files. Zero new compile failures from this splice.
- **Specced (not authored as bricks): 5** — C7, F3, B1, B5, C10
  (see `SPECS.md`), plus 3 partial specs (B4 trace, B6 deeper cause,
  B7 floating labels).
- **Gated:** C10 (referee GLB — sourcing hunt), C7 (owner call + hunt),
  B6 deeper cause (sourcing hunt), B1 (VM work), B5 (branding lane).
- **Not authored:** nothing from §6's AUTHORING NOW list was left
  unauthored. The only unauthored §6 items are the SPEC ONLY / GATED
  ones, by design.

## Route per item (§9 of the synthesis record, owner redirect 2026-11-23 09:21 EST)

Almost every audit fix is **IN HAND** — pure code from the live engine in
hand, no sourcing needed. Exceptions are marked per item below. Where a
fix needs a real clip, the route is owned by Lane H / the clips
coordinator; the audit does not hunt clips. C9's procedural pose table is
3 keyframes of engine-native pose data, not a decoded clip; the real
taunt clips still load through `begin()`'s existing `loadClipFor` path
(Lane H / clips coordinator own that sourcing).

## P0 — blocks play

### A1 (M0) — bell gate. Route: IN HAND. Proven: 10 pure checks.
- **Change:** `BANNON_PHASE` poll (L66020–66210). (1) Reset branch now
  requires 3 consecutive ticks (300 ms) before resetting an ACTIVE match
  on a stray `gameState` read; (2) the running-entrance branch now rings
  by `CEIL_MS` (60 s) even while a sequence claims to be running.
  Fragment `_frag_AUDIT_A1_BELL.js` wraps the exposed `breakout()` so a
  call while the match is not ACTIVE announces instead of silently
  returning false, and runs a 500 ms watchdog that announces once when
  `gameState==='fight'` with combat phase `NONE` for >10 s. The watchdog
  announces; it never auto-rings and never auto-starts a match.
- **Lines:** phase IIFE reset branch ~L66152, running branch ~L66180.
- **Still gated:** nothing. The bell itself was already condition-based
  (competitors in the ring); this closes the two holes that let it never
  ring.

### A2 (C1/C2) — pin/sub ends the match. Route: IN HAND. Proven: 14 checks (6 pure + 8 runtime).
- **Change:** fragment `_frag_AUDIT_A2_FALLS.js` (`__bannonFallFinish`,
  1.6 s deferral matching the KO sites, sets `victim._fallen=true`
  immediately, clears `_koTriggered`, calls `declareWinner`). Wired at
  the pin 3-count (L19886–19892), the PIN-type 3-count (L19717), the
  SUBMISSION-match tapout (L19722), and any-match tapout (L19726, only
  when `subTapped` — a 4.4 s clock expiry with no tap is just damage).
  `regen` (L60908) skips `_fallen` fighters; `resetForRound` (L10450)
  clears `_fallen`.
- **Lines:** pin L19886, sub tick L19703–19734, regen L60908, RFR L10450.
- **Owner question (flagged, not decided):** the finish route itself —
  authored per the in-file MATCHRULES comment ("Falls, submissions and
  count-outs finish matches — not the meter"), flagged for confirmation.
- **Known edge:** a pin before the bell announces but does not finish
  (`decideFall` refuses when the match is not official); the victim
  regenerates. That is existing behaviour, unchanged.

### A5 (F1) — PLAY AS P2 routing. Route: IN HAND. Proven: 7 checks (5 pure + 2 runtime).
- **Change:** fragment `_frag_AUDIT_A5_INPUT.js` (`__playerFighter()`:
  first fighter with `isPlayer`, else NULL — never falls back to
  `fighters[0]` in AI-vs-AI). Retargeted the 9 `const p = fighters[0]`
  input sites (L14743 `readPlayerInput`, L14947 `performTaunt`, L14998
  `playerAttack`, L19222 keydown `v`, L19346 `getZoneContext`, L19375
  `updateGrapHUD`, L19399 finisher flash, L19415 ZONE `fire()`, L44230
  `callTagPartner`) plus the reversal ticker (L41583), the block-button
  reversal (L19323) and the keyboard reversal (L41611). All call sites
  already `if (!p) return;`, so NULL is safe. The 4 rope debug helpers
  (L28118–28122, `lean/grab/springboard/edge`) were left alone — they
  are dev-console helpers, not player input.
- **Still gated:** nothing.

### A6 (F2/C8) — soon-type gate. Route: IN HAND. Proven: splice checks (LADDER/CASKET/INFERNO live:true, TAG still live:false).
- **Change:** `MATCH_TYPES` (L40894–40915): LADDER, CASKET, INFERNO
  flipped `live:false` → `live:true` (they have STIPS entries; the
  in-file comment says BANNON_BREAK made them real but `live:false` was
  never flipped). `csStart` (L41174) now refuses `live:false` types with
  a clear on-screen message and stays on select instead of starting a
  match that cannot work.
- **Owner question (flagged, not decided):** hide/disable the five
  remaining `live:false` types (TAG, GAUNTLET, IQUIT, STRETCHER, KOTP)
  vs keep "(soon)". Authored default keeps "(soon)" + refusal.

## P1 — ruins feel

### A3 (C3) — pause freezes the pin/sub minigames. Route: IN HAND. Proven: splice checks.
- **Change:** both ticks get a pause guard that also freezes the clock
  bases. Sub tick (L19676): on pause, `_subLastT` is frozen and `_subT0`
  is advanced 20 ms per paused tick so the 4.4 s hold clock does not
  advance. Pin tick (L19822): on pause, `_pinLastT` is frozen so the
  first tick after resume does not jump the count by up to 100 ms. The
  needle does not move and no torque is applied while paused.

### A4 (C4) — quit-after-KO. Route: IN HAND. Proven: splice checks.
- **Change:** one-line guard in `declareWinner` (L16649): return early
  when `gameState==='menu'`. Covers every deferred KO site (~1.6 s
  setTimeouts) plus the A2 fall finishes at once.

### A7 (C5/F11) — pause menu double-wire. Route: IN HAND. Proven: splice checks.
- **Change:** deleted the two dead first-binding `_wire` lines
  (L20209 `btnPauseMoves` → `openCreator`, L20211 `btnPauseTune` →
  `openTuneLab`). Those buttons moved to the main-menu hub; the second
  binding (L20261–20263) opens the real panels and is kept.

### A16 (C6) — AI pins/subs. Route: IN HAND. Proven: 10 checks (8 pure + 2 runtime).
- **Change:** fragment `_frag_AUDIT_A6_AI.js` wraps
  `Fighter.prototype.updateAI`: after the original runs, if this AI
  fighter is standing, the opponent is down, within 1.1 m, and the
  per-fighter 8 s cooldown has expired, it attempts a pin (or a
  submission when the opponent's HP is high but stamina is low) through
  the existing `startPin` / `_v77StartSubmission` entry points. No new
  minigame code, no faked outcomes.

### A12 (F5) — finisher button honesty. Route: IN HAND. Proven: 4 pure checks.
- **Change:** fragment `_frag_AUDIT_A12_FINISHER.js` updates the ★
  button's `.lbl-sub` ~4×/s: "FINISHER READY" (gold) when momentum ≥100
  or a finisher is banked, else "FINISHER — HOLD MOD". Label only — no
  behaviour change to the strike itself.

### A13 (F6/F7) — silent failures get an answer. Route: IN HAND. Proven: 14 checks (11 pure + 3 runtime).
- **Change:** fragment `_frag_AUDIT_A13_FEEDBACK.js` wraps
  `window.__tryReversal` (a mistimed reversal — attack incoming in the
  window but the call returned false — announces "REVERSAL MISTIMED")
  and `Fighter.prototype.startGrab` (a failed grab announces the
  reason: TOO FAR TO GRAB / OPPONENT IS DOWN / OPPONENT IS
  INVULNERABLE / ALREADY GRABBED / BLOCKED — RUNNER SPRAWLS / CANNOT
  GRAB NOW). Player fighter only, so AI misses stay silent. No timing,
  window, or range changes.

### A14 (F8) — sub hint + leak + double-fire. Route: IN HAND. Proven: splice checks.
- **Change:** (1) hint text (L19624) corrected to timing wording
  ("TIME IT — TAP ZONE WHEN THE NEEDLE IS IN THE GREEN"); (2) the
  resolved path (tapout / 4.4 s clock) now calls `meter._cleanEscape()`
  (it leaked the escape listeners — `startPin`'s `endPin` already did
  this); (3) the escape path now uses `_cleanEscape()` instead of
  removing mousedown only (touchstart + keydown leaked); (4) `fire()`
  returns early when a sub/pin meter is active, so a ZONE tap cannot
  fall through to `zoneAction()` (ring exit / climb) mid-minigame.

### A8 (F9) — LB tag. Route: IN HAND. Proven: splice checks.
- **Change:** `callTagPartner` (L44230) now refuses unless
  `MATCH_SETUP.matchType==='TAG'`, with a clear announce ("TAG MATCHES
  ARE NOT IN THE GAME YET"). TAG has no engine yet, so it refuses
  always today; the gate lifts automatically when TAG goes live.

### A15 (F10) — weapon throw on touch. Route: IN HAND. Proven: splice checks.
- **Change:** the LB `fire()` handler (L44205): MOD+LB with a weapon in
  hand calls `__weaponThrow()` instead of toggle (keyboard already has
  T). Gated on `heldBtns['mod']` and `__weaponCtx()==='drop'`.

### A18 (C9) — taunt fallback. Route: IN HAND (code) + real clips owned by Lane H / clips coordinator. Proven: 13 checks (8 pure + 5 runtime).
- **Change:** fragment `_frag_AUDIT_A18_TAUNT.js`. When a pure taunt
  runs and no clip is resident (`BANNON_TAUNTS.begin` returns false —
  measured: none of the 19 taunt clips resident after a full match),
  a PROCEDURAL pose (arms-wide flex, 0.8 s, 3 keyframes over the 11 J11
  joints) plays through the engine's own `studioApplyClipPose`, in the
  engine's own `{keys,dur}` pose format. No clip is faked: the real
  clip is still fetched for next time by `begin()` itself, and when the
  real clip IS resident it plays and this fragment does nothing. The
  pose angles live in one tunable table (`PROC_CLIP`) in the fragment.

### F4 — stick during entrances. Route: IN HAND. Proven: splice checks.
- **Change:** the loop line (L16373) now reads player input when
  `_combat` OR the player fighter is entering with an `_entryPhase`.
  Strikes still need the breakout (`playerAttack`'s gate is unchanged),
  so this is movement only.
- **Owner question (flagged, not decided):** entrance-movement intent.
  Open sub-question: does stick input fight the walkout path (which
  also drives the fighter's position)? The live check must watch a
  stick-driven entrance for path conflicts.

## P2 — cosmetic / dead code / traces

### C11 — frozen timer on restore. Route: IN HAND. Proven: splice checks.
- **Change:** `restoreActiveFightState` (L20034–20120): a saved finite
  timer now re-arms the 1 s countdown interval exactly like
  `startRound` does — but ONLY when the CURRENT rules are finite
  (IRONMAN or a set time limit). When the rules are INF today,
  `startRound` already wrote '∞' and a stale saved number must not
  overwrite it.

### C12 — SOON tiles. Route: IN HAND. Proven: splice checks.
- **Change:** removed the `soon` class/badge from the ARENA CREATOR
  (L2623) and ENTRANCE (L2624) hub tiles. They work (cycle presets /
  open the entrance editor); the label lied.

### C14 — dead entrance functions. Route: IN HAND. Proven: span deletion + splice checks.
- **Change:** deleted `startEntrance` / `updateEntrance` (L45379–45407).
  Zero callers; entrances run through BANNON_WALKOUT + SEQ +
  `BANNON_ENTRANCE.play`. Span deletion asserted by start/end anchors
  plus must-contain checks.

### C15 — duplicate weapon functions. Route: IN HAND. Proven: span deletion + splice checks.
- **Change:** deleted the FIRST `BANNON_ITEMS` IIFE (L45280–45340).
  The second copy (L45781–45832) is byte-identical (verified by diff)
  and is the live one; the first only shadowed it. Output verified to
  contain exactly one `window.BANNON_ITEMS` definition.

### B2 — one version authority. Route: IN HAND. Proven: splice checks.
- **Change:** deleted the three competing badge writers (`BANNON v77`
  L29180, `BANNON v78` L30027, `BANNON v118` L38791) and CODEX `paint()`'s
  title/badge writes (L27644–27656); extended `bumpVersion()`'s sweep
  (L30734) to also rewrite a leading `vNNN` token in any div/span, which
  catches the menu footer (`v77 · WWE 2K26 CONTROLS · VISCERAL PRO
  WRESTLING`, L2640). `BANNON_VERSION` ('v160') stays the single source;
  the merge job stamps `__BANNON_BUILD__` and bumps the literal version
  (already the mechanism).

### B3 — white pixel block. Route: IN HAND (was PENDING TRACE; trace settled it). Proven: splice checks.
- **Trace (settled):** `BANNON_FX._pts` (L43609) builds a
  `PointsMaterial` with NO map, so points render as hard squares.
  `smokePuff` (L43616) makes 40 grey points at size 0.5; `step()` grows
  smoke size 0.02/frame (~83 frames → ~2.1 world units). `stagePyro`
  fires pyro ×2 + smoke at the stage during entrances. Cause: entrance
  smoke = untextured square points, growing to ~2.1 m, additive → a
  large white pixelated block behind the wrestler.
- **Change:** one shared soft-dot canvas texture (radial gradient) used
  as the map for all FX points; smoke on `NormalBlending` (grey smoke is
  not additive fire); smoke size capped at 0.9. Pyro sparks keep
  `AdditiveBlending` (small, brief) and also get the soft dot via `_pts`.

### B6 — no crowd. Route: IN HAND (code fix) + deeper cause = sourcing-lane OPEN HUNT. Proven: splice checks.
- **Trace (settled for the code part):** `onArenaBuilt` (L71755) hid
  the old crowd BEFORE `build()` ran, so a failed 2K build left NO crowd
  at all. **Change:** reorder — hide the old crowd only after a
  successful build; restore it on failure. Guarantees a crowd is always
  visible either way.
- **Not settled:** whether `build()` failed, seats are empty, the bowl
  transform is wrong, or the group is invisible. Live discriminators
  and the hunt are in `SPECS.md`. The audit does not duplicate the
  sourcing lane's hunt.

### B7 — HUD overlap. Route: IN HAND (code fixes) + floating labels = live-check spec. Proven: splice checks.
- **Trace (settled):** `#cawBtn` (CREATE, L8411) and `#ap-chip`
  (AUTOPILOT, L27384) both sat bottom-left, overlapping. The in-match
  HUD (`#hud`, `#mobileControls`, `#topRightBtns`, `#kb-hints`) was never
  hidden on return to the menu — `setHud` is select-screen-local (L41014,
  L80534) and `show('mainMenu')` never hid it.
- **Change:** ap-chip moved to top-right below the ver-badge; `show()`
  (L17398) hides the match HUD on `mainMenu`/`winnerMenu`;
  `startFight` (L17304) restores it (preview-guarded via
  `__PREVIEW_BUILD`, so select-screen previews stay HUD-free).
- **Not settled:** the small "T"/"LB" labels floating over the controls
  need a live screenshot to identify (see `SPECS.md`). Ref
  appearing/disappearing is BY DESIGN (`BANNON_REF.update` hides the ref
  outside a fight) — no fix.

## P3 — lag (R1–R12)

### R1/R10 — teardown dispose. Route: IN HAND. Proven: splice checks.
- **Change:** both teardowns (`startFight` L17310, `restoreActiveFightState`
  L20040) now drop the physics bodies (`BPHYS.dropAR`/`dropKD`), dispose
  the procedural body + shadow via `disposeObject3D`, detach `_bmesh`
  from its parent explicitly (the tag path re-parents it to `arenaGroup`,
  outside `f.root`), and release only the GLB skeleton's bone textures
  (never shared GLB geometry/material — `SkeletonUtils.clone` shares
  them with the parse cache). `scene.remove` is KEPT — `disposeObject3D`
  frees GPU resources but does not detach the object.
- **Merge-job verification owed:** `disposeObject3D(f.root)` assumes
  `f.root` holds only per-fighter procedural assets (the GLB model is a
  scene-level sibling). After a rematch, shared GLB assets must still
  render — headless + phone check.

### R2 — trimesh pre-bake. Route: IN HAND. Proven: 3 pure checks.
- **Change:** fragment `_frag_AUDIT_R2_PREBAKE.js` — at boot idle (~3 s,
  `requestIdleCallback` when available), if no world exists and RAPIER is
  ready, call `BPHYS.world()` once so the ~300–350k-vert ring bake lands
  on the menu instead of the first tap / first live frame. If RAPIER is
  not ready it does nothing and the lazy path is unchanged. `buildRingProc`
  (cuboid colliders) stays the fallback.

### R3 — tron throttle. Route: IN HAND. Proven: 7 checks (4 pure + 3 runtime).
- **Change:** fragment `_frag_AUDIT_R3_TRON.js` wraps
  `BANNON_TRON.draw` with a 10 Hz throttle (skip redraw + the 524,288 B
  texture upload when <100 ms since the last draw). The entrance banner
  rides the same 10 Hz — acceptable for a backdrop.

### R4 — BBODY dirty check. Route: IN HAND. Proven: 14 checks (8 pure + 6 runtime).
- **Change:** fragment `_frag_AUDIT_R4_BBODY.js` (`__bbodySkipUpdate`)
  hashes the pose inputs (state, stateTime bucketed 0.5 s, x, z, zone,
  attackPhase, grappleStage, `_tauntT>0`, `_gripPts` presence) and
  `sync()` (L7727) skips `update(f)` when nothing changed. Grabbed
  fighters with grip points never skip (time-varying pulse).
  Roughness/paint lines stay outside the skip. `sync()` already returns
  early when a GLB is bound, so this only runs for procedural fighters.

### R5 — DIRECTOR idle gate. Route: IN HAND. Proven: 9 checks (6 pure + 3 runtime).
- **Change:** fragment `_frag_AUDIT_R5_DIRECTOR.js` wraps
  `DIRECTOR.update`: when not pouring, it scans the 700 slots for any
  live entry (breaking early) and returns without the 30 `worldJoint()`
  allocations when there is none.

### R6 — clip-worker stats. Route: IN HAND. Proven: 9 checks (5 pure + 4 runtime).
- **Change:** fragment `_frag_AUDIT_R6_CLIPS.js` wraps `loadClipFor`
  outermost and classifies each call before delegating: cache hit /
  derived variant (in-memory build, NO `JSON.parse`) / delegated.
  Exposes the true main-thread-parse rate via
  `BANNON_AUDIT_CLIPS.stats()`. Deliberately NOT done: routing derived
  variants through the worker would 404 (no file to fetch — derivation
  is in-memory), and worker structured-clone deserialise is inherent to
  `postMessage`. Honest accounting, not a fake reroute.

### R7 — defer 4 eager JSONs (2.04 MB). Route: IN HAND. Proven: 6 checks (2 pure + 4 runtime).
- **Change:** the four eval-time fetches become exposed ensure functions
  never called at eval — `__ensureCoreClips` (core.json 1,284,691 B),
  `__ensureMovesetSources` (570,149 B), `__ensureVariantManifest`
  (127,606 B), `__ensureClipAvail` (62,231 B). Fragment
  `_frag_AUDIT_R7_LAZY.js` wires first-use triggers (first `loadClipFor`
  / `__clipExists` / roster `slot`/`pick` / variant `of`/`label`/`count`
  call). Fail-open everywhere: the caller's existing fallback runs
  exactly as today when a registry is not in yet. `__clipExists` stays
  fail-open (returns true) until AVAIL populates.

### R8 — persist throttle. Route: IN HAND. Proven: splice checks.
- **Change:** `persist()` interval 6 s → 60 s (L55434); the `?perf` HUD
  `census()` call (L55330) is gated on a separate 2 s throttle
  (`ST._lastCensus`). The 500 ms FPS sample window is unchanged.

### R9 — allocation scratch vectors. Route: IN HAND. Proven: splice checks.
- **Change:** `Spring3.step` (L3727): one shared `_SPRING_ZERO` vector
  for the trauma-buffer decay (was one fresh `Vector3` per joint-step)
  and one shared `_SPRING_HL_MAP` (was a fresh 19-key object per step).
  `updateCamera` (L14568): `__auditCamPos` / `__auditCamLook` scratch
  vectors for the pos/look/`__camShot` lerps. Facial intercept (L33346):
  `_AUDIT_FWD` / `_AUDIT_RGT` / `_AUDIT_UP` scratch vectors. Explicitly
  NOT hoisted: `worldJoint`'s return vector (it IS the return value;
  callers may hold it — aliasing risk). R5 already removes 60/frame of
  its calls when idle.

### R11 — ERRLOG cap. Route: IN HAND. Proven: splice checks.
- **Change:** `window.__logErr` (L3531): cap `__ERRLOG` at 200 entries
  (drop oldest) and dedupe consecutive `console.warn`s (warn on change,
  or every 50th repeat).

### R12 — resize debounce. Route: IN HAND. Proven: splice checks.
- **Change:** both resize listeners (L20298 camera/fx, L20732
  composer/bloom) wrapped in a self-contained 250 ms trailing debounce
  IIFE. No fragment dependency.

## Specs (not authored) — see SPECS.md

- **C7** count-out — spec only (owner call + sourcing-lane hunt).
- **F3** dead SHOWTIME banners — spec removal.
- **B1** TLS — spec, VM work.
- **B5** RAW 2K branding — spec, branding lane (in-house generation).
- **C10** real referee — GATED, spec wiring only (sourcing-lane hunt;
  hand-patched texture fix rejected by owner — not authored).
- **B4** foreground props — trace done, cause NOT settled; live
  discriminators in SPECS.md.
- **B6** deeper cause — code fix authored; asset/bowl question is the
  sourcing lane's hunt.
- **B7** floating T/LB labels — code fixes authored; labels need a live
  screenshot to identify.

## Merge notes (for the merge job / fix coordinator)

- **Splice order:** playability splice, then performance splice, then
  THIS audit splice, on the anim-live engine — before rebuilding.
  The audit splice fails loudly on any anchor miss; do NOT force it.
- **Anchor compatibility verified:** all 76 edit anchors occur exactly
  once in the combined playability+performance engine
  (`~/workspace/bannon-424-merge-prep/combined-proof/BANNON_v150.html`,
  6,622,245 B), and both span-deletion anchors are present. Zero name
  collisions: 24 new global names checked against the combined engine,
  all 0 occurrences (`__playerFighter`, `__bannonFallFinish`,
  `__bbodySkipUpdate`, `__auditBell`, `__ensureCoreClips`,
  `__ensureMovesetSources`, `__ensureVariantManifest`,
  `__ensureClipAvail`, `_SPRING_ZERO`, `_SPRING_HL_MAP`, `_AUDIT_FWD`,
  `_AUDIT_RGT`, `_AUDIT_UP`, `__ERRLOG_LAST`, `__ERRLOG_REP`,
  `_lastCensus`, `resetSeen`, `_softDot`, `BANNON_AUDIT_CLIPS`,
  `__auditPrebake`, `__auditCamPos`, `__auditCamLook`,
  `__bannonFallPending`, `__bannonFallCancel`).
- **Splice base for THIS lane** is the live copy (md5 `0618d039…`); the
  compatibility check above is what makes it safe on the merged engine.
- **Fragments** append before the last `</html>` with
  `<!-- BANNON AUDIT · <NAME> -->` markers, each exactly once. Order in
  the splice: A1, A2, A5, A6-AI, A12, A13, A18, R2, R3, R4, R5, R6, R7.
  (R6 wraps `loadClipFor` before R7, so R7 is outermost — the lazy
  triggers fire first, then the stats classification.)
- **R1 verification owed** (see R1/R10 above): shared GLB assets must
  survive a rematch after the new teardown dispose.
- **Do NOT stage clips in /tmp** on the sandbox (512 MB disk — it filled
  during the fixes proof). Same warning as the fixes lane.
- This lane does not touch the playability/performance fixes staging
  (fix coordinator lane owns it) and does not hunt clips (Lane H /
  clips coordinator own it).

## Owner questions (flagged, NOT decided)

1. Pin/sub finish route — authored per the MATCHRULES comment, flagged
   for confirmation.
2. Count-out — 10-count wanted, or MDickie-style no-count-out?
3. Hide/disable the eight `live:false` types vs keep "(soon)"?
4. F4 entrance-movement intent (stick during the walk; walkout-path
   interaction open).

## Still owed (live proofs, after the merge + fixes land)

- Phone playtest: pins/subs ending matches (A2), PLAY AS P2 driving P2
  (A5), AI pin attempts (A16), bell ringing within seconds of the
  entrance ending (A1), stick-driven entrances without path conflicts
  (F4), crowd visible (B6), HUD hidden behind the menu (B7), no white
  block in entrances (B3), version labels agreeing (B2).
- Lag measurements (§5 of the synthesis record): `__ringSrc`, `__bpw`
  body count after 10 select taps + 2 rematches, `BANNON_PERF.report()`,
  `__ERRLOG.length`, BBODY on/off A/B, `BANNON_AUDIT_CLIPS.stats()`.
- The B4 / B6 / B7-labels live checks in `SPECS.md`.

## Files

- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_A1_BELL.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_A2_FALLS.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_A5_INPUT.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_A6_AI.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_A12_FINISHER.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_A13_FEEDBACK.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_A18_TAUNT.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_R2_PREBAKE.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_R3_TRON.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_R4_BBODY.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_R5_DIRECTOR.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_R6_CLIPS.js`
- `~/workspace/bannon-audit-all/fixes/_frag_AUDIT_R7_LAZY.js`
- `~/workspace/bannon-audit-all/fixes/splice_audit_fixes.py`
- `~/workspace/bannon-audit-all/fixes/test_audit_fixes.cjs`
- `~/workspace/bannon-audit-all/fixes/BANNON_v150.auditfix.html` (+ `.src.html` twin, 5,609,939 chars)
- `~/workspace/bannon-audit-all/fixes/RECORD.md` (this file)
- `~/workspace/bannon-audit-all/fixes/SPECS.md`
