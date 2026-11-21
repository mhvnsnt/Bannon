# W5 — Northstars Wiring (Bannon verify-and-complete, phase 2)

**Lane:** W5 (Northstars wiring) · **Date:** 2026-11-19 · **Base:** `origin/main` @ `e3f2d4b0`
(the audit head) · **Status:** DONE — both PRs open, no merges (Mars reviews first).

## What the audit found

The five Neckbreaker / Ultra Violence systems (Shot Caller, Flow, turnbuckle,
kinetic ragdoll blend, crowd coupling) were real, complete, tested code with
**ZERO callers** — and no C++ strike, whip, or pin resolution existed to call
them (`ApplyImpact` itself had no C++ callers; `resolveStrike` lived only in a
comment). P5–P7/P9 (light tubes, rope tangle, Create-A-Ring, crowd-thrown
weapons, tables, dive tiers, Create-A-Weapon, overexertion) were plans only.

## What got pushed

| PR | Branch | Base | Contents | Commits |
|---|---|---|---|---|
| **#117** | `muse/w5-northstars-wiring` | `main` | Core wiring (tasks 1–7 + 9): the resolver hub, attachments, `climbTurnbuckle`, real GAS ability, docs | 4 (`1653e12`, `3c505fe`, `ef881be`, `7c2bc81`) — 21 files, +1445/−61, 6 added, 15 modified |
| **#118** | `muse/w5-northstars-p5-p9` | `muse/w5-northstars-wiring` (stacked; retarget to `main` after #117 merges) | P5–P7/P9 (task 8): native laws + UE systems + resolver entries + docs | 5 (`7fff326`, `a192e61`, `0f523e2`, `da0c59b`, `790f721`) — 32 files, +1506/−67, 3 added, 29 modified |

- **Zero file deletions** across all 9 commits (verified per commit by the mktree
  script, which refuses any commit whose diff deletes a file or touches an
  unlisted file). Commits were built via `mktree_w5.py` from verified tree SHAs,
  never from the sparse checkout (NO-SPARSE-COMMIT LAW).
- **Gitleaks clean** on both ranges (4 + 5 commits scanned, no leaks; binary
  fetched for the run — it is not installed in the sandbox).
- **No merges.** Both PRs left open for Mars.

## What got wired — PR A (#117)

- **The hub — `UBannonCombatResolver`** (new, BannonCore, on the match manager).
  Typed resolution for strike / grapple / weapon / dive / taunt / reversal /
  rope-run / whip-into-corner / turnbuckle smash / pin. Every entry fans out to
  Shot Caller (real zones from the arena, AKI AnimIds as move ids), Flow
  (kinetic weight), the crowd (per-frame `FeedAction` + `React` moments),
  stamina costs, and the two-meter feed. Damage reads `GetOutgoingDamageMult`
  (the consumer the coupling header named) times the GAS spot-bonus window,
  through `ApplyImpact`. Pins route through `PinKickoutWithCrowd`; near-falls
  (2.5+) counted for the KoC2 ranking; `crowdFavor` exposed for KoC2 readers.
  All methods BlueprintCallable.
- **Attachments in C++** (`CreateDefaultSubobject`): match manager gets
  `UBannonCrowd` + `UBannonShotCaller` + `UBannonCombatResolver` +
  `UAbilitySystemComponent`; each fighter gets `UBannonFlowScorer` +
  `UBannonCrowdCoupling` + `UBannonCornerTrappedStateMachine`; the arena gets
  `UBannonTurnbuckleDeformationPhysics`.
- **Crowd loop closed:** fighter Tick now **calls** `RegenStamina` (the "fully
  wired" stamina path was dead — nothing in C++ called it) and runs
  `AttemptEscape` off the mash input; a `UBannonCrowd` is created in C++; the
  resolver's Tick feeds the crowd per-frame.
- **Kinetic ragdoll:** the blend lives in `ApplyImpact` (the damage choke
  point); the two flat sites switch to the kinetic variants (grab 30 → 0.95,
  dodge 1.6 → 0.20, pinned by the new native test).
- **Turnbuckle smash damage is now applied** via `ApplyImpact` (it was computed
  and returned to nobody). `ResolveWhipIntoCorner` traps and reports both spot
  steps.
- **`climbTurnbuckle` — built** in `UBannonALSMovementComponent` (corner 0..3,
  perch at post top + rope height, `TopRope` state; `DismountTopRope` to get
  down). `ABannonFighter::ClimbTurnbuckle` forwards to it.
- **Real GAS ability:** `UBannonShotCallerAbility` (`UGameplayAbility`,
  AbilityTag `Bannon.ShotCaller.SpotCompleted`) — granted by the match manager,
  activated by `OnSpotCompleted`, holds `Bannon.SpotBonus` for 10 s; the
  resolver reads the tag as its x1.10 damage window. `GameplayAbilities` (+
  `GameplayTags`, `GameplayTasks`) added to `BannonCore.Build.cs`; tags
  registered in `unreal/Config/DefaultGameplayTags.ini`. The bonus rides as a
  loose tag (no attribute set exists yet for a GameplayEffect modifier).
- **Docs:** system map rows WIRED + a W5 section; the Neckbreaker addendum's
  ownership gate superseded by Mars's generalized sourcing rule (source from
  anywhere, never purchase-gated — current fact unchanged: no build exists for
  either game, watch only); KoC2 crowd spec §3.1 (crowdFavor is the shared live
  currency, with its concrete read path).

## What got built + wired — PR B (#118)

- **Native laws** (header-only, existing headers): `lightTubeImpact` (60 N
  shatter, cut + bleed) + Create-A-Weapon builder (`buildCustomWeapon`:
  mass/length/material/barbed tradeoffs); `RingSide`/`RingLayer` +
  `ropeContact`/`ringLayerImpact`; `diveTier`/`diveDamage` (fall-velocity
  based, deliberately NOT capped at MAX_BODY_VEL); `ropeTangles`/
  `ropeEscapeStep`; `pinKickoutFatigued` + `submissionStruggleState` (the lift
  model's outcome shape, mirrored); `pinKickoutCrowdFatigued`.
- **P5:** `BannonDynamicObjectShattering` built out (was a shell) +
  `OnObjectShattered`; `BannonDynamicRope` (was an orphan — no C++ owner)
  gains side config + `RopeContact` + `EvaluateTangle`; `Tangled` state on the
  corner-trap machine; resolver `ResolveLightTubeHit` / `ResolveRopeContact`.
- **P6:** Create-A-Ring (arena owns 4 ropes + deck layer; `MakeNativeArena`
  carries the config); crowd-thrown weapons (`ThrowWeapon` + `OnWeaponThrown`;
  resolver `ResolveCrowdWeaponHandoff`); announce tables built out (250 N;
  resolver `ResolveTableSpot`); dive tiers (`GetDiveTier`/`GetDiveDamage`;
  `ResolveDive` floors damage on the fall height; the catching slam applies
  the fall's damage + links a Flow Reversal).
- **P7:** `UBannonCreateAWeaponLibrary` (BannonEngine) +
  `FBannonCustomWeapon`/`FBannonCustomWeaponStats` +
  `FBannonMovesetState.CustomWeapons` persistence.
- **P9:** `UpdateSubmission` rewired off the random walk onto the native
  `submissionStep` law (organic tap; progress derived from the joint;
  `GetSubmissionStruggle`); pin fatigue (+0.25 per escaped pin, up to -35% of
  the next pin's reserve) threaded through the resolver.
- **BannonLaws forwards:** `LightTubeImpact`, `DiveDamage`/`DiveTier`,
  `RopeContact`, `RingLayerImpact`, `RopeEscapeStep`, `PinKickoutFatigued`,
  `PinKickoutWithCrowdFatigued`, `SubmissionStruggleState`.
- **Docs:** system map P5–P7/P9 rows BUILT + WIRED, new "W5 P5–P7/P9" section.

## Verification (honest labels)

- **Native: CTEST-VERIFIED — 20/20** (18 on main + `test_w5_wiring` + `test_w5_p5p9`),
  cmake 3.28.3 / g++ 13.3.0, run 2026-11-19. The tests pin the exact numbers the
  UE wiring relies on (dodge/grab curve points, the 1.10 ceiling, move-id
  matching, the 60 N shatter, CAW tradeoffs, rope/ring damage, dive tiers past
  the body cap, rope tangle + escape, pin fatigue flips, struggle states, the
  250 N vs 350 N table thresholds).
- **UE: STRUCTURALLY_VERIFIED only.** No UE toolchain exists in the sandbox, so
  no UE code was compiled here. Every new cross-reference was hand-checked
  against the header it calls: PR A 93-check grep verification (all pass), PR B
  135-check verification (all pass). Scripts in this workdir
  (`verify_w5_structural.py`, `verify_w5_p5p9.py`). Engine/GAS APIs are listed
  in the scripts as ASSUMED-ENGINE. **The first real UE compile is still ahead
  and may find something. Do not call the UE side "verified" until it compiles.**

## What is still missing and why

- **First real UE compile** — needs a machine with the UE 5.8 toolchain (parent-level
  decision; the Oracle VM is the candidate). Nothing in this lane could do it.
- **Blueprint duplication check** — Blueprints are binary and unauditable from source.
  If a Blueprint already calls `ReportMove` / `RegenStamina` or attaches these
  components, the C++ wiring runs alongside it (a Blueprint that also calls
  `RegenStamina` per tick would double-regen stamina). First UE-editor pass must check.
- **Move-library row ids for 2K rows** — AKI rows feed their AnimId today; 2K rows pass
  -1 (kind/zone match) until the move-data lanes land row ids (gap 12).
- **No weapon actor classes exist in C++ yet** — the handoff's `WeaponClasses` map is
  Blueprint-populated, and P7's in-match equipping (a built weapon appearing in-match)
  waits on them. Builder + persistence are done.
- **Spine damage has no fighter-side pool yet** — `ResolveTableSpot` applies the poise
  shock and logs the spine damage. Localized spine HP is the follow-up.
- **Bleed-risk flag from `SmashInto` not surfaced** through `SmashTrappedVictim`
  (signature left unchanged for Blueprint compat).
- **Mid-air interception evaluation is still the MVP stub** (returns true) — the
  catching slam is real, the interception math is not.
- **Barricade distance is a level-design assumption** (150 cm past the ropes) — tune
  when the barricade mesh lands. **Per-fighter heat doesn't exist yet** — the handoff
  uses the match-level crowd favor. **StrikeMass is a ratio** — dive masses use
  StrikeMass × 100 kg (documented at both call sites).
- **`BANNON_CAW_FRONT` / `BANNON_CREATION_SUITE` have no UE references** (creation suite
  is web-side); the CAW library mirrors the web suite's numbers, it doesn't replace it.
- **Taunt-heat → crowd feed** still rides the `OnTauntLinked` delegate (no direct crowd
  call — no fitting `EBannonCrowdEvent`).
- **Two fighter classes exist** (`ABannonFighter` in BannonCore — the physics/combat one
  the resolver targets — vs `ABannonFighterCharacter` in BannonEngine, which owns
  taunts/visuals). `UBannonTwoMeterComponent` is not attached to any fighter in C++ (the
  resolver feeds it opportunistically via `FindComponentByClass`).
- **`BannonCombatTiming` has no direct `ReportMove` call** — BannonEngine cannot see
  BannonCore (dependency direction); the resolver feeds the two-meter component instead,
  which is the correct layering.
- **Dive tiers deviate from the gap plan on purpose:** the plan said "tiers on the
  existing damage curve", but that curve is capped at MAX_BODY_VEL — a balcony dive
  would hit like a top-rope splash. The fall-velocity law is the honest build; the
  deviation is recorded in the system map.
- **Neckbreaker / Ultra Violence game files:** no build exists anywhere for either game
  (Steam app 3083730 TBA; UV indefinite hold, no store page) — watch only, do not chase.
  Mars's generalized sourcing rule (source from anywhere, never purchase-gated) is
  recorded in the addendum.

## Lane workdir

`~/workspace/bannon-verify-and-complete/lanes/w5-northstars/` — `W5_PLAN.md`,
`W5_NORTHSTARS.md` (this file), `verify_w5_structural.py` (93 checks),
`verify_w5_p5p9.py` (135 checks), `mktree_w5.py` (commit builder),
`git-credential-helper.sh`, `msgs/` (commit messages), `pr-a-body.md`,
`pr-b-body.md`.
