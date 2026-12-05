# COMPLETE BANNON ENGINE — Audit (2026-12-04)

**Order:** Mars, 2026-12-04 13:47 — "keep that engine problem and the teleporting problem from
happening and get the fix complete engine working... go audit and fix everything based on the
top level industry standard open source or closed source stuff we can reverse engineer or
decode or decrypt or whatever or extract."
**Starts from (not redone):** `~/workspace/bannon-glitch-audit/AUDIT.md` (14 web-engine defects,
measured) + `~/workspace/bannon-glitch-audit/engine-fix/re-record/GATE.md` (re-record gate:
still fails on shape) + `~/workspace/unreal-engine/PROGRESS.md` (UE5+Lyra program state) +
`~/workspace/unreal-engine/LYRA_ADAPTATION.md` (v0.1 adaptation map).
**Verified state today (by me, not from a report):**
- Workspace **71.8 GB logical used / ~143 GB quota → ~71 GB headroom** (`du --apparent-size`;
  df says 100 GB free physical — irrelevant, quota counts logical).
- **Bannon clone SURVIVES** in `~/workspace/unreal-engine/Bannon/` (177 MB, HEAD `45d6487f`,
  `unreal/Bannon.uproject` + Config/Content/Source/ThirdParty intact). Correction: the
  13:46 check tested the wrong path (`Bannon/Bannon.uproject`); the uproject is at
  `Bannon/unreal/Bannon.uproject`. No re-clone needed. **It holds the engine-fix lane's
  UNCOMMITTED work** (`M BANNON_v150.html`, `M BANNON_v150.src.html`,
  `M assets/vendor/GLTFLoader.js`, untracked `SkeletonUtils.js`, `three-mesh-bvh/`) —
  never `git checkout` / reset / clean this checkout.
- **UnrealEngine/ and Lyra/ are GONE** (cleared Nov 27 disk clear). Only scripts + docs survive.
- Scripts intact: `clone-all.sh`, `clone-retry.sh`, `run-setup*.sh`, `resume-toolchain.sh`,
  `run-gitdeps*.sh`, `run-gitdeps-loop.sh`, `run-gpf.sh`, `run-build-editor.sh`,
  `capture-shot.sh`, `capture-video.sh`. `run-build-editor.sh` enforces the disk guard
  (refuses to start below 45 GB logical headroom, exits 2 cleanly).
- GitHub credential path: `~/workspace/mpersona-scaffold/.env` holds
  `GITHUB_PERSONAL_ACCESS_TOKEN` (no `GH_TOKEN` line); `~/.git-credentials` and
  `~/.git-credentials-bannon` exist (mode 600). Rebuild lane verifies with a dry
  `git ls-remote` before cloning; never print a token value.

## The four defects — defect, industry reference, verdict, fix

### (a) TELEPORTING — B3 post-release translation (≤1.2 m/frame), B2 lift snap (~1.1 m), f0→f1 pop (0.34–0.92 m), B9 getup stale-read pop (1.29–2.89 m)
- **Reference:** UE5/Lyra — motion comes from animation clips (AnimSequence) + continuous
  physics (Chaos). Position is the integral of velocity every tick. There is no code path
  that translates a body by 1.2 m in one frame; a teleport can only happen if code
  explicitly calls `SetActorLocation` / teleports a body, which the wiring simply does not do.
- **Verdict: FIXED BY CONSTRUCTION.** The web engine teleports because it manually sets
  positions (root assignment at the stage flip, translating every Verlet particle,
  stale `_arV` reads). In UE5 the root motion comes from the clip and the body is never
  re-positioned by gameplay code.
- **Specific fix (one, in wiring):** the directional correction becomes a *steering input*,
  not a position jump — MotionWarping warps the clip's root motion to the called landing
  spot (the ring-out path in the web engine already proved the guide pattern; the in-ring
  path must use it too). The 1.2 m correction clamp is deleted, not retuned. Getup: the
  animation-to-ragdoll blend is re-seeded from the prone pose (no stale read exists — UE5
  has no `_arV` shadow skeleton).

### (b) JUMPINESS — gs1–gs3 median joint jump 0.158–0.308 m/frame vs 0.05 m gate; 14% of d1 gs123 frames >0.5 m; actuator deviation gate trips on 50–92% of frames
- **Reference:** UE5 AnimBlueprint + ControlRig + FullBodyIK. A clip's joints move
  0.02–0.05 m/frame because the capture did. Blends are continuous (blend weights ramp
  over a window); ControlRig targets are driven through damped interpolation, not assigned
  fresh every frame.
- **Verdict: FIXED BY CONSTRUCTION for clip-driven phases; SPECIFIC FIX for the hybrid phases.**
  The web engine's jumpiness came from springs/clamps recomputing the pose fresh every
  frame with nothing tying one frame to the next. In UE5 the same trap is driving
  ControlRig targets discontinuously — the fix is to drive every procedural target through
  interpolation (damped springs with continuous state, `FInterpTo`-class smoothing) and to
  let the animation, not code, own the pose. The forklift arc, the carry, and the
  clip↔physics handoff are the only procedural phases; they get continuous targets, never
  per-frame assignment.
- **Specific fix:** (1) all procedural pose targets (forklift lift/arc, carry height,
  grip) pass through a one-frame-history damper; (2) the release→ragdoll handoff is a timed
  blend with matching velocities (the web full-move lane's join problem, RMS 0.489 m —
  solved by MotionWarping + a blend window, not a hard cut); (3) the gate re-measures
  joint jump per frame in the new engine (same 0.05 m gate).

### (c) ARM-SWAP / TWIST / FLASH — wrist whip p95 48.6°, actuator clamp forcing the torso to fake a flat landing (raw d6/r_b arrival is feet-first), engine L/R labels mirrored (engine `shL` is the anatomical RIGHT shoulder)
- **Reference:** UE5 retarget (IK Rig + IK Retargeter) + Physical Animation / Chaos
  articulation limits + AnimBlueprint joint limits. A clip's joint rotations are the
  capture's — continuous, no whip, no mirror, because the mapping is one fixed named-bone
  table verified once against the source skeleton.
- **Verdict: FIXED BY CONSTRUCTION for clip phases; SPECIFIC FIX for the mapping + the handoff.**
  The web engine's arm-swap came from three stacked causes: (i) the L/R mirror in BONE_MAP;
  (ii) the grip spring chasing a target moving 0.5–0.8 m/frame with one-frame staleness;
  (iii) the actuator clamp rotating the torso to fake a flat landing because the raw
  arrival was feet-first.
- **Specific fix:** (1) ONE canonical bone map, built once in the IK Rig from the GLB rest
  lengths (`bones.json`) and verified on the GS6 clip before any other move is wired —
  the mirror is caught at the map, never in a render; (2) the grip is a constraint, not a
  chase — hands are coupled to the same chest anchor the victim's root is glued to
  (the web B5 fix, carried into the ControlRig); (3) no clamp fakes a landing — the Chaos
  ragdoll settles to the real rest pose (flat on back, GS6 f342: pelvis 0.141, knee 160°),
  and the animation→ragdoll blend is timed; (4) joint limits are engine-native
  (twist ≤45°, knee ≥40°, neck ≥120° enforced by the articulation, not a render-side patch).

### (d) SHAPE — the web engine invents the move from a frozen pose + phase-keyed arch instead of playing the source clip (A1: full clip binding was not buildable — no FBX clips resident in the engine)
- **Reference:** UE5/Lyra animation — the move IS the clip. AnimBlueprint plays the
  AnimSequence; GameplayAbilities (GAS) trigger it; MotionWarping adapts the root motion
  to the target. 2K26's data is the shape source: 4,394 converted motions in the repo,
  GS6 German (motion 50984, DELIVER [99,342]) and OBB7 Overhead Belly-to-Belly 7
  (motion 50296) first.
- **Verdict: FIXED BY CONSTRUCTION once the clip is resident.** There is no frozen pose and
  no phase-keyed arch in the UE5 path — the German's back-bridge is the capture's
  back-bridge (attacker torso 5°→89° during delivery, victim lands 96°, feet 1.08 m up).
  The forklift/physics layer modulates the arc and decides the landing surface; it does
  not author the shape.
- **Specific fix:** the conversion step that was never done — convert GS6 + OBB7 into
  resident UE5 AnimSequences (from the Stage 1/1b converted clips already in the repo),
  bind them as the moves' shape, and prove them side by side vs the source before any
  other move is wired. The web engine's phase-keyed fallback is retired, not carried over.

## Requirement 1 (Mars, 2026-12-04 13:57) — FULLY COMPILED, COMMERCIAL-STANDARD

2K ships fully compiled with no engine source to pull — so do we, the way commercial
games do it. The deliverable is the **compiled native build**: the editor build (M3),
then a **packaged Development build of the Bannon project** (new milestone M6b, after
the first playable scene M6). C++ compiled to a native executable — not the interpreted
web page (`BANNON_v150.src.html`) the live game runs on now. **The web version stays
as-is for now** — it is the thing Mars opens on his phone. The compiled UE5 build is
the real engine. **In every report, say which build the numbers come from — never
present web-engine numbers as the compiled engine's numbers.** The gate (joint jump,
lift snap, peak pelvis, wrist→waist, zone contact) is re-measured in the compiled
build, not quoted from the web re-record.

## Requirement 2 (Mars, 2026-12-04 13:57) — MDICKIE'S WAY ON TOP, ALONGSIDE THE 2K WAY

Build on top of how 2K does it AND how MDickie does it. The MDickie material is
**verified on disk** (not from a report): `~/workspace/godwithin-we-devilwithin/`
(13 MB) holds the Wrestling Empire v1.8.0 full C# decompile — 89 files in
`sources/we-decompile/decompiled/Assembly-CSharp/`, `DFOGOCNBECG.cs` 93,059 lines —
and the official manual v1.8.0 (`sources/we-decompile/docs/Manual.txt`). Grounded in
`~/workspace/bannon-move-variation/revision/d-reversal-systems.md` +
`~/workspace/bannon-move-variation/DESIGN.md` (the only code-level reversal source).
- **What layers in (WIRED FROM THE LANE'S REPORT — `~/workspace/mdickie-newest-pull/REPORT.md`, 2026-12-04 14:17):**
  - **Blending — CORRECTED (the old "hard anim-id switches, no crossfade" claim is WRONG, report §9.1–9.2):** the logic switches anim ids hard, but the VISUAL blend is real and universal — central per-frame driver `FEACEIIIAHK()` (`DFOGOCNBECG.cs:33133`) runs Unity `Animator.CrossFade` on every anim change, phase-matched, computed duration (avg of the two clips' per-frame normalized lengths × rate × decaying 1.5→0.5 weight, framerate compensation). Blend INTO a reversal: parry anim 209, defender forced onto the attacker's anim id + frame, attacker pushed to anim+1 (Receive side) at the same frame, turned 180°, driver crossfades both in. Blend OUT: at parry frame ≥7 a roll picks strike or a counter that starts MID-TIMELINE (frame 7/13/14…), skipping setup. **UE5 wiring = the same shape: hard logic switch (state machine) + computed crossfade in the animation driver (AnimBlueprint blend nodes, phase-matched) — NOT authored per-transition blends.** The old "floor the UE5 glue must beat" framing is retired — MDickie's driver IS the model.
  - **Dynamic selection — two stages (report §3):** Stage 1 gate roll `GOIDLMAMLJI()` — fires only on roll 0–3 out of 0..num2, where num2 = 150 − defender agility, scaled by size/weight ratio (`NPOCCMLMFCL`), momentum (×2/÷2), difficulty, grounded (÷10), weapons (×5), paired (÷2). **Lifts are MORE counterable** (1100s attack anims halve the range). Stage 2 incoming-class table — parry classes 49–52 vs direct counter −1..−5 — picks from the defender's own `moveFront[1..12]` + fixed overrides. Weighting lives in the gate; picks are uniform rolls. Four parallel systems, not one table: parry block, general gate, direct-counter tables, hold dispatch (~50 more counter outcomes than the parry block alone — German Suplex, Powerbombs, DDTs, submissions as reversals).
  - **Finisher is a STATE, not a move (report §4):** tutorial — "In that state, ANY move you trigger will be your finisher — which is especially powerful and cannot be countered." No `moveFinisher` field (moveset is five arrays only). A reversal producing a finisher is coincidence EXCEPT in the adrenaline state. **Mars's Bannon rule stands:** ANY move out of a reversal (Stomp→RKO first). The state-based version is the one Bannon copies: the reversal is a branch point, and the branch can carry the finisher state with it.
  - Parry state (anim 209, `DFOGOCNBECG.cs:68108-68236` — held-GRAPPLE raises parry/counter chance; at parry frame ≥7 a roll picks strike-parry vs a counter from the defender's own moveset, filtered by per-incoming-category tables, agility-gated; parry entered via `JOMGNBHDNBB(this, 209)` at three sites, entry roll at frame 28 of the attacker's move timeline); hold-transition counters on SKILL/size; the 3-button × 5-direction grapple matrix; ATTACK+RUN chord; SWITCH FOCUS; TAUNT as early finisher. Reversal types: strike / lift / delivery / catch. Pairing rule: performer on slot N, partner on N+1, same start frame; Execute/Receive pairs share clip length (`MBLIOKEDHHB.cs`).
- **Parallel lane — NEWEST MDICKIE PULL (spawned 2026-12-04 14:01, DONE 14:17):**
  report `~/workspace/mdickie-newest-pull/REPORT.md` (331 lines). Newest Wrestling
  Empire is **1.8.1** (Android Oct 23, 2026; iOS Nov 14, 2026; Steam still 1.8.0,
  already held). **No public 1.8.1 decompile exists.** The 1.8.1 APK download is in
  flight via a browser task (Uptodown); the 1.8.1-vs-1.8.0 code diff is OWED after it
  lands — **do not treat the changelog inference as a code diff.** Everything
  mechanistic above is v1.8.0 code; 1.8.1 could have touched gate/rewind numbers under
  "improved AI / balancing" — flagged as open verification. WR3D (Steam 665330) +
  WR2D (673910) NOT pulled yet (gaps); MPire 2008 source verified in hand (no reversal
  system — just "Reverse X" named moves). The lane's §8 maps each finding to the
  engine questions; §9 lists 7 corrections to the prior reversal doc — applied in
  this layer (esp. #1/#2 crossfade correction, #3 50/50 pick, #7 struggle direction
  unverified).
- **Move failure / struggle (Mars, 14:12 — WIRED FROM THE LANE'S REPORT §5):** there
  is NO single "move fails" function. Failure is a **frame-counter tug-of-war**:
  momentum pushes the timeline forward (extra frame/update when early, `DFOGOCNBECG.cs:883-886`),
  resistance rolls push it back (1-in-7 rewind, e.g. Vertebreaker 651 L2916-2919),
  a rewind target yanks it back 2 frames/update and breaks the exchange into a drop
  (sync block L79824-79855; drop = 201/301 → nip-ups 306/303, both kip up). Mid-lift
  reversal runs through the same gate (lifts MORE counterable); the −5 class can answer
  a lift with a German Suplex (311/332). **Mutual fall: NO single trigger found — honest
  gap** (needs the 1.8.1 diff or a runtime trace; the rewind-break, both down + both nip
  up, is the leading candidate — do not present it as the confirmed answer).
  **"Struggle direction" as an input mechanic is UNVERIFIED — do not repeat the old
  claim** (code shows roll-gated resistance + facing gates, not a direction-matching
  struggle). Momentum (`PLIFAHLHEJJ`) is the shared currency: harder to counter, pushes
  the timeline forward, and in the adrenaline state makes ANY move the finisher.
- **How it layers:** source first, then our layer — the same as the 2K data. MDickie's
  systems sit on top of the 2K base (directional inputs, carry system, staging) and the
  Lyra framework (GAS abilities → moves). **Do not import MDickie's terminology into
  Bannon; Bannon keeps its own language** (stacking rule).
- **Where it lands:** M5 wiring (with the Lyra adaptation) + M6 proof (reversal
  timings and pairings measured in the compiled build, not asserted from the decompile).

## Requirement 3 (Mars, 2026-12-04 14:00) — THE MIX IS ALL FOUR WAYS TOGETHER

Restatement + sharpening of the Nov 29 four-ways rule, with MDickie's unpredictability
as an explicit pillar. The game must be able to go any way at any moment.
- **WWE 2K — the base:** directional inputs, carry system, staging, the 4,394 converted
  motions, Havok constants, release phases. The shape of every move comes from here.
- **MDickie — the unpredictable level:** the DYNAMIC, the variation, the unexpectedness.
  Held-GRAPPLE parry/counter chance, the parry-frame roll (strike-parry vs a counter from
  the defender's own moveset), hold-transition counters, Final Destinations, hard anim-id
  switches (the floor the UE5 glue must beat). Unpredictability budget from the variation
  design (DESIGN.md §4): three layers — intentional / state-driven / bounded physics
  variance — + stall-as-decision-window.
- **Our innovation on top:** the forklift joystick (lift + arc), the apex + sine-wave
  struggle, the bridge, the MOD button, the four deliveries (throw/toss/slam/drop), the
  35 carry positions, the dynamic pin rule.
- **UVPW (Gackdaw) — variation by branching/context/state, never randomness:** any
  grapple can become a high spot; stalling grapples as decision windows; the Irish whip's
  five overlapping branch points; open-ended strike chains branching on world state; fall
  velocity per height + surface-aware damage + helping-hand correction; reversals
  (5-segment meter, late-window bonus, per-grapple pairing, catch counters); glue/
  transition animations run 2–3× the core move count — AI-generated glue is the answer
  (Mars 12:48).
- **Neckbreaker (Steve Masson) — the North Star:** "the active physics system affects
  every grapple, slam and strike leaving no two impacts the same" + the overexertion lift
  struggle (strength × weight × exhaustion). Physics decides the landing, every time.

### Sourcing note per system (file in hand vs reverse-engineered vs still missing)

| System | Status | Source |
|---|---|---|
| 2K26 base (motions, Havok, staging, phases) | **IN HAND** | Repo: 4,394 converted motions, Havok decode (gravityFactor 1.875, maxLinearSpeed 3.640625, friction 1.75), staging registry 12 surfaces/358 slots, GS6 50984 + OBB7 50296 first |
| MDickie unpredictability (parry/counter, matrix, reversals, Final Destinations) | **IN HAND (code-level) + NEWEST PULL DONE (report in); 1.8.1 DIFF OWED** | `~/workspace/godwithin-we-devilwithin/` — WE v1.8.0 decompile (86 .cs files, 212,784 lines; DFOGOCNBECG.cs 93,059 lines) + Manual.txt; grounded in `bannon-move-variation/revision/d-reversal-systems.md` + `DESIGN.md`. **Newest-pull lane DONE 2026-12-04 14:17 — `~/workspace/mdickie-newest-pull/REPORT.md` (331 lines), wired into Requirement 2 above.** Newest WE is 1.8.1 (Android Oct 23 / iOS Nov 14, 2026; Steam still 1.8.0); no public 1.8.1 decompile exists; APK download in flight via browser task (Uptodown); 1.8.1-vs-1.8.0 code diff OWED after it lands — changelog inference is NOT a code diff. WR3D (665330) + WR2D (673910) NOT pulled yet. |
| UVPW branching variation | **REVERSE-ENGINEERED (published material only)** | `~/workspace/uvpw-reverse-engineering/UVPW_DESIGN.md` (§1–§27, source-tagged) + local transcript corpus (SmackTalks, Jack Crimson diary, Dre41, CRITICAL! Ep 100/114). No build/code ever public — UVPW is cancelled; a private Steam build exists but no files delivered (Mars owns the Gackdaw relationship) |
| Neckbreaker active physics | **STORE-COPY ONLY** | Steam app 3083730, fetched live 2026-11-29, unchanged. No build, no blending/reversal material published at all; engine unconfirmed (best inference Unity, low–medium confidence). A design target with a named mechanism, not a measured system |
| Lyra/UE5 engine (AnimBlueprint, ControlRig, FullBodyIK, MotionWarping, Chaos, GAS) | **IN HAND (repos; re-clone in progress)** | mhvnsnt/UnrealEngine 5.8.2 + mhvnsnt/Lyra 5.3 forks; rebuild lane M0–M3 re-cloning |
| Our innovation (forklift, apex, bridge, MOD, deliveries, carries, pin) | **IN HAND** | Bannon repo: BANNON_v150 engine files + native headers + `~/workspace/bannon-controls/CONTROLS_SPEC.md` + variation `DESIGN.md` |
| Still missing | **MISSING** | UVPW private build (Gackdaw handover only); Neckbreaker build/source (unreleased, no path); 2K26 Tier-4 CAKs (bf51 corrupt, bf90 unextracted, bf100 incomplete — disk-gated); ENG.sdb name table (outer-encrypted, decode targets known); G15 slot map (open) |

**Sourcing rule (standing, Nov 29 decode order + "I don't care about licenses, get it
anyway"):** real decoded/decrypted/extracted files from whatever we can get, and
reverse-engineered stuff for whatever we can't get our hands on. Find it already done
first (GitHub + community + our workspace), pull the already-decoded/extracted work,
and decode/decrypt/reverse-engineer only the genuine gaps ourselves. **Nothing is
claimed that isn't sourced** — the table above is the record; a system marked
reverse-engineered or store-copy-only is never presented as files-in-hand. Flag: Bannon's
`docs/northstars/` deep dives still carry old wrong UVPW claims (Shot Caller is UVPW's,
not ours; a stamina system IS documented) — UVPW_DESIGN.md §2/§25 says they must be
corrected; the correction is owed, not done.

## FIRST FINISHER-REVERSAL PAIRING: THE STOMP → RKO (proof case, Mars 2026-12-04 14:10–14:11)

**The example:** "The Stomp" — Seth Rollins' Curb Stomp (run to the ropes, rebound,
opponent bent over, stomp the back of the head) — reversed into an RKO, like Randy Orton
did to Seth Rollins at WrestleMania 31.

**Found in the 2K26 files (verified by the coordinator against
`animit-move-map.json`, 8,321 rows, + `reversals.json`):**
- The Stomp 1 (motion 33853, file-known), **The Stomp 2 (33003, VERIFIED clip)**,
  The Stomp 3 (33994, file-known), Super Stomp (45034, file-known),
  Springboard Stomp (42242, file-known) — all Rollins signature/finisher slots.
- **RKO 1 (50426, VERIFIED)**, **RKO 2 (50670, VERIFIED)**, **RKO 4 (50478, VERIFIED)**,
  RKO 3 (15591, file-known), RKO 5 (60101, file-known), RKO 6 (60119, file-known),
  Avalanche RKO (56237, file-known).
- **2K26 does NOT pair them.** The Stomp's own paired reversal in the data is
  "Stomp - Reversal" (motion 33994) — a plain reversal, not the RKO. Data quirk
  verified: motion 33994 carries THREE names — "Stomp - Reversal" (system),
  "Stomp - Sync", and "The Stomp 3" (strike_stand) — one motion id, same clip file
  (MotionArea_33901_34000.clips). And `reversals.json` contains no Stomp↔RKO pairing
  (33003 and 50426 occur 0 times in it). **The Stomp→RKO pairing is Bannon's own
  innovation — wire it.**

**The system rule (Mars, 14:11): ANY move can come out of a reversal.** MDickie's
dynamic selection (roll + pick from the defender's own moveset) mixed with WWE's real
paired animations. The reversal is a branch point, not a fixed animation. The
Stomp → RKO is the proof case; the system generalizes to every move. This is the
variation design's reversal extension step 4 (lift, then delivery, then catch) — with
the pairing as a data rule and the finisher-reversal as Bannon's own rule.
**Finisher-as-state (lane report §4):** MDickie has no finisher move slot — the
finisher is the adrenaline state ("In that state, ANY move you trigger will be your
finisher"). A reversal producing a finisher is coincidence EXCEPT in that state.
Bannon's rule stands as Bannon's own, and the state-based version is the one Bannon
copies: the reversal is a branch point, and the branch can carry the finisher state
with it.

**Background (Mars, 14:09 — "how is it coded?"):** how do reversal systems and the
dynamic stuff work in the background — reversals, move blending, what move comes from
which move, all the unpredictable stuff not explained up front? Grounded answers:
MDickie v1.8.0 = parry roll + pick from the defender's own moveset filtered by
per-incoming-category tables, agility-gated, hard anim-id switches (no crossfade).
WWE 2K26 = 575 named reversal moves, enumerated pairings (173 grounded, only 6 with
clips end-to-end), stamina cost per reversal + empty-stamina lockout, no reversal
window/formula in the data. WWE has no real "reverse a finisher into a finisher" —
only the coincidence that a reversal animation happens to be your finisher, which
feels like a finisher but isn't the same thing. Bannon's version is the real branch
point. The newest-game "how is it coded" question (selection tables, blend in/out,
finisher-reversal real or coincidence) is with the MDickie newest-pull lane
(`~/workspace/mdickie-newest-pull/`, lane b342bb13) as its core question.

**Where it lands:** M5 wiring — the Stomp → RKO goes in as the FIRST wired pairing
(attacker: Rollins' Stomp 2, motion 33003, verified clip; defender's branch: RKO 1,
motion 50426, verified clip — the "out of nowhere" cut). M6 proof — video of it
(Rollins goes for the Stomp, Orton reverses, RKO out of nowhere) alongside the German
+ belly-to-belly proofs, in the compiled build, measured against the same gate.

## What carries over from the web engine (measured data, not code)

- **Physics constants (measured from source clips):** German terminal drop g 15.82,
  impact −4.65 m/s; ringtoss/apron g 6.28; German release phase 0.2222. Havok decode:
  gravityFactor 1.875, maxLinearSpeed 3.640625 m/s, friction 1.75, restitution 1.699/1.574.
- **Ring + staging:** ropes ±2.6801, heights 0.4531/0.9031/1.3531, mat ±2.9797,
  floor −1.0668; staging registry 12 surfaces / 358 slots. Zoning rule: a thrown body must
  CONTACT the actual surface of the zone it lands in (floor, apron, barricade, table,
  steps) — the UE5 build gives every zone a collidable mesh (the web engine defined the
  table only as a spot, which is why d7's contact was unverifiable).
- **Our systems (layered on top, per LYRA_ADAPTATION.md):** forklift lift+arc, 35 carry
  positions, directional input (T1–T7 target table), pin rule (Bannon's own — both
  shoulders down, face-up, settled, attacker across, ref line-of-sight), MOD, GAS
  abilities → wrestling moves.
- **Source material:** 4,394 converted motions (Stage 1/1b, in the repo), 1,027 preview
  files, the GS6 + OBB7 reference clips.

## Build order + gates

1. **M0–M2 (redo):** re-clone UE 5.8.2 shallow (release) + toolchain + lean GitDependencies
   (same excludes as PROGRESS.md; re-create `.gitdepsignore`) + GenerateProjectFiles.
   **Defer the Lyra clone to M5** — it costs 3.6 GB of headroom the editor build needs.
2. **M3a:** editor builds (`run-build-editor.sh`, disk-guarded 45 GB floor, relaunch loop).
   **M3b:** editor launches (Xvfb :99 + lavapipe, screenshot).
3. **M4:** Bannon project compiles against the built engine (submodules
   `ThirdParty/{JoltPhysics,GGPO,llama.cpp}` need `git submodule update --init` first).
4. **M5:** Lyra re-clone + wiring + adaptation (LYRA_ADAPTATION.md v0.1 → verified map).
5. **M6:** first playable scene — German GS6 + belly-to-belly OBB7 playing the real clips
   with our physics on top, side by side vs source, gate numbers re-measured
   (joint jump ≤0.05 m/frame, lift snap ≤0.15 m, peak pelvis ≤1.4 m, wrist→waist ≤0.15 m,
   zone contact on the real surface).
6. **M7:** branch + PR, **NO MERGE** — Mars reviews first. (No-sparse-commit law: the PR
   is built from a full clone or the Git Data API.)

**M6b (added 2026-12-04 13:57, Mars):** packaged Development build of the Bannon project
— the fully compiled native deliverable. The web version stays as-is for now (it is what
Mars opens on his phone); the compiled build is the real engine. Gate numbers are
re-measured in the compiled build, never quoted from the web re-record.

## Disk gate (measured)

- Headroom now ~71 GB logical. Lean path: UE shallow 12–15 GB + lean gitdeps 10–15 GB +
  toolchain ~3 GB + editor build 40–60 GB = ~65–93 GB total. **Tight.** The build script
  refuses below 45 GB headroom at start; if headroom at the M3 gate is under 45 GB, STOP
  cleanly and report the exact gap — never force a build into an EDQUOT wall (it breaks
  every other lane). Levers if tight: delete `Engine/Intermediate` after the editor builds;
  delete `Lyra/.git` after cloning (copy-source, not a commit target); DebugInfo off in
  BuildConfiguration.xml.
