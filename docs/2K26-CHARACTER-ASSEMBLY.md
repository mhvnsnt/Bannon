# WWE 2K26 Character Assembly

How 2K26 assembles a wrestler from its own data — the chain the engine must
follow to turn a charId into a rendered, animated superstar. Decoded
2026-11-22 by the data-code lane (bannon-full-2k26-pull) from the v1.06
FitGirl tables (bakedfile02 `.jsfb`, FlatBuffers, no schema ships with the
game — field labels are earned from hash joins against the 7 known CAK
catalogs, 52,119 paths).

## The key: path hashes

Every cross-file reference in the 2K26 tables is a **u64 FNV-1a 64 hash of
the LOWERCASED catalog path** (e.g. `characters/base/models/…/basemodel.mcd`).
This was proven by joining table fields against all 7 known CAK catalogs:
PropsData f4/f5 resolve 808/808, ArenaData f99/f102 resolve 196/196. A hash
that does not resolve points at one of the 7 unmapped CAKs (Tier 4) — see
`docs/2K26-CAK-CATALOG.md`.

## The chain

```
charId (100..1917, 567 in CharacterMapping)
  └─ CharacterMapping.jsfb (796 rows)
       ├─ f1 costumeUid ──► CostumesTable.jsfb (1,846 rows; 793/796 join)
       ├─ f5 BaseModel.mcd ──► 2K26 model (universal 175-joint rig)
       ├─ f6 BaseModel.mtls ──► material/texture list
       ├─ f7 Attire.mcd ─────► attire model (mostly Default_Attire)
       └─ f8 Attire.mtls ────► attire materials
  └─ CharProfileTable.jsfb (922 rows) — profile blob (attributes/AI; unlabeled)
  └─ SuperstarLogos.jsfb — charId*100 = name (472 superstars)
  └─ CharMoveSetDataTable.jsfb (673 movesets) — lane (c) moves
  └─ SuperstarDataTable.jsfb — body-morph/proportion ranges
```

## Field map: CharacterMapping.jsfb

| Field | Meaning | Resolution |
|---|---|---|
| f0 | charId | 567 distinct, 100–1917 |
| f1 | costume UID (u32) | joins CostumesTable.f0 at 793/796 (99.6%). Derivation unidentified — NOT FNV-1a 32 / CRC32 of any catalogued path, NOT low/high 32 bits of f3/f5/f7 |
| f2 | attire index (absent = 0) | 509/567 charIds have f2 = 0..n-1 in order; 1–11 attires per charId (457 have 1) |
| f3 | char-level u64 hash | 0/796 resolve; constant within a charId in 105/110 multi-row cases — most likely a Tier 4 asset (face/skin texture set) |
| f4 | attire-level u64 hash | 0/796 resolve; constant in 73/110 multi-row cases |
| f5 | BaseModel.mcd | 170/796 resolve (rest: stock `.mcd`s in unmapped Tier 4 CAKs) |
| f6 | BaseModel.mtls | 138/796 resolve |
| f7 | Attire.mcd | 133/796 resolve |
| f8 | Attire.mtls | 129/796 resolve |
| f10 | flag (1 or absent) | 204 rows carry 1 |
| f11 | small int | 12 most common (30×) |
| f12 | 12-byte struct (u64 + u32 zero) | u64 resolves 0/796 |

## CostumesTable.jsfb (1,846 rows)

f0 = costume UID, f1 = charId (4 null), f2 = attire index (None 923; 1–10;
plus a long tail 11–407 each once + 65534/65535), f3 = 1 (1,018) or None
(828). **1,048 costume UIDs have no CharacterMapping row** — extra costumes
(CAW/shared/cutscene). 5 rows carry a 6-byte struct in f0 instead of a u32.

## CharProfileTable.jsfb (922 rows)

f0 = charId (u16; 8 sentinels ≥ 65000 are CAW/system ids; 591 in 100–2000).
f1 = the profile blob: a nested table in 702 rows, a flat u32 vector in 220
rows (same data, different serialization). Nested-table fields include
f2 = charId (repeated), f4, f5 (9-element vector), f7–f11 (u32 hashes),
f17 = 1, f18 = 0, f22 = table {3,3,3,3}, f25/f26 (vectors). **Profile-field
semantics (attributes, AI) are NOT yet labeled** — the values are exact in
`assets/data/wwe2k26-char-profiles.json`; labeling is follow-up for the
working-game program.

## Names

`SuperstarLogos.jsfb` f0 = charId×100 for 419/472 rows (e.g. 10000 = THE
ROCK, 10100 = STONE COLD STEVE AUSTIN, 10200 = TRIPLE H, 10300 =
UNDERTAKER). It is the best charId→name source in hand — better than the
repo's 255-name `wwe2k26-charid-names.json`. Merged names live in
`assets/data/wwe2k26-character-assembly.json` (419 names) and
`assets/data/wwe2k26-logos.json`.

## Models, rigs, morphs

- **Rig:** the 2K26 universal 175-joint rig (PR #217). The fixed converter
  (ZYX Euler, PR #264) + `retarget_named.py` + `core175.json` convert
  `.mcd` models onto it. See `docs/model-mapping/LOCOMOTIVE-TEMPLATE.md`
  (the perfected-character pipeline) and the converter lane's docs.
- **Skinning gotchas (from the converter lanes):** strip `vector` (joint 0)
  weight — it is a static bone at the origin that the source weights shoes
  onto; process JOINTS_0 **and** JOINTS_1 (YOBJ merged GLBs carry 8
  influences/vertex); 2K26 flex is world-frame (elbow = world Y, knee =
  world X), not local-X.
- **Body morphs:** `SuperstarDataTable.jsfb` carries body-morph/proportion
  ranges (20 nested tables with float vectors like [0.92, 1.08, …]); the
  runtime morph presets live in `assets/data/wwe2k26-body-morphs.json`
  (regions + donor-blend presets, e.g. MELISSA_KENNEDY = Stephanie base +
  Chyna build). The engine's per-frame pose drive must use each model's
  measured segment lengths, not a fixed normalized rest body (the
  model-deformation lane's finding, 2026-11-22).
- **Attire quality ordering (Mars, 2026-11-22):** attires sort by model
  quality, highest-poly first; KoC2 models ahead of 3JS procedural;
  procedural stays dead last. **Era attires on modern models (Mars,
  2026-11-22 ~07:14):** old-era looks (attires, hairstyles, facial hair
  from the older games) get applied onto the NEWEST model — the modern
  model wears the old-era look as an alternate attire (e.g. young
  short-haired Nakamura on the 2K26 Nakamura model, charId 630).

## What the engine does with this

`BANNON_ASSEMBLY2K26` (tools/bricks-2k26/BANNON_ASSEMBLY2K26.html, spliced
into both engine files) loads `wwe2k26-character-assembly.json` and exposes:

- `getCharacter(charId)` → name + attires
- `getAttire(charId, index)` → resolved `.mcd`/`.mtls` paths or hashes
- `glbCandidatePath(attire)` → the conventional repo GLB path for the
  attire's base `.mcd` basename (caller must verify existence — most stock
  `.mcd`s are still unconverted)

GLB resolution is a lookup, not a conversion: the converter lane owns
`.mcd`→GLB. Unresolved `.mcd` hashes mean the source model is still in a
Tier 4 CAK — the model is not yet pullable, not missing from the table.

## Landed data

| File | Contents |
|---|---|
| `assets/data/wwe2k26-character-assembly.json` | 567 chars, 796 attires, join stats |
| `assets/data/wwe2k26-costumes.json` | 1,846 costume rows |
| `assets/data/wwe2k26-char-profiles.json` | 922 profiles (compact) |
| `assets/data/wwe2k26-logos.json` | 4 Logo tables incl. 472 superstar names |
| `assets/data/wwe2k26-superstar-data.json` | SuperstarDataTable structural probe |

## Open questions

1. Costume UID derivation (f1) — unidentified; blocks generating new
   costume UIDs from paths.
2. f3/f4/f12 hashes — unresolvable until Tier 4 CAKs are catalogued.
3. CharProfile field semantics — needs cross-referencing with gameplay.
4. Only 170/796 base `.mcd`s resolve: the stock-wrestler models are mostly
   in the unmapped CAKs (bf51 corrupt in FitGirl; DODI pull queued behind
   the Oracle +200 GB expansion).
