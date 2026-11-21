# Source skin health — proof set (measured from the source GLBs)

Measured 2026-11-21 ~04:10 UTC by summing JOINTS_0/WEIGHTS_0 per joint
(stride-aware read; weights normalized). The retargets are FAITHFUL to
these skins — the defects below are in the SOURCE assets (all five are
Tripo3D-generated models — mesh nodes are named `tripo_node_*`), not
caused by the retarget. The pose test correctly exposes them.

## Per model

- **cain_elias — HEALTHY.** Pose test moves the mesh 0.964 m; elbow/knee/
  shoulder/spine all visibly bend in the posed render.
- **kinpo — HEALTHY.** Pose test 0.559 m; knee visibly bends in the posed
  render.
- **titan — BROKEN (spine-only skin).** Only 4 of 52 joints carry any
  weight: Hips (59,123), Spine (25,249), Spine1 (8,388), Spine2 (2,626).
  All 48 other joints (arms, legs, head, hands, fingers) have ZERO total
  weight — every vertex's weight is entirely on the spine chain. His
  limbs CANNOT pose: the pose test moves the mesh only 0.081 m (the 20°
  spine rotation alone) and the posed render is identical to the rest
  render. Also: 2 skins with identical 52-joint sets (MixamoRig +
  MixamoRig.001); the mesh node uses skin 0; the spine-only result holds
  under either skin. FIX NEEDED: full re-skin (e.g. Blender automatic/
  heat weights from the mesh + skeleton), then re-run the retarget.
  This is auto-rig-lane work, not a retarget bug.
- **cornerstone — PARTIAL (hands unweighted).** 35/73 joints weighted.
  All 38 zero-weight joints are hands/fingers/palms (both hands) +
  LeftForeArm.001 + LeftToeBase. The limb pose-test bones ARE weighted
  (LeftArm 36,807; LeftForeArm 16,572; LeftUpLeg 102,207; LeftLeg 56,256;
  Spine2 25,659) so the limbs pose, but the hands move as rigid
  extensions of the forearms — fingers cannot articulate. ASYMMETRIC:
  RightHandThumb1/2/3 have weights but LeftHandThumb1/2/3 do not;
  LeftHandPalm4 has weights but RightHandPalm4 does not. FIX NEEDED:
  hand re-skin for finger articulation.
- **michiko — HEALTHY.** 71/73 weighted; only LeftPelvis/RightPelvis
  are zero-weight (helper bones — normal, they carry no skin).

## Implication

The proof set is 3/5 fully poseable (Cain, Kinpo, Michiko), 1/5 limbs-only
(Cornerstone — hands rigid), 1/5 spine-only (Titan — needs a re-skin
before he can pose at all). The retargeted GLBs preserve each source
skin exactly (rest-pose vertex delta 0.0000 m on all five), so the
re-skin work can happen on the RETARGETED rigs (175-bone 2K26 names) —
no need to re-run the retarget after re-skinning, just re-export.
