# Bannon fix lane C — SKELETON + CLIP AUTHORITY (F3, F5, F7) — record

Date: 2026-11-23. Author: fix lane C (one worker, parallel lane).
Status: **authored + headless-proven, workspace only — NOT live, NOT in the repo.**
The live build is still stale (5,614,597 B, 2026-11-22 16:49 GMT). Done means
visible at http://132.145.194.139/bannon/BANNON_v150.html — nothing here is
done until the deploy + phone check happen.

## What was verified first (not re-authored)

- **toBannonClipFixed does NO rotation retargeting.** Read
  `bannon-animations-live/_frag_BANNON_TOBANNONCLIP_FIX.js` in full: it
  outputs root-relative joint POSITIONS only (19 joints incl. pelvis
  position) + a separate `rootMotion` array. No quaternion/rotation
  output exists anywhere in it. Rotation retargeting in the anim-live kit
  lives in the SHIM (`_frag_BANNON_ANIM_LIVE.js`, `buildThreeClip`):
  D-conjugated quaternion tracks bound to `J_*` bone names, played through
  the THREE mixer. This lane's F3 delta is therefore: make the clip's
  rotations the primary driver on BOTH clip paths (mixer + studio), fix
  the spine rows, add the pelvis — not a second FK retarget.
- **The FIXES bucket was reconciled, not re-authored.** The staged fixes
  bucket (`bannon-424-merge-prep/buckets/FIXES/`, 35 files) covers
  playability (grapple-deliver, touch-deliver, strike-window, strike
  clips, locomotion skeleton, struggle-out) and performance (9 patches +
  PWA). It does NOT touch `BONE_MAP_EXACT`, `__boneOf`, clip authority,
  the calm-state hold, or yawOffset — no overlap with this lane. The
  locomotion brick there is a skeleton proving root-motion math, not a
  retarget. This lane's splice runs AFTER both fixes splices and asserts
  their markers (`BANNON_TOUCH_DELIVER`, `BANNON_STRUGGLE_OUT`).
- **Base engine:** `bannon-424-merge-prep/combined-proof/BANNON_v150.html`
  (6,622,245 B, sha256 `0b8a058b…`, anim-live + playability +
  performance already spliced, 16/16 markers ×1).

## Defect → cause → fix

### F3 — Drive the skeleton with real rotation retargeting, incl. the pelvis; fix the spine rows
- **Seen (audit D5/D6/D7):** VIPER's walk bends him double, head at his
  knees; feet float; a wrestler lies flat while his state says "walk".
- **Cause (C3):** the retarget is an aim-only partial map — 19 bone
  segments, `J_Hips` has NO entry in either map (pelvis never rotated,
  only the container's position follows the procedural pelvis), spine rows
  skip a segment each (`J_Spine1` pelvis→spineMid, `J_Spine2`
  spineLow→chest, `J_Chest` also spineMid→chest), damped 0.4/0.3 slerp
  per frame toward an aim direction.
- **Fix, in two layers:**
  1. **Primary driver = clip rotations (real rotation copy).**
     - Mixer path: already rotation copy — verified, not re-authored.
       Test §H builds a real THREE clip from the real CDG2 clip JSON
       through the real shim: 135 tracks, all 18 retarget joints have
       `.quaternion` tracks, `J_Hips.quaternion` included, `vector`
       excluded, `J_Root` position excluded. The mixer writes these
       absolutely after the procedural update.
     - Studio path: the clip block in `updateFighterModel` already
       applies `clipBones` as `rest * clip` / absolute copy — it was
       dead on 2K only because the tracks never resolved (see F5).
       With the F5 alias it is rotation copy too.
     - `toBannonClipBones()` (new, in the brick): emits the same real
       rotations for a decoded 2K26 clip — D-conjugated absolute local
       Euler per joint, sampled as studio-format keys (default 24).
       Integration point (named, not silently wired): the anim-live
       shim's `registerAll`/`buildThreeClip` path plays 2K26 clips
       through the mixer TODAY; the emitter is for the STUDIO path
       (poseAttack/grapple sites) when a 2K26 clip needs to drive the
       studio clip block — build a studio-format clip from it and mark
       it absolute (`clipAbs=true`, copy, not `rest*clip`).
  2. **Aim retarget is now fallback-only, with fixed rows (splice E1).**
     `BONE_MAP_EXACT`: `J_Spine1` pelvis→**spineLow**,
     `J_Spine2` spineLow→**spineMid**, `J_Chest` spineMid→chest
     (unchanged, was already right); new `J_Hips` row
     (`J_Hips`/`mixamorigHips`/`Hips`, pelvis→spineLow). The brick
     marks the `J_Hips` entry spine-like (`isLimb=false`) at bind so
     it keeps the 88° spine clamp, not the 170° limb clamp.
- **Which game's real code:** the rotations are 2K26's own decoded clip
  data (quaternion tracks from the `.clips` banks, via the demo's
  D-conjugation) and the engine's own clip block / mixer. **[INFERRED]:
  2K26's own in-engine retarget path is NOT in hand** — no 2K26
  executable gameplay source or decompilation exists anywhere public
  (sourcing lane G searched web, GitHub, PWM/AuroraForge: 0 repos, 0
  code). The FK math here is Bannon's own, proven against the demo's
  bone probes to <0.01 m. It is NOT presented as 2K26's own code.

### F5 — Mixamo↔`J_` name map; clip authority until the state changes
- **Seen (audit D2):** no strike is ever seen landing; a jab from range
  does nothing; the strike's first/last ~12–18% is procedural guard.
- **Cause (C5):** `__boneOf` normalises both sides but no alias connects
  them (`mixamorigLeftArm` → `leftarm`, `J_Shoulder_L` → `shoulderl`).
  All 52 baked bone tracks per key resolve to nothing on 2K GLBs.
  Authority is time-boxed: `_clipDriveAt` + 120 ms, so at the owner's
  <1 FPS the frame gap alone exceeds the window and the clip dies
  between two consecutive driven frames. `clipFadeWeight` is 0 at phase
  0 and 1 (ease in 12%, out 18%).
- **Fix:**
  1. **Alias map (brick, runtime wrap of `window.__buildBoneNorm`).**
     `MIXAMO_J_ALIAS`, 22 entries, derived from `BONE_MAP_EXACT` +
     `MOCAP_BONE_MAP` (both already in the engine — no invented names).
     Fills missing keys both directions, never overwrites a bone the
     model owns. Already-bound models get their index rebuilt and
     their `__boneMemo` (which caches the misses) dropped.
     Measured on a stub 2K GLB (all 166 joints from
     `clip-joint-hashes.json`): **22 of 52 Mixamo tracks resolve (was
     0)**; the 30 that still miss are all finger tracks (5 × 3 × 2
     hands) — the 28-joint rig genuinely has no finger bones, so that
     is full coverage of the skeleton actually shipped. `J_` names
     still resolve directly; a Mixamo model queried with `J_` names
     resolves the other way too (test §C, 7/7).
  2. **State-based authority (brick helper + splice S1–S6).**
     `__clipDriving(f)` is true while the fighter's state is unchanged
     since the last drive, with a backstop of the clip's remaining time
     + 500 ms (a stalled state machine must not freeze the body on a
     dead clip; a foreign stamp with no backstop gets last-stamp +
     2000 ms). The six read sites (spring half-life ×2, dispatch gate,
     poseGuard gate, model pelvis-follow, pose crossfade) now call the
     helper, each with the old 120 ms / 60 ms rule as fallback if the
     brick is absent. The 12 ms higher-layer gate is DELIBERATELY
     untouched — a same-frame dedup gate, not clip authority.
     The stamp lives in a wrapper on `window.studioApplyClipPose`
     (composes with the existing paired-receiver `__owner` hook and
     the pose-counter `__bridge` hook — both forward `arguments`; the
     brick does NOT copy their flags, so neither installer is skipped).
     `playAnimClip` is also wrapped so mixer clips stamp the same
     authority (one-shot: clip end + 500 ms; loop: until state
     change). This does NOT stop/fade a finished `LoopOnce` action
     (C4/F4 — that lane's job); it only stops the procedural pose
     fighting a clip while it plays.
  3. **Fade kept, floored (brick wrapper).** Weight never drops below
     0.35 while the clip is mid-play (phase strictly inside (0,1));
     phase 0 and 1 are still 0, so a clip still starts/ends cleanly.
     `window.CLIP_FADE_FLOOR` tunes it (0 restores the old fade).
     Measured: phase 0.95 weight 0.350 (old fade 0.189); mid-clip
     still 1.0; phase 0 still 0.
- **Which game's real code:** the 52 tracks are the baked clips'
  own Mixamo rotations; the authority rule is the engine's own
  `_clipDriveAt` mechanism with the time-box replaced by the state
  the engine itself already tracks. The 120 ms window was never a
  2K26 value — it was a Bannon assumption that only holds at 60 FPS.

### F7 — Never hold bind pose as stance; apply the +π yaw correction
- **Seen (audit D7 + arms-out statue look):** calm-state non-2K skinned
  GLBs stand in bind pose, arms out, no guard, no breathing; canon
  models can show their back to the opponent.
- **Cause (C7/C8):** `_nativePose` holds the bind pose for every
  skinned non-2K GLB in a calm state; `yawOffset` is never assigned
  anywhere (one use site, zero assignments) although the comment says
  the canon batch authors its neutral front on −X and needs +π.
- **Fix:**
  1. **Bind-pose hold is opt-in only (splice E8).** `_nativePose`
     now requires `window.GLB_NATIVE_POSE===true` (was `!==false`).
     Calm states run the retarget (guard pose) for every skinned GLB,
     2K or not. The old reason for the hold (the retarget mangling
     models with reversed arms/twist) is fixed since `STABLE_LIMB_AIM`
     + the arm leash, and the hold's cost (arms-out statues) is the
     defect the owner sees. `GLB_NATIVE_POSE=true` restores the hold.
     2K models never hold (a 2K bind is a T-pose), as before.
  2. **Yaw measured at bind (brick, wrap of `window._bindFighterGltf`).**
     The model's authored front is MEASURED from its jaw + toe bones
     (world positions at bind, before any rotation is applied) and
     corrected onto the engine's assumed forward (+X):
     `yawOffset = atan2(front.z, front.x)`. A canon-batch model (front
     −X) measures +π, exactly as the engine comment always said; a
     +X-front model measures 0 (no-op). A canon-batch basename list
     (from `assets/models/CANON_MODELS.md`, Bucket E) is the fallback
     ONLY when a model has no jaw/toe bones to measure.
     `window.BANNON_YAW_DETECT=false` restores the old behaviour.
     Measured in test §F: −X-front 2K model → yawOffset 3.142;
     +X-front → 0.
- **Which game's real code:** the front direction is read off the
  model's own bones (2K rig: jaw forward of head, toes forward of
  feet — the same facts the 2K rig adapter already uses). The +π for
  the canon batch is the engine's own stated correction, now applied.

## Proof (headless, node — test_skeleton_fix.cjs)

**74/74 PASS** (run 2026-11-23, `node test_skeleton_fix.cjs`,
exit 0). Proof output `BANNON_v150.skeleton.html`, 6,649,643 B,
sha256 `db5f8678…` (base combined-proof `0b8a058b…` + 9 text edits +
1 brick). Splice rerun reproduces the identical sha; in-place
(repo-variant) run on an already-spliced engine is a no-op (all edits
SKIP, file byte-identical).

| § | What it proves | Count |
|---|---|---|
| A | Fragment loads, v1.0.0, 18 joints incl. J_Hips, fail-closed | 4 |
| B | Splice output: marker ×1, helper ×6, rows, opt-in hold, twins | 12 |
| C | Alias: 22/52 Mixamo tracks resolve on a 2K GLB (was 0); only fingers miss (30); J_ direct + reverse lookups | 7 |
| D | **J_Hips rotation tracking probe (strike):** real `sampleBones` + real `__boneOf` + the clip block's own composition — J_Hips angle 0.102 @ phase 0.25 → 0.548 @ 0.75, equals the clip value | 5 |
| E | Authority survives a 5 s frame gap in the same state; ends on state change; backstop ends it; fade floor 0.35 @ 0.95 (old 0.189); mixer stamp (one-shot + loop) | 11 |
| F | Yaw: −X→+π, +X→0, −Z→−π/2; canon fallback (BANNON/MAIME→π, VIPER→null); bind sets yawOffset=π + `isLimb=false` on J_Hips | 11 |
| G | `toBannonClipBones` on real clips — CDG2 attacker (346f), **spinebuster attacker + FK-evidenced receiver (313f, motion 50179)**: 18 joints, 24 keys, all Euler finite, J_Hips varies; bad shapes refuse | 14 |
| H | Mixer path already carries J_Hips: real shim builds CDG2 → 135 tracks, all 18 joints have `.quaternion` tracks, `vector` excluded, `J_Root` position excluded | 6 |
| I | Splice in-place mode: exit 0, byte-identical no-op, skips reported, src twin written | 4 |

## What is still gated / refused (route per item — owner redirect)

| Item | Route | Detail |
|---|---|---|
| 2K26 walk/run/idle clip (named, verified) | **FROM-SCRATCH** | No named walk/run/idle exists in the 8,167-motion join; 0x1F79 is confirmed NOT a walk (2K26 `F3C1559342931F79`, motion 26008, is a 5.18 s sequence with huge travel). The 9 already-decoded UNNAMED walk/run-shaped loop-scan candidates are the cheapest unlock — **follow-up: render/eye-check them; do NOT wire an unnamed candidate as a walk.** (Motions re-checked against the name-join table and still `name: null`: 10676, 26064, 26042, 26043, 26130, 26133.) This brick wires no locomotion clip; lane B (F1) owns that. |
| VPW2 retargeted walk/idle/run | **ALREADY-DONE (fallback, NOT the 2K26 base)** | VPW2 IK retarget built, headless-proven 53/53 (`bannon-clips-all/vpw2-ik.md`, Lane D). Staged by sourcing lane G in `G-sourcing/staged/vpw2-locomotion/`: `VPW2_1E9A_walk.retarget.json` (49f), `VPW2_1A92_idle.retarget.json` (10f), `VPW2_1AE1_run.retarget.json` (27f) + `retarget-manifest.json`. Phase-2 route only; VPW2 clips are position-only at conversion and the retarget is the fix for that. Note the converter conflict in vpw2-ik.md §1: use the batch dir (`bannon-vpw2-batch/clips/`, v3.2), not the v3.1 staging dir — the retarget refuses v3.1 inputs. This lane's Mixamo↔J_ map is the same shape of problem the VPW2 retarget solves for VPW2 clips; the two do not overlap (2K26 clips use `J_` tracks, VPW2 clips use the retarget). |
| 2K19 IDLE / BOX_IDLE | **ALREADY-DONE (stopgap only)** | Real Bannon-format clips staged by lane G in `G-sourcing/staged/2k19/` (`IDLE.json` 4 s/24 keys, `BOX_IDLE.json` 6.3 s). Stylised, never the 2K26 base walk/run. |
| Spinebuster pair (proof case) | **ALREADY-DONE, FK-evidenced** | Attacker `5A7CD27FB559D1AE` + receiver `A552E676C224761D`, motion 50179, staged by lane G (`G-sourcing/staged/2k26-priority/`). Used as this lane's grapple proof case (§G): both clips emit all 18 joint rotations with J_Hips tracking. The seam still needs its `FK_RECEIVERS['spinebuster-4']` entry (priority-2k26 §7.1) — a seam-lane step, not this lane's. Chokeslam/powerbomb pairs are corroborated only (render eye-check owed); scoop-slam has no clip at all (banks not in hand). |
| 2K26 gameplay code (grapple state machine, hit detection, input buffer, locomotion state machine, camera/bloom) | **FROM-SCRATCH** | Nothing public exists (sourcing lane G: web, GitHub, PWM/AuroraForge — 0 repos, 0 code; closest are 2K14/SvR2009/WWE'12/2K15 recomp projects for other games). The **[INFERRED]** labelling in this brick stands. |
| Facing convention (audit C10) | **OPEN — exact check named** | Two conventions for the same source data (shim `convertQ`/`convertT` vs `toBannonClipFixed` three→Bannon chain). **Settling check:** one in-engine render of CDG2 (Finn→Cass) against the demo's `boneWorld` probes (`fix-cdg_probe.json`, <0.01 m bar) — if the attacker faces the receiver and the receiver is oriented correctly, the shim's convention stands and the other is deleted; if it is 90°/180° off, the reverse. This brick picks NEITHER. |
| Finished mixer clips freezing (C4/F4) | **Other lane (F4)** | This brick stops the procedural pose fighting a playing mixer clip; stopping/fading a finished `LoopOnce` action on state change is F4's lane. |
| Locomotion clips (F1) | **Other lane (lane B)** | IDLE loop at idle, walk/run cycles — needs the gated clips above. The locomotion brick in the FIXES bucket stays a refusing skeleton until they land. |

## Landing

Push order (merge job): after the playability + performance splices
(this splice asserts their markers). Files to push are the 4 in
`MANIFEST` (NUL-delimited, repo-relative):
`tools/bricks-2k26/skeleton/_frag_BANNON_SKELETON_FIX.js`,
`splice_skeleton_fix.py`, `test_skeleton_fix.cjs`, `RECORD.md`.
The merge job runs `splice_skeleton_fix.py <merged-engine>` (in
place) after `splice_playability.py` and
`splice_performance_fixes.py`, then runs `test_skeleton_fix.cjs
<merged-engine>`. Proof output `BANNON_v150.skeleton.html` (+ twin)
stays in the workspace; it is not pushed.

## Proof still owed (live — DONE only when seen)

- Headless frames: walk cycle upright (no 90° lean), grapple/spinebuster
  hold with the pelvis turning with the torso (no square hips under a
  bent spine), strike at its contact frame showing the full clip pose,
  idle on a Tripo/canon model in guard pose facing its opponent (not
  showing its back).
- Probe numbers on the live build: `J_Hips` rotation tracking the clip
  during a strike; bone tracks resolving (non-zero count) on a 2K model
  during a strike; both feet within ~2 cm of the mat at idle.
- Live match on the phone build: CDG2 Finn→Cass firing, attacker AND
  receiver visibly moving (the standing proof bar) — which also settles
  the C10 facing check above.
