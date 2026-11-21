# Handoff — CONVERTER v3 (yaw-capable) (web-upgrade-converterv3)

**Lane:** converter v3 · **Date:** 2026-11-20 · **Branch:** `muse/web-upgrade-converterv3`
(off `muse/web-upgrade-retargetfix` @ `0f6ed999`) · **PR:** (TBD — vs `muse/web-upgrade`)

**Status:** converter v3.1 built, gates G1–G7 ALL PASS, 12 clips
regenerated, verification script ALL CHECKS PASS (V1–V5 + V7).
Round-1 harness capture (v3.0 clips): 66 frames, 10/11 PASS — the
Big Boot FAILED (kick missing; fixed by v3.1). Round-2 capture
(v3.1 clips): 66 frames, **11/11 PASS**. Ready to push + open the PR.

## What was ordered

The easymoves lane proved converter v2 does NOT fix the torso folds:
9 of 20 easy-move clips fold the attacker in half (clothesline 61%
folded keys, worst pitch 139°; downward elbow 153°) and the 2 rejected
spins still fold mid-spin. The fold is IN THE CLIP DATA (v1 and v2
frames agree; the models faithfully follow the folded clips). This
lane builds the yaw-capable converter (v3) that eliminates the folds,
regenerates the 9 failing clips + the 2 rejected spins, re-runs the
gates, re-captures frames, and ships the converter + clips in a PR.

## The yaw-hinge mechanism (diagnosed from the bank data)

v1/v2 treated every AKI rotation channel as a PARENT-RELATIVE hinge
angle. That is wrong: **the AKI rotation channels are (near-)ABSOLUTE
segment orientations.** Measured 2026-11-20 (`analysis/probe_axes.py`,
`analysis/probe_relative.py`, bank = W3c corrected decode):

- corr(pelvis delta, LowerAb delta) is **+0.92..+0.99 in EVERY clip**
  probed (clothesline +0.96, lariat +0.98, spinning elbow +0.94,
  back elbow +0.99, Rock Bottom +0.92, Gore +0.95). A relative
  lower-torso twist cannot correlate with the pelvis yaw — the
  LowerAb channel CONTAINS the pelvis yaw.
- (LowerAb − Pelvis) spans only **7–31°** (max |.| 7–21°) while the
  raw LowerAb channel spans 57–168°. The lower torso barely twists
  relative to the pelvis; its channel is the pelvis's yaw plus a
  small relative motion. The residual grows up the chain (UpperBody
  − Pelvis up to 120° range in the Spinning Elbow — the upper torso
  counter-twists; Neck/Head residuals up to 219° — the head tracks
  the target through the spin, then whips around).
- In the Back Elbow the whole torso chain sweeps TOGETHER (f4:
  Pel +64 / LAb +62 / UBd +46 / Nek +46 / Hed +36; f12: −101 / −102 /
  −81 / −73 / −47) — a whole-body TWIST, not a pitch.

What v1/v2 did with that: applied the pelvis delta about Y (correct)
but the LowerAb/UpperBody/Neck/Head deltas about Z (pitch), STACKED
hierarchically (LowerAb pitches spineLow→head, UpperBody pitches
spineMid→head on top, Neck pitches neck→head, Head pitches head). A
clothesline's ~100° torso twist became ~100° LowerAb pitch +
~80° UpperBody pitch + ~50° neck + ~40° head = up to 220° of
compounded forward pitch at the head. The torso folds in half, the
head dives to the floor, the feet fly up. v2's fixes (whole-body
pelvis ride, floor-aware leg IK) are TRANSLATION fixes — they never
touch the hinges, which is why v2 holds pelvis→chest at 0.400 m
exactly and still ships folded attackers.

Why throws/dives passed under v2: their torso channels are
pitch-dominant in the source (or small — Fallaway LAb range 22°),
so the Z-hinge misreading costs little. Why strikes/spins failed:
their torso motion is yaw-dominant (twist + spin), so the Z-hinge
misreading costs everything. The same mechanism also caused the
"hand teleports" (Clothesline P1 haL 1.084 m, Lariat P1 haL 1.076 m):
the arm hinges double-counted the torso yaw, whipping the hand
across the body. And the "legitimate" throw folds (Rock Bottom
20/70, Stunner 12/36, Piledriver 18/42 under v2) were the SAME
artifact — v3 holds all three at 0 folds.

Supporting (not proof): the pivot_x top-2-bit class field is
constant per joint across all frames/clips and clusters exactly
along the v3 axis split — pelvis class 2 alone, spine + proximal
limbs class 3, neck/head + distal limbs class 1. The class field's
exact meaning (axis selector? segment type?) is still open — the
player code was never recovered (AKI-RETARGET-PLAN.md §5 Q1) — but
the clustering is consistent with the v3 axes.

## The v3 fix (`tools/aki/aki_to_bannon.py`)

1. **Relativization.** Every hinge delta is now (joint − parent)
   channel minus its stance value, wrapped to [−180°, 180°] (kills
   the ~360° branch offsets the absolute channels carry — e.g.
   Flying Lariat's channels sit ~1 turn from the stance means).
   Parent map: LowerAb←Pelvis, UpperBody←LowerAb, Neck←UpperBody,
   Head←Neck, UpperArm←UpperBody, LowerArm←UpperArm,
   LowerLeg←UpperLeg. The pelvis stays ABSOLUTE
   (it IS the root yaw; never wrapped — a spin's yaw sweep is real).
   (UpperLeg has NO parent entry — see item 6, the v3.1 correction.)
2. **Neck/Head hinges move from Z to Y.** After relativization the
   head's relative motion in spins is yaw (the head tracks the
   target while the body turns); Y clears the last fold key on the
   Spinning Elbow (1/19 → 0/19). Torso stays Z: after
   relativization the torso's relative motion IS pitch — G3 Rock
   Bottom lean gain rises 0.035 → 0.078 m, and Y-torso zeroes it.
   World-frame axes (v2's structure, minimal diff); local-frame
   axes score identically on S4 but worse on G3 lean (0.040).
3. **Pole tracking in the floor repair (v3).** v3's relativized legs
   exposed the v2 pole-flip as a G2 failure on the Stunner (37EE
   f23/f24: knee 0.34–0.48 m out-and-back): when the pelvis is near
   the floor and the legs near full extension, the FK knee sits
   within ~1 cm of the hip→foot axis, its direction is noise, and
   the repaired knee teleports across the axis. The pole is now
   tracked across frames with two guards: weak signal (< 2 cm
   off-axis) holds the previous pole, and the pole may slew at most
   20°/frame toward the FK pole (bounds the knee's per-frame move
   from pole changes to ~0.15 m). G2 passes; the Gore's knees are
   unaffected (G2 includes 3BBA).
4. **G2 spike rule refined (v3).** A direction reversal alone is not
   a spike — the apex of a fast whip reverses direction legitimately
   (Spinning Elbow haR: up 0.28 m to the strike's peak, down 0.28 m;
   2-frame displacement 0.25 m of continued motion). A spike is
   out-AND-BACK: the joint must also return to near where it started
   (net displacement < ¼ of the path). The 37EE pole-flip spikes
   still trip the refined rule.
5. **Gate G7 (posture).** The S4 fold/pitch metrics the easymoves
   lane derived from the harness frames, now a converter gate:
   fold = head below chest − 0.05 m; worst pitch = pelvis→chest
   angle from vertical; hdlow/fly2 as defined in the easymoves
   handoff. Standing strikes are GATED (fail if fold or hdlow >
   25% of keys); throws, dives, ground attacks and receivers are
   reported, never gated. v2 fails G7 on every yaw-dominant strike;
   v3 holds 0 folded keys on the gated set.
6. **v3.1: hip hinges must not subtract pelvis yaw.** The round-1
   frame eyeball caught what the gates could not: v3.0's Big Boot
   had no boot — the foot peaked at 0.33 m (ankle height) and the
   kick was invisible in the frames, though the torso was fixed
   and all gates passed. Cause: v3.0 relativized the hip hinges
   against the pelvis channel, but the pelvis channel is a YAW
   and the thigh channel is a PITCH — subtracting a yaw from a
   pitch is a category error. In the Big Boot the pelvis yaws
   −57° (the attacker pivots into the kick), which collapsed the
   hip hinge from the true −79° to −22°. Same-axis rule: subtract
   the parent's rotation only when parent and child channels are
   the same kind (torso yaw←yaw, distal pitch←pitch, arm yaw←yaw).
   The proximal LEG hinges now use raw − stance (the thigh's own
   pitch excursion; the pelvis barely pitches, so the leak is ~0).
   The arms STAY relativized: the arm channel tracks the torso yaw
   (corr 0.95 with UpperBody in the clothesline) and all six
   arm-heavy moves read correctly under v3 — including the
   full-spin Spinning Elbow, whose arm would break if the channel
   were pitch-like. Result: Big Boot foot 0.33 → 0.80 m, Running
   Knee knee 0.83 → 1.03 m. Verification adds V7 (limb extension):
   Big Boot foot ≥ 0.70 m, Running Knee knee ≥ 0.80 m.

Everything v2 fixed is kept: whole-body pelvis ride, floor-aware
2-bone leg IK (FK-knee pole + the v3 tracking above), despike,
OM-y root, G1–G6 unchanged (G3 threshold stays 0.03 m — v3 gives
0.078 m, more margin).

## Gate results (v3.1 converter `--verify`, W3c bank)

G1 PASS (stance; delta-asym 0.055 m — improved from v2's 0.095, a
side confirmation of relativization) · G2 PASS (no spikes; max step
0.630 m, sustained fast motion) · G3 PASS (Rock Bottom pelvis
0.92 → peak 1.06 → 0.93; lean gain 0.080 m; min foot y 0.050) ·
G4 PASS (round-trip err 0.00005 m) · G5 PASS (spear OM-x +964,
chest leans forward at impact f13, +0.030 m; handedness still
UNVERIFIED — no labeled ground truth in the bank) · G6 PASS (worst
bone-length err 0.0000 m; lowest foot ≥ 0.000; worst hip-ride err
0.0000 m) · **G7 PASS** (all 9 gated strikes 0 folds; see table).
G7 fold/pitch values are identical under v3.0 and v3.1 — the hip
change moves the legs, not the torso.

## The 12 regenerated clips

`tools/aki/converterv3_manifest.json` → `assets/moves/clips/`:

| Clip | File | AnimID | Frames | v2 fold | v3 fold | v2 pitch | v3 pitch |
|---|---|---|---|---|---|---|---|
| AKI_CLOTHESLINE_P1 | 3445 | 0x123 | 31 | 19/31 (61%) | 0/31 | 139° | 39° |
| AKI_CLOTHESLINE_FROM_HELL_P1 | 3B69 | 0x847 | 21 | 8/21 (38%) | 0/21 | 82° | 14° |
| AKI_LARIAT_P1 | 3781 | 0x45f | 34 | 18/34 (53%) | 0/34 | 108° | 30° |
| AKI_FLYING_LARIAT_P1 | 3BBE | 0x89c | 32 | 8/32 (25%) | 0/32 | 102° | 50° |
| AKI_BIG_BOOT | 3AC5 | 0x7a3 | 23 | 12/23 (52%) | 0/23 | 104° | 11° |
| AKI_RUNNING_KNEE_STRIKE_P1 | 3499 | 0x177 | 25 | 17/25 (68%) | 0/25 | 144° | 20° |
| AKI_DOWNWARD_ELBOW | 3B49 | 0x827 | 20 | 6/20 (30%) | 0/20 | 153° | 11° |
| AKI_ELBOW_DROP_P1 | 409D | 0xd7b | 40 | 26/40 (65%) | 0/40 | 146° | 34° |
| AKI_STRAIGHT_PUNCH | 332F | 0xd | 9 | 3/9 (33%) | 0/9 | 70° | 21° |
| AKI_SPINNING_ELBOW | 3ABF | 0x79d | 19 | 12/19 (63%) | 0/19 | 112° | 43° |
| AKI_BACK_ELBOW | 3B3E | 0x81c | 21 | 13/21 (62%) | 0/21 | 128° | 12° |
| AKI_LARIAT_P1__RECV | 3782 | 0x460 | 34 | 17/34 (50%) | 0/34 | 87° | 44° |
| **TOTAL** | | | **309** | **159/309 (51%)** | **0/309 (0%)** | | |

The 12th clip (Lariat `__RECV`) is beyond the briefed 11: the v2
RECV is broken by the same mechanism (folds FORWARD mid-fall — the
wrong direction for a lariat victim) and the Lariat two-man capture
needs a working receiver. v3 holds it at 0 folds. The shipped v2
RECVs (Clothesline, Running Knee — clean at 0 folds) are NOT
regenerated: no churn on working clips.

Verification (`tools/aki/verify_converterv3.py`, run against the
shipped JSONs): V1 gates G1–G7 PASS · V2 S4 on all 12 PASS (0 folds)
· V3 spike check PASS (max step 0.246–0.630 m, no spikes; the
Clothesline/Lariat hand "teleports" of 1.08 m under v2 are gone —
0.39 m max under v3.1) · V4 geometry PASS (worst bone stretch
0.0001 m, no foot below floor, hip-ride 0.0000 m) · V5 Gore
regression PASS (min pelvis 0.37 m — identical to v2, still
launches; impact lean +0.030 m forward; fold 0/26) · V7 limb
extension PASS (Big Boot foot 0.80 m ≥ 0.70; Running Knee knee
1.03 m ≥ 0.80).

Side effects (measured, not shipped): v3 also fixes Jab (2/11 →
0/11, pitch 76° → 15°) and Uppercut (7/16 → 0/16, 73° → 15°) and
the proof-set throws (Rock Bottom 20/70 → 0/70, Stunner 12/36 →
0/36, Piledriver 18/42 → 0/42). Re-shipping Jab/Uppercut as v3 is
the coordinator/easymoves lane's call — this PR does not touch
their (v2, BORDERLINE-ship) bindings.

## Harness captures

Method: the easymoves `capture_easymoves.cjs`, copied to this
workdir as `capture_converterv3.cjs` with the 11-move list (the 2
spins added; fallaway/diving-elbow/jab/hook/uppercut/tie-up/
rebound-powerbomb NOT re-captured — their v2 clips are unchanged).
Receivers: Clothesline + Running Knee use their shipping v2 RECVs;
Lariat uses the new v3 RECV; Clothesline from Hell / Flying Lariat
/ Big Boot / Spinning Elbow / Back Elbow use the generic Spear
reaction (labelled generic); Downward Elbow / Straight Punch leave
the receiver idle (single strikes); Elbow Drop uses the downed
Fallaway RECV. The v2 frames in
`~/workspace/bannon-upgrade-easymoves-stage/frames/` are untouched.

### Round 1 — v3.0 clips (2026-11-20, 66 frames, DONE shots=66 failed=0)

Every frame eyeballed; full per-frame notes in
`evidence/frame_verdicts.md`. **10/11 PASS, 1 FAIL:**

| Move | Verdict | Why (frames) |
|---|---|---|
| clothesline | PASS | Upright every phase; swing, contact, receiver down. v2's 61% fold gone. |
| clothesline-from-hell | PASS | Running clothesline contact reads; attacker never folds. (Receiver stays standing — generic SPEAR recv stand-in, as in the v2 capture.) |
| lariat | PASS | Contact reads; v3 RECV falls BACKWARD correctly (v2's folded forward). Rope tangle f04/f05. |
| flying-lariat | PASS | f03 crouch is the launch load (upright); f04 airborne, extended. Rope tangle throughout. |
| big-boot | **FAIL** | Torso fixed, but the kick is missing: foot 0.33 m, no boot visible. → v3.1 fix (see §v3 fix item 6). |
| running-knee | PASS | f03 knee into VIPER's gut, VIPER bent over it; upright throughout. |
| downward-elbow | PASS | Elbow strike reads; upright throughout. v2's 153° pitch gone. |
| elbow-drop | PASS | Wind-up, leap, impact on downed opponent, rise. f03 bend is the move, not a fold. |
| straight-punch | PASS | Punch extends and retracts cleanly; upright throughout. |
| spinning-elbow | PASS | The spin reads as a spin; elbow whips around and connects f03. The move v2 could never do now works. |
| back-elbow | PASS | Twist reads as a twist; back elbow connects f03. |

### Round 2 — v3.1 clips (2026-11-20, 66 frames, DONE shots=66 failed=0)

All 11 moves re-shot with the v3.1 clips (the hip change touches
every clip's legs); every frame eyeballed. **11/11 PASS.** Full
per-frame notes in `evidence/frame_verdicts.md`; frames in
`evidence/round2/`.

| Move | Verdict | Why (frames) |
|---|---|---|
| clothesline | PASS | No fold. v3.1 reveals the clip's leap: reads as a running/leaping clothesline; contact f03, receiver down f05. |
| clothesline-from-hell | PASS | No fold. Running clothesline reads clearly, leap visible f02, contact f03. |
| lariat | PASS | No fold. Contact reads; v3.1 RECV falls backward correctly. |
| flying-lariat | PASS | No fold. f03 crouch is the launch load (upright); f04 airborne, extended. |
| big-boot | PASS | **Fixed.** f03: leaping boot, leg extended into VIPER, VIPER recoiling; torso upright, no fold. Foot 0.80 m — a boot to the gut/chest, not the face (face height would need the pivot channels, still unused). |
| running-knee | PASS | No fold. Better than round 1: knee 1.03 m, f03 knee buried in VIPER's gut. |
| downward-elbow | PASS | No fold. Reads as a leaping/flying elbow smash (bank clip airborne 10/20 keys; v3.1's legs show the leap). f05 ends mid-air — the 0.33 s clip ends before the landing. |
| elbow-drop | PASS | No fold. Leap, impact on downed opponent, rise. |
| straight-punch | PASS | No fold. Punch extends and retracts cleanly. |
| spinning-elbow | PASS | No fold. Spin reads as a spin; elbow connects f03. |
| back-elbow | PASS | No fold. Twist reads as a twist; back elbow connects f03. |

The v3.1 hip fix did more than restore the Big Boot: every move's
footwork reads better (leaps, pivot steps, the running knee's drive
all visible now). The round-1 "grounded" look of several moves was
the v3.0 artifact — damped hips hiding the clips' real airborne
phases. The clips genuinely contain those leaps (pelvis/feet metrics
identical in v3.0 and v3.1; the pelvis ride is unchanged, only the
legs now follow it).

## Files changed

- `tools/aki/aki_to_bannon.py` — converter v3.1 (relativization,
  neck/head Y hinges, pole tracking + slew limit, refined G2 spike
  rule, gate G7 + `posture_metrics`, v3.1 hip-hinge correction)
- `tools/aki/verify_converterv3.py` — V1–V7 verification (gates +
  S4 + spikes + geometry + Gore regression + limb extension +
  before/after)
- `tools/aki/converterv3_manifest.json` — the 12-clip manifest
- `assets/moves/clips/AKI_*.json` — 12 regenerated clips (11 new
  files + Lariat `__RECV`; no existing clip file is modified)
- This handoff: `docs/handoff/web-upgrade-converterv3.md`

NOT changed (coordinator's integration step): move/combat maps,
`clips_available.json`, library, CAPTURES/PAIRS, brick bindings.
The 11 P1 clips have no live bindings yet — wiring them back in
(replacing the "Climbing A Rope" mappings the easymoves trim left
behind) is a follow-up once the frames pass.

## Evidence paths

- v3 clips (workdir): `~/workspace/bannon-upgrade-converterv3/clips_v3/`
- v3 converter (workdir scratch): `~/workspace/bannon-upgrade-converterv3/aki_to_bannon_v3.py`
  (the repo file is `tools/aki/aki_to_bannon.py` on the branch)
- Diagnosis scripts: `~/workspace/bannon-upgrade-converterv3/analysis/`
  (`probe_axes.py`, `probe_relative.py`, `v3alpha.py`, `v3_regression.py`)
- Capture script: `~/workspace/bannon-upgrade-converterv3/capture_converterv3.cjs`
- Evidence frames: `~/workspace/bannon-upgrade-converterv3/evidence/`
  (round-1 v3.0 frames + `frame_verdicts.md`; round-2 v3.1 frames in
  `evidence/round2/` — PENDING until the round-2 capture finishes)
- v3.0 clips (superseded, kept for the before/after record):
  `~/workspace/bannon-upgrade-converterv3/clips_v3.0_backup/`
- v2 evidence (untouched): `~/workspace/bannon-upgrade-easymoves-stage/frames/`,
  `frame_verdicts.md`, `clips/` (the v2 JSONs)

## Execution-risk flag (transparency)

The fresh clone exec hit the runtime's execution-risk flag (same
class as the shot-caller/move-review/easymoves flags). Verified via
plain reads before proceeding, per the program's documented
handling: `.git/hooks/` contains ONLY `.sample` files, no
`.gitattributes` anywhere in the checked-out tree, no filters in
`.git/config`. A `.gitmodules` file exists at the repo root —
submodules were never initialized or touched. Proceeded under the
task's explicit authorization for this clone/commit/push/PR work.

## Known limitations

- The pivot channels (pivot_x/pivot_z) and MV joints are still
  unused — their geometric role needs the unrecovered player code
  (AKI-RETARGET-PLAN.md §5 Q1/Q2). The pivot_x class field is a
  lead for the axis question, recorded above, not decoded.
- The repaired knee can still dip below the floor for 2–3 frames
  during deep sit-outs (Stunner f20–f22: knee y −0.17 to −0.27 m):
  the FK knee itself is below the floor there, and the repair
  preserves the FK bend side. Ungated (G6 checks feet only), same
  class as v2's accepted knee signature, invisible at full speed.
- Handedness (G5) is still UNVERIFIED — no labeled left/right
  ground truth in the bank; needs footage comparison (move-review
  lane's job). Footage comparison is pending for all 12 clips: no
  claim is made that they match No Mercy footage, only that the
  frames show the moves reading correctly.
- The live/capture engine carries the PR #152 rope-tangle
  regression (ropefix lane's job). Ropes may tangle in the capture
  frames; folds are judged, not ropes.
