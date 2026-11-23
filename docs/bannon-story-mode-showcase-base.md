# Story Mode base = ALL WWE Showcase modes, pulled exactly, then reskinned with Bannon stuff

Date: 2026-11-22. Owner direction: go through all the books in the TXTs again and count
all the matches; WWE 2K26 has 21 matches. Go through all the Showcase modes — pull
all the files from their modes exactly how they are, then replace the little cut
scenes / little movies, replace their RTRs with our models, have all their RTRs and
motions but tweak them, get everything from their games as the base, the whole
Showcase from all those Showcases, to match as many matches as we need that our
books have. Get all of their stuff in almost exactly from the 2K games, then tweak
it by replacing the people in the matches, replacing what happens in the real-time
renders (the animations), starting with the real-time renders, then replace all the
little in-between movies and cut scenes, replace all the little menu images — but
set up just like the menus. All exactly the same as all the WWE 2K games, but
replaced with our stuff.

**Yes — that is exactly what this plan does. Read §0 first: one hard fact changes
how much of it can be done today.**

---

## 0. The hard fact (say it plainly, do not paper over it)

**The TXT grep in §1 could NOT be run, because no OTTR `.txt` book file is on
disk in this workspace.** Verified by `find` across `~/workspace`, `~/memory` and
`~`: the only `.txt` files are Western Heart research copies and lane notes.
The Bannon repo (`mhvnsnt/Bannon`, private) is not checked out here, and raw/API
fetch returns 404 unauthenticated (see `bannon-decisions-clarified.md`). The
book counts below are therefore the **summary floor again — 27 named entries,
≥34 playable matches** — with the exact TXT list, the exact grep, and the exact
step to get the TXTs in §1. **Do not quote 34 as the true total. It is the
floor. The true total comes from the grep, and the grep will find more** — Book 1
alone is 23 chapters and the summary names only 3 matches, and Book 4's own
rule says every show, even a weekly, is a full-card broadcast with low/mid/high
card matches, openers, promos and backstage segments. Those undercard matches
are in the TXTs and are not in any summary.

**The second hard fact: only ONE of the five Showcase modes' files is in hand.**
WWE 2K26 "Punked" — 89 files, 56 distinct (`PNK000/PNK010/PNK020…` +
`ShowcaseMaster` + `ShowcaseModeConfig`), values MISSING, subtitles MISSING
(`Subtitle_Showcase.jsfb` 17 KB, bf01). **No 2K22, 2K23, 2K24 or 2K25 game
files are in hand** — no copies in `~/workspace`, no copies in the repo, no
copies in `bannon-mods/`. What §2 gives for those four modes is their
**verified structure from public guides** (match lists, objectives, Slingshot,
Relive/Change/Create, menus, unlocks) — enough to build the replacement map
and the chapter schema, but NOT the files themselves. Pulling their files
exactly, the way the owner asked, needs one of these, in order:

1. **Own the games on PC (Steam) and extract them** — 2K22/2K23/2K24/2K25
   each ship their Showcase as data files like 2K26's `PNK###` chapters.
   Extract with the same tooling used for 2K26 (Aurora CAK Foundry /
   `jsfb` tooling on the VM). This is the clean route: the files are the
   base, exactly as they are.
2. **Community / modding sources** — the same modding community that gave
   Bannon the 37 `.arenaprofile` files and the 2K19 Essential Pack
   (2KLive Genesis). Ask there for Showcase chapter data, not for a
   download of a whole game.
3. **Rebuild from the guides** — if 1 and 2 fail, the chapter schema in
   `bannon-story-mode-objectives-count.md` §3b IS the rebuilt base: one file
   per chapter, objectives, RTR cutscene slots, unlocks. It is a rebuild,
   not a pull, and must be labelled as such.

**What this file does today:** §1 = the TXT count (floor + exact grep),
§2 = the full Showcase base from all five modes (match lists verified
2026-11-22 from 2K press releases + guides, §6), §3 = what each mode
contributes structurally, §4 = the replacement map — every book match
(≥34) assigned to a base Showcase chapter slot, with exactly what gets
replaced per chapter. §5 = build order.

---

## 1. TXT grep / count — all the books, all the matches

### 1a. The TXT files to grep (in order — preface first, then Book 1 → last book)

No preface file is named in any accessible source. The list below is the
complete inventory as documented in `bannon-ottr-promotions-arenas.md` §1
(canon summaries `canon/00`–`canon/06`) and `bannon-story-mode.md` §2–§3.
Filenames with "…" are truncated in the sources — the grep step must confirm
the exact filename on disk before counting from it.

| # | File (as documented) | Lines | Canon summary |
|---|---|---|---|
| P1 | **Preface files before Book 1 — UNKNOWN** (cast file, world-builder file, any prologue/intro `.txt`) | ? | `canon/00_cast_and_world.md` exists as a summary |
| 1 | `Off The Top Rope_ Life In Limbo Book 1.txt` | ~2,675 (Ch. 1–23) | `canon/01_book1_life_in_limbo.md` |
| 2 | `Off The Top Rope Book 2_ ... .txt` (exact name TBD on disk) | 2,164 | `canon/02_book2_structural_collapse.md` |
| 3 | `Off The Top Rope Book 3_ ... .txt` (exact name TBD) | 2,966 + 769 final chapters | `canon/03_book3_war_of_warped_corruption.md` |
| 4 | `Off The Top Rope Book 4_ Core Unlocked.txt` + `pt 2.txt` | ? | `canon/04_book4_core_unlocked.md` |
| 5 | `Book 5_ Level 99.txt` (1,912) + `(1)` variant (8,421) + `Pt. 2.txt` (5,783) | 16,116 total across 3 files | `canon/05a` + `canon/05b` |
| 6 | `Book 6_ Kayfabe Is Real ... .txt` Pt 1 (1,037, **incomplete — ends Ch. 7, "Chapter 8" teaser never written**) + Pt 2 (3,083) | 4,120 | `canon/06_book6_kayfabe_is_real.md` |
| 7 | **Book 7 — 259-line file, filename/title unknown**, read in full 2026-11-20 (Curtis Bowe "feral butcher", Nikolai Petrenko) | 259 | **none** |

**Total lines to grep: ~30,000+** (2,675 + 2,164 + 3,735 + ? + 16,116 + 4,120 + 259).

### 1b. Exact step to get the TXTs (no owner action — VM / checkout)

1. On a git-authed machine: `git clone` / checkout `mhvnsnt/Bannon`
   (or pull the books folder from the owner's Drive copy — whichever holds
   the `.txt` files; the repo's `start-autonomous-agent.ts` lists 12 Book
   and Lore files, Book 7 not among them, so check Drive too).
2. List every `.txt` in the books folder, in reading order, preface first.
   Confirm each filename above (especially the "…" ones and Book 7's).
3. Run the grep in §1c. Fill the table in §1d with **file + line per match**.
   Anything the grep does not return stays GAP — do not invent it.

### 1c. The grep (run verbatim on the TXT folder)

```bash
# 1. Inventory — every .txt, in order, with line counts
find . -iname '*.txt' -exec wc -l {} + | sort

# 2. Match-bearing lines — chapter headers + match/stipulation words
grep -n -i -E 'chapter [0-9]+|match|vs\.? |versus|championship|tournament|war ?games|gauntlet|ladder|tlc|scaffold|i quit|loser leaves|fatal|triple threat|tag team|six-man|battle royal|rumble|crane|no-rules|mud-war|annihilation|isolation|limbo' \
  *.txt > story-mode-grep.txt

# 3. Per-file match count (first pass — human-verify every hit; a "match"
#    is a match that actually happens, not a mention, a promo, or a debate)
grep -c -i -E 'match' *.txt
```

**Counting rules (so the number is honest):**
- A match counts when two or more people actually fight it in the book —
  in the ring, on a crane, on a scaffold, in the mud. A promo, a debate
  (Book 6 First Presidential Debate), a challenge, or a match that is only
  talked about does **not** count as a match — it becomes a cutscene-only
  chapter.
- A tournament counts as **one chapter per match in it**, not one chapter
  for the tournament (Babel = 7, Labyrinth = 7, King of the Pit = every
  round the TXT names, Ascension = every round the TXT names, THE CRASH =
  the War Games itself + each named match inside it).
- A multi-man match (Triple Threat, Fatal 4-Way, 50-person War Games)
  counts as **one match, one chapter file** — but with a playable path per
  participant (see `bannon-story-mode-objectives-count.md` §3b).
- A preface file with no match becomes a **cutscene-only prologue chapter**,
  not a skipped file.

### 1d. The count today (summary floor — the grep will raise it)

| Book | Named entries | Expanded playable floor | What is in it (summary-named; source: `bannon-story-mode.md` §2–§3) |
|---|---|---|---|
| Preface (before Bk 1) | 0 | **0** | No preface file named. TXT list step. |
| Book 1 — Life In Limbo (Ch. 1–23) | 3 | **3** | B1-M1 Life in Limbo Match (Bannon vs Jackboy/Stick-Up, rules GAP); B1-M2 I Quit — The Purity of Pain (Bannon vs Grixf); B1-M3 Triple Threat, AWE World Heavyweight Championship (Bannon vs Zenith vs Cold Frost). |
| Book 2 — Structural Collapse / Tower of Babel | 4 | **≥10** | Ascension Tournament (≥1, field GAP); 1h45m crane match (Zero Point dies on rebar — owner Q, do not build as a playable win yet); Seven-stage Tower of Babel Tournament = **7 matches** (Fatal 4-Way stage: Bannon vs Atlas, El Toro, Rey Fuego); TLC Scaffold Match atop the Tower (Bannon vs "The Executioner" Cain Elias). |
| Book 3 — War of Warped Corruption | 5 | **5** | Corporate Elite Six-Man; NWC Tag Match of Isolation (rules GAP); Archives Annihilation (Bannon vs The Vandal); Final Test of Loyalty, Loser-Leaves-JPCW-Forever (Bannon vs Stick-Up); "Architect vs. Nihilist" (Bannon vs Mr. Zero Point — founds The Core). |
| Book 4 — Core Unlocked | 8 | **8** | 7 Labyrinth gatekeeper matches (4 named Masterpiece: Minotaur, Radiant Child, Starry Knight, Surrealist — 4-vs-7 problem, per-layer GAP); 50-person War Games Tournament Turmoil, Tower roof, two rings, one cage (team split/entry/win GAP; sim-first). |
| Book 5 — Level 99 | 4 | **≥6** | THE CRASH War Games for the Admin Keys (≥3: War Games itself + Finxsse beats Zero Point in a ladder match + Iida beats Saito; Jager silenced by Mute Strike); King of the Pit tournament, Cooling Tower (finals only named: Triple X vs Finxsse, Pt 2 Ch. 58 — earlier rounds GAP); Battle of the Banyan (participants GAP); Ch. 100 "The Last Bell & The Kayfabe Protocol" (Bannon pins Commander John Ford with the One-Winged Angel, no-rules mud-war). |
| Book 6 — Kayfabe Is Real | 3 | **2** | Temple tag (Shinobi + Stick-Up vs Vato and Razor); Banyan Ring main event (Finxsse vs Hall Nighter); Elias Brothers double chokeslams (a spot/promo, 0 matches — do not build as a match unless the TXT says it is one). First Presidential Debate = promo chapter, not a match. |
| Book 7 — title unknown | 0 | **0** | 259-line file, no matches named. Locate the file first. Owner: if there is no Book 7, there is no Book 7. |
| **TOTAL** | **27** | **≥34** | **Floor only. True total = the TXT grep.** |

**Why the true total will be much higher than 34:** Book 1 has 23 chapters
and 3 named matches. Book 4's full-card rule means every show in every book
has low/mid/high-card matches the summaries never mention. Book 5's King of
the Pit is a whole tournament whose earlier rounds are unnamed. At even one
match every two chapters across ~30,000 lines, the true total is in the
**60–100+** range — which is why the base in §2 needs all five Showcase
modes (88 slots), not just 2K26's 21.

---

## 2. The base — ALL WWE Showcase modes, pulled exactly (what is in hand, what is not)

### 2a. The five modes at a glance

| Game | Showcase | Core matches | In hand? | Base chapter files |
|---|---|---|---|---|
| WWE 2K22 | Rey Mysterio | **12** (11 + 1 bonus tag) | **NO — not in hand** | Rebuild from guides (§2b) or extract from a 2K22 install (§0, step 1) |
| WWE 2K23 | John Cena — "Never Give Up" | **14 + 3 bonus = 17** | **NO — not in hand** | Rebuild from guides (§2c) or extract |
| WWE 2K24 | Forty Years of WrestleMania — Showcase of the Immortals | **21** | **NO — not in hand** | Rebuild from guides (§2d) or extract |
| WWE 2K25 | The Bloodline's Dynasty | **17** (5 Relive + 6 Change + 5 Create + 1 bonus) | **NO — not in hand** | Rebuild from guides (§2e) or extract |
| WWE 2K26 | CM Punk — "Punked" | **21** (10 historical + 11 What-If / Fantasy) + Gauntlet | **YES — 89 files, 56 distinct, values MISSING, subtitles MISSING** | `PNK000/PNK010…` + `ShowcaseMaster` + `ShowcaseModeConfig` (§2f) |
| **Total** | | **85 core, 88 total slots** (85 + 2K23's 3 bonus; 2K22's 12 and 2K25's 17 already include their bonus matches) | **1 of 5 in hand** | |

**Head-to-head:** books floor 34 vs 2K26 alone 21 (books already +13);
books floor 34 vs all five 85 (~40%). After the TXT grep the books will
very likely pass 85 — which is why §4 also uses the spare base slots for
undercard matches, bonus matches, and gauntlet chains, and why the chapter
schema is built to take **more chapters than any one Showcase ever had**.

### 2b. WWE 2K22 — Rey Mysterio (12 matches)

Structure: one star's career, chronological, 1997 → 2020. Objectives
10–15 per match (the most objectives of any Showcase). Gameplay chopped up
with **real match footage + Rey interview clips** spliced between objectives.
Bonus match (tag, Rey & Dominik vs Rollins & Murphy, Payback 2020) unlocks
**only after completing all objectives in the other 11 matches** — the
gate Bannon copies for its bonus chapters.

Match list (verified: RealSport101, Gamepur, Dexerto, Sirus Gaming):
1. Rey Mysterio Jr. vs Eddie Guerrero — WCW Halloween Havoc 1997 (Title vs Mask)
2. Rey Mysterio vs Eddie Guerrero — WrestleMania 21 (2005)
3. Rey Mysterio vs Shawn Michaels — Raw 2005 (Eddie Tribute Show)
4. Rey Mysterio vs JBL — Judgment Day 2006 (World Heavyweight Championship)
5. Rey Mysterio vs Kane — Cyber Sunday 2008
6. Rey Mysterio vs Dolph Ziggler — SummerSlam 2009 (Intercontinental Championship)
7. Rey Mysterio vs Batista — SmackDown 2009 (#1 Contender's)
8. Rey Mysterio vs The Undertaker — Royal Rumble 2010 (World Heavyweight Championship)
9. Rey Mysterio vs The Miz — Raw 2011 (WWE Championship Tournament Final)
10. Rey Mysterio vs Samoa Joe — Raw 2019
11. Rey Mysterio vs Gran Metalik — Raw 2019
12. **BONUS:** Rey & Dominik Mysterio vs Seth Rollins & Murphy — Payback 2020 (tag)

What Bannon takes from 2K22: the 12-match chronological arc; the
**objectives-gate the bonus match** rule; match rewards (win = arena /
title) vs objective rewards (all objectives = superstar / attire);
interview-clip narration → Bannon's book-narration cutscenes.

### 2c. WWE 2K23 — John Cena, "Never Give Up" (14 + 3 bonus = 17)

Structure: **you do NOT play Cena — you play his opponents, in the 14
matches he actually lost.** This is the closest WWE ever got to the owner's
pick-a-character / loser-path idea, and it is the precedent for it. Not
chronological — narrated by Cena. Objectives per match: specific moves
(front light grapples, Hammer Throw, German suplexes, Ankle Lock finisher…),
damage targets, reversals.

Match list (verified: Sirus Gaming, Twinfinite, GamingBolt, Prima Games):
1. Rob Van Dam vs John Cena — ECW One Night Stand 2006
2. Kurt Angle vs John Cena — SmackDown, June 27 2002 (Cena's debut)
3. The Undertaker vs John Cena — Vengeance 2003
4. The Undertaker vs John Cena — WrestleMania 34 (2018)
5. Triple H vs John Cena — Night of Champions 2008
6. AJ Styles vs John Cena — SummerSlam 2016
7. Edge vs John Cena — New Year's Revolution 2006
8. Edge vs John Cena — SummerSlam 2006
9. Brock Lesnar vs John Cena — Backlash 2003
10. Brock Lesnar vs John Cena — SummerSlam 2014
11. Batista vs John Cena — SummerSlam 2008
12. Randy Orton vs John Cena — Hell in a Cell 2009
13. The Rock vs John Cena — WrestleMania 28 (2012)
14. Roman Reigns vs John Cena — SummerSlam 2021

Bonus matches:
15. **"The Choice"** — you pick Cena's opponent; Cena hits the AA and pins
    you 1-2-3 no matter what (a scripted loss — the troll match).
16. **"Didn't See That Coming"** — you pick your wrestler vs invisible
    "Super Cena" (100 overall, floating gear); win = unlock Super Cena.
17. **"Council of the Legends"** — you ARE Cena in a Fatal 4-Way
    elimination at WrestleMania vs Bruno Sammartino, "Stone Cold" Steve
    Austin, 80s Hulk Hogan; pin all three.

What Bannon takes from 2K23: **play-the-opponent as the core idea** —
generalised to "play EITHER side, every match" (see
`bannon-story-mode-objectives-count.md` §3); the Change-History shape
(loser wins, story continues); the "pick your opponent" bonus match;
the Fatal 4-Way elimination base (used for B2 Babel's Fatal 4-Way stage
and B1-M3's Triple Threat, §4).

### 2d. WWE 2K24 — Forty Years of WrestleMania, Showcase of the Immortals (21)

Structure: 21 WrestleMania matches across five decades, one star per
match (you play many different wrestlers, not one). **Slingshot
Technology** — the game's signature: gameplay seamlessly morphs into
real-life footage and back again, mid-match, at the exact spot. Hosts /
narration: the matches themselves, with Corey Graves-style presentation.
Unlocks per match: arena, superstar, attire, title.

Match list (verified: 2K press release via Cageside Seats, Michael Cavacini):
1. Ricky Steamboat vs Randy Savage — WrestleMania III (Intercontinental)
2. Hulk Hogan vs Andre the Giant — WrestleMania III (World Heavyweight)
3. Rick Rude vs Ultimate Warrior — WrestleMania V (Intercontinental)
4. Hulk Hogan vs Randy Savage — WrestleMania V (World Heavyweight)
5. Ultimate Warrior vs Hulk Hogan — WrestleMania VI
6. Bret Hart vs Roddy Piper — WrestleMania VII (Intercontinental)
7. Razor Ramon vs Shawn Michaels — WrestleMania X (Ladder)
8. Bret Hart vs "Stone Cold" Steve Austin — WrestleMania 13 (Submission)
9. "Stone Cold" Steve Austin vs The Rock — WrestleMania X-Seven (No DQ)
10. Eddie Guerrero vs Kurt Angle — WrestleMania XX
11. Kurt Angle vs Shawn Michaels — WrestleMania 21
12. The Undertaker vs Shawn Michaels — WrestleMania 25
13. Brock Lesnar vs The Undertaker — WrestleMania XXX (Streak ends)
14. Randy Orton vs Seth Rollins — WrestleMania 31
15. Brock Lesnar vs Roman Reigns — WrestleMania 31
16. Becky Lynch vs Ronda Rousey vs Charlotte Flair — WrestleMania 35 (Triple Threat)
17. "The Fiend" Bray Wyatt vs John Cena — WrestleMania 36 (Firefly Funhouse)
18. Bianca Belair vs Sasha Banks — WrestleMania 37
19. Rhea Ripley vs Charlotte Flair — WrestleMania 39 (SmackDown Women's)
20. Bianca Belair vs Asuka — WrestleMania 39 (Raw Women's)
21. Roman Reigns vs Cody Rhodes — WrestleMania 39 (Undisputed Universal)

What Bannon takes from 2K24: **Slingshot** — Bannon has no real footage of
its own story, so its Slingshot is **RTR gameplay ↔ book-text / comic-panel
cutscene**, hard-cut at the exact spot (see §3); the multi-star structure
(you play a different wrestler each chapter — the precedent for Bannon's
pick-a-character); the Ladder base (Razor vs Shawn, #7) for B5's ladder
match inside THE CRASH; the No-DQ base (#9) for B5-M4's no-rules mud-war;
the Triple Threat base (#16) for B1-M3.

### 2e. WWE 2K25 — The Bloodline's Dynasty (17)

Structure: **three categories in one mode** — Relive History (5), Change
History (6), Create History (5), + 1 bonus = 17. Host: Paul Heyman.
This is the only Showcase that formally splits "what happened" from
"change what happened" from "dream match" — Bannon copies the split
exactly, then adds the pick-a-character rule on top of all three.

Match list (verified: 2K newsroom, GameSpot, PSU, VGC — 15 revealed
pre-launch, 16 named in the final list + 1 bonus):
- **Relive History (5):** Yokozuna w/ Mr. Fuji vs Hulk Hogan — King of
  the Ring '93; Rocky Maivia vs Hunter Hearst Helmsley — Raw, Feb 13 1997;
  Nia Jax vs Lyra Valkyria — Queen of the Ring '24; The Usos vs The New
  Day w/ Big E — Hell in a Cell '17; Solo Sikoa vs Carmelo Hayes
  w/ Trick Williams — NXT, Sep 13 2022.
- **Change History (6):** The Headshrinkers (Samu & Fatu) vs The Steiner
  Bros — WrestleMania IX; Rikishi vs "Stone Cold" Steve Austin — No Mercy
  2000; Umaga w/ Armando Estrada vs John Cena — New Year's Revolution
  2007; Tamina vs Natalya vs Carmella vs Charlotte Flair vs Becky Lynch
  — Money in the Bank '17 (5-way); Naomi vs Bayley — Super ShowDown '20;
  Roman Reigns vs Seth Rollins — Royal Rumble '22.
- **Create History (5):** "High Chief" Peter Maivia vs George "The Animal"
  Steele; 3 Minute Warning vs AOP w/ Paul Ellering; The Wild Samoans (Afa
  & Sika) vs The Dudley Boyz; The OG Bloodline vs New Bloodline —
  WarGames; The Islanders (Haku & Tama) vs The Street Profits.
- **+ 1 bonus** (GameSpot: 15 revealed pre-launch, 16 named + 1 bonus = 17).

What Bannon takes from 2K25: the **Relive / Change / Create split as the
mode's top-level menu** — Bannon's winner path is Relive, loser path is
Change, book dream matches (only where the TXT names them — none named in
the summaries) are Create; the WarGames base (OG vs New Bloodline) for
B4-M8 and B5-M1; the 5-way base for multi-man chapters; the Hell in a Cell
base (Usos vs New Day) for cage chapters.

### 2f. WWE 2K26 — CM Punk, "Punked" (21 + Gauntlet) — THE ONLY FILES IN HAND

Structure: 10 historical Punk matches + 11 What-If / Fantasy Warfare
matches, plus a separate 20-person Showcase Gauntlet (not a story match).
Framing device: the game drops you into the end of Punk vs Rollins vs
Reigns (WrestleMania 41 Night 1) before the timeline unlocks in sequence.
Unlocks: 33 superstars, 17 arenas, 7 alternate attires. Gauntlet: play as
Punk or AJ Lee, 20 opponents in a row, lose = reset, beat all 20 = unlock
everything at once.

Match list (verified: Operation Sports, GameRant, games.gg, Beebom,
TheGamer — 21 stages):
1. Bull By The Horns — CM Punk vs JBL (SummerSlam 2008)
2. Unseating Royalty — CM Punk vs Rey Mysterio (Armageddon 2008)
3. A Wounded Viper — CM Punk vs Randy Orton (WrestleMania 27)
4. For Whom The Bell Tolls — CM Punk vs The Undertaker (WrestleMania 29)
5. One Last Chance — CM Punk vs John Cena (Raw, Feb 25 2013)
6. Rematch Redemption — CM Punk vs The Rock (Elimination Chamber 2013)
7. The Best vs The Beast — CM Punk vs Brock Lesnar (SummerSlam 2013, No DQ)
8. The Unforgiving Consequences — CM Punk vs Drew McIntyre (Bad Blood 2024, Hell in a Cell)
9. A Decade Of Dues — CM Punk vs Seth Rollins (Raw, Jan 6 2025)
10. Lucid Dreams Come True — CM Punk vs Seth Rollins vs Roman Reigns (WrestleMania 41 Night 1, Triple Threat)
11. In The Boots Of Legends — Bret Hart vs Shawn Michaels (Survivor Series 1997, played as "CM Hart")
12. Cactus Jack match — CM Punk vs Cactus Jack (ECW Hardcore Heaven, hardcore)
13. Bringing The Heat — CM Punk vs Eddie Guerrero (CM Punkvilion, Fantasy)
14. CM Punk vs "Stone Cold" Steve Austin (CM Punkvilion, Fantasy)
15. What If… Part One — CM Punk vs Triple H (WrestleMania XXX)
16. What If… Part Two — CM Punk vs Batista vs Randy Orton (WrestleMania XXX, Triple Threat)
17. What If… Part Three — CM Punk vs John Cena (Raw, July 27 2015)
18. What If… Part Four — CM Punk vs AJ Styles (WrestleMania 32)
19. What If… Part Five — CM Punk vs Kurt Angle (WrestleMania 35)
20. What If… Part Six — CM Punk vs The Fiend Bray Wyatt (WrestleMania 37)
21. Those Crazy Punks — CM Punk & AJ Lee vs The Miz & Maryse (CM Punkvilion, mixed tag)

**Files in hand:** 89 files, 56 distinct — `PNK000/PNK010/PNK020…` (one
chapter file per match, step 10, 21 chapters) + `ShowcaseMaster` +
`ShowcaseModeConfig`. **What is missing even here:** Master/Config
**values** (not decoded — Tier 0 / bf01 decode, or rebuild as Bannon data)
and `Subtitle_Showcase.jsfb` (17 KB, bf01, missing). The chapter files
give the **shape** (one file per chapter, objectives, cutscene slots,
unlock chain); the values must be decoded or rebuilt. Nothing Punk —
no Punk footage, no Punk subtitles, no Punk attires — ships in Bannon.

What Bannon takes from 2K26: **the file layout itself** — it is the
template for `STY_Bx_yyy` chapter files, `StoryMaster`, `StoryModeConfig`
(see §3); the What-If structure (Bannon's loser-path What-If cutscenes);
the Fantasy Warfare shape (Bannon's Create / dream matches, only where
the TXT names them); the Gauntlet (Bannon copies it for the Labyrinth —
7 gatekeepers in a row — and the Tower).

---

## 3. What each mode contributes — the base, piece by piece

This is the "pull exactly, then replace" checklist. Every row is a piece
of WWE's Showcase that Bannon keeps **exactly as set up**, and replaces
**only the content** in the right-hand column.

### 3a. Chapter files (the base)

| WWE piece (kept exactly) | Bannon replacement (content only) |
|---|---|
| One file per chapter/match (`PNK000`, step 10) | One file per book match: `STY_B1_000`, `STY_B1_010`… (`STY` = Story; B1 = Book 1; step 10, so 10 spare slots per book for TXT-grep undercard matches) |
| `ShowcaseMaster` — chapter list, order, unlock chain | `StoryMaster` — chapter list in book order, unlock chain, book/chapter source (**file + line in the `.txt`**, from the §1 grep) |
| `ShowcaseModeConfig` — difficulty, objectives on/off, subtitles on/off, unlock rules | `StoryModeConfig` — same fields, same values, renamed |
| Chapter = intro cutscene → match with objectives → post-match cutscene → unlock → next chapter | Same flow, every chapter. No chapter skips the flow. |
| Objectives are **gated, in order**, top-left list; winning without them = match rewards only, all objectives = objective rewards | Same gating, same reward split. Bannon uses 3–5 required objectives + 1–2 optional (WWE 2K22 used 10–15; the books rarely describe 10 spots per match — do not invent spots to fill a quota) |
| Unlocks per chapter: arena, superstar, attire, title, video | Same unlock types: the arena the match was in, the attire worn, the wrestler (once they debut), the belt, the book chapter text (readable in-game) |

### 3b. RTR cutscenes and motions — start here, then replace

**The owner's order, followed exactly: start with their RTRs and motions,
then replace what happens in them.**

| WWE piece (kept exactly) | Bannon replacement (content only) |
|---|---|
| **RTR cutscenes** — real-time rendered, in-engine: actual game models, attires, arena, camera cuts, not pre-rendered video. Intro cutscene before every chapter; mid-match cutscene when a gated objective completes (the spot plays out, then control returns); post-match cutscene; backstage/promo cutscenes between chapters | **Same RTR slots, same camera cuts, same timing** — with **Bannon models** (Bannon, Grixf, Stick-Up, Zenith, Cold Frost…), **Bannon arenas** (`awe.json`, `shinobi.json`, Labyrinth…), **Bannon attires**, and the **book's spot** as the motion. The motion data (the animation clip, the camera path, the timing) starts as WWE's and is tweaked per chapter: same skeleton of a cutscene, different people doing the book's move in the book's place |
| **Motions / animations in the RTRs** — the walk, the taunt, the finisher setup, the pin, the celebration, the beat-down | Same motion slots, re-skinned: the wrestler model is swapped, the finisher is the book character's finisher (e.g. Bannon's One-Winged Angel for B5-M4), the taunt is that character's taunt. Where the book's spot has no WWE equivalent motion, the motion is built from Bannon's clip bank (932 verified moves; 4,779 clips not yet decoded — the decode queue feeds this) |
| **In-between movies** — the short documentary / interview / footage pieces between matches (2K22 Rey interviews; 2K23 Cena narration; 2K24 Slingshot footage; 2K25 Heyman hosting; 2K26 Punk commentary) | **Same slots, same length, same placement** — replaced with **book narration / dialogue in the cleaned voice** (see `bannon-story-mode.md` §4: fix what sounds too AI-made, do not change the story) over **RTR footage of Bannon models in Bannon arenas**. Bannon has no live-action footage of its own story, so there is no Slingshot-to-real-footage: the Slingshot hard cut goes **RTR gameplay ↔ book-text / comic-panel**, at the exact spot WWE cuts to footage |
| **Mid-match cutscene trigger** — objective done → cutscene plays → control returns | Same trigger, same return. The cutscene that plays is the book spot (winner path) or surviving/reversing the spot (loser path) |
| **Post-match cutscene** — book outcome (winner path) / What-If outcome (loser path), labelled WHAT-IF on screen, story rejoins canon next chapter (2K23/2K25 Change History rule) | Same. See `bannon-story-mode-objectives-count.md` §3d — rejoin canon is the design; a full alternate-timeline branch is an owner call, not assumed |

### 3c. Menus — set up just like the menus, replaced with our stuff

| WWE piece (kept exactly) | Bannon replacement (content only) |
|---|---|
| Modes hub entry: "Showcase" tile, then a chapter-select screen — a timeline / list of chapters in order, locked chapters greyed, completed chapters ticked, next chapter highlighted | **Same hub tile, same chapter-select layout, same lock/tick/highlight** — renamed **Story Mode**; the timeline is the books in order (Book 1 → … → last book); each chapter card shows the book, the chapter, the match, the arena |
| Chapter card: match name, participants, event/date, arena image, rewards (match rewards vs objective rewards, shown separately) | Same card layout — match name = the book match name (e.g. "I Quit — The Purity of Pain"), participants = book wrestlers, event = the book show (e.g. AWE), arena image = the Bannon arena image, rewards split the same way |
| Pick-a-character screen (Bannon's addition, built on 2K23's play-the-opponent + 2K25's Relive/Change split): every participant is a pick; picking the book winner = "Relive", picking the book loser = "Change History" | New screen in the same visual style as the chapter card — same fonts, same layout language, same reward display. Objectives preview changes per pick (see `bannon-story-mode-objectives-count.md` §3b–§3e) |
| Objective list UI (top-left, gated, ticked off as done) | Same UI, same gating. Objective text is the book spot in plain words |
| Unlock splash (post-match: arena / superstar / attire / title cards) | Same splash layout — Bannon arena / wrestler / attire / belt / book-chapter cards |
| Category tabs (2K25: Relive / Change / Create) | Same tabs as the mode's top-level menu: **Relive** (winner path), **Change** (loser path), **Create** (book dream matches only where the TXT names them) |
| Menu images: chapter thumbnails, arena images, wrestler portraits, title belts, background art | **All replaced** — Bannon wrestler portraits, Bannon arena images (from the branding lane, measured canvases), Bannon belts, book-chapter art. Same sizes, same slots, same layout — different pictures |

### 3d. What is NOT pulled (never ships in Bannon)

Punk/Cena/Rey footage, commentary, interviews, attires, or names. WWE's
real-life footage (Slingshot's live-action half). Any WWE trademark, logo,
or branding on a menu, arena, or attire. The structure is the pull; the
content is Bannon's. (Owner rule, repeated: this is a mod built on the
commercial files, but the Story Mode content is the books.)

---

## 4. The replacement map — every book match → a base Showcase chapter slot

**Rule:** match by **match type and chapter shape**, not by story. A book
Triple Threat takes a WWE Triple Threat base; a book WarGames takes a WWE
WarGames base; a book ladder match takes a WWE ladder base. The story,
people, arena, objectives, RTRs and menu images are then replaced per §3.

**Coverage math:** book floor **≥34** playable matches vs **88** base
slots (12 + 17 + 21 + 17 + 21; 85 core story matches + 2K23's 3 bonus).
**54 spare slots.** The spares are not waste — they are where the TXT grep's
undercard matches go (Book 4's full-card rule), where tournament early
rounds go (King of the Pit, Ascension), and where Bannon's bonus / gauntlet
chapters go. If the TXT grep pushes the book total past 88, the chapter
schema takes more chapters than any one Showcase ever had — `STY_Bx_yyy`
step 10 gives 10 slots per book-number block, and the block can be extended
(`STY_B1_100…`).

**Base-slot codes:** `22-#` = 2K22, `23-#` = 2K23, `24-#` = 2K24,
`25-R/C/Cr-#` = 2K25 Relive/Change/Create, `26-#` = 2K26. Full base lists
in §2b–§2f.

### 4a. Book 1 — Life In Limbo (3 named; grep will add more)

| Book match | Type | Base slot (type-matched) | Why this base | What gets replaced |
|---|---|---|---|---|
| B1-M1 Life in Limbo Match (Bannon vs Jackboy/Stick-Up) | Singles, signature stip, rules GAP | **22-01** Rey vs Eddie, Halloween Havoc 1997 (Title vs Mask) | First chapter of a Showcase; a signature stipulation match that opens the mode | People → Bannon / Jackboy-Stick-Up; arena → AWE; RTRs → the Limbo spot (TXT-GREP); objectives → Limbo rules (owner Q1 — cannot be written until answered); menu images → AWE + Bannon/Stick-Up portraits |
| B1-M2 I Quit — The Purity of Pain (Bannon vs Grixf) | I Quit | **24-08** Bret vs Austin, WM 13 (Submission) | Closest base: a submission-finish chapter with a famous spot | People → Bannon / Grixf; stipulation → I Quit (no WWE Showcase I Quit base exists — the I Quit rules come from Bannon's match-type engine, see `bannon-matchtypes-expanded-wiring.md`); RTRs → the Purity of Pain spot; objectives → TXT-GREP |
| B1-M3 Triple Threat, AWE World Heavyweight Championship (Bannon vs Zenith vs Cold Frost) | Triple Threat, title | **26-10** Punk vs Rollins vs Reigns, WM 41 Night 1 | Exact type match: Triple Threat, title picture, three-way | People → Bannon / Zenith / Cold Frost (3 picks, 3 paths); arena → AWE; RTRs → the title-match spots; objectives → per pick (see objectives-count §3g); unlock → AWE World Heavyweight Championship belt; sim-first until live multi-man lands |

### 4b. Book 2 — Structural Collapse / Tower of Babel (≥10)

| Book match | Type | Base slot | Why this base | What gets replaced |
|---|---|---|---|---|
| B2-M1 Ascension Tournament (field GAP) | Tournament, environmental gauntlet | **26-Gauntlet** (20-person, lose = reset) | Gauntlet/queue structure; one chapter per round | People → TXT-GREP field; arena → TXT-GREP; RTRs → gauntlet entry beats; objectives → per round |
| B2-M2 Crane match, 1h45m (Zero Point dies on rebar) | Crane match, 1h45m | **NO BASE — custom chapter** | No WWE Showcase has a crane match. Do not force it onto a wrong base | **Do not build as a playable win until owner Q2 is answered** (real / worked / kayfabe death — he reappears in Books 3 and 5). Chapter file written as cutscene + rules only until then |
| B2-M3 Tower of Babel Tournament, 7 stages (Fatal 4-Way stage: Bannon vs Atlas, El Toro, Rey Fuego) | Tournament, 7 stages; Fatal 4-Way stage | **23-17** Council of the Legends (Fatal 4-Way elimination, Cena vs Sammartino/Austin/Hogan) + **25-C-4** Tamina vs Natalya vs Carmella vs Charlotte vs Becky (5-way) | Exact multi-man elimination bases; 7 stages = 7 chapter files, one per stage, sharing the tournament state machine | People → per stage (TXT-GREP); Fatal 4-Way stage → Bannon / Atlas / El Toro / Rey Fuego (4 picks); arena → Tower of Babel; RTRs → per-stage spots |
| B2-M4 TLC Scaffold Match atop the Tower (Bannon vs "The Executioner" Cain Elias) | TLC Scaffold | **24-07** Razor vs Shawn, WM X (Ladder) | Closest base: ladder-match chapter, famous spot | People → Bannon / Cain Elias; arena → Tower top; stipulation → TLC Scaffold (ladder base + scaffold/table spots from Bannon's weapons/cages work); RTRs → the scaffold spot |

### 4c. Book 3 — War of Warped Corruption (5)

| Book match | Type | Base slot | Why this base | What gets replaced |
|---|---|---|---|---|
| B3-M1 Corporate Elite Six-Man | Six-Man Tag | **25-Cr-4** OG Bloodline vs New Bloodline, WarGames | Multi-man team base (closest team-match shape in the five Showcases; no pure six-man Showcase base exists) | People → TXT-GREP (Corporate Elite vs TXT-GREP); arena → TXT-GREP; RTRs → six-man spots; objectives → per pick (6 picks) |
| B3-M2 NWC Tag Match of Isolation | Tag, rules GAP | **22-12 (BONUS)** Rey & Dominik vs Rollins & Murphy, Payback 2020 (tag) | Tag base; bonus-match slot (fits a match whose rules are still GAP — build it after the rules call) | People → TXT-GREP; rules → owner Q1 (same question as Life in Limbo); RTRs → the Isolation spot |
| B3-M3 Archives Annihilation (Bannon vs The Vandal) | Singles, annihilation stip | **26-07** Punk vs Lesnar, SummerSlam 2013 (No DQ) | No-DQ / annihilation shape | People → Bannon / The Vandal; arena → JPCW/AWE Archives; RTRs → the Archives spot; unlock → Archives as Alliance HQ |
| B3-M4 Final Test of Loyalty, Loser-Leaves-JPCW-Forever (Bannon vs Stick-Up) | Singles, Loser Leaves Town | **24-13** Lesnar vs Undertaker, WM XXX (Streak ends — a career-ending stipulation chapter) | A stipulation where the loser loses everything | People → Bannon / Stick-Up; stipulation → Loser-Leaves-JPCW-Forever; RTRs → the loyalty-test spots; post-match cutscene → the loser leaves JPCW (canon, winner path) |
| B3-M5 "Architect vs. Nihilist" (Bannon vs Mr. Zero Point) | Singles, main event, promotion founded | **23-01** RVD vs Cena, ECW One Night Stand 2006 (a promotion-defining main event) | A chapter that launches something bigger than itself | People → Bannon / Mr. Zero Point; unlock → The Core (`bannon.json`) + The Core as a promotion; RTRs → the founding spots |

### 4d. Book 4 — Core Unlocked (8)

| Book match | Type | Base slot | Why this base | What gets replaced |
|---|---|---|---|---|
| B4-M1…M7 Labyrinth gatekeeper matches (7 layers, 7 rings) | Gauntlet queue, one Key per ring | **26-Gauntlet** (20 in a row, lose = reset, unlocks everything) | Exact shape: a queue you run in order, lose = reset. Bannon's Labyrinth Gauntlet = 7 gatekeepers in a row | People → challenger vs gatekeeper per layer (4 named Masterpiece: Minotaur, Radiant Child, Starry Knight, Surrealist — **4-vs-7 problem: do NOT assign a gatekeeper to a layer until the Book 4 TXT grep**); arena → Labyrinth ring per layer; RTRs → per-layer gatekeeper intro + Key cutscene; objectives → per layer |
| B4-M8 50-person War Games Tournament Turmoil, Tower roof, two rings, one cage | War Games, 50-person | **25-Cr-4** OG Bloodline vs New Bloodline, WarGames | The only WWE Showcase WarGames base | People → 50-person roster (TXT-GREP); arena → Tower roof (two rings, one cage); team split / entry / win → owner Q5 (GAP); **sim-first — prove 30 live before promising 50; live play today is 1v1 only** |

### 4e. Book 5 — Level 99 (≥6)

| Book match | Type | Base slot | Why this base | What gets replaced |
|---|---|---|---|---|
| B5-M1 THE CRASH — War Games for the Admin Keys (≥3: War Games + Finxsse beats Zero Point in a ladder match + Iida beats Saito; Jager silenced by Mute Strike) | War Games + ladder + singles inside it | **25-Cr-4** WarGames (the War Games itself) + **24-07** Razor vs Shawn ladder (the ladder match inside it) + **22-02** Rey vs Eddie WM 21 (Iida vs Saito singles) | One base per match inside THE CRASH, not one base for the whole event | People → Finxsse / Zero Point / Iida / Saito / Jager / Shinobi; arena → Level 99 / SHINOBI; RTRs → ladder grab, Mute Strike; objectives → per match; Admin Keys ≠ Labyrinth Keys — do not conflate |
| B5-M2 King of the Pit tournament, Cooling Tower (finals: Triple X vs Finxsse, Pt 2 Ch. 58) | Tournament | **26-Gauntlet** + **22-01** (finals chapter) | Tournament queue + a finals chapter | People → TXT-GREP early rounds, finals Triple X vs Finxsse; arena → The Pit (steel cable ropes, `canon_the_pit.json`); RTRs → Cooling Tower spots |
| B5-M3 Battle of the Banyan | TXT-GREP | **24-09** Austin vs Rock, WM X-Seven (No DQ) | Placeholder base by shape only — reassign after the TXT grep gives the type | Everything → TXT-GREP |
| B5-M4 Ch. 100 "The Last Bell & The Kayfabe Protocol" (Bannon vs Commander John Ford, no-rules mud-war) | No-rules mud-war, finale | **24-09** Austin vs Rock, WM X-Seven (No DQ) + **26-07** Punk vs Lesnar No DQ | No-rules bases; a series-finale chapter | People → Bannon / Commander John Ford ("Super Cena" AI-android); finish → One-Winged Angel pin; RTRs → the mud-war + Ford exiled by raft + Bannon seals the Island (Kayfabe Protocol); unlock → Book 6 |

### 4f. Book 6 — Kayfabe Is Real (2)

| Book match | Type | Base slot | Why this base | What gets replaced |
|---|---|---|---|---|
| B6-M1 Temple tag (Shinobi + Stick-Up vs Vato and Razor) | Tag | **25-R-4** The Usos vs The New Day, Hell in a Cell '17 (tag, with a stipulation arena) | Tag base with a stipulation arena | People → Shinobi + Stick-Up vs Vato + Razor (4 picks); arena → El Jefe's underground lucha Temple (Mexico border); RTRs → the Mayan Title Belt transformation (TXT-GREP for exact placement) |
| B6-M2 Banyan Ring main event (Finxsse vs Hall Nighter) | Singles, main event | **22-08** Rey vs Undertaker, Royal Rumble 2010 (title main event) | Main-event singles base | People → Finxsse / Hall Nighter; arena → Banyan Ring; finish → Finxsse wins (book fact) |

### 4g. Book 7 + preface (0 named — grep first)

| Book match | Type | Base slot | Why this base | What gets replaced |
|---|---|---|---|---|
| Book 7 (259-line file; Curtis Bowe, Nikolai Petrenko) | Unknown | **Unassigned — no base slot spent** | Do not spend a base slot on two character names | Locate the file, write its canon summary, extract its matches, then assign base slots from the 51 spares |
| Preface files (before Book 1) | Cutscene-only unless a match is in them | **Unassigned** | A preface with no match = a cutscene-only prologue chapter, not a skipped file | TXT list first (§1b) |

### 4h. Spare base slots (54) — what they are for

| Spare pool | Count | Use |
|---|---|---|
| 2K22 unused (22-03…22-11 minus the ones mapped above) | ~8 | Undercard matches from the TXT grep, by type (singles bases are the most reusable) |
| 2K23 unused (23-02…23-16 minus mapped) | ~13 | Play-the-opponent chapters — the deepest pool of loser-path / Change History bases; every book match where the TXT gives the loser's side in detail takes a 2K23 base |
| 2K24 unused (24-01…24-21 minus mapped) | ~15 | The biggest pool of stipulation bases (ladder, submission, No DQ, Triple Threat, Firefly Funhouse-style cinematic) — assign by stipulation after the grep |
| 2K25 unused (Relive/Change/Create minus mapped) | ~13 | Relive bases for book matches that went exactly as written; Change bases for loser-path chapters; Create bases for book dream matches (only where the TXT names them) |
| 2K26 unused (26-01…26-21 minus mapped) | ~12 | What-If / Fantasy bases — the loser-path What-If cutscene pool; mixed-tag base (26-21) for any book mixed tag the grep finds |
| **Total spare** | **~54** | **TXT-grep undercard matches first, then tournament early rounds, then bonus chapters (gated behind all-objectives, 2K22 rule), then Create/dream matches** |

**If the TXT grep pushes the book total past 88:** the schema does not
break — add `STY_Bx_yyy` chapters past the base count. The 88 base slots
are the *starting* library of chapter shapes, not a cap. A book match with
no type-matched base left gets the nearest singles base + a custom
stipulation from Bannon's match-type engine, and the gap is recorded in
the chapter file, not hidden.

---

## 5. Build order (branch → PR, CHECKPOINT first)

1. **TXT grep (§1)** — get the TXTs (checkout / Drive), list every `.txt`
   in order, run the §1c grep, fill §1d with file + line per match. This
   turns "≥34" into the true total and fills every GAP in §4. **Nothing
   in §4 that is marked TXT-GREP gets built before this step.**
2. **Pull the other four Showcase modes' files (§0, step 1–2)** — own
   2K22/2K23/2K24/2K25 on PC and extract, or get their chapter data from
   the modding community. Until then, 2K26's 89 files are the only exact
   base in hand, and the other four modes are rebuilt from the §2 guides
   (labelled as rebuilds, not pulls).
3. **Decode 2K26 Master/Config values** (Tier 0 / bf01) or rebuild them as
   Bannon data — `StoryMaster` + `StoryModeConfig` + the per-character
   path schema (`bannon-story-mode-objectives-count.md` §3b). One schema,
   used by every chapter.
4. **Book 1 chapters first** — `STY_B1_000…`, one chapter, one proof, one
   PR: pick-a-character select, winner path, loser path, RTR intro +
   post-match cutscenes, menu images replaced. Prove B1-M1 (or the first
   TXT-grep Book 1 match) live before building Book 2.
5. **Books 2–6 in order; Book 7 only if it exists.** Gauntlets (Labyrinth,
   Babel) after Book 1 proves. War Games chapters sim-first until live
   multi-man lands.
6. **Deploy rule:** new Story Mode data paths go in **both** deploy lists
   (`build_deploy_tree.py` WHOLE_DIRS and `bundle_apk_assets.cjs`) in the
   same PR, or they 404 on phone/APK.
7. **Owner questions that block building (already flagged, do not assume):**
   Life in Limbo + Tag Match of Isolation rules; Zero Point's death
   (real/worked/kayfabe); 4-vs-7 gatekeepers; Tower vs Tower of Babel;
   War Games team split/entry/win + 50 live-vs-sim; Book 7 existence;
   preface files/order; loser-path canon handling (rejoin canon vs full
   alternate-timeline branch — recommend rejoin canon); any line sounding
   too AI as each book is built — flag as we go.

---

## 6. Sources

- Book counts and match inventory: `bannon-story-mode.md` §2–§3;
  `bannon-story-mode-objectives-count.md` §1–§2;
  `bannon-ottr-promotions-arenas.md` §1, §4, §6. **No OTTR `.txt` is on
  disk in this workspace** (verified by `find`, 2026-11-22) and the Bannon
  repo is private (404 unauthenticated) — every book number here is a
  summary floor, labelled as such.
- 2K26 Showcase files in hand: `bannon-2k26-show-universe-island.md`
  §2.5 (89 files, 56 distinct, PNK000 step 10, Master/Config values
  missing, subtitles missing); `bannon-story-mode.md` §1.
- 2K22 (12): RealSport101, Gamepur, Dexerto, Sirus Gaming.
- 2K23 (14 + 3 bonus): Sirus Gaming, Twinfinite, GamingBolt, Prima Games.
- 2K24 (21): 2K press release via Cageside Seats, Michael Cavacini.
- 2K25 (17): 2K newsroom, GameSpot, PSU, VGC (15 revealed pre-launch;
  16 named + 1 bonus).
- 2K26 (21 + Gauntlet): Operation Sports, GameRant, games.gg, Beebom,
  TheGamer; files in hand corroborate 21 chapters (PNK000 step 10).
- **Not in hand and not a source:** any 2K22/2K23/2K24/2K25 game file.
  Their match lists and structures above come from the public guides
  cited; their files still need to be pulled (§0, steps 1–2).
