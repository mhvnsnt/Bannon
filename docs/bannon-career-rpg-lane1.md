# Bannon — Career Mode RPG design + working draft bricks (Lane 1)

Date: 2026-11-22 (owner order). Status: **DRAFT — workspace only. Not merged,
not appended, not live, no PR, no deploy.** Namespace: `BANNON_CAREER_RPG`,
version `0.1.0-draft-lane1`.

Sources read first: `bannon-career-gm-universe-100.md` (§1 inventory + §3
career modification plan) and `bannon-story-mode-all-matches.md` (reconciled
match pool). Base counts used, per task: **223 fought matches, 104 playable**.
This lane builds on `BANNON_CAREER_MODE` (`bannon-career-mode.js`, prior lane:
pick-any-character creation + basic weekly tick, 26 tests) and adds the RPG
layer on top of it. It does not rebuild Story Mode.

## 0. Base-count note (flagged, not resolved)

- Task base: 223 fought / 104 playable.
- `bannon-story-mode-all-matches.md` counts **~107 class-A** (playable-now-live),
  ~91 class-B, ~29 class-C, total ~223 (Book 5 ~73, ±few on retell duplicates).
- **104 vs ~107 gap is flagged, not resolved here.** The brick exposes both:
  `matchPool()` returns fought 223, playable 104 (task base) and
  `matchPoolPlayableFileCount: 107` with the gap noted. Do not quote either
  number as settled until the count is reconciled.

## 1. Files

| File | What it is |
|---|---|
| `~/workspace/bannon-career-rpg-lane1.js` (43,601 B, 547 lines) | The RPG brick, `window.BANNON_CAREER_RPG` (Node `require` + browser global). `node --check` clean. |
| `~/workspace/bannon-career-rpg-lane1.test.cjs` (16,805 B) | Proof tests, headless Node. Run: `node bannon-career-rpg-lane1.test.cjs` |
| `~/workspace/bannon-career-rpg-lane1.md` (this file) | Design + test results + blockers. |

Data embedded in the brick (copied verbatim from `bannon-career-mode.js`
DATA, which came from `bannon-universe-gm-rosters-shows/BANNON_SHOWS_WIRING.json`):
86 book-named people, 9 weekly shows, 21 book events, 12 named titles,
13 Performance Center drill names, 5 named UNI_Actions.

## 2. Design

### 2.1 Pick-any-character (MDickie style)

- `createCareer(name | {name, custom:true})` accepts **any of the 86
  book-named people** or an explicit custom character. No WWE roster names
  are in hand, so no WWE name is accepted.
- `setAttributes(career, {strength, speed, stamina, charisma, technique})` —
  each **1–99**; 0, 100, and unknown attributes refuse.
- `chooseDivision(career, 'face' | 'heel')` — the 2 MyRISE division-based
  storylines, mapped Face Run / Heel Run per the modification plan §3.3 Act 1.
- `roleOf(name)` returns a book-grounded role only where the record pins it:
  Bannon (Marquis) = protagonist, Atlas Vance = rival, Maime =
  manager/non-wrestler (Show Runner, SUNDAY NIGHT CORE UNLOCKED), Finxsse =
  multi-roster (AWE → NWC → Core/Resistance across eras). Everyone else is
  `unclassified` — roles are **not inferred**.

### 2.2 RPG systems and their numbers

All numbers below are **Bannon-defined** (labelled as such in code). **No 2K26
XP, money, injury, perk, or chapter values are in hand** — none of these
numbers claim to be 2K26 values.

| System | Design | Numbers (Bannon-defined) |
|---|---|---|
| XP / levels | Level N needs 100·N·(N−1)/2 total XP (same ladder as the prior career brick, so the two bricks agree). | Win +25 XP, loss +10, training focus +10, promo +15, pivotal choice +10, rivalry-match win bonus +10. |
| Skills | Skills = the 5 attributes. 1 skill point per level-up; `spendSkillPoint` adds +1 to a set attribute, cap 99, refuses with 0 points or an unset attribute. | 1 point / level. |
| Perks | 2K26 perk values refuse (`getPerk` → MISSING, SuperstarPerkLibrary unextracted). Caller-supplied perks record via `unlockCallerPerk`, labelled `caller-supplied — NOT a 2K26 perk value`. | No 2K26 perk values in hand (0 wired). |
| Relationships / rivalries | Scale −100…+100, starts 0. `applyUniAction` accepts **only the 5 named UNI_Actions** (Disrespect, Ambush, Attack, Brawl, Reversal); the other 162 refuse as MISSING. `startRivalry` / `recordRivalryMatch` track W/L per active rivalry. | Disrespect −10, Ambush −20, Attack −15, Brawl −10, Reversal +5; rivalry win −5 (heat), rivalry loss +5 (respect). |
| Choices + branching | Pivotal forks P1, P2, P3, P4, P6 from the modification plan §3.4 (book source per fork). Each choice is once per career, sets division (where the fork implies one), branch, and an Atlas relationship delta where the book says so. **P5 is CUT, not built** — the plan says a choice is only built where the book shows a decision being made, and the TXT grep has not confirmed one at THE CRASH. | Pivotal choice +10 XP. |
| Winner vs loser path | `recordBookMatch` sets `arc = 'winner-path'` on a win, `'loser-path'` on a loss. `getObjectives` returns branch + arc objectives: winner-path = defend + pick a PPV rival; loser-path = COMEBACK (win 2 in a row for a rematch + cut a promo). Face vs heel is the division + P1/P2 branch (heel-architect / face-rebuild / heel-champion-hollow / face-ally-atlas). | Objectives are Bannon-defined templates on book beats, not 2K26 chapter objectives. |
| Weekly calendar | `getCalendar(era)` — era snapshot required. Conservative mapping, only shows whose wiring era field verifies them: Bk4 = UNLOCKED (Wed, GM Cody) + CIPHER (Fri); Bk5 Act I = MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, FRIDAY NIGHT JPCW, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE UNLOCKED; Bk5 post-Crash = MONDAY NIGHT IRON + WEDNESDAY NIGHT VOGUE. Bk3 and Bk5 Pt 2 have **no verified weekly** and refuse. The two Mondays / two Wednesdays are era-different lineups, not the same week. | 9 weeklies; 21 book events (PPVs) listed, all **undated** — no PPV date is in hand, `date: null`. |
| Training / Performance Center | Generic training focus works (`train`, +10 XP). The 13 drills are listed with names only: OUNCE_SJC_Tutorial, PC_BigSlams, PC_Final, PC_FreePlay, PC_Grabs, PC_HighFlying, PC_IQuit, PC_Running, PC_SpecialTechs, PC_Strikes, PC_TechWrestling, PC_ThirdPerson, PC_Weapons. `getDrill` / `runDrill` / a tick with a drill all refuse MISSING — **contents missing for all 13**. | Training +10 XP; drill XP 0 (drills do not run). |
| Injuries | No 2K26 injury values in hand (`getInjuryRisk` → MISSING). Injuries are caller-reported (`reportInjury {type, weeksOut 1–52}`). While `injuredWeeks > 0`, any tick with matches refuses BLOCKED; match-free ticks decrement the counter by 1/week until cleared. | Deterministic countdown, no invented injury chance. |
| Money / fame | Money starts `null`. `getBudget` → MISSING (no budget/currency values in any source in hand). `setMoney` accepts **only** source `"owner-set"`; any other source refuses. `spendMoney` / `earnMoney` refuse MISSING until money exists; overspend refuses. Fame starts 0, cap 100. | Fame: win +5, loss +2, promo +3. |
| Unlocks | Level-gated, Bannon-defined: L2 Training Ground — advanced focus; L3 title-shot eligibility (**no title assigned** — needs an era snapshot + named holder); L4 rivalry main-event slot; L5 Act 2 access slot (chapter contents MISSING, slot only). Beyond L5, generic `Career unlock slot L{n} (contents TBD)`. | 1 unlock per level from L2. |
| 2K26 values (all refuse) | `getMyRiseChapter` (2,451 files, contents in unextracted `.jsfb`), `getSubtitle` (Subtitle_Career.jsfb 19 KB missing), `playRTR2K26` (CutsceneAssembly 12,728 files refs only + GhostWriter 22 files missing), `getPerk`, `getInjuryRisk`, `getBudget`, `getRoster` (0 of 18 brands fully named). | All return `{ok:false, status:'MISSING'|'BLOCKED'}`. |

### 2.3 GM rule (carried from the record)

Only **1 of 9** weeklies has a named GM: Cody "Corduroy Kid" Callahan
(UNLOCKED). A weekly tick or `assignToShow` on any other show refuses
BLOCKED unless the caller supplies `ownerAppointedGM` — recorded as
`caller-supplied owner appointment — NOT book-confirmed`, never presented
as a book fact. Manager ≠ GM (7 Show Runners / Managers are a different
job in the books' own words).

### 2.4 What this brick does NOT do

- Does not change story/canon. Acts are a Bannon chapter skeleton; no
  function claims to be a decoded 2K26 chapter.
- Does not rebuild Story Mode (Showcase renamed, 223/104 match pool is
  reused as data only), God Within, GM Mode, or Universe Mode.
- Does not assign a roster, a GM, a budget, a drill content, a PPV date,
  a perk value, or a chapter content. Every one of those refuses.
- Live play is 1v1 only (same constraint as Story Mode); multi-man career
  matches are sim-first until the live multi-man engine lands. This brick
  records match outcomes; it does not play a fight.

## 3. Test results — proven with numbers

Run: `node bannon-career-rpg-lane1.test.cjs` → **15 passed, 0 failed**,
exit 0. `node --check` clean on brick and test. Browser-global smoke:
`window.BANNON_CAREER_RPG` loads, version `0.1.0-draft-lane1`, 86 people.

### 3.1 Five careers, 4 weekly ticks each

| Career | Role | Weeks | XP | Level | Record | Fame | Notes |
|---|---|---|---|---|---|---|---|
| Bannon (Marquis) | protagonist | 4 on UNLOCKED / Bk4 | **105** (35+25+35+10) | **2** (5 XP into L2) | **3–1** | **17** | 1 skill point earned; spent strength 70→71; 2nd spend refuses; 1 unlock (L2 Training Ground — advanced focus) |
| Atlas Vance | rival | 4 on UNLOCKED / Bk4 | **95** | **1** (needs 100 for L2) | **3–1** | **17** | 0 skill points; spend refuses |
| Maime | manager / non-wrestler | 4 promo-only, UNLOCKED / Bk4 | **60** (4×15) | **1** | **0–0** | **12** | 4 promos played; no matches — the manager path progresses on promos |
| Finxsse | multi-roster | 4 (Bk4 UNLOCKED → Bk5 Act I NWC) | **95** | **1** | **3–1** | **17** | 2 era assignments; NWC GM is caller-supplied owner appointment (The Vandal), labelled not book-confirmed |
| Test Rookie (custom) | custom character | 4 on UNLOCKED / Bk4 | **65** (10+10+20+25) | **1** | **1–2** | **9** | Custom via `{name, custom:true}` |

Rates check: win +25, loss +10, training +10, promo +15 — every total above
is the exact sum of its weeks (e.g. Bannon 35 = 10 training + 25 win).

### 3.2 Choice fork changes the path (P2, two fresh Bannon careers)

| | Low blow (retain) | Lose clean |
|---|---|---|
| Branch | `heel-champion-hollow` | `face-ally-atlas` |
| Division | heel | face |
| Atlas relationship | **−15** | **+25** |
| Book match vs Atlas | won → arc **`winner-path`**, XP 35 | lost → arc **`loser-path`**, XP 20 |
| Objectives | "Defend the title without defending it — avoid a sanctioned defence (Bk2 L9)" + defend/pick-a-rival | "COMEBACK: win 2 matches in a row to earn a rematch" + cut a promo |

P2 cannot be chosen twice in one career (refuses). P5 (`chase-keys` /
`walk-away`) refuses BLOCKED — cut, not invented.

### 3.3 Rivalry, injury, money — proven

- **Rivalry:** Atlas starts a rivalry with Bannon via `Brawl` → relationship
  **−10**; rivalry win → wins 1, relationship **−15**. `Cheap Shot` refuses
  MISSING (162 of 167 UNI_Action names not in hand); duplicate active
  rivalry refuses; unknown person refuses.
- **Injury:** Test Rookie reports a torn bicep, 2 weeks out → match tick
  refuses BLOCKED; 2 match-free weeks tick the counter 2 → 1 → 0, status
  returns to `active`; a match then plays. `getInjuryRisk` → MISSING.
- **Money:** spend before any money → MISSING; `setMoney(5000, '2K26')`
  refuses (no 2K26 currency values in hand); `setMoney(5000, 'owner-set')`
  works → spend 1000 → **4000** → earn 500 → **4500**; overspend refuses;
  a weekly tick with a cost and no money refuses MISSING.

### 3.4 Refusal cases proven (all return ok:false, never invented)

Unknown person (`John Cena`, `Nobody McFake`, empty name); missing GM
(FRIDAY NIGHT JPCW tick without `ownerAppointedGM` → BLOCKED, `getGM` →
MISSING; UNLOCKED GM is Cody, book-confirmed); missing roster (`getRoster`
→ BLOCKED, 0 of 18 brands fully named); no verified weekly for Bk3
(`getCalendar('Bk3')` → BLOCKED) and no era at all; drill contents
(`getDrill`/`runDrill`/tick-with-drill → MISSING, all 13); MyRISE chapter,
career subtitle, 2K26 RTR, 2K26 perk, injury risk, budget (all MISSING);
attribute 0 / 100 and unknown attribute; division `tweener`; 21 book
events listed with `date: null`.

## 4. What plays / what is blocked

**Plays now (workspace draft, headless-tested):** pick-any-character creation
(86 + custom) with 1–99 attributes and face/heel division; XP/level/skill-point
progression over weekly ticks on the 9-show calendar; generic training;
caller-supplied promos; relationships/rivalries on the 5 named UNI_Actions;
pivotal forks P1/P2/P3/P4/P6 with winner-path vs loser-path branching and
branch objectives; injury countdown; owner-set money ledger; fame;
level-gated unlock slots; era-pinned multi-roster assignment.

**Blocked — exact blocker in plain words:**

1. **Rosters (0 of 18 brands fully named).** No career can be assigned a
   fixed roster, because the books move 13 people between shows across eras
   and no era snapshot has been picked. Blocker: owner picks an era snapshot
   (Bk3 / Bk4 / Bk5 Act I / Bk5 post-Crash / Bk5 Pt 2).
2. **GMs for 8 of 9 weeklies.** Only UNLOCKED has a named GM (Cody
   Callahan). Blocker: owner appoints GMs for the other 8 shows (or the
   caller supplies an explicit owner appointment per booking, as tested).
3. **MyRISE chapter contents.** 2,451 files inventoried, chapter words
   inside unextracted `.jsfb`. Blocker: VM extraction + decode of the
   MyRISE chapter files (disk-gated), then mapping onto the BANNON_CAREER
   acts. Until then, no career chapter plays as a 2K26 chapter.
4. **Performance Center drill contents (all 13).** List only. Blocker: VM
   extraction of the 13 drill files.
5. **Budget / currency.** No values exist in any source in hand. Blocker:
   decode of the MyGM/career currency tables, or an owner-set number.
6. **Perk values, UNI_Action names (162/167), subtitles (Career 19 KB,
   Promo 329 KB), RTR/CutsceneAssembly contents, GhostWriter (22 files),
   MyStats DB (139 KB).** All MISSING, all need the VM/.jsfb extraction
   listed in `bannon-career-gm-universe-100.md` §1.10.
7. **PPV dates.** 21 book events listed, 0 dates in hand. Blocker: dates
   are not in the books as extracted; do not assign one without a source.
8. **104 vs ~107 playable-count gap.** Blocker: reconcile the task base
   (104) against `bannon-story-mode-all-matches.md` (~107 class-A).

**Owner decisions owed (from the modification plan §3.12, relevant here —
not decided in this lane):** D1 created-wrestler vs pick-any-character
(this lane keeps both, per the owner order); D3 Book 7 / NG+ boundary
(Career NG+ vs God Within handoff); D4 what the 2 division storylines are
(this lane uses Face Run / Heel Run per the plan's mapping, flagged as the
plan's mapping); D5 M/F pivotal-choice override (no women's division named
in the books); D8 Bannon-as-owner beats (Career vs GM boundary at the JPCW
handover); D14 career calendar (9 verified weeklies exist only for
Books 4–5; Acts 1–3 predate them).

## 5. How to re-run

```
cd ~/workspace
node --check bannon-career-rpg-lane1.js
node --check bannon-career-rpg-lane1.test.cjs
node bannon-career-rpg-lane1.test.cjs   # expect: ALL 15 TESTS PASSED, exit 0
```
