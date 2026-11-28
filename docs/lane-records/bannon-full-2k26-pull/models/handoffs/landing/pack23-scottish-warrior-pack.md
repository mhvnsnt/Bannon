# Pack 23 — Drew McIntyre (278) — Scottish Warrior Pack

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `scottish-warrior-pack` — https://archive.org/download/scottish-warrior-pack/SCOTTISH%20WARRIOR%20PACK.rar

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/SCOTTISH WARRIOR PACK.rar`
- Size: 521,455,842 B (metadata 521,455,842) — MATCH
- sha256: `3474f2994e18bb2c0d412bd100c86a4d788bd713ec44d1c0372e30ddcb81ee72` — MATCH
- Integrity test: OK (unrar t)
- Archive entries: 240 (23× (no ext), 5× .bk2, 114× .dds, 3× .hpl, 69× .jmtl, 6× .mcd, 6× .mtls, 8× .png, 1× .wem, 5× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `278_Drew_McIntyre_2019/BaseModel/baseModel.mcd` — 6,412,832 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `278_Drew_McIntyre_2019/278_Default_Attire/278_Attire.mcd` — 8,907,644 B
- `278_Drew_McIntyre_2019/Backlash25/278_Attire.mcd` — 24,805,432 B
- `278_Drew_McIntyre_2019/Bad_Blood_2024/Attire.mcd` — 9,382,784 B
- `278_Drew_McIntyre_2019/WarGames/278_Attire.mcd` — 19,112,820 B
- `278_Drew_McIntyre_2019/WM39/278_Attire.mcd` — 9,383,164 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
