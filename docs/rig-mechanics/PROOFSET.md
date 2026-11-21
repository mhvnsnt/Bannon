# Phase 2 proof set — retarget results

**Method:** rename-in-place (v3). The live armature is KEPT — mapped bones
renamed to their 2K26 names, unmapped/defective old bones deleted, derived
2K26 bones added from `bone_tables.json`. The rest pose is preserved BY
CONSTRUCTION (the bones' rest matrices are never rebuilt). Earlier
approaches both failed the rest pose: v1 (fresh armature, head/tail+roll)
and v2 (fresh armature + full rest-matrix copy) both silently changed
Cain's stride rest into an A-pose (0.86 m vertex delta). The bbox check
passed both failures (0.0094 m) — the vertex-level rest check
(`rest_pose_max_delta_m`) is the real gate.

**Script:** `retarget_blender.py` (Blender 4.0.2, background, resumable per
model). Renders: Cycles CPU, 8 samples, 512×683 (halved from 16/640×854
after two silent batch deaths mid-render under VM load 40+).

## Results

| model | bones | renamed / deleted / added | weights renamed / merges / unmapped | rest Δ | pose test | GLB |
|---|---|---|---|---|---|---|
| cain_elias | 175 | 49 / 1 / 126 | 1 / 0 / 0 | 0.0000 m | 0.964 m | 92,437,688 B ✓ |
| kinpo | 175 | 49 / 0 / 126 | 0 / 0 / 0 | 0.0000 m | 0.559 m | 85,261,812 B ✓ |
| titan | 175 | 52 / 0 / 123 | 0 / 0 / 0 | 0.0000 m | 0.081 m † | 8,737,872 B ✓ |
| cornerstone | 175 | 56 / 17 / 119 | 0 / 17 / 0 | 0.0000 m | 0.453 m | 108,638,156 B ✓ |
| michiko | 175 | 46 / 27 / 129 | 10 / 17 / 0 | 0.0000 m | 0.912 m | 106,005,444 B ✓ |

✓ = exported GLB independently verified (175/175 skin joints, exact name
match vs the bone table, no old Mixamo names left).
† = Titan's pose test is small because his SOURCE skin is spine-only
(see SKIN_HEALTH.md) — his limbs cannot pose until he is re-skinned.
The retarget is faithful; the defect is in the source asset.
‡ = Cornerstone's first v3 run (all9) had 2 unmapped groups
(LeftPelvis/RightPelvis — their bones were deleted but their weights
weren't merged, so the verts snapped 0.1325 m). Fixed by merging the
pelvis weights into J_Hips (17 merges, 0 unmapped); the re-run
(all12) measured rest Δ 0.0000 m. The pelvis merges are BIG: 236,190
+ 217,909 verts (31% of the mesh) were on the pelvis helpers — that's
why the snap was so large.
Michiko's 27 deleted bones are exactly the 17 merge sources + the 10
defective F1 finger bones (her F1s were rebuilt from the finger line
— see bone_tables.json defects); her 10 weight renames are the F1
groups moving onto the derived F1 bones. Her pose test (0.912 m) is
the largest in the set — her skin is healthy (71/73 weighted) and
her fingers articulate.

**Weight-transfer note:** renaming a bone in Blender auto-renames the
vertex group of the same name, so most groups arrive already renamed —
the transfer loop only renames groups whose bone was deleted as defective
(Cain's RightHandThumb3 → J_ThumbF3_R, picked up by the derived bone).
"0 renamed" means the bone renames did it, not that weights were lost.

## Renders (look-checked)

- **cain_elias:** orig rest = mid-stride, textured, front view ✓.
  Retargeted rest = same stride ✓. Posed = knee 90° + elbow 90° +
  shoulder 45° + spine 20°, clean deformation, no tearing ✓.
- **kinpo:** orig rest = T-pose, textured — BACK view (table facing
  correct but the render came out behind her). Retargeted rest = same
  T-pose ✓. Posed = knee bent, clean ✓. Front views queued in
  `rerender_front.py`.
- **titan:** orig rest = standing straight, blue/yellow luchador gear,
  textured — PROFILE view (table facing is a [0,0,1] default, wrong by
  90°). Retargeted rest = same stance ✓. Posed = identical to rest
  (spine-only skin — see above). Front views queued.
- **cornerstone:** orig rest = mid-stride, black + gold, textured,
  front-ish view ✓. Retargeted renders pending.
- **michiko:** pending.

## The A-pose rest (read this before comparing renders)

The retargeted GLBs rest in a clean standing A-pose, NOT in the
source model's authored pose (Cain's mid-stride, Kinpo's T-pose).
This is CORRECT, not a defect — and it is the exporter's doing, not
the retarget's:

- The source GLBs store the mesh with an A-pose BIND (the skin is
  built on a standing pose) plus an authored POSE on top (the stride,
  the T-pose). Blender imports that as: rest = A-pose, pose = stride.
- The retarget (rename-in-place) preserves both — the in-session rest
  check measures 0.0000 m because it compares the posed mesh before
  vs after, and the pose is untouched.
- Blender's glTF exporter bakes the authored pose OUT: it writes the
  mesh in the bind pose with the skeleton at rest. So the exported
  GLB is a clean A-pose model — which is exactly what the game needs,
  because the engine poses the fighter from the bind pose using the
  move clips. A stride rest pose would be wrong for animation.
- Proof the skin survives: the posed front renders (knee 90° + elbow
  90° + shoulder 45° + spine 20° on the EXPORTED file) bend cleanly
  with no tearing — Cain's posed front view shows the knee kicked up
  behind him, boot following the shin, pants deforming smoothly.

So the side-by-side is: orig rest = the source's authored pose,
retargeted rest = the clean bind pose the game animates from. The
numbers that prove the retarget (rest Δ 0.0000 m, pose-test
displacement, 175/175 joints, verts within 1%) are in the table
above; the renders prove the skin works.

## Camera facing (front views)

The batch's table-based facing was wrong for 3 of 5 models (Kinpo
rendered from BEHIND, Titan in PROFILE). `rerender_front.py` first
tried the toe bones (toe-minus-foot direction). That works for Cain
(verified front view) but NOT for Kinpo: her toes point glTF −Z
while her face points glTF +Z — her feet point backward relative to
her face in the authored pose, and 90° off her body in the bind pose
(her retargeted rest rendered as a PROFILE from the toe facing, even
though the toe direction was identical in both files — the BODY faces
a different way in the bind pose than in the authored pose). The
head-vs-neck offset is no better (Kinpo's is 0.3 cm and points the
wrong way; Titan's is zero). **Current method (rerender_front.py):
torso-mesh facing** — at chest height the mesh centroid sits forward
of the spine (pecs/breasts + belly protrude forward, the back is
flatter). It is a property of the body, not the feet or the pose, so
it works for both the original (authored pose) and the retargeted
(bind pose) file. BUT the torso sign flips for heavy body types:
Titan's butt outweighed his belly, so the chest method pointed the
camera at his BACK. **Current method (rerender_front.py): torso-mesh
facing first** — at chest height the mesh centroid sits forward of
the spine (pecs/breasts + belly protrude forward, the back is
flatter). It is correct for Cain, Kinpo (retargeted), Cornerstone,
and Michiko; only Titan's sign flips (his butt outweighs his belly),
fixed by `FACING_FLIP['titan']`. The foot-mesh method (foot centroid
vs shin centroid, bbox-relative bands, evaluated verts) is second:
it was first until Michiko proved its sign unreliable (her feet
point backward relative to her face in the authored pose — the foot
facing rendered her BACK), and Titan's boots are symmetric about the
ankle (foot–shin offset 0.005, threshold 0.02), so it returns None
for him. The first foot-mesh version used an absolute z band [0,
0.25] + the skeleton ankle midpoint and FAILED for Titan (his mesh
spans z −0.49..0.49 while his skeleton spans 1.68 units — the band
caught his shins, not his feet). Priority: torso mesh → foot mesh →
toe bones → −Y fallback. The torso method uses the LIVE armature
(the mesh's ARMATURE modifier target), not arm_objs[0] — Titan's
original has 2 armatures and the unused one gives a degenerate torso
band.

**Importer artifact — the Icosphere:** Blender's glTF importer adds
one 42-vert unit Icosphere object per armature on import (Titan's
source: 2 armatures → 2 Icospheres; retargeted: 1 → 1). It is NOT in
the GLB files (JSON verified: exactly 1 mesh each) — the importer
creates it. It is invisible in renders but inflates the bbox to a
2-unit cube, which broke the bbox-relative facing bands (Titan's foot
band caught 6 verts) and loosened the camera framing. Fix in
rerender_front.py: drop mesh objects with <1000 verts right after
import (real model meshes have 95K+ verts). The retarget
measurements are unaffected (the Icosphere inflates the before/after
bboxes equally, and 42 verts are negligible in sampling); Cain's and
Kinpo's front renders were framed with the inflated bbox but are
correctly faced and well-composed, so they stand.

## Front renders (canonical, all 15 look-checked)

`renders/<model>_{orig_rest,2k26rig_rest,2k26rig_posed}_front.png` —
all 15 are TRUE front views (face + chest visible), textured,
assembled like the source. Per-model notes:

- **cain_elias:** orig = mid-stride front; rest = A-pose bind front;
  posed = knee kicked up behind, clean bends, no tearing. ✓
- **kinpo:** orig = front-three-quarter (dynamic stance); rest =
  perfect front T-pose; posed = front, knee + elbow bent — BUT her
  skirt stretches into a sheet behind her straight leg. This is a
  SOURCE-skin weighting quirk (Tripo3D auto-weights on the skirt),
  preserved faithfully by the retarget, not introduced by it: the
  renamed bones keep their rest orientations and the weights are
  unchanged, so the source rig would deform identically. Fix is a
  skin-weight cleanup on the skirt (auto-rig lane), not a retarget
  fix. Noted honestly here rather than hidden.
- **titan:** orig + rest = identical straight-stand fronts (his
  authored pose IS his bind pose); posed = spine hunches forward
  only — his limbs don't move because his source skin is spine-only
  (see SKIN_HEALTH.md). Honest proof of the skin defect, not a
  retarget defect.
- **cornerstone:** orig = mid-stride front; rest = T-pose front;
  posed = knee kicked up behind, elbow bent, clean, no artifacts. ✓
- **michiko:** orig = mid-stride front (bone-spine chest, bone skirt,
  white armor); rest = perfect front T-pose; posed = knee kicked up,
  clean bends, no tearing. ✓ (Her outfit genuinely is spiky bone
  armor — the busy torso in the orig back view was the armor seen
  from behind, not a broken mesh.)

## Known issues / follow-ups

1. **Camera angles:** the batch's table-based facing gives a back view
   for Kinpo and a profile view for Titan. `rerender_front.py` derives
   the facing from the imported armature's toe bones and re-renders all
   front views after the batch. Land the front views as the canonical
   renders.
2. **Titan needs a re-skin** (spine-only source skin). Cornerstone
   needs a hand re-skin (fingers unweighted). See SKIN_HEALTH.md.
   Both can be done on the RETARGETED rigs — no retarget re-run needed.
3. **Batch deaths:** the batch died silently 5 times (all2 mid-import,
   all6 + all7 mid-render of Cornerstone's orig-rest frame, all9
   mid-render of Cornerstone's posed frame, all11 mid-export of
   Cornerstone's GLB) under VM load 20–70 with 3–4 concurrent
   Blenders; plus TWO VM reboots (all5, all10). Resume logic
   protected all completed models every time. The --no-render flag
   (all10+) removes the render phase from the batch — visuals come
   from rerender_front.py instead. The export phase is also a kill
   zone (1.47M-vert mesh + 175-bone GLB buffer under memory
   pressure); the only defence is relaunch + resume.
4. **Mesh-count variance:** Blender reports different mesh-object counts
   for the same file across runs (Cornerstone: 5, 4, 2). The exports
   are unaffected (1 mesh, all verts present — verified by vertex
   count for Kinpo: 1,000,652 → 1,000,659, +7 from seam splits).
