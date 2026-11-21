# W5 PR B: build P5–P7/P9 (light tubes, rope tangle, Create-A-Ring, crowd throws, tables, dive tiers, Create-A-Weapon, overexertion) — stacked on PR #117

**Stacked on #117** (`muse/w5-northstars-wiring`) — retarget to `main` after #117 merges. The deferred systems from the north-star system map, built the same day as the wiring so they don't become new orphans: every one of them lands with a resolver entry point the day it's built.

## What changed

**Native laws (header-only, existing headers — no new headers, no Rules TU changes).** `bannon_weapon.h`: `lightTubeImpact` (60 N shatter threshold, cut damage + bleed) + the Create-A-Weapon builder (`buildCustomWeapon`: mass/length/material/barbed with real tradeoffs). `bannon_arena.h`: `RingSide` (normal/barbed/none/light-tube per side) + `RingLayer` (mat/boards/wire netting) + `ropeContact`/`ringLayerImpact`; `Arena` gains `sides[4]` + `layer`. `bannon_strike.h`: `diveTier` + `diveDamage` — dive damage comes from the FALL (sqrt(2gh)), deliberately NOT capped at MAX_BODY_VEL. `bannon_grapple.h`: `ropeTangles` + `ropeEscapeStep` (the `cornerEscapeStep` shape, wrap depth as extra distance). `bannon_referee.h`: `pinKickoutFatigued` + `submissionStruggleState` (the lift model's outcome shape, mirrored for holds). `bannon_crowd.h`: `pinKickoutCrowdFatigued` (crowd boost first, then fatigue eats the boosted reserve).

**P5 — light tubes + rope tangle.** `BannonDynamicObjectShattering` built out (was ctor+BeginPlay shell): `ShatterLightTube`/`EvaluateShatter` + `OnObjectShattered` delegate; lives on the arena. `BannonDynamicRope` (was an orphan — no C++ owner at all) gains its side config + `RopeContact` + `EvaluateTangle`. The corner-trap machine gains the `Tangled` state (`TangleInRopes`, escape via the fighter's per-tick `AttemptEscape`, `SmashTrappedVictim` returns 0 when tangled). Resolver: `ResolveLightTubeHit`, `ResolveRopeContact`.

**P6 — deathmatch logistics.** Create-A-Ring: the arena owns 4 ropes (configs applied in `BeginPlay`) + the deck layer; `MakeNativeArena` carries the same config into the native arena. Crowd-thrown weapons: `ThrowWeapon` (spawns the offered weapon actor, arcs it over the barricade) + `OnWeaponThrown` on the handoff; resolver `ResolveCrowdWeaponHandoff` evaluates + throws. Announce tables: `BannonDestructibleAnnounceTables` built out (was a shell) over the existing `tableImpact` law at the 250 N announce threshold; resolver `ResolveTableSpot`. Dive tiers: `GetDiveTier`/`GetDiveDamage` on the mid-air grapple; `ResolveDive` floors damage on the fall height; the catching slam now applies the fall's damage to the diver and links a Flow Reversal for the catcher.

**P7 — Create-A-Weapon.** `UBannonCreateAWeaponLibrary` (BannonEngine, next to the moveset state) + `FBannonCustomWeapon`/`FBannonCustomWeaponStats` + `FBannonMovesetState.CustomWeapons` persistence.

**P9 — overexertion extended.** The fighter's `UpdateSubmission` no longer random-walks `SubmissionProgress` (`FMath::RandRange(-2, 2)` per tick): the hold is a real joint driven by the tested native `submissionStep` law (organic tap), progress derived from the joint, `GetSubmissionStruggle` for the animation. Pin fatigue: every escaped pin adds 0.25 `PinFatigue` to the victim; the resolver threads it through the fatigued kickout laws (up to -35% of the next pin's reserve).

**BannonLaws forwards:** `LightTubeImpact`, `DiveDamage`/`DiveTier`, `RopeContact`, `RingLayerImpact`, `RopeEscapeStep`, `PinKickoutFatigued`, `PinKickoutWithCrowdFatigued`, `SubmissionStruggleState`.

**Docs.** System map: P5–P7/P9 rows BUILT + WIRED, new "W5 P5–P7/P9" section, verification 20/20.

## Verification

- **Native: ctest 20/20** (19 on PR A + new `test_w5_p5p9`, incl. the crowd-fatigue pins), cmake 3.28.3 / g++ 13.3.0.
- **UE: STRUCTURALLY_VERIFIED only** — no UE toolchain in the sandbox. Every new cross-reference hand-checked (135-check grep verification, all pass; PR A's 93-check script still passes on this tree).
- **Gitleaks clean** (5 commits scanned, no leaks). **Zero file deletions** (3 added, 29 modified, +1506/−67; commits built via mktree from verified tree SHAs, never from the sparse checkout, per the NO-SPARSE-COMMIT LAW).
- **No merges** — Mars reviews first. Do not merge from this PR description; the lane leaves the PR open.

## Honest limits / follow-ups

- **Dive tiers deviate from the gap plan on purpose:** the plan said "tiers on the existing damage curve", but the existing curve is capped at MAX_BODY_VEL — a balcony dive would hit like a top-rope splash, which defeats the tiers. The fall-velocity law is the honest build; the deviation is recorded in the system map.
- **No weapon actor classes exist in C++ yet** — the handoff's `WeaponClasses` map and the CAW in-match equipping both wait on them (Blueprint-populated for now). P7's builder + persistence are built; a built weapon appearing in-match is the follow-up.
- **Spine damage has no fighter-side pool yet** — `ResolveTableSpot` applies the poise shock and logs the spine damage. Localized spine HP is the follow-up.
- **The mid-air interception evaluation is still the MVP stub** (returns true) — the catching slam is real, the interception math is not.
- **Barricade distance is a level-design assumption** (150 cm past the ropes) — tune when the barricade mesh lands.
- **Per-fighter heat doesn't exist yet** — the handoff uses the match-level crowd favor. **StrikeMass is a ratio**, so dive masses use StrikeMass × 100 kg (documented at both call sites).
