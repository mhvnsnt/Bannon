# Skin + shape pipeline (crush-regression lane, 2026-11-23)

The permanent fix for the torso crush Mars reported 2026-11-22 (Morrison,
Yone, Tanaka, Mil Muertes + more). Two defect classes, two fixes, one
gate. Read this before converting or landing any model.

## The two classes

**Class A — bind-shape crush.** The source game mesh itself is tapered
(lower ribs narrower than the waist). The converter preserves the source
body byte-identically, so the crush rides through conversion untouched.
Universal audit (966 GLBs): the audit's 412 CRUSHED over-counts — the
gate's corrected count is **43 severe (C1 FAIL) + 365 lean-zone (WARN)**.
The audit's worst-offenders list was dominated by a measurement artifact
(torso-only M_Body height reference: all 20 Benoit attire2 files, all 8
Kiko 2k22 files, Sky Bridge — the audit measured the chest-to-neck taper,
not the torso taper). Fix = `morph_torso.py` / `morph_auto.py`.

**Class B — skin-collapse crush.** The bind shape is FINE. The chest
collapses/tears under the idle pose because the upper chest is skinned
to shoulder-descended helper bones and the idle pose rotates the
shoulders 58-64 deg. Fix = the skin-repair chain (`run_skin_chain.py`).

**Chest-tear is a THIRD, distinct class** (do not confuse it with the
crush): chest verts flipping under the retargeted idle — a skin defect
with the same root cause as Class B (helper-weighted chest) but a
different visible symptom (flipped tris, not pinch). The v6 recipe
(`repair_chest_skin3.py`) is a chest-tear fix; it reduces flips (Tanaka
82 -> 70) but does NOT fully re-skin the upper chest, so a repaired
model still reads ~0.55 on the gate's C2 check. See "C2 is a detector"
below.

## Pipeline order (do not reorder)

```
convert (mcd2glb / yobj_to_gltf)     # converter emits the model
  -> verify_glb.py                   # structural integrity (byte-slice class)
  -> validate_retarget (V1-V4)       # BEFORE any geometry edit: V4 asserts
                                     # POSITION bytes identical to source, so
                                     # it FAILS after a morph/tighten by design
  -> morph_auto.py                   # Class A fix (bind-shape crush).
                                     # Refuses WARN (lean zone) and
                                     # INCONCLUSIVE models. Adaptive peak.
  -> run_skin_chain.py               # Class B fix (skin-collapse) + C3 fix.
                                     # Order inside: far-weight -> knee-weight
                                     # -> chest v6 -> clavicle-anchor ->
                                     # smooth -> [tights surface transfer +
                                     # weld] -> [tighten/inflate] ->
                                     # renormalize LAST.
  -> [tighten_garment.py / inflate_garment.py]  # Garment poke-through
                                     # ONLY -- and only after diagnosing
                                     # with diag_skin_exposed_ray.py (the
                                     # normal-ray test). STANDOFF (garment
                                     # >8 mm off the skin): tighten pulls
                                     # it toward the skin. CHORD (garment
                                     # close but skin bulges through flat
                                     # coarse facets): inflate pushes it
                                     # ~5 mm out along the skin normal.
                                     # Tightening a chord diagnosis makes
                                     # it WORSE. Run AFTER the chain (both
                                     # move verts).
  -> gate_crush.py                   # Gate AFTER all edits. Must PASS.
  -> render_posed.py                 # Runs gate_crush.py first and fails
                                     # loudly on crushed input.
```

## The gate (tools/gate_crush.py)

Three checks, numpy-only, no Blender:

- **C1 bind-shape** (audit methodology, recalibrated): body-mesh-only
  torso-column widths at M_Body-height fractions (hips 0.56 / waist
  0.64 / ribs min(0.68, 0.72)). FAIL if taper > 25% or dip > 15%.
  WARN if taper 15-25% or dip 5-15% — the LEAN ZONE: NOAH base
  (verified-good, Mars-approved) measures 20.0%/12.8% and must PASS.
  INCONCLUSIVE if no valid band — never morph an inconclusive model.
- **C2 skin-collapse**: upper-chest (Y 1.38-1.50) shoulder-ancestor
  weight fraction. FAIL if > 0.52 (anaconda 0.493 passes; Yone 0.559 /
  Tanaka 0.569 / Mil 0.539 / Morrison-21 0.595 fail).
- **C3 weight sums**: every skinned vert's influences must sum to 1.0
  (+/- 0.005 — uint8-normalized weights round to 1/255). FAIL
  otherwise. The converter emits min sums of 0.75-0.88 on YOBJ
  hands/gear; `smooth_skin.py` used to drop influences 5-8 on
  4-influence prims without renormalizing (fixed: it now renormalizes
  over the influences actually written).

**C2 is a detector, not a repair verifier.** The v6 chain moves C2 by
only 1-4pp (Tanaka 0.569 -> 0.559, Yone 0.559 -> 0.547, Morrison-21
0.595 -> 0.563, Mil 0.539 -> 0.501 PASS). A model that still fails C2
after the chain is verified by `diag_flip.py` (flip count must drop)
+ the render eye-check. Full C2 compliance needs the converter-level
bone remap (follow-up): map the chest helpers to J_Chest/J_Spine2/
J_Clavicle at YOBJ conversion time instead of preserving
shoulder-descended helper skinning. The v7 wider-falloff attempt is a
documented dead end (seam lines came back).

## The skin-repair chain (tools/yobj2glb/run_skin_chain.py)

1. `repair_far_weights.py` — far-weight defect (>0.05 weight on a
   joint >0.40 m from the vert -> largest near influence). Skips hair
   + ydefault by default (`--skip-substr hair,ydefault` — the .pac
   hair under-cap is named sub01_yDefault, not hair, so 'hair' alone
   does not skip it; long hair legitimately hangs 0.6 m+ from J_Head
   and moving it detaches the hair). FIXED 2026-11-23: it used to
   verify weight sums BEFORE renormalizing, failing on GLBs whose
   input weights were already unnormalized (Yone's gear). Now it
   renormalizes first, verifies after.
2. `repair_knee_weight.py` — knee-weight defect: 2K19 skin carries
   >0.5 J_Knee weight on upper-thigh verts 12-32 cm above the knee;
   the idle's asymmetric knee bend (R 16.1 deg vs L 6.7 deg) swings
   them 86-109 mm while neighbours move ~40 mm (MAGDALENA thigh
   lump). The far-weight repair does NOT catch it — the knee is only
   0.21 m away. Fix: height falloff, knee+0.10 m keep / knee+0.25 m
   zero, removed weight -> J_Leg. Proven on MAGDALENA (248 weights /
   23.1 mass moved); a no-op on models without the defect (Tanaka: 0).
3. `repair_chest_skin3.py` — chest-tear, v6 recipe (gradual transfer
   to torso bones; rim verts keep original weights — the seam rule).
4. `repair_clavicle_anchor.py` — clavicle-anchor v2 (clavicle >0.05
   on a vert |x|>=0.25 below the shoulder joint -> J_Shoulder).
   Raise X_MIN for very wide bodies (chest half-width > 0.25 m).
5. `smooth_skin.py` — 2 iterations, cap-aware (below the shoulders
   only). FIXED 2026-11-23: renormalizes over the influences actually
   written (top 4 on 4-influence prims, top 8 on 8-influence prims).
6. [Optional, `--tights-mat N`] tights chain — ALL SKIN REPAIRS
   (steps 1-5) run BEFORE the transfer. Order trap (2026-11-23): the
   far-weight repair run AFTER the transfer DIVERGED the tights
   weights from the skin's (tights sit ~5 mm outside the skin, so
   their "largest near influence" differs; sunk verts went 12 -> 27).
   Chain: `transfer_weights_surface.py` (barycentric interpolation
   from the nearest skin TRIANGLE — nearest-VERTEX transfer copies
   weights from skin verts 21-29 mm away at the knee while the
   surface is ~3 mm away, and at the knee's steep deformation
   gradient the garment tracks the wrong local deformation; include
   ALL skin mats covering the garment's span, default 6,7,8 — legs
   alone left JEAN's waistband 218 mm from any skin tri) ->
   `smooth_skin4.py --only-mat N` (2 iters; the _4 variant
   renormalizes over top 4) -> `weld_seam_weights.py` LAST (smoothing
   splits the tights panel seams; the post-smooth weld re-unifies
   them). `transfer_weights.py` (nearest-vertex) is kept as legacy —
   use the surface version for all new work.
7. [Optional, `--tighten` / `--inflate`] garment geometry fix.
   Diagnose FIRST with `diag_skin_exposed_ray.py` — see "Garment
   exposure" below. Geometry moves run after the weight steps;
   validate_retarget V4 fails after ANY geometry edit by design.
8. `renormalize_weights.py` — ALWAYS LAST. Renormalizes every vert's
   influences to sum 1.0. Defense in depth: with the in-tool fixes
   above, the chain's own steps now preserve normalization (Yone's
   final renormalize was a no-op: 0 verts to fix).

## Garment exposure: diagnose before you fix

Skin poking through a garment in the idle has TWO causes with
OPPOSITE fixes. Diagnose with `diag_skin_exposed_ray.py` (the
normal-ray test) BEFORE choosing:

- **Standoff**: the garment sits too far off the skin (JEAN's tights
  sat ~16 mm off at the knee; knee-cap skin bulged forward past them
  even though the tights weights EXACTLY matched the skin's). The ray
  test reports mean nearest-garment distance > 8 mm at the exposed
  verts. Fix: `tighten_garment.py` (pull toward the skin to a ~5 mm
  standoff in a Y band with falloff).
- **Chord effect**: the garment mesh is COARSE (JEAN's tights tris
  average 26 mm at the knee, max 91 mm). A flat facet spanning the
  convex body curve is a chord — corners on the skin, middle cutting
  inside — so the skin bulges through the facet middle. No hole, no
  seam split, no flip, weights correct. The ray test reports the
  garment CLOSE (<= 8 mm) at the exposed verts. Fix:
  `inflate_garment.py` (push garment verts ~5 mm outward along the
  skin normal in a Y band; JEAN exposed 15 -> 0). Tightening a chord
  diagnosis makes it WORSE in theory (pulls the chord tighter across
  the curve).

**Centroids lie, rays don't.** The old `diag_skin_exposed.py`
(centroid version) asks "is there a garment triangle CENTROID in
front of this skin vert" — on coarse meshes it false-flags (centroids
>8 mm from covered verts). The ray version casts a Moller-Trumbore
ray along each skin vert's OWN POSED NORMAL, restricted to
front-surface verts (posed z > 0.05 — a +z ray from a silhouette-edge
vert grazes the surface and false-flags too). Validated on JEAN:
post-inflate 0/570 exposed (matches the misc lane's count exactly),
step-6 pre-repair 126/566 with a STANDOFF diagnosis (mean 20.3 mm).

Two implementation traps, both baked into the ray script:
- **Pose quaternions are w-first** in `idle_pose_2k26.json`, unlike
  glTF's x-first node rotations. Feeding a w-first quat into the
  x-first converter mangles the pose (legs posed to Y 2.39 m).
- **Skin rest-relative, not via IBMs**: S[k] = W_posed[k] @
  inv(W_rest[k]). The retarget rewrites node rest transforms without
  recomputing the inverse bind matrices, so W_rest @ IBM is nowhere
  near identity on retargeted GLBs (mean error 1.95 on JEAN) — the
  textbook W @ IBM formula poses knee verts to head height. Blender
  skins rest-relative too, which is why its renders are fine on the
  same files. Any numpy posing tool must use the rest-relative form.
- **Do not "orient normals outward" against a centroid**: the
  centroid of the SELECTED (front-surface) verts sits ON the front
  surface, not inside the body — the first version of the ray script
  wrongly flipped 213 of 570 correct normals inward. The geometric
  normals are outward by winding (verified: mean dot 0.993 vs the
  skinned rest NORMAL accessor).

## WS7 converter ports (also in this PR)

- `tools/yobj2glb/yobj.py` `read_uvs`: reads the `verts` pairs instead
  of the stale `uv_count` (Suicide 0000 sub6: uv_count=94 but 606 real
  UVs — the old read made a 94-entry TEXCOORD_0 Blender rejects).
- `tools/yobj2glb/strip_far_weights.py` (WS7): zeroes ANY influence
  slot whose joint's bind-pose world position is >0.5 m from the vert
  (all JOINTS_*/WEIGHTS_* sets, morph bones included), renormalises
  >=0.1 or reassigns to the nearest non-morph joint. Fixed Suicide's
  meter-long wrist blades (tear 357x -> 27x). Different rule from
  `repair_far_weights.py` (>0.05 weight, 0.40 m): strip is the
  aggressive post-conversion cleanup; repair_far_weights is the
  conservative in-chain step. Use strip for gross defects (spikes,
  blades), repair_far_weights for the routine chain.

## Hard rules (from the dead ends)

- **Byte-slice writes**: slice-assign ONLY with a RHS whose length
  EXACTLY equals the slice length. Compute the bytes first, assert
  len == bufferView byteLength, then assign. A mismatched RHS resizes
  the bytearray and shifts every later bufferView (jean_martin.glb
  lost 39,456 bytes this way). Every GLB writer must run
  `verify_glb.py` after writing.
- **Normals**: recompute ONLY for meshes whose verts moved. A blind
  recompute flipped 756 mask tris and dropped gate A5 below threshold.
- **Arm seams**: the morph's widening stops at |x|=0.30, but the
  torso edge moves outward ~2.5 cm — translate the upper-arm verts
  (|x| 0.30-0.50) outward by the torso edge's displacement or the
  armpit seam stretches open.
- **Renders**: `render_posed.py` SKIPS GLBs whose renders already
  exist. Delete old PNGs before re-rendering or the re-render is a
  silent no-op.
- **Backface counts and area stretch are RED HERRINGS for Cycles**
  (KAITO's clean body has 2,693 backfacing thigh tris in the idle —
  Cycles doesn't cull backfaces). The eye + radial-gap +
  lateral-outlier diagnostics are the arbiters.
- **`vector` is skin joint 0**: strip its weight (a static childless
  bone at the origin — verts weighted to it stay at rest while the
  foot moves, so boots fold on every knee flex).
- **Meshopt GLBs**: the gate rejects them (decompress first with
  gltfpack -noq). Blender 4.0.2 cannot load them either (loader gap,
  not a file defect).
- **diag_flip finger flips are conjugation artifacts**: finger flips
  on J_F3 joints (weight 1.0) appear under the conjugation pose but
  the direct-pose render shows clean hands. Do not "repair" rigidly
  weighted fingers.
- **Helper-weighted accessory meshes explode under pose** (Jericho
  lane, 2026-11-23 — NOT yet in this pipeline): elbowpad meshes
  weighted ~100% to non-J_ helpers fling upward into a fin above the
  shoulder under the idle pose. Same defect class as the chest tear +
  vector weight. The gate cannot catch it (weights sum to 1.0) — only
  a posed render or diag_bbox finds it. Fix = re-weight the mesh to
  100% J_Elbow_R (script: ~/workspace/bannon-jericho-eras/
  repair_elbowpad.py). A generalized accessory re-weight step is a
  follow-up, not in this PR.

## Files in this PR

| File | What |
| ---- | ---- |
| tools/gate_crush.py | The C1+C2+C3 gate (new) |
| tools/verify_glb.py | Structural integrity check (new) |
| tools/mcd2glb/morph_torso.py | Class-A morph v2, byte-slice-hardened |
| tools/mcd2glb/morph_auto.py | Adaptive-peak morph wrapper (new) |
| tools/mcd2glb/verify_gate.py | + crush checks wired in |
| tools/mcd2glb/render_posed.py | runs the gate first, fails loudly |
| tools/yobj2glb/yobj.py | read_uvs fix (WS7 port) |
| tools/yobj2glb/strip_far_weights.py | WS7 aggressive far-weight strip |
| tools/yobj2glb/repair_far_weights.py | In-chain far-weight repair (fixed) |
| tools/yobj2glb/repair_knee_weight.py | Knee-weight repair (new) |
| tools/yobj2glb/repair_chest_skin3.py | Chest-tear v6 recipe |
| tools/yobj2glb/repair_clavicle_anchor.py | Clavicle-anchor v2 |
| tools/yobj2glb/smooth_skin.py | Smoother (fixed renormalize) |
| tools/yobj2glb/smooth_skin4.py | 4-influence smoother variant |
| tools/yobj2glb/transfer_weights.py | Tights weight transfer (nearest-vertex, legacy) |
| tools/yobj2glb/transfer_weights_surface.py | Tights weight transfer (surface-based, new) |
| tools/yobj2glb/weld_seam_weights.py | Tights seam weld (run LAST) |
| tools/yobj2glb/tighten_garment.py | Loose-garment standoff fix |
| tools/yobj2glb/inflate_garment.py | Coarse-garment chord fix (new) |
| tools/yobj2glb/diag_tights_gap.py | Radial-gap diagnostic |
| tools/yobj2glb/diag_skin_exposed_ray.py | Normal-ray exposure diagnostic (new) |
| tools/yobj2glb/renormalize_weights.py | Weight renormalizer (new) |
| tools/yobj2glb/run_skin_chain.py | Chain driver (new) |
| tools/yobj2glb/verify_gate_jboy.py | + crush checks wired in |
| tools/PIPELINE.md | This file |
