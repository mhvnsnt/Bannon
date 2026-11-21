# Def Jam: Fight for NY — Pull Plan

Owner directive 2026-10-13. Most popular Def Jam game. Key value: PROOF that wrestling/grappling animations work inside a 3D fighter engine.

## Source (Archive.org)

| Version | Archive.org ID | File | Size |
|---------|---------------|------|------|
| PS2 USA (preferred) | `slus-210.04.-def-jam-fight-for-ny` | `SLUS_210.04.Def Jam - Fight for NY.iso` | 4.47 GB |
| USA (alt) | `def-jam-fight-for-ny-usa` | `Def Jam - Fight for NY (USA).zip` | 2.27 GB |
| USA (alt) | `def-jam-fight-for-ny_202405` | `Def Jam Fight for NY.pkg` | 2.89 GB |

Direct download: `https://archive.org/download/slus-210.04.-def-jam-fight-for-ny/SLUS_210.04.Def%20Jam%20-%20Fight%20for%20NY.iso`

## Pipeline

1. **Download** PS2 ISO (4.47 GB) — needs disk space or chunked download
2. **Upload to TeraBox** `/western-heart/def-jam-fight-for-ny/` (Premium: 128GB single-file limit)
3. **Teardown** — extract:
   - Fighter models (hip-hop artists as fighters — unique roster)
   - Stage/venue models (underground fight clubs)
   - Audio (Def Jam soundtrack, voice lines)
   - **Animation system** — PRIORITY: how wrestling/grappling anims work in AKI's 3D fighter engine
   - Moveset data
4. **Models → wrestling-game repo** (`wrestlers/def-jam-ffny/`)
5. **Animation findings → western-heart** (mechanics stay federated per separation doc)

## Why this game matters

Def Jam: Fight for NY (EA/AKI, 2004) took the WWF No Mercy wrestling engine and put it in a hip-hop street-fighting context. It proves the owner's thesis: wrestling animations work in a Tekken-style 3D fighter. The animation blending between strikes and grapples is the key study target.

## Status

- [x] Source identified (2026-10-13)
- [ ] ISO downloaded
- [ ] Uploaded to TeraBox
- [ ] Teardown started
- [ ] Models in wrestling-game repo
- [ ] Animation findings in western-heart
