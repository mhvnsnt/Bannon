# Bannon — 617k tris phone-speed plan (diagnostic only, no code changed)

Repo: `mhvnsnt/Bannon` (private). Date: 2026-11-22.
Source of the problem: `docs/HANDOFF_CURRENT_WORK.md`, Wave 5 live re-check
(2026-11-22, phone 412×915, `tools/harness/phone_play.cjs`).

## 1. The measured numbers (do not invent beyond these)

- Wave 5 census: **68,576 tris / 2 skinned → 617,185 tris / 77 skinned**
  - 68,576 / 2 was the fallback: no kit, no arena (ring-kit 404s, procedural ring).
  - 617,185 / 77 is after the real 2K26 ring kit loads. 0 page errors,
    stick control at 8.66 s, 4 tapped attacks hurt. SEEN: 2K26 ropes, LED apron, mat.
- Phone budget (stated in the same doc, item 5): **~150k tris, skinned =
  wrestlers + ref, <60 shader programs**.
  - 617,185 / 150,000 = **4.1× over**. Need to cut **467,185 tris (~76%)**.
  - No Wave 5 `report.json` (groups / heaviest meshes) is in the repo.
    Search for `617185` returns 0 hits. The per-group breakdown below is
    therefore **not** a Wave 5 measurement — see §2.

## 2. The stated breakdown does not add up — check this first

Wave 5 / item 5 state the sources as:

| Group | Stated | What the repo actually shows |
|---|---|---|
| 2K26 ring kit | 323k | **File total, not drawn total.** Wave 2: ring brick loads 17 GLBs, `ringSrc "model (420 meshes / 322,754 tris)"`. That counts every loaded GLB once, including variants never placed (fabric apron ×4, classic posts, barricade Full_A/B, chairs). Placed from the re-converted equivalents (`assets/models/2k26/arena/`, `assets/models/2k26/index.json`) is **~120,080 tris**: rope 4,064×12=48,768; barricade_modern_led 48,448×1; turnbuckle 842×12=10,104; cover 346×12=4,152; LED posts 3,852; LED apron 432×4=1,728; mat 464; floor 1,197; mattress 1,003; titantron 364. The brick actually loads `assets/reference/wwe2k26/glb/arena/*.glb` (`tools/ring/BANNON_RING_2K.html`, `GLB_DIR`), **not** the re-converted set — no per-GLB stats file for the reference set was found, so 323k vs 120k cannot be reconciled from the repo alone. |
| 2K Raw arena | 233k + 23 skinned pieces | **Checks out, approximately.** 2K19 Raw shell `arstadium00029.glb` = 162,604 tris / 216 meshes; floor `arfloor00062.glb` = 78,380 / 75 (`assets/reference/wwe2k19/glb/arenas/README.md`). Sum = **240,984**, 3% above 233k (likely culling / a different floor, or the 233k is a drawn subset). The 23 skinned pieces are stated only — no per-piece list was found. |
| Crowd | 198k | **Does not match any measured crowd in the repo.** `docs/crowd/CROWD_SOURCE.md` (standalone harness, 2026-11-20): low 1,500 fans = 340k crowd tris / scene 473,728; medium (default) 3,000 fans = 680k / scene 813,096; high 9,000 = ~1,989k. That is ~227 tris/fan. The phone-play fix (FIX 3) claims tessellation ~230 → ~110 tris/fan, touch default 'low' (1,500 fans) — 1,500×110 = 165k, still not 198k, and no measurement file backs the 110 figure (`docs/crowd/WORKLOG.md` never mentions it). 198k ≈ 1,800 fans ×110, or 1,500 ×132, or a frustum/visible subset. Older hosted census (`docs/playtest/2026-11-21/hosted_vm_census.json`): 945,734 tris / 224 skinned, `BANNON_CROWD_2K` alone 679,662 tris (32 instanced meshes) — i.e. medium crowd. |
| **Sum of stated sources** | **323+233+198 = 754k** | **137k (22%) above the 617k total.** At least one number is a file-total, a different run, or overlapping (e.g. crowd counted inside the arena, or ring-kit variants counted but not drawn). Do not allocate targets from 754k. |

Other unaccounted costs:

- **Fighters / ref:** 2K26 character attires in `assets/models/2k26/index.json`
  are 57–104k tris each (top: iyo_sky 103,798; rhea_ripley_2019 93,750;
  alexa_bliss_2019 90,967; total for all 80 attires 4,403,020). Two fighters
  + ref at those counts would be ~240k alone and are **not** in the
  323+233+198 list. Yet the no-kit baseline was only 68,576 tris / 2 skinned
  total, so the fighters in the phone_play default match cannot be full
  2K26 bodies at 80k each — either they are low-poly / procedural in that
  run, or the census phase predates fighter load. **Unknown; must be read
  off the next census groups list.** `tools/assets/decimate_rigs.cjs`
  separately measured a live match at 176,640 visible tris with one
  character mesh (`BANNON_XFER_MESH`) at 66,950 tris (37.9%) — a single
  character mesh can dominate a frame.
- **Skinned meshes 77:** plausible composition (not measured): 2 fighters +
  ref ≈ 30–45 part meshes (repo notes "15 skinned part meshes on ONE
  skeleton is normal for 2K"), 12 skinned rope spans, 23 arena skinned
  pieces ≈ 80. KayKit fans (223 skinned / 208k tris in the old hosted
  census) are gone from this count (224 → 77) — presumably opt-in now.
  **Tension:** the budget says "skinned = wrestlers + ref", which as
  written excludes the 12 skinned ropes. Ropes are bone-posed per frame
  (`docs/2K26-RING.md`), so either the budget means "plus ropes", or
  ropes must become non-skinned segmented meshes (see plan step 5).
- **Shader programs:** budget <60. Hosted census reported 75 programs.
  Wave 5 reports no program count.

## 3. Tools that already exist (none proven run on these assets)

| Tool | What it does | Fit / limit |
|---|---|---|
| `tools/assets/optimize_gltf.cjs` | glTF-Transform + meshoptimizer + sharp. `--mode=texture` (WebP, geometry untouched, safe on rigs), `--mode=full` (dedup/prune/weld/join — **refuses / demotes to texture on any skinned/morph/animated doc**, because join() kills rigs), `--mode=simplify --tris=N` (meshopt simplify, ratio per file, `lockBorder: true`, carries JOINTS_0/WEIGHTS_0, verifies joints/skins/anims/morphs/prims on re-read, discards failures). `--report` / `--dry` / `--gate` available. | The right tool for ring/arena/fighters **in simplify mode**. Note: it does WebP, not KTX2 — item 5's "KTX2/WebP" is only half implemented here. Needs npm toolchain (`@gltf-transform/*`, `meshoptimizer`, `sharp`); its `reqTool` paths include a scratchpad path, so verify install on the VM first. |
| `tools/assets/decimate_rigs.cjs` | meshopt simplify for rigs, default `--target 18000` tris per wrestler, `error 0.02`, weld first, skinqa gate before/after, restores from backup on regression. | The right tool for fighters/ref. Target 18k is already the phone-facing wrestler target in this file. |
| `tools/decimate/decimate.mjs` | Per-file simplify to `--tris=60000` (default), texture resize+WebP, skin-aware. `lockBorder: false` (vs `lockBorder: true` in optimize_gltf). | Usable for single GLBs; prefer optimize_gltf / decimate_rigs for bodies (border lock). |
| `tools/decimate/validate.mjs` | Read-back QA: tris/verts/skins/joints, JOINTS_0/WEIGHTS_0 present, weight sums, finite positions, bounds. | Verification after every decimation. |
| `tools/unirig/decimate_mesh.cjs` | **QA only, no decimation.** Parses GLB JSON, sums real tris/verts, flags > `DECIMATE_BUDGET` (default 40k/file). | Use to measure the reference ring/arena GLBs before touching them. |
| `tools/generative/mesh/lod_chain.py` | Builds LOD0/1/2 via open3d / fast-simplification + trimesh. | Generative-pipeline tool, not wired into the engine — no LOD system exists in the game. Do not assume LODs exist; they must be built + wired. |
| `tools/harness/phone_play.cjs` | **The gate.** Real CDP play on the hosted build (412×915), scene census by traversing visible meshes, instanced tris × count, skinned count, groups by top-2 scene levels, heaviest 20 meshes, draws/frame at the GL boundary, `report.json` output. | Re-run this first and keep its `groups` + `heaviest` — that is the only honest per-group breakdown. |

**No evidence was found that any of these tools have been run on the
ring kit, Raw arena, or crowd.** Search finds only the tool definitions
and the `decimate_rigs.cjs` header's live-match measurement. No committed
decimated GLBs, run logs, or reports for those groups.

## 4. Ordered reduction plan (to ~150k tris, skinned = wrestlers + ref only)

**Step 0 — Measure, do not guess (no code change).**
Re-run `tools/harness/phone_play.cjs` on the hosted build, save
`report.json`, and read its `census.groups` (top 25 by tris) and
`census.heaviest` (top 20 meshes). Record: total tris, skinned count,
draws/frame (median/p90), shader programs, and which fighters loaded
(names + per-fighter tris). This replaces the 754k fiction with a real
partition. If the groups still do not sum to ~617k, note the camera /
phase (menu vs fight) — census is a single-frame traverse, not a
whole-scene total.

**Step 1 — Measure the files.**
Run `node tools/unirig/decimate_mesh.cjs assets/reference/wwe2k26/glb/arena/`
and `node tools/assets/optimize_gltf.cjs --report assets/reference/wwe2k19/glb/arenas/ assets/models/2k26/arena/`.
Reconcile: reference ring GLBs vs re-converted 120k placed; Raw shell +
floor vs 233k. Publish the per-GLB table — that table, not the Wave 5
bullet, becomes the target sheet. Also confirm which ring GLBs are
variants never placed (they cost load time / memory, not drawn tris —
do not "fix" them by decimating; exclude or lazy-load them).

**Step 2 — Crowd first (biggest, safest, no rig).**
Crowd is instanced (32 instanced meshes, 0 skinned in the hosted census),
so per-fan cost multiplies by fan count and there is no skeleton to
break. (a) Verify whether FIX 3 (~110 tris/fan) actually landed in the
live brick — measure per-fan tris from the census, don't trust the
bullet. (b) Touch default: low fan count (1,500) and, for far fans,
impostors / billboards (~20 tris/fan) instead of articulated humanoids;
keep articulated near fans only (world r ≤ 16 m, per CROWD_SOURCE).
(c) Target: **crowd ≤ 30k tris** (e.g. 1,500 fans × ~20 tris, or fewer
fans at 110). This alone can cut 130–170k if the 198k figure is real,
and up to ~500k if the live crowd is still at medium (680k).

**Step 3 — Raw arena: bake the skins, decimate the big static pieces.**
(a) Bake the 23 arena skinned pieces to static (curtains, cloth, LED
rigs) — item 5 already prescribes this; that alone takes skinned
77 → ~54. (b) Decimate the big static pieces with
`optimize_gltf --mode=simplify` (static, so `--mode=full` is also
allowed): modern_ceiling_lighting 74,928, fleetcenter_new 43,092,
fence 37,102, curtain 10,872, header 8,784 — these are mostly above /
behind the camera in a fight. (c) Drop or LOD anything never visible
from the fight camera. Target: **arena ≤ 30k tris, 0 skinned**.

**Step 4 — Ring kit: simplify the two hogs, leave the visible surfaces alone.**
From the re-converted counts the hogs are barricade_modern_led
(48,448, 1×) and rope (4,064×12 = 48,768). Use
`optimize_gltf --mode=simplify --tris=…` per file (meshopt, lockBorder),
e.g. barricade → ~12k, rope → ~12k total (1k per span), turnbuckles
10,104 → ~3k. Keep mat, LED apron, LED posts, titantron as-is (already
small, and the LED apron / mat are the visual identity in the Wave 5
frame). Target: **ring kit ≤ 40k tris**. Re-verify Rapier colliders
afterwards: `BPHYS.buildRingModel` bakes trimesh colliders from every
mesh and does not check visibility — decimation changes the collider
shape, so re-run the ring truth harness
(`tools/harness/ring_2k_truth.cjs`, 68/68) and a live fight check.

**Step 5 — Fighters + ref: decimate to the existing 18k target.**
Run `tools/assets/decimate_rigs.cjs --target 18000` on the match
bodies only (not the whole 80-attire library), with skinqa before/after
and `tools/decimate/validate.mjs` after. Target: **2 fighters + ref
≤ 54k tris total** (18k each). Resolve the rope question first: if
"skinned = wrestlers + ref" is strict, the 12 skinned ropes must be
replaced by segmented rigid rope meshes driven by the live chain
transforms (no skinning) — that is a separate, larger change; if ropes
are allowed, the skinned target is ~45 (fighters/ref) + 12 ropes = 57,
and the 77 → 57 drop comes from Step 3 alone. Get the owner's call
before building the segmented-rope version.

**Step 6 — Textures / programs (size + draw cost, not tris).**
`optimize_gltf --mode=texture --max=1024` on the shipped GLBs (safe on
rigs), then check shader programs 75 → <60 in the next census. Note
KTX2 is not wired in this tool (WebP only) — either accept WebP or
add a KTX2 pass as a separate item.

**Step 7 — Prove it on the phone, same gate as before.**
Re-run `tools/harness/phone_play.cjs` on the hosted build (412×915),
compare census totals, groups, heaviest, draws/frame, stick-control
time, and attacks-landing (Wave 5 baseline: 8.66 s to stick control,
4 tapped attacks hurt, 0 page errors). Then a live phone look-check:
ropes, LED apron, mat, crowd distance. **Do not merge on a local
census alone** — the deploy tree only ships literally-named / listed
folders, and the last two regressions were deploy-only (404s).

**Step 8 — Crowd placement (separate fix, same verification run).**
Place crowd + barricades + steps from
`assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json`, not from
procedural radii (Wave 5). This does not reduce tris, but it changes
which fans are near / visible, so do it after the tris work and
re-measure — do not bundle it into a decimation PR.

Proposed budget allocation (to be reset from Step 0's real groups):
fighters+ref 54k + ring kit 40k + Raw arena 30k + crowd 30k ≈ **154k** —
already at budget, with no slack for UI / props / stage. If Step 0
shows fighters are already low-poly in the phone run, reallocate that
headroom to the ring/arena instead of cutting them further.

## 5. Risks, per group

- **Ring kit:** rope skinning is the fragile part — meshopt simplify
  carries JOINTS_0/WEIGHTS_0, but verify with `rig2k_probe.cjs` and
  the ring truth harness; a bad rope decimation shows as stretched /
  detached ropes or broken Rapier colliders (colliders are baked from
  the meshes). LED apron / mat UVs: simplify with `lockBorder: true`
  and look-check the LED text / apron art; do not run `--mode=full`
  (join) on any skinned file.
- **Raw arena:** decimating ceiling/fence/fleetcenter can open holes
  visible from high cameras and stretch textures on large flat
  surfaces; baking skinned cloth/LED rigs static loses their motion
  (curtains, moving lights) — accept as a phone trade-off, gate on
  look-check, keep the full versions for desktop / Unreal.
- **Crowd:** impostors look flat up close — that is why near fans stay
  articulated; cutting fan count leaves visibly empty seats in the
  bowl; the bowl GLB itself (162k) is part of the arena cost, not the
  crowd, so don't double-count it.
- **Fighters:** decimation can break BANNON_K26 playback (FK-measured
  frame conversion is joint-sensitive), morph targets / attire parts,
  and the "crushed-body" fix from PR #353 — skinqa + a live
  Toxin-vs-Locomotive probe after every fighter decimation. Never
  decimate the whole 80-attire library in one PR; do the match bodies
  first.
- **General:** `optimize_gltf --mode=full` demotes to texture-only on
  skinned docs (safe, but silently no geometry win — check the
  `demoted` flag in its output); `decimate.mjs` uses
  `lockBorder: false`, which can open seams at wrists / joints —
  prefer optimize_gltf / decimate_rigs for bodies. Any runtime-built
  asset path must be added to BOTH
  `tools/hosting/build_deploy_tree.py` WHOLE_DIRS and
  `scripts/bundle_apk_assets.cjs`, or it will 404 on the phone while
  working locally (the Wave 5 404 regression).

## 6. What is uncertain (do not present as fact)

- No Wave 5 per-group census exists in the repo; 323k / 233k / 198k
  sum to 754k, not 617k.
- Reference ring GLB tri counts are unmeasured in the repo; the
  120k placed figure is from the re-converted set, not the set the
  brick loads.
- Crowd 198k matches no measured crowd (340k low / 680k medium /
  165k at 110/fan); FIX 3's 110 tris/fan is unverified.
- Fighter tris in the phone_play run are unknown (baseline 68k total
  contradicts full 2K26 bodies at 80k each).
- Shader programs in Wave 5 are unreported (hosted census: 75, budget <60).
- Whether the 23 arena skinned pieces are curtains/cloth/LED rigs, and
  which GLBs they live in, is unstated in the docs found.
