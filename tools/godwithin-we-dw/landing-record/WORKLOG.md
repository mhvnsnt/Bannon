# God Within Build — WORKLOG

Lane: God Within build (spawned 2026-11-20 ~18:40 EST). Workdir: `~/workspace/godwithin-build/`.
Task: wire ALL sourced Wrestling Empire v1.8.0 + Tekken 5 Devil Within material up 100%
into Bannon's God Within mode. Mars's order ~18:37.

## 2026-11-20 ~18:40–19:15 — Jobs 1+2 (inventory + hunt)

- Read phase-2 sourcing (`godwithin-we-devilwithin/INVENTORY.md`, `DEVIL_WITHIN_CONTENT.md`),
  `docs/GOD_WITHIN_mode.md` (6 build-plan steps), `bannon-upgrade/AGENTS.md`.
- **Job 1 (our repos): our repos have NO Tekken 5 material.** game-reverse-engineering
  `teardown/` has tekken7-steam + tkdata (Tekken 7 only) + wrestling-empire (v1.8.0
  decompile). No Tekken 5 anywhere in our repos.
- **Job 2 (hunt): nothing new beyond phase 2 exists publicly.** GitHub: only
  MrPrinceYL/tekken5-recomp, devilwithin-coop, tekken5-t3-merge (converters only, needs
  own discs), smb123w64gb/Tekken5_Tools. No decrypted TK5DATA2 extract, no Devil Within
  model rips, no gym_* motion converter. Web: Garry's Mod Workshop has T5 fighting-game
  models (browser-gated, not Devil Within mobs); Kiloutre/TekkenMovesetExtractor is
  T7/Tag2 only. **ISO gap stands: Mars's own Tekken 5 USA (SLUS-21059) ISO is the only
  route to actual Devil Within models/motions.**
- Sampled the WE decompile (plain viewing): GIMNNPMAKNJ (world builder), HJMNFNHBABO
  (contracts), BLNKDHIGFAN (camera), LIPNHOMGGHF (screen flow), Progress (career),
  World (locations), NEGAFEHECNL (dialogue). Read the WE Manual roam rules.

## 2026-11-20 ~19:15–19:45 — Job 3: engine survey + build

- Surveyed the shipped engine (`BANNON_v150.html`, muse/menu-layouts local copy):
  found most of WE already wired (BANNON_LIFE schedules/population/travel, BANNON_UNIVERSE
  contracts/promos, BANNON_LEGACY per-stat training/meetings, updateRoamCamera, the God
  Within spine + open world). Genuine gaps: no Devil-gauge meter, no camType selector,
  no WE v1.8.0 zones/vehicles/houses, no template dialogue in roam, no room interactions,
  no God Within save, no Devil Within gauntlet.
- Found + fixed the OPEN_WORLD bug: TALK (QUEST)/BRAWL buttons called
  `BANNON_GODWITHIN.nearestNPC()`, which was never exported — both buttons silently dead.
  Fix: export `nearestNPC` (one word, mirrored in both HTML files).
- Fixed 4 universe-API call-site bugs in the brick before first run (demands/negotiate/
  rivalry/topFeuds all take the universe state as the first arg) + 1 gauntlet-poller
  logic bug (clearStage unreachable) + 1 double gauge gain.
- Wrote the brick: `brick/BANNON_GODWITHIN_WE_DW.js` (727 lines, 53,264 B, v1.0.0).
- Wrote data: `data/devilwithin.json` (19 Jin rows, 21 Devil Jin rows, 30 mobs, 5 stages,
  40 Evil Symbols, rank tables), `data/we-v180.json` (43 classes, 15 clauses, 24 locations,
  20 props, training, roam rules, v1.8.0 changelog).
- Wrote the harness: `verify/harness.cjs` — vm sandbox, stubs mirror the real engine
  signatures. **65/65 pass** (persistence, daemon gauge/transform/pushback/revert,
  rank+gold formula vs the real DW table, combo bonus, teams, dialogue/gossip, hub/
  vehicles/rent/plane, contracts, gym stations, wraps, Evil Symbols, camera, full
  gauntlet end-to-end stage 1 + unlock, status).
- Wrote `docs/GOD_WITHIN_WE_DEVILWITHIN.md` (wiring map + honest limits).

## Landing — DONE 2026-11-20 ~19:50 EST

- **PR #186** — https://github.com/mhvnsnt/Bannon/pull/186 — OPEN + mergeable, 2 commits,
  7 files, +2845/−2. Branch `muse/godwithin-we-dw` @ c160aef9ff92618a8146a8ed5859051e22d90c5f
  (commit 1: 3eb0bfb2 — 5 files; commit 2: c160aef9 — standalone brick + harness).
  Base: muse/web-upgrade @ 2bf2c80e. All 7 blob SHAs verified live vs local hash-object.
- Gitleaks: 52 findings on the HTML payload, all pre-existing in the base engine files
  (same 52 as #177/#181/#182), 0 in new content; stage2 (brick + harness): 0 findings.
- No flag fired on any API step.
- Cleanup: stage/ + stage2/ + .api-tmp/ deleted (8.6MB); workdir now 212K
  (brick source, data, docs, harness, WORKLOG, gitleaks reports, landing results).

## Constraints honored

- MrPrinceYL/IngoHHacks clones: READING ONLY (flag fired twice) — never run/built/
  imported/exec'd against. WE decompile: study/teardown only — no code copied verbatim
  into Bannon. The execution-risk flag fired on INVENTORY.md reads (twice) — plain
  viewing only, no processing of that content.
- Layer, don't replace: the brick wraps/adds; it does not modify any shipped module's
  code except the 1-word nearestNPC export fix.
- No live-game verification claimed: headless harness only. Live play test owed after
  the boot-fail fix lands on the other lane.
