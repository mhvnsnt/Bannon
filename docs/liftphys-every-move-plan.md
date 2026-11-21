# BANNON_LIFTPHYS → every move: extension plan (Mars's directive, 2026-11-19 ~18:02)

Mars: the lift/struggle/exertion physics must apply to EVERY move, "not just in the
suplex but in every move." The authored animation stays (the game moves are the
choreography); the physics perturbs and decides on top, the way the physics teeter
already layers over the sine teeter in poseGrab. This is the next physics step AFTER
the current upgrade work (hosting lane still running; playable link first).

## 1. Where the model is today (grounded in BANNON_v150.html, integration head 6eec7cde)

The LIFTPHYS brick (lines ~46905–47192) is one model with four parts:

- **Muscle fatigue — Xia/Frey-Law three-compartment model** (`fatigueStep`): MA
  (activated) / MR (resting) / MF (fatigued), compartments sum to 1. Target load TL
  drives activation; fatigue accumulates at F=0.00970×TC, recovers at R=0.00091×TC.
  Per-fighter state `f._exert` persists for the WHOLE MATCH; when not lifting it
  recovers (`fatigueStep(m, 0, dt)` in the update wrapper). Stamina drains in
  proportion to activation (`LP.drainPerSec = 16` × MA) — the gas tank and the
  muscle model are already one system.
- **Hill force–velocity hoist** (`hillRate`): load L<1 lifts at a rate that falls as
  load rises (HILL_K=0.25, L_REF=0.60); L≥1 sinks at −1.6×(L−1), capped −1.5.
- **PD balance pendulum** on the support polygon: two axes (th fore-aft, ph lateral),
  foot/stance half-widths, KP=2.2/KD=1.4, driven by victim resistance + noise; the
  teeter ratio decides the crash outcome. The physics teeter LAYERS over the sine
  teeter in poseGrab — never instead of it.
- **Outcomes** (OUT): hoisting / clean / struggle / dropped / collapse / crash /
  stall, with `botchRelease` impulses + damage + stamina costs per botch kind
  (mirrors native `bannon_weapon.h`). `BANNON_LIFT_CHECK` now defers to the model
  (old verdict still recorded in `LP.gates`). Stats in `LP.stats`, per-lift records
  in `LP.log` (200 cap).

**Scope today: lifts only.** The only hook is the `Fighter.prototype.update`
wrapper: engage when `grappling && grappleStage 2/3`, step while the sim lives,
`grappleAdvance` gated until `s.reached`, `whenHoisted` carry gate in
`execGrappleMove`. `_exert` appears NOWHERE else in the engine (verified by grep).
Everything else spends stamina through flat numbers (strike −7/−9, grapple stage
−10, failed lift −30, grip drain 8/s) or linear stamina scaling (`stamF` in
poseAttack: speed 0.35–1.0; dive `stamF` ~0.55–1.0; "Dynamic Speed Scaling" note:
fatigue scales attack speed to 35%, throw delivery to 50%).

**What the extension rides on (already true):**
- The move universe: 180 catalog moves in `assets/moves/bannon_move_library.json`
  (grapples 67, strikes 32, dives 26, submissions 23, ground 15, pins 9, taunts 8)
  + 12 positions in `POSITION_TAXONOMY` (7 live: STAND_FRONT, STAND_REAR,
  GROUND_HEAD/SIDE/FEET, TOP_ROPE, RUNNING; 5 partial: CORNER_FACING,
  ROPE_REBOUND, APRON, MID_ROPE, SPRINGBOARD).
- One choke point per family: grapples → `execGrappleMove` → poseGrab stages
  (1 tie-up, 2 hoist, 3 carry) → `grappleDeliver` → poseDeliver (types
  toss/german/vsuplex/spike/drop/thrust + mocap deliveries); strikes → poseAttack
  (windup/strike/recover phases) → `registerHit`/`juggleHit`; dives → poseDive
  (fully procedural today; Frog Splash clip is data-only); running → RUNNING
  position + momentum; submissions → GROUND_CHOKE states ['grab','deliver'] but
  NO dedicated hold mechanic (pin/sub minigames are recorded todo).
- The AKI brick already routes clips as position targets with Rapier motors chasing
  them — the exertion layer perturbs the SAME progress/timing variables the clips
  drive, so clip-driven moves get physics for free once the hooks exist.
- Research + proof pattern exist: `docs/STRUGGLE_LIFT_RESEARCH.md`,
  `tools/harness/lift_model_parity.cjs` (JS↔native parity),
  `tools/harness/lift_truth.cjs` (in-game proof),
  `docs/evidence/struggle_botch_lifts_2026-11-19/`.

**Standing constraints (do not relitigate):** no timing minigame, no button reading
(owner veto from the lift work); authored animation stays; bricks only, never
refactor the 4 MB file; mirror every engine edit to BANNON_v150.src.html;
#101 presentation standard (botch/struggle calls through announce() →
BANNON_PRESENT, lower-third only); repo laws (no-sparse-commit, gitleaks, no
merge to main without Mars's confirmation).

## 2. Core design: from "lift sim" to "exertion sim" (Phase 0)

The lift model is already 80% generic — it just has lift-shaped inputs. Phase 0
generalizes it WITHOUT changing any lift behavior (the lift is the regression
baseline):

1. **One effort, any move.** Every move becomes an effort with a profile:
   `{ load, dur, balance, resist }` — load = how much of the body it taxes
   (fraction of max voluntary force, same TL units as the hoist), dur = authored
   duration the Hill rate stretches, balance = how much the PD pendulum matters
   (0 for a planted jab, high for a top-rope perch or a throw arc), resist = how
   much the victim's resistance couples in (0 for strikes on a downed man, high
   for a live grapple). Profiles come from a small PER-FAMILY table + the
   catalog's existing fields (power, from, style) — NOT 180 hand-authored rows.
2. **Generalize `MODEL.step`.** The hoist-height `h` becomes per-move `progress`
   (0→1 over the move's authored window). The Hill rate governs how fast progress
   advances; the pendulum governs balance during the move; the outcome ladder
   generalizes to clean / struggle / botched, with botch flavors per family
   (see §3). `fatigueStep` is already move-agnostic — it just needs to be CALLED
   by every effort instead of only by lifts.
3. **Fatigue carries over — it already does; now everything feeds it.** `_exert`
   persists match-long and recovers at R during rest. The change: strikes,
   throws, dives, holds all drive MA during effort (at their TL) and the stamina
   drain (`drainPerSec × MA`) applies to all efforts, replacing the flat
   −7/−9/−10/−30 numbers with one system. The stamina bar becomes the visible
   face of the muscle model instead of a second, dumber system.
4. **Hook points, one per family** (additive wrappers in the brick style, each
   falling straight through when disabled): engage at move start, step per frame
   at 1/120 substeps (same accumulator pattern as `stepLift`), end at move
   resolution. `LP.stats`/`LP.log` gain a per-family split so a match report
   shows exertion outcomes by move family.
5. **Verification pattern per phase** (copy the lift proof): model-parity harness
   (extend `lift_model_parity.cjs` or add `exert_parity.cjs`), in-game truth
   harness per family (scripted matches: fresh vs gassed, light vs heavy
   victim), eyes on frames, and the lift suite re-run as the no-regression gate.
   Native twin: the research doc says native `bannon_solvers.h` /
   `bannon_grapple.h` / `bannon_weapon.h` mirror the web model number for
   number — each phase mirrors there too, OR records an explicit deferral
   (verify the native files' current state first; they were not in the
   coordinator's sparse checkout).

## 3. Move by move (phases 1–7)

### Phase 1 — Grapples: finish the family (67 moves)
The hoist is done; the REST of the grapple is not.
- **Delivery (poseDeliver / grappleDeliver).** The throw itself is still on a
  fixed clock (`actDur` 0.66 s or the clip's duration). Put the delivery under
  the model: Hill rate stretches the throw window when the lifter is gassed
  (a tired suplex grinds over the top instead of snapping); the pendulum runs
  through the throw arc (a teetering lifter can lose the throw mid-arc);
  botch-at-delivery = dropped mid-throw (victim slips out at the peak),
  collapse (legs give on the drive), crash (both go down). Damage/impulse at
  `_releaseSlam` scale with the delivery's achieved force, not the catalog
  number alone.
- **Instant moves (Stunner / Cutter / RKO / neckbreaker / bulldog / snapmare /
  reverse DDT — `isInstantMove`).** These BYPASS LIFTPHYS entirely today
  (no carry → no hoist → no sim). They still cost exertion: a gassed man hits
  a slow, weak snap or botches it (slips off the shoulders, lands wrong, takes
  the bump himself). Effort profile: short dur, moderate load, low balance
  except bulldog-family (running + elevation = balance matters).
- **Reposition flow** (execGrappleMove path (b): already in a different carry,
  re-set the hold on a fixed 0.42 s clock). Put the transition under the model
  — re-setting a hold on a struggling heavyweight is exactly a struggle-lift
  moment.
- **Already-grappling fast path** (path (a): deliver straight away). Keep the
  fast path, but the delivery still runs the Phase-1 delivery model.

### Phase 2 — Strikes (32 strikes + ground strikes; poseAttack → registerHit)
- **Cost per strike** scaled by power/limb/traj: a jab is cheap, a spinning
  heel kick / jumping knee / overhand is expensive. Replace/augment the linear
  `stamF` with the muscle model: fatigue (MF), not just the stamina bar, sets
  speed — a fighter can have stamina left but dead arms.
- **Impact scaled by available force.** `registerHit`/`juggleHit` damage +
  impulse scale with the attacker's available force at contact (MA-limited):
  a gassed punch is an arm punch — less damage, less knockback, less
  `camShake`/hitstop. A fresh heavyweight's lariat stays devastating.
- **Balance on big misses.** Whiffed spinning/overhand/jumping strikes can
  over-rotate: single-body version of the pendulum (no victim load, but
  angular momentum) → stumble (existing `poseStumble` state) or a full slip
  and fall on a bad whiff when gassed. Botch flavors: arm punch (no power),
  whiff-stumble, slipped (down).
- **Combos.** `comboCount` chains strikes; each strike in a chain costs more
  as MF climbs — the chain itself becomes the fatigue story (fast start,
  fading finish), which is exactly how real striking works.

### Phase 3 — Running moves (spear, bulldog, running knees; RUNNING live)
- **The run-up costs.** Sprinting to the spear drains the tank before contact;
  a gassed run is slower (momentum is mass×velocity — less velocity, less
  impact, and the physics already routes the hit through the body).
- **The drive-through is a Hill effort.** The spear's drive (Gore/Spear clips
  are in via the AKI retarget) plays at the rate the muscles can sustain:
  fresh = drive through the man, gassed = shoulder-first collapse where the
  attacker goes down WITH him. Botch flavors: collapsed spear (both down,
  attacker takes damage), glanced spear (slips off the shoulder).
- **Bulldog-family** straddles Phase 1 (instant) and Phase 3 (running):
  one effort profile, two hooks — the run cost + the snap cost.

### Phase 4 — Dives (26 dives; poseDive, TOP_ROPE live)
- **The climb + perch cost.** Climbing is sustained effort; the perch is a
  balance problem: the PD pendulum ON THE TOP ROPE — a gassed man wobbles on
  the perch (visible teeter, same layering as poseGrab), can slip and fall off
  the ropes (crash outcome, self-damage) or lose his nerve and climb down.
  This is the single most watchable struggle in wrestling and it is free once
  the pendulum is generic.
- **Launch + rotation are Hill efforts.** Launch impulse scales with available
  force (a gassed dive is short — misses the target, hits the mat/apron);
  rotation rate scales the same way (a gassed moonsault under-rotates and
  lands on his own back/head = self-damage botch; a fresh one snaps over).
  `poseDive` is fully procedural today, so the perturbation lands directly on
  the spin/pitch variables; the Frog Splash AKI clip (data-only today) gets
  the same treatment when wired — clip phase rate under Hill control.
- **Landing impact on both bodies** scales with achieved velocity + mass, and
  the diver takes his share when the dive is short or under-rotated.

### Phase 5 — Ground + submissions (15 ground + 23 submissions)
- **Submissions need a hold built first.** There is NO dedicated hold mechanic
  today (pin/sub minigames todo; GROUND_CHOKE routes through grab/deliver).
  Build the hold as a sustained effort: holding a submission is a constant TL
  (the holder fatigues holding it — `GRIP_DRAIN` 8/s already exists and folds
  into the muscle model); the victim's resistance + escape attempts raise TL;
  the victim takes limb damage over time (the `parts` damage map already
  exists). Outcomes: hold breaks (holder gassed = dropped), victim taps
  (damage/poise threshold — NOT a minigame, the model decides), victim escapes
  (resistance wins the effort). Limb-targeted: the `limb` field in the catalog
  (arm/leg) picks the damage target.
- **Ground strikes** (mounted hammer etc.): Phase-2 strike treatment + positional
  balance — mount stability is a pendulum problem (a bucking victim under a
  gassed attacker = mount lost = position reversed).

### Phase 6 — Pins (9 pins)
- Pin attempts cost exertion (the cover itself is cheap; HOLDING the cover
  against a kicking-out man is the effort). The kickout struggle is a
  two-sided effort: the victim's bridge is a Hill-rate effort vs the holder's
  weight/pressure; a gassed holder = a weak cover = an easy kickout. The
  2K26 zone-based pin escape minigame already exists — physics sets the escape
  window size (fresh holder = narrow window, gassed holder = wide), so the
  minigame reads the model instead of replacing it.

### Phase 7 — Transitions, getups, taunts (the connective tissue)
- **Getups (poseGetup).** A gassed man gets up slow: Hill rate on getup speed;
  collapse-on-getup (legs give, back down) when MF is high. Cheap to build,
  high storytelling value — the crowd reads exhaustion in the getup first.
- **Rope running / rebound** (ROPE_REBOUND partial): running the ropes costs;
  a gassed rebound is slow and the rebound strike is weak (feeds Phase 2/3).
- **Irish whip:** momentum + grip — the whip is a short effort, the rebound
  collision is physics.
- **Taunts (8).** Small, last, and Mars's call: default proposal = taunts REST
  the muscle model slightly (catching breath while showboating — real
  wrestling) at the cost of giving the opponent time. If he wants taunts to
  cost instead, it is a one-line profile change.

### Cross-cutting (every phase)
- **The victim's side.** Resistance (`MODEL.resistance`: poise/stamina/
  consciousness/mash) already exists for lifts — extend it: a fresh victim
  blocks/rolls better (strikes), bucks harder (ground), bridges harder (pins).
  The victim's OWN exertion state matters too (a gassed victim resists less).
- **The AI reads exertion.** Move selection already routes through
  `execGrappleMove` (grapples) and the strike paths — a gassed AI should pick
  lighter moves and rest more. One shared "what can I afford" read of
  `available(m)` per fighter, used by the AI pickers.
- **Presentation.** No new HUD meters unless Mars asks — the bodies tell it
  (slowdown, teeter, sag, stumble all already exist as visuals). Botch and
  struggle calls go through announce() → BANNON_PRESENT per #101.

## 4. Sequencing

After the current upgrade work (hosting lane + playable link first). One branch
per phase off the integration branch, same coordinator merge pattern, same repo
laws:

1. **Lane A — Phase 0 + Phase 1** (core generalization + grapples). Biggest,
   most proven ground; the lift is the regression baseline. Must land first —
   every other phase rides its hooks.
2. **Lane B — Phase 2 + Phase 3** (strikes + running). One lane: the strike
   hooks and the running hooks share the impact-scaling work.
3. **Lane C — Phase 4** (dives). Self-contained (poseDive + perch/climb).
4. **Lane D — Phase 5 + Phase 6** (ground/subs + pins). The hold mechanic is
   the new build here; pins ride it.
5. **Lane E — Phase 7 + AI reads** (getups, transitions, taunts, AI exertion
   reads). Small; last.

Each lane: its own `docs/handoff/web-upgrade-exert-<phase>.md`, its own truth
harness, node --check sweep on both engine files, gitleaks, zero deletions.
Coordinator merges in order (A→E); later lanes rebase onto the merged
integration branch (merge, never rebase of pushed work).

## 5. Open questions for Mars (only the ones that are really his)

1. **Taunts:** rest (catch breath while showboating) or cost? Default in this
   plan: slight rest. One-line change either way.
2. **Botch frequency knob:** a global exertion-severity setting (default = the
   current lift tuning) so difficulty can scale how often gassed men botch?
   Difficulty already scales damage in `juggleHit`; this would be the same
   idea for exertion.
3. **Visibility:** the muscle model is invisible by design today (only the
   stamina bar shows). Keep it invisible — the bodies tell the story — or show
   anything (e.g. a subtle exhaustion tell in the HUD)? Default: invisible.

## 6. What this plan does NOT do

- No timing minigame, no button reading (owner veto stands).
- No refactor of the 4 MB engine file (bricks only, mirrored to .src.html).
- No changes to canon, roster, or arena work.
- No UE/C++ work beyond the native-header mirror decision in §2.5.
- No new HUD meters, no big flashing score (Mars's design rule).
