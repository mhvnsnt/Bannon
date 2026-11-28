# Pack 08 — Santina Marella (1102) + Santino Marella (496)

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `santina_202607` — https://archive.org/download/santina_202607/SANTINA.zip

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/SANTINA.zip`
- Size: 65,490,081 B (metadata 65,490,081) — MATCH
- sha256: `c51442c425f084ba85c1ca8045c58a172d845d37c282d5d5f7c9c90aeccfd8b9` — MATCH
- Integrity test: OK (unzip -t)
- Archive entries: 76 (12× (no ext), 2× .ctg, 46× .dds, 2× .hpl, 4× .mcd, 4× .mdl, 4× .mtls, 1× .wem, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `Santina Marella/1102_Santina_Marella/BaseModel/baseModel.mcd` — 6,529,900 B
- `Santino Marella/496_Santino_Marella/BaseModel/baseModel.mcd` — 6,423,028 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `Santina Marella/1102_Santina_Marella/1102_Default_Attire/1102_Attire.mcd` — 3,728,308 B
- `Santino Marella/496_Santino_Marella/496_Default_Attire/496_Attire.mcd` — 1,002,340 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
