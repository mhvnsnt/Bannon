# Theory's model upgrade — handoff (web-upgrade theory lane, 2026-11-19)

Branch: `muse/web-upgrade-theory-model` (base `muse/web-upgrade`, head `bcda83c`).
PR: https://github.com/mhvnsnt/Bannon/pull/150 (commit `dc12184`, 13 files, +924/-28, no deletions). **NO merge** — Mars reviews first.

## What this is

Theory was the ONLY one of Bannon's 34 characters with no rigged model and no
default: her 4 sources were all western-heart statics (`static-needs-rig`), so
she spawned in-game in the shared male brawler body (`WRECK_PATTERSON.glb`).
This lane gives her a rigged default — her own female body, articulating
in-ring — under Mars's model-quality hierarchy (best/most-recent model is the
default; lesser versions stay as back-of-line selectable attires).

## Which path, and why

Mars's method (2026-11-19 ~19:01) orders the paths: (1) existing modded model
of Theory, (2) parts-mix from repo sources, (3) rig + cleanup of her best
static as fallback. This lane took **path 3 (fallback rig)** — paths 1 and 2
were attempted and documented below, and neither yielded anything better than
her best static.

### Path 1 — modded model search: FAILED (no such model exists)

Three search rounds (2026-11-19 ~19:05–19:15). Theory is a Bannon-original
character ("The Goth Valet", goth cat-girl, roster candidate, not canon) — no
modded model of HER exists anywhere. Searches found only WWE Austin Theory
content (wrong character, male) and generic AI cat-girl models (Sketchfab
"Cat Girl - Anime Character Model" by VR_Avatars; itch.io "Miku the Cat Girl",
free, rigged, low-poly anime; Meshy AI outputs) — different characters, lower
quality than her 1M-vert Tripo models. La Dama Noir on Sketchfab is $12.99
(spending not authorized). Using a generic model would replace her look, not
upgrade it.

### Path 2 — parts-mix: NOT VIABLE (nothing in-repo raises her quality)

- **Tekken:** no Tekken parts in the repo (only moveset-name mentions).
- **No Mercy CAW pool:** `assets/creation/nomercy-mesh-pool-index.json` is
  data-only — 3,570 entries, 2,421 unlabeled, meshes live in
  mhvnsnt/wwe-wrestler-models, not here. Labeled non-lobby/arena entries top
  out at 50 verts (N64-era micro-fragments, e.g. "(belt over shoulder)" at
  34 verts). Grafting 50-vert fragments onto a 1M-vert model lowers quality.
  Per the models handoff: do not guess a part identity from a file id.
- **WrestleMania XIX CAW catalog:** data-only; meshes still on the ISO.
- **Creation-suite parts:** data-only catalogs (frontend lane's
  CreationSuite doc). The only part actually in-repo is Pantera's tail.
- **2K parts:** NOT in the repo yet (pending the full-pull lane's Steam
  downloads).

### Path 3 — rig + cleanup of her best static: TAKEN

## The pick: theory_attire01.glb

`assets/characters/theory/theory_attire01.glb` — chosen from the 4-attire
contact sheet, judged by eye:

- **Only one with cat ears** — matches her bio ("goth cat-girl look").
- Mars's own Tripo model (owner `marz6kdabest`); Tripo share URL
  https://studio.tripo3d.ai/3d-model/8ae9a0a4-373f-4d74-a671-3eb11ad2b393
- 22.4 MB, 1,029,232 verts, clean face, 4K PBR textures (Color/ORM/NormalGL,
  all 4096×4096 — verified via PIL).
- Attire 2 has a floor-length red cape (would rigidify into a board under a
  rigid rig — better as a later entrance attire); Attire 3 has an
  obscured/dark face and the lowest verts (992,533); Attire 4 has no cat ears.

All four statics: single fused mesh, 1 primitive, 1 material, 0.98 m measured
height, target 1.70 m, scale 1.735, meshopt-compressed GLBs with fallback
buffers. No decimation (Cain's default is 1,103,404 verts and already runs
in-game). No re-texture needed (already 4K PBR) — cleanup = rig + health
checks only. Geometry health: 0 degenerate tris, 0 unused verts, unit
normals, UVs 0–1, true T-pose (arms horizontal at ~0.75H), facing +X.

## The rig

`tools/models/rig_theory.py` (new) — adapts the models lane's
`tools/models/rig_numbered.py` (same rigid-part-assignment method, 22 Mixamo
joints): per-vertex rigid assignment via numpy instead of per-mesh, T-pose arm
segments, 50/50 boundary blend on cross-bone edges (19,441 boundary edges /
3,002,127), facing/left auto-detected from the mesh, spine fractions re-tuned
to her proportions, Workbench renders for the look-check.

Rig run (Blender 4.0.2, CPU, this VM — Blender was NOT preinstalled despite
the brief; the 4.0.2 tarball was downloaded from download.blender.org to
`~/workspace/bin/blender-4.0.2-linux-x64/`):

- Mesh health clean: 0 degenerate, 0 unused, unit normals.
- Bbox (0.1719, 0.8409, 0.9804); arm axis=Y, facing axis=X sign=+1,
  LEFT=[0,1,0]; shoulder height 0.744H, arm extent 0.429H.
- 19,619 boundary verts (50/50); 22 vertex groups, 22 Mixamo bones,
  parented, 0/20000 sampled zero-weight verts.
- Per-bone counts: Hips 39368, Spine 53734, Spine1 19147, Spine2 15965,
  Neck 130535, Head 144938, L/R Shoulder ~31–32k, L/R Arm ~19–20k,
  L/R ForeArm ~21k, L/R Hand ~6k, L/R UpLeg ~129–134k, L/R Leg ~85k,
  L/R Foot ~17.6k, **L/R ToeBase 0/5 verts** (boot toes assign to Foot;
  harmless — the bones still exist and map; same toe layout as the proven
  Numbered rigs).
- Run 1 killed: EEVEE on llvmpipe stalled on the 2M-tri mesh (sample 1/64
  for 4+ min). Run 2 crashed AFTER the rig succeeded (Workbench MATERIAL
  shading enum doesn't exist in 4.0 — `scene.display.shading.type` has no
  MATERIAL). Run 3 (Workbench SOLID + `color_type='TEXTURE'`,
  `light='STUDIO'`) completed: BLENDER_EXIT:0, EXPORTED.

Output: `assets/characters/theory/theory_attire01_rigged.glb` (Pantera
pattern: rigged builds live in the character dir) — plain export 88.8 MB,
meshopt-compressed with gltfpack v1.3 (`-cc -noq`) to **31.4 MB**.
Verified structure: 1 skin, 22 joints, JOINTS_0/WEIGHTS_0, 1,029,244 verts
(+12 from gltfpack reindexing), height 0.9804 m, EXT_meshopt_compression in
extensionsUsed AND extensionsRequired, 7/10 bufferViews meshopt-compressed.
NOTE: gltfpack output has NO fallback buffers (unlike the Tripo originals),
so the harness must exercise the real meshopt decoder path.

## LOOK-CHECK (Mars's rule — judged by eye, renders viewed)

- Rest render: still Theory — cat ears, dark locs, black lace-up top, black
  skirt over black pants, platform boots, T-pose, facing camera. Matches the
  original Attire 1.
- Pose renders (front + side): left arm swings forward + elbow bends
  (forearm across belly, correct direction), right arm swings back, left leg
  raises with the knee bending the right way (thigh forward, heel toward
  butt), spine/head twist. No tearing, no smearing, no detached limbs; the
  skirt stays with the hips while the leg bends under it. Left/right correct
  (the raised leg is her left, as scripted).
- Renders (durable): `~/workspace/bannon-upgrade-theory-renders/`
  `theory_rig_rest_front.png`, `theory_rig_pose_front.png`,
  `theory_rig_pose_side.png`.

## Wiring

`src/data/model_sources.json` is canonical (`model_sources.ts` is only types
+ import — no data change needed). Applied by
`~/workspace/theory-lane-scratch/apply_model_sources.py` (reads the measured
height from the rigged GLB itself; dump format byte-identical to the existing
file: `json.dumps(indent=2, ensure_ascii=False)`, no sort_keys, no trailing
newline):

- New source entry appended: game `western-heart`, attire
  `Attire 1 (rigged)`, rig `22-joint Mixamo-style (Blender rigid-part rig)`,
  rigged true, status `rigged`, measured height 0.9804 m, scale 1.735.
- `default_model`: the rigged GLB. `attires.ring1`: the rigged GLB, label
  `Attire 1` (AWA_POP pattern).
- Bio: NOTE updated only (PROPOSAL prefix + description untouched).
- The other 3 statics stay as back-of-line display-only sources; no
  CHAR_ALT_MODELS entries for statics (an alt is an in-ring selectable
  attire).

Generator extensions (the models lane's generators were idempotent for THEIR
data and would have skipped Theory's late default/library row):

- `tools/models/gen_model_wiring.py`: `apply_defaults` now inserts rows for
  chars with a default_model but no row, and drops the stale
  `// THEORY has no default...` comment once she has one; `apply_library`
  appends rows for model_sources with no existing row; docstring updated.
  (`apply_brick` already replaced the brick when it differed — the frontend
  lane fixed that 2026-11-19 — so no change was needed there.)
- `tools/models/patch_roster.py`: the `assert k not in e or e[k] == v`
  blocked re-running after the JSON changed; replaced with
  update-from-canonical-JSON + logging (model fields are derived data).
- `tools/harness/models_verify.cjs`: SAMPLES Theory entry → rigged default
  (`theory_attire01_rigged.glb`, rigged true, `assign` dropped — the default
  path is what must be tested, note `CPU rigid-part rig (Blender, Tripo
  source)`); header docstring updated.

## Verification

- Height: **PASS** — harness `models_verify.cjs --cases THEORY`: measured
  **1.757 m** vs target 1.70 m, ratio 1.034 (+3.4%, tolerance ±12%, NOT
  widened). Report: `~/workspace/bannon-upgrade-theory-renders/models_verify_THEORY.json`.
- Skin QA: **PASS** — `tools/model_diag/skinqa.cjs` on the rigged GLB:
  22 joints, 1,029,244 verts, p50 0, p95 0, max 0.0591 (the 50/50 boundary
  blend, expected — the p95 bar is 0.06), all 4 key bones found
  (lArm/rArm/spine/lLeg), pageerrors 0. handMoved 0 is skinqa's known script
  bug (it measures the hand after posing, so posed-vs-posed reads 0).
  Control: PERK_SPANGLED_rigged.glb still PASSES (p50/p95/max 0) after the
  skinqa fix below — no regression.
- In-game spawn: **PASS** — `tools/harness/capture_spawn.cjs` before/after
  (Theory vs BANNON, same scene). Before: bound
  `assets/models/WRECK_PATTERSON.glb` (58 bones, mapped 19) — the bug.
  After: bound `assets/characters/theory/theory_attire01_rigged.glb`
  (**22 bones**, skinned 1, meshes 1, **mapped 19**, autoRig false).
  Mapped joints: shL/shR, elL/elR, haL/haR, knL/knR, ftL/ftR, spineMid,
  chest, head. Note: the after run's bound line showed `failed:true` — the
  watchdog fired during the 31 MB GLB's parse (over 60 s of quiet under this
  VM's contention, even with PROC_STALL_MS raised); the model still bound
  late, which is exactly what the poll fix was for.
- Syntax sweep: **PASS** — coordinator's `check_inline_scripts.py`:
  BANNON_v150.html 222 inline blocks, 0 failures; BANNON_v150.src.html 214
  blocks, 0 failures. `node --check` clean on all touched .cjs files;
  `python3 -m py_compile` clean on both touched .py files.
- Gitleaks: **PASS (no new leaks)** — full-tree scan found 83 leaks, all
  pre-existing (the known leaked tokens + generic-api-key matches in the
  engine). Targeted scan of all 13 changed/added files: 0 leaks, except the
  two HTML files with 26 each — and the BASE versions of those files have
  exactly the same 26 (lines 30980–40031, none on this lane's changed lines).
  This lane's diff adds zero leaks.

## Visual proof (BANNON-ONLY — in-game frames are the proof)

All frames saved under `~/workspace/bannon-upgrade-theory-renders/`:

- BEFORE (Theory spawning as the shared male brawler body):
  `before_THEORY.png` (1280×720 full frame) + `before_THEORY.json` (bound
  facts: WRECK_PATTERSON.glb, 58 bones). The crop `before_THEORY_crop.png`
  shows the bulky male body up close.
- AFTER (Theory in her own rigged model): `after_THEORY.png` (1280×720 full
  frame) + `after_THEORY.json` (bound facts: theory_attire01_rigged.glb,
  22 bones, mapped 19). The crop `after_THEORY_crop.png` shows her slim
  goth body, cat ears, locs, platform boots.
- Side-by-side: `theory_before_after.png` — same crop region in both frames,
  labeled. The difference is unmistakable: bulky male brawler → slim goth
  cat-girl. Viewed by the lane (LOOK-CHECK passed).
- Blender rest/pose renders (supporting): `theory_rig_rest_front.png`,
  `theory_rig_pose_front.png`, `theory_rig_pose_side.png` (same dir).

## Files changed

- `assets/characters/theory/theory_attire01_rigged.glb` (new, 31.4 MB)
- `src/data/model_sources.json` (Theory only)
- `roster.json`, `src/data/roster.json` (Theory model fields, via patch_roster.py)
- `BANNON_v150.html`, `BANNON_v150.src.html` (generated wiring: defaults row,
  library row, brick refresh — via gen_model_wiring.py)
- `tools/models/rig_theory.py` (new — the rig script)
- `tools/models/gen_model_wiring.py` (late-row extensions)
- `tools/models/patch_roster.py` (update-from-canonical)
- `tools/harness/capture_spawn.cjs` (new — spawn+screenshot harness)
- `tools/harness/models_verify.cjs` (SAMPLES Theory entry + slow-VM watchdog
  tuning — see Failures)
- `tools/model_diag/skinqa.cjs` (quantized-weights fix — see Failures)
- `docs/handoff/web-upgrade-theory-model.md` (this file)

## Provenance

Every part of the delivered model comes from Theory's own Attire 1 Tripo
model (Mars's, owner `marz6kdabest`) — no external model, no other game's
parts, no invented features. The rig is a new 22-joint Mixamo-style armature
built in Blender by the rigid-part method; the mesh, textures, and look are
unchanged from her original.

## Failures / caveats

- Path 1 (modded model) and Path 2 (parts-mix) both failed — see above.
- Blender was not installed despite the brief; downloaded 4.0.2 (277 MB)
  from download.blender.org. EEVEE is unusable on this VM's llvmpipe for a
  2M-tri mesh; Workbench renders used instead.
- The first sparse checkout of this clone died after ~61 min / 1.5 GB with
  `fatal: early EOF / fetch-pack: invalid index-pack output` (network drop);
  recovered by re-running in stages (small code paths first, then asset
  dirs) — git reuses already-fetched objects.
- ToeBase bones carry ~0 verts (boot toes assign to Foot) — same as the
  proven Numbered rigs; bones still exist and map.
- The rigged GLB's meshopt output has no fallback buffers — the decoder path
  must be exercised (see Verification).
- **skinqa false FAIL, diagnosed + fixed (2026-11-19 ~20:40 EST):** the first
  skinqa run on the rigged GLB reported p50=81.7, p95=103.4 — vertices flying
  ~100x the model's height. Diagnosis (probe script, since deleted): the rig
  was fine — gltfpack quantizes WEIGHTS_0 to NORMALIZED UBYTE, and three.js
  r128 does not denormalize on CPU read, so skinqa's `getX()` returned raw
  255s and multiplied every bone matrix by 255. Proof: the dominant-bone
  histogram matched Blender's per-bone counts exactly, bind matrices were
  identity, all inverse determinants were 1. The GLB is spec-valid (UBYTE +
  normalized=true, same as Cain's Tripo default) and the engine already
  denormalizes the same way (`swK` in BANNON_v150.html). Fix: skinqa.cjs now
  denormalizes weights by the type max when `normalized` is set (mirrors the
  engine). After the fix: Theory PASS (p95 0, max 0.0591), Perk still PASS.
  Known gap left in skinqa: positions are NOT denormalized yet — a model with
  KHR-quantized positions would mis-measure the same way (none sampled today).
  Note: gltfpack `-c` and `-cc` both quantize weights to ubyte; there is no
  flag to keep them float. The shipped file is the `-cc -noq` build (31.4 MB).
  skinqa was run via a temp copy with `executablePath: BANNON_CHROMIUM`
  (Playwright 1.55 expects chromium-1181; only chromium-1255 is installed
  here) — the temp copy differed from the committed file ONLY in that launch
  line, and was deleted after use.
- **Watchdog misfire on slow parses, fixed in both harnesses (2026-11-19
  ~20:55 EST):** the before-capture's second run failed with
  `_modelFailed=true` on WRECK_PATTERSON (which had bound fine in run 1).
  Root cause: the engine's proc watchdog fires `_modelFailed` after 9s with
  no bytes, but GLTFLoader parsing reports no progress events — at load
  average ~20 the parse takes far longer than 9s and the watchdog misfires
  (the engine's own comment documents a 12.6s parse tripping it). Fix, in
  `capture_spawn.cjs` and `models_verify.cjs`: set `window.PROC_STALL_MS =
  60000` + `window.PROC_CEILING_MS = 180000` before the fight (the engine's
  own tuning knobs, read when the watchdog arms), and stop breaking the bind
  poll early on `failed` alone — a model that arrives late still binds, and a
  bound URL is proof the load succeeded (a stale `_modelFailed` flag with a
  bound model is a watchdog artifact, not a load failure). Also fixed in
  `capture_spawn.cjs`: the screenshot timeout raised to 180s (run 1's shot
  timed out at Playwright's 30s default under SwiftShader load) and the JSON
  sidecar is now written before the screenshot so the bound facts survive a
  screenshot timeout.
