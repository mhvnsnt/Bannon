# Pack 20 — Ted DiBiase Jr (342)

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `ted-dibiase-jr` — https://archive.org/download/ted-dibiase-jr/Ted%20Dibiase%20JR.rar

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/Ted Dibiase JR.rar`
- Size: 30,780,271 B (metadata 30,780,271) — MATCH
- sha256: `d7608c00d5a04aa3583532e703cc432efd8ebd0b1160bb006f87e997fa45912b` — MATCH
- Integrity test: OK (unrar t)
- Archive entries: 40 (7× (no ext), 1× .ctg, 18× .dds, 1× .hpl, 9× .jmtl, 2× .mcd, 2× .mtls)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `placeholder_342_A0/BaseModel/baseModel.mcd` — 6,822,056 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `placeholder_342_A0/342_Alt_Attire/342_Attire.mcd` — 5,919,936 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
