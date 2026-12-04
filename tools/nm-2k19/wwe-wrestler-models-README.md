# WWE Wrestler Models

Wrestler 3D models reverse-engineered from two classic wrestling games, extracted as part of the [Western Heart](https://github.com/mhvnsnt/western-heart) chimera build.

## Contents

| Source | Models | Format | Location |
|--------|--------|--------|----------|
| WWE WrestleMania XIX (GameCube, 2003) | 126 wrestler OBJs | Wavefront OBJ | `wmxix/wrestlers/` |
| WWF No Mercy (N64, 2000) | 2,700 meshes | Wavefront OBJ (+ vertex colors) | `no-mercy/models/` |

### WrestleMania XIX (`wmxix/wrestlers/`)

126 wrestler models from all 111 character slots on the disc (78 populated slots, some with variants). Directories `000`–`077` map to the game's wrestler slot IDs.

- **Format:** Wavefront OBJ, extracted from YOBJ containers
- **YOBJ format:** version `0x00040001`, vertex positions as quantized s16 triplets (divide by 64 for world units)
- **Triangle connectivity:** implicit triangle strips, no index buffers
- **Skeleton:** 70-bone skeleton decoded separately (see Western Heart teardown)
- Full extraction notes in `wmxix/EXTRACTION-MANIFEST.txt`
- Extraction script: `tools/wmxix/extract_wrestlers.py`

### WWF No Mercy (`no-mercy/models/`)

2,700 wrestler-related meshes from the AKI engine's FileTable:

- `unlabeled/` — 2,431 wrestler attire meshes (belts, gear, clothing pieces)
- `body_parts/` — 220 CAW body parts (Create-A-Wrestler components)
- `face/` — 48 face/hair meshes
- `attire_parts/` — 1 attire mesh
- **Vertex colors:** `.vc` sidecar files carry per-vertex color data
- **Labels:** `manifest.json` maps each mesh to its file ID and human-readable label
- **Format:** AKI engine models, decoded via VPWStudio-derived parsers + Asmik LZSS decompression

## Extraction Tools

- `tools/wmxix/` — YOBJ wrestler extraction (Yukes format decoders, GCN filesystem tools)
- `tools/no-mercy/` — AKI engine extraction (LZSS, FileTable parsing, model/texture/animation extractors)

## Credits

All models are reverse-engineered from:
- **WWF No Mercy** (Nintendo 64, 2000) — developed by AKI Corporation, published by THQ
- **WWE WrestleMania XIX** (Nintendo GameCube, 2003) — developed by Yuke's, published by THQ

These models are study/teardown material for the Western Heart game project. They remain the property of their respective copyright holders.

## Related

- [western-heart](https://github.com/mhvnsnt/western-heart) — the full chimera build (teardown docs, arenas, animations, all six source games)
- Full teardown documentation: `western-heart/teardown/wmxix/` and `western-heart/teardown/wwf-no-mercy/`
