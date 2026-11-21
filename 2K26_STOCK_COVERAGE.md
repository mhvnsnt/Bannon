# WWE 2K26 Stock Roster Audit — Coverage for Bannon

**Date:** 2026-11-21 · **Lane:** bannon-2k26-stock-audit · **Branch:** muse/2k26-stock-audit
**Sources:** 2K26 v1.06 (FitGirl, 14 CAKs) — charId/name tables, MyGM stars, entrance
registry, moveset records, profiles, titantrons, CAK catalogs (bf01/bf03/bf50/bf52 full,
bf02 197-entry sample), extracted .mcd set (166 files).

> **Snapshot caveat:** our 2K26 data is v1.06. The current Steam depot has **15 CAKs**
> (142.03 GiB) vs v1.06's 14 — newer MyFACTION personas and DLC added after v1.06 are
> NOT in this audit. A newer snapshot would add them; per Mars's rule this lane does
> NOT download from Steam. The SDB name pass (PR #227 decoded all 12 .sdb, 714,104
> strings; name-pass lane running) will resolve the 401 unnamed charIds below.

## Headline numbers

| Population | Count |
|---|---:|
| Character slots (charIds, excl. 65535 sentinel) | **936** |
| Named (slug or MyGM short name) | 535 |
| Unnamed (name lives in the encrypted ENG.sdb — PR #227 decoded it, name pass pending) | 401 |
| MyGM stars | 479 |
| With a moveset record | 673 |
| With a profile record | 921 |
| With a titantron | 225 |
| Distinct named persons (~, incl. referees/announcers/staff) | ~474 |
| Persona groups (one person, several charIds) | 40 groups / 102 charIds |
| Model .mcd IN HAND (extracted) | 40 slots |
| Model .mcd in a catalogued CAK (extractable now) | 1 slot (a referee) |
| Model .mcd NOT located in any catalog we hold | 894 slots |

### Era split (titantron years — the closest base/DLC proxy in this data)

| Years on titantron | CharIds | Read |
|---|---:|---|
| 2025 only | 112 | Base-roster era |
| 2026 only | 102 | Newer additions (post-launch personas / DLC-era) |
| 2025 + 2026 | 10 | In both |
| 2022 only | 1 | Legacy holdover |
| No year (no titantron) | 711 | Mostly MyGM-only stars + unnamed slots |

Base vs DLC vs persona cannot be separated cleanly from this data — the game does
not tag charIds that way in the tables we hold. The 2026-only group is the best
proxy for post-launch additions. Personas ARE visible: 40 persona groups cover 102
charIds (same person, several eras/attires as separate slots).

### Special ranges (not people)

- **6000/10000 ranges:** 14 tag-team/stable entries, not individual people.
- **2100s:** intro records.
- **3000–3199:** 200 unnamed slots — likely CAW / MyRISE templates.

### Unnamed charIds (401) — ranges

- 106 (1 slot)
- 194 (1 slot)
- 256–258 (3 slots)
- 264 (1 slot)
- 274 (1 slot)
- 276 (1 slot)
- 280 (1 slot)
- 287–289 (3 slots)
- 418 (1 slot)
- 461 (1 slot)
- 466–468 (3 slots)
- 472–485 (14 slots)
- 488 (1 slot)
- 490–491 (2 slots)
- 493–498 (6 slots)
- 500 (1 slot)
- 506 (1 slot)
- 509 (1 slot)
- 512 (1 slot)
- 553 (1 slot)
- 556–558 (3 slots)
- 566–570 (5 slots)
- 601 (1 slot)
- 711 (1 slot)
- 777 (1 slot)
- 779–788 (10 slots)
- 790–791 (2 slots)
- 822 (1 slot)
- 905–908 (4 slots)
- 983 (1 slot)
- 1010–1015 (6 slots)
- 1020–1023 (4 slots)
- 1238 (1 slot)
- 1246 (1 slot)
- 1252–1253 (2 slots)
- 1259 (1 slot)
- 1261 (1 slot)
- 1324 (1 slot)
- 1464 (1 slot)
- 1474–1475 (2 slots)
- 1899–1919 (21 slots)
- 2000–2009 (10 slots)
- 2050–2055 (6 slots)
- 2100–2107 (8 slots)
- 2109 (1 slot)
- 2111–2122 (12 slots)
- 2126 (1 slot)
- 2130–2133 (4 slots)
- 2135–2150 (16 slots)
- 2200–2215 (16 slots)
- 2250–2254 (5 slots)
- 3000–3199 (200 slots)
- 65528–65534 (7 slots)

## Coverage: who Bannon needs vs what's in stock

Needed people checked: **569** (roster 59 + canon 481 + hunt lists +
roster-known canon mappings).

| Verdict | People | Meaning |
|---|---:|---|
| **STOCK** | **30** entries (29 distinct people — JBL appears twice, two book chars) | In 2K26 stock — pull the model from the game files first (Mars's stock-first rule) |
| **POSSIBLE** | 4 | First-name-only MyGM match on an unnamed charId — the SDB name pass decides |
| **NOT-STOCK** | 138 | Not in 2K26 stock — mod hunt (or another game) is the route |
| **SCRIPT** (non-Latin) | 397 | Japanese-script KoC2/VPW2 names — cannot match 2K26's Latin data without transliteration; overwhelmingly KoC2-only wrestlers, not WWE people |

- Hunt-list people: **17 of 57 in stock.**
- Canon 481: **1 in stock** (Vader); 391 are Japanese-script; the rest are Latin-script
  non-WWE wrestlers (see appendix).
- Roster 59: **11 of 59 map to real people**
  (the rest are Bannon originals with no real-person basis in the docs).

### STOCK — 30 entries, 43 charIds

**Model status for ALL 43: NOT located in any catalog we hold.** Stock coverage is
roster coverage, not model-in-hand coverage. Every one of these .mcds still has to
be pulled from the CAKs (bf01/bf03/bf52 catalogs don't list them; they live in the
uncatalogued CAKs or the FitGirl bins — the FitGirl unpack lane is the path).
The 40 IN-HAND .mcds are 10 current wrestlers (Punk, Jey Uso, Roman Reigns, Alexa
Bliss, Nia Jax, Liv Morgan, Bianca Belair, Iyo Sky, Rhea Ripley, Cody Rhodes), 24
referees and 6 announcers/staff — none of the 30 needed people below.

| Person | Book character | Stock charIds (name / slug / years) | Match basis |
|---|---|---|---|
| AJ Styles (Allen Jones) | The Phenom | 610 Aj Styles `AJ_STYLES` [2026] | exact full-name match |
| Abyss | Titan | 1347 Abyss (GM name only) | GM full-name match (no slug yet — SDB name pass confirms) |
| Billy Gunn (Monty Sopp) | Ass-Man" Billy | 317 Billy Gunn 99 `BILLY_GUNN_99` [2025] | exact full-name match |
| Bret Hart | The Hitman | 177 Bret The Hitman Hart `BRET_THE_HITMAN_HART` [2025] | first+last match |
| Brock Lesnar | Finxsse | 343 Brock Lesnar `BROCK_LESNAR` [2026]; 1423 Brock Lesnar 13 `BROCK_LESNAR_13` [2026] | exact full-name match |
| Damian Priest | Sombra Negra | 922 Damian Priest `DAMIAN_PRIEST` [2025] | exact full-name match |
| Eddie Guerrero | Finxsse | 118 Eddie Guerrero `EDDIE_GUERRERO` [2025]; 957 Eddie Guerrero 97 `EDDIE_GUERRERO_97` [2025] | exact full-name match |
| Goldberg (Bill Goldberg) | Bill Dozer | 361 Goldberg `GOLDBERG` [2026] | exact full-name match |
| JBL (John "Bradshaw" Layfield) | The Secretary of Defense | 114 Jbl 08 `JBL_08` [2026] | exact full-name match |
| JBL (John Layfield) | C4. Hawk | 114 Jbl 08 `JBL_08` [2026] | exact full-name match |
| Kane | Vain Abel | 107 Kane `KANE` [2025]; 348 Kane 98 `KANE_98` [2026]; 951 Kane 08 `KANE_08` [2025] | exact full-name match |
| Kevin Nash | Big Cash | 395 Diesel `DIESEL` [2025] | alias: Kevin Nash = diesel |
| Kurt Angle | Perk Spangled | 105 Kurt Angle `KURT_ANGLE` [2025] | exact full-name match |
| Lita (Amy Dumas) | Luna | 124 Lita (GM name only) | GM full-name match (no slug yet — SDB name pass confirms) |
| Mick Foley | Jack Slade | 144 Mick Foley `MICK_FOLEY` [2026] | exact full-name match |
| New Jack | Cain Elias | 1349 New Jack (GM name only) | GM full-name match (no slug yet — SDB name pass confirms) |
| Penta El Zero Miedo (Pentagón Jr.) | The Matador | 1351 Penta `PENTA` [2025] | ring-name match (penta) |
| Rey Fénix | The Phoenix | 1453 Rey Fenix `REY_FENIX` [2026] | exact full-name match |
| Road Dogg (Brian James) | The Dogg | 313 Road Dogg `ROAD_DOGG` [2025]; 456 Road Dogg (GM name only) | exact full-name match |
| Rob Van Dam | O. Godd Damme | 116 Rob Van Dam `ROB_VAN_DAM` [2025] | exact full-name match |
| Scott Hall (Razor Ramon) | Vato | 396 Scott Hall `SCOTT_HALL` [2025] | exact full-name match |
| Scott Steiner | Aaron Reiner | 1037 Scott Steiner 93 `SCOTT_STEINER_93` [2025]; 1207 Scott Steiner `SCOTT_STEINER` [2025] | exact full-name match |
| Steve Austin | Stone Core | 101 Steve Austin 97 `STEVE_AUSTIN_97` [2025] | exact full-name match |
| The Boogeyman (Marty Wright) | Papa Bones | 970 The Boogeyman (GM name only) | GM full-name match (no slug yet — SDB name pass confirms) |
| The Great Khali | Titan | 419 The Great Khali (GM name only) | GM full-name match (no slug yet — SDB name pass confirms) |
| The Great Muta | Kiko Tanaka | 1117 The Great Muta (GM name only) | GM full-name match (no slug yet — SDB name pass confirms) |
| The Rock (Dwayne Johnson) | The Boulder | 100 The Rock `THE_ROCK` [2025]; 344 The Rock 01 `THE_ROCK_01` [2025]; 1157 The Rock (GM name only); 1413 The Rock 13 `THE_ROCK_13` [2026]; 1497 The Rock (GM name only) | exact full-name match |
| The Undertaker | Cain Elias | 103 Undertaker `UNDERTAKER` [2025]; 210 Undertaker Big Evil `UNDERTAKER_BIG_EVIL` [2025]; 962 Undertaker 98 `UNDERTAKER_98` [2025]; 1412 Undertaker (GM name only) | exact full-name match |
| Vader | — | 337 Vader `VADER` [2025] | exact full-name match |
| X-Pac (Sean Waltman) | X-Kid | 459 Syxx `SYXX` [2025] | alias: X-Pac (Sean Waltman) = syxx |

**Foley personas (all four in stock):** Mick Foley 144 (`MICK_FOLEY`, 2026), Cactus
Jack 245 (`CACTUS_JACK`), Mankind 246 (`MANKIND`), Dude Love 247 (`DUDE_LOVE`).
Mangle = Mankind 246, Guy Hate = Dude Love 247 — both go STOCK-FIRST per Mars's
order; the concept art is the attire reference.

**Persona notes:**
- Kevin Nash is in stock ONLY as Diesel 395 — there is no Nash-as-himself slot.
- X-Pac is in stock ONLY as Syxx 459 — no X-Pac-as-himself slot.
- The Rock has 5 charIds (100, 344, 1157, 1413, 1497); CM Punk has 10 (the most of
  anyone in the game); Undertaker 4 (103, 210 Big Evil, 962 '98, 1412); Kane 3;
  Triple H 3. Shawn Michaels has 3 identical charIds (145/365/457) — eras
  indistinguishable from the available data.
- Abyss 1347, New Jack 1349, Great Khali 419, Great Muta 1117, Boogeyman 970 and
  Lita 124 are GM-name-only matches (no slug, no titantron) — the SDB name pass
  confirms them, but the MyGM display names are the persons' full ring names.

### POSSIBLE — 4 (the SDB name pass decides)

| Person | Candidate charId | Why it's only POSSIBLE |
|---|---|---|
| Chris Benoit | 1343 (GM short name "Chris") | One unnamed "Chris" charId; Benoit and Jericho can't both be it. Benoit is effectively ruled out (WWE does not include him in modern games) — the SDB pass names 1343. |
| Chris Jericho | 1343 (GM short name "Chris") | Same charId as Benoit — collision. Jericho is AEW; 1343 could be another Chris entirely. |
| Matt Hardy | 1097 (GM short name "Matt") | Unnamed "Matt" — could be Hardy, Riddle, or another Matt. Jeff Hardy has NO candidate at all (NOT-STOCK). |
| Jay-Z (Shawn Carter) | 453 (GM short name "Jay") | Almost certainly spurious — Jay-Z is not a WWE person; 453 is some wrestler named Jay. Listed only because the first-name match exists. |

**Ruled OUT by the same check (not POSSIBLE):** Akira Maeda, Akira Taue and KoC2's
AKIRA all pointed at charId 707 — but 707 is **Akira Tozawa** (slug `AKIRA_TOZAWA`,
titantron 707_AKIRA_TOZAWA_2025). All three are NOT-STOCK.

### NOT-STOCK — hunt-list people (36): mods fill the gap

| Person | Book character | Note |
|---|---|---|
| A-Train (Matt Bloom — also Albert, Tensai, Lord Tensai) | Locomotive | Locomotive — Lane 6 hunt running (all his names, 2K26→2K25→back). |
| ASAP Rocky (Rakim Mayers) | 7. Pretty Flacko |  |
| BeatKing (Justin Riley) | 8. Club God |  |
| Big Daddy V (also Viscera, Mabel — Nelson Frazier Jr.) | Gorgon | Gorgon — the V Pack mods (wave 3d) are the route. |
| Christian (Christian Cage / Jason Reso) | Crux | Crux — AEW; not in 2K26. |
| Donald Trump | 19. Ronald Slump |  |
| Drago (Víctor Manuel Soto Flores) | C2. The Dragon |  |
| Elon Musk | 18. Devon Trust |  |
| Frida Kahlo | 13. Magdalena |  |
| Gangrel (David Heath) | Grave | Grave — canon priority #1; no Gangrel in stock, mod hunt stands. |
| Jaleel White | 16. Trap Shinobi / Jaleel |  |
| Jean-Michel Basquiat | 10. Jean |  |
| Jeff Hardy | Jett Gnarly | Jett Gnarly — no candidate charId at all (Matt has a POSSIBLE). |
| John Cena Sr | 21. The Dad / Mr | Book's The Dad / Mr. Ford — his son is in the game, he isn't. |
| Kanye West (Ye) | 3. Ronye |  |
| Karl Anderson (Chad Allegra) | Gunner | Gunner — released from WWE 2025; not in 2K26. |
| Kodak Black (Bill Kahan Kapri) | 1. Lil Bill |  |
| Lil Keed (Raqhid Render) | 6. Prince |  |
| Luchasaurus (Austin Matelson) | C3. The Dino |  |
| Luke Gallows (Andrew Hankinson) | Big LG. Faction: The Shooters. | Big LG — same, released 2025. |
| Matanza Cueto (played by Jeff Cobb) | The Sacrifice |  |
| Melissa Santos | 20. The Ring Announcer |  |
| Pusha T (Terrence Thornton) | 4. Krusha P |  |
| Rihanna (Robyn Fenty) | 17. The Bad Gal |  |
| Road Warrior Animal (Joe Laurinaitis) | The Animal | The Animal — LOD not in 2K26. |
| Road Warrior Hawk (Michael Hegstrand) — INFERRED, PENDING | Iron Tusk | Iron Tusk — inferred match, Mars hasn't confirmed. |
| Ron Simmons (Farooq) | C1. Maroon | C1 — Acolytes mods are the route (JBL himself IS stock, 114). |
| Salvador Dalí | 12. Salvador |  |
| Shane McMahon | Sam Kennedy | Sam Kennedy — not in 2K26 stock. |
| Sting (Steve Borden) | Toxin | Toxin — 7 attires already converted (PR #222), rigged. |
| Terrence Howard | 15. Lucious |  |
| Titus O'Neil (Thaddeus Bullard) | Big Dawg" Titus | Big Dawg Titus — 2K25 pack in hand (wave 3g). |
| Travis Scott (Jacques Webster) | 9. La Flame |  |
| Vincent van Gogh | 11. Vincent |  |
| Will Smith | 14. Agent Smith |  |
| Young Thug (Jeffery Williams) | 5. Slime |  |

### Roster 59 → real people (11 mapped)

| Roster name | Real person | In 2K26 stock? |
|---|---|---|
| Cain Elias | New Jack | YES — 1349 |
| Cain Elias | The Undertaker | YES — 103, 962 |
| Finxsse | Brock Lesnar | YES — 343, 1423 |
| Finxsse | Eddie Guerrero | YES — 118, 957 |
| Kiko Tanaka | The Great Muta | YES — 1117 |
| O. Godd Damme | Rob Van Dam | YES — 116 |
| Perk Spangled | Kurt Angle | YES — 105 |
| Sombra Negra | Damian Priest | YES — 922 |
| Stone Core | Steve Austin | YES — 101 |
| Titan | Abyss | YES — 1347 |
| Titan | The Great Khali | YES — 419 |
| Vain Abel | Kane | YES — 107, 348, 951 |
| Viper | ヴァイティング・パイソン (KoC2) | SCRIPT — Japanese name, cannot match 2K26's Latin data |
| Wildebeest | Rhino | NO — mod hunt |

The other 48 roster names are Bannon originals with no real-person
basis in the docs (Atlas Vance, Awa Pop, Bannon, Blue P6, Brisk CJ, Bruno, Brutus, Buffalo Bill, Cassian Thorne, Cierra, Cornerstone, Crash Dummy, Doc Frank, Edwin J. Kennedy, Golem, Jager, Kage, Karma, Kevin, King Tyrant, Kinpo, Kronos, MDickie Legend, Maime, Marquis, Master Sensei, Michiko, Mortus, Nexus Prime, Pablo, Pantera, Purple Rain, Queen Tyneshia, Red Cloud, Ronin, Scimitar, Silvertongue, Skull, Solaris Justice, Star, Stick-Up, Tarzanian Devil, The Chairman, Theory, Wreck Patterson, Yukihyō, Zephyr, Zui).

**The four numbered characters:** Angle (Perk Spangled, 105), Austin (Stone Core,
101 '97), Van Dam (O. Godd Damme, 116) are all in stock. **Rhino (Wildebeest) is
NOT in 2K26** — the one of the four who needs a mod hunt. **The Elias brothers:**
Undertaker → Cain Elias (4 charIds) and Kane → Vain Abel (3 charIds) are both in
stock. Finxsse's style basis (Eddie Guerrero 118/957 + Brock Lesnar 343/1423) is
in stock, but the Finxsse match itself is UNCERTAIN — Mars hasn't ruled.

## What a newer snapshot would add

- The current depot's 15th CAK + post-v1.06 MyFACTION personas and DLC (the 2026
  group in this audit is only what v1.06 shipped). Anyone who joined WWE / was
  added as a persona after v1.06 is invisible here.
- The SDB name pass (decoded strings + f13-hash join) names the 401 unnamed
  charIds — it may promote some NOT-STOCK verdicts (a needed person hiding under
  an unnamed charId) and will settle the 4 POSSIBLEs.
- The FitGirl unpack lane recovers the missing CAKs (full bf02 + Tier 4 51/56/57/
  60/61/80/100), which is where the 43 STOCK .mcds and the 894 unlocated .mcds live.

## Method & limits

- Matching: exact full-name, ring-name alias table (Diesel=Nash, Syxx=X-Pac, etc.),
  first-token ring-name match (Penta), first+last match, GM full-name match (no-slug
  charIds only), first-name-only GM match (POSSIBLE, unnamed charIds only).
  Last-name-only matching was tried and dropped — it produced false positives
  (Kodak Black → Aleister Black, Pusha T → Booker T).
- Japanese-script names (391 canon entries) cannot match 2K26's Latin-script data
  without transliteration. The one confirmed crossover found via GM short names is
  The Great Muta (1117). Tajiri, Funaki, Chono, Hashimoto, Kobashi, Misawa, Inoki,
  Hakushi, Liger, Brody and Big Show were checked by name and are NOT in the named data.
- 'NOT-STOCK' means 'not found in the named data we hold (v1.06)'. An unnamed charId
  could still turn out to be a needed person once the SDB name pass lands — the
  verdicts most exposed to that are the single-first-name POSSIBLEs and any
  legend who could plausibly be a MyGM-only star.
- Scripts: `build_inventory.py`, `crossref.py`, `gen_doc_data.py` in the lane workdir;
  data: `inventory.json`, `coverage.json`, `stock_table.json`.

## Appendix A — full named stock list (535 charIds)

CharId, display name, slug (blank = MyGM short name only, no slug), titantron
years, model status. IN-HAND = .mcd extracted locally; IN-CAK = .mcd listed in a
catalogued CAK; NOT-LOCATED = .mcd not in any catalog we hold.

| CharId | Name | Slug | Years | Model |
|---:|---|---|---| ---|
| 100 | The Rock | THE_ROCK | 2025 | NOT-LOCATED |
| 101 | Steve Austin 97 | STEVE_AUSTIN_97 | 2025 | NOT-LOCATED |
| 102 | Triple H | TRIPLE_H | 2025 | NOT-LOCATED |
| 103 | Undertaker | UNDERTAKER | 2025 | NOT-LOCATED |
| 105 | Kurt Angle | KURT_ANGLE | 2025 | NOT-LOCATED |
| 107 | Kane | KANE | 2025 | NOT-LOCATED |
| 108 | Booker T | BOOKER_T | 2025 | NOT-LOCATED |
| 109 | Hulk Hogan 02 | HULK_HOGAN_02 | 2025 | NOT-LOCATED |
| 114 | Jbl 08 | JBL_08 | 2026 | NOT-LOCATED |
| 116 | Rob Van Dam | ROB_VAN_DAM | 2025 | NOT-LOCATED |
| 118 | Eddie Guerrero | EDDIE_GUERRERO | 2025 | NOT-LOCATED |
| 119 | Andre The Giant | ANDRE_THE_GIANT | 2025 | NOT-LOCATED |
| 120 | Bubba Ray |  | — | NOT-LOCATED |
| 121 | D-Von |  | — | NOT-LOCATED |
| 123 | Rey Mysterio | REY_MYSTERIO | 2026 | NOT-LOCATED |
| 124 | Lita |  | — | NOT-LOCATED |
| 126 | Trish Stratus | TRISH_STRATUS | 2026 | NOT-LOCATED |
| 139 | John Cena | JOHN_CENA | 2026 | NOT-LOCATED |
| 144 | Mick Foley | MICK_FOLEY | 2026 | NOT-LOCATED |
| 145 | Shawn Michaels | SHAWN_MICHAELS | 2025 | NOT-LOCATED |
| 146 | Ravishing Rick Rude | RAVISHING_RICK_RUDE | 2025 | NOT-LOCATED |
| 147 | Stephanie Mcmahon | Stephanie_McMahon | 2022 | NOT-LOCATED |
| 157 | Shawn |  | — | NOT-LOCATED |
| 159 | Rowdy Roddy Piper | ROWDY_RODDY_PIPER | 2025 | NOT-LOCATED |
| 161 | Randy Orton | RANDY_ORTON | 2026 | NOT-LOCATED |
| 176 | Kofi Kingston | KOFI_KINGSTON | 2026 | NOT-LOCATED |
| 177 | Bret The Hitman Hart | BRET_THE_HITMAN_HART | 2025 | NOT-LOCATED |
| 180 | Jim The Anvil Neidhart | JIM_THE_ANVIL_NEIDHART | 2025 | NOT-LOCATED |
| 192 | Taunt |  | — | IN-CAK (no .mcd) |
| 193 | Mr Perfect | MR_PERFECT | 2026 | NOT-LOCATED |
| 209 | Dusty Rhodes | DUSTY_RHODES | 2025 | NOT-LOCATED |
| 210 | Undertaker Big Evil | UNDERTAKER_BIG_EVIL | 2025 | NOT-LOCATED |
| 212 | British Bulldog | BRITISH_BULLDOG | 2025 | NOT-LOCATED |
| 218 | The Miz | THE_MIZ | 2025 | NOT-LOCATED |
| 232 | Macho Man Randy Savage | MACHO_MAN_RANDY_SAVAGE | 2025 | NOT-LOCATED |
| 234 | Miss |  | — | NOT-LOCATED |
| 245 | Cactus Jack | CACTUS_JACK | 2025 | NOT-LOCATED |
| 246 | Mankind | MANKIND | 2025 | NOT-LOCATED |
| 247 | Dude Love | DUDE_LOVE | 2025 | NOT-LOCATED |
| 249 | Bobby |  | — | NOT-LOCATED |
| 254 | Ultimate Warrior | ULTIMATE_WARRIOR | 2025 | NOT-LOCATED |
| 255 | Referee 00 2019 |  | — | IN-HAND |
| 259 | Referee 2 00 |  | — | IN-HAND |
| 260 | Referee F 00 |  | — | IN-HAND |
| 261 | Referee F 2 00 |  | — | IN-CAK |
| 269 | Jean Paul Levesque | JEAN_PAUL_LEVESQUE | 2025 | NOT-LOCATED |
| 271 | Hulk |  | — | NOT-LOCATED |
| 272 | R Truth | R_TRUTH | 2025 | NOT-LOCATED |
| 273 | Ring Bell Staff 2017 |  | — | IN-HAND |
| 278 | Drew Mcintyre | DREW_MCINTYRE | 2025 | NOT-LOCATED |
| 279 | Sheamus | SHEAMUS | 2025 | NOT-LOCATED |
| 286 | Teddy |  | — | NOT-LOCATED |
| 290 | Natalya | NATALYA | 2026 | NOT-LOCATED |
| 291 | Maryse 09 | MARYSE_09 | 2026 | NOT-LOCATED |
| 312 | Cm Punk | CM_PUNK | 2026 | IN-HAND |
| 313 | Road Dogg | ROAD_DOGG | 2025 | NOT-LOCATED |
| 314 | X-Pac |  | — | NOT-LOCATED |
| 317 | Billy Gunn 99 | BILLY_GUNN_99 | 2025 | NOT-LOCATED |
| 332 | Jimmy Uso | JIMMY_USO | 2026 | NOT-LOCATED |
| 333 | Jey Uso | JEY_USO | 2026 | IN-HAND |
| 334 | Razor Ramon | RAZOR_RAMON | 2025 | NOT-LOCATED |
| 335 | Kevin |  | — | NOT-LOCATED |
| 337 | Vader | VADER | 2025 | NOT-LOCATED |
| 343 | Brock Lesnar | BROCK_LESNAR | 2026 | NOT-LOCATED |
| 344 | The Rock 01 | THE_ROCK_01 | 2025 | NOT-LOCATED |
| 348 | Kane 98 | KANE_98 | 2026 | NOT-LOCATED |
| 355 | Naomi | NAOMI | 2026 | NOT-LOCATED |
| 358 | Triple H 99 | TRIPLE_H_99 | 2025 | NOT-LOCATED |
| 361 | Goldberg | GOLDBERG | 2026 | NOT-LOCATED |
| 365 | Shawn Michaels | SHAWN_MICHAELS | 2025 | NOT-LOCATED |
| 368 | Roman Reigns | ROMAN_REIGNS | 2026 | IN-HAND |
| 369 | Seth Rollins | SETH_ROLLINS | 2026 | NOT-LOCATED |
| 374 | Paul Heyman | PAUL_HEYMAN | 2026 | NOT-LOCATED |
| 382 | John Cena 13 | JOHN_CENA_13 | 2026 | NOT-LOCATED |
| 383 | Aj Lee 15 | AJ_LEE_15 | 2026 | NOT-LOCATED |
| 384 | Big E |  | — | NOT-LOCATED |
| 387 | Nikki Bella | NIKKI_BELLA | 2026 | NOT-LOCATED |
| 395 | Diesel | DIESEL | 2025 | NOT-LOCATED |
| 396 | Scott Hall | SCOTT_HALL | 2025 | NOT-LOCATED |
| 398 | Bray Wyatt | BRAY_WYATT | 2025 | NOT-LOCATED |
| 400 | Erick |  | — | NOT-LOCATED |
| 402 | Lex Luger | LEX_LUGER | 2025 | NOT-LOCATED |
| 404 | Diamond Dallas Page | DIAMOND_DALLAS_PAGE | 2025 | NOT-LOCATED |
| 405 | Terry Funk | TERRY_FUNK | 2025 | NOT-LOCATED |
| 406 | Sandman | SANDMAN | 2025 | NOT-LOCATED |
| 411 | Batista 14 | BATISTA_14 | 2026 | NOT-LOCATED |
| 415 | The Iron Sheik |  | — | NOT-LOCATED |
| 419 | The Great Khali |  | — | NOT-LOCATED |
| 420 | Xavier Woods | XAVIER_WOODS | 2026 | NOT-LOCATED |
| 421 | Mosh |  | — | NOT-LOCATED |
| 422 | Thrasher |  | — | NOT-LOCATED |
| 423 | Honky Tonk Man | HONKY_TONK_MAN | 2025 | NOT-LOCATED |
| 424 | Rusev | RUSEV | 2026 | NOT-LOCATED |
| 428 | Sensational Sherri | SENSATIONAL_SHERRI | 2025 | NOT-LOCATED |
| 429 | Sami Zayn | SAMI_ZAYN | 2026 | NOT-LOCATED |
| 444 | Stephanie |  | — | NOT-LOCATED |
| 446 | El Ordinario |  | — | NOT-LOCATED |
| 447 | Hector |  | — | NOT-LOCATED |
| 448 | Cangrejita |  | — | NOT-LOCATED |
| 451 | Geneva |  | — | NOT-LOCATED |
| 452 | Odyssey |  | — | NOT-LOCATED |
| 453 | Jay |  | — | NOT-LOCATED |
| 454 | Fanny |  | — | NOT-LOCATED |
| 456 | Road Dogg |  | — | NOT-LOCATED |
| 457 | Shawn Michaels | SHAWN_MICHAELS | 2025 | NOT-LOCATED |
| 459 | Syxx | SYXX | 2025 | NOT-LOCATED |
| 487 | Carly |  | — | NOT-LOCATED |
| 489 | Psycho Sally |  | — | NOT-LOCATED |
| 507 | Barron |  | — | NOT-LOCATED |
| 554 | Michael Cole |  | — | IN-HAND |
| 555 | Corey Graves |  | — | IN-HAND |
| 562 | Rikishi | RIKISHI | 2025 | NOT-LOCATED |
| 565 | Stephanie |  | — | NOT-LOCATED |
| 576 | Finn Balor | FINN_BALOR | 2026 | NOT-LOCATED |
| 578 | Kevin Owens | KEVIN_OWENS | 2026 | NOT-LOCATED |
| 581 | Tyler Breeze | TYLER_BREEZE | 2025 | NOT-LOCATED |
| 584 | Alundra Blayze | ALUNDRA_BLAYZE | 2025 | NOT-LOCATED |
| 610 | Aj Styles | AJ_STYLES | 2026 | NOT-LOCATED |
| 611 | Becky Lynch | BECKY_LYNCH | 2025,2026 | NOT-LOCATED |
| 612 | Charlotte Flair | CHARLOTTE_FLAIR | 2026 | NOT-LOCATED |
| 614 | Chad |  | — | NOT-LOCATED |
| 620 | Alexa Bliss | ALEXA_BLISS | 2025,2026 | IN-HAND |
| 621 | Asuka | ASUKA | 2026 | NOT-LOCATED |
| 622 | Bayley | BAYLEY | 2026 | NOT-LOCATED |
| 625 | Apollo |  | — | NOT-LOCATED |
| 626 | The Demon |  | — | NOT-LOCATED |
| 629 | Nia Jax | NIA_JAX | 2025 | IN-HAND |
| 630 | Shinsuke |  | — | NOT-LOCATED |
| 649 | Referee Victoria DEricco |  | — | IN-HAND |
| 652 | Referee Shawn Bennett |  | — | IN-HAND |
| 653 | Referee Jason Ayers |  | — | IN-HAND |
| 654 | Referee Ryan Tran |  | — | IN-HAND |
| 655 | Referee Dan Engler |  | — | IN-HAND |
| 656 | Referee Dallas Irvin |  | — | IN-HAND |
| 657 | Referee Derek Sanders |  | — | IN-HAND |
| 658 | Referee Joey Gonzales |  | — | IN-HAND |
| 659 | Referee Felix Fernandez |  | — | IN-HAND |
| 660 | Referee Gary Wilson |  | — | IN-HAND |
| 661 | Referee Chip Danning |  | — | IN-HAND |
| 662 | Referee Jeremy Marcus |  | — | IN-HAND |
| 663 | Referee Chad Patton |  | — | IN-HAND |
| 664 | Referee Danilo Anfibio |  | — | IN-HAND |
| 665 | Referee Aja Smith |  | — | IN-HAND |
| 666 | Referee Eddie Orengo |  | — | IN-HAND |
| 667 | Referee Jessika Carr |  | — | IN-HAND |
| 668 | Referee Charles Robinson |  | — | IN-HAND |
| 669 | Referee Rod Zapata |  | — | IN-HAND |
| 670 | Referee John Cone |  | — | IN-HAND |
| 671 | Referee Adrian Butler |  | — | IN-HAND |
| 684 | Mike Rome |  | — | IN-HAND |
| 691 | Johnny |  | — | NOT-LOCATED |
| 692 | Tommaso |  | — | NOT-LOCATED |
| 707 | Akira Tozawa | AKIRA_TOZAWA | 2025 | NOT-LOCATED |
| 710 | Noam Dar | NOAM_DAR | 2026 | NOT-LOCATED |
| 714 | Aleister Black | ALEISTER_BLACK | 2025,2026 | NOT-LOCATED |
| 734 | Liv Morgan | LIV_MORGAN | 2026 | IN-HAND |
| 740 | Angelo |  | — | NOT-LOCATED |
| 744 | Montez |  | — | NOT-LOCATED |
| 746 | Otis |  | — | NOT-LOCATED |
| 747 | Pete Dunne | PETE_DUNNE | 2025 | NOT-LOCATED |
| 751 | Tyler Bate | TYLER_BATE | 2026 | NOT-LOCATED |
| 753 | Bianca Belair | BIANCA_BELAIR | 2026 | IN-HAND |
| 754 | Kairi Sane | KAIRI_SANE | 2026 | NOT-LOCATED |
| 762 | Zelina Vega | ZELINA_VEGA | 2026 | NOT-LOCATED |
| 763 | Cole |  | — | NOT-LOCATED |
| 772 | Gabriel |  | — | NOT-LOCATED |
| 773 | Slade |  | — | NOT-LOCATED |
| 774 | Chosen |  | — | NOT-LOCATED |
| 775 | Tavish |  | — | NOT-LOCATED |
| 792 | Ava |  | — | NOT-LOCATED |
| 797 | Justine |  | — | NOT-LOCATED |
| 798 | Justine |  | — | NOT-LOCATED |
| 801 | Ivar |  | — | NOT-LOCATED |
| 802 | Erik |  | — | NOT-LOCATED |
| 803 | Candace Lerae | CANDACE_LERAE | 2026 | NOT-LOCATED |
| 807 | Berto |  | — | NOT-LOCATED |
| 814 | Iyo Sky | IYO_SKY | 2026 | IN-HAND |
| 815 | Michin | MICHIN | 2025 | NOT-LOCATED |
| 816 | Rhea Ripley | RHEA_RIPLEY | 2025 | IN-HAND |
| 819 | El Mago |  | — | NOT-LOCATED |
| 823 | Chase |  | — | NOT-LOCATED |
| 832 | Josie |  | — | NOT-LOCATED |
| 838 | Molly |  | — | NOT-LOCATED |
| 839 | Chyna | CHYNA | 2025 | NOT-LOCATED |
| 864 | The Fiend Bray Wyatt | THE_FIEND_BRAY_WYATT | 2025 | NOT-LOCATED |
| 865 | Danielle |  | — | NOT-LOCATED |
| 866 | Ella |  | — | NOT-LOCATED |
| 867 | Ignition |  | — | NOT-LOCATED |
| 868 | Whitney |  | — | NOT-LOCATED |
| 869 | Andrea |  | — | NOT-LOCATED |
| 870 | Maya |  | — | NOT-LOCATED |
| 871 | Cora |  | — | NOT-LOCATED |
| 872 | Nova |  | — | NOT-LOCATED |
| 873 | Lula |  | — | NOT-LOCATED |
| 874 | Sammi |  | — | NOT-LOCATED |
| 875 | Tamara |  | — | NOT-LOCATED |
| 876 | Christina |  | — | NOT-LOCATED |
| 877 | Jodie |  | — | NOT-LOCATED |
| 878 | Beth |  | — | NOT-LOCATED |
| 879 | Vicki |  | — | NOT-LOCATED |
| 880 | Chester |  | — | NOT-LOCATED |
| 881 | Broderick |  | — | NOT-LOCATED |
| 882 | Gunther |  | — | NOT-LOCATED |
| 883 | Duey |  | — | NOT-LOCATED |
| 884 | Adrian |  | — | NOT-LOCATED |
| 885 | Red |  | — | NOT-LOCATED |
| 886 | Jake |  | — | NOT-LOCATED |
| 887 | Mr. Higglesby |  | — | NOT-LOCATED |
| 888 | Jive |  | — | NOT-LOCATED |
| 889 | Nickolas |  | — | NOT-LOCATED |
| 890 | Joel |  | — | NOT-LOCATED |
| 891 | Triton |  | — | NOT-LOCATED |
| 892 | Bobby |  | — | NOT-LOCATED |
| 893 | Clint |  | — | NOT-LOCATED |
| 894 | Trent |  | — | NOT-LOCATED |
| 895 | Kyle |  | — | NOT-LOCATED |
| 896 | Brute |  | — | NOT-LOCATED |
| 897 | Dante |  | — | NOT-LOCATED |
| 898 | Tim |  | — | NOT-LOCATED |
| 899 | Silence |  | — | NOT-LOCATED |
| 900 | Adrin |  | — | NOT-LOCATED |
| 901 | Rich |  | — | NOT-LOCATED |
| 902 | Lurch |  | — | NOT-LOCATED |
| 903 | Red |  | — | NOT-LOCATED |
| 904 | Olaf |  | — | NOT-LOCATED |
| 909 | Angel |  | — | NOT-LOCATED |
| 911 | Gunther | GUNTHER | 2025 | NOT-LOCATED |
| 912 | Ludwig Kaiser | LUDWIG_KAISER | 2025 | NOT-LOCATED |
| 917 | Austin Theory | AUSTIN_THEORY | 2025,2026 | NOT-LOCATED |
| 922 | Damian Priest | DAMIAN_PRIEST | 2025 | NOT-LOCATED |
| 923 | Dominick Mysterio | DOMINICK_MYSTERIO | 2026 | NOT-LOCATED |
| 927 | Raquel Rodriguez | RAQUEL_RODRIGUEZ | 2026 | NOT-LOCATED |
| 928 | Santos Escobar | SANTOS_ESCOBAR | 2025 | NOT-LOCATED |
| 929 | Joaquin |  | — | NOT-LOCATED |
| 930 | Cruz |  | — | NOT-LOCATED |
| 937 | Jd Mcdonagh | JD_MCDONAGH | 2026 | NOT-LOCATED |
| 938 | Alba |  | — | NOT-LOCATED |
| 939 | Eric |  | — | NOT-LOCATED |
| 940 | William |  | — | NOT-LOCATED |
| 941 | Farooq | FAROOQ | 2025 | NOT-LOCATED |
| 944 | Adam |  | — | NOT-LOCATED |
| 947 | Carmelo Hayes | CARMELO_HAYES | 2026 | NOT-LOCATED |
| 951 | Kane 08 | KANE_08 | 2025 | NOT-LOCATED |
| 955 | Rey |  | — | NOT-LOCATED |
| 957 | Eddie Guerrero 97 | EDDIE_GUERRERO_97 | 2025 | NOT-LOCATED |
| 958 | Hulk Hogan Nwo | HULK_HOGAN_NWO | 2025 | NOT-LOCATED |
| 960 | Logan Paul | LOGAN_PAUL | 2025 | NOT-LOCATED |
| 961 | Zoey Stark | ZOEY_STARK | 2025 | NOT-LOCATED |
| 962 | Undertaker 98 | UNDERTAKER_98 | 2025 | NOT-LOCATED |
| 965 | Seth Rollins 15 | SETH_ROLLINS_15 | 2025 | NOT-LOCATED |
| 966 | Yokozuna | YOKOZUNA | 2025 | NOT-LOCATED |
| 967 | Umaga |  | — | NOT-LOCATED |
| 969 | Piper |  | — | NOT-LOCATED |
| 970 | The Boogeyman |  | — | NOT-LOCATED |
| 971 | Ilja Dragunov | ILJA_DRAGUNOV | 2025 | NOT-LOCATED |
| 973 | Hurricane | HURRICANE | 2025 | NOT-LOCATED |
| 974 | Stacy |  | — | NOT-LOCATED |
| 975 | Omos |  | — | NOT-LOCATED |
| 976 | Wes Lee | WES_LEE | 2025 | NOT-LOCATED |
| 978 | Doink the Clown |  | — | NOT-LOCATED |
| 981 | La Knight | LA_KNIGHT | 2026 | NOT-LOCATED |
| 986 | Axiom | AXIOM | 2025,2026 | NOT-LOCATED |
| 991 | Wendy |  | — | NOT-LOCATED |
| 992 | Ridge Holland | RIDGE_HOLLAND | 2026 | NOT-LOCATED |
| 994 | Jacy |  | — | NOT-LOCATED |
| 996 | Roxanne Perez | ROXANNE_PEREZ | 2026 | NOT-LOCATED |
| 1025 | Cody Rhodes | CODY_RHODES | 2026 | IN-HAND |
| 1026 | Bron Breakker | BRON_BREAKKER | 2025,2026 | NOT-LOCATED |
| 1027 | Julius |  | — | NOT-LOCATED |
| 1028 | Brutus |  | — | NOT-LOCATED |
| 1029 | Grayson Waller | GRAYSON_WALLER | 2026 | NOT-LOCATED |
| 1031 | Nikkita |  | — | NOT-LOCATED |
| 1032 | Solo Sikoa | SOLO_SIKOA | 2025 | NOT-LOCATED |
| 1034 | Tiffany Stratton | TIFFANY_STRATTON | 2026 | NOT-LOCATED |
| 1036 | Maxxine Dupri | MAXXINE_DUPRI | 2026 | NOT-LOCATED |
| 1037 | Scott Steiner 93 | SCOTT_STEINER_93 | 2025 | NOT-LOCATED |
| 1038 | Rick Steiner | RICK_STEINER | 2025 | NOT-LOCATED |
| 1039 | B Fab | B_FAB | 2026 | NOT-LOCATED |
| 1042 | Elton |  | — | NOT-LOCATED |
| 1043 | Kit |  | — | NOT-LOCATED |
| 1045 | Tony Dangelo | TONY_DANGELO | 2025 | NOT-LOCATED |
| 1046 | Trick Williams | TRICK_WILLIAMS | 2026 | NOT-LOCATED |
| 1048 | Ivy |  | — | NOT-LOCATED |
| 1051 | Eve Torres | EVE_TORRES | 2025 | NOT-LOCATED |
| 1052 | Wade |  | — | NOT-LOCATED |
| 1054 | Andre Chase | ANDRE_CHASE | 2026 | NOT-LOCATED |
| 1055 | Nathan Frazer | NATHAN_FRAZER | 2025 | NOT-LOCATED |
| 1059 | Sol Ruca | SOL_RUCA | 2025 | NOT-LOCATED |
| 1060 | Cinnamon |  | — | NOT-LOCATED |
| 1061 | Donna |  | — | NOT-LOCATED |
| 1062 | Sally |  | — | NOT-LOCATED |
| 1063 | Sassy |  | — | NOT-LOCATED |
| 1064 | Battleship |  | — | NOT-LOCATED |
| 1065 | Clubberella |  | — | NOT-LOCATED |
| 1066 | Sensational |  | — | NOT-LOCATED |
| 1067 | Pretty |  | — | NOT-LOCATED |
| 1068 | Sammi |  | — | NOT-LOCATED |
| 1069 | Carolina |  | — | NOT-LOCATED |
| 1070 | Ali |  | — | NOT-LOCATED |
| 1071 | Cindy |  | — | NOT-LOCATED |
| 1072 | Billie |  | — | NOT-LOCATED |
| 1073 | Quinn |  | — | NOT-LOCATED |
| 1074 | Precious |  | — | NOT-LOCATED |
| 1075 | Penelope |  | — | NOT-LOCATED |
| 1076 | Neon |  | — | NOT-LOCATED |
| 1077 | Carrie |  | — | NOT-LOCATED |
| 1078 | Trixie |  | — | NOT-LOCATED |
| 1079 | Karen |  | — | NOT-LOCATED |
| 1080 | Flint |  | — | NOT-LOCATED |
| 1081 | Rangvald |  | — | NOT-LOCATED |
| 1082 | Cash |  | — | NOT-LOCATED |
| 1083 | Chuck |  | — | NOT-LOCATED |
| 1084 | Kombucha |  | — | NOT-LOCATED |
| 1085 | Jackson |  | — | NOT-LOCATED |
| 1086 | Cap'n |  | — | NOT-LOCATED |
| 1087 | Clay |  | — | NOT-LOCATED |
| 1088 | Jerry |  | — | NOT-LOCATED |
| 1089 | Nick |  | — | NOT-LOCATED |
| 1090 | Medical |  | — | NOT-LOCATED |
| 1091 | Jerry |  | — | NOT-LOCATED |
| 1092 | Eddie |  | — | NOT-LOCATED |
| 1093 | John |  | — | NOT-LOCATED |
| 1094 | Braden |  | — | NOT-LOCATED |
| 1095 | Al |  | — | NOT-LOCATED |
| 1096 | Heath |  | — | NOT-LOCATED |
| 1097 | Matt |  | — | NOT-LOCATED |
| 1098 | Argus |  | — | NOT-LOCATED |
| 1099 | Stacked |  | — | NOT-LOCATED |
| 1101 | Fallon |  | — | NOT-LOCATED |
| 1102 | Brooks Jensen | BROOKS_JENSEN | 2026 | NOT-LOCATED |
| 1103 | Chelsea Green | CHELSEA_GREEN | 2026 | NOT-LOCATED |
| 1104 | Stacks | STACKS | 2026 | NOT-LOCATED |
| 1105 | Thea Hail | THEA_HAIL | 2026 | NOT-LOCATED |
| 1110 | Bronson Reed | BRONSON_REED | 2026 | NOT-LOCATED |
| 1112 | Josh Briggs | JOSH_BRIGGS | 2025 | NOT-LOCATED |
| 1113 | Triple H Wm30 | TRIPLE_H_WM30 | 2025 | NOT-LOCATED |
| 1114 | Lyra Valkyria | LYRA_VALKYRIA | 2026 | NOT-LOCATED |
| 1115 | Jade Cargill | JADE_CARGILL | 2025 | NOT-LOCATED |
| 1116 | Michelle |  | — | NOT-LOCATED |
| 1117 | The Great Muta |  | — | NOT-LOCATED |
| 1124 | Billy Graham | BILLY_GRAHAM | 2025 | NOT-LOCATED |
| 1127 | Ken |  | — | NOT-LOCATED |
| 1128 | Victoria |  | — | NOT-LOCATED |
| 1129 | Dragon Lee | DRAGON_LEE | 2025 | NOT-LOCATED |
| 1157 | The Rock |  | — | NOT-LOCATED |
| 1158 | Rhea |  | — | NOT-LOCATED |
| 1168 | Pat |  | — | NOT-LOCATED |
| 1180 | Dominik |  | — | NOT-LOCATED |
| 1205 | Bray |  | — | NOT-LOCATED |
| 1206 | Uncle |  | — | NOT-LOCATED |
| 1207 | Scott Steiner | SCOTT_STEINER | 2025 | NOT-LOCATED |
| 1208 | Charlie Dempsey | CHARLIE_DEMPSEY | 2026 | NOT-LOCATED |
| 1209 | Shawn Spears | SHAWN_SPEARS | 2025 | NOT-LOCATED |
| 1210 | Oba Femi | OBA_FEMI | 2026 | NOT-LOCATED |
| 1211 | Lola Vice | LOLA_VICE | 2025,2026 | NOT-LOCATED |
| 1212 | Kelani Jordan | KELANI_JORDAN | 2026 | NOT-LOCATED |
| 1213 | Nick |  | — | NOT-LOCATED |
| 1214 | Ava |  | — | NOT-LOCATED |
| 1215 | Bull |  | — | NOT-LOCATED |
| 1216 | Tatum Paxley | TATUM_PAXLEY | 2025 | NOT-LOCATED |
| 1217 | Kiana James | KIANA_JAMES | 2026 | NOT-LOCATED |
| 1218 | Lash Legend | LASH_LEGEND | 2026 | NOT-LOCATED |
| 1219 | Jacob Fatu | JACOB_FATU | 2025 | NOT-LOCATED |
| 1220 | Tama Tonga | TAMA_TONGA | 2025 | NOT-LOCATED |
| 1221 | Tonga Loa | TONGA_LOA | 2025 | NOT-LOCATED |
| 1229 | Giulia | GIULIA | 2026 | NOT-LOCATED |
| 1230 | Hank |  | — | NOT-LOCATED |
| 1231 | Izzy Dame | IZZY_DAME | 2026 | NOT-LOCATED |
| 1233 | Jaida Parker | JAIDA_PARKER | 2026 | NOT-LOCATED |
| 1234 | Lexis King | LEXIS_KING | 2025 | NOT-LOCATED |
| 1235 | Jevon Evans | JEVON_EVANS | 2025 | NOT-LOCATED |
| 1236 | Yoshiki Inamura | YOSHIKI_INAMURA | 2026 | NOT-LOCATED |
| 1242 | Myles Borne | MYLES_BORNE | 2026 | NOT-LOCATED |
| 1245 | Tank |  | — | NOT-LOCATED |
| 1248 | Alundra |  | — | NOT-LOCATED |
| 1249 | Diamond |  | — | NOT-LOCATED |
| 1250 | Male |  | — | NOT-LOCATED |
| 1251 | Female |  | — | NOT-LOCATED |
| 1254 | Red |  | — | NOT-LOCATED |
| 1255 | The Lock |  | — | NOT-LOCATED |
| 1256 | The Captain |  | — | NOT-LOCATED |
| 1257 | Dark Horse |  | — | NOT-LOCATED |
| 1258 | Tre |  | — | NOT-LOCATED |
| 1260 | LJ |  | — | NOT-LOCATED |
| 1270 | Disco |  | — | NOT-LOCATED |
| 1271 | Cindy |  | — | NOT-LOCATED |
| 1272 | Clarity |  | — | NOT-LOCATED |
| 1273 | Kelly |  | — | NOT-LOCATED |
| 1274 | Robin |  | — | NOT-LOCATED |
| 1275 | Sarah |  | — | NOT-LOCATED |
| 1276 | Marisolle |  | — | NOT-LOCATED |
| 1277 | Bailey |  | — | NOT-LOCATED |
| 1278 | Misery |  | — | NOT-LOCATED |
| 1279 | Hail |  | — | NOT-LOCATED |
| 1280 | Hula |  | — | NOT-LOCATED |
| 1281 | Ace |  | — | NOT-LOCATED |
| 1282 | Flex |  | — | NOT-LOCATED |
| 1283 | Abra |  | — | NOT-LOCATED |
| 1284 | Max |  | — | NOT-LOCATED |
| 1285 | Dr. |  | — | NOT-LOCATED |
| 1286 | Nick |  | — | NOT-LOCATED |
| 1287 | Flip |  | — | NOT-LOCATED |
| 1288 | Willy |  | — | NOT-LOCATED |
| 1289 | Ollie |  | — | NOT-LOCATED |
| 1290 | Ethan Page | ETHAN_PAGE | 2025 | NOT-LOCATED |
| 1291 | Afa | AFA | 2025 | NOT-LOCATED |
| 1292 | Sika | SIKA | 2025 | NOT-LOCATED |
| 1294 | Hunter |  | — | NOT-LOCATED |
| 1296 | Tama |  | — | NOT-LOCATED |
| 1297 | Haku |  | — | NOT-LOCATED |
| 1300 | Rosey |  | — | NOT-LOCATED |
| 1301 | Jamal |  | — | NOT-LOCATED |
| 1302 | Mr. Fuji |  | — | NOT-LOCATED |
| 1303 | Rocky Maivia | ROCKY_MAIVIA | 2025 | NOT-LOCATED |
| 1321 | Dexter |  | — | NOT-LOCATED |
| 1322 | Joe |  | — | NOT-LOCATED |
| 1323 | Nikki |  | — | NOT-LOCATED |
| 1328 | Dlo Brown | DLO_BROWN | 2025 | NOT-LOCATED |
| 1329 | Stephanie Vaquer | STEPHANIE_VAQUER | 2026 | NOT-LOCATED |
| 1332 | Mark Henry | MARK_HENRY | 2025 | NOT-LOCATED |
| 1338 | Rob |  | — | NOT-LOCATED |
| 1340 | Jey |  | — | NOT-LOCATED |
| 1342 | Alex |  | — | NOT-LOCATED |
| 1343 | Chris |  | — | NOT-LOCATED |
| 1347 | Abyss |  | — | NOT-LOCATED |
| 1349 | New Jack |  | — | NOT-LOCATED |
| 1350 | Jordynne Grace | JORDYNNE_GRACE | 2025 | NOT-LOCATED |
| 1351 | Penta | PENTA | 2025 | NOT-LOCATED |
| 1352 | Jesse |  | — | NOT-LOCATED |
| 1353 | Paul |  | — | NOT-LOCATED |
| 1354 | Tito |  | — | NOT-LOCATED |
| 1355 | Junkyard Dog |  | — | NOT-LOCATED |
| 1356 | Sid |  | — | NOT-LOCATED |
| 1365 | Alexa |  | — | NOT-LOCATED |
| 1366 | Jade |  | — | NOT-LOCATED |
| 1371 | CM Punk |  | — | NOT-LOCATED |
| 1374 | Drew |  | — | NOT-LOCATED |
| 1379 | Seth |  | — | NOT-LOCATED |
| 1380 | Jacob |  | — | NOT-LOCATED |
| 1393 | El Grande Americano | EL_GRANDE_AMERICANO | 2025 | NOT-LOCATED |
| 1399 | Chyna 97 | CHYNA_97 | 2026 | NOT-LOCATED |
| 1403 | Seth |  | — | NOT-LOCATED |
| 1404 | Seth |  | — | NOT-LOCATED |
| 1405 | Cm Punk 08 | CM_PUNK_08 | 2026 | NOT-LOCATED |
| 1406 | CM Punk |  | — | NOT-LOCATED |
| 1407 | Cm Punk 13 | CM_PUNK_13 | 2026 | NOT-LOCATED |
| 1408 | CM Punk |  | — | NOT-LOCATED |
| 1409 | CM Punk |  | — | NOT-LOCATED |
| 1410 | CM Hart |  | — | NOT-LOCATED |
| 1411 | Randy |  | — | NOT-LOCATED |
| 1412 | Undertaker |  | — | NOT-LOCATED |
| 1413 | The Rock 13 | THE_ROCK_13 | 2026 | NOT-LOCATED |
| 1415 | Randy Orton 14 | RANDY_ORTON_14 | 2026 | NOT-LOCATED |
| 1416 | John |  | — | NOT-LOCATED |
| 1417 | AJ |  | — | NOT-LOCATED |
| 1418 | Kurt |  | — | NOT-LOCATED |
| 1422 | Miz 17 | MIZ_17 | 2026 | NOT-LOCATED |
| 1423 | Brock Lesnar 13 | BROCK_LESNAR_13 | 2026 | NOT-LOCATED |
| 1424 | CM Punk |  | — | NOT-LOCATED |
| 1425 | Talla Tonga | TALLA_TONGA | 2026 | NOT-LOCATED |
| 1427 | Aj Lee | AJ_LEE | 2026 | NOT-LOCATED |
| 1431 | El Grande |  | — | NOT-LOCATED |
| 1450 | Zaria | ZARIA | 2026 | NOT-LOCATED |
| 1451 | Ricky Saints | RICKY_SAINTS | 2026 | NOT-LOCATED |
| 1452 | Karmen |  | — | NOT-LOCATED |
| 1453 | Rey Fenix | REY_FENIX | 2026 | NOT-LOCATED |
| 1454 | Wade Barrett Announcer |  | — | IN-HAND |
| 1455 | Booker T Announcer |  | — | IN-HAND |
| 1456 | Jc Mateo | JC_MATEO | 2026 | NOT-LOCATED |
| 1457 | Tavion Heights | TAVION_HEIGHTS | 2026 | NOT-LOCATED |
| 1459 | CM Punk |  | — | NOT-LOCATED |
| 1460 | Dusty |  | — | NOT-LOCATED |
| 1461 | Jordynne |  | — | NOT-LOCATED |
| 1462 | Ava |  | — | NOT-LOCATED |
| 1463 | Hector |  | — | NOT-LOCATED |
| 1465 | Bobby |  | — | NOT-LOCATED |
| 1466 | Marshall |  | — | NOT-LOCATED |
| 1467 | Odette |  | — | NOT-LOCATED |
| 1468 | Dahlia |  | — | NOT-LOCATED |
| 1469 | Delilah |  | — | NOT-LOCATED |
| 1470 | Dolores |  | — | NOT-LOCATED |
| 1471 | Dolores |  | — | NOT-LOCATED |
| 1472 | R-Truth |  | — | NOT-LOCATED |
| 1473 | Bronze |  | — | NOT-LOCATED |
| 1476 | Marshall |  | — | NOT-LOCATED |
| 1478 | Blake Monroe | BLAKE_MONROE | 2026 | NOT-LOCATED |
| 1479 | Wren Sinclair | WREN_SINCLAIR | 2026 | NOT-LOCATED |
| 1480 | Xavier |  | — | NOT-LOCATED |
| 1481 | CM Punk |  | — | NOT-LOCATED |
| 1482 | Tyler |  | — | NOT-LOCATED |
| 1483 | Sherri |  | — | NOT-LOCATED |
| 1484 | Shawn |  | — | NOT-LOCATED |
| 1485 | William |  | — | NOT-LOCATED |
| 1486 | Stacy |  | — | NOT-LOCATED |
| 1487 | Eric |  | — | NOT-LOCATED |
| 1488 | Bray |  | — | NOT-LOCATED |
| 1489 | Jazmyn |  | — | NOT-LOCATED |
| 1491 | Anonymous GM |  | — | NOT-LOCATED |
| 1492 | Adam |  | — | NOT-LOCATED |
| 1493 | Nick |  | — | NOT-LOCATED |
| 1494 | Triple H |  | — | NOT-LOCATED |
| 1495 | Shawn |  | — | NOT-LOCATED |
| 1496 | Stephanie Mcmahon Helmsley | STEPHANIE_MCMAHON_HELMSLEY | 2026 | NOT-LOCATED |
| 1497 | The Rock |  | — | NOT-LOCATED |
| 1498 | Randy |  | — | NOT-LOCATED |
| 1499 | Roddy Piper 98 | RODDY_PIPER_98 | 2026 | NOT-LOCATED |
| 1500 | Joe Hendry | JOE_HENDRY | 2026 | NOT-LOCATED |
| 1503 | Mr. Iguana |  | — | NOT-LOCATED |
| 1504 | Vikingo |  | — | NOT-LOCATED |
| 1505 | Psycho Clown |  | — | NOT-LOCATED |
| 1506 | Flammer |  | — | NOT-LOCATED |
| 2108 | Shawn Spears Intro | SHAWN_SPEARS_INTRO | 2025 | NOT-LOCATED |
| 2110 | Naomi Intro | NAOMI_INTRO | 2025,2026 | NOT-LOCATED |
| 2123 | Rusev Intro | RUSEV_INTRO | 2026 | NOT-LOCATED |
| 2124 | Zaria Overlay | ZARIA_OVERLAY | 2026 | NOT-LOCATED |
| 2125 | Zaria Intro | ZARIA_INTRO | 2026 | NOT-LOCATED |
| 2127 | Iyo Sky Intro | IYO_SKY_INTRO | 2026 | NOT-LOCATED |
| 2128 | Giulia Intro | GIULIA_INTRO | 2026 | NOT-LOCATED |
| 2129 | Carmelo Hayes Intro | CARMELO_HAYES_INTRO | 2026 | NOT-LOCATED |
| 2134 | Penta Intro | PENTA_INTRO | 2025,2026 | NOT-LOCATED |
| 6012 | Diy | DIY | 2026 | NOT-LOCATED |
| 6039 | Alpha Academy | ALPHA_ACADEMY | 2025 | NOT-LOCATED |
| 6048 | Los Lotharios | LOS_LOTHARIOS | 2025 | NOT-LOCATED |
| 6065 | Lwo | LWO | 2025 | NOT-LOCATED |
| 6071 | Street Profits | STREET_PROFITS | 2026 | NOT-LOCATED |
| 6097 | Fatal Influence | FATAL_INFLUENCE | 2026 | NOT-LOCATED |
| 6107 | Hanktank | HANKTANK | 2026 | NOT-LOCATED |
| 6111 | Legado Del Fantasam | LEGADO_DEL_FANTASAM | 2026 | NOT-LOCATED |
| 10015 | Nwo | NWO | 2025 | NOT-LOCATED |
| 10036 | Dx | DX | 2025 | NOT-LOCATED |
| 10062 | Pretty Deadly | PRETTY_DEADLY | 2025 | NOT-LOCATED |
| 10207 | Wyatt Sicks | WYATT_SICKS | 2025 | NOT-LOCATED |
| 10217 | American Made | AMERICAN_MADE | 2025 | NOT-LOCATED |
| 10226 | Mcmg | MCMG | 2025 | NOT-LOCATED |
| 20122 | Aleister Black Intro1 | ALEISTER_BLACK_INTRO1 | 2025,2026 | NOT-LOCATED |

## Appendix B — persona groups (40)

One person, several charIds (eras / attires / MyFACTION personas as separate slots).

- **cm punk** (10): 312 Cm Punk; 1371 CM Punk; 1405 Cm Punk 08; 1406 CM Punk; 1407 Cm Punk 13; 1408 CM Punk; 1409 CM Punk; 1424 CM Punk; 1459 CM Punk; 1481 CM Punk
- **rock** (5): 100 The Rock; 344 The Rock 01; 1157 The Rock; 1413 The Rock 13; 1497 The Rock
- **nick** (4): 1089 Nick; 1213 Nick; 1286 Nick; 1493 Nick
- **triple h** (3): 102 Triple H; 358 Triple H 99; 1494 Triple H
- **undertaker** (3): 103 Undertaker; 962 Undertaker 98; 1412 Undertaker
- **kane** (3): 107 Kane; 348 Kane 98; 951 Kane 08
- **shawn michaels** (3): 145 Shawn Michaels; 365 Shawn Michaels; 457 Shawn Michaels
- **shawn** (3): 157 Shawn; 1484 Shawn; 1495 Shawn
- **bobby** (3): 249 Bobby; 892 Bobby; 1465 Bobby
- **ava** (3): 792 Ava; 1214 Ava; 1462 Ava
- **red** (3): 885 Red; 903 Red; 1254 Red
- **seth** (3): 1379 Seth; 1403 Seth; 1404 Seth
- **booker t** (2): 108 Booker T; 1455 Booker T Announcer
- **eddie guerrero** (2): 118 Eddie Guerrero; 957 Eddie Guerrero 97
- **john cena** (2): 139 John Cena; 382 John Cena 13
- **randy orton** (2): 161 Randy Orton; 1415 Randy Orton 14
- **miz** (2): 218 The Miz; 1422 Miz 17
- **r truth** (2): 272 R Truth; 1472 R-Truth
- **road dogg** (2): 313 Road Dogg; 456 Road Dogg
- **brock lesnar** (2): 343 Brock Lesnar; 1423 Brock Lesnar 13
- **seth rollins** (2): 369 Seth Rollins; 965 Seth Rollins 15
- **aj lee** (2): 383 Aj Lee 15; 1427 Aj Lee
- **stephanie** (2): 444 Stephanie; 565 Stephanie
- **hector** (2): 447 Hector; 1463 Hector
- **justine** (2): 797 Justine; 798 Justine
- **chyna** (2): 839 Chyna; 1399 Chyna 97
- **sammi** (2): 874 Sammi; 1068 Sammi
- **gunther** (2): 882 Gunther; 911 Gunther
- **eric** (2): 939 Eric; 1487 Eric
- **william** (2): 940 William; 1485 William
- **adam** (2): 944 Adam; 1492 Adam
- **stacy** (2): 974 Stacy; 1486 Stacy
- **scott steiner** (2): 1037 Scott Steiner 93; 1207 Scott Steiner
- **cindy** (2): 1071 Cindy; 1271 Cindy
- **jerry** (2): 1088 Jerry; 1091 Jerry
- **john** (2): 1093 John; 1416 John
- **bray** (2): 1205 Bray; 1488 Bray
- **randy** (2): 1411 Randy; 1498 Randy
- **marshall** (2): 1466 Marshall; 1476 Marshall
- **dolores** (2): 1470 Dolores; 1471 Dolores

## Appendix C — canon 481 Latin-script NOT-STOCK (for the mod hunts)

These are the Latin-script canon names with no 2K26 stock match. (The 391
Japanese-script entries are not listed — they are KoC2/VPW2 names, and the match
needs transliteration first.)

- Akira Maeda — GM short-name match is a different named person: [(707, 'Akira Tozawa')]
- Akira Taue — GM short-name match is a different named person: [(707, 'Akira Tozawa')]
- Atsushi Onita
- Big Show
- Bruiser Brody
- CIMA
- Genichiro Tenryu
- Great Sasuke
- Hayabusa
- Hiroyoshi Tenzan
- Jinsei Shinzaki
- Jun Akiyama
- Jun Izumida
- Kazuo Yamazaki
- Kendo Ka Shin
- Kenta Kobashi
- Masahiro Chono
- Mil Mascaras
- Mitsuharu Misawa
- Raven
- Satoshi Kojima
- Shinjiro Ohtani
- Shinya Hashimoto
- Toshiaki Kawada
- オリジナルＡ (VPW2 slot 114)
- オリジナルＡ (VPW2 slot 98)
- オリジナルＢ (VPW2 slot 115)
- オリジナルＢ (VPW2 slot 99)
- オリジナルＣ (VPW2 slot 100)
- オリジナルＣ (VPW2 slot 116)
- オリジナルＤ (VPW2 slot 101)
- オリジナルＤ (VPW2 slot 117)
- オリジナルＥ (VPW2 slot 102)
- オリジナルＥ (VPW2 slot 118)
- オリジナルＦ (VPW2 slot 103)
- オリジナルＦ (VPW2 slot 119)
- オリジナルＧ (VPW2 slot 104)
- オリジナルＧ (VPW2 slot 120)
- オリジナルＨ (VPW2 slot 105)
- オリジナルＨ (VPW2 slot 121)
- オリジナルＩ (VPW2 slot 106)
- オリジナルＩ (VPW2 slot 122)
- オリジナルＪ (VPW2 slot 107)
- オリジナルＪ (VPW2 slot 123)
- オリジナルＫ (VPW2 slot 108)
- オリジナルＫ (VPW2 slot 124)
- オリジナルＬ (VPW2 slot 109)
- オリジナルＬ (VPW2 slot 125)
- オリジナルＭ (VPW2 slot 110)
- オリジナルＭ (VPW2 slot 126)
- オリジナルＮ (VPW2 slot 111)
- オリジナルＮ (VPW2 slot 127)
- オリジナルＯ (VPW2 slot 112)
- オリジナルＯ (VPW2 slot 128)
- オリジナルＰ (VPW2 slot 113)
- オリジナルＰ (VPW2 slot 129)
- クリントン・Ｌ・ジョンソン (KoC2)
- ダディ・ファング・Ｊｒ (VPW2 slot 12)
- チャップス丸藤 正道１ (KoC2)
- チャップス丸藤 正道２ (KoC2)
- ドクターＪｒ． (VPW2 slot 52)
- ハリー・テキサンＪｒ． (KoC2)
- マスカラ・イーグルＪｒ． (KoC2)
- マスク・ド・パンサー�V (KoC2)
- マスク・ド・パンサー�W (KoC2)
- ワルサーＫＹＯＴＯ (KoC2)
- 富豪２夢路 (KoC2)
- 山笠Ｚ”信介 (KoC2)
- 橋本 真也ハチマキ１ (KoC2)
- 橋本 真也ハチマキ２ (KoC2)
- 獣神サンダー・ライガーＶｅｒ２ (KoC2)
- 魔界１号 (KoC2)
- 魔界２号 (KoC2)
- 魔界４号 (KoC2)
- 魔界５号 (KoC2)
- ＡＫＩＲＡ (KoC2) — GM name match is a different named person: [(707, 'Akira Tozawa')]
- Ｃ・Ｗ・アンダーソン (KoC2)
- Ｇ・Ｏ＝ブライト (KoC2)
- ＩＳＡＭＩ (KoC2)
- ＩＺＵ (KoC2)
- ＫＥＮＴＡ (KoC2)
- Ｌｏｗｋｉ (KoC2)
- ＭＩＣＨＩたかもく (VPW2 slot 70)
- Ｍｒ．芦屋 (KoC2)
- Ｓ・ドルフィン (KoC2)
- Ｓ・Ｓ・マシン (KoC2)
- ＳＨＯＧＵＮ (KoC2)
- ＷＡＫＡゆきぐに (KoC2)
- ＺＹＭＡ (KoC2)
