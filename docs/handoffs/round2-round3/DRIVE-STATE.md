# Drive State — the 5TB Google Drive (marquiswhitacre@gmail.com)

**Written:** 2026-11-24 ~17:00 EST. Companion to `ROUND-3-INDEX.md`.
**Account:** the 5TB Google Drive on Mars's second Google account
(marquiswhitacre@gmail.com). The Drive connector on the Muse VM is Mars's
personal/music account, NOT the 5TB account — **all 5TB access is via the
Oracle VM's rclone token** (`/home/ubuntu/.config/rclone/rclone.conf`).
Nothing here contains credentials; the rclone config stays on the VM.

## 2K26-source — VERIFIED INTACT

`Bannon/2K26-source/` is the completed transfer from the drive-completion
lane (2026-11-23 ~13:36 EST) and has been re-verified intact **three times**
since (S4 survey, Drive attempt-1 sanity check, Drive attempt-2 quota gate):

| Check | Result |
|---|---|
| Objects | **9,319** |
| Bytes | **326,721,001,798** (304.283 GiB) |
| Remote MANIFEST.md | Rewritten + verified byte-identical on Drive (md5 `0576fa13dc24fb45806c4a187da181cd`) |
| Big 3 files | Hash-verified (9/9 folder check); fg-04 SHA-256 added to `bigfiles.sha256` |
| The 28 "missing" files | False positives (403 quota errors on parent-dir listings); re-copy transferred 0 B; targeted check 28/28 matching |
| Full re-check (1h5m, throttled) | 9,311 matching, 0 quota errors, 0 genuine gaps; 4 differing files re-synced 4/4 |

The transfer evidence (corrected MANIFEST, re-check logs, updated
`bigfiles.sha256`/`inventory.tsv`, `DRIVE-TRANSFER-STATUS.md`, fixed scripts +
originals, 10 rclone logs — 6.5 MB) lands WITH these docs under
`drive-evidence/`.

Bugs fixed by the drive-completion lane: `bigfiles_copy_drive.sh` check
targets the parent dir; `phase1_copy_drive.sh` `[FitGirl]` brackets escaped.
`phase1_copy.sh` (TeraBox) has the same unescaped patterns — flagged,
untouched.

## The 7 pending upload jobs (U1–U7) — 0 of 7 uploaded

| Job | Set | Files | Bytes | Destination | Manifest |
|---|---|---:|---:|---|---|
| U1 | pwm-free (+ perry-saturn RAR) | 615 | 11,105,697,383 | `Bannon/pwm-free/` | Landed in repo via #493 (`docs/joemashups-pull/pwm-free-manifest.tsv`, 621 lines, blob `2bab0405a30d`) |
| U2 | gallery-anim Drive set | 3,697 | 460,559,149 | `Bannon/gallery-anim-drive/` | **Lands with these docs** (`drive-manifests/U2-gallery-anim-manifest.tsv`) |
| U3 | KoC2 renders (G5) | 973 | 304,560,923 | `Bannon/creator-koc2-renders-drive/` | Landed in repo via #503 (arcade `DRIVE-MANIFEST.tsv`, 981 lines, blob `eb47f41e055d`) |
| U4 | games (S3 Drive set) | 9 uploaded of 13 | 607,121,634 | `Bannon/games-drive/` | **Lands with these docs** (`drive-manifests/U4-games-manifest.tsv`; dedupes recorded) |
| U5 | VM roms/ | 14 | 1,806,907,389 | `Bannon/arcade-roms/` | **Lands with these docs** (`drive-manifests/U5-arcade-roms-manifest.tsv`; from S4 `roms.sha256`) |
| U6 | aki-n64 intermediates | 10,153 | 480,599,346 | `Bannon/aki-n64-intermediates/` | **Lands with these docs** (`drive-manifests/U6-aki-n64-intermediates-manifest.tsv`); byte-identical copy already in repo via #1858 |
| U7 | urban-reign intermediates | 832 | 85,738,343 | `Bannon/urban-reign-intermediates/` | **Lands with these docs** (`drive-manifests/U7-urban-reign-intermediates-manifest.tsv`); byte-identical copy already in repo via #1855 |
| **Total** | | **16,293** | **14,851,184,167** (≈ 13.83 GiB) | | |

Dedupes (recorded in the U4 manifest): No Mercy `.z64` twin 33,554,432 B
(upload once as the no-mercy-rom/ copy); 3 files shared with U5, 77,754,283 B
(upload once in U5's `Bannon/arcade-roms/`).

Prep is 100% complete and verified: U1 25/25 sha256 spot-checks incl. all 10
largest (packed into 3 slices: 3.60 + 3.60 + 3.14 GiB; RAR in slice 1); U2/U3
full re-hash, 0 mismatches; U4 all 13 hash-verified, dedupes applied; U5 VM
listing re-verified; U6/U7 full hash walks. No bad filenames / case-dupes in
any set. Sources re-verified exact again before attempt 2 — no discrepancies.

**None of the 7 sets is on Drive.** Verified via VM rclone (S4): `Bannon/`
holds only `2K26-source/`; 11 targeted probes all "directory not found".

## ⛔ THE SHARED-CLIENT QUOTA BLOCK — do NOT re-attempt on the shared client

Two upload attempts, 13+ hours apart, both stopped on the SAME error before
any file reached Drive:

| Attempt | When | What happened |
|---|---|---|
| 1 | 2026-11-24 ~00:15 EST (05:15 UTC) | The driver's first Drive call (sanity `rclone size drive:Bannon/2K26-source`) failed after ~4.5 min of rclone-internal retries: `googleapi: Error 403: Quota exceeded for quota metric 'Queries' ... drive.googleapis.com ... project_number:202264815644 ... RATE_LIMIT_EXCEEDED, defaultPerMinutePerProject (840,000 req/min)`. Exhaustion persisted across multiple minute windows. |
| 2 | 2026-11-24 ~13:39 EST (18:30–18:34 UTC) | Quota gate PASSED at 18:30:44 UTC (`rclone size` = 9,319 objects / 326,721,001,798 B exact) — but the driver's identical sanity check ~2 min later (18:34:30 UTC) 403'd with the same error. |

**The quota is FLAPPING at the boundary, not cleared:** one call passes, the
next (2 min later) fails. A passing gate does NOT predict a passing run. A
13.86 GiB upload run cannot survive this.

Root cause: project `202264815644` is **rclone's shared default OAuth
client** — the per-minute quota is shared by all default-rclone users
worldwide. This is NOT a daily quota exhaustion and NOT an auth/token failure
(the identical call succeeded ~10 min before attempt 1, and passed the gate
in attempt 2). Both lanes correctly hard-stopped per the rate-limit rule (no
retry, no sleep-and-retry, no further Drive requests in the attempt). The
driver aborted before any rsync staging in both attempts; the VM was left
clean both times (empty stage dir removed, no rclone processes, /dev/shm 5.9G
avail, disk untouched at 100% full).

**Coordinator decision: STOP re-attempting on the shared rclone OAuth
client.** Two attempts 13+ hours apart both stopped on the same per-minute
quota, and attempt 2 proves even a passing gate flips within minutes.

## The dedicated-OAuth-client path (a Mars decision)

The realistic path forward is a **dedicated rclone OAuth client ID** (own
Google Cloud project quota instead of the shared `202264815644` project).
That needs **Mars's sign-in** to create/authorize — a coordinator/Mars
decision, flagged to the parent. It is now the realistic path, not a
fallback. Until the dedicated client lands, the resume kit stays ready and
the driver stays idempotent.

## Resume kit (workdir — NOT in this push)

Location: `~/workspace/landing-round2-2026-11-23/lane-drive-round3/`

| File | What |
|---|---|
| `drive-upload.sh` | Idempotent driver (`drive-upload.sh all`; rclone copy skips what's there; slices verified with `rclone check` then deleted) |
| `RESUME.md` | Full resume note (both attempts, verified source totals, how to resume) |
| `STATUS.txt` | Attempt status lines |
| `prep.py` / `prep.log` | Prep evidence |
| `U2/U4/U5/U6/U7-*-manifest.tsv` | The 5 generated manifests (copies land with these docs under `drive-manifests/`) |
| `u1-slice{0,1,2}.lst/.json` | U1 slice lists |
| `u2-files.lst`, `u4-files.lst` | File lists |
| `pwm-free-manifest-repo.tsv`, `g5-DRIVE-MANIFEST-repo.tsv` | Repo manifests fetched for verification |
| `quota-gate.log`, `upload.log`, `upload-attempt1.log`, `driver-stdout*.log` | Attempt evidence |

Resume (only in a LATER attempt, once the quota path is fixed — never
re-run Drive calls in the same attempt as a rate-limit stop):
`cd lane-drive-round3/ && setsid nohup bash drive-upload.sh all >
driver-stdout.log 2>&1 < /dev/null & disown`. If it stops again on the
sanity check, the quota is still exhausted — wait longer / use the dedicated
client.

## Open Drive decisions (Mars / parent)

| Item | Detail |
|---|---|
| 94 GB FitGirl zeros | wwe2k25-fitgirl fg-01+fg-02, 87.84 GiB, 28.9% of the remote. The `[FitGirl]` excludes never matched during phase 1, so 2K25 sparse files uploaded as 94 GB of zeros; the remote MANIFEST was wrong. NOT deleted — **Mars's call** (delete or keep). |
| 12,561 post-transfer files (14.36 GiB) | ALL post-transfer lane work (by inode ctime; 0 before/during the copy window) — NOT copied to Drive. Follow-up sync decision. List at `drive-evidence/post-transfer-missing-12561.txt` (landed with these docs). |
| DODI repack | NOT started (VM disk 100% full; +200 GB expansion blocked on Oracle console sign-in — main chat owns). |
| Dedicated OAuth client | Needs Mars's sign-in (see above). |

## VM disk (context for the Drive route)

Oracle VM disk 100% full (45 MB free at last reading; shrinking ~1 MB/hr).
All Drive work streams via `/dev/shm` (5.9G avail) in slices — no staging on
the VM disk. Do NOT touch qBittorrent (PIDs 111901 + 119774) or the PPP
listener. The +200 GB expansion (trial credits, approved by Mars) is still
blocked on the Oracle console sign-in.
