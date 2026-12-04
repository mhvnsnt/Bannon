# Pack 11 — KENTA (510, 3 variants)

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `kenta-update-daz` — https://archive.org/download/kenta-update-daz/KENTA%20UPDATE%20DAZ.zip

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/KENTA UPDATE DAZ.zip`
- Size: 96,734,212 B (metadata 96,734,212) — MATCH
- sha256: `99c86c0df17df0a431ad21e62ec431b71bddcd0ad0da425979661aa34e931753` — MATCH
- Integrity test: OK (unzip -t)
- Archive entries: 182 (23× (no ext), 78× .dds, 3× .hpl, 57× .jmtl, 3× .log, 6× .mcd, 6× .mtls, 3× .png, 3× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `KENTA UPDATE DAZ/KENTA BLACK ATTIRE AND BLACK HAIR/BaseModel/baseModel.mcd` — 7,160,728 B
- `KENTA UPDATE DAZ/KENTA BLACK ATTIRE BLOND HAIR/BaseModel/baseModel.mcd` — 7,160,728 B
- `KENTA UPDATE DAZ/KENTA WHITE ATTIRE BLOND HAIR/BaseModel/baseModel.mcd` — 7,160,728 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `KENTA UPDATE DAZ/KENTA BLACK ATTIRE AND BLACK HAIR/510_Default_Attire/510_Attire.mcd` — 8,456,048 B
- `KENTA UPDATE DAZ/KENTA BLACK ATTIRE BLOND HAIR/510_Default_Attire/510_Attire.mcd` — 8,456,048 B
- `KENTA UPDATE DAZ/KENTA WHITE ATTIRE BLOND HAIR/510_Default_Attire/510_Attire.mcd` — 8,456,048 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
