# Part A — German Suplex on the Perfected 2K26 Rigs

Two side-by-side videos (VPW2 German left, KoC2 German right, 2.72 s,
VPW2 side freeze-pads after its 0.37 s move — honest timing, no speed
change), rendered with all four models re-rigged on the WWE 2K26
universal 175-joint rig (PR #217's rig):

- (1) **Bannon German suplexes Viper** →
  `videos/bannon-vs-viper-2k26.mp4` (1920×540, 60 fps, 2.72 s,
  410 KB) + `.gif` (441 KB)
- (2) **Neville (PAC, retro NXT) German suplexes Ronye/Kanye** →
  `videos/neville-vs-ronye-2k26.mp4` (1920×540, 60 fps, 2.72 s,
  508 KB) + `.gif` (523 KB)

No L/R flip (the mirror question is still open with Mars).

## What changed per model

All four models now share ONE skeleton: the 2K26 universal
175-joint rig, copied verbatim from the Cody Rhodes reference
(`bannon-2k26-models/payload/assets/models/2k26/cody_rhodes/
default_attire.glb`, rest skin map J×IBM = identity). Proportions
live in the mesh, not the skeleton — every model keeps its true
height (Bannon 1.88 m, Viper 1.80 m, Neville 1.99 m, Ronye 1.84 m).

| Model | Source rig | Pipeline | Transfer fit |
|---|---|---|---|
| Bannon | Mixamo 58j | T-pose bake → bbox-align → universal transfer → restore true proportions → flip → strip `vector` | median 29.8 mm, p90 ~88 mm, bad-normal 25% |
| Viper | Mixamo 58j | + hand-weight fix (see below) → same | median 22.7 mm, p90 62.9 mm, bad-normal 8.8% — clean pass |
| Neville | 2K26 287j (full rig incl. H_ helpers) | Re-flip with the fixed rule + strip `vector` (no re-transfer — already on the 2K26 rig) | n/a (native) |
| Ronye | GTA ped 98j | Geometry-based T-pose (GTA bones are stubs) → same transfer chain | median 27.5 mm, p90 91.2 mm, bad-normal 19.5% |

Steps (scripts in `part-a/`, shared tools in `../shared/`):
1. **T-pose prep** (`tpose_prep.py`): pose arms to T via pose-bone
   matrix rotation, bake the armature modifier, strip rig +
   vertex groups, align to the Cody frame (feet at Z=0 by
   FOOT-vertex min-Z, facing glTF +Z). NO scaling — true
   proportions kept.
2. **Universal transfer** (`transfer_rig.py`, Tier 2 `universal`):
   copies the 175-joint skeleton + IBMs verbatim, transfers
   weights by nearest-surface (KD-tree + normal alignment, k=5).
   Run on a bbox-aligned copy (`align_scale.py`, per-axis
   span-match to Cody — same approach the tool's own twin mode
   uses), then weights transplanted back onto the UNSCALED mesh
   (`restore_positions.py`) so true proportions survive.
3. **Flip** (`../shared/flip_2k26.py`): rights the upside-down
   2K26 skeleton. **FIXED during this lane** — see below.
4. **Strip `vector`** (`strip_vector.py`): drops the static
   `vector` bone (joint 0 — a 2K26 converter artifact; Cody's
   M_Shoes carries 2,192 verts weighted to it) and renormalizes;
   only-`vector` verts reassigned to the nearest deformable joint
   (J_Foot/J_Toe). Post-strip: `vector` verts = 0 on all models.

## Defects found and fixed

### 1. The flip bug — 46 mid-name bones never mirrored (BLOCKER)
`flip_2k26.py`'s L/R test (endswith `_L`/`_R` only) MISSED 46 bones
with mid-name side markers (`*_L_stub`, `H_*_L_1/_2/_3`,
`H_Elbow_*_tw01/02`, `H_*_L_OS1/OS01/OS02`). The leg ones stayed on
the WRONG side — J_Toe_L_stub sat 0.457 m from its foot, on the
opposite side, with a 0.41 m tail instead of ~0.12 m. Verts weighted
to the stubs got swung into 0.8 m spikes when the foot rotated.
**This defect was in the previous lane's videos too** (rods at
Viper's hand f1, out of his hip f15 — misattributed to Bannon's
dreads) and in EVERY flipped 2K26 GLB, including the Bannon-side
Locomotive lane's models (same script, same bug — FLAG TO PARENT).
FIX: the side test now also accepts `_L_`/`_R_` (both underscores —
safe against `_Ring`, `_RBF`, `_Root`, `_Lat`/`_Leg`; verified over
all 175 joints: 67 L + 67 R + 41 center, none both). Verified:
stubs now 0.253 m from the foot on all four models; Neville
new-flip vs old-flip differs in exactly the 26 wrong-side bones and
nothing else; smoke re-render clean.

### 2. Viper's source hand weights — 39 verts on the thigh bones
The ORIGINAL `VIPER.glb` weights 39 hand verts to the THIGH bones.
The T-pose bake rotates only the arms, so those verts stayed at the
arms-down hand position and their triangles stretched into rods at
rest. FIX: `fix_viper_weights.py` renames the 39 UpLeg joint slots
to the same-side Hand joint in a COPY (original untouched), then the
full pipeline re-ran. Rest + pose renders clean.
(Related: Part B independently found Viper's fingertips FUSED to
the thigh in the source mesh — a separate defect, fixed there.)

### 3. Bannon's "boot spike" — a shadow, not mesh
The black spike from the raised boot in the pose render is the
boot's SHADOW on the ground plane (diag: no verts >0.29 m from a
bone in the full pose). No fix needed.

### 4. Finger bones — measured, NOT a defect
The previous lane excluded 2K26 fingers from driving ("bone heads
offset 0.26 m from fingertips"). Measured on the FIXED flip, the
finger chain is anatomically correct (Wrist→F0 0.042, F0→F1 0.073,
F1→F2 0.041, F2→F3 0.027, F3→stub 0.031 m; total 0.177 m). The
0.26 m offset was a SYMPTOM of the flip bug. Driver v3 keeps
fingers rigid for this lane (source finger motion in the German is
~0–5°, invisible); enabling 2K26 finger driving is a small, safe
follow-up for the clips lane.

## Clips (one conversion serves BOTH matchups)

- **REST reused:** `rest_2k26.json` matches the flipped 175
  template exactly on all limb segments (thigh 0.436, shin 0.485,
  upper arm 0.282, forearm 0.281, hip width 0.214, shoulder width
  0.326 — diff 0.000). No new REST needed.
- **VPW2 v1.3** (`--pair-convert 27E8 27E9`): 22f, 0.3667 s.
  Fitted offset 0.250 m; hand-to-waist-center mean 0.172 m; pair
  lift max 0.006 m. Gates G1–G8: 7/8 PASS — G7 fails
  (hand-to-belly 0.177 m vs the 0.15 bar) but fails for ALL THREE
  rig configs (2K26 0.177 / Mixamo 0.187 / GTA 0.219), so it is a
  pre-existing v1.3 property (fit at the 0.25 m
  no-interpenetration floor), not a Part A regression. The unified
  2K26 pair is the BEST of the three.
- **KoC2 v1.2** (move 3491, motions 7641–7646): 6 phase clips,
  chain prep 161 keys / 2.72 s. P1 phases BYTE-IDENTICAL to the
  previous lane's (max|diff| = 0.0); P2 differs by up to 0.20 m
  from the GTA-REST version (expected — REST proportions). Pop
  fix spans re-derived for the 2K26 REST pelvis (plateau 1.047,
  was GTA 0.945): P1 max step 0.777→0.113, P2 0.777→0.148, worst
  remaining 0.148 m < 0.20 gate.

## Renders

- Driver v3, framing per matchup (m1: cam-dist 4.5, target-z 1.1;
  m2: cam-dist 4.0, target-z 1.0). 370 frames total (22+163+22+163),
  all validity-checked (PIL load): 0 bad.
- Rendered in 4 runs across 2 runtime restarts (run2 killed after
  1h39m at m2_koc2 41/163; run3 killed cleanly after 2 frames to
  re-launch as a tracked session; run4 completed, exit 0, ~66 min).
  `--resume` throughout — no frame rendered twice, none lost.

## Verification (frame checks at t=0/0.5/1.5/2.7s)

Evidence: `part-a/frames-check/m1_t{0,0.5,1.5,2.7}.png`,
`m2_t{0,0.5,1.5,2.7}.png` — all 8 eye-checked.

| Check | m1 Bannon vs Viper | m2 Neville vs Ronye |
|---|---|---|
| t=0 waistlock from behind, contact, feet planted | PASS both sides | PASS both sides |
| t=0.5 receiver travels OVER (KoC2 bridge apex) | PASS — bridge reads clearly | PASS — bridge reads clearly |
| t=1.5 bridge pin holds, receiver coming down | PASS | PASS |
| t=2.7 release, both on the ground | PASS | PASS |
| No spikes / blades / rods / wires, any frame | PASS — flip fix holds through the full clips | PASS |
| True proportions, no squash | PASS | PASS |
| Joints the source drives moving (wrists, ankles, feet, toes, spine) | PASS — feet point, hands grip, spine arches in the bridge | PASS |

## Honest limits

- G7 (hand-to-belly 0.177 m vs 0.15 bar) — pre-existing clip
  property, best of the three rig configs; the left palm rides
  loose in the source pose.
- The VPW2 side freeze-pads after 0.37 s (honest timing — the
  VPW2 German really is 0.37 s). Its frozen end pose reads as a
  tangled pile at small size; same as the previous lane.
- Characters are 30–50% of frame height (small on phone) — same
  framing as the previous lane.
- VPW2 tucks Ronye's head hard under his hoodie at lock-up
  (source pose); Bannon's dreads are rigid with his head (stick
  out when he bends). Both carried over from the previous lane.
- 2K26 fingers stay rigid with the hand in these renders (source
  motion ~0–5° in the German; the bones are correctly placed now,
  so driving them is a follow-up, not a fix).
- No L/R flip applied (mirror question open with Mars) — if he
  rules the other way, the videos re-render with flipped clips.
- Neville was NOT re-converted from .mcd (his .mcd is not on local
  disk) — the existing verified flipped GLB was re-flipped with
  the fixed rule instead. Driver v3's geometry-based posing is
  orientation-independent, so the rendered output is unaffected.
