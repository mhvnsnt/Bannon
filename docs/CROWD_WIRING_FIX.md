# Crowd wiring fix — why pale blocky mannequins despite 160 packed audience GLBs
Date: 2026-12-14. Source read: BANNON_v150.html crowd brick (BANNON_CROWD_2K v1.4.0-2kcrowd-real, ~offset 9.43M) + packed tree check.

## What the game actually requests (correct paths)
- `REAL_GLB_DIR = 'assets/reference/wwe2k26/glb/audience/'` — matches packed tree exactly.
- BODY_REGISTRY: 32 entries (M_00..M_06 +h1/h2, F_00..F_03 +h1, C_00..C_02), all `status:'present'`, LOD0 = `<id>_textured.glb` (real materials/textures, verified in GLB: 2 materials, 3 images).
- LOD tiers: `lodGlbFor` swaps `_textured` -> `_lod1..4.glb` (geometry-only, no materials; bake shares LOD0 materials via matOverride). Distance tiers: LOD0 <4m, 1: 4-16m, 2: 16-28m, 3: 28-40m, 4: 40-52m.
- Packed check: all 32x5 = 160 files present in `~/workspace/bannon-pack/assets/reference/wwe2k26/glb/audience/`. No missing registry file locally.

## Why it still looked blocky/pale (three stacked causes)
1. **Old crowd stays up while real loads — and forever on any failure.**
   `onArenaBuilt()`: if mode is real and `realAssets.state !== 'ready'`, old crowd (`window.__crowdIMs`, engine instanced primitives) stays visible. `ensureRealAssets()` is **all-or-nothing**: one failed body of 32 (404, bake throw e.g. missing `_b0/_h0` mesh) sets `state='error'`, callback `ok=false`, no swap ever happens. No retry is triggered from the error path by itself.
2. **Persisted mode can pin procedural.** `readMode()` trusts `localStorage['bannon_crowd_mode']` first; a stored `'2k'` (or `bannon_crowd_2k='0'` disabling the brick) keeps procedural/old crowd regardless of packed assets.
3. **Far LODs read as mannequins.** Most seats are 16-52m from broadcast cam = LOD2-4 (~154/138/107 tris, decimated). Correct system, but at proof distance they look pale/blocky, especially before tiers finish loading (clamp to highest loaded).

Not the cause: wrong path, textured-vs-lod naming, or instancing material — registry, dir, matOverride sharing, and InstancedMesh bake are all wired correctly in code.

## Fix applied (small, safe, mspawn.html only)
`mspawn/crowd_real_patch.js`, injected before the builder in rebuilt `index_mspawn.html` + `mspawn.html`:
- Forces `bannon_crowd_mode='2k-real'`, clears `bannon_crowd_2k='0'`, sets `window.BANNON_CROWD_MODE='2k-real'`.
- Caps `window.CROWD_LOD_MAX=2` (no LOD3/4 mannequins; LOD2 floor ~154 tris with real textures).
- Polls `BANNON_CROWD_2K.status()` 1/s: re-asserts real mode; on `ready` hides old `__crowdIMs` and rebuilds if fans=0; on `error` logs `realAssetsError` and calls `onArenaBuilt()` to retry (ensureRealAssets retries from error state). Stops after 120 tries.

## Exact fix still needed in shipped game code (parent/upstream)
1. `ensureRealAssets`: per-body failure tolerance — build with bodies that loaded (assignBody already weights present-only; extend to loaded-only), log missing, never all-or-nothing.
2. Error path: schedule retry with backoff + surface `realAssetsError` in HUD/console once.
3. Default `CROWD_LOD_MAX=2` on phone quality, or raise LOD3/4 decimate ratios.
4. Verify on Bannon-play that all 160 files actually uploaded (local pack complete != repo complete); one 404 there reproduces cause #1 exactly. Check via `BANNON_CROWD_2K.status()` -> `realAssets`, `realAssetsError`, `lodTierMix`, `fans`.

## Proof gate
Load rebuilt mspawn.html on Bannon-play, QUICK FIGHT, wait for `[MSPAWN crowd] real crowd ready` console line, screenshot: textured seated fans, no pale mannequins, old crowd hidden.
