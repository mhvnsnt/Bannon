# rclone command log — drive-completion lane, 2026-11-23

Every rclone command run on the Oracle VM (via SSH tunnel), in order.
Config: /dev/shm/tbtools/rclone.conf, remote `drive:Bannon/2K26-source`.
All outputs in `evidence/logs/` unless noted. No GitHub pushes; no deletes
anywhere; no downloads to the VM.

| # | Time (Z) | Command (abbreviated) | Result | Output |
|---|---|---|---|---|
| 1 | 16:35 | `rclone size drive:Bannon/2K26-source` | 9,319 objects / 304.283 GiB | probe (chat log) |
| 2 | 16:35 | `rclone ls .../4219_Engine_Hammer/Textures` | both .dds present | probe |
| 3 | 16:35 | `rclone ls .../umbrella-app/app` | animation-converter.html present | probe |
| 4 | 16:37 | `rclone copy /data/2k DST --files-from missing28.txt --no-traverse --checkers 2 --transfers 2 --tpslimit 5 --drive-pacer-min-sleep 100ms --retries 5 --retries-sleep 30s` | exit 0, 0 B transferred | recopy-28.log |
| 5 | 16:39 | `rclone check /data/2k DST --files-from missing28.txt --no-traverse --checkers 2 --tpslimit 5 ...` | exit 0, 28/28 matching | recopy-28.check.log |
| 6 | 16:39–16:50 | `rclone check <fg-01 file> <fg remote dir> --checkers 1 --tpslimit 5 ...` (FIXED single-file form) | exit 0, 1 matching | fg01-single.check.log |
| 7 | 16:50–17:10 | `rclone check <fg local dir> <fg remote dir> --checkers 2 --tpslimit 5 ...` | exit 0, 9 matching | fgdir.check.log |
| 8 | 17:10–18:16 | `rclone check /data/2k DST --filter-from filters.txt --checkers 2 --tpslimit 6 --drive-pacer-min-sleep 100ms --retries 3 --retries-sleep 60s --stats 120s` | exit 1 (differences only), 9,311 matching, 12,561 missing, 4 differ, 2 remote-only, 0 quota errors | full-recheck.log |
| 9 | 18:16 | `rclone size DST` | 9,319 / 304.283 GiB | job.log |
| 10 | 18:16 | `rclone ls .../wwe2k25-fitgirl-v128/...` | 2 files, 94,317,550,095 B | job.log |
| 11 | 18:16 | `rclone size .../wwe2k25-fitgirl-v128` | 2 objects / 87.840 GiB | job.log |
| 12 | 18:16 | `rclone ls <fg remote dir>` | 9 files | job.log |
| 13 | 18:20 | `rclone copy /data/2k DST --files-from changed4.txt --no-traverse ...` | exit 0 | changed4-copy.log |
| 14 | 18:20 | `rclone check /data/2k DST --files-from changed4.txt --no-traverse ...` | exit 0, 4/4 matching | changed4-check.log |
| 15 | 18:20 | `rclone copy MANIFEST.md DST --tpslimit 5 ...` | exit 0 | manifest-upload.log |
| 16 | 18:20 | `rclone ls DST/MANIFEST.md` | 7,392 B | finish.log |
| 17 | 18:25 | `rclone size DST` | **FAILED — 403 quota** (only quota error of the lane; after ~2 h heavy API use) | finish.log |
| 18 | 18:32 | `rclone size DST --tpslimit 4 --drive-pacer-min-sleep 200ms` (retry after 4-min backoff) | 9,319 / 326,721,001,728 B | probe |
| 19 | 18:33 | `rclone copy MANIFEST.md DST` (final numbers) | exit 0, 1/1 transferred | probe |
| 20 | 18:33 | `rclone ls DST/MANIFEST.md` | 7,462 B | probe |
| 21 | 18:36 | `rclone cat DST/MANIFEST.md \| md5sum` + `rclone md5sum DST/MANIFEST.md` | md5 0576fa13dc24fb45806c4a187da181cd — matches local | probe |

Non-rclone VM commands of note: `sha256sum` on fg-04.bin
(0ff7f92b26f8f34c02a5cc94ca4429b7145ef1a9bf02d2de799265e9ee6eddc4);
`python3 inv.py` (regenerated inventory.tsv, 21,885 files); `find /data/2k
-type f | wc -l` (21,885); ctime classification of the 12,561 flagged files
(`classify-flagged.sh`).
