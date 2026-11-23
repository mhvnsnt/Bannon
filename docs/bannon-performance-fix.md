# Bannon — performance fix: why the phone game runs at <1 FPS and takes ~5 minutes to move

Date: 2026-11-23. Owner playtest 2026-11-23 ~07:49 EST (live build, phone PWA):
loads ~5 min before he can move, <2 FPS, often <1 FPS, hitting 0 FPS.
Unacceptable. Needs best camera quality that still moves fast, cleaned up +
optimized for PWA/phone.

Live build measured: http://132.145.194.139/bannon/BANNON_v150.html,
5,614,597 B, sha256 cb20104b…, Last-Modified 2026-11-22 16:49:46 GMT.
Baseline: Wave 5 phone_play census 2026-11-22 — 617,185 tris / 77 skinned.
Phone budget: ~150k tris / skinned = wrestlers + ref / <60 shader programs.

Lanes: A load/startup (`lane-a-load.md`), B geometry/render
(`lane-b-geometry.md`), C runtime/PWA (`lane-c-runtime.md`), all under
`~/workspace/bannon-performance-fix/`. Builds on
`bannon-fans-implementation-plan.md` (5 fan steps, owner-approved) and
`bannon-617k-tris-plan.md` — nothing re-measured from scratch.
Labels: **measured** (counted from a file / the live code), **stated**
(prose in a handoff doc, no file behind it), **arithmetic** (calculation
from measured rates).

## 0. The headline — it is not one thing, and triangles are not the killer

Two separate failures stack:

1. **First input takes ~5 minutes** because the boot path fetches and
   parses far more than the match needs, in the wrong order, with a bug
   that throws away finished work (Lane A).
2. **Once running it is <1–2 FPS** because the frame is dominated by
   GPU fill-rate / fragment shading, not triangle count and not game
   logic (Lanes B + C). The live file's own notes: idle 373 ms/frame
   (2.7 FPS), after one punch 1,150 ms/frame (<1 FPS); all game logic
   <30 ms; 95.6% of wall time inside the GPU driver. At the lowest
   quality tier (POTATO) it was **still 1.4 FPS with only 176,000 drawn
   triangles** — so cutting triangles alone cannot fix this.

Corrections to numbers quoted before (stop quoting the old ones):
- **Shader programs: 75 is NOT verified in the live file.** Hosted
  census said 75; the live file itself measures **28 → 43 programs over
  30 s of play** (+15 mid-match, each a 50–500 ms main-thread compile
  stall on mobile). Budget is still <60.
- **Crowd ~110 tris/fan is WRONG.** FIX 3 **is** present in the live
  build (constants verified, byte-identical across live/sim/animlive),
  touch phones do default to low (1,500 fans) — but computed with the
  live THREE r128 library the rate is **~136 tris/fan**, so the
  touch-default crowd is **203,355 tris**, not 165,000. Method validated:
  same math on old geometry reproduces the old harness numbers
  (340,295 vs 340,294).
- **Ring kit 323k is dead.** Rendered ring kit is **119,360 tris / 52
  skinned** after the loader strips GI/low meshes. 323k was a file total
  counting unplaced variants.
- **617k now mostly reconciles:** ring 119,360 + Raw arena 233,531 +
  crowd 203,355 = 556,246 / 75 skinned; remainder **60,939 tris / 2
  skinned unattributed**. Locomotive's 61,277-tri body **cannot** have
  been in the Wave 5 frame (with it the total would be 635,523 / 96).
  Only a fresh phone_play census settles the remainder.

## 1. Measured causes, ranked

### Load / first input (Lane A)

| # | Cause | Numbers (measured) |
|---|---|---|
| L1 | **Duplicate GLB requests + stale-load guard discards the good parse.** `loadFighterModel` requests the same URL TWICE at the identical millisecond; each request bumps `_modelReqId` and the guard throws away the finished parse of the earlier request. First successful bind at **62.9 s** (in-file measurement). | 62.9 s to first bind; duplicate requests at identical ms |
| L2 | **Roster preload: 105 GLBs / 1,023.6 MB serial-parsed on the main thread**, starting 3 s after load, one at a time with 500 ms gaps, while on the menu. Each is a full download + GLTFLoader parse + clone + GPU upload. A 33 MB GLB parse is a multi-second main-thread block on a phone. | 1,023.6 MB / 105 files; ~33 MB max single |
| L3 | **5.6 MB single-file HTML: parse + execute dominates.** 4.97 MB inline JS in 274 blocks + 23 parser-blocking vendor scripts, no async/defer, no code splitting. Engine ready 3,966 ms but `DOMContentLoaded` 26,435 ms (in-file harness) — ~22.5 s staring at nothing. | 5,614,597 B; 4,972,821 B inline JS; 26,435 ms vs 3,966 ms |
| L4 | **Match-start pile-up in `startFight()`.** Both fighters rebuilt from scratch, GLBs re-requested, `renderer.compile()` at the bell + watchers at 300/900/2000/4000 ms, clip warm fetches fire (240 fetches / 30 s of play; 71.1 MB clip corpus; ~4 s per clip serial in harness). Heaviest work lands at the exact moment he taps FIGHT. | 240 fetches / 30 s; 71.1 MB clips |
| L5 | **No compression where it matters.** HTML gzips (5.6 MB → 2.09 MB) but `.js`/`.json` do not (three.min.js 603,445 B gzipped or not; roster_movesets.json 2,075,928 B either way). ~2.8 MB of JSON fetched eagerly at script evaluation. GLBs are raw float32 geometry (meshopt decoder registered but files not meshopt-compressed; VIPER measured 5.63 → 1.11 MB, −80%, when compressed). No KTX2/Basis textures. | 2.80 MB eager JSON; 0 gzip on js/json; 4.48 GB deployed |
| L6 | **No caching / no PWA.** No service worker (sw.js 404, service-worker.js 404). The `<link rel="manifest">` points at a deploy inventory (3,861 files, 4.48 GB) with no name/start_url/display — not a Web App Manifest, not installable. No Cache-Control headers; the 5.6 MB engine is revalidated and re-parsed on every load. OTA updater only runs inside the Android app, not on web. | 0 SW; 0 cache headers |

### Frame rate (Lanes B + C)

| # | Cause | Numbers (measured) |
|---|---|---|
| F1 | **Full per-fragment PBR on ~815 MeshStandardMaterial instances, and the tier system never touches the shader.** The LOW/POTATO Lambert swap (`applyMaterialTier`) refuses any material carrying metalness/roughness/normal/AO/env maps — nearly every arena and ring material. At POTATO: still 1.4 FPS, 853 meshes, 815 Standard materials, 8 lit lights, 176k drawn tris. | 815 Standard materials; POTATO 1.4 FPS at 176k drawn tris |
| F2 | **Pixels first: phone starts at FULL tier** (pixel ratio 2.0, bloom on) and only steps down after seconds of bad frames. Composer renders up to 2.5× linear = 6.25× screen pixels, 5 post passes, bloom = luminosity + 5 mip blurs ×2 + composite. File's own measurement: FULL → POTATO is 82% fewer post-process pixels and **6.7× frame rate**. | 412×915 @ pr 2.0 ≈ 1.51M px/frame vs 377k at pr 1.0; ~6–8 post programs |
| F3 | **16 forward lights, every light evaluated for every fragment of every lit material.** Plus one 2048² PCFSoft shadow pass over ~449 casters — `castShadow=true` is set on every mesh of every loaded GLB by six loader bricks, and several bricks also set `frustumCulled=false` on every loaded mesh (drawn even off-screen). | 16 lights; 449 casters; 2048² PCFSoft, autoUpdate every frame |
| F4 | **Crowd: 203,355 tris (33% of census) + full instance-buffer re-upload every frame.** `update()` rewrites bob for all 1,500 fans and sets `needsUpdate` on every visible InstancedMesh every frame (~570 KB/frame upload at low). | 203,355 tris; 32 draw calls; ~570 KB/frame upload |
| F5 | **Raw arena: 233,531 tris (38% of census), 291 meshes, 23 visible skinned** — biggest group; every mesh carries its own Standard material. | 233,531 tris; shell 162,604 + floor 78,380 − 7,453 hidden fixtures |
| F6 | **Ring kit: 119,360 tris, 52 skinned meshes with 52 separate skeletons** updated per frame. Ropes 48,768 + barricade 48,448 = 81.5% of the ring; 12 rope spans × 25 bones re-posed per frame. | 119,360 tris; 52 skeletons; 300 rope bones/frame |
| F7 | **Fighters: 2K bodies heavy and multi-mesh.** Locomotive 61,277 tris / 20 skinned part meshes (M_Teeth 7,898 + M_Head 7,652 = 15,550). KOBRA is the model citizen: 18,000 / 1 mesh. | 61,277 / 20 vs 18,000 / 1 |
| F8 | **Per-frame CPU multipliers (small vs GPU, but real):** loop substeps at <10 FPS (systems run twice per rendered frame); Rapier fixed 1/120 s step up to 5 world steps per call → up to 10/frame when slow; `SIM_PACE = 1.8` (sim runs 80% faster than wall clock); 28-joint spring-body solve + 3-pass relaxation per fighter per update. | up to 10 physics steps/frame; SIM_PACE 1.8 |

### What is NOT a cause (measured, do not chase)
- **Game logic:** <30 ms total per frame. Not the freeze.
- **Crowd animation:** instanced bob, ~350 float writes/frame, KayKit 8 mixers/frame round-robin. Cheap; not a cause.
- **Animation mixers:** only 1 mixer in the whole engine file (fighters are procedural, not clip-driven). Not a cause.
- **Input code:** controls bound early at boot; taps call attack directly; no polling loop. Buttons feel dead because a tap's visible result cannot appear until the next frame (~1 s away at <1 FPS), and because of two fight-system bugs (see §4) — not because input is slow.
- **Camera framing:** one camera, no split-screen, no render-to-texture. FOV punch is trivial. The cost is the whole arena/stage/crowd being in frame at 16 lights × PBR, not the camera.

## 2. The ordered fix list (by FPS/load impact)

Order: fix the load bugs first (minutes → seconds), then the fragment-shading
killer, then pixels, then geometry. Pixels first, lights second, shadows
third, triangles last — the file's own numbers prove triangles alone cannot
fix this.

### P0 — load blockers (the ~5 minutes)

**P0-1. Fix the duplicate GLB request bug — 62.9 s → seconds.**
- Change: dedupe in-flight GLB URLs per side in `loadFighterModel` /
  `applyCharModels` (the in-flight guard exists but two call paths race
  it at the identical millisecond). One request per URL per side; the
  finished parse is never discarded by a later request id.
- Lands in: engine file (`BANNON_v150.html` + `.src.html`) — see §3 for
  the landing route for engine-embedded fixes.
- Verify: in-file boot log / `BANNON_LOAD_GATE.stats()` — first bind
  <10 s on the VM harness, then `?boottime` on the owner's phone.

**P0-2. Kill the roster preload — 1,023.6 MB background parse → 0.**
- Change: `preloadRoster()` (3 s after load) must NOT queue all 105
  `CHAR_MODEL_DEFAULTS` URLs. Preload at most the menu pair + the two
  fighters of the next match; everything else loads on pick only. Keep
  the parse cache (a cached URL binds in milliseconds — the one thing
  already working).
- Lands in: engine file (same route as P0-1).
- Verify: network log during 60 s on the menu — 0 roster GLBs fetched
  before a pick; menu stays responsive.

**P0-3. Fix the `cheapMaterials` exemption — the FPS killer.**
- Change: extend `BANNON_PERF` `applyMaterialTier` (~line 55100) so the
  LOW/POTATO Lambert swap applies to map-carrying non-fighter materials
  too: keep `map`, drop normal/roughness/metalness/AO/env maps instead
  of refusing the swap. Fighters stay PBR. This is the one fix that
  moves the POTATO measurement (1.4 FPS at 176k tris) — nothing else
  in the tier system touches the shader.
- Lands in: engine file (same route as P0-1).
- Verify: `BANNON_PERF.report()` on the phone at settled POTATO —
  non-fighter Standard materials → ~0; FPS at POTATO before/after.

**P0-4. Start phones at LOW/MEDIUM tier, never FULL.**
- Change: `guessTier()` must return LOW (or MEDIUM at most) for
  `(pointer: coarse)` / touch devices at first frame — pixel ratio
  ≤1.25, bloom off, cheapMaterials on — and only climb after FPS holds
  >48 for 6 windows. Phones already open at POTATO by the tier table
  in one code path; verify the composer pixel ratio actually settles
  at 1.0 on the real phone (`window.__composer.__pr`) — a previous
  bypass made the tier say POTATO while the composer kept FULL's ratio
  ("it says POTATO and it still freezes").
- Lands in: engine file (same route as P0-1).
- Verify: `?perf` HUD on the owner's phone — tier, composer ratio,
  FPS in the first 30 s (target: no FULL-tier frames on touch).

**P0-5. Enable gzip/Brotli for `.js`/`.json` + Cache-Control on the host.**
- Change: nginx on the VM — gzip (or Brotli) for `.js` and `.json`,
  long Cache-Control for versioned assets, ETag revalidation for the
  engine. Measured waste: three.min.js 603 KB, roster_movesets.json
  2.08 MB, move-clip-linkage.json 3.5 MB — all full-price today.
- Lands in: VM nginx config — NOT part of the merge job; needs the
  deploy/VM lane.
- Verify: curl with `Accept-Encoding: gzip` — `.js`/`.json` return
  compressed; repeat-visit load reuses cache.

### P1 — geometry + pixels (the frame rate)

**P1-6. Far-fan impostors + crowd bob throttle — crowd 203,355 → ~56,550.**
- Change: far fans (r > 16 m) to 2-tri billboards (fans-plan arithmetic:
  low goes 203,355 → ~56,550); only set `needsUpdate` when bob
  actually changed, or throttle bob to 30 Hz. Keep near fans
  articulated (arms, signs, phones) and the 32 KayKit front-row.
- **The 150k budget is unreachable without this:** without impostors
  the crowd alone is 203k at touch-low. Do not promise 150k from FIX 3
  + decimation alone.
- Lands in: `BANNON_CROWD_2K` brick (live lines 71085–72110), both HTML
  files byte-identical — via the §3 engine-fix route.
- Verify: standalone crowd harness (`crowd.tris` per quality) + fresh
  phone_play census crowd group + wide-shot look-check (impostors must
  not read as flat cards; bowl must not look empty).

**P1-7. Barricade + ropes simplify — ring 119,360 → ~40k.**
- Change: `optimize_gltf --mode=simplify` — `barricade_modern_led`
  48,448 → ~8,000 (static, 0 skinned — the safest big cut in the game);
  rope 4,064/span → ~1,000/span (12 spans → ~12k). Re-run
  `tools/harness/ring_2k_truth.cjs` after (Rapier colliders bake from
  the meshes).
- Lands in: `assets/reference/wwe2k26/glb/arena/barricade_modern_led.glb`,
  `rope.glb` — binary GLBs: browser upload (proven, 25 MB/file limit)
  to the branch, or the merge job runs the tool on the VM. Do NOT push
  through the connector (binary, ~2 MB/call cap).
- Verify: fresh census ring group + live-frame look-check (LED apron /
  mat after rope decimation).

**P1-8. Arena shell + floor simplify — 233,531 → ~30k, 0 skinned.**
- Change: `optimize_gltf --mode=simplify` on
  `arstadium00029.glb` + `arfloor00062.glb` (bake the 23 visible skinned
  pieces static first, or let simplify carry JOINTS_0/WEIGHTS_0).
  Target: shell → ~20k, floor → ~10k. Look-check from the fight
  camera; ceiling/fence are above/behind it.
- Lands in: `assets/reference/wwe2k19/glb/arenas/` — same binary route
  as P1-7.
- Verify: fresh census arena group + live-frame look-check.

**P1-9. Fighters decimate — Locomotive 61,277 → 18,000.**
- Change: `tools/assets/decimate_rigs.cjs --target 18000` on the
  Locomotive attires actually used; cap teeth/head detail first
  (M_Teeth 7,898 + M_Head 7,652 = 15,550). Target: fighters + ref
  ≤ 54k tris total (18k each). KOBRA at 18,000 / 1 mesh is the proof
  the target works.
- Lands in: `assets/models/2k26/locomotive/*.glb` — same binary route
  as P1-7. Skin QA gate before/after (tool restores from backup on
  regression).
- Verify: fresh census fighters list + in-game look-check (attacks must
  still read correctly on the decimated body).

**P1-10. Shadow + caster cleanup — 449 casters → fighters + ring only.**
- Change: remove `frustumCulled=false` from the GLB loader traverses
  (meshes drawn even off-screen today); set `castShadow=true` only on
  fighters + ring, never on every loaded mesh; shadow 2048² PCFSoft →
  1024² plain PCF, or off entirely on phones (POTATO already does off
  — keep it off, do not re-enable for "quality").
- Lands in: engine file (same route as P0-1).
- Verify: `BANNON_PERF.report()` — caster count, shadow pass time;
  fresh census.

**P1-11. Move compile + clip warm off the bell; defer eager JSONs.**
- Change: `renderer.compile()` during the loading screen / entrance,
  not at the bell; warm only the clips for the two fighters in the
  match, not the 71 MB corpus (fetch clips lazily per move with the
  cache); defer `roster_movesets.json` (2.08 MB) and the `mdickie_*` /
  `move_*` tables (~0.7 MB) to first open of the moveset editor /
  move browser.
- Lands in: engine file (same route as P0-1).
- Verify: fetches in first 30 s of play before/after (240 → target
  <40); bell-to-first-input time.

### P2 — PWA + assets + cleanup

**P2-12. Real PWA: service worker + real manifest.**
- Change: add `sw.js` (precache engine shell + vendor scripts +
  the two fighters; cache-first for GLBs/clips with versioning),
  register it from the engine, and replace the deploy-inventory
  `manifest.json` link with a real Web App Manifest (name, short_name,
  start_url, display, icons — the icon files already exist and return
  200). Repeat visits then skip re-download + re-parse of the shell.
- Lands in: new text files (connector-pushable) + engine registration
  patch (§3 route).
- Verify: repeat-visit load time before/after; "Add to Home Screen"
  install prompt on Android; offline shell loads.

**P2-13. Texture + GLB compression (WebP + meshopt).**
- Change: `optimize_gltf --mode=texture --max=1024` on shipped GLBs
  (WebP via sharp, geometry untouched, safe on rigs; verify by
  re-read); meshopt-compress character GLBs for real (decoder already
  registered; VIPER precedent 5.63 → 1.11 MB, −80%). KTX2 is NOT
  wired — do not promise it (needs KTX2Loader + Basis transcoder
  vendored).
- Lands in: same binary route as P1-7.
- Verify: `--gate` / `--report` on the tool; fresh census programs
  <60; no geometry change (re-read verify).

**P2-14. Split / defer non-boot JS (bigger job — do after P0/P1).**
- Change: menu management (340 KB), AI (133 KB), God Within (174 KB),
  creation suite / director / anim browser do not need to parse before
  the menu paints. Deferring half the inline JS cuts the 26 s
  `DOMContentLoaded` substantially. This is a restructure, not a patch
  — schedule it after P0–P1 land and are measured.
- Lands in: engine restructure — merge-job route, own PR.
- Verify: `DOMContentLoaded` before/after on the VM harness.

**P2-15. Camera: keep the broadcast look, cheapest settings.**
- Pixel ratio 1.0 on phones (renderer AND composer — do not let the
  tier climb above 1.0 until FPS holds >48 for 6 windows, then 1.25
  max). Shadows OFF on phones, permanently. Bloom OFF on phones,
  permanently. **Keep the broadcast-grade pass** (one fullscreen shader
  — cheap, and it IS the WWE/UFC look). Keep antialias as-is for now
  (cannot change without re-creating the renderer; at pr 1.0 the MSAA
  cost drops with the pixel count). Far plane 100 → 40 (stage at 12 m,
  crowd at 18 m still in frame — the win is the culling fix, not the
  far plane; say so honestly). Drop only the two far crowd bands on
  phones if still slow — never the near bands or the KayKit front row.
- Lands in: engine file (§3 route) + P1-6/P1-10.
- Verify: `?perf` HUD — FPS at settled POTATO/LOW; look-check that the
  palette survives (grade + folded ambient keep it).

### Cross-references — NOT this lane (do not duplicate)
- **Fight/playability bugs** (separate lane owns them): grapple
  watchdog sits after the grapple early-return, so a grapple has no
  automatic escape — delivery only through the zone button at stage
  ≥ 2 (matches owner stuck in spine buster); action buttons have no
  `touchcancel` handler, so block can stick on; `SIM_PACE = 1.8`
  (sim runs 80% faster than wall clock, doubles down at low FPS and
  feeds the floaty puppet feel); movement gated on the bell
  (`readPlayerInput` only `if (_combat)`). Fixing FPS will make these
  *feel* less dead, but the grapple-delivery bug is a fight-system bug,
  not a frame-time bug.
- **2K26-first rule (owner, AGENTS.md):** the real 2K26 animation for
  every move is the base layer; owner mechanics layer on top. Perf
  fixes must not replace base 2K26 animations with stand-ins and must
  not break the anim-live path (27 mod moves, CDG2).

## 3. What lands via the merge job vs what needs the phone census

### Via the merge job (VM runner oracle-bannon — the route already proven)
The merge job merges main in, resolves per the owner's rules, rebuilds
the engine on the merged tree (append + anim-live splice), runs tests +
integrity, pushes; owner clicks Merge once; deploy-vm auto-deploys on
push to main. What goes through it:
- **Engine-embedded fixes (P0-1, P0-2, P0-3, P0-4, P1-10, P1-11,
  P2-15):** these are edits inside `BANNON_v150.html`. The engine file
  itself (5.6–8.6 MB) cannot go through the connector, and the merge
  job REBUILDS the engine from the merged tree — so these fixes must be
  authored first as **patch files / fix bricks** (text, connector-pushable)
  that the merge job applies before the rebuild. **That authoring is the
  next step and is NOT done in this record.** Do not hand-edit the live
  engine and call it landed.
- **Crowd brick fix (P1-6):** same patch route (brick lives in the
  engine file, both HTML files byte-identical).
- **Reconciled docs / anim-live kit / pick lists:** already prepared
  (Buckets A/B/C lane).
- **Decimated GLBs (P1-7, P1-8, P1-9, P2-13):** binary — browser upload
  (proven, 25 MB/file) to the branch, OR the merge job runs
  `optimize_gltf` / `decimate_rigs` on the VM itself. Decide in the
  merge lane; do not push binaries through the connector.

### NOT via the merge job
- **nginx gzip + Cache-Control (P0-5):** VM config change. Deploy/VM
  lane. Not a repo merge.
- **PWA service worker registration:** SW file is connector-pushable,
  but registration + manifest swap need the engine patch route (§3
  above) and a live-host check (SW only works over the live origin).

### Verification — nothing is "done" without these (phone census owns them)
1. **Fresh `phone_play` census on the VM** — the one measurement that
   closes everything: `node tools/harness/phone_play.cjs --out <dir>
   --url http://132.145.194.139/bannon/BANNON_v150.html`, read
   `report.json`: total tris, skinned count, `census.groups` (top 25),
   `census.heaviest` (top 20 meshes with names), `renderer.programs`,
   draws/frame median/p90, fighters list, fan count + quality, stick
   control time, attacks landing, page errors. **Cannot run from this
   sandbox** (no checkout, no Playwright/Chromium against the live
   host, no phone). Settles: the 60,939-tri / 2-skinned remainder,
   which fighters were in the frame, the real program count, whether
   the tiers stepped down.
2. **Owner's phone, `?boottime` + `?perf`:** copy
   `BANNON_BOOT.report()`, `BANNON_LOAD_GATE.stats()`,
   `BANNON_PREWARM.stats()`, `BANNON_PERF.report()` (fpsNow /
   fpsMedian / fpsWorst / tier / hardStalls / worstFrameMs / scene
   census). Settles real-phone first-bind, composer ratio settling at
   1.0, and FPS at settled POTATO/LOW.
3. **Look-checks on the live phone after every cut:** empty seats at
   low crowd, impostor flatness on the wide shot, decimated barricade /
   arena shell from the fight camera, LED apron / mat after rope
   decimation, attacks reading correctly on decimated bodies. A census
   cannot pass these.
4. **Targets (all must be met together):** first input <30 s (from
   ~5 min); sustained FPS ≥30 at settled LOW/POTATO on the phone;
   census total ≈ 154k (fighters+ref 54k + ring 40k + arena 30k +
   crowd 30k with impostors — at budget, no slack; without impostors
   the crowd alone is 203k, so 150k is unreachable by decimation
   alone); programs <60; repeat-visit load uses cache (SW).

## 4. Budget check (measured numbers, updated)

| Group | Now (measured) | Target | Fix |
|---|---|---|---|
| Crowd (touch-low) | 203,355 | ~56,550 (impostors) | P1-6 |
| Raw arena | 233,531 | ~30k, 0 skinned | P1-8 |
| Ring kit | 119,360 | ~40k | P1-7 |
| Fighters + ref | ~79,277 if both loaded (Locomotive 61,277 + KOBRA 18,000) | ≤54k (18k each) | P1-9 |
| Unattributed remainder | 60,939 / 2 skinned | settled by fresh census | §3 verification |
| **Total (census)** | **617,185 (Wave 5)** | **≈154k** | P0–P1 + census |
| Programs | 28 → 43 in-file (hosted census 75, unverified in live file) | <60 | P0-3, P1-10, P2-13 |
| First input | ~5 min (owner) / 62.9 s first bind (in-file) | <30 s | P0-1, P0-2, P0-4, P0-5 |
| FPS (phone) | <1–2, hitting 0 | ≥30 sustained at LOW/POTATO | P0-3, P0-4, P1-6–P1-11, P2-15 |
