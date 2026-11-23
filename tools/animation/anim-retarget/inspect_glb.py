#!/usr/bin/env python3
"""Dump GLB structure: skins/joints, meshes, materials, node names."""
import json
import struct
import sys


def load_glb(path):
    with open(path, "rb") as f:
        data = f.read()
    magic, version, length = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67, f"not a GLB: {path}"
    off = 12
    chunks = []
    while off < len(data):
        clen, ctype = struct.unpack("<II", data[off:off + 8])
        chunks.append((ctype, data[off + 8:off + 8 + clen]))
        off += 8 + clen
    js = json.loads(chunks[0][1].decode("utf-8"))
    return js


def main():
    for path in sys.argv[1:]:
        print("=" * 78)
        print(path)
        try:
            g = load_glb(path)
        except Exception as e:
            print("  ERROR:", e)
            continue
        nodes = g.get("nodes", [])
        skins = g.get("skins", [])
        meshes = g.get("meshes", [])
        mats = g.get("materials", [])
        print(f"  nodes={len(nodes)} skins={len(skins)} meshes={len(meshes)} "
              f"materials={len(mats)} animations={len(g.get('animations', []))}")
        for si, sk in enumerate(skins):
            joints = sk["joints"]
            names = [nodes[j].get("name", f"#{j}") for j in joints]
            print(f"  skin[{si}]: {len(joints)} joints, skeleton root node "
                  f"{sk.get('skeleton')}")
            for n in names:
                print(f"    - {n}")
        mesh_names = [m.get("name", f"mesh#{i}") for i, m in enumerate(meshes)]
        print("  mesh names:", mesh_names[:20])
        mat_names = [m.get("name", f"mat#{i}") for i, m in enumerate(mats)]
        print("  material names:", mat_names[:20])
        # unskinned node names (named-part rigs)
        node_names = [n.get("name") for n in nodes if n.get("name")]
        if not skins:
            print("  node names:", node_names[:40])


if __name__ == "__main__":
    main()
