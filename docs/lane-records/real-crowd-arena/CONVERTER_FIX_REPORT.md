# CONVERTER FIX — section-aware `_parse_lods` (crowd .mcd files)

**For:** the render-fix lane / canonical converter (Mars's permanent-fix rule:
the fix must land in the repo + the verification gate, not live in a workdir).
**From:** the real-crowd-arena lane, 2026-11-21 ~00:30 EST.
**Fixed copy:** `~/workspace/bannon-real-crowd-arena/tools/mcd.py` +
`tools/mcd2glb.py` (copied from `~/workspace/bannon-2k26-models/tools/`,
V-flip fix already present there).

## The bug

`_parse_lods` in `mcd.py` assumed the LODs chunk is FLAT: it read model 0's
index block and assumed a 26-byte footer + ENDM within 64 bytes. That holds
for CHARACTER .mcd files (verified: Chad Gable baseModel — 7 models, all in
section 0, 26-byte footer, ENDM at +26).

**Crowd .mcd files have a SECTIONED LODs chunk:** u32 lod_count, then per-LOD
sections (u32 model_count + model blocks), with a ~10 KB footer after the
indices (not 26 B). The old parser only recovered model 0's indices; the
other 11 models (incl. the HEAD) were exported NON-INDEXED — and the head's
953 verts are not divisible by 3, so the head rendered as triangle soup
(shattered face + long spikes).

## Proof (C_00.mcd, the 2K26 crowd child)

- 12 ENDM markers at chunk-relative offsets
  [19336, 38536, 50212, 58800, 65776, 69824, 73604, 75320, 76980, 77812,
  78872, 79368] — one per model (6 LOD levels × body+head).
- Section-aware parse recovers ALL 12 models' index counts:
  4572 / 4665 / 2694 / 2046 / 1554 / 924 / 834 / 396 / 318 / 180 / 192 / 102.
- Every model's max index < its vertex count. Final offset = chunk end
  exactly (79,368). Raw geometry was verified clean independently (mesh 0
  max edge 0.35 m, 0 long edges; skinning bind-pose identity, 0/953 head
  verts move >1 cm) — the indices were the ONLY defect.
- Footer contents unknown (~9–10 B/vert, scales with LOD) — skipped via
  ENDM search, not parsed. Harmless for conversion.

## The fix (in my copy of tools/mcd.py)

`_parse_lods` rewritten: section-aware header peek with validation (model
index must match, index count divisible by 3 and in range) + wide ENDM
search over the rest of the chunk (no 64-byte assumption).

## Verification

- C_00: all 12 models now have indices. `converted/C_00_fixed.glb`
  (181,688 B) renders CLEAN — `renders/C_00_fixed_front.png`: full head
  with face, no spikes, no shattering. (Untextured — the .dds textures
  are still in the sparse CAK holes.)
- Regression — Chad Gable baseModel: all 7 models produce the SAME index
  counts as before the fix (1752 / 23694 / 1839 / 69498 / 3312 / 1752 /
  24942). Character files are unaffected.
- LOD0-only filter also verified: `converted/C_00_LOD0.glb` (172,192 B,
  C0_* models only) renders a clean body.

## What the canonical converter needs

1. Port the section-aware `_parse_lods` into EVERY copy of mcd.py (4 copies
   per the V-flip rollout) + land it in the repo.
2. Verification gate addition: **every converted model must have indices
   on every mesh, and (verts % 3 == 0) OR indexed** — a non-indexed mesh
   with verts not divisible by 3 is ALWAYS triangle soup and must fail
   the gate, never reach a render or a PR. (This is exactly the defect
   class Mars's ~19:15 rule targets: nothing presented broken.)
3. Note for the gate: crowd .mcd files carry 6 LOD levels (C0/L0–L4) —
   the converter should keep LOD0 for near use and preserve the lower
   LODs (or a LOD0-only flag, as in my C_00_LOD0.glb) rather than merging
   all LODs into one mesh.
