# 2K26 Extraction — Report

Date: 2026-11-21. Lane: 2K26 extraction (moveset creator gaps). Workdir: `~/workspace/2k26-extraction/`.

## Verdict

- **Arena half — DONE.** 39 verified 2K26 arena GLBs (48.8 MB, 313 meshes, 516,109 tris), already converted by the arena lane from `.mcd` sources. Two proof renders delivered (FleetCenter exterior — clean; arena floor — loads, coplanar-decal z-fighting noted), plus a partial interior bowl shot (v3 — tiers and aisles readable, cluttered by untextured trusses).
- **Layout half — BLOCKED on source bytes, not on tooling.** The 13 real create_moveset `.jsfb` files exist only inside `bakedfile01.cak` (and `bakedfile03.cak`), both ~87% holes at exactly the offsets where these files live. No pre-extracted copy exists anywhere we can reach (GitHub, web, workspace, modding community). The surgical torrent download (one 8 MB piece holds all 13 files) ran 45 minutes with **0 peers** — the swarm is dead. The extraction + parse pipeline is fully staged and proven; the moment real bytes exist, the geometry table follows in under an hour. Fallbacks ranked below.

Nothing was wired into the creator and nothing was deployed, per the brief.

## The 13 create_moveset layout files

Catalog: `bakedfile01-catalog.json.gz` (41,298 entries). All live under `UI/Projects/2K21_CREATE/create_moveset/`, IDs 38592–38604, all `compressed=true, protected=true`. File offsets 4,218,862,353–4,219,486,734 — a ~700 KB stored cluster.

| file | id | offset | stored | expanded |
|---|---|---|---|---|
| CAM_ai_attributes.jsfb | 38592 | 4218862353 | 15938 | 92368 |
| CAM_attributes.jsfb | 38593 | 4218878291 | 49709 | 538384 |
| moveset_ai_select.jsfb | 38594 | 4218928000 | 79233 | 850104 |
| moveset_combo_select.jsfb | 38595 | 4219007233 | 36949 | 362624 |
| moveset_copy_from_superstar.jsfb | 38596 | 4219044182 | 28664 | 364424 |
| moveset_help.jsfb | 38597 | 4219072846 | 8564 | 72592 |
| moveset_mainmenu_combo.jsfb | 38598 | 4219081410 | 119100 | 1287824 |
| moveset_mainmenu.jsfb | 38599 | 4219200510 | 88206 | 1052040 |
| moveset_practice_match_options.jsfb | 38600 | 4219288716 | 19018 | 170704 |
| moveset_preview_moves.jsfb | 38601 | 4219307734 | 9064 | 35792 |
| moveset_superstar_nameplate_placement.jsfb | 38602 | 4219316798 | 2789 | 7528 |
| moveset_swap_moves_replace.jsfb | 38603 | 4219319587 | 101596 | 1115752 |
| moveset_swap_moves_select.jsfb | 38604 | 4219421183 | 65551 | 562168 |

Selection JSON for the extractor: `moveset13-selection.json` (this workdir).

## What was tried for the .jsfb files

1. **Pre-extracted search (decrypted-first, per Mars's directive).** GitHub code search for `moveset_mainmenu`: 0 hits. Web search: only tools (Aurora CAK Foundry v1.7.5, 2KLive/Genesis, SmackTalks tutorials) — no extracted `.jsfb` files anywhere. Workspace inventory: 844 `.jsfb` files total; the moveset-named ones are all DATA files (`CharMoveSetDataTable`, `MoveSetPatch`, `MoveSetComboLinkersTable`, `InvalidMovesetMoves`, `CAMoveSet_Blocker`), not layouts. Consistent with the CROWD SOURCES finding: the community shares tools + definitions, not extracted game files.
2. **Local CAK probe.** `bakedfile01.cak`: 4,316,569,388 B apparent / 545,521,664 B disk (12.6%). Offsets 1G/2G/3G/4G all zeros. All 13 file offsets probed zero. `bakedfile03.cak` copies also all zeros. Extraction from either local CAK is impossible without completing those regions.
3. **Surgical torrent download (the key attempt).** All 13 files fit in ONE torrent piece — **piece 3088** of the GameDrive torrent (`/data/2k/torrents/wwe2k26-gamedrive.torrent`, 137.8 GB total, 16,429 × 8 MB pieces; DHT-only, no announce/trackers/webseeds). Only 8 MB needed, not 3.6 GB. Method: sparse copy of bf01 to `/dev/shm/2k26` (521 MB real), `python3-libtorrent` 2.0.10.0, all piece priorities 0 except 3088 = 7, DHT + 3 public trackers added. Ran 45 min (12:01–12:46 UTC 2026-11-21): **0 peers, 0 KB/s the entire run — TIMEOUT, `have_piece: False`.**
4. **Swarm-death verification (not a network problem).** DHT proven working on the VM: standalone test reached 109 DHT nodes in 2 min. The running qBittorrent (both instances) also shows 0 connections across all its torrents. iptables/OCI allow outbound UDP + replies. The 2 seeders noted 2026-11-20 ~12:41 are gone. Two independent clients agree: dead swarm.
5. **Cleanup.** `/dev/shm/2k26` removed after the timeout (7.1G free). `get_piece.py` + `piece3088.log` saved in this workdir for a future retry.

## Fallbacks for the .jsfb files (ranked)

1. **DepotDownloader from Mars's Steam (best).** Mars owns 2K26 on Steam. DepotDownloader with `-filelist` can fetch ONLY `bakedfile01.cak` (4.3 GB) — fits in `/dev/shm` (7.1G free) or on the VM disk. Needs Mars's Steam auth (parent-level ask). Binary already at `~/workspace/depotdownloader/DepotDownloader`. Runs on the Oracle VM (direct internet; Steam doesn't work from this VM).
2. **FitGirl unpack after disk relief.** The 3 FitGirl bins are complete (fg-02 MD5 matches published hash — do NOT re-download). Unpacking needs ~115G free + `unarc` (not installed; 7z + unrar present). Blocked until the Google Drive move clears `/data/2k` off the VM (OAuth lane running, needs Mars's phone approval).
3. **Community ask.** The 13 files are ~700 KB stored / ~6.6 MB expanded — anyone with the game + CakeView extracts them in minutes. Ask-leads: TRIBUTE Discord (1255082425600442438), GORILLA Discord. **Mars's call** (per the CROWD SOURCES precedent — asks are his decision).
4. **Re-run the piece download later.** Seeders may return. `get_piece.py` is ready; re-run needs the sparse cak copy in `/dev/shm/2k26` + the torrent (both paths in the script). Cheap lottery ticket, no evidence it pays off.

## Extraction + parse pipeline (ready, proven)

- **Extractor:** `/data/2k/tools/cak-extract-plan.js` (node, builds AuroraCakHelper request batches from the catalog) + `AuroraCakHelper.exe` (62 MB, under Wine — Wine + Node v22 installed on the VM) + `oo2core_9_win64.dll`. The 2026-11-20 attempt failed only because payload regions were zeros ("decompressor returned 0 bytes"); the catalog region opens fine (41,298 files listed). With real bytes at the 13 offsets, the same pipeline works — it reads only the catalog + each file's payload span, so a sparse file with real bytes there suffices.
- **Parser:** `jsfb_fields.py` (this workdir) — field-level FlatBuffers dumper (f32/i32/u32 + string/vector per field). Proven on `CAS_Screens.jsfb` (199 entries; structure = trees of offset references, geometry floats live in nested tables) and on `ArenaDefinition_00023.jsfb`. A float histogram of CAS_Screens shows real pixel-range values (105.88, 180.0, 255.0, 270.0, 1019.94, 1723.98) and normalized values (0.05, 0.1, 0.15, 0.2, 0.25) — geometry floats exist in these files; the recursive walk attributes them to components once the real moveset files land.
- **Estimated time from real bytes to geometry table:** under 1 hour (extract ~5 min, parse + correlate against MEASURED_GEOMETRY.md ~30–45 min).

## Arena GLBs — delivered

Source: `~/workspace/bannon-2k26-models/converted/arena/` — 39 files, 48,752,844 B, 313 meshes, 516,109 tris. Converted by the arena lane from `.mcd` sources in `~/workspace/bannon-2k26-models/mcd-pull/all/` (809 MB, organized by bakedfile + path). 2K26 has NO single arstadium/arfloor mesh — the arena is modular (arena-creator parts). Full inventory: `arena-glb-inventory.txt` (this workdir).

| part | file | meshes | tris | notes |
|---|---|---|---|---|
| Stadium shell | fleetcenter_new__bakedfile01.glb | 71 | 140,780 | 15.5 MB, 111×156×46 m. bf03 variant also exists (17.1 MB, 151,208 tris) |
| Arena floor | floor__bakedfile01.glb | 15 | 1,197 | coplanar decal planes z-fight in flat render; needs polygon offset in-engine |
| Ceiling lighting | modern_ceiling_lighting__bakedfile01.glb | 13 | 74,928 | 5.8 MB lighting rig |
| Fence | fence__bakedfile01.glb | 7 | 37,102 | 3.5 MB |
| Barricades | barricade_modern_led__bakedfile01.glb | 24 | 48,448 | 2.8 MB (ring lane's boundary) |
| Walls | wall_l / wall_r__bakedfile01.glb | 4 + 4 | 4,776 each | |
| Titantron | titantron__bakedfile01.glb | 4 | 364 | |
| Header | header__bakedfile01.glb | 21 | 8,784 | |
| Curtain | curtain__bakedfile01.glb | 5 | 10,872 | |
| Chairs | arena_chair / stadium_chair | 4 + 3 | 632 / 212 | |
| Lights | light_00–22 (8 files) | 1 each | 360–1,244 | |
| Banners/signs | fleet_center banners, wmmr26_sign_01, fleetcenter_ads | — | — | |
| Ring parts (ring lane) | ring_mat, floor_mattress, apron01, led_apron, rope, turnbuckle, turnbuckle_cover, corner_post, led_corner_post, barricades | — | — | this lane owns stadium/floor/chairs/walls/titantron/header/curtain/fence/lighting/banners/signs |

**Boundary with the ring lane:** ring lane owns ring_mat, floor_mattress, apron, led_apron, rope, turnbuckle, corner_post, barricades. This lane owns stadium shell, arena floor, chairs, walls, titantron, header, curtain, fence, ceiling lighting, lights, banners, signs.

**Caveats:** GLBs are untextured (flat white in renders; `.tex` textures not pulled yet — a follow-up). The bf01 vs bf03 `fleetcenter_new` difference (140,780 vs 151,208 tris) is unexplained — likely a different arena configuration or LOD; the ring lane should pick per arena.

## Arena assembly data (bonus)

- **32 ArenaDefinition files** pulled from the VM (`/data/2k/extracted/2k26-subsets/bakedfile03/Environment/ArenaDefs/`) to `arena-defs/` (128 KB). Structure decoded: each is a part-ID list — e.g. `ArenaDefinition_00023` (Survivor Series '98, per the matching `Arena/Commonness/00023_Survivor_Series98/` dir) has 16 entries; field f0 = part ID (7194–9219), f5 = asset-name hash. No placement coordinates here — placement comes from the parts themselves or the `Commonness/.../groups.jsfb` files.
- **Stadium `.jsfb` definitions** exist in the bf01 subset (`Arena/Stadium/MSG`, `NXT_2_0`, `MetLifeStadium_*`, plus `Arena/Commonness/...` groups.jsfb + Wall files and `PartsSameCategoryInfo`/`PartsPerformanceInfo` files). Not pulled — the ring lane / arena coordinator can take them from the VM subsets.
- **Follow-up:** mapping ArenaDefinition part IDs → `.mcd` filenames needs the catalog join (IDs don't appear in `mcd-pull` filenames). Relevant to Mars's 2026-11-21 ~07:41 BOOK ARENAS ORDER (all create-an-arena pieces for AWE/JPCW/NWC + shows).

## Proof renders

`renders/` (Blender 4.0.2 EEVEE, 1024×768; Blender installed this session, AGENTS.md env fixes used):

| shot | file | verdict |
|---|---|---|
| FleetCenter exterior | `fleetcenter_new.png` (817 KB) | CLEAN — reads as a multi-tier stadium shell, roof + tiered decks + entrances. Proves the GLB loads and is the real 2K26 stadium. |
| Arena floor | `floor.png` (808 KB) | LOADS — flat arena floor slab, correct shape. Heavy z-fighting stripes from coplanar decal planes (in-engine fix: polygon offset / depth bias). |
| FleetCenter interior v2 | `fleetcenter_interior.png` (949 KB) | FAILED — camera placed inside the tier structure; abstract shards, unreadable. |
| FleetCenter interior v3 | `fleetcenter_interior3.png` (1.0 MB) | PARTIAL — camera at bowl center (0,0,11.4 m) looking down the long axis. Now reads as a stadium bowl interior: seating tiers receding both sides, stair aisles, far end visible. Still cluttered by untextured roof trusses/catwalks crossing the frame (camera sits up in the truss zone; a ringside-height ~2 m camera would be cleaner). Usable as secondary proof; the exterior shot stays the primary proof. |

Note: the first interior attempt (v1) was byte-identical to the exterior — the sed/python edit silently failed to match the actual script lines. The v2 script was verified line-by-line before launching; v3 likewise.

## Files in this workdir

- `REPORT.md` — this file.
- `moveset13-selection.json` — the 13 files' exact catalog paths for the extractor.
- `get_piece.py` + `piece3088.log` — the surgical torrent downloader + its full 45-min log (0 peers).
- `jsfb_fields.py` — field-level `.jsfb` dumper (proven on CAS_Screens + ArenaDefinition).
- `render_arena.py` / `render_arena_interior.py` — Blender proof-render scripts (exterior + interior variants).
- `run-render.sh` / `run-render-interior*.sh` — detached render launchers.
- `arena-glb-inventory.txt` — all 39 GLBs with sizes/meshes/tris.
- `arena-defs/` — 32 ArenaDefinition `.jsfb` files (128 KB).
- `renders/` — proof PNGs + Blender logs.

## Still missing

1. **The 13 `.jsfb` layout files** — blocked on source bytes (swarm dead). Fallbacks ranked above; DepotDownloader with Mars's Steam auth is the fastest path (4.3 GB single-file fetch).
2. **The geometry table** — cannot be built without the files. The measured screenshot numbers in `MEASURED_GEOMETRY.md` stand as the fallback; v8 proceeds from those.
3. **Arena textures** — GLBs are untextured; `.tex` pulls are a follow-up (the creator's 2K19 arena uses `texmap2k.json`; 2K26 needs the same treatment).
4. **Part-ID → `.mcd` mapping** for ArenaDefinition assembly — catalog join, follow-up for the ring lane / arena coordinator.
