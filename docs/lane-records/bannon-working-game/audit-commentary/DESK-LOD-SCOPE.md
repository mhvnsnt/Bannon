# Desk LOD scope — baked static commentary team (lane i4k, scoping only)

Date: 2026-11-23. Status: SCOPE — no LODs built. The build is a follow-up lane's job,
based on post-#440 head (the LOD0 files + brick land in PR #440).

## LOD0 baseline (measured, not estimated)

All 8 baked figures in PR #440 (`assets/reference/wwe2k26/glb/arena/`, branch
`muse/announce-desk-2k26` @ `b19da95d`) are byte-identical to the bake workdir
(`bannon-crowd-arena-program/announce-desk/baked/`, blob SHAs verified 8/8).
Tri counts read from each file's JSON chunk; the bake preserves the source
tri counts exactly (Cole baked 70,990 = Cole source default 70,990).

| Figure | File (PR #440) | Tris | Head | Body | Bytes |
|---|---|---|---|---|---|
| Michael Cole (seated) | desk_cole_seated.glb | 70,990 | 26,624 | 44,366 | 1,554,676 |
| Corey Graves (seated) | desk_graves_seated.glb | 72,143 | 24,455 | 47,688 | 1,607,188 |
| Cody Callahan sober (seated) | desk_cody_sober_seated.glb | 18,000 | — (single mesh) | 18,000 | 649,792 |
| Cody Callahan stressed (seated) | desk_cody_stressed_seated.glb | 18,000 | — (single mesh) | 18,000 | 633,912 |
| Booker T (seated, alternate) | desk_booker_seated.glb | 81,028 | 29,104 | 51,924 | 1,755,640 |
| Wade Barrett (seated, alternate) | desk_wade_seated.glb | 78,337 | 27,787 | 50,550 | 1,830,848 |
| John Cone (standing) | desk_cone_standing.glb | 68,830 | 26,549 | 42,281 | 1,486,136 |
| Mike Rome (standing) | desk_rome_standing.glb | 77,082 | 28,465 | 48,617 | 1,677,496 |
| **All 8** | | **484,410** | | | **11,195,688** |
| **In-scene at once (5)** | Cole + Graves + Cody (one suit) + Cone + Rome | **307,045** | | | |
| **In-scene + hidden 2nd suit** | | **325,045** | | | ≈ the "~330k" figure in #440/#456 |

Head = M_Head, M_Hair, M_EYE, M_Head_Caruncle, M_Tongue, M_Teeth, M_MouthBag,
M_transB_eyelash, M_Glasses (34–39% of each 2K figure). Cody's suits are a
single fused mesh (`body_xfer`, Tripo) — no head/body split is possible.
Furniture (0006 table 7,197t + cover + monitors + lights + chairs) is ~8.4k
total and is NOT in this scope.

## The ladder — j2's, applied per figure

Same method as PR #456 (the LOD implementation): Blender COLLAPSE decimate,
per-part body/head ratios, geometry-only GLBs sharing the LOD0 materials
(same UVs). Meshopt is NOT used — j2 proved it collapses torsos and destroys
feet at ≤3%. The desk figures are baked STATIC (no skeleton, no
JOINTS/WEIGHTS), so the decimate is simpler than the crowd path: no skin to
preserve. The j2 script (`phone-speed/measure/decimate_skinned.py`) works
as-is; only the mesh classification changes (crowd `_b0`/`_h0` names → the
2K `M_*` names above).

Ratios (body/head) and distance thresholds are j2's, unchanged:
L1 0.12/0.12, L2 0.06/0.04, L3 0.06/0.03, L4 0.04/0.03; LOD5 clamps to LOD4.
Thresholds [52, 40, 28, 16, 4] m: LOD0 <4 m, L1 4–16, L2 16–28, L3 28–40,
L4 40–52, LOD5 >52.

Projected tris per figure (ratio × measured head/body split):

| Figure | LOD0 | L1 (12%) | L2 (6/4%) | L3 (6/3%) | L4 (4/3%) |
|---|---|---|---|---|---|
| Cole | 70,990 | 8,519 | 3,727 | 3,461 | 2,574 |
| Graves | 72,143 | 8,657 | 3,839 | 3,595 | 2,642 |
| Cody (either suit) | 18,000 | 2,160 | 1,080 | 1,080 | 720 |
| Cone | 68,830 | 8,260 | 3,599 | 3,333 | 2,487 |
| Rome | 77,082 | 9,250 | 4,056 | 3,771 | 2,799 |
| Booker | 81,028 | 9,723 | 4,279 | 3,988 | 2,950 |
| Wade | 78,337 | 9,400 | 4,144 | 3,867 | 2,856 |
| **In-scene 5** | **307,045** | **36,846** | **16,301** | **15,240** | **11,222** |
| **All 8** | **484,410** | **55,969** | **24,724** | **23,095** | **17,028** |

Expected live saving (in-scene 5, vs 307,045 LOD0):
all-L1 saves ~270k (8.3×); all-L2 saves ~291k (18.8×); all-L4 saves ~296k
(27.4×). The desk sits ~7 m from ring centre, so on the broadcast/hardcam
view it will typically tier L1–L2 — the build lane measures the actual
camera-to-desk distances from the engine's presets and confirms the mix
before quoting a live number. (For scale: arena + crowd after j2 is ~213k;
desk LODs at L1–L2 take the desk from ~307k to ~16–37k — most of the
remaining distance toward the 150k whole-scene budget, which the crowd
alone already exceeds at phone-low.)

## What the build lane does

1. **Generate 32 files** — 8 figures × 4 tiers, `<base>_lod1..4.glb`
   (e.g. `desk_cole_seated_lod1.glb`) in
   `assets/reference/wwe2k26/glb/arena/` next to the LOD0s. Geometry-only
   (0 materials/textures/images); the brick shares each figure's LOD0
   materials. Estimated total size ~2–4 MB (the LOD0 files are 0.6–1.8 MB
   each because they carry the textures; the LODs don't).
2. **Brick work** — `tools/arena/BANNON_ANNOUNCE_DESK.html`: add the LOD
   selector (`lodForDistance` + `LOD_THRESHOLDS`, same thresholds as the
   crowd brick), background tier loading (LOD0 gates ready), re-tier when
   the camera moves >5 m (throttled 1/5 s, mirroring crowd v1.4.0), kill
   switches (`window.DESK_LOD=false`, `window.DESK_LOD_MAX`). Splice into
   BOTH engine files, byte-identical.
3. **Validate like j2** — tri bands per tier, geometry-only check, and a
   Blender render per tier per figure (feet survive, no torso collapse, no
   welded thigh gaps — the seated pose puts bent knees/thighs close
   together, which is the main decimate risk here). Harness checks in the
   announce-desk truth harness.
4. **Deploy: no change needed** — `assets/reference/wwe2k26/glb/arena` is
   already in `WHOLE_DIRS` in BOTH `tools/hosting/build_deploy_tree.py`
   and `scripts/bundle_apk_assets.cjs` at head 09eb8c99, so LOD GLBs placed
   there ship automatically. Re-verify at build time.

## Notes / risks

- **Cody's suits** are one fused mesh each: the head ratio can't apply, so
  they take the uniform body ratio (L1 2,160 → L4 720). At L4 a 720-tri
  Cody is a blob — consider capping Cody at L2/L3 (he's only 18k at LOD0;
  the saving from L2→L4 is 360 tris). Only one suit draws at a time, but
  both files load, so both need LODs.
- **Alternates (Booker/Wade)** load only on `setSeatOccupant` — their LODs
  are completeness, not live saving. Still scope them (same 4 tiers each)
  so a seat swap never jumps to an un-LODd figure.
- **M_Glasses on Cole** is 520 tris (head bucket) — ~16 tris at L4. Fine
  to keep; dropping it at L4 is the build lane's call.
- **Hair** (M_Hair 5–10k tris per figure) decimates hard at head ratios —
  check for bald patches / scalp show-through in the per-tier renders.
- **No live posing.** The desk team stays baked static until #378
  (universal-rig re-rig). These LODs are static-geometry tiers of the
  baked poses; nothing here depends on or enables live posing.
- **Out of scope:** furniture LODs (~8.4k total — small; the 0012 desk
  chairs are separate from the arena chair-LOD program), impostors, any
  fan-cap or budget change (the coordinator owns the budget call).
- **Dependency:** PR #440 must merge first. Base the build PR on
  post-#440 head; the LOD0 blob SHAs in this doc are the #440 versions.
