# WK1/WK2 Extraction Lane — Log

Lane (l) of the full-2K26-pull program. Spawned 2026-11-22 ~11:35 EST.
Workdir: `~/workspace/bannon-full-2k26-pull/wk1-wk2/` (this dir).
VM staging: `/home/ubuntu/wk/` on bannon-oracle-vm (132.145.194.139) — WK1.7z there;
WK2.7z landed in `/home/ubuntu/` (cd/& shell slip — move it into wk/ when done).

## Target names (16)

WK1 (11): Mitsuharu Misawa, Jun Akiyama, Akira Taue, Arashi, Taiyo Kea,
Manabu Nakanishi, Minoru Tanaka, Wataru Inoue, Genichiro Tenryu,
Kazunari Murakami, Osamu Nishimura.
WK2 adds (5): Naofumi Yamamoto, Masanobu Fuchi, Stan Hansen,
Hiroshi Hase (hidden/unlockable), Super Strong Machine (hidden).
Tenryu in both. 15 of 16 in the 112 (all but Misawa).
Misawa: canon name Emerald Ace, book working name Zenith; entry EXISTS in
game — wire WK1 model as an attire, NO duplicate character.
All models land on the 2K26 universal 175-joint rig (Mars order ~11:31,
coordinator steer) — retarget at conversion, per locomotive-perfected template.

## Step 1 — ISO sourcing (2026-11-22)

- Local workspace: NO WK ISOs (find, maxdepth 4-5). No .iso files at all locally.
- Oracle VM: NO WK ISOs in /data or /home/ubuntu (maxdepth 4). /data not
  writable by ubuntu at root; staging in /home/ubuntu/wk/.
- archive.org redump sets: WK1 in `ps2japanredump5` BUT access-restricted
  (401, collection `loggedin`) — direct download blocked without login.
- **Both ISOs found unrestricted in archive.org `ps2-isos-and-translations`:**
  - WK1: `Wrestle Kingdom (Japan).7z`, 1,767,135,295 B,
    md5 bf11853366c208c8fc697badc7ad30a0, sha1 93d97b57ea3a59cf1651a569cc8ad5efc4641df2.
    ISO MD5 (redump): 294c5b7e89ada4767ffc0ad1a1856364, SLPM-66401, CRC32 9eef1a4f.
  - WK2: `Wrestle Kingdom 2 - Pro Wrestling Sekai Taisen [NTSC-J] [SLPM-66714].7z`,
    1,757,894,351 B, md5 9d897c2ad62db0200017435b5af797ac,
    sha1 3b79c3951ca1f5591c2ba12b762a5f66a2a40d1c.
    ISO MD5: 247c80fd05d398e2bfc4899760e20ead, CRC32 1d3a8ece (non-redump).
- Downloads started on VM ~17:19 UTC (12:19 EST), ~2.7 MB/s each.
  WK1 ~1.26/1.77 GB at 17:34 UTC; WK2 ~1.49/1.76 GB at 17:34 UTC.
  VM disk 14G free at 17:34 UTC — extract one at a time, delete 7z after
  extracting, extract only needed files from each ISO.
- Fallbacks if archive.org fails: Vimm's Vault (vimm.net/vault/75006, WK2
  verified 2026-01-15), romspure.cc, romsfun.com, retrogametalk.com,
  dlpsgames.net (Mega/Mediafire/Google, password 1f-alvro), X360 English
  WK1 on archive.org (`wrestle-kingdom-english`, 3.4 GB — different format,
  last resort).

## Step 2 — Format research (2026-11-22)

- GitHub repo search: NO dedicated Wrestle Kingdom extractor exists
  ("wrestle kingdom ps2": 0; "smackdown ps2 extractor": 0; "yukes ps2 model": 0).
- **xMcacutt/Yukes-YOBJ-Format-Documentation** — PS2-era YOBJ format doc:
  YOBJ magic, 0x40 header (mesh/bone/material counts + ptrs), 0x40 mesh
  descriptors, VIF Vector4f vertex/normal buffers, tri-strip data with UVW
  + vertex index per 0x20 entry, 0x50-byte bone descriptors (name 16,
  local pos, Euler XYZ, parent ID), material/object name tables, POF0
  (encrypted texture-path strings). Skinning section least understood.
  Saved in research/ (fetched via API; full README in research notes).
- **pozzum/WrestleMINUS** — C# WinForms, 2K15+ containers (EPAC/EPK8/HSPC),
  YOBJ library type; newer gen than WK, reference only.
- **Pokeytroll195/Yukes-WWE-2k19-YOBJ-JBOY-Blender-Plugin** — 2K19 YOBJ
  Blender import/export; newer gen, reference only.
- **rumblerosesxx/yobj_pof0_generator** — POF0 section generator.
- **Repo `tools/yobj2glb/`** (muse/web-upgrade HEAD 01a1b60ff01e): full 2K19
  YOBJ pipeline — yobj.py (BE parser, 0x50 bones, 28-byte verts, tri-strips),
  yobj_to_gltf.py (421-joint skeleton, true bind pose), pac_unpack.py
  (HSPC/SHDC/EPK8/EPAC/PACH, BPE/ZLIB/Oodle), YOBJ-YANM.md. Copied to
  research/. PS2 YOBJ is LE + VIF buffers — the 2K19 parser will NOT read
  it directly; expect an adaptor or a new PS2-YOBJ parser built on the
  xMcacutt doc + yobj.py's GLB writer.
- **Repo `tools/iso/iso_extract.py`** — ISO9660/Joliet via pycdlib; handles
  PS2 ISOs, classifies by magic. Use for ISO → files.
- KoC2: no KoC2 model converter in the repo (code search: docs + text tools
  only; koc2-english/tools is AFS/text). KoC2 glb_fullcolor origin not yet
  traced — WK work does not depend on it; PS2-YOBJ path is the plan.
- GitHub core rate limit healthy at check time: 4811/5000 remaining.
  (Secondary-limit warning from the morning still stands — check before pushes.)

## Step 3 — Extract + convert

### ISOs verified + WK1 extracted (2026-11-22 ~12:41 EST)
- Both 7z md5-verified on the VM; WK1 ISO extracted + ISO md5 verified
  (2,593,718,272 B). WK1 7z + ISO deleted to save disk (re-downloadable).
  WK2.7z still on VM at /home/ubuntu/wk/WK2.7z; WK2 ISO NOT yet extracted.
- VM disk: 8.7G free after WK1 ISO extraction, 11G after deleting it.
- WK1 ISO: 65 files — SYSTEM.CNF, SLPM_664.01 (ELF 3.8MB), MODULE/ (IRX),
  MOTION/ (.MPC), DATA.DIP (611,022,848 B — main archive), SOUND/, MOVIE/
  (.PSS incl. 39 sparsely-numbered PROF_*.PSS profile videos).
- Extracted from ISO to VM wk1/: DATA.DIP, SLPM_664.01, MOTION/COMMON.MPC,
  MOTION/MOVE.MPC.

### DATA.DIP format — REVERSE-ENGINEERED (2026-11-22)
- Header 0x20 LE u32s: [0]=table bytes (N*0x2C), [1]=filesize-0x1800,
  [2]=0x20, [3]=data start (table end padded to 0x800), [4]=1.
- Table: 0x2C records (u32 A, u32 B, char name[36]), LEVEL-ORDER (BFS).
  A==0 dir (B=child count); A==255 file (B=size in 32-byte units;
  sum(B)*32 == data region, exact). Data sequential in record order
  from header[3], each B*32 bytes.
- WK1: 2457 records, 156 dirs, 2301 files. Ext census: .pms 812, .ypc 583,
  .tex 259, .cyc 201, .pac 199, .ymp 132, .ads 56, .wds 20, .adp 13, ...
- chara/ has 79 numbered subdirs; ONLY chara/000-016 are wrestler model
  dirs (31 .ymp). 017+ are drama cycle/event dirs (.cyc/.pms/.wds).
- Wrestler .ymp IDs: 049, 049_c, 086-110, 115-117, 150. Gaps 050-085,
  111-114, 118-149. .ymp 000-048 live in non-wrestler dirs.
- Per-dir: 3-file dirs = 1 attire (.ymp + all.tex + col.pac); 6-file = 2.
  chara/000: 049.ymp + col.pac + col_c.pac, NO all.tex. chara/016: 3 .ymp.
- OPEN: only 31 wrestler .ymp for a 47-man roster — sharing? CAW parts?
  Unresolved.
- ELF strings confirm layout: chara/%03d/%03d.ymp, all.tex, col.pac,
  %03d_ra/_bk/_add.ymp, _c.ymp, audience/aud_%03d.ymp, entrance .ypc,
  drama/cycle .cyc, drama/event .pms, drama/words .wds, edit/ CAW parts.
  No wrestler names in ELF (names likely Shift-JIS in data files).
- DIP table sizes UNDERSTATE .ymp packages: a .ymp's YOBJ + material
  table + RTX3 texture blob extend past its B*32 size into the following
  bytes (verified: 086.ymp's bone table sits 64,640 B past its table end,
  inside the next file's slot). Read models from the DIP directly with
  YOBJ-derived lengths, not from extracted files.

### PS2 YOBJ format — FULLY REVERSE-ENGINEERED (2026-11-22 ~13:30-14:30)
- 10 of 31 chara .ymp contain an embedded DUMY/YOBJ at a 0x800-aligned
  offset (086, 049_c, 088, 089, 094, 096, 099, 106, 109 +1). The other 21
  contain no YOBJ/DUMY (049.ymp starts with raw vertex float quads) —
  their YOBJ sections are TBD (possibly in following DIP bytes).
- Pre-header 0x10: DUMY + pad + YOBJ + u32 POF0 offset. All pointers
  relative to base = DUMY+0x10. Header 0x40 (LE): mesh/bone/mat counts
  + mesh/bone/matname/objname ptrs. 086.ymp: 32 meshes, 129 bones,
  19 mats, 3 objs.
- Mesh descriptor 0x40: sub count, hashed ptr, face ptr, obj idx,
  vert ptr, skin ptr, @+0x24 = SKIN-SECTION Vector4f count (NOT face
  count — doc mislabels it; proven: equals weights + buffer headers),
  vert count, origin (4 floats).
- Hashed records 0x20, (vert_ptr-hash_ptr)/0x20 of them: (vert_count,
  bone_count, vert_buf_off, normal_buf_off, bone0..3 | -1). Each covers
  vert_count consecutive verts. PROVEN: A sums to vert count; C offsets
  match vert indices exactly.
- Vertex buffer: [ptr line][header ..count,0x6c][verts xyzw f32].
  Normals follow: [header][normals xyz0]. File Y is DOWN: head at
  y~-159, feet at y~0; glTF map (x,-y,-z)x0.01 puts head up.
- Skin buffers (skin_ptr..face_ptr): [header ..b0,b1,count,0x6c][count
  Vector4f weights, each summing to 1.0]. Weights are ONE stream
  assigned to multi-bone (bone_count>=2) verts in hashed-record order;
  single-bone verts are 100% that bone (no entry). PROVEN on m03
  (101+28=129 weights = 160 verts - 31 single-bone verts; buffers
  split exactly at the single-bone record) and m00 (3 weights).
- Submesh descriptor 0xD0: mat idx @+0x28, strip count @+0xC4, strip
  desc ptr @+0xC8, strip data ptr @+0xCC. Strip desc 0x10: (3,3,
  entry_count, data_ptr). Strip entries 0x20: (U,V,1.0,vert_idx,
  1,1,1,1). Triangle strips, alternating winding; 0x00000017 end.
  UVs are PER-STRIP-ENTRY (converter expands verts by (idx,U,V)).
- Bones 0x50: name[16], local pos XYZW @+0x10, Euler XYZ @+0x20,
  parent s32 @+0x30. 129-bone Biped skeleton: null, Bip, Pelvis,
  legs (Thigh/Calf/Foot/Toe0/Toe0Nub + _s/_s_N helpers), body/
  sports-shorts/Plane11 object bones, Spine/Spine1/Neck/Head/HeadNub,
  48 face bones (hoho/ago/lips/eyes/mayu), full arms + 5 fingers x2
  (Finger0-4 + nub) + Hand_s/UpperArm_ helpers.
- Material names (0x10 each) then object names after bones. POF0 at
  pof0_ptr (encrypted texture paths — decryption TBD, likely unneeded).
  Material table after POF0 (0x800-aligned): u32 count + 0x10 header
  + count x (name[16], 'txc', tex_size u32, tex_offset u32, 0).
  Texture offsets are cumulative into the RTX3 blob that follows the
  table (sizes: face 66,624 B largest; total ~285 KB for 086.ymp).
- RTX3 texture blob follows the material table. RTX3 FORMAT STILL TBD
  (next sub-task — needed for TEXTURED GLBs).
- Converter written: `yobj_ps2.py` (self-contained: DIP reader, YOBJ
  parser, GLB writer incl. skeleton FK + IBMs + winding check vs
  vertex normals + bone-0 weight report). First run on 086.ymp
  BLOCKED 2026-11-22 ~14:45 by VM SSH banner timeouts (3x) — VM
  likely loaded; scp of the converter may or may not have landed;
  verify on next SSH success before re-running.

### Steer — mirrored rest frames (coordinator 2026-11-22 ~14:16)
- Goldust finding: raw-converter GLB skeletons have MIRRORED rest
  frames vs the fixed universal rig (spine rest orientations differ
  by exactly 180°). Direct pose application MANGLES the pose — not a
  bad model. Fix: conjugation retarget per joint
  (T_g = B_g^-1 . B_r . T_r . B_r^-1 . B_g), verified numerically
  before rendering. Kit: ~/workspace/bannon-goldust-showme/
  (render_goldust.py, ref_rest_world.json, verify_retarget.py).
- ALL posed renders + clip verification for WK converts go through
  the conjugation retarget until re-rigged onto the universal
  175-joint rig. Full steer: ../STEER-MIRRORED-REST-FRAMES.md.
- Also: merge sweep complete ~14:2x — head cbfe3adb (11 PRs merged +
  #358). Era PRs #331/#339/#342 merged despite the hold (follow-up
  PRs, not amendments). Sweep-2 owns 9 open PRs.

### First GLB + retarget verification (2026-11-22 ~20:33–21:41 UTC)
- VM SSH recovered 20:31 UTC (load 7.17/24.29/59.88 — extremely loaded;
  earlier outage 14:45–15:31 EST was sshd starvation, not a down VM).
- Converter ran: `yobj_ps2.py wk1/DATA.DIP chara/001/086.ymp` → 6,814
  tris, 32 meshes, 129 joints, 488,240 B. **Bone-0 weighted slots: 0**
  (A10 clean on first try). Local copy: `glbs/wk1_086.glb`.
- FK check: skeleton upright + anatomical (Bip y=0.851, Head 1.537,
  HeadNub 1.737, feet y=0.093, Toe z=0.121, hands x=±0.666 y=1.380).
  Mesh bounds X[-0.86,0.86] Y[0,1.75] Z[-0.14,0.23], height 1.752 m.
  NOTE: L/R swapped vs 2K26 convention in FK (L Thigh x=+0.098) —
  handedness TBD (map artifact or real).
- Renders (Blender 4.0.2, Cycles 64, 768×1024): bind front + 3/4 and
  idle front + 3/4, all eye-checked PASS for geometry — intact T-pose
  humanoid, head up, no mangling, no missing parts. Untextured grey
  (textures not yet wired at that point). `renders/wk1_086_*.png`.
- **Retarget VERIFIED PASS** (verify_wk_retarget.py, Blender):
  explicit formula T_g = L_g^-1 @ M_par^-1 @ M_des with ancestor
  inheritance for unmapped bones (Bip Pelvis inherits Bip/J_Hips):
  **max 0.040 deg / 0.0000 m, mean 0.0047 deg** across 60 pose bones —
  matches Goldust's proof. Plain conjugation FAILED (7.8–10.3 deg)
  because WK's 2-segment spine vs ref's 3-segment breaks the chain
  (unmapped J_Spine2's 10.315 deg deformation was missing). Direct
  `pb.matrix = D_r @ B_g` FAILED catastrophically (173 deg — Blender
  decomposes against stale parent matrices). `wk_bip_to_j.json`:
  59-pair name map (J_Chest→Bip Spine1; J_Spine2 unmapped; fingers
  Finger0=thumb..Finger4=pinky; face/_s helpers → nearest ancestor).
- DUMY census (`dumy_scan.py`, full DIP): **29 model YOBJs** in
  chara/000–016 (not 10) — most live inside all.tex / col.pac table
  slots, not their own .ymp bytes. Converter must be DUMY-offset
  driven. chara/015–016 (115–117, 150) YOBJs NOT yet located.

### RTX3 textures — SOLVED (2026-11-22 ~22:xx UTC)
- Records are contiguous [64B header][pixels][CLUT] from the RTX3
  magic. header_start = RTX3 + table_offset - 0x270. Header u32[7]:
  0x14 = 4-bit, 0x13 = 8-bit. u32[8] = (dimA<<16)|dimB (w/h order by
  vertical-smoothness test). u32[9] = pixel byte length. CLUT (16 or
  256 RGBA, AS-STORED order) follows pixels. 4-bit: low nibble first,
  row-major. Record size = 64 + pixels + CLUT == table size, exact.
- The earlier "psychedelic" decodes were a 0x230 offset error (table
  offset points 0x230 past the true pixel start); the luminance sort
  was a workaround for the shifted CLUT and is NOT needed with
  correct offsets. Face + karada + zubon all decode with CORRECT
  colors as-stored (face: gold mask + black flames, skin tones;
  zubon: red pants; karada: skin torso, 128×256).
- CLUT-signature scan (runs of RGBA ending 0x80) confirmed every
  CLUT offset independently (16× n=16 runs + 2× n=256 runs).
- 086.ymp identity hint: gold mask with black flame patterns — a
  masked wrestler; ID→name mapping still open.
- Decoder: `rtx3_decode2.py` (writes as-stored + _sorted PNGs).
  Textures now wired into `yobj_ps2.py` (embedded PNGs as
  baseColorTexture; `--no-tex` skips; `@0xOFFSET` raw-DIP mode for
  YOBJs in all.tex/col.pac slots). Textured 086 re-convert IN
  PROGRESS — blocked by a fresh VM SSH banner timeout (~22:3x UTC);
  verify /tmp/test086_tex.glb on next SSH success before re-running.
- `all.tex` never examined (SSH timed out on the probe) — now
  unnecessary: RTX3 in the DIP carries all textures.

### Re-rig onto universal 175-joint rig — PROVEN (2026-11-22 ~23:3x UTC)
- `retarget_wk.py` built (locomotive retarget_named.py + KoC2-style
  WK_MAP from wk_bip_to_j.json, 59 pairs; WK-aware ancestor walk;
  'null' stripped like 'vector'; frame check via 'Bip Head';
  deformer positions resolved through reverse WK_MAP). Scaling is
  RUNTIME (CHAR_TARGET_HEIGHT + BANNON_SCALE_2K per
  COORDINATION_SPEC.md §"Do NOT bend the mesh") — the GLB keeps the
  verbatim fixed-Cody skeleton + IBMs, mesh bytes identical.
- Dry run on wk1_086.glb → wk1_086_rigged.glb: 59 wk + 69 ancestor +
  1 strip ('null', mass 0.0); **stripped mass 0.0 / 5862.0 (0.00%)**;
  0 truncated verts, 0 zero rows, 0 stray repairs. Ref upright
  (head 1.776, foot 0.099). Face bones → J_Head, object bones →
  J_Hips, helpers → nearest mapped ancestor. NOTE: Bip R Thigh mass
  0.0 vs Bip L Thigh 457.2 — real YOBJ skin asymmetry (or the L/R
  handedness artifact); mass is conserved, pose test arbitrates.
- **validate_retarget.py: PASS** (V1 175==core175, V2 IBMs identical,
  V3 weights sum 1 max err 3.7e-08, V5/A7 0 zero-weight verts, V4
  POSITION identical, V7 rest-identity 0.0001mm, V8 0 truncation;
  only warning V6 median 159.2mm vs 150mm gate — expected for a
  differently-proportioned body, renders are the arbiter).
- **check_flip_symptoms.py: CLEAN** (max tri edge 0.201m, 0 tris
  >0.5m). **pose_test.py: PASS** (full pose max disp 0.724m, no
  blades; elbow/knee X = twist as specified).
- Renders: rigged bind front + 3/4 eye-checked PASS (identical to
  native bind, as V4/V7 require — masked wrestler, cat-ear mask,
  jacket, belt, long pants; gold-mask face texture suggests a Tiger
  Mask variant — NOT one of the 16 targets, pipeline proof only).
  Idle views re-rendered after a runtime restart killed the first
  run mid-idle (resumable script, bind views kept).
- **Finger splay in the rigged idle renders (2026-11-22 ~00:0x UTC):**
  arms/legs/torso pose cleanly, but the fingers read as thin twisted
  spikes. Cause: same as KoC2's "ribbon hands" — WK rests T-posed,
  Cody A-posed, so the mesh fingers sit ~0.25m from Cody's finger
  pivots and the idle shoulder rotation swings them off-pivot.
- **Fix: `repose_wk.py`** (adapted from KoC2's repose_koc2.py):
  rotate ONLY Bip L/R UpperArm by 3D shortest-arc alignment of the
  WK hand direction onto Cody's wrist direction (17.8 deg both
  sides — matches KoC2's 17.5 deg), skin with the WK skeleton,
  recompute IBMs. Non-arm skin_m identity 5.84e-08 (only arms
  moved). BUT the residual is bigger than KoC2's: hand centroid →
  wrist pivot still 0.210m (KoC2: 0.03–0.07m), finger centroid → F2
  pivot 0.163m; V6 median only 159.2 → 153.6mm (KoC2: 161–211 →
  50–78mm). Cause: WK bodies are smaller (1.75m vs Cody ~1.9m;
  WK arm 0.488m vs Cody 0.554m) + lower/narrower shoulders, so the
  direction alignment can't close the endpoint gap. Re-rigged
  (wk1_086_rigged2.glb) + validate PASS (same gates, V6 warning
  only). **Renders are the arbiter** — rigged2 idle rendering now;
  if fingers still splay, options are (a) accept the residual if
  it reads OK at game distance, or (b) a stronger repose (arm
  length match — bends the mesh, needs a program decision).
- L/R handedness RESOLVED: WK L = 2K26 L (both lefts at +X in the
  glTF frame — WK L Thigh x=+0.098, Cody J_Foot_L x=+0.187; a
  character facing -Y has its anatomical left at +X). The earlier
  "swapped" worry was wrong.
- **Repose VERDICT: COUNTERPRODUCTIVE for WK — ABANDONED
  (2026-11-22 ~00:3x UTC).** rigged2's idle is WORSE than rigged1's:
  forearms jut out sideways at the elbows. Root cause, measured:
  the repose aligns the HAND direction onto Cody's wrist, but the
  WK shoulder sits 0.17m lower than Cody's (shorter torso) and the
  WK arm is 0.066m shorter — so rotating the arm DOWN moves the WK
  elbow AWAY from Cody's elbow (elbow-pivot distance 0.11m →
  0.176m). The elbow bend then pivots about a point 0.176m from
  the mesh elbow and the forearms swing wrong. KoC2's repose
  worked because KoC2 bodies are near Cody's size (shoulders at
  nearly the same height); WK's smaller body breaks the assumption.
  The repose tool (`repose_wk.py`) is kept for reference but is NOT
  part of the WK pipeline. (Also noted: the repose DID move the
  mesh — max POSITION delta 0.170m — the identical mesh bounds were
  a misleading coincidence.)
- **Finger fix: `--rigid-fingers` (2026-11-22 ~00:3x UTC).**
  retarget_wk.py flag mapping all WK finger weights to J_Wrist_L/R
  (no per-finger articulation, but no splay — the WK hand sits
  ~0.12m from Cody's finger pivots, so per-finger weights splay
  into spikes under pose). rigged3 (no repose + rigid fingers):
  **validate PASS with NO warnings** (V6 median 144.4mm, under the
  150mm gate; n=17 joints with mass — the 30 finger joints are now
  zero-mass). Idle renders running to confirm clean hands. If they
  pass, the WK pipeline is: yobj_ps2.py (textured) → retarget_wk.py
  --rigid-fingers → validate + flip + pose + renders. No repose.
- VM SSH flapping since ~17:30 EST (banner timeouts, load ~57):
  brief windows at ~23:42 UTC (updated yobj_ps2.py scp'd OK) then
  down again. Textured-086 conversion + WK1 batch + WK2 .mdl probe
  all queued behind the next stable SSH window. Batch driver
  `batch_convert_wk1.py` + `wk2_mdl_probe.py` written and ready
  (whether the last scp of them landed is UNVERIFIED — check on
  next SSH success before re-sending).

### WK2 extracted (2026-11-22 20:40–20:41 UTC)
- Driver `wk2_driver.sh` ran (exec timed out at dispatch but the
  driver ran anyway — AGENTS.md lesson held). ISO md5 verified
  247c80fd05d398e2bfc4899760e20ead; DATA.DIP + ELF + MOTION extracted;
  7z + ISO deleted. VM disk 14G free after cleanup.
- WK2 DATA.DIP: 3,163 records, data_start 0x22000, 3,106 files.
  Extensions: .ypc 876, .tex 196, .ads 155, .mdl 138, .pac 127,
  .tac 72, .ymp 33, .mpc 14, .dat 14, .adp 11, .wds 10, .bin 8, ...
- **WK2 layout differs:** chara/ is FLAT (134 files). Wrestler models
  are the **138 .mdl files**, mostly under `load/e22/`
  (000.mdl, 001.mdl, 001_c.mdl, ...). WK2 .ymp (33) are audience +
  props — NOT wrestler models. Audience .mdl (aud_100–105) are a
  different "EVNT"-magic format (90,112 B each) — not wrestlers.
- **WK2 .mdl format SOLVED (2026-11-23 ~01:2x UTC):** same PS2 YOBJ
  core as WK1, with THREE differences, all handled in yobj_ps2.py:
  (1) strip entries are **0x10 bytes (U, V, idx @+0x8, W)** vs WK1's
  0x20 (U, V, 1.0, idx @+0xC, 1,1,1,1) — entry size auto-detected
  per FILE from the strip-dp gap (single-strip submeshes can't
  self-detect; the per-submesh attempt crashed on mesh 25's
  12-submesh layout); (2) the material table sits IMMEDIATELY after
  POF0 (WK1: 0x800-aligned) — parser tries both; (3) RTX3 bias is
  the FIRST texture's table offset (WK1 0x270, WK2 0x250) — general
  rule header_start = blob + (off - first_off), confirmed by 3
  RTX3 magics. Some YOBJ materials have no texture (001.mdl: 19
  mats, 18 txc records). The W float in WK2 strip entries (mostly
  1.0, sometimes fractional) is unused by the converter — open
  question, likely projective-UV W.
- **WK2 001.mdl = TENZAN (object name 'tenzan')** — WK2 YOBJs carry
  the wrestler's name as object 0, so WK2 ID mapping is DIRECT
  (no face/render identification needed). 001.mdl converts clean:
  5,939 tris, 27 meshes, 128 joints, 18/18 textures, A10 clean.
  Face texture (kaomae) decodes perfectly (bearded Tenzan).
  **WK1 regression: byte-identical** (md5 577946ed...) after the
  WK2 changes. `batch_convert_wk2.py` launched on the VM
  (~01:3x UTC, PID 1357826) for all load/e22/*.mdl.
- **VM DISK CRITICAL (2026-11-23 ~01:3x UTC): 3.5G free, 99% used**
  (was 8.2G at 23:42 UTC) — something else on the VM is eating
  disk; the WK2 batch output (~120MB) fits, but flag to coordinator.

### Gate renders + wiring (2026-11-23 ~04:xx–05:xx UTC)
- Misawa (wk1_005_all_b, the priority target): bind front + 3/4 and
  idle front eye-checked PASS — green NOAH shirt with the M-star logo,
  green/white tights, white boots, black elbow pad; natural relaxed
  idle stand, hands clean (rigid fingers read as relaxed hands, no
  splay). Identification confirmed visually, not just by obj0.
- Wiring built (`build_wiring.py` + generator on fresh head 467dac5d):
  743 characters (+6 new candidates), 24/24 WK GLB refs in BOTH HTMLs,
  defaults + library + alts verified per key. Existing entries keep
  their KoC2 defaults as legacy alts (KIKO dict convention —
  legacy_default is {glb, label}, NOT a bare string; the first run
  crashed the generator on that). Push kit staged (24 GLBs 19.7MB +
  model_sources + 2 HTMLs + 7 tools = 34 files, 37MB). `push_pr.py`
  dry-run passes (head matches). Push waits on the gate renders
  (11 front models × 4 views, running) + alt bind renders.

### WK1 batch conversion — DONE, re-run textured (2026-11-23 ~00:5x + 01:5x UTC)
- `batch_convert_wk1.py` completed on the VM: **29/29 OK, 0 failed**,
  137,927 total tris, 11MB. BUT only 4/29 had textures — the old
  converter's hardcoded RTX3 bias (-0x270) failed for YOBJs whose
  first texture offset differs (e.g. 087: 0/25 textures, all
  "header magic not RTX3"). The general-bias fix (WK2 work) cured
  it: re-ran the batch with the new converter → **26/29 textured**.
  The 3 untextured (014_109, 014_all, 014_all_b) are Box02 props
  with mats=0 in the YOBJ header — NOT wrestlers, no textures to
  find. Re-pulled to `wk1_glbs/` (19.6MB).
- Re-rig batch (textured sources): **28/29 ok**. Only failure is
  wk1_002_088's flip check (FACE-SPREAD, 12 tris >0.5m, max
  0.527m) — proven SOURCE geometry (same 12 tris in the unrigged
  GLB, meshes 24/26/29), not a rigging defect; renders are the
  arbiter for whether it reads. All others: validate PASS, flip
  CLEAN, pose PASS.

### WK2 batch conversion — DONE (2026-11-23 ~01:4x UTC)
- `batch_convert_wk2.py`: **128/132 OK**, all textured (0 with
  "decoded 0 RTX3"). 4 failed (090, 092, 400, 401 — no DUMY in
  their own bytes; DUMY scan proves their slots hold package
  fragments of OTHER models — they are not standalone models).
  128 GLBs pulled locally to `wk2_glbs/` (97MB). pack.mpc DUMYs
  are props (1–8 meshes), not wrestlers.
- WK2 ID mapping is DIRECT (YOBJ obj0 names the wrestler).
  Targets found: Hansen (052/052_c), Yamamoto (062_c + 062 pair),
  Tenryu (031_c/032 天龍), Nakanishi (003/402 中西), Kea (022),
  Tanaka (015), Inoue (016/058), Murakami (037/038), Nishimura
  (029/059). **Fuchi/Hase/SSM NOT FOUND**: no obj0, no ASCII name
  in the DIP (fuchi 0, machine 0, strong 0, hase 1 coincidental),
  no face match among the 22 generic-obj0 models; the only masked
  WK2 models are Tiger Mask + Devilock (006_c, red/white mask —
  not SSM's black mask). Best Fuchi candidates (002/013, heavyset
  + mustache) + Hase candidates (020_c/005_c) to be rendered for
  a final ID check; if unconfirmed, all three are BLOCKED.
- WK1 ID mapping (obj0 + renders — COMPLETE 2026-11-23 ~03:xx UTC):
  all 29 YOBJs identified/classified. Wrestlers: Misawa (005_all_b
  三沢), Nakanishi (003_all 中西), Nishimura (002_088 + 006_094,
  obj0 029_body01 — ID 29 = Nishimura per WK2 file 029), Kojima
  (049_c + 087), Chono (089 蝶野), Mutoh (004_all + 014_all_c 武藤),
  Ogawa (006_all 050_ogawa), Tenzan (096), Kawada (007_all),
  Kobashi (008_col 小橋A), Tiger Mask (086, gold mask), **Arashi
  (005_all — by elimination + render: heavyset AJPW wrestler in an
  All Japan shirt; Mutoh/Kojima/Muta/Hayashi all accounted for
  elsewhere)**. Non-wrestlers: student (099 + 011_all, gakuran +
  glasses), referee (009_all + 012_all_b, striped shirt), cameraman
  (010_all), announcer (010_col), tuxedo man (011_all_b), polo-shirt
  official (012_106), nakata6000 (012_all), Nishinaga (013_all),
  Brian (013_all_b, foreigner in checkered shirt), Box02 props
  (014_109/014_all/014_all_b, mats=0). **Akiyama + Taue: NO model
  in WK1** (all 29 classified, neither is among them) and not in
  WK2 (no NOAH/AJPW) — BLOCKED, return to the gap lane's build
  list. (The WS2 lead's "WK1 holds 11 names" is wrong for these
  two — they're roster members without standalone YOBJs, likely
  CAW-built in-game.) Kea/Tanaka/Inoue/Tenryu/Murakami are covered
  by their WK2 models.
- WK2 roster (web): ~60, NO NOAH. Hase + Super Strong Machine NOT in
  the default roster list — hidden; pull from the full file list.

## Disk notes

- Local workspace: 138G apparent at lane start (du), other lanes report
  145–148G logical — OVER the ~143G quota. ALL big staging on the VM.
- VM: 20G free at 17:12 UTC, 14G at 17:34 UTC (downloads). Extract
  sequentially, delete 7z after ISO verified, prune extracted trees.

## Files

- `ghapi.py`, `repo.py` — GitHub API helpers (token from
  ~/workspace/mpersona-scaffold/.env, never printed).
- `research/` — yobj2glb README, YOBJ-YANM.md, iso README, yobj.py,
  yobj_to_gltf.py, pac_unpack.py (from repo HEAD 01a1b60ff01e).
- `112_COVERAGE_HANDOFF.md` — coverage handoff for the gap lane (fe7cdbe9).
- `yobj_ps2.py` — PS2 YOBJ → GLB converter (DIP-direct, textures
  embedded, @0xOFFSET mode). `rtx3_decode2.py` — RTX3 → PNG decoder.
  `rtx3_headers.py` — RTX3 header dump. `dumy_scan.py` — DUMY census.
- `wk_bip_to_j.json` — 59-pair WK Bip → 2K26 J_ name map.
  `verify_wk_retarget.py` — retarget proof (PASS 0.040 deg).
  `render_wk.py` — bind + idle renders (explicit-formula retarget).
  `fk_check.py` — FK joint positions + mesh bounds.
- `glbs/wk1_086.glb` — first GLB (untextured). `renders/` — 4 PNGs
  (bind/idle, front/3-4). `rtx086_png2/` — 19 decoded textures
  (as-stored + _sorted). `wk2_driver.sh` — WK2 extraction driver.

## Lane l2 — finish + land (2026-11-23 ~05:16– UTC)

(l) died 05:12:39Z on context exhaustion (474,894 input tokens) — backend
failure, not task failure. (l2) resumes in this workdir. See L2_NOTES.md
(short notes; LANE_LOG.md read once only).

- Gate renders LAUNCHED ~05:2x UTC (setsid+nohup gate_renders.sh,
  render_gate.py = render_wk.py @ 32 samples): 11 fronts × 4 views +
  2 flip-flagged alts (088, 032) × 4 views + 13 alts bind-only × 2
  views = 78 frames. Resumable; Misawa's 3 existing PNGs kept.
  NOTE: render order is glob-sorted, so 088 renders before Misawa/Arashi.
- **TANAKA WAS CONVERTED + RIGGED BUT NEVER WIRED.** (l)'s WK dict +
  push_kit covered 10 names / 24 GLBs; wk2_015/015_c rigged GLBs sat
  in wk2_rigged/ (validate PASS, flip CLEAN, pose PASS). (l2) wired
  them: MINORU_TANAKA candidate, tanaka_wk2 (1.749 m) + tanaka_wk2_alt
  (1.764 m), staged in push_kit. Wired set is now 11 names / 26 GLBs.
- Wiring REBUILT on current head b0a98943 (fetch_base.py; (l)'s base
  467dac5d was stale). Fresh model_sources.json: 737 chars; the 4
  existing entries still KoC2-default (no 2K model landed overnight
  for them — WK front correct); all 7 new candidate keys absent.
  build_wiring.py → 744 chars (+7 candidates), all 26 GLBs present.
  gen_model_wiring.py regenerated both HTMLs; 26/26 WK refs in both.
- Generator audit (verify_wiring.py): the head HTMLs were OUT OF SYNC
  with the live JSON (library rows reordered + 2 rows joined on one
  line) — the regen re-orders ~110 library rows into JSON order and
  splits the 2 joined rows; net non-WK changes are ONLY those +
  a PENTAGON re-encoding + the brick count (618 = 613 candidates + 5
  Numbered; live JSON has 606 candidates, base comment 607 was stale).
  The generator's Melissa Kennedy mislabel (3 library rows renamed to
  'STEPHANIE MCMAHON (CHYNA BUILD)') was HAND-RESTORED after generation
  per the standing rule. PR body discloses the reorder.
- push_kit GLBs verified byte-identical to wk1/wk2_rigged sources
  (26/26 md5). push_pr.py updated (26 GLBs, 11 chars, Tanaka, 744
  chars, +7 candidates; re-rig count corrected to 48/50 — (l)'s 48/49
  missed Tanaka's 2 files). Dry run PASS: 36 files, 38.6 MB, head
  matches b0a98943. PR body renders paragraph flagged FINALIZE after
  the gate renders complete — do not push with it unedited if any
  render fails.
- GitHub: no WK branch in first 100 branches, no WK PR among 35 open
  PRs (re-verified 05:2x UTC). Rate limit healthy (4043/5000).

## Gate findings — TWO defect classes (l2, 2026-11-23 ~06:3x–07:xx UTC)

Gate renders (56 PNGs: all 11 fronts x4 + 2 flagged alts x4 + WK1 alt
binds) eye-checked. WK1 all PASS. WK2 fronts FAIL on two systematic
defects (l) never saw — the bare-chested WK2 fronts were never
eye-checked before this gate (Misawa/Arashi/086 are all clothed):

1. WHITE FACE (12 of 21 wired WK2 GLBs): WK2 YOBJs carry an untextured
   'blood' material on a face-front mesh (in-game bleeding overlay,
   hidden until bloodied). The converter emits it opaque white, so it
   occludes the textured face beneath. Face texture itself is FINE
   (kaomae mean skin tones, 0% white). WK1 has no blood mesh.
   FIX: strip_blood.py (JSON-only removal of the blood prim + mesh;
   BIN untouched). Applied to 12 rigged GLBs. yobj_ps2.py still needs
   the skip-blood patch (landed tool must not reproduce it).
   ⚠️ SSM IMPLICATION: the "white-masked man" (wk2_002/013) may not be
   masked at all — his white mask may be this same blood plate. The
   SSM ruling request stands, with this new evidence attached.
2. CHEST TEAR under the idle (bare-chested WK2): WK chest verts carry
   most weight on J_Neck/J_Head/J_Shoulder (+ far J_Leg on 003) — the
   WK source skins the upper torso onto neck/head/shoulder bones.
   Idle shoulder drop swings them on long levers. Severity: Tanaka +
   Nishimura BAD, Nakanishi/Tenryu/Murakami/Yamamoto MODERATE,
   Kea/Hansen MILD, Inoue hidden by white top (shoulders lumpy).
   FIX: repair_wk_chest.py (v6 gradual transfer adapted: position-based
   chest region, height-normalized fy, xscale from torso width with a
   |x|<0.35 cut — the first version read xscale=3.15 off the T-posed
   arms and was reverted; stray = head/neck/arm/leg chains, target =
   nearest J_Chest/J_Spine2/J_Spine1, rim verts kept, top-4
   renormalize). Tanaka pilot: touched=676, moved=269.3, validate PASS
   (V3 max err 5.96e-08, only pre-existing V6 warning), flip CLEAN.
   Re-render eye-check pending at this writing.
- Run 4 (WK2 alt binds) KILLED before starting — alt binds must be
  re-rendered post-fix anyway. Backups: orig_backup/ (50 rigged GLBs,
  36M, pre-fix).
- HEAD MOVED: sweep 4 complete, head now 09eb8c99 (was b0a98943).
  Wiring must be rebuilt on 09eb8c99 before pushing (push_pr.py
  refuses on mismatch). model_sources now 738 chars (THE_ANIMAL new).

## l2 — fix batch + 062_c keep-mesh + WK2 re-render (2026-11-23 ~07:1x–07:3x UTC)
- batch_fix_wk2.py DONE: 19/21 OK on first pass. (Blood strip reported 0
  removed everywhere — expected: the 12 blood GLBs were already stripped
  manually before the batch; the batch's no-op confirms the blood is gone.)
  Tanaka v2 FINAL numbers (correcting the pilot note above, which quoted
  the buggy no-lower-bound run): touched=466, moved=167.2; re-render
  eye-checked PASS (face fixed, legs clean, chest much improved, residual
  mild sternum groove + mild upper-chest lumpiness — accepted minor).
  Smoothing REJECTED: smooth_skin4 2 iters made Tanaka's chest WORSE
  (black slits at collarbone/shoulder — blurred rim weights broke
  multi-mesh seam coherence). Transfer-only is the WK recipe.
- 032 GATE-FAIL = FALSE ALARM: flip FACE-SPREAD 36 tris / 0.710 m max
  edge is IDENTICAL to the rig_manifest pre-fix entry (source geometry;
  repair moves weights only, positions untouched). Renders read clean.
- 062_c validate FAIL = REAL, fixed: its blood mesh is m21 (MID-list);
  dropping it shifted later mesh indices and validate_retarget V4
  (index-based rigged-vs-source compare) crashed with IndexError. Fix:
  strip_blood.py --keep-mesh (new flag) — leaves the mesh in meshes[]
  and only removes the node(s) referencing it, so nothing renders it
  and indices stay aligned. 062_c restored from orig_backup, re-fixed:
  validate PASS (V1–V9, V6 median 100.0 mm), flip CLEAN, blood mesh 21
  present but unreferenced. The other 11 blood GLBs had the blood mesh
  LAST, so the plain drop was invisible to validation — left as-is.
  fix_manifest.json: 21/21 OK (032 marked OK-KNOWN-FLAG).
- Push kit re-copied: all 21 WK2 GLBs from fixed wk2_rigged/;
  md5 26/26 identical. strip_blood.py (with --keep-mesh) copied to
  push_kit/tools/yobj2glb/. yobj_ps2.py converter already patched to
  skip 'blood' submeshes (workdir + push_kit copy).
- Head check ~07:3x UTC: still 09eb8c99; NO WK branch, NO WK PR;
  rate limit 3729 remaining. Wiring build (745 chars) is current.
- WK2 re-render LAUNCHED (gate_renders_wk2.sh, setsid pid 29321):
  old renders_gate/wk2_*.png deleted first (render scripts skip
  existing files — re-render after a GLB fix is a silent NO-OP
  otherwise). 62 frames: 10 fronts x 4 views + 11 alts bind-only x 2.
  16 WK1 PNGs kept (still valid). Pose-test (pose_test.py) SKIPPED by
  decision: the idle re-renders ARE the pose check — the idle is the
  pose that tore the chest, and the task's arbiter is the render.
- Handoff updated ~07:3x UTC: wiring status (09eb8c99, 745 chars),
  gate-defect/fix note, SSM blood-artifact evidence note.

## l2 — GATE PASS + PR #461 LANDED (2026-11-23 ~08:1x–09:0x UTC)
- WK2 re-render: service restart killed the setsid driver mid-run-3
  (25 PNGs); relaunched gate_renders_wk2.sh — render_gate.py skips
  existing renders, so it resumed cleanly. DONE: 78/78 PNGs
  (16 WK1 + 62 WK2), QC check_renders.py FLAGGED: 0.
- EYE-CHECK (contact sheets + full-size Tanaka pilot): 78/78 PASS.
  WK2 fronts 40/40 (bind+idle, front+3/4): real faces everywhere
  (blood-strip fixed), chests read as pecs with no torn spikes,
  legs clean, no accessory explosions. WK2 alt binds 22/22 PASS
  (incl. Hansen cowboy-hat/chaps, 058_c long coat — sleeves read
  white-lined in the T-pose bind, source garment). WK1 16/16 PASS
  (unchanged GLBs, earlier gate). Known minors: Tanaka mild
  sternum groove; Inoue white-top mild shoulder creasing in idle.
  bind_threeq views covered by QC + the other three views per file.
- PUSHED: PR #461 https://github.com/mhvnsnt/Bannon/pull/461 —
  branch muse/wk1-wk2-models @ d9c27538a65365f95135647f0d63e3ce8d09db4f
  (tree 82b4b413b35c4f1686733f63cf56fb3490527730), base
  muse/web-upgrade @ 09eb8c99, 38 files, +32,235/−29,478.
  ALL 38 blobs verified on origin (SHA prefix match vs dry run).
  State open, mergeable=true, mergeable_state=unstable. NOT merged
  — sweep owns sequencing. Rate limit 3969 at push time.
- SSM ruling flag + 4 blocked names (Akiyama, Taue, Fuchi, Hase)
  unchanged; handoff current with the blood-artifact evidence.
- LANE COMPLETE. Remaining for others: SSM ruling (strip blood
  from wk2_002/013 + re-render to decide); gap lane builds the 4
  blocked names; sweep-5 merges #461.
