#!/usr/bin/env python3
"""Read-only GLB inspection: node names + bounding boxes for arena GLBs.
Used for the arena-systems lighting/seating research (2K26 light fixtures,
ceiling rigs, chairs). Reads the GLB JSON chunk only; runs nothing from the files."""
import json, struct, sys, os

def load_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, f"{path}: not a GLB"
    clen, ctype = struct.unpack('<II', data[12:20])
    return json.loads(data[20:20+clen])

def summarize(path):
    j = load_glb(path)
    nodes = j.get('nodes', [])
    meshes = j.get('meshes', [])
    accs = j.get('accessors', [])
    # union of POSITION accessor min/max across mesh primitives
    mins = [float('inf')] * 3
    maxs = [float('-inf')] * 3
    nverts = 0
    for m in meshes:
        for p in m.get('primitives', []):
            pi = p.get('attributes', {}).get('POSITION')
            if pi is None:
                continue
            a = accs[pi]
            nverts += a.get('count', 0)
            mn, mx = a.get('min'), a.get('max')
            if mn and mx:
                for i in range(3):
                    mins[i] = min(mins[i], mn[i])
                    maxs[i] = max(maxs[i], mx[i])
    names = [n.get('name', '?') for n in nodes]
    # node translations (fixture placement hints)
    trans = [(n.get('name', '?'), n.get('translation')) for n in nodes if 'translation' in n]
    print(f"== {os.path.basename(path)}")
    print(f"   nodes={len(nodes)} meshes={len(meshes)} verts={nverts}")
    print(f"   bbox min={[round(x,3) for x in mins]} max={[round(x,3) for x in maxs]}")
    print(f"   size={[round(maxs[i]-mins[i],3) for i in range(3)]}")
    if names:
        print(f"   node names: {names[:12]}{' ...' if len(names) > 12 else ''}")
    if trans:
        print(f"   node translations: {trans[:8]}{' ...' if len(trans) > 8 else ''}")

if __name__ == '__main__':
    for p in sys.argv[1:]:
        try:
            summarize(p)
        except Exception as e:
            print(f"== {os.path.basename(p)}: ERROR {e}")
