# Toxin (Sting) — Second Perfected Character

**Lane:** bannon-toxin-perfected. **Order:** Mars 2026-11-21 ~17:05 (second
perfected character after Locomotive) + ~17:07 (strike showcase).
**Branch:** `muse/toxin-perfected` vs `muse/web-upgrade` (PR TBD).
**Workdir:** `~/workspace/bannon-toxin-perfected/`.

## Pipeline (same as Locomotive: rig → skin → moveset → physics → verify)

Toxin differs from Locomotive at the entry point: his 7 attires were
ALREADY on the 2K26 universal 175-joint rig (Sting lane, PR #222,
commit a2414301) — but rigged BEFORE the PR #264 Euler fix. So step 1
here was re-verification, not a fresh rig. His source .mdl files carry
NO skeleton at all (0 bones), so the rig was always a pure universal
transfer (nearest-surface weights from the Cody donor mesh) — there was
no mod skeleton to replace.

## 1. Re-verification (DONE — the old rigs were buggy)

FK check (`tools/fk_check.py`) on the shipped rigged GLBs
(`bannon-sting-rig/out/`, byte-identical to `assets/models/2k26/sting/`
on web-upgrade @ 87b5a42a):

| GLB | J_Hips | J_Head | J_Foot_L | Verdict |
|-----|--------|--------|----------|---------|
| sting_havoc89_rigged.glb (old) | 1.087 | **0.398** | **2.073** | BUGGY (XYZ, upside-down) |
| cody_default.glb (PR #264 fixed) | 1.087 | 1.776 | 0.099 | CORRECT (ZYX) |

All 7 old rigs carry the Euler bug (head at knee height, feet 2 m up).
Bind renders were pixel-correct anyway (IBMs shared the error) — the
defect only shows in motion, exactly as the skinning diagnosis
(`bannon-2k-skinning/DIAGNOSIS.md`) predicted. The Sting lane's "naive
posing looks wrong (Y-down frame artifact)" was this bug.

## 2. Re-rig (DONE — all 7 attires)

Re-ran the lane's own process with the FIXED reference: Tier-2 universal
transfer (`bannon-auto-rig/transfer_rig.py universal`) with the PR #264
fixed Cody (`bannon-2k-skinning/converted-fixed/cody_default.glb`) over
the unrigged wave 3a GLBs (extracted from git `6de75a66`).
No converter fork — the fixed converter + the existing transfer script.

Transfer stats identical to the original lane (median 8.11 mm,
p90 20.94 mm, 39,223 verts/attire — all 7 attires share one geometry,
textures differ). Reference rest skin map J×IBM = identity
(max dev 0.000000). Same bad-normal warning as the original lane
(14.74% — the M_U_Acce accessory mesh sits far from Cody's body).

Outputs: `rigged/sting_*_rigged_fixed.glb` (7).

## 3. Validation (DONE)

- **FK check, all 7:** CORRECT — J_Head 1.776 m, J_Foot_L 0.099 m,
  J_Hips 1.087 m (matches the fixed donor exactly).
- **V1–V11 (`validate_universal.py`), all 7:** ALL PASS (1 benign
  warning each: V9 zero-weight set differs from the donor only by
  J_Leg_L/R — negligible blend weights on Cody, same as the original
  lane). Rest identity ≤ 1.32e-07 m. V10 donor-relative median 9 mm /
  p90 57 mm.
- **Old-vs-new diff (`tools/diff_old_new.py`, havoc89):** mesh bytes
  IDENTICAL; joint names/order IDENTICAL; joint translations identical
  175/175; joint rotations differ 133/175 (the Euler fix); IBMs differ
  (recomputed with ZYX). JOINTS_0/WEIGHTS_0 bytes differ on 7/15 meshes
  — explained by `tools/weight_diff.py`: **100% of verts keep the same
  joint set**; weight deltas are the PR #264 defect-3 fix
  (parent-redistribution instead of renormalize-after-truncation):
  mean 0.84%, p90 2.3%, max 28.5% (one jacket vert; documented loss
  range is mean 2.3%/7.7%, max 34%). The re-rig changed exactly what
  the Euler fix affects, nothing else.
- **Gate A0/A1/A2/A5/A7 (`tools/run_gate_checks.py`, the source-free
  checks from PR #264's `verify_gate.py`):** 5/7 PASS all. havoc93 +
  iquit FAIL **A2 face only** (53% / 57% skin in the face region vs
  60% min) — PROVEN INHERITED, not caused by the re-rig: the OLD
  rigged GLBs fail A2 with the IDENTICAL percentages (textures/UVs are
  byte-identical to wave 3a). Cause: Sting's face is PAINTED — the
  skin-dominance check is inapplicable to a painted face. The gate's
  painted-face N/A rule triggers only below 50% all-head skin; these
  attires sit at 53–57% face skin (partial paint), so the rule misses
  them. Wave 3a's gate copy used a 75% face-region N/A rule instead —
  gate-version discrepancy, belongs to the gate-unification work, NOT
  a model defect. A7 skin-complete PASSES 15/15 on all 7.
- **Pose test (`pose_universal.py`, fixed havoc89 vs fixed Cody):**
  moved regions match the donor (elbow 9.3% vs 7.8%, knee 8.8% vs
  7.9%, shoulder 12.4% vs 11.4%, spine 68.8% vs 68.7%; centroids
  within 2 cm). Max displacements now match Cody's (elbow 0.488 m vs
  donor 0.296 m; old buggy rig: 1.174 m — the upside-down pivot
  inflated the swing). No NaNs. The weights drive the right regions.

## 4. Renders (DONE — all look-checked by eye)

`tools/render_toxin.py` (adapted from the sting lane's `render_sting.py`,
640×853, Cycles 32 samples). Fronts: 7/7 DONE, look-checked clean
(havoc89 + vs_rich91 read by eye — fully textured T-pose, face paint
reading, no ghost geometry). Naive-posed (Blender local-X elbow 90 +
knee 90): 7/7 DONE — much better than the old rig's (old: forearm swung
across the body, boot EXPLODED into yellow shards) but NOT clean: the
elbow did not visibly flex and the boot crumpled at the ankle. Root
causes found (see §4a/§4b) — the naive renders stay as old-vs-new
comparison evidence only. Flex-posed (LBS deform, world-frame axes):
9/9 DONE (7 attires + Cody + stripped Cody), ALL look-checked clean —
elbow flexes forward, knee flexes back, boots intact on every attire.

Blender note: `/usr/bin/blender` was wiped by a VM restart mid-lane —
use the portable `~/workspace/bin/blender-4.0.2-linux-x64/blender`
with the standard env fixes (XDG_RUNTIME_DIR=/tmp/xdg-runtime,
LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/..., xvfb-run -a).

### 4a. The `vector` bone defect (FOUND + FIXED 2026-11-21 ~18:00–18:45)

The boot crumple's root cause: `vector` is skin joint 0 — a STATIC,
childless bone at the origin, parented to the scene root, NOT in the
J_Root skeleton. Nothing animates it, but the source .mcd puts most of
the SHOE skin on it (Cody donor: 76.7% of shoe weight, 89.7% of shoe
verts — the skinning DIAGNOSIS's open "M_Shoes anomaly", now PROVEN a
real defect). Verts weighted to a static bone stay at rest while the
foot moves, so the shoe folds over itself on every knee flex.
Fix (`tools/strip_vector_weights.py`): strip `vector` weight from every
vertex, redistribute proportionally to the vertex's other joints (same
principle as the PR #264 defect-3 parent-redistribution); the 17
vector-only verts (all M_Shoes) get full weight on the nearest foot
joint (J_Foot_L/R, J_Toe_L/R by 3D distance). Applied to all 7 GLBs
in place: 1,662 verts/attire stripped (M_Body 40, M_Shoes 1,574,
M_Tights 48), weight sums stay 1.0, file sizes unchanged.
Re-validation after the strip: V1–V11 ALL PASS on all 7 (V9 now lists
`vector` as unused — expected); FK still CORRECT; A7 passes 15/15 on
all 7; A2 face percentages UNCHANGED (53%/57% — inherited, §3). Pose
test on havoc89: knee flex now moves 3,806 verts (was 3,433), M_Shoes
1,283 (was 953) — the shoes follow the foot now.
DONOR PROOF (before/after, same flex pose): the UNSTRIPPED Cody donor
flex render (`renders/cody_fixed_flex.png`) shows the left boot
EXPLODED into a long blade of shards — the defect lives in the SOURCE
.mcd weights, not in the transfer. The STRIPPED Cody
(`renders/cody_stripped_flex.png`, 2,192 shoe verts stripped, same 17
vector-only) shows the boot fully intact through the same 90° flex.
This is the converter-level evidence: every 2K26 costume conversion
carries this defect until the strip lands in the converter.
CONVERTER-LEVEL FOLLOW-UP (for the toolchain owner, via the parent):
fold the vector-strip into the canonical converter so every future
transfer is clean — every 2K26 costume transfer from Cody inherits
this defect. The Locomotive lane's transfers will hit it too.

### 4b. The flex-axis finding (FOUND 2026-11-21 ~18:45)

The elbow "not flexing" was a POSE-AXIS problem, not a skinning problem:
measured on fixed havoc89, BOTH the Blender local-X pose AND the numpy
parent-frame rot_x are mostly TWIST axes on this skeleton — a 90° "flex"
moved the wrist only ~10 cm. The true flex axes are world-frame:
elbow = world Y (forearm +X → +Z, forward), knee = world X (shin −Y →
−Z, backward). `tools/pose_deform_fixed.py` poses in the native GLB
frame (NO X180 flip — the fixed GLBs are already upright; the skinning
lane's pose_deform.py flips for BUGGY GLBs and would double-flip these),
deforms by LBS, writes the deformed mesh back into a copy. Measured:
wrist (0.727,1.412,0.098) → (0.375,1.412,0.256); foot
(0.187,0.099,−0.003) → (0.187,0.599,−0.468) — full flex arcs. Flex GLBs:
`posed/` (7 attires + Cody + stripped Cody). Renders:
`tools/render_flex.py`, front-left 3/4 camera so both flexes read —
DONE 9/9, all look-checked clean (see §4 header).

## 5. Moveset (DONE — child 5a645636, verified by me)

Sting is NOT in 2K26 stock (coverage.json: NOT-STOCK, char_ids []) — no
native 2K26 moveset. Sources: Revenge AKI moveset (file 0x1f9 "[Moveset]
Sting", 486 moves decoded) + 2K26 pooled-library equivalents, ordered
per the PR #278 contract: class `wwe_2k_legacy`,
`order: ["revenge", "2k26", "procedural"]`, primary `revenge` (his real
Revenge moveset is the default; 2K26 equivalents are the switchable
alternative; procedural last, none assigned). `revenge` is a NEW source
key — no character used Revenge as a registry source before Toxin.
Output: `moveset/` (moveset_sources.json fragment in the Locomotive
shape, moveset_109_coverage.json, toxin_moveset_2k26_equivalents.json,
moveset_priority.json fragment, SOURCES.md, revenge_sting_raw.json,
fix_picks.py + v1 build_toxin_moveset.py kept for audit).
Coverage: 109 curated — Revenge 53, 2K26-lib 39, either 54, neither 55;
358: 36 pinned (finisher block 2K26 slots 38–44 = sig_1–5 + fin_1 +
fin_2 in order). Finishers: Scorpion Deathlock VERIFIED by name
(Revenge slot 367, anim 2524, named Sharpshooter; VPW2 names the same
AKI move Scorpion Deathlock, anim 3742); Scorpion Death Drop NOT in
Revenge by any name — fin_2 empty in Revenge, filled in the 2K26
source with Inverted DDT 1 (move_id 51108) as the flagged family
equivalent (exact 2K25 move-ID unverified). Stinger Splash
position-verified (Jumping Body Splash, corner running attack, slot 322)
→ sig_1. Honest gaps: no 2K23/24/25 moveset locally
(`needs_2k_moveset: true`); 15 Revenge moves with no 2K26 equivalent;
ALL clips null (Revenge clips unextracted; 2K26 clips unwired —
AnimIT mapping owed by this lane's strike child); 56 empty 109 slots
in the default source, each with a reason in the coverage file.
VERIFIED BY ME: all 5 JSONs parse; registry fragment matches the
Locomotive shape (same top keys, `wrestlers.toxin.movesets`); priority
fragment matches the #278 contract; slot 367 = Sharpshooter/anim 2524
confirmed in the raw; "Death Drop" absent from the raw (486 moves);
358 file has 36 pinned with the finisher block at 38–44. V1 pick bugs
were caught by the child on review and regenerated via fix_picks.py
(lib26 28→39, 358 pinned 27→36).
PR LANDING: new files only under
`docs/lane-records/toxin-perfected/moveset/` (fragments + evidence +
SOURCES.md) — following the #278 precedent, the registry itself is
NOT edited in this PR; the merge coordinator folds the fragments into
`assets/moves/moveset_sources.json` + `moveset_priority.json` (merge
notes in SOURCES.md). The repo's generic STRIKER `TOXIN` fill in
`roster_movesets.json` is superseded by this work.

## 6. Strike showcase (DONE — child f901812c, verified + 1 cut by me)

Mars's direct order (~17:07): Sting doing 2K26 strikes, video + frames.
AnimIT clips (PR #231, 97 landed); the 166↔175 joint mapping is the
core job (clip bones are keyed by HASH). Output: `strikes/` +
RETARGET_REPORT.md.
MAPPING RESOLVED: clip hashes are FNV-1a 64 of the bone name; the
AnimIT 166 is a STRICT SUBSET of the universal 175 (the 9 extra are
face joints: eyes, jaw, tongue, teeth); 72 bones are actually driven
per clip; the 94 undriven joints are engine-driven H_* helpers
(jiggle/twist/RBF) that ride rigidly with their J_* parents —
source-faithful, NOT bone limiting. Rest-pose correspondence is EXACT
(max rotation error 0.000002°, translation 0.000000 cm); the retarget
is a pure basis change (Mg = diag(1,−1,−1)), no fitting/IK. No flip
applies on the clip side (the upside-down issue was the OLD
converter's defect). Probe validation: posed joints match independent
Python FK to 0.00 cm worst-case. The child loads the GLB from
`rigged/` directly (never copied) so it uses the vector-stripped
weights, re-verified post-strip.
SHIPPED: 5 strikes, all PASS by MY look-check (contact sheet +
full-size contact frames + video spot-checks): left hook, right
overhand punch, overhand chop, back elbow to gut, sliding clothesline.
Video: 12.87 s, 960×540, 30 fps, H.264, 755 KB, silent (main title
2 s + 5 × title card + motion). 212 JPEG frames on disk (176 in the
video) + contact sheet + per-strike manifests + poses/camera data +
scripts.
CUT — MID KICK (parent-lane cut, 2026-11-22 ~00:15 EST): the child
marked it PASS on chest-frame FK ("foot 0.83 m in front of the chest
at 0.64 m height"). My look-check found the contact frame shows no
kick — a small foot lift, knee bent ~90°, body in a stumble lean —
and my world-space FK re-check (`clip_fk.py`, clip 08DB847A3CFCA4A5)
proved it: at f32 the right foot is 63 cm BEHIND the hips (world
−Z), max +13.7 cm forward over the whole window. The chest-frame
"forward" pointed sideways/backward on a torso twisted ~90° — the
same trap as the hips-frame lesson, made in chest-frame. CUT, not
faked: the video + contact sheet were re-assembled without it
(`assemble_video.py` edited, re-run, re-verified: 12.87 s, 5 strikes,
clothesline renumbered to STRIKE 5); the 05 frames + segment stay on
disk as cut evidence; RETARGET_REPORT.md updated (§4/§5/§6/§8/§9).
Other cuts (child's, all verified by world-space FK + probe renders):
left straight punch (no fist — reversal flail), uppercut (downward
swipe), running forearm (not cleanly visible solo), right elbow to
head (hips-frame artifact), kick to supine head (foot never leaves
the ground), knee strike (none in the 97). Pooled VPW2/KoC2/2K24/2K25
library is the documented follow-up source for the missing strikes
(different skeletons — needs the anim-real-models converters).

## 7. Match verification (DONE — child 86647b9c, 14 runs, final run 14 completed)

Wire the fixed GLBs driving under Bannon's physics in a real match
(internal proof only — the Toxin vs Locomotive SHOWCASE match is the
separate match lane's deliverable; no showcase video from this lane).
Route: VM Playwright against a staged build (local Chromium is blocked
by the sandbox proxy; the VM route is proven). Adapts the Locomotive
lane's `gates/playtest_loco.cjs` (P1 = TOXIN, P2 = BANNON; PREVIEW
checks sting_havoc89.glb, mapped >= 19, procedural seg hidden). Honest
scope: the fight-time moveset is MOVESET_DB (the generator's STRIKER
fill) — this verifies the RIG + PHYSICS, not the new moveset data (all
clips null).
Full record: `gates/REPORT.md` (verified by me: run-14 JSON log
numbers + 4 screenshots look-checked + the reach regex corroborated
in the Locomotive lane's engine copy).
**ROSTER PASS, PREVIEW PASS** (15 skinned, mapped 19, no procedural —
all 14 runs), **MOVE PASS** (2.93), **STRIKE close-range PASS**
(FIRE JAB dmg 87.9 / hp −41.0; LEO CROSS dmg 330.8 / hp −155.8),
**GRAPPLE close-range PASS** ([grab], two runs), **NOFROZEN PASS**
(16 run-14 screenshots look-checked — the model articulates through
the jab, the cross lunge, the grapple clinch, and movement).
**STRIKE/GRAPPLE real-rules FAIL — base-engine, not Toxin:**
(1) the reach regex (`BANNON_REACH` requires the shoulder name to
*end* in `shoulder`/`arm` + L/R with no underscore; `J_Shoulder_L/R`
never matches, so punch scale clamps to the 0.78 floor — reach 1.13,
ceiling ~1.23, and every lunge/band strike at 1.31–1.70 is a
guaranteed range whiff; hits every 2K26 character, one-line fix);
(2) the rollup pin + no-exit `down` (`VULNERABLE` includes idle+walk,
the 33 ms `BANNON_PINS` tick rolls up anyone within 1.30 regardless
of AI, `rollup()` sets `down` without ragdoll and the only getup path
requires ragdoll); (3) the hit-window skip at ~2 fps (`registerHit`
only fires at attack phase 0.42–0.58; at ~2 fps the attack is 1–3
frames, so the window is usually jumped over — 2 calls / 15 taps,
runs 6–8). **FINISHER BLOCKED, not proven** — P1 was pinned before
every finisher phase (READY indicator lit, momentum 100, tap never
fired while down). The Locomotive lane hit the identical failure mode
on the same build, corroborating that the blockers are in the base
engine, not in Toxin's rig. Caveats: base build is the loco-test
build (Nov 22 00:19); live has no sting references; the close phase
ran under modified rules (pinfall disabled, verified, re-enabled
after); environment ~2 fps. Bonus findings for the engine/arena lanes:
the run-in system works (JUDAS_MESSIAH ran in at the near-fall in run
13); the fight backdrop/apron read "RAW 2K" (fake 2K labels on a
Bannon arena — arena lane); the VS plates overflow the 412 px
viewport.

## 8. PR contents (planned)

- 7 fixed GLBs replacing `assets/models/2k26/sting/*.glb` in place
  (same paths — Toxin is already wired as MAIN, havoc89 default; no
  wiring changes expected). These include the vector-strip fix.
- Moveset files from the moveset child (registry additions) — align
  with the PR #278 contract at assembly (moveset_priority.json:
  order[0] = default, rest = switchable alternatives, procedural
  always last as marked Legacy; 358 slots never renumbered).
- Renders (23: 7 front + 7 naive-posed + 7 flex-posed + Cody flex +
  stripped-Cody flex) + this report + the strike showcase
  video/frames (strikes/ child output).
- Tools: fk_check, validate_universal, diff_old_new, weight_diff,
  strip_vector_weights, pose_deform_fixed, render_toxin, render_flex,
  run_gate_checks.
- No restyling — models stay as they are (Mars customizes later).

## Open items / risks

- Gate A2 face threshold gap (partial face paint) — documented above;
  belongs to gate unification, not this PR.
- Strike showcase verdicts pending the child's render look-check
  (uppercut + forearm are cut-if-they-don't-read calls).
- Match verification running (child 86647b9c).

## 9. Locomotive-template alignment (template landed 2026-11-21 ~19:30)

`docs/locomotive-perfected-template.md` read in full. Toxin follows
the template's stages with these documented differences:
- **Rigging tool:** the template's `retarget_named.py` is for RIGGED
  sources (real weights kept). Sting's sources carry NO skeleton
  (0 bones), so the universal transfer (`transfer_rig.py` universal,
  nearest-surface weights from the fixed Cody donor) was the right
  tool — same foundation (PR #217 rig + PR #264 fixed converter),
  different entry point.
- **Re-verification entry:** Toxin's rigs predate the PR #264 fix and
  were PROVEN buggy (FK upside-down) before re-rigging — the template
  assumes fresh rigging from wave GLBs.
- **Vector-strip was a REAL fix here** (1,662 verts/attire, 53% of
  shoe weight), not a safety: the template's strip step found 0.0
  mass on Locomotive's mod GLBs (they don't carry Cody's shoe
  weights). Transfers FROM Cody inherit the defect; the template's
  strip step independently confirms the fix's principle.
- **Flex axis:** the template's Stage 4 independently confirms this
  lane's §4b finding — local X rotations are TWISTS on the 2K26 rig;
  flexion is local Y NEGATIVE. My world-frame axes (elbow = world Y,
  knee = world X) achieve the same anatomical flex; the two agree
  (wrist forward+inward, ankle up+back).
- **Moveset:** Locomotive had No Mercy + WM2000 data WITH clips;
  Toxin's Revenge clips are unextracted and his 2K26 clips unwired
  (all clips null). No 2K23/24/25 data in hand.
- **Engine wiring:** none needed — Toxin is already wired as MAIN
  (havoc89 default). The 2K bone map is engine-side; the match
  verification proves it (mapped >= 19).
- **Renders:** 640×853 (skinning lane's size) vs the template's
  768×1024 — same purpose, different size.
- **Strike showcase:** extra deliverable beyond the template (Mars's
  direct order), including the 166↔175 mapping resolution, which
  unblocks 2K26 clip playback for every character.

## 10. Flip-bug + Viper-defect check (parent task 2026-11-21 ~23:30)

The arcade perfect-rigs lane found a flip_2k26.py bug: its
endswith-only L/R test missed 46 mid-name bones (*_L_stub, H_*_L_*
helpers), leaving toe stubs 0.457 m from the foot on the wrong side
(the 0.8 m boot spikes / rods in earlier videos). It also fixed two
Viper source defects in the same pass: hand verts weighted to thigh
bones (39 verts → rods at rest) and fingertips fused to the thigh in
the source mesh (0.3 m wires on arm bend).
**This lane does NOT use flip_2k26.py** — the re-rig is a universal
transfer from the PR #264 fixed Cody, whose converter builds the
skeleton directly from .mcd rest data with the correct ZYX Euler
order (no Blender flip step), so the L/R bug class cannot apply. But
the DONOR could have carried it, so I measured the symptoms directly
(`tools/check_flip_defects.py`) on the fixed Cody + all 7 Sting GLBs:
**ALL CLEAN.** 76 mid-name sided joints, 0 on the wrong side; toe
stubs 0.140 m from their toes (not 0.457 m); J_RingF1_L at +0.820,
0.098 m from the wrist (not the −0.755 substring-bug position);
0 hand-region verts weighted to thigh/leg/knee; 0 long edges in the
hand region; 0 faces spanning hand→thigh. No re-flip needed, no
Viper defects present (Sting's mesh is his own wave 3a .mdl, not
Viper's source). The flex renders + strike video already showed this
visually (no spikes, no rods, no wires); now it is measured. The
"0.26 m finger offset" was a flip-bug symptom per the parent, not a
real defect — the strike child's report already confirmed the finger
chain anatomically correct (2.5–7.6 cm segments); not chased.
