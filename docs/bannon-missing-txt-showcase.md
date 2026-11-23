# Bannon missing-list lane 1 — TXT grep + 2K22–25 Showcase files

Date: 2026-11-22. Lane: bannon-missing-txt-showcase. Owner: Marquis Whitacre.
Repo: mhvnsnt/Bannon (private), main `eb352e4` (verified via authenticated GitHub MCP).

## 0. Headline — the prior "not found" is overturned

**The OTTR `.txt` book files WERE found — in the repo itself, at the repo root, on main.**
Prior lanes reported no OTTR `.txt` on disk and raw/API fetch 404 unauthenticated.
That 404 was an *unauthenticated* fetch. The GitHub connector in this workspace
is connected and authenticated, and its `get_file_contents` / `search_code` read
tools return the private repo fine. All 18 OTTR `.txt` files were downloaded
through that connector to `~/workspace/bannon-ottr-txt/` and the §1c grep
**was run**. Nothing in this file is invented: every count below is traceable
to a downloaded file + line number.

**Verified totals (this lane, grep + line review):**

| Book | Lines (canonical files) | Verified matches fought in the book | Prior floor |
|---|---|---|---|
| Preface (cast + world builder) | 624 | **0** (reference docs, no matches) | 0 |
| Book 1 — Life In Limbo | 2,675 | **14** | 3 |
| Book 2 — Structural Collapse / Tower of Babel | 2,164 | **15** (17 if the early outline counts — see §3b) | ≥10 |
| Book 3 — War of Warped Corruption | 2,966 + 769 final = 3,735 | **31** | 5 |
| Book 4 — Core Unlocked | 4,071 + 2,889 = 6,960 | **34** | 8 |
| Book 5 — Level 99 | 1,912 + 8,421 + 5,783 = 16,116 | **21** (≥23 — 2 named but unlocated, see §4) | ≥6 |
| Book 6 — Kayfabe Is Real | 1,037 + 3,083 = 4,120 | **21** | 2 |
| Book 7 — The God Within (Act 3.5 & New Game Plus) | 259 | **0** wrestling matches (1 boss encounter) | 0 |
| **TOTAL** | **36,653 canonical lines** (41,876 incl. variants) | **136** | **27 named / ≥34 playable** |

**136 verified book matches vs 88 total Showcase base slots (all five WWE
Showcases combined). The books now exceed the entire five-game Showcase base
by 48 matches.** The chapter schema must extend past the base — `STY_Bx_yyy`
already allows it (see §5). Do not quote 34 anywhere anymore; 34 was the
summary floor. 136 is the grep-verified count, and B5 is still likely
undercounted (CRASH Parts II–IV not fully itemised).

**2K22–25 Showcase files: still ZERO anywhere.** No 2K22/2K23/2K24/2K25
Showcase file exists in the repo, in `~/workspace`, or in `~/workspace/bannon-mods/`
(verified §5). The guide-only chapter schema in §5 is labelled REBUILD, not a pull.
Correction to prior docs: even 2K26's "89 files in hand" is a **path registry**,
not binaries — `Features/Showcase/` does not exist in the repo on main or on
`muse/web-upgrade`, and the registry itself says "No .jsfb binary was parsed here"
(§5.2).

## 1. TXT inventory — what was found, where, exact sizes

Source: repo root, main `eb352e4`, listed with `get_file_contents path:""`.
Downloaded via the GitHub MCP read tool to `~/workspace/bannon-ottr-txt/`
(18 files, 3.5 MB total). SHA-256 (first 12 hex) is of the downloaded text.

### 1a. Canonical book files (the grep set)

| # | Repo filename (exact, repo root) | Bytes | Lines | sha256 | Role |
|---|---|---|---|---|---|
| P1 | `Off The Top Rope cast and characters .txt` | 47,725 | 436 | `360d654e3b0f` | Preface: cast/characters reference |
| P2 | `off the top rope book 1 2 and 3 world builder.txt` | 20,187 | 188 | `a5683867fc52` | Preface: world builder, Books 1–3 |
| 1 | `Off The Top Rope_ Life In Limbo Book 1.txt` | 382,361 | 2,675 | `a349c9a4d7d6` | Book 1 (full, incl. numerology preface; Ch. 1–23) |
| 2 | `Off The Top Rope Book 2_ The Structural Collapse & The Tower of Babel .txt` | 310,572 | 2,164 | `d224fe379740` | Book 2 |
| 3 | `Off The Top Rope Book 3_ The War of Warped Corruption.txt` | 365,365 | 2,966 | `197b01bd7321` | Book 3 (main) |
| 3b | `Off the top rope_ book 3 final chapters.txt` | 76,683 | 769 | `fc5b72568bf4` | Book 3 final chapters (overlaps main ending) |
| 4a | `Off The Top Rope Book 4_ Core Unlocked (1).txt` | 288,645 | 4,071 | `072a15dca252` | Book 4 part 1 (Ch. ~1–72) |
| 4b | `Off The Top Rope Book 4_ Core Unlocked pt 2.txt` | 168,592 | 2,889 | `97df665d557c` | Book 4 part 2 (Ch. 70–91+) |
| 5a | `Book 5_ Level 99.txt` | 105,964 | 1,912 | `570e87ebe4e5` | Book 5 (early draft, Ch. ~1–66) |
| 5b | `Book 5_ Level 99 (1).txt` | 456,409 | 8,421 | `85779485b073` | Book 5 (fuller redraft, Ch. 1–91) |
| 5c | `Book 5_ Level 99 Pt. 2.txt` | 295,283 | 5,783 | `d9bfbc786169` | Book 5 part 2 (Ch. 55–100) |
| 6a | `Book 6_ Kayfabe Is Real _ Hollywood, Heaven, and Hell.txt` | 56,388 | 1,037 | `a2d43f89f4f8` | Book 6 part 1 (incomplete, ends Ch. 7) |
| 6b | `Book 6_ Kayfabe Is Real _ Hollywood, Heaven, and Hell pt 2.txt` | 142,000 | 3,083 | `2b429feb1a13` | Book 6 part 2 |
| 7 | `Off The Top Rope Book 7_ The God Within (Act 3.5 & New Game Plus).txt` | 26,137 | 259 | `df34be53c419` | **Book 7 — title FOUND** (was "filename/title unknown") |

### 1b. Variants / non-book files (downloaded, NOT in the canonical grep set)

| Repo filename | Bytes | Lines | sha256 | Verdict |
|---|---|---|---|---|
| `Off The Top Rope_ Life In Limbo Book 1 (1).txt` | 382,362 | 2,676 | `ee606d427bc9` | Duplicate of Book 1 — differs by exactly **1 blank line** (line 7). Do not count twice. |
| `(no preface) Off The Top Rope_ Life In Limbo Book 1 (book only no preface).txt` | 271,511 | 1,898 | `d2eac35bd91a` | Subset of Book 1 (book-only, preface stripped). Do not count twice. Note: root listing shows this name twice (271,511 B and 274,894 B); only the 271,511 B copy was downloaded — the second listing entry is unresolved, flag for the build lane. |
| `Off The Top Rope Book 4_ Core Unlocked.txt` | 19,041 | 177 | `4ca7fc81e30e` | Planning note for Book 4 (show/format planning), not book text. Excluded. |
| `Book help idea Off the top rope improvements tips and honest feedback from claude.txt` | 46,999 | 472 | `84ab71d18e25` | Feedback/critique doc, not a book. Excluded. |

### 1c. Drive check (connected Google Drive account, 2026-11-22)

Searched by name and full text: `Off The Top Rope`, `OTTR`, `Life In Limbo`,
`Level 99`, `Bannon`, and all `text/plain` files. **Result: 0 files.**
No OTTR book file, no cast/world-builder file, no Bannon file of any kind in
the connected Drive account. Drive is NOT a source for the TXTs — the repo is.
No Drive copy step is needed. (If the owner has the books in a different Google
account, that account is not connected here; the repo copy is complete, so
this does not block anything.)

### 1d. Canon summaries (repo `canon/`, verified present on main)

`canon/00_cast_and_world.md`, `01_book1_life_in_limbo.md`,
`02_book2_structural_collapse.md`, `03_book3_war_of_warped_corruption.md`,
`04_book4_core_unlocked.md`, `05a_book5_level99_part1.md`,
`05b_book5_level99_part2.md`, `06_book6_kayfabe_is_real.md` — all present.
No `canon/07` summary exists. There is a `canon/godwithin/` directory
(contents not yet listed — build lane should list it; Book 7 has no canon
summary yet).

## 2. Method — the §1c grep, run verbatim, plus line review

Grep from `bannon-story-mode-showcase-base.md` §1c, run verbatim on the
downloaded folder `~/workspace/bannon-ottr-txt/`:

```bash
find . -iname '*.txt' -exec wc -l {} + | sort
grep -n -i -E 'chapter [0-9]+|match|vs\.? |versus|championship|tournament|war ?games|gauntlet|ladder|tlc|scaffold|i quit|loser leaves|fatal|triple threat|tag team|six-man|battle royal|rumble|crane|no-rules|mud-war|annihilation|isolation|limbo' \
  *.txt > story-mode-grep.txt
grep -c -i -E 'match' *.txt
```

Saved outputs in `~/workspace/bannon-ottr-txt/`:
- `story-mode-grep.txt` — **4,705 lines** (all files incl. variants).
- `match-candidates.txt` — 2,293 lines: §A card/result lines (492),
  §B all `vs` lines (797), §C other `match` lines (1,004).

Per-file §1c pattern-hit counts (canonical set):

| File | Pattern hits | `match` lines |
|---|---|---|
| Book 1 | 427 | 162 |
| Book 2 | 402 | 191 |
| Book 3 (+ final) | 698 + 125 | 335 + 67 |
| Book 4 (1) + pt 2 | 397 + 273 | 128 + 62 |
| Book 5 + (1) + Pt. 2 | 147 + 711 + 420 | 47 + 210 + 102 |
| Book 6 + pt 2 | 51 + 203 | 9 + 55 |
| Book 7 | 5 | 3 |
| Cast + world builder | 19 + 14 | 7 + 6 |

**Counting rules applied (from §1c, enforced):** a match counts when two or
more people actually fight it in the book — in the ring, on a crane, on a
scaffold, in the mud. A promo, a debate, a challenge, a match only talked
about, or a brawl explicitly labelled "not a match" does NOT count. A
tournament counts one chapter per match in it. A multi-man match counts as
one match, one chapter. **Dedup rules added for this corpus:** (a) the same
match listed in a card, then written out in prose, then listed again in a
revised card counts ONCE; (b) the same match appearing in two draft variants
of the same book (Book 1 vs Book 1 (1); Book 5 vs Book 5 (1); Book 3 vs
Book 3 final chapters) counts ONCE; (c) a match announced/planned but never
fought in the file goes in §4 (planned), not in the total; (d) astrology
"X vs Y" lines (Mars in Virgo vs Mars in Aries), theme lines (Chaos vs
Structure), and debate lines do NOT count.

**Corpus warning (read this before building):** these files are collaborative
AI-assisted brainstorming transcripts, not clean manuscripts. They interleave
meta/authorial notes, numerology/astrology tables, outline tables, and prose
chapters, and they contain **multiple divergent drafts of the same story**
inside one file (Book 2 has two different 30-chapter outlines; Book 5 has
three overlapping drafts; Book 3 repeats whole show cards with revisions).
Counts below are distinct match *identities* (participants + stipulation +
event) across the file as a whole. Where two drafts disagree, the table says
so and the build lane needs the owner's canon call — see §3b, §4.

## 3. The count — all matches per book, with file + line

File shorthand: `B1` = `Off_The_Top_Rope__Life_In_Limbo_Book_1.txt`,
`B2` = `Off_The_Top_Rope_Book_2__The_Structural_Collapse___The_Tower_of_Babel.txt`,
`B3` = `Off_The_Top_Rope_Book_3__The_War_of_Warped_Corruption.txt`,
`B3f` = `Off_the_top_rope__book_3_final_chapters.txt`,
`B4a` = `Off_The_Top_Rope_Book_4__Core_Unlocked__1_.txt`,
`B4b` = `Off_The_Top_Rope_Book_4__Core_Unlocked_pt_2.txt`,
`B5a` = `Off_The_Top_Rope_Book_5__Level_99.txt`,
`B5x` = `Off_The_Top_Rope_Book_5__Level_99__1_.txt`,
`B5b` = `Off_The_Top_Rope_Book_5__Level_99_Pt__2.txt`,
`B6a` = `Off_The_Top_Rope_Book_6__Kayfabe_Is_Real___Hollywood__Heaven__and_Hell.txt`,
`B6b` = `Off_The_Top_Rope_Book_6__Kayfabe_Is_Real___Hollywood__Heaven__and_Hell_pt_2.txt`,
`B7` = `Off_The_Top_Rope_Book_7__The_God_Within__Act_3_5___New_Game_Plus_.txt`.
All files live in `~/workspace/bannon-ottr-txt/`.

### 3a. Preface — 0 matches

Cast file (436 lines) and world-builder file (188 lines) are reference docs.
3 `vs` lines in the cast file are all thematic ("Quiet servitude vs manic
destruction"). No match is fought in either file.

### 3b. Book 1 — Life In Limbo — 14 matches

| # | Match | File:line |
|---|---|---|
| B1-M1 | Marquis & Stick-Up, tag match #5 (narrated; Stick-Up clips opponent) | B1:1322 |
| B1-M2 | Marquis & Stick-Up, tag match #6 — **won the Tag Titles** (German Suplex Bridge + Swanton Bomb) | B1:1326 |
| B1-M3 | Marquis & Stick-Up, tag title defense #1 (7th match) | B1:1331 |
| B1-M4 | Marquis & Stick-Up, tag title defense #2 (8th match) | B1:1331 |
| B1-M5 | Bannon vs The Jester — **Bannon loses by DQ** (Maime unleashed, "Birth of Maime") | B1:577 |
| B1-M6 | Grixf vs Machine Tiger (Nolan Starks) — Grixf wins by cheap pin | B1:1788 |
| B1-M7 | Finxsse vs Tightrope (Jayda) — Finxsse wins by powerbomb | B1:1796 |
| B1-M8 | Finxsse vs Chainlink — Finxsse wins by pinfall (low blow + Chain Snatcher) | B1:1915 |
| B1-M9 | Bannon vs Finxsse, Ch. 12 "The Executioner's Symphony" — Bannon wins | B1:1962 |
| B1-M10 | Bannon vs Cold Frost (Alex) — singles, Bannon dismantles him limb-by-limb | B1:1780 |
| B1-M11 | **Life in Limbo Match**, Bannon vs Stick-Up, Ch. 16 (60-minute war, Cell + barbed-wire fence) | B1:2155 |
| B1-M12 | Bannon vs Grixf, **I Quit Match** — "The Purity of Pain" | B1:2394 |
| B1-M13 | **Triple Threat, AWE World Heavyweight Championship**, Bannon vs Zenith vs Cold Frost, Ch. 22 (40-min war; Bannon pins Zenith) | B1:2511 |
| B1-M14 | Bannon vs Chainlink, title defense, Ch. 23 — Bannon pins Chainlink (Flying Headbutt) | B1:2584 |

Notes: tag-run matches #1–4 are implied, never narrated — not counted.
B1:1670 ("stood over the defeated body of Reverend Stick Up") is the Limbo
match aftermath, not a separate match. The full file includes a ~777-line
numerology/astrology preface before the prose; the no-preface variant
(1,898 lines) is the book-only text.

### 3c. Book 2 — Structural Collapse / Tower of Babel — 15 matches (17 on the early outline)

**Draft warning:** B2 contains TWO 30-chapter outlines that disagree. The
early outline (file L42–83) and the revised "final" 30-chapter outline
(L154–195) list different matches for Chapters 19 and 21. The table below
uses the **revised** outline (the file presents it as the final outline) plus
the Ascension/Babel prose. If the owner treats the early outline as canon,
add 2: Ch. 19 Tag Team Tournament Final (Bannon/Atlas vs Stan's Corporate
Team, L68) and Ch. 21 Stick-Up wins another sanctioned match (L70) → **17**.

| # | Match | File:line |
|---|---|---|
| B2-M1 | Bannon (World Champ) defeats a minor challenger — title defense, Ch. 1 | B2:154 |
| B2-M2 | Bannon vs Atlas, Non-Title Pure Wrestling Rules, Ch. 4 — Atlas taps to the Architect's Vice (prose L440–446) | B2:157 |
| B2-M3 | Bannon & Atlas vs Zero Point & Random Ally, tag, Ch. 8 | B2:165 |
| B2-M4 | Zero Point defeats Atlas, Unsanctioned Street Fight, Ch. 11 | B2:168 |
| B2-M5 | Bannon defends the title vs a challenger (solo), Ch. 13 | B2:170 |
| B2-M6 | Cyborg Stick-Up defeats a beloved face — return match, Ch. 16 | B2:177 |
| B2-M7 | Elimination Final: Bannon & Atlas vs Zero Point and allies, Ch. 20 | B2:181 |
| B2-M8 | **Final War / AWE's Soul Match (Extreme Rules)**: Bannon & Atlas vs Stick-Up & Zero Point, Ch. 27 | B2:192 |
| B2-M9 | Ascension Tournament Stage 1: Bannon vs Masato "The Silent Samurai" Iida | B2:1424 |
| B2-M10 | Ascension Tournament Stage 2: Bannon vs Kiko "The Ghost" Tanaka — Bannon pins Kiko (Small Package) | B2:1493 |
| B2-M11 | Ascension Tournament Final (Stage 3): Bannon vs **Cyborg Stick-Up** at the Apex Pinnacle, for the AWE World Championship | B2:1539 |
| B2-M12 | Tower of Babel Stage 1: Bannon vs Finxsse | B2:1594 |
| B2-M13 | Tower of Babel Stage 2 — **Crane match**: Bannon vs Mr. Zero Point on the suspended crane (Zero Point dies on the rebar; file says "at the one-hour mark" + extended detail — the "1h45m" figure from the summary is NOT in this file) | B2:1647 |
| B2-M14 | Tower of Babel Stage 3 — Electrified Grids: Bannon vs The Silver Blade (~1h30m) | B2:1741 |
| B2-M15 | Tower of Babel Stage 4 — **Fatal 4-Way Elimination**: Bannon vs Atlas vs El Toro de Oro vs Rey Fuego (Fuego out, Toro taps, Atlas submits — Bannon wins, advances to the championship) | B2:1778 |

Not fought in this file (see §4): the TLC Scaffold final (announced L1781,
never fought — the file ends with the Tower collapsing), Babel Stages 5–6
(never named or fought). The tower-collapse "Alliance's Last Fight" brawl
(L2100–2164, vs Chainmail/Zenith/Machine Tiger + Zero Point + Cain Elias) is
a fight scene, not a match — not counted. Grixf "locked in a philosophical
submission with a lower-card wrestler" (L2100) is a background gag — not counted.

### 3d. Book 3 — War of Warped Corruption — 31 matches

Book 3 is written largely as full JPCW show cards with results. The same show
is sometimes listed twice (card, then revised card, then prose write-up);
each identity below is counted once. `B3f` repeats the ending (Six-Man
aftermath, Isolation, Architect vs Nihilist) — no additional matches except
the Isolation participants it confirms.

| # | Match | File:line |
|---|---|---|
| B3-M1 | Cain Elias defeats Kenji Saito (The Masterpiece) for the vacant title (Ch. 1; finish revised to pinfall after Tombstone Piledriver, L73) | B3:31 |
| B3-M2 | **Triple Threat, vacant JPCW Intercontinental Championship**: The Great White North vs Cold Frost vs Sombra Negra | B3:128 |
| B3-M3 | **Vacant JPCW Openweight Championship**: Masato Iida vs Ryuji Tatsu — Iida wins by pinfall | B3:130 |
| B3-M4 | Punitive match: Cody Callahan vs Chainmail — Chainmail wins by pinfall | B3:131 |
| B3-M5 | **JPCW Tag Team Championship defense**: The Shaolin Shadow & The Ghost of Lahore (c) vs (opponents not named in the row — GAP) | B3:177 |
| B3-M6 | Zenith vs Local Japanese Talent — squash win for Zenith | B3:178 |
| B3-M7 | **Last Man Standing**: Grixf vs Ryuji Tatsu — Grixf wins by KO | B3:242 |
| B3-M8 | **Vacant JPCW Openweight Championship**: Machine Tiger vs Kiko Tanaka — Tiger wins by pinfall (title-line conflict with M3: the Openweight is "vacant" twice — draft inconsistency, flag for build lane) | B3:243 |
| B3-M9 | **Vacant JPCW Cruiserweight Championship**: Finn "The Priest" Mac vs Rey Fuego | B3:244 |
| B3-M10 | **JPCW TV Championship**: Captain Unity (c) vs El Toro de Oro — Unity retains by pinfall | B3:308 |
| B3-M11 | Finn Mac retains the Cruiserweight Championship (defense #1; opponent not named in the result line — GAP) | B3:321 |
| B3-M12 | **JPCW Women's Championship**: Astrid "The Ice Maiden" vs Kiko Tanaka — Astrid retains by pinfall | B3:325 |
| B3-M13 | **JPCW World Championship rematch**: Cain Elias (c) vs Kenji Saito — Elias retains by pinfall | B3:326 |
| B3-M14 | **JPCW Intercontinental Championship**: The Great White North (c) vs Sombra Negra — North retains by pinfall | B3:399 |
| B3-M15 | Zenith vs Kiko Tanaka (result not stated in the file — GAP) | B3:389 |
| B3-M16 | Semi-main, non-title rematch: Finn Mac (Cruiserweight) vs Machine Tiger (Openweight) | B3:478 |
| B3-M17 | **JPCW World Championship**: Cain Elias (c) vs Machine Tiger — Elias retains by pinfall | B3:511 |
| B3-M18 | **JPCW Tag Team Championship**: The Shaolin Shadow & The Ghost of Lahore (c) vs The Great White North & The Finance Demon | B3:616 |
| B3-M19 | Finn Mac retains the Cruiserweight Championship (defense #2) | B3:625 |
| B3-M20 | Loyalty Test (non-title tag): Finxsse & Stick-Up vs The Shaolin Shadow & The Ghost of Lahore (c) | B3:708 |
| B3-M21 | Finn Mac retains the Cruiserweight Championship (defense #3; squash of an overmatched opponent) | B3:733 |
| B3-M22 | **JPCW World Championship, No DQ**: Cain Elias (c) vs The Vandal (NWC Leader) — Elias retains by pinfall | B3:835 |
| B3-M23 | **Last Man Standing**: Mr. Zero Point vs The Vandal (the Nihilist's debut) | B3:928 |
| B3-M24 | Machine Tiger vs Fury (match in progress in the file; result not stated — GAP) | B3:941 |
| B3-M25 | **5 vs 5 vs 5 Elimination Tag Match** (three factions; participants not fully named — GAP) | B3:1198 |
| B3-M26 | Marquis Whitacre (Bannon) **wins the JPCW World Championship by pinfall** (vs Cain Elias, implied) | B3:1465 |
| B3-M27 | **Archives Annihilation**: Bannon vs The Vandal | B3:2508 |
| B3-M28 | **"Architect vs. Nihilist"**, No Rules, Core inaugural main event: Bannon vs Mr. Zero Point — Bannon defeats Zero Point, founds The Core | B3:2888 |
| B3-M29 | **Six-Man Tag vs the Corporate Elite**: Bannon, Stick-Up & Elias vs the Corporate Elite, Ch. 31 ("The Six-Man Confluence") | B3:2204 |
| B3-M30 | **Tag Match of Isolation**, Ch. 33: Stick-Up & Cain Elias vs Sombra Negra & The Yorkshire Grit — Stick-Up & Elias win by pinfall (participants confirmed in B3f:75–156) | B3:2346 |
| B3-M31 | **Final Test of Loyalty, Loser-Leaves-JPCW-Forever** (AWE title symbolic): Bannon vs Stick-Up, Ch. 37 | B3:2650 |

### 3e. Book 4 — Core Unlocked — 34 matches

Book 4 is written as UNLOCKED broadcasts, PLE cards, gauntlets, and the
Labyrinth/War Games tournament (Ch. 84–89). Repeated retellings of the same
card/bout (the POWER card is listed 3×; the Ring A final is stated 3×) are
counted once.

| # | Match | File:line |
|---|---|---|
| B4-M1 | POWER PLE Match 1, "The Speed of Sound": Rey Fuego vs Hikaru Arashi — Fuego wins (Springboard 450 Splash) | B4a:1287 |
| B4-M2 | POWER PLE Match 2, "The Grudge" (Strong Style): El Toro de Oro vs The Silver Blade — Blade wins | B4a:1290 |
| B4-M3 | POWER PLE Match 3, "Hardcore Showcase" (Falls Count Anywhere): The Yorkshire Grit vs Machine Tiger — Tiger wins (Final Grind off the stage) | B4a:1293 |
| B4-M4 | POWER PLE Match 4, Co-Main, Submission Match: Cain Elias vs Kenji Saito (The Masterpiece) — Elias wins (Gangsta Clutch) | B4a:1296 |
| B4-M5 | POWER PLE Main Event, "War for the Throne", **5-on-5 Survivor Series Elimination, Winner Takes All**: Team Sovereign (Bannon, Vandal, Stick-Up, Finxsse, Atlas) vs Team Dynasty (Mars, Saturn, Krusha P, Chainmail, The Shackle) — Bannon survives 1-vs-3 at the end | B4a:1299 |
| B4-M6 | UNLOCKED inaugural main event: Elias & Finxsse vs The Butcher (Cody's volatile signing) | B4a:323 |
| B4-M7 | Masterpiece gauntlet: Captain Unity vs The Radiant Child | B4a:2507 |
| B4-M8 | Masterpiece gauntlet: The Yorkshire Grit vs The Starry Knight | B4a:2511 |
| B4-M9 | Masterpiece gauntlet: Machine Tiger vs The Surrealist | B4a:2515 |
| B4-M10 | Masterpiece gauntlet: Jager vs The Radiant Child | B4a:2545 |
| B4-M11 | Masterpiece gauntlet: Stick-Up vs The Radiant Child & The Surrealist (handicap) | B4a:2441 |
| B4-M12 | Masterpiece gauntlet: Finxsse vs The Starry Knight | B4a:2443 |
| B4-M13 | The Minotaur's Art Exhibition gauntlet: Minotaur vs a jobber (squash — destroyed, **no pin**; flagged, counts as a fought bout) | B4a:1904 |
| B4-M14 | Minotaur gauntlet: Minotaur vs O'Shea | B4a:2209 |
| B4-M15 | Minotaur gauntlet: Minotaur vs Speedy | B4a:2215 |
| B4-M16 | Minotaur gauntlet: Minotaur vs Jean (recruited as **The Starry Knight**) | B4a:2226 |
| B4-M17 | Minotaur gauntlet: Minotaur vs Vincent (recruited as the Surrealist) | B4a:2248 |
| B4-M18 | Bannon's gauntlet, Match 1: Bannon vs The Gallery (The Repetition, The Thinker, The Velocity) — Bannon pins The Repetition | B4a:2976 |
| B4-M19 | Bannon's gauntlet, Match 2: Bannon vs The Mercenaries (The Silver Blade & Hikaru Arashi) — Arashi taps to the Structural Collapse | B4a:2980 |
| B4-M20 | Minotaur vs The Hollow Points (Shackle III & Shackle IV), 2-on-1 handicap | B4b:1075 |
| B4-M21 | **Ruins Death Match main event**: Stick-Up vs The Minotaur | B4b:1083 |
| B4-M22 | **War Games of the New Gods, Ch. 84: 5 vs 5 War Games** (revised as War Games Turmoil, Two Rings, One Cage, B4b:1720) | B4b:1612 |
| B4-M23 | War Games Turmoil: Iida vs The Law ("The Arrest" / "The Police Brutality" — same bout retold) | B4b:851 |
| B4-M24 | War Games Turmoil: Iida vs Titus ("The Trial") | B4b:1146 |
| B4-M25 | War Games Turmoil: Stick-Up vs The Priest (Finn "The Priest" Mac) | B4b:1881 |
| B4-M26 | War Games Turmoil, Ring A: Maime vs Astrid ("The Ice Queen") | B4b:2021 |
| B4-M27 | War Games Turmoil: Elias vs Captain Silas ("The Technical Masterclass") | B4b:2328 |
| B4-M28 | War Games Turmoil 2-on-2: Silas & The Minotaur vs Elias & Maime | B4b:2385 |
| B4-M29 | War Games Turmoil, **Ring A final**: Captain Silas vs Maime | B4b:2622 |
| B4-M30 | War Games Turmoil handicap: Maime & Finxsse vs Shinobi | B4b:2872 |
| B4-M31 | War Games Turmoil three-way fight: Maime vs Dali/Kali vs Police (brawl-type bout inside the tournament — flagged) | B4b:1011 |
| B4-M32 | Iida 3-on-1 handicap, 2-out-of-3-falls tornado match: Iida vs Jack Slade, Jean Vincent & Pablo (Slade's punishment for Iida using a weapon) | B4b:2279 |
| B4-M33 | Island War, Zone A death match: Machine Tiger vs a nameless indie wrestler (pipe; drone signals "Elimination") | B4a:3570 |
| B4-M34 | Main event, No DQ: Jager (The Emo Rockstar) vs The Starry Knight (Vincent/Van Gogh) — "The Voice vs. The Ear" | B4a:2849 |

Notes: the 7-layer Labyrinth IS in this file (B4a:4070 — "7 layer walled
maze"; B4b:28–36 — "The Island was now The Labyrinth", "6 more Keys… 6 more
Gatekeepers"), but the seven gatekeeper matches are **not** separately
identifiable as seven layer matches — the Labyrinth fights in the file are
the gauntlet/turmoil bouts above, and only four Masterpiece members are named
(Minotaur, Radiant Child, Starry Knight, Surrealist) against seven layers.
The 4-vs-7 problem from the summaries is CONFIRMED by the grep, not resolved.
Do not assign a gatekeeper to a layer until the owner rules. Shinobi vs
Minotaur (B4a:1919) is explicitly "not a match; it was a brawl" — not counted.
"Bannon vs The Radiant Child / vs The Velocity / vs The Thinker" (vs-pairs)
are moments inside the Bannon-vs-Gallery gauntlet (M18), not separate matches.
"Bannon vs Mars / Finxsse vs Mars / Vandal vs Mars / Vandal vs Saturn" are
eliminations inside the 5-on-5 (M5), not separate matches.

### 3f. Book 5 — Level 99 — 21 matches (floor; ≥23 likely)

Three overlapping drafts (B5a early, B5x fuller redraft Ch. 1–91, B5b part 2
Ch. 55–100). Same matches appearing in two drafts count once. THE CRASH is a
multi-chapter supercard (Ch. 30–35+); its Parts II–IV matches are NOT fully
itemised in this pass — see §4.

| # | Match | File:line |
|---|---|---|
| B5-M1 | Main event: Maime vs Silas | B5a:1434 (also B5x:3132) |
| B5-M2 | Main event: The Minotaur vs The Hollow Points (Zombie Gauntlet) | B5a:1812 (also B5x:3540) |
| B5-M3 | THE CRASH Match 1, ladder for the Cruiserweight Crown: Finxsse (NWC EVP) vs Zero Point (Chaos) | B5x:5537 |
| B5-M4 | THE CRASH Match 2, tag: The Minotaur & The Masterpiece (Jean) vs Machine Tiger 2.0 & Captain Unity | B5x:5538 |
| B5-M5 | The Match: Shinobi vs The Titan (the 7-foot Final Boss from Book 1) | B5x:5307 |
| B5-M6 | Main event: The Admin vs The Final Boss | B5x:5350 |
| B5-M7 | Main event: The Monster vs The Machine | B5x:7303 |
| B5-M8 | Match 1, First Blood: Triple X vs Stick-Up (Stick-Up as Jean's "Broken Pet") | B5x:8228 |
| B5-M9 | Main event, "Get the Bag" ladder match: Zero Point vs Chainmail | B5x:4874 |
| B5-M10 | Main event, First Blood: The Minotaur vs The Expressionist (Vincent/Jean) | B5x:5045 |
| B5-M11 | Match 2, "The Gallery (Art vs. Anarchy)": Jean & Pablo vs Vandal & Ronye — The Gallery wins | B5b:538 |
| B5-M12 | Match 3, Industrial Zone, 4-on-4: The Coven (Razor, Crux, Jett, Mokk) vs The Iron Directorate B-Team (Chainmail, Krusha P & 2 Young Lions) — The Coven wins | B5b:549 |
| B5-M13 | Main event, standard tag: The Kliq (Triple X & Hall Nighter) vs The Brothers of Brimstone (Cain Elias & Vain Abel) | B5b:1133 |
| B5-M14 | Match 1: The NWC vs The Secret Service on the White House Lawn | B5b:2365 |
| B5-M15 | Match 2: Cain & Vain vs The Heavy Artillery (two tanks/armored vehicles) | B5b:2366 |
| B5-M16 | Main event: The Phantom vs The Icon | B5b:3170 |
| B5-M17 | Match 1, Lobby rematch: Toxin vs El Toro de Oro | B5b:4295 |
| B5-M18 | Match 2, Hallway: Cain & Vain vs Hawk & Maroon (Monsters vs Mercenaries) | B5b:4296 |
| B5-M19 | Lobby main event: Icon vs Bull | B5b:4387 |
| B5-M20 | **Chapter 100, "The Last Bell & The Kayfabe Protocol", main event (Unplugged)**: Bannon vs Commander John Ford — Bannon pins Ford with the One-Winged Angel in the mud | B5b:5667 |
| B5-M21 | THE CRASH Part V, **War Games** (Ch. 34, "The Cage Fighter & The War Games") | B5x:6087 |

Notes: "King of the Pit" and "Battle of the Banyan" do NOT appear by those
names anywhere in the three Book 5 files (grep, 0 hits) — they come from the
canon summaries (`canon/05b`), and their matches are not locatable in the TXT
in this pass (see §4). The Ch. 100 mud-war around M20 is a gang war ("It is no
longer a match. It is a gang war in the mud", B5b:5620) with Bannon vs Ford as
its main-event fight — counted as the one match, not as the whole war.

### 3g. Book 6 — Kayfabe Is Real — 21 matches

Book 6 is written as broadcast segments with explicit `Match:` labels —
the highest-confidence count in this file after Book 1. Pt. 1 is incomplete
(ends Ch. 7); Pt. 2 carries the rest.

| # | Match | File:line |
|---|---|---|
| B6-M1 | **Banyan Ring main event**: Hall Nighter (The Bad Guy) vs Finxsse (The Street Avenger) | B6a:141 |
| B6-M2 | **First match, strip club brawl**: Judas Messiah vs The Club God | B6a:329 |
| B6-M3 | Cain Elias vs The Algorithm | B6a:541 |
| B6-M4 | **Temple tag** (to earn a meeting with The Vandal): Razor (Brood) & Vato (Bad Guy) vs Shinobi & Stick-Up | B6a:604 |
| B6-M5 | Tag: John Ford & Judas Messiah vs Triple X & The Tycoon | B6a:981 |
| B6-M6 | Rey Fuego vs Razor (The Vampire) — Old School Lucha vs New School Goth | B6a:1035 |
| B6-M7 | **Six-Man Slaughter, Texas Tornado (no tags)**: Bannon, Ford & Shinobi vs Vato, Big Cash & Razor | B6b:167 |
| B6-M8 | The Resistance vs The Coven | B6b:351 |
| B6-M9 | B.R.B. (Hawk & Maroon) vs The Corrupted (Vato & Cash) | B6b:493 |
| B6-M10 | **Rap Battle Deathmatch**: Club God vs Papa Bones | B6b:566 |
| B6-M11 | Bannon, Ford & Judas vs The Spirit of The Giant | B6b:740 |
| B6-M12 | **The Lucha War**: Judas & Bannon vs The Lucha Brothers (Matador & Phoenix) | B6b:813 |
| B6-M13 | **I Quit Match for the Medallion**: Drake Vane (The Legend Killer) vs John Ford | B6b:962 |
| B6-M14 | Trap Shinobi vs The Dragon of JPCW (high-speed chase/match in Shibuya Crossing) | B6b:1101 |
| B6-M15 | Kenji Saito vs The Abstract | B6b:1191 |
| B6-M16 | Hall Nighter vs The Hitman, Submission Match (Dungeon Rules) — Hall Nighter wins by submission (Crossface) | B6b:1338 |
| B6-M17 | **Ladder Match on the casino roof for the final coin**: The Resistance vs The Aerialist | B6b:1499 |
| B6-M18 | **40-Man Royal Rumble for the Throne** | B6b:1552 |
| B6-M19 | Grudge match: Hitman vs Dozer (Bill Dozer) — Hitman wins (confirmed L2814) | B6b:1567 |
| B6-M20 | **60-Minute Iron Man Match**: Hall Nighter vs The Hitman (second Hitman match — distinct from M16) | B6b:2905 |
| B6-M21 | "The Stick-Up Stand": Stick-Up vs The Abstract (Holy vs Unholy) | B6b:2245 |

Notes: the First Presidential Debate is a promo chapter, not a match (0).
The Elias Brothers double chokeslams are a spot/promo, not a match (0).
"Stick-Up vs Finxsse" (B6b:2190, Artifact War) is eliminations inside the
40-Man Rumble (M18), not a separate match. The Riyadh sequence (B6b:2676–2688)
is a riot ("It isn't a match anymore") — not counted.

### 3h. Book 7 — The God Within — 0 wrestling matches

File read in full (259 lines). It is a **game-design document**, not a prose
book: God Mode OS / skill tree, Act 3 "The Drop", Act 5 "The Vacancy (Final
Boss)", Act 3.5 "The Lockdown (Queen Ascendant)", New Game Plus (Queen
Ascendant), Act 2 Boardroom / Server Farm / Lower Levels / VIP Skybox.
No wrestling match is fought in it. What IS in it:

- **1 boss encounter**: Bannon vs Onyx, Act 5 Final Boss (B7, Act 5) — an
  environment-destruction fight in the ring ("You cannot out-wrestle someone
  who refuses to acknowledge the physical rules of the ring"). Count as a boss
  encounter, NOT a wrestling match. Do not build it as a Story Mode chapter
  until the owner rules.
- NG+ Act 1 rewinds to "the night of the Six Man Tag match" with Bannon
  locking up with Zero Point — a revisit of the Book 3 six-man (B3-M29),
  not a new match.
- Brawls/encounters (not matches): Tyneshia vs two boardroom enforcers,
  Cody vs Atlas (server farm), Tyneshia vs Onyx (skybox — "This is not a
  wrestling match"), Curtis Bowe de-escalation (not a fight — Tyneshia talks
  him down; the file says "You just deleted an entire boss fight").
- **Characters confirmed**: Curtis Bowe ("feral butcher" — grey static,
  skillet, "They are comin for my kid"), Nikolai Petrenko (supports Bannon's
  weight, in the epilogue roster). **Title confirmed**: "The God Within
  (Act 3.5 & New Game Plus)". Owner line stands: if there is no Book 7, there
  is no Book 7 — this file exists, but it is a game doc, and it has no canon
  summary (`canon/07` does not exist).

## 4. Planned, announced, or unlocated — NOT in the 136 (do not build as matches yet)

| Item | Status | Evidence |
|---|---|---|
| B2 TLC Scaffold Match atop the Tower (Bannon vs "The Executioner" Cain Elias) | **Announced, never fought** in B2. Stan announces it (B2:1781); the file ends with the Tower collapsing instead. Cain Elias appears only as the gatekeeper who suplexes Bannon through a door (B2:2100+). | B2:1781, B2:1791 |
| B2 Tower of Babel Stages 5–6 | **Never named or fought** in B2. Only Stages 1–4 exist in the file. | B2 (full-file grep) |
| B2 early-outline extras | Ch. 19 Tag Team Tournament Final + Ch. 21 Stick-Up win exist ONLY in the early outline (B2:68, B2:70); the revised outline replaces both with non-match chapters. Owner call: 15 or 17. | B2:68–70 vs B2:180–182 |
| B2 crane-match duration | Summary said 1h45m; the file says "at the one-hour mark" (B2:1709) and never states 1h45m. Duration GAP. | B2:1647–1730 |
| B3 tag-title defense M5 opponents | Not named in the row. GAP. | B3:177 |
| B3 Finn Mac defense #1 opponent; Zenith vs Kiko result; Tiger vs Fury result; 5v5v5 participants | Not stated in the file. GAPs — count as matches, participants/results open. | B3:321, B3:389, B3:941, B3:1198 |
| B3 Openweight "vacant" twice | Iida wins the vacant Openweight (B3:130); Tiger later wins the "vacant" Openweight (B3:243). Draft inconsistency — flag for build lane, do not silently pick one. | B3:130 vs B3:243 |
| B4 Labyrinth gatekeepers (7 layers, 4 named) | **4-vs-7 problem CONFIRMED.** Only Minotaur, Radiant Child, Starry Knight, Surrealist are named as Masterpiece members; 7 layers/keys exist (B4a:4070, B4b:36). Do not assign gatekeepers to layers. | B4a:4070, B4b:28–36 |
| B4 "Bannon vs The Radiant Child / Velocity / Thinker" | Moments inside the Gallery gauntlet (B4-M18), not separate matches. | B4a:2976 |
| B5 King of the Pit tournament | **0 hits by that name** in all three Book 5 files. Comes from `canon/05b` only. Its rounds (incl. finals Triple X vs Finxsse, Pt. 2 Ch. 58 per the summary) are not locatable in the TXT in this pass. | grep, 0 hits |
| B5 Battle of the Banyan | **0 hits by that name** in all three Book 5 files. Summary-only. | grep, 0 hits |
| B5 THE CRASH Parts II–IV matches | Ch. 31 "Meat Grinder", Ch. 32 "Broken Blade", Ch. 33 "Silencing of the Bard" — matches inside them not individually itemised in this pass. Summary names two: Jager silenced by Mute Strike, Iida beats Saito. True B5 total is ≥23. | B5x:5709–5977 |
| B5 (1) vs B5 vs Pt. 2 overlap | Three overlapping drafts; (1) spans Ch. 1–91, Pt. 2 spans Ch. 55–100, B5a ends ~Ch. 66. The build lane must pick the canonical draft per chapter before assigning chapter numbers. | §1a |
| B6 "Bannon vs Crippler" / "Elias vs Titan" | Rumble/riot-context mentions, not match cards. Not counted. | B6b vs-pairs |
| B7 everything | Game doc, not a book. 0 matches, 1 boss encounter. Needs a canon summary + owner call before any chapter is built from it. | §3h |
| Preface files | Cast + world-builder are the only preface files in the repo. If the owner has other preface/prologue files, they are not in the repo or the connected Drive. | §1a, §1c |

## 5. 2K22–25 Showcase files — verified absent; guide-only rebuild schema

### 5.1 Verification (2026-11-22, this lane)

| Check | Result |
|---|---|
| `~/workspace` — any `*.jsfb` file | **4 files only**, all PropsSet files from one mod (`light-tube-deathmatch-propset`, duplicated under `bannon-mods/extracted/` and `bannon-cak-extracted/`). Zero Showcase `.jsfb`. Zero `PNK*` files. |
| `~/workspace/bannon-mods/` — any Showcase file | 0. (25 zips, all mods/arenas/props — no Showcase.) |
| Repo `mhvnsnt/Bannon` main — `Features/Showcase/` | **Does not exist** (also absent on `muse/web-upgrade`). |
| Repo — `search_code "PNK000"` | 5 hits, **all in `.md` docs** (2K26-EVERYTHING-SWEEP.md etc.). No `.jsfb` file. |
| Repo — `search_code "extension:jsfb Showcase"` | **0 hits.** |
| Repo — `search_code "Showcase 2K22 OR 2K23 OR 2K24 OR 2K25"` | 3 hits, all irrelevant (modding-communities.md etc.). |
| Repo — `assets/modes/wwe2k26-modes-registry.json` (exists on main) | Showcase section lists **paths only** (see §5.2). No 2K24/2K25 mention anywhere in the file; 2K22/2K23 appear only as `UI/Projects/2K22_showcase` and `UI/Projects/2K23_Showcase` — legacy UI projects shipped inside 2K26, not 2K22/2K23 game files. Zero Rey/Cena/Bloodline/WrestleMania hits. |

### 5.2 Correction: what "2K26 Showcase in hand" actually means

`assets/modes/wwe2k26-modes-registry.json` (repo, main) says:

```json
"showcase": {
  "files_2k26": 89, "files_2k26_distinct": 56,
  "files_sample": ["Features/Showcase/2K26/PNK000/PNK000.jsfb",
    "Features/Showcase/2K26/PNK000/PNK000_M.jsfb", "…PNK010…", "…PNK050…"],
  "master": ["Features/Showcase/ShowcaseMaster.jsfb",
    "Features/Showcase/ShowcaseModeConfig.jsfb"],
  "screens": ["UI/Screens/Showcase/Showcase_Screens.jsfb",
    "UI/Screens/Showcase/ShowcaseInGameScreens.jsfb"],
  "ui_paths": 172
}
```

The registry's own note: *"Derived from CAK catalogs (6 of 14 CAKs extracted)…
No .jsfb binary was parsed here."* So the 89 files / 56 distinct are
**catalogued paths** (PNK000–PNK200 step 10, 21 chapters + Master + Config),
not extracted binaries on disk. The Master/Config **values** are still missing
(Tier 0 / bf01 decode, or rebuild as Bannon data) and `Subtitle_Showcase.jsfb`
(17 KB, bf01) is still missing. Prior docs calling the 89 files "in hand"
overstate it: what is in hand is the **path list + the guide-verified match
list**. The chapter-file *shape* (one file per chapter, step 10) is still the
right template — it just isn't backed by binaries yet.

### 5.3 The guide-only chapter schema (REBUILD — labelled, not a pull)

Base match lists are verified from public guides (sources in
`bannon-story-mode-showcase-base.md` §6: 2K22 RealSport101/Gamepur/Dexerto/
Sirus Gaming; 2K23 Sirus Gaming/Twinfinite/GamingBolt/Prima Games; 2K24 2K
press release via Cageside Seats; 2K25 2K newsroom/GameSpot/PSU/VGC).
The chapter files below do NOT exist — they are the rebuild target, one file
per chapter, using the `StoryChapter` model in
`bannon-story-mode-objectives-count.md` §3b (`STY_Bx_yyy`: id, book,
chapterNo TXT-grepped never guessed, match {type, stipulation, arena, show},
participants with bookRole winner/loser/other, bookWinner, bookFinish,
per-wrestler paths Relive/Change History with 3–5 gated objectives + finish +
post-match cutscene + unlocks, intro/mid/outro RTR cutscenes).

| Game | Showcase | Chapters | Rebuild file pattern (one file per chapter) | What the rebuild carries from the guides |
|---|---|---|---|---|
| 2K22 | Rey Mysterio | 12 (11 + 1 bonus tag) | `RY_000 … RY_110` step 10 | Chronological arc; bonus gated behind all-objectives in the other 11; 10–15 objectives/match in WWE → Bannon uses 3–5 (books rarely describe 10 spots) |
| 2K23 | John Cena — "Never Give Up" | 17 (14 + 3 bonus) | `CN_000 … CN_160` step 10 | Play-the-opponent (you play Cena's opponents); "The Choice", "Didn't See That Coming" (Super Cena), "Council of the Legends" Fatal 4-Way bonus matches |
| 2K24 | Forty Years of WrestleMania | 21 | `WM_000 … WM_200` step 10 | Slingshot hard cuts (Bannon: RTR ↔ book-text/comic panel, no real footage); multi-star structure; ladder / No-DQ / Triple Threat bases |
| 2K25 | The Bloodline's Dynasty | 17 (5 Relive + 6 Change + 5 Create + 1 bonus) | `BL_R_000…` (Relive 5), `BL_C_000…` (Change 6), `BL_CR_000…` (Create 5), `BL_B_000` (bonus) | Relive/Change/Create split as the top-level menu; WarGames base; 5-way base; Hell in a Cell base. **Note:** the 1 bonus match is unnamed in every guide checked — its identity is GAP until the files are pulled. |
| 2K26 | CM Punk — "Punked" | 21 + Gauntlet | `PNK000 … PNK200` step 10 (registry paths only — see §5.2) | File layout template; What-If structure; Fantasy Warfare shape; Gauntlet (20 in a row, lose = reset) |

**Bannon chapter files** (the actual build target) use `STY_Bx_yyy` step 10
per `bannon-story-mode-objectives-count.md` §3b, NOT the WWE prefixes above —
the WWE patterns are the *source* layout, the `STY_` files are the Bannon
replacement. 136 book matches need 136 `STY_` chapters minimum (plus
cutscene-only prologue/promo chapters); the 88 WWE base slots are shapes to
borrow from, not a cap.

### 5.4 Exact acquisition step for the real 2K22–25 files

In order (same as showcase-base §0 — unchanged, still the route):

1. **Own the games on PC (Steam) and extract them.** WWE 2K22, 2K23, 2K24,
   2K25 each ship their Showcase as data files like 2K26's `PNK###` chapters.
   Extract with the same tooling used for 2K26 (Aurora CAK Foundry / `jsfb`
   tooling on the VM). This is the clean route: the files are the base,
   exactly as they are. **Note the blocker found in the repo:**
   `docs/2k26-boltin-modes/COMMUNITY_SOURCES.md` states nobody has published
   a `.jsfb` parser, a ShowcaseMaster / UniverseData / MyGM Dramas decode, or
   a 2K26 save/data editor — the modding scene works on models, textures,
   arenas and music, not `.jsfb` contents. So extraction yields raw `.jsfb`
   that still needs the Tier 0 / bf01 decode (or a rebuild as Bannon data),
   exactly like 2K26's Master/Config today. Budget for that; do not assume
   extraction alone gives usable chapter values.
2. **Community / modding sources** — the same modding community that gave
   Bannon the 37 `.arenaprofile` files and the 2K19 Essential Pack (2KLive
   Genesis). Ask there for Showcase chapter data, not for a download of a
   whole game.
3. **Rebuild from the guides (§5.3)** — if 1 and 2 fail, the schema above IS
   the rebuilt base. It is a rebuild, not a pull, and must be labelled as such
   in every file header.

No purchase, download, or extraction was done in this lane (none is in hand
to do, and no owner go-ahead for purchases exists in this task). No live or
merged claim is made anywhere in this file.

## 6. Exact next steps (in order)

1. **TXTs: DONE — no acquisition step remains.** The books are in the repo
   root on main and downloaded to `~/workspace/bannon-ottr-txt/`. The old
   "exact step to get the TXTs (git-authed checkout / Drive copy)" from
   showcase-base §1b is retired — the authenticated GitHub MCP read path
   already did it. If a future lane needs a local checkout instead of MCP
   reads: `git clone` the private repo from a git-authed machine (the files
   are at the repo root, not in a `books/` folder), or reuse
   `~/workspace/bannon-ottr-txt/`.
2. **Resolve the B2 outline call (owner):** revised 30-ch outline (15 matches)
   or early outline (17 matches)? Two matches turn on it (Tag Team Tournament
   Final, Stick-Up's second win).
3. **Resolve the B4 4-vs-7 gatekeeper call (owner):** 7 layers, 4 named
   Masterpiece members. Do not assign gatekeepers to layers first.
4. **Finish B5 itemisation (build lane):** THE CRASH Parts II–IV (Ch. 31–33)
   matches; locate "King of the Pit" rounds and "Battle of the Banyan" (names
   exist only in `canon/05b`); pin Iida-beats-Saito and Jager/Mute Strike to
   lines. Expected B5 true total ≥23.
5. **List `canon/godwithin/`** in the repo and write `canon/07` (or record
   that Book 7 has no canon summary by owner decision).
6. **2K22–25 files:** run acquisition §5.4 step 1 (Steam + Aurora/jsfb) or
   step 2 (community); on failure, build the §5.3 rebuild and label it.
7. **Decode or rebuild 2K26 Master/Config values** (Tier 0 / bf01) — the
   `StoryMaster` + `StoryModeConfig` + per-character path schema from
   objectives-count §3b is the one schema for all 136 chapters.
8. **Build order (unchanged from showcase-base §5):** Book 1 chapters first
   (`STY_B1_000…`, one chapter, one proof, one PR), then Books 2–6 in order;
   Book 7 only if the owner rules it a book. Gauntlets (Labyrinth, Babel)
   after Book 1 proves. War Games chapters sim-first until live multi-man lands.

## 7. Corrections to prior docs (from this lane's verification)

- "No OTTR `.txt` on disk / repo 404" — **wrong as of this lane.** The files
  are in the repo root on main; the 404 was unauthenticated. 18 files
  downloaded, grep run, 136 matches verified.
- "~30,000 lines to grep" — **low.** Canonical book lines are **36,653**
  (41,876 including variants/duplicates).
- Book 4 lines "?" — **now known:** (1) 4,071 + pt 2 2,889 = 6,960.
- Book 5 total "16,116" — confirmed (1,912 + 8,421 + 5,783).
- Book 7 "259-line file, filename/title unknown" — **title found:**
  `Off The Top Rope Book 7_ The God Within (Act 3.5 & New Game Plus).txt`.
  It is a game-design doc, not a prose book; Curtis Bowe and Nikolai Petrenko
  both confirmed in it.
- "Book counts 27 named / ≥34 playable" — **superseded:** 136 verified.
- "2K26 Showcase 89 files in hand" — **corrected:** path registry only
  (`assets/modes/wwe2k26-modes-registry.json`, "No .jsfb binary was parsed
  here"); `Features/Showcase/` is not in the repo; Master/Config values and
  subtitles still missing.
- "Preface files before Book 1 — UNKNOWN" — **narrowed:** the only preface
  files in the repo are the cast file and the Books 1–3 world-builder file.
  No other preface/prologue file exists in the repo or the connected Drive.
- Book 2 crane match "1h45m" — **not in the file.** The file says "at the
  one-hour mark" (B2:1709). Treat 1h45m as summary-only until pinned.
- Book 3 "5 matches" — **superseded:** 31, from full JPCW show cards.
- Book 6 "2 matches" — **superseded:** 21, from explicit `Match:` labels.
- Book 1 "3 matches" — **superseded:** 14, including a 4-match tag-team run
  the summaries never mention.

## Sources

- TXT files: `mhvnsnt/Bannon` main `eb352e4`, repo root (downloaded to
  `~/workspace/bannon-ottr-txt/`); grep outputs `story-mode-grep.txt`
  (4,705 lines) and `match-candidates.txt` (2,293 lines) in the same folder.
- Canon summaries: repo `canon/00`–`canon/06` (verified present on main).
- Showcase base + guide sources: `~/workspace/bannon-story-mode-showcase-base.md`
  §0/§2/§6; chapter model `~/workspace/bannon-story-mode-objectives-count.md` §3b.
- 2K26 registry: repo `assets/modes/wwe2k26-modes-registry.json` (main).
- `.jsfb` decode status: repo `docs/2k26-boltin-modes/COMMUNITY_SOURCES.md`.
- Drive: connected Google Drive account, name + full-text search, 2026-11-22 — 0 hits.
- Nothing in this file is live or merged. No PR was opened. No file was
  written to the repo.
