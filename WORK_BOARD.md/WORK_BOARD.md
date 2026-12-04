# WORK BOARD — who is working on the web build right now

**Read this file before you touch `BANNON_v150.html`, `BANNON_v150.src.html`, or anything in `src/modules/`.** It exists because in late 2026 two agents worked the two ends of the web build without looking at each other's work and the files drifted into 378 conflict blocks (see AGENTS.md, LOOK-AT-THE-OTHER-END LAW).

## The rules

1. **Look before you start.** Read the Active Claims table below, then read the other end's recent commits: `git log --oneline -10 -- BANNON_v150.html` AND `git log --oneline -10 -- BANNON_v150.src.html src/modules`. If someone is mid-work in your area, do not start a second, conflicting edit — coordinate in your claim line or pick a different area.
2. **Claim before you edit.** Add one row to Active Claims: today's date, your agent/session name, the exact files or module(s), and one plain sentence on what you are doing. One claim per work item.
3. **One end edits, the other end follows in the same commit.** All changes go in through `BANNON_v150.src.html` / `src/modules/*.js`, then `node scripts/build_web.cjs` (AGENTS.md build contract). An emergency direct edit to `BANNON_v150.html` is only finished when the same commit reconciles it back into the source (`node scripts/reconcile_src_dist.cjs`) and `node scripts/build_web.cjs --check` is green.
4. **Close your claim when you stop**, finished or not, and say the build state you left behind (`--check` green/red) in the claim row. A stale claim older than a day with no commits is free for the next agent to take over — note the takeover in the row.

## Active claims

| Date | Agent | Files / area | Doing what | State left behind |
| --- | --- | --- | --- | --- |
| 2026-12-04 | Muse (owner's main session) | Repo process files only: `WORK_BOARD.md`, `.github/workflows/src-dist-sync.yml`, `AGENTS.md` (new law) | Setting up this board, the per-push sync check, and the look-at-the-other-end law after the two-agent drift | Game files untouched by this change |
| 2026-12-04 | Muse (owner's main session) | `BANNON_v150.html` + `BANNON_v150.src.html` + `src/modules` (LOCAL copies only, not yet in this repo) | Keep-everything merge of the drifted ends is built and verified in sync locally; un-weaving pass (untangling two interleaved zones so the merged file runs) is in progress locally | Repo copies still drifted until the owner approves landing the merged files |

## Recently closed

| Date | Agent | What happened |
| --- | --- | --- |
| 2026-11-21 | (session unknown) | Last time the shipped file and the source build agreed: commit 0ffa658797, "Weapons + ladder finishers + physics replacement". Everything after this drifted. |
