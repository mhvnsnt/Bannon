# C-ANIM Lane Report — Animation-Clip Adjudication + Strip

**Batch:** 19 Tripo files carrying stray embedded animation clips (`~/workspace/bannon-model-sweep/scan-anim-carriers.csv`).
**Base:** `main @ 9ecf777b` (`9ecf777b3d55d3487a2dfa240abec94ee52f7c45`), verified 2026-11-24.
**Branch / PR:** `muse/sweep-anim-strip` — see "Push" below. **Not merged** (parent merges after origin verification).
**Method:** U5 precedent (`~/workspace/bannon-unscanned-u5/REPORT.md`): render frame-1 (clip applied) front+threeq+back + rest pose (clip stripped, local copy only); the render is the verdict. Shredders: strip `animations` from the decomp copy, re-compress `gltfpack -cc`, re-decompress + re-gate + KD-tree-verify + re-render + eye-check.

## Verdicts — 5 STRIP, 14 LEAVE_ALONE

The clip, not the channel count, decided it: **all 5 `Idle` (147ch) carriers shred; all 14 `CMU135_04_boxing` (219/150ch) carriers are coherent.** Each file was judged on its own renders.

### STRIP — `Idle` clip shreds the mesh at frame 1 (all 5 fixed, see below)

| File | Evidence (before-renders) |
|---|---|
| `kinpo/kinpo_attire01.glb` | Legs melted into a displaced flesh slab, boots merged/displaced, knee torn; upper body coherent. Rest: clean T-pose (green jacket, pleated skirt, boots). |
| `kronos/kronos_attire01.glb` | Severe shred — lower body smeared into a layered slab, feet displaced, right arm a stretched slab, chest torn. Rest: clean T-pose (bearded mohawk man, black trunks, gold belt, barefoot). |
| `kronos/kronos_attire02.glb` | Same pattern — lower body slab, boots displaced, arms stretched slabs, back torn. Rest: clean T-pose (spiky-haired muscled man, gold pants, brown boots). |
| `purple_rain/purple_rain_attire01.glb` | Lower body shredded — legs smeared into displaced slabs, boots displaced into a flat mass (clearest in back view). Rest: clean T-pose (purple ruffled outfit, black boots). |
| `skull/skull_attire01.glb` | Lower body shredded — legs smeared into displaced slabs, boots displaced. Rest: clean T-pose (skull face paint, camo pants, black boots). |

### LEAVE_ALONE — `CMU135_04_boxing` maps coherently (carrying but benign)

| File | Clip | Evidence |
|---|---|---|
| `awa_pop/awa_pop_attire02.glb` | boxing 219 | Clean boxing lunge (blue swimsuit, guard up). Rest clean T-pose. |
| `bruno/bruno_attire02.glb` | boxing 219 | Clean boxing lunge (dreadlocks, tattoos, blue pants). Blue patch on left upper arm is painted design (identical on rest). |
| `buffalo_bill/buffalo_bill_attire03.glb` | boxing 219 | Clean boxing stance (hooded red embroidered coat, braids, gold chains). |
| `cain_elias/cain_elias_attire01.glb` | boxing 150 | Clean boxing lunge/run (bandana, sunglasses, fur-collared vest; chainsaw held across body in the pose). Rest A-pose. |
| `cornerstone/cornerstone_attire01.glb` | boxing 219 | Clean boxing lunge (gold chain, bull belt buckle). |
| `kevin/kevin_attire01.glb` | boxing 219 | Clean boxing stance (black shirt, patterned shorts). |
| `vain_abel/vain_abel_attire01.glb` | boxing 219 | Clean boxing stance (masked, black/purple drip paint). |
| `vain_abel/vain_abel_attire02.glb` | boxing 219 | Clean boxing stance (bald, purple flame vest). |
| `vain_abel/vain_abel_attire03.glb` | boxing 219 | Clean boxing stance (shirtless, purple/black mask, flame shorts). Facing probes disagreed on axis — a side view was rendered too; pose reads correctly from the side. |
| `vain_abel/vain_abel_attire04.glb` | boxing 219 | Clean boxing stance (purple mask, shirtless, black/purple pants). |
| `yukihyo/yukihyo_attire01.glb` | boxing 219 | Clean boxing stance (white tiger mask, leopard-print trunks/boots). |
| `yukihyo/yukihyo_attire02.glb` | boxing 219 | Clean boxing stance (lynx-man, spotted pants/boots). |
| `yukihyo/yukihyo_attire03.glb` | boxing 219 | Clean boxing stance (white tiger-man, spiked armor). |
| `zui/zui_attire01.glb` | boxing 150 | Clean boxing stance (bald tattooed monk, prayer beads, orange sash, sandals). |

## Fixes (5/5 FIXED, all eye-checked after)

Each fixed file: `animations` key removed (verified absent), re-compressed `gltfpack -cc`, staged in `fixed/`. After-renders (front+threeq+back) eye-checked: shred gone, rest pose restored, no other change.

| File | Fixed bytes | KD-tree max (mm, both ways) | Δtris / Δverts | Gate before → after (corrected) | Corrected C3 |
|---|---|---|---|---|---|
| kinpo_attire01 | 18,384,168 | 0.092 / 0.092 | 10 / 5 | WARN/PASS/PASS → WARN/PASS/PASS, PASS | PASS 1.0–1.0 |
| kronos_attire01 | 17,455,792 | 0.091 / 0.092 | 6 / 3 | PASS/PASS/PASS → PASS/PASS/PASS, PASS | PASS 1.0–1.0 |
| kronos_attire02 | 18,522,764 | 0.092 / 0.092 | 2 / 1 | PASS/PASS/PASS → PASS/PASS/PASS, PASS | PASS 1.0–1.0 |
| purple_rain_attire01 | 17,068,212 | 0.092 / 0.092 | 8 / 5 | PASS/PASS/PASS → PASS/PASS/PASS, PASS | PASS 1.0–1.0 |
| skull_attire01 | 22,711,712 | 0.094 / 0.094 | 0 / 0 | PASS/PASS/PASS → PASS/PASS/PASS, PASS | PASS 1.0–1.0 |

(KD-tree: 50k samples each direction; pass bar max ≤ 0.5mm, 0% > 0.5mm. Δtris/Δverts are gltfpack's degenerate-triangle/duplicate-vertex weld — 2–10 tris out of ~1.9M at 0.09mm max displacement. Purple_rain/skull deltas in `work/fixes.jsonl`.)

## Verification notes (two driver bugs found and fixed in-lane)

1. **`fix_strip.py` `gate()` crashed on every file** (`TypeError: list indices must be integers...`): `gate_crush.py --json` writes a *list* of per-file results; the wrapper did `res["_exit"] = ...` on it. Fixed by wrapping the list as `{"results": [...]}`.
2. **Raw `gate_after` is not measurable on the gltfpack output** — `gltfpack -cc` stores positions as uint16 + node scale/translation (`KHR_mesh_quantization`) and weights as uint8-normalized. `gate_crush.py` reads raw accessor values (no node TRS, no `normalized` division), so it reported C1 INCONCLUSIVE (body height 16,274 raw units), C2 SKIP (0 verts in meter-scale bands), C3 FAIL (max sum 255.0). These are **encoding artifacts, not mesh defects**: the corrected C3 check (honors `normalized`) passes at exactly 1.0/1.0, and re-gating an unquantized float32 copy (`work/unquantize_fixed.py`: bakes node TRS into float32 positions, /255 weights) reproduces the before-gate exactly on all 5 files (see `work/verify2.jsonl`, merged into `work/fixes.jsonl` as `gate_after_corrected` / `no_regression: true`). The shipped fixed files are standard spec-conformant `gltfpack -cc` output — Blender/three.js apply the node scale, proven by the clean after-renders.
3. **`fix_strip.py` `verify_c3()` was calling `verify_c3_normalized.py`'s `main()`**, which audits a hardcoded file list and ignores its argv — the `c3_before`/`c3_after` fields in early fix records are that hardcoded output, not per-file results. Fixed to call `check_c3(glb)` directly; the true per-file C3 verification is in `work/verify2.jsonl` / the merged fix records.
4. **KD-tree count rule was too strict**: exact triangle-count equality fails on gltfpack's degenerate-triangle removal (2–10 tris). Relaxed to allow Δ ≤ 50 tris/verts with the 0.5mm distance bar unchanged (`work/kdtree_compare.py`).
5. **Downloads**: HTTP/2 stream CANCEL from the peer hit repeatedly (buffalo_bill 3x, vain_abel01 3x, yukihyo01 5x — failed a whole 5-attempt run, succeeded on retry). Retries are 5 attempts with backoff [5,10,20,40,60]s.

## Renders

- Before (frame-1 clip pose): `renders/before/<name>_true_{front,threeq,back}.png` (+ `side` for vain_abel_attire03)
- Rest pose: `renders/rest/<name>__rest_true_front.png`
- After (fixed): `renders/after/<name>_true_{front,threeq,back}.png`
- All renders: Cycles CPU, 768x1024, 16 samples + persistent data, real 2K26 idle pose. Before-renders and after-renders use identical settings, so they are directly comparable.

## Records

- `work/meta.jsonl` — shipped paths + blob SHAs (main @ 9ecf777b) + clip/channels
- `work/adjudications.jsonl` — per-file SHA-verified fetch + render records
- `work/verdicts.jsonl` — per-file verdict + evidence + render paths
- `work/fixes.jsonl` — per-file fix records (strip, gltfpack, KD-tree, gates, corrected verification)
- `work/verify2.jsonl` — corrected after-gate + C3 verification per fixed file
- `work/facing.json` — facing probe results

## Push

- **PR #587**: https://github.com/mhvnsnt/Bannon/pull/587 — "Sweep C-ANIM: strip stray animation clip from 5 GLBs"
- Branch: `muse/sweep-anim-strip`, head commit `6b77ce9a` (tree `c0ea1226`), base main `5b9faa6b` at push time.
- Main had moved from `9ecf777b` to `5b9faa6b` before the push; all 5 pushed files' base blobs were re-verified unchanged at the new head (base guard OK), and all 5 new blob SHAs were verified on origin via the compare API (5/5 match).
- 5 files changed (the 5 stripped Idle carriers); left-alone files untouched. **Not merged** — parent merges after origin verification.
