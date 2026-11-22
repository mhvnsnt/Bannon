# Third-Party Libraries — Bannon Native Core

## Jolt Physics (5.7.0)

- **What:** the physics engine behind Bannon's native ragdolls — jointed
  bodies with real joint limits, momentum/weight/collision, lift/struggle/
  exertion on top. Used by Godot 4 (default 3D physics).
- **Source:** https://github.com/jrouwe/JoltPhysics — tag `v5.7.0`
  (commit `cf16769bb0ede9c45d57d06068ff0689e9702f5c`).
- **License:** MIT. Full text in `JoltPhysics/LICENSE`.
- **How it's included:** git submodule at `native/third_party/JoltPhysics`
  (already in the repo — this lane bumped the pin from a July 2026 commit to
  the v5.7.0 release, the version the verification tests were run against).
  After cloning Bannon, run:
  `git submodule update --init --recursive native/third_party/JoltPhysics`
- **Glue:** `native/include/bannon_jolt.h` (v2) — the Bannon side: per-part
  mass table, capsule shapes from bone lengths, hinge/swing-twist limits,
  PD torque drive toward the animation pose, grab welds, impact listener.
- **Build:** enable with `-DBANNON_USE_JOLT=ON` (see `native/CMakeLists.txt`).
  The CMakeLists expects the submodule at `third_party/JoltPhysics/Build`.
  Without it, everything else in `native/` builds fine — Jolt is optional.

### Why Jolt

Surveyed against PhysX 5.x (BSD-3), Bullet 3.x (zlib), MuJoCo 3.x
(Apache-2.0), Rapier (MIT/Apache-2.0), ODE 0.16.x (BSD/LGPL dual), Chaos
(UE built-in). Jolt won: MIT license, modern solver (speculative contacts,
no jitter on stacked bodies), first-class ragdoll support, deterministic
fixed-step, C++ (matches the native core). Full decision matrix in
`docs/INDUSTRY_PULL_SURVEY.md`.

### Verification

`native/tests/test_jolt.cpp` — runs against the real library: ragdoll drop +
settle, hit + blend recovery, hinge-limit enforcement, weld lift + break.
Run it with `--csv` to dump the drop trace for plotting.
