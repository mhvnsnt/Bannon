# Universal Rig — Wave 0 Gate Report

**Wave:** W0 (verify + data fix). **Branch:** `muse/web-upgrade`.
**Lanes:** h2–h2i (eight resumes across daemon restarts), 2026-11-22.
**Gate tools:** `tools/rigging/auto-rig/` pipeline (validate V1–V9, flip check,
proofset pose test, windowed clip playback, gate suite A0/A1/A2/A5/A6/A8/A9/A10/A11/V4b).
**Clip:** Reach-Chop `17926A6CD2694320`, frames 10–80, windowed (8 windows,
1-frame overlap; combiner validated identical to single-run on Vader).

Nothing in this report is called "perfected" — that word is Mars's call only.
Gate verdicts below are what the tools measured.

## 1. Verdicts

| File | Measure | Validate | Flip | Pose | Clip | Gate | Disposition |
|---|---|---|---|---|---|---|---|
| vader (VPW2 2000) | 175/175, upright, J_Head 1.776 m | V2-only* | CLEAN | PASS (Y-pose) | PASS | PASS 10/10 (A5 99.69%) | Wire-ready |
| cain_elias | 175/175, upright, J_Head 1.63 m, 1.819 m | V2-only* | hand-thigh† | PASS (X-pose, forearm 100%, shin 97%) | PASS (2.166 m, 49/49) | PASS 9/9 (A5 99.98%) | Healthy — needs identity retarget onto fixed-Cody (§3), NOT wire-as-is |
| cornerstone | 175/175, upright, J_Head 1.564 m, 1.80 m | V2-only*, V6 warning (n=26, median 165.4 mm) | CLEAN | 0 (no blades) BUT forearm 0%‡ | PASS (2.011 m, 23/23) | PASS 9/9 (A5 99.99%) | Forearm/hand re-skin in W7 (§3) |
| michiko | 175/175, upright, J_Head 1.564 m, 1.80 m | V2-only* | hand-thigh† (REAL — see §3.4) | PASS numeric (X-pose, forearm 100%, shin 93.6%) BUT posed render FAILS — severe left-side tearing (§3.4) | PASS (1.762 m, 52/52) | PASS 9/9 (A5 99.97%) | W7 weight repair / re-skin — the retarget would inherit the bad weights (§3.4), NOT wire-as-is |
| kinpo | 175/175, upright | V2-only* | FAIL (131 joints wrong side, mirrored skeleton) | 0 (no blades) BUT forearm 0%§ | (paused at 5/8 windows for renders; resumes after) | PASS 9/9 (A5 99.47%) | Full re-skin + mirror fix — NOT wire-ready |
| titan | 175 joints, INVERTED (J_Head 0.720 m) | V2-only* | — | — | — | FAIL A9 | Full re-skin in W7 (§3) |

\* V2 FAIL ONLY on all proofset runs is expected: the proofset skeletons are
not the fixed-Cody skeleton (IBMs differ by construction). V1/V3/V4/V5/V7/V9
PASS on every file; V6 medians: Cain 69.6 mm (n=49), Michiko 62.1 mm (n=56),
Cornerstone 165.4 mm (n=26, warning), Kinpo 130.8 mm (n=15, sparse).

† HAND-THIGH = diagnosed artifact on CAIN ONLY (hanging-arm rest-pose false
positive): flagged verts' centroid spans BOTH thighs (thigh verts inside
the 0.20 m wrist sphere); within 0.10 m of the wrist the hand is correctly
weighted (wrist/elbow/finger joints). Cain's posed render shows correct hand
deformation. On MICHIKO the flag was REAL — the posed render shows severe
left-side tearing from hip/torso verts weighted on finger/arm joints (§3.4).
Posed render is the arbiter.

‡ Cornerstone forearm 0.00% is the empty-mask fallback AND a real defect:
ZERO verts are dominated by J_Wrist/J_Elbow on either side (Cain: 18,782 L /
17,511 R); finger joints J_ThumbF1_L/J_IndexF1_L carry ZERO weight mass;
the clip's no-mass list holds ALL 40 finger joints + J_Wrist_R + J_Toe_L.
The elbow cannot drive the forearm mesh; fingers are rigid. The gate suite
does not catch this (A8 checks skinned-ness, not which joints drive the
mesh) — the pose probe is the evidence.

§ Kinpo's forearm 0.00% is the same empty-mask print, but the probe shows
it is fully real: J_Wrist/J_Elbow/J_ThumbF1/J_IndexF1 carry ZERO weight mass
on both sides (Cornerstone at least has 14k/16k mass on wrist/elbow). No
vert on the model is driven by a wrist, elbow, or finger joint.

A10 (no `vector` weight) + A11 (influence-complete) re-run over all 6 files
with the HEAD gate (post-#407 merge): ALL PASS — 0 verts on `vector`
everywhere; weight sums 1.0±0.01 on 100.0% of verts on every file
(37,534 / 1,000,659 / 95,386 / 1,113,551 / 1,470,372 / 1,405,476 verts).

## 2. Renders (bind + posed, eye-checked)

Posed renders use the PROBED flexion axes: Y-pose for Vader (2K26-convention
skeleton), X-pose for proofset files (Blender-frame, §3). Cycles CPU,
32 samples, 768×1024, 3/4 front view.

| File | Bind | Posed | Eye-check |
|---|---|---|---|
| vader | OK | OK (Y-pose) | PASS — full textured model, natural proportions; left elbow folds forearm across chest, left knee folds shin back, spine bends; no blades/tears |
| cain_elias | OK | OK (X-pose) | PASS — full textured biker, no crush; elbow/knee/spine flex anatomically. Minor cosmetic note: left-thigh red-trimmed panel hangs straight under knee flexion (garment piece, likely hip-weighted); clean edges, not a stretched triangle |
| cornerstone | PENDING | PENDING | (render retries in progress — box OOM kills; see §5) |
| michiko | OK | OK (X-pose) | FAIL — severe left-side tearing: vertical smear armpit-to-hip + thigh smear; left arm mangled/smeared. Bind is clean — the defect is in the skin weights, not the mesh (§3.4) |
| kinpo | PENDING | PENDING | (render retries in progress — box OOM kills; see §5) |
| titan | OK | OK (X-pose) | DOCUMENTS THE FAILURE — bind looks fine (mesh POSITION is upright; only the skeleton is inverted); posed is IDENTICAL to bind (limbs do not follow the joints — spine-only skin). Confirms the gate FAIL + W7 re-skin decision |

Renders live in the lane workdir (`universal-rig/w0-w1/renders_w0/`); they are
evidence for this report, not shipped in the PR.

## 3. Findings

### 3.1 AXIS FINDING — proofset skeletons are Blender-frame

Probed on Cain/Kinpo/Titan (numpy FK + Blender probe): the proofset
skeletons' bone axis is local Y, NOT the 2K26 convention (local X).
Elbow Y±90° → |d|=0.000 (twist); flexion is elbow X−, knee X+, shoulder X−.
Consequences: (a) the template Y-pose test is vacuous on proofset files
(twist-only); (b) 2K26 clips (authored for X-axis bones) will NOT play
anatomically on proofset files — clip-playback "no explosion" does NOT prove
correct playback; (c) posed renders need the X-pose.
**Disposition:** the healthy proofset file (Cain ONLY — Michiko is NOT
healthy, §3.4) needs an identity retarget onto the fixed-Cody skeleton (a
W1-variant job), NOT wire-as-is. Michiko needs a W7 weight repair / re-skin
first: an identity retarget would inherit the bad weights.
V2-fail + axis finding are the same fact: proofset skeletons are NOT the
fixed-Cody skeleton.

### 3.2 Skin defects found by the pose probe (not by the gate suite)

- Cornerstone: forearm/hand unweighted (see ‡ above) → W7 re-skin.
- Titan: spine-only skin (4 of 52 source joints weighted) → W7 full re-skin.
- Kinpo: mirrored skeleton (131 joints wrong side; J_Wrist_L rest x=−0.681
  vs +0.196/+0.322 on Cain/Michiko — the whole left side sits on −X) +
  sparse skin (V6 n=15) + wrist/elbow/finger joints carry ZERO weight mass
  on both sides (worse than Cornerstone) → full re-skin + mirror fix.
- The gate suite (A8 skin-complete) cannot see these; the pose probe +
  dominance probe + clip no-mass list are the evidence. Future waves:
  do not trust a gate PASS alone on skin health.

### 3.3 Vector-strip dead code (flagged, NOT fixed here)

Lane (i3b) found `retarget_named.py`'s vector-strip is DEAD CODE: `vector`
IS in `core175.json`, so the jmap builder's `if name in core_set`
(identity) fires before the `elif name == 'vector'` (strip) branch — the
strip NEVER runs. A10 is the only catch (A7 cannot see it). The tool fix
belongs to the tool owner; fixing the ordering alone would also need a
zero-row fill rule (vector-only verts would become zero rows). W0 files
carry no vector weight (A10 PASS on all 6), so W0 is unaffected; W1
handles it with a post-retarget hair-aware strip on A10-only failures.

### 3.4 MICHIKO — severe left-side tearing found ONLY by the posed render

Added 2026-11-23 (lane h5b render retry + lane h5c report fix-up).
CORRECTS the "healthy proofset" characterization of Michiko in §1/§3.1:
she is NOT healthy.

- Posed X-pose render (`w0-michiko_posed.png`, coordinator eye-checked):
  SEVERE left-side tearing — vertical smear armpit-to-hip + thigh smear;
  the left arm is mangled/smeared. The bind render (`w0-michiko_bind.png`)
  is clean — the defect is in the skin weights, not the mesh.
- Diagnosis (numpy replication of the X-pose): 11,902 torso-region verts
  move >0.2 m, dominated by left-arm joints (J_Elbow_L 2,957, J_ThumbF2_L
  2,808, J_Shoulder_L 2,657, J_Wrist_L 1,901). Worst movers are hip verts
  (rest [0.33, 0.72, 0.10]) dominated by J_IndexF2_L w=0.53, flying 1.037 m.
- Root cause: weight-assignment defect — hip/torso verts weighted on
  finger/arm joints. Missed by the 0.40 m distance-only far-weight check
  because the hand rests beside the hip in the A-pose.
- EVERY numeric gate passed Michiko (validate V1–V9, flip, pose probe,
  clip, gate suite 9/9) — only the posed render caught it. This is the
  §3.2 lesson in its sharpest form: do not trust a gate PASS alone on
  skin health.
- Disposition: W7 weight repair / re-skin. An identity retarget onto
  fixed-Cody would inherit the bad weights.
- NOTE: this is the W0 PROOFSET Michiko. It is NOT the W6 pilot
  `michiko_attire01.glb` (73j, female ref, PR #473) — that file passed
  its eye-check and is fine. Keep the two distinct.

## 4. Label refresh (this PR)

`src/data/model_sources.json` (base: head `467dac5d`, blob `53bcf5da`):
45 entries refreshed from their stale pre-re-rig labels to
`175-joint 2K26 universal (tilt-fix retarget)` (the 44 tilt-fix files from
PR #338, plus one duplicate entry — see below); 14 entries already in
universal form (Locomotive 7 + Sting 7, donor detail kept). Vader's label
is NOT touched here — it updates with the re-rigged GLB in the W1 PR. All
58 DONE paths verified present at the push-time head before the refresh
was applied (0 missing).

Note: `assets/models/2k26/the_cubist/the_cubist_vader_raw_12.glb` appears
TWICE in the live `model_sources.json` (two entries, same glb) — both were
refreshed identically. The duplicate itself is out of scope for this PR;
flagged here for the registry owner.

## 5. Notes for the next lane

- Clip playback on 1.1M-vert files needs the windowed runner
  (`tools/clip_windowed.py`, 8 windows for proofset) — the single run takes
  60–90 min wall under contention and daemon restarts kill it with no
  checkpoint. Windows checkpoint individually and resume cleanly.
- `tools/render_proofset.py` shipped with a SyntaxError (leftover docstring
  fragment from the copy it was made from); fixed this lane, plus the render
  driver now verifies PNGs exist instead of trusting Blender's exit code
  (Blender/xvfb-run exit 0 even on script failure).
- Renders OOM-kill under box contention (other lanes run 5–8 Blenders);
  retry in quieter windows; the driver skips completed files.
- Kinpo's clip was re-run windowed this lane (its old clip log held only a
  header line — the original run was killed mid-flight); the summary JSON
  is assembled by `finish_w0.py kinpo` once the clip completes.
