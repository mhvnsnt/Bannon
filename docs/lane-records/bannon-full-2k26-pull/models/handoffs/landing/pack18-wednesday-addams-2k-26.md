# Pack 18 — Wednesday Addams (slot 248)

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `wednesday-addams-2k-26` — https://archive.org/download/wednesday-addams-2k-26/WednesdayAddams2k26.rar

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/WednesdayAddams2k26.rar`
- Size: 21,644,897 B (metadata 21,644,897) — MATCH
- sha256: `83c07f2c766113d2c84357bcb807aa2763700270c487ba0d2ba7ae95861fc221` — MATCH
- Integrity test: OK (unrar t)
- Archive entries: 44 (7× (no ext), 1× .ctg, 16× .dds, 1× .hpl, 13× .jmtl, 1× .json, 2× .mcd, 2× .mtls, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `placeholder_248_A0/BaseModel/baseModel.mcd` — 5,790,280 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `placeholder_248_A0/248_Alt_Attire/248_Attire.mcd` — 3,040,936 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
