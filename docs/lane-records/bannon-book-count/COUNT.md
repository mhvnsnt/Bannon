# Book Character Count — Off the Top Rope (Books 1–7)

**Date:** 2026-11-21 ~22:00 EST (re-verified at head `d19aa157` ~22:25 EST — see note)
**Snapshot:** `muse/web-upgrade` head `39a4ac4`, re-verified unchanged at `d19aa157` after the ~22:15 merge wave (CHAR_MODEL_DEFAULTS byte-identical: 104 entries / 102 unique keys, 0 added, 0 lost; roster.json, roster_movesets.json, alias table, and model_sources.json untouched by the wave — the wave carried port PRs, packs, the ring kit, wave-3b docs, and arenas, no character models)
**Question (Mars, 2026-11-21 ~19:39):** how many characters are there from ALL his Off the Top Rope books, and how many haven't been assigned a model yet (still procedural 3JS only)?

## The answer in one paragraph

**There are 168 characters in the books.** 99 of them are in the game as characters (they have a roster or moveset slot). Of those 99, **33 have a real model live** and 6 more have one sitting in an open pull request — so **61 are still procedural-only** (the full list is below). Another **69 book characters aren't in the game at all yet** — but 20 of those already have a model in hand (12 live, 7 in open PRs, 1 sitting unwired in the repo), so only **49 have no model anywhere**. Counting everybody with a real model live or in a PR: **58 of 168**. Counting everybody who still needs a model found or built: **110 of 168** (61 procedural + 49 not-in-game).

## Headline numbers

| | Count |
|---|---:|
| **Total book characters** | **168** |
| In the game as a character (roster or moveset key) | 99 |
| — with a real model LIVE | 33 |
| — with a real model in an open PR | 6 |
| — **still procedural-only** | **61** |
| Not in the game as a character yet | 69 |
| — model already live, just needs a roster entry + alias | 13* |
| — model in an open PR | 7 |
| — **no model anywhere** | **49** |
| **Total with a real model live or in a PR** | **58** |
| **Total still needing a model found or built** | **110** |

\* 13 = 12 with a live model under a model key/alias + Ronye, whose model is live but who has no roster or moveset entry yet. (Ronye is counted in the 33 LIVE persons above, so he is not double-counted in the 58.)

## Where the 168 comes from

The total is a deduped union of three sources, with every name verified against the actual book texts (word-boundary greps across all 7 books) and the author's own canon files:

| Source | Count |
|---|---:|
| Mars's roster manifest (`BannonFullRosterManifest.cpp` 83 + `BannonExtendedRoster.cpp` 28 − 2 duplicates) | 109 |
| Minus The Velocity (the books use it only as Machine Tiger's epithet, never as a separate person — see Flags) | −1 |
| Plus characters in the texts / canon files who are NOT in the manifest | +60 |
| **Total** | **168** |

The 60 beyond the manifest:
- **Book 2 (3):** Silver Blade, Kaito Yamamura, Commentator Marks.
- **Book 5 Archive Class (26):** the Chapter 23 roll call (Crimson Mask, King Midas, Golem, Banshee, Iron Clad, Neon Ninja, Drifter, Sledge, Professor, Jackal, Hyde, Scythe) + the Chapter 36 purge roster (Avalanche, Gridlock, Pyro, Voltage, Aviator, Vortex, Blitz, Patriot, Kraken, Widowmaker) + The Luchador (singular), Red Dragon, The Silent Guard, The Sumo. (The Luchador Twins are already in the manifest; The Saint and Titan appear in the Archive matches too but are counted once each.)
- **Books 1–3 master roster, not in the manifest (16):** Atlas Vance, Cassian Thorne, Zenith, Finn Mac, Cold Frost, Grixf, Captain Unity, Heath ("The London Broker"), Akon "The Warrior", Raja "The Ascendant", Silas "The System", "Big Dawg" Titus, The Guardian, The Great White North, Yorkshire Grit, Tightrope.
- **Books 5–6, not in the manifest (9):** The Aerialist, Titan (Crevice), The Hitman, Bill Dozer, Hawk (Secretary of Defense), Maroon, The Animal, Jack Crippler, Papa Bones.
- **Book 3, not in the manifest (1):** Viper.
- **Book 7 (4):** Onyx, Kenji Kaneshiro, Nikolai Petrenko, Curtis Bowe.
- **Canon-file-only (1):** Senator "Vanilla" Mitts (0 text hits — counted per the canon file, flagged).

First-appearance breakdown: Book 1: 19, Book 2: 18, Book 3: 16, Book 4: 19, Book 5: 72, Book 6: 15, Book 7: 3, manifest-only (no on-page appearance): 4, canon-file-only: 2. Total 168.

### What the 416 bios are (and aren't)

The verify-and-complete program's "416/416 bios" does **NOT** count book characters. Those bios cover the **481 canon game wrestlers** (VPW2/KoC2 people) minus the ones matched to book characters: Section A 111 + Section B 137 + Section C 168 = 416. The 481 canon list is game wrestlers, not book characters — kept separate throughout this count, per the task. The 481 are all confirmed by Mars (2026-11-21 ~19:19); that confirmation clears the hunt's D1/D2 FIND-first routes but does not change this count.

### What "has a real model" means here

A book character counts as having a real model when picking their game character loads a real GLB: either their own key has an entry in `CHAR_MODEL_DEFAULTS` (102 keys at head `39a4ac4`), or their key has an alias row pointing at a model key that does (23 rows in `src/modules/canon_model_alias.js`). This is the same test the model-count lane used, re-derived fresh at the current head. Model files sitting in the repo but not wired to the character do **not** count — that distinction is the whole story of the 4 wiring-fix cases below.

## The 61 procedural-only book characters (in the game, no model)

These 61 have a roster or moveset slot in the game but still show the procedural 3JS body:

| # | Character | First book | Game key(s) |
|---|---|---|---|
| 1 | Chief Red Cloud | B1 | RED_CLOUD, CHIEF_RED_CLOUD (two keys, same person) |
| 2 | The Lion of Punjab | B1 | LION_OF_PUNJAB |
| 3 | Lady Rhiannon | B3 | LADY_RHIANNON |
| 4 | Agent Canuck | B3 | AGENT_CANUCK |
| 5 | The Celtic Fury | B3 | CELTIC_FURY |
| 6 | Ronald Slump | B5 | RONALD_SLUMP |
| 7 | Ass-Man Billy | B5 | ASS_MAN_BILLY |
| 8 | X-Kid | B6 | X_KID |
| 9 | Krusha P | B4 | KRUSHA_P |
| 10 | The Vandal | B3 | THE_VANDAL |
| 11 | Hikaru Arashi | B2 | HIKARU_ARASHI |
| 12 | Kenji Saito | B2 | KENJI_SAITO |
| 13 | Ryuji Tatsu (The Dragon) | B2 | RYUJI_TATSU |
| 14 | The Finance Demon | B2 | FINANCE_DEMON |
| 15 | The Shaolin Shadow | B3 | SHAOLIN_SHADOW |
| 16 | The Ghost of Lahore | B3 | GHOST_OF_LAHORE |
| 17 | Astrid | B3 | ASTRID |
| 18 | Machine Tiger | B1 | MACHINE_TIGER |
| 19 | Mokk Gnarly | B5 | MOKK_GNARLY — **model live, needs 1 alias row (see Wiring Fix)** |
| 20 | Crux (Cruz) | B2 | CRUX |
| 21 | Rey Fuego | B2 | REY_FUEGO |
| 22 | Sombra Negra | B3 | SOMBRA_NEGRA — **model live, needs 1 alias row (see Wiring Fix)** |
| 23 | John Ford (The Marine) | B5 | JOHN_FORD — **model live, needs 1 alias row (see Wiring Fix)** |
| 24 | Marchell Friday (Chainlink / Chainmail) | B1 | CHAINMAIL |
| 25 | Mr. Zero Point | B2 | MR_ZERO_POINT |
| 26 | Iron Tusk | B4 | IRON_TUSK |
| 27 | Spike | B2 | SPIKE |
| 28 | Hammer | B5 | HAMMER |
| 29 | Dice | B5 | DICE |
| 30 | Chip | B5 | CHIP |
| 31 | Slick Willy | B5 | SLICK_WILLY |
| 32 | Air Jordan | B5 | AIR_JORDAN |
| 33 | Tank | B5 | TANK_SHACKLE |
| 34 | Kid Glide | B4 | KID_GLIDE |
| 35 | The Repetition | B4 | THE_REPETITION |
| 36 | The Thinker | B4 | THE_THINKER |
| 37 | The Cubist | B4 | THE_CUBIST |
| 38 | General Vance | B5 | GENERAL_VANCE |
| 39 | Club God | B6 | CLUB_GOD |
| 40 | Pretty Flacko | B6 | PRETTY_FLACKO |
| 41 | The Bad Gal | B6 | THE_BAD_GAL |
| 42 | Slime | manifest | SLIME (manifest-only, no on-page appearance) |
| 43 | Prince | manifest | PRINCE (manifest-only, no on-page appearance) |
| 44 | The Matador | B6 | THE_MATADOR — **model live, needs 1 alias row (see Wiring Fix)** |
| 45 | The Phoenix | B6 | THE_PHOENIX |
| 46 | Luchador Twin A | B5 | LUCHADOR_RELAMPAGO |
| 47 | Luchador Twin B | B5 | LUCHADOR_TRUENO |
| 48 | Hardcore Harry | canon-file | HARDCORE_HARRY (canon-file-only, 0 text hits) |
| 49 | Auditor Prime | manifest | AUDITOR_PRIME (manifest-only) |
| 50 | Auditor Second | manifest | AUDITOR_SECOND (manifest-only) |
| 51 | Cassian Thorne | B3 | CASSIAN_THORNE |
| 52 | Zenith | B1 | ZENITH |
| 53 | Heath (The London Broker) | B3 | HEATH_BROKER |
| 54 | Akon "The Warrior" | B3 | AKON_WARRIOR |
| 55 | Raja "The Ascendant" | B3 | RAJA_ASCENDANT |
| 56 | Tightrope (Jayda Neeley) | B1 | TIGHTROPE |
| 57 | Cold Frost | B1 | COLD_FROST |
| 58 | Grixf | B1 | GRIXF |
| 59 | Captain Unity | B3 | CAPTAIN_UNITY |
| 60 | The Great White North | B1 | GREAT_WHITE_NORTH |
| 61 | Yorkshire Grit | B3 | YORKSHIRE_GRIT |

Of these 61, **4 need only wiring, not a model** (their models are already live — see Wiring Fix). The other **57 need a model found or built** — the hunt-72 lane already covers most of them (30 of the 72 have a verified FIND path).

Note on persona keys: Marquis, Tyneshia, and Iida each have one procedural key (MARQUIS, SOLARIS_JUSTICE, KARMA, MASATO_IIDA) but the *person* has a real model under another key (BANNON/MAIME, QUEEN_TYNESHIA, RONIN), so they are counted LIVE as persons, not in this list. If Mars wants every key covered, those 4 keys are procedural too.

## The 33 with a real model live (in the game)

Marquis Whitacre (BANNON/MAIME), Tyneshia Hall (QUEEN_TYNESHIA), Stick-Up, Finxsse, Jager, Edwin Kennedy, Stan Combs, Cody Callahan, Donny Jr. (via Ric Flair), Triple X, Hall Nighter, Ronye, Vato (via Scott Hall), Big Cash (via Kevin Nash), Aaron Reiner (via Scott Steiner), Toxin (via Sting), Judas Messiah (via Chris Jericho), Cain Elias, Vain Abel, Iida (RONIN), Kiko Tanaka, Pablo, The Saint (via CM Punk), Grave, El Toro de Oro, The Boulder (via The Rock), Drake Vane (via Randy Orton), Golem, Titan, Viper, Atlas Vance, Finn Mac (via Finn Bálor), Onyx.

## The 6 with a model in an open PR (in the game)

Melissa Kennedy (#262), The Dogg (#262), Jett Gnarly (#262), Luna Gnarly (#262), Locomotive (#269), Kray-Z (#276).

## The 19 not in the game yet whose model is already in hand

These 19 have no roster or moveset slot yet, but their model is already live or in an open PR — they need a roster entry (and an alias row where noted), not a model hunt:

| Character | Model status |
|---|---|
| Sam Kennedy | SHANE_MCMAHON live (canon_name "Sam Kennedy") — needs roster entry + alias row |
| The Animal | ROAD_WARRIOR_ANIMAL live (canon_name "The Animal") — needs roster entry + alias row |
| The Exam | TEST live via alias — needs roster entry only |
| Gunner | KARL_ANDERSON live via alias — needs roster entry only |
| The Phenom | AJ_STYLES live via alias — needs roster entry only |
| Razor | EDGE live via alias — needs roster entry only |
| Jack Slade | CACTUS_JACK live via alias — needs roster entry only |
| The Algorithm | LOGAN_PAUL live via alias — needs roster entry only |
| The Aerialist | RICOCHET live via alias — needs roster entry only |
| Big Dawg Titus | TITUS_ONEIL live via alias — needs roster entry only |
| Papa Bones | BOOGEYMAN live via alias — needs roster entry only |
| Trap Shinobi | Tekken Yoshimitsu model in the repo (PR #219) but unwired — roster entry owed |
| Big LG | Model in PR #251 |
| Gorgon | Model in PR #251 |
| Hawk (Secretary of Defense) | Model in PR #251 |
| Maroon | Model in PR #251 |
| Jack Crippler | Model in PR #251 |
| The Hitman | Model in PR #265 |
| Bill Dozer | Model in PR #265 |

## The 49 not in the game and with no model anywhere

Mars, Saturn, Lil Bill, Jean, Vincent, Salvador, Magdalena, Vincent Jean, El Jefe, The Sacrifice, Agent Smith, La Flame, Lucious, Tiffany Star, Devon Trust, Silver Blade, Kaito Yamamura, Commentator Marks, The Crimson Mask, King Midas, The Banshee, Iron Clad, Neon Ninja, The Drifter, Sledge, The Professor, Jackal, Hyde, Scythe, Avalanche, Gridlock, Pyro, Voltage, The Aviator, Vortex, Blitz, The Patriot, The Kraken, The Widowmaker, The Luchador, Red Dragon, The Silent Guard, The Sumo, Silas "The System", The Guardian, Kenji Kaneshiro, Nikolai Petrenko, Curtis Bowe, Senator "Vanilla" Mitts.

25 of these 49 are Archive Class one-scene characters from Book 5 (mostly killed in the Crash purge) — they may not all need models; that's Mars's call.

## Wiring fix revealed by the count (flagged, no PR opened)

The #259 merge (wave 3b) landed 8 model keys but **did not update the alias table**, so three canon characters whose models are live still show procedural:

```
MOKK_GNARLY   -> MATT_HARDY        (canon_name "Mokk Gnarly" in model_sources)
SOMBRA_NEGRA  -> DAMIAN_PRIEST     (canon_name "Sombra Negra")
THE_MATADOR   -> PENTAGON_JR       (canon_name "The Matador")
```

A fourth row is owed for a different reason — the alias exists under the wrong key:

```
JOHN_FORD     -> JOHN_CENA         (the alias table has THE_MARINE -> JOHN_CENA,
                                    but the game key is JOHN_FORD, not THE_MARINE)
```

All four rows go in `src/modules/canon_model_alias.js` (CANON_MODEL_ALIAS, currently 23 rows). Landing them moves 4 people off the procedural list with zero new models. Two more rows will be needed when Sam Kennedy and The Animal get roster entries (SAM_KENNEDY -> SHANE_MCMAHON, THE_ANIMAL -> ROAD_WARRIOR_ANIMAL). Ronye also needs a roster.json entry + a moveset set (his model is live but he has no roster or moveset key). No PR was opened from this lane — the merge coordinator owns the queue and the splits lane (#290) is working in the same area; the exact fix is recorded here for the coordinator.

## Cross-check against the model count

The model-count lane (snapshot 2026-11-21 ~17:35, head 87b5a42a) found 72 procedural-only game keys out of a 151-key union. This count reconciles exactly:

- 59 of those 72 keys belong to book characters on the procedural list above.
- The other 13 are: 8 game-only keys (Cierra, Nexus Prime, MDickie Legend, Vince M, Brisk CJ, Blue P6, Razor Gnarly, Training Dummy — no model needed), 4 persona keys of persons who ARE live (Karma, Marquis, Solaris Justice, Masato Iida), and The Velocity (game-only key, not a book person).
- The 3 book-procedural keys NOT in the 72 are Mokk Gnarly, Sombra Negra, The Matador — they were "in PR #259" at 17:35; #259 has since merged, but the missing alias rows mean they are still procedural as canon characters. That is the wiring fix above.
- Live defaults grew 93 → 102 since 17:35, exactly the 9 keys from the #239 (Ronye) + #259 merges, verified key-by-key at head 39a4ac4. No live key was lost.

## Flags and ambiguities (Mars's call)

1. **The Velocity — NOT counted (possible +1).** The books use "The Velocity" only as Machine Tiger's epithet (17 hits, all Book 4). The manifest lists a separate Futurist Gallery character and the game has a separate THE_VELOCITY key. If Mars says it's a separate person, the total is 169.
2. **The Showstopper — merged with Hall Nighter (possible +1).** The manifest says Hall Nighter IS "The Showstopper," and most text uses it as his title ("I'M THE SHOWSTOPPER!"). Two Book 6 passages describe a "Parody Faction Leader (Shawn M/Triple H hybrid)" called The Showstopper, which reads like a separate character. If separate, 169.
3. **Beast Mortos — merged with El Toro de Oro (possible +1).** The books name Mortos twice as part of El Toro's dual (Batista/Beast Mortos). Same open ruling as the canon audit's question 6.
4. **The Guardian — counted, flagged.** Book 1's text gives him a full arc as Marquis's original tag partner, and the canon file lists him as his own backstory figure — but the same file notes he is "likely overlapping/conflated with Cody Callahan in some passages." Book 6 reuses the name for the Rumble mystery entrant and for the medallion-guardian role. If he's Cody, the total is 167.
5. **Warhol / Rodin — NOT counted separately.** The Repetition (Warhol-form) and The Thinker (Rodin-form) are counted; the names Warhol/Rodin appear 3 times each in Book 4 as the archetype names. Same open ruling as the canon audit's question 5.
6. **Terry Funk — NOT counted.** He appears 4 times as an archetype reference ("Terry Funk / Foley type"), never as a book character. The book character is Mangle (Cactus Jack / Terry Funk type).
7. **The Bastard — NOT counted.** The single Book 3 hit is Finxsse calling someone "the bastard" ("The bastard shot Tye first") — an insult, not a character. The game's THE_BASTARD alias (→ PAC) is game-side only.
8. **Manifest/canon-only persons — counted, flagged (6):** Slime, Prince, Auditor Prime, Auditor Second (manifest only, no on-page appearance); Hardcore Harry (in the manifest + canon file, 0 text hits); Senator "Vanilla" Mitts (canon file only, 0 text hits). If Mars strikes all six, the total is 162.
9. **Spelling questions (open):** Chainlink (Book 1) vs Chainmail (Books 4–5) — same person, and the real name conflicts (Book 1 says Duwann, the manifest says Marchell Friday); Cruz (Books 2+6) vs Crux (Book 5b) — same person, variant spelling; Mars's spelling rule says Crux, not Cruz.
10. **"The Dad" (Book 6 outline) — NOT counted.** A one-line outline note for a medallion guardian based on John Cena's dad. Outline-only, not on-page. Possible +1 if Mars wants him.
11. **The Future / The Brains / Money — NOT counted.** One gag lineup line in Book 5 (Slump Jr. introducing a team). No other evidence.
12. **Vincent Jean — counted as 1, flagged.** The fused creature of Jean + Vincent (manifest lists it as its own entry).
13. **The 481 canon names are confirmed (Mars, 2026-11-21 ~19:19)** — HUNT.md caveat 3 is stale, the D1/D2 FIND-first routes are cleared, and Zenith + Hammer are unblocked (all 5 remaining blocked were unblocked ~20:10). This does not change the book count, but it clears the hunt routes for the procedural list.

## Method and sources

- Book texts: all 7 books in `~/workspace/bannon-wave3d/` (Book 1 ×1 canonical, Book 2, Book 3, Book 4 ×2 parts, Book 5 ×2 parts, Book 6 ×2 parts, Book 7), ~2.5 MB total. Every name in the table was verified by word-boundary grep; ambiguous hits were read in context (notably The Guardian, The Showstopper, The Animal, The Bastard, The Velocity, Slime, Prince, the Auditors).
- Canon files: `canon/00_cast_and_world.md` (41-person Books 1–3 master roster + Guardian), `canon/01–06` per-book files, `canon/godwithin/numbered_roster.md` + `noncanon_roster.md` (game-only confirmations), `free_agents_roster.txt`.
- Manifest: `BannonFullRosterManifest.cpp` (83) + `BannonExtendedRoster.cpp` (28) in `~/workspace/bannon-verify-and-complete/lanes/bookchar-numbers/` — 109 unique after removing the 2 Slump duplicates.
- Bios: `bios/D4A/D4B/D4C_BIOS.md` — verified to cover the 481 canon game wrestlers minus book matches (416), not book characters.
- Game data (all re-fetched at head 39a4ac4, 2026-11-21 ~22:00 EST): `src/data/roster.json` (59), `assets/moves/roster_movesets.json` (127 sets), `BANNON_v150.src.html` CHAR_MODEL_DEFAULTS (102 unique keys, JAGER + MAIME duplicated), `src/modules/canon_model_alias.js` (23 rows), `src/data/model_sources.json` (86 characters), open PRs vs `muse/web-upgrade` (21 open; character-model PRs #251, #262, #265, #269, #276 all still open; #239 + #259 merged).
- Cross-check: `~/workspace/bannon-model-count/COUNT.md` + `HUNT.md` + `count_final.json` (93 live + 25 in PRs = 118, 72 procedural-only, union 151 at 17:35) — reconciled exactly, see above.
- Machine-readable table: `game/book_persons.json` (168 entries with first book, game keys, status, notes). Assembly script: `assemble.py` (re-runnable against fresh fetches).

## Full table (168 persons)


| # | Character | First book | Game key(s) | Status | Note |
|---|---|---|---|---|---|
| 1 | Marquis Whitacre | B1 | BANNON, MARQUIS, MAIME, SOLARIS_JUSTICE | LIVE (real model) | Bannon/Maime/Solaris = one man; BANNON+MAIME live, MARQUIS+SOLARIS_JUSTICE procedural |
| 2 | Tyneshia Hall | B1 | QUEEN_TYNESHIA, KARMA | LIVE (real model) | Karma = Tyneshia; QUEEN_TYNESHIA live, KARMA procedural |
| 3 | Andre Curtis (Stick-Up) | B1 | STICK_UP | LIVE (real model) |  |
| 4 | Narvin Jackson (Finxsse) | B1 | FINXSSE | LIVE (real model) |  |
| 5 | Jaleel Friday (Trap Shinobi) | B4 | — | NOT IN GAME (model in hand) | model in repo (Tekken T3 Yoshimitsu mod, PR #219) but unwired — roster entry owed |
| 6 | Fred Rico Hunter (Jager) | B4 | JAGER | LIVE (real model) |  |
| 7 | Chief Red Cloud | B1 | RED_CLOUD, CHIEF_RED_CLOUD | PROCEDURAL-ONLY | two keys, same person, both procedural |
| 8 | The Lion of Punjab | B1 | LION_OF_PUNJAB | PROCEDURAL-ONLY |  |
| 9 | Lady Rhiannon | B3 | LADY_RHIANNON | PROCEDURAL-ONLY |  |
| 10 | Agent Canuck | B3 | AGENT_CANUCK | PROCEDURAL-ONLY |  |
| 11 | The Celtic Fury | B3 | CELTIC_FURY | PROCEDURAL-ONLY |  |
| 12 | Edwin John Kennedy | B1 | EDWIN_KENNEDY | LIVE (real model) |  |
| 13 | Stan Combs | B2 | STAN_COMBS | LIVE (real model) |  |
| 14 | Cody Callahan | B2 | CODY_CALLAHAN | LIVE (real model) | also Corduroy Kid / Cannon Cody |
| 15 | Ronald Slump | B5 | RONALD_SLUMP | PROCEDURAL-ONLY |  |
| 16 | Donald Slump Jr. (Donny Jr.) | B5 | RONALD_SLUMP_JR | LIVE (real model) | key is RONALD_SLUMP_JR; DONNY_JR exists nowhere |
| 17 | Sam Kennedy | B5 | — | NOT IN GAME (model in hand) | model live as SHANE_MCMAHON (canon_name Sam Kennedy); no game key, no alias row |
| 18 | Melissa Kennedy | B5 | MELISSA_KENNEDY | IN OPEN PR | model in PR #262; #268 morph blend also open |
| 19 | Lars Van Horn (Triple X) | B5 | TRIPLE_XXX | LIVE (real model) |  |
| 20 | Hall Nighter | B5 | HALL_NIGHTER | LIVE (real model) | = The Showstopper per manifest + most text; 2 B6 passages read like a separate hybrid — flagged |
| 21 | The Dogg | B5 | THE_DOGG | IN OPEN PR | model in PR #262 |
| 22 | Ass-Man Billy | B5 | ASS_MAN_BILLY | PROCEDURAL-ONLY |  |
| 23 | X-Kid | B6 | X_KID | PROCEDURAL-ONLY |  |
| 24 | Kray-Z | B4 | KRAY_Z | IN OPEN PR | model in PR #276 |
| 25 | Ronye | B4 | RONYE | LIVE (real model) |  |
| 26 | Krusha P | B4 | KRUSHA_P | PROCEDURAL-ONLY |  |
| 27 | Mars (The War) | B4 | — | NOT IN GAME (no model) | Dynasty enforcer; no game key, no model |
| 28 | Saturn (The Timekeeper) | B4 | — | NOT IN GAME (no model) | Dynasty enforcer; no game key, no model |
| 29 | The Vandal | B3 | THE_VANDAL | PROCEDURAL-ONLY |  |
| 30 | Vato | B5 | VATO | LIVE (real model) | via alias SCOTT_HALL |
| 31 | Big Cash | B5 | BIG_CASH | LIVE (real model) | via alias KEVIN_NASH |
| 32 | Aaron Reiner | B5 | AARON_REINER | LIVE (real model) | via alias SCOTT_STEINER |
| 33 | Toxin | B5 | TOXIN | LIVE (real model) | via alias STING |
| 34 | Judas Messiah | B5 | JUDAS_MESSIAH | LIVE (real model) | via alias CHRIS_JERICHO |
| 35 | Lil Bill | B5 | — | NOT IN GAME (no model) | no game key, no model |
| 36 | Cain Elias | B1 | CAIN_ELIAS | LIVE (real model) | = The Phantom (resurrected form) |
| 37 | Vain Abel Elias | B5 | VAIN_ABEL | LIVE (real model) |  |
| 38 | Masato Iida (Ronin) | B2 | RONIN, MASATO_IIDA | LIVE (real model) | RONIN live; MASATO_IIDA key procedural |
| 39 | Hikaru Arashi | B2 | HIKARU_ARASHI | PROCEDURAL-ONLY |  |
| 40 | Kenji Saito | B2 | KENJI_SAITO | PROCEDURAL-ONLY | distinct from Kenji Kaneshiro (B7) |
| 41 | Kiko Tanaka | B2 | KIKO_TANAKA | LIVE (real model) |  |
| 42 | Ryuji Tatsu (The Dragon) | B2 | RYUJI_TATSU | PROCEDURAL-ONLY |  |
| 43 | The Finance Demon | B2 | FINANCE_DEMON | PROCEDURAL-ONLY |  |
| 44 | The Shaolin Shadow | B3 | SHAOLIN_SHADOW | PROCEDURAL-ONLY |  |
| 45 | The Ghost of Lahore | B3 | GHOST_OF_LAHORE | PROCEDURAL-ONLY |  |
| 46 | Astrid | B3 | ASTRID | PROCEDURAL-ONLY |  |
| 47 | Machine Tiger | B1 | MACHINE_TIGER | PROCEDURAL-ONLY | real name Nolan Starks; 'The Velocity' is his epithet, not a separate person |
| 48 | Pablo | B4 | PABLO | LIVE (real model) | = The Minotaur = The Abstract = The Golden Bull |
| 49 | Jean (The Radiant Child) | B4 | — | NOT IN GAME (no model) | no game key, no model |
| 50 | Vincent (The Starry Knight) | B4 | — | NOT IN GAME (no model) | no game key, no model |
| 51 | Salvador (The Surrealist) | B4 | — | NOT IN GAME (no model) | Dalí archetype; no game key, no model |
| 52 | Magdalena (La Destructora / Kali) | B4 | — | NOT IN GAME (no model) | Frida archetype; no game key, no model |
| 53 | Vincent Jean | B4 | — | NOT IN GAME (no model) | fused creature of Jean + Vincent; counted as 1, flagged |
| 54 | The Saint | B5 | THE_SAINT | LIVE (real model) | via alias CM_PUNK |
| 55 | Locomotive | B5 | LOCOMOTIVE | IN OPEN PR | model in PR #269 |
| 56 | The Exam | B5 | — | NOT IN GAME (model in hand) | model live as TEST via alias; no game key; dies in Book 5b |
| 57 | Big LG | B5 | — | NOT IN GAME (model in hand) | model in PR #251 (Gallows); no game key yet |
| 58 | Gunner | B5 | — | NOT IN GAME (model in hand) | model live as KARL_ANDERSON via alias; no game key |
| 59 | The Phenom | B5 | — | NOT IN GAME (model in hand) | model live as AJ_STYLES via alias; no game key |
| 60 | Grave | B1 | GRAVE | LIVE (real model) |  |
| 61 | Jett Gnarly | B5 | JETT_GNARLY | IN OPEN PR | model in PR #262 |
| 62 | Mokk Gnarly | B5 | MOKK_GNARLY | PROCEDURAL-ONLY | model MATT_HARDY LIVE since #259 merge but NO alias row — procedural until 1 alias row lands (WIRING FIX) |
| 63 | Razor | B5 | — | NOT IN GAME (model in hand) | model live as EDGE via alias; no game key (RAZOR_GNARLY is a different, game-only key) |
| 64 | Crux (Cruz) | B2 | CRUX | PROCEDURAL-ONLY | 'Cruz' in B2+B6, 'Crux' in B5b — same person, variant spelling |
| 65 | Luna Gnarly | B5 | LUNA_GNARLY | IN OPEN PR | model in PR #262 |
| 66 | Rey Fuego | B2 | REY_FUEGO | PROCEDURAL-ONLY |  |
| 67 | El Toro de Oro | B2 | EL_TORO_DE_ORO | LIVE (real model) | Batista/Beast Mortos dual — Mortos NOT counted separately (flagged, Mars's call) |
| 68 | Sombra Negra | B3 | SOMBRA_NEGRA | PROCEDURAL-ONLY | model DAMIAN_PRIEST LIVE since #259 merge but NO alias row — procedural until 1 alias row lands (WIRING FIX) |
| 69 | El Jefe | B6 | — | NOT IN GAME (no model) | Dario Cueto archetype; no game key, no model |
| 70 | The Sacrifice | B1 | — | NOT IN GAME (no model) | Matanza archetype; no game key, no model |
| 71 | John Ford (The Marine) | B5 | JOHN_FORD | PROCEDURAL-ONLY | alias THE_MARINE -> JOHN_CENA exists but the game key is JOHN_FORD — procedural until a JOHN_FORD row lands (WIRING FIX) |
| 72 | The Boulder | B5 | THE_BOULDER | LIVE (real model) | via alias THE_ROCK |
| 73 | Agent Smith | B5 | — | NOT IN GAME (no model) | Will Smith archetype; no game key, no model |
| 74 | La Flame | B5 | — | NOT IN GAME (no model) | Travis Scott archetype; no game key, no model |
| 75 | Lucious | B5 | — | NOT IN GAME (no model) | Terrence Howard archetype; no game key, no model |
| 76 | Tiffany Star | B5 | — | NOT IN GAME (no model) | no game key, no model |
| 77 | Devon Trust | B5 | — | NOT IN GAME (no model) | Elon Musk archetype; no game key, no model |
| 78 | Marchell Friday (Chainlink / Chainmail) | B1 | CHAINMAIL | PROCEDURAL-ONLY | 'Chainlink' B1, 'Chainmail' B4+ — same person; real-name conflict Duwann vs Marchell Friday, flagged |
| 79 | Mr. Zero Point | B2 | MR_ZERO_POINT | PROCEDURAL-ONLY |  |
| 80 | Gorgon | B5 | — | NOT IN GAME (model in hand) | model in PR #251; no game key yet |
| 81 | Jack Slade | B4 | — | NOT IN GAME (model in hand) | model live as CACTUS_JACK via alias; no game key; Mangle IS Slade in a mask (same person) |
| 82 | Drake Vane | B5 | DRAKE_VANE | LIVE (real model) | via alias RANDY_ORTON |
| 83 | The Algorithm | B2 | — | NOT IN GAME (model in hand) | model live as LOGAN_PAUL via alias; no game key |
| 84 | Iron Tusk | B4 | IRON_TUSK | PROCEDURAL-ONLY |  |
| 85 | Spike | B2 | SPIKE | PROCEDURAL-ONLY |  |
| 86 | Hammer | B5 | HAMMER | PROCEDURAL-ONLY | Bash Brother (Sledge & Hammer) |
| 87 | Dice | B5 | DICE | PROCEDURAL-ONLY | The High Rollers |
| 88 | Chip | B5 | CHIP | PROCEDURAL-ONLY | The High Rollers |
| 89 | Slick Willy | B5 | SLICK_WILLY | PROCEDURAL-ONLY | 2 text hits — minor |
| 90 | Air Jordan | B5 | AIR_JORDAN | PROCEDURAL-ONLY | Shackle III |
| 91 | Tank | B5 | TANK_SHACKLE | PROCEDURAL-ONLY | Shackle IV |
| 92 | Kid Glide | B4 | KID_GLIDE | PROCEDURAL-ONLY |  |
| 93 | The Repetition | B4 | THE_REPETITION | PROCEDURAL-ONLY | Warhol-form Gallery variant |
| 94 | The Thinker | B4 | THE_THINKER | PROCEDURAL-ONLY | Rodin-form Gallery variant |
| 95 | The Cubist | B4 | THE_CUBIST | PROCEDURAL-ONLY |  |
| 96 | General Vance | B5 | GENERAL_VANCE | PROCEDURAL-ONLY |  |
| 97 | Club God | B6 | CLUB_GOD | PROCEDURAL-ONLY | BeatKing archetype |
| 98 | Pretty Flacko | B6 | PRETTY_FLACKO | PROCEDURAL-ONLY | ASAP Rocky archetype |
| 99 | The Bad Gal | B6 | THE_BAD_GAL | PROCEDURAL-ONLY | Rihanna archetype |
| 100 | Slime | manifest | SLIME | PROCEDURAL-ONLY | FLAGGED: manifest-only, no on-page appearance (text hits are the substance) |
| 101 | Prince | manifest | PRINCE | PROCEDURAL-ONLY | FLAGGED: manifest-only, no on-page appearance (text hits are 'Saudi Prince' etc.) |
| 102 | The Matador | B6 | THE_MATADOR | PROCEDURAL-ONLY | model PENTAGON_JR LIVE since #259 merge but NO alias row — procedural until 1 alias row lands (WIRING FIX) |
| 103 | The Phoenix | B6 | THE_PHOENIX | PROCEDURAL-ONLY | Rey Fenix archetype |
| 104 | Luchador Twin A | B5 | LUCHADOR_RELAMPAGO | PROCEDURAL-ONLY | twins unnamed in the books; Relampago/Trueno are game inventions |
| 105 | Luchador Twin B | B5 | LUCHADOR_TRUENO | PROCEDURAL-ONLY | twins unnamed in the books; Relampago/Trueno are game inventions |
| 106 | Hardcore Harry | canon-file | HARDCORE_HARRY | PROCEDURAL-ONLY | FLAGGED: canon-file-only, 0 text hits |
| 107 | Auditor Prime | manifest | AUDITOR_PRIME | PROCEDURAL-ONLY | FLAGGED: manifest-only, 0 word-boundary text hits |
| 108 | Auditor Second | manifest | AUDITOR_SECOND | PROCEDURAL-ONLY | FLAGGED: manifest-only, 0 word-boundary text hits |
| 109 | Silver Blade | B2 | — | NOT IN GAME (no model) | no game key, no model |
| 110 | Kaito Yamamura | B2 | — | NOT IN GAME (no model) | 1 text hit; no game key, no model |
| 111 | Commentator Marks | B2 | — | NOT IN GAME (no model) | no game key, no model |
| 112 | The Crimson Mask | B5 | — | NOT IN GAME (no model) | Archive Class; no game key, no model |
| 113 | King Midas | B5 | — | NOT IN GAME (no model) | Archive Class; no game key, no model |
| 114 | Golem | B5 | GOLEM | LIVE (real model) | Archive Class; model live |
| 115 | The Banshee | B5 | — | NOT IN GAME (no model) | Archive Class; no game key, no model |
| 116 | Iron Clad | B5 | — | NOT IN GAME (no model) | Archive Class; no game key, no model |
| 117 | Neon Ninja | B5 | — | NOT IN GAME (no model) | Archive Class; no game key, no model |
| 118 | The Drifter | B5 | — | NOT IN GAME (no model) | Archive Class; no game key, no model |
| 119 | Sledge | B5 | — | NOT IN GAME (no model) | Archive Class (Sledge & Hammer); no game key, no model |
| 120 | The Professor | B5 | — | NOT IN GAME (no model) | Archive Class; no game key, no model |
| 121 | Jackal | B5 | — | NOT IN GAME (no model) | Archive Class; no game key, no model |
| 122 | Hyde | B5 | — | NOT IN GAME (no model) | Archive Class; no game key, no model |
| 123 | Scythe | B5 | — | NOT IN GAME (no model) | Archive Class; no game key, no model |
| 124 | Avalanche | B5 | — | NOT IN GAME (no model) | Archive Class purge victim; no game key, no model |
| 125 | Gridlock | B5 | — | NOT IN GAME (no model) | Archive Class purge victim; no game key, no model |
| 126 | Pyro | B5 | — | NOT IN GAME (no model) | Archive Class purge victim; no game key, no model |
| 127 | Voltage | B5 | — | NOT IN GAME (no model) | Archive Class purge victim; no game key, no model |
| 128 | The Aviator | B5 | — | NOT IN GAME (no model) | Archive Class purge victim; no game key, no model |
| 129 | Vortex | B5 | — | NOT IN GAME (no model) | Archive Class purge victim; no game key, no model |
| 130 | Blitz | B5 | — | NOT IN GAME (no model) | Archive Class purge victim; no game key, no model |
| 131 | The Patriot | B5 | — | NOT IN GAME (no model) | Archive Class purge victim; no game key, no model |
| 132 | The Kraken | B5 | — | NOT IN GAME (no model) | Archive Class purge victim; no game key, no model |
| 133 | The Widowmaker | B5 | — | NOT IN GAME (no model) | Archive Class purge victim; no game key, no model |
| 134 | The Luchador | B5 | — | NOT IN GAME (no model) | Archive Class (singular, distinct from the Twins); no game key, no model |
| 135 | Red Dragon | B5 | — | NOT IN GAME (no model) | Archive Class; only purge victim who survives; no game key, no model |
| 136 | The Silent Guard | B5 | — | NOT IN GAME (no model) | Archive Class; no game key, no model |
| 137 | The Sumo | B5 | — | NOT IN GAME (no model) | Archive Class (Tenta archetype); no game key, no model |
| 138 | The Aerialist | B6 | — | NOT IN GAME (model in hand) | model live as RICOCHET via alias; no game key; Mars ruled Ospreay IS the Aerialist, Ricochet splits out |
| 139 | Titan (Crevice) | B6 | TITAN | LIVE (real model) | Abyss + Khali split OUT per Mars ~17:25; Titan keeps its own models |
| 140 | Viper | B3 | VIPER | LIVE (real model) |  |
| 141 | Atlas Vance | B2 | ATLAS_VANCE | LIVE (real model) |  |
| 142 | Cassian Thorne | B3 | CASSIAN_THORNE | PROCEDURAL-ONLY |  |
| 143 | Zenith | B1 | ZENITH | PROCEDURAL-ONLY | Misawa book character, canon name Emerald Ace — the name #328 Tenzan CANNOT use |
| 144 | The Hitman | B6 | — | NOT IN GAME (model in hand) | Bret Hart archetype; model in PR #265; no game key yet |
| 145 | Bill Dozer | B6 | — | NOT IN GAME (model in hand) | Goldberg archetype; model in PR #265; no game key yet |
| 146 | Hawk (Secretary of Defense) | B5 | — | NOT IN GAME (model in hand) | Bradshaw archetype (Justin 'Hawk' Bradshaw); model in PR #251; no game key yet |
| 147 | Maroon | B5 | — | NOT IN GAME (model in hand) | Farooq archetype; model in PR #251; no game key yet |
| 148 | Finn Mac | B3 | FINN_MAC | LIVE (real model) | via alias FINN_BALOR; Finn Mac, NO K |
| 149 | The Animal | B6 | — | NOT IN GAME (model in hand) | model live as ROAD_WARRIOR_ANIMAL (canon_name The Animal); no game key |
| 150 | Heath (The London Broker) | B3 | HEATH_BROKER | PROCEDURAL-ONLY |  |
| 151 | Akon 'The Warrior' | B3 | AKON_WARRIOR | PROCEDURAL-ONLY |  |
| 152 | Raja 'The Ascendant' | B3 | RAJA_ASCENDANT | PROCEDURAL-ONLY |  |
| 153 | Silas 'The System' | B1 | — | NOT IN GAME (no model) | 251 text hits; no game key, no model; his finisher is called 'The Algorithm' (the move, not the Logan Paul character) |
| 154 | Big Dawg Titus | B5 | — | NOT IN GAME (model in hand) | model live as TITUS_ONEIL via alias; no game key |
| 155 | The Guardian | B1 | — | NOT IN GAME (no model) | Marquis's original tag partner; canon file notes possible conflation with Cody Callahan — flagged; B6 reuses the name for the Rumble mystery entrant + medallion |
| 156 | Onyx | B6 | ONYX | LIVE (real model) | game-only for Books 1–6, central to Book 7 |
| 157 | Kenji Kaneshiro | B7 | — | NOT IN GAME (no model) | distinct from Kenji Saito; no game key, no model |
| 158 | Nikolai Petrenko | B7 | — | NOT IN GAME (no model) | the giant; no game key, no model |
| 159 | Curtis Bowe | B7 | — | NOT IN GAME (no model) | feral butcher gimmick; no game key, no model |
| 160 | Senator 'Vanilla' Mitts | canon-file | — | NOT IN GAME (no model) | FLAGGED: canon-file-only, 0 text hits |
| 161 | Tightrope (Jayda Neeley) | B1 | TIGHTROPE | PROCEDURAL-ONLY |  |
| 162 | Cold Frost | B1 | COLD_FROST | PROCEDURAL-ONLY |  |
| 163 | Grixf | B1 | GRIXF | PROCEDURAL-ONLY | 342 text hits — major character |
| 164 | Captain Unity | B3 | CAPTAIN_UNITY | PROCEDURAL-ONLY |  |
| 165 | Papa Bones | B6 | — | NOT IN GAME (model in hand) | model live as BOOGEYMAN via alias; no game key |
| 166 | Jack Crippler | B6 | — | NOT IN GAME (model in hand) | Benoit archetype, 'The Ghost', Royal Rumble entrant #10; model in PR #251 (Benoit x20); no game key yet |
| 167 | The Great White North | B1 | GREAT_WHITE_NORTH | PROCEDURAL-ONLY | Canadian/JPCW mercenary, Books 1–3 master roster; 45 text hits |
| 168 | Yorkshire Grit | B3 | YORKSHIRE_GRIT | PROCEDURAL-ONLY | British hardcore independent, Books 1–3 master roster; 42 text hits |
