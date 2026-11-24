# Lane C (playable proof) — log
Started: 2026-11-23 ~19:39 EST. Workdir: ~/workspace/arcade-fight-move-2k26/lane-proof/

## Baseline (19:39-19:5x)
- Live app.js verified: md5 ce047da8a0d8340f504da4f319068d34, 174,258 B, pulled to app-v10-live.js.
- Live previews: 4,831 files / 1.4 GB (2,927 koc2, 1,175 nm, 650 vpw2, 79 2k26).
- Preview player (app.js): startPreview() fetches data/previews/<moveId>.json, samplePreview() slerps
  tracks onto the Bannon Mixamo skeleton; receiver on cloned oppModel. Practice staging exists
  (bodies at x +/-1.0 facing each other); practice-try / practice-try-go already call startPreview.
- BONE-NAME FINDING: live clips use NO-colon track names (mixamorigHips) — all 251,212 track names
  across all 4,831 clips. BANNON_repaired.glb joints are WITH colon (mixamorig:Hips), 52 Mixamo +
  6 bone_10/11/12/17/18/19. After re-adding the colon, the 52 tracks map 1:1 onto the GLB (0 missing).
  app.js has NO name normalization and never mentions mixamorig. PIPELINE-NOTES.md:84 claims
  "mixamorig:Hips loads as mixamorigHips" — UNVERIFIED claim; the live browser check decides.
  If the loaded bones keep their colons, NO live clip can move any bone (silent no-op while the
  chip says PREVIEWING). Baseline CDP run will prove it either way.
- Practice-staging gap (code read): startPreview() repositions the receiver to (-0.5,-1.0) even in
  practice, while the attacker stays at practice (1.0,0) still facing -x — ~34 deg off-axis and
  1.80 m separation vs the clip's built-in 2.24 m root travel. Fix planned: practice-aware
  receiver placement at the clip-correct 2.236 m along the practice axis; restore on stop.

## Correction (19:44) — the colon is NOT a bug
- PIPELINE-NOTES.md gotcha (proven 2026-11-21, harness runs 1-2): three.js GLTFLoader
  sanitizes node names (PropertyBinding.sanitizeNodeName: whitespace->_ , strip [] . : /),
  so GLB `mixamorig:Hips` loads as scene bone `mixamorigHips`. The live clips' no-colon
  names are CORRECT. My earlier "silent no-op" theory is WRONG — do not "fix" it.
- CONSEQUENCE for lane B: PREVIEW_CLIPS.md documents COLON names, but the live player only
  matches SANITIZED names. A lane-B export following the written contract would silently not
  play. Lane C fix: normalize track names in the player (sanitize like GLTFLoader) so BOTH
  forms play. Also flag to lane B via FIGHT-MOVE-LOG.md.
- PIPELINE-NOTES confirms clip-space facts: clip space == model space; receiver yaw =
  faceTarget (theta_r = atan2(1,2)-pi/2 ~= -1.1071); receiver Hips p BAKES IN the home-spot
  offset + RotY(-theta_r). So the receiver clip is only correct with the receiver model at
  clip home (-0.5,-1.0) yawed at theta_r AND the attacker at clip home (0.5,1.0) rot 0.
  In practice the attacker sits at (1.0,0) facing -x — the receiver's baked offsets land
  ~1.1 m off + ~30 deg wrong. FIX: on preview start in practice, move BOTH bodies to clip
  home; on stop, restore practice staging.
- MIRROR (standing dependency, Mars ruling pending): renders are L/R-mirrored vs the real
  games (driver does not swap L/R). Do NOT flip anything. Evidence goes to the coordinator,
  NOT Mars; no new move showcases to Mars until he rules.

## v11 deployed, then a colon bug I introduced (2026-11-23 ~20:0x EST / 2026-11-24 ~00:57 UTC)
- v11 (177,052 B, md5 fe1b2f963fdd1233e5d202661cfa4370) deployed to /var/www/arcade/moveset/app.js,
  served as app.js?v=11, md5-verified on disk + served bytes. Contents: track-name sanitize,
  practice clip-home staging + restore on stop, stop active preview on entering practice,
  practiceStaged flag-order fix (baseline face-off bug: opponent invisible after any preview).
- verify-vm.js on v11: 15 PASS / 3 FAIL — the 3 FAILs were colon-form clips throwing
  `base[boneName] is undefined` every frame (157 uncaught exceptions). Root cause: MY bug —
  samplePreview resolved the bone via the sanitized name but still used the raw track name
  for the base-pose lookups (base[boneName].q). Found via a debug run with full exception
  capture + manual samplePreview() try/catch.

## v12 deployed + fully verified (2026-11-24 ~01:0x UTC)
- v12 = v11 + the base[bname] fix (4 lookups) + comment. 177,638 B,
  md5 c36dcd7686fde313f0d320eb4370e8bd, served as app.js?v=12, verified on disk + served bytes.
  index.html bumped to ?v=12; PREVIEW_CLIPS.md updated (both-forms note).
  Total v10->v12 diff: 70 lines.
- verify-v12.js: 22 PASS, 0 FAIL, 0 JS exceptions. Non-practice regression intact (German
  Suplex 7 contact 0.7 m, grounded); face-off shows BOTH bodies at (+-1,0) after a preview;
  practice Vader Bomb stages exactly at clip home (att (0.5,1), recv (-0.5,-1), yaw -1.107),
  both poses advance, grounded, stop restores practice spots, opponent stays visible;
  colon-form clip (injected via previewCache) drives bones and advances; UI tap on a 2k26
  trial row (2k26_2k26_elbow_smash_7, abdullah-the-butcher) starts its preview with clip-home
  staging; phone pass at 390x844 works. Shots in shots-v12/ (8, eye-checked).

## Lane B's first retargeted clip wired + proven (2026-11-24 ~01:1x UTC)
- Lane B had no HANDOFF.md yet but produced clips/retargeted/5C4DB7777A3038D2.json (motion
  4022, "Suplex 8", attacker-only, 601 frames @ 60 fps, 10.0167 s, loop false, 70 tracks =
  52 mixamorig: colon-form + 18 J_* extras, quats bind-relative, Hips p = world offset from
  bind, keyframe-reduced to 527 Hips keys). Injected via previewCache in practice play:
  wire test 9 PASS / 1 FAIL — the 1 FAIL was a harness timing artifact (face-off probe ran
  before oppModel finished its first async load; face-off already proven by verify-v12).
  Clip drives bones, hips travel, spine moves independently, grounded throughout, ends
  itself (loop:false) and restores the practice spot, 0 exceptions.
- Dense trajectory fit (dense-vm.js, 23 samples across the full 10 s, dense-series.json):
  identity rotation, scale 1.230 (the model's fitObject scale), lag 0.45 s (headless render
  lag), RMS error 0.011 m. The retargeted Hips p plays correctly as authored; NO player-side
  frame fix needed. (An early 3-sample comparison had suggested mirrored travel — that was
  the race below, not the clip data.)

## THE RACE — wire-vs-dense discrepancy resolved (2026-11-24 ~01:2x UTC)
- The wire-test run's 3 pose samples (attacker traveling LEFT, hips z up to 1.93) disagreed
  with the dense run's 23 samples (attacker traveling RIGHT, identity fit to 11 mm RMS).
  Both runs used the SAME clip file (mtime 01:08:56 UTC, 1,014,018 B — written once, never
  modified; the re-export theory is dead) and the same app (v12).
- Root cause found by reading the code, then confirmed by the wire screenshots (attacker
  already facing LEFT at t1): the setPracticeStaging ensureOpponentModel callback re-faces
  the ATTACKER (faceTarget toward the opponent) when the opponent GLB finishes loading.
  In the wire run the GLB arrived ~1 s INTO the preview, so the callback re-faced the
  attacker mid-clip (yaw 0 -> pi), mirroring all subsequent root travel. In the dense run
  the GLB had already loaded before the preview started, so nothing re-faced. Pre-existing
  race (not introduced by lane C), only bites on a fresh page -> straight to practice ->
  immediate preview — i.e. exactly Mars's first tap.
- Fix (v13): (a) in the setPracticeStaging callback, NEVER re-face the attacker while a
  preview plays; move the opponent to its practice spot only when the playing preview has
  no receiver to disturb (a solo clip's opponent is idle, safe to place); (b) stopPreview
  restores practice spots from CONSTANTS ((+-1,0) + face each other) instead of the v11/v12
  practiceHome snapshot — a snapshot taken while the opponent GLB was still loading would
  restore the load spot, not the practice spot. practiceHome removed entirely.

## v13 deployed + fully verified (2026-11-24 ~01:3x UTC)
- v13: 178,525 B, md5 bb0f0bf68b2b38629cd6ec1a92be0797, served as app.js?v=13, verified on
  disk + served bytes. Total v10->v13 diff: 95 lines. index.html bumped to ?v=13;
  PREVIEW_CLIPS.md unchanged from v12 (already live).
- verify-v13.js: 27 PASS, 0 FAIL, 0 JS exceptions. All v12 checks re-pass (non-practice
  regression, face-off, Vader Bomb clip-home staging + restore, colon-form clip, UI tap,
  phone pass) PLUS a race section: fresh renderer (new target — the old tab's memory cache
  served the GLB instantly even with the disk cache cleared), cache disabled, wire throttled
  to 200 KB/s so the 1 MB opponent GLB arrives ~5 s in, MID-preview. Race genuinely fired:
  oppLoaded=false/oppLoading=true at preview start; opp arrived mid-play (oppVisible flips
  null->true at elapsed ~8.2 s, lands at practice spot (-1,0)); attacker quaternion stays
  [0,0,0,1] through every live sample (never re-faced); root travel +x (hips x 2.22 at
  9.5 s — follows the file, not mirrored); practice spots restored after clip end.
  Standalone race-v13.js (fresh Chrome profile, same throttle): 6 PASS, 0 FAIL — same result
  independently. Shots in shots-v13/ (9, eye-checked: face-off two bodies; race-mid shows
  the attacker at frame-right mid-suplex with the PREVIEWING: __ANIMIT_4022 chip while the
  opponent is still loading).
- VM disk critically full: 291 MB free (was 882 MB at 01:08 UTC) — other lanes' activity;
  all lane-C /tmp artifacts cleaned after every run.
- Lane B status at handoff: still no HANDOFF.md; 2 retargeted clips exist, both motion 4022
  attacker-only (5C4DB7777A3038D2.json tested; A7904B6E8756D5A1.json untested); no library
  moveId mapping yet; full two-performer retargeted proof awaits lane B's receiver clip.
