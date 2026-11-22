# Western Heart physics pull-in — Bannon

**Lane:** C1 (pull-in coordinator, Phase 2). **Status:** ready-to-land
package — no PR yet (the lane hit an execution-risk flag on a git read
and built the complete package instead of pushing past it; see
`LANDING.md`).

**Source:** `mhvnsnt/western-heart`, main @
`9c3461db41ff00decc216391ef35fcd8c7e57280` (fetched via the GitHub
contents API, ref-pinned; the WH repo is 24.8 GB and was never cloned).

**What this is:** WH's grappling physics + hair/cloth/collision stack,
pulled into Bannon as 13 additive `src/modules/BANNON_*.js` IIFE
modules with kill switches, layered on top of `BANNON_MOVEMENT.js` /
`BANNON_ACTIVERAGDOLL.js` / `BPHYS`. Nothing here replaces the
movement core, touches the two competing v1.0.9s (line-of-record is
the parent's call), or edits engine code.

**Verification:** `tools/wh-physics/harness.cjs` — 127/127 checks
green, including all 13 modules' `selfTest()` (116/116). No live
in-game check yet — that is the landing lane's job (see `LANDING.md`).

## Module map

Load/splice order is the dependency order (collision first, hub last).
`WH verbatim` means the WH logic is untouched apart from the
mechanical ESM→IIFE transform (import/export lines removed by
`transform.py`, kept in the lane workdir).

| # | Module | WH source | Form |
|---|---|---|---|
| 1 | `BANNON_WH_COLLISION` | `game/js/collision.js` | WH verbatim + binding |
| 2 | `BANNON_WH_CLOTH_XPBD` | `game/js/fx/cloth.js` | WH verbatim + binding |
| 3 | `BANNON_WH_CLOTH_HAIR` | `game/js/cloth-hair.js` | WH verbatim + binding |
| 4 | `BANNON_WH_HAIR_STRANDS` | `game/js/hair-strands.js` | WH verbatim + binding |
| 5 | `BANNON_WH_HAIR_SPRING` | `game/js/hair-spring.js` | WH verbatim + binding |
| 6 | `BANNON_WH_SPRINGBONES` | `game/js/springbones.js` | WH verbatim + binding |
| 7 | `BANNON_WH_CAPE` | `game/js/cape-cloth.js` | WH verbatim + binding |
| 8 | `BANNON_WH_JIGGLE` | `game/js/jiggle.js` | WH verbatim + binding + 1 patch (below) |
| 9 | `BANNON_CHRONOGRAPPLE` | `game/js/chrono-grapple.js` | WH verbatim + binding |
| 10 | `BANNON_WH_GRABHOLD` | `game/js/grab-hold.js` | WH verbatim + binding |
| 11 | `BANNON_WH_RAGDOLL` | `game/js/ragdoll.js` | WH verbatim + binding |
| 12 | `BANNON_WH_PROPS` | `game/js/physics.js` | **Rapier port** (hand-authored) |
| 13 | `BANNON_WH_PHYSICS` | hub (+ `game/js/frame-step.js` verbatim) | hand-authored |

Per-module detail:

- **COLLISION** — baked SDF volumes (`BodySDF`), PhAT-style analytic
  colliders (`collideSphere`/`collideCapsule`), PBD friction,
  self-collision (`SelfCollider`), articulator coupling. Three-free.
  The runtime contact core everything else reads.
- **CLOTH_XPBD** — the XPBD cloth solver (`XPBDSolver`, Macklin et
  al. 2016 + Small Steps 2019): sheets, chains, mesh extraction,
  fabric presets, quality/LOD. Self-collision is soft: it binds
  `SelfCollider` from the collision module when present and reports
  `selfCollisionOk`.
- **CLOTH_HAIR** — `VerletSystem` / `ClothSheet` / `HairChain` on the
  XPBD engine + `autoAttachCloth` (finds `userData.whCloth` tags:
  `{kind:'cloth'}` → sheet, `{kind:'hair'}` → chains). **Hard dep on
  XPBD** — stubs when the XPBD module is absent. Adds a
  `userData.bannonCloth` alias tag (the binding copies it to
  `whCloth` so Bannon-tagged assets attach).
- **HAIR_STRANDS** — `StrandHairSystem`: guide-based strand hair
  from baked data (`bake-strands.mjs`). Collision functions are soft
  (flagged by `collisionOk`).
- **HAIR_SPRING** — `HairSpringSystem`: spring-joint hair on head
  bones, discovered by name (`/hair|swg_/i`, DAZ sections) or by skin
  weight. THREE is a hard dep (stubs when absent). Collision soft.
- **SPRINGBONES** — VRM-style spring chains (`WHSpringBones`) for
  breast/butt/belly/hair/cape chains, discovered by bone-name
  patterns. `bodyCollidersBannon` reuses the engine's
  `__normBoneKey` + prefix strip — never a second alias table. THREE
  is a hard dep.
- **CAPE** — root-to-hem stiffness falloff params + a
  dependency-free verlet cape chain with torso-sphere collision.
  Pure functions; the hub drives registered chains.
- **JIGGLE** — SFV spring-bone jiggle rig (`JiggleRig`), per-family
  chains, DOA-style intensity presets. THREE is a hard dep.
  **Bannon patch:** WH's `JiggleRig.fromMesh` finds bones only by
  traversing the mesh, but in a standard glTF rig the bones are
  siblings of the mesh under the character root — traverse finds
  nothing and the rig comes back empty (proven in the harness:
  `fromMesh(mesh)` = 0 chains, `fromMesh(root)` = 2). The binding
  falls back to `skeleton.bones` when the traverse finds no chains,
  using WH's own `CHAIN_DEFAULTS`/`FAMILIES` tables. Traverse
  results win when present.
- **CHRONOGRAPPLE** — the ChronoGrapple submission solver:
  deterministic (fixed substeps, no randomness, no wall clock),
  torque-node doctrines per chain (arm locks read the attack link,
  chokes read neck axial compression × 0.18 squeeze lever), 4 chains
  (armbar, kimura, triangle choke, rear-naked choke — see `CHAINS`).
  Dependency-free. See *Submission authority* below.
- **GRABHOLD** — per-hand grip model: grip drains over time, victim
  struggle drains faster, both-hands slows drain, throw release with
  limb-leverage impulse scaling (leg 1.25×, arm 0.8×). Layers on the
  engine's `stepGrapple` grip-strain model — never replaces it.
- **RAGDOLL** — the WH ragdoll law (activates ONLY on ko / launch /
  wall-splat) + the capsule-body layout. Built into Bannon's shared
  Rapier world by default; WH's own-world `createRagdoll` is
  preserved as a caller-injected fallback. See *Ragdoll* below.
- **PROPS** — Rapier port of WH's `physics.js` (`WHPhysics`).
  Same API (`addProp`, `loadArenaProps`, `blast`, `debris`,
  `koTumble`, `step`), same semantics and defaults — but the bodies
  live in Bannon's shared Rapier world, not a second engine. See
  *cannon-es decision* below.
- **PHYSICS (hub)** — wires the twelve modules into Bannon's frame:
  wraps, registries, fixed-step drain, `attachFighter`, baked
  collision loading. See *Hub* below.

## What was NOT pulled

- **Wear-off** (`wear-off.js` + `fx/decals.js`) — explicitly
  excluded per the task: WH's wear-off is new WH design, NOT
  contact-driven. Mars's ruling is contact-driven like WWE 2K; the
  showcase lane owns it.
- **Tissue backends** (Jolt / FEMFX / MPM, WH inventory §3.5–3.7) —
  out of scope for this lane.
- **cannon-es** (the engine) — not vendored; see below.
- **Wiggle 2 addon** — the jiggle bake driver is pulled
  (`tools/wh-physics/jiggle/`), but the addon itself
  (`tools/open-source/blender-addons/wiggle-2/` in WH) was not
  pulled; fetch it from WH before running the Blender driver.

## Seams (verified against the live engine, web-upgrade @ b44ef25d)

- **Per-frame hook:** the hub chains onto the engine's own
  `BANNON_CLOTH.update` (once per frame, `_live`-gated, try/catch'd).
  Original runs first, WH updates run after. One frame of pose lag
  is accepted for secondary motion. `BANNON_WH_PHYSICS.step(dt)` is
  also public for explicit callers.
- **Submission:** the Chrono module chains onto
  `window._v77StartSubmission` (the engine's needle minigame +
  torque model). The wrap is idempotent and removable; it chains
  onto whatever is current, so it composes with the engine's own
  earlier wrap (leverage + dislocation check).
- **Grabs:** the hub wraps `Fighter.prototype.startGrab` /
  `startGroundLift` as read-only post-hooks: after the original
  returns true, it seeds the GrabHold from `this.grabTarget`.
  `startGrab` takes NO arguments in the live engine — the wrap
  never assumes one (PR #273's ACTIVERAGDOLL wrap assumes a
  defender argument; that is wrong for the live engine and this
  lane does not repeat it).
- **Rapier:** the shared world is `window.__bpw` (gated by
  `window.RAPIER_READY` / `BPHYS.ready()`). Props, ragdoll, and
  grabhold throw-impulses all drive it. **No WH module steps the
  shared world** — `BPHYS.step` owns world stepping, and the
  props selfTest + harness assert `world.step` is never called.
- **Active ragdoll:** `f._ar.byName` segments are
  pelvis/torso/head/uArmL/lArmL/uArmR/lArmR/uLegL/lLegL/uLegR/lLegR.
  GrabHold's limb map: head→head, torso→torso, armL→lArmL,
  armR→lArmR, legL→lLegL, legR→lLegR. Throw-release uses
  `applyImpulse(imp, true)` — never `setLinvel` (that was the old
  launch bug).
- **Bones:** engine normalizes via `window.__normBoneKey` +
  `BONE_MAP`/`BONE_MAP_EXACT` (Mixamo/J_/Bip01). Springbones'
  `bodyCollidersBannon` uses it; no second alias table exists.
- **Names:** `window.BANNON_CLOTH` and `window.BANNON_PROPS` ALREADY
  EXIST in the engine (the engine's own Verlet cloth and prop
  framework). All WH modules use `BANNON_WH_*` / `BANNON_CHRONOGRAPPLE`
  names — no collisions were found for any of them.

## Submission authority (ChronoGrapple)

Default is **ADVISORY**: the engine's `_v77StartSubmission` minigame
stays authoritative for match outcomes. Chrono runs in parallel
(chain + strain + servo targets + `meter._chrono` telemetry on the
`#subMeter` element). A Chrono tap in advisory mode changes nothing
— verified by the harness (hp unchanged, engine meter still running,
no announcement).

Flip `BANNON_CHRONOGRAPPLE_CFG = { authoritative: true }` (before
load) to make a Chrono tap resolve like the engine: SUBMISSION match
→ victim hp = 0 + `TAP OUT`; otherwise hp − 120. The authoritative
path stops the engine meter interval so the outcome resolves once.
Verified by the harness in a dedicated sandbox.

- `cfg.snapDislocates = true` (default): a Chrono snap writes
  `victim._limbDamage` the way the engine's dislocation code does
  (neck chains set `_neckInjury` instead of `_dislocated`).
- Escape torque is a stamina proxy (`victim stamina01 × 25 N·m`)
  until the escape minigame wires in; `escape(input)` is the public
  seam for the match lane.
- Servo targets are EXPOSED (`getServoTargets()`) but not force-fed
  into any consumer — no public per-joint stiffness API exists on
  `stepAR` / ACTIVERAGDOLL. Coupling them is a follow-up for the
  ACTIVERAGDOLL lane.

## Grab-hold

- A broken grip is ADVISORY: the engine's `stepGrapple` `_gripStrain`
  still decides the real break. GrabHold emits `grip-broken` /
  `hold-broken` events and drops its own tracking so it never
  contradicts the engine.
- Struggle is a stamina proxy (`stamina01 × 0.8`) until mash input
  wires in.
- Auto throw release fires on the attacker's grappleStage 3→4 /
  `deliver` transition (disable with
  `BANNON_WH_GRABHOLD_CFG = { autoThrowRelease: false }`).
- The second hand grips the limb the grapple position names
  (ARM→armR, LEG→legR, HEAD/NECK→head, else torso).

## Ragdoll

- `triggerFor(fighter, event)` is the guarded entry point. The law
  decides the event (ko / launch / wall-splat only); the engine's
  own active ragdoll decides the body: while `f._ar` exists, the
  module declines with `{ok:false, reason:'active-ragdoll-live'}` —
  one driver at a time, no double-drive.
- **v1 does NOT auto-trigger on KO.** The match lane calls
  `triggerFor` at KO/launch/wall-splat sites after the engine's AR
  has been dropped. Auto-trigger is a follow-up, not a v1 behavior.
- Render coupling is a follow-up: `handle.positions()` +
  `handle.applyToBones(boneMap)` expose the simulated pose; wiring
  it into the engine's render path (which reads `_ar` bodies when
  present) belongs to the physics/match lane.

## The cannon-es decision

WH's `physics.js` is a cannon-es layer (own world, own ground).
Bannon already runs Rapier 0.14. Landing cannon-es would double the
physics engines in the build. The lane therefore landed
`BANNON_WH_PROPS.js` as a Rapier port of the WH API, and shipped the
literal WH file + the vendored cannon-es 0.20.0 ESM build under
`reference/cannon-es/` with a Blob-import recipe, so a future lane
can land the literal form if the parent overrules the port. The port
decision is flagged in the lane report for the parent's ruling.

## Hub

`BANNON_WH_PHYSICS` (loads last):

- **Wraps** (all guarded, idempotent, removable via `uninstall()`):
  `BANNON_CLOTH.update`, `_v77StartSubmission` (delegates to the
  Chrono module), `Fighter.prototype.startGrab` /
  `startGroundLift`. Auto-installed at load unless
  `BANNON_WH_PHYSICS_CFG = { autoInstall: false }`.
- **Fixed-step drain** for Chrono combat ticks (WH `frame-step.js`,
  verbatim): at most 4 ticks of 1/120 s per frame, excess dropped —
  no spiral of death on a slow phone frame.
- **Registries:** `register(sys, kind, opts)` auto-detects
  step-systems (cloth/strands), update-systems (hair-spring,
  springbones, jiggle), and cape chains. Cloth entries carry
  `colliders`, `rootBone` (HairChains are re-anchored from the
  anchor bone's world position every frame), and the
  `ClothSheet.step(dt, origin, colliders, cameraDist)` arity is
  dispatched on (the 4-arg form gets its colliders; the 2-arg form
  does not get a mis-shaped call).
- **attachFighter(fighter):** auto-attaches cloth (`autoAttach`,
  unwrapping the `{sim}` / `{chains}` wrappers and anchoring hair
  chains to the named root bone), hair-spring, and springbones.
  Jiggle is NOT auto-attached — it needs an explicit family +
  chainIds per character; the creator lane calls
  `BANNON_WH_JIGGLE.fromMesh` + `register` directly.
- **loadCollisionData(charKey):** fetches
  `assets/data/wh-collision/<char>-collision.json` +
  `<char>-body.sdf.json` + `<char>-body.sdf.bin` (Int16-LE grid,
  decoded via DataView) and builds a `BodySDF` + collider set.
  Returns a Promise resolving to `{ok, reason}`. Until the bake
  lane produces data, `{ok:false, reason:'no-baked-data'}`.
- **Kill switches:** master `BANNON_WH_PHYSICS_OFF` (load-time
  stub), per-subsystem `CFG.subsystems.{cloth,hair,springbones,
  jiggle,chronograpple,grabhold,ragdoll,props,collision}`, plus
  each module's own `BANNON_WH_<X>_OFF` / `enable()` / `disable()`.

## Kill switches (all modules)

- Load-time: `window.BANNON_WH_<X>_OFF = true` before load installs
  a stub namespace (`{enabled:false, reason:'off-at-load'}`) with no
  side effects. Re-enable requires a reload with the flag cleared
  (the stub's `enable()` refuses, by design).
- Runtime: `disable()` gates the binding layer (wraps, factories,
  auto-attach). Pure-math classes stay exported — they are inert
  without a caller.
- The hub's aggregated `selfTest()` treats a stubbed-off module as
  a SKIP, not a failure.

## Follow-ups (not this lane)

1. Servo-target → motor coupling (Chrono `getServoTargets()` into
   ACTIVERAGDOLL / `stepAR` per-joint stiffness).
2. Escape-minigame mapping (real mash input → Chrono escape torque,
   replacing the stamina proxy; same proxy feeds GrabHold struggle).
3. Per-character bakes (`bake-collision.mjs` + `bake-strands.mjs`
   runs for the roster; 2K models need `--frame` / `--head-bone
   J_Head` / `--prims` tuned per model).
4. KO auto-trigger for the WH ragdoll (after the engine AR drop
   point is defined) + render coupling (`positions()` →
   engine render path).
5. Cloth render coupling (`ClothSheet.writeTo` → geometry each
   frame; `HairChain.points()` → tube/line rendering).
6. Live in-game check on a real device (the harness is node-only;
   the landing lane must play the build on phone conditions before
   Mars sees it — his phone is the truth).

## Files in this package

- `src/modules/` — the 13 modules + `manifest-patch.json` (13
  manifest entries with SHA-256 + verification states).
- `tools/wh-physics/` — `harness.cjs`, `bake-collision.mjs`,
  `bake-strands.mjs`, `collision-esm.mjs`, `README.md`,
  `jiggle/` (Wiggle 2 driver + chain data, verbatim).
- `docs/physics/` — this file + `WH_PULLIN_LICENSES.md`.
- `reference/` — `wh-physics.js` (WH original) +
  `cannon-es/` (vendored cannon-es 0.20.0 + attribution + license +
  Blob-import recipe).
- `LANDING.md`, `REPORT.md`, `MANIFEST.md` — landing steps, lane
  report, file list + SHA-256.
