# Bannon — Lane 2: Story Mode vs Career Mode, parallel structure

Date: 2026-11-22 (evening). Lane 2 — parallel structure.
Owner order 2026-11-22. Workspace-only draft; not merged, not live, no PR.

Sources read first (do not re-grep the books — this lane maps, it does not recount):
- `~/workspace/bannon-career-gm-universe-100.md` (§1 inventory + §3 career modification plan, 2026-11-22/23)
- `~/workspace/bannon-story-mode-all-matches.md` (reconciled match list, 2026-11-22)

## 0. Count note — read this before quoting any number

The reconciled match file is the authority for match counts. It retires both
older numbers: 136 was a grep count with both kinds of error; 34 was a
summary floor, never a total.

- **~223 fought matches**: Bk1 16, Bk2 15, Bk3 51, Bk4 48, Bk5 ~73, Bk6 20, Bk7 0.
- **A playable-now-live (1v1, both participants named, type known, no owner-rule blocker): ~107.**
- **B buildable-as-chapter (multi-man / tag / tournament stage / gauntlet / War Games / Rumble / Iron Man — sim-first until live multi-man lands): ~91.**
- **C not-yet (fought but not buildable as-is — unnamed opponent, missing stipulation/rules, missing outcome, no-contest, or "not a match"): ~29.**
- Book 5 is ~73 with ±few uncertainty on retell duplicates. Book 3 has 3 sparring tests (owner call whether they count). Book 7 has 0 matches + 1 boss encounter (not a match).

**Discrepancy flagged, not papered over:** this task's brief quoted
"104 playable-now-live, 28 not-yet". The reconciled file says **~107 A / ~29 C**
(~91 B agrees). Use ~107 / ~91 / ~29 until the 104/28 figures are traced to a
source — do not quote 104/28 as verified. The career file (§1.4.1, §3.10.5)
still carries the old 136 in places and flags the conflict itself (D2); that
conflict is settled by the reconciled file for match counts, but the career
file's D2 owner question (does Career reuse Story Mode's match pool or have
its own?) is still open — see §6.

## 1. The parallel structure, in plain words

Story Mode and Career Mode are **two different games played on the same
world**. They share one substrate and diverge on one question: *is the
outcome fixed, or is it yours?*

| | Story Mode (Showcase renamed) | Career Mode (MyCareer/MyRISE renamed) |
|---|---|---|
| What it is | Linear, book-ordered retelling of the OTTR books | A career you play through the OTTR world, with the book beats as its story spine |
| Who you play | The book's participants, match by match (Relive/Change History: play the book winner *or* the book loser) | ANY character, MDickie style — any of the 86 book-named people, or a custom created wrestler (D1 open: created vs roster-only vs both) |
| Outcomes | Fixed in canon. Playing the loser gives different objectives and lets you win the match — what that win *means* for canon is an owner call (§5) | Yours. Heel/face decisions, division choice, and pivotal choices P1–P6 change how you get there |
| Structure | `StoryMaster` + `StoryModeConfig` + `STY_Bx_yyy` chapter files, one per book match; objectives from the TXT; unlock chain in book order | `CareerMaster` + `CareerModeConfig` + `CAR_Ax_nnn` chapter files (mirroring the StoryMaster pattern); acts mapped onto `BANNON_CAREER` + `BANNON_STORY` Acts |
| Progression | Chapter unlocks: finish a chapter → next chapter unlocks | Bannon-defined XP/level ladder (100 XP to level 2, in the wiring brick — labelled Bannon-defined, NOT 2K26 values); weekly ticks; record/momentum/titles via `BANNON_UNIVERSE` sim |
| Cutscenes | RTR in-engine cutscenes + MP4s (3 per chapter: intro / mid / post) + book text, cleaned voice | Same pipeline, parallel path `assets/career/cutscenes/CAR_<act>_<nnn>_<slot>.mp4`; CareerHUB backstage/locker-room hub between chapters |
| Engine today | Live play is **1v1 only**. All B-class (multi-man/tag/gauntlet/War Games/Rumble/Iron Man) is sim-first until the live multi-man engine lands. Same constraint in both modes. | Same. |

**What they share (one substrate, built once, used twice):**
- **Matches:** the same ~223 reconciled book matches. Story Mode plays them in book order; Career Mode plays them as the career spine for whichever character you picked.
- **Arenas:** AWE, JPCW, The Core, Labyrinth (7 layers / 7 rings), Level 99 Arena, The Pit, El Jefe's underground lucha Temple, Banyan Ring — all new assets, none exist in 2K26.
- **Rosters:** 86 book-named people total; **0 of 17 brands fully named**; best is JPCW (16 named); 13 people sit on two-plus rosters across eras. Every roster assignment is `TBD` pending an **era snapshot owner call** (Bk3 / Bk4 / Bk5 Act I / Bk5 post-Crash / Bk5 Pt 2). Both modes refuse to run a season/week without a caller-supplied era-tagged snapshot.
- **Shows:** 9 weeklies verified in the books — 7 Book-5 verbatim (MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, FRIDAY NIGHT JPCW, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE UNLOCKED, MONDAY NIGHT IRON, WEDNESDAY NIGHT VOGUE) + UNLOCKED (Wed / The Core) + CIPHER (Fri / JPCW). 10 brands still lack a weekly name; only 2 named GMs exist in all 17 TXTs (Cody Callahan — UNLOCKED/The Core; Hall Nighter — Island booking). Which calendar Career uses in Books 1–3, before those shows exist, is an owner call (D14).
- **Titles:** 12 named in the books (full JPCW 7-title table Bk3:66–72 with in-book revision; AWE World Heavyweight lineage; Unified Title; Level 99 title unnamed; Mayan Title Belt explicitly "not a title… it is a Key").
- **Match types / rules:** 33 2K26 match types, 15 win conditions, 16 rule settings (decoded, not wired — Tier 0 brick not appended); plus book-bespoke rulesets (Life in Limbo, Tag Match of Isolation, Archives Annihilation) that need owner rules.
- **Systems:** promos (11 files, Self/Callout/Interrupt/Open Challenge/PostMatchInterview + Talk screens), Performance Center 13 drills → The Training Ground (`BANNON_WARM`), cutscene engine (refs only), GhostWriter story system (22 files, score 0 — highest-value missing piece for story work), MyStats schema (139 KB, missing).

**Where they diverge (the only real difference):**
1. **Fixed vs chosen outcome.** Story Mode: the book happened; you relive it. Career Mode: your choices (face/heel, division, pivotal forks P1–P6) change the route.
2. **Who is playable in a given match.** Story Mode: whoever the book puts in the match, either side. Career Mode: only matches your picked character is in are playable chapters for that career; the rest of the world keeps happening around you (sim/watch/Universe), and you meet those people later.
3. **What a win unlocks.** Story Mode: the next book chapter. Career Mode: XP, level, titles, alliances, and the next act beat — plus, at Act 3, the owner question of whether giving a title away is a Career beat, a GM beat, or both (D8).
4. **Non-match chapters.** Career must support debate/promo chapters with objectives but no fight (Book 6 First Presidential Debate; Bk1 return-from-silence promo; Bk3 handover scene). Story Mode has the same need wherever a book beat is a promo, not a match — the two modes share the promo/chapter machinery.

**What Career Mode is NOT:** not a second Story Mode, not Universe, not MyGM, not God Within. Do not count book matches as MyRISE values — Story Mode is a separate system (career file §1.3.1).

## 2. Act map — Career acts to book beats

MyRISE's own shape already fits the books: a comeback story, 2 division-based
storylines where heel/babyface decisions matter, pivotal choices, and "keep
playing after the main stories". The plan maps the 2 storylines onto Book 1's
Face Run vs Heel Run (D4 open — owner confirms or picks AWE-vs-JPCW brands or
WWE-style men's/women's divisions instead).

| Career act | Book | Beat | Matches in act (fought) | Story-canon chapters | Career spine |
|---|---|---|---|---|---|
| **Act 1** | Book 1 — Life In Limbo | Face run → betrayal → heel turn (Broker/Architect) → title via technicality → loss → return as authentic free agent | 16 (A 11, B 1, C 4) | STY_B1_000… | CAR_A1_000… Face Run (storyline 1) + Heel Run (storyline 2), betrayal as the hinge |
| **Act 2** | Book 2 — Structural Collapse / Tower of Babel | Champion who will not defend; Pure Rules vs Atlas; Zero Point debuts; alliance with Atlas; Babel tournament; crane death | 15 (A 5, B 9, C 1) + 9 outline-only slots NOT counted | STY_B2_000… | CAR_A2_000… Title-retention as the career objective (inverse of a normal chase); P2/P3 forks |
| **Act 3** | Book 3 — War of Warped Corruption | JPCW title carousel; 8-man Chamber; Bannon wins JPCW World, then hands JPCW + belt to Saito and founds The Core | 51 (A 38, B 10, C 3) + 3 sparring tests (owner call) | STY_B3_000… | CAR_A3_000… Endgame pivot: stop chasing titles, start giving one away (D8: Career, GM, or both) |
| **Act 4** | Book 4 — Core Unlocked | Labyrinth (7 layers, 7 rings, 1 Key per ring); Masterpiece gatekeepers; 50-person War Games Tournament Turmoil finale | 48 (A 13, B 35, C 0) | STY_B4_000… | CAR_A4_000… Labyrinth as a career ladder: each layer a chapter, each Key an unlock (D9: 4 named gatekeepers vs 7 layers — do not assign until ruled) |
| **Act 5** | Book 5 — Level 99 | THE CRASH (Admin Keys); King of the Pit; Grand Prix; Bannon breaches the Oval Office, deposes President Slump | ~73 (A ~33, B ~26, C ~18) | STY_B5_000… | CAR_A5_000… Final-boss chapter: remove a ruler, not win a belt; Admin Keys ≠ Labyrinth Keys, do not conflate |
| **Act 6** | Book 6 — Kayfabe Is Real | Temple tag; Banyan Ring; medallion hunt; First Presidential Debate (promo, not a match); 40-man Rumble for the Throne; 60-min Iron Man | 20 (A 7, B 10, C 3) | STY_B6_000… | CAR_A6_000… Must support non-match chapters (debate/promo with objectives, no fight); Bk6 Pt 1 ends after Ch.7 with an unwritten "Next Step: Chapter 8" — flag, do not bridge with invented chapters |
| **Act 7 / NG+** | Book 7 — The God Within (259 lines, design doc, not prose) | God Mode OS; Ontology Skill Tree; Act 5 Final Boss Bannon vs Onyx (boss encounter, NOT a wrestling match) | 0 matches + 1 boss encounter | — (no STY_B7 chapters without an owner call) | **Boundary — OWNER CALL (D3).** MyRISE's "keep playing after the main stories" maps naturally onto NG+, but the only NG+ file in the books belongs to God Within. Career gets its own NG+ loop, or post-story play hands off to God Within — do not build either until answered. |

Preface material (before Book 1): owner order is to start from Book 1 **and**
everything in all TXT files that prefaces Book 1. The preface itself is not
separately on disk (the `_no_preface_` variant is the book without it). Whether
the arrest / "It's all mine" / Maime-born-in-the-jail-cell opening is the
Career Mode opening, Story-Mode-only, or kept out of the game is an owner
call (D13).

## 3. Per-act match mapping

Classification (from the reconciled file): **A** = playable-now-live (1v1
only). **B** = buildable-as-chapter, sim-first until live multi-man lands.
**C** = not-yet (unnamed opponent / missing stipulation / rules / outcome /
no-contest / "not a match"). Match IDs are the reconciled file's IDs
(`B<book>-M<n>` / `B<book>-X<n>`); file:line citations live in that file —
this lane does not re-cite every match, it maps the classes.

**How to read "Career-playable":** a match is Career-playable for a picked
character iff that character is a named participant in the book match.
Pick-any-character is proven in the wiring brick (`BANNON_CAREER_MODE`,
26 tests): any of the 86 book-named people, or an explicit custom character.
Five archetypes are proven pickable — protagonist (Bannon/Marquis), rival
(Atlas Vance), multi-roster journeyman (Finxsse), manager/show-runner
(Maime, non-wrestler — still pickable), queen (Tyneshia Hall/Karma, Queen).
For matches your character is NOT in, Career treats them as world events:
sim, watch, or Universe content — not playable chapters for that career.
A custom created wrestler (D1) has no book matches at all until the owner
rules how a newcomer enters the canon — do not invent newcomer matches.

**Loser-path rule (both modes):** in Story Mode Relive/Change History,
playing the book loser gives different objectives and you win either way —
the match result changes, the canon consequence does not, unless the owner
rules otherwise (§5). In Career, the same match played as the loser is a
pivotal fork (P1–P6): the other fork is a what-if the player may choose.
Matches marked ★ below are the ones where the loser winning changes the
next chapter — i.e. the divergence points that matter. Every other match,
the loser winning changes the chapter's objectives and flavor, not the
spine.

### Act 1 — Book 1 (16 fought: A 11, B 1, C 4)

| Class | Matches | Story-canon | Career-playable (by archetype) | Loser-path change? |
|---|---|---|---|---|
| A (11) | B1-M5 (Bannon vs Jester, DQ loss), M6 (Grixf vs Machine Tiger), M7 (Finxsse vs Tightrope), M8 (Finxsse vs Chainlink), M9 (Bannon vs Finxsse, Ch.12), M10 (Bannon vs Cold Frost, sub), M11 ★ (Life in Limbo, Bannon vs Stick-Up, 2/3 falls 60 min, double cage, Bannon wins 2-1), M12 ★ (Bannon vs Grixf, I Quit — Purity of Pain; Grixf never says "I quit" literally), M14 (Bannon vs Chainlink, title defense), X1 (Bannon vs Grixf, Ch.10/11, Bannon loses by DQ), X2 (Bannon vs Stick-Up, Ch.7, burial pin) | All 11 are Story chapters, book order | Protagonist: M5, M9, M10, M11, M12, M14, X1, X2 (8). Rival (Atlas): none — Atlas is not in Book 1's fought matches; an Atlas career starts in Act 2. Journeyman (Finxsse): M7, M8, M9 (3). Manager (Maime): none as a wrestler — Maime's Act 1 play is promo/hub chapters, not matches. Queen (Tyneshia): none in Book 1. | ★ M11: Stick-Up winning the Limbo match breaks the Architect-era spine — owner call (§5). ★ M12: I Quit finish is a nod/whisper, not the words — loser-path objectives must not require the literal phrase (shared Story Q). M5/X1 (Bannon loses by DQ twice): loser path is the book path for the protagonist — no divergence. |
| B (1) | B1-M13 ★ (Triple Threat AWE World title, Bannon vs Zenith vs Cold Frost, Ch.22) | Story chapter, sim-first until live multi-man | Protagonist + any picked participant (Zenith, Cold Frost if picked) | ★ Title changes hands if Zenith or Cold Frost wins — Act 2's "champion who will not defend" spine assumes Bannon holds it. |
| C (4) | B1-M1–M4 (Marquis & Stick-Up tag #5, #6, defenses #1–#2 — opposing teams unnamed, outcomes unstated) | NOT Story chapters as-is; cannot build without opponents/outcomes | Not Career-playable — no opponent exists to play | n/a — blocked on unnamed opponents (owner call or TXT find) |

Act 1 Career note: the Face Run / Heel Run pair IS the two MyRISE
division-based storylines. The betrayal (Bk1 L139–140) is the hinge and
pivotal fork P1: go silent and return as the Heel Broker, or stay and
rebuild as a face. Tag-title ascent (Bk1 L133, L293) is Face Run content;
the title win "by exploiting a technicality or a referee mistake" (Bk1 L147)
is Heel Run content. Life in Limbo rules are a GAP (D6, shared Story Q1) —
blocks the Act 1 signature match as a fully-ruled chapter in both modes.

### Act 2 — Book 2 (15 fought: A 5, B 9, C 1; 9 outline-only slots NOT counted)

| Class | Matches | Story-canon | Career-playable (by archetype) | Loser-path change? |
|---|---|---|---|---|
| A (5) | B2-M1 (Bannon vs Cruz, title defense, sub), M2 ★ (Bannon vs Atlas, Pure Wrestling Rules — Atlas taps; draft conflict: prose = title match, revised outline = non-title), X3 (Bannon vs Cyborg Stick-Up, No DQ), X4 (Rey Fuego vs Silver Blade, Corporate Control), X6 (Bannon vs Kiko Tanaka, Small Package) | All 5 are Story chapters | Protagonist: M1, M2, X3, X6 (4). Rival (Atlas): M2 (1) — the Atlas career's first playable chapter. Journeyman (Finxsse): none in Book 2's A class. | ★ M2: pivotal fork P2 — low blow / illegal object to retain (heel, keep title) vs lose clean (lose title, gain Atlas as ally sooner). Title status is itself a draft conflict — owner call. X4: Corporate Control match — loser-path changes who controls the corporate storyline, not the spine. |
| B (9) | M9–M11 (Ascension Stages 1–3: vs Iida, vs Silas The System, final vs Cyborg Stick-Up Apex Pinnacle), M12–M14 (Babel Stages 1–3: vs Finxsse, vs Zero Point crane, vs Silver Blade electrified grids), M15 (Babel Stage 4 Fatal 4-Way: Bannon vs Atlas vs El Toro vs Rey Fuego), X1 (tag: Bannon & Atlas vs Silas & Big Dawg Titus), X2 (tag: Bannon & Atlas vs Zero Point & Silas) | All 9 are Story chapters, sim-first (tournament stages, tags, multi-man) | Protagonist: all 9. Rival (Atlas): M15, X1, X2 (3). Journeyman (Finxsse): M12 (1). | ★ M13 (Babel crane): Zero Point dies on rebar, clock 1:45:03 — then reappears in Books 3 and 5. Death ruling is D7 (shared Story Q2) and blocks this chapter as playable in both modes until ruled. ★ M11 (Ascension final): winning the tournament is the Act 2 payoff. M15 Fatal 4-Way: TLC Scaffold final announced, never fought — do not build the scaffold final. |
| C (1) | B2-X5 (Atlas vs Finance Demon, High-Stakes Contract — NO CONTEST, Kennedy stops it) | Not a Story chapter as-is (no outcome) | Not Career-playable as a match; playable as a promo/interruption chapter if built | No outcome to change — the interruption IS the beat. |
| Not counted | 9 outline-only slots (M3–M8, E1–E3): tag vs Zero Point & Random Ally, Zero Point beats Atlas street fight, Ch.13 title defense, Cyborg Stick-Up beats a beloved face, Elimination Final, Final War / AWE's Soul Match, Tag Tournament Final, Stick-Up sanctioned win, three-way Bannon/Atlas/Zero Point | NOT fought in prose — do not build as matches in either mode | n/a | n/a — outline-only is not canon-fought. If the owner wants any of these fought, that is a new canon call, not a mapping decision. |

Act 2 Career note: the career hook is the champion's goal — "hold the
championship without having to defend it" (Bk2 L9). Pivotal fork P3: Zero
Point debut attack (Bk2 L47–48) — defend Atlas/the system, or let chaos
have him; alliance with Atlas forms (book) vs Bannon stays corporate.
Tower identity (Bk2 vs Bk4) is D10 — blocks Act 2/Act 4 arena work.

### Act 3 — Book 3 (51 fought: A 38, B 10, C 3; +3 sparring tests)

| Class | Matches | Story-canon | Career-playable (by archetype) | Loser-path change? |
|---|---|---|---|---|
| A (38) | M1 (Cain Elias vs Kenji Saito, vacant JPCW World), M3 ★ / M8 ★ (vacant Openweight — Iida beats Tatsu AND Tiger beats Kiko; "vacant" twice, owner call), M4, M7, M9, M10, M11, M12, M13, M14, M15, M16, M17, M19, M22, M23 (odd finish — owner may rule), M24, M27 (Archives Annihilation — bespoke environmental ruleset needed), M28 ★ (Architect vs Nihilist, No Rules — Bannon wins, founds The Core), M31 ★ (Final Test of Loyalty, Loser-Leaves-JPCW — Bannon vs Stick-Up), X1, X2, X3, X4, X6, X7, X8, X9, X10, X11, X12, X13, X14, X15, X16, X18, X19 (borderline: fought bout, not a booked card — owner call), X20 | All 38 are Story chapters | The widest Career act: JPCW is the best-named roster (16 named). Protagonist: M27, M28, M31, X16, X20 (5) — Bannon arrives late in Book 3. Journeyman (Finxsse): M20 is B-class; in A: X7, X8, X10, X13, X19 (5). Cain Elias (champion archetype): M1, M13, M17, M22 (4). Finn Mac: M9, M11, M16, M19 (4). Stick-Up: M31, X6, X9, X11, X12, X14 (6). Any of the 86 picked people who appear in a JPCW card match can play that match. | ★ M28: losing means The Core is never founded — Act 4 has no home. ★ M31: Loser-Leaves-JPCW — the loser leaves the promotion; a Stick-Up career that loses this match ends its JPCW run. ★ M3/M8: both claim the vacant Openweight — whichever the owner rules real decides the title lineage for every later act. M23: Last Man Standing won by count-out while Zero Point walks away — loser-path objectives must handle a walk-away finish. |
| B (10) | M2 (Triple Threat vacant IC), M5 (tag titles), M18 (tag titles), M20 (Loyalty Test tag), M25 (5v5v5 Elimination Tag — 15 participants, teams fully named), M26 ★ (8-Man Elimination Chamber, JPCW World — Bannon wins, NOT 1v1 vs Elias), M29 (Six-Man Tag vs Corporate Elite), M30 (Tag Match of Isolation — rules GAP, D6), X5 (tag titles), X17 (Vandal vs Machine Tiger, 30-Min Iron Man — Time Limit Draw) | All 10 are Story chapters, sim-first | Protagonist: M26, M29 (2). Journeyman (Finxsse): M20 (1). Tag participants generally: M5, M18, M20, M29, M30, X5. | ★ M26: if Elias retains, Bannon never holds JPCW World and the handover (M28→handover) has nothing to hand over. M30: Isolation rules GAP blocks both modes. X17: a draw — loser-path is meaningless; the chapter objective is the draw itself. |
| C (3) | M6, M21, X3 (all vs generic unnamed jobbers — Zenith, Finn Mac, Astrid retain) | Not Story chapters as-is | Not Career-playable — no named opponent | n/a — blocked on unnamed jobbers. |
| Sparring (3) | S1 (tag test), S2 (Marquis beats Celtic Fury, spiritual test), S3 (Atlas beats Akon, crucial test) — fought with bell+pin but labelled sparring | Owner call whether they count as matches at all | If counted: S2 is protagonist-playable, S3 is rival-playable | If counted as chapters, they are training chapters (`BANNON_WARM`), not canon chapters — do not let a sparring win change a title lineage. |

Act 3 Career note: the biggest Career/GM boundary in the plan. Handover
beat (Bk3 L2746; Bk3-fin L524/L534/L547): Bannon hands JPCW + belt to Saito
and founds The Core. Pivotal fork P4: hand JPCW + belt to Saito and found
The Core (book) vs keep JPCW (what-if; GM-mode crossover — D8). In Career
this is the endgame pivot; in GM mode it is a promoter beat. It cannot be
both without the owner ruling D8.

### Act 4 — Book 4 (48 fought: A 13, B 35, C 0 as counted)

Note: the reconciled file lists 11 further Book 4 slots as C ("not a
match" — brawls with no bell, a squash with no pin, a no-outcome death
match, "It wasn't a match. It was police brutality", segments of larger
matches). Those are **excluded from the 48** — they are not fought matches
and are not counted here. See §4 for what happens to them when the combat
inventory lands.

| Class | Matches | Story-canon | Career-playable (by archetype) | Loser-path change? |
|---|---|---|---|---|
| A (13) | M1–M4 (POWER card: Fuego/Arashi, Blade/Toro, Tiger/Grit, Elias/Saito), X1 (Bannon vs Rapid Ricky Rhodes, Open Contract), X8 (Bannon vs Radiant Child, Museum of Death), X9 (Shinobi vs Surrealist, The Audition), X10 (Maime vs Shackle, Island Death Match), X11 (Chainmail vs Neon Nick), X14 (Maime vs Radiant Child, Swamp Death Match), X15 (Maime vs Starry Knight, Bridge Death Match), X16 (Shinobi vs Stick-Up, Ruins Street Fight), M34 (Jager vs Starry Knight, No DQ main) | All 13 are Story chapters | Protagonist: X1, X8 (2). Manager (Maime): X10, X14, X15 (3) — Act 4 is Maime's biggest playable act. Shinobi: X9, X16 (2). Jager: M34 (1). | X8/X14/X15 are Key-hunt fights — losing one does not end the Labyrinth, it changes which Key you hold going into the finale. M34: Starry Knight winning the No DQ main changes the Masterpiece pecking order, not the spine. |
| B (35) | M5 (5-on-5 Survivor Series, Bannon sole survivor), M6 (2-on-1 handicap, Elias & Finxsse vs Butcher), M7–M9 (Masterpiece gauntlet stages), M14–M17 + X2 (Minotaur recruitment gauntlet — no pins, recruited as Radiant Child / Starry Knight / Surrealist), M18–M20 (handicap gauntlets), M22 ★ (War Games of the New Gods 5v5 — Survivors win triple submission), M26–M30 (Turmoil Ring A elimination stages + finals), M32 (3-on-1 Handicap Tornado 2/3 falls), X3–X7 (Old Guard Gallery gauntlet stages), X12 (tag — Iida kills Shaolin Shadow; Ghost's fate never stated), X13 (Factory 2-on-1), X17 (Glass House 2-on-1), X18–X25 (Turmoil elimination stages) | All 35 are Story chapters, sim-first — this is the most sim-gated act in the game (35 of 48) | Protagonist: M5, M18, M19 (3). Manager (Maime): M26, M28, M29, M30, X13, X17 (6) — Maime's act. Minotaur (gatekeeper archetype): M14–M17, M20, X2 (6) — a Minotaur career plays the recruitment gauntlet from the other side. | ★ M22: War Games outcome decides the New Gods — loser-path here is the act's biggest divergence. M5: Bannon sole survivor — if Bannon is eliminated, the Survivor Series story inverts. X12: Iida kills Shaolin Shadow — a death in a tag match; loser-path cannot undo a death without an owner ruling (same class as D7). M14–M17/X2: no pins — these are recruitment/exhibition stages, not win/lose chapters; Career objectives for them are recruitment, not victory. |

Act 4 Career note: the Labyrinth maps cleanly onto MyRISE's chapter-ladder
+ gauntlet structure — each layer a chapter, each Key an unlock. Blocked on
D9 (4 named gatekeepers vs 7 layers; layers 1, 3–7 have no named gatekeeper)
and on the 50-person War Games Tournament Turmoil finale: sim-first, and
"prove 30 live before promising 50" (Story Mode §3). A Minotaur career in
Act 4 plays the gatekeeper side — the same gauntlet stages, inverted
objectives.

### Act 5 — Book 5 (~73 fought: A ~33, B ~26, C ~18)

| Class | Matches | Story-canon | Career-playable (by archetype) | Loser-path change? |
|---|---|---|---|---|
| A (~33) | M1 (Maime vs Silas, street rules implied), M3 (CRASH ladder: Finxsse vs Zero Point, Cruiserweight Crown), M6 (Shinobi vs Titan, Sandbox Anything Goes), M7 (Krusha P vs Machine Tiger 2.0, Warehouse Brawl — no formal pin), M9 (Zero Point vs Chainmail, Get the Bag ladder), M10 (Minotaur vs Expressionist, First Blood), M16 (Cain vs Toxin, Grand Prix Final — Toxin wins, Cain taps), M20 ★ (Bannon vs Commander John Ford, Unplugged mud-war — Bannon pins Ford), X3 (Maime vs Zero Point, Underground Rules), X5 (Maime vs Iida, Bushido Rules), X6, X8/X9 ★ (Finxsse vs Chainmail EVP ladder — possible retelling of X8; owner call), X10, X17 (Finxsse vs Skywalker, Parking Lot Brawl, EVP Defense), X18, X19, X20, X21, X27 ★ (Bannon vs El Toro, Falls Count Anywhere, Oval Office), X30, X32–X38 (Grand Prix blocks + finals), C1 (CRASH Part III: Iida vs Saito, Submission), C3 (CRASH pre-show: Luchador vs Berserker, Tables — Luchador dies) | All ~33 are Story chapters | The widest Career act after Book 3. Protagonist: M20, X27 (2) + CRASH/Tournament finals as participant. Manager (Maime): M1, X3, X5 (3). Journeyman (Finxsse): M3, X8/X9, X17 (4). Shinobi: M6 (1). Cain Elias: M16, X34, X37 (3). Toxin: M16, X36, X38 (3). Grand Prix blocks (X33–X38) are the most archetype-neutral Career content in the game — any picked participant plays their block matches. | ★ M20/X27: deposing President Slump is the Act 5 climax — pivotal fork P6 (depose vs cut a deal; the deal changes the Book 6 setup, flag as high-risk fork). ★ X8/X9: winning the EVP slot decides who runs NWC — if Chainmail wins, the EVP ladder outcome flips and Finxsse's Act 5 arc inverts. C3: Luchador dies in a Tables match — same death class as D7. M7: no formal pin — loser-path objectives must not require a pin. |
| B (~26) | M4 (CRASH tag), M8 (King of the Pit R1), M11–M13 (tags / 4-on-4), M18 (tag, outcome unstated), M21 ★ (CRASH Part V War Games 5v5 — outcome NOT stated), X1 (5v5 Pink Slip Death Match — Dynasty wins, Resistance wiped out), X2 (Maime vs Scavengers 1v3), X7 (Dumpster Brawl tag), X11 (Jager vs Dynasty Police 3-on-1), X12 (Tornado Tag TLC), X14, X15 (4v4), X22 (Jager vs Scouts handicap), X25 (Unsanctioned Tag), X28, X29 (tags), X31 (5-on-5 Survivor Series — Team Nighter wins), X39 (tag), X40 ★ (Three Kings ladder — Bannon wins Crown of Thorns), X41 (The Match Beyond: 10 men, two rings, steel cage), K1–K3 ★ (King of the Pit R2 / Semi / Final — Finxsse wins, KING OF THE PIT), C4 (CRASH pre-show Tornado Tag — both Twins die) | All ~26 are Story chapters, sim-first | Protagonist: X40 (1). Journeyman (Finxsse): K1, K3 (2). Triple X: K2, K3 (2). Jager: X11, X22 (2). Manager (Maime): X2, X12 (2). | ★ M21: War Games outcome is NOT STATED in the book — this is a C-class gap inside a B-class match; neither mode can build its consequence until the owner states it. ★ K3: Finxsse is KING OF THE PIT — if Triple X wins the final, the Pit title flips. ★ X1: Resistance wiped out — a career on the Resistance side that loses this match has its faction wiped out; rejoin-or-branch (§5) decides what happens next. ★ X40: Crown of Thorns — a title/artifact win, same class as M26 in Act 3. C4: both Twins die — death class, D7. |
| C (~18) | M2 ("It wasn't a match. It was a slaughter."), M5/M17 (duplicates of M6/M19 — not counted twice), M14 (20 unnamed wrestlers, brawl, no outcome), M15 (opponent is a tank), M19 (no stipulation stated), X4, X13, X16, X23 (unnamed opponent), X24 (holographic jobbers), X26 (announced-not-fought), X42/X43 (no outcome), X44 (exhibition, interrupted), X45 (joke bout — Moppy the mop wins by DQ), X46 (faction brawl, no winner), K4 (No Contest), C2 (both teams unnamed), C5 (no winner declared) | NOT Story chapters as-is | Not Career-playable as matches. X44 (spar/exhibition) and M14/X46 (faction brawls) are combat-inventory candidates — see §4. | n/a — blocked per match (see reconciled file). M19/X42/X43 are the "missing outcome" class: if the owner states an outcome, they promote to A/B. |

Act 5 Career note: weekly-show spine for Career weeks is the 9 verified
weeklies (§1). Which calendar Career uses in Books 1–3 is D14. THE CRASH
is winner-take-all War Games for the Admin Keys; **Admin Keys ≠ Labyrinth
Keys — do not conflate** (a Career inventory that merges them breaks both
acts). King of the Pit semi has a draft conflict (blueprint: Triple X vs
Minotaur; prose: Triple X vs Golden Bull/Pablo) — owner call.

### Act 6 — Book 6 (20 fought: A 7, B 10, C 3)

| Class | Matches | Story-canon | Career-playable (by archetype) | Loser-path change? |
|---|---|---|---|---|
| A (7) | M2 (Judas Messiah vs Club God, strip club brawl), M3 (Cain Elias vs Algorithm, Unsanctioned Desert Brawl), M10 (Rap Battle Deathmatch: Club God vs Papa Bones), M13 (I Quit Medallion: Drake Vane vs John Ford — Ford wins), M14 (Shinobi vs Dragon of JPCW, Street Fight), M16 (Hall Nighter vs Hitman, Submission Dungeon Rules), M19 (Hitman vs Dozer, Grudge Match) | All 7 are Story chapters | Hall Nighter: M16 (1) + M1 is C-class. John Ford: M13 (1) + M18 is B-class. Hitman: M16, M19, M20 (3 — the most playable Book 6 career). Shinobi: M14 (1). Cain Elias: M3 (1). | M13: I Quit Medallion — the medallion changes hands with the win; loser-path flips the medallion hunt. M2/M3 are brawl-class A matches (no ring) — they stay A only because participants + outcome are known; if the combat inventory reclasses brawls, they move (see §4). |
| B (10) | M4 (Temple tag), M5 (tag street fight), M7 (Six-Man Slaughter Texas Tornado), M8 (Resistance vs Coven, Barroom Brawl), M9 (B.R.B. vs Corrupted, Swamp Brawl), M11 (3v1 vs Spirit of the Giant), M12 (Lucha War tag), M17 (Ladder, casino roof), M18 ★ (40-Man Royal Rumble for the Throne — John Ford wins), M20 ★ (60-Minute Iron Man: Hall Nighter vs Hitman — Hitman wins 3 falls to 2) | All 10 are Story chapters, sim-first | Protagonist: M7, M11, M12 (3). John Ford: M5, M18 (2). Hall Nighter: M18, M20 (2). Hitman: M20 (1). | ★ M18: 40-man Rumble for the Throne — the winner takes the Throne; a different winner rewrites the Book 6 ending and everything after. This is the single highest-stakes loser-path match in the game. ★ M20: Iron Man 3–2 — the fall count is the chapter objective set; a 3–2 loss the other way flips the Hall Nighter/Hitman arc. M8/M9: medallion brawls — the medallion, not the pin, is the objective. |
| C (3) | M1 (Hall Nighter vs Finxsse, Banyan Ring main — no stipulation ever stated), M6 (Rey Fuego vs Razor — blueprint only, prose absent), M15 (Kenji Saito vs Abstract — no stipulation stated) | NOT Story chapters as-is | Not Career-playable as matches. M1 is the Banyan Ring main event — if the owner states a stipulation, it promotes to A and becomes Finxsse's and Hall Nighter's biggest Book 6 chapter. | n/a — blocked on missing stipulation / missing prose. |
| Not counted | M21 ("The Stick-Up Stand" — Next-Step bullet only; Ch.25 prose fights Stick-Up vs Crevice in the Rumble instead); First Presidential Debate (a promo, not a match); Elias Brothers double chokeslams (a spot/promo, not a match) | The Debate is a **promo chapter** in both modes — Career must support non-match chapters; Story Mode treats it the same way. Do not build it as a match. | Debate chapter: playable by any picked character who is in the debate (owner call who debates — not stated here, do not invent) | n/a |

Act 6 Career note: Book 6 Pt 1 ends after Chapter 7 with a "Next Step:
Chapter 8" teaser never written — flag, do not bridge with invented
chapters. The act's career spine is the medallion hunt + the Rumble for the
Throne + the Iron Man; the Debate is the act's non-match hinge.

### Act 7 / NG+ — Book 7 (0 matches, 1 boss encounter)

| Class | Matches | Story-canon | Career-playable | Loser-path change? |
|---|---|---|---|---|
| Boss encounter (1) | Bannon vs Onyx, Act 5 Final Boss — environment-destruction fight, Bannon wins by collapsing the ring, Onyx pinned under a beam | NOT a wrestling match — do not build as a Story Mode chapter without an owner call | Not a Career match. If D3 puts NG+ in Career, this is a God Within boss fight, not a Career chapter | n/a — boss encounter, not a match. NG+ rewind to the Six Man Tag is a revisit of B3-M29, not a new match. |

Other Book 7 encounters are brawls, not matches (Tyneshia vs boardroom
enforcers, Cody vs Atlas, Tyneshia vs Onyx skybox — the file says "This is
not a wrestling match"). See §4 — these are combat-inventory candidates,
not Story chapters.

## 4. What the full combat inventory changes — dependency note

**This lane did NOT re-grep the books and did NOT build a combat inventory.
The dependency below is the whole point of this section; the numbers in it
are consequences, not new counts.**

The reconciled ~223 count is a count of **fought matches only**. It
explicitly excludes, by design:
- brawls / segments / explicitly-"not a match" (Book 4 M10, M11, M12, M23,
  M25, M31; Book 5 M2, M14, M15, Battle of the Banyan; Book 7's three
  "not a wrestling match" encounters),
- outline-only slots (Book 2's 9), announced-not-fought (Book 5 X26, Book 6
  M6/M21), duplicates (Book 5 M5/M17),
- sparring tests (Book 3 S1–S3, owner call),
- the Book 7 boss encounter.

A full combat inventory — backstage brawls, gauntlets, Rumbles, group
fights — counts **combat**, not just matches. When that lane lands, expect
these changes to the 223 / ~107 / ~91 / ~29 counts:

1. **The total goes UP, not down.** Every excluded brawl/segment that has
   named participants and a describable outcome becomes a combat unit. The
   floor for new units is visible in the reconciled file alone: Book 4 has
   11 excluded slots (M10–M13, M21, M23–M25, M31, M33 + segments), Book 5
   has M2, M14, M15, X46, Battle of the Banyan, Book 7 has 3 encounters.
   The real number is the combat lane's count, not this lane's guess — do
   not quote a new total until that lane reports.
2. **A-class grows from the B/C border, not from thin air.** The likeliest
   promotions: Book 6 M2/M3 (already A, brawl-class — they prove brawls can
   be A when participants + outcome are known); Book 5 X44 (spar/exhibition,
   interrupted — needs an outcome ruling); Book 4 M10–M12 (brawls with named
   participants, no bell/finish — need a "brawl chapter" ruleset, not a
   match ruleset). A brawl chapter needs objectives without a pin — the
   combat inventory must define what "winning" a brawl means, or these stay
   unbuildable.
3. **B-class grows the most.** Gauntlets and group fights are already
   B-class by definition (multi-man). The combat inventory's gauntlet/Rumble
   work does not change the B *definition*, it changes the B *count*: every
   gauntlet stage currently folded into one match ID (e.g. Book 4's
   Masterpiece/Minotaur/Old Guard gauntlets, Book 2's Ascension/Babel
   stages) may split into per-stage combat units, and every Rumble (Book 6
   M18 40-man; the 50-person Turmoil finale) may split into per-elimination
   units. That would raise B well above 91 and raise the fought total well
   above 223 — same books, finer unit of counting. **The two lanes must
   agree on the unit (match vs stage vs elimination) before either total is
   quoted as final.**
4. **C-class shrinks only by owner ruling, not by reclassification.** A
   C match with an unnamed opponent (Book 1 M1–M4, Book 5 X23) does not
   become playable because a combat inventory exists — it becomes playable
   only if the owner names the opponent or the TXT grep finds one. A C
   match with no outcome (Book 5 X42/X43, M21) promotes only if the owner
   states an outcome.
5. **Career gains more than Story does.** Brawls and group fights are
   mostly *world* content in Story Mode (they happen around the book's
   spine), but in Career they are the picked character's playable content:
   a Maime career gains the Book 4/5 brawls, a Jager career gains the
   handicap fights, a Minotaur career gains the recruitment gauntlets. The
   combat inventory therefore changes the Career-playable-per-archetype
   columns in §3 more than it changes the Story-canon columns.
6. **The 1v1-live constraint still gates everything.** Even if the combat
   inventory promotes 20 brawls to A, live play is 1v1 only today — brawls,
   gauntlets, Rumbles and group fights are sim-first until the live
   multi-man engine lands, same as B-class. The combat inventory changes
   *what is buildable*, not *what is playable live today*.

**Dependency (exact):** the combat-inventory lane owns the new counts. This
file's §3 tables are valid against the reconciled ~223 file and must be
re-run against the combat inventory's unit definitions when it lands. No
workspace file named as a "full combat inventory" was found in this lane's
search — if it exists under another name, its counts were not read here and
its totals are not incorporated.

## 5. Divergence points — loser path / Change History / alternate history

**The rule both modes already share (from the career plan §3.4):** a pivotal
choice is only built where the book *shows* a decision being made. The same
rule applies to loser-path divergence: a changed outcome is only built where
the book shows the fork. Everything else is objectives-and-flavor, not a
branch.

**Divergence points that matter (★ matches from §3, collected):**

| # | Match | Fork | What changes if the loser wins |
|---|---|---|---|
| 1 | B1-M11 Life in Limbo | Stick-Up wins 2-1 | No Architect era as written; Act 2's heel-champion spine has no heel champion |
| 2 | B1-M13 Triple Threat title | Zenith or Cold Frost wins | Act 2 "champion who will not defend" assumes Bannon holds the AWE World title |
| 3 | B2-M2 Pure Rules (P2) | Bannon loses clean | Loses the title, gains Atlas as ally sooner — the Act 2 alliance forms early |
| 4 | B2-M13 Babel crane (D7) | Zero Point lives / Bannon loses | Zero Point's later appearances stop being a continuity problem — or become one |
| 5 | B3-M26 Chamber | Elias retains | Bannon never holds JPCW World; the handover has nothing to hand over |
| 6 | B3-M28 Architect vs Nihilist | Zero Point wins | The Core is never founded; Act 4 has no home |
| 7 | B3-M31 Loser-Leaves-JPCW | Stick-Up wins | Bannon leaves JPCW; a Bannon career's Act 3 ends in exile |
| 8 | B3-M3/M8 Openweight | The other vacant-claimant ruling | Title lineage for every later act flips with the ruling |
| 9 | B4-M22 War Games | Dynasty wins | The New Gods outcome inverts; Act 5's Resistance/Dynasty war starts from the other side |
| 10 | B5-M21 CRASH War Games | Outcome unstated | Cannot build a divergence until the owner states the canon outcome |
| 11 | B5-K3 King of the Pit final | Triple X wins | Finxsse is not KING OF THE PIT; the Pit title flips |
| 12 | B5-X1 Pink Slip Death Match | Resistance survives | The "Resistance wiped out" beat — the faction survives into Act 6 |
| 13 | B5-M20/X27 depose Slump (P6) | Bannon cuts a deal | Book 6 setup changes — flagged high-risk fork |
| 14 | B6-M18 40-man Rumble | Anyone but Ford wins | The Throne changes hands; the Book 6 ending and everything after rewrites |
| 15 | B6-M20 Iron Man | Hall Nighter wins 3-2 | The Hall Nighter/Hitman arc flips |

**OWNER CALL OWED — do NOT decide here (the central open question of this lane):**

When the player wins as the book loser (Story Mode Change History) or takes
the other fork (Career pivotal choice), does the game:

- **(a) Rejoin canon at the next chapter** — the win is a what-if contained
  inside the chapter; the next chapter starts from book canon regardless
  (the "Change History" reading: you changed history *in that match*, the
  book resumes); or
- **(b) Branch into alternate history** — the win persists, later chapters
  play out from the changed outcome, and the game tracks a divergent
  timeline (the "alternate branch" reading: you changed history, and
  history stays changed)?

This lane does not decide it. What rides on it: whether §3's ★ matches need
one chapter file each (rejoin) or a branching chapter tree with alternate
continuations (branch); whether Career needs a timeline/flag system
(GhostWriter's GlobalFlagOption is the structural home for it, 22 files,
score 0); and whether Story Mode's unlock chain can ever diverge or only
ever rejoin. The career plan's P6 note already flags the deal-with-Slump
fork as high-risk precisely because a branch there rewrites Book 6 — that
risk assessment assumes (b), and must be revisited if the owner picks (a).

Subsidiary owner calls inside the divergence question (also not decided here):
- Do alternate-history wins unlock anything (titles, attires, chapters), or
  are they contained what-ifs with no persistent reward?
- If (b), how far does a branch run — one chapter, one act, or to the end of
  the books? And does a branched timeline get its own save, or overwrite canon?
- Zero Point's death (D7) is the sharpest case: if (a), the crane match is a
  contained what-if and Zero Point's reappearances are not a problem; if (b),
  the crane match needs a death ruling before it is playable at all.

## 6. Owner calls owed (full list — flagged, not decided)

Carried from the career file §3.12 (D1–D17) plus this lane's additions.
Numbers D1–D17 are the career file's; L1–L4 are this lane's.

| # | Decision | What rides on it |
|---|---|---|
| D1 | Created wrestler (MyPLAYER) vs pick-any-book-character — both, roster-only, or created-only? | Entire character-select and progression design; a custom character has no book matches until ruled |
| D2 | The 136 number — settled for Story counts by the reconciled file (~223), but: does Career reuse Story Mode's match pool or have its own? | Career match-pool size; this lane assumes shared pool (§1) pending the call |
| D3 | Book 7 / New Game Plus boundary — Career's own NG+ loop, or hand off to God Within? | Post-story loop; whether God Mode OS art belongs in Career; Act 7 placement |
| D4 | What are the 2 division-based storylines — Book 1 Face Run vs Heel Run (this plan's mapping), AWE vs JPCW brands, or WWE-style men's/women's divisions? | Two-storyline structure for Act 1 |
| D5 | M/F pivotal-choice override — books name women on the roster (Lady Rhiannon, Astrid) but no women's division. How do M/F paths work? | Override system design |
| D6 | Life in Limbo Match rules + Tag Match of Isolation rules (shared Story Q1) | Blocks Act 1 signature match (B1-M11) and Book 3 tag match (B3-M30) as fully-ruled chapters |
| D7 | Zero Point's death — real death, worked/kayfabe death, or undone? (Bk2 crane, reappears Bk3/Bk5) | Blocks B2-M13 as playable; also governs C3/C4 deaths (Bk5) and X12 (Bk4) |
| D8 | Bannon-as-owner beats — JPCW handover + founding The Core: Career endgame, GM-mode beats, or both? | Career/GM boundary at Act 3 |
| D9 | 4-vs-7 Labyrinth gatekeepers — 7 layers, 4 named gatekeepers | Blocks Act 4 chapter assignment; layers 1, 3–7 have no named gatekeeper |
| D10 | Tower identity, Books 2 vs 4 — same tower or different? | Blocks Act 2/Act 4 arena work |
| D11 | Voice casting approval — Kokoro fixed voice per character + Qwen3-TTS 3-second references | Gates all voice recording (never clone a real wrestler without consent — already policy) |
| D12 | Theme-brief approval — owner approves each ACE-Step theme brief, or lane proceeds from book brand palette + character? | Gates theme generation (approval gate, not blocker) |
| D13 | Preface as Career opening? — arrest / "It's all mine" / Maime born in the jail cell: Career opening, Story-Mode-only, or kept out? | Career opening chapter |
| D14 | Career calendar — 9 verified weekly shows, or the AWE/JPCW calendar of Books 1–3? And who books them (8 of 9 weeklies have no named GM)? | Weekly structure for Acts 1–3 |
| D15 | Post-story loop content — NG+ replay as another character, Universe free play, or generated rivalries? (Tied to D3) | What "keep playing" means |
| D16 | LP/astrology as gameplay stats? — strip from dialogue (already decided); survive as a Career stat/progression system, or cut entirely? | Progression stat design |
| D17 | PreviousYear 24 files — drop 2K25's story outright, or keep a "previous year" recap chapter? | Drop row in the re-skin plan |
| **L1** | **Rejoin canon at next chapter vs alternate branch (§5)** — the central open question of this lane | Whether ★ matches need one chapter file or a branching tree; whether a timeline/flag system is built |
| **L2** | **104/28 vs ~107/~29** — trace the brief's 104 playable / 28 not-yet to a source, or adopt the reconciled file's ~107/~29 | Which counts get quoted anywhere |
| **L3** | **Combat-inventory unit** — match vs stage vs elimination as the counting unit (§4) | Whether the totals go to ~223 or well above it; whether §3 tables need a re-run |
| **L4** | **Sparring tests (Book 3 S1–S3) + Book 7 boss encounter** — count as matches/chapters, training chapters, or not at all? | 3 + 1 units at the edge of the count; S2/S3 are protagonist/rival training content if counted |

Shared Story Mode owner questions that also block Career (from the career
file §1.4.1, restated — do not re-ask separately, they are the same calls):
Life in Limbo rules (= D6); Tag Match of Isolation rules (= D6); Zero
Point's death (= D7); 4-vs-7 gatekeepers (= D9); Tower identity (= D10);
War Games team split / win condition at 50; Book 7 existence; preface files
before Book 1 (= D13).

## 7. What is blocked (no owner action needed for these — work items)

1. **Live play is 1v1 only.** All 91 B-class matches — and every brawl/
   gauntlet/Rumble/group fight the combat inventory adds — are sim-first
   until the live multi-man engine lands. No fresh phone_play census exists;
   rendered live play on a phone is unproven for everything here.
2. **Rosters: 0 of 17 brands fully named.** Era snapshot pick (owner call,
   §6) gates every sim/season/week in both modes; 13 people sit on two-plus
   rosters across eras.
3. **StoryMaster / StoryModeConfig / STY chapter files do not exist.**
   Neither do CareerMaster / CareerModeConfig / CAR chapter files, the
   objectives engine, or `Subtitle_Story.jsfb`. Modes-hub entry still says
   Showcase, not Story Mode. `CUTSCENES.json` does not exist on main or
   web-upgrade; `assets/story/` absent on main.
4. **MyRISE chapter contents missing** (2,451 files, unextracted `.jsfb`) —
   no per-chapter RTR/cutscene/line count exists; the §3.6 TBD rows in the
   career file stay TBD until decoded.
5. **Subtitle files missing (bf01):** Career 19 KB, Promo 329 KB, Universe
   118 KB, Showcase 17 KB. Career re-write starts from the books, not from
   decoded WWE lines.
6. **GhostWriter (22 files, score 0) + CutsceneAssembly contents (12,728
   files)** — the story-authoring and RTR-cutscene engines. RTR is gated on
   clips; MP4s + voiceovers are not.
7. **Tier 0 brick not appended** — `BANNON_2K26_TIER0` occurs 0 times in the
   live build; Tier 0 JSONs 404 live. Wiring patches are prepared in
   `bannon-show-mode-wiring/`; a VM/git-authed lane must run `RUN_SHEET.md`.
8. **Book 4 / Book 6 TXT lines not re-grepped** for Act 4/Act 6 beats
   (SUMMARY-level in the career plan) — the TXT grep must pin file + line
   for every beat before it is built. The combat inventory (§4) is the same
   class of dependency: §3 tables must be re-run against its unit
   definitions when it lands.
9. **No 2K22–25 Showcase files anywhere** — only 2K26's registry exists.
   Acquisition path is owning the games on Steam + Aurora/jsfb extraction;
   no public ShowcaseMaster parser exists.
10. **God Within foundation (PR #186) is open** — the Island brick loads
    inert, ENABLED=false, inside God Within only. Act 7 / NG+ cannot be
    placed until D3 is answered and the foundation lands.

## 8. Build order (recommended — follows the career plan §3.11)

1. `.jsfb` decode / inventory (no owner action): MyRISE chapter contents;
   replace every TBD with a verified count.
2. TXT grep (no owner action): pin file + line for Act 4/Act 6 beats; list
   preface files in order; re-run §3 tables against the combat inventory
   when it lands (L3).
3. **Act 1 first:** CareerMaster + CareerModeConfig + `CAR_A1_000…`
   chapters, Face Run + Heel Run + betrayal hinge, objectives from the TXT,
   arena (`awe.json`), unlocks. Prove one chapter live (objectives pass,
   cutscene plays, unlock lands), then the next. Do not build all six acts
   before proving Act 1.
4. Acts 2–6 in order, one act at a time; owner questions asked as they arise
   in that act — not all up front. **L1 (rejoin vs branch) must be answered
   before the first ★ match is built as a loser-path chapter** — it decides
   whether that chapter is one file or a branch.
5. Act 7 / NG+ last, only after D3.
6. Engine wiring: chapter files as data (not code) so a new act is a data PR,
   not an engine PR; objectives wired to the fight engine (`startFight` +
   objective checks, not just win/lose); unlocks to localStorage (offline);
   cutscenes via CutsceneAssembly / GhostWriter refs once decoded.
7. Deploy rule: new Career/Story data paths go in **both** deploy lists
   (`build_deploy_tree.py` WHOLE_DIRS and `bundle_apk_assets.cjs`) in the
   same PR, or they 404 on phone/APK.
