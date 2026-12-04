# Re-convert waves 3a/3b/3c/3f/3g/3h (44 GLBs) with the fixed converter

Follow-up to #330 (bone-twist fix). Audited all 76 wave GLBs with the A9
(upright) + A10 (no `vector` weight) gates first — the presumption that all
pre-#264 conversions were inverted was wrong in both directions.

## Audit (full table in `docs/2k-skinning/RECONVERT_WAVES_AUDIT.md`)

| wave | total | PASS (left alone) | re-converted | strip-only |
|------|-------|-------------------|--------------|------------|
| 3a | 14 | 7 (Sting ×7, Toxin re-rig) | 7 | 0 |
| 3b | 18 | 4 (osprey ×4) | 14 | 0 |
| 3c | 6 | 1 (AJ Styles) | 4 | 1 (Flair-Clash) |
| 3f | 28 | 13 (edge defaults + camo) | 4 | 11 (edge coats) |
| 3g | 3 | 0 | 3 | 0 |
| 3h | 7 | 7 (Locomotive #302 re-rigs) | 0 | 0 |
| **total** | **76** | **32** | **32** | **12** |

## What this PR lands

- **32 re-converted GLBs** from original sources with the fixed converter
  (ZYX Euler + vector-strip + BLENDINDICES R16/R32 fallback), re-textured,
  full A0–A10 gate **32/32 PASS**.
- **12 strip repairs** (Flair-Clash + 11 edge coats), A9+A10 pass.
- **5 wave index JSONs** with updated byte counts (3a/3b/3c = RAW, 3f/3g =
  TEXTURED convention, verified per file).
- **New `tools/mcd2glb/strip_vector_weights_8inf.py`** — the repo strip tool
  fails on 8-influence GLBs (edge coats); this one handles JOINTS_0+1 and
  uint16 accessors.
- **`docs/2k-skinning/RECONVERT_WAVES_AUDIT.md`** — audit + results.

## Latent defects fixed beyond the bone twist

- `bret_hart_wrestlemania_12_96`: tree GLB was **0/20 meshes skinned** (a
  statue). Now 20/20.
- `cactus_jack_default`: tree GLB was **9/16 skinned** (hair, tights, tops,
  shoes, wrists frozen at bind). Now 16/16.

## Pre-existing defects found (NOT introduced, NOT fixed here)

- Edge coats explode under the 2K26 idle clip — tree version renders
  identically exploded; clean at bind. Needs a re-rig (Locomotive-style),
  not a strip.
- `titus_oneil_suit`: left toes poke through the shoe under pose — source
  skin defect (shoes 88% H_Foot/H_Toe-weighted, body J-weighted). Unique
  to this GLB among the 32. Fine at bind.

## Verification

- Idle renders (real 2K26 frame, Entrance 8407 f=1355), 14-sample batch:
  14/14 rendered, 14/14 fronts eye-checked — straight spines, no tilt,
  boots intact except the two noted pre-existing defects.
- jboy-gate A2/A3 "failures" on chyna/muta/goldberg are gate artifacts
  (proven: original landed GLBs fail identically; main gate passes all
  three with diffs ≤ 2.0).
- No HTML / model_sources / roster-meta changes (paths, heights, labels
  unchanged).
