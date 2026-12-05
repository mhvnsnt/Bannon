# PR draft — Bannon movement fix (muse/web-upgrade-movement vs muse/web-upgrade)

## Title
Movement fix: fighters stop moving like limp rag dolls (rebased clips, revived stiffness, balance controller, root-motion drive, launch guards)

## Body

Mars (2026-11-20): fighters move like "limp rag dolls or puppets on a little
rope band flopped around" and "don't really move like real people or
wrestlers." This brick fixes the measured causes from the movement diagnosis
(`~/workspace/bannon-movement/diagnosis/DIAGNOSIS.md`, 668 telemetry records,
phone 412×915).

### What was wrong (measured before)

- Walk pelvis collapsed to **0.35 m** median (crouch-shuffle) — GEN_ locomotion
  clips are pelvis-relative but played as engine-frame, driving walk/run ~100%
  of frames (cause #7).
- Idle torso folded 2° → 72° → 0.5° in ~0.6 s; idle servo error pelvis 0.16 m,
  hand L 0.77 m (wrong side of torso).
- State-based stiffness was **dead code** (`_HL_MAP` overrode it) (cause #3).
- No balance controller in walk/run/attack (cause #4); CoM outside support
  0.43 m mean walking.
- No root motion — translation is kinematic teleport (cause #5); root motion
  during attacks 0.00 m.
- Foot slide 1.0–1.2 m/s; 0.285 m toe-off snap per walk step, clock-driven
  gait (cause #6).
- A strike **launched the root 19.4 m out of the ring** (cause #13).

### What this brick does (append-only, kill switch, byte-identical in both files)

1. **Frame conversion (#7):** pelvis-relative clips are rebased in place
   (`(x,y,z) → (z, y+0.90, x)`, all joint Y clamped ≥ 0) at LOAD time:
   `STUDIO.clips` is a Proxy whose set trap rebases the clip BEFORE the
   assignment lands (v1.0.7 — covers every clip path, not just `loadClipFor`),
   `loadClipFor` is wrapped so the rebase runs in `.then()` (v1.0.6), and a
   2 s sweeper stays as a backstop. Detected by data
   (pelvis ≈ [0,0,0] on all keys) — covers all 139 pelvis-relative pose clips
   of 1,414. Originals stashed for kill-switch restore.
2. **Stiffness revival (#3):** `Spring3.step` replaced with a faithful copy
   minus `_HL_MAP`, so state half-lives + the `_JHL` gradient + `CLIP_HL_MUL`
   actually apply.
3. **Balance controller (#4):** HFF `StabilizeHorizontal` (velocity-predictive
   inverted-pendulum impulses on pelvis + head 0.2×) + GB Straighten pair +
   small anti-gravity lift, layered on top of the existing servo; plus a
   target-space layer inside `Spring3.step` (pelvis/chest/head targets shift
   toward the support foot). No orientation torques — Bannon's retarget is
   position-based, so torques have no visible channel.
4. **Root-motion drive (#5):** feedforward — pelvis Rapier body velocity
   blends toward the kinematic root velocity. 2K baked-root drive validated
   offline by FK bake (see below); live 2K clips await MotionArea extraction.
5. **Gain schedule (GB `applyedForce`):** 1.0 grounded / 0.5 airborne or rocked
   / 0.1 ragdoll-KO, recovering +0.5/s; multiplies every control force and
   scales the servo via `RK_STAND`.
6. **Foot planting (#6):** stride = speed × stance time (was a fixed 0.28 m);
   distance-coupled gait (walkPhase advances with distance travelled, not the
   clock); stance-foot velocity pin toward the world-lock anchor.
7. **Launch fix (#13):** `updateRagdoll` wrapper re-clamps both axes after the
   engine's clamp (the engine clamped X but assigned Z after the clamp — the
   launch was along Z) + joint-position box clamp; velocity governor (12 m/s
   linear, 10 rad/s angular); rope-rebound clamp (±3.4 m/s).
8. **Strike recoil:** chest impulse opposite facing once per attack (GB).
9. **Solver:** Rapier solver iterations 4 → 8.

Kill switch: `window.BANNON_MOVEMENT_OFF = true` before load installs nothing;
`.disable()` at runtime stops every layer and restores original clip keys.
All gains tunable under `window.BANNON_MOVEMENT_CFG`. Diagnostics:
`.stats()` / `.selfTest()` (22 checks).

### Before / after (measured, same harness, same moves, phone 412×915)

[TO FILL after the after-capture + analysis: servo error, CoM excursion, foot
slide, hand lag, root motion, walk pelvis height, launch root radius,
bone-aim lag, grapple, Gore root motion.]

### Evidence

- Before: `~/workspace/bannon-movement/diagnosis/evidence/` (capture.webm,
  telemetry.jsonl, analysis.json).
- After: `~/workspace/bannon-movement/evidence/after/` (capture.webm,
  telemetry.jsonl, analysis.json).
- 2K FK bake validation: `~/workspace/bannon-movement/fix/fk-bake/VALIDATION.md`
  (motion 24 root travel / hips curve / walk speed vs STUDY_2K §3).

### Known limits (honest)

- Pelvis-relative clips lose pelvis height (lying-down/getup clips rebase to
  standing height — still strictly better than below-floor).
- Clip bone rotations are NOT rebased (positions only — rig-fix lane territory).
- 2K clips can't drive the live game until MotionArea locomotion clips are
  extracted (disk-blocked).
- Gravity stays −30, SIM_PACE stays 1.0.

### v1.0.1 → v1.0.8 notes

- v1.0.0 poisoned bodies with a NaN impulse (run 1: fighters invisible).
  v1.0.1 added finiteness guards on every Rapier write. The v1.0.1 repro
  proved the guards hold (zero NaN bodies) and named the root cause via
  `lastBad`: `_arV` entries are `{pos, old, pinned}` objects, not plain
  vectors — v1.0.0 read `V.ftL.x` (undefined → NaN support → NaN impulse).
  v1.0.2 reads through `arVPos()` (`.pos`, tolerating a plain vector); the
  guards stay as the safety net.
- v1.0.3 added a teleport guard (root speed > 10 m/s in one frame resets
  the smoothed root velocity and skips feedforward + gait advance) and made
  the impulse balance layer + foot pin skip recovery states (getup/stumble/
  down/pinned), so they can't fight the engine's getup choreography.
- v1.0.4 excluded ZONE_* ground-move clips from the rebase: lifting a
  slide/roll clip's pelvis to standing height made its feet unreachable
  and the fighter fall backward during the entrance.
- v1.0.5 added a match gate (physics layers run only when the match is
  live) and fixed the distance-gait factor (2π·0.62 → π/stride, 24% too
  fast before).
- v1.0.6 fixed the entrance knockdown for real. Bisection: stiffness-off
  still ragdolled both fighters at staging (RAGGED), rebase-off staged
  clean (rag=false/false). Root cause was the rebase TIMING, not the
  rebase itself: the 2 s sweeper fires ~19× late under load, so a clip
  loaded mid-fight drove 2–3 frames unrebased and then jumped +0.90 m
  mid-pose when the sweep hit it (LOCO_* variants load at fight start and
  were rebased between the fight-wait and fight-0s probes, bracketing the
  knockdown at gt=0.66). Clips are now rebased at LOAD time
  (`loadClipFor` wrapped — the rebase runs in `.then()`, a microtask,
  before any frame can sample the clip; the core.json bulk load gets the
  same treatment via `__coreClipsReady`). The sweeper stays as a backstop
  for clips arriving through other paths. The ZONE exclusion is now
  case-insensitive and skipped clips short-circuit.
- v1.0.7: the load hook alone was NOT enough — the v1.0.6 verification
  still ragdolled P1 at staging (rag=true/false). `loadClipFor` is only
  one of many clip paths: bulk JSON loads (core.json,
  procedural_clips.json, authored_clips.json, DATA.clips), the FBX library
  loader, localStorage restores and clip derivations all assign directly
  to `STUDIO.clips`, bypassing the hook, and the sweeper then rebases them
  up to ~75 s wall late, mid-pose. `STUDIO.clips` is now a Proxy whose
  set trap rebases the clip BEFORE the assignment lands, so EVERY path is
  covered deterministically. Hook + sweeper stay as defense in depth, and
  the watchdog re-installs the Proxy if it is dropped. A bounded
  rebase-event log (last 100 events: which clip, when, via what path) was
  added so any future knockdown can be traced to the exact clip.
- v1.0.8 fixed the staging knockdown for real. v1.0.7 STILL ragdolled both
  fighters at staging (rag=true/false→true/true across runs) — the Proxy was
  not the knockdown. The bisection proved the knockdown is in the gated
  physics layers: {balance:false, rootFF:0, footPin:false} staged CLEAN with
  the rebase + stiffness still ON. Root cause was the v1.0.5 match gate
  itself: `window.__matchLive` is just `gameState==='fight'`, which goes
  true BEFORE the entrance (startFight sets it, then fires the entrance on a
  400ms timer, then rings the bell) — so the layers ran through the whole
  ~35s entrance window, fighting the entrance choreography (including the
  slide-in, where the feet must slide and the body is low). The brick now
  gates on the engine's own "may a body be driven at all" signal,
  `window.__combatLive` (BANNON_PHASE.combatActive(): true in a pre-bell
  brawl and after the bell, false during entrances) — the same signal the
  engine uses to hold input + AI during entrances — falling back to
  __matchLive / gameState / fail-open when the signal is absent. `stats()`
  now reports the live gate values. Roam/career go through startFight + bell
  and are unaffected; creator previews were already gated off.
- Harness staging hardened: P2 AI frozen at fight state (the ~35 s live-AI
  window knocked P1 down before staging in both v1.0.0/v1.0.1 runs); the
  harness now waits for P1 to stand (engine's own getup) and re-stages.

### Files changed

- `BANNON_v150.html` — new append-only `<script>` brick before `</html>`
  (~1,180 lines, byte-identical to the .src.html copy).
- `BANNON_v150.src.html` — same brick, byte-identical.

No engine-code edits outside the brick. No deletions.
