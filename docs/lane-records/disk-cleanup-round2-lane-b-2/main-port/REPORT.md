# Lane p-moves-a — REPORT (RESUME, completed 2026-11-22 ~01:04Z)

## Result
- **PR #282** — https://github.com/mhvnsnt/Bannon/pull/282
- Branch `muse/port-main-movesets`, 1 commit `46b7afa96689eb9327ea973377b8e51a76f62487`
- Base `muse/web-upgrade @ 2765971dbea443633e41e8c840f1419d5aa281f4` (head re-checked at start; unchanged since resume)
- Source: `main @ a27baf73`
- **410 / 410 files ported** (407 ADD + 3 MOD-clean, main's version). Nothing dropped, nothing blocked.

## Verification evidence
- Fresh recursive fetch of the web-upgrade tree at start: identical to the previous attempt's snapshot (29,791 entries, not truncated) — head had not moved.
- Rebuilt the tree payload against the current head with the incremental subtree method (single big tree POST had 422-timed-out in the previous attempt). Rebuild reproduced the exact root tree SHA `71e3d48ec0fb69ef55a82a79798ae6b6ba2a39c3`.
- Pre-push diff of the new tree vs web-upgrade head: exactly the 410 lane files, no other adds/changes/removals; all 410 blob SHAs equal main's.
- Post-push: recursive tree fetch of `muse/port-main-movesets` — 410/410 present, 0 SHA mismatches vs main.
- Contents-API SHA spot checks: 8/8 OK (incl. all 3 MOD-clean files).
- PR files list (paginated): exactly 410 files — 407 added, 3 modified; 0 missing, 0 unexpected. +7,290,126 / −281.
- PR state: open, mergeable: true, mergeable_state: unstable (checks pending/unstable, not a conflict).
- Secret scan: all 410 files streamed through grep fallback (gitleaks NOT installed in this environment) — GitHub PAT / AWS / private-key / API-key / Slack / Stripe / JWT patterns: 0 hits. One transient fetch error (`vpw2_slot_map.json`, connection reset) retried successfully, 0 hits.
- No file >25 MB (largest ~3.3 MB); total ~189.5 MB. No blob creation — all blobs reused by SHA from main's tree.

## Rate-limit note (coordinator)
- At completion: **556 / 5,000 core calls remaining**, reset 01:20:42 UTC.
- This lane's verification used tree-level checks (recursive tree fetches) + only 8 per-file contents-API calls. The secret scan used 410 blob GETs (chunked, in-memory, nothing saved to disk).

## Scratch
`~/workspace/bannon-main-port/lanes/p-moves-a/scratch/` — build_tree.py, scan_secrets.py, tree-main/tree-web/tree-new/tree-branch.json, new-tree-result.json, commit.json, branch.json, pr.json, secret_scan_*.json.
