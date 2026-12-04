# Perfect Rigs — German Suplex on the 2K26 Rig and the Native Rigs

Mars's order, 2026-11-21 ~16:53: perfect the models on the WWE 2K
rigs, plus two more videos on the source games' native rigs. All
four videos delivered, all 16 frame checks eye-verified PASS.

## The four videos (all in `videos/`, mp4 + GIF)

| # | Video | Rig | File |
|---|---|---|---|
| 1 | Bannon German suplexes Viper | 2K26 universal 175-joint | `videos/bannon-vs-viper-2k26.mp4` (410 KB) |
| 2 | Neville German suplexes Ronye | 2K26 universal 175-joint | `videos/neville-vs-ronye-2k26.mp4` (508 KB) |
| 3 | Bannon German suplexes Viper | VPW2 native 26-joint | `videos/vpw2-rig-bannon-vs-viper.mp4` (356 KB) |
| 4 | Neville German suplexes Ronye | KoC2 native 28-joint | `videos/koc2-rig-neville-vs-ronye.mp4` (442 KB) |

All 1920×540, 60 fps, 2.72 s. Same format throughout: VPW2 German
left, KoC2 German right, VPW2 side freeze-pads after its genuine
0.37 s move (honest timing). No L/R flip anywhere (mirror question
still open with Mars). No model substituted anywhere.

## Part A — perfected 2K26 rigs (full detail: `part-a/REPORT.md`)

All four models re-rigged onto ONE skeleton: the 2K26 universal
175-joint rig (PR #217's rig), skeleton + IBMs copied verbatim from
the Cody Rhodes reference. Proportions live in the mesh — every
model keeps its true height (Bannon 1.88, Viper 1.80, Neville 1.99,
Ronye 1.84 m). Pipeline per model: T-pose bake → bbox-aligned
universal transfer → restore true proportions → flip → strip the
static `vector` bone. One clip conversion serves both matchups
(unified 2K26 REST, verified exact on all limb segments).

## Part B — native rigs (full detail: `part-b/REPORT.md`)

The models re-skinned onto the source games' own joint sets by
bone-map weight transfer from their ORIGINAL rigs: VPW2 26 joints
(Bannon + Viper share the Mixamo skeleton exactly, one rig serves
both), KoC2 28 joints incl. clavicles (instantiated per model —
Neville 2K26 positions, Ronye GTA positions — because one shared
set of joint positions would leave 7–12 cm pivot offsets). Joint
positions from the SOURCE MODELS, not the Bannon REST (an 18 cm
pivot offset means ~25 cm mesh error at 90°). Clips converted per
rig with native RESTs.

## Defects found and fixed (all three lanes' worth)

1. **The flip bug (Part A, BLOCKER — affects the Bannon-side
   Locomotive lane too):** `flip_2k26.py`'s endswith-only L/R test
   missed 46 mid-name bones (`*_L_stub`, `H_*_L_*` helpers), leaving
   toe stubs 0.457 m from the foot on the WRONG side — the 0.8 m
   boot spikes in the first smoke render, and the rods in the
   PREVIOUS lane's videos (misattributed to Bannon's dreads).
   Fixed rule (also accepts `_L_`/`_R_`); verified surgical
   (Neville new-vs-old flip differs in exactly the 26 wrong-side
   bones). Fix lives in `shared/flip_2k26.py`.
2. **Viper's source hand weights (Part A):** the original VIPER.glb
   weights 39 hand verts to the THIGH bones → rods at rest. Fixed
   by renaming the slots to the same-side Hand in a copy.
3. **Viper's fused fingertips (Part B):** the source mesh fuses
   fingertips to the thigh (~19 verts/hand, ~0.94 thigh weight) →
   0.3 m wires when the arm bends. Fixed by face-level separation
   (49 mixed faces, 70 duplicated verts, no triangles deleted).
   Verified: 25 stretch triangles >5× → 3 normal elbow-crease ones.
4. **Chain-prep threshold bug (Part B):** the flip detection used
   ABSOLUTE head-pelvis thresholds calibrated to the Bannon REST
   torso, so the throw lift silently never applied on the shorter
   VPW2 native torso. Fixed: thresholds relative to the rig's torso.
5. **Finger bones — measured, NOT a defect:** the previous lane's
   "0.26 m finger offset" was a symptom of the flip bug; on the
   fixed flip the finger chain is anatomically correct. 2K26
   fingers stay rigid in these renders only because the source
   motion in the German is ~0–5°.

## Verification summary

16/16 frame checks eye-verified PASS (t=0/0.5/1.5/2.7s × 4 videos):
waistlock from behind with contact at t=0, receiver travels OVER
with a clear bridge pin at t=0.5–1.5, clean release at t=2.7, true
proportions throughout, every joint the source drives moving
(wrists, ankles, feet, toes, spine — fingers as a unit on the
native rigs, rigid on the 2K26 rig per the ~0–5° source motion),
zero spikes/blades/rods/wires in any frame. 740 frames rendered
total (370 + 370), all validity-checked, 0 bad.
Evidence: `part-a/frames-check/*.png`, `part-b/evidence/check_*.png`
+ `contact_*.png` + `side_*.jpg`.

## Honest limits (shared)

- G7 (hand-to-belly) fails on every VPW2 conversion (2K26 0.177 m,
  native VPW2 0.197 m, native KoC2 0.194 m vs the 0.15 bar) — a
  pre-existing clip property, not a rig defect; the left palm rides
  loose in the source pose.
- VPW2 side freeze-pads after 0.37 s (honest timing); its frozen
  end pose reads as a tangled pile at small size.
- Characters are 30–50% of frame height (small on phone) — same
  framing as the previous lane.
- VPW2 tucks Ronye's head under his hoodie at lock-up (source
  pose); Bannon's dreads are rigid with his head.
- Native rigs have ONE Finger bone per hand (the source games' own
  joint sets) — no per-finger articulation by construction.
- No L/R flip (mirror question open with Mars).
- Neville was not re-converted from .mcd (his .mcd is not on local
  disk); the verified flipped GLB was re-flipped with the fixed
  rule. Driver v3's geometry-based posing is orientation-
  independent, so the rendered output is unaffected.

## Process notes

- Two runtime restarts + one SIGTERM killed render chains mid-run;
  `--resume` throughout meant no frame was rendered twice or lost.
- The Part B child agent errored at ~02:09 UTC on a backend DB pool
  timeout (transport error, not a task failure). Resume was tried
  twice and failed on the same DB error, so the coordinator finished
  Part B directly from the child's on-disk state (rigs, RESTs,
  clips, driver, and 3 of 4 sides were already complete and
  verified). Only the last KoC2 side (112 frames) + assembly +
  frame-checks remained.
- The Locomotive template from the Bannon side had not landed when
  this work completed; Part A aligned with the shared pipeline as
  briefed (PR #217's rig + PR #264's euler fix + the documented
  transfer/flip/strip steps).
