# Bannon Story Mode — Cutscenes + RTRs

Owner order 2026-11-22: build ALL of it, like WWE 2K26 and other wrestling games do, to immerse the player in the story. Workspace-only drafts — nothing merged, appended, live, or deployed. Live build is still ring kit + chop clip only.

## Source base

- 223 sanctioned fought matches reconciled: Book 1: 16, Book 2: 15, Book 3: 51, Book 4: 48, Book 5: ~73, Book 6: 20, Book 7: 0.
- 104 playable-now-live (1v1), 91 buildable-as-chapter (multi-man / tag / tournament / War Games / Rumble / Iron Man, sim-first), 28 not-yet.
- Unsanctioned matches, brawls, backstage brawls, group fights, gauntlets, Rumbles, PPVs, ambushes: full inventory was landing in `~/workspace/bannon-story-mode-all-combat.md` — that file was NOT present when these three lanes ran. The cutscene plan covers the 223 sanctioned matches only; the RTR engine uses brawls only from the reconciled all-matches table; the immersion lane carries 32 non-match records (outline-only, brawls, duplicates, announced-not-fought, sparring tests, Book 6 debate, Book 7 boss encounter, preface prologue, Labyrinth/Turmoil clusters). The brawl inventory still needs that file before it can be scripted/wired.
- Count deltas flagged, not smoothed over: inventory file prose said ~107/~91/~29 but its parsed tables give exactly 104/91/28; Book 6 is 19 fought in the table vs 20 in the headline (B6-M6 blueprint-only); Book 5 fought-as-scripted is 67 (74 rows minus 7 beats) vs the inventory's ~73 — the 7-match delta sits entirely in Book 5 duplicate/beat calls.

## 1. Cutscene plan — `~/workspace/bannon-story-mode-cutscenes/`

Scripts only, no video generated. Files: README.md (master index, rules, counts, generation queue, 15 owed decisions), book1-life-in-limbo.md, book2-structural-collapse.md, book3-war-of-warped-corruption.md, book4-core-unlocked.md, book5-level-99.md, book6-kayfabe-is-real.md, voice-cast-and-music-briefs.md, CUTSCENES.json (machine registry, 159 entries).

Per book (3 MP4s per chapter: intro / mid / post):

| Book | Chapters | Cutscenes | Key beats scripted |
|---|---|---|---|
| Book 1 — Life In Limbo | 6 | 18 | Fall of Solaris Justice (prologue, no match) · Tag Team Rise · Maime Unleashed (2 DQ losses) · Undercard War · Executioner's Symphony · Life in Limbo / I Quit / Triple Threat finale (Bannon champion) |
| Book 2 — Structural Collapse / Tower of Babel | 5 | 15 | Champion's Cracks (Cruz, Atlas) · Tag Wars · The Contract (No Contest) · Ascension (3 stages) · Tower of Babel (crane death — cutscene-only, blocked) |
| Book 3 — War of Warped Corruption | 12 | 36 | Championship Decree (Kennedy/Combs, Elias installed) · Title Carousels I–II · Loyalty Test · Vandal War · 5v5v5 · 8-Man Chamber (Bannon wins) · Tests of Vengeance · Archives · Isolation/Annihilation · Loyalty + Nihilist finale (founds The Core) |
| Book 4 — Core Unlocked | 10 | 30 | POWER (5v5, Bannon sole survivor) · UNLOCKED (Cody chaotic GM) · Masterpiece Gauntlet · Minotaur Recruitment (Jean = Radiant Child, Vincent = Starry Knight — old summary had them backwards) · Old Guard Gallery · The Brawl (no-bell beats) · Keys I–II (Island/Swamp/Bridge, Factory/Glass House/Ruins) · Turmoil I–II + War Games finale |
| Book 5 — Level 99 | 14 | 42 | The Grind (Maime) · Zero Point vs Chainmail (EVP) · THE CRASH I (pre-show deaths stated, never shown) · Admin vs Titan · King of the Pit (Finxsse wins, boat) · Gallery/Coven · Factions at War · Grand Prix (Toxin beats Cain) · Lobby · White House · Three Kings + Match Beyond (incl. the Moppy joke, kept as a joke) · CRASH War Games (outcome unstated) · The Last Bell, Ch. 100 (Bannon pins Ford, One-Winged Angel) · Pit's Leftovers |
| Book 6 — Kayfabe Is Real | 6 | 18 | Banyan Ring · Desert/Temple · Medallions I (Medallion of War won twice — flagged, not merged) · Rap Battle/Lucha/I Quit · Rumble Road (40-man Rumble, Ford wins; First Presidential Debate as promo, not a match) · 60-min Iron Man finale (Hitman 3–2) |
| Total | 53 | 159 | 236 match rows scripted, 216 fought-as-scripted |

Chapter definition: the books' literal chapter numbers conflict across duplicate TXT drafts, so a Story Mode chapter is an arc-chapter — a group of consecutive matches in book order. Every match ID appears exactly once (verified, zero duplicates in the registry). 1 chapter per match would be 223 chapters / 669 MP4s — flagged as a scale decision, not built.

What is scripted: every chapter has intro/mid/post — shot lists (3 shots each, establishing/backstage/post-match only — never generated match action; that is RTR, in-engine), voice lines, and a music brief. Format: MP4 H.264 / WebM, 1280x720, 24 fps, 8 s, `STY_B<book>_<nnn>_<slot>.mp4` — NOT BK2 (licence quote-only, no browser plays it). Dialogue marked [verbatim] (quoted from the book TXT, e.g. Bannon "There is no return. There is only Bannon. And Bannon is Control.", Combs "We don't fight, kid. We pay people to fight.") or [cleaned] (paraphrase in the cleaned writer's voice); where the book gives no line it says GAP and the cutscene is silent/narration-only. 90 GAP flags across the files. No slur from the book text is reproduced. Voice: Kokoro-82M first (narrator `af_heart` fixed; other voice IDs deliberately NOT invented — cast lock is an owner gate), Qwen3-TTS second, Gemini Flash hero 2-speaker scenes only (candidates: B3-01 decree, B3-12 Bannon/Stick-Up, B5-13 Bannon/Ford). Music: ACE-Step 1.5 (6 book themes + 10 cast themes + 7 weekly-show themes) + Stable Audio 3.0 (6 beds). ~4,800 words / ~35 min of voice estimated from the scripts.

What needs doing next (video / voice / music):
1. Owner gates first: voice-cast lock, theme-brief approval, owed decisions below.
2. Verify free tiers on the day generation starts (Seedance daily credits + no-watermark on seedance.tv; Flow 50/day; Veo 3.1 Fast/Quality retire 2026-12-05 — do not build on them).
3. Video: Flow/Veo 3.1 Lite for all 53 intros (5/day = 11 days) → Seedance for 53 mids (verify first, Wan fallback) → Wan 2.2 local for 53 posts (~9 hrs; 159 clips ≈ 27 hrs if Wan ran alone). ~1.3 GB at 720p, ~1.7 GB with retakes. One chapter / one proof / one PR, Book 1 first, `phone_play` proof each time.
4. Voice: Kokoro narration → Qwen3-TTS character lines → Gemini hero scenes batched (≤10 req/day), subtitles for every line.
5. Music: 6 book themes + 6 beds → 10 cast themes → 7 show themes.

## 2. RTR cutscene engine — `~/workspace/bannon-story-mode-rtr/`

Files: rtr-engine.js (dependency-free Node engine, node --check clean), rtr-engine.test.cjs (headless harness), story-chapters.json (chapter data generated from the reconciled all-matches table — 247 rows: A 104, B 91, C rows 52 including outline-only and explicitly-not-a-match rows; A=104 and B=91 match the reconciled table exactly), README.md.

The engine exposes playCutscene(chapter, beat), playPromo, playBackstage, playPostMatch, and playBrawl, plus resolveChapter and listChapters. Every call returns status, playable, plan, refusals, and gaps, and a refused beat emits no plan. Plans are deterministic timestamped shot lists with camera moves (wide, push-in, close-up, over-shoulder, two-shot, crane, ramp, hard-cut, tracking), lighting cues (house, spot, neon-shinobi, tungsten, dim-backstage), character placement, entrance/exit, promo staging, and unlocks. Dialogue is caller-supplied only with a source per line (book file+line or caller-supplied); unsourced lines are dropped and listed as DIALOGUE-GAP, and the brick contains zero lines of invented book dialogue. Casting never auto-maps a book character to a rig: the only models in hand are stand-in rigs (Finn Balor 2019, 177 joints; Big Cass, 175; Elias; Enzo Amore), any plan using them is flagged standIn true, never canon casting. Arenas in hand are the 2K26 ring kit (live, PR 351), the six-sided ring / Face Club arena spec, Shinobi Island / Face Club arena, and textured 2K19 arenas. Class B chapters (multi-man, tag, gauntlet, War Games, Rumble, Iron Man) return sim-only plans, not live play. Brawls play as segments with no bell and no pin, and a winner is recorded only if the book states one.

What plays headless: node --check clean on both engine and harness; harness 36 passed, 0 failed, exit 0. Headless plays confirmed: class A chapter intros, mid-match beats with live clip 4662 Reach-Chop, entrances (procedural walk, no clip invented), six-sided ring chapters, promos with sourced caller lines, post-match with a sourced outcome (including a labelled WHAT-IF loser path that rejoins canon), in-ring brawl segments, and backstage only as MP4-backed segments when the caller supplies an existing MP4. Refusals all verified by test: class C not-yet chapters, unknown chapters, uncast book characters, rigs not in hand, arenas not in hand, undecoded clips (including Coup De Grace 54889), unknown camera moves, promos with no lines, post-match with no outcome, and brawls in venues not in hand.

Blocked (exact blockers, plain words):
- No backstage RTR can play, because no backstage 3D set exists in hand — the only backstage asset, the Goldberg Backstage prop, is still locked inside bakedfile01 on the Oracle VM and has never been extracted, so backstage only works as a supplied generated MP4.
- No book character can appear as themselves, because no book-character model exists — only the four WWE stand-in rigs are in hand, so every cutscene needs explicit caller casting or it is refused.
- Only one animation clip is live, the chop 4662, so any spot needing another move is refused until that clip is decoded and landed; the 135 decoded mod-pack clips are workspace-only and count only when the caller supplies an existing file path.
- The full unsanctioned/brawl list is not wired, because bannon-story-mode-all-combat.md does not exist on disk — brawls here come only from the reconciled all-matches table, and brawl venues like warehouse, parking lot, desert, strip club, barroom, swamp, and boiler room have no 3D sets and are refused.
- No book dialogue or per-chapter script is in hand, because no OTTR book text file is on disk, so every line must be caller-supplied or the beat is refused or gap-flagged.
- Nothing here is live in the game yet — the live build is still only the ring kit plus the chop clip, and this brick is a workspace draft, not a live build.

## 3. Immersion systems — `~/workspace/bannon-story-mode-immersion/`

Record file RECORD.md in that directory; also README.md. Headless test: `node test/run-headless.cjs` — 24/24 checks pass, exit 0.

What was built:
- src/schema.js — StoryMaster / StoryModeConfig / chapter, objective, segment validation. src/chapters.js + data/chapters.json — all 223 chapters (104 A live, 91 B sim-only, 28 C blocked), parsed from the reconciled TXT-grep inventory (bannon-story-mode-all-matches.md) by the kept parser in scripts/generate-chapters.py; winner known for 171, winner+loser for 137, specific finish for 64. No participant, stipulation, outcome, line, or voice was invented.
- src/objectives.js — objectives engine: gated progression in order, win-without-objectives = match rewards only, loss = retry the chapter. One required objective per defined path; 0 spot objectives and 0 optional objectives invented (the inventory states almost no spots, and the rule is: finish only, no invented spots).
- src/paths.js — Relive (winner, canon) vs Change History (loser, WHAT-IF cutscene, rejoins canon at next chapter — recommendation only, owner has not ruled; alternate-timeline branch explicitly NOT built).
- src/promos.js, src/interviews.js, src/backstage.js — pre-match promos, post-match interviews, backstage segments. All refuse to invent: no sourced TXT line/beat (file + line) = blocked-gap, line/beat left null. Backstage also carries 32 non-match records in data/segments.json (outline-only slots, brawls, duplicates, announced-not-fought, 3 sparring tests, Book 6 debate, Book 7 boss encounter, preface prologue, Labyrinth/Turmoil clusters).
- src/rivalries.js + data/rivalries.json — 14 rivalries from repeated clean-1v1 pairings (top: Cain Elias vs Kenji Saito x3; then 13 pairs x2, incl. Bannon vs Grixf, Bannon vs Stick-Up, Finxsse vs Zero Point, Hall Nighter vs Hitman). Aliases NOT merged (Stick-Up / Cyborg Stick-Up / Reverend Stick Up / Jackboy flagged).
- src/voice.js — routing only, no audio generated: Kokoro-82M first (bulk), Qwen3-TTS second (character voices, needs owner-approved reference clips), Gemini Flash TTS hero-lines-only. Only the narrator is cast (Kokoro `af_heart` default); every wrestler voice unassigned.
- src/cutscenes.js — 3 MP4 slots per chapter (669 clips for 223), H.264 720p + WebM VP9 alt, HTML5 `<video>`, NOT BK2, plus RTR slots. No video generated.
- data/owner-decisions.json — 16 owner-flagged decisions, all not-decided (see below).

Per-book objective counts (required objectives only; Relive defined / Relive gap / Relive blocked / Change defined / Change blocked / required total):
- Book 1 (16 ch): 9 / 2 / 5 / 9 / 7 / 20
- Book 2 (15 ch): 3 / 10 / 2 / 3 / 12 / 16
- Book 3 (51 ch): 44 / 2 / 5 / 35 / 16 / 81
- Book 4 (48 ch): 36 / 12 / 0 / 13 / 35 / 61
- Book 5 (73 ch): 50 / 5 / 18 / 26 / 47 / 81
- Book 6 (20 ch): 16 / 1 / 3 / 5 / 15 / 22
- Book 7 (0 ch): 0 / 0 / 0 / 0 / 0 / 0
- Total (223 ch): Relive 158 defined / 32 gap / 33 blocked; Change 91 defined / 132 blocked; 281 required objectives. Change is defined only for clean 1v1 class-A chapters with winner+loser in hand; all 91 class-B Change paths are blocked on the undecided partner rule.

What plays headless: the full headless suite (24 checks): node --check clean on all 10 src files + test; 223/104/91/28 and per-book counts; every chapter schema-valid; StoryMaster builds STY_B1_000–STY_B6_190 in book order; gated run proven on B1-M6 (Grixf wins cheap pin) including unknown-id rejection, no-crash on re-completing a done objective, win-without-objectives and loss outcomes; all refusal cases assert their blocker; voice routing (Kokoro → Qwen3 → Gemini hero-only); cutscene slot naming/counts. No browser, network, audio, or video is involved.

Blocked (exact blockers):
- B1-M11 Life in Limbo — owner decision `life-in-limbo-rules`: rules not in hand; objectives cannot be written without them.
- B3-M30 Tag Match of Isolation — owner decision `tag-match-of-isolation-rules`: rules not in hand.
- B2-M13 crane match — owner decision `zero-point-death`: Zero Point dies on rebar (clock 1:45:03); real/worked/kayfabe NOT decided; he reappears in Books 3 and 5. (Same decision as the separately-listed "crane death" — one decision, not two.)
- 28 class-C chapters — blocked per chapter: unnamed opponent, missing stipulation, missing outcome, no-contest, or not-a-match (tank/holograms/mop, brawls).
- 2 draws — B3-X17 and B5-X34: no winner to relive or change.
- 91 class-B Change paths — blocked on undecided `tag-multiman-loser-path-partner-rule` (partner swap vs partner always AI); class-B Relive is defined but sim-only (live play is 1v1 only).
- 32 Relive-gap chapters — book winner not in hand (mostly Book 2 tournament stages, Book 4 Turmoil/Labyrinth stages); TXT re-check required, nothing invented.
- All promo lines, interview answers, backstage beats, canon and WHAT-IF cutscene scripts — NOT WRITTEN; slots only, must be written from the book TXTs (file + line) in the cleaned voice.
- All 669 cutscene MP4s — NOT GENERATED; no generative-video account, GPU, or reference stills wired up here.
- All voiceover audio — NOT GENERATED; no TTS model installed here, no GPU provisioned, no reference clips exist.
- RTR cutscenes — NOT BUILT; gated on the clip pipeline (932 verified moves, 4,779 clips not yet decoded).
- Preface prologue — blocked-gap on undecided `preface-files-order`.

Owner-flagged decisions, NOT decided (16 in data/owner-decisions.json): Life in Limbo rules; Tag Match of Isolation rules; Zero Point death real/worked/kayfabe; 4-vs-7 gatekeepers; Tower vs Tower of Babel; War Games split/entry/win + 50 live-vs-sim; preface files/order; loser-path canon handling (recommendation only: rejoin canon); tag/multi-man loser-path partner rule; Book 7 exists (0 matches; boss encounter is not a match); Book 3 sparring tests S1–S3 count?; Openweight vacant twice (B3-M3 vs B3-M8); Book 2 title status (B2-M2 prose vs outline); King of the Pit semi conflict (B5-K2 blueprint vs prose); EVP ladder retelling (B5-X8 vs B5-X9); Book 5 total ~73 ±few uncertainty. Secondary flags travelling with chapters: B3-M23 count-out inside a Last Man Standing match; B3-M25 elimination log naming two men on no team; B1-M12 Grixf never literally says "I quit".

Caveats: the source file's prose said "~107/~91/~29" but its parsed tables give exactly 104/91/28, matching the brief — 104/91/28 is used throughout. Comma-separated teams parse to their first name only; surname-only winners are resolved to the full participant name only when the 1v1 pair makes it unambiguous. Career Mode was not built here (Story Mode only).

## Bottom line

Built, workspace-only: 159 cutscenes scripted across 53 arc-chapters (Books 1–6); RTR engine headless 36/36; immersion systems headless 24/24, 281 required objectives, 14 rivalries, Relive vs Change History paths. Not built yet: any video (159 MP4s), any voice audio (~35 min scripted), any music, any backstage 3D set, any book-character model, any live play beyond ring kit + chop. Next: owner gates (voice-cast lock, theme-brief approval, 16 decisions), then the full unsanctioned/brawl inventory file, then video/voice/music generation Book 1 first with phone proof per chapter.
