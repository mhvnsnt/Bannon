# Reversal Expansion — "Any Move From Any Move"

**Lane:** reversal-expansion, spawned 2026-12-04 14:33, Mars's order (Bannon side chat, 14:33).
**Workdir:** `~/workspace/reversal-expansion/`
**Question:** how many moves does one move go into, how many moves do we actually have, and how do we get ANY move to come from a clothesline — and any move from any move — the way UVPW, Neckbreaker, MDickie (Wrestling Empire), and WWE do it, mixed together?
**Short answer:** WWE's way gives a clothesline 5 outcomes. MDickie's way gives one incoming attack 1–18 outcomes from a class table + the defender's own moveset. Bannon's way — the reversal as a branch point — gives one defender ~163 outcomes from a clothesline, and the whole game ~24 million class-legal ordered pairs. The expansion is not a longer list of labels. It is a rule.

## 0. What this builds from (not redo)

- Chain reversals, all 23, checked by the parent against `animit-move-map.json` — re-derived independently in §1 below; counts match.
- Expansion rule already set (Mars's design): do NOT enumerate more fixed "X into Y" labels. The reversal is a branch point — MDickie's pick-from-your-moveset by incoming class, blended through the CrossFade driver; the label writes itself from what fired. First pairing: The Stomp → RKO.
- MDickie mechanism: `~/workspace/mdickie-newest-pull/REPORT.md` §2 (blend driver `FEACEIIIAHK`, `DFOGOCNBECG.cs:33133`, CrossFade at L33230) and §3 (gate roll `GOIDLMAMLJI`, incoming-class table, parry classes 49–52 vs direct counter −1..−5, picks from defender's `moveFront[1..12]` + fixed overrides + ~30 direct).
- Variation design: `~/workspace/bannon-move-variation/DESIGN.md` (§4.10 wiring order; reversal types strike/lift/delivery/catch; pairing as a data rule; §6 open questions) and `revision/reversals.json` (173 grounded pairings) + `revision/d-reversal-systems.md`.
- UVPW material on disk: `~/workspace/uvpw-reverse-engineering/UVPW_DESIGN.md` (389 lines, source-dated claims; transcripts/tweet JSONs in `work/`).
- Neckbreaker material on disk: `~/workspace/bannon-rope-physics/research/neckbreaker-uvpw.md` (2026-11-27, local docs + public search) and `~/workspace/bannon-apex-mechanic/pulls/neckbreaker/NOTES.md` (store-page text fetched 2026-11-26).
- **Not on disk (verified this lane):** `UVPW_RESEARCH.md`, `NECKBREAKER_RESEARCH.md`, `FILE_HUNT_LOG.md`, and the original deep-dive `~/workspace/research_notes/neckbreaker-ultraviolence-deep-dive-20261119-1609/report.md` — all cited by other docs, all gone. Claims that rest only on them are marked second-hand in §3.
- Move inventory: 4,394 of 4,430 motions converted (99.2%); 1,027 preview files; full map `~/workspace/bannon-full-2k26-pull/mapping/out/animit-move-map.json` (8,321 rows).

## 1. COUNT IT — re-derived from the map (not trusted blindly)

All counts below were recomputed this lane from `animit-move-map.json` (8,321 rows) and `reversals.json`. They reproduce the parent's numbers exactly, with two refinements (case-folded families; the 6,515-motion no-reversal-label gap).

### 1.1 The chain reversals — incoming move → outcomes → clips

| Incoming move | "Into" outcomes | With clips | The outcomes |
|---|---|---|---|
| Clothesline | **5** | 3 | into STO (6540), into uranage / rock bottom (6540), into tranquillo taunt (6540), into Neckbreaker (unlinked), into STO onto Turnbuckle (unlinked) |
| Corner Running Attack | **4** | 0 | into Facelift, into Powerslam, into Satellite DDT, -> Middle Rope Facebuster (all unlinked) |
| Casket Grab From Ring | **2** | 0 | -> Apron In, -> Apron Out (both unlinked) |
| Superkick | **2** | 1 | into ddt (6529), into Electric Chair Drop (unlinked) |
| Casket - Grab from Ring | **1** | 0 | -> Apron Out (unlinked) |
| Casket - Chokeslam | **1** | 0 | into casket - reversal (unlinked) |
| Crossbody (reversal) | **1** | 1 | into Cradle Carry (24000) |
| Arm wringer | **1** | 1 | into enzuigiri (6477) |
| Corner Splash | **1** | 0 | into Neckbreaker (unlinked) |
| Forearm from Ring | **1** | 0 | -> Apron Out (unlinked) |
| Punch from Apron -Fall | **1** | 0 | into Open Casket (unlinked) |
| Reach from Ring | **1** | 0 | -> Trench (unlinked) |
| Right Body Punch | **1** | 0 | -> Arm Trapped Suplex (unlinked) |
| Suplex | **1** | 0 | into Cutter (unlinked) |
| **TOTAL** | **23** | **6** | 17 name-only (motion 65535) |

Notes:
- "Casket 5" in the parent's count = the casket family (Casket - Chokeslam 1 + Casket - Grab from Ring 1 + Casket Grab From Ring 2 + Punch from Apron into Open Casket 1). The table above splits by exact incoming name; case-folded, clothesline is 5 and superkick is 2.
- The most a single incoming move goes into in WWE's data is **5** (clothesline). The second-most is 4 (Corner Running Attack). Eleven incoming moves have exactly 1.
- **Zero** of the 23 chains are grounded pairings in `reversals.json` — the chain pairings are not in the 173.

### 1.2 Totals

| Count | Number | Source |
|---|---|---|
| Map rows | 8,321 | animit-move-map.json |
| Distinct motions (non-65535) | 6,791 | map, motion_id |
| Distinct motions with a clip file known | 6,789 | map, clip_status file-known/verified |
| Motions converted (retargeted, playable) | 4,394 of 4,430 (99.2%) | Stage 1b tally |
| Motions previewable in the creator | 1,027 (891 pairs + 136 solos) | Stage 3/5 |
| Reversal-named rows | 530 | map, name contains "revers" |
| Reversal rows with clips | 298 (262 file-known + 36 verified) | map |
| Reversal rows name-only (motion 65535) | 232 | map |
| Distinct motions carrying a reversal label | 276 | map |
| **Motions with NO reversal label at all** | **6,515** (6,791 − 276) | derived |
| Grounded attack↔reversal pairings | 173 (150 suffix-base, 22 prefix-base, 1 numeric) | reversals.json |
| Pairings playable end-to-end (attack + reversal + clip) | 6 | DESIGN.md §1 / lane D |
| Chain reversals ("X into Y") | 23 (6 with clips) | §1.1 |
| Wrestlers in the moveset library | ~663 (663 distinct char_ids; max 664 filled in one slot) | map signature/sole_user + slot inventory |
| Moveset slots | 315 (slots 0–357, sparse) | slot-inventory-2k26.json |
| Average moveset size per wrestler | **~237 moves** (156,905 slot fills ÷ 663 wrestlers) | slot inventory |
| Reversal rows by category | grapple_front 255, strike_stand 169, corner 32, ground 31, dive 21, grapple_back 6, strike_run 5, system 5, springboard 3, rope 2, taunt 1 | map |
| Reversal rows in carry / apron / whip | **0** | map — no WWE-enumerated precedent for counters from those states |

Attack universe (for §2): 7,113 attack-ish rows (everything except taunt 1,125 + system 83) = **5,659 distinct attack motions**, 6,188 rows with clips.

## 2. THE EXPANSION MATH — how big is the space, per system

### 2.1 WWE 2K26 — enumerated (the list IS the system)

| Question | Answer |
|---|---|
| One clothesline → how many moves? | **5** (3 with clips) |
| One move → how many moves, best case? | **5** (clothesline; next best 4) |
| Whole game, chain pairs | **23** (6 with clips) |
| Whole game, grounded pairings | **173** (6 playable end-to-end) |
| Whole game, reversal moves | 575 named; 530 rows; 298 with clips |

WWE's space is a list. To add one more outcome you must author one more named pair + one more clip pair. That is why there are only 23 chains: the cost is linear in the number of pairs, and 17 of the 23 never even got clips.

### 2.2 MDickie (Wrestling Empire v1.8.0, from the code) — class table + own moveset

One incoming attack maps to ONE incoming class, and the class maps to a table. Outcomes per class (fixed table entries + the defender's `moveFront[roll 1..12]` slots; counts are upper bounds — a moveset slot can repeat a fixed entry):

| Incoming class | Path | Outcomes from this class |
|---|---|---|
| 49 (anims 1000–1029, 1070–1071, 1083, 1102–1103, 1105–1107, 1121) | Parry 209 | 5 fixed (Irish Whip, Arm Bar, Hammerlock, Trade Blows/Targeted Punch, Vertebreaker) + 12 moveset = **17** |
| 50 (anims 1030–1049) | Parry 209 | 4 fixed (Hip Toss, Arm Drag, Trade Blows, Taste Of Danger) + 12 = **16** |
| 51 (anims 1050–1059, 1114–1115, 1131) | Parry 209 | 6 fixed (Dragon Screw + 5-way: Samoan Drop / Death Valley Driver / Shoulder Boulder / Tornado Drop / Shoulder Knee Strike) + 12 = **18** |
| 52 (anims 1060–1069, 1113, 1120) | Parry 209 | **1** (roles flip: the ATTACKER does the Enziguri back) |
| −1 (anim 1082) | Direct | 6 (Ankle Lock, STF, Surfboard/Sideboard/Romero, Rolling Knee Bar) |
| −2 (anim 1089) | Direct | 8 (450, Drag Up, Slingshot, Swing, Spinning Toe Hold / Side Leglock / Figure 4, Powerbomb) |
| −3 (999, 1104, 1111–1112, 1116–1118, 1123) | Direct | 11 (Powerbomb / Sitting Powerbomb, Side Slam / Side Backbreaker, Spear, Crucifix Powerbomb, Torture Rack / Reverse Shoulder Breaker / Reverse Shoulder Slam / Over Shoulder Neckbreaker) |
| −4 (1108, 1109, 1119) | Direct | 2 (DDT, Jumping Facebuster) |
| −5 (anim 1125) | Direct | 6 (German / Release German, Back Suplex, Rear Choke, Sitting Roll Up, Russian Legsweep) |
| Hold dispatch (roll ±) | Hold | ~20 (holder acts: Tornado/Jumping DDT, Hurricanrana, break-outs; held reverses: Piledriver, Powerbombs, Northern Lights, Suplex/Brainbuster/Jackhammer/Front Suplex, DDT, Gutwrench, Jumping Facebuster, 605–607, Alabama Slam/Drop/Dead Head) |
| Double grapple (both anim 200) | Clash | 2 (Clinch, Test Of Strength) |

| Question | Answer |
|---|---|
| One incoming attack → how many moves? | **1–18, typically 6–17** (its class table; a clothesline-equivalent strike class gives ~16–18) |
| Whole game, distinct counter moves | **~70** (~20 parry + ~30 direct + ~20 hold), plus the defender's own moveset |
| Defender's moveset | 51 slots: moveFront[17], moveBack[9], moveGround[7], moveAttack[9], moveCrush[9]; parry draws on 12 front slots |
| Gate (does it fire at all?) | P ≈ 4/(num2+1); num2 = 150 − defender agility, scaled by size/weight ratio, momentum (×2 against an attacker who has it, ÷2 for lifts — lifts MORE counterable), difficulty, grounded (÷10), weapons (×5). Agility 80 → ~5.6% per check; agility 140 → ~36%; the check re-runs every frame during the attack, so the per-attack chance compounds. |
| Pick weighting | **None in the pick** — uniform rolls everywhere. The weighting lives in the GATE, not the pick. Skill (stat[4]) gates bonus moves behind threshold rolls (>50 / >70). |

MDickie's space is a table, not a list: one incoming class fans out to its table, and the table includes the defender's own moves — so the SAME incoming attack produces different counters for different defenders. That is the unpredictability, and it is also the expansion: add a move to a wrestler's moveset and it automatically becomes a possible counter, no new pairing authored.

### 2.3 Bannon — the branch point (any move from any move)

The rule: at reversal time, the eligible set = the defender's moveset ∩ state-legal ∩ has a clip ∩ class-legal. The pick is a uniform roll over that set (MDickie's pick rule); the weighting is in the gate (MDickie's gate rule). No pairing is authored per outcome. The label writes itself from what fired ("Clothesline into RKO").

**Theoretical ceilings (ordered pairs, incoming attack × counter):**

| Pool | Incoming attacks | Counter pool | Ordered pairs |
|---|---|---|---|
| Converted (playable) | 5,659 motions | 4,394 motions | **24,865,646** (~24.9M) |
| File-known | 5,659 motions | 6,789 motions | **38,418,951** (~38.4M) |

**Class-filtered global total (file-known pool, computed — defender-state legality only):**

| Defender state (incoming cats) | Incoming motions | Counter pool (motions w/ clips) | Ordered pairs |
|---|---|---|---|
| STANDING (grapple_front, strike_stand, strike_run, corner, rope, whip, carry) | 4,448 | 4,447 | 19,780,256 |
| GROUNDED (ground) | 601 | 4,024 | 2,418,424 |
| AIRBORNE (dive, springboard) | 460 | 3,880 | 1,784,800 |
| APRON (apron) | 54 | 3,518 | 189,972 |
| **TOTAL, class-filtered** | **5,659** | — | **24,173,452** (~24.2M) |

Counter pools by state (Bannon's rule, §4.3 — standing counters = grapple_front + strike_stand + strike_run + corner + rope + whip + carry; grounded = ground + strike_stand + grapple_front; airborne = dive + strike_stand + grapple_front; apron = apron + strike_stand + grapple_front).

**Honest reading of the filter:** the state filter barely narrows the global space (24.2M vs 38.4M unfiltered) because grapple_front + strike_stand dominate every pool. Its job is correctness, not size — it stops impossible counters (no top-rope dive as an answer to a ground strike; no ground move as an answer to a standing clothesline). The number that matters for the game is the per-defender one, below.

**Per-defender, one clothesline (the question Mars asked):**

| System | Outcomes from one clothesline (one defender) |
|---|---|
| WWE 2K26 | **5** (3 with clips) |
| MDickie (strike class, parry) | **16–18** (class table + 12 front-moveset slots) |
| **Bannon (branch point)** | **~163** (estimate: ~237-move moveset × 68.6% standing-state share; exact set computed live per wrestler from their moveset table — see method note) |

Method note for the 163: the average 2K26 moveset is ~237 moves (§1.2). Standing-state rows are 68.6% of the bank (5,711 of 8,321 rows: grapple_front + strike_stand + strike_run + corner + rope + whip + carry). 237 × 0.686 ≈ 163. This is an estimate — a wrestler's moveset is curated, not a random sample of the bank, and the exact eligible count per wrestler is computed by the engine at reversal time from that wrestler's moveset table. The point of the number is the order of magnitude: ~30× WWE's 5, ~10× MDickie's ~17, from the same clothesline.

**The comparison, one table:**

| System | One clothesline → | One move (best) → | Whole-game space | How it grows |
|---|---|---|---|---|
| WWE 2K26 | 5 (3 w/ clips) | 5 | 23 chains (6 w/ clips); 173 pairings | Author one pair + one clip pair per outcome |
| MDickie WE v1.8.0 | 16–18 | 18 | ~70 distinct counters + defender's 51-slot moveset | Add a move to a moveset; it becomes a counter automatically |
| UVPW (planned) | — (no numbers published) | — | Every grapple has its own reversal (mocap); 5-segment meter gates use | Author one reversal per grapple (mocap) |
| Neckbreaker (published) | — (no reversal system published) | — | — | — |
| **Bannon (branch point)** | **~163 per defender** | **~163 per defender per incoming** | **~24.2M class-legal pairs; ~24.9M theoretical ceiling (converted pool)** | Add a move to a moveset or convert a clip; it becomes a counter automatically. No pairing authored. |

## 3. HOW EACH GAME DOES IT (the four ways, from their own material)

### 3.1 MDickie — Wrestling Empire v1.8.0 (code in hand; the richest source)

- **Gate, then table.** `GOIDLMAMLJI()` (`DFOGOCNBECG.cs:44828-45130`) decides IF a counter fires (roll 0–3 out of 0..num2; §2.2). The incoming anim maps to a class (10/13/5/7 → parry 209, classes 49–52; −1..−5 → direct counter, no parry pose). The class selects the table; a uniform roll picks from the table — from the defender's own `moveFront[1..12]` plus fixed overrides (Irish Whip, Arm Bar, Hip Toss, Arm Drag, Dragon Screw, Vertebreaker, Taste Of Danger, Enziguri — with the class-52 twist that the *attacker* does the Enziguri back). The direct tables add ~30 more (Powerbombs, DDTs, German Suplex, STF, Spear). A third system, the hold dispatch (~L61325), rolls holder-acts vs held-reverses. All picks are uniform — the "weighting" lives in the gate, not the pick.
- **Blend in/out.** The logic switches anim ids hard; the VISUAL blend is a central per-frame driver, `FEACEIIIAHK()` (`DFOGOCNBECG.cs:33133`, CrossFade at L33230) — phase-matched (new clip starts at current frame / clip length), computed duration (average of the two clips' per-frame normalized lengths × rate × a decaying 1.5→0.5 weight, plus framerate compensation). Blend into a reversal: the defender is forced onto the attacker's anim id + frame, the attacker is pushed to anim+1 (the Receive side) at the same frame, turned 180°, and the driver crossfades both in. Blend out: at parry frame ≥ 7 a roll picks strike or a counter move, which starts **mid-timeline** (frame 7/13/14…), skipping its setup. Paired bodies are locked by the sync block (L79824): performer on slot N, partner on N+1, same start frame.
- **Finisher is a STATE, not a move.** Tutorial (`NEGAFEHECNL.cs:6897`): *"In that state, ANY move you trigger will be your finisher — which is especially powerful and cannot be countered."* No `moveFinisher` field (`Character.cs:97-105` — only `moveFront/Back/Ground/Attack/Crush`). The counter tables contain no finisher-class move, so a reversal producing a finisher is coincidence — EXCEPT in the adrenaline state, when the counter move IS their finisher by definition.
- **Failure is a tug-of-war, not a function.** No single "move fails" function — momentum pushes the timeline forward (+1 frame/update when early), resistance rolls push it back (e.g. Vertebreaker: 1-in-7 roll rewinds 1 frame), and a rewind target makes the sync block rewind 2 frames/update until the exchange breaks into a drop (201/301 → both kip up 306/303). Mid-lift reversal runs through the same gate (lifts MORE counterable); the −5 class can answer a lift with a German Suplex. **Mutual fall: no single trigger found** (honest gap). **"Struggle direction" as an input mechanic is UNVERIFIED** — the code shows roll-gated resistance + facing gates, not direction-matching.
- **What MDickie does NOT have:** a per-move authored reversal list (the tables ARE the list); a reversal meter or per-reversal cost; a finisher move slot. The 2008 MPire source (in hand) has NO reversal system at all — "Reverse X" named moves only. The reversal machinery is a Wrestling Empire-era invention.
- **Caveat:** all of the above is v1.8.0 code. Newest is 1.8.1 (Android Oct 23, 2026; iOS Nov 14, 2026; Steam still 1.8.0); no public 1.8.1 decompile exists; the 1.8.1 APK download is blocked on Uptodown's Cloudflare Turnstile (browser task, 2026-12-04). The changelog lists "improved AI / balancing" with no detail — the gate/rewind numbers could have moved. Re-verify against the 1.8.1 diff when it lands.

### 3.2 WWE 2K26 — enumerated (files in hand)

- **The list is the system.** 575 named reversal moves; 530 reversal-named rows in the map; 298 with clips; 232 name-only. Pairing is by NAME (150 suffix-base, 22 prefix-base, 1 numeric) — there is no pairing table, no reversal window, no formula, no cost in any decoded file. The 23 chains (§1.1) are the only "X into Y" reversals, and 17 of them have no clip.
- **Reversal labels:** suffix "X - Reversal" 274; prefix "Reversal - X" 120; no-dash "X Reversal" 33; numbered 17 (Enzuigiri 1/2/3, Mule Kick 1/2 — the only way multiples are labeled); side-split ATK/DEF 2; chain "X into Y" 23; ~35 are "Reverse X" moves (Reverse DDT), not reversal labels. Only 17 moves in the whole game have more than one reversal label. One motion can wear several names (33994 = The Stomp 3 + Stomp - Reversal + Stomp - Sync).
- **Shipped game (public guides, not files):** five defensive options (standard reversal, breakers, block/guard, dodge, mid-move Major reversals) + stamina revamp — every successful reversal drains stamina; empty stamina = purple lockout, no reversals until it ticks away; filled stun meter also blocks reversals.
- **What 2K26 does NOT have:** a real "reverse a finisher into a finisher" — only the coincidence that a reversal animation happens to be your finisher. The Stomp's own reversal is "Stomp - Reversal" (33994), a plain one, not the RKO. The Stomp→RKO pairing is Bannon's own.

### 3.3 UVPW — Ultra Violence Pro Wrestling (published material, dated; cancelled May 8, 2026)

Source: `UVPW_DESIGN.md` (coordinator synthesis from interviews, dev diaries, gameplay videos, tweets, podcasts; transcripts in `work/`). No public build ever released. **Confidence note:** the underlying research reports (`UVPW_RESEARCH.md` etc.) are NOT on disk — non-transcript claims below rest on that synthesis, and the doc says so where the evidence is thin.

- **Reversal meter — exact mechanics (SmackTalks Sep 2021 reveal, via Kenny Bomb transcript):** five segments; each successful reversal uses one slot; slots refill over time, and performing moves speeds up the refill; counters depend on the grapple type (contextual counters — e.g. Irish whip counter); corner grapples show a brief counter-button window; countering near the END of the window earns more XP (Gears-of-War active-reload style timing bonus).
- **Counter windows:** "unless it's gonna be a finisher there's always gonna be a way that you might be able to counter and slip out and do particular light reversals" (Jan 2020).
- **Stalling grapples:** "Moves know what their context is, so in a heavy grapple slot, you can stall and hold the move for more options." Shown: military press from the ring to the outside through a table (May 2021). **Stall as a decision window** — the stall IS the branch point.
- **Catch counters:** "Here's a development on what I bashed out on stream, catch counters... There's a lot of pretty big systems in this clip all working together." Shown: a catching powerbomb straight through a table (May 2021).
- **Irish whip as the branch system:** "Irish whip is pretty much a stress test for game code." **Five branch points that can overlap: counter, reverse, pull-back strike, grapple, overcharge.** Redirect/aim from controller input; windows to change the victim's payload (over the top rope, into cages, over edges). "If you can handle the whip, then likely most other features and moves are achievable." (Jul 2024 thread.)
- **Any grapple can become a high spot:** "Thinking about the fact that pretty much any grapple has the ability to become a nasty high spot." Not limited to designated super moves.
- **Every grapple has its own reversal (mocap):** "We were even able to capture all the reversals for those as well. So literally like every grapple, I've also got the reversal animations." (Jan 2020, mocap shoot end of 2019, Clint Margera + Ashley Dunn.)
- **Blending / glue:** target ~200–250 "main core moves", plus "double triple that" in glue/transition/filler animations (Apr 2021) — the glue burden that Gackdaw said killed UVPW (2–3× the core count by hand). Blend weight = relative speed/distance, ~15 frames/section (Jack Crimson dev diary — **per the variation design's northstar synthesis; the underlying report is not on disk, so treat the number as synthesis, not as a verified quote**). Mars's 2026-11-29 ruling supersedes the glue burden as a blocker: AI generates the glue, verified by FK/contact measurements + blend gate + eye-check.
- **What UVPW does NOT have (stated plainly):** no move variants, no randomisation, no published blend durations/curves, no reversal window lengths or input mapping, no ragdoll model published. Variation is by branching/context/state, never randomness.

### 3.4 Neckbreaker — Neckbreaker: Visceral Pro Wrestling (published material ONLY; unreleased)

- **Status:** UNRELEASED. Steam page app 3083730, release TBA. No build, demo, source, or depot ever public. Store assets last modified Jul 2, 2024. The only path to anything real is Steve Masson handing it over; Mars owns that relationship.
- **Everything published is two store sentences:** "The active physics system affects every grapple, slam and strike leaving no two impacts the same." / "Physics-Powered Gameplay — Experience every slam and takedown with a realistic feel thanks to the active-ragdoll physics engine." (Store copy verified by live fetch 2026-11-29.)
- **Overexertion on lifts (store page):** "Power through with extra strength, or feel the overexertion as you struggle to lift your opponent." The Bannon deep-dive READS this as a physical struggle scaled by lifter strength × opponent weight × exhaustion, where a failing lift still costs stamina — **that scaling is an interpretation, not a published formula; the store page gives no numbers.** Bannon already has this shape built (`BANNON_LIFT_CHECK`, parity-checked) and the impact-driven ragdoll blend wired (W5; curve damage 0→motor 1.00, 6→0.35, 30→0.05).
- **No blending system and no reversal system are published at all.** Neckbreaker's contribution to the mix is one principle (active physics on every grapple/slam/strike + the overexertion lift struggle) and the proof that a shipped-intent game aims at the same feeling Bannon's sine struggle already implements. Do not present Neckbreaker as having a reversal or blending system — it does not, in anything published.

## 4. THE DESIGN — how Bannon mixes them so any move comes from any move

### 4.1 The branch-point rule (Mars's system rule)

**A reversal is not a move. It is a door.** When it opens, the counter is picked from the defender's own moveset by incoming class, blended in through the CrossFade driver, and the label writes itself from what fired. No pairing is authored per outcome. The 23 WWE chains and the 173 grounded pairings are the SEED set — the fixed pairings that always stay eligible — and the system generalizes them to the full space. First Bannon pairing to wire + prove on video: **The Stomp → RKO** (Orton on Rollins, WrestleMania 31).

### 4.2 What the engine checks at reversal time (step by step)

1. **Window opens.** The existing timed window (Bannon: 0.36 s base × persona `counterWindow`; strike reversals exist today). Delivery reversals use a longer window — **OPEN (DESIGN.md §6 Q5):** window scales with the act window (0.45–2.2 s) or stays fixed — Mars's call. UVPW contributes the late-window bonus shape (Gears-style: countering near the END pays more); the bonus size is **OPEN (Q6)**.
2. **Gate roll (MDickie).** Does the counter fire at all? Roll 0–3 out of 0..num2, where num2 = 150 − defender agility, scaled by size/weight ratio (Bannon's stats), momentum (attacker with momentum: harder to counter; lifts: MORE counterable — halve the range), difficulty, grounded (defender grounded counters MORE), weapon, paired state. The check re-runs every frame during the attack, so a long move gives the defender many chances. **Bannon adaptation:** the gate reads Bannon's strength/stamina/exhaustion (the overexertion model) instead of MDickie's stat[7] array — same shape, Bannon's numbers.
3. **Class mapping.** Incoming move → class. Bannon's classes (from the move's cat + stage): STRIKE (standing/running), GRAPPLE (front/back), LIFT/CARRY, DELIVERY (the delivery phase of a grapple), DIVE (dive/springboard), CORNER, GROUND, ROPE, APRON, WHIP. (MDickie's classes were anim-id ranges; Bannon's are cat + stage — same idea, Bannon's data.)
4. **Eligible set.** Defender's moveset ∩ state-legal (defender's current state, §4.3) ∩ has a clip in the converted bank (4,394) ∩ class-legal (§4.3) ∩ not on cooldown/lockout. **The 6,515 motions with no reversal label are NOT excluded** — Bannon's rule does not need a reversal label on the counter move. The label is not the permission; the moveset + clip + state are.
5. **Pick (MDickie).** Uniform roll over the eligible set. NO weighting in the pick — the weighting lives in the gate. **PROPOSAL (not decided — Bannon's own rule, Mars's call):** the defender's held input during the window biases the CLASS of the pick (hold toward = grapple counter, hold away = strike counter, MOD held = finisher attempt). Base behavior without input is the pure roll. This keeps player agency without turning the reversal into a menu. (Relates to DESIGN.md §6 Q16 direction→slot join and Q17 limb-target-as-MOD-job — do not decide those here.)
6. **Blend in (MDickie driver).** On fire: defender forced onto the attacker's anim id + frame; attacker pushed to the Receive side (anim+1) at the same frame, turned 180°; the CrossFade driver phase-matches both bodies in (computed duration: average of the two clips' per-frame normalized lengths × rate × decaying 1.5→0.5 weight). The counter clip starts **mid-timeline** at its delivery frame (skip the setup) — MDickie's start frames were 7/13/14/16/17/23/31/40/52; Bannon's per-move delivery frames come from the clip data (release phases 0.0987–0.4232 measured).
7. **Resolve (Bannon).** The counter plays through the driver. If the branch carries the finisher state (adrenaline — §4.4), the move IS the finisher (damage/effect elevated, cannot be countered). If the counter is a lift/carry, the forklift + apex + sine-wave struggle take over at the apex; if it is a delivery, the four deliveries (throw/toss/slam/drop) + directional + zoning apply. The label writes itself: "Clothesline into RKO".
8. **Failure paths (MDickie + WWE).** Gate fails → defender eats the move. The tug-of-war can still break the exchange (rewind → drop → both kip up). Every successful reversal costs stamina (WWE); empty stamina = lockout, no reversals until it ticks away; filled stun meter also blocks reversals. **No new meter:** the UVPW 5-segment meter stays a reference, not a Bannon feature (DESIGN.md principle: no new meter, no new currency, no imported terminology — cost uses the existing stamina/exhaustion system).

### 4.3 The class filter (Bannon's own rule — not sourced; flagged as design)

Defender-state legality — which counter categories are legal from each defender state (computed pools in §2.3):

| Defender state | Incoming cats | Legal counter categories |
|---|---|---|
| STANDING | grapple_front, strike_stand, strike_run, corner, rope, whip, carry | grapple_front, strike_stand, strike_run, corner, rope, whip, carry |
| GROUNDED | ground | ground, strike_stand (get-up strike), grapple_front (get-up grapple) |
| AIRBORNE | dive, springboard | dive, strike_stand (catch), grapple_front (catch) |
| APRON | apron | apron, strike_stand, grapple_front |

Notes:
- The filter excludes by STATE, not by move identity. A dive cannot answer a ground strike; a ground move cannot answer a standing clothesline. Everything else in the defender's moveset is eligible.
- The filter does NOT exclude finishers: any finisher/signature in the defender's moveset is eligible when the branch carries the finisher state (§4.4). Without the state, a finisher is eligible like any other move in the set (it is just a move — there is no finisher move slot in Bannon either).
- The filter does NOT exclude taunts: WWE's own chains include "Reversal - clothesline into tranquillo taunt" — a taunt as a counter outcome. Taunts stay eligible where a chain names one; otherwise the engine's class filter excludes them (taunt is not a counter category — flagged as a Bannon rule, not a sourced one).
- Carry/apron/whip have NO WWE-enumerated reversal precedent (0 reversal rows in those cats, §1.2). Counters FROM those states are Bannon's own design, built on the MDickie class-table shape, not on a 2K26 pairing.

### 4.4 The finisher rule (his) + the finisher state (MDickie's)

- **His rule:** ANY move can come out of a reversal, including your finisher. The Stomp → RKO is the first pairing. This is Bannon's own rule — WWE does not have it (only the coincidence), and MDickie does not have it as a move slot.
- **MDickie's state (layered in):** in the adrenaline state, ANY move you trigger IS your finisher — "especially powerful and cannot be countered." Bannon wires the state alongside the rule: when the defender reverses while in the adrenaline state, the counter move IS their finisher by definition, whatever the roll picked. When not in the state, the roll can still pick a finisher move from the moveset — it is just a move then, and it CAN be countered (manual: "less likely to counter finishers but not impossible").
- **Mimicry (MDickie, separate input, not a reversal outcome):** ATTACK + RUN performs the OPPONENT's finisher. Not part of the reversal branch; noted so it is not confused with it.

### 4.5 Data structures the engine needs

| Table | Fields | Source / status |
|---|---|---|
| `ReversalClass` | incoming motion/cat/stage → class (STRIKE/GRAPPLE/LIFT/DELIVERY/DIVE/CORNER/GROUND/ROPE/APRON/WHIP) | Bannon's own table, built from the map cats + the MDickie class shape. To be authored by the wiring lane. |
| `CounterEligibility` | (class, defender state) → allowed counter cats | §4.3. Bannon's own rule. |
| `Moveset` | per-wrestler moves (avg ~237) with clip handles into the converted bank (4,394) | 2K26 moveset library (slot inventory: 315 slots); clip linkage verified per move before it can be a counter (DESIGN.md §6 Q14 — name-verified only today). |
| `Pairing` (seed) | attack ↔ reversal, with clip handles | The 173 grounded pairings + the 23 chains. Seed set only — always eligible, never the limit. Plus Bannon's own: Stomp→RKO first. |
| `GateParams` | agility/skill/strength/stamina weights, size/weight ratio, momentum/difficulty/grounded/weapon multipliers | MDickie shape (`GOIDLMAMLJI`), Bannon's stats. Numbers to be tuned by the wiring lane + measured. |
| `BlendDriver` | CrossFade duration formula (avg per-frame normalized lengths × rate × decaying 1.5→0.5 weight, framerate compensation); phase-matched start (current frame / clip length); Receive-side pairing (performer N, partner N+1, same frame) | MDickie driver (`FEACEIIIAHK`), adapted to the UE5 animation driver. |
| `FinisherState` | adrenaline flag; rules (any move = finisher; cannot be countered while in state); setter (momentum accumulation — MDickie did not trace the exact setter; Bannon's momentum system is the setter) | MDickie tutorial + flag `PLIFAHLHEJJ`; Bannon's momentum. |
| `ReversalLabel` | generated at runtime from (incoming name, counter name) — "Clothesline into RKO" | Bannon's own. No authored label list. |

### 4.6 The UVPW + Neckbreaker layers in the mix

- **UVPW:** the stall IS a branch point (stall a heavy grapple, hold for more options — the stall-as-decision-window, DESIGN.md §4.10 step 6); the whip's five overlapping branch points (counter, reverse, pull-back strike, grapple, overcharge) are the model for multi-outcome branches; catch counters (catching powerbomb) are the catch reversal type; any grapple can become a high spot (context-driven high spots); the 5-segment meter stays a REFERENCE (not wired — no new meter); the glue burden is answered by AI-generated glue, verified by FK/contact + blend gate + eye-check.
- **Neckbreaker:** one principle — active physics on every grapple/slam/strike ("no two impacts the same") + the overexertion lift struggle (strength × weight × exhaustion, failing lift still costs stamina). It is the feeling the forklift struggle + tug-of-war already implement; it adds no reversal or blending mechanism.
- **MDickie:** the gate, the class tables, the blend driver, the finisher state, the tug-of-war failure model.
- **WWE 2K26:** the clips (the shape), the seed pairings, the chain labels as the naming model, the stamina cost + lockout.

### 4.7 Gaps — stated honestly

1. **Clips, not labels, are the real gate.** 6,515 motions have no reversal label — irrelevant under the branch rule. What matters: the counter pool is the converted bank (4,394), and per-move clip linkage is name-verified only for the `_M` fills (DESIGN.md §6 Q14). Every counter candidate needs its clip verified before it can fire.
2. **232 of 530 reversal rows are name-only** (no clip); 17 of 23 chains are name-only; 0 of 23 chains are grounded pairings. The seed set is thin on clips — the 6 playable end-to-end pairings are the only fully proven ones.
3. **No WWE precedent for counters from carry/apron/whip states** (0 reversal rows). Those branches are Bannon's own design.
4. **Delivery-reversal window length** (DESIGN.md §6 Q5) and **late-window bonus size** (Q6) are undecided — Mars's call.
5. **Player bias by held input** (§4.2 step 5) is a PROPOSAL, not a decided rule. Related open questions Q16 (direction→slot join) and Q17 (limb-target as MOD job).
6. **MDickie carry/pin grounding gap** (DESIGN.md §6 Q15): MDickie is grounded for reversals, not for carry/pin.
7. **1.8.1 diff owed:** the APK download is blocked on Uptodown's Cloudflare Turnstile (browser task 2026-12-04); the gate/rewind numbers could have moved under "improved AI / balancing." Re-verify §3.1 numbers against the 1.8.1 decompile when it lands. The mutual-fall trigger is still an honest gap (needs the 1.8.1 diff or a runtime trace).
8. **UVPW blend number** (~15 frames/section) rests on the variation synthesis; the underlying research reports are not on disk. The 5-segment meter mechanics rest on the SmackTalks reveal via the Kenny Bomb transcript (in `work/`).
9. **Neckbreaker contributes no reversal or blending mechanism** — only the active-physics principle and the overexertion quote. Do not present it as having either system.

## 5. What is owed / next steps

1. **Wiring lane (after the universal animation pass, per Mars's sequencing):** build `ReversalClass`, `CounterEligibility`, `GateParams`, `BlendDriver`, `FinisherState` per §4.5; wire the Stomp→RKO as the first Bannon pairing and prove it on video (Rollins goes for the Stomp, Orton reverses, RKO out of nowhere) alongside the German + belly-to-belly proofs. (Owned by the complete-engine coordinator, agent 72237d9c — this report feeds it.)
2. **Clip verification per counter candidate** before it can fire (Q14) — the converted bank is the pool; the 1,027 previewable are the checked subset.
3. **Mars's calls:** delivery-reversal window length (Q5), late-window bonus size (Q6), player-bias-by-input proposal (§4.2 step 5), direction→slot join (Q16), limb-target as MOD job (Q17).
4. **1.8.1 diff** once the APK lands (browser step) — re-verify the gate/rewind numbers + the mutual-fall trigger.
5. **No new work spawned by this lane.** No PR, no merge, no push. The engine coordinator owns the build; this report is its input.

## Sources

- `~/workspace/bannon-full-2k26-pull/mapping/out/animit-move-map.json` (8,321 rows) — counts in §1–§2 recomputed this lane.
- `~/workspace/bannon-move-variation/revision/reversals.json` (173 pairings) + `d-reversal-systems.md`.
- `~/workspace/bannon-move-variation/DESIGN.md` (529 lines) + `revision/slot-inventory-2k26.json` (315 slots).
- `~/workspace/mdickie-newest-pull/REPORT.md` (331 lines) — MDickie mechanism, file/line refs, §9 corrections.
- `~/workspace/uvpw-reverse-engineering/UVPW_DESIGN.md` (389 lines) — UVPW published material, source-dated.
- `~/workspace/bannon-rope-physics/research/neckbreaker-uvpw.md` (2026-11-27) + `~/workspace/bannon-apex-mechanic/pulls/neckbreaker/NOTES.md` — Neckbreaker published material.
- Rules observed: pre-made parts first (built from the held map, reversals.json, DESIGN.md, MDickie report, UVPW design doc — no from-scratch counting where a count already existed, and every count re-derived rather than trusted blindly); verified before claiming absence (the "not on disk" claims above rest on `find`/`grep` runs this lane, not on reports); study/teardown only — no decompiled code copied verbatim, only paraphrased mechanics with refs; no other lane's workdir touched.
