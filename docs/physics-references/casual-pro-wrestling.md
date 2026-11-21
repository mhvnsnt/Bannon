# Casual Pro Wrestling — physics study

**Game:** Casual Pro Wrestling — solo developer Patrick Dinklage, Unity, Steam Early
Access December 2023. A physics-based pro wrestling game: classical wrestling
controls with ragdoll physics for drama and whiplash.

**Why it matters for Bannon:** the only shipped wrestling game in this study, and
the closest shipped match for lift/botch physics (see
`docs/STRUGGLE_LIFT_RESEARCH.md`). Its manual *publishes* its design reasoning and
one full formula, which makes it the most checkable reference of the three.

**Study note:** public sources only. The author of this study has not played the
game. Every claim below is traced to a cited source; labels follow the repo
evidence-label law (full log in `verify-log.md`).

## The architecture in one paragraph

Classical animation plus ragdoll at incapacitation — explicitly *not* active
ragdoll. The manual's ragdoll page says the game "does not use active ragdolls.
Active ragdolls solely rely on a physics simulation for anything and everything.
As a result, controls are often extremely clunky. The goal for Casual Pro
Wrestling was to combine the fun of ragdoll physics with classical and (mostly)
intuitive wrestling game controls." That is the single most important sentence in
the manual for Bannon: it is shipped proof that Bannon's architecture (authored
animation, physics perturbing on top) is the right one for a wrestling game, and
full active ragdoll is the wrong one.

## 1. GRAB — state-based, steerable, with named vulnerable moments

- **No per-hand physics.** Grabs are states: lock-up (A) → hold → move. There is
  no independent hand control.
- **The grapple is steerable.** While grappling you move and pull the opponent
  with you; pressing the left stick toggles between pulling and pushing. Some
  grapple moves (suplex, body slam, Irish whip) let you *turn during the move*
  with the left stick to aim the opponent at something. The grab is a controlled
  state with steering, not a physics attachment.
- **Pick up / drag.** B picks up an opponent from the side; B at head/feet drags
  them; B (hold) picks them up fully. Dragging requires Energy — "Dragging
  opponents is not possible with too little Energy."
- **Reaching in.** A from outside the ring trips feet; A (hold) pulls a wrestler
  out of the ring.
- **Per-move counter windows.** Countering happens at a "sweet spot" that differs
  per move: "picture your wrestler being forced into a grapple, grabbed before
  the lift for a body slam or being up high before being slammed down in a
  powerbomb – there are many opportunities to counter!" The grab has named
  vulnerable moments, not a uniform state.
- **Feel:** the grab is where control lives; the physics enters at the lift test
  and the delivery. The player steers the hold; the model decides the lift.

## 2. MOMENTUM — a stat you build and spend, and a body you aim

- **Two momentums.** (a) The Momentum *stat*: grows on strikes, moves, taunts,
  counters; decays back to neutral over time; Charisma governs how fast it grows
  *and falls*; botching costs momentum; high momentum raises Skill, lowering the
  botch chance. (b) Physical momentum: running the ropes, Irish whips, dives.
- **Rope running can be botched.** "If a really tired wrestler runs the ropes, it
  may happen that they simply fall through." Momentum has a fatigue cost.
- **Jump distance** scales with Speed and is reduced by Weight; the distance from
  which a wrestler can jump onto the top rope "depends on their weight, speed and
  current condition" (changelog). Springboarding consumes energy and may be
  botched (changelog).
- **Momentum stays steerable in flight.** Some flying moves (frog splash,
  moonsault) let you turn mid-air with the left stick.
- **Condition.** Health, Energy and Momentum combine into a Condition
  coefficient: "when the game determines how fast a wrestler moves, how likely
  it is to fall over and ragdoll, how big is the chance to counter a move, botch
  a move, etc., it computes a coefficient from all three Stats." High momentum
  can offset low health or tiredness. One combined read, not three separate
  meters — the same shape as Bannon's `available(m)`.
- **Feel:** momentum is a resource you build and spend (the stat) *and* a
  physical quantity you aim (the body). Both feed the same condition read.

## 3. WEIGHT — a continuous tax, not a class gate

- **The lift formula (described, not published in full):** "a formula considering
  the wrestler's Strength and the opponent's Weight is used to determine how much
  Energy this costs and how fast the opponent is lifted. If the Strength or
  Energy is too low for lifting a heavy opponent, the maneuver may be botched."
  The exact formula is **not published** — see "Could not verify."
- **Weight effects.** Heavier wrestlers need more Strength to lift; heavier
  bodies "cause a larger impact falling into the ring mat, the ring stairs, a
  table, etc., which causes them to hurt somewhat more"; heavier means a shorter
  jump distance (partly offset by Speed).
- **Height matters through the center of mass.** Taller wrestlers have an easier
  time with some moves (e.g. gorilla throw out of the ring); "The height of a
  wrestler affects their center of mass, which may be both an advantage or
  disadvantage in critical situations where the wrestler is ragdolling."
- **Counter cost depends on the weight difference** between the wrestlers.
- **Strength scales strike damage *and* force**, and throwing a weapon uses more
  force the stronger the wrestler.
- **A floor exists:** CAW weight has an absolute minimum of 30 kg (~66 lbs).
- **Feel:** a weight mismatch shows as a slower lift, a higher energy cost, and
  botch risk — never as a refusal. Contrast WWE 2K's weight-class gate (see
  `STRUGGLE_LIFT_RESEARCH.md`): CPW taxes, 2K gates. Bannon's LIFTPHYS already
  follows CPW here; CPW is the shipped precedent.

## 4. FLOPPINESS — bursts at narratively right moments, with agency

- **When ragdoll triggers:** incapacitation. Always after a wrestling maneuver
  such as a suplex. A heavy punch staggers — the wrestler "might either catch
  themselves or ragdoll." Falling from a height ragdolls (0.19.0). Repeated weak
  strikes in a corner collapse the wrestler into a *sitting* position rather
  than a full ragdoll (changelog) — a graduated down state, not binary up/down.
  Enough damage on the apron ragdolls a wrestler off it.
- **While ragdolling, the wrestler is still a wrestler:** "they can be attacked,
  picked up, caught in a submission, etc."
- **No fixed ground animation.** "You may find a leg resting on a rope, a
  wrestler laying partly on top of another wrestler, or painful-looking
  predicaments in the corner or outside the ring." Selling animations are added
  *on top of* the ragdolls, still dynamically interacting with the environment.
- **Player agency in ragdoll.** The left stick applies "a small force to the
  upper body, which can be used to somewhat control the direction in which the
  wrestler is falling" (changelog). The downed player steers the fall slightly.
- **Ragdoll as weapon, with a threshold.** A ragdoll hitting another wrestler can
  cause a strike — but only above "a minimum velocity in addition to minimum
  impulse" (changelog). Not any touch; a real impact.
- **Tuning history (changelog).** 0.19.2: "Massively reduced the ragdoll muscle
  strength. This should create less situations where weapons and ragdolls fly
  around due to fast animations." Friction coefficients for skins and mat were
  increased to reduce "weird sliding around, especially following some moves."
  Tables were given more mass — "less prone to being kicked around like a
  balloon." Ragdoll pinfalls were stabilized so slight ragdoll movement no
  longer stops them prematurely.
- **Feel:** floppy in bursts, at the moments the story wants (after moves, after
  big hits), with the player still able to nudge the fall. The flop is an event,
  not the default state — and its strength is a tuning knob the developer has
  had to turn *down*.

## 5. RECOVERY — time + stats + blend + an energy-priced active option

- **Time-based, stat-driven.** "After a while, wrestlers come back to senses and
  become controllable again. How long this takes depends on their Stats. Once
  they come out of ragdolling, they are smoothly blended back to classical
  animation." The blend matters: never a snap from ragdoll to pose.
- **Active recovery — the roll.** While grounded (ragdolling), hold block plus a
  direction to roll to a sitting or all-fours position. "The success chance
  depends on how long the wrestler has already been laying. If an attempt fails,
  it can be attempted again... If fully rested, success is guaranteed. Rolling
  requires energy and is not available if the wrestler is fully fatigued." A
  changelog fix is instructive: the roll check was evaluated *every frame* while
  a direction was held, "unreasonably boosting the success chance" — now at most
  one check per attempt. Per-frame checks on a held input silently break
  probabilities.
- **Rest is an activity.** Energy regeneration is boosted while walking, sitting
  or crouching for three or more seconds — and while ragdolling. Recovery
  happens during low effort, not only during idling.
- **Kickout has an anti-mash cap.** Tap block/attack to fill the kickout bar:
  "Mashing too fast is to no avail: at most 8 button presses per second will be
  registered."
- **Submissions have a metabolic clock.** A hold can be escaped by moving toward
  the ropes, or ends automatically "if the holder's energy is exhausted." The
  holder fatigues out of the hold.
- **Ragdoll pinfalls.** Pins "default to just last, so you can now also opt to
  let yourself be pinned. Wrestlers can no longer simply stand up from a ragdoll
  pinfall." The AI "will no longer simply stand up while being on the good end
  of a ragdoll pinfall, but wait how it turns out."
- **Feel:** getting up is never free and never instant, but never a long
  cutscene either. Time + stats set the baseline; the player can spend energy to
  hurry it (the roll); a rested man always succeeds.

## The published counter formula (as per version 0.14.20)

The manual publishes the counter success chance in full:

P(Success) = 2/100 + 73/100 · P(Timing) · P(Mashing) · P(Skill) · P(Momentum) ·
P(Dizzy) · P(AI)

- P(Timing) = e^(−32t²), where t is the press time minus the sweet-spot time.
  For AI players, t is drawn from a normal distribution with standard deviation
  0.2 at every opportunity.
- P(Mashing) = (9/10)^(m−1), where m counts block presses less than 1/4 second
  apart; waiting 1/4 second between presses resets m to 1. Mashing decays the
  chance.
- P(Skill) = 3/4 + S/4, S in [0,1]. P(Momentum) = 1/2 + 1/2·min(M_you /
  (M_opp + 1/8), 1). P(Dizzy) = 3/4 if dizzy, else 1. P(AI) is the Counters
  slider for AI, 1 for humans.
- Floor 2%, ceiling 75%. "The game will roll a random value between 0 and 1"
  against it. Counters also cost Energy, scaled in part by the weight
  difference; too little Energy and the counter fails outright.
- A Counter Feedback setting shows whether a press was too early, too late or
  perfect — the game teaches timing instead of hiding it.

**Bannon transfer note.** The timing-press part does **not** transfer (owner
veto: no timing minigame, no button reading; Bannon reversal stays on dodge).
What transfers: the multiplicative-bias structure, the anti-mash decay, the
energy cost of countering, and the floor/ceiling discipline (never 0%, never
100%). Caution: the formula is labeled "as per version 0.14.20" while the
changelog is at 0.19.3 — treat it as the published design, not gospel.

## What Bannon takes

- The blend architecture — shipped validation of Bannon's authored-animation +
  physics-perturbation approach.
- Strength-vs-weight as a continuous tax (energy cost + lift speed), not a gate.
- Graduated down states (stagger → sitting collapse → full ragdoll).
- Ragdoll steering: a small player force while down is a cheap agency win.
- Recovery as time + stats + smooth blend + an energy-priced active option.
- The hold's metabolic clock (submissions end when the holder's energy runs out).
- Anti-mash discipline (8 presses/sec cap; mashing decay in the counter
  formula) — as a guardrail on any future input-reading mechanic.
- Botch-tuning humility: 0.19.1 "Dramatically lowered the chance of botching a
  lifting action... the botch chance computation... was wrongly computed higher
  than intended." Ship the botch-frequency knob; default conservative.

## What Bannon does NOT take

- The "NOPE" text callout for botches. CPW puts the word on screen; Bannon's
  presentation standard (#101) forbids center-screen text during play — the
  bodies, the camera and the commentary tell it.
- Dice in everything. "In Casual Pro Wrestling, the roll of a dice always plays
  a role as well." Bannon's outcomes come from a deterministic muscle/balance
  model. Take the bias structure, not the randomness.
- Timing-press counters — owner veto.
- Sluggish controls. The most common player complaint in the review aggregate is
  that "controls can feel unresponsive and sluggish." The physics must never
  make Bannon's controls feel late. This is the failure mode to watch in every
  exertion phase: if a gassed move *feels* like input lag instead of exhaustion,
  it is wrong.
- Ragdoll glitches at speed. CPW warns that higher match speed "may intensify
  ragdoll glitches." Bannon's 1/120 substeps are the defense; keep them.

## Sources

| Source | Label | What it established |
|---|---|---|
| Manual, Attributes & Stats — casualprowrestling.com/manual/gameplay/stats/ | FETCH-VERIFIED | Strength/Weight lift formula (described), Energy/Momentum/Condition, botch rules |
| Manual, Ragdoll Physics — .../manual/gameplay/ragdolls/ | FETCH-VERIFIED | No active ragdolls; ragdoll triggers; recovery + blend; selling on top of ragdolls |
| Manual, Controls — .../manual/gameplay/controls/ | FETCH-VERIFIED | Grapple steering, pick up/drag, roll recovery, kickout cap, turn during moves |
| Manual, Countering Moves — .../manual/gameplay/counter/ | FETCH-VERIFIED | Full counter formula (v0.14.20), sweet spots, energy cost |
| Manual, Changelog — .../manual/changelog/ | FETCH-VERIFIED | Ragdoll muscle-strength cut, botch-chance fix, roll-check fix, graduated collapse, ragdoll steering, pinfall stabilization |
| Manual, Settings — .../manual/gameplay/settings/ | FETCH-VERIFIED | Counter feedback indicator; match-speed ragdoll-glitch warning |
| Manual, Creating Matches — .../manual/gameplay/matches/ | FETCH-VERIFIED | AI settings (Counters slider, Decisions speed) |
| Steam store page (app 1521100) | FETCH-VERIFIED | "ragdoll physics for additional drama and whiplash"; weight/stats affect moves |
| gamebrain.co review aggregate | FETCH-VERIFIED | Player themes: ragdoll hilarious; controls sluggish/unresponsive; AI inconsistent |
| Wayback manual snapshot (20260520093659) | FETCH-VERIFIED (prior run — see STRUGGLE_LIFT_RESEARCH.md) | Same lift/botch passages; the live manual is the primary citation this run |

## Could not verify

- The exact lift formula (Strength vs. Weight) — described in the manual, never
  published in full.
- Whether the v0.14.20 counter formula is still current at 0.19.3.
- Exact ragdoll recovery durations — the manual says only "depends on their
  Stats," with no numbers.
