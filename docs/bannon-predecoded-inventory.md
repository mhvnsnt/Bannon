# Bannon — already-decoded / already-extracted inventory (in hand, 2026-11-22)

Owner direction (2026-11-22): get all the already-decoded stuff; stop doing things from scratch.
Method: read-only. Live GitHub API checks on `mhvnsnt/Bannon` branch `muse/web-upgrade`
plus `ls`/`du`/`file`/zip-listing on `~/workspace/`. No extraction, no cloning, no builds
in this pass. Numbers marked **verified-live** were counted in this pass; numbers marked
**per prior doc** are quoted from a named workspace doc / repo doc and were NOT re-audited here.

## Head discrepancy — read first

- Task brief said Bannon main head `eb352e4` / `muse/web-upgrade`.
- Live check in this pass: `muse/web-upgrade` head is **`3e65f2ab738e2092cc42db92bf7c7c60ca4258ad`**
  — "Merge pull request #385 … 2K26 full model audit — wave 2", 2026-11-22T21:10:53Z.
  (PRs #384, #383, #381 also merged since `eb352e4`.)
- Consequence: counts below are at `3e65f2ab`, not `eb352e4`. Two counts moved vs the
  workspace docs written at `eb352e4` — see §1 (clips: 99 files / 67.8 MiB, not 97 / 71.1 MB)
  and §9 (branding PNGs on disk: 127, not 97). Do not quote the old numbers as current.

## Summary table

| # | What it is | Where it lives | Size (verified) | Wired into Bannon? |
|---|---|---|---|---|
| 1 | 2K26 AnimIT-decoded clips (per-clip JSON, 60 fps, 166-joint) | Bannon `assets/moves/2k26/clips-animit/` | **99 JSON files, 71,130,093 B (67.8 MiB)** — verified-live | Partial: only the chop (clip 4662) + stance (frame 0 of chop) plays in a live match via BANNON_K26 AUTO (PR #353, merged). The other 98 sit as data. |
| 2 | 2K26 clip/move selection + maps (932 verified moves, 4,829 clip records, 26 banks) | Bannon `assets/moves/2k26/` (`animit-clip-map.json`, `animit-move-map.json`, `animit-motion-map.json`, `move-clip-linkage.json`, `clip-catalog.json`, `adefs-catalog.json`, `k26-baked-manifest.json`, `k26-clip-roles.json`, etc.) | 15 entries; largest files 4.8 MB, 4.8 MB, 4.0 MB, 3.5 MB, 2.1 MB, 1.6 MB (verified-live, top-level only) | Selection only — 4,779 of 4,829 clips NOT yet decoded (per prior doc). Maps are referenced by `src/data/clipAnim2k26.ts` / `moveClipLink2k26.ts`; clips themselves are not all loaded. |
| 3 | 2K26 coverage base (mapped / extracted / decoded) | Bannon `docs/2K26-COVERAGE.md` (v1.06, 2026-11-20, 24,039 B on branch) + `docs/research/vm-sweep-2026-11-21/2k26-raw-push/` (MANIFEST.tsv 1,426,704 B, PIECES.sha256, file lists) | Per prior doc: **52,119 files / 60.71 GB mapped, 7,100 files / 2.90 GB extracted, ~0.36 GB decoded** | The raw-push manifests are in-repo; the bulk raw files themselves live on the VM push lane, not in this workspace. Decoded outputs that ARE in-repo are items 1–2, 5–7. |
| 4 | AnimIT K26 decoder (vendored) | Bannon `tools/2k26-clips-animit/` — `K26Decode/` (K26 decoder .cs, `Program.cs`, `.csproj`), `pull-animit-bf03.sh`, `fk_verify.py`, `build_landing_set.py`, `selection-animit-bf03.json` (375 B) | 8 entries (verified-live) | Yes, as a tool: this is the decoder that produced item 1. MIT, isMrSUL/AnimIT, commit `0fb2c28`, release 2.1.0 (per prior doc). Note: `selection-all-verified.json` (932 moves) was NOT in this directory on this branch — it is cited in workspace docs as under `tools/2k26-clips-animit/`; not found in the live 8-entry listing. Verify its location before citing that path. |
| 5 | 2K26 SDB / tables / model audits (decoded data) | Bannon `assets/data/` — `wwe2k26-char-profiles.json` (2,041,579 B), `wwe2k26-gameplay-params.json` (897,251 B), `wwe2k26-logos.json` (914,940 B), `wwe2k26-movies.json`, `wwe2k26-props.json`, `wwe2k26-belts.json`, `wwe2k26-costumes.json`, `wwe2k26-sdb/` (dir), `2k26-model-audit-w1.json` (1,171,788 B), `2k26-model-audit-w2.json` (1,471,777 B), `wwe2k26-tier23-tables.json`, `wwe2k26-arena-definitions.json`, `weapons-2k26.json` | 24 top-level entries, 8,983,839 B of files (verified-live, top-level only) | Data in repo; wired via `src/data/` (e.g. `caw2k26-parts.ts` 1,284,417 B, `model_sources.json` 434,931 B). Wave-2 audit merged as PR #385 (504 of 937 charIds named, per its commit message). |
| 6 | 2K26 ring-kit GLBs (real geometry + textures, from bakedfile01.cak) | Bannon `assets/reference/wwe2k26/glb/arena/` — mirrored in workspace at `~/workspace/bannon-actual-arenas/glb/` (25 GLBs, 70 MB on disk) | Workspace copy: 25 files, 70 MB. Largest: `barricade_modern_led.glb` 11 MB, `arceilinglight00007.glb` 9.5 MB, `arstadium00022/29.glb` 7.6 MB each, `ring_mat.glb` 5.0 MB (verified-live) | **Yes — wired.** Loaded by `tools/ring/BANNON_RING_2K.html` as the default ring in every arena (per `bannon-actual-arenas/INVENTORY.md`). Also `assets/ring/bannon_ring.glb` (817,952 B) in repo. 3 normal maps missing (corner post, turnbuckle, shared GI-proxy) — recorded, not faked. |
| 7 | 2K26 arena profiles (37, data only — NO geometry/textures) | Bannon `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` — workspace copy `~/workspace/bannon-actual-arenas/arenaprofiles-2k26.json` (93 KB) | 37 profiles (verified-live by JSON parse: `profiles` list length 37) | Data only; renders through Bannon's procedural arena / mapped 2K19 GLBs, driven by profile fields. Packs: FREE PACK byRev 7, ERAS 26 V4 24, WM42 by MF 4, JCW Lunacy, GM Construct (per actual-arenas INVENTORY.md). |
| 8 | 2K19 arena GLBs (geometry only, NO textures) | Workspace `~/workspace/bannon-actual-arenas/glb/` — `arstadium00029/22/11.glb`, `arfloor00062.glb`, `arentrance00105/00018.glb`, `arceilinglight00007.glb`, `arledapron05.glb` (8 files, part of the 25 above) | See §6 sizes; RAW shell 7.9 MB, 162,604 tris (per actual-arenas INVENTORY.md) | Rendered/verified as grey geometry (24 PNG renders in `~/workspace/bannon-actual-arenas/renders/`, 5.9 MB, 24 files). Boot arena RAW_2K = arstadium00029 + arfloor00062 = 240,984 tris. Not coloured — anyone showing them in colour is inventing it. |
| 9 | Bannon brand images (generated, Bannon canon, no WWE/AAA/IMPACT branding) | `~/workspace/bannon-branding/` — 17 brand dirs | **229 files, 262 MB: 127 PNGs + 101 JSON sidecars + INDEX.md** (verified-live by `find`) | **Not wired** — image packs sitting in workspace, not in the repo. Discrepancy: `INDEX.md` says 97/340 (2026-11-22, rate-limit stopped); disk now holds 127 PNGs. Use the disk count (127) as current; the 97 figure is stale. No brand complete (target 20 × 17 = 340). STICKUP only 1/20 per INDEX. |
| 10 | 2K26 announce-table props (from the files, not guessed) | `~/workspace/bannon-2k26-announce-table/` — `extract_props.txt` (317 KB, 4,992 files, `[01]` = bakedfile01, copy of repo `tools/2k26-everything-sweep/extracts/extract_props.txt`) + `announce-table-measurements.md` | 332 KB total (verified-live) | Measurements in hand; table is props `Props/0006_Announcer_Table/` (`.mcd` 534,088 B) + `0007_Announcer_Table_Cover/` (112,928 B), Havok `.hkt` files. Real-world size still being pinned down — see `bannon-branding-measurements.md` §1/§4/§6. Not yet a placed in-engine prop (no placement verified). |
| 11 | 2K19 moves + entrance packs (split archives, in repo) | Bannon `assets/2k19-packs/` — `entrance-orig.zip` 23 × 25 MB parts, `wwe2k19-entrance-pack.tar.gz` 8 parts, `wwe2k19-moves-pack.tar.gz` 5 parts, plus `entrance/` + `moves/` dirs | Top-level files 865,752,997 B (verified-live); 45 top-level entries | In repo as split parts with SHA manifests + reassembly docs. `assets/moves/2k19/` has `motion-manifest.json` (582,063 B) + `FILES-SHA256.txt` (193,352 B). Decoded-use status: 973 clips + 279 YANM cited in workspace docs (not re-counted here). |
| 12 | VPW2 movesets (101 wrestlers) | Bannon `assets/moves/vpw2/` | **102 entries, 20,852,218 B** (verified-live) — README + 101 wrestler JSONs (~137–141 KB each) | In repo as data. Workspace docs cite VPW2 as 14,118 moves / 10,765 linked / 6,291 clips, PR #128 open (not re-counted here). Not yet wired as playable moves (no live-match evidence). |
| 13 | No Mercy / AKI clips | Bannon `assets/moves/no-mercy/clips/` — **499 JSON files, 12,081,265 B** (verified-live); `assets/moves/clips/` — **≥1,000 entries, ≥196,642,217 B in the first 1,000 listed (API listing caps at 1,000 — true total is ≥ that, not verified)**; `assets/moves/nm/` — `clips-manifest.json` (3,159,450 B), `moves-enriched.json`, `move-damage.json`, `moves.json` (7 entries, 7,254,230 B) | See sizes left | In repo as data. `assets/moves/no-mercy/already-wired.json` (14,518 B) exists — that file's name claims some wiring; its contents were not read in this pass, so do not quote a wired count from it. |
| 14 | WMXIX decoded material | Bannon `assets/moves/` — `wmxix-clip-index.json` (78,176 B), `wmxix-wprm-decode.json` (430,220 B), `wmxix-atr-events.json` (242,384 B), `wmxix-mpc-index.json`, `wmxix-specials-99.json`, `wmxix-samples/` (7 JSONs, 1,017,770 B); `assets/stages/wmxix/` (4 entries: ARENA-MAP.md, TEX-MANIFEST.txt, `obj/`, `textures/`); `assets/models/wmxix/` (EXTRACTION-MANIFEST.txt + `wrestlers/`). Western Heart `teardown/wwe-wrestlemania-xix/` — 28 entries, 508,969 B of docs (YANM format docs, `atr_all_events.json`, `aki_to_tekken3_v1.json`, solved wrestler OBJs) | Verified-live (directory listings) | Decoded indexes in repo; WMXIX clips are data, not live-match wired (no evidence). WH teardown is the decode source. |
| 15 | KoC2 (King of Colosseum 2) | Bannon `assets/moves/` — `koc2-moveset-slots.json`, `koc2-roster.json` (24,723 B), `koc2-systems.json`, `koc2-text-data.json`; `assets/moves/vpw2-koc2/` — `move_library.json` (1,764,807 B), `crossref.json`, `source_clip_map.json` (475,028 B), `koc2/` dir; `assets/models/koc2/` — 5 GLBs (`masato_iida_hashimoto`, `raja_ascendant_blue_krishna`, `ryuji_tatsu_tenryu`, `shaolin_shadow_nakajima`, `slick_willy_inoue`) + roster JSONs (13 entries, 2,335,875 B) | Verified-live (directory listings) | Data + 5 GLBs in repo. No live-match wiring evidence. |
| 16 | Def Jam (Vendetta / FFNY) decoded | Bannon `assets/moves/def-jam/` — `EAGL-FORMAT-SPEC.md` (41,542 B), `INDEX-models.csv` (367,404 B), `INDEX-motion.csv`, `ANIMATION-FINDINGS.md`, `TEARDOWN.md`, `motion/` subdirs; `assets/moves/def-jam-waza-index.json` (85,768 B). Workspace `~/workspace/bannon-rings-6-8/source/defjam-face-club-six-sides/` — `model.arena` (2,774,816 B) + `arena.json` (6 sides, rope distance 35 dm, mat height 10.5 dm) + 2 textures + screenshots (4.6 MB total) | Verified-live | Format spec + indexes in repo; `model.arena` binary NOT yet converted to GLB (parameters were used to build the Face Club GLBs in item 17). Def Jam recomp itself is in `~/workspace/bannon-mods/def-jam-vendetta-recomp-main.zip` (48.9 MB, 459 entries) and extracted at `~/workspace/bannon-mods/def-jam-vendetta-recomp-master/` (3.2 MB, `standard/` + `overrides/vendetta_ring.cpp/.h`). |
| 17 | Six-sided + eight-sided rings (built, verified GLBs) | `~/workspace/bannon-rings-6-8/glb/` — 7 GLBs, 1.2 MB: `sixsided_aaa/impact/bannon.glb` (97 KB each), `faceclub_ring.glb` (97 KB), `faceclub_arena.glb` (607 KB), `eightsided_ring.glb` (126 KB), `eightsided_cage.glb` (76 KB). Renders: 14 PNGs in `renders/` (1.1 MB). Wiring: `wiring/BANNON_RING_NSIDED.html` + `wiring/arenas/*.json` + `wiring/patches/*.patch` (7 patches) | 121 MB total dir (dominated by decoded TNA textures, item 18) | **NOT wired into Bannon** — stated in `bannon-rings-6-8/INVENTORY.md` §5. GLBs verified (tri counts match renders: 864/864/864/1,140/660). The ChucketCharls64 2K26 six-sided mod itself was NOT bought/downloaded (Patreon $5/mo, paywalled) — these GLBs are the another-way build. |
| 18 | TNA Impact! PS2 — WAD decoded, TIM textures decoded, PHM located (not decoded) | `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/` — 36 RAR parts (3,516,743,481 B, SHA-256 `edc27224…` verified 36/36), reassembled RAR (3.3 GB), extracted ISO (3,780,509,696 B; 981 files, 3,755,382,069 B). Decoded outputs in `~/workspace/bannon-rings-6-8/`: `tim/` — **160 PNGs, 12 MB** (all 7 venues' ring textures, PSMT8 + CLUT, PCSX2 swizzle, visually verified); `phm/` — **14 raw PHM binaries, 10 MB** (7 arena PHMs 0.96–1.8 MB + 7 turnbuckle PHMs 15–24 KB); `tools/wad_parse.py` + `tools/tim_decode.py` + 7 `*_entries.tsv` | Staging total 14 GB on disk (verified-live `du`) | **NOT in Bannon yet, and NOT geometry yet.** Bannon PR #382 is DRAFT, text files only (`teardown/tna-impact/README.md`, MANIFEST, PIECES.sha256, scripts) — the 36 binary pieces cannot be pushed from this sandbox (no git auth; snapshot push is text-only, 16 MiB max). PHM vertex/index encoding is NOT decoded — that is the blocker for TNA ring geometry. WH source: PR #1818 (open, branch `muse/vm-sweep-tna-2026-11-21`, 39 entries, 3,516,748,286 B of parts + manifests — verified-live). |
| 19 | 2K26 character models (stock, per-char dirs) | Bannon `assets/models/2k26/` — **189 entries** (verified-live): ~180 character dirs + `index.json`, `wave2-index.json`, `wave3a–j-index.json`, `roster-meta-*.json`, `verify-gate-report.json`. `assets/models/` top level — 153 entries, 227,381,085 B of files (incl. `STICKUP_HQ.glb` 83,737,680 B, `SOMBRA_NEGRA.glb` 21,181,932 B, ~100 Bannon-canon GLBs). `assets/retargeted-2k26rig/` — **205 entries, 401,099,823 B** (split `.glb.partNN` files for cain_elias, cornerstone, kinpo, michiko, titan + reassembly docs) | Verified-live | In repo as data/models. 2K26 dirs are mostly index/metadata (file sizes at top level total only 286 KB — the actual per-char files are inside the subdirs and were not summed here). Retargeted rigs are split-part GLBs with reassembly docs. No per-model wiring verdict in this pass. |
| 20 | MDickie / Wrestling Empire + misc move data | Bannon `assets/moves/` — `mdickie_moves.json` (15,366 B), `mdickie_ground_moves.json`, `mdickie_buckle_moves.json`, `mdickie_weapons.json`; `assets/mdickie_extracted/` — 3 catalog JSONs (9,185 B); `assets/moves/urban-reign-named-moves.json` (240,698 B) + `assets/moves/urban-reign/` indexes (15 entries); `assets/moves/fbx/` — 6 FBX (Suplex/DDT/German/Chokeslam/BrainBuster/Tombstone, 6.5–8.3 MB each) + 6 JSONs (44,395,781 B total); `assets/mocap/` — 28 entries, 22,758,688 B (Mixamo-style FBXs + `crash_dummy.glb` 11.7 MB) | Verified-live | Data in repo. FBX/mocap are source clips, not live-match wired (no evidence). |
| 21 | 2K26 audio (decoded/extracted) | Bannon `assets/audio/2k26/` — **75 entries, 35,637,111 B**: `theme_2k26_01–20.ogg`, `vo_1–6.ogg`, `comm_1–28.ogg`, chant/pop/hit/bed OGGs, `clips-manifest.json` | Verified-live | In repo as audio data. No wiring verdict in this pass. |
| 22 | Community 2K26 mods (downloaded, in workspace — NOT in repo) | `~/workspace/bannon-mods/` — **3.3 GB, 31 files** (verified-live `du`). Zip-listing (read-only, no extraction) per file — see §8 table | 3.3 GB | **NOT wired, NOT in the repo.** Sitting as downloaded zips/RARs in workspace. Includes installer EXEs (AltBelts, AudienceLab, BoothLab) — those are tools to run, not data to vendor. One file is broken: `og-elimination-chamber-fixed.zip` is actually an HTML document, not a zip. Four `.zip` files are actually RAR5 archives (`eras-2k26-b4g`, `tlc-2009-ses`, `wrestlemania-20`, `wrestlemania-42-heisenfick`) — contents not listed here (zip listing does not apply). |
| 23 | Recomp / decomp SDKs + toolchains (code/tools only — NO game copies) | `~/workspace/bannon-sdks/` — **645 MB, 7,343 files**; `~/workspace/bannon-sdks-free/` — **135 MB** (verified-live `du`/counts) | See §8 | **NOT wired into the Bannon engine.** These are reference/build tools (bring-your-own-ROM/disc). The one exception is AnimIT (item 4), which IS vendored in-repo. A prior exec on SDK clone content failed an execution-risk check — no `git log`, build, or run was done inside the clones in this pass; sizes/licences below are from the clones' own `PULL_LOG.md` files (plain reads). |
| 24 | Western Heart teardowns (decode source for many Bannon items) | Western Heart `teardown/` (main) — **75 entries, 644,092 B of docs** + subdirs: `tekken7/`, `tekken3/`, `tekken5/`, `tekken6/`, `tekken8/`, `wwe-2k/`, `wwe2k19/20/22`, `wwf-no-mercy/`, `virtual-pro-wrestling-2/` (19 entries, 3,957,911 B: file-table catalogue, census, moveset, models, arenas, english-complete), `wwe-wrestlemania-xix/` (28 entries), `def-jam-fight-for-ny/`, `urban-reign/`, `firepro/`, `wrestling-empire/`, `soulcalibur-2/6`, `dead-or-alive-4/6`, `virtua-fighter-5/`, `street-fighter-*`, `tekken-tag-tournament-2/`, `toukon-retsuden/` | Verified-live (directory listings) | Teardown docs, not Bannon-wired. The Bannon-usable decoded outputs pulled from here are items 12, 14–16, 18. Local mirror: `~/workspace/research/wh-scramble/` (23 MB) + `~/workspace/research/western-heart/` (19 MB) — docs only. |

## 1. The 2K26 clip count moved — detail

Workspace docs written 2026-11-22 (e.g. `bannon-animations-plan.md`, `bannon-2k26-data-live-wiring.md`)
say "169 clips decoded, 97 landed (26 motions, 71.1 MB)".
Live GitHub listing of `assets/moves/2k26/clips-animit/` on `muse/web-upgrade` @ `3e65f2ab`
in this pass: **99 entries, all `.json`, totalling 71,130,093 B (67.8 MiB)**.
Possible causes: 2 more clips landed since those docs, or the 71.1 MB figure counted
something else (e.g. a different set / decimal MB). Do NOT add 169 + 99. The "169 decoded"
figure (72 decoded-but-unlanded, per `bannon-animations-plan.md`) is per prior doc, not
re-verified here. What is certain: 99 clip JSONs are in the repo now, and only the chop
(clip 4662) is evidenced playing in a live match.

## 8. Workspace mod packs + SDKs — per-file detail

### 8a. `~/workspace/bannon-mods/` (3.3 GB, 31 files) — zip contents listed read-only

| File | Size | Entries (zip listing) | Main contents | Wired? |
|---|---|---|---|---|
| `EnzoAndCassPorts.zip` | 1,036.7 MB | 181 | 69 `.dds`, 35 `.jmtl`, 28 `.jsfb`, 12 `.clips`, 12 `.adefs` — wrestler ports | No |
| `arenas-free-pack-1-rev.zip` | 508.9 MB | 22 | 7 `.arenaprofile`, 1 `.cak`, PDFs — 2K26 FREE PACK byRev (source of 7 of the 37 profiles in item 7) | No (profiles extracted; the pack itself is not in repo) |
| `eras-2k26-b4g.zip` | 509 MB | — | **RAR5 archive, not a zip** (mislabeled extension) — contents not listed | No |
| `the-colosseum-xeno.zip` | 250.5 MB | 5 | 2 `.arenaprofile`, 1 `.cak`, txt — The Colosseum arena | No |
| `wrestlemania-42-heisenfick.zip` | 205 MB | — | **RAR5, not a zip** — contents not listed | No |
| `EliasPorts.zip` | 166.4 MB | 141 | 29 `.dds`, 22 `.jsfb`, 17 `.jmtl`, 10 `.adefs` | No |
| `golden-modders-move-weapon-pack.zip` | 126.1 MB | 533 | 221 `.json`, 77 `.clip`, 50 `.move`, 63 `.dds` — move + weapon pack | No |
| `tlc-2009-ses.zip` | 121 MB | — | **RAR5, not a zip** — contents not listed | No |
| `wrestlemania-20.zip` | 86 MB | — | **RAR5, not a zip** — contents not listed | No |
| `FinnBalorEntrancePort.zip` | 83.0 MB | 114 | 29 `.dds`, 18 `.jmtl`, 15 `.jsfb` — entrance port | No |
| `hell-in-a-cell-2009.zip` | 71.3 MB | 2 | 1 `.arenaprofile` + 1 `.cak` (RedWolf HIAC 09) | No |
| `def-jam-vendetta-recomp-main.zip` | 48.9 MB | 459 | Recomp source (96 `.bin`, 77 `.json`, 45 `.png`, 40 `.cpp`) — GPL-3.0 | No (source, not game data) |
| `altbelts-2k26.zip` | 41.6 MB | 2 | Installer `.exe` + txt (AltBelts 2.1.5 beta) — tool to run | No |
| `audiencelab-2k26.zip` | 39.7 MB | 4 | 2 `.exe` + txt — AudienceLab, tool to run | No |
| `wrestlemania-30.zip` | 22.1 MB | 1 | 1 `.cak` (RedWolf WrestleMania 30) | No |
| `jumbo-deathmatch-starter-pack-vol1.zip` | 16.8 MB | 93 | 26 `.dds`, 18 `.hkt`, 6 `.jsfb`, 6 `.mcd` — deathmatch props | No |
| `boothlab-2k26.zip` | 13.8 MB | 3 | Installer `.exe` + txt + nested zip — BoothLab 1.1.1, tool to run | No |
| `icepick-rulz-weapons-pack.zip` | 13.5 MB | 58 | 13 `.dds`, 8 `.hkt`, 5 `.mcd` — weapons (WildJumbo2K) | No |
| `running-with-scissors-weapons-pack.zip` | 7.2 MB | 25 | Weapons pack (WildJumbo2K) | No |
| `too-cool-victory.zip` | 3.3 MB | 8 | 1 `.adefs`, 1 `.clips`, 1 `.jsfb` — Too Cool victory (JackCrimsonCAWs) | No |
| `halloween-pumpkin-weapon-prop.zip` | 2.5 MB | 12 | 3 `.hkt`, 1 `.mcd` — pumpkin prop (WildJumbo2K) | No |
| `irl-bakeme-folder.zip` | 2.5 MB | 14 | BakeMe folder (`.mcd`, `.dds`) | No |
| `dexter-move-pack.zip` | 1.7 MB | 163 | 60 `.clip` + 60 `.json`, 10 `.move` — Debut Pack, South and Dex | No |
| `light-tube-deathmatch-propset.zip` | 5.3 KB | 9 | 1 `.cak`, 2 `.jsfb` — light-tube propset | No |
| `og-elimination-chamber-fixed.zip` | 1.7 KB | — | **Not a zip at all — HTML document** (failed download / placeholder page). Nothing usable in hand. | No |
| `def-jam-vendetta-recomp-master/` (extracted dir) | 3.2 MB | — | `standard/arenas/` + `overrides/vendetta_ring.cpp/.h` + LICENSE | No |

Note: the two biggest usable decoded-content sources in this folder are the move/weapon
packs (`golden-modders`, 77 `.clip` + 50 `.move`; `dexter-move-pack`, 60 `.clip`) and the
port packs (`.clips`/`.jsfb`/`.adefs` inside the Enzo/Cass, Elias, Finn Bálor zips).
None of these have been unpacked into the repo in this pass, and no in-repo copy was found.

### 8b. `~/workspace/bannon-sdks/` (645 MB, 7,343 files) — from each folder's `PULL_LOG.md`

| Folder | Contents (per pull logs) | Size | Licence notes (per pull logs) |
|---|---|---|---|
| `aki/` | VPW2Recomp (21 MB, v0.3.2), WWFNoMercyRecomp (23 MB, v0.3.2), vpw2-decomp (42 MB), VPWStudio (71 MB, MIT) | ~157 MB | VPW2/NoMercy recomps GPL-3.0; vpw2-decomp **no licence stated — reference only, do not copy** |
| `tekken/` | Tekken3Recompiled (296 MB, v0.1.4), tkdr-recomp (20 MB, MIT), Tekken3Remake (12 MB, Godot, study only), tekken6-recomp (1.4 MB, **no licence found**), urban-reign-recomp (30 MB, GPL-3.0) | ~358 MB | Tekken3Recompiled + Tekken3Remake: PolyForm Noncommercial 1.0.0 |
| `wwe2k/` | wwe2k14-recomp (11 MB, v1.0.1, BSD-3-Clause; ReXGlue SDK via pinned fork commit `987593c0…`, not vendored), wwe2k16-pc (5.3 MB, **no general licence** — permission only to one named person) | 16 MB | See licences left |
| `defjam-hctp/` | hctp-recomp (6.2 MB) + def-jam-vendetta-recomp zip (4 KB pointer — the real 49 MB zip is in bannon-mods) | ~6 MB | Def Jam recomp GPL-3.0 (per rings INVENTORY.md) |
| `engines/` | godot (75 MB) | 75 MB | — |
| `physics/` | rapier-0.14.0 (2.3 MB) | 2.3 MB | — |
| `toolchains/` | N64ModernRuntime (3.0 MB), N64Recomp (956 KB), PS2Recomp (25 MB), rt64 (5.0 MB) | ~34 MB | PSXRecomp PolyForm Noncommercial 1.0.0 (per MEMORY.md, owner-approved: reference/build-machine use only) |
| `modding-tools/` | aurora-cak-foundry — **empty dir (0 B)** — the Aurora CAK tool itself is NOT in hand here | 0 | — |
| `ue5/` | **empty dir (0 B)** | 0 | — |

### 8c. `~/workspace/bannon-sdks-free/` (135 MB)

`aki/` 36 MB (VPW64Recomp, WCWnWoRevengeRecomp, WCWvsNWOWorldTourRecomp, WWFWrestleMania2000Recomp);
`ps2/` 37 MB (SoulCaliburIII_Recomp 7.1 MB, urban-reign-recomp 30 MB);
`tekken/` 45 MB (Tekken-Tag-2-Ultimate-Edition 12 MB, Tekken3Remake 12 MB, tekken6-recomp 1.4 MB, tkdr-recomp 20 MB);
`wwe2k/` 16 MB (wwe2k14-recomp 11 MB, wwe2k16-pc 5.3 MB);
`xbox360/` 1.7 MB (soulcalibur2hd-recomp); `defjam-hctp/` 132 KB (defjamvendetta-decomp);
`engines/`, `modding-tools/`, `physics/`, `toolchains/`, `ue5/` all empty (0 B).
Mostly duplicates of `bannon-sdks/` — the free-only set. Same not-wired status.

## What is NOT in hand (gaps this inventory confirmed)

1. **Aurora CAK Foundry** — `bannon-sdks/modding-tools/aurora-cak-foundry/` is an empty
   directory. The tool the coverage doc names for further 2K26 extraction is not on disk here.
2. **TNA ring geometry** — PHM vertex/index encoding undecided (item 18). No TNA GLB exists.
3. **ChucketCharls64 six-sided mod file** — not bought, not downloaded (item 17).
4. **4,779 of 4,829 2K26 clips** — selection in hand, clips not decoded (per prior doc).
5. **72 decoded-but-unlanded 2K26 clips** — per prior doc, live in a lane workdir, re-decodable;
   not found in the repo listing in this pass.
6. **`selection-all-verified.json`** — cited path `tools/2k26-clips-animit/` does not contain
   it on this branch (8 entries, no such file). Location to re-confirm before use.
7. **`og-elimination-chamber-fixed.zip`** — HTML placeholder, not a mod (item 22).
8. **Tier 0 bf02 file list** — named in the task brief; the coverage doc (`docs/2K26-COVERAGE.md`,
   v1.06) is the source, but its bf02 list was not re-read file-by-file in this pass.
   Do not quote bf02 contents from this inventory.

## Wiring verdicts — how to read them

- **Wired** = evidence in this pass that the engine/viewer loads it: ring-kit GLBs
  (`BANNON_RING_2K.html` default ring), the chop clip (BANNON_K26 AUTO, PR #353),
  AnimIT as the in-repo decoder tool, SDB/model-audit data referenced by `src/data/`.
- **In repo as data** = files are on the branch but no live-match / live-load evidence
  was found in this pass (most move/clip/model/audio data). That is not a claim it is
  unwired — only that this pass did not verify wiring.
- **Sitting in workspace** = downloaded / built / generated, not in the repo, not loaded
  (all of `bannon-mods/`, `bannon-sdks/`, `bannon-rings-6-8/`, `bannon-branding/`,
  `bannon-actual-arenas/` workspace copies, TNA staging).
- **Not in hand** = §"What is NOT in hand" above.

## Sources

- Live GitHub API (`/opt/hatch/bin/github`, read-only tools) on `mhvnsnt/Bannon`
  branch `muse/web-upgrade` @ `3e65f2ab738e2092cc42db92bf7c7c60ca4258ad`, and on
  `mhvnsnt/western-heart` (`main` for `teardown/`, `muse/vm-sweep-tna-2026-11-21` for TNA).
- Workspace (verified-live): `du`/`ls`/`find`/`file`/zip-listing on `~/workspace/bannon-mods/`,
  `~/workspace/bannon-sdks/`, `~/workspace/bannon-sdks-free/`, `~/workspace/bannon-rings-6-8/`,
  `~/workspace/bannon-actual-arenas/`, `~/workspace/bannon-branding/`,
  `~/workspace/bannon-2k26-announce-table/`, `~/workspace/bannon-tna-impact-ps2/`,
  `~/workspace/research/`.
- Prior docs quoted (not re-audited): `~/workspace/bannon-animations-plan.md`,
  `~/workspace/bannon-2k26-data-live-wiring.md`, `~/workspace/bannon-2k26-100-percent-execution.md`,
  `~/workspace/bannon-HANDOFF-2K26-100-percent.md`, `~/workspace/bannon-rings-6-8/INVENTORY.md`,
  `~/workspace/bannon-rings-6-8/TNA_EXTRACTION.md`, `~/workspace/bannon-actual-arenas/INVENTORY.md`,
  `~/workspace/bannon-branding/INDEX.md`, `~/workspace/bannon-tna-impact-ps2.md`,
  `~/workspace/bannon-sdks/*/PULL_LOG.md`, and Bannon repo `docs/2K26-COVERAGE.md` v1.06 (2026-11-20).

*Inventory written 2026-11-22 (EST), read-only pass. Re-run the live counts after the next
merge — the clip count already moved once between `eb352e4` and `3e65f2ab`.*
