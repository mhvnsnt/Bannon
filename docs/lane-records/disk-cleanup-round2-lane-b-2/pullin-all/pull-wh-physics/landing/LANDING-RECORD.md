# WH physics pull-in landing record (Data API only, no git)

PR: https://github.com/mhvnsnt/Bannon/pull/301 (open, mergeable=true)
Branch: muse/wh-physics-pullin vs muse/web-upgrade
Base: b740b8b46efdb1f2914d2aeb47769cbcdb80be89 (wave-3i merge #296; head had moved from 60a89fbc)
Head: 25936b293f9af0d70b09430ac160345770894910

## Commits (2, all via api_push.py, Data API only)
1. a6c2e193d1e7 — modules + manifest + tools + docs + reference (31 files, 0.91 MB)
2. 25936b293f9a — hand-spliced BANNON_v150.html (6,101,721 bytes)

## Totals
32 files changed: 30 added, 2 modified (src/modules/manifest.json, BANNON_v150.html), 0 deleted.
PR diff: +31,587 / -0 across 32 files.
Blob verification: 32/32 match on origin (0 missing, 0 mismatch).

## Splice (re-derived from current head, not b44ef25d)
- Anchors shifted: BANNON_RULES marker now at line 47315 (was ~45086);
  BANNON_BUCKLES 44733, BANNON_EDITOR 44900, canon alias module 44954.
- The module immediately before RULES is now BANNON_SHOWCASE_MATCH
  (landed via #291); splice inserted after its closing `})();` (line
  47314), before the RULES marker — same <script> block (44732-47563).
- +7,295 lines, -0; module bytes identical to src/modules/; original
  file intact as prefix+suffix (asserted). All 13 BEGIN markers exactly
  once, in manifest order. Extracted spliced <script> block passes
  node --check.
- Manifest merged by TEXTUAL splice (whole-file re-dump is NOT
  byte-identical to origin formatting): 7 -> 20 modules, original 7
  entries untouched. Patch sha256/line counts all verified.

## Verification
- Package hashes 33/33 match MANIFEST.md; harness 127/127 ALL GREEN
  (selfTests 116/116); all 13 modules node --check clean.
- Gitleaks 8.24.3 (downloaded to /tmp for this run): new content
  clean. 32 generic-api-key findings, ALL pre-existing dist content
  (brickNN.* / K26_* identifiers), none in the spliced region or new
  files.
- ChronoGrapple advisory default confirmed (authoritative: false,
  line 897 of BANNON_CHRONOGRAPPLE.js).
- No path collisions on base (all 30 new paths fresh).
- Checks: same 8 failures / 10 runs as PRs #294, #297, #296 (merged)
  — repo-wide gate failures, not caused by this PR.

## Decisions applied
- cannon-es Rapier port kept (one physics engine, same API).
- ChronoGrapple landed ADVISORY; flip is one config flag.
- reference/ -> reference/wh-physics/ (coordinator's call taken:
  first option in LANDING.md).
- NM .npy clip pack untouched (held).

## Owed (not this PR)
- Live smoke test on the built page (status()/selfTest(), real-match
  grab + submission) + phone playtest before Mars sees it.
- The src/dist reconcile (build regenerates dist from src+modules).
