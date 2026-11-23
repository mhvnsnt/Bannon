# Bannon fix lane A — THE MATCH ACTUALLY STARTING — LANE RECORD

Date: 2026-11-23. Lane: A-match-start. Staging:
`~/workspace/bannon-playtest-fixes-staging/A-match-start/`
Base engine: `~/workspace/bannon-424-merge-prep/combined-proof/BANNON_v150.html`
(6,622,245 B — anim-live + playability + performance already spliced).
Output: `BANNON_v150.laneA.html` (6,694,926 bytes on disk; the splice
script prints 6,633,669, which is the CHARACTER count — the engine holds
~61 KB of multi-byte UTF-8, so bytes > chars; same for the audit
intermediate, 6,677,123 bytes on disk vs 6,615,929 chars printed).

## 0. What this lane is (and is not)

The defect (browser playtest 2026-11-23 + audit D1/D7/D13/D14): the match
never starts. Entrance ends, both wrestlers float above the mat in frozen
mid-air poses, never come down. No strike lands, no grapple starts. Clock
never starts ("ROUND 1 0:0 ∞" for 5+ minutes). Match logic walks on anyway
— calls a pin while both men stand ~2 m apart and declares a winner while
nobody was ever down. A wrestler lies flat during the entrance while his
state says "walk". The match state never leaves the entrance/frozen state.

Reconciliation (read first, before authoring): the audit fix lane already
authored and proved 35 fixes (187/187) — A1 bell gate, A2 pin/sub ends the
match, F4 stick breakout during entrances. **None of those is re-authored
here.** This lane covers only the remainder:

- (a) Fighters standing ON the mat at fight start — NOT covered by FIXES
  or audit fixes (audit §1 Cause 3 says fix the look AFTER the bell is
  proven; the audit lane authored no foot-snap / modelY fix).
- (b) Pin-initiation guard (D14) — NOT covered. A2 makes pins END the
  match; nothing guarded a pin STARTING or COMPLETING unless the victim
  is actually down.
- (c) Match clock start — verified, NOT fixed. The round-timer mechanism
  was checked and cleared by the audit; the clock exists, it just never
  started because the match never started. No timer fix is authored.

## 1. Defects, causes, fixes

### (a) Fighters floating / misplaced at fight start

- Cause in the code: `startFight()` rebuilds fighters at x=±2.2 and calls
  `startRound()`, but `resetForRound()` — the only place that fully
  re-places fighters standing/facing each other (root y=0, joints snapped
  to `POSE.stance`) — is called only by `nextRound()`, NEVER by
  `startFight()`. There is no fight-start settle in the base code. The
  bell (`BANNON_PHASE.ring()`) only flips `combatPhase` to OFFICIAL and
  dispatches `bannon:bell`; it moves nobody. A man still mid-entrance or
  held behind the curtain stays where the entrance left him.
- Fix: `_frag_LANEA_BELL_SETTLE.js`. Listens for the engine's own
  `bannon:bell` event (dispatched exactly once per match). Settles every
  non-interferer, non-ragdoll fighter to the walkout's own home spot
  (±1.5, z=0), zone RING, zoneY 0, root y=0, state idle, facing his
  opponent — copying `resetForRound`'s positioning lines only, WITHOUT
  its hp/stamina/damage resets (the bell must not heal anyone). Idempotent:
  a man the walkout already released lands on the same spot and stance.
  2.5 s after the bell, any fighter still `_entering` is force-released
  through the engine's own `BANNON_WALKOUT.skip()` → `finish('skip')` →
  `release(f)` chain, then settled directly (covers the SEQ-held man,
  whom skip() cannot reach because he is not in the active walk).
  Announced once, only when a force-release actually happens.
- Which game's real code: Bannon engine code in hand
  (`resetForRound` L10450, `homeSpot` L60581, `POSE.stance` L9862,
  `bannon:bell` L66129, `BANNON_WALKOUT.skip` L60836). NOT 2K26 behaviour
  — see §3 for the exact blocker on a 2K26-grounded version.
- Not done here, deliberately: no clip is played in the settle (idle/walk
  clip wiring is owned by anim-live / clips lanes; the pose is the
  engine's own procedural guard stance). No foot-snap / modelY fix: the
  foot-snap was CHECKED, not changed — `boneByName` is keyed lowercased
  (engine L17903 comment), so the native-pose foot-snap already matches
  Mixamo names; feet 0.10–0.30 m up at idle is the native-pose hold +
  sole offset, a look owned by anim-live/retarget, not a logic defect
  for this lane. A ragdolled body is never settled — physics owns it.

### (b) Pin starts / completes while both men stand apart (D14)

- Cause in the code: `window.startPin` (L19760) sets attacker `pinCover`
  / victim `pinnedDown` unconditionally, then a 20 ms tick counts 1.5 s
  per count. The tick re-checks only the referee's sightline (LoS stall),
  rope break, roll-up expiry and illegal pins — it NEVER re-checks
  distance or shoulder height. `BANNON_PINS.legal()` checks pinfall rules,
  zoneOnly, hp>0, interferers and meter busy — NOT whether the victim's
  body is actually down. So a pin that starts honestly can complete after
  the bodies separate, and a bare `startPin` call can start one while the
  victim stands.
- Fix, two halves:
  1. `_frag_LANEA_PIN_GUARD.js` wraps `window.startPin` OUTSIDE
     `BANNON_PINS`' own wrapper (so a refused pin never reaches the
     catalogue or the meter, and an allowed pin flows through the
     existing legal/pick path untouched). Refuses unless the victim
     `isDown()` (ragdoll / state 'down' / 'pinnedDown') OR his shoulders
     are within 0.15 m of the mat. Refusal announces 'NO FALL — still on
     his feet' and counts in `__laneA.pinRefusals`. A2's 3-count finish
     wiring is not touched.
  2. Splice text edit LANEA-1: a count-integrity stall inside startPin's
     tick, after the complete sightline if/else. Each tick holds the count
     while the victim's shoulders are off the mat or the attacker is more
     than 1.15 m away. First 400 ms are grace (a roll-up's pinnedDown pose
     needs one frame to drop the shoulders). If the fragment is absent the
     typeof guard skips the stall and old behaviour stands.
- The down test is `BANNON_PINS`' own: shoulders within SHOULDER_H =
  0.15 m, read off verlet `V.shL/V.shR` else `worldJoint('shL'/'shR')`,
  and REACH = 1.15 m. Roll-ups pass honestly through the state flag:
  `rollup()` sets `v.state = 'down'` BEFORE calling `startPin`
  (L53684–53692), and `posePinnedDown` drops the shoulders to 0.12 m —
  inside the 0.15 m test. Roll-ups are exempt by design, no special case.
- Safety, verified in the code before authoring: the procedural down /
  pinnedDown poses put `worldJoint` shoulders at ~0.12 m
  (`posePinnedDown` sets shL/shR y=0.12; `worldJoint`'s fallback reads the
  rig J positions), inside the test — a genuinely down body passes, so the
  guard cannot make legitimate pins impossible. A standing body reads
  ~1.34 m (`POSE.stance` shoulders) and fails.
- Which game's real code: Bannon engine code in hand (`BANNON_PINS`
  probe + SHOULDER_H/REACH, `isDown()` L10449, `posePinnedDown` L27902,
  `rollup()` L53684, `startPin` tick L19760). NOT 2K26 behaviour — see §3.

### (c) Match clock start — VERIFIED, no fix authored

- The mechanism: `startRound()` sets `roundTimer` from
  `window.MATCH_RULES.time` ('INF' default → Infinity → '∞' by design;
  finite 60/90/99/180/300 → a 1 s interval) and the interval's ticks are
  held until `window.__officialMatch` turns true at the bell. The audit
  forbids "fixing" the ∞ timer — ∞ is correct for NO LIMIT.
- Proof: headless probe with `MATCH_RULES.time = 90` (see §2): the #timer
  ticks down after the bell. A1 covers the bell; no timer-start fix is
  authored. If the clock had not ticked once the bell rang, a fix would
  have been owed — it did tick.

## 2. Tests — numbers

### Node tests: `test_laneA_fixes.cjs` — 65 passed, 0 failed

- 2 fragment syntax (`node --check`).
- Real `POSE.stance` extracted from the engine (brace-matched): shoulders
  1.34 m, feet 0.05 m.
- Bell settle (REAL fragment code in a vm, fake fighters): settle places
  a man at (-1.5, 0) facing 0, state idle, zone RING, root y 0, joints
  snapped to stance, hp/stamina untouched; skips ragdoll and interferer;
  `settleAll` puts index 0 at -1.5 and index 1 at +1.5 facing π; the bell
  listener settles on `bannon:bell`; the 2.5 s grace path calls
  `BANNON_WALKOUT.skip()` and settles the stuck man.
- Pin guard (REAL fragment code in a vm): standing victim refused;
  down / pinnedDown / ragdoll victims allowed; shoulders 0.12 m without
  the state flag allowed; `shouldersDown` reads verlet V first; grace
  (400 ms) then stall on shoulders-up and on gap > 1.15 m; wrapper refuses
  without calling the wrapped `startPin` and counts the refusal; wrapper
  allows a down victim; no double-wrap.
- Splice/output: all 13 audit markers + both lane A markers exactly once;
  LANEA-1 edit present exactly once; output + twin byte-identical; NO NEW
  unparseable `<script>` blocks vs the pre-splice combined engine
  (309 blocks in output, 1 bad; 294 in base, 1 bad — the same
  BANNON_ENVIRONMENTS block, already unparseable under the naive
  extraction in the base; it is not a splice defect).

### Splice: `splice_laneA_fixes.py` — ALL CHECKS PASSED

- Runs the audit splice in-process on the combined engine (the audit
  script itself is NOT edited or copied): 2 span deletions + 76 edits +
  13 fragments, all passing on the combined engine.
- Asserts all 13 audit markers exactly once; applies the 1 lane A edit
  (anchor exactly once); appends the 2 lane A fragments (markers exactly
  once). Output `BANNON_v150.laneA.html` 6,694,926 bytes on disk + twin.
  Re-running the splice reproduces byte-identical output (md5
  `ed3c46fe28b8c2970bbf6e8a16e55332` before and after the re-run); a
  standalone run of the audit splice alone produces a byte-identical
  audit intermediate (md5 `27617869c1987fc4becec41938bff0c6`), so the
  chain is deterministic.
- One fix found by the tests, not by review: the first LANEA-1 anchor sat
  BETWEEN the sightline `if` and its `else if` — inserting there orphaned
  the `else` and broke the block's syntax (caught by the per-block check:
  309 blocks, 2 bad). The anchor was moved to AFTER the complete
  if/else statement; re-run: 65/65.

### Headless runtime probe: `probe/probe_laneA.cjs` — 10 passed, 0 failed

- Serves the spliced engine locally (Playwright + SwiftShader, procedural
  bodies, vendor mirror), `MATCH_RULES.time = 90`, `startFight()`. Bell
  rang at 137.2 s wall; `sawEntrance: true`, phase OFFICIAL (this run the
  phase poller DID see the entrance — unlike the earlier starved probe2 run).
- (a) Bell-instant snapshot: BANNON (-1.5, 0) zone RING state idle facing
  0 rootY 0; VIPER (1.5, 0) zone RING state idle facing 3.14 rootY 0;
  nobody entering. `__laneA.settled = ["BANNON","VIPER"]`, forced 0 (the
  entrance completed cleanly, so the grace force-release was not needed
  live — it is proven in the Node vm tests only).
- After the bell the fight genuinely runs: later polls show VIPER walking
  / attacking and hp 9000 (he took damage in the live fight).
- (c) Clock: #timer 90 → 86 → 81 → 76 across the post-bell polls. Ticks
  down. No timer fix authored.
- (b) Pin test in-page: `startPin` on a standing victim REFUSED
  (refusals 1, meter never activates, victim stays idle); on a down
  victim ALLOWED (meter active, victim pinnedDown); attacker moved 3 m
  away, 6 s later (past a full 3-count) victim hp still 9000, gameState
  still 'fight' — no finish while separated. Honest nuance: the meter was
  INACTIVE at 6 s, i.e. the pin ended by the AI victim's kickout (needle
  in the zone), not by the stall holding it open indefinitely — the stall's
  direct effect (refTimer held while uncovered) is proven in the Node
  tests; the live probe proves the end-to-end outcome (no phantom finish
  while the bodies are apart).
- Page errors observed during the probe (pre-existing, NOT from this
  lane — see §3 item 7): `ReferenceError: startEntrance is not defined`,
  `SyntaxError: Unexpected token ')'`, one HTTP 404 for a clip/model id.

## 3. Still gated / refused — per item, with the route taken

Owner redirect (2026-11-23 09:21 EST) + owner callout (09:43 EST): nothing
gets labelled missing/gated/blocked without first hunting the already-done
source. Read first: `~/workspace/bannon-clips-all.md` (clips coordinator,
DONE 09:41 EST) and `~/workspace/bannon-decrypt-all/` (inventory,
community pull, CAK unlock). What the hunt found for THIS lane's items:

1. **2K26 match-start / pin state-machine code (would ground (a) and (b)
   in real 2K26 behaviour instead of Bannon engine code) — NOT IN HAND
   anywhere.** The decrypt lane covered the free surface (PWM, SmackTalks,
   Nexus, GitHub) and found no public ready-made fully-decrypted 2K26 dump
   anywhere, no 2K26 executable gameplay source, no grapple/pin/match-start
   state machine. The fixes record says the same (≤1.8% extracted,
   ~0.2% decoded; no 2K26 state-machine code in hand). EXACT BLOCKER:
   file = 2K26 match-flow / pin state-machine code, inside the 15 game
   CAKs (113.9 GiB, SteamDB depot 3717071); what opens it = AuroraForge
   CAK Foundry v1.7.5a (free; Patreon posts live, GitHub release page
   404s from here — see `bannon-decrypt-all/cak-unlock.md`); exact unlock
   step = run the Foundry against the owner's 2K26 install on the
   Windows/VM side (CAK lane's job, standing approvals) and extract the
   match-flow code. Until then the bricks are labelled Bannon engine code,
   not 2K26 behaviour, and they are built only from verified in-hand code.
2. **Idle / walk / run clips for the settle pose — ALREADY DONE, not
   re-authored.** The settle plays no clip by design; the pose is the
   engine's own `POSE.stance`. The clips themselves exist already done:
   VPW2 walk/idle/run/jump retargeted and headless-proved 53/53
   (clips-all §2 Lane D, 23/23 retargeted); the idle clip exists in
   core.json (audit C1). 2K26 walk/run/idle has NO named motion anywhere
   in the 8,167-motion join — 9 unnamed walk/run-shaped candidates are
   already decoded in hand and need a render eye-check (clips lane owns
   it). No clip work was done in this lane.
3. **Plain-strike clips — NOT THIS LANE.** The 9 plainest strikes' banks
   (40129, 40200, 41000, 34100) are in no hand anywhere (clips-all §3) —
   exact blocker already recorded there: get the bank file via CAK
   extraction or a community pack, then one-motion selective decode.
   The fixes lane owns strike wiring; nothing was gated on it here.
4. **Live phone proof — GATED on the merge + deploy, not on this lane.**
   The live build is still the stale 5,614,597 B engine (2026-11-22);
   nothing in this lane is live. Workspace proof is the headless probe
   (§2). Live proof = the bell settle + pin refusal + ticking clock on
   the phone build after the merge job lands this brick and deploys.
5. **Model-height foot-snap — CHECKED, no fix needed.** `boneByName` is
   keyed lowercased, so the native-pose foot-snap already matches Mixamo
   names. Not a defect, not gated.
6. **BANNON_ENVIRONMENTS script block — pre-existing extraction quirk.**
   Fails `node --check` under the test's naive regex extraction in the
   BASE engine too (1 of 294 blocks). It is not a splice defect and it is
   not in this lane's scope; the block runs in the browser (the engine
   boots past it in every probe). Recorded so the next lane doesn't
   re-discover it.
7. **Audit C14 left a dangling export — FLAGGED, not fixed (audit lane's).**
   The probe's page errors include `ReferenceError: startEntrance is not
   defined`. Cause: the audit's C14 span deletion removed the
   `startEntrance`/`updateEntrance` function definitions but left the
   module's `return { startEntrance, updateEntrance, triggerPyro }`
   export referencing them (spliced engine L45479), so that AI-STUDIO
   Entrances IIFE throws at load. It did not break the match in this
   probe (entrances run through WALKOUT/SEQ), but the module is dead at
   load. This lane does not re-author audit fixes — the audit lane should
   delete the two names from the return object (or restore the functions).
   The other probe page errors are the same pre-existing class: the
   `SyntaxError: Unexpected token ')'` (the BANNON_ENVIRONMENTS block,
   item 6) and one HTTP 404 for a clip/model id (pre-existing placeholder
   404s, clips-all §2).

## 4. Splice order + merge notes

- Chain: playability → performance → AUDIT → lane A. `splice_laneA_fixes.py`
  runs the audit splice in-process (import + BASE/OUT override) and then
  applies lane A. It does NOT edit the audit script.
- Lane A markers: `<!-- BANNON LANEA · BELL SETTLE -->`,
  `<!-- BANNON LANEA · PIN GUARD -->`, each exactly once, appended before
  the last `</html>` after the 13 audit blocks.
- The LANEA-1 text edit's anchor is the COMPLETE sightline if/else
  statement in startPin's tick — see §2 for why the anchor must include
  the `else if` line.
- The probe script (`probe/probe_laneA.cjs`) points at the staging output
  by absolute path; the merge lane re-points it at the merged engine.
- Files to push: see `push-LANEA-paths.txt` (NUL-delimited, repo-relative
  under `tools/bricks-2k26/fixes/laneA-match-start/`).
- No pushes, merges, or live-server touches were made by this lane.
  Workspace only.
