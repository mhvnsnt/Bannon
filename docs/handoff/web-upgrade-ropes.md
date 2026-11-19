# Web-upgrade workstream 2 — ROPES + RING

**Branch:** `muse/web-upgrade-ropes` (off `muse/web-upgrade` @ 4404c360)
**Date:** 2026-11-19
**Status:** done, pushed, verified headless (see Verification). Live in-browser check still
needed — no Chrome/Playwright on this VM, so the game itself was never opened here.

## What shipped

### 1. Ropes are real Rapier physics objects (`BANNON_ROPES_RAPIER`)
New brick at the end of `BANNON_v150.html` + `BANNON_v150.src.html` (byte-identical in
both). Each of the 12 ropes (4 sides x 3 heights) is a chain of Rapier bodies in the live
world: 7 dynamic ball nodes + 2 fixed turnbuckle anchors, one body per verlet chain node,
at the chain's own rest positions. They are joined by a mass-spring rope law, applied as
impulses just before every world step (`BPHYS.step` wrapper):
- **Tension springs** pull each node back toward its rest position — the turnbuckle
  tension. Anisotropic like a real rope: stiff vertically (sag ~2.5 cm at game gravity
  30), soft horizontally (lean bows ~0.15 m, full-power whip ~0.3 m, snaps back in ~1 s).
- **Link springs** keep neighbouring nodes at rest spacing.
- Nodes are deliberately **heavier than a fighter segment** (density 125, ~0.09 kg vs
  ~0.04 kg): the rope + turnbuckles are anchored to the ring, so a body must bounce off
  them. Light nodes let a 3.8 m/s body fly straight through — measured in the harness,
  not guessed. First tuning (density 0.6, isotropic tension 1200) failed 3 of 10 harness
  checks; the shipped tuning passes all 10.

Who moves the ropes:
- **Ragdoll bodies** (knockdown / active-ragdoll) collide with the rope nodes directly
  in Rapier — a thrown body bows the rope and the rope's tension throws it back.
- **The animated (kinematic) fighter** can't collide, so `ropeHit()` — which
  `coupleRopes` already calls on every rope contact — also shoves the nearest rope
  nodes outward (`pokeRopes`), scaled by the same power the visual whip uses.

The visuals follow the physics: `BANNON_ROPES.update` is wrapped so that when the
chains are live, the verlet chain nodes are slaved to the Rapier translations and the
shared InstancedMesh is drawn from them. When Rapier is offline (file://, no network,
REAL_PHYS off) the original verlet sim runs untouched. Kill switch:
`BANNON_ROPES_RAPIER.enabled = false` (or the RAPIER ROPES button in the physics panel).

Rope-collision ownership — read before touching `buildRingModel`:
- The trimesh pass now **skips InstancedMesh** (its geometry has no per-instance world
  transform, so the old code baked a phantom unit-geometry copy at the ring centre —
  the rope segments made a 1 m invisible pole, the pads a floating box, the crowd a
  phantom lump) and **meshes named `rope_*`** (GLB ropes are named `rope_*`; the brick
  names the procedural rope meshes `rope_proc_*` before any trimesh pass). Rope
  collision is the chains. This is the only edit to existing engine code: 2 added lines
  in `buildRingModel`, identical in both files. No refactor, no restructure.
- When the procedural colliders are the ring (no model), the 4 invisible cuboid rope
  walls are removed while the chains are live — otherwise bodies bounce off the walls
  and never touch the ropes. If the chains fail to build, the walls stay.

Design note (why springs, not Rapier joints): a chain of rigid joints exactly as long as
the span it covers **cannot bow at all** (the middle can't move out — the chain has no
slack), and a slack jointed chain sags ~30 cm under game gravity. The spring law is the
same model the verlet ropes already used — now the nodes are real bodies, so fighter
bodies collide with them through the engine instead of through a script.

### 2. Real ring GLB is the default (`BANNON_RING_GLB`)
`assets/ring/bannon_ring.glb` (818 KB, 60 meshes, 11,610 tris), built by
`tools/blender/build_bannon_ring.py` (Blender 4.0.2, committed — re-run it to rebuild)
from the catalog dimensions: 7.0 x 5.0 m deck, mat top y=0, posts at +/-3.35/+/-2.35
(2.2 m chrome), 3 ropes at 0.65/1.11/1.57, 12 turnbuckle pads, apron + skirt, accent
mat border + centre logo ring, steel steps at ringside. Built at web scale, so it drops
in with no rescale (the loader sanity-checks the 7.0 m deck span and only then places it
at the origin; a foreign-scale GLB falls back to the `loadRing3D` span fit + mat detect).
Loads from `assets/` over http(s); falls back to the old embedded `RING_GLB_B64` path,
then to the procedural ring — a failed load never leaves the game ringless.
- **Default = real ring GLB. Procedural ring = selectable option labelled "Classic
  procedural ring"** (physics-panel toggle, arena-creator Ring model row, or
  `BANNON_RING_GLB.setSource('procedural')`). Choice persists in localStorage.
- The GLB's own rope meshes are fallback visuals only: hidden while the engine rope
  system draws the ropes (verlet or Rapier), shown when `ROPE_PHYS=false`. The rope
  visuals live in the shared InstancedMesh, which the brick lifts out of the procedural
  ring group so the physics ropes keep rendering over the GLB ring.
- The octagon switch is untouched (no octagon GLB yet — it falls back to the procedural
  ring exactly as before). The void theme has no ring, as before.

**Ring survey (why Blender, not a pull-in):**
- `western-heart` `teardown/wwf-no-mercy/arenas/` (36 files, fresh sparse clone):
  whole-arena assemblies, **no rope geometry in the ROM at all** (AKI generates ropes
  procedurally), and the small parts (posts, turnbuckles, apron skirts) are local
  templates near the origin with **no placement data in the ROM** — a clean ring would
  have to be hand-placed from unplaced parts, i.e. rebuilt anyway.
- `wwe-wrestler-models` (5,553 files): wrestler `.obj`/`.vc` only — no ring, no arena,
  no GLB at all.
- Verdict: nothing usable as a drop-in ring; built Bannon's own in Blender.

### 3. Arena creator — ring builder on the K2 kit
`src/components/ArenaCustomizer.tsx` (Ring & Mat tab, existing K2 components):
- **Ring Model** row: "Bannon ring (GLB)" (default) / "Classic procedural ring".
- **Real rope physics** toggle (Rapier chains on/off).
- **Ring Parts (drop-in slots)** list: posts / ropes / turnbuckle pads / mat / apron /
  steel steps, each showing its current source ("Bannon GLB"). The slots are the 2K
  drop-in points — same shape as `UBannonArenaDefinition`'s `ring` section.
- New optional `ArenaSettings` fields `ringModel` + `ropePhysics` (defaults in
  `DEFAULT_SETTINGS`); saved with the arena to localStorage `customArena`, which the
  game brick reads on boot (plus the creator's existing `ropeColor`, which now tints
  the engine rope material). An explicit in-game choice wins over the creator save.
- **2K drop-in: pending the full-pull lane.** No 2K pieces were sourced here (that
  lane owns it, per the brief). When the 2K ring pieces land, they drop into the Ring
  Parts slots; the reskin pipeline (`src/data/arena_reskin.ts`) already handles the
  WWE-arena-to-Bannon-arena conversion. No WWE arena mappings were invented
  (`docs/ARENA_MAP_WWE.md` is unconfirmed; the catalog's 26 arenas are Bannon's own).

### 4. Docs / references read, not ported
- `BANNON_LIFTPHYS` (#99, commit cd0a3bc) + `docs/STRUGGLE_LIFT_RESEARCH.md` — the
  brick pattern this work follows (model + IIFE + `window.*` API + MANIFESTO register).
- Unreal `ApplyToArenaActor` (`BannonArenaBuilder.cpp:459`) — reference only: it pushes
  `InsideRopesCm * 0.5` into the arena actor's `RingHalfExtent` so the Unreal rope
  boundary and the builder read the same numbers. The web brick does the equivalent by
  reading the live `__ringRopes` chains (single source: the web ring dims).
  `native/include/bannon_arena.h` — the rebound law (bodies below ropeY rebound at the
  boundary, above it they can go over); the Rapier chains span only to the top rope, so
  bodies above it can still go over. No C++ written, `unreal/` untouched.
- Ring dims from `docs/arenas/ARENA_CATALOG.md` + the 26 `UBannonArenaDefinition`
  JSONs. Note: the Unreal JSONs describe a square 20 ft ring; the web game plays on the
  rectangular 7.0 x 5.0 m ring, so the GLB follows the web numbers (gameplay bounds,
  rope lines and colliders all line up).

## Verification (all headless — no browser on this VM)
- **Rope physics:** `tools/harness/rope_rapier_truth.cjs` — runs the brick's SHIPPED
  spring/poke code (extracted verbatim from `BANNON_v150.html`) against a real Rapier
  0.14.0 world in Node. **10/10 PASS:** 12 ropes / 108 bodies build; settle sag
  0.020 m; thrown body bows the ropes 0.214 m and rebounds; no node exceeds
  MAX_BODY_VEL (peak 1.90 m/s); ropes spring back to 0.002 m; lean pokes bow 0.279 m
  and spring back to 0.015 m. Needs `@dimforge/rapier3d-compat@0.14.0` installed
  (same version the game loads from esm.sh).
- **Ring GLB:** Blender re-import (60 meshes, bbox x +/-3.56, y -0.97..2.31,
  z +/-2.57; mat flat at y=0.01; posts vertical 0..2.2; ropes at 0.65/1.11/1.57) +
  Three.js r160 `GLTFLoader.parse` in Node (parses OK; deck span 7.0 m, top y=0, so
  the loader's at-scale check passes and it places at the origin; top step reaches
  mat level).
- **Syntax:** the brick alone (`node --check`) + **every** inline script block of both
  HTML files (218 in `BANNON_v150.html`, 210 in `.src.html`) — 0 failures.
  `ArenaCustomizer.tsx` parses via esbuild transform. Full `tsc` not run (no
  `node_modules` in this sparse tree).
- **Brick identity:** the injected brick is byte-for-byte identical in both HTML files
  (verified by containment check).
- **NOT verified (needs a browser):** the game actually loading the GLB in-page, the
  ropes reacting in a live match, the panel buttons, the creator-to-game localStorage
  flow. The live check is the parent/coordinator's job (or Mars on his phone).
  Headless-Chrome harness pattern exists (`tools/harness/*_truth.cjs`) for whoever has
  a browser — `rope_rapier_truth.cjs` covers the physics; a live-page check should
  assert `BANNON_RING_GLB.info().status === 'glb'` and
  `BANNON_ROPES_RAPIER.status().built === true` after the bell.

## Files changed (this branch only, no merges)
- `BANNON_v150.html` — 2-line `buildRingModel` guard + the brick (+513 lines, 0 deletions)
- `BANNON_v150.src.html` — same, byte-identical (+513 lines, 0 deletions)
- `src/components/ArenaCustomizer.tsx` — ringModel/ropePhysics + Ring Model row + rope toggle + Ring Parts slots (+64 lines)
- `assets/ring/bannon_ring.glb` — new (818 KB)
- `tools/blender/build_bannon_ring.py` — new (the ring builder; re-run to rebuild)
- `tools/harness/rope_rapier_truth.cjs` — new (physics-only verification)
- `docs/handoff/web-upgrade-ropes.md` — new (this file)

## Known gaps / follow-ups
- The GLB mat is solid dark canvas + accent border/ring — no baked BANNON logo texture
  (the procedural ring's canvas texture has one). A baked mat texture is a follow-up.
- The octagon has no GLB; `switchArena('octagon')` still falls back to the procedural
  ring. An octagon GLB is a separate build.
- The Unreal JSONs' square 20 ft ring vs the web's rectangular 7.0 x 5.0 m ring is a
  standing mismatch (pre-existing, not introduced here). If the web ring ever goes
  square, rebuild the GLB from the JSON numbers and the rope chains follow the
  `__ringRopes` geometry automatically.
- `ROPE_PHYS=false` (rigid ropes) is a console-level toggle; the panel offers Rapier
  on/off, not the rigid fallback. The GLB ropes cover the rigid case visually.
- Presentation standard: no new on-screen text was added during play. The two new
  buttons + status line live inside the existing `#bphysPanel` debug drawer, the same
  surface as the other ring/physics toggles.
