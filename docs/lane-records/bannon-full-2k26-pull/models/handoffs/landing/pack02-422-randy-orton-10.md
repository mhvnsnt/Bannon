# Pack 02 — Randy Orton '10

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `422-randy-orton-10` — https://archive.org/download/422-randy-orton-10/422_RandyOrton10.zip

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/422_RandyOrton10.zip`
- Size: 29,083,649 B (metadata 29,083,649) — MATCH
- sha256: `38e5593798d72f8a1f71745f852cd4b1f2f127445c9beca7dcd770094d8ed424` — MATCH
- Integrity test: OK (unzip -t)
- Archive entries: 30 (5× (no ext), 20× .dds, 1× .hpl, 2× .mcd, 2× .mtls)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `422_RandyOrton10/BaseModel/baseModel.mcd` — 6,756,220 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `422_RandyOrton10/422_Default_Attire/422_Attire.mcd` — 452,764 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
