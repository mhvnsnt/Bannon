# Pack 03 — Ted DiBiase 2018

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `1310-ted-di-biase-2018` — https://archive.org/download/1310-ted-di-biase-2018/1310_Ted_DiBiase_2018.zip

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/1310_Ted_DiBiase_2018.zip`
- Size: 46,668,407 B (metadata 46,668,407) — MATCH
- sha256: `4bfb604a9bb73b5ee82ddbc9f5b78d3cf8f3e20dd652a78fd2fb71d9ccfa9721` — MATCH
- Integrity test: OK (unzip -t)
- Archive entries: 67 (8× (no ext), 1× .ctg, 30× .dds, 1× .hair_corr_ywa, 1× .hair_ywa, 18× .jmtl, 2× .mcd, 2× .mtls, 1× .other_corr_ywa, 1× .other_ywa, 1× .wdf, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `1310_Ted_DiBiase_2018/BaseModel/baseModel.mcd` — 6,869,452 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `1310_Ted_DiBiase_2018/136_Default_Attire/136_Attire.mcd` — 3,092,560 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
