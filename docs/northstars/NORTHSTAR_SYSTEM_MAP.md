# NORTH-STAR SYSTEM MAP — Neckbreaker + Ultra Violence in Bannon

Date: 2026-11-19. Lane C (owner-assigned; Grok Bot declined the pull-in — see
`HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md`). Branch: `muse/owner-northstars`.

**W5 update (2026-11-19, verify-and-complete lane W5): the five systems below are
now WIRED into combat, not just built.** The audit found them complete with zero
callers; W5 built the caller — `UBannonCombatResolver` (BannonCore, on the match
manager), the resolution hub every typed entry fans out through (damage via
ApplyImpact, Shot Caller reports, Flow links, crowd feeds, stamina costs,
two-meter feeds). Attachments are in C++ now (match manager, fighter, arena).
See the per-row Status updates + the W5 section at the end of this file.

**M5 update (2026-11-19, verify-and-complete lane M5): the moves now play with
Bannon physics on top of them.** Mars's directive — get the actual moves from the
actual games wired up, then add the physics on top — landed as the move-execution
seam: `UBannonMoveExecutionPhysics` (BannonCore, on the match manager) runs every
wired move through lift / struggle / exertion / balance before the resolver routes
it (`ExecuteWiredMove`). The clips are choreography; the physics decides whether the
move completes, how much it costs, and what it does. Shot Caller now has BOTH forms:
pre-match planned spots (UVPW's form) + live impromptu calls (Bannon's form). See
the M5 section below + `docs/MOVE_EXECUTION_PHYSICS.md`.

**S5 update (2026-11-19, verify-and-complete lane S5): the four physics studies are
wired in as ONE coherent package.** CPW's animation↔ragdoll state switch governs
move execution, HFF's force layer governs grab/climb/loose play UNDER Bannon's
BANNON_LIFTPHYS decision layer (HFF has no stamina/strength gating — Bannon's is
the decision layer HFF never had), and Gang Beasts' torque-authority dial governs
floppiness/stiffness (`PDJoint::blend` IS the dial). Ten native law headers (Body
Description, Condition, the counter formula, kickout mash, botch gates, weld grab,
KO, rope, safety governors, state switch), the combat graph's Phase 1 (the resolver
consults it first, typed entries are the fallback), the pre-match Shot Caller
(UI/flow + data meeting M5's planned-spot queue), and the Ghoul system (meter +
headlock feed + finishers). HFF numbers are marked [HFF-PROVISIONAL] (decomp mirror,
not re-verified against the sourced DLL). See the S5 section below +
`docs/physics/S5_PHYSICS_DESIGN.md`.

**The short version:** neither game's files were obtained — both are unreleased
(Neckbreaker is TBA on Steam; Ultra Violence is on indefinite hold). So this lane built
their *design DNA* into Bannon from the deep-dive research, as Bannon's own systems in
Bannon's own engine. No copied code, art, text, names, or likenesses. Evidence log:
`VERIFICATION_2026-11-19.md` in this folder.

**The feel target (Mars, 2026-11-19):** the game should feel like everything WWE games
have always been missing, built on a commercial industry standard — the AKI / 2K / VPW2 /
King of Colosseum 2 moves and systems, driven by Bannon's physics (momentum, weight,
collision — not canned clips), with the Ultra Violence + Neckbreaker mechanics on top.
Shot Caller + Flow ARE that top layer. Spot steps key off move-library row ids (owned by
the move-data lanes) plus generic kinds, so the real move data slots straight in.

**Two pairs of eyes:** every row below shows the reference (the deep dive it came from)
next to the work (where it lives in the repo now). Read them side by side.

## Built this lane (P1, P2, P3, P4, P8)

| # | North-star system | Reference | Bannon home | Status |
|---|---|---|---|---|
| P1 | Shot Caller — live spot-calling | `ULTRAVIOLENCE_DEEP_DIVE.md` §7 | `native/include/bannon_shotcaller.h` · `unreal/Source/BannonCore/{Public,Private}/BannonShotCaller.{h,cpp}` · `native/tests/test_shotcaller.cpp` · `unreal/Source/BannonRules/Private/Rules/Rules_bannon_shotcaller.cpp` | BUILT + **WIRED (W5)**. Call a spot (≤6 steps, 20s window); execute in order for heat + multiplier (3-step spot: heat 57, mult 1.75x); off-script forfeits the bonus and raises chaos; AI booker picks spots by crowd heat/stamina; match record logged. Crowd feed: completion fires a new `SpotCompleted` crowd event (pop 8). Wiring: `UBannonCombatResolver` reports every resolved move (strike/grapple/weapon/dive/taunt/pin/whip/corner/turnbuckle/rope-run) with real zones from the arena; the component is attached to the match manager in C++. Move ids: AKI rows feed their AnimId; 2K rows pass -1 (kind/zone match) until the move-data lanes land row ids. GAS: real ability now — see below. M5: BOTH FORMS now — `PlanSpot` queues up to 8 pre-match spots (UVPW's form); `StartNextPlannedSpot` activates the next one at the bell or automatically after a planned completion; a planned spot that breaks does not auto-advance (the plan is dead). The queue lives in the native `ShotCaller` (fixed arrays, same style as the log), pinned by `test_m5_physics_seam`. |
| P2 | Combo/rhythm scoring incl. taunts (BANNON_FLOW) | `ULTRAVIOLENCE_DEEP_DIVE.md` §4 | `native/include/bannon_flow.h` · `unreal/Source/BannonCore/{Public,Private}/BannonFlowScorer.{h,cpp}` · `native/tests/test_flow.cpp` · `Rules_bannon_flow.cpp` | BUILT + **WIRED (W5)**. Timing-window chaining (1.1s, taunts 1.6s); 5-chain scores 65 vs 50 unchained (+30%); mistimed input or silence breaks the chain; taunts link and pay crowd heat; score weighted by the hit's kinetic multiplier. Wiring: one scorer per fighter (created in `ABannonFighter`'s constructor); the resolver reports every resolved input with the hit's kinetic weight, and `ExecuteReversal` / `GrappleGrab` report reversals / grabs directly. |
| P3 | Turnbuckle API + corner trap | `NECKBREAKER_DEEP_DIVE.md` §3 | `native/include/bannon_turnbuckle.h` · `unreal/Source/BannonCore/{Public,Private}/BannonTurnbuckleDeformationPhysics.{h,cpp}` (was an empty stub) · `.../BannonCornerTrappedStateMachine.{h,cpp}` (was an empty stub) · `native/tests/test_turnbuckle.cpp` · `Rules_bannon_turnbuckle.cpp` | BUILT + **WIRED (W5)**. Verified first: the doc-named `exposeTurnbuckle`/`trapInCorner`/`climbTurnbuckle` never existed in code. Real API now: `ExposePad` / `IsPadExposed` / `SmashInto` (padded 4.95 vs exposed 19.8 damage at 3 m/s / 100 kg — 4x), deformation accumulates until the pad knocks loose, bleed-risk hook; `TrapInCorner` / `AttemptEscape` (stamina-gated struggle) / `SmashTrappedVictim`. Wiring: the turnbuckle component is attached to the arena and the state machine per fighter in C++; the resolver's `ResolveWhipIntoCorner` traps and `ResolveTurnbuckleSmash` smashes AND applies the returned damage via `ApplyImpact`; fighter Tick runs `AttemptEscape` off the mash input. `climbTurnbuckle` is BUILT (W5) — see below. |
| P4 | Impact-driven ragdoll blend | `NECKBREAKER_DEEP_DIVE.md` §1–2 | `native/include/bannon_ragdoll.h` (`motorBlendAfterImpact` / `ragdollWeightAfterImpact`) · `native/include/bannon_rig.h` (`applyHit` uses it) · `unreal/Source/BannonCore/{Public,Private}/BannonRagdollComponent.{h,cpp}` (`ImpactBlendFromKinetic` / `ApplyJointHitFromKinetic`) · `native/tests/test_ragdoll_blend.cpp` | BUILT + **WIRED (W5)**. Blend curve recorded in the test: damage 0 → motor 1.00, 2 → 0.74, 6 → 0.35 (the old flat constant, preserved as the reference point), 12 → 0.16, 30 → 0.05. Light taps barely loosen a limb; finisher-level impacts go near-limp. Old `ApplyJointHit` (0.35 default) kept for Blueprint compat. Wiring: the kinetic blend lives in `ABannonFighter::ApplyImpact` (the damage choke point — every path incl. Blueprint gets it); the two flat call sites switched to the kinetic variants with curve-pinned damage values (grab 30 → 0.95, dodge 1.6 → 0.20; pinned by `test_w5_wiring`). No `ApplyJointHit` call sites exist in C++ to switch. |
| P8 | Crowd Momentum → performance | `NECKBREAKER_DEEP_DIVE.md` §4 | `native/include/bannon_crowd.h` · `unreal/Source/BannonCore/{Public,Private}/BannonCrowdCoupling.{h,cpp}` · `unreal/Source/BannonCore/{Public,Private}/BannonFighter.{h,cpp}` (`StaminaRegenMultiplier`) · `unreal/Source/BannonCore/{Public,Private}/BannonLaws.{h,cpp}` (`PinKickoutWithCrowd`) · `native/tests/test_crowd_coupling.cpp` · `Rules_bannon_crowd.cpp` | BUILT + **WIRED END-TO-END (W5)**. Verified first: crowd state fed NOTHING into wrestler stats — the loop was open. Now closed: dead room = regen 0.80x / damage 0.95x / kickout +0.00; hot room = regen 1.40x / damage 1.10x / kickout +0.15. Stamina regen fully wired AND called (fighter Tick calls `RegenStamina`); a `UBannonCrowd` is created in C++ on the match manager; the resolver reads `GetOutgoingDamageMult` on every hit and routes pins through `PinKickoutWithCrowd`; the resolver's Tick feeds the crowd per-frame (`FeedAction` — nothing in C++ called it before); `crowdFavor` has live readers (resolver `GetCrowdFavor` + KoC2 spec §3.1). |

Supporting edits: `native/include/bannon_universe.h` (new `CE_SPOT_COMPLETED` crowd event,
pop 8) · `unreal/Source/BannonCore/{Public,Private}/BannonCrowd.{h,cpp}` (matching enum
value + mapping) · `unreal/Source/BannonRules/{Public/BannonRules.h,Private/BannonRules.cpp}`
(header set v2, 19 headers) · `native/CMakeLists.txt` (5 new tests).

## Verification state (honest labels)

- **Native laws: CTEST-VERIFIED.** 19/19 tests pass locally (18 on main at the W5
  base + 1 new: `test_w5_wiring`, pinning the dodge/grab ragdoll-curve points, the
  1.10 crowd-damage ceiling, and ShotCaller move-id matching), run 2026-11-19 with
  cmake 3.28 / g++ 13.3. The P4 change did not move the existing rig test (the
  reference hit still lands on 0.35 by construction). (M5: `test_m5_physics_seam`
  is written and registered — 20 on this branch when it runs — but its ctest run
  was blocked in the M5 session by a system execution-risk check on the git fetch;
  do not call it verified until another session runs it.) (S5: `test_s5_physics`
  is written and registered — 21 on this branch when it runs — same block, same
  rule: every expected value was hand-recomputed against the headers instead, and
  two real bugs were caught that way; the Oracle VM is the run target.)
- **UE components: STRUCTURALLY_VERIFIED.** No UE toolchain exists in the sandbox, so no
  UE code was compiled here. Every component was written against the existing patterns it
  sits next to (BannonArena's native-header include, BannonCrowd's event mapping,
  BannonRagdollComponent's bridge comments, BannonLaws' forwarding style) and reviewed
  for include/UHT/delegate correctness — but the first real UE compile is still ahead,
  and it may find something. Do not call the UE side "verified" until it compiles.
  (W5: every new cross-reference was hand-checked against the header it calls — the
  resolver, the fighter/manager/arena attachments, the climb, and the GAS ability all
  resolve to real signatures — but that is still structural, not a compile.)
- **Bannon CI is billing-blocked** (Actions minutes exhausted ~Nov 5) — local checks only.

## W5 wiring (2026-11-19) — what the audit found missing, now built

- **The hub:** `UBannonCombatResolver` (`unreal/Source/BannonCore/`) — the resolution
  C++ never had. Typed entries for strike / grapple / weapon / dive / taunt /
  reversal / rope-run / whip-into-corner / turnbuckle smash / pin, each fanning out
  to Shot Caller + Flow + crowd + stamina + two-meter. All BlueprintCallable, so
  the Blueprint combat that exists today calls these instead of doing ad-hoc damage.
- **Attachments (C++ `CreateDefaultSubobject`):** match manager gets `UBannonCrowd` +
  `UBannonShotCaller` + `UBannonCombatResolver` + `UAbilitySystemComponent`; each
  fighter gets `UBannonFlowScorer` + `UBannonCrowdCoupling` +
  `UBannonCornerTrappedStateMachine`; the arena gets
  `UBannonTurnbuckleDeformationPhysics`. The components' BeginPlay auto-find scans
  stay as the Blueprint fallback.
- **`climbTurnbuckle` — BUILT.** `UBannonALSMovementComponent::ClimbTurnbuckle`
  (corner 0..3, must start near the post; climbs to the perch at post top +
  rope height, faces the ring centre, waits in `TopRope` state for the dive
  system; `DismountTopRope` gets back down). `ABannonFighter::ClimbTurnbuckle`
  forwards to it.
- **Real GAS ability — BUILT.** `UBannonShotCallerAbility` (`UGameplayAbility`,
  AbilityTag `Bannon.ShotCaller.SpotCompleted`): the match manager grants it and
  the Shot Caller's `OnSpotCompleted` delegate activates it; it holds
  `Bannon.ShotCaller.SpotBonus` on the ASC for 10 s and the resolver reads the tag
  as its x1.10 damage window. `GameplayAbilities` (+ `GameplayTags`,
  `GameplayTasks`) added to `BannonCore.Build.cs` (public dep — the ability's
  public header includes GAS types); tags registered in
  `unreal/Config/DefaultGameplayTags.ini`. The bonus rides as a loose tag because
  Bannon has no attribute set yet for a GameplayEffect modifier to target — when
  attributes land, this becomes a duration GE and the resolver's tag read stays.
- **Move ids:** AKI rows feed their AnimId into spots today; 2K rows pass -1
  (kind/zone match) until the move-data lanes land row ids.
- **Blueprint caveat (from the audit, still true):** Blueprints are binary and
  unauditable from source. If a Blueprint already called `ReportMove` /
  `ReportInput` / `RegenStamina` or attached these components, the C++ wiring
  here runs ALONGSIDE it — a Blueprint that also calls `RegenStamina` per tick
  would double-regen stamina, and a Blueprint that also reports moves would
  double-report. First UE-editor pass should check for that duplication.

## M5 move-execution seam (2026-11-19) — the physics on top of the wired moves

- **The seam:** `UBannonMoveExecutionPhysics` (`unreal/Source/BannonCore/`, on the
  match manager, wired into the resolver). A move request (a DataTable row,
  referenced by MoveID) flows into `UBannonCombatResolver::ExecuteWiredMove`, which
  runs it through the seam BEFORE the choreography plays: (1) LIFT — the native
  lift sim (`liftStep`: muscle fatigue + Hill hoist + balance pendulum) for moves
  whose EngineKey hoists the victim (18-key table, `UPROPERTY`, row-driven);
  (2) STRUGGLE — the victim's resistance (`liftResistance`), integrated in the
  sim for hoists, the lock-on verdict for submissions (crank vs resist through the
  `submissionStep` law's own net), the kickout law for pins; (3) EXERTION — the
  row's `StaminaCost` + the hoist drain (16/s × MA) + the botch cost, spent through
  the existing `SpendStamina` path, with fatigue (MF) persisting across moves;
  (4) BALANCE — post-move stability from the sim's teeter / the botch knockdown /
  the predicted crumple (UE poise rule: 2× impact). Every move kind flows through
  all four gates (Mars's extension); a gate that does not apply records
  `NotApplicable`, never silence. The clips are choreography; the physics decides
  whether the move completes, how much it costs, and what it does.
- **Degrade path:** a failed lift degrades or fails through the sim's own outcomes —
  Dropped (the victim falls from height, the attacker stays up), Collapse / Crash
  (both men go down), Stall (never got him up). Botch damage comes from
  `botchRelease` (HP units, converted to impact units before `ApplyImpact`) and
  applies directly — no typed path, no Shot Caller report, no Flow link (the called
  step did not happen) — with a `BotchOrStall` crowd reaction at the victim.
- **Shot Caller, both forms:** `PlanSpot` (pre-match, up to 8 queued) +
  `StartNextPlannedSpot` (at the bell, or auto-advanced after a planned completion);
  a planned spot's window does not run until it activates, and a broken plan does
  not auto-advance. `ResetForMatch` clears the plan — the booking flow plans the
  card after match setup. `FBannonSpot.bPlanned` marks the form.
- **Native additions:** `LIFT_STAMINA_DRAIN_PER_SEC` = 16.0 + `liftStrengthRatio`
  in `bannon_solvers.h` (homed from their docs — not invented); the planned-spot
  queue in `bannon_shotcaller.h`. Pinned by `test_m5_physics_seam.cpp` (written,
  not run in the M5 session — see Verification above).
- **Proof set:** the 10 AnimId-linked 2K moves (core_stunner, piledriver,
  multiple_german_suplex, german_suplex_pin, german_suplex, frog_splash,
  ankle_lock, gore, spear, senton_splash) — row-driven, nothing hardcoded; the
  seam works on all 181 rows today (it reads the row, not the clip). Full design:
  `docs/MOVE_EXECUTION_PHYSICS.md`.
- **Blueprint caveat (new):** if a Blueprint calls `ExecuteWiredMove` AND a typed
  entry for the same move, stamina is spent twice (the typed entry spends the row
  cost both times). Each move goes through ONE entry — first UE-editor pass must
  check.

## S5 physics wire-up (2026-11-19) — the four studies, one coherent package

- **The reconciliation (the one hard design problem):** CPW, HFF, and Gang Beasts
  disagree about what a wrestler IS (state switch vs full active ragdoll vs
  procedural torque animation). S5 assigns each model to the layer where it
  belongs — one model, three layers. Move execution is CPW's STATE SWITCH
  (animated while conscious, ragdoll when incapacitated, blend back — explicitly
  NOT active ragdoll, so move choreography stays precise). Grab/climb/loose play
  is HFF's FORCE LAYER (weld grabs, lift-by-force, throws) executed UNDER
  BANNON_LIFTPHYS — HFF has no stamina/strength gating, and Bannon's decision
  layer is the one HFF never had (a refused grab never forms; a botched lift
  releases the weld into a fall). Floppiness/stiffness is GB's TORQUE-AUTHORITY
  DIAL — `PDJoint::blend` IS the dial (1.0 posed, 0.0 limp, ramping in recovery).
  Full write-up: `docs/physics/S5_PHYSICS_DESIGN.md` §1, with the architecture
  diagram (`docs/physics/s5_physics_architecture.svg/.png`).
- **Native laws (10 headers, `native/include/bannon_*.h`):** Body Description
  (15-part ragdoll, volume×density mass, 146 POIs, reach/grapple range — S2 §3,
  MIT CCCP numbers); Condition (Health/Energy/Momentum → one coefficient, weights
  per scenario — S2 §4); the counter formula (CPW-published EXACT: 2% floor, 75%
  ceiling, six biases — S2 §9); kickout mash (8 taps/s, 6–24 presses by Condition
  — S2 §11); botch gates (skill/rope-run/springboard — S2 §5); weld grab +
  lift-by-force (S3 §4, S4 §6–§7); KO (impulse trigger + damage spike → one down
  state, velocity damage — S3 §4.8, S4 §9–§10); rope verlet sim + over-the-top
  detection (S3 §4.10, S2 §12); safety governors (angular cap 7 rad/s — the
  reconciled choice over HFF's 10 — velocity-delta clamp, NaN rejection — S3 §3,
  S4 §3); state switch (S2 §2, S4 §4.4/§12, S3 §4.6/4.7). Pinned by
  `test_s5_physics.cpp` (written, not run in the S5 session — see Verification
  above). Formulas chart: `docs/physics/s5_physics_formulas.svg/.png`.
- **Combat graph, Phase 1 (S1 §4.12):** `UBannonCombatGraph` (BannonCore, on the
  match manager) — content-driven graph, three-input signature (intent gameplay
  tag + instigator state + target state, both states reusing
  `EBannonOpponentState`), context tags as entry points, GAS-coupled. The
  resolver's `ResolveViaGraph` consults it first and falls back to the typed
  entries. Phase 2 moves the typed entries' routing into graph data; Phase 3
  removes the typed entries.
- **Pre-match Shot Caller (S1 §1):** `UBannonPreMatchSpotCaller` (BannonCore, on
  the match manager) — the UI/flow + data side meeting M5's native planned-spot
  queue (it does NOT rebuild the queue). Set-piece catalog (6 entries,
  `assets/data/prematch/set_pieces.json` — incl. the 4-stacked-tables set piece
  and the six-table scaffolding max); call-out flow (3 picks per side, 1P = player
  picks + AI agrees); shared match-points pool fed by the resolver (Flow events,
  weapon hits, big bumps); threshold unlock + spawn at pre-defined placement
  (during a camera cut); three-slot tracker (Pending → Armed → Hit | Missed);
  promoter bonus to BOTH fighters via the existing GAS path, tagged
  `Bannon.ShotCaller.PreMatchSpot`. The UMG widget is Blueprint work (not in this PR).
- **Ghoul system (S1 §2):** `UBannonGhoulMeter` + `UBannonGhoulFeed` (BannonCore,
  one per fighter). Meter 0–100, no decay (weapon hit +8, weapon spot +20, feed
  tick +2/s — BANNON TUNING); 3 pose-gated finisher slots, meter cost 100, meter
  resets to 0; templates in `assets/data/ghoul/ghoul_finishers.json` (Weed Whacker,
  Kenzans, Needles — per-wrestler assignment is follow-up). A finisher plays the
  cinematic close camera on the VICTIM (camera director's `TriggerCloseUp`) and
  leaves a lingering effect (DoT + weakened) that NEVER ends the match (the bleed
  clamps at 1 HP). The feed is its own component (lockup → rear hold → headlock,
  3 s/stage, context spots from nearby environment features).
- **Wiring:** the resolver feeds the Ghoul meter on weapon hits and the pre-match
  pool on Flow events / weapon hits / dives; the match manager creates the graph +
  pre-match caller and binds `OnSetPieceHit` to the GAS ability; the fighter gets
  a Ghoul meter + feed; the camera director gains `TriggerCloseUp` + the
  off-screen swap window (a general service, not a Ghoul-only trick). Tags:
  `Bannon.Ghoul.*` + `Bannon.ShotCaller.PreMatchSpot`. Rules wrapper:
  `Rules_bannon_physics_s5.cpp` (one TU, all ten headers).
- **Provenance (honest labels):** CPW numbers are published-exact; GB numbers are
  observed (grab break + stamina drains INFERRED); HFF numbers are
  [HFF-PROVISIONAL] — decomp mirror, re-verification against the completed download
  pending (S3 §6.1, blocked on the disk freeze); everything else is BANNON TUNING,
  marked in the code. Full table: `S5_PHYSICS_DESIGN.md` §5.

## The KoC2 connection (recorded per the parent's note)

King of Colosseum 2 (Lane E) has a crowd-psychology system where you **please the crowd
to advance** — the same idea as P8's crowd-momentum coupling, from the other direction.
P8 spends crowd energy on in-match performance; KoC2 spends it on career advancement.
Both read the same number: `crowdFavor` (0..1) in `bannon_crowd.h` is the shared
currency. When the KoC2 crowd-psychology data lands, it should read `crowdFavor` (via
`UBannonCrowdCoupling::GetCrowdFavor`) rather than inventing a second crowd score — one
crowd, two directions.

## Not built this lane — precise build plans

| # | System | Reference | Build plan (home named) |
|---|---|---|---|
| P5 | Light tubes + rope tangle | UV §3, §5; NB §3 | (a) Light tubes: new `shatter` weapon instances with particle + bleed hooks — home is the weapon system (`native/include/bannon_weapon.h` + `BannonDynamicObjectShattering`); the shatter class already exists (49 refs). (b) Rope tangle: new grapple position on the rope kinematics — home is `BannonDynamicRope` + a `Tangled` state on the corner/grapple state machine, escape struggle reusing `cornerEscapeStep` from `bannon_turnbuckle.h`. Acceptance: light-tube strike shatters with debris + damage; a whipped opponent can end tangled with a working escape. |
| P6 | Deathmatch logistics pack | UV §1, §3, §5; NB §3 | (a) Create-A-Ring: per-side rope config (normal / barbed / none / light-tube) + layered destruction (mat → boards → wire netting) — home is `ABannonArena` + `native/include/bannon_arena.h` (new `RingSide` config struct + `RingLayer` state). (b) Crowd-thrown weapons — home is `BannonCrowdWeaponHandoff` (already exists; needs the throw event + spawn wiring). (c) Table scaffolds — home is the table/ladder physics (`BannonDestructibleAnnounceTables` + `tableImpact` law). (d) Dive height tiers — dive height becomes a real parameter on the dive system (balcony 20ft / ladder 20ft / top-rope tiers on the existing damage curve). Acceptance per the gap plan. |
| P7 | Create-A-Weapon authoring | UV §2 | Player-facing builder on the 34 classified weapons: pick base + modifications (barbed, electrified, taped fists…) with stat tradeoffs — home is the weapon system + creation suite (`BANNON_CAW_FRONT` / `BANNON_CREATION_SUITE`). The classification exists; the authoring UI does not. Acceptance: a built weapon appears in-match with its stats and persists in the moveset. |
| P9 | Overexertion extended | NB §2 | Apply the `BANNON_LIFT_CHECK` struggle model (`native/include/bannon_grapple.h` lift sim) to rope-break escapes, kickouts, and submission escapes. Rope-break: reuse the `cornerEscapeStep` pattern with rope-distance as the progress bar. Kickout: the native `pinKickout` already takes stamina fraction — thread the struggle model's fatigue into it. Submission: `submissionStep` in `bannon_referee.h` already drains stamina — add the lift-style balance/fail states. Acceptance: a gassed wrestler fails a heavy kickout they would make fresh; the attempt still costs stamina. |

## IP guardrails (from the gap plan — followed)

- No real wrestler names/likenesses, no real promotions, no trademarked terms. Systems
  and design DNA only. (The deep dives name real deathmatch wrestlers as a warning —
  none of those names appear in any file this lane wrote.)
- No copied code, art, or text — everything is re-implemented from described mechanics
  in Bannon's own engine and universe.
- No partnership claims. Outreach got no response as of 2026-10-05.
- "Shot Caller", "Flow", "Crowd Momentum" are generic descriptive names for the
  mechanics as described in public sources, implemented originally here.

## What still needs Mars's call

- The GameplayAbilities module dep + real GAS ability and `climbTurnbuckle` are DONE
  (W5, above). What is left is the first real UE compile (needs a machine with the UE
  toolchain), and whether to build P5–P7/P9 next or wire the arriving AKI/2K/VPW2/KoC2
  move data into Shot Caller spots first (the lane's recommendation: move data first —
  spots get dramatically better the moment they can name real moves). (W5 note: P5–P7/P9
  are built on the stacked `muse/w5-northstars-p5-p9` branch; move-data row ids still
  wait on the move-data lanes.)
- (M5) The move-execution seam + planned Shot Caller spots are DONE (above) on the
  stacked `muse/m5-physics-seam` branch — retarget to `main` after #117 merges. The
  M5 native test still needs its ctest run (blocked in the M5 session, see
  Verification above), and the first real UE compile is still ahead.
