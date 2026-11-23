# Bannon — animation seam + retarget + paired moves (Coordinator lane A)

Date: 2026-11-22/23. Owner: mhvnsnt. Repo: mhvnsnt/Bannon, branch muse/web-upgrade
(main head eb352e4 per brief; PR #409's base was 6acbbaa1 — see §7).
Work dir: `~/workspace/bannon-anim-seam/` (bricks, tests, FK scripts, renders).

## 0. Headline — honest first

**Retarget is implemented and verified; paired slots are FK-solved; the seam
now has clip-driven impact for all 27 mod moves. Nothing new plays in a live
match yet.** Only the chop (4662) is live in a match. These bricks are
workspace code, headless-tested (19/19), rendered + eye-checked (4 paired
renders, see §5). Landing is a PR to muse/web-upgrade (§7); splicing into
`BANNON_v150.html` and deploying is VM-lane work (connector is text-only,
the live HTML is 8 MB — stated plainly, not attempted). Do not claim a move
works in the game until a VM lane splices, deploys, and verifies it live.

## 1. Move-execution seam — PR #130 status (read live)

- PR #130 "M5: move-execution seam — wired moves play with Bannon physics",
  **open**, draft false, merged false, mergeable_state unstable, head
  `muse/m5-physics-seam` @ `0a3ab68a`, base `muse/w5-northstars-wiring`
  (stacked on #117), 3 commits, +1780/−7, 14 files, created 2026-11-19,
  updated 2026-11-19 (no activity since). Body: four gates (lift / struggle /
  exertion / balance), Shot Caller, proof set of 10 AnimId-linked moves;
  native test written but **not run**; UE compile blocked (no toolchain);
  M2 linkage (171 rows without AnimId) still owed. No merge until owner reviews.
- This lane does NOT touch PR #130. It builds the workspace implementation
  that lands under it: `seam.js` (v2) requires v1 (`bannon-fix-sweep-100/
  move_execution_seam.js`) and extends it — v1's fail-closed rules stay in force.
- Sibling-lane change found live while this lane ran: v1's idle slot is now
  WIRED (VPW2 anim_1A92 → `bannon-vpw2-batch/clips/VPW2_1A92.json`, 10f,
  pelvis height constant 0.9167 m, loop_gap 0; `locomotionState(0)` returns
  ok:true). Walk/run are still empty and still refuse. §4 has the detail.

## 2. Retarget — toBannonClip() implemented (retarget.js v2.0.0)

Replaces the stub in `tools/bricks-2k26/BANNON_CLIPS2K26.html` v1.0.0/1.1.0
and `bannon-show-mode-play/bricks/270_clips2k26.js` that returned
`{ok:false, reason:'retarget-pending'}` for every clip.

- FK + rotation-frame retarget, 2K26 skeleton space (166 joints, cm, +X left,
  −Y up, −Z forward, absolute local quats [w,x,y,z], local t = rest_t + clip
  offset) → Bannon/glTF (metres, p=(x,−y,−z)/100, q=(w,x,−y,−z) = RotX(180°)).
  Conversion is proven (Finn record: translations agree to 0.01 cm, rest
  quaternions to 0.0°). Browser-safe FNV-1a-64 (TextEncoder, Buffer fallback).
- Output Bannon clip: `{dur, fps, frames, usableFrames, keys:[{t, root:{p,q},
  pose:{joint:{p (glTF m offset), q (glTF quat)}}}], vectorDelta, verification,
  warnings}`. Root motion is a root-node transform, NOT a J_Root bone pose.
  Per-bone translation offsets are KEPT (J_Hips offset is +108.7 cm at CDG2
  f213, cancelling its rest — dropping offsets would break the pose).
- JS FK verification, checked against the Python FK numbers:
  - CDG2 attacker `3F4D42E950B75DE4` (346f, 73 tracks): **rigid-bone spread
    0.0 cm**, root jumps **68.7 cm @f175, 94.7 cm @f225** flagged, frozen
    below-mat tail detected (root Y > +50 cm for 10+ frames) → **usable
    225 frames**, tail truncated. Root at f213 = (0.079, 0.726, 2.178) m,
    matching Python FK to 0.01 m. J_Root→J_Hips excluded from the rigid
    check (animated pelvis translation, not a rigid bone).
  - Kamigoye attacker `E19FE150CC7A0B29` (411f): 411 usable, **zero root
    jumps**, spread 0.0 cm. Chaotic attacker `0B92C15F0B5CC4A5` (278f):
    278 usable, zero attacker root jumps.
  - Unmatched hash `9A7CE19BAA54C278` recorded and skipped (identity throughout).
- Fail-closed: bad clip shape, missing skeleton, or no J_Root track returns
  `{ok:false, reason}` — never a fabricated pose.

## 3. Paired moves — adef slot transforms (fk_paired.py → paired_placements.json)

Method: FK both clips (fk_verify.py math), glTF metres, x180 conversion.
Two things the task brief assumed are WRONG, measured here:

- **J_Opponent is NOT a slot transform.** In the CDG2 attacker clip its world
  position is CONSTANT (7.6, 133, −302.9) 2K cm — 133 cm BELOW the mat — at
  every frame; in the receiver clip it wanders with Y=0. It is the opponent's
  authored position in the source game's recording frame, not a placement
  offset. Slots are FK-solved below; J_Opponent is never read as one
  (retarget.js skips the track; paired_placement.js documents this).
- **The 'vector' track is NEVER posed.** Its t is pure-Y with range up to
  ±137 cm in the CDG2 attacker (it carries the root-jump splice), and the GLB
  'vector' leaf is weighted on Big Cass's pants (3,846 verts, up to 1.00).
  Posing it tears the pants into a fin. Retarget skips it; the GLB leaf is
  posed only as the pelvis delta (`vectorDelta`, H_hips_posed·H_hips_bind⁻¹),
  which the render page already implements. `vectorTearGuard()` refuses any
  retargeted clip that still carries a vector (or J_Opponent) pose.
- **Slot rule (static, horizontal-only XZ, applied ONCE at receiver-group
  level, same yaw both figures; vertical is never solved — the clips' own
  mat level is authoritative).** `applySlotOnce()` enforces exactly-once: a
  second placement refuses with `slot-already-applied` (double application
  was the receiver-tear mechanism).
- **Impact rules (clip-driven, computed — not set by hand):** dive/stomp =
  feet-height crossing after airborne apex; suplex/slam/press = receiver-hips
  max downward velocity. The old max-wrist-velocity rule is REJECTED for
  these mod clips: it peaks at the root-jump splices (CDG2 f225, Stinger
  f211) and its peaks run 700–2100 m/s. Full audit in §4.

| Move | Impact | Slot (receiver group, glTF m) | Yaw | Evidence |
|---|---|---|---|---|
| Coup De Grace 2 (att 3F4D42E950B75DE4, recv 44702D8ACFA6B6F9) | **f213** (feet-cross after apex f198, 1.02 m; feet 0.11 m at f213) | **(−0.168, 0, 2.124)**, att group (−2.9, 0, 0.3) | 51° | Feet-to-torso gap after slot **0.02 m**; reproduces prior eye-checked staging (−0.29,−0.02,2.23) to **0.16 m**. Usable 225f (tail f225). Root jumps 68.7@175, 94.7@225. |
| Chaotic Dragon Suplex (att 0B92C15F0B5CC4A5, recv ABFA8D6761EF8976) | **f124** (recv-hips max downward 4.0 m/s; head reaches mat f125; sustained 5-frame descent — the drop is real, not just the splice) | **(0,0,0)** | 0° | Pair authored in one space: hold connects at origin (attacker wrist to receiver torso centroid **0.34 m @f108**). 68 cm horizontal root splice at f124 flagged — receiver mat position may shift there; static slot cannot fix it. Recv jumps 25.4@110, 68.1@111, 68.3@124. |
| Stinger Splash + Butterfly Suplex (att E0E6FC6D94613BC7, recv 2AE93855CB63B874) | **f247** (recv-hips max downward 4.6 m/s; hips 1.61 m @f225 → 0.18 m @f250) | **(0,0,0)** | 0° | Hold connects at origin (wrist **0.19 m @f78**). 22 cm splice at f249, 2 frames away — frame is ±3. Jumps att 32.7@210, 53.2@211; recv 23.3@209, 109.2@210, 22.3@249. |
| Standing Shooting Star Press Kamigoye (att E19FE150CC7A0B29, recv 420C6D574BB0479A) | **f233** (recv-hips max downward 3.1 m/s; wrist-velocity f230 corroborates) | **(0,0,0)** | 0° | **Zero root jumps in either clip — the only uncontaminated pair.** Hold connects at origin (wrist 0.36 m @f46). |

Why suplex/press slots are (0,0,0): the a/b pair was authored in one space.
A suplex lands the receiver BESIDE the attacker, not under his feet —
dragging the receiver under the attacker's feet (feet→torso solving) would
be wrong for those moves; it is correct only for the dive-stomp, where the
feet are the striking part.

**Unresolved discrepancy — brief's "Kamigoye f124":** no signal in the
Kamigoye data under any method run here gives f124 (wrist-velocity f230,
receiver-drop f233, feet-cross n/a, feet-to-torso distance at f124 is
1.04 m). f124 IS Chaotic's receiver max-downward-velocity frame. Flagged
as a possible misattribution in the brief; NOT silently adopted. If the
parent lane has a method that yields Kamigoye f124, it is not in any
workspace record I could find (grep for f124 across the render/inventory/
decoded records: no hit).

## 4. Impact timing audit + strike/slam library + dives + submissions

- `impact_audit.py` → `impact_audit.json` (150 rows: 135 unique mod clips +
  15 VPW2 clips). Rule: a max-velocity impact is CONTAMINATED if it lands
  within ±2 frames of a >20 cm single-frame root jump (root jumps need only
  the J_Root track, so this is cheap over all files). Result: **136 CLEAN,
  14 CONTAMINATED** (all 2K26 mod clips, incl. CDG2 attacker 3F4D42E950B75DE4
  and Stinger receiver 2AE93855CB63B874). VPW2 clips are CLEAN by
  construction (converter output, no splice mechanism — a fast pelvis step
  there is real motion, not a splice).
- `strike_slam_library.json` (built by `build_library.py` from the moveset
  registry + audit + paired placements): all **35 moves** (27 with clips, 8
  defs-only with no clip). Primary = registry `primary_clip` hash, except
  the 4 paired moves override to the FK-verified ATTACKER clip (Kamigoye's
  registry primary 55144b000 is a victim clip — lying flat all 273f — the
  attacker is 55155a000). Trust: **20 clean, 4 computed-rule, 3
  contaminated, 8 missing**. Contaminated impacts keep their number but the
  seam fires the tick with a `CONTAMINATED_IMPACT` warning, never silently.
  Missing → NO damage tick (`MISSING_IMPACT`), per the v1 rule.
- `seam.js` (v2) `executeLibraryMove()`: CDG2 fires exactly one damage tick
  at f213 over 0..224 (tested); Rope Walk (contaminated) fires at its frame
  WITH the warning; defs-only moves are refused (`MISSING_CLIP`).
- **Dive library** (`DIVE_LIBRARY`, 15 entries): VPW2 dives — Frog Splash
  2FED f13, Shooting Star 2FE3 f11, Moonsault 2FDE f11, springboards
  30D9–30E2 (impacts 10–96, all CLEAN) — plus mod dives CDG2 f213 and
  Kamigoye f233. `poseDive` survives ONLY as an explicit refusal
  (`NO_DIVE_CLIP`) for moves with no dive clip — a null clip is a refusal,
  never a stand-in animation (owner rule: no generic moves).
- **Submission gap — specified, not faked.** No submission clip is in hand
  anywhere in the workspace (no poseHold/poseSub data in any decoded clip,
  VPW2 set, or 2K19 bank in hand). `submissionMove()` refuses with
  `MISSING_SUBMISSION_CLIP` + fetch spec: name-search the 2K26 bank
  manifests on the repo/VM for submission holds, decode hits with the
  AnimIT harness. The spec records the two poses the engine needs:
  poseHold (attacker applying; lock rule crank ≥ resist × 0.8, PR #130
  submissionStep net) and poseSub (receiver struggling / tapping /
  rope-crawl; crawl from the 2K14 recomp per the diving-finishers caveats).
- **Locomotion:** idle WIRED by a sibling lane while this lane ran
  (VPW2_1A92, 10f, pelvis 0.9167 m constant, loop_gap 0;
  `bannon-vpw2-batch/clips/VPW2_1A92.json`, verified by that lane's
  verify-all run). Walk/run still EMPTY — no walk/run clip in hand
  anywhere in the workspace — and still refuse with the v1 fetch specs
  (2K26 bank locomotion loop, among the 4,779 undecoded clips).

## 5. Renders — eye-checked (1280×720, render-coup-de-grace.html, headless Chromium/SwiftShader)

Render page already skips the 'vector' track and poses the GLB 'vector'
leaf as the pelvis delta; root motion goes on the model root node. All
four shots use it. Status lines burned into each PNG.

| File | Frame | Eye-check |
|---|---|---|
| `bannon-anim-seam/renders/cdg2-f213-slot-landing.png` | CDG2 f213, slot (−0.168, 0, 2.124) yaw 51 | **PASS.** Finn crouched over Cass, feet on Cass's torso, Cass flat on his back, pants intact (no fin, no starburst). The stomp lands — first render of CDG2 landing on the receiver. Status: applied 72/72. |
| `bannon-anim-seam/renders/chaotic-f124-slam.png` | Chaotic f124, slot (0,0,0) | **PASS.** Receiver inverted mid-slam with legs straight up, attacker (black attire) bridging under/behind him at ring centre — the two figures coincide, no explosion, pants intact. Caveat: both figures wear dark attire and the wide camera makes the tangle hard to parse; the connection reads, the detail doesn't. Status: applied 63/63. |
| `bannon-anim-seam/renders/stinger-f247-slam.png` | Stinger f247, slot (0,0,0) | **PASS.** Both figures together at ring centre, receiver on his back with legs up, attacker over him in the slam aftermath, bodies in contact, no explosion, pants intact. Status: applied 63/63. |
| `bannon-anim-seam/renders/kamigoye-f233-press.png` | Kamigoye f233, slot (0,0,0) | **PASS.** Finn kneeling beside the flat-lying Cass with legs up — the press/lay-down aftermath; bodies together, pants intact. (Screenshot saved even though `__rendered` never flipped — the frame itself is complete; the flag race is a harness quirk, not a render failure.) Status line shows applied 63/63. |

Render environment notes: /tmp is a 512 MB tmpfs at 100% (other lanes'
files), so Playwright temp was redirected (`TMPDIR=~/workspace/.tmp-pw`);
the :8765 server had died and was restarted. `shot.py` (the old helper)
times out on screenshots under SwiftShader — `shot2.py` (this lane,
120 s screenshot timeout, status polling) was used instead. Chaotic
rendering is flaky under SwiftShader: 3 failed attempts (TargetClosedError
once, load timeout twice — status stuck at 'loading') before the 4th
succeeded; a probe run (`probe.py`) showed the page itself renders
Chaotic fine (applied 63/63, rendered=true at 15 s), so the failures are
harness flakiness, not clip data (both Chaotic JSONs are finite, max |t|
~128 cm, smaller than Stinger's).

## 6. Tests — headless, real clips, 19/19 pass

`node --check` clean on retarget.js, paired_placement.js, seam.js, test.cjs.
`node test.cjs` — **19 passed, 0 failed** (run 2026-11-23 ~02:1x UTC). Coverage:
retarget CDG2 (225 usable, spread 0.0, jumps f175+f225, vector skipped,
unmatched only 9A7CE19BAA54C278, root at f213 matches Python FK to 0.01 m,
bad shape fails closed); Kamigoye (411 usable, no jumps); Chaotic (278
usable); paired slots (CDG2 f213 + group, others f124/f247/f233 + (0,0,0));
applySlotOnce exactly-once (second placement refused); vectorTearGuard
(retargeted clip passes, posed-vector clip refused); library (35 moves,
CDG2 f213 computed-feet-cross, Rope Walk contaminated tick WITH warning,
defs-only refused); dives (Frog Splash f13, CDG2 f213, unknown dive
refused); submissions refused with fetch spec; locomotion (idle wired,
walk/run refuse); v1 superplex pairedFrame f31 intact.

## 7. Landing — status at time of writing

**Branch created, push NOT performed — approval timed out.**
- Branch `muse/anim-seam-retarget-paired` was created from
  `muse/web-upgrade` @ `58ce1c4f9e8f72a29fe1ddbf5b6280b9914e4174`
  (Tier 0 append pack, 2026-11-23 02:26 UTC) and verified live: its head is
  still that commit — nothing was pushed.
- The `push-files` snapshot (9 files, 132 KB, staging in
  `bannon-anim-seam/landing-stage/`, manifest
  `bannon-anim-seam/landing-paths.nul`) was NOT performed: the egress
  approval for it timed out unanswered (`approval_expired`,
  approval_id `connector-attempt-42fde1b73a6817d47ffe003af17de37ea76787cc8b945d76c336d67159ab167b`).
  The approval card may remain available for future work. **Do not retry
  the push until the user approves it again** — per the approval rules,
  an unanswered approval is not a go-ahead.
- What the user/parent needs to do: approve the pending GitHub push for
  branch `muse/anim-seam-retarget-paired` (9 new files listed in §7 above),
  then this lane (or a follow-up) re-runs the push, creates the PR
  (`muse/anim-seam-retarget-paired` → `muse/web-upgrade`), and merges it
  into `muse/web-upgrade` only. No PR exists yet; nothing was merged;
  nothing touched main.

Repo paths intended (additive only, no existing file modified in this PR;
flat dir so every require/path works unchanged in workspace and repo):
- `tools/bricks-2k26/anim-seam/retarget.js` (toBannonClip v2.0.0)
- `tools/bricks-2k26/anim-seam/paired_placement.js`
- `tools/bricks-2k26/anim-seam/seam.js` (v2; requires v1 from
  `../bannon-fix-sweep-100/` in workspace or `./move_execution_seam.js`
  in the repo — resilient loader, fails loudly if neither exists)
- `tools/bricks-2k26/anim-seam/move_execution_seam.js` (v1, verbatim copy
  of the fix-sweep lane's file, so the seam is self-contained in-repo)
- `tools/bricks-2k26/anim-seam/test.cjs` (19/19 headless)
- `tools/bricks-2k26/anim-seam/paired_placements.json`
- `tools/bricks-2k26/anim-seam/strike_slam_library.json`
- `tools/bricks-2k26/anim-seam/impact_audit.json`
- `docs/ANIM_SEAM_RETARGET_PAIRED.md` ← this record (condensed)

NOT in this PR (stated plainly): the `BANNON_CLIPS2K26.html` v1.2.0 wiring
(toBannonClip delegating to the retarget when loaded) and the splice into
`BANNON_v150.html` — the live HTML is 8,038,516 B, too large for the
connector, and splicing needs a git-authed machine / VM lane. The bricks
land first; the VM lane wires and deploys them. PR #409 (135 clips) is
still open at time of writing; this PR stacks conceptually on it (its clips
are the retarget's input) but touches no file it touches.

## 8. What plays in a real match vs headless only

- **Real match: still only the chop (4662).** Nothing in this lane changes
  that yet — see §7 for why (no splice, no deploy, no live verification).
- **Headless only (verified here):** retarget of any of the 135 mod clips
  (19/19 tests), paired slots for the 4 moves (FK + 4 renders eye-checked),
  clip-driven impact ticks for the 27-move library (test-verified), dive
  library lookups, submission/locomotion refusals.

## 9. Still blocked (exact blockers, plain words)

1. **Live match playback:** needs a VM lane with a real checkout to splice
   the bricks into `BANNON_v150.html`, deploy, and re-run the `phone_play`
   census against the reachable host. Blocker: no git-auth in this sandbox
   (no checkout, no push of binaries, connector is text-only).
2. **Walk/run loops:** no walk or run clip exists in the workspace. Blocker:
   decode a 2K26 bank locomotion loop from among the 4,779 undecoded clips
   (11,372-clip bank) — needs the repo/VM decode run, disk-gated before.
3. **Submissions (poseHold/poseSub):** no submission clip in hand.
   Blocker: 2K26 bank name-search + decode on the repo/VM (see §4 fetch spec).
4. **PR #130 merge:** open, stacked on #117, owner review owed; native
   test never run, UE compile blocked (no toolchain), M2 linkage owed.
   This lane's bricks are the implementation, not the merge.
5. **Chaotic render flakiness:** SwiftShader headless rendering of the
   Chaotic pair failed 3 times before the 4th attempt succeeded (see §5);
   all four renders are now eye-checked PASS. The flakiness is harness-side
   (probe proved the page renders Chaotic fine), not clip data.

## Files (all under ~/workspace/bannon-anim-seam/, plus this record)

- `retarget.js` (toBannonClip v2.0.0), `paired_placement.js`, `seam.js` (v2),
  `test.cjs` (19/19), `fk_paired.py`, `impact_audit.py`, `build_library.py`,
  `shot2.py`
- `paired_placements.json`, `impact_audit.json`, `strike_slam_library.json`
- `renders/cdg2-f213-slot-landing.png`, `renders/chaotic-f124-slam.png`,
  `renders/stinger-f247-slam.png`, `renders/kamigoye-f233-press.png`
- This record: `~/workspace/bannon-anim-seam-retarget-paired.md`
