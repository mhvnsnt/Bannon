# Bannon GitHub audit — live, 2026-11-23 ~02:35 UTC (2026-11-22 21:35 EST)

Audited live via `/opt/hatch/bin/github` (GitHub MCP, connected as mhvnsnt):
`status`, `call-read-tool` (`list_commits`, `list_pull_requests`, `pull_request_read`,
`get_file_contents`) and `call-tool` (`get_commit`). No stale numbers reused.
`gh` CLI exists (v2.102.0) but is NOT authed (`gh auth status`: not logged in) — all
reads below are connector reads. No merge was attempted from the sandbox (connector
is text-only); nothing here is a merge result.

WARNING — repo is landing fast: `muse/web-upgrade` advanced THREE times during this
audit alone (2cd0353e → 5c68dad1 → 58ce1c4f, 01:41 → 02:26 UTC). Re-check heads
immediately before any sync. All times UTC unless marked EST (EST = UTC−5).

## 1. Heads (final snapshot 2026-11-23T02:35:41Z)

- **main**: `158a088f0c45cc78914ff378804498ea0cf179e0`
  "Merge pull request #413 from mhvnsnt/muse/big-batch-5-2k26-land-2026-11-22"
  — 2026-11-23T01:20:23Z (2026-11-22 20:20:23 EST). Unchanged since 01:20Z.
- **muse/web-upgrade**: `58ce1c4f9e8f72a29fe1ddbf5b6280b9914e4174`
  "Tier 0 append pack: fixed append scripts + show-mode wiring + hidden-assets +
  N-sided ring bricks (coordinator lane D)" — 2026-11-23T02:26:47Z (21:26:47 EST).
  Previous heads during this audit: `5c68dad1f20916eaba950e7d14f0cbe76b59995b`
  (Merge PR #407, 02:20:25Z), `8ef9656dcc8831bb1d97f011fd1e6f91063a2c0d`
  (Merge PR #417, 02:15:54Z), `2cd0353ed4fc73f1662a11623aa33a031bfb8eab`
  (Merge PR #406, 01:41:51Z).
- **Bare `web-upgrade` does NOT exist**: `list_commits sha=web-upgrade` → 404.
  The branch is `muse/web-upgrade` everywhere (all PR bases confirm this).

## 2. Newest shared commit (merge-base) — BOUNDED, not pinned

The connector exposes no compare/merge-base API and `get_commit` returns no
parents, so the exact merge-base could NOT be read directly. What is verified:

- **Newest VERIFIED shared commit**: `b44ef25d5a51faf0985f1a4cc6bc87aaa0f9d720`
  "Merge PR #224 (2K26 jtable decode — 54/54 jtables, 14,440 parts) into
  muse/web-upgrade" — 2026-11-22T01:35:00Z (2026-11-21 20:35 EST). It appears in
  main's history (via the 01:46Z merge below) and its message says it landed on
  `muse/web-upgrade`.
- **Later cross-branch merges that bound the true base**:
  - `bc5fdee3ab1f3f7c0465ad35002c2feb20565826` on main, 2026-11-22T01:46:45Z:
    "Merge muse/web-upgrade (Toxin/Sting 2K26 rig, BANNON_RING_2K, waves 3a-3h,
    decrypted 2K26 wiring) into main". So everything on web-upgrade up to
    ~01:46Z Nov 22 is an ancestor of main.
  - `muse/web-upgrade` then ported main back in: merges #280/#281/#282/#284/
    #285/#287 ("main→web-upgrade port: systems, moves-a, moves-b, bios,
    residual #238, engine #238 phone playtest fixes") at 02:06–02:30Z Nov 22,
    plus #277 (02:42Z). Main's tip at that time was `9708fff57beb27b66c4c6840276d71eb446f9d00`
    ("Repair 158 inverted 2K skeletons", 01:55:55Z; main had NO commits
    01:55Z → 15:26Z Nov 22). The true merge-base is therefore very likely at
    or just after 9708fff57beb, but that is INFERRED from port messages, not
    verified from parent SHAs.
  - **VM lane must pin it**: `git merge-base main muse/web-upgrade` on a
    git-authed checkout. Do not trust the 01:35Z bound as the base.
- **Divergence size (verified by paging, not estimated from memory)**:
  - main-only since the shared era: the 30 commits paged from main head down
    through #357 (16:45Z Nov 22) are NONE of them on web-upgrade, plus the
    Batch 1–5 merges; main-only ≈ 35–40 commits (Batch 1–5 = 15 commits incl.
    merges, plus #347/#349/#351/#353/#354/#355/#357 and their branch commits).
  - web-upgrade-only: 200 commits paged (pages 1–20, newest 200, down to
    13:35Z Nov 22) contain ZERO main-only SHAs; the branch runs on to
    ~01:35Z Nov 22, so the true web-only count is higher (order ~250–300).
    VM lane: `git rev-list --count main...muse/web-upgrade` both directions.
  - The two branches have not exchanged merges since ~02:42Z Nov 22
    (main→web ports); main has not merged web-upgrade since 01:46Z Nov 22.

## 3. ALL open PRs (25 open as of ~02:26Z reads; #407 and #417 merged during audit)

`mergeable` is null for every PR in this API shape — `mergeable_state` is the
usable signal. `unstable` = mergeable but checks failing/pending (combined
commit status is NOT readable via this connector: `get_status` → 403
"Resource not accessible by integration" for every PR, so "unstable" cannot
be broken down further here). `unknown` = GitHub had not computed mergeability
at read time (stale/large PR). `dirty` = merge conflicts.

| # | base | head | mergeable_state | commits | files | +/− | updated (UTC) | title (short) |
|---|------|------|-----------------|---------|-------|-----|---------------|---------------|
| 116 | wwe2k-wireup | muse/w1-wireup-count-fixes | unstable | 1 | 3 | +4/−4 | 2026-11-19 | W1 fixes: 2K19 app ID, move_clip_map 249→235 |
| 118 | muse/w5-northstars-wiring | muse/w5-northstars-p5-p9 | unstable | 5 | 32 | +1506/−67 | 2026-11-21 | W5 PR B: P5–P7/P9 builds |
| 120 | muse/w3-mdickie | muse/w3-mdickie-ue | unstable | 2 | 26 | +3790/−140 | 2026-11-21 | W3: UE wiring |
| 121 | wwe2k-wireup | muse/w4-2k19-glb | unstable | 1 | 52 | +139/−23 | 2026-11-21 | wwe2k19 converted GLBs (W4) |
| 123 | main | muse/owner-uvpw-reverse | **dirty** | 1 | 19 | +2189/−13 | 2026-11-19 | UVPW reverse-engineering wire-up |
| 130 | muse/w5-northstars-wiring | muse/m5-physics-seam | unstable | 3 | 14 | +1780/−7 | 2026-11-19 | M5: move-execution seam |
| 140 | muse/w3-mdickie-ue | muse/w3b-we-match-engine | unstable | 1 | 17 | +4808/−87 | 2026-11-19 | W3b: Wrestling Empire match engine (stacked on #120; "Do not merge — Mars reviews first") |
| 144 | muse/m5-physics-seam | muse/s5-physics-wireup | unstable | 1 | 38 | +4395/−1 | 2026-11-20 | S5: physics wire-up |
| 147 | muse/k2-2k-move-study | muse/side-by-side-viewer | unstable | 1 | 15 | +7534/−? | 2026-11-21 | Side-by-side move viewer + Gore proof |
| 148 | muse/k2-2k-move-study | muse/jhips-root-motion | unstable | 1 | 138 | +40103/−967 | 2026-11-21 | J_Hips root motion: 138 PARTIAL→FULL |
| 166 | main | muse/wrestling-arcade | unknown | 105 | 1720 | +7026670/−67 | 2026-11-22 | Universal console: VPW2 Complete + Plus V3 + cheats |
| 198 | muse/web-upgrade | muse/joemashups-2k26 | unknown | 3 | 49 | +6737/−1309 | 2026-11-21 | JOEMASHUPS 2K26: 23 free mods wired in |
| 229 | muse/wrestling-arcade | muse/creator-v8-layout | unstable | 1 | 6 | +1389/−? | 2026-11-21 | Creator v8 layout tightening |
| 237 | main | muse/license-no-block | **dirty** | 1 | 1 | +6/−? | 2026-11-21 | Docs: license rule in AGENTS.md |
| 241 | muse/claude-pickup-integration | muse/v2-playtest-fixes | unstable | 6 | 3 | +208/−58454 | 2026-11-21 | V2 playtest fixes |
| 270 | muse/wrestling-arcade | muse/creator-v9-features | unstable | 1 | 6 | +2816/−384 | 2026-11-21 | Moveset creator v9 |
| 272 | muse/wrestling-arcade | muse/creator-v91-fixes | unstable | 3 | 6 | +2863/−388 | 2026-11-21 | Moveset creator v9.1 |
| 359 | muse/wrestling-arcade | muse/creator-renders-switcher | unstable | 7 | 846 | +96250/−400 | 2026-11-22 | Creator renders (418) + 2K26-first switcher |
| 382 | muse/web-upgrade | muse/tna-impact-ps2 | unknown (DRAFT) | 1 | 6 | +175/−? | 2026-11-22 | TNA Impact PS2 (3.5 GB rar, split) — DRAFT, pieces pending VM git push |
| 399 | muse/wrestling-arcade | muse/lane-c-vm-arcade-verify-2026-11-22 | unstable | 1 | 20 | +488/−? | 2026-11-22 | Lane C round 2: preview-clips + v9.1 harness |
| 414 | muse/web-upgrade | muse/era-fix-black-tiger | unstable | 1 | 8 | +63/−10 | 2026-11-23 | Era fix: Black Tiger torso crush (follow-up #339) |
| 415 | muse/web-upgrade | muse/era-fix-nakamura | unstable | 1 | 1 | ? | 2026-11-23 | Era fix: Nakamura KoC2 torso crush (follow-up #342) |
| 416 | muse/web-upgrade | muse/creator-show-arena-2k26 | unstable | 1 | 12 | +6106/−? | 2026-11-23 | Creator: Create-A-Show + Create-An-Arena from 2K26 |
| 418 | muse/web-upgrade | muse/empty-movesets-8 | unstable | 1 | 12 | +30758/−99 | 2026-11-23 | Real movesets for the 8 empty-moveset people |
| 421 | muse/web-upgrade | muse/main-port-a-347 | **dirty** | 1 | 49 | +52417/−927 | 2026-11-23 | Port main #347 (2K26 integration) to web-upgrade — Port A |

Also closed-unmerged (context, not targets): #348 (v3 ref colour, closed
unmerged) and #389 (rings N-sided, closed as duplicate of #391).

## 4. Target PR verdicts (the 19 named in the task)

MERGED — into main:
- #404 Batch 2 — main, merged 2026-11-23T00:51:15Z, head `muse/big-batch-2-2k26-land-2026-11-22` (32 files).
- #405 Batch 3 — main, merged 2026-11-23T00:59:40Z, head `muse/big-batch-3-2k26-land-2026-11-22` (53 files).
- #413 Batch 5 — main, merged 2026-11-23T01:20:23Z, head `muse/big-batch-5-2k26-land-2026-11-22` (25 files). Main head.
- (Not named but adjacent: #402 Batch 1 — main, merged 00:41:32Z, 422 files;
  #410 Batch 4 — main, merged 01:15:14Z, 106 files.)

MERGED — into muse/web-upgrade:
- #401 — merged 2026-11-23T00:39:51Z, head `muse/landing-everything-1` (21 files).
  Merge commit `c1fe9df86b20`.
- #403 — merged 2026-11-23T00:52:49Z, head `muse/handoff-docs-consolidated`.
  Merge commit `236f5ff6380e`.
- #388 — merged 2026-11-23T01:11:57Z, head `muse/audit-roster-591` (591 audit people).
- #408 — merged 2026-11-23T01:12:43Z, head `muse/brawl-arenas-2026-11-22` (48 arenas).
- #409 — merged 2026-11-23T01:20:25Z, head `muse/all-animations-mod-moves` (141 files).
  Merge commit `81593c0f14bd9b86a99fe057887f95b3d240f705`.
- #411 — merged 2026-11-23T01:15:15Z, head `muse/choosable-2k26-bricks` (1,877 picker options).
- #412 — merged 2026-11-23T01:15:58Z, head `muse/caw-infinite`.
- #406 — merged 2026-11-23T01:41:51Z, head `muse/arena-parts-2k26-g6`.
  Was web-upgrade head until 02:15Z.
- #407 — **MERGED during this audit**, 2026-11-23T02:20:25Z, head
  `muse/16-influence-reconvert`. Was OPEN (unstable) at 01:57Z; closed/merged
  at 02:20:26Z. Do NOT treat as open.

OPEN:
- #382 — OPEN, DRAFT, base `muse/web-upgrade`, head `muse/tna-impact-ps2`,
  mergeable_state unknown, 1 commit / 6 files. Pieces pending VM git push.
- #198 — OPEN, base `muse/web-upgrade`, head `muse/joemashups-2k26`,
  mergeable_state unknown, 3 commits / 49 files.
- #130 — OPEN, base `muse/w5-northstars-wiring`, head `muse/m5-physics-seam`,
  mergeable_state unstable, 3 commits / 14 files.
- #147 — OPEN, base `muse/k2-2k-move-study`, head `muse/side-by-side-viewer`,
  mergeable_state unstable, 1 commit / 15 files.
- #148 — OPEN, base `muse/k2-2k-move-study`, head `muse/jhips-root-motion`,
  mergeable_state unstable, 1 commit / 138 files.
- #399 — OPEN, base `muse/wrestling-arcade`, head
  `muse/lane-c-vm-arcade-verify-2026-11-22`, mergeable_state unstable,
  1 commit / 20 files.
- #359 — OPEN, base `muse/wrestling-arcade`, head `muse/creator-renders-switcher`,
  mergeable_state unstable, 7 commits / 846 files.

None of the 19 named PRs is dirty. Dirty open PRs are #123, #237, #421 (see table).

## 5. HANDOFF_CURRENT_WORK.md divergence (path: docs/HANDOFF_CURRENT_WORK.md)

| | main | muse/web-upgrade |
|---|---|---|
| blob SHA | `ba46564eb23f9cee835fdfcd7c8f79b256345d42` | `766e8362a3225a95ea48b4492aab0a30cb495799` |
| chars | 101,414 | 97,684 |
| lines | 477 | 370 |
| diff | main is +3,730 chars / +107 lines vs web | — |

- `diff` (web → main): 256 diff lines total — 73 lines web-only (`<`), 180 lines
  main-only (`>`). First 288 lines are IDENTICAL; the files diverge from line 289.
- Web-only sections: "2K arena program: crowd — real-model factory (C_00), PR #266",
  "Arena systems: 2K26 lighting + seated crowd + ring-surface physics",
  "Push / merge-all — hidden assets, Story Mode, missing arenas (PR #394)",
  "2026-11-22 (evening) — Handoff docs consolidation (PR #403)".
- Main-only sections (from line 297): "2026-11-22 — Claude: 2K26 integration landed
  on main", waves 2–5, "THE FULL OPEN-WORK LIST", "Wave 5 — LIVE RE-CHECK after
  the deploy (617k tris, crowd too close)".
- The web file itself records the split (PR #403 section): web base was 91,203
  chars at `c1fe9df` (#401 merge); main was 101,414 chars at `eb352e4` (#357);
  "main and web-upgrade have diverged on this file, a pre-existing sync issue;
  this PR does not resolve it, it only appends."
- Main's copy is UNCHANGED by Batch 1–5: still 101,414 chars / same blob as at
  #357 — no Batch touched it. Web's copy gained the #403 consolidation section.
- Sync consequence: both branches appended their own Nov 22 sections after the
  shared line ~289. A merge WILL conflict in this file (and likely in
  CHECKPOINT.md, see §6). Resolution is manual: keep both tails — main's waves
  2–5 + open-work list AND web's #266/arena-systems/push-merge-all/consolidation
  sections — do not pick one side.

## 6. Overlap: Batch 1–5 on main vs #401 / #409 on web-upgrade

File lists pulled per PR (`get_files`, all pages). Batch file counts match PR
titles: #402=422, #404=32, #405=53, #410=106, #413=25. Batches barely overlap
each other (only shared file: `docs/bannon-show-mode-systems-100.md`, #402/#404).

### #401 (web) vs Batch 1 (#402, main): NEAR-DUPLICATE — HIGH sync attention, LOW content risk
- #401 has 21 files; **17 of 21 are also in #402**. The other 4 are web-only:
  `tools/bricks-2k26/append_bricks.py.patch`,
  `tools/bricks-2k26/append_bricks_FIXED.py`,
  `tools/show-mode-wiring/BANNON_CREATED_ARENAS_SHOWS_PICKER.html`,
  `tools/show-mode-wiring/BANNON_SHOW_MODE_WIRING.html`
  (both verified ABSENT from main via `get_file_contents` → not found).
- The 17 shared files (comebacks/multiman, diving-finishers, fill-gaps,
  moveset-creator, rings N-sided bricks) landed on BOTH branches from the same
  pack. Spot-checked 3/17 blob SHAs — BYTE-IDENTICAL on main vs web-upgrade:
  `tools/moveset-creator/MOD_MOVES_REGISTRY.json` (9c37d0df…),
  `tools/rings/BANNON_RING_NSIDED.html` (02b5f79b…),
  `tools/fill-gaps/BANNON_FILL_GAPS_WIRING.html` (dfc2500c…).
- #401 has 0 overlap with Batches 2–5. So a web→main sync should merge the 17
  cleanly IF all 17 are identical (3/3 sampled are) — VM lane must verify the
  other 14 (`git diff main...muse/web-upgrade -- <file>`), and land only the 4
  web-only files as new content.

### #409 (web) vs Batch 1–5 (main): WEB-ONLY CONTENT — the real sync payload
- #409 has 141 files; only **1** overlaps any Batch: `CHECKPOINT.md` (also in
  #402) — and both branches have edited CHECKPOINT.md since, so expect a
  conflict there; resolve by union, not by picking a side.
- The other **140 files are web-only**: 135 AnimIT K26 clip JSONs under
  `assets/moves/2k26/clips-animit/` + registry/deploy-list files. NONE of them
  is on main. (Batch 4 #410 "fill-gaps decoded clips" and Batch 5 #413 "VPW2
  clips" are DIFFERENT clip files — 0 filename overlap with #409.)
- So #409 is not a duplicate of the Batches: syncing web→main ADDS ~140 files
  main lacks. Same for #411 (choosable bricks), #412 (CAW infinite), #408
  (brawl arenas), #388 (roster-591), #406 (arena parts), #407 (16-influence
  reconvert), #417 (append-wire-all), #419/#420 and the 02:26Z Tier 0 append
  pack — none of which are on main. The web→main gap is much bigger than #401.

### Overall overlap risk
- **#401 vs Batch 1: duplicate landing, contents identical (sampled 3/3) —
  expect clean merge on those 17 files, verify the other 14.**
- **#409 vs Batches: no duplication, 140 new files — no content conflict
  except CHECKPOINT.md.**
- **Real conflict zones on a sync**: `docs/HANDOFF_CURRENT_WORK.md` (both
  appended, §5), `CHECKPOINT.md` (both edited), and whatever the ~250–300
  web-only commits touched that main's Batch 1–5 also touched (VM lane: run
  `git diff --name-only main...muse/web-upgrade` and eyeball it; the PR-level
  file lists above cover only #401/#409 vs the Batches, not the full branch diff).
- Note #421 (open, DIRTY) is already an attempt to port main #347 to
  web-upgrade — it conflicts today. Do not start a second port in parallel.

## 7. Exact next sync steps (git-authed VM lane — NO fake merge from sandbox)

Do these on a git-authed checkout (Oracle VM / any lane with push access).
Do NOT merge from the connector/sandbox.

1. `git fetch origin && git rev-parse origin/main origin/muse/web-upgrade`
   — re-check heads; web-upgrade was moving every ~5 min during this audit.
2. `git merge-base main muse/web-upgrade` — pin the true base (bounded here
   at `b44ef25d`, likely ≥ `9708fff57beb`; verify, don't assume).
3. `git rev-list --count main..muse/web-upgrade` and
   `git rev-list --count muse/web-upgrade..main` — exact divergence counts.
4. `git diff --name-only main...muse/web-upgrade | sort > /tmp/web-only.txt`
   and the reverse — full overlapping-file list (PR-level lists in §6 cover
   only #401/#409 vs Batches).
5. `git diff main...muse/web-upgrade -- tools/moveset-creator tools/rings
   tools/fill-gaps tools/comebacks-multiman tools/diving-finishers` — confirm
   the 17 #401/#402 files are identical; if any differ, diff them by hand
   (same pack landed twice — take the newer/better copy per file, don't blind-pick).
6. Decide sync DIRECTION with the owner before merging (this audit does not
   decide it): web-upgrade is AHEAD by ~250–300 commits including #409/#411/
   #412/#406/#407/#417/#419/#420 + Tier 0 append pack; main is ahead by
   Batch 1–5 + #347–#357 era. The natural move is web-upgrade → main (one
   merge), NOT main → web, because #421 (main→web port of #347) is already
   dirty/conflicting — but that is an owner/coordinator call, not this audit's.
7. If merging web-upgrade into main: `git checkout main && git merge --no-ff
   muse/web-upgrade` on the VM, resolve `docs/HANDOFF_CURRENT_WORK.md` by
   KEEPING BOTH tails (§5), resolve `CHECKPOINT.md` by union, run the repo's
   append/harness gates + a fresh phone census before pushing. Expect
   conflicts at minimum in the two handoff/checkpoint files; treat any
   conflict in the 17 #401 files as a red flag (they should be identical).
8. After the merge lands, re-run this audit's head/PR checks — #407/#417
   merged mid-audit, so any pre-merge PR table is stale within minutes.
9. Separately: #421 (dirty port of #347) should be closed or rebased AFTER the
   branch sync, not before — rebasing it now just re-creates the conflict.

## 8. Limitations / what this audit could NOT establish

- Exact merge-base (no compare API; `get_commit` returns no parents). Bounded
  only — see §2.
- Combined CI/check status per PR: `get_status` → 403 for every PR
  ("Resource not accessible by integration"). `mergeable_state=unstable`
  is reported as-is; whether it is failing checks vs pending checks is unknown.
- `mergeable` is null for all PRs in this API; only `mergeable_state` usable.
- `get_files` for #410 page 3 returned an error, but pages 1–2 already gave
  106 files, matching the PR title — count treated as complete.
- #140's first `get` failed transiently ("consume one-shot connector grant");
  retried successfully (unstable, 1 commit / 17 files).
- Open-PR count (25) is as of ~02:26Z; the repo landed #407, #417, #419, #420
  and a Tier 0 pack during this audit window, so re-verify before acting.
