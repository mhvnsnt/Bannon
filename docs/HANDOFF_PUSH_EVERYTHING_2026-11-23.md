# HANDOFF — Push-everything Bannon, 2026-11-23

Owner order 2026-11-23: push everything worked on in `~/workspace` to the repos,
merge cleanly into main, land it, nothing held hostage. This doc is the Bannon
lane handoff. Workdir: `~/workspace/push-everything-2026-11-23/bannon/`
(inventory, manifests, binary manifest).

## Animations first — decoded / live status (2026-11-23)

- **Anim-live wire: LANDED on `muse/web-upgrade`, NOT on main, NOT live.**
  `BANNON_v150.animlive.html` (6,447,335 B) is in the repo on `muse/web-upgrade`
  (verified live 2026-11-23: file exists on that branch, SHA 613df357…).
  It splices 8 bricks into the engine; headless chain test 27/27 mod moves
  registered, CDG2 Finn→Cass attacker+receiver played, 8 defs-only refused.
  The live build at http://132.145.194.139/bannon/BANNON_v150.html is STILL the
  stale 5,614,597 B build (2026-11-22 16:49 GMT). Nothing here is playable
  until PR #424 merges web-upgrade → main AND the VM auto-deploys.
- **Mod-pack decoded clips: LANDED on `muse/web-upgrade`.** PR #409 merged
  (135 AnimIT K26 JSONs, `muse/all-animations-mod-moves` → web-upgrade).
  27 of 35 mod moves decoded and choosable; the other 8 have no clip anywhere
  and are refused, never faked.
- **VPW2 clips: PARTIALLY landed, remainder NOT landed (see below).**
  751 of 6,292 VPW2 clip JSONs pushed to branch `muse/vpw2-clips-land-2026-11-22`
  (commits 34449716…, d9a7c1ed…). The remaining 5,541 JSONs (90.6 MiB) are still
  workspace-only in `~/workspace/bannon-vpw2-land-staging/`. No PR for the VPW2
  branch was found open or merged — it is stranded until a PR is opened to
  `muse/web-upgrade`. Next step: push the remainder to that branch in ≤16 MiB
  chunks, then open the PR. Chunk manifests:
  `push-everything-2026-11-23/bannon/vpw2-unsynced.tsv`.
- **Move-execution seam (M5, issue #130, still open):** the seam brick itself
  lands in THIS batch (`tools/bricks-2k26/anim-seam/` + `docs/ANIM_SEAM_RETARGET_PAIRED.md`).
  Issue #130 (move-execution seam — wired moves play with Bannon physics) is
  still open; the seam landing does not close it — Mars reviews first.
- **G-sourcing (Lane G) spinebuster/chokeslam/powerbomb clips: STAGED, NOT pushed.**
  32 real 2K26 clips (spinebuster 4, chokeslam 1/2/4, powerbomb 3/9 + H-Bomb)
  byte-identical in `~/workspace/bannon-playtest-fixes-staging/G-sourcing/staged/`
  (31.9 MiB) + manifest in this batch
  (`tools/bricks-2k26/fixes/G-sourcing/SOURCING_MANIFEST.md`). Landing home
  undecided (clips coordinator owns it — likely `assets/moves/2k26/clips-animit/`);
  do NOT push the 32 MiB staged copies until the home is named. Two moves are
  NOT decoded anywhere: Double Chokeslam 2 (bank `MotionArea_01000_01300.clips`
  not in hand), Powerbomb 16 (bank `MotionArea_11750_11800.clips` not in hand).
- **Choosable 2K26 bricks: LANDED** (PR #417 merged; `muse/choosable-2k26-bricks`,
  6 files). This batch adds the leftover choosable extras (moveset creator
  brick, build scripts, fixtures) under `tools/bricks-2k26/`.
- **CAS swap / hair growth: NOT pushed by this lane — superseded.**
  `bannon-content-merge-staging/d2-cas/` (15 files) was NOT pushed: PR #419
  (CAS reconciled) already merged to web-upgrade and owns the CAS swap rule
  set. Pushing the pre-reconciliation copies would overwrite the reconciled
  versions. If anyone thinks a d2-cas file is still missing, diff it against
  `muse/web-upgrade` first — do not re-push blind.
- **Tier-0 append bricks: ALREADY LANDED** (PR #417 merged). The d1-tier0
  staging copies match paths already in the repo; skipped, not re-pushed.

## What THIS batch lands (branch `muse/push-everything-bannon-2026-11-23` → `muse/web-upgrade`)

190 files, 13.32 MiB, one snapshot (manifest `stage-a.nul` / `stage-a-paths.json`).
Base: `muse/web-upgrade` @ 07648c6ac25b0ae1004ff72db7cc908cae2bc067
(merge PR #423, 2026-11-23 18:32 UTC).

- `docs/bannon-*.md|js|cjs|json|txt` — 142 top-level workspace reports/docs
  never pushed before (verified: not in any sync record, and the sample
  `docs/bannon-424-finish-sync.md` confirmed absent from web-upgrade).
  Includes `docs/bannon-424-finish-sync.md`, `docs/bannon-424-merge-prep.md`,
  animation/clip reports (`bannon-all-animations-working-100.md`,
  `bannon-all-animation-packs-clips-100.md`, `bannon-clips-all.md`),
  playability + performance fix reports, and the 8.5 MB
  `docs/bannon-cas-sdb-eng.json` data file (large; canonical home may later
  move to `src/data/` — flagged, not blocked).
  The 10 loose `.js`/`.cjs` wiring bricks are DRAFTS (their own headers say
  "workspace only, not merged, not appended, not live") — landed as docs for
  the record; the append lane still has to wire them.
- `docs/def-jam/*` (3) — Def Jam precracked pull-in notes + retarget/arena maps.
- `tools/bricks-pwm-haul/*` (10) — PWM haul brick + registry + build scripts.
- `tools/bricks-2k26/anim-seam/*` + `docs/ANIM_SEAM_RETARGET_PAIRED.md` (9) —
  move-execution seam, paired placement, retarget, strike/slam library.
- `tools/bricks-2k26/fixes/laneA-match-start/*` (6) — match-start fixes:
  bell-settle + pin-guard frags, splice script, test, RECORD, probe.
  (The 6.6 MB combined engine builds stay out — engine copies are not pushed.)
- `tools/bricks-2k26/fixes/G-sourcing/SOURCING_MANIFEST.md` (1) — Lane G record.
- `tools/bricks-2k26/BANNON_MOVESET_CREATOR.html` + choosable build scripts,
  tests, `fixtures/` (19) — choosable leftovers.
- This handoff doc itself.

PR: (to be filled after creation) — branch → `muse/web-upgrade`.
Push commit: (to be filled). After the PR merges to web-upgrade, PR #424
(web-upgrade → main, still OPEN, 25 conflicting files) carries it to main;
the #424 reconciliation owns the HANDOFF/CHECKPOINT conflicts — this batch
does NOT touch `HANDOFF.md`/`CHECKPOINT.md` and does NOT force-push.

## Already landed before this lane (evidence, not re-pushed)

- Batches 1–5 (`muse/big-batch-1..5-2k26-land-2026-11-22`): 638 files, sync
  records in `~/workspace/bannon-batch{1..5}-staging.muse-github-snapshot-sync.json`.
- Choosable bricks (6), brawl arenas (2), handoff docs (3), push-merge-all (18),
  TNA iMPACT PS2 (6), VPW2 first 751 clips — all per their sync records.
- PR #409 (mod clips), #407 (16-influence), #417 (append+wire all), #419 (CAS)
  — all merged to `muse/web-upgrade` (verified via PR lists 2026-11-23).
- `BANNON_v150.animlive.html` on web-upgrade (verified, SHA 613df357…).
- Registry-wired files (`tools/hidden-assets/BANNON_HIDDEN_PROPS_*.json`,
  picker, `docs/HANDOFF_REGISTRY_WIRED_2026-11-22.md`) — pushed on
  `muse/hidden-props-registry-wired` (13f4a8e0…); workspace copies skipped.
- `docs/HANDOFF_CURRENT_WORK.md` — already pushed on
  `muse/handoff-docs-consolidated` (95bbf75c…); this lane used a new doc name
  instead of overwriting it.

## NOT landed — exact blockers / next steps

1. **VPW2 clips remainder — 5,541 JSONs, 90.6 MiB** in
   `~/workspace/bannon-vpw2-land-staging/` (list: `vpw2-unsynced.tsv`).
   Route: chunked `push_files` (≤16 MiB / ≤2000 files per snapshot, ~6 chunks)
   onto existing branch `muse/vpw2-clips-land-2026-11-22` (head d9a7c1ed… per
   sync record — re-verify live before pushing), then open PR → web-upgrade.
   Blocker is volume only, not access.
2. **G-sourcing staged clips — 42 files, 32 MiB** (`2k26-priority` 31 MiB,
   `2k19` 760 KB, `vpw2-locomotion` 88 KB). Route: clips coordinator names the
   landing home, then chunked push. The manifest is in this batch.
3. **Binaries — GLBs, MP4s, zips, .cak, engine builds.** Full manifest:
   `push-everything-2026-11-23/bannon/binary-manifest.md` (to be completed by
   the lane — see below). Connector cannot carry them (>16 MiB snapshots,
   non-UTF-8). Route needed: git-authenticated machine / VM (the game server
   already runs a self-hosted runner `oracle-bannon`) or TerraBox/TorBox
   transfer + VM-side `git` push. Not claimed landed anywhere.
4. **PR #424 (web-upgrade → main) still OPEN** with 25 conflicting files;
   merge button disabled; github-hosted Integrity check fails on a
   billing/spending-limit block ("recent account payments have failed"),
   not on content. Self-hosted runner `oracle-bannon` is online/Idle — the
   merge-424 workflow route is the standing plan. Nothing in this batch is
   on main or live until #424 merges AND the VM auto-deploys.
5. **PR #130 (M5 move-execution seam)** — open issue, Mars review required.
6. **Playtest-fixes scratch** (probe logs, vendor JS, PNG renders,
   `__pycache__`, 6.6 MB combined engine HTMLs in
   `bannon-playtest-fixes-staging/`) — intentionally NOT pushed; scratch, not
   work product. The 6 lane-A files + G manifest are in this batch.
7. **`bannon-append-wire/` (27 MB sim copies) and `bannon-modded-move-packs/`
   (413 MB workdir)** — not pushed as batches; their shippable content already
   landed via #409/#417. The workdirs stay workspace-only.

## Live check still owed (needs a browser agent — this lane cannot do it)

Open http://132.145.194.139/bannon/BANNON_v150.html on a phone after #424
merges + deploy, and verify: loads, match starts, spinebuster delivers,
anim-live clips play. Do NOT call anything live/playable until that check passes.
