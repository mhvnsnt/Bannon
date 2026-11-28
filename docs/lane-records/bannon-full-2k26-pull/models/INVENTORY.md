# Lane (b) MODELS — verified inventory (2026-11-22, updated ~10:20 EST)

## The "166 .mcd" claim is WRONG
- fg-04 has 166 files — but they are the LAUNCHER LAYER (exe + DenuvOwO +
  coldclient + DLLs), ZERO .mcd files. The "166 .mcd in hand" claim is a
  conflation with fg-04's file count. Do not repeat it.

## Verified on-disk stock .mcd set (local == VM, byte-identical sets)
- Local: `~/workspace/bannon-2k26-models/mcd-pull/all/` — 157 files.
- VM: `/data/2k/extracted/2k26-subsets/` — 216 files = the same 157 +
  59 Props (weapons, bannon-weapons-physics territory).
- Relative-path diff local-vs-VM: IDENTICAL (157/157).
- By CAK: bakedfile01 = 58 (36 Arena + 22 Characters), bakedfile03 = 99
  (3 Arena + 96 Characters).
- Dedup by path (bf01/bf03 copies of the same slot): 100 unique character
  slots + 37 unique arena slots = 137 unique .mcd paths.
- 59 Props .mcds on VM (38 bf01 + 21 bf03) = the weapons set; local copy
  in bannon-weapons-physics/weapons/scratch (59). NOT this lane's scope.
- Mod .mcds elsewhere on disk (joemashups waves, batch-a, etc.): 186 files
  across ~20 workdirs — already converted by the wave lanes, NOT stock.
- Total local .mcd files (all sources): 343.

## Characters in the stock set (57 slugs, from the 100 unique char slots)
- 10 wrestlers: Cody Rhodes 1025, CM Punk 312, Jey Uso 333, Roman Reigns
  368, Alexa Bliss 620, Nia Jax 629, Liv Morgan 734, Bianca Belair 753,
  Iyo Sky 814, Rhea Ripley 816.
- 5 announcers: Michael Cole 554, Corey Graves 555, Mike Rome 684,
  Wade Barrett 1454, Booker T 1455.
- 41 referees: 255 series (00/10/10-ECW/20/30/40/50/60/70/80/90),
  259 series (2_00/10/20/30/40/50/80/90), 260 Referee_F_10,
  named refs 649–671 (Victoria DEricco, Shawn Bennett, Jason Ayers,
  Ryan Tran, Dan Engler, Dallas Irvin, Derek Sanders, Joey Gonzales,
  Felix Fernandez, Gary Wilson, Chip Danning, Jeremy Marcus,
  Chad Patton, Danilo Anfibio, Aja Smith, Eddie Orengo, Jessika Carr,
  Charles Robinson, Rod Zapata, John Cone, Adrian Butler).
- 1 ring staff: Ring Bell Staff 273.
- Arena: 37 unique .mcd paths (barricades, lighting, curtains, fences,
  floors, headers, LED aprons/posts, titantron, walls, ring parts,
  stadium pieces, moving lights). Arena GLBs already in repo
  (assets/models/2k26/arena/, 39 files) — lane (e) territory.

## Conversion status (repo, muse/web-upgrade @ 4f7b0cd9)
- ALL 157 .mcds already converted: 119 GLBs (80 characters + 39 arena)
  in assets/models/2k26/. Re-converted 2026-11-21 with the FIXED
  converter (PR #198 provenance in repo index.json: raw V, no flip;
  gate 119/119 PASS A1+A3+A4 + A2' numeric UV proof).
- Converter verified at head: tools/mcd2glb/mcd2glb.py uses ZYX Euler
  (R = Rz*Ry*Rx, proven by FK vs mesh); mcd.py has the 3-variant BONE
  detection + BLENDINDICES skin path + OOM cap. Lane (a) owns fixes.
- Repo GLBs are byte-DIFFERENT from the Nov 20 payload GLBs (0/80 match)
  — same geometry, re-converted (e.g. Cody 2,925,144 B repo vs 2,925,172 B
  payload; 0 images, 0 textures, 1 white material, 189 nodes both).
- ALL 119 repo GLBs are UNTEXTURED (single white 2k26_default material).
  Repo index.json provenance states this explicitly: "no .DDS colour
  textures were ever pulled for these 2K26 models".

## Wiring status (repo @ ff2adb6a, post-#320)
- model_sources.json: 218 characters. ALL 57 2K26 slugs WIRED (PR #320,
  merged 2026-11-22T11:25:07Z as ff2adb6a — the 47 officials/announcers
  appended structurally; 0 existing lines changed).
- Engine HTML library 465 pairs, defaults 232, alts 64 (unchanged).
- No alt rows needed for the 47: each has exactly 1 GLB.

## Textures — PULLED + WRAPPED + TEXTURED (2026-11-22 ~07:35–08:35 EST)
- Texture pull (VM, tmux texmodels, 11:34–12:07 UTC): bf01 1314/1314
  files verified, bf03 346/346 verified (the bf03 phase-6 count "failure"
  was 14 pre-existing .dds + 45 pre-existing .jmtl from other lanes;
  0 missing from my selection). Both CAKs deleted after. All 1,660 files
  downloaded to models/tex/ (1.2 GB; sizes verified vs catalogs, 0 bad).
- KEY FINDING: the CAK's `name` field ends .dds while `nativeName` ends
  .tex — ALL 12,986 .tex entries. The planner matches `name`, so
  selections MUST use the .dds names; extracts land as raw-BC .dds files.
- .tex = headerless raw BC blocks (mip 0 first, full chain). Wrapped by
  wrap_tex.py (DX10 header, mip 0 only) using a size->(format,dims) table
  derived from EXACT chain sums + name disambiguation for the two
  ambiguous sizes (_color->BC1, _nrm->BC7). 23 classes validated by
  decode + EYE-CHECK (validation/contact-sheet.png): 4 needed correction
  (87400 BC1 512x256, 174800 BC7 512x256, 349544 BC1 1024x512,
  1398120 BC1 2048x1024 — proven by coherent decodes: Punk's Chicago-flag
  shoes, Cody's brown suit shoes, Booker T's jacket). 632 wrapped,
  171 skipped (masks/flow/rai/flush/emissive).
- SHARED referee textures FOUND (2026-11-22 ~08:20): the 21 named refs
  ship NO outfit textures — their tops/bottoms/shoes live in
  Characters/_Shared/Textures/ (ref_m_*/ref_f_*, brand shirts:
  raw/raw2025/smackdown/nxt/nxtu) + ula_color (Jey/Roman's ula fala).
  Default = Raw 2025 shirt. Pulled in a second bf01 pull (307 files:
  29 _Shared .tex + 72 named-ref .mtls + 14 female-ref .mcds/textures).
- Texturing: texture_stock.py (stock adaptation of the repo wave-3g
  texture_glbs.py: full slug/attire paths, character-dir + cross-CAK +
  _Shared fallbacks, HAIR_COLOR for all 57, named-ref overrides,
  body->npc / u_acce-flat-black / socks-flat-black for refs). First run:
  80/80 OK, 548 textured meshes, 113 grey (all refs + Punk kneepad-chain
  + Iyo jacket — all fixed by the alias/override/_Shared changes above;
  re-run pending the _Shared pull). Second run (after the _Shared pull):
  80/80 OK, 0 grey, 637 textured + 384 flat (all intentional).
- BC1/BC3/BC7 MISWRAP — FOUND + FIXED (2026-11-22 ~10:00 EST, the gate
  caught it): several raw sizes collide across BC1/BC3/BC7 (BC3+BC7 share
  16 B/block chain sums exactly; a BC1 chain + trailer lands on the same
  size). wrap_tex.py mapped those sizes to BC7 unconditionally — right
  for _nrm, WRONG for 12 _color files. Pillow decodes real BC7 fine but
  mislabeled BC1/BC3 blocks as BLACK, so run 2 embedded black textures
  (all 13 Punk GLBs got a black body; Cody/Punk/Nia black eyes; black
  jackets/shoes/npc/socks). PROOF: Punk body_color is BC1 4096x4096
  (decode shows his full tattoo set); eye/npc/jacket/shoes/socks are BC3
  at the BC7 dims (clean eye, coherent jacket — validation/bc3fix-*).
  FIXED by rewrap_bc.py (header-only rewrite, 12/12 verified coherent)
  + NAME_OVERRIDES in wrap_tex.py for future wraps. Full blackness sweep
  after the fix: 364 BC1 + 50 BC7 _color files — only 2 black, both
  genuinely black content (Roman's black l_a_acce, Graves' black socks;
  uniform, no stripe signature, unambiguous size classes). Run 3 of
  texture_stock.py re-embeds with the corrected decodes.
- Gate run 1 (2026-11-22 ~09:15 EST, on run-2 GLBs): 60 PASS / 20 FAIL —
  ALL 20 diagnosed, none a model defect: (a) 13x Punk A2 (black body
  texture from the miswrap — fixed by the rewrap); (b) 5x A7 "no body
  mesh" on attire-only partials (Liv/Nia x2/Aja/Victoria — gate N/A rule
  added: pass iff all present meshes skinned); (c) Bianca A2 (tights
  texture 0.2% skin — whole-texture N/A rule added, 25% line, measured
  gap 0.2% vs 44.9% Punk / 92.2% Cody); (d) Rhea A3 tights diff 5.7
  (correct texture, JPEG-q88 noise on fine detail — threshold 5.0->8.0,
  distribution median 1.3 / max 5.7 over 127 matches; wrong textures
  diff 30+). Gate re-run pending run 3.
- Gate run 2 (2026-11-22 ~10:45 EST, on run-3 GLBs): 67 PASS / 13 FAIL —
  all 13 Punk, all A3 body diff 48.6. ROOT CAUSE (not a model defect):
  Punk's 4096x4096 body_color is ~50% transparent padding (unused atlas
  space). The texture batch resizes RGBA (Pillow premultiplies alpha, so
  padding doesn't drag colors down) then converts to RGB; the gate
  converted to RGB FIRST (keeping black padding) then resized — embedded
  mean 130.5 vs source mean 66.0, exactly 2x. FIXED in gate_stock.py:
  resize BEFORE converting to RGB (mirrors the batch path). Verified:
  Punk body diff 48.6 -> 0.00. NOTE for the coordinator: the REPO gate
  (tools/mcd2glb/verify_gate.py) has the same latent order bug — any
  future 4096x4096 body texture with transparent padding will false-fail
  A3 there too; lane (a) owns the repo gate fix. Gate run 3 pending.
- Repo index.json has 2 STALE entries: cody_rhodes/default_attire
  (index bytes 2925172/md5 e6cb17d1 vs repo blob 2925144, sha 77873350)
  and cm_punk/default_attire (3693452 vs 3693440, sha 85790d9f). The
  DOWNLOADS match the repo blobs exactly (git blob SHA verified) — the
  index values are stale, not the downloads. Fix the index when landing
  the textured GLBs.

## NEW FINDING — 14 more referee .mcds in bf01 (NOT in the 157)
- bf01 holds 14 female-referee .mcds never pulled: 260_Referee_F_00/20/
  30/40/50/60/70/80/90 (9) + 261_Referee_F_2_00/10/20/30/40 (5), 1 .mcd
  each + their textures. STAGED in the second bf01 pull (models/tex/ +
  VM subsets) but NOT converted/wired/textured — FLAGGED for the
  coordinator to scope as a follow-up (clean ~1h job: convert + wire +
  texture + render + land, same pipeline).
- NOTE: the 157 "in hand" count stands for what was pulled; the TRUE
  bf01/bf03 stock set is 157 + 14 = 171 .mcds (plus the 59 Props).
- COVERAGE PROOF (2026-11-22 ~09:30 EST, both CAK catalogs): 116 unique
  character .mcd paths in bf01+bf03; 100 referenced by the repo index;
  the 16 unreferenced are ALL BaseModel.mcd files — the 14 female refs
  above + Aja Smith's + Victoria Dericco's own BaseModels (their GLBs
  use the shared female-ref base instead; F_10's BaseModel IS referenced
  by referee_f_10/base). So the conversion gap is exactly the 14 female
  refs + 2 redundant BaseModels. (mcd-coverage-analysis.json.)

## PERSONA .mcds — lane (i) scope, none unconverted here
- Coordinator scope note 2026-11-22 ~09:26: the 40 persona groups /
  102 charIds (PR #234) are lane (i)'s. Cross-checked all 102 charIds
  against both CAK catalogs: the ONLY persona .mcds in bf01+bf03 are
  CM Punk 312 (9 files) + Booker T Announcer 1455 (2 files) — all
  already converted/wired/textured by lane (b) as base stock. The other
  100 persona charIds have NO .mcd in bf01/bf03. Full note in
  PERSONA_MCDS_FOUND.md (paths + charIds for lane (i)).

## bf52 texture subset (VM, coordinator note 2026-11-22 ~11:53 EST)
- /data/2k/extracted/2k26-subsets/bakedfile52/ — 364 files, 971 MB,
  ZERO .mcds (textures only, Nov 20 pull from the sparse GameDrive
  bf52): Gunther (911) head + default-attire textures, Yokozuna (966)
  attire textures, props (Hole in Ring Mat, Gunther jacket, Angel Garza
  pants, Hogan WM5 shirt), global eye cubemap. USE THESE if converting
  Gunther/Yokozuna from pre-extracted finds (or any model needing those
  prop textures) — do not re-pull. bf52 was NEVER extracted as a CAK
  from fg-01 (still blocked behind bf51); what exists is the sparse 13%
  GameDrive copy (281M on disk of 2.1G apparent) + TOC catalog + this
  subset. bf52 stays BLOCKED for .mcd purposes. Neither Gunther nor
  Yokozuna is in the current pre-extracted finds — reference only.

## Quality-ordering check (Mars's ~06:54 rule — no wiring change needed)
- Attires sort by model quality, best first. Checked all multi-attire
  slugs: the four women's bf01 defaults ARE the highest-tris full models
  (bf03 variants are attire-only/headless, fewer tris). The men's
  alternate attires with MORE tris (Cody's suit, Punk's Bad Blood, Nia's
  QoTR) differ by ATTIRE geometry (jacket/crown), not model quality —
  changing defaults to them would be wrong. No action taken; noted for
  the coordinator.

## Renders
- Idle lane (~/workspace/bannon-idle-rig-fix/) has idle_pose.json (real
  2K26 clip frame — entrance 8407 body, frame 1355/1361; NO true idle
  clip exists) + tools/render_idle.py + V1–V9 validate_retarget.py.
- V1–V11 = the idle/auto-rig gates; V10/V11 live in the auto-rig docs
  (V6 median gate is called "auto-rig V11 absolute").
- Repo gate: tools/mcd2glb/verify_gate.py (A0–A8 + B1 render check).
- Nov 20 lane renders (cm_punk/cody/iyo front, untextured) exist in
  bannon-2k26-models/renders/ — superseded by textured re-renders.

## Files
- vm-mcd-list.txt — full VM .mcd list (216).
- vm-char-arena.txt / local-char-arena.txt — the identical 157 sets.
- repo-2k26-tree.tsv — repo assets/models/2k26/ tree (481 blobs, 444 GLBs).
- bakedfile03-catalog.json.gz — bf03 catalog (7,800 entries).
