# Bannon Arena Systems — 2K26 lighting, seated crowd, ring-surface physics

Mars's order (voice note 2026-11-21 ~17:03, replying to the RAW arena shot):
the arena still needs a lot upgraded. Three jobs, one brick
(`tools/arena/BANNON_ARENA_SYSTEMS.html`, `window.BANNON_ARENA_SYSTEMS`):

1. **LIGHTING from WWE 2K26** — the real ceiling rig + aimable fixtures,
   the engine's lights retuned to the 2K look (bright ring pool, dark crowd).
2. **CROWD OFF THE RAMP, SEATED IN CHAIRS** — the real 2K26 chairs placed at
   the crowd brick's seats, the fans re-seated ON them, the ramp kept clear.
3. **RING-SURFACE PHYSICS from 2K26** — mat bounce + dent on the mat's own
   bones, apron flex on the apron's own cloth bones, rope rebound for fighters.

**Boundary:** ring-surface physics only (ropes/mat/apron). Weapons + body
physics (Euphoria/Endorphin) belong to the weapons/physics lane.

**Architecture (standing rule):** 2K26's systems are the FOUNDATION; Bannon's
extras get built ON TOP and folded in, driven by Bannon's controls. Layer,
don't replace. This brick is append-only: it wraps `buildArena` /
`updateArenaAnim` / `BANNON_CROWD_2K` and does NOT edit engine code or the
ring (#260), crowd (#266) or ropes (#225) bricks. It stacks ON them and
no-ops honestly (with a status line) when a dependency is absent.

**Depends on:** PR #260 (ring kit — the mat, apron, chairs, floor) and PR #266
(crowd brick — the seats, the fans). This PR merges AFTER both. The
ring-assembly lane owns the full part replacement + per-show/per-promotion
colours — this brick does not duplicate that.

## What was measured, what was tuned

Every number in the brick is one or the other, and the code says which.

### Measured (from the real 2K26 GLBs / the engine source)

| Number | Value | Source |
|---|---|---|
| Ceiling rig tubes | y 10.469–11.835, span ±9.75/±10.53 | `modern_ceiling_lighting.glb` (29,708 v / 15,936 t) |
| Strobe bar | y 10.197–10.431, span ±10.345 — the LOWEST rig element | same GLB (7,064 v / 3,504 t) |
| Fixture light_00 | 0.403×0.503×0.343 m, yoke pivot y=0.359, lens faces local +Z | `light_00.glb`, lens direction render-verified |
| Chair seat height | 0.39 m above the chair origin, faces +Z (BOTH chairs) | seat-pan Y histograms |
| Arena floor | −0.85 procedural / −1.097 2K surface (zone −1.067) | ring brick (PR #178) |
| Mat bones | centre + inner ring r=2.54 + edge ring r≈3.0 (17 deformation bones) | `ring_mat.glb` (19 joints) |
| Apron bones | 13×5 flat cloth grid, 0.481 × 0.244 m spacing, z=+0.010 | `apron01.glb` (66 joints) |
| Rope heights / span | 0.46 / 0.91 / 1.37 m, span half 2.496 m | ring brick (PR #178) |
| Hip above seat | 0.145 m (hip joint to buttocks) | crowd brick (measured) |
| Procedural fan hip | 0.42 m above the seat | crowd brick `build()` |

### Tuned (no 2K26 source in hand — chosen to look/feel like 2K)

Overhead spot angle (π/5.5 → π/7), crowd-fill level (0.25 → 0.12), ambient
cap (0.35 in 2K mode), mat dent depth (0.08 m) + spring (k=90, c=12, kick
factor 23 calibrated), mat bounce gain (0.35, cap 2.5 m/s), apron flex
(0.12 m, k=60, c=10, kick factor 19 calibrated, top row ×0.15), rope
rebound gain (0.5, cap 3 m/s, deflection gate 0.05 m), chair radius (20 m).

### NOT measured anywhere in hand

2K26's light colours/intensities: the GLBs carry no photometrics,
`.arenaprofile` is opaque u64 hashes, the decrypted SDB/jtables hold no
lighting data. The UE arena JSONs are hand-authored templates (A1 lane,
from the buc.json template), not measurements — used as a design reference
only. The measured 2K26 geometry (rig at 10–12 m) wins over the authored
template (14 m / 29 m) for the retune.

## 1. Lighting

**The problem.** The ring brick removes the procedural truss + light cans in
2K mode and leaves the engine's SpotLights invisible — the light comes from
nowhere. The engine's 15 lights (10 in `buildArena`, 4 moving + 1 stage in
`buildArenaStage`) are positioned by hand, not from any 2K source.

**What the brick does.**

- **Visible rig:** the real 2K26 ceiling truss tubes + strobe bar, loaded
  from `modern_ceiling_lighting.glb`, filtered at load to the 2 lighting
  meshes (19,440 tris of the rig's 74,928 — scoreboards, speakers, banners
  and ropes are dressing for the ring-assembly lane). The strobe bar gets an
  emissive lens strip (TUNED warm-white — the GLB carries no photometrics).
  The rig attaches in 2K mode only, at the kit offset (y=−1.067), so the
  strobe lands at 9.13–9.36 and the tubes at 9.40–10.77 — exactly where the
  procedural truss was (bars 9.4, cans 9.1).
- **Aimable fixtures:** 4× real `light_00` spot heads, one per moving light,
  hung inverted from the strobe bar (base clamped up into the rig, yoke
  pivot at the hang point, lens facing +Z). Each frame the wrapper
  `lookAt`s the moving light's swept target, so the head tracks the beam.
  v1 aims the WHOLE fixture (the base swings slightly off the rig at full
  tilt); aiming the head bone only (bone01 pan / bone02 tilt) is the v2
  follow-up.
- **Retune (zero new real lights):** overhead spot y 14 → 10.5 (at the rig),
  angle π/5.5 → π/7 (tighter ring pool); moving spots y 9.0 → 9.13 (at the
  strobe bar); crowd fill 0.25 → 0.12 (darker crowd, 2K mode only); ambient
  capped at 0.35 in 2K mode (the mood block sets 0.32–0.85; the cap only
  bites on bright moods). The key light stays at (2,10,4) — already at rig
  height. The retune updates `__perfBaseInt` so the governor restores the
  TUNED value, and stores the originals for restore on disable.
- **Light budget:** the perf governor sorts lights by intensity and keeps the
  brightest (MEDIUM 5, LOW 3, POTATO 2). Zero new real lights means the
  budget is untouched — the 2K look comes from geometry (emissive — free)
  + retune.

**Textures:** the rig + fixture GLBs ship UNTEXTURED (the conversions have no
textures in hand). The brick assigns dark-metal + emissive-lens materials
(a fair stand-in — truss is black steel, fixtures black housings). Real
textures are a labelled follow-up, not a silent substitution. Renders use
the same honest stand-in and are labelled as such.

## 2. Seating

**The problem.** The crowd brick seats fans on the bare tier and floats the
whole crowd 0.85 m (procedural) / 1.10 m (2K) above the arena floor — its
seats assume a y=0 floor. PR #260 shipped 2 crowd chairs but placed neither
("chairs ship but are NOT placed by this brick — crowd layout owns them").

**What the brick does.**

- **Chairs placed:** one instanced chair per near fan seat (r ≤ 20 m — far
  chairs don't read on screen). Floor seats get the freestanding
  `arena_chair`, bowl seats the riser-mounted `stadium_chair`, both at the
  middle LOD (148 t / 47 t). Chair origin = (seat.x, seat.y + F, seat.z),
  yaw = the fan's yaw (faces the ring). Chairs inherit the crowd's ramp
  corridor automatically — they sit exactly where the fans sit, and the
  crowd brick keeps the corridor clear. Sector-split InstancedMeshes (the
  crowd brick's culling pattern): ~940 chairs at medium quality, ~80k tris
  before culling, ~half drawn from any one camera.
- **Fans re-seated:** the crowd group shifts by `dy = F + CHAIR_SEAT −
  HIP_OFFSET`, where F is the floor surface (−0.85 proc / −1.097 2K) and
  HIP_OFFSET is 0 (real fans — buttocks at seat.y) or 0.42 (procedural fans
  — hip already at chair height). Results: 2K real −0.707, 2K procedural
  −1.127, proc real −0.46, proc procedural −0.88. Buttocks land ON the chair
  seats in every case (harness §2 proves it for all six combinations).
  The shift applies ONLY when the crowd sits on the VIRTUAL bowl
  (`bowlSource === 'default'`); when a real arena bowl GLB is attached
  ('arena2k'/'manual'), the bowl's own transform defines the floor (F = 0).
- **Re-seat triggers:** the `buildArena` wrap (mode changes), wraps on
  `BANNON_CROWD_2K.rebuild()` / `onArenaBuilt()` (manual rebuilds), and a
  1 s poll backstop (setQuality/setDef). Idempotent via a fingerprint (fan
  count + mode + bowl + ring mode + first seat).

**Proof:** C_00 (a 1.20 m child, the only real body in hand) seated in the
real arena chair, front + side renders. The child sits ON the seat, back
against the backrest, knees at 90°, feet dangling 0.119 m above the floor —
anatomically correct for a 1.20 m child in a 0.39 m chair (an adult's lower
leg reaches the floor). The flat head is the known missing face texture
(crowd-face lane), not a seating defect.

## 3. Ring-surface physics

**The problem.** The mat, apron and ropes are static in Bannon: a slam lands
on a rigid canvas, a body-check against the apron meets a wall, a verlet
fighter runs through the ropes (the ropes brick's Rapier chains only catch
KD ragdolls).

**How 2K26 does it (measured):** bone-driven canvas deformation. The mat has
17 deformation bones (centre + inner ring + edge ring); the apron has a
65-bone cloth grid. This brick drives those bones with spring-dampers.

**What the brick does.**

- **Mat dent + bounce:** a landing detector (pelvis crosses y=0.35 while
  falling faster than 2 m/s — a crossing detector, fires once per landing)
  dents the mat via a Gaussian falloff (σ=0.9 m, max 0.08 m) and bounces the
  fighter (upward 0.35 × impact speed, cap 2.5 m/s, applied to the verlet
  joints + KD bodies). The dent spring (k=90, c=12, ζ=0.63) settles in
  ~0.5 s with a slight overshoot. The kick factor (23) is calibrated —
  the naive ω estimate ignores damping, which eats ~60% of the peak.
- **Apron flex:** a fighter near a fabric panel, moving toward it, pushes
  the nearby cloth bones inward (Gaussian σ=0.7 m, max 0.12 m), weighted by
  row — the top row (sewn to the mat edge) barely moves, the bottom swings.
  Spring (k=60, c=10) settles in ~0.6 s. The LED apron is RIGID (2 joints)
  — no flex, correctly (LED panels are rigid screens).
- **Rope rebound (gap-filling only):** a VERLET fighter moving outward into
  the rope zone gets an inward impulse (0.5 × outward speed, cap 3 m/s) —
  but ONLY when the live chain near them is undeflected (< 0.05 m bow),
  i.e. the ropes brick isn't already answering. KD ragdolls collide with the
  ropes brick's Rapier chains directly; this layer never double-applies.

**Honest limitation:** the mat/apron colliders are the static trimesh baked
once at bind pose — the bone deformations are visual-only for collision.
The dent max (0.08 m) is chosen so the float reads as mat compression
against the engine's own downed-body settle height (RK_SETTLE 0.08).

## Kill switches and status

- `BANNON_ARENA_SYSTEMS.setEnabled(false)` — removes the rig/fixtures/
  chairs, restores the stock lights + crowd placement, zeroes the physics.
  Persists in `localStorage` (`bannon_arena_sys = '0'`).
- `setLighting(false)` / `setSeating(false)` / `setPhysics(false)` — per-
  subsystem toggles (not persisted).
- `BANNON_ARENA_SYSTEMS.status()` — version, toggles, ring mode, rig/fixture
  state, chair count + tris, crowd mode/bowl/dy, mat/apron bone counts,
  live max dent/flex, per-GLB load state.
- Picker: an ARENA SYSTEMS button in the play menu + pause menu (2K26/OFF),
  next to the ring/crowd pickers. No HUD text.

## Verification

- **Harness** `tools/harness/arena_systems_truth.cjs`: 104/104 PASS — seat
  math (all 6 mode combinations + buttocks-on-seat), chair placement + yaw,
  ramp corridor (1,324 floor seats, 0 in the corridor, rule bites),
  sector split, mat dent falloff + bone grid, spring settle/peak/stability
  (60 s, huge kick), apron grid + row stiffness, fixture mount (Rz(π)
  geometry), light retune values, rig filter (2 of 13 meshes), rope zone +
  deflection gate, landing detector, chair tri budget.
- **Renders** (Blender 4.0.2, Cycles): C_00 seated in the arena chair
  (front + side), light_00 fixture (front + side — lens faces +Z),
  ceiling rig (3/4 view), mat dent (oblique view, 0.08 m at the impact).
  All in the PR under `docs/arena/renders/` — see the PR body for the list.
- **In-game verification is OWED** (v3 deploy): the brick is harness- +
  render-verified, not play-verified. The lit-arena shot, the seated crowd
  with a clear ramp in a real match, and the ropes/mat/apron behaving under
  a real fight are all still to be shown in-game.

## Follow-ups (labelled, not hidden)

1. Fixture v2: aim the head bone only (bone01 pan / bone02 tilt) instead of
   the whole fixture.
2. Real textures for the rig + fixture GLBs (untextured conversions in hand).
3. In-game verification (v3 deploy) — see above.
4. Chair radius / LOD is the first perf knob if the v3 playtest shows the
   ~80k chair tris hurting (drop to CHAIR_R=16 or the low LODs).
5. The mat/apron colliders stay at bind pose — a collider rebuild on dent
   is a future physics-lane job, not this brick's.
