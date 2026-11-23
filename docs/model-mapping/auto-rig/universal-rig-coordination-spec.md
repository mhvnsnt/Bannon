# COORDINATION SPEC — new models target the universal rig directly

**For:** the Tripo wire-up lane, the landing / conversion lanes, and any lane
that brings a NEW model into the Bannon repo (2K26 stock Tier-4, pre-extracted
`.mcd`s, pwm-free mods, Tripo generations, Sketchfab rips, era builds).
**Relayed by:** the working-game coordinator (this lane cannot message you
directly).

## The rule

**No model lands on a non-175 rig from here on.** Every new conversion
targets the 175-joint 2K26 universal rig directly, at conversion time — do
not land a model on its source rig and queue it for a later re-rig wave.
The re-rig waves (§3 of `PLAN.md`) exist only for the 371 already-wired
files that predate this rule.

**Already covered — do NOT re-convert:** the tilt-fix 44 (PR #338, merged),
Locomotive 7 (PR #302), Sting 7 (PR #315), and Vader VPW2 2000 are already
on the 175 rig. If your queue contains any of those 59 files, skip them.
Full list: `INVENTORY.json` (class `DONE` / `VERIFY`) in
`~/workspace/bannon-working-game/universal-rig/`.

## Which rig

- **The rig:** the 2K26 universal 175-joint core (PR #217's rig), male
  variant by default. Canonical reference: the ZYX-fixed Cody.
- **Core joint list (in repo):** `tools/rigging/auto-rig/core175.json`
  (175 names). The output's joint set must EQUAL this set (V1).
- **Skeleton reference (in repo):**
  `tools/rigging/auto-rig/skeleton_ref_26.json`.
- **Reference GLB (skeleton + IBM donor):** the fixed-Cody GLB,
  `~/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb`
  (workspace file — ask the coordinator for a copy if you don't have it).
  **Verify it is UPRIGHT before use** (FK: J_Head y ≈ 1.776 m,
  J_Foot y ≈ 0.099 m). Fallback donor: any merged on-175 GLB in the repo,
  e.g. `assets/models/2k26/locomotive/locomotive_albert_1999.glb`
  (verified 175/175, upright) — the skeleton + IBMs are verbatim from the
  same reference.
- **Female characters:** 2K26's female variant differs on 70 joints
  (fingers ~0.85×, shoulders narrower, torso helpers). The female
  reference bind pose is not built yet (PLAN.md §6 flag 4). Until it is,
  retarget female characters against male Cody and flag the file in your
  report — do NOT hold the landing for it.

## Which pipeline

Follow `docs/model-mapping/auto-rig/locomotive-perfected-template.md`
(in the repo) — the exact repeatable pipeline. Tools are in the repo at
`tools/rigging/auto-rig/` (post-PR #337):

1. **Measure first:** joint names vs core175, weight mass per joint, FK
   rest positions, frame (upright vs inverted — measure, never assume).
2. **Retarget:** `retarget_named.py <fixed-cody.glb> <src.glb> <out.glb>
   --core core175.json --map-out <out.glb.map.json>` — identity →
   ancestor → position (upright sources only) → strip `vector` → stray
   repair (upright only) → merge to top-4 + renormalize. Skeleton + IBMs
   verbatim from the reference. Mesh bytes identical. Morph targets
   remapped; animations dropped.
   - `.pac` sources: add the v7 shoulder repair
     (`repair_pac_shoulder.py`; `find_spikes.py` < 0.07 m is the arbiter;
     NEVER hard-cut weights).
   - KoC2 sources: `repose_koc2.py` first (T→A pose) + F1/F2 fingers
     (the tilt-fix D1-redo treatment — NOT rigid-on-wrist fingers).
   - Static sources (no skeleton): auto-rig onto the 175 rig with
     `transfer_rig.py` universal mode (nearest-surface weights from the
     fixed-Cody donor), then validate as below.
   - Mixamo / GTA / Tekken sources: build the semantic map first
     (analogous to the KoC2 lane's `KOC2_MAP` in `retarget_named.py`),
     and get the map reviewed before running the batch.
3. **Do NOT bend the mesh to a normalized body.** Mesh bytes stay
   identical (V4). Per-body fit is runtime (`CHAR_TARGET_HEIGHT` +
   `BANNON_SCALE_2K` brick + `_modelSeg` measured segment lengths) — see
   PLAN.md §1.2. Record the model's own measurements
   (`measured_height_m`, `scale`, `target_height_m`) in
   `model_sources.json`; do not invent them. Measure true height from the
   SKELETON (FK rest positions), never from POSITION bounds — WH/Tripo
   files carry absurd POSITION bounds (up to ~65,000 m).

## Gates that must pass (every file, no exceptions)

- **V1–V9** (`validate_retarget.py`): 175 joints = core175; IBMs
  byte-identical to the reference; weights sum to 1, no NaN; POSITION
  bytes identical to source; A7 skin-complete (0 zero-weight verts);
  joint-centroid median < 150 mm; rest identity < 1e-5 m; morph targets
  byte-identical.
- **Flip check** (`check_flip_symptoms.py`): CLEAN.
- **Pose test** (`pose_test.py`): flexion is local Y NEGATIVE on this rig
  (X = twist); max displacement < 1.5 m, no blades.
- **Clip playback** (`verify_clip_playback.py`): a real 2K26 clip plays
  without explosion.
- **Gate suite** (A0/A1/A5 ≥99%/A7) + **bind + posed renders, look-checked
  by eye** (posed renders are the arbiter — bind renders alone don't
  count).

## Landing

- PR vs `muse/web-upgrade`, branch only, no merges. Verify base SHAs at
  PUSH time (the head moves every ~20 min during the merge sweep).
- **Update the `rig` field in `model_sources.json` in the SAME PR as the
  GLB** — set it to `175-joint 2K26 universal (<method>, fixed-Cody
  donor)`. PR #338 replaced 44 GLBs without touching the labels and they
  are still stale; do not repeat that.
- New character? Add the `model_sources.json` entry + generator wiring
  per the template's Stage 8 (NEW_CANON only for canon characters; the
  2K bone map is REQUIRED or the model is a frozen statue).
- Do not stage model downloads in the local workspace — disk is OVER
  quota. API blob-fetch per file + immediate cleanup, or work on the
  Oracle VM.

## Questions / conflicts

If a source won't retarget cleanly (missing core joints in a way the
ancestor walk can't cover, a static mesh that auto-rig mangles, a new
skeleton family with no map), do NOT land it on the wrong rig "for now"
— flag it to the coordinator with the measurements and the specific
failure. The program would rather have the file held than landed wrong.
