# Book Character Numbers — 53 Approved Matches

**Lane:** bookchar-numbers · **Date:** 2026-11-19
**Branch:** `muse/bookchar-numbers` (off main @ e3f2d4b0)
**PR:** [#125 — Book character numbers: add numerology + sun signs to 8 matched characters](https://github.com/mhvnsnt/Bannon/pull/125) — OPEN, no merge (Mars reviews first)
**Commit:** 196d427c · **Files changed:** 3 (`canon/02_book2_structural_collapse.md`, `canon/04_book4_core_unlocked.md`, `canon/05a_book5_level99_part1.md`), +5/−4 lines

**Directive (Mars, 2026-11-19 ~17:34, part 3):** for each of the 53 APPROVED book matches, check whether the Off the Top Rope book character already has astrology and numerology. If it doesn't, ADD it from the real source (the real wrestler matched to that character). If it does, leave it alone.

**Outcome: 24 already had numbers (left alone) · 8 got numbers added (PR #125) · 21 pending — no identifiable real counterpart (skipped, nothing invented).**

---

## Step 0 — Method validation: PASSED (all four reproduced)

Method from `canon/godwithin/numbered_roster.md` ("How the numbers were computed (Bannon's method)"):
- **Life Path:** reduce birth month, day, year SEPARATELY to single digits, add, reduce. Master 11/22/33 kept if the final total lands on one.
- **Expression:** Pythagorean 1–9 letter chart (1=A,J,S; 2=B,K,T; 3=C,L,U; 4=D,M,V; 5=E,N,W; 6=F,O,X; 7=G,P,Y; 8=H,Q,Z; 9=I,R). Sum each name part separately, reduce each part, add, reduce.
- **Soul Urge:** vowels (A,E,I,O,U) in the full name only, reduce. Master noted, reduced digit stored.
- **Astrology:** Sun sign from birth date only. Birth times are not public for any of the 8 — recorded as "birth time unknown", no Moon/Rising computed.

Birth data for the four validation cases was re-checked against public sources via web search (Wikipedia):
Kurt Steven Angle (Dec 9, 1968), Steven James Anderson (Dec 18, 1964), Robert Szatkowski (Dec 18, 1970 — middle name NOT Alexander, per RVD himself and Mars's call), Terrance Guido Gerin (Oct 7, 1975).

| Character | Real counterpart | Expected | Reproduced |
|---|---|---|---|
| Perk Spangled | Kurt Steven Angle | (9, 5, 1) | (9, 5, 1) ✓ |
| Stone Core | Steven James Anderson | (5, 7, 1) | (5, 7, 1) ✓ |
| O. Godd Damme | Robert Szatkowski | (2, 7, 9) | (2, 7, 9) ✓ |
| Wildebeest | Terrance Guido Gerin | (3, 22, 7) | (3, 22, 7) ✓ — needs Mars's Guido-11 call (standard method gives Exp 4) |

Script: `bannon_numbers.py` in this lane (run it to re-verify; it re-checks all four on every run).

**C++ GematriaCalculator note:** `src/engine/GematriaCalculator.cpp` uses a SIMPLE ordinal mapping (A=1…Z=26), NOT the Pythagorean 1–9 chart — but it only feeds the physics-resonance multiplier, not LP/Exp/SU. The roster method (Pythagorean chart) is authoritative for the numbers, proven by the four-way validation above. Flagged here so nobody "fixes" the numbers to match the C++ mapping.

---

## Step 1 — Where existing numbers were checked

- `canon/00_cast_and_world.md` (all character entries)
- `canon/01`–`06` book summaries (all)
- `canon/characters/*.txt` (edwin_kennedy, stan_combs, stick_up_jackboy, finxsse_match_notes, free_agents_roster)
- `canon/godwithin/numbered_roster.md`
- Root source files: `Off The Top Rope cast and characters .txt`, `off the top rope book 1 2 and 3 world builder.txt`
- `unreal/Source/BannonCore/Private/BannonFullRosterManifest.cpp` + `BannonExtendedRoster.cpp` (read-only; NOT touched — stores LP/Exp/SU per character)
- `roster.json` (game-engine stats only — no numerology fields; the Titan/Viper entries there carry poise/hp/speed, not numbers)

**Key finding:** six characters carry numbers in the C++ roster manifest even though the cast doc omits them — Tatsu (LP 2/Exp 8), Saito (LP 3/Exp 6), Iida (LP 6/Exp 7), Arashi (LP 5/Exp 2), Chainlink (LP 8), Finance Demon (LP 8/Exp 3). Those count as "already has numbers" and were left alone. Tightrope's LP 9 lives only in the source cast .txt, not the cast doc — also left alone. `0,0,0` in the manifest (Lil Bill, Iron Tusk, Spike, Hammer, Slick Willy, Tank, Luchador Twins, Hardcore Harry) is a placeholder, not numbers.

---

## Step 2 — The 53-row table

Status key: **HAS** = already had astrology/numerology (left alone) · **ADDED** = numbers added in PR #125 · **PENDING** = no identifiable real counterpart, nothing invented, skipped in the PR.

| # | Book character | Matched wrestler (canon #) | Status | Numbers / reason |
|---|---|---|---|---|
| 1 | Chainmail | Atsushi Onita (#3) | HAS | LP 8 — `canon/00_cast_and_world.md` |
| 2 | Grixf | Jinsei Shinzaki (#4) | HAS | LP 9 + full natal chart (Sun Leo, Moon Scorpio, Mercury Virgo, Asc Gemini, Jupiter Sq Saturn) — cast doc + Book 1 |
| 3 | Ryuji "The Dragon" Tatsu | Genichiro Tenryu (#6) | HAS | LP 2/Exp 8 — C++ roster manifest (cast doc omits) |
| 4 | The Silver Blade | Jun Akiyama (#8) | **ADDED** | LP 8, Exp 7, SU 6; Sun in Libra — from Jun Akiyama, b. Oct 9, 1969 (Wikipedia) |
| 5 | The Yorkshire Grit | Bruiser Brody (#10) | HAS | LP 1/Exp 5 — cast doc (Book 3 also calls him "LP4-coded" — conflicting secondary note, left as-is) |
| 6 | Kenji "The Masterpiece" Saito | Kazuo Yamazaki (#16) | HAS | LP 3/Exp 6 — C++ roster manifest (cast doc omits) |
| 7 | Masato "The Silent Samurai" Iida | Akira Maeda (#19) | HAS | LP 6/Exp 7 — C++ roster manifest (cast doc omits) |
| 8 | Machine Tiger | Toshiaki Kawada (#20) | HAS | LP 4 — cast doc + manifest |
| 9 | Rey "La Pluma" Fuego | Hayabusa (#21) | HAS | LP 3/Exp 9 — cast doc + manifest |
| 10 | El Toro de Oro | Mil Mascaras (#22) | HAS | LP 4/Exp 2 — cast doc + manifest |
| 11 | Hikaru "The Storm" Arashi | Shinjiro Ohtani (#24) | HAS | LP 5/Exp 2 — C++ roster manifest (cast doc omits) |
| 12 | The Aviator | CIMA (#25) | **ADDED** | LP 5, Exp 7, SU 4; Sun in Scorpio — from Nobuhiko Oshima, b. Nov 15, 1977 (Wikipedia) |
| 13 | Silas "The System" | Yoshinari Ogawa (#26) | HAS | LP 4/Exp 8; Sun Capricorn, Moon Gemini, Mercury Aquarius — cast doc |
| 14 | Cold Frost | Hiroshi Hase (#27) | HAS | LP 7 + "Libra aesthetic and Virgo technicality" — cast doc + Book 1 |
| 15 | Gridlock | Masahito Kakihara (#30) | **ADDED** | LP 7, Exp 11, SU 2; Sun in Taurus — from Masahito Kakihara, b. Apr 29, 1972 (Wikipedia; kanji 垣原賢人 matches VPW2 slot 9). "Kakihara" sums to 33 in the working (reduced to 6, standard method); Exp 11 kept as final-total master |
| 16 | Avalanche | Giant Kimala (#37) | **ADDED** | LP 5, Exp 5, SU 9; Sun in Pisces — from Benjamin Peacock, b. Feb 19, 1964 (Wikipedia "Giant Kimala" + ProFightDB + smackdownhotel; Peacock wrestled as Giant Kimala in AJPW 1990–2005, the VPW2 era. CORRECTED 2026-11-19 — originally computed from James Harris/Kamala, who used the Kimala spelling only in the 1980s; see PR #125 commit 8cb82613) |
| 17 | "The London Broker" Heath | Johnny Smith (#39) | HAS | LP 8/Exp 4 — cast doc |
| 18 | The Titan | Andy the Gigant (#98) | **ADDED** | LP 8, Exp 9, SU 4; Sun in Taurus — from André René Roussimoff (André the Giant), b. May 19, 1946 (Wikipedia; GameFAQs VPW2 unlock list: "Andy the Gigant (André the Giant)"; accents stripped for the letter chart) |
| 19 | The Kraken | Kappa (#137) | PENDING | No real source — Kappa is a folklore creature, fictional KoC2 entry |
| 20 | Iron Tusk | Iron Blaster (#140) | PENDING | No real source — fictional KoC2 entry (manifest 0,0,0) |
| 21 | The Luchador | Azteca Jr. (#141) | PENDING | No identifiable real counterpart — the real Ángel Azteca Jr. took the name in 2005/06 (after KoC2, 2004) and his real name is not public |
| 22 | Pyro | Wolf Burn (#146) | PENDING | No real source — fictional KoC2 entry |
| 23 | Chief Red Cloud | Eiji Nakota (#147) | HAS | LP 9/Exp 6 — cast doc + manifest |
| 24 | The Patriot | Clinton L. Johnson (#162) | PENDING | No real source — fictional KoC2 entry |
| 25 | Hammer (Bash Brothers) | Golden Hammer (#171) | PENDING | No real source — fictional KoC2 entry (manifest 0,0,0) |
| 26 | The Widowmaker | The Predator (#176) | PENDING | No real source — fictional KoC2 entry |
| 27 | Akon "The Warrior" | Jamal (#184) | HAS | LP 5/Exp 1 — cast doc |
| 28 | Cruz | Dynamic Kid (#196) | PENDING | No real source — fictional KoC2 entry (not Dynamite Kid) |
| 29 | Vortex | Cheetah Carl (#201) | PENDING | No real source — fictional KoC2 entry |
| 30 | Captain Unity | D-Lo Brown (#205) | HAS | LP 1/Exp 2 — cast doc |
| 31 | Voltage | Night Blaster (#211) | PENDING | No real source — fictional KoC2 entry |
| 32 | The Ghost of Lahore | Hashif Khan (#216) | HAS | LP 7/Exp 1 — cast doc + manifest |
| 33 | Unit URSUS | Big Bear Wiley (#228) | PENDING | No real source — fictional KoC2 entry (book character is a robot mech) |
| 34 | The Sumo | Big John Tenta (#230) | **ADDED** | LP 11, Exp 6, SU 1; Sun in Cancer — from John Anthony Tenta, b. June 22, 1963 (Wikipedia; "Jr." suffix excluded from the name computation; LP 11 kept as final-total master) |
| 35 | Blitz | Blitz von Ehrlich (#236) | PENDING | No real source — fictional KoC2 entry |
| 36 | Chainlink | Masa Saito (#255) | HAS | LP 8 — C++ roster manifest + "Libra core" astrology in Book 1 (cast doc omits) |
| 37 | The Luchador Twins | Mascara Eagle (#256) | PENDING | No identifiable real counterpart — Fire Pro's "Mascara Eagle = Dos Caras" is a different game, and Dos Caras's real name is not public (manifest 0,0,0) |
| 38 | The Luchador Twins | Mascara Eagle Jr. (#257) | PENDING | Same as #256 |
| 39 | Shackle IV "Tank" | Muscle Monster (#261) | PENDING | No real source — fictional KoC2 entry (manifest 0,0,0) |
| 40 | Unit TIGER | Mad Tiger (#262) | PENDING | No real source — fictional KoC2 entry (book character is a robot mech) |
| 41 | Lil Bill | Micro Propolis (#263) | PENDING | No real source — fictional KoC2 entry; also has NO canon-doc entry at all (manifest-only, 0,0,0) |
| 42 | The Silent Guard | Mystery Man (#265) | PENDING | No real source — fictional KoC2 entry |
| 43 | The Lion of Punjab | Lion (#274) | HAS | LP 6/Exp 5 — cast doc + manifest |
| 44 | Spike (Bash Brothers) | Leomond Spiky (#283) | PENDING | No real source — fictional KoC2 entry (manifest 0,0,0) |
| 45 | Viper (The Scavenger) | Whiting Python (#291) | PENDING | No real source — fictional KoC2 entry |
| 46 | Red Dragon | Shimoyama Ryuuhi (#294) | PENDING | No real source — no real wrestler by that name found (web search); KoC2 fictional original |
| 47 | The Shaolin Shadow | Katsuhiko Nakajima (#295) | HAS | LP 7/Exp 4 — cast doc + manifest |
| 48 | The Great White North | Manabu Nakanishi (#296) | HAS | LP 8/Exp 7 — cast doc |
| 49 | Raja "The Ascendant" | Shinsuke Nakamura (#297) | HAS | LP 9/Exp 3 — cast doc |
| 50 | "Slick" Willy | Wataru Inoue (#299) | **ADDED** | LP 9, Exp 4, SU 1; Sun in Leo — from Wataru Inoue, b. July 27, 1973 (Wikipedia) |
| 51 | "Hardcore" Harry | Yoshito Sasaki (#307) | **ADDED** | LP 8, Exp 8, SU 5; Sun in Pisces — from **Yoshihito** Sasaki, b. March 12, 1982 (profightdb + Puroresu System Wiki; kanji 佐々木義人 reads Yoshihito, not "Yoshito" as written in BOOK_MATCHES.md — corrected here) |
| 52 | Tightrope (Jayda Neeley) | Female wrestler (#332) | HAS | LP 9 — source cast file `Off The Top Rope cast and characters .txt` (cast doc omits) |
| 53 | The Finance Demon | Fugou 2 Yumeji (#340) | HAS | LP 8/Exp 3 — C++ roster manifest (cast doc omits) |

Excluded per the task (rejected matches, NOT touched): #9 Akira Taue → Titus (NONE), #15 Kendo Ka Shin → Sombra Negra (NONE).

---

## Step 3 — What the PR changes

None of the 8 ADDED characters are in `canon/00_cast_and_world.md`, so per the task the numbers went into the book summary where each character IS defined:

- `canon/02_book2_structural_collapse.md` — The Silver Blade's entry gains its numbers line.
- `canon/04_book4_core_unlocked.md` — "Hardcore" Harry's entry and the shared "Slick" Willy + Viper entry (numbers for Willy only; Viper's source is fictional).
- `canon/05a_book5_level99_part1.md` — The Sumo's entry gains its numbers line; a new bullet after the Archive Class list carries the numbers for Avalanche, Gridlock, The Titan, and The Aviator (they are name-only in that list, so a shared numbers bullet keeps the list readable).

Every added line names the real source + birth date, states "birth time unknown", and touches nothing else (verified by diff before pushing and against the live PR diff after).

**Not touched:** `main` (branch + PR only, no merge); PR #122's file (`canon/book_identity_assignments.md` — verified it is the only file in that PR); the pulled-in roster doc (`canon/godwithin/numbered_roster.md`); the C++ manifest (read-only for the Step 1 check); Grok Bot's branches (none touched — only `muse/bookchar-numbers` was created).

---

## Corrections / flags for Mars

1. **Sasaki's given name is Yoshihito, not Yoshito.** BOOK_MATCHES.md #307 says "Yoshito Sasaki"; the kanji 佐々木義人 reads Yoshihito (confirmed by profightdb + Puroresu System Wiki). The PR uses Yoshihito Sasaki, b. March 12, 1982. The match file may want a fix in another lane.
2. **Six characters' numbers live ONLY in the C++ manifest** (Tatsu, Saito, Iida, Arashi, Chainlink, Finance Demon) — the cast doc doesn't list them. If Mars wants the cast doc to be the single source of truth, those six could be back-filled into the cast doc in a separate PR (not done here — this lane only adds numbers from matched wrestlers).
3. **The Yorkshire Grit has conflicting LP values** in canon: LP 1/Exp 5 in the cast doc vs "LP4-coded" in Book 3. Left as-is; needs a Mars ruling, not a numbers-lane fix.
4. **The C++ GematriaCalculator (A=1…Z=26) does not implement the roster numerology method** (Pythagorean 1–9). It only feeds a physics-resonance multiplier. If anyone wires the engine to compute LP/Exp/SU from the calculator, the numbers will be wrong — the Pythagorean chart in `numbered_roster.md` is the method.
5. **21 characters are still numberless** because their matched wrestlers are fictional KoC2 originals with no real counterpart. If Mars wants them numbered anyway, the numbers would have to come from somewhere else (his call — e.g., invented in-fiction birth data, or numbers assigned by him directly). Nothing was invented here.
