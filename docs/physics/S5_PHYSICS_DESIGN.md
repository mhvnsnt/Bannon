# S5 Physics Design — One Coherent Physics Package

**Lane:** S5 physics wire-up (verify-and-complete), 2026-11-19.
**Branch:** `muse/s5-physics-wireup` (stacked on `muse/m5-physics-seam`, PR #130's branch — see §10).
**Sources (the spec — read in full, not re-researched):**
- S1 Neckbreaker / Ultra Violence Pro Wrestling deeper study — `lanes/study-s1/S1_NECKBREAKER_UVPW_DEEP.md` (48 findings, 32 wire-up specs)
- S2 Casual Pro Wrestling — `lanes/study-s2/S2_CASUAL_PRO_WRESTLING.md` (§18: 16-item list, 4 P0)
- S3 Human Fall Flat — `lanes/study-s3/S3_HUMAN_FALL_FLAT.md` (§5: 12-item spec W1–W12)
- S4 Gang Beasts — `lanes/study-s4/S4_GANG_BEASTS.md` (§16: 13-item spec W1–W13)

**What S5 is:** the findings of the four physics studies, wired into Bannon as ONE
package — ten native law headers, one native test file, four new UE components, the
resolver/match-manager/fighter/camera-director wiring that connects them, two data
JSONs, and this doc. It builds on M5's seam (PR #130) — it does not re-do it.

**How to read the numbers:** every constant in this package carries a provenance tag
(§6). CPW-published numbers are exact (the developer published them). GB-observed
numbers were read off the shipped game. HFF numbers are **[HFF-PROVISIONAL]** — they
come from a public decomp mirror, NOT re-verified against the sourced build's DLL
(the download is only 54% partial; S3 §6.1 is the re-verification follow-up). BANNON
TUNING numbers are ours where a source states a rule but no number. The tags are in
the code comments, not just here.

---

## 1. The one hard design problem — three architectures, one model

The three source games disagree about what a wrestler IS:

| Game | Model | What it means |
|---|---|---|
| Casual Pro Wrestling | Animation ↔ ragdoll **state switch** | Animated while conscious, ragdoll when incapacitated, blend back. Explicitly NOT active ragdoll. |
| Human Fall Flat | **Full active ragdoll**, always | No animation clips — forces/torques every step. |
| Gang Beasts | **Procedural physics animation** | Pose targets + torque alignment on a 21-rigidbody ragdoll, zero joint motors. |

Bannon's moves are animation-driven with physics on top (M5's seam already routes
DataTable moves through Lift/Struggle/Exertion/Balance gates). You cannot run three
body models at once. S5 resolves it by assigning each model to the layer where it
belongs — **one model, three layers, no competing architectures**:

```
                    ┌─────────────────────────────────────────────────┐
                    │  DECISION LAYER — BANNON_LIFTPHYS (M5's seam)   │
                    │  Lift / Struggle / Exertion / Balance gates.    │
                    │  Decides WHETHER a move/grab/lift goes, how it  │
                    │  goes, and what it costs (stamina/strength).    │
                    └──────────────────────┬──────────────────────────┘
                                           │ gates every layer below
        ┌──────────────────────────────────┼──────────────────────────────────┐
        ▼                                  ▼                                  ▼
┌───────────────────┐         ┌──────────────────────┐         ┌──────────────────────┐
│ MOVE EXECUTION    │         │ GRAB / CLIMB / LOOSE │         │ FLOPPINESS / STIFFNESS│
│ CPW STATE SWITCH  │         │ PLAY — HFF FORCE     │         │ GB TORQUE-AUTHORITY   │
│                   │         │ LAYER                │         │ DIAL                  │
│ Animated while    │         │ Weld grabs, lift-by- │         │ PDJoint::blend IS the │
│ conscious,        │         │ force, throws,       │         │ dial: full authority  │
│ ragdoll when      │         │ climbs. HFF supplies │         │ in posed move phases, │
│ incapacitated,    │         │ the force EXECUTION; │         │ near-zero during      │
│ blend back.       │         │ BANNON_LIFTPHYS is   │         │ sells/KO, ramping     │
│                   │         │ the decision layer   │         │ during recovery.      │
│ bannon_           │         │ HFF never had.       │         │                       │
│ stateswitch.h     │         │                      │         │ bannon_ragdoll.h PD   │
│                   │         │ bannon_grab.h        │         │ (kp 900 / kd 60) +    │
│                   │         │                      │         │ bannon_stateswitch.h  │
└───────────────────┘         └──────────────────────┘         └──────────────────────┘
```

### 1.1 Why this shape (and not the alternatives)

- **State-switch for move execution, not active ragdoll.** Bannon's moves are
  animation-driven: a suplex has a choreography (two bodies, timed poses, a landing
  spot). Full active ragdoll (HFF) has no choreography — it cannot play a suplex.
  CPW's switch is the only model of the three that keeps precise move execution AND
  ragdoll chaos in one body: the victim is animated until the move lands, then
  ragdolls; recovery blends back. The switch is what M5's seam already assumed (the
  seam routes moves; the switch decides what the body IS while they play).
- **HFF's force layer UNDER Bannon's decision layer, not instead of it.** HFF's grab
  never tires, never fails on weight, and has no strength stat — any body can lift
  any body forever. Copied straight, that would delete Bannon's whole lift game. So
  HFF supplies the force execution (the weld, the lift-by-force, the throw impulse)
  and BANNON_LIFTPHYS decides whether it happens: a grab the decision layer refused
  never forms; a lift the decision layer botched releases the weld into a fall. This
  is the decision layer HFF never had.
- **GB's torque-authority dial, not joint stiffness.** Gang Beasts has zero joint
  motors — floppiness comes from torque authority, not from softening joints.
  Bannon's PD controllers (`PDJoint`, kp 900 / kd 60) ARE the torque aligners, and
  the `blend` on each joint IS the dial: 1.0 = fully motored to animation, 0.0 =
  fully limp. The state switch drives the dial (full in posed phases, near-zero in
  sells/KO, ramping in recovery), so floppy-vs-stiff is one number per state, not a
  second stiffness system fighting the first.

### 1.2 The reconciled rules (the places the sources actually conflicted)

| Conflict | Resolution |
|---|---|
| Angular cap: HFF 10 rad/s vs GB 7 rad/s | **7 rad/s** (GB, stricter — the game closest to wrestling). HFF's 10 is noted as the looser ceiling it replaces. |
| KO trigger: HFF impact-impulse vs GB damage-spike | **Both triggers, one down state.** Either drops the wrestler to full ragdoll + releases grabs + starts the down timer. |
| GB spike scale: 40 damage on a 100-HP pool | Mapped to **poise** (100 pool, 2× impact), not HP (10000 pool — 40% would be impact 500, unreachable). Spike = impact 20, a finisher-level hit. |
| GB part multipliers (5/4/3/2) vs Bannon's zone table (head 1.5, core 1.0, proximal 0.85, distal 0.7) | GB's normalized to torso = 1.0 (head 1.25, limbs 0.75, hands 0.5) — ratios preserved. Bannon's zone table stays as the shockwave-routing table; unification is a future pass. |
| Rope: HFF rigidbody chain vs CPW verlet chain | **Verlet** is the native law (Bannon already has `UBannonVerletRopesComponent`); HFF's joint parameters are the tuning reference for the Chaos-side construction. |
| Submission mash vs the owner veto ("tap-out is organic, never a timing minigame") | The mash feeds **resistance** in the organic law (input energy, not a verdict). The law still decides the tap. |
| Counter formula: CPW's exact published formula | Ported **exactly** (2% floor, 75% ceiling, six biases). The only Bannon tuning is the weight-scaling curve for the energy test (CPW states the dependence, not the curve). |

---

## 2. Per-system model table

| System | Governing model | Native law | UE side | Source |
|---|---|---|---|---|
| Body / ragdoll fit | CPW Body Description | `bannon_body.h` | (editor tool follow-up) | S2 §3 |
| Condition / 3-stat | CPW coefficient | `bannon_condition.h` | (fighter momentum field follow-up) | S2 §4 |
| Counters | CPW formula (exact) | `bannon_counter.h` | (resolver hook follow-up) | S2 §9 |
| Kickout mash | CPW 0.15.2 system | `bannon_kickout.h` | (pin path hook follow-up) | S2 §11 |
| Botch gates | CPW skill/rope/springboard | `bannon_botch.h` | (resolver hook follow-up) | S2 §5 |
| Grab / lift / throw | HFF force layer under BANNON_LIFTPHYS | `bannon_grab.h` | (grapple-grip hook follow-up) | S3 §4.1/4.4/4.6, S4 §6/§7 |
| KO / velocity damage | HFF impulse + GB damage, one down state | `bannon_ko.h` | (ApplyImpact hook follow-up) | S3 §4.8, S4 §9/§10, S2 §6 |
| Ropes / over-the-top | CPW verlet + HFF construction params | `bannon_rope.h` | `UBannonVerletRopesComponent` (exists) | S3 §4.10, S2 §12 |
| Safety governors | HFF + GB global settings | `bannon_safety.h` | Project settings (targets in the header) | S3 §3, S4 §3 |
| State switch / torque dial | CPW switch + GB dial | `bannon_stateswitch.h` | `UBannonRagdollComponent` (exists) | S2 §2, S4 §4.4/§12, S3 §4.6/4.7 |
| Combat graph | Neckbreaker graph (phased) | — | `UBannonCombatGraph` (new) | S1 §4.12 |
| Pre-match Shot Caller | UVPW pre-match form | M5's native queue (reused) | `UBannonPreMatchSpotCaller` (new) | S1 §1 |
| Ghoul system | UVPW Ghoul | — | `UBannonGhoulMeter` + `UBannonGhoulFeed` (new) | S1 §2 |

---

## 3. The native laws

### 3.1 Body Description — `bannon_body.h` (S2 §3, MIT CCCP numbers)

One body data model drives the ragdoll, the IK, the grapple range, and the lift
physics. 15 parts (1:1 with Bannon's 15-joint rig), mass = volume × per-part
density (CPW's MIT-licensed CCCP density table), 146 named POI anchors (S2 §3.3's
prose expands to 146 — the count is kept honest rather than inventing a name),
reach = upper arm + lower arm + hand→index-tip, height = HeadTop.y, core = between
thoracic-spine and stomach POIs. Grapple range = 93.5% of combined reach within a
120° cone (S2 §8.1); grappling is collision-based (the hand POIs are the hit test).
The 64-scanner body-fit editor tool is a follow-up; the header defines the contract
it must fill (`BodyDescription::fromScan` shape — part volumes, segment lengths,
POI positions).

### 3.2 Condition — `bannon_condition.h` (S2 §4)

Three in-match stats feed ONE coefficient that every roll reads. Health (never
replenishes), Energy (Bannon's Stamina, 0..1 fractions), Momentum (−1..+1, new
per-fighter value — the UE field is follow-up). Weights per scenario are BANNON
TUNING (CPW's are in the unrecovered files): counters lean on Energy (0.25/0.50/0.25),
kickouts on Health (0.45/0.35/0.20), botches on Health+Energy (0.35/0.45/0.20).
Momentum events (strike +0.06, move +0.10, taunt +0.08, counter +0.12, botch −0.15,
all × (0.5 + Charisma)), decay 0.02/s at average Charisma, high momentum raises
effective Skill (+0.10 at full). Energy regen multiplier shapes Bannon's existing
RegenStamina (12/s active, 30/s idle) by Health/Momentum/resting/ragdolling. Energy
gates: dodge 0.10, drag 0.15, slide 0.10. Dizziness: weak damage cannot dizzy and
never touches the timer; heavy damage adds 25% of the remaining time, capped at a
reset.

### 3.3 Counter formula — `bannon_counter.h` (S2 §9, CPW-published exact)

```
P(Success) = 2/100 + 73/100 × P(Timing) × P(Mashing) × P(Skill) × P(Momentum) × P(Dizzy) × P(AI)
  P(Timing)   = e^(−32 t²)            t = seconds from the sweet spot (σ ≈ 0.125 s)
  P(Mashing)  = (9/10)^(m−1)          mashing is PENALIZED; ≥1/4 s between presses resets m
  P(Skill)    = 3/4 + 1/4 × S         S = effective skill (momentum-adjusted)
  P(Momentum) = 1/2 + 1/2 × min(M_you / (M_opp + 1/8), 1)
  P(Dizzy)    = 3/4 if dizzy, else 1
  P(AI)       = 1 for humans; the AI Counters slider for AI
```
Bounds: 2% floor, 75% ceiling. The energy test runs first (counters cost Energy;
weight scaling is BANNON TUNING: twice your weight costs twice the base). Irish Whip
from a lock-up: +0.10, capped at 75%. AI timing error ~ N(0, 0.2 s). Chain wrestling
(S2 §8.3): timed-press window width from Condition + skill (0.15 + 0.45×C + 0.25×S,
clamped 0.10–0.85, BANNON TUNING).

### 3.4 Kickout mash — `bannon_kickout.h` (S2 §11)

One shared system for pins, submissions, and mounts. Max 8 taps/s (faster mashing
is ignored). Presses needed = round(24 − 18×Condition): fresh 6, half 15, wrecked
24 (BANNON TUNING curve — CPW's is unrecovered). Pins/mounts: the mash fills a
kickout reserve (+0.30 max) that feeds the EXISTING `pinKickout` law (the burst
stays kinetic; the mash is how the player earns it). No mash = the bare law (pins
default to just last). Submissions: the mash feeds resistance (+0.25 max) in the
organic `submissionStep` — the law still decides the tap. Rope break at 0.60 m,
holder exhaustion below 0.02 energy. No pins at full health.

### 3.5 Botch gates — `bannon_botch.h` (S2 §5)

The lift half already exists (BANNON_LIFTPHYS outcomes); this adds the non-lift
gates. Skill gate: `RequiredTechnicalSkill` (the move row already carries it)
against effective skill — shortfall × 0.5 slope, capped at 25% (CPW's 0.19.1 lesson:
botches stay rare). Rope-run botch (cap 0.35) and springboard botch (cap 0.40),
both scaling with Energy below the 0.25 floor. A botch is all-ragdoll for everyone
involved + a momentum loss, named the "NOPE" moment (presented diegetically — the
crowd groans, the commentary notes it — not a giant popup).

### 3.6 Weld grab + lift-by-force — `bannon_grab.h` (S3 §4.1/4.4/4.6, S4 §6/§7)

The weld: all 6 DOF locked, break force 20,000 N [HFF-PROVISIONAL] (GB's 15,000 is
the tune-down candidate). Over-extension auto-release at 2.45 m. Contact range
0.5 m. The anti-mat rule (dot 0.7 static / 0.4 rigidbody, depth 0.2 / 0.05 m) keeps
"grab" from becoming "glue yourself to the mat"; humans are exempt. Re-grab delay
0.1 + 0.14×|pitch|/80 s. Grab drains 5/20/50 per s (S4-INFERRED). Lift-by-force:
push 200 N / lift 500 N [HFF-PROVISIONAL], mass factor 0.5 + 0.5×mass/100, 1 m
half-distance falloff, 50/50 reaction on hand and chest (the physical source of the
teeter). Throw = release velocity + impulse (dv = J/m). All HFF numbers provisional.

### 3.7 KO — `bannon_ko.h` (S3 §4.8, S4 §9/§10, S2 §6)

Velocity damage: max(0, v − 1.0) × striker × part × type × 1.5 (k pins the 5 m/s
chest punch to the reference hit, damage 6). Part multipliers normalized (head 1.25,
torso 1.0, limbs 0.75, hands 0.5); type multipliers (diving headbutt 2.0, diving
kick 1.8, kick 0.9). Impulse-KO window: two-frame max, threshold 30
[HFF-PROVISIONAL], head ×2 / torso ×1 / limbs ×0, 3 s grab block on KO. Two-trigger
down system: poise 0 (accumulated) OR a single-frame spike (> 40 poise damage =
impact 20). Down time: 3 s first KO, +1 s per recent KO, cap 6 s, decay 0.1/s while
awake (60 s to reset). Mash-to-wake (up to 2× tick rate). Post-wake: 2 s hard
invulnerability + 2 s fading reduction. Recovery ramps: tonus over 1 s, lift over
3 s [HFF-PROVISIONAL durations].

### 3.8 Rope — `bannon_rope.h` (S3 §4.10, S2 §12)

Verlet chain: 10 segments, 8 constraint iterations, tension slack 0.98 (rest
slightly shorter than the span, so a ring rope hangs nearly straight and snaps
back). HFF construction params as the Chaos-side tuning reference (20 kg segments,
±20° joints, springs 100/10, drive 50, projection 0.02 m — all [HFF-PROVISIONAL]).
Over-the-top detection: torso core vs the top-rope plane (accounting for sag),
confirmed on the fall-over animation, 0.25 s debounce while ragdolling on the
apron. Rope-hold-on (0.25 + 0.45 Block) / corner-stop (0.30 + 0.40 Block) chances
(BANNON TUNING).

### 3.9 Safety governors — `bannon_safety.h` (S3 §3, S4 §3)

Angular cap 7 rad/s (the reconciled choice). Velocity-delta clamp 1000 m/s²
(per-step budget scales with dt; reversals exempt — a bounce is not an explosion).
NaN/huge-force rejection (force² > 2.5e11, torque² > 1e10). Global baseline as
tuning targets for the UE/Chaos project settings: gravity scale 2×, solver 8/5,
sleep 0.01, bounce 2.0 m/s, depenetration 10, segment suppressor 100 m/s (a
backstop that should never fire — Bannon's 3.8 m/s body cap governs).

### 3.10 State switch — `bannon_stateswitch.h` (S2 §2, S4 §4.4/§12, S3 §4.6/4.7)

The reconciliation header. States: Animated / Selling / Ragdoll / Recovering.
Torque authority per state (Animated 1.0, Ragdoll 0.0, Selling from the impact
curve, Recovering ramping). Recovery time from Condition: 6 − 4.5×C (1.5 s fresh,
6 s wrecked). The recovery ramp shapes authority with the HFF tonus ramp (fast
feet, slow steadying). Grabbed-body tonus: 0.2 + 0.8×avg(stamina, poise) — a
gassed victim goes limp in the hold; the inverse is the `resist` term in
BANNON_LIFTPHYS. Fall-height ragdoll threshold 1.5 m. Ragdoll-as-weapon gate:
1.0 m/s AND 50 kg·m/s. Ragdoll steering 30 N. Roll-out: 4 s lying = guaranteed,
requires Energy.

---

## 4. The UE structural work

### 4.1 Combat graph — `UBannonCombatGraph` (S1 §4.12, Phase 1)

Content-driven graph: nodes are situations (with an optional MoveId), edges are
transitions gated on the three-input signature (intent gameplay tag + instigator
state + target state, both states reusing `EBannonOpponentState`), plus an
optional Condition gate. Context tags are the entry points; the graph is
GAS-coupled (the intent tag comes from the input/ability layer). The resolver's
`ResolveViaGraph` consults the graph first and falls back to the typed entries
when it has no answer. Phase 2 moves the typed entries' routing into graph data;
Phase 3 removes the typed entries (the graph owns all routing, including the
counter graph and the chain-wrestling graph). The node/edge tables are editable in
the editor; a DataTable import is Phase 2.

### 4.2 Pre-match Shot Caller — `UBannonPreMatchSpotCaller` (S1 §1)

The UI/flow + data side that meets M5's native planned-spot queue (it does NOT
rebuild the queue). Set-piece catalog (`DT_BannonSetPieces`, 6 entries in
`assets/data/prematch/set_pieces.json` — incl. the 4-stacked-tables set piece and
the six-table scaffolding max, S1 §4.27). Call-out flow: `BeginCallOut` →
`PickSetPiece` (3 per side; 1P = player picks + AI agrees) → `ConfirmPicks` (the
agreed 3 into the tracker). Shared match-points pool fed by the resolver (Flow
events 1×ImpactMult, weapon hits 5, big bumps 8×ImpactMult — BANNON TUNING).
Threshold unlock per slot (the set piece's Cost); on unlock the set piece spawns
at its pre-defined placement (Blueprint `SpawnSetPiece`, during a camera cut via
the director's off-screen swap window) and its steps are `PlanSpot`ted into M5's
queue. Three-slot tracker: Pending → Armed → Hit | Missed (matched by steps when
the Shot Caller calls the spot). Hit pays the promoter bonus through the existing
GAS path (the Shot Caller ability, the same 10 s ×1.10 window — it benefits BOTH
fighters), tagged `Bannon.ShotCaller.PreMatchSpot`. The UMG widget is Blueprint
work (not in this PR); the component exposes the contract (see the header).

### 4.3 Ghoul system — `UBannonGhoulMeter` + `UBannonGhoulFeed` (S1 §2)

Per-fighter components (the FlowScorer pattern). Meter 0–100, no decay: weapon
hit +8, weapon spot +20, feed tick +2/s (BANNON TUNING — S1 gives no numbers).
Three finisher slots, pose-gated via `RequiredOpponentState`, meter cost 100,
meter resets to 0. Templates in `assets/data/ghoul/ghoul_finishers.json` (Weed
Whacker, Kenzans, Needles — each its own named move; per-wrestler assignment is
follow-up). A finisher plays the cinematic close camera on the VICTIM (the level
Blueprint binds `OnGhoulFinisher` to the camera director's `TriggerCloseUp`) and
leaves a lingering status effect (DoT + weakened, ~15–25 s tunable) that NEVER ends
the match (the bleed clamps at 1 HP). The feed is its own component (S1 §2.3): a
mode with its own lifecycle — lockup → rear hold → headlock, 3 s per stage, with
context spots read from nearby environment features (level-placed anchors).

### 4.4 What the wiring touches

- **Resolver** (`BannonCombatResolver.h/.cpp`): `CombatGraph` + `PreMatchSpotCaller`
  pointers (auto-found on BeginPlay), `ResolveViaGraph`, Ghoul meter feed on weapon
  hits, match-points feed on Flow events / weapon hits / dives.
- **Match manager**: creates the graph + pre-match caller, wires them into the
  resolver and the Shot Caller, resets them on match start, binds `OnSetPieceHit`
  to the GAS ability (the promoter bonus).
- **Fighter**: Ghoul meter + feed per fighter (created in the constructor, reset in
  BeginPlay).
- **Camera director**: `TriggerCloseUp(AActor*, Duration)` + the off-screen swap
  window (`BeginOffScreenSwap` / `EndOffScreenSwap`) — a general director service,
  not a Ghoul-only trick.
- **Gameplay tags**: `Bannon.Ghoul.*` (MeterFull, Finisher, Feed, LingeringEffect)
  + `Bannon.ShotCaller.PreMatchSpot`.
- **Rules wrapper**: `Rules_bannon_physics_s5.cpp` — one TU including all ten new
  native headers (the laws cross-include, so one TU is the honest compile check).

---

## 5. Numbers provenance

| Number | Value | Provenance | Source |
|---|---|---|---|
| Counter formula (all six biases, 2%/75% bounds) | exact | **CPW-published** (developer's manual) | S2 §9 |
| Counter timing σ ≈ 0.125 s; mash window 0.25 s; AI σ 0.2 s | exact | **CPW-published** | S2 §9 |
| Body densities (15-part table) | exact | **CPW MIT CCCP code** | S2 §3.2 |
| POI count 146 named (CPW says 147 — one name elided in prose) | honest | **CPW MIT CCCP code** | S2 §3.3 |
| Grapple range 93.5% of combined reach, 120° cone | exact | **CPW-published** (0.14.9) | S2 §8.1 |
| Kickout max 8 taps/s | exact | **CPW-published** (0.15.2) | S2 §11 |
| Angular cap 7 rad/s | observed | **GB-observed** (PhysicsManager) | S4 §3 |
| Gravity −20 m/s², 50 Hz, solver 8/5, sleep 0.01, bounce 2.0 | observed | **GB-observed** | S4 §3 |
| Velocity damage min 1.0 m/s; part ratios 5/4/3/2 | observed | **GB-observed** | S4 §9 |
| KO: spike > 40, +1 s per KO (cap 6 s), decay 0.1/s | observed | **GB-observed** (community + code) | S4 §10 |
| Grab break ~15,000; stamina drains 5/20/50 per s | inferred | **GB-INFERRED** (one mulss / enum) | S4 §6 |
| Weld break 20,000 N; over-extension 2.45 m; re-grab delay; anti-mat gates; lift 200/500 N; KO impulse 30; angular cap 10; velocity-delta clamp 1000 m/s²; NaN thresholds; rope 10×20 kg, ±20° | provisional | **[HFF-PROVISIONAL]** (decomp mirror, S3 §6.1 re-verification pending) | S3 §3–§4 |
| Condition weights per scenario; momentum deltas; energy gates; dizziness durations; kickout presses curve; chain-window widths; botch slopes/caps; rope-hold-on/corner-stop chances; recovery-time curve; ghoul gains; set-piece costs; match-points rates | tuning | **BANNON TUNING** (source states the rule, not the number) | S2 §19 / S1 |
| Velocity-damage k = 1.5 (pins 5 m/s chest punch to the reference hit) | tuning | **BANNON TUNING** (calibration, not a source number) | §3.7 |

## 6. Worked examples (the test pins)

All values below are asserted by `native/tests/test_s5_physics.cpp` (see §8 for
how they were verified — the tests are written, not run).

**Counter** (CPW formula): perfect press, everything right → **0.75** (the ceiling).
Everything wrong (t = 1.0 s, 5 mashes, no skill, no momentum, dizzy) → **0.02**
(the floor). Mid example (t = 0.1 s, 2 mashes, skill 0.5, momentum 0.5/0.5, dizzy)
→ **0.30178**. Near-perfect (t = 0.05 s, everything else perfect) → **0.69387**.
Timing bias at t = 0.125 s → 0.60653. Mash bias at m = 3 → 0.81. Momentum bias
1 vs 1 → 0.94444.

**Condition** (counter weights 0.25/0.50/0.25): fresh (1, 1, 0.5) → **0.875**.
Wrecked-hot (0.2, 0.1, 0.9) → **0.325**. Wrecked-cold (0.2, 0.1, 0.1) → **0.125**.
High momentum alleviates low health/tiredness — that is the point of the
coefficient.

**Kickout presses** (round(24 − 18×C)): C = 1 → **6**; C = 0.5 → **15**; C = 0 →
**24**; C = 0.875 → **8**. 20 taps at 0.1 s intervals register only 10 (the 0.125 s
minimum drops every other one). A gassed wrestler (reserve 0.10) cannot kick out
bare (need 0.18) but a full mash lifts the reserve to 0.40 and escapes with a
1.52 m/s burst.

**Body mass** (reference body): hips **20.5765 kg**, total **57.5902 kg**, reach
**0.77 m**, height **1.82 m**, core at y = 1.25 m. Grapple range for two 0.77 m
reaches: **1.4399 m**. (The total is low vs a real heavyweight — the CPW density
table is tuned to CPW's reference body; the body-scan pass calibrates it against
real scanned wrestlers before it drives gameplay masses. The LAW is what is pinned.)

**Velocity damage**: 5 m/s chest punch → **6.0** (the reference hit). 5 m/s to the
head → 7.5. 8 m/s diving headbutt to the head → **26.25**. 0.8 m/s → 0 (below the
floor).

**Impulse KO**: frames of 20 then 15 → 35 > 30 → **KO**. Frames of 20, 0, 15 → the
window slides → **no KO**. A 16-impulse hit to the head (×2) → 32 → KO. Any hit to
a limb (×0) → never a KO.

**Down time**: 1st KO **3 s**, 2nd **4 s**, 3rd **5 s**, 4th+ **6 s** (cap). 60 s
awake fully resets the escalation. Full mash wakes a 3 s KO in **2 s**. Post-wake:
0 damage for 2 s, fading back to full over the next 2 s.

**Grab**: re-grab delay at 0° pitch → 0.10 s; 40° → 0.17 s; 80° → 0.24 s.
Lift on a 100 kg body at point blank, looking up: push **200 N**, lift **500 N**.
On a 50 kg body at 1 m, half-looking up: push 75 N, lift 93.75 N.

**Rope**: a taut 6 m rope (rest 5.88 m) holds its length within 0.5% and sags
< 0.05 m; a slack rope (rest 6.5 m) sags > 0.1 m and holds its rest length within
1%. Over-the-top needs 0.25 s past the plane (or the fall-over animation + the
window).

**Safety**: angular clamp 20 → 7 rad/s. Velocity-delta clamp at 120 Hz: a 50 m/s
jump is cut to **8.3333 m/s** in one step; a reversal (−10 from +10) passes through
(a bounce, not an explosion). 1e6 N force rejected; 1e5 N passes. NaN rejected.

**State switch**: authority 1.0 animated / 0.0 ragdoll / 0.3525 selling (damage 6).
Recovery: 1.5 s fresh, 6 s wrecked. Half-way through a 1.5 s recovery the authority
is **0.4375** (wobbly, finding its feet). Grabbed tonus: 1.0 fresh, 0.2 gassed.

**Ghoul meter example**: 5 weapon hits (8 each) + 10 s of feed (2/s) = **60** —
a wrestler who works weapons all match fills the meter in roughly a match.

## 7. Wiring map

```
Match start (ABannonMatchManager::BeginPlay)
  ShotCaller->ResetForMatch() / Crowd / CombatResolver / MoveExecutionPhysics
  CombatGraph->ResetForMatch() / PreMatchSpotCaller->ResetForMatch()
  Fighter BeginPlay: FlowScorer / GhoulMeter / GhoulFeed ->ResetForMatch()

Pre-match (UMG widget -> UBannonPreMatchSpotCaller)
  BeginCallOut -> PickSetPiece x3/side -> ConfirmPicks(agreed 3)
  -> 3 tracker slots (Pending)

During the match (UBannonCombatResolver)
  ResolveViaGraph(Query) -> CombatGraph->Resolve -> MoveID -> ExecuteWiredMove
  ResolveWeaponHit -> GhoulMeter->ReportWeaponHit (+8)
                   -> PreMatchSpotCaller->ReportWeaponHit (+5 pool)
  ResolveDive      -> PreMatchSpotCaller->ReportBigBump (+8 x ImpactMult)
  ReportFlowInput  -> FlowScorer->ReportInput
                   -> PreMatchSpotCaller->ReportFlowEvent (+1 x ImpactMult)
  pool >= slot threshold -> SpawnSetPiece (Blueprint, camera cut)
                         -> ShotCaller->PlanSpot(steps) [M5's queue]
                         -> slot Armed
  spot completes -> slot Hit -> OnSetPieceHit -> GAS ability (promoter bonus)
  spot breaks    -> slot Missed

Ghoul finisher (UBannonGhoulMeter)
  ExecuteFinisher(slot, victim, victimState)
    pose gate (RequiredOpponentState) + meter >= 100
    -> meter reset to 0
    -> victim meter ApplyLingeringEffect (DoT + weakened, bleed clamps at 1 HP)
    -> OnGhoulFinisher(MoveId, victim)
       -> caller plays the move
       -> level Blueprint: CameraDirector->TriggerCloseUp(victim, 2.5s)

Feed (UBannonGhoulFeed)
  StartFeed(victim) -> lockup -> rear hold -> headlock (3 s/stage)
    -> GhoulMeter->AddMeter(2/s, FeedTick)
    -> FindContextSpot() from level-placed feature anchors
```

## 8. Test status — WRITTEN, NOT RUN

`native/tests/test_s5_physics.cpp` (10 check groups, one per law, following the
`test_m5_physics_seam.cpp` pattern — `printf` `[ok]`/`[FAIL]`, fails counter,
return 1 on failure) is wired into `native/CMakeLists.txt` as the 21st ctest
target (`s5_physics`). **It has NOT been compiled or run**: this sandbox blocks
building cloned-repo content (the same execution-risk block M5 hit), so the
expected values were verified by hand-recomputation against the headers instead
(every pinned value in §6 was recomputed from the code as written — including two
real bugs caught that way: the KO down-time base and the state-switch recovery
timing). **Run target: the Oracle VM** (direct internet, a real toolchain) — run
`ctest -R s5_physics` there. The UE side is structural only (no toolchain in the
sandbox); first real UE compile is the UE5/Lyra build program's job.

## 9. What is still missing (follow-ups, not gaps in this PR)

- **HFF re-verification** (S3 §6.1): every [HFF-PROVISIONAL] constant needs
  re-checking against the completed download (blocked on the disk freeze — the
  download is 54% partial and the Oracle VM disk is at 96%).
- **CPW unrecovered values** (S2 §19): ragdoll muscle strengths, exact energy-cost
  tables, Condition weights per scenario, lift formula constants, dizziness
  durations, friction coefficients, rope-sim parameters, kickout presses curve,
  chain-window widths, AI weights. BANNON TUNING numbers stand in, marked as such.
- **GB unrecovered values** (S4 §17.1): the exact damage formula (per-type
  fractions), liftStrength/groundSpeed/runForce runtime values; grab break and
  stamina drains are INFERRED.
- **UE resolver hooks for the native laws**: the counter formula, kickout mash,
  botch gates, velocity damage, and KO triggers are native laws with UE call sites
  still to wire (the resolver's typed entries are the natural homes — Phase 2).
- **Per-fighter Momentum** (the Condition model's third stat): the native law
  exists; the UE fighter field + resolver feed is a later lane.
- **64-scanner body-fit editor tool**: the native header defines the contract it
  must fill.
- **Combat graph Phases 2–3** (§4.1): typed-entry routing into graph data, then the
  counter/chain graphs; DataTable import for nodes/edges.
- **Pre-match UMG widget**: the component exposes the contract; the widget is
  Blueprint work.
- **Ghoul finisher per-wrestler assignment + animations**: the JSON entries are
  templates; each finisher needs a wrestler, a real animation, and a side-by-side
  review (Mars's move rule).
- **Ghoul weakened multiplier in the resolver**: `GetWeakenedMultiplier` is live on
  the meter; the resolver reading it when scaling damage is Phase 2.
- **Rope**: the native law is the parameter/tuning home for the existing
  `UBannonVerletRopesComponent` — the component's own parameters are not yet driven
  from it.
- **Body-scan calibration**: the CPW density table is tuned to CPW's reference body;
  calibrate against real scanned wrestlers before it drives gameplay masses.

## 10. Branch note

This branch is stacked on `muse/m5-physics-seam` (PR #130's branch, head
`0a3ab68a`), NOT on main — because M5's seam + W5's resolver do not exist on main
yet. The PR's base is `muse/m5-physics-seam`, retargetable to main after #117 and
#130 merge. Same deviation M5 made, same reason.

---

## Diagrams

- `s5_physics_architecture.svg` / `.png` — the reconciled model (§1): decision
  layer on top, state-switch / force-layer / torque-dial below, with the source
  game each layer comes from.
- `s5_physics_formulas.svg` / `.png` — the counter formula, kickout presses curve,
  and Condition coefficient with the worked example values from §6.
