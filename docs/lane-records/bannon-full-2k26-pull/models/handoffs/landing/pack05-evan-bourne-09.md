# Pack 05 — Evan Bourne '09

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `evan-bourne-09` — https://archive.org/download/evan-bourne-09/Evan%20Bourne%20%2709.zip

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/Evan Bourne '09.zip`
- Size: 77,955,498 B (metadata 77,955,498) — MATCH
- sha256: `c90cb4d2410e22d30690616c2c355ad17e2c0d262d4224ebab507288c68a224d` — MATCH
- Integrity test: OK (unzip -t)
- Archive entries: 62 (8× (no ext), 1× .ctg, 27× .dds, 1× .hpl, 17× .jmtl, 3× .json, 2× .mcd, 2× .mtls, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `Evan Bourne '09/BaseModel/baseModel.mcd` — 8,413,984 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `Evan Bourne '09/148_Alt_Attire/148_Attire.mcd` — 4,335,964 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
