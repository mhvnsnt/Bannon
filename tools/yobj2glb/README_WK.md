# Wrestle Kingdom 1 + 2 (PS2 YOBJ) pipeline

Extracts, converts, and re-rigs character models from Yuke's
Wrestle Kingdom (PS2, 2005, SLPM-66401) and Wrestle Kingdom 2
(PS2, 2007, SLPM-66714) into textured GLBs on the 2K26 universal
175-joint rig. Built 2026-11-22 by the WK1/WK2 extraction lane
(full-2K26-pull program). No dedicated WK extractor existed on
GitHub — this pipeline was reverse-engineered from the game bytes,
building on xMcacutt/Yukes-YOBJ-Format-Documentation.

## Sources (free, no purchase)

Both ISOs from archive.org `ps2-isos-and-translations` (unrestricted):
- WK1 `Wrestle Kingdom (Japan).7z` (md5 bf11853366c208c8fc697badc7ad30a0;
  ISO SLPM-66401, md5 294c5b7e89ada4767ffc0ad1a1856364).
- WK2 `Wrestle Kingdom 2 - Pro Wrestling Sekai Taisen [NTSC-J]
  [SLPM-66714].7z` (md5 9d897c2ad62db0200017435b5af797ac; ISO md5
  247c80fd05d398e2bfc4899760e20ead).

## Tools

- `dip_extract.py` — DATA.DIP archive reader. Header 0x20 (LE u32s),
  0x2C-byte records, LEVEL-ORDER (BFS): A==0 dir, A==255 file with
  size in 32-byte units. `parse_table()` + `find_ymp()` locate files
  by DIP path.
- `yobj_ps2.py` — PS2 YOBJ → textured GLB. Reads the YOBJ directly
  from the DIP (the package extends past the file's table size into
  following bytes). Handles WK1 (.ymp, 0x20 strip entries) and WK2
  (.mdl, 0x10 strip entries; material table immediately after POF0
  instead of 0x800-aligned). Embeds decoded RTX3 textures as PNGs.
  Usage: `yobj_ps2.py DATA.DIP <relpath-in-dip> <out.glb>` or
  `yobj_ps2.py DATA.DIP @0x<dip-offset-of-DUMY> <out.glb>` (for
  YOBJs living in a neighbouring table slot, e.g. inside all.tex).
- `rtx3_decode2.py` — RTX3 texture → PNG decoder (standalone).
- `retarget_wk.py` — WK Biped → 2K26 universal 175-joint rig
  (locomotive `retarget_named.py` + WK semantic map). Use
  `--rigid-fingers` (WK fingers splay under pose otherwise — the WK
  hand sits ~0.12 m from Cody's finger pivots). Do NOT use the
  KoC2-style shoulder repose on WK sources: WK bodies are smaller
  (1.75 m vs Cody ~1.9 m), so rotating the arm down moves the WK
  elbow AWAY from Cody's elbow (0.11 m → 0.176 m) and the forearms
  mangle. Verified: validate V1–V9 PASS, flip CLEAN, pose PASS.
- `wk_bip_to_j.json` — 59-pair WK Bip → 2K26 J_ name map
  (J_Chest ← Bip Spine1; J_Spine2 has no WK counterpart and takes
  zero mass; Finger0 = thumb).

## Format notes (reverse-engineered)

- DATA.DIP: see `dip_extract.py` docstring. Files are stored
  sequentially in record order; every stored size is a multiple of
  2048. Duplicate filenames exist within dirs (the extractor keeps
  the last copy — read models from the DIP directly).
- PS2 YOBJ: little-endian, VIF Vector4f buffers. Pre-header DUMY +
  0x10; all pointers relative to DUMY+0x10. Mesh descriptor 0x40
  (the +0x24 field is the skin-section Vector4f count, NOT a face
  count). Hashed records (vert_count, bone_count, vert/normal
  offsets, bone0..3). Skin weights are ONE stream assigned to
  multi-bone verts in hashed-record order; single-bone verts are
  100% that bone. Bones 0x50 (name[16], pos, Euler XYZ, parent).
  Bone 0 is 'null' (static root — zero weight, A10).
- RTX3: records are contiguous [64B header][pixels][CLUT] from the
  RTX3 magic. Table offsets are cumulative record sizes plus the
  first texture's offset, so header_start = blob +
  (offset − first_offset). Header u32[7]: 0x14 = 4-bit, 0x13 = 8-bit.
  u32[8] = packed dims (w/h order by vertical smoothness). u32[9] =
  pixel bytes. CLUT (16/256 RGBA, as-stored order) follows pixels.
  4-bit: low nibble first, row-major.
- WK1 chara/000–016 hold 29 model YOBJs (most inside all.tex /
  col.pac slots, not their own .ymp bytes). WK2 wrestlers are
  load/e22/*.mdl (132 files, each with its own DUMY); WK2 YOBJs
  carry the wrestler's name as object 0 (e.g. 'tenzan', '天龍').

## Characters landed (this PR)

Wrestle Kingdom 1: Misawa (ZENITH), Arashi (new), Nakanishi
(GREAT_WHITE_NORTH), Nishimura (new). Wrestle Kingdom 2: Kea,
Murakami, Nishimura, Yamamoto, Hansen, Tanaka (new); Nakanishi, Inoue,
Tenryu (existing entries). See `src/data/model_sources.json`.

## Gate fixes (l2, 2026-11-23)

- **Blood face plate:** WK2 YOBJs carry an untextured `blood` face
  mesh (the in-game bleeding overlay, hidden until bloodied). The
  converter skips `blood` submeshes — emitting them opaque white
  occluded the textured face. Already-converted GLBs were fixed with
  `strip_blood.py` (JSON-only removal; strip_blood.py in this directory).
- **Chest-tear skin repair:** WK chest verts are weighted onto
  neck/head/shoulder bones in the source; after the retarget the idle
  shoulder drop tears the pecs on bare-chested models. Fixed with a
  v6-style gradual transfer (`repair_wk_chest.py` in this directory:
  chest-region stray weight -> nearest J_Chest/J_Spine2/J_Spine1,
  height-normalized falloffs, rim verts kept, top-4 renormalize).
  Smoothing was tried and REJECTED — it blurs the multi-mesh seam
  weights and opens gaps at the collarbone. Residual: a mild sternum
  groove on the worst cases (Tanaka), accepted as a known minor.
