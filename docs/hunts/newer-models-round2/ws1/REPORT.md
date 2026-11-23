# Workstream 1 — Older 2K Stock Survey (Round-2 Newer-Models Hunt)

**Date:** 2026-11-22 · **Workdir:** `~/workspace/newer-models-round2/ws1/`
**Deliverable:** `older-2k-stock.csv` (209 rows, one per wrestler from round 1)
**Scope:** WWE 2K19 / 2K20 / 2K22 / 2K23 / 2K24 / 2K25 **official stock** — base roster
plus all official DLC packs (a DLC appearance still means a real model exists in that
game's files). Community mods / CAWs do NOT count here (that's round 1 / workstream 3).

## Headline result

**0 of the 112 wrestlers round 1 called "nothing newer anywhere" appear in ANY
older WWE 2K game's stock roster.** Round 1's verdict on the 112 stands for the
2K19–2K25 era: Mars's pushback ("some of them were actually IN a 2K game") does
not hold for the 112 — but it DOES hold for wrestlers round 1 already had covered
another way (see notable finds).

| Title | Of the 112 with stock appearance | Of all 209 |
|---|---|---|
| 2K19 | 0 | 4 |
| 2K20 | 0 | 2 |
| 2K22 | 0 | 4 |
| 2K23 | 0 | 4 |
| 2K24 | 0 | 6 |
| 2K25 | 0 | 7 |
| **Any older-2K title** | **0** | **8 rows / 7 distinct people** |

## Notable finds (all outside the 112)

These 7 people (8 rows — Muta/Mutoh are one person with two round-1 rows) have
older-2K stock models. Every one of them was already covered in round 1 by a mod
or by 2K26 stock, so these are **extra/older official models**, not new rescues:

1. **Shinsuke Nakamura — all six titles, base roster every time.** The most
   complete older-2K coverage of anyone in the 209. 2K26 charId 630.
2. **AKIRA (Akira Tozawa) — all six titles, base roster every time.**
   2K26 charId 707.
3. **Vader — 2K19 base, 2K22 DLC (Most Wanted Pack), 2K23/2K24/2K25 base.**
   Absent only from 2K20. charId 337 — confirmed identical in the 2K22 community
   slot-ID sheet and in 2K26, i.e. the ID numbering is stable 2K22→2K26.
   Relevant to the Vader 2004-gear build: the 2K19 model is the oldest official
   Vader in this era.
4. **Jamal (= Umaga, Eddie Fatu) — 2K22 DLC (Banzai Pack), 2K23/2K24/2K25 base.**
   Absent from 2K19/2K20. 2K26 charId 1301.
5. **Great Muta / Keiji Mutoh — 2K24 DLC (WCW Pack, Nov 13 2024) + 2K25 base.**
   Round 1 knew Muta only from 2K26 stock (charId 1117); the WCW Pack is his
   WWE-games debut ("Japanese wrestling icon Great Muta in a WWE game? Oh yes" —
   GamesRadar). Caveat: the model is the **painted Muta persona**; there is no
   unpainted Keiji Mutoh model in any of these titles.
6. **D-Lo Brown — 2K25 DLC only (Attitude Era Superstars Pack, Sep 17 2025).**
   Absent from the 2K25 base roster and every earlier title. 2K26 charId 1328.
7. **KENTA (= Hideo Itami) — 2K19 base ONLY.** Released by WWE Feb 2019, so he
   misses 2K20 onward. This is the only older-2K stock appearance round 1 did
   not already know about via 2K26 stock — and it's a WWE-era Itami model, not
   a NOAH KENTA model. charId unknown (not in 2K26 stock).

## The 112, checked individually

Every plausible candidate among the 112 was checked by name/alias against all
six complete rosters (base + DLC). All absent:

- **Johnny Ace** (John Laurinaitis), **Giant Kimala** (Kamala),
  **Mike Barton** (Bart Gunn), **Scorpio** (2 Cold Scorpio), **Steve Corino**,
  **Gigantes** (Giant Gonzalez), **Masa Saito** (Mr. Saito), **Stan Hansen**,
  **Josh Barnett**, **Kendo Kashin**, **Gary Albright**, **George Hines**,
  **Tom Howard**, **Taiyo Kea** — none in any 2K19–2K25 roster or DLC pack.
- **Naofumi Yamamoto** (Yoshi Tatsu) — left WWE in 2014, before 2K19; absent
  from all six.
- **Kaiser** — KoC2 Kaiser is NOT Ludwig Kaiser. Ludwig Kaiser IS in the
  2K23/2K24/2K25 base rosters, but he is Marcel Barthel, a different person.
  (In 2K22 he appears under his old name, Marcel Barthel.)
- The remaining ~90 are Japanese puroresu wrestlers with no WWE/WCW tenure in
  the 2K era (Tenryu, Akiyama, Taue, Hase, Hansen, etc.) — absent, as expected.
- The 43 game-originals (trainees, Makai #1/#2, SHOGUN, etc.) have no real
  counterpart and cannot appear in a WWE game; marked N with a note.

## False-positive traps avoided

- **KENTA vs Kenta Kobashi** — different people. KENTA (Itami) IS in 2K19;
  Kobashi is in no 2K title.
- **Great Muta vs Keiji Mutoh** — SAME person, one model (painted Muta).
  Counted once in the "7 distinct people" figure.
- **KoC2 Kaiser vs Ludwig Kaiser** — different people (above).
- **Black Tiger vs Eddie Guerrero** — Guerrero is in all six titles, but as
  Eddie Guerrero, never as Black Tiger. No Black Tiger persona model in 2K stock.
- **Power Warrior = Kensuke Sasaki** — same person, N everywhere.
- **Jamal = Umaga** — same person (Eddie Fatu); matched under the Umaga name.
- **AKIRA = Akira Tozawa** — matched under Tozawa.
- Names that ARE in these rosters but are NOT in the 209 (so not counted):
  Rikishi, Yokozuna, Rick/Scott Steiner, Terry Funk, DDP, Iron Sheik, Bull
  Nakano, New Jack, Abyss, Kushida. Terry Funk (2K24 ECW Punk Pack DLC,
  2K25 base) is the closest near-miss — he is not in the KoC2/VPW2 209.

## Method

1. Pulled the complete base roster for each title from a full-list source and
   read every name (not a snippet): 2K19 GameReactor (191 chars), 2K20
   Sports Illustrated (~200), 2K22 Wccftech (168), 2K23 OutsiderGaming (200,
   numbered), 2K24 WhatCulture (200+), 2K25 Fightful (300+).
2. Pulled every DLC pack's contents for all six titles (2K19: Rising Stars +
   Titans; 2K20: four 2K20 Originals packs — all fictional variants of existing
   roster members, zero new real wrestlers; 2K22: Banzai / Most Wanted /
   Stand Back / Clowning Around / Whole Dam; 2K23: Steiner Row / Pretty Sweet /
   Race to NXT / Revel with Wyatt / Bad News U; 2K24: ECW Punk / Post Malone &
   Friends / Pat McAfee / Global Superstars / WCW; 2K25: New Wave / Dunk &
   Destruction / Fearless / WrestleMania 41 / Attitude Era / Farewell Tour /
   Saturday Night's Main Event) plus pre-order/edition bonuses
   (2K19 Wooooo!/Ronda&Rey, 2K20 Chyna/Hogan/Mankind, 2K22 nWo 4-Life,
   2K23 Ruthless Aggression, 2K24 Nightmare Family, 2K25 Wyatt Sicks).
   None of the edition-bonus names are in the 209.
3. Matched all 209 names + known aliases (ring names, WWE names) against the
   combined lists; every hit was confirmed in the source text.
4. Checked existing data before re-researching: round-1 `stock535.json`
   (2K26 charIds) reused for the charId column; `WWE-2k-repo` root checked via
   GitHub — contains only `2k26-raw/` + README, no older-game roster data;
   Bannon repo code-searched for 2K19 roster data — no stock roster files
   surfaced (only a modded-CAW slot list reference and an acquisition doc).
   Workspace searched for roster/charId files — only 2K26 data exists locally.

## charIds

- Where a hit is also in 2K26 stock, the CSV gives the 2K26 charId from round 1
  (Nakamura 630, Tozawa 707, Vader 337, Jamal/Umaga 1301, Muta 1117,
  D-Lo 1328), labeled as such.
- Vader 337 is independently confirmed for 2K22 in the community
  "WWE2K22 Character slot ID's" sheet — evidence the numbering is stable
  2K22→2K26, but only Vader was directly verified for 2K22 (the sheet fetch
  returned only its first 100 rows).
- KENTA/Hideo Itami's 2K19 charId is **unknown** (not in 2K26 stock; no
  citable 2K19 charId list was pulled). Marked unknown, not guessed.
- No charIds are asserted for 2K19/2K20/2K23/2K24/2K25 beyond the labeled
  2K26 cross-references.

## Sources (full roster lists)

- 2K19 base: https://www.gamereactor.eu/wwe-2k19s-complete-roster-unveiled/
- 2K19 DLC: https://www.gamesradar.com/wwe-2k19-dlc-guide/
- 2K20 base: https://www.si.com/wrestling/2019/10/10/wwe-2k20-full-roster-list
- 2K20 DLC: https://www.gamesradar.com/wwe-2k20-dlc-guide/
- 2K22 base: https://wccftech.com/wwe-2k22-roster-list-ratings-released-wrestlers-list/
- 2K22 DLC: https://cultaholic.com/posts/wwe-2k22-dlc-wrestlers-revealed
- 2K23 base: https://outsidergaming.com/wwe-2k23-ratings-and-roster-reveal/
- 2K23 DLC: https://www.gamespot.com/articles/wwe-2k23-dlc-includes-legends-nxt-stars-bray-wyatt-and-zeus-from-no-holds-barred/1100-6512062/
- 2K24 base: https://www.whatculture.com/gaming/full-roster-revealed-for-wwe-2k24-vince-mcmahon-brock-lesnar-absent
- 2K24 DLC: https://newsroom.2k.com/news/wwer-2k24-dlc-to-include-cm-punk-pat-mcafee-post-malone-jade-cargill-iron-sheik-and-more
- 2K25 base: https://www.fightful.com/wrestling/wwe-2k25-roster-revealed/
- 2K25 DLC: https://www.gamesradar.com/games/wwe-2k/wwe-2k25-dlc-season-pass/
- 2K22 slot IDs: https://docs.google.com/spreadsheets/d/1t2UK5qzkw8qqJhV1ZD7U61VYCJThjswcxw4c4YJH3I4/

## Caveats

- "Stock" here = base roster + official DLC + pre-order/edition bonuses.
  MyFaction-only cards and NPC managers (e.g. William Regal as a 2K24 manager)
  were not counted as stock appearances; no 209 member appears only in those.
- Roster lists were taken from the cited full-list articles (all reproducing
  2K's official reveals) and cross-checked across multiple outlets where a hit
  was at stake. A name absent from all of them is reported N, not "unknown" —
  the lists are complete for their titles.
- This workstream did not download any game files and made no repo changes.
