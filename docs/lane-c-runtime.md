# Bannon performance — Lane C: RUNTIME / FRAME-COST + PWA audit

Date: 2026-11-23. Method: read the real code, not guesses. No engine file was
edited, nothing pushed, merged, or redeployed. No live device profiling was
done in this lane (curl + static read only); FPS numbers below are the live
file's own embedded measurements, quoted as such, plus counts taken straight
from the code.

## Sources verified

- Live build fetched 2026-11-23 ~12:51 EST:
  `http://132.145.194.139/bannon/BANNON_v150.html` — HTTP 200,
  5,614,597 B, sha256 `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`.
  That hash matches the `engine_sha256` in the host's `manifest.json`, and the
  `Last-Modified` is 2026-11-22 16:49 GMT. The file's own `<title>` says
  "BANNON v151 (combat-freeze fix: angle-wrap infinite loop)" — the file is
  named v150 but titles itself v151.
- Workspace copies: `~/workspace/bannon-append-wire/sim/repo/BANNON_v150.html`
  (6,139,515 B, sha256 `8405236a…` — the reconciled append-sim) and
  `~/workspace/bannon-animations-live/BANNON_v150.animlive.html`
  (6,447,335 B, sha256 `ea566b3e…`). Renderer, composer, tier, loop, input,
  and camera code are identical across all three (same signatures and line
  content on every grep used here); the animlive copy only adds the
  `ANIM_LIB` shim. Findings below therefore apply to the live build.
- Prior plans read: `~/workspace/bannon-617k-tris-plan.md` (Wave 5 census
  617,185 tris / 77 skinned; budget ~150k tris, skinned = wrestlers + ref,
  <60 shader programs) and `~/workspace/bannon-2k-quality-phone-pwa.md`.
- Live KayKit crowd file fetched from the host:
  `assets/js/bannon_kaykit.js` (20,904 B, HTTP 200).

## Headline answer (read this first)

The <1–2 FPS is a **GPU fill-rate / fragment-shader problem, not a
JavaScript problem**. The live file says so itself, in its own `BANNON_PERF`
brick (measured headless, mid-match):

- idle frame **373 ms = 2.7 FPS** standing still; after one punch
  **1,150 ms = under 1 FPS**.
- **All game logic <30 ms** across the whole test (`registerHit` 10.5 ms over
  5 calls, `applyDamage` 7.5 ms, `studioApplyClipPose` 2.4 ms).
- `renderer.render()` **3% of wall time**; the V8 CPU profile is **95.6% in
  `(program)` — time inside the GPU driver, not in JS**.
- Scene at that measurement: **16 lights, 449 shadow casters, 838 meshes /
  1,016 objects / 158 draw calls / 110k triangles**.
- And the killer line, also in the file: after the tier system had walked
  itself all the way down to POTATO, the game was **still 1.4 FPS** with a
  census of **853 meshes / 815 MeshStandardMaterial / 8 lit lights / 176k
  visible triangles**. The tiers only ever capped lights, shadows, and pixel
  ratio — they never touched the shader, so at maximum degradation the phone
  was still running full per-fragment PBR on 815 surfaces.

So: cutting triangles alone (Lane A/B territory) cannot fix this by itself.
At POTATO the game was already at 176k tris and 1.4 FPS. The frame is
dominated by **how many pixels are shaded, how many times** (pixel ratio ×
post-processing passes × bloom mips × lights-per-fragment × PBR materials),
plus one 2048² shadow pass over ~449 casters. The cheapest big win the file
itself measured is pixels: FULL → POTATO is **82% fewer post-process pixels
and 6.7× the frame rate** on the same scene
(`tools/harness/render_cost.cjs`, quoted in `guessTier`).

---

## 1. Renderer settings (exact, from the live file)

### Main renderer — `buildScene()`, live file L13564–13571

```js
renderer = new THREE.WebGLRenderer({ canvas: document.getElementById('gameCanvas'),
  antialias: true, powerPreference: 'high-performance' });
renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
renderer.setSize(window.innerWidth, window.innerHeight);
renderer.shadowMap.enabled = true;
renderer.shadowMap.type = THREE.PCFSoftShadowMap;   // "sharper but AA'd edges"
renderer.outputEncoding      = THREE.sRGBEncoding;  // three r128-era API; no outputColorSpace anywhere in the file
renderer.toneMapping         = THREE.ACESFilmicToneMapping;
renderer.toneMappingExposure = 1.22;
```

- There are **5 `WebGLRenderer` constructions** in the file; only the one
  above is the match renderer. The others are preview/model-viewer canvases
  (also `antialias:true`; one also `preserveDrawingBuffer:true`).
- **Pixel ratio: capped at 2.0 on the renderer** — but see the composer
  below, which is what actually draws the frame and had its own, higher
  ratio until the tier system was taught to own it.
- **Antialias: on** (`antialias:true`) on the main renderer. On a phone at
  DPR 2 this is MSAA over an already supersampled buffer — pure fill-rate
  cost for an edge-smoothing benefit that is invisible at phone size once
  the pixel ratio is capped at 1.0. (The tier system never touches
  antialias; it cannot be changed after context creation without
  re-creating the renderer.)
- **Tone mapping: ACES filmic, exposure 1.22**, plus a second filmic curve
  inside the broadcast-grade post pass (see below) — the image is
  tone-mapped twice.

### Lights — 16 in the match scene (matches the file's own "16 LIGHTS" count)

Built in `buildArena()` (L13944–13989), 11 lights:

| Light | Type | Intensity | Casts shadow |
|---|---|---|---|
| ambient | AmbientLight | 0.22–0.35 | no |
| hemisphere | HemisphereLight | 0.38–0.45 | no |
| key | DirectionalLight 0xfff5e0 | 1.85–2.20 | **YES — the only one** |
| rim | DirectionalLight (accent) | 1.80–2.00 | no |
| rim2 | DirectionalLight | 0.75 | no |
| rim3 | DirectionalLight (accent) | 0.45 | no |
| spot | SpotLight, 30 m, π/5.5 | 1.4–2.0 | no (`castShadow=false`) |
| fill | PointLight, 20 m | 0.45 | no |
| warm | PointLight, 16 m | 0.75 | no |
| apronGlow | PointLight, 8 m | 0.50 | no |
| crowdFill | PointLight, 30 m | 0.25 | no |

Plus `buildArenaStage()`: **4 moving SpotLights** (2.4 intensity, 34 m,
π/9, re-aimed every frame — see §2) and **1 stage SpotLight** (2.2, 26 m).
Total 16. three.js's forward renderer evaluates **every** light for
**every fragment** of every lit material, and rebuilds every shader program
when the light set changes — 16 lights is the single biggest per-fragment
multiplier after pixel count. The tier system handles this by zeroing
intensity (not `visible` — hiding a light does not remove its shader slot).

### Shadows — one light, huge caster list

- Only the key DirectionalLight casts: `shadow.mapSize.set(2048, 2048)`,
  `PCFSoftShadowMap`, camera box ±9 m, near 1 / far 32, bias −0.0002,
  radius 1.5. PCFSoft is the most expensive shadow filter three.js has;
  the file's own tier comment says so.
- **449 shadow casters** at the file's measurement. `castShadow=true` is
  set on essentially everything procedural (deck, ropes InstancedMesh,
  pads, posts, stage deck, barricade segments) and — critically — on
  **every mesh of every loaded GLB** by at least six different loader
  bricks (e.g. L42179, L42326, L45879, L45948, L46120, L46260, L48405,
  L48455, L48534, L58416, L58439, L83063: `obj.traverse(o => { if (o.isMesh)
  o.castShadow = true; })`). So the 2K26 ring kit, arena shells, and
  character GLBs all become shadow casters too. One 2048² shadow pass
  re-renders all of them before a single frame pixel is drawn.
- Two sloppy details found while reading: (a) several loader bricks also
  set `frustumCulled=false` on every loaded mesh in the same traverse —
  those meshes are drawn even when off-screen, defeating frustum culling;
  (b) the barricade builder sets `g.castShadow=true` on a `THREE.Group`
  (`makeSeg`, L14262), which three.js ignores for children — dead setting,
  not a cost, but evidence the caster list was never audited.
- Tier behaviour: HIGH keeps 2 shadow lights / fighters-only casters;
  MEDIUM/LOW keep 1 shadow light / fighters-only; POTATO keeps 0 shadow
  lights / no casters and disables `shadowMap`. Below HIGH the shadow type
  drops PCFSoft → plain PCF.

### Post-processing — 5 full-screen passes, every frame

`setupBloom()` (L20600–20721), all routed through a monkey-patched
`renderer.render` → `window.__composer.render()`:

1. **RenderPass** — the scene, at the composer's pixel ratio.
2. **UnrealBloomPass** — strength 1.35, radius 0.52, threshold 0.72.
   Bloom allocates **five mip targets and blurs each twice** (horizontal +
   vertical) every frame.
3. **Broadcast-grade ShaderPass** — filmic tone curve, saturation,
   S-curve, warmth, vignette, live film grain (`uTime` updated on a
   100 ms interval). One pass, cheap relative to bloom.
4. **Reality-check ShaderPass** — chromatic aberration / wave warp /
   inversion; near-free when `uAmt` is 0 (early-out copy) but still a
   fullscreen pass.
5. **GammaCorrectionShader pass**.

Composer pixel ratio at setup: `min(devicePixelRatio, 1.5 mobile / 2.0
desktop)` (L20613). The file's own comment on this is blunt: *"A PHONE IS
THE ONE PLACE THIS SHOULD BE LOWEST, AND IT WAS THE HIGHEST"* — a phone at
DPR 2.5 got a **2.5× linear = 6.25× pixel** post chain (before the fix
capped it at 1.5 → 2.25×). The tier system now owns the composer ratio
(`applyTier`, L55210–55269) with a 1-second rate limit and a deferred
"wanted ratio" so bursts of tier changes cost at most two reallocations —
this fixed a real bug where the tier said POTATO while the composer kept
FULL's ratio ("it says POTATO and it still freezes").

### Environment / materials

- `setupCinematic()` builds a PMREM equirect environment
  (`_pmrem = new THREE.PMREMGenerator(renderer)`, L20581) — image-based
  lighting on top of the 16 lights. `envMapIntensity` 0.6–1.8 all over the
  procedural materials (chrome posts 1.8).
- The file's own census at POTATO: **815 MeshStandardMaterial** — full PBR,
  per fragment. The LOW/POTATO Lambert swap (`applyMaterialTier`,
  L55109–55144) converts non-skinned, map-free Standard materials to
  `MeshLambertMaterial` (per-vertex lighting) and restores them on the way
  back up. It deliberately skips skinned meshes (fighters stay PBR),
  anything with metalness/roughness/normal/AO/env maps, and multi-material
  meshes. This was the lever the tier system was missing.

### Tier table — `BANNON_PERF` (L55004–55014)

| Tier | maxLights | shadowLights | casters | pixel ratio | cheap (Lambert) materials | bloom |
|---|---|---|---|---|---|---|
| 0 FULL | 99 | 99 | all | 2.0 | no | on |
| 1 HIGH | 8 | 2 | fighters | 1.75 | no | on |
| 2 MEDIUM | 5 | 1 | fighters | 1.5 | no | off |
| 3 LOW | 3 | 1 | fighters | 1.25 | yes | off |
| 4 POTATO | 2 | 0 | none | 1.0 | yes | off |

- **Every phone opens at POTATO** (`guessTier()` returns 4 for any mobile
  UA / touch device, L55361–55383). It climbs one tier only if FPS holds
  above 1.6× the 30 FPS target for 6 consecutive 500 ms windows *and* the
  device has never had to drop; it drops a tier after 3 consecutive
  sub-target windows, and a ≥1200 ms hard stall drops `floor(d/1200)`
  tiers at once. Auto-tiering is off while the character select is open
  (pinned by `BANNON_SELECT_OPT`, so the tier cannot climb on the frozen
  select screen's fake-high FPS).
- The measurement loop is a separate `requestAnimationFrame(frame)` that
  only measures; frames over 20 s are discarded as sleep, hidden tabs are
  ignored, and a `?perf` URL flag shows the HUD (`FPS / tier / calls /
  tris / lights / casters`).

### Cost implication (renderer)

In cost order, all from the code and the file's own numbers: (1) **pixels**
— composer ratio up to 2.25× on phones × 5 post passes × 5 bloom mips;
(2) **per-fragment lighting** — 16 lights × 815 PBR materials;
(3) **shadow pass** — 2048² PCFSoft over ~449 casters; (4) MSAA antialias
at DPR 2; (5) double tone mapping (ACES + grade pass). The renderer
settings alone explain <2 FPS before any game logic runs.

---

## 2. Per-frame CPU work in the render loop (ranked)

The main loop is `loop()` / `_loopStep()` (L16281–16433), driven by a
single `requestAnimationFrame(loop)` started at the end of `init()`.

**Loop structure.** Each rAF frame: `frameDt` clamped to 0.10 s
(real time kept only down to 10 FPS; below that the game slows rather
than spiralling). If `frameDt > 0.05`, the frame is **substepped**
(`nSub = ceil(frameDt / 0.05)`, max 2 at the 0.10 clamp) — so at <10 FPS
every substepped system below runs **twice per rendered frame**. Combat
and physics run on `sdt = dt * SIM_PACE` with the default
**`SIM_PACE = 1.8`** (L16316) — the simulation advances 80% faster than
wall clock, on top of the substep doubling. (Flag for the gameplay lane:
at 1 FPS the sim does up to ~3.6× real-time work per rendered frame;
`window.LOOP_SUBSTEP=false` restores the old clamp.)

Per `_loopStep`, in order: Rapier `BPHYS.step` + `stepGrapple` (if live) →
`updateRopes` + `coupleRopes` per fighter → `BANNON_ROPES.update` +
`BANNON_CLOTH.update` → hit-stop early-out → `readPlayerInput` (combat
only) → AI per non-player fighter → body-separation resolver (O(n²) pair
loop) → `f.update(sdt)` per fighter → `updateFX`, `updateDamageNumbers`
→ (render step only) `updateHUD`, `updateArenaAnim` → `saveActiveFightState`
every 30th frame → `DIRECTOR.update` → `updateCamera` →
`renderChrom` → `renderer.render` (→ composer).

### Rank 1 — GPU/driver time (dominates everything; see headline)

95.6% of wall time in `(program)` per the file's own profile; JS logic
<30 ms. Nothing in this section outranks it. The rankings below are
*within* the small JS remainder, plus the draw submission the GPU cost
rides on.

### Rank 2 — The draw itself: ~853 meshes / ~158 draw calls / ~176k tris

File's own POTATO census: 853 meshes, 815 Standard materials, 176k
visible tris. Wave 5 (from the 617k plan): 617,185 tris / 77 skinned on
the phone. Draw-call pressure comes from hundreds of individual meshes
(arena shell 148–216 materials, ring kit ~135 meshes, barricade segments
each a Group of meshes, crowd banks) — decimation does not reduce mesh
count, and the file's plans say so explicitly. Instancing already exists
where it is cheapest (ropes 96 segments → 1 draw, pads/rings → 1 each,
crowd → ~14 banked InstancedMeshes), so the remaining draws are the
long tail of one-off meshes.

### Rank 3 — `Fighter.update()` × 2 fighters × up to 2 substeps

`Fighter.prototype.update` (L5044–5129), every frame, per fighter, even
with `dt=0` in menus/editors (the select-only `BANNON_SELECT_OPT` skip
is the sole exception — it caches a frozen pose key and skips repeats
during select only). Per call:

- State timers, stamina/poise/stun/hp regen, knockback integration,
  rope-rebound, `updateZone`, `faceOpponent` (not every frame — called
  from pose paths), aerial/ragdoll branches.
- `updateProcedural(dt)` — the **28-joint** procedural solve (`JOINTS`,
  L3895–3900: pelvis, spine ×3, neck, head, clavicles, shoulders,
  scapulas, elbows, forearm twists, wrists, hands, hips, knees, ankles,
  feet). Every joint is a `Spring3.step(dt)`; then `solveShoulderGirdle`,
  `solveForearmTwist`, foot/arm IK, pose functions.
- `applyShape()` then **`applyMesh()`** (L8709+): builds a fresh
  `THREE.Vector3` **per joint per frame** (28 allocations, more when the
  powered-ragdoll blend clones via `worldToLocal(...clone())`), then a
  **rigid relaxation solver — 3 iterations × ~28 bone links**
  (`BONES`, L3944–3964, minus cross-braces) — ~84 link solves per fighter
  per update — plus a hard bone-length cap pass. Then it writes the
  solved pose into the skinned-mesh bones (the actual skinning upload is
  GPU-side, but the bone matrices are recomputed on CPU every frame).
- `updateShadow()`, `updateAura(dt)`, and when `ACTIVE_RAG`/`RK_BODY` is
  on, `updateActiveRagdoll` / `BPHYS.stepAR(this)` per fighter as well.

Cost reasoning: this is the heaviest *JS* per-frame block — two fighters,
each a 28-joint spring solve + 3-pass relaxation + Vector3 churn, doubled
by substeps at low FPS. It is still small next to the GPU cost (the
file's <30 ms logic total covers it), which is why it ranks third, not
first. Note the procedural body is what the owner sees as "marionette":
the pose is re-solved from springs every frame rather than played from a
clip — but that is a gameplay-lane matter, not a frame-cost matter.

### Rank 4 — Rapier physics: `BPHYS.step` + per-fighter `stepAR`

- `BPHYS.step(dt)` (L15763–15765): fixed-timestep accumulator at
  **1/120 s, up to 5 world steps per call**. Bodies: 11 cuboid segments
  per fighter (`SEG`, L15414–15421: pelvis, torso, head, 4 arm, 4 leg) ×
  2 fighters, plus the ring trimesh colliders baked from **every** mesh
  by `BPHYS.buildRingModel` (it does not check visibility) and rope
  bodies. Called once per substep, so up to 10 world steps per rendered
  frame at low FPS.
- `BPHYS.stepGrapple()` per substep (joint coupling while grappling),
  plus `stepAR(this)` per fighter when `RK_BODY` is on.
- A `wrapWorldStep` wrapper runs `applySprings(SUBSTEP_DT)` +
  `recoverRopes()` around every world step.
- History in the file: a dead Rapier world used to panic ~40×/second
  ("recursive use of an object…"), each aborting the frame at the physics
  step — fixed by discarding and rebuilding the world (`_worldDied`,
  L15774–15781). Not a current cost, but the reason physics was once the
  freeze.

### Rank 5 — Ropes: `updateRopes` + `BANNON_ROPES.update` + `coupleRopes`

- `updateRopes` (L7131–7145): 12 ropes × per-fighter proximity test,
  spring/damper integration, rigid-mesh position write. Trivial.
- `BANNON_ROPES.update` (L27805–27849): 12 chains × 9 Verlet nodes —
  integrate + **3 constraint iterations** over 8 segments each + a
  nearest-node search per leaning fighter + **96 instance-matrix
  composes** (`Matrix4.compose` + `setFromUnitVectors` per segment) and
  one `instanceMatrix.needsUpdate` upload. Small in absolute terms
  (~100 matrices), but it runs per substep and does a full
  `needsUpdate` upload every time.
- `coupleRopes(fighter, sdt)` per fighter per substep (body↔rope
  coupling). Also small.

### Rank 6 — Crowd: instanced bob + KayKit mixers

- Instanced crowd (`buildArena`, L13838–13934): bands total **~207–247
  members** depending on whether KayKit is present (far 70, mid 55, near
  30–38, sides 26–32 each). `updateArenaAnim` writes translation-Y
  directly into each part's `instanceMatrix.array[i*16+13]` — **~350
  float writes/frame, no Matrix4 recompose** — then sets `needsUpdate`
  on each *visible* bank. Banks are sector-split (~14 InstancedMeshes)
  and frustum-tested per frame against a precomputed bounding sphere,
  so off-screen banks skip both the writes and the upload. Cheap and
  well-built; not a cause.
- KayKit front row (`assets/js/bannon_kaykit.js`, live on the host):
  **32 slots** (`N_CROWD = 32`), one `THREE.AnimationMixer` each, but
  `update()` is **amortized: 8 mixers per frame, round-robin, each with
  4× dt** (`MIXERS_PER_FRAME = 8`, K358–389). Idle sway at 15 Hz per
  mixer. Cheap by design.
- The old prop crowd (`crowdMeshes`, ~14 void cubes + arena props) is a
  plain sine bob per mesh. Negligible.
- The **only** `THREE.AnimationMixer` in the whole engine file is at
  L34951 (`this._animMixer = new THREE.AnimationMixer(this.model)` in one
  model class). Fighters are procedural, not mixer-driven; move clips are
  applied by `studioApplyClipPose` (40 references), not ticked mixers.
  So "animation mixers" are ~1 + 8/frame amortized KayKit — **not** a
  frame-cost factor. (The anim-live `ANIM_LIB` clip path exists only in
  the workspace copy, not in the live build.)

### Rank 7 — Arena animation: moving lights, tron, FX, barricades

`updateArenaAnim(t)` (L14398–14451), once per rendered frame (decimated
to every other 33 ms bucket during select only):

- **4 moving SpotLights re-aimed every frame** (target position set +
  `target.updateMatrixWorld()` + `light.angle` change + housing rotation)
  — note that changing a spotlight's angle/target dirties uniforms, and
  moving lights are exactly the lights the tier system later zeroes.
- Hung tron rotates (`rotation.y = t*0.25`); `BANNON_TRON.draw(t)`
  redraws tron canvases; `BANNON_FX.step()` advances particles.
- Barricade tilt springs: ~40+ segments × per-fighter distance checks
  (`Math.hypot` per segment per fighter when knocked) + spring integrate.
- Crowd hype decay, `crowdReaction` pops. All small; the moving lights
  are the only item here with GPU-visible cost (they are 4 of the 16
  lights).

### Rank 8 — HUD / DOM / timers

- `updateHUD()` every rendered fight frame (L15361–15390): 4
  `style.width` writes, 2 `classList.toggle`s, label text writes — plus
  **a `setTimeout(…, 50)` scheduled on every single frame** to write the
  two delayed HP bars. That is timer churn, not layout cost, but it is a
  new timer per frame.
- Zone-label updater: `setInterval(…, 80)` recomputing
  `getZoneContext()` and writing the label; `tickHud` on its own rAF
  (L24618–24626); the build badge repaints on a 1 s interval.
- `saveActiveFightState()` **every 30 frames** (L16413–16418) —
  localStorage write; at 60 FPS that is 2 writes/second, at 1 FPS one
  per 30 s. Minor.
- Background timer load overall: **99 `setInterval` calls** in the file
  (25 at 250 ms, 14 at 500 ms, 6 at 1000 ms, plus 100 ms grade/reality
  uniform intervals, 80 ms zone label, etc.) and **317 `setTimeout`
  calls**, many of them self-healing pollers that re-wrap functions every
  250–500 ms (`BANNON_SELECT_OPT` heal, `BANNON_PERF` arm, load-order
  arms, late-body arms). Each is cheap; together they keep the main
  thread permanently busy with bookkeeping between frames. Not a cause,
  but it is noise on top of a 1-second frame.
- `renderChrom()` is effectively free when idle: it early-returns when
  `chromAb <= 0.01` (only a style-opacity write). The 2D canvas work
  only runs for a few frames after a hit.
- Extra rAF loops beyond the main one: `BANNON_BREAK` tick loop,
  `BANNON_LATE_BODIES` tick loop (present **twice**, L63933 and L65437 —
  a duplicated brick), the walkout tick, the PERF measurement loop, and
  panel-only preview loops that early-return when hidden. Each tick is
  mostly guard checks; the duplication is clutter, not cost.

### Rank 9 — Input (cheapest)

Event-driven, no polling loop. `readPlayerInput` reads already-stored
`joy`/`keys`/`heldBtns` state once per substep. Strike buttons call
`playerAttack` synchronously from the touch handler. Input is the
cheapest thing in the frame — which is exactly why "buttons don't
respond" points at the frame time, not the input code (see §3).

---

## 3. Input path — how touch reaches the fighter

### Binding: early, not late

`setupInput()` is called from `init()` (L20313) — after `buildScene()`,
`initCamVecs()`, `loadTune()`, `initChrom()`, and **before** the menu
fighters are constructed. There is no late binding of the fight controls.
What delays first input is everything *before* `init()` finishes:

- The 5.6 MB single file must parse (84k lines), plus 25 blocking
  `<script src>` vendor tags (three r128, GLTFLoader, FBXLoader,
  BVHLoader, CCDIKSolver, 8 post-processing scripts, meshopt, fflate,
  kaykit) with `document.write` CDN fallbacks.
- The file's own boot comment (L2368–2373): the engine measured **READY
  at 3,966 ms while `DOMContentLoaded` lands at 26,435 ms** — 22 seconds
  of dead time with no loading screen feedback (the boot screen brick
  was the answer to that).
- The `BANNON_LOADORDER` comment (L62511–62516, measured over a full
  boot → select → match): **fighter GLBs are not even requested until
  56.5 s after boot**; once requested, `BANNON_rigged.glb` took 17.3 s
  and `VIPER.glb` 12.1 s *over localhost*. Move-clip fetches start at
  14.3 s and are still going at 86 s, individual clips taking 7–17 s
  each, saturating the per-host connection pool. The bodies are now
  warmed from select (`fetch(url, {cache:'force-cache'})`), but the
  underlying race is structural.

### The touch path itself (all `touchstart`, `{passive:false}` + `preventDefault()`)

- **Left stick** (`#joystick`, L19243–19271): `touchstart/move/end`
  track a single `changedTouches` identifier, clamp to radius 46,
  write `joy.x / joy.y` and move the knob via `style.transform`.
  Mouse fallback via `mousedown` / window `mousemove` / `mouseup`.
- **Crane/forklift stick** (`#craneStick`, L19274–19316): same shape,
  radius 42, writes `joy2.x / joy2.y`; on release, a decisive flick
  (>0.6 magnitude, not hoisting) issues a `BANNON_APEX.cmd(dir)`
  position command.
- **Action buttons** (`.act-btn`, L19319–19331): `touchstart` →
  `press` → `playerAttack(kind)` **directly and synchronously**; `block`
  sets `heldBtns['block']=true` (+ reversal attempt), released on
  `touchend`. `mousedown` also fires `press` — there is **no dedup
  guard**, so a tap can call `playerAttack` twice (touch + emulated
  mouse) on browsers that emit both. Mostly harmless because the second
  call sees the new state, but it is unguarded.
- **ZONE pill** (`#btnZone`, L19337–19520): `touchstart` → `fire` —
  pin/submission if the opponent is down, `_releaseSlam()` if carrying
  at `grappleStage >= 2`, Irish whip / hammer throw if grappling at
  stage ≥ 1, otherwise `p.zoneAction()`. Separate `touchstart/end`
  handlers track `heldBtns['zone']`. Label context refreshes on an
  80 ms interval.
- **RUN / MOD pills** (L19537–19564): hold flags in `heldBtns`
  (`run`, `mod`), with `touchend`/`mouseup`/`mouseleave` release.
- **Taunt cluster** (L19524–19535): `touchstart` → `performTaunt(dir)`.
- **No input buffering or queue**: intent lives in `joy` / `keys` /
  `heldBtns` objects and is consumed once per substep by
  `readPlayerInput(dt)` (L14742+). Strikes bypass the poll entirely
  (direct `playerAttack` from the handler). There is no input polling
  loop to starve.

### Why the buttons feel dead (input-path causes found)

This lane does **not** fix the fight system — a separate lane owns it —
but these input-path / main-thread facts also explain unresponsive
buttons, and they are recorded here as found:

1. **Frame time is the input latency.** Touch handlers run on the main
   thread. At 500–1,150 ms per frame, a tap's handler may wait behind a
   long task, and — decisively — its *visible result* cannot appear
   until the next rendered frame, ~1 s later. A tap that takes a second
   to show reads as "not responding" even though the handler ran. This
   is the primary explanation, and it follows directly from §1/§2.
2. **Movement input is gated on the bell.** `readPlayerInput` runs only
   `if (_combat)` — `BANNON_PHASE.combatActive()` (L16373). Before the
   bell, stick/AI are held (the walkout/entrance runs, combat does not).
   Strikes have a breakout path in `playerAttack` (an attack during an
   entrance forces a pre-bell brawl), but **movement does not** — so
   during entrances the stick legitimately does nothing.
3. **`playerAttack` early-returns.** Ragdoll or `state==='down'` →
   return (L14999). `state==='grabbed'` → only struggle strain is added,
   then return (L15025–15046). `climb`/`dive` → return. A tap in any of
   those states is silently swallowed by design.
4. **The stuck-grapple hole (found in code).** `readPlayerInput`'s
   grapple branch (L14773–14807) `return`s **before** the stuck-state
   watchdog (L14809–14833, caps transients at 1.0–1.8 s and hands control
   back). A grapple therefore has **no watchdog escape**: if
   `grappleStage` never reaches ≥ 2, or `_releaseSlam` never fires,
   nothing in the input path frees the player. Delivery exists only
   through one door — btnZone → `p._releaseSlam()` when
   `grappling && grappleStage >= 2` (L19444). This matches the owner's
   report exactly ("can start a grapple and lift, cannot deliver, stuck
   holding opponent in spine buster") and is a fight-system bug for the
   owning lane, but the *mechanism* (watchdog placed after the grapple
   early-return) is an input-path fact.
5. **Missing `touchcancel` on action buttons.** `.act-btn` binds
   `touchstart`/`touchend` only. If the touch is cancelled (browser
   gesture takeover, multi-touch interruption), `heldBtns['block']`
   can stick `true` — the player stays blocking with no finger down.
   Strikes are one-shot so they are unaffected; the ZONE/RUN/MOD
   buttons do bind `touchcancel`/`mouseleave`.
6. **No per-frame input cost.** Nothing in the input path polls, buffers,
   or allocates per frame (the joystick writes one `style.transform` per
   `touchmove`). Input is not a frame-cost contributor.

---

## 4. PWA — service worker, caching, manifest

### Service worker: none

- **Zero occurrences of `serviceWorker`** in the live file. No
  registration code anywhere in it.
- `sw.js` → **404** on the host; `service-worker.js` → **404**.
- Consequence: **no offline support, no background caching, no
  installability via SW**. The game is a website with home-screen meta
  tags, not a PWA.

### Manifest: the file is a deploy inventory, not a Web App Manifest

- `<link rel="manifest" href="manifest.json">` exists (L250), and the
  comment claims "Manifest + icons are self-contained in the repo".
- The served `manifest.json` (HTTP 200, 370,136 B) has exactly these
  top-level keys: `engine`, `engine_sha256`, `engine_bytes`, `files`,
  `total_bytes`, `missing_referenced`, `entries`. It is a **deploy
  inventory**: **3,861 files, 4,476,098,083 bytes (~4.48 GB)** —
  `moves` 3,013 entries, `models` 234, `mocap` 206, `reference` 191,
  `characters` 71, `images` 68, `vendor` 17, `audio` 15, `portraits` 11,
  `data` 10, `creation` 6, `icons` 3. It lists two files as
  `missing_referenced` (`assets/BANNON_mocap_full_data.json`,
  `assets/audio/dbz.m4a`).
- It has **no `name`, `short_name`, `start_url`, `display`, or `icons`
  member** — a browser parsing it as a Web App Manifest gets nothing
  installable. The icon files themselves exist and return 200
  (`assets/icons/icon-192.png`, `icon-512.png`,
  `apple-touch-icon.png`), and the page carries the iOS meta tags
  (`apple-mobile-web-app-capable`, `mobile-web-app-capable`,
  `theme-color #000000`, `apple-touch-icon`, viewport
  `maximum-scale=1.0, user-scalable=no`), so "Add to Home Screen"
  fullscreen works on iOS — but that is not PWA installability, and
  there is no valid manifest for Android install prompts.

### What gets cached: effectively nothing durable

- **No `Cache-Control` headers** from nginx on any checked response
  (engine HTML, `three.min.js`, `manifest.json` all return only
  `ETag` / `Last-Modified` / `Accept-Ranges`). Repeat visits rely on
  the browser's heuristic cache + revalidation (304s). The 5.6 MB
  engine is **revalidated on every load** and re-parsed on every load.
- **No app-level cache of the engine or assets.** The only caches that
  exist are:
  - *In-memory, per-session* GLB parse cache (`__glbCacheStore`,
    SkeletonUtils clone cache) — warm within one page lifetime, gone
    on reload.
  - *`fetch(url, {cache:'force-cache'})`* warming of the two selected
    fighter models from select (`BANNON_LOADORDER`) — browser HTTP
    cache only, and it warms only the selected pair.
  - *`BANNON_OTA`* (L48091–48205 + head bootstrap L263–280): caches a
    whole downloaded HTML build in `localStorage` (`BANNON_OTA_H` /
    `BANNON_OTA_B`) — **but it is gated to the APK**
    (`location.protocol === 'file:' || window.BannonNative`) and
    returns immediately on the hosted website ("website already gets
    the newest file"). On the PWA/web build the owner plays, OTA does
    nothing. Its own comment notes a 3.8 MB page already blows the
    WebView localStorage quota, so even in the APK the localStorage
    route is fragile (the in-memory `document.write` swap is the
    fallback).
- **What is re-downloaded / re-fetched on repeat visits:** the engine
  HTML (revalidated), the 25 vendor scripts (revalidated), fighter GLBs
  on demand (20–30 MB each — deploy manifest: `awa_pop_attire02.glb`
  30.1 MB, `bruno_attire02.glb` 31.6 MB, `STICKUP_HQ.glb` 83.7 MB),
  KayKit crowd/prop GLBs serially, and move clips on demand (973 clips,
  269.7 MB total per the `BANNON_CLIPWORKER` comment; median 103 KB,
  fifty over 1 MB; `.jgz` gzip tried first). Nothing in the PWA layer
  makes a repeat visit faster than a first visit except the browser's
  own HTTP cache.

### Why first load is slow, including on repeat visits

1. No service worker → no precache, no offline shell, no
   cache-first asset strategy.
2. The deploy tree is 4.48 GB / 3,861 files; the engine fetches what it
   needs on demand, and the on-demand fetches race each other (models
   at 56.5 s, clips at 7–17 s each — see §3).
3. The engine file itself (5.6 MB, 84k lines) is parsed from scratch
   every load, and the file's own boot measurement puts
   `DOMContentLoaded` at 26.4 s.
4. The manifest link points at a 370 KB deploy inventory that the
   browser cannot use as a PWA manifest — so the "installable app"
   claim in the head comment does not hold on the live host.

---

## 5. Camera — what the match renders, and the cheapest quality-vs-speed trade

### The match camera (exact)

- `camera = new THREE.PerspectiveCamera(50, aspect, 0.1, 100)`
  (L13561); `camera.position.set(0, 1.8, 7)` at build; `CAM_CFG =
  { height: 0, mode: 'broadcast' }` (L3415).
- Broadcast mode (`updateCamera`, L14568–14689): the camera sits on the
  +Z hard-cam side and tracks the fighters' midpoint:
  `dist = clamp(4.8 + sep*0.5, 5.2, 9.5)`, **+2.6 in portrait**,
  +0.5 when a fighter is down; `hardZ = 6.5 + dist*0.48`, so
  **camera z ≈ 9.0–11.1** (portrait up to ~12.3), x = `midX*0.85` plus
  a breathing sway (±0.08 x, ±0.05 y), y ≈ 1.9 + floorY. Look target
  is the midpoint at y ≈ 1.05 (0.7 when down). Position and look
  targets lerp at 2.5 / 3.5 per second ("heavier camera mass").
  Action mode orbits perpendicular to the fighter axis instead.
- **FOV 50 base, punching to 41 on impact** (`fov = baseFov −
  punch*9`, L14663–14665) via a critically-damped spring
  (`kSpring 125`), with a dolly shove toward the look target and
  camera shake (`camShake *= 0.85` per frame). Every FOV change calls
  `camera.updateProjectionMatrix()`.
- `scene.fog = new THREE.FogExp2(0x000000, 0.04)` — at 10 m that is
  ~15% fogged; it barely hides anything.
- **Far plane 100** — the whole arena is always inside the frustum:
  stage/trons at z ≈ −11.7, hung tron at y 8.7, truss at y 9.4, crowd
  banks out to ±18, floor 26×20 m. The camera always sees the ring +
  stage + near crowd + far crowd + truss. The only distance culling is
  the crowd sector banks (per-bank bounding sphere vs frustum, §2 rank
  6) and per-object frustum culling — which several loader bricks
  defeat with `frustumCulled=false` on loaded GLB meshes.

### Recommendation — "best camera quality that still moves fast"

The owner's ask, in plain terms: keep the broadcast look (the hard-cam
side shot, the FOV punch, the grade) and make the frame cheap. The
numbers say **pixels first, lights second, shadows third, triangles
last** — the file measured FULL → POTATO as 82% fewer post-process
pixels and 6.7× frame rate, while POTATO at 176k tris was still 1.4 FPS,
so triangle cuts alone will not get the game moving.

| Change | Setting | FPS reasoning |
|---|---|---|
| **Pixel ratio cap 1.0 on phones** (renderer *and* composer) | POTATO already sets pr 1.0; keep it there — do not let the tier climb above 1.0 until FPS holds >48 for 6 windows, then 1.25 max | Pixel count is the dominant multiplier: at DPR 2.5 the composer was rendering 6.25× screen pixels; at 1.5 it is 2.25×; at 1.0 it is 1×. Every post pass, every bloom mip, every lit fragment scales with this. Single biggest win in the file's own measurements. |
| **Shadows OFF on phones, permanently** | POTATO already does this (0 shadow lights, casters none, `shadowMap.enabled=false`); do not re-enable for the "quality" look | One 2048² PCFSoft pass over ~449 casters, before the frame is drawn. If the owner insists on a shadow, the fallback is one 1024² plain-PCF key light, fighters-only casters — never PCFSoft, never all-casters. |
| **Bloom OFF on phones, permanently** | Already the rule below HIGH; keep it | Bloom is 5 mip targets × 2 blur directions per frame at composer resolution. The glow is a look, not a mechanic; the grade pass carries the broadcast feel alone. |
| **Keep the broadcast-grade pass** | One fullscreen shader (filmic curve, grain, vignette) | Cheap (one pass, no mips) and it *is* the WWE/UFC look the owner asked for. This is the quality to protect. |
| **Keep antialias as-is for now; revisit only if still slow** | `antialias:true` cannot change without re-creating the renderer | At pr 1.0, MSAA cost drops with the pixel count. If a re-created renderer is ever on the table, turn it off on phones first — the grade pass + 1.0 pr makes jaggies a non-issue at phone size. |
| **Crowd: keep, but drop the two far bands on phones** | Drop the 70 far (no-head) + 55 mid bands; keep near/side bands + the 32 KayKit front-row (already amortized 8 mixers/frame) | Crowd is already cheap (~350 float writes/frame); cutting it buys little and empties the bowl visibly. Only cut the far bands because they are the least visible per cost. Do not spend budget here first. |
| **Draw distance / culling: far 100 → 40, and restore frustum culling on loaded GLBs** | `camera.far = 40` keeps stage (12 m), trons, and crowd (18 m) in frame with room; remove the `frustumCulled=false` in the GLB loader traverses | The far-plane change alone buys little (depth precision only) — say so honestly. The real win is the culling fix: meshes that set `frustumCulled=false` are drawn even when behind the camera. Likewise stop setting `castShadow=true` on every loaded mesh; fighters + ring only. |
| **Keep the LOW/POTATO Lambert swap** | Already in the tiers; do not extend it to mapped materials | Per-vertex lighting on untextured arena/crowd surfaces is visually near-identical at phone size and is the lever the file says was missing. Mapped/PBR surfaces keep their look. |
| **Do not chase triangles first** | The 617k→150k work still matters for memory/load, but it is not the FPS fix | Proof in the file: 176k tris at POTATO = 1.4 FPS. Fill rate, not triangle count, is the binding constraint on this phone. |

Net expected shape (reasoned from the file's own harness numbers, not
measured on the owner's phone): pr 1.0 + bloom off + shadows off is the
configuration the file measured at **6.7× the FULL frame rate**; that is
the configuration the game already opens in on phones (POTATO), so the
remaining work is (a) verifying on the real phone with
`BANNON_PERF.report()` that the composer ratio actually settles at 1.0
(the deferred-ratio fix is recent and was the exact "says POTATO, still
freezes" bug), and (b) the culling/caster cleanup above, which the tiers
cannot do. If the phone still sits under ~15 FPS at settled POTATO,
the next lever is the material count (815 Standard materials → merge /
Lambert more aggressively), not more triangle cuts.

### Camera quality notes for the owner

- The broadcast framing itself costs nothing extra: one camera, no
  split-screen, no render-to-texture. The FOV punch (50→41) is a
  `updateProjectionMatrix()` per change — trivial.
- The most visible "quality" in the current frame is the grade pass +
  ACES + the 16-light look; POTATO keeps the grade and folds dropped
  lights into the ambient, so the palette survives the cuts. What the
  owner loses at POTATO is bloom glow, soft shadows, and PBR on
  untextured surfaces — all invisible or near-invisible on a 412×915
  phone screen mid-match.

---

## 6. What was NOT verified / open questions for the parent lane

- No on-device profiling was done here (no live browser in this lane).
  The FPS numbers are the file's own embedded measurements; confirm on
  the owner's phone with `BANNON_PERF.report()` (it prints fpsNow /
  fpsMedian / fpsWorst / tier / hardStalls / worstFrameMs / scene census)
  and the `?perf` HUD.
- The composer-ratio deferred fix ("says POTATO, still freezes") needs
  a live check that `window.__composer.__pr` settles at 1.0 on the
  phone — if it does not, the whole tier system is still bypassed.
- Whether the live host's nginx has any caching config beyond the
  default headers (only `ETag`/`Last-Modified` observed on three URLs).
- The duplicated `BANNON_LATE_BODIES` rAF loop (L63933 and L65437) and
  the 99 `setInterval` / 317 `setTimeout` calls were counted, not
  profiled — they are noise, not a cause, but a cleanup pass could
  confirm none of them does per-frame DOM work.
- `SIM_PACE = 1.8` (sim runs 80% faster than wall clock) is flagged for
  the gameplay lane, not changed here; it affects feel ("puppet /
  no weight") more than FPS, and it multiplies substepped work at low
  FPS.

## Files / evidence used (workspace records only)

- Live build fetched to `/tmp/live_bannon.html` (5,614,597 B, sha256
  `cb20104b…`, matches host `manifest.json` `engine_sha256`).
- Live KayKit file fetched to `/tmp/kaykit.js` (20,904 B).
- Host `manifest.json` fetched to `/tmp/manifest.json` (370,136 B;
  3,861 files; 4,476,098,083 bytes total).
- Host checks: `sw.js` 404, `service-worker.js` 404, `icon-192.png` 200,
  `apple-touch-icon.png` 200. No `Cache-Control` header on engine,
  vendor JS, or manifest responses.
- Key line references are to the live file as fetched (line numbers in
  this report).
