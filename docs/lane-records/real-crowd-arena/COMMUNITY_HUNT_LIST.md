# COMMUNITY HUNT LIST — 2K crowd bodies + textures

**For:** the parent agent (browser hunts). **From:** the real-crowd-arena
lane, 2026-11-21 ~01:00 EST.

## What we have vs what we need

HAVE (extracted from 2K26 bakedfile01.cak, verified on disk):
- ALL crowd definitions: AudienceDefs (Crowd00 + per-show) + all 44
  AudienceTextureParameters + LegacyActLookup + Prowlers defs.
- ONE body: C_00 (child) .mcd + .mtls — converted + rendered CLEAN with
  the fixed converter (`converted/C_00_fixed.glb`, `renders/C_00_fixed_front.png`).

NEED (all from 2K26 `Audience/`, all stuck in sparse-CAK holes):
- **13 body models:** M_00, M_01, M_02, M_03, M_04, M_05, M_06 (men),
  F_00, F_01, F_02, F_03 (women), C_01, C_02 (children) — each a `.mcd`
  + `.mtls` pair.
- **8 prop models:** board, Camera, CameraFlash (×2), FoamHand (×3),
  Mobile — `.mcd` + `.mtls`.
- **652 `.dds` textures** (3.4 GB): body/face colour + normal maps
  (names like `m_00_b0_color`, `c_00_h0_color`, `FoamHand_%02i_color`).

## Hunt targets (in order)

1. **AudienceLab 2K26 community** (ChucketCharls64) — the crowd editor.
   Its users work directly with the `Audience\` folder (the README says
   "Bake the folder that contains Audience"). Someone in that community
   may have shared the raw extracted Audience folder, or the tool's
   Discord/threads may link to one. NOTE: `.audiencelab` files alone are
   NOT what we need — those are crowd DEFS and we have all of them.
   We need the BODIES (.mcd) and TEXTURES (.dds).
   Also check ChucketCharls64's other tools (BoothLab 2K26 etc.) — same
   author, same community, may share file sources.
2. **PWM (ProWrestlingMods.io) + SmackTalks** — search: "crowd", "audience",
   "crowd mod", "audience mod", "crowd textures", "audience textures",
   "audience pack". Any mod that replaces/adds crowd members ships the
   body files. Free/public first; note Patreon-locked ones, don't buy.
3. **CAK-extraction communities** — Discord servers / Reddit (r/WWEGames,
   modding threads) where people share EXTRACTED 2K26 files. Search for
   "bakedfile01", "extracted 2K26", "2K26 files", "Audience folder".
4. **Older 2K games' Audience files (fallback)** — 2K25 / 2K24 / 2K22 /
   2K20 crowd bodies. Same system, likely same .mcd format (the cak20/cak
   readers cover 2K20–2K26). Any older Audience folder is a usable
   fallback for the 13 missing bodies — the defs say which bodies exist
   per game, and our converter handles the format. 2K19 does NOT have
   crowd people in its arena PACs (verified) — skip 2K19.
5. **CakeTools-AlphaPreview / AuroraForge communities** — the tool authors
   and users who extract CAKs; they may have full Audience extractions.

## Verification (before anything is called "found")

- A delivered `.mcd` must parse with the FIXED converter
  (`tools/mcd.py` in this workdir — section-aware `_parse_lods`) and
  produce 12 models ALL with indices + render clean (no triangle soup).
- A delivered `.dds` must open (not a stub) and its name must match a
  texture the `.mtls` files reference (e.g. `m_00_b0_color`).
- Stubs to reject: CakeTools-AlphaPreview's bakedfile06–09.cak are
  41,527 B stubs, not real CAKs. Any "Audience pack" under ~10 MB that
  claims to hold bodies is suspect (one body .mcd is ~400 KB–1 MB,
  textures are MBs each).

## If the community route fails

- Torrent completion: qBittorrent is still running on the Oracle VM
  (2 seeders) — re-run the Stage 1 extraction periodically; more pieces
  may land in the sparse CAKs. Re-check extractability first (the
  decompressor returns 0 bytes for holes).
- FitGirl unpack: needs ~115 GB disk — only after disk relief + Mars's word.
- 2K25/2K24/2K22/2K20 local/repo data: unchecked — the canon-sweep lane
  is hunting the same CAKs for canon models; coordinate, don't duplicate.
