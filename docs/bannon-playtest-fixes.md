# Bannon — playtest + in-game audit fixes: record

Date: 2026-11-23. Coordinator: fix coordinator (session 473056d5).
Status: **authored + headless-proven, workspace only — NOT live, NOT in the repo.**
The live build is still stale (5,614,597 B, 2026-11-22 16:49 GMT, sha256 `cb20104b…`).
Done means the owner can open http://132.145.194.139/bannon/BANNON_v150.html and SEE it —
nothing here is done until the merge lands, the build redeploys, and the phone playtest proves it.

## Standing rules applied throughout

- **2K26 first, owner's mechanics on top.** The real 2K26 animation for every move is the base
  layer; the owner's physics/mechanics build on top of it, hand in hand. Never replace the base
  2K26 animation with a stand-in, never skip the base layer.
- **Already-done first (owner 2026-11-23 09:21 EST).** If something doesn't exist in hand, find it
  already done (community, mods, repos, VM, TerraBox, TorBox — free only). Only decode/build from
  scratch when no already-done source exists, and say so per item.
- **No vague gating (owner callout 2026-11-23 09:43 EST).** Nothing is labelled missing/gated/blocked
  without first hunting the already-done source. For anything still not in hand, only an EXACT
  concrete blocker counts: exact file name, where it lives, what opens it, the exact unlock step.
  The spinebuster was there all along; 19 clips sat in the repo since PR #231; the join file was on
  main all along. That pattern is not repeated here.
- **No auto-delivery, ever (owner 2026-11-23 08:28 EST).** A hold lasts until the PLAYER delivers
  via ZONE or the opponent struggles out. The 2.5 s input-gate ceiling stays (it only makes the
  button pressable; it never delivers). A struggle-out brick lands WITH the grapple-deliver brick.
- **The held fighter strikes the carrier (owner 2026-11-23 08:29 EST).** A fighter can only strike
  with a hand that is FREE; the carrier's hands are occupied during a two-handed carry, so the
  carrier cannot strike. Carrier strikes during a carry are NOT in scope.
- **Reconcile first, never re-author.** The staged FIXES bucket (playability + performance) and the
  audit lane's 35 fixes are taken as-is; the playtest lanes cover only what neither bucket covers.
- **Refuse, never fake.** Where a real clip does not exist, the code refuses and says so — never a
  fake clip, never a stand-in presented as the move.

## Base engine + splice order

Base for all lanes: `~/workspace/bannon-424-merge-prep/combined-proof/BANNON_v150.html`
(6,622,245 B, sha256 `0b8a058b…` — anim-live + playability + performance already spliced,
16/16 markers ×1). Full merge-job order: **playability → performance → audit → B → C → D → E → F → A**
(the playtest driver `splice_playtest_all.py` runs audit + corrections + lanes B–A in one process;
see §7). Lanes A and E each re-verified the audit splice on the combined engine independently
(A: 2 spans + 76 edits + 13 fragments; E: same; B: same via `verify_audit_on_combined.py`).

## 1. THE MATCH ACTUALLY STARTING (priority 1)

### 1a. Fighters floating / misplaced at fight start — Lane A
- **Seen:** entrance ends, both men float above the mat in frozen mid-air poses, never come down.
  Clock stuck "ROUND 1 0:0 ∞". Match state never leaves the entrance/frozen state.
- **Cause:** `startFight()` rebuilds fighters at x=±2.2 and calls `startRound()`, but
  `resetForRound()` — the only place that fully re-places fighters standing/facing each other
  (root y=0, joints snapped to `POSE.stance`) — is called only by `nextRound()`, NEVER by
  `startFight()`. The bell only flips `combatPhase` to OFFICIAL and dispatches `bannon:bell`;
  it moves nobody.
- **Fix (Lane A, `_frag_LANEA_BELL_SETTLE.js`):** listens for the engine's own `bannon:bell`
  event (once per match); settles every non-interferer, non-ragdoll fighter to the walkout's own
  home spot (±1.5, z=0), zone RING, root y=0, state idle, facing his opponent — copying
  `resetForRound`'s positioning lines only, WITHOUT its hp/stamina resets (the bell must not
  heal anyone). 2.5 s after the bell, any fighter still `_entering` is force-released through
  `BANNON_WALKOUT.skip()` → `finish('skip')` → `release(f)`, then settled (covers the SEQ-held
  man, whom skip() cannot reach). Announced once, only when a force-release actually happens.
- **Real code:** Bannon engine code in hand (`resetForRound`, `homeSpot`, `POSE.stance`,
  `bannon:bell`, `BANNON_WALKOUT.skip`). NOT 2K26 behaviour — 2K26 match-start code is not in
  hand (exact blocker G1 in §11).
- **Proof:** node `test_laneA_fixes.cjs` 65/65; headless probe 10/10 (bell rang; both men at
  (±1.5, 0) idle on the mat at the bell instant; clock 90 → 86 → 81 → 76 after the bell).

### 1b. Bell never rings / stray reset kills an active match — Audit A1
- **Cause:** `BANNON_PHASE` poll reset an ACTIVE match on a stray `gameState` read, and a
  running entrance never rang the bell.
- **Fix (audit `_frag_AUDIT_A1_BELL.js`):** reset branch needs 3 consecutive ticks (300 ms);
  running entrances ring by the 60 s ceiling; `breakout()` announces instead of silently
  returning false; a 500 ms watchdog announces once when `gameState==='fight'` with combat
  phase `NONE` for >10 s. The watchdog announces; it never auto-rings and never auto-starts.
- **Real code:** engine code in hand. Proof: 10 pure checks. Audit test total 187/187.

### 1c. Pin/sub never ends the match — Audit A2 (see also 3c)
- **Cause:** pin 3-counts and tapouts never called `declareWinner`; a fallen fighter could
  regenerate back up.
- **Fix (audit `_frag_AUDIT_A2_FALLS.js`):** `__bannonFallFinish` (1.6 s deferral, sets
  `victim._fallen=true` immediately, clears `_koTriggered`, calls `declareWinner`), wired at
  the pin 3-count, the PIN-type 3-count, the SUBMISSION-match tapout, and any-match tapout
  (only when `subTapped` — a 4.4 s clock expiry with no tap is just damage). `regen` skips
  `_fallen` fighters; `resetForRound` clears `_fallen`.
- **Real code:** engine code in hand. Proof: 14 checks (6 pure + 8 runtime).
- **Owner question (flagged, not decided):** the finish route itself — authored per the
  in-file MATCHRULES comment ("Falls, submissions and count-outs finish matches — not the
  meter"), flagged for confirmation.

### 1d. Pin starts/completes while both men stand apart — Lane A
- **Seen (audit D14):** match logic calls a pin while both stand ~2 m apart and declares VIPER
  winner while nobody was ever down.
- **Cause:** `window.startPin` sets attacker `pinCover` / victim `pinnedDown` unconditionally;
  the 20 ms tick re-checks only the referee's sightline, rope break, roll-up expiry and illegal
  pins — it NEVER re-checks distance or shoulder height. `BANNON_PINS.legal()` checks pinfall
  rules, zone, hp, interferers and meter — NOT whether the victim's body is actually down.
- **Fix (Lane A, `_frag_LANEA_PIN_GUARD.js` + splice edit LANEA-1):** wraps `window.startPin`
  OUTSIDE `BANNON_PINS`' own wrapper (a refused pin never reaches the catalogue or the meter).
  Refuses unless the victim `isDown()` (ragdoll / state 'down' / 'pinnedDown') OR his shoulders
  are within 0.15 m of the mat (BANNON_PINS' own SHOULDER_H test, read off verlet `V.shL/V.shR`
  else `worldJoint('shL'/'shR')`). Refusal announces 'NO FALL — still on his feet'. LANEA-1
  stalls the count each tick while the victim's shoulders are off the mat or the attacker is
  more than 1.15 m away (REACH); first 400 ms are grace (a roll-up's pose needs one frame to
  drop the shoulders). Roll-ups pass honestly (`rollup()` sets `v.state='down'` before
  `startPin`; `posePinnedDown` drops shoulders to 0.12 m). A2's 3-count finish wiring untouched.
- **Real code:** Bannon engine code in hand (`BANNON_PINS`, `isDown()`, `posePinnedDown`,
  `rollup()`, `startPin` tick). NOT 2K26 behaviour (exact blocker G1 in §11).
- **Proof:** 65/65 node tests; headless probe: `startPin` on a standing victim REFUSED (meter
  never activates); on a down victim ALLOWED; attacker moved 3 m away — 6 s later (past a full
  3-count) victim hp still 9000, gameState still 'fight' — no phantom finish while apart.

### 1e. PLAY AS P2 drives fighter 1 — Audit A5
- **Cause:** 9 input sites hardcoded `const p = fighters[0]`.
- **Fix (audit `_frag_AUDIT_A5_INPUT.js`):** `__playerFighter()` — first fighter with
  `isPlayer`, else NULL (never falls back to `fighters[0]` in AI-vs-AI). Retargeted
  `readPlayerInput`, `performTaunt`, `playerAttack`, keydown `v`, `getZoneContext`,
  `updateGrapHUD`, finisher flash, ZONE `fire()`, `callTagPartner`, plus the reversal ticker
  and both reversal buttons. All call sites already `if (!p) return;`, so NULL is safe.
- **Real code:** engine code in hand. Proof: 7 checks (5 pure + 2 runtime).

### 1f. "Soon" match types start matches that cannot work — Audit A6
- **Cause:** LADDER, CASKET, INFERNO have STIPS entries (BANNON_BREAK made them real) but
  `live:false` was never flipped; other types have no engine at all.
- **Fix:** LADDER/CASKET/INFERNO flipped `live:true`; `csStart` refuses `live:false` types
  with a clear on-screen message and stays on select.
- **Owner question (flagged, not decided):** hide/disable the five remaining `live:false`
  types (TAG, GAUNTLET, IQUIT, STRETCHER, KOTP) vs keep "(soon)". Authored default keeps
  "(soon)" + refusal.

### 1g. Clock start — VERIFIED, no fix authored (Lane A)
- The mechanism: `startRound()` sets `roundTimer` from `MATCH_RULES.time` ('INF' → Infinity →
  '∞' by design; finite 60/90/99/180/300 → a 1 s interval); ticks are held until
  `__officialMatch` turns true at the bell. The audit forbids "fixing" the ∞ timer — ∞ is
  correct for NO LIMIT. Headless probe with `MATCH_RULES.time = 90`: the timer ticks down
  after the bell (90 → 86 → 81 → 76). The clock exists; it just never started because the
  match never started. No timer fix authored.

## 2. REAL CLIPS IN THE MATCH (priority 2)

### 2a. registerAll() never called at match load — Lane B
- **Seen (audit D15):** live build has ZERO animation clips and no mixer (`ANIM_LIB` length 0);
  every pose is procedural. The anim-live wire registers 0/27 in a real page load — clip files
  404, `registerAll()` never called at match load.
- **Cause:** the anim-live shim defines `registerAll()` but nothing calls it at match load.
- **Already staged (reconciled, not re-authored):** the FIXES strike-clips brick
  (`_frag_BANNON_ANIM_LIVE_STRIKE_CLIPS.js`, ANIM_LIVE v1.1) ALREADY wraps `window.startFight`
  (retries up to 80×250 ms) and calls `live.registerAll()` + `registerStrikeClips()` at match
  load; its `install()` auto-runs at brick load.
- **Fix (Lane B, `_frag_BANNON_CLIPS_MATCH_LOAD.js` v1.1.0):** an independent second hook
  (`hookMatchLoad`, idempotent, coexists with the strike-clips hook): wraps `startFight`, sets
  `useAnimBridge=true` on both fresh fighters, then calls `registerAll()` +
  `registerStrikeClips()` (if present) + `registerPlainStrikes()`. Fire-and-forget; failures
  are recorded, never fatal. `registerAll` now registers **35/35** decoded moves (27 mod + 8 new).
- **Real code:** the anim-live kit's own `registerAll()` + `buildThreeClip` path (2K26 AnimIT
  clips through `BANNON_CLIPS2K26`).
- **Proof:** workspace + repo tests **186/186** each (byte-identical splice output, sha256
  `ff1580ae…`, 6,723,718 B). Deploy spec `DEPLOY_VERIFY_CLIPS.md` checks file SIZE, not just
  existence, and verifies live bytes.
- **Reconciliation note:** lane B's live probe found all 82 manifest hashes missing from the
  tree return HTTP 200 on the live server already; the clips record says 137 mod clips 404
  because the repo holds 2-byte placeholders. Both can be true: the live server may hold real
  files from an earlier deploy while the repo holds placeholders. The merge job verifies REAL
  files post-deploy by size either way (workflow step, §7).

### 2b. Animation bridge off by default — Lane B
- **Cause:** `useAnimBridge` is only set by the Brick-53 UI toggle; the `Fighter` constructor
  never sets it, so the setState bridge (idle→IDLE, walk→WALK, run→RUN, looped) never runs.
- **Fix:** `installBridgeDefault()` sets `Fighter.prototype.useAnimBridge = true`, so every
  fighter spawned anywhere has the bridge on. Per-instance values still shadow it, so the
  Brick-53 UI toggle keeps working.
- **Real code:** the engine's own Brick-53 setState bridge; this lane only turns it on.

### 2c. No idle/walk/run clip ever played — Lane B
- **Cause:** stance is a hand-written procedural guard pose. A real IDLE clip sits baked in the
  live clip file (`assets/moves/clips/core.json`, IDLE, dur 4 s, 24 keys, 19 pose joints) but is
  mapped to no move and never called.
- **Fix:** `installIdleDrive()` wraps `Fighter.prototype.updateProcedural` (call original, then
  drive when `state==='idle'`): `studioApplyClipPose(this, STUDIO.clips.IDLE, phase, 1)` with
  phase looping at the clip's own rate and explicit weight 1 (the default `clipFadeWeight` is 0
  at phase 0 and 1 — it would zero the pose at every loop seam). If IDLE is absent, one refusal
  is recorded and the procedural guard stands — never a fake idle. Deliberately NO second
  ANIM_LIB IDLE entry (one authority for idle, no double-drive).
- **Real code:** the engine's studio path (`STUDIO.clips.IDLE` + `studioApplyClipPose`).
- **Still refused:** named 2K26 walk/run/idle — no named motion exists in the 8,167-motion join
  (exact unlocks in §8). The locomotion brick stays a refusing skeleton.

### 2d. Chop plays COMBO_PUNCH, not a chop clip — Lane B
- **Cause:** the combat map maps KNIFE-EDGE CHOP → COMBO_PUNCH (score 7, weak match). The real
  chop is 2K26 motion 4662 'Reach - Chop', hash `17926A6CD2694320`, 138f @60 — the ONLY 2K26
  clip proven live in a match. The strike-clips brick already plays it as STRIKE_CHOP through
  the mixer, but the studio layer still plays COMBO_PUNCH underneath it.
- **Fix:** `installChopOverride()` wraps `window.__resolveMoveClip` (the outermost wrapper):
  a KNIFE-EDGE CHOP* move returns null (no studio capture) while STRIKE_CHOP is registered in
  `ANIM_LIB`. The player's own equipped clip still wins; if STRIKE_CHOP is not registered, the
  original COMBO_PUNCH mapping stands as the degraded fallback, recorded.
- **Real code:** 2K26 motion 4662, already-done from the repo (PR #231, Lane H staged file).
- **Proof:** tested against the REAL registration (J0–J5): registered → null; removed →
  COMBO_PUNCH; re-register → null; non-chop passthrough; equipped clip wins.

### 2e. Spinebuster has no real clip — Lane B (the headline find)
- **Cause:** the grapple-deliver brick's `GRAPPLE_CLIP_MAP` deliberately had NO SPINEBUSTER entry
  ("no 2K26 spinebuster move id exists in the seam — decode gated"), and the seam had no
  spinebuster move.
- **Fix:** spinebuster-4 (motion 50179) added to the seam with its FK-evidenced receiver, and
  `GRAPPLE_CLIP_MAP.SPINEBUSTER = 'spinebuster-4'` set on the live object. Delivery unchanged:
  ZONE → `grappleDeliver`, hold ends only on ZONE or a struggle-out — NO auto-delivery, ever.
- **Real code (ALREADY-DONE, Lane E selective decode):** attacker `5A7CD27FB559D1AE` +
  receiver `A552E676C224761D`, both 313f @60, 73 tracks. Receiver FK-evidenced by the same
  `fk_paired.py` method that reproduces the CDG2 receiver numbers exactly: starts standing
  (hips 1.02 m), ends flat (0.12 m), hips below 30 cm 58.8% of frames, spine horizontal 61.7%;
  slot solve apex f100 (1.62 m), impact f126 (6.5 m/s down, hips 0.52 m), static slot
  (+0.184, +0.279) m, vertical gap −0.09 m.
- **Proof:** `fire('spinebuster-4')` plays attacker AND receiver; `mapFor('SPINEBUSTER')`
  resolves to the paired clip; a spinebuster hold delivered by `grappleDeliver` fires the real
  pair; the original state/damage path still runs untouched.
- **Correction to the old label:** the spinebuster was never "missing" — it was decoded in the
  selective-decode batch and staged by Lane G; the seam just never had the entry.

### 2f. Plain strikes play procedural poses — Lane B
- **Cause:** the six plain 2K26 strikes were never wired; STRIKE_MAP moves play the procedural
  pose + strike-window brick.
- **Fix:** `registerPlainStrikes()` builds each clip through the same `buildThreeClip` path as
  the mod moves, slices the five long ones to their contact windows (jab plays whole), registers
  them under PLAIN_ keys, and wires `startAttack`. Nine STRIKE_MAP moves wired: FIRE JAB +
  PISTON JAB → PLAIN_JAB; LEO CROSS → PLAIN_CROSS; BODY HOOK → PLAIN_HOOK; LEAD UPPERCUT +
  RIGHT RIP → PLAIN_UPPERCUT; BODY KICK + HEAD KICK → PLAIN_ROUNDHOUSE; LOW KICK →
  PLAIN_LOW_KICK. The other fourteen STRIKE_MAP moves stay procedural + strike-window (exact
  names only — never a cross for a superman punch).
- **Real code (ALREADY-DONE, Lane E selective decode):** Quick Jab 40034 `78A4A478D2DD68C5`
  (63f, 1.05 s, 73tr); Right Cross 40046 `4737C7AEEEB58580` (241f, 73tr); Boxing Hook 1 40001
  `F8E5900799971CA1` (183f, 73tr); European Uppercut 6 50038 `CFBABD152FBEA651` (291f, 73tr);
  Roundhouse Kick 12 40031 `3C1904FF764EAE3A` (211f, 73tr); Repeating Low Kick 50449
  `9BAA413880789C42` (396f, 26tr). All q-dev ≤ 3.3e-16, finite.
- **Contact windows (measured, not guessed):** contact = the angular-speed peak NEAREST the
  max-deviation frame (the two signals agree within ~10f); window = [contact−12f, contact+24f]
  (0.2 s wind-up + 0.4 s follow-through = 36f = 0.60 s @60). Jab f23 whole clip; Cross f34
  [22,58]; Hook f50 [38,74]; Uppercut f31 [19,55]; Roundhouse f40 [28,64]; Low Kick f64 (kick #1)
  [52,88]. The hit still lands on engine timing (strike-window brick, 75/75 at sdt 0.090); the
  sliced clip is the visual layer. The 12f pre-contact offset is the tuning knob if fist and
  hit don't read together on the phone.
- **26-track wiring — ANSWERED by measurement:** a 26-track clip is the FULL core skeleton minus
  fingers (hips, spine1/2, chest, neck, head, clavicles, shoulders, elbows, wrists, legs, knees,
  feet, toes + vector/J_Root/J_anim_origin). Missing vs 73-track: 44 finger tracks + helpers.
  `buildThreeClip()` iterates the bones present, so a 26-track clip builds and plays; fingers
  stay in guard/bind pose (invisible at match distance). Proven: Low Kick builds (47 tracks),
  `fire('powerbomb-16')` plays the 26-track attacker. Chokeslam 1's blocker is ONLY its receiver
  evidence, not its track count.

### 2g. Chokeslam / Powerbomb / Double Chokeslam / Powerbomb 16 attackers unwired — Lane B
- **Fix:** seven attacker-only seam moves (no receivers, no grapple-map entries): chokeslam-1/2/4
  + powerbomb-3/9 (Lane E) + double-chokeslam-2 + powerbomb-16 (Lane H, already-done, repo
  PR #231). `resolve(..., {needReceiver:true})` refuses each with `no FK-evidenced receiver`,
  so the shim retries solo; `resolve(...)` solo returns the attacker.
- **Real code (ALREADY-DONE):** chokeslam-1 `EFBEF3154604A164` (381f, 26tr), chokeslam-2
  `227EDA005FAB61C7` (369f, 73tr), chokeslam-4 `4535B29607195F35` (389f, 73tr), powerbomb-3
  `3F0EEAFDFD146E5E` (411f, 73tr), powerbomb-9 `3EBCC199B04DB5C6` (465f, 73tr);
  double-chokeslam-2 `A9338FF6FCF11BD4` (471f, 73tr, hips 1.06→0.99 m, stays up, root travel
  2.515 m); powerbomb-16 `2EC4C90934E7E5D5` (530f, 26tr, hips 1.03→0.99 m). Powerbomb 9: only
  the 465f pair lands as the move; the 8 segment variants stay out. Powerbomb 16: only the 530f
  attacker lands; the 491f attacker `2EA6540934CE2177` is NOT wired (its 491f pair clip
  `CD97AA118A223764` is UNCLASSIFIED — ends standing, not a receiver).
- **Correction to the old label:** Double Chokeslam 2 / Powerbomb 16 were never "not decoded
  anywhere" — their banks (`MotionArea_01000_01300.clips`, `MotionArea_11750_11800.clips`) were
  decoded back in PR #231 from `bakedfile01`; the clips sat in the repo the whole time and were
  never in the sandbox.

## 3. STRIKES AND GRAPPLES LANDING (priority 3)

Built on the FIXES bucket (reconciled, not re-authored). The fixes lane's 6 playability bricks:

| Brick | Bug it fixes | Proof |
|---|---|---|
| Grapple-deliver v1.1.0 | ZONE called `_releaseSlam()` (silent no-op); delivery never touched the animation wire | ZONE-fire in carried state calls `grappleDeliver('signature', 0)`; NO auto-advance, NO auto-deliver (owner rule — hold ends only on ZONE or struggle-out); clip wire plays attacker AND receiver for `coup-de-grace-2` |
| Touch-deliver v1.1.1 | `stepLift` rewrote `_liftMinT` every frame (gate never opens); no wall-clock ceiling; lift-time press swallowed, no buffer, no feedback | Buffered press stored + feedback, never auto-fired; gate opens in ALL lift cases A–G; 2.5 s ceiling opens the BUTTON only (never delivers); sawtooth fix — `_liftMinT` stays 0 once it hits 0 |
| Strike-window | Hit registered only inside a containment window — stepped over between frames at the owner's frame rate | Real `poseAttack` at sdt = 0.090, all 25 STRIKE_MAP moves: baseline **36/75**, fixed **75/75**, one fire per contact |
| Strike-clips / ANIM_LIVE v1.1 | No decoded 2K26 clip ever played for a button strike; `registerAll()`/`fire()` had zero callers | 8 stock strike clips registered by manifest hash, wired to corner/running/apron/grounded branches, registered at match load; 25 plain strikes stay procedural — never a chop for a jab |
| Locomotion (skeleton, on purpose) | No walk cycle — scalar integrator + frozen guard pose + oscillator feet | Root-motion math proven on the real powerbomb clip (0.3787 m travel, no skate); scan rejects powerbomb (6.78 s), `F3C1559342931F79` by hash, `GEN_` by name; with no resident loco clip it refuses gracefully |
| Struggle-out (lands WITH brick 1) | Held fighter had no way to fight out of a carry; AI victim could never break out in a non-Rapier session; victim mash dealt no HP damage | F1 victim mash is a real registerHit elbow/knee + strain; F2 passive accrual breaks the hold (frame 51); F3 AI victim breaks out on its own (~2.48 s, 7 struggle hits); F4 carrier cannot strike (hands occupied) — a face-button press delivers a move instead |

Playability tests: **111/111** (main) + lane-1 repro 31/31 + flipped lane-1 14/14 + lift harness 8/8.
Owner corrections applied in the FIXES bucket: auto-deliver + auto-advance STRIPPED from
grapple-deliver (whole `installUpdateWrap` removed); the 2.5 s ceiling stays (button only);
struggle-out added as Brick 6. The forklift carry is preserved in bricks 1–2 (delivery fires
FROM the carried state; `craneLift`/`craneTwist`, `grappleVariant`, `_releaseSlam` steering,
carry-walk untouched). The AI path (`poseGrab`) still auto-delivers — the AI is not changed;
only the player mirror is gone.

### 3a. AI never pins/subs — Audit A16
- **Cause:** AI had no pin/sub attempt logic at all.
- **Fix (audit `_frag_AUDIT_A6_AI.js`):** wraps `Fighter.prototype.updateAI`: after the original
  runs, if this AI fighter is standing, the opponent is down, within 1.1 m, and the per-fighter
  8 s cooldown has expired, it attempts a pin (or a submission when the opponent's HP is high
  but stamina is low) through the existing `startPin` / `_v77StartSubmission` entry points. No
  new minigame code, no faked outcomes.
- **Real code:** engine code in hand. Proof: 10 checks (8 pure + 2 runtime).

### 3b. Pause freezes the pin/sub minigames — Audit A3
- **Fix:** both ticks get a pause guard that also freezes the clock bases. Sub tick: on pause,
  `_subLastT` frozen and `_subT0` advanced 20 ms per paused tick so the 4.4 s hold clock does
  not advance. Pin tick: on pause, `_pinLastT` frozen so the first tick after resume does not
  jump the count by up to 100 ms. The needle does not move and no torque is applied while paused.

### 3c. Quit-after-KO — Audit A4
- **Fix:** one-line guard in `declareWinner`: return early when `gameState==='menu'`. Covers
  every deferred KO site (~1.6 s setTimeouts) plus the A2 fall finishes at once.

### 3d. Silent failures get an answer — Audit A13
- **Fix (audit `_frag_AUDIT_A13_FEEDBACK.js`):** wraps `window.__tryReversal` (a mistimed
  reversal announces "REVERSAL MISTIMED") and `Fighter.prototype.startGrab` (a failed grab
  announces the reason: TOO FAR TO GRAB / OPPONENT IS DOWN / OPPONENT IS INVULNERABLE /
  ALREADY GRABBED / BLOCKED — RUNNER SPRAWLS / CANNOT GRAB NOW). Player fighter only, so AI
  misses stay silent. No timing, window, or range changes. Proof: 14 checks.

### 3e. Sub hint + leak + double-fire — Audit A14
- **Fix:** hint text corrected to timing wording ("TIME IT — TAP ZONE WHEN THE NEEDLE IS IN THE
  GREEN"); the resolved path (tapout / 4.4 s clock) now calls `meter._cleanEscape()` (it leaked
  the escape listeners); the escape path uses `_cleanEscape()` instead of removing mousedown
  only (touchstart + keydown leaked); `fire()` returns early when a sub/pin meter is active, so
  a ZONE tap cannot fall through to `zoneAction()` (ring exit / climb) mid-minigame.

### 3f. Finisher button honesty — Audit A12
- **Fix (audit `_frag_AUDIT_A12_FINISHER.js`):** the ★ button's `.lbl-sub` updates ~4×/s:
  "FINISHER READY" (gold) when momentum ≥100 or a finisher is banked, else "FINISHER — HOLD MOD".
  Label only — no behaviour change to the strike itself. Proof: 4 pure checks.

### 3g. LB tag / weapon throw — Audit A8, A15
- **A8:** `callTagPartner` now refuses unless `MATCH_SETUP.matchType==='TAG'`, with a clear
  announce ("TAG MATCHES ARE NOT IN THE GAME YET"). TAG has no engine yet, so it refuses always
  today; the gate lifts automatically when TAG goes live.
- **A15:** the LB `fire()` handler: MOD+LB with a weapon in hand calls `__weaponThrow()` instead
  of toggle (keyboard already has T). Gated on `heldBtns['mod']` and `__weaponCtx()==='drop'`.

### 3h. Taunt fallback — Audit A18
- **Fix (audit `_frag_AUDIT_A18_TAUNT.js`):** when a pure taunt runs and no clip is resident
  (`BANNON_TAUNTS.begin` returns false — measured: none of the 19 taunt clips resident after a
  full match), a PROCEDURAL pose (arms-wide flex, 0.8 s, 3 keyframes over the 11 J11 joints)
  plays through the engine's own `studioApplyClipPose`, in the engine's own `{keys,dur}` pose
  format. No clip is faked: the real clip is still fetched for next time by `begin()` itself,
  and when the real clip IS resident it plays and this fragment does nothing. Proof: 13 checks.
- **Route:** code IN HAND; real taunt clips owned by Lane H / clips coordinator.

### 3i. Pause menu double-wire — Audit A7
- **Fix:** deleted the two dead first-binding `_wire` lines (`btnPauseMoves` → `openCreator`,
  `btnPauseTune` → `openTuneLab`). Those buttons moved to the main-menu hub; the second binding
  opens the real panels and is kept.

## 4. LOCOMOTION AND FEET (priority 4)

### 4a. Skeleton driven by real rotation retargeting, pelvis included — Lane C
- **Seen (audit D5/D6/D7):** VIPER's walk bends him double, head at his knees; feet float; a
  wrestler lies flat while his state says "walk".
- **Cause:** `toBannonClipFixed` does NO rotation retargeting at all — it outputs joint POSITIONS
  only (19 joints incl. pelvis position) + a separate `rootMotion` array. Rotation copy lives in
  the shim (`buildThreeClip`: D-conjugated quaternion tracks bound to `J_*` names, played through
  the THREE mixer). The aim-only retarget map is partial — 19 bone segments, `J_Hips` has NO
  entry in either map (pelvis never rotated, only the container's position follows the procedural
  pelvis), spine rows skip a segment each (`J_Spine1` pelvis→spineMid, `J_Spine2` spineLow→chest,
  `J_Chest` also spineMid→chest), damped 0.4/0.3 slerp per frame toward an aim direction.
- **Fix (Lane C, `_frag_BANNON_SKELETON_FIX.js`, splice E1 + brick):**
  - Primary driver = clip rotations on BOTH paths. Mixer path: already rotation copy — verified,
    not re-authored (real shim builds CDG2 → 135 tracks, all 18 retarget joints have
    `.quaternion` tracks, `J_Hips.quaternion` included). Studio path: the clip block already
    applies `clipBones` as `rest * clip` / absolute copy — it was dead on 2K only because the
    tracks never resolved (see 4b). New `toBannonClipBones()` emits the same real rotations for
    a decoded 2K26 clip — D-conjugated absolute local Euler per joint, sampled as studio-format
    keys — for the STUDIO path when a 2K26 clip needs to drive it (mark `clipAbs=true`, copy not
    `rest*clip`).
  - Aim retarget is now fallback-only, with fixed rows: `BONE_MAP_EXACT`: `J_Spine1`
    pelvis→**spineLow**, `J_Spine2` spineLow→**spineMid**, `J_Chest` spineMid→chest (unchanged);
    new `J_Hips` row (`J_Hips`/`mixamorigHips`/`Hips`, pelvis→spineLow), marked spine-like
    (`isLimb=false`) at bind so it keeps the 88° spine clamp, not the 170° limb clamp.
- **Real code:** the rotations are 2K26's own decoded clip data (quaternion tracks from the
  `.clips` banks, via the demo's D-conjugation) and the engine's own clip block / mixer.
  **[INFERRED]: 2K26's own in-engine retarget path is NOT in hand** — no 2K26 executable gameplay
  source or decompilation exists anywhere public. The FK math here is Bannon's own, proven against
  the demo's bone probes to <0.01 m. It is NOT presented as 2K26's own code.
- **Proof:** 74/74 headless (J_Hips rotation tracks the clip in a strike: angle 0.102 at phase
  0.25 → 0.548 at 0.75; `toBannonClipBones` on CDG2 attacker 346f and spinebuster pair 313f:
  18 joints, 24 keys, all Euler finite). Splice output 6,649,643 B, sha256 `db5f8678…`; rerun
  reproduces that sha; in-place repo-variant run is a byte-identical no-op.

### 4b. Mixamo↔J_ name map + clip authority until the state changes — Lane C
- **Seen (audit D2):** no strike is ever seen landing; a jab from range does nothing; the
  strike's first/last ~12–18% is procedural guard.
- **Cause:** `__boneOf` normalises both sides but no alias connects them (`mixamorigLeftArm` →
  `leftarm`, `J_Shoulder_L` → `shoulderl`). All 52 baked bone tracks per key resolve to nothing
  on 2K GLBs. Authority is time-boxed: `_clipDriveAt` + 120 ms, so at the owner's <1 FPS the
  frame gap alone exceeds the window and the clip dies between two consecutive driven frames.
  `clipFadeWeight` is 0 at phase 0 and 1 (ease in 12%, out 18%).
- **Fix:**
  - **Alias map** (`MIXAMO_J_ALIAS`, 22 entries, derived from `BONE_MAP_EXACT` + `MOCAP_BONE_MAP`
    already in the engine — no invented names). Fills missing keys both directions, never
    overwrites a bone the model owns. Already-bound models get their index rebuilt and their
    `__boneMemo` (which caches the misses) dropped. Measured on a stub 2K GLB (all 166 joints
    from `clip-joint-hashes.json`): **22 of 52 Mixamo tracks resolve (was 0)**; the 30 that still
    miss are all finger tracks (5 × 3 × 2 hands) — the 28-joint rig genuinely has no finger
    bones, so that is full coverage of the skeleton actually shipped. `J_` names still resolve
    directly; a Mixamo model queried with `J_` names resolves the other way too.
  - **State-based authority** (`__clipDriving(f)`): true while the fighter's state is unchanged
    since the last drive, with a backstop of the clip's remaining time + 500 ms (a stalled state
    machine must not freeze the body on a dead clip; a foreign stamp with no backstop gets
    last-stamp + 2000 ms). The six read sites (spring half-life ×2, dispatch gate, poseGuard
    gate, model pelvis-follow, pose crossfade) now call the helper, each with the old 120 ms /
    60 ms rule as fallback if the brick is absent. The 12 ms higher-layer gate is DELIBERATELY
    untouched — a same-frame dedup gate, not clip authority. `playAnimClip` is also wrapped so
    mixer clips stamp the same authority (one-shot: clip end + 500 ms; loop: until state change).
  - **Fade kept, floored:** weight never drops below 0.35 while the clip is mid-play (phase
    strictly inside (0,1)); phase 0 and 1 are still 0. Measured: phase 0.95 weight 0.350 (old
    fade 0.189); mid-clip still 1.0; phase 0 still 0. `window.CLIP_FADE_FLOOR` tunes it.
- **Real code:** the 52 tracks are the baked clips' own Mixamo rotations; the authority rule is
  the engine's own `_clipDriveAt` mechanism with the time-box replaced by the state the engine
  itself already tracks. The 120 ms window was never a 2K26 value — it was a Bannon assumption
  that only holds at 60 FPS.
- **Proof:** authority survives a 5 s frame gap in the same state; ends the moment the state
  changes; mixer stamp (one-shot + loop) proven.

### 4c. Never hold bind pose as stance; +π yaw correction — Lane C
- **Seen (audit D7 + arms-out statue look):** calm-state non-2K skinned GLBs stand in bind pose,
  arms out, no guard, no breathing; canon models can show their back to the opponent.
- **Cause:** `_nativePose` holds the bind pose for every skinned non-2K GLB in a calm state;
  `yawOffset` is never assigned anywhere (one use site, zero assignments) although the comment
  says the canon batch authors its neutral front on −X and needs +π.
- **Fix:**
  - Bind-pose hold is opt-in only (splice E8): `_nativePose` now requires
    `window.GLB_NATIVE_POSE===true` (was `!==false`). Calm states run the retarget (guard pose)
    for every skinned GLB, 2K or not. 2K models never hold (a 2K bind is a T-pose), as before.
    `GLB_NATIVE_POSE=true` restores the hold.
  - Yaw measured at bind (wrap of `window._bindFighterGltf`): the model's authored front is
    MEASURED from its jaw + toe bones (world positions at bind, before any rotation is applied)
    and corrected onto the engine's assumed forward (+X): `yawOffset = atan2(front.z, front.x)`.
    A canon-batch model (front −X) measures +π, exactly as the engine comment always said; a
    +X-front model measures 0 (no-op). A canon-batch basename list (from
    `assets/models/CANON_MODELS.md`, Bucket E) is the fallback ONLY when a model has no jaw/toe
    bones to measure. `window.BANNON_YAW_DETECT=false` restores the old behaviour.
- **Real code:** the front direction is read off the model's own bones (2K rig: jaw forward of
  head, toes forward of feet — the same facts the 2K rig adapter already uses). The +π for the
  canon batch is the engine's own stated correction, now applied.
- **Proof:** −X-front 2K model → yawOffset 3.142; +X-front → 0; −Z-front → −π/2.

### 4d. Root motion applied — Lane D
- **Seen (audit C6, D3, D6):** a travelling clip plays in place while its feet cycle — feet
  slide, the fighter never moves.
- **Cause:** `toBannonClipFixed` computes a `rootMotion` array (Bannon space, metres, frame-0
  relative) and returns it — and nothing ever reads it. The anim-live shim explicitly skips the
  `J_Root` position track ("root motion = group") and then never moves the group. No code path
  writes `this.x` / `this.z` from a clip; translation comes only from knockback, AI `move2D`,
  the attack lunge, and `ADVANCE`.
- **Fix (Lane D, `_frag_BANNON_ROOTMOTION_FIX.js`):** wraps `Fighter.playAnimClip` (attaches the
  clip's J_Root track, resolved from the raw record via the clips brick, cached by hash) and
  wraps `Fighter.update` (advances the clip phase and applies the J_Root delta to `this.x` /
  `this.z` each frame, rotated by facing). Per-frame delta clamped to 0.06 m so bad data can
  never teleport a fighter. Root motion stops dead at the clip's end. Yields to the locomotion
  skeleton for walk/run/idle clips (never applied twice).
- **Real code:** the J_Root track of real decoded 2K26 clips, converted exactly the way
  `toBannonClipFixed` converts it (same lines, reproduced per-frame-identically — max diff 0.0).
  The J_Root hash (`1F4DA262FC146772`) and J_Hips hash (`F4043B2D54A71FC8`) are constants from
  `clip-joint-hashes.json`. No skeleton ref needed (`skeleton_ref_26.json` is NOT deployed in
  the repo — a resolver that required it would fail closed at runtime).
- **Numbers (real clips):** powerbomb `1145318C3C435AC2` (motion 55252, 407f) travels **0.3787 m**;
  spinebuster-4 attacker `5A7CD27FB559D1AE` (motion 50179, 313f) travels **0.4407 m**; quick jab
  `78A4A478D2DD68C5` (motion 40034, 63f) travels **0.2666 m**. A full clip moves the fighter by
  exactly that distance; facing π/2 rotates the travel; a 1 m jump in one frame is clamped to
  0.06 m.
- **Proof:** 74/74 headless (root-motion math cross-checked frame-by-frame against the engine's
  own `toBannonClipFixed`, max difference exactly 0.0). Splice output 6,673,093 B, sha256
  `04159c22…`, rerun reproduces identical sha. Two real bugs found and fixed by the tests:
  phase-1.0 interpolation wrapped back to the first frame (would have yanked the fighter
  backwards); the receiver's phase never advanced so hips height never moved.

### 4e. Per-role root-vs-hips — Lane D [INFERRED, render check owed]
- **Seen:** a lying receiver's height rides on the clip's `J_Hips` track while the group stays at
  spawn — 'hips' looked better for a receiver precisely because root travel was missing.
- **Fix:** the brick decides per role at attach time and actually applies one. Default, from the
  file evidence: **attacker travels on J_Root; receiver does NOT travel on its own J_Root and is
  anchored by J_Hips height.** The receiver clip's own root travel exists (spinebuster receiver:
  0.3402 m) and is deliberately NOT applied — the receiver's world position comes from the pair
  slot + the attacker's travel, which is the seam's `FK_RECEIVERS` job. The receiver's height
  rides the clip's J_Hips track (already played by the mixer) and is recorded as `_rmHipsY`.
- **Numbers:** spinebuster receiver J_Hips Y runs 0.065 → **0.9658 m** (the lift, ~1 m up);
  receiver x/z stay exactly 0 through the whole clip.
- **[INFERRED] — not settled:** the per-role choice and the facing rotation are Bannon-side
  decisions on the clip files, NOT measured 2K26 code (2K26's own gameplay code is not in hand
  anywhere public). Both are flagged `settlement:'render-check-owed'` in `status()`, recorded
  per-play on the fighter (`_rmRole` / `_rmMode`), and flippable at runtime with
  `BANNON_ROOTMOTION.setRoleMode()` — no code change. The in-engine render check (spinebuster-4
  attacker AND receiver, CDG2) settles them; until then they are labelled, not picked silently.
- **Correction found while testing (honest):** the fixes record's shorthand "J_Hips stays
  constant" is first-vs-last only. Re-measured: J_Hips returns to its rest offset at first AND
  last frames (6.4844 cm powerbomb, 6.5 cm spinebuster) but varies mid-clip — powerbomb range
  −3.76..32.58 cm (6.48 → 27.3 → 6.48), spinebuster attacker −1.45..108.70 cm, receiver
  6.5 → 108.7 → 96.58 cm. That variation IS the height/bob (and the lift) the receiver anchor
  reads.

### 4f. Feet float at unequal heights — Lane D
- **Seen (measured, not guessed):** VIPER idle — right foot 0.209 m, right toe 0.097 m, left foot
  0.301 m, left toe 0.194 m. Lowest toe ~10 cm up, left foot ~30 cm up, one foot visibly higher
  than the other.
- **Cause:** two whole-container slides in `updateFighterModel` — the native-pose grounding block
  (lowest foot bone → floor + sole) and the 2K rig-adapter ground-contact block — shift the WHOLE
  container so the lowest foot sits at floor + sole, moving the entire body up/down instead of
  bending the legs. The crouched procedural stance (`STANCE_DROP` 0.085) with straight
  aim-retargeted legs gets its height corrected by sliding the whole model.
- **Fix:** the splice replaces BOTH slide lines with guarded calls to `settleModel()` (original
  line kept as the fallback when the brick is absent). `computeFootPlant()` measures BOTH toes,
  settles the body by the SMALLER toe error only (down ≤ 0.15 m, up ≤ 0.03 m for a small sink —
  never a lift to chase a floating foot), and bends each leg for its own residual: the residual
  becomes a knee-flexion change by the two-bone law of cosines (`kneeBendForDrop`, the same math
  as the engine's `_twoBoneIK`), applied through the procedural leg joints (pelvis target + foot
  targets, which the aim retarget carries to the GLB while it runs) and, in calm/native-pose
  states where the retarget does NOT run, as a bounded direct knee-bone rotation (≤ 25°). Leg
  reach is checked against live thigh+shin lengths: a leg that cannot reach even straight forces
  extra pelvis drop instead of a stretch. The every-frame post-pass on `updateFighterModel`
  bends legs only — it NEVER touches the container; the container settles only at the splice
  sites, and only while calm.
- **Real code:** the engine's own `Fighter._twoBoneIK` + `solveFootIK`/`setLeg` — reused, not
  re-invented.
- **Numbers:** audit idle numbers (left toe 0.194, right toe 0.097) → settle is a 3 mm rise,
  left-leg residual 0.097 m, both feet within 2 cm after the bend; both feet 0.25 m up → settle
  capped at 0.15 m, within 2 cm; sunk foot → rise capped at 0.03 m; short leg → extra pelvis
  drop 0.084 m instead of a stretch.

### 4g. Mixer clips freeze at their last frame — Lane D
- **Seen (audit C4, D1, D2, D14):** after a strike the body stays half-frozen in the strike's
  last frame instead of returning to idle.
- **Cause:** `playAnimClip` plays with `LoopOnce` + `clampWhenFinished = true`, and NOTHING ever
  stops or fades the action out when the state returns to idle — the only fade-out is when a
  different clip plays, which requires `useAnimBridge` (off by default) or another FBX move. The
  update wrapper runs the mixer AFTER the procedural update, so the mixer overwrites the
  procedural retarget for every bone the clip mentions, every frame, forever.
- **Fix:** the brick wraps `Fighter.update` (after the mixer update) and `Fighter.setState`: a
  finished `LoopOnce` action (time ≥ clip duration) is faded out (0.18 s) and stopped when the
  state returns to idle/walk/run, crossfading into the locomotion clip when `ANIM_LIB` has one —
  otherwise the action is stopped and the procedural guard resumes. Root motion ends with the
  clip. Each action is released exactly once.
- **Real code:** stock three.js `AnimationMixer` fadeOut/stop/crossfade — already-done library
  behaviour, not invented here.
- **Proof:** **0 actions still enabled at weight 1.0 after the state change**; same with no loco
  clip present — still stopped, current cleared, no crash; looped idle never released; unfinished
  strike not released; never released mid-attack; released exactly once.

### 4h. Imported FBX tracks bind to nothing on 2K GLBs — Lane D
- **Cause:** `importFBX` / `importGLTF` rename every track to `rig_<bannon-joint>` — those names
  match NO bone in a skinned 2K GLB (bones are `J_*`); they only match auto-rigged models.
  Three.js `PropertyBinding` silently drops unresolvable tracks.
- **Fix:** the splice replaces the one rename line in BOTH import functions (identical line, x2)
  with a guarded call to `keepSourceNames(boneNames)`: a SKINNED import (boneNames non-empty —
  real `J_*` 2K bones or Mixamo names) keeps its source joint names so `PropertyBinding`
  resolves them; `rig_*` renaming happens ONLY for unrigged auto-rig imports (boneNames empty).
- **Proof:** skinned 2K import keeps `J_*` (renamed 0, mode `keep-2k`); Mixamo import keeps Mixamo
  names; unrigged import renames 3/3 to `rig_shL` / `rig_pelvis` / `rig_ftR`.

### 4i. Facing convention — OPEN (Lane C, audit C10)
- Two conventions for the same source data (shim `convertQ`/`convertT` vs `toBannonClipFixed`
  three→Bannon chain). **Settling check (named, not guessed):** one in-engine render of CDG2
  (Finn→Cass) against the demo's `boneWorld` probes (`fix-cdg_probe.json`, <0.01 m bar) — if the
  attacker faces the receiver and the receiver is oriented correctly, the shim's convention
  stands and the other is deleted; if it is 90°/180° off, the reverse. This brick picks NEITHER.

## 5. CAMERA + BLOOM + ENTRANCE (priority 5)

### 5a. Match camera ~9 m back — Lane E
- **Seen:** camera ~9.3 m back, fighters ~20% of frame height.
- **Cause:** `updateCamera` — `dist = clamp(4.8 + sep*0.5, 5.2, 9.5)`, `hardZ = 6.5 + dist*0.48`.
  At sep 2 m the camera sat ~9.3 m from the fighters' midpoint; a 1.78 m fighter was ~20–22% of
  frame height (FOV 50).
- **Fix (E-CAM):** `dist = clamp(3.6 + sep*0.45, 4.0, 6.5)`; `hardZ = 2.6 + dist*0.55`. At sep
  2 m: dist 4.5, hardZ 5.08, camera-to-mid ~5.15 m, fighter ~37% of frame height, full bodies
  with visible limbs and holds. Portrait +2.6 and lowAction +0.5 kept.
- **Grounding: [INFERRED].** No 2K26 camera distance is in hand. `director2_wwe.iff` (1.78 MB, in
  bf01, NOT extracted; unlock via Aurora CAK Foundry v1.7.5a) is the file that holds the real
  numbers; community guides list only toggles. The target is frame math (1.78 m / visible height
  at FOV 50), not a 2K26 file. When director2 is decoded, these numbers get replaced by the real
  ones.
- **Proof:** headless frames — camera frame fraction **0.328 / 0.363** (was ~0.21); fighters
  occupy ~33–36% of frame height vs ~20% before.

### 5b. Entrance camera sits inside the crowd — Lane E
- **Cause:** `shotFor` in BANNON_BROADCAST. RAMP `px fx+3.1` put the camera over the floor seats
  (floor seats start at r 5.0 m; camera at ~(3.1, 1.45, fz) → r ~6.75 m, inside the floor-seat
  band). All shots sat at y 0.85–1.5, so the blend path from the match camera dipped THROUGH the
  seated crowd, and the ring hid behind crowd heads.
- **Fix (E-ENT):** every shot at y ≥ 1.6 (above seated heads, tops ~1.35 m); RAMP lateral +3.1 →
  +1.4 (inside the ramp corridor, rampHalf 1.9); RING py 0.85 → 1.6, offsets (1.7, 1.9) →
  (1.2, 1.4); STAGE py 1.15 → 2.1; APRON py 1.5 → 2.05. **[INFERRED]** (same director2 gap).
- **Proof:** 19/19 pure-logic tests (entrance shots all py ≥ 1.6 with RAMP inside the ramp
  corridor).

### 5c. Bloom blow-out + rope colour (D11 + D18), one cause — Lane E
- **Cause:** the ropes are MeshStandardMaterial color #ff4500 with emissiveIntensity 2.2
  (procedural ring) / 1.4 (hex ring); under `UnrealBloomPass(1.35, 0.52, 0.72)` the red-orange
  ropes exceed the threshold at close angles and bloom to cream/white-yellow, while at distance
  they read red-orange. That IS the D18 inconsistency, and the same blow-out whites the ring at
  the reproducing angles (D11).
- **Fix (E-BLOOM + E-ROPE):** bloom (1.35, 0.52, 0.72) → (0.90, 0.45, 0.85) **[INFERRED]**; both
  rope emissives → 0.7. The fragment also guards `BVISUAL.setBloom` at runtime (clamps any enable
  into the retuned envelope; null args and `setBloomEnabled` pass through). P2-15 already turns
  bloom OFF on phones; this retune is the desktop angle-specific envelope and does not touch the
  phone path.
- **Proof:** bloom-on probe forced FULL tier + `BVISUAL.setBloomEnabled(true)`: bloom held ON at
  (0.90, 0.45, 0.85) for the full 180 s post-force wait; frame at the closest angle yet (sep
  0.97, fighters nearly touching): blown pixels (>242) **0.00%**, mean 99, p90 199 (audit
  before-frame: 0.07% blown, p90 213). Rope hue R−G ≈ 100–120, strongly red-dominant (before:
  R−G ≈ 40, washed to cream). Caveat, stated plainly: the tier watchdog had re-disabled bloom by
  the FINAL verify after the screenshot (expected on a slow device), so the frame is proven
  captured inside the forced-on window, not proven to be a composer-rendered frame pixel-for-pixel.

### 5d. White pixel block in entrances — Audit B3 (settled, not guessed)
- **Cause:** `BANNON_FX._pts` builds a `PointsMaterial` with NO map, so points render as hard
  squares. `smokePuff` makes 40 grey points at size 0.5; `step()` grows smoke size 0.02/frame
  (~83 frames → ~2.1 world units). `stagePyro` fires pyro ×2 + smoke at the stage during
  entrances. Entrance smoke = untextured square points, growing to ~2.1 m, additive → a large
  white pixelated block behind the wrestler.
- **Fix:** one shared soft-dot canvas texture (radial gradient) used as the map for all FX points;
  smoke on `NormalBlending` (grey smoke is not additive fire); smoke size capped at 0.9. Pyro
  sparks keep `AdditiveBlending` (small, brief) and also get the soft dot via `_pts`.

### 5e. Foreground weapons obscure the wrestlers — Lane E (cause SETTLED by this lane, B4)
- **Cause:** `BANNON_WEAPONS.spawnAll()` runs from a per-frame `setInterval` with NO match-type
  gate and NO STIP gate, so a plain singles match spawns all 9 weapons at the SPAWNS table.
  TABLE (0,0,3.9) sits dead centre in the hard-cam corridor between the camera and the ring;
  LADDER (-5.4,0,0) leans on the ring post in frame; CHAIR (4.6,0,2.6) / BAT (-4.6,0,2.6) sit
  in the near foreground. The audit's B4 trace missed this caller (it traced
  STIP.arm/dressWeapons/BANNON_PROPS only). Probe proof: `BANNON_WEAPONS.items` = 9 spawned at
  the SPAWNS positions in a plain singles match; STIP armed = false.
- **Fix (E-PROPS):** move the four foreground items to the far side, outside the hard-cam
  corridor (z in [2,6] near side) and clear of the ramp corridor (|x| < 2). Nothing removed;
  pickup (nearestItem 0.9 m) still works from ringside. New: TABLE (-4.2,0,-4.8), LADDER
  (4.2,0,-4.8), STEEL_CHAIR (-5.8,0,-3.2), BASEBALL_BAT (5.8,0,-3.2). Min pairwise spacing
  across all 10 spawns 1.02 m. Unchanged: BARBWIRE_BAT, SHOVEL, STEEL_STEPS, ANNOUNCE_DESK,
  WOOD_CRATE, CARDBOARD_BOX.
- **Proof:** 0 of 10 weapons in the corridor in both headless samples.

### 5f. No crowd — Audit B6 reorder + Lane E deeper-cause fix
- **Audit B6 (code part, settled):** `onArenaBuilt` hid the old crowd BEFORE `build()` ran, so a
  failed 2K build left NO crowd at all. **Fix:** reorder — hide the old crowd only after a
  successful build; restore it on failure. Guarantees a crowd is always visible either way.
- **Lane E deeper cause (SETTLED AND FIXED — the P1-6 bug):** the live build shows a crowd
  (3,000 fans, 581 near, 32 draw calls, 406,110 tris, group visible). The combined-proof engine
  shows NO crowd (fans 280, nearFans 280, draw calls 0, tris 0, group null) while the old crowd
  stays visible. **Proven cause: the P1-6 performance edit added `'billboard'` to PARTS + geos +
  the far-fan branch, but NOT to the per-kind `spec` buckets or `mats`. The first far fan
  (rWorld > 16 m) calls `add('billboard', ...)` → `spec['billboard'].push` on undefined →
  TypeError → `build()` throws mid-loop after the 280 near fans → fans 280, ims [], group null.**
  The P1-6 NOTE deferred the material wiring to "the merge job" and it never happened; the `spec`
  omission was not even mentioned. The coordinator verified this independently in the
  combined-proof engine (`spec = { torso: [], head: [], hair: [], thigh: [], shin: [], arm: [],
  sign: [], phone: [] }` — no `billboard`; `mats` — no `billboard`; `add('billboard', ...)` at
  the far-fan branch).
- **Fix (E-CROWD, 3 text edits in the crowd brick's `build()`):** `spec` gains `billboard: []`;
  `mats` gains `billboard: patchAtlasMaterial(new THREE.MeshBasicMaterial({ map: shirtTex, side:
  THREE.DoubleSide }), 4, 4)` (shirt atlas, DoubleSide per the P1-6 NOTE); the `aPattern`
  condition gains `'billboard'`. With them, `build()` completes: 3,000 fans at medium, far fans
  2 tris each. The audit's B6 reorder stays the fallback.
- **Consequence for the merge:** the FIXES bucket's P1-6 fragment as staged BREAKS the crowd
  build. The playtest splice (lane E's E-CROWD-1/2/3) is therefore REQUIRED, not optional — the
  workflow asserts the crowd builds after the playtest splice (fans > 0, group non-null, draw
  calls > 0). The P1-6 fragment itself is NOT edited in the FIXES bucket (already staged and
  proven as a unit); the completion rides in the PLAYTEST bucket.
- **Proof:** crowd now builds: **3,000 fans, 36 draw calls, 85,202 tris, group visible** (was
  280 fans, 0 draw calls, 0 tris, group null). 85,202 tris is the P1-6 design working: 416 near
  fans articulated (~186 tris each) + 2,584 far fans as 2-tri billboards.

### 5g. D12 arena object — IDENTIFIED (Lane E; not smoke, not procedural)
- The crumpled off-white masses over the ring are the RAW_2K arena's STAGE-END STRUCTURE CLUSTER
  (2K19 MSG bowl, `BANNON_2K_RAW_2K`, 291 meshes). Raycast from the audit camera pose (arena
  confirmed present) through both mass boxes:
  - Bright cores: `0013_sub00_yPBR` (box x −4.69..6.55, y 13.61..15.89, z −32.99..−32.63;
    1024×1024 map, avg [235,235,235]) and `0016_sub00_yPBR` (box x −13.99..−9.05, y 0.79..12.04,
    z −33.79..−27.98; 1024×1024 map, avg [235,235,235]).
  - Backing walls: `000E/000F/0015/001B/0021/0022/0026_sub00` (dark maps, avg [20,21,21] /
    [24,25,26] when loaded).
- Proof it is NOT smoke (B3): `BANNON_FX._pts` is null at walk_end, and the rays hit arena
  meshes, not points. Proof it is NOT procedural: with the arena absent, no procedural mesh sits
  on those rays.
- Why beige: the audit frame's pixels on the dark-mesh rays are BEIGE (mass-2 mean 156 vs
  dark-sky control 43), so at capture time those textures had NOT loaded and the meshes rendered
  untextured white (#ffffff material colour) warmed by the stage lights. Two parts: (a) TRANSIENT
  texture-streaming lag — the arena GLB attaches at match start and its textures stream in over
  ~1–3 min; (b) PERMANENT near-white maps on 0013/0016 even when loaded.
- **Fix: none in this brick** — there is no mesh to hide and no material to retune without
  breaking the real arena. Arena lane owns: (a) preload the arena GLB + textures before the
  match (streaming design / P0-2 preload); (b) verify the 0013/0016 1024² maps against the 2K19
  source — if the source is dark, the converter output is wrong and needs re-conversion. Exact
  blocker for (b): the 2K19 source texture for bakedfile parts 0013/0016 in arstadium00029; no
  parts catalog mapping chunk IDs to semantic names was found in the workspace (A1-lane GLB
  analysis covers the bowl profiles, not per-mesh texture provenance).
- **Route:** already-done source — the object IS the already-extracted 2K19 arena GLB
  (arstadium00029 + arfloor00062); nothing was built from scratch.

## 6. REFEREE (priority 6) — data fix ONLY from the real source files

- **Seen:** ref is a crude stick figure appearing/disappearing; shirt striped back / beige front
  + dark chest panel.
- **Appearing/disappearing is BY DESIGN, not a bug** (`BANNON_REF.update` hides the ref outside a
  fight) — no fix. The big file is the CORRECT model: `ref_f10_web.glb` 4,883,812 B vs main
  766,436 B — identical woman (10 meshes, 16,169 tris, 177 joints); the +4.12 MB is texture
  payload main lacks (main renders all-white). Sibling `ref_2_20` is a different person (bald
  man). Merge keeps the big web copy. Owner 2026-11-23 07:54 EST: "you can keep her file. Just
  make it all work."
- **Texture fix REJECTED by owner 2026-11-23 08:41 EST:** the hand-patched fix (invented pixels,
  mirrored UVs, nearest-point coordinates) was guessing — "not how they are supposed to be
  textured from the files". The fixed GLBs (`ref_f10_web_FIXED.glb`, `ref_2_20_web_FIXED.glb`)
  do NOT land anywhere; marked `REJECTED_DO_NOT_LAND.md`, verified none staged in any bucket.
- **From-the-files diagnosis (DONE 2026-11-23 09:00 EST):** (1) brown vs striped leg is SOURCE
  geometry — left leg UVs genuinely differ from right's (mesh 87% mirror-symmetric, UVs neither
  copy nor mirror, u-offset 0.005–0.350, median 0.168); converter copies UVs verbatim. (2) Dotted
  stipple is the source texture as decoded — body texture has exactly two alpha values (0/255,
  45% transparent, RGB underneath pure black), vertical 4-pixel stripes repeating every 8 pixels;
  hair has smooth real alpha; converter's only part: it sets MASK whenever any pixel alpha < 250.
  (3) Grey chest patch: `M_U_Acce` got flat near-black because no `u_acce_color` texture was
  found; mesh sits ~1.5 mm INSIDE the body (89/91 verts inside); UVs point at the skin-brown
  atlas part. **What the files say: body renders OPAQUE in 2K26 — body_color must be treated as
  opaque (JPEG) at the texture step; hair keeps real alpha (MASK legitimate there).**
- **GATED — exact blocker:** source files NOT IN HAND. `model_sources.json` names only finished
  GLBs; repo `index.json` names the sources (`bakedfile03/Characters/260_Referee_F_10/BaseModel/baseModel.mcd`
  + `259_Referee_2_20`) but those folders hold only `base.glb`; the 83 `.mcd` on disk are all
  community mods. Next step is a read-only fetch from the Oracle VM at
  `/data/2k/extracted/2k26-subsets/bakedfile03/` (two referee folders + `Characters/_Shared/Textures/`)
  or re-extract `bakedfile03.cak`; path NOT verified live, needs a VM-side check. Sourcing hunt
  also found NO already-extracted referee GLB anywhere (Nexus has no 2K26 page; PWM no referee
  GLB surfaced; SmackTalks only a user asking how to replace ref Mike Chioda; GitHub none).
  One adjacent lead only: PWM "Earl Hebner Attire Era" mod, custom HQ referee, login-gated
  browser step, low value; VM fetch remains the route.
- **No fix authored in this lane.** The main-branch white untextured copy is NOT a fix.

## 7. BRANDING + ARENA + HUD (priority 7)

### 7a. Apron/screens say RAW 2K — Lane F
- **Cause:** the engine boots on preset `BUC`, but the 2K Arena brick's "procedural-last default"
  switches any non-2K boot preset to `RAW_2K` — real 2K19 MSG geometry — "so the player never
  sees a procedural arena first". `RAW_2K`'s entry in `window.ARENA_PRESETS` carries
  `label:'RAW 2K'`, and the ring skirt (`_makeApronCanvas(P.label, …)`) and the titantron
  (`_makeTronCanvas(P.label, …)` + `BANNON_TRON.set(P.label, …)`) paint that label straight onto
  the apron and screens.
- **Fix (Lane F, splice E7–E10 + runtime brick):** text edits rewrite the four 2K19 sets in place
  (both copies — the 2K arena brick occurs TWICE in this engine, so every one of its strings is
  edited x2): `RAW_2K` → BUC, `SMACKDOWN_2K` → JPCW, `WRESTLEMANIA_2K` → AWE, `NXT_2K` → The
  Proving Ground / `PROVING`, with the rebrand-table accents (BUC gold 0xffcf33, JPCW blue
  0x33ccff, AWE gold 0xffcc33, PROVING grey 0x7f8c8d), promo taglines UNDERGROUND / STRONG STYLE
  / GLOBAL SPECTACLE / PROVE IT, and the GLB screen subline `2K ARENA` → `BANNON ARENA`. The
  runtime brick relabels `window.ARENA_PRESETS` on load, after every `setArenaPreset` call
  (wrapped), and again at +2 s for lazily registered K26 profiles; it also wires the repo's own
  brand image paths onto the presets (BUC/JPCW/AWE logo+apron+titantron from
  `assets/images/shows/<brand>/`) and rebuilds the arena when the active preset was relabelled.
  The preset KEYS (`RAW_2K` etc.) and the GLB geometry are unchanged, and the default switch
  still lands on the real 2K19 geometry — only the player-facing names change.
- **Route (ALREADY-DONE source):** brand names from the BANNON_SHOWS brick's 17-brand rebrand
  table (`rebrandFrom`: RAW set → BUC, SMACKDOWN set → JPCW, WRESTLEMANIA set → AWE, NXT set →
  PROVING). Artwork from the engine's own image registry (`BANNON_IMAGE_SLOTS`). No new artwork
  invented. The runtime glue (relabel + wrap) is from-scratch Bannon-side code because no 2K26
  source exists for Bannon's own preset table.
- **Gated:** **PROVING brand is a proposal, not owner-confirmed** (rebrand table marks NXT →
  PROVING `proposal:true`). If he picks another name, it is a one-line change in `BRAND_MAP` +
  the four splice lines. **PROVING has no brand images** (no logo/apron/titantron in
  `BANNON_IMAGE_SLOTS`); its preset keeps those fields null and the engine's own canvas fallback
  paints the word PROVING. No artwork was invented. The 2K19 arena geometry itself is 2K's —
  only names, labels, accents and taglines were rebranded.
- **Proof:** splice 6,648,607 B, sha256 `b02bafa1…`; 27 text edits with counts checked; final
  sweep clean (no `RAW 2K` / `SMACKDOWN 2K` / `WRESTLEMANIA 2K` / `NXT 2K`, no drawn `2K ARENA`,
  no v91, no v77; `BANNON_BUILD` stamped 150). Tests 102/102 (44 static, 37 geometry, 21
  runtime in a simulated browser). Other `WWE 2K26` strings remain in code comments and data
  provenance (e.g. "37 real 2K26 arenas from .arenaprofile files") — honest source notes, not
  player-facing branding, deliberately left alone.

### 7b. HUD overlap + HUD visible behind the menu — Audit B7 + Lane F (both land)
- **Cause (audit B7 trace, settled):** `#cawBtn` (CREATE) and `#ap-chip` (AUTOPILOT) both sat
  bottom-left, overlapping. The in-match HUD (`#hud`, `#mobileControls`, `#topRightBtns`,
  `#kb-hints`) was never hidden on return to the menu — `setHud` is select-screen-local and
  `show('mainMenu')` never hid it.
- **Fix (audit B7):** ap-chip moved to top-right below the ver-badge (24px); `show()` hides the
  match HUD on `mainMenu`/`winnerMenu`; `startFight` restores it (preview-guarded via
  `__PREVIEW_BUILD`, so select-screen previews stay HUD-free).
- **Fix (Lane F, `_frag_BANNON_BRANDING_HUD.js` CSS + JS):** `body:not(.match-live) #hud,
  #mobileControls, #topRightBtns, #kb-hints, #tauntCluster, #btnTag, #craneStick, #pillBtns
  { display:none !important; }` — the match HUD exists only inside a match. `#ap-chip` moves to
  top-right under the version badge (`right:6px; top:22px; max-width:46vw`, ellipsis) and is
  hidden during a match (`body.match-live #ap-chip { display:none }`). `#tauntCluster` and
  `#btnTag` dock into the bottom control row (`left:76px` / `left:148px`,
  `bottom:calc(230px + safe-bot)`, portrait 248px) — right of the pill buttons, clear of the
  joystick (bottom 90–218px), the action grid (bottom-right) and the crane stick. The TAG button
  is relabelled `TAG` with a small `LB` sub. `#mainMenu { padding-bottom:64px }` so no tile can
  sit under a docked chip again.
- **Synthesis decision:** BOTH land. They agree on the corner; the effective runtime ap-chip
  position is 22px (Lane F's fragment injects `!important` CSS, which beats the audit's 24px
  stylesheet rule) — a 2px difference, invisible, no overlap with CREATE in either case. The
  floating T/LB labels are docked by Lane F; the audit's B7-labels live check (SPECS.md) still
  applies as a phone look-check.
- **Proof:** Lane F tests include no HUD overlap at 390px portrait and 1280px, HUD hidden behind
  menu.

### 7c. Version labels disagree — Audit B2 + Lane F + synthesis correction (one number: 150)
- **Cause:** four unconnected sources. The file is `BANNON_v150.html` but the static `<title>`
  said v151; `window.CODEX.version` is `'v91'` and a brick paints the title/badge from it; the
  menu footer is a hardcoded `v77 · WWE 2K26 CONTROLS · VISCERAL PRO WRESTLING`; and
  `window.BANNON_BUILD` is the `__BANNON_BUILD__` placeholder, which parses to 0 because CI
  never stamps the repo source — so the build badge prints `BUILD — (unstamped source)`.
- **Fix (audit B2 — the MECHANISM):** deleted the three competing badge writers (`BANNON v77`,
  `BANNON v78`, `BANNON v118`) and CODEX `paint()`'s title/badge writes; extended
  `bumpVersion()`'s sweep to also rewrite a leading `vNNN` token in any div/span, which catches
  the menu footer. `BANNON_VERSION` stays the single source of truth; the merge job stamps
  `__BANNON_BUILD__` and bumps the literal version.
- **Fix (Lane F, splice E1–E4 + runtime brick):** title → `BANNON v150`; CODEX `version:'v91'`
  → `'v150'`; footer → `v150 · BANNON CONTROLS` (which also drops the WWE wording from the
  footer); `__BANNON_BUILD__` stamped to `150` from the engine filename, the way CI stamps
  `dist/BANNON.html`. The `(unstamped source)` literal stays in the badge code as the honest
  fallback branch for a genuinely unstamped file — what proves the stamp is the placeholder
  being gone and `var s="150"` in place. Runtime brick reads `BANNON_BUILD` first (falls back
  to 150), writes `BANNON v150` into the title, the `ver-badge` and the menu footer, and repaints
  at +1700 ms / +3200 ms and on a 500 ms drift check.
- **Synthesis decision (the number): 150.** The file is v150, the URL is v150, the owner calls
  it v150, and the merge job stamps from the filename. The code literal `BANNON_VERSION =
  'v160'` has no file/release behind it (there is no BANNON_v160.html) — it is drift. The two
  runtime writers would have fought (Lane F's fragment paints v150 on a 500 ms drift check;
  `bumpVersion()` re-runs at 400/1400/3500/7000 ms painting v160 — the title would have
  flickered). **Synthesis correction V1–V3** (in the playtest driver, §9): `BANNON_VERSION`
  literal `'v160'` → `'v150'`; the `BANNON_VERSION||'v160'` fallback → `'v150'`; the console
  banner `BANNON v160 — …` → `v150`. After the correction both writers paint `BANNON v150` and
  the static file agrees too. The four `v160 BOOK CAST` comment lines are content-milestone
  labels, NOT the engine version — left alone. The coordinator verified all 18 Lane F edit
  anchors occur at expected counts in the audit-spliced engine, so F's edits apply cleanly
  AFTER audit B2 (the feared anchor collision does not exist: B2-4 changed CODEX's runtime
  paint, not the static `<title>`; B2-5's sweep did not replace the footer string itself).
- **Proof:** Lane F 102/102 (version identical in title/footer/build line); synthesis driver
  asserts the final engine has `<title>BANNON v150</title>`, `BANNON_VERSION = 'v150'`, no
  `__BANNON_BUILD__` remaining, `var s="150"` present (§9).

### 7d. Menu crowded with creator/dev buttons; creator UI fires mid-match — Lane F
- **Cause (menu):** the hub grid shows ~18 tiles side by side — most of them creator/dev editors,
  mixed in with the player path.
- **Cause (mid-match pop-ups), found in code:** `winnerMenu` is in `PREVIEW_OVERLAYS`, so
  `show('winnerMenu')` adds the `preview-dock` class and the `● LIVE PREVIEW — EDITS SHOW ABOVE`
  chip to the WIN screen (the D17 LIVE PREVIEW chip). The `CREATE-A-SHOW` panel (and
  Create-A-Arena / Creation Suite / match-types panels) is a standalone fixed div, not in the
  `OVERLAYS` list `hideAll()` hides — so a panel opened on the menu survives match start
  untouched. The exact tap that opened it in the audit sessions is NOT proven from the files
  (the audit itself records the trigger as unknown); the hole is fixed at both ends instead of
  guessing a trigger. The `m` key handler calls `openCreator()` with no gameState guard, and
  `openCreator()` itself sets `gameState='pause_creator'` when called mid-fight.
- **Fix:** dev tiles (MOVE FORGE, MODELS, CREATIVE CTRL, STUDIO, DIRECTOR, ARENA CREATOR,
  ENTRANCE, IMAGES, FACE LAB, MOVESET, MOVE SET, MOVESET STUDIO, CREATE 2K26) are hidden on the
  hub (`display:none`, kept clickable) and re-offered as a DEV TOOLS section inside the Creation
  Suite panel, which rebuilds on every open; a MutationObserver catches late-added tiles. The hub
  keeps SUPERSTAR, ARENA, UNIVERSE, ARCADE and the one CREATE door. The PLAY → mode select →
  character select → FIGHT tiles are untouched. Match: `openCreator`, `openCreationSuite`,
  `BANNON_CREATE_SHOW_2K26.open`, `BANNON_CREATE_ARENA_2K26.open`, `BANNON_2K26_CREATION.openHub`
  are wrapped to refuse (logged in `refusals`) while in a match; `startFight` is wrapped to close
  every creator panel first; a 500 ms watchdog closes panels on any transition into `fight`;
  `show()` is wrapped to strip `preview-dock` from `winnerMenu`. Splice E5 also removes
  `winnerMenu` from `PREVIEW_OVERLAYS`.
- **Already in the engine, reused:** the MENU-ONLY CREATION BUTTONS brick (already hides the
  CREATE-A-ARENA / CREATE-A-SHOW floating buttons off the main menu); the Creation Suite router
  (one CREATE tile routing to every creator flow); `body.match-live` (added by startFight,
  removed by show('mainMenu')) used as the HUD gate.
- **Proof:** 102/102 (creator openers refused in match, panels closed on fight start, win screen
  no longer gets the preview chip). Honest gap: the D17 panel's exact historical trigger is
  unproven — fixed at both ends, which covers every opener in the code; a new opener added later
  without going through the guarded APIs will not be caught.

### 7e. Stick during entrances — Audit F4
- **Fix:** the loop line now reads player input when `_combat` OR the player fighter is entering
  with an `_entryPhase`. Strikes still need the breakout (`playerAttack`'s gate is unchanged),
  so this is movement only.
- **Owner question (flagged, not decided):** entrance-movement intent. Open sub-question: does
  stick input fight the walkout path (which also drives the fighter's position)? The live check
  must watch a stick-driven entrance for path conflicts.

### 7f. Frozen timer on restore / SOON tiles / duplicate weapon functions — Audit C11, C12, C15
- **C11:** `restoreActiveFightState`: a saved finite timer now re-arms the 1 s countdown interval
  exactly like `startRound` does — but ONLY when the CURRENT rules are finite. When the rules
  are INF today, `startRound` already wrote '∞' and a stale saved number must not overwrite it.
- **C12:** removed the `soon` class/badge from the ARENA CREATOR and ENTRANCE hub tiles. They
  work; the label lied.
- **C15:** deleted the FIRST `BANNON_ITEMS` IIFE. The second copy is byte-identical (verified by
  diff) and is the live one; the first only shadowed it. Output verified to contain exactly one
  `window.BANNON_ITEMS` definition.

## 8. TLS (priority 8) — a VM step, not a code fix

- **Seen:** Chrome "Site is not secure" interstitial on open (http→https upgrade,
  ERR_SSL_PROTOCOL_ERROR).
- **Cause:** the site is plain HTTP today. TLS is a hard prerequisite for the service worker
  (the PWA files in the FIXES bucket cannot register without it).
- **Fix:** none in the engine. Hosting/VM step: the VM needs a certificate (the hosting lane's
  route; Oracle VM serves `/var/www/bannon/` via nginx). Flagged for the hosting route, not
  attempted in any brick. Audit spec B1 (TLS) is spec-only for the same reason.

## 9. PERFORMANCE (reconciled, not re-authored)

The FIXES bucket's 9 performance patches (tests **45/45**) + 5 VM/merge-job steps:

| Patch | What it fixes | Proof |
|---|---|---|
| P0-1 dedupe GLB | Duplicate GLB request, first bind 62.9 s | 7/7 dedupe matrix |
| P0-2 streaming preload | Roster preload 105 GLBs / 1,023.6 MB | 4/4 queue matrix |
| P0-3 Lambert swap | Lambert swap refuses map-carrying materials (POTATO 1.4 FPS) | 5/5 swap matrix |
| P0-4 tier start | Phones start high / climb uncapped / composer ratio unverified | 6/6 tier matrix |
| P1-6 crowd impostors | Crowd 203,355 tris + per-frame buffer upload | 5/5 projection (→ ~58,720) — **BUT see the bug in §5f: as staged it breaks the crowd build; lane E's E-CROWD-1/2/3 in the PLAYTEST bucket completes it** |
| P1-10 shadow casters | 449 casters, 2048² PCFSoft, culling off | 7/7 caster matrix |
| P1-11 warm off bell | Compile + clip warm at the bell; 240 fetches / 30 s | 3/3 warm-scope/budget — **gap flagged: the settle compile is timed, not bell-gated** |
| P2-12 PWA register | No PWA (sw 404, manifest = deploy inventory) | Manifest parses; precache verified |
| P2-15 camera phone | Composer 2.5× linear, bloom/shadows on phones | 2/2 phone-settings matrix |

Steps (VM/merge-job, not code): P0-5 nginx (gzip `.js`, Cache-Control), P1-7 barricade/ropes,
P1-8 arena, P1-9 fighters (decimation), P2-13 compression. **Owed verification:** decimation
tool paths on the VM (`optimize_gltf` on PATH?, `tools/assets/decimate_rigs.cjs`,
`tools/harness/ring_2k_truth.cjs` — workflow fails closed if absent). P2-14 (defer non-boot JS)
is MISSING — owed, not authored. M-1b crowd swap is OPEN as an implementation (rule reconciled:
menu = billboard crowd, match = impostor/articulated crowd, swap on match entry).

The audit lane's 12 lag patches (R1–R12), all IN HAND engine code, audit test total 187/187:

| Fix | Change |
|---|---|
| R1/R10 teardown dispose | Both teardowns drop physics bodies (`BPHYS.dropAR`/`dropKD`), dispose the procedural body + shadow, detach `_bmesh` explicitly, release only the GLB skeleton's bone textures (never shared GLB geometry/material). **Verification owed:** `disposeObject3D(f.root)` assumes `f.root` holds only per-fighter procedural assets — after a rematch, shared GLB assets must still render (headless + phone check; workflow step, §10). |
| R2 trimesh pre-bake | At boot idle (~3 s, `requestIdleCallback`), if no world exists and RAPIER is ready, call `BPHYS.world()` once so the ~300–350k-vert ring bake lands on the menu instead of the first tap. |
| R3 tron throttle | `BANNON_TRON.draw` wrapped with a 10 Hz throttle (skip redraw + the 524,288 B texture upload when <100 ms since the last draw). |
| R4 BBODY dirty check | `__bbodySkipUpdate` hashes the pose inputs; `sync()` skips `update(f)` when nothing changed. Grabbed fighters with grip points never skip. |
| R5 DIRECTOR idle gate | `DIRECTOR.update` returns without the 30 `worldJoint()` allocations when no live entry exists in the 700 slots. |
| R6 clip-worker stats | `loadClipFor` wrapped outermost; classifies each call (cache hit / derived variant / delegated) and exposes the true main-thread-parse rate via `BANNON_AUDIT_CLIPS.stats()`. Deliberately NOT a worker reroute — derived variants would 404 (no file to fetch; derivation is in-memory). Honest accounting, not a fake reroute. |
| R7 defer 4 eager JSONs (2.04 MB) | The four eval-time fetches become exposed ensure functions never called at eval (`__ensureCoreClips` 1,284,691 B, `__ensureMovesetSources` 570,149 B, `__ensureVariantManifest` 127,606 B, `__ensureClipAvail` 62,231 B), wired to first-use triggers. Fail-open everywhere. |
| R8 persist throttle | `persist()` interval 6 s → 60 s; the `?perf` HUD `census()` call gated on a separate 2 s throttle. |
| R9 scratch vectors | `Spring3.step`, `updateCamera`, facial intercept use shared scratch vectors instead of fresh allocations per step/frame. `worldJoint`'s return vector deliberately NOT hoisted (callers may hold it). |
| R11 ERRLOG cap | `__logErr` caps `__ERRLOG` at 200 entries (drop oldest) and dedupes consecutive `console.warn`s. |
| R12 resize debounce | Both resize listeners wrapped in a self-contained 250 ms trailing debounce IIFE. |

## 10. SYNTHESIS PROOF — the full-order splice, headless, 2026-11-23

The synthesis worker (agent 99432e0a) staged both buckets, wrote the
driver, and proved the splice — then died to a runtime restart drain
("restart drain in progress; rejecting new submission") BEFORE it could
finish. It left a diagnostic run that passed, a shipped driver that
FAILED, and three wrong numbers in the workflow. The coordinator
finished it directly (2026-11-23, afternoon): diagnosed the failure,
fixed the driver + four tests + the workflow, and re-proved everything
below. Nothing here is taken from the worker's word — every number was
re-run or re-checked by the coordinator.

### 10.1 What the worker left, and what was wrong with it

- **Staged:** AUDIT bucket (17 files) and PLAYTEST bucket (29 files
  including a diagnostic driver variant) + both manifests + a workflow
  update + a full-engine proof run. The diagnostic run DID pass
  end-to-end (see 10.2).
- **The shipped driver FAILED.** First run died at lane F's final
  sweep: `SPLICE FAILED: lane F final sweep: forbidden string survives:
  'v77 · WWE'`. Cause (diagnosed, not guessed): the sweep checked the
  bare prefix `v77 · WWE`, which the audit's B2-5 comment quotes in
  abbreviated form (`"v77 · WWE 2K26 CONTROLS …"` — a comment
  explaining the fix, not a footer). The real footer WAS replaced by
  F E3 (×1). The worker documented this as a "known blocker" in the
  workflow and left the shipped driver failing on purpose — which
  would have stopped the merge job. **Fixed (S5, §10.4):** the sweep
  now checks the FULL old footer text.
- **Three wrong numbers in the workflow** (the worker's "expected"
  numbers were workspace numbers, but every test exits non-zero on
  failure, so the job would have STOPPED at the first one):
  playability 107/111 once the clip files are present (C3/C5),
  lane B 185/186, lane C 73/74 (actually a harness CRASH, not a
  73/74), lane F 101/102. **All fixed (§10.4)** — the job now
  expects full passes.
- **The base-sha guard** pinned the workspace combined-proof sha and
  would have failed on the rebuilt merged engine. **Fixed (S6,
  §10.4):** sha now warns only; markers gate.

### 10.2 The full-order splice — driver proof (shipped driver, re-run)

Driver: `tools/bricks-2k26/fixes/playtest/splice_playtest_all.py`,
run on a fresh copy of the combined-proof engine
(6,622,245 B, sha256 `0b8a058b…`) in a fake repo tree built from the
current buckets (post-landing layout). **Exit 0.**

```
ALL PLAYTEST SPLICE CHECKS PASSED: audit 2 spans + 76 edits + 13 fragments
+ 4 synthesis corrections + lanes B/C/D/E/F/A (45 edits + 7 fragments)
```

- Output engine: **6,861,610 B, sha256
  `fe5d122898f33a8220a77dacf2650706e07dee801851ca24081c43321071fe24`** —
  **byte-identical to the worker's diagnostic run.** The guard-only
  fixes changed no engine bytes. Twin `BANNON_v150.src.html`
  byte-identical to the engine.
- Order: audit → synthesis corrections (C14 + V1–V3) → B → C → D → E
  → F → A. Every fragment `node --check`'d before inserting; every
  edit asserted ×1; exit non-zero on any failed assertion.
- Marker census on the output (independent python check, exact
  strings): **27/27 ×1, 0 mismatches** — anim-live 1, playability 6,
  audit 13, lanes 6 (B, C, D, E, F, A×2). Performance markers: P01,
  P02, P04, P16, P110, P111, P212, P215 ×2 and P03 ×1 — the same
  counts as the base engine (the performance splice emits the marker
  in the fragment header as well as at the splice point); the driver
  did not duplicate anything.
- Version grep: `<title>BANNON v150</title>`; `BANNON_VERSION =
  'v150'`; `_V` fallback `'v150'`; `var s="150"` ×1;
  `__BANNON_BUILD__` 0; `v160` exactly 4 — all four the `v160 BOOK
  CAST` / `v160 STABLES` / `v160 UNIRIG PIPELINE PASS` comment lines
  (content-milestone labels, left alone). Full old footer text
  (`v77 · WWE 2K26 CONTROLS · VISCERAL PRO WRESTLING`) **0
  occurrences**. Abbreviated `v77 · WWE` occurs twice — the audit
  B2-5 comment and lane F's fragment comment (both quotations
  explaining the fix, not footers).
- C14: the return object is now only `triggerPyro` (verified at the
  exact lines); `startEntrance,` / `updateEntrance,` occur 0 times
  as code.
- Crowd: `billboard: []` in the live spec (the second occurrence is
  the E fragment's own self-description object), `billboard:
  patchAtlasMaterial` present, `kind === 'billboard'` present.

### 10.3 Whole-engine compile check

Naive extraction (every `<script>…</script>` block, `node --check`
each) on the base and the full engine:

| Engine | Script blocks | Bad blocks |
|---|---|---|
| Base combined-proof | 293 | 1 (block 133) |
| Full (proof-tree) | 313 | 1 (block 133, same block) |

+20 blocks = exactly the 13 audit + 7 lane fragments. **Zero new
failures.** Block 133 is the pre-existing `BANNON_ENVIRONMENTS`
block — the naive regex splits it mid-string (it contains a
`</script>`-like sequence inside a string literal); it is bad in
the base too, by the same extraction, and the live engine loads
past it. The audit lane's bar (287 blocks) was counted on a
different base (the live engine); the comparison that matters is
base-vs-full on the same base: 293 → 313, bad 1 → 1.

### 10.4 Corrections made at synthesis (all in the buckets, none in a lane fragment)

- **C14** (audit C14 left a dangling return object naming deleted
  functions — would throw `ReferenceError` at load): return object
  reduced to `triggerPyro` only, with a `SYNTHESIS C14-CORRECTION`
  comment. Documented in `SYNTHESIS_CORRECTIONS.md`.
- **V1–V3** (version literal `'v160'` vs v150 everywhere else):
  `BANNON_VERSION`, the `_V` fallback, and the console banner line
  all set to `v150`. The four `v160` book-cast comment lines left
  alone. Documented in `SYNTHESIS_CORRECTIONS.md`.
- **S5 — F sweep scoping** (see 10.1): sweep checks the full old
  footer text, not the bare prefix. Same scoping in lane F's A16
  test. Diagnostic driver variant deleted from the bucket (the
  resolution lives in the shipped driver).
- **S6 — base-sha guard**: sha warns only; marker pre-guards gate
  (the same pattern the fixes lane's repo variants already use).
- **Playability test C3/C5 — environment-aware** (both variants;
  re-derived via `make_repo_variants.py`, other 4 files
  byte-identical): the test counts the 8 strike-clip files through
  the same fetch stub the brick reads and expects registration to
  match exactly. C5's count is `2 × (8 − present)` — the refusals
  array accumulates across the C3 call and the match-load hook's
  call. Proven 111/111 in BOTH environments (see 10.5).
- **Lane C B11 — twin from the engine's directory**: was reading
  `BANNON_v150.skeleton.src.html` from the test's own directory
  (crashes the harness in the repo — file not there). Now resolves
  the twin from the engine's own directory and fails the check
  instead of crashing when absent. 74/74.
- **Lane F A16 — full-footer check**: see S5. 102/102.
- **Lane B K5 — no change needed**: it duplicates the workflow's
  check (d) (same coverage) and passes exactly when (d) passes.
- **Audit landing path**: the audit files land at
  `tools/bricks-2k26/fixes/audit/` (Bucket F, land-everything
  sweep), NOT `tools/bricks-2k26/audit/`. The driver's audit paths
  follow the landing path. The AUDIT bucket manifest was superseded
  by Bucket F (same 17 files, byte-identical — verified).

### 10.5 Test re-runs (all from the bucket paths, 2026-11-23)

| Test | Result | Notes |
|---|---|---|
| Playability (workspace, files absent) | **111/111** | present=0, registered=0, refusals 8 (C3) / 16 (C5) |
| Playability (synthesis tree, files present) | **111/111** | present=8, registered=8, refusals 0/0 — run against the full engine |
| Lane-1 grapple | 14/14 | fixes lane, unchanged |
| Lift harness | 8/8 | fixes lane, unchanged |
| Performance | 45/45 | fixes lane, unchanged |
| Audit (workspace harness) | **187/187** | workspace proof only — hardcodes workspace paths, not run in the job |
| Lane A (workspace harness) | **65/65** | workspace proof only — hardcodes the combined-proof engine path, not run in the job |
| Lane B (synthesis tree, pre-port-pack) | **185/186** | ONLY K5 fails — 77 port-pack hashes missing from the tree (exactly the ~77 the workflow's check (d) note names). In the job, after (d), K5 passes: **186/186**. |
| Lane C (synthesis tree) | **74/74** | B11 fixed (twin from the engine's dir) |
| Lane D | **74/74** | |
| Lane E pure | **19/19** | |
| Lane F (synthesis tree) | **102/102** | A16 fixed (full-footer check) |

Every test exits non-zero on any failure; the workflow runs them
under `set -e`, so the job stops on a real failure. The numbers in
the workflow are expectations, not tolerances.

### 10.6 Headless runtime probe (worker's `probe_full.py`, 2026-11-23 16:09 UTC)

Run against the full engine in the synthesis tree (headless Chrome,
local server). What it PROVED: engine loads with no fatal error
(the one pageerror is the known pre-existing block-133 quirk);
camera frame fraction **0.373** (was ~0.21); ropes `#ff4500` @ 0.7;
crowd **3,000 fans, 581 near, 2,419 billboard, 36 draw calls,
115,562 tris, group visible** (was 280 fans / 0 draw calls / group
null — the P1-6 bug is fixed in the built engine); 0 of 10 weapons
in the camera corridor; blown pixels 0.00%; D12 identified as the
stage-end cluster (near-white 0013/0016 maps + transient
untextured-white at capture — arena lane, not code). Clip fetches
for Double Chokeslam 2 (`A9338FF6FCF11BD4`) and Powerbomb 16
(`2EC4C90934E7E5D5`) returned HTTP 200 from the probe tree.

What it did NOT prove (stated plainly — do not over-claim): the
probe never started a match, so `movesRegistered` is null and the
match-load hook is unobserved (`live: false`); bloom is null
(disabled on the headless tier, as P2-15 intends); `modelPresent`
is false for both fighters (no GLBs in the probe tree — procedural
bodies only); fighters read BANNON (−1.5, 0) idle and VIPER (2.2, 0)
idle — BANNON at the bell-settle spot, VIPER at the rebuild spot,
i.e. the probe sampled before the bell settle ran for VIPER. The
bell settle for BOTH men at the bell instant is proven by lane A's
own 10/10 runtime probe, not by this one. The match-start, clip
registration, and grapple-delivery proofs remain the lane-level
headless proofs (A 65/65 + 10/10 probe, B 186/186, C/D 74/74) plus
the live phone proofs owed in §12.

### 10.7 Buckets verified (coordinator, 2026-11-23)

| Bucket | Files | Manifest | Bytes | Status |
|---|---|---|---|---|
| FIXES | 35 | `push-FIXES-paths.txt`, 35 paths, 0 missing / 0 extra | 399,419 (+1,589 vs staging — the C3/C5 test change) | push-ready |
| PLAYTEST | 28 | `push-PLAYTEST-paths.txt`, 28 paths, 0 missing / 0 extra | 514,223 | push-ready (diag variant removed) |
| AUDIT / F | 17 | AUDIT manifest deleted by the land-everything lane — **Bucket F is the push path** (same 17 files, byte-identical, 160,388 B) | 160,388 | push-ready via F |

One housekeeping catch, fixed: running the audit test from the
bucket copy wrote its proof outputs (`BANNON_v150.auditfix.html` +
`.src.html`) INTO the AUDIT bucket dir (the test writes next to
itself). Both removed — they are harness artifacts, not bucket
files. The audit test must be run from the staging copy, not the
bucket copy, or its outputs cleaned after.

### 10.8 Workflow updated + validated

`~/workspace/bannon-424-merge-prep/merge-424.yml` (workspace copy
only): playtest-driver step after the fixes' splice step and before
the integrity gate; clip-payload deploy verification from lane B's
`DEPLOY_VERIFY_CLIPS.md` (checks (a)–(d), manifest refresh 234 →
242 rows / 240 unique hashes); R1 teardown caveat check; crowd-build
assertion (static greps + runtime probe note); comment #5 updated
(billboard shirt-atlas wiring is lane E's E-CROWD-1/2/3, no longer
manual); comment #6 rewritten — the three blockers are RESOLVED
(S5/S6/test fixes, §10.4), with the K5/(d) duplication, the B11/A16
fixes, and the audit landing path recorded. Commit message numbers
corrected (clips 186/186, skeleton 74/74, branding 102/102).
**YAML validates** (`yaml.safe_load`, 1 job `merge`, 5 steps). No
stale numbers remain (the only `185/186` mentions are the two
explanatory notes saying it was the pre-port-pack state).

### 10.9 Numbers corrected since the lane records (do not reuse the old ones)

- **Clips decoded:** the clips lane said 15,984; the decrypt lane
  re-verified **15,942 on disk** — a 42-clip gap, unresolved, disk
  is the truth (land-everything sweep, 2026-11-23 11:15 EST).
- **PLAYTEST bucket:** 28 files (the diagnostic driver variant
  removed), 514,223 B — not 29.
- **AUDIT bucket:** 17 files (not 18 — the earlier count was an
  arithmetic error: 13 frags + splice + test + RECORD + SPECS = 17).
- **Branch head moved:** PR #461 merged into `muse/web-upgrade`
  2026-11-23 11:14 EST (merge commit `9942ac49`, "Wrestle Kingdom 1
  + 2 models") — the head is now `9942ac49`, NOT `cc12d566`.
  Bucket B's push is HELD until the overlap check finishes
  (land-everything lane). My buckets are unaffected (different
  files), but the push order's first step is held — see §12.

## 11. GATED ITEMS — already-done source or the EXACT blocker

Per the owner's rule: every item below names either its already-done source or the exact file,
where it lives, what opens it, and the exact unlock step. No vague labels. Items already resolved
by the clips coordinator / lanes B, C, D, G are marked RESOLVED so they are not re-hunted.

| # | Item | Route / exact blocker |
|---|---|---|
| G1 | 2K26 gameplay code (match-start / pin state machine, grapple state machine, hit detection, input buffer, locomotion state machine) | **FROM-SCRATCH — not in hand anywhere.** No public decompiled 2K26 gameplay code exists (Lane G: 0 GitHub repos for "WWE 2K26 decompile"; closest are 2K14 / SvR 2009 / WWE '12 / 2K15 recomp projects for other games). EXACT BLOCKER: the code lives inside the 15 game CAKs (113.9 GiB, SteamDB depot 3717071); what opens it = AuroraForge CAK Foundry v1.7.5a (free; Patreon posts live, GitHub release page 404s from here — see `bannon-decrypt-all/cak-unlock.md`); exact unlock step = run the Foundry against the owner's 2K26 install on the Windows/VM side (CAK lane's job) and extract the match-flow code. Until then the bricks are labelled Bannon engine code, not 2K26 behaviour. |
| G2 | 2K26 camera / bloom numbers | **FROM-SCRATCH — not measured.** EXACT BLOCKER: file `director2_wwe.iff` (1.78 MB) in bf01, unextracted; unlock via Aurora CAK Foundry v1.7.5a (same route as G1). Community guides list only toggles. Lane E's camera/bloom values are labelled [INFERRED] frame math, to be replaced by the real numbers when director2 is decoded. |
| G3 | 9 plainest strikes (plain Jab, L/R Jab 1, L/R Hook 1, Uppercut 4, both Front Kicks, Low Kick 1) | **NOT FOUND anywhere.** EXACT BLOCKER: their banks (40129, 40200, 41000, 34100) are in no hand anywhere — not workspace, mega batch, public repo, mod pack, or store. EXACT UNLOCK: get the bank file via CAK extraction (AuroraForge NT100 v2.2.25, free, GitHub `davegranlet/AuroraForge-NT100-2-Series-Releases` — needs owner approval in the Bannon side chat: execution-risk clearance + up to $2.38 compute + disk + source decision, `bannon-decrypt-all/cak-unlock.md` §3/§6, NOT approved, NOT started) or a community pack, then one-motion selective decode. The decrypt coordinator owns this hunt (`bannon-decrypt-all/community.md`: "Stop hunting community files — the free surface is covered"). |
| G4 | Named 2K26 walk / run / idle | **FROM-SCRATCH for a named verified clip.** No named walk/run/idle exists in the 8,167-motion join; 0x1F79 is confirmed NOT a walk (2K26 `F3C1559342931F79`, motion 26008, is a 5.18 s sequence with huge travel). EXACT UNLOCKS, cheapest first: (1) render + eye-check the 9 unnamed walk/run-shaped candidates already decoded in hand (motions 10676, 26064, 26042, 26043, 26130, 26133 — re-checked, still `name: null`); (2) resolve the join for the 26000/40900 banks; (3) get the 60560 bank file (Cell Corner Looping Idle — corner idle, not neutral). **ALREADY-DONE fallbacks (NOT the 2K26 base):** VPW2 retargeted walk/idle/run (VPW2_1E9A walk 49f, VPW2_1A92 idle 10f, VPW2_1AE1 run 27f; retarget built, headless-proven 53/53; use the v3.2 batch dir `bannon-vpw2-batch/clips/`, NOT the v3.1 staging dir) and 2K19 IDLE (4 s / 24 keys) / BOX_IDLE (6.3 s) (stylised stopgap only). An unnamed candidate is NEVER wired as a walk. |
| G5 | Chokeslam 1/2/4, Powerbomb 3/9, Double Chokeslam 2, Powerbomb 16 receivers | Decoded, **CORROBORATED ONLY** (victim hips <30 cm: 37%/35%/11%/24%/37% for the five Lane-E pairs; DC2 candidates 12.7%/16.6%, spine-horiz 18.9%/20.8%; PB16 530f candidate 32.6%, spine-horiz 55.8% — does NOT start standing, fails the strict CDG2 rule's first leg; slot gap −0.43 m, weakest). EXACT UNLOCK: render eye-check of the paired clips, then a seam `FK_RECEIVERS` entry. Double Chokeslam 2 additionally needs a two-victim delivery design (1 attacker + 2 victims; the seam holds one receiver per move). The 491f Powerbomb 16 pair clip `CD97AA118A223764` is UNCLASSIFIED (ends standing — not a receiver); render eye-check to classify it. |
| G6 | Scoop-slam receiver | **No clip decoded.** EXACT BLOCKER: "Scoop Slam 6" motion 15343, bank `MotionArea_15340_15350.clips`; "Reach - Scoop Slam" motions 4712/4713, bank `MotionArea_04650_05000.clips`; neither bank in workspace, 0 join rows. UNLOCK: get either bank file (same CAK/community route as G3), then the FK receiver test. |
| G7 | 137 mod clips | **Repo holds 2-byte PLACEHOLDER files, not real clips.** Real files land via the 544 MB port-pack batch (VM runner fetches the tarball from TerraBox — signed in 2026-11-23 09:43 EST as fmmg.mars@gmail.com, Premium+ until 2026-12-18 — or TorBox — unpacks into the clips folder, manifest refresh, merge, rebuild, deploy, live-check). Deploy spec verifies file SIZE, not just existence. (Lane B live probe: all 82 manifest hashes missing from the tree return HTTP 200 on the live server already — the live server may hold real files from an earlier deploy; verify by size post-deploy either way.) |
| G8 | VPW2 pins/subs (67 pairs) | Retarget unblocked; only 2/67 contact-verified (pin/armbar 5 cm / 18 cm). EXACT UNLOCK: per-pair contact checks (same method as the pin/armbar checks). |
| G9 | Cross/kick victim variants (cross `118845C753F79D8A`, kick `86EB72F6831602C0`) | Staged, NOT wired. EXACT UNLOCK: a knockdown-receiver design + the same eye-check as G5. |
| G10 | Referee .mcd / .tex source files | **FROM-SCRATCH — not in hand.** See §6: VM fetch at `/data/2k/extracted/2k26-subsets/bakedfile03/` (path NOT verified live) or re-extract `bakedfile03.cak`. No already-extracted referee GLB anywhere (Nexus no 2K26 page; PWM no referee GLB; SmackTalks only a user asking how to replace ref Mike Chioda; GitHub none). One adjacent lead only: PWM "Earl Hebner Attire Era" mod, custom HQ referee, login-gated browser step, low value. |
| G11 | Facing convention (audit C10) | **OPEN.** EXACT SETTLING CHECK: one in-engine render of CDG2 (Finn→Cass) against the demo's `boneWorld` probes (`fix-cdg_probe.json`, <0.01 m bar) — if the attacker faces the receiver and the receiver is oriented correctly, the shim's convention stands and the other is deleted; if 90°/180° off, the reverse. Neither convention is picked by any brick. |
| G12 | Per-role root/hips + facing (Lane D) | **[INFERRED].** EXACT SETTLING CHECK: in-engine render of spinebuster-4 attacker AND receiver (attacker travels on J_Root, receiver rises on J_Hips without sliding), plus CDG2. Flippable at runtime via `BANNON_ROOTMOTION.setRoleMode()` — no code change. |
| G13 | D12 map verification (0013/0016 vs 2K19 source) + arena preload | Arena lane. EXACT FILE NEED: the 2K19 source texture for bakedfile parts 0013/0016 in arstadium00029; no parts catalog mapping chunk IDs to semantic names was found in the workspace. Preload = streaming design / P0-2. |
| G14 | Count-out | **Owner call.** 10-count wanted, or MDickie-style no-count-out? (Sourcing spec: default 10, options 10/20/No Count/No Ring Out; double-count-out outcome unknown.) Specced only (audit SPECS.md C7). |
| G15 | Pin/sub finish route | **Owner confirmation flagged.** Authored per the in-file MATCHRULES comment; flagged for confirmation. |
| G16 | Hide/disable the eight `live:false` types vs keep "(soon)" | **Owner call.** Authored default keeps "(soon)" + refusal (audit A6). |
| G17 | F4 entrance-movement intent | **Owner call.** Does stick input fight the walkout path? Live check must watch a stick-driven entrance for path conflicts. |
| G18 | CAK extraction approval (AuroraForge NT100 v2.2.25) | **NOT approved, NOT started.** Execution-risk clearance + up to $2.38 compute + disk + source decision (see G3). |
| G19 | TLS | VM/hosting step (§8). |
| G20 | P1-11 bell-gate gap; P2-14; M-1b crowd swap | P1-11: settle compile is timed, not bell-gated (follow-up for the fixes lane). P2-14 (defer non-boot JS): owed, not authored. M-1b: rule reconciled (menu = billboard crowd, match = impostor/articulated crowd, swap on match entry); implementation owed. |
| G21 | VPW2 v3.2 batch re-stage | Chunks 1–2 were pushed from stale v3.1; must be re-pushed from the v3.2 batch dir. |
| G22 | PROVING brand name + images | **Owner confirmation (name is a proposal only).** PROVING has no brand images (logo/apron/titantron missing from the registry); the ring paints the word PROVING for now. No artwork invented. |
| G23 | 2K23 menu / Showcase files | **Blocked unless a community source appears.** Owner said no Steam install. Headline from the 2K23 pull: no extracted 2K23 menu files, Showcase files, animation clips, or texture sheets exist anywhere public. |

### RESOLVED — do not re-hunt
- **Spinebuster (motion 50179):** FOUND, FK-evidenced receiver, wired end to end (Lane B, §2e).
- **Plain strikes (6):** decoded, contact windows measured, wired (Lane B, §2f).
- **Chokeslam / Powerbomb / DC2 / PB16 attackers:** decoded, wired attacker-only (Lane B, §2g).
- **8 stock strike clips:** already-done in the repo since PR #231; 8/8 in-sandbox (Lane B).
- **19 clips in the repo since PR #231** (all 8 stock strike clips, Double Chokeslam 2, Powerbomb 16,
  4 VPW2 locomotion) — never in the sandbox until Lane H staged them.
- **Name join:** `assets/moves/2k26/move-clip-linkage.json` was on main all along (8,167 move IDs,
  4,829 clip records); hash matching exact, motion-ID route 397/397 zero false positives; 2,923 of
  5,988 clips named (48.8%), 2,519 wireable now; 3,065 unnamed, nothing guessed.
- **VPW2 retarget:** built, headless-proven 53/53 (walk travels 0.83 m, loops cleanly; pin/armbar
  real contact 5 cm / 18 cm).
- **2K26 stock decoded 5,472 → 15,984 unique hashes** — MotionArea 78/78 banks + 227 loose moves
  finished (25,454/25,454 entries, 15,179 new clips, 0 failures); converted ~2,916; wired headless
  27 mod + 7 VPW2; wireable now 2,519. LIVE still only the chop — everything gates on merge +
  match-start fix.
- **137 mod clips as files:** ALREADY-DONE (135 unique JSONs in
  `bannon-modded-move-packs/decoded/`, 384 MB, 27 primaries wired headless) — the gap is deploy,
  not sourcing (see G7).
- **Audit C14 dangling export:** found by Lane A, corrected at synthesis (§10).
- **P1-6 crowd break:** found by Lane E, completed by E-CROWD-1/2/3 (§5f).
- **B4 props cause:** settled by Lane E (§5e). **D12:** identified by Lane E (§5g).
- **Referee appearing/disappearing:** BY DESIGN, not a bug. **White pixel block (B3):** settled +
  fixed (audit). **No-crowd code cause (B6 reorder):** settled + fixed (audit); deeper cause
  settled + fixed (Lane E).

## 12. LANDING — buckets, workflow, live proofs owed

### Push order (unchanged, except the audit push path — see below)
Bucket B → model_sources.json (own call, labeled version) → Bucket D → Bucket E → FIXES bucket →
Bucket F (audit fixes) → PLAYTEST bucket → workflow LAST. The coordinator does NOT push — the parent
handles pushes via approval cards. **HELD at the first step:** PR #461 merged into
`muse/web-upgrade` 2026-11-23 11:14 EST (head now `9942ac49`, not `cc12d566`) and Bucket B's
push is held until the overlap check finishes (land-everything lane). My buckets are unaffected
(different files), but nothing pushes until that check clears.

### Buckets
- **FIXES** (staged, push-ready): 35 files, 399,419 B — 6 playability bricks + 9 performance
  patches + PWA files + 5 step docs; manifest `push-FIXES-paths.txt` (NUL-delimited, 35 paths).
  (+1,589 B vs the staging record — the C3/C5 test fix, §10.4.)
  Combined splice proven: playability then performance on the same engine — 16/16 markers
  exactly once, final engine 6,622,245 B, clips v1.1.0 present v1.0.0 absent, no anchor collisions.
- **AUDIT → Bucket F** (staged at synthesis, pushed as F): 17 files — 13 fragments,
  `splice_audit_fixes.py`, `test_audit_fixes.cjs`, `RECORD.md`, `SPECS.md`, landing at
  `tools/bricks-2k26/fixes/audit/` (NOT `tools/bricks-2k26/audit/` — the land-everything sweep
  chose the `fixes/` tree; same 17 files, byte-identical to the AUDIT bucket). The AUDIT bucket
  manifest (`push-AUDIT-paths.txt`) was deleted by the land-everything lane; Bucket F is the push
  path. Proof engines stay in the workspace (not pushed).
- **PLAYTEST** (staged at synthesis): 28 files — Lane A (6: 2 frags, splice, test, RECORD,
  probe), Lane B (3: fragment, splice, test), Lane C (4: fragment, splice, test, RECORD), Lane D
  (4: fragment, splice, test, RECORD), Lane E (4: fragment, splice, test, RECORD), Lane F (5:
  fragment, repo splice, repo test, make_repo_variants.py, RECORD), plus the synthesis driver
  `splice_playtest_all.py` + `SYNTHESIS_CORRECTIONS.md` under `tools/bricks-2k26/fixes/playtest/`.
  Manifest `push-PLAYTEST-paths.txt`. Lane B's `DEPLOY_VERIFY_CLIPS.md` + `RECORD.md` do NOT push
  (the deploy spec folds into the workflow steps; the record stays in workspace staging). Lane E's
  manifest paths were normalized from workspace paths to repo paths
  (`tools/bricks-2k26/camera/`).

### Workflow (workspace copy of merge-424.yml, updated at synthesis)
After the fixes' splice step, before the integrity gate: run the playtest driver
(`splice_playtest_all.py`, `tools/bricks-2k26/fixes/playtest/`) on the merged engine — it does
audit + synthesis corrections + lanes B→C→D→E→F→A in one process, in place, with fail-closed
guards (a retry starts from a fresh checkout). Then the lane tests run. Then:
- clip-payload deploy verification (Lane B's `DEPLOY_VERIFY_CLIPS.md`: real clip files,
  size-checked, plus post-deploy live fetches);
- R1 teardown caveat check (shared GLB assets still render after a rematch);
- crowd-build assertion (fans > 0, crowd group non-null, draw calls > 0 — the performance splice
  alone breaks the crowd; the playtest splice is REQUIRED);
- the billboard shirt-atlas wiring is no longer manual — it is lane E's E-CROWD-2 edit in the
  playtest splice; the P1-6 spec omission is fixed by E-CROWD-1/2/3.
Still owed before the workflow goes out: (1) verify 3 decimation tool paths on the VM
(`optimize_gltf` on PATH?, `tools/assets/decimate_rigs.cjs`, `tools/harness/ring_2k_truth.cjs` —
workflow fails closed if absent); (2) re-confirm runner oracle-bannon online; (3) re-check #424
conflict inventory vs main `4f02c164` (main has moved past the merge-base `b44ef25d` via PR #427).
RESOLVED since staging: repo clip-joint-hashes.json verified (175 entries vs workspace skeleton
166 — PASS, land-everything sweep 2026-11-23).

### Live proofs owed after the merge lands (DONE only when seen on the phone)
- Pins/subs ending matches (A2), PLAY AS P2 driving P2 (A5), AI pin attempts (A16), bell ringing
  within seconds of entrance ending (A1), stick-driven entrances without path conflicts (F4),
  crowd visible (B6), HUD hidden behind the menu (B7), no white block in entrances (B3), version
  labels agreeing (B2 — all v150).
- CDG2 Finn→Cass firing in a real match, attacker AND receiver visibly moving (also settles the
  C10 facing check); spine buster delivered from the forklift carry with NO auto-delivery; strikes
  landing at his frame rate; walk/run/idle reading as real 2K26 gait.
- Lag measurements (`__ringSrc`, `__bpw` body count after 10 select taps + 2 rematches,
  `BANNON_PERF.report()`, `__ERRLOG.length`, BBODY on/off A/B, `BANNON_AUDIT_CLIPS.stats()`);
  fresh phone census vs corrected baseline; B4/B6/B7-labels live checks from SPECS.md.
- Clip live checks: `movesRegistered` 35, `registerPlainStrikes` 6/6, `registerStrikeClips` 8/8 on
  the live build; crowd 3,000 fans visible; ropes red at close angles; no foreground props in the
  hard-cam corridor; apron/screens read BANNON; no creator UI mid-match.

### What the owner will see once the merge lands (plain words)
- The match starts: entrances end, both men stand on the mat facing each other, the bell rings,
  the clock ticks.
- The fight works: strikes land, the chop is a chop, the spine buster lifts the man and — only
  when he presses ZONE — slams him with the real 2K26 animation, attacker and receiver both
  moving; the held man can fight his way out by hitting the carrier.
- The wrestlers look right: they walk upright instead of bending double, their feet stay on the
  mat, a finished move lets go instead of freezing them half-posed, and they face their opponent
  instead of showing their back.
- The arena looks right: the camera is close enough to see the fight, the ring doesn't blow out
  white, the ropes stay red, the crowd is there, no table or ladder blocks the view, the apron
  says BANNON, and the menus show one version number everywhere.
- What is still NOT there yet (honest): real 2K26 walk/run/idle (no named clip found yet — the
  VPW2 fallback and the 2K19 stopgap are not the base), chokeslam/powerbomb receivers (attackers
  only until the eye-check), the 9 plainest strikes' banks, the referee's real textures (VM fetch
  owed), and https on the site (VM step).
