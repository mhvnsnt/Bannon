# PPP + M-Hero Physics Pull-In (lane C2)

**Status:** ready-to-land package. No PR — an execution-risk flag stopped all
git/push work in this lane, so the package is complete on disk and a landing
lane (Data API only, like the wave 3i landing) takes it from here.
See `tools/ppp-physics/LANDING.md` for the exact steps.

**Built:** 2026-11-22 by the Phase 2 pull lane under the pull-in coordinator.
**Branch target:** `muse/web-upgrade` (the branch Mars plays).
**Package root:** `~/workspace/bannon-pullin-all/pull-ppp-physics/package/`
(this directory mirrors the Bannon repo layout: copy it onto the repo root).

## What was pulled

Physics systems OUT of two repos, wired as ADDITIVE Bannon modules on top of
`BANNON_MOVEMENT.js` / `BANNON_ACTIVERAGDOLL.js`. Nothing here replaces the
movement core, and nothing here lands a competing v1.0.9 — that decision
belongs to the parent, not this lane.

### From mhvnsnt/physics-playground-pwa (PPP) — `lab/core/` + `content/`

PPP development is PAUSED per Mars (2026-11-20). Systems were pulled OUT of
PPP only; nothing was pushed to PPP and PPP itself was not developed.

| Bannon module | PPP source core(s) | What it does |
|---|---|---|
| `BANNON_PPP_RIG.js` (22.9 KB) | `rig.js` + `humanoid.js` | Semantic bone analysis, two-bone IK, FABRIK, VRM humanoid resolver + expression presets. Pure math. |
| `BANNON_PPP_XPBD.js` (23.1 KB) | `xpbd.js` + `jiggle-engine.js` | XPBD soft-body solver (Distance/Volume/ShapeMatch) + Verlet bone-jiggle chains. Bone-only; never touches Rapier bodies. |
| `BANNON_PPP_LOADERS.js` (8.4 KB) | `jolt-loader.js` + `rapier-loader.js` (adapted) | Lazy Jolt + Rapier loaders. Vendor paths re-pointed to `assets/vendor/`; resolves immediately from the engine's already-loaded `window.RAPIER` / `window.JOLT`. |
| `BANNON_PPP_CONTACT.js` (69.8 KB) | `contact-rig.js` + `contact-bvh.js` | Rapier capsule contact rig (bones drive kinematic bodies) + three-mesh-bvh mesh-level truth. **Measure-only** — never writes a force into the match ragdoll. |
| `BANNON_PPP_CONTACT_JOLT.js` (57.6 KB) | `contact-rig-jolt.js` | The Jolt 1.1.1 twin of the contact rig. Reports `jolt-missing` until the Jolt vendor file lands. |
| `BANNON_PPP_BODY.js` (107.2 KB) | `body-physics.js` + `squishyfx.js` | Always-on body layer + SquishyFX-native surface jiggle. **Visual-only** mesh deformation. |
| `BANNON_PPP_FIGHT.js` (19.2 KB) | `moveset.js` + `fight-ai.js` | Moveset frame timelines + deterministic 1-D fight sim + utility AI. Data/sim only; never steps the live match. |
| `BANNON_PPP_ANIM.js` (58.6 KB) | `anim-stack.js` + `face.js` + `model-prep.js` + `model-restore.js` + `capture.js` + `viewer-camera.js` | Layered animation stack, ARKit-52 face channels, model QA/fix, model restore, capture, viewer camera. Utilities, not drivers. |

PPP data (under `assets/physics/ppp/`):
- `movesets/sample-brawler.json` — the only ORIGINAL PPP moveset (4 moves).
  Tekken-derived movesets (tobi/megami/pond/ryusan/menajerii/chatur) were NOT
  pulled: PPP's own `moveset.js` header says "Ship only original data", and
  `megami-clips.json` documents placeholder frame data (28 startup / 114
  active / 115 recovery placeholders). `megami-clips.json` ships as metadata
  only; `index.json` is the moveset index.
- `mocap/flip.bvh` — Mars's own flip mocap (256 KB), plus `events.json` and
  `spring-fit-v1/v2.json`.

### From mhvnsnt/M-Hero-Simulator- — `src/physics/` + `src/customization/`

Hand-written TS→JS ports (the originals are TypeScript; the ports preserve the
original logic — see the module headers for the per-file mapping).

| Bannon module | M-Hero source | What it does |
|---|---|---|
| `BANNON_MHERO_PHYSICS.js` (23.2 KB) | `GrappleMatrix.ts`, `FootPlantIK.ts`, `JointMotors.ts`, `FighterStyle.ts`, `PoseTuneEngine.ts`, `BalancePolish.ts` | Grapple joint slams, foot-plant grip, joint torque coupling, fighter styles, pose tuning, balance/stagger. **Measure-only by default** — `setDrive(true)` refuses with `active-ragdoll-owns-drive` while `BANNON_ACTIVERAGDOLL` is installed, so the ragdoll can never be double-driven. `executeSlam` is an explicit call (temporary 600 ms joint), not a background driver. |
| `BANNON_MHERO_CUSTOMIZE.js` (65.1 KB) | `customizer/` (7 files) + `facepaint/` (9 files) + `facepaint-data/regions.json` + `mhero-adapter.ts` | The 7-item customizer suite: accessories (8 slots), eye palette, face paint, morph dials — plus the conforming-grid face-paint decal. Registers `BANNON_CUSTOMIZE` providers when the engine exists; standalone until then. |

M-Hero data (under `assets/physics/mhero/`):
- `facepaint/regions.json` — 6 face regions (forehead, eyes, cheeks, nose,
  mouthChin, fullFace).
- 7 accessory manifests + 33 accessory GLBs + 3 FIT_NOTES.md (7.9 MB):
  4 chains, 8 footwear, 8 gloves, 5 hair, 2 hoods, 7 masks, 6 wristbands.
  29 normalized manifests (L/R pairs merged).

### What was NOT pulled, and why

- **fsmp.js** — a thin loader for GPL-3.0 hdtSMP64 port modules living in
  PPP's `docs/` + Ammo. Not portable as a single file. `BANNON_PPP_BODY`
  reports FSMP as `not-configured` and works without it.
- **face-landmarker.js** — needs vendored MediaPipe (~13.5 MB). Not pulled.
- **M-Hero `preview.ts`** — React UI. The arcade EDIT screens own UI.
- **PPP Tekken-derived movesets** — see above (teardown-derived frame data;
  PPP's own header says ship only original data).
- **M-Hero QC PNGs (~20 MB) and `RobotExpressive.glb`** — deliberately
  skipped (QC images, test model).
- **Face-paint pattern PNGs (12)** — they do NOT exist in M-Hero (verified
  via recursive repo tree 2026-11-22: `public/textures/facepaint` 404s, no
  pattern PNGs anywhere). The painter reports `pattern-missing` per layer
  until the 12 patterns are authored. Patterns: base-soft, grin,
  eye-sockets, eye-band, stitches, skull-nose, cracks, teardrop, stripes,
  brow-slash, jaw-shade, dots.

## License facts (facts only, no rules)

- PPP (`physics-playground-pwa`) and M-Hero (`M-Hero-Simulator-`) are both
  Mars's own repos (`mhvnsnt/`). The pull is his own work, moved between his
  own repos.
- FSMP (not pulled) is a GPL-3.0 port of hdtSMP64 — that is the one license
  fact that mattered, and it is why FSMP stayed behind: it is not portable
  as a single file, and the body layer degrades honestly without it.
- Per Mars's standing order (2026-11-21), licensing never blocks a pull;
  license facts are recorded here, not enforced as rules.

## How the modules are built

**Verbatim cores + Bannon shell.** Each PPP module is one assembled file:
a Bannon shell (brick pattern: idempotent install, kill switch, `wire()`,
`stats()`, `selfTest()`, never-throws `{ok, reason}` contract) wrapped
around byte-verbatim PPP cores. SHA-256 of every staged core is recorded in
`tools/ppp-physics/SOURCES.md`; `tools/ppp-physics/assemble.py` rebuilds all
8 PPP modules from the staged sources and asserts the adaptations.

**The ONE mechanical adaptation:** each PPP core's UMD root expression
(`typeof self !== 'undefined' ? self : this`, exactly 1 occurrence per file,
asserted by `assemble.py`) is replaced with the module-local sandbox
`__pppRoot`, so no PPP global leaks onto `window`. This avoids collisions
with the western-heart physics lane (C1), which pulls the same PPP cores
under its own namespace. Cross-core deps inside a module resolve via live
getters on `__pppRoot` (`THREE`, `RAPIER`, `JOLT`, `HumanoidCore`,
`RigCore`, `MeshBVHLib`). Cross-module deps resolve through the public
`window.BANNON_*` APIs (e.g. BODY reads the Jiggle core from
`window.BANNON_PPP_XPBD.Jiggle`).

**One extra core patch:** `squishyfx.js` referenced `window.JiggleEngine`
(2 occurrences) → `__pppJiggle()` (the Jiggle core lives in
`BANNON_PPP_XPBD`). `body-physics.js` needed NO patch (it takes SquishyFX
through the `opts.squishyfxModule` channel; FSMP stays null → status
reports unavailable).

**Load guards:** each core is load-guarded in try/catch (`__coreError`)
because a load-time throw inside the raw-concatenated script block would
abort the rest of the engine. A module whose core failed to load still
installs and reports `*-core-missing` on every op.

**Module format:** plain JS IIFEs, NO `<script>` tags.
`scripts/build_web.cjs` injects `src/modules/*.js` RAW at
`<!--@BANNON_MODULES@-->` in `manifest.json` order, sharing the engine's
lexical scope. The package's `src/modules/manifest.json` is the
web-upgrade manifest (as of the #291 merge: 7 modules) + the 10 new
modules appended in dependency order:
RIG, XPBD, LOADERS, CONTACT, CONTACT_JOLT, BODY, FIGHT, ANIM,
MHERO_PHYSICS, MHERO_CUSTOMIZE.

## Wiring map (what touches what)

```
BANNON_MOVEMENT / BANNON_ACTIVERAGDOLL  (untouched — the movement core)
        ▲  (read-only: wire() host detection, drive gate)
BANNON_PPP_RIG ──► resolver/IK used by CONTACT, CONTACT_JOLT, ANIM
BANNON_PPP_XPBD ──► Jiggle core consumed by BODY (via window.BANNON_PPP_XPBD.Jiggle)
BANNON_PPP_LOADERS ──► loadRapier()/loadJolt() used by CONTACT/CONTACT_JOLT init
BANNON_PPP_CONTACT ──► own Rapier world, measure-only; events consumed by BODY
BANNON_PPP_CONTACT_JOLT ──► own Jolt world, measure-only (twin of CONTACT)
BANNON_PPP_BODY ──► visual-only deformation; consumes CONTACT events + XPBD jiggle
BANNON_PPP_FIGHT ──► data/sim only (balance lab, AI suggestions)
BANNON_PPP_ANIM ──► utilities (face, clips, model QA/restore, capture, camera)
BANNON_MHERO_PHYSICS ──► measure-only by default; slam is an explicit call
BANNON_MHERO_CUSTOMIZE ──► registers BANNON_CUSTOMIZE providers when the engine exists
```

**No double-drive, by construction:**
- ContactRig/ContactRigJolt measure contact only (their worlds are separate
  from the match world; they never write a force into a match body).
- BodyPhysics/SquishyFX/Jiggle are visual-only (mesh/bone deformation).
- M-Hero FootPlantIK/JointMotors/BalancePolish compute forces but do not
  apply them unless `setDrive(true)` — which refuses while
  `BANNON_ACTIVERAGDOLL` is installed.
- FightCore/Moveset never step the live match.

**Note on the #291 Rapier crash:** the showcase (PR #291, merged) found the
match freezing ~11 s after the bell — Rapier throws `recursive use of an
object…` then `memory access out of bounds` on fighter contact, owned by
#273/movement. The CONTACT module runs its OWN Rapier world, isolated from
the match world, and never touches a match body, so it cannot contribute to
that crash. Live verification of the contact rig should still run in
isolation (or after the match-world fix) so a match-world crash is not
misattributed to this module.

**Note on facepaint:** the showcase's `BANNON_FACEPAINT` (v2.0.0,
contact-driven paint wear) and this package's M-Hero face-paint providers
are separate systems that do not touch each other. The M-Hero providers
register into the CUSTOMIZE engine (v1.1.0, still stranded in
`~/workspace/bannon-customization/` as of 2026-11-22) — until that engine
lands, the providers stay standalone and `wire()` reports
`customize-engine-missing`.

## Kill switches

Every module: `window.BANNON_<MODULE>_OFF = true` before load installs it
disabled; `disable()` / `enable()` at runtime; `window.BANNON_<MODULE>_CFG`
for tuning. Disabled ops return `{ok:false, reason:'disabled'}`. `wire()`
is intentionally unguarded (read-only diagnostics). All 10 kill switches
are exercised by the harness.

## Honest gaps (what this package does NOT do yet)

1. **Rapier 0.14 vs 0.21 (live verification owed).** PPP wrote the contact
   rig against Rapier 0.21.0; Bannon loads 0.14.0. The CONTACT shell probes
   the API surface at `wire()` time and reports `rapier-api-mismatch`
   instead of assuming — and the harness proves the rig works against a
   0.14-shaped stub — but a live run against real 0.14.0 is still owed.
2. **Jolt vendor file (~3.2 MB WASM) not in the package.** CONTACT_JOLT
   reports `jolt-missing` until `assets/vendor/jolt/` lands. The LOADERS
   module points at that path.
3. **three-mesh-bvh not vendored.** ContactBVH reports
   `three-mesh-bvh-missing` until it lands. PPP verified 0.7.8 on three
   r147; Bannon is r128, so the vendored version needs a fresh r128 check.
4. **Face-paint pattern PNGs (12) never existed in M-Hero.** Must be
   authored (or the painter stays in its honest failure path).
5. **Bannon face-paint profiles.** Profiles exist only for M-Hero's
   cipher/onyx/echo. Bannon fighters need profiles via `registerProfile()`.
6. **CUSTOMIZE engine (v1.1.0) not landed.** The M-Hero providers register
   only when `window.BANNON_CUSTOMIZE.registerProvider` exists.
7. **Mixamo Hand-prefixed finger bones don't resolve canonically.**
   `HumanoidCore.classifyCanonical('mixamorig:LeftHandIndex1')` returns
   `null` (upstream PPP behaviour, verbatim core — the finger regex needs
   short forms like `LeftIndex1` / `index1.L`). Documented, not patched:
   the contact rig's links use hand slots, not fingers, so this does not
   block the rig. If Bannon's 2K finger bones need canonical mapping, that
   is a follow-up in the resolver, not in this package.
8. **No live browser run, no device run.** See Verification below.

## Verification

### Harness: 123/123 checks pass

`tools/ppp-physics/harness.cjs` — node `vm` harness, loads ONLY the
authored package modules (never staged sources, never the repo) in
manifest order, with stubbed THREE (r128-shaped), Rapier (0.14-shaped),
Jolt (1.1.1-shaped), document, fetch (mapped to the real package assets),
and localStorage. Run: `node tools/ppp-physics/harness.cjs` (exit 0).

What it proves:
- All 10 modules load without throwing; all 10 `selfTest()` suites pass
  (0 failures each).
- Kill switches: all 10 install disabled when OFF; guarded ops return
  `disabled`; `enable()` re-enables.
- RIG: resolver finds hips/head/hands on a stub skeleton; twoBoneIK
  preserves segment lengths; classify + classifyCanonical.
- XPBD: distance constraint converges to 0.5 m; jiggle chain detection on
  a hair skeleton; create/step/kick.
- CONTACT (Rapier): init from the engine, 16 links per model, step with
  0 contacts, then a synthetic cross-model contact (toxin handL vs
  locomotive head) is reported and the `onContact` callback fires.
- CONTACT_JOLT: same happy path against the Jolt stub, including the
  locked-dynamic second model and the body-shim `translation()` read.
- BODY: solver params sane; attach refused without a SkinnedMesh; attach
  SUCCEEDS with a minimal skinned mesh + zone; step/poke/detach.
- FIGHT: the real `sample-brawler.json` loads (4 moves); batch aggregates
  10 seeded matches.
- ANIM: face mix clamps, morph-name→index resolution, viseme silence,
  clip analysis (moving arm vs flat hips).
- MHERO_PHYSICS: slam creates a joint in the stub world; `setDrive(true)`
  refused while ACTIVERAGDOLL is present; stepFighter computes grip and
  applies nothing (0 impulses).
- CUSTOMIZE: the REAL 7 accessory manifests load through the fetch stub
  and normalize to 29 manifests across 8 slots; glove-pair attach parents
  both objects under the skeleton; detach removes them; picker data
  (12 patterns / 3 presets / 6 regions); face-paint failure paths
  (no-profile, no-body-mesh, painter rejects on the missing pattern PNG);
  build save/load round-trip; eye-color refusal without an iris material.
- LOADERS: engine-present fast paths; honest load failures without an
  engine or vendor file.
- Absent deps: no Rapier → `rapier-missing`; no Jolt → `jolt-missing`;
  no THREE → THREE-gated ops refuse, pure cores (XPBD solver, RIG
  classify) still work.

### What the harness does NOT prove

- Real Rapier 0.14.0 behaviour (stub is API-shaped, not physics-shaped).
- Real Jolt behaviour (same).
- Real three r128 behaviour (stub matrices are translation-only).
- Real GLB loading (stub GLTFLoader), real face-paint decal on a real
  head mesh, real morph targets, real iris materials.
- The `build_web.cjs` splice (the landing lane runs the real build).
- Anything on a phone. Mars's phone is the truth — this package has not
  been on one yet.

### Bugs the harness caught (all fixed in-package)

1. `BANNON_PPP_ANIM.resolveMorph` passed a bare string to
   `FaceCore.resolve`, which takes a morph-name array — fixed to require
   an array (`morph-names-must-be-array`).
2. The Jolt probe checked a non-existent `J.PhysicsSystem` — fixed to the
   real entry points (`JoltInterface`, `JoltSettings`, tables, settings).
3. `BANNON_MHERO_CUSTOMIZE.attachAccessory` recorded attached objects
   AFTER loading and never stored them — detach could not remove them.
   Fixed: previous slot removed before load, each loaded object recorded.
4. `tryRegisterProviders` re-registered on every `wire()` — fixed to
   register once.
5. SelfTest expectations that mis-called the cores (`FaceCore.resolve`
   with a string, `FaceCore.mix('happy', …)` — the expression is `Smile`,
   `classifyCanonical` with the Mixamo Hand-prefixed finger form) — fixed
   to the cores' real contracts, with the finger-form limitation
   documented as a test.

## Package contents

```
package/
  README.md                        — this package's index
  src/modules/
    manifest.json                  — web-upgrade manifest (#291 base) + 10 new modules
    BANNON_PPP_RIG.js              — 22,858 B
    BANNON_PPP_XPBD.js             — 23,134 B
    BANNON_PPP_LOADERS.js          —  8,402 B
    BANNON_PPP_CONTACT.js          — 69,845 B
    BANNON_PPP_CONTACT_JOLT.js     — 57,636 B
    BANNON_PPP_BODY.js             — 107,158 B
    BANNON_PPP_FIGHT.js            — 19,189 B
    BANNON_PPP_ANIM.js             — 58,635 B
    BANNON_MHERO_PHYSICS.js        — 23,218 B
    BANNON_MHERO_CUSTOMIZE.js      — 65,091 B
  assets/physics/
    ppp/movesets/                  — sample-brawler.json, index.json, megami-clips.json
    ppp/mocap/                     — flip.bvh, events.json, spring-fit-v1/v2.json
    mhero/facepaint/regions.json
    mhero/{accessories,footwear,gloves,hair,hoods,masks,wristbands}/
                                   — 7 manifests + 33 GLBs + 3 FIT_NOTES.md
  tools/ppp-physics/
    assemble.py                    — rebuilds the 8 PPP modules from staged sources
    SOURCES.md                     — SHA-256 of every staged PPP core
    harness.cjs                    — the 123-check node vm harness
    LANDING.md                     — exact landing steps for the landing lane
  docs/physics/PPP-MHERO-PULLIN.md — this file
```

Total: 8.8 MB (7.9 MB of it accessory GLBs), 75 files.
