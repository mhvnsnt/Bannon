#!/usr/bin/env python3
"""Extract 2K26 reference rig data (names, parents, bone lengths) from a GLB,
and Bannon-model rest joint world positions via FK from node TRS.
Outputs JSON for the Blender retarget script.
Usage:
  python3 extract_rig_data.py --ref <cody|alexa glb> --models <bannon glb...> --out FILE
"""
import json, struct, sys, os, math
import numpy as np

def load_glb_json(path):
    with open(path, 'rb') as f:
        magic, ver, length = struct.unpack('<III', f.read(12))
        assert magic == 0x46546C67, f"{path}: not a GLB"
        clen, ctype = struct.unpack('<II', f.read(8))
        return json.loads(f.read(clen))

def node_matrix(n):
    if 'matrix' in n:
        m = np.array(n['matrix'], dtype=float).reshape(4, 4).T
        return m
    T = np.eye(4)
    if 'translation' in n:
        T[:3, 3] = n['translation']
    R = np.eye(4)
    if 'rotation' in n:
        x, y, z, w = n['rotation']
        R[:3, :3] = np.array([
            [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
            [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
            [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
    S = np.eye(4)
    if 'scale' in n:
        S[0, 0], S[1, 1], S[2, 2] = n['scale']
    return T @ R @ S

def fk_world(j):
    """Return {node_index: world_matrix} via scene traversal."""
    nodes = j['nodes']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    world = {}
    def compute(i):
        if i in world:
            return world[i]
        m = node_matrix(nodes[i])
        p = parent.get(i)
        world[i] = compute(p) @ m if p is not None else m
        return world[i]
    for i in range(len(nodes)):
        compute(i)
    return world

def ref_rig(path):
    """2K26 reference: joint names, parents, local-translation lengths."""
    j = load_glb_json(path)
    nodes = j['nodes']
    skins = j['skins']
    joints = skins[0]['joints']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    out = []
    for nidx in joints:
        n = nodes[nidx]
        t = n.get('translation', [0, 0, 0])
        length = math.sqrt(sum(x * x for x in t))
        p = parent.get(nidx)
        out.append({
            'name': n.get('name', f'node{nidx}'),
            'parent': nodes[p].get('name') if p is not None else None,
            'local_t': t,
            'length': length,
            'rotation': n.get('rotation', [0, 0, 0, 1]),
        })
    return out

def model_rig(path):
    """Bannon model: joint names, parents, rest world positions (glTF space)."""
    j = load_glb_json(path)
    nodes = j['nodes']
    skins = j.get('skins', [])
    if not skins:
        return None
    # Use the skin the MESH actually references (Titan has 2 armatures; the
    # mesh's skin is the live one — the other is a dead duplicate with
    # collapsed fingers). Fall back to the largest skin.
    mesh_skin = None
    for n in nodes:
        if 'mesh' in n and 'skin' in n:
            mesh_skin = n['skin']
            break
    if mesh_skin is not None and mesh_skin < len(skins):
        skin = skins[mesh_skin]
    else:
        skin = max(skins, key=lambda s: len(s.get('joints', [])))
    joints = skin['joints']
    world = fk_world(j)
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    out = []
    for nidx in joints:
        n = nodes[nidx]
        w = world[nidx]
        p = parent.get(nidx)
        out.append({
            'name': n.get('name', f'node{nidx}'),
            'parent': nodes[p].get('name') if p is not None else None,
            'world_pos': [round(float(x), 4) for x in w[:3, 3]],
            'local_t': n.get('translation', [0, 0, 0]),
        })
    # mesh bounds (from accessors: POSITION min/max)
    bounds = None
    for m in j.get('meshes', []):
        for prim in m.get('primitives', []):
            ai = prim['attributes'].get('POSITION')
            if ai is not None:
                acc = j['accessors'][ai]
                mn, mx = acc.get('min'), acc.get('max')
                if mn and mx:
                    if bounds is None:
                        bounds = {'min': mn, 'max': mx}
                    else:
                        bounds['min'] = [min(a, b) for a, b in zip(bounds['min'], mn)]
                        bounds['max'] = [max(a, b) for a, b in zip(bounds['max'], mx)]
    return {'joints': out, 'bounds': bounds, 'joint_count': len(out),
            'skin_count': len(skins)}

def main():
    args = sys.argv[1:]
    ref = None; models = []; out = None
    i = 0
    while i < len(args):
        if args[i] == '--ref':
            ref = args[i + 1]; i += 2
        elif args[i] == '--models':
            i += 1
            while i < len(args) and not args[i].startswith('--'):
                models.append(args[i]); i += 1
        elif args[i] == '--out':
            out = args[i + 1]; i += 2
        else:
            i += 1
    data = {'ref': ref_rig(ref), 'ref_path': ref, 'models': {}}
    for m in models:
        key = os.path.basename(os.path.dirname(m)) + '/' + os.path.basename(m)
        data['models'][key] = model_rig(m)
        mr = data['models'][key]
        print(f"{key}: {mr['joint_count']} joints, {mr['skin_count']} skins, bounds={mr['bounds']}")
    if out:
        with open(out, 'w') as f:
            json.dump(data, f, indent=1)
        print(f"wrote {out}")

if __name__ == '__main__':
    main()
