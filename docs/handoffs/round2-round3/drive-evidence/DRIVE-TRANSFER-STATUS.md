# Drive transfer status — /data/2k → Google Drive Bannon/2K26-source

Drive-completion lane, 2026-11-23. Run 1: 2026-11-21 15:03Z → 2026-11-22 00:58Z
(phase1 exit 2). Completion pass: 2026-11-23 16:36Z → 18:35Z.

## Headline: the transfer is COMPLETE and VERIFIED

- Remote holds **9,319 objects / 304.283 GiB (326,721,001,798 B)** — measured
  326,721,001,728 B at 18:32Z; +70 B from the final manifest re-upload.
- **Every file that existed during the transfer is on Drive and hash-verified:**
  full re-check matched **9,311 files, 0 quota errors**, and the 12,561 files
  not on Drive were ALL proven (by inode ctime) to have been created AFTER
  the transfer ended. **Zero genuine transfer gaps.**
- The 28 "missing" files were false positives (see below). The Big 3 fg files
  are hash-verified. The remote MANIFEST.md has been rewritten with correct
  numbers (md5 `0576fa13dc24fb45806c4a187da181cd`, verified on Drive).

## 1. The 28 "missing" files — false positives, all verified present

- Phase-1 check flagged 28 files as "not in Google drive". Every flag was
  paired with a 403 quota error listing the file's parent directory: rclone
  could not list the dir, so it reported the contents as missing.
- 2026-11-23 re-copy (`rclone copy --files-from`, quota-friendly): **0 B
  transferred, exit 0** — all 28 were already on Drive. Spot-checks before
  the copy (Engine_Hammer .dds pair, animation-converter.html) already showed
  them present.
- Targeted hash check (`rclone check --files-from`): **28/28 matching,
  0 differences, exit 0**. Log: `logs/recopy-28.check.log`.
- Local total for the 28: 2,484,101 B. All 28 present locally.

## 2. Big 3 fg files — hash-verified

- Sizes already confirmed byte-exact (survey): fg-01 61,895,801,021 B;
  fg-02 27,859,156,815 B; fg-03 25,617,425,603 B.
- The log's "CHECK FAILED" for all three was a script bug (`rclone check`
  pointed at a file path as destination). Fixed 2026-11-23 — check the file
  against its parent dir. Fixed single-file check on fg-01: **PASS, exit 0,
  0 differences, 1 matching** (`logs/fg01-single.check.log`).
- Whole-folder check of the 2k26fg dir: **PASS, exit 0, 0 differences,
  9 matching files** — fg-01/02/03/04, setup.exe, .bat, 3 MD5/ files
  (`logs/fgdir.check.log`). fg-04 SHA-256 added to `bigfiles.sha256`.

## 3. Full re-check — 9,311 matching, 12,561 post-transfer additions, 0 gaps

- `rclone check` over the whole tree, fixed excludes (only the still-
  downloading sparse files + credential files excluded), quota-friendly
  (--checkers 2, --tpslimit 6, --drive-pacer-min-sleep 100ms). 1 h 5 m,
  **0 quota errors** (log: `logs/full-recheck.log`).
- Result: **9,311 matching files**; 12,561 files missing on Drive; 4 files
  differing (modified locally after upload); 2 remote-only files (MANIFEST.md
  + the stale extracted/2k26/bakedfile01.cak — both expected).
- **Classification of the 12,561 by inode ctime** (mtime is unreliable —
  extracted archives preserve old/future mtimes; ctime dates arrival on this
  filesystem): **0 before copy-start, 0 during the copy window, 12,561 after
  run-end.** The transfer missed nothing that existed while it ran.
  Breakdown (full list: `post-transfer-missing-12561.txt`, 15,416,948,724 B
  / ~14.36 GiB):
  - extracted/2k26-subsets: 8,993 (bakedfile03 4,260; bakedfile01 2,975;
    bakedfile03-jsfb-decoded 1,660; req-* batches + misc ~98)
  - tools/wine-tools/pfx: 1,706 (wine prefix — Windows DLLs)
  - extracted/fg04-src/DenuvOwO_SRC_V4: 1,418 (HyperDbg/Denuvo-related source)
  - extracted/fg04: 166 (incl. WWE2K26_x64.exe, 708,933,592 B)
  - extracted/crowd-bodies: 70; extracted/2k26/sound: 44 (.pck audio);
    lane working files (logs/scripts/manifests): ~140
- The 4 differing files (fitgirl-staged.log, stream-cak.sh,
  bakedfile01/03-catalog.json.gz) were **re-synced 2026-11-23**: copy exit 0,
  check exit 0, **4/4 matching** (`logs/changed4-check.log`).
- The 12,561 post-transfer files were **NOT copied** — they are a follow-up
  sync decision (coordinator), not transfer gaps. Includes Denuvo-related
  source, a game exe, and a wine prefix; a secret scan of the flagged text
  files found only false positives (C `token` variables in HyperDbg/Zydis
  source — see `logs/finish.log`).
- Local tree now: **21,885 files / 351.5 GB apparent / 136.9 GB physical**
  (`inventory.tsv`, regenerated 2026-11-23; original 2026-11-20 inventory
  preserved as `inventory-2026-11-20.tsv`). 9 sparse files now (was 7): a
  new RUNE 2K25 ISO (107.92 GB apparent, 0.0% allocated) and a sound .pck
  joined the 7 known ones.
- Note: the survey's "~72-object shortfall" (9,390 sent + MANIFEST vs 9,319
  stored) is a tally artifact, not missing files — the file-by-file check is
  authoritative and finds 0 gaps. The copy tally counts attempts/retries
  differently from stored objects.

## 4. Bugs found and fixed

1. **Exclude patterns never matched** (`[FitGirl ...]` brackets are glob
   chars in rclone filters). The Big 3 and the 2K25 sparse pair were
   uploaded during phase 1. Fixed: brackets escaped in
   `phase1_copy_drive.sh` (local `~/workspace/terabox-2k-move/` + VM
   `/dev/shm/tbtools/`; originals preserved as `.orig` in evidence).
   NOTE: `phase1_copy.sh` (TeraBox version) has the same unescaped patterns
   — same fix applies if it is ever re-run; not touched by this lane.
2. **fg check script bug** — `bigfiles_copy_drive.sh` checked against a
   file path. Fixed: check against the parent dir (local + VM copies).
3. **Remote MANIFEST.md wrong** — headline numbers ("8,655 files, 3.43 GB")
   and the "sparse files NOT here" claim. Rewritten with correct numbers;
   uploaded to Drive and **verified byte-identical** (md5 above).

## 5. Decision items

### Mars's call — 94.3 GB of 2K25 zeros on Drive (NOT deleted by this lane)
- Path: `Bannon/2K26-source/downloads/wwe2k25-fitgirl-v128/WWE 2K25 [FitGirl Repack]/`
- `fg-01.bin` 74,853,014,154 B + `fg-02.bin` 19,464,535,941 B =
  **94,317,550,095 B (87.84 GiB / 94.32 GB)** — 28.9% of the remote,
  confirmed by `rclone size` on the subdir.
- Real data inside: only 385,728,512 B (~368 MiB); the rest (~87.5 GiB) is
  zeros. Torrents at 0.4%, still seeding (37 seeds on rehunt) —
  re-downloadable. Deleting frees ~87.8 GiB of Drive space.

### Coordinator decision — sync the 12,561 post-transfer files (14.36 GiB)?
- List: `post-transfer-missing-12561.txt`. One `rclone copy --files-from`
  (same quota-friendly flags) syncs them; the lane deliberately did not,
  because the set mixes genuine new extractions (worth preserving) with
  tooling state (wine prefix, Denuvo-related source) that may not belong in
  "2K26-source".

## 6. VM state notes

- VM disk went from 2.5G avail (survey, ~11:10 EST) to **100% full, 11M
  avail** (16:34Z) — qBittorrent still downloading. All lane work used
  /dev/shm (RAM) only; nothing written to VM disk, nothing downloaded.
- qBittorrent untouched; no transfer process was running at lane start.
- DODI repack NOT started (no disk) — still blocked on the Oracle console
  sign-in / disk expansion.
- One 403 quota error all lane: the final `rclone size` at 18:25Z, after ~2 h
  of heavy API use. Retried after a 4-min backoff with throttling — succeeded.
  The full re-check itself had 0 quota errors.
- This VM (the agent sandbox) restarted mid-lane (~17:1xZ), wiping
  `~/.ssh/known_hosts`; host key re-added with `accept-new` and the Oracle VM
  re-verified by state (hostname bannon-oracle-vm, runner dirs, live job logs).

## 7. Evidence staged (NO GitHub push — parent lands it)

`~/workspace/landing-round2-2026-11-23/lane-drive-complete/evidence/`:
- `MANIFEST.md` — corrected manifest (== remote, md5-verified)
- `DRIVE-TRANSFER-STATUS.md` — this file
- `bigfiles.sha256` — 4 hashes (fg-01/02/03 original + fg-04 added)
- `inventory.tsv` — regenerated 2026-11-23 (21,885 files)
- `inventory-2026-11-20.tsv` — original inventory, preserved
- `post-transfer-missing-12561.txt` — the 12,561 post-transfer files
- `missing28.txt`, `changed4.txt`, `filters.txt` — run inputs
- `bigfiles_copy_drive.sh`, `phase1_copy_drive.sh` — fixed scripts
- `bigfiles_copy_drive.sh.orig`, `phase1_copy_drive.sh.orig` — originals
- `logs/` — every rclone run's output (10 logs; see `../COMMAND-LOG.md`)
- Lane scripts (one level up): `drive-complete-step1.sh`,
  `drive-complete-job.sh`, `drive-complete-finish.sh`, `classify-flagged.sh`
