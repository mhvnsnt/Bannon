# STEER — Raw-converter GLBs have MIRRORED rest frames (Goldust finding, 2026-11-22 ~14:13)

From the Goldust show-me lane (20675fb9, done): the raw-converter
skeleton's rest frames are MIRRORED vs the fixed universal rig — spine rest
orientations differ by exactly 180°, and rest positions mirror about the
hips in Z (chest z=0.753 vs 1.421, head z=0.398 vs 1.776, feet z=2.073 vs
0.099). Direct pose application on a raw-converter GLB MANGLERS the pose
(tentacle arms, tangled legs) — it is NOT a bad model.

FIX: conjugation retarget per joint — T_g = B_g^-1 . B_r . T_r . B_r^-1 . B_g
— verified numerically BEFORE rendering (max deformation mismatch 0.040 deg
/ 0.0000 m across all 60 pose bones, mean 0.006 deg) and confirmed visually
in the Goldust renders.

REUSABLE KIT (~/workspace/bannon-goldust-showme/): render_goldust.py
(retarget version), ref_rest_world.json (fixed-rig rest matrices),
verify_retarget.py (the proof script).

This affects EVERY raw-converter GLB, not just Goldust. Eddie SS2005 and
all future pre-extracted converts render through this path — do not apply
poses directly to a raw-converter GLB. The tilt-fix 44 worked because they
were re-rigged first.
