# Bannon Hair + Beard Growth + Hair vs Hair Bricks

Owner order 2026-11-22. **Workspace only — do NOT push/merge.** Draft bricks, headless-tested.

Files in this directory:
- `bannon-hair-growth.js` — the brick (CommonJS, also exposes `BANNON_HAIR_GROWTH` globally). Namespace `BANNON_HAIR_GROWTH`.
- `bannon-hair-growth.test.cjs` — proof tests. Run: `node bannon-hair-growth.test.cjs`
- `bannon-hair-physics.js` — strand-motion brick (CommonJS, `BANNON_HAIR_PHYSICS`): lag-follow driver + wind + impact, beard-card sway, skeleton_ref_26 / AnimIT mapping. Run: `node bannon-hair-physics.test.cjs`
- `bannon-hair-physics-mapping.json` — exact skeleton_ref_26 additions for every Elias + Enzo hair joint (FNV-1a 64 hashes, parents, rest pose).
- `bannon-hair-growth-bricks.md` — this record.

## Labelling contract

Nothing here is presented as a 2K26 fact. No 2K26 hair-growth rate, barber
style, barber price, attire-slot count, or Hair vs Hair rule value was found
in the files in hand on 2026-11-22, and **no hair research-lane findings were
visible in the workspace** — the growth curve below is therefore the
RDR2 decelerating curve from the documented-only RDR2 numbers
(days per stage 2, 2, 4, 8, 12, 20, 20), mapped onto Bannon's 6-stage
ladders and labelled as such in code (`GROWTH.source`,
`BARBER_SOURCE`, `HAIR_VS_HAIR_RULES.source`) and in `missing()`.
Anything unknown or impossible returns `{ok:false, status:'MISSING'|'BLOCKED'|'INVALID',
reason:...}` — values are never invented. There is NO GTA 6 growth
table anywhere here — Rockstar confirmed growth was considered and cut.

## 1. Hair / beard growth over time — RDR2 decelerating curve

**2026-11-22 wiring lane: the old linear 1.0 / 1.2 mm/day rate is GONE —
it was wrong.** Growth now decelerates the RDR2 way. RDR2 in-game days
per stage, stages 1→7: **2, 2, 4, 8, 12, 20, 20** (cumulative to stage 7:
68 days). Time is **banked** by `advanceDays` and spent **one stage-step
per screen fade** by `applyFade` (sleep, match-end, show-end,
fast-travel, cutscene, respawn, chapter-change) — hair never pops longer
mid-match. `advanceDays` alone changes NO stage.

Hair stages (6): bald 0 mm → buzz 3 → short 15 → medium 60 → long 150 →
very-long 300 (cap 300 mm).
Beard stages (6): clean-shaven 0 → stubble 1 → short-beard 10 →
medium-beard 30 → long-beard 80 → very-long-beard 150 (cap 150 mm).

Proven regrowth from shaved/bald (RDR2 cumulative days):
- Hair: buzz **2 days**, short **4 days**, medium **8 days**, long **16 days**, very-long **28 days** (5 fades).
- Beard: stubble **2 days**, short-beard **4 days**, medium-beard **8 days**, long-beard **16 days**, very-long-beard **STALLED** — natural growth stops at long-beard (RDR2 stage 6–7 stall); Hair Tonic unlocks it: 1 dose ×2 → 10 days, 2 doses ×4 → 5 days, 3 doses ×8 → 3 days for the stalled step. Tonic is consumed when the next stage transition completes.
- Pomade (RDR2): barber-applied 5 in-game days, self-applied 2 days.
- Beard zones (RDR2, §2c): mustache / chin / sideburns trim separately (`trimBeardZone`); a trimmed zone stays behind and regrows on later fades. Overall beard length is the longest zone.
- Witcher freeze rule (§2c): picking a NAMED style locks that track (hair: ponytail, mohawk, topknot; beard: soul-patch, moustache-only, goatee, mutton-chops, full-beard, long-beard, very-long-beard). Length cuts do not freeze. `letItGrow` or a clean shave restarts growth.
- Bald-start rules (§2d, OTTR books audit of 86 book-named characters): **0 never-grows with book evidence** (scalp and beard); 70 scalp + 80 beard UNKNOWNs are owner calls. `classifyBaldStart(name)`, `setBaldStartRule`, `baldStartCounts`. A never-grows track banks no days and never steps on a fade.

API: `createCharacterHair`, `describeHair`, `stageForHair` / `stageForBeard`,
`advanceDays(character, days)` (integer days 0–3650 per call, refuses
negative/fractional/over-cap — **banks days only, changes no stage**),
`applyFade(character, fadeKind)` (one stage-step per fade per track),
`applyTonic(character, doses)` (1–3 doses → ×2/×4/×8, spent on the next
step), `applyPomade(character, 'barber'|'self')`, `daysNeededForNext`,
`daysToStage(character, 'hair'|'beard', stageId)`,
`regrowthTable(fromHairMm, fromBeardMm)`. Defaults for a new
character: hair 15 mm short-crop, beard 0 mm clean-shaven, natural colour
brown, banks at 0, no tonic, no pomade. `advanceDays` is pure time — whether
it sticks is the mode session's job (§5), not this function's.

## 2. Barber / haircut system

**All lists are Bannon-original** — no real source in hand supports any of
them as 2K26 values. No prices: no barber/currency values are in hand, so
barber functions carry no price.

- Hair styles (10): bald, buzz, crew, short-crop, medium, long, very-long, ponytail, mohawk, topknot.
- Beard styles (10): clean-shaven, stubble, soul-patch, moustache-only, goatee, short-beard, mutton-chops, full-beard, long-beard, very-long-beard.
- Dye colours (11): natural, black, brown, blonde, red, grey, white, blue, purple, green, pink. `dyeHair` / `dyeBeard` dye; `removeDye` returns both to the character's natural colour.
- Shave: `shaveBeard` (beard → 0, clean-shaven), `shaveHead` (hair → 0, bald).

Length gates are enforced, never faked: a style can only be cut **down**
to — cutting to a style the hair is too short for refuses with the
millimetres and days still needed (e.g. long needs 150 mm). `barberVisit`
is validate-first: if any requested op is impossible, **nothing** is
applied (proven in tests — a failed long-cut visit also leaves the dye
unapplied). Every cut/trim/shave/dye writes a history event on the
character (`history[]`, with in-game day).

API: `listHairStyles`, `listBeardStyles`, `listDyeColors`, `cutHair`,
`trimBeard`, `shaveBeard`, `shaveHead`, `dyeHair`, `dyeBeard`, `removeDye`,
`barberVisit`.

## 3. Attire slots — 2K26 base VERIFIED, extended to almost infinite

- **2K26 base slot count: VERIFIED — 2 attire slots per superstar
  (in-ring + entrance look), 200 CAS slots total, 2,000 image slots**
  (research lane). `baseSlotCount2K26` is 2, not null. The 200 CAS slots
  are a separate number (total created-superstar slots), recorded
  alongside and never conflated with the 2.
- Extension: slots are a dynamic list, origin `'bannon-extension'`, with a
  **Bannon-defined practical cap of 10,000 slots per character**
  ("almost infinite" — the cap exists only to bound memory, labelled as
  such). Kinds: ring, entrance, street, casual, championship, special.
- `setBaseSlotCount(n)` is the re-base hook: once the real 2K26 count is
  verified from the files, it re-labels the first n slots as origin
  `'2k26-base'` and leaves the rest as extension. It refuses n larger than
  the slots that exist.
- A slot may pin a hair style, beard style and dye (the look for that
  attire). **Length is NOT stored per slot** — length is the character's
  live growth state. `resolveAttireLook` therefore locks a pinned style
  the hair has not regrown to yet (returns `hairLocked`/`beardLocked`
  with mm needed and days to grow) and falls back to the live look,
  instead of faking the style. Proven: a bald character's pinned long-hair
  attire is locked (16 banked days to grow) and unlocks after 16 banked
  days + 4 fades.
- API: `getAttireBase`, `createAttireWardrobe`, `addAttireSlot`,
  `renameAttireSlot`, `duplicateAttireSlot`, `deleteAttireSlot`,
  `setActiveAttireSlot`, `getActiveAttireSlot`, `listAttireSlots`,
  `setBaseSlotCount`, `resolveAttireLook`. Deleting the active slot falls
  back to the first slot.

## 4. Hair vs Hair match

**Bannon-defined default rules** — no 2K26 Hair vs Hair rule values are in
hand. Win by **pinfall or submission**; count-out on, disqualification on.
Stipulation: **loser shaved bald — scalp to 0 mm, style bald. The beard is
untouched** (a Hair vs Hair cut is a scalp cut; cutting the beard too
would be a different stipulation).

- `createHairVsHairMatch({participantA, participantB, event?, show?, mode?})` — refuses the same wrestler on both sides.
- `resolveHairVsHair(match, winnerId, loserId, charactersById)` — refuses
  a non-participant winner/loser, winner == loser, missing wrestler
  states, and double resolution (a match resolves once). Applies the cut
  to the loser only, writes `hair-vs-hair-loss` / `hair-vs-hair-win`
  history to both wrestlers, and returns the regrowth table from bald
  (buzz 2d, short 4d, medium 8d, long 16d, very-long 28d). If the loser is already
  bald, the cut is ceremonial (`cutApplied: false`, no length lost).
- `checkHairVsHairBooking(a, b)` — the lucha rule: refuses to BOOK the
  match when either man has < 3 mm of hair (nothing worth losing).
- `shavingCeremony(match, winnerId, loserId, charactersById)` — the
  in-ring payoff after the match resolves: stool centre-ring, winner
  cuts the first lock, barber finishes, loser shows the bald head,
  regrowth clock starts. 5 steps, ~3 minutes (Bannon-defined), once only.
  `shavingCeremonyInMode` runs it through the mode gate.
- The loser then regrows on the RDR2 curve — proven: a loser cut from
  150 mm regrows to 60 mm (medium) in 8 banked days + 3 fades.
- `listHairVsHairRules`, `listHairVsHairHistory(character)`.

## 5. Mode rules — persistence (owner order 2026-11-22)

| Mode | Growth + cuts |
|---|---|
| Story | **PERSIST** — written to the durable save immediately; a cut changes the character going forward |
| Career | **PERSIST** — same |
| Universe | **PERSIST** — same |
| Exhibition | **DOES NOT STICK** — session overlay only; discarded by `endSession`; the durable save is never touched |

Implementation: `createModeSession(mode)` (refuses unknown modes, e.g.
`myrise`, `online`), `registerCharacter(session, character)`,
`getHair(session, id)` (overlay shadows the save in Exhibition),
`applyHairChange(session, id, changeFn, label)` (brick functions plug in
directly, e.g. `(c) => R.cutHair(c, 'buzz')`), `advanceTime(session, id,
days)` (banks days), `applyFadeInMode(session, id, fadeKind)` (one
stage-step through the mode gate),
`resolveHairVsHairInMode(session, match, winnerId, loserId)`,
`shavingCeremonyInMode(session, match, winnerId, loserId)`,
`endSession(session)`, `sessionSummary(session)`, `isPersistentMode` /
`isSessionOnlyMode` / `listModes`.

Proven in tests:
- Story: bank 8 days then one fade (60 → 150 mm), then a buzz cut (→ 3 mm),
  both still there after `endSession` — `endSession` discards nothing.
- Exhibition: the same bank + fade + buzz cut show during the session, then
  `endSession` discards 1 character and the hair is back to 60 mm medium.
- Hair vs Hair in Exhibition: loser is bald during the session, hair
  (150 mm, long) restored after the session ends. In Story: loser is
  still bald after the session ends (ceremony persisted too), and must
  regrow (60 mm medium after 8 banked days + 3 fades).
- Career and Universe persist exactly like Story (shave persists, 0
  overlay characters).

## Test results

`node --check` clean on all brick + test files. `node bannon-hair-growth.test.cjs`:
**ALL 30 TESTS PASSED** — defaults/stages/RDR2 tables, create refusals,
RDR2 bank+fade curve, one-step-per-fade rule, beard stall + tonic,
caps, days-to-stage/regrowth, pomade, Witcher freeze, beard zones,
bald-start audit, barber cuts/shaves/dye, validate-first barber visits,
attire base-VERIFIED + extension + re-base + look-locking, Hair vs Hair
cut + refusals + already-bald + ceremony, mode list, Story persistence,
Exhibition revert, HvH persistence split + ceremony persistence,
Career/Universe persistence, session guards, beard-geometry inventory,
beard growth visuals, missing-map labels.
(Correction 2026-11-23, unblock lane: this record previously said 28 — the
file has 30 `t()` tests; the beard-variants lane added 2 (per-stage beard
variants + bald-start/never-grows engine). The freeze call for
`trimBeard('goatee')` was verified present and working, not lost — see §1
note in the unblock record.)
`node bannon-hair-physics.test.cjs`: **ALL 9 TESTS PASSED** — FNV-1a
hashes, strand stats (Elias/Enzo), chain building, lag/settle, wind,
impact, length scaling, phone tier, beard-card sway, skeleton_ref
mapping. `node test-hair-driver.mjs` (bannon-models-perfected):
**ALL CHECKS PASS** on the real Coup De Grace 2 clip.

Proven numbers (from the test runs): RDR2 days per stage 2,2,4,8,12,20,20;
hair buzz 2d, short 4d, medium 8d, long 16d, very-long 28d; beard stubble
2d, short 4d, medium 8d, long 16d, very-long STALLED (tonic ×2: 10d, ×4:
5d, ×8: 3d); one stage-step per fade; caps hair 300 mm / beard 150 mm;
10 hair styles, 10 beard styles, 11 dye colours; 2K26 attire base
VERIFIED 2 slots/superstar, 200 CAS slots, 2000 image slots, extension
cap 10,000; HvH loser 150 mm → 0 bald, beard untouched at 30 mm, regrow
medium 8d + 3 fades, ceremony 5 steps ~3 min; Story/Career/Universe
persist, Exhibition reverts on `endSession`. Physics: Elias 134 joints /
19 strands / longest Hair_b14 9 nodes; Enzo 287 / 158 / longest
Hair_b157 5 nodes; Finn + Cass 0 hair joints; 0 hair joints in
skeleton_ref_26; phone budget 150 joints.

## Still blocked / not in hand

From `missing()` in the brick — all refusals, nothing invented:
- **Hair research-lane findings**: the RDR2 numbers are documented-only
  (no RDR2 files in hand); the mapping onto Bannon's 6-stage ladders is
  Bannon-defined.
- **2K26 growth rate**: MISSING — game rate is the RDR2 curve, Bannon-defined mapping.
- **2K26 barber styles / prices**: PARTIAL (categories verified from SDB
  strings, counts not in hand) / MISSING (no prices at all).
- **Hair dye as a 2K26 feature**: VERIFIED AS A FEATURE (HAIR DYE, TWO
  TONE HAIR COLOR, FACIAL HAIR COLOR strings in hand); dye colour values
  here are Bannon-original.
- **2K26 attire-slot count**: VERIFIED — 2 per superstar, 200 CAS slots, 2,000 image slots.
- **2K26 Hair vs Hair rules**: PARTIAL — rules here are Bannon-defined
  defaults + lucha booking check; "Mask vs. Hair Match" IS an SDB string.
- **Hair/beard meshes**: CORRECTED — beard EXISTS (painted in
  head_color.dds on all 4 fighters + M_Combinations strand cards, Enzo
  textured). No M_Beard mesh, no beard joint, no per-stage beard variants
  in hand — variants must be authored (see `beardGrowthVisual`).
  Strand motion is wired headless in `bannon-hair-physics.js`; rendering
  it in-engine (Unreal Groom / phone PWA check) is a separate step.
- **Owner calls still open**: whether the RDR2 curve feels right in play
  (vs real-world ~0.35 mm/day or a slower game rate); whether dye stays
  Bannon-original or is cut; the 70 scalp + 80 beard UNKNOWN bald-start
  classifications in the books.
