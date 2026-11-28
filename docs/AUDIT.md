# AUDIT — Everything WWE 2K26 has that Bannon is missing (and where to pull it from)

Owner order 2026-11-27 ~16:42 CST: "you gotta go to an audit and like evaluate all the shit that our
game is missing like all the systems mechanics or whatever … what else does WWE 2K26 have that our game
is missing in this files and code that we already have extracted and decrypted and decoded that we can
pull in so we ain't gotta start all that from scratch or that you can go find already you know like that."

Lane 1, 2026-11-27. Repo mhvnsnt/Bannon, main tip **72a8801** (Merge PR #623 animfix-r4).
This audit comes BEFORE more building; the build order comes from this audit. The owner picks the order.
Nothing in this file is merged anywhere — it is a report + pull-in plan.

## Method — read before trusting a line

- **Sources audited first:** the ON-MAIN extracted files (`assets/moves/2k26/` — library maps, role map,
  decoded bank 7,692 files, retargeted bank, pair files, contact timing, opponent tracks, motion areas),
  `tools/retarget/bricks/BANNON_ANIMFIX.js` v1.3.0 (read in full), `BANNON_v150.html` (9.3 MB, keyword
  sweep + targeted context greps), `docs/HANDOFF_CURRENT_WORK.md` (r2/r3/r4 harness results),
  `2K26_STOCK_COVERAGE.md` (roster audit), the Stage 5 PRs (#604–#614, #620), the Stage 1b branch,
  and the VPW2/KoC2 banks under `arcade/moveset/data/converted/`. Full inventory: lane1 `INVENTORY.md`
  + `ROLE-MAP.md` (same program workdir).
- **Correction carried forward:** the decoded 2K26 library maps AND a role map ARE on Bannon main
  (parent-verified live Nov 27 ~16:28 CST; re-verified by this lane with sizes + content). Any line
  that says "not on main" about those files is stale. What is genuinely still unlocated is the RAW game
  source (`.cak`/`.mcd`/`fg-01.bin`) and the VPW2/KoC2 pair-system source and the zoning data — §8.
- **Status legend.** HAS = the system exists and works in the game as far as the files + harness prove.
  PARTIAL = it exists in part (code present, narrow harness proof, or data present but unwired).
  MISSING = no sign of it in the game or the extracted files. UNVERIFIED = the words exist in the file
  (keyword count) or the data exists, but no harness/code proof was read this run — the settling check
  is named. A keyword count alone NEVER earns PARTIAL or HAS.
- **No invention.** No clip, motion id, file, or system is claimed without a file behind it. Gaps are
  logged as gaps. Provisional ids stay provisional.

## The layer map (what is already in hand)

| Layer | What it is | Where it lives | State |
|---|---|---|---|
| 0 — Raw decode | 7,692 decoded AnimIT JSONs, 5.2 GB | `assets/moves/2k26/clips-animit/` + `clips-manifest.json` | HAS — the decoded bank. Decoder: isMrSUL/AnimIT K26 ClipDecoder (MIT) @ 0fb2c28, WWE 2K26 v1.06. Source archives bakedfile03 6,971 / bakedfile01 584 / mod zips 137. |
| 1 — Retarget | Universal 4,317 + mixamo 4,316 + moves/ 1,687 pair previews | `assets/moves/2k26/clips-animit-retargeted/` | PARTIAL — the 4,079 worklist moves are all retargeted; 0 of the 451 role-map clips are; moves/ previews are REDUCED 23-track files. |
| 2 — Maps/indexes | Clip-map 11,372 / move-map 8,321 / motion-map 8,459 / coverage / catalogs / linkage | `assets/moves/2k26/*.json` | HAS — the library. Only ~15% of the estimated 73,986–84,138-clip bank is parsed. |
| 3 — Roles | Role-map 451 clips + k26-clip-roles 97 + contact timing + opponent tracks | `assets/moves/2k26/role-map.json`, `k26-clip-roles.json`, `k26-contact-timing.json`, `k26-opponent-tracks.json` | PARTIAL — roles exist; wiring is hardcoded top-3 only; contact timing covers 5 strikes + 11 grapples; opponent tracks only 28 keys. |
| 4 — Game wiring | ANIMFIX v1.3.0 + K26_COMBAT + engine states | `tools/retarget/bricks/BANNON_ANIMFIX.js`, `BANNON_v150.html` | PARTIAL — see §1–§7. |

## §1. Animation systems

### 1.1 Pair system (paired choreography, shared anchor, root motion as one unit, move lock)
- **What it is in 2K26:** a grapple/move plays attacker + receiver as ONE unit: both bodies from one
  origin, receiver positioned relative to the attacker (lock-up snap first), root motion carrying both
  through space, both locked in until the move ends. VPW2/KoC2 make grips look real with almost no IK
  because the grip lives in the pair relationship (VPW2 German = bank pair FIDs 27E8/27E9; KoC2 move
  3491 = 6 motions chained).
- **Bannon status: PARTIAL.** 2K26: pair files carry both performers + `_staging` shared anchor
  (method `M = S o R0^-1` from attacker J_Opponent t=0; motion 4022 receiver offset (0.3639, 0, -1.2176),
  drift 2.1 mm / 0.13 deg). In-game grip glue + GRAPPLE_MATRIX lift/deliver exist; r4 harness: grapple
  delivers, receiver reads 'down', pin connects. BUT: root-motion-as-one-unit + move lock live only in
  the engine's grapple path, not as data; `moves/` previews are REDUCED 23-track files; VPW2/KoC2 are
  SPLIT `__P1`/`__P2` files with no shared-anchor record found. No per-frame contact solving anywhere.
- **Pull-in source:** 2K26 pairs — `assets/moves/2k26/pairs-animit/` (5 full files) +
  `clips-animit-retargeted/moves/` (1,687 previews) + `k26-opponent-tracks.json` (28 LIFT/DLV keys) +
  `k26-contact-timing.json` (11 grapple releasePhases). VPW2/KoC2 pair source — NOT LOCATED (§8).
- **Pull-in path:** (a) extend opponent-tracks from 28 keys to the full grapple set from the decoded
  clips (J_Opponent FK exists in the source clips); (b) rebuild `moves/` previews at full 70-track
  fidelity (the 23-track reduction loses the pair); (c) re-unite VPW2/KoC2 P1+P2 into single pair files
  with a `_staging` anchor once their source pairing is located; (d) render-lane grip measurement is
  the acceptance test (hands on the body, not ~18 cm off). Depends on: the raw decode (have it) +
  the VPW2/KoC2 source hunt (§8).
- **Priority: P0 — base.** Everything else stands on the pair: a wrong grip poisons every move.

### 1.2 Role map (which clip plays which reaction role)
- **What it is in 2K26:** the library's non-move clips classified by what they ARE (get-up, hurt by
  direction, stumble, tie-up, rope lean/rebound, climb, pin cover/kickout, groggy, knocked down, lying
  idle, locomotion) so the engine can ask for a role instead of a filename.
- **Bannon status: PARTIAL.** The map EXISTS on main (`role-map.json`, 451 clips, §2 of INVENTORY.md)
  and 36 clips are wired (ANIMFIX REACT top-3 + CFG defaults, all verified). But the file is NEVER loaded
  at runtime — BANNON_v150.html mentions it only in two ANIMFIX comments. 415 clips unreachable.
  `knocked_down` (21), `other` (109), `standing_other` (14) unbound. Default idle is probe-classed
  `tie_up`; walk is probe-classed `stumble` (heuristic flags — audition on screen). Only `hurt_front`
  was auditioned on screen.
- **Pull-in source:** already in hand — `assets/moves/2k26/role-map.json` + builder
  `tools/retarget/rolemap/build_role_map.py` + probe `tools/harness/anim_qa/probe_roles.cjs`.
- **Pull-in path:** load `role-map.json` at runtime (or bake the FULL map, not top-3) into ANIMFIX;
  bind `knocked_down` (face-matched like `lying_idle`); second-pass the 123 unclassified clips;
  position-label the 38 get-up clips (supine/prone/kneeling); screen-audition every role (hurt_front
  is the only one done). Depends on: nothing missing — the data is here.
- **Priority: P0 — base.** This is the T-pose fix. Full table + lane-2 list: `ROLE-MAP.md`.

### 1.3 Locomotion / get-up / knockdown / hurt / corner / rope / climb / pin / tie-up bindings
- **What it is:** the base set — the states a body is in when it is NOT doing a move.
- **Bannon status: PARTIAL — per-state table is `ROLE-MAP.md`.** Bound: idle/walk/jog/run (CFG),
  hurt×4 directions, stumble, groggy, tie-up (lockup only), rope lean/rebound, pin cover/kickout,
  lying_idle, turnbuckle climb (2 of 3, root-motion stripped), get-up ×4 (face-matched). Unbound (GAP):
  corner lean, corner slump, apron climb, knocked_down role, position-split get-ups. R4 harness: P1
  reaction frames 232/241 (r3), climb 21/25 stripped, pin connects; still open: rebound never triggered
  (r4_9), Viper low crouch 171 frames (r4_7), planted-foot sliding 82/227, Viper feet through mat 0→9
  in proxy reactions.
- **Pull-in source:** role-map 451 (decoded, 0 retargeted) + nonmove motions 292 (216 with ZERO decoded
  rows — VM pull) + move-map names (mostly motion 65535, unlinked) + koc2/vpw2 named roles (321).
- **Pull-in path:** lane-2 conversion list in `ROLE-MAP.md` §"Lane-2 conversion list" (451 clips by role
  + 1,123 taunts + 216-motion VM pull + 927 unlinked rows as true GAPs). Then wire the three GAP states
  (corner lean/slump as a positional constraint; apron climb; knocked_down binding). Depends on: §1.2
  (runtime map load) + the VM pull for the 216 motions.
- **Priority: P0 — base.** This IS the 2K26 base the owner ordered.

### 1.4 Zoning (ring zones, positioning)
- **What it is in 2K26:** the ring as zones — ring centre, ropes, corners/turnbuckles, apron, ringside —
  and the rules that pin bodies and moves to them (climb only at a turnbuckle, pin only in the ring,
  rope bounce only at ropes). The turnbuckle lean is a positional constraint, not just a clip.
- **Bannon status: PARTIAL (engine zones) / MISSING (2K26 zone data).** The engine HAS zones:
  `RING.floorY`, `zoneY`, `_smoothZoneY`, the ZONE+down pin handler, climb frames measured against zone
  height (r4: max hips above zone 1.16 → 1.00 m). But NO 2K26 ring-zone/positioning data file exists in
  the extracted set. `motion-areas.json` is the clip-bank file map (393 .clips files tiling motion IDs
  0..65534) — it is NOT ring zones and must not be cited as such. The turnbuckle lean as a positional
  constraint is NOT built.
- **Pull-in source:** does NOT exist in the extracted files (searched: all `assets/moves/2k26/*.json`,
  the motion-areas file, the move-map cats — no zone map). Candidate sources if the raw source is
  located: 2K26 arena/ring data in the CAKs (not in any catalog held — see §8). The engine's zone
  code in `BANNON_v150.html` is the only zone system in hand.
- **Pull-in path:** (a) locate the 2K26 arena/ring data in the raw source (§8); (b) until then, build the
  turnbuckle lean as an engine positional constraint from the existing zones (corner zones + lean clips
  once converted) — a lane-3 job, flagged as engine-built, not pulled. Depends on: §1.3 (corner clips).
- **Priority: P1 — right after the base bindings.** Zones gate climb/pin/rope states.

### 1.5 State machine / move-state data
- **What it is:** the data that says which states exist, which moves are legal from each, and what
  each move's segments are (grapple LIFT/DLV, strike contact frames, reversal windows).
- **Bannon status: PARTIAL.** Engine states exist (`idle/walk/run/grab/grabbed/deliver/falling/down/getup/
  pinnedDown/pinCover/climb/...`, `grappleStage`, `downStage`). Data on main: `animit-move-slots.json`
  (slots), `move-clip-linkage.json` (3.5 MB), `k26-opponent-tracks.json` (28 LIFT/DLV keys),
  `k26-contact-timing.json` (5 strikes + 11 grapples). The 2K26 state-machine CODE (CAMMoveData logic)
  is NOT in the extracted files — the move-map IS the extracted form of library.json + CAMMoveData
  (naming authority), but the logic that drives states from it was not extracted.
- **Pull-in source:** data in hand (above). Code: does NOT exist in the extracted files.
- **Pull-in path:** extend opponent-tracks + contact-timing coverage from the decoded clips (the source
  clips carry J_Opponent FK and contact frames — the extraction tools exist:
  `tools/retarget/extract_opponent_tracks.cjs`, `compute_contact_timing.cjs`); the state-machine logic
  itself must be written against the engine's states (engine work, guided by the data — not a pull).
  Reversal windows: no timing data found anywhere — GAP, see §2.4.
- **Priority: P1.** Needed to scale the pair system past 28 grapples.

### 1.6 Taunts
- **What it is:** 2K26's taunt library (1,125 library entries) — a whole category, not a garnish: taunts
  drive crowd, momentum, and character.
- **Bannon status: MISSING (as converted clips).** 1,123 taunt rows have clip files; 0 are in the worklist;
  0 are retargeted. Role-map `named.taunt` covers only 7 koc2/vpw2 taunts. Whether the engine even has a
  taunt state was not verified this run (no taunt-state binding found in ANIMFIX.js).
- **Pull-in source:** `animit-move-map.json` cat=taunt rows with `clip_file` (1,123 rows) — files in
  `clips-animit/`.
- **Pull-in path:** lane-2 conversion (retarget + verify) + a taunt state binding in ANIMFIX. Depends on: §1.2.
- **Priority: P2.** After the base states; before presentation polish (taunts feed crowd/momentum).

### 1.7 Entrances (see also §3.1 — same item, presentation side)
- Covered in §3.1. Animation side: entrance clips exist (k26-clip-roles ENT 1; entrance registry in the
  2K26 sources per `2K26_STOCK_COVERAGE.md`; 225 titantrons). The entrance CLIP set as a whole was not
  inventoried this run — lane 2 should count entrance-role clips in the decoded bank.

## §2. Gameplay systems

### 2.1 Grapple system
- **What it is in 2K26:** lock-up → position select (10+ positions) → lift → carry → deliver, with the
  receiver locked to the attacker through the whole move, then released into knockdown.
- **Bannon status: PARTIAL.** K26_COMBAT drives grapple lift/deliver (10 positions), GRAPPLE_MATRIX
  position select (attack key picks position at stage 2, SPECIAL delivers), grip glue holds both bodies.
  R4 harness (real input path): lockup → CHOKESLAM lift → SPECIAL → deliver → receiver ragdoll → 'down'
  → pin connects. Opponent-tracks cover only 28 LIFT/DLV keys; contact-timing only 11 grapple
  releasePhases (default 0.5 otherwise). Library: grapple_front 3,306 + grapple_back 154 entries;
  651 grapple_front rows unlinked (no clip).
- **Pull-in source:** decoded grapple clips (worklist grapple_front 2,511, all retargeted) + opponent
  tracks (extend from 28) + contact timing (extend from 11).
- **Pull-in path:** extend the two timing/track tables from the decoded clips using the existing
  extraction tools; convert the 651 unlinked grapple_front rows is impossible (no clip) — those stay GAP.
  Depends on: §1.1 (pair system).
- **Priority: P0 — base.** The grapple IS the wrestling game.

### 2.2 Strike system
- **What it is:** strikes with authored contact frames, hit reactions on the receiver, and the
  strike → stagger → grapple flow.
- **Bannon status: PARTIAL.** K26 strikes exist (150 K26 clips in the baked manifest; k26-clip-roles
  ATK 46 / VIC 27 / REV 23). Contact timing covers only 5 strikes (OVERHAND CHOP, LEFT HOOK, SLIDING
  CLOTHESLINE, BACK ELBOW TO GUT + 1 more) — everything else uses the engine fallback. Library:
  strike_stand 1,333 (222 unlinked) + strike_run 144. Hurt reactions are bound (§1.3) so strikes land
  visibly. Hitstop exists in code (112 keyword hits — count only, UNVERIFIED as a tuned system).
- **Pull-in source:** decoded strike clips (all in worklist/retargeted) + contact frames in the source
  clips (extractable with `compute_contact_timing.cjs`).
- **Pull-in path:** run contact-timing extraction across the full strike set; wire the results into
  `__authoredHits`. Depends on: §1.5.
- **Priority: P1.**

### 2.3 Submission system
- **What it is:** holds with limb damage, escape, and tap-out as a finish.
- **Bannon status: PARTIAL.** `submitted` state exists; v152: "a landed submission IS the finish
  (tapout), not just damage". 142 submission clips retargeted (PR #607). Limb HP exists in code
  ("torque → rotation past the anatomical limit drains LOCAL limb HP → the tap-out"). BUT the in-game
  info line says "pin/sub minigames todo" — the submission MINIGAME (button-mash / hold-escape loop)
  is MISSING. Whether a hold can be escaped at all was not verified this run.
- **Pull-in source:** submission clips (have them). Submission minigame rules: does NOT exist in the
  extracted files (no submission-system data found in the maps).
- **Pull-in path:** clips are in hand; the minigame loop is engine work (needs a design decision from
  the owner: which minigame — 2K26's? — and the 2K26 rules for it are a GAP in the extracted data).
- **Priority: P2.** Finish the hold → tap-out path first (P1), minigame after.

### 2.4 Reversals / counters
- **What it is in 2K26:** timed reversals with their own clips, windows, and payback.
- **Bannon status: PARTIAL.** `__tryReversal` clip drive exists; motion-40 reversal clips exist
  (6 library names, 54 manifest entries); k26-clip-roles REV 23. BUT the clip-map holds 2,353 reversal
  rows of which 2,211 are UNIDENTIFIED (no name) — the reversal library is mostly anonymous hashes.
  Reversal WINDOW/timing data: NOT FOUND anywhere in the extracted files.
- **Pull-in source:** reversal clips (have them, mostly unnamed) + motion 40 set. Windows: GAP.
- **Pull-in path:** identify the 2,211 reversal rows (name pass, like the SDB name pass for charIds);
  reversal windows must be measured or designed (no source data) — owner call on whether to copy
  2K26's window feel from play or set our own.
- **Priority: P1.** Reversals are the defensive half of the game.

### 2.5 Pin system
- **What it is:** cover → count → kickout, with the pin minigame and referee count.
- **Bannon status: PARTIAL.** Cover/kickout clips bound (pin_cover 14, pin_kickout 10, mid 141 only);
  ZONE+down pin handler exists; r4: pin connects (P1 pinCover, Viper pinnedDown, meter active).
  Referee exists in code (1,037 keyword hits — count only; the referee as a working actor is
  UNVERIFIED). Pin MINIGAME: the in-game info line says "pin/sub minigames todo" — MISSING.
  Kickout clips exist only for motion 141 — every kickout plays from one motion's variants.
- **Pull-in source:** pin clips (have them) + koc2/vpw2 named pin_cover 279 (not loaded by the engine).
- **Pull-in path:** wire the pin minigame (engine work); extend kickout coverage past motion 141 from
  the decoded bank (pin rows exist in move-map: 19, mostly 65535 — mostly GAP). Depends on: §1.3.
- **Priority: P1.** Pin is a win condition; the minigame is the missing piece.

### 2.6 Rope + turnbuckle systems
- **What it is:** running the ropes, rebounds, whip reactions, rope-assisted moves, turnbuckle climbs,
  top-rope dives, corner play.
- **Bannon status: PARTIAL.** Rope lean/rebound/climb clips bound (stripped root motion); rope states
  exist (ropegrab/ropelean/ropeclimb/turnbuckleClimb/perch/ropeperch); dive/springboard library entries
  exist (dive 489, springboard 50, rope 186 — all file-known). BUT: rebound never triggered in harness
  (r4_9); rope PHYSICS (42 keyword hits for "rope physics|cloth rope" — count only, UNVERIFIED whether
  ropes are simulated or just posed); corner lean/slump MISSING (§1.3); top-rope dive clips exist as
  moves but the dive→landing→pin flow was not verified this run.
- **Pull-in source:** rope/climb clips (have them); rope physics data: does NOT exist in the extracted
  files (no rope simulation data found).
- **Pull-in path:** verify rebound in a real match (set `reboundT`); corner lean as positional
  constraint (§1.4); rope physics is engine work (no 2K26 rope sim data to pull — GAP, build our own).
- **Priority: P1.**

### 2.7 Momentum / finishers / signatures / payback
- **What it is in 2K26:** momentum builds with aggression and unlocks finishers/signatures; payback
  abilities; the comeback.
- **Bannon status: PARTIAL.** Code exists: `this.momentum = 0` (0..100, "fills with aggression, powers a
  finisher"); `hasFinisher(f)` / `hasSignature(f)` functions. The in-game info line says
  "momentum->finisher partial". Payback: 0 hits in the 2K26 coverage doc; no payback data found in the
  extracted files — GAP. Finisher/signature CLIPS: the library has them (signature flags on 970
  move-map rows; sole_user on 1,489) — the clips exist, the meter is partial.
- **Pull-in source:** finisher/signature clips (have them, via move-map signature/sole_user flags).
  Payback rules/data: does NOT exist in the extracted files.
- **Pull-in path:** finish the momentum→finisher wiring from the existing meter + signature flags;
  payback is a design gap (no source data — owner call).
- **Priority: P2.** After the base combat works end-to-end.

### 2.8 Stamina / damage / body-part systems
- **What it is:** stamina that drains and changes damage; body-part damage (head/arm/leg) that changes
  what a wrestler can do; limb integrity leading to tap-outs.
- **Bannon status: PARTIAL.** Stamina is real code (`maxStamina = profile.stamina * 2`;
  `stamRatio` scales crumple damage). HP exists (`f.hp`, KO at hp ≤ 0 → 'down'). Limb HP exists
  ("LOCAL limb HP → tap-out"). Body-part damage as a VISIBLE system (limb icons, selling, weakened
  moves): 34 keyword hits for bodyPart/limbDamage — count only, UNVERIFIED as a working system.
  2K26 profile data (stamina per wrestler) exists in the sources per the coverage doc (profiles: 921
  charIds with a profile record) — but the profile TABLE itself was not inventoried on main this run.
- **Pull-in source:** stamina/damage code (in hand, in the HTML). 2K26 profile records: in the 2K26
  sources (coverage doc), location on main UNVERIFIED — lane 2 should locate the profile table.
- **Pull-in path:** wire profile stamina into the existing meter (data → code, small); body-part display/
  effects are engine work. Depends on: locating the profile table.
- **Priority: P2.**

### 2.9 AI (opponent behavior, difficulty)
- **What it is:** a CPU opponent that grapples, strikes, reverses, climbs, pins — and difficulty levels
  that change it.
- **Bannon status: PARTIAL.** `updateAI` exists (43 hits). The harness parks the CPU (updateAI no-op
  during grapple sections) to get deterministic tests — so AI quality in a real match is UNVERIFIED by
  any harness read this run. Difficulty: 135 keyword hits — count only, UNVERIFIED as a working system
  (no difficulty table was read). 2K26 AI data (behavior tables, difficulty settings): does NOT exist
  in the extracted files.
- **Pull-in source:** none in the extracted files for AI behavior/difficulty.
- **Pull-in path:** engine work (AI is ours to build — no 2K26 AI to pull). The harness CPU-park trick
  means AI needs its own test (a full AI-vs-AI match) before it can be graded.
- **Priority: P2.** After combat works; AI quality decides whether the game is playable solo.

### 2.10 Match rules + win conditions
- **What it is:** pin, submission, KO, count-out, DQ, time limit — and who calls them.
- **Bannon status: PARTIAL.** Pin (r4 verified), submission tap-out finish (code), KO (hp ≤ 0 → 'down').
  Count-out / DQ / time limit: not verified this run (no code read for them) — UNVERIFIED, likely MISSING.
  Referee as an actor: UNVERIFIED (keyword count only).
- **Pull-in source:** match-rule data: does NOT exist in the extracted files.
- **Pull-in path:** engine work; rules are small code once combat works. Owner call on which rules ship first.
- **Priority: P2.**

### 2.11 Tag matches / Royal Rumble / multi-man
- **What it is:** tag-team matches (partner, hot tag, double teams), Royal Rumble (entrants, eliminations),
  Triple Threat / Fatal 4-Way.
- **Bannon status: MISSING (as match types).** Tag: 7 keyword hits total — a `window.callTagPartner`
  hook only. Rumble: 98 keyword hits, but the readable ones are a model filename
  (`trick_williams_rr26.glb`) and a comment — no Rumble match code found. Multi-man: not verified.
  DATA exists for tag teams: 14 tag-team/stable entries in the 6000/10000 charId ranges (coverage doc).
- **Pull-in source:** tag-team rosters (coverage doc ranges). Match-type code/data: does NOT exist in
  the extracted files.
- **Pull-in path:** engine work (new match types on top of the base); tag rosters pullable from the
  charId tables. Depends on: base combat (§2.1–2.5) working for 2 fighters first.
- **Priority: P3.** After 1v1 is perfect.

### 2.12 Weapons / ladder / tables
- **What it is:** hardcore matches — weapons, ladders, tables, and the moves that use them.
- **Bannon status: PARTIAL (weapons) / UNVERIFIED (ladder/tables).** `pickupWeapon(fighter, weapon)`
  exists as a function. Ladder 248 hits, tables 17 hits — counts only, no playable ladder/table match
  verified. 2K26 weapon/ladder/table ANIMATION data: no ladder/table cat in the move-map; no weapon-match
  clips identified in the extracted files — GAP as data.
- **Pull-in source:** weapon code (in hand). Ladder/table data: does NOT exist in the extracted files.
- **Pull-in path:** verify weapon pickup in a real match; ladder/table matches are engine + animation
  work with no source data to pull (owner call on whether they ship at all).
- **Priority: P3.**

## §3. Presentation

### 3.1 Entrances
- **What it is:** the full entrance — titantron video, music, lighting, the walk, the pose.
- **Bannon status: PARTIAL.** `playEntrance(k)` / `entranceOf(k)` / `BANNON_JUKEBOX.playEntrance` exist.
  225 titantrons in the 2K26 data (coverage doc); entrance registry in the 2K26 sources; k26-clip-roles
  ENT 1. Whether a full entrance (video + walk + pose) plays end-to-end in the game was NOT verified
  this run. Titantron VIDEO files: not inventoried on main (the 225 count is from the audit doc, not
  from files seen) — UNVERIFIED on main.
- **Pull-in source:** entrance registry + titantron list (coverage doc); entrance clips (decoded bank —
  lane 2 to count entrance-role clips); titantron videos — location UNVERIFIED.
- **Pull-in path:** verify an entrance end-to-end in the game; pull titantron videos from the raw source
  once located (§8). Depends on: §1.7.
- **Priority: P2.** Entrances sell the show; they need the base game first.

### 3.2 HUD / menus
- **What it is:** health/stamina/momentum/finisher HUD, match UI, front-end menus — 2K26-authentic.
- **Bannon status: PARTIAL.** The game HAS a HUD/menus (presentation standard doc exists:
  `docs/presentation/BANNON_PRESENTATION_STANDARD.md` — no full-screen move-name banners, one small
  lower-third for finishers/signatures/result only). 2K26-authentic HUD/menu ART: NOT pulled — no
  2K26 front-end files exist in the extracted set (the decode covers animations + rosters, not UI art).
- **Pull-in source:** our own HUD (in hand). 2K26 HUD art: does NOT exist in the extracted files.
- **Pull-in path:** keep our HUD (it follows the owner's presentation standard); 2K26-authentic HUD
  would need the front-end art from the raw source (§8) — owner call, P3 at best.
- **Priority: P3.**

### 3.3 Crowd
- **What it is:** a crowd that reacts — pops, chants, heat — driven by the match.
- **Bannon status: UNVERIFIED.** 1,007 keyword hits in the HTML (count only). Audio exists:
  `assets/audio/2k26/` has `bed_loud/med/quiet.ogg`, `chant_bed_*.ogg`, `chant_pop_*.ogg`, `bell_*.ogg`.
  Whether crowd REACTION is driven by match events (not just beds) was not verified this run.
- **Pull-in source:** crowd audio beds (in hand). Crowd REACTION data (2K26 crowd logic): does NOT
  exist in the extracted files.
- **Pull-in path:** verify crowd-event wiring in a real match; reaction logic is engine work.
- **Priority: P2.**

### 3.4 Commentary data
- **What it is:** 2K26's commentary lines + the logic that picks them.
- **Bannon status: UNVERIFIED (audio) / MISSING (2K26 data).** 158 keyword hits (count only).
  `BANNON_v150.html` references "sfx banks. Source wem ids + features:
  `assets/audio/2k26/clips-manifest.json`" — an audio manifest exists. 2K26 COMMENTARY lines/data:
  NOT FOUND in the extracted files.
- **Pull-in source:** sfx/audio manifest (in hand). Commentary lines: does NOT exist in the extracted files.
- **Pull-in path:** verify what the audio manifest actually holds (lane 2: read it); commentary lines
  would come from the raw source (§8) or be written fresh — owner call.
- **Priority: P3.**

### 3.5 Camera systems
- **What it is:** the cameras that film the match — follow cam, hard cam, overhead, replay, and the
  camera TRACKS baked into the clips.
- **Bannon status: PARTIAL.** Camera tracks exist in the clips (J_Cam1/Cam2/Cam_Offset tracks in pair
  files; clip-map class camera 79 clips). The harness uses follow-cam + overhead P1 cam. Whether the
  game USES the baked J_Cam tracks (vs its own cameras) was not verified this run — the camera clips
  (79) are in the decoded set but no camera-system wiring was read.
- **Pull-in source:** camera clips (79, in the decoded bank) + J_Cam tracks in every pair file.
- **Pull-in path:** wire the baked camera tracks as an optional camera (or document why the engine's
  cameras win). Small job; needs a camera owner decision.
- **Priority: P2.**

## §4. Creation + meta (ONLY where the extracted files have it)

### 4.1 Create-a-Wrestler (CAW)
- **What it is in 2K26:** create a wrestler from parts, morphs, attires, movesets — and the CAW
  template slots in the roster data.
- **Bannon status: PARTIAL.** `bannon_customizer.js` exists at the repo root (a customizer file — its
  wiring to the game was not verified this run). 2K26 CAW template slots exist as DATA: charIds
  3000–3199, 200 unnamed slots, "likely CAW / MyRISE templates" (coverage doc). CAW PARTS data
  (morphs/attire pieces/moveset templates): NOT in the extracted files — GAP.
- **Pull-in source:** charId template ranges (coverage doc). Parts data: does NOT exist in the
  extracted files.
- **Pull-in path:** verify the customizer's wiring first; CAW parts would come from the raw source
  (§8) or from the existing model pipeline (the owner's models). Depends on: base game.
- **Priority: P3.** Creation is a meta mode; the fight comes first.

### 4.2 Universe / career / MyRise / MyGM / Showcase
- **What it is:** 2K26's meta modes — Universe (book shows), MyRise (story career), MyGM (run the show),
  Showcase (historical moments).
- **Bannon status: MISSING (as modes).** The in-game info line lists them as TODO
  ("WWE 2K systems: combo/payback/finisher meter, pin minigame, submission system, MyRise/Universe/CAW").
  DATA exists for one of them: MyGM stars 479 (roster table — data, not a mode). No Universe/career/
  MyRise/Showcase structures exist in the extracted files.
- **Pull-in source:** MyGM star table (coverage doc — data only). Mode structures: does NOT exist in
  the extracted files.
- **Pull-in path:** engine + design work, after the fight is perfect. These are the "more than 2K26"
  layer the owner wants — they get built, not pulled.
- **Priority: P3 (last).** Explicitly after the base.

## §5. Physics / mechanics

### 5.1 Ragdoll
- **What it is:** the body going limp on knockdown/slam and being posed by physics until the get-up.
- **Bannon status: PARTIAL.** Ragdoll exists with a stage machine (IMPACT / SLIDE / SETTLE / REST;
  `downStage`, `exitRagdollToGetup`). R4: settled ragdoll reads 'down' (down-label fix) so pins work.
  A chokeslam receiver "slid on the mat for the whole 3 s before the wake-up, never reaching SETTLE"
  (HANDOFF r4) — the settle tuning is still off. Ragdoll 916 keyword hits (count only for the rest).
- **Pull-in source:** ragdoll is engine code (in hand). No 2K26 ragdoll data to pull (ragdoll is not
  animation data).
- **Pull-in path:** tune the settle timing (measure, don't guess); the get-up handoff is the acceptance
  test. Depends on: §1.3 (get-up clips).
- **Priority: P1.** Ragdoll is the knockdown.

### 5.2 Contact (contact IK, grips that touch)
- **What it is:** hands that actually touch the body they grab — the thing the knockdowns video got wrong
  (hands ~18 cm off the belly).
- **Bannon status: MISSING.** Parent-verified Nov 27: NO contact IK exists anywhere in the pipeline (no IK
  in repo Python; driver not in repo). FK copies angles, not hand positions. The pair system (§1.1) is
  the current mitigation (shared anchor + grip glue), and the render lane measures the grip — but
  contact IK itself does not exist. ANIMFIX has analytic two-bone LEG IK (feet only, idle/stance/loco),
  not hand/contact IK.
- **Pull-in source:** does NOT exist in the extracted files (2K26's contact solving is engine code, not
  animation data — and no 2K26 engine code was extracted). The leg-IK code in ANIMFIX.js (`solve2`) is
  the closest in-house prior art to copy.
- **Pull-in path:** build contact IK in our own code (two-bone arm IK from the grip point, driven by the
  pair anchor + opponent tracks) — this is the one system the owner explicitly wants built, not pulled.
  Acceptance: the render lane's grip measurement (wrist → waist distance at lockup, per frame).
  Depends on: §1.1 (pair system) + §1.5 (opponent tracks extended).
- **Priority: P1 — right after the pair system.** The grip is the visible defect.

### 5.3 Rope physics
- **What it is:** ropes that give, bounce, and carry bodies (not just posed ropes).
- **Bannon status: UNVERIFIED.** 42 keyword hits for "rope physics|cloth rope" (count only). No rope
  simulation data exists in the extracted files.
- **Pull-in source:** none in the extracted files.
- **Pull-in path:** engine work (rope sim is ours to build); verify first whether the 42 hits are a sim
  or just comments. Settling check: grep the rope code paths and run a rope-bounce match.
- **Priority: P2.**

### 5.4 Ground / ring collision
- **What it is:** bodies that stay on the mat, in the ring, and out of the floor — feet planted, no sinking.
- **Bannon status: PARTIAL.** `RING.floorY`, ground lock (ankle rest 0.09 m), anti-sink (feet on mat in
  non-fall states), foot lock + leg IK. R4: Viper feet through mat 0→9 frames in proxy reactions;
  P1 planted-foot sliding 82/227; knockdowns 472/472 frames in the ring. The collision is close but
  not clean.
- **Pull-in source:** engine code (in hand). No 2K26 collision data to pull.
- **Pull-in path:** keep measuring (the harness numbers ARE the acceptance test); fix the 9 proxy-reaction
  sink frames and the sliding. Depends on: §1.3.
- **Priority: P1.** Feet through the mat is a visible defect.

## §6. Pull-in priority order (base first)

| Order | Item | Why this order |
|---|---|---|
| P0-1 | Role map — runtime load + full binding (§1.2) | The T-pose fix. Data in hand, no source hunt needed. |
| P0-2 | Base-state bindings — lane-2 conversion of the 451 + corner/apron/knocked_down wiring (§1.3) | The 2K26 base itself. |
| P0-3 | Pair system — extend to all three games, full-track previews, in-game lock (§1.1) | The grip. Everything else stands on it. |
| P0-4 | Grapple system completion (§2.1) | The wrestling game. |
| P1-1 | Contact IK (§5.2) | The visible defect (hands off the body). Built, not pulled. |
| P1-2 | Zoning + turnbuckle lean as positional constraint (§1.4) | Gates climb/pin/rope states. |
| P1-3 | State machine data — opponent tracks + contact timing to full coverage (§1.5) | Scales the pair system past 28 grapples / 16 timings. |
| P1-4 | Strikes (§2.2), reversals (§2.4), pin minigame (§2.5), ragdoll settle (§5.1), ground collision (§5.4) | Combat completion. |
| P2-1 | Rope systems + rope physics check (§2.6, §5.3), taunts (§1.6), entrances (§3.1), crowd (§3.3), cameras (§3.5) | Presentation + feel, once combat works. |
| P2-2 | Submission minigame (§2.3), momentum/finishers completion (§2.7), stamina/damage wiring (§2.8), AI (§2.9), match rules (§2.10) | Systems depth. |
| P3-1 | Tag / Rumble / multi-man (§2.11), weapons/ladder/tables (§2.12), HUD 2K26-authentic (§3.2), commentary (§3.4) | New modes; owner calls on ladder/tables. |
| P3-2 | CAW (§4.1), Universe/career/MyGM/Showcase (§4.2) | Meta modes — the "more than 2K26" layer. Built, not pulled. |

Held until the source is located (§8): the VM pull for the 216 nonmove motions + the unparsed ~62,000-clip
remainder; VPW2/KoC2 pair-system source; 2K26 zone/arena data; titantron videos; commentary lines;
CAW parts data; payback rules; reversal windows; AI/difficulty data. Those lanes stay HELD, not silently
replaced with hand-tooled substitutes.

## §7. What Bannon already HAS (so the audit is honest about the base)

- A working game: `BANNON_v150.html` (9.3 MB) with fighters, ring, grapple/strike/submission/pin
  systems in code, AI, weapons pickup, entrances, crowd audio beds, HUD/menus under the owner's
  presentation standard, ragdoll, and a 2K26 animation pipeline (decoded bank → K26 loader → ANIMFIX).
- A verified 2K26 base in progress: ANIMFIX v1.3.0 with de-pop, ground lock, foot IK, anti-sink,
  Viper rebase, Mixamo proxy reactions, down-label pinning — harness-measured every round (r2/r3/r4).
- The full decoded library maps + role map + 7,692 decoded clips + 8,632 retargeted clips + 1,687 pair
  previews + the K26Decode tool + the pull script. The program is NOT starting from zero; it is
  starting from a 15%-parsed bank with a wired subset.
- Roster data: 936 charIds, 535 named, 479 MyGM stars, 673 moveset records, 921 profiles, 225
  titantrons, 40 in-hand .mcd models (10 current wrestlers).

## §8. What is genuinely still unlocated (the audit is NOT complete until this is)

1. **Raw 2K26 game files** — `bakedfile01/03.cak`, `fg-01.bin`, `.mcd` sets, the 14 (now 15) CAKs.
   Not on Bannon main, not on this VM (`/data/2k` absent; `~/workspace/arcade-fight-move-2k26/` absent;
   no disk hits for lane-conversion/K26Decode/bakedfile). Pull route: `tools/2k26-clips-animit/pull-animit-bf03.sh`
   (fg-01.bin → bakedfile03.cak 2.04 GB → 7 .clips files → `/data/2k/extracted/2k26-subsets/bakedfile03/`).
   Pre-downloaded CAKs under `/data/2k/downloads/2k26/WWE 2K26/` do NOT work with the pipeline.
   **Lead (needs a browser lane — this subagent cannot run one): TeraBox `/WesternHeart/teardowns/wwe2k/`
   per western-heart `teardown/wwe-2k/WWE2K-TERABOX-SPEC.md` (2K14–2K23 era, 2K26 "NOT AVAILABLE" Oct 14/23)
   + `WWE2K-PULL-STATUS.md` (owner owns every WWE 2K incl. 2K26 — archival pull authorized).**
   Without this, the 216 nonmove motions + the ~62,000 unparsed clips + arena data + titantron videos +
   commentary + CAW parts cannot be pulled.
2. **VPW2/KoC2 pair-system source** — the FID→file map (VPW2 German FIDs 27E8/27E9) and the KoC2
   move→motion chain definitions (move 3491 = 6 motions). The split banks are on main; the pairing
   source is not. The anim-proof driver scripts do not survive on disk anywhere (render lane verified).
3. **2K26 zone/arena data, commentary lines, CAW parts, payback rules, reversal windows, AI/difficulty
   tables** — none of these were found in the extracted files. They are logged as GAPs in §1–§5, not
   assumed to exist.
4. **Stage 1b branch staleness** — `moveset-stage1b/conversion-coverage` @ 6a7a342f holds 22,348 decoded
   clips (14,656 not on main) but only 236 retargeted entries and NO role-map.json. Lane 2 must reconcile
   it against main before converting.
5. **The 40 in-hand .mcd models' location** — "extracted locally" per the coverage doc; not established
   on this VM or on Bannon main this run. Lane 2 should locate them (they are 10 current wrestlers:
   Punk, Jey Uso, Roman Reigns, Alexa Bliss, … — full list in the coverage doc).

## Appendix — exact counts (all measured this run)

- Main tip 72a8801 (PR #623 animfix-r4); 19f70c1 = PR #620.
- Clip-map 11,372 rows: in_hand=decoded 5,277; landed 97; convertible yes 5,263; blocked (VM pull) 5,890.
- Move-map 8,321 rows: file-known 6,556 / verified 838 / unlinked 927 (sentinel 65535 = 925).
- Worklist 4,079: all retargeted (universal + mixamo); 0 get-up/hurt/idle/knockdown/tie-up/lean by name.
- Role-map 451: all decoded (manifest 451/451); 0 retargeted; 36 bound (REACT top-3 + CFG); 415 unreachable.
- Manifest (clips-animit/): 7,692 entries, 5,236,812,254 B; bakedfile03 6,971 / bakedfile01 584 / mod zips 137.
- Pairs: Stage 5 built 1,598 / picked 890 / solo 136; pair-build-report 1,625 entries (passed 1,583,
  drift-fail 42; hips high 1,180 / med 217 / low 228; flipped 13; provisional 2).
- Opponent tracks 28 keys; contact timing 5 strikes + 11 grapples.
- koc2 5,090 / koc2-phases 2,927 / koc2-chained 5,090 / vpw2 988 (360 `__P2`).
- Triage PASS 151 / FLAG 1 (DAF9A17830F63F36 Snapmare Driver) / UNDECIDED 0. Strict V2 verify PASS ~50%.
- Harness r4: pin YES; grapple delivers; receiver 'down'; Viper proxy reactions 420/552; climb 21/25;
  still open r4_7 (Viper crouch 171f) + r4_9 (rebound never triggered).
- Full-bank estimate 73,986–84,138 clips; parsed 11,372 (~15%).
- Roster: 936 charIds / 535 named / 401 unnamed / 479 MyGM stars / 673 movesets / 921 profiles /
  225 titantrons / 40 in-hand .mcd / 894 .mcd not located.

Lane 1 deliverables: `lane1-inventory/INVENTORY.md` (this audit's evidence base),
`lane1-inventory/ROLE-MAP.md` (binding table + 451 clips + lane-2 conversion list),
`lane1-inventory/CHECKPOINT.md` (progress log), `lane1-inventory/raw/` (28 files fetched live),
`lane1-inventory/analysis/` (analysis outputs). No files deleted, nothing merged, no PRs opened,
no spending, no sign-ins by this lane.
