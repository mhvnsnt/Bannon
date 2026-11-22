# WWE 2K26 Full Model Audit — Wave 1

**Date:** 2026-11-22. **Snapshot:** 2K26 v1.06 (FitGirl repack, 14 CAKs).
**Machine-readable mapping:** `assets/data/2k26-model-audit-w1.json` (936 entries, one per charId).
**Hidden finds:** `docs/2K26-HIDDEN-FINDS.md`.

Mars's order (2026-11-22): go through ALL the WWE 2K26 files — every model,
every persona, hidden models included — and map who can be who. Every unnamed
character gets USED: named for his universe, numbered, given numerology, given
a moveset. Down to the referees. Background characters with 3D models too:
Adam Pearce, the general managers, the trainers, all of them.

**Canon names are Mars's call only.** This audit PROPOSES who-can-be-who and
proposes working labels + proposed Bannon numbers. It assigns NO canon names.
Every proposed name goes to Mars for approval before assignment. Numerology
and astrology are NOT invented here — they are computed at naming from the
approved canon name.

## Headline counts

| Population | Count |
|---|---|
| charIds in the 2K26 character table | 936 |
| Distinct person-characters proposed | 591 |
| — canon characters (Mars-approved / book-mapped) | 43 |
| — already wired in Bannon (no canon name yet) | 19 |
| — new characters proposed | 497 |
| — referees | 25 |
| — background staff | 7 |
| Persona/era variants (wire as attires, not new characters) | 72 |
| Faction records (tag teams / stables) | 14 |
| Entrance/intro records | 51 |
| CAW/MyRISE template slots | 200 |
| System-adjacent slots (near the 65535 sentinel) | 7 |
| Non-person slot (a taunt) | 1 |
| Persona groups | 47 groups / 120 charIds |
| Proposed new Bannon numbers | 482–1010 (529 numbers) |
| charIds with a 2K26 moveset record | 673 |
| charIds with a titantron | 225 |
| charIds in MyGM | 479 |
| charIds with a profile record | 921 |
| charIds already wired in Bannon | 66 (40 with a stock 2K26 model) |

## What wave 1 covers — and what it doesn't

Wave 1 covers the files in hand: the PR #234 stock audit (936 charIds) and the
bf01/bf02/bf50 catalogs (52,119 files). Model status breaks down as:

| Model status | charIds | Meaning |
|---|---|---|
| IN-HAND | 40 | .mcd extracted — convertible now |
| IN-CATALOGUED-CAK | 2 | files listed in a catalogued CAK, not extracted |
| TIER-4 | 894 | .mcd lives in a CAK we do not hold yet |

**894 of 936 models are Tier-4 gated.** The stock wrestler models live in
bf51/bf52/bf56/bf57/bf60/bf61/bf80/bf90/bf100 — bf51 is corrupt in the FitGirl
repack as authored (md5-verified; re-downloading won't help) and bf52/60/61/80
sit behind it in fg-01's solid block; fg-02's three CAKs and bf100 need the
Oracle disk expansion. Recovery is the DODI repack (expansion-gated) and the
pre-extracted hunt (find 2K26 content already decrypted online). Wave 1 maps
the PEOPLE from the data tables; wave 2 lands their MODELS as the CAKs arrive.

The 40 in-hand models are: 10 current wrestlers (CM Punk, Jey Uso, Roman
Reigns, Alexa Bliss, Nia Jax, Liv Morgan, Bianca Belair, Iyo Sky, Rhea Ripley,
Cody Rhodes), 24 referees, and 6 staff (Michael Cole, Corey Graves, Mike Rome,
Wade Barrett, Booker T, Ring Bell Staff). 39 of the 40 are already wired in
Bannon — the one exception is Referee F 00 (charId 260). The 2
in-catalogued-CAK entries are the Taunt (192) and Referee F 2 00 (261, five
referee variants listed in bf01's catalog, never extracted — the cheapest model
recovery in the audit).

## Identity: who the 936 are

| Identity status | Count | With moveset |
|---|---|---|
| NAMED (full name in the data) | 257 | — |
| FIRST_NAME_ONLY (MyGM short name only) | 278 | 278 (all of them) |
| UNNAMED (no name at all) | 401 | 178 |

Only 257 charIds carry a full name in the files in hand. 278 more are known by
first name only — these are very likely the general managers, trainers, and
backstage figures (Adam = Adam Pearce, Ava = Ava Raine, Nick = Nick Aldis are
the strong reads from the current WWE backstage lineup), plus era variants of
named wrestlers (the "seth"/"shawn"/"randy" short-name groups are probably the
same people as the full-name Seth Rollins / Shawn Michaels / Randy Orton
groups — a grouping artifact, flagged, not merged without confirmation).
Their full names live in the encrypted ENG.sdb: PR #227 decoded 714,104
strings, but the charId name join is still open. **The SDB name join is the
single highest-value unlock for this audit** — it unmasks 278 first-name-only
slots and 401 unnamed ones in one pass.

## Proposed use — the who-can-be-who mapping

Every charId gets exactly one proposed use. Rules:

- **CANON_CHARACTER** — maps to a Mars-approved canon character or a book
  character (coverage STOCK verdict, mapping_481 identity, a wired Bannon
  character with a canon name, or a Mars-confirmed override). No new number.
- **EXISTING_CHARACTER** — already wired in Bannon under a Bannon key, no canon
  name assigned yet (Mars's call). The 2K26 stock model is an upgrade path when
  Tier 4 lands. No new number.
- **NEW_CHARACTER** — a real person with no Bannon character yet. Gets a
  proposed Bannon number (482+, in charId order) and a full-treatment proposal
  (bio basis, moveset source, entrance). Canon name is Mars's call.
- **PERSONA_ATTIRE** — a persona/era variant of another charId. Wires as an
  attire of the leader's character, not a new character. No new number.
- **REFEREE / BACKGROUND_STAFF** — real officials and staff. Each gets a
  proposed number and a moveset (2K26 record where one exists, official/staff
  archetype otherwise).
- **FACTION_RECORD / ENTRANCE_RECORD / CAS_TEMPLATE / SYSTEM_SLOT /
  NON_PERSON** — not people. No number. Factions map to faction data;
  entrances map to entrance data; templates are build material for the 112
  CAS-fallback program; system slots are wave-2 investigation.

| Proposed use | Count | With moveset | With titantron |
|---|---|---|---|
| CANON_CHARACTER | 43 | 43 | 37 |
| EXISTING_CHARACTER | 19 | 19 | 18 |
| NEW_CHARACTER | 497 | 422 | 118 |
| PERSONA_ATTIRE | 72 | 72 | 28 |
| REFEREE | 25 | 11 | 0 |
| BACKGROUND_STAFF | 7 | 5 | 1 |
| FACTION_RECORD | 14 | 0 | 14 |
| ENTRANCE_RECORD | 51 | 0 | 9 |
| CAS_TEMPLATE | 200 | 100 | 0 |
| SYSTEM_SLOT | 7 | 0 | 0 |
| NON_PERSON | 1 | 1 | 0 |

## Canon characters (43)

charId, 2K26 name, canon/book character, model status, already wired in Bannon.

| charId | 2K26 name | Canon / book character | Model | Wired |
|---|---|---|---|---|
| 100 | The Rock | The Boulder | TIER-4 | yes |
| 101 | Steve Austin 97 | Stone Core | TIER-4 | no |
| 102 | Triple H | Triple X | TIER-4 | yes |
| 103 | Undertaker | Cain Elias | TIER-4 | no |
| 105 | Kurt Angle | Perk Spangled | TIER-4 | no |
| 107 | Kane | Vain Abel | TIER-4 | no |
| 114 | Jbl 08 | The Secretary of Defense | TIER-4 | no |
| 116 | Rob Van Dam | O. Godd Damme | TIER-4 | no |
| 118 | Eddie Guerrero | Finxsse | TIER-4 | no |
| 119 | Andre The Giant | Canon #98 Behemoth | TIER-4 | no |
| 124 | Lita (short name only) | Luna | TIER-4 | no |
| 139 | John Cena | The Marine | TIER-4 | yes |
| 144 | Mick Foley | Foley the man — name TBD (Mars's call) | TIER-4 | no |
| 145 | Shawn Michaels | Hall Nighter | TIER-4 | no |
| 161 | Randy Orton | Drake Vane | TIER-4 | yes |
| 177 | Bret The Hitman Hart | The Hitman | TIER-4 | no |
| 245 | Cactus Jack | Jack Slade | TIER-4 | yes |
| 247 | Dude Love | Guy Hate | TIER-4 | no |
| 312 | Cm Punk | The Saint | IN-HAND | yes |
| 313 | Road Dogg | The Dogg | TIER-4 | yes |
| 317 | Billy Gunn 99 | Ass-Man" Billy | TIER-4 | no |
| 337 | Vader | Mammoth | TIER-4 | no |
| 343 | Brock Lesnar | Finxsse | TIER-4 | no |
| 361 | Goldberg | Bill Dozer | TIER-4 | yes |
| 395 | Diesel | Big Cash | TIER-4 | no |
| 396 | Scott Hall | Vato | TIER-4 | yes |
| 419 | The Great Khali (short name only) | own character — name TBD (Mars's call) | TIER-4 | no |
| 459 | Syxx | X-Kid | TIER-4 | no |
| 576 | Finn Balor | Finn Mac | TIER-4 | yes |
| 610 | Aj Styles | The Phenom | TIER-4 | yes |
| 922 | Damian Priest | Sombra Negra | TIER-4 | yes |
| 941 | Farooq | Maroon | TIER-4 | yes |
| 947 | Carmelo Hayes | Prince | TIER-4 | yes |
| 960 | Logan Paul | The Algorithm | TIER-4 | yes |
| 970 | The Boogeyman (short name only) | Papa Bones | TIER-4 | no |
| 1037 | Scott Steiner 93 | Aaron Reiner | TIER-4 | no |
| 1046 | Trick Williams | Slime | TIER-4 | yes |
| 1117 | The Great Muta (short name only) | Kiko Tanaka | TIER-4 | no |
| 1328 | Dlo Brown | Canon #205 Low Rider | TIER-4 | no |
| 1347 | Abyss (short name only) | own character — name TBD (Mars's call) | TIER-4 | no |
| 1349 | New Jack (short name only) | Cain Elias | TIER-4 | no |
| 1351 | Penta | The Matador | TIER-4 | yes |
| 1453 | Rey Fenix | The Phoenix | TIER-4 | no |

Notes:

- **Chyna (839) and Stephanie McMahon (147)** are both in 2K26 stock (Stephanie
  as EXISTING_CHARACTER, Chyna as EXISTING_CHARACTER with a Chyna 97 persona).
  They are the two halves of the Melissa Kennedy blend (Stephanie with a
  Chyna-type build, body-morphed) — both models are Tier-4 gated.
- **Abyss (1347) and The Great Khali (419)** were split from The Titan
  (Crevice) by Mars on 2026-11-21 — each is his own character now, canon name
  TBD. The coverage data still maps both to "Titan" (pre-split, stale); the
  audit corrects this.
- **Mick Foley (144)** is Foley the man — the performer behind Cactus Jack
  (245, Jack Slade) and Mankind (246, Mangle). Coverage maps Foley himself to
  "Jack Slade", which conflates the man with the persona; the audit corrects
  this. Foley-the-man's canon name is Mars's call.
- **Undertaker (103) and New Jack (1349)** both map to Cain Elias — the
  New Jack/Undertaker hybrid from the book. Intentional, not a duplicate.
- **Eddie Guerrero (118) and Brock Lesnar (343)** both map to the book
  character Finxsse in the coverage data — a data conflict; the Finxsse ruling
  is already an open question with Mars.
- **Vader (337)** is Mammoth (Mars-confirmed). His coverage STOCK entry carries
  no book character; the audit fills it from the canon ruling.

## Already in the game (19)

charId, 2K26 name, Bannon key, stock 2K26 model wired, model status. These
characters exist in Bannon already; the 2K26 stock model upgrades them when
Tier 4 lands. None has a canon name assigned yet — Mars's call.

| charId | 2K26 name | Bannon key | Stock 2K26 | Model |
|---|---|---|---|---|
| 147 | Stephanie Mcmahon | STEPHANIE_MCMAHON | no | TIER-4 |
| 218 | The Miz | THE_MIZ | no | TIER-4 |
| 333 | Jey Uso | JEY_USO | yes | IN-HAND |
| 368 | Roman Reigns | ROMAN_REIGNS | yes | IN-HAND |
| 398 | Bray Wyatt | BRAY_WYATT | no | TIER-4 |
| 405 | Terry Funk | TERRY_FUNK | no | TIER-4 |
| 424 | Rusev | RUSEV | no | TIER-4 |
| 620 | Alexa Bliss | ALEXA_BLISS | yes | IN-HAND |
| 629 | Nia Jax | NIA_JAX | yes | IN-HAND |
| 684 | Mike Rome | MIKE_ROME | yes | IN-HAND |
| 734 | Liv Morgan | LIV_MORGAN | yes | IN-HAND |
| 753 | Bianca Belair | BIANCA_BELAIR | yes | IN-HAND |
| 814 | Iyo Sky | IYO_SKY | yes | IN-HAND |
| 816 | Rhea Ripley | RHEA_RIPLEY | yes | IN-HAND |
| 839 | Chyna | CHYNA | no | TIER-4 |
| 917 | Austin Theory | AUSTIN_THEORY | no | TIER-4 |
| 1025 | Cody Rhodes | CODY_RHODES | yes | IN-HAND |
| 1026 | Bron Breakker | BRON_BREAKKER | no | TIER-4 |
| 1393 | El Grande Americano | EL_GRANDE_AMERICANO | no | TIER-4 |

Note: **Mike Rome (684)**, the ring announcer, is already wired as MIKE_ROME,
so he lands here rather than under background staff. **Bray Wyatt (398)** and
**Terry Funk (405)** are wired as their own characters; their canon names are
open questions with Mars (Funk: own character or Mangle attire?).

## New characters (497)

497 new person-characters are proposed, numbered 482–1010 (with the referees
and staff interleaved in charId order). By identity:

| Identity | Count | With moveset |
|---|---|---|
| NAMED (full name) | 118 | 117 |
| FIRST_NAME_ONLY | 227 | 227 (all) |
| UNNAMED | 152 | 78 |

The 118 named new characters:

| charId | 2K26 name | Proposed # | Moveset | Titantron |
|---|---|---|---|---|
| 109 | Hulk Hogan 02 | 484 | yes | yes |
| 123 | Rey Mysterio | 487 | yes | yes |
| 126 | Trish Stratus | 488 | yes | yes |
| 146 | Ravishing Rick Rude | 489 | yes | yes |
| 159 | Rowdy Roddy Piper | 491 | yes | yes |
| 176 | Kofi Kingston | 492 | yes | yes |
| 180 | Jim The Anvil Neidhart | 493 | yes | yes |
| 193 | Mr Perfect | 494 | yes | yes |
| 209 | Dusty Rhodes | 496 | yes | yes |
| 212 | British Bulldog | 497 | yes | yes |
| 232 | Macho Man Randy Savage | 498 | yes | yes |
| 254 | Ultimate Warrior | 501 | yes | yes |
| 272 | R Truth | 511 | yes | yes |
| 278 | Drew Mcintyre | 515 | yes | yes |
| 279 | Sheamus | 516 | yes | yes |
| 290 | Natalya | 522 | yes | yes |
| 291 | Maryse 09 | 523 | yes | yes |
| 332 | Jimmy Uso | 524 | yes | yes |
| 355 | Naomi | 526 | yes | yes |
| 369 | Seth Rollins | 527 | yes | yes |
| 374 | Paul Heyman | 528 | yes | yes |
| 383 | Aj Lee 15 | 529 | yes | yes |
| 387 | Nikki Bella | 531 | yes | yes |
| 402 | Lex Luger | 533 | yes | yes |
| 404 | Diamond Dallas Page | 534 | yes | yes |
| 406 | Sandman | 535 | yes | yes |
| 411 | Batista 14 | 536 | yes | yes |
| 420 | Xavier Woods | 539 | yes | yes |
| 423 | Honky Tonk Man | 542 | yes | yes |
| 428 | Sensational Sherri | 543 | yes | yes |
| 429 | Sami Zayn | 544 | yes | yes |
| 562 | Rikishi | 593 | yes | yes |
| 578 | Kevin Owens | 599 | yes | yes |
| 581 | Tyler Breeze | 600 | yes | yes |
| 584 | Alundra Blayze | 601 | yes | yes |
| 611 | Becky Lynch | 603 | yes | yes |
| 612 | Charlotte Flair | 604 | yes | yes |
| 621 | Asuka | 606 | yes | yes |
| 622 | Bayley | 607 | yes | yes |
| 707 | Akira Tozawa | 633 | yes | yes |
| 710 | Noam Dar | 634 | yes | yes |
| 714 | Aleister Black | 636 | yes | yes |
| 747 | Pete Dunne | 640 | yes | yes |
| 751 | Tyler Bate | 641 | yes | yes |
| 754 | Kairi Sane | 642 | yes | yes |
| 762 | Zelina Vega | 643 | yes | yes |
| 803 | Candace Lerae | 666 | yes | yes |
| 815 | Michin | 668 | yes | yes |
| 911 | Gunther | 716 | yes | yes |
| 912 | Ludwig Kaiser | 717 | yes | yes |
| 923 | Dominick Mysterio | 718 | yes | yes |
| 927 | Raquel Rodriguez | 719 | yes | yes |
| 928 | Santos Escobar | 720 | yes | yes |
| 937 | Jd Mcdonagh | 723 | yes | yes |
| 961 | Zoey Stark | 729 | yes | yes |
| 966 | Yokozuna | 730 | yes | yes |
| 971 | Ilja Dragunov | 733 | yes | yes |
| 973 | Hurricane | 734 | yes | yes |
| 976 | Wes Lee | 737 | yes | yes |
| 981 | La Knight | 739 | yes | yes |
| 986 | Axiom | 741 | yes | yes |
| 992 | Ridge Holland | 743 | yes | yes |
| 996 | Roxanne Perez | 745 | yes | yes |
| 1029 | Grayson Waller | 758 | yes | yes |
| 1032 | Solo Sikoa | 760 | yes | yes |
| 1034 | Tiffany Stratton | 761 | yes | yes |
| 1036 | Maxxine Dupri | 762 | yes | yes |
| 1038 | Rick Steiner | 763 | yes | yes |
| 1039 | B Fab | 764 | yes | yes |
| 1045 | Tony Dangelo | 767 | yes | yes |
| 1051 | Eve Torres | 769 | yes | yes |
| 1054 | Andre Chase | 771 | yes | yes |
| 1055 | Nathan Frazer | 772 | yes | yes |
| 1059 | Sol Ruca | 773 | yes | yes |
| 1102 | Brooks Jensen | 813 | yes | yes |
| 1103 | Chelsea Green | 814 | yes | yes |
| 1104 | Stacks | 815 | yes | yes |
| 1105 | Thea Hail | 816 | yes | yes |
| 1110 | Bronson Reed | 817 | yes | yes |
| 1112 | Josh Briggs | 818 | yes | yes |
| 1114 | Lyra Valkyria | 819 | yes | yes |
| 1115 | Jade Cargill | 820 | yes | yes |
| 1124 | Billy Graham | 822 | yes | yes |
| 1129 | Dragon Lee | 825 | yes | yes |
| 1208 | Charlie Dempsey | 831 | yes | yes |
| 1209 | Shawn Spears | 832 | yes | yes |
| 1210 | Oba Femi | 833 | yes | yes |
| 1211 | Lola Vice | 834 | yes | yes |
| 1212 | Kelani Jordan | 835 | yes | yes |
| 1216 | Tatum Paxley | 837 | yes | yes |
| 1217 | Kiana James | 838 | yes | yes |
| 1218 | Lash Legend | 839 | yes | yes |
| 1219 | Jacob Fatu | 840 | yes | yes |
| 1220 | Tama Tonga | 841 | yes | yes |
| 1221 | Tonga Loa | 842 | yes | yes |
| 1229 | Giulia | 843 | yes | yes |
| 1231 | Izzy Dame | 845 | yes | yes |
| 1233 | Jaida Parker | 846 | yes | yes |
| 1234 | Lexis King | 847 | yes | yes |
| 1235 | Jevon Evans | 848 | yes | yes |
| 1236 | Yoshiki Inamura | 849 | yes | yes |
| 1242 | Myles Borne | 851 | yes | yes |
| 1290 | Ethan Page | 885 | yes | yes |
| 1291 | Afa | 886 | yes | yes |
| 1292 | Sika | 887 | yes | yes |
| 1329 | Stephanie Vaquer | 898 | yes | yes |
| 1332 | Mark Henry | 899 | yes | yes |
| 1350 | Jordynne Grace | 904 | yes | yes |
| 1425 | Talla Tonga | 919 | yes | yes |
| 1450 | Zaria | 921 | yes | yes |
| 1451 | Ricky Saints | 922 | yes | yes |
| 1456 | Jc Mateo | 926 | yes | yes |
| 1457 | Tavion Heights | 927 | yes | yes |
| 1478 | Blake Monroe | 939 | yes | yes |
| 1479 | Wren Sinclair | 940 | yes | yes |
| 1496 | Stephanie Mcmahon Helmsley | 946 | yes | yes |
| 1500 | Joe Hendry | 947 | yes | yes |
| 2124 | Zaria Overlay | 989 | no | yes |

The 227 first-name-only and 152 unnamed new characters are listed in full in
`assets/data/2k26-model-audit-w1.json` (filter `proposed_use == NEW_CHARACTER`
and `identity_status`). Each carries a treatment block: bio basis, moveset
source (2K26 record where one exists — 422 of the 497 have one — archetype
otherwise), entrance status, and an identity path (SDB name join or Tier 4
.mcd). The 74 unnamed new characters without a moveset get an archetype
moveset assigned at identification.

## Referees (25)

Every referee gets a number and a moveset. 11 of the 25 have a 2K26 moveset
record (the 4 generics + Chad Patton, Aja Smith, Jessika Carr, Charles
Robinson, Rod Zapata, John Cone, Adrian Butler); the other 14 get the official
archetype (basic strikes/grapples). 24 of the 25 models are IN HAND — the
referee crew is the most convertible population in the audit.

| charId | Name | Proposed # | Model | Moveset |
|---|---|---|---|---|
| 255 | Referee 00 2019 | 502 | IN-HAND | yes |
| 259 | Referee 2 00 | 506 | IN-HAND | yes |
| 260 | Referee F 00 | 507 | IN-HAND | yes |
| 261 | Referee F 2 00 | 508 | IN-CATALOGUED-CAK | yes |
| 649 | Referee Victoria DEricco | 610 | IN-HAND | no |
| 652 | Referee Shawn Bennett | 611 | IN-HAND | no |
| 653 | Referee Jason Ayers | 612 | IN-HAND | no |
| 654 | Referee Ryan Tran | 613 | IN-HAND | no |
| 655 | Referee Dan Engler | 614 | IN-HAND | no |
| 656 | Referee Dallas Irvin | 615 | IN-HAND | no |
| 657 | Referee Derek Sanders | 616 | IN-HAND | no |
| 658 | Referee Joey Gonzales | 617 | IN-HAND | no |
| 659 | Referee Felix Fernandez | 618 | IN-HAND | no |
| 660 | Referee Gary Wilson | 619 | IN-HAND | no |
| 661 | Referee Chip Danning | 620 | IN-HAND | no |
| 662 | Referee Jeremy Marcus | 621 | IN-HAND | no |
| 663 | Referee Chad Patton | 622 | IN-HAND | yes |
| 664 | Referee Danilo Anfibio | 623 | IN-HAND | no |
| 665 | Referee Aja Smith | 624 | IN-HAND | yes |
| 666 | Referee Eddie Orengo | 625 | IN-HAND | no |
| 667 | Referee Jessika Carr | 626 | IN-HAND | yes |
| 668 | Referee Charles Robinson | 627 | IN-HAND | yes |
| 669 | Referee Rod Zapata | 628 | IN-HAND | yes |
| 670 | Referee John Cone | 629 | IN-HAND | yes |
| 671 | Referee Adrian Butler | 630 | IN-HAND | yes |

## Background staff (7)

| charId | Name | Proposed # | Model | Moveset |
|---|---|---|---|---|
| 108 | Booker T | 483 | TIER-4 | yes |
| 273 | Ring Bell Staff 2017 | 512 | IN-HAND | yes |
| 554 | Michael Cole | 588 | IN-HAND | yes |
| 555 | Corey Graves | 589 | IN-HAND | yes |
| 1454 | Wade Barrett Announcer | 924 | IN-HAND | no |
| 1455 | Booker T Announcer | 925 | IN-HAND | no |
| 1491 | Anonymous GM (short name only) | 945 | TIER-4 | yes |

The Anonymous GM (1491) has a moveset record — in Bannon he can fight. Booker
T appears twice (108 wrestler, 1455 announcer) — same man, two models, both
numbered, linked via the `booker t` persona group. Adam Pearce, Ava Raine,
and Nick Aldis are NOT directly named anywhere in the files in hand — they
hide in the short-name-only groups (Adam 944/1492, Ava 792/1214/1462, Nick
1089/1213/1286/1493) and the SDB name join unmasks them.

## Personas (47 groups / 120 charIds)

40 persona groups come from the PR #234 inventory; the audit found 11 more
same-person pairs the name-similarity grouping missed and added 7 synthetic
groups (cactus jack, bray wyatt, finn balor, scott hall, syxx, hulk hogan,
roddy piper) plus 4 joins to existing groups:

| charId | Persona | Leader | Relationship |
|---|---|---|---|
| 246 Mankind | Mangle | 245 Cactus Jack | Mankind = Mangle = Jack Slade in a mask |
| 247 Dude Love | — | — | Own character (Guy Hate), NOT a Foley attire |
| 864 The Fiend Bray Wyatt | The Fiend | 398 Bray Wyatt | The Fiend = Bray in a mask (Mars has The Fiend as a separate canon-name question — the merge call is his) |
| 626 The Demon | The Demon | 576 Finn Balor | Finn's Demon King persona |
| 334 Razor Ramon | Razor Ramon | 396 Scott Hall | Same man |
| 1303 Rocky Maivia | Rocky Maivia | 100 The Rock | The Rock's debut gimmick |
| 314 X-Pac | X-Pac | 459 Syxx | Same man (Sean Waltman) |
| 210 Undertaker Big Evil | Big Evil | 103 Undertaker | American Badass era |
| 269 Jean Paul Levesque | Jean-Paul | 102 Triple H | Triple H's WCW name |
| 958 Hulk Hogan Nwo | nWo Hogan | 109 Hulk Hogan 02 | nWo attire |
| 1499 Roddy Piper 98 | Piper 98 | 159 Rowdy Roddy Piper | Era attire |
| 1113 Triple H Wm30 | WM30 | 102 Triple H | Era attire |

Not merged on purpose: 969 "Piper (short name only)" could be Roddy Piper OR
Piper Niven — the SDB name join decides. The short-name "seth"/"shawn"/"randy"
groups are probably the same people as the full-name Seth Rollins / Shawn
Michaels / Randy Orton groups, but the audit does not merge them without SDB
confirmation.

All 47 groups (leader + members):

| Group | Leader | Members | charIds |
|---|---|---|---|
| adam | 944 Adam (short name only) | 2 | 944, 1492 |
| aj lee | 383 Aj Lee 15 | 2 | 383, 1427 |
| ava | 792 Ava (short name only) | 3 | 792, 1214, 1462 |
| bobby | 249 Bobby (short name only) | 3 | 249, 892, 1465 |
| booker t | 108 Booker T | 2 | 108, 1455 |
| bray | 1205 Bray (short name only) | 2 | 1205, 1488 |
| bray wyatt | 398 Bray Wyatt | 2 | 398, 864 |
| brock lesnar | 343 Brock Lesnar | 2 | 343, 1423 |
| cactus jack | 245 Cactus Jack | 2 | 245, 246 |
| chyna | 839 Chyna | 2 | 839, 1399 |
| cindy | 1071 Cindy (short name only) | 2 | 1071, 1271 |
| cm punk | 312 Cm Punk | 10 | 312, 1371, 1405, 1406, 1407, 1408, 1409, 1424, 1459, 1481 |
| dolores | 1470 Dolores (short name only) | 2 | 1470, 1471 |
| eddie guerrero | 118 Eddie Guerrero | 2 | 118, 957 |
| eric | 939 Eric (short name only) | 2 | 939, 1487 |
| finn balor | 576 Finn Balor | 2 | 576, 626 |
| gunther | 911 Gunther | 2 | 882, 911 |
| hector | 447 Hector (short name only) | 2 | 447, 1463 |
| hulk hogan | 109 Hulk Hogan 02 | 2 | 109, 958 |
| jerry | 1088 Jerry (short name only) | 2 | 1088, 1091 |
| john | 1093 John (short name only) | 2 | 1093, 1416 |
| john cena | 139 John Cena | 2 | 139, 382 |
| justine | 797 Justine (short name only) | 2 | 797, 798 |
| kane | 107 Kane | 3 | 107, 348, 951 |
| marshall | 1466 Marshall (short name only) | 2 | 1466, 1476 |
| miz | 218 The Miz | 2 | 218, 1422 |
| nick | 1089 Nick (short name only) | 4 | 1089, 1213, 1286, 1493 |
| r truth | 272 R Truth | 2 | 272, 1472 |
| randy | 1411 Randy (short name only) | 2 | 1411, 1498 |
| randy orton | 161 Randy Orton | 2 | 161, 1415 |
| red | 885 Red (short name only) | 3 | 885, 903, 1254 |
| road dogg | 313 Road Dogg | 2 | 313, 456 |
| rock | 100 The Rock | 6 | 100, 344, 1157, 1303, 1413, 1497 |
| roddy piper | 159 Rowdy Roddy Piper | 2 | 159, 1499 |
| sammi | 874 Sammi (short name only) | 2 | 874, 1068 |
| scott hall | 396 Scott Hall | 2 | 334, 396 |
| scott steiner | 1037 Scott Steiner 93 | 2 | 1037, 1207 |
| seth | 1379 Seth (short name only) | 3 | 1379, 1403, 1404 |
| seth rollins | 369 Seth Rollins | 2 | 369, 965 |
| shawn | 157 Shawn (short name only) | 3 | 157, 1484, 1495 |
| shawn michaels | 145 Shawn Michaels | 3 | 145, 365, 457 |
| stacy | 974 Stacy (short name only) | 2 | 974, 1486 |
| stephanie | 444 Stephanie (short name only) | 2 | 444, 565 |
| syxx | 459 Syxx | 2 | 314, 459 |
| triple h | 102 Triple H | 5 | 102, 269, 358, 1113, 1494 |
| undertaker | 103 Undertaker | 4 | 103, 210, 962, 1412 |
| william | 940 William (short name only) | 2 | 940, 1485 |

## Non-person slots

- **Faction records (14):** DIY, Alpha Academy, Los Lotharios, LWO, Street
  Profits, Fatal Influence, HankTank, Legado Del Fantasam (6000s); NWO, DX,
  Pretty Deadly, Wyatt Sicks, American Made, MCMG (10000s). No movesets —
  faction data, not characters. Note the game's own typo: LEGADO_DEL_FANTASAM.
- **Entrance/intro records (51):** 51 slots in the 2100s (9 named: Shawn
  Spears, Naomi, Rusev, Zaria, Iyo Sky, Giulia, Carmelo Hayes, Penta) plus
  Aleister Black Intro1 at 20122. Entrance data, addressable per character.
- **CAW/MyRISE templates (200):** charIds 3000–3199, all unnamed, all with
  profiles, 100 with movesets. Build material for the 112 CAS-fallback
  program — not characters.
- **System slots (7):** charIds 65528–65534, immediately below the 65535
  sentinel. Profiles only, no movesets, no names. Purpose unknown — wave-2
  investigation.
- **Non-person (1):** charId 192 is a Taunt stored as a character-table slot.

## Moveset + entrance coverage

673 of 936 charIds have a 2K26 moveset record (CharMoveSetDataTable.jsfb +
roster-2k26.json, 673 files). Every canon character (43/43), every existing
character (19/19), and every persona attire (72/72) has one. Gaps:

- New characters: 422/497 (75 without — archetype moveset at identification).
- Referees: 11/25 (14 without — official archetype).
- Background staff: 5/7 (the two announcer-only slots, Barrett 1454 and
  Booker T Announcer 1455, have no moveset — staff archetype).
- CAS templates: 100/200.

225 charIds have a titantron (102 of them 2026-only). Referees and CAS
templates have none — their entrances are built from registry/anim data.

## In hand right now: the 40 convertible models

The 40 IN-HAND models are the only ones convertible today. By proposed use:
24 referees, 10 existing characters, 5 background staff, 1 canon character
(CM Punk 312). 39 of 40 are already wired in Bannon; the one gap is Referee F
00 (260). CM Punk has the richest in-hand set: 6 .mcds (Default, Mutiny
Faction, Bad Blood 2024, BaseModel, Raw Netflix 2025, WM41 2025). Cody Rhodes
has a suit attire .mcd. Referee 255 has 11 variants including an ECW Old
School look.

Provenance gap: Alexa Bliss (620) and Iyo Sky (814) are IN-HAND per the
inventory but have NO .mcd in bf01's catalog — their .mcds came from another
CAK. Their exact source CAK is unrecorded; wave 2 should pin it down.

## Not in 2K26 stock (verified negatives)

Searched across all 936 charIds (name + MyGM short name + slug). These people
have NO charId in 2K26 stock — they need other sources (mods, other games,
CAS builds), not the Tier 4 CAKs:

Sting, Ospreay, Perry Saturn, Chris Jericho, Chris Benoit (see the 1343
ambiguity below), Ric Flair (Charlotte Flair 612 IS in), Big Show, Rhino,
Edge, Christian, Gangrel, Raven, Shane McMahon, Titus O'Neil, Luke Gallows,
Viscera / Big Daddy V / Mabel, Karl Anderson, Jeff Hardy, Matt Hardy (see the
1097 POSSIBLE below), Ricochet, Sasha Banks / Mercedes Moné, Goldust / Dustin
Rhodes, Stardust, Husky Harris, Daniel Bryan, Dean Ambrose / Jon Moxley, Papa
Shango / The Godfather / Kama, D-Von Dudley (Bubba Ray 120 IS in), Scotty 2
Hotty, Hawk (Road Warrior), Davey Boy Smith (British Bulldog 212 IS in).

## Ambiguous — needs the SDB name join

- **charId 1343 "Chris"** — coverage matches BOTH Chris Benoit (Jack Crippler)
  and Chris Jericho (Judas Messiah) on first name only. Only one can be right.
  The audit keeps both candidates (`coverage` + `coverage_extra`).
- **charId 1097 "Matt"** — POSSIBLE Matt Hardy (Mokk Gnarly), first name only.
- **charId 453 "Jay"** — POSSIBLE Jay-Z / Shawn Carter (Kray-Z), first name only.
- **charId 969 "Piper"** — Roddy Piper or Piper Niven, unresolvable from the
  data in hand.
- **Short-name persona groups** (adam, ava, nick, bobby, eric, jerry, john,
  marshall, hector, cindy, dolores, justine, red, sammi, stacy, william,
  stephanie, shawn, randy, seth, bray) — full names hidden in ENG.sdb.

## Data corrections this wave found

1. **CAS templates: 100/200 have movesets, not all 200.** The wave-1
   inventory pass reported all 200 with movesets; the audit's join against
   the moveset roster and the inventory's own flag both confirm 100.
2. **Abyss + Khali coverage is pre-split.** Coverage maps both to "Titan";
   Mars split them from The Titan (Crevice) on 2026-11-21. Corrected.
3. **Foley coverage conflates the man with the persona.** Coverage maps Mick
   Foley (144) to "Jack Slade"; Jack Slade is Cactus Jack (245). Corrected.
4. **Vader's coverage entry is empty.** STOCK verdict with no book character;
   filled from the Mars-confirmed canon name (Mammoth).
5. **charId 1343 had two coverage entries; one was dropped.** The coverage
   inversion kept only the last (Jericho); the audit keeps both (Benoit +
   Jericho) via `coverage_extra`. Same fix applied to JBL (114, two STOCK
   entries for the same person).
6. **11 same-person pairs were ungrouped.** The inventory's persona groups
   only catch name-similar personas; renamed personas (Mankind, Razor Ramon,
   Rocky Maivia, X-Pac, The Fiend, The Demon, Big Evil, Jean Paul Levesque,
   nWo Hogan, Piper 98, Triple H Wm30) slipped through. All 11 are now
   grouped with explicit overrides in the builder script.
7. **Profiles: 921, not 922.** The PR #234 counts dict says 922; the entries
   themselves count 921, matching the coverage doc headline.

## Wave 2 — what unlocks the rest

1. **Tier 4 CAKs (894 models).** bf51/bf52/bf56/bf57/bf60/bf61/bf80/bf90/bf100
   via the Oracle disk expansion + DODI repack, or the pre-extracted hunt
   (2K26 content already decrypted online). When a CAK lands, re-run the
   audit: model statuses flip from TIER-4 to IN-HAND, .mcd paths attach to
   entries, and the who-can-be-who mapping gains attire-level detail.
2. **SDB charId name join.** PR #227 decoded 714,104 strings from 12.sdb but
   the charId join is open. Joining names to the 278 first-name-only + 401
   unnamed slots resolves identities, confirms the short-name groups (Adam /
   Ava / Nick), and settles the 1343 / 1097 / 453 / 969 ambiguities.
3. **Depot drift.** The depot now holds 15 CAKs vs v1.06's 14 — wave 2 should
   catalog the 15th and check for new charIds/models.
4. **System slots (65528–65534).** Purpose unknown; investigate when the
   engine-side tables are in hand.
5. **Alexa Bliss (620) + Iyo Sky (814) provenance.** IN-HAND but no .mcd in
   bf01's catalog — pin down their source CAK.

## How to extend this audit (handoff)

The builder is `build_audit.py` in the audit workdir
(`~/workspace/bannon-2k26-model-audit/`), with inputs in `inputs/` and
analysis in `output/`. To run wave 2:

1. Drop the new CAK catalogs into `inputs/` (same shape as the bf01 catalog:
   JSON with file paths) and re-run `analyze_catalogs.py` to refresh
   `output/catalog_analysis.json`.
2. If the SDB name join lands, add a `names.json` (charId → full name) input
   and join it in the entry-building loop — identity_status flips from
   FIRST_NAME_ONLY/UNNAMED to NAMED, and the persona overrides in
   `PERSONA_OVERRIDES` / `CANON_OVERRIDES` should be re-checked against the
   joined names (some overrides may become redundant; none should be deleted
   without checking).
3. Re-run `build_audit.py`. It re-derives everything: categories, persona
   groups (inventory groups + `PERSONA_OVERRIDES`), proposed uses, numbering
   (contiguous from 482 — the script asserts this), and the summary.
4. Numbering rule: proposed Bannon numbers start at 482 (after the 481 canon
   list), assigned in charId order to NEW_CHARACTER + REFEREE +
   BACKGROUND_STAFF only. Persona attires, canon/existing characters, and
   non-person slots get NO number. If a wave-2 input changes an entry's use,
   numbers shift — the JSON is the source of truth, not this doc.
5. Regenerate this doc with `gen_doc.py` (tables come from the JSON) and open
   a new PR vs `muse/web-upgrade` with the updated JSON + doc. All three
   deliverables are new files — no base conflicts.
6. Canon-name rule (standing): the audit NEVER assigns canon names. Overrides
   in the builder (`CANON_OVERRIDES`, `PERSONA_OVERRIDES`, `NOTES`) may only
   encode Mars-confirmed facts, each with a source note. A guess goes in the
   doc's Ambiguous section, never in an override.

## Caveats

- Snapshot is 2K26 v1.06 (FitGirl). The depot now has 15 CAKs vs v1.06's 14.
- The SDB charId name join is OPEN — 679 charIds (278 first-name-only + 401
  unnamed) lack a confirmed full name. Identity reads in this doc marked
  "strong read" or "probably" are unconfirmed until the join lands.
- `book_persons.json` (168 book persons) is vintage pre-#334; book-status
  citations from it may be stale.
- `model_sources.json` was fetched from `muse/web-upgrade` at wave-1 build
  time; the branch moves fast — re-fetch at wave-2 build time.
- Moveset files (`movesets/2k26/<id>_unknown.json`) are per-charId data
  tables, not verified in-game movesets; the verified-moveset index
  (`moveset_2k26_index.json`) covers only the wired characters.

## Sources

- PR #234 stock audit: `inventory.json` (936 charIds), `coverage.json` (569
  needed people), `stock_table.json`, `2K26_STOCK_COVERAGE.md`.
- bf01/bf02/bf50 catalogs (FitGirl unpack).
- `mapping_481.json` (481 canon list), `book_persons.json` (168 book persons).
- `model_sources.json` @ `muse/web-upgrade` (219 wired characters).
- `moveset_2k26_index.json`, `assets/moves/moveset-2k26/roster-2k26.json`
  (673 moveset files), `moveset26_slot-map.json`, `moveset26_gaps.md`.
- PR #227 SDB name pass (12.sdb, 714,104 strings; charId join open).
- `~/workspace/bannon-fenix-stock/FENIX_SEARCH.md` (Rey Fenix model-negative
  verification).
