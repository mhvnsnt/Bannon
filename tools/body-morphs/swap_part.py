#!/usr/bin/env python3
"""Swap one part mesh from a donor GLB onto a base GLB (full-edit tool).

Copies the donor mesh's geometry + material into the base file, remaps its
skin joints to the base skeleton BY JOINT NAME, and removes the base mesh it
replaces. The part keeps its own vertices, UVs, weights and material — this
is a real part swap between two real models, not a rebuild.

Head-fit (--fit-head): the donor part is scaled + translated so it sits on
the BASE model's head (uniform scale from the two M_Head heights, centred on
the two M_Head bounds centres). Use it for hair: Chyna's head is bigger
than Stephanie's, so her hair needs fitting to sit right.

Usage:
  python3 swap_part.py <base.glb> <donor.glb> <donor_mesh> <out.glb>
      [--replace <base_mesh>] [--fit-head] [--no-fit]

- <donor_mesh> is the mesh to take from the donor (e.g. M_Hair).
- --replace names the base mesh it replaces (default: same name).
- Joint remap falls back to J_Head for any donor joint with no same-named
  base joint, and reports it.

Part of the BANNON_BODY_MORPHS / full-edit unlock (muse/body-morph-unlock).
"""
import json, struct, sys, os
import numpy as np

DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8}
CT = {np.dtype('float32'): 5126, np.dtype('uint16'): 5123,
      np.dtype('uint32'): 5125, np.dtype('uint8'): 5121}
NCOMP = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4}
COMP_NAME = {1: 'SCALAR', 2: 'VEC2', 3: 'VEC3', 4: 'VEC4'}

def load_glb(path):
    data = open(path, 'rb').read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, f"{path}: not a GLB"
    clen, ctype = struct.unpack('<II', data[12:20])
    j = json.loads(data[20:20+clen])
    boff = 20 + clen
    blen, btype = struct.unpack('<II', data[boff:boff+8])
    return j, bytearray(data[boff+8:boff+8+blen])

def acc_array(j, bin_data, idx):
    a = j['accessors'][idx]
    bv = j['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    n = a['count']
    nc = NCOMP[a['type']]
    dt = DT[a['componentType']]
    stride = bv.get('byteStride')
    if stride is None:
        return np.frombuffer(bin_data, dtype=dt, count=n*nc, offset=off).reshape(n, nc).copy()
    # strided: de-interleave
    raw = np.frombuffer(bin_data, dtype=np.uint8, count=stride*n, offset=off).reshape(n, stride)
    item = dt().itemsize * nc
    return np.frombuffer(raw[:, :item].tobytes(), dtype=dt).reshape(n, nc).copy()

def align4(n):
    return (n + 3) & ~3

def append_array(j, bin_data, arr):
    """Append a numpy array as a new tightly-packed accessor. Returns idx."""
    arr = np.ascontiguousarray(arr)
    raw = arr.tobytes()
    off = align4(len(bin_data))
    bin_data.extend(b'\x00' * (off - len(bin_data)))
    bin_data.extend(raw)
    bv_idx = len(j.setdefault('bufferViews', []))
    j['bufferViews'].append({'buffer': 0, 'byteOffset': off, 'byteLength': len(raw)})
    acc_idx = len(j.setdefault('accessors', []))
    nc = arr.shape[1] if arr.ndim == 2 else 1
    entry = {'bufferView': bv_idx, 'componentType': CT[arr.dtype],
             'count': arr.shape[0], 'type': COMP_NAME[nc]}
    if arr.dtype == np.float32:
        entry['min'] = [float(x) for x in arr.min(axis=0)]
        entry['max'] = [float(x) for x in arr.max(axis=0)]
    j['accessors'].append(entry)
    return acc_idx

def append_bytes(j, bin_data, raw):
    off = align4(len(bin_data))
    bin_data.extend(b'\x00' * (off - len(bin_data)))
    bin_data.extend(raw)
    bv_idx = len(j.setdefault('bufferViews', []))
    j['bufferViews'].append({'buffer': 0, 'byteOffset': off, 'byteLength': len(raw)})
    return bv_idx

def write_glb(j, bin_data, path):
    jb = json.dumps(j, separators=(',', ':')).encode('utf-8')
    jb += b' ' * (align4(len(jb)) - len(jb))
    bin_pad = align4(len(bin_data)) - len(bin_data)
    bin_data = bytes(bin_data) + b'\x00' * bin_pad
    total = 12 + 8 + len(jb) + 8 + len(bin_data)
    with open(path, 'wb') as f:
        f.write(struct.pack('<III', 0x46546C67, 2, total))
        f.write(struct.pack('<II', len(jb), 0x4E4F534A))
        f.write(jb)
        f.write(struct.pack('<II', len(bin_data), 0x004E4942))
        f.write(bin_data)

def mesh_bounds(j, bin_data, name):
    m = next((x for x in j['meshes'] if x['name'] == name), None)
    assert m is not None, f"mesh {name} not found"
    pos = acc_array(j, bin_data, m['primitives'][0]['attributes']['POSITION']).astype(np.float64)
    return pos.min(axis=0), pos.max(axis=0), pos.mean(axis=0)

def copy_image(jd, dbin, jb, bbin, img_idx, cache):
    if img_idx in cache:
        return cache[img_idx]
    img = jd['images'][img_idx]
    new = dict(img)
    if 'bufferView' in img:
        bv = jd['bufferViews'][img['bufferView']]
        off = bv.get('byteOffset', 0)
        raw = bytes(dbin[off:off+bv['byteLength']])
        new['bufferView'] = append_bytes(jb, bbin, raw)
    jb.setdefault('images', []).append(new)
    cache[img_idx] = len(jb['images']) - 1
    return cache[img_idx]

def copy_texture(jd, dbin, jb, bbin, tex_idx, cache, img_cache):
    if tex_idx in cache:
        return cache[tex_idx]
    tex = jd['textures'][tex_idx]
    new = dict(tex)
    if 'source' in tex:
        new['source'] = copy_image(jd, dbin, jb, bbin, tex['source'], img_cache)
    if 'sampler' in tex:
        samp = jd['samplers'][tex['sampler']]
        # dedup identical samplers
        for i, s in enumerate(jb.get('samplers', [])):
            if s == samp:
                new['sampler'] = i
                break
        else:
            jb.setdefault('samplers', []).append(dict(samp))
            new['sampler'] = len(jb['samplers']) - 1
    jb.setdefault('textures', []).append(new)
    cache[tex_idx] = len(jb['textures']) - 1
    return cache[tex_idx]

def copy_material(jd, dbin, jb, bbin, mat_idx):
    if mat_idx is None:
        return None
    mat = json.loads(json.dumps(jd['materials'][mat_idx]))  # deep copy
    tex_cache, img_cache = {}, {}
    def walk(o):
        if isinstance(o, dict):
            if 'index' in o and set(o) <= {'index', 'texCoord', 'scale', 'strength'}:
                o['index'] = copy_texture(jd, dbin, jb, bbin, o['index'], tex_cache, img_cache)
            for v in o.values():
                walk(v)
        elif isinstance(o, list):
            for v in o:
                walk(v)
    walk(mat)
    jb.setdefault('materials', []).append(mat)
    return len(jb['materials']) - 1

def main():
    argv = sys.argv[1:]
    if len(argv) < 4:
        print(__doc__); sys.exit(2)
    base_path, donor_path, donor_mesh, out_path = argv[:4]
    replace_mesh = donor_mesh
    fit_head = False
    i = 4
    while i < len(argv):
        if argv[i] == '--replace': replace_mesh = argv[i+1]; i += 2
        elif argv[i] == '--fit-head': fit_head = True; i += 1
        elif argv[i] == '--no-fit': fit_head = False; i += 1
        else: i += 1

    bj, bbin = load_glb(base_path)
    dj, dbin = load_glb(donor_path)

    dm = next((x for x in dj['meshes'] if x['name'] == donor_mesh), None)
    assert dm is not None, f"donor mesh {donor_mesh} not found"
    # donor mesh's skin (via its node)
    dnode = next(n for n in dj['nodes']
                 if n.get('mesh') is not None and dj['meshes'][n['mesh']]['name'] == donor_mesh)
    dskin = dj['skins'][dnode.get('skin', 0)]
    # base skin (skin 0 — the shared skeleton)
    bskin = bj['skins'][0]
    base_joint_by_name = {}
    for ji, ni in enumerate(bskin['joints']):
        base_joint_by_name.setdefault(bj['nodes'][ni].get('name'), ji)
    # joint remap: donor skin joint index -> base skin joint index
    remap = {}
    unmapped = []
    for dji, dni in enumerate(dskin['joints']):
        name = dj['nodes'][dni].get('name')
        if name in base_joint_by_name:
            remap[dji] = base_joint_by_name[name]
        else:
            unmapped.append(name)
    fallback = base_joint_by_name.get('J_Head', 0)
    if unmapped:
        print(f"  {len(unmapped)} donor joints have no same-named base joint; "
              f"falling back to J_Head (index {fallback}): {sorted(set(unmapped))[:8]}")

    # head fit transform
    scale, translate = 1.0, np.zeros(3)
    if fit_head:
        dmin, dmax, _ = mesh_bounds(dj, dbin, 'M_Head')
        bmin, bmax, _ = mesh_bounds(bj, bbin, 'M_Head')
        dh = float(dmax[1] - dmin[1]); bh = float(bmax[1] - bmin[1])
        scale = bh / dh
        dc = (dmin + dmax) / 2
        bc = (bmin + bmax) / 2
        translate = bc - scale * dc
        print(f"  head fit: scale {scale:.3f}, translate {np.round(translate, 4).tolist()}")

    new_prims = []
    for pr in dm['primitives']:
        attrs = {}
        for attr, ai in pr['attributes'].items():
            arr = acc_array(dj, dbin, ai)
            if attr == 'POSITION':
                arr = (arr.astype(np.float64) * scale + translate).astype(np.float32)
            elif attr == 'JOINTS_0':
                flat = arr.reshape(-1)
                mapped = np.array([remap.get(int(v), fallback) for v in flat],
                                  dtype=arr.dtype).reshape(arr.shape)
                arr = mapped
            attrs[attr] = append_array(bj, bbin, arr)
        new_pr = {'attributes': attrs}
        if 'indices' in pr:
            new_pr['indices'] = append_array(bj, bbin, acc_array(dj, dbin, pr['indices']))
        if 'material' in pr:
            new_pr['material'] = copy_material(dj, dbin, bj, bbin, pr['material'])
        if 'mode' in pr:
            new_pr['mode'] = pr['mode']
        new_prims.append(new_pr)
    bj.setdefault('meshes', []).append({'name': donor_mesh, 'primitives': new_prims})
    new_mesh_idx = len(bj['meshes']) - 1
    print(f"  copied mesh {donor_mesh}: {len(new_prims)} primitive(s) -> mesh {new_mesh_idx}")

    # remove the replaced base mesh's node from the scene graph
    removed = []
    for ni, n in enumerate(bj['nodes']):
        if n.get('mesh') is not None and bj['meshes'][n['mesh']]['name'] == replace_mesh:
            # detach from parent or scene roots
            for p in bj['nodes']:
                if 'children' in p and ni in p['children']:
                    p['children'].remove(ni)
            for sc in bj.get('scenes', []):
                if ni in sc.get('nodes', []):
                    sc['nodes'].remove(ni)
            removed.append(ni)
    print(f"  removed base mesh node(s) for {replace_mesh}: {removed}")

    # attach the new part under the same parent the old one had (node 0 root)
    parent = 0
    bj['nodes'].append({'mesh': new_mesh_idx, 'skin': 0, 'name': donor_mesh})
    new_node_idx = len(bj['nodes']) - 1
    bj['nodes'][parent].setdefault('children', []).append(new_node_idx)
    print(f"  attached new node {new_node_idx} (mesh {donor_mesh}, skin 0) under node {parent}")

    write_glb(bj, bbin, out_path)
    print(f"wrote {out_path} ({os.path.getsize(out_path)} bytes)")

if __name__ == '__main__':
    main()
