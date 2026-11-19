# Synthesis — design inputs for the exertion extension

**What this is.** The three-game physics study (Casual Pro Wrestling, Gang
Beasts, Human Fall Flat) reduced to concrete design inputs for the exertion
extension plan (`liftphys-every-move-plan.md` in the program workdir), which
extends BANNON_LIFTPHYS from lifts to every move in Phases 0–7. Each input is
traced to the game and source it came from. Per-game detail lives in
`casual-pro-wrestling.md`, `gang-beasts.md`, `human-fall-flat.md`; evidence
labels and hashes in `verify-log.md`.

**The one-paragraph version.** CPW proves Bannon's architecture: classical
animation plus ragdoll at incapacitation, *not* active ragdoll — the shipped
wrestling game in this study explicitly rejected full physics control as clunky.
Gang Beasts proves the grab/momentum/KO vocabulary: grip quality, velocity at
release, escalating down-time, a protected wake-up. Human Fall Flat proves the
wobble is the product — and that tuning it out kills the game (HFF2, three years
of work scrapped for being "too stiff, too polished"). Together: Bannon's
exertion layer should make the struggle VISIBLE and LEGIBLE, keep the input
honest (the move always fires; physics decides how it plays), and put a
metabolic clock on everything sustained.

**Standing constraints these inputs respect.** No timing minigame, no button
reading (owner veto); authored animation stays; bricks only; presentation
standard #101 (no center-screen text); no new HUD meters unless Mars asks.

## Cross-cutting principles (every phase)

| # | Principle | Traced to |
|---|---|---|
| P1 | **Never tune the struggle out.** The wobble, teeter and sag are the product. If tuning makes gassed men look clean and competent, the tuning is wrong. | HFF — Sakalauskas scrapped HFF2 for being "too stiff, too polished" (Game Developer, Jul 2026) |
| P2 | **The blend is the architecture.** Authored animation + physics perturbation; active ragdoll is the wrong tool for a wrestling game. | CPW manual: active ragdolls make "controls... extremely clunky" |
| P3 | **Honest input, physical outcome.** The move fires when asked; physics decides how it plays. The input is never betrayed. | HFF sticky hands (grab never fails; the body does what physics says) + the exertion plan's authored-animation-stays rule |
| P4 | **Everything sustained has a metabolic clock.** The muscle model ends holds; nothing stalemates forever. | GB grab stalemates (The Game Hoard) + CPW submissions ending on holder energy |
| P5 | **Keep balance simple.** A hidden simplification (GB's rolling sphere, Bannon's PD pendulum), never a full-body sim. | GB — MCV interview: invisible ball for movement/balance |
| P6 | **Engine-agnostic model, pinned physics version.** A Unity physics update broke all of Gang Beasts' physics; they rebuilt three times. | GB — MCV interview |
| P7 | **The expectation test.** If the model produces an outcome the player wouldn't expect, the model is wrong. A fresh heavyweight's lariat MUST devastate; a gassed dive MUST fall short. | HFF — Sakalauskas: make sure attempted things work "as expected by the player" (TheGamer, 2021) |

## Phase-mapped inputs

### Phase 0 — generalize the model

| ID | Input | Traced to |
|---|---|---|
| DI-01 | One combined condition read, not separate meters. The AI's "what can I afford" check and the outcome model should read a single exertion state (Bannon's `available(m)` already does this; keep it single). | CPW Condition coefficient (Health+Energy+Momentum combined) |
| DI-02 | The balance pendulum needs a rest attractor — a "brace" the body returns to — not just noise around zero. The pendulum's equilibrium is the stable state; teeter is deviation from it. | HFF bracing (player damps wobble on demand; the stable state is legible) |
| DI-03 | Cap botch-release impulses against animation speed. Ragdoll muscles strong enough to throw bodies off fast animations had to be massively reduced in a shipped game. | CPW changelog 0.19.2 (ragdoll muscle-strength cut) |
| DI-04 | Keep the model engine-agnostic (JS + native mirror, as LIFTPHYS does) and pin the Rapier version. | GB — Unity update broke all physics (MCV) |

### Phase 1 — Grapples

| ID | Input | Traced to |
|---|---|---|
| DI-05 | **Carry quality modulates the delivery.** A well-set hold delivers clean; a loose hold slips at the peak. The reposition flow (re-setting a hold) is where quality is set — put it under the model, as the plan already intends. | GB grip point: shoulder+hip best, chest/back lifts only to head height, limbs pivot |
| DI-06 | A live victim's resistance couples into the throw arc, not just the hoist. "You're not MEANT to be picking them up while they're awake" — the victim's state gates the whole move. | GB conscious-opponent rule + CPW resistance in the lift test |
| DI-07 | Aim stays live during the throw. Don't lock the delivery direction at move start; the throw arc should remain steerable while it plays. | CPW turn-during-grapple (suplex/body slam/Irish whip) |
| DI-08 | The grab has per-move vulnerable moments (grabbed before the lift, up high before the slam). Structure reversals around these windows — reversal itself stays on dodge per the owner veto; the *windows* are the transferable part. | CPW counter sweet spots |

### Phase 2 — Strikes

| ID | Input | Traced to |
|---|---|---|
| DI-09 | Strength scales strike damage AND force; tired men fall over and ragdoll more easily after a hit. The plan's impact-scaling already does the first half; add the second: the victim's fatigue raises their knockdown chance. | CPW stats (Strength; "more tired... more likely to fall over and ragdoll after receiving a hit") |
| DI-10 | Committed moves create vulnerability windows: a striking, diving or airborne body takes more damage. A diver mid-dive is more vulnerable — this also feeds Phase 4. | GB damage modifiers (wiki) |
| DI-11 | Every strike needs a readable contact tell. A move whose hit can't be felt reads as broken even when it works. A gassed arm punch still needs a legible contact (hitstop/camShake scaled, never absent). | GB kick ("hard to tell if it made contact") vs punch ("clear indications of when they hit") |

### Phase 3 — Running moves

| ID | Input | Traced to |
|---|---|---|
| DI-12 | Velocity at contact IS the damage, and the attacker shares the momentum risk. A gassed run is slower, so the spear is weaker — and a collapsed spear takes the attacker down WITH the victim, like a tethered fall. | GB throw mechanics (velocity transfers at release; late release drags the thrower off) |
| DI-13 | The run-up is the skill, not just a gate. Reward a well-judged run-up (full-speed spear through the man) rather than only punishing a bad one. | HFF Acrobat playstyle: momentum is the skill ceiling |

### Phase 4 — Dives

| ID | Input | Traced to |
|---|---|---|
| DI-14 | The climb and perch cost, and the springboard can be botched. A shipped wrestling game already charges energy for springboarding and botches it. | CPW changelog (springboard energy cost + botch; top-rope jump distance by weight/speed/condition) |
| DI-15 | Dive failure graduates: wobble → slip to the apron → full crash. Not binary. A gassed dive should usually degrade (short, under-rotated) rather than always catastrophically fail. | CPW graduated down states (stagger → sitting collapse → full ragdoll) |
| DI-16 | The fall must be seen coming. The perch teeter has to be legible before the slip — the player/AI reads the wobble and knows the risk. Never dump a man off the ropes with no warning. | HFF legibility (you can see WHY Bob falls) + CPW smooth teeter visuals |

### Phase 5 — Ground + submissions

| ID | Input | Traced to |
|---|---|---|
| DI-17 | The hold has a metabolic clock: the holder fatigues holding it, and the hold ends when the holder's energy runs out. This is the anti-stalemate design — the muscle model IS the clock. | CPW submissions (holder energy exhaustion ends the hold) + GB stalemate critique |
| DI-18 | Anti-mash discipline as a guardrail. Bannon is model-decided (no button reading), so this is not a mechanic — but any future input-reading mechanic needs a cap (CPW: max 8 presses/sec) and a decay (mashing lowers the chance). | CPW kickout cap + counter mashing decay |
| DI-19 | Escape via position, not just endurance. A victim who reaches the ropes escapes — position is a second escape axis alongside the effort contest. | CPW submission rope escape |

### Phase 6 — Pins

| ID | Input | Traced to |
|---|---|---|
| DI-20 | The pin must be robust to physics jitter. Slight ragdoll movement must not break a pinfall; the cover's stability is a model question, not physics noise. | CPW ragdoll-pinfair stabilization (changelog) |
| DI-21 | Cover quality is gated by the holder's energy: a gassed holder is a weak cover and an easy kickout. (The plan already has this via the escape-window sizing; CPW is the shipped precedent.) | CPW stats + pinfall behavior |

### Phase 7 — Transitions, getups, taunts

| ID | Input | Traced to |
|---|---|---|
| DI-22 | Getups: Hill rate on getup speed (as planned) AND a smooth blend back to animation — never a snap from ragdoll to pose. | CPW: "smoothly blended back to classical animation" |
| DI-23 | A post-getup stability window. A man who just got up should not be instantly re-downed by the same physics — a short grace where the pendulum is damped. A rested man always gets up clean; only a gassed man collapses on getup. | GB 4-second post-KO damage grace + CPW rested-guarantee on the roll |
| DI-24 | Taunts rest. Both floppy-family games treat the taunt/comeback beat as recovery, not cost. Supports the plan's default (taunts rest slightly). | GB comeback pillar (taunts exist for the comeback) + CPW taunts build Momentum |
| DI-25 | Slight fall steering (optional/future). A small player/AI force on a downed body to nudge the fall direction is a cheap agency win — but only after Phases 0–7 land. | CPW ragdoll steering (left stick applies small upper-body force) |

### Cross-cutting (plan open questions)

| ID | Input | Traced to |
|---|---|---|
| DI-26 | **Ship the botch-frequency knob (plan Q2), default conservative.** A shipped game had to dramatically lower its botch chance after launch because the computation was wrongly high. Botches must be rare enough to be drama, not routine. | CPW changelog 0.19.1 |
| DI-27 | Multiplicative-bias outcome structure with a floor and ceiling (never 0%, never 100%) is a sound template for model-decided outcomes — minus the timing-press part, which the owner veto excludes. | CPW counter formula (2% floor / 75% ceiling; bias product) |

## What Bannon deliberately does NOT take

| From | Don't take | Why |
|---|---|---|
| CPW | "NOPE" text callouts for botches | Presentation standard #101: no center-screen text; bodies/camera/commentary tell it |
| CPW | Dice in everything | Bannon's outcomes are deterministic model outputs, not random rolls |
| CPW | Timing-press counters | Owner veto (no timing minigame, no button reading) |
| CPW | Sluggish controls | The #1 player complaint; if a gassed move feels like input lag instead of exhaustion, it is wrong |
| GB | Grab stalemates | Fights with no forcing function stall at the edge; the muscle model is Bannon's forcing function |
| GB | Uniform bodies | No weight/strength differences at all; Bannon is the opposite |
| GB | Undiscoverable verbs | Lift-vs-hoist confusion; Bannon's moves are one-button plus physics |
| GB | Muffled feedback | A hit you can't feel reads as broken |
| GB | Chaos over skill | GB is "deliberately skewed not to hinge on skillful play"; Bannon wants skill, stats and fatigue to decide |
| HFF | Free failure | No health, no fall damage, instant respawn — Bannon is wrestling; failure must cost |
| HFF | The onboarding cliff | A core skill "every newcomer fails on the first try" is unacceptable for Bannon's one-button moves |
| HFF | Fine manual limb control | Tried, "really messy," reworked away; Bannon has none — keep it that way |
| HFF | Glitch launches | Arms stuck in walls, vibration launches; Bannon's substeps + caps are the defense |

## Unverified / open — honest list

- **CPW:** the exact lift formula (Strength vs. Weight) is described, never
  published; the v0.14.20 counter formula may have drifted by 0.19.3; ragdoll
  recovery durations are "depends on their Stats" with no numbers.
- **Gang Beasts:** exact grab-break forces, lift forces, body mass values were
  never published; non-KO get-up timing has no source; the November 2018 KO
  numbers carry the developer's own "some values have changed" caveat.
- **Human Fall Flat:** joint torques, grab force limits, body mass were never
  published; get-up mechanics are inferred from control lists, not stated.
- **None of the three games was played by the author of this study.** All feel
  claims rest on the cited public sources (manuals, developer interviews,
  wikis, reviews, forum posts) — never on play.
- **BROWSER-QUEUE: none.** Nothing in this study needed a live-browser check.
  Two wiki pages blocked direct fetch (curl 000 / HTTP 403) and were recovered
  in full via page-text fetch; see `verify-log.md`.
