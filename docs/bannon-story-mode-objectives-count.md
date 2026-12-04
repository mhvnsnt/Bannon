# Story Mode — Pick-a-Character Variable Objectives + RTR Cutscenes, and the Match Counts
## Books vs WWE 2K26 Showcase (and all WWE Showcases)

Date: 2026-11-22. Owner direction: like WWE 2K Showcase you do objectives in each
match — that is how the story/match goes — but Bannon does it differently: you pick
the person you want to be, objectives vary depending on who you pick, if you are the
person who won in the book it goes how it went in the book, if you are the person who
lost in the book it goes a different way, because the objective is for you to win
either way, with different objectives in between up to the win / up until the
cutscene. RTR (real-time render) cutscenes just like WWE. Take everything from
Showcase — all the WWE Showcase modes.

Source for the book counts: `bannon-story-mode.md` §2–§3 (canon summaries only).
No OTTR `.txt` is on disk here and the Bannon repo is private, so every book number
below is a **floor from summary-named matches only**. Nothing is invented. The TXT
grep is the step that gives the true total.

---

## 1. THE ANSWER — the two counts

### How many matches in all my books?
- **Named entries in the canon summaries: 27**
- **Minimum playable matches, expanding named tournaments: 34**
  (Babel's 7 stages counted as 7; THE CRASH counted as 3; Ascension counted as 1)
- **True total: UNKNOWN until the TXT grep — and certainly much higher than 34.**
  Book 1 alone is 23 chapters and the summary names only 3 matches. Book 5's
  King of the Pit is a whole tournament whose earlier rounds are unnamed. Every
  book has the same gap. Do not quote 34 as "the books have 34 matches" — quote
  it as "at least 34 named, more in the TXT files."

### How many matches in WWE 2K26 Showcase ("Punked")?
- **21 matches** — 10 historical CM Punk matches + 11 What-If / Fantasy Warfare /
  Change-History matches, plus a separate 20-person Showcase Gauntlet mode
  (not a story match). Verified by three independent guides (Operation Sports,
  GameRant, Beebom / games.gg) and corroborated by the files in hand: 89 files,
  56 distinct, `PNK000/PNK010/PNK020…` — one chapter file per match, step 10,
  21 chapters. Unlocks: 33 superstars, 17 arenas, 7 alternate attires.

### Head-to-head
- Books (floor, 34) already beat 2K26 Showcase (21) by 13 matches.
- Books (floor, 34) are ~40% of **all five** recent WWE Showcases combined (85).
- After the TXT grep the books will very likely pass 85 — Book 1's 23 chapters
  alone, at even one match every two chapters, add ~8–11 more matches.

### How many matches in ALL the WWE Showcase modes?
| Game | Showcase | Core matches | Notes |
|---|---|---|---|
| WWE 2K22 | Rey Mysterio | **12** | 11 + 1 bonus tag (Rey & Dominik vs Rollins & Murphy, Payback 2020). 10–15 objectives per match. |
| WWE 2K23 | John Cena — "Never Give Up" | **14** (+ 3 bonus = 17) | You play Cena's OPPONENTS in his 14 biggest losses — the closest WWE ever got to Bannon's loser-path idea. Bonus: "The Choice" + 2 more. |
| WWE 2K24 | Forty Years of WrestleMania — Showcase of the Immortals | **21** | 21 WrestleMania matches, 5 decades. Slingshot live-action ↔ gameplay transitions. |
| WWE 2K25 | The Bloodline's Dynasty | **17** | 5 Relive + 6 Change + 5 Create = 16 named, + 1 bonus match at the start (GameSpot). 15 were revealed pre-launch. Host: Paul Heyman. |
| WWE 2K26 | CM Punk — "Punked" | **21** | 10 historical + 11 What-If/Fantasy. Host/narrator: Punk. Gauntlet: 20 opponents, Legend difficulty, lose = reset, unlocks everything. |
| **Total 2K22–2K26** | | **85 core (88–89 with 2K23's 3 bonus matches)** | |

What Bannon takes from each (structure only, never Punk/Cena/Rey content):
- **2K22:** 12-match arc, bonus match unlocked only by completing all objectives
  in the first 11 — Bannon copies that for its bonus chapters.
- **2K23:** the precedent for the owner's idea — you play the LOSER's opponent
  and change history. Bannon generalises it: you can play EITHER side, every match.
- **2K24:** Slingshot transitions (real footage ↔ gameplay). Bannon has no real
  footage, so its version is RTR ↔ book-text / comic-panel, see §3.
- **2K25:** Relive / Change / Create three-way split — Bannon's winner path is
  Relive, loser path is Change, and book dream matches (if the TXT names any)
  are Create.
- **2K26:** What-If matches + Gauntlet (20 in a row, lose = reset, unlocks all).
  Bannon copies the Gauntlet for the Labyrinth (7 gatekeepers) and the Tower
  (50-person War Games, sim-first).

---

## 2. Book match count — per book (summary-named only)

| Book | Named entries | Expanded playable floor | What is in it (summary-named) |
|---|---|---|---|
| Preface (before Bk 1) | 0 | 0 | No preface file named in any accessible source. TXT list step. A preface file with no match becomes a cutscene-only prologue chapter, not a skipped file. |
| Book 1 — Life In Limbo (Ch. 1–23, ~2,675 lines) | 3 | **3** | B1-M1 Life in Limbo Match (Bannon vs Jackboy/Stick-Up, rules GAP); B1-M2 I Quit — The Purity of Pain (Bannon vs Grixf); B1-M3 Triple Threat, AWE World Heavyweight Championship (Bannon vs Zenith vs Cold Frost). Certainly more matches in 23 chapters — all TXT-GREP. |
| Book 2 — Structural Collapse / Tower of Babel (2,164 lines) | 4 | **≥10** | Ascension Tournament (≥1, field GAP); 1h45m crane match (Zero Point dies on rebar — owner Q, do not build as a playable win yet); Seven-stage Tower of Babel Tournament = **7 matches** (Fatal 4-Way stage: Bannon vs Atlas, El Toro, Rey Fuego); TLC Scaffold Match atop the Tower (Bannon vs "The Executioner" Cain Elias). |
| Book 3 — War of Warped Corruption (2,966 + 769 lines) | 5 | **5** | Corporate Elite Six-Man; NWC Tag Match of Isolation (rules GAP); Archives Annihilation (Bannon vs The Vandal); Final Test of Loyalty, Loser-Leaves-JPCW-Forever (Bannon vs Stick-Up); "Architect vs. Nihilist" (Bannon vs Mr. Zero Point — founds The Core). |
| Book 4 — Core Unlocked (Pts 1 & 2) | 8 | **8** | 7 Labyrinth gatekeeper matches (4 named Masterpiece: Minotaur, Radiant Child, Starry Knight, Surrealist — 4-vs-7 problem, per-layer assignment GAP); 50-person War Games Tournament Turmoil, Tower roof, two rings, one cage (team split/entry/win GAP; sim-first, prove 30 live before promising 50). |
| Book 5 — Level 99 (Pts 1 & 2; 1,912 + 8,421 + 5,783 lines) | 4 | **≥6** | THE CRASH War Games for the Admin Keys = ≥3 (War Games itself + Finxsse beats Zero Point in a ladder match + Iida beats Saito; Jager silenced by Mute Strike); King of the Pit tournament, Cooling Tower (finals only named: Triple X vs Finxsse, Pt 2 Ch. 58 — earlier rounds GAP); Battle of the Banyan (participants GAP); Ch. 100 "The Last Bell & The Kayfabe Protocol" (Bannon pins Commander John Ford with the One-Winged Angel, no-rules mud-war). |
| Book 6 — Kayfabe Is Real (Pt 1 incomplete, ends Ch. 7; Pt 2, 3,083 lines) | 3 | **2** | Temple tag (Shinobi + Stick-Up vs Vato and Razor); Banyan Ring main event (Finxsse vs Hall Nighter); Elias Brothers double chokeslams (a spot/promo, counted as 0 matches — do not build it as a match unless the TXT says it is one). First Presidential Debate is a promo/debate chapter, not a match. |
| Book 7 — title unknown | 0 | **0** | 259-line file read 2026-11-20 (Curtis Bowe "feral butcher", Nikolai Petrenko). No title, no summary, no matches named. GAP — locate the file first. Owner: if there is no Book 7, there is no Book 7. |
| **TOTAL** | **27** | **≥34** | Floor only. True total comes from the TXT grep. |

Book 4's own show rule (applies to Story Mode's chapter format for every book):
every show/PLE/PPV, even weekly/recurring, is a full-card event broadcast with
intros, low/mid/high-card matches, openers, promos and backstage segments. That
means the TXT grep will find undercard matches the summaries never mention —
the 34 floor is conservative by design.

---

## 3. The design — pick-a-character variable objectives + RTR cutscenes

### 3a. The one-line rule (owner, 2026-11-22)
You pick the person you want to be. Objectives vary by who you pick. If you are
the book winner, it goes how it went in the book. If you are the book loser, it
goes a different way — because the objective is for YOU to win either way — with
different objectives in between, up to the win, up until the cutscene.

### 3b. Chapter data model (one file per chapter, `STY_Bx_yyy`)
```
StoryChapter {
  id, book, chapterNo (TXT-grepped, never guessed),
  match: { type, stipulation, arena, show },
  participants: [ { wrestler, bookRole: winner | loser | other, playable: true } ],
  bookWinner, bookFinish,            // canon, from the TXT
  paths: {
    <wrestlerId>: {
      label: "Relive" | "Change History",
      objectives: [ Objective, ... ],   // 3–5, in order, gated
      finish: { move, pin/submission, ... },
      postMatchCutscene: <RTR cutscene id>,
      unlocks: [ ... ],
      canonFlag: "canon" | "what-if"
    }
  },
  introCutscene, midMatchCutscene?, outroCutscene
}
Objective { id, text, type, target, optional: bool, failState: "retry-objective" | "chapter-failed" }
```
- Every participant in the match is playable, including tag partners (you pick
  one; the partner is AI, and can be swapped mid-match in tag chapters — the
  partner's objectives are shown as "team" objectives, not yours).
- Multi-man (Triple Threat, Fatal 4-Way, 6-man, War Games): every entrant is a
  pick. Eliminations / pinfalls are per-character objectives, not shared.
- The chapter is complete when YOUR path's objectives + win are done. Winning
  the match without the objectives = match rewards only (like WWE: win = arena /
  wrestler, all objectives = attire / bonus). Losing = retry the chapter, not
  the book.

### 3c. Winner path ("Relive") — goes how it went in the book
- Objectives are the book spots, in book order, following match psychology
  (shine → heat → comeback → finish). Example: the book spot belongs in the
  heat or the comeback, never at random.
- The finish objective IS the book finish (move, pin/submission, stipulation).
- Post-match RTR cutscene = the book outcome, canon. Unlocks: the arena, the
  attire worn, the debuting wrestler, the next chapter.
- If the TXT gives only a finish and no spots, the chapter has one objective
  (the finish) — do not invent spots.

### 3d. Loser path ("Change History") — goes a different way, you still win
- Same match, same arena, same stipulation — different objectives, built from
  the LOSER's side of the story: survive the book winner's signature spot,
  turn the spot around, hit YOUR finisher first, win by the stipulation's other
  route (e.g. in an I Quit match, make THEM quit; in a ladder match, grab the
  prize before they do).
- The finish objective is YOUR win — same win condition type, different winner.
- Post-match RTR cutscene = the "What If" cutscene: what changes because you
  won. It is labelled WHAT-IF on screen, and it does NOT rewrite the book.
- **Canon handling (the only honest way to do it):** the book outcome stays
  canon for the next chapter. The loser-path win is a What-If branch: after its
  cutscene, the game says so ("What if [loser] had won?") and rejoins the canon
  timeline at the next chapter — exactly how 2K23's Change History and 2K25's
  Change History work. The alternative — letting a loser-path win rewrite the
  next five books — is not buildable and not what the books say. If the owner
  wants a full alternate-timeline branch, that is a separate owner call, not
  assumed here.
- Unlocks on the loser path: the loser's attire / the What-If cutscene / the
  wrestler. Canon unlocks (arena, next chapter) are shared — you never lock
  story progress behind playing the loser.

### 3e. Objectives in between — the shape of every path
Every path, winner or loser, is 3–5 objectives in order (gated — objective 2
appears when objective 1 is done, like WWE's top-left objective list):
1. **Shine** — establish your character (e.g. "Hit 5 strikes", "Win the opening
   exchange", "Tag your partner in").
2. **Heat** — the book spot, or surviving it (winner: do the spot; loser:
   survive / reverse the spot).
3. **Comeback** — your character's turn (signature, taunt, finisher setup).
4. **Finish** — the book finish (winner path) or your win (loser path).
5. **Optional bonus** (not gated, not required): e.g. "Win without using a
   weapon", "Win in under 5 minutes" — bonus unlock only, never blocks the
   chapter. WWE's 2K22 matches had 10–15 objectives; Bannon uses 3–5 required
   + 1–2 optional, because the books rarely describe 10 spots per match.

Objective types (from the 2K26 structure + Bannon's engine): do-a-move,
do-a-spot, damage-a-body-part, taunt, use-a-weapon, win-by-(pin/sub/escape),
survive-a-spot, reverse-a-spot, tag-in/out, climb / grab / dive. Every objective
must be checkable by the engine (move id / body part / state) — an objective
the engine cannot check is not written into a chapter file.

### 3f. RTR cutscenes — just like WWE, Bannon's way
- **What RTR means:** real-time rendered, in-engine — the actual game models,
  attires and arena, rendered live with camera cuts, not a pre-rendered video.
  WWE's Showcase cuts between Slingshot live-action footage and gameplay; Bannon
  has no live-action footage of its own story, so its cutscenes are RTR only,
  with book narration / dialogue over them (cleaned voice, §4 of
  `bannon-story-mode.md` — fix what sounds too AI-made, do not change the story).
- **Where they sit:** intro cutscene before every chapter (sets the story),
  mid-match cutscene when a gated objective is completed (the book spot plays
  out as a short RTR beat, then control returns), post-match cutscene (book
  outcome on the winner path, What-If outcome on the loser path), plus
  backstage/promo cutscenes between chapters (Book 4's full-card rule: promos
  and backstage segments are chapters too, cutscene-only where the TXT has no
  match).
- **What to take from WWE, all of it:** intro documentary-style narration,
  objective pop-ups mid-match, Slingshot-style hard cuts (RTR ↔ book-text panel
  in Bannon's case), post-match unlock splash, Gauntlet mode (2K26: 20 in a
  row, Legend difficulty, lose = reset, unlocks everything — Bannon: Labyrinth
  gauntlet, 7 gatekeepers in a row; Tower gauntlet, sim-first).
- **What NOT to take:** Punk/Cena/Rey footage, commentary, or attires. Structure
  only. Bannon's cutscenes use Bannon models, Bannon arenas, Bannon dialogue.

### 3g. Worked examples (from summary-named matches only)

**B1-M3 — Triple Threat, AWE World Heavyweight Championship
(Bannon vs Zenith vs Cold Frost). 3 picks, 3 paths.**
- Pick Bannon (book winner — outcome TXT-GREP, assumed winner here only as
  the example; if the TXT says otherwise, the paths swap): Relive — objectives
  are the book spots in order, finish = book finish, canon cutscene, unlocks
  the AWE title + next chapter.
- Pick Zenith: Change History — survive Bannon's comeback, hit your finisher
  on Cold Frost first, pin Cold Frost while Bannon is down; win the title;
  What-If cutscene (Zenith as champion); rejoins canon next chapter.
- Pick Cold Frost: Change History — same shape, your spots, your win.
- All three paths share the arena, stipulation and match; only the objectives,
  the finish, and the post-match cutscene change.

**B1-M2 — I Quit, The Purity of Pain (Bannon vs Grixf). 2 picks.**
- Pick Bannon: Relive — do the Purity of Pain spot (TXT-GREP for what it is),
  make Grixf quit. Canon cutscene.
- Pick Grixf: Change History — survive the Purity of Pain spot, make BANNON
  quit instead. What-If cutscene. Unlock: Grixf as a playable wrestler either
  way (he debuts in this chapter).

**B5-M4 — Ch. 100, "The Last Bell & The Kayfabe Protocol"
(Bannon vs Commander John Ford, no-rules mud-war). 2 picks.**
- Pick Bannon: Relive — no-rules brawl, finish = One-Winged Angel pin, canon
  cutscene (Ford exiled by raft to Hollywood, Bannon seals the Island).
- Pick Ford ("Super Cena" AI-android): Change History — survive the One-Winged
  Angel, hit your finish, pin Bannon; What-If cutscene (the Kayfabe Protocol
  fails). Rejoins canon next chapter.

**Not buildable as a loser-path win yet:** B2-M2 crane match (Zero Point dies
impaled on rebar) — owner question §5 Q2 in `bannon-story-mode.md`: real /
worked / kayfabe death? He reappears in Books 3 and 5. Do not build either
path as a playable "win" until that is answered. B4 War Games (50-person) and
B1-M3 (Triple Threat) are sim-first until live multi-man lands; their chapter
files are written with the same path structure and proven in sim first.

### 3h. Build order
1. TXT grep / inventory (preface → Book 1 → … → last book) — fills the count
   in §2 with file + line per match. This is what turns "≥34" into the true total.
2. `StoryMaster` + `StoryModeConfig` + per-character path schema (§3b) — one
   schema, used by every chapter.
3. Book 1 chapters first, one chapter, one proof, one PR — pick-a-character
   select screen, winner path, loser path, RTR intro + post-match cutscenes.
4. Books 2–6 in order; Book 7 only if it exists. Gauntlet (Labyrinth) after
   Book 1 proves.
5. New Story Mode data in BOTH deploy lists or it 404s on phone/APK.
   Branch → PR, CHECKPOINT first.

### 3i. Owner questions this design raises (flag, do not assume)
1. Loser-path canon handling: rejoin canon after the What-If cutscene (the
   design above, WWE's Change History way) — or a full alternate-timeline
   branch? (Recommend: rejoin canon; a branch rewrites five books.)
2. Zero Point's death (B2-M2) — real / worked / kayfabe? (Already flagged.)
3. Life in Limbo + Tag Match of Isolation rules — objectives cannot be written
   without them. (Already flagged.)
4. 4-vs-7 gatekeepers — which Masterpiece guards which layer? (Already flagged.)
5. Should the loser path also be playable in tag/multi-man chapters for the
   partner (swap mid-match), or is the partner always AI?

## Sources
- Book counts: `bannon-story-mode.md` §2–§3; `bannon-ottr-promotions-arenas.md`.
- 2K26 Showcase (21): Operation Sports, GameRant, Beebom, games.gg (Nov 2026
  guides); files in hand: 89 files / 56 distinct, PNK000 step 10.
- 2K22 (12): Dexerto, RealSport101, SmackDown Hotel. 2K23 (14 + 3 bonus):
  Xbox Wire, Twinfinite, Sirus Gaming. 2K24 (21): Charlie Intel, Cageside
  Seats, 2K press release. 2K25 (17): GameSpot, Slam Wrestling, VGC
  (15 revealed pre-launch; 16 named in the final list + 1 bonus).
