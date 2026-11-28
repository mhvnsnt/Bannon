# Pack 14 — Billy / Chuck / Rico 3-pack

**To:** LANDING lane (2fd05a4b) — conversion queue BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23
**Source:** archive.org item `billy-chuck-rico-2-k-26` — https://archive.org/download/billy-chuck-rico-2-k-26/Billy%2C%20Chuck%20%26%20Rico%202K26.rar

## Verification (on disk, lane (b)5)

- Staged: `/home/hatch/workspace/2k26-preextracted-hunt/downloads/web/Billy, Chuck & Rico 2K26.rar`
- Size: 80,756,072 B (metadata 80,756,072) — MATCH
- sha256: `3ebb48b962d196090c9138a87bca35505dea4660f427220c55f8a4b072957440` — MATCH
- Integrity test: OK (unrar t)
- Archive entries: 179 (21× (no ext), 1× .bk2, 2× .ctg, 82× .dds, 1× .hair_corr_ywa, 1× .hair_ywa, 1× .hpl, 54× .jmtl, 6× .mcd, 6× .mtls, 1× .other_corr_ywa, 1× .other_ywa, 1× .wem, 1× .ycl)
- Status: **VERIFIED**

## Stock base models -> LANDING queue

Wire as FRONT/DEFAULT where the stock base beats what's in hand (stock, not mods).

- `placeholder_183_A0/BaseModel/baseModel.mcd` — 8,234,056 B
- `placeholder_182_A0/BaseModel/baseModel.mcd` — 7,206,376 B
- `placeholder_184_A0/BaseModel/baseModel.mcd` — 6,820,648 B

## Attire .mcds in this pack -> ERA PROGRAM

Routed to the era program (see `handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used INSTEAD of rebuilding these looks. Listed here so the landing lane knows what else is in the pack.

- `placeholder_183_A0/183_Alt_Attire/183_Attire.mcd` — 2,151,604 B
- `placeholder_182_A0/182_Alt_Attire/182_Attire.mcd` — 1,747,976 B
- `placeholder_184_A0/184_Alt_Attire/184_Attire.mcd` — 2,961,536 B

## Conversion notes

- Extract with `unrar x` / `unzip` (RAR5 packs need real unrar — p7zip 16.02 lists RAR5 but cannot decompress it).
- Textures ship in-pack (.dds + .mtls/.jmtl); convert with the canonical mcd2glb pipeline (vector-strip + 8-influence skin repair as applicable).
- Mirrored-rest-frames rule: posed renders / clip verification go through the conjugation retarget against the universal 175-joint rig — never direct pose application on raw-converter GLBs.
