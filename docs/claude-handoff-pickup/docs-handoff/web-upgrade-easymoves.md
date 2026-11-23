# Handoff — EASY-MOVE RETARGET (web-upgrade-easymoves)

**Lane:** easy-move retarget · **Date:** 2026-11-19/20 · **Branch:** `muse/web-upgrade-easymoves`
(off `muse/web-upgrade` @ `bcda83cd`) · **PR:** https://github.com/mhvnsnt/Bannon/pull/156 (against `muse/web-upgrade`, opened 2026-11-20 by the successor lane)

**Successor lane (2026-11-20):** the previous lane died of context overflow
with this work uncommitted. The successor regenerated all 20 clips with
converter v2, verified, committed (`edee1e4` locally), pushed via the Git
Data API as `fcd57124` (parent = current `muse/web-upgrade` head `2bf2c80e`;
base drift between `bcda83c` and `2bf2c80e` touches ONLY
`docs/HANDOFF_CURRENT_WORK.md` — zero overlap with this branch's files),
and opened PR #156 (35 files, +1924/−90, no deletions; compare-verified).
Local branch `edee1e4` and remote `fcd57124` differ ONLY in parent/timestamp
— same 35 blobs, verified SHA-for-SHA.

**UNBINDING (2026-11-20, this commit — sequenced after `655606d2`):** as
pushed, PR #156 ships the folded clips for the 9 FAIL moves with their
bindings live. This commit UNBINDS them — the 9 FAIL moves' map/brick/
CAPTURES entries are removed, so the game never plays a folded clip — but
**NO clip files are deleted**: all 20 clip JSONs stay in
`assets/moves/clips/` as data (the v3 yaw-capable converter lane needs
them). Everything below describes the UNBOUND shipping set unless it says
"full batch".

## What was ordered

Mars (2026-11-19 ~19:22): fill the gaps in the first batch of moves ordered
perfected. The coordinator's audit said four moves were missing entirely from
the clip bank (fallaway slam, clothesline, lariat, big boot), eleven moves
had wrong mappings (seven on "Climbing A Rope"), and the library had only one
punch move against 32 punch clips. The standard for every move: study the real
game move frame by frame, retarget the full body onto a real rigged model,
play it back side-by-side with real game footage, and if it doesn't match —
positions, timing, contact, sell — it's WRONG, fix the retarget, don't ship it.

## What this delivers (UNBOUND set — frame verdicts `655606d2`)

- **20 new No Mercy clips** retargeted with converter v2 (retarget-fix lane,
  PR #152), all in `assets/moves/clips/` as `AKI_*` (+ `__RECV` where the
  game has a victim clip). All 20 stay as DATA; 8 are WIRED (below) and 12
  are unwired, waiting for the v3 converter.
- **9 map entries** in `move_clip_map.json` (4 replaced + 5 new): Rebound
  Powerbomb → PowerbombWhip, Diving Elbow Drop, Collar-and-Elbow +
  Collar-and-Elbow Lockup → Tie Up, Comet Fallaway + Fallaway Slam →
  Fallaway Slam, Hook Punch 01, Jab, Uppercut 01.
- **4 new library moves** (Fallaway Slam, Hook Punch 01, Jab, Uppercut 01).
  No library entries for Clothesline, Clothesline from Hell, Lariat, Big
  Boot or Straight Punch — their clips failed the frame check.
- **22 combat-table punch entries** rewired to the AKI punch clips (11 hook
  + 6 jab + 5 uppercut). The combat table is what fires when you press a
  button — without this the clips would never play live. Cross entries
  keep their previous mappings (Straight Punch failed).
- **Engine bindings:** the FALLAWAY_SLAM delivery binding (bind-only-if-empty,
  same pattern as SPINEBUSTER) and 25 more AKI-EXACT PIN entries (22 combat
  + Jab, Hook Punch 01, Uppercut 01) so variety rotation can never
  substitute a different-looking move for these. NO LARIAT position — the
  lariat clip failed the frame check.
- **Harness frames** of every shipping move on real rigged GLB bodies
  (BANNON vs VIPER) in Bannon itself — see "FRAME VERDICTS" + "Harness
  captures" below.

**Still wrong after this commit (BLOCKED on a yaw-capable converter, v3):**
Lariat Takedown, Scorpio Lariat, Big Boot Toll, Running Big Boot, Running
Knee Strike stay on "Climbing A Rope"; Roaring Elbow stays on
AlternatingForearms; Grounded Elbow Drop stays on "Drop Kick". The Downward
Elbow substitute for Roaring Elbow ALSO failed the frame check. These
seven mappings are the v3 converter's first job — the evidence (frames +
posture scan + phase tables) is in this handoff and in the staging dir.

## The AnimID hunt — all four missing moves FOUND

Source: the mat-kings move database (4,409 move clips) + the corrected W3c
bank manifest (5,787 clips). AnimID = file_id − 0x3322. Frame counts below
are TRUE counts from the corrected manifest (the mat-kings counts are from
the old shifted manifest).

| Move | AnimID | File | Frames | Notes |
|---|---|---|---|---|
| Standing Clothesline P1 / P2 | 0x123 / 0x124 | 0x3445 / 0x3446 | 31 / 31 | the clothesline |
| Clothesline from Hell P1 | 0x847 | 0x3b69 | 21 | P1-only, running attack, no P2 in the game |
| Strong Lariat P1 / P2 | 0x45f / 0x460 | 0x3781 / 0x3782 | 34 / 34 | the lariat |
| Flying Lariat P1 | 0x89c | 0x3bbe | 32 | P1-only, running |
| Big Boot | 0x7a3 | 0x3ac5 | 23 | single clip, NO P2 — the only big boot in the bank |
| Fallaway Slam (weak) P1 / P2 | 0xcf / 0xd0 | 0x33f1 / 0x33f2 | 37 / 37 | the strong version (0x1ad, 106f = 1.77s) exceeds the engine's 1.50s clip cap — weak used |
| Running Knee Strike P1 / P2 | 0x177 / 0x178 | 0x3499 / 0x349a | 25 / 25 | exact match |
| Diving Elbow (turnbuckle) P1 | 0xe8f | 0x41b1 | 57 | P1-only; the running-diving pair (0xe78/0xe79) is 8f/15f, impact only |
| Downward Elbow Strike | 0x827 | 0x3b49 | 20 | the Roaring Elbow substitute (see below) |
| Elbow Drop 01 (ground) P1 | 0xd7b | 0x409d | 40 | P1-only |
| Jab | 0xb | 0x332d | 11 | |
| Straight Punch (= the cross) | 0xd | 0x332f | 9 | |
| Hook Punch 01 (= the hook) | 0x4 | 0x3326 | 14 | |
| Uppercut 01 (= the uppercut) | 0x83b | 0x3b5d | 16 | |
| Tie Up Knee Strikes entry P1 / P2 | 0x295 / 0x296 | 0x35b7 / 0x35b8 | 6 / 6 | the tie-up ENTRY (the lockup grab); the knees are the Repeat phase, not converted |

**NOT in No Mercy** (searched, zero hits): Scorpio, Comet, Roaring, Collar,
Toll, "Lariat Takedown". Substitutes are labelled in the maps, never hidden —
see "Substitutes" below.

## Conversions

Converter gates G1–G5 re-run on the corrected bank 2026-11-19: ALL PASS.
Manifest: `tools/aki/easymoves_manifest.json` (20 entries). The converter is
v1: rotation-only FK, 1-DOF hinges about assumed anatomical axes, OM-x/z
horizontal travel dropped, 60fps assumption, G5 handedness unverified.

### Successor lane — v2 regeneration (2026-11-20)

The 20 clips were REGENERATED with converter v2 (retarget-fix lane, PR #152
— fetched as a tool from `muse/web-upgrade-retargetfix`, NOT committed here).
v2 gates G1–G6 ALL PASS on the corrected bank. v1 clips are backed up
byte-identical in `~/workspace/bannon-upgrade-easymoves-stage/clips/`.

v1 vs v2, worst clips (pelvis→chest, REST = 0.40 m):

| Clip | v1 pelvis→chest | v2 pelvis→chest | v1 hip-ride | v2 hip-ride |
|---|---|---|---|---|
| AKI_CLOTHESLINE_P1 | 0.744 | 0.400 | 0.366 | 0.015 |
| AKI_CLOTHESLINE_P1__RECV | 1.108 | 0.400 | 0.696 | 0.015 |
| AKI_ELBOW_DROP_P1 | 1.049 | 0.400 | 0.675 | 0.015 |
| AKI_FALLAWAY_SLAM_P1 | 1.113 | 0.400 | 0.702 | 0.015 |
| AKI_FLYING_LARIAT_P1 | 1.178 | 0.400 | 0.775 | 0.015 |
| AKI_LARIAT_P1 | 0.623 | 0.400 | 0.298 | 0.015 |
| AKI_LARIAT_P1__RECV | 1.134 | 0.400 | 0.723 | 0.015 |

v1 stretched the spine to 0.62–1.18 m on every deep-drop clip — the
physically impossible pose the retarget-fix lane proved breaks moves
in-engine. v2 holds 0.400 m exactly on all 20 clips. The v1 clips are NOT
shipped.

**v2 verification (2026-11-20, `verify_easymoves.py` run against the v2
converter): 13/20 PASS, 7 flagged.** The 7 flags are a NEW v2 signature, not
the v1 defect: 1-frame knee excursions from v2's floor-aware 2-bone leg IK
(pole flips when the pelvis is near the floor, pelvisY 0.11–0.37 m, legs
near-full-extension — e.g. Clothesline RECV knR f24: knee x +0.32 → −0.25 →
+0.01 across three frames). The hand teleports on Clothesline P1 (haL 1.084
m) and Lariat P1 (haL 1.076 m) are UNCHANGED from v1 — same source whip,
not a v2 regression. Jab IMPROVED with v2 (borderline → PASS). PR #152's own
v2 clips show the same knee signature (Frog Splash: 8 knee steps >0.25 m;
Piledriver: a knee spike at f37) — this is the accepted v2 output, and the
engine's Spring3 targets absorb a 1-frame excursion at full speed. The
harness frames are the decider for the 7 flagged clips (see "Harness
captures").

| Clip | v2 verdict | Detail |
|---|---|---|
| AKI_CLOTHESLINE_P1 | FLAG | haL 1.084m teleport (same as v1) |
| AKI_CLOTHESLINE_P1__RECV | FLAG | knL f21 / knR f24 spikes (v2 IK) |
| AKI_ELBOW_DROP_P1 | FLAG | knR f21 spike 0.62m (v2 IK) |
| AKI_FALLAWAY_SLAM_P1 | FLAG | knL f30 spike (v2 IK) |
| AKI_FLYING_LARIAT_P1 | FLAG | knL f18 / knR f14,f15 spikes (v2 IK) |
| AKI_LARIAT_P1 | FLAG | haL 1.076m + elL/haL f19/f21 (same as v1) |
| AKI_LARIAT_P1__RECV | FLAG | haR 1.134m + knR f22/f27/f32 (v2 IK adds knees) |

**Spins re-tested with v2 (2026-11-20): STILL REJECTED.** Spinning Elbow
(0x79d) and Back Elbow (0x81c) fail with the same signature as v1 (head
spike 0.57m, hand teleports 1.13/1.25m) and the v2 stick renders still show
the body folded in half mid-spin. v2's fixes are pelvis/legs, NOT yaw
hinges — the spin-folding is untested-no-longer: CONFIRMED still broken.
Roaring Elbow keeps the Downward Elbow substitute (labelled).

## Frame-by-frame verification (clip data, before the harness)

`tools/aki/verify_easymoves.py` checks each clip at the source (.npy rotation
deltas) and at the converted JSON (integrity + G2-style spike check).
Calibrated against 8 shipped known-good physics-lane clips (all max step
≤0.748m, zero spikes).

**V1 numbers (the first conversion, staging clips): 16/20 PASS, 4 borderline**
— the harness frames decide them (see "FRAME VERDICTS"):

| Clip | Verdict | Detail |
|---|---|---|
| AKI_CLOTHESLINE_P1 | BORDERLINE | haL 1.070m teleport + 1 spike f14 |
| AKI_JAB | BORDERLINE | elL f3 spike 0.27m→0.26m (tiny, borderline) |
| AKI_LARIAT_P1 | BORDERLINE | haL 1.105m + 2 spikes f19/f21 |
| AKI_LARIAT_P1__RECV | BORDERLINE | haR 1.100m single step, no spike (fast flail) |

**V2 numbers (the shipped clips): 13/20 PASS, 7 flagged** — see the v2 table
in "Conversions" above. With the S4 posture gate added (below), the full
20-clip v2 run scores 7 PASS + 13 FAIL: 8 posture flags (the 7 FAIL strikes
+ Uppercut, the known borderline exception) + 5 knee-spike/teleport flags
(Clothesline `__RECV`, Elbow Drop, Fallaway P1, Flying Lariat, Lariat
`__RECV`).

**LESSON (2026-11-20): the S3 spike check does NOT catch posture defects** —
a smooth torso fold is not a spike. Big Boot, Downward Elbow, Running Knee
P1, Straight Punch and Uppercut all PASSED numerically (v1) but are broken
visually. `verify_easymoves.py` now has an S4 POSTURE GATE (fold/fly2/hdlow
counts; standing strikes fail if the torso folds for >25% of keys or the
head drops low for >25% of keys). The gate catches 8 of the 9 broken strikes
on the v1 batch — Jab escapes it (transient 2-key dip, 18%, below the
threshold); the jab verdict is borderline-ship on the frames, not the gate.
Throws, dives, falls and receivers are reported, never gated — they
fold/fly legitimately (control: shipped AKI_STUNNER_P1 folds 12/36 keys).

**Root cause of the failures:** the converter's fixed Z-hinges break on
yaw-dominant motion. Spins and horizontal arm swings are yaw (rotation about
vertical Y); the converter applies spine/neck/head/shoulder deltas about Z
(pitch), so a spin folds the body forward. v2 does NOT fix this — v2's fixes
are pelvis/legs only ("The hinges then rotate about the moved pivots exactly
as before"). The fix is a yaw-capable converter (v3), owned by the
physics/retarget-fix lanes. The harness frames (real rigged bodies, with the
engine's Spring3 smoothing the 1-frame excursions) are the decider — a
1-frame spike the eye can't see at full speed is not a failed move, but a
folded body is.

**REJECTED, NOT SHIPPED:**
- Spinning Elbow (0x79d, file 0x3abf): stick renders show the body folded in
  half, head diving to the floor; head spike 0.58m + hand teleports 1.12/1.26m.
  Re-tested with v2: STILL BROKEN (same signature, still folds mid-spin).
- Back Elbow (0x81c, file 0x3b3e): 1.038m + 4 spikes — also yaw-broken.
- Downward Elbow Strike (0x827, file 0x3b49) — the Roaring Elbow
  SUBSTITUTE: numerically clean and the stick render read as an elbow smash,
  but the harness frames show the attacker backflipping through the air
  f02–f05 (worst pitch 153°). Roaring Elbow stays on AlternatingForearms —
  there is no working Roaring Elbow in this batch.
- The other 9 FAIL clips (Clothesline P1, Clothesline from Hell P1, Lariat
  P1, Lariat `__RECV`, Flying Lariat P1, Big Boot, Running Knee P1, Elbow
  Drop P1, Straight Punch — see "FRAME VERDICTS") are the same yaw defect,
  not bad source data.

## Wiring (UNBOUND set — re-run from the pre-wiring base `2bf2c80`)

- `tools/aki/build_easymoves_wiring.py` — the wiring script (idempotent,
  `--check` mode). Own script, follows `build_aki_wiring.py`'s structure.
  Re-running it reproduces all five files exactly. The tables wire ONLY the
  shipping set (frame verdicts `655606d2`); the NOT-wired moves are listed
  in the script's comments.
- `move_clip_map.json`: 4 replaced + 5 new (map 241→246, count 255→260).
- `combat_clip_map.json`: 16 replaced + 6 new (map 119→125, mapped 118→124).
- `bannon_move_library.json`: +4 moves (strikes 32→35, grapples 67→68).
- `fbx_move_map.json`: +6 catalog entries appended at the END (total
  206→212), source-marked `aki` so the auto-mapper skips them in scoring.
- `clips_available.json`: regenerated, 1414→1434 (compact single-line format
  preserved — the first attempt rewrote it indented, 2,878 lines; fixed).
  All 20 clips are listed: the bank lists DATA, not bindings — the 12
  unwired clips are present for the v3 lane.
- `tools/mocap/auto_map_moves.cjs` + `map_combat_moves.cjs`: own
  `EASY_OVERRIDES` tables (the physics lane's `AKI_OVERRIDES` untouched).
  Verified: auto-mapper regen reproduces `move_clip_map.json` with ZERO entry
  diffs (count 260 = 260); combat overrides verified 22/22 against the
  wiring script's output (a full combat regen needs `assets/mocap/*.fbx`,
  absent from a sparse checkout — same limitation the physics lane hit).
- `tools/aki/bricks/BANNON_AKI_MOVES.js` (additive, physics lane's code
  untouched): FALLAWAY_SLAM delivery binding (the position hosts exactly
  Comet Fallaway + Fallaway Slam), 25 more AKI_PIN entries (22 combat punches
  + Jab, Hook Punch 01, Uppercut 01), `fallawayMocap` in `stats()`. NO
  LARIAT position (the lariat clip failed the frame check). Injected into
  both HTML files by the physics lane's `inject_bricks.py`.
- `tools/aki/inject_easymoves.py` — CAPTURES (6) + PAIRS (2) in both HTML
  files, following the physics injector's pattern (`inject_bricks.py` returns
  early on CAPTURES/PAIRS once the physics entries are present, so this lane
  has its own injector). Verified with `node --check` + grep in both files.
  The two standalone `__RECV` clips (Clothesline, Running Knee) have no PAIRS
  entry — their P1 doesn't ship.
- `moveset_sources.json`: NO change needed — the four's `no_mercy` sets don't
  reference any of these moves; the 'Lariat'/'Jab' hits are Tekken sets.

**Why the pin covers library strikes too:** `__resolveMoveClip` never reads a
library move's `.clip` (stamped from `move_clip_map.json` at load) — the
resolver at attack time is the final authority, and its variety step would
substitute a fitting capture for the exact one. The pin is what makes the AKI
clip actually play for these moves. Grapples don't go through the resolver —
they play the POSITION's mocap binding (`poseDeliver`), which is why the
FALLAWAY_SLAM binding exists. (The full batch also built a LARIAT position;
the unbinding removed it — the lariat clip failed the frame check. SIDE_SLAM
also hosts Tilt-a-Whirl Slam and Lateral Collapse, so when the lariat clip is
fixed the LARIAT position must come back as its own position rather than
hijacking SIDE_SLAM.) Dives go through
`poseDive`, which is fully procedural and never consults `.clip` — the Diving
Elbow Drop wiring is data-level (map + CAPTURES/PAIRS) until a dive-clip
player exists, same precedent as Frog Splash. The tie-up clip is the lockup
ENTRY and there is no lockup-entry clip player — data-level only, and
STANDARD is never bound (it's the default for all grapples without a
specific pos).

## Substitutes (labelled in the maps, never hidden)

- Scorpio Lariat → Flying Lariat (No Mercy has no Scorpio Lariat; Flying
  Lariat 0x89c is the game's running lariat). **DOES NOT SHIP** — the
  Flying Lariat clip failed the frame check (attacker inverted at contact);
  Scorpio Lariat stays on "Climbing A Rope".
- Big Boot Toll → Big Boot (no 'Big Boot Toll' in No Mercy). **DOES NOT
  SHIP** — the Big Boot clip failed the frame check; Big Boot Toll stays on
  "Climbing A Rope".
- Running Big Boot → Big Boot (no separate running big boot in No Mercy).
  **DOES NOT SHIP** — same broken clip; stays on "Climbing A Rope".
- Roaring Elbow → Downward Elbow Strike (No Mercy's Spinning Elbow 0x79d
  exists but the converter cannot retarget spins — see "REJECTED" above).
  **DOES NOT SHIP** — the Downward Elbow substitute ALSO failed the frame
  check (attacker backflips f02–f05); Roaring Elbow stays on
  AlternatingForearms.
- Rebound Powerbomb → PowerbombWhip (NOT an AKI mapping: the powerbomb family
  already has 14 real clips; the fix is the wrong "Climbing A Rope" map).
  **SHIPS.**

## Harness captures

Method: the coordinator's `capture_gore.cjs` generalized —
`capture_easymoves.cjs` in the staging dir (not committed — it hardcodes
staging paths; the method is documented here). Phase-posed: both fighters
posed directly from the real clip data in the real Bannon engine, 6 phases
per move (3 for the 6-frame tie-up), CDP screenshots, BANNON vs VIPER on
real rigged GLB bodies (both `mapped: 19`, verified before posing — the first
run posed on a PROCEDURAL Bannon because the default `BANNON_rigged.glb`
wasn't in the sparse checkout; killed, GLB materialized from the
coordinator's clone — content matches HEAD, no git change — and re-run).
Camera: the engine's own FREECAM harness hook (dist 3.6, 5.5 for running
moves), framing the midpoint of the two bodies.

Frames: `~/workspace/bannon-upgrade-easymoves-stage/frames/` (the v2 set —
the successor's Oracle-VM run 24, 93 frames) + contact sheets in `sheets/`
(16 sheets, 3x2, labelled). `frames-v1/` holds the complete v1 set (93
frames, run 23, this VM). `closeGame` archives finished frames out of
`frames/` into `frames-vN/` — `frames/` itself is the working dir, not the
archive. Durable workspace paths, NOT /tmp.

Run 23 (2026-11-20 ~06:42 UTC, this VM, exit 0, "DONE shots=17 failed=0",
~30 min) shot all 16 moves × 6 phases (3 for tie-up) = 93 V1 frames — the
clips resolved at boot, before the v2 re-conversion landed mid-run. Matchup
in all frames: BANNON (red/orange, left, x=-0.55) vs VIPER (dark brown top,
pale blue-grey legs, right, x=+0.55). DIAG was clean throughout: springs
track clips, worldJoint == springs, gameState fight, freecam on, GLBs
ready, AI off, HP pinned.

Capture lessons (runs 1–8, all fixed in the final script):
- The default BANNON model is `BANNON_rigged.glb`, NOT the
  `BANNON_muscular_skinned.glb` alt — run 1 posed a PROCEDURAL Bannon
  because the default GLB wasn't in the sparse checkout. Materialized from
  the coordinator's clone (content matches HEAD, no git change).
- The broadcast camera frames the whole ring (fighters tiny); the engine's
  own FREECAM harness hook (dist 5.5, yaw 0.15, pitch 0.28, target = the
  fighters' midpoint) fills the frame. Yaw 0.6 pushed VIPER out of frame;
  pitch 0.10 hid the fighters' torsos behind the far apron.
- The fighters stand at z=-0.8 (far side): at z=0 the near-left ring post
  occluded BANNON. (Phase-0 frames still show the post at the frame's left
  edge, partially overlapping BANNON's start position — the contact and
  sell phases are clear.)
- The receiver holds the AKI_STANCE clip whenever no victim clip is playing
  — without it the CPU AI fights on its own and the frames show a different
  move than the one being captured.
- The select screen's delayed open kills live matches: btnFight's
  `openSelectWhenReady` retry chain can fire `openSelect()` minutes later,
  and `openSelect()` → `spawnPreview()` rebuilds the fighters and sets
  `gameState='menu_select'`. The script neutralizes `openCharacterSelect`
  + `openSelectWhenReady`, re-starts the match if already knocked back,
  verifies `gameState==='fight'` before shooting, and keeps the screen
  down in the pose-driver tick.
- The round timer ends the match mid-capture (default 99 ticks; the match
  died ~10 min in on run 8, which filmed a VIPER WINS screen from f03 on).
  The script pins `roundTimer = Infinity` (supported by the engine: '∞'
  on the clock, no countdown) and re-asserts it every tick.
- Stopping the timer is NOT enough: the CPU AI plays a real match against
  the posed, defenseless BANNON and wins by KO/pin ~10 min in anyway (run
  14: `gameState` 'winner' at clothesline-f02). The script sets
  `isPlayer = true` on both fighters — `isPlayer` is the AI's single
  source of truth (the AI update runs only for `!f.isPlayer` fighters) —
  and pins both HPs to max, re-asserted every tick. The driver also logs
  a DIAG line before every shot (tick heartbeat, clips set, pins held,
  pelvis height, freecam state, `gameState`, AI/HP) so a silent driver
  failure is visible in the log instead of in 93 wrong frames.
- Under heavy contention (several SwiftShader sessions on 1.5 shared CPUs)
  a `page.evaluate` can hang for many minutes without Playwright's default
  timeout firing (run 6: 9.5 min, node idle). Every evaluate goes through
  a race with a hard timeout now.
- The GLB model holds its own BIND POSE whenever the fighter is "calm"
  (idle — `window.GLB_NATIVE_POSE`, default on): the joint→bone retarget
  is skipped entirely, so the model ignores the clip poses. Run 9's
  clothesline f05 showed VIPER standing when the __RECV clip ends flat on
  the mat (pelvis 0.19m) — his state was idle at render time, while
  f03/f04 caught non-calm moments and showed the clip. The script sets
  `window.GLB_NATIVE_POSE = false` (a rendering flag, no state-machine
  side effects) and re-asserts it every tick, forcing the retarget every
  frame so the model follows the clip joints.
- `studioApplyClipPose` only sets joint TARGETS (`J.set`) and the springs
  chase them — but the engine's guard/stance pose layers overwrite the
  targets between driver ticks (they don't all honor the `_clipDriveAt`
  stand-down), so the springs chase the guard instead and the models show
  stances (run 15/17 DIAG: BANNON's hand target 0.96 from the clip, spring
  sitting at 1.42 = the guard; VIPER's pelvis spring collapsed to 0.24).
  The driver SNAPS the joints (`J.snap` sets pos AND tgt instantly) after
  every `studioApplyClipPose` call, re-snapping every tick (~35ms), which
  holds the joints at the clip pose through the render.
- Snapping alone was NOT enough: `poseGuard` (which runs every frame for
  idle/walk/default states) overwrites the targets, and with the
  clip-drive fast half-life (0.3×) the springs converge to the guard
  within one frame step — so the models still showed stances even with
  the joints exactly at the clip poses (run 18). The script neuters
  `Fighter.prototype.poseGuard` with a no-op (page-only — the repo files
  are untouched, the change dies with the harness page) and zeroes the
  DIRECTOR idle bounce/guard/sway.
- Even with the joints exactly at the clip poses, the MODELS showed the
  wrong poses (run 19: BANNON horizontal at the end of his own
  clothesline, VIPER standing when his clip ends flat). Two causes:
  (1) `worldJoint` (what the retarget reads) returns the Rapier
  articulated-body (`_ar`) translations when they exist — and the `_ar`
  bodies do NOT track the snapped springs (DIAG: VIPER's spring pelvis
  0.19 = flat, his `_ar` pelvis 0.99 = standing). The script sets
  `window.RK_BODY = false` so `worldJoint` reads the springs (via the
  `_cj` corrected skeleton) instead. (2) The model's root height
  (`_modelY`) only follows the pelvis joint in down-like states — the
  driver sets each fighter's state from his sampled pelvis height
  (`'down'` + `stateTime = 0` when pelvis < 0.45m, else `'idle'`), so
  downed fighters actually lie on the mat. The match can't end from
  this (AI off, HP pinned, timer dead, no one attempts a pin).
- The retarget SKIPS any bone stamped in `m.userData.__driven` (set by
  the clip block when a bone-carrying clip plays) — and the clip block
  only clears `__driven` when it runs, which needs boneOverrides or
  clipBones set. A stale stamp from an entrance/idle clip blocks the
  retarget on those bones FOREVER (run 21: VIPER's model never left the
  stance while his joints went flat; BANNON's model showed a partial
  pose). The script sets `window.CLIP_AUTHORITY = false` (the engine's
  own documented escape hatch for the skip) and re-asserts it every tick.
  (DIAG later showed `__driven` empty for both fighters, so this was
  NOT the cause — kept as belt-and-braces.)
- `worldJoint` reads the `_cj` corrected skeleton when it exists — and
  `_cj` goes STALE for the receiver (run 21/22 DIAG: VIPER's spring
  pelvis 0.19 = flat, his `worldJoint` pelvis 1.00 = the spawn stance +
  LEG raise). The script neuters `Fighter.prototype.applyShape` to just
  `this._cj = null` (page-only), so `worldJoint` reads `J.pos` (the
  snapped springs) directly. The proportion corrections are lost for the
  capture — the models use the clips' own proportions, which is more
  faithful anyway.

## FRAME VERDICTS — v2 harness frames, eyeballed 2026-11-20

Capture run 24 (Oracle VM, `capture_easymoves24.log`): **93/93 frames,
0 failed.** BANNON vs VIPER, both `mapped: 19` (real rigged GLB bodies),
`gameState: fight` throughout. Frames:
`~/workspace/bannon-upgrade-easymoves-stage/frames/` (v2);
`frames-v1/` holds the complete v1 set (93 frames, run 23). All 93 v2
frames were eyeballed via 16 per-move contact sheets (`sheets/*.png`) +
full frames for the close calls (uppercut-f03, straight-punch-f04,
running-knee-f01/f03, clothesline-from-hell-f02).

### Headline: v2 does NOT fix the torso folds

The v2 frames show the SAME folded attackers as the v1 frames
(spot-checked clothesline-f01 v1 vs v2: identical horizontal attacker).
The fold is IN THE CLIP DATA, not the render: the converter's fixed
Z-hinges turn yaw-dominant motion (arm swings, spins) into forward
pitch, and v2's fixes (pelvis ride, leg IK) do not touch the hinges.
Per-key posture stats on the SHIPPED v2 clips (fold = head below
chest − 0.05 m; worst pitch = max torso lean from upright):

| Clip | Fold keys | Worst pitch |
|---|---|---|
| AKI_CLOTHESLINE_P1 | 19/31 (61%) | 139° |
| AKI_CLOTHESLINE_FROM_HELL_P1 | 8/21 (38%) | 82° |
| AKI_LARIAT_P1 | 18/34 (53%) | 108° |
| AKI_FLYING_LARIAT_P1 | 8/32 (25%) | 102° |
| AKI_BIG_BOOT | 12/23 (52%) | 104° |
| AKI_DOWNWARD_ELBOW | 6/20 (30%) | 153° |
| AKI_JAB | 2/11 (18%) | 76° |
| AKI_STRAIGHT_PUNCH | 3/9 (33%) | 70° |
| AKI_HOOK_PUNCH | 1/14 (7%) | 46° |
| AKI_UPPERCUT | 7/16 (44%) | 73° |
| AKI_RUNNING_KNEE_STRIKE_P1 | 17/25 (68%) | 144° |
| AKI_FALLAWAY_SLAM_P1 (throw) | 4/37 (11%) | 49° |
| AKI_DIVING_ELBOW_P1 (dive) | 5/57 (9%) | 103° |
| AKI_ELBOW_DROP_P1 (ground) | 26/40 (65%) | 146° |
| AKI_TIE_UP_P1 | 0/6 | 24° |

(The DIAG proves the render is faithful: at clothesline-f01 BANNON's
joint pelvis reads 0.94 m standing — and the model shows him horizontal
at that height, exactly what the folded clip data says. The models
follow the clips; the clips are what fold.)

**Do NOT re-bind the failing strikes on v2 expecting a fix — the folds
persist in v2.** A yaw-capable converter (v3) is the fix; until then the
failing moves stay unbound.

### Verdicts (16 moves)

| Move | Verdict | Why (frames) |
|---|---|---|
| Clothesline | FAIL | Attacker horizontal/inverted f01/f02/f04/f05 — a tumbling body, not a clothesline. Receiver sell reads (kneels, then down). |
| Clothesline from Hell | FAIL | Attacker flat on the mat at f02 (phase 0.4 — should be leaping), horizontal through contact; no visible clothesline arm. |
| Lariat | FAIL | Both fighters horizontal mid-air f01/f02; no lariat shape at contact. |
| Flying Lariat | FAIL | Attacker inverted at contact f04/f05 (legs over head). Takeoff reads; flight/contact is a flip. |
| Big Boot | FAIL | Attacker horizontal/inverted f03–f05. The boot reads at f02 only; the whole second half is a tumble. |
| Fallaway Slam | PASS | Clinch, lift, throw-back, both down — reads correctly throughout. (Framing loose at f04/f05 — capture quirk, not a move defect.) |
| Running Knee Strike | FAIL | Attacker horizontal already at phase 0.2 (should still be running). Knee reads at contact f03–f04, but the approach is a tumble. |
| Diving Elbow | PASS | Leap → fly → impact → land reads as a diving elbow throughout. Horizontal flight is legitimate for a dive. |
| Downward Elbow | FAIL | Attacker backflips through the air f02–f05 (worst pitch 153°). The Roaring Elbow substitute fails too — no working Roaring Elbow in this batch. |
| Elbow Drop | FAIL | Attacker inverted at f01; no clean elbow-down contact pose. |
| Jab | BORDERLINE-ship | Lunging jab reads; deep forward lean (peak +76°) but no inversion, no airborne. |
| Straight Punch | FAIL | Folded double at recovery f04 (head at knees). |
| Hook Punch | PASS | Clean hook throughout; the cleanest punch in the batch. |
| Uppercut | BORDERLINE-ship | Crouch → rise → punch-up reads at contact; recovery stumbles back (f03); 140° torso swing noted. Fold count (44%) is inflated by the crouch. |
| Tie Up | PASS | Clean collar-and-elbow lockup, all 3 phases. Cleanest clip in the batch (fold 0/6). |
| Rebound Powerbomb | PASS (clip-level) | P1 PowerbombWhip motion reads as a powerbomb lift — proves the map fix (no more "Climbing A Rope"). Receiver was idle (no recv staged), so the two-man read is unverified. |

Tally: **5 PASS, 2 BORDERLINE-ship, 9 FAIL.**

Receivers: Clothesline RECV falls without flipping (fold 0/31 — a
knockdown sell, reads); Lariat RECV folds as the thrown man (legitimate,
but tangled with the attacker's fold in the frames); Fallaway RECV is
thrown behind and lands flat (reads); Running Knee RECV stays upright
(minimal sell visible); Tie Up RECV holds the lockup (reads).

The 7 v2 verification flags (1-frame leg-IK knee excursions) were NOT
visible in any sampled frame — no knee defect shows in the 93 frames,
consistent with the engine's Spring3 absorbing a 1-frame excursion at
full speed. Not a ship-blocker.

Harness note: the ring ropes zigzag wildly in many frames (lariat
f03–f05, fallaway, elbow-drop, tie-up) — a rope-physics reaction to the
posed bodies, not a move defect, but it muddies several frames.

### Consequence for PR #156

As pushed, PR #156 ships the folded clips for the 9 FAIL moves with
their bindings live. The failing moves need their bindings removed (or
the clips replaced when a yaw-capable converter lands) before this
branch is the thing players see — the follow-up fix-up is a separate
commit on this branch, sequenced by the coordinator (another agent was
already working on rebinding in the local workdir when these verdicts
were written — see the successor-lane note at the top of this doc).

### Verdict disagreement — FLAGGED to the coordinator (2026-11-20)

The unbinding agent eyeballed the RUN 23 (v1) frames before these v2
verdicts landed and reached different calls on 4 borderline moves:
Elbow Drop SHIP ("leap → drop → land → rise reads"), Flying Lariat
BORDERLINE-ship ("f04/f05 read as a flying attack"), Jab NOT SHIP
("bent double at f02, ~67° torso pitch"), Uppercut NOT SHIP ("END pose
f05 bent double, poisoning blends"). The v2 verdicts above say the
opposite on all four (Elbow Drop FAIL — "attacker inverted at f01";
Flying Lariat FAIL — "inverted at contact, legs over head"; Jab
BORDERLINE-ship; Uppercut BORDERLINE-ship). All four are borderline
judgment calls on frames that agree between v1 and v2 (the successor
spot-checked clothesline-f01 v1 vs v2: identical). The coordinator
directed the v2 verdicts above as the lane record, and the unbinding
follows them. The disagreement is recorded here (not silently resolved)
so the PR reviewer can re-judge the four moves from the frames:
`frames/elbow-drop-f*.png`, `frames/flying-lariat-f*.png`,
`frames/jab-f*.png`, `frames/uppercut-f*.png` (v2 set; sheets in
`sheets/`), and the v1 set in `frames-v1/`.

### Down-proof re-capture — Mechanism B fixed (2026-11-20, this VM)

In run 23 the receiver's model NEVER showed a down pose — VIPER stood in
every frame even when his springs held pelvis 0.19 flat. Mechanism: the
driver sets state='down' every 50ms tick, but the engine's state machine
advances down→getup→idle WITHIN one engine frame (dt ~1s under
SwiftShader), and `poseGetup`'s targets pull the springs ~82% toward a
standing rise before the render. In real play at 60fps this does not
happen — a harness proof artifact only. The fix (page-only wrap of
`Fighter.prototype.updateProcedural`: call the original, then re-apply
`__CAP_APPLY` per fighter + state, after the state machine + spring step
but before `applyMesh` renders) was tested in a minimal re-capture of the
three RECV moves (fallaway-slam, clothesline, running-knee × 6 phases =
18 frames, `capture_easymoves24.log` on this VM — NOTE: this log name
collides with the successor's Oracle-VM run 24; this re-capture is the
18-shot run, 07:06–07:10 UTC, all 18 shots landed, process SIGTERMed
during closeGame archival after "DONE" printed — frames intact in
`frames/`, sheets in `sheets-v2/`).

Results (all 18 frames eyeballed via `sheets-v2/*.png`):
- **Clothesline RECV DOWN-PROOF OBTAINED:** f04/f05 show VIPER down low /
  kneeling on the mat (DIAG f05: pelvis 0.19, state down, model rootY
  0.4 — was 0.82 in run 23). The wrap fix works.
- **Fallaway Slam DOWN-PROOF OBTAINED:** f04/f05 show BOTH men down on the
  mat (DIAG f05: both states down, roots 0.16/0.14). Confirms the PASS
  verdict — clinch, lift, throw-back, both down reads throughout.
- **Running Knee RECV stays upright BY CLIP DESIGN:** pelvis never drops
  below 0.86 in the clip data (range 0.86–0.96), so no down-proof exists
  to get — the clip is a standing sell. Confirms the successor's note
  ("minimal sell visible"). The P1 is broken anyway, so the RECV stays
  unwired data.
- The re-capture overwrote 18 of the successor's v2 frames in `frames/`
  (clothesline/fallaway/running-knee, mtime 07:06–07:10 vs the
  successor's 07:00) with wrap-fixed versions of the same v2 clips —
  the same moves, better down-rendering, not different data.

<!-- END FRAME VERDICTS -->

## Footage comparison: PENDING for all moves

Step 3 of Mars's standard (side-by-side with real No Mercy footage) needs
real footage — the move-review lane owns that comparison when it resumes.
No move in this batch is claimed to match the footage yet. What the frames
above show is the Bannon side of that comparison: real clip data on real
rigged bodies, verified by eye against what the move should look like.

## Out of scope (observed, not changed)

- "Toss From Ring" also maps to "Climbing A Rope" (score 12) — same wrong-map
  family, not in this batch's list.
- Combat-table OVERHAND BOMB plays an elbow clip for an overhand cross —
  wrong, but the AKI Overhand Punch (0x55) wasn't converted in this batch;
  a future candidate, along with the standing Knee Strike (0x77) for SAG KNEE.
- SPINNING BACKFIST (combat table): unmapped, no AKI clip in this batch
  (a spin — the converter can't retarget it). RIGHT RIP now maps to
  AKI_UPPERCUT (borderline-ship per the frame verdicts).

## Files changed (UNBINDING commit — on top of `655606d2`)

- NO clip files added or deleted in this commit: all 20 clips stay in
  `assets/moves/clips/` exactly as pushed in `fcd57124` (the 12 unwired
  clips are data for the v3 lane).
- `assets/moves/{move_clip_map,combat_clip_map,bannon_move_library,fbx_move_map,clips_available}.json`
  (re-wired to the shipping set from the pre-wiring base `2bf2c80`)
- `tools/aki/{build_easymoves_wiring,verify_easymoves,inject_easymoves}.py`
  (wiring tables trimmed to the shipping set; verifier gains the S4
  posture gate), `tools/aki/bricks/BANNON_AKI_MOVES.js` (FALLAWAY_SLAM
  binding + 25-entry pin; no LARIAT position)
- `tools/mocap/{auto_map_moves,map_combat_moves}.cjs` (trimmed
  `EASY_OVERRIDES`)
- `BANNON_v150.html`, `BANNON_v150.src.html` (brick + CAPTURES/PAIRS only)
- This handoff: `docs/handoff/web-upgrade-easymoves.md`

## Execution-risk flags (2, both verified clean)

The runtime flagged the fresh clone twice (a system security notice on the
clone exec and on a later `ps` exec). Per the task's explicit pre-authorization
for exactly this scenario, verified via plain reads BEFORE proceeding each
time: `.git/hooks` contains only `.sample` files, no `.gitattributes`, no
filters configured — CLEAN. Proceeded under task authorization (the prior
lane did exactly this).
