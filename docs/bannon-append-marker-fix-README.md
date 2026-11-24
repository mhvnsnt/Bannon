# Bannon append-marker fix — report (2026-11-23)

Workspace only. Nothing touched on GitHub, nothing pushed.
Fix dir: `~/workspace/bannon-append-marker-fix/`

## Files in this dir

| File | What it is |
|---|---|
| `append_bricks_FIXED.py` | The fixed script: ONE unified append list (16 bricks), exact-marker table, marker guard, fragment-shape guard, `--check`. |
| `append_bricks.py.patch` | Unified diff, original `tools/bricks-2k26/append_bricks.py` → fixed script (248 lines). Verified: `patch -p1 --dry-run` applies cleanly and the patched file is byte-identical to `append_bricks_FIXED.py`. |
| `test_marker_fix.py` | Standalone test (stdlib only). **28/28 passed, exit 0** (run twice). Full output in `test_output.txt`. |
| `test_output.txt` | Captured test output. |

## 1. Append-script inventory (every copy found in ~/workspace)

Filename search (`append*`, excluding venvs/blender/ghidra/sdks) + `def marker`
grep found exactly these — no other append scripts exist in the workspace:

| File | Status |
|---|---|
| `bannon-show-mode-wiring/append_bricks.py` | PATCHED by the show-mode lane (exact-marker table + Tier 0 + SDB) |
| `bannon-show-mode-wiring/append_bricks_modes.py` | UNCHANGED, already exact markers (RENAMES / MODE_SCREENS / SETTINGS / HUDS) |
| `bannon-show-mode-wiring/append_bricks_creation.py` | PATCHED by the show-mode lane (em-dash marker) |
| `bannon-show-mode-wiring/append_bricks_showmode.py` | NEW by the show-mode lane (wiring + hidden-assets + ring, conditional) |
| `bannon-show-mode-wiring/orig/append_bricks.py` | ORIGINAL, buggy marker — the reference copy |
| `bannon-show-mode-wiring/orig/append_bricks_modes.py` | Original, already correct |
| `bannon-show-mode-wiring/orig/append_bricks_creation.py` | Original, prefix-collision bug |
| `bannon-show-mode-wiring/patches/append_bricks.py.patch` | Show-mode lane's patch for (1) |
| `bannon-show-mode-wiring/patches/append_bricks_creation.py.patch` | Show-mode lane's patch for (3) |
| `bannon-land-all/APPEND_FIX.patch` + `APPEND_FIX_TEST.py` | Land-all lane's patch + test (no standalone script file) |

### The buggy marker(), quoted verbatim (orig/append_bricks.py:19-20)

```python
def marker(path):
    return "<!-- BANNON · " + os.path.basename(path).replace("BANNON_", "").replace(".html", "")
```

It builds the marker from the FILENAME, e.g. `<!-- BANNON · 2K26_MODES` (underscore).

### The buggy creation marker, quoted (orig/append_bricks_creation.py)

```python
("tools/bricks-2k26/BANNON_2K26_CREATION.html", "<!-- BANNON · 2K26 CREATION"),
```

## 2. Bug confirmation — against the REAL live engine, not just simulation

Downloaded `http://132.145.194.139/bannon/BANNON_v150.html` 2026-11-23 00:30 UTC
(5,614,597 B, sha256 `cb20104b…` — kept at `/tmp/BANNON_v150_live.html`, ephemeral):

| String | Live hits | Meaning |
|---|---|---|
| `<!-- BANNON · 2K26_MODES` (old, underscore) | 0 | old marker matches NOTHING |
| `<!-- BANNON · 2K26 MODES` (space) | 1 | brick already live, x1 |
| `<!-- BANNON · 2K26 ENTRANCE` | 1 | live, x1 |
| `<!-- BANNON · 2K26 CHAMPIONSHIPS` | 1 | live, x1 |
| `<!-- BANNON · 2K26 MATCH TYPES` | 1 | live, x1 |
| `<!-- BANNON · 2K26 CREATION SUITE EXTENDED` | 1 | live, x1 (line 79297) |
| `<!-- BANNON · 2K26 SDB STRINGS` | 1 | live, x1 |
| `<!-- BANNON · 2K26 CREATION` (old creation marker) | 1 | prefix of the EXT header — false positive |
| `window.BANNON_2K26_CREATION =` | 0 | CREATION brick genuinely NOT appended |
| `BANNON_2K26_TIER0` | 0 | Tier 0 NOT appended |
| `BANNON_2K26_RENAMES` / `BANNON_2K26_MODE_SCREENS` | 0 / 0 | modes bricks NOT appended |
| `BANNON_SHOW_MODE_WIRING` / `BANNON · HIDDEN ASSETS` | 0 / 0 | new bricks NOT appended |

Reproduction (test checks a1–a5, c1): old `marker()` misses 5/5 live bricks;
running the ORIGINAL `append_bricks.py` on a live-like engine appends 5
bricks (engine grows — double-append demonstrated). Original creation
script reports "already has" while `window.BANNON_2K26_CREATION =` is
absent — skip-forever demonstrated. (The 7 plain-CREATION mentions live
are defensive references inside the EXT brick, e.g.
`if(window.BANNON_2K26_CREATION && !window.BANNON_2K26_CREATION.parts)`.)

### Two corrections to prior lanes, both found by checking the real engine

1. **ENTRANCE "v2" marker is WRONG — caught by this lane's test (b1).**
   The show-mode lane's patched script uses `<!-- BANNON · 2K26 ENTRANCE v2`
   (from its fetch of the web-upgrade brick file). The LIVE header is
   `<!-- BANNON · 2K26 ENTRANCE — WWE 2K26 Create-An-Entrance data + editor
   (2026-11-20, ...)` (line 78794); `ENTRANCE v2` has 0 hits live. Running
   the show-mode lane's patched script as-is would DOUBLE-APPEND ENTRANCE
   on main. This fix uses `<!-- BANNON · 2K26 ENTRANCE` (no "v2"), a
   substring of both the live header and the fetched brick first line.
   Their simulation could not catch this because its fake engine used the
   "v2" header. **Action for the VM lane: do NOT run the show-mode lane's
   `append_bricks.py` unedited; use this fixed script (or drop the "v2").**
2. **Land-all "0 hits" claim was for the wrong strings.** Its MATCHTYPES /
   CREATION_EXT headers were reported absent, but it grepped the NO-SPACE
   forms (`MATCHTYPES`, `CREATION EXT`). The SPACE forms (`MATCH TYPES`,
   `CREATION SUITE EXTENDED`) ARE present x1 each live. Its object-name
   fallback markers would also have worked; this fix uses the headers.

## 3. The fix (in `append_bricks_FIXED.py`)

- Fixed `marker()`: exact `EXACT_MARKERS` table first; fallback derives the
  stem with underscores turned into SPACES (the old code kept them).
- Unified append list, 16 bricks in dependency order: TIER0 → SDB → 5 live
  (original order) → modes x4 → CREATION → show-mode wiring →
  hidden-assets → ring N-sided → moveset creator (last: needs clips).
- Creation marker `<!-- BANNON · 2K26 CREATION —` (trailing em-dash) — does
  not match the EXT header.
- TIER0 marker `<!-- BANNON_2K26_TIER0` (the brick's as-is header, no
  rewrite needed). INTERACTION WARNING: the land-all patch rewrites the
  TIER0 first line to `<!-- BANNON · 2K26_TIER0`. Do NOT apply both — if
  hunk C is applied, change this script's TIER0 marker to
  `<!-- BANNON · 2K26_TIER0`. The guard aborts loudly on a mismatch, so a
  wrong combination stops instead of double-appending.
- Guards: (i) every marker must be a substring of its own brick file or the
  run aborts before touching either engine file; (ii) fragment-shape guard
  — a standalone document (`<!DOCTYPE` / `<html>` / `<body>` outside HTML
  comments) is NEVER appended byte-identically, it is reported as SKIP
  with the conversion owed. This is what saves the moveset-creator brick,
  which is a standalone doc. Ring brick is a fragment (starts with a
  decorative comment, marker on line 2); hidden-assets fragment passes
  because its one `<html>` mention is inside a comment.
- `--check` dry run; required bricks abort when missing; conditional
  bricks skip loudly when not landed yet.

## 4. Test results — 28/28 passed, exit 0

`python3 test_marker_fix.py` (output in `test_output.txt`):

- (a) Old marker misses 5/5 live bricks in the REAL live engine; misses
  TIER0 header too; old creation marker is a prefix of the live EXT
  header. ORIGINAL script appends 5 bricks to a live-like engine.
- (b) Fixed marker finds 5/5 live + SDB; fixed `--check` on a live-like
  engine: already-has x6 per engine, WOULD append 9 per engine (TIER0 +
  modes x4 + creation + wiring + hidden + ring); real run appends 9 per
  engine, every new marker exactly x1, live markers still x1; second run
  appends nothing (idempotent).
- (c) ORIGINAL creation script reports "already has" (skip-forever);
  FIXED script WOULD appends CREATION despite the EXT header.
- (d) Moveset creator refused as standalone (marker x0 in the engine
  after the run); fragment-shape guard passes the real wiring /
  hidden-assets / ring files and flags the real moveset file.
- (e) Wrong-marker brick aborts (rc 1) with the engine untouched.

Prior lane's harness re-run here as a cross-check:
`node test_show_mode_wiring.cjs` in `bannon-show-mode-wiring/` → **119/119 passed**.

## 5. Wiring verification

### Show/mode wiring brick — verified by EXECUTING it (vm load), not by grep

`~/workspace/bannon-show-mode-wiring/BANNON_SHOW_MODE_WIRING.html` — **42,566 B**,
1 script block, `node --check` clean. Loaded counts (exact match to the brief):

| Field | Count |
|---|---|
| shows (7 weekly) | 7 |
| brands | 17 |
| pleCalendar2k26 (PPV slots) | 29 |
| universeActions | 167 |
| matchTypes | 33 |
| winConditions / ruleSettings / envSettings / minigames | 15 / 16 / 5 / 11 |
| mygmTables | 30 |
| performanceCenterDrills | 13 |
| championshipBelts | 99 |

Show ids: nwc_monday, stickup_wednesday, jpcw_friday, shinobi_saturday,
buc_sunday, irondojo_monday, hollywood_wednesday. First line:
`<!-- BANNON · SHOW MODE WIRING — Create-A-Show / Universe / ...`

### Created-arenas/shows wiring

`~/workspace/bannon-created-arenas-shows/` — builder `build_wiring.py`
(56,519 B, `py_compile` clean); picker
`BANNON_CREATED_ARENAS_SHOWS_PICKER.html` (**25,904 B**, 1 script block,
`node --check` clean); `arenas_37_map.json` (32,748 B, valid JSON);
`creator_picker_data.json` (25,551 B, keys `arenas` + `shows`, valid JSON);
`deploy_additions.json` (3,227 B, valid JSON); `BANNON_ARENA_LIGHTING.html`
(1,982 B). Contents: 11 `.showprofile` files, 16 arena JSONs, 53 PropsSets.
Note: 11 show profiles here vs 7 Book-5 shows in the wiring brick — the
11 are the created-shows set (incl. NetFed, Proving Ground, Sandlot,
Level 99); the 7 are the wiring brick's weekly shows. Not a conflict.

### Hidden-props registry (819 props) — verified by loading the JSON

- `~/workspace/bannon-land-all/tools/hidden-assets/BANNON_HIDDEN_PROPS_REGISTRY.json`
  — **399,048 B**, `props` array length **819**, `count` field 819.
- Same-size copy: `~/workspace/bannon-wiring-hidden-assets/BANNON_HIDDEN_PROPS_REGISTRY.json`
  (399,048 B).
- Wired version: `~/workspace/bannon-registry-wired/BANNON_HIDDEN_PROPS_WIRED.json`
  — **324,282 B**, `props` length **819**.
- Hidden-assets fragment: `~/workspace/bannon-show-mode-wiring/BANNON_HIDDEN_ASSETS.html`
  — **2,214 B**, 1 script block, `node --check` clean, marker
  `<!-- BANNON · HIDDEN ASSETS`.
- Ring brick: `~/workspace/bannon-land-all/tools/rings/BANNON_RING_NSIDED.html`
  — **36,086 B**, 1 script block, `node --check` clean, marker
  `BANNON_RING_NSIDED — six-sided and eight-sided ring GLBs` (line 2).
- Moveset-creator brick: `~/workspace/bannon-land-all/tools/moveset-creator/BANNON_MOVESET_CREATOR.html`
  — **91,710 B**, 1 script block, `node --check` clean, but it is a
  STANDALONE document (`<!DOCTYPE html>` + `<html>` + `<body>`) — must be
  converted to a fragment before it can be appended. Marker (line 20):
  `BANNON_MOVESET_CREATOR — moveset-creator wiring`.

## 6. Live build status

`curl -I http://132.145.194.139/bannon/BANNON_v150.html` (2026-11-23 ~00:30 UTC):
**HTTP 200**, `Content-Length: 5614597`, `Last-Modified: Sun, 22 Nov 2026 16:49:46 GMT`,
`ETag: "6b031d2a-55ac05"`, nginx/1.24.0. Full download confirms 5,614,597 B,
sha256 `cb20104b…`. Tier 0 JSONs still 404 live
(`.../assets/data/wwe2k26-tier0/wwe2k26-tier0-teams.json` → 404, checked
2026-11-23). No phone census is claimed — `phone_play` was not run here
and cannot be run from this sandbox; that step belongs to the VM lane
after the append lands and the build redeploys.

## 7. What the VM lane still has to do (not done here)

1. Use THIS fixed script, not the show-mode lane's `append_bricks.py`
   (ENTRANCE "v2" marker — see §2.1).
2. Decide the TIER0 header question once: as-is header + this script's
   marker, OR land-all hunk C rewrite + marker `<!-- BANNON · 2K26_TIER0`.
3. Convert the moveset-creator standalone doc into an append fragment
   before it can land (script refuses it until then, by design).
4. Re-verify the RING_NSIDED marker against the merged PR #391 brick's
   first line (workspace copy verified here; the guard aborts if it differs).
5. Run the three-step append on a real checkout (`--check` first, then run,
   then grep every marker exactly x1 per engine file), run the harness
   gates, PR, sync, redeploy, fresh `phone_play` census.
