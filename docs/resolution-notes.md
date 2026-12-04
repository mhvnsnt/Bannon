# PR #424 — other conflicting / related files: resolution notes

Built 2026-11-23 from the HANDOFF_CURRENT_WORK.md and CHECKPOINT.md fetches
alone (main + muse/web-upgrade). No other files were fetched; anything marked
NEEDS-FETCH below is genuinely unverified, not guessed.

## 1. docs/HANDOFF_CURRENT_WORK.md — RESOLVED BY UNION (this task)
- `handoff-reconciled.md` in this directory. Shared head (288 lines) kept once;
  main tail is a strict subsequence of the web tail, so the union is the web
  tail order with provenance markers (2 SHARED blocks, 2 WEB-ONLY blocks).
- Stale-note warning: the web tail's consolidation section says its base was
  "91,203 chars at branch base c1fe9df" and main was "101,414 chars at eb352e4".
  The web copy fetched for this reconcile is 115,919 chars (blob c1741242) —
  the branch has moved since that note was written. Do not quote the 91,203
  figure as current.

## 2. CHECKPOINT.md (repo root) — RESOLVED BY UNION (this task)
- `checkpoint-reconciled.md` in this directory. The two versions are different
  documents (zero shared non-empty lines): web = standing save-point, main =
  one-batch land-all record. Both kept verbatim; 6 CONFLICT-TO-RESOLVE items
  flagged at the end (appended/live 0% vs A0-live; Sdb encrypted vs decoded
  PR #227; structure 12/28 vs 17/28; stale same-head claim; which file is
  canonical; stale `HANDOFF.md` pointer).
- Follow-up decision needed: one canonical CHECKPOINT.md, or move the batch
  record to a dated file.

## 3. docs/CHECKPOINT.md — NEEDS-FETCH, do not assume
- The web-side handoff consolidation section states `docs/CHECKPOINT.md` was
  created in that PR because "no CHECKPOINT.md existed in the repo at root or
  `docs/`, verified by code search, 0 results". The root CHECKPOINT.md fetched
  here exists on BOTH branches, so that "0 results" claim is either stale or
  was about a different moment. Whether `docs/CHECKPOINT.md` exists on main,
  and whether it duplicates the root file, was NOT fetched — check before any
  delete/rename of CHECKPOINT.md.

## 4. HANDOFF.md (repo root) — NEEDS-FETCH, likely stale pointer
- Web CHECKPOINT.md says "Read `HANDOFF.md` first". The live handoff file is
  `docs/HANDOFF_CURRENT_WORK.md`. A root `HANDOFF.md` may or may not exist on
  either branch; if it does, it is a third handoff copy and a further conflict
  candidate. Fetch `HANDOFF.md` on both refs before resolving the pointer.

## 5. docs/HANDOFF_2K26_100_PERCENT.md — referenced, state NOT verified
- Referenced by both checkpoint versions as the consolidated 100% handoff.
  The web handoff says it was "created in the repo, corrected" in the
  consolidation PR; the main checkpoint's Batch 1 notes cite its §6/§2. Its
  existence/content on main vs web-upgrade was NOT fetched — it is a likely
  conflict zone (main Batch 1 vs web-upgrade #401/#409 landings overlap the
  same subject matter). Fetch on both refs before merging #424.

## 6. docs/HANDOFF_PUSH_MERGE_ALL_2026-11-22.md — referenced, state NOT verified
- The web handoff's push/merge-all section says the full handoff for PR #394
  lives in this file "in the same PR". Not fetched on either ref; same
  overlap caveat as #5.

## 7. docs/HANDOFF_REGISTRY_WIRED_2026-11-22.md — referenced, state NOT verified
- Cited by web CHECKPOINT.md for the outcome of the PR #391 merge attempt.
  Not fetched on either ref.

## 8. Overlapping landings named in the brief (NOT independently verified here)
- Main Batch 1 vs web-upgrade #401; main Batch 5 / mod clips vs #409. These
  are named in the task brief, not in the fetched file text I relied on, and
  no clip/manifest file was fetched — so no per-file call is made here. The
  reconciled handoff preserves both sides' claims about the 135-clip mod
  batch (main checkpoint: verified in workspace, land via
  muse/all-animations-mod-moves; web checkpoint: PR open with manifest 234
  rows / 232 files). A clip-manifest diff is still owed before merge.

## 9. No GitHub write performed
- Read-only fetches only (`get_file_contents` on 4 refs). Nothing pushed,
  merged, or edited on the repo. No token/PAT in any file here.
