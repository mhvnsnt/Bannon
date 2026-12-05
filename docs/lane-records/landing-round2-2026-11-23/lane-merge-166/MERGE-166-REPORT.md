# #166 MERGE — DONE

**Merge commit:** `0ae60cbfba142c1a2fe8314087d56b71c0c5f948`
**Merged at (GitHub):** 2026-11-24T22:22:44Z · **PR #166:** closed, merged, `merge_commit_sha` = the merge commit
**Parents:** `9ebfa7b3c57d43996edfb53702029fa717a9a74a` (main) + `d9814567ede0247befc10bb1ba4b54aba203e17b` (muse/wrestling-arcade)
**Root tree:** `d0677ce0f3ecd5ddc5cb80adbc153cdb30d322a2` · **Union README blob:** `dd0f4d3df172e06019f3666e0ac2f217d4f7a6d0`

## Re-verification (against current heads, before merging)
- Merge-base unchanged: `e8ba2804ca79` (ahead=128, behind=1391, diverged).
- Live diff: **20,610 files / 2,388.6 MB** (scope said 20,571 — the +39 reconcile exactly:
  34 `docs/handoffs/round2-round3/` files from #574 + 5 `docs/handoffs/ps2-player-push/` files from #556;
  zero files from the scope manifest missing).
- Classes: ARCADE-ONLY 20,588 / CLEAN-APPLY 15 / ALREADY-ON-MAIN 6 / **CONFLICTING 1**
  (the README) / ON-WEB-UPGRADE-ONLY 0 / WEBUP-DIFFERS 0. The 15 clean-apply and
  6 already-on-main files are identical to the scope's lists. Web-upgrade head
  unchanged (`d572784c`); its `arcade/` + `moveset-creator/` trees still byte-identical
  to main's — the independence finding holds.

## Execution
- Manual Data-API merge commit per SCOPE-166.md §5 plan (d). 16 trees created
  (subtree reuse: 434 dirs contain diff files, only 16 needed new trees).
- **422 timeout on attempt 1:** the full-entries POST for the 572-entry `docs/`
  tree timed out server-side (after `arcade/` + the union blob succeeded).
  Fixed by switching to `base_tree` + diff-only entries per tree (largest POST
  after the fix: 185 entries; docs/ became 4 entries), plus resume state
  (`created-trees.json`) and retry-on-422/5xx for blobs/trees. Attempt 2 ran
  clean in 24 API calls. The union blob and `arcade/` tree SHAs matched attempt 1
  exactly (content-addressed idempotency confirmed).
- Heads re-checked live before the commit and before the ref update; main did
  not move during the merge. Commit message carries the `Merge pull request #166`
  line + the note that the PR body's "Do not merge" is superseded by Mars's
  land-everything round-3 order (2026-11-23 22:08).

## Verification (verify_merge.py — ALL CHECKS PASSED)
- Commit tree/parents/message all correct; main ref == merge commit at verify time.
- **Blob-by-blob: 40,789 expected / 40,789 actual — 0 missing, 0 extra, 0 SHA mismatches.**
  Per dir: arcade/ 5,072 · docs/ 17,674 · moveset-creator/ 15,498 · tools/ 2,220 ·
  ts-spaces/ 242 · space-versions/ 80 · voices/ 3.
  (Dry-run printout counts differed by 4/1/11 — the printout formula double-counted
  modified + already-on-main files; the blob-map comparison is authoritative and
  reconciles exactly.)
- Union README blob content == local union file; contains both sides' sections.
- PR #166 auto-marked merged by GitHub (no manual close needed).

## Files in this workdir
- `reverify.py` + `reverify.log` — refreshed classification (`classification2.json`, `manifest2.tsv`)
- `build_merge.py` + `dry-run.log` + `execute.log` (attempt 1, 422) + `execute2.log` (success)
- `union-readme.md`, `merge-commit.json`, `created-trees.json`, `verify_merge.py` + `verify.log` + `verify-result.json`
- `tree-*.json`, `heads.json`, `compare.json`, `diffset2.json` — raw API evidence

## Notes for the parent
- Main grew by ~2.39 GB / 20,610 files as scoped. Nothing else was merged.
- The Bannon sweep's final web-upgrade→main merge is still independent (zero overlap);
  its base is now `0ae60cbf` instead of `9ebfa7b3` — it should re-check its base at merge time.
- Rate budget was 4,180 at start; the whole lane used well under 200 calls.
