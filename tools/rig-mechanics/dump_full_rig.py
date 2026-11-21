#!/usr/bin/env python3
"""Dump the full joint list of one GLB: index, name, parent, translation, rotation.
Usage: python3 dump_full_rig.py <glb> [--out FILE]
"""
import json, struct, sys, os

def load_glb_json(path):
    with open(path, 'rb') as f:
        magic, ver, length = struct.unpack('<III', f.read(12))
        assert magic == 0x46546C67, f"{path}: not a GLB"
        clen, ctype = struct.unpack('<II', f.read(8))
        assert ctype == 0x4E4F534A, f"{path}: first chunk not JSON"
        return json.loads(f.read(clen))

def main():
    path = sys.argv[1]
    out = None
    if '--out' in sys.argv:
        out = sys.argv[sys.argv.index('--out') + 1]
    j = load_glb_json(path)
    nodes = j.get('nodes', [])
    skins = j.get('skins', [])
    joints = skins[0].get('joints', [])
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    lines = []
    lines.append(f"# Full rig: {os.path.basename(path)} — {len(joints)} joints")
    lines.append("")
    lines.append("| idx | joint | parent | translation | rotation (xyzw) | scale |")
    lines.append("|-----|-------|--------|-------------|---------------|-------|")
    for ji, nidx in enumerate(joints):
        n = nodes[nidx]
        name = n.get('name', f'node{nidx}')
        p = parent.get(nidx)
        pname = nodes[p].get('name') if p is not None else '—'
        t = n.get('translation', [0, 0, 0])
        r = n.get('rotation', [0, 0, 0, 1])
        s = n.get('scale', [1, 1, 1])
        fmt = lambda v: ','.join(f"{x:.4g}" for x in v)
        lines.append(f"| {ji} | {name} | {pname} | {fmt(t)} | {fmt(r)} | {fmt(s)} |")
    # hierarchy tree
    lines.append("")
    lines.append("## Hierarchy tree")
    lines.append("")
    def walk(nidx, depth=0):
        n = nodes[nidx]
        lines.append("  " * depth + "- " + n.get('name', f'node{nidx}'))
        for c in n.get('children', []):
            walk(c, depth + 1)
    skel = skins[0].get('skeleton')
    # walk from the skin's skeleton root's parent chain up to the top joint
    walk(skel)
    text = "\n".join(lines)
    if out:
        with open(out, 'w') as f:
            f.write(text + "\n")
        print(f"wrote {out} ({len(joints)} joints)")
    else:
        print(text)

if __name__ == '__main__':
    main()
