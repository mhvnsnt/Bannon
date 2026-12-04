# Bannon — LAG/SLOW AUDIT: remaining causes the performance fixes do not cover

Date: 2026-11-23. Auditor: lag/slow worker (code audit lane).
Scope: ONLY what `bannon-performance-fix.md` (L1–L6, F1–F8) and its lane
records (`lane-a-load.md`, `lane-b-geometry.md`, `lane-c-runtime.md`) do NOT
already cover, and what the fixes lane (`~/workspace/bannon-fixes-2k26/`,
89/89 + 43/43 headless) does not already patch. Covered causes are NOT
re-reported here — they are listed in §0 so this record can be checked
against them.

## Method

Static read of the live build copy
`~/workspace/bannon-audit-live/BANNON_v150.live.html` — 83,977 lines,
5,614,597 B, md5 `0618d039…` (matches the live host's engine hash per
Lane A). No phone, no browser run, no engine edits, nothing pushed or
merged. Every number below is counted from the code (call sites, loop
bounds, buffer sizes) or quoted from an in-file measurement, labelled as
such. Where a number needs a live run, the exact measurement owed is
stated (§4) — nothing is guessed.

Labels: **measured** (counted from the live file), **in-file** (a number
the live file itself states), **arithmetic** (calculation from measured
rates), **estimate** (bounded from measured group sizes, needs the live
read to pin).

## 0. Covered — do not re-report (checked, not repeated)

- L1 duplicate GLB request / stale-load guard (62.9 s first bind) — covered.
- L2 roster preload 105 GLBs / 1,023.6 MB — covered.
- L3 5.6 MB single-file parse, 26,435 ms DOMContentLoaded — covered.
- L4 match-start pile-up (compile at bell, clip warm 240 fetches / 30 s) —
  covered in general; two sub-costs inside it are NEW here (R2 bake, R6
  worker fallback rate).
- L5 no compression on .js/.json, ~2.8 MB eager JSON — covered in general;
  four additional eager JSONs are NEW here (R7).
- L6 no PWA / no service worker / no cache — covered.
- F1 PBR / Lambert-swap exemption (815 Standard materials) — covered.
- F2 pixels / composer 6.25× / bloom — covered.
- F3 16 lights / 2048² PCFSoft shadow / 449 casters / frustumCulled=false —
  covered.
- F4 crowd 203,355 tris + per-frame instance-buffer upload — covered.
- F5 Raw arena 233,531 tris — covered.
- F6 ring kit 119,360 tris / 52 skeletons — covered.
- F7 heavy fighters (Locomotive 61,277 / 20 meshes) — covered.
- F8 per-frame CPU multipliers (substeps, Rapier 1/120 s up to 5 steps/call,
  SIM_PACE 1.8, 28-joint spring solve + 3-pass relaxation) — covered in
  general; the per-step ALLOCATION churn inside the spring solve is NEW
  here (R9).
- Lane C runtime: updateHUD setTimeout/frame, 99 setInterval / 317
  setTimeout, extra rAF loops, 5 WebGLRenderers, saveActiveFightState
  every 30 frames, moving spotlights, input path, grapple watchdog hole,
  missing touchcancel — covered.

## 1. Ranked remaining causes

Rank is by impact on the owner's phone: first-input time first, then
sustained FPS during a match. #1 and #2 are the ones that move first
input; #3–#5 are the ones that keep a match slow after the covered
fixes land.

### R1 — startFight / spawnPreview teardown never disposes anything, and never drops the old fighters' Rapier bodies (leak that grows per select tap and per rematch)

**What it is.** `startFight()` (live lines 17304+, teardown at 17310–17313)
rebuilds both fighters from scratch:

```js
for (const f of fighters){ scene.remove(f.root); scene.remove(f.shadow);
  if(f.model){ try{scene.remove(f.model);}catch(e){} f.model=null; } }
fighters = [];
```

`scene.remove` only unlinks. Nothing here calls `disposeObject3D`
(live line 18109 — "Fully free a model's GPU memory (geometry +
materials + textures + skeleton). Without this, every character/attire
switch orphaned a 5-10MB GLB's buffers/textures -> GPU memory piled up
-> the hard freeze"), and nothing calls `BPHYS.dropAR` /
`BPHYS.dropKD`. `disposeObject3D` IS called from `removeFighterModel`
(18136) and from the bind paths (18534, 18692) — but `startFight`
does its own inline teardown and skips it. `restoreActiveFightState`
(20040–20046) has the identical undisposed teardown.

**Measured cost, per rebuild (2 fighters):**
- 2 procedural bodies orphaned: each `f.root` holds the segmented body
  (`buildMesh()`: cylinders with 24 radial segments + boxes per body
  segment, each with its own geometry + `MeshStandardMaterial`), plus
  the continuous-body mesh `f._bmesh` (~8,638 verts, ~17.2k tris, its
  own PBR material — see R4) and `f.shadow` (mesh + material). None
  disposed; GPU buffers stay allocated.
- GLB clones (when bound): `scene.remove` only. The clone's skeletons
  are never disposed, so each skinned mesh's GPU bone texture (created
  per skeleton at first render, freed only by `skeleton.dispose()`,
  which `disposeObject3D` does and this path does not) is orphaned —
  20 bone textures per Locomotive-class bind, 1 per KOBRA-class bind.
- Rapier: `RK_BODY` defaults to **true** (line 3491), so `buildAR(f)`
  builds 11 rigid bodies + joints per fighter on first physics step.
  `dropAR` is called only from the knockdown path (9960) and
  `resetForRound` (10456) — for the CURRENT fighters, never for
  discarded ones. Each rebuild therefore leaves **22 rigid bodies +
  joints** in the persistent Rapier world (`window.__bpw`, which is
  freed only on world death, line 15777; there is no per-match world
  reset). Knockdown bodies (`buildKD`, 11 bodies per knockdown) leak
  the same way if a fighter is discarded mid-knockdown.
- The multiplier that makes this the #1 remaining cause:
  `spawnPreview()` calls `startFight()` — and the select screen calls
  `spawnPreview()` on EVERY tap on a different wrestler (in-file
  comment at 17304: "every tap on a different wrestler fires ANOTHER
  one… two complete fighter builds, the first one thrown away"). So
  one browsing session of 10 taps orphans ~10 procedural bodies +
  ~220 rigid bodies before the match even starts. The physics step
  cost then grows linearly with body count (F8's "up to 10 world steps
  per frame" now steps an ever-larger world), and the orphaned bodies
  sit frozen at their last positions as live colliders.

**Where:** `BANNON_v150.live.html` L17310–17313 (startFight teardown),
L20040–20046 (restore teardown), L18109–18119 (disposeObject3D, the
function that exists and is not called here), L15615 (dropAR),
L3491 (RK_BODY default true), L15773–15780 (world freed only on
death).

**Fix shape (for the fixes lane, not done here):** call
`disposeObject3D(f.root)`, `disposeObject3D(f.shadow)`,
`disposeObject3D(f.model)` and `BPHYS.dropAR(f)` / `BPHYS.dropKD(f)`
in the teardown loop before `fighters = []`. Note the GLB-clone
subtlety: `SkeletonUtils.clone` shares geometry/material with the
parse cache, so disposing a clone's shared geometry would break the
cache — dispose skeletons/bone textures and the procedural bodies,
not shared GLB geometry.

### R2 — Rapier trimesh bake (`buildRingModel`) runs on the first live frame: ~300–350k verts transformed in JS on the main thread

**What it is.** `world()` (L15514–15520) creates the Rapier world
lazily and calls `buildRing(w)` → `buildRingModel(w)` (L15457–15500),
which traverses `ringModelObj()` — the whole `arenaGroup` — and for
every mesh with a position attribute (skipping InstancedMesh and
rope-named meshes) does a per-vertex JS transform into a fresh
`Float32Array`, a per-mesh index copy (`Uint32Array.from(s)`), and a
WASM trimesh ingest:

```js
for(let i=0;i<n;i++){ tmp.fromBufferAttribute(pos,i).applyMatrix4(mw);
  verts[i*3]=tmp.x; verts[i*3+1]=tmp.y; verts[i*3+2]=tmp.z; }
...
w.createCollider(RAPIER.ColliderDesc.trimesh(verts, idx)...)
```

**Measured bounds.** Traversed set is the arena group: Raw shell 216
meshes / 162,604 tris + floor 75 meshes / 78,380 tris (Lane B
measured) + ring kit ~135 meshes / ~110k tris (minus rope spans,
skipped by name) + procedural floor/stage/trons/props. **Estimate**
~450–500 meshes traversed, ~400 baked, **~300–350k verts** put
through `fromBufferAttribute + applyMatrix4` one at a time, plus
~300–350k index copies and one `Float32Array` allocation per mesh
(~4–5 MB of transient allocations). The bake logs its exact size to
`window.__ringSrc` (`'model (N meshes / M tris)'`) — the precise
numbers are owed from a live read (§4), but the loop bounds are
already enough to say this is a hundreds-of-milliseconds-to-seconds
main-thread block on a phone.

**When it lands.** The world is created lazily on first live physics
use (`buildAR`/`buildKD` → `world()`), and physics only steps when
`_live` (fight or move-preview). So the bake does NOT happen at boot
— it happens on the first frame of the first preview/fight, i.e. at
the exact moment the owner taps a wrestler on the select screen or
taps FIGHT. The `rebuildRing` calls at ring-kit attach (L14348) are
no-ops before the world exists, so nothing pre-bakes it. It re-runs
on every world rebuild (world death → `w.free()` → fresh world) and
on every `rebuildRing` once a world exists (arena switches, FBX prop
loads at L36296, the RING_COLLIDE toggle).

**Where:** L15457–15500 (buildRingModel), L15514–15520 (world),
L15513 (rebuildRing), L14348 / L14370 / L36296 (rebuild triggers).

**Why it is not L4:** L4 lists compile-at-bell + clip warm + fighter
rebuild at match start. The trimesh bake is a separate, unlisted
main-thread block at the same moment, and it bakes ~233k tris of
arena shell/floor the fighters almost never touch — a few cuboids
would do for the floor.

### R3 — `BANNON_TRON.draw(t)` redraws a 512×256 canvas AND re-uploads the whole texture every rendered frame

**What it is.** `updateArenaAnim(t)` (L14398) calls
`BANNON_TRON.draw(t)` once per rendered frame (L14440). `draw`
(L43639–43669) does, every frame, unconditionally:

- `drawImage(img,0,0,512,256)` (or a full `fillRect` fallback),
- `createRadialGradient` + a full-canvas gradient `fillRect` (a new
  gradient object allocated per frame),
- a scanline `fillRect`,
- entrance mode only: two `fillText` calls with `shadowBlur`,
- `tex.needsUpdate = true` — a full texture re-upload.

**Measured cost.** One texture: `window.__arenaTronTexObj`, a single
512×256 canvas texture shared by the tron faces. Upload is
512 × 256 × 4 = **524,288 B / frame, every frame** — at 30 FPS that
is ~15 MB/s of texture upload, plus the 2D raster work (a 512×256
drawImage + a full-canvas radial-gradient fill + scanline) on the
phone CPU, every frame, in menus and in matches alike. The pulse and
scanline change slowly; nothing in the code throttles the redraw
(e.g. 10 Hz) or moves the pulse into a shader/uniform.

**Where:** L14440 (call, per rendered frame), L43639–43669 (draw),
L14166–14207 (canvas/texture creation — one 512×256 texture).

**Note:** the TRONVIDEO wrapper (`drawInto`, L63525) only draws when
a video is actually playing, so it is not a match cost. The
procedural draw above is.

### R4 — `BBODY.update(f)`: the whole procedural body is re-morphed from scratch every substep, with no dirty check — conditional on the fighter having no GLB

**What it is.** `applyMesh` ends with `window.BBODY.sync(this)`
(L8980), which calls `update(f)` (L7641) whenever the continuous
body is on. `update(f)` rewrites EVERY vertex of the merged body
mesh from the skeleton, then recomputes normals and re-uploads:

- Per vertex (~8,638, computed below): `Math.cos`/`Math.sin` plus
  FIVE shaping functions (`_relief`, `_fat`, `_fem`, `_glute`,
  `_face`), three of which (`_glute` L7533, `_fat` L7606, `_fem`
  L7616) call `_bodyComp(f)` — which ALLOCATES a fresh
  `{musc, fat, fem}` object — so **~3 allocations × 8,638 verts ≈
  25,900 small-object allocations per update per fighter**.
- Then `f._bgeo.attributes.position.needsUpdate = true` and
  `f._bgeo.computeVertexNormals()` (L7707) — a full normal recompute
  over ~17.2k tris.
- Then the GPU re-uploads the position buffer (~101 KB) and the
  normal buffer (~101 KB) — **~202 KB per update per fighter**.
- While a fighter is `grabbed`, the grip deformation (L7693–7707)
  ALSO scans all 8,638 verts per grip point (with `Math.sqrt`) every
  frame — i.e. during exactly the long forklift holds the owner
  reported, this block runs at full rate.

**Measured counts (from `layout()`, L7375, with N=28 radial, SUB=7
longitudinal, L7319/7373).** Ring counts per tube: torso 5, pelvis 4,
head 7, arms 9/9, legs 8/8. DM=(M−1)·7+1 rings; verts = DM·28 + 2
caps: 814 + 618 + 1,206 + 1,598 + 1,598 + 1,402 + 1,402 =
**8,638 verts**, **~17,248 tris** per body. (The in-file comment
"~3k verts" predates the v155 N=28/SUB=7 change and is stale.)

**The gate — read carefully, it matters for rank.** `sync()`
(L7727) returns early when the fighter has a GLB bound OR a GLB
requested (`f.model || (f._charModelRequested && !f._forceProc)`).
`SMOOTH_BODY` defaults to **true** (L7313–7316). So `update(f)`
runs only for fighters with NO GLB requested at all: the
`PROCEDURAL` alt attire (`_forceProc`), characters with no model
mapping, and fighters whose model failed and was removed. In the
default match (both GLBs requested at boot) it does NOT run — which
is why this is ranked below R1–R3. But when it applies it is the
heaviest per-frame CPU block in the file, it runs per SUBSTEP (up to
2× per rendered frame), and it runs even when the pose is frozen
(menus call `f.update(0)`, which still runs `applyMesh` → `sync` →
`update`) — there is no dirty check anywhere in the path.

**Where:** L7312–7316 (SMOOTH_BODY default true), L7375–7407
(layout/build, counts), L7641–7707 (update + grip deformation +
computeVertexNormals), L7727–7740 (sync gate), L8980 (applyMesh
call).

### R5 — `DIRECTOR.update(dt)` runs every substep doing full blood/sweat work for zero particles

**What it is.** `_loopStep` calls `DIRECTOR.update(dt)` unconditionally
on every substep (L16430), including menus. `D.update` (L21777)
does, every call:

- `bodySpheres()` — builds a fresh array of 15 joints × 2 fighters =
  **30 `worldJoint()` calls** (each allocates a new `Vector3`, L4456
  ff.) plus **30 fresh sphere objects** plus the array itself — even
  when nothing is bleeding.
- Allocates a fresh `opt` object and a fresh `imp` object per call.
- Scans all **700 slots** (`for(let i=0;i<this.MAX;i++)`,
  MAX=700) checking for live particles — 1,400 iterations per
  rendered frame at 2 substeps.

Blood/sweat can only ever spawn when `D.pouring` is true, and
`pouring` is toggled only by the director panel's POUR button
(L21928). In a normal match it NEVER spawns — `spawn(n)` has no
other caller — so this is pure overhead: ~60 `worldJoint` allocations
+ ~60 objects + a 1,400-iteration scan per rendered frame, for
nothing. (The 700-instance `InstancedMesh` itself is correctly
gated — `count=0` when idle, per the v154 comment — but the per-frame
CPU work that feeds it is not.)

**Where:** L16430 (call, every substep), L21777–21800 (update),
L21742 (spawn), L21928 (pouring is panel-only), L21645–21649
(MAX=700).

### R6 — Clip loading: the off-thread worker only covers ~26% of loads; the rest still JSON.parse on the main thread, per move

**What it is.** `BANNON_CLIPWORKER` (L62686+) moves clip fetch +
`JSON.parse` into a Blob Worker — but the file's own measurement,
in the wrapper comment, is **76 clips off-thread vs 218 fallbacks**
(derived variants, STUDIO-cache hits, and anything the wrapper
declines go straight back to the original main-thread loader).
That is ~26% off-thread. The worker's own header comment states
the stakes: "JSON.parse of a megabyte blocks the main thread
outright — hundreds of milliseconds on a phone — and it lands
exactly when you throw a move you have not thrown yet."

Two costs remain per move: (a) the ~74% fallback path parses on the
main thread mid-match (the per-move hitch the worker was built to
kill); (b) the ~26% that DO go off-thread come back via
`postMessage({clip})`, which structured-clones the whole parsed clip
object back — the deserialise half of that clone runs on the main
thread, for clips the file says are 61 KB–1 MB+ each (median 103 KB,
fifty over 1 MB, per the `BANNON_CLIPWORKER` comment quoted in
Lane C).

**Where:** L62640–62790 (worker + wrap + stats), L62800+ (the
last-script availability gate that wraps `loadClipFor` again —
good, it refuses 404s, but it does not change the parse path).

**Why it is not L4:** L4 counts the fetch storm (240 fetches / 30 s)
and the warm-at-bell. The worker exists as a mitigation, but its
measured coverage is only ~26% — the main-thread parse hitch per
new move is still live for most moves.

### R7 — Four more eager JSONs (2.04 MB) that P1-11's deferral list does not name — now confirmed eager

**What it is.** Lane A §8 left the fetch timing of these
"not confirmed". They are all fetched at script evaluation:

| File | Size (Lane A §3b) | Trigger (live line) |
|---|---|---|
| `assets/moves/clips/core.json` | 1,284,691 B | async IIFE at script eval, L36227–36229 (`window.__coreClipsReady = (async function(){...`) |
| `assets/moves/moveset_sources.json` | 570,149 B | `load()` called immediately at script eval, L67175–67190 |
| `assets/moves/variant_manifest.json` | 127,606 B | `load()` called immediately at script eval, L53393–53410 |
| `assets/moves/clips_available.json` | 62,231 B | IIFE at script eval, L55986 |
| **Total** | **2,044,677 B** | all before/without any user action |

Each is a fetch + a main-thread `JSON.parse` at boot, on top of the
~2.8 MB of eager JSONs L5 already counts (roster_movesets.json
2.08 MB + move tables ~0.7 MB). P1-11's deferral names only
roster_movesets + the mdickie/move tables; these four are not in
its list. (By contrast, `move-clip-linkage.json` 3.5 MB +
`nonmove-motion-clips.json` 353 KB ARE lazy — `ensureLinkage()`,
L82450 — and `moveClips()` has no caller in the live file at all,
so the 3.5 MB linkage is never fetched in the live build: checked,
not a cause.)

### R8 — `BANNON_PERF.persist()` every 6 s: a full scene-census traverse + localStorage read-modify-write during play

**What it is.** `setInterval(persist, 6000)` (L55434), firing whenever
armed and FPS > 0 — including mid-match. Each tick does:
`JSON.parse(localStorage.getItem('bannon_perf_log'))`, then
`census()` (L55019: a full `scene.traverse` over ~1,000 objects,
counting meshes/lights/casters), then `JSON.stringify(log)` and
`localStorage.setItem`. The log is capped at 40 entries, so it does
not grow — but the work itself is a periodic main-thread block
during play: a whole-scene traverse + a synchronous localStorage
write every 6 seconds. The `?perf` HUD path calls the same
`census()` every 500 ms when visible (L55330).

**Measured cost:** traverse of ~1,000 scene objects + JSON
round-trip of a ≤40-entry log. Small (a few ms) but it is a
scheduled hitch inside a match, and it exists only to feed a panel
the owner never opens during play.

### R9 — Per-frame GC churn inside the hottest JS loop (Spring3 + worldJoint + camera)

**What it is.** The spring solve F8 already counts is also an
allocation churn source — the allocations were never itemized:

- `Spring3.step(dt, hl, owner)` (L3727+): the owner IS passed
  (`this.J[j].step(dt, …, this)`, L5561), so every joint-step runs
  `owner.traumaBuffer[name].lerp(new THREE.Vector3(0,0,0), dt*8)` —
  **1 fresh Vector3 per joint-step, purely to represent zero** — and
  unconditionally builds a fresh 19-key `_HL_MAP` object literal per
  step. That is up to **112 Vector3 + 112 _HL_MAP objects per rendered
  frame** (28 joints × 2 fighters × 2 substeps), plus a
  `performance.now()` per step while a clip is driving (120 ms
  window) and a `Math.exp` per step.
- `worldJoint(name)` (L4456): allocates a new `Vector3` on EVERY
  call (`new THREE.Vector3(...)` in the RK_BODY branch,
  `.clone()` in the others). Callers per frame: DIRECTOR (R5,
  60/frame), `updateShadow` (1 per fighter per update = 4/frame at
  2 substeps), hit detection / grapples (variable).
- `updateCamera(dt)` (L14568, per substep): `V3(ox, tgtY, oz)` and
  `V3(midX, lookHeight, midZ)` — 2 fresh Vector3 per call, 4–8 per
  rendered frame (more during entrances via the `__camShot` lerps).
  `V3` is `(x,y,z) => new THREE.Vector3(x,y,z)` (L3719).
- `applyMesh` facial intercept (L33300+): 3 fresh Vector3 per fighter
  per update (`localForward`/`localRight`/`localUp`) — 12/frame —
  on top of the per-joint Vector3 churn Lane C already counted in
  `applyMesh` itself.

Steady-state total (GLB fighters, normal match): **~350 small objects
per rendered frame, ~10,000+/second at 30 FPS**, plus the per-frame
string building in `updateHUD` (7 `getElementById` + template
strings). None of this is large next to the GPU cost — it is ranked
here because it is the mechanism behind the periodic multi-ms GC
pauses on a phone, and every one of the allocations is avoidable
(module-level scratch vectors, a hoisted `_HL_MAP`, a zero constant).

### R10 — Resume path: `restoreActiveFightState()` rebuilds the arena + both fighters at boot when a saved fight exists

**What it is.** `restoreActiveFightState()` (L20034, called from
`init()` at L20328) reads `MATCH_ACTIVE_KEY`; if a fight was in
progress it calls `buildArena()` a second time (init already built
it), does the same undisposed fighter teardown as R1, builds 2 new
Fighters, re-requests the GLBs, and sets `gameState='fight'`.
`buildArena()` starts with `scene.remove(arenaGroup)` and a fresh
group (L13579–13580) — the old arena is removed but NOT disposed,
so the first arena's procedural geometries/materials leak, and the
second build re-runs the whole arena + crowd + light construction
(and the PMREM/env path if `setupCinematic` re-runs). `saveActiveFightState`
writes every 30 substeps during any fight, so any PWA closed
mid-match resumes this way on the next boot.

Conditional (only when a saved fight exists), and the same fix as R1
(dispose in the teardown) covers most of it.

### R11 — `__ERRLOG` is uncapped, and every error also does a `console.warn`

**What it is.** `window.__logErr` (L3531) pushes a formatted string
(including a stack line) into `window.__ERRLOG` — with NO cap and
no trim — and calls `console.warn('[BANNON]', s)` per error. A
`window.addEventListener('error')` handler (L3536) feeds it too.
Readers only ever show the last 5–10 (`slice(-10)`), so the array's
growth is pure leak. This only matters if errors recur: the loop
wraps `f.update` and `f.updateAI` in try/catch with `__logErr`
(L16410 area), so a fighter that throws every frame would grow the
array by one entry + one console.warn per frame, indefinitely.
**Measurement owed:** `__ERRLOG.length` after a real match on the
phone (§4) — from static reading alone it is a latent leak, not a
confirmed cost.

### R12 — Two un-debounced `resize` listeners reallocate the renderer AND the composer targets

**What it is.** L20298: `resize` → `camera.updateProjectionMatrix()`
+ `renderer.setSize(...)` + `fxCanvas.width/height` reset.
L20732: a second `resize` listener → `__composer.setSize(...)` +
`__bloom.setSize(...)`. No debounce, no guard. Each `setSize`
reallocates the drawing buffer / all post targets (render targets +
5 bloom mips). On a phone PWA this fires on orientation change and
on URL-bar show/hide; during a match it is a mid-match reallocation
hitch. Event-driven, not per-frame — ranked last.

## 2. Ranked summary (impact on the owner's phone)

| Rank | Cause | First input / FPS impact | Number behind it |
|---|---|---|---|
| 1 | R1 — startFight teardown leak (GPU buffers + 22 Rapier bodies per rebuild, per select tap) | Sustained FPS falls across a session; GPU memory grows; physics world grows | 22 bodies/rebuild; ~10 taps ≈ 220 orphan bodies; dispose fn exists at L18109, not called |
| 2 | R2 — Rapier trimesh bake on first live frame | One-time main-thread block at first preview / FIGHT tap | ~400 meshes, ~300–350k verts JS-transformed (exact N/M in `window.__ringSrc`) |
| 3 | R3 — Tron canvas redraw + texture upload every frame | Constant per-frame CPU + upload cost, menus and matches | 524,288 B/frame upload; full 512×256 redraw + gradient alloc/frame |
| 4 | R4 — BBODY full re-morph, no dirty check (procedural/no-model fighters only) | Heaviest per-frame CPU block when it applies; runs frozen in menus too | 8,638 verts, ~25,900 allocs, ~17.2k-tri normal recompute, ~202 KB upload per fighter per substep |
| 5 | R5 — DIRECTOR.update idle work every substep | Constant small per-frame CPU for zero particles | 60 worldJoint allocs + 1,400 slot iterations / rendered frame |
| 6 | R6 — Clip worker covers only ~26% of loads | Per-move main-thread JSON.parse hitch during play | in-file: 76 off-thread vs 218 fallback |
| 7 | R7 — Four more eager JSONs (2.04 MB) | Boot fetch + main-thread parse | 1,284,691 + 570,149 + 127,606 + 62,231 B, all at script eval |
| 8 | R8 — PERF persist() every 6 s | Periodic few-ms hitch mid-match | full scene traverse (~1,000 objects) + localStorage write / 6 s |
| 9 | R9 — Per-frame GC churn (Spring3/camera/worldJoint) | Periodic GC pauses | ~350 small objects / rendered frame steady-state |
| 10 | R10 — Resume path double arena build | Extra boot work when a saved fight exists | 2nd buildArena + 2 new Fighters at boot, old arena undisposed |
| 11 | R11 — Uncapped __ERRLOG + console.warn/error | Latent leak, only if errors recur | no cap; measurement owed |
| 12 | R12 — Un-debounced resize reallocations | Hitch on orientation / URL-bar events | 2 listeners, renderer + composer setSize |

## 3. Checked and clear — investigated, not causes

- **BANNON_CLOTH** (L4739, called every substep at L16355): `f.clothNodes`
  is never assigned anywhere in the file (zero `clothNodes =` hits), so
  the update is a no-op loop over 2 fighters. The `VerletCloth`
  `_cloths` init (L33289) is commented out / disabled. Dead code, no cost.
- **VerletCloth position upload** (L33106 `posAttr.needsUpdate` +
  `computeVertexNormals`): inside the disabled cloth class; never runs.
- **updateDamageNumbers** (L12842): `spawnDamageNumber` is a deliberate
  no-op ("damage numbers disabled by design"), so the array is always
  empty; `worldToScreen`'s per-call `V3` allocation never fires from here.
- **updateAura** (L9020): aura removed by design; 3 lines, no cost.
- **BANNON_FX.step()** (L43620): no-op when no pyro/smoke parts are live;
  pyro is ceremony-gated. `smokePuff` is not ceremony-gated but is
  event-only (barricade breaks, stage cues) — each burst is a new
  `Points` geometry + per-frame buffer upload while alive (~83 frames),
  but it cannot fire per frame.
- **Extra WebGLRenderers** (L45600 portraits, L47556 morph lab, L53945
  viewport): all lazily created on panel open, not at boot; the morph-lab
  rAF loop (L47556 area) renders only when its panel is visible. No
  match cost. (Lane C's open question — answered: they do not run at boot.)
- **applyMaterialTier** (L55109, called L55284): runs only inside
  `applyTier`, i.e. on tier change, not per frame. The tier history
  `ST.applied` grows only per tier change.
- **GLB parse cache** (`__glbCacheStore`): CAPPED at 64 entries
  (oldest-out, L571–595). Not an unbounded leak — though there is no
  byte-size cap (64 × up to ~33 MB worst case) and every put runs
  `Object.keys(C)`.
- **move-clip-linkage.json (3.5 MB)**: lazy (`ensureLinkage`, L82450) and
  `moveClips()` has NO caller in the live file — the 3.5 MB file is never
  fetched in the live build. Dead weight in code only (counts toward L3's
  5.6 MB parse, already covered).
- **Audio**: no `decodeAudioData` anywhere in the file. Hit sounds are
  synthesized per hit (oscillator + `noiseBuffer`, L31535+: a 0.024–0.07 s
  buffer, ~1–3k samples — trivial). Music is two `<audio>` elements
  (L42764), decode off the main thread, src set only on play. Announcer
  is `speechSynthesis` (L23540+), async. Not a frame cost.
- **GODWITHIN / roam, BANNON_REF**: no per-frame update found; roam is a
  mode flag read in the loop; the ref has no tick. Not costs.
- **OTA head bootstrap** (L263–280): reads one small int from
  localStorage on web and skips; the multi-MB `document.write` path only
  fires if a newer APK build was cached. Not a web/PWA cost.
- **`loadTune()`** (L3446): one small localStorage JSON.parse at init.
  Trivial.
- **BANNON_PERF frame() loop**: one rAF, cheap math; `ST.samples`
  capped at 40; `census()` only runs when the HUD is visible or on
  `report()`/persist (see R8).
- **Behaviour tree + GridSensor** (`updateAI`, L13437 + wraps at
  L36391/38965/40454): the BT tick is scalar math with no per-tick
  allocations (tree built once per fighter); the sensor update is
  ~800 float ops + 1 small object per AI tick (16×16 grid, 6 channels).
  Small; throttling AI to 10 Hz would still be a minor win, not a cause.
- **sparkPool** (L12708): 80 pooled meshes, one geometry + one material
  each; `updateFX` iterates the pool per substep but dead sparks
  `continue` immediately. Pooled, not a leak.
- **BANNON_BREAK / LATE_BODIES rAF loops** (L63395, L63933, L65437):
  permanent rAF loops, but each tick is a few flag checks over 2
  fighters / a handful of props. The LATE_BODIES brick is duplicated
  (present twice) — clutter, not cost. (Lane C already listed these.)
- **`getZoneContext()` 80 ms interval** (L19396): scalar state reads +
  one label write. Cheap.
- **updateHUD `getElementById`** (L15361): 5–7 lookups per rendered
  frame + 2 body `classList.toggle`s (no-ops when unchanged). Trivial;
  caching the refs would be cosmetic.
- **Spring3 constructor** (L3727): 3 Vector3 per joint, once per
  Fighter build. One-time.
- **BBODY `paint(f)`** (L7453): full vertex-colour repaint only when
  `_needPaint || _attireDirty`. On-change, not per-frame.
- **Skin texture / normal map generation** (L7231, L7264): procedural
  canvas textures, generated once and cached in
  `window.__skinTex` / `__skinNrm`. One-time.
- **`BANNON_TRONVIDEO.drawInto`** (L63525): returns immediately unless
  a video is playing. Not a match cost.
- **Debris / rope instance uploads** (L63293, L66552, L27847): event
  driven or already counted under F4/F6-rank-5 ropes.

## 4. Measurements owed (exact harness / report fields)

None of these can be produced from static reading; each is named
precisely so the phone census / browser playtest can close it:

1. **`window.__ringSrc`** on the live build (set by `buildRingModel`,
   L15457) — exact `'model (N meshes / M tris)'` baked, plus a
   Performance timing around the first live frame, to pin R2's block
   in milliseconds on the owner's phone.
2. **Rapier world body count across a session** — `window.__bpw` body
   count after 10 select-screen taps + 2 rematches, to pin R1's
   growth (expected +22 bodies per `startFight`).
3. **`BANNON_PERF.report()` after a match** — `fpsMedian` /
   `worstFrameMs` / `hardStalls` with the tron redraw throttled vs
   unthrottled, to pin R3 (and `scene.census` for the traverse size
   behind R8).
4. **`window.__ERRLOG.length`** after a match, to settle R11 (0 =
   latent only; growing = live leak).
5. **A Chrome DevTools Performance trace (phone, USB) of cold load →
   menu → select taps → FIGHT → first movement**, split into parse /
   network / GLB parse / trimesh bake / frame-time buckets — the one
   trace that separates R2 from L1/L3 in wall time.
6. **BBODY on/off A/B on a procedural-attire fighter** — frame time
   with `window.SMOOTH_BODY=true` vs `false`, to pin R4 (only
   measurable on a fighter with no GLB; the default match's GLB
   fighters do not run this path).
7. **`BANNON_CLIPWORKER.stats()` after a match** — `viaWorker` vs
   `fellBackToMain` on the live build, to re-pin R6's 26% (the
   in-file 76/218 is from an earlier run).

## 5. Notes for the coordinator

- The single biggest structural surprise is R1: the file HAS the
  disposal function and its comment describes exactly the freeze the
  owner reports, but the hottest teardown path (startFight, run on
  every select tap) never calls it. The fixes lane's patches should
  be checked for a startFight-disposal patch; if absent, this is the
  top remaining fix.
- R2 and R1 interact: the first preview on the select screen pays
  the trimesh bake AND starts the orphan-body count. The select
  screen is where the owner spends his first minutes — both land
  before he ever taps FIGHT.
- R4's gate is the honest limit of this finding: it does not fire in
  the default GLB match. Do not quote it as a cause of the owner's
  <1 FPS in the default match; quote it as the cost of every
  procedural/no-model fighter state, and of the frozen-menu case.
- The in-file "~3k verts" comment for the continuous body is stale
  (v155 raised N to 28 and SUB to 7); the recomputed count is 8,638
  verts / ~17,248 tris per body. Stop quoting 3k.
- The clip-worker's in-file "76 off-thread, 218 fallbacks" is the
  only measured coverage number; re-measure it live (§4 item 7)
  before quoting it as current.
