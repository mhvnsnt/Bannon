# JBOY→GLB Conversion Lane — PROGRESS

Lane: Gangrel JBOY→GLB (SECOND respawn, agent b029e330, started 2026-11-21 ~00:15 EST).
Prior attempts died at startup on sqlx pool timeouts (no work done).
Workdir: ~/workspace/joemashups-wireup/

## Goal
Build a JBOY→GLB converter from pre-made community parts, convert Gangrel
(ch70602.pac, 2K20-era), gate + Cycles-render + eyes-on verify, land via
branch + PR vs muse/web-upgrade (no merges). Gangrel → Grave (canon #1)
as MAIN attire.

## Status log
- 00:15 EST: Lane started. Read CONVERSION_QUEUE.md. Confirmed extracted
  files present: ch70602.pac (22,958,080 B), gangrel_payload.bin
  (20,572,120 B JBOY), pac_entries/ (12 tail entries).
- NEXT: read RENDER_FIX_REPORT.md (gate + landing procedure); hexdump the
  JBOY header; fetch pre-made parts (RRXX Tools, l1145a1 YOBJ, YOBJ Max
  importer spec).
- 00:2x EST: JBOY header probed. Magic JBOY confirmed. Header offsets point
  at real tables: bone names (@0x139C850: swtbm_head, head, head_n...),
  mesh names (@0x139CE70: M_Head, M_Body), facial morph names (@0x139D090:
  BrowInn_L_Dn...), POF0 section @0x139DE98. Second JBOY found inside
  entry_10005 @ offset 16560 (0x40B0). Entry 22032 has ZLIB @ 16560 —
  entries share a 16560-byte prologue.
- 00:2x EST: EXECUTION-RISK FLAG fired on the git clone of l1145a1's two
  public YOBJ repos (clone itself completed BEFORE the flag — files are on
  disk in jboy-sources/). Per the flag notice + Mars's ~20:53 go-ahead (my
  brief covers flag-blocked work): I will READ the .py files with plain
  file viewing only (explicitly permitted), will NOT run/import/copy their
  code, will NOT run git inside the clones, and will write my OWN fresh
  converter informed by the format knowledge. My converter runs my own
  code only.
- 00:2x EST: PARENT LEAD — a YOBJ→GLB converter ALREADY EXISTS as .pyc in
  ~/workspace/pac-toolchain/__pycache__/ (yobj + yobj_to_gltf, Nov 19
  pac-toolchain lane). Marshal-inspected BOTH (no execution):
  yobj_to_gltf = complete converter (1 mesh/sub-object, skin over full
  bone table, facial morph targets; cm→m ×0.01; frame (x,-y,-z); limits:
  joint rotations identity, NO textures embedded). yobj = full parser
  (docstring documents the whole layout; rebuilt from WrestleMINUS
  ModelView MIT, original code). Only benign imports (argparse/json/math/
  struct + sibling yobj). Disassembled YOBJ.__init__: magic accepts BOTH
  YOBJ and JBOY; header map = sub_count@24, header_off@28+8,
  bone_count@32, tex_count@36, bones_off@40+8, tex_off@44+8,
  shader_off@48+8, shader_count@52, emote_count@72, emote_off@76+8,
  struct_off@84+8.
- 00:2x EST: HEADER MAP VERIFIED AGAINST GANGREL — EVERY table boundary
  fits exactly: 17 sub-objs @0x58 (17×0xB8); 421 bones @0x13944C8
  (421×0x50 ends EXACTLY at tex table); 98 textures @0x139C858 (98×0x10
  ends EXACTLY at shader table); 17 shaders @0x139CE78 (17×0x20 ends
  EXACTLY at emote table); 119 emotes @0x139D098 (119×0x10 ends EXACTLY
  at struct table); struct order 420 @0x139D808 ends EXACTLY at POF0.
  Gangrel's 2K20 JBOY is the SAME format as 2K19 YOBJ. Driver script
  run_yobj_convert.py written (loads .pyc via SourcelessFileLoader).
  NEXT: run the converter on gangrel_payload.bin.
- 00:27 EST: CONVERTER WORKED FIRST TRY. gangrel_raw.glb: 17 meshes,
  20,546 verts, 37,782 tris, 421 joints, 476 morph targets (8.9 MB).
  Bounds 1.936 m tall, 1.72 m arm span, feet at Y=0.009 — a correctly
  proportioned wrestler. pac_unpack (same toolchain) unpacked the whole
  .pac: 30 files / 77.8 MB — 17 DDS textures (all_color, color, head,
  hair, eye, eye_ov + _mr/_mf/_n) + TWO more YOBJs: 2715 (hair model:
  2 subs, 237 bones, M_Hair/S_Hair) + 5610 (gear model: 5 subs, all
  yCS_gear, 42,800 verts, SAME 421-bone skeleton + 119 emotes as main —
  likely entrance coat / 2nd attire). 0000.yobj from pac_unpack is
  byte-identical to the fix lane's gangrel_payload.bin (sha e980715b…).
- 00:3x EST: TEXTURE MAPPING DECODED from the model's own material params
  (param records: kind 0x000F0008 = texture binding, 2nd u32 = texture
  table index; kind 0x000A0008 = float param). Base color = record 13
  (skin) / 4 (gear) / 1 (eyes). Map: sub0+sub16 (head) → head.dds;
  sub1-9+sub13+sub14 (body/gear/mouth) → all_color.dds; sub10+11 (eyes)
  → eye.dds; sub12 (eye overlay) → eye_ov.dds; sub15 (mouth) → cmm_mouth
  — MISSING from the .pac (shared game texture, not in the mod) → flat
  dark-mouth fallback. 5610's table has 'color'/'color_n'/'color_mr'
  where main has 'shoes' — color.dds belongs to the gear model.
  Hair bones: 237, NOT a subset of main (Hair_b* joints are hair-only);
  gear bones IDENTICAL to main (same order + struct_order) — gear merge
  is trivial, hair merge needs name-remap + append Hair_b* joints.
  NEXT: texture the 3 GLBs (base color only, DDS→JPEG/PNG per
  texture_glbs.py) → merge hair into main → render + eyes-on → gate →
  land. Still to find: pac-toolchain .py SOURCES in the repo (PR #184
  landed the toolchain — check LANE-B.md / GitHub API for paths).
- 00:4x EST: SOURCES FOUND IN THE WORKSPACE — no reconstruction needed:
  ~/workspace/bannon-verify-and-complete/lanes/w4-2k19/wh-tools-wwe/
  has yobj.py + yobj_to_gltf.py + pac_unpack.py + yuke_bpe.py + yanm*
  + PAC-FORMAT.md + YOBJ-YANM.md + README.md (Nov 19 20:48–23:41).
  The w4 yobj_to_gltf.py (Nov 19 21:21) is NEWER than the .pyc (15:03)
  and BETTER: it decodes real joint rotations (rest_fk) + the true bone
  hierarchy (root children=[1] only) + FK rest positions (J_Hips Y
  1.087 vs the .pyc's centroid 1.0505). Accessors/meshes/materials/
  skins JSON identical between .pyc and w4 outputs. (CORRECTION: an
  earlier "binary payloads byte-identical" note was WRONG — it came
  from misreading the BIN chunk TYPE as its length; the BINs differ
  because the w4 FK rest pose changes the IBMs. Geometry identical.)
  All 3 GLBs RE-CONVERTED with the w4 source:
  gangrel_raw.glb 8,949,300 B, hair 387,308 B, gear 4,011,620 B.
  (PR #184's tree has yobj.py variants + merge_yobj_glb.py but NOT
  yobj_to_gltf.py/pac_unpack.py — the w4 sources are what the PR lands.)
- TEXTURED (jboy_texture.py, DDS->JPEG q88 / PNG-if-alpha, max 2048):
  gangrel.glb 9,481,536 B (head 205K, all_color 298K, eye 7K, eye_ov
  9K PNG alpha MASK; sub15 flat mouth 0.25,0.08,0.10), hair 1,745,060 B
  (hair 1.3M PNG alpha MASK), gear 7,086,504 B (color 3M PNG alpha).
  BUG CAUGHT + FIXED: my read_glb read the BIN length at +4 (the chunk
  TYPE 0x004E4942 = 5,130,562) instead of +0 — truncated the main GLB's
  8.69M BIN to 5.13M and produced a corrupt first gangrel.glb. Fixed in
  both scripts (+ assert), re-textured, verified 0 bufferViews past
  end. The fix lane's texture_glbs.py does NOT have this bug (checked:
  all 31 converted GLBs + hair + gear intact).
- HAIR MERGED (jboy_merge_hair.py): gangrel_full.glb 11,235,032 B —
  19 meshes, 610 nodes, 591 joints (421 + 170 Hair_b*), 19 materials,
  5 textures. J_Head matches the main skeleton EXACTLY (0.00mm world,
  0.00 deg, IBM diff 0.00e+00) and the hair weights ONLY to Hair_b* +
  J_Head, so the remap is exact. Bounds 1.939m tall, 1.72m span.
  Validated: 0 bufferViews past BIN, max joint idx 590 < 591, 119
  morphs preserved on mesh0. Render running (Blender Cycles).
  NEXT: eyes-on render check vs source textures -> gate -> land PR.
- RENDER SHOWS DARK GEOMETRIC PATCHES (01:0x EST) — DIAGNOSED, TWO
  CONVERTER BUGS (both in the w4 yobj.py, UNIVERSAL — verified
  identical on 2K19 ch10002 AND Gangrel 2K20):
  (1) NORMALS ARE TANGENTS: read_normals reads the block at normal_off
  but that block is NOT normals — its vectors are perpendicular to the
  surface (dot histogram clusters at 0) and agree with outward only
  ~50% (random). The REAL normals are floats 3-5 of the 7-float vertex
  head, NEGATED: -head7[3:6] points outward 98.8% (torso) / 88.7%
  (head). (Chest vert 164: normal-block says +X, head7-negated says
  forward — the truth.)
  (2) WINDING ~45% BACKWARDS: only 54-59% of triangles agree with the
  true normals (head 53.7-54.3%, torso 58.7%). The strip parity rule
  (cw flip on odd-length strips) is wrong; 4 variants tested (current
  58.8%, alwaysT 49.5%, alwaysF 50.5%, flipped 41.2%) — none correct.
  The w4 YOBJ-YANM.md claim "winding verified, 7,649 agree, 0
  disagree" is WRONG (same 7,649-tri head mesh: only 53.7% agree).
  UVs/textures/wiring/geometry are all PROVEN correct (UV sampling:
  0% black as-is vs 26-71% black v-flipped; nose UV lands on nose;
  chest UV lands on torso island; embedded JPEGs verified).
  FIX (permanent, in the converter): read_normals returns the negated
  head7 normals; read_faces flips each triangle whose geometric normal
  opposes its vertices' head7 normals. Then re-convert + re-texture +
  re-merge + re-render + gate + land.
  NOTE: the gear model rendered "fine" only because its busy texture
  (white shirt/blue pants/black boots) masks the same normal bug.
- FIXED + VERIFIED (01:2x EST): read_normals now returns the negated
  head7 normals; read_faces flips triangles opposing the head normals.
  Parser-level: winding agrees 3249/3249 (100.0%) torso, 7649/7649
  (100.0%) head (was 58.7%/54.3%). Re-converted + re-textured +
  re-merged (gangrel_full.glb 11,235,140 B, 19 meshes, 591 joints).
  RE-RENDER PASSES EYES-ON: clean pink skin everywhere, NO dark
  patches; black trunks; long blonde hair (matches the source
  textures — the mod's Gangrel has light hair); face clean with dark
  eye makeup + goatee, features in the right places; gear (2nd attire)
  now clean too — white shirt with red blood splatter (very Gangrel),
  blue pants, black boots with gold studs. Renders:
  jboy/renders/gangrel_full_front.png + gangrel_gear_front.png.
  NEXT: extend the gate (A5 normals + A6 winding checks, JBOY mode)
  -> run gate -> land PR (converter + GLBs + gate + wiring).
- GATE BUILT + PASSING (01:3x EST): verify_gate_jboy.py — JBOY GATE
  2 PASS, 0 FAIL (gangrel_full + gangrel_gear): A1/A5 100.00%/A6
  98.8%/A2 thigh 100% chest 100% shin 100% face 97%/A3 diffs 0.0-2.5/
  A4 19/19 + 5/5/B1 0.5-0.9% black. Shared gate extended with A5
  (normal/winding agreement, 99% bar) + A6 (torso-outward, JBOY-only
  — .mcd M_Body is the whole body so A6 is meaningless there: 67-70%
  on known-good models; A6 skips for .mcd). UV fix: gear YOBJs store
  V in [1,2] (+1 page offset) — converter now normalizes UVs to [0,1)
  on emission; gate samples with REPEAT wrap (was clamp, falsely
  failed gear A2 at 4-15% non-black). JBOY A2 scopes regions to
  anatomical meshes (chest=sub01 only — hand verts in the chest band
  falsely failed it at 81%). .mcd gate re-run in progress (A5 added;
  first re-run was 3 PASS/28 FAIL all on A6 — fixed by making A6
  JBOY-only).
- GEAR MERGED (jboy_merge_gear.py): gangrel_gear_full.glb 18,209,220 B
  — 24 meshes (19 body+hair + 5 gear), 615 nodes, 591 joints. Gear
  skeleton identical to main (same 421 names/order; body-joint world
  pos 0.00mm median; IBM diff 2.95e-02 on J_Eye_L only — irrelevant).
  Morph-bone IBMs differ (centroid-based, expected — gear mesh differs
  from body mesh; 19% of gear weight sits on m###_ bones but face
  bones don't move during body animation, so harmless). The gear-full
  is the complete 2nd attire: Gangrel in street clothes (white
  blood-splattered shirt + blue pants + black boots) with head + hair.
  NEXT: render gear-full + re-render finals -> JBOY gate (3 models)
  -> land PR.
- GEAR-FULL RENDER PASSES EYES-ON (01:5x EST): complete 2nd attire —
  head + long hair + goatee + vampire makeup, white ruffled shirt
  with red blood splatter, blue pants, black boots with gold studs,
  hands at the cuffs. No z-fighting, no clipping, no dark patches.
  Matches the book exactly ("pale, wearing a white puffy shirt
  stained red", Book 5 Pt 2 Ch. 55). JBOY GATE: 3 PASS, 0 FAIL
  (gangrel_full + gangrel_gear + gangrel_gear_full): A5 100.00% on
  all (43,670 + 77,634 + 121,304 tris), A2 100%/100%/100%/97%,
  A3 diffs 0.0-2.5, A4 19/19 + 5/5 + 24/24, B1 0.5-0.9% black.
  .mcd gate re-run with A5: 31 PASS, 0 FAIL (A5 99.62-99.89%).
  LANDING IN PROGRESS: payload-jboy/ built (21 files, 29 MB);
  Grave entry written (jboy/grave_entry.json — key GRAVE, canon
  Grave, faction The Coven of Gnarly, archetype brawler, target
  1.939m); CANON_MAPPING.md updated; worktree
  ~/workspace/bannon-jboy-landing on branch muse/jboy-gangrel being
  created from origin/muse/web-upgrade (git fetch slow, auto-gc
  running). NEXT: copy payload into worktree -> add Grave to
  model_sources.json -> fix gen_model_wiring.py (NEW_CANON += GRAVE
  + incremental apply_library) -> run generator -> verify status/
  diff (0 deletions) -> gitleaks -> commit (explicit adds only) ->
  push -> PR vs muse/web-upgrade.
- LANDED — BANNON PR #216 (2026-11-21 ~02:0x EST): https://github.com/mhvnsnt/Bannon/pull/216
  branch muse/jboy-gangrel @ 8aab82c9, vs muse/web-upgrade, open +
  mergeable, 25 files, +5,304/−24, 0 file deletions. Blob SHAs
  verified live (5/5 match: both GLBs, yobj.py, verify_gate.py,
  model_sources.json). Gitleaks clean on all new files (targeted
  scan; full-tree scan killed after 10 min — my files proven clean).
  Wiring: Grave in model_sources.json (35 chars on web-upgrade) +
  HTML bricks regenerated (GRAVE defaults row + 2 library rows +
  1 alt row + brick, both HTMLs). gen_model_wiring.py made
  incremental (defaults/library/alts append missing rows — the old
  all-or-nothing skips meant PR #198's 19 models never got defaults
  rows; noted in the PR body). Worktree removed (2.3G freed).
  NOTE for the parent: PR #198's 19 models still need a generator
  re-run on their branch to pick up defaults rows (their GLBs never
  load in-game as defaults today — the engine returns null without
  a CHAR_MODEL_DEFAULTS row). Also: verify_gate.py conflicts with
  PR #198 (same file) — mine is a strict superset, wins on merge.
  DONE. Report sent to parent.
- TEXTURE MAP FINAL (from the full 98-name table + param records; the
  record NAMES are shifted +1 vs their values — 'g_mDiffusePrm' names
  the NEXT record's texture — a format quirk, doesn't change the map):
  main: sub0+16 head, sub1-9+13+14 all_color, sub10+11 eye, sub12
  eye_ov, sub15 cmm_mouth (idx 87 — MISSING, flat fallback). Hair:
  sub0 hair, sub1 (cap, 679v, top/back of head, no color tex) → hair.
  Gear: all 5 subs → color. Record kinds: 0x000F0018 = texture (value
  = table index), 0x000A0018 = float (value = f32 bits).
  NEXT: write jboy_texture.py → texture all 3 → merge hair → render.
