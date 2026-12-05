# Freeze fix landing record (Data API only, no git)

- PR: #316 — https://github.com/mhvnsnt/Bannon/pull/316
- Branch: muse/freeze-fix-rapier-step @ c0eac8e170dc230f516d7a7d79d5e68d5afac0b3, vs muse/web-upgrade
- Base: web-upgrade @ 28b8d64a08731d16b01168d04828542f6d7b99b9 (merge of #269)
- Files: 2 modified, 0 added, 0 deleted — exactly ONE line changed per file (line 15773 in both)
  - BANNON_v150.html — blob 5e50f7963bfd…, 5,915,304 B (base was 5,915,101 B)
  - BANNON_v150.src.html — blob fb300a2ad6e0…, 5,800,874 B (base was 5,800,671 B)
- Patch: FREEZE_FIX.md one-liner — `w.step()` inside `BPHYS.step` wrapped in
  try/catch; on throw: count (`window.__rapierStepErrs`), log first 3,
  drop time debt (`_acc=0`), break the substep loop.
- Base-check (#309 lesson): head + both engine-file blob SHAs re-verified
  immediately before pushing (check_base.py, chained with the push in one
  command) — head 28b8d64a, both files UNCHANGED since fetch. api_push.py's
  parent commit printed as 28b8d64a0873 — matches the patched-from head.
- Splice, not rebuild: the dist was NOT rebuilt with build_web.cjs. The
  BPHYS module is inlined byte-identically into the dist (region diff
  lines 15500–15900 identical; the target line is byte-identical at line
  15773 in both files), so the splice is provably equivalent for this
  change — and a full rebuild would have pulled in the pre-existing
  ~2,920 lines of src/dist drift that the reconcile lane owns. Same
  pattern as the showcase (#291) and v1.0.11 (#303) landings.
- Line-number note: FREEZE_FIX.md says src line 14375 / built line 15759;
  the live head has the line at 15773 in BOTH files (base moved since the
  doc was written). Verified by grep before patching.
- Verification:
  - node --check PASS on the enclosing script block (lines 14703–17380)
    extracted from the patched src file, and on the patched line alone.
  - diff base vs patched: exactly 1 line changed per file, identical change.
  - Blobs verified on origin: 2/2 match by git blob SHA + size; origin blob
    contents fetched back and confirmed byte-identical to local, with the
    try/catch present in both.
  - PR diff via API: +2/−2 code lines total (one per file), no other changes.
  - Secret scan: manual pattern scan of the changed line — clean (no keys,
    tokens, or secret-like strings). Gitleaks binary not installed on this VM;
    the change is a single JS line with no secret-bearing content.
- PR state: open, mergeable: true, mergeable_state: unstable (chronic
  repo-wide checks issue, same as other PRs — not this PR).
- NOT done (not part of this fix): Rapier upgrade, world.timestep = 1/120,
  world rebuild on persistent throws — all follow-ups in FREEZE_FIX.md.
- NOT merged — the merge coordinator owns that.

Workdir: ~/workspace/bannon-movement/fix/freeze-landing/
  staging/ (pristine base files + BASE.json), patched/ (patched files),
  manifest.tsv, PR_BODY.md, blob_state.jsonl, fetch_head.py,
  apply_patch.py, check_base.py.
