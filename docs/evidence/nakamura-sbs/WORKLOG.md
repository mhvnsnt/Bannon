# WORKLOG — Nakamura side-by-side video (2K26 vs KoC2)

Task (Mars, 2026-11-20 ~13:13): side-by-side VIDEO — WWE 2K26 Nakamura model
and KoC2 Nakamura model, each doing their moves, next to each other. Real
rigged models + real animations only. Never stick figures, never faked motion.

## Survey (2026-11-20 ~13:15–13:30) — what exists, what's missing

### 2K26 Nakamura MODEL — .mcd NOT in hand
- bannon-2k26-models lane converted 57 chars → 80 rigged GLBs (mcd2glb
  tools proven, Blender renders look-checked). Nakamura NOT among them.
- `mcd-pull/all/bakedfile52/Characters/630_Shinsuke_Nakamura_2019/` exists
  locally but is EMPTY (0 bytes, dir skeleton only: 630_Default_Attire/
  Textures, BaseModel/CAS, BaseModel/Textures). WORKLOG confirms Nakamura
  was one of 12 disk-blocked wrestlers (VM 100% full at pull time).
- mcd.py/mcd2glb.py have NO animation support (only a comment about
  "future animation retargeting"). .mcd → GLB gives a static rigged model.
- NEXT: check the VM /data/2k/extracted for 630 .mcd files; if absent,
  check whether bakedfile52's present spans include Characters/630_*.
  ANSWERED 2026-11-20 ~13:35: NO Nakamura .mcd in ANY catalogued CAK.
  bf01 (41,298 files) has 0 Nakamura entries; bf03 has 0; bf52 has only
  his 28 TEXTURE entries (bf52 is a wrestler-texture CAK, 0 .mcd files
  at all — the .mcd files for its wrestlers live in other CAKs).
  Character .mcds live in bf01 (109) + bf03 (96) for the pulled
  wrestlers; Nakamura's must be in an UNEXTRACTED CAK (51/56/57/60/61/
  80/90/100). The 6 done CAKs had their .cak files DELETED after subset
  pulls. FitGirl bins on the VM are complete + verified, so this is
  purely a disk problem: smallest unextracted CAK (90, 5.45 GB) needs
  ~8.1 GB free; the 12.9 GB ones need ~15.6 GB. VM is at 2.2G free.
  The GameDrive partial bakedfile90.cak (~12%) is an untested lead —
  cak-list.js may read its file table if the header spans are present.

### 2K26 Nakamura ANIMATION (Kinshasa etc.) — linked but NOT extracted
- bannon-2k26-clip-link: 8,164/8,167 move IDs linked to clip files.
  Kinshasa 1 (33025), Kinshasa 3 (33400), Kinshasa '72 (33919),
  Kinshasa 2 (42582), Middle Rope Kinshasa (45241), Landslide (50821),
  Avalanche Landslide (56234) — ALL status "file-known": clip file named
  (e.g. Animation/Acts/Basic/MotionArea_33000_33200.clips, in
  bakedfile01 + bakedfile03) but NOT extracted. Only 194 moves have
  verified clip records in hand.
- Aurora NT100 toolchain (local zips, 2.1.14) HAS the clip-payload
  decoder (clips-codec/parse-clips-record.js, parse-timing-group.js,
  group90 keyframes) — "exists, not yet used for playback". Retargeting
  keyframes to a rig + rendering is a separate job nobody has done.
- NEXT: check whether the Kinshasa MotionArea .clips files are in the
  extracted subsets on the VM, or in bakedfile01/03's present spans.
  ANSWERED 2026-11-20 ~13:35: NOT in the extracted subsets (VM find:
  0 of the 4 Kinshasa MotionArea files; 147 .clips total extracted).
  They ARE in the bf01/03 catalogs, but bf01/03's CAKs were DELETED
  after subset pulls (only 147 of 393 MotionArea files were pulled).
  Cheapest recovery: re-extract bf03 (2.04 GB CAK) from fg-01.bin and
  pull MotionArea_33000_33200 / 33400_33500 / 42550_42850 /
  50375_50990.clips — needs ~3-4 GB free (VM has 2.2G).

### KoC2 Nakamura MOTION — converter PROVEN, Nakamura not yet resolved
- MVS format CRACKED (Spike LZSS; 53 joint tracks; koc2_mvs_parse.py +
  koc2_to_bannon.py validated). 51 clips for 10 moves (Chono/Misawa/
  Tenzan/Kobashi) in anim-side-by-side/koc2-clips/. Converter is
  move-agnostic; Nakamura's motions resolve via MoveBase (file 2006) +
  motion_to_moves.json.
- KoC2 Nakamura = rosterdb id 11, "Chosen Child of God".
  Finisher: Shining Triangle (rosterdb/2008 move 1145 → 2011[1736]).
  Signatures: Masterpiece German Hold (2008 2908 → 2011[3499]),
  Back Roll Necklock (2008 2367 → 2011[2958]), Flying Shining
  Triangle (2008 155 → 2011[746]), Cross Armbar (2008 779 →
  2011[1370]).
  CORRECTION (motion lane, 2026-11-20 ~19:47): rosterdb numbers are
  2008-table indices, NOT 2011 indices — rule is 2011 = 2008 + 591
  (proven three ways + stated in koc2_movebase.py's docstring). My
  original brief said the numbers were 2011 indices — WRONG. The
  motion lane's pass-1 outputs (wrong moves) were quarantined to
  clips/anims_pass1_mislabeled/; all deliverables use corrected
  +591 indices.
- Renderer (render_clip_blender.py + compose.py) PROVEN on real rigged
  bodies (BANNON_repaired.glb) — but that is a GENERIC body, not
  Nakamura's KoC2 model.

### KoC2 Nakamura MODEL — NO extractor exists (gap)
- KoC2 models are .mdl files (VIF/GIF display lists). MVS lane WORKLOG:
  ".mdl files are VIF/GIF display lists, NOT a skeleton source."
  No .mdl mesh extraction tooling found in koc2-english/ or
  bannon-verify-and-complete/lanes/w2-jp-re/ (grep hit only binaries).
  Extracting the mesh + rigging it to the 53-joint MVS skeleton is
  NEW work.

### Fill-file note
- moveset-fill/movesets/shinsuke_nakamura.json: KoC2 moveset present
  (rosterdb id 11, variant 0, 99 distinct moves). char_id_2k26: None
  in the fill file (real 2K26 Nakamura is charId 630 per the
  verification run — the .mcd dir name 630_ confirms it).

## Lanes (spawned 2026-11-20 ~13:30)
1. KoC2 motion lane (3a6111f6): resolve Nakamura's motions, convert,
   render finisher + signatures on the proven generic body. RUNNING.
2. KoC2 model lane (1d71ad70): GitHub-first search for PS2 VIF/GIF mesh
   tools, then extract + rig Nakamura's actual KoC2 mesh. RUNNING.
3. 2K26 extraction lane (6976bd8c): COMPLETED 2026-11-20 ~13:31.
   - Disk freed mid-task: 1.6M free ~13:22 → 14G free ~13:28 (another
     lane cleared PPP _work per Mars's ~13:13 order; no Runner.Worker).
   - bf90 RULED OUT: listed the GameDrive partial live (219 files,
     Movies 169 + UI 50, 0 .mcd, 0 Nakamura). 7 candidates left:
     bf80 (9.75 GB, ~12.4 GB need — runnable now) → bf51/60/61
     (12.89 GB each, ~15.6 GB — blocked by ~1.6 GB) → bf56/57
     (fg-02 slow bzip3) → bf100 (22.26 GB). Plan in
     work/2k26-extract/mcd-hunt-plan.md; lister list-cak-search.js.
   - Kinshasa pull script ready + validated (pull-kinshasa-clips.sh,
     verify-motion-ids.js, selection-kinshasa-bf03.json). Bins at
     /data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin.
     bf03's 42550 + 50375 files are LARGER than bf01's copies — do
     not substitute.
   - Decode path: .clips decode EXISTS (bit-exact round-trip);
     retarget to a GLB rig does NOT (no decode driver, no FBX/GLB
     anim export, Aurora's "retarget" is in-game ID rebinding).
     Details in work/2k26-extract/decode-path.md.
   - Full log: work/2k26-extract/WORKLOG.md.

## Kinshasa pull — LAUNCHED 2026-11-20 ~13:32, DONE + VERIFIED ~13:48
- scp'd the 3 files to /data/2k/extracted/; launched via nohup.
  Disk at launch: 13G free (gate is 5.0 GB). Log:
  /data/2k/extracted/kinshasa-pull.log.
- RESULT: ALL 4 MOTIONS FOUND + verified by header motion ID.
  Kinshasa 2 (42582): 5 records (186-211f, 73 tracks, header40=1).
  Landslide (50821): 10 records (101-496f, 26 tracks, header40=24).
  Kinshasa 1 (33025) + Kinshasa 3 (33400) also verified (above the
  log tail I read). CAK deleted after pull; disk back to 13.09G.
  All 4 files pulled DOWN to local clips/2k26/ (67 MB, sizes match
  the VM exactly).
- The lingering pull process seen at ~13:48 was gone by ~14:10
  (clean exit, Wine Temp restored). No action needed.

## bf80 .mcd hunt — PAUSED (PPP job running, ~14:10)
- Hunt plan ready (work/2k26-extract/mcd-hunt-plan.md): bf80 first
  (9.75 GB CAK, needs ~12.4 GB free). Disk is 13.09G free — ABOVE
  the threshold — BUT a Runner.Worker (PPP job) is running NOW, and
  the last two PPP jobs each re-checked out 12-14G into _work within
  ~20 min. Launching a 9.75 GB extraction in parallel risks filling
  the disk and failing both. DO NOT launch until the PPP job
  finishes AND _work is cleared (parent's disk lane owns that, per
  Mars's orders). Then: extract bf80 → list with list-cak-search.js
  → if 630 found, pull ONLY the .mcd set → delete CAK.

## KoC2 model lane (1d71ad70) — COMPLETED 2026-11-20 ~14:10
- Nakamura's REAL KoC2 model extracted, rigged, verified. No
  pre-made tool existed (GitHub search clean) — first KoC2 model
  extractor (work/koc2-model/koc2_mdl_parse.py). Files identified
  from the ELF model loaders + rosterdb variant-40 appearance:
  face = file 2149, body = file 5568, no costume file.
- Deliverables (work/koc2-model/): nakamura.glb (291 KB, 4,875
  verts, 3,434 tris, 55 bones, 1.88 m) + nakamura.obj + stills.
  EYE-VERIFIED by coordinator: nakamura_front2.png is a clean
  T-pose wrestler with head/hands/feet; nak_glb_pose3.png shows
  the arm posed down with smooth deformation, no tearing.
- Caveats: face scale 0.65 is a proportions fit (not a game
  constant); MVS joint-number mapping is role-based (confirm
  j3-vs-j7 L/R against a known MVS motion before driving the rig
  directly from MVS data — proven animation route is still
  koc2_to_bannon.py onto the Bannon skeleton); accessories not
  included (13 slot files, attachment flags not RE'd); NO textures
  (UVs in the GLB, flat gray renders).

## Decode lane (d411d202) — COMPLETED 2026-11-20 ~14:37
- Bone-hash check: 100% MATCH. FNV-1a-64 over CM Punk's raw GLB
  bone names matches 72/73 clip track IDs; the 73rd brute-forced to
  the name `base`. Join key proven: .mcd/GLB bone name → FNV-1a-64
  → track ID. 26-track set is a strict subset of the 73-track set
  (adds fingers, J_Dock, J_Opponent, foot-IK, cameras). 103/175 GLB
  joints never animated (H_* helpers, face, finger stubs).
- Decode driver written + validated bit-identical to Aurora's own
  parse path. All 37 records decoded (9,177 frames, 19 MB):
  Kinshasa 1: 14 recs (26 tracks, header40=24); Kinshasa 3: 8
  (26/24); Kinshasa 2: 5 (73 tracks, header40=1, incl. camera
  tracks — looks like the cinematic/finisher version); Landslide:
  10 (26/24). All 60 fps. 0 NaNs, quat norms 1.0±1e-6.
  Positions in cm (standing hips ~93-108, mat ~2.6).
- Role guesses in output/role-guesses.json (marked as guesses):
  one clip-ID family per motion ends standing (attacker-side),
  the other ends down (receiver-side). Best attacker picks:
  K1 rec518/561, K2 rec207, K3 rec21 or rec4/23, Landslide
  rec1263/310. Clip-name recovery failed (1.1M+ FNV candidates,
  0 hits — unknown naming scheme for high-numbered files).
- Aurora's rot-to-quat.js is DEAD CODE with a wrong small-angle
  branch (s = 0.003 + len² instead of →1) — driver uses the
  correct log-map exp instead.
- BLOCKER — rotation frame NOT fully solved: .mcd euler order
  proved Rz·Ry·Rx, NOT mcd2glb.py's assumed Rx·Ry·Rz — all 80
  converted GLBs have wrong joint orientations for animation
  (bind skinning still exact). Clip rotations are absolute
  half-angle (Q1) in the .mcd frame (elbow/toe/clavicle match
  rest to 0.3-1.1°). But FK poses come out implausible under
  that conversion AND 150+ other combinations tried (horizontal
  torsos, joints below floor). Leading hypothesis: clip rotations
  live in Skel .jsfb animation-skeleton frames, whose rest
  orientations differ per-joint from the .mcd — needs the Skel
  rest transforms (not available locally). Decoded JSONs keep
  the raw rot-vec column as ground truth, so quats can be
  recomputed once this resolves.
- Files: work/2k26-decode/output/records/ (37 JSONs),
  catalog.json, bone-hash-check.json, summary.json,
  role-guesses.json, fk-role-evidence.json; scripts in
  work/2k26-decode/scripts/.

## LANDING (Mars's order, 2026-11-20 ~15:37 — via parent)
- When this work finishes: push it to the repo (branch + PR, NO merges
  without Mars's visual check), batches ≤ ~3 MB (push transport 413s
  above ~3.5 MB escaped), split files >100 MB into ≤100 MB pieces,
  NEVER push credentials. Verify the push on GitHub BEFORE deleting
  local copies. The sweep coordinator handles finished lanes; this
  workdir is mine to push when done.
- OPEN QUESTION for landing time: which repo? The video work is a
  Bannon deliverable (Bannon repo), but the 4 raw .clips files (67 MB)
  are raw 2K26 game data (WWE-2k-repo holds raw 2K files per Mars's
  ~13:31 two-repo order). Likely split: workdir/docs/scripts/GLB/JSONs
  → Bannon; raw .clips → WWE-2k-repo. Confirm with parent at landing.
- Current workdir contents for landing: WORKLOG.md, clips/2k26/
  (4 .clips, 67 MB — largest 53 MB, no splitting needed),
  work/2k26-extract/ (scripts + plans + decode-path.md),
  work/2k26-decode/ (37 decoded record JSONs, 19 MB + scripts),
  work/2k26-frame/ (rotation-frame lane, running),
  work/koc2-model/ (nakamura.glb 291 KB + .obj + stills + parser),
  clips/ + renders/ (KoC2 motion lane outputs, running).
  NOTE: original task said "No repo pushes" — this order supersedes
  it for LANDING ONLY. No pushes until the work is done.

## Rotation-frame lane — SOLVED + VERIFIED (lane errored on restart
drain 2026-11-20 ~16:12, but its work was COMPLETE on disk)
- The "errored" status is a runtime restart artifact. The lane's
  WORKLOG (work/2k26-frame/WORKLOG.md) is complete through §9 +
  Deliverables, and all outputs are on disk. NO re-spawn needed.
- THE SOLVE: per-joint left-mult frame offset, HIPS ONLY, 2 types.
  Clip = C_J · r_J → local_mcd = C_J⁻¹ · clip. Spine/chest/legs/
  arms: C = identity. J_Hips only: C = X(−90°) (Type A) or X(+90°)
  (Type B), varying PER RECORD — no metadata discriminator; types
  resolved per record by median-distance discriminator + FK scoring
  + eye-checks (median beat FK 7/7 on disagreements).
  Final: output/hips_types_final.json (18 A / 19 B).
- Root Y is an artifact: J_Root Y + J_anim_origin Y = 0 EXACTLY in
  all 37 records — force root Y=0 (stored Y put bodies underground).
- Euler order INDEPENDENTLY VERIFIED Rz·Ry·Rx (rest-pose FK +
  vertex-centroid cross-check: 7.7 cm ZYX vs 114.2 cm XYZ).
  Patch delivered as a FILE ONLY: output/mcd2glb-euler-fix.patch
  (NOT applied to the models lane — parent decides reconversion).
- Skel .jsfb route DEAD: no Skel file locally (workspace-wide find)
  or on the VM (0 Skel-magic hits among 4,849 .jsfb files). The
  frame was solved from clip data instead.
- Clip quats are LOCAL, not world-absolute (the one combination
  the decode lane's 150+ tries never tested — now tested, dead).
- Final validation: below-floor 6.69% (was 11.86%), max depth
  79.5 cm (was 202.2 cm), standing torso pitch median 8.2°
  (was 85.9°), foot contact 0.79.
- Blender eye-check on Punk's GLB (3 pipeline bugs fixed:
  matrix_basis posing, R_align for the glTF importer's bone
  rotation, `vector` bone following the root): rec518 f216 reads
  unmistakably as a running knee strike.
- COORDINATOR EYE-CHECK 2026-11-20 ~16:15: f216 side view CONFIRMED
  — Punk stands on one leg, torso upright, head up, other knee
  driven forward/up with foot at ~90 cm. Reads as the Kinshasa.
  f0 shows the known polish issues (bent-over run-up start, one
  foot under the floor, kneepad crumple on deep bends — H_*
  helpers are static in the render; disclosed in the WORKLOG,
  models-lane follow-up, NOT frame errors).
- rec207 renders were NOT produced (lane killed before rendering
  them). output/blender/ has rec518 frames only (f0/40/80/113/
  190/216/225, side + front34).
- Blender is GONE again after the restart (apt layer wiped —
  third time today). Next render work must reinstall first
  (os-intent replay usually restores it; else apt, azure only).
- Transform chain (final): clip rot-vec → Q1 quat → local .mcd
  rotation (identity except J_Hips per type) → FK with .mcd rest
  translations + Rz·Ry·Rx rest quats, Y-down cm → GLB frame:
  rotations conjugated by X180, positions (x,−y,−z)/100 m.
  Root: world pos = J_Root clip XZ, Y=0; world rot = J_Root
  clip quat (yaw). Full chain + scripts in work/2k26-frame/.

## KoC2 motion lane (3a6111f6) — COMPLETED 2026-11-20 ~19:47
- ALL 6 renders done, eye-verified, 960x540 60fps, mp4 + gif in
  renders/ — ON THE GENERIC BODY (BANNON_repaired.glb), not
  Nakamura's KoC2 model. Label honestly.
  - Shining Triangle (206f, 2011[1736], motions 1221-1226): READS.
    Clinch → roll down inverted → triangle hold, receiver draped
    upside-down, legs up → release. COORDINATOR EYE-CHECK on the
    8-frame sheet: confirmed — clinch, inversion, hold, release,
    attacker stands over flat receiver. Clean pairing.
  - Masterpiece German Hold (166f, 2011[3499], 7707-7712): READS.
    Textbook bridge pin, receiver held upside-down t≈0.9-2.2s.
  - Back Roll Necklock (232f, 2011[2958], 6563-6568): READS. Both
    flip together → mat necklock hold → inverted roll-out release.
    Mid-roll frames tangled but legible.
  - Cross Armbar (239f, 2011[1370], 4423-4428): READS. Textbook
    supine armbar hold t≈1.2-2.7s.
  - German Suplex Whip (94f, 2011[3478], 7589/7590): READS.
  - Dropkick (100f, 2011[1096], 3508/3509): READS with caveat —
    a LOW dropkick (contact at the receiver's knees; v1 converter
    has no vertical root). Unmistakable as a dropkick.
- Strike slot: Middle Kick + Soccer Ball Kick both did NOT read
  (quarantined in renders/not_reading/ with README). 2011[2739]
  Middle Kick from clutch also not clean. Dropkick won the slot.
- Spares converted, not rendered: Flying Shining Triangle (746),
  Body Slam 4 (2592, proof-set bodyslam, reads textbook),
  Front Suplex 2 (1648, incomplete — no throw).
- Clips: clips/nakamura/ (49 phase clips), clips/anims/ (49 MVS
  clips), work/chained/ (27 chained/prepped), clips/manifest.json
  (15 moves). G3 phase continuity 0.000 m except Back Roll (1-3 cm
  seam pop, not visible). Full record: WORKLOG-KOC2-MOTION.md.
- Survived 3 VM reboots + 2 runtime restarts; added frame-level
  resume to its driver copy. Workspace Blender survives reboots:
  ~/workspace/bin/blender-4.0.2-linux-x64/blender (+ reinstall
  libegl1/libegl-mesa0 from cache; remove cogentco mirror before
  any apt update).

## VM state 2026-11-20 ~19:47 — bf80 hunt STILL PAUSED
- Disk 11G free (down from 13G — something used 2G). PPP job
  STILL running, but _work is only 12M (job hasn't checked out
  much yet, or is a different kind). bf80 needs ~12.4 GB free —
  we have 11G. NOT enough even before the PPP risk. Hunt stays
  paused until the job finishes AND _work is cleared AND free
  disk is ≥12.5G.

## KoC2 video lane (real GLB) — SPAWNED 2026-11-20 ~19:50;
first lane ERRORED on restart drain 2026-11-21 ~03:12, work
preserved; RESUME lane spawned 2026-11-21 ~03:15
- First lane's progress (work/koc2-video/WORKLOG.md): L/R VERIFIED
  (MVS j3-6 = LEFT, three independent known motions); driver
  adapted (two-GLB, Nakamura Rig with SWAPPED bone map —
  geometrically required, smoke-test verified) + two bugs found
  and fixed (leg map: j13+j14 share the thigh, shin drives j15/
  j28; rotation_mode must be set to XYZ before rotation_euler
  or the +90° rotation silently does nothing). Golden Left smoke
  test VERIFIED (all check frames match the generic body, same
  arm punches). Batch started: 25/100 Dropkick frames rendered
  before the restart killed the lane.
- FINDING for the parent (from the first lane): the delivered
  generic renders are L/R-MIRRORED vs the real KoC2 game
  (clip-left lands on the anatomical right arm in every render
  this pipeline produces — proven via Golden Left + the driver's
  geometry). The 6 moves are two-sided grapples + a two-footed
  dropkick, so the mirror is nearly invisible in them. The lane
  deliberately matched the generic set; the true-to-game fix
  (mirror clip Z + naive map) is a PARENT CALL, not done here.
- Resume lane: run batch_koc2_real.sh to completion (1,012
  frames left), verify + eye-verify each of the 6 against its
  generic-body reference. Outputs to renders/koc2-real/.
- RESUME LANE COMPLETED 2026-11-21 ~06:53 UTC. ALL 6 MOVES
  DONE on the real KoC2 GLB (attacker, flat gray) vs the generic
  BANNON body (receiver, textured), mp4+gif each, in
  renders/koc2-real/ — 1,037 frames total. Coordinator-verified
  on disk: all 6 mp4s 960x540 60fps with exact frame counts
  (Dropkick 100, German Suplex Whip 94, Masterpiece German
  Hold 166, Shining Triangle 206, Back Roll Necklock 232,
  Cross Armbar 239). Lane survived TWO more runtime restarts
  mid-batch (Shining Triangle f_0116 + f_0134) with zero frames
  lost via the resume. Eye-verified pose-for-pose vs the
  generic references (sheets in work/koc2-video/verify/);
  coordinator spot-checked the Shining Triangle sheet — the
  move reads, gray Nakamura is the attacker throughout.
  KoC2 half of the video is now COMPLETE.
- VM DISK CHECK 2026-11-21 ~06:55 UTC: 6.7G free (DOWN from
  11G ~19:47) — bf80 hunt (needs ~12.4G) STILL BLOCKED. PPP
  job finished, both runner _work dirs empty (4K). Growth
  since yesterday: /home/ubuntu/koc2-english 4.3G→8.6G
  (hybrid ISO staging) + /home/ubuntu/2k26-raw-push 3.9G new.
  Gap to the hunt window: ~5.7G. Disk-clearing is other
  lanes' job; do NOT clear anything here without Mars's
  store-first rules.

## Plan
1. VM check (one batched SSH): Nakamura .mcd + Kinshasa .clips in
   /data/2k/extracted? CAK span maps for bakedfile52/01/03? df?
   DONE — see survey answers above.
2. If the .mcd/.clips are extractable from present CAK spans: pull the
   SMALL files only (Nakamura .mcd set + Kinshasa MotionArea files),
   convert .mcd → GLB, decode .clips keyframes via Aurora.
   REVISED: not in present spans — needs CAK re-extraction from the
   FitGirl bins. Kinshasa pull running; .mcd hunt starts at bf80.
3. KoC2: resolve Nakamura's motions (Shining Triangle + signatures +
   shared moves), convert to clips, render.
4. KoC2 model: attempt .mdl mesh extraction; if it fails, report the
   gap honestly (generic-body render is NOT the KoC2 model — do not
   present it as such).
5. Render both sides in Blender, compose one side-by-side video.
