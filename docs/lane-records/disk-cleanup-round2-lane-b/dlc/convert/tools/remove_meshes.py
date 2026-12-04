#!/usr/bin/env python3
"""Remove named meshes from a GLB (in place).

Used for the Chep AJ June '02 default: the .mdl ships elbow-pad +
necklace meshes (Object4/5/6) that the game hides for that attire — the
modder's own in-game screenshot shows bare arms and no necklace. Removing
them from the GLB matches the in-game look. Run BEFORE texture_glbs.py so
no orphan materials/textures are embedded.

Removes the mesh entries, clears the 'mesh' key on nodes that referenced
them (nodes stay — avoids joint-index remapping), and remaps the remaining
nodes' mesh indices. Accessors/bufferViews of the removed meshes stay as
harmless orphans in the BIN (a few KB).
"""
import json
import struct
import sys


def main():
    path, *names = sys.argv[1:]
    drop = set(names)
    data = open(path, "rb").read()
    jlen = struct.unpack("<I", data[12:16])[0]
    js = json.loads(data[20:20 + jlen])
    meshes = js["meshes"]
    keep = [m for m in meshes if m["name"] not in drop]
    removed = [m["name"] for m in meshes if m["name"] in drop]
    old_to_new = {}
    for new_i, m in enumerate(keep):
        old_i = meshes.index(m)
        old_to_new[old_i] = new_i
    for node in js.get("nodes", []):
        if "mesh" not in node:
            continue
        if node["mesh"] in old_to_new:
            node["mesh"] = old_to_new[node["mesh"]]
        else:
            del node["mesh"]
    js["meshes"] = keep
    j = json.dumps(js, separators=(",", ":")).encode()
    j += b" " * (-len(j) % 4)
    # BIN chunk unchanged: starts right after the JSON chunk.
    bin_off = 20 + jlen
    bin_chunk = data[bin_off:]
    total = 12 + 8 + len(j) + len(bin_chunk)
    with open(path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(j), 0x4E4F534A))
        f.write(j)
        f.write(bin_chunk)
    print(f"{path}: removed {removed}, {len(keep)} meshes remain")


if __name__ == "__main__":
    main()
