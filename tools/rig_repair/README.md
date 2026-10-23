# tools/rig_repair — weight-paint repair for any skinned GLB

`rig_repair.py` (numpy + scipy only). It never modifies its inputs and refuses to overwrite its output.

```
python3 tools/rig_repair/rig_repair.py detect MODEL.glb --json report.json
python3 tools/rig_repair/rig_repair.py transfer --limb-separate \
    --target HQ_ORIGINAL.glb --source CANON_58JOINT_RIG.glb --out NEW.glb --report transfer.json
```

detect: zero-weight verts, weight-sum error, NaN, open/boundary edges (holes), non-manifold edges,
disconnected islands, floating parts, and seam tears (verts that share a position but have different weights).

transfer:
1. Re-transfers weights from the source body surface (k-NN inverse-distance, chunked so 1M+ verts fit in memory).
2. Welds the weights: verts that share a position get the same weights, so UV seams can't tear open.
3. Binds small or floating islands rigidly to the body at their attach point.
4. `--limb-separate` finds the highest cut where both arms separate from the body. Every limb ring below that
   cut is bound to its nearest arm or finger bone, which fixes hands glued to the hips and the ghost-hand
   floating chunks. The fused armpit band is assigned to the upper arm.
5. Smooths along the welded topology, normalizes the weights, and limits each vertex to 4 influences.
6. `--cut-fused` (experimental) cuts the triangles bridging arm and torso inside the armpit band and caps the
   openings. It wasn't used for STICK UP: it left 266 open edges.

After transfer, run the rig gate (`rigcheck/rig_check.py`, the same gate used for AshLane, Brutal-Fist and
Bannon) and render before/after stress poses. See `docs/production-bible/RIG_REPAIR_PIPELINE.md`.
