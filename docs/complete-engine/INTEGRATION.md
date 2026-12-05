# BANNON COMPLETE ENGINE — INTEGRATION ARCHITECTURE

**Mars's order:** 2026-12-04 14:26 — "how it all mixes into one working engine."
**Status:** single architecture. The earlier follow-ups are the detail; this is the stack.
**Sources:** `COMPLETE_ENGINE_AUDIT.md` (this dir), `~/workspace/bannon-move-variation/DESIGN.md`,
`~/workspace/bannon-move-variation/revision/d-reversal-systems.md` + `reversals.json`,
`~/workspace/mdickie-newest-pull/REPORT.md`, `LYRA_ADAPTATION.md`, `PROGRESS.md`.

## GOVERNING RULE

**The source clip is the shape; everything else steers, blends, or selects.**
Never replace the animation with an invented pose. Never recompute the pose fresh per frame.
One pipeline:

> clip plays → blend driver smooths the joins → forklift/physics steer the arc and landing →
> reversal system picks the counter from the tables → the counter clip plays through the same blend driver.

This rule is the whole fix for the web engine's failures: the web engine invented the move
(frozen pose + phase-keyed arch + springs recomputed fresh every frame = jumps, teleports,
arm swaps). The compiled engine plays real data on a stable skeleton.

## THE LAYER STACK (bottom to top — each layer only steers/blends/selects, never replaces below)

### 1. COMPILED ENGINE — UE5/Lyra, native C++, Chaos physics, real animation system
The floor. C++ compiled to a native executable, not the interpreted web page
(`BANNON_v150.src.html`) the live game runs on now. The web version stays as-is for now
(it is what Mars opens on his phone); the compiled UE5 build is the real engine.
**Never present web-engine numbers as the compiled engine's numbers** — the gate is
re-measured in the compiled build.
Status: rebuild lane running (M0–M3b, child `f362bc0e`); editor build → packaged
Development build (M6b) → branch + PR, NO MERGE, Mars reviews first.

### 2. 2K26 ANIMATIONS AS THE SHAPE
The real clips (4,394 motions) are what the bodies DO. The move looks like the source
because it IS the source. (PR #640 rule 7: 2K26 first, his mechanics on top.)
First clips in: German GS6 (motion 50984), belly-to-belly OBB7 (motion 50296),
The Stomp 2 (33003), RKO 1/2/4 (50426/50670/50478).
Carried-over measured data (not code): German terminal drop g 15.82, impact −4.65 m/s;
ringtoss/apron g 6.28; German release phase 0.2222. Havok: gravityFactor 1.875,
maxLinearSpeed 3.640625 m/s, friction 1.75. Ring geometry + staging registry
(12 surfaces / 358 slots) as the zoning catalogue.

### 3. MDICKIE BLENDING — the driver
Central per-frame CrossFade driver, phase-matched (`FEACEIIIAHK`,
`DFOGOCNBECG.cs:33133`, CrossFade at L33230 — `~/workspace/mdickie-newest-pull/REPORT.md` §2).
**EVERY animation change goes through it** — including into and out of reversals.
This is what makes transitions flow instead of snapping.
- Blend INTO a reversal: parry anim 209, defender forced onto the attacker's anim id + frame,
  attacker pushed to anim+1 (Receive side) at the same frame, turned 180°, driver crossfades both in.
- Blend OUT: at parry frame ≥7 a roll picks a strike or a counter that starts MID-TIMELINE
  (frame 7/13/14…), skipping setup.
UE5 wiring = hard logic switch + computed crossfade in the animation driver
(AnimBlueprint blend nodes, phase-matched) — NOT authored per-transition blends.
CORRECTION (2026-12-04 14:17): the old claim "no CrossFade, hard anim-id switches" is WRONG.
The logic switches hard; the visual blend is real and universal. The old "floor the UE5 glue
must beat" framing is retired — MDickie's driver IS the model.
**Verification status (2026-12-04 14:51, updated ~15:10):** the 1.8.1 file CANNOT confirm or refute the
blend formula — 1.8.1 Android is IL2CPP (no DLL), and all 15 checked 1.8.0 identifiers
return 0 hits in it. What presence-only checks DID establish: the driver still exists in
1.8.1 (the "stuck on same frame" watchdog string survives, 1 hit; "CrossFade" 11;
"Animator" 40). **Dump pass (~15:10) confirmed the counterpart structurally:** the 1.8.1
blend driver is **DCHAGNHCIJN** (0x0180FA68) — the ONLY method in the 1.8.1 wrestler class
(`KFHLBCLAEBF`) that calls `Animator.CrossFade`, with a call list that exactly matches the
1.8.0 driver (CrossFade + Play fallback + set_speed + Debug.Log watchdog + anim setter
+ clip-name lookup), called once per frame from the per-frame update entry. The 1.8.0 formula
(avg per-frame normalized lengths × rate × decaying 1.5→0.5 weight, framerate compensation)
is the working model with an open verification — the SYSTEMS survive in the same shape;
the NUMBERS are still owed (native lane reading them now). **Build does NOT wait.**

### 4. MDICKIE DYNAMIC SELECTION — the unpredictability
Gate roll `GOIDLMAMLJI()` (agility / size / weight / momentum / difficulty / grounded / weapons;
**lifts are MORE counterable**) + incoming-class table (parry classes 49–52 vs direct
counter −1..−5) picking the counter from the **DEFENDER'S OWN moveset**
(`moveFront[1..12]` + fixed overrides). Weighting lives in the gate; picks are uniform rolls.
(REPORT.md §3.) This is the layer that makes the game able to go any way at any moment:
three unpredictability layers (intentional / state-driven / bounded physics variance)
+ stall-as-decision-window (variation DESIGN.md §4).
**Verification (2026-12-04 14:51):** the gate numbers (150−agility, momentum ×2/÷2,
grounded ÷10, weapons ×5) and the class tables are NOT verifiable from the 1.8.1 file —
1.8.1 Android is IL2CPP and all 15 checked 1.8.0 identifiers return 0 hits. The 1.8.0
numbers are the working model with an open verification; nothing contradicts them, nothing
confirms they survived. **Dump pass (~15:10) confirmed the counterparts structurally:**
counter gate **ADNFNNMKIBJ** (0x017FD924, exact `void (Wrestler)` signature, 6,283 ISIL
lines, calls the pairing method + `Random.Range`, called from exactly one place — same
shape as 1.8.0); pairing/perform-move **FHNBHPNFAPH** (0x0176982C, exact signature incl.
`= 0` default, called by 39 distinct methods); anim setter **CHMKEONANPP** (called by 95
methods); unlink **PIDDOJOIMPH**. **Build does NOT wait.**

### 5. WWE REVERSALS AS THE PAIRED ANIMATIONS
The 575 named reversal moves, the 173 grounded pairings (`reversals.json` —
suffix_base_name 150, prefix_base_name 22, numeric_name 1). The reversal ANIMATIONS are
real 2K clips; the SELECTION of which one fires is MDickie's system (layer 4).
First Bannon pairing: **The Stomp → RKO** (2K26 does NOT pair them — the Stomp's own paired
reversal is "Stomp - Reversal", motion 33994, a plain one, not the RKO).
See §CHAIN REVERSALS below for the full "X into Y" inventory + expansion rule.

### 6. HIS FORKLIFT + MECHANICS ON TOP
Forklift joystick (lift + arc), apex + sine-wave struggle, bridge, MOD, four deliveries
(throw / toss / slam / drop), 35 carry positions, dynamic pin, directional grapples, zoning.
These STEER the animation — the animation sets the shape, the forklift sets the feel,
physics decides the landing surface. Per `LYRA_ADAPTATION.md`.
Movement steers the HOLD while carrying; it does NOT control the arc (arc = forklift stick
+ sine-wave struggle + inertia). Open question (Mars decides): the stage-3 APEX STEER block
feeds movement input directly into craneLift/craneTwist at forklift rates — flagged, not decided.

### 7. FAILURE / STRUGGLE — MDickie tug-of-war
No single "move fails" function. Frame-counter tug-of-war: momentum pushes the timeline
forward, resistance rolls push it back, a rewind target breaks the exchange into a drop
(201/301 → both kip up 306/303). Mid-lift reversal through the same gate; the −5 class can
answer a lift with a German Suplex. The struggle lives at the apex (his sine wave) +
the tug-of-war rewind. (REPORT.md §5.)
**Mutual fall has NO single trigger found — honest gap, do not fake one.**
Needs the 1.8.1 diff or a runtime trace; the rewind-break is the leading candidate,
not the confirmed answer. **Update 2026-12-04 14:51:** the 1.8.1 file does NOT answer it
either (no method bodies available to search) — rewind-break stays the leading candidate
only; double-grapple (613 Clinch / 217 Test Of Strength) and Double KO are separate
mechanisms. **Dump pass (~15:10):** the rewind-target field counterpart is named —
**AKKCBDILHNL** (float @0x4B4) — and the sync-block fields align as a block
(CKIJFACIBAA / NGPLNNHHPDI / KPJOIJLNOPG @0x4B8/0x4BC/0x4C0), but the rewind SITES
themselves are only findable by reading native code. **One structural change found:**
new float field **BJBIJFHBJPI @0x49C**, inserted right before the sync block
(274→275 fields, 380→381 methods) — purpose UNKNOWN, flagged not interpreted; it sits in
the sync/rewind neighbourhood and the changelog's "improved AI / balancing" has to live
somewhere, but it could equally be unrelated (e.g. a cosmetic/animation field). Do not
present it as a gate change. The native lane is reading the numbers now from the dump's
anchors.
"Struggle direction" as an input mechanic is UNVERIFIED —
do not repeat the old claim (code shows roll-gated resistance + facing gates, not
direction-matching).

### 8. UVPW BRANCHING + NECKBREAKER PHYSICS
- **UVPW (Gackdaw):** variation by branching / context / state, NEVER randomness — any grapple
  can become a high spot; stalling grapples as decision windows; the Irish whip's five
  overlapping branch points; open-ended strike chains branching on world state; fall velocity
  per height + surface-aware damage + helping-hand correction; reversals (5-segment meter,
  late-window bonus, per-grapple pairing, catch counters); glue/transition animations run
  2–3× the core move count — AI-generated glue is the answer (Mars 12:48).
- **Neckbreaker (Steve Masson, the North Star):** "the active physics system affects every
  grapple, slam and strike leaving no two impacts the same" + the overexertion lift struggle
  (strength × weight × exhaustion). Physics decides the landing, every time.

### 9. FINISHER RULE — his
The reversal is a branch point — **ANY move can come out, including your finisher**
(Stomp→RKO is the proof). PLUS MDickie's finisher-as-state as a layer to wire in:
adrenaline state where ANY move you trigger IS your finisher and cannot be countered
(tutorial `NEGAFEHECNL.cs:6897`; no `moveFinisher` field; `Character.cs:97-105`).
(REPORT.md §4.) A reversal producing a finisher is coincidence in MDickie EXCEPT in the
adrenaline state; in Bannon it is the rule, and the state-based version is the one copied.
**Verification (2026-12-04 14:51):** the finisher-state tutorial text is VERBATIM in 1.8.1
("ANY move you trigger" 1 hit, "cannot be countered" 1, "adrenaline" 4, "finisher" 5) —
the design is still presented the same way to the player. The flag's setter
(`PLIFAHLHEJJ` in 1.8.0) is still untraced in BOTH versions. **Dump pass (~15:10):**
the flag's 1.8.1 counterpart is named — **FBLGKBJIABL** (float @0x41C, ordinal 203, in a
region where the surrounding 16 fields have an IDENTICAL type sequence) — but the dump
shows the field exists, not who writes it; the setter is still untraced. Native lane's
anchors: writers of `FBLGKBJIABL` + the tutorial-text string xrefs. Sudden Death is present in
1.8.1 ("Sudden Death!" + "Most Falls Wins", game code, not ad SDK) — presence only; not
shown to touch grapple/reversal code.

## WIRING ORDER
1. Clips in as shape (GS6 + OBB7 first, then the rest)
2. Blend driver (layer 3)
3. Forklift / carry / apex on top (layer 6)
4. Reversal system — MDickie selection + WWE paired clips + Stomp→RKO first (layers 4+5)
5. Failure / struggle tug-of-war (layer 7)
6. Delivery variance + chain layer (layer 8 + §CHAIN REVERSALS)
7. Dynamic pin
8. Prove on video vs source — German + belly-to-belly + Stomp→RKO, side by side,
   gate numbers re-measured in the compiled build (joint jump ≤0.05 m/frame, lift snap
   ≤0.15 m, peak pelvis ≤1.4 m, wrist→waist ≤0.15 m, zone contact on the real surface).

## CHAIN REVERSALS — INVENTORY + EXPANSION RULE

### The 23 "X into Y" chain reversals in the 2K26 files (verified 2026-12-04 against `animit-move-map.json`, 8,321 rows)
Only **6 of 23 have clips** (file-known); 17 are name-only (motion 65535, unlinked).

| Family | Name | Motion | Clip |
|---|---|---|---|
| Clothesline (5) | Reversal - clothesline into STO | 6540 | file-known |
| | Reversal - clothesline into uranage / rock bottom | 6540 | file-known |
| | Reversal - clothesline into tranquillo taunt | 6540 | file-known |
| | Reversal - Clothesline into Neckbreaker | 65535 | unlinked |
| | Reversal - Clothesline into STO onto Turnbuckle | 65535 | unlinked |
| Superkick (2) | reversal - superkick into ddt | 6529 | file-known |
| | Reversal - Superkick into Electric Chair Drop | 65535 | unlinked |
| Corner Running Attack (4) | Reversal - Corner Running Attack into Facelift | 65535 | unlinked |
| | Reversal - Corner Running Attack into Powerslam | 65535 | unlinked |
| | Reversal - Corner Running Attack into Satellite DDT | 65535 | unlinked |
| | Reversal - Corner Running Attack -> Middle Rope Facebuster | 65535 | unlinked |
| Casket (5) | Casket - Chokeslam into casket - reversal | 65535 | unlinked |
| | Casket - Grab from Ring -> Apron Out - Reversal | 65535 | unlinked |
| | Casket Grab From Ring -> Apron In - Reversal | 65535 | unlinked |
| | Casket Grab From Ring -> Apron Out - Reversal | 65535 | unlinked |
| | Reversal - Punch from Apron -Fall into Open Casket | 65535 | unlinked |
| Singles (7) | Crossbody Reversal into Cradle Carry | 24000 | file-known |
| | Reversal - arm wringer into enzuigiri | 6477 | file-known |
| | Reversal - Corner Splash into Neckbreaker | 65535 | unlinked |
| | Reversal - Forearm from Ring -> Apron Out | 65535 | unlinked |
| | Reversal - Reach from Ring -> Trench | 65535 | unlinked |
| | Reversal - Right Body Punch -> Arm Trapped Suplex | 65535 | unlinked |
| | Reversal - Suplex into Cutter | 65535 | unlinked |

Note: 7 of the 23 spell the chain with `->` instead of `into` (Middle Rope Facebuster,
the four Casket grab/apron entries, Forearm, Reach, Arm Trapped Suplex) — a plain
`into` search finds only 16. All 23 verified present in the map.

**Reconciliation (2026-12-04, reversal-expansion lane re-derived it):** the lane reports
"0 of the 23 chains are grounded" — and that is correct under the grounded definition
(motion-id/clip-backed pairing). The 4 pairing entries I found for 3 chain names
("Reversal - Reach from Ring -> Trench" ×2, both spellings of
"Casket Grab from Ring -> Apron Out - Reversal") all carry `reversal_motion_id: null` —
name-rule matches with no motion and no clip. So: 4 name-rule entries exist, 0 are grounded.
No chain pairing is playable end-to-end. The substance of the claim holds.

## REVERSAL SYSTEM — THE DESIGN TO WIRE (reversal-expansion lane, 2026-12-04 14:40)
Full design: `~/workspace/reversal-expansion/REPORT.md` §4. This section is the wiring spec
the engine build implements; the lane's §4 is the authority.

### Counts (re-derived from the map — reproduce the parent's numbers exactly)
- 8,321 map rows; **6,791 distinct motions**; 6,789 with a clip file known; **4,394 converted
  (99.2%)**; 1,027 previewable; ~663 wrestlers; average moveset **~237 moves**;
  attack universe **5,659 distinct attack motions**.
- **530 reversal-named rows**; 298 with clips (262 file-known + 36 verified); 232 name-only;
  **276 distinct motions carry a reversal label; 6,515 of 6,791 motions have NO reversal label.**
- 173 grounded pairings (150 suffix-base, 22 prefix-base, 1 numeric); **6 playable end-to-end**.
- **0 reversal rows in carry / apron / whip** — no WWE-enumerated precedent for counters
  from those states; those branches are Bannon's own design.

### Expansion math — one clothesline, one defender
| System | One clothesline → | Whole-game space | How it grows |
|---|---|---|---|
| WWE 2K26 | **5** (3 w/ clips) | 23 chains (6 w/ clips); 173 pairings | Author one pair + one clip pair per outcome |
| MDickie WE v1.8.0 | **16–18** (class table + 12 front-moveset slots) | ~70 distinct counters + defender's 51-slot moveset | Add a move to a moveset; it becomes a counter automatically |
| **Bannon (branch point)** | **~163** (~237-move moveset × 68.6% standing share) | **~24.2M class-legal pairs; ~24.9M ceiling** (converted pool) | Add a move or convert a clip; it becomes a counter automatically. No pairing authored. |

MDickie gate: P ≈ 4/(num2+1), num2 = 150 − agility, scaled by size/weight, momentum
(×2 against an attacker who has it, ÷2 for lifts — lifts MORE counterable), difficulty,
grounded (÷10), weapons (×5). Agility 80 → ~5.6% per check; 140 → ~36%; re-runs every
frame, so the per-attack chance compounds. Pick is uniform — weighting lives in the gate.
Class-filtered global total (file-known pool): STANDING 19.78M + GROUNDED 2.42M +
AIRBORNE 1.78M + APRON 0.19M = ~24.2M. Honest reading: the state filter barely narrows
the global space — its job is correctness, not size (no top-rope dive answering a ground
strike). The number that matters is the per-defender ~163.

### The 8 steps at reversal time
1. **Window opens** — 0.36 s base × persona `counterWindow`; delivery window length OPEN
   (DESIGN.md §6 Q5, Mars has NOT ruled). UVPW late-window bonus shape (counter near the
   END pays more); bonus size OPEN (Q6).
2. **Gate roll (MDickie)** — roll 0–3 out of 0..num2, Bannon's stats (strength/stamina/
   exhaustion instead of MDickie's stat[7]); re-runs every frame during the attack.
3. **Class mapping** — incoming → Bannon class: STRIKE / GRAPPLE / LIFT / DELIVERY / DIVE /
   CORNER / GROUND / ROPE / APRON / WHIP (from the move's cat + stage; MDickie's were
   anim-id ranges — same idea, Bannon's data).
4. **Eligible set** — defender's moveset ∩ state-legal ∩ has a clip in the converted bank
   (4,394) ∩ class-legal ∩ not on cooldown/lockout. **The 6,515 unlabeled motions are NOT
   excluded** — the label is not the permission; the moveset + clip + state are.
5. **Pick (MDickie)** — uniform roll over the eligible set; NO weighting in the pick.
   PROPOSAL (not decided, Mars's call): held input biases the pick's class (toward =
   grapple, away = strike, MOD = finisher attempt). Relates to DESIGN.md §6 Q16/Q17.
6. **Blend in (MDickie driver)** — defender onto attacker's anim id + frame; attacker to
   Receive side (anim+1), same frame, turned 180°; CrossFade phase-matches both in
   (computed duration: avg per-frame normalized lengths × rate × decaying 1.5→0.5 weight).
   Counter starts MID-TIMELINE at its delivery frame (MDickie's 7/13/14/16/17/23/31/40/52;
   Bannon's per-move delivery frames from clip data, release phases 0.0987–0.4232).
7. **Resolve (Bannon)** — counter plays through the driver. Finisher state (adrenaline)
   makes the counter the finisher. Lift/carry → forklift + apex + sine-wave struggle at
   the apex; delivery → four deliveries + directional + zoning. Label writes itself
   ("Clothesline into RKO").
8. **Failure paths** — gate fail = eat the move; tug-of-war can still break the exchange
   (rewind → drop → both kip up); stamina cost per reversal + lockout (WWE: empty stamina
   = purple lockout; filled stun meter also blocks). **NO new meter** — UVPW 5-segment
   meter stays a reference, not a Bannon feature.

### Class filter (Bannon's own rule — not sourced; flagged as design)
| Defender state | Incoming cats | Legal counter categories |
|---|---|---|
| STANDING | grapple_front, strike_stand, strike_run, corner, rope, whip, carry | grapple_front, strike_stand, strike_run, corner, rope, whip, carry |
| GROUNDED | ground | ground, strike_stand (get-up strike), grapple_front (get-up grapple) |
| AIRBORNE | dive, springboard | dive, strike_stand (catch), grapple_front (catch) |
| APRON | apron | apron, strike_stand, grapple_front |

Taunts: WWE's own chains include "clothesline into tranquillo taunt" — taunts stay eligible
where a chain names one; otherwise the class filter excludes them (taunt is not a counter
category — Bannon rule, not sourced). Finishers are NOT excluded by the filter: any
finisher/signature in the defender's moveset is eligible when the branch carries the
finisher state; without the state it is just a move and CAN be countered.

### Data structures the engine needs
| Table | Fields | Source / status |
|---|---|---|
| `ReversalClass` | incoming motion/cat/stage → class | Bannon's own table, to be authored by the wiring lane |
| `CounterEligibility` | (class, defender state) → allowed counter cats | § class filter above |
| `Moveset` | per-wrestler moves (~237 avg) with clip handles into the converted bank | 2K26 moveset library (315 slots); per-move clip linkage verified before it can be a counter (DESIGN.md §6 Q14 — name-verified only today) |
| `Pairing` (seed) | attack ↔ reversal, with clip handles | 173 grounded + 23 chains (seed only — always eligible, never the limit) + Bannon's own Stomp→RKO first |
| `GateParams` | agility/skill/strength/stamina weights, size/weight ratio, momentum/difficulty/grounded/weapon multipliers | MDickie shape (`GOIDLMAMLJI`), Bannon's stats; tuned + measured by the wiring lane |
| `BlendDriver` | CrossFade duration formula; phase-matched start; Receive-side pairing (performer N, partner N+1, same frame) | MDickie driver (`FEACEIIIAHK`), adapted to the UE5 animation driver |
| `FinisherState` | adrenaline flag; any move = finisher, cannot be countered while in state; setter = Bannon's momentum system (MDickie did not trace the exact setter) | MDickie tutorial + flag `PLIFAHLHEJJ` |
| `ReversalLabel` | generated at runtime from (incoming name, counter name) | Bannon's own; no authored label list |

### Gaps (from the lane §4.7 — do not decide, flag for Mars)
1. Clips, not labels, are the real gate — per-move clip verification owed (Q14); the
   1,027 previewable are the checked subset.
2. 232/530 reversal rows and 17/23 chains name-only; 0/23 chains grounded; only 6 pairings
   playable end-to-end.
3. No WWE precedent for carry/apron/whip counters.
4. Delivery window (Q5) + late-window bonus (Q6) undecided.
5. Player-bias-by-input proposal undecided (Q16/Q17 related).
6. MDickie carry/pin grounding gap (Q15).
7. 1.8.1 diff — LINE-LEVEL DIFF IMPOSSIBLE (DIFF-REPORT.md 14:51); **DUMP PASS DONE ~15:10
   (DUMP-REPORT.md): every 1.8.0 system has a same-shaped 1.8.1 counterpart** — blend driver
   DCHAGNHCIJN 0x0180FA68, gate ADNFNNMKIBJ 0x017FD924, pairing FHNBHPNFAPH 0x0176982C,
   anim setter CHMKEONANPP, unlink PIDDOJOIMPH, finisher flag FBLGKBJIABL @0x41C, rewind
   target AKKCBDILHNL @0x4B4 (map: `~/workspace/mdickie-181-dump/method_map.csv`, 62,358
   methods). One structural change: new float BJBIJFHBJPI @0x49C (274→275 fields,
   380→381 methods), purpose unknown. **NO 1.8.1 numbers yet** — native lane
   (`~/workspace/mdickie-181-native/`) is reading them now from these anchors; until it
   reports, the 1.8.0 numbers remain the working model. Finisher setter + mutual-fall
   trigger still untraced in both versions. **Build does NOT wait.** (Route 3 — wait for a
   Mono 1.8.1 — is separately being chased by the Steam pull lane; Steam is still 1.8.0
   as of the last check, and that lane's file was NOT obtained — blocked on auth + the
   Oracle VM being 100% full.)
8. UVPW blend figure (~15 frames/section) rests on the variation synthesis; underlying
   research reports NOT on disk (verified by the lane: `UVPW_RESEARCH.md`,
   `NECKBREAKER_RESEARCH.md`, `FILE_HUNT_LOG.md`, and the 2026-11-19 deep-dive report
   are all gone). 5-segment meter mechanics rest on the SmackTalks reveal via the
   Kenny Bomb transcript (in `work/`).
9. Neckbreaker contributes NO reversal or blending mechanism — only the active-physics
   principle + the overexertion quote; strength × weight × exhaustion is the deep-dive's
   INTERPRETATION, not a published formula.

### EXPANSION RULE (Mars's design — wire the expansion, not a longer list)
Do NOT enumerate more fixed "X into Y" labels. The reversal is a branch point — MDickie's way:
incoming attack class → pick the counter from the defender's own moveset
(`moveFront[1..12]` + overrides + direct tables). Every incoming attack can lead to every
fitting move, blended in through the CrossFade driver. **The label writes itself from what
actually happened** (e.g. "Clothesline into RKO" when that is what fired). The 23 above are
the seed set — the fixed pairings WWE bothered to name — and the system generalizes them to
the full space. This is variation-design reversal extension step 4 (lift, delivery, catch),
with the pairing as a data rule and the finisher-reversal as Bannon's own rule.
Consequence: the 17 unlinked chain names need no clip hunt — their "into Y" half is just
the defender's own move, already in the 4,394 motions; only the 6 clip-bearing chain
reversals are real clips to bind (6540, 6529, 6477, 24000 — note 6540 carries three names
on one motion id, same clip file, same pattern as 33994 carrying three names).

## SOURCING NOTE PER SYSTEM (nothing claimed that isn't sourced)
| System | Status | Source |
|---|---|---|
| 2K26 base (4,394 motions, Havok constants, staging, release phases) | IN HAND | Repo + `~/workspace/bannon-full-2k26-pull/`, decode-gap sweep |
| MDickie WE v1.8.0 (blend driver, gate roll, tug-of-war, finisher-as-state) | IN HAND, code-level | `~/workspace/godwithin-we-devilwithin/` (86 .cs / 212,784 lines) + `~/workspace/mdickie-newest-pull/REPORT.md` |
| MDickie WE v1.8.1 diff | **DUMP PASS DONE 2026-12-04 ~15:10 — SYSTEMS CONFIRMED SAME SHAPE, NUMBERS STILL OWED.** Cpp2IL 2022.1.0-pre-release.21 reads metadata v39 on this exact file (verified by execution). Every 1.8.0 system has a same-shaped 1.8.1 counterpart: blend driver **DCHAGNHCIJN** (0x0180FA68, confirmed as the ONLY CrossFade caller in the wrestler class), counter gate **ADNFNNMKIBJ** (0x017FD924), pairing **FHNBHPNFAPH** (0x0176982C), anim setter **CHMKEONANPP**, unlink **PIDDOJOIMPH**, finisher flag **FBLGKBJIABL** (float @0x41C), rewind target **AKKCBDILHNL** (float @0x4B4). Wrestler class **KFHLBCLAEBF** (was DFOGOCNBECG). **One structural change:** new float field **BJBIJFHBJPI @0x49C**, right before the sync block (274→275 fields, 380→381 methods) — purpose UNKNOWN, flagged not interpreted; do not present it as a gate change. **NO 1.8.1 numbers yet** — the dump gives names/signatures, not bodies; the native lane (`~/workspace/mdickie-181-native/`) is reading the numbers now from these anchors. Until it reports, the 1.8.0 numbers remain the working model. **Build order unchanged — this is confirmation the MDickie layer being wired exists in 1.8.1 in the same shape.** Remaining unknowns from the dump: finisher setter (field named, writer untraced); tug-of-war/rewind sites (field named, sites in native code); mutual-fall trigger (still not found); two unidentified methods — FANOPONNLJC (second `void (Wrestler)`, 0x01813884, possibly a second counter path) and DKGFNCAHKIO (largest method in the class, 8,924 ISIL lines, likely the main per-frame update/dispatcher). Method ordinal alignment was tried and REJECTED (47% agreement = chance); matching rests on field shape, signatures, and call graph. | `~/workspace/mdickie-181-dump/DUMP-REPORT.md`; map `~/workspace/mdickie-181-dump/method_map.csv` (62,358 methods, 60,041 with addresses); ISIL disassembly `cpp2il_isil/`; call graph `kfhlbclaebf-callgraph.json` |
| MDickie WR3D / WR2D | NOT PULLED | Steam 665330 / 673910 — follow-on only if the coordinator asks |
| MPire 2008 source | IN HAND | No reversal system in it |
| UVPW | REVERSE-ENGINEERED from published material only | `~/workspace/uvpw-reverse-engineering/UVPW_DESIGN.md` §1–§27 + transcript corpus; no build/code ever public (cancelled); private Steam build exists, no files delivered |
| Neckbreaker | STORE-COPY ONLY | Steam app 3083730, fetched live 2026-11-29; no build, no blending/reversal material published; engine unconfirmed (best inference Unity, low–medium confidence) |
| Lyra / UE5 | IN HAND (repos); re-clone in progress | Rebuild lane M0–M3b |
| Our innovation (forklift, apex, MOD, 35 carries, pin) | IN HAND | `BANNON_v150.src.html` + `LYRA_ADAPTATION.md` |
| Tier-4 CAKs (bf51 corrupt, bf90 unextracted, bf100 incomplete), ENG.sdb name table, G15 slot map | STILL MISSING | Disk-gated; waits on Mars's disk decisions |

## OPEN QUESTIONS — flagged, NOT decided (Mars has not ruled)
- Variation DESIGN.md §6: 24 open questions (incl. _M fill order, MOD as cut selector vs
  cut follows state, delivery-reversal window scaling vs fixed 0.36 s, late-window bonus size,
  APEX STEER ruling, carry-interrupt binding, AI-glue verification bar, TBD CAM records
  f4 67074/67075, f1-vs-f4 / f16/f17 variant-field candidates).
- Mutual-fall trigger: no single trigger found (REPORT.md §5) — honest gap. The 1.8.1 file
  does not answer it either (DIFF-REPORT.md §3(f)); rewind-break stays the leading
  candidate only. The dump pass named the rewind-target field (AKKCBDILHNL @0x4B4) but the
  trigger still needs native code.
- 1.8.1-vs-1.8.0 code diff: line-level diff IMPOSSIBLE from the IL2CPP file (DIFF-REPORT.md).
  **Dump pass DONE ~15:10 — every 1.8.0 system has a same-shaped 1.8.1 counterpart**
  (DUMP-REPORT.md §4); the NUMBERS are still owed — native lane reading them now from the
  dump's anchors. 1.8.0 numbers are the working model with an open verification; do NOT
  treat changelog inference ("improved AI / balancing") as a code diff. **Build does NOT wait.**
- Bannon `docs/northstars/` deep dives still carry old wrong UVPW claims (Shot Caller is
  UVPW's, not ours; a stamina system IS documented) — correction owed, not done.

## PROGRAM STATUS (2026-12-04 ~15:39 CST)
- **REBUILD LANE DONE — M0/M1/M2 VERIFIED, M3a STOPPED CLEANLY AT THE DISK GATE.**
  Lane `f362bc0e` completed 21:38 UTC (15:38 CST). M0: UE 5.8.2 clone HEAD `469b07f9`,
  223,999 files, 3.8 GB (Lyra deliberately NOT cloned — deferred to M5; `.gitdepsignore`
  already in the fresh clone with the exact Nov 20 lean excludes). M1: lean GitDependencies
  exit 0 at 21:11 UTC (first loop killed by a VM reboot ~20:56 UTC at 81%, relaunched,
  resumed incrementally); `.uedependencies` 17,652,525 B byte-identical to Nov 20;
  toolchain v26_clang-20.1.8 (1,513 MB); `run-setup3.sh` exit 0 21:29 UTC, "Setup
  successful", `OneTimeSetupPerformed` present. M2: GenerateProjectFiles exit 0 at 21:35
  UTC, 98.37 s; Makefile **410,789 B, 13,093 lines** (identical to Nov 20);
  `UnrealBuildTool.dll` present. **All verified by the coordinator** (HEAD, Makefile
  size/lines, DLL, logs in `logs/`).
  **Disk gate (verified by the coordinator, `du --apparent-size`): workspace 116,183,601 KB
  (~116.2 GB) vs ~143,000,000 KB quota → headroom ~25.6 GB; gate floor 45 GB →
  shortfall ~18.2 GB.** Editor build needs 40–60 GB; at 25.6 GB it would hit the EDQUOT
  wall ~15–35 GB in and break every other lane's writes — so the lane did NOT launch it
  and did not force the guard. This is a clean stop per the task, not a failure. The tree
  is build-ready; the build fires the moment disk clears. In-lane lever used: deleted the
  1.5 GB toolchain archive (tree extracted; re-downloadable) — headroom 24.1 → 25.6 GB.
  No further in-lane levers exist (Intermediate empty, `.git` only 843 MB, Lyra not cloned).
  Trend is against the gate: workspace grew ~5.5 GB logical in ~20 min during GPF, mostly
  other lanes. **Exact next step that unblocks M3a: free ~19 GB more logical headroom
  (coordinator's disk-clear work — nothing of other lanes' is mine to delete), verify with
  a fresh `du -s --apparent-size ~/workspace`, then launch `setsid nohup
  ./run-build-editor.sh < /dev/null > logs/build-editor-loop.out 2>&1 & disown` from
  `~/workspace/unreal-engine/`** — the script re-checks the 45 GB gate itself, then runs
  `Build.sh UnrealEditor Linux Development -MaxParallelActions=2`. Resume state in `logs/`
  + appended PROGRESS.md entries; `clone-ue.sh` (new) saved in the workdir.
  **Bannon clone advanced under the engine-fix lane during the rebuild (not by the rebuild
  lane — it ran only status/log/ls there):** HEAD 45d6487f → 105ccb680 ("Merge main into
  rope-physics-2k26-ring", 21:13 UTC); engine-fix work committed at d4c355e3d ("Engine fixes
  A1-A6, B1-B6, B8, B9, B12", 21:05 UTC); working tree clean. `unreal/` intact for M4.
  `assets/vendor/GLTFLoader.js` is tracked but not materialized in this sparse checkout
  (1% of files present) — no loss.
- **1.8.1 — DUMP PASS DONE ~15:10, native lane reading the numbers now:** APK verified
  14:47 via apkpure.net (`~/workspace/browser_downloads/sess-606233898/
  browser-download-20261204T204648.467952183Z-0-Wrestling_Empire_1.8.1_APKPure.xapk`,
  370,164,212 bytes, SHA256 e64b834c…; copy `~/workspace/mdickie-181-diff/we-181.xapk`);
  Uptodown dead on both browsers + Mars's own taps, APKMirror 404, APKPure.com blocked.
  Every MDickie system from 1.8.0 has a same-shaped counterpart in 1.8.1 (see sourcing table) — the
  systems survive into 1.8.1 with the same structure; one new float field (BJBIJFHBJPI
  @0x49C) of unknown purpose. NO 1.8.1 numbers yet; 1.8.0 numbers remain the working model.
  Nothing changes the build order. Native lane running (`~/workspace/mdickie-181-native/`).
  Steam pull lane DONE — file NOT obtained (blocked on auth + Oracle VM full); a Mono 1.8.1
  remains the only route to a line-level diff.
- **1.8.1 — NATIVE LANE DONE 16:03 CST (2026-12-04 22:03 UTC), NUMBERS IN HAND:**
  Report `~/workspace/mdickie-181-native/NATIVE-REPORT.md` (796 lines; notes
  `parry-tables.md`, `finisher-suddendeath-newfield.md`, `rewind-mutualfall.md`,
  PROGRESS4–7 + raw disassembly dumps). Per-item verdicts vs the 1.8.0 numbers —
  (a) BLEND DRIVER UNCHANGED, every constant matches 1.8.0 (weight reset 1.5 → floor 0.5,
  decay 1/(rate×2), re-clamp 1.0, framerate factor (1+0.034/dt)/2, layers 0–3, watchdog
  200f excl. anims 50/54/55). CORRECTION: the driver is `DCHAGNHCIJN` (map VA 0x180FA68,
  true entry file 0x180BA68) — the dump lane's original claim was right; the native
  lane's PROGRESS3/4 reassignment to `MOFHNCCJINK` was wrong (its true entry is file
  0x1805130). Numbers unaffected, only the method name. (b) COUNTER GATE — STRUCTURE
  VERIFIED, num2 NOT FOUND, difficulty ×0.9 ABSENT (the 0.9f literal appears 0 times in
  the whole 381-method wrestler class — the scaling is gone from the gate; replacement
  not found). Guards, 10.0f distance, 90.0 facing, rewind 21.0, Plancha 282, Hurricanrana
  280 all match 1.8.0. Also corrected: the momentum ×2 reads the DEFENDER's flag, not
  the attacker's. (c) PARRY/COUNTER TABLES — CHANGED: the incoming-class mapping moved
  out of the gate into `LFBDOGBCBDL` (VA 0x1821F38) and was re-cut (class 10 shrinks to
  1000–1029 only; 1070/1071/1083/1102/1103/1106/1107/1121 → direct −1; 1082/1105 → no
  counter; 1104 → −3; NEW 50/50 parry (10/13) for anims 200, 400–402, 1090, 1091, 1101,
  1129, 1193, 1301, 1312). Parry resolve tables (49/50/51/52) UNCHANGED; 650/361/362
  branches UNCHANGED; direct −2/−3/−4/−1 UNCHANGED; −5 roll 0 no longer fires (311/332/315
  answers unchanged in move and frame); NEW trailing tables after −5 (336/337, 327, 322,
  325/338, 318, 328). Hold dispatch lives in the gate's chains, NOT `KJCPCNJPOMI` (zero
  pairing/anim-setter calls — the dump lane's hold-dispatch claim is wrong). NEW tables
  R1/R2/R3; double-grapple UNCHANGED (613/217, frame 7); gate now holds a separate
  211–652 reversal-window switch. (d) TUG-OF-WAR / REWIND — MOSTLY CONFIRMED, four
  changes: Vertebreaker 1-in-7 identical; rewind targets 21.0 / 28–35 confirmed; sync
  rewind is 2 × static[0x18] (not literal 2.0), facing threshold 91.0 (not 90), break
  frame −5.0, third-participant range [600,650) (not 550–599); momentum-push bound 11.0
  (was frame < 14). Caveat: mode-1 odds scale by runtime static k — 1-in-7/101/301 hold
  only if k==1.0; k not recoverable from the file. (e) FINISHER-STATE SETTER — FOUND:
  flag `FBLGKBJIABL` [0x41C] is a SIGNED PER-FRAME METER, not a boolean — readers compare
  only against 0.0, clamped at 20.0. Set to +5.0 at grapple resolution (`FBOIBHNNGAO`,
  both wrestlers, anim ∉ 510–549) and by `BJAHCNLIELK` (partner); climbs +rate/frame in
  six paths; spent to −5.0 on entering a grapple (`CLMHMJEGOAD`, anims 1313/1314),
  partner −1.0; cleared to 0 by idle-reset (except old anims 10/11/15–19), separation,
  other paths. All 24 STR sites accounted for. Shared static rate value not recoverable.
  (f) MUTUAL FALL — NOT FOUND: no single confirmed trigger; rewind-break is the leading
  and only candidate but NOT confirmed (303 appears nowhere as a pairing/setter target,
  no 201→306 transition; 305/306 pair from the anim-656 block). (g) SUDDEN DEATH — FOUND,
  no grapple/reversal contact: `HDOIEPILGEF.KCOEINFBEOE` (VA 0x149F124), ≥2 wrestlers
  tied at the leading value → Sudden Death path; exactly one caller (`Scene_Game.Update`);
  calls no grapple/reversal method. "Most Falls Wins" is a setup-screen label, not a rule
  check. NEW FIELD `BJBIJFHBJPI` [0x49C] — RESOLVED: a cached Chebyshev separation
  (max(|dx|,|dz|)) written by helper VA 0x1650208, read as a grapple-proximity gate
  (×12.0 / ×15.0 midpoint tests, doubling test); does NOT participate in rewind/sync.
  `FANOPONNLJC` is a second partner-matching method, not a counter path; `ELBANEDONKL`
  is a perform-move variant (and a rewind-target writer), not a gate. Honest gaps: (b)
  num2 base + roll + ×0.9 replacement; (c) CHAIN 2 positive-leaf reachability, R2's 347
  frame + 453/607/652 thresholds, post-chain 319/324 + 341 double-fire, six cold-region
  gate-switch thresholds; (d) k and static[0x18]; (e) shared rate value, VA 0x755000+
  data floats, `ALOHBDABEEO` helper formula; (f) the mutual fall itself; (g) the
  tie-count stat identity. **Wiring consequence: the 1.8.0 numbers are NO LONGER the
  working model where (c)/(e) changed — M5 wires the 1.8.1 tables + the finisher meter
  from this report; the blend driver (a) stays exactly as 1.8.0.** The Steam route is
  still blocked on the one-time login (Mars's call, asked 15:50, unanswered) — the native
  route delivered the numbers without it.
- **ORACLE VM NOW 100% FULL (verified live ~15:05, separate thread — NOT this program's
  scope):** root fs 193G used of 193G, 4.3M free. At Dec 4 02:45 it was 14G free — ~13G was
  consumed in ~12 hours. The deploy-diagnosis lane is on the disk question; the +200 GB
  expansion is still blocked on the stale-password sign-in. This program's build runs on
  the local VM, not the Oracle VM, so the rebuild lane is unaffected — but the deploy of
  anything (including the eventual packaged build) stays blocked until the disk is fixed.
- Merge-to-main lane running separately (Mars's order 14:57: everything into main) — not
  this program's scope; the complete-engine PR is NO MERGE until Mars reviews.
- Audit: `COMPLETE_ENGINE_AUDIT.md` (this dir). This file: the integration architecture.
