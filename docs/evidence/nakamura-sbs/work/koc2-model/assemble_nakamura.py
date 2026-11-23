#!/usr/bin/env python3
"""Assemble Nakamura's KoC2 model: body (file 5568) + face (file 2149).

Face attaches at the body neck joint (body s39 vec2), scaled so the head
is ~13% of total height (S=0.65; the game-scale is not in the files, this
is fit from human proportions and eye-verified on the render).
Usage: assemble_nakamura.py [face_scale] [--obj out.obj]
"""
import copy
import sys

sys.path.insert(0, "/home/hatch/workspace/nakamura-side-by-side/work/koc2-model")
from koc2_mdl_parse import parse_file, write_obj

BASE = "/home/hatch/workspace/grok-declined-items/lane-koc2/extract/kc2fire001/"
FACE_SCALE = 0.65


def assemble(face_scale=FACE_SCALE):
    body = parse_file(BASE + "file05568.bin")
    face = parse_file(BASE + "file02149.bin")
    neck = body["sections"][39]["vecs"][2][:3]  # (x, y, z), KoC2 coords
    # transform face verts into body space
    f2 = copy.deepcopy(face)
    for s in f2["sections"]:
        for p in s["packets"]:
            for v in p["verts"]:
                x, y, z = v["pos"]
                v["pos"] = (neck[0] + x * face_scale,
                            neck[1] + y * face_scale,
                            neck[2] + z * face_scale)
        # transform the section vecs too (for the rig)
        s["vecs"] = [tuple([neck[i] + c * face_scale for i, c in enumerate(vec[:3])] + [vec[3]])
                     for vec in s["vecs"]]
        s["vec4"] = tuple([neck[i] + c * face_scale for i, c in enumerate(s["vec4"][:3])] + [s["vec4"][3]])
    merged = {"path": "nakamura", "size": 0, "trailer": 0, "scale": 16.0,
              "sections": body["sections"] + f2["sections"],
              "body_nsec": len(body["sections"]),
              "face_scale": face_scale, "neck": neck}
    return merged, body, f2


def main(argv):
    scale = FACE_SCALE
    obj_out = None
    args = [a for a in argv[1:]]
    if args and not args[0].startswith("--"):
        scale = float(args[0])
        args = args[1:]
    if "--obj" in args:
        obj_out = args[args.index("--obj") + 1]
    merged, body, face = assemble(scale)
    xs, ys, zs = [], [], []
    nv = 0
    for s in merged["sections"]:
        for p in s["packets"]:
            for v in p["verts"]:
                xs.append(v["pos"][0]); ys.append(v["pos"][1]); zs.append(v["pos"][2])
                nv += 1
    print(f"face_scale={scale} neck={tuple(round(c,2) for c in merged['neck'])}")
    print(f"merged: {len(merged['sections'])} sections, {nv} verts")
    print(f"  x[{min(xs):.2f},{max(xs):.2f}] y[{min(ys):.2f},{max(ys):.2f}] "
          f"z[{min(zs):.2f},{max(zs):.2f}] height={max(ys)-min(ys):.2f}")
    if obj_out:
        write_obj(merged, obj_out)
        print("wrote", obj_out)


if __name__ == "__main__":
    main(sys.argv)
