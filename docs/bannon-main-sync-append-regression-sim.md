# Bannon main-sync append + regression simulation — 2026-11-23

Workspace only. **No repo writes, no live deploy, nothing pushed, no branch/PR/merge.**
Owner task: sync web-upgrade → main, run append with fixed markers, redeploy,
prove no break / no slowdown. This lane did the simulation + test re-runs only.

## 1. What was simulated, and against what

- **Live engine copies in workspace (verified this run):**
  `bannon-show-mode-play/BANNON_v150.live.html` and
  `.live-check/BANNON_v150_live.html` — byte-identical, both
  5,614,597 B, sha256 `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`
  (downloaded 2026-11-23 00:39 UTC, Last-Modified Sun, 22 Nov 2026 16:49:46 GMT).
- **Append script:** `bannon-2k26-choosable-bricks/append_bricks_choosable.py`
  (unified FIXED script, 19 bricks: 16 base + 3 choosable; exact-marker table,
  marker-in-own-brick guard, standalone-doc refusal, `--check`).
- **Staging** (`/tmp/bannon-sync-sim`, driver `/tmp/bannon-sync-sim.py`):
  fresh copy of the live engine as both `BANNON_v150.html` and
  `BANNON_v150.src.html`, plus `tools/bricks-2k26/` with:
  - **7 REAL brick files:** `BANNON_CHOOSABLE_2K26.html` (43,619 B),
    `BANNON_CHOOSABLE_CREATION.html` (23,093 B),
    `BANNON_CHOOSABLE_CATALOGS.html` (19,146 B),
    `BANNON_SHOW_MODE_WIRING.html` (42,566 B),
    `BANNON_HIDDEN_ASSETS.html` (2,214 B),
    `BANNON_RING_NSIDED.html` (36,086 B),
    `BANNON_MOVESET_CREATOR.html` (91,710 B).
  - **12 STUB fragments** (TIER0, SDB, ENTRANCE, CHAMPIONSHIPS, MATCHTYPES,
    CREATION_EXT, MODES, RENAMES, MODE_SCREENS, SETTINGS, HUDS, CREATION):
    these 12 brick files exist ONLY in the repo under `tools/bricks-2k26/` —
    none is in the workspace. Stubs carry the REAL first-line headers
    (live-engine headers for the 6 live bricks; show-mode lane's repo-fetch
    headers for the rest, same as `bannon-tier0-landing-pack/simulation/sim_real_engine.py`).
    **Stub caveat: the stubs prove marker idempotency only. They do NOT prove
    the real brick content appends cleanly** (e.g. the staged engine has no
    `window.BANNON_2K26_TIER0 =` — the stub used a `BANNON_STUB_` name).
    The real-brick check must happen on the VM lane with a real repo checkout.

## 2. Append simulation result — PASS

| Step | Result |
|---|---|
| Before | 6 live markers x1 each (SDB, ENTRANCE, CHAMPIONSHIPS, MATCH TYPES, CREATION EXT, MODES); 12 new markers x0; moveset-creator marker x0 |
| `--check` | already-has x6, WOULD append 12, moveset-creator SKIP (standalone doc), exit 0 |
| Run 1 | **appended 12 bricks** to each engine, exit 0; size 5,614,597 → **5,781,902 B (+167,305 B, +3.0%)**; both engines identical sha256 `097de7ab490c9e78` |
| After run 1 | **all 18 appendable markers exactly x1 in BOTH engines** (6 live stayed x1, 12 new x1); moveset-creator x0 (refused, as designed) |
| Run 2 | **no changes, delta 0 B**, all 18 "already has", exit 0 |
| Byte-identity | all 6 real appended bricks present byte-identically in the staged engine |
| Syntax | `node --check` clean on extracted scripts of RING, SHOW_MODE_WIRING, HIDDEN_ASSETS bricks |

The 19th brick, `BANNON_MOVESET_CREATOR.html`, is a standalone HTML document
(`<!DOCTYPE html>…`) and is **refused by design** — it needs its `<script>`
body extracted into an append fragment first (conversion owed, same as prior
lanes found). No double-append anywhere: ENTRANCE stayed x1 (the "v2" fix
works), CREATION appended x1 despite the CREATION_EXT prefix collision.

## 3. Test suites re-run this turn (fresh, no reused numbers)

| Suite | File | Result (this run) |
|---|---|---|
| Choosable | `bannon-2k26-choosable-bricks/test_choosable_bricks.cjs` | **141/141 PASS**, exit 0 |
| Marker-fix | `bannon-append-marker-fix/test_marker_fix.py` | **28/28 PASS**, exit 0 |
| Show-mode | `bannon-show-mode-wiring/test_show_mode_wiring.cjs` | **118/119 — 1 FAIL** (see below) |
| Show-mode append sim | `bannon-show-mode-wiring/test_append_simulation.py` | **17/17 PASS**, exit 0 |
| Land-all append fix | `bannon-land-all/APPEND_FIX_TEST.py` | **PASS** (17 bricks append-once / skip-on-rerun) |
| Brawl arenas | `bannon-brawl-arenas/BANNON_BRAWL_ARENAS.test.cjs` | **22/22 PASS**, exit 0 |
| CAW infinite | `bannon-caw-infinite/bannon-caw-infinite.test.cjs` | **44/44 PASS**, exit 0 |
| Hair growth | `bannon-hair-growth-bricks/bannon-hair-growth.test.cjs` | **FAIL — 7 pass, abort at test 8/28** (see below) |
| Hair physics | `bannon-hair-growth-bricks/bannon-hair-physics.test.cjs` | **9/9 PASS**, exit 0 |
| CAS swap (checks) | `bannon-cas-swap/bannon-cas-swap.test.cjs` | **161/161 PASS**, exit 0 |
| CAS swap (node:test) | `bannon-cas-swap/test/cas-swap.test.cjs` | **29/29 PASS**, exit 0 |
| CAS parts | `bannon-cas-parts/bannon-cas-parts.test.cjs` | **37/37 PASS**, exit 0 |
| Big-batch play | `bannon-big-batch/test_big_batch_play.cjs` | **25/25 PASS**, exit 0 |
| Show-mode play harness | `bannon-show-mode-play/harness.cjs` | **85 checks: PLAY 62 / SIM-ONLY 7 / BLOCKED 16 — identical to run4** |
| Clips 41 | — | **NOT FOUND as a standalone suite** (see below) |

### 3a. Show-mode 118/119 — the 1 failure is a stale harness expectation, not a brick bug
- First run crashed: `/tmp/bsmw/` fixtures were partly gone (ephemeral `/tmp`
  cleaned since 2026-11-23) — 86 ok, then 4 "fixture missing" FAILs, then
  ENOENT abort before §5–6. Reconstructed the 4 missing fixtures from
  grounded sources (live-engine header lines verbatim for ENTRANCE /
  CHAMPIONSHIPS; repo-fetch headers from `sim_real_engine.py` for TIER0 /
  CREATION); 3 fixtures (MODES / MATCHTYPES / CREATION_EXT) had survived.
- After reconstruction: **118 passed, 1 failed** — the failing check is
  `marker guard: <!-- BANNON · 2K26 ENTRANCE v2 is inside brick_BANNON_2K26_ENTRANCE.src`.
  The harness still expects the "v2" marker; the LIVE header has no "v2"
  (`ENTRANCE v2` 0 hits live, verified again this run). The marker-fix lane
  already proved this expectation wrong (test b1), and the fixed append
  script correctly uses the bare `<!-- BANNON · 2K26 ENTRANCE` marker —
  my §2 sim proves ENTRANCE stays x1. **Action owed: fix the harness
  expectation to the bare marker, not the brick.**

### 3b. Hair-growth FAIL — genuine regression, source edited after the last green claim
- `bannon-hair-growth.test.cjs`: 7 PASS, then abort at test 8/28
  ("Witcher freeze (§2c)"): `trimBeard(c, 'goatee')` does NOT set
  `c.growthFrozenBeard` — `AssertionError: goatee (named look) freezes beard
  growth (got false, want true)`. Tests 9–28 never ran.
- Root cause (read, not guessed): `cutHair` / `trimBeard` in
  `bannon-hair-growth.js` only *mention* the freeze in the returned note
  text; they never set `c.growthFrozenHair/Beard = true` for named styles.
  Their comments claim "(freezeGrowth above, from the concurrent lane,
  already set the flag…)" — but nothing in either function calls
  `freezeGrowth`. The flag-setting call was lost in a merge/edit.
- Timeline proves regression, not a bad test: the doc
  `bannon-hair-growth-bricks.md` claims "ALL 28 TESTS PASSED" (written
  2026-11-23 01:31:30), but the source `.js` was edited LATER
  (01:37:24), after the test file (01:28:20). **Action owed: restore the
  freeze-setting in `cutHair`/`trimBeard` (one line each: set the flag when
  the style is in FREEZE_HAIR/BEARD_STYLES), then re-run to 28/28.**
  Hair-physics (9/9) is unaffected.

### 3c. "Clips 41" — no such suite exists in the workspace
- No file in the workspace contains "41 passed" / "41/41", and
  `bannon-all-clips-100/` contains no test harness at all.
- Clips coverage that WAS re-run: the choosable harness's clip-census checks
  (inside its 141 — 11,372 clip rows, 169 decoded / 97 landed / 150 baked /
  1 live chop 4662) and the show-mode-play harness re-run above, which loads
  the live clips brick `270_clips2k26.js` successfully. If "clips 41" means a
  different suite, its location needs naming — it is not findable as stated.

### 3d. Counts vs the brief
The brief's expected counts (show-mode 119 ✓, choosable 141 ✓, marker-fix 28 ✓,
brawl 22 ✓, CAW 44 ✓) all reproduced exactly. CAS measured 161 + 29 + 37
(the brief's "27+158" does not match any file's current counts — measured
numbers above are the re-run truth). Hair measured 28 growth + 9 physics
(the brief's "hair 21" matches neither file's current test count).

## 4. Performance — baseline vs this sync

**Baseline (workspace records, not re-measured here):**
- Wave 5 `phone_play.cjs`, 2026-11-22 (`bannon-617k-tris-plan.md`):
  **617,185 tris / 77 skinned** after the real 2K26 ring kit loads
  (68,576 / 2 without kit). Hosted census: **75 shader programs**.
- Phone budget: **~150k tris, skinned = wrestlers + ref only, <60 shader
  programs** → the live game is already **4.1× over** the tri budget
  (467,185 tris to cut, ~76%) **before** this sync.

**What this sync adds (measured in the sim):**
- Engine file: +167,305 B (+3.0%) per engine copy. Real bricks total
  166,724 B: choosable 85,858 B, show-mode wiring 42,566 B, hidden assets
  2,214 B, ring N-sided 36,086 B (remainder ~581 B is the 12 stub fragments).
- **Zero new geometry at boot, zero new tris, zero new shader programs,
  zero new draw calls at startup:**
  - Choosable (3) + show-mode wiring bricks are data/registration JS —
    they set `window.BANNON_CHOOSABLE_*` / `window.BANNON_SHOW_MODE_WIRING`
    and return; no `fetch`, no listeners, no THREE calls.
  - Hidden-assets brick is a draft loader stub: its `load()` only logs a
    warning ("draft loader, not wired") — it loads no GLB until wired.
  - Ring N-sided loads its GLB only on demand: `ensureVariant()` runs only
    when a 6/8-sided variant is picked and enabled; at default startup it
    loads nothing (rope helper is a tiny procedural `InstancedMesh` of
    6-sided cylinders, built only for the picked variant).
  - No brick contains a tri count (grep: no `N tris` figure in any of the 7
    real bricks); the word "tris" appears only in a comment in the choosable
    catalogs brick citing the 617k plan.
- **Caveats, stated plainly:**
  - **No live FPS / tris / shader-program measurement was possible here.**
    There is no phone, no browser run, and no live deploy in this sandbox;
    the sim is file-level only. The +3% file size implies slightly more
    JS parse at load; the runtime cost is unmeasured.
  - The 6/8-sided ring GLBs' tri cost is **unmeasured** — when a player
    picks one, it swaps in a different ring GLB whose tris are not counted
    anywhere in the workspace. That is a per-pick cost, not a startup cost.
- **Verdict: nothing in the data would slow the game down at startup, and
  the sync does not change the 617k-tri problem — it neither fixes it nor
  worsens it.** The pre-existing 4.1× over-budget tri load (ring kit +
  arena shell + crowd) is untouched by these bricks.

## 5. What still needs a real checkout / VM run

1. **Repo checkout (VM lane, git-authed):** the 12 stub bricks exist only in
   the repo (`tools/bricks-2k26/` on web-upgrade). Verify each real brick
   file's first line against the script's marker table (the guard aborts on
   mismatch — that is the safety net), then run the REAL
   `append_bricks_choosable.py` (expect: already-has x6, append 12,
   moveset-creator refused, second run appends nothing).
2. **PR #401 marker fix:** land the fixed append scripts (branch → PR →
   merge, never main directly) before the append run.
3. **Moveset-creator conversion:** extract the `<script>` body of
   `BANNON_MOVESET_CREATOR.html` (91,710 B standalone doc) into an append
   fragment before it can land — currently refused by design.
4. **Redeploy + fresh `phone_play` census:** re-measure tris / skinned /
   shader programs / FPS on the phone after deploy — the only way to prove
   the live performance claim. Also re-check the 6/8-sided ring GLB tris.
5. **Hair-growth freeze fix** (§3b) and **show-mode harness v2 fix** (§3a),
   then re-run both suites to green.
6. **"Clips 41" identity:** confirm which suite that name refers to — no
   standalone clips suite was found in the workspace.
7. **`/tmp/bsmw` fixtures are ephemeral:** the 4 reconstructed fixtures live
   only in `/tmp` and will vanish again; the show-mode harness should read
   them from the workspace (or regenerate them) instead of `/tmp`.
