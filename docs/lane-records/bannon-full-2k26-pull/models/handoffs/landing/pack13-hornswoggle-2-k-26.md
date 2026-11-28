# Pack 13 — Hornswoggle (1536)

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `hornswoggle-2-k-26` — https://archive.org/download/hornswoggle-2-k-26/Hornswoggle%202K26.rar

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/Hornswoggle 2K26.rar`
- Size: 33,814,968 B (metadata 33,814,968) — MATCH
- sha256: `719557fc23a53f2c644e6a7fb9d8c441692fe6934d3ccb4aa59454dd52d74597` — MATCH
- Integrity test: OK (unrar t)
- Archive entries: 27 (5× (no ext), 18× .dds, 2× .mcd, 2× .mtls)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `1536_Swoggle_CAWLIFE/BaseModel/baseModel.mcd` — 4,890,220 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `1536_Swoggle_CAWLIFE/1536_Default_Attire/1536_Attire.mcd` — 534,008 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
