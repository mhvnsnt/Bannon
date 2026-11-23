# Bannon 2K26 choosable bricks (landed 2026-11-23)

Unified picker bricks for the 2K26 choosable-100% work: every decoded 2K26
item gets a named picker entry via a list function (`{ id, label, source }`,
Bannon-first ordering: Bannon 0, mod-community 1, 2K26-extra 2). WWE 2K26
items are kept as extra options, never deleted, never promoted above Bannon
canon. Anything not in hand returns `{ status: 'MISSING', system, what, why }`
+ a console error — never an invented value, never a silent default.

## Files

| File | What it is |
|---|---|
| `BANNON_CHOOSABLE_2K26.html` (43,619 B) | Main registry brick: all 28 systems, 1,877 picker options. |
| `BANNON_CHOOSABLE_CREATION.html` (23,093 B) | Creation suite: wrestler / arena / show / moveset / finisher / entrance / championship / MITB. |
| `BANNON_CHOOSABLE_CATALOGS.html` (19,146 B) | Catalogs: clips / models / arenas / props / images / strings / community. |
| `append_bricks_choosable.py` | Unified FIXED append script: 19 bricks, exact markers, guards, `--check`. Run from the repo root on the landing branch; appends byte-identically to `BANNON_v150.html` and `BANNON_v150.src.html`. Idempotent. |
| `choosable_manifest.json` | Embedded-count manifest (28-system table + totals). |

## Headline numbers

- **1,877 named picker options** across 28 systems (was: 452 embedded list
  entries in the show-mode wiring brick, no unified picker at all).
- **22/28 systems choosable**, 2 counts-only (cutscene engine, Highlight
  Reel), 4 refused (MyStats, Director, hide/culling, Tutorials).
- Audit scores unchanged by landing the brick files (bricks are not live
  proof): 1 at score 2 (String DBs), 16 at score 1, 11 at score 0. Only a
  live `phone_play` census after append + redeploy can move a score.

## Status: files landed, NOT yet appended or live

These bricks are **not** in the engine yet. The append run is a follow-up
step (VM/git-authed lane): run `append_bricks_choosable.py --check`, then
the real run, then grep every marker exactly x1 per engine file, then the
harness gates, PR, sync web-upgrade → main, redeploy, fresh `phone_play`
census. The script's required bricks are the 5 live bricks + TIER0 +
the 3 choosable bricks; the show-mode wiring / hidden-assets / ring
bricks are optional (SKIP if not landed yet) and the moveset-creator
brick is refused as a standalone document until its `<script>` body is
extracted into a fragment.

## Marker bugs fixed (in the append script, before any new brick)

1. Underscore markers match nothing (old script built markers from
   filenames; bricks use spaces). Fixed: exact-marker table + guard.
2. Creation prefix collision (old `CREATION` marker is a prefix of the
   already-appended `CREATION SUITE EXTENDED` header). Fixed: trailing
   em-dash marker `<!-- BANNON · 2K26 CREATION —`.
3. ENTRANCE "v2" would double-append (live header has no "v2"). Fixed:
   bare `<!-- BANNON · 2K26 ENTRANCE`.

## What is NOT in this landing

- No engine append, no redeploy, no `phone_play` census (follow-up lane).
- No binaries: the connector path is text-only. No binary files were
  part of this batch.
- Generator (`build_choosable_bricks.py`), fixtures, and harness
  (`test_choosable_bricks.cjs`, 141/141 passed) stay in the workspace
  lane directory `~/workspace/bannon-2k26-choosable-bricks/`; fixtures
  duplicate repo JSONs already under `assets/`.
- Patched deploy-tree / APK-bundler copies (`build_deploy_tree.py`,
  `bundle_apk_assets.cjs`) were NOT landed: they are full patched copies
  of repo files whose repo paths were not verified from this lane — the
  VM lane must diff/apply them, not blind-overwrite via the connector.
- Hidden-assets glbDir conflict (`assets/props/2k26` vs
  `assets/reference/wwe2k26/glb/props`) still flagged, not resolved.
- Entrance JSON (`wwe2k26-tier0-entrance-assignments.json`, 631 sets) is
  validated by `loadEntrance()` at runtime only; verify blob SHA
  `738199d8…` at landing time.

## Provenance

- Source lane: `~/workspace/bannon-2k26-choosable-bricks/` (generator
  `build_choosable_bricks.py`, manifest `choosable_manifest.json`,
  harness `test_choosable_bricks.cjs`, captured output `TEST_RESULTS.md`).
- Inventory: `~/workspace/bannon-2k26-choosable-inventory.md`;
  wiring record: `~/workspace/bannon-2k26-choosable-wiring.md`;
  landing note: `~/workspace/bannon-2k26-choosable-landing.md`.
- No Tier 0 / Sdb decode was re-run (both verified DONE: Tier 0
  2026-11-20, Sdb 714,104 strings 2026-11-21, PR #227).
