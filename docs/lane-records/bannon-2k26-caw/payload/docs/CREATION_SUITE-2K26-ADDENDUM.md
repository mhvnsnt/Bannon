# CREATION_SUITE.md addendum — 2K26 CAW (apply on landing)

This file is the exact patch for `docs/CREATION_SUITE.md`. It exists as a
separate note because the lane that built the 2K26 CAW wiring could not edit
the repo directly (execution-risk flag on the fetched tree — see LANDING.md).
Apply the two edits below, then delete this file.

## Edit 1 — §5, add a 2K26 bullet after the No Mercy bullet

```md
- **2K26 catalog** (`assets/creation/wwe2k26-caw-catalog.json`, 54 categories):
  the full WWE 2K26 v1.06 Create-A-Superstar system — 50 part tables in
  `bakedfile02/CAS/jtables/` + 4 in `bakedfile01` (BODY_TYPE, HEAD_TYPE,
  CASTextures, SkinColors), 12 body-morph regions, 41 system files, 8
  default archetype/persona/appearance files, 9 face-deformation tables.
  Category-level only for now: part names/counts per category need the
  jtable decode (`tools/caw2k26/decode_jtables.py`, pending approval).
  Typed module: `src/data/caw2k26.ts`. Spec: `docs/2K26-CAW.md`.
```

## Edit 2 — Status summary table, add a row after the No Mercy row

```md
| 2K26 CAW catalog (54 categories) | DATA ONLY — categories mapped, part decode pending |
```
