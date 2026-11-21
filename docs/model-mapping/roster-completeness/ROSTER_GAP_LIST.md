# Roster Gap List — who still needs a model

**Date:** 2026-11-21 (snapshot ~09:05 EST) · **Branch snapshots:** web-upgrade `2bf2c80e`, PR #198 `5a4c89fe`, PR #215 `4e0a5ff6`, PR #216 `8aab82c9`, PR #221 `391d1a26` (Miz re-wire), PR #222 `a2414301` (Sting rigged), integration `d47ebc26` (live v2).

Every status below was re-derived from the branches, the on-disk inventory, and the hunt lists — NOT from PR #172's model-mapping (stale, 2026-11-20) and NOT from the hunt lists' 2026-11-20 "no model anywhere" claims, which predate waves 2/3a/3c. "Has a model" means a real GLB wired as the character's default (or on a PR branch waiting to merge). A low-poly VPW2 model or an undecodable KoC2 source does NOT count as having a model.

**Mars's routing rules in force:** STOCK-FIRST (2026-11-21 ~08:36) — pull from the 2K26 game files first; mods only for what is genuinely not in the game. Drive is NOT a model source (same message) — it is storage, not a hunt target; the Drive pull lane is closed. The 2K26 stock audit (branch `muse/2k26-stock-audit`, nothing pushed yet as of ~08:35) will re-route many "never hunted" entries to stock pulls.

## Headline counts

| Population | Total | Has a real model | Still needs one |
|---|---:|---:|---:|
| 59 roster (roster.json) | 59 | 46 in the game | 12 |
| 127 moveset keys (the playable roster) | 127 | 54 | 73 |
| 481 canon names | 481 | 8 with a convertible source; 127 low-poly only; 344 undecodable | 471 need an upgrade or a decode; 2 have no model anywhere |
| Hunt targets (Part A 34 + Phase 2 24 + forms 2 + pending/withdrawn) | 63 | 15 landed on PR branches | 20 never hunted · 12 converting · 9 on disk · 3 stock route · 1 stock-blocked |

**The 59 roster is nearly done: 46 of 59 have a real model in the live v2 build, and only 12 still need one** (11 originals with no real-person basis + Sombra Negra, whose GLB is in the repo but not wired). **The playable roster is the gap: 73 of 127 moveset characters have no real model** — 54 never hunted, 6 blocked on Mars's ruling, 5 converting, 4 on disk, 1 on the stock route, 1 stock-blocked (Fenix), 1 unwired, 1 hunted-dead (mod; stock status TBD).

## Tier 1A — the 59 roster

Status key: **IN V2** = wired in the live build · **IN REPO, UNWIRED** = GLB in the tree, no defaults row · **NEVER HUNTED** = no model, no hunt · **NO MODEL NEEDED** = test prop. Moveset = has an entry in `assets/moves/roster_movesets.json` (127 sets).

| Key | Name | Status | Moveset | Note |
|---|---|---|---|---|
| BANNON | Bannon | IN V2 | Y | wired in integration (BANNON) |
| CIERRA | Cierra | NEVER HUNTED | N | Original — no real-person basis. Tripo3D/build route. |
| MARQUIS | Marquis | NEVER HUNTED | N | Original ("The Administrator", boss). No real-person basis. Tripo3D/build route. |
| NEXUS_PRIME | Nexus Prime | NEVER HUNTED | N | Original. Tripo3D/build route. |
| MDICKIE_LEGEND | MDickie Legend | NEVER HUNTED | N | Original (MDickie tribute). Tripo3D/build route. |
| TRAINING_DUMMY | Crash Dummy | NO MODEL NEEDED | N | Test prop ("Crash Dummy") — procedural is its nature. No hunt unless Mars says otherwise. |
| VINCE_M | The Chairman | NEVER HUNTED | N | The Chairman — game-only manager, ZERO book hits. A Vince McMahon mod would fill him; route TBD by stock audit. (Edwin Kennedy is the book's Vince.) |
| BRISK_CJ | Brisk CJ | NEVER HUNTED | N | Original. Tripo3D/build route. |
| BLUE_P6 | Blue P6 | NEVER HUNTED | N | Original. Tripo3D/build route. |
| GOLEM | Golem | IN V2 | Y | wired in integration (GOLEM) |
| ZEPHYR | Zephyr | IN V2 | Y | wired in integration (ZEPHYR) |
| TITAN | Titan | IN V2 | Y | wired in integration (TITAN) |
| VIPER | Viper | IN V2 | Y | wired in integration (VIPER) |
| KAGE | Kage | IN V2 | Y | wired in integration (KAGE) |
| BRUTUS | Brutus | IN V2 | Y | wired in integration (BRUTUS) |
| MORTUS | Mortus | IN V2 | Y | wired in integration (MORTUS) |
| RONIN | Ronin | IN V2 | Y | wired in integration (RONIN) |
| CAIN_ELIAS | Cain Elias | IN V2 | Y | Undertaker — 9 GLBs in v2 + 2 attires in western-heart. MORE eras ordered (debut, Ministry, American Badass, Deadman return). Likeness UNVERIFIED. Best source: JOEMASHUPS Big Evil mod. |
| ATLAS_VANCE | Atlas Vance | IN V2 | Y | wired in integration (ATLAS_VANCE) |
| STICK_UP | Stick-Up | IN V2 | Y | wired in integration (STICK_UP) |
| FINXSSE | Finxsse | IN V2 | Y | HAS a game model (NPC_FINXSSE_repaired.glb, IN V2). UNCERTAIN (NEW) — Eddie Guerrero + Brock Lesnar STYLE basis ("I'm Eddie Guerrero and Brock Lesnar in one body"). Mars rules whether style-basis counts — if yes, Finxsse gets Lesnar + Guerrero attires; if no, he stays an original build. |
| RED_CLOUD | Red Cloud | NEVER HUNTED | Y | Book match 481 #147 Nakota exists, KoC2 UNDECODABLE — KoC2 decoder or Tripo3D build. |
| CASSIAN_THORNE | Cassian Thorne | NEVER HUNTED | Y | Core book character (The Golden Ratio). Original. Tripo3D/build route. |
| SOMBRA_NEGRA | Sombra Negra | IN REPO, UNWIRED | Y | Damian Priest — SOMBRA_NEGRA.glb IS in the repo tree but NOT wired (no defaults row). Priest 25 mod on disk (Lane 1). Needs wiring + likeness verify. |
| MAIME | Maime | IN V2 | Y | HTML-wired (MAIME.glb) — roster.json stale (no model fields). |
| SOLARIS_JUSTICE | Solaris Justice | NEVER HUNTED | Y | BANNON variant (gold/solar palette). Same person as Bannon — a palette/attire build, not a new hunt. |
| QUEEN_TYNESHIA | Queen Tyneshia | IN V2 | Y | HTML-wired (TYNESHIA_repaired.glb) — roster.json stale (no model fields). |
| KARMA | Karma | NEVER HUNTED | Y | Original. Tripo3D/build route. |
| PERK_SPANGLED | Perk Spangled | IN V2 | Y | wired in integration (PERK_SPANGLED) |
| STONE_CORE | Stone Core | IN V2 | Y | wired in integration (STONE_CORE) |
| O_GODD_DAMME | O. Godd Damme | IN V2 | Y | wired in integration (O_GODD_DAMME) |
| WILDEBEEST | Wildebeest | IN V2 | Y | wired in integration (WILDEBEEST) |
| EDWIN_KENNEDY | Edwin J. Kennedy | IN V2 | Y | Vince McMahon — 5 GLBs in v2. Lower priority for more. |
| JAGER | Jager | IN V2 | Y | wired in integration (JAGER) |
| MASTER_SENSEI | Master Sensei | IN V2 | Y | wired in integration (MASTER_SENSEI) |
| PABLO | Pablo | IN V2 | Y | Picasso — PABLO.glb + variants, WIRED in v2. |
| TARZANIAN_DEVIL | Tarzanian Devil | IN V2 | Y | wired in integration (TARZANIAN_DEVIL) |
| WRECK_PATTERSON | Wreck Patterson | IN V2 | Y | wired in integration (WRECK_PATTERSON) |
| KIKO_TANAKA | Kiko Tanaka | IN V2 | Y | Great Muta — 2 GLBs in v2. Muta 05 mod on disk (Lane 1) as an extra attire. Likeness UNVERIFIED. |
| VAIN_ABEL | Vain Abel | IN V2 | Y | Kane — 4 GLBs in v2 + 4 more in western-heart. MORE Kane mods ordered for later attires. Likeness UNVERIFIED. |
| BUFFALO_BILL | Buffalo Bill | IN V2 | Y | wired in integration (BUFFALO_BILL) |
| PANTERA | Pantera | IN V2 | Y | wired in integration (PANTERA) |
| YUKIHYO | Yukihyō | IN V2 | Y | wired in integration (YUKIHYO) |
| KING_TYRANT | King Tyrant | IN V2 | N | wired in integration (KING_TYRANT) |
| STAR | Star | IN V2 | N | wired in integration (STAR) |
| KRONOS | Kronos | IN V2 | N | wired in integration (KRONOS) |
| THEORY | Theory | IN V2 | N | wired in integration (THEORY) |
| AWA_POP | Awa Pop | IN V2 | N | wired in integration (AWA_POP) |
| KINPO | Kinpo | IN V2 | N | wired in integration (KINPO) |
| MICHIKO | Michiko | IN V2 | N | wired in integration (MICHIKO) |
| BRUNO | Bruno | IN V2 | N | wired in integration (BRUNO) |
| DOC_FRANK | Doc Frank | IN V2 | N | wired in integration (DOC_FRANK) |
| KEVIN | Kevin | IN V2 | N | wired in integration (KEVIN) |
| CORNERSTONE | Cornerstone | IN V2 | N | wired in integration (CORNERSTONE) |
| PURPLE_RAIN | Purple Rain | IN V2 | N | wired in integration (PURPLE_RAIN) |
| SCIMITAR | Scimitar | IN V2 | N | wired in integration (SCIMITAR) |
| SILVERTONGUE | Silvertongue | IN V2 | N | wired in integration (SILVERTONGUE) |
| SKULL | Skull | IN V2 | N | wired in integration (SKULL) |
| ZUI | Zui | IN V2 | N | wired in integration (ZUI) |

**The 12 still needing a model:** Cierra, Marquis, Nexus Prime, MDickie Legend, Vince M, Brisk CJ, Blue P6, Red Cloud, Cassian Thorne, Sombra Negra (GLB exists, needs wiring), Solaris Justice, Karma. All but Sombra Negra are originals — their route is Tripo3D/build, not a mod hunt. Red Cloud has a book match (481 #147 Nakota, KoC2 undecodable) — the KoC2 decoder or a Tripo3D build. Solaris Justice is a Bannon palette variant, not a new character. Training Dummy ("Crash Dummy") needs no model — procedural is its nature.

## Tier 1B — the 127 moveset keys (the playable roster)

The select screen lists the moveset registry, not the 59 — this is the roster the player actually sees. "Has a model" counts a model under the character's own key OR its mapped model key (e.g. VATO via SCOTT_HALL).

| Key | Status | Note |
|---|---|---|
| AARON_REINER | IN REPO (PR) | Scott Steiner — PR #222. Model key SCOTT_STEINER; canon key has no defaults row. |
| AARON_RUBEN | IN V2 | wired in integration (AARON_RUBEN) |
| AGENT_CANUCK | NEVER HUNTED | No model anywhere; no hunt on record. |
| AIR_JORDAN | BLOCKED (Mars) | Uncertain — same character as Shackle III ("Air" Jordan). Mars rules. |
| AKON_WARRIOR | NEVER HUNTED | No model anywhere; no hunt on record. |
| ASS_MAN_BILLY | STOCK (2K26) | Billy Gunn — MOD DEAD (empty Mega shell). STOCK FALLBACK: in 2K26 stock roster, slot 317 — stock pull. |
| ASTRID | NEVER HUNTED | No model anywhere; no hunt on record. |
| ATLAS_VANCE | IN V2 | wired in integration (ATLAS_VANCE) |
| AUDITOR_PRIME | NEVER HUNTED | No model anywhere; no hunt on record. |
| AUDITOR_SECOND | NEVER HUNTED | No model anywhere; no hunt on record. |
| BANNON | IN V2 | wired in integration (BANNON) |
| BIG_CASH | IN REPO (PR) | Kevin Nash — PR #222. Model key KEVIN_NASH; canon key has no defaults row. |
| BRUTUS | IN V2 | wired in integration (BRUTUS) |
| BUFFALO_BILL | IN V2 | wired in integration (BUFFALO_BILL) |
| CAIN_ELIAS | IN V2 | Undertaker — 9 GLBs in v2 + 2 attires in western-heart. MORE eras ordered (debut, Ministry, American Badass, Deadman return). Likeness UNVERIFIED. Best source: JOEMASHUPS Big Evil mod. |
| CAPTAIN_UNITY | NEVER HUNTED | No model anywhere; no hunt on record. |
| CASSIAN_THORNE | NEVER HUNTED | Core book character (The Golden Ratio). Original. Tripo3D/build route. |
| CELTIC_FURY | NEVER HUNTED | No model anywhere; no hunt on record. |
| CHAINMAIL | NEVER HUNTED | No model anywhere; no hunt on record. |
| CHIEF_RED_CLOUD | NEVER HUNTED | No model anywhere; no hunt on record. |
| CHIP | NEVER HUNTED | No model anywhere; no hunt on record. |
| CIPHER | IN V2 | wired in integration (CIPHER) |
| CLUB_GOD | NEVER HUNTED | Beatking — no model, no hunt. |
| CODY_CALLAHAN | IN V2 | wired in integration (CODY_CALLAHAN) |
| COLD_FROST | NEVER HUNTED | No model anywhere; no hunt on record. |
| CRUX | NEVER HUNTED | Christian — no file on disk, no wave. Route: stock audit first (AEW — likely mod hunt). |
| DICE | NEVER HUNTED | No model anywhere; no hunt on record. |
| DRAKE_VANE | IN REPO (PR) | Randy Orton — PR #198 (RANDY_ORTON, 5 GLBs, SES retro default). Model key RANDY_ORTON; canon key has no defaults row. |
| ECHO | IN V2 | wired in integration (ECHO) |
| EDWIN_KENNEDY | IN V2 | Vince McMahon — 5 GLBs in v2. Lower priority for more. |
| EL_TORO_DE_ORO | IN V2 | Batista — EL_TORO_DE_ORO_repaired.glb wired in v2. Batista attires go the STOCK route (extract from VM CAKs, queued after Fenix — VM disk cannot run two CAK extractions at once). The Drive/PWM Batista pack route is CLOSED (Mars 08:36: Drive is storage, not a model source). |
| FINANCE_DEMON | NEVER HUNTED | No model anywhere; no hunt on record. |
| FINN_MAC | IN REPO (PR) | Finn Balor — PR #198 (FINN_BALOR). Model key FINN_BALOR; canon key has no defaults row. |
| FINXSSE | IN V2 | HAS a game model (NPC_FINXSSE_repaired.glb, IN V2). UNCERTAIN (NEW) — Eddie Guerrero + Brock Lesnar STYLE basis ("I'm Eddie Guerrero and Brock Lesnar in one body"). Mars rules whether style-basis counts — if yes, Finxsse gets Lesnar + Guerrero attires; if no, he stays an original build. |
| GENERAL_VANCE | NEVER HUNTED | No model anywhere; no hunt on record. |
| GHOST_OF_LAHORE | NEVER HUNTED | No model anywhere; no hunt on record. |
| GOLEM | IN V2 | wired in integration (GOLEM) |
| GRAVE | IN REPO (PR) | Gangrel — PR #216 (JBOY). Not in v2 yet. |
| GREAT_WHITE_NORTH | NEVER HUNTED | No model anywhere; no hunt on record. |
| GRIXF | NEVER HUNTED | No model anywhere; no hunt on record. |
| HALL_NIGHTER | IN V2 | Shawn Michaels — 1 GLB in v2. MORE ERAS ordered (Rockers, 95-97, 2002-10, DX). |
| HAMMER | NEVER HUNTED | No model anywhere; no hunt on record. |
| HARDCORE_HARRY | NEVER HUNTED | No model anywhere; no hunt on record. |
| HEATH_BROKER | NEVER HUNTED | No model anywhere; no hunt on record. |
| HIKARU_ARASHI | NEVER HUNTED | No model anywhere; no hunt on record. |
| HOLLOW | IN V2 | wired in integration (HOLLOW) |
| IRON_TUSK | BLOCKED (Mars) | PENDING — Road Warrior Hawk. DO NOT HUNT until Mars confirms Hawk. |
| JAGER | IN V2 | wired in integration (JAGER) |
| JETT_GNARLY | IN FLIGHT | Jeff Hardy — on disk (RAW 02, Lane 3). Wave 3e converting, no branch yet. |
| JOHN_FORD | NEVER HUNTED | No model anywhere; no hunt on record. |
| JUDAS_MESSIAH | IN REPO (PR) | Chris Jericho — PR #222. Model key CHRIS_JERICHO; canon key has no defaults row. |
| KAGE | IN V2 | wired in integration (KAGE) |
| KARMA | NEVER HUNTED | Original. Tripo3D/build route. |
| KENJI_SAITO | NEVER HUNTED | No model anywhere; no hunt on record. |
| KID_GLIDE | BLOCKED (Mars) | Uncertain — on-screen in Book 4 (dies as a human shield). No real-person basis. Mars rules. |
| KIKO_TANAKA | IN V2 | Great Muta — 2 GLBs in v2. Muta 05 mod on disk (Lane 1) as an extra attire. Likeness UNVERIFIED. |
| KOBRA | IN V2 | wired in integration (KOBRA) |
| KRAY_Z | ON DISK | Jay-Z — GTA source, head-only, not converted. Needs a full model (GTA or Tripo3D). |
| KRUSHA_P | NEVER HUNTED | Pusha T — no model, no hunt. |
| LADY_RHIANNON | NEVER HUNTED | No model anywhere; no hunt on record. |
| LION_OF_PUNJAB | NEVER HUNTED | No model anywhere; no hunt on record. |
| LOCOMOTIVE | IN FLIGHT | A-Train / Albert / Tensai — HUNT RUNNING (Lane 6, spawned 2026-11-21 ~09:02): most recent mod/game version of Tensai + Matt Bloom + A-Train + Prince Albert (all attires) + Giant Bernard, 2K26 -> 2K25 -> back. NOTE: Hunt C (~01:33) found 0 A-Train mods on PWM + 0 on GameBanana — the new hunt covers ALL his names across more sources + the stock audit cross-check. |
| LUCHADOR_RELAMPAGO | NEVER HUNTED | No model anywhere; no hunt on record. |
| LUCHADOR_TRUENO | NEVER HUNTED | No model anywhere; no hunt on record. |
| LUNA_GNARLY | IN FLIGHT | Lita — on disk (June 2001, Lane 3). Wave 3e converting, no branch yet. |
| MACHINE_TIGER | NEVER HUNTED | No model anywhere; no hunt on record. |
| MAIME | IN V2 | HTML-wired (MAIME.glb) — roster.json stale (no model fields). |
| MASATO_IIDA | NEVER HUNTED | No model anywhere; no hunt on record. |
| MASTER_SENSEI | IN V2 | wired in integration (MASTER_SENSEI) |
| MDICKIE | IN V2 | wired in integration (MDICKIE) |
| MELISSA_KENNEDY | IN FLIGHT | Chyna + Stephanie — Chyna on disk (SummerSlam 2000, Lane 1); Stephanie 2002 on disk (Lane 3, wave 3e). Chyna wave unassigned. |
| MOKK_GNARLY | ON DISK | Matt Hardy — on disk (TNA 26, Lane 1). Wave unassigned. |
| MORTUS | IN V2 | wired in integration (MORTUS) |
| MR_ZERO_POINT | NEVER HUNTED | No model anywhere; no hunt on record. |
| ONYX | IN V2 | wired in integration (ONYX) |
| O_GODD_DAMME | IN V2 | wired in integration (O_GODD_DAMME) |
| PABLO | IN V2 | Picasso — PABLO.glb + variants, WIRED in v2. |
| PANTERA | IN V2 | wired in integration (PANTERA) |
| PERK_SPANGLED | IN V2 | wired in integration (PERK_SPANGLED) |
| PRETTY_FLACKO | NEVER HUNTED | ASAP Rocky — no model, no hunt. |
| PRINCE | NEVER HUNTED | Lil Keed — no model, no hunt. |
| QUEEN_TYNESHIA | IN V2 | HTML-wired (TYNESHIA_repaired.glb) — roster.json stale (no model fields). |
| RAJA_ASCENDANT | NEVER HUNTED | No model anywhere; no hunt on record. |
| RAZOR_GNARLY | NEVER HUNTED | No model anywhere; no hunt on record. |
| RED_CLOUD | NEVER HUNTED | Book match 481 #147 Nakota exists, KoC2 UNDECODABLE — KoC2 decoder or Tripo3D build. |
| REY_FUEGO | NEVER HUNTED | No model anywhere; no hunt on record. |
| RONALD_SLUMP | ON DISK | Donald Trump — GTA Trump Pack EXISTS but NOT downloaded (browser-only, approval timeouts). |
| RONALD_SLUMP_JR | IN REPO (PR) | Donny Jr. — MODEL EXISTS under DONNY_JR (Flair/Miz, PR #221) but the moveset key RONALD_SLUMP_JR does not match. Naming mismatch: Mars ruled the full name Donald Slump Junior; neither DONNY_JR nor DONALD_SLUMP_JR is a moveset key. Needs a rename/alias decision, not a hunt. |
| RONIN | IN V2 | wired in integration (RONIN) |
| RYUJI_TATSU | NEVER HUNTED | No model anywhere; no hunt on record. |
| SHAOLIN_SHADOW | NEVER HUNTED | No model anywhere; no hunt on record. |
| SLICK_WILLY | NEVER HUNTED | No model anywhere; no hunt on record. |
| SLIME | NEVER HUNTED | Young Thug — no model, no hunt. |
| SOLARIS_JUSTICE | NEVER HUNTED | BANNON variant (gold/solar palette). Same person as Bannon — a palette/attire build, not a new hunt. |
| SOMBRA_NEGRA | IN REPO, UNWIRED | Damian Priest — SOMBRA_NEGRA.glb IS in the repo tree but NOT wired (no defaults row). Priest 25 mod on disk (Lane 1). Needs wiring + likeness verify. |
| SPIKE | NEVER HUNTED | No model anywhere; no hunt on record. |
| STAN_COMBS | IN V2 | P. Diddy — STAN_COMBS GLBs in v2. One good Diddy mod as 3rd/4th attire if found (Mars ordered). |
| STATIC | IN V2 | wired in integration (STATIC) |
| STICK_UP | IN V2 | wired in integration (STICK_UP) |
| STONE_CORE | IN V2 | wired in integration (STONE_CORE) |
| TANK_SHACKLE | NEVER HUNTED | No model anywhere; no hunt on record. |
| TARZANIAN_DEVIL | IN V2 | wired in integration (TARZANIAN_DEVIL) |
| THE_BAD_GAL | NEVER HUNTED | Rihanna — no model, no hunt. |
| THE_BOULDER | IN REPO (PR) | The Rock — PR #222. Model key THE_ROCK; canon key has no defaults row. |
| THE_CUBIST | BLOCKED (Mars) | Uncertain — separate character (blocky monster, Masterpiece 2.0). No person basis. Mars rules. |
| THE_DOGG | IN FLIGHT | Road Dogg — on disk (DX 99, Lane 3). Wave 3e converting, no branch yet. |
| THE_MATADOR | ON DISK | Penta El Zero Miedo — on disk (thirteen 2K26, Lane 1). Wave unassigned. |
| THE_PHOENIX | STOCK-BLOCKED | Rey Fenix — MOD DEAD (Mega -16 x3). STOCK CONFIRMED in the roster (char ID 1453) BUT the .mcd is VERIFIED NOT in any 2K26 file accessible on the VM (searched bf01/bf03/bf50/bf52/bf90 + all 4 extracted subsets, 0 hits — only entrance video + pyro/portrait/nameplate exist). The model lives in the missing CAKs (full bf02 + Tier 4), inside the FitGirl bins — and fg-04.bin (322MB) is MISSING. Recovery needs ~10-40G VM headroom + an unarc unpacker (VM disk recovered to 20G free ~08:58, was 39M — at the low end of the range). FITGIRL UNPACK LANE running since ~09:02 (~/workspace/bannon-fitgirl-unpack/): streaming unpack, missing CAKs FIRST (full bf02 + Tier 4 — the Fenix/Batista path); fg-04.bin missing (lane must determine what it holds); unarc not on VM PATH. The Steam route CONFLICTS with Mars's standing "2K26 NOT from Steam" rule and needs his ruling. Full record: ~/workspace/bannon-fenix-stock/FENIX_SEARCH.md. True default: 2010s Lucha Underground era. |
| THE_REPETITION | NEVER HUNTED | No model anywhere; no hunt on record. |
| THE_SAINT | IN REPO (PR) | CM Punk — PR #198 (CM_PUNK, 15 GLBs in hand). Model key CM_PUNK; canon key has no defaults row. |
| THE_THINKER | NEVER HUNTED | No model anywhere; no hunt on record. |
| THE_VANDAL | BLOCKED (Mars) | Uncertain — Hogan echo strengthened (Book 6: "sounds like Hollywood Hogan in 1998") but mixed with street-slang/hip-hop register. Mars rules. |
| THE_VELOCITY | NEVER HUNTED | No model anywhere; no hunt on record. |
| TIGHTROPE | NEVER HUNTED | No model anywhere; no hunt on record. |
| TITAN | IN V2 | wired in integration (TITAN) |
| TOXIN | IN REPO (PR) | Sting — PR #222. RIGGED 2026-11-21 ~08:53 (commit a2414301): all 7 attires on the 175-joint universal rig, havoc89 default, 4 attires wired (3 library-only). Caveat: naive posing looks wrong (Y-down frame artifact — needs the FK bake). |
| TRIPLE_XXX | IN V2 | wired in integration (TRIPLE_XXX) |
| VAIN_ABEL | IN V2 | Kane — 4 GLBs in v2 + 4 more in western-heart. MORE Kane mods ordered for later attires. Likeness UNVERIFIED. |
| VATO | IN REPO (PR) | Scott Hall — PR #215. Model-key entry SCOTT_HALL; canon key VATO has no defaults row (key split). |
| VIPER | IN V2 | wired in integration (VIPER) |
| WILDEBEEST | IN V2 | wired in integration (WILDEBEEST) |
| WRECK_PATTERSON | IN V2 | wired in integration (WRECK_PATTERSON) |
| X_KID | HUNTED-DEAD | X-Pac — MOD DEAD (6-pack Mega, 37 empty folders). Stock status TBD by the 2K26 stock audit. |
| YORKSHIRE_GRIT | NEVER HUNTED | No model anywhere; no hunt on record. |
| YUKIHYO | IN V2 | wired in integration (YUKIHYO) |
| ZENITH | BLOCKED (Mars) | Uncertain — Book 1 World Champion, Misawa finisher (Emerald Flowsion). Mars rules. |
| ZEPHYR | IN V2 | wired in integration (ZEPHYR) |

**In-flight characters with NO moveset at all (not in the 127):** Gorgon, Big LG (Gallows), Jack Crippler (Benoit), The Secretary of Defense (JBL), Maroon (Farooq), La Flame (Travis Scott), Agent Smith (Will Smith), Devon Trust (Elon Musk). Their models are converting or on disk, but they have no moveset entry — when the models land, they will fight with 4 generic archetype moves unless movesets are authored. Same for the 23 audited wave characters with no moveset (see the wiring audit).

## Tier 2 — the 481 canon names (summary)

| Status | Count | What it means |
|---|---:|---|
| UNDECODABLE | 344 | KoC2 source present, not decodable yet — needs the KoC2 decoder. (The KoC2 games themselves now play via the repo player + Cloudflare tunnel; the MODELS still need the decoder.) |
| LOW MODEL | 127 | VPW2 low-poly model in the repo — needs an upgrade to a real model. |
| HAS SOURCE | 8 | HIGH/MEDIUM-tier source model — convertible with the current pipeline. |
| NO MODEL | 2 | No model anywhere. |

The 481's gap is **upgrade/decode, not absence**: only 2 of 481 have no model anywhere. 471 need an upgrade (127) or a decode (344). The full per-entry table is in [ROSTER_GAP_481.md](ROSTER_GAP_481.md). Note the 481 barely overlaps the playable roster — none of the 23 JOEMASHUPS mods and none of the hunt targets are in it (it is mostly Japanese/AKI rosters).

## Tier 3 — the hunt lists

Part A (34 wrestlers, 2026-11-20) + Phase 2 (21 non-wrestlers + 3 addenda) + the two Slade forms (Mars 2026-11-21 ~08:46). Status TODAY — the 2026-11-20 list said all 34 had "no model anywhere"; 14 of them have landed since.

| Book character | Real person | Status | Note |
|---|---|---|---|
| Grave | Gangrel | IN REPO (PR) | Gangrel — PR #216 (JBOY). Not in v2 yet. |
| The Hitman | Bret Hart | IN FLIGHT | Bret Hart — on disk (WM12 + 97, Lane 4). Wave 3f converting, no branch yet. |
| Bill Dozer | Goldberg | IN FLIGHT | Goldberg — on disk (98 WCW, Lane 4). Wave 3f converting, no branch yet. |
| Vato | Scott Hall | IN REPO (PR) | Scott Hall — PR #215. Model-key entry SCOTT_HALL; canon key VATO has no defaults row (key split). |
| Big Cash | Kevin Nash | IN REPO (PR) | Kevin Nash — PR #222. Model key KEVIN_NASH; canon key has no defaults row. |
| The Boulder | The Rock | IN REPO (PR) | The Rock — PR #222. Model key THE_ROCK; canon key has no defaults row. |
| Judas Messiah | Chris Jericho | IN REPO (PR) | Chris Jericho — PR #222. Model key CHRIS_JERICHO; canon key has no defaults row. |
| Toxin | Sting | IN REPO (PR) | Sting — PR #222. RIGGED 2026-11-21 ~08:53 (commit a2414301): all 7 attires on the 175-joint universal rig, havoc89 default, 4 attires wired (3 library-only). Caveat: naive posing looks wrong (Y-down frame artifact — needs the FK bake). |
| Jack Slade | Cactus Jack | IN REPO (PR) | Cactus Jack — PR #222. Model key CACTUS_JACK; canon key has no defaults row. THREE FORMS (Mars 08:46 concept art): Cactus (in game) + Mangle (Mankind form) + Guy Hate (Dude Love form) — Mangle + Guy Hate go STOCK-FIRST (2K26 audit will say if Mankind/Dude Love are in the game files); concept art at ~/workspace/bannon-mangle-concepts/ is the attire reference. Customize-to-reference lane spawned 08:52 (muse/mangle-customize): Cactus classic + alternate first, Mangle + Guy Hate when their bases land. Funk file on disk (TERRY_FUNK_TK) — role unclear now (was "Mangle attire"). |
| "Big Dawg" Titus | Titus O'Neil | IN REPO (PR) | "Big Dawg" Titus — PR #222 (TITUS_ONEIL). Newer 2-attire port pack on disk, wave 3g. |
| Jett Gnarly | Jeff Hardy | IN FLIGHT | Jeff Hardy — on disk (RAW 02, Lane 3). Wave 3e converting, no branch yet. |
| Mokk Gnarly | Matt Hardy | ON DISK | Matt Hardy — on disk (TNA 26, Lane 1). Wave unassigned. |
| Crux | Christian | NEVER HUNTED | Christian — no file on disk, no wave. Route: stock audit first (AEW — likely mod hunt). |
| Luna | Lita | IN FLIGHT | Lita — on disk (June 2001, Lane 3). Wave 3e converting, no branch yet. |
| Aaron Reiner | Scott Steiner | IN REPO (PR) | Scott Steiner — PR #222. Model key SCOTT_STEINER; canon key has no defaults row. |
| Gorgon | Big Daddy V / Viscera | IN FLIGHT | Big Daddy V / Viscera / Mabel — on disk (V Pack + Viscera 1999, Lane 2). Wave 3d converting, no branch yet. Mars: THREE era models (Mabel, Viscera, Big Daddy V). |
| Sam Kennedy | Shane McMahon | ON DISK | Shane McMahon — on disk (Attitude Era, Lane 1; KOTR 99, Lane 4). Wave 3f (KOTR) / unassigned (AE). |
| Melissa Kennedy | Chyna + Stephanie McMahon | IN FLIGHT | Chyna + Stephanie — Chyna on disk (SummerSlam 2000, Lane 1); Stephanie 2002 on disk (Lane 3, wave 3e). Chyna wave unassigned. |
| The Dogg | Road Dogg | IN FLIGHT | Road Dogg — on disk (DX 99, Lane 3). Wave 3e converting, no branch yet. |
| "Ass-Man" Billy | Billy Gunn | STOCK (2K26) | Billy Gunn — MOD DEAD (empty Mega shell). STOCK FALLBACK: in 2K26 stock roster, slot 317 — stock pull. |
| X-Kid | X-Pac | HUNTED-DEAD | X-Pac — MOD DEAD (6-pack Mega, 37 empty folders). Stock status TBD by the 2K26 stock audit. |
| The Phenom | AJ Styles | IN REPO (PR) | AJ Styles — PR #221. Model key AJ_STYLES; canon key has no defaults row. |
| Locomotive | A-Train / Albert / Tensai | IN FLIGHT | A-Train / Albert / Tensai — HUNT RUNNING (Lane 6, spawned 2026-11-21 ~09:02): most recent mod/game version of Tensai + Matt Bloom + A-Train + Prince Albert (all attires) + Giant Bernard, 2K26 -> 2K25 -> back. NOTE: Hunt C (~01:33) found 0 A-Train mods on PWM + 0 on GameBanana — the new hunt covers ALL his names across more sources + the stock audit cross-check. |
| Big LG | Luke Gallows | IN FLIGHT | Luke Gallows — on disk (SES 2010, Lane 2). Wave 3d converting, no branch yet. |
| Gunner | Karl Anderson | IN REPO (PR) | Karl Anderson — PR #221. Model key KARL_ANDERSON; canon key has no defaults row. |
| Jack Crippler | Chris Benoit | IN FLIGHT | Chris Benoit — on disk (2 packs, Lane 2). Wave 3d converting, no branch yet. |
| Donny Jr. | Ric Flair + The Miz | IN REPO (PR) | Ric Flair ONLY now — PR #221 @ 391d1a26 (Miz re-wire DONE 08:44): Flair IS Donny Jr. alone (Donald Slump Jr.), Clash robe default, 3 attires. Young Flair (Starrcade 87) on disk, wave 3g = true default. Moveset key is RONALD_SLUMP_JR, not DONNY_JR (naming mismatch — see RONALD_SLUMP_JR). |
| The Secretary of Defense | JBL | IN FLIGHT | JBL — on disk (Judgement Day 04, Lane 2). Wave 3d converting, no branch yet. JBL EXISTS in the book solo, separate from the Acolytes. |
| The Sacrifice | Matanza Cueto | NEVER HUNTED | Matanza Cueto — no file on disk, no wave. Route: stock audit first (not a WWE guy — likely mod/commission hunt). |
| The Matador | Penta El Zero Miedo | ON DISK | Penta El Zero Miedo — on disk (thirteen 2K26, Lane 1). Wave unassigned. |
| The Phoenix | Rey Fenix | STOCK-BLOCKED | Rey Fenix — MOD DEAD (Mega -16 x3). STOCK CONFIRMED in the roster (char ID 1453) BUT the .mcd is VERIFIED NOT in any 2K26 file accessible on the VM (searched bf01/bf03/bf50/bf52/bf90 + all 4 extracted subsets, 0 hits — only entrance video + pyro/portrait/nameplate exist). The model lives in the missing CAKs (full bf02 + Tier 4), inside the FitGirl bins — and fg-04.bin (322MB) is MISSING. Recovery needs ~10-40G VM headroom + an unarc unpacker (VM disk recovered to 20G free ~08:58, was 39M — at the low end of the range). FITGIRL UNPACK LANE running since ~09:02 (~/workspace/bannon-fitgirl-unpack/): streaming unpack, missing CAKs FIRST (full bf02 + Tier 4 — the Fenix/Batista path); fg-04.bin missing (lane must determine what it holds); unarc not on VM PATH. The Steam route CONFLICTS with Mars's standing "2K26 NOT from Steam" rule and needs his ruling. Full record: ~/workspace/bannon-fenix-stock/FENIX_SEARCH.md. True default: 2010s Lucha Underground era. |
| The Aerialist | Will Ospreay + Ricochet | IN REPO (PR) | Ricochet half LANDED (PR #215). Ospreay half ON DISK (FKR, Lane 1) — wave unassigned. |
| Papa Bones | The Boogeyman | IN REPO (PR) | Boogeyman — PR #215. Model key BOOGEYMAN; canon key has no defaults row. |
| The Animal | Road Warrior Animal | ON DISK | Road Warrior Animal — on disk (tkn57, Lane 1). Wave unassigned. |
| Iron Tusk | Road Warrior Hawk | BLOCKED (Mars) | PENDING — DO NOT HUNT until Mars confirms Hawk. |
| El Jefe | Dario Cueto | NEVER HUNTED | Non-wrestler (manager/promoter), lower priority. |
| Mangle | Terry Funk | WITHDRAWN | WITHDRAWN as a separate target — Mangle IS Jack Slade in a mask. Funk model on disk (TERRY_FUNK_TK). NEW (Mars 08:46): Mangle is Slade's MANKIND form — goes STOCK-FIRST as a Slade form (see FORMS entries below). |
| Mangle (Jack Slade form) | Mankind | STOCK (2K26) | Slade's second personality (Mars 08:46 concept art: leather mask + barbed wire + torn suit/brown tatters, "THE ICON MANGLE", Corporate Hardcore, 6'3"). STOCK-FIRST — 2K26 audit will say if Mankind is in the game files. Concept art is the attire reference. |
| Guy Hate (Jack Slade form) | Dude Love | STOCK (2K26) | Slade's third personality (Mars 08:46 concept art: tie-dye "GUY H♥TE" shirt, rainbow wristbands, ripped jeans, sunglasses, "THE ICON MANGLE"). STOCK-FIRST — 2K26 audit will say if Dude Love is in the game files. Concept art is the attire reference. |
| Lil Bill | Kodak Black | NEVER HUNTED | Kodak Black — GTA VI route verified (Kodak is in GTA VI); no model pulled yet. |
| Kray-Z | Jay-Z | ON DISK | Jay-Z — GTA source, head-only, not converted. Needs a full model (GTA or Tripo3D). |
| Ronye | Kanye West | NEVER HUNTED | Kanye West — no model, no hunt. Route: GTA/Tripo3D. |
| Krusha P | Pusha T | NEVER HUNTED | Pusha T — no model, no hunt. |
| Slime | Young Thug | NEVER HUNTED | Young Thug — no model, no hunt. |
| Prince | Lil Keed | NEVER HUNTED | Lil Keed — no model, no hunt. |
| Pretty Flacko | ASAP Rocky | NEVER HUNTED | ASAP Rocky — no model, no hunt. |
| Club God | Beatking | NEVER HUNTED | Beatking — no model, no hunt. |
| La Flame | Travis Scott | ON DISK | Travis Scott — GTA mod EXISTS (gta5-mods /download/117250) but NOT downloaded (browser-only, approval timeouts). |
| Jean | Jean-Michel Basquiat | NEVER HUNTED | Jean-Michel Basquiat — no model, no hunt. Tripo3D/build route. |
| Vincent | Vincent van Gogh | NEVER HUNTED | Vincent van Gogh — no model, no hunt. Tripo3D/build route. |
| Salvador | Salvador Dali | NEVER HUNTED | Salvador Dali — no model, no hunt. Tripo3D/build route. |
| Magdalena | Frida Kahlo | NEVER HUNTED | Frida Kahlo — no model, no hunt. Tripo3D/build route. |
| Agent Smith | Will Smith | ON DISK | Will Smith — GTA mods EXIST (MIB /download/22580, Mike Lowrey, 01) but NOT downloaded (browser-only, approval timeouts). |
| Lucious | Terrence Howard | NEVER HUNTED | Terrence Howard — no model, no hunt. |
| Trap Shinobi / Jaleel | Jaleel White / Steve Urkel | IN REPO (PR) | Ninja form GLB LANDED on PR #219 branch (not in integration/v2). Jaleel White civilian form still needs a model. |
| The Bad Gal | Rihanna | NEVER HUNTED | Rihanna — no model, no hunt. |
| Devon Trust | Elon Musk | ON DISK | Elon Musk — GTA mod EXISTS (Musk pack) but NOT downloaded (browser-only, approval timeouts). |
| Ronald Slump | Donald Trump | ON DISK | Donald Trump — GTA Trump Pack EXISTS but NOT downloaded (browser-only, approval timeouts). |
| The Ring Announcer | Melissa Santos | NEVER HUNTED | Melissa Santos — no model, no hunt. |
| The Dad / Mr. Ford | John Cena Sr. | NEVER HUNTED | John Cena Sr. — on-screen in Book 6 Pt 2 Ch. 17, needs a model. No hunt. |
| Maroon | Ron Simmons / Farooq | IN FLIGHT | Ron Simmons / Farooq — on disk (Acolytes 99, Lane 2). Wave 3d converting (Acolytes = Farooq + Bradshaw team). |
| The Dragon | Drago | NEVER HUNTED | Drago (luchador) — no file on disk, no wave. |
| The Dino | Luchasaurus | NEVER HUNTED | Luchasaurus — no file on disk, no wave. |

## In-flight waves (nothing pushed yet — branch check 2026-11-21 ~08:35)

| Wave | Contents | Branch |
|---|---|---|
| 3b | Hunt B/D mods (10) — manifest unpublished; on-disk orphans (Matt Hardy, Penta, Animal, Priest, Ospreay FKR, Chyna, Muta, Abyss, Khali, Shane AE, Jericho 12, Funk, Miz 09) are presumed here | _not pushed_ |
| 3d | Benoit x2, Gallows, JBL, Acolytes 99 (Farooq + Bradshaw), V Pack, Viscera 1999, Funk | _not pushed_ |
| 3e | Jeff Hardy, Lita, Road Dogg, Stephanie 2002, Triple H + Steph WM16 | _not pushed_ |
| 3f | Lane 4: Bret WM12 + Bret 97, Goldberg 98, Edge 9-pack + Edge 00 + Edge camo, Shane KOTR 99, Gangrel GFX (entrance-only) | _not pushed_ |
| 3g | Young Ric Flair Starrcade 87 (Donny Jr.'s true default) + Titus Complete Port Pack 2K25 (2 attires) | _not pushed_ |
| fenix-stock | Rey Fenix — VERIFIED NEGATIVE 2026-11-21 ~08:55: the .mcd is NOT in any accessible VM file (0 hits across bf01/bf03/bf50/bf52/bf90 + all 4 extracted subsets). RECOVERY RUNNING: FitGirl unpack lane spawned ~09:02 (streaming, missing CAKs first — full bf02 + Tier 4, the Fenix/Batista path; fg-04.bin missing, lane must determine what it holds; unarc not on VM PATH). VM disk recovered to 20G free ~08:58. The Steam route still needs Mars's ruling (conflicts with his standing "2K26 NOT from Steam" rule). Full record: ~/workspace/bannon-fenix-stock/FENIX_SEARCH.md | `muse/fenix-stock-2k26` _not pushed_ |
| matt-bloom-hunt (Lane 6) | Tensai + Matt Bloom + A-Train + Prince Albert (all attires) + Giant Bernard — most recent mod/game version, 2K26 → 2K25 → back. Hunt C found 0 A-Train mods on PWM/GameBanana; Lane 6 covers all names + more sources + the stock audit cross-check | hunt running (~/workspace/bannon-direct-downloads/) |
| 2k26-stock-audit | Full 2K26 stock roster incl. MyFACTION personas + DLC — maps who is already in the game so mod hunts stop chasing them | `muse/2k26-stock-audit` _not pushed_ |
| batista-stock | Batista from the VM CAKs (El Toro de Oro attires) — via the FitGirl unpack lane (missing CAKs first, the Fenix/Batista path), NOT the PWM mod pack (route closed by Mars 08:36) | unpack running |

## Hunted-dead (mod route closed)

- **X-Pac** — 6-pack Mega, 37 empty folders. Stock status TBD by the 2K26 stock audit.
- **Billy Gunn (mod)** — Mega shell, zero files. STOCK FALLBACK: in the 2K26 stock roster, slot 317 — stock pull, not dead.
- **Rey Fenix (mod)** — Mega -16 three times. Stock route BLOCKED (see the fenix-stock row above): .mcd verified not in any accessible VM file; needs Mars's ruling (Steam vs FitGirl recovery) + VM headroom.
- **Will Ospreay G1 Supercard** — Mega -16. Covered by the FKR alternate (on disk).
- **Sting "Many Faces" 2K25 (Jeb)** — Drive 404 (deleted). Covered by the WTF 2K23 set (7 GLBs, PR #222).
- **Will Ospreay 2019 attires** — MediaFire, needs Mars's approval to retry (card timed out). Nice-to-have; FKR covers Ospreay.
- **GTA x7 (Ryu Hayabusa, Will Smith MIB / Mike Lowrey / 01, Travis Scott, Trump Pack, Musk)** — exist on gta5-mods but NOT downloaded (browser-only, approval cards timed out 3x). Download IDs known for MIB, Travis, Ryu. Needs a healthy browser session or Mars's approval to retry.
- **Batista Pack (PWM mod)** — route CLOSED by Mars 2026-11-21 ~08:36 (stock-first; Drive is not a model source). Batista goes the stock route, queued after Fenix.

## Blocked on Mars's ruling (do not hunt)

The Vandal (Hogan echo, mixed evidence), The Butcher (may BE Jack Slade), The Drifter (Elias echo weakened, leans filler), Shackle III / Air Jordan (Jordan tag confirmed in the books — NBA 2K source if Jordan-based), The Celtic Fury (Sheamus echo), Zenith (Misawa finisher), Petrenko (Volkoff echo), The Jester (planning-passage only), Kid Glide (on-screen, no basis), The Cubist (no person basis), Finxsse (style-basis question — has a model; the question is only Lesnar + Guerrero attires), Iron Tusk → Road Warrior Hawk (pending confirmation). Full evidence in HUNT_LIST.md Part E + HUNT_LIST_PHASE2.md Part D.

## Era expansion (have a model, get more — Mars ordered + standing rule)

Hall Nighter (HBK), Triple X (HHH), Vain Abel Elias (Kane), Cain Elias (Undertaker), Kiko Tanaka (Muta — Muta 05 on disk), Sombra Negra (Priest 25 on disk), El Toro de Oro (Batista — stock route), The Titan (Abyss + Khali on disk), The Giant (Andre — .mdl needs the converter), Edwin J. Kennedy (Vince — low priority), Stan Combs (one good Diddy mod as 3rd/4th attire), and the JOEMASHUPS set (more eras per the standing rule; 2000s Edge hunt running for Razor's default — Edge 00/9-pack/camo on disk, wave 3f). **Likeness caveat:** Cain Elias, Vain Abel Elias, Kiko Tanaka, and Sombra Negra's game GLBs are UNVERIFIED against the real wrestlers — verify before Mars sees them.

## Next steps (in order)

1. **Land the in-flight waves** (3b/3d/3e/3f/3g) — 11 hunt targets + era attires are converted-or-converting with no branch pushed.
2. **Wait for the 2K26 stock audit**, then re-route the 55 never-hunted moveset characters: stock pulls first, mod hunts only for what is genuinely not in the game.
3. **Wire Sombra Negra** — the GLB is in the repo; it only needs a defaults row.
4. **Author movesets** for the in-flight + landed characters that lack them (23 of the 34 audited wave characters; 8 in-flight characters are not in the 127 at all).
5. **Fix the canon/model key split** (see the wiring audit) — the canon characters (Vato, Drake Vane, The Saint…) do not resolve to their models; only the model-key entries (Scott Hall, Randy Orton, CM Punk…) do.
6. **Tripo3D/build the 11 originals** (59-roster gap) — no mod hunt can supply them.
7. **Mars's rulings needed:** the 9 unapproved PR #198 proposal names (Breaker, El Dorado, Speed, Blondie, Grey, Showoff, High Chief, Bulgar, Dawn); the Miz new character's name; the 12 uncertain characters; the Donny Jr. moveset key (RONALD_SLUMP_JR vs DONNY_JR vs DONALD_SLUMP_JR); Fenix — Steam route vs FitGirl recovery; stopping the PPP listener for good (it refilled the VM disk once already).

**Infrastructure notes (2026-11-21 ~08:56–09:02):** VM disk recovered to 20G free (was 39M) after clearing the PPP runner cache (16G) + raw-push staging (3.9G) — the v3 deploy and stock extractions are unblocked for now, but the PPP listener is still alive and can refill the disk. The raw-push driver (2K files → repo) is DEAD after batch-006 failed 3x — a promisor investigation is running (~09:02); do not restart blind. Until the driver runs again, stock-route material cannot flow into the repo. A VM disk-to-repo sweep is running (~09:02): everything on the VM disk into its appropriate repo, then clear disk.

---
_Sources: branch HTMLs + model_sources.json at the SHAs above (raw.githubusercontent.com); integration tree (25,279 paths); roster_movesets.json (127 sets); MANIFEST.md Lanes 1–5; pwm-free/ inventory (75 entries); HUNT_LIST.md + HUNT_LIST_PHASE2.md; mapping_481.json; GitHub branch API (2026-11-21 ~08:35). Re-derived 2026-11-21; PR #172's mapping was not used except as a stale baseline._
