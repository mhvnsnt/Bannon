#!/usr/bin/env python3
"""Diagnose the small-head / squashed-torso defect on Nakamura's KoC2 render.

Measures the SOURCE .mdl geometry (no Blender): body + face files, the
pipeline's own scale math, and the rendered PNG's pixel profile.
"""
import json
import math
import os
import sys

sys.path.insert(0, "/home/hatch/workspace/nakamura-side-by-side/work/koc2-model")
from koc2_mdl_parse import parse_file  # noqa: E402

WORKDIR = "/home/hatch/workspace/creator-koc2-renders"
HEAD_FRAC = 0.132
SCALE = 1.88 / 17.88


def v3(v):
    return v[:3]


def eq(a, b, tol=0.01):
    return all(abs(a[i] - b[i]) < tol for i in range(3))


def find_neck(sections):
    pelvis = None
    for i, s in enumerate(sections):
        if eq(v3(s["vec4"]), (0, 0, 0)) and not eq(v3(s["vecs"][2]), (0, 0, 0)):
            pelvis = i
            break
    cur = pelvis
    chain = [cur]
    for _ in range(10):
        cur_v2 = v3(sections[cur]["vecs"][2])
        nxt = None
        for i, s in enumerate(sections):
            if i == cur:
                continue
            if (eq(v3(s["vec4"]), cur_v2)
                    and abs(v3(s["vecs"][2])[0]) < 0.1
                    and not eq(v3(s["vecs"][2]), cur_v2)):
                nxt = i
                break
        if nxt is None:
            break
        chain.append(nxt)
        cur = nxt
    return chain


def yrange(sections):
    ys = [v["pos"][1] for s in sections for p in s["packets"] for v in p["verts"]]
    return min(ys), max(ys)


def face_height(face):
    ys = [v["pos"][1] for s in face["sections"] for p in s["packets"]
          for v in p["verts"] if v["pos"][1] <= 0.6]
    return max(ys) - min(ys)


def main():
    body = parse_file(os.path.join(WORKDIR, "mdl", "file05568.bin"), scale=16.0)
    face = parse_file(os.path.join(WORKDIR, "mdl", "file02149.bin"), scale=4096.0)

    chain = find_neck(body["sections"])
    print("neck chain sections:", chain)
    neck = v3(body["sections"][chain[-1]]["vecs"][2])
    print("neck joint (body space):", [round(c, 3) for c in neck])
    bmin_y, bmax_y = yrange(body["sections"])
    print(f"body y range: {bmin_y:.3f} .. {bmax_y:.3f}  (y DOWN; max=feet)")
    B = bmax_y - neck[1]
    F = face_height(face)
    scale = (HEAD_FRAC / (1.0 - HEAD_FRAC)) * B / F
    print(f"B (neck->feet) = {B:.3f}  F (face height) = {F:.3f}  scale = {scale:.4f}")
    print(f"head height as coded = F*scale = {F*scale:.3f} units = {F*scale*SCALE:.3f} m")
    print(f"total height = {B + F*scale:.3f} units = {(B+F*scale)*SCALE:.3f} m")
    print(f"head frac as coded = {F*scale/(B+F*scale):.4f}")

    # ---- face section anatomy: where is the chin? where is the neck? ----
    print("\n--- FACE sections (file 2149) ---")
    for si, s in enumerate(face["sections"]):
        ys = [v["pos"][1] for p in s["packets"] for v in p["verts"]]
        xs = [v["pos"][0] for p in s["packets"] for v in p["verts"]]
        zs = [v["pos"][2] for p in s["packets"] for v in p["verts"]]
        nv = sum(len(p["verts"]) for p in s["packets"])
        if nv == 0:
            continue
        print(f"sec {si:2d} nverts={nv:4d} y {min(ys):6.2f}..{max(ys):6.2f} "
              f"x {min(xs):6.2f}..{max(xs):6.2f} z {min(zs):6.2f}..{max(zs):6.2f} "
              f"vec2={[round(c,2) for c in v3(s['vecs'][2])]} vec4={[round(c,2) for c in v3(s['vec4'])]}")

    # ---- body section anatomy: shoulder width, torso width ----
    print("\n--- BODY sections (file 5568) ---")
    for si, s in enumerate(body["sections"]):
        ys = [v["pos"][1] for p in s["packets"] for v in p["verts"]]
        xs = [v["pos"][0] for p in s["packets"] for v in p["verts"]]
        nv = sum(len(p["verts"]) for p in s["packets"])
        if nv == 0:
            continue
        print(f"sec {si:2d} nverts={nv:4d} y {min(ys):6.2f}..{max(ys):6.2f} "
              f"x {min(xs):6.2f}..{max(xs):6.2f} "
              f"vec2={[round(c,2) for c in v3(s['vecs'][2])]}")

    # ---- key measurements in assembled body space ----
    # Face verts in body space: pos = neck + v*scale
    fxs = [neck[0] + v["pos"][0] * scale for s in face["sections"]
           for p in s["packets"] for v in p["verts"] if v["pos"][1] <= 0.6]
    fys = [neck[1] + v["pos"][1] * scale for s in face["sections"]
           for p in s["packets"] for v in p["verts"] if v["pos"][1] <= 0.6]
    head_w = max(fxs) - min(fxs)
    print(f"\nHEAD (face verts y<=0.6, scaled): width={head_w:.3f} units "
          f"= {head_w*SCALE:.3f} m ; height={max(fys)-min(fys):.3f} units")
    # Head width in the skull band only (y from top to chin-ish: face-local y -3.04..0)
    fxs2 = [neck[0] + v["pos"][0] * scale for s in face["sections"]
            for p in s["packets"] for v in p["verts"] if -3.2 <= v["pos"][1] <= 0.0]
    print(f"HEAD skull band (face y -3.2..0): width={max(fxs2)-min(fxs2):.3f} units "
          f"= {(max(fxs2)-min(fxs2))*SCALE:.3f} m")

    # Body widths: shoulder band = verts within 1.5 units below neck y;
    # chest band = 2..5 below neck; waist band = 5..8 below neck.
    def band_width(y0, y1, label):
        xs = [v["pos"][0] for s in body["sections"] for p in s["packets"]
              for v in p["verts"] if y0 <= v["pos"][1] <= y1]
        if not xs:
            print(f"{label}: no verts")
            return 0.0
        w = max(xs) - min(xs)
        print(f"{label}: width={w:.3f} units = {w*SCALE:.3f} m "
              f"(frac of height {w/(B+F*scale):.3f})")
        return w
    ny = neck[1]
    band_width(ny - 0.5, ny + 1.5, "SHOULDER band (neck-0.5..+1.5)")
    band_width(ny + 1.5, ny + 4.0, "CHEST band (neck+1.5..+4)")
    band_width(ny + 4.0, ny + 7.0, "WAIST band (neck+4..+7)")
    band_width(bmax_y - 3.0, bmax_y, "FEET band")
    # Shoulder JOINT positions (sections 13/26 vec2)
    for si in (13, 26):
        print(f"shoulder sec {si} vec2 = {[round(c,2) for c in v3(body['sections'][si]['vecs'][2])]}")
    # total body width (arms out in rest pose)
    allx = [v["pos"][0] for s in body["sections"] for p in s["packets"] for v in p["verts"]]
    print(f"body total X span (rest pose, arms out) = {max(allx)-min(allx):.3f} units")

    # Real-human reference (adult male, 1.88m):
    # head height ~0.24m (12.8%), head width ~0.155m, shoulder (biacromial)
    # width ~0.42m (22%), chest ~0.40m, waist ~0.33m.
    print("\n--- REFERENCE (real 1.88m man) ---")
    print("head height ~0.24m (12.8%), head width ~0.155m, "
          "shoulder width ~0.42m (22%), chest ~0.40m")


if __name__ == "__main__":
    main()
