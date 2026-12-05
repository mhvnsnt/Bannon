#!/usr/bin/env python3
"""diag_indexed.py — measure posed seam gaps by MESH INDEX.

Needed because scan_seam.py / repair_seams_general.py key meshes by
NAME: on chris_jericho_retro_22 a duplicate sub00_yCS_skin mesh
(index 24, a 2 cm face patch) overwrites the real head (index 0), so
the scan never formed the sub00<>sub02/sub03 neck/delt pairs and the
repair never touched them — leaving small black diamonds at the
inner shoulder tops after an otherwise-clean repair.

Reuses scan_seam.py's posing + pair_gap (same idle pose, same
definitions); only the mesh addressing differs (index, not name).

Usage: diag_indexed.py <glb> <idx_a> <idx_b> [<idx_c> <idx_d> ...]
Prints one JSON line per pair.
"""
import json
import os
import sys

sys.path.insert(0, os.path.expanduser(
    "~/workspace/bannon-model-sweep/scan-seam/work"))
import scan_seam as ss  # noqa: E402
import scan_poke as sp  # noqa: E402  (already on path via scan_seam)


def main():
    path = sys.argv[1]
    idxs = [int(x) for x in sys.argv[2:]]
    assert len(idxs) % 2 == 0, "pairs of indices expected"
    pose = json.load(open(ss.POSE_DEFAULT))
    js, blob = sp.read_glb(path)
    S, applied = ss.skinning_matrices(js, pose)
    meshes = js["meshes"]

    def posed_mesh(i):
        m = meshes[i]
        prims = [p for p in m["primitives"]
                 if "JOINTS_0" in p["attributes"]]
        assert prims, f"mesh {i} has no skinned prim"
        bp, pp, _ = ss.pose_prim(js, blob, prims[0], S)
        return bp, pp

    cache = {}
    for k in range(0, len(idxs), 2):
        a, b = idxs[k], idxs[k + 1]
        if a not in cache:
            cache[a] = posed_mesh(a)
        if b not in cache:
            cache[b] = posed_mesh(b)
        g = ss.pair_gap(cache[a][0], cache[a][1],
                        cache[b][0], cache[b][1])
        out = {"pair": f"#{a} {meshes[a]['name']} <> "
                       f"#{b} {meshes[b]['name']}"}
        if g is None:
            out["result"] = "not adjacent (<5 seam verts)"
        else:
            out.update(g)
        print(json.dumps(out), flush=True)


if __name__ == "__main__":
    main()
