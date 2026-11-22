# Pull-morphs landing record (Data API only, no git)

PR: https://github.com/mhvnsnt/Bannon/pull/299 (open, mergeable=true, mergeable_state=unstable)
Branch: muse/pull-morphs vs muse/web-upgrade
Base at branch creation: b740b8b46efdb1f2914d2aeb47769cbcdb80be89
Head: ef5f21b80d61130a772032b8bea16cb6af5ede1d

## Commits (2, all via landing/api_push.py, Data API only)
1. d162fff6b894cc1a306efd9f586bbed09f2cf684 — morph systems data (44 files, ~6.96 MB)
2. ef5f21b80d61130a772032b8bea16cb6af5ede1d — BANNON_MORPHS brick appended to both engine HTMLs

## Totals
46 files: 44 added, 2 modified, 0 deleted. 63,549 additions, 0 deletions.
Blob verification: 46/46 match on origin (0 missing, 0 mismatch) —
landing/verify_blobs.py recomputes git blob SHAs from local files and
compares against the branch tree on origin.

## Checks
- Base re-verified before branching: b740b8b4 (had moved from 60a89fbc/d9c00a1b).
- No path collisions with the base tree (35,437 entries, not truncated).
- Brick append verified: original engine bytes intact as prefix, appended
  tails byte-identical to the brick file, marker count 1 in each engine.
  BANNON_v150.html 5,756,770 -> 5,782,036 bytes; .src.html 5,642,340 -> 5,667,606.
- node --check on the extracted brick script: OK (1 script block).
- Secret scan (gitleaks not installed — manual pattern scan over all text
  payload + strings scan over all 9 PNGs): 0 findings.
- BANNON_CUSTOMIZE is NOT in the engines yet at this base — the morphs
  providers no-op honestly until the CUSTOMIZE engine lands (same as the
  NM lane's bricks; the morphs brick retries on DOMContentLoaded and
  exposes BANNON_MORPHS.register()).

## Excluded (workdir-only, per LANDING.md)
ready-to-land/LANDING.md + PR_BODY.md (coordinator paperwork), workdir
verify/ (harness + render scripts), sources/ (raw pull staging).
The NM .npy clip pack was not touched (held on an execution-risk flag).
