# Bannon/2K26-source — upload manifest (Google Drive)

Uploaded from the Oracle VM (/data/2k) to Google Drive on 2026-11-22.
Remote folder: Bannon/2K26-source

## What is here
- The complete /data/2k tree (8,655 files, 3.43 GB) copied as-is — extracted/,
  tools/, torrents/, and the complete small files under downloads/.
- The 3 complete >20GB files, copied whole (Drive allows 5TB files):
  - downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin (61.9 GB)
  - downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-02.bin (27.9 GB)
  - downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-03.bin (25.6 GB)

## What is NOT here (and why)
- 7 sparse/incomplete files (108 GB apparent, only 2.01 GB real data) — unfinished
  qBittorrent downloads (2K25 FitGirl fg-01/fg-02 at 0.4%; raw 2K26 CAKs
  bakedfile01/03/52/90 at ~11-13%). Uploading them would store broken data.
  Finish the torrents first, or re-source the files.
- qb2k-pw.txt and qb.log — contain credentials, never uploaded.

## Verification
- Phase 1: rclone check (size + hash) over the copied tree.
- Phase 2: every big file verified with rclone check after copy.
- Original-file SHA-256 (from the VM, bigfiles.sha256):
0ef75a131f8e7619506ab06783a9a7d2659dde89694ec5e9156ae3c82180d8dc  /data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin
b4ff34bdbaf1224e92b92fc3b1dd2dbfdefbe9829b869b72a56b09d58fc078ab  /data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-02.bin
d4a4a7319e50d154fc0ff9fdd27efd70593f03aac52dc591574fef5a30bb64b9  /data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-03.bin
DONE

## DO NOT DELETE /data/2k from the VM until Mars says to.
