# Coverage Audit — Bethesda + GTA + Systems Games + Steam Library

**Auditor:** subagent (Bethesda/GTA/systems/Steam lane) · **Date:** 2026-11-20 ~21:30 EST
**Method:** read-only. Local sizes via `du --apparent-size`. Repo state via GitHub API
(reads only, PAT never printed). Engine state via `BANNON_v150.html` on branch
`muse/web-upgrade` (4,319,578 bytes, fetched 2026-11-20 ~21:30 EST) — grep counts
are against that file unless stated. "Wired" means code/data from the game is
present AND working in the engine; design references in comments and
"studied for a research doc" do NOT count.

**One correction to a prior record:** `godwithin-sources/INVENTORY.md` §2e claims
"Skyrim is not in his 88-game Steam list" — it IS: *The Elder Scrolls V: Skyrim
Special Edition*, 77.4 hrs, #3 by playtime in `STEAM_LIBRARY.md`.

---

## Per-game table

| Game | Files in hand (counts + bytes + where) | In the repo (PRs / branches) | Wired 100% in game (brick + verification, or honest partial) | % wired (estimate + method) | What's missing |
|---|---|---|---|---|---|
| **Skyrim** | Tooling + docs only, NO game files. `~/workspace/godwithin-sources/sources/bethesda/` = 43 MB, 672 files: xEdit shallow clone 41 MB / 581 files (record defs Skyrim/Oblivion/Morrowind/FO3/FNV/FO4/FO76/Starfield + BSA/NIF code, MPL 2.0); 13 UESP docs via Wayback 800 KB / 26 files (PACK schedules, QUST quests, DIAL/INFO dialogue, CELL/WRLD layout, NPC_ actors, ESP/BSA/strings formats); nif.xml 552 KB (GPL-3.0); BAE extractor 114 KB (no licence — reference only); fo4docs BA2 spec 39 KB. No Skyrim install anywhere (VM disk). | **None.** 0 PRs mention bethesda/skyrim in mhvnsnt/Bannon (GitHub search, verified). Nothing from `godwithin-sources/` has been pushed (INVENTORY.md §5: "No repo pushes were made from this lane"). | **No.** 0 hits for bethesda/skyrim/fallout in `BANNON_v150.html` (muse/web-upgrade). God Within mode EXISTS in the engine (`BANNON_GODWITHIN` ~L43647, `BANNON_LIFE` schedules, `BANNON_GODWITHIN_OPEN_WORLD` ~L44700) but is MDickie/Wrestling-Empire-based, not Bethesda-based. PR #186 (open, unmerged, `muse/godwithin-we-dw` → `muse/web-upgrade`, +2,845/−2, 7 files) adds the WE v1.8.0 + Devil Within brick — WE/Devil Within, zero Bethesda. No Bethesda save system, no PACK-style schedules, no QUST quest stages in the engine. | **0%** — 0 engine hits + 0 PRs + 0 game files. Baseline for Mars's 2026-11-20 ~21:03 order (per-person God Within storylines/progression/saves using the Bethesda save approach). | Everything: the actual build. Game files (Skyrim SE is owned on Steam, 77.4 hrs — DepotDownloader pull on the Oracle VM when disk allows), then a Bethesda-save/schedule/quest brick. Papyrus scripting reference also not pulled (flagged follow-up). |
| **Fallout (series)** | Tooling only, NO game files. Same `sources/bethesda/` as above: xEdit defs for FO3/FNV/FO4/FO76 (`wbDefinitionsFO*.pas`), fo4docs BA2 spec 39 KB. No Fallout install anywhere. Fallout 3 GOTY is owned on Steam (8 min playtime); Fallout Shelter also owned. | **None.** 0 PRs mention fallout in mhvnsnt/Bannon. | **No.** 0 engine hits. No Fallout system of any kind in the game. | **0%** — 0 engine hits + 0 PRs + 0 game files. | Everything; Fallout was never a named pull target beyond the shared xEdit format coverage. No Fallout-specific work exists. |
| **GTA V** | **2 peds in hand, still in .rar, unconverted.** `~/workspace/browser_downloads/sess-435172525/`: Jay-Z 1.1.rar 1,123,039 B (6 files: `head_000_r.ydd`, `hair_000_u.ydd`, `teef_000_u.ydd` + 2 `.ytd` textures — head-only ped mod, 2017); Kanye West Ped.rar 27,625,539 B (50 files: `KanyeWest.ydd` 7,357,834 B, `KanyeWest.ytd` 12,276,709 B, `.yft`, `.ymt` + ~45 .mp3 voice clips). Verified via `7z l` (listing only, no extraction). Hunts still running (browser lanes). No GTA V game install anywhere. | **Docs only.** PR #183 (open, unmerged, `muse/build-queue` → `muse/web-upgrade`, 2 files: `BUILD_QUEUE.md` + `HUNT_LEADS.md`) — the 11 non-wrestler real-person character build queue; "Docs only — no models yet… HUNT FIRST". No ped files in any repo. | **No.** 0 Sollumz, 0 Kanye/Kodak/Jay-Z in the engine. The 16 "gta" hits in `BANNON_v150.html` are Euphoria-feel comments only ("RDR2/GTA5 Euphoria: hits cause specific body-part reactions", "GTA V crowd-scatter / RDR2 physicality", "GTA IV style" stagger) + base64 font noise — design references, not GTA content. **The conversion path is UNPROVEN in this workspace:** no Sollumz anywhere (no dirs, no files), no Blender installed (`which blender` = nothing), no `.ydd`→GLB conversion has ever run here, no GTA-derived GLB exists. | **0%** — peds in hand but unconverted, unlanded, unwired. Method: 0 converted models + 0 engine assets + 0 repo files. | The whole pipeline: install Blender + Sollumz, prove one `.ydd`→GLB conversion (Kanye is the full-ped test case), rig/retarget to Bannon's skeleton, land in repo, wire as a playable model. Jay-Z is head-only — needs a body. |
| **GTA VI** | **Nothing. 0 files, 0 bytes.** No workdir, no downloads, no teardown dir. Kodak Black is in GTA VI as an NPC (launched Nov 19, 2026, PS5/Xbox) — but the model CANNOT be pulled yet: console-only, no PC version, no extraction tools exist for it. | **None** — and PR #183 explicitly rules it out: "Fortnite skins and GTA VI are not sources." | **No.** 0 engine hits. | **0%** — nothing exists to wire. Method: 0 files in hand, blocked by platform, not by effort. | A PC release + tooling, or a community model dump. Not actionable until then; Kodak's model must come from elsewhere (hunt-first queue, PR #183) if needed sooner. |
| **Shadow of War (Nemesis system)** | **No Shadow of War files anywhere.** No teardown dir in `game-reverse-engineering` (verified full `teardown/` listing), no local dirs, no downloads. Owned on Steam (6.9 hrs) but never pulled. | **Inspired-by code only, unmerged.** PR #149 (open, unmerged, `muse/industry-pull` → `main`) adds `native/include/bannon_rivalry.h` — body text: "the Nemesis pick finally has code — grudge memory, heat law, vendetta at 0.75, rematch stakes." This is Bannon-original code *inspired by* the Nemesis concept, not Shadow of War files or a teardown. No PR contains any SoW data. | **No (web engine).** 0 "nemesis" hits in `BANNON_v150.html`. The engine's rivalry graph (`BANNON_UNIVERSE` promoBattle/turnHeel/turnFace/topFeuds, 12 "rivalry" hits) is Wrestling-Empire-derived per the PR #186 doc, not Nemesis-derived. The `bannon_rivalry.h` header is native C++ in an unmerged PR — not in the web game, not verified working anywhere. | **0%** — 0 SoW files + 0 Nemesis code in the live engine. Method: engine grep + PR state. (If the PR #149 header counts as "designed", it's still 0% wired: unmerged, native-only, no web path.) | The actual Nemesis system: either pull SoW (Steam, 6.9 hrs owned) and study its real grudge/rivalry tables, or finish + merge + web-wire the PR #149 header. Decide which; right now it's neither. |
| **Yakuza 0** | **Big real teardown IN HAND (in repo, not local).** `mhvnsnt/game-reverse-engineering`, `teardown/yakuza-0/` (main branch, landed): Steam app 638970, depot 638971, manifest 1004322381902797484, pulled 2026-10-28 via DepotDownloader. Batch 1: 10 PARs unpacked to **11,629 files / 176 MB** (`unpacked/`, pure-Python PARC+SLLZ unpacker; 7,902 `.gmt` files verified `GSGT` magic). Batch 2: `hact.par` 416,931,840 B raw (stored as 2 parts in private box-storage release `yakuza0-hact-par-2026-10-28`, sha-verified) unpacked to **12,477 files / 670 MB** (`unpacked/media/data/hact/`). **Total: 24,106 unpacked files, ~846 MB.** Contents: battle params (`battle.par`), Kiryu + Majima style movesets/animations (GMT), behaviour/action-set tables, **heat-action trigger/condition tables** (`hact.chp`, `hactpre.chh`) — the exact systems Bannon wanted (heat actions → Spirit Actions). Hashes: `UNPACKED-SHA256.txt` + `UNPACKED-HACT-SHA256.txt`. Yakuza Kiwami also has a full teardown (`teardown/yakuza-kiwami/`: extracted battle/motion/hact, 1,491 per-scene HAct PARs). | **Landed in `game-reverse-engineering` (main).** 0 PRs in mhvnsnt/Bannon mention yakuza — nothing has crossed into the Bannon repo. | **No.** 0 hits for kiryu/majima/hact/heat-action in `BANNON_v150.html`. The only "yakuza" hit is a move keyword (`yakuza_kick` on Running Big Boot) — a name, not Yakuza 0 content. Heat actions, style-switching, and battle params are all still sitting in the teardown repo, untouched by the engine. | **0%** — 24k files in hand, 0 wired. Method: engine grep (0) + Bannon PRs (0). The gap here is pure wiring, not sourcing. | The wiring pass: GMT animation conversion, heat-action tables → Spirit Actions, Kiryu/Majima style movesets → Bannon style switching. Sourcing is DONE — this is the group's biggest ready-to-wire asset. |
| **Red Faction: Guerrilla** | **Nothing. 0 files, 0 bytes.** No teardown dir, no local dirs, no downloads, no docs. Owned on Steam twice (Steam Edition 2.4 hrs + Re-Mars-tered 12 min) but never pulled. | **None.** 0 PRs, 0 branches. | **No.** 0 "red faction" hits in the engine. The engine DOES have destructible barricades ("PHASE C — DESTRUCTIBLE BARRICADES", ~L39812) but they are Bannon-original code — no Red Faction data, physics, or Geo-Mod system behind them. | **0%** — nothing exists. Method: 0 files + 0 PRs + 0 engine hits. | The pull (Steam DepotDownloader when disk/VM allows) + a Geo-Mod-style destruction study, then arena/ring destruction wiring. Lowest priority of the three systems picks — the barricade feature already covers the visible half. |

---

## Steam library — all 88 games

Source: `~/workspace/bannon-verify-and-complete/STEAM_LIBRARY.md` (Mars's list, pasted
2026-11-19). Status key: **WIRED** = working in `BANNON_v150.html` on
`muse/web-upgrade` · **IN REPO** = teardown/files landed in `game-reverse-engineering`
(main) and/or an open Bannon PR · **TOOLING** = format tools/docs only, no game files ·
**NOT STARTED** = no files, no PRs, no work found. Cross-check note: per-game depth for
2K games, Tekken, and brawlers belongs to sibling audit lanes — this table is the
library-wide count only, so 2K/Tekken rows are summary-level here.

### Played (56)

| # | Game | Playtime | Status |
|---|---|---|---|
| 1 | Fire Pro Wrestling World | 133.5 hrs | **IN REPO** — `game-reverse-engineering/teardown/firepro/`: 1,792 decompiled C# files (ilspycmd 8.2, app 564230, pulled 2026-10-23); Bannon PR #114 open (doc fixes only). Engine: 1 hit, an "inspiration stack" comment only — NOT wired. |
| 2 | Borderlands 3 | 85.3 hrs | NOT STARTED (skip per STEAM_LIBRARY.md) |
| 3 | The Elder Scrolls V: Skyrim Special Edition | 77.4 hrs | **TOOLING** — see Skyrim row above |
| 4 | Wrestling Empire | 71.4 hrs | **WIRED (partial)** — the only Steam game with live engine wiring: `BANNON_LIFE` (clock/needs/money/schedules), `BANNON_UNIVERSE` (contracts/promos/rivalries), `BANNON_GODWITHIN` roam spine all live on `muse/web-upgrade`. Decompile (86 .cs, 212,870 lines) in `game-reverse-engineering/teardown/wrestling-empire/`. Match engine + CPU logic in OPEN, unmerged PRs #119/#120/#140 (all `state: open`, `merged: None`, verified via API). WE v1.8.0 + Devil Within brick in open PR #186. |
| 5 | Yu-Gi-Oh! Duel Links | 69.2 hrs | NOT STARTED (skip) |
| 6 | WWE 2K20 | 57.3 hrs | NOT STARTED — full-pull pick; no files anywhere (sibling 2K lane owns depth) |
| 7 | WWE 2K22 | 49.2 hrs | NOT STARTED — full-pull pick; no files anywhere (sibling 2K lane owns depth) |
| 8 | Dragon's Dogma: Dark Arisen | 39.1 hrs | NOT STARTED |
| 9 | L.A. Noire | 36.8 hrs | NOT STARTED |
| 10 | Yakuza Kiwami (Legacy) | 26.7 hrs | **IN REPO** — `teardown/yakuza-kiwami/`: extracted battle/motion/hact, 1,491 per-scene HAct PARs. 0% wired. |
| 11 | METAL GEAR SOLID V: THE PHANTOM PAIN | 24 hrs | NOT STARTED |
| 12 | 3on3 FreeStyle: Rebound | 18.1 hrs | NOT STARTED |
| 13 | Gang Beasts | 11.2 hrs | **IN REPO** — `teardown/gang-beasts/`: Il2CppDumper pass 1 — `dump.cs` 27 MB, `il2cpp.h` 43 MB, `script.json` 81 MB, `decompiled-signatures/` 1,429 files (signatures only, no bodies), `DEPOT-FILES.tsv`. Bannon PRs #173 (movement research) + #144 (physics wire-up) are studies. Engine: 17 hits, all ragdoll-feel comments/tuning — NOT wired. |
| 14 | War Robots | 10.6 hrs | NOT STARTED (skip) |
| 15 | The Witcher 3: Wild Hunt — Remastered | 9.9 hrs | NOT STARTED |
| 16 | Drunken Wrestlers 2 | 7.5 hrs | NOT STARTED — full-pull pick; no files (sibling brawler lane owns depth) |
| 17 | Middle-earth: Shadow of War | 6.9 hrs | NOT STARTED — see Shadow of War row above (Nemesis-inspired header in open PR #149 only) |
| 18 | Spore | 6.2 hrs | NOT STARTED |
| 19 | Crossout Remastered | 5.7 hrs | NOT STARTED (skip) |
| 20 | Max Payne 3 | 4.9 hrs | NOT STARTED |
| 21 | Yu-Gi-Oh! Master Duel | 3.8 hrs | NOT STARTED (skip) |
| 22 | Path of Exile | 3.6 hrs | NOT STARTED |
| 23 | Muck | 3.5 hrs | NOT STARTED |
| 24 | Nioh: Complete Edition | 3.1 hrs | **IN REPO** — `teardown/nioh/`: chunk 1 + archives 04/16 split (1,803 + 167 + 183 entries), K300 format decoded, raw archives in box-storage releases. Full depot is 79.4 GB; pull is chunk-by-chunk, mostly NOT pulled. 0% wired. |
| 25 | Just Cause 2 | 3 hrs | NOT STARTED |
| 26 | RuneScape | 2.9 hrs | NOT STARTED (skip) |
| 27 | Red Faction: Guerrilla Steam Edition | 2.4 hrs | NOT STARTED — see Red Faction row above |
| 28 | Max Payne 2: The Fall of Max Payne | 2.4 hrs | NOT STARTED |
| 29 | Red Dead Online | 2.2 hrs | NOT STARTED |
| 30 | WWE 2K19 | 113 min | **IN REPO + IN HAND** — local `~/workspace/wrestling-full-pull/other-games/wwe2k19/` 67 MB / 48 files (extracted `.yobj`/`.onet`); Bannon PR #142 open (2K19 per-move IK data, 175 moves). Sibling 2K lane owns depth. |
| 31 | METAL GEAR SOLID V: GROUND ZEROES | 100 min | NOT STARTED |
| 32 | STAR WARS: The Old Republic | 57 min | NOT STARTED (skip) |
| 33 | Pro Wrestling X | 55 min | NOT STARTED — full-pull pick; no files (sibling brawler lane owns depth) |
| 34 | Walking Simulator 2020 | 55 min | NOT STARTED |
| 35 | Spore: Galactic Adventures | 54 min | NOT STARTED |
| 36 | Overgrowth | 32 min | NOT STARTED — full-pull pick; no files (sibling brawler lane owns depth) |
| 37 | Digimon Masters Online | 27 min | NOT STARTED |
| 38 | Drug Dealer Simulator: Free Sample | 23 min | NOT STARTED |
| 39 | Nioh 2 – The Complete Edition | 23 min | NOT STARTED (only Nioh 1 has a teardown) |
| 40 | Yakuza Kiwami 2 (Legacy) | 19 min | NOT STARTED (only Yakuza 0 + Kiwami 1 have teardowns) |
| 41 | Tap Ninja | 16 min | NOT STARTED |
| 42 | Creativerse | 14 min | NOT STARTED |
| 43 | Alien Swarm: Reactive Drop | 13 min | NOT STARTED |
| 44 | Crab Game | 13 min | NOT STARTED |
| 45 | Destiny 2 | 13 min | NOT STARTED (skip) |
| 46 | Red Faction | 12 min | NOT STARTED |
| 47 | Red Faction Guerrilla Re-Mars-tered | 12 min | NOT STARTED |
| 48 | Aimlabs | 9 min | NOT STARTED |
| 49 | Fallout 3 - Game of the Year Edition | 8 min | **TOOLING** — xEdit FO3 defs only, no game files (see Fallout row) |
| 50 | eFootball | 7 min | NOT STARTED |
| 51 | UNDEFEATED | 6 min | NOT STARTED |
| 52 | Counter-Strike 2 | 5 min | NOT STARTED (skip) |
| 53 | Tales of the Neon Sea | 4 min | NOT STARTED |
| 54 | Game Migrated to Another Steam Page | 2 min | NOT STARTED (n/a — placeholder entry) |
| 55 | Master Spy | 2 min | NOT STARTED |
| 56 | Red Faction: Armageddon | 1 min | NOT STARTED |

### Owned, no playtime shown (32)

| # | Game | Status |
|---|---|---|
| 57 | Angel Wings | NOT STARTED |
| 58 | Century: Age of Ashes | NOT STARTED |
| 59 | Conqueror's Blade | NOT STARTED (skip) |
| 60 | DC Universe Online | NOT STARTED (skip) |
| 61 | DCS World Steam Edition | NOT STARTED |
| 62 | ENDLESS Space — Definitive Edition | NOT STARTED |
| 63 | Fallout Shelter | NOT STARTED (xEdit defs don't cover Shelter; no files) |
| 64 | Gorilla Tag | NOT STARTED |
| 65 | H1Z1: Test Server | NOT STARTED |
| 66 | Halo Infinite | NOT STARTED (skip) |
| 67 | Heavy Burger | NOT STARTED |
| 68 | Knightfall: Rivals | NOT STARTED |
| 69 | MechWarrior Online | NOT STARTED (skip) |
| 70 | Old School RuneScape | NOT STARTED (skip) |
| 71 | Paladins | NOT STARTED (skip) |
| 72 | Paladins - Public Test | NOT STARTED (skip) |
| 73 | Phantasy Star Online 2 New Genesis | NOT STARTED (skip) |
| 74 | Portal Reloaded | NOT STARTED |
| 75 | Quantum Replica | NOT STARTED |
| 76 | Re-Legion | NOT STARTED |
| 77 | Rogue Company | NOT STARTED |
| 78 | SMITE | NOT STARTED (skip) |
| 79 | SMITE - Public Test | NOT STARTED (skip) |
| 80 | Splitgate | NOT STARTED (skip) |
| 81 | Spore: Creepy & Cute Parts Pack | NOT STARTED |
| 82 | TEKKEN 7 | **IN REPO** — `teardown/tekken7-steam/` (pakchunk0/0_P/1, tkdata) + frame data in western-heart (per MEMORY.md). Sibling Tekken lane owns depth. |
| 83 | Toribash | NOT STARTED — ⚠️ `STEAM_LIBRARY.md` claims it was "already being pulled"; NO evidence found (no dirs, no teardown, no PRs) |
| 84 | Toribash Next | NOT STARTED — same ⚠️ as Toribash |
| 85 | TRAUMA Pro Wrestling | NOT STARTED — same ⚠️ (PR #151's "trauma" is camera-shake game-feel, not the game TRAUMA) |
| 86 | Yakuza 0 | **IN REPO** — see Yakuza 0 row above (24,106 unpacked files) |
| 87 | Yakuza Kiwami 2 | NOT STARTED |
| 88 | Z1 Battle Royale | NOT STARTED |

### Steam counts by status

| Status | Count | Games |
|---|---|---|
| WIRED (partial, live in engine) | **1** | Wrestling Empire |
| IN REPO (teardown landed and/or open Bannon PR) | **7** | Fire Pro, Gang Beasts, Yakuza Kiwami, Nioh, WWE 2K19, TEKKEN 7, Yakuza 0 |
| TOOLING / DOCS ONLY (no game files) | **2** | Skyrim SE, Fallout 3 |
| NOT STARTED | **78** | everything else |
| **Total** | **88** | |

**Full-pull picks check (6):** TEKKEN 7 ✓ in repo · 2K22 ✗ · 2K20 ✗ ·
Drunken Wrestlers 2 ✗ · Pro Wrestling X ✗ · Overgrowth ✗ → **1 of 6 in hand.**
**Systems picks check (3):** Yakuza 0 ✓ in repo (0% wired) · Shadow of War ✗ ·
Red Faction: Guerrilla ✗ → **1 of 3 in hand.**
**Note on "already being pulled":** `STEAM_LIBRARY.md` lists Fire Pro, Wrestling Empire,
2K19, Gang Beasts, TRAUMA, Toribash, Toribash Next, 2K26/2K25 as already being pulled.
Verified: Fire Pro ✓, Wrestling Empire ✓, 2K19 ✓, Gang Beasts ✓ — but **TRAUMA,
Toribash, Toribash Next have zero evidence** (no workdirs, no teardown dirs, no PRs).
Either the claim was aspirational or the work lives somewhere this audit couldn't see
(no VM access was used; Oracle VM `/data` was not checked).

**Why so much is "not started":** Steam downloads do not work on this VM (steamcmd
segfaults, DepotDownloader handshake blocked by the sandbox proxy — see AGENTS.md), and
Mars's PC with Steam is offline ("Unable to reach your PC"). The teardowns that DO
exist were pulled 2026-10-23/28 by another lane (Grok) via DepotDownloader from the
owner's Steam login, before this VM's constraints applied. No new Steam pull has
landed since.

---

## Group summary

**Overall % wired (my 7 assigned games): 0%.** Skyrim 0, Fallout 0, GTA V 0, GTA VI 0,
Shadow of War 0, Yakuza 0 0, Red Faction: Guerrilla 0. Nothing from any of these seven
games is working in Bannon's engine today. The closest thing is God Within mode itself —
but its roam/schedule/quest systems are MDickie + Wrestling Empire derived, not
Bethesda derived, and Mars's Bethesda-save order (2026-11-20 ~21:03) starts from this
0% baseline.

**Steam library overall: 1 of 88 wired (Wrestling Empire, partial), 7 more in repo,
2 tooling-only, 78 not started.** Of the 9 named picks (6 full-pull + 3 systems),
only 2 are in hand (TEKKEN 7, Yakuza 0) and 0 are wired.

**Single biggest gap: wiring, not sourcing — specifically Yakuza 0.** The largest
ready asset in the group (24,106 unpacked files / ~846 MB, including the exact
heat-action tables Bannon wants for Spirit Actions) has had zero wiring work: 0 engine
hits, 0 Bannon PRs. Second gap, different kind: **GTA V has no conversion pipeline at
all** — 2 peds in hand but no Blender, no Sollumz, and no proven `.ydd`→GLB path, so
even the hunt-first model queue (PR #183) has nowhere to land a converted model.
