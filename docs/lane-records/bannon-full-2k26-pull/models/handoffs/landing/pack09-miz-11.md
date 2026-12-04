# Pack 09 — The Miz '11 (1422, 2 variants)

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `miz-11` — https://archive.org/download/miz-11/MIZ_11.zip

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/MIZ_11.zip`
- Size: 67,271,952 B (metadata 67,271,952) — MATCH
- sha256: `57f7b9242be658c1d63f2c5c46df91a498bb9b840fd07de68613e62a98f5bfee` — MATCH
- Integrity test: OK (unzip -t)
- Archive entries: 106 (14× (no ext), 50× .dds, 32× .jmtl, 4× .mcd, 4× .mtls, 2× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `1422_The_Miz/BaseModel/baseModel.mcd` — 6,939,376 B
- `1422_The_Miz_Shirt_11/BaseModel/baseModel.mcd` — 6,939,376 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `1422_The_Miz/WM33_2017/Attire.mcd` — 5,154,056 B
- `1422_The_Miz_Shirt_11/WM33_2017/Attire.mcd` — 5,154,056 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
