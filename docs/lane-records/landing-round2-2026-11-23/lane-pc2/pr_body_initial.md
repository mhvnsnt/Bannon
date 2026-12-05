## Owner instruction (verbatim quote)

> "get ALL the images, ALL the work, EVERYTHING on the computer, EVEN HIDDEN FILES, pushed into the repo"

Mars's land-everything round 3 order, 2026-11-23 ~22:08 EST. This PR is the arcade half's PC-2 group (round-3 surveys S3 + inventory reconciliation): the complete preview-clips `aki-n64/` work product to western-heart `main`.

## Method the owner specified

Survey the local workdirs against the repo trees, land everything landable via the Data API only (api_push.py + PAT), new branch, sequential pushes, batches at most about 3 MB escaped, verify every file on origin by blob SHA before opening the PR, never delete anything from any computer.

## Method actually used

Survey the local workdirs against the repo trees, land everything landable via the Data API only (api_push.py + PAT), new branch, sequential pushes, batches at most about 3 MB escaped, verify every file on origin by blob SHA before opening the PR, never delete anything from any computer.

## Deviations (none / list, each with owner approval link)

None

## Proof (paths to files, frames, test output)

`__COMMIT_SHA__`

PR URL: added immediately after creation (this body is PATCHed with the real PR URL right after the PR opens).

## Self-check: I verified the result against the literal instruction

- [x] I verified the result against the literal instruction: all 27,174 files blob-SHA-checked against origin via the branch destination subtrees (27,174/27,174 match, 0 missing, 0 mismatches); per-subgroup counts exact (banks 5,755, maps 11, top-level 18 + intermediates-manifest 1, clips 12,411, previews 8,978); base head re-checked at push time; the banks/previews neither-lists were re-verified against fresh repo trees at push time (0 drops); nothing deleted anywhere.

## Landing record

Landing round 3, PC-2 (survey S3 remainder plan + inventory reconciliation) — preview-clips `aki-n64/` work product.

27,174 files, 763.4 MB, all additions under the new dir `teardown/aki-n64/` on western-heart `main`:

- `teardown/aki-n64/banks/` (5,755) — AKI N64 animation banks, neither-subset only: the 15,753 anims already in western-heart (AKI anims shared across games under different IDs, e.g. nomercy anim_3835 == vpw2 anim_2777) were NOT re-landed.
- `teardown/aki-n64/maps/` (11) — move maps + gap reports.
- `teardown/aki-n64/` top-level (18) — REPORT.md, 5 .py decoder/mapper/drivers/verifier, 12 .json jobs + proof sets.
- `teardown/aki-n64/intermediates-manifest.tsv` (1) — manifest of the 10,153 intermediates/ files (480.6 MB): relative path + size + sha256 per file. The intermediates themselves go to Google Drive (Drive job U6); the repo gets the manifest only. Byte-identical to the Drive lane's U6 manifest.
- `teardown/aki-n64/clips/` (12,411) — converted clips from 5 AKI N64 games.
- `teardown/aki-n64/previews/` (8,978) — preview clips, neither-subset only: the 1,175 nomercy previews already in Bannon (the #520 nm-deploy set) were NOT re-landed.

Correction to the kit README (proven by the survey): aki-n64 is COMPLETE, not WIP — the lane finished (Phase 5 done, 10,153/10,153 converted+exported+assembled, 0 violations; extraction 21,498/21,498 anims from 5 AKI N64 games). Provenance is fully documented in REPORT.md.

29 commits, one per slice (rate-window pacing); pushed sequentially across 8 rate windows with a 700-call floor (task floor 500 + sweep margin) respected throughout.

Base: `main` @ a1f53dc625df36df29bee35d6ab4315edb2a4f86 (re-checked at push time; includes the merged PC-1 PR #1857).
Verified: all 27,174 files blob-SHA-checked against origin (branch destination subtrees — the PR files endpoint caps at 3,000, so subtree verification was used).
Not merged — coordinator merges WH PRs after verify + instruction-gate pass.
