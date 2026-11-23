# WORKLOG — KoC2 Nakamura motion clips + renders (Nakamura side-by-side video)

> ## ⚠️ CORRECTION (2026-11-20 ~14:00 EST) — the first resolution pass was WRONG
>
> The "Resolution" section below (and the task statement itself) claimed
> rosterdb move numbers ARE 2011 indices. **They are not.** Rosterdb
> `lists.moves` has 3,022 entries = the 2008 move table. **Correct rule:
> 2011 index = rosterdb (2008) index + 591.** Proven three independent ways:
> STF 2008[860] → 2011[1451] (proof set); German Suplex Hold 2008[2900] →
> 2011[3491] (proof set); Body Slam 2008[2001] → 2011[2592] (proof set).
> The anim-side-by-side WORKLOG had this right all along ("2008 move index
> (rosterdb moveset) + 591 = 2011 move index"); I wrongly dismissed it.
> Pass 1 resolved/converted/rendered the WRONG moves (shifted −591):
> "Shining Triangle" was Super Frankensteiner (2008[554]), "Masterpiece
> German Hold" was Orange Crush (2008[2317]), "Back Roll Necklock" was
> Panther Entry (2008[1776], an entrance — explains the no-roll + 10-track
> partial), "Middle Kick" was a group-0 move with no 2008 equivalent
> (explains the no-kick render), "Cross Armbar" was No-Touch Headbutt
> (2008[188]), "German Suplex Whip" was K-Driller (2008[2296]), "Front
> Suplex 2" was Shiranui (2008[466]), "Body Slam 4" was Achilles Hold
> (2008[1410]). **All pass-1 screening conclusions are VOID** (Back Roll
> "doesn't read", Body Slam "mispaired"). Pass-1 outputs deleted or moved
> to `clips/anims_pass1_mislabeled/` (see its README). The only completed
> pass-1 mp4 (middle-kick, wrong move) was deleted. The correct pass-2
> resolution is in "Resolution (CORRECTED)" below; the task premise
> ("move numbers are 2011 indices") must be flagged to the parent.

Task (parent, 2026-11-20 ~13:20): KoC2 side of the Nakamura side-by-side video
Mars asked for ~13:13. Reuse the CRACKED MVS format + proven converter from
the anim-side-by-side lane — do NOT redo that work, do NOT touch that lane's
batch state/logs/renders. Work only in ~/workspace/nakamura-side-by-side/.
All renders on the GENERIC body work/models/BANNON_repaired.glb (real
muscular masked wrestler, Mixamo rig) — NOT Nakamura's KoC2 model. Label
outputs honestly as motion renders on the generic body. No repo pushes.

## Resolution (CORRECTED — 2026-11-20 ~14:00 EST, via MoveBase file 2006 + motion_to_moves.json + mvs_scan.json)

Nakamura = KoC2 rosterdb id 11, variants[0]. All indices below are 2011
(MoveBase) indices = rosterdb 2008 index + 591.

| Move | 2008 | 2011 | Motions | Structure |
|---|---|---|---|---|
| Shining Triangle (finisher) | 1145 | 1736 | 1221–1226 (skip 1178: table2 byte3=27 skips motion 0; 1178 shared by moves 1721–1736) | 3 phases x P1/P2: 71f / 62f hold / 72f+48f release |
| Masterpiece German Hold | 2908 | 3499 | 7707–7712 | 3 phases: 69f throw / 55f hold / 41f release; P2 j1 205 deg |
| Back Roll Necklock | 2367 | 2958 | 6563–6568 | 3 phases: 96f roll (BOTH flip: P1 j1 276 deg, P2 242 deg) / 62f hold / 73f+65f release |
| Flying Shining Triangle | 155 | 746 | 813–818 (skip 782: byte3=27; 782 shared by 19 moves) | 3 phases: 163f flying entry (P1 j1 189 deg) / 59f hold / 78f+63f (P1 j1 350 deg) |
| Cross Armbar | 779 | 1370 | 4423–4428 | 3 phases: 94f / 55f hold / 89f release; receiver downed throughout |
| Middle Kick | 63 | 654 | 653 | 1 motion, attacker-only, 36f; foot peaks 0.64 m (check sheet) |
| German Suplex Whip | 2887 | 3478 | 7589, 7590 | 2 motions, base P1/P2, 93f; P2 j1 278 deg |
| Front Suplex 2 | 1057 | 1648 | 2116–2119 | 2 phases x P1/P2, 163f + 151f; clutch PICK-UP (receiver starts on mat) |
| Body Slam 4 | 2001 | 2592 | 5891, 5892 | 2 motions, base P1/P2 — IS the proof-set bodyslam (prep reproduces the MVS lane's numbers exactly: flip 49-86, apex f58, slam f103) |

Phase-1 clips for 1736/746 start from neutral stance (pelvis 0.90,
head-pelvis +0.74), confirming the motion-0 skip. G3 phase continuity is
0.000 m on every seam except Back Roll Necklock (0.010–0.027 m — a 1–3 cm
seam pop, acceptable, noted).

## Resolution (PASS 1 — WRONG, superseded; kept for the record)

KoC2 Nakamura = rosterdb id 11, variants[0]. ~~Move numbers are 2011
MoveBase indices. NUMBERING VERIFIED (not assumed): rosterdb moveset values
ARE 2011 indices directly — slot 175 (finisher slot) = 1145, slot 114
(sig1) = 2908, slot 7 = 155, and the moveset-fill file's move_ids match
rosterdb slots exactly (e.g. 538 2nd-Rope Superplex at slots 32–34). The
anim-side-by-side WORKLOG's "rosterdb moveset = 2008 + 591" line refers to
the raw 2008 file; rosterdb.py already outputs 2011 indices.~~
**WRONG — see correction at top. The slot matches were 2008-table matches,
not proof of 2011 numbering.**

Resolved via koc2_movebase.py (MoveBase file 2006) + motion_to_moves.json:

| Move | 2011 idx | Motions | Structure |
|---|---|---|---|
| Shining Triangle (finisher) | 1145 | 952, 953, 3947, 3948 | 2 phases x P1/P2: shared kneeling setup (952/953, used by ~44 moves) + unique triangle hold (3947/3948) |
| Masterpiece German Hold | 2908 | 6423–6428 | 6 motions, classic 3-phase: throw / 55f hold / release |
| Back Roll Necklock | 2367 | 8309, 8058 | 2 motions, base P1/P2 (identical scan rows — same roll data both sides) |
| Flying Shining Triangle | 155 | 163 | 1 motion, attacker-only, 24f (0.4 s flying entry) |
| Cross Armbar | 779 | 3402 | 1 motion, attacker-only (receiver already downed in-game) |
| Middle Kick (regular) | 63 | 83 | 1 motion, attacker-only |
| German Suplex Whip (regular) | 2887 | 6343, 6344 | 2 motions, base P1/P2 |

Scan sanity (mvs_scan.json, j1 pelvis excursion): Masterpiece German P2
throw 254 deg (proof German was 190 — full flip, real move, not a
placeholder); German hold phases 55f, near-static (7.1/12.4); Shining
Triangle setup 147f, hold P1 325f / P2 272f (LONG — the choke hold);
Back Roll 247f both sides; German Whip P1 185f / P2 148f.

Regular-move picks: Middle Kick 63 (strike — Nakamura's signature middle
kick; 1-motion, attacker-only like all strikes) and German Suplex Whip
2887 (suplex — release German, distinct from the Masterpiece hold/bridge;
paired P1/P2). Alternates checked: Elbow Smash 43 (1 motion), Backdrop
621 (1 motion), 2nd-Rope Superplex 538 (1 motion, corner/aerial — needs
height work, skipped), Rolling Dropkick 321 (1 motion).

Render list (6 max): Shining Triangle, Masterpiece German Hold, Back Roll
Necklock, Cross Armbar, Middle Kick, German Suplex Whip. Flying Shining
Triangle converted but NOT in the render list (24f attacker-only aerial
entry — too short to read alone; cheap to add later if wanted).

## Conversion (PASS 1 — WRONG MOVES, superseded)

> Pass-1 conversion used the wrong numbering (see correction at top).
> All motion IDs, gates and conclusions in this section refer to the
> WRONG moves. Pass-2 conversion is in "Conversion (PASS 2)" below.

- 2026-11-20 ~13:40 — All 17 motions converted with the unmodified
  koc2_to_bannon.py v1 (work/convert_nakamura.py): clips/anims/mvs_*.json
  (19 with the later additions) + clips/nakamura/<move>__<phase>__<side>.json
  + clips/manifest.json. Numbering verified: rosterdb moveset values ARE
  2011 indices (slot 175 = 1145 finisher, slot 114 = 2908 sig1).
- Numeric gates (work/verify_nakamura.py): G1 all sane (no NaN/out-of-range);
  G3 phase continuity PERFECT (0.000 m on all 6 seams); G2 German Hold P2
  inverts (-0.77 m head-pelvis), German Whip P2 inverts (-0.75), Shining
  Triangle P2 inverts (-0.74). Back Roll P2 does NOT invert (+0.57 min) —
  see the screen-out below.

## Prep (PASS 1 — WRONG MOVES, superseded)

> Pass-1 prep applied to the wrong moves. Pass-2 prep is in
> "Prep (PASS 2)" below.

- work/koc2_prep_nakamura.py = the lane's koc2_prep.py with paths repointed
  + Nakamura move sets. Same corrections, same pure-translation rule:
  - THROWS (lift to VPW2-signature peaks): masterpiece_german_hold 1.20,
    german_suplex_whip 1.20 — both auto-detected Type B carry-and-slam
    (German flip 12–48, apex f25, slam f108; Whip flip 10–48, apex f26,
    slam f125). Report: work/koc2_prep_report_nakamura.md.
  - SETTLE (lowest joint to 0.05): shining_triangle P2, back_roll_necklock
    P2, front_suplex_2 P2.
  - P1 ground_attacker (orientation-gated) on all except the aerial
    flying_shining_triangle (chained as-is).
  - Chained clips: work/chained/<move>__full__<side>.json (3,367 keys total
    across all 9 moves incl. screened-out ones).

## Internal probe (PASS 1 — WRONG MOVES, superseded; all screen-outs VOID)

> Every read in this section was of a WRONG move. Back Roll "does not
> read" and Body Slam "mispaired" are VOID — both were different moves.
> Pass-2 probe reads are in "Internal probe (PASS 2)" below.

work/probe/*.png via the lane's render_sheet.py (copied). Read every clip
before spending Blender time:

- Shining Triangle: READS. P1 drops to the mat, rolls inverted into the
  triangle (t≈3.5s), holds the leg-lock on the mat, releases + stands.
  P2 pulled down, sits up struggling in the hold, ends flat. P1/P2 hold
  lengths differ (325f vs 272f) — the paired render freeze-pads P2's end
  pose (flat) for the last 53f, same as the proof set's approach.
- Masterpiece German Hold: READS. P2 flips backward, lands flat, held in
  the bridge pin (legs kicked up), release. Textbook.
- German Suplex Whip: READS. P2 lifted, tumbles inverted, lands flat.
- Cross Armbar (P1 only): READS. Crouch, step over, drop into the armbar
  on the mat, release. Attacker-only is correct — no receiver motion
  exists for it in the game data (receiver already downed).
- Middle Kick (P1 only): READS. Chamber, high extension, return. (The
  extension looks head-height at t=0.85s despite the "middle" name —
  judge the Blender render.)
- Front Suplex 2: READS (with a timing caveat). P1 flips forward over
  (horizontal t≈2.42s) and lands on his feet; P2 held bent over, dumps
  flat t≈3.4–3.9s. The attacker's flip and the receiver's landing are
  ~1s apart IN THE DATA (phase-locked clips, same length) — the paired
  render will show that gap; judge it in motion.
- Back Roll Necklock: DOES NOT READ — SCREENED OUT of renders. Both bodies
  stay upright the whole 247f (pelvis pinned 0.90, hdiff never below
  +0.39); P1's motion (8309) is a 10-track PARTIAL (chest/neck/head/hips/
  knees frozen at stance — stiff legs in the probe). The roll lives in the
  DROPPED root channel (root rotY spins -13.3 rad ≈ 2 full turns while the
  body translates; pelvis track 1 never pitches — 142.7° of B/yaw only).
  Same failure class as the VPW2 German (flip in dropped channels). Needs
  converter v2 work (root-motion synthesis), not a render. Clips converted
  + chained, NOT rendered.
- Body Slam 4 (2001, first replacement pick): SCREENED OUT. P2 (2413)
  STARTS lying on the mat and ENDS standing (pelvis 0.26 → 0.90); P1
  (2412) ends inverted on the mat. No flip window; the pair does not read
  as a bodyslam in either role assignment (mispaired/recovery data).
  Replaced by Front Suplex 2 (1057, motions 3598/3599).
- Rolling German Suplex Hold (2931) also screened CLEAN (6-motion, P2
  throw 263° j1, static 55f bridge hold) but NOT rendered: third German
  in the set + 354f cost. Waterwheel Drop 4 (2028) also clean; kept as a
  spare. Flying Shining Triangle (163, 24f attacker-only aerial entry)
  converted, not rendered — a 0.4s fragment alone does not read as the move.

## Render list (PASS 1 — WRONG, superseded) + smoke test (methodology valid)

> The 6-move list here was the WRONG moves. The smoke-test findings
> (driver works, grounding math checked, head-aware framing re-sync) are
> methodology, not move data — still valid.

1. shining_triangle (473f, P1+P2, offset 0.10 — STF precedent)
2. masterpiece_german_hold (244f, P1+P2, offset 0.20 — German precedent)
3. cross_armbar (67f, P1 only)
4. middle_kick (77f, P1 only)
5. german_suplex_whip (186f, P1+P2, offset 0.65)
6. front_suplex_2 (262f, P1+P2, offset 0.65)
Total 1,309 frames. Static-frame copy savings ~nil for these moves
(holds carry micro-motion > 1e-6, unlike the proof German).

- Smoke test 2026-11-20 ~13:36: 3 frames of cross_armbar P1 via
  render_clip_blender.py — real rigged body, correct low-crouch lunge
  pose. A "floating body" scare was my misread: instrumented debug showed
  ankle grounded at 0.041 m (dz=-0.031, no floor-clamp lift), and pixel
  measurement put the lowest figure pixel at implied z=0.07 m — grounded.
  Driver re-synced after the test to pick up the lane's head-aware
  framing fix (top = max(pelvis+0.95, head+0.35), dist cap 6.0 m);
  compose.py identical to the lane's.
- Batch: work/batch_nakamura.sh (resumable skip-if-done, direct to
  renders/, frames in work/frames/ with --keep-frames so a /tmp wipe
  can't eat in-progress work). Order: quick wins first, finisher last.
  Load avg was 28 at launch (the anim-side-by-side lane is running its
  VPW2 v1.1 batch concurrently) — expect ~5–11 h for the full batch.

## Renders (PASS 1 — killed 2026-11-20 ~14:00 on discovering the numbering error)

- Batch launched ~13:40 (log work/batch_nakamura.log): cross-armbar
  FAILED with SIGTERM (-15) after 21 frames (unexplained; coincided with
  load collapsing 51→8.5); middle-kick (WRONG move) completed and was
  deleted; german-suplex-whip (wrong) reached 28 frames when the batch
  was killed. No pass-1 renders survive. Pass-2 batch below.

## Conversion (PASS 2 — correct moves, 2026-11-20 ~14:15)

- work/convert_nakamura.py rewritten with the correct 2011 indices
  (MOVES table in "Resolution (CORRECTED)"). 37 motions converted with
  the unmodified koc2_to_bannon.py v1: clips/anims/mvs_*.json +
  clips/nakamura/<move>__<phase>__<side>.json + clips/manifest.json.
  Frame counts match mvs_scan.json exactly (e.g. 1221/1222 71f, 7707/7708
  69f, 6563/6564 96f, 653 36f).
- Numeric gates (inline check, 2026-11-20 ~14:20): G1 all sane; G3 phase
  continuity 0.000 m on ALL seams except Back Roll Necklock (0.010–0.027 m
  — a 1–3 cm seam pop, acceptable, noted); G2 inversions where expected
  (German Hold P2 -0.75, German Whip P2 -0.76, Back Roll BOTH sides
  -0.74/-0.75, Shining Triangle P1 -0.32/P2 -0.50, Flying ST P1 -0.76,
  Front Suplex 2 P2 phase1 -0.75, Body Slam P2 -0.77).
- Motion-0 skip CONFIRMED: phase-1 clips for 1736/746 start from neutral
  stance (pelvis 0.90, head-pelvis +0.74/+0.76) — 1178/782 are not part
  of the moves.
- Middle Kick (653): foot peaks 0.64 m, knee 0.88 m — a low-mid kick
  (thigh/hip height), not a rib-height kick. Kept; judge the render.

## Prep (PASS 2 — 2026-11-20 ~14:15)

- work/koc2_prep_nakamura.py updated: PEAKS masterpiece 1.20, whip 1.20,
  body_slam_4 1.45 (proof peak); SETTLE shining_triangle, back_roll,
  front_suplex_2, cross_armbar, flying_shining_triangle (all P2);
  ground_attacker on all P1 (incl. Flying ST — no longer an aerial
  fragment). Report: work/koc2_prep_report_nakamura.md (regenerated).
- Body Slam 4 prep REPRODUCES the MVS lane's proof numbers exactly
  (Type B, flip 49-86, apex f58, slam f103, max_offset +0.79) — an
  independent end-to-end confirmation of the +591 rule.
- German Whip P2: Type B, flip 13-27, apex f19, slam f58, peak 1.20.
  Cross Armbar P2: settle 0/239 keys (receiver already grounded — starts
  on the mat, pelvis 0.03–0.72). Chained clips: work/chained/ (17 files,
  3,390 keys total).

## Internal probe (PASS 2 — skeleton sheets, INTERNAL ONLY, never move proof)

work/probe/*.png via the lane's render_sheet.py (regenerated). Read every
clip before spending Blender time:

- Shining Triangle: READS. P1 standing → rolls inverted down (t≈0.4s)
  → triangle leg-lock on the mat (t≈0.8–2.3s) → release → stands. P2
  standing → trapped INVERTED, draped over the attacker during the hold
  (leg up, head down, t≈1.4–2.0s) → dropped flat at the release.
- Masterpiece German Hold: READS. P2 lifted horizontal (t≈0.3s) →
  inverted apex (t≈0.6s) → held INVERTED in the bridge pin (t≈0.9–2.2s)
  → released to the mat. Textbook German hold.
- Back Roll Necklock: READS (pass-1 screen-out VOID). BOTH bodies roll
  (t≈0.4–0.9s); P1 on his back, legs up, holding the necklock
  (t≈1.3–2.6s); P2 arched/bridged under the hold; both flat at release.
  Small 1–3 cm seam pops at phase joins (see G3 note).
- Cross Armbar: READS, now PAIRED. P1 standing → drops to the mat
  (t≈0.4s) → armbar on the mat (t≈1.3–2.7s) → release → stands. P2 on
  the mat throughout (starts downed, pelvis 0.03–0.13).
- Middle Kick: READS as a kick. Chamber (t≈0.27s), roundhouse extension
  out to the side (t≈0.40s), retract (t≈0.60s). Lands low-mid
  (foot 0.64 m) — judge the render.
- German Suplex Whip: READS. P2 lifted → inverted apex (t≈0.5–0.7s) →
  slammed, on the mat by t≈1.0s, sits up at the end. P1 bridges back,
  follows through and lands ON HIS BACK (t≈0.7s onward, legs up) — the
  source motion's release follow-through, not a pairing error.
- Body Slam 4 (spare): READS — textbook (grab → lift → carry horizontal
  at 1.45 → slam → flat). Already rendered by the proof-set lane; not
  re-rendered here.
- Front Suplex 2 (spare): does NOT read as a standalone render. It is a
  clutch PICK-UP: P2 starts on the mat, gets flipped up to standing
  (phase 1), then both stand in a static front clutch for 2.5 s
  (phase 2, no throw). No throw = reads incomplete. Converted, not
  rendered.
- Flying Shining Triangle (spare): converts clean (P1 flips 189° entry,
  350° triangle roll; P2 stays upright through the fly-in, goes down in
  phase 3). Not rendered — 6-move cap; 4th signature, first spare.

## Render list (PASS 2 — 6 moves)

1. middle_kick (37f, P1 only)
2. german_suplex_whip (94f, P1+P2, offset 0.20 — German geometry)
3. masterpiece_german_hold (166f, P1+P2, offset 0.20)
4. shining_triangle (206f, P1+P2, offset 0.10 — STF precedent)
5. back_roll_necklock (232f, P1+P2, offset 0.20 — close-contact roll)
6. cross_armbar (239f, P1+P2, offset 0.15 — Camel precedent)
Total 974 frames. Batch: work/batch_nakamura.sh (same resumable
skip-if-done pattern), launched 2026-11-20 ~14:35 EST as runtime-managed
background exec (session proc_55ebfefd699d, log
work/batch_nakamura_pass2.log). Load avg 5.3 at launch (the
anim-side-by-side lane's batch still running concurrently — its
compose.py PID 47345; do NOT touch).

## Renders (PASS 2)

### Batch killed by a VM reboot (2026-11-20 ~19:32 UTC / ~15:32 EST)
- The pass-2 batch ran 29.7 min, completed 3/6 moves, and was SIGTERMed
  when the VM rebooted (uptime reset to 0; this also explains the pass-1
  SIGTERM — same cause). The reboot wiped Blender (/usr/bin/blender gone;
  system image reset, home preserved). The boot-time os-intent replay is
  reinstalling recorded packages (blender included, expected); the batch
  resumes (skip-if-done) once Blender is back. Shining-triangle frames
  1–147 were lost (no frame-level resume in the driver) and re-render.
- NOTE for the record: the +591 rule was stated in the copied
  koc2_movebase.py's OWN docstring ("2008 move index (rosterdb moveset)
  + 591 = 2011 move index") — the pass-1 error was mine for not reading
  the tool I copied.

### Eye-verification (mechanical + visual, 2026-11-20 ~15:40 EST)
All verified renders: exact frame counts, 960x540, 60fps, full decode OK.
Sheets in work/verify/*_sheet.png.
- Middle Kick (37f): DOES NOT READ — moved to renders/not_reading/ (see
  its README). The foot chambers (knee 0.88) but never extends above the
  knee (foot peaks 0.64 raw / 0.46 after prep); the render's dominant
  visual is a forward bend with the leg trailing behind. Foot-trajectory
  analysis confirms: at peak extension the foot is 0.26 m BELOW the
  pelvis, 0.66 m out to the side — a low chambered swing, not a middle
  kick. REPLACED by Soccer Ball Kick (below).
- German Suplex Whip (94f): READS. Waistlock → both bodies arch backward
  together → receiver inverted at the apex (legs up) → slammed while the
  attacker lands on his back → receiver sits up at the end. Pairing is
  clean, bodies stay in contact through the throw.
- Masterpiece German Hold (166f): READS. Lift → inverted apex → the
  receiver held UPSIDE-DOWN in the bridge pin (legs kicked up, t≈0.9–2.2s)
  → release to the mat. Textbook German hold; the pin hold is the
  clearest moment in the set so far.

### Strike replacement (2026-11-20 ~15:45 EST)
- Middle Kick replaced by Soccer Ball Kick (2011[1671], motions
  5061/5062, 66f/71f, paired). From Nakamura's moveset (slot 165).
  Probe: P1 runs up, swings a low kick through (t≈0.48–0.60s); P2
  starts standing and falls flat (pelvis 0.90→0.13, no inversion) —
  the knockdown sells the strike. Kick (2011[604], motion 642) also
  converted + probed: a low leg kick (foot 0.38), not better — spare only.
- Revised render list (6): soccer-ball-kick (71f, paired, offset 0.65
  default), german-suplex-whip (done), masterpiece-german-hold (done),
  shining-triangle (206f), back-roll-necklock (232f), cross-armbar (239f).
  Total remaining after the reboot: 71+206+232+239 = 748 frames.
- Batch re-launch: pending Blender's return via the os-intent replay
  (in progress 2026-11-20 ~15:45 EST).

### Reboot #2 + libEGL failure (2026-11-20 ~16:13 EST)
- The relaunched batch (pass2b, workspace Blender) completed
  soccer-ball-kick (20:32 UTC) and shining-triangle (21:04 UTC), reached
  back-roll frame 50/232, then was SIGTERMed by a SECOND VM reboot
  (~21:12 UTC, uptime reset). Relaunch (pass2c) failed in 33 s on BOTH
  remaining moves: `Couldn't open libEGL.so.1` — the fresh system image
  lacks libEGL, which Blender dlopens at render init (`blender --version`
  works; only rendering fails). The os-intent replay is running again
  after reboot #2 and should restore libegl1/libegl-mesa0 from cache
  (both debs cached; the ledger records them). A background wait for
  /usr/lib/x86_64-linux-gnu/libEGL.so.1 is running (proc_09d37d3aa5de);
  the batch resumes when it appears. NOTE: each reboot restores the
  cogentco mirror in ubuntu.sources — removed again (~21:15 UTC) for
  future apt calls, but the running replay update still uses it (slow).

### Eye-verification continued (2026-11-20 ~16:20 EST)
- Shining Triangle (206f): READS. Clinch → roll down inverted → triangle
  hold with the receiver draped upside-down, legs up (t≈1.0–2.3s) →
  release → attacker stands, receiver flat. The hold frames show the
  classic triangle shape; pairing is clean throughout.
- Soccer Ball Kick (71f): DOES NOT READ — moved to renders/not_reading/.
  The receiver staggers and falls, but the attacker's kick is invisible:
  foot peaks 0.47 m, the swing is lost in the walk cycle, and the
  receiver is already leaning back before the kick lands (P2 starts
  mid-stagger — phase mismatch). Reads as a shove/fall, not a kick.
  REPLACED by Dropkick (below).

### Middle Kick from clutch — parent follow-up (2026-11-20 ~16:15 EST)
- 2011[2739] (2008[2148], slot 58) = motions 6075 (152f) + 6076 (171f).
  Converted + probed. VERDICT: NOT a clean standalone middle kick — it
  is a 2.5 s CLINCH sequence: P1 shuffles in a clinch with two LOW leg
  extensions (feet never above 0.49 m, at t≈1.15s and t≈1.85s), P2
  stumbles in the clinch and falls flat at t≈2.1s. The move starts
  mid-pose (P1's foot already raised at t=0). No clean middle kick is
  hiding in it — the parent's hypothesis is answered NO. Not rendered.
  Clips: clips/nakamura/middle_kick_clutch__base__P1/P2.json,
  work/chained/middle_kick_clutch__full__P1/P2.json.

### Strike replacement, round 2 (2026-11-20 ~16:30 EST)
- Dropkick (2011[1096], motions 3508/3509, 77f/99f, paired) READS on the
  sheets: P1 crouch-loads, launches horizontal with feet to 1.38 m
  (t≈0.4–0.7s), lands flat; P2 stands, starts falling at t≈0.73s (aligned
  with the launch), flat by t≈1.3s. The no-vertical-root limit means the
  jump reads as a low horizontal launch rather than a high flyer, but
  the horizontal body + extended feet + receiver knockdown is
  unmistakable. RENDERING as the strike (100f, offset 0.65 default).
- Also tested: Stomach Knee Lift (2011[2713]) — knee only 0.55 m, P2
  never moves (pelvis pinned 0.90) — does not read, spare only. Elbow
  Smash (2011[634], 50f) converted + probed, spare only (dropkick won).
- Revised render list (6): dropkick (100f), german-suplex-whip (done),
  masterpiece-german-hold (done), shining-triangle (done),
  back-roll-necklock (232f), cross-armbar (239f). Remaining after the
  reboot: 100+232+239 = 571 frames.

### Runtime restart recovery + Dropkick verdict (2026-11-20 ~17:25 EST)
- The pass2d batch exec lost its session to a RUNTIME restart (VM did
  NOT reboot — uptime 1:13; load 47). Verified from checkpoints:
  dropkick COMPLETED (mp4+gif, 22:13 UTC); back-roll reached f_0042
  (frames 43–50 in the dir were stale pass2b frames — cleaned before
  relaunch); cross-armbar not started; no batch/compose processes left.
  Relaunched as pass2e (session proc_470b537ce053, log
  work/batch_nakamura_pass2e.log) — skips the 4 done moves, renders
  back-roll + cross-armbar.
- Dropkick (100f): READS. Crouch-load → feet-first low launch (t≈0.60s,
  feet into the receiver's legs) → receiver topples backward flat →
  both on the mat. Caveat: it reads as a LOW dropkick (contact at the
  receiver's knees, not the chest) — the prep's ground_attacker lowered
  the P1 launch by up to 0.59 m and the v1 converter has no vertical
  root, so the jump has no height. The feet-first launch + knockdown is
  unmistakable; not re-rendered (a chest-height version would need a
  1-line prep exclusion + 100f re-render — flagged as an option for the
  parent, not done). Full-size launch frames: work/verify/dropkick_launch.png.

### Reboot #3 + Back Roll verdict (2026-11-20 ~18:15 EST)
- The pass2e batch was SIGTERMed by a THIRD VM reboot (~23:14 UTC).
  Verified: back-roll-necklock COMPLETED (mp4+gif, 22:57 UTC, 232f);
  cross-armbar reached 87/239 frames (cleaned, re-rendering). libEGL
  was wiped again by the reboot — restored the same way (cogentco
  removed from ubuntu.sources, azure-only update 37s, install
  libegl1+libegl-mesa0 from cache). Relaunched as pass2f (session
  proc_c4d37263268b, log work/batch_nakamura_pass2f.log) — only
  cross-armbar remains (239f). Load was 2.5 after the reboot (contention
  cleared), so it should finish fast.
- Back Roll Necklock (232f): READS. Clinch from behind (t≈0.10s, both
  figures present — they overlap from this camera angle) → BOTH bodies
  flip together in the roll (t≈0.7s, inverted tangle) → mat necklock
  hold (t≈1.2–2.7s: receiver arched/bridged, attacker draped over,
  legs up) → release with an inverted roll-out (t≈3.15s) → both flat
  (t≈3.63s). The mid-roll frames are inherently tangled (two bodies
  rolling together) but the sequence is legible throughout. The 1–3 cm
  phase-seam pops (see G3 note) are not visible in the render.

### Runtime restart #2 + frame-level resume fix (2026-11-20 ~18:30 EST)
- The pass2f batch exec lost its session to a SECOND runtime restart
  (VM did NOT reboot — uptime 15 min; load 81). Verified: cross-armbar
  reached 50/239 frames, no mp4; no batch processes left; libEGL still
  present. Cross-armbar had now lost 87 + 50 frames to restarts with no
  frame resume, so I added frame-level resume to MY copy of the driver
  (work/tools/render_clip_blender.py — the lane's copy untouched):
  `valid_jpeg()` (exists, >10KB, ends FFD9 EOI) skips already-rendered
  frames; a kill mid-save leaves a truncated file without EOI, so it is
  re-rendered. Verified working: pass2g (session proc_f8db67fe2e76, log
  work/batch_nakamura_pass2g.log) skipped the 5 done moves, resumed the
  50 cross-armbar frames, and reached f_0064 within ~3 min (~9s/frame).
  Any future restart now costs only the in-flight frame, not the move.

### Batch complete + Cross Armbar verdict (2026-11-21 ~00:45 EST)
- Pass2g finished with exit 0 (74.6 min) — all 6 renders complete.
- Cross Armbar (239f): READS. Entry (attacker crouches over the downed
  receiver, working the arm, t≈0.25s) → spin/drop into the lock
  (t≈0.75s) → textbook supine cross armbar hold (t≈1.2–2.7s: attacker
  on their back, legs crossed over the receiver's body, arm trapped and
  extended) → release → attacker stands, receiver flat (t≈3.7s). The
  hold frames are unmistakable; pairing is clean throughout.

## FINAL — all 6 renders verified (2026-11-21 ~00:50 EST)
1. Shining Triangle (206f) — READS
2. Masterpiece German Hold (166f) — READS
3. Back Roll Necklock (232f) — READS
4. Cross Armbar (239f) — READS
5. German Suplex Whip (94f) — READS
6. Dropkick (100f) — READS (low-contact caveat: feet hit the receiver's
   knees, not the chest — prep grounding + no vertical root in v1)
All 960x540, 60fps, exact frame counts, full decode OK, mp4+gif in
renders/. All on the GENERIC body (BANNON_repaired.glb) — NOT Nakamura's
KoC2 model; label outputs honestly as motion renders on the generic body.
Not reading (quarantined in renders/not_reading/): Middle Kick (654),
Soccer Ball Kick (1671). 2011[2739] clutch Middle Kick: clinch sequence,
not a clean middle kick — not rendered. Spares converted but not
rendered: Flying Shining Triangle (746), Front Suplex 2 (1648),
Body Slam 4 (2592, = proof-set bodyslam), Kick (604), Elbow Smash (634),
Stomach Knee Lift (2713), Rolling Dropkick not converted.
