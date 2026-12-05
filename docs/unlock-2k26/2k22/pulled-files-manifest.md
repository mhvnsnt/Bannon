# WWE 2K22 pulled-files manifest — Lane 3b (unlock-2k26)

- Date: 2026-12-05
- Game: WWE 2K22, Steam AppID 1255630, depot 1255631 ("Windows 64-bit
  Bailey Content"), public branch build 11167313, built 2023-05-05.
- Manifest: **4961736494361133056 (05/05/2023 20:06:06)**.
- Ownership: verified by the pull — DepotDownloader logged in as `vil3m`
  with the saved login (no password prompt), "Got 88 licenses", "Got depot
  key for 1255631 result: OK".
- Depot contents: **111 files, 55,745,515,559 bytes = 51.92 GiB**
  (manifest parse, `parse_manifest.py`). Full list:
  `depot-1255631-filelist.tsv` (111 rows: path, size, flag).
  No `.pac` files exist in 2K22: 8 `bakedfile*.cak` (39.65 GB) + 93
  `sound/*.pck` (12.2 GB) + exe + DLLs + `steam_appid.txt`.
- Pulled to the Oracle VM: `/home/ubuntu/2k22-lane3b/game/`
  (tmux session `unlock-2k26-3b`; pull completed 2026-12-05 17:55 UTC,
  PULL-DONE rc=0; log `pull-cak01-07.log`).
- The 93 `sound/*.pck` files were NOT pulled (audio holds no move data).

## Pulled files (SHA256 verified)

| File | Size (B) | SHA256 |
|---|---|---|
| `WWE2K22_x64.exe` | 59,318,120 | `cf1ed48636f425a80ceb22c64341b4e3b31c9677a4e2b1b1a08fe66c2e0e7766` |
| `steam_appid.txt` | 7 | `3af123bdebc58060d3878b04bfec1efdb413ba94a287f3d8768c79b7989fcea6` |
| `oo2core_9_win64.dll` | 606,208 | `019cafd2a2a955e4b12b34492162a9261053bef09c6cf3209a85b25a9952c613` |
| `bakedfile00.cak` | 5,368,939,074 | `174231f99333992f8f871af3e46c5de2d6336c8ba6d8ad61a7278e8f67c4bb9a` |
| `bakedfile01.cak` | 5,378,031,099 | `93509b71828af349658c5ad62ecf0f530449f1ad922c5360f0578c571b746303` |
| `bakedfile02.cak` | 5,446,793,208 | `fd0afe4cefc48fa9f8cf58d2387b2830a8baab50533184552166b0e3a2652f01` |
| `bakedfile03.cak` | 5,512,305,841 | `74e17b060a98cc632ca00a8e4bd0d65f49d4a07e6a5757ddeff15876ffbe98a0` |
| `bakedfile04.cak` | 5,527,480,445 | `a2bca389764dc51691ca87cbd0eb8aeb49754288beedb627febce47cb169e2ad` |
| `bakedfile05.cak` | 5,367,167,691 | `066e1b31b64d8d9e630a63e6e66f2e99cc18420627626e51df03e33b3f034542` |
| `bakedfile06.cak` | 5,418,910,944 | `e242301468580bd8dbd1a8bc22892ba9a6e214548420c40cac7d9f252f33e233` |
| `bakedfile07.cak` | 4,550,976,612 | `c7c00c08aaff8b13a41332a6df8197c0556de43a33f199c4931d9128d87fbd10` |

Total pulled: 42,570,604,914 B CAKs + 59,924,335 B exe/DLLs/appid.

## CAK catalogs (FDIR v8.3, `cak83.py`)

| CAK | Files | Folders | Key | Expanded (B) | Stored (B) |
|---|---|---|---|---|---|
| bf00 | 54,758 | 11,958 | 0xde2f6ca6 | 25,642,414,323 | 7,012,800,489 |
| bf01 | 69,085 | 9,922 | 0x42a709d2 | 32,189,804,926 | 6,179,971,722 |
| bf02 | 70,184 | 9,767 | 0x4a815755 | 26,920,623,752 | 5,893,749,158 |
| bf03 | 7,891 | 1,337 | 0xb1db36cb | 15,872,082,284 | 5,844,708,624 |
| bf04 | 20,731 | 7,633 | 0x2e3d8ce4 | 10,538,453,424 | 5,833,561,320 |
| bf05 | 348 | 22 | 0x41f248fb | 3,600 | 5,367,142,311 |
| bf06 | 1,167 | 253 | 0xf1598b18 | 864,036 | 5,705,997,478 |
| bf07 | 38,792 | 1,736 | 0x13526cb8 | 16,063,336,546 | 4,849,667,412 |
| **Total** | **262,956** | | | **127,227,582,891** | **46,687,598,514** |

All section CRC32C checks OK on all 8 CAKs. All move/motion data is in
bf00 (no `.anims`/MotionArea, moveset, skill, or SDB files in bf01–07 —
verified by catalog grep). Full catalogs on the VM:
`bf00-catalog.json` (18,827,101 B) through `bf07-catalog.json`
(13,349,574 B); summaries in `bf01-07-summaries.json`. The CAK binaries
(42.5 GB) and full catalogs stay on the VM (over the repo blob/batch
caps); regenerate with the landed `tools/2k22-cak/cak83.py`.

## Extracted + verified in this lane (VM `extracted-test/`)

- `Sdb/ENG.sdb` (4,783,572 B) — 66,003 string records parsed.
- `MoveData/CAMMoveData.jsfb` (4,426,560 B) — 12,234 move records.
- `Roster/CharMoveSetDataTable.jsfb` (2,057,760 B, 539 records),
  `Roster/MoveSetComboLinkersTable.jsfb` (4,092 B, 118 records),
  `MoveData/AttackData.jsfb` (814,536 B), `CAM/MoveData.jsfb`
  (39,648 B), `Features/MyPlayer/Common/MyPlayerSkills.jsfb` (2,248 B,
  64 records), `Features/MyPlayer/Common/MyPlayerSkillSets.jsfb`
  (1,372 B, 48 records), `MSC/Global/SelectSkillTable.jsfb` (1,636 B,
  4 records), `Roster/InvalidMovesetMoves.jsfb` (56 B, stub),
  `FilesysDescription.json` (ChangeList 1101457, BuildNumber 1882).
- `Animation/Acts/Basic/MotionArea_00000_00020.anims` (149,016 B, MINA,
  28 entries), `Animation/animbanks/ingame/reversals.anims`
  (25,168,872 B, MINA, 1,137 entries) — 0 YANM markers in either.
