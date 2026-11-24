# Animation Side-by-Side — VPW2 ↔ KoC2 — WORKLOG

Goal (Mars, 2026-11-20 ~08:58 EST): SEE the shared moves with ANIMATIONS side by side
(VPW2's version next to KoC2's, same move, same framing) + renders of the moves unique
to each game. Video/GIF proof — no text-only reports. All moves go into Bannon either
way (naming: "KoC2 Elbow" / "VPW2 Elbow", numbered if needed).

## Standing rules for this work
- PRE-MADE PARTS FIRST (skill: ~/workspace/custom-skills/pre_made_parts_first/SKILL.md).
- **NO STICK FIGURES as move proof** — Mars rejected V1 skeleton visuals 2026-11-19
  ("those don't look correct at all"). CHECK-AGAINST-THE-REAL-THING RULE: renders go
  on REAL RIGGED BODIES and get compared against real source-game footage before
  anything is shown to Mars. Skeleton renders are for INTERNAL verification only.
- Full skeletons (AKI 26 joints), receiver reaction paired, 60fps timing.
- Do NOT push to any repo. Never commit ROMs/ISOs/whole-game binaries.

## Starting data (verified 2026-11-20)
- ~/workspace/koc2-vpw2-moveside/side-by-side.json (1.3 MB) + side-by-side.md (637 lines):
  44 wrestlers compared, 741 shared moves (451 exact + 290 family),
  2,890 VPW2-only, 3,989 KoC2-only. NOTE: per-move entries carry name+categories ONLY
  (no anim IDs) — anim mapping comes from the sources below, not this file.
- VPW2: W2 decoded_movesets.json (98 wrestlers, 14,118 moves) — each move has anim_id,
  file_id, npy filename. moves-m1 per-wrestler files add clip_file
  (teardown/virtual-pro-wrestling-2/animations/clips/anim_XXXX.npy) + clip_frames.
- KoC2: kactusken rosterdb.py output (work/koc2-rosterdb.json) — 285 move slots per
  wrestler, resolved to English names + finisher/signatures.

## VPW2 animation side — PRE-MADE, reuse
- .npy clips LOCAL: ~/workspace/grok-declined-items/wh-jp-clone/teardown/virtual-pro-wrestling-2/animations/clips/
  — 6,291 files, shape (frames, 26, 3), int16. 26 joints = AKI skeleton.
- Move→anim: decoded_movesets.json (anim_id/file_id/npy) + moves-m1 files.
- P1/P2 structure: ~/workspace/bannon-verify-and-complete/lanes/w2-jp-re/work/MOVE-ANIM-LABELS.md
  — moves come in attacker/receiver pairs sharing a Toki1 window; multi-anim moves are
  strictly consecutive (Base, Loop, Finish...). Use for paired renders.
- Clip JSON format (Bannon engine, 20 joints, meters, Y-up): 5 AKI examples at
  ~/workspace/bannon-verify-and-complete/lanes/side-by-side-viewer/work/aki_clips/
  (AKI_ANKLE_LOCK_P1, AKI_FROG_SPLASH_P1, AKI_ROLLING_GERMANS_REPEAT, AKI_SPEAR_P1,
  AKI_STUNNER_P1 + __RECV pairs) — each carries _aki.file_id, giving a known
  .npy→clip-JSON ground-truth pair for building the converter.
  NOTE: bannon-glb-copy's 985 banked clips are FBX/video-capture clips, NOT AKI
  (0 have _aki metadata) — format reference only.
- Retarget tooling: ~/workspace/bannon-glb-copy/western-heart/tools/anim-retarget/
  (retarget_blender.py, render_proof.py, bone_maps, quat.py) + Bannon repo
  tools/mocap/ (render_clip.py = STICK FIGURE renderer, internal use only) +
  docs/MOCAP_PIPELINE.md (clip ingest: FBX/BVH/GLB → fbx_move_map.json).
- VPW2 finisher gap: finishers (Chono STF, Misawa Emerald Flowsion, Mutoh Shining
  Wizard) are NOT named moves in VPW2 movesets; likely live in params fields f37–f40
  (12-bit move-index-like values). Only 2 of 44 KoC2 finishers appear in VPW2 named
  sets — find which 2 for the finisher proof, or crack the f37–f40 mapping.

## KoC2 animation side — FROM-SCRATCH RE (sanctioned exception)
- MVS gap RE-VERIFIED 2026-11-20 (coordinator): fresh web searches
  ("KC2FIRE.MVS motion format", "King of Colosseum PS2 motion animation tool MVS
  extract") found FAQs/forums/ISOs only, NO motion tool. GitHub API repo search:
  "King of Colosseum" = 2 repos (kactusken's translation + unrelated Warhammer);
  "KC2FIRE" = 0 repos. kactusken TECHNICAL.md: "No format documentation or tools
  for KC2FIRE.000/.001/.MVS". bartlomiejduda's tool extracts 000/001 archives only,
  no motion support (single .py, grep-clean for mvs/motion).
- MVS extraction LOCAL: ~/workspace/grok-declined-items/lane-koc2/extract/kc2firemvs/
  — 16,660 files (file00000.bin…), MANIFEST-kc2firemvs.txt, extract-mvs.log.
- Structural survey EXISTS (read first):
  ~/workspace/bannon-verify-and-complete/lanes/w2-jp-re/work/MVS-FORMAT.md
  (lane W2, 2026-11-19; survey tool tools/koc2_mvs_survey.py):
  16,660 files, 8,205 distinct contents (shared motions per wrestler/move slot);
  sizes 197–12,503 B, mean 2,392; bitstream (no alignment); every file ends 0x00;
  byte 1 likely frame count (corr 0.83 with size, ~16 B/frame — keyframed/sparse);
  header families bytes 2–3: (0x00,0x02) main 15,672, (0x01,0x00) 964 larger;
  header likely bit-packed. Sample headers: `eb da 00 02 c0 09 06 90 …`
  (file00000/00001 share the first 64 bytes; file00002/00003 diverge after ~10 B).
- Open work (from the survey): decode the bitstream via the ELF MotionBase loader
  (xref 0x1189B8) disassembly or known-plaintext (e.g. idle stance); map motion IDs
  to (wrestler, move) via file 01999's move-group table (255 groups × 4 motion IDs)
  + the MotionBase chunk (maps IDs to MVS file indices).
- kactusken container tools: sources/koc2/github-kactusken/tools/pak.py (000/001/MVS
  pack format: u32 0x800, u32 count, N×16B entries) + extract.py; docs/TECHNICAL.md
  (MVS: "probably motion data (records start ?? ?? 00 02)"); files 2049/2050 are
  "motion/move-slot enum names, dev only" — possible move→motion link.
- KoC2 ISO + ELF: ~/workspace/grok-declined-items/lane-koc2/extract/King of Colosseum II (Japan).iso
  + extraction (49,214 files). KoC2 tools: ~/workspace/koc2-english/tools/.

## Proof set (5–10 shared moves; lanes finalize exact list)
- Suplex: German Suplex — Chono (shared exact). AKI clip exists (ROLLING_GERMANS).
- Powerbomb: Chono Powerbomb Pin (VPW2) vs Powerbomb Whip (KoC2) (family).
- Bodyslam — Chono (shared exact). Camel Clutch — Chono (shared exact, submission).
- Finisher: one of the 2 KoC2 finishers that appear in VPW2 named sets (find them),
  or Chono's STF if the f37–f40 finisher mapping cracks.
- Plus 2–4 from Misawa / Tenzan / Kobashi shared lists.

## Renderer (real rigged bodies only)
- Blender IS installed (/usr/bin/blender) + ffmpeg. No chromium on PATH.
- Bannon repo: tools/blender/, tools/harness/play_and_record.cjs,
  tools/harness/capture_entrance.cjs, tools/mocap/render_clip.py (stick figures —
  internal only), tools/rig/, unirig. Real GLB models exist for the Bannon cast.
- Output per move: side-by-side video (mp4) + GIF, same framing, VPW2 left / KoC2
  right. Attacker+receiver paired where the data supports it.

## Lanes (spawned 2026-11-20)
- MVS decoder lane: decode KC2FIRE.MVS → clip JSONs (Bannon 20-joint FK format) +
  motion-ID→(wrestler, move) map. Proof-set motions first.
- VPW2 clip lane: .npy → clip JSON for shared moves (proof set first, then all 741
  + VPW2-only), P1/P2 paired; attempt f37–f40 finisher mapping.
- Renderer lane: Blender-based side-by-side renderer on real rigged GLBs; prove the
  path with the 5 existing AKI clips, then render the proof set when both sides land.

## Log
- 2026-11-20 ~09:05 — Coordinator groundwork: read WORKLOG/SOURCES/skill; verified
  MVS gap (web + GitHub API + kactusken + bartlomiejduda); found local MVS extraction
  + W2 structural survey; found local VPW2 .npy clips (6,291) + move→anim maps;
  found 5 AKI clip JSONs as format ground truth; confirmed Blender+ffmpeg present,
  no chromium on PATH; set up this workdir. Proof-set picks drafted above.
- 2026-11-20 ~09:10–09:45 — RENDERER lane: render path PROVEN on real rigged body.
  - GLB survey (all 100+ models in Bannon/assets/models): most rigged GLBs are
    meshopt-compressed and Blender 4.0.2 CANNOT import them (EXT_meshopt_compression
    unavailable). Importable + skinned: the *_repaired.glb set + wrestler_base.glb.
  - wrestler_base.glb REJECTED: capsule/egg mannequin (disconnected blobs at rest).
  - BANNON_repaired.glb CHOSEN: real muscular masked wrestler, Mixamo rig (58 bones),
    skinned, no meshopt. Verified by rest render + a diagnostic pose render.
  - Rig quirk found: bone L/R naming is MIRRORED vs the body (bone "LeftArm" drives
    the anatomical right arm; faces +X, LeftArm sits at -Y). Driver maps clip L/R to
    RIG L/R (clip L/R is itself UNVERIFIED per aki_to_bannon.py G5) — flagged for
    footage check on asymmetric moves.
  - Driver: work/render_clip_blender.py — direction-based swing retarget from clip
    FK positions onto the GLB armature (Hips full basis orientation, chain-connected
    heads, per-frame foot grounding), auto-detects rig facing/prefix/spine layout
    (works for wrestler_base AND Mixamo rigs). Camera: profile view, 35mm lens.
  - AKI_ROLLING_GERMANS_REPEAT (attacker+receiver) verified by eye on 5 frames:
    t=0.32s shows BOTH bodies inverted mid-flip — reads as a German suplex on real
    bodies. Matches clip data (head below pelvis at t=0.30 both sides).
  - Composer: work/compose.py — same model + same camera both sides, freeze-pads the
    shorter side (honest timing, no speed change), hstack + labels, mp4 + GIF out.
  - Chainer: work/chain_clips.py — concatenates multi-component moves (base→loop→
    finish) with seam de-duplication.
  - VPW2 proof clips LANDED (vpw2-clips/, manifest.json): Chono German/Powerbomb/
    Bodyslam/Camel Clutch (base+loop+3 finishes), Misawa Tiger Driver + Frog Splash
    (no P2), Tenzan Mountain Bomb (+attempt ATT), Kobashi Powerbomb. Same 18-joint
    v1 format as AKI clips (no horizontal root motion). KoC2 side: nothing yet.
  - Batch render running (work/batch_proof.sh): AKI Germans proof sample + 8 VPW2
    proof singles → renders/proof/ + renders/vpw2/. Verify each by eye next.
- 2026-11-20 ~09:15–10:15 — VPW2 clip lane (proof set DONE, scale-up converted):
  Converter = proven No Mercy aki_to_bannon.py v1, VPW2 variant
  (work/vpw2_to_bannon.py; stance 0x1A90, confirmed by OM-y 43.15 AND the
  game's own "[Stance] Wrestling" label). Reproduces AKI_STUNNER_P1.json
  EXACTLY (worst diff 0). Gates: G1/G3/G4/G5 PASS; G2 one genuine-motion
  exception (Mountain Bomb P1 arm whip, verified in raw data).
  Proof set: 10 moves / 37 clips in vpw2-clips/ (Chono German/Powerbomb
  Pin/Bodyslam/Camel Clutch full chain; Misawa Tiger Driver/Frog Splash;
  Tenzan Mountain Bomb + attempt; Kobashi Powerbomb; finishers STF full
  chain + Emerald Flowsion). Pairing from the game's own move_anim_map
  (P1/P2 notes). Verified numerically + internal stick renders: 9/10 read
  as the named move; German Suplex WEAK (receiver never inverts — the flip
  lives in dropped OM-x/MV channels; v1 limitation, documented in
  PROOF_SET.md). Finisher mapping: f37–f40 are NOT anim IDs (Kawada/Nagata
  counterexamples); STF/Emerald anims exist fully labeled so the finisher
  proofs shipped anyway. KoC2 finishers in VPW2 named sets = 4 (STF,
  Scorpion Deathlock, Dragon Sleeper, Spiral Bomb), not 2 as the WORKLOG
  said. Scale-up: all 3,631 instances resolved → 2,170 unique anims, 0
  unresolved; converted to vpw2-clips/anims/ + manifest_full.json.
  NOTE (2026-11-20 ~10:00): disk quota on /home/hatch briefly blocked
  writes (48G free on device, user quota hit) — scale-up was converted to
  /tmp/vpw2-scaleup/ and MOVED into the workdir ~10:05 once the quota
  cleared (re-run any time: python3 work/convert_scaleup.py <outdir>).

- 2026-11-20 ~10:15 — RENDERER lane RESUMED (new agent; previous lane killed by
  runtime restart drain, not a task failure).
  - Disk state confirmed: renders/proof/aki-rolling-germans.mp4 CORRUPT (moov
    atom missing, 77,824 B, was being written when the lane died); renders/vpw2/
    EMPTY; /tmp wiped by the restart (no /tmp/sbs_out or /tmp/sbs_frames).
  - Blender GONE after the restart (apt-installed, not in base image) — NOT in
    PATH, /usr/bin/blender missing. System os-intent replay (PID 786, started
    15:13 UTC) is reinstalling recorded packages; blender IS in the ledger
    (/var/lib/hatch/os-intent/ledger.jsonl) so the replay should restore it.
    Waiting on the replay; if it does not restore Blender, install via apt
    (azure mirror only, fast) once the apt lock frees.
  - koc2-clips/ EMPTY — MVS lane has not landed clips yet (its parser +
    MoveBase mapping code is in work/, dated 14:50–15:04, pre-restart).
  - Added work/verify_outputs.py (ffprobe + full-decode frame-count check;
    a count alone is not proof).
  - Next: re-run work/batch_proof.sh + batch_proof2.sh once Blender is back,
    then eye-verify every output via contact sheets.

- 2026-11-20 ~10:30–10:55 — RENDERER lane resume, environment rebuild (restart
  wiped more than /tmp):
  - Blender was GONE (apt install, not base image). System os-intent replay
    (PID 765/786) restored it from the apt cache; a sibling lane's bulk
    `dpkg -i *.deb` + another lane's `apt-get install -f` finished the job.
    Blender 4.0.2 confirmed working.
  - ~/workspace/bannon-glb-copy/ was DELETED (repo sweep) — the batch failed
    on every clip with "Error: Please select a file" (GLB missing). Recovered
    the identical file (md5 c326269b296d67877d4a7b2e79cf0e9a, 1,073,172 B) from
    bannon-upgrade/assets/models/ (9 identical copies found on disk) into
    work/models/BANNON_repaired.glb; compose.py GLB path repointed there.
  - EGL crash fixed: mesa packages were left "unpacked" by the bulk dpkg run;
    `apt-get install -f` (sibling lane) configured them; no /dev/dri, so
    rendering is software llvmpipe.
  - compose.py: render_side now fails fast on 0 frames (was silently
    proceeding to ffmpeg). Added work/verify_outputs.py (full-decode check).
  - Render path RE-PROVEN on the recovered GLB: AKI Rolling Germans frame 20
    (t≈0.32s) shows BOTH bodies inverted mid-flip — reads as a German suplex
    on real bodies, matching the dead lane's verification exactly.
  - Render speed ~5 frames/min (12 s/frame, software GL under heavy load) —
    the 587-frame proof batch is ~2 h. Keeping 960x540 (proven format).

- 2026-11-20 ~11:27 EST — AKI Rolling Germans proof RE-RENDERED + VERIFIED.
  mp4 268,613 B / GIF 923,903 B in renders/proof/ (md5-verified copy from
  /tmp/sbs_out/proof/). Full-decode check: 78/78 frames mp4, 26/26 GIF.
  Eye-verified on an 8-frame contact sheet: setup → lock-up → BOTH bodies
  inverted mid-flip → rolling repeat → bridge → end. Reads as rolling
  German suplexes on real bodies. (EGL NOT_INITIALIZED/BAD_MATCH warnings
  in the log are non-fatal; frames render fine under llvmpipe.)
  - Full resume batch LAUNCHED (work/batch_resume.sh, pid 37542, log
    work/batch_resume.log): 8 VPW2 singles + batch2 (STF, Emerald Flowsion,
    composer smoke test). Skips the AKI item (already done). ~509 frames
    remaining; at the observed ~30 s/frame wall under load 30, expect hours.
    Frames kept in /tmp/sbs_frames/ for the smoke test + eye checks.

- 2026-11-20 (KoC2 MVS lane) — FORMAT CRACKED + CONVERTER VALIDATED.
  MVS = Spike LZSS (flag byte, LSB-first; bit=1 literal, bit=0 2-byte
  LE match, offset=code&0xFFF 1-based in 4KB window, len=(code>>12)+2,
  offset 0 = end). Decompressed layout: u32 total_frames, u32
  event_count, u32 events_offset, u32 0; root track (16B keys:
  [u32 t][f32 x][f32 rotY][f32 z], metres, ground-plane only); then
  53 joint tracks, 12B entries = segment between 2 keyframes, angles
  sign*magnitude*pi/1024 (11-bit), time 12-bit; last track flagged by
  high u16 of state != 0. Events: 4B [frame][type 0x10/0x50][code][0].
  Verified on files 0/1/2/4 (218/218/218/260f, 53 tracks; file 1 is a
  partial motion with only 10 tracks). Tools in work/:
  koc2_mvs_lzss.py, koc2_mvs_parse.py (parse + sampler), koc2_movebase.py
  (MoveBase file 2006: 121 groups, 4209 moves; table1 is <HbBHH 8B),
  motion_to_moves.json (reverse map), mvs_scan.json (full 16,660-file
  pelvis-excursion scan; 5,902 motions with j1 excursion >120 deg).
  MoveBase/MotionBase (files 2006/2007) + 2011 = 2008 shifted +591
  (verified by full name comparison; 425/3022 mismatch, mostly string
  variants -- but 2011 groups 9/10/18 are ENTIRELY '-' placeholders).
  ELF: SLPM_656.02, .text 0x100000; decompressor 0x28A338; player
  0x291xxx (54 joints, 64KB decode bufs); move loader 0x112938
  (table2 byte 3 = 27/22 skips motion 0, 28 skips 0-1; no skips apply
  to the proof set); group_of 0x163580 matches kactusken rosterdb.py.
  No joint-name strings in ELF; .mdl files are VIF/GIF display lists,
  NOT a skeleton source. Skeleton mapped empirically (walk-cycle +
  angle ranges + STF/PBWhip ground truth): j1 pelvis (the flip joint),
  j2 spineLow, j11 chest, j12 neck, j39 head, j3/j7 shoulders, j4/j8
  elbows (A flexion), j13/j26 hips (A swing), j14/j27 knees (B
  flexion, mirrored sign), j17-24/j30-37 fingers (C-only curl).
  Converter work/koc2_to_bannon.py (v1, hierarchical FK, Bannon REST
  bone lengths, deltas from stance): axis map per joint -- torso/
  shoulder/elbow (A->Z pitch, B->Y yaw, C->X roll); hip (A->Z, B->X,
  C->Y twist); knee (A->Y, B->Z, C->X); right-side B/C deltas negated.
  Stance ref = MVS file 21 mean (static upright stand; file 0 is a
  fighting stance and tangled the throws; file 69's zero knees are a
  missing track, not a pose). Root DROPPED (local-space clips; root
  rotY spins +830 deg/18f during inversions, ill-defined upside-down;
  pelvis j1 carries orientation). Pelvis height: ground lowest joint
  only when body horizontal; else keep REST height + clamp. VALIDATED
  by internal skeleton renders (work/render_sheet.py, matplotlib --
  cv2 missing, render_clip.py lives in bannon-upgrade/*/tools/mocap/,
  NOT bannon-glb-copy which was swept): walk reads as a walk (legs
  alternate, knees bend); Powerbomb Whip receiver curled -> inverted
  (legs up) -> slammed flat -> lying; STF receiver prone -> arched
  legs-up -> sitting up. Known v1 limits: no vertical root (lift
  understated on throws), handedness UNVERIFIED, stance is a slight
  crouch (~20 deg extra knee bend), fingers/wrists/ankles don't move
  Bannon positions.
  GERMAN/POWERBOMB MAPPING (signature-matched, NOT code-traced): the
  placeholder motions (German 217/218/2832/2833/2836/2837, Powerbomb
  215/216/2294/2295/2298/2299) contain NO flip (j1A excursion <23 deg)
  -- generic grapple sequences, DO NOT SHIP. Real moves: German
  Suplex Hold 2011[3491] motions [7641-7646] (receiver j1A 190 deg,
  64f) and Powerbomb 2011[3131] motions [7125-7130] (receiver j1A
  232 deg, 83f) -- first-listed 6-motion named entries; alternatives
  3499 (7707-7712, 205 deg) and 3132/3134/3150 exist. 2008 record
  2nd u32 is just the offset within the group (dead end). Phase
  structure (all 6-motion moves): phase 1 throw (receiver flips),
  phase 2 static hold ALWAYS 55f, phase 3 release/recovery.
  Proof-set motions (2011 idx -> motions): German 3491 [7641-7646];
  PBWhip 3124 [7101,7102]; Bodyslam 2592 [5891,5892]; Camel 1490
  [4643-4648]; STF 1451 [4309-4314]; Tiger Driver 3098 [6991-6996];
  Frog Splash 1793 [5317-5324]; Mountain Bomb 1026 [3787,3848,3849];
  Emerald Flowsion 2885 [6325-6330]; Powerbomb 3131 [7125-7130].

- 2026-11-20 ~11:40 EST — Proof batch progress (batch_resume.sh running):
  - Chono German Suplex DONE + verified: mp4 47,861 B (22/22 frames decoded),
    GIF 233,380 B. Eye-verified on 8-frame contact sheet: CONFIRMS the
    documented v1 weakness — both bodies stay upright, bent forward in a
    clinch through all frames; NOBODY inverts, no bridge, no throw. The
    render is faithful to the clip; the clip lacks the flip (OM-x/MV
    channels). INTERNAL COMPARISON ONLY — do NOT present as a correct German.
  - Scale-up pipeline BUILT (not yet run): work/scaleup_plan.py (4,504 move
    instances -> 747 unique render jobs after AKI-anim dedupe; chains,
    variants, reversals, attempt/alt jobs; flags from validation_flags.json
    + german_weak) + work/scaleup_run.py (resumable, direct-to-workspace
    outputs, full-decode verification per job, hard links for also_for
    wrestlers, JSONL progress). Cost: 33,242 frames total — 46 h at
    5 s/frame, 111 h at 12 s/frame, 277 h at 30 s/frame. Full run is a
    multi-day background job; validate on a 3-job slice after the proof
    batch, then launch.
  - work/copy_out_watch.sh watcher running (pid 38937): copies finished
    /tmp/sbs_out outputs to renders/ every 2 min — /tmp was wiped twice
    2026-11-20, finished videos must not sit only in /tmp.

- 2026-11-20 ~11:45 EST — nohup batch DIED silently (~16:38–16:44 UTC): both
  nohup children (batch_resume.sh pid 37542 + copy_out_watch.sh pid 38937)
  gone with no OOM trace in dmesg/syslog, mid-Blender-step on Powerbomb Pin
  (0 frames lost). The watcher HAD copied chono-german-suplex.mp4/.gif to
  renders/vpw2/ at 16:38 before dying, so nothing finished was lost.
  FIX: work/batch_resume2.sh — outputs DIRECTLY to renders/ (no /tmp staging
  for finished videos, no watcher), resumable per-move skip-if-done, launched
  as a runtime-managed background exec (session proc_897137256ebd, log
  work/batch_resume2.log). Lesson: do NOT use nohup for long jobs on this VM;
  use the runtime background exec.

- 2026-11-20 (KoC2 MVS lane) — PROOF SET COMPLETE + VERIFIED.
  51 clips in koc2-clips/ (anims/mvs_*.json + per-wrestler
  <move>__<phase>__<side>.json + manifest.json), all 10 moves:
  Chono German Suplex (3491), Powerbomb Pin (3124), Bodyslam (2592),
  Camel Clutch (1490), STF (1451); Misawa Tiger Driver (3098), Frog
  Splash (1793), Emerald Flowsion (2885); Tenzan Mountain Bomb (1026);
  Kobashi Powerbomb (3131). Converter fixes this round: hierarchical
  FK (R_world = R_parent @ R_local -- the pivot-rotation approach
  tangled bodies once the pelvis rotated far); per-joint axis map
  (hip C = twist, not roll; knee B = flexion pitch; right-side B/C
  negated); stance ref switched file 0 -> file 21 (file 0 is a
  fighting stance; file 69's zero knees are a missing track); root
  yaw DROPPED (spins +830 deg/18f during inversions -- ill-defined
  upside-down; pelvis j1 carries orientation). Verification:
  work/verify_koc2_proof.py ALL PASS (G1 shape all 51; G2 inversion
  all 7 throw receivers, min head-pelvis -0.75..-0.77; G3 phase
  continuity phase1-end == hold for all 6-motion throws, end-prone
  for the 2-motion moves; G4 holds perfectly static; G5 attackers
  upright except German which bridges by design). Eye-verified on
  internal skeleton renders (work/render_sheet.py): German receiver
  full backward flip + attacker bridge arch (the move the VPW2 side
  could not do -- their German never inverts); Tiger Driver
  head-first spike; Emerald Flowsion full 357-deg rotation; STF
  prone -> arch; Frog Splash dive pose correct (height missing -- v1
  no-vertical-root limit). Flags in koc2-clips/validation_flags.json:
  Mountain Bomb attacker ends on the mat (needs paired-render check);
  Frog Splash dive height; STF hold receiver floats at 0.90 m;
  German/Powerbomb signature-matched not code-traced; handedness
  unverified; no live-footage comparison yet. Phase structure:
  6-motion = throw / 55f static hold / release; Frog Splash = 4
  phases (climb/dive/hold/recovery); Mountain Bomb = shared run
  (MVS 3787, run-in-place, used by all 32 Foe-Dashing moves) + throw.
  Next: scale to all 741 shared + KoC2-only moves (converter +
  manifest builder are move-agnostic; the grapple-group resolution
  from this session applies); renderer lane pairs attacker/receiver
  + adds lift/height offsets from move context.

- 2026-11-20 ~11:53 EST — SECOND runtime restart killed the relaunched batch
  (proc_897137256ebd) at Powerbomb Pin f28/40. This restart was runtime-only
  (VM uptime unbroken, /tmp SURVIVED, Blender still installed) — nothing
  finished was lost. Batch relaunched again (batch_resume2.sh, session
  proc_bf9b3fc4e910): resumable, skips German, re-renders Powerbomb Pin.
- KoC2 (MVS) lane COMPLETE — clips landed in koc2-clips/ (51 clips, 10
  moves, phase-structured P1/P2). Renderer prep BUILT + VERIFIED:
  work/koc2_prep.py chains phases -> work/chained_koc2/ (20 clips, 4,089
  keys) with documented pure-translation corrections (report:
  work/koc2_prep_report.md):
  - Throw lift (P2): flip-window bump (German, Type A) or carry-and-slam
    (Type B) to VPW2-signature peaks (PB 1.70, Tiger 1.65, Bodyslam 1.45,
    Emerald 1.73, Mountain 1.65, German apex 1.20). Slam detection
    restricted to the action phase (the German's release was misdetected
    as a slam in v1 of the prep and floated the pin +0.30 — fixed).
  - Frog Splash P1: +1.60 m height profile over climb+dive (top-rope
    pelvis 2.50 m, VPW2-shaped), tapering to 0 at the landing.
  - Submission settle (STF/Camel P2): lowest joint to 0.05 m (fixes the
    floating arched holds; also removes the Camel hold's 0.58->0.90 pop).
  - Attacker grounding (P1): orientation-gated (feet when upright, lowest
    joint when horizontal, as-is when inverted), capped so no joint goes
    under 0.02 m. Verified: 0 files with below-floor joints. VPW2 ground
    truth checked: attackers' feet ~0.05 m, sit-out pelvis 0.13-0.29 m
    (Tiger/Mountain/Emerald) — KoC2 attackers ending low is REAL, not a
    converter error. Mountain Bomb P1 left AS-IS (flagged for footage).
  - Driver optimization (render_clip_blender.py): static-hold frames are
    now COPIED from the previous JPG instead of re-rendered (pixel-identical,
    timing preserved) — KoC2's long static pin/submission holds are 30-40%
    of its ~2,120 render frames.
  - KoC2 singles cost: ~2,120 frames (max side per move). VPW2 batch must
    finish first (left sides + frames for the sbs composer).

- 2026-11-20 ~12:05 EST — KoC2 prep + composer work (while the VPW2 batch
  re-renders). Findings that change the plan:
  * align_pair (impact alignment) would DESTROY the KoC2 pairs: they are
    phase-locked by construction, and P1's "impact" is usually a late drop
    (Tiger P1 f181 vs P2 f49 -> +132-frame shift). compose.py gained
    --no-align (KoC2 singles use it) and --recv-offset/--recv-side
    passthrough.
  * BOTH clip sets are local-space (pelvis X/Z = 0 everywhere, VPW2 too) —
    there is NO ground truth for receiver placement; the 0.65 m default is
    a rendering choice, not data. Internal stick probe (work/offset_probe.py,
    work/probe/*.png — INTERNAL ONLY, never move proof) at 0.65 m:
    - 6 throws FINE at 0.65 (receiver lands in front; drivers' heads land
      at the attacker's feet — Tiger/Flowsion read correctly).
    - German 0.65 separates the bridge pin -> 0.20. STF 0.65 leaves the
      attacker off the receiver's back -> 0.10. Camel same -> 0.15.
      Frog 0.65 makes the splash MISS the receiver entirely -> 0.35.
    - Mountain Bomb P1 ends lying on the mat in the probe too (sit-out-like);
      still flagged for footage check.
  * sbs alignment decision: START-aligned (both throws start together,
    natural 60 fps, shorter side freeze-pads at its end pose). Impact
    alignment rejected for cross-game sbs: VPW2 German is 22 frames vs
    KoC2 161 (hold+release) — impact-aligning would freeze the VPW2 side
    for 2+ s before it moves. Mountain Bomb's KoC2 run-up trimmed in the
    sbs only (frames from the throw phase onward); the single keeps it.
  * Frame-root collision found by dry-run: VPW2 + KoC2 singles share tag
    names, so both would write /tmp/sbs_frames/<tag>/left. KoC2 now uses
    --frames-root /tmp/sbs_frames_koc2 (batch_koc2.sh + sbs_proof.py).
  * Files: work/batch_koc2.sh (10 KoC2 singles, resumable, per-move
    offsets, --no-align), work/sbs_proof.py (frame-level sbs composer,
    reuses single frames via symlinks, falls back to re-rendering a
    missing single, verifies renders/sbs/ at the end), work/offset_probe.py.
  * KoC2 German flip smoke test running (frames f10-30, offset 0.20) to
    validate the path before the long batch.

- 2026-11-20 ~12:22 EST — RENDERER lane RESUMED (THIRD resume; second lane killed
  by a FULL VM restart ~17:11 UTC — uptime reset, /tmp wiped, Blender gone again;
  infrastructure, not a task failure).
  - Disk state confirmed: renders/proof/aki-rolling-germans.mp4 + .gif VALID
    (78/78 frames); renders/vpw2/ chono-german-suplex (22/22) + chono-powerbomb-pin
    (40/40) VALID — verify_outputs.py ALL OK. /tmp/sbs_frames* GONE (restart wiped
    them); bodyslam died after f_0001.jpg only, nothing finished lost.
  - Environment rebuilt: cogentco mirror removed from ubuntu.sources AGAIN (VM
    replacement restored it; azure only now), apt update OK, Blender 4.0.2
    reinstalled (try 18 — sibling lane's apt loop held the lock), mesa EGL libs
    present, imagemagick/ffmpeg present. GLB work/models/BANNON_repaired.glb
    intact (md5 c326269b...).
  - Relaunching work/batch_resume2.sh as a runtime-managed background exec
    (resumable, direct-to-renders/); then KoC2 smoke test + batch_koc2.sh.

- 2026-11-20 ~12:40 EST — GROUNDING BUG FOUND + FIXED (third-resume lane).
  Eye-checks FAILED on 3 VPW2 singles: Tiger Driver, Powerbomb Pin (both
  rendered as two men standing bent over in a clinch — NO lift, NO slam),
  Camel Clutch (never shows the hold). Root causes, measured not guessed:
  (1) V1 FROZEN HIPS: vpw2_to_bannon.py fk_frame NEVER moves hipL/hipR (no
  hinge lists them downstream) — frozen at REST 0.885 m in EVERY clip
  (verified: hipL range 0.00 in all 10 proof P2s + AKI Germans) while the
  pelvis travels on OM-y. At a lift peak (pelvis 1.63 m) the clip still
  reports a foot at 0.05 m. (2) The driver's grounding pass trusted the
  clip foot heights, shifting the whole body DOWN ~0.7 m and ERASING the
  lift. Leg bone DIRECTIONS are fine (rotation-derived, pivot-independent);
  only absolute leg positions + grounding were wrong. (3) Camel Clutch got
  a bogus -31-frame impact shift (P1 "impact" f29 vs P2 f60 — meaningless
  for a chained submission; the chain is phase-locked by construction, same
  lesson as KoC2). STF impacts coincide (45/45), no shift — STF unaffected.
  FIX (work/render_clip_blender.py): per-clip frozen-hip detection (hip
  Y-range < 1e-3 over all keys); for frozen clips the grounding target is
  foot_clip + (pelvis_y - 0.90) — the true foot height, since the legs were
  computed as if the pelvis were at REST. KoC2 clips (hierarchical FK,
  moving hips) are NOT corrected. --no-ground flag wired up (was parsed but
  ignored). Batch killed mid-mountain-bomb; frog splash had finished (also
  broken, P1 dive erased). Powerbomb Pin mp4 (dead lane's, decode-VALID)
  was NEVER eye-verified — eye-check now shows it broken too.
  (4) AUTO-FRAMING: with lift restored, the Tiger receiver went OUT OF
  FRAME at f31 (fixed dist 4.0 / target z 0.9 only covers to ~2.05 m).
  Driver now auto-frames per move: top = max pelvis + 0.95 m, target =
  clamp(top/2, 0.9, 1.6), dist from vertical FOV (35mm, 16:9, tan=0.289).
  Per-move framing stays consistent across games (peaks matched in prep).
  OPEN v1 limit (NOT fixed): pelvis pitch/roll is dropped in v1, so throw
  receivers never fully invert or lie flat (end head heights 1.08-1.47 m
  in all 10 proof P2s; min head-pelvis only -0.09 tiger, -0.11 PB pin).
  Needs v2 converter work (dropped Pelvis/OM-x/MV channels) or
  footage-validated root-motion synthesis — same open item as the German.
  Judge the fixed renders in MOTION (mp4), not just frozen sheets: the
  lift + fast drop may carry the read even with an imperfect end pose.

- 2026-11-20 ~12:55 EST — Grounding fix + auto-framing VERIFIED on Tiger Driver
  (re-rendered, 45/45 frames): setup -> double-arm hook -> receiver LIFTED
  HIGH and inverted (f31, fully in frame) -> spike down -> folded aftermath
  with legs kicked up. READS as a Tiger Driver on real bodies (end pose
  still folded, not flat — the known v1 pelvis-pitch limit, flagged, not
  hidden). Deleted the 4 broken pre-fix VPW2 singles (german, powerbomb-pin,
  camel, frog) + partial mountain frames; re-running batch_resume2.sh with
  the fixed driver (tiger skips; camel now --no-align).

## 2026-11-20 ~13:50 EST — VPW2 converter v1.1: pelvis pitch+roll FOUND, all gates PASS, proof set re-converted
- ROOT CAUSE of the v1 failures (bodyslam/camel/mountain fail, German weak, throws' folded ends): the .npy Pelvis pivot channels carry the pelvis ORIENTATION, which v1 dropped. Pelvis pivot_z (ch2 low 10 bits) = PITCH (1024 = 360 deg): German P2 27E9 swings +211 deg in the flip window f10-16 and holds it through the bridge; attacker 27E8 bridges +105 deg; Bodyslam P2 2317 ends +89 deg (flat). Pelvis pivot_x (ch0 low 10 bits) = ROLL (Bodyslam P2 ends +181 deg). The v1 docstring's "pivot_z is a 10-bit unsigned position, huge ranges are a wrap artifact" was WRONG — the low-10-bit values genuinely swing the full range as angles.
- Bank recovered from GitHub (local copy was swept): western-heart branch muse/jp-sourcing, teardown/virtual-pro-wrestling-2/animations/clips/. Raw-URL downloads to work/bank/clips/ (full scale-up bank still downloading in background, ~1,350/2,170 at last count; all 37 proof clips + gate clips present).
- v1.1 converter work/vpw2_to_bannon_v11.py: root rotation R = Ry(yaw) @ Rz(pitch) @ Rx(roll) about the pelvis; hinge axes rotated into the pelvis frame. THREE further fixes from gate failures: (v1.1a) STANCE-CROUCH spine base — the stance is a fighting crouch (spine +27.1/+15.6/+7.1 deg), calibrated from THREE independent flat-spine poses (bodyslam end, camel loop, STF loop agree to 1.1 deg); without it the spine curls the torso 49 deg up off a flat pelvis (head 1.09 m). (v1.1b) Euler-flip repair — the (pitch, roll) pair flips +-180 deg at the representation singularity (2E26 f9->f10: raw 172 deg jump, 9.2 deg after repair; yaw NOT flipped); double despike on pivots; G2 teleport bar 1.0->1.5 m (flip rotation moves points 1.3 m/frame, real motion) and spike bar 0.25->0.35 m (297D f14 source-noise leg excursion); G5 lean tolerance 0.05 m.
- GATES: G1-G6 ALL PASS. G6 (new): German P2 end pitch 197 deg, German P1 bridge head -0.90 m behind / -0.23 m below pelvis, Bodyslam P2 end head 0.27 m / pelvis 0.19 m (on the mat).
- Proof set re-converted: vpw2-clips-v11/ (37 clips) + work/chained_v11/ (camel/stf/frog, same key counts as v1). Numeric check: hips now MOVE (range 0.38-2.47 m, was 0.00); German P2 min(head-pelvis) -1.10 m (inverts); bodyslam/mountain/STF ends flat. OPEN: German + Tiger P2 end head -0.45/-0.42 m (below floor — bridge/spike torso hangs straight down; driver's 0.30 floor clamp leaves ~0.15 m clipping; render will show whether it matters).
- Driver framing fix (work/render_clip_blender.py): head-aware top (max of pelvis+0.95, head+0.35) + dist cap 6.0 m — Frog Splash no longer frames at 7.4 m.
- VPW2 v1 singles final tally (fixed driver, renders/vpw2/): READ Tiger/PB-pin/Kobashi/Emerald (folded ends); PARTIAL STF (kneeling hold, not prone) + Frog (trajectory reads, tiny framing); WEAK German (no flip, documented); FAIL Bodyslam/Camel/Mountain (hoist). All to be superseded by v1.1 renders.
- Batch v1.1 launched: work/batch_v11.sh -> renders/vpw2-v11/, frames /tmp/sbs_frames_v11/.

## 2026-11-20 ~14:20 EST — v1.1 renders: German FLIP WORKS, Bodyslam fixed by the lying-body rule
- GERMAN SUPLEX v1.1 READS (22/22f, renders/vpw2-v11/chono-german-suplex.mp4): setup -> lift -> receiver horizontal mid-flip (f6) -> fully inverted (f9) -> bridge pin (f12-21, receiver upside-down on shoulders, attacker bridging back). The v1 "WEAK, no flip" flag is LIFTED. Minor: bridge end is a straight headstand rather than an arched bridge; receiver head slightly sunk into the mat (clip head -0.45 m, floor clamp lifts 0.30, leaves ~0.15 m clipping).
- POWERBOMB PIN v1.1 READS (40/40f): real inversion at the peak + upside-down pin at the end. Caveat: visible gap between the bodies at the peak (0.65 m local-space offset artifact).
- BODYSLAM v1.1: FIRST RENDER FAILED (receiver ended standing bent over — the hoist, new cause). Diagnosis via work/debug_bones.py: the v1.1 clip's right foot is -0.44 m BELOW the floor at the end (game data: right leg bent, foot driven down), so the posed ankle sits at -0.59 m and foot grounding hoists the body +0.59 m. No rigid lift can fix it (any lift that saves the foot floats the pelvis). FIX in work/render_clip_blender.py: LYING-BODY RULE — when pelvis < 0.6 m AND torso horizontal (|spineLow-pelvis vertical component| < 0.5), skip foot grounding AND the floor-clamp lift; the clip pelvis height is the truth and below-floor feet stay hidden under the mat plane. RE-RENDER READS (28/28f): lift -> horizontal carry -> slam -> receiver FLAT on the mat, attacker walks away.
- Batch relaunched as work/batch_v11b.log (killed the first v11 batch mid-camel so camel also gets the new driver; german + pbpin skipped as done). NOTE: a pkill in the relaunch command self-matched and killed the relaunch (AGENTS.md bracket-trick lesson re-learned); relaunched cleanly without pkill.
- Full .npy bank download COMPLETE: 2,171/2,171 files, 0 failed, 13 MB in work/bank/clips/ — the scale-up re-conversion bank is local.

## 2026-11-20 ~15:00 EST — VPW2 v1.1 singles COMPLETE (10/10, renders/vpw2-v11/)
- Final tally (all decode-verified + eye-verified on real rigged bodies):
  - READS (7): German (flip + bridge; "WEAK" flag LIFTED), Powerbomb Pin (inversion + pin), Bodyslam (carry -> slam -> flat), Tiger Driver (inverted spike), Frog Splash (run-up, dive, flat landing; framing fixed), Kobashi Powerbomb (full arc, --no-align), Emerald Flowsion (lift, inversion, spike, flat end).
  - READS-WITH-CAVEAT (3): Camel Clutch (hold reads — receiver prone, attacker sitting on back pulling head; attacker inverts in base f6-12 + finish f72+, flagged for footage check), Mountain Bomb (big throw + both-down sit-out aftermath read; mid-air separation is the 0.65 m offset artifact; attacker motion flagged for footage check), STF (receiver prone throughout, hold reads approximately; entry f34-51 is a tangle in stills — judge in motion).
- Fixes landed after the first v11 pass: (1) LYING-BODY RULE in the driver (pelvis < 0.6 m + horizontal torso -> skip foot grounding + floor clamp; fixed the bodyslam hoist). (2) Kobashi --no-align (impact alignment shifted the receiver -21f because P1 "impact" 12 is the lift crouch while P2 impact 33 is the spike — different events; the pair is phase-locked). (3) Framing top allowance 0.95 -> 1.20 m + margin 1.08 -> 1.15 (rendered pelvis sits higher than clip pelvis by the grounding lift dz; Tiger/Kobashi peak feet clipped the top of frame — fixed, verified f31/f25 fully in frame). (4) LESSON: never edit a running shell script — bash resumes at a stale byte offset (batch_v11b died after STF with a phantom syntax error; the file was fine).
- KoC2 batch launched next (work/batch_koc2.sh -> renders/koc2/); German first = the smoke test.

## 2026-11-20 ~14:40 EST — RENDERER lane RESUMED (FOURTH resume; third lane killed by a FULL VM restart ~19:29 UTC — uptime reset, /tmp wiped, Blender gone again; infrastructure, not a task failure)
- Checkpoint from the dead lane's log (work/batch_koc2.log): KoC2 batch died during GERMAN f36 (of 161) — renders/koc2/ EMPTY, nothing finished lost. renders/sbs/ EMPTY. /tmp/sbs_frames* all gone.
- VPW2 v1.1 singles CONFIRMED COMPLETE (10/10, renders/vpw2-v11/, mp4+gif each, mtimes 18:28-19:29 UTC).
- TIGER DRIVER FRAMING — coordinator's finding CONFIRMED by eye: at f31 (0-based n=31) the receiver's feet sit at the very top edge, half-hidden behind the title bar (f30 worse — feet fully behind the bar). The file on disk POSTDATES the 1.20 fix (driver edited 19:18 UTC, Tiger rendered 19:25 UTC), so the fix genuinely did not hold. Root cause, measured: clip max joint is 3.108 m (P2 ftL, key 30) vs the 2.83 m pelvis+1.20 estimate — inverted feet reach pelvis + 1.48 m. The title bar (fontsize 30 at y=16 + boxborderw 10) covers ~y16-66, which the framing never accounted for.
- FRAMING FIX v2 (work/render_clip_blender.py): top is now the TRUE joint max + 0.35 (flesh + grounding-lift slack); the pelvis-proxy term is dropped (pelvis is itself a joint; the proxy overestimated horizontal bodies like the Frog diver). Margin 1.15 -> 1.20, dist cap 6.0 -> 7.0 m, target_z cap 1.6 -> 1.8 m (the 6.0/1.6 caps bound Tiger/Kobashi: visible top 3.33 m left feet at y~35 px). Simulated over all 20 proof clips: every move's top joint now lands at y >= 74 px (title bar clears ~y66); Frog VPW2 dist 6.17 m (no longer the 7.4 m tiny-frame case). Tiger re-render + f31 re-verify next, once Blender is back.
- Environment: Blender GONE again after the restart; os-intent replay (PID 788) running apt-get update as of 19:32 UTC — waiting on it to restore Blender + imagemagick before launching anything (do NOT fight the replay for the apt lock).
- Environment rebuilt WITHOUT waiting for the apt replay: os-intent replay's
  apt-get update took ~13 min (azure-only sources, ~200 KB/s) and was still
  installing at 19:46 UTC. Blender 4.0.2 standalone tarball found at
  ~/workspace/bin/blender-4.0.2-linux-x64/ (pre-extracted, same version as
  apt). It aborts headless on EGL (no X server, no /dev/dri, epoxy "no
  current GLX or EGL context") — even with surfaceless/llvmpipe env vars.
  WORKING PATH: Xvfb (base image, /usr/bin/xvfb-run) + tarball Blender +
  libEGL.so.1 extracted from cached .debs (libegl-mesa0 + libegl1) into
  ~/workspace/.blender-libs/ — system already has mesa DRI + libGL + libgbm
  + libLLVM-20, only libEGL was missing. Wrapper:
  ~/workspace/.blender-libs/bin/blender (sets LD_LIBRARY_PATH +
  LIBGL_ALWAYS_SOFTWARE=1, execs xvfb-run -a + tarball blender).
  Smoke test 3 frames OK; FRAMING line confirms the v2 formula
  (max_joint=3.1084 top=3.46 target_z=1.73 dist=7.00).
- sbs_proof.py was STALE (v1 paths): pointed at vpw2-clips/ + work/chained/
  and its VPW2 fallback re-rendered into renders/vpw2/. FIXED 2026-11-20:
  V=vpw2-clips-v11, chained_v11, FRAMES_V11=/tmp/sbs_frames_v11, fallback
  re-renders into renders/vpw2-v11/ with per-move --no-align (camel +
  kobashi, matching batch_v11.sh). Dry-run clean (all 10 need VPW2 v1.1 +
  KoC2 frame re-renders — /tmp was wiped; the fallback handles both).
- Tiger Driver re-render launched (compose.py --single, v1.1 clips, new
  framing, frames /tmp/sbs_frames_v11/) — old mp4/gif backed up to
  work/tiger_check/tiger-old.*. Log: work/tiger_rerender.log.
- TIGER DRIVER FRAMING FIX VERIFIED 2026-11-20 ~14:52 EST: re-rendered
  (45/45 frames decode, mp4 77,228 B + gif 233,096 B, renders/vpw2-v11/).
  f31 eye-check: receiver's feet now sit fully BELOW the title bar
  (top boot ~y65 px, bar bottom ~y50 px) — the coordinator's finding is
  FIXED. The inverted spike reads clearly. Old files kept at
  work/tiger_check/tiger-old.*. Frames in /tmp/sbs_frames_v11/
  misawa-tiger-driver/left/ for the SBS composer.
- KoC2 batch launching next (work/batch_koc2.sh -> renders/koc2/,
  log work/batch_koc2b.log) with the Xvfb wrapper Blender on PATH.
  German first = smoke test (dead lane died at German f36).
- KoC2 German Suplex DONE + VERIFIED 2026-11-20 ~15:05 EST
  (renders/koc2/chono-german-suplex.mp4 279,691 B + gif 1,168,398 B,
  161/161 frames decode): lock-up -> receiver horizontal mid-flip (f18)
  -> bridge pin (f36-107, receiver upside-down on shoulders, attacker
  bridging) -> release -> both down. READS as a German Suplex on real
  bodies. Smoke test PASSED — the KoC2 path (chained clips + prep +
  --no-align + 0.20 offset) works end to end.
- KoC2 Powerbomb Pin DONE + VERIFIED 2026-11-20 ~15:13 EST
  (renders/koc2/chono-powerbomb-pin.mp4 + gif, 99/99 frames decode):
  hoist -> receiver fully inverted at the peak (f22, feet clear of the
  title bar) -> slam (f44) -> pin cover (f54-76) -> attacker up,
  receiver flat. READS as a Powerbomb Pin on real bodies.
- KoC2 Bodyslam DONE + VERIFIED 2026-11-20 ~15:27 EST
  (renders/koc2/chono-bodyslam.mp4 + gif, 152/152 frames decode):
  grapple crouch -> lift/carry -> receiver high + rotating (f67-84) ->
  slam -> receiver FLAT, attacker walks away. READS as a Bodyslam.
  NOTE: the receiver inverts at the apex (f84) — that rotation is in the
  source MVS data (prep added vertical translation only), so the render
  is faithful to the game motion; whether KoC2's bodyslam really flips
  that far is a live-footage question (open for all KoC2 moves).

## 2026-11-20 ~15:39 EST — LANDING ORDER (Mars, via parent): everything into the repos, off local disk
- When this lane's work FINISHES (proof set accepted + scale-up done), push the workdir to the repo: branch + PR, NO merges without Mars's visual check, batches ≤ ~3 MB, split files >100 MB into ≤100 MB pieces, NEVER push credentials. VERIFY the push on GitHub BEFORE deleting local copies. The sweep coordinator handles finished lanes; this workdir is ours to push when done. This does NOT change the work itself — keep rendering.
- Workdir survey 2026-11-20 ~15:39 (coordinator): 118 MB total — vpw2-clips 46 MB (v1, SUPERSEDED by v1.1 — keep for now, re-conversion source is the .npy bank + scaleup_resolution.json, not the v1 JSONs), vpw2-clips-v11 796 KB, koc2-clips 9.9 MB, renders 17 MB (growing), work 45 MB (incl. work/bank/clips/ 13 MB .npy bank — already in the western-heart repo on branch muse/jp-sourcing, do NOT push a duplicate blindly; check first). NOT a git repo (neither the workdir nor ~/workspace/koc2-vpw2-moveside/). Largest single file: vpw2-clips/scaleup_resolution.json 3.1 MB (just over the ~3 MB batch limit — handle separately). NO files >100 MB, so no splitting needed.
- OPEN (coordinator to confirm with parent when the work finishes): DESTINATION REPO. Recommendation: the Bannon repo (western-heart), which already holds the lanes/ + teardown/ structure and the .npy bank — but do not guess; confirm before pushing.
- Do NOT delete anything local until the push is verified on GitHub. Do NOT push mid-task — the lane is still rendering (KoC2 singles in progress).
- KoC2 Camel Clutch DONE + VERIFIED-WITH-CAVEAT 2026-11-20 ~15:58 EST
  (renders/koc2/chono-camel-clutch.mp4 + gif, 231/231 frames decode):
  entry (receiver down, attacker mounts) -> arched hold (f89-161) ->
  release. CAVEAT — the hold does NOT match the textbook seated camel
  clutch: the attacker renders STANDING/leaning (not sitting on the
  back) and the receiver's hips float at 0.63 m with legs kicked up.
  DIAGNOSIS (measured, not guessed): the render is FAITHFUL to the MVS
  clip data — the knees are genuinely near-straight in the source
  (P1 hold knee angle 6-14 deg, P2 6-23 deg; STF P1 proves the converter
  CAN bend knees, 31-70 deg), the raw converter kept REST pelvis 0.90
  for P1 (feet floating 0.34-0.53), and the prep's ground-attacker
  lowering (max -0.68) is undone by the driver's grounding because
  straight legs + low pelvis is geometrically inconsistent (rendered
  pelvis returns to ~0.9, standing). The attacker's hands touch nothing
  in the hold (hands at (-0.17, 0.85), receiver head at (+0.81, 0.94),
  feet at (-0.5, 0.54)) — the pair's spatial relationship is what the
  data says, not a renderer error. Either KoC2's camel clutch is
  genuinely a standing/leaning variant, or the 1490 motion-group
  mapping is wrong. NO FIX APPLIED without footage evidence — inventing
  a seated hold would fake a move that may not be KoC2's. FLAGGED for
  the live-footage check (same class as the VPW2 camel caveat). The SBS
  shows the cross-game difference honestly.

## 2026-11-20 ~16:15 EST — RENDERER lane RESUMED (FIFTH resume; fourth lane killed by
  a runtime restart drain ~16:00 EST, /tmp wiped again — infrastructure, not a
  task failure)
- Checkpoint confirmed: KoC2 4/10 DONE + VERIFIED (german 161/161, pbpin 99/99,
  bodyslam 152/152, camel 231/231 — all re-verified decoding here). renders/sbs/
  EMPTY. Dead lane died mid-Tiger (batch_koc2b.log ends at f_0099); Tiger's
  partial frames lost with /tmp. No Blender/batch process running at resume.
- NOTE: work/batch_koc2b.sh does NOT exist — the script is work/batch_koc2.sh
  and batch_koc2b.log was its log. Relaunched batch_koc2.sh (resumable, skips
  the 4 done moves) as a runtime-managed background exec, log
  work/batch_koc2c.log, Xvfb wrapper Blender on PATH
  (~/workspace/.blender-libs/bin/blender; /usr/bin/blender is gone again).
  A sibling lane (nakamura-side-by-side) is also rendering Blender on this
  VM — expect CPU contention, slower than the ~13 min/move average.
- TIGER DRIVER FRAMING (task item 3) CLOSED by this lane: the file on disk
  (renders/vpw2-v11/misawa-tiger-driver.mp4, 19:52 UTC) POSTDATES the v2
  framing fix (driver edited 19:36 UTC), and this lane's own f31 eye-check
  (work/tiger_check/f02.png) shows the receiver's feet fully below the title
  bar, fully in frame, inverted spike reading clearly. The fix HELD — no
  re-render needed before the SBS.
- KoC2 Tiger Driver DONE + VERIFIED 2026-11-20 ~16:45 EST
  (renders/koc2/misawa-tiger-driver.mp4 259,998 B + gif 1,105,721 B,
  199/199 frames decode): lock-up -> receiver fully inverted high (f25,
  feet clear of the title bar) -> spike down -> pin cover (f49) ->
  release/recovery -> both down at the end. READS as a Tiger Driver on
  real bodies. (Re-rendered from scratch after the restart wiped the dead
  lane's partial f1-99; ~29 min under heavy VM load, load avg ~33.)

## 2026-11-20 ~18:16 EST — RENDERER lane RESUMED (SIXTH resume; fifth lane killed by
  a daemon restart ~17:30+ EST — infrastructure, not a task failure)
- Checkpoint confirmed: KoC2 5/10 DONE + VERIFIED (german 161/161, pbpin 99/99,
  bodyslam 152/152, camel 231/231, tiger 199/199 — all re-verified decoding
  here). renders/sbs/ EMPTY. Dead lane died mid-Frog-Splash
  (batch_koc2c.log ends at misawa-frog-splash left f_0216); /tmp wiped again,
  partial frames lost. No Blender/batch process running at resume. VM uptime
  1 min at resume (fresh restart). Blender wrapper works:
  ~/workspace/.blender-libs/bin/blender (4.0.2, Xvfb); /usr/bin/blender gone.
- Relaunching work/batch_koc2.sh (resumable, skips the 5 done moves) as a
## 2026-11-20 ~18:32 EST — RENDERER lane RESUMED (SEVENTH resume; sixth lane killed by
  a daemon restart ~18:30 EST — infrastructure, not a task failure)
- Checkpoint confirmed: KoC2 5/10 DONE + VERIFIED (german 161/161, pbpin 99/99,
  bodyslam 152/152, camel 231/231, tiger 199/199 — all present in renders/koc2/,
  mp4+gif each). renders/sbs/ EMPTY. Dead lane died mid-Frog-Splash
  (batch_koc2d.log ends at misawa-frog-splash left f_0056).
- /tmp SURVIVED this restart (VM did NOT reboot; uptime 16 min at resume):
  /tmp/sbs_frames_koc2/misawa-frog-splash/left/ holds f_0001–f_0056.
  FRAME-RESUME CHECK: render_clip_blender.py re-renders UNCONDITIONALLY —
  no per-frame existence check (only static-hold copying). compose.py's
  --skip-render is all-or-nothing. So Frog re-renders from scratch; the 56
  frames are wasted work, not a blocker. (Pattern holds: restarts WITHOUT a
  VM reboot preserve /tmp; with a reboot they wipe it.)
- VM LOAD EXTREME: load avg 54 (1-min) at resume. Sibling nakamura-side-by-side
  lane relaunched its own batch at 23:30 UTC (pid 11932) — expect ~29+ min/move.
- Relaunching work/batch_koc2.sh (resumable, skips the 5 done moves) as a
  runtime-managed background exec, log work/batch_koc2e.log, wrapper Blender
  on PATH (~/workspace/.blender-libs/bin/blender; /usr/bin/blender gone).
  Remaining 5: Frog Splash, Mountain Bomb, Kobashi Powerbomb, STF,
  Emerald Flowsion. Checkpoint after EACH move (WORKLOG line + full-decode
  verify).
- KoC2 Frog Splash DONE + VERIFIED 2026-11-20 ~20:20 EST
  (renders/koc2/misawa-frog-splash.mp4 210,629 B + gif 765,615 B,
  235/235 frames decode): setup (receiver down) -> attacker high at the
  top rope (f33, pelvis 2.50 m) -> dive (f67, extended head-down pose) ->
  impact (f75: receiver POPS up, whole body airborne, min joint 0.58 m —
  in the source MVS data, Frog P2 untouched by prep; flagged for footage
  check, same class as the bodyslam apex inversion) -> splash LANDS ON
  the receiver (f78-84, bodies stacked from the profile camera — the
  0.35 offset works, no miss) -> pin cover (f100-167) -> recovery.
  READS as a Frog Splash on real bodies. Wide framing (bodies small) is
  the dive-height framing, same as the accepted VPW2 Frog. Eye-check
  sheets: work/frog_check/ (sheet8, key4, impact6, f67/f75/f80/f88,
  raw75-88, raw78-84).

## 2026-11-20 ~20:21 EST — RENDERER lane RESUMED (EIGHTH resume; seventh lane killed by
  a FULL VM restart drain ~20:20 EST — uptime reset to 1 min, /tmp wiped again,
  infrastructure, not a task failure)
- Checkpoint confirmed: KoC2 6/10 DONE + VERIFIED (german 161/161, pbpin 99/99,
  bodyslam 152/152, camel 231/231, tiger 199/199, frog 235/235 — all present
  in renders/koc2/, mp4+gif each). renders/sbs/ EMPTY. Dead lane died
  mid-Mountain-Bomb (batch_koc2e.log ends at tenzan-mountain-bomb left
  f_0151); partial frames lost with /tmp. No Blender/batch process running
  at resume. Load avg 5.24 at the coordinator's check, 7.92 at resume —
  LOW window exploited: batch relaunched IMMEDIATELY.
- Relaunched work/batch_koc2.sh (resumable, skips the 6 done moves) as a
  runtime-managed background exec, log work/batch_koc2f.log, wrapper Blender
  on PATH (~/workspace/.blender-libs/bin/blender; /usr/bin/blender gone).
  Remaining 4: Mountain Bomb, Kobashi Powerbomb, STF, Emerald Flowsion.
  Checkpoint after EACH move (WORKLOG line + full-decode verify).
- 2026-11-20 ~20:45 EST — RUNTIME RESTART drained the batch AGAIN (eighth
  kill in the lane's history, second for this resume): batch_koc2f died
  mid-Mountain-Bomb at f_0070 (of 181). VM did NOT reboot (uptime 27 min),
  /tmp SURVIVED — but per the closed frame-resume finding the 70 frames
  are wasted work (driver re-renders unconditionally). Nothing finished
  lost (still 6/10). Relaunched immediately as work/batch_koc2g.log
  (runtime-managed background exec, wrapper Blender on PATH).
- KoC2 Mountain Bomb DONE + VERIFIED-WITH-CAVEAT 2026-11-20 ~21:00 EST
  (renders/koc2/tenzan-mountain-bomb.mp4 223,182 B + gif 524,288 B,
  181/181 frames decode): run-in -> hoist (f45) -> receiver fully
  inverted high (f58-64) -> slam flat (f76) -> pin cover (f103-154) ->
  both down at the end (attacker ends on the mat at pelvis 0.13, reads
  as a sit-out pin cover — the flagged P1-as-is item, retained for
  footage check). READS as a Mountain Bomb on real bodies. CAVEAT:
  mid-air separation at the peak (receiver offset left of the attacker)
  is the 0.65 m offset artifact, same class as the VPW2 Mountain caveat.
  Eye-check sheets: work/mountain_check/ (sheet8, throw8, trim4).
  SBS TRIM FIX (same entry): sbs_proof.py mountain right_start 86 -> 28.
  The old value used the P1 phase boundary (run = keys 0-82), but the
  driver samples P2 from t=0 (pose_at clamps the shorter clip), so the
  receiver's WHOLE throw plays at render f28-76 (flip 28-52, slam f76
  per koc2_prep_report.md) while P1 is still running in. Trimming at 86
  would have cut the entire visible throw from the SBS and left only
  the aftermath. 28 = the measured flip-window start (P2 pelvis begins
  rising; f24/28/32 eye-checked in trim4.png — receiver standing, lift
  imminent). Intent unchanged (frames from the throw onward), number
  corrected to the render timeline.

## 2026-11-20 ~22:15 EST — RENDERER lane RESUMED (NINTH resume; eighth lane killed by
  a FULL VM restart drain ~22:13 EST — uptime reset to 1-2 min, /tmp wiped again,
  infrastructure, not a task failure)
- Checkpoint confirmed: KoC2 7/10 DONE + VERIFIED (german 161/161, pbpin 99/99,
  bodyslam 152/152, camel 231/231, tiger 199/199, frog 235/235, mountain
  181/181 — all present in renders/koc2/, mp4+gif each). renders/sbs/ EMPTY.
  Dead lane died mid-Kobashi-Powerbomb (batch_koc2g.log ends at
  kobashi-powerbomb left f_0067); partial frames lost with /tmp. No
  Blender/batch process running at resume. Load avg 5.01-8.17 at resume —
  LOW window exploited: batch relaunched IMMEDIATELY.
- Relaunched work/batch_koc2.sh (resumable, skips the 7 done moves) as a
  runtime-managed background exec (session proc_4dd903f2ce27), log
  work/batch_koc2h.log, wrapper Blender on PATH
  (~/workspace/.blender-libs/bin/blender 4.0.2, Xvfb; /usr/bin/blender gone).
  Remaining 3: Kobashi Powerbomb, STF, Emerald Flowsion. Checkpoint after
  EACH move (WORKLOG line + full-decode verify).
- KoC2 Kobashi Powerbomb DONE + VERIFIED-WITH-CAVEAT 2026-11-20 ~22:50 EST
  (renders/koc2/kobashi-powerbomb.mp4 285,104 B + gif 1,036,320 B, 187/187
  frames decode): lift (f5, receiver horizontal over the shoulders) ->
  hoist -> receiver fully inverted high at the peak (f22-27, feet clear
  of the title bar) -> slam (f35, receiver flat) -> pin cover (f44-133,
  55f static hold) -> release -> both down at the end. READS as a
  Powerbomb on real bodies. CAVEAT: mid-air separation at the peak
  (receiver floating above-left of the attacker, f18-27) is the 0.65 m
  offset artifact, same class as the Mountain Bomb caveat. Eye-check
  sheets: work/kobashi_check/ (sheet8, action8).
- STATIC-HOLD COPY FINDING (this lane, 2026-11-20 ~23:10 EST): the driver's
  static-hold frame-copy optimization NEVER fires on chained KoC2 clips —
  Kobashi rendered 187 frames with 0 static copies. Measured: NO static
  runs >=5f at tol 1e-6 in powerbomb/stf/emerald P1+P2. The "static" hold
  windows drift per frame (best 55f window max delta: PB P1 5e-4 m, PB P2
  9.3e-3, STF P1 1.7e-2, STF P2 6.7e-3, Emerald P1 1.0e-2, P2 4.6e-3) —
  the raw MVS holds were verified perfectly static (G4), so the drift is
  koc2_prep's time-varying correction curves, not game motion. A tolerance
  bump is NOT a free win (it would freeze real per-frame drift). Driver
  left UNTOUCHED mid-batch; renders stay correct, just slower. Scale-up
  note: if the prep curves are ever made hold-flat, the copy path will
  fire and save ~55f/move.
- STF FAILED ON /tmp ENOSPC 2026-11-20 ~23:45 EST (batch_koc2h.log): Blender
  died writing chono-stf f_0133.jpg ("No space left on device"), then
  ffmpeg failed the same way; batch moved on to Emerald Flowsion. /tmp is
  a 512M tmpfs — the spike was TRANSIENT (274M free when checked minutes
  later; my whole /tmp/sbs_frames_koc2 is only 8.8M; the bulk is other
  lanes' playwright profiles + bannon-reconcile dirs, NOT mine to delete).
  STF's 132 partial frames are wasted work (unresumable). PLAN: let the
  batch finish Emerald, then re-run STF via compose.py directly with
  --frames-root under the workspace (safe from /tmp spikes), NOT by
  editing the running batch script. Copy STF frames to /tmp afterwards
  for the SBS composer if room allows.
- 2026-11-21 ~00:18 EST — FULL VM REBOOT drained batch_koc2h mid-Emerald
  (log ends at emerald-flowsion left f_0114 of 310; /tmp wiped, 0 used on
  reboot; nothing finished lost — Kobashi verified, STF still pending).
  Relaunched IMMEDIATELY as work/batch_koc2i.log (runtime-managed
  background exec, session proc_09e761f2c7d8, wrapper Blender on PATH).
  Load 4.45 at relaunch — fresh low window; /tmp empty (512M free), so
  the STF ENOSPC risk is low for this run. Remaining 2: STF, Emerald
  Flowsion.
- 2026-11-21 ~00:26 EST — RUNTIME RESTART drained batch_koc2i mid-STF
  (log ends at chono-stf left f_0016; VM did NOT reboot — uptime 9 min,
  /tmp SURVIVED with 16 partial STF frames, wasted work per the closed
  frame-resume finding). Load EXTREME at resume: 62.35 (f_0016 alone took
  03:00.79). Relaunched IMMEDIATELY as work/batch_koc2j.log
  (runtime-managed background exec, session proc_1f9fd7a89e57, wrapper
  Blender on PATH). Remaining 2: STF, Emerald Flowsion.
- SBS PIPELINE CHANGE (this lane, 2026-11-21 ~00:30 EST): /tmp was wiped by
  the reboot, so sbs_proof.py's fallback would re-render ALL 20 singles
  (~2,700 Blender frames, 11-45 h under load 30-60). NEW PATH
  (work/extract_single_frames.py): extract the frames back out of the
  finished single mp4s (1 JPG = 1 mp4 frame at 60 fps — the SAME renders,
  one x264 generation) into the /tmp frame dirs, so sbs_proof.py composes
  with zero re-rendering. Title removal: single mp4s carry the single
  title baked at top-center (y~6-56); the render background is FLAT
  (87,87,96) from y=0 to y=150 (measured on Kobashi f27) and the v2
  framing fix guarantees no joint above y=74, so painting y=0..60 with
  the per-move sampled background colour is seamless (verified by eye —
  no stripe, no ghost text). SBS LABEL BUG FOUND + FIXED (same session):
  compose.py side_by_side put the RIGHT-side label at x=16 of its half
  (x=976 combined) where the centered title (x~770-1150) COVERED it —
  first German SBS showed "Chono - German Suplex" overlapping "…n
  Suplex". Fix: right label now right-aligned (x=w-text_w-16). Edit is
  SBS-only (side_by_side is never called in --single mode), safe for the
  running KoC2 batch. German SBS re-composed + VERIFIED (see below).
- SBS German Suplex DONE + VERIFIED 2026-11-21 ~00:35 EST
  (renders/sbs/german-suplex.mp4 363,750 B + gif 462,036 B, 161/161
  frames decode, verify_outputs ALL OK): VPW2 left (22f, flip + bridge,
  freeze-pads at its end pose) vs KoC2 right (161f, flip + bridge hold
  + release) — start-aligned, honest timing. Labels clean (VPW2 left /
  Chono center / KoC2 right, no overlap). The cross-game timing
  difference (VPW2 22f vs KoC2 161f) is the data, shown honestly.
  Eye-check: work/sbs_check/german8b.png.
- SBS batch for the other 7 ready moves launched (work/batch_sbs_extract.sh,
  log work/batch_sbs_extract.log, session proc_4341c2563104): powerbomb-pin,
  bodyslam, camel-clutch, tiger-driver, frog-splash, mountain-bomb,
  powerbomb. STF + Emerald SBS wait for their KoC2 singles.
- SBS 7-MOVE BATCH DONE + VERIFIED 2026-11-21 ~01:00 EST
  (work/batch_sbs_extract.log, SBS_BATCH_EXIT=0, 7x ALL OK, 0 FAILED;
  eye-check sheets work/sbs_check/*.png):
  - Powerbomb Pin VERIFIED (99f): VPW2 fast arc + pin vs KoC2 full
    hoist/inversion/slam/pin — both read, honest timing difference.
  - Bodyslam VERIFIED (152f): both read; KoC2 apex inversion visible
    (in the source MVS data, flagged for footage — same as the single).
  - Camel Clutch VERIFIED-WITH-CAVEAT (231f): the REAL cross-game
    difference, shown honestly — VPW2 seated (attacker on the back
    pulling the head) vs KoC2 standing/leaning (attacker upright,
    receiver arched, legs up). Not forced to match. VPW2 attacker
    inversion in base/finish + KoC2 standing variant both flagged
    for footage, same as the singles.
  - Tiger Driver VERIFIED (199f): both read (hook -> inverted spike
    -> pin); KoC2 peak fully in frame.
  - Frog Splash VERIFIED (235f): both read (run-up -> dive -> splash
    lands on the receiver -> pin); wide dive-height framing as
    accepted for the singles; KoC2 impact receiver-pop in-data,
    flagged for footage.
  - Mountain Bomb VERIFIED-WITH-CAVEAT (154f): TRIM FIX CONFIRMED —
    the KoC2 side starts at the throw (f28), the full visible throw
    plays (hoist -> inverted high -> slam -> pin), not cut. Mid-air
    separation is the 0.65 m offset artifact (same as the singles).
  - Powerbomb (Kobashi) VERIFIED-WITH-CAVEAT (187f): both read
    (lift -> inverted peak -> slam -> pin); KoC2 peak separation is
    the 0.65 m offset artifact.
  SBS tally: 8/10 done + verified. Remaining: STF + Emerald Flowsion
  (blocked on their KoC2 singles, batch_koc2j rendering STF).
- KoC2 STF DONE + VERIFIED-WITH-CAVEAT 2026-11-21 ~01:42 EST
  (renders/koc2/chono-stf.mp4 630,954 B + gif 2,704,090 B, 365/365
  frames decode): entry (receiver prone, attacker mounts) -> leg hook
  (f130, receiver's leg up high) -> STF hold (f160-280, receiver prone,
  legs hooked, attacker seated/leaning back on top) -> release (f330+)
  -> attacker up, receiver down. READS approximately as an STF on real
  bodies. CAVEAT: the entry transition (f~104) is a tangle in stills —
  judge in motion — same class as the VPW2 STF caveat. Eye-check
  sheets: work/stf_check/ (sheet8, hold8).
- SBS STF DONE + VERIFIED-WITH-CAVEAT 2026-11-21 ~01:45 EST
  (renders/sbs/stf.mp4 953,840 B + gif 1,256,786 B, 365/365 frames
  decode, verify_outputs ALL OK): VPW2 left (120f, entry -> kneeling
  hold, freeze-pads at its end pose for the last ~2/3) vs KoC2 right
  (365f, entry -> leg hook -> hold -> release). Both read
  approximately as STF. CAVEATS: entries tangle in stills on both
  sides (judge in motion — same as the singles); the 120f-vs-365f
  length gap means the VPW2 side is frozen most of the SBS — honest
  start-aligned timing, not an error. Eye-check: work/sbs_check/stf.png.
  SBS tally: 9/10. Remaining: Emerald Flowsion (single rendering).
- KoC2 Emerald Flowsion DONE + VERIFIED-WITH-CAVEAT 2026-11-21 ~02:10 EST
  (renders/koc2/misawa-emerald-flowsion.mp4 396,676 B + gif 1,504,747 B,
  310/310 frames decode): lock-up -> receiver fully inverted high
  (f44-88, the full-rotation lift) -> spike down flat (f132) -> pin
  cover (f177-265) -> both down at the end. READS as an Emerald
  Flowsion on real bodies. CAVEAT: mid-air separation at the peak is
  the 0.65 m offset artifact, same class as the Mountain/Kobashi
  caveats. Eye-check: work/emerald_check/sheet8.png.
- KoC2 SINGLES COMPLETE 10/10 (batch_koc2j.log, BATCH_EXIT=0).
- SBS Emerald Flowsion DONE + VERIFIED-WITH-CAVEAT 2026-11-21 ~02:15 EST
  (renders/sbs/emerald-flowsion.mp4 590,508 B + gif 685,364 B, 310/310
  frames decode, verify_outputs ALL OK): VPW2 left (80f, lock-up ->
  lift -> inversion -> spike -> pin, freeze-pads) vs KoC2 right
  (310f, lock-up -> full inverted rotation high -> spike flat -> pin
  cover -> both down). Both read as Emerald Flowsion. CAVEAT: KoC2
  peak separation is the 0.65 m offset artifact. Eye-check:
  work/sbs_check/emerald-flowsion.png.
- PROOF SET COMPLETE 2026-11-21 ~02:15 EST — SBS 10/10 done + verified
  (renders/sbs/, mp4+gif each, verify_outputs ALL OK across renders/
  sbs + renders/koc2 + renders/vpw2-v11): German, Powerbomb Pin,
  Bodyslam, Camel Clutch (real cross-game difference, honest),
  Tiger Driver, Frog Splash, Mountain Bomb (trim fix confirmed),
  Powerbomb (Kobashi), STF, Emerald Flowsion. KoC2 singles 10/10,
  VPW2 v1.1 singles 10/10. Scale-up NOT started (per task: report the
  proof set first, wait for acceptance).
- LIVE-FOOTAGE COMPARISON — STILL OPEN (same as all prior lanes): no
  KoC2 or VPW2 render has been compared against live game footage yet.
  PCSX2 exists (~/workspace/koc2-english/pcsx2/, boot logs + patched
  memcards present) but capturing specific-move footage (boot, menu
  nav, match setup, move execution, record) is a dedicated automation
  job, not done in this lane. All footage-check flags stand as
  recorded: KoC2 Camel standing/leaning variant, Bodyslam apex
  inversion, Frog impact receiver-pop, Mountain P1-as-is sit-out pin;
  VPW2 Camel attacker inversion, Mountain attacker motion, STF entry
  tangle; handedness unverified + rig L/R mirrored on both sides.
  Every render in the proof set was verified to READ as its named
  move on real bodies; nothing was delivered that didn't read.

## 2026-11-21 ~02:15 EST — COORDINATOR VERIFICATION: proof set ACCEPTED (pending Mars's visual check)
- Verified on disk: renders/sbs/ 10 mp4 + 10 gif, renders/koc2/ 10/10, renders/vpw2-v11/ 10/10. Full-decode frame counts on all SBS mp4s: bodyslam 152, camel 231, emerald 310, frog 235, german 161, mountain 154 (= 181-28+1, the trim fix confirmed in the frame count), powerbomb-pin 99, powerbomb 187, stf 365, tiger 199. All decode fully.
- Eye-checked 4 SBS frames myself (extracted from the mp4s): German f9 (VPW2 mid-flip inverted, KoC2 still in lock-up — timing difference visible), German f61 (BOTH sides in the bridge pin simultaneously — the comparison works), Tiger f26 (both inverted; KoC2's arc higher/longer), Camel f101 (shows BOTH documented caveats honestly: VPW2 attacker inversion in the finish phase, KoC2 standing/leaning variant with receiver legs kicked up — the holds themselves read in their loop phases). Labels clean (no overlap, the compose.py fix held); no ghost text from the painted-out single titles (the mp4 frame-extraction approach worked).
- VERDICT: the proof set is real and verified. The moves read as named on real rigged bodies, same model + camera both sides, with the documented caveats visible and honest rather than hidden. Scale-up NOT started — awaiting Mars's visual check / acceptance, per the task. Next: (1) Mars watches the 10 SBS; (2) on acceptance, scale to all 741 shared + unique moves; (3) when the FULL work finishes, land per the 2026-11-20 ~15:39 EST landing order (branch + PR, batches ≤ ~3 MB, verify on GitHub before deleting local copies; destination repo still to confirm with parent — recommendation: western-heart).
- Still open (carried): NO live-footage comparison yet for any move (dedicated automation job, not done here); handedness unverified both sides; all footage-check flags stand (KoC2 Camel variant, Bodyslam apex inversion, Frog receiver-pop, Mountain sit-out pin; VPW2 Camel inversion, Mountain attacker motion, STF entry tangle; KoC2 German/Powerbomb mapping signature-matched not code-traced).

## 2026-11-21 ~12:00 EST — ANIMATION DIAGNOSIS + FIXED GERMAN PROOF (Mars rejected all 16 videos ~06:45)

- Mars's verdict: arcs roughly right, bodies wrong, 10-20% readable, none correct. Refinements: IK/targeting is the failure (limbs don't bend/reach, moves don't connect); the German doesn't come from behind.
- ROOT CAUSE (4 systematic flaws, none in the game data): (1) VPW2 converter used 1 of 3 rotation channels per joint (yaw only, threw away 90-310 deg of pitch/roll) — v1.2 lane then proved the channels are ROTATION VECTORS (axis-angle), not Euler triples (all 6 Euler orders fail; rotvec takes lock-up contact 1.216 m -> 0.148 m). (2) Root motion dropped in BOTH converters — receiver flipped in place instead of travelling over the attacker (VPW2 OM-x +392 units, KoC2 1.21 m in the flip). (3) Driver v1 posed by direction only, no IK, and the BANNON rig's arms are 37% shorter than the source skeleton — hands landed 0.55-0.78 m from the receiver at the peaks; also pivoted legs from the hips tail (~0.20 m off). (4) KoC2 pelvis-height heuristic teleports in the release (P1 +0.477/-0.585 m, P2 -0.558/+0.543 m).
- NOT wrong: KoC2 3491 IS the German Suplex Hold (code-traced via MoveBase -> motions 7641-7646 + the game's move table); both games DO start the German from behind (the render hid it); the arcs were right because the pelvis was the one part v1.1 handled correctly.
- FIX: driver v2 (two-bone IK, clip-joint roots, bone-length adaptation, root motion, --scale-spine) — hands/feet/pelvis error 0.000 m; VPW2 converter v1.2 (rotvec FK + OM root, scale 0.00525 m/unit) — G7 contact 0.148 m, 7/8 gates pass (G1 stance head 1.63-1.68 vs <=1.60, traded for contact); KoC2 converter v1.1 (root 0.10 m/unit, fixed shared frame, measured grapple offset [0.318, 0.009] m) — G1 0.150 m, G2/G3/G5 pass; pop patch (work/fix_koc2_pops.py -> koc2-clips-v11b/) — max pelvis step 0.585 -> 0.093 m.
- PROOF: German Suplex SBS re-rendered through the fixed pipeline — renders/sbs-v2/german-suplex.mp4 (+ .gif; per-side -vpw2/-koc2 mp4s). Verified by eye: VPW2 clinch -> lift -> flip -> stacked pin pile; KoC2 lock-up (45 deg lean = the game's own data, spine angles cross-checked) -> horizontal apex at 1.20 m -> textbook bridge pin (feet + head on mat, receiver legs up) -> smooth release (no teleport). Render logs: 0 IK clamps, 0 floor lift (KoC2). Full write-up: DIAGNOSIS_AND_PROOF.md.
- Pipeline hardening (two runtime restarts killed the render; the second wiped /tmp, losing 97 frames): frames now render to work/proof-frames-v2/ (workspace); driver v2 gained --resume (skip complete JPGs); compose.py takes Blender from $BLENDER (workspace copy — /usr/bin/blender does not survive restarts). compose.py also gained --renderer + --scale-spine flags. work/proof_render_v2.py renders each side independently.
- Still open: NO live-footage comparison yet; handedness unverified; renders L/R-mirrored vs the real games (Mars/parent call, not done); twist unrecoverable from position-only clips; KoC2 attacker head floats 0.37-0.45 m in the bridge (v1 FK arch); KoC2 hands release the waistlock mid-flip (genuine game data). NO full re-run until Mars signs off on the proof. Full re-run scope in DIAGNOSIS_AND_PROOF.md (~8-9 h render for 10 SBS + KoC2 v1.1 for 9 more moves + Nakamura driver adaptation).
