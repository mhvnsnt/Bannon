# Bannon — Fill gaps: intergender + blood + Create-A-Story

- Date: 2026-11-22
- Owner: "intergender matches and everybody being able to bleed are already back in 2K25/2K26 so that's an easy one; Create-A-Story yeah pull that in."
- Source base: `~/workspace/bannon-comebacks-multiman-caveats.md` (§6, C01/C03/C11),
  `~/workspace/bannon-removed-features.md` (G20 blood, M20 Create-A-Story),
  `~/workspace/bannon-comebacks-multiman/` (BANNON_GAMEPLAY_SYSTEMS.html §G17,
  BANNON_MATCHTYPES_MODES.html §6, BANNON_COMMUNITY_FEATURES.json C01/C03/C11).
- **Honest status: RESEARCHED + DRAFT BRICKS WRITTEN. Nothing merged, nothing live.**
  Both bricks are pure-logic draft files in
  `~/workspace/bannon-fill-gaps/intergender-blood-story/`; they extend the
  existing `BANNON_MATCH_ENGINES.html`, `BANNON_GAMEPLAY_SYSTEMS.html` and
  `BANNON_MATCHTYPES_MODES.html` and have NOT been appended to
  `BANNON_v150.html`, NOT branched/PR'd, NOT merged. Live play today is
  still 1v1 only, ring kit + chop clip 4662. Do not present this as done
  in the game.

## 0. The owner premise, corrected once (read first)

The owner said intergender + everybody bleeding are "already back in
2K25/2K26 so that's an easy one." Half right, and the half that is wrong
is the whole job:

- **Intergender matches ARE back.** Returned in 2K25 after 16 years
  (absent since SvR 2009), and in 2K26 across MyGM, MyFACTION and
  Universe shows (up to 8 championships per show, intergender-supported).
  The return itself is the easy one — Bannon wires the 2K25/2K26 form
  and deletes the remaining gates (match-size gating, division gating).
- **Blood in intergender was NOT back.** In 2K25, women bleed for the
  first time — in women-vs-women matches only; **blood is turned OFF for
  intergender fights** (Fightful / Jinks interview). That gate is the
  thing Bannon removes. The prior lane already recorded this
  (gameplay-systems-lane.md §G17; community-wishlist-lane.md §C01:
  "blood OFF in intergender"), and the prior brick
  (`BANNON_GAMEPLAY_SYSTEMS.bloodEvent()`) enforces the 2K25 gate in
  code. This lane's blood brick **supersedes that gate** — it does not
  pretend 2K shipped it ungated.

## 1. Intergender — researched and wired (draft)

**History (verified):** absent since SvR 2009; returned in 2K25
(GamingBolt 2K25 guide; SmackDown Hotel 2K25; Shacknews 2K25 review);
in 2K26: MyGM (intergender matches, 5/6/8-way + multi-man tags),
MyFACTION (intergender lineups), Universe (shows support intergender
championships, 2 MITB briefcases per show). Bannon's match-types
inventory lists it as C14 — "a rule toggle, not a type, NOT STARTED"
before this lane.

**Bannon version (`BANNON_INTERGENDER_BLOOD.html` §1):**
- `checkMatchEligibility()` — gender is never read for eligibility.
  Any pairing, any match type. Refuses only on structure: fewer than 2
  participants, missing ids, duplicate ids. A missing gender field does
  not block anything (eligibility unaffected, flagged in the result).
- `checkTeamEligibility()` — mixed tags, mixed Rumbles, mixed stables:
  any team composition, no division gate.
- `checkTitleEligibility()` — a title with no caller-supplied
  `allowedGenders` list is **Bannon-open** (Bannon default, labelled).
  A caller-supplied list is honoured as that title's own rule (e.g. a
  women's title). 2K26's per-title division values are NOT in hand
  (undecoded tables) — this brick never claims a 2K26 title rule.
- `canLiftIntergender()` — parity must NOT bypass weight detection.
  Delegates to `BANNON_GAMEPLAY_SYSTEMS.canLift()` (Simulation rule +
  the sig/finisher bypass fix) and **REFUSES when that brick is not
  loaded**, rather than letting a mixed pairing lift anything. Tested:
  150 lb vs 500 lb refuses the lift; same-class lift allowed.
- `pairedMoveCoverageCheck()` — takes a caller-supplied clip index and
  reports paired-clip coverage for a pairing; refuses without an index.
  No clip names invented. Gap is open (see §6).

## 2. Blood — the K26_SETTINGS_SCHEMA consumer (draft)

**History (verified):** blood is an option (off by default) in 2K22,
men only; 2K25 is the first time women's matches feature blood
(women-vs-women only, not intergender), with bruising added ("if you're
pounding somebody, you'll start to see bruises on their face or body" —
Jinks interview via Fightful). Blood was never removed from the 2K
line — it was limited (PG-era, women excluded until 2K25).

**The wire (`BANNON_INTERGENDER_BLOOD.html` §2–§3):**
- The 2K26 Options schema row `blood` is **stored-only** in the repo
  (PR #170, `src/components/wwe2k/K2Options.tsx`): wired rows are
  difficulty, musicVolume, matchMusic, lowerThird/subtitles; stored-only
  rows are blood, cameraShake, hardcore, graphicsQuality. This brick is
  the **first real consumer** of the `blood` row.
- `resolveBloodSetting()` is the adapter. It accepts Bannon-defined
  values only — `'on' | 'off'` or boolean, plus a `{blood|value|enabled}`
  wrapper object — and **REFUSES anything else** (missing row, unknown
  string, unknown type). Reason: the stored row's actual enum / value
  type was never decoded in the workspace; no file in hand lists what
  the row stores. The VM landing agent maps the real stored enum
  through this adapter; the refusal names exactly what to map. No
  guessed enum is hard-coded anywhere in the brick.
- `createBannonBloodSettings()` — Bannon's own choice for a
  Bannon-original match: blood ON, ungated (labelled, not a 2K26 value).
- `createBloodState()` / `bloodEventParity()` — the parity blood
  system. **There is no gender field anywhere in this state on purpose**
  — the parity is structural, not a flag that can be forgotten. Busted-open
  state + bruising accumulator (Bannon default +0.2/event) + event log.
  The engine's `__spawnBlood` attribution stays the blood event source;
  First Blood wins delegate to
  `BANNON_MATCH_ENGINES.firstBloodCheck()` when loaded, else identical
  local logic. **This brick does NOT build a blood renderer.**
- Severity scale is Bannon-defined: `scrape | laceration | busted-open`.
  A scrape bruises but never busts open and never wins First Blood.
  First Blood threshold defaults to `'laceration'` (Bannon default —
  prior lane rule "a scrape doesn't count — a good laceration required";
  the threshold value itself is an **owner decision owed**, see §7).
- Supersession note: `BANNON_GAMEPLAY_SYSTEMS.bloodEvent()` (§G17)
  still enforces the 2K25 gate and stays as the 2K25-form record.
  Bannon matches MUST use `bloodEventParity()` instead.

## 3. Create-A-Story — structure only, on the 167 UNI_Action actions (draft)

**History (verified):** Story Designer last in WWE 2K14 (introduced
SvR 2010, removed 2K15): build storylines scene-by-scene on a show
calendar (cutscenes, dialogue, match stipulations, branching), play
them in Universe, share via Community Creations. #2 most-requested
2K26 feature (GameDaily). Sources: GameFAQs 2K14 walkthrough
(https://gamefaqs.gamespot.com/ps3/704519-wwe-2k14/faqs/68498?page=3);
KB Technologies 2K14 review; GameFAQs forum thread on Story Designer
vs Universe. **16 scene kinds, verified** from the walkthrough §5:
Animation, Attack, Branching, Commentary, Diva moments, Encounter,
Entrance, GM scenes, Interview, Mid-match, Post-match, Pre-match,
Promo, Prop scenes, Show intro, Union formation.

**What already existed:** `BANNON_MATCHTYPES_MODES.html` §6 already
has the scene graph — `STORY_SCENE_KINDS` (all 16), `createStory` /
`addScene` / `addMatch` / `storyBranch` / `validateStory`, 15-CAW share
cap. This lane does NOT redefine any of it. What it adds
(`BANNON_CREATE_A_STORY.html`), on top of that brick:
- §1 Action registry — `createActionRegistry(callerActions)` +
  `lookupAction()`. See the honest registry gap in §6: only the COUNT
  (167) is verified; only FIVE names are in hand. The registry is
  caller-supplied, reports `complete:false` until 167 names are
  supplied, and every scene binding to an unknown actionId REFUSES.
- §2 Validated scene→action binding — `createStoryWithActions()` /
  `addStoryScene()` / `addStoryMatch()` delegate story shape to the
  MODES brick and add only the registry check. No scene-kind→action
  mapping is invented (no source gives one); any scene kind may bind
  any registered action.
- §3 Calendar placement — `placeOnCalendar(story, nodeId, {showId,
  weekNo})`, structure only, no UI. Week must be an integer ≥ 1.
- §4 Full validation — `validateStoryFull()`: MODES `validateStory()`
  (15-CAW cap, match dead-ends) + registry check on every scene action
  + dead-end scene detection (a non-finale scene with no next/branch
  fails; mark the finale `isFinale`). Unplaced nodes are reported, not
  failed — placement is scheduling, not story validity.
- §5 Offline export/import — `exportStory()` / `importStory()` as a
  JSON file (`type: bannon-create-a-story`). Export enforces the
  15-CAW cap. This is the offline Community Creations equivalent;
  there is no live service (2K24 servers sunset 31 Mar 2026).
- §6 Story Mode bridge — `toStoryModeArc()`: the same build powers
  Bannon Story Mode tooling. Content comes from the OTTR books (owner
  direction), not from 2K13/2K14 files. Structure only — no scenes,
  dialogue, or cutscene content is authored here.

**Structure only — what it does NOT do:** no dialogue lines, no
cutscene renderer, no subtitles (missing), no calendar UI, no voice,
no staging against arena geometry. A scene's `text` field is
caller-supplied content, never invented here. No 2K14 Story Designer
files are in hand.

## 4. What was built (files in `~/workspace/bannon-fill-gaps/intergender-blood-story/`)

| File | What it is | Size / check |
|---|---|---|
| `BANNON_INTERGENDER_BLOOD.html` | Intergender eligibility (no gate) + K26 blood-row consumer + ungated blood state/events + First Blood hook + weight-delegated lifting + paired-coverage check | `node --check` clean, harness §5 |
| `BANNON_CREATE_A_STORY.html` | UNI_Action registry + validated scene→action binding + calendar placement + full validation + offline export/import + Story Mode bridge; extends BANNON_MATCHTYPES_MODES §6 | `node --check` clean, harness §5 |
| `harness.js` | Headless self-test loading MATCH_ENGINES → GAMEPLAY_SYSTEMS → MATCHTYPES_MODES → both new bricks in a vm sandbox | **53/53 PASS** |
| `CHECKPOINT.md` | VM landing checklist: branch `muse/fill-gaps-intergender` vs `muse/web-upgrade`, CHECKPOINT first, both deploy lists, append, phone_play | — |
| (this file) | `~/workspace/bannon-fill-gaps/intergender-blood-story.md` — lane record | — |

Load order (hard dependencies — every function refuses without them):
`BANNON_MATCH_ENGINES.html` → `BANNON_GAMEPLAY_SYSTEMS.html` →
`BANNON_MATCHTYPES_MODES.html` → `BANNON_INTERGENDER_BLOOD.html` +
`BANNON_CREATE_A_STORY.html`. The blood brick needs ENGINES only for
the First Blood delegation (falls back to identical local logic) but
needs GAMEPLAY_SYSTEMS for `canLiftIntergender()` (no fallback — a
missing weight resolver means no lift check, not a free lift). The
story brick needs MATCHTYPES_MODES for everything.

## 5. Verification (this workspace, 2026-11-22)

```bash
# node --check on the extracted <script> of each brick: clean, both.
# node harness.js → PASS 53 FAIL 0
```

Harness coverage (53 assertions): mixed-gender singles eligible;
missing gender still eligible; 1 participant / duplicate id refuse;
mixed tags eligible; title Bannon-open with no list, caller list
honoured; blood row resolve 'on'/'off'/boolean/`{blood}`; missing row
refuses; unknown value ('heavy') and unknown type (number) refuse;
Bannon default blood on + ungated; scrape bruises without busting
open; laceration busts open; First Blood win via ENGINES delegation;
scrape does NOT win First Blood; unknown severity refuses; blood-off
ignores events; cruiser-vs-super-heavy lift refused intergender;
same-class lift allowed; paired coverage refuses without a clip index
and reports the gap on an empty index; 16 scene kinds present;
registry refuses without a caller list; 5-name seed reports
`complete:false`; verified action lookup ok, invented action refuses;
167-name caller registry reports complete; story create/bind/match/
branch/calendar/export/import round-trip; Story Mode bridge; bad-JSON
and wrong-type imports refuse; dead-end non-finale scene fails
validation. No harness bug found this lane; no brick bug found by the
harness.

## 6. What is NOT done / gaps / blocked values (do not claim these)

**Missing values — refused, not invented:**
1. **K26 `blood` row stored enum/value type** — never decoded anywhere
   in the workspace. The adapter refuses unknown values by design.
   Fix: VM landing agent maps the real row (PR #170,
   `src/components/wwe2k/K2Options.tsx`) through `resolveBloodSetting()`.
2. **2K25/2K26 busted-open trigger** — what damage opens someone up is
   unpublished. Brick uses a caller-supplied severity per event
   (Bannon-defined scale) instead of deriving it from damage.
3. **2K25 bruise rate** — unpublished. Brick uses Bannon default +0.2
   per blood event (`BRUISE_AMOUNT_DEFAULT`, labelled).
4. **2K26 per-title division values** — inside undecoded tables. Title
   eligibility defaults to Bannon-open; caller lists override.
5. **162 of 167 UNI_Action names** — only the count (167) is verified
   and only 5 names are in hand (Disrespect, Ambush, Attack, Brawl,
   Reversal). `UniverseData.jsfb` (238,456 B, bf02) is **MISSING** from
   the repo, not just undecoded. Fix: Batch A1 decode, then feed the
   list to `createActionRegistry()`. Until then every story is
   action-poor by construction and the brick says so.
6. **Subtitle_Universe.jsfb (118 KB, bf01)** — missing; no story
   dialogue/subtitles exist to wire. No lines invented.
7. **MatchCreatorTables.jsfb (73,280 B, Tier 0, Batch A1)** — still
   undecoded; any 2K26 rule value living there stays refused.

**Blocked / not live:**
- Nothing merged, appended, or live. Draft SIM bricks only; needs the
  live `playMatch` tick hook (blood events fed from `__spawnBlood`
  attribution) + a cutscene/calendar presenter before any of it runs
  in a real match. No blood renderer exists.
- Clip gaps: intergender paired-move coverage (clip-name search in the
  2K26 banks, 4,829 clips — search paired clips for mixed-size
  pairings); story scene staging clips. Cheapest source is the bank
  manifests; no clip landed yet.
- No 2K14 Story Designer files in hand (`wwe2k14-recomp` is the
  closest local lead). Calendar UI, offline sharing path UI, and
  Story Mode authoring UI are not built.
- Clip-count discrepancy carried from the prior lane (task brief says
  99 clips landed, memory says 97 — 26 motions, 71.1 MB): reconcile
  on the VM before citing either in a PR.

## 7. Owner decisions owed (do not guess these)

1. **First Blood severity threshold** (carried from the prior lane §7
   item 5). Brick defaults to `'laceration'` (Bannon default: a scrape
   doesn't count). Owner to confirm, or change to `'scrape'` (any bleed
   wins) / `'busted-open'`.

## 8. Build order (recommended, after this lane)

1. Decode `UniverseData.jsfb` (Batch A1) — unlocks all 167 action
   names at once; feed them to `createActionRegistry()` (data update,
   not a rebuild) and re-run the harness.
2. VM landing agent maps the real K26 `blood` row through
   `resolveBloodSetting()`; re-run the harness with the real row.
3. Clip-name search in the 2K26 banks for intergender paired clips.
4. Land both bricks (CHECKPOINT.md in this folder) → append →
   phone_play census → live proof: mixed singles with blood on, mixed
   tag, First Blood intergender match (scrape must NOT win), 3-scene
   story played end-to-end.
5. Live `playMatch` tick hook for blood events + story presenter
   (cutscene/calendar UI) — the step that makes the drafts live.

## 9. Sources

- Lane sources: `bannon-comebacks-multiman-caveats.md` §6 (C01/C03/C11);
  `bannon-removed-features.md` (G20, M20); `bannon-comebacks-multiman/`
  gameplay-systems-lane.md §G17, matchtypes-modes-lane.md §2.8,
  community-wishlist-lane.md C01/C11, `BANNON_COMMUNITY_FEATURES.json`
  (C01 rank 1, C03 rank 4, C11 rank 3); `bannon-gap-2k26.md` §Options
  (K26_SETTINGS_SCHEMA stored-only rows); `bannon-2k26-show-universe-island.md`
  §2 (167 UNI_Action, UniverseData.jsfb missing); `bannon-removed-features-gameplay.md`
  §17 (blood), `bannon-removed-features-modes.md` §M20 (Create-A-Story).
- Intergender return: GamingBolt 2K25 guide
  (https://gamingbolt.com/wwe-2k25-everything-you-need-to-know);
  SmackDown Hotel 2K25; Shacknews 2K25 review.
- Women's blood first in 2K25 / blood off in intergender / bruising:
  Fightful, "WWE 2K25 Will Feature Blood In Women's Matches"; Jinks
  interview (bruising quote).
- Story Designer 16 scene kinds: GameFAQs 2K14 walkthrough §5
  (https://gamefaqs.gamespot.com/ps3/704519-wwe-2k14/faqs/68498?page=3);
  KB Technologies 2K14 review
  (https://kb-technologies.blogspot.com/2013/10/wwe-2k14-review.html);
  GameFAQs forum thread on Story Designer vs Universe
  (https://gamefaqs.gamespot.com/boards/704518-wwe-2k14/68893805).
- 2K26 MyGM/MyFACTION/Universe intergender: `bannon-2k26-show-universe-island.md`
  §2.3, `bannon-deep-study-all-systems.md` §MyGM, `bannon-creator-freedom.md` §MyGM.
