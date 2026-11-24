# Bannon 2K26 choosable bricks — workspace drafts (2026-11-23)

Prepared-for-VM lane. **Nothing here is merged or live.** A VM/git-authed
lane copies the bricks into `tools/bricks-2k26/`, runs
`append_bricks_choosable.py --check`, then the real run, then the harness
gates, PR, sync, redeploy, fresh `phone_play` census.

## What this directory is

| File | What it is |
|---|---|
| `BANNON_CHOOSABLE_2K26.html` (43,619 B) | Main registry brick: all 28 systems, 1,877 picker options. |
| `BANNON_CHOOSABLE_CREATION.html` (23,093 B) | Creation suite: wrestler / arena / show / moveset / finisher / entrance / championship / MITB. |
| `BANNON_CHOOSABLE_CATALOGS.html` (19,146 B) | Catalogs: clips / models / arenas / props / images / strings / community. |
| `BANNON_MOVESET_CREATOR.html` (128,957 B) | Moveset-creator fragment (19th brick, converted 2026-11-23 from the standalone doc): 35 moves, 27 decoded, 137 clips, finisher starts empty, undecoded assignment refuses. Engine-safe tail only — standalone-page UI wiring removed (it throws in the engine). |
| `build_choosable_bricks.py` | Generator. Every embedded value comes from `./fixtures/` or the show-mode brick's Bannon shows/brands blocks. Re-run it to rebuild the bricks; never hand-edit an embedded count. |
| `choosable_manifest.json` | Embedded-count manifest (28-system table + totals). |
| `append_bricks_choosable.py` | Unified FIXED append script: 19 bricks, exact markers, guards, `--check`. |
| `append_bricks_FIXED_base.py` | The marker-fix lane's fixed script this one extends (reference). |
| `build_deploy_tree.py` | Patched deploy-tree builder (WHOLE_DIRS + 3 choosable dirs). |
| `bundle_apk_assets.cjs` | Patched APK bundler (same dirs, parity). |
| `fixtures/` | Self-contained test data: 8 Tier 0 / registry JSONs, `creator_picker_data.json`, 819-prop registry, `MOVESET_CREATOR_MOVES.json`. Copies of repo-verified files; no decodes re-run. |
| `test_choosable_bricks.cjs` | Headless harness — **147/147 passed** (was 141/141; +6 for the moveset fragment: node --check, fragment shape, marker, vm-load x3). |
| `TEST_RESULTS.md` | Captured harness output. |
| `README.md` | This index. |

## The rule (refuse, never invent)

Every picker entry is Bannon-first (source rank Bannon 0, mod-community 1,
2K26-extra 2). WWE 2K26 names are kept as extra options
(`source: '2K26'`), never deleted, never promoted above Bannon canon. Any
2K26 value not in hand returns `{ status: 'MISSING', system, what, why }`
+ a console error — never an invented value, never a silent default.

## The marker bugs — fixed FIRST, before any new brick

Adopted verbatim from the marker-fix lane
(`../bannon-append-marker-fix/`, 28/28):

1. **Underscore markers match nothing.** `append_bricks.py` built markers
   from filenames (`<!-- BANNON · 2K26_MODES`) but the bricks' real headers
   use spaces (`<!-- BANNON · 2K26 MODES`). The old script would
   double-append all five live bricks. This script uses an exact-marker
   table + a guard that aborts if a marker is not inside its own brick file.
2. **Creation prefix collision.** The old marker
   `<!-- BANNON · 2K26 CREATION` is a prefix of the already-appended
   `CREATION SUITE EXTENDED` header, so the CREATION brick would be skipped
   forever. Fixed with the trailing em-dash marker
   `<!-- BANNON · 2K26 CREATION —`.
3. **ENTRANCE "v2" would double-append.** The earlier patched script used
   `<!-- BANNON · 2K26 ENTRANCE v2`; the LIVE header has no "v2" (0 hits
   live). This script uses the bare `<!-- BANNON · 2K26 ENTRANCE`, a
   substring of both the live header and the repo brick file. All three
   failure modes are re-proven by `test_choosable_bricks.cjs` §4.

## Headline numbers

- **1,877 named picker options** across 28 systems (was: 452 embedded list
  entries in the show-mode wiring brick, no unified picker at all).
- **22/28 systems choosable**, 2 counts-only (cutscene engine, Highlight
  Reel), 4 refused (MyStats, Director, hide/culling, Tutorials).
- Audit scores unchanged by this lane (bricks are workspace drafts, not
  live proof): 1 at score 2 (String DBs), 16 at score 1, 11 at score 0.

## Deploy lists

Both lists carry the 13 show-mode dirs plus 3 new choosable dirs
(`assets/moves/2k26`, `assets/images`, `assets/portraits`) — verified in
parity by the harness (§5). The choosable bricks fetch those dirs by name
at runtime; the literal-path scan cannot see them.

## Run the tests

```bash
python3 build_choosable_bricks.py   # rebuild bricks from fixtures
node test_choosable_bricks.cjs      # 141 checks
```

## What is NOT in this delivery (stated plainly)

- No repo writes, no branches, no PRs, no merges — nothing here is live.
- The moveset-creator brick is CONVERTED (2026-11-23, unblock lane):
  `BANNON_MOVESET_CREATOR.html` in this dir is an append fragment, and the
  append simulation now appends it (marker x1, idempotent). The standalone
  document (`bannon-land-all/tools/moveset-creator/BANNON_MOVESET_CREATOR.html`)
  is untouched and still refused wherever it is used as a brick — its script
  tail throws in the engine (`document.getElementById('packFilter').onchange`
  on null). The fragment keeps the script body verbatim up to `exportMoveset`
  and replaces the UI tail with a data-only fetch refresh + the
  `window.BANNON_MOVESET_CREATOR` export.
- The hidden-assets glbDir conflict (`assets/props/2k26` vs
  `assets/reference/wwe2k26/glb/props`) is still flagged, not resolved —
  both dirs stay in both deploy lists.
- The entrance JSON (`wwe2k26-tier0-entrance-assignments.json`, 631 sets)
  is NOT in workspace fixtures; `loadEntrance()` validates it at runtime
  only, and the harness tests it against a synthetic object built to the
  repo-verified counts (labelled as such in the test).
- No `phone_play` census — that needs the real checkout + hosted build
  (VM run sheet).
