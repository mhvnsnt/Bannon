#!/usr/bin/env python3
"""Probe Tenta (face 2197, body 5660) + shoulder-height mesh widths.
Uses koc2_mdl_parse.parse_file(path, scale) — same API as probe_proportions.py."""
import sys
sys.path.insert(0, '/home/hatch/workspace/nakamura-side-by-side/work/koc2-model')
from koc2_mdl_parse import parse_file

def all_verts(parsed):
    return [v["pos"] for s in parsed["sections"] for p in s["packets"] for v in p["verts"]]

def face_report(path, label):
    f = parse_file(path, scale=4096.0)
    verts = all_verts(f)
    ys = [v[1] for v in verts]; xs = [v[0] for v in verts]
    top, bot = min(ys), max(ys)
    chin = {}
    for zt in (-1.0, -1.2, -1.4):
        front = [v[1] for v in verts if v[2] < zt]
        chin[zt] = max(front) if front else None
    vis = chin[-1.2] - top if chin[-1.2] is not None else None
    print(f"{label}: top={top:.3f} stub_bot={bot:.3f} F'(top->joint)={-top:.3f} width={max(xs)-min(xs):.3f} chin_y(z<-1.2)={chin[-1.2]:.3f} visible_head={vis:.3f}")
    return {'top': top, 'bot': bot, 'Fp': -top, 'width': max(xs)-min(xs), 'chin': chin[-1.2], 'vis': vis}

def body_report(path, label):
    b = parse_file(path, scale=16.0)
    verts = all_verts(b)
    ys = [v[1] for v in verts]
    print(f"{label}: mesh y [{min(ys):.2f}, {max(ys):.2f}] height={max(ys)-min(ys):.3f}")
    for i, s in enumerate(b["sections"]):
        v2 = s["vecs"][2]
        print(f"  sec{i}: joint=({v2[0]:.2f},{v2[1]:.2f},{v2[2]:.2f}) nverts={sum(len(p['verts']) for p in s['packets'])}")
    for band in ((-14.8, -13.8), (-14.5, -13.5), (-13.5, -12.5)):
        bandx = [v[0] for v in verts if band[0] <= v[1] <= band[1]]
        print(f"  band y{band}: x [{min(bandx):.2f}, {max(bandx):.2f}] width={max(bandx)-min(bandx):.3f}")
    # neck joint = section 39 vecs[2]
    neck = b["sections"][39]["vecs"][2]
    print(f"  neck joint y={neck[1]:.3f} -> B(neck->feet)={-neck[1]:.3f}")
    return neck

print("=== TENTA FACE 2197 (his, bs3) ===")
f2197 = face_report('probe_mdl/file02197.bin', 'face2197')
print("=== TENTA FACE VARIANTS ===")
face_report('probe_mdl/file02196.bin', 'face2196')
face_report('probe_mdl/file02198.bin', 'face2198')
print("=== NAKAMURA FACE 2149 ===")
face_report('probe_mdl/file02149.bin', 'face2149')
print("=== TENTA BODY 5660 ===")
neck_t = body_report('probe_mdl/file05660.bin', 'body5660')
print("=== NAKAMURA BODY 5568 ===")
neck_n = body_report('probe_mdl/file05568.bin', 'body5568')

# --- head-fraction arithmetic for Tenta ---
B_t = -neck_t[1]
Fp_t, vis_t = f2197['Fp'], f2197['vis']
print("\n=== TENTA HEAD FRACTIONS ===")
print(f"B(neck->feet)={B_t:.3f} F'={Fp_t:.3f} visible_head={vis_t:.3f}")
print(f"scale 1.0: total={B_t+Fp_t:.3f} top->joint frac={Fp_t/(B_t+Fp_t)*100:.2f}% visible frac={vis_t/(B_t+Fp_t)*100:.2f}%")
s132 = 0.132/0.868*B_t/Fp_t
print(f"pipeline 13.2%: face scale={s132:.4f} total={B_t+Fp_t*s132:.3f} visible frac={vis_t*s132/(B_t+Fp_t*s132)*100:.2f}%")
print("screenshot (GameSpot select screen): visible head 61/602 = 10.13%; top->~neck-joint 13.0-14.8%")
