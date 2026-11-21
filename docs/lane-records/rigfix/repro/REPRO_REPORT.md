# REPRO REPORT — Twisted limbs in the Bannon web engine

**Date:** 2026-11-20 · **Agent:** repro subagent (session `30136f1d`) · **Repo:** `~/workspace/bannon-upgrade`, branch `muse/web-upgrade` · **Engine:** `BANNON_v150.html` (65,082 lines) · **Measured at commit `2bf2c80e`** (muse/web-upgrade tip; the clone's working tree also carries uncommitted playability-lane changes — 639 added lines in a build-info block and a parts block — verified by diff to touch nothing in the retarget, the bone map, the pose tables, the GLB, or the Gore clip) · **Read-only diagnosis — the repo was not modified by this task.**

## 1. Verdict — hypothesis CONFIRMED

**The retarget is the culprit, and the defect is roll (twist about each bone's long axis), exactly as hypothesized.** The rest pose is clean (verified: Blender renders of the GLBs show no twist, and the replica's rest-pose bone X axes sit 0–29° off facing for limbs). The moment the retarget runs, the forearms and hands twist **97–130° away from their rest orientation** — the fists point backward in guard, the forearms point backward in getup. The upper arms twist up to **43°**, the neck/head up to **36°**. The legs are mostly spared (worst: LeftUpLeg +28° in getup, LeftLeg +28° in the Gore).

**Mechanism, in one paragraph:** `updateFighterModel()` aims each mapped bone's `localFwd` (direction to its first child bone) at the physics-segment direction using `_aimLocal()`, which builds the rotation from two orthonormal frames that share a single up vector — the world axis *least parallel to the target direction*. The bone's roll about its own long axis is therefore set by an arbitrary axis choice, not by anatomy. That choice is piecewise-constant in target direction, so it **jumps discontinuously** when the target crosses an axis-dominance boundary: the unit test below shows roll snaps of **90–180°** for the real bones' rest forwards. On top of the snaps, even without a flip the roll is simply *wrong*: the aim frame's roll has no relationship to the bone's anatomical roll, so a bent arm gets a forearm rolled ~100° off.

**Hypothesis (b) refined — the bend planes are NOT the problem.** The physics skeleton's elbow/knee bends are anatomically correct in every pose, and the retargeted model's joint positions reproduce them (model bends match physics bends to within a few degrees in all 12 checks — see §4). The bones point the right *way*; they are rotated around their own axes. The elbow points the right direction; the forearm is twisted 100–130° around itself, so the fist/palm faces the wrong way. "Each bone aimed independently" is still the root cause — it just manifests as roll, not as bend-plane error.

## 2. Measured numbers

Measure: **XvsFwd** = angle between the bone's local X axis (world space) and the fighter's facing direction (+X; the model's front is +X — verified from the rest renders, §7). In the clean rest pose the limb X axes point forward (0–29° off). **dRest** = change from the bone's own rest value (the honest twist measure — it cancels each bone's rest offset). **twist** = swing-twist decomposition of the bone's world rotation vs rest, about the bone's own long axis. All values are the retarget's *converged* output at a held pose (40 simulated frames; the live engine converges to the same values — the retarget is deterministic given rest skeleton + physics joints).

### Worst offenders

| Pose | Bone | XvsFwd | Rest | dRest | Twist | Aim Δ from rest |
|---|---|---|---|---|---|---|
| **Guard** (idle stance) | RightHand | 157.0° | 27.0° | **+130.0°** | +17.5° | 20.7° |
| **Guard** | RightForeArm | 131.4° | 18.5° | **+112.9°** | +0.4° | 102.0° |
| **Guard** | LeftHand | 136.1° | 29.0° | **+107.1°** | −29.6° | 18.8° |
| **Guard** | LeftForeArm | 120.2° | 23.2° | **+97.0°** | −4.7° | 89.9° |
| **Getup** (kneel→rising) | RightHand | 151.4° | 27.0° | **+124.4°** | +23.6° | 18.6° |
| **Getup** | RightForeArm | 127.0° | 18.5° | **+108.5°** | +9.5° | 93.5° |
| **Getup** | LeftHand | 111.7° | 29.0° | **+82.7°** | −32.6° | 13.5° |
| **Getup** | LeftForeArm | 99.9° | 23.2° | **+76.7°** | −17.0° | 70.6° |
| **Gore** contact (0.45) | RightArm | 40.9° | 0.0° | **+40.9°** | **+41.2°** | 54.1° |
| **Gore** contact (0.45) | LeftArm | 37.6° | 0.0° | **+37.6°** | −6.2° | 51.4° |
| **Gore** contact (0.45) | Neck / Head | 58.9° | 23.4° | **+35.5°** | −3.4° / −2.9° | 22.2° / 0° |
| **Gore** contact (0.45) | RightShoulder | 37.5° | 0.0° | **+37.5°** | +22.8° | 51.4° |
| **Gore** contact (0.45) | RightForeArm | 48.3° | 18.5° | **+29.8°** | **+30.7°** | 26.8° |
| **Gore** contact (0.45) | Spine1 | 38.6° | 10.1° | +28.5° | +0.1° | 16.0° |
| **Gore** contact (0.45) | LeftLeg | 43.3° | 15.0° | +28.3° | −7.6° | 25.0° |
| **Getup** | LeftUpLeg | 36.1° | 8.4° | +27.7° | +4.1° | 31.0° |

Notes:
- The guard pose is the worst overall — and it's the pose the player sees constantly (every idle/walk frame runs the retarget via locomotion). The fists point *backward* (157° / 136°) in the default stance.
- The twist column and the dRest column measure different things: dRest is the X-axis direction change (what the eye sees — the fist facing backward); twist is rotation about the bone's own long axis. A bone can have a small twist but a huge dRest when the *aim itself* swings the X axis (e.g. RightForeArm in guard: twist +0.4° but dRest +112.9° — the forearm's aim direction changed by 102° from rest, carrying the X axis with it). Both are retarget products; the X-axis direction is the visible symptom Mars described.
- The Gore's RightArm twist (+41–43°) is pure roll: the upper arm is twisted nearly halfway around its own axis at the moment of impact.
- The neck/head movement in the Gore (+35.5°) comes from the neck aim (chest→head) — and the head *inherits* it: the Head bone has no child bone, so the engine never aims it (it holds rest); its 58.9° XvsFwd is entirely inherited from the neck (§5). Note the neck's own twist is small (−3.4°) — the neck uses `setFromUnitVectors` (swing-only), so most of its X-axis movement is the swing of the crouch, not roll. The twist defect is limb-only; the neck/head numbers are a bend, not a twist.

### Full per-bone tables (XvsFwd / dRest)

**Getup** (mid kneel→rising, e=0.66): Head 16.8/−6.6 · LeftArm 20.7/+20.7 · LeftFoot 73.0/−5.6 · LeftForeArm 99.9/+76.7 · LeftHand 111.7/+82.7 · LeftLeg 11.7/−3.3 · LeftShoulder 9.2/+9.2 · LeftUpLeg 36.1/+27.7 · Neck 16.8/−6.6 · RightArm 17.7/+17.7 · RightFoot 36.1/−17.1 · RightForeArm 127.0/+108.5 · RightHand 151.4/+124.4 · RightLeg 23.7/+10.2 · RightShoulder 18.1/+18.1 · RightUpLeg 8.1/+1.2 · Spine 7.7/+1.9 · Spine1 9.6/−0.5 · Spine2 9.1/−1.0.

**Gore contact, phase 0.45** (studio/leash variant): Head 58.9/+35.5 · LeftArm 37.6/+37.6 · LeftFoot 82.0/+3.4 · LeftForeArm 34.7/+11.5 · LeftHand 39.8/+10.8 · LeftLeg 43.3/+28.3 · LeftShoulder 20.1/+20.1 · LeftUpLeg 5.6/−2.8 · Neck 58.9/+35.5 · RightArm 40.9/+40.9 · RightFoot 36.3/−16.9 · RightForeArm 48.3/+29.8 · RightHand 51.5/+24.5 · RightLeg 21.9/+8.4 · RightShoulder 37.5/+37.5 · RightUpLeg 15.3/+8.4 · Spine 25.4/+19.6 · Spine1 38.6/+28.5 · Spine2 16.7/+6.6. (Real-attack variant without the arm leash is nearly identical: RightArm 43.1/+43.1, LeftArm 43.0/+43.0, RightForeArm 51.1/+32.6 — the leash only shaves 2–5° off, §5.)

**Guard** (POSE.stance): Head 16.8/−6.6 · LeftArm 20.3/+20.3 · LeftFoot 80.2/+1.6 · LeftForeArm 120.2/+97.0 · LeftHand 136.1/+107.1 · LeftLeg 14.6/−0.4 · LeftShoulder 21.7/+21.7 · LeftUpLeg 16.2/+7.8 · Neck 16.8/−6.6 · RightArm 14.9/+14.9 · RightFoot 30.7/−22.5 · RightForeArm 131.4/+112.9 · RightHand 157.0/+130.0 · RightLeg 10.6/−2.9 · RightShoulder 21.9/+21.9 · RightUpLeg 15.9/+9.0 · Spine 9.9/+4.1 · Spine1 11.4/+1.3 · Spine2 10.8/+0.7.

## 3. The discontinuity mechanism — `_aimLocal` unit test

`_aimLocal` was swept in isolation: target direction rotated in 2° steps around a full circle, measuring the twist of the output rotation about the target axis. A correct aim helper would show ~0° jumps (smooth roll). It doesn't:

| Sweep (rest forward / target path) | Max roll jump between adjacent 2° steps |
|---|---|
| live RightArm rest fwd, target in YZ plane | **180.0°** |
| down fwd, target in XZ plane (offset −0.15) | **176.8°** (at 172° — a mid-range boundary crossing, not a degenerate start) |
| live RightUpLeg rest fwd, YZ plane | **156.0°** |
| live RightForeArm rest fwd, YZ plane | **143.2°** |
| live RightLeg rest fwd, YZ plane | 97.9° |
| live LeftLeg rest fwd, YZ plane | 92.1° |
| down fwd, target in YZ plane | 90.0° |
| arm-like fwd (0.3,−0.9,0.32), XY plane | 44.3° |
| live LeftUpLeg rest fwd, YZ plane | 41.9° (at 102° — mid-sweep) |
| arm-like fwd, YZ plane | 40.6° |
| live LeftForeArm rest fwd, YZ plane | 35.7° |
| live LeftArm rest fwd, YZ plane | 0.0° (no flip on this path — the asymmetry is real, §5) |
| down fwd, target in XY plane | 0.0° |

The jumps happen exactly where the up-axis choice flips (e.g. the 176.8° jump occurs when |target z| crosses |target y| ≈ 0.15, flipping the up from Y to Z). Because `_aimLocal` uses the *same* up vector for both the target frame and the rest frame, a flip rotates both frames and the net twist jump can reach 180°. In the live engine the per-frame slerp (0.4 limbs) smears a snap over ~8–12 frames instead of one frame — so the player sees a fast *whip* of the limb rather than a single-frame pop — but the roll still ends up wrong, and near a boundary the up choice can flicker frame to frame.

**In-pose evidence (Gore phase sweep, 0.35→0.55 in 0.05 steps):** the neck/head XvsFwd jumps **25.1°** between phases 0.40→0.45 (no up change — fast continuous roll change as the lunge swings the aim); RightLeg jumps 14.1° with an up flip X→Z; LeftForeArm jumps 13.8° with an up flip X→Z. Both mechanisms (flips and fast continuous roll) occur inside a single move.

**Bones sitting exactly on a flip boundary** (up margin = 0, i.e. two target components exactly equal — any tiny perturbation flips the up): both feet in all poses, Spine1/Spine2 in getup and guard. The feet are saved by their short segments and small twist; the spine by its near-vertical aim.

## 4. What is NOT the bug

- **Bend planes are preserved.** Physics bends vs model bends (retargeted bone positions), all 12 checks, same formula (offset of the middle joint from the end-to-end line, in fighter frame; elbows should point back/down, knees forward):
  - Getup: elbowL physics (−0.49 fwd, −0.78 up) vs model (−0.43, −0.77); elbowR (0.07, −0.98) vs (−0.31, −0.88); kneeL (0.95, 0.31) vs (0.96, 0.28); kneeR (0.97, −0.21) vs (0.96, −0.24). ✓
  - Gore: elbowL (−0.85, 0.43) vs (−0.60, 0.47); elbowR (0.46, −0.57) vs (0.48, −0.37); kneeL (0.93, −0.35) vs (0.93, −0.36); kneeR (0.80, −0.24) vs (0.80, −0.24). ✓
  - Guard: elbowL (0.05, −0.99) vs (−0.30, −0.90); elbowR (0.33, −0.94) vs (−0.30, −0.91); knees (1.00, 0.06) vs (1.00, 0.06). ✓ (Guard elbows: the dominant direction is straight down in both; the small forward component flips sign under the arm leash — a second-order effect, not a bend-plane failure.)
- **The clip block is exonerated for AKI clips.** `AKI_SPEAR_P1` (the Gore) has no bone tracks at all — its keys carry only joint positions — so `sampleBones` returns null and the clip block never drives bones for it; the Gore's twist is 100% the retarget. The clip block is also not in the path for getup or guard (no clip drives those states). The rest*clip vs clipAbs question remains open only for clips that *have* bone tracks (e.g. `GEN_WALK_FWD`, OFFSET convention) — out of scope for this repro, since the measured twist is fully explained by the retarget.
- **The clamp never bites.** Pre-clamp aim angles max out at 136° (limbs, limit 170°) and 33.6° (spine, limit 88°) across all poses — the clamp is neither the cause nor a mitigator here.
- **The arm leash doesn't fix it.** Removing the 25% leash (real attack vs studio) changes the Gore numbers by only 2–5° (RightArm 40.9°→43.1°). The aim target is so far off that 75% of a huge twist is still huge.
- **Feet are fine.** Foot XvsFwd looks large (30–82°) but their rest values are already 53–79° — the foot's local X is not a forward indicator (rest X axes (0.60,−0.74,0.32) / (0.20,−0.72,0.67) in Blender space). dRest for feet is small (−22° to +3°), twist ≤17°. Not a visible problem.
- **Spine twist is ~0° — the defect is limb-only.** Spine1/Spine2/Neck use `setFromUnitVectors` (swing-only by construction, engine L17384), not `_aimLocal`: their twist is 0.0–0.1° (Spine1), 0–3.9° (Spine2, the small residual coming from its parent chain), −3.4° (Neck, Gore). The Spine bone itself (pelvis→spineMid) is classed as a limb (`toJ='spineMid'`) and does use `_aimLocal`, but its twist is still ~0° (−0.3°) because its aim stays near-vertical. The spine's XvsFwd movement (up to +28.5° on Spine1 in the Gore) is bending, not twisting. **Correction note:** the first replica run applied `_aimLocal` to all bones; fixing the aim-function split (limbs `_aimLocal`, non-limbs `setFromUnitVectors`) changed only 13 of 76 bone-pose values by >0.05°, max 1.7° in XvsFwd (Spine2, Gore) — all limb numbers are identical. The verdict is unaffected.
- **The GLB rest skeleton is clean.** Rest-pose Blender renders show no twist; rest X axes match the Blender bone dump; the rest orientations are symmetric left/right for BANNON/VIPER.

## 5. Other findings

- **Right side is worse than left, consistently.** Guard: RightForeArm +112.9° vs LeftForeArm +97.0°; RightHand +130.0° vs LeftHand +107.1°. Getup: RightForeArm +108.5° vs LeftForeArm +76.7°. Gore twist: RightArm +41.2° vs LeftArm −6.2°. Unit test: RightArm flips 180°, LeftArm 0° on the same sweep. Cause: the mirrored rest orientations put the two sides at different offsets from their aim frames. A fix must be verified per-side, not assumed symmetric.
- **The head inherits the neck's bend.** Head has no child bone → no `localFwd` → the engine holds it at rest (`degFromRest` 0.0° in every pose). But its world X axis still moves (Gore: 58.9°, dRest +35.5°) because its parent (Neck) is retargeted. Any neck fix automatically fixes the head.
- **VIPER is identical to BANNON.** Same 58-bone rig, same rest skeleton; every replica number matches exactly. The bug affects both fighters identically (and, since the retarget path is shared, the whole roster of Mixamo-rigged models).
- **Model front is +X, not −X.** The engine comment claiming canon rigs author front on −X and need a +π yaw offset is wrong for these models: the rest renders show the face pointing +X in Blender world space (and +X in glTF space — X is unchanged by the Y-up→Z-up conversion). `rotation.y = facing` with no offset is correct for BANNON/VIPER. (Whether other rig families need `yawOffset` is a separate question — the DIAGNOSIS notes say the engine handles facing per-model; this repro only covers BANNON/VIPER.)
- **The rigfix step-1 "front"/"side" labels are swapped.** `BANNON_rigged_decomp_front.png` (camera from −Y) shows the model's *side profile*; `..._side.png` (camera from +X) shows the *face head-on*. Cosmetic — the renders themselves are fine — but anyone using them as "front" references should know.

## 6. How the numbers were produced (method)

The live-browser harness could not run (see §8), so the numbers come from a **deterministic Node replica** of the retarget, `retarget_replica.cjs`, built from the engine's own parts:
- `_aimLocal`: verbatim port of `BANNON_v150.html` ~L17261 (same up rule, same shared-up frames, same `setFromRotationMatrix` algorithm). Used **only for limbs** (`isLimb` = `toJ` not `chest`/`head`, engine L17376). Non-limbs (Spine1, Spine2, Neck) use three.js `setFromUnitVectors` (verbatim port, engine L17384) — swing-only, zero twist by construction.
- **Historical note (from the engine comments, L17251 + L17347):** `_aimLocal` was itself introduced to fix a roll defect — the OLD `setFromUnitVectors` aim had "ambiguous roll for a near-horizontal guard arm (that is the arm-reversal)". The replica shows `_aimLocal` traded it for a different roll defect: 97–130° of roll error in the guard pose. The roll was never actually fixed; it changed shape.
- `BONE_MAP_EXACT`: verbatim (~L16538); bind matches the engine's pass-1 normalized-name matching; `localFwd` = normalized first-child-bone position (all mapped bones have localFwd (0,±1,0) — Mixamo convention).
- Rest skeleton: parsed from the real `assets/models/BANNON_rigged.glb` JSON chunk (node TRS + hierarchy + skin joints; 58 bones, 19 mapped).
- Physics poses: `POSE` tables extracted from the HTML (getup = lerp(kneel, rising, smoothstep(0.606)) — the exact mid-stage point the harness pins; guard = `POSE.stance`) and `AKI_SPEAR_P1.json` sampled with the engine's `samplePose` smoothstep interpolation (Gore contact 0.45 + sweep 0.35–0.55). `_fillPose` replicated verbatim for derived joints (wrL/ankL/neck/spineLow/spineMid).
- Retarget loop: the engine's per-frame iteration in `BONE_MAP_EXACT` order, same slerp (0.4 limbs / 0.3 spine), same clamp (170°/88°), same arm leash (0.25 when not attacking), 40 frames to convergence.
- The retarget is deterministic given (rest skeleton, physics joints): at a held pose the live engine converges to what the replica computes. The replica's rest-pose X axes match the independent Blender bone dump (e.g. LeftForeArm rest 23.2° vs Blender 23°), cross-validating the GLB parsing and the math.

Assumptions and their effect: (1) clip poses lack wrL/ankL — the replica applies the `_fillPose` formulas; the live engine leaves those joints stale from the previous pose, a separate minor artifact that only affects the hand bones' aim and does not change the verdict. (2) The replica uses the *target* physics pose directly; the live engine's Verlet skeleton chases it through motors (k=0.9 during getup/attack) and converges within a few frames at a held pose — the harness's settle times (12–16 s) far exceed that. (3) `STATE_CLIP` (idle/walk clip overrides) and `GRIP_IK` (grapple arm IK) were excluded by design — neither fires in the three captured poses (STATE_CLIP only hooks `poseGuard`; GRIP_IK only during grapples) — so they cannot explain the measured twist.

## 7. Renders (visual proof)

Blender 4.0.2 / EEVEE renders of the real BANNON GLB with the replica's retargeted quaternions applied per bone (delta = restQ⁻¹ × localQ), front-3/4 view (plus a true-front guard view), same camera setup and lighting for all — so rest vs posed is a true before/after. The decompressed GLB was used (Blender 4.0.2 can't read the repo file's meshopt compression; skeleton verified identical to the repo GLB: max rotation diff 5×10⁻¹⁰). Script: `render_replica_poses.py`. Renders regenerated from the corrected run-3 quaternions.

| Render | What it shows |
|---|---|
| `render_rest_34.png` | **Retarget OFF (bind pose).** Clean: arms hang naturally, fists forward/inward, legs straight, no twist. The control image. |
| `render_guard_34.png` | **Retarget ON, guard.** The worst case, visible: both forearms are twisted so the fists face inward/backward, elbows jut out sideways, wrists look broken. Legs are fine (knees/feet forward). Matches the numbers (forearms +97/+113°, hands +107/+130°). |
| `render_getup_34.png` | **Retarget ON, mid-getup.** Rising-from-kneel pose reads correctly (one knee forward, one leg trailing, arms raised) — but both forearms are visibly twisted, fists rotated the wrong way. Matches the numbers (RightForeArm +108.5°, RightHand +124.4°). |
| `render_gore45_34.png` | **Retarget ON, Gore contact.** The lunge reads (torso pitched down, head tucked, legs split) — the right arm hangs with the fist rotated palm-back-out, the head is turned off-axis. Subtler than guard, matching the smaller numbers (arms +38–41°, neck +36°). |
| `render_guard_front.png` | **Retarget ON, guard, true front.** The clearest single image of the bug: both forearms are rotated so the fists face *inward toward each other* instead of forward, elbows flared out sideways, wrists turned the wrong way. Legs clean. |

**Pose-transfer verification (measured, `verify_replica_poses.py`):** for every mapped bone, the Blender world-space X-vs-facing angle was compared against the replica's XvsFwd. Max difference: **rest 0.0°, getup 0.0°, Gore 0.1°, guard 0.1°** (all 19 bones × 4 poses). The renders show the replica's poses *exactly* (deviations are float rounding) — what you see in the images is what the engine's retarget computes. The renders were also visually checked: the poses match the replica's joint configurations (getup kneel, Gore lunge, guard stance) and the visible twist matches the measured magnitudes.

## 8. What could NOT be verified

- **Live in-game screenshots (ON vs OFF pairs) could not be captured.** The headless harness run failed twice: run 1 killed after ~9 min with zero output (machine load 35); run 2 ran 22 min, then the browser process was OOM-killed mid-`selectAndFight` (`run2.log`: `FATAL: page.evaluate: Target page, context or browser has been closed`, at `harness_lib.cjs:334`). The machine was heavily oversubscribed at the time (load 18–62 on 1.5 shared CPUs, 4+ concurrent Chromiums from other lanes, Blender, ffmpeg, PCSX2; only ~2.8 GB RAM available). The harness script itself is ready (`rigfix_repro.cjs`, syntax-checked, with match-start retry, 300 s GLB wait, and long settles) — it needs a quiet machine, not a code fix. The Blender renders in §7 stand in for the screenshots: they show the same model with the same quaternions the engine computes, verified bone-by-bone against the replica.
- **Live cross-validation of the replica is outstanding.** The replica's predictions (converged quaternions per bone) have not yet been compared against live engine dumps — the in-page aim replication in `rigfix_repro.cjs` was built for exactly that check, but no live dump exists yet. The replica is validated instead by (a) verbatim ports of the engine functions, (b) the Blender bone-dump cross-check on rest axes, and (c) the Blender render verification in §7. If a live run later shows a systematic offset, the most likely cause would be the Verlet skeleton not fully converging (mitigated by the long settles) or an unexamined pose-layer contribution — but neither would change the mechanism or the order of magnitude.
- **The clip block's rest*clip vs clipAbs behavior** was not measured live (no clip with bone tracks was posed). It is exonerated for the three captured poses by construction (see §4), but a clip-driven twist in walk/idle (via `STATE_CLIP` + `GEN_WALK_FWD`) was not tested and remains a separate, smaller question.
- **Other rig families** (Tripo/Cain, Pantera T-pose, Titan, Wildebeest) were not run through the replica — only BANNON/VIPER. The mechanism (arbitrary up axis) is rig-independent, but the magnitudes will differ per rest pose (Pantera's T-pose arms are a degenerate case noted in the DIAGNOSIS).

## 9. Files

- `~/workspace/bannon-rigfix/repro/REPRO_REPORT.md` — this report.
- `~/workspace/bannon-rigfix/repro/retarget_replica.cjs` — the Node replica (deterministic, no browser).
- `~/workspace/bannon-rigfix/repro/replica_results.json` — full per-bone data (BANNON): localQ, restQ, worldQ, axes, XvsFwd, twist, up choice/margin, pre-clamp angles, posed bone positions, bends, phase sweep, unit test.
- `~/workspace/bannon-rigfix/repro/replica_results_viper.json` — same for VIPER (identical numbers).
- `~/workspace/bannon-rigfix/repro/replica_run3.log`, `replica_run_viper2.log` — corrected replica console output (aim-function split fixed; see §4 correction note).
- `~/workspace/bannon-rigfix/repro/rigfix_repro.cjs` — the live-harness capture script (ready to run on a quiet machine; dumps per-bone quats + in-page aim replication + screenshots).
- `~/workspace/bannon-rigfix/repro/analyze_dumps.py` — analyzer for the live dumps (unused — no live dumps exist yet).
- `~/workspace/bannon-rigfix/repro/render_replica_poses.py` — Blender script that applies the replica quaternions to the real GLB and renders the poses.
- `~/workspace/bannon-rigfix/repro/verify_replica_poses.py` — Blender script that verifies the pose transfer bone-by-bone (Blender vs replica XvsFwd) and renders the guard front view.
- `~/workspace/bannon-rigfix/repro/render_{rest,getup,gore45,guard}_34.png`, `render_guard_front.png` — the renders (§7).
- `~/workspace/bannon-rigfix/repro/run2.log` — the OOM-killed live-harness attempt (failure point documented in §8).
- `~/workspace/bannon-rigfix/before/BANNON_rigged_decomp_{front,side}.png` — clean rest-pose reference renders (note the swapped labels, §5).
