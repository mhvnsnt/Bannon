# Bannon — still-missing list: DONE / wired / live status

Date: 2026-11-22 (evening, ~22:31 EST). Owner direction: get EVERYTHING on the still-missing list, wired up, into the game, into the repo, merged clean into the playable deployable build — branding surfaces, arenas/textures, characters/renders, audio, videos, Showcase, UI, all of it.

Source: `bannon-2k-art-replacement-map.md` §4 (10 items) + §2 (12 areas, 161 rows). Seven parallel lanes ran; this file synthesises their verified results. Nothing here is claimed as live/merged unless a lane verified it.

## Headline

- **The big overturn: the OTTR `.txt` books were FOUND in the repo itself and grepped — 136 verified matches** (was: 27 named / ≥34 floor). 136 exceeds all five WWE Showcases combined (88 slots) by 48.
- **Tier 0 bf02 and Sdb are both verified DONE on main** — the contradiction was in a stale handoff doc, not the repo. What is missing is Tier 0 *wiring* only.
- **"0% appended" is now FALSE.** The live hosted build (main @ `eb352e4`, `BANNON_v150.html` 5,614,597 B, SHA `70752044…`) contains all five `append_bricks.py` bricks plus Create-Show, Create-Arena, Shows, GodWithin Island.
- **All 8 arena `.cak` files extracted locally (1.39 GB)** — RAR5 blocker solved with unrar 7.00. `.cak` *contents* still need Aurora on the VM.
- **Voice + music picks are now landed** (Kokoro-82M / Qwen3-TTS / Gemini Flash TTS / TTSMaker; ACE-Step 1.5 / Stable Audio) — §2J GAP closed on paper.
- **Branding: 66/340 at target px, 3 brands complete** (NETFED, PROVING, SANDLOT 20/20); 4 more wordmarks generated and PIL-verified this run.
- **Open PRs: 27.** Merge order prepared; nothing merged in this run (Mars review required; zero reviews on every queue PR).
- **Oracle VM is reachable again** (HTTP 200, repeatedly confirmed this evening) after prior lanes reported curl 000/timeout. SSH/RDP and the 2K26 install path were not probed.
- **What is now live on the playable build beyond before:** the A0 append bricks (already live on main — this run *verified* them, it did not put them there). No new append, merge, or binary push was executed in this run.

## §4 item by item

### 1. TXT grep — DONE (overturns prior "not found")
- **Found:** all 18 OTTR `.txt` files at the repo root on main `eb352e4`, downloaded to `~/workspace/bannon-ottr-txt/` (3.5 MB). The "not found" was an unauthenticated-fetch artifact — the GitHub connector is connected/authenticated and returns the private repo fine.
- Line counts match old docs where they existed (Bk1 2,675; Bk2 2,164; Bk3 2,966+769; Bk5 1,912+8,421+5,783; Bk6 1,037+3,083; Bk7 259). New: Book 4 is 4,071+2,889 lines. **Book 7 title found:** `Off The Top Rope Book 7_ The God Within (Act 3.5 & New Game Plus).txt` — a game-design doc, not a prose book. Only preface files are the cast file and the Books 1–3 world-builder. Drive: 0 hits — Drive is not a source.
- **Grep run verbatim (§1c):** `story-mode-grep.txt` (4,705 lines) + `match-candidates.txt` (2,293 lines), every candidate line-reviewed under §1c counting rules + dedup rules.
- **Exact counts — 136 verified matches over 36,653 canonical lines:** Preface 0; Bk1 Life In Limbo **14** (incl. a 4-match tag run summaries never mention); Bk2 **15** (17 if the early outline counts); Bk3 **31** (full JPCW show cards with results); Bk4 **34** (POWER PLE 5, gauntlets, War Games Turmoil); Bk5 **21** (floor — ≥23 likely, CRASH Parts II–IV not fully itemised); Bk6 **21** (explicit `Match:` labels); Bk7 **0** matches (1 boss encounter, Bannon vs Onyx).
- **136 > 88 base Showcase slots by 48** — chapter schema must extend past the base; `STY_Bx_yyy` already allows it. Do not quote 34 anymore.
- Caveats: B2 draft divergence (15 vs 17 — owner call); B4 4-vs-7 gatekeepers confirmed, not resolved (7 layers/keys, 4 named Masterpiece); B2 TLC Scaffold announced but never fought; Babel Stages 5–6 never named; B5 "King of the Pit" / "Battle of the Banyan" have 0 hits in the TXT (summary-only); Bk1 no-preface variant appears twice in root listing (271,511 B downloaded; a 274,894 B entry unresolved).
- Lane file: `bannon-missing-txt-showcase.md` (627 lines, per-book match tables with file+line for all 136).

### 2. 2K22–25 Showcase files — still zero anywhere; rebuild schema given
- No 2K22/2K23/2K24/2K25 Showcase file exists in the repo, `~/workspace`, or `bannon-mods/` (only 4 `.jsfb` files on disk, all light-tube PropsSets).
- **Correction:** even 2K26's "89 files in hand" is a path registry only (`assets/modes/wwe2k26-modes-registry.json`, "No .jsfb binary was parsed here"); `Features/Showcase/` does not exist in the repo on main or `muse/web-upgrade`.
- Lane gives labelled-REBUILD chapter schema per game (`RY_`/`CN_`/`WM_`/`BL_` patterns, `STY_Bx_yyy`) and exact acquisition route: own the games on Steam + Aurora/jsfb extraction (blocker: no public `.jsfb` parser/ShowcaseMaster decode exists per `docs/2k26-boltin-modes/COMMUNITY_SOURCES.md`), then community sources, then rebuild.
- Same lane file as item 1.

### 3. Tier 0 bf02 decode — DONE (verified live); wiring is the gap
- **DECODED 2026-11-20, on main (`eb352e4`) and `muse/web-upgrade` (`2ce41ce0`, identical blob SHAs).** Re-counted from downloaded JSONs: 40 teams (`wwe2k26-tier0-teams.json`, SHA `1fc851b9…`), 631 entrance sets + 606 victory + 2,080 hash registry + 304 motion rows + 302 trons, 156 match-creator configs, 29 named Universe shows, 479 MyGM stars + 63 star phrases, plus Tier 2–3 tables. Report `docs/2K26-PULL-TIERS.md` (`64e1f892…`); walker/summariser/analyser SHAs match `bannon-batch-A1-prep.md` exactly. No raw `.jsfb` tracked in repo; CharProfileTable deliberately not re-decoded (outputs VM-only in movesets lane workdir).
- **What is actually missing is Tier 0 wiring only.** Live `BANNON_v150.html` contains `BANNON_2K26_TIER0` **0 times**; Tier 0 JSONs 404 live, while Sdb's `BANNON_SDB2K26` brick *is* appended (9 hits) and ENG/manifest serve 200. New gap: **none of the three append scripts lists the Tier 0 brick** — running Batch A3 as written would still not append it.
- Remaining true gaps: numbered move names, team/belt hash joins (hash function unknown), MatchCreator definition hashes (not FNV-1a-32), GameTypeData.jsfb mapping.
- Lane file: `bannon-missing-tier0-sdb.md`. Exact VM re-decode/wiring/`phone_play` commands in its §6.

### 4. Sdb decode — DONE (verified live)
- **DECODED 2026-11-21, PR #227 (merged 2026-11-21T18:33:34Z into web-upgrade), 714,104 strings.** All 12 `.strings.json` + manifest verified by directory listing; sizes match manifest byte-for-byte; per-file counts re-sum to 714,104 (674,030 main + 40,074 Orion). String-level re-verified from live host: ENG 112,310 keys, SHA-256 exactly equals manifest value, Rock phrase present, "Spear"/"Suplex" present, "Spear 16"/"F-5 1" absent.
- **The stale document is `docs/HANDOFF_2K26_100_PERCENT.md`** (PR #376, merged 2026-11-22 into web-upgrade — not on main). Its §3 scores Stables 0 / String DBs 0 ("0 decoded — encrypted") and §4/A1 orders Tier 0 "DO FIRST, on the VM", with zero mentions of either decode report or "714,104". CHECKPOINT.md repeats the stale next step. Fix the handoff; do not re-run the decodes.
- Not re-verified: contents of the other 11 `.strings.json` files (ENG only), StarPhrases 63/63 end-to-end (1/63 spot-checked), 49/8,516 moveset-name ratio, `bundle_apk_assets.cjs`.
- Same lane file as item 3.

### 5. `.cak` extraction — archives extracted; contents still locked
- **All 8 arena packs' `.cak` files extracted to `~/workspace/bannon-mods/extracted/` (1,391,560,722 B total), nothing in `/tmp`:** Colosseum `fbx_Colosseum_Flat.cak` 277,716,278 B (sha256 `601a1cfb…`, + README + 2 `.arenaprofile`); Rev `Rev_Free_Pack_2026.cak` 532,799,912 B (+ 7 profiles, propmaps, revap plugins, 2 tutorial PDFs); HIAC 2009 `RedWolf_5_HIAC09.cak` 75,634,723 B; WM30 `RedWolf_1_WrestleMania30.cak` 23,220,852 B; WM20 `BITW_WM20.cak` 94,008,179 B (RAR5, + README + propmaps); TLC 2009 `TLC2009_SEs.cak` 148,970,023 B (RAR5, + `.propsprofile`); WM42 `WRESTLEMANIA_42_MF.cak` 239,209,480 B (RAR5, + 4 profiles; needs new SDB hashes 990–993); LIGHTTUBE 1,275 B (FDIR stub, not a full arena).
- **RAR5 blocker SOLVED locally:** 7z 23.01 lists RAR5 but cannot extract ("Unsupported Method", 0-byte files — cleaned up). `unrar` 7.00 + `bsdtar` 3.7.2 installed via apt in this lane; `unrar x` extracted WM20/TLC/WM42 "All OK". Prior "unrar install failed" is stale.
- **ERAS still blocked — truncated, unrecoverable locally:** on disk 533,102,592 B vs 1,588,441,548 B compressed in RAR5 header (33.6%). `unrar t`: 25 small files OK, `ERAS.cak — checksum error / Unexpected end of archive`. Needs full re-download.
- **`.cak` contents still locked:** 7 of 8 `.cak`s start with `FDIR` magic (opaque container); Rev's starts `RVFREE01` (own format + plugins). Unpacking needs Aurora CAK Foundry, Windows/VM-only — local Aurora dir (`~/workspace/bannon-sdks/modding-tools/aurora-cak-foundry/`) is **empty (0 files)**. ZIP extraction ≠ CAK extraction.
- `og-elimination-chamber-fixed.zip` is a 1,652 B Google 404 HTML page, not an archive — needs a fresh download link. 7 unknown CAKs (~95.94 GB) not in this workspace — presumably VM-only, still uncatalogued.
- Duplicate noticed: a parallel lane already extracted the same 8 `.cak`s to `~/workspace/bannon-cak-extracted/` (22:17); 3/8 spot-checked with `cmp` — byte-identical. One copy should be deleted later as canonical cleanup.
- Oracle VM restore / $300 credit: NOT attempted — no credentials/method in this task; needs parent action. No Windows executables from the packs were run.
- Lane file: `bannon-missing-cak-announce.md`. Exact VM commands in its §6 (Aurora per `.cak`, ERAS re-download, og-chamber fresh link, announce-table pull, unknown-CAK catalog).

### 6. UI screen-file extraction — inventory verified; 1/83 parsed stands
- **UI inventory (repo, main, sha eb352e4b): 8,073 paths, 83 screens, 96 projects, 29 state machines, 69 ingame_HUD layouts** — confirmed from `tools/frontend/data/wwe2k26_ui_catalog.json`, `docs/2K26_UI_PULL.md`, `extract_ui_screens.txt` (109 entries = 83 unique paths, 1,684,828 B). Still **1/83 screens parsed**: `CAS_Screens.jsfb` only (159,872 B, file id `CasS`, 332 strings). Discrepancy flagged: catalog counts 37 `2k22_HUD` layouts, UI_PULL prose says 38.
- **Name corrections:** `MainMenu_Screens.jsfb`, `MatchSelect_Screens.jsfb`, bare `ShowPresentation.jsfb` **do not exist** in 2K26. Real files: `SmartMenu_Screens.jsfb` (39,560 B bf01 — the actual main menu) + `MainMenuAnimsAndPositions.jsfb` (492 B) + `MainMenuBackgroundSplashes.jsfb` (1,040 B); `MatchSelectMenu_Screens.jsfb` (2,704 B); `UniverseShowPresentation_Screens.jsfb` (1,848 B). Use the real names now.
- Workspace `.jsfb`: 0 UI screen files loose; 4 loose files total (2 unique Prop files × 2 duplicate dirs), header-parsed. Inside `bannon-mods` zips: 88 `.jsfb`, exactly **1 is UI** — `EliasPerformance.jsfb` (1,456 B, file_id `Scre`, strings `Movie1`/`Movie`/`Scene00`/`dummy_0`) in EliasPorts.zip. No `UI/Screens/*.jsfb` anywhere in the workspace. Full decode needs the repo walker, not fetched (see blocker).
- Target catalogue (all catalogued, not extracted): HUD priority files are legacy `2K18_`-prefixed (`2K18_1on1`, `2K18_2on2`, `2K18_3threat`, `2K18_4way` + `_managers` variants); `CreateShow_Screens.jsfb` 13,104 B; `PauseMenu_Screens.jsfb` 52,936 B bf01; GhostWriter 22 files ~500 KB bf01 missing; `MusicList.jsfb` 64,392 B missing; `MyStats_Database.db` 139,264 B missing; `director2_wwe.iff` 1,783,272 B missing. MatchUp partially listed (4 theme subdirs with `2K19_match_card.jsfb` each); full list unverified.
- **PR #384: MERGED** 2026-11-22 20:51:18Z by mhvnsnt into `muse/web-upgrade` (28 files, 3,961,082 additions). But its landed paths are NOT verified — guessed path `assets/reference/wwe2k26/create-moveset/moveset_mainmenu.jsfb` does not exist on either branch, and the file-list call hit HTTP 429 (hard stop; no further GitHub calls made). The catalog's "create_moveset not extracted" note is stale (pre-dates the merge) but has no verified replacement yet.
- Lane file: `bannon-missing-ui-bk2.md`. Priority UI pull (steps 1–7) totals ~2.6 MB in known sizes — the block is VM disk/process, not file size.

### 7. `.bk2` study — files DO exist in hand
- **3 in repo on main** (Titus O'Neil entrance: Apron 1,586,764 B, Banner 2,002,672 B, titantron 8,008,432 B; SHAs in lane report) + **11 inside `bannon-mods` zips, 1,009,254,612 B** (EliasPorts 6 files / 58,433,720 B; EnzoAndCassPorts 5 files / 950,820,892 B — each ~157–198 MB, flag before copying). Loose `.bk2` in workspace: 0. The 219-file / 5,445,116,260 B bf90 set (169 Movies/ + 50 UI/) is catalogued only.
- Study route: Bink tools on VM, transcode to MP4 for study only; FFmpeg can't decode Bink 2; RAD Video Tools 2026.11 / `Bink2ForUnreal.exe` (UE 4.27); commercial licence required if BK2 ever shipped; **Bannon ships MP4/WebM only.** Smallest study target: Elias nameplate `.bk2` (2,384,644 B).
- Same lane file as item 6.

### 8. Voiceover + music picks — LANDED (closes §2J GAP)
- Read sibling BK2/voiceover lane doc first and adopted its voiceover plan wholesale, then verified every TTS pick and researched music picks (which the sibling doc never covered) via web search against vendor pages, model cards, Nov 2026 round-ups.
- **Voiceover — ship on local, free, commercial-safe:** **Kokoro-82M (Pick #1, workhorse)** — Apache 2.0 code *and* weights, unlimited local, 54 voices / 8 langs, CPU-capable. All narration + most dialogue. **Qwen3-TTS (Pick #2, character voices)** — Apache 2.0, unlimited local, 3-second clone, VoiceDesign (new voice from text description — no real person involved), 10 langs, maintained (last commit Mar 17, 2026). **Gemini 3.8 Flash TTS (Pick #3, hero lines only)** — free of charge, multi-speaker (max 2/request). Update vs sibling doc: free tier tightened 2026-11-03 to 3 RPM / 10K TPM / 10 requests per day — batch whole scripts per call. Free-tier data trains Google's products. **TTSMaker (Pick #4, quick fallback)** — 20,000 chars/week, commercial use yes, no attribution, no sign-up; captcha per conversion, download within 30 min. **ElevenLabs free = benchmark/demo only** — 10k credits/mo ≈ 10 min, **no commercial use**, attribution required, no voice cloning; commercial starts at Starter $6/mo. **Chatterbox = demoted to fallback** — retired Aug 2026 *and* every output carries Resemble's PerTh watermark.
- **Music — new picks, with one correction:** **ACE-Step 1.5 (Pick #1, music workhorse)** — MIT code *and* weights, unlimited local (<4 GB VRAM), full songs with vocals, rated between Suno v4.5 and v5. Entrance themes + jukebox songs. **Stable Audio 3.0 Small/Medium (Pick #2, beds/SFX)** — Community License, commercial free under $1M revenue with registration + "Powered by Stability AI" credit; instrumental only, no vocals. Menu loops, ambience beds, SFX. **MusicGen REJECTED for shipping** — code MIT but weights CC-BY-NC 4.0 (non-commercial); prototyping only. **Suno free REJECTED for shipping** — 50 credits/day, watermarked, no downloads, no commercial use (Pro $8/mo annual). **Udio REJECTED entirely** — no downloads on any plan since Oct 2025, Udio owns all output, personal non-commercial only.
- Slot assignment, registry, volume, rules in the doc: Story narration → Kokoro (one narrator voice); promo/dialogue → Qwen3-TTS/Kokoro (+ Gemini for 2-person scenes); Universe promos → Kokoro + Gemini; Island quest-givers → Qwen3-TTS; menu/announcer → Kokoro/TTSMaker; entrance themes → ACE-Step; jukebox → ACE-Step + Stable Audio; beds → Stable Audio. Registry: `assets/audio/bannon/vo/` + `VOICE_CAST.json` + `CUTSCENES.json` for voice; `assets/audio/bannon/music/` + `BANNON_JUKEBOX` for music (replaces missing 2K26 `MusicList.jsfb`); naming, `.vtt` subtitles per clip, mix spec (−16 LUFS dialogue / −24 LUFS beds), both deploy lists per PR.
- Volume floor: **~2 hours VO** (80 min Story + 8 min Universe + 30 min Island, ~120 MB MP3) + **~2 hours music floor** (Story cast themes + 7 weekly-show themes + menu/hub loops, ~120 MB) — full-roster themes (587 fighters ≈ 20 hrs) explicitly deferred past the floor. Kokoro does the 2 hrs VO in ~25 min CPU compute; ACE-Step does a song in <10 s on an RTX 3090.
- Rules: never clone a real person without consent, never ship a voice sounding like a WWE Superstar, never ship a theme sounding like a WWE theme or real song (ACE-Step resemblance check), one voice per character forever / one theme per wrestler forever, subtitles always. No paid upgrades without owner go-ahead (ElevenLabs Starter $6/mo, Suno Pro $8/mo are optional future calls, not blockers).
- Only new admin item: Stability AI registration + credit before shipping any Stable Audio track.
- Lane file: `bannon-missing-voice-music.md`.

### 9. Announce-table mesh measurement — still NOT measured
- Zero `.mcd` files exist anywhere in `~/workspace`. Converter exists (`~/workspace/bannon-100-mcd-props/tools/mcd2glb.py`, usage `mcd2glb.py [--lod0] <out.glb> <name> <mcd1>…`; `mcd.py` prints per-model 6-float bbox in cm) but has no input. The 0006 (534,088 B) / 0007 (112,928 B) / 4407–4409 files live only in `bakedfile01` on the VM. Until the VM step runs, quote **240×75×76 cm only as the Bannon UE slot default, never as a 2K26 measurement.**
- VM commands in `bannon-missing-cak-announce.md` §6(d): pull `Props/0006_Announcer_Table/`, `0007_Announcer_Table_Cover/`, `4407_AT_22/`, `4408_AT_Cover_22/`, `4409_AT_Monitor_22/` `.mcd`+`.jsfb`+textures from `bakedfile01` via Aurora; quick bbox via `python3 tools/mcd2glb/mcd.py <file>.mcd`; full convert via `mcd2glb.py announce_table.glb Announcer_Table <0006.mcd> <0007.mcd>` then `tools/scale/measure_glb.py`; decode PropConfigs with `jsfb-walk.js`; DDS px from header bytes 12–16, never from file size; per-arena placement from `wwe2k26-arena-propsets.json`.

### 10. Append + sync + census — "0% appended" is FALSE; marker bug found
- **Heads unchanged:** `main` = `eb352e4` (PR #357); `muse/web-upgrade` = `2ce41ce0` (PR #390).
- **Open PRs: 27, not 26.** New since prior lane: **#393** Audio v5 (+288/−8, 22 files, `unstable`, base current) and **#386** Tripo #1 now confirmed **dirty (conflicts)**. Reviews: **0 on every queue PR** (#147 re-read after one HTTP 429 — 0).
- **Mergeable states (fresh `get` reads):** `unstable` (mergeable, checks not green/readable — 403 on checks) for #394, #393, #392, #391, #389, #387, #148, #130, #147; **dirty (conflicts)** for #388, #198, #386; `unknown` for draft #382.
- **Live hosted build IS main @ `eb352e4`:** downloaded `BANNON_v150.html` is **exactly 5,614,597 bytes**, identical to main's file (SHA `70752044…`), v160, 223 `window.BANNON_*` assignments. **All five `append_bricks.py` bricks are live** (`BANNON_2K26_MODES`, `CHAMPIONSHIPS`, `MATCHTYPES`, `CREATION_EXT`, `ENTRANCE`) plus `BANNON_CREATE_SHOW_2K26` (10 hits, live object), `CREATE_ARENA_2K26`, `SHOWS`, `GODWITHIN_ISLAND`. The "0/28 at score 2, 0% appended" line and CHECKPOINT's "appended/live 0%" are stale — formal re-score still needs a fresh census, but the A0 append is done on main.
- **Still NOT appended (0 hits in live file):** the 4 `append_bricks_modes.py` bricks (RENAMES / MODE_SCREENS / SETTINGS / HUDS), `BANNON_2K26_CREATION`, `BANNON_RING_NSIDED`, `BANNON_HIDDEN_ASSETS`. Web-upgrade's html (7,969,022 B, SHA `ac4b8949…`) cannot be verified from here (connector refuses large files; search indexes main only) — VM grep is the authoritative check.
- **Marker bug confirmed live:** `append_bricks.py` builds markers from filenames (`2K26_MODES`, underscore) but bricks use spaces (`2K26 MODES`); filename markers match nothing in the live file. Running it unpatched would **double-append** the 5 bricks. Fix `marker()` to exact space-separated headers first.
- **Merge order (prepared, nothing executed):** #387 → #392 → #393 → #391 (only after the 7 ring GLBs are VM-pushed; then close #389 as the duplicate — Mars/owner call) → #394 → #388 → #198 → #386 (all three need VM rebase first — dirty) → #148 → #130 → #147 (blocked on base PRs #142/#117, not on web-upgrade) → #382 stays draft → append PR (modes+creation) → web-upgrade→main sync → redeploy → fresh `phone_play` census. Mars review required throughout; zero reviews exist.
- **Hidden-assets registry push spec — NOT executed:** owner said the 399 KB registry **goes into the game**. File parses: **819 props, 800 hidden / 19 creator-known, 456.89 MB `.mcd`, 2,221 `.dds`, 738 `.hkt`**, 427 still `unknown` category, target GLB `assets/props/2k26/<dir>.glb`. Branch `muse/hidden-assets-wiring` **verified non-existent** (404) and base `2ce41ce0` verified — but no PR was opened: opening it is a write needing fresh approval, and none was given in this task. Exact spec in lane file: 3 files to `tools/wwe2k26/bricks/` (HTML + JSON + registry) + CHECKPOINT-first entry + `assets/props/2k26` in both deploy lists, commit message, PR title/body, `push_files` execution path.
- Lane file: `bannon-missing-append-merge.md`. Exact VM commands in its §4–§5 (append modes+creation after marker fix, deploy-tree additions in both lists incl. `assets/props/2k26`, ring/weapons/TNA binary pushes, rebase commands, sync PR spec, `phone_play` census with baseline 617,185 tris / 77 skinned / 75 programs and what `report.json` must show).

## §2 replacement map — 12 areas, status

| Area | Status after this run |
|---|---|
| 2A Main menu + mode hub | 2K slot map verified (48 tiles, 31/48 mapped, 17 unmapped; real main-menu file is `SmartMenu_Screens.jsfb`, not `MainMenu_Screens.jsfb`). Bannon tiles: branding art per tile — see branding row. Not wired (screen files not extracted). |
| 2B Character select + CAW renders | In-engine render pipeline is the rule (2K cards are live 3D renders, not PNGs). 936 charIds audited; registry verified (255 charIds, 225 named, 40 with model); stock GLBs in repo under `assets/models/2k26/` — 99 wrestler dirs; Bannon canon cast 34 dirs in `assets/characters/`. Zero character GLBs on local disk. 80-stock-GLB texture queue (#359–#367) and Cody/Punk/AJ/Flair 16-influence claim NOT re-verified. |
| 2C HUD | 69 `ingame_HUD` layouts catalogued; `K26_HUD_LAYOUTS` 30/69 re-check unverified (HTTP 429 during lane 4). 1v1 shape only in Bannon today. |
| 2D Showcase / Story Mode | **136 book matches verified (item 1)** vs 88 base slots — schema must extend by 48. 2K26 Showcase is a path registry only, not parsed `.jsfb`. RTR gated on clips (932 verified moves, 4,779 undecoded). Generated MP4 plan: 102 clips floor (now 136 chapters × 3 = 408 clips — re-plan the volume; see §"What changed"). Voice/music picks landed (item 8). `CUTSCENES.json` does not exist on main or web-upgrade; `assets/story/` absent on main. No MP4s yet. |
| 2E Universe | Tier 0 decoded (item 3): 29 named Universe shows, 156 match-creator configs, 479 MyGM stars. `UniverseData.jsfb` values now in JSON — wiring is the gap (Tier 0 brick not appended). |
| 2F Island / God Within | 408 `.jsfb` decoded → 637 KB compact tables (prior work); quest `Story_*.jsfb` (16) still no source. Island quest markers/medallions/tarot cards in hidden-assets registry. |
| 2G Create suite | CAS 200 slots / CAA 37 profiles / CAC 99 belts registries in hand; Tier 0 entrance/victory data decoded (631 + 606 sets). Screen files not extracted (item 6). |
| 2H Branding — 20 surfaces | **137 files on disk; 66 at target px, 26 keep-resize, 45 re-make, 203 missing. 3 brands complete (NETFED, PROVING, SANDLOT 20/20).** Correction: brief's prior status (127 files, 26 keep, 71 re-make, 243 missing, 0 at target) was stale — predated the gap-5 run. Verified at audit start: 137 files, 62 at target, 49 re-make, 203 missing; `INDEX.md` matches exactly. **Generated this run:** re-make batch 3 — 4 wordmarks at 2048×512, PIL-verified AT-TARGET after LANCZOS downscale from generator-native 3200×800: AWE, BANNON, HOLLYWOOD, IRONDOJO. Old wrong-aspect files moved to `superseded-wrong-aspect/` (26 total now). AT-TARGET 62 → 66, re-make 49 → 45. Next batch listed in lane report §1.2 (JPCW, LEGACY, LUCHA, MAPLE wordmarks; then NWC, OCTAGON, RISING, SHINOBI), then 16 apron-fronts, 29 remaining 05–08 re-makes, 203 new surfaces. |
| 2I Videos / tron / show graphics | `.bk2` in hand (item 7: 3 repo + 11 mod zips). Bannon ships MP4/WebM. No MP4s generated yet. Tron textures in hand (56 2K26 kit textures). |
| 2J Audio / voiceover | **Picks landed (item 8).** Audio in repo: "75 entries, 35,637,111 B" exact — but on **web-upgrade only** (`assets/audio/2k26/`, 74 OGG + `clips-manifest.json`); dir **does not exist on main**. Main `assets/audio/` has 44 Bannon music files (412.31 MB) + `wwe2k26-audio-registry.json` (89 `.pck` banks, `MusicList.jsfb` still unextracted). `assets/audio/bannon/` does not exist on main. Nothing wired; `BANNON_JUKEBOX` exists in-engine with no track list. |
| 2K Belts / titles / MITB | 99 belts registry in hand; geometry 2.3 GB unextracted (bf01/02/03 — needs `.cak`/bakedfile extraction). Display names now available via Sdb (714,104 strings). MITB tiny files decoded in Tier 0 (item 3). |
| 2L Removed features | Prior research stands: diving ladder finisher returned in 2K25 (wire 2K25 form); Break-Out Finisher last 2K20; cage-top finishers never removed; OMG system last 2K20. No ladder/cage finisher clip in hand yet — clip-name search in 2K26 banks is the cheapest route. |

## What changed vs the map's §4 (stale lines to correct)

1. TXT "not found" — **false.** Books are in the repo root; 136 matches verified.
2. Tier 0 / Sdb "0 decoded" — **false.** Both decoded on main; handoff doc `docs/HANDOFF_2K26_100_PERCENT.md` §3/§4 is stale — fix it, do not re-run decodes.
3. "0% appended / 0/28 at score 2" — **false for the append.** A0 bricks are live on main; formal re-score still needs a fresh census.
4. "36 of 102" 2K19 PNGs — **stale.** 102/102 on disk; texmap closure verified (775 entries, 0 orphans).
5. Branding "127 files / 0 at target" — **stale.** 137 files, 66 at target, 3 brands complete.
6. Unrar install "failed" — **stale.** unrar 7.00 + bsdtar 3.7.2 installed; RAR5 extraction works.
7. VM "unreachable (curl 000)" — **stale at time of check.** HTTP 200 repeatedly this evening (root + build). SSH/RDP not probed.
8. 2K26 Showcase "89 files in hand" — **overstated.** Path registry only; no `.jsfb` binary parsed; `Features/Showcase/` does not exist in the repo.
9. PR count — **27 open** (new #393 Audio v5; #386 dirty).
10. TNA TIM PNGs — **168, not 160.**

## What was actually gotten (bytes/files this run)

- OTTR `.txt` books downloaded: 18 files, 3.5 MB, `~/workspace/bannon-ottr-txt/` + grep outputs (4,705 + 2,293 lines).
- `.cak` archives extracted: 8 files, 1,391,560,722 B, `~/workspace/bannon-mods/extracted/` (+ per-archive `7z l` listings in `~/workspace/bannon-mods/listings/`).
- Branding generated: 4 wordmarks at 2048×512 (AWE, BANNON, HOLLYWOOD, IRONDOJO), PIL-verified.
- Voice/music picks: verified and attached (no files generated — picks + registry plan).
- No new PR opened, no merge executed, no binary pushed in this run.

## What was wired (into the game / repo)

- **Verified live on the playable build (main @ `eb352e4`):** 5 `append_bricks.py` bricks + `BANNON_CREATE_SHOW_2K26` + `CREATE_ARENA_2K26` + `SHOWS` + `GODWITHIN_ISLAND` + Sdb brick `BANNON_SDB2K26` (9 hits). These were already live — this run verified them; it did not put them there.
- **Prepared, not executed:** Tier 0 brick wiring (append scripts must add it — none lists it today), modes+creation append (after marker fix), hidden-assets registry PR spec (branch `muse/hidden-assets-wiring` verified non-existent, base `2ce41ce0` verified), merge order #387→#392→#393→#391→#394→#388→#198→#386→#148→#130→#147.
- **Not wired:** branding pack, 2K19 textured arenas (structurally verified, unrendered/unchecked — zero renders of the 8 arena GLBs), 75 audio clips, all videos / `CUTSCENES.json` (missing), Tier 0 brick, modes bricks, `BANNON_RING_NSIDED`, `BANNON_HIDDEN_ASSETS`.

## What is now live on the playable build

Live state remains: ring kit (PR #351) + chop clip 4662 (PR #353) as the only *gameplay* pieces, plus the A0 append bricks verified live above (modes/championships/matchtypes/creation-ext/entrance, create-show, create-arena, shows, GodWithin Island, Sdb). **Nothing new went live in this run** — no append, merge, or binary push was executed. The 2K19 textured GLBs exist in `~/workspace/bannon-stages-textured/glb-arena-textured/` — not yet in the repo, not yet rendered/eye-checked, not yet on the build.

## What genuinely still needs doing (exact next steps, in order)

1. **Fix the stale handoff** (`docs/HANDOFF_2K26_100_PERCENT.md` §3/§4 + CHECKPOINT.md): Tier 0 + Sdb are decoded; A0 append is live. Do not re-run decodes.
2. **Fix the append marker bug** (`marker()` to exact space-separated headers) before any append run — otherwise the 5 live bricks double-append.
3. **Wire Tier 0:** add the Tier 0 brick to the append scripts, run append (modes + creation + Tier 0), verify `BANNON_2K26_TIER0` in the live file.
4. **Mars review + merge queue** in the order in §10 above; rebase #388/#198/#386 (dirty) on a git-authed machine; close #389 as the duplicate of #391 after the 7 ring GLBs are VM-pushed.
5. **Open the hidden-assets registry PR** (`muse/hidden-assets-wiring` from `2ce41ce0`, 3 files to `tools/wwe2k26/bricks/`, CHECKPOINT-first, `assets/props/2k26` in both deploy lists) — owner already said the registry goes into the game.
6. **VM run (VM is reachable again):** Aurora `.cak` contents (8 packs, Colosseum first), ERAS full re-download (1,588,452,261 B), og-chamber fresh link, announce-table `.mcd` pull + measure, 7 unknown CAKs catalog, `.mcd`→GLB batch for the 806 unconverted props, GLB/binary pushes (7 ring GLBs, weapons, TNA #382, PR #389), `phone_play` census.
7. **Render + eye-check the 8 textured 2K19 arena GLBs** (781/866 meshes, 39 procedural screens, 46 unmapped on PBR fallback) — structural verification is done; visual check is not.
8. **Story Mode re-plan for 136 matches:** cutscene volume is now 136 chapters × 3 = **408 MP4s** (was 102), VO/music volume scales with it; extend the chapter schema past the 88 base slots. Owner calls open: B2 15 vs 17 matches; B4 gatekeeper assignment (do not assign).
9. **Branding:** next batch — JPCW/LEGACY/LUCHA/MAPLE wordmarks, then NWC/OCTAGON/RISING/SHINOBI, then 16 apron-fronts, 29 remaining 05–08 re-makes, 203 new surfaces (batches of 4).
10. **UI:** pull the priority screen files (~2.6 MB known sizes) with the repo walker on the VM — `SmartMenu_Screens.jsfb`, `MatchSelectMenu_Screens.jsfb`, `ingame_HUD` 1v1/tag/triple/fatal-4-way, `CreateShow_Screens.jsfb`, GhostWriter 22 files, `MusicList.jsfb`.
11. **Voice/music:** Stability AI registration + credit before shipping Stable Audio; then generate/record Book 1 VO + themes (Kokoro / ACE-Step, local, unlimited).

## Lane files (all ~/workspace/)

- `bannon-missing-txt-showcase.md` — TXT grep, 136 matches, Showcase rebuild schema
- `bannon-missing-tier0-sdb.md` — Tier 0 + Sdb verification
- `bannon-missing-cak-announce.md` — .cak extraction + announce table
- `bannon-missing-ui-bk2.md` — UI inventory + .bk2 in hand
- `bannon-missing-voice-music.md` — voice/TTS + music picks
- `bannon-missing-art-assets.md` — branding/arenas/characters/audio/videos audit + 4 wordmarks
- `bannon-missing-append-merge.md` — append/sync/census/merge queue + registry push spec
- Data: `bannon-ottr-txt/` (18 books + grep outputs), `bannon-mods/extracted/` (8 `.cak`s), `bannon-mods/listings/`
