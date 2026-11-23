#!/usr/bin/env python3
"""Strip the untextured 'blood' face-plate mesh from WK2 GLBs.

WK2 YOBJs carry a 'blood' material (no texture) on a face-front mesh —
in-game it's the bleeding overlay (hidden until bloodied). The converter
emits it as an opaque mesh with default white base color, so it renders
as a flat white plate occluding the textured face beneath. WK1 models
don't have it. This removes the blood primitives from the GLB JSON only
(BIN bytes untouched — orphaned accessors stay, valid glTF).

Usage: strip_blood.py [--keep-mesh] <glb> [glb...] — edits in place,
prints a report.
--keep-mesh: leave the blood mesh in meshes[] (indices stay aligned
with the source GLB) and only remove the node(s) referencing it, so
nothing renders it. Needed when the blood mesh is MID-list: dropping
it shifts later mesh indices and breaks index-based validation
(validate_retarget.py V4 compares rigged vs source by mesh index —
062_c's blood mesh is m21 and the drop crashed it). When the blood
mesh is last, the plain drop is fine.
"""
import json, struct, sys


def load_glb(path):
    data = open(path, 'rb').read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, path
    clen, ctype = struct.unpack('<II', data[12:20])
    j = json.loads(data[20:20 + clen])
    jlen = (20 + clen + 3) & ~3
    blen, btype = struct.unpack('<II', data[jlen:jlen + 8])
    blob = data[jlen + 8:jlen + 8 + blen]
    return j, blob


def save_glb(path, j, blob):
    jb = json.dumps(j, separators=(',', ':')).encode()
    jb += b' ' * ((4 - len(jb) % 4) % 4)
    total = 12 + 8 + len(jb) + 8 + len(blob)
    out = struct.pack('<III', 0x46546C67, 2, total)
    out += struct.pack('<II', len(jb), 0x4E4F534A)
    out += jb
    out += struct.pack('<II', len(blob), 0x004E4942)
    out += blob
    open(path, 'wb').write(out)


def strip(path, keep_mesh=False):
    j, blob = load_glb(path)
    mats = [m.get('name') for m in j.get('materials', [])]
    blood_meshes = set()
    for mi, m in enumerate(j.get('meshes', [])):
        for p in m['primitives']:
            mat = mats[p['material']] if p.get('material') is not None else None
            if mat == 'blood':
                blood_meshes.add(mi)
    if not blood_meshes:
        return 0, 0
    if keep_mesh:
        # Leave meshes[] untouched; unreference the blood meshes so
        # nothing renders them (indices stay aligned with the source).
        n = 0
        for node in j.get('nodes', []):
            if node.get('mesh') in blood_meshes:
                del node['mesh']
                n += 1
        save_glb(path, j, blob)
        return len(blood_meshes), 0
    removed_prims = 0
    dropped_meshes = set()
    for mi, m in enumerate(j.get('meshes', [])):
        keep = []
        for p in m['primitives']:
            mat = mats[p['material']] if p.get('material') is not None else None
            if mat == 'blood':
                removed_prims += 1
            else:
                keep.append(p)
        m['primitives'] = keep
        if not keep:
            dropped_meshes.add(mi)
    # drop emptied meshes (highest index first) + fix node refs
    if dropped_meshes:
        old = j['meshes']
        remap = {}
        new = []
        for i, m in enumerate(old):
            if i not in dropped_meshes:
                remap[i] = len(new)
                new.append(m)
        j['meshes'] = new
        for n in j.get('nodes', []):
            if 'mesh' in n:
                if n['mesh'] in dropped_meshes:
                    del n['mesh']
                else:
                    n['mesh'] = remap[n['mesh']]
    if removed_prims:
        save_glb(path, j, blob)
    return removed_prims, len(dropped_meshes)


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    keep_mesh = '--keep-mesh' in sys.argv
    for path in args:
        prims, meshes = strip(path, keep_mesh=keep_mesh)
        print(f'{path}: removed {prims} blood prims, dropped {meshes} meshes'
              + (' (keep-mesh)' if keep_mesh else ''))
