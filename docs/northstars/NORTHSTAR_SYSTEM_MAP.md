# NORTH-STAR SYSTEM MAP — Neckbreaker + Ultra Violence in Bannon

Date: 2026-11-19. Lane C (owner-assigned; Grok Bot declined the pull-in — see
`HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md`). Branch: `muse/owner-northstars`.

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
| P1 | Shot Caller — live spot-calling | `ULTRAVIOLENCE_DEEP_DIVE.md` §7 | `native/include/bannon_shotcaller.h` · `unreal/Source/BannonCore/{Public,Private}/BannonShotCaller.{h,cpp}` · `native/tests/test_shotcaller.cpp` · `unreal/Source/BannonRules/Private/Rules/Rules_bannon_shotcaller.cpp` | BUILT. Call a spot (≤6 steps, 20s window); execute in order for heat + multiplier (3-step spot: heat 57, mult 1.75x); off-script forfeits the bonus and raises chaos; AI booker picks spots by crowd heat/stamina; match record logged. Crowd feed: completion fires a new `SpotCompleted` crowd event (pop 8). GAS hooks: delegates + tag names (`Bannon.ShotCaller.*`); a real UGameplayAbility needs the GameplayAbilities module dep — named follow-up, not done here (cannot compile-verify in the sandbox). |
| P2 | Combo/rhythm scoring incl. taunts (BANNON_FLOW) | `ULTRAVIOLENCE_DEEP_DIVE.md` §4 | `native/include/bannon_flow.h` · `unreal/Source/BannonCore/{Public,Private}/BannonFlowScorer.{h,cpp}` · `native/tests/test_flow.cpp` · `Rules_bannon_flow.cpp` | BUILT. Timing-window chaining (1.1s, taunts 1.6s); 5-chain scores 65 vs 50 unchained (+30%); mistimed input or silence breaks the chain; taunts link and pay crowd heat; score weighted by the hit's kinetic multiplier. |
| P3 | Turnbuckle API + corner trap | `NECKBREAKER_DEEP_DIVE.md` §3 | `native/include/bannon_turnbuckle.h` · `unreal/Source/BannonCore/{Public,Private}/BannonTurnbuckleDeformationPhysics.{h,cpp}` (was an empty stub) · `.../BannonCornerTrappedStateMachine.{h,cpp}` (was an empty stub) · `native/tests/test_turnbuckle.cpp` · `Rules_bannon_turnbuckle.cpp` | BUILT. Verified first: the doc-named `exposeTurnbuckle`/`trapInCorner`/`climbTurnbuckle` never existed in code. Real API now: `ExposePad` / `IsPadExposed` / `SmashInto` (padded 4.95 vs exposed 19.8 damage at 3 m/s / 100 kg — 4x), deformation accumulates until the pad knocks loose, bleed-risk hook; `TrapInCorner` / `AttemptEscape` (stamina-gated struggle) / `SmashTrappedVictim`. `climbTurnbuckle` is NOT built — climbing belongs to the movement system; named follow-up. |
| P4 | Impact-driven ragdoll blend | `NECKBREAKER_DEEP_DIVE.md` §1–2 | `native/include/bannon_ragdoll.h` (`motorBlendAfterImpact` / `ragdollWeightAfterImpact`) · `native/include/bannon_rig.h` (`applyHit` uses it) · `unreal/Source/BannonCore/{Public,Private}/BannonRagdollComponent.{h,cpp}` (`ImpactBlendFromKinetic` / `ApplyJointHitFromKinetic`) · `native/tests/test_ragdoll_blend.cpp` | BUILT. Blend curve recorded in the test: damage 0 → motor 1.00, 2 → 0.74, 6 → 0.35 (the old flat constant, preserved as the reference point), 12 → 0.16, 30 → 0.05. Light taps barely loosen a limb; finisher-level impacts go near-limp. Old `ApplyJointHit` (0.35 default) kept for Blueprint compat. |
| P8 | Crowd Momentum → performance | `NECKBREAKER_DEEP_DIVE.md` §4 | `native/include/bannon_crowd.h` · `unreal/Source/BannonCore/{Public,Private}/BannonCrowdCoupling.{h,cpp}` · `unreal/Source/BannonCore/{Public,Private}/BannonFighter.{h,cpp}` (`StaminaRegenMultiplier`) · `unreal/Source/BannonCore/{Public,Private}/BannonLaws.{h,cpp}` (`PinKickoutWithCrowd`) · `native/tests/test_crowd_coupling.cpp` · `Rules_bannon_crowd.cpp` | BUILT. Verified first: crowd state fed NOTHING into wrestler stats — the loop was open. Now closed: dead room = regen 0.80x / damage 0.95x / kickout +0.00; hot room = regen 1.40x / damage 1.10x / kickout +0.15. Stamina regen fully wired; kickouts wired at the law (`PinKickoutWithCrowd` — pin callers should use it instead of `PinKickout`); outgoing damage mult exposed, strike-resolution consumer named (one-line read, combat-lane follow-up). |

Supporting edits: `native/include/bannon_universe.h` (new `CE_SPOT_COMPLETED` crowd event,
pop 8) · `unreal/Source/BannonCore/{Public,Private}/BannonCrowd.{h,cpp}` (matching enum
value + mapping) · `unreal/Source/BannonRules/{Public/BannonRules.h,Private/BannonRules.cpp}`
(header set v2, 19 headers) · `native/CMakeLists.txt` (5 new tests).

## Verification state (honest labels)

- **Native laws: CTEST-VERIFIED.** 16/16 tests pass locally (11 pre-existing + 5 new),
  run 2026-11-19 with cmake 3.28 / g++ 13.3. The P4 change did not move the existing rig
  test (the reference hit still lands on 0.35 by construction).
- **UE components: STRUCTURALLY_VERIFIED.** No UE toolchain exists in the sandbox, so no
  UE code was compiled here. Every component was written against the existing patterns it
  sits next to (BannonArena's native-header include, BannonCrowd's event mapping,
  BannonRagdollComponent's bridge comments, BannonLaws' forwarding style) and reviewed
  for include/UHT/delegate correctness — but the first real UE compile is still ahead,
  and it may find something. Do not call the UE side "verified" until it compiles.
- **Bannon CI is billing-blocked** (Actions minutes exhausted ~Nov 5) — local checks only.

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

- Nothing in this lane needs a decision to proceed — P1/P2/P3/P4/P8 are built and the
  rest have plans. The open questions live elsewhere: the first real UE compile (needs
  a machine with the UE toolchain), the GameplayAbilities module dep for a real GAS
  ability, and whether to build P5–P7/P9 next or wire the arriving AKI/2K/VPW2/KoC2 move
  data into Shot Caller spots first (the lane's recommendation: move data first — spots
  get dramatically better the moment they can name real moves).
