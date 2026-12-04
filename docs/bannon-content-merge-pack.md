# Bannon — Content Merge Pack (coordinator lane D, 2026-11-23)

Owner: mhvnsnt. Repo: mhvnsnt/Bannon.
Task: prepare/land the content side (Tier 0 append + brawl arenas +
choosable + CAW-infinite + CAS/hair) so the main-sync lane can merge
cleanly. This lane merged to `muse/web-upgrade` ONLY, never to main.
No force anywhere.

> NOTE — parallel lanes moved while this lane worked. Web-upgrade head
> moved 4 times during this turn (81593c0f → 2cd0353e → 5107af23 →
> 58ce1c4f). Two other lanes landed directly overlapping work AFTER this
> lane's plan was set: PR #419 (CAS reconciled, merged 02:11:23Z) and
> PR #417 (unified append_all.py, merged 02:15:54Z). This record
> reconciles against both instead of duplicating them. See §5.

## 1. What landed (this lane)

### PR #422 — Tier 0 append pack — MERGED to muse/web-upgrade

- Branch: `muse/content-tier0-append` (from web-upgrade @ 2cd0353e,
  merge #406).
- Push commit: `ca62253504c5270e7734cfdd751db660041ad892` (8 files).
- PR: #422 — "Tier 0 append pack: fixed append scripts + show-mode
  wiring + hidden-assets + N-sided ring bricks (coordinator lane D)".
- Merge commit: `58ce1c4f9e8f72a29fe1ddbf5b6280b9914e4174`
  (2026-11-23T02:26:47Z, merge method `merge`). Verified: web-upgrade
  head is now 58ce1c4f, whose first parent chain includes the #422 merge.
- All 8 files read back off the branch and blob-SHA-verified BEFORE the
  PR was opened (all 8 MATCH; local git hashes in
  `~/workspace/bannon-content-merge-staging/d1-tier0`).

| Repo path | Bytes | Change |
|---|---|---|
| `tools/bricks-2k26/append_bricks.py` | 6,021 | REPLACE original (SHA `c85dbac5…`) — fixed markers |
| `tools/bricks-2k26/append_bricks_FIXED.py` | 12,483 | ADD — unified 16-brick run |
| `tools/bricks-2k26/append_bricks_creation.py` | 4,263 | REPLACE original (SHA `b8868ad7…`) — em-dash marker + `--check` |
| `tools/bricks-2k26/append_bricks_showmode.py` | 8,614 | ADD — was absent |
| `tools/bricks-2k26/BANNON_SHOW_MODE_WIRING.html` | 42,566 | ADD — was absent |
| `tools/bricks-2k26/BANNON_HIDDEN_ASSETS.html` | 2,214 | ADD — was absent |
| `tools/bricks-2k26/BANNON_RING_NSIDED.html` | 36,086 | ADD — was absent |
| `docs/bannon-tier0-append-pack.md` | 6,767 | ADD — landing record |

NOT in #422 (deliberately): `append_bricks_modes.py` (web-upgrade copy
already byte-identical to the fixed version, SHA `1f9ab027…`);
Tier 0 data JSONs (already in repo — `assets/creation/
wwe2k26-tier0-teams.json` SHA `1fc851b9…`, TIER0 brick SHA `b3912ad9…`,
both match the pack manifest); deploy-list files (see §4 — #417 landed
them instead).

Staging + sync record:
`~/workspace/bannon-content-merge-staging/d1-tier0/` (+ adjacent
`d1-tier0.muse-github-snapshot-sync.json`, commit ca622535).

### Verified already-merged (not this lane — confirmed by read this lane)

- **PR #408 — Brawl Arenas: selectable picker brick (48 arenas)** —
  MERGED 2026-11-23T01:12:43Z, base muse/web-upgrade, head
  `muse/brawl-arenas-2026-11-22`. Landed file verified present:
  `tools/brawl-arenas/BANNON_BRAWL_ARENAS.js` (SHA `32399fa9…`).
  Headless tests re-run this lane: 22/22 pass.
- **PR #411 — 2K26 choosable bricks: 1,877 picker options, 28
  systems** — MERGED 2026-11-23T01:15:15Z, merge commit `4f601c73`,
  head `muse/choosable-2k26-bricks`, landing commit `b1403db8`
  (6 files, 112,417 B). Files verified present with the recorded SHAs:
  `BANNON_CHOOSABLE_2K26.html` (`9b79cbf1…`),
  `BANNON_CHOOSABLE_CREATION.html` (`782e42a8…`),
  `BANNON_CHOOSABLE_CATALOGS.html` (`7ebc137a…`),
  `append_bricks_choosable.py` (`57a68d3f…`). Harness re-run this lane:
  141/141 pass.
- **PR #412 — CAW infinite: unlimited CAW slots, attire slots and
  layers** — MERGED 2026-11-23T01:15:58Z, merge commit `55f4f1cec`,
  head `muse/caw-infinite`, landing commit `fdb4c472` (3 files,
  31,842 B: `src/data/caw-infinite.js`, `src/data/caw-infinite.test.cjs`,
  `docs/CAW-INFINITE-SLOTS-LAYERS.md`). File verified present
  (`src/data/caw-infinite.js` SHA `692c845b…`). Tests re-run this lane:
  44/44 pass.

## 2. Append simulation — 58/58 (re-run this lane, 2026-11-23)

Pack: `~/workspace/bannon-tier0-landing-pack/` — **22 files, 596K**
(the task brief said 21 files; the actual count is 22 — see the file
list in the pack README; nothing is missing, the brief count was short
by one).

`simulation/sim_real_engine.py` against a copy of the fresh live engine
(5,614,597 B, sha256 `cb20104b…`, Last-Modified 2026-11-22 16:49:46 GMT):
**58 passed, 0 failed.**

- ORIGINAL `append_bricks.py` (control): appends 5 bricks, MODES and
  ENTRANCE markers go x1 → x2. Bug demonstrated on the real engine.
- PATCHED `append_bricks.py`: `--check` already-has x6 (5 live + SDB),
  WOULD append ONLY TIER0; real run appends TIER0 x1, every live marker
  stays x1 (ENTRANCE x1 — the v2 fix works); second run appends nothing.
- ORIGINAL creation script: "already has" (skip-forever); PATCHED:
  WOULD append, real run appends CREATION x1
  (`window.BANNON_2K26_CREATION =` x1), second run appends nothing.
- Modes script: appends its 4 bricks x1 each.
- Unified `append_bricks_FIXED.py` (16 bricks): `--check` already-has
  x6, WOULD append 9, moveset-creator refused as standalone; real run
  appends 9 x1, all live markers stay x1; second run appends nothing.

Three bugs fixed (all proven against the real live engine):
1. **Underscore-vs-spaces double-append.** Old `marker()` derived the
   marker from the filename (`<!-- BANNON · 2K26_MODES`); the bricks'
   real headers use spaces. Old marker matched NOTHING live.
2. **Creation prefix skip-forever.** Old marker
   `<!-- BANNON · 2K26 CREATION` is a prefix of the CREATION_EXT header,
   so CREATION would be skipped forever (live
   `window.BANNON_2K26_CREATION =` 0 hits). Fixed marker carries the
   trailing em-dash from the brick's own first line.
3. **ENTRANCE "v2" bug.** Repo brick first line is
   `<!-- BANNON · 2K26 ENTRANCE v2 — …` but the LIVE engine header has
   NO "v2" (live line 78794, `ENTRANCE v2` 0 hits). Fixed marker is the
   bare prefix, a substring of BOTH. Consequence: the append run SKIPS
   ENTRANCE (already live), so the repo v2 brick's content delta vs the
   live no-v2 copy is NOT deployed by the append run — a deliberate
   re-append (remove old block first) is a separate decision for the
   main-sync lane, not taken here.

Required bricks for the FIXED run are all present on web-upgrade
(verified by read this lane): TIER0, SDB2K26, ENTRANCE, CHAMPIONSHIPS,
MATCHTYPES, CREATION_EXT, MODES, RENAMES, MODE_SCREENS, SETTINGS, HUDS,
CREATION. Conditional bricks landed in #422 (wiring, hidden, ring) or
are refused by design (moveset creator — standalone doc, convert to a
fragment first).

## 3. Reconciliation decisions (CAS swap + hair)

### The ONE CAS rule — decided, proven, and independently re-landed by #419

The two swap engines disagreed when the proof lane wrote its record
(`bannon-cas-swap-proof.md` §5: rigged-hair refuse vs unrigged
fallback; clothing transplant-ADD vs shared-slot strict). Both engines
had ALREADY been corrected in code (headers dated 2026-11-22) to the
SAME rule set, and this lane PROVED the agreement with a new
cross-engine check, `BANNON_CAS_SWAP_RECONCILE_CHECK.cjs`:
**37 passed, 0 failed** (run from the landed layout, 2026-11-23).
The proof doc's §5 is superseded — do not quote it.

**ONE RULE:**
- **(a) Rigged hair REFUSES cross-model; NO unrigged fallback.** The
  "unrigged fallback" was the SAME mesh: its `WEIGHTS_0` still points
  at strand joints the target lacks (Elias 134 joints / 132 weight>0;
  Enzo 287 / 277; Finn/Cass 0). Transplanting it "unrigged" would need
  the weights stripped / re-rigged to `J_Head` — a re-rig, not a
  fallback. Only Finn/Cass (J_Head-only) hair transplants; rigged hair
  fits its own model; bald/hide always works.
- **(b) Clothing / accessories are SHARED-SLOT STRICT; transplant-ADD
  is RETIRED.** A mesh applies only where the target GLB already has
  that exact mesh name (case-sensitive); otherwise refuse
  `MISSING_MESH`. Joint-compat proves the joints would fit — it does
  NOT prove the mesh fits the body (no refit step in hand; ADD would
  invent a fit / clip / float).
- **(c) Beard geometry EXISTS: `M_Combinations` + painted
  `head_color.dds`, on all 4 fighters.** No mesh is NAMED `M_Beard`.
  Carrier: front-face chin-to-brow overlay, beard-zone verts Finn 460 /
  Cass 334 / Elias 1,360 / Enzo 1,145, 100% rigid to `J_Head`, no beard
  joint; textured strand cards on Enzo only. 5 verified 2K26 CAS
  facial-hair categories from `ENG.strings.json` (BEARD / FULL BEARD /
  GOATEE / MOUSTACHE / SIDEBURNS). Still missing: per-stage
  `head_color` variants and the zone mapping inside `M_Combinations`.

Both engines use the corrected mesh tables, never the CAS-parts lane's
`MODEL_SLOTS` (wrong in 4+ places: Finn has no `M_Tops` / `M_U_Acce` /
`M_L_a_acce` / `M_R_wrist`; Cass has no `M_Tops`; Enzo has no `M_Tops`;
Elias `M_transB_eyeshadow` / `M_Head_Caruncle` omitted).

### Hair-growth brick — corrected (this lane verified, #419 landed)

- Beard = `M_Combinations` + painted `head_color`, 4/4 fighters
  (eye-checked). Growth model is the **RDR2 decelerating curve**
  (days per stage 2,2,4,8,12,20,20 — NOT the old linear 1.0/1.2 mm/day):
  hair buzz 2d, short 4d, medium 8d, long 16d, very-long 28d; beard
  stalls at long-beard, tonic x2: 10d, x4: 5d, x8: 3d; time banked by
  `advanceDays`, spent one stage-step per screen fade. Attire base
  VERIFIED 2 slots/superstar, 200 CAS slots, 2,000 image slots.
  Tests: **30/30 pass** (the workspace record still says 19 tests /
  attire base TBD — stale; the brick is the authority, and it kept
  moving during this turn: 19 → 21 → 28 → 30).
- **Landing fix found by this lane (NOT yet landed anywhere):** the
  hair brick defines `function missing(reason, extra)` AND `function
  missing()` (the map API). The later declaration wins in JS, so the
  helper is dead (zero call sites — all refusals go through `fail()`)
  but any future `missing('reason')` call would return the whole
  missing-map instead of a refusal. This lane removed it in its staged
  copy (comment at the site; API untouched; tests still 30/30). The
  workspace original and #419's landed copy (if identical) still carry
  the dead helper — delete it there too.

### Caps divergence — decided, follow-up owed (not rewritten in code)

**CAW-infinite (MERGED #412) says unlimited; the swap engines still
encode 2K26-base caps** (roster `SLOT_CAP` 10,000, layer pools 60/40
`LAYER_FULL`, hair-brick attire-extension cap 10,000). Decision:
**for Bannon characters, CAW-infinite governs — unlimited; the
60+40 / 200 / 2,000 / 10,000 numbers stay true as 2K26-BASE values
only.** The wiring lane must NOT enforce `SLOT_CAP` / `LAYER_FULL` on
Bannon characters (gate them behind a 2K26-base-fidelity mode, or
bypass them on the CAW-infinite resolver path). This lane did NOT
rewrite the engines' caps, because their own tests assert the
2K26-base behaviour. Follow-up: a Bannon-mode flag + a test proving a
61st layer and a 10,001st character succeed — owed before the CAS
picker ships.

## 4. Deploy lists (for the append run + main-sync)

- **#417 landed the deploy-list changes** (merged 02:15:54Z):
  `tools/hosting/build_deploy_tree.py` WHOLE_DIRS gains
  `assets/modes`, `assets/matchtypes`, `assets/creation`; EXTRA_FILES
  gains the five single JSONs the new bricks fetch. `scripts/
  bundle_apk_assets.cjs` adds `assets/props/2k26` (19 prop GLBs).
  This lane's connector read of web-upgrade's `build_deploy_tree.py`
  came back truncated (10,257 chars vs 14,159 B workspace copy), so
  in-repo parity was NOT verified from here — but #417's merge is the
  in-repo change; main-sync should diff the workspace patched copies
  against the repo file at run time.
- **Workspace patched copies (newest = choosable-lane copy):**
  `~/workspace/bannon-2k26-choosable-bricks/build_deploy_tree.py` and
  `bundle_apk_assets.cjs`. WHOLE_DIRS (20 entries): `assets/moves/
  clips`, `assets/mocap`, `assets/reference/modhunt/glb/rings`,
  `assets/moves/2k26/clips-animit`, `assets/reference/wwe2k26/glb/
  arena`, `assets/reference/wwe2k26/arenas`, `assets/reference/wwe2k19/
  glb/arenas`, `assets/reference/wwe2k19/textures`, `assets/data/
  godwithin`, `assets/creation`, `assets/matchtypes`, `assets/modes`,
  `assets/shows`, `assets/data/wwe2k26-sdb`, `assets/props/2k26`,
  `assets/reference/wwe2k26/glb/props`, `assets/moves/2k26`,
  `assets/images`, `assets/portraits`. The choosable copy adds 3 dirs
  vs the show-mode copy: `assets/moves/2k26`, `assets/images`,
  `assets/portraits`. SMALL_DIRS: `assets/ring`, `assets/vendor`,
  `assets/dialogue`, `assets/icons`, `assets/js`, `assets/tron`,
  `assets/models/crowd`, `assets/models/arena_props`. EXTRA_FILES:
  `roster.json`, `src/data/model_sources.json`, `assets/moves/
  moveset_sources.json`, `assets/moves/2k26/MOVESET_CREATOR_MOVES.json`.
  The APK bundler mirrors the same whole-dir list (plus its literal
  `assets/moves/2k26/MOVESET_CREATOR_MOVES.json` add).
- **CAS binaries CANNOT go through the connector** (text-only): 4
  fighter GLBs (15 MB) + colour DDS set (75 MB) need a git-authed
  machine / VM. Any landed binary dir must be added to BOTH deploy
  lists or it 404s live (the Tier 0 lesson).

## 5. Parallel lanes that landed during this turn (reconciliation)

- **PR #419 — CAS reconciled — MERGED 2026-11-23T02:11:23Z**
  (branch `muse/cas-swap-reconciled`, commit `a8befb51`, 21 files,
  text only). Same one rule set as §3 (rigged hair refuses,
  shared-slot strict, beard = `M_Combinations` + painted head_color),
  same test counts (swap 29/29, lane-3 harness 161/161, CAS parts
  44/44, hair growth 30/30, CAW infinite 44/44, picker wiring 21/21).
  **What it actually landed (RESOLVED this lane, verified by reads):**
  the workspace trees landed VERBATIM at repo-root level —
  `bannon-cas-swap/` (matrix engine `bannon-cas-swap.js` 46,504 B,
  roster engine `src/cas-swap.js` 18,360 B, `src/inventory.js`
  16,522 B, `src/persistence.js` 4,800 B, `src/hair-joints.json`
  8,413 B, `test/cas-swap.test.cjs` 25,738 B,
  `bannon-cas-swap.test.cjs` 18,699 B, `BANNON_CAS_SWAP.md`
  15,253 B), `bannon-cas-parts/bannon-cas-parts.js` (29,061 B),
  `bannon-hair-growth-bricks/bannon-hair-growth.js` (108,326 B,
  blob SHA `0a7820b4…`) + its `.md` (15,115 B),
  `bannon-caw-infinite/bannon-caw-infinite.js` (17,654 B) — plus the
  CAS picker wiring brick `tools/bricks-2k26/bannon-cas-picker-wiring.js`
  (12,831 B) + `bannon-cas-picker-wiring.test.cjs` (5,306 B). That is
  14 of the 21 files individually verified present on web-upgrade;
  the layout is proven (the picker test requires them as
  `../../bannon-cas-swap/src/cas-swap.js` etc. from
  `tools/bricks-2k26/`). The picker takes its dependencies INJECTED
  (it requires nothing itself). **The landed hair brick still
  contains BOTH `function missing(reason, extra)` and
  `function missing()` — the dead-helper bug this lane found is live
  in the merged file (verified in the fetched text), so D2's
  `missing()` fix is a real owed patch, not hypothetical.** The landed
  bricks also still carry their stale "Workspace only. Not merged,
  not appended, not live." headers. Consequence for D2: #419 landed
  the engines at ROOT level, not at this lane's D2 paths
  (`tools/wwe2k26/bricks/`, different filenames) — D2 as staged would
  create a second copy at a different home. See §6.
- **PR #417 — Append + wire all — MERGED 2026-11-23T02:15:54Z**
  (branch `muse/append-wire-all`). Lands `tools/bricks-2k26/
  append_all.py` — the single unified append/wiring script, declared
  THE runbook; it supersedes `append_bricks.py` (buggy),
  `append_bricks_modes.py`, `append_bricks_creation.py`,
  `append_bricks_choosable.py` (#411) and the show-mode script WITHOUT
  overwriting them — plus `APPEND_WIRE_ALL_PLAN.md` and the deploy-list
  changes in §4. Append order: TIER0 → SDB → ENTRANCE → CHAMPIONSHIPS
  → MATCHTYPES → CREATION_EXT → MODES → RENAMES → MODE_SCREENS →
  SETTINGS → HUDS → VICTORY → CREATION → SHOW MODE WIRING → CREATED
  ARENAS SHOWS PICKER → ISLAND CONTENT → CAW PARTS → BRAWL ARENAS
  (generated) → CHOOSABLE x3 → CLIPS v1.1.0 (REPLACE) → CAW INFINITE
  (generated). **Main-sync must run `append_all.py`, NOT
  `append_bricks_FIXED.py` alongside it** — this lane's D1 doc calls
  FIXED "RECOMMENDED"; that is superseded by #417. FIXED remains a
  correct unified alternative/reference (same marker logic, verified
  58/58), but running both would double-append. #417 independently
  re-verified all three marker bugs with the same fixes.
- **PR #424 — Sync web-upgrade to main — OPEN.** Head is the
  `muse/web-upgrade` branch itself (base `main`), so it picks up every
  web-upgrade merge automatically, including #422 (merged after #424
  was opened). Its body lists #409, #419, #417, #407, #406, #411, #412,
  #408 — it does NOT name #422, but the branch head includes it. The
  main-sync lane should confirm #422's merge commit (58ce1c4f) is in
  #424's diff before merging #424.
- **PR #421 — Port main #347 to web-upgrade (Port A) — OPEN.** Its body
  resolves the task brief's "main eb352e4": eb352e4b is the MAIN-side
  head of the a27baf73 → eb352e4b port, NOT the current main head.
  Current main head is `158a088f0c45cc78914ff378804498ea0cf179e0`
  (merge #413, 2026-11-23T01:20:23Z); eb352e4 is not in main's top 10.
- **PR #406 — Arena parts (lane g6) — MERGED 2026-11-23T01:41:51Z**
  (was OPEN at this lane's start). New web-upgrade head at this lane's
  D1 branch time: `2cd0353e`.
- **PR #407 — 16-influence JOINTS_0..3 converter — MERGED
  2026-11-23T02:20:25Z.** Open PRs still standing: #359, #382, #389
  (closed unmerged), #399, #414, #415, #416, #418, #421, #423, #424, #425.

## 6. D2 (CAS + hair) — NOT pushed; #419 already landed the content

This lane prepared a second PR (branch `muse/content-cas-reconcile`,
created from web-upgrade @ 5107af23, commit `5107af23a353da7e86205dc48ba97e66fce18b07`;
**the branch exists but carries no unique commits — nothing was pushed
to it**).
Staging is complete and verified at
`~/workspace/bannon-content-merge-staging/d2-cas/` (15 files, 412K):
both swap engines, the 37/37 reconcile check, the hair brick (with the
`missing()` dead-helper removal + re-pointed test requires), the
reconciliation doc, the corrected hair doc, the inventory, and the two
proof docs with landing-note headers. All suites re-run from the landed
layout: hair 30/30, matrix swap 161/161, roster swap 29/29, reconcile
check 37/37, `node --check` clean on all JS.

**Why it was NOT pushed:** PR #419 merged first (02:11:23Z) claiming
the same reconciled engines, the same hair brick, and a picker wiring
brick — 21 files. This lane could not initially resolve #419's exact
file list from the connector (no list-files tool; code search indexes
main only), so pushing D2 as staged risked creating a SECOND copy of
the same engines at different repo paths (`tools/wwe2k26/bricks/` vs
#419's layout) — two canonical homes for one rule set. That is exactly
the duplication the reconciliation was meant to prevent. Resolved late
in this lane from the picker test's require paths: #419 landed the
workspace trees VERBATIM at repo-root level (`bannon-cas-swap/`,
`bannon-cas-parts/`, `bannon-hair-growth-bricks/`,
`bannon-caw-infinite/`, plus the picker under `tools/bricks-2k26/`).
D2 as staged (`tools/wwe2k26/bricks/`) would duplicate all of that.
D2 stays held; its incremental items (below) must be re-based onto
#419's root-level layout instead.

**What D2 still uniquely contains (not in #419's PR body):**
1. The cross-engine proof `BANNON_CAS_SWAP_RECONCILE_CHECK.cjs`
   (37/37) — #419's body lists suite counts but no cross-engine check.
2. The reconciliation decision doc (`docs/
   bannon-cas-swap-reconciliation.md`) — the ONE rule + the caps
   decision + the still-blocked list in one place.
3. The corrected hair-growth record (30-test RDR2 state; #419's body
   only cites the count).
4. The hair-brick `missing()` dead-helper removal.
5. The corrected parallel-doc header (the "Elias hair → any model"
   line) and the proof-doc §5 supersede note.

**Recommendation to the parent:** do NOT push D2 as staged. #419's
layout is now known: repo-root trees (`bannon-cas-swap/`,
`bannon-cas-parts/`, `bannon-hair-growth-bricks/`,
`bannon-caw-infinite/`) + picker under `tools/bricks-2k26/`. Land
D2's incremental items 1–5 as a SMALL follow-up PR against THAT
layout (re-base the reconcile check's require paths to
`../../bannon-cas-swap/...` etc. from `tools/bricks-2k26/`, or place
the check at repo root; apply the `missing()` fix to the landed
`bannon-hair-growth-bricks/bannon-hair-growth.js`; land the
reconciliation doc + corrected hair doc beside the landed bricks).
Confirm the exact 21-file list with `git show --name-only a8befb51`
first. Delete or reuse the `muse/content-cas-reconcile` branch (it
carries no unique commits).

## 7. What is ready for main (main-sync handoff)

- **PR #424 (open) is the sync vehicle**: head `muse/web-upgrade`,
  base `main`. It now contains, via web-upgrade head 58ce1c4f:
  #408 (brawl), #411 (choosable), #412 (CAW infinite), #419 (CAS
  reconciled), #417 (append_all + deploy lists), #406 (arena parts),
  #407 (16-influence), #409 (mod clips), **and #422 (Tier 0 append
  pack)**. Confirm 58ce1c4f is in #424's diff before merging.
- **Branches/PRs ready (all merged to web-upgrade):** #408, #411, #412,
  #419, #417, #422 (+ #406, #407, #409, #410/#413 batches on main
  already). No open content PR from this lane except the D2 branch
  (see §6 — it carries no unique commits; delete or reuse it, do not
  merge it as-is).
- **Conflicts known:**
  - `docs/HANDOFF_CURRENT_WORK.md`: main 101,414 chars (SHA
    `ba46564e…`) vs web-upgrade **97,684 chars** (SHA `766e8362…`) —
    the task brief said 91,203; the web-upgrade file GREW since the
    brief (head moved). Delta is 3,730 chars, direction unknown from
    size alone — main-sync must diff content, not just take the longer
    file. Note #421 (Port A) deliberately appends main's Claude 2K26
    section (401 lines) to web-upgrade's HANDOFF — the sync must not
    double-append that section if #421 also lands.
  - **Two unified append scripts now exist:** `append_bricks_FIXED.py`
    (#422) and `append_all.py` (#417, declared runbook). Run
    `append_all.py` ONLY. Do not run both.
  - **ENTRANCE v2 vs live no-v2:** the append run skips ENTRANCE
    (already live); the repo v2 content delta stays undeployed unless
    main-sync takes the deliberate re-append decision (remove old block
    first). See §2.
  - **Web-upgrade head moved during this turn** (4 heads); re-verify
    the head immediately before merging #424.
  - **Main head anchor:** brief said "main eb352e4" — that is the
    port-lane target (eb352e4b), not current main head (158a088f0,
    merge #413). Do not rebase onto eb352e4.
- **Append run steps (VM / git-authed lane, after #424 merges or on
  web-upgrade before it — main-sync's call):**
  1. Check out the branch, confirm brick files under
     `tools/bricks-2k26/` (all required bricks verified present §2).
  2. `python3 tools/bricks-2k26/append_all.py --check` — expect the
     already-has / WOULD-append counts from `APPEND_WIRE_ALL_PLAN.md`
     (Tier 0 first; moveset-creator refused as standalone).
  3. Run it for real, grep every marker exactly x1 in BOTH
     `BANNON_v150.html` and `BANNON_v150.src.html`; run the harness
     gates.
  4. Redeploy, fresh `phone_play` census. Live build is still the stale
     2026-11-22 16:49 GMT build (5,614,597 B, sha256 `cb20104b…`); live
     in a real match is still ring kit + chop only.
- **Deploy lists:** #417 updated both in-repo (`build_deploy_tree.py`
  WHOLE_DIRS + `assets/modes`/`assets/matchtypes`/`assets/creation`;
  `bundle_apk_assets.cjs` + `assets/props/2k26`). Full workspace lists
  in §4. CAS binaries still need a git-authed machine / VM.

## 8. Still blocked — exact blockers in plain words

1. **Nothing is appended to the live engine yet.** The append run needs
   a repo checkout and a VM/git-authed lane; the connector is text-only
   and cannot run it against the 5.6 MB engine files. Live build is
   still the stale 2026-11-22 16:49 GMT build. The blocker is the
   append run + redeploy + fresh phone census (main-sync / VM lane).
2. **Rigged hair cannot move between models.** Elias hair needs 132
   strand joints, Enzo's 277; Finn/Cass have zero; the rigs share only
   20–24 strand names. The blocker is a missing rig (author hair
   joints, re-rig the donor hair, or accept hair that does not move).
3. **Beard/tattoo/mask/brow/face-paint per-part geometry is missing.**
   Beard exists only as the whole-overlay `M_Combinations` + painted
   texture (no per-stage variants, no zone mapping); the other four
   have nothing. The blocker is missing source assets / part tables
   (82/83 CAS screens unparsed).
4. **Body/face shape sliders have no mechanism.** Zero morph targets in
   any GLB — only whole-mesh swaps. The blocker is missing authored
   morph targets (or a 2K26 morph-table decode).
5. **No model exists for book-named people or a custom character.**
   The blocker is a missing model GLB per character (or a CAW authoring
   pass).
6. **Texture swaps are file-level only.** UV compatibility was not
   measured. The blocker is an unmeasured UV comparison (or a render
   check).
7. **Nothing is rendered or playable.** No swapped character has been
   rendered or played; no CAS picker exists in-game; nothing is
   appended to the live build. The blocker is the wiring chain
   (picker / Edit Character screen, append, Blender + phone eye-check)
   plus the binary landing (4 GLBs + DDS) via a git-authed machine.
8. **CAS caps composition is unwired.** CAW-infinite (unlimited) vs the
   swap engines' 2K26-base caps (`SLOT_CAP` / `LAYER_FULL`) — the
   Bannon-mode flag + a test proving a 61st layer and a 10,001st
   character succeed is owed before the CAS picker ships (see §3).
9. **D2 follow-up PR is owed, not yet opened.** #419's file layout
   is now RESOLVED (repo-root trees, 14/21 files individually
   verified present, layout proven by the picker test's require
   paths — the old "filenames unresolved" blocker is closed). What is
   still missing is the follow-up PR itself: the 37/37 reconcile
   check re-based to the root-level paths, the reconciliation doc, the
   corrected hair doc, and the `missing()` fix against the landed
   `bannon-hair-growth-bricks/bannon-hair-growth.js` (which still
   contains both declarations). The blocker is simply that no lane
   has opened it yet.
10. **The moveset creator is still a standalone document.** The append
    scripts refuse it by design. The blocker is a conversion (extract
    the `<script>` body into an append fragment) before it can land.
11. **`/tmp` on this VM is 100% full** (512M tmpfs; `/tmp/rartest`
    holds 492M, another lane's files — not deleted). It broke one
    `node --test` run with ENOSPC mid-turn. The blocker is disk
    cleanup by whoever owns `/tmp/rartest`; workspace scratch was used
    instead and all suites passed.

## 9. Test counts (all re-run by this lane, 2026-11-23)

| Suite | Result |
|---|---|
| Tier 0 append simulation (real live engine) | 58/58 |
| Hair growth (staged, landed layout) | 30/30 |
| CAS swap, matrix engine (staged) | 161/161 |
| CAS swap, roster/layer engine (staged, `node --test`) | 29/29 |
| CAS reconcile cross-check (new, staged) | 37/37 |
| CAW infinite | 44/44 |
| Brawl arenas | 22/22 |
| Choosable bricks harness | 141/141 |

Counts that moved during this turn (parallel lanes editing live files):
hair 19 → 21 → 28 → 30; matrix swap 158 → 161; roster swap 27 → 29.
Counts above are as re-run at the end of this lane.

## 10. Environment notes (for the parent)

- GitHub connector worked for every write in this lane (account
  `mhvnsnt`): branch create, push-files, PR create, merge — each asked
  for approval once and was approved. The Tier 0 pack's earlier note
  ("no approval available inside this subagent turn") did not hold in
  this turn; the choosable (#411) and CAW (#412) lanes had already
  proven the path.
- `get_file_contents` truncates large files (web-upgrade's
  `build_deploy_tree.py` came back 10,257 chars vs 14,159 B on disk).
  Do not rely on it for full-file verification of files over ~10 KB.
- `search_code` indexes the DEFAULT branch (main) only — it returns 0
  for files that exist only on web-upgrade. Do not use it to prove
  absence on web-upgrade.
- `list_commits` with a `path` argument works as a per-file/per-dir
  probe for "was this touched by commit X" (top result = X iff touched).
- `MEMORY.md` changed twice during this turn from outside this lane
  (a coverage line removed; bald/grow rules, Tarzanian Devil, JCW show,
  class/combo systems, PURPLE LOT notes added). None of it conflicts
  with this lane; the bald/grow rules corroborate the hair doc's
  never-grows audit (Locomotive / Gunner / Bill Dozer).
