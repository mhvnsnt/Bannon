# Full Pull — staging-lane audit trail (2026-11-19)

The wrestling full-pull pulled moves, models, arenas, and systems data
from WrestleMania XIX, WWE 2K19, Def Jam, Urban Reign, and a wrestling
FBX set into Bannon. **The payloads themselves already landed** — see
`../FULL-PULL-SUMMARY.md` for what wired where, and the locations below.
This directory holds the **staging lanes' own audit trail**: the
inventories and wiring specs the wiring lane worked from, plus two
reference files that never landed anywhere else.

## What landed in Bannon (already in the repo)

| Payload | Where it lives |
|---|---|
| 31 new moves (library 144 → 175) + 6 two-performer FBX moves → 12 clips | `assets/moves/`, `assets/moves/clips/WRESTLING_*.json`, `tools/moves/fbx_wrestling_to_bannon.py` |
| XIX 70-bone skeleton + YCG groups | `src/data/wmxix-skeleton-70.ts`, `assets/data/wmxix-skeleton-70.json`, `assets/data/wmxix-ycg-groups.json` |
| XIX moves / animations / arenas / CAW reference | `assets/moves/wmxix-*.json`, `assets/stages/wmxix/`, `assets/creation/wmxix-caw-*`, `docs/WMXIX-*.md` |
| Urban Reign + Def Jam reference | `assets/moves/urban-reign*/`, `assets/moves/def-jam*/`, `docs/GRAPPLING-SYSTEM.md` |
| WWE 2K19 reference (blocked on tooling) | `assets/reference/wwe2k19/`, `assets/reference/other-games/` |
| Steam download runbook | `docs/STEAM-DOWNLOAD-RUNBOOK.md` |
| Summary + decisions D1–D10 + blockers | `docs/FULL-PULL-SUMMARY.md` |

## Files in this directory (the audit trail)

| File | What it is |
|---|---|
| `INVENTORY-XIX.md` | XIX lane inventory: what exists where, counts, sizes (western-heart `teardown/wmxix/` + `teardown/wwe-wrestlemania-xix/` + `wwe-wrestler-models/wmxix/`) |
| `WIRING-SPEC-XIX.md` | XIX wiring spec: where each payload goes in Bannon, what wires cleanly vs needs a decision |
| `INVENTORY-OTHER-GAMES.md` | Other-games inventory: 2K19 (1,678 files, 719 MB in western-heart), Def Jam, Urban Reign, FBX moves, GRE indexes |
| `WIRING-SPEC-OTHER-GAMES.md` | Other-games wiring spec: Bannon target map + per-payload wiring plan |
| `SKELETON-NOTES-XIX.md` | Source notes behind `docs/WMXIX-SKELETON.md` (the repo doc is the adapted/expanded version) |
| `WRESTLER-EXTRACTION-MANIFEST-XIX.txt` | Per-slot wrestler extraction record (111 slots, 126 OBJs, batches/verts/tris); only Triple H (slot 000) has a confirmed identity |

## Notes

- The staged payload copies (XIX arenas/textures, 2K19 character dirs,
  FBX files, motion banks) stay local — they duplicate content already
  in Bannon or western-heart. Nothing in this directory duplicates repo
  content; it is the paperwork, not the payload.
- The 2K19 reference set (719 MB) lives in western-heart
  (`teardown/wwe2k19/`, PRs #1480/#1481/#1483) and as a staged subset in
  `assets/reference/wwe2k19/` here. It is too big to move around
  casually; the PAC unpack toolchain (`tools/wwe/pac_unpack.py`) is
  still missing from every repo — see `FULL-PULL-SUMMARY.md` blockers.
