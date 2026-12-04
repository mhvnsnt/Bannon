# WORKLOG — 2K26 extraction planning for the Nakamura side-by-side video

**Task:** locate + plan (do NOT extract — disk was at 2.2G free at task time)
the two missing 2K26 pieces for Mars's Nakamura side-by-side video
(asked 2026-11-20 ~13:13): (1) Nakamura's MODEL (.mcd), (2) Nakamura's
ANIMATION clips (Kinshasa 1/2/3, Landslide). Plus the decode path
(.clips → keyframes → GLB rig) and a VM disk/runner state check.
**Date:** 2026-11-20 ~13:20–13:35 EST. No repo pushes. No extractions,
no downloads, no deletes performed by this task — probes were read-only.

## Disk timeline (Oracle VM, /dev/sda1 193G)
- Task brief: 2.2G free.
- Probe 1 (~13:22 EST): **1.6M free, 100% used.** PPP _work 14G
  (physics-playground-pwa), NO Runner.Worker running (job finished;
  listeners idle). I cleared nothing.
- Probe 4 (~13:28 EST): **14G free, 94%.** PPP _work 4.0K — another lane
  cleared the finished-job residue between my probes (per Mars's ~13:13
  order to get the disk cleared). Re-confirmed 14G + no Runner.Worker at
  18:28 UTC. (The only ps hit was my own probe command line.)
- Consequence: the Kinshasa clips pull (~4.8 GB needed) and the bf80
  .mcd-hunt step (~12.4 GB needed) are BOTH RUNNABLE NOW. The 12.9 GB
  CAKs need ~15.6 GB — still blocked by ~1.6 GB.

## (1) Nakamura .mcd — bakedfile90 RULED OUT, 7 candidates left
- Verified from local catalogs: bf01 (1,237 .mcd, 0 Nakamura .mcd),
  bf03 (227 .mcd, 0), bf52 (0 .mcd at all; 28 Nakamura textures only),
  bf02/bf50 (0 .mcd). No 630 .mcd anywhere in /data/2k/extracted (VM find).
- **GameDrive partial bakedfile90.cak LISTED LIVE** (probe 2, ~13:26 EST):
  `/data/2k/downloads/2k26/WWE 2K26/bakedfile90.cak`, 5,445,116,260 B
  logical, 601,755,648 B real (11.05%), 58 extents, offset 0 present
  (first extent 22.7 MB contiguous), header `FDIR 09 09`.
  `cak-list.js` + `cak` reader (cak-reader.js, the v9.9 path) opened it:
  **219 files, all names resolved, 0 warnings, key 4080450400.**
  Contents: **Movies 169 + UI 50. 0 .mcd, 0 Nakamura, 0 Characters/.**
  bf90 is RULED OUT. (Caveat: GameDrive build ≠ FitGirl exactly; file
  set is the same game version — treat as ruled out, re-check only if
  all 7 remaining CAKs come up empty.)
- No static map exists anywhere (checked: SOURCING doc, models lane,
  model-coverage, model-upgrade-sourcing, library-picks 2K22 listings —
  2K22's layout is entirely different, 0 .mcd files; Aurora sources —
  no CAK-content knowledge; GameDrive partials — only 00/01/03/52/90
  exist on disk).
- Hunt order (cheapest first, exact sizes decoded from the fg-01 t-log):
  bf80 (9,752,709,705 B, fg-01, ~12.4 GB free — RUNNABLE NOW) →
  bf51 (12,886,159,034 B) → bf60 (12,886,739,214 B) → bf61
  (12,991,547,947 B) → bf56 (~12.88 GB, fg-02 slow) → bf57 (~12.85 GB,
  fg-02 slow) → bf100 (22,262,508,919 B, ~24.9 GB). Full plan +
  list-first protocol in `mcd-hunt-plan.md`; reusable lister in
  `list-cak-search.js` (generalized from the bf90 probe; saves the
  catalog gzipped, sourcing-lane convention).
- Note: the hunt also locates the .mcds for the other 11 bf52 wrestlers
  (626/911/922/981/622/714/960/923/754/947/966) — one listing per CAK
  covers all of them. Save every catalog.

## (2) Kinshasa .clips pull — READY TO RUN (script written + validated)
- Confirmed in move-clip-linkage.json: 33025 Kinshasa 1 →
  MotionArea_33000_33200.clips; 33400 Kinshasa 3 → 33400_33500;
  42582 Kinshasa 2 → 42550_42850; 50821 Landslide → 50375_50990.
  All status file-known, in bf01 + bf03 catalogs, NOT in the 147
  extracted .clips (VM find: 0 of 4).
- bf03 catalog entries (the pull source): ids 2176/2180/2207/2230;
  expanded 8,986,832 / 502,216 / 8,166,768 / 53,028,120 B;
  total 70,683,936 B (67.4 MB). All extractable, compressed+protected.
  **bf03's 42550 + 50375 files are BIGGER than bf01's copies**
  (8,166,768 vs 7,556,808; 53,028,120 vs 51,452,384) — same names,
  different content. bf03's copies are used; do not substitute bf01's.
- bf03 exact CAK size from the fg-01 t-log: **2,044,979,990 B**.
  Disk math: 2.04 (CAK) + 0.63 (srep spill worst case, mitigated by
  Temp→/dev/shm) + 0.07 (clips) + 2.00 (floor) = 4.74 GB → gate 5.0 GB.
- Script: `pull-kinshasa-clips.sh` (bash -n OK). Follows the sourcing
  lane's proven patterns verbatim: unarc x template from /tmp/unarc-x03.sh
  (exit 0 on 2026-11-20), Temp→/dev/shm redirect (bf52 precedent),
  cak-extract-plan.js + AuroraCakHelper batches, cak-verify.js, CAK
  delete after pull. Gates: ≥5.0 GB free, all tools present, no other
  unarc running. Fail-safe: aborts (no CAK delete) on any verification
  failure; safe to re-run (completed phases skipped). Log on /data,
  not /tmp. No wineserver -k (shared wineserver).
- Verification: `verify-motion-ids.js` (node --check OK) parses the 4
  files with Aurora clips-layout and checks header motion ID u32 @
  record+0x08 == 33025/33400/42582/50821 (convention proven by the
  clip-link lane on 4,543 records). Lists EVERY matching record
  (index/frames/tracks/header40) for variant selection.
- Selection: `selection-kinshasa-bf03.json` (4 exact paths, validated).
- Paths corrected: the task brief's `/data/2k/downloads/fg-01/...` is
  stale — bins are at `/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV
  Repack]/fg-0{1,2,3}.bin` (verified by find). arc.ini bzip3 fix still
  in place (`bzip3.exe -dc - -`, no `-j fgrplc`); srep section present;
  unarc_cmd.exe, helper (62.7 MB), oodle DLL, clip-catalog.js, toolchain
  sources all present on the VM. /dev/shm 7.8G free.
- Run instructions are in the script header (scp 3 files up, nohup,
  poll the log). Expected runtime ~15–25 min (unarc ~10 min + helper
  minutes + verifications). After the pull: re-run clip-catalog.js +
  build_linkage.py to flip the 4 moves to verified.

## (3) Decode path — decode EXISTS, retarget does NOT
- Read: parse-clips-record.js, parse-timing-group.js, eval-group.js,
  eval-dense-group.js, read-track-descriptors.js, rot-to-quat.js,
  clips-layout.js, retarget-victory-stock6100-v2.js,
  summarize-clips-skeleton-crosswalk.js, refresh-2k26-skeleton.js,
  inspect-wwe-skeleton-jsfb.js, clips-codec.integration.test.js.
- EXISTS: container parse (clips-layout.js, proven on 8,015 records);
  group90 decode (parse → timing groups → eval dense/entropy → per-frame
  [x,y,z], dequantized per descriptor); rot-vector → quaternion;
  bit-exact decode+re-encode round-trip tests on a 2K25 fixture;
  track-ID → bone-name join via FNV-1a-64 of bone names (crosswalk tool
  + Skel .jsfb inspector; boneId64 = FNV-1a-64(raw name)).
- MISSING: no whole-record decode driver (~100 lines, the first thing to
  write); no FBX/GLB animation export anywhere in Aurora; Aurora's
  "retarget" tools are in-game ID rebinding for victories, NOT skeletal
  retargeting; no bone map clip-tracks ↔ mcd2glb GLB joints (GLBs DO
  carry named bones — the join key exists); no coordinate-system /
  rest-pose handling; variant selection unsolved (attacker vs receiver
  unlabeled; @0x40 header field + track-count families are the lead);
  facial-extra records throw in parse-clips-record.
- Full report with the sequenced next job in `decode-path.md`.
  Studied Aurora sources extracted to `aurora-clips-codec/`.

## (4) VM disk + PPP runner — REPORT ONLY (nothing cleared by me)
- ~13:22 EST: 1.6M free (100%), PPP _work 14G, no Runner.Worker.
- ~13:28 EST: 14G free (94%), PPP _work 4.0K (cleared by another lane),
  no Runner.Worker. Listeners for both runners still active.
- At 14G free: Kinshasa pull + bf80 hunt step are green; 12.9 GB CAKs
  need ~1.6 GB more; bf100 needs ~10.9 GB more.

## Files in this dir
- `pull-kinshasa-clips.sh` — ready-to-run Kinshasa pull (validated)
- `verify-motion-ids.js` — motion-ID verification (validated)
- `selection-kinshasa-bf03.json` — 4-file selection (validated)
- `list-cak-search.js` — CAK lister + Nakamura search for the hunt (validated)
- `mcd-hunt-plan.md` — bf90 ruled out, 7 candidates, order, protocol
- `decode-path.md` — .clips → keyframes → GLB rig: what exists / missing / next
- `vm-probe-{1,2,3}.sh` — the read-only VM probes used
- `aurora-clips-codec/` — Aurora toolchain sources studied (clips-codec etc.)

## Open questions / handoff
- Run the Kinshasa pull now (disk is green) — needs an agent with scp+ssh
  to the VM; this task only prepared it.
- Run the bf80 list-first step right after (same disk window; bf80's
  CAK deletes after listing, so disk returns to ~14G).
- If bf80 has no 630, the 12.9 GB CAKs need ~1.6 GB more relief.
- Decode job's first check: do FNV-1a-64(.mcd bone names) match clip
  track IDs? Needs Nakamura's .mcd (hunt) + the 4 clips (pull).
