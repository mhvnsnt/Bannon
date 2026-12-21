# Crowd/table fix round 2 — root causes (2026-12-14)

## Verified facts
- **Audience files: 160/160 in mhvnsnt/Bannon-play** `assets/reference/wwe2k26/glb/audience/`
  (connector listing; every name+size matches local pack). Not a missing-file problem.
- **Loader fine:** vendored three r128 + GLTFLoader parse M_01_textured/lod2 and
  9404 table in Node; skinned meshes, materials, maps, UVs all present.
  Crowd brick loads same-origin relative `assets/reference/wwe2k26/glb/audience/`
  (no raw.githubusercontent), LOD bake shares LOD0 materials correctly, no
  instance-color washing in real mode.
- **Body textures are pale by source:** M_01 body atlas = flat light-grey shirt
  quadrant (tint base in 2K, no tint wired here), grey jeans, skin arms.
  Avg (184,171,164). Real fans will read grey-shirted until per-fan shirt tint
  (shader mask) is wired upstream — noted, not faked with whole-body tint.

## Crowd root cause: stale bricks flip mode back to procedural
Crowd brick defaults `2k-real`, but two later/duplicate bricks force `'2k'`:
1. Duplicate `applyArena` brick (~offset 4.46M): `var want = crowdMode || '2k'`
   + stale comment "NEVER force 2k-real… only C_00 child body in hand".
2. Show-assembly default def (~11.67M): `crowd:{def:'RAW',mode:'2k'}` applied
   via `setCrowdMode(def.arena.crowd.mode)` at match setup.
Patch v1 polled only until ready then stopped; match-start flip restored the
old pale procedural mannequins. That is exactly what proof screenshots showed
(unlit MeshBasicMaterial old crowd = pale cream; real standard-material fans
in this dark arena would read dark, not pale).

## Table root cause: wrong model, black in source
9404 announcer desk texture avg RGB (35,32,34), emissive avg (4,2,3) — near-black
by design. Dark slab was the correct render of the wrong pick.

## Lighting
Arena ambient intentionally near-black (0x1a1a24 @0.22, hemi 0.38) — fighters/
props/crowd far from key read dark. Tan rectangles on tron = arena-kit screen
panels without their movie texture wired (upstream arena assembly, not crowd).

## Fixes applied (mspawn.html only, rebuilt 11,994,421 B, prefix byte-identical)
- `crowd_real_patch.js` v2: permanently wraps `setCrowdMode` on both
  BANNON_CROWD_2K and BANNON_2K_CROWD remapping '2k'/'auto' -> '2k-real';
  1s guard never stops (re-assert mode, hide old __crowdIMs + KayKit members
  when real ready, rebuild if fans=0, retry on error); crowd materials lifted
  via emissiveMap=map @0x5a5a5a; modest hemisphere+ambient fill lights added.
- Builder TABLE card -> wood `table_medium.gltf.glb` (avg 153,133,119);
  placed props self-lift via emissiveMap @0x3a3a3a; selection highlight kept.
- `node --check` passes both scripts.

## Upstream fixes still owed in shipped game
1. Delete/fix stale `applyArena` duplicate + show def `mode:'2k'` -> '2k-real'.
2. Per-fan shirt tint shader (grey quadrant mask) for varied crowd colors.
3. Tron screen panels: wire movie texture or hide panels.
4. ensureRealAssets per-body failure tolerance (from CROWD_WIRING_FIX.md).

## Proof gate
Upload rebuilt mspawn.html, QUICK FIGHT, wait 60s: console
`[MSPAWN crowd] real crowd ready`, textured seated fans (grey shirts, skin,
dark hair — not pale mannequins), BUILD place TABLE = wood table at scale.
