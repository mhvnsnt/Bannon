# Part B — German Suplex on the Source Games' Native Rigs

Two side-by-side videos (VPW2 German left, KoC2 German right, 2.72 s,
VPW2 side freeze-pads after its 0.37 s move — honest timing, no speed
change), rendered on the SOURCE GAMES' NATIVE RIGS:

- (3) **Bannon German suplexes Viper, on the VPW2 native rig**
  → `videos/vpw2-rig-bannon-vs-viper.mp4` (+ `.gif`)
- (4) **Neville (PAC, retro NXT) German suplexes Ronye/Kanye, on the
  KoC2 native rig** → `videos/koc2-rig-neville-vs-ronye.mp4` (+ `.gif`)

No L/R flip (the mirror question is still open with Mars).

## What a "native rig" is here

The VPW2 native rig is the joint set VPW2 converter v1.3 outputs
(26 joints); the KoC2 native rig is the joint set KoC2 converter
v1.2 outputs (28 joints, incl. clavicles). Each model was re-skinned
onto its native rig by bone-map weight transfer from its ORIGINAL rig
(several source bones → one native bone: weights summed, then
renormalized per vertex). No nearest-surface transfer, no procedural
stand-ins — all four models are the real ones.

## Design decisions (see WORKLOG.md for the full reasoning)

- **D1 — Joint positions from the SOURCE MODELS, not rest_bannon.**
  The Bannon REST (pelvis 0.90 m) does not fit the models (Mixamo
  pelvis 1.085 m, 2K26 1.047 m, GTA 0.945 m). A vertex rotating
  about a pivot offset by δ errs by up to 2δ·sin(θ/2) — an 18 cm
  offset means ~25 cm mesh error at 90°. So each native rig is built
  at its model's anatomical joint positions, and the RESTs use the
  Bannon REST's stance directions with lengths measured from the
  native rigs — with per-segment spine this time (fixes the previous
  lane's "refinement owed": spine segments 1.36/0.61/1.15 → 1.00).
- **D2 — ONE rig STRUCTURE per video, instantiated per model where
  skeletons differ.** Video 3: Bannon + Viper share the Mixamo
  skeleton exactly → one VPW2 rig serves both exactly. Video 4:
  Neville (2K26, 1.99 m) vs Ronye (GTA, 1.84 m) differ by 15 cm
  height, 10 cm pelvis height, 7 cm shin — one shared set of joint
  positions would leave 7–12 cm pivot offsets (≈17 cm mesh error
  at 90°). So the KoC2 rig structure is instantiated per model
  (Neville at 2K26 positions, Ronye at GTA positions); clips
  converted per character via `--rest`/`--rest2`, as the previous
  lane did. This deviates from the literal "one rig / one REST for
  video 4's pair" in the task text, in favor of the task's own
  verification criteria (true proportions, no mesh error).
- **D3 — Rig structure.** VPW2 (26 joints): Hips, Spine, Spine1,
  Spine2, Neck, Head, Shoulder_L/R, Arm, ForeArm, Hand, Finger (ONE
  bone per hand — all 5 fingers move as a unit; source curl is
  0–5°), Hip_L/R (undriven connector), UpLeg, Leg, Foot (ankle→sole),
  Toe (sole→tip). KoC2 (28): same + Clavicle_L/R (driven as generic
  Shoulder — clavL lies on the chest→shL line so the swing is
  ~exact) and Shoulder_L/R (undriven, rigid with clavicle).
- **D4 — Weight transfer = bone-map sum + renormalize.** Per-mesh
  overrides replicate the previous lane's 2K26 costume fixes
  (wristbands → Hand only, kneepads → Leg only, underwear drops
  `vector`, orphans → Hips). 2K26 fingers map to the single native
  Finger bone (no offset-lever problem: Finger bone head is AT haL,
  unlike 2K26 F3 heads).

## Measured segment lengths (evidence/joints_*.json)

- **vpw2 (Mixamo):** spine 0.0884/0.1031/0.1184/0.1330/0.0767
  (total 0.520), thigh 0.4745, shin 0.4856, upperarm 0.2343,
  forearm 0.2337, palm/finger 0.0789, sole 0.1212 (Bannon) /
  0.0811 (Viper), toe 0.2319 (Bannon) / ~0.19 (Viper).
- **koc2_2k26 (Neville):** spine 0.0654/0.1349/0.1349/0.2259/0.1354
  (total 0.697), thigh 0.4365, shin 0.4848, upperarm 0.2820,
  forearm 0.2810, palm/finger 0.1187, sole 0.0653, toe 0.3055.
- **koc2_gta (Ronye):** spine 0.0212/0.1706/0.1129/0.2485/0.1131
  (total 0.666), thigh 0.4065, shin 0.4130, upperarm 0.2742,
  forearm 0.2592, palm/finger 0.0907 (L/R avg), sole 0.0975,
  toe 0.2273.

## Rig verification

- Rest renders IDENTICAL to the source models for all 4 (eye-checked).
- Pose test (elbow 90° / knee 90° / spine 20° / shoulder 45° /
  finger 30° / toe 30°, parent-relative posing): Bannon, Neville,
  Ronye CLEAN. Viper had wire spikes — see below.
- All character-vertex weights sum to 1.0 (the "42 verts off 1.0"
  were one unweighted Icosphere mesh the Blender importer creates,
  invisible in renders, removed by the driver's import).

### Viper's fused fingers — source defect, fixed

Viper's SOURCE mesh fuses the fingertips to the thigh at a contact
patch (~19 verts/hand, weighted ~0.94 to the thigh). When the arm
bends, the fused triangles stretch into 0.3 m wires. Confirmed
pre-existing in the source (same 19 verts, same weights, same
finger+thigh edge-neighbours in `VIPER.glb`); Bannon's mesh does not
fuse. Fix (face-level separation, from the clean pre-fusion GLB):
every mixed face (both hand-side and leg-side verts) got its leg-side
vertex duplicated for that face only, jittered 0.5 mm toward the hand
side, weighted Finger_L/R 1.0 — 49 mixed faces, 70 duplicates, no
triangles deleted (no holes). Two traps found on the way: (1) the
glTF exporter merges coincident vertices, averaging weights; (2) the
first weight pass landed on `neutral_bone` (unweighted-vertex
fallback) — reassigned by Y sign (29 L + 41 R). Verified by
measurement (stretch diagnostic: 25 triangles at ratio > 5, worst
97×, → 3 triangles at 5.2–5.7×, all normal elbow-crease skin) and by
eye (pose2 render + zoom: no wires). Pre-fix GLB kept as
`rigs/viper_vpw2_prefusion.glb`. Note: the previous lane's real-model
videos (original Mixamo rig) would show the same wires on Viper —
this is a source-model defect, not a Part B regression.

## RESTs

- `rest_vpw2.json` (pelvis 1.137, head 1.641, leg 1.081, arm 0.626,
  torso 0.520), `rest_koc2_2k26.json` (pelvis 1.042, head 1.721, leg
  0.987, arm 0.800, torso 0.697), `rest_koc2_gta.json` (pelvis 0.972,
  head 1.622, leg 0.917, arm 0.715, torso 0.666). Per-segment spine.

## Driver (part-b copy of render_clip_blender_v3.py, extended)

- `build_bone_map` 'vpw2'/'koc2' (near-identity; koc2 Shoulder →
  Clavicle_L/R); `detect_kind` by bare Hips+Finger_L (Clavicle_L →
  koc2); toe-based facing (native Foot bones point DOWN, so
  foot-based facing is degenerate); Finger_L/R posed 1:1 from
  (haL→fiL); Foot/Toe posed 1:1 from (ankL→ftL)/(ftL→toL); per-kind
  validation segments; CHILD Hand→Finger; Finger_ prefix guard
  (4-part generics only); Finger_L/R in the apply order. Original
  mixamo/2k26/gta paths untouched (kind-guarded).
- Driver test (3 frames, VPW2 video 3): kind vpw2 both, facing
  fwd=(1.0,−0.02,0), geometry lengths exact, IK clamps 0/88 + 1/88,
  shared dz 0.0000, waistlock → lift reads correctly.
- **Toe ratio 1.92/2.86 is a glTF leaf-length artifact, not a
  proportion error:** glTF stores no bone lengths; Blender's
  importer guesses leaf-bone length = parent-bone length (Toe ←
  Foot 0.121/0.081). The clip's ft→to is rigid at 0.232 (== the
  true Toe bone 0.2298) and Toe/Finger posing is swing-only +
  head-positioned, so the guessed length never affects the render.
  Viper Foot 1.49 is real but expected: Viper's sole (0.081) is
  4 cm shorter than Bannon's REST foot (0.121) — the D2
  shared-REST consequence.

## Clips

- VPW2 v1.3 `--pair-convert 27E8 27E9` with native RESTs, fitted
  offset 0.250 m both matchups; hand-to-belly mean 0.197 m (vpw2)
  / 0.194 m (koc2); pair lift max 0.013 m (vpw2) / 0.005 m (koc2)
  — native RESTs ground better than the previous lane's 0.069/0.042.
  Gates G1–G8: 7/8 both rigs, only G7 fails (hand-to-belly
  0.197/0.194 vs the 0.15 bar — same as the previous lane; a clip
  property, the L palm is loose while the R palm is on the belly).
- KoC2 v1.2 + chain prep + pop fix with per-rig spans re-derived
  (plateau = native REST pelvis). **Chain-prep bug found + fixed:**
  the flip detection used ABSOLUTE head-pelvis thresholds ±0.55 m,
  calibrated to the Bannon REST torso (0.785 m); the VPW2 native
  torso is 0.50 m, so the throw lift silently never applied.
  Fix: thresholds RELATIVE to the rig's torso (0.70 × the lock-up
  head-pelvis height), reproducing the original behaviour exactly
  for the Bannon REST. After the fix: vpw2 flip window f14–24
  (peak 1.52 m), koc2 f14–25 (peak 1.31 m).
- GATE: no pelvis step > 0.20 remains in any fixed clip (worst
  0.178 at koc2 P2 f155, real roll motion).

## Renders

Driver v3 (part-b extended copy), framing per matchup (video 3:
cam-dist 4.5, target-z 1.1; video 4: cam-dist 4.0, target-z 1.0).
370 frames total, all validity-checked (PIL load): 0 bad.

| Side | Frames | Completed |
|---|---|---|
| vpw2-vpw2rig (Bannon+Viper, VPW2 German) | 22 | 00:42 UTC (3 resumed from the driver test) |
| koc2-vpw2rig (same pair, KoC2 German) | 163 | 01:22 UTC (2 static copies) |
| vpw2-koc2rig (Neville+Ronye, VPW2 German) | 22 | 01:36 UTC |
| koc2-koc2rig (same pair, KoC2 German) | 163 | 04:22 UTC (146 resumed) |

Render history: the first chain (started ~00:36) finished 3 of 4
sides before the lane's agent errored at ~02:09 UTC (backend DB
pool timeout — transport error, not a task failure); koc2-koc2rig
was at 51/163. The coordinator finished the lane directly (resume
was tried twice and failed on the same DB error): run2 (03:33)
reached 146/163 before a SIGTERM; run3 rendered the last 17 frames
and exited 0. `--resume` throughout — no frame rendered twice,
none lost. Per-side logs: `evidence/render_*.log`.

Videos (also copied to the top-level `../videos/`):
- `videos/vpw2-rig-bannon-vs-viper.mp4` (1920×540, 60 fps, 2.72 s,
  356 KB) + `.gif` (403 KB)
- `videos/koc2-rig-neville-vs-ronye.mp4` (1920×540, 60 fps, 2.72 s,
  442 KB) + `.gif` (467 KB)

## Verification (frame checks at t=0/0.5/1.5/2.7s)

Evidence: `evidence/check_{vpw2-rig-bannon-vs-viper,
koc2-rig-neville-vs-ronye}_t{0.0,0.5,1.5,2.7}.png` + contact sheets
`evidence/contact_*.png` + KoC2-side close-ups
`evidence/side_koc2-{vpw2rig,koc2rig}_t*.jpg` — all 8 SBS frames
eye-checked by the coordinator.

| Check | Video 3 (VPW2 rig) | Video 4 (KoC2 rig) |
|---|---|---|
| t=0 waistlock from behind, contact, feet planted | PASS both sides | PASS both sides |
| t=0.5 receiver travels OVER (KoC2 bridge apex) | PASS — bridge reads clearly | PASS — bridge reads clearly |
| t=1.5 bridge pin holds, receiver coming down | PASS | PASS |
| t=2.7 release, both on the ground | PASS | PASS |
| No spikes / blades / rods / wires, any frame | PASS — incl. no wires at Viper's hands (fusion fix holds) | PASS |
| True proportions, no squash | PASS | PASS |
| Joints the source drives moving (wrists, fingers as a unit, ankles, feet, toes, clavicles, spine) | PASS — feet point, single Finger bone curls with the hand, spine arches in the bridge | PASS |

## Honest limits

- G7 (hand-to-belly) fails on both VPW2 conversions (0.197/0.194 m
  vs the 0.15 bar) — same as the previous lane; the L palm rides
  ~8 cm off the belly in the source clip. The R palm is on the
  belly. This is a clip property, not a rig defect.
- Viper's foot is 4 cm shorter than Bannon's REST foot (sole 0.081
  vs 0.121) — the shared VPW2 REST means his feet plant ~4 cm
  higher relative to the clip's ankle height; the driver's
  grounding absorbs it (shared dz 0.0000 in the test).
- Ronye's right-hand fingers are genuinely shorter/curled in the
  source GTA rig (wrist→tip L 0.210 vs R 0.153); the REST averages
  L/R, so his finger ratios read 0.86 L / 1.19 R — cosmetic, the
  source finger curl in the German is ~0°.
- The native rigs have ONE Finger bone per hand (all 5 fingers move
  as a unit) — the source finger curl in the German is 0–5°, so no
  visible motion is lost, but per-finger articulation is not
  possible on these rigs by construction (the source games' own
  joint sets have one finger joint per hand too).
- No L/R flip applied (mirror question open with Mars) — if he
  rules the other way, the videos re-render with flipped clips.
- The VPW2 side freeze-pads after 0.37 s (honest timing — the
  VPW2 German really is 0.37 s; the KoC2 German is 2.72 s).
