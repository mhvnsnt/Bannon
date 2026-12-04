# WORKLOG — KoC2 Nakamura Model Extraction

Lane: extract the King of Colosseum II (PS2, 2004) Nakamura MODEL (mesh + rig)
for the Nakamura side-by-side video. Workdir: `~/workspace/nakamura-side-by-side/work/koc2-model/`.
Status: **DONE** — rigged GLB exported and verified (bind + posed renders).
No repo pushes (per task).

## Deliverables (in this workdir)

- [nakamura.glb](sandbox:/workspace/nakamura-side-by-side/work/koc2-model/nakamura.glb) — rigged model, 291 KB. 4,875 verts (4,977 pre-merge), 3,434 tris, 55 bones, 55 vertex groups, Y-up, meters (1.88 m tall). Re-imported and verified: bind pose renders correctly, posing `j3_shoulder_L` deforms the arm cleanly (see `nak_glb_pose3.png`).
- [nakamura.obj](sandbox:/workspace/nakamura-side-by-side/work/koc2-model/nakamura.obj) — merged unrigged mesh (body + face), Y-up, KoC2 units.
- [nakamura_front2.png](sandbox:/workspace/nakamura-side-by-side/work/koc2-model/nakamura_front2.png) — front still of the merged mesh (smooth shading, strip topology).
- [nak_glb_bind2.png](sandbox:/workspace/nakamura-side-by-side/work/koc2-model/nak_glb_bind2.png) — front still of the GLB bind pose.
- [nak_glb_pose3.png](sandbox:/workspace/nakamura-side-by-side/work/koc2-model/nak_glb_pose3.png) — GLB with the left arm posed down (rig proof).
- `koc2_mdl_parse.py` — the .mdl parser + OBJ exporter (the format crack).
- `assemble_nakamura.py` — body + face assembly (face placed at neck joint).
- `build_glb_blender.py` — Blender script: mesh + armature + skinning → GLB.
- `verify_glb_blender.py` — re-import + render bind/posed.
- `render_obj_blender.py` — OBJ → still render. `plot_points.py` — point-cloud plots.

## Nakamura's model files (proven from the ELF + rosterdb)

Nakamura = rosterdb id 11, variant blocks 40–43. Variant 40 (default attire)
appearance struct (`c0`, packed offset 0xa8): byte+1=0, byte+2=2, byte+3=0,
u16+6=179, u16+0x4C=179, u16+0x52=1, byte+0x68=0. (u16+6 == u16+0x4C, so the
face index is the same on both driver paths — no ambiguity from the match-kind flag.)

Driver 0x10d9C0 / 0x10f1E0 arg passing (disassembled, not guessed):
- FACE(a1=179, a2=0, a3=0, t0=2): index = 179×12 + 2×F2(0) + F3(2) = **2149**
  (F2=0 since a3∉{3,6}; F3=1 since 1≤t0≤3). File 2149: 54,272 B, 18 sections, 1,979 verts.
- BODY(a1=0, a2=0, a3=2): index = 2×(5×0+65×0+2)+5564 = **5568**.
  File 5568: 81,280 B, 40 sections, 2,998 verts. (Distinct from body 5564:
  16.25 tall vs 15.62, x ±9.31 vs ±8.94 — Nakamura's own proportions.)
- COSTUME: **none**. Both driver paths skip the costume load when u16+0x52 < 3
  (Nakamura's is 1); the costume index formula would go negative. His trunks/
  boots are part of the body model + texture, not a separate file.
- ACCESSORIES: **not included** (known gap, see below).

## The .mdl format (cracked this lane)

- File = chain of sections: u32 size, u32 type, u32 a (=0), u32 b (≈2.5×size),
  then 3× f32 vec4 at +16 (vec0, vec1=(0,0,0,1) always, vec2), payload at +0x40.
  Types 0/1/2/4/6. Body/costume files start with 3× 112-byte header sections
  (no packets); face files have no header sections.
- Section vecs are a SKELETON CHAIN: vec0 = vec2 − vec4 (bone offset, verified
  exactly); vec2 = this joint, vec4 = parent joint (= parent section's vec2).
- Payload: 4th vec4 at +0x40, then VIF packets. First packet has a
  `0x600000NN` DMA prefix (NN = (section_size−0x70)/16, exact). Each packet:
  `0x6C038000` + 48 B V4-32 block (GS/texture setup; words 4–5 are patched at
  runtime by ELF 0x294058/0x294218 with the texture address — NOT bone data),
  then `0x6DNN8003` + NN×8 B vertex data, then `0x17000000`. Packets start
  immediately (no alignment).
- Vertex = 3 V4-16 quads (s16 LE): Q0=(pos.x,pos.y,pos.z,w0), Q1=(nrm,1.0),
  Q2=(u,v,1.0,w2). Normals/UVs are /4096. Positions: body/costume are **s16/16**,
  face is **s16/4096** (proven: body verts ×256 land on the vec-space joints
  to ~0.1; face verts at /4096 already sit in vec-space).
- Skinning: w2/4096 = t ∈ [0,1] is a 2-bone blend weight; w0 = floor(t×16)
  (coarse copy; face files store w0 = w2). t correlates +0.78…+0.94 with
  position along the parent→child bone axis: **t=0 → parent bone, t=1 → this
  section's bone**. Small sections (fingers) have binary weights {0,1}.
- Topology is **TRIANGLE STRIP** (not list): with the swap on even indices,
  2,090/2,090 non-degenerate body tris agree with the vertex normals (face:
  1,340/1,344). The list reading agreed only ~50% and dropped 2/3 of the tris.
  Degenerate tris (752 body) are strip restarts — skipped on export.
- Axes: KoC2 x=right, y=DOWN, z=back (face features at −z, so −z is front).
  **KoC2 −x is the model's anatomical RIGHT** (proven by the pose render:
  the −x arm appears on the viewer's left in a front view). OBJ/GLB use
  (x, −y, −z) → Y-up.
- VIF patcher in the ELF (0x294058): walks the packet stream and overwrites
  V4-32 words 4–5 with a 64-bit texture/VRAM address; 0x294218 remaps the
  14-bit texture fields and rewrites word 9 by material (0x300E/0x302E/0x303E).
  Confirms the V4-32 block is GS/texture setup, not bones.

## Face ↔ body assembly

- Face files are in their own ~3.6-unit local space (origin = neck attach).
  Body is 16.25 units (neck→feet). Face scale **0.65** (fit so the head is
  ~13% of total height: total 17.88 units; head 2.37 units = 13.2%).
  The game's own face scale is NOT in the files — 0.65 is a proportions fit,
  eye-verified on the render (head looks right). If the game uses a different
  scale, the head would be slightly big/small; the mesh itself is exact.
- Face origin placed at body neck joint (s39 vec2 = (0, −15.87, 0.11)).
  Face bones transformed by the same neck+scale.

## Rig (55 bones)

Bones from the vec chains (head = vec2, parent = section whose vec2 == vec4).
Names use MVS joint numbers where the role matches the task's map; L/R is
anatomical (proven by render). **Caveat:** the MVS lane's own L/R convention
(j3-6/j13-16 = LEFT) is UNVERIFIED (see koc2_to_bannon.py header); this lane
maps KoC2 +x (anatomical left) → j3/j13/j17 and KoC2 −x (anatomical right) →
j7/j26/j30 per that convention. If the MVS convention flips, swap the
j-numbers — the anatomical L/R and the skinning stay correct.
- j1_pelvis (root) → j2_spine → j11_chest → j12_neck → j39_head (+16 face detail bones)
- Legs: j13_hip_L → j14_knee_L → j15_ankle_L → j16_foot_L (and j26–j29 right)
- Arms: j3_shoulder_L → j4_elbow_L → j5_wrist_L → j6_hand_L → 9 finger bones
  (and j7–j10 right). MVS has 8 finger joints/hand, .mdl has 9 sections/hand
  (the 9th, `finger_L5b`/`finger_R5b`, is a fingertip with no MVS joint).
- Count: 55 bones vs MVS's 53 joints — the extras are the 16 face-detail
  bones (MVS has only j39 for the head) plus 1 fingertip/hand. The MVS↔.mdl
  joint correspondence above is role-based; the game's own joint-order table
  was not found in the ELF, so MVS animation retarget needs that mapping
  confirmed (follow-up for the video lane — the converter is
  `koc2_to_bannon.py`, which already maps MVS joints to Bannon bones).
- Skinning: per-vertex (section bone, t) + (parent bone, 1−t) from the file's
  own w2 weights. No invented weights.
- Scale: ×(1.88/17.88) to meters (Nakamura is 188 cm).

## Known gaps / follow-ups

- **Accessories not included.** Nakamura's accessory slots resolve to files
  15255, 15320, 15385, 15450, 15515, 15580, 15645, 15710, 15775, 15840,
  15905, 15970 (slots 0–11) and 14865 (slot 13); slot 12 (file 16035) does
  not exist. These are BARE VIF packet streams (no section headers, start
  with 0x600000NN), parse at /16, 89–173 verts each, but their vertices sit
  near the origin in a LOCAL space — the bone attachment + transform is not
  in the files and was not reverse-engineered (needs the accessory loader
  0x106fb8 placement logic + the appearance enable flags). Small items
  (wristbands etc.); the core body+face model is complete without them.
- **No textures.** The task asked for mesh + rig. UVs are in the GLB; the
  texture files (WRES-TEXTURE) were not extracted. The renders are flat gray.
- **Face scale 0.65 is a fit**, not a game constant (see above).
- **MVS joint-number mapping is role-based** (see Rig caveat). The video lane
  should confirm j3 vs j7 (L/R) against a known MVS motion before driving
  this rig directly from MVS data; the Bannon-skeleton path
  (`koc2_to_bannon.py`) is the proven animation route.
- The 128-byte companion files (5569, 7255, …) were not decoded (u16 tables
  + 0xFFFF padding + 0x7000/0x8800 fill); they are not needed for the mesh.

## Verification log

- Body 5564 point cloud = clean T-pose (first proof positions were right).
- Body 5564 OBJ render (list tris, flat shading) = recognizable wrestler
  body, headless (head is the face file) — topology then fixed to strips.
- Nakamura merged OBJ render (strip tris + smooth shading) = clean wrestler
  with head, correct proportions, no holes, no inverted faces.
- GLB re-import: 55 bones, 4,875 verts, 3,434 tris, 55 vertex groups,
  ARMATURE modifier present. Bind render = same clean T-pose.
- GLB pose test: rotating j3_shoulder_L +70° (local Z) + elbow +40° swings
  the left arm down to hang by the side with a bent elbow; mesh deforms
  smoothly, no tearing. (First attempt rotated about local Y = twist axis,
  barely visible — corrected to local Z.)
- L/R proven by the pose render (see Rig caveat).

## Format references (prior work used)

- MVS format + skeleton map: `~/workspace/koc2-vpw2-moveside/anim-side-by-side/WORKLOG.md`,
  `work/koc2_mvs_parse.py`, `work/koc2_to_bannon.py` (MVS lane).
- ELF model loaders (0x106cc0–0x106fb8), descriptor table 0x3EA630, driver
  0x10d9C0/0x10f1E0 — disassembled this lane with `elf_xref.py`/`gp_xref.py`.
- Roster/variant unpack: kactusken `tools/rosterdb.py` (`o['c0'] =
  p[0xa8:0x116]` → appearance[0:0x70] = model-params struct).
- No KoC2-specific model tool exists on GitHub (checked this lane); the
  parser here is the first .mdl extractor.
