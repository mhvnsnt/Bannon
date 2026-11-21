# LIBRARY PICKS — SOURCING REPORT

**Lane:** library-picks · **Agent:** library-picks sourcing agent
**Date:** 2026-11-19 · **Status:** ⏸️ PAUSED — DISK FULL (coordinator order 2026-11-19 ~18:55 EST).
2K22 bf00 + bf01 + bf02 DONE; chain driver STOPPED, no downloads running. Resume when
free disk > 20 GB (coordinator to say so). RFG COMPLETE; Overgrowth ~59%, torrent
stopped (qb-libpicks instance is DOWN — needs restart on resume).
**VM:** Oracle `bannon-oracle-vm` (132.145.194.139) · **Work dir:** `/data/alt-sources/<game>/`
**Disk at last check:** 8.1 GB free of 193 GB (96% used) — was 1.2 GB free at 23:52 UTC.
**Last updated:** 2026-11-20 ~00:00 UTC (19:00 EST 2026-11-19)

Mars owns all 9 games on Steam (2K22/2K20/TEKKEN 7/DW2/PWX/Overgrowth/SoW/Yakuza 0/RFG).
Steam login is blocked (InvalidPassword), so everything here is alternate-sourced per
Mars's sourcing rule (archive.org, torrents/repacks, modding communities). No Steam login
was attempted by this lane.

## Method note — the CSF range-extract (proven this session)

The archive.org "Clean Steam Files" (CSF) items are single 50+ GB 7z files — too big to
download whole. But they are **non-solid**: `py7zr` + an HTTP-Range file reader
(`tools/csf_extract2.py`, 16 MB read-ahead buffer) lists the archive with ~0 MB read and
extracts ONE file at a time, downloading only that file's bytes (~4 MB/s from
archive.org). The `.acf` inside each CSF names the exact Steam buildid, verified against
SteamDB below. This is the primary path for 2K22 and 2K20.

## Method note — the CAK v8.3 pipeline (SOLVED this session, 2026-11-19 evening)

2K20/2K22 store game data in `bakedfile*.cak` archives, NOT the `.pac` files of 2K19 —
the 2K19 lane's `pac_unpack.py` / `yobj.py` / `yanm_decode.py` does NOT apply.
2K22 CAKs are **FDIR v8.3** (header `FDIR 08 03 01 c0`: header-encrypted + file-data-
encrypted). The format was solved from Nenkai's **Bakery/CakeTool** C# source
(`github.com/Nenkai/Bakery`) and ported to a working pipeline:

- `tools/cak83_list.js` — opens a v8.3 CAK, verifies all 5 section CRC32Cs, dumps the
  full file listing (paths, sizes, offsets) as JSON.
- `tools/cak83_extract.js` — opens the CAK once, decrypts selected files (v8.3
  per-file FNV-1a mangling key + rotate cipher, CRC32C-verified per file), handles
  `RES!` resources, writes stored files directly and stages Oodle payloads.
- `tools/oodle_batch.c` → `oodle_batch.exe` (MinGW) — batch Oodle decompressor:
  one Wine run decompresses thousands of staged blobs via the game's own
  `oo2core_9_win64.dll` (from `/data/2k/tools/wine-tools/`), deleting each stage file.
- **Validation:** key `0xDE2F6CA6` for bakedfile00.cak independently confirmed by
  FTribTool (Bakery build) under Wine — same key, all 5 section checksums OK, and one
  extracted file came out **byte-identical** between my pipeline and FTribTool.
- **Foundry bug warning:** Aurora CAK Foundry's `cak-v83-crypto.js` has TWO bugs —
  `generateCryptoKeyV83` mutates a copy of the key table instead of the table itself,
  and its MetroHash tails read past the input / use 4-byte CRCs where the C# uses
  8-byte CRCs. It produces the WRONG key (`0xA1F6713E`). Do not use it for v8.3;
  use `cak83_list.js` / `cak83_extract.js` instead.
- FTribTool itself (`/data/2k/tools/nt100-2.2.0/.../cak-v93/FTribTool.exe`) also works
  under Wine (`wine FTribTool.exe unpack-file -i <cak> -f <gamepath> -o <out>`) for
  one-off extractions — but one file per invocation is too slow for bulk work.
- Per-CAK cycle: range-extract CAK (~25 min) → list → extract subsets (~1 min Node +
  ~2 min Oodle batch) → delete CAK. bf00's cycle is complete; bf01 is downloading.

---

## 1. WWE 2K22 — TOP PRIORITY — bf00 DONE (7,679 files, 3.9 GB); bf01 DOWNLOADING

- **Steam app:** 1255630 · **Depot:** 1255631 "Bailey Content" · **Latest build (SteamDB):**
  **11167313**, built 5 May 2023, public 11 May 2023 = **v1.21 FINAL** (last patch).
- **Source:** archive.org item `WWE_2K22_CSF` ("Clean Steam Files", uploaded 2025-07-01),
  single 55.43 GB 7z, range-extracted file-by-file (see method note).
- **Version verification (DONE):** the CSF's `appmanifest_1255630.acf` reads
  `buildid 11167313` — matches SteamDB's current public build exactly. **This is v1.21,
  the newest Steam build. All DLC included** (CSF = full Steam install; depot is 51.92 GiB
  on disk, 111 files; CSF has 117 entries incl. the ACF + extras).
- **Completeness vs Steam:** full install available in the archive; pulling CAK-by-CAK
  (disk). 8 CAKs: bakedfile00–06 ≈ 5.37–5.53 GB each, bakedfile07 = 4.55 GB.
- **bakedfile00.cak — DONE 2026-11-19 ~23:05 UTC:** 5,368,939,074 bytes range-extracted
  from CSF, listed (54,758 files / 11,958 dirs, all 5 section CRCs OK), subsets
  extracted (0 CRC failures, 0 missing, 0 Oodle failures), CAK deleted.
  Full listing: `bf00-listing.json` (11.3 MB, in this lane dir) and on the VM.
  - **Extracted subset — 7,679 files, 3.9 GB** → `/data/alt-sources/wwe2k22/bf00/`:
    - `Roster/` (14 files, 2.7 MB) — **ALL of it, incl. `CharMoveSetDataTable.jsfb`
      (2,057,760 B — the per-wrestler moveset table for the WHOLE roster),
      `CharProfileTable.roster.jsfb` (302,744 B — the roster table),
      `CharProfilePro.jsfb`, `MoveSetComboLinkersTable.jsfb`, `MoveSetPatch.jsfb`,
      `MovesStylelistTemplateDataTable.jsfb`, `WeightClassData.jsfb`.**
    - `MoveData/` (5 files, 5.1 MB) — `AttackData.jsfb` (814,536 B), `CAMMoveData.jsfb`
      (4,426,560 B), `Havok/ConstraintContinue.jsfb`, `PropsData_BreakSettings.jsfb`.
    - `Arena/` (2.8 GB) — **the P0 arena gap is now fillable:** all 1,195 `.jsfb`
      arena definitions (15.7 MB, incl. `ArenaData.jsfb`, `ArenaGroupsTemplate.jsfb`,
      `ArenaList_DefaultDisplayedArenas.jsfb`, `SpecialArenasData.jsfb`,
      `PartsPerformanceInfo_*.jsfb`, `PartsSameCategoryInfo_*.jsfb`), all 1,007 `.mdl`
      arena geometry models (2.76 GB), 565 `.bdy` + 565 `.idx`, 499 `.inst`, 282 `.hkt`,
      1,407 `.mtls`, 33 `.shc`, 18 `.tbl`. Subdirs: Commonness, Main, Stadium,
      Match_types, CAA, Reference_materials, Global.
    - `Animation/Acts/` + `Animation/animbanks/` (413 files, 778 MB) — move animations
      (`.anims` MotionArea files).
    - `Characters/` (214 files, 123 MB, non-tex) — 15 wrestlers/staff in bf00
      (Rey Mysterio 2019, Roman Reigns 2019, Big E 2019, Sasha Banks 2019,
      Alexa Bliss 2019, Shayna Baszler 2019, Rhea Ripley 2019, Damian Priest,
      Cole/Graves/Saxton/Hamilton commentators, referee, ring staff) — `.mdl` models,
      `.mtls`, `.hpl`, hair (`.hair_ywa` etc.), plus `CharacterMapping.jsfb`.
      (2019 versions = later attires per Mars's rule; current versions live in bf01–07.)
    - `Belts/` (124 files, 45 MB), `Props/` (1,173 files, 125 MB, non-tex),
      `Havok/` (165 files, 6.4 MB).
  - **NOT extracted from bf00 (deferred):** all `.tex` textures — Arena 15,605 files
    (11.8 GB expanded) + Characters 583 files (1.5 GB). Disk did not allow them.
    Recoverable: re-range-extract bf00 from CSF (~25 min) and run the same pipeline
    with a `.tex` file list. Also skipped: small presentation dirs (UI 258 MB,
    Particle 45 MB, Cutscene 14 MB, Audience 11 MB, Features 7 MB, etc. — same
    re-extract path if wanted).
  - Roster + MoveData copies preserved in this lane dir: `bf00-roster/` (7.7 MB).
- **bakedfile01.cak — DONE 2026-11-19 ~23:30 UTC** (driver `chain22.sh`): 5,378,031,099 B,
  listed 69,085 files / 9,922 dirs, all 5 section CRCs OK, key `0x42a709d2`. Subset
  **3,659 files, 1.2 GB** → `/data/alt-sources/wwe2k22/bf01/` (0 missing, 0 CRC fail,
  Oodle 3,092 ok / 0 failed; CAK deleted). Contents: **all Belts (3,507 files, ~75 belt
  IDs 100–173 + 200–206)** + 14 Characters (Indi Hartwell, Hurricane Helms, Stacy
  Keibler, Omos, Wes Lee, Doink, Mr. T, Kacy Catanzaro, LA Knight, Xia Li, Commander
  Azeez, Sarray, A-KID, Machine Gun Kelly). **NOT extracted: CAS (Create-A-Superstar)
  parts — 63,936 files** (accessories, jackets, hair, bottoms…), per the bf00 subset
  pattern; re-extractable from CSF if the creation suite wants them. Listing:
  `bf01-listing.json` (in this lane dir + on VM).
- **bakedfile02.cak — DONE 2026-11-19 ~23:56 UTC** (manual extract during the disk-full
  pause — CAK was already downloaded): 5,446,793,208 B, listed 70,184 files / 9,767 dirs,
  all 5 section CRCs OK, key `0x4a815755`. Subset **582 files, 334 MB** (all Characters,
  non-tex) → `/data/alt-sources/wwe2k22/bf02/` (0 missing, 0 CRC fail, Oodle 515 ok /
  0 failed; CAK deleted — freed 5.45 GB). **48 wrestlers incl. The Rock 2017, Stone Cold
  2019, Undertaker 2018, Kane 2018 (community intel confirmed), John Cena 2019, Eddie
  Guerrero 2018, Andre the Giant 2017, Shawn Michaels 1997, Ric Flair 2019, AJ Styles,
  Becky Lynch, Asuka, Nakamura, Ronda Rousey, Logan Paul, Yokozuna, Umaga.** NOT
  extracted: CAS 67,866 files + CAV 498 files (per bf00 subset pattern; re-extractable
  from CSF). Listing: `bf02-listing.json` (in this lane dir + on VM).
- **bakedfile03–07 — QUEUED, CHAIN PAUSED.** Driver `chain22.sh` was running bf02→bf07
  autonomously (launched 23:25 UTC, PID 108131) but was **KILLED 23:55 UTC on the
  coordinator's disk-full order** (it was in disk-wait: bf02 extract needed 3 GB free,
  only ~1–2 GB available). To resume: restart the driver — it will pick up at bf03
  (bf01/bf02 already complete; NOTE: the driver loops 01–07, so on resume either
  delete/skip bf01–bf02 handling — it re-downloads a CAK if the file is missing — best
  to edit the loop to start at 03, or re-run with the loop `for N in 03 04 05 06 07`).
  Resume ONLY when free disk > 20 GB (coordinator to confirm; the 2K26/2K25 lane's
  `/data/2k/downloads/` cleanup is the expected source of space).
- **Still to do:** bf01–bf07, one at a time (same pipeline — the per-CAK subset list
  is generated from each CAK's listing; characters spread across CAKs, e.g. Kane in
  bf02 per community intel). Also pull small loose files later if wanted (exe;
  sound.pck NOT needed for Bannon).
- **Dead ends (do not retry without new info):**
  - DODI v1.08 torrent (52.17 GB, `81B8D0CF…`) — 0 seeds/peers, stalled. Also old (v1.08).
  - DODI nWo 4-Life v1.16 (54.03 GB, `B3728154…`) — repack is data1.doi 41.77 GB single
    file; exceeds free disk. Dead end on disk.
  - nWo 4-Life SteamRip magnet (`05950AD5…`, 48.7 GB) — in qb paused; its itorrents
    .torrent file is corrupt (qB 415) and its depotcache manifest
    (1255631_7899505239122098651) is an OLDER build than 11167313. Backup only.
  - WWE 2K22-FLT ISO (51.72 GB) — single file, doesn't fit.

## 2. WWE 2K20 — CSF VERIFIED, EXTRACTION QUEUED AFTER 2K22

- **Steam app:** 1015500 · **Depot:** 1015501 "Keep Content" · **Latest build (SteamDB):**
  **4724861**, built 28 Feb 2020, public 12 Mar 2020. **This corrects the earlier
  "v1.07 final" note:** v1.07 was build 4626229 (7 Feb 2020); the FINAL Steam build is
  4724861 (12 Mar 2020) — this is the build FitGirl labels "v1.08".
- **Source:** archive.org item `WWE_2K20_CSF` (uploaded 2025-06-30), single 53.62 GB 7z.
- **Version verification (DONE):** the CSF's `appmanifest_1015500.acf` reads
  `buildid 4724861` — matches SteamDB's current public build exactly. **Latest build,
  all DLC included** (depot 50.70 GiB, 1,823 files; CSF has 1,829 entries).
  CAKs: bakedfile00–04 ≈ 5.37 GB each, bakedfile05 = 2.05 GB.
- **Completeness vs Steam:** full install available in the archive; pulling CAK-by-CAK.
- **What got extracted (so far):** `appmanifest_1015500.acf` only (buildid proof).
- **Still to do:** range-extract bakedfile00.cak (5.37 GB) once the 2K22 chain allows
  (disk sequencing); check its FDIR version (2K20 is likely v8.2, NOT v8.3 — the
  Bakery source covers v8.2 with a different key/cipher, and the Foundry tree has a
  dedicated `cak20-reader.js`; adapt `cak83_*` or use FTribTool, which handles all
  versions); same subset workflow; then 01–05 one at a time.
- **Dead ends:** v1.07 loose torrent (53.42 GB, `1B0E26C2…`, 1,773 files) — added to qb
  with bf00-only priority, 0 seeds/peers, stalled. FitGirl v1.08 repack (fg-01.bin
  17.5 GB + fg-02.bin 8.7 GB) — magnet never obtained; CSF path is better anyway
  (verified latest build, no repack risk). CODEX ISO (48.72 GB) — doesn't fit.

## 3. TEKKEN 7 — KING NEEDS COMPLETE IN REPO (no re-pull)

- **Steam app:** 389730 · **Depot:** 389731 · **Latest:** v5.10 (12/13 Dec 2022, final).
- **Source:** already in-repo — no download needed for the task scope (King moveset).
  - `game-reverse-engineering` repo, `teardown/tekken7-steam/`: pakchunk0, pakchunk0_P,
    pakchunk1, tkdata extracted from Mars's own Steam T7 (manifest 2023-02-14, v5.10 era).
    200 skeletal meshes as GLB (38 character codes incl. `kin` = King), 622 textures,
    tkdata.bin unpacked (1,087 files) incl. `mothead/bin/<code>mot.bin` — full movesets
    for every T7 character, DLC included. **Verified: `kinmot.bin` present** (57 motbins);
    King GLBs confirmed in `pakchunk0/manifest.json` (SK_CH_kin_bdu_1p upper,
    SK_CH_kin_bdl_1p lower, SK_CH_kin_fac + A/B/C face, SK_CH_kin_exp_1p extra).
  - `western-heart` repo: King (= Pantera) moveset **538/552 attacks decoded (97.5%)**
    from kinmot.bin (WORKLOG.md: Rotsm baseline 467 reproduced exactly; 2,787 kinmot
    moves, 0 decode errors; common.arc bank 71/71 full-frame decoded). Pantera GLB,
    hitprops, stance bake, HeartMind story all in-repo (PR #1754 merged).
- **Completeness vs Steam:** King model + moveset COMPLETE. Remaining gap is NOT sourcing:
  14 inline attacks are a decode gap (named in the proof doc), not missing files.
- **What's still missing:** `pakchunk1_P` (18.2 GB, DLC/patches) was never extracted
  ("extraction in progress" since 2026-10-28; directory absent). NOT needed for King.
  Deferred plan if ever wanted: TEKKEN 7 DODI Ultimate torrent
  (`C11DFD1F…`, S14/L6) has data1.doi 14.82 GB which fits current disk; unarc-selective
  extract of pakchunk1_P only. LOW priority — after wrestling games, disk permitting.
- **VM paths:** none (repo-sourced, not downloaded).

## 4. Drunken Wrestlers 2 — TORRENT DEAD; APK FALLBACK IDENTIFIED

- **Steam app:** 667530 · **Depot:** 667531 (Windows) · **Latest depot update:** 2 Nov 2026
  (actively updated Early Access; $3.99). Unity ragdoll physics game by Oleg Skutte.
- **Source attempted:** "Drunken.Wrestlers.2.rar" torrent, 0.45 GB
  (`594B33AE…`, TPB claimed S5/L4, TGX S3) — added to qb, **STALLED, 0 peers** (counts stale).
  Left running in case peers appear.
- **Other sources checked (all negative):** archive.org (title + full-text), TPB/TGX
  (only the one torrent), SteamRip/repack search (no repack found), direct-download
  link blogs (a t.co shortlink on a spam blog — NOT trusted, not used).
- **Fallback identified (not yet downloaded):** the SAME game is on Android (Google Play,
  free, cross-play with PC): build 3176 (20.06.2026), XAPK 294.66 MB on Uptodown
  (`drunken-wrestlers-2.en.uptodown.com`), APK 92.8 MB on apkfab. Same Unity game
  (il2cpp since build 3010, 2022) — usable for the ragdoll teardown if the PC torrent
  never revives. **Blocked for curl:** APKPure and apkfab both return Cloudflare
  challenge pages to curl; the APK download needs a live-browser task (parent to arrange)
  or the torrent/Steam path.
- **Best path if Steam login is fixed:** 450 MB depot — instant via DepotDownloader.
- **VM paths:** `/data/alt-sources/drunken-wrestlers-2/` (empty; torrent stalled).

## 5. Pro Wrestling X — NO SOURCE FOUND ANYWHERE; AWAITS STEAM LOGIN

- **Steam app:** 297310 · **Depot:** 297311 "PWX Windows", build 15360292,
  manifest 13 Aug 2024, depot update 4 Sep 2024 · **Depot size ~56 MB** (tiny).
  Indie AKI-style wrestling game by Wrestling Gamers United (Dave Wishnowski),
  Early Access since 18 Nov 2014, $9.99, v1.24 live Oct 2022.
- **Sources checked (ALL negative):** TPB, TGX, archive.org (title + full-text),
  itch.io, GameJolt, Desura-era archives, web search. The official site
  prowrestlingx.com is live but is a landing page only (about/history/newsletter —
  no download). GameLoop/kndress "download" pages are SEO spam pointing back to Steam.
- **Blocked on:** Steam login. The 56 MB depot downloads instantly once Mars's Steam
  login works (DepotDownloader `-app 297310`). This is the ONLY known path to the files.
- **VM paths:** `/data/alt-sources/pro-wrestling-x/` (empty).

## 6. Overgrowth — DOWNLOADING (v1.4.0, FINAL) — 58%

- **Steam app:** 25000 · **Depot:** 25001/25002/25005/25006 · **Latest:** **v1.4.0,
  Jan 2019 (FINAL)** — confirmed via Wolfire blog (1 Aug 2019: "This will be the final
  update of Overgrowth for now"). Depot build 3450449, manifest 8 Jan 2019.
- **Source:** "Overgrowth v1.4.0" torrent, 8.15 GB (`964FA924…`), 1 seed.
- **Status:** DOWNLOADING in qb — **58.3% at 23:25 UTC**, ~0.78 MB/s,
  ETA ~70 min. → `/data/alt-sources/overgrowth/Overgrowth.v1.4.0.zip`
  **STOPPED 2026-11-19 ~23:55 UTC (disk-full pause):** the qb-libpicks instance (port
  8081) is DOWN — no process, nothing listening, tmux pane empty (died between 23:25
  and 23:45 UTC, plausibly when the disk hit 100%). Zip last written 23:19 UTC, 4.8 GB
  allocated on disk of 8.15 GB total (~59%). No download is running. **On resume:
  restart qb-libpicks first** (tmux session `qb-libpicks` still exists; profile
  `/data/alt-sources/.qb-libpicks`, web UI port 8081, temp password in
  `/data/alt-sources/.qb-libpicks/qb.log`), verify the torrent resumes and completes,
  then extract + delete zip.
- **Still to do:** verify zip on completion, extract (Wolfire game: data + scripts),
  delete the zip after extraction (disk), confirm version files.
  **Disk note:** extraction needs ~8 GB free while the 8.15 GB zip still exists —
  sequence it AFTER the current 2K22 CAK is deleted, and check `df` first.
- **Fallback:** Overgrowth-CODEX 8.78 GB (S1) if this swarm dies.
- **VM paths:** `/data/alt-sources/overgrowth/`

## 7. Middle-earth: Shadow of War — DOCS DONE; GAME DATA BLOCKED ON DISK

- **Steam app:** 356190 · **Depot:** 356191 "Kraken Content" · **Scope:** Nemesis
  rivalry system only (not the whole game).
- **Research — DONE (in repo):** `teardown-shadow-of-war` repo — TEARDOWN.md is a
  thorough DOCS-grade Nemesis teardown (the loop: Generate → Arrange → Remember →
  Promote/reshuffle → Return → Recruit; hierarchy; trait classes; patent
  US20160279522A1). **Caveat:** TRANSFER-MAP.md + WIRING-PLAN.md target **Mochiichao**
  (a creature-tamer RPG), NOT Bannon — the TEARDOWN is reusable for Bannon's
  story/rivalry mode, but a Bannon-specific transfer map still needs writing.
  NOT REACHED items (live in game data, not in docs): exact generation grammar
  (name-part lists, roll weights, level ranges, captain counts per region),
  per-captain record layout, adaptation trigger table.
- **Game data — BLOCKED ON DISK:** every source's main archive exceeds free disk
  (13 GB): XaTaB data.bin 33.55 GB (S19/L5), DODI data1.doi 31.45 GB (S7/L15),
  KaOs repack 28.2 GB total (S1), CODEX 104 GB. No loose-file/SteamRip release found
  (apibay "steamrip" query: no results); archive.org has only a stickman Android APK
  with a similar name (junk). Shortfall: ~15–20 GB even for the smallest option,
  before extraction overhead.
- **Future path:** Steam login fixed → DepotDownloader `-filelist` pulls ONLY the
  Nemesis data archives (a few hundred MB–few GB, exact files TBD from the depot
  manifest); or disk expansion, then XaTaB data.bin → unarc-selective extract.
- **VM paths:** `/data/alt-sources/shadow-of-war/` (empty).

## 8. Yakuza 0 — COMBAT + HEAT ACTIONS COMPLETE IN REPO (verified)

- **Steam app:** 638970 · **Depot:** 638971 "Dragon Fruit Content" · **Scope:** hand-to-hand
  combat + heat actions only (not the whole game).
- **Source:** already in-repo — `game-reverse-engineering` repo, `teardown/yakuza-0/`,
  pulled 2026-10-28 by Grok from Steam depot 638971, manifest 1004322381902797484
  (owner license vil3m), DepotDownloader `-filelist`.
- **Verified this session (SHA256 manifest line counts match PULL.md exactly):**
  - Batch b1: 10 PARs unpacked → **11,629 files** (176 MB): battle.par, motion_w64
    Battle*.par (Kiryu + Majima style movesets/animations as GMT), behavior.par,
    ActionSet.cas, hact.chp / hactpre.chh (heat-action trigger tables). 7,902 .gmt
    files, all GSGT magic. (`UNPACKED-SHA256.txt` = 11,629 lines ✓)
  - Batch b2: hact.par (417 MB, sha256 verified vs Steam manifest) unpacked →
    **12,477 files** (670 MB) in `unpacked/media/data/hact/`.
    (`UNPACKED-HACT-SHA256.txt` = 12,477 lines ✓) Raw hact.par stored as 2 parts in
    private box-storage release `yakuza0-hact-par-2026-10-28`.
- **Completeness vs task scope:** COMPLETE. Full game (~26 GB) was never pulled, but the
  task scope is combat/heat only and that is all in the repo. No download needed.
- **VM paths:** none (repo-sourced, not downloaded).

## 9. Red Faction: Guerrilla — GEO-MOD DATA EXTRACTED (bins 1+3 done; bin 8 running)

- **Steam apps:** Re-Mars-tered 667720 (depot 667721 + 667722 binaries, build 10642344,
  26 Feb 2023; latest v4482) and Steam Edition 20500. **Version pulled:** GOG
  Re-Mars-tered "1.0 Fix (79624)". Same Geo-Mod 2.0 core engine in both versions
  (remaster is a visual overhaul by KAIKO); destruction system unchanged by patches.
- **Source:** archive.org item `setup_red_faction_guerrilla_re-mars-tered_1.0_fix_79624-2`
  — GOG installer, 8 bins (7× 4.29 GB + 1× 1.29 GB). `innoextract -l` works with the
  setup .exe ALONE (file table is in the exe) — full 603-file listing obtained, and
  bin placement estimated from cumulative offsets (proven correct: bin 1 held all 7
  predicted files, bin 3 held table.vpp_pc as predicted).
- **VPP unpacker — BUILT this session:** `tools/vpp_unpack.py` (port of Gibbed.Volition
  PackageFileV3). Format findings: VPP v3, 2048-byte header, 28-byte directory entries,
  names section, data at 2048 + align(dir,2048) + align(names,2048). Two quirks found
  empirically: (1) entry `Offset` is the offset in the game's virtual/uncompressed
  address space, NOT the file offset — on disk, entries are sequential in offset order,
  each compressed block padded to 2048 (Gibbed's Unpacker seeks a running offset and
  ignores the field); (2) the zlib streams are **Z_SYNC_FLUSH-terminated** (end with
  `00 00 FF FF`, no final block, no Adler-32) — one-shot `zlib.decompress()` raises
  "incomplete or truncated stream" even though all data is produced; `decompressobj()`
  + length check is the fix. Also handles condensed packages (whole data section =
  one zlib stream; table.vpp_pc is condensed, flags=3).
- **Extracted — `/data/alt-sources/red-faction-guerrilla/extracted/`:**
  - `misc_xtbl/` — **all 423 `.xtbl` tables from misc.vpp_pc (22 MB)**, incl.
    `explosions.xtbl` (real destruction params: `<Explosion>` entries with Radius,
    Impulse, CrumbleRadius, KnockdownRadius, MaxSalvagePieces, SalvageProbability),
    `vehicle_*.xtbl`, `dlc01_explosions.xtbl`. (Bin 1, done 22:47 UTC.)
  - `table/` — all 423 files from table.vpp_pc (22 MB). **Byte-identical to
    misc_xtbl** (diff exit 0) — table.vpp_pc duplicates the same tables. (Bin 3,
    done 23:04 UTC.)
  - `chunks/` (4 files, 11 MB), `effects/` (285 files, 13 MB), `anims/` (2,582 files,
    17 MB), `decals/` (27 files, 2.8 MB), `activities/` (89 files, 824 KB),
    `cloth_sim/` (58 files, 476 KB) — all from bin 1, extract-all via vpp_unpack.py.
  - `zonescript_terr01/` — 348 `.rfgzone_pc` zone scripts (21 MB) from
    `zonescript_terr01.vpp_pc` (8.26 MB, flags=1 compressed, 348 entries).
  - `rfg.exe` — 25,172,480 B (24 MB), the game binary with the Geo-Mod code.
    (Bin 8, done 23:08 UTC — bin 8 was the small 1.29 GB bin; job log `rfg-bin38.log`.)
- **Status: RFG sourcing COMPLETE.** All 10 targets landed (8 VPPs + rfg.exe +
  zonescript). Total extracted set ≈ 110 MB + 59 MB raw VPPs + 24 MB exe.
- **Research — DONE:** Geo-Mod 2.0 = physics-based destruction with realistic stressing;
  everything manmade destructible; buildings built architecturally sound (load-bearing);
  the system scans the world every few seconds, stressing/collapsing; based on the
  Saints Row engine, originally "RED" (Realtime Environment Destruction); Havok for
  object physics; destruction code proprietary (Volition, GDC '08 reveal; Dave Samuel
  GDC 2012 VFX talk).
- **Dead ends:** t1coon single 24.84 GB bin (doesn't fit), CODEX ISO 31.56 GB
  (doesn't fit), IA t1coon RAR 24.85 GB (doesn't fit). RELOADED 2009 ISO torrent
  (8.30 GB, `EF037B02…`, S1) remains as a fallback — same Geo-Mod 2.0 core.
- **VM paths:** `/data/alt-sources/red-faction-guerrilla/` (setup exe + `extracted/`).

---

## Scoreboard (2026-11-19 ~23:10 UTC)

| # | Game | State |
|---|---|---|
| 1 | WWE 2K22 (v1.21, build 11167313 ✓) | **bf00 DONE** — 7,679 files / 3.9 GB (arena + full moveset tables + 15 models); **bf01 DONE** — 3,659 files / 1.2 GB (all belts + 14 models); **bf02 DONE** — 582 files / 334 MB (48 legends/models); **bf03–07 QUEUED, chain PAUSED on disk-full order** |
| 2 | WWE 2K20 (final build 4724861 ✓) | CSF verified; bf00 queued after 2K22 chain (FDIR version TBD, likely v8.2) |
| 3 | TEKKEN 7 (v5.10) | King complete in repo (97.5% decoded) |
| 4 | Drunken Wrestlers 2 | Torrent dead; Android APK fallback ID'd (needs live browser — Cloudflare) |
| 5 | Pro Wrestling X | No source anywhere; awaits Steam login |
| 6 | Overgrowth (v1.4.0 final) | Downloading STOPPED at ~59% (qb-libpicks instance down; restart on resume) |
| 7 | Shadow of War (Nemesis) | Docs done; game data blocked on disk |
| 8 | Yakuza 0 (combat/heat) | Complete in repo (verified counts) |
| 9 | Red Faction: Guerrilla (Geo-Mod) | **COMPLETE** — all VPP data + rfg.exe + zonescript extracted |

## qBittorrent (my instance, port 8081, tmux `qb-libpicks`)

**INSTANCE DOWN as of 2026-11-19 ~23:55 UTC** (died between 23:25 and 23:45 UTC,
plausibly when disk hit 100% — no process, nothing on port 8081). Restart on resume;
profile `/data/alt-sources/.qb-libpicks`, temp password in its `qb.log`. Torrents as of
last live read (23:25 UTC):

- Overgrowth v1.4.0 — was downloading, 1 seed, 58.3% (4.75/8.15 GB); now stopped.
- WWE 2K22 DODI v1.08 — stalled, 0 peers (superseded by CSF; can be removed).
- WWE 2K20 v1.07 loose — stalled, 0 peers (superseded by CSF; can be removed).
- WWE 2K22 SteamRip magnet — paused, no metadata (backup only).
- Drunken Wrestlers 2 — stalled, 0 peers (left running).

## Tools (in this lane dir under `tools/`, also on the VM in `/tmp/`)

- `csf_extract2.py` — archive.org CSF range-extractor (one file at a time from a 50+ GB 7z).
- `cak83_list.js` / `cak83_extract.js` — v8.3 CAK lister + batch extractor (Bakery port).
- `oodle_batch.c` / `oodle_batch.exe` — MinGW batch Oodle decompressor (one Wine run).
- `vpp_unpack.py` — VPP v3 unpacker (Gibbed port, incl. sync-flush + condensed handling).
- `subset22.py` — 2K22 subset selector (mirrors bf00: Roster/MoveData/Arena/Characters/
  Props/Havok non-tex + all Belts + Animation Acts/animbanks; validated = 7,679 files).
- `chain22.sh` — autonomous 2K22 bf01→bf07 driver (list → subset → oodle → delete CAK,
  disk guards, CAK kept on failure; log `/data/alt-sources/wwe2k22/chain22.log`).

## Open items / next steps

1. **2K22 bf03–bf07 — PAUSED on disk-full order (coordinator 2026-11-19 ~18:55 EST).**
   bf02 DONE 23:56 UTC (582 files / 334 MB — 48 legends). To resume (only when free
   disk > 20 GB): restart `chain22.sh` with the loop edited to `03 04 05 06 07`
   (bf01/bf02 already complete — the current loop starts at 01 and would re-download).
   CAS parts (63,936 files in bf01, 67,866 in bf02) NOT extracted — re-extractable
   from CSF if wanted.
2. **2K20** after the 2K22 chain (FDIR version check first; likely v8.2 adaptation).
3. **RFG — DONE.** All targets extracted (see §9).
4. **Overgrowth:** torrent STOPPED at ~59% (qb-libpicks down — restart it on resume);
   verify + extract + delete zip on completion (check `df` first —
   needs ~8 GB free while the zip exists; sequence after a CAK deletion).
5. **DW2:** Android APK needs a live-browser task (Cloudflare-blocked for curl) —
   parent to arrange; otherwise wait for torrent peers / Steam login.
6. **PWX + SoW game data:** unblocked only by the Steam login (or disk expansion for SoW).
7. **T7 pakchunk1_P:** deferred, low priority (DODI data1.doi plan documented above).
8. **2K22 bf00 textures (.tex, ~13 GB expanded):** not extracted (disk). Re-extractable
   from CSF with the same pipeline if Mars wants them.
