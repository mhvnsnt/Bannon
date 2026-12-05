#!/usr/bin/env python3
"""Push skin verts inward around a POSED spot (under-garment poke fix).
Usage: push_skin_spot.py IN OUT MAT CX CY CZ PUSH R_IN R_OUT [--zlt V|--zgt V]
Selects verts of the given material by posed distance to center C,
pushes along -bind-normal with cosine falloff R_IN..R_OUT."""
import json, struct, sys, os, io
import numpy as np
sys.path.insert(0, os.path.expanduser("~/workspace/bannon-crush-pokethrough-program/scans"))
import scan_poke as SP

INP, OUTP = sys.argv[1], sys.argv[2]
MAT = int(sys.argv[3])
C = np.array([float(sys.argv[4]), float(sys.argv[5]), float(sys.argv[6])])
PUSH = float(sys.argv[7]); R_IN = float(sys.argv[8]); R_OUT = float(sys.argv[9])
extra = sys.argv[10:]
POSE = json.load(open(os.path.expanduser("~/workspace/bannon-newer-models-landing/conv-ws3/idle_pose_2k26.json")))

js, blob = SP.read_glb(INP)
nodes = js["nodes"]
name_of = {i: n.get("name") for i, n in enumerate(nodes)}
skin = js["skins"][0]; joints = skin["joints"]
parent = {}
for i, n in enumerate(nodes):
    for c in n.get("children", []): parent[c] = i
rest_local = {i: SP.node_local(nodes[i]) for i in range(len(nodes))}
pose_R = {}
for name, b in POSE["bones"].items():
    q = b["q"][0] if isinstance(b["q"][0], list) else b["q"]
    pose_R[name] = SP.quat_mat_wxyz(np.array(q, dtype=np.float64))
W_rest, W_posed = {}, {}
order = []; stack = [i for i in range(len(nodes)) if i not in parent]
while stack:
    n = stack.pop(); order.append(n); stack.extend(nodes[n].get("children", []))
for n in order:
    M = rest_local[n].copy(); p = parent.get(n)
    W_rest[n] = (W_rest[p] @ M) if p is not None and p in W_rest else M
    Mp = M.copy(); nm = name_of[n]
    if nm in pose_R: Mp[:3,:3] = Mp[:3,:3] @ pose_R[nm]
    W_posed[n] = (W_posed[p] @ Mp) if p is not None and p in W_posed else Mp
S = np.zeros((len(joints), 4, 4))
for k, jn in enumerate(joints):
    S[k] = W_posed[jn] @ np.linalg.inv(W_rest[jn])

blob = bytearray(blob)
total_moved = 0
for mi, m in enumerate(js["meshes"]):
    for p in m["primitives"]:
        if p.get("material") != MAT:
            continue
        at = p["attributes"]
        pos = SP.acc_data(js, blob, at["POSITION"]).astype(np.float64)
        nrm = SP.acc_data(js, blob, at["NORMAL"]).astype(np.float64)
        J0 = SP.acc_data(js, blob, at["JOINTS_0"])
        W0 = SP.acc_data(js, blob, at["WEIGHTS_0"]).astype(np.float64)
        a0 = js["accessors"][at["WEIGHTS_0"]]
        if a0.get("normalized") and a0["componentType"] == 5121: W0 /= 255.0
        v4 = np.concatenate([pos, np.ones((len(pos),1))], axis=1)
        pp = np.zeros((len(pos),3))
        sets = [(J0,W0)]
        if "JOINTS_1" in at:
            J1 = SP.acc_data(js, blob, at["JOINTS_1"])
            W1 = SP.acc_data(js, blob, at["WEIGHTS_1"]).astype(np.float64)
            a1 = js["accessors"][at["WEIGHTS_1"]]
            if a1.get("normalized") and a1["componentType"] == 5121: W1 /= 255.0
            sets.append((J1,W1))
        for J, W in sets:
            for c in range(4):
                w = W[:,c]; mm = S[J[:,c]]
                pp += w[:,None]*(v4[:,None,:] @ mm.transpose(0,2,1))[:,0,:3]
        d = np.linalg.norm(pp - C, axis=1)
        sel = d < R_OUT
        for i in range(0, len(extra)-1, 2):
            flag, val = extra[i], float(extra[i+1])
            if flag == '--zlt': sel &= pp[:,2] < val
            elif flag == '--zgt': sel &= pp[:,2] > val
            elif flag == '--ylt': sel &= pp[:,1] < val
            elif flag == '--ygt': sel &= pp[:,1] > val
            elif flag == '--xlt': sel &= pp[:,0] < val
            elif flag == '--xgt': sel &= pp[:,0] > val
        w = np.zeros(len(pos))
        w[sel] = np.where(d[sel] <= R_IN, 1.0, 0.5*(1+np.cos(np.pi*(d[sel]-R_IN)/(R_OUT-R_IN))))
        ln = np.linalg.norm(nrm, axis=1, keepdims=True); nn = nrm/np.where(ln>0,ln,1)
        new = pos - nn * (PUSH*w)[:,None]
        acc = js["accessors"][at["POSITION"]]
        bv = js["bufferViews"][acc["bufferView"]]
        base = bv.get("byteOffset",0) + acc.get("byteOffset",0)
        blob[base:base+len(pos)*12] = new.astype('<f4').tobytes()
        acc["min"] = new.min(axis=0).tolist(); acc["max"] = new.max(axis=0).tolist()
        nm = int((w > 0).sum())
        total_moved += nm
        print(f"{m.get('name')} mat{MAT}: pushed {nm} verts (full {int((w==1).sum())}), max {PUSH*1000:.0f}mm")
jstr = json.dumps(js, separators=(',', ':')).encode()
jstr += b' ' * ((4 - len(jstr) % 4) % 4)
total = 12 + 8 + len(jstr) + 8 + len(blob)
buf = io.BytesIO()
buf.write(struct.pack('<III', 0x46546C67, 2, total))
buf.write(struct.pack('<II', len(jstr), 0x4E4F534A))
buf.write(jstr)
buf.write(struct.pack('<II', len(blob), 0x004E4942))
buf.write(bytes(blob))
open(OUTP, 'wb').write(buf.getvalue())
print(f"TOTAL moved {total_moved} -> {OUTP}")
