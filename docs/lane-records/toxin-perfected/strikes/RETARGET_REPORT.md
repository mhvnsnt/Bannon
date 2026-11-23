# RETARGET REPORT — Sting STRIKE SHOWCASE (Toxin-perfection lane)

**Date:** 2026-11-21. **Order:** Mars ~17:07 EST (showcase video authorized for this lane).
**Model:** `rigged/sting_havoc89_rigged_fixed.glb` — Sting (Halloween Havoc '89,
default attire) on the 2K26 universal 175-joint rig, FIXED converter (ZYX Euler,
PR #264), vector-strip fix applied in place ~18:18 EST (see §7).
**Deliverables (this dir):** `video/sting_strike_showcase.mp4`,
`frames/<strike>/f_*.jpg` + `contact.jpg`, `frames/contact_sheet.jpg`,
`poses/` + `camera/` (precomputed retarget data), scripts
(`clip_fk.py`, `analyze_clips.py`, `detail_clips.py`, `prep_poses.py`,
`add_cam_yaw.py`, `probe_strikes.py`, `render_strikes.py`,
`assemble_video.py`).

## 1. The 166↔175 mapping — RESOLVED

The discrepancy is resolved, not worked around. Three measured facts:

### 1a. Hash → bone name: FNV-1a 64 of the name

Clip JSONs key bones by `bones[].hash`. The hash is **FNV-1a 64 of the bone
name** (same function the AnimIT porter uses for clip names in
`animit/app/Porter/engine/k26/k26.py`). Verified: 72/73 tracks in the chop
clip match `skeleton_ref_26.json` names by FNV-1a 64; the 1 unmatched hash
per clip is an identity dummy track (see §1d).

### 1b. The 166 AnimIT skeleton is a strict subset of the 175 universal rig

| Set | Count | Members |
|---|---|---|
| AnimIT 166 (`skeleton_ref_26.json`) | 166 | All in the universal rig |
| Universal 175 (fixed GLB) | 175 | 166 + 9 face joints |
| **In 175 but NOT in 166** | **9** | `J_Eye_L`, `J_Eye_R`, `J_Jaw`, `J_Tongue1–4`, `J_lowerTeeth`, `J_upperTeeth` |
| **In 166 but NOT in 175** | **0** | — |

Every AnimIT joint exists in the universal rig, same name, same parent
(the only hierarchy difference is the GLB's scene-root node above the two
roots `vector` / `J_Root`). The 9 extra universal joints are the face rig:
no body-motion clip ever drives them (they carry skin weight — eyes ~1000,
teeth, jaw, tongue — and stay at rest in clip renders, which is correct:
face animation is a separate system, not part of body clips).

### 1c. What the clips actually drive: 72 bones

Union across all 97 landed clips: **74 hashes = 72 named bones + 2 dummy
hashes.** Per clip class:

| Clip class | Clips | Named bones driven |
|---|---|---|
| 73-track | 39 | 72 (full body incl. every finger, toe, clavicle, all 3 spine segments, wrists, ankles + cam/dock/FootIK markers) |
| 64-track | 14 | 63 (72 minus the 9 cam/dock/FootIK markers) |
| 26-track | 44 | 25 (core body chain, no fingers, no markers) |

The **94 AnimIT joints never animated in any clip** are all engine-driven
helpers: every `H_*` bone (jiggle, RBF, twist, volume, deltoid, bicep,
lat/pec/gut/quad helpers) plus the finger/toe `_stub` end bones. In the
game these are driven procedurally (jiggle physics, twist distribution,
RBF), not by clips. In a clip-driven render they ride rigidly with their
`J_*` parents — which is source-faithful, **not** bone limiting: the
helpers carry skin weight (54 `H_*` bones weighted, e.g. `H_Hip_OS1` ~940)
and move with their parents, so the mesh follows correctly.

**No-bone-limiting scope, stated honestly:** every joint the source clip
drives moves on the model — fingers (all 4 segments + thumb), wrists,
ankles/feet, toes, clavicles, all three spine segments independently
(`J_Spine1`, `J_Spine2`, `J_Chest` each get their own clip track). The 103
joints at rest (94 helpers + 9 face) have no clip track in the source; no
motion was invented for them. The 26-track clips carry no finger tracks,
so fingers stay at rest in those strikes (source-faithful — the source
has no finger data there).

### 1d. The two dummy hashes

`9A7CE19BAA54C278` and `4914E7A0F409752C` appear as exactly one track per
clip (26 = 25+1, 64 = 63+1, 73 = 72+1). Both verified identity in every
clip checked (q always (1,0,0,0), t always (0,0,0)). They match no bone
name under FNV-1a 64 (including the 9 face joints). Ignored safely.

## 2. Rest-pose correspondence — EXACT

The fixed GLB's rest pose equals the 2K26 rest (`skeleton_ref_26.json`,
ZYX Euler) conjugated by **Mg = diag(1,−1,−1)** (180° about X) with cm→m,
measured on all 166 joints:

- Max rotation error: **0.000002°** (re-verified on the post-vector-strip GLB)
- Max translation error: **0.000000 cm**
- Hierarchy identical (modulo the GLB scene root)

So the clip→GLB retarget is a pure basis change, no fitting, no IK, no
re-proportioning (source and target are the same skeleton):

- `R_target_gltf = Mg @ R_clip_2k @ Mg^T` — as quaternions: `(w,x,y,z) → (w,x,−y,−z)`
- `t_target_gltf = Mg @ t_clip_2k × 0.01` — as vectors: `(x,y,z) → (x,−y,−z) × 0.01`
- Blender pose (bone-local, applied directly — see §3):
  `pose_q = R_rest_local⁻¹ @ R_target_gltf`,
  `pose_loc = R_rest_local⁻¹ @ t_target_gltf`

## 3. The flip question — NO flip applies on the clip side

"All 2K26 skeletons ship upside-down" was a defect of the OLD converter
(XYZ Euler), not a property of the clip data. The fixed GLB is already
ZYX-correct (J_Head 1.776 m, J_Foot_L 0.099 m — verified). The clip JSONs
are raw decoder output in 2K26 space; the only transform they need is the
Mg basis change above (a proper rotation, det +1 — not a mirror).

Blender import check (probe): the importer's `bone.matrix_local` equals
the GLB node world matrix left-multiplied by ONE uniform rotation
K = +90° about X (K spread across 10 bones: 1.44e-05; |K − Cx| = 4.37e-08).
Because the pose quaternions/locations are bone-local quantities, K
cancels in every parent-relative product and they apply directly in
Blender. **Probe validation: posed joint world positions match independent
Python FK to 0.00 cm worst-case** (10 check joints incl. both wrists,
head, feet, knees, at the chop contact frame).

The parent lane's flex-axis finding (REPORT.md §4b — Blender local-X
posing twists rather than flexes) does not affect this retarget: no naive
poses are used anywhere; all motion comes from clip quaternions.

## 4. Clip analysis — attacker vs receiver

Clip names (`<move>a<nnn>` attacker / `<move>b<nnn>` receiver) are
recoverable from the clip hash by FNV-1a 64 brute force for 46/97 clips
(all motions ≥ 11704 + 50xxx). The strike motions (40/54/130/132/133/825/
4662) use a different naming scheme — attacker vs receiver was read from
the motion itself by FK (root travel, hips height, fist/foot extension +
speed, elbow trajectories). Full numbers: `clip_analysis.json`,
`detail_clips.py`.

Findings that decided the picks:

- **Motion 40 (Punch reversal, 6 clips) — CORRECTED 2026-11-21 ~20:30 UTC:**
  the first pass picked windows/contacts from HIPS-frame fist-forward
  peaks, which LIE when the hips twist (the punch rotation). The
  reliable punch signals are TRUE finger curl (vs rest — the rest local
  rotations are 10–38°, so curl-vs-identity is meaningless) + wrist
  speed + world height (`scan_punches.py`). Re-scanned all 6:
  - Only **2 clips contain a real punch**: 5D92D84640BB2601 (LEFT fist
    clenches to 74°, drives to head height 1.65 m at 6.5 m/s, f25–55)
    and A872E43D4D8E115D (RIGHT fist 74°, 68 cm forward, 8–9 m/s,
    f30–60). These are strikes 1–2.
  - A86BD03D4D87D0B3 (first-pass "left punch") has NO fist — left curl
    constant 26.6° for the whole clip — and f70–130 is a reversal
    flail (left arm whipped up to 1.79 m, hand loose). CUT as a punch.
  - 5D99464640C04C99 (first-pass "uppercut") is a DOWNWARD open-hand
    swipe (curl constant 8.5°, wrist 1.82 → 0.84 m) — not an uppercut.
    CUT; no uppercut exists in the 97.
  - 5D8F564640B81344 (curl constant 26.6°, speeds ≤4.3 m/s) and
    5D95D84640BD5BD8 (curl constant 26.6°, arms sweep up loose) show
    no punch throw — reverser/counter clips, not used.
- **Motion 54 (Running Forearm, 5 clips) — NO CLEAN FOREARM (cut):**
  all 5 clips checked by FK + probe renders (`probe_forearm.py`).
  FB73BBFF458A7607 (first pick): f20–110 is a bent-double run
  (head below chest level, arms dangling — the fast elbow at f5–10 is
  the running arm pump, seen from behind in the probe). FB73BAFF458A7454:
  a leap (hips 0.86→1.19 m) with the right arm swinging up, never
  driving forward as a forearm; the right knee stays cocked but never
  drives either. FB73B9FF458A72A1: both arms swing (run pump) then a
  bent-over run. FB73BDFF458A796D: a flip (hips 1.20 m, head below
  chest). FB7035FF45875C7E: goes to the floor (receiver). The forearm
  impact itself is not cleanly visible in any solo clip — CUT, not
  faked.
- **Motion 130 (Kick to Head breaker, 4 clips) — NO CLEAN KICK (cut):**
  the 160f/64-track clip's foot NEVER leaves the ground (0.10–0.17 m
  for all 160 frames) and never moves fast relative to the hips
  (max 4.2 m/s) — he crouches, stands, takes a step, and stands; the
  render at f60 shows both feet planted, bent over, no kick. The
  "foot 37.8 cm @f41" was a hips-frame artifact (the foot is FROZEN,
  spd 0.0, at f41). The other 3 are receivers flat on the ground
  (hips 0.12–0.18 m; one leg flails to 0.94 m while supine). CUT.
- **Motion 132 (Right Elbow breaker, 4 clips) — NO CLEAN ELBOW (cut):**
  all 4 re-scanned in WORLD space (the first-pass "13.7 m/s @f179"
  was a hips-frame artifact — the elbow's world speed in f140–220 is
  ≤2 m/s, arms at his sides). 48A34DD0A120E584: the only fast elbow
  is a 9.8 m/s snap at f105, but the probe shows a reach-then-spin
  (both arms reaching forward at f100, right arm whipping out
  sideways at f105) — a grapple/spin, not an elbow. 48A34ED0A120E737:
  6.4 m/s at f195 is a guard-up then hand-to-face (a defensive
  reaction — the one GETTING elbowed). 3DE78AB6642334E4 / 3E067FB6643DD2C2:
  max 4.4–4.5 m/s, no throw. The elbow impact isn't cleanly visible
  solo in any clip — CUT, not faked.
- **Motion 133 (Back Elbow breaker, 4 clips) — RE-WINDOWED:** the real
  whip is at f200 (10.1 m/s world, attacker kneeling, hips 0.58 m),
  not f188 (slow cock phase). Window f170–230, contact f200.
- **Motion 825 (Kick Reversal, 16 clips, all 26-track):** most are the
  hold aftermath (foot held high, speeds <2 m/s). One showed a
  "clean kick throw" by chest-frame FK (foot 13→59 cm @f32, back down
  by f45) — **CORRECTED by the parent-lane look-check (see §5):**
  world-space FK shows the foot going BACKWARD (63 cm behind the
  hips at f32, never forward — max +13.7 cm over the window), and the
  renders show a small foot lift with the knee bent, not a kick. The
  chest-frame "forward" pointed sideways/backward on a twisted torso
  — the same trap as the hips-frame lesson (§8). CUT.
- **Motion 4662 (Reach – Chop, 1 clip):** clean right-hand chop
  (42.3 cm fwd @f45, 14.0 m/s).
- **Clotheslines (11704/11706/18152):** attackers identified by clip
  name (a-side). Sliding: the attacker runs, slides (hips 15 cm),
  arm whips out (wrist lateral 92 cm @f20).

## 5. The 5 strikes — sources + verdicts

All 5 strikes come from the 2K26 AnimIT 97 (PR #231). The pooled library
(VPW2/KoC2/2K24/2K25) was NOT needed: the 97 yielded 5 distinct clean
strikes, so no cross-game retarget was introduced. (A knee strike, an
uppercut, a running forearm, a right elbow to the head, a kick to
the supine head, and a mid kick exist in no 2K26 clip as a clean strike;
none is claimed — see §4/§8.)

> All 5 verdicts below are from the look-check of the rendered contact
> frames + video (completed 2026-11-21 ~23:00 EST; mid-kick cut by the
> parent lane 2026-11-22 ~00:15 EST after a world-space FK re-check).

| # | Strike | Clip (motion) | Window (60 fps) | Contact | Tracks | Verdict |
|---|---|---|---|---|---|---|
| 1 | Left hook | 5D92D84640BB2601 (40) | f20–80 | f54 | 64 | PASS — fist clenches to 74°, rises from low guard to head height and sweeps across the face (f54, elbow bent — a hook, not a straight); boots clean, front 3/4. The hand opens at f60 when the reversal catches it, so the window ends the strike there. |
| 2 | Right overhand punch | A872E43D4D8E115D (40) | f25–85 | f59 | 64 | PASS — fist clenches to 100°, rises above the head (1.82 m) and drives down-forward; at f59 the fist is extended forward at chest height, arm nearly straight, still clenched. An overhand, not a straight — labelled honestly. |
| 3 | Overhand chop | 17926A6CD2694320 (4662) | f10–80 | f45 | 73 | PASS — front 3/4, right arm extended laterally, hand OPEN (knife-hand edge, fingers spread — correct for a chop), body leaning in, boots clean. (First look-check hit the wrong frame — f_0009 is clip f28, mid-turn, back-right view; the true contact is f_0018 = clip f45.) |
| 4 | Back elbow to gut | A4ABFD99BAB14590 (133) | f170–230 | f200 | 73 | PASS — kneeling attacker, right elbow cocks (f196, fist at chest) then whips at 10.1 m/s as the torso twists violently through (f200–204, spin-through with arm extended). Reads as a back elbow in motion; the contact still is mid-twist (dynamic, less posed). |
| 5 | Sliding clothesline | 650300B75FD7102D (11704a000) | f0–90 | f16 | 73 | PASS — run in, right arm extends horizontally as the bar (f16, fist clenched, 8.0 m/s, shoulder height) while the body drops into the slide (hips 0.90→0.16 m), arm whipping up through the follow-through (f24), flat on the mat by f32. The contact is f16 (the bar at full extension), not f24 (already in the follow-through). |

**CUT — Mid kick** (was strike 5: 08DB847A3CFCA4A5, motion 825,
f0–70, contact f32, 26 tracks). First marked PASS on chest-frame FK
("right foot 0.83 m in front of the chest at 0.64 m height, leg fully
extended") + a side-view probe, with the note that the front-camera
contact still "foreshortens the extension". The parent-lane look-check
found the contact frame shows no kick at all — a small foot lift with
the knee bent ~90°, the body in a stumble lean — and re-ran the FK in
WORLD space (`clip_fk.py`, clip 08DB847A3CFCA4A5): at f32 the right
foot is **63 cm BEHIND the hips** (world −Z) and 50 cm below them; its
max forward vs hips over the whole f0–70 window is only +13.7 cm (at
f10). The chest-frame "forward" pointed sideways/backward because the
torso is twisted ~90° through the window — the same trap as the
hips-frame lesson (§8), made in chest-frame. The renders at f28/f32/
f36/f40 confirm: the leg never extends. CUT, not faked — the frames
(`frames/05-kick-mid/`, 36 video frames + contact) and the segment
(`video/seg_05-kick-mid.mp4`) stay on disk as cut evidence, and the
video + contact sheet were re-assembled without it (5 strikes).

## 6. Validation performed

- **Retarget math:** probe (Blender) — K uniform, posed joints match
  Python FK 0.00 cm worst-case (§3). Probe renders look-checked:
  rest T-pose clean; chop f45 reads as a chop (right hand open, driving
  down-forward, body leaning in, wide stance; boots clean post-strip).
- **Floor contact:** min foot-joint height per window 0.050–0.107 m,
  never below ground — no grounding lift needed (native clips, native rig).
- **Weights:** all clip-driven marker bones (`vector`, `J_Root`,
  `J_Dock`, `J_Opponent`, `J_Cam*`, `J_FootIK*`, `J_anim_origin`) carry
  ZERO skin weight, so their large clip t-offsets (up to 4.6 m on
  `J_anim_origin`/`J_Opponent`) are visually harmless. Face joints carry
  weight but have no clip tracks (stay at rest). Finger geometry in the
  fixed GLB is anatomically correct (segments 2.5–7.6 cm) — the old
  Neville GLB's 0.26 m F3 offset defect is NOT present here, so driving
  fingers with local rotations is safe.
- **Root yaw snap (clothesline):** J_Root q snaps 180° at f54 while the
  body is continuous (hips local counter-rotates; hips world forward
  turns ~3°/frame through the snap). The per-bone local retarget handles
  it by construction. The camera yaw is driven from the ROOT yaw with
  the snap de-jumped (see the camera note below), not from the hips.
- **Camera (three iterations, all look-checked):**
  1. *Hips-yaw camera (batch 1):* the hips TWIST into every strike (the
     punch rotation lives in the hips/spine locals), so the camera
     orbited ~60° during the punch and ended up side-on at contact —
     the fringe panel covered the torso and the punch read poorly.
     (It also accidentally worked as a front view only because the
     hips bone's local −Z points backward at rest, cancelling the
     camera-offset sign.)
  2. *Root-yaw camera, wrong sign (batch 1 retry):* root yaw is the
     body's true facing (root local −Z = forward) and does not twist
     with the strike — but the camera offset sign was still the
     hips-yaw one, so the camera sat BEHIND Sting (back view).
  3. *Root-yaw camera, correct sign, tight framing (batch 2 — shipped):*
     `add_cam_yaw2.py` computes root yaw, de-jumps the clothesline
     snap (single 179.7°/frame step at f53 removed; all other strikes
     max ≤9°/frame, no jumps), circular-smooths (15f); the camera sits
     3.4 m in front + 1.7 m to the striking side, tracking the hips.
     The character fills ~75% of frame height (Mars watches on his
     phone; 3.8/2.0 left him ~45%).
- **Look-check:** every strike's contact frame + video eye-checked
  before delivery (see §5 verdicts). All 5 PASS. The look-check caught
  and cut 5 first-pass picks (left straight punch, uppercut, running
  forearm, right elbow, kick to supine head — see §4/§8) and the
  parent-lane re-check cut the mid kick (§5), and re-windowed 3 more
  (right punch, back elbow, clothesline contact).
  The video (12.87 s, 960×540, 30 fps, H.264) was spot-checked at the
  title card, the hook segment, and the clothesline run-up; the
  contact sheet reads all 5 strikes correctly.

## 7. The vector-strip fix (parent-lane heads-up, 2026-11-21 ~18:45 EST)

`rigged/sting_havoc89_rigged_fixed.glb` was updated in place during this
task (mtime 18:18 EST): the `vector` bone's shoe weights stripped and
redistributed to the real foot joints (1,662 verts/attire; parent lane
`docs/REPORT.md` §4a, `tools/strip_vector_weights.py`). This showcase
loads the GLB from `rigged/` directly (never copied), so it uses the
fixed weights. Re-verified after the strip: rest pose unchanged
(0.000002° / 0.000000 cm), `vector` weight 0.00, M_Shoes now on
J_Knee/J_Foot/J_Toe. The boot crumple seen in the parent lane's
naive-posed render is gone (confirmed in the probe chop frame).

## 8. What failed / what was not done

- **No knee strike, no uppercut, no running forearm, no right elbow,
  no kick to the supine head, no mid kick:** no 2K26 clip in the 97 is
  any of these as a clean strike (all motion-40, motion-54, motion-130,
  motion-132, and motion-825 clips re-scanned in world space with
  true-fist-curl / joint-speed / probe renders; see §4/§5). Not faked;
  the showcase has 5 strikes without them. If any is wanted later, the
  pooled VPW2/KoC2/2K24/2K25 AnimIT library is the source — via the
  anim-real-models v1.3/v1.2 converters + driver v3, not this direct
  retarget (different skeletons).
- **Two first-pass picks were wrong and were cut before delivery** (see
  §4): the "left straight punch" from A86BD03D4D87D0B3 (no fist in the
  clip; the window was a reversal flail — I misread the raised loose
  hand as the punching arm in the first contact render) and the "left
  uppercut" from 5D99464640C04C99 (a downward open-hand swipe). The
  hips-frame peaks that picked them are not trusted for hand strikes;
  true curl + speed + height are the signals. The right punch was
  re-windowed to the real throw (f25–85) and relabelled an overhand
  for the same reason.
- **The hips-frame trap, generally — and the chest-frame trap too:**
  every first-pass window/contact picked from hips-frame peaks was
  wrong or off (punches, forearm, elbow, kick-head, back-elbow
  contact, clothesline contact). The hips frame twists with the
  strike, so "forward" in it is meaningless for strike timing. All
  final windows/contacts were picked from WORLD-space signals (true
  finger curl vs rest, joint world speed, joint height) and confirmed
  by render. The mid kick proves the same trap exists in CHEST-frame:
  its "0.83 m forward" was measured against a torso twisted ~90° from
  the root, so chest-forward pointed sideways/backward in world space
  (§5). Any future clip-picking from the 97 should use world-space
  signals only — never hips-frame or chest-frame peaks.
- **No opponent:** Sting strikes the air (solo showcase). The receiver
  clips exist for the paired moves (clotheslines, suplexes) but a
  two-character showcase was not the order.
- **No audio.** Video is silent.

## 9. Deliverables (in `~/workspace/bannon-toxin-perfected/strikes/`)

- `video/sting_strike_showcase.mp4` — 12.87 s, 960×540, 30 fps,
  H.264 (755 KB). Main title 2 s + 5 × (1 s title card + motion).
  Silent. All 5 strikes PASS the look-check.
- `frames/contact_sheet.jpg` — grid of the 5 contact frames,
  labelled (960×912).
- `frames/<strike>/` — per-strike JPEG frames (212 total on disk;
  176 in the shipped video) + `contact.jpg` + `manifest.json` (clip
  hash, window, contact frame). The 05-kick-mid frames (36) are cut
  evidence, not in the video.
- `poses/`, `camera/` — per-frame bone-local retarget poses +
  root-yaw camera data (reproducible; see `prep_poses.py`,
  `add_cam_yaw2.py`).
- `RETARGET_REPORT.md` — this report (mapping, per-strike sources +
  verdicts, failures).
- Scripts: `clip_fk.py` (FK + retarget math), `analyze_clips.py`,
  `detail_clips.py`, `scan_punches.py`, `scan_strike.py`,
  `verify_contacts.py`, `check_facing.py`, `check_punch_right.py`,
  `render_strikes.py`, `assemble_video.py`, `probe_strikes.py`,
  `probe_forearm.py`, `probe_elbow.py`, `probe_kick.py`.

Run notes: batch 3 was interrupted by a runtime restart mid-03-chop
(resumed with `--resume`, no frames lost); the KoC2 color batch ran
concurrently for part of the renders (disclosed, not hidden). The
`vector`-strip fix was in the GLB throughout (loaded from `rigged/`
directly, never copied). No PR was created — the parent lane assembles
it from these files.
