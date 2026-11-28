# Pack 17 — Kenny Omega

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `xxx-kenny-omega` — https://archive.org/download/xxx-kenny-omega/XXX_Kenny_Omega.rar

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/XXX_Kenny_Omega.rar`
- Size: 47,193,963 B (metadata 47,193,963) — MATCH
- sha256: `fc502d6e77fd6cb0b9653487fd3ec53ae11817e88e8f11e88c1455b28955fe63` — MATCH
- Integrity test: OK (unrar t)
- Archive entries: 45 (6× (no ext), 1× .ctg, 24× .dds, 1× .hpl, 8× .jmtl, 2× .mcd, 2× .mtls, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `XX_Kenny_Omega/BaseModel/baseModel.mcd` — 6,902,928 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `XX_Kenny_Omega/XXX_FF_Attire/112_Attire.mcd` — 11,015,532 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
