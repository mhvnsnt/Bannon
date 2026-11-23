# BANNON animation wiring — log

Workspace draft bricks, 2026-11-22. Landing-ready for the repo; **NOT pushed,
NOT merged**. Gated on PR #130 (move-execution seam, stacked on #117, Mars
reviews first). Nothing here was pushed to any repo and nothing was re-decoded.

## Bricks (in `~/workspace/bannon-models-perfected/wiring/`)

| File | What it is |
|---|---|
| `clip-resolver.mjs` | Clip resolver: move id -> decoded clip JSON(s) by hash, with named refusals (never a generic fallback). Includes the FNV-1a-64 + BANNON_K26 conversions, rig-mapping check, finisher-slot resolver, a small forward-kinematics pass, and `detectImpactFrame`. |
| `move-execution-seam.mjs` | `ExecuteWiredMove` flow + `PoseLedger` (one writer per bone) + the wave-3 regression check. Deterministic, timer-free; clips arrive via an injected `clipStore`, timing via injected engine hooks. |
| `resolver-data.mjs` (+ `.json`) | Generated tables, verbatim from `MOVESET_CREATOR_MOVES.json`, `clips.json`, `skeleton_ref_26.json` and `decoded/raw`. Do not hand-edit; regenerate. |
| `harness.html` | Small HTML harness: runs CDG2 end-to-end against the real decoded clip JSONs via fetch, with a stub engine. Also runs the empty-slot refusal and the Rainmaker bind-pose run. |
| `test-headless.mjs` | Headless test: `node test-headless.mjs`. Runs the resolver, FK, impact, seam and harness checks against the real clip JSONs on disk, including the harness.html module script under a DOM stub with a disk-backed fetch. |

## Headless test result

```
node --check clip-resolver.mjs move-execution-seam.mjs resolver-data.mjs test-headless.mjs
  -> ALL CLEAN
node test-headless.mjs
  -> RESULT: 72 passed, 0 failed, 1 advisories.
```

The 1 advisory is the hips-band note below — expected, explained, not a failure.

What the test proves (all against real clip JSONs on disk, not fixtures):

- Resolver: 35 moves, **27 resolve, 8 refuse** (see below).
- Rig mapping: CDG2 clip maps 72/73 tracks to finn-2019 (the 1 unmapped track is
  hash `9A7CE19BAA54C278`, which names no joint in `skeleton_ref_26.json` and is
  in every decoded clip). A synthetic clip with the J_Hips track removed refuses
  with code `rig-mapping`, naming J_Hips. Unknown rig refuses `rig-unknown`.
- FK (JS) reproduces the Python-measured CDG2 numbers exactly: foot height
  142.8/140.5 cm at f0, hips 232.5 cm at f0, clip-end feet 0.103/0.111 m and hips
  1.026 m, matY 133.3 cm, segment cuts f175/f225.
- Impact frames recomputed from real data match the recorded table for all 4
  staged moves (see below).
- Seam, CDG2: damage exactly once at f225; ends at clip end f345 (`clip-end`,
  not a timer); a physics settle at f300 ends the move early instead, damage
  still once at f225. Empty finisher slot refuses `no-finisher-assigned`;
  wrong finisher in the slot refuses `finisher-slot-mismatch`; defs-only refuses
  `defs-only`; unmeasured impact refuses `no-impact-frame` (Rainmaker) unless
  `preview:true`, and preview applies NO damage. Rainmaker preview plays with
  the receiver in labelled bind pose. Stinger executes with the
  `anchor-degraded-shared-origin` flag. Rope Walk damages at f225.
- Pose ledger: all 1038 procedural aim attempts during the CDG2 clip
  (3 bones x 346 frames) blocked, zero writes; aims allowed again after release.
  Double-claim of one bone on one rig throws; the same bone on the other rig is
  a separate claim (attacker and receiver both drive a J_Hips).

## Resolver outcome: 27 resolve, 8 refuse (of 35)

- **Resolved (27):** every move with status `decoded` in
  `MOVESET_CREATOR_MOVES.json`. Attacker = the moveset primary clip (lowest
  Adef slot in hand), except Standing Shooting Star Press Kamigoye, whose
  moveset primary is a *receiver* clip (`55144b000`), so the attacker is the
  longest attacker clip a100 `9BC5551FA59FB860`. Receiver = bracket-stem match
  first (same stem, a->b; 13 moves), else the `clips.json` longest-to-longest
  pair — explicitly NOT game-verified (5 moves: CDG2, Rainmaker 5, Raintrigger 2,
  Remigiri, Rope Walk). **18 resolved moves have a receiver clip; 9 have none**
  (Naomi's Extended Letter, Overwatch, Psychosurgery, Rainmaker, Rainmaker 3,
  Raintrigger, Resident Evil, Snap Snatch Northern Lights Bomb, Threetrigger) —
  those play with the receiver in labelled bind pose. **17 attackers carry a
  J_Opponent track; 10 do not** (all 64-track and 26-track clips) — those degrade
  to the assumed shared-origin join, flagged, not refused.
- **Refused (8, all `defs-only`, fallback `none`):** Middle Rope Bomaye (stock
  motion 40960), Military Press GTS (40942), Project Angle (40943), Sacred
  Silence (40948), Saiba Express (40941), Sandie Driver 3 (40951), Standing
  Lawn Dart (40947), Switchblade Combo (40962). No `.clip` files shipped; they
  reuse stock 2K26 clips by ID. Listed as unresolved with their stock motion
  ids. No clip was invented for any of them.
- Every decoded clip carries exactly one unmapped bone track
  (`9A7CE19BAA54C278`); it is never a required bone and never blocks resolution.
  All 27 resolved attackers have every required bone (J_Root, J_Hips, Spine1/2,
  Chest, Leg/Knee/Foot L/R). Powerbomb H-Bomb 1 and 2 share one decoded file
  (`1145318C3C435AC2` — the sources differ only in the motion-id header byte).
- Rig-mapping note: the check covers the 166-joint `skeleton_ref_26.json` name
  table (the table `demo.html` uses). The GLB rigs carry more joints (Finn 177,
  Big Cass 175); the extra GLB-only joints are not verifiable from workspace
  data and are not assumed.

## Impact frames (4 staged moves, 60 fps)

Method: FK world positions from the real clip data. Segment cuts are 1-frame
|dJ_Root Y| > 40 cm (CDG2 f175/f225, Rope Walk a000 f190/f223, SSS f14,
Stinger f210/f211) — root-Y "steepest descent" is a cut, NOT impact.
Distance = minimum over attacker feet/hips/chest -> receiver hips/chest, with
the receiver joined via the attacker clip's J_Opponent anchor (or an assumed
shared origin where no J_Opponent track exists). Contact range is <20 cm.
**None of the four reaches contact range**, so only one timing is clear.

| Move (motion) | Impact frame | Method | Verdict |
|---|---|---|---|
| Coup De Grace 2 (54889) | **f225** (3.75 s) | First foot contact with mat level in the post-cut landing segment (both feet 8.4 cm above mat at f225; footL min 8.3 cm at f226) | FLAGGED — no clear impact frame. No slot-matched receiver exists (no `45139b000` shipped); cross-slot receiver closest approach is 42.6 cm (footR->receiver hips) at f241, 16 frames later. Receiver hips-drop onset fires at f27 — the receiver clip falling from standing, 200 frames before the landing, NOT a reaction. Best estimate f225; not verified contact. |
| Rope Walk CDG (40944) | **f225** | Inherited: Rope Walk a001 (`D58757125E448A96`) decodes sample-identical to the CDG2 attacker clip, so its first foot contact is the same f225 | FLAGGED — no clear impact frame for the move as a whole. Adef slot-0 rope-walk segment `61000a000` (200f) is missing/undecoded; the only slot-matched pairs (a030<->b030, a040<->b040) are rope-walking only (feet never below 136.5 cm above the mat) and contain no impact; the stomp clips (a000 491f, a001 346f) have no receiver. f225 is the stomp landing on the a001 timeline. |
| Standing Shooting Star Kamigoye (55256) | **f124** (2.07 s) | Min over all attacker-body -> receiver-body FK distances, via-J_Opponent join, true slot-matched pair a100<->b100 (both 418f): footR->receiver hips 31.3 cm at f124 | CLEAR TIMING (confidence medium). Sharp V: footR->receiver hips 121 cm at f80, 32 cm at f125, 209 cm at f140; footL->receiver hips 34.0 cm at f121; hips->hips 39.5 cm at f129; attacker hips nearly touch mat (8.7 cm) at f153. Caveat: 31.3 cm never reaches contact range, so f124 is a sharp closest approach, not verified body contact. Receiver hips-drop gives nothing — the receiver is already lying (hips ~12 cm) through the window and stands up only at the end. |
| Stinger Splash (55257) | **f218** (3.63 s) | Chest-to-chest closest approach (splash is chest-first), true slot-matched pair a000<->b000 (both 410f) | FLAGGED — no clear impact frame. Chest-to-chest sits on a flat 44–51 cm plateau from f50 through f220 with no V-shaped dip (min 43.1 cm at f218 is a plateau point, not an event); the attacker clip is 64-track with NO J_Opponent track, so the join is an assumed shared origin, unproven; receiver root teleports at f209/210/249 sit inside the window, so f218 may belong to the butterfly-suplex segment, not the splash. Best estimate f218. |

Other 23 resolved moves: impact frame `null`, reason `not-measured`. The seam
refuses them as damaging moves (`no-impact-frame`) until their impact frames
are measured the same way; `preview:true` plays them with no damage.

Notes that shaped the method (all measured, not assumed):

- J_FootIK tracks are all-zero t in the decoded data — useless as a foot signal.
- Receiver J_Root t is all-zero in the CDG2 / Rope Walk / SSS receiver clips
  (the receiver's motion is all limb/spine rotation in its own root space), so
  receiver root-Y drop onset does not exist for those moves.
- The `clips.json` longest-to-longest pairing crosses Adef slots (e.g. CDG2's
  slot-0 attacker paired with a slot-50 receiver). The resolver prefers
  bracket-stem matches and flags longest-to-longest pairs as unverified.
- SSS's moveset primary is a receiver clip; the resolver corrects to attacker a100.
- The demo's matY rule (median J_Root Y over the last 25% of frames) was
  re-verified in JS: CDG2 matY 133.3 cm.

## Pose-ledger numbers (wave-3 regression check, CDG2 clip data)

Measured by the seam from the real CDG2 clip (`3F4D42E950B75DE4`, 346f), at clip end:

| Check | Measured | Band / regression value | Result |
|---|---|---|---|
| Feet height above mat (clip end) | **0.103 m (L) / 0.111 m (R)** | 0.06–0.17 m | PASS |
| Regression absent | feet 0.103/0.111 m, hips 1.026 m | feet must not be 0.52–0.70 m; hips must not be 1.18 m | PASS — no float |
| Hips height above mat (clip end) | **1.026 m** (settled landing-segment mean **0.963 m**) | 0.91–0.96 m | ADVISORY |

The hips advisory is not a ledger failure. The CDG2 clip ends standing tall:
hips are 0.87 m in the landing crouch (f225–235) and rise to 1.026 m at f345
as the attacker stands up out of the stomp; the landing-segment settled mean
is 0.963 m, inside the band. What the check proves — and the held pose equals
the clip's own end pose exactly — is the absence of the wave-3 regression
signature (whole-body float from an unremoved top-rope/matY offset). The band
describes the settled landing pose, not the final frame. A clip ending in a
crouch would sit inside the band at its final frame; the seam reports both
numbers so a reviewer can see which case applies.

Ledger behaviour (CDG2 run): 1038/1038 procedural aim attempts blocked during
the clip, zero writes to clip-owned bones; all 15 driven attacker bones (and
the receiver's) released at clip end; procedural aims allowed again after release.

## What is still blocked

In plain words — none of these is solved by these bricks, and none is claimed solved:

- **PR #130 / #117 and Mars's review.** These bricks are the draft for that
  seam PR, stacked on #117. Nothing here is merged; the repo-side review,
  rebase and merge are still ahead, and Mars reviews #130 first.
- **Root motion (PR #148, 2K19 J_Hips).** The seam plays clips with J_Root held
  on the mat, per BANNON_K26. True root motion (J_Hips-driven travel, the
  2K19 work in #148) is not in these bricks; a move that needs the attacker to
  travel across the ring under clip control still needs that work.
- **2K26 bank decode.** Only 97 of the 2K26 clips are landed in the repo and
  169 decoded; 4,779 clips are not yet decoded. These bricks cover the 27
  mod-pack moves (135 unique decoded clip JSONs in hand). The rest of the 2K26
  banks still need decoding before their moves can resolve here — the resolver
  will refuse them with `no-decoded-clip` until then. (2K19: 973 clips in Bannon
  format; VPW2 PR #128 merged, 6,291 clips; KoC2: 0 decoded; Tekken: 383
  partial, single-fighter, no receiver — all out of scope here, untouched.)
- **Paired-receiver verification.** The longest-to-longest pairing is NOT
  game-verified, and 3 of the 4 staged impact frames are flagged not-clear for
  that reason (plus Stinger's missing J_Opponent track and Rope Walk's missing
  rope-walk segment). Real verification needs the Adef slot pairing confirmed
  against the game, and the missing `61000a000` rope-walk segment decoded.
- **Side-by-side viewer (PR #147)** and the **150 baked clips (PR #352, data
  half only)** are separate open work; these bricks do not cover them.
- **Impact frames for the other 23 resolved moves** are not measured; the seam
  refuses them as damaging moves until they are.
- **Stance after release** (frame 0 of chop clip 4662) could not be measured
  from workspace data — clip 4662 is not decoded here — so the post-release
  stance blend is unmeasured; the harness checks the clip-end hold only.
- **GLB-only joints:** Finn (177) and Big Cass (175) carry joints outside the
  166-name `skeleton_ref_26.json` table; rig mapping covers the 166-name table
  only. If a clip ever drives a GLB-only joint, the mapping check cannot see it
  from workspace data.
