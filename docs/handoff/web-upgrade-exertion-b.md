# Handoff — Lane B: Exertion, Phase 2 + Phase 3 (strikes + running)

**Branch:** `muse/web-upgrade-exertion-b` (base: `muse/web-upgrade-exertion-a` @ 050d073a, PR #160) · **PR:** (link below, once opened)
**Lane:** B — stacks on Lane A (#160). **Scope:** Phase 2 (strikes) + Phase 3 (running) ONLY.
**Phases 4–7 are NOT in this PR** (dives, ground/subs, pins, transitions/taunts/AI reads belong to later lanes).

## What Mars asked for

2026-11-19 ~18:02, reinforced by the capstone ~19:07: the lift/struggle/exertion physics must apply to
EVERY move, "not just in the suplex but in every move." The authored animation stays (the game moves are
the choreography); the physics perturbs and decides on top. No timing minigame, no button reading (owner veto).

## What changed (files)

- `BANNON_v150.html` + `BANNON_v150.src.html` — the `BANNON_EXERT` brick EXTENDED in place (same
  markers, same file-end position), byte-identical brick content in both files (verified by diff).
  Nothing else in either file was touched; the LIFTPHYS brick is byte-identical to the integration head.
- `tools/harness/exertion_truth.cjs` — extended: Node preamble gains strike/running sims; browser gates
  gain strike + running scenarios (see below).
- `docs/evidence/exertion_phase23_2026-11-20/` — NEW visual proof (in-game Bannon frames, see below).
- `docs/handoff/web-upgrade-exertion-b.md` — this file.

## Design (grounded in the engine as it is, 2026-11-20)

Strike/running choke points, verified by reading the engine (not assumed):
- Strikes: `startAttack(move)` → state `'attack'`, `attackData` = the move, `attackPhase` 0→1 →
  `poseAttack` advances the phase (stamF-scaled spd; clip rate when a clip is bound) → hit at
  p 0.42–0.58 via `registerHit` (grounded/airborne via `juggleHit`) → `endAttack` at p ≥ 1.
  `registerHit` computes `effPower` from `move.power` × rangeF × stamF × velF × loadF × massF — all
  downstream damage/knockback/hitstop/camShake scale with it. A whiff is already a thing in
  `poseAttack` (p > 0.55, `!hitConnected`, power > 52 → `_whiffed`, poise loss, lurch; heavy whiffs
  enter `poseStumble` on a 45% die roll — the exertion whiff-stumble below is model-decided, not dice).
- Running moves: the v93 intercept wraps `startAttack` — when `running && isPlayer` it swaps the move
  for a `run_*` move (clothesline / big boot / flying forearm / dropkick / spear / DDT / hurricanrana),
  gated by Brick 54's `_runAttackIntent` (set by `playerAttack` when `runCharge > 0.55`). The v93
  `poseRunMove` hook is DEAD code (`_activeMv`/`currentMove` are never assigned) — run moves play
  through the core `poseAttack`, so one strike treatment covers them. The Gore is a strike
  (`'GORE': 'AKI_SPEAR_P1'`, kind `'strike'`) — its clip plays through `studioApplyClipPose` at the
  attack phase, so driving the phase drives the Gore.
- Running: `move2D` builds `runCharge` on full-tilt movement (`running = runCharge > 0.4`), run speed
  1.35 × 1.8 = 2.43 m/s on the ring; there is no `'run'` state (movement states are `'walk'`/`'idle'`,
  `running` is the flag). Rope rebound is a separate path in `Fighter.update` (5.0/6.6 m/s) — the ropes
  don't tire, so it is NOT slowed (documented, deliberate).

## Phase 2 — Strikes

- **Engage** (in the existing `Fighter.update` wrapper): entering state `'attack'` with `attackData`
  engages a strike effort (kind `'strike'`, family `'strike'`) — or a running effort when the move is
  a running move (`run_*` id, `from` RUNNING, or the fighter running at engage). A mid-attack
  `attackData` swap supersedes the old effort (same pattern as the instant effort).
- **Cost per strike, scaled.** Strike TL reuses the lift's `targetLoad` (strength/stamina/resist-aware)
  with a SELF load — a strike taxes the attacker's own body, not a carried load, so the strength ratio
  is `sr = 0.55 + 0.9 × strength` (no victim mass) and resist is 0: `TL = targetLoad(sr_self, stam, 0)
  × profile.load × loaded`, where `profileFor(move, 'strike')` already scales by catalog power
  (light jab cheap, heavy overhand expensive) and `loaded` (shift/mod power shot) ×1.3. Combos need
  no explicit multiplier: the global `comboCount` is shared by both fighters (misattribution), and
  the muscle model already IS the combo story — each strike in a chain raises MF, which raises the
  next strike's L through the same `available(m)` divisor (fast start, fading finish). Base strike
  load retuned 0.45 → 0.55 (the declared Phase 0 value was
  written before the TL formula existed): at 0.55 a fresh jab is L ≈ 0.34 (rate 1, clean), a fresh
  loaded finisher L ≈ 0.55 (rate 1), a gassed jab (MF 0.5) L ≈ 0.84 (2.4× slower), a gassed big swing
  (MF 0.55) L ≈ 1.5 (stalls). At the old 0.45 the gassed jab never slowed; at a direct (non-targetLoad)
  formula the fresh heavy went sluggish — the numbers above are what the Node preamble sims verify.
- **Gassed strikes slower + weaker.** The effort's Hill rate drives `attackPhase` directly
  (`attackPhase = progress`, same override pattern as the delivery's `stateTime`): a gassed swing
  grinds through the windup instead of snapping. The authored duration is mirrored from `poseAttack`
  (clip play duration, 0.34–1.5 s clamp, or 0.45 s procedural, divided by the strike's own spd factor)
  so a FRESH strike plays at authored speed (rate 1 at L ≤ 0.60). `registerHit` + `juggleHit` are
  wrapped: `move.power` is scaled by `forceF = clamp(available, 0.35, 1.0)` at contact (shallow copy,
  never mutating `attackData`) — a gassed punch is an arm punch: less damage, less knockback, less
  hitstop/camShake, all downstream of `effPower`. Fresh = 1.0 = no change.
- **Whiff costs.** The effort runs (and costs) whether the strike lands or not — a whiff is full cost,
  no payoff. Whiffed big swings can over-rotate: the model gains an optional `spin` input (see below);
  in recovery (progress > 0.55) on a whiff (`!hitConnected` past the hit window) the spin drive feeds
  the PD pendulum — a fresh fighter's control authority holds it, a gassed fighter's doesn't.
  Teeter > 1 mid-recovery = CRASH (slip and fall); teeter 0.35–1 at strike end on a whiff = stumble
  (`enterStumble`). Deterministic from the model state — no dice (DI-27).
- **Strike struggle/botch outcomes on the ladder** (rateFloor 0.30, stallT 0.6 — strikes are fast):
  STALL = the swing dies in the windup (state idle, no hit); COLLAPSE = the legs give mid-swing
  (`triggerKnockdown`, no hit if before the window); CRASH = slip and fall; DROPPED = the swing dies
  after starting (arm punch that never arrives). All through `announce()` → `BANNON_PRESENT` (logged,
  no on-screen text) per the presentation standard.
- **Teeter on strikes.** `applyTeeter` extended to state `'attack'`: the pendulum lean + the grind sag
  layer over the authored swing (same gain as the delivery teeter).

## Phase 3 — Running

- **Run drain (cost-only, like the tie-up).** While `f.running` and no effort is live, the update
  wrapper steps `fatigueStep(m, 0.30, dt)` + the `drainPerSec × MA` stamina drain, and accumulates
  `f._exertRunTot { t, dist }` (game seconds + metres, from actual displacement — load-independent).
  Totals fold into `EX.stats` (`runSeconds`, `runDist`); the run-up that feeds a running move is
  attached to that move's effort record (`runT`, `runDist`) — the run-up cost is the MF it built.
- **Gassed running slows down.** `move2D` is wrapped: when running, the frame's displacement is scaled
  by `speedF = clamp(available, 0.55, 1.0)` (pullback toward the pre-move position — it scales velocity,
  which scales momentum; runCharge/momentum accounting untouched). A gassed runner covers less ground
  per frame; the rebound path is untouched (rope energy).
- **Gassed running stumbles.** `available < 0.30` while running at full tilt (`runCharge > 0.8`) →
  `enterStumble`, `running = false`, `runCharge = 0`, 2 s cooldown, `EX.stats.runStumbles++`,
  `announce()`. Deterministic (DI-27).
- **Running moves under the model.** Kind `'running'`, family `'running'`, profile load 0.65
  (retuned from the declared 0.80 — at 0.80 the power factor pushed a fresh spear to L ≈ 0.94) /
  balance 0.70 / resist 0.70 — the drive-through is a Hill effort with the victim's mass + resistance
  coupled in through the SAME `targetLoad` as the lift (the spear drives THROUGH a body, so a
  heavyweight victim and a resisting victim both raise the load, exactly like a lift). Fresh spear vs
  equal weight: L ≈ 0.54 (rate 1, clean); vs +20% mass: L ≈ 0.65 (struggle); gassed (MF 0.4):
  L ≈ 1.05 (stall/collapse risk). Botch flavors: DROPPED = glanced spear (slips off the shoulder —
  stumble past, no damage); COLLAPSE = collapsed spear (both down, attacker takes damage); CRASH =
  both down hard; STALL = couldn't get the drive going (stops short, gassed, no hit).
- **The Gore is the test case.** `AKI_SPEAR_P1`, kind `'strike'`, thrown via `startAttack` while
  running — the effort drives the clip phase, so a gassed Gore grinds through the drive instead of
  exploding through the man. Verified-move rule applies: if the Gore's retarget looks wrong, FLAG it,
  don't tune physics on top of it.

## Model change (EXERT_MODEL only — LIFTPHYS untouched)

`effortStep` gains one OPTIONAL input, `spin` (default 0): a single-body over-rotation drive for
strikes — the angular momentum of a big swing, active only in recovery (progress > 0.55). The PD
controller's authority (`spare`, which shrinks as L rises) decides whether the fighter holds it: fresh
holds, gassed loses his feet. Grapple calls pass no `spin` → byte-identical behavior (the existing
preamble sims must still pass unchanged). The shared functions (`fatigueStep` / `hillRate` /
`targetLoad` / `resistance` / `botchRelease`) and the K table are untouched.

## Harness gates (tools/harness/exertion_truth.cjs)

Node preamble (22 checks, ALL PASS — `--preamble-only`): the 13 Lane A checks unchanged (K tables +
shared functions identical, grapple sims green — the `spin` input is a no-op for grapples) + 9 Lane B
sims. Fresh strike clean, t 0.33, maxL 0.34; gassed strike struggles, t 1.10 (3.3× slower), maxL 0.88;
gassed big swing STALLS (t 0.60, progress 0, maxL 1.57); fresh spinning whiff holds its feet
(maxTeeter 0.24, clean); gassed spinning whiff loses them (maxTeeter 0.45, struggle — stumble-grade);
fresh spear clean, t 0.38, maxL 0.53; gassed spear grinds (struggle, t 1.27, 3.3× slower); gassed spear
at MF 0.35 COLLAPSES at progress 0.96 (the drive dies at the last inch); overloaded spear stalls.
Tuning history: the first gassed-whiff fixture stalled in the windup (MF 0.50 → L 1.05, no swing, no
whiff — moved to MF 0.40); the first spin values (SPINNING 0.9) moved neither pendulum (fresh/gassed
teeter 0.07/0.08 — the drive never saturated either controller; raised to 3.0, where fresh holds 0.24
and gassed loses it at 0.45). Syntax sweep: 223 + 215 blocks, 0 failures. Browser gates (TBD — fill
in as runs land):

| Gate | Result | Numbers |
|---|---|---|
| (e) strike costs + gassed slower/weaker | TBD | |
| (e) gassed big swing botches | TBD | |
| (e) whiff-stumble on a gassed big miss | TBD | |
| (f) running drains the tank | TBD | |
| (f) gassed running slows down | TBD | |
| (f) running move feels its run-up | TBD | |
| (f) the Gore under the model | TBD | |
| lift regression (lift_truth.cjs) | TBD | |

## Visual proof (BANNON ITSELF — no console/emulator frames)

TBD — strips under `docs/evidence/exertion_phase23_2026-11-20/`.

## Browser gates — batch 1 (strikes), 2026-11-20

Run: `exertion_truth.cjs --no-shots --out dist/playtest/exertion_truth_b_strikes
--only strike_fresh,strike_gassed,strike_botch,strike_whiff_fresh,strike_whiff`
(errors 0; the c/d/f gates FAIL with nulls in this run by design — those scenarios were not in the
batch). The whole batch finished in ~5 min wall — the box is much less loaded than Lane A's runs.

- **e_strike_costs PASS** — fresh cross dMF 0.014 (mf0 0 → mf1 0.014).
- **e_strike_gassed_slower_weaker FAIL** — weaker YES (forceF 0.999 → 0.498, hpDelta 148 → 55,
  outcome clean → struggle) but **t identical: 0.792 s fresh and gassed**. The gassed strike does
  not take longer in game time.
- **e_strike_botch PASS** — gassed Overhand Bomb STALLS in the windup (maxL 1.296, t 0.6,
  progress 0, hpDelta 0). The ladder's bottom rung works in-game.
- **e_whiff_stumble FAIL** — both whiffs end `interrupted` (fresh progress 0.827, gassed 0.484,
  maxTeeter 0.1 / 0, no stumble). The effort never completes, so the recovery wobble never resolves.

Diagnosis — RESOLVED by probe (2026-11-20): the first theory (poseAttack's phaseStep racing the
brick's pin) was WRONG. The per-frame probe (`/tmp/strike_phase_probe.cjs`, JSON at
`/tmp/strike_phase_probe.json`) shows the pin works perfectly — post-update `attackPhase` equals
effort `progress` on every frame (0.026/0.026 … 0.473/0.473), dt is a steady 0.044, the phase
never gets near 1 (max 0.49) — and **`endAttack` is never called**. The attack ends because the
**v128 STUCK-STATE WATCHDOG** (`readPlayerInput`, .src line ~13476) caps `'attack'` at 1.0 s of
REAL-clock time and force-resets `state='idle'` without calling `endAttack` (attackData and
attackPhase left dangling, effort killed as `interrupted`). The numbers close exactly: the input
handler runs on the real clock while the sim runs on `sdt` (SIM_PACE 0.85), so 1.0 s real =
0.85 s game — the kick died at stateTime 0.836 (19 frames), the watchdog tripping on frame 20.
The cross "completes" only because its effort finishes before the watchdog trips — and its
attack then lingers (the haymaker pose path never calls `endAttack` at all) until the watchdog
frees it, which is why its t is also 0.792. The force scale, the cost, and the botch ladder all
work; only the watchdog stands between the effort and its finish.

Fix (committed): the watchdog exempts a live, unreached strike/running effort — a progressing
effort is not a stuck state. Once the effort resolves (reached, or botched and cleared) the cap
applies again, so genuinely frozen attacks (including a haymaker lingering at p=1 with its effort
done) are still freed. The exemption is safe because every effort resolves through its own ladder
(stall/collapse/crash/completion, ≤ ~5 s worst case at the rate floor). One edit site per engine
file (the watchdog lives in the base `readPlayerInput`; the three later wrappers call through),
identical text in both files, verified. The EXERT brick itself was not touched (still
byte-identical, 57,458 chars). The `poseAttack` phaseStep guard considered earlier was NOT
applied — the probe proved it unnecessary.

## Browser gates — batch 2 (strikes, post-watchdog-fix), 2026-11-20

Run: same `--only` set, `--out dist/playtest/exertion_truth_b_strikes2`. **All four strike
gates PASS:**
- **e_strike_costs PASS** — dMF 0.021.
- **e_strike_gassed_slower_weaker PASS** — t 1.142 → 1.492 (ratio 1.31), forceF 0.999 → 0.498,
  hpDelta 265 → 55, clean → struggle.
- **e_strike_botch PASS** — stall, maxL 1.294, hpDelta 0.
- **e_whiff_stumble PASS** — gassed whiff CRASHES (maxTeeter 1.029, outcome crash); fresh whiff
  clean but maxTeeter 0.467 with stumble:true.

Caveat found in batch 2 (fixed below, not in the batch-2 numbers): the effort kept being stepped
after completion, so the spin drive forced the pendulum through the attack's tail (the haymaker
path never calls `endAttack`, so the tail runs to the watchdog, ~0.85 s of game time). That
inflated both whiffs past the values the swing itself produced (fresh 0.467 vs preamble 0.24 at
the time; gassed 1.029) and diluted the t ratio with a common tail (both crosses carry +0.85 s).
Fix: the strike/running branch now skips the substep loop once `e.reached` — t, MF, teeter and
outcome freeze at completion, mirroring the preamble's `runEffort` (which already breaks on
reached). The delivery branch is untouched (Lane A's gates; out of this lane's scope).

Preamble alignment (same fix): the whiff sims used dur 0.45 (procedural) but the browser mirrors
the clip dur (0.969 fresh / 1.114 gassed measured) — fixtures now use the measured values; the
gassed TL drops 0.50 → 0.44 (browser maxL 0.744, not 0.97 — at TL 0.50 the sim ground forever at
progress 0.82, the rate dying near L 1 without tripping any failure rung). Preamble still 22/22,
and it now predicts the browser nearly exactly: gassed whiff crash, t 2.02 (browser 1.992),
maxTeeter 1.03 (browser 1.029), MF 0.451 (browser 0.447); fresh whiff clean, maxTeeter 0.20.
Design note: at the real ~1.1 s swing the gassed spinning whiff CRASHES (goes down), not merely
stumbles — the model honestly produces it, and the gate accepts crash. Fresh holds its feet.

## Browser gates — batch 3 (strikes, post-freeze-fix), 2026-11-20

Run: same `--only` set, `--out dist/playtest/exertion_truth_b_strikes3`. **All four strike
gates PASS with true completion times:**
- **e_strike_costs PASS** — dMF 0.006 (smaller than batch 2's 0.021: MF now freezes at completion).
- **e_strike_gassed_slower_weaker PASS** — t 0.35 → 0.70 (ratio 2.0×, no tail dilution),
  forceF 0.999 → 0.498, hpDelta 221 → 55, clean → struggle.
- **e_strike_botch PASS** — stall, maxL 1.294, hpDelta 0.
- **e_whiff_stumble PASS** — fresh: clean, maxTeeter 0.287, no stumble (HOLDS — design intent
  restored); gassed: struggle, maxTeeter 0.63, stumble:true (STUMBLES).

Note: the gassed whiff's exact outcome varies run to run (batch 2: crash at maxTeeter 1.029;
batch 3: struggle + stumble at 0.63) — the mirrored dur varies per strike (`atkVary` randomizes
the spd factor: 1.114 vs 1.183 s here) and the pendulum is phase-sensitive near the crash line.
Both outcomes satisfy the gate and the design ("a gassed whiff loses its feet"); the batch-2
crash was partly tail-inflated, the batch-3 stumble is the swing's own value. **Strikes done:
4/4 gates.**

## Browser gates — batch 4 (runs), 2026-11-20

Run: `--out dist/playtest/exertion_truth_b_runs --only run_drain,run_gassed`. **Both run
gates PASS:**
- **f_run_drains PASS** — dMF 0.021 over runT 1.23 s of game time, runDist 3.37 m (threshold 0.01).
- **f_run_slows PASS** — fresh run speed 2.73 m/s, gassed 1.52 m/s, ratio 0.557 (threshold < 0.8).
  The gassed runner covers barely half the ground. (The f_runup_costs / f_runmove_gassed FAILs in
  this run are the not-in-batch nulls, by design.)

## Browser gates — batches 5/5b/5c (running moves + Gore), 2026-11-20

Run: `--only runmove_fresh,runmove_gassed,gore_fresh,gore_gassed`, three iterations (fixture
tuning, no brick changes):
- **Batch 5** (`exertion_truth_b_runmoves`): f_runmove_gassed PASS (RUNNING SPEAR t 0.35 → 0.742,
  forceF 0.996 → 0.694), f_gore PASS (clip AKI_SPEAR_P1, t 0.258 → 0.433, forceF 1.0 → 0.699),
  but f_runup_costs FAIL (mf0 0.002 < 0.003 — the run-up was only 0.13 s at the default ±0.42
  fixture) and the Gore carried no run-up at all (runT/runDist null — the drive waited only for
  `running`, true on the first running frame).
- **Batch 5b** (`exertion_truth_b_runmoves2`, ax -2.2 + range < 1.5 + gore runT ≥ 0.3):
  f_runmove_gassed PASS, f_gore PASS (runT 0.31 attached), but f_runup_costs STILL FAIL
  (mf0 0.003, need strictly > 0.003) — the ax -2.2 fixture does NOT stick: the homeSpot drag
  pulls the attacker to ~-1.54 before the run starts (series: first attack sample x -1.05 after
  runDist 0.49), so the 1.5 range fired after only 0.18 s. The gassed Gore also whiffed from
  dist 1.37 (hpDelta 0).
- **Batch 5c** (`exertion_truth_b_runmoves3`, range tightened to < 1.1): **all three PASS.**
  - **f_runup_costs PASS** — runT 0.35 s, runDist 0.97 m, mf0 0.006. The running move feels the
    fatigue its run-up built.
  - **f_runmove_gassed PASS** — RUNNING SPEAR t 0.30 → 0.875 (ratio 2.92), forceF 0.993 → 0.689,
    hpDelta 255 → 199.
  - **f_gore PASS** — GORE, clip AKI_SPEAR_P1, runT 0.31/0.40 attached, t 0.30 → 0.392
    (ratio 1.31), forceF 0.993 → 0.694, hpDelta 189 → 107 (the gassed Gore connects now).

**All 9 Lane B gates pass** (4 strikes in batch 3, 2 runs in batch 4, 3 runmoves/Gore in batch 5c).
The Gore is the verified-move test case: it plays its AKI_SPEAR_P1 clip, takes the running
profile, and answers to fatigue exactly like the running spear. No retarget flag — the move
looks right in the numbers; the visual pass below is the look-check.

## lift_truth regression (no-regression gate), 2026-11-20

Run: `lift_truth.cjs --no-shots --chrome <chromium-1255> --out dist/playtest/lift_truth_b`
(all 6 scenarios, errors 0). Note: lift_truth's default chrome path is the stale
`/opt/pw-browsers/chromium-1194` (doesn't exist on this box) — pass `--chrome` explicitly; the
first attempt died at launch on it. Results, all matching expectations:
- clean → clean (t 1.183, maxL 0.462); struggle → struggle (t 1.975, maxL 0.773);
  botch → stall (maxL 1.079); crash → crash (maxTeeter 1.016);
  carry1 → struggle (t 1.533); carry2 → struggle (t 1.933, mf0 0.067 carried over — slower
  than carry1, the fatigue carry-over story intact).
**No regression.** The LIFTPHYS brick was never touched; the only core edits in this lane are
the watchdog exemption (player input, attack state only) and the EXERT brick's own strike branch.

## Visual proof, 2026-11-20

Strips in `docs/evidence/exertion_phase23_2026-11-20/` (README there has the numbers +
verdicts). All frames BANNON itself, real GLB models. Eyeballed per the LOOK-CHECK rule:
- **strike_fresh / strike_gassed**: both crosses land and drop GOLEM — the move reads right.
  The fresh-vs-gassed difference is timing + load (t 0.35 → 0.70, L 0.34 → 0.77 in the
  labels), not the stills — the honest caveat, same as Lane A.
- **strike_whiff** (gassed spinning kick): GOOD — the spin, the clean miss, teeter building
  to 0.80 in recovery, frame #13 labeled `stumble` with STICK_UP visibly off-balance. The
  body tells the story.
- **gore_fresh / gore_gassed**: GOOD — the Gore reads as a spear in both (low drive, victim
  ragdolls). No retarget flag. Gassed is slower + weaker in the numbers (t 1.7×, hpDelta
  599 → 203 in the visual run).

## Verified moves / retarget flags

The Gore is this lane's verified-move test case (coordinator). TBD — flag here if the retarget looks
wrong; do not tune physics on top of a broken move.

## Design inputs used (docs/physics-references/synthesis.md)

DI-01 (one condition read: `available(m)`), DI-02 (pendulum rest attractor = the brace), DI-03
(botch impulses capped at MAX_BODY_VEL), DI-05 (carry quality — running moves read the run-up the way
deliveries read the carry), DI-06 (victim resistance couples into the running drive), DI-07 (aim stays
live — this brick never touches aim), DI-26 (botch-frequency knob, default 1.0, unchanged), DI-27
(model-decided outcomes, never dice). P1 (never tune the struggle out), P3 (honest input, physical
outcome), P7 (expectation test).

## Explicit deferrals / known limits (for later lanes)

- **Native twin: DEFERRED** (plan-sanctioned, same as Lane A). The strike/running effort sim has no
  native mirror yet; the JS model is the reference.
- **Victim's own exertion:** running-move resistance reads the victim's stamina/poise, not their
  `_exert` state directly (same partial coverage as Lane A). Full victim-side exertion is a later-lane
  refinement.
- **Rebound not slowed:** rope-rebound speed (5.0/6.6 m/s) is rope energy, not legwork — deliberately
  untouched by the run slowdown.
- **Blocked strikes:** resistance couples into running drives but not into blocked strikes (a blocked
  strike costs the same as a landed one — the block's own stamina cost is the base game's). Later lane.
- **Taunts rest slightly** (plan default, DI-24) — Phase 7, Lane E. **AI exertion reads** — Lane E.
  (`EXERT.state(f).available` is the read.)

## For the coordinator / later lanes

- Hook order: `BANNON_EXERT` wraps the FINAL `Fighter.prototype.update` / `grappleDeliver` /
  `_releaseSlam` / `window.execGrappleMove` / `Fighter.prototype.move2D` / `window.registerHit` /
  `window.juggleHit` at load (it is the last brick in both files). A later brick that re-wraps those
  methods wraps the exertion wrappers — composition holds as long as each wrapper calls through.
- Any lane that touches `Fighter.prototype.update`, `startAttack`, `poseAttack`, `registerHit`,
  `juggleHit`, `move2D`, or `execGrappleMove` must re-run `lift_truth.cjs` + `exertion_truth.cjs` and
  keep the gates green.
- `EXERT.severity` is the botch-frequency knob (default 1.0). Do not change the default without
  Mars's call (plan Q2).
