#!/usr/bin/env python3
"""Minimal GLB inspector: joint count, J_Head rest position, mesh names, skinned flags, JOINTS_0 component type."""
import json, struct, sys

def load(p):
    with open(p,'rb') as f: data=f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, p
    clen, ctype = struct.unpack('<II', data[12:20])
    j = json.loads(data[20:20+clen])
    return j

def info(p):
    j = load(p)
    nodes = j.get('nodes', [])
    skins = j.get('skins', [])
    meshes = j.get('meshes', [])
    joints = skins[0]['joints'] if skins else []
    # joint names
    names = [nodes[i].get('name','') for i in joints]
    # J_Head world-ish rest pos: walk parents accumulating translation (approx: node translation only, ignoring rotation)
    def world_pos(idx):
        x=y=z=0.0; n=nodes[idx]
        chain=[]
        cur=idx
        while cur is not None:
            chain.append(cur)
            cur=None
            # find parent
            for k,nd in enumerate(nodes):
                if 'children' in nd and chain[-1] in nd['children']:
                    cur=k; break
        for c in reversed(chain):
            t=nodes[c].get('translation',[0,0,0])
            x+=t[0]; y+=t[1]; z+=t[2]
        return (round(x,3),round(y,3),round(z,3))
    head = None
    for i,nm in enumerate(names):
        if nm=='J_Head':
            head = world_pos(joints[i]); break
    mesh_names = [m.get('name','') for m in meshes]
    # JOINTS_0 component types per mesh primitive
    accs = j.get('accessors', [])
    jt = set()
    for m in meshes:
        for prim in m.get('primitives',[]):
            ji = prim.get('attributes',{}).get('JOINTS_0')
            if ji is not None: jt.add(accs[ji]['componentType'])
    return dict(path=p, joints=len(joints), head=head, meshes=mesh_names, joints0_types=sorted(jt),
                skins=len(skins), nodes=len(nodes))

if __name__=='__main__':
    for p in sys.argv[1:]:
        try:
            r=info(p)
            print(f"{p}\n  joints={r['joints']} head={r['head']} skins={r['skins']} JOINTS0={r['joints0_types']}\n  meshes={r['meshes']}")
        except Exception as e:
            print(f"{p}: ERROR {e}")
