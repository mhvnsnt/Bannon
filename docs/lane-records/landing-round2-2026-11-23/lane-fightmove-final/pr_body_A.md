Round 3 fight/move — Lane A: 7,458 converted 2K26 AnimIT clips (arcade fight/move program, Mars's order 2026-11-23).

7,461 files, ~4.7 GB, branch `muse/land-conversion-7458-r3`, base `muse/web-upgrade` @ `d572784cff75bbf8bd5900b582aff6cd666dc2ad`:
- 7,458 NEW per-clip JSONs → `assets/moves/2k26/clips-animit/<clip>.json` (pure addition; 0 path overlap with the 234 already on web-upgrade, verified at push time)
- `clips-manifest.json` refresh (7,692 rows / 7,690 unique files / 5.24 GB) + `decode-report.json` refresh (decoded 7,559, landed 7,555) — base blob SHAs recorded before overwrite
- `tools/2k26-clips-animit/selection-all-verified.json` extended in place: `clips_not_yet_landed` 4,779 → 0, `converted_clips` 7,458 (this version has NO `retarget` key — see merge order below)

Source: `~/workspace/arcade-fight-move-2k26/lane-conversion/out/` (handoff `HANDOFF-fight-move-conversion-7458-2026-11-24.md`). Decoder: the repo's own `tools/2k26-clips-animit/K26Decode/` (`--decodebank`, .NET 8, vendored MIT). Phase 1 (5,149 mapped) + Phase 2 (2,309 selection completion) both verified 100% on disk, 0 failures, worst quat-norm drift 9.63e-07. 20 decoded-but-non-skeleton clips excluded (recorded in the lane HANDOFF, not silent drops); 4 old motion-65535 clips correctly still unlanded.

MERGE ORDER — this PR first. The B2 retarget-batch PR (`muse/land-retarget-batch-r3`) follows with the MERGED `selection-all-verified.json` (this PR's conversion fields + B2's `retarget` key). Merge this PR, then B2; if the selection file conflicts at B2 merge time, take B2's version (superset).

Verification: all 7,461 files verified on the branch by git blob SHA (subtree method — the PR files endpoint caps at 3,000); the 232 pre-existing clips are byte-unchanged. Head `__HEAD_SHA__`.

Follow-ups (NOT in this PR): the repo clip-map still says `convertible=no` on all 2,329 Phase-2 rows (stale Nov 22 availability flag — content test proves 2,309 are skeleton clips; a clip-map refresh should flip them). Retargeting this new 7,458-clip set onto the universal 175-joint rig is the next retarget pass. FK notes for the retargeter (receiver root snaps are faithful source data — blend, don't treat as corrupt; motion 1672 is a ~6 m fall, not a mat-top move) are in the lane HANDOFF. No L/R flip (Mars's mirror ruling pending).
