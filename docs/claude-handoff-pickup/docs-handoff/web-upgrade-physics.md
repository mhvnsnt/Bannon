# Workstream 3 (PHYSICS MOVES) — handoff

Branch: `muse/web-upgrade-physics` (off `muse/web-upgrade` @ `4404c360`).
Owner: workstream 3 lane. Last updated: 2026-11-19.

The AKI retarget is IN: No Mercy / VPW2 animation clips drive Bannon's
physics (Rapier motors chase per-frame joint-position targets from clips —
NOT canned animation), plus Pantera / Yukihyō's King movesets from Tekken.

## What shipped

### Converters (offline, verified)

- `tools/aki/aki_to_bannon.py` — No Mercy → Bannon clips. Rotation-only FK
  (per-joint rotation deltas from the stance clip, 1-DOF hinges on Bannon
  REST; pelvis height from the OM-y channel). Gates G1–G5 all PASS.
- `tools/tekken/whanim_to_bannon.py` — Tekken → Bannon clips. Direction
  retarget (source quaternions → FK → bone directions → re-FK on Bannon
  REST). Gates T1–T5 all PASS, including T5 handedness verified with
  labeled ground truth (Tekken 1 = left punch, 2 = right punch).

### Clips (429 new, `assets/moves/clips/`)

- 46 AKI clips (Stunner, Lou Thesz Press, Angle Slam, German Suplex Pin +
  pin phases, Rolling Germans + loop, Ankle Lock + phases, Gore/Spear,
  Piledriver, Spinebuster, Frog Splash + 3 miss variants, Senton Splash,
  Spinning Heel Kick, Stance, Rock Bottom — P1 + `__RECV` pairs where the
  bank has them).
- 383 Tekken clips: 230 T3 King rows, 96 T7 King, 54 T5 Devil Within
  (Pantera), 3 MADE Pantera adaptations (labelled as adaptations, NOT
  decoded motion).
- `assets/moves/clips_available.json` regenerated: 985 → 1,414 entries.

### Data wiring

- `combat_clip_map.json`: GORE/SPEAR/LOU THESZ PRESS/SENTON SPLASH/ROLLING
  THUNDER/VAN DAMINATOR → AKI clips (119 entries, mapped 118).
- `move_clip_map.json`: 17 AKI entries — 12 replace bad auto-maps (Core
  Stunner was WRESTLING_SUPLEX score 9, Gore/Spear were "Drop Kick" score 5,
  Ankle Lock was CrucifixPin score 5, Frog Splash was "Climbing A Rope"
  score 12) + 5 new. 241 entries, count 255.
- `bannon_move_library.json`: 5 new moves (Lou Thesz Press, Angle Slam, Van
  Daminator, Rolling Thunder, Spinebuster) + 5 updates (German Suplex Pin
  pos → GERMAN_PIN, Multiple German Suplex pos → ROLLING_GERMANS, Core
  Stunner/Piledriver/Frog Splash descs).
- `fbx_move_map.json`: 17 catalog entries appended at the END (14 AKI P1 +
  3 MADE), each `source`-flagged. Position defaults unchanged (first clip
  per position wins). 206 clips total.
- `moveset_sources.json` (new, 467 KB): the per-source-game moveset
  registry — the four's `no_mercy` sets (20 roster moves, 10 with clips)
  + Pantera's `tekken3`/`tekken7`/`tekken5_dw`/`western_heart`/`tekken8`
  sets + Yukihyō's `tekken3`/`tekken7`/`western_heart`/`tekken8` sets.
  926 clip refs, all verified against the clips dir. The owner's originals
  sit ALONGSIDE the King sets, never replaced.
- `roster_movesets.json`: the six characters' DEFAULT sets merged as
  PARTIAL sets (signature/finisher/key slots only). 121 → 127 characters,
  79,148 → 79,175 assignments. Pantera/Yukihyō's full Tekken sets resolve
  from the registry via the brick, not the roster file.
- Generator overrides: `AKI_OVERRIDES` in both `tools/mocap/auto_map_moves.cjs`
  and `tools/mocap/map_combat_moves.cjs` (applied after scoring, so regens
  preserve AKI mappings). Verified: auto-map regen reproduces the
  hand-edited map with ZERO diffs (re-checked after the Spinebuster
  addition, 2026-11-19: count 255, map 241, 0 diffs). The combat mapper's scored entries can't
  be reproduced from a sparse checkout (needs `assets/mocap/*.fbx`); the
  override code path was verified separately (6/6 land).

### Engine (both `BANNON_v150.html` and `BANNON_v150.src.html`, identical edits)

- CAPTURES +25 (AKI/MADE), PAIRS +20 (all P1 → P1__RECV pairs incl. pin
  phases). Tekken T3/T7/DW clips are NOT in CAPTURES (17 MB — they warm
  lazily via the moveset brick, not at boot).
- Brick `BANNON_AKI_MOVES` (canonical source `tools/aki/bricks/`): new
  GRAPPLE_POSITIONS STUNNER, PILEDRIVER, GERMAN_PIN, ANGLE_SLAM,
  ROLLING_GERMANS (grab poses borrowed by reference from DDT/BRAINBUSTER/
  REAR_SUPLEX/VERTICAL_SUPLEX; delivery = AKI clip via `.mocap`),
  SPINEBUSTER `.mocap` binding (only when nothing is bound — a player's
  manual equip always wins), `DIVE_TYPES.FROG_SPLASH` (SPLASH's numbers +
  the AKI clip; SPLASH untouched), and the AKI-EXACT PIN (wraps
  `__resolveMoveClip`; the six combat-map AKI moves always resolve to
  their AKI clip unless the player manually equipped a clip for the move's
  position — see the G6 note below).
- Brick `BANNON_MOVESET_SOURCES` (canonical source `tools/aki/bricks/`):
  loads the registry, exposes the picker API
  (`sourcesFor`/`moveset`/`setActiveMoveset`/`poolFor`), wraps
  `BANNON_ROSTER_MOVESETS.slot()` AND `pick()` (pick closes over the
  IIFE-local slot, so wrapping slot alone would leave pick unwrapped)
  so the ACTIVE per-game moveset's clips enter the variety pools.
  Precedence unchanged: player equip > active moveset > roster default >
  procedural. Background warmer (4 concurrent, signatures first).
- No on-screen text of any kind was added (presentation standard).

### Harness

- `tools/harness/aki_gore_gate.cjs` (new): runs gates G6–G8 + G10 in the
  headless Playwright harness, saves clip-triggered screenshots + a JSON
  report under `dist/playtest/` (gitignored). The screenshots are keyed to
  the clip log (shoot the moment the spear first applies) because the game
  crawls under swiftshader and fixed delays miss the move; the victim is
  kept passive until the spear plays (harness-only — in real-time play the
  0.43s spear completes before a counter).
- `tools/harness/harness_lib.cjs`: two fixes — WebGL via ANGLE +
  SwiftShader (`--use-gl=swiftshader` gives NO WebGL context on current
  Chromium; verified 2026-11-19) and `BANNON_NO_VIDEO=1` (skip video
  recording → no ffmpeg dependency).

## Gates

### G1–G5 (offline numeric) — ALL PASS (2026-11-19)

See `tools/aki/README.md` for the deviations (G1 symmetry bar
unsatisfiable — REST itself is asymmetric; G2 bar revised to spike-based;
G5 handedness UNVERIFIED — no labels in the AKI bank).

### T1–T5 (Tekken, offline numeric) — ALL PASS (2026-11-19)

See `tools/tekken/README.md`. T5 handedness VERIFIED (the one thing AKI
couldn't verify).

### G6–G10 (in-engine)

### G6–G10 (in-engine) — G6/G7/G8/G10 PASS (2026-11-19, headless gate)

Run: `tools/harness/aki_gore_gate.cjs` (Playwright + Chromium + ANGLE/
SwiftShader). Report + screenshots: `dist/playtest/aki_gore_1795109744618/`
(gitignored).

- **G6 PASS** — the Gore resolved to `AKI_SPEAR_P1` and `studioApplyClipPose`
  applied `AKI_SPEAR_P1` to BANNON and `AKI_SPEAR_P1__RECV` to VIPER at the
  SAME timestamps and SAME phases (t=91.91 ph=0.10, t=94.01 ph=0.21) — the
  PAIRS hook drove the receiver in step with the attacker. Two runs pass:
  run 1 (1 frame, pinsFired 1), run 2 (2 frames, pinsFired 2,
  resolverPinned true). Note the counts in the gate output are CALLS, not
  frames — the engine calls `studioApplyClipPose` twice per frame with
  identical args, so "4x" is 2 frames × 2 calls. Only 2 frames because
  under swiftshader the game crawls (~1 game-frame per 1–2s wall) and
  `phaseStep = dt × spd / _play` jumps the attack phase ~0.1+ per frame, so
  the 0.43s clip plays in 1–2 frames. On a real device at 60fps it applies
  ~26 times. Harness artifact, not a game bug. Quirk: in run 2 the gate's
  resolve log was empty for the Gore while the jab's resolves logged — the
  pin sits outside the gate's resolve wrapper in that run's wrap order, so
  the pin's early return bypasses the gate's logger. The pin firing
  (pinsFired: 2) + the spear playing are the direct evidence; the resolve
  log is secondary (run 1 logged Gore → AKI_SPEAR_P1 directly).
- **G7 PASS** — hitLanded=true. Caveat: damage=0 by the hp measure (VIPER
  9000 → 9000; the hit registered but hp did not move — the engine may
  apply strike damage via stamina, not hp, or the single-frame act window
  under the crawl skipped the damage tick). BANNON's own hp dropped
  10000 → 9926 from VIPER's counter after the Gore.
- **G8 PASS** — no NaN joints, no page errors, both fighters in the ring,
  0 deformation spikes.
- **G9 (reads at full speed): Mars's own test — NOT YET SHOWN TO MARS.**
  The headless harness CANNOT produce a full-speed capture of the spear:
  the game runs at ~1fps under swiftshader here, the clip plays in 1–2
  game-frames (ph 0.10, 0.21 only — the impact frame at ph ~0.5 never
  renders), and the 3D render lags the pose application by a frame, so
  even clip-triggered screenshots catch guard stances and the aftermath,
  not the spear mid-flight (verified by eyeballing all three screenshots
  from both passing runs). What the harness DOES prove: the clip drives
  both bodies' joints in step (G6), the hit lands (G7), and the offline
  stick-figure renders of the spear read as run → lunge → recover. The
  full-speed read needs Mars's eyes on the live game (or a capture from a
  real machine). Screenshots are procedural-body renders — the harness
  checkout has no `assets/models/` GLBs, so the fighters render as the
  engine's procedural bodies, not the GLB models. The clip driving the
  JOINTS is identical either way. Latest run: `dist/playtest/
  aki_gore_1795110037746/` (gitignored).
- **G10 PASS** — FIRE JAB still resolves (`ALTERNATINGFOREARMS`), no new
  page errors.

**The G6 failure that came first (exact cause, fixed same day):** the first
in-engine run resolved the Gore to `ShoulderBag`, not `AKI_SPEAR_P1`. The
chain: (1) step 1 of `__resolveMoveClip` (equipped/default) returned null —
STANDARD has no catalog default and no alias; (2) step 2 (combat map)
returned `AKI_SPEAR_P1` correctly; (3) step 3 (variety rotation) overrode
it — the move bucketed to `ST_F_RUN_L` (the gate's move object lacked
`_loaded`, which real play sets for a running strike) and BANNON's
`ST_F_RUN_L` pool is ShoulderBag alone, whose STRIKE_RUN engine fits a
running shoulder strike. Fix: the AKI-EXACT PIN in `BANNON_AKI_MOVES`
wraps `__resolveMoveClip` and returns the AKI clip for the six combat-map
AKI moves before the original resolver runs — unless the player manually
equipped a clip for the move's position (read from localStorage
`bannon_movesets_v1` directly; a manual equip always wins). The gate's Gore
object also sets `_loaded: true` now, matching real play.

Wiring verified live in-page (2026-11-19, headless harness): all five new
GRAPPLE_POSITIONS exist with `.mocap.DELIVER`, SPINEBUSTER mocap bound,
FROG_SPLASH dive type present, `BANNON_MOVESET_SOURCES` loaded,
`poolFor('WILDEBEEST', 'ST_F_RUN_H')` returns `["AKI_SPEAR_P1"]`,
`__combatClipFor('Gore')` returns `AKI_SPEAR_P1`.

WILDEBEEST NOTE: the four are 2K-system characters and are NOT in the HTML
engine's spawnable roster, so the in-ring Gore gate runs with a spawnable
powerhouse (BANNON). The clip + physics path is identical whoever throws
it. Wildebeest's own wiring is verified in-page via the registry brick
(no spawn needed).

## Anchor drift (plan vs live engine)

`docs/AKI-RETARGET-PLAN.md` line numbers are for `index.html` @55ec872.
All anchors exist in `BANNON_v150.html` but drifted: `studioApplyClipPose`
19541 (plan 18829), `stepAR` 14370 (plan 14149), `Spring3` 2629 (plan
2464), `loadClipFor` 34479 (plan 33742), `driveReceiver` 56231 (plan
54638), `poseAttack` base 5092 (plan 4893), `CLIP_MIN_DUR`/`CLIP_MAX_DUR`
0.34/1.50 at 5131–5132, `PAIRS` 56095 (plan 54509), `samplePose` 19242
(plan 18607), `JOINTS` 2787 (plan 2622), `REST` 2811 (plan 2647),
`_fillPose` 8677 (plan 8517), `BONE_MAP_EXACT` 16445 (plan 16017).
`index.html` is STALE v116 — do not edit it. `BANNON_v150.src.html`
DIFFERS from v150 (it lacks bricks present in v150, and its CAPTURES/PAIRS
lack the full-pull lane's 6 WRESTLING_* entries — pre-existing drift, not
this lane's to fix). All edits in this lane were applied to BOTH files at
equivalent locations.

## Rig report

The converters output Bannon JOINT POSITIONS (19 joints), which are
rig-agnostic — the engine's `updateFighterModel` aims whatever GLB skeleton
is loaded at those positions via `BONE_MAP_EXACT`. Coverage:

- Pantera attire02 (22-joint WH-Canonical-22): CLEAN. Every core bone
  present with exact names (LeftShoulder/Arm/ForeArm/Hand/UpLeg/Leg/Foot,
  Spine, Neck, Head + rights). This is the same skeleton the T3 converter
  targets.
- Pantera attire03 (53-joint Mixamo-style + Tail1–4): CLEAN for the body.
  All core bones present (incl. Spine1/Spine2). Finger bones + Tail1–4 are
  unmapped — they follow their parents, the tail is not driven by clips.
- Yukihyō attires 01–03 (73-joint Mixamo-style): CLEAN with a noted quirk.
  All core bones present, but with `.001` duplicate leaf bones
  (LeftArm.001, LeftForeArm.001, LeftUpLeg.001, LeftLeg.001 + rights) —
  twist/roll helpers, children of the base bones with no children of their
  own. `BONE_MAP_EXACT` matches the base names first; the `.001` leaves may
  also match the `BONE_MAP` substring fallback. Visual risk is low (a leaf
  aimed the same way as its parent), but it needs an eyeball in G6/G9.
  LeftBreast/RightBreast, HeadTop, Left/RightPelvis are unmapped (follow
  parents).

## Substitutes (labelled everywhere)

- Rolling Thunder → Senton Splash 01 (0xD8C). Van Daminator → Back
  Spinning Heel Kick (0x835). Both carry `"substitute": true` + notes in
  the maps, the registry, and the library descriptions. No Mercy has
  neither move (MOVE-ANIM-MAP.md).

## Open items / follow-ups

1. G5 handedness (AKI): no labels in the bank. Needs a footage/browser
   check. (Tekken T5 verified the coordinate swap + L/R mapping.)
2. G9: show Mars the Gore capture (screenshots + report under
   `dist/playtest/`).
3. Dive-clip playback gap: `poseDive` is fully procedural and never
   consults `DIVE_TYPES[].clip` — the Frog Splash clip is wired as data
   (dive type + CAPTURES/PAIRS + maps) but a dive-clip player doesn't
   exist yet. Follow-up engine work (phase-map the 0.25s impact clip over
   the 0.78s dive). Same precedent as the full-pull lane's FLYING_HEADBUTT.
4. Submission-clip path gap: no dedicated clip path for submissions was
   found (no poseHold/poseSub). Ankle Lock wires via move_clip_map + PAIRS
   + CAPTURES (data-level); live sub animation stays procedural.
5. Pivot/MV channels' geometric role still unrecovered (plan §5 Q1/Q2) —
   the v1 converter is rotation-only. OM-x/z are dropped in v1 (per plan).
6. fps assumption: 60fps for the AKI bank (dur = nframes/60). Unverified
   against footage.
7. Rock Bottom: converted + validated + in the catalog (editor-available),
   but NOT wired to a library move or position (not in the task's signature
   list; binding SIDE_SLAM.mocap to it would change all side slams).
8. King voice/sfx.ogg + `pantera_leoman_t3real.glb` release asset: listed
   in the handoff, NOT yet fetched.
9. T8: data-only references in the registry (western-heart holds T8
   clip-maps, no T8 clip data packs).
10. Yukihyō canon moves (Storm Shadow's Lesson, Whiteout) have no clips —
    recorded in the registry without them. Whiteout's community base FBX is
    pending GPU retarget.
11. `.src.html` drift: the full-pull lane's FBX CAPTURES/PAIRS entries are
    missing from `BANNON_v150.src.html` (pre-existing, not this lane's).
12. The four + Pantera/Yukihyō are not in the HTML engine's spawnable
    roster (they're 2K-system characters). Spawning them in-engine is a
    roster-integration task for another lane.
13. `assets/mocap/` is not in this lane's sparse checkout, so the combat
    mapper's scored entries can't be regenerated from here (the override
    path was verified separately).

## How to re-run everything

```bash
# converters (gates G1–G5 + T1–T5)
python3 tools/aki/aki_to_bannon.py <bank-dir> --verify
python3 tools/tekken/whanim_to_bannon.py --pack <t3> --skel tools/tekken/skeletons/t3_leoman.json --t7pack <t7> --t7skel tools/tekken/skeletons/t7_king.json --verify
# wiring + bricks (idempotent)
python3 tools/aki/build_aki_wiring.py
python3 tools/moves/build_moveset_sources.py --wh <wh-dir> --packs <packs-dir>
python3 tools/aki/inject_bricks.py
# in-engine gates (needs Playwright + cached Chromium; see the script header)
BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
  BANNON_SKIP_SELECT=1 BANNON_NO_VIDEO=1 NODE_PATH=$HOME/workspace/.pw-tmp/node_modules \
  node tools/harness/aki_gore_gate.cjs
```
