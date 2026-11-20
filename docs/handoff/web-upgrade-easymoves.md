# Handoff — EASY-MOVE RETARGET (web-upgrade-easymoves)

**Lane:** easy-move retarget · **Date:** 2026-11-19 · **Branch:** `muse/web-upgrade-easymoves`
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

## What was ordered

Mars (2026-11-19 ~19:22): fill the gaps in the first batch of moves ordered
perfected. The coordinator's audit said four moves were missing entirely from
the clip bank (fallaway slam, clothesline, lariat, big boot), eleven moves
had wrong mappings (seven on "Climbing A Rope"), and the library had only one
punch move against 32 punch clips. The standard for every move: study the real
game move frame by frame, retarget the full body onto a real rigged model,
play it back side-by-side with real game footage, and if it doesn't match —
positions, timing, contact, sell — it's WRONG, fix the retarget, don't ship it.

## What this delivers

- **20 new No Mercy clips** retargeted with the physics lane's proven
  `tools/aki/aki_to_bannon.py` (unmodified), all in `assets/moves/clips/` as
  `AKI_*` (+ `__RECV` where the game has a victim clip).
- **11 wrong mappings fixed** in `move_clip_map.json` (no move in this batch
  plays "Climbing A Rope", AlternatingForearms, WRESTLING_SUPLEX or "Drop
  Kick" any more) + **10 new map entries**.
- **9 new library moves** (Clothesline, Clothesline from Hell, Lariat, Big
  Boot, Fallaway Slam, Jab, Straight Punch, Hook Punch 01, Uppercut 01).
- **29 combat-table punch entries** rewired to the four AKI punch clips
  (the combat table is what fires when you press a button — without this the
  punch clips would never play live).
- **Engine bindings:** a new LARIAT grapple position, the FALLAWAY_SLAM
  delivery binding, and 42 more AKI-EXACT PIN entries so variety rotation
  can never substitute a different-looking move for these.
- **Harness frames** of every new/changed move on real rigged GLB bodies
  (BANNON vs VIPER) in Bannon itself — see "Harness captures" below.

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

**16/20 PASS. 4 borderline** — the harness frames decide them (see "Harness
captures"):

| Clip | Verdict | Detail |
|---|---|---|
| AKI_CLOTHESLINE_P1 | BORDERLINE | haL 1.070m teleport + 1 spike f14 |
| AKI_JAB | BORDERLINE | elL f3 spike 0.27m→0.26m (tiny, borderline) |
| AKI_LARIAT_P1 | BORDERLINE | haL 1.105m + 2 spikes f19/f21 |
| AKI_LARIAT_P1__RECV | BORDERLINE | haR 1.100m single step, no spike (fast flail) |

**Root cause of the failures:** v1's fixed Z-hinges break on yaw-dominant
motion. Spins and horizontal arm swings are yaw (rotation about vertical Y);
the converter applies spine/neck/head/shoulder deltas about Z (pitch), so a
spin folds the body forward. The harness frames (real rigged bodies, with the
engine's Spring3 smoothing the 1-frame excursions) are the decider — a 1-frame
spike the eye can't see at full speed is not a failed move, but a folded body
is.

**REJECTED, NOT SHIPPED:**
- Spinning Elbow (0x79d, file 0x3abf): stick renders show the body folded in
  half, head diving to the floor; head spike 0.58m + hand teleports 1.12/1.26m.
- Back Elbow (0x81c, file 0x3b3e): 1.038m + 4 spikes — also yaw-broken.
- Both are v1-converter limitations, not bad source data. A yaw-capable v2
  converter is the fix; until then Roaring Elbow uses the Downward Elbow
  substitute (labelled).

## Wiring

- `tools/aki/build_easymoves_wiring.py` — the wiring script (idempotent,
  `--check` mode). Own script, follows `build_aki_wiring.py`'s structure.
  Re-running it reproduces all five files exactly.
- `move_clip_map.json`: 11 replaced + 10 new (map 241→251, count 255→265).
- `combat_clip_map.json`: 21 replaced + 8 new (map 119→127, mapped 118→126).
- `bannon_move_library.json`: +9 moves (strikes 32→39, grapples 67→69) +
  Lariat Takedown's pos moved SIDE_SLAM → LARIAT.
- `fbx_move_map.json`: +15 catalog entries appended at the END (total
  206→221), source-marked `aki` so the auto-mapper skips them in scoring.
- `clips_available.json`: regenerated, 1414→1434 (compact single-line format
  preserved — the first attempt rewrote it indented, 2,878 lines; fixed).
- `tools/mocap/auto_map_moves.cjs` + `map_combat_moves.cjs`: own
  `EASY_OVERRIDES` tables (the physics lane's `AKI_OVERRIDES` untouched).
  Verified: auto-mapper regen reproduces `move_clip_map.json` with ZERO entry
  diffs (count 265 = 265); combat overrides verified 29/29 against the
  wiring script's output (a full combat regen needs `assets/mocap/*.fbx`,
  absent from a sparse checkout — same limitation the physics lane hit).
- `tools/aki/bricks/BANNON_AKI_MOVES.js` (additive, physics lane's code
  untouched): new LARIAT grapple position (borrows SIDE_SLAM's setup —
  SIDE_SLAM also hosts Tilt-a-Whirl Slam and Lateral Collapse, so the lariat
  clip gets its own position rather than hijacking theirs), FALLAWAY_SLAM
  delivery binding (the position hosts exactly Comet Fallaway + Fallaway
  Slam), 42 more AKI_PIN entries (29 combat punches + 13 library strikes),
  `lariat` + `fallawayMocap` in `stats()`. Injected into both HTML files by
  the physics lane's `inject_bricks.py` (61 lines each, brick only).
- `tools/aki/inject_easymoves.py` — CAPTURES (15) + PAIRS (5) in both HTML
  files, following the physics injector's pattern (`inject_bricks.py` returns
  early on CAPTURES/PAIRS once the physics entries are present, so this lane
  has its own injector). Verified with `node --check` + grep in both files.
- `moveset_sources.json`: NO change needed — the four's `no_mercy` sets don't
  reference any of these moves; the 'Lariat'/'Jab' hits are Tekken sets.

**Why the pin covers library strikes too:** `__resolveMoveClip` never reads a
library move's `.clip` (stamped from `move_clip_map.json` at load) — the
resolver at attack time is the final authority, and its variety step would
substitute a fitting capture for the exact one. The pin is what makes the AKI
clip actually play for these moves. Grapples don't go through the resolver —
they play the POSITION's mocap binding (`poseDeliver`), which is why the
LARIAT position and the FALLAWAY_SLAM binding exist. Dives go through
`poseDive`, which is fully procedural and never consults `.clip` — the Diving
Elbow Drop wiring is data-level (map + CAPTURES/PAIRS) until a dive-clip
player exists, same precedent as Frog Splash. The tie-up clip is the lockup
ENTRY and there is no lockup-entry clip player — data-level only, and
STANDARD is never bound (it's the default for all grapples without a
specific pos).

## Substitutes (labelled in the maps, never hidden)

- Scorpio Lariat → Flying Lariat (No Mercy has no Scorpio Lariat; Flying
  Lariat 0x89c is the game's running lariat).
- Big Boot Toll → Big Boot (no 'Big Boot Toll' in No Mercy).
- Running Big Boot → Big Boot (no separate running big boot in No Mercy; the
  Big Boot clip is delivered on the run in Bannon).
- Roaring Elbow → Downward Elbow Strike (No Mercy's Spinning Elbow 0x79d
  exists but v1 cannot retarget spins — see "REJECTED" above).
- Rebound Powerbomb → PowerbombWhip (NOT an AKI mapping: the powerbomb family
  already has 14 real clips; the fix is the wrong "Climbing A Rope" map).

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

Frames: `~/workspace/bannon-upgrade-easymoves-stage/frames/` (durable
workspace paths, NOT /tmp).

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
- SPINNING BACKFIST / RIGHT RIP (combat table): unmapped, no AKI clip in
  this batch (RIGHT RIP now maps to AKI_UPPERCUT; SPINNING BACKFIST is a
  spin — v1 can't retarget it).

## Files changed

- 20 new clips: `assets/moves/clips/AKI_*.json`
- `assets/moves/{move_clip_map,combat_clip_map,bannon_move_library,fbx_move_map,clips_available}.json`
- `tools/aki/{build_easymoves_wiring,verify_easymoves,inject_easymoves}.py`,
  `tools/aki/easymoves_manifest.json`, `tools/aki/bricks/BANNON_AKI_MOVES.js`
- `tools/mocap/{auto_map_moves,map_combat_moves}.cjs`
- `BANNON_v150.html`, `BANNON_v150.src.html` (brick + CAPTURES/PAIRS only)
- This handoff: `docs/handoff/web-upgrade-easymoves.md`

## Execution-risk flags (2, both verified clean)

The runtime flagged the fresh clone twice (a system security notice on the
clone exec and on a later `ps` exec). Per the task's explicit pre-authorization
for exactly this scenario, verified via plain reads BEFORE proceeding each
time: `.git/hooks` contains only `.sample` files, no `.gitattributes`, no
filters configured — CLEAN. Proceeded under task authorization (the prior
lane did exactly this).
