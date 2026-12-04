# p-moves-b — PORT LOG

**Status: DONE — PR #281 open and verified** (2026-11-21 ~19:52 EST)

- PR: https://github.com/mhvnsnt/Bannon/pull/281
- Branch: `muse/port-main-studies` @ commit `74483e707f095ba998fd11c901059161a3eec598`
- Base: `muse/web-upgrade` @ `2765971dbea443633e41e8c840f1419d5aa281f4` (re-checked at start and immediately before landing; head did not move during the lane)
- Source: main @ `a27baf73`
- New tree: `23bf8f9b87bfac8bf041a72dde14712848ffc9db`

## Files ported: 1,340 (1,305 ADD + 35 MOD-clean)
- #136 K3 study, #137 M3 No Mercy moves, #139 K1 study, #142 K2 study + #245 remaining non-engine files
- Total 87.6 MB; largest file under 25 MB; all mode 100644
- Skips honored: AGENTS.md (p-bios), BANNON_v150.html / .src.html (p-engine) — none in file list
- Nothing dropped, nothing blocked

## Method
- API-only, no local clone. Blobs reused by SHA from main's tree — no blob creation, content byte-identical to main.
- First tree-create call returned a transient GitHub "Server Error"; immediate retry succeeded.
- Secret check: gitleaks not installed; grep over a 15-file stratified sample of fetched blobs (token/API-key/private-key patterns) — no hits. Content is already merged on main, so no new secrets introduced.

## Verification (all on origin)
- New tree fetched recursively: all 1,340 files present with main's blob SHAs; zero non-lane files changed vs base; blob count = base 27,791 + 1,305 = 29,096 exactly
- PR files API (14 pages): 1,340 entries, exact set match to lane list (0 missing, 0 extra); statuses 1,305 added / 35 modified
- Contents API SHA spot checks on the branch: 20/20 match main
- PR: open, targets muse/web-upgrade, mergeable: true, mergeable_state: unstable, +3,829,608 / −34

## Note for coordinator
- Core rate limit was 3,767 at lane start, 705 remaining after verification (hourly window). Other lanes share this token budget.
- Scratch: `lanes/p-moves-b/scratch/` (tree-wu-current.json = current head tree; tree-wu-old.json = previous attempt's stale tree; tree-new-verify.json = landed tree).
