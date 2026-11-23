#!/usr/bin/env python3
"""Measure KoC2 source proportions from the .mdl files themselves.

Nakamura first, then the general rule. Answers:
  - body rest-pose skeleton: joint positions, bone lengths
  - body mesh bounds: shoulder width, torso width, arm widths
  - face file: native size (top-to-joint, full range, neck stub, width)
  - what face scale the GAME would need (if any) vs the pipeline's 0.781
"""
import json
import math
import sys

sys.path.insert(0, "/home/hatch/workspace/nakamura-side-by-side/work/koc2-model")
from koc2_mdl_parse import parse_file

W = "/home/hatch/workspace/creator-koc2-renders"
MAN = {e["roster_id"]: e for e in json.load(open(f"{W}/manifest.json"))}

BODY_NAMES = {
    1: "pelvis", 3: "hip_R", 4: "knee_R", 5: "ankle_R", 6: "foot_R",
    7: "hip_L", 8: "knee_L", 9: "ankle_L", 10: "foot_L",
    11: "spine", 12: "chest",
    13: "shoulder_R", 14: "elbow_R", 15: "wrist_R", 16: "hand_R",
    26: "shoulder_L", 27: "elbow_L", 28: "wrist_L", 29: "hand_L",
    39: "neck",
}


def v3(v):
    return tuple(round(c, 3) for c in v[:3])


def dist(a, b):
    return math.sqrt(sum((a[i] - b[i]) ** 2 for i in range(3)))


def all_verts(sections):
    return [v["pos"] for s in sections for p in s["packets"] for v in p["verts"]]


def bounds(verts):
    xs = [v[0] for v in verts]
    ys = [v[1] for v in verts]
    zs = [v[2] for v in verts]
    return (min(xs), max(xs)), (min(ys), max(ys)), (min(zs), max(zs))


def probe(rid):
    e = MAN[rid]
    print(f"=== {rid}: face_id={e['face_id']} face_file={e['face_file']} "
          f"body_file={e['body_file']} body_type={e.get('body_type')} "
          f"body_size={e.get('body_size')} ===")
    body = parse_file(f"{W}/mdl/file{e['body_file']:05d}.bin", scale=16.0)
    face = parse_file(f"{W}/mdl/file{e['face_file']:05d}.bin", scale=4096.0)

    # --- body joints ---
    joints = {}
    print("--- body joints (vecs[2] = joint pos, KoC2 units, y DOWN) ---")
    for i, s in enumerate(body["sections"]):
        nm = BODY_NAMES.get(i)
        if nm:
            joints[nm] = tuple(s["vecs"][2][:3])
            print(f"  sec {i:2d} {nm:12s} joint={v3(s['vecs'][2])} "
                  f"parent(vec4)={v3(s['vec4'])}")
    neck = joints["neck"]
    print(f"  neck joint y={neck[1]:.3f}")
    # bone lengths
    for a, b in [("shoulder_R", "elbow_R"), ("elbow_R", "wrist_R"),
                 ("shoulder_L", "elbow_L"), ("elbow_L", "wrist_L"),
                 ("hip_R", "knee_R"), ("knee_R", "ankle_R"),
                 ("pelvis", "spine"), ("spine", "chest"), ("chest", "neck"),
                 ("shoulder_R", "shoulder_L")]:
        if a in joints and b in joints:
            print(f"  bone {a}->{b}: {dist(joints[a], joints[b]):.3f}")
    # shoulder width = distance between shoulder joints
    sw = dist(joints["shoulder_R"], joints["shoulder_L"])
    print(f"  SHOULDER JOINT WIDTH: {sw:.3f} units")

    # --- body mesh bounds ---
    bverts = all_verts(body["sections"])
    (bx0, bx1), (by0, by1), (bz0, bz1) = bounds(bverts)
    print(f"--- body mesh bounds: x [{bx0:.2f},{bx1:.2f}] w={bx1-bx0:.2f} | "
          f"y [{by0:.2f},{by1:.2f}] h={by1-by0:.2f} | z [{bz0:.2f},{bz1:.2f}]")
    B = by1 - neck[1]
    print(f"  B (neck->feet, max_y - neck_y) = {B:.3f}")
    # torso width at shoulder height: verts with y within +-0.5 of shoulder y
    shy = joints["shoulder_R"][1]
    torso = [v for v in bverts if abs(v[1] - shy) < 0.5]
    if torso:
        txs = [v[0] for v in torso]
        print(f"  torso mesh x-extent at shoulder height (y~{shy:.2f}): "
              f"[{min(txs):.2f},{max(txs):.2f}] w={max(txs)-min(txs):.2f}")
    # torso width at chest height
    chy = joints["chest"][1]
    torso2 = [v for v in bverts if abs(v[1] - chy) < 0.5]
    if torso2:
        txs = [v[0] for v in torso2]
        print(f"  torso mesh x-extent at chest height (y~{chy:.2f}): "
              f"[{min(txs):.2f},{max(txs):.2f}] w={max(txs)-min(txs):.2f}")
    # upper arm mesh: verts skinned to shoulder sections (13/26) — approx by
    # x beyond torso at shoulder height
    # arm width: verts near the upper-arm midpoint
    mid_r = tuple((joints["shoulder_R"][i] + joints["elbow_R"][i]) / 2 for i in range(3))
    arm_r = [v for v in bverts
             if abs(v[0] - mid_r[0]) < 1.0 and abs(v[1] - mid_r[1]) < 1.0]
    if arm_r:
        (ax0, ax1), (ay0, ay1), (az0, az1) = bounds(arm_r)
        print(f"  R upper-arm mesh near midpoint {v3(mid_r)}: "
              f"x w={ax1-ax0:.2f} z d={az1-az0:.2f}")

    # --- face file native size ---
    fverts = all_verts(face["sections"])
    (fx0, fx1), (fy0, fy1), (fz0, fz1) = bounds(fverts)
    print(f"--- face file {e['face_file']} native bounds: "
          f"x [{fx0:.2f},{fx1:.2f}] w={fx1-fx0:.2f} | "
          f"y [{fy0:.2f},{fy1:.2f}] h={fy1-fy0:.2f} | z [{fz0:.2f},{fz1:.2f}]")
    f_top_joint = -fy0  # top of head to joint (y=0), y DOWN so top is min
    f_neck_stub = fy1  # below joint (y>0)
    print(f"  face top-to-joint F' = {f_top_joint:.3f}, "
          f"neck stub below joint = {f_neck_stub:.3f}, "
          f"full range = {fy1-fy0:.3f}")
    print(f"  face width = {fx1-fx0:.3f}")
    # face sections
    print("  --- face sections ---")
    for i, s in enumerate(face["sections"]):
        nv = sum(len(p["verts"]) for p in s["packets"])
        if nv:
            print(f"    sec {i:2d} vec4={v3(s['vec4'])} vecs2={v3(s['vecs'][2])} verts={nv}")

    # --- scale analysis ---
    # pipeline scale now: (0.132/0.868)*B/F'
    pipe = (0.132 / 0.868) * B / f_top_joint
    print(f"--- scale analysis ---")
    print(f"  pipeline face scale (13.2% cal) = {pipe:.4f}")
    print(f"  head top-to-joint at pipeline scale = {pipe * f_top_joint:.3f} units")
    print(f"  total height at pipeline scale = {B + pipe * f_top_joint:.3f} units")
    print(f"  head top-to-joint at scale 1.0 (game as-is) = {f_top_joint:.3f} units")
    print(f"  total height at scale 1.0 = {B + f_top_joint:.3f} units")
    print(f"  head frac at scale 1.0 = {f_top_joint / (B + f_top_joint):.4f}")
    print(f"  head frac at pipeline scale = {pipe * f_top_joint / (B + pipe * f_top_joint):.4f}")
    print(f"  face width at pipeline scale = {pipe * (fx1-fx0):.3f} vs shoulder joint width {sw:.3f}")
    print(f"  face width at scale 1.0 = {fx1-fx0:.3f} vs shoulder joint width {sw:.3f}")
    return {"rid": rid, "B": B, "Fprime": f_top_joint, "neck_stub": f_neck_stub,
            "face_w": fx1 - fx0, "shoulder_w": sw, "pipe_scale": pipe,
            "joints": joints}


if __name__ == "__main__":
    rids = sys.argv[1:] or ["shinsuke-nakamura"]
    out = {}
    for rid in rids:
        out[rid] = probe(rid)
        print()
    json.dump({k: {kk: vv for kk, vv in v.items() if kk != "joints"}
               for k, v in out.items()},
              open(f"{W}/probe_proportions.json", "w"), indent=1)
