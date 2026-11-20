# Handoff — Lane E: Exertion, Phase 7 + AI reads (BANNON_EXERT7)

**Branch:** `muse/web-upgrade-exertion-e` (base: `muse/web-upgrade-exertion-a` @ 050d073a, PR #160) · **PR:** (link below, once opened)
**Lane:** E — lands LAST in the exertion program; stacks on Lane A (Phase 0+1). **Scope:** Phase 7
(transitions/getups/taunts) + AI exertion reads ONLY. Strikes/running (Lane B), dives (Lane C),
ground/subs/pins (Lane D) are untouched — their FAMILY profiles stay DECLARED data.

## What Mars asked for

2026-11-19 ~18:02: the lift/struggle/exertion physics must apply to EVERY move. Phase 7 is the
connective tissue (plan §3): getups, rope running / rebound, Irish whip, taunts — plus the
cross-cutting AI reads ("what can I afford"). Authored animation stays; physics perturbs and
decides on top. No timing minigame, no button reading (owner veto).

## ⚠️ OPEN QUESTION — taunts rest-or-cost (Mars has NOT answered)

**This lane implements the PLAN's default: pure taunts REST the muscle model slightly** (catching
breath while showboating — real wrestling) at the cost of giving the opponent time. That is the
plan's call (LIFTPHYS-EVERY-MOVE-PLAN.md §3 Phase 7 + §5 Q1), NOT Mars's decision. If he wants
taunts to cost instead, it is a one-line profile change (`EX.FAMILY.taunt.load` −0.10 → positive,
plus the rest step in the brick becomes a cost step). Do not present the rest behavior as his
decision. Only PURE taunts rest — impact-taunts are strikes (Lane B's family) and never touch
this path. The other open questions are unchanged: botch-frequency knob (`EX.severity`, default
1.0, kept); muscle-model visibility (invisible, kept).

## What changed (files)

- `BANNON_v150.html` + `BANNON_v150.src.html` — ONE new IIFE brick appended at the END of both
  files, byte-identical brick content (verified by diff): `BANNON_EXERT7` (markers
  `BANNON_EXERT7_BEGIN/END`). Nothing else in either file was touched; the LIFTPHYS and EXERT
  bricks are byte-identical to the base head. The brick only READS `EXERT_MODEL` / `BANNON_EXERT`
  (state, profiles, log, stats) and wraps engine methods additively.
- `tools/harness/exertion_truth.cjs` — EXTENDED for Phase 7 / AI gates (new Node preamble checks +
  new browser scenarios + gates; the 12 Lane A scenarios and their gates are untouched).
- `docs/handoff/web-upgrade-exertion-e.md` — this file.
- `evidence/` — run JSONs + visual proof strips (see below).

## Phase 7 — what the brick does

- **Getups (poseGetup under the Hill rate).** The rise plays at the speed the muscles can drive
  it: the getup clock (`stateTime`) is retarded by the Hill rate at TL 0.55 (fresh = full speed,
  gassed = down to the 0.30 rate floor, same floor as the delivery). Getting up costs exertion
  (fatigue + stamina drain). A gassed rise sags and wobbles (chest/head slump, proportional to
  load — the bodies tell it). **Collapse-on-getup:** past the knees (progress ≥ 0.3), load over
  the ladder's collapse line (L ≥ 1.25) sustained 0.3 s → the legs give, `crumpleToRagdoll` folds
  him back to the mat. Model-decided, never a roll. Once per down-spell, so a collapsed man drags
  himself up on the retry instead of looping forever. Getups record to `EX.log` (family
  `transition`, kind `getup`, outcome clean/struggle/collapse/interrupted) with rateAvg.
- **Rope running / rebound.** Running the ropes costs (fatigue at TL 0.50 + stamina drain) and a
  gassed rebound is slower: the frame's measured displacement along the rebound line is retracted
  by the Hill rate (floor 0.40) — one step covering both the rope-rebound drive and the whip's
  launch velocity; steering across the rebound line is untouched. Records distance actually run.
- **Irish whip.** The whip is a short effort charged to the whipper (TL 0.65, victim resistance
  coupled via the profile's resist 0.70), detected from the grapple transition (was holding, now
  not, ex-target rebounding) so it covers every whip path, not one button. A delivery
  (state `deliver`) is Phase 1's, not this.
- **Taunts (plan default: REST — see the open question above).** `_tauntPlay` (BANNON_TAUNTS'
  own playback object, set ONLY for pure taunts) is the hook: during a pure taunt the fighter
  gets bonus rest-time through `fatigueStep(m, 0, dt)` at 3× on top of the passive 1× (4× total
  rest rate while showboating). Stamina needs no bonus — the idle fighter already regens it at
  the idle rate. Records MF before/after (dMF) to `EX.log` (family `taunt`, kind `taunt`,
  outcome `rest` / `interrupted` if cut short by a knockdown).
- **Ring movement (zone transitions).** `zoneAction` self-navigation (RING ↔ APRON ↔ FLOOR)
  costs a little (TL 0.25, cost-only — never fails the move, like the tie-up). The ringtoss
  (CASE 1) never changes the attacker's own zone, so it never lands here.
- **Profiles.** Own table `E7.FAMILY` (getup / rebound / whip / transition, same
  `{load, dur, balance, resist}` shape as `EX.FAMILY`); the taunt profile is read from
  `EX.FAMILY.taunt` (declared Phase 0), not duplicated.

## AI reads — what the brick does

- **Move selection weights exertion cost vs fatigue** (`aiEquippedOrPool` wrapper). The tree's
  own chances still decide the pick (finisher / signature / pool); the wrapper only steps in when
  the pick costs more than the AI has left (`cost > available × 0.85`) — then it takes an
  affordable pool move instead (cheapest when nothing is affordable). A fresh AI never sees a
  swap. Every AI pick is logged (`E7.aiPicks`: move, cost, avail, oppAvail, swapped).
- **A gassed AI paces itself** (`updateAI` wrapper, through the AI's own decision clock): its
  `aiTimer` decays slower as available() falls (down to 0.25× at deep fatigue) — fewer decisions,
  backs off. And with room (opponent > 2.2 away) a gassed AI takes a REAL rest-taunt
  (`BANNON_TAUNTS.play`, pure crowd slot only, 8–12 s cooldown) — visible showboating while its
  muscles recover, not a hidden stat change.
- **A gassed opponent gets targeted:** a fresh AI (avail > 0.7) over a gassed opponent
  (avail < 0.55) decides 1.8× faster — it presses the advantage. The tree's own chances still
  decide each pick; the clock just runs faster.
- **A gassed AI botches more — via the EXISTING severity/outcome ladder, not a new random roll
  and not a new knob.** Its efforts run the same Phase 0+1 model at low available(), so the
  ladder itself fails them more often. `EX.severity` stays the one botch-frequency knob
  (default 1.0). Verified by probe: AI attacker, same instant move fresh vs gassed.

## Harness gates (tools/harness/exertion_truth.cjs, extended)

Node preamble additions (no browser): EXERT7 block byte-identical in `.src.html`; getup Hill-rate
math (fresh rate 1.0, gassed ~0.44, collapse zone < 0); taunt-rest math (rest steps reduce MF).
Browser gates (new scenarios, `--only` selectable; Lane A scenarios untouched):

| Gate | Result | Numbers |
|---|---|---|
| (e1) taunt rests (plan default) | **PASS** (batch 1) | "Turnbuckle Pose 1", 3.17 s taunt, MF 0.30 → 0.28, dMF −0.02 (4× rest rate × 3.17 s ≈ 12.7 s rest-time — matches the model). Clip resident, played clean. |
| (e2) gassed getup slower than fresh | **PASS** (batch 3b, after fix) | Fresh t 1.10 s (clean, rate 1.0) vs gassed t 3.56 s (struggle, rate 0.30) — 3.24× slower. The longer grind costs more: gassed dMF 0.097 vs fresh 0.034. |
| (e3) getup collapses at deep fatigue | **PASS** (batch 3b, after fix) | MF 0.60: collapse at t 2.95 s, progress 0.335 (past the knees), maxL 1.51 — "legs gave on the rise", series shows getup then back down. Predicted ~2.9 s; observed 2.95 s. |
| (e4) gassed rebound slower + costs | **PASS** (batch 2) | Fresh dist 4.04 (dMF 0.014) vs gassed dist 1.90 (dMF 0.012) — gassed covers 47% of fresh ground; gassed rebound outcome `struggle` (maxL 0.78). |
| (e5) whip costs the whipper | **PASS** (batch 2) | Real ZONE-button whip: MF 0.003 → 0.014, dMF 0.011, victim resist 0.18. |
| (e6) AI picks cheaper when gassed | **PASS** (batch 2) | 30 picks each: fresh mean cost 0.528, 0 swaps; gassed mean cost 0.435 (−18%), 22/30 swapped. Pool 54 moves, cost spread 0.189. |
| (e7) AI paces when gassed / presses a gassed opponent | **PASS** (batch 2) | aiTimer decay per 0.5 s step: fresh 0.50, gassed-self 0.25 (2× slower decisions), pressed 0.90 (1.8× faster) — exactly the designed rates. |
| (e8) AI rest-taunts when gassed with room | **PASS** (batch 2) | Gassed AI taunts (restTaunts 1, aiTimer 3.8 = 3.2 s taunt + 0.6); fresh AI does not. |
| (e8b) AI rest-taunt, LIVE on frames | **PASS** (ai_visual2) | GOLEM (AI) showboats "Arms Wide 2" live, MF 0.599 → 0.559 (dMF −0.04), 15 frames; strip shows the arms-wide pose clearly. First attempt (--full) left him a dot; re-shot with a P2-centred clip. |
| (e9) gassed AI botches more (same move, AI attacker) | **PASS** (batch 4) | Same Core Stunner, AI attacker (GOLEM): fresh **clean** (forceF 0.994, hpDelta 129) vs gassed **stall** (maxL 1.08, hpDelta 0) — via the existing ladder, no new roll. |
| lift_truth regression (all 6 scenarios) | **PASS** | clean→clean (maxL 0.46), struggle→struggle (0.78), botch→stall (1.08), crash→crash (maxTeeter 1.02), carry1→struggle (0.70), carry2→struggle harder (0.77, MF carried 0.07). Errors 0. LIFTPHYS untouched. First attempt was killed by a VM restart after 4/6 (all 4 correct); re-run completed all 6. |

Node preamble: **17/17 PASS** (13 Lane A + 4 Lane E: EXERT7 byte-identical, getup math,
taunt-rest math, rebound math). Syntax sweep: **BANNON_v150.html 224 blocks 0 failures;
BANNON_v150.src.html 216 blocks 0 failures.** `node --check` clean on the brick + harness.

## Harness findings (Lane E)

- **Batch 1 ai_probe was VOID, not failed (harness bug, not an engine bug).** The harness runs
  both fighters as `'YOU'`, so `fighters[1].isPlayer` is true and the AI paths correctly refuse
  him: `updateAI`'s own binding rule early-returns, and the E7 wrappers skip players. Result:
  0 picks logged, 0 aiTimer decay, no rest-taunt — exactly what the guards are supposed to do.
  Fixed: the probe flips `isPlayer` off for the synchronous decision probe and restores it in a
  `finally` (one evaluate — the game loop can never interleave while the flag is down).
- **Phase 7 records initially read `t: 0` (brick bug, fixed).** The E7 `record()` calls never
  passed `t` (only `dur`), so getup/rebound/taunt records had no elapsed time and the e2 gate
  could not compare durations. All six record sites now pass the actual elapsed game time.
  (e1 passed anyway — it reads dMF, not t.)
- **Getup clock mystery (batch 3, 2026-11-20 — SOLVED, fix in `7a8c7b82`).** All three getups
  took exactly t = 1.10 s of accumulated `dt` — fresh (rate 1.0), gassed (rateAvg 0.30), collapse
  (rateAvg 0.30, maxL 1.40) — and all three show 17 `getup` samples. An instrumented probe
  (`/tmp/getup_probe.cjs`, wrapping `update` + `poseGetup` directly) settled it:
  `poseGetup` was NEVER called (0 calls) and `getupStage` stayed 0 for the whole rise. The
  live getup is driven by TWO other mechanisms the plan never mentions: (1) the Euphoria
  Active Recovery Machine intercepts state `'getup'` in `updateProcedural` (rise by
  `stateTime/2.6`, exit at 2.574 s) and returns before the pose switch — `poseGetup`'s 2.8 s
  stage machine is dead code in the live game; (2) the v128 stuck-state watchdog in
  `readPlayerInput` (player only, cap 1.25 s on the REAL frame clock, SIM_PACE 0.88) fires
  first — 1.25 × 0.88 = **1.10 s of sim dt, exactly the observed number**. The Hill-rate
  `stateTime` retard could not touch the watchdog's clock, and `getupProgress` (stage-based)
  capped at 0.2, so the collapse gate (progress ≥ 0.3) could never fire either. THE FIX
  (`7a8c7b82`): the Hill rate retards BOTH live clocks — `stateTime` (the Euphoria rise, which
  is also the AI's whole getup — the AI has no watchdog) and the watchdog's `_stuckT` via an
  additive `readPlayerInput` wrapper that scales the `_stuckT` delta by the getup Hill rate
  ONLY while fighters[0] is in `'getup'` (every other transient keeps its prompt rescue);
  `getupProgress` reads the live clock (`stateTime/2.6`) when the stage machine is stalled,
  keeping the stage measure for any build where `poseGetup` actually runs. Both clocks share
  one rate via a `getupHill(f)` helper. Ruled out during diagnosis: throws in the inner update
  (`errors: []`, `__ERRLOG` empty), a dt multiplier in any wrapper, a second update call site
  in a live fight, `GETUP_DUR`/`GETUP_FRAMES` differing from the source.
- **instant_fresh 'interrupted' in batch 4 (Lane A gate b FAIL — pre-existing flake, NOT a Lane E
  regression).** The probeLog names the mechanism Lane A's batch 2 left unknown: `_stuckT` was
  already 1.2 when the grab started (carried over from an earlier transient — the watchdog only
  resets it on idle/walk/block), and `'deliver'` is not a protected lock and not in the grapple
  early-return, so the watchdog (cap 1.25) fired ~0.05 s into the delivery and forced `'idle'`
  before the slam released (effort t 0, hpDelta 0). The E7 wrapper cannot have caused it: it
  scales `_stuckT` ONLY while fighters[0] is in `'getup'`, and this fighter never entered
  getup in the scenario (e7n 0). Same signature as Lane A's own batch-2 interruptions. The
  authoritative no-regression evidence is the lift_truth run (all 6 scenarios), not this flake.

## Visual proof (BANNON ITSELF — no console/emulator frames)

All five strips eyeballed by the lane agent (2026-11-20). Real rigged bodies in the ring, no
stick figures. The look-check rule was applied: the gassed man must LOOK gassed, and he does —
the difference is in the bodies and the frame counts, not in any overlay.

- `evidence/getup_fresh_strip.png` — VERDICT: clean quick rise. Down (#0–#9), two rise frames
  (#11, #13, MF 0.005→0.020), standing (#15 idle). 1.10 s.
- `evidence/getup_gassed_strip.png` — VERDICT: the grind reads. Five rise frames (#10–#24) and
  still rising at the strip's end, MF 0.345→0.442 — the same rise takes 3.24× as many frames as
  fresh. The slump/wobble is subtle at this camera distance; the DURATION is the visible tell.
- `evidence/getup_collapse_strip.png` — VERDICT: the collapse reads. Down, grinding rise
  (#13–#19, MF 0.601→0.625), then #22 back to **falling** — up, struggle, down again.
- `evidence/taunt_rest_strip.png` — VERDICT: the rest reads. Showboat pose held #0–#11 with MF
  FALLING in the labels (0.300→0.282), then idle. The taunt is the rest, visibly.
- `evidence/ai_rest_taunt_strip.png` — VERDICT: the AI behavior change reads. GOLEM (AI, orange/
  blue) holds the arms-wide showboat #0–#12 while the player stands off at distance, then idle.
  MF 0.599→0.559. First attempt (--full frames) left him a dot in a wide arena shot — rejected
  by the lane agent under the look-check rule and re-shot with a P2-centred clip.

Run JSONs alongside the strips in `evidence/`: batch 1 (taunt + void ai_probe), batch 2 (AI
picks/pacing/rest-taunt, rebound, whip), batch 3b (getups after the watchdog fix), batch 4 (AI
botch + Lane A subset), lift_truth regression (6/6), the visual run, and the AI visual run.

## Verified moves / retarget flags

This lane's paths are procedural (getup clock, rebound drive, taunt playback, AI tree) — no
retargeted clips. No retarget problem was observed. (If one appears during review, it goes here
with frames.)

## Design inputs used (docs/physics-references/synthesis.md)

DI-01 (one condition read: `available(m)` — the AI's "what can I afford"), DI-03 (botch impulses
capped — inherited via `crumpleToRagdoll`, no launch), DI-24 (taunt/comeback beat as recovery —
plan default), DI-26 (botch-frequency knob — `EX.severity`, default 1.0, untouched), DI-27
(model-decided outcomes, never dice — collapse-on-getup, AI botches). P1 (never tune the struggle
out), P3 (honest input, physical outcome — the AI's picks still go through the real paths).

## Explicit deferrals / known limits

- **Taunts rest-or-cost is STILL OPEN for Mars** (see the top of this handoff). The plan default
  is implemented; his call flips it.
- **Ringtoss (zoneAction CASE 1 / hammer over-the-top) has no exertion effort.** It sets
  `state='deliver'` + `_slamPending` directly without calling `grappleDeliver`, so Phase 1's
  delivery effort never engages. That is a delivery-family gap (Lane A's family), not Phase 7's
  to fix — noted here for a later lane.
- **Native twin: DEFERRED** (plan-sanctioned, same as Lane A). The Phase 7 logic has no native
  mirror; the JS model is the reference.
- **General sprinting cost is Lane B's** (Phase 3 run-up). This lane charges rope running
  (rebound) only; a SHIFT+dir sprint outside a rebound is untouched.
- **The AI never whips** (no BT whip node — the whip is player input + scripted comeback beats).
  The whip hook covers every whip path, so it will cover an AI whip if one is ever added.
- **AI grapple-move choice is minimal in the base game** (the BT grabs, then auto-delivers
  `signature` at stage 3) — so the move-choice weighting lands on the strike pools, where the
  AI actually chooses. Grapple botch-more is verified through the AI attacker's efforts.

## For the coordinator / later lanes

- Hook order: `BANNON_EXERT7` wraps the FINAL `Fighter.prototype.update` / `zoneAction` /
  `updateAI` / `window.aiEquippedOrPool` at load (it is the last brick in both files). A later
  brick that re-wraps those methods wraps the exertion-7 wrappers — composition holds as long as
  each wrapper calls through.
- `E7.TUNE` holds every Phase 7 tuning constant in one place. `EX.severity` stays the one
  botch-frequency knob — do not add a second.
- The AI read exists for any future picker: `E7.costOf(move, kind)` + `EXERT.state(f).available`.
