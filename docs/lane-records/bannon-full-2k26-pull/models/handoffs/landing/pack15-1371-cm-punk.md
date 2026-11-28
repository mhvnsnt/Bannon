# Pack 15 — CM Punk '11 — WM27 (1371)

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `1371-cm-punk` — https://archive.org/download/1371-cm-punk/1371_CM_Punk.rar

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/1371_CM_Punk.rar`
- Size: 53,081,093 B (metadata 53,081,093) — MATCH
- sha256: `35eab5ffac3edc5f680f7faf15c24cd898c937e9ebc0fc06b25e877f74c4cc72` — MATCH
- Integrity test: OK (unrar t)
- Archive entries: 49 (6× (no ext), 1× .ctg, 28× .dds, 10× .jmtl, 2× .mcd, 2× .mtls)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `1371_CM_Punk/BaseModel/baseModel.mcd` — 7,064,900 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `1371_CM_Punk/WM27_2011/Attire.mcd` — 5,185,240 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
