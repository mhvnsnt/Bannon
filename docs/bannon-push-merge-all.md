# Bannon — Push / merge-all record, 2026-11-22

## What was pushed / merged

- **PR #394 OPEN** — https://github.com/mhvnsnt/Bannon/pull/394
  Branch `muse/push-merge-all-2026-11-22` → `muse/web-upgrade`, base `2ce41ce0`.
  2 commits, 19 files, +5,107 lines, mergeable_state `unstable`
  (mergeable, no conflicts; checks not all green / not readable via App token).
  - Commit `7d9c3443` — 18 text files: hidden-assets catalogues + master record,
    Story Mode plan / objectives count / Showcase base, missing arenas +
    Labyrinth spec, Face Club/Shinobi, GM/JCW/Nuketown source trace,
    hidden-assets registry + brick, match-engines / weapons / cages / MITB bricks,
    `docs/HANDOFF_PUSH_MERGE_ALL_2026-11-22.md`.
  - Commit `91cc4524` — appended a pointer section to
    `docs/HANDOFF_CURRENT_WORK.md` (existing file, add-only append, 89,859 chars).
  - Sync record: `~/workspace/bannon-push-staging.muse-github-snapshot-sync.json`.
  - **NOT merged yet — Mars review required before merge, per standing rule.**
    No review on #394 as of 22:11 ET.
- **PR #392 gap-5 rebrands — OPEN** (opened by a sibling lane during this run,
  `muse/gap5-rebrands` → web-upgrade, unstable). JCW→NETFED, GM Construct→
  PROVING GROUND, Nuketown→SANDLOT, free-only.
- **PR #391 rings wiring — OPEN, unstable, no Mars review** (no review/comment
  visible). 12 files, +1,930/−7, head `5dcbff8`. Do not merge before Mars review.
- **PR #389 rings wiring — OPEN, unstable**, near-duplicate of #391 on the older
  base `3e65f2a` (1 commit). #391 supersedes it in practice; closing #389 is a
  Mars/owner call, not done here.
- **Batch A2 DONE (already merged before this run):** #369, #352, #356, #358,
  #371, #372, #374, #375, #376, #385, #390 (head `2ce41ce0`, 2026-11-22 21:52 UTC).
- **Open PRs now: 26** (25 verified + #394). Conflicts: #388 and #198 are
  `dirty` (stale bases `3e65f2a` / `2bf2c80`) — need rebase/resolution, VM work.
- **Main is still `eb352e4`** (PR #357). Web-upgrade is ~20+ merges ahead.
  `docs/HANDOFF_CURRENT_WORK.md` exists on BOTH branches but with different
  blobs (diverged); `CHECKPOINT.md` and `docs/HANDOFF_2K26_100_PERCENT.md`
  exist only on web-upgrade, not main.

## What is in the handoff docs

- In-repo: `docs/HANDOFF_PUSH_MERGE_ALL_2026-11-22.md` (this PR) — full
  hidden-assets headline, merge queue, owner decisions, VM-only exact commands.
- In-repo: pointer section appended to `docs/HANDOFF_CURRENT_WORK.md`.
- Workspace record: this file (`bannon-push-merge-all.md`).

## What is still VM-only (NOT merged, NOT on the deployable build)

- GLB/binary git pushes: 7 ring GLBs (PR #389), 13 weapon GLBs + 64 WebPs,
  Face Club textured GLBs, TNA #382 pieces (18 batched commits). Text-only
  push cannot carry binaries.
- Batch A1 Tier 0 bf02 decodes, A3 append (`BANNON_CREATE_SHOW_2K26` etc.
  into `BANNON_v150.html`), fresh `phone_play` census + report.json.
- `.cak` extraction (Aurora, Windows/VM; `unrar` first; ERAS resume ~1.06 GB).
- Stages texturing embed (66 PNGs left, retry `fleet_roof1_n.png`).
- Web-upgrade → main sync, so the hosted build
  `http://132.145.194.139/bannon/BANNON_v150.html` gets any of this.
- Exact commands for all of the above are in
  `docs/HANDOFF_PUSH_MERGE_ALL_2026-11-22.md` § "Still VM-only".

## Bottom line, plainly

The text lanes are pushed and in a PR. Nothing in this run was merged to
web-upgrade, nothing reached main, and the deployable testable playable build
is unchanged — merging #394/#391/#392 needs Mars review first, and the
append + census + sync are VM-only. That is the honest state, not a claim
that it is "all merged clean".
