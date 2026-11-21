# Converter fix — sectioned LODs (crowd `.mcd` files)

**Date:** 2026-11-21. **Branch:** `muse/converter-section-lods` (vs
`muse/web-upgrade`). **Origin:** the real-crowd-arena lane's
`CONVERTER_FIX_REPORT.md` (2026-11-21) — the fix described there was
LOST (its copy of `mcd.py` was overwritten with the old version before
it landed anywhere), so this PR re-implements it from the report's
specification and proves it against the report's numbers.

## The bug

`_parse_lods` in `mcd.py` assumed the LODs chunk is FLAT: it read one
model count, then walked model blocks assuming a 26-byte footer and an
ENDM marker within 64 bytes of the index data. That holds for CHARACTER
`.mcd` files (verified: Chad Gable baseModel — 7 models, one section,
26-byte footers).

Crowd `.mcd` files have a SECTIONED LODs chunk: `u32 lod_count`, then
one section per LOD level, each headed by a `u32 model_count` and
followed by that many model blocks — with footers up to ~10 KB after
the indices (not 26 bytes). The old parser only recovered model 0's
indices; the other 11 models (including the HEAD) were exported
NON-INDEXED. A non-indexed mesh whose vertex count is not divisible by
3 renders as triangle soup by construction — the C_00 head (953 verts,
953 % 3 = 2) rendered as a shattered face with long spikes.

## The fix

`_parse_lods` rewritten (section-aware, per the report's spec):

- Walks sections until every model has indices — driven by MODELS
  REMAINING, not by `lod_count` (character files report `lod_count=4`
  yet store all models in one section).
- Every model header validated: model index must match its position,
  index count divisible by 3 and in range. A mis-parse fails loudly
  with `lod_error` instead of silently emitting soup.
- ENDM search widened to the rest of the chunk (no 64-byte assumption).
- The u32-wide-index logic (meshes > 65,535 verts) is preserved.
- `mcd2glb.py` gains `--lod0` (keeps LOD0 / `C0_*` models only, per
  file — crowd files carry 6 overlapping LOD levels) and prints a
  WARNING for any model carrying `lod_error`.

## Proof

**C_00 crowd body** (`Audience/Child_00/C_00.mcd`, 12 models) — all 12
index counts match the report exactly:

| model | indices | | model | indices |
|-------|---------|-|-------|---------|
| C0_C_00_b0 | 4572 | | L2_C_00_b0 | 834 |
| C0_C_00_h0 | 4665 | | L2_C_00_h0 | 396 |
| L0_C_00_b0 | 2694 | | L3_C_00_b0 | 318 |
| L0_C_00_h0 | 2046 | | L3_C_00_h0 | 180 |
| L1_C_00_b0 | 1554 | | L4_C_00_b0 | 192 |
| L1_C_00_h0 | 924 | | L4_C_00_h0 | 102 |

Every model's max index < its vertex count. Final offset = chunk end
exactly (79,368). The `--lod0` output is BYTE-IDENTICAL to the
crowd-arena lane's `C_00_fixed.glb` (sha256
`cc37bc518aaed052fabf730d0ba39679047972453b6d08ca8e48c9fce1ae3baa`) —
the re-implementation reproduces the lost fix exactly.

**Chad Gable regression** (character files unaffected): baseModel alone
and baseModel + Attire both convert BYTE-IDENTICAL to the pre-fix
converter (full: sha256
`2031886bbd8645a4e8eda15bf36fe22debac9fd40a755b573423657953ea3eb8`;
base-only: `8143fdaa66d2d6e70f0162d7ec5209e773cbbdd10ff8312c87ee7c72703f48bf`).
All 7 index counts identical: 1752 / 23694 / 1839 / 69498 / 3312 / 1752
/ 24942.

## The gate (A0)

`verify_gate.py` gains check **A0 — indices**: every mesh must be
indexed; a non-indexed mesh with verts not divisible by 3 is triangle
soup by construction and always fails. Proven both ways:

- **Negative control:** the pre-fix `C_00.glb` FAILS A0 on 11 of 12
  meshes (10 triangle soup + 1 dropped index block).
- **Positive control:** the fixed C_00 conversion passes 12/12; the
  lane's `C_00_fixed.glb` passes; Gable passes 19/19.
- **Regression:** all 31 render-fixed GLBs still pass A0 (31/31).

Fixtures: `tools/mcd2glb/tests/` — `C_00_prefixed.glb` (the broken
output, must FAIL A0) and `C_00_fixed.glb` (the fixed output, must
PASS A0).

## Copies synced

All copies of `mcd.py` / `mcd2glb.py` / `verify_gate.py` /
`PIPELINE_GATE.md` are byte-identical after this fix (same sha256 in
every location). The canonical source is `tools/mcd2glb/` in this repo.

## Overlap note

`tools/mcd2glb/` and `docs/PIPELINE_GATE.md` do not exist on
`muse/web-upgrade` yet — they live only on PR #198's branch
(`muse/joemashups-2k26`, unmerged). This PR ADDS those paths with the
fixed versions. Whoever merges second needs a rebase; the rebase must
keep THIS PR's converter + gate files (they contain the section-aware
fix and the A0 check) and PR #198's GLBs/renders/docs.
