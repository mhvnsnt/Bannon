# Bone-twist fix: converter/flip fixes + 39-GLB re-conversion

Full-2K26-pull lane (a). The pre-#264 converter built every skeleton
upside-down (J_Head at 0.40 m, feet at −2.07 m) while the mesh stayed
right-side-up — bind skinning stayed exact, so A0–A8 passed while EVERY
pose was broken. This PR makes the converter fixes permanent and
re-converts the 39-GLB pre-#264 wave onto the fixed rig.

## Converter / flip fixes (`tools/mcd2glb/`)

- **`mcd2glb.py` — `vector` strip (NEW):** `vector` is a static
  childless bone at the origin (skin joint 0) that the source loads
  with shoe skin; verts weighted to it stay at rest while the foot
  moves, so boots fold/explode on knee flex. Stripped at conversion,
  redistributed proportionally; vector-only verts take their nearest
  foot joint. (Miz M_L_Kneepad: 7.1% stripped.)
- **`mcd.py` — BLENDINDICES fallback extended:** R8 weights were
  already handled (proven: unpatched head converter skins Rhiannon's
  `.mdl` 19/19 — `inject_paige_skin.py` is obsolete); now R16/R32
  weights too.
- **`verify_gate.py` + `verify_gate_jboy.py` — A9 + A10 (NEW):** A9
  skeleton-upright (J_Head y > 1.0 m, above J_Hips); A10 no `vector`
  weight. A7 as written could not catch joint-0 weight (it passed the
  defective Vince GLBs).
- **`flip_2k26.py` (NEW — fixed rule):** mid-name side test
  (`_L_`/`_R_` tokens, not just endswith — the old rule missed 46
  bones and left toe stubs 0.457 m from the foot); per-file C = 2×
  hips height (old hardcoded 2.123 was PAC-specific, ~5 cm low);
  origin anchors (`J_Root`, `vector`, `J_FootIK_*`, …) skipped, not
  flung 2.17 m up. Measured vs re-conversion: median joint error
  1.9 cm, toe stubs 0.253 m from own foot. Re-convert when sources
  exist; flip only for un-reconvertible GLBs.
- **`strip_vector_weights.py` (NEW):** the idle lane's repair tool,
  landed as the permanent repair for pre-fix GLBs.
- ZYX Euler fix (PR #264) and the BLENDINDICES R8 fallback were
  verified already in head — no change needed.

## The 39-GLB wave (re-converted from the original sources)

- Wave 3d (#251): 32 GLBs — Miz ×2, Gorgon ×6, Funk, Benoit ×20,
  Gallows, Farooq, Bradshaw.
- Wave 3e (#262): 6 GLBs — Jeff Hardy, Lita, Road Dogg, Stephanie ×2,
  Triple H.
- Kray-Z (#276): re-grafted on the Titus suit body re-converted with
  the fixed converter (graft unchanged: same scale/translation/neck
  band, skinning counts identical, mesh bboxes identical to ≤3e-07).
- All 39 upright: J_Head y = 1.776 m, J_Foot y = 0.099 m — exactly on
  the universal 175-joint 2K26 rig. Mesh/vert/tri counts identical to
  the original conversions.
- `wave3d-index.json` / `wave3e-index.json` byte counts updated (each
  keeps its convention: 3d = raw, 3e = textured). No HTML /
  model_sources / roster-meta changes (paths, heights, labels
  unchanged). Kray-Z README updated (J_Head pivot note → fixed).

## Verification

- Gates: `verify_gate.py` 33/33 + 6/6 PASS; `verify_gate_jboy.py`
  33/33 + 6/6 PASS — zero failures, incl. A9 + A10 on all.
- Flip symptoms (`check_flip_symptoms.py`): ALL CLEAN on all 40 files.
- Vector weight: 0.0% on all 40.
- Pose test (Benoit, Miz, Kray-Z): knee flex ankle up +0.50 m / back
  −0.47 m; shoes 100% follow the foot; max displacement 0.74 m, no
  blades.
- Clip playback (Reach-Chop, real 2K26 clip, f10–80): PASS on Benoit,
  Miz, Kray-Z — 56/56 driven joints moving, all 21 spotlight joints
  (fingers, wrists, toes, clavicles, spine, head) moving.
- Idle renders (real 2K26 frame, Entrance 8407 f=1355 — NOT the fake
  Euler pose): 16 characters eye-checked — straight spine, no tilt,
  boots intact, toes on the right side.

Full record: `docs/2k-skinning/BONE_TWIST_FIX.md`.
