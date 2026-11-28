# Pack 10 — Jeff Hardy — SummerSlam '09 (112)

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `summer-slam-09-jeff-hardy` — https://archive.org/download/summer-slam-09-jeff-hardy/Summer%20Slam%20%2709%20Jeff%20Hardy.zip

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/Summer Slam '09 Jeff Hardy.zip`
- Size: 52,964,894 B (metadata 52,964,894) — MATCH
- sha256: `9600ccddc559c2ab31b3a06d859aaf5ffb96c17ce7675617c6ac04f8efb0ae27` — MATCH
- Integrity test: OK (unzip -t)
- Archive entries: 70 (14× (no ext), 32× .dds, 17× .jmtl, 3× .mcd, 3× .mtls, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `Summer Slam '09 Jeff Hardy/Characters/112_Jeff_Hardy/BaseModel/baseModel.mcd` — 6,769,816 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `Summer Slam '09 Jeff Hardy/Characters/112_Jeff_Hardy/Default_Attire/Attire.mcd` — 7,838,840 B
- `Summer Slam '09 Jeff Hardy/Props/3029_JeffHardy_Shirt/3029_JeffHardy_Shirt.mcd` — 478,836 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
