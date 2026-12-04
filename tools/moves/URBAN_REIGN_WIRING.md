# Urban Reign → Bannon: gaps & open questions

Converter: `ur_bank_to_bannon.py` (+ `ur_reference_skeleton.json`,
`ur_bone_map.json`, `verify_ur.py`). Verified on two proof moves (see
`verify/verify_report.md`) and a dry-run decode of all 829 general-bank clips.

## Mars's calls (still pending — do NOT decide these here)

- **D3 — subset**: which of the 1,151 moves (484 named, 667 unnamed) go into
  Bannon. The converter converts any clip; it does not pick the subset.
- **D5 — names**: verbatim `ur_name` vs Bannon-rename. The converter never
  renames and never guesses a name for an unnamed clip (`ur_name` stays null
  unless the caller passes `--name` with a sourced name).
- **D4 — weapon clips**: the 114 `ur-general-weapon` clips convert the same
  way (body motion only — the weapon prop itself is not in the clip data).
- **D6** (per the Bannon-repo README): open; see that README.

## Known converter limitations (measured, not guessed)

1. **Ground moves, falls, throws, and flips don't convert correctly.** The
   .gyu data has no root-rotation track (21 tracks = root position + 20
   rotations for game bones 0–11, 13–20), so the pelvis can never tilt: the
   FK keeps it at bind orientation. Standing moves are fine (the pelvis
   stays roughly upright), but anything where the body leaves the upright
   stance breaks: a lying fighter keeps an upright pelvis and the legs fold
   through the floor; a flip/throw whips the limbs through impossible poses
   (worst seen: general-30frame ur_m006, a hand teleporting 7.40 m in one
   frame as the body inverts). Sweep of all 829 general-bank clips, BEFORE
   the floor clamp: 21 ground moves (pelvis < 0.5 m at frame 0), 302 clips
   with floor penetration (worst −5.05 m — a 5.7 m rooftop fall), 84 clips
   with a >0.5 m/frame step. AFTER the floor clamp (default on): 0 clips
   penetrate the floor, 70 still have a >0.5 m/frame step (the flips/throws,
   concentrated in the 30frame bank: 46 of 373). The clamp guarantees
   playability (a fall becomes "fall to the floor and lie there") but does
   not restore the true motion — that needs the root orientation, which the
   shipped data does not contain (runtime capture per the Phase-4 spec, or
   a root-orientation estimator). Map variant (b) (track 13 as root
   rotation, legs shifted by one) was tested and does NOT fix it — the
   track-13 delta is only ~13°, not the ~90–360° a lying/flipping body
   needs, and it pushes the head under the floor. The `_ur` block records
   `floor_clamp_max_lift_m` per clip so the Bannon side can identify
   clamped clips (574 of 829 had the clamp engage; most lifts are small
   foot dips, the large ones are the falls).
2. **Single-frame spikes in the teardown's .gyu decode.** char001 ur_m000 has
   57° one-frame jumps in the spine track (keys 20, 24) and 45°/34° jumps in
   the elbow tracks — physically impossible, i.e. decode artifacts, present
   in both the GLB-embedded and pack shapes. The converter applies a median-3
   de-spike (default on, `--no-despike` to disable) plus the AKI [1,2,1]/4
   pass. The underlying decode glitch belongs to the teardown lane.
3. **Frame map is a reflection (G5 mirror caveat).** Bannon(x,y,z) = UR(x,z,y)
   keeps the correct arm/leg on the correct side but flips spin chirality
   (a clockwise spin in UR reads counter-clockwise in Bannon). This is forced:
   UR's (forward, up, left) triple is left-handed, Bannon's is right-handed,
   so no proper rotation preserves all three. Validate handedness against
   real Urban Reign footage (an asymmetric one-armed strike) before trusting
   the mapping — AKI-RETARGET-PLAN §5 Q6 / §6.1 G5.
4. **Horizontal root motion is dropped (AKI v1 parity).** Only pelvis height
   varies; the run-up travel is recorded in `_ur.root_travel_m` /
   `_ur.root_travel_dir_ur` (lariat: 0.95 m). Note the UR clip's travel is
   90° to the bind facing (the lariat runs toward UR +Y while facing +X) —
   the engine's strike path moves the fighter forward, so a lariat reads as
   a forward lariat in Bannon. If the Bannon side wants true-to-UR staging,
   the approach direction needs the travel vector from `_ur`.
5. **Pelvis height reflects the UR stance, not Bannon REST.** Proof moves land
   at pelvis ≈ 1.01 m at frame 0 (Bannon REST 0.90): UR's stance is
   straighter-legged than Bannon's guard, and the FK substitutes Bannon's
   longer legs. This is the retarget working as designed (joint angles
   preserved, Bannon proportions), not an error. Head lands at 1.70–1.78 m
   (REST 1.67). Feet plant at ≈ 0.05 m.
6. **Bone 8 (left shoulder) bind is mirrored, not observed.** Bone 8 is dead
   (zero vertex weight) in char001/char002 and live-but-unalignable in
   char004/020/031/032 (Kabsch RMS 0.11–0.22 — those fighters' skeletons are
   not rigid transforms of the reference frame). Its bind is the sagittal
   mirror of char002's bone 4. Supporting evidence: char002's bone 9/10
   exactly mirror char001's bone 5/6 (error 0.0), and the verification's
   left arm behaves sanely (elbow angles, hand heights match the right arm's
   pattern). If the left arm ever looks wrong in-engine, this is the first
   suspect.
7. **Leg binds are constructed, not measured.** char001's leg bones are dead,
   so hip/knee/ankle binds come from char001's leg-mesh shape (straight-down
   legs, knees on the hip–ankle line, hips just below the pelvis) with frames
   oriented from the lariat delta analysis (hip/knee flex about euler-X,
   ankle about euler-Z). Only the directions matter (the FK substitutes
   Bannon lengths). Per-fighter leg lengths disagree in the source data
   (char001 mesh span ≈ 0.38 units vs char005 bone lengths 0.86) — the
   converter does not depend on UR leg lengths, so this does not affect
   output, but it means the leg-length scale cross-check is unreliable; the
   scale s = 1.06 comes from the spine ratio alone.
8. **Scale s = 1.06 (spine ratio) is approximate.** It only scales the root
   translation (travel distance, pelvis bob). A ±5% error moves the run-up
   by ±5 cm — negligible for the physics. The leg-based cross-check is
   unreliable (see 7).
9. **The 5 P1 records need a live emulator capture** (records 6, 10, 11, 12,
   14: `cbco_screw_r`, `moco_d_jumpk_f`, `moco_d_jumpk_y1`,
   `moco_d_jumpk_y2`, `moco_doubleairk_f`): no source bank in the shipped
   disc; needs a PCSX2 RAM capture. The converter cannot produce these moves
   until their source banks exist.
10. **Per-fighter assignment of the 829 general-pool motions is still owed**
    (runtime capture per the Phase-4 spec). The converter converts any
    general-pool clip against the char001 reference; which fighter plays
    which clip is a movelist question, not a converter question.
11. **31 native vs 41 proxy-only fighters.** Only 31 fighters have native
    animation embedded in their GLBs; the other 41 (proxy-only) have no
    per-fighter motion — their moves come from the general pool (see 10) or
    not at all. The converter works for any fighter whose GLB/bank exists;
    it cannot invent motion for fighters without source data.
12. **H1-vs-H2 / true node graph.** The converter works in game-bone space
    (bone-ID reading of MB2NODE + PARENT_GAME), validated three ways (bake
    code, lariat euler analysis, arm-swing mechanism). The true node graph
    was never found in any shipped file; the remaining discriminating test
    is a PCSX2 capture of the game's evaluated skeleton. If that capture
    contradicts the game-bone reading, the track→bone routing (currently
    track index = game bone index) is the single place to change.

## What was verified (numbers in `verify/verify_report.md`)

- char001 ur_m000 `cbco_bckrariat` (71f) + char002 ur_m010
  `cbco_mapahanchi` (60f): frame counts exact, 0 NaN, durations exact,
  key times monotonic, raw-FK segment lengths exact (std 0.0, mean err 0.0),
  feet plant at ≈ 0.05 m, max per-frame step 0.247 m (lariat, sustained
  swing) / 0.137 m, lariat hand peaks at 2.11 m (overhead swing), yaw
  +25.7° / −2.4°.
- Dry-run decode of all 829 general-bank clips: 0 non-finite deltas.
- Bank input shape proven end-to-end (general-normal ur_m001/ur_m003/ur_m005
  convert with pelvis ≈ 1.0 m); falls/throws/flips/ground moves in the pool
  expose limitation 1 above (floor-clamped, playable, poses approximate).
- Full-pool sweep (post-clamp): 829 clips, 0 floor penetration, 70 with a
  >0.5 m/frame step (flips/throws), 21 ground moves by pelvis height.
