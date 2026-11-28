# Pack 19 — Liv Morgan (DIRT) — JOEMASHUPS

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `liv-morgan-dirt` — https://archive.org/download/liv-morgan-dirt/LIV%20MORGAN%20%28DIRT%29.rar

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/LIV MORGAN (DIRT).rar`
- Size: 82,296,792 B (metadata 82,296,792) — MATCH
- sha256: `07234b72012b87f7677637a9a498032b7334f8c34d9de534aaaa5634d6660bbe` — MATCH
- Integrity test: OK (unrar t)
- Archive entries: 87 (7× (no ext), 1× .ctg, 46× .dds, 1× .hpl, 27× .jmtl, 2× .mcd, 2× .mtls, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `LIV MORGAN (DIRT) @JOEMASHUPS/BaseModel/baseModel.mcd` — 6,823,456 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `LIV MORGAN (DIRT) @JOEMASHUPS/129_Alt_Attire/129_Attire.mcd` — 20,963,124 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
