# Bannon — ring kit plan: get the placed ring to ≤40k tris

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357, 2026-11-22)
- Date: 2026-11-22
- Method: GitHub read tools only (`get_file_contents`, `search_code`). No local clone, no `phone_play` run, no code changes.
- Companion: `~/workspace/bannon-tris-file-table.md` (Step 1, per-GLB table) and `~/workspace/bannon-crowd-plan.md` (crowd).
- Headline: **the placed ring, on the only numbers the repo can prove, is 120,080 tris / 135 meshes (default, index-borrowed). Rope + barricade are 97,216 of that (81%). Decimating just those two to the targets below brings the placed ring to ~35.7k tris — under 40k — before touching anything else. But the 120,080 itself is borrowed from the wrong GLB set (see §0), and no per-mesh split exists for either big file, so the first step is a per-mesh dump of the reference set, not a decimation run.**

## 0. The number this plan is built on — and why it is provisional

- Wave 5 (`docs/HANDOFF_CURRENT_WORK.md`): census 617,185 tris / 77 skinned, up from 68,576 / 2. Stated sources: ring kit 323k, Raw arena 233k + 23 skinned, crowd 198k. Those three sum to 754,000 — already over the 617,185 total. See Step 1, flags R1–R4. **The 323k ring-kit figure is stated-only and unreconciled.**
- Placed ring, default (LED apron, LED posts, modern barricade), from `assets/models/2k26/index.json` × placement in `tools/ring/BANNON_RING_2K.html`: **120,080 tris / 135 meshes** (Step 1 §2a). Fabric + classic variant: 140,004 / 127.
- **The brick does not load the index files.** `tools/ring/BANNON_RING_2K.html`, `GLB_DIR = 'assets/reference/wwe2k26/glb/arena/'`, 17 GLBs, ~30 MB, textured, converted 2026-11-20. The index covers the re-converted, untextured set in `assets/models/2k26/` (2026-11-21, gate 119/119 PASS, `assets/models/2k26/README.md`). No README and no tris manifest exists for the reference set — `assets/reference/wwe2k26/glb/arena/README.md` and `assets/reference/wwe2k26/README.md` do not exist (get_file_contents: file does not exist).
- Textures should not change triangle counts if the geometry comes from the same `.mcd` sources, but that is an inference, not a measurement. **Do not treat 120,080 as the reference set's placed total until a manifest is produced for it.**
- Placed totals in this plan are file-total × placement, **before** the brick's `dress()` removals (§1.3). Rendered tris will be lower by an unknown amount.

## 1. Which ring GLBs the brick actually loads, places, and never places

Brick: `tools/ring/BANNON_RING_2K.html` (44,487 bytes at head). `ensureKit()` loads **all 17 stems in `GLBS`** before `buildKit()` runs, so all 17 are downloaded even though only the default variants are placed. `ESSENTIAL` (12 stems) must load or the brick stays procedural.

### 1a. GLBS table — load, placement, index tri counts

Tri counts below are from `assets/models/2k26/index.json` (re-converted set, `__bakedfile01` files), **not** from the reference set the brick loads. Where the index has no matching file, the count is UNKNOWN — do not substitute the nearest file.

| Stem (brick) | Reference file | Index file (if any) | File tris | Meshes | Placed (default) | Placed tris |
|---|---|---|---|---|---|---|
| `ring_mat` | `ring_mat.glb` | `ring_mat__bakedfile01.glb` | 464 | 2 | ×1 as-is | 464 |
| `apron01` | `apron01.glb` | `apron01__bakedfile01.glb` | 3,648 | 2 | ×4 if fabric variant | 14,592 if fabric, 0 if LED |
| `apron01_sd2024` | `apron01_sd2024.glb` | **none in index** | UNKNOWN | UNKNOWN | ×4 if fabric_sd variant | UNKNOWN |
| `corner_post` | `corner_post.glb` | `corner_post__bakedfile01.glb` | 2,728 | 1 | ×4 if classic variant | 10,912 if classic, 0 if LED |
| `led_corner_post` | `led_corner_post.glb` | `led_corner_post__bakedfile01.glb` | 3,852 | 4 | ×1 as-is (all 4 posts in one GLB) | 3,852 |
| `turnbuckle` | `turnbuckle.glb` | `turnbuckle__bakedfile01.glb` | 842 | 1 | ×12 (4 corners × 3 heights) | 10,104 |
| `turnbuckle_cover` | `turnbuckle_cover.glb` | `turnbuckle_cover__bakedfile01.glb` | 346 | 1 | ×12 | 4,152 |
| `rope` | `rope.glb` | `rope__bakedfile01.glb` | 4,064 | 2 | ×12 (4 sides × 3 heights) | 48,768 |
| `barricade_modern_led` | `barricade_modern_led.glb` | `barricade_modern_led__bakedfile01.glb` | 48,448 | 24 | ×1 as-is (full ring in one file) | 48,448 |
| `barricade_full_a` | `barricade_full_a.glb` | `barricade_modern_led_full_a__bakedfile01.glb` | **38** | 1 | ×1 if full_a variant | 38 if selected |
| `barricade_full_b` | `barricade_full_b.glb` | `barricade_modern_led_full_b__bakedfile01.glb` | **40** | 1 | ×1 if full_b variant | 40 if selected |
| `arena_chair` | `arena_chair.glb` | `arena_chair__bakedfile01.glb` | 352 | 4 | **never placed by this brick** | 0 |
| `stadium_chair` | `stadium_chair.glb` | `stadium_chair__bakedfile01.glb` | 152 | 3 | **never placed by this brick** | 0 |
| `floor` | `floor.glb` | `floor__bakedfile01.glb` | 1,197 | 15 | ×1 as-is | 1,197 |
| `floor_mattress` | `floor_mattress.glb` | `floor_mattress__bakedfile01.glb` | 1,003 | 22 | ×1 as-is | 1,003 |
| `titantron` | `titantron.glb` | `titantron__bakedfile01.glb` | 364 | 4 | ×1 as-is | 364 |
| `led_apron` | `led_apron.glb` | `led_apron__bakedfile01.glb` | 432 | 4 | ×4 (default apron) | 1,728 |
| **Default placed total** | | | | | | **120,080 tris / 135 meshes** |

Placement code (all in the brick): `buildPosts()` (LED: one GLB; classic: 4 rotations of the single post), `buildBarricade()` (one variant GLB, full ring), `buildAprons()` (LED: 4 rotations; fabric: 4 placements at (0,0,±2.97)/(±2.97,0,0)), `buildTurnbuckles()` (12+12), `buildRopes()` (12 spans), `buildKit()` adds mat/floor/mattress/titantron as-is to `kitGroup` at y=−1.067, ropes/turnbuckles to `ropeGroup` at y=0.

### 1b. Variants loaded but never placed by default

- **Fabric apron** (`apron01`, 3,648/file): selecting it costs 14,592 placed vs 1,728 for LED (+12,864). **SmackDown fabric** (`apron01_sd2024`): no tri count in the index at all — do not assume 3,648. The doc `docs/2K26-RING.md` notes the bf03 apron twin has different geometry from bf01 at the same vertex/index counts and was not look-checked; only bf01 ships.
- **Classic posts** (`corner_post`, 2,728/file): selecting them costs 10,912 placed vs 3,852 for LED (+7,060). LED posts are the cheaper default despite the higher per-file count.
- **Barricade full_a / full_b (38 / 40 tris, 1 mesh each): these are NOT full barricades.** In the index they measure 9.58 × 1.04 × 17.13 m with only 56 / 54 verts — a single flat strip, almost certainly the LED screen/panel only, not the frame. The brick's `buildBarricade()` will happily swap one in, and the placed barricade would drop from 48,448 to ~38 tris — but the barricade frame would be gone. **Do not use full_a/full_b as a cheap-barricade swap without a per-mesh dump and a look-check. This is the single most dangerous "free win" in the file.**
- **Chairs** (`arena_chair` 352, `stadium_chair` 152): loaded, shipped, never placed by this brick. Doc and brick both say placement belongs to the crowd layout, which is jsfb-driven. They contribute 0 placed tris and 0 rendered tris in the ring brick's scene.
- **Not loaded by this brick at all:** the other 22 index arena pieces (39 total − 17 in the brick) — `modern_ceiling_lighting` 74,928, `fleetcenter_new` 43,092 / 36,837, `fence` 37,102, `curtain` 10,872, `header` 8,784, `wall_l`/`wall_r` 4,776 each, lights, banners, etc. No loader placing them was verified in this investigation. If the 323k figure counts any of these, it is not from this brick.

### 1c. What `dress()` removes — placed totals are upper bounds

`dress(scene3d, stem)` in the brick, run on every cached GLB in `buildKit()` before assembly:
- Removes meshes matching `/_GI_|^GI_/i`, named `_caa_scroll`, or ending `/_low$/` — GI bake proxies (`M_apron_GI_Bake`, `GI_Mat`, `GI_Proxy`), the CAA scroll overlay, and `_rope_low` (described in `docs/2K26-RING.md` as an "LOD1 duplicate").
- Renames rope meshes to `rope_2k_*` (see §4).
- Sets `castShadow = false` for floor, titantron, and all three barricade variants; `receiveShadow = true` everywhere; all materials `DoubleSide`.

Consequence: **any GI / `_low` mesh inside the index file totals is counted in the 120,080 but never renders.** The biggest unknown is the rope: its file has 2 meshes totalling 4,064 tris, and one of them is plausibly `_rope_low`. If so, placed rope is 12 × (4,064 − low), not 48,768. No per-mesh split exists in the repo to say how big `_rope_low` is — see §2. The same applies, in smaller amounts, to any GI mesh in the apron/mat files.

## 2. Rope — 4,064 tris per span, 25-bone skinned span

### 2a. What the geometry is (measured)

- Index: `rope__bakedfile01.glb` — **2 meshes, 2,700 verts, 4,064 tris, 172,276 bytes**, source `bakedfile01/Arena/Global/Rope/Rope.mcd`, gate PASS.
- Gate (`assets/models/2k26/verify-gate-report.json`): **2 meshes, 26 joints, 0 problems; 0 textured, 2 flat** (re-converted set — untextured; the reference set is textured, per `docs/2K26-RING.md`).
- Measurements (`tools/scale/measurements_arena.json`): bounding box **5.0316 × 0.0322 × 0.0325 m** — a 5.03 m tube, 32 mm in diameter, centred at the origin, one bare span along X at y=0. Nodes: 29 (25 bones + root/parents, consistent with the brick's "25 sibling bones under `_root`").
- Brick: `buildRopes()` clones the rope GLB 12 times (4 sides × 3 heights, 0.46 / 0.91 / 1.37 m), `cloneSkinned()` re-binds each clone's skeleton. Per frame, `poseRopes()` sets each bone from the live rope chain's bow (current − rest at the same chain-u) plus the ropes brick's travelling-wave offsets. Bone-u is computed in `matchChains()` from each bone's rest-world position against the chain rest span (±2.943 m); `ring_2k_truth.cjs` §8 checks u = 0.076 at −2.496, 0.5 at centre, 0.924 at +2.496, clamped to [0,1]. Truth harness also checks 12 instances and **300 rope bones (12 × 25)**.
- Rope collision is **not** the visual mesh — see §4.

### 2b. What drives 4,064 tris — NOT in the repo

No per-mesh / per-primitive breakdown exists in the repo for `rope.glb`. The index and gate report give file totals only (2 meshes, 2,700 verts). The two meshes are not named in any repo file, and their individual tri counts are not recorded. The most likely split — one real rope mesh + `_rope_low` — is stated only as a removal rule in the brick/doc, with no counts attached.

What can be said without inventing a split:
- A 32 mm tube, 5 m long, does not need 4,064 tris to read as a rope at match-camera distance. As an **illustration, not a measurement**: an 8-sided tube with one ring per bone (25 rings) is 8 × 25 × 2 ≈ 400 tris; a 12-sided tube with 50 rings is ≈ 1,200 tris. The current 4,064 is ~10× the 8-sided figure and ~3.4× the 12-sided figure. Those are rebuild estimates for §5, not claims about the current mesh's radial/length segmentation.
- The 25-bone skeleton is the real constraint, not the tri count: any replacement must keep 25 bones, the same rest span (±2.496 m placed, ±2.943 m chain span), `_root` identity (the brick falls back to a static rope if `_root` is not identity), and the mesh name prefix `rope_2k_` (see §4).

### 2c. Can it be simplified safely?

**Yes, with the right tool and the right checks — and no, not with a naive decimator.**

- `tools/assets/optimize_gltf.cjs` — `--mode=simplify --tris=<target>`:
  - This mode **is** in the shipped file, even though its usage line only advertises `texture|full`. `MODE` is taken from `--mode=` verbatim; `effMode` is `'simplify'` when asked. It runs `dedup()`, `prune()`, then `weld()` + `simplify({ simplifier: MeshoptSimplifier, ratio: TRIBUDGET/drawnTris, error: 0.001, lockBorder: true })`, then WebP texture compression.
  - Its own header says Meshopt's simplifier "carries JOINTS_0 and WEIGHTS_0 through the collapse, so a rig survives it".
  - Its verify step (`fpEqual`, mode `'simplify'`) requires joints, skins, animations, morphs, and renderable-node counts unchanged, **primitive count unchanged** (losing a named primitive = a body part dropped = hard reject), drawn tris strictly lower and non-zero. A file that fails is discarded, not shipped.
  - **Caveats for the rope specifically:** (1) `weld()` runs before `simplify()` — welding a skinned tube can merge vertices that have different skin weights if the weld tolerance treats them as coincident; the tool's own comment says weld is needed because the simplifier needs indexed geometry. (2) The ratio is computed **per file**, not per primitive — both rope meshes (real + `_rope_low`, if that is the split) are simplified to the same ratio, so the `_rope_low` duplicate consumes budget and the placed mesh may end up over- or under-simplified relative to its file target. (3) `lockBorder: true` protects seams between parts — good for a tube's ends, but it also limits how far the ends can collapse. (4) **No invocation of `--mode=simplify` exists anywhere in the repo** (search: 0 hits for `mode=simplify` in `mhvnsnt/Bannon`) — it is unproven on this rope, on any file.
- `tools/decimate/decimate.mjs` — the skin-aware decimator, `node tools/decimate/decimate.mjs <in.glb> <out.glb> [--tris=60000] [--tex=1024]`:
  - Header: "Takes the ~80 MB / ~1 M-vert skinned owner GLBs down to a few MB while PRESERVING skinning (JOINTS/WEIGHTS), UVs, and textures. … Skinning-aware — safe on fight models."
  - Same Meshopt `simplify()` core, but **different parameters: `error: 0.01` (10× looser than optimize_gltf's 0.001) and `lockBorder: false`**. Looser error + unlocked borders = more aggressive collapse, more risk of seam gaps at the rope ends / turnbuckle joints, and of the tube flattening where a bone bends it. It also runs `textureCompress` after geometry, and it has **no re-read verification step** — it reports in→out tris and skin count, but does not assert joints/prims survived. Prefer `optimize_gltf --mode=simplify` for the rope on verification grounds, and use `decimate.mjs` only if its looser error is needed to hit the target — then verify with `optimize_gltf`'s fingerprint logic or `decimate_mesh.cjs` + the truth harnesses.
  - **Do NOT use** `tools/generative/mesh/lod_chain.py` (open3d / fast-simplification via trimesh) on the rope: it rebuilds the scene through trimesh, which drops JOINTS/WEIGHTS — it is for static LOD chains, not skinned meshes. Same for `tools/generative/mesh/optimize_glb.sh` (`--simplify false` — it does not simplify at all).
- **Safest rope path, in order:** (1) per-mesh dump (§5, step 0) — if `_rope_low` is most of the 4,064, the win is free: the brick already removes it, so the *rendered* rope is already cheaper than 48,768 and the file target changes. (2) `optimize_gltf --mode=simplify --tris=400 --dry` on a **copy** of the reference `rope.glb`, then the checks in §5. (3) If simplify breaks the skin (joints/prims change, `_root` non-identity, bone-u mapping shifts, or the look-check shows a faceted/flattened tube at the bow), **rebuild the tube procedurally**: 8-sided tube, one ring per bone (25 rings), same rest positions, same 25 bones, same `rope_2k_*` name, same material — a new GLB, not a decimation. That rebuild is ~400 tris by construction and cannot break skinning, because the skin is authored for it.

### 2d. What `ring_2k_truth.cjs` checks — and does not check

`tools/harness/ring_2k_truth.cjs`, **68/68** (pure math, no DOM, no THREE, no GLB):
- Checks: constants (mat top 1.067, posts ±2.943, rope heights 0.46/0.91/1.37, span half 2.496); kitGroup placement; 4 distinct corners; fabric + LED apron outward faces on all 4 sides; **12 rope instances, correct span axis per side, 300 rope bones**; turnbuckles 12+12; chain-u mapping (0.076 / 0.5 / 0.924, clamped); bow rotation into instance-local space; Catmull-Rom sampling; barricade remap; UV remap; dressing predicates (`_GI_`, `_caa_scroll`, `_rope_low` removed; real meshes kept; `rope_2k__rope` matches `^rope`); mode ↔ `RG.source` sync; barricade top 0.033 above mat; safety ground top −1.117.
- **Does NOT check:** any tri count, mesh count, vertex count, skin weight, bone rest position from a real GLB, or that a decimated rope still looks / bends correctly. It re-implements the brick's math from constants, so it will pass 68/68 on a decimated rope **even if the rope mesh is visibly broken** — as long as the constants in the brick are unchanged. It is a placement regression gate, not a decimation gate. A decimated rope must additionally pass: `optimize_gltf`'s own fingerprint verify, `tools/harness/rope_2k_truth.cjs` (physics: wave travel, 17-node Rapier stability, 60 s match — see §4), a `phone_play` census, and a look-check of the bow at full whip.

## 3. Barricade — 48,448 tris, 24 meshes in one GLB

### 3a. What is measured

- Index: `barricade_modern_led__bakedfile01.glb` — **24 meshes, 71,611 verts, 48,448 tris, 2,783,280 bytes**, source `bakedfile01/Arena/Commonness/Barricade/Modern_LED/Barricade_Modern_LED.mcd`, gate PASS.
- Gate: **24 meshes, 0 joints, 0 problems; 0 textured, 24 flat** (re-converted set — untextured; the reference set is textured, with a "3-material split" per `docs/2K26-RING.md` — the 0-textured figure does **not** describe the reference file).
- Measurements: bounding box **12.438 × 1.101 × 17.361 m**, centred (0, 0.551, 0.122) — the full barricade ring in one file, 1.10 m tall, at the 2K barricade line (sides x=±6.2, front z=+8.6, back z=−8.5).
- Averages (arithmetic, not a per-mesh measurement): 71,611 / 24 ≈ **2,984 verts/mesh**, 48,448 / 24 ≈ **2,019 tris/mesh**. No mesh is individually named or counted in the repo, so no mesh can be called the driver.
- Brick: `buildBarricade()` adds the single variant GLB as-is to `kitGroup`. `dress()` sets `castShadow = false` for all three barricade variants. Break/tilt triggers are remapped to the 2K line in `remapBarricadeRecords()`; the break/tilt **animation** still plays on the removed procedural geometry and is invisible — "full 2K barricade break physics belongs to the weapons/physics lane" (brick + `docs/2K26-RING.md`).

### 3b. What drives the count — UNKNOWN in the repo

No per-mesh breakdown exists in the repo for the barricade either. The following are **candidates to check in the per-mesh dump, not findings**:
- LED dot/bulb geometry: if each LED panel is built from individual small meshes / bulbs rather than a texture, 24 meshes × ~2,000 tris each is consistent with a lot of small repeated geometry. The "Modern_LED" name and the 3-material split in the reference set point this way, but the re-converted gate report says 24 flat (untextured) meshes — the LED look in the reference set may be texture, geometry, or both.
- The frame itself: a 12.4 × 17.4 m ring of barricade panels, rails, and feet at 1.1 m tall could plausibly be several thousand tris, but not 48k on its own unless it is heavily tessellated or double-walled.
- Hidden / back-face geometry: the file is one full ring; the camera-side barricade is behind the camera in the broadcast frame and the far barricade is behind the far crowd (see crowd plan §5) — a large share may never be visible in a match, but it still renders unless culled, and it still bakes into the collider (§4).

**Do not decimate the barricade to a file-level target without the per-mesh dump.** A blind 6× simplify will spend most of its budget on whichever meshes are largest, which may be the visible LED face, the frame, or invisible backing — the dump decides the target per mesh. The dump is `decimate_mesh.cjs` extended to per-primitive counts, or a small gltf-transform script that prints mesh name → tris/verts — neither exists in the repo today (see §5, step 0).

### 3c. Barricade variants — see §1b

`barricade_full_a` / `full_b` are 38 / 40 tris, 1 mesh, ~9.6 × 1.0 × 17.1 m. They are not a decimated barricade; they are a different, almost certainly flat, object. Selecting one is a **content change**, not an optimisation. It must not be presented as a tri saving.

## 4. Rapier colliders — `BPHYS.buildRingModel`

### 4a. What is documented (the code itself is not readable via the read tools)

`BPHYS.buildRingModel` lives in the embedded game HTML (`BANNON_v150.html` / `BANNON_v150.src.html`, 5.6 MB). `get_file_contents` refuses it ("too large to display", 5,603,412 bytes) and GitHub code search does not index it — the same limit documented in the crowd plan §1. **No read-tool call in this investigation returned the `buildRingModel` source.** Everything in this section is from the brick, the ring doc, and `docs/handoff/web-upgrade-ropes.md`, which quote its behaviour:

- It **bakes trimesh colliders from every mesh in `arenaGroup` and does NOT check visibility** — that is why the brick *removes* the procedural ring, stage, truss, hung tron, barricades, and floor plane in 2K mode instead of hiding them (a hidden procedural ring would leave phantom colliders).
- It **skips InstancedMesh** (its geometry has no per-instance world transform — the old code baked a phantom unit-geometry copy at the ring centre) and **meshes named `rope_*`** (2 added lines in `buildRingModel`, identical in both HTML files — the only edit to existing engine code in the ropes workstream). Rope collision is the Rapier chains (`BANNON_ROPES_RAPIER`: 12 chains, 7 dynamic ball nodes + 2 fixed turnbuckle anchors each, mass-spring rope law; `ropeHit()`/`pokeRopes()` for the kinematic fighter). Verified headless by `tools/harness/rope_rapier_truth.cjs`, 10/10 PASS.
- The brick renames every rope mesh to `rope_2k_*` in `dress()` precisely so the `^rope` skip catches it. `ring_2k_truth.cjs` §13 asserts `rope_2k__rope` matches `^rope`.
- `BPHYS.rebuildRing()` runs after the kit attaches (`swapIn()`), and after every apron/barricade/posts variant change (`setApron`/`setBarricade`/`setPosts`) — so a decimated GLB is re-baked automatically on the next arena build. No code change is needed to re-bake; the bake must still be re-verified.
- The Rapier safety ground is a separate fixed cuboid (last body in `window.__ring`, top at −1.117, 5 cm under the 2K floor). It is not a trimesh from the ring GLBs and is unaffected by decimation.

### 4b. What breaks if rope / barricade are decimated

| Decimated file | Collider effect | Visual / gameplay risk |
|---|---|---|
| **Rope** (visual only, `rope_2k_*`, skipped by the trimesh pass) | **None directly** — rope collision is the Rapier chains, which are untouched by a GLB decimation. | **Visual–physics disagreement.** The visual rope is posed from the chains each frame (bone-u mapping, §2a). If simplification moves bone rest positions, changes the rest span, or flattens the tube, the mesh will bow from the wrong rest shape, detach from the turnbuckles at the ends, or look faceted at full whip. If `_root` stops being identity, the brick leaves the rope static (`pose = false`) while the chains still move — the worst case: a frozen rope over live physics. If a mesh is renamed or a primitive is dropped, the `^rope` skip or the `mesh` lookup in `buildRopes()` (`/^rope_2k_/`) can miss it and the mesh **bakes as a trimesh** — a phantom rope collider. |
| **Barricade** (NOT skipped — its 24 meshes bake) | **Collider follows the decimated geometry.** A coarser barricade is a coarser wall: fighters thrown into it meet the simplified shape, not the original. At high speed, a heavily simplified panel can tunnel / let a body clip through a gap that the visual mesh does not have, or conversely present a phantom edge where the visual is smooth. | Break/tilt **triggers** are safe — they read the `__barricades` records' x/z, remapped to the 2K line (6.2 / 8.6 / −8.5), not the geometry — so they still fire at the right line. The break/tilt **animation** is already invisible in 2K mode (plays on removed procedural geometry), so decimation does not make it worse, and does not fix it either. The far barricade is behind the far crowd in the broadcast frame, so a far-side decimation is less visible than a near-side one — but the brick places one GLB for the whole ring, so near/far cannot be decimated separately without splitting the file. |
| **Turnbuckle / posts / apron / mat** (also bake, not `rope_*`) | Same as barricade, smaller scale. Turnbuckle corners are a fighter-impact surface — coarsening them changes the corner collider. The mat is the surface fighters stand on — **do not decimate the mat** (464 tris; the saving is 0.4% of the ring and the risk is a fighter standing on a coarsened floor). The floor GLB (1,197 tris) is the arena ground trimesh — same rule: do not decimate it. | Apron screens (`_movie_810`/`_movie_811`) get their UVs remapped to planar 0..1 in `applyScreenArt()` — a decimation that changes the apron mesh's bounds or UVs will move the BANNON canvas. Keep the LED apron (432/file) untouched. |
| **Any file, if a mesh is removed or renamed** | A removed mesh removes its collider (a hole a body can fall / be thrown through); a renamed mesh can fall out of (or into) the `^rope` skip. The brick's `dress()` already removes GI/`_low` meshes — a decimation that *adds* a mesh, splits one, or changes a name must be checked against the `dress()` predicates and the `^rope` skip before it ships. | `optimize_gltf --mode=full` must **not** be used on any ring file: it runs `join()`, which merges primitives — the tool itself refuses rigged files by demoting to texture-only, and for the static barricade it would change the mesh count the collider bake and the `dress()` shadow rules see. Use `simplify` mode only (or `decimate.mjs`), which preserves primitive count. |

## 5. Concrete per-file decimation targets — ring ≤40k tris

**Baseline (placed, default, index-borrowed): 120,080 tris / 135 meshes. Target: ≤40,000 tris. Required cut: ≥80,080 tris (66.7%).**

Mesh count is **not** reduced by any of these targets — `simplify` preserves primitive count, so the ring stays at 135 meshes and the skinned-mesh count (77 in Wave 5) does not fall from decimation alone. That is a separate budget item; do not claim a draw-call win from this plan.

### 5a. Targets

| File (reference set, `assets/reference/wwe2k26/glb/arena/`) | Now (placed, index) | Target (placed) | Target per file | Tool | Saving |
|---|---|---|---|---|---|
| `rope.glb` | 48,768 (12 × 4,064) | **4,800** | **400 / span** | `optimize_gltf --mode=simplify --tris=400 --error=0.001 --dry` first; fallback: procedural 8-sided rebuild (§2c) | 43,968 |
| `barricade_modern_led.glb` | 48,448 (×1) | **8,000** | **8,000 / file** | `optimize_gltf --mode=simplify --tris=8000 --error=0.001 --dry`, or `decimate.mjs --tris=8000` if the 0.001 error cannot reach 8k — **only after the per-mesh dump (§5b, step 0)** | 40,448 |
| `turnbuckle.glb` | 10,104 (12 × 842) | **3,600** | **300 / piece** | `optimize_gltf --mode=simplify --tris=300 --dry` | 6,504 |
| `turnbuckle_cover.glb` | 4,152 (12 × 346) | **1,800** | **150 / piece** | `optimize_gltf --mode=simplify --tris=150 --dry` | 2,352 |
| `led_corner_post.glb` | 3,852 (×1) | **2,000** | **2,000 / file** | `optimize_gltf --mode=simplify --tris=2000 --dry` — only if needed; LED strips are the show, keep them readable | 1,852 |
| `led_apron.glb` | 1,728 (4 × 432) | **1,728** | keep | — (screen is the show; UV remap depends on its bounds) | 0 |
| `floor.glb` | 1,197 | **1,197** | keep | — (arena ground collider; 1% of the ring) | 0 |
| `floor_mattress.glb` | 1,003 | **1,003** | keep | — | 0 |
| `ring_mat.glb` | 464 | **464** | keep | — (fighters stand on it) | 0 |
| `titantron.glb` | 364 | **364** | keep | — | 0 |
| **Total** | **120,080** | **24,956** | | | **95,124 saved** |

- **Rope + barricade alone: 48,768 + 48,448 → 4,800 + 8,000 = 12,800, saving 84,416, bringing the ring to 35,664 — already under 40k.** Turnbuckles, covers, and posts are headroom, not requirements. Do them after rope/barricade are proven, not before.
- **If the reference set is actually the stated 323k** (i.e. the placed ring is ~203k heavier than the index-borrowed 120,080), these per-file targets do **not** guarantee ≤40k — the same ratios applied to a 323k baseline would land at ~67k. The per-file targets above are ratios against the index numbers (rope 9.8%, barricade 16.5%, turnbuckle 35.6%, cover 43.4%, posts 51.9%); apply the same ratios to the reference manifest once it exists, and re-compute the total before claiming ≤40k.
- **Do not decimate to the stated 323k split.** The 323k figure is unreconciled (Step 1, R1). The targets above are against the measured placed total, not against 323k.

### 5b. Verification per file — do not ship without it

**Step 0 (before any decimation — blocks everything else): per-mesh dump of the reference set.**
- Run `tools/unirig/decimate_mesh.cjs assets/reference/wwe2k26/glb/arena/` on the VM (it parses the GLB JSON chunk and reports per-file tris/verts/skinned/size — file totals only). Then extend it, or write a small gltf-transform script, to print **per-mesh / per-primitive** tris + names for `rope.glb` and `barricade_modern_led.glb` — that dump does not exist in the repo today. It answers: (a) how big `_rope_low` is, (b) which barricade meshes drive the 48,448, (c) whether the reference set matches the index tri counts at all. If the reference counts differ from the index by more than a few percent, re-base §5a on the reference manifest before decimating.
- Also confirm `apron01_sd2024.glb`'s tri count in the reference set (UNKNOWN in the index) — it is loaded on every page even though it is only placed in the fabric_sd variant.

**Per file, after a `--dry` simplify run on a copy:**
| File | Verification (all must pass) |
|---|---|
| `rope.glb` | `optimize_gltf` fingerprint: joints 26, skins 1, prims 2, nodes-with-mesh unchanged; drawn tris = 400 ± tolerance (per file, before `dress()`); `_root` identity still true (brick's `ident` check); bone rest positions unchanged within tolerance (bone-u mapping); `node tools/harness/ring_2k_truth.cjs` 68/68; `node tools/harness/rope_2k_truth.cjs` (wave travel + Rapier stability + 60 s match); `phone_play` census (per-group tris, rope group named); look-check: bow at full whip, rope ends at turnbuckles, no faceting at match-camera distance. |
| `barricade_modern_led.glb` | Fingerprint: prims 24, joints 0, nodes-with-mesh unchanged; drawn tris = 8,000 ± tolerance; `ring_2k_truth.cjs` 68/68 (barricade remap + barricade-top checks); `phone_play` census; look-check: LED face readable from the broadcast camera, frame intact, no holes at the corners; physics check: a body thrown into the barricade collides with the visual (no tunnelling, no phantom edge) — the trimesh is baked from the decimated mesh, so this is a playtest, not a code check. |
| `turnbuckle.glb` / `turnbuckle_cover.glb` | Fingerprint: joints 3 / 2, prims 1 each, unchanged; drawn tris = 300 / 150; `ring_2k_truth.cjs` 68/68; look-check at the corners (covers carry a small WWE logo texture in the reference set — check the logo survives the simplify, or accept the loss explicitly). |
| `led_corner_post.glb` | Fingerprint: joints 5, prims 4, unchanged; drawn tris = 2,000; `ring_2k_truth.cjs` 68/68; look-check: LED strips still read as LED, posts still at ±2.943. |
| All files | **Fresh `phone_play` census on main at head** with a per-group breakdown (the only measurement that closes Step 1 flags R1/R5/R6 for the ring). Re-run the Step 1 table against that census. Do not claim the ring is ≤40k from file totals alone — placed file totals ≠ rendered census totals (culling, `dress()` removals, frustum). |
| All files | Bannon's standing rules (HANDOFF.md): **branch → PR → merge, never push to main directly; add-only, zero-conflict PRs, no force pushes; CHECKPOINT.md first, updated after every step.** Decimated GLBs land as new files / a PR, with the `--dry` + fingerprint + truth-harness output in the PR description — not as a silent overwrite of the reference set. |

### 5c. Risks, flagged plainly

1. **The baseline may be wrong.** If the reference set's placed total is 323k, not 120k, this plan's targets land at ~67k, not ~25k. Step 0 exists for exactly this reason.
2. **`_rope_low` may already be the win.** If most of the rope's 4,064 tris are the LOD duplicate the brick already removes, the *rendered* rope is already far below 48,768 and the 400/span target is over-aggressive. The per-mesh dump decides.
3. **Full_a/full_b are a trap.** 38/40 tris is not a decimated barricade. Swapping to one removes the barricade frame. Do not do it without a dump + look-check, and do not count it as a saving.
4. **Simplify has never been run on these files.** `--mode=simplify` has 0 invocations in the repo. The first run is an experiment, on a copy, with `--dry` — not a production pass.
5. **Skinning is the fragile part, not the triangles.** Rope (26 joints), turnbuckle (3), cover (2), apron (66 joints in the fabric file), mat (19), LED apron (2), LED posts (5) all carry joints. `optimize_gltf --mode=full` will silently demote them to texture-only (no geometry change) — that is safe but useless for tris. `decimate.mjs` has no re-read verification — a broken skin can ship if nobody checks. `lod_chain.py` drops skinning entirely — never use it on a ring file.
6. **Collider coarsening is real for the barricade, turnbuckles, posts, and apron.** They bake. A decimated barricade is a coarser wall. The rope is the exception (skipped, chains own it) — which is why the rope is the safest big cut, not the barricade, even though the numbers are equal.
7. **Mesh count / skinned count do not fall.** 135 meshes placed, 77 skinned in Wave 5 — decimation keeps both. If the phone budget also constrains draw calls / skinned meshes, that needs a separate plan (fewer clones, merged static meshes, or a non-skinned rope) — not this one.
8. **The 40k target is a ring-only target.** The phone budget is ~150k *total* (Wave 5). A 25k ring does not by itself put the 617,185 total under 150k — the Raw arena (240,984 file) and crowd (340k low / 680k medium measured) are larger problems, covered in Step 1 §7 and the crowd plan. Do not present a 25k ring as a solved phone budget.

## 6. Ordered next steps

1. **Step 0 — per-mesh dump of the reference set** (`assets/reference/wwe2k26/glb/arena/`, 17 GLBs) on the VM: file totals via `decimate_mesh.cjs`, then per-mesh/per-primitive tris + names for `rope.glb` and `barricade_modern_led.glb`, plus the `apron01_sd2024.glb` count. Re-base §5a on that manifest.
2. **Rope first** — `optimize_gltf --mode=simplify --tris=400 --dry` on a copy; fingerprint + `ring_2k_truth` + `rope_2k_truth` + look-check. Fallback: procedural 8-sided rebuild if simplify breaks the skin.
3. **Barricade second** — only after the dump names its heavy meshes; simplify to 8,000 with the same verification + a barricade-impact playtest.
4. **Turnbuckles / covers / posts** — headroom, after rope + barricade are proven.
5. **Fresh `phone_play` census** — per-group tris, heaviest meshes with names, skinned counts. Re-run the Step 1 table against it; close R1 (323k vs placed) with a measured number.
6. **Land as a PR** (branch → PR → merge, CHECKPOINT.md updated), with the dry-run + fingerprint + harness output in the PR description. Do not overwrite the reference GLBs in place without a PR.

## Sources (all read via GitHub read tools, head `eb352e4` unless noted)

- `tools/ring/BANNON_RING_2K.html` — GLBS (17 stems), ESSENTIAL, `dress()`, `buildPosts`/`buildBarricade`/`buildAprons`/`buildTurnbuckles`/`buildRopes`, `poseRopes`/`matchChains`, `swapIn`/`rebuildRing`, safety ground
- `docs/2K26-RING.md` — GLB table, textures, removals, ropes, physics, known gaps
- `assets/models/2k26/index.json` — per-file meshes/verts/tris/bytes/md5/source for 39 arena pieces (re-converted set)
- `assets/models/2k26/README.md` — 119 GLBs re-converted, untextured, gate 119/119 PASS, converter md5s
- `assets/models/2k26/verify-gate-report.json` — per-file A1 structure (meshes/joints), A3 texture assignment, A4 parts
- `tools/scale/measurements_arena.json` — per-file bounding boxes, prims, nodes (rope 5.0316×0.0322×0.0325 m, 2 prims, 29 nodes; barricade 12.438×1.101×17.361 m, 24 prims, 25 nodes)
- `tools/harness/ring_2k_truth.cjs` — 68/68 pure-math harness (placement, bone-u, CR sampling, barricade remap, UV remap, dressing predicates)
- `tools/assets/optimize_gltf.cjs` — modes texture/full/simplify, Meshopt simplify (error 0.001, lockBorder true), fingerprint verify, full-mode rig demotion
- `tools/decimate/decimate.mjs` — skin-aware decimator, Meshopt simplify (error 0.01, lockBorder false), no re-read verify
- `tools/unirig/decimate_mesh.cjs` — GLB poly-count QA readout (file totals only, per-model phone budget 40,000)
- `tools/generative/mesh/lod_chain.py` — LOD chains via open3d/fast-simplification (trimesh — drops skinning; not for ring files)
- `tools/generative/mesh/optimize_glb.sh` — gltf-transform optimize, `--simplify false`
- `docs/handoff/web-upgrade-ropes.md` — `buildRingModel` trimesh skip (InstancedMesh, `rope_*`), Rapier rope chains, 10/10 harness
- `docs/HANDOFF_CURRENT_WORK.md` — Wave 5 (617,185 / 77 skinned, ring kit 323k, Raw 233k, crowd 198k), open-work item 5
- `~/workspace/bannon-tris-file-table.md` — Step 1 table, flags R1–R8, placed totals 120,080 / 140,004, Raw 240,984, crowd 340k/680k
- `~/workspace/bannon-crowd-plan.md` — crowd FIX 3, placement (barricade 6.2 / 8.6 / −8.5 m, floor seats r 5.0 m), impostors
