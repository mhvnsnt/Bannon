# Hidden 25 — VPW2 renders + extraction

The "hidden 25" are 25 wrestlers hidden in the AKI games' data — the
multi-source index (docs + JSONs) landed in PR #111; this directory holds
the visual side: renders, match stills, and the extracted VPW2 models,
textures, and tools they were built from.

## What's here

- [renders/](renders/) — 21 model PNGs + 3 grids of the hidden 25
  (from `showcase/hidden-25-models/`).
- [stills/](stills/) — 4 VPW2/KoC2 match stills.
- `hidden-25-grid.jpg`, `dream-fourway.jpg` — the overview grid + dream match.
- `manifest.json` — the hidden-25 manifest (sources, attires, notes).
- [../assembled/](../assembled/) — assembled VPW2 models.
- [../models/](../models/) — extracted VPW2 model data
  (`.obj` + `.vc` + `.mtl`, `manifest.json`).
- [../textures/](../textures/) — extracted VPW2 textures.
- [../revenge/](../revenge/) + [../vpw64/](../vpw64/) — WWF Attitude /
  Revenge and VPW64 extractions (same layout as the VPW2 set).

## Mapping docs

- [MAPPING.md](../../../docs/jp-sourcing/vpw2-hidden25/MAPPING.md) — VPW2 mapping.
- [MAPPING_REVENGE.md](../../../docs/jp-sourcing/vpw2-hidden25/MAPPING_REVENGE.md) — Revenge mapping.
- [MAPPING_VPW64.md](../../../docs/jp-sourcing/vpw2-hidden25/MAPPING_VPW64.md) — VPW64 mapping.
- The multi-source index JSONs are in PR #111.

## Coverage note

Only **7 of the 25** are in VPW2 itself. VPW64 has 18, Revenge has
Raven + Giant, and 4 have no AKI home at all — see `manifest.json`
and the MAPPING docs for the per-wrestler breakdown.

## Not here

- The 25 third-party web photos of the real wrestlers (`photos/`) are
  NOT in the repo — Mars decides whether they belong here; the source
  URLs are recorded in `manifest.json`.
- ROMs / ISOs / zips are never in git — the VPW2 ROM and archives stay local.
- Extraction tools live in `tools/vpw2/`.
