## Owner instruction (verbatim quote)

> "get ALL the images, ALL the work, EVERYTHING on the computer, EVEN HIDDEN FILES, pushed into the repo"

Mars's land-everything round 3 order, 2026-11-23 ~22:08 EST. This PR is the arcade half's PC-1 group (round-3 survey S3): the complete preview-clips `converted/` master clip bank to western-heart `main`.

## Method the owner specified

Survey the local workdirs against the repo trees, land everything landable via the Data API only (api_push.py + PAT), new branch, sequential pushes, batches at most about 3 MB escaped, verify every file on origin by blob SHA before opening the PR, never delete anything from any computer.

## Method actually used

Survey the local workdirs against the repo trees, land everything landable via the Data API only (api_push.py + PAT), new branch, sequential pushes, batches at most about 3 MB escaped, verify every file on origin by blob SHA before opening the PR, never delete anything from any computer.

## Deviations (none / list, each with owner approval link)

None

## Proof (paths to files, frames, test output)

`a0099f0865eb9cabd026f8688d3759b9004781ec`

PR URL: added immediately after creation (this body is PATCHed with the real PR URL right after the PR opens).

## Self-check: I verified the result against the literal instruction

- [x] I verified the result against the literal instruction: all 19,999 files blob-SHA-checked against origin via the branch destination subtrees (19,999/19,999 match, 0 missing, 0 mismatches); per-subgroup counts exact (koc2 5,090, koc2-chained 5,090, koc2-phases 8,797, vpw2 1,022); base head re-checked at push time; nothing deleted anywhere; nothing sent to Bannon — the survey proved `converted/` contains NO 2K26 content at all, so the kit README's split instruction is moot and everything belongs in western-heart.

## Landing record

Landing round 3, PC-1 (survey S3 remainder plan) — preview-clips `converted/` master bank.

19,999 files, 4.12 GB, all additions under two new dirs on western-heart `main`:

- `teardown/king-of-colosseum-2/preview-clips/converted/koc2/` (5,090) — master KoC2 clip bank (full clips).
- `teardown/king-of-colosseum-2/preview-clips/converted/koc2-chained/` (5,090) — chained KoC2 clips (same moves, chained form — distinct bytes from koc2/).
- `teardown/king-of-colosseum-2/preview-clips/converted/koc2-phases/` (8,797) — phased KoC2 clips (per-move subdirs, phase files).
- `teardown/virtual-pro-wrestling-2/preview-clips/converted/vpw2/` (1,022) — master VPW2 clip bank.

These are the MASTER source clips the landed previews/ bank was assembled from — not regenerable without re-running conversion from the MVS banks. All three KoC2 sets are pipeline stages (full vs chained vs phased), not dupes. 15 commits, one per slice (rate-window pacing); pushed sequentially across ~6 rate windows with the 500-call floor respected throughout.

Base: `main` @ a130bdf46024db09de7057777c755584cad6463a (re-checked at push time; includes the merged PC-3 PR #1855).
Verified: all 19,999 files blob-SHA-checked against origin (branch destination subtrees — the PR files endpoint caps at 3,000, so subtree verification was used).
Not merged — coordinator merges WH PRs after verify + instruction-gate pass.
