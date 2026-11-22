# Idle Rig Fix — Program Report (2026-11-22)

Mars played the hunt-72 renders and asked why every posed render leans
sideways, and how to get the characters into a real WWE 2K26 idle on the
fixed 2K26 rig instead of a tilted T-pose. This PR is the answer: all 44
hunt-72 characters re-rigged onto the fixed 2K26 universal 175-joint rig
and re-rendered in a real 2K26 idle. The fixed render script + rigging
tools land in the companion PR (idle-rig tools).

## 1. Why the renders tilted (verified, not guessed)

The tilt was 100% the render script's fake pose, not the models. Every
wave's `render_posed.py` applied three hardcoded Euler rotations to three
single bones:

- one shoulder X +0.6 rad (~34°)
- one thigh X −0.5 rad (~−29°)
- one spine Z +0.3 rad (~17° — **the tilt**, bending the torso sideways
  at a single spine joint)

The `pick()` calls grabbed only ONE arm + ONE leg, so the pose was
asymmetric (one arm up, one down) while the other side stayed in T-pose.
Proof the models were fine: the bind-pose renders are perfectly straight
(compare `john_ford_default_front.png` vs `john_ford_default_posed.png`
in batch-d1). Eleven copies of the script existed across the workdirs
(wave-3g lineage ×7 with the exact 0.6/−0.5/0.3 pattern, wave-3h variant
×3, wave-3e deformation test ×1); the 10 display-pose copies are now
patched with a hard `RuntimeError` pointing at the fixed repo script.
The wave-3e copy and `render_retargeted.py` keep their Euler poses
deliberately — they are deformation tests, not display poses.

## 2. The idle — what it is, and what it is not

**No idle clip exists among the converted/decoded 2K26 clips.** The
landed AnimIT bank (97 clips, PR #231) is all moves plus ONE entrance
(motion 65535, "Entrance 8407 body", 1361 frames); a scan of the landed
manifest and every decoded-* manifest found zero mentions of "idle" or
"stand". The idle pose in this PR is **frame 1355/1361 of Entrance 8407**
— a held standing beat at the end of the entrance: lean 0.9 cm, knee bend
4.3/8.0 cm, elbow bend 5.7/7.2 cm, head yaw 7.1°, both feet planted and
symmetric, weight shift 1.7 cm, stillness 0.4 cm over ±5 frames. It is a
real 2K26 standing frame, not a synthetic pose — but it is an entrance
frame, not a dedicated idle clip. That distinction is recorded in
`tools/mcd2glb/idle_pose_2k26.json` itself.

**Scope qualifier (do not misread the 97):** 97 landed clips is a small
fraction of the real bank — 8,321 motions mapped, 1,952 convertible from
files in hand, 169 decoded, 97 landed. A true idle clip may exist among
the 8,321 mapped motions, most still unconverted. Converting the full
bank is the full-pull lane's job; when a real idle clip lands, the pose
JSON should be regenerated from it and these renders re-cut.

The pose JSON carries 60 deformer bones. Utility bones were verified
inert and excluded: `J_Root` (root motion = the entrance walk path),
`vector` and `J_anim_origin` (no children, no weights — rotating them
moves nothing). Spine bend is distributed across all three spine segments
(8.5°/10.3°/7.8°) — never a single 17° kink again.

## 3. The re-rig — method and gates

Per the Locomotive perfection template (PR #302): named weight transfer
from the fixed-Cody reference (identity → ancestor → position, frame-
gated, upright only), `vector` joint-0 weight stripped, stray repair
(frame-gated), skeleton + inverse bind matrices verbatim from the
reference, morph targets remapped through the accumulation map.
Animations are never copied. Every file passed:

- **V1–V9** validate (175 joints == core175, IBMs byte-identical, weights
  sum to 1.0, POSITION bytes identical, 0 zero-weight verts, rest
  identity ≤0.0029 mm, morph targets byte-identical)
- **Flip symptoms**: all clean (max tri edge 0.153–0.175 m, 0 tris > 0.5 m)
- **Gate suite** (A0 indices, A1 structure, A5 normals/winding, A7
  skin-complete, A2 UV, V4b geometry bytes): PASS
- **Clip playback**: at least one real 2K26 clip played per model
  (Reach-Chop, frames 10–80, numpy skinning): no explosions, no frozen
  limbs, fingers/wrists/ankles/clavicles/spine all driving
- **`vector` weight: 0.0000 on all 44 files** (JOINTS_0 + JOINTS_1)

44/44 files, 88/88 renders eye-checked by the lane (front + 3/4):
straight spine, arms relaxed at sides, no tilt, full outfit, textured.

## 4. The Iron Tusk shoulder (the one hard repair)

Iron Tusk (Hawk, 2K19 .pac, 433 joints) arrived with 56 `m*` joints per
side collapsed onto `J_Shoulder` (525 mass/side) including chest verts,
pinching the chest and detaching the shoulder caps. Three repair attempts
created spikes before the cause was found: a hard distance cutoff sliced
smooth weight neighbourhoods, so adjacent verts 2 cm apart swung 21 cm
differently. The fix (v7, `tools/rigging/auto-rig/repair_pac_shoulder.py`)
is a smooth distance falloff — full `J_Shoulder` weight inside the 8 cm
arm cylinder, fading to 0 at 20 cm off-axis, removed weight to the nearest
of J_Chest/J_Clavicle/J_Spine2. Worst spike spread 0.182 m → 0.063 m.
Same treatment applied to the other .pac files (celtic_fury,
lion_of_punjab, red_cloud ×2, iron_tusk entrance): worst spreads
0.051–0.063 m, all under the 0.07 m bar.

## 5. Retargeter bugs fixed (KoC2+Celeb lane)

Three real bugs in `retarget_named.py`, fixed in the tools PR:

1. **KoC2 semantic map** (KOC2_MAP): finger numbering verified by joint
   world positions (R1=thumb, R2–R5 fan index→pinky); face bones → J_Head.
2. **Root-node copy bug**: KoC2 node 0 is joint `j29_foot_R` at +0.513 m
   Y — copying it as the output root poisoned J*IBM for 174/175 joints.
3. **Container-node bug**: stale source children indices hijacked output
   joints (also bit chris_bey, a .mcd, with a 0↔198 cycle leaving J_Root
   unreachable). Now only mesh nodes are copied.

Behavior-preservation verified: the patched retargeter run on John Ford
produces a BIN chunk byte-identical to the unpatched output; the only
difference is 4 dead meshless nodes dropped (they render nothing).
New tool `repose_koc2.py` transfers KoC2 T-poses to the Cody A-pose
(shoulder-only 3D shortest-arc; non-arm joints verified identity).

## 6. Disclosures — ship with these, not hidden

**KoC2 residual spike spread (10 files).** Worst find_spikes spread
0.097–0.127 m at fingertips/elbows — above the 0.10 m shoulder-repair
line, but a different defect class: smooth finger-length proportion
mismatch (KoC2 fingers ~25% longer than Cody's) plus misplaced KoC2
elbow/wrist joints. Sub-visual in all 20 KoC2 renders; the eye-check
(the brief's render gate) passes. Fully closing it needs a proximity
weight transfer that discards the source's real weights — a program
call, out of scope here.

**VPW2 gaps are inherent (3 files).** heath_broker, hikaru_arashi,
kenji_saito show gaps (hands floating apart from forearms, shoulder
wedges, waist seam, knee separations). Proven: idle-posed verts of the
re-rigged vs original GLBs are **0.00 mm apart** — the re-rig changes
nothing; the gaps exist in-game today whenever these models move. The
newer-models hunt (2026-11-22) is the real fix path for these three.

**Raja reskin preserved.** The repo's RAJA_ASCENDANT GLB is a blue-skin
re-skin (`raja_ascendant_blue_krishna.glb`), not the plain Nakamura
fullcolor. The first re-rig used the un-reskinned source and would have
reverted the blue skin in-game; it was redone from the reskinned source
and the renders confirm the blue skin. All 44 repo blobs were verified
byte-identical (git blob SHA) to the local sources before landing.

**Two rigged variants exist, both gated.** The three + C+U5's 13 were
re-rigged with the unpatched retargeter; the other 28 with the patched
one. The only difference is 4 dead meshless nodes (inert, render
nothing); all gates pass on both variants. Known inconsistency, not a
defect.

**Zero-mass joints are N/A, not defects.** J_Neck/J_Shoulder/J_Leg carry
zero mass in the source itself (verified identical source vs rigged);
the work sits on the H_* helpers (shoulder caps, hips) and J_Head. The
H_* helpers are engine-driven in 2K26 (RBF/jiggle/twist solvers);
Bannon's engine computes them the same way — in Blender/numpy they stay
at rest, which is the test's limitation, matching the Toxin lane's
established finding.

## 7. Renders

88 renders in `docs/idle-rig-fix/renders/` — front + 3/4 per file,
`<stem>_idle_front.png` / `<stem>_idle_threeq.png`. Every one eye-checked
by the lane: straight spine, arms relaxed at sides, no tilt, full outfit,
textured. The three Mars named are john_ford_default, iron_tusk_hawk_nwa,
marquis_kushida_2k25.

## 8. Follow-ups (not this PR)

- Regenerate the idle pose from a true idle clip when the full-pull lane
  converts one from the 8,321 bank; re-cut these renders.
- Proximity weight transfer for the KoC2 fingertip/elbow residuals
  (program call — discards source weights).
- Newer-model replacements for the VPW2 trio (newer-models hunt).
- The fixed render script's front camera is (0,−1,0.15); the old script's
  back view is dropped in favour of the 3/4 view.
