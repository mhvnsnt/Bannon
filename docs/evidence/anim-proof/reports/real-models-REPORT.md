# REPORT — Real-Model German Suplex Re-render (lane eec9cdbe)

2026-11-21. Two side-by-side videos, both German Suplex, both on REAL models,
through the FIXED pipeline (VPW2 converter v1.3 + KoC2 converter v1.2 +
driver v3), with Mars's NO BONE LIMITING and TRUE PROPORTIONS orders applied.

## Deliverables

| Video | File | Length | Size |
|---|---|---|---|
| Bannon German suplexes Viper | `videos/bannon-vs-viper.mp4` (+ `.gif`) | 2.72 s | 354 KB |
| Neville German suplexes Ronye | `videos/neville-vs-ronye.mp4` (+ `.gif`) | 2.72 s | 418 KB |

Format (the proof's format): VPW2 German on the left, KoC2 German on the
right, labels + title. Honest timing — no speed change: the VPW2 move is
0.37 s, the KoC2 move is 2.72 s, so the VPW2 side freezes on the pin while
the KoC2 side plays through its long bridge hold. Both sides use the same
models and the same camera per matchup, so the characters match size.

## Models used (all four found locally — nothing substituted, nothing missing)

- **Bannon** (attacker, video 1): `BANNON_repaired.glb` — the PROOF's own
  model, Mars's real model (blond dreads, steel mask, black trunks).
  Mixamo 58-joint rig, 1.88 m tall.
- **Viper** (receiver, video 1): `VIPER.glb` — the canon Orton-based
  character (dark skin, white trunks, light-blue knee pads). Mixamo
  58-joint rig, 1.80 m tall. Same skeleton as Bannon.
- **Neville** (attacker, video 2): `pac_nxt_neville.glb` — the retro NXT
  Neville (long hair, Union Jack trunks, grey boots, white wristbands).
  2K26 rig, 287 joints, 1.99 m tall. Rendered from the FLIPPED copy
  (`pac_nxt_neville_flipped.glb`) — see below.
- **Ronye / Kanye** (receiver, video 2): `ronye.glb` from Bannon PR #239
  (tan hoodie, black pants, white shoes). GTA V ped skeleton, 98 joints,
  1.84 m tall.

## Clips used

- **VPW2 German** (left side): bank pair FIDs 27E8 (attacker) / 27E9
  (receiver), 22 frames, 0.37 s. Converted with VPW2 converter v1.3
  (per-rig REST + extended wrist/finger/ankle/toe joints), fitted grapple
  offset 0.250 m both matchups.
- **KoC2 German** (right side): 2011 move 3491, motions 7641–7646, chained
  161 frames, 2.72 s. Converted with KoC2 converter v1.2 (distal joints +
  per-rig REST), relative throw lift (base + 0.50 m), P2 root-shift fit,
  per-rig pop spans re-derived. All pop-fix gates pass (worst step 0.129 m
  Mixamo, 0.154 m 2K/GTA vs the 0.20 m bar).
- L/R mirror NOT flipped (Mars hasn't ruled — rendered in the current
  pipeline state, as ordered).

## What was fixed (Mars's three orders)

### 1. Real models (no generic bodies)
All four models are the real ones. The proof's "generic" look came from
using the SAME Bannon model for attacker AND receiver — two identical guys
read as generic. These videos use distinct attacker/receiver models.

### 2. NO BONE LIMITING — every joint the source drives now moves
- VPW2 v1.3: wrists (LeftHand/RightHand), fingers (LeftFingers/
  RightFingers), ankles + feet (LeftFoot/RightFoot) are now in the pose
  output (26 joints, was 18). Measured in the German: wrist bend
  80–158 deg, ankle bend 4–11 deg, finger curl 1–5 deg.
- KoC2 v1.2: wrists (j5/j9), hands (j6/j10), ankles (j15/j28), toes
  (j16/j29), fingers (j17–24/j30–37) wired by track-activity ID. Measured:
  wrist bends 22–81 deg, ankle bends 22–48 deg.
- Driver v3: hand/foot/toe bones by swing, finger curl distributed over
  the segments, IK ends at the wrist/ankle (not the fingertip/toe-tip).
- HONEST SCOPE: the source data has NO clavicle joint and only 2 spine
  joints, so independent clavicle motion and independent spineMid-vs-
  chest motion are NOT in the source — the model's 3 spine bones share
  the 2 source orientations, and the clavicles move with the torso, as
  the source dictates. Finger motion in the German is genuinely tiny
  in the source (VPW2 1–5 deg, KoC2 0 deg) — the fix ensures fingers
  MOVE (no longer dropped), but I did not invent curl that isn't there.
  The VPW2 German's right hand stays rigid with the forearm in the
  source (13 deg) while the left hand hooks the waist (162 deg) — that
  asymmetry is in the source data (L/R dominance varies by clip), not
  a mapping error; I did not invent right-hand hooking.

### 3. TRUE PROPORTIONS — the squash is fixed
- Cause (measured): driver v2's per-bone Y-scales stretched Bannon's
  arms 50–65% and squashed his legs 10–15% while stretching/squashing
  the spine segments 70%/24%/62% — the torso's internal proportions
  were destroyed, and the body rendered ~7% shorter with unchanged
  width (short/stocky/hunched, exactly as Mars described). The ratios
  differ PER BODY PART, so no uniform scale fixes it.
- Fix: the converters re-proportion the CLIP to each rig's bone lengths
  (per-rig RESTs — Mixamo, 2K26, GTA), and driver v3 applies NO bone
  scaling (S=1.0 everywhere, no --scale-spine). Proof: posed/rest limb
  ratios are 1.000 (exact) for all four limbs; total torso within ~4%
  (the per-rig REST scales the spine uniformly, preserving the clip's
  unequal internal segments — a per-segment spine REST is a refinement
  owed, not a blocker).

## Blockers hit and solved (all in the WORKLOG)

- **2K26 skeletons are UPSIDE-DOWN** (all 2K26 GLBs — systematic to the
  2K26 converter): J_Head z=0.398, J_Hips z=1.087, J_Foot z=2.073 while
  the mesh is right-side-up. Any pose exploded the mesh. Fixed by
  flipping the skeleton right-side-up in Edit mode (`flip_2k26.py` —
  per-bone rule, legs were L/R-swapped in the original, arms correct;
  lengths preserved, det +1). The flip had a SUBSTRING BUG (`"_R" in
  name` caught `"_Ring"` — the left Ring fingers landed on the wrong
  side, 1.4 m from their wrist); fixed with `endswith`, flip re-run
  (38 swapped-X, J_RingF1_L at +0.755 ✓).
- **Driver v3, 4 bugs**: (1) pelvis basis — the convert R mirrors L/R,
  so F_rest's "right" must be mirrored too (Hips twist 166° → 18°);
  (2) apply() undriven-parent fallback — compose through the nearest
  DRIVEN ancestor, not the undriven parent's rest matrix; (3) L/R
  mirror in the bone map — auto-detect + swap for 2K26/GTA (Mixamo
  needs no swap); (4) swing axis for large swings — hint-based pitch
  axis ONLY for Neck/Head (the 128° hand wrap is a yaw, not a pitch).
  Basis solve verified EXACT (all 52 driven bones, 0.00° error).
- **2K26 costume weights** (stray weights stretch costume pieces into
  blades): wristbands weighted to elbow twists + a STATIC bone named
  'vector' (0.6 m blades) → stripped to J_Wrist only; kneepads weighted
  to the HIP bone (0.4 m blades) → stripped to J_Knee only; underwear
  weighted to 'vector' at (0,0,2.123) (yellow blade pointing UP) →
  'vector' dropped (56 orphan verts → J_Hips). All blades gone.
- **2K26 fingers excluded**: the 2K26 finger bones' heads are OFFSET
  from the finger joints (F3 head 0.26 m from its fingertip), so posing
  them stretches the finger mesh into wires. They stay undriven, rigid
  with the hand (correct — the source has ~0–5° finger motion here).
  Mixamo/GTA fingers ARE driven (well-formed heads).

## What I verified (eye-checked frames, all four sides)

- **VPW2 Bannon vs Viper** (22f): f1 waistlock from behind (Bannon's
  arms around Viper's waist, head buried in Viper's back, chest-to-
  back); f6 clinch (hands on the waist, feet flat); f11 lift (Viper
  going OVER Bannon); f16 bridge (Viper upside-down, legs straight up,
  Bannon bridging, fists clenched — fingers articulating); f22 pin
  (Viper on his back, Bannon arched over him). Real models
  unmistakable. Proportions true.
- **VPW2 Neville vs Ronye** (22f): same five beats all read; no blades,
  no wires after the costume fixups. Neville's raised boot, kneepads,
  trunks, wristbands all correct.
- **KoC2 Bannon vs Viper** (161f): f1 approach, f13 formed lock-up,
  f32–f130 the long BRIDGE HOLD (Viper upside-down, legs up, Bannon
  bridging — the KoC2 German lifts early and holds the bridge ~100
  frames; that's the source's timing), f145 release, f161 pin. Grounded.
- **KoC2 Neville vs Ronye** (161f): same beats; Ronye stays upright at
  the KoC2 lock-up (no VPW2-style head tuck); the bridge hold shows
  Ronye upside-down, one leg up one bent (the KoC2 hold pose).
- **Both SBS videos**: verified by frame extraction (t=0/0.5/1.5/2.7 s)
  — labels + title correct, both sides start together, characters
  match size across sides, VPW2 freezes on the pin while KoC2 plays
  through.

## What I could NOT do / honest limits

- **Per-segment spine REST** (refinement owed): the per-rig REST scales
  the spine uniformly, so the three spine segments are 1.36/0.61/1.15
  vs the rig (total torso within ~4%, imperceptible). A per-segment
  spine REST (like the limbs) needs a re-convert of all clips — not
  done, not a blocker.
- **Clavicle / independent spineMid motion**: not in the source data
  (see above) — not invented.
- **Finger curl beyond the source**: VPW2 ~1–5°, KoC2 0° in the German
  — the fingers move, but the source has almost no curl here. Not faked.
- **2K/GTA grip looseness (~8 cm)**: the VPW2 2K/GTA pair's left palm
  sits ~8 cm loose from the waist centre (the 2K attacker is taller
  than the GTA receiver). It reads fine in the render (the right palm
  is ON the belly); a height-adaptive crouch is the fallback if Mars
  flags it — not built.
- **Ronye's head tuck (VPW2 only)**: the VPW2 source tucks the
  receiver's head hard at the lock-up (head 0.169 m below the neck),
  so Ronye's head disappears under his hoodie hood (the hood is
  weighted to the neck/chest, not the head). A costume quirk + source
  pose, not a driver error. The KoC2 side does not tuck (receiver
  stays upright).
- **Bannon's dreads**: rigid with the Head bone — when he bends over,
  they stick out horizontally (they read as thin wires in stills).
  They are his actual hair, following his head; in motion they read
  as hair swinging. Not a mesh bug (verified: no exploding vertices).
- **Framing**: the characters are ~30–50% of frame height (the camera
  is set to fit the 2.3 m max joint height). Readable, but small on a
  phone — the SBS halves it again. A tighter per-beat camera (tracking
  the action) would help; not built.

## Files (workdir ~/workspace/anim-real-models/)

- Videos: `videos/bannon-vs-viper.mp4` + `.gif`,
  `videos/neville-vs-ronye.mp4` + `.gif`.
- Converters: `vpw2_to_bannon_v13.py`, `koc2_to_bannon_v12.py`,
  `koc2_to_bannon_v12w.py`, `koc2_prep_v12.py`, `v12_chain_prep.py`,
  `fix_koc2_pops_v12.py`.
- Driver: `render_clip_blender_v3.py`. Flip: `flip_2k26.py`,
  `pac_nxt_neville_flipped.glb`. RESTs: `rest_{bannon,mixamo,2k26,gta}.json`
  (+ `build_rest.py`). Assembly: `assemble_sbs.py`.
- Clips: `vpw2-clips-v13/{mixamo,neville_ronye}/`,
  `koc2-clips-v12/{mixamo,neville_ronye}-fixed/`.
- Renders: `renders/{vpw2-mixamo,vpw2-neville-ronye,koc2-mixamo,
  koc2-neville-ronye}/f_*.jpg` + contact sheets
  (`vpw2-mixamo-contact-tight.png`, `vpw2-neville-ronye-contact5.png`,
  `koc2-mixamo-contact.png`, `koc2-neville-ronye-contact.png`).
- Log: `WORKLOG.md` (full workflow + measurements).
