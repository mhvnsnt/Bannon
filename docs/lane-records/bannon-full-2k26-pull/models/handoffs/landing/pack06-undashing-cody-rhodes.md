# Pack 06 — Cody Rhodes '11 Undashing

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `undashing-cody-rhodes` — https://archive.org/download/undashing-cody-rhodes/Undashing%20Cody%20Rhodes.zip

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/Undashing Cody Rhodes.zip`
- Size: 69,831,205 B (metadata 69,831,205) — MATCH
- sha256: `d44d887ba1b40291625354326defdd1c901aabaea6cd5736d53e3b8b4a79a731` — MATCH
- Integrity test: OK (unzip -t)
- Archive entries: 49 (8× (no ext), 5× .bk2, 1× .ctg, 22× .dds, 1× .hair_corr_ywa, 1× .hair_ywa, 1× .hpl, 2× .json, 2× .mcd, 2× .mtls, 1× .other_corr_ywa, 1× .other_ywa, 1× .wdf, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `Undashing Cody Rhodes/543_Cody_Rhodes/BaseModel/baseModel.mcd` — 7,060,696 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `Undashing Cody Rhodes/543_Cody_Rhodes/543_Undashing/543_Attire.mcd` — 2,446,700 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
