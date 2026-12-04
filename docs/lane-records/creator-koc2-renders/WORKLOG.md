# KoC2 creator renders — WORKLOG

Workdir: `~/workspace/creator-koc2-renders/`. Parent task: renders + headshots
for all 209 creator wrestlers (moveset-creator-v2). This lane does the KoC2
half (155 wrestlers with a koc2 id); the VPW2 lane (child e5097af7) does the
98 VPW2 wrestlers (textured); overlap (44) gets VPW2 textured, KoC2-only
(111) gets KoC2.

## Driver derivation (done 2026-11-21, from the ELF — not guessed)

ELF: `elf/SLPM_656.02` (3,048,408 B, downloaded from western-heart
muse/koc2-raw raw/king-of-colosseum-2/jp/iso/). Disassembled with kactusken's
mipsdis.py. Appearance struct = rosterdb c0 (0x6e bytes); offsets below are
c0-relative (rosterdb.py APPEAR table: face H+0x06, stance B+0x00, body_type
B+0x01, body_size B+0x02, special_gear B+0x03, entrance_face H+0x4c,
entrance_gear H+0x52, belt B+0x68).

Driver 0x10d9C0, match path ($v1==0 → match face u16+6; $v1!=0 → entrance
face u16+0x4c). Verified against Nakamura (face 179, body_type 0,
body_size 2, special_gear 0, entrance_gear 1): reproduces face 2149 and
body 5568 exactly, and both files downloaded from the repo parse with the
exact sizes/section counts in the koc2-model WORKLOG.

- FACE index = face_id*12 + F_bt(body_type) + F_sg(special_gear) + F_bs(body_size)
  - F_bt = 6 if body_type in {4,12} else 0  (helper 0x106c40)
  - F_sg = 3 if special_gear in {3,6} else 0  (helper 0x106c88; always 0 on
    default variants — no default has special_gear 3 or 6)
  - F_bs = 0 if body_size==0; 1 if 1..3; 2 if 4; 0 if >4  (helper 0x106c60)
  - combine helper 0x106ca8: face_id*12 + sum.
  - NOTE: the koc2-model WORKLOG's "179*12 + 2*F2(0) + F3(2)" omits the F_bt
    term (0 for Nakamura) — the disassembly above is authoritative.
- BODY index = 2*(5*body_type + 65*special_gear + body_size) + 5564
  (helpers 0x106d78 + 0x106d98; 0x15bc = 5564; body loader 0x106dc0 calls
  with (a0=body_type, a1=special_gear, a2=body_size)).
  The body loader ALSO loads file index+1 (128-byte companion file — not
  needed for the mesh).
- COSTUME index (only when entrance_gear >= 3) =
  2*(5*body_type + 65*(entrance_gear-3) + body_size) + 7254
  (helper 0x106e68 + 0x106d78; 0x1c56 = 7254; costume loader 0x106e98).
  36/155 default variants have entrance_gear >= 3 → costume file.
  entrance_gear == 2 occurs NEVER on default variants → the driver's $s5
  branches (face a3=1 / body a2=1) never fire here.
- The $s3 body_type remap table (0x3a6620) applies only on the $v1!=0
  (entrance) path — NOT used for match renders.
- face != entrance_face on 6 wrestlers (rosterdb ids 71, 83, 84, 86, 105,
  106) — match face (u16+6) is used.
- Accessories (14 slots, loader 0x106fb8) NOT included — same known gap as
  the Nakamura lane (attachment transform not RE'd; small items).
- NO textures — same known gap (UVs in the GLB; WRES-TEXTURE not
  extracted). KoC2 renders are flat gray unless a texture lane lands.

## Pipeline (per wrestler, default variant = type 1)
1. compute_indices.py → manifest.json (face/body/costume file indices).
2. download_mdl.py → mdl/fileNNNNN.bin from raw.githubusercontent.com
   (western-heart muse/koc2-raw raw/king-of-colosseum-2/jp/kc2fire001/).
3. assemble_all.py (generalized assemble_nakamura.py: body + face at neck
   joint + costume if any) → .obj; build_glb_blender.py → .glb.
   NECK JOINT: s39 for Nakamura's body — must find per-body (see below).
4. render_all_blender.py → renders/<roster-id>.jpg (300x400 full-body) +
   renders/<roster-id>-head.jpg (head-and-shoulders close-up).
5. Parent wires renders into the creator + verifies + PRs.

## Neck-joint rule (RESOLVED 2026-11-21 — verified on all 50 bodies)
Center-chain walk: pelvis s1 -> spine s11 -> chest s12 -> neck s39.
All 50 bodies share the exact section-role pattern and parent chain, so the
Nakamura BODY_NAMES map generalizes as-is. The earlier |x| differences are
just body-width variation (sumo vs slim).

## Progress 2026-11-21 (renders lane)

- `compute_indices.py` RUN: 155 wrestlers, 155 distinct face files, 50 distinct
  body files, 36 with costume (33 distinct). 2 name "mismatches" are both
  romanization artifacts, not wrong mappings: Taiyo Kea = Kea Taiyo (name
  order); Tatsuhito Takaiwa = rosterdb "Ryuji Takaiwa" (same kanji 高岩竜一,
  kactusken read 竜一 as Ryuji — the real wrestler is Tatsuhito Takaiwa).
- `download_mdl.py` RUN: 238/238 .mdl files downloaded from western-heart
  muse/koc2-raw and parsed OK (13.7 MB total).
- COSTUME VERIFIED: costume meshes are already in body space (Taue: costume
  pelvis/neck vec2 match body s1/s39 exactly). Costume = torso+arms top only
  (no legs, no head). All odd-section files (8/11/14/41) are costumes, not
  faces. Costume sections bone-match to body joints by vec2 position.
- FACE SCALE: per-wrestler s = 0.1521*B/F (B = body height neck->feet,
  F = face local y-range) — reproduces the Nakamura fit (0.65, head 13.2%).
  Observed range 0.394 (Kaiser, 6.12-unit face — big mask/hair) to 0.730;
  head_frac 0.124–0.140 across all 155.
- `assemble_all.py` RUN: 155 OBJs in obj/ (93.7 MB total).
- RENDER PIPELINE (build_pose_render.py): build rigged GLB (55 bones) ->
  pose arms down (shoulders -/+80 deg about Y through the joint, elbows
  -15 deg about X) -> render 600x800 full-body + 600x600 headshot PNG ->
  clear pose -> export GLB (rest pose). Background (58,60,72) sampled from
  the existing 12 portraits. Blender sensor_fit MUST be set explicitly
  (AUTO gave ~56% frame fill instead of 88% on portrait renders).
- NAKAMURA VERIFIED BY EYE: full-body arms-down, model fills ~88% of frame,
  head well-proportioned, face attached correctly; headshot is a clean
  head-and-shoulders. The neck "gap" in the headshot is shadow, not a hole
  (face neck cross-section sits inside the wider body neck stub — measured).
  Posed H=1.88m exactly (his real height). GLB 292KB, 55 bones.
- TEST BATCH (4 wrestlers) eye-verified:
  - Taue: puffy entrance jacket bulks the torso oddly.
  - Liger: winged cape + mask read well, but it's entrance gear.
  - Kobashi: HOODED ROBE covers his whole head — face invisible. DECISIVE.
  - Kaiser: head TOO SMALL — face scale 0.394, wrong (see face-scale fix).
- COSTUME DECISION (from the test renders): renders are the MATCH look —
  body + face, NO costume. entrance_gear is entrance-only attire; the
  costume hides the wrestler (Kobashi's hood) or bulks the torso (Taue's
  jacket). Liger keeps his mask (it's his face file). Costume files stay
  in mdl/ for a later entrance-attire pass. build_pose_render.py updated.
- FACE-SCALE FIX: F (face local height) now measured over verts with
  y <= 0.6 only — verts below the neck line are hair/beard/cape pieces
  hanging off the head (Kaiser's s18 back piece: y to +2.80, z to +2.53).
  7 faces affected (el-samurai, tenzan, liger, kaiser, kashin, adamo,
  predator); new scale range 0.555–0.730 (was 0.394–0.730). Nakamura
  unchanged (3.64). assemble_all.py's OBJs are stale (old F + costumes) —
  the Blender script parses .mdl directly, so OBJs feed nothing now.
- FULL BATCH LAUNCHED 2026-11-21 ~13:20 UTC: run_chunks.py halves 0+1,
  154 wrestlers (Nakamura done), 10/chunk, resume-from-missing, logs
  batch_half0.log / batch_half1.log. Per-wrestler CPU ~25s but the VM
  gives ~12% of a CPU under lane contention — wall time is hours.
  Stale test renders (Taue/Liger/Kobashi/Kaiser) deleted before launch.
- RUNTIME RESTART ~14:40 UTC killed both drivers mid-chunk-3. Progress
  kept: 43/155 complete (full+head+GLB counts all 43 — no partial
  wrestlers). Timing from the logs: build 1–6s, full render 96–147s,
  head render 84–146s, export 0–12s — EEVEE software rendering dominates
  (~230s/wrestler). No orphaned Blender/run_chunks processes (the only
  blender running is another lane's debug_steiner.py — NOT ours).
- SPEED TEST DONE: EEVEE 16 samples + 450x600/450x450 renders gedo in
  44s+62s (was 105s+124s) — ~2.1x faster, look VERIFIED IDENTICAL by
  side-by-side eye check (16-sample vs 64-sample). Settings kept.
  Both halves RELAUNCHED ~14:47 UTC with the faster settings; 112
  remaining, ~110s each, ~1.7h at 2-way concurrency (contention-bound).
  NOTE: /tmp/gedo-backup/ holds the 64-sample comparison renders — /tmp
  is wiped unpredictably, don't rely on it later.
- SECOND RUNTIME RESTART ~15:57 UTC killed both drivers again, mid-chunk.
  Progress kept: 124 full / 123 head / 123 GLB (kohei-sato has full only —
  restart hit mid-wrestler; driver re-renders him whole). Both halves
  RELAUNCHED ~15:58 UTC; 32 remaining, ~30 min at current pace.
- BATCH COMPLETE 2026-11-21 ~16:25 UTC: 155/155 full + 155/155 head +
  155/155 GLB. Converted to JPEGs (portraits/ 300x400, headshots/ 300x300).
  Contact sheets built (sheets/portraits_1-3, headshots_1-2).
- VERIFICATION (eye-checked all 5 sheets + 4 fixed cases): 154/155 clean.
  ONE DEFECT: kantaro-hoshino — body file 6604's verts parsed 256x too
  small (parser auto-detects /4096 from section sizes; 6604 needs /16).
  FIXED: explicit scales in build_pose_render.py + assemble_all.py
  (bodies /16, faces /4096); Kantaro re-rendered, verified fixed
  (H=1.81m, W=0.51m, full body + headshot both clean). 6604 is the ONLY
  misdetected body (all other 49 bodies + 155 faces verified by scale
  scan + the sheets).
- KOC2 HALF DONE: 155/155 renders + headshots + GLBs, all eye-verified.
- VPW2 CHILD COMPLETE 2026-11-21 ~21:01 UTC (e5097af7): 98/98 full-body
  + 98/98 headshots, all status ok, ids exactly match the roster's 98
  vpw2 wrestlers (verified programmatically + files on disk + all 300x400).
  Renders in ~/workspace/creator-vpw2-renders/renders/ (<id>.jpg +
  <id>-head.jpg). Spot-checked Misawa (green tights, game-correct) +
  Liger headshot (full mask) — both excellent. Caveats (from the lane):
  Funaki + Takama boots knee-band layer missing; 6 long-hair wrestlers
  got normal-height necks (tall neck reads as giraffe neck in portraits);
  Great Muta no face paint (game-faithful, costume 0); mask colors via
  shared palette (mechanism unresolved, all 12 look right).
- WIRED 2026-11-21 ~21:03 UTC (wire_renders.py): 209/209 portraits +
  209/209 headshots merged into ~/workspace/moveset-creator-v2/app/
  (VPW2 textured overwrites KoC2 gray on the 44 overlap; provenance
  hash-checked, 0 mismatches). app.js patched ONLY (PORTRAITS + HEADSHOTS
  maps 209 each, roster-bg onerror, nameplate headshot via JS innerHTML
  + inline styles — no index.html/styles.css edits, v8 lane owns those).
  node --check: SYNTAX OK. Pre-wire backup: app.js.pre-wire.bak (this
  workdir). Total images 4.9MB.
- VERIFIED IN-BROWSER (Playwright Chromium 1255 headless, 390x844 phone
  viewport, local http.server — server stopped after): roster screenshots
  verify/misawa-roster.png (VPW2 textured, dominates), nakamura-roster.png
  (KoC2 gray, dominates), vader-roster.png (VPW2-only); moves screenshot
  misawa-moves.png + nameplate-zoom.png prove the headshot tile renders
  (Misawa's face, not initials).
- OPEN FOLLOW-UPS (not this lane): (1) detail strip still says "MODEL:
  COMING — NO 3D MODEL PULLED YET" — the 155 rigged KoC2 GLBs in glb/
  exist and could feed the preview model + flip that line (ring/Bannon
  side's call); (2) styles.css .np-init comment ("no usable headshots
  exist") is now stale — v8 lane owns CSS, flag to parent; (3) KoC2
  textures (WRES-TEXTURE extraction) would de-gray the 111 KoC2-only
  renders; (4) creator workdir is NOT a git repo — branch/PR landing
  goes through the parent; NOTHING deployed to the VM (per instructions).
- VPW2 headshots are 300x400 (KoC2's are 300x300) — mixed dimensions in
  headshots/, harmless (nameplate uses object-fit:cover in a 20x20 tile).
- VPW2 child lane (e5097af7) ACTIVE: tools copied, models/ + work/ growing.
- convert_jpg.py ready: PNG -> 300x400 portraits + 300x300 headshot JPEGs.
- wire_renders.py ready: merges KoC2 + VPW2 JPEGs into the creator
  (VPW2 overwrites on the 44 overlap), generates PORTRAITS + HEADSHOTS
  maps (209 each), patches app.js ONLY (no index.html/styles.css edits —
  v8 lane owns those; nameplate headshot via JS innerHTML + inline styles,
  initials stay as fallback). Verifies all 209 files exist first.
- WIRING POINTS (read 2026-11-21): PORTRAITS map app.js:65; roster
  backdrop renderRosterBg app.js:477 (img portraits/<id>.jpg); nameplate
  renderHeader app.js:348 (np-init initials tile, 20x20); roster list rows
  are text-only (no thumbnails — matches 2K). Creator workdir is NOT a
  git repo — branch/PR landing goes through the parent.
- NOTE: creator workdir is already at v8 (index.html + app.js?v=8) — the
  v8 lane is working in the same tree. My wiring touches app.js data +
  two render functions only; coordinate the landing with the parent.

## HEAD-SIZE FIX (2026-11-21 ~18:09 EST, Mars's correction)

- Mars on the Nakamura color render: head super small, body/shoulders/
  arms squashed into the torso. Cause: face_height() measured the full
  face y-range INCLUDING ~0.55 units of neck stub below the joint, so
  the "13.2% head" calibration was really ~11.4% visible head. Audit
  (audit_heads.py): 155/155 affected. Fix: F' = top-of-head to neck
  JOINT (-min_y); scale 0.663 -> 0.781 for Nakamura (mean x1.186
  across all 155). Patched in build_pose_render_tex.py +
  build_pose_render.py. Nakamura re-rendered + eye-checked + pixel-
  measured (head 0.113, beats VPW2 Misawa's 0.101). Full record:
  PART-A.md "HEAD-SIZE FIX". Batch relaunched 23:35 UTC on the fixed
  pipeline (154 wrestlers, PIDs 29557/29558); old 38 outputs deleted.
  Neck deliberately NOT lengthened (game's own mesh; reads as a thick
  wrestler's neck once the head is right).

## Next steps (in order)
1. Eye-verify the 4 test renders (Taue/Liger/Kobashi/Kaiser).
2. Launch the full 155 batch in background chunks (~25/chunk, ~40s each).
3. Convert to JPEGs; build a contact sheet; eye-verify a sample (~20) +
   all headshots in a grid.
4. When the VPW2 child reports: combine sets (VPW2 textured for the 98
   incl. 44 overlap; KoC2 flat-gray for the 111 KoC2-only). Wire renders +
   headshots into the creator (roster list + detail panel + nameplate; keep
   v7 data/features intact; minimal CSS, clearly delimited — v8 lane owns
   CSS/panel markup, ring lane owns GLB/loader; coordinate via parent).
5. Verify: screenshot the roster for several wrestlers against the real 2K
   roster screen — model must dominate like 2K's. Branch + PR, no merges,
   NO deploy until parent says so.
6. Report to parent: how many of 209 rendered, headshot source, roster
   screenshots, anyone who couldn't be rendered + why. Stretch goal (do NOT
   block on it): KoC2 texture extraction (WRES-TEXTURE + kactusken tim2.py)
   to de-gray the 111 KoC2-only renders.
