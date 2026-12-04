# tools/wh-physics — western-heart physics pull-in tools

Bake tools + the verification harness for the WH physics pull-in
(`src/modules/BANNON_WH_*.js`). Everything here is WH-verbatim except
where a `BANNON ADAPTATION` comment says otherwise.

Provenance: `mhvnsnt/western-heart`, main @
`9c3461db41ff00decc216391ef35fcd8c7e57280`.

## harness.cjs — the verification harness

```sh
node tools/wh-physics/harness.cjs
```

Node, no dependencies. Loads all 13 modules in manifest order into a
`vm` sandbox with a fake THREE (real vector/quaternion/matrix math),
a mock Rapier world, and a mock engine surface (`BANNON_CLOTH`,
`Fighter`, `_v77StartSubmission`, `BPHYS`, `__bpw`), then runs:

- every module's `selfTest()` (116 checks at landing time),
- wrap chaining (cloth / grab / submission),
- kill switches (master off, per-module off, XPBD-off cascade),
- the `{ok, reason}` contract battery,
- Chrono advisory (default) vs authoritative tap resolution,
- props + ragdoll against the mock Rapier world (asserts the props
  module never steps the shared world),
- baked-collision loading against a canned fetch stub,
- `attachFighter` on a fake rig (cloth + hair-spring + springbones +
  jiggle), then 5 hub frames,
- hub disable/enable round-trip.

Exit 0 = all green (127 checks at landing time). Any failure prints
the failing check with its detail and exits 1.

## bake-collision.mjs — per-character SDF + collider sets

```sh
node tools/wh-physics/bake-collision.mjs <body.glb> <outDir> <name> \
  [--prims a,b] [--voxel v] [--region x0,y0,z0,x1,y1,z1] [--frame Bone]
```

Bakes, per character:

1. `<name>-body.sdf.bin` + `<name>-body.sdf.json` — signed-distance
   field of the body's outer surface (Int16 grid, `quant` metres per
   unit; header carries origin/voxel/dims/quant).
2. `<name>-collision.json` — the PhAT-style capsule/sphere collider
   set for hair + cloth, plus the SDF reference
   (`format: 'wh-collision/v1'`).

The runtime loads these via `BANNON_WH_PHYSICS.loadCollisionData(key)`
from `assets/data/wh-collision/`. Until the bake lane produces data,
that call returns `{ok:false, reason:'no-baked-data'}` and the
hair/cloth systems run without SDF collision (honest degradation).

**Requires three + three-mesh-bvh.** The baker resolves them from
`WH_VENDOR_DIR`, else `tools/wh-physics/vendor/`, else the WH layout
`../../game/vendor`. Drop `three.module.js` and
`three-mesh-bvh/index.module.js` in `tools/wh-physics/vendor/` (not
in this package — fetch them from the WH repo's `game/vendor/` or
npm). The baker refuses to run without them, with a clear error.

Defaults are WH's (voxel 0.0085 m, frame bone `Spine2`, prim filter
`Torso-3,Face-2,Lips-2,Legs-2,Arms-3,EyeSocket-2`). For 2K models,
pass `--frame` with the model's spine bone and `--prims` with the
model's outer-shell primitive names. The baker hard-fails on
meshopt-compressed GLBs (decode first) and on collider fits that
exceed the 0.35 m locality bound.

## bake-strands.mjs — hair strand guides from a hair-part GLB

```sh
node tools/wh-physics/bake-strands.mjs <part.glb> <outPrefix> [body.glb] \
  [--sdf-prefix <bodySdfPrefix>] [--head-bone <name>]
```

Dependency-free (hand-rolled GLB parse). Produces
`<name>-strands.json` (guide bind data for `BANNON_WH_HAIR_STRANDS`).

- `--head-bone <name>` (Bannon addition, default `head`): the joint
  used as the scalp reference. 2K rigs name it `J_Head` — pass
  `--head-bone J_Head`. A missing joint is a clear error, not a crash.
- `--sdf-prefix <bodySdfPrefix>`: samples every guide particle's bind
  signed distance against the body SDF (from `bake-collision.mjs`)
  and ships it as `header.bindSdf` (scalp anchoring). The BodySDF
  class is imported from the WH repo layout when present, else from
  the tools-local `./collision-esm.mjs`.

## collision-esm.mjs — BodySDF for the tools

`BodySDF` extracted verbatim from WH `game/js/collision.js` (lines
88–171) so `bake-strands.mjs --sdf-prefix` works in the Bannon repo
without a western-heart checkout. Self-contained (no imports). The
runtime copy lives in `src/modules/BANNON_WH_COLLISION.js`; keep the
two in sync if WH changes the SDF format.

## jiggle/ — Wiggle 2 jiggle pipeline (Blender)

The WH jiggle bake pipeline, verbatim:

- `wiggle2_jiggle.py` — Blender driver: strips the old solver's
  jiggle keys, configures the vendored Wiggle 2 addon, bakes via
  `bpy.ops.wiggle.bake()`, verifies before saving. See
  `jiggle/README.md` for the full invocation.
- `jiggle_physics_bake.py` — the physics bake pass.
- `jiggle_chains.json`, `jiggle_placement.json` — chain definitions
  and placement data.
- `jiggle/README.md` — the WH pipeline doc (verbatim).

**Not pulled:** the Wiggle 2 addon itself
(`tools/open-source/blender-addons/wiggle-2/` in WH, shteeve3d
v2.2.4) and Blender. The driver needs Blender 4.0.2 headless +
the addon; fetch the addon from the WH repo before running it.
The runtime side (`BANNON_WH_JIGGLE`) does not need the addon —
it runs the SFV spring-bone pattern live.
