# Bannon — Story Mode (Showcase renamed, built from the books)

- Owner decision, 2026-11-22: Showcase mode is renamed **Story Mode**. It is built from the OTTR books — every match that actually happens in the books will be in Story Mode, starting Book 1 and everything in all the TXT files that prefaces Book 1, through the last book. That is how you experience the books.
- Made off 2K26 Showcase mode (Punked). The **structure** is the pull from 2K26; the content, characters, story and matches are Bannon canon, not CM Punk's.
- Books were written by Gemini (not the smartest version). Story Mode rewrites them better than the books, like a real writer, using actual wrestling research and writer research. **Do not change the story too much.** Fix dialogue / settings / wording that sounds too AI-made. Correct as we go. If anything sounds too AI, flag it and ask the owner — do not silently rewrite canon, do not invent matches, characters, or outcomes.
- Date: 2026-11-22. Method: canon summaries in `~/workspace/bannon-ottr-promotions-arenas.md` (which cites `canon/00`–`canon/06`), `bannon-missing-arenas.md`, `bannon-dynasty-labyrinth-spec.md`. **No OTTR `.txt` book file is on disk in this workspace and the Bannon repo is private** (raw/API fetch returns 404 unauthenticated — see `bannon-decisions-clarified.md`). Every match below is therefore either (a) named in a canon summary, with its source, or (b) labelled GAP / TXT-GREP — it must be confirmed from the `.txt` before it is built as a playable chapter. Nothing is invented as a book match.

## 0. What Story Mode is (and is not)

- **Is:** a chapter-by-chapter playable retelling of the OTTR books, in book order. You play the matches that actually happen in the books, in the order they happen, with the book's stipulation, arena, and outcome — then a cutscene / promo / backstage segment moves the story to the next match.
- **Is not:** Universe mode (open-ended booking), MyGM (brand sim), MyRISE (create-a-wrestler career), or a "best of" compilation. It is linear, book-ordered, and canon.
- **Name in-game:** Story Mode. Everywhere the 2K26 code says Showcase, Bannon says Story Mode. The 2K26 Showcase files (`ShowcaseMaster`, `ShowcaseModeConfig`, `PNK000/PNK010…`, `Subtitle_Showcase.jsfb`) are the structural template only — Punk content, Punk footage, Punk subtitles are 2K's and are not used.
- **How you experience the books:** finishing a book's chapters unlocks that book as a readable story in-game (chapter text, cleaned the same way as the dialogue), so Story Mode is both the game and the books.

## 1. The 2K26 Showcase structure we are copying (Punked)

From `bannon-2k26-show-universe-island.md` §2.5 and §4.3:

- **Data in 2K26:** 89 files (56 distinct): `PNK000/PNK010/PNK020…` (one file per chapter/match) + `ShowcaseMaster` + `ShowcaseModeConfig`. Subtitles: `Subtitle_Showcase.jsfb` 17 KB (bf01, missing). Master/Config values are MISSING in the decoded base — they must be decoded (Tier 0 / bf01) or rebuilt as Bannon data, not copied.
- **Structure per chapter (Punked):** intro cutscene / documentary footage → match with **objectives** (do the book spot, not just win) → post-match cutscene → unlock (attire / arena / wrestler / video) → next chapter. Plus **Fantasy Warfare** (dream matches vs Legends) and a custom **Showcase Gauntlet** mode.
- **Bannon mapping, one-for-one:**

| 2K26 Showcase (Punked) | Bannon Story Mode |
|---|---|
| One file per chapter (`PNK000`, `PNK010`…) | One file per book-chapter: `STY_B1_000`, `STY_B1_010`… (`STY` = Story; B1 = Book 1) |
| `ShowcaseMaster` | `StoryMaster` — chapter list, order, unlock chain, book/chapter source (file + line in the `.txt`) |
| `ShowcaseModeConfig` | `StoryModeConfig` — difficulty, objectives on/off, subtitles on/off, unlock rules |
| Documentary footage + Punk voiceover | Book text (cleaned, see §4) + in-engine cutscenes (CutsceneAssembly / GhostWriter refs — contents missing, see §6) |
| Iconic Punk matches | The book matches in §2–§3, in book order |
| Fantasy Warfare vs Legends | **Book dream matches only where the books name them** — do not invent Fantasy Warfare matches. (None are named in the summaries; GAP until the TXT grep.) |
| Showcase Gauntlet | **Labyrinth Gauntlet** (Book 4 gatekeeper queue) + **Tower of Babel 7-stage** (Book 2) + **THE CRASH / King of the Pit** brackets — all book-grounded, see §3 |
| Unlocks: attires / arenas / wrestlers | Unlocks: the arena the match was in, the attire worn, the wrestler (once they debut in the books), the book chapter text |
| Subtitles (`Subtitle_Showcase.jsfb`) | `Subtitle_Story.jsfb` — every cutscene line, in the cleaned voice (§4) |

- **Objectives, the Showcase rule:** winning is not enough. Each chapter has 2–3 book objectives (e.g. "hit the Purity of Pain spot", "win by submission", "survive the crane spot") taken from what the book actually describes. Objectives are the difference between Showcase and a plain match list — if a book match's description in the summary gives no spot/objective, the objective is GAP until the TXT grep, not invented.
- **Engine status today:** Story Mode is NOT built. `BANNON_2K26_MODES.html` lists Showcase (89 files) in the modes hub; the brick is merged-not-appended (PR #174, open at last check — re-verify). No `StoryMaster`, no `StoryModeConfig`, no chapter files, no subtitles exist. Live play today is 1v1 only; multi-man / War Games / gauntlet chapters are sim-only until the live multi-man engine lands (see `bannon-matchtypes-expanded-wiring.md`).

## 2. Book 1 — Life In Limbo (Ch. 1–23) — the chapters to build first

Source: `Off The Top Rope_ Life In Limbo Book 1.txt` (~2,675 lines, Ch. 1–23), canon summary `canon/01_book1_life_in_limbo.md`. **The `.txt` is not on disk here, so chapter-to-match mapping below is from the summary only — chapter numbers are NOT assigned to matches until the TXT grep.** Do not present a chapter number as book fact until it is grepped.

### 2a. The story (summary-level, do not rewrite yet)

- **The Alliance (Anti-Hero Alliance / "Forces of Freedom")** — Marquis/Bannon, Atlas Vance, Chief Red Cloud, Lion of Punjab, Lady Rhiannon, Agent Canuck, Celtic Fury, Rey Fuego, El Toro de Oro. Home: AWE.
- **The Corporate Structure ("Tyranny of LP 33/6")** — Kennedy (AWE) + Combs (JPCW) + Cain Elias, Heath, Astrid, Captain Unity, Shaolin Shadow, Finn Mac, Ghost of Lahore, Cody Callahan, Zenith, Cold Frost, Grixf, Machine Tiger, Chainmail, Finance Demon.
- **Agents of Chaos & Temptation** — Cassian Thorne, Stick-Up (Jackboy/Andre), Mr. Zero Point.
- **Independent Variables (For Hire)** — Great White North, Yorkshire Grit, Akon, Sombra Negra, Raja, Finxsse.
- Arc, in one line: Bannon rises in AWE against Kennedy's Corporate Structure, with Stick-Up / Chaos circling him, and the book ends with Bannon holding the AWE World Heavyweight Championship picture. (The full arc — who turns, who debuts when, what the Limbo is — is in the `.txt`, not the summary. TXT-GREP.)

### 2b. Matches that actually happen in Book 1 (named in the summary)

| # | Match (book name) | Participants | Stipulation / type | Arena / show | Outcome (if stated) | Chapter in book | Status |
|---|---|---|---|---|---|---|---|
| B1-M1 | **Life in Limbo Match** | Bannon vs Jackboy / Stick-Up | Life in Limbo Match (book's signature match — rules GAP, see §5 Q1) | AWE | Not stated in summary | TXT-GREP | Named, buildable as a chapter; rules + chapter + outcome need the TXT |
| B1-M2 | **I Quit Match — The Purity of Pain** | Bannon vs Grixf | I Quit | AWE | Not stated in summary | TXT-GREP | Named, buildable; objectives need the TXT (what the "Purity of Pain" spot is) |
| B1-M3 | **Triple Threat — AWE World Heavyweight Championship** | Bannon vs Zenith vs Cold Frost | Triple Threat, title match | AWE | Not stated in summary | TXT-GREP | Named, buildable; live play is 1v1 only today — this chapter is sim-first until live multi-man lands |

That is the complete Book 1 match list **as the summaries support it**. There are certainly more matches in 23 chapters — the summary names three. **Every other Book 1 match is TXT-GREP, not "none".** Do not ship Book 1 with only three chapters and call it complete; do not invent the missing matches either. The TXT grep is the step that fills this table.

### 2c. Book 1 chapter structure (draft — chapter numbers pending the TXT grep)

- **Act 1 — Limbo (Ch. 1–~8, TXT-GREP):** Bannon in AWE, Corporate Structure introduced, Alliance formed. Playable matches: TXT-GREP. Cutscenes: Bannon / Kennedy / Combs promos (cleaned, §4).
- **Act 2 — The Purity of Pain (TXT-GREP):** Bannon vs Grixf, I Quit Match. Objectives: from the TXT (the Purity of Pain spot). Unlock: Grixf as a playable wrestler; the I Quit match type in Story Mode.
- **Act 3 — Life in Limbo (TXT-GREP):** Bannon vs Jackboy/Stick-Up, Life in Limbo Match. Objectives: from the TXT (the Limbo rules). Unlock: Stick-Up / Jackboy; the Life in Limbo match type (Bannon-only, book-grounded — see `bannon-matchtypes-expanded-wiring.md` §5, "needs owner rules call").
- **Act 4 — The Championship (TXT-GREP):** Triple Threat, AWE World Heavyweight Championship, Bannon vs Zenith vs Cold Frost. Objectives: from the TXT. Unlock: AWE World Heavyweight Championship (belt); Book 2.
- **Book 1 completion unlock:** Book 1 readable text in-game; AWE arena (`awe.json`); the Alliance as a playable faction in Universe.

### 2d. Book 1 — what sounds too AI (flagged now, from the summaries alone)

These are flags on the **summary wording**, not on the book text — the book text may already read better, or worse. Do not "fix" them until the TXT is read; flag them for the owner as we go, per his instruction.

- **"Tyranny of LP 33/6"** — unexplained code/number in a faction name. Flag: what does LP 33/6 mean? If the TXT never explains it, ask the owner; do not invent an explanation.
- **Faction names that read like lists** — "Agents of Chaos & Temptation", "Independent Variables (For Hire)". Flag: are these what the characters call themselves in dialogue, or summary labels? In Story Mode dialogue, people should say the name the way people say it, not the way a summary lists it.
- **"Life in Limbo Match" with no rules in the summary.** Flag: the signature match of the whole series has no rules in any accessible source. This is the first owner question (§5 Q1).
- **Character introductions that are only a name in a list** (e.g. most of the Corporate Structure bench, most Independent Variables). Flag: Story Mode cannot introduce a character with a name-card alone — the TXT must give them a line, a look, or a match. If it does not, that character's debut chapter is GAP.

## 3. Books 2–7 — match inventory (summary-level; TXT grep fills each)

Same rule as Book 1: only matches named in the summaries are listed. Everything else is TXT-GREP.

### Book 2 — The Structural Collapse & The Tower of Babel
Source: `Off The Top Rope Book 2_ ... .txt` (2,164 lines), `canon/02_book2_structural_collapse.md`.

| # | Match / event | Participants | Type | Notes |
|---|---|---|---|---|
| B2-M1 | **Ascension Tournament** (environmental gauntlet) | Field TXT-GREP | Tournament, environmental gauntlet | Zero Point dies impaled on rebar in a **1h45m crane match** — that match is B2-M2 |
| B2-M2 | **Crane match (1h45m)** | Zero Point vs TXT-GREP opponent | Crane match, 1h45m | Zero Point dies impaled on rebar. **AI-flag / owner question:** is this a death in canon, a worked death, or a kayfabe death? Do not present it as a playable "win" without the owner's call (§5 Q2). |
| B2-M3 | **Seven-stage Tower of Babel Tournament** | Fatal 4-Way: Bannon vs Atlas, El Toro, Rey Fuego (stage TXT-GREP) | Tournament, 7 stages; Fatal 4-Way stage named | The Tower of Babel is a tournament, not one match — build as a 7-stage chapter chain |
| B2-M4 | **TLC Scaffold Match atop the Tower** | Bannon vs "The Executioner" (Cain Elias) | TLC Scaffold Match | Atop the Tower — Tower vs Tower of Babel identity unresolved (see Labyrinth spec §5) |

Book 2 arc: AWE (Bannon, champion) vs JPCW (Combs) — the corporate proxy war. Legion of Assets teased at the end by Combs.

### Book 3 — The War of Warped Corruption
Source: `Off The Top Rope Book 3_ ... .txt` (2,966 lines + 769 final chapters), `canon/03_book3_war_of_warped_corruption.md`.

| # | Match / event | Participants | Type | Notes |
|---|---|---|---|---|
| B3-M1 | **Corporate Elite Six-Man match** | TXT-GREP (Corporate Elite vs TXT-GREP) | Six-Man Tag | Named only; participants/outcome TXT-GREP |
| B3-M2 | **NWC "Tag Match of Isolation"** | TXT-GREP | Tag Match of Isolation | **Rules GAP** — "Tag Match of Isolation" has no rules in any accessible source; needs owner rules call (same as Life in Limbo, §5 Q1) |
| B3-M3 | **"Archives Annihilation Match"** | Bannon vs The Vandal | Archives Annihilation | Aftermath (book fact): the JPCW/AWE Archives become the Alliance's new HQ |
| B3-M4 | **"Final Test of Loyalty" — Loser-Leaves-JPCW-Forever** | Bannon vs Stick-Up | Loser Leaves Town (JPCW) | Stipulation is the story — loser leaves JPCW forever |
| B3-M5 | **Inaugural main event, "Architect vs. Nihilist"** | Bannon vs Mr. Zero Point | Singles, main event | **The Core is founded** — Bannon hands JPCW ownership to Kenji Saito and founds the independent promotion The Core. This match launches The Core; unlock: `bannon.json` arena + The Core as a promotion |

Book 3 arc: the four-faction structure (Alliance / Corporate Structure / Agents of Chaos / Independent Variables); NWC — The Vandal + Cassian Thorne.

### Book 4 — Core Unlocked (Parts 1 & 2)
Source: `Off The Top Rope Book 4_ Core Unlocked.txt` + `pt 2.txt`, `canon/04_book4_core_unlocked.md`. Full spec: `bannon-dynasty-labyrinth-spec.md`.

| # | Match / event | Participants | Type | Notes |
|---|---|---|---|---|
| B4-M1…M7 | **Labyrinth gatekeeper matches** (7 layers, 7 rings) | The Resistance / challenger vs Masterpiece gatekeepers (Minotaur, Radiant Child, Starry Knight, Surrealist — pool of 4, **4-vs-7 problem**: 7 layers, 4 named gatekeepers) | Gauntlet queue, one Key per ring | Per-layer gatekeeper / Key / ring / look all GAP until the Book 4 TXT grep. Build as a Gauntlet chapter chain (shared entry-queue state machine). Do NOT assign a gatekeeper to a layer until grepped. |
| B4-M8 | **50-person "War Games" Tournament Turmoil** | 50 persons, TXT-GREP roster | War Games, two rings, one cage, Tower roof, Bk 4 finale | Warden Jack Slade's stipulation. Team split / entry / win condition / roof all GAP. **Scale:** 50 exceeds every commercial reference (AKI 40, WE 30) — prove 30 live before promising 50; live play today is 1v1 only. Sim-first chapter until live multi-man lands. |

Book 4 arc: Core vs The Dynasty (Kray-Z, Ronye, Stan Combs, Edwin Kennedy, enforcer Krusha P); Dynasty's private Island → seven-layer Labyrinth → Tower roof. Show rule (Book 4's own text): every show/PLE/PPV, even weekly/recurring, is a full-card event broadcast with intros, low/mid/high-card matches, openers, promos and backstage segments — **that rule is Story Mode's chapter format for every book**, not just Book 4.

### Book 5 — Level 99 (Parts 1 & 2)
Source: `Book 5_ Level 99.txt` (1,912) + `(1)` variant (8,421) + `Pt. 2.txt` (5,783), `canon/05a_book5_level99_part1.md`, `canon/05b_book5_level99_part2.md`.

| # | Match / event | Participants | Type | Notes |
|---|---|---|---|---|
| B5-M1 | **THE CRASH — winner-take-all War Games for the Admin Keys** | Finxsse vs Zero Point (ladder match, inside THE CRASH); Iida vs Saito; Jager silenced by Shinobi's "Mute Strike" | War Games + ladder match (Finxsse beats Zero Point in a ladder match) | Admin Keys ≠ Labyrinth Keys — different keys, different book. Do not conflate. |
| B5-M2 | **King of the Pit tournament, Cooling Tower** | Finals: Triple X vs Finxsse (Bk 5 Pt 2 Ch. 58) | Tournament, King of the Pit | At The Pit — steel cable ropes (`canon_the_pit.json`) |
| B5-M3 | **The Battle of the Banyan** | TXT-GREP | TXT-GREP | Roots of the Great Banyan Tree; participants/outcome TXT-GREP |
| B5-M4 | **Chapter 100 — "The Last Bell & The Kayfabe Protocol"** | Bannon vs Commander John Ford ("Super Cena" AI-android) | No-rules mud-war | Bannon pins Ford with the **One-Winged Angel**; Ford exiled by raft to Hollywood; Bannon seals the Island (Kayfabe Protocol). Book 5 finale. |

Book 5 arc: The Island / Neon Olympus under Shinobi (Jaleel), the Admin — AR overlay (HUD stats, buffs, debuffs, XP, cheat codes) governs matches; Warlord Era territories after the EMP (Iron Directorate, Gallery, Noise, The Pit); The Administration (President Ronald Slump + Kennedy family); Slaughterhouse; NWC; Dynasty challenged at THE CRASH. Level 99 Arena: floating magnetic platform, AR cloud city, miles above the Pit — its own arena AND a place in Island mode AND inside the SHINOBI Island preset (owner, 2026-11-22). Weekly shows (Book 5, verbatim): MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, FRIDAY NIGHT JPCW, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE UNLOCKED, MONDAY NIGHT IRON, WEDNESDAY NIGHT VOGUE.

### Book 6 — Kayfabe Is Real (Hollywood, Heaven, and Hell)
Source: `Book 6_ Kayfabe Is Real ... .txt` Pt 1 (1,037, **incomplete — ends after Chapter 7, "Next Step: Chapter 8" teaser never written**) + Pt 2 (3,083), `canon/06_book6_kayfabe_is_real.md`.

| # | Match / event | Participants | Type | Notes |
|---|---|---|---|---|
| B6-M1 | **Temple tag match** | Shinobi + Stick-Up vs Vato and Razor | Tag, El Jefe's underground lucha Temple (Mexico border) | The Vandal transformed by the glowing Mayan Title Belt into a chaos-avatar (in/around this match — TXT-GREP for exact placement) |
| B6-M2 | **Banyan Ring main event** | Finxsse vs Hall Nighter | Singles, Banyan Ring | Finxsse defeats Hall Nighter |
| B6-M3 | **Elias Brothers double chokeslams** | Cain + Vain Abel Elias (vs TXT-GREP) | Tag / spot | Book-verified (Book 6); Vain Abel confronts Stick-Up as a false-gospel preacher (promo/cutscene, not necessarily a match) |

Book 6 arc: Sector 7 / The Island (ruled in fact by Bannon, administered as a simulation by Shinobi + Jager); Heaven / Resistance + Invasion squad (Judas Messiah, Cain Elias, Stick-Up, Trap Shinobi); The Mainland (President Ronald Slump, Stan Combs, General Vance, The Boulder, Agent Smith; Slump's Cabinet — Triple X, The Tycoon); First Presidential Debate as Monday Night Wars (Bk 6 — a promo/debate chapter, not a match).

### Book 7 — title unknown
- A 259-line file was read in full 2026-11-20 (re-sweep lane) and cites Curtis Bowe's "feral butcher gimmick" and Nikolai Petrenko ("breathing his own air", an ally saved from the feral state). **No `canon/*.md` summary, no filename/title recoverable by search, no matches named in any accessible source.**
- Story Mode status: **GAP — locate the file, write its canon summary, extract its matches, then build its chapters.** Do not build Book 7 chapters from two character names. Owner, 2026-11-22: if there is no Book 7, there is no Book 7 — do not invent one.

### Preface material (before Book 1)
- Owner: start from Book 1 **and everything in all the TXT files that prefaces Book 1**. No preface file is named in any accessible source. **TXT-GREP step:** list every `.txt` in the books folder / Drive, in order, before Book 1 — cast file (`canon/00_cast_and_world.md` exists as a summary), world-builder file, any prologue/intro. Each preface file becomes a Story Mode prologue chapter (cutscene + tutorial match if it contains one, otherwise cutscene only). If a preface file contains no match, it is a cutscene chapter, not a skipped file.

## 4. How to rewrite it better — the real-writer rules (do not change the story)

Owner: use actual wrestling research and actual writer research. Write Story Mode better than the books, like a real writer. Don't change too much — fix what sounds too AI-made in the dialogue, in the settings, and in how it is.

### 4a. Wrestling research — what "real" means here
- **Promo logic:** a promo must want something (a title, revenge, respect, money, survival) and say it in one clean idea, not list three ideas. Real wrestling promos repeat one line, not five. If a book promo lists, cut it to the one line the character would actually say, and keep the rest as a cutscene beat only if the TXT says it.
- **Match psychology:** a match is a story in three parts (shine / heat / comeback), not a list of moves. Objectives in Story Mode must follow that shape: the book spot belongs in the heat or the comeback, not at random. If the TXT gives only a finish, the chapter objective is the finish; do not invent a shine/heat sequence the book never describes.
- **Kayfabe / reality:** Book 6 is literally called "Kayfabe Is Real". Keep the books' rule straight in every chapter: what the crowd sees, what the characters know, and what is real in the world are three different things, and the dialogue must know which one it is in. AI-made dialogue collapses them into one voice. Flag every line that does.
- **Names and places:** use the book's names exactly (AWE, JPCW, The Core, BUC, Lucha Eternal, etc.). Do not modernise, do not Americanise, do not "fix" a name that sounds odd — odd names are canon. Only fix grammar and repetition, never the name.
- **Real-world wrestling reference (design, not canon):** Dusty Rhodes WarGames (1987, two rings, one cage, staggered entries, submission/surrender originally); TNA six-sided ring (smaller, "less room to run the ropes"); AAA Hexágono (trios/high-flying); Pride FC (ring, not cage, 10-minute first round, soccer kicks/stomps — for the Pride-style chapter the owner named, 2026-11-22); UFC octagon (30 ft, always the octagon for a UFC-type show). Use these to make a chapter *feel* right; never present them as book fact.

### 4b. Writer research — what "too AI-made" sounds like, and the fix
These are the tells to hunt for in the TXT, line by line, as each book is built:

| AI tell | Example shape (not a book quote) | Real-writer fix |
|---|---|---|
| **List dialogue** — a character explains the plot in a list | "First we must do X, second Y, third Z, and that is why…" | One want, one line. The rest becomes action, not speech. |
| **Thesaurus adjectives** — three adjectives where one would do | "the dark, ominous, foreboding, shadowy tower" | Pick the one true adjective. Cut the other two. |
| **"As you know" exposition** | "As you know, brother, the Dynasty has ruled…" | People who know don't say "as you know". Cut it; let the scene show it. |
| **Moral summary at the end of a scene** | "And that is when I learned that loyalty…" | End on the action, not the lesson. Let the player feel it. |
| **Every character sounds the same** | Kennedy, Combs, Bannon, Stick-Up all speak in the same long sentences | Voice per character: Kennedy = corporate, short, cold. Stick-Up = street, short, direct. Bannon = plain, stubborn. Shinobi = playful, fast. Jager = bard, sings/raps the line. If two characters are interchangeable on the page, rewrite one. |
| **Settings described, not felt** | A paragraph describing the Labyrinth walls | One concrete detail (cold stone, torch smoke, the Key is heavy) + what the character does in it. |
| **"Suddenly" / "little did they know"** | "Suddenly, everything changed…" | Cut "suddenly". Just change it. |
| **Repeating the book title in dialogue** | Characters saying "Life in Limbo" to each other | People don't say the book title. The title is for the chapter card, not the dialogue. |

- **Rule:** every rewritten line keeps the book's meaning, the book's outcome, and the book's names. Only the *telling* changes. If a rewrite would change who wins, who turns, or what happens next, it is not a rewrite — it is a new story, and it does not go in.
- **Rule:** if a line is already good, leave it alone. "Better than the books" does not mean rewriting every line — it means fixing the lines that sound AI-made and leaving the good ones.

### 4c. What is flagged, not fixed, in this plan
- Everything in §2d, §3 (GAP rows), and §5. Those are owner questions, not rewrites.
- The Book 4 "Master Summary" discrepancy (labels its arc "END OF BOOK 3: THE ISLAND ARC" despite being Book 4) — flag, do not resolve by editing the book. Ask the owner whether Book 4's arc is the end of Book 3's Island arc or its own arc.
- Book 6 Pt 1 ends after Chapter 7 with a "Next Step: Chapter 8" teaser never written — flag: is Chapter 8 onward in Pt 2, or is there a missing middle? Do not bridge it with invented chapters.

## 5. Owner questions (flagged as we go — ask, do not invent)

1. **Life in Limbo Match rules (Book 1, B1-M1):** what are the rules? What makes it a "Life in Limbo" match rather than a normal match? (Same question, same answer, for **Tag Match of Isolation**, Book 3, B3-M2.)
2. **Zero Point's death (Book 2, B2-M2):** Zero Point dies impaled on rebar in a 1h45m crane match. Is that a real death in canon, a worked/kayfabe death, or a death that is later undone? He appears again in Book 3 ("Architect vs. Nihilist", Bannon vs Mr. Zero Point) and Book 5 (Finxsse beats Zero Point in a ladder match at THE CRASH) — so how does he come back? Do not build the crane match as a playable "win" until this is answered.
3. **4-vs-7 gatekeepers (Book 4):** seven layers, four named Masterpiece members. Are there three more gatekeepers in the full Book 4 text, or do only four rings have a named gatekeeper? (Settle first by the TXT grep — §6.)
4. **Tower identity (Books 2 vs 4):** is Book 4's Tower the Tower of Babel from Book 2, or a different tower? (TXT grep first.)
5. **War Games team split / win condition (Book 4 finale):** 50-person, two rings, one cage — what is the team split, entry order, and win condition? And is it live-playable or sim-only at 50?
6. **Book 7:** is there a Book 7? If the 259-line file is not a book, what is it?
7. **Preface files:** what TXT files preface Book 1, in what order? (TXT list first — §6.)
8. **Any line that sounds too AI as we build each book:** per the owner's instruction, flag it and ask as we go, book by book, rather than batching all of them at the end.

## 6. Build order and wiring (branch → PR, CHECKPOINT first)

1. **TXT grep / inventory (VM or checkout, no owner action):** list every OTTR `.txt` in order (preface → Book 1 → … → last book, including Book 7's file if it exists). Grep each for match names, stipulations, participants, outcomes, and chapter numbers. Fill the tables in §2–§3 with file + line per fact. Anything the grep does not return stays GAP.
2. **Book 1 chapters first:** `StoryMaster` + `StoryModeConfig` + `STY_B1_000…` chapter files, one per match in §2b (plus the TXT-grep matches), each with objectives from the TXT, cutscene text in the cleaned voice (§4), arena (`awe.json` etc.), unlocks (§2c).
3. **Books 2–6 in order:** same pattern, one book at a time, owner questions (§5) asked as they arise in that book — not all up front.
4. **Book 7 last, only if it exists.**
5. **Engine wiring:** Story Mode as a modes-hub entry (`BANNON_2K26_MODES.html` / `assets/modes/wwe2k26-modes-registry.json` — Showcase entry renamed Story Mode); chapter files as data (not code) so a new book is a data PR, not an engine PR; objectives wired to the fight engine (`startFight` + objective checks, not just win/lose); unlocks to localStorage (offline — no live-service); cutscenes via CutsceneAssembly / GhostWriter refs once their contents are decoded (both are missing today — see §1).
6. **Prove it:** one chapter, one proof, one PR — play B1-M1 (or the first TXT-grep Book 1 match) live, objectives pass, cutscene plays, unlock lands, then the next chapter. Do not build all seven books before proving Book 1.
7. **Deploy rule:** new Story Mode data paths go in **both** deploy lists (`build_deploy_tree.py` WHOLE_DIRS and `bundle_apk_assets.cjs`) in the same PR, or they 404 on phone/APK.

## 7. Sources

- `bannon-ottr-promotions-arenas.md` §1 (book list, 7 books), §4 (per-book factions/events), §6 (build list) — sole source for all book facts in this plan.
- `bannon-missing-arenas.md` §1–§2, `bannon-dynasty-labyrinth-spec.md` — Book 4 / Labyrinth / War Games detail.
- `bannon-2k26-show-universe-island.md` §2.5 (Showcase: Punked, 89 files), §4.3 (Showcase structure is the pull) — 2K26 structure.
- `bannon-matchtypes-expanded-wiring.md` §5, `bannon-matchtypes-other-games-setup.md` §4 — match-type / Gauntlet / War Games engine mapping.
- Owner decisions, 2026-11-22 (MEMORY.md): Story Mode rename + build-from-books + rewrite-better + flag-AI-as-we-go; weekly show names / 6 canon companies are in the books; cage matches do not belong to a brand; Level 99 Arena is all of that; Q7 missing arenas (Dynasty's Labyrinth first).
- **Not a source:** any match, chapter number, outcome, or line of dialogue not in the summaries above. Those are TXT-GREP or GAP, labelled as such throughout.
