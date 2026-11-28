# Pack 04 — Chris Jericho '08 — JOEMASHUPS

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `chris-jericho-08-joemashups` — https://archive.org/download/chris-jericho-08-joemashups/Chris%20Jericho%20%2708%20JOEMASHUPS.zip

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/Chris Jericho '08 JOEMASHUPS.zip`
- Size: 46,629,800 B (metadata 46,629,800) — MATCH
- sha256: `fd4489b56a4937d835ffb5174d60aca475f7b0974e0aa18f9006ad673145c177` — MATCH
- Integrity test: OK (unzip -t)
- Archive entries: 49 (7× (no ext), 24× .dds, 1× .hpl, 13× .jmtl, 2× .mcd, 2× .mtls)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `jericho08_A1/BaseModel/baseModel.mcd` — 6,882,240 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `jericho08_A1/154_Alt_Attire/154_Attire.mcd` — 9,069,172 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
