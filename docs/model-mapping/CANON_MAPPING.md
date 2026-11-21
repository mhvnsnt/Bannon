# JOEMASHUPS 2K26 Mods — Canon Mapping

23 free public mods from Pro Wrestling Mods, wired into Bannon.
Workdir: `~/workspace/joemashups-wireup/`. Conversion: all 31 GLBs converted
(30 wrestler attires + Cena towel prop), 0 failures. Re-converted 2026-11-20
with the UV fix (raw V, no flip) — see RENDER_FIX_REPORT.md.

## The mapping (all 23)

| # | Mod | Wrestler | Canon character | Status |
|---|-----|----------|-----------------|--------|
| 1 | PAC '26 | PAC | **The Bastard** | APPROVED by Mars 2026-11-20 |
| 2 | Adrian Neville NXT | PAC (retro) | **The Bastard** (extra attire) | APPROVED (same character) |
| 3 | TEST | Test | **The Exam** | Book character (verified) |
| 4 | Randy Orton Retro (SES_HEAD) | Randy Orton | **Drake Vane** (DEFAULT) | Book character (verified) |
| 4b | Randy Orton Rated RKO | Randy Orton | **Drake Vane** (later attire) | Book character (verified) |
| 5 | Edge Rated RKO | Edge | **Razor** | Book character (verified) |
| 6 | Big E NXT | Big E | **Goliath** | APPROVED by Mars 2026-11-20 ~17:37 — condition satisfied (book re-check found no book character based on Big E) |
| 7 | El Grande Americano | El Grande Americano | **El Dorado** | PROPOSAL — needs Mars's word |
| 8 | Kelly Kelly | Kelly Kelly | **Blondie** | PROPOSAL — needs Mars's word |
| 9 | Bron Breakker Backlash | Bron Breakker | **Breaker** | PROPOSAL — needs Mars's word |
| 10 | Torrie Wilson | Torrie Wilson | **Dawn** | PROPOSAL — needs Mars's word |
| 11 | Nic Nemeth '26 | Nic Nemeth (Dolph Ziggler) | **Showoff** | PROPOSAL — needs Mars's word |
| 12 | Roman Reigns (Enjoy the Show) | Roman Reigns | **High Chief** | PROPOSAL — needs Mars's word |
| 13 | CM Punk (Enjoy the Show) | CM Punk | **The Saint** (DEFAULT) | Book character (verified) |
| 14 | Kendal Grey | Kendal Grey | **Grey** | PROPOSAL — needs Mars's word |
| 15 | Austin Theory Vision | Austin Theory | **The Algorithm** (shared archetype with Logan Paul) | Book character (Book 6 line 535: "Logan Paul / Austin Theory Archetype") — FLAGGED for Mars: one character, two real-person models |
| 16 | Logan Paul Vision | Logan Paul | **The Algorithm** | Book character (verified) |
| 17 | John Cena SNME | John Cena | **The Marine** | Book character (verified) |
| 18 | Roman Reigns WM42 | Roman Reigns | **High Chief** (later attire) | PROPOSAL — needs Mars's word |
| 19 | CM Punk WM42 | CM Punk | **The Saint** (later attire) | Book character (verified) |
| 20 | Rusev WM42 | Rusev | **Bulgar** | PROPOSAL — needs Mars's word |
| 21 | IshowSpeed WM42 | IShowSpeed | **Speed** | PROPOSAL — needs Mars's word |
| 22 | Finn Balor '26 | Finn Bálor | **Finn Mac** | Book character — Mars's ruling 2026-11-20 ~17:37 (spelling: Finn Mac, NO K). NOT in the roster manifest — manifest entry owed (see below) |
| 23 | Randy Orton WM42 | Randy Orton | **Drake Vane** (later attire) | Book character (verified) |

## Book characters (8) — verified, not invented

All eight verified in the roster manifest
(`bannon-2k-wireup/orig/unreal/Source/BannonCore/Private/BannonFullRosterManifest.cpp`)
and/or in the Off the Top Rope books. The 481 canon list
(`bannon-verify-and-complete/CANON_NAMES_SUGGESTIONS.md`) contains NONE of the
23 — it is mostly Japanese/AKI rosters.

- **Randy Orton → Drake Vane.** Manifest line 109: "The Legend Killer / Randy
  Orton Archetype", faction "Revolution". Book 6 Pt 2 line 414: "Drake Vane
  (Randy Orton Archetype)". 54 Drake Vane mentions across Book 5 Pt 2 + Book 6
  Pt 2.
- **John Cena → The Marine.** Manifest line 96: in-fiction real name "John
  Ford", "John Cena Archetype", "Hollywood".
- **Logan Paul + Austin Theory → The Algorithm.** Manifest line 110: "Logan
  Paul Archetype", "Mainland". Book 6 line 535: `"The Algorithm" (Logan Paul
  / Austin Theory Archetype)` — the book says the character is based on BOTH
  men. So the Austin Theory mod wires to The Algorithm too, as an additional
  model for the same character. FLAGGED for Mars: one canon character with
  two real-person models (Logan Paul Vision + Austin Theory Vision) — he
  decides whether that stands or Theory gets separate treatment. The
  "Theory" name proposal is WITHDRAWN per the book-first rule.
- **CM Punk → The Saint.** Manifest line 73: "CM Punk Archetype", "The
  Shooters".
- **Edge → Razor.** Manifest line 84: "Edge Archetype", "The Coven".
- **Test → The Exam.** Manifest line 75: "Test Archetype", "The Shooters".
- **Finn Bálor → Finn Mac.** Mars's ruling 2026-11-20 ~17:37: Finn Mac IS the
  Finn Bálor character. Spelling: **Finn Mac, NO K** (Mars: "look at the
  book... It's Finn Mac, it doesn't have a K on the end"). Book-verified:
  Book 4, Police Faction "Chaplain", nightstick "like a cross", full name
  Finn "The Priest" Mac, finisher The Confession (twisting brainbuster),
  Canon 00: Irish/JPCW asset, LP 7/Exp 11, Psychological Manipulator,
  spiritual rhetoric. Book 4 Pt 2 line 862: "Finn Mac struck Canuck across
  the face with his nightstick"; line 1587: "Maime grabbed Finn Mac (The
  Priest)". The "Balor" name proposal is WITHDRAWN — wrong, the book
  character already existed. **MANIFEST GAP: Finn Mac is NOT in the roster
  manifest at all. The manifest needs a Finn Mac entry when this mapping
  lands** (use the book details above). Do not let him fall through the
  cracks because the audit doc was the only place he lived.

All manifest entries are 0,0,0 (numbers not computed in the manifest) except
where the books state numbers (Finn Mac: LP 7/Exp 11, from the book).

## Book re-check of all 12 proposals (2026-11-20 ~17:44–17:50)

Mars's process correction: match pulled wrestlers to book/canon characters
FIRST by archetype; ONLY ones with no match get new character names. Every
one of the 12 was re-checked against the manifest's archetype lines AND all
seven Off the Top Rope books (name greps + context reads, not just a
collision grep). Results:

| Wrestler | Book match? | Outcome |
|----------|-------------|---------|
| Big E | NO — the one "Big E" book hit (Book 5 Pt 2 line 4971) is "big enough", a false positive | **Goliath APPROVED** — Mars's condition satisfied |
| Chad Gable / El Grande Americano | NO — 0 hits for Gable/Americano | El Dorado stands as proposal |
| Kelly Kelly | NO — 0 hits | Blondie stands as proposal |
| Bron Breakker | NO — 0 hits for Breakker/Rechsteiner. Aaron Reiner IS Scott Steiner (chainmail headpiece, "33 and a 1/3" promo, Frankensteiner, "genetic freak" — Book 5 Pt 2 lines 2156–2157, 2208), a DIFFERENT Steiner from Bron (Rick Steiner's son). No book character is based on Bron. | Breaker stands as proposal |
| Torrie Wilson | NO — 0 hits | Dawn stands as proposal |
| Nic Nemeth / Dolph Ziggler | NO — 0 hits for Nemeth/Ziggler/Dolph | Showoff stands as proposal |
| Roman Reigns | NO — 0 hits for Roman Reigns/Anoaʻi | High Chief stands as proposal |
| Kendal Grey | NO — 0 hits for Kendal/Prussin | Grey stands as proposal |
| Austin Theory | **YES — The Algorithm** (Book 6 line 535: "Logan Paul / Austin Theory Archetype") | "Theory" WITHDRAWN; Theory → The Algorithm |
| Rusev | NO — 0 hits for Rusev/Barnyashev | Bulgar stands as proposal |
| IShowSpeed | NO — 0 hits for IShowSpeed/Darren Watkins | Speed stands as proposal |
| Finn Bálor | **YES — Finn Mac** (Mars's ruling + Book 4) | "Balor" WITHDRAWN; Bálor → Finn Mac |

So: 9 proposals stand (El Dorado, Blondie, Breaker, Dawn, Showoff, High
Chief, Grey, Bulgar, Speed), 1 approved (Goliath), 2 withdrawn for book
characters (Theory, Balor). Do not ask Mars about any names until the
pictures are fixed AND this re-check is in front of him.

## Default-attire rule (Mars, 2026-11-20 ~14:33)

For wrestlers where Mars has a book character, the OLDEST/retro version is
the default; newer versions become later attires.

- **Orton:** Retro (2004–06 Legend Killer era, SES_HEAD 2K15 port) is the
  default — the true retro Orton LANDED 2026-11-20 (see "Retro Orton"
  below). Rated RKO (2006–07), WM42, the Legend Killer Tour tee and the
  red polo are later attires.
- **Edge (Razor):** 2000s Edge is the default — Mars ~17:38: get Edge 2000
  and Edge 2001 or 2002 (The Brood era, Edge & Christian teaming era) as
  Razor's DEFAULT attire; Rated RKO Edge demotes to 2nd or 3rd attire.
  Browser hunt running; when the files land, convert + render through the
  fixed pipeline, verified vs source. Until then Rated RKO is the only
  Edge in hand (placeholder default, NOT the final default).
- **CM Punk:** the standard JOEMASHUPS version (2026 look) is the default;
  WM42 is a later attire.
- **Cena, Logan Paul, Test:** one version each — default by default.
- **The Algorithm:** Logan Paul Vision is the default model; Austin Theory
  Vision is an additional model for the same character (book: shared
  archetype — see above; Mars to confirm).
- **New-canon characters:** newest-first stands (PAC '26 default, Neville NXT
  as a later attire; Roman '26 default, WM42 later).

PROCEDURAL-LAST RULE (Mars, 2026-11-20 ~17:40, standing architecture,
game-wide): for every wrestler who does NOT have a real model yet, the
procedural Three.js model goes to the VERY LAST attire slot (legacy); they
need an actual high-grade model as the FIRST attire, the default. Default
attire is always a real model; procedural is always last, never the default,
never what the player sees first. PROCEDURAL CLARIFICATION (Mars ~18:07):
the procedural model is NOT deleted when a real model arrives — it moves to
the VERY BACK as the legacy model, kept in the roster data as the last
attire slot. Applies to every roster entry wired from this mapping: no entry
defaults to procedural.

## PAC — "The Bastard" (APPROVED)

Mars's call, 2026-11-20 ~14:37. PAC's canon name is **The Bastard**.

### DISAMBIGUATION — READ THIS BEFORE USING THE NAME

There are TWO things called "The Bastard" in Mars's world and they are NOT
the same thing:

1. **PAC "The Bastard"** — the WRESTLER character in Bannon. Real name
   Benjamin Satterley. This is the character these mods wire in.
2. **"The Bastard" (the SHOW)** — Mars's show, based on **Bannon the
   character** (who is also in the game as himself).

The wrestler and the show share a name and nothing else. Do not merge them,
do not use the show's details for the wrestler, and do not use the wrestler's
details for the show. In code and docs, the wrestler is `pac` / "The Bastard"
(the wrestler); the show is "The Bastard" (the show, based on Bannon).

### PAC — numerology + astrology (method: numbered_roster.md, birth data: Wikipedia)

- Born: **Benjamin Satterley, August 22, 1986**, Newcastle upon Tyne, England.
- **Life Path 9, Expression 4, Soul Urge 8.** Sun sign **Leo**. Chinese:
  **Fire Tiger** (1986).
- FLAGS: ProFightDB lists August 21, not 22 — Wikipedia rules per the
  program's method, but the split is recorded. Wikipedia also lists him as
  1986–2026 (died September 27, 2026 — consistent with the Neckbreaker
  tribute note). The death does not change the numbers; handle with care.

## New-canon characters (9) — NAME PROPOSALS, numerology + astrology done

Every name below is a PROPOSAL for Mars to approve. None is canon until he
says so. (Was 12: Goliath approved ~17:37; Theory + Balor withdrawn after
the book re-check — see above.) Numerology computed by script
(`numerology.py`, per numbered_roster.md: LP = reduce month/day/year
separately, add, reduce, masters 11/22/33 kept; Exp = Pythagorean 1–9 chart,
per-part reduce then add then reduce; SU = vowels only, sum, reduce).
Hand-verified for PAC + IShowSpeed. Birth data from Wikipedia (the program's
stated source). No birth time is public for any of them, so Sun sign only —
no Moon/rising.

| Proposal | Real person | Born | LP | Exp | SU | Sun | Chinese |
|----------|-------------|------|----|-----|----|-----|---------|
| **Goliath** | Big E (Ettore Ewen) | Mar 1, 1986, Tampa, FL | 1 | 4 | 8 | Pisces | Fire Tiger |
| **El Dorado** | El Grande Americano (Charles Edward Betts) | Mar 8, 1986, Minneapolis, MN | 8 | 7 | 8 | Pisces | Fire Tiger |
| **Blondie** | Kelly Kelly (Barbara Jean Blank) | Jan 15, 1987, Jacksonville, FL | 5 | 5 | 1 | Capricorn | Fire Rabbit |
| **Breaker** | Bron Breakker (Bronson Rechsteiner) | Oct 24, 1997, Woodstock, GA | 6 | 5 | 9 | Scorpio | Fire Ox |
| **Dawn** | Torrie Wilson (Torrie Anne Wilson) | Jul 24, 1975, Boise, ID | 8 | 4 | 5 | Leo | Wood Rabbit |
| **Showoff** | Nic Nemeth (Nicholas Theodore Nemeth) | Jul 27, 1980, Cleveland, OH | 7 | 2 | 3 | Leo | Metal Monkey |
| **High Chief** | Roman Reigns (Leati Joseph Anoaʻi) | May 25, 1985, Pensacola, FL | 8 | 7 | 7 | Gemini | Wood Ox |
| **Grey** | Kendal Grey (Peyton Prussin) | Jun 15, 2001, Las Vegas, NV | 6 | 4 | 5 | Gemini | Metal Snake |
| **Bulgar** | Rusev (Miroslav Petrov Barnyashev) | Dec 25, 1985, Plovdiv, Bulgaria | 6 | 5 | 7 | Capricorn | Wood Ox |
| **Speed** | IShowSpeed (Darren Jason Watkins Jr.) | Jan 21, 2005, Cincinnati, OH | 11 | 9 | 5 | Aquarius | Wood Rooster |

(Goliath's row is kept here for the numbers; the name is APPROVED, not a
proposal. Withdrawn rows kept as a record: Austin Theory — Aug 2, 1997,
LP 9/Exp 4/SU 5, Leo, Fire Ox — superseded by The Algorithm, the book
character; Finn Bálor — Jul 25, 1981, LP 6/Exp 3/SU 2, Leo, Metal Rooster —
superseded by Finn Mac, the book character, LP 7/Exp 11 per the book.)

Notes on the numbers:
- PAC shares LP 9 with Perk Spangled.
- Roman + El Grande share LP 8, Exp 7.
- Bron + Kendal + Rusev are all LP 6.
- IShowSpeed's LP 11 is a master number (kept, not reduced).
- Roman's surname uses ANOAI for numerology (the ʻokina is stripped).
- IShowSpeed's "Jr." suffix is not counted as a name part.
- (Austin Theory's LP 9 and Finn Bálor's LP 6 were in this list before the
  book re-check withdrew both proposals; both are superseded by their book
  characters — The Algorithm and Finn Mac, LP 7/Exp 11 per the book.)

### Flags on the birth data

- **El Grande Americano:** a masked gimmick played by Chad Gable (Charles
  Edward Betts). The numbers above use the PERFORMER's birth data. Whether a
  masked gimmick uses the performer's data or the gimmick's is Mars's call.
- **Rusev:** ProFightDB omits the middle name Petrov; Wikipedia's full name
  (Miroslav Petrov Barnyashev) is used per the method.
- **IShowSpeed:** a 6:20pm birth time is claimed by Astro-Databank from a
  non-public birth certificate — unverified, so Sun sign only. If Mars wants
  Moon/rising, the time needs verifying first.
- **Finn Bálor:** Simple Wikipedia wrongly says March 25; English Wikipedia +
  ProFightDB + Gerweck all say July 25. July 25 used. (Proposal withdrawn —
  Finn Bálor is Finn Mac, a book character; the numbers are superseded by
  the book's LP 7/Exp 11. Kept here as a record only.)
- **Kelly Kelly / Torrie Wilson / Kendal Grey:** the method is the same for
  women as for men (real birth name, real birth date).

### Collision analysis (vs canon list + manifest + books)

Every proposal was grepped against the 481 canon list, the roster manifest,
and the book text files. Raw word hits in book PROSE (e.g. "speed", "breaker",
"future", "theory", "grey", "dawn" as ordinary words) are not collisions.
Results:

- **Goliath** — CLEAR. The one canon-list hit is the word "goliath" in a Why
  line ("the biggest man in the Junks stable; a goliath"), not a name.
- **El Dorado** — CLEAR. Book hits are "El Toro de Oro" (the Golden Bull), a
  different name.
- **Blondie** — CLEAR everywhere (0 hits).
- **Breaker** — CLEAR. Book hits are the common word "breaker"
  (jawbreaker, heartbreaker, tiebreaker); no character named Breaker.
- **Dawn** — CLEAR. The canon hit explains 暁 means "dawn/daybreak" for a
  different entry's name; "Dawn" itself is not a suggested name.
- **Showoff** — CLEAR everywhere (0 hits).
- **High Chief** — CLEAR everywhere (0 hits).
- **Grey** — CLEAR. The canon hit is a Why line about "Muta Grey Hood", a
  KoC2 wrestler variant, not a canon name.
- **Bulgar** — CLEAR everywhere (0 hits).
- **Speed** — CLEAR. The canon hit is a Why line ("pure speed"); "Speed"
  itself is not a suggested name.

Withdrawn proposals (book characters found — do not use):
- **Theory** — WITHDRAWN: Austin Theory is half of The Algorithm's book
  archetype (Book 6 line 535).
- **Balor** — WITHDRAWN: Finn Bálor is Finn Mac, a book character (Mars's
  ruling 2026-11-20 ~17:37).

Names REJECTED by the collision check (do not use):
- **Behemoth** (Big E alternate) — REJECTED: line 543 of the canon list has
  "**Suggested canon name:** Behemoth" for another wrestler.
- **Brute** (Rusev alternate) — REJECTED: "Brute Force" is a suggested canon
  name (line 1180); too close to confuse.
- **Starr** (Kelly Kelly alternate) — REJECTED: the manifest has "The Starry
  Knight" (Vincent, Van Gogh archetype, line 67); too close.
- **Showman** (Nemeth alternate) — REJECTED: a Showman exists in the
  manifest.

Mars's naming taste (from his 2026-11-19 correction): "The + one word" is
REJECTED as the default pattern — one-word names themselves are fine
(Nevermore, Colossus, Mammoth, Nobody are keepers). No superhero-sounding, no
plain real-sounding names. His own picks override the pattern (The Hammer,
The Bastard). All 12 proposals above are one-word names (or "High Chief",
a title, not a "The + word" pattern).

## Retro Orton (SES_HEAD 2K15 port) — RESOLVED 2026-11-20

The true retro Orton is now in hand: `RANDY_ORTON_RETRO_2K15_PORTS_By_SES_HEAD.rar`
(80,098,000 B, SHA-256 75ea62de…), a WWE 2K24 mod by SES_HEAD on slot 312
(CM Punk's slot), three attires, each a full BaseModel + Attire pair in 2K24
`.mdl` format (not 2K26 `.mcd` — the converter now reads both; see
`tools/mcd2glb/mcd.py`). The modder's own in-game screenshots confirm all
three looks:

- **Retro Randy 1 (DEFAULT — Drake Vane's main attire):** young Orton, SHORT
  dark hair, bare chest, black tribal trunks with a white tribal design,
  tribal tattoo on his LEFT arm, white wrist tape, black kneepads, black
  laced boots. The 2004–06 Legend Killer look. (NOTE: the brief said
  "long-haired" — the screenshots show SHORT hair, which is correct for
  2004–06 Orton; the long hair came later.)
- **Retro Randy 2:** black "RANDY ORTON LEGEND KILLER TOUR" t-shirt, black
  pants, black shoes.
- **Retro Randy 3:** red polo shirt, black pants, black belt.

JOEMASHUPS's own Evolution-era Orton (2K25 EVOLUTION PACK) is DEAD — Joe
deleted the files from Google Drive. No 2K26 retro Orton exists on PWM from
anyone — the SES_HEAD 2K24 port is the best available, and it is the one
wired in. Wiring: `randy_orton` default_attire = `retro`; slots ring1=Retro,
entrance1=Rated RKO, ring2=WM42, entrance2=Retro Tee; Retro Polo is
library-only (5 attires, 4 slots). Game label per attire: retro attires are
"WWE 2K24 (SES_HEAD mod)", Rated RKO/WM42 are "WWE 2K26 (JOEMASHUPS mod)".

## Resolved names — not in this batch, recorded here so nothing contradicts them

- **VAIN ABEL ELIAS = Kane. CAIN ELIAS = Undertaker.** Brothers in Mars's
  book (shared surname Elias — the Cain and Abel parallel). Mars's ruling
  2026-11-20 ~17:46: "Vain abel Elias and Cain Elias, brothers in my book,
  Kane and undertaker respectively." Book-verified: "Cain Elias" 270+ hits
  across Books 2–6 + cast doc; "Vain Abel Elias" 6 hits in Book 6 Pt 2;
  ZERO hits for "Vane Abel Elias", "Kane Abel", "Kane Elias", or standalone
  "Vane Abel" — those were voice-to-text mangling. Spelling: **"Vain" not
  "Vane", "Cain" not "Kane"** — use these everywhere, in this doc and in
  the wiring. There is no separate "Kane Elias" character and no standalone
  "Vane Abel" character.
- **CRUX = Christian.** Mars ~18:03: "Cruz" (Book 6, 21×) was a typo.
  Manifest says Crux. Use Crux everywhere.
- **Aaron Reiner IS Scott Steiner** (Mars ~18:05, resolving the round-2
  conflict). Confirms the re-check finding above: Reiner is Scott, NOT
  Bron Breakker — Bron is a different Steiner (Rick's son), so the Breaker
  proposal stands. Round-2 proposal #242 Hercules Arebin WITHDRAWN.
- **Gorgon IS Viscera / Big Daddy V** (Mars ~18:05). Mars wants THREE era
  models: Mabel, Viscera, Big Daddy V. Round-2 proposal #160 Gigantes
  WITHDRAWN.
- **Sam Kennedy IS Shane McMahon, Vince's son** (Mars ~18:05). Mars wants a
  YOUNG model + an OLDER model. Round-2 proposal #153 Kaz Hayashi
  WITHDRAWN.
- **FILLER RULE (Mars ~18:05, STANDING):** "If anybody got treated as
  filler that is not filler, we fix that." A full filler audit is running
  (canon hunt phase 2). This lane's re-check already caught two: Austin
  Theory and Finn Bálor were both treated as new-canon proposals when they
  already had book characters — both fixed above (Theory → The Algorithm,
  Bálor → Finn Mac).

## What is NOT in this batch (flags for Mars)

- ~~**True '05 Randy Orton**~~ — RESOLVED: the SES_HEAD retro Orton above is
  the 2004–06 Legend Killer look and is now Drake Vane's default.
- **Pink/grey Neville trunk variant** — NOT in the Neville .rar. Only one
  attire (957_Default_Attire) is present: grey/yellow Union Jack trunks,
  which MATCH Mars's spec (verified from the trunk texture — yellow/gold
  panel with a clear Union Jack on a grey base, white trim). Long hair +
  little goatee (soul patch + chin tuft), NOT a chin strap — also verified
  from the head texture. The pink/grey variant needs a separate pull.
- **Neville texture check files:** `texture-check/neville_trunks.png`,
  `texture-check/neville_head.png` (flat texture sheets — reference only,
  NEVER shown to Mars on their own per his rule).

## JBOY batch (2K20) — Gangrel → Grave

Converted 2026-11-21 by the JBOY lane (see `JBOY_PROGRESS.md` +
`docs/JBOY_CONVERSION.md`). Gangrel's mod is 2K20-era (ch70602.pac,
dated 2021-10-06), NOT 2K26 — it uses the JBOY (YOBJ) format, a
different converter from the .mcd pipeline above.

| # | Mod | Wrestler | Canon character | Status |
|---|-----|----------|-----------------|--------|
| J1 | Gangrel by JOEMASHUPS (2K20) | Gangrel | **Grave** (DEFAULT) | Book character (canon hunt phase 1 #1, Mars's named priority) |
| J1b | Gangrel gear/entrance outfit (same .pac, 5610) | Gangrel | **Grave** (2nd attire — street clothes) | Same character, same source |

- **Grave → Gangrel** (canon hunt phase 1 #1). Grave is Mars's book
  character based on Gangrel; the JOEMASHUPS 2K20 Gangrel is the
  highest-quality Gangrel mod in hand (2K19 mod, the only Gangrel
  character mod on PWM besides the 2K23 XXX PACK one, which needs a
  healthy browser to fetch). No 2K24/2K25/2K26 Gangrel character mod
  exists on PWM (site-wide search 2026-11-20).
- **Default attire** (`gangrel_default.glb`): the full merged model —
  main body (17 sub-objects, 421 joints, 476 facial morph targets)
  + hair (2 sub-objects, 170 Hair_b* joints) = 19 meshes, 591 joints.
  Black trunks, long hair, goatee, vampire eye makeup — verified by
  render against the source textures.
- **2nd attire** (`gangrel_gear_full.glb`): the same complete model +
  the 5610 gear meshes (white shirt with red blood splatter, blue
  pants, black boots) = 24 meshes, 591 joints. The 5610 model on its
  own is headless (outfit only) — it is NOT wired as a standalone
  attire; the merged gear-full is the selectable 2nd attire.
- **Known gaps (stated, not hidden):** the mouth interior (sub15)
  uses a flat dark-red color — its texture (cmm_mouth) is a shared
  2K game texture, not in the mod's .pac. Normals (_n) + metal/rough
  (_mr) maps are not wired in v1 (base color only, matching the .mcd
  lane's v1 scope). The mod's Gangrel has light-brown/blonde hair in
  its textures — the render follows the source, not the real
  Gangrel's darker hair.
