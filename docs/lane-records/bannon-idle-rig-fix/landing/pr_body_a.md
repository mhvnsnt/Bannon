# Idle rig fix — tools: real 2K26 idle render script + rigging tools

Companion to the models PR (44 hunt-72 characters re-rigged + idle
renders). This PR kills the fake pose at the source so no future render
tilts again.

## Why

Every posed render leaned sideways because `render_posed.py` applied
three hardcoded Euler rotations to three single bones — one shoulder
X +0.6, one thigh X −0.5, one spine Z +0.3 (~17°, the tilt, bending the
torso sideways at a single spine joint) — asymmetrically (one arm + one
leg only). The models were fine; the pose was the defect.

## What lands

- **`tools/mcd2glb/render_posed.py` (REPLACE)** — applies a real 2K26
  standing frame instead of Euler rotations. Front + 3/4 views,
  `<name>_idle_front.png` / `<name>_idle_threeq.png`. Keeps the old CLI
  (`[glb_dir] [out_dir] [ONLY names...]`), resumable skip, and the
  importable `pose_model(arm_obj)` (diagnostic scripts import it).
- **`tools/mcd2glb/idle_pose_2k26.json` (NEW)** — the idle pose: frame
  1355/1361 of AnimIT Entrance 8407, 60 deformer bones. **No idle clip
  exists among the converted/decoded 2K26 clips** — this is a held
  standing beat at the end of an entrance, the closest real standing
  frame in the landed bank (97 clips; the full bank is 8,321 mapped,
  most unconverted — when the full-pull lane converts a true idle clip,
  regenerate this JSON and re-cut the renders). The `source` field
  states this plainly.
- **`tools/rigging/auto-rig/retarget_named.py` (REPLACE)** — three real
  bugs fixed by the KoC2+Celeb lane: KoC2 semantic map (KOC2_MAP, finger
  numbering verified by joint world positions), root-node copy bug
  (KoC2 node 0 is `j29_foot_R` at +0.513 m Y — poisoned J*IBM for
  174/175 joints), container-node bug (stale source children hijacked
  output joints; also bit chris_bey with a 0↔198 cycle). Verified
  behavior-preserving: BIN chunk byte-identical on John Ford vs the
  unpatched retargeter; the only difference is 4 dead meshless nodes
  dropped.
- **`tools/rigging/auto-rig/repose_koc2.py` (NEW)** — KoC2 T-pose →
  Cody A-pose transfer (shoulder-only 3D shortest-arc; non-arm joints
  verified identity, IBMs recomputed).
- **`tools/rigging/auto-rig/repair_pac_shoulder.py` (NEW)** — v7 smooth
  distance-falloff repair for .pac/JBOY shoulder collapse (full
  J_Shoulder weight inside the 8 cm arm cylinder, fading to 0 at 20 cm
  off-axis). Hard cutoffs were tried first and created spikes.
- **`tools/rigging/auto-rig/verify_clip_playback.py` (NEW)** — plays a
  real 2K26 AnimIT clip on a rigged GLB via numpy skinning; checks no
  explosions, no frozen limbs, fingers/wrists/ankles/clavicles/spine
  all driving. Repo-relative; `--clips-dir` / `BANNON_CLIPS_DIR` for the
  clip bank (clips live outside the repo).
- **`tools/rigging/auto-rig/find_spikes.py` (NEW)** — flags verts whose
  idle-pose displacement diverges sharply from triangle neighbours
  (the spike detector that caught the repair regressions).
- **`tools/rigging/auto-rig/clip_fk.py` (NEW)** + **`skeleton_ref_26.json`
  (NEW)** — AnimIT clip forward kinematics (FNV-1a bone hashes, Mg basis
  change) and the 166-joint 2K26 skeleton reference.

## Notes for the merger

- `render_retargeted.py` KEEPS its 0.3 spine Z deliberately — it is a
  deformation proof, not a display pose. Do not "fix" it.
- The 10 workdir copies of the old `render_posed.py` are patched with
  a hard `RuntimeError` pointing here (not in this PR — workdir-only).
- Base SHAs verified at push time: both REPLACEd files unchanged since
  the staged versions were diffed (render_posed `f24926ac`, retarget
  `19d7618f`).

Full program record: `docs/idle-rig-fix/REPORT.md` (models PR).
