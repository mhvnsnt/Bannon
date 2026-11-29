# PAIR-MODEL.md — the measured 2K26 pair-system data model (lane C, 2026-11-28)

Branch `wiring/role-map-load-451` @ `e7bb31f9`. Sources: `assets/moves/2k26/`
on main, `BANNON_ANIMFIX.js` v1.3.0, `BANNON_v150.html`. Nothing in this file
is asserted — every number was measured from the files named. Full
provenance per track/phase lives inside `opponent-tracks-extended.json` and
`contact-timing-extended.json` (top-level `provenance` map, keyed by clip
name: clip hashes + how measured).

## 1. The full pair file (the ground truth)

`assets/moves/2k26/pairs-animit/` holds 4 full pair files (a 5th was counted
in the audit; 4 were read in full here):

| file | move | tracks / performer | drift |
|---|---|---|---|
| `animit_2k26_suplex_8.json` | Suplex 8 (motion 4022) | 70 | 2.1 mm / 0.13 deg |
| `animit_55256__080.json` | motion 55256__080 | 70 | 1.7–5.5 mm / 0.03–0.30 deg |
| `animit_55256__100.json` | motion 55256__100 | 70 | (same band) |
| `animit_55257__025.json` | motion 55257__025 | 70 | 4.2 m when the staging yaw is NOT applied to the `_root` translation (see yaw rule) |

Each performer carries 70 tracks, including `J_Opponent`, `J_Dock`,
`J_anim_origin`, 5 camera tracks (`J_Cam1` / `Cam1_fov` / `Cam2` /
`Cam2_fov` / `Cam_Offset`), plus `_root` and `_hipsLocal`. Drift bars:
20 mm / 2.0 deg.

### The anchor math

`_staging` method everywhere: **`M = S o R0^-1`**, where `S` = attacker
`J_Opponent` world transform at t=0, `R0` = receiver root world at t=0.
The receiver is placed at the `_staging.receiver.position` offset, then its
clip plays. Receiver offsets (measured):

| motion | receiver offset `[x, y, z]` | yaw |
|---|---|---|
| 4022 Suplex 8 | `[0.3639, 0, -1.2176]` | 0 |
| 55256__080 | `[-0.8294, 0.0006, -0.022]` | 0.009 rad |
| 55256__100 | `[-0.9141, 0.0016, -0.0219]` | — |
| 55257__025 | `[-0.0134, 0, -1.1109]` | — |

Frame: glTF, +X left / +Y up / +Z forward, metres
(`staging/2k26-staging.json`, 42,466 B). `mat_top_file_y` 1.0668; capture
distance 1.28 m; `dock_offset_J` `[0.759, 0, -0.032]`; lift blend over the
first 25% of LIFT. **Yaw rule: a staging yaw MUST rotate the `_root`
translation too** — 55257__025 drifted 4.2 m when it was not rotated.
Deliver release default 0.5.

`ring_staging.csv` (16,769 B) corrections, measured: German Suplex 7
DIVERGES BODY-OUT, corrected +0.15 m; Powerbomb 3 CORNER was staged at
centre, corrected to corner (-1.65, -1.65, yaw 210); Suplex 8 RINGSIDE origin
[5.5, -1.067, 0], yaw -90.

### J_Opponent FK (the facts the extension stands on)

From `tools/retarget/extract_opponent_tracks.cjs`'s own header, verified
against the decoded clips: **J_Opponent world == VIC J_Root world + a
CONSTANT offset** (15409: 1.289 m; 4022: 1.271 m, constant to <1 mm).
J_Root can SNAP 180 deg in one frame, so everything is computed from WORLD
transforms. 3 of the 10 K26 grapple motions have NO J_Opponent track (11753,
11752, 50199) — their tracks are SYNTHESIZED from the VIC clip's J_Root
trajectory anchored at the median grab-connect dock. Anchor frame (native) =
first frame the fighters are within 0.8 m. Yaw steps over 45 deg are
de-stepped. Impact frame = steepest downward VIC hips velocity after apex,
gated at 0.5 m/s.

## 2. The previews do NOT lose pair data uniformly (correction to the audit)

The audit's blanket "23-track" claim is wrong. Measured:

| preview (`clips-animit-retargeted/moves/`) | motion | tracks | dropped vs full 70 | `_staging` |
|---|---|---|---|---|
| `2k26_2k26_belly_to_belly_suplex_3.json` | 50532 | **61** | 9 (5 cam + J_Dock + J_FootIK_L/R + J_Opponent) | degenerate `[0,0,0]`, method "M = pure translation t = A_att(0) - R_rec(0)" |
| `2k26_2k26_chokeslam_1.json` | 50199 | **23** | 47 (all 5 cam, J_Dock, J_FootIK_L/R, J_Opponent, all 8 finger F0, all 30 finger mixamorig tracks) | degenerate `[0,0,0]` |
| `2k26_2k26_double_chokeslam_2.json` | 1294 | **70** | 0 — full | true `[0.0623, 0, -1.3615]`, method M = S o R0^-1 |

Losing `J_Opponent` in a preview = losing the pair anchor. The 23-track
files keep the choreography but not the anchor; the 61-track file keeps
almost everything except the anchor; only the 70-track file is a true pair.
(`moves/` holds 1,687 files; the contents API paginates at 1,000.)

## 3. Opponent tracks — 28 → 84 keys (+56, 28 motions)

Shipped: `assets/moves/2k26/k26-opponent-tracks.json`, format
`k26-opponent-tracks/1`, generated 2026-11-23T02:25:22.591Z, tool
`tools/retarget/extract_opponent_tracks.cjs`. 28 keys over 12 motions
(50079, 50199, 4022, 15409, 50005, 11753, 50378, 50552, 11752, 1294 +
breakers 130/132).

Extended: `opponent-tracks-extended.json` — a FULL SUPERSET (28 shipped,
copied verbatim, + 56 new = 84 keys; 9,299 keyframe entries, 5,947 of them
new). Provenance per entry (top-level `provenance` map): ATK/VIC clip
hashes (16-hex), frames, source, heightSource, anchor/apex/impact/land
frames, meanSc, pair-build staging method, and the exact method string.

Conventions (shipped, unchanged): `t` = seconds from segment start; `p` =
victim root offset in the ATTACKER-ANCHOR frame, J-space metres
`[forward, up, left]`, shoulder-scaled; `y` = engine root lift above floor
(hips height × scale − 0.9); `yaw` = engine facing delta (radians) added to
attacker facing. `dockMedianJ [0.759, 0, -0.032]`; engine blends the track
in over the first 25% of LIFT (capture starts 1.28 m apart; engine starts
docked). Entry shape:
`{motionId, moveName, kind, frameRange, fps:60, keyStep:2, source,
heightSource, anchorFrame, meanSc, apexFrame, impactFrame, landFrame,
keys:[{t, p:[fwd, lift|null, left], yaw}]}`. `lift` is null when the height
is procedural (engine keeps its own).

### How the 56 were built (no invented data)

The repo's own tools exist on main and RUN on this box:
`tools/retarget/extract_opponent_tracks.cjs` + `compute_contact_timing.cjs`.
Lane C ran them parametrised (`extend/extract_one.cjs`, FK math
byte-identical; `--segments` JSON; dock-median synth fallback changed to the
shipped `[0.759, 0, -0.032]`; `--manifest` override) driven by
`extend/run_batch.py`: pass 1 `kind='full'` at keyStep=1 for apex
refinement, pass 2 LIFT `[0,apex]` + DLV `[apex,end]` at keyStep=2 — the
shipped pipeline shape. Clips fetched one motion at a time via the contents
API (decoded clips are Git-LFS-backed: plain raw URLs 404; the contents
`download_url` carries the short-lived LFS token, never logged) and deleted
after each run; outputs written incrementally.

**Validation PASSED on motion 4022 (2026-11-27 ~22:45 CST): bit-exact
reproduction** — max |dp| 0.00000 m, max |dyaw| 0.00000 rad, anchor 142,
apex 309, meanSc LIFT 1.0149 / DLV 1.0499, releasePhase 0.2887 = shipped.
(First validation run failed on a 1-frame apex sampling artifact: keyStep=2
pass-1 found apex 308 vs shipped 309 — the shipped apex came from the
baker's split; fixed with keyStep=1 pass-1.)

### Batch result (32 attempted, 28 succeeded, 4 failed — see §6 / GAPS.md)

| motion | name | LIFT/DLV keys | apex | anchor | DLV impact / land / releaseFrame | releasePhase |
|---|---|---|---|---|---|---|
| 4032 | Barricade Back Suplex | 95 / 105 | 188 | 54 | 202 / 258 / 258 | 0.3365 |
| 11709 | Single Underhook Suplex | 153 / 114 | 304 | 50 | 320 / 320 / 320 | 0.0711 |
| 11772 | 2K26 Gutwrench Suplex 6 | 87 / 152 | 171 | 32 | 235 / 235 / 235 | 0.2119 |
| 11781 | Kneeling Forearm Sledge | 46 / 181 | 89 | 36 | 163 / 165 / 165 | 0.2111 |
| 11795 | Stunner 3 | 35 / 73 | 68 | 0 | 74 / — / 74 | 0.0420 |
| 15403 | 2K26 Chokeslam 11 | 168 / 87 | 334 | 74 | 362 / 368 / 368 | 0.1988 |
| 15404 | Exploder Suplex 4 | 177 / 80 | 352 | 90 | 378 / 382 / 382 | 0.1899 |
| 15406 | 2K26 Fallaway Slam 4 | 200 / 78 | 397 | 68 | 421 / 423 / 423 | 0.1699 |
| 15412 | 2K26 Northern Lights Suplex 5 | 122 / 86 | 242 | 64 | 282 / 282 / 282 | 0.2353 |
| 15415 | Pumphandle Suplex 5 | 117 / 86 | 231 | 70 | 253 / 255 / 255 | 0.1420 |
| 15416 | 2K26 Powerbomb 15 | 184 / 69 | 365 | 72 | 391 / 393 / 393 | 0.2074 |
| 15418 | Cradle Lift Samoan Drop 2 | 166 / 178 | 330 | 58 | 510 / 512 / 512 | **0.5141** |
| 15419 | Side Slam 2 | 121 / 77 | 239 | 132 | 295 / 299 / 299 | 0.3974 |
| 15420 | 2K26 Spinebuster 14 | 75 / 107 | 148 | 74 | 180 / 182 / 182 | 0.1611 |
| 15421 | 2K26 Suplex 9 | 206 / 133 | 409 | 160 | 437 / 439 / 439 | 0.1136 |
| 15422 | Crucifix Powerbomb 2 | 196 / 106 | 390 | 60 | 420 / 426 / 426 | 0.1714 |
| 50003 | Butterfly Backbreaker 1 | 122 / 83 | 242 | 60 | 278 / 320 / 320 | **0.4785** |
| 50007 | Exploder Suplex 7 | 81 / 127 | 159 | 14 | 181 / 183 / 183 | 0.0956 |
| 50017 | Gutwrench Powerbomb 3 | 9 / 66 | 16 | 94 | 22 / 18 / 22 | 0.0462 |
| 50043 | 2K26 Northern Lights Suplex 4 | 42 / 76 | 82 | 0 | — / 84 / 84 | 0.0134 |
| 50050 | Pumphandle Facebuster | 40 / 44 | 78 | 76 | 100 / — / 100 | 0.2558 |
| 50054 | 2K26 Gutwrench Suplex 5 | 44 / 80 | 86 | 66 | 108 / 108 / 108 | 0.1401 |
| 50093 | 2K26 Fisherman Suplex 2 | 104 / 82 | 205 | 94 | 233 / 235 / 235 | 0.1852 |
| 50107 | Hammerlock Suplex 1 | 130 / 145 | 258 | 78 | 278 / 280 / 280 | 0.0767 |
| 50133 | Samoan Spike 3 | 83 / 195 | 164 | 30 | 190 / 192 / 192 | 0.0722 |
| 50143 | Samoan Spike 2 | 74 / 201 | 145 | 38 | 191 / 193 / 193 | 0.1200 |
| 50145 | High Angle Spinebuster | 43 / 95 | 83 | 0 | — / 85 / 85 | 0.0107 |
| 50157 | Butterfly DDT 3 | 6 / 115 | 10 | 132 | 22 / 24 / 24 | 0.0617 |

All 56 new keys: `source` = `j-opponent` (native). Height: `hips` except
50157 (both keys `procedural` — its VIC clip carries no usable hips height;
the engine keeps procedural height). Impact/land are DLV-side measurements
(the LIFT side has neither by construction — LIFT ends at the apex).

## 4. Contact timing — 11 → 39 grapple phases (+28); strikes unchanged (5)

Shipped: `assets/moves/2k26/k26-contact-timing.json`, format
`k26-contact-timing/1`, generated 2026-11-23T02:25:32.184Z, tool
`tools/retarget/compute_contact_timing.cjs`. 5 strikes + 11 grapples.

Extended: `contact-timing-extended.json` — FULL SUPERSET (11 shipped
grapples, copied verbatim, + 28 new = 39 grapples; 5 strikes unchanged,
copied verbatim). Provenance per entry (44 entries: 39 grapples + 5
strikes).

Method `hips-impact` (shipped, unchanged): releaseFrame = later of impact
frame and land frame (hips first at mat height); releasePhase = phase WITHIN
the DELIVER segment. Engine default when no entry exists: 0.5. The
J_Opponent-marker limb-distance method for strike contacts was tried and
REJECTED (only the sliding clothesline reproduced; chop +17 frames, back
elbow +6) — not used here.

**Range: 0.0107–0.5141, mean 0.1948** (shipped 11 were 0.0987–0.4232).
Two new entries release PAST halfway — 15418 Cradle Lift Samoan Drop 2
(0.5141) and 50003 Butterfly Backbreaker 1 (0.4785) — so the 0.5 default
would have released them early; the table must be read, never assumed.
Edge cases, all handled by the later-of-impact/land rule: 50043 and 50145
have impact = None (no steep descent detected) → release = land frame;
11795 and 50050 have land = None → release = impact frame; 50017 has land
(18) BEFORE impact (22) → release = impact frame (22). Strikes (shipped):
OVERHAND CHOP 0.5, LEFT HOOK 0.5667, SLIDING CLOTHESLINE 0.1778, BACK ELBOW
TO GUT 0.5, RIGHT OVERHAND PUNCH 0.5667.

## 5. The engine grapple path (measured, v150 + ANIMFIX v1.3.0)

- `K26_COMBAT` brick inlined at v150 lines 107770–108318 (canonical
  `tools/retarget/bricks/BANNON_K26_COMBAT.js`) binds 10 grapple positions
  (4 re-bound: POWERBOMB, CHOKESLAM, VERTICAL_SUPLEX, BACK_SUPLEX; 6 new:
  POWERBOMB_3, POWERBOMB_16, CHOKESLAM_2, CHOKESLAM_4, SUPLEX_11,
  DOUBLE_CHOKESLAM) to K26 LIFT/DLV clips via `GRAPPLE_POSITIONS[].mocap`.
- `GRAPPLE_MATRIX` at v150 11063 (front/rear × special/cross/jab/kick ×
  up/down/left/right/neutral, `_M` power variants). `grappleDeliver` ~11300;
  `_releaseSlam` ~11400; `poseDeliver` 11491 (attacker root is procedural —
  `root.position.set(x, RING.floorY + zoneY, z)`; mocap DELIVER via
  `studioApplyClipPose`; release at `releasePhaseFor(_mcd.DELIVER)` when a
  mocap clip is bound, else hardcoded `ph>=0.5`); `_slamVictimKin` 12254
  (procedural DELIVERY_KIN arcs); `poseGrabbed` 12304 (drops the receiver to
  idle if the attacker stops grappling/delivering — the lock-break path, line
  12308); `startGrab` 11040 (sets `opp.state='grabbed'`,
  `grabbedBy=this`; NO dock snap); `grappleAdvance` 11157 (stage 1→2→3→
  deliver; no snap at 1→2).
- EUPHORIA brick (~v150 114130+) wraps `_slamVictimKin` + `poseGrabbed`,
  overriding the victim root from opponent tracks (blend 0.55 s of lift) and
  exposing `releasePhaseFor` (default 0.5), `sampleTrack`, `tracksUrl` /
  `timingUrl` fetches.
- `updateAI` 13994 already returns early for ragdoll/getup/grabbed/grab
  (`wantMove=0`) but NOT for the `deliver` attacker — the hole the move lock
  closes.
- **There was NO lock-up snap / no "dock" anywhere in v150** (every "dock"
  hit is UI docking) — the tables' convention said "the engine starts
  docked" but no code did it. That is what `BANNON_PAIR.snapToDock` adds.
- ANIMFIX: `tieUpOk` (lines 529–530) yields tie-up at grappleStage ≤1 to
  "the engine's grip glue"; `REACT_STATES` maps grab/grabbed→tie_up;
  `want()`/`reactWant()` skip clip-driven bodies; SKIP regex (line 51) skips
  J_Opponent/J_Dock/J_anim_origin/J_Cam in `bind()`; DEPOP skip list includes
  J_Opponent/J_Dock; FALLS excludes grabbed/deliver from antiSink; footIK /
  groundLock only run for idle/stance/loco kinds. ANIMFIX is inlined in v150
  at 139771–140424; `inject_animfix.py` replaces the block between markers
  in BOTH `BANNON_v150.html` and `BANNON_v150.src.html`.

## 6. What BANNON_PAIR.js does with this model

Staged at `tools/retarget/bricks/BANNON_PAIR.js` (34,539 B, v1.0.0).
Loads the extended tables first, the shipped tables as base (extended wins
on collision; there are none by construction), and merges them.

- **(2) Shared anchor** — `snapToDock()`: at grappleStage 1→2, the receiver
  snaps to the dock FIRST: the LIFT track's first key, else the pair file's
  `_staging` receiver offset, else `dockMedianJ [0.759, 0, -0.032]`. The
  snap rotates the receiver's root translation as well as its facing
  (staging yaw rule). Hooked at `grappleAdvance` (stage 1→2) and at
  `startGrab` (lock creation).
- **(3) Root motion as one unit** — `carryWithAttacker()`: while locked, the
  receiver's ground position + facing = attacker root + track offset,
  sampled on the ATTACKER's clip phase (same `__clipPhase` the attacker
  uses). The attacker's own root motion stays engine-driven (procedural
  `_slam` arc / bound clip phase); the pair couples the receiver to it, so
  when a later lane binds the ATK clip `_root` to the attacker, the receiver
  follows with no change here. The track's per-frame `p`/`yaw` IS the
  relative choreography; the attacker's root delta IS the shared travel.
  Hooked at `poseGrabbed` (runs outermost/last — the PAIR block loads after
  EUPHORIA, so the pair drive wins over the EUPHORIA override while locked).
- **(4) Move lock** — `lockPair()` / `unlockPair()` / `tick()`: from the
  lock-up snap until the release, both bodies are locked. `updateAI` is
  parked for the `deliver` attacker as well as the `grabbed` receiver;
  `poseGrabbed` may not drop the receiver to idle while locked (the old
  lock-break path); damage from anyone EXCEPT the pair attacker is queued
  and flushed in order at unlock, never dropped; a watchdog unlocks a stale
  lock (older than the bound clips' duration + 2 s) so a lock can never
  deadlock a match. At the release phase the lock ends in the same frame
  `_releaseSlam` launches the ragdoll — physics takes over at
  release/knockdown, never mid-move.
- **(1) Paired choreography** — grapple binds go through the brick.
  `startGrab` resolves the position's bound LIFT/DLV clips to track keys;
  if NO track exists for the bound position, the grab runs the legacy
  procedural path untouched (`stats.miss++` — never blocks a grab). Release
  phase comes from the extended timing table (hips-impact), default 0.5
  when no entry exists. Pin is untouched: after release the receiver
  ragdolls, the down label reads `'down'`, the ZONE pin handler connects.
- Kill switch: `window.BANNON_PAIR_OFF = true` before load installs nothing;
  `BANNON_PAIR.disable()` restores the originals. Node-safe self-test:
  `BANNON_PAIR.selfTest()` — 11 checks, all passing (verified in staging).
- The ANIMFIX side is four hunks only (`ANIMFIX-PATCH.md`): `want()` and
  `mixRole()` yield while locked, `tieUpOk()` returns false while locked,
  the `arm(0)` wrapper ticks `BANNON_PAIR.tick(f)` per fighter per frame.
  `groundLock` / `footIK` / `antiSink` / `depop` / `downLabel` are
  deliberately UNCHANGED (line refs in the patch doc).

## 7. VPW2 re-unite — sample 1 of 1 (German suplex)

`vpw2_german_suplex_pair.json` in this staging dir. Method: stem-name match
+ FID pair 0x27E8/0x27E9 in each file's `_aki` block + identical duration
(0.3667 s), fps (60), key count (22) + roots sharing one OM frame (verified
by the per-key root-delta trajectory). Sources:
`arcade/moveset/data/converted/vpw2/vpw2_german_suplex__P1.json` (blob
`a1f3ea5f…`, 21,434 B, anim_id 1938) and `__P2.json` (blob `54ab2928…`,
21,643 B, anim_id 1939), re-fetched from main via the git blobs API
2026-11-28 (the contents API 404s on these exact paths while the directory
listing returns them — a GitHub API inconsistency, worked around via
`git/blobs/<sha>`; see GAPS.md).

Measured: P1 root t0 `[0, 0]`, P2 root t0 `[0.25, 0]`; receiver offset
`[0.25, 0, 0]`; relative shoulder-line yaw at t=0 **+12.81 deg** (P2 minus
P1, atan2(z,x) convention — SIGN CONVENTION UNVERIFIED, see below);
root-delta trajectory P2−P1: 0.25 → 0.566 (t=0.20 s, over the attacker's
head) → −0.125 (t=0.35 s, behind the attacker) — the German arc; relative
yaw swings +12.8 → −11.4 → +33.9 → +29.5 deg through the move, so a single
static staging yaw is only valid at t=0; world pelvis t0 P1 `[0, 1.0371, 0]`,
P2 `[0.25, 1.0246, 0]` (1.25 cm apart in height); `grapple_offset_m` 0.25
("fitted waistlock"); `grapple_fit` hand_to_belly_mean 0.1866 m,
hand_to_waist_center_mean 0.1541 m; `pair_lift_m` max 0.0012 / mean 0.0001
(this German barely lifts — a snap suplex, not a lift; no LIFT/DLV split
applies). The converter's root_note is carried verbatim: pose pelvis is
root-relative; world pelvis = pose pelvis + per-key root; renderers must add
the per-key root and NOT also apply a fixed receiver offset — so the
`_staging` receiver position is ONLY the t=0 placement.

CAVEATS (in the file, flagged): the yaw sign convention vs the 2K26
`_staging.yaw_deg` convention is unverified, and the OM frame's mapping to
the 2K26 glTF frame was never established — do NOT feed this yaw to the
engine as a 2K26 staging yaw until the frame mapping is verified. No VPW2
opponent-track key or release phase exists yet (the extension pipeline is
J_Opponent-based; VPW2 has no J_Opponent) — a VPW2 track table would be
built from the `relative_root_trajectory` in the pair file; that is a later
lane's job. `BANNON_PAIR.pairFromStaging(att, vic, staging)` is the engine
entry for re-united pairs.

## 8. KoC2 — measured, no re-unite claimed

`koc2-phases/<move>/` holds `mvs_NNNNN.json` (e.g. 10_10_chop: mvs_06249 +
mvs_06250); `koc2-chained` `__full__P1/P2` share a fixed shared world frame
(root note: "RESTORED v1.1: fixed shared move frame… per-key root [x,z] m,
world frame, x=forward; rotY NOT applied"); P1 `root_start_world_m [0,0]`,
P2 `[0.908, -0.096]`; P1 `root_yaw_delta_rad -2.06`, P2 `6.5`;
`_prep {move, side, phases, offsets_max/min, prep_source:
v12_chain_general.py}`; `_chained_from ["phase1"]`; `_koc2.mvs_file`
6249/6250. Chained P1 dur 4.3167 s (259 keys) vs P2 4.5334 s (272 keys) —
DIFFERENT durations (0.2167 s overhang). Chained pelvis t0 differs from the
raw phase file (0.9569 vs 1.085) — chain prep re-bases heights. No verified
re-unite is delivered: the duration mismatch + the re-based heights mean a
KoC2 pair file would need its own measured staging pass, and the move
number (3491) cannot be located (see GAPS.md). Lane-1
`sample-koc2-phase.json` is a 404 error payload, not a real sample.
