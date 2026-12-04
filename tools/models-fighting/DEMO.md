# BANNON Fighting Demo — build note

Date: 2026-11-22. Work dir: `~/workspace/bannon-models-fighting/`.

## What this is

`demo.html` plays REAL decoded WWE 2K26 clip data on two rigs in a ring —
Finn Balor 2019 (attacker, 177 skin joints) vs Big Cass (receiver, 175 skin
joints) — in `bannon_ring.glb`. Nothing procedural is presented as a fight.
With no clip loaded the page shows both rigs in bind pose under the banner
**BIND POSE — NO CLIP LOADED, NOT A MOVE**.

Open it served over HTTP from the workspace root, e.g.:

```sh
cd ~/workspace && python3 -m http.server 8902
# http://127.0.0.1:8902/bannon-models-fighting/demo.html
```

(file:// will not work: the page fetches GLBs, clip JSONs and
`skeleton_ref_26.json`.) Three.js r160 is vendored in `vendor/` (no CDN).
Default load is the priority move, Coup De Grace 2, clip `3F4D42E950B75DE4`.

## How playback works

Clip JSONs are the raw decoder output in
`../bannon-modded-move-packs/decoded/raw/<clip_hash>.json`:

```json
{ "ok": true, "clip_hash": "3F4D42E950B75DE4", "motion_id": 54889,
  "frames": 346, "fps": 60, "tracks": 73,
  "bones": [{ "hash": "F4043B2D54A71FC8",
              "t": [[x,y,z], ...], "q": [[w,x,y,z], ...] }] }
```

60 fps, cm, +X left, −Y up, −Z forward, `q` absolute local quaternions,
`t` offsets from rest local translation (DECODE_REPORT.md §3).

### Joint mapping (hash → name)

Bone `hash` is FNV-1a-64 of the joint name. Proven this run, e.g.
FNV("J_Root") = `1F4DA262FC146772`, FNV("J_Hips") = `F4043B2D54A71FC8`.
The name table is `skeleton_ref_26.json` (AnimIT, 166 joints, copied here
from `bannon-modded-move-packs/tools/`). The page hashes all 166 names at
load and maps each clip track. 72 of 73 tracks map in the CDG clips; the
1 unmapped track (hash `9A7CE19BAA54C278`, first bone in every clip) is a
no-op — all-zero `t`, identity `q` for every frame — skipped and counted,
never retargeted. A clip frame naming a joint the GLB does not have is
likewise skipped and counted.

### Coordinate conversion (verified, not assumed)

Verified against the GLB rest poses this run: for **all 166 joints**,
GLB rest rotation == `D · R_skel · Dᵀ` and GLB rest translation ==
`D · t_skel / 100`, with `D = diag(1,−1,−1)` (180° about X) — worst
rotation-matrix diff 0.0001, worst translation diff 0.00006 m. (This also
proves `fk_verify.py`'s ZYX euler order was right; an XYZ order fails.)
So a clip bone maps as:

```
three_t = (x, −y, −z) / 100          # cm -> m
three_q = QD · q_clip · QD⁻¹         # QD = 180° about X, quaternion (1,0,0,0)
bone.position   = rest_pos + three_t  # t is an OFFSET from rest
bone.quaternion = three_q             # q is ABSOLUTE local
```

No relative/delta retarget is needed because the GLB rest pose already
equals the `skeleton_ref` rest pose under `D`. Bones with no clip track
keep rest pose. `null` translation samples carry forward the last value
(the k26.py masking rule).

### Vertical anchor (matY) — the clip's y=0 is not always the mat

Per-clip `matY_cm` in `clips.json` = mode of J_Root Y over the last 25%
of frames (clip-space cm). Cross-check: J_Opponent Y at frame 0 agrees
within 6 cm for 72/80 clips that have an opponent track; the 8
disagreements are receiver clips, where J_Opponent Y measures the
ATTACKER high above (e.g. −242 cm), not the mat. The attacker's group is
raised by matY so the mat lands under the feet.

Coup De Grace 2, clip `3F4D42E950B75DE4`, is the extreme case and the one
this was worked out on: **the mat is at clip y = +133.32 cm** (the
landing segment's root Y sits at exactly +133.32031 while Finn
stands/walks on the mat; J_Opponent Y is +133 at frame 0, opponent lying
on the mat). Clip y=0 is the TOP-ROPE level: Finn perches there, feet
~142 cm above the mat. His dive apex (root y −135 cm) is ~268 cm above
the mat — high, but that is the decoded data, not a staging choice. The
two 1-frame root jumps (f174→175: 68.7 cm, f224→225: 94.7 cm) are segment
cuts in the authored clip; the XZ path is continuous across them
(≤16 cm). They are played as-is (a visible 1-frame pop at the cut),
not smoothed or hidden.

### Staging (where in the ring)

Derived from the clip data at load time (`computeStaging()` in the page):

- **Diving clips** (matY > 0.5 m — CDG, Rope Walking CDG, SSP Kamigoye):
  attacker perches at the SW turnbuckle (−2.9, −2.0), facing the ring
  centre; the ~3 m J_Opponent offset puts the receiver near the centre.
- **Ground clips** (matY ≈ 0): the RECEIVER is put near the centre at
  frame 0 (attacker = −(opponent anchor at f0) − (attacker root-travel
  centre), clamped to ±1.2 m). A fixed corner start is wrong for ground
  moves: the Powerbomb anchor is only 1.8 m, so a corner start parked
  the receiver half off the north apron (seen in renders, then fixed).

### Receiver (J_Opponent alignment)

A move's `b` clip (same `motion_id`, longest `b` clip) plays on Big
Cass, frame-synced from 0, clamped at its last frame. Where the clip
provides J_Opponent, the receiver's group is set every frame to the
attacker's J_Opponent bone world transform (read from three.js after the
attacker pose is applied). Where no receiver clip exists for a move, the
receiver stands in BIND POSE at the J_Opponent anchor and the banner
says so. Pairing rule (in `clips.json`): longest attacker ↔ longest
receiver within a motion_id — best available, NOT game-verified. Bracket
letters are the role signal (`a` = attacker, `b` = receiver at index 5
of the bracket id); 41 clips have numeric brackets, role `unknown`, no
pair guessed.

## Which clips are wired

`clips.json` (generated this run from `decoded/raw/` + `tools/report-rows.json`
+ an FK analysis of all 135 clips): **27 moves, 135 unique clip JSONs,
18 moves with a receiver pair**. Every clip loads on demand from
`decoded/raw/`; a missing file disables that move's Play button and is
listed as not-yet-decoded (none are missing right now — 135/135 present;
the raw manifest lists 137 entries because 2 hashes are shared by two
moves: `1145318C3C435AC2` is Powerbomb H-Bomb 1 AND 2).

Primary pair — Coup De Grace 2 (motion 54889, Dexter pack):
- Attacker `3F4D42E950B75DE4` — bracket `[45139a000]`, **346 frames** (the
  task brief's "345?" was off by one; the Adef counts the last frame
  index, 345), 73 tracks, 5.767 s @ 60 fps, matY 133.3 cm.
- Receiver `44702D8ACFA6B6F9` — bracket `[45000b050]`, **268 frames**,
  73 tracks, matY 0.0 cm. Lying-flat fraction 0.89 (FK, matY-corrected).

Second pair rendered — Powerbomb H-Bomb 1 (motion 55251), two segments:
- Attacker `86AD64B016B7A4BB` — `[64006a090]`, 464 frames, 73 tracks,
  matY 0.0 cm. Receiver `26706CA997A9D488` — `[64006b090]`, 464 frames.
- Attacker `1145318C3C435AC2` — `[64006a000]`, 407 frames, 73 tracks,
  matY 0.0 cm. Receiver `B7C01770AB5C3D5B` — `[64006b000]`, 407 frames.

## Renders (1280×720, headless Chromium via Playwright, swiftshader)

Render script: `shoot.py` (venv `../bannon-rings-6-8/.venv`, serves
`~/workspace` on 127.0.0.1:8902). In `?shot=1` mode the page renders
exactly once per frame (no rAF loop — a continuous loop saturates
swiftshader and screenshots time out) and a canvas readback forces the
GPU pipeline to flush before each screenshot. Default camera is side-on
to the dive (theta 2.56, phi 1.30, radius 6.2 m about (0,1,0));
`?cam=theta,phi,radius` overrides it.

Eye-check verdicts (own-eyes, this run):

### Coup De Grace 2 — `renders/cdg2_f*.png` — PASS, real contact

- **f60 — perched on the ropes**: Finn crouched on the top turnbuckle,
  hands forward, feet on the ropes; Cass flat on his back at centre.
  Reads exactly as a top-rope perch.
- **f175 — launch**: Finn just leaving the turnbuckle, leaning forward,
  arms reaching. (The 1-frame segment cut shows here as him already
  ~67 cm above the rope — the authored cut, visible, documented.)
- **f190 — dive apex**: Finn horizontal mid-air, arms forward, knees
  bent, ~2.7 m above the mat, heading straight for Cass. Best shot.
- **f207 — diving at Cass**: Finn tucked in a ball, descending
  feet-first onto Cass. Contact imminent.
- **f224 — IMPACT**: Finn's feet are planted ON Cass's torso, knees
  bent, arms flailing for balance — the double-foot stomp landing, real
  contact. (The segment-cut frame; pose is the decoded impact crouch.)
- **f250 — landing / pin cover**: Finn bent over Cass, one knee down,
  hand on him — reads as a pin cover.
- **f345 — walk-away**: Finn standing in a fighting stance; Cass still
  flat on the mat. Clean end pose.
- No grey/broken limbs anywhere; both models intact in every frame.
  Models render untextured white/grey — the GLBs carry 0 embedded
  textures (RIGS_AND_MOVESET.md), so this is the files as they are, not
  a render failure. Finn's hair/beard and Cass's chest tattoos are
  visible as geometry/vertex colour.
- One earlier misread, corrected by probing bone world positions:
  at the wide camera Cass's legs along the mat read as "legs up in the
  air"; the numbers say otherwise (f250: Cass hips 13.6 cm, head
  12.4 cm, feet ~10 cm above the mat — flat). The closer side-on camera
  confirms it.

### Powerbomb H-Bomb 1, segment a090/b090 — `renders/86AD64B0_f*.png` — PASS with a caveat

- **f0**: Finn in a fighting stance, Cass flat on his back — both fully
  inside the ring (after the ground-staging fix; the first attempt had
  Cass half off the north apron).
- **f116**: both bent over facing each other — the grab setup. (At the
  wide angle Finn's folded-double torso reads as "lying prone"; bone
  probes confirm he is bent double, head 30 cm, hips 21 cm.)
- **f232**: Finn bent double, Cass standing upright in front of him.
- **f348 / f463**: both standing upright, apart, in fighting stances.
- **Caveat**: in the sampled frames the a090/b090 pair never makes
  contact — they approach to ~1 m and the clip ends with both standing.
  This pair appears to be the setup/walk portion; the contact lives in
  the a000/b000 segment below. Do NOT present a090/b090 alone as "the
  powerbomb slam" — it is the decoded pair playing for real, but the
  contact moment was not verified in it.

### Powerbomb H-Bomb 1, segment a000/b000 — `renders/1145318C_f*.png` — PASS, contact verified

- **f0**: Finn standing, Cass already down on the mat (this segment
  starts mid-move).
- **f100**: Finn standing over Cass, holding his legs — Cass on his
  back with one leg kicked up, Finn's hands on his legs. Real contact.
- **f200**: pin cover — Finn kneeling/bent over Cass, hands on his
  chest/shoulders, Cass flat on his back. Real contact.
- **f300 / f406**: Finn standing over / beside the downed Cass; Cass
  flat with both legs kicked up in the air. Finn's end stance.
- **Note**: the receiver drifts to the east apron edge by f300 (his
  head ends up near the apron edge, body still on the mat) — the
  J_Opponent anchor follows the clip's own data, and Finn walks
  eastward through this segment. In-game this move presumably happens
  more centrally; the anchor is faithful, the drift is real.

### Bind pose — `renders/bind_pose.png` — PASS (honest fallback)

Both rigs in T-pose, Finn at the corner, Cass near centre. The live
page shows the red BIND POSE banner; the still hides page chrome by
design (`body.shot`).

### Video

`renders/cdg2-coup-de-grace.mp4` — full 346-frame Coup De Grace 2,
1280×720, H.264, **87 frames at 15 fps, 5.8 s (true speed — every 4th
decoded frame at 15 fps = real time)**, 312,747 B. Frame sequence in
`renders/cdg2_seq/` (f0000…f0344, every 4th frame). Verified by
extracting frames 10 / 43 / 60 from the finished mp4: perch on the
turnbuckle, pre-launch lean, and Finn pinning Cass — the dive plays
end to end.

## Files

- `demo.html` — the demo (three.js r160 module, vendored three).
- `clips.json` — 27 moves / 135 clips with role, frames, matY, pairing.
- `skeleton_ref_26.json` — AnimIT 166-joint name table (copied).
- `vendor/three/` — three.module.js r160 + GLTFLoader (copied from
  `bannon-rings-6-8/viewer/vendor/`).
- `shoot.py` — headless render harness (bind / cdg / clip / seq modes).
- `renders/` — stills + frame sequence + video (see above).
- `DEMO.md` — this note.

## What failed / is still open

1. **Powerbomb a090/b090 shows no contact in sampled frames** (see
   caveat above — that pair is the setup/walk portion). The contact
   lives in the a000/b000 segment: `1145318C3C435AC2` (407 f) +
   receiver `B7C01770AB5C3D5B`, rendered and eye-checked — f100 leg
   grab, f200 pin cover, real contact. The two segments are chained in
   the game, not in this demo; the demo plays one pair at a time.
2. **First ffmpeg encode produced a 1-frame video**: the image2
   demuxer with `f%04d.png` stops at the first missing number (frames
   are every 4th, so f0001 does not exist). Fixed with
   `-pattern_type glob`. Also, `/tmp` is a 512 MB tmpfs and was 100%
   full (another lane's 428 MB `portpacks-perbank`), so video check
   frames were written under `~/workspace/tmp-vidcheck/` instead and
   deleted after checking.
3. **Screenshot timeouts in swiftshader**: first attempts timed out
   (30 s) because the page ran a continuous rAF loop and because a fresh
   render was still rasterising when the screenshot started. Fixed by
   rendering once in `?shot=1` mode + a canvas-readback flush before
   each screenshot. Still slow (~10–20 s per still, ~2 s per sequence
   frame).
4. **Models are untextured** (0 embedded textures in the GLBs). The
   demo does not fix that; textures would have to come from the 2K
   texture pipeline.
5. **Ring is `bannon_ring.glb`** (complete rebuilt ring: mat, posts,
   ropes at 0.65/1.11/1.57 m, apron, steel steps), NOT a raw 2K26 kit
   assembly. The real 2K26 mat (`2k26_ring_mat.glb`) is a mat-only
   piece at y≈0.87–1.07 m and would need posts/ropes/floor assembled
   around it; that assembly was out of scope for this lane.
6. **The two 1-frame pops** at f175 and f225 in the CDG clip are
   authored segment cuts, played as-is. Smoothing/blending them is a
   follow-up, not done here.
7. **Pairing is best-available, not game-verified** (longest a ↔
   longest b per motion). The `.move`/adef linkage was not re-derived.
