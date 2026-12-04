# Pack 07 — Undertaker — Big Evil 2003

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `undertaker-big-evil-2003` — https://archive.org/download/undertaker-big-evil-2003/Undertaker_BigEvil_2003.zip

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/Undertaker_BigEvil_2003.zip`
- Size: 72,851,182 B (metadata 72,851,182) — MATCH
- sha256: `4fcd22446d110de24bd6bd7857a34c9d22d954c61e76862891b8e4af9d4de28a` — MATCH
- Integrity test: OK (unzip -t)
- Archive entries: 56 (6× (no ext), 1× .ctg, 36× .dds, 1× .hpl, 7× .jmtl, 2× .mcd, 2× .mtls, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `210_Undertaker_BigEvil_2003/BaseModel/baseModel.mcd` — 6,806,556 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `210_Undertaker_BigEvil_2003/210_Default_Attire/210_Attire.mcd` — 10,656,656 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
