# LANE C — Neckbreaker + Ultra Violence for Bannon — WORKLOG

Branch: `muse/owner-northstars` (off main 8075e7d). Never merge to main, no PR (coordinator integrates).
Lane dir: `~/workspace/grok-declined-items/lane-northstars/`. Staging: `stage/` (repo-relative paths).
Read-only source: sparse clone `~/workspace/grok-declined-items/Bannon` (never commit from it).

## 2026-11-19 — verification (files NOT obtained)
- western-heart full-tree grep for neckbreaker/ultra violence/gackdaw: **zero hits**.
- `TERABOX-MANIFEST.md`: no Neckbreaker/UV entries (only No Mercy, Pantera, SFV-planned, Def Jam-planned, Tekken7-candidate).
- western-heart `teardown/`: no Neckbreaker/UV dirs.
- Bannon repo grep: mentions only in docs (deep dives, gap plan, NORTH_STARS.md, STRUGGLE_LIFT_RESEARCH.md, controls spec) + legacy web snapshot + one comment in BannonMDickieMoves.cpp. No game files.
- Neckbreaker Steam page (app 3083730) FETCHED 2026-11-19 14:28 UTC: page live, features listed, no buy section; search index (crawled 23 days ago) + GameFAQs say release **TBA / "not yet available on Steam"**.
- Ultra Violence (Gackdaw): YouTube news item (crawled ~170 days ago) says creator placed it on **indefinite hold**, chapter titled "Ultra Violence Pro Wrestling Cancelled". Fightful 2020: release unknown, no publisher, no crowdfunding. No Steam page, no demo, no itch. NOT "Ultra Pro Wrestling" (Hyperfocus, app 2294210) — different game, do not conflate.
- Conclusion: **no files obtained for either game; nothing to pull in.** Lane builds design DNA from the deep dives. Full evidence log: `docs/northstars/VERIFICATION_2026-11-19.md` (pushed).

## 2026-11-19 — code survey (all verified in the sparse clone, main 8075e7d)
- P1 Shot Caller: zero refs — NOT BUILT. P2 Flow: zero refs — NOT BUILT.
- P3 turnbuckle: `UBannonTurnbuckleDeformationPhysics` is an **empty stub** (ctor + BeginPlay only); doc-named `exposeTurnbuckle`/`trapInCorner`/`climbTurnbuckle` appear nowhere in code. Real surface: `ABannonArena::Pads` (12 meshes), `PostImpact`, `NearestPost`, `GetPostLocation`. `UBannonCornerTrappedStateMachine` also an empty stub.
- P4 ragdoll blend: `Ragdoll::applyHit` hardcodes `blend = 0.35f`; UE `UBannonRagdollComponent::ApplyJointHit` defaults `LimbBlendWeight = 0.35f`. No impact input anywhere. `BANNON_IMPACT` as a named symbol does not exist in native/UE code (the kinetic input is impact velocity / damage).
- P8 crowd coupling: `UBannonCrowd` (Excitement/Investment/SectionHeat) is read only by crowd visuals/audio + MatchManager instancer. **Nothing feeds crowd state into wrestler stats — the loop is open.**
- GAS: only `UBannonGodWithinGAS` exists; `BannonCore.Build.cs` has NO GameplayAbilities module dep. Shot Caller GAS hooks = delegates + tag names, documented; a real UGameplayAbility needs the module dep added (coordinator follow-up, cannot compile-verify here).
- BannonRules: 15 headers compiled, one TU each in `Private/Rules/`; `HeaderSetVersion = 1`, `GetCompiledHeaderCount() = 15`.

## 2026-11-19 — build done, tests green, pushed to muse/owner-northstars
- Native laws + 5 ctest files + CMakeLists + 4 Rules TUs + Rules version bump (15→19 headers, v2).
- ctest: **16/16 pass** (11 pre-existing + 5 new), cmake 3.28 / g++ 13.3, run in `native-test/` (a copy — the sparse clone was never written to). P4 did not move the existing rig test (reference hit still 0.35).
- UE: BannonShotCaller, BannonFlowScorer (new); turnbuckle + corner-trapped stubs replaced with real APIs; ragdoll kinetic blend functions; BannonCrowdCoupling (new); fighter StaminaRegenMultiplier; PinKickoutWithCrowd; SpotCompleted crowd event. STRUCTURALLY_VERIFIED only — no UE toolchain in the sandbox, first real UE compile still ahead.
- Gitleaks 8.24.3 (installed to ~/workspace/bin): **no leaks** on the staging dir.
- Docs: NORTHSTAR_SYSTEM_MAP.md (incl. KoC2 crowd-psychology link via crowdFavor), VERIFICATION_2026-11-19.md, STEAM-NECKBREAKER-ADDENDUM.md (paste-ready; runbook lives on wwe2k-wireup, not main).
- Pushes (via github push-files, approval cards via parent), all verified live via the GitHub API (get_file_contents on the branch):
  1. `947fb4986b61eae9dea73117c0f372f3ced12ae1` — native laws + tests + Rules (19 files)
  2. `93205c29cf42417957184929ba19c8094ce0f1af` — UE components (18 files)
  3. `81397ab41b826618961804d497bf1410f7e8ed50` — docs (3 files)
  Branch head is 81397ab4. No PR opened, nothing merged to main (coordinator integrates). Zero deletions in any push.
- NOTE 2026-11-19 ~09:33 EST (memory): Oracle VM E5 Flex created (bannon-oracle-vm, 132.145.194.139) — the Steam downloads now have a machine. That is another lane's job; this lane only gated Neckbreaker in the runbook addendum.

## Build plan (in order)
1. P1 Shot Caller — `native/include/bannon_shotcaller.h` + `UBannonShotCaller` + ctest + Rules TU.
2. P2 Flow — `native/include/bannon_flow.h` + `UBannonFlowScorer` + ctest + Rules TU.
3. P3 Turnbuckle API — `native/include/bannon_turnbuckle.h` + real `UBannonTurnbuckleDeformationPhysics` + real `UBannonCornerTrappedStateMachine` + ctest + Rules TU.
4. P4 Ragdoll blend — `motorBlendAfterImpact`/`ragdollWeightAfterImpact` in `bannon_ragdoll.h`, `applyHit` uses it, `UBannonRagdollComponent::ImpactBlendFromKinetic` + `ApplyJointHitFromKinetic` + ctest.
5. P8 Crowd coupling — `native/include/bannon_crowd.h` + `UBannonCrowdCoupling` + `ABannonFighter::StaminaRegenMultiplier` wiring + ctest + Rules TU.
6. Docs — `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` (incl. KoC2 crowd-psychology link), `VERIFICATION_2026-11-19.md`, `STEAM-NECKBREAKER-ADDENDUM.md` (paste-ready runbook extension; runbook itself lives on wwe2k-wireup, not main — no add/add conflict).
7. P5/P6/P7/P9 — precise build plans in the system map doc (not built this lane).

## Feel target (Mars, via parent 2026-11-19)
Game should feel like everything WWE games have always been missing, on a commercial industry standard: AKI/2K/VPW2/KoC2 moves + systems, driven by Bannon physics (momentum/weight/collision, not canned clips), with UV + Neckbreaker mechanics on top. Shot Caller + Flow ARE that top layer. Spot steps key off move-library row ids (owned by Lanes A/D/E) + generic kinds, so real move data slots straight in. KoC2 crowd-psychology (please the crowd to advance) is the same idea as P8 from the other direction — recorded in the spec.
