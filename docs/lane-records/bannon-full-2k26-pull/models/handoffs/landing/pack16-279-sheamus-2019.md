# Pack 16 — Sheamus '10 (279)

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `279-sheamus-2019` — https://archive.org/download/279-sheamus-2019/279_Sheamus_2019.rar

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/279_Sheamus_2019.rar`
- Size: 43,528,079 B (metadata 43,528,079) — MATCH
- sha256: `dc84ab07d7af2f6d6e82f6b207edc9215fa7f06d2f655f799a762f8f6cd3b2e9` — MATCH
- Integrity test: OK (unrar t)
- Archive entries: 70 (8× (no ext), 1× .ctg, 32× .dds, 1× .hair_corr_ywa, 1× .hair_ywa, 1× .hpl, 17× .jmtl, 2× .mcd, 2× .mtls, 1× .other_corr_ywa, 1× .other_ywa, 1× .wdf, 1× .wem, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `279_Sheamus_2019/BaseModel/baseModel.mcd` — 7,121,496 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `279_Sheamus_2019/279_Default_Attire/279_Attire.mcd` — 4,404,092 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
