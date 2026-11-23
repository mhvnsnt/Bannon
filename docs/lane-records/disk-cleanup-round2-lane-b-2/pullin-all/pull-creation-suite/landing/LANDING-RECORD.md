# WH creation-suite pull landing record (Data API only, no git)

PR: https://github.com/mhvnsnt/Bannon/pull/304 (open, mergeable=true)
Branch: muse/wh-creation-suite vs muse/web-upgrade
Base at branch creation: b740b8b46efdb1f2914d2aeb47769cbcdb80be89
  (re-verified via API before branching; head had moved from 60a89fbc
  — the #296 wave-3i merge — since the task was written)
Head: ae47697357c8eeee1e8134a5404dd08295d3834d

## Commits (4, all via api_push.py, Data API only)
1. d59afe73371b — creation-suite package (43) + bricks (2) + reconciliation doc
2. 6b10cece6c27 — templates + catalogs + geometry-status (357 files, 29.9 MB)
3. af5095183ef5 — parts geometry, large files (138 files, 40.7 MB)
4. ae47697357c8 — parts geometry, remaining (1,427 files, 39.4 MB) + PR #304

## Totals
1,968 files: 1,968 added, 0 modified, 0 deleted. ~115.8 MB.
870,811 additions, 0 deletions. Largest file 5.9 MB (no LFS).
Source: mhvnsnt/western-heart main @ 9c3461db41ff00decc216391ef35fcd8c7e57280.

## Verification
- Blob verification: 1968/1968 match on origin (0 missing, 0 mismatch) —
  verify_blobs.py recomputes git blob SHAs from local files and compares
  against the branch tree on origin.
- Manifest cross-check before pushing: 1,962 fetch-manifest dests + the
  6 authored files == 1,968 staging files exactly (no extras, no gaps).
- Secret scan: gitleaks NOT installed on the VM — manual pattern scan
  over all text files (strict token/key patterns + loose keyword scan)
  and strings scan over all 1,157 binary files: 0 findings.

## Notes
- No git commands were run at any point (Data API only).
- No force-push, no rebase. Branch was created fresh; base did not move
  during the push.
- Batches used --workers 4 (b2–b4); b1 sequential as the validation run.
- The 9 template GLBs are MB-Lab bakes (WH records AGPL-3.0) — landed
  as-is per the brief; MPFB2/CC0 re-bake is a follow-up.
- NM .npy clip pack untouched (held, not part of this package).
- Tooling in this workdir: api_push.py, verify_blobs.py, gh_fetch.py
  (copied from the wave-3i landing lane); manifests + logs in landing/.
