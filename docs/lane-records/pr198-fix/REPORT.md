# PR #198 defaults-rows fix — lane report (2026-11-21)

**Gap (confirmed by own inspection, both branches):** PR #198's 19 render-fixed
models had NO `CHAR_MODEL_DEFAULTS` rows, so the engine's in-ring default
lookup (`charModelFor`: CHAR_MODEL → CHAR_MODEL_DEFAULTS → procedural)
returned null for them — picker-only, procedural stayed the default. Root
cause: the old `gen_model_wiring.py` SKIPPED section updates when the
generated marker was present; only the `BANNON_MODEL_SOURCES` brick refreshed.

## Commits pushed (both verified live, blob SHAs match local files)

### 1. PR #198's branch — `muse/joemashups-2k26` @ `5a4c89fe0c22a5165d8f5b82874fa4eab572d6d0`
Parent `945cd423`. PR #198 open + mergeable, 3 commits. 3 files:
- `BANNON_v150.html` — sha `f9c60e07…`, 4,351,509 B
- `BANNON_v150.src.html` — sha `b8b2a9f3…`, 4,184,922 B
- `tools/models/gen_model_wiring.py` — sha `dfe20d5b…`, 22,699 B

Changes (both HTMLs, from this branch's own `model_sources.json`, 53 chars,
unchanged): defaults 24→43 (+19, 0 lost), library 76→106 (+30 2k26 models,
0 lost; the 31st GLB is Cena's towel prop, not a model entry), alts 23→30
(+7). Brick byte-identical. Everything outside the generated sections
byte-identical. Engine lookup resolves to the JSON `default_model` GLB for
all 19. JS blocks parse; generator idempotent (2nd run byte-identical).

Generator shipped: the wave-2 refreshing version, with NEW_CANON = base 3 +
the 9 JOEMASHUPS canon chars (9 candidates + PAC get rows automatically),
plus the mid-file brick blank-line fix (below).

### 2. Integration branch — `muse/claude-pickup-integration` @ `d47ebc26a91cf2c0716142fdde148183a02e8437`
Parent `8d5526c8` (branch had not moved). Direct follow-up commit, NO re-merge.
3 files:
- `BANNON_v150.html` — sha `3bc1aabb…`, 5,431,168 B
- `BANNON_v150.src.html` — sha `cb9d6be4…`, 5,429,321 B
- `tools/models/gen_model_wiring.py` — sha `5f073ee4…`, 25,888 B

Changes (both HTMLs, from this branch's own `model_sources.json`, 66 chars,
unchanged): defaults 64→83 (+19, 0 lost), library 164→196 (+32, 0 lost),
alts 26→33 (+7). Brick byte-identical. Remainder identical except the
brick-boundary blank lines normalizing 3→1 (see below). Engine lookup
resolves for all 19 + wave-2's 3 + Grave. JS blocks parse; idempotent.

Generator: this branch's OWN merged generator (wave-2 refreshing + Theory 1c
+ coverage 1d + GRAVE) — NOT replaced wholesale. Minimal edits only:
NEW_CANON += 9 Joe canon keys; brick blank-line fix.

## Bonus findings (fixed in passing, all from the current JSON — nothing invented)

1. **BANNON + VIPER library rows missing on the integration branch:**
   `BANNON · Muscular skinned` and `VIPER · Rigged` are in the JSON (rigged)
   but were absent from MODEL_LIBRARY after the merges. The regeneration
   restored them (+2 of the +32 library rows).
2. **Mid-file brick blank-line accumulation (generator bug):** the wave-2
   `apply_brick` swallowed blank lines only when the brick is last before
   `</html>`; on web-upgrade the brick is followed by the FRONTEND brick, so
   each re-run added one blank line (integration branch had accumulated 3).
   Fixed: mid-file bricks now keep exactly one blank line; a re-run with
   unchanged JSON is a byte-level no-op. Fix is in both committed generators.

## Verification performed (both branches)

- Set-comparison of every generated section before/after: zero content
  changes to any existing row (the raw diff's 45 removed/101 added lines are
  reordering — the regenerated sections follow the current JSON order).
- Engine-lookup simulation: every added defaults row's URL == the JSON
  `default_model`.
- JS parse of all three blocks (defaults/library/alts) in both files, via node.
- Idempotency: second generator run byte-identical on both branches.
- Gitleaks on all pushed files: 52 pre-existing `generic-api-key` findings in
  the engine HTMLs (identical set in the originals), **0 new findings**;
  generator files 0 findings.
- `verify_gate.py` is a GLB conversion gate (A1–A4/B1–B2 on models); no GLBs
  changed in this lane, so it has nothing to check here — the section-diff +
  parse + lookup checks above are the applicable verification for a
  wiring-only fix.

## Follow-up notes for the parent

- **MERGE NOTE (#198 + #215):** #198's NEW_CANON lacks wave-2's SCOTT_HALL /
  BOOGEYMAN / RICOCHET (they don't exist in #198's JSON); #215's lacks the 9
  Joe canon keys. When the two branches merge, NEW_CANON must be the UNION,
  then re-run the generator. Documented in both commit messages and in the
  generator comments. The integration branch already carries the union
  (16 NEW_CANON entries).
- No other branch touched. No merges. No GLBs re-converted.
- Workdir: `~/workspace/bannon-pr198-fix/` (ref198/, run198/, push198/,
  refint/, runint/, pushint/, wave2/, fetch_branch_files.py, *.tsv,
  commit*.txt, blob-state + state files).
