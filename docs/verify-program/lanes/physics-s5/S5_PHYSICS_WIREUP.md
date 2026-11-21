# S5 Physics Wire-Up — four studies, one coherent package

**Lane:** physics-s5 · **Date:** 2026-11-19 · **Branch:** `muse/s5-physics-wireup`
**PR:** [#144](https://github.com/mhvnsnt/Bannon/pull/144) vs `muse/m5-physics-seam` (PR #130's branch — see Branch note below)
**Head:** `6c5f6acfc67237e76477a2de8defb807f4fad528` (1 commit, +4395/−1, 38 files, mergeable)
**Design doc (in the PR):** `docs/physics/S5_PHYSICS_DESIGN.md`

## Visual proof

![Reconciled physics architecture](s5_physics_architecture.png)

*The reconciled model: one decision layer (BANNON_LIFTPHYS) on top, three execution layers below it, each governing its own domain. SVG: `s5_physics_architecture.svg` (also in the PR under `docs/physics/`).*

![Counter / kickout / Condition / KO formulas with example values](s5_physics_formulas.png)

*The pinned formulas with the exact values the tests pin: counter 75.0% / 69.4% / 30.2% / 2.0%; kickout presses 24 / 15 / 8 / 6 at Condition 0 / 0.5 / 0.875 / 1; Condition 0.875 / 0.325 / 0.125; KO down times 3 / 4 / 5 / 6 s. SVG: `s5_physics_formulas.svg` (also in the PR under `docs/physics/`).*

## The one hard design problem — reconciliation

CPW, HFF, and Gang Beasts disagree about what a wrestler IS:

- **CPW** — animation↔ragdoll STATE SWITCH: animated while conscious, ragdoll when incapacitated, blend back. Explicitly NOT active ragdoll.
- **HFF** — FULL ACTIVE RAGDOLL always, no animation clips: forces/torques every step.
- **Gang Beasts** — procedural physics animation: pose targets + torque alignment on a 21-rigidbody ragdoll, zero joint motors.

S5 assigns each model to the layer where it belongs. **ONE model, three layers:**

1. **Move execution is CPW's state switch.** Bannon's moves are animation-driven with physics on top (M5's seam already routes DataTable moves through Lift/Struggle/Exertion/Balance gates). Full active ragdoll during a move would destroy choreography precision; the state switch keeps the clip authoritative while the wrestler is conscious and hands the body to the ragdoll only when incapacitated, blending back on recovery.
2. **Grab/climb/loose play is HFF's force layer, executed UNDER BANNON_LIFTPHYS.** HFF has no stamina/strength gating — Bannon's decision layer is the one HFF never had. HFF supplies force execution (weld grabs, lift-by-force, throws); BANNON_LIFTPHYS decides whether/how it goes and what it costs. A refused grab never forms; a botched lift releases the weld into a fall.
3. **Floppiness/stiffness is GB's torque-authority dial.** Bannon's existing `PDJoint::blend` (kp 900 / kd 60) IS the dial — full authority during posed move phases, near-zero during sells/KO, ramping during recovery.

Full write-up with the conflict-resolution table: `S5_PHYSICS_DESIGN.md` §1.

## What was wired, per study

### S1 — Neckbreaker / UVPW deep (S1_NECKBREAKER_UVPW_DEEP.md)

- **Combat graph, Phase 1 (S1 §4.12)** — `UBannonCombatGraph` (BannonCore, on the match manager): content-driven graph, three-input signature (intent gameplay tag + instigator state + target state, both reusing `EBannonOpponentState`), context tags as entry points, GAS-coupled. The resolver's `ResolveViaGraph` consults it first and falls back to the typed entries. Phase 2 moves the typed entries' routing into graph data; Phase 3 removes the typed entries. (Note: the task's "S1 §1" pointer for the combat graph is a slip — §1 is the pre-match Shot Caller; the graph is §4.12.)
- **Pre-match Shot Caller UI/flow + data (S1 §1)** — `UBannonPreMatchSpotCaller` (BannonCore, on the match manager): set-piece catalog (6 entries, `assets/data/prematch/set_pieces.json` — incl. the 4-stacked-tables set piece and the six-table scaffolding max per S1 §4.27), call-out flow (3 picks per side, 1P = player picks + AI agrees), shared match-points pool fed by the resolver (Flow events, weapon hits, big bumps), threshold unlock + spawn at pre-defined placement during a camera cut, three-slot tracker (Pending → Armed → Hit | Missed), promoter bonus to BOTH fighters via the existing GAS path, tagged `Bannon.ShotCaller.PreMatchSpot`. Built on M5's native planned-spot queue (`PlanSpot`/`StartNextPlannedSpot`) — the queue was NOT rebuilt. The UMG widget is Blueprint work (not in this PR) — the component exposes the contract.
- **Ghoul system (S1 §2)** — `UBannonGhoulMeter` + `UBannonGhoulFeed` (BannonCore, one per fighter): meter 0–100, no decay (weapon hit +8, weapon spot +20, feed tick +2/s — BANNON TUNING, S1 gives no numbers); 3 pose-gated finisher slots, meter cost 100, meter resets to 0; templates in `assets/data/ghoul/ghoul_finishers.json` (Weed Whacker, Kenzans, Needles — per-wrestler assignment is follow-up; each is its own named move per Mars's variation rule). A finisher plays the cinematic close camera on the VICTIM (camera director's `TriggerCloseUp`) and leaves a lingering effect (DoT + weakened) that NEVER ends the match (the bleed clamps at 1 HP). The feed is its own component per S1 §2.3 (lockup → rear hold → headlock, 3 s/stage, context spots from nearby environment features).

### S2 — Casual Pro Wrestling (S2_CASUAL_PRO_WRESTLING.md)

All 4 P0 items, plus the supporting laws:

- **Body Description** — `bannon_body.h`: 15-part ragdoll, volume×density mass (CPW/MIT CCCP densities), 146 POI anchors, reach + grapple range (93.5% of combined reach, 120° FOV). POI count: the prose expansion yields 146 named anchors, not CPW's 147 — one name is elided in the prose summary; kept honest rather than inventing a name. Script-verified: 147 enum entries including the `BODY_POI_COUNT` sentinel.
- **Animation↔ragdoll state switch** — `bannon_stateswitch.h`: BodyState machine (Animated / Selling / Ragdoll / Recovering), torque authority per state, recovery ramps, ragdoll steering + roll-out, ragdoll-as-weapon gate.
- **Counter formula** — `bannon_counter.h`: CPW-published EXACT — 2% floor, 75% ceiling, six biases (timing / mash / skill / momentum / dizzy / energy), Irish Whip +0.10 lockup bonus, AI sigma 0.2 s.
- **Condition / 3-stat model** — `bannon_condition.h`: Health/Energy/Momentum → one coefficient, weights per scenario, momentum events + decay, effective skill, energy gates, dizziness (weak damage can't dizzy; heavy +25% remaining, capped at reset).
- **Supporting:** `bannon_kickout.h` (8 taps/s cap, presses curve round(24−18×C); mash feeds the pin reserve via `pinKickoutWithMash`; submission mash feeds resistance — the organic tap-out is preserved per the owner veto in `bannon_referee.h`), `bannon_botch.h` (skill gate slope 0.5 cap 0.25, rope-run cap 0.35, springboard cap 0.40, energy floor 0.25, "NOPE" event naming), rope over-the-top detection in `bannon_rope.h` (0.25 s confirm window).

### S3 — Human Fall Flat (S3_HUMAN_FALL_FLAT.md)

`bannon_grab.h`, `bannon_rope.h`, `bannon_safety.h`, `bannon_ko.h` (impulse window): weld grab (20,000 N break), over-extension 2.45 m, anti-mat gates (dot 0.7 static / 0.4 rigidbody; depth 0.2 / 0.05 m), re-grab delay (0.1 + 0.14×|pitch|/80 s), lift-by-force (200 N push / 500 N lift, 1 m half-distance falloff, 50/50 reaction), impulse-KO threshold 30 (two-frame window, head ×2 / torso ×1 / limbs ×0), rope chains (10 segments × 20 kg, ±20° joints, projection 0.02 m), safety governors (velocity-delta clamp 1000 m/s², NaN/huge-force rejection).

**Every HFF-sourced constant is marked [HFF-PROVISIONAL]** in code comments — S3's numbers come from a public decomp mirror, NOT re-verified against the sourced build's DLL (download only 54% partial). Re-verification (S3 §6.1) is a follow-up, blocked on the disk freeze.

### S4 — Gang Beasts (S4_GANG_BEASTS.md)

`bannon_stateswitch.h` (torque authority), `bannon_ko.h` (velocity damage + KO rules), `bannon_grab.h` (grab break 15,000 as a tune-down candidate, stamina drains 5/20/50), `bannon_safety.h` (angular cap, global baseline): gravity −20 m/s², 50 Hz, solver 8/5, angular cap 7 rad/s (OBSERVED), velocity damage (min 1.0 m/s, part multipliers normalized to torso = 1.0: head 1.25 / limbs 0.75 / hands 0.5, k=1.5 pins the 5 m/s chest punch to the reference hit of damage 6), KO (HP 100 pool in GB terms, single-frame > 40 damage instant KO, +1 s per recent KO capped at 6 s, decay 0.1/s while awake, mash-to-wake, post-wake reduction ~2–4 s, KO = zero forces).

## Key decisions (with rationale)

- **Branch stacking:** S5's branch is parented on `muse/m5-physics-seam` (head `0a3ab68a`), NOT main — because M5's seam + W5's resolver don't exist on main. PR base = `muse/m5-physics-seam`, retargetable to main after #117/#130 merge. Same deviation M5 made, same reason. (The task said "PR vs main"; this is the honest deviation, stated in the PR body.)
- **KO spike in poise terms:** GB's 40-damage spike = 40% of max pool; in Bannon HP units that would be impact 500 (unreachable), so it maps to poise (100 pool, 2× impact) → impact 20, a finisher-level hit.
- **Velocity damage normalized:** GB part multipliers normalized to torso = 1.0 to preserve ratios on Bannon's scale. Bannon's existing `zoneImpactMultiplier` (head 1.5, core 1.0, proximal 0.85, distal 0.7) stays as the shockwave-routing table; unification is a future pass.
- **Angular cap:** 7 rad/s (GB, stricter) wins over HFF's 10 rad/s.
- **Kickout vs owner veto:** `bannon_referee.h` states the submission tap-out is organic, "never a timing minigame (owner veto)". Reconciled: mash feeds resistance in `submissionStep` (input energy, organic law still decides); mash feeds the reserve for pins/mounts via `pinKickoutWithMash`. The existing `pinKickout` law is untouched.
- **Rules wrapper:** ONE wrapper file `Rules_bannon_physics_s5.cpp` including all 10 new headers in one TU, instead of 10 one-line files (deviation from one-wrapper-per-header pattern, same coverage — the laws cross-include, so one TU is the honest compile check).
- **Rope:** Bannon already has `UBannonVerletRopesComponent` on the match manager — the rope law is the parameter/tuning home for it, not a replacement.
- **Ghoul feed:** two components per S1 §2.3 — feed is a mode with its own lifecycle; the meter is a number.
- **Per-fighter Momentum NOT added to the fighter** (scope discipline): the native Condition law exists, but the UE fighter field + resolver feed is a follow-up — a bare float with no writers would be dead state.
- **Ghoul close-up binding:** NOT wired in the match manager (no camera director exists on the manager) — the level Blueprint binds `OnGhoulFinisher` to the camera director's `TriggerCloseUp`. Documented in the meter header.

## File list (38 files in PR #144)

| Area | Files |
|---|---|
| Native laws (10) | `native/include/bannon_body.h`, `bannon_condition.h`, `bannon_counter.h`, `bannon_kickout.h`, `bannon_botch.h`, `bannon_grab.h`, `bannon_ko.h`, `bannon_rope.h`, `bannon_safety.h`, `bannon_stateswitch.h` |
| Native test + build | `native/tests/test_s5_physics.cpp`, `native/CMakeLists.txt` (21st ctest target) |
| UE new (8) | `BannonCombatGraph.h/.cpp`, `BannonPreMatchSpotCaller.h/.cpp`, `BannonGhoulMeter.h/.cpp`, `BannonGhoulFeed.h/.cpp` (all under `unreal/Source/BannonCore/`) |
| UE rules wrapper (1) | `unreal/Source/BannonRules/Private/Rules/Rules_bannon_physics_s5.cpp` |
| UE modified (8) | `BannonCombatResolver.h/.cpp`, `BannonMatchManager.h/.cpp`, `BannonFighter.h/.cpp`, `BannonCameraDirector.h/.cpp` |
| Tags | `unreal/Config/DefaultGameplayTags.ini` (5 new tags) |
| Data (2) | `assets/data/ghoul/ghoul_finishers.json`, `assets/data/prematch/set_pieces.json` |
| Docs + diagrams (5) | `docs/physics/S5_PHYSICS_DESIGN.md`, `s5_physics_architecture.png/.svg`, `s5_physics_formulas.png/.svg` |
| North-star map (1) | `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` (S5 update note + S5 section + verification note) |

## Test status — WRITTEN, NOT RUN (honest)

`test_s5_physics.cpp` has 10 check groups, one per law, following the `test_m5_physics_seam.cpp` pattern (printf `[ok]`/`[FAIL]`, fails counter, return 1 on failure). Pinned values (all re-verified by hand-recomputation against the headers as written):

- Counter: perfect 0.75; worst (t=1.0) ≈ 0.02; mid example 0.3018; t=0.05 perfect rest 0.6939; timing t=0.125 → 0.6065; mash m=3 → 0.81; momentum 1 vs 1 → 0.9444.
- Condition (weights 0.25/0.50/0.25): fresh (1,1,0.5) = 0.875; wrecked-hot (0.2,0.1,0.9) = 0.325; wrecked-cold (0.2,0.1,0.1) = 0.125.
- Kickout presses (round(24−18×C)): C=1 → 6; C=0.5 → 15; C=0 → 24; C=0.875 → 8.
- Reference body mass 57.5902 kg; hips 20.576464 kg; reach 0.77 m; grapple range 1.4399 m.
- KO down times: 1st 3 s, 2nd 4 s, 3rd 5 s, 4th 6 s (cap); after 30 s awake from 6 s → 3.0 s; after 60 s awake → fully reset.
- Velocity damage (k=1.5): 5 m/s chest = 6.0 (reference hit); 5 m/s head = 7.5; 8 m/s diving headbutt to head = 26.25; 0.8 m/s = 0.0.
- Re-grab delay: pitch 0° → 0.1 s; 40° → 0.17 s; 80° → 0.24 s.
- Velocity-delta clamp per 120 Hz step: 8.3333 m/s. Skill botch chance (skill 50 vs required 70) = 0.1. Rope rest length 10×0.6 = 6.0 m. Ghoul meter example: 5 weapon hits (8 each) + 10 s feed (2/s) = 60.

**Why not run:** the sandbox barred builds (an execution-risk check on the git fetch, same block that barred M5's run). **Do not call the tests verified until another session runs them — the Oracle VM is the run target.** The hand-recomputation caught two real bugs before push: the KO first-down was 4 s instead of 3 s (missing `KO_MAX_DOWN_BASE_SEC = 2.0f` pre-first-KO value — fixed), and the mid-recovery timing tick count was wrong (6×0.1 s ticks gave authority 0.32, not 0.4375 — changed to 5×0.15 s ticks, exact).

**UE side is STRUCTURAL ONLY** — no toolchain in the sandbox, so no UE code was compiled here. The first real UE compile is the UE5/Lyra build program's job.

## Verification results

- **Structural verification:** `verify_s5_structural.py` — **449 checks pass, 0 fail.** Covers: file inventory (38 files), native include resolution, no name collisions with existing native headers (25 type names + 100+ function names), test-called names defined, CMakeLists wiring, rules wrapper includes all 10 headers, UE cross-references (graph/prematch/ghoul/resolver/manager/fighter/camera APIs all resolve to real signatures), tag names match, JSON validity + schema match against the UE structs (incl. the six-table max and the 4-stacked-tables piece), brace/paren balance on all new C++ files, scope guards (no web-upgrade/Grok/HTML references, no secrets).
- **Push verification:** all 38 files present in the pushed commit with matching blob SHAs (re-fetched the recursive tree after the push).
- **PR verification:** PR #144 open, mergeable: true, 1 commit, +4395/−1, all 38 files in the diff with the expected added/modified statuses. `mergeable_state: unstable` — CI is billing-blocked (Actions minutes exhausted ~Nov 5), so no checks run; that is the pre-existing CI state, not a conflict.
- **Diagrams:** both PNGs visually inspected after rendering; layout bugs found and fixed (white-on-light text, footer overflow, title collisions, clipped annotations). SVGs validated as XML. SVG and PNG are generated from the same computed values, so they cannot drift.

## What is still missing (follow-ups — also in design doc §9)

- **Tests need a real run** (Oracle VM) — see above.
- **HFF constants need re-verification** against the completed download (S3 §6.1) — blocked on the disk freeze; all marked [HFF-PROVISIONAL].
- **CPW exact values still unrecovered** (S2 §19): ragdoll muscle strengths, exact energy-cost tables, Condition weights per scenario, lift formula constants, dizziness durations, friction coefficients, rope-sim parameters, kickout presses-vs-Condition curve, chain-window widths, AI weights. My BANNON TUNING numbers stand in, marked as such.
- **GB gaps** (S4 §17.1): exact damage formula not fully recovered; liftStrength/groundSpeed/runForce runtime values not recovered; grab break 15,000 and stamina drains 5/20/50 are INFERRED.
- **UE resolver hooks** for the native counter/kickout/botch/velocity-damage/KO laws (the laws exist natively; the resolver doesn't call them yet).
- **Per-fighter Momentum** (UE fighter field + resolver feed).
- **Combat graph Phases 2–3** (typed entries' routing into graph data; then removal of the typed entries).
- **Ghoul weakened-multiplier read** in the resolver.
- **Rope-component parameter driving** (rope law → `UBannonVerletRopesComponent`).
- **Pre-match UMG widget** (Blueprint work — the component exposes the contract).
- **64-scanner body-fit editor tool** (the native header defines the contract it must fill).
- **Per-wrestler ghoul finisher assignment** (templates exist; real animations + assignments are follow-up).
- **UE compile** — first real compile is the UE5/Lyra build program's job.

## Lane artifacts

- Report: `~/workspace/bannon-verify-and-complete/lanes/physics-s5/S5_PHYSICS_WIREUP.md` (this file)
- Worktree (mirrors repo paths): `~/workspace/bannon-verify-and-complete/lanes/physics-s5/bannon/`
- Structural verification: `verify_s5_structural.py` (449 checks, all pass)
- Push script: `s5_push_api.py` (Git Data API, adapted from W3B)
- PR script: `s5_open_pr.py`
- Diagram generators: `make_diagrams.py` (matplotlib PNGs), `make_svgs.py` (programmatic SVGs)
- Diagram copies: `s5_physics_architecture.png/.svg`, `s5_physics_formulas.png/.svg`
