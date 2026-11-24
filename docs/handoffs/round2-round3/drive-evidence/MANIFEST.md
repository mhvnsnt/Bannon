# Bannon/2K26-source — upload manifest (Google Drive)

Uploaded from the Oracle VM (/data/2k) to Google Drive, run 2026-11-21 → 2026-11-22,
completed + verified 2026-11-23 (drive-completion lane).
Remote folder: Bannon/2K26-source

## What is here (corrected counts)

- **9,319 objects, 304.283 GiB (326,721,001,728 B)** on Drive — `rclone size`
  measured 2026-11-23 18:32Z, after the completion pass. (End of run 1 was
  326,720,995,367 B; +6,361 B from this manifest rewrite and the 4 re-synced
  files below. Re-uploading this file shifts the total by the difference in
  this file's size only; object count unchanged.)
- The complete /data/2k tree **as it existed during the run**: extracted/,
  tools/, torrents/, and the small files under downloads/ — plus the files
  below, which were meant to be excluded or handled separately but were
  uploaded during phase 1 anyway (see "Known issues").
- The 3 complete >20 GB files, copied whole (Drive allows 5 TB files):
  - downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin — 61,895,801,021 B
  - downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-02.bin — 27,859,156,815 B
  - downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-03.bin — 25,617,425,603 B
  - (plus fg-04.bin, 321,982,431 B, setup.exe, the .bat and the MD5/ dir in
    the same folder — all 9 files in the folder hash-verified 2026-11-23)
- The 2K25 FitGirl sparse pair, uploaded as FULL files (see "Known issues"):
  - downloads/wwe2k25-fitgirl-v128/WWE 2K25 [FitGirl Repack]/fg-01.bin — 74,853,014,154 B
  - downloads/wwe2k25-fitgirl-v128/WWE 2K25 [FitGirl Repack]/fg-02.bin — 19,464,535,941 B
  - Together 94,317,550,095 B (87.84 GiB) on Drive, of which only 385,728,512 B
    (~368 MiB) is real downloaded data — the rest is zeros. See the decision
    item below; do NOT delete without Mars's call.
- One stale file: extracted/2k26/bakedfile01.cak exists on Drive but was deleted
  locally mid-run. It is the only copy of that extraction — do NOT delete until
  the unpack lane confirms it is unneeded (it is re-extractable from the fg .bins).

## What is NOT here (and why)

- The 4 raw 2K26 bakedfile .cak downloads (bakedfile01/03/52/90, ~13.5 GB
  apparent, ~11–13% downloaded) — unfinished qBittorrent downloads; uploading
  them would store broken data. Finish the torrents first, or re-source them.
- qb2k-pw.txt and qb.log — contain credentials, never uploaded.
- **12,561 files / 15,416,948,724 B (~14.36 GiB) added to /data/2k AFTER the
  transfer ended** (2026-11-22 00:58Z) — fg-04 extraction outputs + Denuvo-related
  source tree, a wine prefix, new bakedfile01/03 subset extractions,
  crowd-bodies, sound .pck extractions, and lane working files. They are NOT
  transfer gaps (verified by inode ctime: 0 files predate the run). A follow-up
  sync is a coordinator decision — see the drive-completion lane report.
  The local tree is now 21,885 files / 351.5 GB apparent / 136.9 GB physical
  (inventory.tsv regenerated 2026-11-23).

## Known issues (corrected 2026-11-23 — the original manifest was wrong here)

1. **The exclude patterns never matched.** rclone filter patterns treat `[...]`
   as a glob character class, so the `[FitGirl ...]` excludes in
   phase1_copy_drive.sh matched nothing. Consequences: the Big 3 were uploaded
   during phase 1 (phase 2 found them already present, 0 B transferred), and
   the 2K25 sparse pair was uploaded as 94.3 GB of mostly-zero data. The
   original manifest's claim that the 7 sparse files were "NOT here" was wrong
   for the 2K25 pair (right for the 4 .cak files, whose patterns have no
   brackets and matched). Fixed 2026-11-23: brackets escaped (`\[...\]`) in
   phase1_copy_drive.sh.
2. **The original headline numbers were wrong.** "8,655 files, 3.43 GB" described
   neither the local tree nor the remote. True remote totals are above (9,319
   objects / 304.283 GiB). The local inventory at transfer time listed
   8,665 files / 226,754,019,876 B apparent / 120,833,220,608 B physical
   (2026-11-20); the tree grew before and during the copy (phase 1 sent
   9,390 files).
3. **The fg "CHECK FAILED" lines were a script bug, not a transfer failure.**
   bigfiles_copy_drive.sh ran `rclone check <file> <remote-dir>/<file>` and
   rclone rejects a file path as a check destination ("is a file not a
   directory"). The files were fine. Fixed 2026-11-23: check the file against
   its parent dir (`rclone check <file> <remote-dir>`), verified 2026-11-23
   (see Verification).
4. **The 28 "missing" files were false positives.** The phase-1 check's 403
   quota errors prevented listing 17 destination directories, and rclone
   reported the files in those dirs as missing. All 28 were in fact already on
   Drive; the 2026-11-23 re-copy transferred 0 B and a targeted check matched
   all 28 by hash.

## Verification

- Phase 1 (2026-11-21 → 2026-11-22): copy sent 398.225 GiB / 9,390 files with
  5 errors (Drive API 403 per-minute quota + one transient fg-03 "source file
  is being updated", resolved on retry). Check matched 9,278 files, then died
  on the same 403 quota after 24.5 min with 46 errors.
- Completion pass (2026-11-23, quota-friendly: --checkers 2, --tpslimit 5–6,
  --drive-pacer-min-sleep 100ms; **0 quota errors**):
  - Re-copy of the 28 flagged files: 0 B transferred (all already present);
    targeted `rclone check --files-from`: **28/28 matching, 0 differences**.
  - Big 3 hash verification: fixed single-file check on fg-01 **PASS**
    (0 differences, 1 matching); whole-folder check **PASS** (0 differences,
    9 matching files — fg-01/02/03/04, setup.exe, .bat, 3 MD5/ files).
  - Full re-check (`rclone check` over the whole tree, fixed excludes,
    1 h 5 m): **9,311 matching files**; 12,561 files missing on Drive, ALL
    verified by inode ctime as created after the transfer ended (0 genuine
    gaps); 4 files differing (modified locally after upload — re-synced
    2026-11-23); 2 remote-only files (this MANIFEST.md + the stale
    extracted/2k26/bakedfile01.cak, both expected).
- Original-file SHA-256 (from the VM, bigfiles.sha256):
0ef75a131f8e7619506ab06783a9a7d2659dde89694ec5e9156ae3c82180d8dc  /data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin
b4ff34bdbaf1224e92b92fc3b1dd2dbfdefbe9829b869b72a56b09d58fc078ab  /data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-02.bin
d4a4a7319e50d154fc0ff9fdd27efd70593f03aac52dc591574fef5a30bb64b9  /data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-03.bin
0ff7f92b26f8f34c02a5cc94ca4429b7145ef1a9bf02d2de799265e9ee6eddc4  /data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-04.bin

## Decision needed (Mars's call)

- **Delete the 94.3 GB of 2K25 zeros?** `Bannon/2K26-source/downloads/wwe2k25-fitgirl-v128/WWE 2K25 [FitGirl Repack]/fg-01.bin` (74,853,014,154 B) + `fg-02.bin` (19,464,535,941 B) = 94,317,550,095 B (87.84 GiB, 28.9% of the remote). Only ~368 MiB of that is real data (torrents at 0.4%); the rest is zeros uploaded by mistake (see issue 1). Deleting frees ~87.8 GiB of Drive space; the torrents are still seeding (37 seeds found on rehunt) and re-downloadable. Do NOT delete until Mars decides.
- **Sync the 12,561 post-transfer files (14.36 GiB)?** Coordinator decision —
  includes Denuvo-related source, a game executable, a wine prefix, and new
  extractions. See the drive-completion lane report for the full list.

## DO NOT DELETE /data/2k from the VM until Mars says to.
