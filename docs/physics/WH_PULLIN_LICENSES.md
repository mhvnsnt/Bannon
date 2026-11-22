# WH pull-in — license facts

Facts only. Nothing here is a rule about what may or may not be done;
those calls belong to Mars. (Standing order: license facts stay as
facts, never as 'never/banned' rules in a repo.)

## Western Heart code (the pulled modules)

- Source: `mhvnsnt/western-heart` — Mars's own repo, same owner as
  Bannon. The pulled files are his own work, pulled from his repo
  into his game.
- The WH modules are WH-original code. Where WH's own docs name an
  inspiration, it is named below.

## ChronoGrapple

- WH's `chrono-grapple.js` is WH-original code. WH's research doc
  (`docs/research/CHRONO-PHYSICS-2026-10-23.md`) describes the
  Chrono physics engine (Project Chrono, BSD-3-Clause) as the
  *architecture inspiration* for the solver's doctrine (constraint
  formulation, torque nodes) — no Chrono code is in the module.
- WH's own license position for its code is the owner's call; the
  module ships here as pulled from his repo.

## cannon-es (reference only — NOT in the build)

- Upstream: https://github.com/pmndrs/cannon-es — version 0.20.0.
- License: MIT. License text ships at
  `reference/cannon-es/LICENSE`; WH's attribution note ships at
  `reference/cannon-es/ATTRIBUTION.md`.
- The vendored file is the package's ESM build, unmodified, zero
  dependencies. It is reference material in this package; nothing in
  the Bannon build loads it.

## three.js (runtime dependency, not vendored here)

- Bannon already loads three.js r128 (`assets/vendor/three.min.js`).
  License: MIT.
- The bake tool `bake-collision.mjs` needs a three ESM build
  (`three.module.js`) in the vendor dir; same MIT license.

## three-mesh-bvh (bake tool only, not vendored here)

- Used only by `bake-collision.mjs` (BVH builds + ray-parity signs).
  License: MIT.
- Not shipped in this package; the bake lane fetches it into
  `tools/wh-physics/vendor/` (see `tools/wh-physics/README.md`).

## Rapier (runtime dependency, not vendored here)

- Bannon already loads Rapier 0.14 via esm.sh. License: Apache-2.0.
- The WH ragdoll and the props port drive Bannon's existing Rapier
  world; no Rapier code is vendored by this pull-in.

## Wiggle 2 (Blender addon, NOT pulled)

- The jiggle bake driver (`tools/wh-physics/jiggle/`) is written
  against the Wiggle 2 addon (shteeve3d, v2.2.4), vendored in WH at
  `tools/open-source/blender-addons/wiggle-2/`. The addon itself was
  not pulled into this package; the bake lane fetches it from WH.
  Its license is whatever WH's vendored copy carries — check the
  vendored addon's own files before redistributing it.

## XPBD / PBD (algorithms, not code)

- The cloth solver implements XPBD (Macklin et al. 2016) + Small
  Steps (Macklin et al. 2019) and PBD self-collision (Müller et al.
  2007 §4.4). These are published algorithms; the implementation in
  WH's `fx/cloth.js` is WH-original code.
