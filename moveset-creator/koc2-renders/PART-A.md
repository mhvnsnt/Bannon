# Part A — KoC2 texture color (full color in progress)

Task: color the 111 flat-gray KoC2 renders (Mars, 2026-11-21 ~16:08).
Workdir: `~/workspace/creator-koc2-renders/`. Status as of 2026-11-21 ~22:50 UTC.

## FACE textures — SOLVED + VALIDATED

- **Archive layout** (kc2fire001, 16,017 files): faces 1–5089, **face
  textures 5136–5563** (428 files, multi-picture TIM2s), bodies 5564–6604,
  costumes 7254+, texture bank 9900–16017 (single-picture TIM2s).
- **Face mapping: texture file = 5136 + face_id.** PROVEN by content:
  face_id 380 (Liger) → file 5516 = Liger's mask; 167 (Muta) → 5303 =
  Muta's paint; 97 (Mutoh) → 5233 = clean bearded face; 179 (Nakamura)
  → 5315 = Nakamura's face. Independently confirmed by the ELF base
  table (slot 0 = 5136, read by me from SLPM_656.02 at 0x230c08).
- **Pictures** (decoded by kactusken's `tim2.py`, which handles KoC2's
  swizzled pictures + CSM1 palettes): pic 0 = face (256×128), pic 1 =
  hair (64×64), pic 2 = eye/mouth details (64×64, SHARED across all
  files, SHA `e9b0286d…`), pic 3 = sunglasses (256×128, SHARED,
  `e6557c21…`). Picture ORDER varies (Liger's eye/mouth is pic 3) — so
  identity is by hash, never by index.
- **Per-packet picture**: rank of the packet's TBP0 (V4-32 word 4 &
  0x3FFF) among the face file's distinct TBP0s, ascending. Verified:
  main face section uses the lowest TBP0 = pic 0; Liger's mane sections
  use the mane pic; mouth/eye sections use the eye/mouth pic.
- **UV rules** (all proven by test renders, not assumed):
  - V flip: PS2 v=0 is the TOP of the texture; Blender/GLTF v=0 is the
    bottom. Flip V for all pictures EXCEPT the eye/mouth texture
    (unflipped: forehead=skin, eyes=eyes, mouth=teeth; flipped: the
    forehead sampled the eye/mouth texture's red quadrant).
  - Underlay skip: the face-front underlay panel (sec 16 in every
    sampled face, incl. Liger) uses ONLY the eye/mouth texture with all
    UVs u>0.5 — it samples the red/maroon quadrants and shows through
    as a mask. Skipped; the detail sections cover it (no hole).
  - Sunglasses skip: sections mapping to the sunglasses picture are
    skipped when the wrestler has no sunglasses (PROVEN: 0/155 manifest
    wrestlers have sunglasses != 0, so always skipped in this batch).
- **All 155 face texture files** downloaded + decoded into `tex/`
  (fetch_face_tex.py: 152 fetched, 3 already had, 0 failed).

## BODY textures — CRACKED + VERIFIED (child lane 6584a9a2, done ~21:54)

- **Formula: `file = base[slot] + count[slot] × part_id + sub`** where
  part_id is the appearance part id from rosterdb (= u16 at table-2010
  record offset +4). ELF base table at vaddr 0x32FC08 (file offset
  0x230c08) and count table at 0x32FC58 — **I read both tables myself
  and they match the child's report exactly** (bases [5136, -1, 9854,
  11300, 13007, 12491, 12492, 10794, 10795, 10898, 10899, 13412, ...],
  counts [1, 1, 4, 3, 3, 2, 2, 2, 2, 2, 2, 6, 1, ...]).
- Slots: 2 chest (9854, 4: torso front/back, R/L upper arm), 3 waist
  (11300, 3: hips, R/L thigh), 4 feet (13007, 3: R/L foot, heels),
  5/6 r/l_knee (12491/12492, 2), 7/8 r/l_elbow (10794/10795, 2),
  9/10 r/l_hand (10898/10899, 2). 16 files per wrestler = exactly the
  16 distinct TBP0s in a body.mdl. Block accounting exact end-to-end.
- **Section → texture via per-packet TBP0** (verified identical across
  bodies 5568, 5664, 5906): 0x1a44 waist 0, 0x1a88 waist 2, 0x1b28 waist
  1, 0x1aac l_knee, 0x1b4c r_knee, 0x1ad0 feet 1, 0x1b70 feet 0, 0x1b14
  feet 2, 0x1bb4 chest 0, 0x1bf8 chest 1, 0x1c3c chest 3, 0x1c78 chest
  2, 0x1c50 l_elbow, 0x1c8c r_elbow, 0x1c64 l_hand, 0x1ca0 r_hand.
  Neck (sec 39) reads its TBP0 per body file (chest 0 on most, chest 1
  on 5664) — handled automatically by per-packet assignment.
- **Content verification — I eye-checked the child's claims myself:**
  Nakamura waist 11978 = gray/silver tights, feet 13178 = orange laced
  shoes, chest 10146 = bare chest, hands 11270 = skin + red wristband
  stripe. Plus my earlier independent decodes match the formula exactly
  (9902 = chest 12 taping, 10487 = chest 158 "BIG MOUTH LOUD", 12149 =
  waist 283 "OGRE OGRE", 09906 = chest 13 "EKIMO 3", 09910 = chest 14
  singlet, 09919 = chest 16 "BEAR" trunks).
- **Ambiguity (b) RESOLVED by test render**: chest-details → upper
  arms, elbows → forearms is CORRECT — Black Tiger's black elbow pads
  land on his FOREARMS, not his upper arms. Ambiguity (a) (L/R within
  group) accepted on the R-first file-convention evidence; worst case
  an asymmetric thigh detail sits on the wrong leg (not mirrored).
- Deliverables: `~/workspace/koc2-bodytex-map/mapping.json` (formula,
  slot table, TBP0 map, per-wrestler files for all 155) +
  `~/workspace/koc2-bodytex-map/REPORT.md`. Open puzzle (does NOT block
  rendering): `0x107ea8` returns base+id with a dead `mult` by count —
  the runtime expansion stage wasn't found, but the mapping is proven
  by content.
- **All 1,000 distinct body texture files** downloaded + decoded into
  `tex/body/` (fetch_body_tex.py: 953 + 47, 0 failed).

## Face-only batch — SUPERSEDED (69/155 done, drivers dead ~22:19)

- The face-only batch (color_png/color_head/glb_tex) reached 69/155
  when its drivers died (~22:19, same event that SIGTERM'd the waiter;
  pgrep confirmed 0 Blender/driver processes). It is NOT being resumed:
  the full-color batch below replaces it. The 69 face-only renders
  validate the face pipeline at scale and remain as intermediates.

## Full-color batch — RUNNING (face + body)

- Script: `build_pose_render_tex.py` (extended: key-based materials —
  ("gray",) / ("face", pic) / ("body", fileid) — per-packet TBP0 →
  texture file via mapping.json; body V flip = True, verified by test
  render; neck handled per-packet).
- Driver: `run_chunks_fullcolor.py <half>` (sed-derived from
  run_chunks_tex.py: fullcolor_png/fullcolor_head/glb_fullcolor).
  Launched 22:41 (half 0, PID 16539, 76 wrestlers) + 22:42 (half 1,
  PID 16964, 75 wrestlers). Logs: `batch_fullcolor_half0.log`,
  `batch_fullcolor_half1.log`.
- **Split-gap fix**: half 1 launched 2 min after half 0, after
  2-trainee finished, so its missing-list recompute shifted the split
  by one — masashi-aoyagi (M[76]) was covered by NEITHER driver.
  Rendered individually 22:49 (19 mats, 16 body + 3 face). All 155
  covered: 4 individual + 151 in the drivers.
- Test renders validated (full color, eye-checked by me):
  - **Nakamura**: bare chest, gray/silver tights, ORANGE laced boots
    with black cuffs, red wristbands, face + goatee + hair. 19 mats
    (16 body, 3 face, no gray).
  - **Black Tiger**: silver mask, white singlet, black elbow pads ON
    THE FOREARMS, white wristbands, black gloves, "BLACK TIGER"
    lettering down the legs, white tiger-stripe boots. 21 mats.
  - **Akitoshi Saito**: face + orange glasses, bare torso, black pants
    with white chain design, red shoes. 20 mats.
- Outputs: `renders/fullcolor_png/<id>.png`,
  `renders/fullcolor_head/<id>.png`, `glb_fullcolor/<id>.glb`
  (textured, rest pose — upgrades Part B's preview GLBs from gray to
  color when deployed).
- Rate ~1.1 wrestlers/min across both drivers (~2–2.5 min each);
  14/155 at 22:50; ETA ~01:00 UTC.
- Deploy plan (after eye-checking a sample via a contact sheet):
  replace the 111 gray files in the live creator ONLY (the 44
  VPW2-textured renders keep winning on overlaps); deploy the 155
  textured GLBs over Part B's gray ones in `models/koc2/`; verify live
  with before/after screenshots (Nakamura gray vs color) + phone-size
  screenshots (roster + detail panel + nameplate).

## HEAD-SIZE FIX — Mars's correction (2026-11-21 ~18:09 EST)

Mars, on the Nakamura color render: "his head is really small and then
his body and shoulders and arms are all squashed into his torso... his
head is super small." He asked whether the other KoC2 models are like
that too. Answer: YES — all 155.

**Cause (measured, not guessed).** The face scale was calibrated on F =
the face file's full y-range over y<=0.6 verts — which includes ~0.55
KoC2 units of NECK STUB below the neck joint. The calibration's "13.2%
head" counted neck as head, so the VISIBLE head (top to chin) came out
~11.4% of total height on every wrestler. The 0.65 scale came from the
nakamura-side-by-side lane's eyeballed fit (their WORKLOG: "the game's
own face scale is NOT in the files — 0.65 is a proportions fit"), and
their "head 2.37 units = 13.2%" made the same neck-counting error.
Rendered proof (pixel profiles): old Nakamura head 42px = 0.079 of
height (neck-min metric); old Taue 0.088. VPW2 Misawa (reads right):
0.101. No render/camera squash — the defect is in the model assembly
(the face scale), not the camera or the pose. The "squashed torso" read
is a proportion-contrast effect of the tiny head: the torso/shoulders
are the game's own mesh, and with a correct head they read normally.

**Fix.** `face_height()` now measures top-of-head to the NECK JOINT
(F' = -min_y over y<=0.6 verts; the joint is chin level), so the
VISIBLE head is 13.2% of total height. Patched in
build_pose_render_tex.py AND build_pose_render.py (same old formula in
both). Nakamura: F 3.64 -> 3.09, scale 0.663 -> 0.781 (+18% linear,
+40% by area). Audit (audit_heads.py, head_audit.json): 155/155
affected under the old scale (visible head 0.112–0.117, mean 0.114);
new scale gives exactly 0.132 for all; scale ratios 1.152–1.205 (mean
1.186); NO horn/tall-hair outliers (the top vert is always in a large
section). Mesh chin measured precisely (front verts, y=-0.199): visible
head 12.4% top-to-chin at the new scale; the visual 11.3% is the trap
flare swallowing the jaw line, not the head size.

**Neck decision (deliberate, not overlooked).** The neck is short
because the chin sits at the neck joint while the chest/trap tops rise
0.25 units above it — the game's own mesh. Lengthening it would need
mesh surgery (raise the face + stretch the neck cylinder + rescale),
which goes beyond "fix the pipeline scaling" and risks gaps across 155
bodies. With the correct head the neck reads as a thick wrestler's neck
(faithful to Nakamura himself). NOT done; flag to parent if Mars still
wants it longer after seeing the fix.

**Verification (Nakamura re-rendered with the fix).** Eye-checked: head
now proportionate, face clearly visible, shoulders/arms read normally.
Pixel-measured: head 60px = 0.113 (neck-min metric), BIGGER than VPW2
Misawa's 0.101. H=1.92m (was 1.88m — the head grew; total-height change
is harmless: portraits frame to the model, creator preview normalizes
with fitObject). Before/after pair: old-scale color re-render in
oldscale/renders/fullcolor_png/shinsuke-nakamura.png (build_old.py =
old formula, for the pair only).

**Batch relaunch (fixed pipeline).** Old drivers SIGSTOPped 23:12 UTC,
then killed (they held the old script in memory); all 38 old-scale
fullcolor outputs deleted (Nakamura re-rendered fixed first). Both
drivers relaunched 23:35 UTC in ONE command (PIDs 29557/29558, same
second — same missing snapshot, no split-gap): 154 wrestlers, 77/77.
ETA ~01:55 UTC. Launch lesson: `cd X && nohup ... &` backgrounds the
whole `&&` list, so the second nohup ran from $HOME and failed — use
`;` separation + absolute paths (first relaunch attempt died this way;
killed and redone clean).

## Part B — DONE (child lane 4adecbc3, completed ~16:31)

155 KoC2 GLBs live in `models/koc2/`, patched app.js live (MODEL line
"KOC2 3D MODEL" / "NO 3D MODEL YET", preview swap proven with a stubbed
clip). Full detail: `part-b/PART-B.md`. Verified by me from the
screenshots: Nakamura roster shows the MODEL line fixed; the ring shows
the KoC2 model (T-pose rest pose) on the mat.
