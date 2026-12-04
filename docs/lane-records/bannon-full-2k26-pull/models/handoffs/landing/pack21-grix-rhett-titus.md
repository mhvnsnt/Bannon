# Pack 21 — Rhett Titus (625)

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `grix-rhett-titus` — https://archive.org/download/grix-rhett-titus/Grix%20-%20Rhett%20Titus.rar

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/Grix - Rhett Titus.rar`
- Size: 68,755,824 B (metadata 68,755,824) — MATCH
- sha256: `d7a1d591d40ed8332b29c5e0b04656af642747add35a58fd4ba30fde972f235b` — MATCH
- Integrity test: OK (unrar t)
- Archive entries: 56 (7× (no ext), 26× .dds, 18× .jmtl, 2× .mcd, 2× .mtls, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `XXX_Rhett_Titus/BaseModel/baseModel.mcd` — 6,985,628 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `XXX_Rhett_Titus/625_Default_Attire/625_Attire.mcd` — 12,850,096 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
