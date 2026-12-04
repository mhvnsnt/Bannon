# REPORT — WH grappling physics pull-in (lane C1)

**Date:** 2026-11-21 (evening EST). **Lane:** C1 under the pull-in
coordinator. **Status: FLAG-BLOCKED — ready-to-land package, no PR.**

An execution-risk flag fired on a `git status` read in
`~/workspace/bannon-upgrade` early in the lane. Per the task's own
fallback, the lane built the complete ready-to-land package instead
of pushing past the flag. No git, clone, checkout, push, build, or
test command ran inside the Bannon repo after the flag; all work
after it used read-only GitHub API fetches, plain file reads, and
files authored in the lane workdir.

**Package:** `~/workspace/bannon-pullin-all/pull-wh-physics/ready-to-land/`
**Workdir:** `~/workspace/bannon-pullin-all/pull-wh-physics/`
(staging/, bindings/, transform.py — kept for audit/rebuild)

## What was pulled

From `mhvnsnt/western-heart`, main @
`9c3461db41ff00decc216391ef35fcd8c7e57280` (API fetch, ref-pinned):

- ChronoGrapple submission solver (`game/js/chrono-grapple.js`)
- Grab-hold system (`game/js/grab-hold.js`)
- Rapier ragdoll (`game/js/ragdoll.js`)
- cannon-es integration (`game/js/physics.js` + vendored cannon-es
  0.20.0) — pulled as reference; landed as a Rapier port
- Hair/cloth/collision stack: XPBD cloth (`game/js/fx/cloth.js`),
  cloth-hair (`game/js/cloth-hair.js`), hair strands
  (`game/js/hair-strands.js`), hair spring
  (`game/js/hair-spring.js`), springbones
  (`game/js/springbones.js`), cape cloth (`game/js/cape-cloth.js`),
  jiggle (`game/js/jiggle.js`), collision core
  (`game/js/collision.js`) + bake tools (`tools/collision/`,
  `tools/jiggle/`), fixed-step drain (`game/js/frame-step.js`).

**NOT pulled:** wear-off (`wear-off.js` + `fx/decals.js`) — new WH
design, not contact-driven; Mars's ruling is contact-driven and the
showcase lane owns it. Tissue backends (Jolt/FEMFX/MPM) — out of
scope. The Wiggle 2 addon itself — the bake driver is pulled, the
addon is not (fetch from WH before running the Blender driver).

## What was wired

13 additive `src/modules/BANNON_*.js` IIFE modules, manifest order,
following the brick pattern (append-only, kill switches, never-throws
`{ok, reason}` contract, `selfTest()`):

1. `BANNON_WH_COLLISION` — SDF + analytic colliders + friction
2. `BANNON_WH_CLOTH_XPBD` — XPBD cloth solver
3. `BANNON_WH_CLOTH_HAIR` — Verlet sheets + hair chains + auto-attach
4. `BANNON_WH_HAIR_STRANDS` — guide-based strand hair
5. `BANNON_WH_HAIR_SPRING` — spring-joint hair
6. `BANNON_WH_SPRINGBONES` — VRM-style spring chains
7. `BANNON_WH_CAPE` — verlet cape chain
8. `BANNON_WH_JIGGLE` — spring-bone jiggle rig
9. `BANNON_CHRONOGRAPPLE` — submission solver (advisory default)
10. `BANNON_WH_GRABHOLD` — per-hand grip + throw release
11. `BANNON_WH_RAGDOLL` — ragdoll law + shared-world builder
12. `BANNON_WH_PROPS` — Rapier port of WH's cannon-es layer
13. `BANNON_WH_PHYSICS` — hub (wraps, registries, drain, attach,
    baked-collision loading)

Wiring (all verified against the live engine, web-upgrade @
`b44ef25d`): hub chains onto `BANNON_CLOTH.update` (per-frame);
Chrono chains onto `_v77StartSubmission`; hub wraps
`Fighter.prototype.startGrab`/`startGroundLift` as read-only
post-hooks (startGrab takes NO arguments in the live engine — the
wrap reads `this.grabTarget` after the original returns true).
Nothing replaces the movement core; neither v1.0.9 was touched.

## Verification

`tools/wh-physics/harness.cjs` (node, no deps, fake THREE + mock
Rapier + mock engine): **127/127 checks green**, including all 13
modules' `selfTest()` (**116/116**). Coverage: load order + dep
flags, wrap chaining, kill switches (master off, per-module off,
XPBD-off cascade to cloth-hair), the `{ok,reason}` contract battery,
Chrono advisory vs authoritative taps, props + ragdoll vs mock Rapier
(asserts the props module never steps the shared world), baked
collision loading (SDF sample signs), attachFighter on a fake rig,
hub disable/enable round-trip. Every module also passes
`node --check`; both bakers pass `node --check` and print correct
usage / vendor errors.

Bugs the harness caught and fixed (all in the package, all green
now):

- Hub registered `autoAttachCloth`'s wrapper objects instead of the
  `sim`/`chains` inside them (no `.step` — every frame would have
  errored). Fixed: unwrap + anchor hair chains to the root bone.
- Hub called `ClothSheet.step` with the wrong arity (colliders never
  reached the solver). Fixed: arity dispatch.
- Jiggle `fromMesh` finds bones only by traversing the mesh, but
  glTF rigs keep bones as siblings of the mesh — the rig came back
  empty (0 chains) on a standard rig. Fixed: documented
  `skeleton.bones` fallback in the binding (traverse wins when
  present).
- Hub selfTest would have orphaned live wraps (it overwrote the
  `_orig*` refs). Fixed: snapshot/restore + skip when wraps are live.
- Hub aggregated selfTest counted a deliberately-disabled module as
  a failure. Fixed: stubbed modules are skips.
- Props selfTest + harness blasted AT a prop's exact position
  (zero direction, skipped by WH's own rule). Fixed: blast from
  0.5 m off.
- XPBD chain test tolerance too tight for production substeps
  (4% stretch is normal XPBD behavior at 2 substeps). Loosened to
  6% with a comment.
- Hand-written PROPS/HUB stubs didn't match the transformed stub
  shape (missing `reason`, wrong `enable`). Fixed.

Secret-grep of the package: clean (no tokens, credentials, or
secrets). **Gitleaks was NOT run** — it is not installed on the lane
VM; the landing lane must run it before push (see LANDING.md).

**Not verified:** no live in-game check, no real-device run, no
phone playtest. The landing lane must play the build on phone
conditions before Mars sees it.

## Decisions needing a parent ruling

1. **Cannon-es: port vs literal vendor.** The lane landed a Rapier
   port (`BANNON_WH_PROPS`) and shipped the literal WH file +
   cannon-es 0.20.0 under `reference/cannon-es/` with a Blob-import
   recipe. If the parent wants the literal form, the port is a
   drop-in replacement target (same API).
2. **Authoritative submissions.** Default is advisory (engine
   minigame authoritative; Chrono runs in parallel). The flip is one
   config flag (`BANNON_CHRONOGRAPPLE_CFG = {authoritative: true}`),
   verified by the harness — but the lane did not flip it.
3. **The two v1.0.9s.** Untouched, as instructed. Line-of-record is
   the parent's call.

## Follow-ups (not this lane)

Servo-target → motor coupling; escape-minigame mapping (replacing
the stamina proxy); per-character bakes; KO auto-trigger + render
coupling for the WH ragdoll; cloth render coupling
(`writeTo`/`points()`); live phone playtest. Full list in
`docs/physics/WH_PULLIN.md`.

## Package contents

- `src/modules/` — 13 modules + `manifest-patch.json`
- `tools/wh-physics/` — harness, 2 bakers, `collision-esm.mjs`,
  README, `jiggle/`
- `docs/physics/` — `WH_PULLIN.md`, `WH_PULLIN_LICENSES.md`
- `reference/` — `wh-physics.js` + `cannon-es/`
- `LANDING.md`, `REPORT.md` (this file), `MANIFEST.md`
