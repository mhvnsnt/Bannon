# Pack 24 — Seth Rollins — The Visionary Pack (attire-only)

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `the-visionary-pack` — https://archive.org/download/the-visionary-pack/THE%20VISIONARY%20PACK.rar

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/THE VISIONARY PACK.rar`
- Size: 266,920,331 B (metadata 266,920,331) — MATCH
- sha256: `d3377b36e9ac1176c60a27ffc0ad8e6d454dee047fcbd1c05f78a6eee94ef56f` — MATCH
- Integrity test: OK (unrar t)
- Archive entries: 291 (25× (no ext), 152× .dds, 1× .hpl, 81× .jmtl, 8× .mcd, 8× .mtls, 8× .png, 8× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

NONE in this pack (attire-only pack — see the era handoff). Nothing for the landing queue.

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `NetflixDebut_Attire/Attire.mcd` — 29,937,088 B
- `SNMEXL_Attire/Attire.mcd` — 29,553,276 B
- `WM41_Attire/Attire.mcd` — 28,610,500 B
- `Messiah_Attire/Attire.mcd` — 28,979,096 B
- `SummerSlam2015_Attire/Attire.mcd` — 30,896,408 B
- `SHIELD_Attire/Attire.mcd` — 28,545,956 B
- `Kingslayer_2017/Attire.mcd` — 28,902,172 B
- `Default_Attire/Attire.mcd` — 28,813,344 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
