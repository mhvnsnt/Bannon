# GAPS — bindings lane B could NOT make (with the exact missing piece)

Every item below names the file / row / clip that does not exist and where it
was looked for. Nothing here was invented or rounded up.

## 1. Getup position-split labels (supine / prone / kneeling)

- **Missing:** any field that says which lying position a getup clip starts
  from. `role-map.json` clip fields are: `dur`, `footMax`, `handFwdMed`,
  `handHMed`, `headMax`, `headMin`, `hips0`, `hipsEnd`, `hipsMax`, `hipsMin`,
  `lean0`, `leanMax`, `leanMin`, `mid`, `path`, `role`, `tf`, `travel`, `ts`,
  `why` — no supine/prone/kneeling label, no `clipFace` label. The
  `animit-move-map.json` rows carry no position label either.
- **What was done instead:** the existing CFG 4-clip face-match pick
  (`pickGetup`, face-up vs face-down via `lyingFaceUp`/`clipFace`) stays the
  first pass; child A's second pass covers the full 38-clip `getup` role when
  no CFG clip face-matches. A getup from the wrong starting position will
  still play — it will just start from the wrong pose and the engine's
  `alignGetup` will have to absorb the difference.
- **To close:** label the 38 getup clips by starting position (supine /
  prone / kneeling / seated) from the decoded source or by audition, and
  teach `pickGetup` to filter on it. Owner/proof-lane call.

## 2. Corner-lean true clips (a real lean against the turnbuckle pad)

- **Missing:** no clip in the role map is a corner lean. `role-map.json`
  has no corner-lean role. In `animit-move-map.json`, 10 rows match
  "corner lean" in the name — ALL motion 65535, ALL unlinked, no clip hashes,
  no clip file. ("Drag Lean in Corner", motion 842, IS verified with clip
  hashes — but it is a `grapple_front` move, not a lean-idle clip.)
- **What was done instead:** state `cornerLean` binds role `rope_lean`
  (18 clips) — explicitly a lean against the ROPES, not the pad — played
  LOCKED to the corner pad by the positional constraint in
  `BANNON_CORNER.js` (pad = nearest `RING_CORNERS` entry moved 0.28 m toward
  ring centre). The pose is a ropes lean; the position is a corner lean.
- **To close:** find or build a true turnbuckle-lean idle (back against the
  pad, arms on the ropes) and bind it to `cornerLean` in place of `rope_lean`.

## 3. Apron-climb true clips (climbing from the floor onto the apron)

- **Missing:** zero rows in `animit-move-map.json` match apron + climb /
  enter / slide / roll-in / get-in by name (121 apron-name rows checked: 9
  verified, 62 file-known, 50 unlinked; 13 with clip hashes; none is a climb).
  Motion 54 ("Spear / Running Forearm / Basement Dropkick vs Apron") is 3
  ATTACK rows sharing 5 clip hashes
  (`FB7035FF45875C7E`, `FB73B9FF458A72A1`, `FB73BAFF458A7454`,
  `FB73BBFF458A7607`, `FB73BDFF458A796D`) — attacks against an apron victim,
  not a climb. None of the 5 hashes has a decoded file in `clips-animit/`
  (404 on main and on the lane-2 branch) nor a retargeted file. They DO exist
  as baked clips in `k26-baked-manifest.json` (`K26_54_ATK_FB7035FF` etc.,
  `.jgz`, loadable via BANNON_K26 by hash) — 2K-only, not retargeted.
- **What was done instead:** states `apron` / `ringOut` / `ringIn` /
  `apronClimb` bind role `turnbuckle_climb` (2 bound clips `05F322BC0C44AB8F`
  1.23 s, `05F328BC0C44B5C1` 1.63 s; root motion stripped, engine owns the
  path via `poseApronTransition`). The live FLOOR→APRON climb plays through
  the engine's own `apron` state with the climb clip riding it.
- **To close:** find a true apron-climb clip (floor → apron, hands on the
  apron edge) in the decoded source or elsewhere, convert it, and bind it.

## 4. Mixamo knocked_down / lying_idle are not face-matched

- **Missing:** the Mixamo proxy path (`mixRole`/`mixReact`) has no
  `clipFace` path — it plays the first-loaded clip of the role. Today's
  Mixamo `lying_idle` has the same limitation.
- **What was done instead:** the Mixamo knock-down flip (ANIMFIX hunk B8)
  reads the proxy clip `A.P` and flips `knocked_down` → `lying_idle` at
  `t >= dur - 0.06`, first-loaded on both sides.
- **To close:** add a face-match path for the proxy (measure the proxy's
  chest normal at pick time) or accept first-loaded as the Mixamo standard.

## 5. `perch` / `ropeperch` unbound (procedural hold)

- **Missing:** no role covers the perch hold at the top of the turnbuckle
  (`startClimb` completes → state `perch`; rope climb → `ropeperch`). The
  engine holds the body procedurally there; no clip is bound.
- **What was done instead:** both states are in the watchdog's PROTECTED set
  — the watchdog will not override them with `lying_idle`. They stay
  procedural until a clip is bound.
- **To close:** bind a perch idle (standing on the turnbuckle) when one is
  found in the decoded source.

## 6. `ropeDrape` has no `_applyCornerPose` branch

- **Missing:** the engine's `_applyCornerPose()` has procedural branches for
  `seatedBottom` (pelvis 0.42), `seatedTop` (pelvis 1.52) and `treeOfWoe`
  (head 0.40, feet 1.78) — but NO `ropeDrape` branch. A fighter in the
  `ropeDrape` corner pose gets no procedural pose at all (falls through).
- **What was done instead:** nothing — `ropeDrape` is outside this lane's
  ANIMFIX patch (it is engine pose code, not a clip binding). The lean/slump
  states release whenever `_cornerPose` leaves `standing`, so a `ropeDrape`
  pose takes over cleanly.
- **To close:** add the `ropeDrape` branch to `_applyCornerPose()` in the
  engine (a later engine lane).

## 7. Probe flags left as-is (do NOT reclassify)

- **Default idle `A55F81B6E80E4928`** is probe-classed `tie_up`;
  **walk `CBEF2D6D73B16E4E`** is probe-classed `stumble`. Per the audit flag
  and the brief, these were NOT reclassified by this lane. They are left for
  the proof lane's on-screen audition.
- **To close:** proof lane (child D) auditions them on screen and decides.

## 8. `other` (109) + `standing_other` (14) unclassified

- **Missing:** 123 role-map clips sit in catch-all roles with no state
  binding. They are verified present as files (see BIND-VERIFICATION.md)
  but no engine state plays them.
- **What was done instead:** nothing — the watchdog only covers states with
  no clip bound; it does not invent bindings for unclassified clips.
- **To close:** classify the 123 clips (by audition or from the decoded
  source) and bind them to states.

## 9. Getup: 34 of 38 clips only reachable via A's fallback pass

- **Missing:** nothing is missing as files — but only the 4 CFG getup clips
  are picked by the face-match first pass. The other 34 are reached only
  when child A's second pass runs (no CFG clip face-matches).
- **What was done instead:** nothing — this is the designed behaviour
  (CFG-first, preserved by A).
- **To close:** if the CFG 4 prove wrong on screen, widen the first pass
  (see gap 1: position labels would let the first pass choose correctly).

## 10. `A55F84B6E80E4E41` deliberately excluded (turnbuckle_climb 3rd clip)

- **Missing:** nothing — the clip exists (verified in the bank) but ends on
  the mat (hips 1.227 → 0.166), so it cannot serve as a climb. It is
  excluded from `roleList()` by child A (`ROLEMAP_EXCLUDED`) and from the
  `turnbuckle_climb` list baked into `BANNON_CORNER.js` (which carries only
  the 2 bound clips).
- **What was done instead:** exclusion preserved on both sides. The clip
  stays usable for nothing except a fall — do not re-add it to the climb
  binding without checking the landing on screen.

## 11. Facing convention unverified on screen

- **Missing:** on-screen proof. The pad pin faces the opponent with
  `Math.atan2(dx, dz)` (three.js convention), else the ring centre. The
  geometry was verified in node (pad (2.818, 1.894), facing −2.167 toward an
  opponent at (1.5, 1.0)), but no human eye has seen it in the live build.
- **To close:** proof lane (child D) auditions the lean and confirms the
  body faces the opponent, back to the pad.

## 12. Phase-flip edge: mid-fade re-knockdown skips the fall

- **Missing:** nothing as files — a timing edge in the patch. If a body is
  re-knocked while the previous `lying_idle` clip is still fading out
  (`A.cur.kind === 'react:lying_idle'`, `out === true`), the stale-phase
  guard keeps `knockPhase === 'lie'` and the new knockdown goes straight to
  `lying_idle` without replaying the fall. Visually continuous (the body
  never got up), but it is a skipped fall.
- **What was done instead:** documented in `ANIMFIX-PATCH.md` (hunk B4+B5+B6).
  Accepted as correct behaviour for this lane.
- **To close:** if the proof lane finds it looks wrong, clear the phase
  whenever `A.cur.out` is set — a one-line change in the guard.
