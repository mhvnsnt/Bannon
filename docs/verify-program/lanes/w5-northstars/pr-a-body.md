# W5: wire the north-star systems into combat (Shot Caller, Flow, turnbuckle, ragdoll, crowd)

The audit (verify-and-complete, `lanes/audit-northstars/AUDIT_NORTHSTARS.md`) proved the five Neckbreaker / Ultra Violence systems are real, complete, tested code with **zero callers** — no C++ strike, whip, or pin resolution existed to call them (`ApplyImpact` itself had no C++ callers; `resolveStrike` lived only in a comment). This PR builds the caller.

## What changed

**The hub — `UBannonCombatResolver` (new, BannonCore, on the match manager).** Typed resolution for strike / grapple / weapon / dive / taunt / reversal / rope-run / whip-into-corner / turnbuckle smash / pin. Every entry fans out to Shot Caller (real zones from the arena, AKI AnimIds as move ids), Flow (kinetic weight), the crowd (per-frame `FeedAction` + `React` moments), stamina costs, and the two-meter feed. Damage reads `GetOutgoingDamageMult` (the consumer the coupling header named) times the GAS spot-bonus window, through `ApplyImpact`. Pins route through `PinKickoutWithCrowd`; near-falls (2.5+) are counted for the KoC2 ranking; `crowdFavor` is exposed for KoC2 readers. All methods BlueprintCallable, so the Blueprint combat that exists today calls these instead of doing ad-hoc damage.

**Attachments in C++ (`CreateDefaultSubobject`).** Match manager: `UBannonCrowd` + `UBannonShotCaller` + `UBannonCombatResolver` + `UAbilitySystemComponent`. Each fighter: `UBannonFlowScorer` + `UBannonCrowdCoupling` + `UBannonCornerTrappedStateMachine`. Arena: `UBannonTurnbuckleDeformationPhysics`. (The components' BeginPlay auto-find scans stay as the Blueprint fallback.)

**Crowd loop closed end-to-end.** Fighter Tick now **calls** `RegenStamina` (the "fully wired" stamina path was dead — nothing in C++ called it) and runs `AttemptEscape` off the mash input. A `UBannonCrowd` is created in C++ (none was). The resolver's Tick feeds the crowd per-frame (`FeedAction` — nothing in C++ called it before).

**Kinetic ragdoll.** The blend lives in `ApplyImpact` (the damage choke point — every path incl. Blueprint gets it). The two flat sites switch to the kinetic variants with curve-pinned damage values (grab 30 → 0.95, dodge 1.6 → 0.20). No `ApplyJointHit` call sites exist in C++ to switch.

**Turnbuckle smash damage is now applied** via `ApplyImpact` (it was computed and returned to nobody). `ResolveWhipIntoCorner` traps and reports both spot steps (whip, then corner arrival).

**`climbTurnbuckle` — built.** `UBannonALSMovementComponent::ClimbTurnbuckle` (corner 0..3, must start near the post; climbs to the perch, faces the ring centre, waits in the new `TopRope` state for the dive system; `DismountTopRope` gets back down). `ABannonFighter::ClimbTurnbuckle` forwards to it.

**Real GAS ability.** `UBannonShotCallerAbility` (`UGameplayAbility`, AbilityTag `Bannon.ShotCaller.SpotCompleted`): the match manager grants it and binds `OnSpotCompleted` to its activation; it holds `Bannon.ShotCaller.SpotBonus` for 10 s and the resolver reads the tag as its x1.10 damage window. `GameplayAbilities` (+ `GameplayTags`, `GameplayTasks`) added to `BannonCore.Build.cs`; tags registered in `unreal/Config/DefaultGameplayTags.ini`. The bonus rides as a loose tag because Bannon has no attribute set yet for a GameplayEffect modifier to target (documented in the header).

**Docs.** System map rows now WIRED + a W5 section (incl. the Blueprint-duplication caveat). The Neckbreaker addendum's ownership gate is superseded by Mars's generalized sourcing rule (source from anywhere, never purchase-gated); current fact unchanged — no build exists for either game, watch only. KoC2 crowd spec §3.1: `crowdFavor` is the shared live currency with its concrete read path.

## Verification

- **Native: ctest 19/19** (18 on main + new `test_w5_wiring`, 7 assertions pinning the dodge/grab curve points, the 1.10 ceiling, and move-id matching), cmake 3.28.3 / g++ 13.3.0.
- **UE: STRUCTURALLY_VERIFIED only** — no UE toolchain in the sandbox. Every new cross-reference was hand-checked against the header it calls (93-check grep verification, all pass — script in the lane workdir). First real UE compile is still ahead.
- **Gitleaks clean** (4 commits scanned, no leaks). **Zero file deletions** (6 added, 15 modified, +1445/−61; commits built via mktree from verified tree SHAs, never from the sparse checkout, per the NO-SPARSE-COMMIT LAW).
- **No merges** — Mars reviews first. Do not merge from this PR description; the lane leaves the PR open.

## Known limits / follow-ups (honest)

- Blueprints are binary and unauditable from source: if a Blueprint already calls `ReportMove` / `RegenStamina` or attaches these components, the C++ wiring runs alongside it — a Blueprint that also calls `RegenStamina` per tick would double-regen stamina. First UE-editor pass should check for that duplication.
- Move ids: AKI rows feed their AnimId today; 2K rows pass −1 (kind/zone match) until the move-data lanes land row ids (gap 12).
- `SmashTrappedVictim` doesn't surface the bleed-risk flag (`SmashInto`'s out-param) — follow-up, kept the signature for Blueprint compat.
- `BannonCombatTiming` has no direct `ReportMove` call — BannonEngine cannot see BannonCore (dependency direction); the resolver feeds the two-meter component instead, which is the correct layering.
