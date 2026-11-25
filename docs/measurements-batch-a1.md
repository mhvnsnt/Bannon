# Batch A-1 measurements — Tripo top-level files

Measured 2026-11-23 with `~/workspace/bannon-models-2k26-level/step0/measure_glb.py`
(same script as the 2K26 spec). Files copied from
`~/workspace/browser_downloads/sess-2801289078/` into
`~/workspace/bannon-tripo-inventory/measured/`, each verified by `glTF` magic
(first 4 bytes) and byte size, and sha256-checked against the download
(all 15 OK). **Batch A-1 is 15 of 15, not 14 of 15**: `CIPHER_feral.glb`
(500,472 B) was reported missing when the batch was assigned, but it had in fact
landed in the download dir (13:42 UTC) and is measured here.

2K26 bar (from §4): wrestlers 72–90k tris; base rig 175 joints.

## §4.1 rows — paste into TRIPO_INVENTORY.md §4.1

| File | Size | Tris | Verts | Meshes | Skins / joints | Images | Note |
|---|---|---|---|---|---|---|---|
| `assets/models/BANNON_muscular.glb` | 721,264 B | 17,998 | 14,775 | 1 single mesh | 0 skins / 0 joints | 1 webp (138,904 B) | Statue; `tripo_mesh_f8bae5d8-…` / `tripo_material_f8bae5d8-…`. |
| `assets/models/MAIME.glb` | 471,300 B | 18,108 | 13,679 | 15 named parts | 0 skins / 0 joints | 1 webp (76,650 B) | Statue; 15 named parts (pelvis/chest/head/shL/shR/elL/elR/haL/haR/hipL/hipR/knL/knR/ftL/ftR) like BANNON — rig-ready. `tripo_material_efcf3606-…`. Only file above 18,000 tris. |
| `assets/models/MAIME_tattered.glb` | 479,524 B | 6,358 | 5,071 | 1 mesh (merged_xfer) | 1 skin / 58 joints (Mixamo) | 1 webp (104,314 B) | Skinned but light — 6,358 tris, far below the ~18k pattern. `tripo_material_816d669b-…`. Max 4 influences/vertex. |
| `assets/models/ONYX_corset.glb` | 661,256 B | 17,996 | 13,815 | 1 single mesh | 0 skins / 0 joints | 1 webp (109,628 B) | Statue; `tripo_mesh_7079dc00-…` / `tripo_material_7079dc00-…`. |
| `assets/models/CAIN_ELIAS_ring.glb` | 573,388 B | 18,000 | 13,031 | 1 mesh (body_xfer) | 1 skin / 58 joints (Mixamo) | 3 webp (24,182 + 97,256 + 77,348 B) | `tripo_mat_aeee182e-…`. |
| `assets/models/CAIN_ELIAS_snakeskin.glb` | 678,260 B | 18,000 | 11,480 | 1 mesh (body_xfer) | 1 skin / 58 joints (Mixamo) | 3 webp (84,330 + 198,412 + 49,472 B) | `tripo_mat_560b04aa-…`. |
| `assets/models/STICKUP.glb` | 497,092 B | 18,000 | 12,633 | 1 mesh (body_xfer) | 1 skin / 58 joints (Mixamo) | 3 webp (17,342 + 65,914 + 44,664 B) | `tripo_mat_161e3ea0-…`. |
| `assets/models/CIPHER.glb` | 496,812 B | 18,000 | 11,703 | 1 mesh (body_xfer) | 1 skin / 58 joints (Mixamo) | 3 webp (23,782 + 77,272 + 43,456 B) | `tripo_mat_aa9f2b4c-…`. |
| `assets/models/ECHO.glb` | 664,240 B | 18,000 | 12,819 | 1 mesh (body_xfer) | 1 skin / 58 joints (Mixamo) | 3 webp (45,926 + 142,062 + 80,856 B) | `tripo_mat_ffec51d4-…`. |
| `assets/models/ONYX_street.glb` | 657,372 B | 18,000 | 12,567 | 1 mesh (body_xfer) | 1 skin / 58 joints (Mixamo) | 3 webp (62,392 + 148,178 + 73,398 B) | `tripo_mat_381ddca0-…`. |
| `assets/models/CODY_sober.glb` | 561,388 B | 18,000 | 12,054 | 1 mesh (body_xfer) | 1 skin / 58 joints (Mixamo) | 3 webp (36,116 + 130,316 + 35,870 B) | `tripo_mat_3426d4a6-…`. |
| `assets/models/CODY_stressed.glb` | 546,528 B | 18,000 | 12,516 | 1 mesh (body_xfer) | 1 skin / 58 joints (Mixamo) | 3 webp (33,284 + 82,282 + 57,934 B) | `tripo_mat_e3cbb424-…`. |
| `assets/models/ONYX_straightjacket.glb` | 634,796 B | 17,999 | 12,644 | 1 mesh (body_xfer) | 1 skin / 58 joints (Mixamo) | 3 webp (51,826 + 117,846 + 80,550 B) | `tripo_mat_e2c6af3a-…`. |
| `assets/models/CIPHER_minion.glb` | 577,700 B | 18,000 | 11,563 | 1 mesh (body_xfer) | 1 skin / 58 joints (Mixamo) | 3 webp (54,564 + 133,138 + 40,406 B) | `tripo_mat_a70528cf-…`. |
| `assets/models/CIPHER_feral.glb` | 500,472 B | 18,000 | 11,761 | 1 mesh (body_xfer) | 1 skin / 58 joints (Mixamo) | 3 webp (24,548 + 76,016 + 47,080 B) | `tripo_mat_740fef04-…`. Arrived after the batch was assigned; measured here. |

## Pattern

Tripo exports cap at 18,000 tris: 12 of the 15 sit exactly at 18,000 (plus
ONYX_straightjacket at 17,999, BANNON_muscular 17,998, ONYX_corset 17,996).
**Two files break the ~18k pattern:**

- `MAIME.glb` — 18,108 tris, the only file above 18,000 (and the only
  15-part file in this batch besides the earlier BANNON).
- `MAIME_tattered.glb` — 6,358 tris, roughly a third of the rest, though it
  is skinned (58-joint Mixamo) like the 18k files.

12 of 15 already carry the 58-joint Mixamo skin (`mixamorig:Hips`,
`mixamorig:Spine`, …); 3 are still statues with 0 joints
(BANNON_muscular, MAIME, ONYX_corset). **Every one of the 15 carries a
`tripo_` marker** — material name `tripo_material_…` (raw exports) or
`tripo_mat_…` (skinned `body_xfer` builds); the two raw single-mesh statues
also carry `tripo_mesh_…`. Provenance confirmed for all 15.

## Counts — updated

Scope is 202 files (52 Tripo top-level + 82 unknown top-level + 68 attires).

- **Measured: 18 of 202** (3 pre-batch + 15 Batch A-1).
- **Still owed: 184** — Batch A remaining **34** (49 − 15), Batch B **82**,
  Batch C **68**.

## Parser caveat (for the record)

`measure_glb.py` crashes with `struct.error` on 5 of the 15 files
(CAIN_ELIAS_ring, STICKUP, CIPHER, CODY_stressed, CIPHER_feral) at the
skinning-influence-distribution step: the `WEIGHTS_0` accessor read overruns
the BIN chunk by 4 bytes (e.g. needs 559,980 B, chunk is 559,976 B). The crash
happens *after* tris/verts/meshes/skins/images/materials are printed, so every
number in the table above is complete; only the influence-distribution line
and node-name dump are lost for those 5 files. Their skin is still confirmed
as 1 skin / 58 joints from the `skins` array printed before the crash, and
joint names were verified separately as `mixamorig:` Mixamo-style. The other
10 files parse cleanly (exit 0). Per-file parser logs: `/tmp/a1logs/*.log`
(ephemeral; re-run the script to reproduce).
