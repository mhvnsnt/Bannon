# Bannon — Removed Gameplay Systems: wiring lane report

- Date: 2026-11-22
- Lane: gameplay systems only (chain wrestling through injury depth)
- Owner: Marquis Whitacre. Repo: mhvnsnt/Bannon.
- Companion files: `~/workspace/bannon-removed-features.md` (master table),
  `~/workspace/bannon-removed-features-gameplay.md` (research lane, 18 features),
  `~/workspace/bannon-comebacks-multiman/BANNON_GAMEPLAY_SYSTEMS.html` (this lane's draft brick).
- STATUS: DRAFT. Nothing here is merged or live. The brick is pure-logic SIM
  shape, same convention as `BANNON_MATCH_ENGINES.html` — it needs the live
  `playMatch` tick hook + clip resolver before any of it runs in a real match.

## 0. Design rule for the whole lane

**Every system is wired as an option alongside the 2K26 default — never as a
replacement.** The 2K26 form is always the default in
`createGameplayOptions()`; the old form is opt-in. Where 2K26 is *better*
(chain wrestling returned, stamina returned in a new form, weapon physics
overhauled), Bannon wires the 2K26 form and adds only depth. Where 2K26
*dropped* something (reversal stocks, buff Abilities, limb-target input,
chase submission as default, timed pin as default, crawl-to-ropes function),
Bannon offers the old form as a selectable option. Where 2K never had it
(injury depth, body-damage HUD since SvR 2009), Bannon builds it and says so.

## 1. Per-system record

### G1. Chain wrestling / chain grappling — RETURNED 2K25 (also 2K26)
- Last game: **WWE 2K25 (2025)**. Last before removal: **2K19**. Removed 2K20–2K24.
- Exact rules (verified this lane): trigger by holding grapple — Circle (PS) /
  B (Xbox) — 1v1 only, never tag matches, never vs the Giant archetype; blue
  chain icon above the HUD at match start while the chain buff is up, fading
  as the match progresses; auto at match start if both grapple, manual
  afterwards while both are fresh; **max twice per match** (once via buff,
  once manual). Minigame: pie-slice choice — **Wrench** (inflict damage),
  **Switch** (gain control, new hold), **Attack / Drive** (ends the chain,
  attack or push to corner) — then rotate the left stick to find the hotspot
  (rumble, inner circle goes red and expands); first to fill wins the
  exchange; loser may break the chain. Difficulty bars on the HUD: fewer bars
  = harder to fill. 2K16 variant adds ties: clean break or cheap shot.
- Sources: Operation Sports Jinks interview ("trigger it by holding the
  grapple button… little circles similar to how it was last introduced in
  2K19 or 2K20… first person to find the sweet spot gets to the next stage…
  choosing a slice of the pie"); DualShockers 2K25 chain guide; RealSport101
  2K25 chain guide; Filibuster 2K25 guide (twice-per-match cap).
- Bannon design: `createChainGrapple()` enforces the 1v1 / Giant gates and
  the twice-per-match cap; `chainChoose()` / `chainStickTick()` /
  `chainBreak()` implement choice → hotspot → resolve. Hotspot angle is
  injected (random live, fixed in tests) so the brick is deterministic.
- Gaps: hotspot width, fill rates, and per-option difficulty bars are BANNON
  defaults in the brick — no 2K source publishes the numbers. Chain-hold
  clips needed from the 2K26 banks (search `Chain*`, `Lockup*`, `TieUp*`).

### G2. Working holds (rest holds) — last 2K20, part of strict stamina
- Last game: **WWE 2K20 (2019)**. Introduced 2K16.
- Exact rules (verified): a working hold lets you regain stamina while
  depleting your opponent's stamina — "collect one's self in the middle or
  late part of a match and prepare for the next plan of attack" (2K16 feature
  summary). Game Informer 2K16: "Putting one on your opponent gives you the
  chance to recuperate while draining your foe."
- Sources: 2K16 official feature summary (WrestleZone / Gaming Tailgate);
  Game Informer 2K16 preview.
- Bannon design: `workingHoldTick()` — holder regens, victim drains, both
  through the shared stamina tick. Only live when `staminaMode` is
  `2k20-strict`; in the 2K26 winded form a working hold still regens (same
  function, same rates).
- Gaps: regen/drain rates are BANNON defaults. Working-hold clips needed
  from the 2K26 banks (search `WorkingHold*`, `RestHold*`, `Headlock*`).

### G3. Reversal stocks + Major Reversal — REMOVED after 2K20
- Last game: **WWE 2K20 (2019)**. Introduced 2K16.
- Exact rules (verified this lane): limited stocks, shown as yellow bars
  under the name, recharge over time; **Minor Reversal costs 1 stock**
  (regular reversal, at the start of the opponent's attack, Triangle/Y on
  prompt); **Major Reversal costs 2 stocks** (second window, mid-move,
  harder, success temporarily weakens the opponent). 2K22 scrapped stocks
  for infinite timed reversals + Breakers (press the same Light/Heavy/Grapple
  input) + Block + Dodge + Stun Meter; 2K26 ties reversals to stamina
  instead (see G4). Auto-Reverse Payback: auto Minor Reversal, costs no
  stock, cannot do Major or reverse Signature/Finisher. 'Reversal' Payback:
  earn a stock on demand.
- Sources: WWE 2K20 official manual (cdn.2kgames.com); SmackDown Hotel 2K20
  controls guide; Magic Game World 2K20 reversal guide; VGC 2K22 deep-dive
  coverage ("In 2K20, a player had a set number of reversals…").
- Bannon design: `createReversalBank()` / `tryReversal()` / `reversalTick()` /
  `earnReversalStock()`. Offered as `reversalSystem: '2k20-stocks'` alongside
  the default `2k26-stamina` and the `2k22-infinite` option.
- Gaps: **the exact 2K20 stock count and regen rate are NOT verified in any
  source found** — the brick takes them as caller params with BANNON defaults
  (3 stocks, 0.15/s). Needs a 2K19/2K20 live check or the 2K19 acquisition.
  Major-Reversal weaken magnitude is a BANNON default (flag only).

### G4. Stamina, strict meter (2K20) + winded form (2K26) — RETURNED, new form
- Last game (strict meter): **WWE 2K20 (2019)**. Returned 2K26 in a new form.
- Exact rules, 2K26 form (verified this lane): yellow all-encompassing
  stamina/reversal bar (gold ring around the Vitality meter + circle above
  the head); running and rapid moves drain it slowly; a reversal or dodge
  takes a big chunk; empty = purple "blown up" / **Winded** gauge — can still
  move and attack, **cannot reverse or run** until the purple gauge ticks
  away, then back to full stamina. MensJournal: the option can be turned off.
  Strict 2K20 form: meter drains on moves/running/reversals; empty = collapse
  until it recovers; regained by resting, working holds, taunting.
- Sources: VGC WWE 2K26 review; WCCFTech Jinks/Williams interview ("tied the
  ability to reverse moves with a character's stamina… once you have
  completely exhausted yourself, you will enter a 'Winded' state"); IGN via
  Bleacher Report; GamesRadar 2K26 review; MensJournal 2K26 review.
- Bannon design: `createStamina()` with `mode: '2k26-winded'` (default) |
  `'2k20-strict'` | `'off'`; `staminaTick()` implements both forms' lockouts.
- Gaps: all drain/regen rates are BANNON defaults — no 2K source publishes
  numbers. Needs tuning against real 2K26 feel, not a file pull.

### G5. Limb targeting (aimed grapples) — REDUCED, probably removed after 2K20
- Last game: **WWE 2K20 (2019)** as a dedicated input. Survival in 2K22+
  unconfirmed — limb *damage* still exists (2K23 patch 1.10: "limb damage not
  being accurate"), the targeting *input* is not documented in 2K22–2K26
  controls guides.
- Exact rules (verified this lane, 2K20 manual): Ground — hold R2/RT +
  Square/X while standing at the opponent's head, arm, or legs. Front
  Facelock — grab with RS up, hold R2/RT + LS direction to select a limb,
  press Square/X. "The more damage you do, the more likely your opponent is
  to tap out" (Magic Game World 2K20 limb guide). 2K19 had the clean version
  (RB/R1 + face button); 2K20's remap made it awkward and reviewers called
  it the biggest casualty of the remap.
- Sources: WWE 2K20 official manual (all three platform PDFs); Magic Game
  World 2K20 limb-targeting guide.
- Bannon design: `limbFromGroundPosition()` (verified mapping — position is
  the limb) and `limbFromFacelockDirection()` (BANNON stick-direction mapping,
  labelled — the manual pins the input, not which direction is which limb).
  Offered as `limbTargeting: '2k20'` alongside default `'2k26'`.
- Gaps: (a) live 2K26 controls check — is the input really absent, or just
  undocumented? (b) facelock direction→limb mapping needs a 2K19/2K20 check.
  (c) limb-targeted move clips needed from the 2K26 banks.

### G6. Body-part damage HUD — REMOVED SvR 2010; rebuild, no source in hand
- Last game: **WWE SmackDown vs. Raw 2009 (2008)**.
- Exact rules (verified this lane): HUD male figure, four parts — head,
  torso (body), arms, legs. A damaged part flashes in the corner where the
  stamina bar sits. White = undamaged, **yellow = light, orange = moderate,
  red = severe**. More damage to a part = more likely to submit to a hold
  targeting it. SvR 2009 manual: "If a body part suffers repeated damage, it
  becomes weaker and more susceptible to submission holds that target it."
  SvR 2009 Durability ability: heal a red part back to orange (GameFAQs).
- Sources: SvR 2009 manual (via DocsLib); Wikipedia "WWE 2K" (removed in
  SvR 2010 — "Now the only way to tell how damaged the opponent is to watch
  their physical body actions"); GameSpy SvR 2008 guide (same four-colour
  scale); GameFAQs SvR 2009 submission Q&A.
- Bannon design: `createBodyDamage()` (four accumulators 0–100) /
  `applyBodyDamage()` (flashes the hit part) / `bodyDamageHudData()` (per-part
  value + colour + submission bonus for the HUD) / `healBodyPart()`
  (Durability-style red→orange heal, ability-gated). Offered as
  `bodyDamageHud: 'svr2009'`, default off (2K26 has none).
- Gaps: threshold numbers (25/50/75) and submission-bonus sizes are BANNON
  rebuild values — SvR never published them. No SvR-era recomp in hand;
  closest proxies are Wrestling Empire's limb/pain model and the 2K26 Options
  schema (no body-diagram UI in hand). HUD art is a Bannon build.

### G7. Buff Abilities — Speed / Adrenaline / Tank — REMOVED after 2K20
- Last game: **WWE 2K20 (2019)**.
- Exact rules (verified this lane, 2K20 manual + SmackDown Hotel): Abilities
  split into Standard (up to 10 assigned) and Payback (one Level 1 Minor +
  one Level 2 Major per superstar); activate with hold R2/RT + Triangle/Y.
  **Speed Buff (L1):** speed/agility up + faster stamina and reversal regen.
  **Adrenaline Buff (L2):** modest Adrenaline boost — lift more weight +
  more Momentum from lifting grapples. **Tank Buff (L2):** defence greatly up,
  mobility down. Also verified in the same table: Fists of Fury (striking
  power + minor speed + striking reversals), Auto-Reverse (see G3), Finisher
  (earn a Finisher, once per match), Electrifying (momentum regen up),
  Beast Mode (grappling speed/damage up, golden arm glow), Instant Recovery.
- Sources: WWE 2K20 official manual; SmackDown Hotel 2K20 Abilities &
  Payback guide; PrimaGames 2K20 MyPlayer guide (Speed Buff / Auto-Reversal
  starting Paybacks by class).
- Bannon design: `activateBuff()` / `buffTick()` / `buffLiftBonus()`.
  **Adrenaline Buff first** — it gates lifting (deadlift alley-oop work:
  `buffLiftBonus()` raises the lifter's effective weight class by 1 in
  `canLift()`). Offered as `buffAbilities: '2k20'`, default off (2K26 has
  Paybacks, not buffs). Durations/magnitudes are BANNON defaults.
- Gaps: durations and magnitudes unpublished — BANNON defaults (20 s).
  Buff-activation clips/auras needed (Beast Mode golden glow is a VFX ask,
  not a clip).

### G8. Submission minigame — chase as default last 2K20; mash default since 2K22
- Last game (chase as default): **WWE 2K20 (2019)**. Chase survives as an
  option in 2K22+; button-mash is the default since 2K22.
- Exact rules (verified this lane): **Chase / cat-and-mouse (2K16–2K20):**
  circular interface, red attacker bar vs blue defender bar on the
  circumference; move your bar with the right stick; attacker overlaps the
  defender's bar to fill the tap meter, defender escapes by breaking
  overlap; modelled on THQ's UFC games; widely disliked as slippery /
  unresponsive, and stamina matters (more stamina than the opponent helps;
  rest holds before submissions help — TJR Wrestling 2K16 review).
  **Breaking Point / button-mash (SvR era–2K15, 2K22+ default):** mash the
  prompted button to fill your half of a circle; wrong button helps the
  opponent. 2K17 offered both; 2K20 manual: chase default, mash enableable
  in Gameplay Options.
- Sources: Game Informer 2K16 preview; Push Square / Windows Central 2K16
  reviews; TJR Wrestling 2K16 review; WWE 2K20 manual (alternate mash
  enableable in options).
- Bannon design: `createSubmissionGame('chase' | 'mash')` /
  `submissionTick()` (angle overlap) / `submissionMashPress()` (wrong-button
  rule). `submissionMinigame` option defaults to `'mash'` (2K26 form),
  `'chase'` opt-in. Limb bonus from G6 feeds the chase fill rate.
- Gaps: fill/drain rates are BANNON defaults. Chase minigame is pure UI +
  state — no clip pull needed, but the submission *hold* clips are (2K26
  banks, search `Submission*`, `*Lock*`, `Sharpshooter*`, `Armbar*`).

### G9. Pin minigame — timed as default last 2K20; timed option survives
- Last game (timed as default): **WWE 2K20 (2019)**.
- Exact rules (verified this lane): **Timed / golf-style (2K16–2K20):**
  circular meter, needle sweeps, press to stop it in the target wedge;
  **three chances**; wedge shrinks as you get weaker and may jump around
  between attempts (Game Informer / Windows Central 2K16). **Button-mash
  (classic + 2K22 default):** mash X/A to fill a meter; less remaining health
  = harder to fill. **2K23 timed variant:** line up a cursor with a shifting
  red bar, then flick up on the right stick (WhatCulture).
- Sources: Game Informer 2K16 preview; Windows Central 2K16 review
  ("three chances to stop the meter within the target escape zone");
  Push Square 2K16 review; 2K22 Ringside Report coverage (timed kept as an
  option); WhatCulture 2K23 timed pin.
- Bannon design: `createPinGame('mash' | 'timed-2k16' | 'timed-2k23')` /
  `pinTick()` / `pinAttempt()` / `pinMashPress()`. `pinMinigame` option
  defaults to `'mash'`, both timed forms opt-in. Wedge-jump-on-miss for
  heavily damaged defenders is implemented (2K16 rule).
- Gaps: needle speed, wedge sizing, mash fill scaling are BANNON defaults.
  Pin-cover clips needed from the 2K26 banks (search `Pin*`, `Cover*`).

### G10. Crawl-to-ropes — functional last 2K14; crawl-pin animations last 2K20
- Last game (functional): **WWE 2K14 (2013)**. Crawl-pin animations last 2K20;
  in 2K23 "wrestlers crawl but don't go for the cover" (GameRant) — the
  animation survived, the function is vestigial.
- Exact rules (verified this lane, 2K14 manual): while held in a submission,
  **push toward the ropes to crawl and initiate a rope break (when
  prompted)**. Defender option in the Breaking Point hold: "Crawl Toward
  Ropes (Defender)". Achievement "Reached the ropes! — Crawl to the ropes
  during a submission (Single player)". May not work with all submissions;
  may not be worthwhile from ring centre.
- Sources: WWE 2K14 manual (Xbox 360 manuals archive, archive.org);
  TrueAchievements 2K14 achievement list; GameRant 2K23 tired-finisher
  article (crawl-pin note).
- Bannon design: `createCrawlState()` (distance to ropes from live ring
  geometry — required param, refused when null) / `crawlTick()` (crawl speed
  scales with stamina) / `crawlRopeBreak()` (breaks the hold only if the ref
  sees it — hands off to G11 when `refVision` is `'2k16'`). Offered as
  `crawlToRopes: '2k14'`, default off.
- Gaps: crawl speed is a BANNON default. Needs the live ring rect (distance
  to ropes) from the engine — the brick refuses without it. Crawl animation
  clips needed from the 2K26 banks (search `Crawl*`).

### G11. Dirty pins / ref-vision rope breaks — 2K16; persistence past 2K16 UNVERIFIED
- Last game: **WWE 2K16 (2015)** — persistence into 2K17–2K20 unverified.
- Exact rules (verified this lane, 2K16 official feature summary, verbatim):
  "Dirty pins allow players to use the ropes to their advantage to try and
  pin their opponents. There is a chance the referee may see this and call
  off the pin attempt. Rope Breaks are another way to get out of pin attempt
  but rely on the referee seeing the player grab the ropes. In line with WWE
  live events and programming, there is no guarantee what the referee is
  going to see during a match." Game Informer: "you'll need to manually grab
  the rope. However, you need to make sure the ref sees you. They aren't
  omniscient entities with physical representations anymore."
- Sources: 2K16 feature summary (WrestleZone / Gaming Tailgate / RageWorks);
  Game Informer 2K16 preview.
- Bannon design: `refSees()` (sight cone from live ref position + facing —
  the ref is a physical entity, not a flat random roll) / `dirtyPinAttempt()`
  (seen = called off + warning count; unseen = pin stands) /
  `ropeBreakSeen()` (grab only counts if seen). Offered as
  `refVision: '2k16'`, default `'always-sees'` (2K22+ form). Sight cone
  (70°, 8 m) is a BANNON default.
- Gaps: persistence past 2K16 unverified — needs a 2K19/2K20 check. Ref
  position/facing must come from the live engine. Manager-distraction
  (§13) feeds this: a distracted ref's cone narrows — not yet implemented,
  flagged as a follow-up.

### G12. Weapon grapples / weapon finishers — REMOVED, last game UNVERIFIED
- Last game: **UNVERIFIED — do not pin a year.** Absent in 2K23; present in
  the SvR 2011 era (chair-on-head/back grapples, Conchairto). Candidates
  2K19/2K20 are NOT verified.
- Exact rules (what is verified): weapon grapples = grappling an opponent
  *with* a weapon (chair on the head, kendo-assisted holds); weapon finishers
  = finishers delivered with a weapon (steel-chair finisher, Conchairto).
  Multiple 2K23 sources agree both "were included in older WWE titles" and
  are absent from 2K23. A 2026 fan clip of SvR 2011 (CM Punk chair-on-Cena)
  is the clearest surviving footage, captioned "WHY DON'T WE HAVE SUCH MOVES
  IN WWE 2K26". Note: a 2K26 Backlash screenshot shows a chair-on-head
  *weapon submission* (I Quit meter) — commenters debate whether it is new
  or returning from 2K19/2K14. Do NOT claim it as a weapon grapple without a
  live check.
- Sources: Vintage Is The New Old 2K23 missing-features FAQ (repeated across
  10 pages); Games Learning Society 2K23 missing-features wiki; Facebook
  Finisher1.0 SvR 2011 clip (2026-07-30); Guard of Gaming 2K26 chair-sub
  post (2026-02-05).
- Bannon design: **not implemented as a system in this brick** — there is no
  verified rule set to implement, only a move list to recover. The brick
  covers the *neighbouring* systems (weapon physics is 2K26 STILL IN, better
  than ever — wire, don't recover; carry/drag §G14 handles moving a victim
  onto a weapon). Weapon-grapple *moves* belong in the moveset/clip lane,
  not here.
- Gaps: (a) exact last 2K title — check 2K19/2K20 move lists (needs the 2K19
  acquisition); (b) check 2K14/2K16 recomp move data for weapon-grapple
  moves; (c) clip-name search in the 2K26 banks (`Chair*`, `Weapon*`,
  `Conchairto*`, `Kendo*`) before rebuilding anything.

### G13. Taunt-to-buff — taunts STILL IN; buff Abilities REMOVED after 2K20
- Covered as G7 (buffs) + §16 momentum/taunts in the brick. Taunts build
  momentum (100% = Signature, 150% = Finisher — 2K20 manual, verified);
  D-pad taunts (crowd / opponent / wake-up) are in every controls guide
  through 2K26; Wake Up Taunt forces a downed opponent up. Buff Abilities
  are G7. Comeback: full Ability version last 2K20; 2K22+ it costs the single
  Payback slot and was 1v1-gated/broken in multi-man in 2K22 (Dexerto patch
  1.15) — whether 2K26 fixed multi-man Comeback is UNVERIFIED.
- Bannon design: `createMomentum()` / `tauntMomentum()` / `wakeUpTaunt()` /
  `comebackTrigger()` with `comeback: '2k20-ability'` option restoring the
  full version AND multi-man. Taunt momentum gains are BANNON defaults.
- Gaps: Comeback strike-sequence clips needed from the 2K26 banks; multi-man
  Comeback in 2K26 needs a live check.

### G14. Carry / dragging depth — STILL IN 2K26 (wire, don't recover)
- Last game: **WWE 2K26 — never removed.** 2K18 rework (4 positions), 2K22
  kept it, 2K26 guides confirm it live.
- Exact rules (verified this lane, 2K25 controls guide): from the grab —
  R1+up Powerbomb, R1+down Cradle, R1+left Fireman's Carry, R1+right
  On-The-Shoulder; walk with LS, change position with RS, slam X,
  environmental attack Square, throw over ropes / off stage Circle, release
  R1; convert moves into carry mid-move with R1. Drag: L1+LS from grab,
  standing or downed; drains stamina; opponent breaks free after a time
  (2K26 GamerBlurb guide). The 2K24 complaint worth noting: after a finisher
  the body often lands near the ropes, forcing a drag to centre under
  reversal risk — drag speed / break-free tuning matters.
- Sources: Destructoid WWE 2K25 complete controls guide; GamerBlurb 2K26
  drag/carry guide; GameSpot 2K18 carry rework.
- Bannon design: `initiateCarry()` / `changeCarryPosition()` /
  `carrySlam()` (landing-spot aware: mat / steps / post / table / barricade /
  out-of-ring) / `createDrag()` / `dragTick()` (break-free timer).
- Gaps: break-free time and stamina drain are BANNON defaults. Carry-position
  clips needed from the 2K26 banks (search `Carry*`, `Fireman*`,
  `Powerbomb*Carry*`, `Cradle*`).

### G15. Crowd / backstage brawling depth — STILL IN 2K26 (depth, not absence)
- Last game: **WWE 2K26 — never removed.** Returned 2K17; new backstage area
  2K22 (cars, high platforms, mantling, throw-off-ledges); expanded 2K25
  (WWE Archives, NXT Parking Lot, Underground). What was lost: backstage OMG
  moments (separate lane — ladder/cage).
- Bannon design: `crowdShove()` (FFNY design ref — crowd density from the
  arena crowd ring decides shove vs no-shove) / `backstageSpotCheck()`
  (checks a spot against CURRENT backstage geometry; refuses to assume the
  old backstage). Depth hooks only — the crowd geometry is Bannon's.
- Gaps: crowd-ring density feed must come from the live engine; backstage OMG
  spots are the ladder/cage lane's job, not this one.

### G16. Interference / run-ins depth — STILL IN 2K26 (gated)
- Last game: **WWE 2K26 — never removed.** Run-In Payback (summon an ally,
  1v1 only); MyGM interference (2K22); Bloodline Rules 2K25 (up to 6 run-ins,
  3 per side). The complaint is gating, not absence.
- Bannon design: `createInterferenceBudget()` (Bloodline Rules 6/3 cap as
  the gated form) / `runIn()` (budget-enforced; manager-distraction feeds
  §G11 ref-vision). `interference: 'free'` option ungates it — a BANNON
  depth option, NOT a restoration (no source confirms a free-form system was
  ever removed).
- Gaps: none on rules. Run-in arrival clips needed from the 2K26 banks.

### G17. Blood — STILL IN 2K26 (expanded in 2K25)
- Last game: **WWE 2K26 — never removed.** Blood is an option (off by
  default) in 2K22, men only; **2K25 is the first time women's matches
  feature blood** (women vs women only, not intergender — Fightful, Jinks
  interview), with bruising added.
- Bannon design: `createBloodState()` / `bloodEvent()` — busted-open state +
  bruising accumulator + First Blood hook into
  `BANNON_MATCH_ENGINES.firstBloodCheck()`. The engine's `__spawnBlood`
  attribution stays the blood event source; this brick does NOT build a
  blood renderer. Intergender rule enforced (2K25).
- Gaps: none on rules. Wire the stored-only `blood` row in the 2K26 Options
  schema (`K26_SETTINGS_SCHEMA`, PR #170) to this consumer.

### G18. Weight detection enforcement — STILL IN as a setting, WEAK
- Last game: **WWE 2K26 as Simulation/Arcade setting.** Introduced WWE '13;
  trusted version fans cite is **SvR 2007**. 2K22: Simulation = cruiserweight
  can't lift a super heavyweight, ever; Arcade = free-for-all.
- Exact rules + the bug (verified this lane): Simulation gates lifts by
  weight class and substitutes strikes/alternative grapples
  (ExpertBeacon 2K22; GameRant 2K23 realism guide: "Weight Detection:
  switched on… smaller wrestlers won't be throwing super heavyweights
  around"). Community split on whether it works: Operation Sports 2K23
  thread shows Sin Cara lifting Braun Strowman on Simulation and Ricochet
  hurricanrana-ing Omos — signatures/finishers bypass the gate.
- Sources: ExpertBeacon "What Is Weight Detection In WWE 2K22?";
  Vintage Is The New Old 2K23 weight-detection FAQ; GameRant 2K23 realism
  settings; Operation Sports 2K23 forum thread.
- Bannon design: `weightClassOf()` / `canLift()` with `mode: 'simulation' |
  'arcade'` and the fix flags `enforceWeightOnSignatures` /
  `enforceWeightOnFinishers` (default true — the bypass is closed by default
  and kept only as an option). Adrenaline Buff (§G7) raises the lifter's
  effective class by 1. Class cutoffs are BANNON defaults (205/250/320 lb) —
  2K classifies by billed height/weight but never published the cutoffs.
- Gaps: (a) live test needed — cruiserweight vs super heavyweight, signatures
  included, in 2K26; (b) exact 2K class cutoffs need the 2K19 acquisition or
  a 2K26 data check.

### G19. Injury depth — NEVER existed in 2K; build from Wrestling Empire
- Last game: **none — do not claim one was removed.**
- Exact rules (Wrestling Empire model, verified this lane): two levels —
  Injury (short-term, weeks to recover) and Paralysis (cannot stand properly,
  crawls to the ring, short- or long-term, chance to recover). Injuries are a
  random effect of combat; chance rises with how much health a single strike
  takes; a health-bar portion flashes red on injury; Damage Over Time applies
  AFTER the match so victory does not become nearly impossible
  (anti-frustration rule); high-risk moves (face slams, hard back hits from
  height, throws out of the ring, weapons) raise the chance; injuries can end
  careers. Per-part injuries with three severity degrees (light/medium/heavy)
  across head/torso/hands/legs. The decompiled C# in hand (PR #140) is the
  reference implementation for the resolver; the wiki/Steam summaries above
  are the design record.
- Sources: MDickie Wiki "Wrestling Empire" (Mechanics — Injuries);
  Steam Community Wrestling Empire discussions (injury randomness, flashing
  red health bar, post-match DoT); TV Tropes Wrestling MPire
  (anti-frustration DoT rule).
- Bannon design: `createInjuryTracker()` (`severity: 'off' | 'we-light' |
  'we-realistic'`) / `injuryRoll()` (chance scales with single-strike HP
  loss; heavy strike + leg/head = paralysis, match-ending) /
  `injuryRecoveryTick()` (weeks-based recovery, pain decay). **Bannon scope:
  NO death, NO dismemberment** — injuries end matches and cost weeks, they
  do not kill. Default off.
- Gaps: severity rates and recovery weeks are BANNON defaults — WE never
  published the random variables. Needs the decompiled C# (PR #140) read
  line-by-line to pin the resolver before live tuning. Injury *presentation*
  (limping/crawling locomotion) needs clips — none exist in the 2K26 banks
  by definition; Bannon-original animation work.

## 2. What the brick implements (and what it does not)

Implemented in `BANNON_GAMEPLAY_SYSTEMS.html` (51,302 bytes of script,
`node --check` clean, 30-assertion smoke harness passing — see §4):
`createGameplayOptions`, reversal stocks (Minor 1 / Major 2 / regen /
Auto-Reverse / earn-a-stock), stamina (2K26 winded + 2K20 strict + working
holds), chain grapple (1v1/Giant gates, twice cap, pie choice, hotspot race,
break/cheap-shot), limb targeting (ground + facelock), body damage (4-part
accumulators, white/yellow/orange/red HUD data, Durability heal), buff
Abilities (Speed/Adrenaline/Tank, Payback-level gating), submission
minigames (chase + mash), pin minigames (mash + timed-2K16 + timed-2K23),
crawl-to-ropes, ref-vision (dirty pins + rope breaks), weight detection
(Simulation/Arcade + sig/finisher bypass fix + Adrenaline lift bonus),
carry (4 positions) + drag (break-free timer), crowd/backstage depth hooks,
interference budget (Bloodline Rules 6/3), blood state + First Blood hook,
injury model (WE pain/per-part/severity/post-match DoT/paralysis),
momentum/taunts + Wake Up Taunt + Comeback (2K26 gated + 2K20-ability
multi-man option).

NOT implemented (deliberately): weapon grapples/finishers (no verified rule
set — §G12); the Comeback strike *sequence* (needs clips); chain-hold,
working-hold, carry, crawl, pin-cover, submission-hold, and run-in *clips*
(all need the 2K26 bank search, §3); any 3D/UI rendering (HUD data is
exported, not drawn); the live `playMatch` tick hook (the engine supplies
fighters, clock, ref position, ring geometry — the brick refuses without
them where they are required).

## 3. Gaps — what still needs pulling

1. **WWE 2K19 acquisition (owner's own copy) — single highest-value pull
   for this lane.** Last full version of chain wrestling, limb targeting,
   reversal stocks, OMG system, stamina, Comeback ability, weapon
   grapples/finishers. No dump in hand (only `bannon-2k19-texture-hunt.md`).
   Unblocks: exact 2K20 stock count + regen rate (G3), facelock
   direction→limb mapping (G5), dirty-pin persistence past 2K16 (G11),
   weapon-grapple last game (G12).
2. **Decode `MatchCreatorTables.jsfb`** (73,280 B, Tier 0, Batch A1) —
   unlocks rule values for restored match types at once. The brick's
   `need()` guard refuses any call that depends on it rather than inventing
   a value.
3. **Clip-name search in the 2K26 banks** (4,829 clips, 4,779 undecoded):
   `Chain*`, `Lockup*`, `TieUp*`, `WorkingHold*`, `RestHold*`,
   `Headlock*`, `Submission*`, `*Lock*`, `Sharpshooter*`, `Armbar*`,
   `Pin*`, `Cover*`, `Crawl*`, `Carry*`, `Fireman*`, `Powerbomb*Carry*`,
   `Cradle*`, `Chair*`, `Weapon*`, `Conchairto*`, `Kendo*`. If 2K26 kept
   the moves, the clips are there, undecoded. Cheapest source — already in
   hand in bank form.
4. **2K16 PC recomp** (`bannon-sdks/wwe2k/wwe2k16-pc`, in hand) — best
   in-hand build for the removed sim systems: reversal stocks, working
   holds, chase sub + timed pin, dirty pins / ref-vision, Comeback ability,
   buff Abilities. Wire from it now; the brick's rules match its feature
   set.
5. **2K14 recomp** (`bannon-sdks/wwe2k/wwe2k14-recomp`, in hand) — chain
   grappling, limb targeting (R1/RB), crawl-to-ropes, Create-A-Finisher.
6. **Wrestling Empire decompiled C#** (repo, PR #140 open) — read the
   injury/pain resolver line-by-line before live tuning G19; also the
   DQ-witness rule, referee bias, and strength-vs-weight resolver as
   design references for G11/G18.
7. **Live checks (no file pull, needs a running game):** limb-target input
   in 2K26 (absent or just undocumented?); Comeback in multi-man in 2K26
   (was the 2K22 gap fixed?); weight-detection live test (cruiserweight vs
   super heavyweight, signatures included); 2K26 chair-submission vs
   weapon grapple (is the Backlash chair-sub a returning weapon grapple?).
8. **2K26 Options schema rows → real consumers** (PR #170,
   `K26_SETTINGS_SCHEMA`): blood, weight detection, stamina mode,
   pin/submission minigames, chain wrestling, rope break. Schema only today;
   this brick is the consumer side — wire each row to its
   `createGameplayOptions()` key when the settings UI lands.

## 4. Verification done this lane

- Web research: 8 search batches (chain 2K25, reversal stocks 2K20, 2K20
  manual limb/buffs, SvR 2009 HUD, crawl-to-ropes 2K14, chase/timed 2K16,
  working holds/dirty pins 2K16, weapon grapples, 2K26 stamina/winded,
  Wrestling Empire injuries, weight detection 2K22/2K23). Every last-game
  claim above cites a source; unresolved items are flagged UNVERIFIED, not
  filled in.
- Brick: `node --check` clean on the extracted script (51,302 bytes).
  Smoke harness (`/tmp/bgs-test.js`, 30 assertions, all passing): options
  default to 2K26 forms; Minor costs 1 / Major costs 2 / empty bank refuses;
  regen refills; Auto-Reverse cannot do Major; winded state blocks reversals
  and running; chain 1v1 gate refuses tag, hotspot race resolves, twice cap
  enforced; limb mappings; body-damage red at 80 with 0.5 submission bonus;
  Adrenaline Buff lifts +1 class; chase overlap fills to tap-out; timed pin
  in-wedge kicks out; crawl reaches ropes then breaks (ref sees) / holds
  (ref doesn't see); dirty pin seen = called off, unseen = stands; cruiser
  cannot lift super-heavy, sig bypass closed by default; carry positions;
  Bloodline Rules 6/3 budget; First Blood attribution; forced injury roll
  (heavy leg strike → paralysis + post-match DoT); momentum 150 = finisher
  ready; Comeback refused in multi-man under 2K26 form, allowed under
  2K20-ability form.
- Cross-checked against the existing engine shape:
  `BANNON_MATCH_ENGINES.html` (refuse/need guards, SIM-only note,
  `firstBloodCheck` hook reused by §G17, no invented 2K26 values).

## 5. Open questions / conflicts (do not close without a check)

- 2K20 reversal stock count + regen rate: no source pins them. BANNON
  defaults (3, 0.15/s) are placeholders.
- Facelock stick-direction → limb mapping: manual pins the input, not the
  mapping. BANNON mapping (up=head, down=legs, left/right=arms) is a choice.
- Dirty pins / ref-vision past 2K16: unverified either way.
- Weapon grapples/finishers last game: unverified (absent 2K23, present
  SvR 2011-era). Do not claim 2K19 or 2K20 without a move-list check.
- Limb-target input in 2K22–2K26: unconfirmed absent — needs a live check.
- Comeback in multi-man in 2K26: was the 2K22 gap fixed? Unverified.
- Weight detection: community split on whether Simulation works in 2K22/23
  — needs a live test with signatures included.
- 2K26 chair-submission (Backlash screenshot): new, or a returning weapon
  grapple? Commenters split; needs a live check.
- All BANNON-default numbers in the brick (thresholds, rates, timers, cone,
  cutoffs, recovery weeks) are tunable placeholders, not 2K values — they
  need tuning against real-game feel or the 2K19 pull, not presentation as
  fact.

## 6. Sources (full URLs in the research lane file)

- Operation Sports — Jinks interview: chain wrestling returns in 2K25.
- DualShockers / RealSport101 / Filibuster — 2K25 chain wrestling guides.
- WWE 2K20 official manual (cdn.2kgames.com, all platforms) — limb target,
  reversals, Speed/Adrenaline/Tank buffs, submission/pin options, momentum.
- SmackDown Hotel — 2K20 controls + Abilities/Payback guides.
- VGC — WWE 2K26 review (stamina-tied reversals, winded gauge) + 2K22
  deep-dive (stocks removed).
- WCCFTech — Jinks/Williams 2K26 interview (stamina/reversal overhaul).
- Game Informer / Push Square / Windows Central / TJR Wrestling — 2K16
  previews & reviews (chase sub, timed pin, working holds, ref-vision).
- 2K16 official feature summary (WrestleZone / Gaming Tailgate) — dirty pins,
  rope breaks, working holds, Major/Minor reversals.
- WWE 2K14 manual (archive.org) + TrueAchievements — crawl-to-ropes.
- SvR 2009 manual (DocsLib) / Wikipedia "WWE 2K" / GameSpy SvR 2008 guide —
  body-damage HUD colours.
- MDickie Wiki / Steam Community — Wrestling Empire injury model.
- ExpertBeacon / GameRant / Operation Sports forums — weight detection
  Simulation vs Arcade + sig/finisher bypass.
- Fightful / Jinks interview — women's blood first in 2K25.
- Dexerto (patch 1.15) — Comeback missing in multi-man, 2K22.
- Vintage Is The New Old / Games Learning Society — weapon grapples absent 2K23.
- Workspace: `bannon-removed-features-gameplay.md`,
  `bannon-removed-features.md`, `bannon-other-wrestling-games-survey.md`,
  `bannon-gap-2k26.md`, `bannon-gap-other-games.md`,
  `bannon-matchtypes-bannon-inventory.md`, 2K26 Options schema audit
  (PR #170, `K26_SETTINGS_SCHEMA`).
