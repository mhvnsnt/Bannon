# Retarget-moves landing record (Data API only, no git)

PR: https://github.com/mhvnsnt/Bannon/pull/307 (open, mergeable=true)
Branch: muse/retarget-moves vs muse/web-upgrade
Base at branch creation: b740b8b46efdb1f2914d2aeb47769cbcdb80be89
  (post-#296 merge; head had moved from d9c00a1b during the lane — the
  base files were fetched fresh from b740b8b4)
Head: 3cf1df42b83356f6bcda7a7340ef4122f548a898

## Commits (2, all via api_push.py, Data API only)
1. 9faf490990ef — payload: 106 files (~10.9 MB): retarget core + TS
   bridge + vendored three.ws + Brutal-Fist engine + 20 baked clips +
   sources + docs + the two merged JSONs
2. 3cf1df42b833 — engine HTMLs: BANNON_RETARGET brick inserted after the
   BANNON_CLIPS2K26 brick in BANNON_v150.html + BANNON_v150.src.html

## Totals
108 files: 104 added (package, minus LANDING/REPORT/VERIFICATION.md and
the __pycache__ .pyc), 4 modified (clip_conventions.json,
clips_available.json, 2 engine HTMLs), 0 deleted.
+17,280 / -335 lines per the PR diff.
Blob verification: 108/108 match on origin (0 missing, 0 mismatch).

## Merges (Step 2 — merged, not copied over)
- clip_conventions.json: +20 entries (665 -> 685 decided, total 985 ->
  1005). Format preserved (indent=1 round-trip byte-identical).
- clips_available.json: +20 names (count 1444 -> 1464), added to BOTH
  names and keys (keys is the uppercase lookup-key parallel; the 20
  names are already uppercase). Format preserved (compact separators,
  ensure_ascii=False round-trip byte-identical). generated -> 2026-11-21.

## Brick insertion (Step 3)
Inserted immediately after the CLIPS2K26 brick's closing </script> in
BOTH engine HTMLs (the PR #210/#257/#268 pattern; LANDING.md named only
v150.html but .src.html carries the same bricks). +84,953 bytes each.
Original bytes verified intact except the insertion; script tags
balanced (+1 open / +1 close per file).

## Verification (Step 4 + extras)
- verify_retarget.cjs: 11/11 pass from the package AND 11/11 against a
  simulated repo root (test 5 maps 52 tracks on the real first AnimIT
  clip 05F95E44A08C8A1B, vs 22 on the staging sample — pass/fail is
  what matters, per LANDING.md).
- sync_check.cjs: OK. Re-bake: 20 baked, 0 failed, byte-identical.
- tsc --noEmit: CLEAN on the bridge + all non-reference engine files
  (three 0.182 types; closes the lane's owed tsc item; 4 documented
  reference-only files excluded; v10 .ts-extension imports need
  allowImportingTsExtensions, a config flag, not a code defect).
- 29/29 .ts files parse-clean; .mjs + .py syntax-checked.
- Secret scan (manual pattern scan; gitleaks not installed): clean.

## Landing fixes (in this PR, not the lane package)
- verify_retarget.cjs: in-repo fallback paths were wrong (flat
  assets/moves/clip-joint-hashes.json + clips-animit/ do not exist —
  PR #231 landed them under assets/moves/2k26/). Now tries staging,
  then 2k26/ paths, then flat paths.
- docs/RETARGET-PULL.md: same path correction in the source table.

## CI status
mergeable_state: unstable — same 8 failures as every other open PR
(#294, #297) and the merged #296 (gate, Build Node.js Backend x2,
Verify Unreal Module Wiring, guard, instruction-gate, integrity x2;
Unreal C++ skipped). Chronic repo-wide failures, not caused by this PR;
integrity also fails on the base commit itself. PR #296 merged with the
identical pattern.

## Owed (not this lane)
First in-browser playtest on a real 2K26 GLB, especially the AnimIT
axis remap eye-check (LANDING.md step 6). NM .npy clip pack untouched
(held on an execution-risk flag).
