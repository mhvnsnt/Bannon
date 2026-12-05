# Before numbers (diagnosis, ~/workspace/bannon-movement/diagnosis/evidence/analysis.json)
# Captured 2026-11-20 by the diagnosis lane, phone 412x915, 668 telemetry records.
# The after-capture must beat these on the same harness/phases/moves.

## Servo error |_arV - animJoint| mean/p95 (m), P1, CLEAN set
- idle:   pelvis 0.159/0.228, haR 0.391/0.603, ftL 0.333/0.574, container 0.159/0.228
- walk:   pelvis 0.457/1.041, haR 0.653/1.288, ftL 0.533/1.040, container 0.378/0.715
- run:    pelvis 0.392/0.744, haR 0.692/1.270, ftL 0.409/0.793, container 0.368/0.744
- strike: pelvis 0.243/0.540, haR 0.699/1.122, ftL 0.381/0.790, container 0.255/0.540
- grapple: UNMEASURED (ragFrac 1.0 — P1 ragdolled after the launch)
- getup:  pelvis 0.237/1.152, haR 0.550/0.885, ftL 0.742/1.553, container 0.375/2.392

## Pelvis height (m) — the crouch-shuffle
- walk: pelTgtY 0.568, pelPosY 0.377 (should be ~0.88-0.90)
- run:  pelTgtY 0.605, pelPosY 0.387
- idle: pelTgtY 0.876, pelPosY 0.855

## Spring error |J.pos-J.tgt| mean/p95 (m), P1
- walk pelvis 0.199/0.408, run pelvis 0.223/0.417 (the pelvis spring can't reach a target at the floor)
- strike haR 0.163/0.559

## CoM-to-support mean/p95/max (m) + torso lean mean/p95/max (deg), P1
- idle:   CoM 0.060/0.228/0.228, lean 38.7/71.9/71.9
- walk:   CoM 0.428/0.815/0.837, lean 43.7/81.2/82.4
- run:    CoM 0.242/0.565/0.565, lean 44.3/80.4/80.4
- strike: CoM 0.194/0.334/0.334, lean 16.9/28.9/28.9
- getup:  CoM 0.162/0.367/0.367, lean 48.4/81.6/81.6

## Foot slide, stance-foot world speed mean (m/s)
- walk: ftL 1.03, ftR 1.24 (p95 5.92/4.83)
- run:  ftL 1.57, ftR 1.01

## Gait
- walk: 8 steps, cadence 4.04/s, step length 0.38m, body speed 0.64 m/s
- run:  5 steps, cadence 3.25/s, step length 0.48m, body speed 0.75 m/s

## Root motion
- strike: root drift during attacks 0.00m (6 attack frames, FIRE JAB / LEO CROSS)

## Launch (root radius max, m) + animated pelvis height max (m)
- strike:  root radius max 19.36, animPelvisY max 10.83  <-- THE LAUNCH
- grapple: root radius max 11.87, animPelvisY max 8.13
- walk:    root radius max 0.62; run: 0.93; getup: 0.83; idle: 0.00

## Bone aim lag (deg)
- EMPTY (regex missed the mixamorig: prefix — re-run with fixed regex)

## Lag estimate (mean spring error / mean target speed)
- walk pelvis 259ms, run pelvis 235ms, strike haR 7ms
- (xcorr was inconclusive: low correlations, search-bound hits)

## Phase sizes (n records, P1)
- idle 24, walk 46, run 36, strike 46, grapple 58, getup 58; clipFrac idle 1.0, walk 0.935, run 1.0, strike 0.043
