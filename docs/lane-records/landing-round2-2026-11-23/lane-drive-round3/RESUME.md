# Drive-uploads lane — STOPPED on Google Drive API rate limit (resume note)

**Attempt 2 — 2026-11-24 ~13:39 EST (18:39 UTC): STOPPED AGAIN on the same quota. 0 of 7 jobs uploaded. Nothing has reached Drive in either attempt.**

## Attempt 2 (this lane, e3d89e02)

- Quota gate PASSED at 18:30:44 UTC: `rclone size drive:Bannon/2K26-source` returned
  9,319 objects / 326,721,001,798 B (exact match). /dev/shm 5.9G avail, rclone binary
  present at /dev/shm/tbtools/rclone, VM bannon-oracle-vm reachable.
- Source re-verification (all match prep exactly): U1 614 pwm-free files +
  1 RAR = 615 / 11,105,697,383 B; U2 list 3,697 lines; U3 973 / 304,560,923 B;
  U4 list 9 lines; U6 10,153 / 480,599,346 B; U7 832 / 85,738,343 B. No discrepancies.
- Driver (`drive-upload.sh all`, launched 18:32:37 UTC) ran its own sanity check
  ~2 min after the passing gate — and 403'd at 18:34:30 UTC with the SAME error:
  `googleapi: Error 403: Quota exceeded ... drive.googleapis.com ...
  project_number:202264815644 ... RATE_LIMIT_EXCEEDED, quota_limit:
  defaultPerMinutePerProject (840,000 req/min/project).`
- **The quota is FLAPPING at the boundary, not cleared:** one call passes, the
  next (2 min later) fails. A full 13.86 GiB upload run cannot survive this —
  even a passing gate does not predict a passing run. Per the hard-stop rule,
  NO further Drive requests were made in this attempt (no retry, no
  sleep-and-retry). The driver aborted before any rsync staging.
- VM left clean: empty stage dir `/dev/shm/drive-stage/` removed, no rclone
  processes running, /dev/shm 5.9G avail, disk still 100% full (untouched).
- Evidence: `quota-gate.log` (passing gate), `upload.log` (attempt-2 driver run
  appended after the `=== RESUME ATTEMPT 2 ===` marker), `upload-attempt1.log`
  + `driver-stdout-attempt1.log` (attempt-1 copies preserved), `STATUS.txt`
  (two FAILED lines).
- **Recommendation for the coordinator/parent:** stop re-attempting on the
  shared rclone OAuth client — two attempts 13+ hours apart both stopped on the
  same per-minute quota, and attempt 2 proves even a passing gate flips within
  minutes. The dedicated-OAuth-client mitigation (own project quota, needs
  Mars's sign-in) is now the realistic path, not a fallback. Until then, the
  resume kit stays ready and the driver stays idempotent.

## Attempt 1

**Date:** 2026-11-24 ~00:15 EST (05:15 UTC). **Status: 0 of 7 jobs uploaded. Nothing reached Drive.**

## What happened

- Prep completed fully (see `prep.log`): all 7 sources verified against surveys + repo
  manifests; 5 manifests generated; U1 packed into 3 slices. No discrepancies anywhere.
- Upload driver (`drive-upload.sh all`, pid 57366) launched 05:11 UTC. VM reachable,
  `/dev/shm` 5.9G avail, stage dir created.
- The driver's first Drive call — the sanity `rclone size drive:Bannon/2K26-source` —
  failed at 05:15 UTC after ~4.5 min of rclone-internal retries:
  `googleapi: Error 403: Quota exceeded for quota metric 'Queries' and limit
  'Previous quota: Requests per minute' of service 'drive.googleapis.com' for
  consumer 'project_number:202264815644'. reason: RATE_LIMIT_EXCEEDED,
  quota_limit: defaultPerMinutePerProject (840,000 req/min/project).`
- That project is rclone's shared default OAuth client — the per-minute quota is
  shared by all default-rclone users worldwide. The exhaustion persisted across
  multiple minute windows (rclone retried ~4.5 min), so it is sustained pressure,
  not a 1-minute blip. NOT a daily quota exhaustion; NOT an auth/token failure
  (the same `rclone size` call succeeded ~10 min earlier: 9,319 objects /
  326,721,001,798 B).
- Per the rate-limit hard-stop rule, NO further Drive requests were made (no retry,
  no sleep-and-retry). The driver aborted before any rsync staging; the empty VM
  stage dir `/dev/shm/drive-stage/` was removed. VM left clean: /dev/shm 5.9G avail,
  no rclone processes running, disk still 45 MB free (untouched).

## State: everything is ready to resume

- Workdir: `~/workspace/landing-round2-2026-11-23/lane-drive-round3/`
- Generated manifests (workdir only, NOT pushed — handoff-docs phase lands them):
  `U2-gallery-anim-manifest.tsv`, `U4-games-manifest.tsv` (dedupes recorded),
  `U5-arcade-roms-manifest.tsv`, `U6-aki-n64-intermediates-manifest.tsv`,
  `U7-urban-reign-intermediates-manifest.tsv`.
- Repo manifests fetched for verification: `pwm-free-manifest-repo.tsv` (621 lines,
  blob 2bab0405a30d), `g5-DRIVE-MANIFEST-repo.tsv` (981 lines, blob eb47f41e055d).
- U1 slice lists: `u1-slice{0,1,2}.lst` + `.json` (3.60 + 3.60 + 3.14 GiB; RAR in slice 1).
- File lists: `u2-files.lst` (3,697), `u4-files.lst` (9 upload files).
- Prep evidence: `prep.log`, `prep.py`. Upload evidence: `upload.log`, `STATUS.txt`.

## How to resume (parent/coordinator decision — new attempt)

1. Wait for the shared-project per-minute quota to clear (unknown duration; the
   2K26 drive lane previously ran with 0 quota errors using the same token, so
   this is a transient pressure spike, not a broken setup).
2. Re-launch the driver: `cd <workdir> && setsid nohup bash drive-upload.sh all
   > driver-stdout.log 2>&1 < /dev/null & disown`
   It is idempotent (rclone copy skips what's there; stages are verified with
   `rclone check` then deleted). If it stops again on the sanity check, the
   quota is still exhausted — wait longer.
3. Optional mitigation if the quota stays exhausted: a dedicated OAuth client ID
   for rclone (own project quota instead of the shared 202264815644 project)
   would remove the shared-quota dependency — but that needs Mars's sign-in to
   create/authorize, i.e. a coordinator/Mars decision, NOT this lane's call.

## Verified source totals (all match surveys exactly)

| Job | Files | Bytes | Dest |
|---|---:|---:|---|
| U1 pwm-free (+ perry-saturn RAR) | 615 | 11,105,697,383 | Bannon/pwm-free/ |
| U2 gallery-anim | 3,697 | 460,559,149 | Bannon/gallery-anim-drive/ |
| U3 KoC2 renders | 973 | 304,560,923 | Bannon/creator-koc2-renders-drive/ |
| U4 games (9 upload; 1 twin + 3 U5-shared deduped) | 9 uploaded of 13 | 607,121,634 | Bannon/games-drive/ |
| U5 VM roms | 14 | 1,806,907,389 | Bannon/arcade-roms/ |
| U6 aki-n64 intermediates | 10,153 | 480,599,346 | Bannon/aki-n64-intermediates/ |
| U7 urban-reign intermediates | 832 | 85,738,343 | Bannon/urban-reign-intermediates/ |

Dedupes (recorded in U4 manifest): .z64 twin 33,554,432 B (upload once as
no-mercy-rom/ copy); 3 files shared with U5, 77,754,283 B (upload once in U5's
Bannon/arcade-roms/).
