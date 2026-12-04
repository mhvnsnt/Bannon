#!/usr/bin/env python3
"""Drop a mesh (and its scene node) from a merged YOBJ GLB.

Use case (proven 2026-11-22 by a hide-test render): brodie_lee_40104's
mesh[21] sub01_yDefault is an unskinned flat-dark-gray shell spanning the
whole robe region whose front surface pokes through the robe mesh,
rendering as light-grey rectangular patches on the robe front. Hiding it
removes the patches and the robe stays complete — the mesh is redundant
(a jacket-trim placeholder with no diffuse binding in its param records).
Dropping it is the fix; the robe texture itself is clean.

Removal is structural: the mesh leaves meshes[], its node leaves nodes[],
and all index references are re-pointed (mesh refs > removed in nodes,
node refs > removed in scenes/nodes-children/skins-joints). The mesh's
material/accessors/bufferViews stay in the file as orphans (valid glTF,
~10KB) — removing them would churn more indices for no benefit.
The gate's A4 count drops by one: see INTENTIONAL_REMOVED in
yobj_gate.py / verify_gate_jboy.py.

Usage: python3 drop_mesh.py <glb> <mesh_name>
Writes the GLB in place (original kept as *.glb.bak if not present —
for 40104 the .bak is the ORIGINAL pre-repair GLB; the dropped-mesh
version is derived from the pass-3 repaired GLB).
"""
import json
import shutil
import struct
import sys


def drop(path, mesh_name):
    d = bytearray(open(path, "rb").read())
    ln = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(bytes(d[20:20 + ln]))
    bin_off = 20 + ln + 8
    blen = struct.unpack_from("<I", d, 20 + ln)[0]
    binary = bytes(d[bin_off:bin_off + blen])

    assert "animations" not in js, "animations present — not handled"
    mi = next((i for i, m in enumerate(js["meshes"])
               if m["name"] == mesh_name), None)
    assert mi is not None, f"mesh {mesh_name} not found"
    users = [i for i, n in enumerate(js["nodes"])
             if n.get("mesh") == mi]
    assert len(users) == 1, f"mesh {mesh_name} has {len(users)} nodes"
    ni = users[0]
    node = js["nodes"][ni]
    assert not node.get("children"), "mesh node has children — not handled"
    assert all(ni not in n.get("children", [])
               for n in js["nodes"]), "mesh node is a child — not handled"
    assert all(ni not in s["joints"] for s in js.get("skins", [])), \
        "mesh node is a skin joint — not handled"

    # 1. Remove the mesh; re-point mesh refs above it.
    del js["meshes"][mi]
    for n in js["nodes"]:
        if n.get("mesh") is not None and n["mesh"] > mi:
            n["mesh"] -= 1
    # 2. Remove the node; re-point node refs above it.
    del js["nodes"][ni]
    for sc in js.get("scenes", []):
        sc["nodes"] = [x - 1 if x > ni else x
                       for x in sc["nodes"] if x != ni]
    for n in js["nodes"]:
        if "children" in n:
            n["children"] = [x - 1 if x > ni else x for x in n["children"]]
    for s in js.get("skins", []):
        s["joints"] = [x - 1 if x > ni else x for x in s["joints"]]
        if "skeleton" in s and s["skeleton"] > ni:
            s["skeleton"] -= 1

    # 3. Rebuild the GLB container (JSON length changed; BIN untouched).
    jb = json.dumps(js, separators=(",", ":")).encode()
    jb += b" " * (-len(jb) % 4)
    total = 12 + 8 + len(jb) + 8 + len(binary)
    out = struct.pack("<III", 0x46546C67, 2, total)
    out += struct.pack("<II", len(jb), 0x4E4F534A) + jb
    out += struct.pack("<II", len(binary), 0x004E4942) + binary

    import os
    if not os.path.exists(path + ".bak"):
        shutil.copy2(path, path + ".bak")
    open(path, "wb").write(out)
    print(f"dropped mesh[{mi}] {mesh_name} + node[{ni}] from {path}")
    print(f"  meshes now {len(js['meshes'])}, nodes now {len(js['nodes'])}")


if __name__ == "__main__":
    drop(sys.argv[1], sys.argv[2])
