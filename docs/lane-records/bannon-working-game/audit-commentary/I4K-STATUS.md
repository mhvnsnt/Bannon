# Lane i4k — COMMENTARY DESK CHECKS (Cole/Graves identity, weapon spawn, desk LOD scope)
Started 2026-11-23 ~01:50 EST. Steer: STEER-PHONE-SPEED-BUDGET.md §4 (read).

## Task 1 — COLE/GRAVES IDENTITY (DONE 2026-11-23 ~02:3x EST — NO FIX)
VERDICT: NOT a swap. 2K26's Cole default attire genuinely includes shades.
Evidence: (1) renders cole_closeup.jpg (shades on clean-shaven Cole face) +
graves_closeup.jpg (bearded Graves, no shades) — faces match labels, bodies
not swapped. (2) SOURCE glb/michael_cole.glb contains mesh M_Glasses (642
verts, bbox over the eyes, y 1.799-1.843 vs eyes 1.814-1.844); source
corey_graves.glb has NO glasses mesh. (3) Head blobs at 09eb8c99 identical
mesh lists (Cole blob 0a159589, 3,961,368 B, generator 'mcd2glb (Bannon 2K26
pull)'; Graves 65363842, 4,757,896 B) — M_Glasses is a 2K source part name,
no visibility flags (plain skinned node, same as M_Head). (4) Baked outputs
preserve mesh lists 1:1 (cole_seated_fk has M_Glasses + M_L/R_A_Acce;
graves baked has M_L_Wrist/M_Socks/M_Combinations) — bake mapping correct;
desk_scene.py seats cole->chair_C, graves->chair_L. (5) No other announcer
source has M_Glasses (Booker/Wade/Rome/Cone all false). Only one attire
each in the repo. Documented in final report; no code change.

## Task 2 — ANNOUNCE-DESK WEAPON SPAWN (FIX READY, spliced + syntax-checked)
VERDICT: spawn was stale — the desk moved. At head 09eb8c99 the real 2K26
desk cluster (merged #406, BANNON_ARENA_PARTS_2K) sits at (0,0,+6.525)
(table 0006, cover, monitors, lights, chairs z~7.55); the MDickie weapon
desk still spawned at (0,0,-5.4), the v1 spot on the WRONG side (the #440
doc calls it "the wrong side and the wrong distance" and leaves the spawn
to the working-game lane). FIX: spawn -> (0,0,5.45), NOT (0,0,6.525):
measured footprints prove the naive move would swallow the MDickie desk
(1.8x0.28x1.03 m) inside the real table (2.489x0.778x1.155 m, front face
z=6.044). 5.45 centers it in the 1.19 m slot between TABLE's back edge
(4.85, table.glb scaled 1.9 m long in Z) and the desk front face — 8 cm
clear each side. Edits (both engine files, identical): SPAWNS entry +
measurement comment + BANNON_DESK header comment + DESK_POS comment +
ARENA_PARTS follow-up comment. DESK_POS itself UNCHANGED (-5.4: the
standing team still stands there until #440 merges; #440 owns the team).
commentary_teams.json NOT touched (#440 owns its _desk_geometry lines).
Spliced via splice_i4k.py; diffs verified; BANNON_WEAPONS + BANNON_DESK
blocks node --check clean. PR #459 OPEN + MERGEABLE
(branch muse/working-game-desk-spawn-i4k @ 0c636d345e5a, base 09eb8c99,
+9/-4 in each engine file, blobs verified on origin). PUSH_I4K_RESULT.json.

## Live verification (OWED)
- Oracle VM SSH probe (ONE, per brief): still DOWN — "Connection timed out
  during banner exchange" (2026-11-23 ~02:5x EST). Do not re-probe blindly.
- Owed: playtest confirmation that the MDickie desk prop sits visibly in
  front of the real desk at (0,0,5.45) with no overlap vs TABLE / 0006.
  Queued behind a quiet VM window (deploy/playtest lane owns it).

## Task 3 — DESK LOD SCOPING (DONE — DESK-LOD-SCOPE.md written, no build)
- 8 baked figures measured (tri counts from JSON chunks; #440-branch blob
  SHAs match local baked/ 8/8): in-scene 5 = 307,045 tris LOD0 (325,045
  incl. hidden 2nd Cody suit ~ the "~330k" figure); all 8 = 484,410.
- j2 ladder applied per figure with measured head/body splits: in-scene
  L1 36,846 / L2 16,301 / L3 15,240 / L4 11,222 (saves ~270-296k).
- Deploy: glb/arena already in WHOLE_DIRS in BOTH deploy lists at head —
  no deploy change needed. Build lane: 32 geometry-only files + brick
  LOD selector; depends on #440 merging first.

## Landing
- ONE PR vs muse/web-upgrade if task 1 and/or 2 produce a fix (Data API only, PAT from mpersona-scaffold/.env,
  never print; verify blobs on origin; verify base SHAs at PUSH time; splice identical edits into BOTH engine files).
- No "perfected" label anywhere.
