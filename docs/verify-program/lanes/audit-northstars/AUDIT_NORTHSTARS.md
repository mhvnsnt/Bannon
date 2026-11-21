# AUDIT — Neckbreaker / Ultra Violence systems (Bannon PR #107)

**Auditor:** audit-northstars lane, verify-and-complete program.
**Date:** 2026-11-19 ~15:05–15:25 EST. **Method:** read-only. No commits, pushes, or repo modifications. No UE compilation (no toolchain here).
**Verified against:** live Bannon main head `e3f2d4b0` (2026-11-19 19:47 UTC, PR #109 merge), via GitHub API raw file fetches + full repo tree listing (10,390 entries, not truncated) + bulk fetch of all 767 `unreal/Source` .h/.cpp/.cs files (6.2 MB) grepped locally + independent local rebuild and run of the native ctest suite.

**Bottom line:** the lane's claims are substantially TRUE and the lane's own docs are unusually honest about the gaps. The five systems are real, complete, tested code — not specs or stubs. BUT: none of the five is actually called by any combat code yet. They are finished components waiting for wiring, and the wiring lives (or doesn't) in Blueprints, which can't be audited from source. The one "fully wired" claim (stamina regen) ends at a function nothing in C++ calls.

## PR #107 — merge facts (verified live)

- PR #107 "Land Muse: owner-northstars (Shot Caller, Flow, turnbuckle, crowd, ragdoll blend) into main" — **state closed, merged: true**, merged 2026-11-19 16:29:06 UTC, merge commit `55758c12` (parents `330bfdc5` base + `22fe67ed` merge branch).
- Head was merge branch `merge/muse-owner-northstars` @ `22fe67ed` ("Evidence: merge of muse/owner-northstars @ 81397ab4"), not the lane branch directly. Lane head `81397ab4` ("Lane C (north-stars): system map, verification log, Steam runbook addendum", 2026-11-19 14:39 UTC) is the merged content.
- **40 files, +2,229 / −21.** Zero removed files (all `added` or `modified`). The −21 are line edits inside modified files, not deletions.
- All 40 files confirmed present on live main `e3f2d4b0` and read in full (see per-item sections).

## 1. P1 Shot Caller — REAL code, NOT called by anything

### (a) Genuinely there
- `native/include/bannon_shotcaller.h` — **211 lines, 10,165 bytes.** Complete implementation, not a spec: `Spot`/`SpotStep` structs (≤6 steps, 20s window, caller 0=player/1=AI booker), `ShotCaller` state machine with `callSpot`, `reportMove` (matches by kind + zone + move-library row id, −1 = any), heat banking scaled by impact velocity (`5 + v*2` per step), completion bonus (`10 × steps`) + multiplier (`1 + 0.25 × steps`), off-script break (forfeits bank, chaos +0.25), timeout break (chaos +0.15), `decayChaos`, 16-entry match log. AI booker: 3 templates (`spotTemplate`: corner punishment / high-risk / showboat) + `suggestSpot` (cold crowd → showboat, gassed → short spot). No TODO/STUB markers.
- `unreal/Source/BannonCore/Public/BannonShotCaller.h` — **159 lines, 7,704 bytes** + `Private/BannonShotCaller.cpp` — **190 lines, 5,858 bytes.** Real `UActorComponent`: `CallSpot`, `ReportMove` (cm/s → m/s conversion, stated once), `SuggestSpotForAI`, `GetStepsDone/Total`, `GetChaos`, `GetLogCount/Entry`, `ResetForMatch`, 4 Blueprint delegates (`OnSpotCalled/StepHit/Completed/Broken`), `GetGameplayTagForEvent` returning `Bannon.ShotCaller.*` tag names. On completion it fires `CrowdComponent->React(EBannonCrowdEvent::SpotCompleted, …)` when a crowd is assigned. Tick decays chaos.
- `native/tests/test_shotcaller.cpp` — **90 lines, 4,585 bytes.** 9 assertions with exact numbers (3-step spot: heat 57, mult 1.75; uncalled = 0/1.0; off-script breaks; timeout breaks; wrong move-id breaks; booker picks; log; chaos decay). **Passes** (see §7).
- `unreal/Source/BannonRules/Private/Rules/Rules_bannon_shotcaller.cpp` — 8 lines, thin TU wrapper compiling the header. Present.

### (b) Only spec/stub/placeholder
- **GAS hooks are tag names + delegates only.** The header says so explicitly: BannonCore has no GameplayAbilities module dep, so the component "does not send gameplay events itself." No `UGameplayAbility` exists. (See §6.)

### (c) Missing entirely
- **No caller.** Grep of all 767 UE source files: zero calls to `ReportMove` outside `BannonShotCaller` itself. No combat system feeds it moves, so no spot can ever complete in-game.
- **No attachment.** No C++ code creates or attaches a `UBannonShotCaller` to any actor (match manager or otherwise). It is `BlueprintSpawnableComponent` only — Blueprint-side attachment is unverifiable from source.
- **No real move-library row ids feeding it.** Steps key off row ids "owned by the move-data lanes"; no move data is wired into spots yet.

## 2. P2 Flow scoring — REAL code, NOT called by anything

### (a) Genuinely there
- `native/include/bannon_flow.h` — **113 lines, 4,433 bytes.** Complete `FlowChain`: timing windows (1.1s, taunts 1.6s), multiplier +15%/link capped at 3.0, per-kind base scores (strike 10 … dive 25), kinetic weighting (`impactMult`), taunt links paying crowd heat (`5 + chain`), `decay()` breaking hanging chains. No TODO/STUB markers.
- `unreal/Source/BannonCore/Public/BannonFlowScorer.h` — **75 lines, 3,194 bytes** + `Private/BannonFlowScorer.cpp` — **87 lines, 2,206 bytes.** Real per-fighter component: `ReportInput`, `GetScore/ChainLength/Multiplier`, `ResetForMatch`, tick decay, 3 delegates (`OnChainLinked/Broken`, `OnTauntLinked`).
- `native/tests/test_flow.cpp` — **68 lines, 2,985 bytes.** 5 assertions (5-chain scores 65 vs 50 unchained, +30%, mult 1.6; mistimed breaks; decay breaks; taunt links + heat; 2× impact = 2× score). **Passes.**
- `Rules_bannon_flow.cpp` — 8 lines, present.

### (b) Only spec/stub/placeholder
- Nothing — the code is complete for what it claims.

### (c) Missing entirely
- **No caller.** Zero calls to `ReportInput` anywhere in the 767 UE source files. No strike/grapple/taunt resolution feeds it.
- **No attachment.** No C++ attaches a `UBannonFlowScorer` to any fighter.

## 3. P3 Turnbuckle API + corner trap — REAL, and the "was stubs" claim VERIFIES

### (a) Genuinely there
- **Pre-PR state confirmed from the base commit.** Fetched both files at PR base `330bfdc5`: `BannonTurnbuckleDeformationPhysics.cpp` and `BannonCornerTrappedStateMachine.cpp` were each **12 lines — ctor + empty BeginPlay only.** The "empty stub" claim is literally true.
- `native/include/bannon_turnbuckle.h` — **83 lines, 4,034 bytes.** `turnbuckleDamage` (pad absorbs 0.55×, exposed steel 2.2×, cap 120), `deformationAfterHit` (+0.08/m/s, cap 1.0), `padKnockedLoose` (≥0.8), `turnbuckleBleedRisk` (exposed + >2.5 m/s), `TurnbuckleSet` (4 corners, expose/reset/isExposed), `cornerEscapeStep` (mash × stamina progress rate).
- `unreal/Source/BannonCore/Public/BannonTurnbuckleDeformationPhysics.h` — **80 lines, 3,448 bytes** + `Private/BannonTurnbuckleDeformationPhysics.cpp` — **118 lines, 3,239 bytes.** Real API: `ExposePad`, `IsPadExposed`, `GetDeformation`, `SmashInto` (returns damage; out-params deformation, pad-just-knocked-loose, bleed-risk; hides pad meshes when knocked loose), `ResetCorner/ResetAll`. Arena auto-found on BeginPlay. Pad visibility indexes `ABannonArena::Pads` as 3-per-post — **verified correct**: `BannonArena.cpp` creates exactly 12 pads in a loop (`for i<12`), `BannonArena.h:66` declares `TArray<UStaticMeshComponent*> Pads // 12 accent turnbuckle pads`.
- `unreal/Source/BannonCore/Public/BannonCornerTrappedStateMachine.h` — **72 lines, 3,082 bytes** + `Private/BannonCornerTrappedStateMachine.cpp` — **93 lines, 2,496 bytes.** Real state machine (Free/Trapped/Escaped/Smashed): `TrapInCorner`, `AttemptEscape` (reads owner fighter's `Stamina / bannon::MAX_STAMINA` — both resolve: `MAX_STAMINA = 440.0f` in `bannon_core.h:11`, `Stamina` is a public float on `ABannonFighter`), `ReleaseFromCorner`, `SmashTrappedVictim` (delegates to `SmashInto`, victim rebounds out).
- `native/tests/test_turnbuckle.cpp` — **67 lines, 3,117 bytes.** 6 assertions (padded 4.95 vs exposed 19.8 = exactly 4× at 3 m/s / 100 kg; velocity scaling; 4 smashes knock pad loose; expose/reset round-trip; bleed risk; fresh escapes in 0.8s of mashing, gassed doesn't). **Passes.**
- `Rules_bannon_turnbuckle.cpp` — 8 lines, present.

### (b) Only spec/stub/placeholder
- Nothing in the built API is a stub. Note: `SmashInto`/`SmashTrappedVictim` **return** damage — they do not apply it to any fighter. The caller must apply it (and no caller exists yet).

### (c) Missing entirely
- **No caller.** Zero calls to `SmashInto` outside the turnbuckle + corner-trapped files; zero calls to `TrapInCorner` anywhere. No whip-into-corner resolution triggers the trap.
- **No attachment.** No C++ attaches either component to arena/fighter.
- **`climbTurnbuckle` does NOT exist.** Only occurrence in all UE source is the comment in `BannonTurnbuckleDeformationPhysics.h:6` noting it never existed. The system map admits this as a named follow-up ("climbing belongs to the movement system"). The doc-named `exposeTurnbuckle`/`trapInCorner`/`climbTurnbuckle` originated in `docs/northstars/BANNON_GAP_PLAN.md:11,43` (80 lines, pre-existing) as doc-only names — the lane correctly did not invent them, building `ExposePad`/`TrapInCorner` instead.

## 4. P4 Impact ragdoll blend — REAL in native + UE wrappers, kinetic variants UNCALLED

### (a) Genuinely there
- `native/include/bannon_ragdoll.h` — **71 lines, 3,166 bytes** (+20 in PR #107): `motorBlendAfterImpact(damage)` = `1/(1+(d/4)^1.5)`, clamped 0.05–1.0; `ragdollWeightAfterImpact` = exact inverse. Curve pinned so the reference hit (damage 6) lands on the old constant 0.35.
- `native/include/bannon_rig.h` — **77 lines, 3,325 bytes** (+3/−2): `Ragdoll::applyHit` now sets `joints[joint].blend = motorBlendAfterImpact(damage)` — **the native wiring is real, not just the function existing.** Blend recovers in `step()`.
- `unreal/Source/BannonCore/Public/BannonRagdollComponent.h` — **149 lines, 7,112 bytes** + `Private/BannonRagdollComponent.cpp` — **434 lines, 13,353 bytes** (+15/−1 and +13 in PR): new `ImpactBlendFromKinetic(Damage)` (→ `ImpactBlend(ragdollWeightAfterImpact(Damage))`) and `ApplyJointHitFromKinetic` (→ `ApplyJointHit(…, motorBlendAfterImpact(Damage))`). Includes resolve: the .cpp includes `bannon_rig.h`, which includes `bannon_ragdoll.h`.
- `native/tests/test_ragdoll_blend.cpp` — **54 lines, 2,716 bytes.** 4 assertions (curve monotonic, dmg 6 → 0.35, dmg 30 → near-limp; inverse exact; light vs heavy `applyHit` differ by >0.5; both recover to 1.0 after 240 steps). **Passes.** Existing rig test unmoved (reference hit still 0.35 by construction).

### (b) Only spec/stub/placeholder
- The old flat path remains: `ApplyJointHit` still defaults `LimbBlendWeight = 0.35f`. The lane kept it deliberately for Blueprint compat (stated in the header + system map) — not a stub, a preserved default.

### (c) Missing entirely
- **No caller for the kinetic variants.** Zero calls to `ImpactBlendFromKinetic` / `ApplyJointHitFromKinetic` in all UE source. The live call sites still use the flat functions: `BannonFighter.cpp:34` calls `ImpactBlend(1.0f)` on grapple grab, `BannonFighter.cpp:136` calls `ImpactBlend(0.2f)` on dodge reversal. **In-game ragdoll behavior is unchanged until those sites switch.**

## 5. P8 Crowd coupling — REAL, partially wired; the "fully wired" path ends at an uncalled function

### (a) Genuinely there
- `native/include/bannon_crowd.h` — **60 lines, 3,063 bytes.** `crowdPerformanceMods(excitement, investment)`: stamina regen 0.80–1.40×, damage 0.95–1.10×, kickout bonus 0–0.15, `crowdFavor` = energy (0..1, documented as the shared KoC2 currency). `pinKickoutCrowd` (bonus rides in as +2×bonus on the hp fraction, clamped, reusing `pinKickout` tiers).
- `unreal/Source/BannonCore/Public/BannonCrowdCoupling.h` — **68 lines, 3,323 bytes** + `Private/BannonCrowdCoupling.cpp` — **53 lines, 1,313 bytes.** Real per-fighter component: every tick reads `Crowd->Excitement`/`Investment` (both public `UPROPERTY(BlueprintReadOnly)` floats on `UBannonCrowd`, verified) and writes `Fighter->StaminaRegenMultiplier`. Exposes `GetOutgoingDamageMult`, `GetKickoutBonus`, `GetCrowdFavor`. The header is explicitly honest about wiring status ("WHAT IS WIRED, HONESTLY").
- `unreal/Source/BannonCore/Public/BannonFighter.h` — **57 lines, 3,124 bytes** (+5) / `Private/BannonFighter.cpp` — **143 lines, 4,947 bytes** (+1/−1): `StaminaRegenMultiplier` property added; `RegenStamina` line 57 applies it: `Rate = (bIdle ? 30 : 12) * Dt * StaminaRegenMultiplier`.
- `unreal/Source/BannonCore/Public/BannonLaws.h` — **49 lines, 2,650 bytes** (+9) / `Private/BannonLaws.cpp` — **45 lines, 1,865 bytes** (+10): `PinKickoutWithCrowd` forwards to `bannon::pinKickoutCrowd` (include of `bannon_crowd.h` verified present).
- `unreal/Source/BannonCore/Public/BannonCrowd.h` — **91 lines, 4,743 bytes** (+1/−1) / `Private/BannonCrowd.cpp` — **159 lines, 4,715 bytes** (+1): `SpotCompleted` added to `EBannonCrowdEvent` and mapped to `CE_SPOT_COMPLETED`. `native/include/bannon_universe.h` (+2/−1) defines `CE_SPOT_COMPLETED` with pop value 8 (`crowdReaction`). `React` → `ApplyPop` raises `Excitement`/`Investment` — the Shot-Caller-completion → crowd-pop input side of the loop is real code.
- `native/tests/test_crowd_coupling.cpp` — **60 lines, 3,124 bytes.** 5 assertions (dead room 0.80×/0.95×/+0.00 vs hot room 1.40×/1.10×/+0.15; mid bounded; crowdFavor 0/0.5/1.0; same pin stays down dead, kicks out hot; inputs clamp). **Passes.**
- `Rules_bannon_crowd.cpp` — 8 lines, present.

### (b) Only spec/stub/placeholder
- **Damage multiplier: computed and exposed, zero consumers.** The header names the consumer ("the strike-resolution caller … reads the attacker's coupling component") as a follow-up. Confirmed: zero references to `GetOutgoingDamageMult` outside the coupling files. Note the strike resolver itself is also uncalled in C++ — `resolveStrike` appears only in a comment in `BannonRagdollComponent.h`, and `ABannonFighter::ApplyImpact` has zero C++ callers (BlueprintCallable only).
- **`crowdFavor`: defined and exposed, zero consumers.** Zero references outside `bannon_crowd.h` + the coupling files. The KoC2 crowd spec (`docs/koc2/KOC2-CROWD-WIRING-SPEC.md`, 173 lines) contains **no** `crowdFavor` reference. "Shared with KoC2" is a documented plan ("when the KoC2 data lands, it should read crowdFavor"), not a present fact.

### (c) Missing entirely
- **`RegenStamina` is never called from C++.** `ABannonFighter::Tick` (lines 63–82) handles pose, movement warping, stun meter, reversal window, submission — no `RegenStamina` call. Grep of all UE source: the only mentions outside `BannonFighter` itself are the coupling header's comment. It is `BlueprintCallable`, so the "fully wired" stamina path is complete in C++ **up to a Blueprint call that may not exist**. This is the audit's most important correction to the "fully wired" label.
- **No `UBannonCrowd` is created in C++.** `BannonMatchManager` creates a `UBannonCrowdInstancer` (a different component), not `UBannonCrowd`. The coupling auto-finds a crowd by scanning all actors; if no Blueprint adds one to the level, the coupling's Tick early-returns every frame. Unverifiable from source.
- **`PinKickoutWithCrowd` has zero callers** — and `PinKickout` itself also has zero C++ callers. Pin resolution does not run through the laws in C++ at all (Blueprints or unbuilt).

## 6. Follow-ups the task named — status

| Follow-up | Status (verified) |
|---|---|
| GameplayAbilities module dep for a real GAS ability | **NOT DONE.** `unreal/Source/BannonCore/BannonCore.Build.cs` (51 lines) has no `GameplayAbilities` dep; its own comment says the plugin "is enabled in the .uproject but has NO module dependency here yet — no code references GAS types." Verified: `unreal/Bannon.uproject` (1,249 bytes) lists `"GameplayAbilities", "Enabled": true`. GAS refs in UE source are only comments: `BannonShotCaller.h`, `BannonCombatTiming.h` (delegates-as-seam pattern), `BannonCore.Build.cs`. No `UGameplayAbility` anywhere. |
| Strike-system crowd-multiplier read | **NOT DONE.** `GetOutgoingDamageMult` has zero consumers (see §5b). |
| `climbTurnbuckle` | **NOT DONE.** Exists nowhere except a comment + the gap plan + the system map's named follow-up (see §3c). |
| P5–P7/P9 plans in the system map | **Plans only, no code** — as the system map itself states. P5 light tubes + rope tangle; P6 deathmatch logistics (Create-A-Ring, crowd-thrown weapons, table scaffolds, dive height tiers); P7 Create-A-Weapon authoring; P9 overexertion extended. Plan homes verified to exist as real code: `BannonDynamicObjectShattering`, `BannonCrowdWeaponHandoff`, `BannonDynamicRope`, `BannonDestructibleAnnounceTables` (all real .h/.cpp pairs in BannonCore). P7's named homes `BANNON_CAW_FRONT` / `BANNON_CREATION_SUITE` have no UE references — the creation suite lives web-side (`docs/CREATION_SUITE.md`, `server/caw/`, `tools/partposer/creation-suite.html`, `app/src/main/cpp/creation/`). |
| `BANNON_IMPACT` as a symbol | **Does not exist.** Only a comment phrase ("the BANNON_IMPACT idea") in `bannon_flow.h` and the Neckbreaker deep dive. The kinetic input is impact velocity / damage, as the worklog stated. |

## 7. Tests — the "16/16" claim is UNDERSTATED on live main

- Lane claim: 16/16 at branch time (11 pre-existing + 5 new). The merge evidence file itself (`docs/evidence/muse-merge-20261119/muse-owner-northstars.txt`, 80 lines) already records **18/18** at merge time.
- **Independent re-run by this audit:** fetched all 21 `native/include` headers + all 18 `native/tests` files + `src/wrestler_state.cpp` + `native/CMakeLists.txt` (115 lines, **18 `add_test` entries**) at main `e3f2d4b0`, built with cmake 3.28.3 / g++ 13.3.0, ran ctest: **18/18 pass, 0 failed** (including all 5 new tests: shotcaller, flow, turnbuckle, crowd_coupling, ragdoll_blend). The extra 2 vs the lane's 16 are the MDickie tests (`mdickie_world`, `cpu_logic`) from PR #103, which landed before #107 merged.
- `BannonRules`: `HeaderSetVersion = 2` (`BannonRules.h:13`) ✓; `GetCompiledHeaderCount() = 21` (15 base + 2 MDickie + 4 north-star, comment in `BannonRules.cpp` matches the 21 headers in `native/include`) ✓; 4 north-star Rules TUs present ✓.
- `native/CMakeLists.txt` registers all 5 new test executables ✓.

## 8. UE compile status — STRUCTURALLY_VERIFIED only (lane's own label, correct)

No UE toolchain exists in the sandbox, so no UE code was compiled here or by the lane. I statically checked every cross-reference the new UE code depends on and all resolve:
- `BannonCornerTrappedStateMachine.cpp` → `Fighter->Stamina` (public float) + `bannon::MAX_STAMINA` (440.0f, `bannon_core.h:11`) ✓
- `BannonTurnbuckleDeformationPhysics.cpp` → `Arena->Pads` (public `TArray<UStaticMeshComponent*>`, 12 created) ✓
- `BannonCrowdCoupling.cpp` → `Crowd->Excitement`/`Investment` (public UPROPERTYs) + `Fighter->StaminaRegenMultiplier` ✓
- `BannonShotCaller.cpp` → `CrowdComponent->React(SpotCompleted, …)` (enum value + native mapping exist) ✓
- `BannonRagdollComponent.cpp` → `bannon_ragdoll.h` functions via `bannon_rig.h` include ✓
- `BannonLaws.cpp` → `bannon_crowd.h` included ✓
- No TODO/FIXME/XXX/HACK in any of the 10 new/rewritten UE files; no TODO/STUB/PLACEHOLDER in any new native header (only historical references to the old stubs).
- **First real UE compile is still ahead** (needs a machine with the UE 5.8 toolchain, e.g. the Oracle VM) and may find something. Do not call the UE side "verified" until it compiles.

## 9. No Neckbreaker / Ultra Violence game files — CONFIRMED independently

- **Full repo tree** (10,390 entries, `truncated: false`): only 5 paths match `neckbreaker|ultraviolence|ultra_violence|gackdaw` — the 3 northstars docs + `assets/mocap/drive/NeckBreaker.fbx` (8,280,256 bytes) + `assets/moves/clips/NECKBREAKER.json` (763,439 bytes).
- **The two assets are the neckbreaker MOVE, not the game.** `NECKBREAKER.json` head: `{"dur":4.4,"keys":[{"t":0,"bones":{"Root":…,"J_Hips":…,"J_Neck":…` — a Bannon animation clip (bone keyframes). Both files date to Oct 12–14, 2026 (PR #63 restore of 9,005 files), a month before this lane. The game Neckbreaker has no released build to pull from.
- **UE source grep** (all 767 files): `neckbreaker|ultra violence` mentions only in design-DNA comments in the 3 new headers + `Move.MDickieLegacyName = TEXT("neckbreaker")` (the move) at `BannonMDickieMoves.cpp:454`.
- **No Ultra Violence / Gackdaw files at all** anywhere (only the deep-dive doc).
- Source material is the two pre-existing deep dives (`NECKBREAKER_DEEP_DIVE.md`, 54 lines; `ULTRAVIOLENCE_DEEP_DIVE.md`, 63 lines; both research-dated 2026-10-05, pre-existing — NOT part of PR #107): Neckbreaker is TBA on Steam (app 3083730, solo dev Steve Masson, no build ever uploaded); Ultra Violence is cancelled / indefinite hold (Gackdaw, no Steam page, no demo, no itch). `VERIFICATION_2026-11-19.md` (90 lines, in PR #107) documents the checks with evidence labels; its conclusions match this audit's independent checks. Note the UV deep dive is honest that Shot Caller's actual mechanics are UNVERIFIED from public sources — the lane built Bannon's own working design from the name + wrestling meaning.
- **Do not conflate** with "Ultra Pro Wrestling" (Hyperfocus, Steam app 2294210) — a different game, noted in both the deep dive and the verification log.
- **Stale gate in the addendum:** `STEAM-NECKBREAKER-ADDENDUM.md` says "download ONLY if it has released AND Mars owns it … Do NOT buy it." Mars's generalized sourcing rule (2026-11-19 ~15:01) supersedes this: get games from anywhere (archive.org, modding communities, repacks, file-sharing), don't ask, don't wait, never purchase-gated as the fallback. The addendum should be updated. **But the current fact is unchanged: there is nothing to get for either game by ANY route right now** — Neckbreaker has no released build, UV has no build at all. The gap is unfillable until release/revival.

## 10. Docs in PR #107 (all read)

- `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` — 87 lines, 10,660 bytes. Maps P1/P2/P3/P4/P8 to their repo homes with exact acceptance numbers (all match the tests I ran); honest verification labels (native CTEST-VERIFIED, UE STRUCTURALLY_VERIFIED); KoC2 `crowdFavor` connection; P5–P7/P9 build plans; IP guardrails. Accurate throughout, including its admissions (GAS dep, climbTurnbuckle, damage consumer, UE uncompiled).
- `docs/northstars/VERIFICATION_2026-11-19.md` — 90 lines, 4,989 bytes. Evidence log for the no-files conclusion; matches this audit's independent findings.
- `docs/northstars/STEAM-NECKBREAKER-ADDENDUM.md` — 78 lines, 3,530 bytes. Paste-ready runbook extension; ownership gate now stale per the generalized sourcing rule (see §9).
- `docs/evidence/muse-merge-20261119/muse-owner-northstars.txt` — 80 lines, 2,965 bytes. Merge evidence: 18/18 ctest, headless-Chrome boot smoke (33 console errors, all 404s — pre-existing web snapshot issue, not north-star code), PR #99 struggle-lift regression ALL PASS, zero deletions.

## Audit limits (what I could NOT verify)

- **Blueprints are binary (.uasset) and unauditable from source.** Every "no caller / no attachment" finding is a C++-source finding. A Blueprint could in principle call `ReportMove`/`ReportInput`, attach the components, place a `UBannonCrowd`, or call `RegenStamina` per tick. Nothing in C++ suggests it does (the fighter Tick doesn't call RegenStamina; the match manager doesn't attach a crowd), but Blueprint wiring can only be checked inside the UE editor.
- **GitHub code search API was unusable** (returned 0 hits for symbols known to exist — stale index — then rate-limited). All wiring conclusions come from bulk-fetching and grepping all 767 UE source files + all native files locally, which is stronger anyway.
- **The blob:none clone stalled** at sparse-checkout (sandbox proxy); killed it and used the API instead. No full clone was attempted.
- **No UE compile** possible here (see §8).

## Gaps to pull/wire next

Per Mars's generalized sourcing rule (2026-11-19 ~15:01): source game files from ANYWHERE (archive.org, modding communities, repacks, file-sharing) — never Steam-only, never flag a game as "purchase-gated" as the fallback.

1. **Wire Shot Caller into combat (highest value).** Call `UBannonShotCaller::ReportMove` from move resolution (likely `BannonCombatTiming` / fighter combat path in `unreal/Source/BannonEngine/` + `BannonCore/`), attach the component to the match manager (C++ `CreateDefaultSubobject` in `BannonMatchManager` or Blueprint), and feed real move-library row ids from the arriving VPW2/KoC2/2K move data (the lane's own recommendation: move data first — spots get dramatically better once they can name real moves). Source: in-repo work, no external pull.
2. **Wire Flow into combat.** Call `UBannonFlowScorer::ReportInput` from strike/grapple/taunt/weapon/dive/reversal resolution with the hit's kinetic weight; attach one scorer per fighter. Source: in-repo work.
3. **Wire the turnbuckle into grappling.** Call `TrapInCorner` from whip-into-corner resolution; call `SmashTrappedVictim`/`SmashInto` and **apply the returned damage** to the victim (via `ApplyImpact` or the HP path — currently the damage is computed and returned to nobody); attach the turnbuckle component to the arena and the state machine per fighter. Source: in-repo work.
4. **Build `climbTurnbuckle`.** Named follow-up; belongs to the movement system — home is `UBannonALSMovementComponent` (`unreal/Source/BannonCore/`). Source: in-repo work.
5. **Switch ragdoll call sites to the kinetic variants.** `BannonFighter.cpp:34` (`ImpactBlend(1.0f)` on grapple grab) and `:136` (`ImpactBlend(0.2f)` on dodge) + any `ApplyJointHit` sites → `ImpactBlendFromKinetic` / `ApplyJointHitFromKinetic` with the strike's damage. Source: in-repo work.
6. **Close the crowd loop end-to-end.** (a) Call `RegenStamina` from `ABannonFighter::Tick` (or prove a Blueprint does — currently nothing in C++ calls it, so the "fully wired" stamina path is dead until this lands); (b) place a `UBannonCrowd` in the level — no C++ creates one, so add it to the match manager/arena in C++ or confirm the Blueprint; (c) strike-resolution read of `GetOutgoingDamageMult` (one-line read, consumer named in the coupling header); (d) route pin resolution through `PinKickoutWithCrowd` (no C++ pin caller exists yet at all); (e) have the KoC2 crowd-psychology layer read `crowdFavor` via `GetCrowdFavor` when KoC2 data lands (update `docs/koc2/KOC2-CROWD-WIRING-SPEC.md` + code). Source: in-repo work + Lane E KoC2 data.
7. **Real GAS ability.** Add the `GameplayAbilities` module dep to `unreal/Source/BannonCore/BannonCore.Build.cs` (plugin already enabled in `unreal/Bannon.uproject`) and author a `UGameplayAbility` bound to the `Bannon.ShotCaller.*` tags / delegates, following the seam pattern in `BannonCombatTiming.h`. Needs a UE compile to verify. Source: in-repo work, UE 5.8 toolchain.
8. **First real UE compile of the whole north-star set.** Needs a machine with the UE 5.8 toolchain (Oracle VM `bannon-oracle-vm` is the candidate; no toolchain in this sandbox). Until then the UE side stays STRUCTURALLY_VERIFIED.
9. **Build P5–P7/P9 per the system-map plans.** Homes verified to exist: light tubes → `BannonDynamicObjectShattering` + `native/include/bannon_weapon.h`; rope tangle → `BannonDynamicRope` + `cornerEscapeStep`; Create-A-Ring → `ABannonArena` + `bannon_arena.h`; crowd-thrown weapons → `BannonCrowdWeaponHandoff` (exists, needs throw event + spawn wiring); table scaffolds → `BannonDestructibleAnnounceTables` + `tableImpact`; dive height tiers → dive system; Create-A-Weapon → weapon system + creation suite (`docs/CREATION_SUITE.md`, `server/caw/`); overexertion extended → `bannon_grapple.h` lift sim + `pinKickout`/`submissionStep`. Source: in-repo work.
10. **Neckbreaker game files — unobtainable right now, watch + source from anywhere when they exist.** No released build exists (Steam app 3083730, TBA). When/if a build surfaces — Steam release, dev demo, modding-community copy, archive.org, repack, file-sharing — pull it from wherever it can be gotten (per the generalized rule; do NOT treat as purchase-gated). Value is reference only (ragdoll feel, overexertion tuning, crowd-momentum curves, booker-mode structure) — the systems are already built. Also update `STEAM-NECKBREAKER-ADDENDUM.md`, whose ownership-gate language is now stale.
11. **Ultra Violence game files — unobtainable right now, watch for revival.** No build exists anywhere (indefinite hold, no store page). Watch @UVWPRO (Gackdaw's X) for a revival announcement; if a build ever surfaces anywhere (demo, leak, dev release, archive), pull from any source per the generalized rule. Do NOT confuse with Ultra Pro Wrestling (app 2294210, different game).
12. **Move-library row ids for spots.** Shot Caller steps key off row ids owned by the move-data lanes (VPW2/KoC2/2K pulls). Wire real ids into called spots when that data lands; until then spots can only match by kind/zone.
