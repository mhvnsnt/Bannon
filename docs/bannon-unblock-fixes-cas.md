# Bannon unblock fixes — sandbox regressions + CAS reconciliation (2026-11-23)

Unblock lane, 2026-11-23 ~02:00–02:35 EST. No push/merge (no git auth in sandbox).
Headline: the task brief's premises for items 1–4 were stale — the fixes were
already in the sandbox from the 2026-11-22/23 lanes, and every suite already
passed before this lane touched anything. What this lane actually changed:
(3) the reconcile check could not even load in this sandbox layout — fixed,
now proves the engines agree 37/37; (5) the moveset-creator fragment is
converted and proven appendable; (1) the hair-growth record's stale "28"
corrected to the true 30. Everything below was re-run fresh in this lane.

## 1. Hair-growth Witcher freeze — NOT BROKEN, no code change needed

- Claim in brief: `trimBeard('goatee')` never sets the freeze flag.
- Finding: FALSE in the current sandbox. The flag-setting call is present in
  `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth.js:1033`:
  `if (FREEZE_BEARD_STYLES.indexOf(styleId) !== -1) { freezeGrowth(c, 'beard'); }`
  with `'goatee'` in `FREEZE_BEARD_STYLES` (line 755). Verified live, not just
  by reading: direct `trimBeard(c,'goatee')` sets `growthFrozenBeard=true`
  (history `growth-frozen` + `beard-trim`); `barberVisit(c,{beardStyleId:'goatee'})`
  also sets it. The existing test "Witcher freeze" asserts exactly this and passes.
- True final count: **30/30, not 28/28.** The brief's "28/28 (was 30/30)" is
  self-contradictory and both numbers are wrong as a target: the test file has
  30 `t()` tests — the beard-variants lane added 2 (per-stage beard variants +
  bald-start/never-grows engine) on top of the 28 the record file still quoted.
  Doc fix only: `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth-bricks.md`
  "Test results" now says ALL 30 TESTS PASSED, with the 28→30 explanation.
- Re-run: `node bannon-hair-growth.test.cjs` → **ALL 30 TESTS PASSED** (exit 0).
  Companion: `node bannon-hair-physics.test.cjs` → **ALL 9 TESTS PASSED**.

## 2. Show-mode harness ENTRANCE v2 stale expectation — ALREADY FIXED, no change needed

- The "v2" marker was the marker-fix lane's catch (2026-11-22/23): the earlier
  patched script used `<!-- BANNON · 2K26 ENTRANCE v2`; the LIVE header has no
  "v2" (0 hits live, line 78794 of the deployed engine). The fix is already in
  both live scripts:
  - `~/workspace/bannon-2k26-choosable-bricks/append_bricks_choosable.py:106` —
    exact marker `"<!-- BANNON · 2K26 ENTRANCE"` (comment at :108–113 records
    the v2 trap), and `~/workspace/bannon-2k26-choosable-bricks/README.md` §
    "marker bugs" #3.
  - `~/workspace/bannon-show-mode-wiring/append_bricks.py:23–25` — same correction.
  - The only remaining "ENTRANCE v2" strings in the workspace are historical
    notes / superseded scripts (land-all docs, APPEND_FIX_TEST.py, batch
    staging copies) — none of them is a live append path.
- Re-run: `node test_show_mode_wiring.cjs` in
  `~/workspace/bannon-show-mode-wiring/` → **119 passed, 0 failed** (exit 0).
- Also re-ran the play harness `~/workspace/bannon-show-mode-play/harness.cjs`
  → 85 checks: **62 PLAY / 7 SIM-ONLY / 16 BLOCKED** (exit 0). The 16 BLOCKED
  are known missing-source items (Draft, MyGM sim, Watch Show, GhostWriter,
  cutscenes, etc.), not failures; there is no ENTRANCE check in that harness.

## 3. TWO CAS swap engines — ALREADY AGREE; the reconcile check itself was broken, fixed

Engines:
- A (verdict matrix): `~/workspace/bannon-cas-swap/bannon-cas-swap.js` — `swapPart()`
- B (roster/layer): `~/workspace/bannon-cas-swap/src/cas-swap.js` — `applyPart()`

Picked rules (ONE rule set, reconciled 2026-11-22, recorded in both engines'
headers and in `~/workspace/bannon-cas-swap/BANNON_CAS_SWAP.md` "Reconciled rules"):

- (a) Rigged hair REFUSES cross-model. Evidence (GLB): Elias M_Hair is driven
  by 134 strand joints (132 weight>0), Enzo by 287 (277 weight>0); Finn/Cass
  have 0 hair joints (M_Hair 100% J_Head). The "unrigged fallback" was the SAME
  M_Hair mesh — its skin weights still point at strand joints the target does
  not have — so there was no safe fallback. `elias-hair`/`enzo-hair` ARE the
  rigged mesh (`kind:'rigged-mesh'`, `requiresHairRigOf` set); no
  `elias-hair-unrigged`/`enzo-hair-unrigged` ids exist. Only Finn/Cass
  (J_Head-only) hair transplants; rigged hair fits only its own model;
  bald/hide always works. Verified live: A Elias hair→Finn refuses (132
  missing joints), B refuses MISSING_JOINTS (134, incl. 2 zero-influence
  grouping nodes — same geometry, different counting convention, both
  asserted in the reconcile check).
- (b) Clothing/accessories are SHARED-SLOT STRICT, transplant-ADD retired.
  A mesh applies only where the target GLB already has that exact mesh name
  (case-sensitive — Cass `M_U_acce` vs Elias/Enzo `M_U_Acce` are different
  meshes). Otherwise refuse MISSING_MESH naming the exact mesh. Why: baked
  per-model meshes, no refit step in hand — grafting would clip/float and
  invent a fit; 2K26 CAS clothing is slot-based. Shared meshes (`M_Shoes`,
  `M_Bottoms` Cass/Elias/Enzo, `M_Combinations`, wrists) still swap freely.
- (c) Beard geometry EXISTS on all 4: `M_Combinations` carrier + beard painted
  into `head_color.dds`. No mesh NAMED `M_Beard`. Per-stage variants still missing.

What this lane changed: `~/workspace/bannon-cas-swap/reconcile-check.cjs`
could NOT run in this sandbox — it exited 1 with MODULE_NOT_FOUND because its
requires used repo layout (`./BANNON_CAS_SWAP.js`, `./cas-swap/src/cas-swap.js`,
`./cas-swap/src/inventory.js`) while the sandbox files are
`./bannon-cas-swap.js`, `./src/cas-swap.js`, `./src/inventory.js`. Added a
`requireHere(repoPath, sandboxPath)` fallback (repo path tried first, so the
file still works unchanged in repo layout) and a header note. No engine logic
touched — both engines already agreed; the proof just could not execute here.

- Re-runs (all exit 0):
  - `node bannon-cas-swap.test.cjs` (engine A) → **161 passed, 0 failed**
  - `node --test test/cas-swap.test.cjs` (engine B) → **29 pass, 0 fail**
  - `node reconcile-check.cjs` → **37 passed, 0 failed** (was: exit 1, MODULE_NOT_FOUND)

## 4. CAS parts MODEL_SLOTS table — ALREADY CORRECT, verified independently

- Table: `~/workspace/bannon-cas-parts/bannon-cas-parts.js:149` (`MODEL_SLOTS`),
  header at :32–34 already records the 2026-11-22 correction (old table wrongly
  gave Finn M_Tops/M_U_Acce/M_L_a_acce/M_R_wrist, Cass M_Tops/M_U_Acce, Enzo
  M_Tops).
- Independent check this lane (not trusting the table): set-diff of
  `MODEL_SLOTS` vs the GLB matrix in `~/workspace/bannon-cas-swap/src/inventory.js`
  (`MODELS.*.meshes`) and vs engine A `MODEL_MESHES` in
  `~/workspace/bannon-cas-swap/bannon-cas-swap.js`, for all 4 models:
  Finn 17/17, Cass 14/14, Elias 19/19, Enzo 20/20 — **zero differences in any
  direction, all three sources identical**. No code change needed.
- Re-run: `node bannon-cas-parts.test.cjs` →
  **44 passed, 0 failed** (includes the MODEL_SLOTS correction checks).

## 5. Moveset creator 19th brick — CONVERTED, appendable, proven (this lane)

- Standalone doc (untouched, still the source):
  `~/workspace/bannon-land-all/tools/moveset-creator/BANNON_MOVESET_CREATOR.html`
  (also `~/workspace/bannon-modded-move-packs/BANNON_MOVESET_CREATOR.html`).
  A Batch 3 fragment already existed at
  `~/workspace/bannon-big-batch/BANNON_MOVESET_CREATOR.html` (2026-11-23 00:35)
  but it was NOT append-ready: its header comment did not contain the append
  script's exact marker, and (more importantly) its script tail was still the
  standalone-page UI wiring.
- New fragment: `~/workspace/bannon-2k26-choosable-bricks/BANNON_MOVESET_CREATOR.html`
  (128,957 B). Conversion, from the Batch 3 fragment:
  - DOCTYPE/`<html>`/`<head>`/`<style>`/`<body>` wrapper removed; script body
    kept verbatim up to `exportMoveset`.
  - The standalone-page UI section REMOVED, not kept: `showMsg` /
    `renderSlots` / `renderMoves` + load-time `getElementById` bindings +
    `renderSlots(); renderMoves();`. Why it had to go: in the engine those
    elements (#msg/#slots/#moves/#packFilter/#statusFilter/#exportBtn/
    #clearBtn) do not exist, so `document.getElementById('packFilter').onchange`
    throws at load. Proven: the standalone script throws
    `TypeError: Cannot set properties of null (setting 'onchange')` in an
    engine-like DOM (all `getElementById` → null); the fragment loads clean.
  - Engine-safe tail added: data-only fetch refresh of
    `assets/moves/2k26/MOVESET_CREATOR_MOVES.json` (updates MOVES/COUNTS, no
    UI calls; embedded snapshot stands on 404) + the unchanged
    `window.BANNON_MOVESET_CREATOR` export. `applyDecoded`'s guarded
    `typeof renderMoves === 'function'` calls are kept — they no-op here.
  - Header comment contains the append script's exact marker
    (`BANNON_MOVESET_CREATOR — moveset-creator wiring`) exactly ONCE —
    a first draft had it twice (header + Marker note), which broke the
    append script's exactly-x1 invariant; fixed by rewording the note.
  - Header contains no literal `<script>` string (the harness extracts script
    bodies with `/<script>([\s\S]*)<\/script>/` from the first occurrence).
  - Data unchanged: 35 moves (27 decoded, 8 defs-only), 137 clip files,
    11 finishers; source `MOVESET_CREATOR_MOVES.json` (snapshot 2026-11-22).
    Refuse contract unchanged: finisher slot starts EMPTY, never a generic;
    undecoded move assignment refuses.
- Harness updates in `~/workspace/bannon-2k26-choosable-bricks/test_choosable_bricks.cjs`:
  append simulation now stages the fragment (not the standalone doc);
  WOULD-append x12→x13 per engine (24→26 total), new markers 12→13,
  "moveset refused/x0" checks flipped to "WOULD append / marker x1";
  §1 node --check for the fragment; §7 fragment-shape + marker checks and an
  isolated vm-load check (engine-like DOM, finisher empty, undecoded refuses).
  §7 still asserts the land-all doc IS a standalone doc.
- Docs updated: `~/workspace/bannon-2k26-choosable-bricks/README.md` (fragment
  row, 147/147, "NOT in this delivery" bullet rewritten) and
  `~/workspace/bannon-2k26-choosable-bricks/TEST_RESULTS.md` (re-captured output).
- Re-run: `node test_choosable_bricks.cjs` → **147 passed, 0 failed**
  (was 141/141; +6 new checks: node --check fragment, fragment shape, marker,
  vm-load x3). Append simulation inside it: --check WOULD append x13/engine,
  real run appends 13/engine with every new marker exactly x1, second run
  appends nothing (idempotent).
- Nothing missing to do this conversion — it is done. What is NOT done (out of
  scope, VM lane): copying the fragment into `tools/bricks-2k26/`, running the
  real append, PR, redeploy, `phone_play` census.

## Final test counts (all re-run fresh this lane, exit 0)

| Suite | Result |
|---|---|
| Hair growth `bannon-hair-growth.test.cjs` | 30/30 |
| Hair physics `bannon-hair-physics.test.cjs` | 9/9 |
| Show-mode wiring `test_show_mode_wiring.cjs` | 119/119 |
| Show-mode play `harness.cjs` | 85 checks: 62 PLAY / 7 SIM-ONLY / 16 BLOCKED (BLOCKED = known missing-source items) |
| CAS swap engine A `bannon-cas-swap.test.cjs` | 161/161 |
| CAS swap engine B `test/cas-swap.test.cjs` | 29/29 |
| CAS reconcile `reconcile-check.cjs` | 37/37 (was exit 1 MODULE_NOT_FOUND before the path fix) |
| CAS parts `bannon-cas-parts.test.cjs` | 44/44 |
| Choosable bricks `test_choosable_bricks.cjs` | 147/147 (was 141/141) |

## Files changed this lane

- `~/workspace/bannon-cas-swap/reconcile-check.cjs` — require fallback (repo + sandbox layouts).
- `~/workspace/bannon-2k26-choosable-bricks/BANNON_MOVESET_CREATOR.html` — NEW, 19th brick fragment.
- `~/workspace/bannon-2k26-choosable-bricks/test_choosable_bricks.cjs` — sim stages the fragment; 6 new checks.
- `~/workspace/bannon-2k26-choosable-bricks/README.md` — fragment row, 147/147, moveset bullet.
- `~/workspace/bannon-2k26-choosable-bricks/TEST_RESULTS.md` — re-captured 147/147 output.
- `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth-bricks.md` — "28" → "30" correction note.
- `~/workspace/bannon-unblock-fixes-cas.md` — this record.

## Flags for the parent (not acted on — outside this task's scope)

- Owner bald/grow calls arrived in MEMORY.md mid-run from another lane
  (2026-11-22): Locomotive, Gunner, Bill Dozer are NEVER-GROWS scalp AND
  beard (bald forever); Cypher is bald now in some attires but CAN grow hair
  and beard. The hair-growth brick's bald-start audit still says 0
  never-grows with book evidence and classifies Locomotive as 'unknown'
  (`classifyBaldStart('Locomotive').scalp === 'unknown'`). Those owner calls
  contradict the audit's current output — the audit needs an owner-override
  update in a follow-up; I did not change it (not one of the 5 items, and I
  am sole editor of the hair brick this run — the parent should route it).
- `/tmp` on this VM is 100% full (512M tmpfs; `/tmp/rartest` 492M belongs to
  another lane — not touched). Tool-output paging failed once because of it;
  all test output this lane was redirected to workspace scratch files instead.
  Scratch dir `~/workspace/_unblock-scratch/` (logs only) was removed after
  the runs; results live in this record.
- The `.cas-land-staging/` and `bannon-content-merge-staging/` copies of the
  CAS/hair files were NOT touched — only the canonical dirs above. If a lane
  re-syncs from staging copies, it must re-sync from the canonical files.
