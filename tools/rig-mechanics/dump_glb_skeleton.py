#!/usr/bin/env python3
"""Dump skeleton info from a GLB file: skins, joints, names, hierarchy.
Usage: python3 dump_glb_skeleton.py <glb...> [--full]
Reads only the JSON chunk (no binary parsing needed for names/hierarchy).
"""
import json, struct, sys, os

def load_glb_json(path):
    with open(path, 'rb') as f:
        magic, ver, length = struct.unpack('<III', f.read(12))
        assert magic == 0x46546C67, f"{path}: not a GLB"
        clen, ctype = struct.unpack('<II', f.read(8))
        assert ctype == 0x4E4F534A, f"{path}: first chunk not JSON"
        return json.loads(f.read(clen))

def dump(path, full=False):
    j = load_glb_json(path)
    nodes = j.get('nodes', [])
    skins = j.get('skins', [])
    meshes = j.get('meshes', [])
    print(f"=== {os.path.basename(path)} ({os.path.getsize(path)} B) ===")
    print(f"nodes={len(nodes)} skins={len(skins)} meshes={len(meshes)} animations={len(j.get('animations', []))}")
    for si, s in enumerate(skins):
        joints = s.get('joints', [])
        print(f"skin[{si}]: {len(joints)} joints, skeleton root node={s.get('skeleton')}")
        names = [nodes[n].get('name', f'node{n}') for n in joints]
        if full:
            for i, n in enumerate(names):
                print(f"  {i:3d} {n}")
        else:
            print("  joints: " + ", ".join(names[:20]) + (" ..." if len(names) > 20 else ""))
    # node hierarchy for skinned nodes
    if skins:
        # build parent map
        parent = {}
        for i, n in enumerate(nodes):
            for c in n.get('children', []):
                parent[c] = i
        roots = [i for i in range(len(nodes)) if i not in parent]
        print(f"  scene roots: {[nodes[r].get('name', f'node{r}') for r in roots]}")
        # print hierarchy of the skeleton root
        skel = skins[0].get('skeleton')
        if skel is not None:
            def walk(n, depth=0, maxd=3):
                if depth > maxd: return
                print("  " + "  " * depth + nodes[n].get('name', f'node{n}'))
                for c in nodes[n].get('children', [])[:8]:
                    walk(c, depth + 1, maxd)
            print("  hierarchy (depth<=3):")
            walk(skel)
    # mesh skin bindings
    for mi, m in enumerate(meshes):
        for pi, p in enumerate(m.get('primitives', [])):
            if 'JOINTS_0' in p.get('attributes', {}):
                print(f"  mesh[{mi}] prim[{pi}] has JOINTS_0/WEIGHTS_0 (skinned)")
                break
    print()

if __name__ == '__main__':
    full = '--full' in sys.argv
    paths = [a for a in sys.argv[1:] if a != '--full']
    for p in paths:
        try:
            dump(p, full)
        except Exception as e:
            print(f"!!! {p}: {e}")
