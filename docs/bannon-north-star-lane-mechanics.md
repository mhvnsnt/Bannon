# Bannon — the owner's own mechanics and physics: inventory

- Date: 2026-11-23. Research lane, read-only; no repo writes, no pushes.
- Repo: `mhvnsnt/Bannon` (private). Branches checked: `main` and `muse/web-upgrade`
  (spot-checked `000_BANNON_PRIME_DIRECTIVE.md` on `muse/web-upgrade` — identical SHA
  `cdfde2cd…` to main, so the kinetic baseline does not diverge between the two branches).
- Method: GitHub connector code search + file reads (`000_BANNON_PRIME_DIRECTIVE.md`,
  `native/include/bannon_ragdoll.h`, `bannon_weapon.h`, `bannon_grapple.h`,
  `docs/northstars/NORTHSTAR_SYSTEM_MAP.md`, `docs/bannon-euphoria-endorphin-legit.md`,
  `docs/rig-mechanics/EUPHORIA_ENDORPHIN_RESEARCH.md`, `docs/handoff/web-upgrade-regression.md`,
  `canon/godwithin/GOD_WITHIN_mode.md`, `docs/upgrade-program/NOTES.md`),
  plus a text audit of the actual live file fetched 2026-11-23 01:56 EST
  (`~/workspace/bannon-audit-live/BANNON_v150.live.html`, HTTP 200,
  `Content-Length: 5614597`, `Last-Modified: Sun, 22 Nov 2026 16:49:46 GMT` —
  byte-identical size to the live build the owner playtested).

## How to read the "works today" column — the honest distinction

Two different things are easily confused, and this report keeps them apart:

1. **Code present in the live file** — the system exists as code inside
   `BANNON_v150.html` (verified by counting occurrences in the fetched live file).
   Most owner systems below ARE present as code.
2. **Works today in the owner's hands** — the owner playtested the live build on his
   phone (PWA) on 2026-11-23 ~07:49 EST and reported: loads in ~5 min, under 2 FPS
   (often under 1, hitting 0); characters move like Human Fall Flat ragdoll marionettes;
   **he can start a grapple and lift, and the carry works, but he CANNOT deliver or
   finish any move; strikes don't work; fight buttons don't tap/respond on touch;
   he got stuck holding an opponent in a spine buster.** So anything that depends on
   delivery, strikes, or touch buttons is **broken in practice today even though its
   code is in the file**. Only the carry itself is owner-confirmed working.
3. **Native / Unreal only** — several systems exist only in `native/` (C++ headers,
   ctest-verified 20/20 on 2026-11-19) and/or `unreal/` (structurally verified only —
   no UE toolchain in the sandbox, never compiled). Those are **not in the live web
   build at all** and cannot be until they are ported/wired into the web engine.

Standing owner rule that sets the "needs underneath" column for every row:
**the real 2K26 animation/system works first, the industry-standard way 2K26 does it;
the owner's physics/mechanics layer on top of it, hand in hand. Never a stand-in,
never skip the base layer.**

## The "mix" claim, verified

The owner describes his physics as a mix of Ultraviolence + Neckbreaker + Euphoria +
Endorphin + 2K26 ragdoll. What is actually true, per the repo's own research:

- **Real Euphoria / Endorphin cannot be bought, licensed, or pulled in by anyone,
  at any price, through any public route** (`docs/bannon-euphoria-endorphin-legit.md`,
  2026-11-22; `docs/rig-mechanics/EUPHORIA_ENDORPHIN_RESEARCH.md`, 2026-11-20:
  NaturalMotion was acquired by Zynga in 2014, Euphoria licensing ceased by 2017,
  Endorphin support ended 2014). No Euphoria/Endorphin code is in Bannon. What exists
  is a native rebuild of the *behaviour* (PD active ragdoll, impact-driven blend —
  row 5) plus a legitimate-path plan (UE5 built-in stack, Cascadeur as the living
  Endorphin equivalent).
- **Neckbreaker has no released build anywhere** (Steam app 3083730, TBA) and
  **Ultra Violence is on indefinite hold with no files** (`docs/northstars/
  STEAM-NECKBREAKER-ADDENDUM.md`). Nothing was pulled in from either game. Their
  contribution is *design DNA* rebuilt as Bannon's own systems (rows 11–15).
- **2K26 is the only one of the five that is real, obtainable material** — real 2K26
  animations/clips are the base layer everything else must sit on.

## Inventory

### 1. Apex Forklift — lift and carry a held opponent
- **What it is:** You grab an opponent, hoist them up onto your shoulders, and then
  walk around carrying them — the "forklift stick". It runs in stages driven by the
  analog stick: Setup, then Lift (hoist), then Apex (held high), then carry. A
  weight-class gate decides whether you can lift someone at all: a lighter wrestler
  cannot hoist a much heavier one, and the lift is checked by `BANNON_REACH.liftCheck`
  (strength vs mass).
- **Where it lives:** Web engine `BANNON_v150.html` — `poseGrab` / `grappleAdvance` /
  `grappleDeliver`, bricks `BANNON_LIFTPHYS` (`model.step`, `whenHoisted`) and
  `BANNON_REACH` (`liftCheck`, `scaleFor`); native mirror `native/include/bannon_grapple.h`
  (`liftStep`, `LiftSim`, `LiftInputs`); `Fighter.prototype.canLiftOpponent`.
  Named in `000_BANNON_PRIME_DIRECTIVE.md` §4 and `docs/handoff/web-upgrade-regression.md`.
- **Works today?** YES for the carry — owner-confirmed 2026-11-23: "his forklift stick
  mechanic WORKS — carry/move a held opponent around". Code is in the live file
  (23 "forklift" hits, 29 `BANNON_LIFTPHYS`, 44 `grappleDeliver`, 46 `poseGrab`).
  The lift-to-carry path is the one owner system verified working by playtest.
- **Needs underneath:** A working 2K26 grapple/lift animation (the real hoist and carry
  poses for the move being done — e.g. the spine buster lift) plus a working grapple
  grab that reaches stage 2/3; then the physics layer rides on top of that animation.

### 2. Procedural Struggle-Lift — the teeter (sine-wave struggle while hoisting)
- **What it is:** Hoisting a heavy body is a real fight, not a clean pose. While you
  lift, the whole two-body stack teeters forward/back and side to side like it might
  tip over, your knees sag, your spine bends at the apex, and it gets worse as your
  stamina drains. The wobble is driven by compound sine waves scaled by how much
  heavier the victim is and how gassed you are — never a timing minigame (owner veto:
  grapples are resolved by physics and stamina only, never by button-mashing timing).
  Underneath the sine teeter sits a real balance model: the lifter-plus-load centre of
  mass is an inverted pendulum, corrected by a PD balance law that is capped by the
  size of the feet (leave the support polygon and you crash). A near-drop can fight
  back before it fails.
- **Where it lives:** Web engine `BANNON_v150.html` — the v156 STRUGGLE-LIFT block
  (introduced 2026-07-07 commit `30979734e2`, restored to full 2026-07-27 commit
  `9816821cf9`: AMP ×2.5–3.2, lateral sway, GAS ×1.6–1.9, camera shake past |wob|>0.7,
  collapse-on-fail via `BANNON_REACH.liftCheck`); native `native/include/bannon_grapple.h`
  `liftStep` (SIMBICON-style PD balance feedback, Hof 2005 / Euphoria balance-abort).
  Documented in `docs/handoff/web-upgrade-regression.md` (owner: "the sine wave struggle
  lift teeter needs to be restored to full holiness").
- **Works today?** CODE PRESENT, FUNCTIONALLY UNVERIFIED — the teeter code is in the
  live file, and the 2026-11-19 regression investigation found no engine break in it
  (byte-identical `poseGrab` Aug→Nov), but the owner's 2026-11-23 playtest could not
  exercise it: he got stuck holding an opponent and could not deliver, and at <2 FPS
  with unresponsive fight buttons the struggle cannot be judged working. Treat as
  present-but-not-proven until a playable-speed playtest.
- **Needs underneath:** The 2K26 lift animation first (so there is a real hoist for the
  teeter to ride on), plus working stamina drain and the Forklift (row 1) reaching
  stage 2/3. Also needs the game running at playable frame rate — at <2 FPS no
  balance physics reads correctly.

### 3. 4-Quadrant Release Matrix — four different ways to finish a lift
- **What it is:** Once you are holding someone up at the apex, the four face buttons
  each finish the move a different way — the owner's canonical mapping: **A = SLAM**
  (drive them down into the mat, harder than gravity), **B = LAZY DROP** (just let go,
  zero added velocity, gravity does all the work), **X = THROW** (hurl them away along
  the direction of the stick, shallow arc, distance-focused), **Y = TOSS** (big
  spinning, steep-parabola heave — costs the most stamina and is likely to go wrong
  when you are gassed). The choice is made live at the apex, and the result (speed,
  spin, stamina cost, botch risk) is computed from your stamina and the weight
  difference, not picked from a canned animation.
- **Where it lives:** Native `native/include/bannon_weapon.h` `releaseImpulse()`
  (`ReleaseKind` R_SLAM / R_DROP / R_THROW / R_TOSS, `ReleaseResult`); web engine
  `BANNON_v150.html` `grappleDeliver(deliver, …)` with the same A/B/X/Y routing;
  `000_BANNON_PRIME_DIRECTIVE.md` §4 ("Release Matrix (owner's canonical mapping)").
- **Works today?** NO — this is the delivery the owner says is broken. Code is in the
  live file (`grappleDeliver` 44 hits), but the 2026-11-23 playtest: "CANNOT deliver/
  finish any move… got stuck holding opponent in spine buster". The matrix is the
  exact system that must be fixed for the Forklift to pay off.
- **Needs underneath:** A working 2K26 delivery animation for each move (spine buster,
  chokeslam, powerbomb — the real slam/throw/toss finish), a working grapple state
  machine that reaches the apex, and touch buttons that actually respond.

### 4. Botch physics — lifts fail like real lifts fail, never a canned "botch animation"
- **What it is:** When a lift goes wrong, there is no pre-made "oops" animation. The
  physics model itself fails and the bodies do what the failure says: **DROPPED**
  (the load slides out of your hands, gravity takes them, you stay on your feet),
  **COLLAPSE** (your legs go under a load you cannot hold overhead — both of you come
  straight down, and they land on you), or **CRASH** (the combined centre of mass
  leaves your feet and both of you topple in the direction you were leaning, at the
  pendulum's own speed). Which one happens comes from the lift model (hoist progress,
  lean, lean rate, combined centre-of-mass height), never from a dice roll.
- **Where it lives:** Native `native/include/bannon_weapon.h` `botchRelease()`
  (`BotchKind` BOTCH_DROPPED / BOTCH_COLLAPSE / BOTCH_CRASH, `BotchResult`) and
  `native/include/bannon_grapple.h` `liftStep` outcomes LIFT_DROPPED / LIFT_COLLAPSE /
  LIFT_CRASH / LIFT_STALL; web mirror `BANNON_LIFTPHYS.model.botchRelease` in
  `BANNON_v150.html`; `000_BANNON_PRIME_DIRECTIVE.md` §4 ("Botch physics" / "Botch Matrix").
- **Works today?** CODE PRESENT, NOT PROVEN IN PLAY — "botch" appears 92 times in the
  live file, but botches only trigger through the lift model, and the owner's playtest
  never got far enough (stuck in the hold, no delivery) to see one. Unverified live.
- **Needs underneath:** The Forklift + Struggle-Lift (rows 1–2) actually running, so
  the lift model has real hoist progress and lean to fail on; plus the 2K26 lift
  animation underneath.

### 5. Active ragdoll — Verlet + PD joints, impact-driven blend (the Euphoria-like core)
- **What it is:** Every wrestler's body is a live physics puppet, not a pose: joints
  are pulled toward their animation targets by PD (proportional-derivative) motors
  while physics impulses fight back on impact — upright and controlled when unopposed,
  giving way when hit, then recovering. On top of that, how limp a body goes depends
  on how hard the hit was (the Neckbreaker principle "no two impacts are the same"):
  a light tap barely loosens a limb, a finisher-level impact drops it near-limp.
  The whole thing steps at a fixed 1/120 s so it never jitters.
- **Where it lives:** Native `native/include/bannon_ragdoll.h`
  (`motorBlendAfterImpact` / `ragdollWeightAfterImpact`, `PDJoint`, `RigidBody`,
  `constrainBone`) and `native/include/bannon_rig.h` (`Ragdoll`, `applyHit`);
  Unreal `unreal/Source/BannonCore/.../BannonRagdollComponent.{h,cpp}`
  (`ImpactBlendFromKinetic`); web engine `BANNON_v150.html` Verlet/PD joint code
  ("verlet" 45 hits, "ragdoll" 376 hits, "Ragdoll" 176).
- **Works today?** PARTIAL / DEGRADED — the ragdoll code is in the live file and it
  runs (bodies move), but the owner reports the result looks wrong: "characters move
  like Human Fall Flat ragdoll marionette puppets — no weight, no stepping like WWE
  2K26". The physics is there; the weight and the walk are not. Native side is
  ctest-verified (`test_ragdoll_blend`); the UE component is structurally verified
  only, never compiled.
- **Needs underneath:** Real 2K26 walk/step/idle animations driving the PD targets
  (the motors need a real animation to pull toward — without it the body is a limp
  puppet), plus the performance fix so the fixed-step simulation is not starved at
  <2 FPS.

### 6. The Euphoria / Endorphin rebuild plan — the named "mix", as a plan (not the real middleware)
- **What it is:** The owner's direction is to "get the top industry-standard commercial
  versions of Endorphin and Euphoria pulled in and wired up 100%". The repo's own
  research (2026-11-20, re-verified 2026-11-22) established this is impossible for
  the real products — there is no store, SDK, or licence to buy. The legitimate plan
  is to rebuild the same behaviour from licensable parts: UE5's built-in stack
  (free with the engine) plus open equivalents, with Nekki's Cascadeur as the closest
  living equivalent to Endorphin. This is a plan/doc, not a system in the game.
- **Where it lives:** Docs only — `docs/bannon-euphoria-endorphin-legit.md` and
  `docs/rig-mechanics/EUPHORIA_ENDORPHIN_RESEARCH.md` (and the phase-4 copy under
  `docs/lane-records/rig-mechanics/phase4/`). No Euphoria/Endorphin code anywhere.
- **Works today?** NO — not a runnable system. Do not report it as in the game.
- **Needs underneath:** The UE5 stack / Cascadeur pipeline to be built and wired, on
  top of the 2K26 animation base (row 5's PD ragdoll is the in-engine stand-in today).

### 7. Poise system — crumple is separate from health
- **What it is:** A wrestler has a separate "poise" meter from health. Getting hit
  drains poise; when poise breaks, the body crumples — independently of how much
  health is left. A fresh wrestler can be folded by a heavy sequence, and a nearly
  dead wrestler can still be standing tall. Health and poise must never be coupled.
- **Where it lives:** `000_BANNON_PRIME_DIRECTIVE.md` §4–5 ("Poise system: crumple is
  poise-driven and INDEPENDENT of HP"); native `native/include/bannon_rig.h`
  (`WrestlerState` poise) and `bannon_grapple.h` (grapple drains defender poise);
  web engine `BANNON_v150.html` ("poise" ~110 hits).
- **Works today?** CODE PRESENT, UNVERIFIED IN PLAY — in the live file, but the
  owner's playtest could not land strikes, so poise-driven crumple could not be
  observed. Treat as unproven live.
- **Needs underneath:** Working strikes (real 2K26 strike animations landing) so
  poise has hits to respond to.

### 8. Weapon physics — weapons are physical objects with mass, not props
- **What it is:** A chair, kendo stick, ladder, or steel steps is a real object with
  weight. Carrying one leans your body back and shifts your balance; every swing
  costs stamina based on the weapon's mass times swing speed; a whiffed swing costs
  2.5× (your momentum over-extends); getting reversed adds a flat stamina shock; a
  damaged arm caps how fast you can swing and inflates the cost — swinging a chair
  with a wrecked arm will gas you out. Hard hits dent/bend the weapon (integrity)
  and can knock it out of your grip.
- **Where it lives:** Native `native/include/bannon_weapon.h` (`Weapon`,
  `weaponLeanBack`, `swingStaminaCost`, `swingVelocityCap`, `weaponImpact`) and
  `native/CMakeLists.txt` (`test_weapon`); web engine `BANNON_v150.html`
  (`BANNON_WEAPONS` 19 hits, MDickie weapon degradation tracked by God Mode OS).
- **Works today?** NATIVE ONLY, in effect — the native law is ctest-verified, but
  the web build's weapon play was not exercised in the owner's playtest (strikes
  don't work) and no weapon actor classes exist in C++ yet for the UE side.
  Not proven live.
- **Needs underneath:** Working 2K26 weapon-swing animations and a working strike
  system (row 7) for the stamina/mass costs to attach to.

### 9. Dynamic Pin + 38-pin catalogue
- **What it is:** A pin is not a button prompt — it triggers from geometry: the
  opponent's shoulder blades (scapulae) actually touching the mat. Around that sits
  a catalogue of 38 distinct pins (lateral press, schoolboy, La Magistral, feet on
  the ropes, and so on) with match rules deciding the count, rope breaks, and
  whether the referee polices anything; escaping a pin eats up to 35% of your
  stamina when fatigued, and crowd heat can help the kickout.
- **Where it lives:** `000_BANNON_PRIME_DIRECTIVE.md` §4 ("The Dynamic Pin:
  geometry-based trigger reading opponent scapula collision with the mat");
  web engine `BANNON_v150.html` `BANNON_PINS` (rules, catalogue, `cover`, 21 hits);
  native/UE `native/include/bannon_referee.h` (`pinKickoutFatigued`) and
  `unreal/.../BannonLaws.{h,cpp}` (`PinKickoutWithCrowd`).
- **Works today?** PARTIAL — the pin catalogue and rules code are in the live file
  ("pin" 1,495 hits), but the geometry trigger itself (scapula-to-mat) was not
  verified in the live file (scapula hits there are joint-anatomy data), and pins
  were not exercised in the owner's playtest. The native kickout-fatigue law is
  ctest-verified; the crowd-helped kickout is UE-only.
- **Needs underneath:** Working 2K26 pin/cover animations and a working grapple/
  downed state that puts a body on the mat in the first place.

### 10. Modifier Network — contextual moves: Corner-Stalk Ambush, finisher routing
- **What it is:** Holding a modifier plus an input does more than the base move —
  it triggers deep positional logic based on where you both are. The named example
  is the Corner-Stalk Ambush: stalking a grounded opponent in the corner to trigger
  a special attack. The same network routes finishers and signatures contextually
  (which finisher you get depends on position and state). Reversals live on the
  existing DODGE button by owner rule — no new button is invented for them.
- **Where it lives:** `000_BANNON_PRIME_DIRECTIVE.md` §2/§4 ("The Modifier Network:
  Modifiers + inputs trigger deep positional logic (e.g., Corner-Stalk Ambush
  against grounded opponents, contextual Finisher/Signature routing)").
- **Works today?** UNVERIFIED — named in the Prime Directive as baseline reality,
  but no separate brick/module for it was found in the live file under that name,
  and it was not exercised in the owner's playtest. Treat as design claim, not
  proven live.
- **Needs underneath:** Working 2K26 positional/grounded/corner animations and a
  working finisher/signature system to route between.

### 11. Shot Caller — live spot-calling (Ultra Violence design DNA)
- **What it is:** You call the next spot live, mid-match — a short sequence of up to
  6 moves inside a 20-second window. Pull it off in order and the crowd heat and your
  score multiplier climb (a 3-step spot: heat 57, multiplier 1.75×); go off-script and
  you lose the bonus and raise chaos. The AI booker picks spots based on crowd heat
  and stamina. There are two forms the owner wants: pre-match spot calling (both
  players call spots before the match, the Ultra Violence form) and live impromptu
  calling (Bannon's current live form).
- **Where it lives:** Native `native/include/bannon_shotcaller.h` + Unreal
  `unreal/Source/BannonCore/{Public,Private}/BannonShotCaller.{h,cpp}` +
  `native/tests/test_shotcaller.cpp` (wired 2026-11-19 into `UBannonCombatResolver`
  on the match manager); web engine `BANNON_v150.html` has its own older brick
  `window.BANNON_SHOTCALLER` (`SPOTS`, `call`, `land`, `miss`, `rating`, keyboard
  1–7 to call a spot; 7 hits) fed by `trackDamage`. Reference:
  `docs/northstars/ULTRAVIOLENCE_DEEP_DIVE.md` §7;
  `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` P1.
- **Works today?** WEB BRICK PRESENT, NATIVE NOT IN LIVE — the web Shot Caller brick
  is in the live file, but spot-calling was not exercised in the owner's playtest
  (fight buttons don't respond) and the wired native/UE version is not in the web
  build. Unproven live.
- **Needs underneath:** Working strikes/grapples that actually land (spots are scored
  off real landed moves) — i.e. the 2K26 move animations first; the native version
  additionally needs a real UE compile and a port into the web engine.

### 12. BANNON_FLOW — combo / rhythm scoring, including taunts
- **What it is:** Hits chained inside a timing window (1.1 s, 1.6 s after a taunt)
  build a flow score and a damage multiplier — a 5-chain scores 65 vs 50 unchained
  (+30%). A mistimed input or silence breaks the chain; taunts link into chains and
  pay crowd heat; the score is weighted by how hard the hit was. Getting hit kills
  your flow.
- **Where it lives:** Native `native/include/bannon_flow.h` + Unreal
  `unreal/Source/BannonCore/{Public,Private}/BannonFlowScorer.{h,cpp}` +
  `native/tests/test_flow.cpp` (one scorer per fighter, wired 2026-11-19);
  web engine `BANNON_v150.html` `window.BANNON_FLOW` (`land`, `takeHit`,
  `multiplier`, tiers/cadence; 8 hits) hooked into the damage path.
  Reference: `docs/northstars/ULTRAVIOLENCE_DEEP_DIVE.md` §4;
  `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` P2.
- **Works today?** WEB BRICK PRESENT, NATIVE NOT IN LIVE — same status as row 11.
  Cannot be proven live while strikes don't land.
- **Needs underneath:** Working 2K26 strike/grapple animations landing in rhythm;
  the native version needs a UE compile and a web port.

### 13. Crowd Momentum — the crowd changes how wrestlers perform
- **What it is:** The crowd is not decoration — it feeds back into the wrestlers.
  A dead room drags you down (stamina regen 0.80×, damage 0.95×, no kickout help);
  a hot room lifts you (regen 1.40×, damage 1.10×, kickout +0.15). The loop was
  open (crowd state fed nothing into stats) until the 2026-11-19 wiring closed it.
- **Where it lives:** Native `native/include/bannon_crowd.h` + Unreal
  `unreal/Source/BannonCore/{Public,Private}/BannonCrowdCoupling.{h,cpp}`,
  `BannonFighter.{h,cpp}` (`StaminaRegenMultiplier`), `BannonLaws.{h,cpp}`
  (`PinKickoutWithCrowd`); `native/tests/test_crowd_coupling.cpp`.
  Reference: `docs/northstars/NECKBREAKER_DEEP_DIVE.md` §4;
  `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` P8.
  Web engine has crowd code (`BANNON_CROWD` 25 hits, "crowd" 382 hits) but no
  `crowdFavor` reader in the live file — the closed loop is native/UE only.
- **Works today?** NO (live) — native law ctest-verified, UE structurally verified
  only, and the feedback loop is absent from the live web build. Not in the game
  the owner can play.
- **Needs underneath:** Working hits/pins for the crowd to react to (2K26 base),
  plus a port of the coupling into the web engine.

### 14. Turnbuckle API + corner trap + rope tangle (+ climb)
- **What it is:** Turnbuckles are real, breakable objects: expose a pad and smashing
  someone into the bare steel hurts 4× (19.8 vs 4.95 damage at 3 m/s / 100 kg);
  deformation accumulates until the pad knocks loose, with a bleed-risk hook.
  Whip someone into a corner and they are *trapped* there — escape is a stamina-gated
  struggle — and you can smash the trapped victim. Running into the ropes slow or
  gassed doesn't rebound you, it tangles you in them, and escape takes longer the
  deeper the wrap. You can also climb a turnbuckle to the perch for a dive.
- **Where it lives:** Native `native/include/bannon_turnbuckle.h` (`ExposePad` /
  `IsPadExposed` / `SmashInto`, `TrapInCorner` / `AttemptEscape` /
  `SmashTrappedVictim`, `ropeTangles` / `ropeEscapeStep` in `bannon_grapple.h`) +
  Unreal `BannonTurnbuckleDeformationPhysics` and
  `BannonCornerTrappedStateMachine` + `UBannonALSMovementComponent::ClimbTurnbuckle`;
  `native/tests/test_turnbuckle.cpp`.
  Reference: `docs/northstars/NECKBREAKER_DEEP_DIVE.md` §3;
  `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` P3, P5.
  Web engine has turnbuckle mentions (61 hits) but `ropeTangles` is 0 hits in the
  live file — the tangle/trap system is not in the web build.
- **Works today?** NO (live) — native built + wired (2026-11-19, ctest-verified),
  UE structurally verified only, not in the live web build.
- **Needs underneath:** Working 2K26 whip/corner/turnbuckle animations (Irish whip,
  corner trap, climb, dive off the perch) plus a web port of the native laws.

### 15. Dive tiers — damage comes from the fall
- **What it is:** Diving off the top rope (or a balcony) hurts based on how far you
  fell — real fall physics, sqrt(2gh) — and deliberately NOT capped at the normal
  body-velocity cap, because a 20 ft balcony dive falling at 10.9 m/s must hit harder
  than a top-rope splash. There are height tiers, and a catching slam applies the
  fall damage too.
- **Where it lives:** Native `bannon_strike.h` (`diveTier` + `diveDamage`) +
  Unreal resolver `ResolveDive`; `native/tests/test_w5_p5p9.cpp`.
  Reference: `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` P6.
  Web engine has dive code (`BANNON_EXERT` covers dives, Phase 1) but the native
  `diveTier` law is not in the live file as such.
- **Works today?** NO (live) — native built + wired, UE structurally verified only,
  not in the live web build. Dives were not exercised in the owner's playtest.
- **Needs underneath:** Working 2K26 dive animations (top-rope, balcony) and a working
  climb to the perch (row 14), plus a web port.

### 16. Submission struggle + overexertion — BANNON_EXERT (lift physics applied to every move)
- **What it is:** The owner's 2026-11-19 direction: the lift/struggle/exertion physics
  must apply to *every* move, not just lifts. A submission hold is a real joint driven
  by a physics law (`submissionStep`) — no random-walk, the hold is a live
  strength-vs-overexertion contest that can break a grip — and the same exertion model
  (BANNON_EXERT) now covers grapples, strikes, running, and dives, with phases for
  ground/subs/pins, getups, transitions, and taunts still to come. Overexertion sag
  (gassed big swings legitimately taking 1.5–2 s) and Dynamic Speed Scaling (stamina
  scales strike speed and state time) are part of the same model.
- **Where it lives:** Web engine `BANNON_v150.html` `BANNON_EXERT` (23 hits;
  "Phases 0 + 1 + 4 of the LIFTPHYS-to-every-move plan, docs/LIFTPHYS-EVERY-MOVE-PLAN.md;
  owner 2026-11-19"); native `submissionStep` law + `UpdateSubmission` (UE fighter).
  Plan: `docs/upgrade-program/NOTES.md` (Mars directives 2026-11-19 ~18:02).
- **Works today?** PARTIAL — the exertion brick is in the live file (grapple/dive
  phases), but the submission law is native/UE only (`submissionStep` 1 hit in the
  live file — a reference, not the law), phases for ground/subs/pins/getups/taunts
  are unbuilt, and nothing here was exercised in the owner's playtest.
- **Needs underneath:** Working 2K26 grapple/strike/dive/submission animations for each
  move family the model is extended to; the submission law needs a web port.

### 17. Visceral selling — adrenaline/endorphin cascade, locational selling, damage tells, 15-surface matrix
- **What it is:** Damage is *shown* on the body, not just counted. Body parts wear out
  (head, ribs, arms, legs, spine — 0 fresh to 100 destroyed) and the wrestler sells it:
  limps, rib guards, sagging arms, spinal hunch, hand-to-hurt reactions. An adrenaline
  surge (with an endorphin cascade, a crash afterwards, and an ADRN HUD bar) changes
  what you can do; damage tells telegraph what is hurt; whiffed swings are penalised;
  and what you land on matters — a 15-surface damage/bounce/hazard/break matrix
  (mat, apron, concrete, steel, hazards) scales knockdown damage by the surface.
- **Where it lives:** Web engine `BANNON_v150.html` — Brick 19 "ENDORPHIN / ADRENALINE +
  DAMAGE TELLS" (`Fighter.prototype.__endorphin`, per-frame adrenaline tick:
  cooldown → CRASH → recovery), "VISCERAL COMBAT" brick (recovery-lock follow-through
  + locational selling + spine clamp), `env.surfaces` brick ("15-surface damage/bounce/
  hazard/break matrix", `surfaceAt()`), Brick 24 "LIMB INTEGRITY" (bones clamped to
  rest length — no stretched-stick limbs). Counts in live file: adrenaline 29,
  endorphin 6, whiff 77, "15-surface" present.
- **Works today?** CODE PRESENT, UNVERIFIED IN PLAY — all of it is in the live file,
  but it rides on strikes and knockdowns landing, which the owner says don't work;
  and at <2 FPS the sells cannot be judged. Unproven live.
- **Needs underneath:** Working 2K26 strike/knockdown/sell animations (the tells and
  sells are layered on real hit reactions, not replacements for them).

### 18. GOD WITHIN personas + God Mode OS (from the OTTR books)
- **What it is:** From the owner's books (OTTR, Books 1–7): one man, three fightable
  states, swapped as physics multipliers — not three characters. **Marquis** (unmasked
  baseline, technician: lowest damage, no stagger resistance, best counter/reversal
  windows, highest skill ceiling); **Bannon** (the mask, powerhouse: high stagger
  resistance, slower, every connect counts); **Maime** (the paint, feral: highest raw
  damage and evasion variance, but movement is erratic *on purpose*, fewer telegraph
  tells, max impact velocity). Over it sits **God Mode OS**, a live neuralink overlay
  (not a pause menu): a Tekken-5-Devil-Within radar map, MDickie weapon-degradation
  tracking, and a real-time **Corruption vs Purity** meter. Front-office backdoors
  (Combs draining stamina with bloatware, Kennedy blinding the radar) are part of the
  design. The mode replays Book 3 Ch.31–40's shape as match-based story, and New Game
  Plus starts a VIP-escort act playing as Tyneshia.
- **Where it lives:** Design canon `canon/godwithin/GOD_WITHIN_mode.md` (distilled from
  the owner's design transcripts); native `native/include/bannon_persona.h` (the three
  persona states as a state machine on physics multipliers); web engine
  `BANNON_v150.html` `BANNON_GODWITHIN` (93 hits), "persona" 98 hits, `BANNON_AI_DNA`
  (27 hits), GOD MODE OS terminal (per Prime Directive §1); `BANNON_DNA` / CAW-DNA.
- **Works today?** CODE PRESENT, UNVERIFIED IN PLAY — the mode and persona code are in
  the live file (Corruption 4 hits, Purity 1 hit), but the persona swap and the OS
  overlay were not exercised in the owner's playtest, and the story acts are design
  canon, not a playable mode yet. Treat as present-but-unproven; the New Game Plus
  escort act is design only.
- **Needs underneath:** The full 2K26 combat base working first (personas are multipliers
  on strikes, stagger, and movement — they need real strikes, stagger, and movement
  to multiply), plus the persona state machine wired into the web engine's fighter.

### 19. Native grapple limb-lock solver (the hold underneath the Forklift)
- **What it is:** The core hold itself is pure physics state, not a canned animation:
  the defender's locked joint is kinematically driven onto the attacker's grip point
  (weight transfers into the hold), grip tension drains over time and with the
  defender's mashing, leverage swings on the stamina difference, and the hold breaks
  on tension-out or a leverage reversal. The attacker spends stamina holding; the
  defender loses poise while controlled.
- **Where it lives:** Native `native/include/bannon_grapple.h` (`Grapple`,
  `GrappleSolver::step`, `engage`); Unreal wrapper
  `unreal/Source/BannonRules/Private/Rules/Rules_bannon_grapple.cpp`.
- **Works today?** NO (live) — native only, ctest-verified as a law; the web engine
  has its own grapple state machine (`poseGrab` etc.) instead. Not in the playable build.
- **Needs underneath:** A 2K26 grapple animation to drive the locked joint toward, plus
  a web port if the native solver is meant to replace the web grapple.

## What is NOT an owner mechanic (excluded on purpose)

- **Real Euphoria / Endorphin, real Neckbreaker, real Ultra Violence** — none of
  their code, builds, or files are in Bannon or obtainable (see "The 'mix' claim"
  above). Only design DNA rebuilt as Bannon's own systems.
- **2K26 systems themselves** (2K26 animations, 2K26 arena/show creator, 2K26
  movesets) — those are the industry-standard base layer, not the owner's inventions.
- **Standard wrestling systems** (Irish whip, rope rebound, zoning, reversals on
  DODGE, match types, rosters, CAW/DNA, entrances) — present in the engine, but not
  owner-unique; the owner's layer is what sits on top of them.
- **GOD MODE OS terminal / model import + auto-rig / rigready skinning** — tooling
  around the game, not combat mechanics; noted in Prime Directive §1 only.

## Summary counts

- 19 owner systems inventoried.
- Owner-confirmed working today in the live build: **1** (Apex Forklift carry, row 1).
- Code present in the live file but unproven/broken in the owner's playtest: **9**
  (rows 2, 3, 4, 7, 9, 11-web, 12-web, 17, 18 — delivery, strikes, and touch buttons
  are what fail, which takes most of these down with them).
- Native/UE only, not in the live build at all: **7** (rows 5-UE half, 6, 8-UE half,
  13, 14, 15, 19; row 16 partly).
- Not a runnable system at all: **1** (row 6, the Euphoria/Endorphin plan).

## Open questions / gaps found (for the parent, not the owner)

1. The Modifier Network / Corner-Stalk Ambush (row 10) is asserted as baseline in
   the Prime Directive but no module under that name was found in the live file —
   needs a code-locating pass before anyone claims it works.
2. The Dynamic Pin geometry trigger (row 9) is asserted in the Prime Directive but
   the live file's scapula hits are joint-anatomy data, not a pin trigger — same
   caveat.
3. The live file the owner playtested (5,614,597 B, 2026-11-22 16:49 GMT) contains
   far more than "ring kit + chop only" — the forklift, LIFTPHYS, pins, Shot Caller
   and Flow bricks, personas, and God Within code are all in it. The failure is
   functional (delivery/strikes/touch/<2 FPS), not absence of code. Any status that
   says "only ring kit + chop" understates what is in the file and misdirects the fix.
4. The anim-live workspace build (`~/workspace/bannon-animations-live/
   BANNON_v150.animlive.html`, 6,447,335 B) is the one that wires 2K26 clips into the
   engine — it is on branch `muse/web-upgrade` (commit `73c7a8a`), not on main and
   not live. That is the missing link between the 2K26 base and rows 1–5, 7, 17, 18.
