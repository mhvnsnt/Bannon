# Lane E — CAMERA + BLOOM + ENTRANCE + ARENA ARTIFACTS: record

Owner M. — Bannon (`mhvnsnt/Bannon`). Lane E is one of seven parallel fix
lanes. Scope: match camera, entrance camera, bloom, D12 arena object, rope
colour, foreground props, crowd deeper cause. No pushes, no merges, no
touching the live server. Workspace only.

## What got fixed (in the splice)

Splice order (per steer): playability -> performance -> AUDIT -> lane E.
Base: `~/workspace/bannon-424-merge-prep/combined-proof/BANNON_v150.html`
(6,561,248 B, md5 `7c6e95f10de9dd664dc5f310d3a762c8` — anim-live +
playability + performance already spliced). The splice imports the audit
splice module and reuses its 76 edits + 13 fragments + 2 span deletions
(C14/C15) — not re-authored — then applies 13 lane-E edits + 1 fragment.
All checks passed: 2 audit spans + 76 audit edits + 13 audit fragments +
13 lane-E edits + 1 lane-E fragment.

Proof engine: `BANNON_v150.laneE.html` (this dir).
Fragment: `_frag_E1_CAMERA_BLOOM_ENTRANCE.js` — `window.BANNON_CAM_E`.
Splice: `splice_lane_E.py`. Pure tests: `tests/test_lane_E_pure.cjs`
(19/19 pass). Headless proof: `probe/probe_fixed.py` (see § Proof).

### E-CAM — match camera (was ~9 m back, fighters ~20% of frame height)
- Cause: `updateCamera` — `dist = clamp(4.8 + sep*0.5, 5.2, 9.5)`,
  `hardZ = 6.5 + dist*0.48`. At sep 2 m the camera sat ~9.3 m from the
  fighters' midpoint; a 1.78 m fighter was ~20–22% of frame height (FOV 50).
- Fix: `dist = clamp(3.6 + sep*0.45, 4.0, 6.5)`; `hardZ = 2.6 + dist*0.55`.
  At sep 2 m: dist 4.5, hardZ 5.08, camera-to-mid ~5.15 m, fighter ~37% of
  frame height, full bodies with visible limbs and holds. Portrait +2.6 and
  lowAction +0.5 kept (portrait horizontal FOV is narrow; a downed fighter
  needs the room).
- Grounding: **[INFERRED]**. No 2K26 camera distance is in hand.
  `director2_wwe.iff` (1.78 MB, in bf01, NOT extracted; unlock via Aurora
  CAK Foundry v1.7.5a) is the file that holds the real numbers; community
  guides list only toggles. The target is frame math (1.78 m / visible
  height at FOV 50), not a 2K26 file. When director2 is decoded, these
  numbers get replaced by the real ones.

### E-ENT — entrance camera (sat inside the crowd)
- Cause: `shotFor` in BANNON_BROADCAST. RAMP `px fx+3.1` put the camera
  over the floor seats (floor seats start at r 5.0 m; camera at
  ~(3.1, 1.45, fz) -> r ~6.75 m, inside the floor-seat band). All shots
  sat at y 0.85–1.5, so the blend path from the match camera dipped
  THROUGH the seated crowd, and the ring hid behind crowd heads.
- Fix: every shot at y >= 1.6 (above seated heads, tops ~1.35 m); RAMP
  lateral +3.1 -> +1.4 (inside the ramp corridor, rampHalf 1.9); RING
  py 0.85 -> 1.6, offsets (1.7, 1.9) -> (1.2, 1.4); STAGE py 1.15 -> 2.1;
  APRON py 1.5 -> 2.05. **[INFERRED]** (same director2 gap as the camera).

### E-BLOOM + E-ROPE — blow-out (D11) and rope colour (D18), one cause
- Cause: the ropes are MeshStandardMaterial color #ff4500 with
  emissiveIntensity 2.2 (procedural ring, L13750) / 1.4 (hex ring, L76765);
  under `UnrealBloomPass(1.35, 0.52, 0.72)` the red-orange ropes exceed
  the threshold at close angles and bloom to cream/white-yellow, while at
  distance they read red-orange. That IS the D18 inconsistency, and the
  same blow-out whites the ring at the reproducing angles (D11).
- Fix: bloom (1.35, 0.52, 0.72) -> (0.90, 0.45, 0.85) **[INFERRED]**;
  both rope emissives -> 0.7. The fragment also guards `BVISUAL.setBloom`
  at runtime (clamps any enable into the retuned envelope; null args and
  `setBloomEnabled` pass through). P2-15 already turns bloom OFF on
  phones; this retune is the desktop angle-specific envelope and does not
  touch the phone path.

### E-PROPS — foreground weapons (B4), cause SETTLED by this lane
- Cause: `BANNON_WEAPONS.spawnAll()` runs from a per-frame `setInterval`
  with NO match-type gate and NO STIP gate, so a plain singles match
  spawns all 9 weapons at the SPAWNS table. TABLE (0,0,3.9) sits dead
  centre in the hard-cam corridor between the camera and the ring; LADDER
  (-5.4,0,0) leans on the ring post in frame; CHAIR (4.6,0,2.6) / BAT
  (-4.6,0,2.6) sit in the near foreground. The audit's B4 trace missed
  this caller (it traced STIP.arm/dressWeapons/BANNON_PROPS only).
  Probe proof: `BANNON_WEAPONS.items` = 9 spawned at the SPAWNS positions
  in a plain singles match (probe2_match.json, probe3_live.json); STIP
  armed = false.
- Fix: move the four foreground items to the far side, outside the
  hard-cam corridor (z in [2,6] near side) and clear of the ramp corridor
  (|x| < 2). Nothing removed; pickup (nearestItem 0.9 m) still works from
  ringside. New: TABLE (-4.2,0,-4.8), LADDER (4.2,0,-4.8), STEEL_CHAIR
  (-5.8,0,-3.2), BASEBALL_BAT (5.8,0,-3.2). Min pairwise spacing across
  all 10 spawns 1.02 m (WOOD_CRATE/BASEBALL_BAT). Unchanged: BARBWIRE_BAT,
  SHOVEL, STEEL_STEPS, ANNOUNCE_DESK, WOOD_CRATE, CARDBOARD_BOX.

### E-CROWD — deeper cause SETTLED by this lane (B6), fix authored
- The live build shows a crowd (probe 3: 3000 fans, 581 near, 32 draw
  calls, 406,110 tris, group visible). The combined-proof engine shows
  NO crowd (probe 2: fans 280, nearFans 280, drawCalls 0, tris 0, group
  null) while the old crowd stays visible.
- Cause (PROVEN, not guessed): the P1-6 performance edit added
  `'billboard'` to PARTS + geos + the far-fan branch, but NOT to the
  per-kind `spec` buckets or `mats`. The first far fan (rWorld > 16 m)
  calls `add('billboard', ...)` -> `spec['billboard'].push` on undefined
  -> TypeError -> `build()` throws mid-loop after the 280 near fans ->
  fans 280, ims [], group null. The pre-audit `onArenaBuilt` had already
  hidden the old crowd, so nothing renders. The P1-6 NOTE deferred the
  material wiring to "the merge job" and it never happened; the `spec`
  omission was not even mentioned.
- Fix (3 text edits in the crowd brick's `build()`): `spec` gains
  `billboard: []`; `mats` gains `billboard:
  patchAtlasMaterial(new THREE.MeshBasicMaterial({ map: shirtTex, side:
  THREE.DoubleSide }), 4, 4)` (shirt atlas, DoubleSide per the P1-6
  NOTE); the `aPattern` condition gains `'billboard'`. With them,
  `build()` completes: 3000 fans at medium, far fans 2 tris each.
  The audit's B6 reorder (hide old crowd only after a successful build)
  is NOT re-authored; it stays the fallback.
- Route per the redirect: already-done source — the fix completes the
  P1-6 fragment in the FIXES bucket; no from-scratch build. (If the
  parent prefers, these 3 edits can move to the performance lane's
  splice; they are labelled E-CROWD-1/2/3 in splice_lane_E.py.)

### E-D12 — IDENTIFIED (not smoke, not procedural)
- The crumpled off-white masses over the ring are the RAW_2K arena's
  STAGE-END STRUCTURE CLUSTER (2K19 MSG bowl, `BANNON_2K_RAW_2K`, 291
  meshes). Raycast from the audit camera pose (probe 5, arena confirmed
  present) through both mass boxes:
  - Bright cores: `0013_sub00_yPBR` (box x -4.69..6.55, y 13.61..15.89,
    z -32.99..-32.63; 1024x1024 map, avg [235,235,235]) and
    `0016_sub00_yPBR` (box x -13.99..-9.05, y 0.79..12.04,
    z -33.79..-27.98; 1024x1024 map, avg [235,235,235]).
  - Backing walls: `000E/000F/0015/001B/0021/0022/0026_sub00` (dark maps,
    avg [20,21,21] / [24,25,26] when loaded).
- Proof it is NOT smoke (B3): `BANNON_FX._pts` is null at walk_end, and
  the rays hit arena meshes, not points. Proof it is NOT procedural:
  probe 4 (arena absent) found no procedural mesh on those rays.
- Why beige: the audit frame's pixels on the dark-mesh rays are BEIGE
  (m2_center (204,181,160); mass-2 mean 156 vs dark-sky control 43), so
  at capture time those textures had NOT loaded and the meshes rendered
  untextured white (#ffffff material colour) warmed by the stage lights.
  Two parts: (a) TRANSIENT texture-streaming lag — the arena GLB
  attaches at match start and its textures stream in over ~1–3 min;
  (b) PERMANENT near-white maps on 0013/0016 even when loaded.
- Fix: none in this brick — there is no mesh to hide and no material to
  retune without breaking the real arena. Arena lane owns: (a) preload
  the arena GLB + textures before the match (streaming design /
  P0-2 preload); (b) verify the 0013/0016 1024^2 maps against the 2K19
  source — if the source is dark, the converter output is wrong and
  needs re-conversion. Exact blocker for (b): the 2K19 source texture
  for bakedfile parts 0013/0016 in arstadium00029; no parts catalog
  mapping chunk IDs to semantic names was found in the workspace
  (searched `arstadium00029` docs; A1-lane GLB analysis covers the bowl
  profiles, not per-mesh texture provenance).
- Route per the redirect: already-done source — the object IS the
  already-extracted 2K19 arena GLB (arstadium00029 + arfloor00062);
  nothing was built from scratch. No community/mod source was needed:
  the identification came from the live scene data (raycast + texture
  sampling), not from an external hunt.

## NOT re-authored (audit fixes / other lanes)
- B3 white pixel block — audit fix (soft-dot map, NormalBlending, smoke
  cap 0.9). D12 is a different artifact (see above), not B3.
- B6 crowd reorder — audit fix. Only the deeper cause (P1-6 completion)
  is lane E's, see E-CROWD.
- B7 HUD overlap — audit fix + lane F. No HUD code touched here.
- Referee appearing/disappearing is BY DESIGN (BANNON_REF.update hides
  the ref outside a fight) — not touched.

## What is still gated / refused, and the route taken
- 2K26 camera distances + bloom values: NOT measured. Exact blocker:
  `director2_wwe.iff` (1.78 MB) in bf01, unextracted; unlock via Aurora
  CAK Foundry v1.7.5a. Targets are labelled [INFERRED] everywhere.
  Route: already-done sources hunted first (community guides, decrypt
  inventory, sourcing-routes.md) — they hold toggles only, no numbers.
- D12 part (b): 0013/0016 map verification vs the 2K19 source — arena
  lane's job; exact file need is the 2K19 source texture for bakedfile
  parts 0013/0016 in arstadium00029. No from-scratch rebuild.
- Nothing else in this lane's scope is gated. The crowd, props, camera,
  entrance, bloom and ropes fixes are all authored, spliced and tested
  below.

## Proof

### Pure-logic tests — 19/19 pass
`node tests/test_lane_E_pure.cjs` — matchDist clamps (4.0/4.5/6.5,
portrait +2.6, lowAction +0.5), hardZ(4.5)=5.075, frameFraction 0.37 new
vs 0.21 old (>1.6x), entrance shots all py >= 1.6 with RAMP inside the
ramp corridor, bloom retune direction, rope emissive 0.7, prop placement
(no corridor item, |x| >= 4.2, min spacing 1.02 m), crowd-fix spec.

### Splice — all checks pass
`python3 splice_lane_E.py` — 2 audit spans + 76 audit edits + 13 audit
fragments + 13 lane-E edits + 1 lane-E fragment; every anchor asserted
exactly once.

### Headless proof (fixed engine) — probe_fixed + probe_bloom
`probe/probe_fixed.py` against `BANNON_v150.laneE.html` (headless Chrome /
SwiftShader, 800x500). Two `BANNON_CAM_E.verify()` samples, 45 s and ~8 min
after `startFight`:

- Camera: sep 3.0 -> dist 5.81, frameFraction 0.328 (45 s); sep 1.64 ->
  dist 5.26, frameFraction 0.363 (~8 min). Target ~0.37; old camera
  ~0.21. The residual gap to the formula's expected dist (4.95 / 4.34)
  is the camera's lerp lag under SwiftShader (~1 frame per 40–170 s, so
  the lerp never settles in headless time); on a real GPU at 60 fps the
  lerp settles in ~1 s. Frame fraction is the honest metric: fighters
  occupy ~33–36% of frame height, vs ~20% before.
- Bloom: strength 0.9, radius 0.45, threshold 0.85 live in both samples
  (was 1.35/0.52/0.72). Enabled false in the headless run — the tier
  system disables bloom on slow devices by design (P2-15/perf); see the
  bloom-on probe below.
- Ropes: #ff4500, emissiveIntensity 0.7 in both samples (was 2.2).
- Props: all 10 at the new positions; inCorridor false for every item in
  both samples. TABLE (-4.2,-4.8), LADDER (4.2,-4.8), CHAIR (-5.8,-3.2),
  BAT (5.8,-3.2).
- Crowd: fans 3000 (was 280), nearFans 416, drawCalls 36 (was 0), tris
  85,202 (was 0), group visible true with 36 children, atlasPatched true,
  bowl arstadium00029, bowlScale 1.0, bowlSource arena2k (the arena bowl
  was adopted and the rebuild after adoption WORKED — the spec/mats fix
  holds). 85,202 tris is the P1-6 design working: 416 near fans
  articulated (~186 tris each) + 2,584 far fans as 2-tri billboards.
- Frames: `probe/fixed_match.png` and `probe/fixed_match2.png` — full
  bodies with visible limbs, crowd visible behind the ring (colourful
  fans, signs, phones), no foreground props, ropes red, referee visible.
  Luminance: full-frame blown pixels (>242) 0.00% in both fixed frames
  (audit before-frame live_r3_02: 0.07%); ring-band mean 144/148 vs 161
  before, p90 219/212 vs 233 before. Rope hue: fixed_match2 rope pixels
  (185,22,0), (183,36,33), (177,22,17) — R-G ≈ 150, strongly
  red-dominant; before-frame rope pixels (162,121,80), (164,123,81) —
  R-G ≈ 40, washed to cream (D18). (Before/after poses differ, so the
  hue numbers are indicative, not a controlled A/B.)
- Pre-existing page errors (also in the unfixed probes, not from this
  splice): "startEntrance is not defined", "Unexpected token ')'",
  "HTTP 404 17926A6CD2694320".

### Bloom-on proof — probe_bloom / probe_bloom2
`probe/probe_bloom2.py` forced FULL tier (`BANNON_PERF.setTier(0)`) +
`BVISUAL.setBloomEnabled(true)` in the lane-E engine: bloom held ON at
(0.90, 0.45, 0.85) for the full 180 s post-force wait (verified before
and after the wait — the tier watchdog did not re-disable it at
SwiftShader frame rates), and `probe/fixed_bloom2.png` was captured in
that window at the closest angle yet (sep 0.97, fighters nearly touching,
frameFraction 0.365). The frame shows NO blow-out: full-frame blown
pixels (>242) 0.00%, mean 99, p90 199 (audit before-frame live_r3_02:
0.07% blown, p90 213). Rope hue in the frame: (149,47,8), (164,58,20),
(135,17,17), (125,15,9) — R-G ≈ 100–120, strongly red-dominant (before:
R-G ≈ 40, washed to cream). Caveat, stated plainly: the tier watchdog
had re-disabled bloom by the FINAL verify after the screenshot (expected
on a slow device), so the frame is proven captured inside the forced-on
window, not proven to be a composer-rendered frame pixel-for-pixel. The
params proof (0.9/0.45/0.85 live and holding) + this frame + the rope hue
is the complete bloom evidence the headless run can give; a real-GPU
capture is the parent's to take on the live build once merged.

## Files (this staging dir)
- `_frag_E1_CAMERA_BLOOM_ENTRANCE.js` — the lane-E fragment (BANNON_CAM_E)
- `splice_lane_E.py` — splice (audit -> lane E) -> BANNON_v150.laneE.html
- `BANNON_v150.laneE.html` — proof engine (audit + lane E spliced)
- `tests/test_lane_E_pure.cjs` — pure-logic tests (19/19)
- `probe/probe_engine.py`, `probe/probe_match.py` — probe 1/2 (baseline)
- `probe/probe_live_d12.py`, `probe/probe_live_ray.py`,
  `probe/probe_live_ray2.py` — probes 3/4/5 (D12 + crowd + props)
- `probe/probe_fixed.py` — fixed-engine proof probe
- `probe/probe_bloom.py`, `probe/probe_bloom2.py` — bloom-on proof probes
- `probe/probe.json`, `probe/probe2_menu.json`, `probe/probe2_match.json`,
  `probe/probe3_live.json`, `probe/probe4_ray.json`,
  `probe/probe5_ray2.json`, `probe/probe_fixed_verify1.json`,
  `probe/probe_fixed_verify2.json` — probe outputs
- `probe/fixed_match.png`, `probe/fixed_match2.png`,
  `probe/fixed_bloom2.png` — proof frames
- `probe/vendor/` — three.min.js, GLTFLoader.js, SkeletonUtils.js
  (jsdelivr, for the headless harness only)
- `RECORD.md` — this file
- `MANIFEST.txt` — NUL-delimited paths manifest
