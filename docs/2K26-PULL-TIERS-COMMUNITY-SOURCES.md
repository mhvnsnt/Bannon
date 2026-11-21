# 2K26 Pull Tiers — Community Sources

**Lane:** bannon-2k26-boltin/pull-tiers · **Date:** 2026-11-20

Per Mars's standing directive (2026-11-20 ~22:13): pull in fully already-decomped /
recomped / decrypted / extracted community work FIRST, always. This file records
every community source used, what it provided, what was hand-decoded anyway (and
why), and what was sought but not found — so nobody re-searches.

## Sources used

| Source | What it provided |
|---|---|
| **AuroraForge NT100 Animation Toolchain 2.1.14** (source zips in `~/workspace/bannon-2k26-clip-link/aurora/`) | `jsfb-append-lib.js` — FlatBuffers reader, basis of this lane's generic walker; `sdb-2k26.js` — Sdb codec ported from SDBEditor 2.0.6 (tried on 2K26 ENG.sdb, failed — see Tier 1 blocker); `entrance-list-inspect.js`, `entrance-motion-table.js`, `victory-list.js` — structural readers for the entrance/victory tables; 2K25 appenders with measured schemas (incl. `append-2k25-teams-entry.js` — TeamsTable schema, cites "CakeView oracle bake"; charprofile/charmoveset/entrance/victory appenders). Aurora tools are deliberately semantics-free (raw fields, no labels). |
| **Aurora CAK Foundry** (source on VM at `/data/2k/tools/cak-src/`; GitHub repo `davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool` returns 404) | `cak-reader.js` (KNOWN_KEYS incl. bf03 `0xff049eb2`; `decodePairs`), `cak-v99-key.js` (ChaCha20/SFMT/CRC32C/FNV key derivation — `deriveArchiveKeyV99("bakedfile03.cak")` verified = `0xff049eb2`), `AuroraCakHelper/Program.cs` (`RecoverPayload` first-256-bytes + `DerivePayloadKey` + Oodle decompress). Used to test (and rule out) CAK-layer explanations for the Sdb encryption. Saved copies in lane workdir `community/`. |
| **SDBEditor** (PWMods/SDB-Editor, GitHub, C#, updated 2025-06-02, no releases; fork SixZzRipZz/SDB-Editor v1.90, 2024-08-01) | `SDBHandler.cs` (42 KB, saved) confirms the raw-header Sdb format (u32 tag 0x100 = mangled, u32 count, 12-byte records) + per-record rolling-XOR demangle. Used to confirm 2K26's files do NOT match the raw format (whole-file outer encryption). No `StringTransform` handler in this version — 2.0.6 (referenced by Aurora) not found openly. Saved: `SDBHandler.cs`, `SdbFunctionEntryMapper.cs`, `MetadataHandler.cs`. |
| **PortIT / BakeIT.Core** (isMrSUL/PortIT, GitHub, public, updated 2026-11-12) | `CakeSource.cs` identifies bf51/80 = high-res textures, bf61/100 = smaller textures, overlay rule (higher CAK wins; 03 updates 01, 100 updates 61). Used for Tier 4 plan CAK identification. Tree check found NO sdb/jsfb/table decoders (only `app/EngineNet/Port/Entrance.cs` for SvR 2011) — content identification only. |
| **AnimIT** (isMrSUL/AnimIT) | 2K26 `.clips` decoder — noted, not this stream's area. |
| **Coverage stream** (`docs/2K26-COVERAGE.md` on PR #194, branch `muse/2k26-boltin-coverage`) | Tier 4 numbers: 7 unknown CAKs, 95.94 GB stored, bf90/bf00 catalogues. Saved to lane workdir `community/2K26-COVERAGE.md`. |
| **PR #174 sweep** (branch `muse/2k26-everything-sweep`) | Reference data for joins: 80 CaeAdvanced motion IDs, 286 non-move motion IDs, 225 titantron slugs, 255 charId→name map; brick pattern (IIFE, `__DATA_JSON__`, kill switch, status(), menu-only panel). |
| **Movesets lane** (`~/workspace/bannon-2k26-movesets/out/`) | Profile charIds (922) + CharProfileTable/CharMoveSetDataTable decodes — hashes matched exactly, so this lane did NOT re-decode them. |

## Hand-decoded (no community equivalent — stated plainly)

- **The semantic interpretation of the Tier 0 / Tier 2–3 tables** from Aurora's
  structural readers: field meanings were derived by cross-file joins (charId
  hit rates, row-key overlaps, name↔slug matches) and value distributions.
  No community source publishes field-level schemas for EntranceListData,
  VictoryListData, MatchCreatorTables, UniverseData, or stars.jsfb beyond
  Aurora's structural readers + the 2K25 appenders.
- **The generic jsfb walker** (`tools/2k26-pull-tiers/jsfb-walk.js`) — built on
  Aurora's `jsfb-append-lib` reader, but the recursive classification
  (string / vector-of-tables / vector-of-scalars / nested table / scalar) and
  the candidate-capping that made 27 MB of output from 370 MB are this lane's.
- **The Tier 1 negative result** — the Sdb outer-encryption finding comes from
  testing every available community decoder against the real 2K26 files and
  documenting each failure (see `docs/2K26-PULL-TIERS.md` Tier 1).

## Sought but NOT found (do not re-search)

- No open 2K26 .sdb outer-layer decrypt.
- No published decoded 2K26 string dumps (ID-keyed) — web search found only
  press move-name lists (Operation Sports 198 new moves, patch notes).
- No open .jsfb table-schema docs for EntranceListData / VictoryListData /
  MatchCreatorTables / UniverseData / stars beyond Aurora's structural readers +
  2K25 appenders.
- GitHub code search rate-limited (HTTP 403) after 5 queries — do not retry the
  search API within the hour. Partial results: EntranceListData = irrelevant
  property-management code only; VictoryListData jsfb = 0; CharProfileTable =
  1 hit (PWMods/SDB-Editor MainWindow.xaml.cs); TeamsTable = irrelevant;
  SuperStarTronSetup = 0; UniverseData / MatchCreatorTables / 2k26-decoded-strings
  queries FAILED on the rate limit. GitHub repo search worked:
  `wwemods/wwemods.github.io` (mods hub), PWMods/SDB-Editor, SixZzRipZz/SDB-Editor.
- Tribute 26 / CakeView / SoundFactory are Patreon-closed. FTribTool.exe is not
  in the foundry source package.
