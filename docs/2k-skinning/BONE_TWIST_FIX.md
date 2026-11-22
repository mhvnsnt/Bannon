# Bone-twist fix — converter/flip verification + 39-GLB re-conversion

**Lane:** full-2K26-pull lane (a) bone-twist · **Date:** 2026-11-22 ·
**Branch:** `muse/bone-twist-fix` (vs `muse/web-upgrade`)

## What was wrong

The pre-#264 converter read bone rest Eulers as XYZ instead of ZYX and
built every skeleton upside-down (J_Head at 0.40 m, feet at −2.07 m)
while the mesh stayed right-side-up. Bind skinning stayed exact under
the wrong convention, so A0–A8 all passed while EVERY pose was broken.
39 landed GLBs carried the defect: wave 3d (#251, 32 GLBs), wave 3e
(#262, 6 GLBs), and the Kray-Z graft (#276, 1 GLB).

## Converter audit — what was already fixed vs what this lane added

Verified against the live head blobs (not assumed):

| Fix | Head state | This lane |
|---|---|---|
| ZYX Euler order (PR #264) | **Already in** `mcd2glb.py` (`euler_zyx_to_quat`) | Verified only |
| BLENDINDICES/BLENDWEIGHTS skin fallback | **Already in** `mcd.py` for R8 weights (proven: unpatched head converter skins Rhiannon's `.mdl` 19/19 — `inject_paige_skin.py` is obsolete) | Extended to R16/R32 weights |
| `vector` joint-0 weight strip | **Missing** — no handling in head | **Added to `mcd2glb.py`** (strip + proportional redistribute; vector-only verts → nearest foot joint) |
| Gate: skeleton upright | **Missing** | **A9** added to both gates |
| Gate: no `vector` weight | **Missing** (A7 passed the defective Vince GLBs) | **A10** added to both gates |
| `flip_2k26.py` | **Not in repo**; workspace copy was the old endswith-only rule | **Fixed + landed** (mid-name rule, per-file C, origin-anchor skip) |
| `strip_vector_weights.py` | Only in the idle lane's workdir | **Landed** as the permanent repair tool for pre-fix GLBs |

## The fixed flip rule

- **Side test:** a bone is LEFT if its name ends with `_L` OR contains
  `_L_` mid-name (RIGHT likewise). The old endswith-only rule missed 46
  mid-name bones (`*_L_stub`, `H_*_L_*` helpers) and left toe stubs
  0.457 m from the foot on the wrong side. A bare substring test
  (`"_R" in name`) is still wrong — it misfires on `J_RingF*` and
  `J_Collar_RBF_*`; the `_L_`/`_R_` token (underscore both sides, or at
  the end) is what distinguishes a side marker.
- **Constant C:** derived per file as 2× the J_Hips head height. The
  inversion is a reflection about the hips plane (measured on
  re-converted Benoit/Miz: old_y + new_y = 2.174 = 2 × 1.087 for head,
  hips, knees, feet). The old hardcoded C=2.123 was PAC-specific and
  put every other character ~5 cm low.
- **Origin anchors skipped:** bones whose head sits at the origin
  (`vector`, `J_Root`, `J_anim_origin`, `J_Opponent`, `J_FootIK_L/R`,
  `J_Dock`, `J_Cam_*`) are NOT flipped — the Euler error never moved
  them, so flipping flung them 2.17 m up (measured on the first flip
  attempt). `J_Root` carries clip root motion; `J_FootIK_*` are IK
  targets. The skip rule is positional (head within 5 cm of the
  origin); the lowest real body bone in an inverted skeleton is the eye
  at ~0.33 m, so the separation is clean.
- **Measured accuracy** (flipped Benoit vs re-converted Benoit, same
  file): toe stubs 0.253 m from own foot (was 0.457 m); head/hips
  within 1 mm; feet within 6 cm; median joint error 1.9 cm, p90
  24.8 cm, worst fingertip F3 stubs ~33 cm (the arm chains' rotation
  error has a component no reflection recovers). **Re-convert when
  sources exist; flip only for un-reconvertible GLBs.**

## The 39-GLB wave

Re-converted from the original extracted sources with the fixed
converter, re-textured with head `texture_glbs.py`, gated with both
gates (patched with A9/A10):

- Wave 3d: 33/33 converted (incl. the 2007-base variant — converted,
  NOT landed, same as the original lane), 32 landed.
- Wave 3e: 6/6 converted, 6 landed.
- Kray-Z: re-grafted on the Titus suit body re-converted with the fixed
  converter (the graft script is mesh-space only, so it ran unchanged:
  same scale/translation/neck band; skinning counts identical —
  2,818 J_Head / 1,305 J_Neck head verts, 0 unweighted; mesh bboxes
  identical to ≤3e-07). J_Head 0.398 m → 1.776 m.
- All 39 upright: J_Head y = 1.776 m, J_Foot y = 0.099 m — exactly on
  the universal 175-joint 2K26 rig (matches the idle lane's Cody
  reference).
- Mesh/vert/tri counts identical to the original conversions; byte
  counts differ only by JSON padding (±16–32 B raw, ±~100 B textured).
- `wave3d-index.json` / `wave3e-index.json` byte counts updated (each
  file keeps its own convention: 3d = raw sizes, 3e = textured sizes).
  No HTML/model_sources/roster-meta changes needed (paths, heights,
  labels unchanged — heights are mesh-bbox measurements).

## Verification evidence

- **Gates:** `verify_gate.py` 33/33 + 6/6 PASS; `verify_gate_jboy.py`
  33/33 + 6/6 PASS — zero failures, including A9 (J_Head 1.776 m,
  J_Hips 1.087 m on all) and A10 (0 verts on `vector` on all).
- **Flip symptoms** (`check_flip_symptoms.py`): ALL CLEAN on all 40
  files (39 + Kray-Z) — side, toe-stub, stub-weight, hand-thigh,
  face-spread.
- **Vector:** 0.0% vector weight on all 40 (Miz M_L_Kneepad: 7.1%
  stripped at conversion).
- **Pose test** (Benoit, Miz, Kray-Z): knee flex moves the ankle up
  +0.50 m and back −0.47 m; shoes 100% of shin verts move with the
  foot (boots intact — no frozen verts); max displacement 0.74 m,
  no blades.
- **Clip playback** (Reach-Chop 17926A6CD2694320, f10–80): PASS on
  Benoit, Miz, Kray-Z — 56/56 driven deformer joints moving >1 cm,
  all 21 spotlight joints (fingers, wrists, toes, clavicles, spine,
  head, elbow, knee) moving; max frame-to-frame jump 0.329 m.
- **Idle renders:** real 2K26 frame (Entrance 8407 f=1355 via the idle
  lane's `render_idle.py` + `idle_pose.json`) — front + 3/4 for all 40,
  eye-checked: straight spine, no tilt, boots intact, toes on the
  right side. (The old `render_posed.py` fake Euler pose was NOT used.)

## Follow-up (not this lane)

Waves 3a/3b/3c/3f/3g/3h GLBs were also converted pre-#264 and are
presumably inverted too — same re-conversion treatment needed. The
Titus suit body (3g) was re-converted here ONLY as a Kray-Z graft
input and is NOT landed.
