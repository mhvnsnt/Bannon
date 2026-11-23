# Bannon — Master inventory + VM/Windows-only unblock prep (Lane 4)

- Date: 2026-11-22 (evening EST). Owner order: get everything extracted/decoded.
- Scope: every game/pack/archive in hand or reachable, per source: already extracted/decoded vs still locked, with exact sizes/paths where verified. VM/Windows-only items named with their exact unblock; everything prepared so a VM run can go straight.
- What this lane did NOT do: no VM work, no Windows work, no Aurora run, no CAK opened, no KoC2 decode claimed. Nothing in this file pretends otherwise.
- Sources: re-checked on disk in `~/workspace` this lane (sizes via `du`/`ls`), or quoted with the prior lane/file that verified it live. Quoted numbers name their source file.
- Home disk this sandbox: 150 GB total, 118 GB free (2026-11-22). `/tmp` is 100% full (512 MB tmpfs) — pip/venv work must use a workspace TMPDIR; see §6.

## 0. Headline totals

| Measure | Number |
|---|---|
| Workspace total on disk | ~32 GB (`du -sh ~/workspace`) |
| `bannon-mods/` (25 archives) | 7.5 GB |
| `bannon-cak-extracted/` (8 packs extracted) | 1.3 GB; 8 `.cak` = 1,391,560,722 B; 16 `.arenaprofile` |
| `bannon-tna-impact-ps2/staging/teardown` | 14 GB |
| `bannon-sdks/` | 645 MB |
| `bannon-predecoded/` (recomps + refs) | ~47 MB |
| 2K26 files mapped / extracted / decoded | 52,119 files / 60.71 GB mapped (38.5%); ≤1.8% extracted (7,100 files / 2.90 GB); ≤0.2% decoded (~0.36 GB) — `bannon-HANDOFF-2K26-100-percent.md` §2 |
| 2K26 clip bank | 4,829 records; 169 decoded; 932 verified moves; 97 clips landed; **1 live in a match** (chop 4662 'Reach – Chop') |
| 2K26 systems at score 2 (values decoded + wired + playable) | **0/28**; structure 12/28 (~43%); content ~10% |
| Unknown 2K26 CAKs still locked | 7 CAKs (bf51/56/57/60/61/80/100), **95.94 GB stored, 87.6% of all CAK stored bytes** + 15th Steam CAK ~12 GB |
| KoC2 decoded motion | **0** — longest pole, uncracked bitstream |
| VPW2 decoded clips in hand | 6,291 NPY in western-heart; 1,101 used by 98 merged movesets |
| Tekken decoded | King only: 1 `.tkmvst`, 2,787 moves, artifact-only, expires ~2027-02-19 |

## 1. WWE 2K26 — the base game

### 1a. Already extracted / decoded (in hand)

- **Ring kit — LIVE.** 17 real 2K26 GLBs (~30 MB) in repo `assets/reference/wwe2k26/glb/arena/`, loaded by `BANNON_RING_2K` (PR #351 merged). Only live 2K26 geometry.
- **Chop clip — LIVE.** Clip 4662 'Reach – Chop', 138f, 73 tracks, played by `BANNON_K26.play` via `K26_AUTO` (PR #353 merged), proven in live Toxin-vs-Locomotive, 0 page errors. Only live 2K26 clip.
- **Clip bank (VM-side, decoded):** 169 clips decoded of 4,829 records; 932 verified moves; 97 clips landed; 4,779 not yet decoded. Next batch owed: idle/walk/run loops + strike/slam library; paired moves via `J_Opponent`; engine attack timing from clip impact frame. Dive-clip gap (Frog Splash data-only) and submission-clip gap (no `poseHold`/`poseSub`) open.
- **150 baked STUDIO clips:** `.jgz` 9.20 MB / JSON 59.95 MB — PR #352, data half only; engine half is PR #130 (M5 seam, open, stacked on #117).
- **Arena profiles:** 37 real profiles in repo `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` (93 KB, data only, no geometry/textures). Brick merged (PR #188) but NOT appended; 0 of 37 live. Sources: Rev Free Pack 7, ERAS 26 V4 24, WrestleMania 42 4, plus JCW Lunacy / GM Construct.
- **Island / Orion:** 408 `.jsfb` decoded → 637 KB compact tables, registries 12/12, OrionRewards 861 rows, in `assets/data/godwithin/island/`.
- **Tier 0 bf02 — STATUS CONFLICT, see §1c.** 8 files, ~1.1 MB total (sizes below).
- **Sdb — STATUS CONFLICT, see §1c.** 12 `.sdb` + 6 Orion `.sdb`.
- **Merged-but-not-appended bricks:** PRs #169, #170, #174, #178, #186, #188, #196 (closed, merged True 2026-11-21) live only under `tools/` + docs, NOT in `BANNON_v150.html` / `.src.html`. The append (`tools/bricks-2k26/append_bricks.py` + `append_bricks_modes.py` + `append_bricks_creation.py`) has not run. This is the headline gap, not another merge.
- **Hosted build:** `http://132.145.194.139/bannon/BANNON_v150.html` — HTTP 200, 5,614,597 B, Last-Modified Sun 22 Nov 2026 16:49:46 GMT (checked 2026-11-22 22:15 UTC). Bannon Arcade live at `http://132.145.194.139/`, EmulatorJS 4.2.3, 30 games, merged into main 2026-11-19 — NOT abandoned.

### 1b. Tier 0 bf02 file list (the A1 batch — inputs live on the Oracle VM only)

| File (VM `.../bakedfile02/`) | Size | Unlocks |
|---|---|---|
| `Universe/DataTables/UniverseData.jsfb` | 238,456 B | Universe data values |
| `Entrances/EntranceListData.jsfb` | 375,016 B | Entrance assignments |
| `Entrances/SuperStarTronSetup.jsfb` | 19,092 B | Titantron setup per superstar |
| `Entrances/VictoryListData.jsfb` | 30,736 B | Victory assignments |
| `MatchCreator/MatchCreatorTables.jsfb` | 73,280 B | Per-type rule VALUES |
| `Stable/TeamsTable.jsfb` | 14,608 B | Stables / tag teams |
| `Roster/CharProfileTable.jsfb` | check bf02 listing at pull time | Character profiles |
| `GMMode/stars.jsfb` + `GMMode/DCGs/` | 59 KB + | MyGM stars / DCG phrases |

Walker: `tools/2k26-pull-tiers/jsfb-walk.js` (PR #197, on main at `eb352e4`, SHA d5c50122) + `summarize.js` + `analyze-tier0.js`. Land as compact JSONs next to the Island pattern. Branch `muse/tier0-bf02-decodes` → PR vs `muse/web-upgrade`. **Not present in this workspace:** `~/workspace/bannon-2k26-boltin/pull-tiers/decoded/` and `~/workspace/bannon-2k26-clip-link/` do not exist here.

### 1c. ⚠️ UNRESOLVED CONFLICT — Tier 0 / Sdb: do NOT re-decode until re-checked live

- The handoff (`bannon-HANDOFF-2K26-100-percent.md` §3/§4) says Tier 0 is missing and Sdb is "12 extracted, 0 decoded — encrypted".
- The missing-list lane (`bannon-missing-tier0-sdb.md`, verified live) says the opposite: **Tier 0 decoded 2026-11-20** (lane `bannon-2k26-boltin/pull-tiers`, branch `muse/2k26-boltin-tier0`; outputs e.g. `assets/creation/wwe2k26-tier0-teams.json` 40 teams, `wwe2k26-tier0-entrance-assignments.json` 408,878 chars, 631 entrance sets / 606 victory / 2,080 hash registry; brick `tools/bricks-2k26/BANNON_2K26_TIER0.html` 146,239 chars) and **Sdb decoded 2026-11-21, PR #227 closed/merged True 2026-11-21T18:33:34Z** (12 `.strings.json` + manifest + decoders; brick `BANNON_SDB2K26` appended, ENG + manifest served 200 live). What is missing per that lane is **wiring/append + deploy-list entries**, not decoding: Tier 0 JSONs 404 live, Tier 0 brick not in the append list.
- **Resolution required before Batch A1 runs:** re-check live on main whether the Tier 0 JSONs + Sdb strings exist in the repo and whether the bricks are appended. If the lane-2 record is right, A1 is a wiring job (append-list fix + append run + deploy + `phone_play`), not a decode job, and re-decoding would be wasted work. If the handoff is right, A1 decodes as ordered. Either way, do not start from the handoff's "missing" claim alone.

### 1d. Still locked — 2K26 systems with no source in hand

GhostWriter story system (22 files, score 0 — highest-value missing piece); `Subtitle_Promo.jsfb` 329 KB; `Subtitle_Universe.jsfb` 118 KB (bf01); `MusicList.jsfb` 64 KB; `MyStats_Database.db` 139 KB; `director2_wwe.iff` 1.78 MB; HideCtrlData 6.8 MB; `TutorialModes.jsfb` + FTUE subtitles; Orion quest files `Orion/Quests/Story_*.jsfb` (16), `QuestStoryLines.jsfb`, `Orion/Ranks/*`, `Prestige/*`, `*XPDataTable.jsfb`, `TowerMode/*`, `Events/*`, `Badges/*`, `Boosts/*`, `ModsAndStips/*`, `Subtitle_Orion.jsfb` (not found in any extracted subset); belt art/geometry 2.3 GB (bf01/02/03); post effects / palettes (bf01); MyRISE chapter contents (2,451 files, structure only); Showcase: Punked values (89 files); MyFACTION card values (757 UI paths); Cutscene assembly contents (12,728 files, refs only); Highlight Reel contents (189 files).

### 1e. `.cak` outer archives — 8 extracted, all opaque on Linux

Full verified registry: `~/workspace/bannon-cak-extracted/registry.json` (name, size, sha256, magic, raw profile strings). Report: `~/workspace/bannon-cak-extracted-report.md`.

| .cak | Size (B) | Magic | Profiles | State |
|---|---|---|---|---|
| `Rev_Free_Pack_2026.cak` | 532,799,912 | RVFREE01 v1 | 7 (ids 181–189) | Extracted from zip; internals unreadable on Linux |
| `fbx_Colosseum_Flat.cak` | 277,716,278 | FDIR `09 09 00 81` | THE COLOSSEUM ×2 (byte-identical spares) | Same |
| `WRESTLEMANIA_42_MF.cak` | 239,209,480 | FDIR | 4 (ids 990–993) | Same; README: new SDB hashes on install |
| `TLC2009_SEs.cak` | 148,970,023 | FDIR | 888 + `TLC2009.propsprofile` (45 props, coords parsed) | Same |
| `BITW_WM20.cak` | 94,008,179 | FDIR | 4 + `Old_WWElogo_Cover.propmaps` | Same |
| `RedWolf_5_HIAC09.cak` | 75,634,723 | FDIR | 905 | Same |
| `RedWolf_1_WrestleMania30.cak` | 23,220,852 | FDIR | NONE shipped | Same; profile must be found/made |
| `LIGHTTUBE.cak` | 1,275 | FDIR | — (props hook) | Same; `PropsPositions.jsfb` + `PropsSet_ExtremeRules.jsfb` in pack |

- 7 of 8 are standard FDIR containers with obfuscated/compressed (Oodle) payload; `7z` cannot open them; `strings` yields only an "ArenaFX addon" tag, Havok texture tokens, one `LED_Arena_010_e`. No internal file listing exists for any of them. Rev's is a proprietary `RVFREE01` container, likewise opaque.
- **Unblock: Aurora CAK Foundry v1.7.5 on Windows** (free, licence unverified). Aurora is NOT in hand: `~/workspace/bannon-sdks/modding-tools/aurora-cak-foundry/` is an empty dir. Prepared order (smallest first): `bannon-vm-unblock-prep/cak-aurora-order.tsv`.
- Rev pack also holds 2 Windows plugin DLLs (`revap_plug_free.asi`, `revap_plug_free.dlp`, PE32+ x86-64) — inventoried only, never executed; Windows game-install only. No `.exe`/`.msi`/`.bat` in the extracted tree.

### 1f. `.cak` blocked / dead

| Pack | Size on disk | State | Unblock |
|---|---|---|---|
| `eras-2k26-b4g.zip` | 533,102,592 B | **TRUNCATED RAR5** — `unrar l`: "Unexpected end of archive". Directory lists 24 ERAS 26 V4 `.arenaprofile` (Boston Garden 88, Collision in Korea 95, NWA on TBS, Raw 93, WCW Bash at the Beach 95, Halloween Havoc 98/99, MGM, Saturday Night 94/95, Starrcade 93, World War 3, WrestleMania 1–12) + `ERAS.cak` 1,971,545,607 B uncompressed. ~1.06 GB short vs ~1,588 MB physical | Full resume/re-download (~1.06 GB left). Do NOT try to repair by extraction. The 24 profiles were already extracted from the RAR directory listing (`bannon-mods/extracted/eras-2k26-b4g/ERAS 26 V4/`, ~100 KB) |
| `og-elimination-chamber-fixed.zip` | 1,652 B | **DEAD** — HTML Google 404 page, not an archive | New working source/link |

### 1g. 2K26 unknown CAKs (the 96 GB pole)

7 unknown CAKs — bf51/56/57/60/61/80/100 — **95.94 GB stored, 87.6% of all CAK stored bytes**, not even catalogued; contents unknown. Community identification first (PortIT `CakeSource.cs`): bf51/bf80 high-res textures, bf61/bf100 smaller textures (bf100 updates bf61); bf56/57/60 fully unknown. Plus a 15th Steam CAK (~12 GB, number/contents not public). Route, one at a time: disk relief (13–22 GB free each) → `unarc` path (proven — bf03 pulled in 17 min 2026-11-20) → TOC-read (`tools/2k26-coverage/catcak.js`) → delete the CAK → next. Community CAK readers only (Aurora CAK Foundry, BakeIT.Core) — no hand-rolled CAK parsing. PR #356 (bf02+bf50 CAKs) is the in-flight piece. **VM disk was 100% / 3.6 MB free on 2026-11-20** (`bannon-real-2k26-locked-budget.md`); bf03 was disk-gated at 5.0 GB free before. Check disk before any pull — see §5 U1.

### 1h. Other 2K26 material in hand (workspace)

- **Modded move packs:** 35 moves, 137 clips, plus the 2K19 texture embed and 2K26 arena profiles already parsed — the next big batch already in hand, free, extracted and verified. The 137-clip decode itself is blocked only on approval to run the built decoder binary (`bannon-all-games-2k.md` §1).
- **`bannon-mods/mega-batch-2026-11-22/` (1.4 GB, unprocessed):** `2K26 Lightsaber Pack.rar`, `A Pimp Named Moves Pack - 10-28 update compatible.rar`, `` `GOO'S PATCH - PWM Site Release.rar ``, `gm_construct_2k26.zip`, `Logo/` — not yet inventoried/extracted.
- **Other zips in `bannon-mods/` (25 archives, 7.5 GB total):** EliasPorts 167 MB (29 `.dds`, 22 `.jsfb`, 17 `.jmtl`, 10 `.adefs`), EnzoAndCassPorts 1.1 GB (69 `.dds`, 35 `.jmtl`, 28 `.jsfb`, 12 `.clips`, 12 `.adefs`), FinnBalorEntrancePort 83 MB, altbelts-2k26 42 MB (installer `.exe` + txt — tool to run, Windows), audiencelab-2k26 40 MB (2 `.exe` + txt), boothlab-2k26 14 MB, golden-modders-move-weapon-pack 127 MB (221 `.json`, 77 `.clip`, 50 `.move`, 63 `.dds`), dexter-move-pack 1.7 MB, jumbo-deathmatch-starter-pack-vol1 17 MB, icepick-rulz-weapons-pack 14 MB, running-with-scissors-weapons-pack 7.3 MB, too-cool-victory 3.4 MB, irl-bakeme-folder 2.6 MB, halloween-pumpkin-weapon-prop 2.6 MB. Loose `.dds` count in `bannon-mods/`: 24 (most DDS live inside the zips). None wired into Bannon.
- **`.mcd` (weapon/model) files:** 36 in `~/workspace/bannon-list3-work/mcd-stage/` (630 MB stage dir — Golden Modders pack, table/chair bundles etc.), converted toward GLB via `bannon-list3-work/mcd2glb` + `convert_all.py`; `glb/` 41 MB, `glb-textured/` 53 MB. 0 loose `.mcd` under `bannon-mods/` root search (they sit inside zips). Conversion status per `bannon-list3-work/convert-results.json` — not re-verified this lane.
- **36 arena mods catalogued but NOT downloaded** (Pro Wrestling Mods / Drive): Clash of Champions 16–17, No Way Out 2009, Great Balls of Fire 2017, Wrestlepalooza Perth 2026, SummerSlam 2023/2022, Night of Champions 2023, Elimination Chamber 2022, Backlash 2023/2024, NXT Stage Ramp, Halloween Havoc 97, Survivor Series 2009, nWo Souled Out 1997, One Night Stand 2008; Drive folders not pulled: WCW 1996 Arena Pack, 2K23→26 / 2K24→26 / 2K25→26 arena ports, NXT 2023, CM Grimy Arenas Pack. Needs Drive-folder tooling or a browser agent.
- **Paid watchlist (do NOT buy, do NOT re-check on a schedule):** `~/workspace/bannon-paid-mods-watchlist.md` — paid stuff + Joe mashup stuff, one-time list in the repo; wait for it to go free or pay later. GORILLA Def Jam Finishers Pack (8 finishers) + Ringside Jump Pad Mod ($6) are on it.

## 2. WWE 2K25 / 2K24 / 2K23 / 2K22 / 2K20 — nothing decoded in hand

No native game files, clips, models, arenas, movesets, modes, audio or images decoded or extracted in hand for any of these, in this workspace or (per prior records) in the Bannon repo. No install of any of them is in hand here. What exists is catalogued mod packs, NOT pulled:

- **2K25:** QuietTry 2K25→26 Arena Ports I/II/III (Drive folders, not pulled); Unlocked Moves Plus 1.2 (CAK 21 MB + ratanim ADefs 20 MB + CAMMoveData JSFB 6 MB, not pulled; ADefs decompresser link dead, Drive 404); Punjabi Prison 2K25 + Dumpster Match 2K25 (Mega, not pulled); THIS IS LUCHA AAA Pack, Octagon Jr GFX, other character/GFX mods (Pro Wrestling Mods, not pulled).
- **2K24:** QuietTry 2K24→26 Arena Ports (Drive, not pulled); Ultimate X 2K24, Dumpster Match 2K24, HIAC Deathmatch 2K24 (Mega, not pulled).
- **2K23:** QuietTry 2K23→26 Arena Ports (Drive, not pulled); UFC Arena 2K23 (Mega, 601 downloads recorded, not pulled). `2K23_WarGames` UI files inside the 2K26 UI catalogue are 2K26 references, not 2K23 extractions.
- **2K22:** UFC Arena 2K22 (Mega, 267 downloads, not pulled); CakeTools 2K22 (Mega-blocked twice, user blocked, not pulled); Elimination Chamber all arenas 2K22 (catalogued, not pulled). `2k22_HUD` files in the 2K26 match-type registry are 2K26 references, not 2K22 extractions. 2K22 combo + Breaker grammar is design-only (no 2K22 recomp in hand).
- **2K20:** no native material. Only port families whose source year is NOT pinned as 2K20 in the records (do not overstate): EliasPorts / EnzoAndCassPorts / FinnBalorEntrancePort (see §1h).
- **Unblock for all five:** Mega client or browser agent with a free Mega account, and/or Drive-folder download tooling / browser agent. No decode until a dump or install exists.

## 3. WWE 2K19 — second-strongest game in hand

- **In repo:** `assets/2k19-packs/` — entrance original zip in 23× 25 MB parts, entrance pack tarball in 8 parts, moves pack tarball in 5 parts, plus entrance/moves dirs. Top-level 865,752,997 B, 45 entries (prior verified-live count). Motion manifest 582,063 B + SHA file 193,352 B at `assets/moves/2k19/`.
- **Character/edit trees:** repo `assets/reference/wwe2k19/extracted/` (character + edit subtrees only, not arena textures). 8 arena GLBs + 102 PNG textures + texmap in repo (embed brick drafted, not run — execution-risk hold).
- **Tools in repo:** `tools/wwe2k19/harvest_texmap3.py`, `convert_tex.py`, `tools/yobj2glb/yobj_to_gltf.py`, A1-lane `merge_yobj_glb.py`. No YOBJs, DDS or PACs sit with those tools in the repo.
- **Open PRs:** #148 J_Hips root-motion decode (8-byte big-endian records, validated on 279 clips; would move 138 partial → full, giving 141 full / 34 gap — 2K19 only); #116 2K19 linkage (move clip map 249→235); #121 2K19 converted GLBs. All unmerged, blocked on review.
- **Still locked:** raw PAC/DDS bytes nowhere in hand in either repo. Only known location is the Oracle VM (A1 lane unpack). Re-acquiring = re-download Modding Militia 2K19 Essential Pack, 2,743,022,380 B total (arena subset 163 PACs, 1,220,872,192 B packed / 2.84 GB unpacked), or recover the VM copy. Verified public route: 2KLIVE Genesis suite — Mod Package Manager installs Modding Militia Essential Arenas (60+ arenas) in one click. Marquee aprons (74 SmackDown, 85 Raw, 90 WrestleMania 34) have no PACs in that pack — need the full game install.
- **Genesis suite (2K19 modding):** `~/workspace/bannon-predecoded/Genesis/` — 43 files, 1.7 MB, incl. `Genesis User Guide.pdf`. Windows tool — build-machine/VM only. Its portable pre-decoded part is the JSON export of Pofo/Moveset builds (verify the JSON export path; pull 2K19 moveset JSONs through it).

## 4. WWE 2K14 / SmackDown vs Raw — recomps only, no game data

- **2K14:** recomp v1.0.1, BSD-3-Clause, in `bannon-sdks/wwe2k/` (see §8). No 2K14 game files/clips/models/arenas/movesets/modes/audio/images decoded or extracted anywhere in the records. Blocked on: owner's own 2K14 game copy + Title Update 1.0.3 + a build machine + fresh execution-risk go-ahead before any clone/build/run of the recomp content. Do NOT treat the recomp as game data.
- **SmackDown vs Raw / Here Comes The Pain:** HCTP recomp v0.3.7 (GPL-3.0) in hand — that is the Def Jam: Fight for NY HCTP **mod**, not the Yuke's game. No Yuke's HCTP game data in hand. Bridge for HCTP systems (grapple categories, body-part damage, weight detection) is the 2K14 recomp.
- Adjacent, not in the task list: `wwe2k16-pc`, 5.3 MB, same SDK dirs, NO top-level licence — reference only (README permits one named person to take over/distribute).

## 5. Virtual Pro Wrestling 2 (AKI, N64) — the only pull-in-ready batch

- **Source bank (western-heart, public):** `teardown/virtual-pro-wrestling-2/animations/`, commit `fd055e8b0e74fd75c0b5ad6a8e264cc4c76f4ba1`. `manifest.json`: **6,291 clips (4,813 move + 1,478 system)**, file range `0x1A90–0x3322`, `move_anim_base 0x2056` (anim_id = file_id − 0x2056; verified: file `0x2FED` → anim_id 3991). Format: NPY int16, shape `(nframes, 26, 3)`; 26 joints in AKI order. No NPY file exists in this workspace — source lives in western-heart, fetched read-only by the prior lane.
- **Bannon repo `assets/moves/vpw2/`:** 102 entries (101 JSON + README.md), 20,852,218 B, on `muse/web-upgrade` AND main. 98 wrestler moveset JSONs (~137–141 KB each) + `moveset_sources_vpw2.json` + `vpw2_roster.json` + `vpw2_slot_map.json`. **PR #128 CLOSED, MERGED True** (merged by mhvnsnt 2026-11-21 15:25:56 UTC, head `ab4ed061`). Totals per PR #128 body: 14,118 moves / 10,765 linked / 3,353 unlinked; 5,291 moves with a verified receiver (P2) clip; **1,101 clips used** by the 98 movesets / 5,190 unused (3,712 move + 1,478 system).
- **Converted to Bannon clips (workspace):** `~/workspace/bannon-all-clips-100/vpw2-clips/` — 15 files, 338,338 B total, 523 frames, re-verified (dur = frames/60, t = i/60, every pose finite, feet never below y=0.05). Includes Frog Splash, Shooting Star Press, Moonsault Press, Superplex P1 + receiver.
- **Next step:** batch-run the existing adapter (`bannon-all-clips-100/vpw2_to_bannon.py`) for the 1,101 used clips. No blocker for the batch (adapter + stance exist); landing PR + #130 seam + #147 viewer proof owed after. Do NOT re-decode VPW2.
- VPW2Recomp v0.3.2 (GPL-3.0) + VPWStudio (MIT, 71 MB) + `vpw2-decomp` (42 MB, **no licence — reference only, do not copy**) in `bannon-sdks/aki/`.

## 6. Tekken (7 / 5 Devil Within / 3)

- **Tekken 7 — King only.** 1 `.tkmvst`, 15,773,258 B (15.7 MB), 2,787 moves, 4/10 throw clips PASS, TKM21.0, CRC32 ok. Lives ONLY as a GitHub Actions artifact (run 44858568891, artifact `king-tkmvst` 13.7 MB, sha256 `613826d7…`), NOT in the repo on main and NOT in a release. **Artifact expires ~2027-02-19** (90-day default, no retention-days set). PR #1803 (King workflow) MERGED 2026-11-22 11:58am ET by mhvnsnt, checks success — it is NOT open. Full report: `~/workspace/research/wh-scramble/scramble-pattern-check-report.md`; reconstructed 102 list: `~/workspace/research/wh-scramble/scramble-102-list.md`.
  - Next: download King artifact before 2027-02-19 (needs GitHub auth — 401 anonymous); re-extract with `--compression none` (extracted `.tkmvst` is LZ4 type 1, `tkmvst_to_wh.py` refuses it); then Bryan (expected code `bry`, unverified), Heihachi, Jin, Yoshimitsu. Generalisation needs a durable-home step before Bryan + a PR-event trigger (workflow_dispatch returns 403). No bulk unscramble from already-unscrambled material works for T7 motion.
  - In Bannon repo: 96 T7 clips of 383 total — PARTIAL, 0 playable in a match. No Tekken move is FULL until it has a receiver.
  - Scramble fix: the 102 do NOT follow one pattern — at least seven distinct mechanisms M1–M9 (Phase 2 Lane A). 102 = 94 Tekken 7 + 6 Tekken 5 Devil Within + 2 wrestling banks. 645 scope undefined; closest reproducible count is 680 moveset JSONs (643 excluding docs/proof) — 645 is a hypothesis, not a pin.
- **Tekken 5 Devil Within:** keyframe curves decoded (scramble report M6). 54 DW clips in repo (of 383), PARTIAL. Next: use already-decoded curves; watched-render verification (152 pack moves `verified: false`).
- **Tekken 3:** Divmot decode solved. 230 T3 clips in repo (of 383), PARTIAL. Next: use already-decoded material; no re-decode.
- **Count flag:** prior lane reports 383 Tekken clips total, but the breakdown sums to 380 (96 + 54 + 230). 3 clips unaccounted — re-count before quoting 383 as exact.
- **Tekken recomps in hand (`bannon-sdks/tekken/` + `bannon-predecoded/tekkendocs/`, 5.8 MB):** Tekken 3 recomp v0.1.4 (PolyForm-NC), Tekken Dark Resurrection (MIT), Tekken 6 recomp v0.9.4 (**no licence at all**).

## 7. King of Colosseum II (PS2, Spike) — 0 decoded, longest pole

### 7a. What exists (no motion)

- **Bannon repo `assets/moves/ik/koc2/`:** README.md (2,149 B) + `manifest.json` (3,602 B) only — the gap record. Coverage: full 0 / partial 0 / gap "all". **16,660 MVS files, 8,205 distinct contents, 271 moveset slots with no move table.** Byte 1 is very likely a frame count (r=0.83 with file size; size ≈ 596 + 16.1×byte1; ~16 B/frame ⇒ keyframed/sparse or delta-compressed, not dense per-frame joints). All files end in 0x00 (bitstream padding).
- **Bannon follow-up data (no motion):** `assets/moves/koc2-moveset-slots.json`, `koc2-roster.json` (24,723 B), `koc2-systems.json`, `koc2-text-data.json`; `assets/moves/vpw2-koc2/move_library.json` (1,764,807 B), `crossref.json`, `source_clip_map.json` (475,028 B); `assets/models/koc2/` — 5 GLBs + roster JSONs (13 entries, 2,335,875 B). Data + models only; no live-match wiring.
- **Raw files (western-heart PR #1814, OPEN, not merged):** 81,672 files. Four raw ISOs, each split into **47 × 99 MB pieces** with a `.manifest.json` next to its pieces — JP original (SHA-256 `7daa1f8c…0511`), kactusken v0.2 English (`8184f07a…5327d`), Our M2 English (`e3febfb1…c398fc`), Our M3 hybrid JP/EN (`45193305…2d5c`); extracted ISO filesystem + archives + per-archive SHA-256 manifests + extraction logs; kactusken v0.2 patch zip + xdelta patches + `extracted-english/` (11,256 files) + `review/` + `build/`; PS2 BIOS (`ps2-bios-official.zip`, `scph39001.bin` / `.MEC` / `.NVM`); decoded-data teardown (**49,214 files decoded, Spike LZSS cracked; binaries ~2.7 GB, home undecided: git-lfs / release / Oracle VM**); `tools/` (incl. `koc2_lang_toggle.py`) + `work/` (02010/02008/01999 translations — 4,018 + 3,019 + 1,733 fields) + `VERIFY-LOG.md`, `LANE-E-WORKLOG.md`, format docs (`FILE-02010-FORMAT.md`, `MOVESET-FORMAT.md`, `MVS-FORMAT.md`). Checkpoints claimed PASS: P1 / P2 / P2bc / P3 / P4E / P4H. Owner direction 2026-11-22: already answered/covered, do NOT re-ask for a call; the visual check is what is left. Bannon follow-up for KoC2 motion is separate from merging #1814.
- **Archive format spec (workspace reference only):** `~/workspace/bannon-predecoded/koc2-000-001-spec-notes.md` (XentaxWiki: little-endian `000`/`001` archive, header + per-entry offsets/sizes/type/compression flag; some files LZSS; TIM2 decompression works but byte-exact recompression does not yet; tools named: `King_of_Colosseum_2_Tool.py`, TM2Decompress; no MultiEx BMS script yet). "No KoC2 data or tool was downloaded here." Neoseeker KoC2 Move List v0.7 is a human-transcribed text FAQ — name mapping only, not data.
- **The prize, not yet extracted anywhere found:** claimed 150+ licensed wrestlers, 2,800+ motion-captured moves (TechPlay/IGDB summary). That is a marketing count, not an extracted count — do not use it as a clip total.

### 7b. KoC2 disassembly — what this lane actually did (Route A, as far as possible here)

- **No KoC2 ELF and no `.mvs` files exist in this workspace.** Searched the whole workspace: the only MIPS ELF in hand is TNA's `TNAPOV.ELF` (2,155,184 B, MIPS-III, stripped — `~/workspace/bannon-rings-6-8/work/ghidra/TNAPOV.ELF`). That is a different game; it was used ONLY as a tooling smoke test, never as KoC2 evidence.
- **Tooling built and verified this lane:**
  - `bannon-vm-unblock-prep/koc2/koc2_motionbase.py` — MIPS disassembler + xref hunter for the ELF MotionBase loader (target xref **0x1189B8**). Searches (a) raw little-endian pointer word `0x001189B8` in PT_LOAD segments, (b) MIPS address construction `lui $r, hi` + low-half use within 64 instructions. It handles the classic MIPS xref trap: low half `0x89B8` as a signed 16-bit immediate is `-0x7648`, so the matching `lui` is `0x0012`, not the naive `0x0011` — both patterns are searched. Disassembles windows around hits with Capstone, walks back toward the enclosing function prologue. Flags bitstream-reader signatures (tight `sll`/`srl` + `and`/`or` loops, `lbu` + `sllv`, table-driven `jr $t9`/`jalr`). `--mvs-dir` mode re-fits the byte1-vs-size statistics (prior claim: r=0.83, size ≈ 596 + 16.1×byte1) — statistics only, decodes nothing.
  - `bannon-vm-unblock-prep/koc2-venv/` — Python venv with **Capstone 5.0.7 + pyelftools 0.33** installed. (System pip is PEP-668-blocked and `/tmp` is 100% full, so the venv lives in the workspace with `TMPDIR` pointed there.)
  - **Lesson found by testing:** Capstone in MIPS32 mode stops after 2 instructions on PS2 ELFs (R5900 `DADDU` etc. are MIPS64 ops). The script uses **MIPS64 mode** — verified: 100/100 instructions disassembled in the first 400 B of `.text` (`0x100000: addiu $sp,$sp,0x40`, then a real function body).
  - Smoke test: `bannon-vm-unblock-prep/koc2/smoke-test-tna-elf.log` — ran the script against `TNAPOV.ELF`: **0 raw-pointer hits, 0 lui-construction hits for 0x1189B8 — the expected result** (that address is KoC2-specific, not TNA's). Tooling works; nothing about KoC2 is proven.
  - Missing-input behaviour verified: `--elf /nonexistent/koc2.elf` exits 2 with the source named (PR #1814 raw files or the owner's KoC2 disc/ISO).
- **What remains for Route A:** obtain the KoC2 ELF (merge/access PR #1814 raw files — 81,672 files — or the owner's disc/ISO; the ELF lives in the extracted ISO filesystem), run `koc2-venv/bin/python koc2/koc2_motionbase.py --elf <ELF>`, then follow the loader's bit-reader loop. If 0x1189B8 is not found in the real ELF, the fallback is: string-scan for `MotionBase`/chunk names, xref those string addresses the same way. **Do NOT schedule KoC2 clips and do NOT claim any decode until verified joint data comes out of a real `.mvs` file.** KoC2 stays the longest pole. A draft brick was REFUSED for KoC2 (0 decoded clips; headless test returns null for KoC2 ids) — correctly.
- **Known-plaintext angle (not yet runnable — no MVS files):** the MVS byte1/size correlation is the only known-plaintext foothold; once `.mvs` files arrive, `--mvs-dir` re-fits it, and the bit-reader loop from Route A must explain the ~16 B/frame density (keyframed/sparse or delta-compressed). No keystream, no Huffman table, no quantization scheme is known today.

## 8. TNA Impact (PS2) / WMXIX / Def Jam / Fire Pro / Wrestling Empire / indie

### 8a. TNA Impact (PS2)

- **Game archive (workspace):** `tna-impact-ps2.rar`, **3,516,743,481 B**, SHA-256 `edc27224e45e168969125c5644bfb42ef5b445cdc1294423a02644304dcdd9b7`, split into 36 × 99,000,000 B pieces. Staging: `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/` (14 GB). Manifest: `bannon-tna-impact-ps2/MANIFEST.tsv` + `PIECES.sha256`; reassemble with `cat *.part* > file`, verify vs manifest; `reassemble.sh` + `push-batches.sh` in the dir. PR #1818 (TNA Impact VM sweep) open 2026-11-22. TNA can be used in Western Heart too, but it also needs to go into Bannon — it was not in Bannon as of 2026-11-22 (no `teardown/tna-impact` path there).
- **TNA-IMPACT-Recomp (source, not game data):** `~/workspace/bannon-predecoded/TNA-IMPACT-Recomp/` — 8.0 MB, C++ source + launcher (Avalonia) + patches + `tna_impact_manifest.toml`. Needs the owner's TNA disc/ISO + a Windows build machine to build/run. `TNAPOV.ELF` (see §7b) is the TNA ELF in hand for disassembly work.
- **TNA match systems in Bannon:** Ultimate X (2K24 port catalogued, not pulled — Mega); TNA classes (3-class system) are a candidate for the class-system decision (SvR 2008's 8 Fighting Styles vs TNA's 3 vs Def Jam's 5 — owner decision open).

### 8b. WWF WrestleMania XIX (GameCube, "WMXIX")

- **WMXIX-Static-Recomp:** `~/workspace/bannon-predecoded/WMXIX-Static-Recomp/` — 1.3 MB, `Play.cmd` / `SaveState.cmd` / `patched/` / `tools/`. Static recomp; needs the owner's WMXIX disc image + Windows build machine. VPW2 English completion (634 strings), Toukon Retsuden English, WMXIX clips, LSD dream system core were the latest Western Heart work 2026-11-22 (see MEMORY.md) — WMXIX clips exist in the Western Heart lane, not verified as Bannon clips here.
- **WMXIX clips in Bannon:** not counted in this lane — the 383-clip Tekken/VPW2 counts above do not include WMXIX. Do not quote a WMXIX clip total without a fresh count.

### 8c. Def Jam (Vendetta / Fight for NY / HCTP mod)

- **Vendetta recomp:** `~/workspace/bannon-mods/def-jam-vendetta-recomp-main.zip` (48.9 MB, 459 entries: 96 `.bin`, 77 `.json`, 45 `.png`, 40 `.cpp`, GPL-3.0) — source, not game data. `bannon-predecoded/defjam_recomp/` (FFNY Xbox USA static recomp v1.2.0, MIT, 69 files, 8.4 MB) — build-machine build from the owner's own USA disc image.
- **Face Club arena — most finished Def Jam item:** real arena geometry 7,719 tris; real GS textures decoded (6,563/7,719 tris, 85.0%, 32 PNGs); hand-built ring from real parameters, 1,224 tris (`faceclub_ring.glb` 591,072 B — hand-built, NOT real geometry: in Def Jam the ring is procedural code); Shinobi Island / Level 99 reskin DONE in workspace, NOT wired (`shinobi_island_arena.glb` 2,853,124 B, 36 meshes, 33 images; `shinobi_island_ring.glb` 1,668,060 B; builder `bannon-rings-6-8/work/texture_shinobi.py`; 7 PNGs in `work/shinobi_textures/`; eye-checked renders; `shinobiRig` lighting — dark black + `#39ff14`, lasers, 4 moving heads, pyro, 600-fan instanced crowd, 3 draw calls — the only fully lit + crowded arena in hand). Originals kept labelled as originals; Shinobi version is a new pair of files. Owner go-ahead 2026-11-22 17:02 ET: reskin ALL Def Jam stuff to Level 99, whole stadium fully textured, no grey anywhere. **Wiring is the pull-in; the decode is done. Do not re-decode it.**
- **Repo data (not wired):** `assets/moves/def-jam/` — `EAGL-FORMAT-SPEC.md` (41,542 B), `INDEX-models.csv` (367,404 B), `INDEX-motion.csv`, `ANIMATION-FINDINGS.md`, `TEARDOWN.md`, `motion/` subdirs; `assets/moves/def-jam-waza-index.json` (85,768 B). Format spec + indexes only — **no Def Jam clip bank exists, no Def Jam clip plays in a live Bannon match.**
- **HCTP recomp v0.3.7 (GPL-3.0)** in `bannon-sdks/defjam-hctp/` — the FFNY HCTP mod, not the Yuke's game. Largest single `cl.exe` 2.3 GB; link 0.96 GB — fits 8 GB at `-j2`, 16 GB at `-j5`.

### 8d. Fire Pro Wrestling

- **Fire Pro save-tool manual notes:** `~/workspace/bannon-predecoded/firepro-save-tool-manual-notes.md` (4 KB). No Fire Pro game data, clips, or movesets decoded in hand. Fire Pro World ($29.99) is on the buy list for CPU Logic + deathmatch rules study — not bought. Do not plan around Fire Pro Wrestling World 2 (unverified rumour).

### 8e. Wrestling Empire / MDickie

- **Not bought:** Wrestling Empire $19.99 Steam (verified; lowest $4.99), free demo, mobile free + Pro/Pass. 350 characters, 10 rosters, up to 30 in ring. **Decompiled C# is in the Bannon repo, PR #140 open, stacked on #120, Mars reviews first** — the resolver (damage 10,000 HP, pain 0–10, limb damage, reversal-hold strength, adrenaline/finisher window, DQ-witness rule, referee bias, pin/count-out ticks) is the biggest combat gap after AKI. MDickie clips are breadth-only, never a quality replacement for 2K26 clips.
- **WECCL:** `~/workspace/bannon-predecoded/WECCL/` — 133 files, 3.7 MB, MIT (IngoH, 2023). Free, MDickie-approved BepInEx loader. Needs BepInEx 5.4.21 + the owner's own Wrestling Empire copy. Caveat: loader breaks per game update (obfuscation remap). WECCL is a loader, not a moveset dump — no decoded WE moveset dump was found.
- Buy decision open: owner to approve/decline the $19.99 Wrestling Empire purchase (first buy) and the $14.99 CPW purchase.

### 8f. Casual Pro Wrestling / unreleased games — design only, nothing in hand

- **Casual Pro Wrestling:** $14.99 on Steam, Early Access v0.19.3, 662 MiB, Unity 6000.3.17. **NOT bought, NOT downloaded from any third-party mirror** (the "free" copies are piracy sites — not used). No legitimate free copy exists. Fold-in is design only: modular rule builder, ragdoll-blend layer, spectator mode.
- **Neckbreaker: Visceral Pro Wrestling** (Steam 3083730, TBA, no demo, no store update since July 2024) and **Ultra Violence** (Gackdaw, no update since Sep 2021, likely dormant): unreleased, no build in hand — study design/systems only so Bannon feels like they shipped.
- **Ultra Pro Wrestling:** £61,801 Kickstarter, no released game/demo; assets off-limits on provenance grounds (reported as extracted from other companies' titles) — do NOT copy. **The Wrestling Code:** no assets available at all.
- **WWE 2K Battlegrounds** (Saber/2K, 18 Sep 2020; price unverified): not in hand. Lowest legal friction (2K family) if wanted — class styles, power-up loadout, money-bag cage, environment hazards.
- **Do NOT plan around (unverified rumours, single Dec 2025 Blogspot list, no corroboration):** AEW: Fight Forever 2, Undisputed (boxing), Virtual Pro Wrestling Returns, Wrestling Empire 2, WrestleQuest 2, Fire Pro Wrestling World 2, Lucha Libre Heroes, Slam Masters Reborn, ECW Born to Be Wired.

### 8g. SDKs / recomps / engines in hand (`~/workspace/bannon-sdks/`, 645 MB)

N64Recomp (MIT), PS2Recomp (GPL-3.0), N64ModernRuntime (GPL-3.0), RT64 (MIT), No Mercy recomp v0.3.2, VPW2Recomp v0.3.2 (GPL-3.0), VPWStudio (MIT, 71 MB), `vpw2-decomp` (42 MB, **no licence — reference only**), HCTP recomp v0.3.7 (GPL-3.0), Def Jam Vendetta recomp v0.7.3 (GPL-3.0, 51 MB zip), Tekken 3 recomp v0.1.4 (PolyForm-NC), Tekken Dark Resurrection (MIT), Tekken 6 recomp v0.9.4 (**no licence**), 2K14 recomp v1.0.1 (BSD-3), 2K16 recomp (**no top-level licence**), ReXGlue SDK (BSD-3, fork `HollywoodAkeem/rexglue-sdk-yukes` @ `987593c`, via 2K14 BUILDING.md), Godot 4.7.2 (MIT, verified complete 77,860,424 B), Rapier 0.14.0 (Apache-2.0, pinned — do NOT bump) + Jolt 5.7.0 + UE Chaos. **No public WWE 2K26 decomp/recomp exists** — the 2K26 route is CAK extraction. PSXRecomp: PolyForm Noncommercial 1.0.0 per repo LICENSE/README — reference/build-machine use only, non-commercial only, do not vendor as MIT/Apache/GPL or ship in a commercial build. UE5 5.8: NOT downloaded (needs Epic account; this VM is below Epic's Linux minimum — 7.7 GB RAM vs 32 GB required).
- **Pre-decoded queue status:** `bannon-predecoded-pullin.md` holds a 14-lead queue (source URL, licence, price $0 where stated). The 2026-11-22 pull-in run downloaded **0 files** — safety checks fired on the tool results, and a fresh plain-words go-ahead from the owner is needed before any download/clone/extract happens. Do not count anything in that queue as in hand.

### 8h. ERAS / Rev packs (mod packs, §1e/§1f +)

- **ERAS 26 V4:** truncated (§1f). 24 profiles extracted from the RAR directory; ERAS.cak (1,971,545,607 B) unavailable until re-download.
- **Rev Free Pack:** extracted (§1e); 7 profiles + `.propmaps` + 2 tutorial PDFs (image-only, no text layer, 2026-04-28) + 2 Windows DLL plugins.
- **GM Construct → PROVING GROUND, JCW Lunacy → NETFED, Nuketown → SANDLOT** (gap item 5, owner-approved 2026-11-22, free-only; Nuketown is paid $10/mo Patreon — closest free equivalent used). Face Club → Shinobi Island approved. Sources traced: GM Construct + JCW Lunacy are community 2K26 mod packs, Nuketown a paid community mod arena; NetFed + Sandlot are Bannon's own brands.

## 9. VM / Windows-only unblock list — exact requirements

Nothing below is done. Each item names the exact unblock and what is already prepared.

| # | Blocked work | Exact unblock | Prepared here / where it runs |
|---|---|---|---|
| U1 | **VM disk — all CAK pulls + clip decodes** | Oracle VM disk relief. Was **100% / 3.6 MB free 2026-11-20**; bf03 disk-gated at 5.0 GB free before. Need **13–22 GB free per unknown CAK, one at a time**; ~1.1 MB for Tier 0 (disk not expected to block A1, but check anyway). Run `df -h` on the VM first — no disk number newer than 2026-11-20 exists | `bannon-vm-unblock-prep/vm-checklist.sh` (run on the VM; checks disk, `unarc`, bf02 inputs, walker, CAKs, git/gh, playwright, hosted build) |
| U2 | **8 `.cak` internals (FDIR / RVFREE01, Oodle)** | **Windows host + Aurora CAK Foundry v1.7.5** (free, licence unverified) + Oodle handling on Windows. No Linux path exists (7z cannot open FDIR; strings give ~nothing). Aurora NOT in hand — empty dir `bannon-sdks/modding-tools/aurora-cak-foundry/` | `bannon-vm-unblock-prep/cak-aurora-order.tsv` — open order smallest-first (LIGHTTUBE → WM30 → HIAC09 → WM20 → TLC2009 → WM42 → Colosseum → Rev); record internal file list + sizes, extract, sha256 the tree |
| U3 | **Unknown CAKs (95.94 GB) + 15th Steam CAK (~12 GB)** | Owner's **2K26 install** as the source + VM disk (U1) + `unarc` on PATH (was NOT on PATH 2026-11-22 — locate or reinstall) + community identification first (PortIT `CakeSource.cs`) | Order + `unarc`→`catcak.js`→delete-CAK→next loop in §1g; PR #356 (bf02+bf50) is the in-flight piece |
| U4 | **ERAS 26 V4 (ERAS.cak 1.97 GB)** | **Resume/re-download ~1.06 GB** (533 MB on disk vs ~1,588 MB physical). Do NOT extract the truncated archive | 24 profiles already extracted from the RAR directory; re-download source is the original ERAS pack link (not recorded in this lane — re-confirm with the owner / prior lane before fetching) |
| U5 | **GitHub writes + King `.tkmvst` artifact download** | Owner's GitHub sign-in for the fine-grained PAT **"Muse Bannon VM"** (browser task in flight, waiting on owner). Anonymous GitHub API returns 401 for the artifact; `gh` is not logged in here; `git clone https://github.com/mhvnsnt/Bannon.git` fails here ("could not read Username", private repo) | Artifact: run 44858568891, artifact `king-tkmvst` 13.7 MB, expires ~2027-02-19. Download FIRST, then re-extract `--compression none` |
| U6 | **KoC2 ELF + `.mvs` files (Route A)** | Merge/access **western-heart PR #1814** raw files (81,672 files, four ISOs) or the owner's KoC2 disc/ISO; the ELF is in the extracted ISO filesystem | `bannon-vm-unblock-prep/koc2/koc2_motionbase.py` + `koc2-venv/` (Capstone 5.0.7, pyelftools 0.33) + `koc2/smoke-test-tna-elf.log`. Run: `koc2-venv/bin/python koc2/koc2_motionbase.py --elf <ELF> [--mvs-dir <dir>]` |
| U7 | **2K22–2K25 mod packs (Drive/Mega)** | Mega client or browser agent with a **free Mega account** + Drive-folder download tooling / browser agent. Steam login still pending for prowrestlingmods.io (browser task waiting) — only for future mod pulls | Catalogued lists in §2 + `bannon-all-games-2k.md` §2–§5 |
| U8 | **UE5 / Euphoria-equivalent build** | Epic account + **build machine ≥32 GB RAM** (this VM: 7.7 GB RAM, below Epic's 32 GB Linux minimum). UE5 5.8 not downloaded | Free equivalents recorded in `bannon-closed-source-closest-equivalents.md` (UE5 Physical Animation + Game Animation Sample 5.8 Ragdoll Pawn on Fab; Rapier 0.14.0 pinned on web) |
| U9 | **Tier 0 / Sdb re-decode decision** | **Live re-check on main** (§1c conflict) before Batch A1 decodes anything | `bannon-missing-tier0-sdb.md` (decoded+merged claim) vs `bannon-HANDOFF-2K26-100-percent.md` (missing/encrypted claim) |
| U10 | **Append + `phone_play` census (Batch A3)** | VM checkout + **Playwright/Chromium** + hosted build. Cannot run from this sandbox (no local Bannon checkout) | Append scripts on main: `tools/bricks-2k26/append_bricks.py`, `append_bricks_modes.py`, `append_bricks_creation.py` (idempotent, skip bricks whose marker is present). Census: `node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`. Baseline (Wave 5, stated, no `report.json` in repo): 617,185 tris / 77 skinned / 75 shader programs |
| U11 | **Oracle VM restore (if it goes down)** | Account holder's **Oracle Cloud console sign-in** (or OCI CLI with that tenancy's API key) → Compute → Instances → Start. No `oci` CLI, no `~/.oci/` config, no Oracle credential/config file anywhere in `~/workspace`, no SSH known-host entry for the VM in this sandbox. Free for an Always Free instance; check the **$300 credit** balance in the console before starting any paid shape ($300 unverified, $0 spent, nothing started/stopped/bought) | `bannon-vm-restore-report.md` (checked 2026-11-22 22:15 UTC — VM UP, no restore needed then) |
| U12 | **2K19 Essential Pack re-acquisition** | Re-download Modding Militia 2K19 Essential Pack (**2,743,022,380 B**) or recover the VM copy; Genesis Mod Package Manager route (60+ arenas, one click) | §3. Marquee aprons need the full game install |
| U13 | **Fresh execution-risk go-ahead (per batch)** | Owner's plain-words go-ahead **each time a new batch** is processed (clones/extracts/builds). An earlier approval does not cover a new batch — several SDK lanes stopped on this check | Applies to: 137-clip decoder run (§1h), pre-decoded 14-lead queue (§8g), 2K14 recomp build (§4), any new download/clone/extract |

## 10. Run order for the VM run (once unblocked)

1. **U9 first** (5 min, live check): Tier 0 / Sdb — decode or wire? Decides whether A1 is a decode job or a wiring job.
2. **U1** (`vm-checklist.sh`): disk, `unarc`, bf02 inputs, walker, git/gh, playwright. Fix every FAIL before pulling.
3. **A1 Tier 0** (~1.1 MB, cheapest unlock): decode (if U9 says missing) → compact JSONs → branch `muse/tier0-bf02-decodes` → PR vs `muse/web-upgrade`. Exit: up to +5 systems at score 2 (Universe, Match types, Stables, MyGM, entrances) — only after wiring + playability; decoding alone does not score 2.
4. **A2 merges:** #369 (steps — fixes a live-build wrong placement, 4.56 m off) → #352 (150 clips) → #356 (bf02+bf50 CAKs). Mars review on each; CHECKPOINT.md first; no force.
5. **A3 append + census:** the three append scripts, deploy-tree check in BOTH lists in the same PR, fresh `phone_play` census. First batch that moves live % off 0%.
6. **U2 Aurora run** (Windows host, parallel to VM work): 8 `.cak`s in `cak-aurora-order.tsv` order; land internal listings + extracted trees.
7. **U4 ERAS resume** (~1.06 GB) → Aurora ERAS.cak → 24 ERAS arenas.
8. **A8 unknown CAKs** (U1+U3): one at a time, 13–22 GB free each, `unarc` → `catcak.js` → delete CAK → next.
9. **VPW2 batch** (no VM needed): run `bannon-all-clips-100/vpw2_to_bannon.py` for the 1,101 used clips → landing PR → #130 seam → #147 viewer proof.
10. **King artifact** (U5, before 2027-02-19): download → `--compression none` re-extract → Bryan → Heihachi → Jin → Yoshimitsu.
11. **KoC2 Route A** (U6): ELF → `koc2_motionbase.py` → loader's bit-reader loop → first verified `.mvs` joint data. No clips scheduled before that lands.
12. **137-clip decode** (U13 go-ahead): run the built decoder binary on the already-extracted modded move packs.

## 11. Files produced by this lane

- `~/workspace/bannon-vm-unblock-prep.md` — this record.
- `~/workspace/bannon-vm-unblock-prep/vm-checklist.sh` — VM pre-flight checklist (run on the VM).
- `~/workspace/bannon-vm-unblock-prep/cak-aurora-order.tsv` — Aurora open order for the 8 `.cak`s + blocked items.
- `~/workspace/bannon-vm-unblock-prep/koc2/koc2_motionbase.py` — KoC2 MotionBase loader disassembler / xref hunter (MIPS64, Capstone).
- `~/workspace/bannon-vm-unblock-prep/koc2/smoke-test-tna-elf.log` — tooling smoke test on TNA's `TNAPOV.ELF` (0 hits for 0x1189B8, as expected).
- `~/workspace/bannon-vm-unblock-prep/koc2-venv/` — Python venv (Capstone 5.0.7, pyelftools 0.33). Rebuild: `python3 -m venv koc2-venv && TMPDIR=<workspace tmp> koc2-venv/bin/pip install capstone pyelftools` (`/tmp` is full; do not use the default TMPDIR).

## 12. Open questions / flags for the parent agent

1. **Tier 0 / Sdb conflict (§1c)** — the single most consequential open item: it decides whether Batch A1 is a decode or a wiring job. Needs a live re-check on main, not another plan doc.
2. **Tekken 383 vs 380** — 3 clips unaccounted in the breakdown. Re-count before quoting.
3. **ERAS re-download source** — the original pack link was not recorded in this lane; re-confirm with the owner / prior lane before fetching.
4. **WMXIX clip total in Bannon** — not counted in this lane; do not quote one without a fresh count.
5. **VM disk has no number newer than 2026-11-20** (100% / 3.6 MB free then). `vm-checklist.sh` must run before any pull is scheduled.
6. **KoC2: no ELF, no MVS, no decode.** The script is ready; the data is not. Do not let any downstream lane claim KoC2 progress beyond "tooling ready".
