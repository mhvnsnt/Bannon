# Phone Speed — Arena + Crowd Cost Reduction (lane j2)

**Date:** 2026-11-23 · **Base head:** `2cd0353e` (muse/web-upgrade) · **Method:** measured, not estimated — GLB tri counts from each file's JSON chunk, seat distances from the engine's own `generateSeats`, seated crowns from Blender with the brick's `SEAT_POSE`. Machine-readable numbers: `CROWD_LOD_AUDIT.json` (same dir). Harness: `tools/harness/phone_speed_truth.cjs`.

## The problem (measured)

| Part | Before | Notes |
|---|---|---|
| Real crowd (2k-real default), phone low, 800 fans | **2,480,000 tris** | LOD0 only, ~3,100 tris/fan (the old "~2,100" comment was wrong) |
| Ring kit (default, drawn) | **125,808 tris** | barricade 48,448 (38%) + ropes 48,768 (39%) |
| Chairs, phone low | **19,331 tris** | 205 chairs, all middle LOD |
| **Arena + crowd share at phone low** | **~2.63M tris** | vs a ~150k whole-scene budget |

The live 617k census ran the OLD procedural crowd — the audience GLBs 404 on the live deploy (the `wwe2k26/glb/` dirs were in neither deploy list). A complete deploy without LODs would be ~5M tris. The 2k-real default was a live grenade until this PR.

## What changed (same content, cheaper to draw)

### 1. Crowd LODs — `tools/crowd/BANNON_CROWD_2K_REAL.html` v1.4.0
The LOD selector (`lodForDistance`, thresholds 4/16/28/40/52 m) existed since v1.3.0 but only LOD0 assets existed. LOD1–4 now ship as **geometry-only GLBs** (128 files, 5.7 MB total — no materials/textures; the brick shares each body's LOD0 materials at bake time, same UVs). Generated with **Blender decimate** (per-part body/head ratios), after meshopt was measured and rejected: meshopt's error bound destroys extremities below ~3% (feet gone, torso a diagonal sheet), while Blender at the same tri count keeps a clean box torso, tapered shins, and feet.

| Tier | Ratio body/head | Tris/fan (mean) | Band |
|---|---|---|---|
| LOD0 | — | 3,108 | < 4 m |
| LOD1 | 12% / 12% | 370 | 4–16 m |
| LOD2 | 6% / 4% | 153 | 16–28 m |
| LOD3 | 6% / 3% | 138 | 28–40 m |
| LOD4 | 4% / 3% | 107 | 40–52 m |
| LOD5 | clamps to LOD4 | 107 | > 52 m (no fans there in the default bowl) |

Fans are tiered by camera distance at build and **re-tiered** when the camera moves > 5 m (throttled to 1/5 s) or when a tier finishes loading. LOD0 loads first (gates 'ready'); tiers 1–4 load in the background, 4 files in flight. A tier whose files 404 (older deploy) is skipped, never fatal — tiering clamps to the highest tier actually loaded. Small (body, sector, tier) buckets (< 3 fans) fold into the largest tier bucket of the same body+sector, keeping draw calls bounded. Kill switches: `window.CROWD_LOD=false` (all LOD0), `window.CROWD_LOD_MAX` (cap the tier). `status()` gains `lodEnabled`, `lodHighestLoaded`, `lodMaxAllowed`, `lodTierMix`.

**Cost at phone low (RAW, 800 fans, broadcast cam): 2,480,000 → 166,339 tris (14.9×).** LOD histogram (engine's own seat generator, WIDENED hardcam wedge in effect — the whole camera half of the floor is cleared, ported from Claude's wave-4 fix in #441): [6, 155, 301, 262, 76, 0]. Menu cam: 177,214. Medium (1500 fans): 339,043. (Floor seats 96 → 59 under the widened wedge; the lower tier refills to keep 800 total.)

This PR also syncs `tools/crowd/BANNON_CROWD_2K_REAL.html` with three Claude main-port changes that were already in the engine but not in the tools file: device-based default quality (touch phone → 'low'), the hard-camera-side wedge clear (`BANNON_HARDCAM_DIR`), and the reduced procedural facet counts (~110 tris/fan).

### 2. Ring LODs — ring brick splice (both engine files)
- **Ropes:** 2K26 ships its own low LOD — `_rope_low` (81 tris, same 26-joint skin) was being deleted by `dress()`. It is now kept (the only `*_low` mesh in the whole kit, verified by scan) and swapped in per-rope past 10 m from the camera. Both meshes share the skeleton, so the low mesh follows the same bone posing for free. Ropes: 48,768 → **972 tris** at distance.
- **Barricade:** Blender-decimated LOD1 (24,221t) + LOD2 (12,102t), geometry-only, sharing LOD0 materials by mesh name. (Meshopt could not decimate the flat-shaded steel meshes — they refused below 0.988 ratio; Blender's topology-based decimate broke the floor.) Swapped at 15 m / 30 m from ring centre.
- **Ring kit total: 125,808 → 53,785 (LOD1) / 41,666 (LOD2).** Kill switch: `window.RING_LOD=false`.

### 3. Chair LODs — `tools/arena/BANNON_ARENA_SYSTEMS.html` v1.1.0
2K26's own low chair meshes (arena `_low2` 20t vs `_middle` 148t; stadium `_Low` 13t vs `_Middle` 47t), same GLB, same material, same 0.39 m seat height. Chairs ≥ 12 m from the camera instance the low LOD. Re-bucketing rides on `seatCrowd(true)`, called by the crowd brick's re-tier trigger. **Phone low: 15,594 → 4,982 tris** (broadcast); medium: 23,584 → 9,946. (The widened wedge clears the camera-half floor, so no arena chair is near the broadcast camera — arena_mid 0 at broadcast.) The arena harness §14 gate is updated to the measured model (the old 360+580=940-chair model never matched the seat generator — the real count at medium is 375).

### 4. Ringside scale fix — scale brick splice (both engine files)
Measured (Blender, brick SEAT_POSE, M_00 at 1.75 m): the **real 2K26 seated crown is 1.328 m** vs the scale-table target of 1.35 m (−1.6%, explained by the seat-pose forward lean). Real bodies are the ground truth — no scale change. The actual bug: `rescaleCrowd()` (×1.08, correct for the procedural crowd's 1.25 m crown → 1.35 m) applied **blindly to every mode**, scaling the real fans to ~1.40 m (4% over target). It now skips when `BANNON_CROWD_2K.crowdMode() === '2k-real'`. KayKit mode left unchanged (unmeasured). LOD crowns hold across tiers (1.319–1.334 m, feet on the floor at every tier).

### 5. Deploy lists — the 404 gap
`assets/reference/wwe2k26/glb/arena/` + `audience/` load BY NAME at runtime, so the wired-model scan can never find them. The #441 port of Claude's #355 deploy-files union added `glb/arena` to both lists; `glb/audience` was still missing — this PR adds it to `tools/hosting/build_deploy_tree.py` (WHOLE_DIRS) and `scripts/bundle_apk_assets.cjs` (~66 MB together). Without this, the LODs would 404 exactly like the LOD0 files do today.

## After (phone low, broadcast cam)

| Part | Before | After | × |
|---|---|---|---|
| Crowd (800 fans) | 2,480,000 | 166,339 | 14.9× |
| Ring kit | 125,808 | 41,666 (LOD2) | 3.0× |
| Chairs | 15,594 | 4,982 | 3.1× |
| **Arena + crowd share** | **~2,621,000** | **~213,000** | **12×** |

The 150k whole-scene budget still needs the coordinator's allocation: the arena bowl itself (~241k, 2K19) and the fighters need their own programs (j1b owns the overall budget + the live census). The crowd alone at low is 166k — the split-band option (LOD1 only 4–8 m) would take it to ~125k, at the cost of LOD2 quality at 8 m; kept as an option, not the default.

**Not in these totals — PR #440 announce desk (lane i, open):** a seated commentary team at the real 2K26 desk adds **~330k tris at LOD0 for the people** (baked static seated GLBs — instances of the same fighter GLBs, so no unique geometry beyond the instances) plus **~8.4k tris furniture**. No LODs exist for the desk people yet. 330k LOD0 is material against the ~150k budget — flagged here as a follow-up to scope, not built by this lane: the desk GLBs are baked static seated figures, so the same Blender-decimate ladder (per-part body/head, geometry-only, shared materials) applies directly. The desk poses are baked static because the 2K26 rigs can't be posed live (converter frame bug; live posing returns with the universal-rig re-rig #378) — frozen instances, not animated.

## Renders (eye-checked)
- `renders/M_00_batch_ladder_9m.png` + `_20m.png` — LOD0–LOD4 at 9 m and 20 m. LOD1 excellent; LOD2/LOD3 clean box torsos with tapered shins + feet at 20 m; LOD4 reads as a seated person even at 9 m (its band is 40–52 m), feet survive.
- `renders/F_03_batch_ladder_9m.png` + `_20m.png` — the dress risk: the dress survives as a skirt flap at every tier (no collapse into the legs); boots degrade to white cones at LOD2+ but keep color + position.
- `renders/scale_fix.png` — the scale fix, four figures on the same chair against the 1.35 m target bar (red line): REAL 1.33 m (fixed — just under the bar), REAL ×1.08 1.40 m (the bug — over the bar), PROC 1.25 m (before), PROC ×1.08 1.35 m (the procedural fix, exactly on the bar).
- `renders/arena_wide_broadcast.png` + `arena_wide_ringside.png` — wide arena + ringside compositions: the real 2K19 bowl, the real 2K26 ring kit, and 80 fans at the engine's own seats with the brick's LOD tier per seat (LOD mix [6, 155, 301, 262, 76, 0] across the full 800 (widened wedge) — the 80 rendered are a sample; the full 120-fan scene was OOM-killed on this box, so the render uses 80).

**These are Blender compositions built from the real parts, NOT live screenshots** — the box cannot host the game in Chromium (see "Live verification owed" above). They prove the LOD ladder's visual quality and the scale fix at the measured values; they do not prove the live frame. Copies ship in this PR under `docs/crowd/renders/phone-speed-j2/`.

## Kill switches / fallbacks
- `BANNON_CROWD_2K.setEnabled(false)` — restores the old crowd (unchanged).
- `window.CROWD_LOD=false` — all-LOD0 crowd. `window.CROWD_LOD_MAX=n` — cap the tier.
- `window.RING_LOD=false` — all-high ring kit.
- Missing LOD files (older deploy) clamp to the highest tier present; the build never fails on them.

## Open questions (coordinator's call)
- **j1b overlap:** the working-game lane built its own LOD generator (`gen_lods.cjs`, meshopt, textures kept, ~115 MB) + a draft crowd-brick patch. ONE LOD implementation must land, not two — this PR's is render-validated and geometry-only. The coordinator picks.
- Impostor billboards for LOD3+/LOD4 (2 tris/fan) would save ~25–47k more but need a ruling under Mars's real-models principle — proposed as a v2 follow-up, not in v1.
- 2K19 bowl LODs / static bake (~241k) and fighter LODs are follow-ups owned elsewhere.
- KayKit rescale behavior (×1.08 also applies to KayKit fans) is unmeasured and unchanged.
