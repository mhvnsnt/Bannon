# WWE 2K26 DLC + Season Pass + Personas — Inventory for Bannon

**Lane:** bannon-dlc-personas · **Date:** 2026-11-21 · **Order:** Mars ~19:38 — get ALL the DLC
and season pass moves + all the Street Fighter stuff + all the persona models (esp. retro AJ
Styles + retro Jeff Hardy ~2000 + every other persona).

**Sources:** SmackDown Hotel DLC list (crawled 2026-11-22 00:56 UTC) + 2K Newsroom Season 6
release (Oct 28 2026) + gameempress Season 6/SF breakdown + the v1.06 stock audit
(~/workspace/bannon-2k26-stock-audit/inventory.json, 936 charIds) + SDB ENG strings
(~/workspace/bannon-sdb-namepass/inputs/sdb/ENG.strings.json, 112,310 strings).

## 0. How 2K26 DLC works (this year is different)

- The **Ringside Pass** REPLACES the old DLC model. Each season: 40 free tiers + 40 premium
  tiers, 120 rewards. Premium track = 4 new DLC Superstars + Persona Cards.
- The **Season Pass ($49.99)** = Premium tracks of Seasons 1–6 (24 DLC Superstars total).
- The **Street Fighter Elite Pack ($9.99) is STANDALONE** — NOT in the Season Pass, NOT in any
  bundle or premium edition. Buying the Season Pass does not unlock it.
- Special editions include Ringside Pass Premium: King of Kings (S1), Attitude Era (S1–S4),
  Monday Night War (S1–S6 all).

## 1. The packs (all 2K26 DLC, with in-hand status)

### Ringside Pass Season 1 — Mar 6, 2026 ($9.99)
| Superstar | charId (v1.06) | Moveset in hand? | Model in hand? |
|---|---|---|---|
| El Hijo del Vikingo | 1504 (short name only) | YES (673-decode) | NO — Tier 4 CAK |
| Flammer | 1506 (short name only) | YES | NO — Tier 4 CAK |
| Mr. Iguana | 1503 (short name only) | YES | NO — Tier 4 CAK |
| Psycho Clown | 1505 (short name only) | YES | NO — Tier 4 CAK |
SDB strings confirm all four names in v1.06. Models: all four .mcds NOT-IN-CATALOGUED-CAKS.

### Ringside Pass Season 2 — Apr 15, 2026 ($9.99)
| Superstar | charId | Moveset | Model |
|---|---|---|---|
| Ax (Demolition) | NOT IN v1.06 DATA | NO | NO |
| Crush (Demolition) | NOT IN v1.06 DATA | NO | NO |
| Smash (Demolition) | NOT IN v1.06 DATA | NO | NO |
| Kelly Kelly | NOT IN v1.06 DATA | NO | MOD in repo (assets/models/2k26/kelly_kelly/ — era TBD) |

### Ringside Pass Season 3 — Jun 3, 2026 ($9.99)
| Superstar | charId | Moveset | Model |
|---|---|---|---|
| Brian Pillman | NOT IN v1.06 DATA | NO | NO |
| La Parka | NOT IN v1.06 DATA | NO | NO |
| Matt Cardona | NOT IN v1.06 DATA | NO | NO |
| Torrie Wilson | NOT IN v1.06 DATA | NO | MOD in repo (assets/models/2k26/torrie_wilson/ — era TBD) |

### Ringside Pass Season 4 — Jul 22, 2026 ($9.99)
| Superstar | charId | Moveset | Model |
|---|---|---|---|
| Jelly Roll | NOT IN v1.06 DATA | NO | NO |
| Lady Shani | NOT IN v1.06 DATA | NO | NO |
| Matt Hardy | NOT IN v1.06 DATA | NO | MODS in hand: Breezus TNA '26 (wired as Mokk Gnarly default) + Jebuscrisps V1 2K26 |
| Jeff Hardy | NOT IN v1.06 DATA | NO | MOD converted: Smokey RAW '02, PR #262 (open, in merge queue) — the retro ~2000 look |

Note: "Jeff Hardy" appears 12× in the v1.06 SDB strings (MyRISE/Universe text, e.g.
"Attempt to put Jeff Hardy through a table") but has NO charId, NO moveset, NO model in v1.06.

### Ringside Pass Season 5 — Sep 9, 2026 ($9.99)
| Superstar | charId | Moveset | Model |
|---|---|---|---|
| Bam Bam Bigelow | NOT IN v1.06 DATA | NO | NO |
| Brie Bella | NOT IN v1.06 DATA | NO | NO |
| Pagano | NOT IN v1.06 DATA | NO | NO |
| Danhausen | NOT IN v1.06 DATA | NO | NO |

### Ringside Pass Season 6 — Oct 28, 2026 ($9.99, FINAL season)
Premium Tier 1 (unlocked immediately): Royce Keys, Earthquake, Typhoon, Octagón Jr. —
43 new moves + taunts with them. Premium tier unlocks: AJ Styles Masked (Tier 33),
Bray Wyatt '23 (Tier 40); new moves incl. Hellbound, the Butterfly Destroyer, three
versions of the Kata-Ha-Jime. Free track personas: AJ Styles Retro, Rhea Ripley '20,
Eddie Guerrero '05.

| Superstar / persona | charId | Moveset | Model |
|---|---|---|---|
| Royce Keys | NOT IN v1.06 DATA | NO | NO |
| Earthquake | NOT IN v1.06 DATA | NO | NO |
| Typhoon | NOT IN v1.06 DATA | NO | NO |
| Octagón Jr. | NOT IN v1.06 DATA | NO | NO |
| AJ Styles Masked (premium) | NOT IN v1.06 DATA | NO | NO |
| Bray Wyatt '23 (premium) | NOT IN v1.06 DATA | NO | NO |
| **AJ Styles Retro (free)** | NOT IN v1.06 DATA | NO | NO — **Mars's named priority; mod hunt is the route** |
| Rhea Ripley '20 (free) | NOT IN v1.06 DATA | NO | NO |
| Eddie Guerrero '05 (free) | NOT IN v1.06 DATA | NO | NO (Eddie '04 mod in pwm-free is a different era) |

### WrestleMania 42 Pack — Aug 19, 2026 ($9.99)
| Content | Status |
|---|---|
| Alexa Bliss WM42 (Persona) | NOT IN v1.06 DATA — no moveset, no model |
| Cody Rhodes WM42 (Persona alt. attire) | NOT IN v1.06 DATA |
| Liv Morgan WM42 (Persona) | NOT IN v1.06 DATA |
| WrestleMania 42 Night 1 + Night 2 arenas | NOT IN v1.06 DATA |

### Street Fighter Elite Pack — Oct 28, 2026 ($9.99 standalone)
First WWE 2K × Capcom Street Fighter collaboration; looks based on Mattel Elite Collection
WWE X Street Fighter figures. Each persona has its own moveset, entrance, music + CAS parts.

| Persona | Signature moves (per 2K) | Status |
|---|---|---|
| The Rock "Final Boss" as M. Bison | Psycho Crusher, Double Knee Press, Devil Reverse | NOT IN v1.06 DATA — zero SF strings in the SDB (no Ryu/M. Bison/Blanka/Cammy hits) |
| Rey Mysterio as Ryu | Shinku Hadoken, Tatsumaki Senpukyaku | NOT IN v1.06 DATA |
| Bianca Belair as Cammy | Spiral Arrow, Spin Knuckle | NOT IN v1.06 DATA |
| Ultimate Warrior as Blanka | Electric Thunder, Rolling Attack | NOT IN v1.06 DATA |
| Dominik Mysterio as Ken | Shoryuken, Dragonlash, OD Jinrai combo | NOT IN v1.06 DATA |

Plus 15 CAS parts (Ryu headband + gloves, M. Bison cape, Akuma neck beads, Vega mask,
Chun-Li hair buns + dress + boots). None in hand.

### Persona Card Pack — Oct 7, 2026 ($14.99) / Premium — $29.99
| Persona | In Premium only? | Status |
|---|---|---|
| Randy Orton '09 | No | NOT IN v1.06 DATA (Randy Orton '14 IS: charId 1415) |
| Jade Cargill SNME '25 | No | NOT IN v1.06 DATA |
| Trish Stratus '00 | No | NOT IN v1.06 DATA (Trish base charId 126 IS in v1.06) |
| Io Shirai | YES | NOT IN v1.06 DATA |
| Shinsuke '23 | YES | NOT IN v1.06 DATA (Shinsuke base charId 630 IS in v1.06) |
| Penta WrestleMania 41 | YES | NOT IN v1.06 DATA |

### Edition packs (Mar 6, 2026)
- **Joe Hendry Pack** (pre-order bonus): Joe Hendry — charId 1500, moveset YES in v1.06,
  model NO (Tier 4 CAK). SDB has "WWE 2K26 JOE HENDRY PACK" strings.
- **King of Kings / Attitude Era / Monday Night War Edition Packs**: SDH page lists the
  packs but the superstar contents did not render in the crawl. The Attitude Era era
  personas in v1.06 (CM Punk '08/'13, Rock '13, etc. — the 1400s range) are the likely
  contents; verify against the editions guide if needed. NOT chased further — the
  personas themselves are inventoried in §2.

## 2. Personas IN the v1.06 data (40 groups / 102 charIds)

From the stock audit (PR #234), Appendix B. ALL of these have movesets in the 673-decode
unless noted; ALL of their models are NOT-IN-CATALOGUED-CAKS (Tier 4) unless noted.

| Person | charIds (count) | Notes |
|---|---|---|
| CM Punk | 312, 1371, 1405 ('08), 1406, 1407 ('13), 1408, 1409, 1424, 1459, 1481 (10) | Most-persona'd wrestler in the game |
| The Rock | 100, 344 ('01), 1157, 1413 ('13), 1497 (5) | |
| Nick | 1089, 1213, 1286, 1493 (4) | MyGM/MyFACTION generic |
| Triple H | 102, 358 ('99), 1494 (3) | |
| Undertaker | 103, 962 ('98), 1412 (3) | |
| Kane | 107, 348 ('98), 951 ('08) (3) | |
| Shawn Michaels | 145, 365, 457 (3) | |
| Shawn | 157, 1484, 1495 (3) | MyGM generic |
| Bobby | 249, 892, 1465 (3) | MyGM generic |
| Ava | 792, 1214, 1462 (3) | MyGM generic |
| Red | 885, 903, 1254 (3) | MyGM generic |
| Seth | 1379, 1403, 1404 (3) | Seth Rollins MyFACTION |
| Booker T | 108, 1455 (announcer) (2) | |
| Eddie Guerrero | 118, 957 ('97) (2) | |
| John Cena | 139, 382 ('13) (2) | |
| Randy Orton | 161, 1415 ('14) (2) | |
| The Miz | 218, 1422 ('17) (2) | |
| R-Truth | 272, 1472 (2) | |
| Road Dogg | 313, 456 (2) | |
| Brock Lesnar | 343, 1423 ('13) (2) | |
| Seth Rollins | 369, 965 ('15) (2) | |
| AJ Lee | 383 ('15), 1427 (2) | |
| Stephanie | 444, 565 (2) | |
| Hector | 447, 1463 (2) | MyGM generic |
| Justine | 797, 798 (2) | MyGM generic |
| Chyna | 839, 1399 ('97) (2) | |
| Sammi | 874, 1068 (2) | MyGM generic |
| Gunther | 882, 911 (2) | |
| Eric | 939, 1487 (2) | MyGM generic |
| William | 940, 1485 (2) | MyGM generic |
| Adam | 944, 1492 (2) | MyGM generic |
| Stacy | 974, 1486 (2) | MyGM generic |
| Scott Steiner | 1037 ('93), 1207 (2) | |
| Cindy | 1071, 1271 (2) | MyGM generic |
| Jerry | 1088, 1091 (2) | MyGM generic |
| John | 1093, 1416 (2) | MyGM generic |
| Bray | 1205, 1488 (2) | Bray Wyatt MyFACTION |
| Randy | 1411, 1498 (2) | Randy Orton MyFACTION |
| Marshall | 1466, 1476 (2) | MyGM generic |
| Dolores | 1470, 1471 (2) | MyGM generic |

Plus the 1400s short-name-only persona slots (MyFACTION personas, full names live in the
encrypted SDB — the name-pass lane is resolving them): 1410 CM Hart, 1417 AJ, 1418 Kurt,
1431 El Grande, 1452 Karmen, 1460 Dusty, 1461 Jordynne, 1467 Odette, 1468 Dahlia,
1469 Delilah, 1473 Bronze, 1480 Xavier, 1482 Tyler, 1483 Sherri, 1489 Jazmyn, 1491
Anonymous GM. Full 1400–1500 table: charids-1400-1500.txt in this workdir.

**AJ Styles in v1.06:** exactly ONE charId — 610 (Aj Styles, 2026, moveset YES, model Tier 4).
No retro AJ persona exists in v1.06 data. CharId 1417 "AJ" (short name only, moveset YES)
is an unidentified AJ persona — the SDB name pass may resolve whether it is Styles or Lee.

**2026-only charIds (DLC-era proxy):** 102 charIds, all named, 91 with movesets.
Full list: y2026-only.txt in this workdir. These are the post-launch additions through v1.06
(MyFACTION personas + patched-in Superstars: Talla Tonga, Zaria, Ricky Saints, Rey Fenix,
JC Mateo, Tavion Heights, Blake Monroe, Wren Sinclair, Joe Hendry, Roddy Piper '98, etc.).

## 3. What is pullable NOW vs blocked

### Pullable NOW (in hand)
1. **DLC movesets (data):** S1 four (1503–1506) + Joe Hendry (1500) + all 1400s persona
   movesets + the 91 moveset-holding 2026-only charIds — all in the CharMoveSetDataTable
   decode (673 movesets). → DLC movesets lane (moveset_dlc_index.json).
2. **Jeff Hardy RAW '02 (retro ~2000):** ALREADY converted + wired as Jett Gnarly's default
   in PR #262 (wave 3e, open, in the merge queue). Smokey 2K26 mod, 538 joints, gates PASS,
   renders look-checked. NOT re-converted by this lane — the merge coordinator owns #262.
   FLAG: 3e converted with the pre-#264 converter (no ZYX Euler fix) — the #262 resolution
   should re-convert with the fixed converter.
3. **Matt Hardy:** Breezus TNA '26 wired (Mokk Gnarly default); Jebuscrisps V1 2K26 in hand.
4. **Kelly Kelly + Torrie Wilson mods:** dirs exist in assets/models/2k26/ on web-upgrade
   (eras TBD — verify against the DLC versions).

### Blocked — needs post-v1.06 data (the 15th CAK / DODI download)
- ALL of Seasons 2–6 superstars + personas (no charIds, no movesets, no models in hand).
- ALL of the Street Fighter pack (zero strings in the v1.06 SDB).
- Persona Card Pack personas, WM42 Pack personas + arenas.
- The depot's 15th CAK (142.03 GiB total vs v1.06's 14) likely holds the Oct 28 content
  (S6 + SF pack). Reaching it needs the DODI 2K26 download, queued behind the +200GB Oracle
  expansion (needs Mars's console sign-in — main chat owns it).
- ALL stock/DLC .mcds live in Tier 4 CAKs (bf51/52/56/57/60/61/80/90/100). bf51 is
  GENUINELY CORRUPT in the FitGirl repack as authored — re-downloading won't help.

### Blocked — needs a community mod (hunt running)
- **Retro AJ Styles** (TNA '02–'05 or S6 "AJ Styles Retro"): no model anywhere in hand.
  HUNT_LIST.md: "Best modder source: none known — PWM search first."
- S2–S6 DLC superstars without mods in hand (see §1).
- SF pack personas as mods (if any exist).

## 4. Lanes

- **Mod hunt** (child): ~/workspace/bannon-dlc-personas/hunt/ — retro AJ first, then S2–S6,
  persona packs, SF pack. Report: hunt/HUNT_REPORT.md.
- **DLC movesets** (child): ~/workspace/bannon-dlc-personas/movesets/ — moveset_dlc_index.json
  PR vs muse/web-upgrade. Report: movesets/REPORT.md.
- **Conversion** (this lane, after the hunt returns): convert found persona mods with the
  FIXED converter only (PR #264: ZYX + pal guard + top-4 weight fix + BONE-variant
  detection), gates incl. A7, posed renders, wire as MAIN defaults, PRs vs muse/web-upgrade.

## 5. Canon mapping (Mars's names for the priorities)

- AJ Styles → **The Phenom** (retro AJ becomes the TRUE default when it lands; Sept 2025
  look drops to a later attire).
- Jeff Hardy → **Jett Gnarly** (RAW '02 is the default in PR #262; 1999–2001 Team Xtreme
  is the hunt list's true default if a mod is ever found).
- Matt Hardy → **Mokk Gnarly** (TNA '26 is the placeholder default; 1999–2001 Team Xtreme
  is the true default).
