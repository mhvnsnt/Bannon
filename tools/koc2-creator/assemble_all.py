#!/usr/bin/env python3
"""Generalized KoC2 assembly: body + face (+ costume) -> one OBJ per
wrestler, for all 155 entries in manifest.json.

Face attaches at the body neck joint (verified: s39 on all 50 bodies via
the center-chain walk pelvis s1 -> spine s11 -> chest s12 -> neck s39).
Face scale is per-wrestler: s = 0.1521 * B / F, where B = body height
(neck->feet) and F = face local y-range. This reproduces the Nakamura
fit (s=0.65, head = 13.2% of total height) on every body.
Costume meshes are already in body space (verified on Taue) — merged as-is.
Writes obj/<roster_id>.obj + assembly_report.json.
"""
import copy
import json
import os
import sys

sys.path.insert(0, "/home/hatch/workspace/nakamura-side-by-side/work/koc2-model")
from koc2_mdl_parse import parse_file, write_obj  # noqa: E402

MDL = "mdl"
OUT = "obj"
os.makedirs(OUT, exist_ok=True)
HEAD_FRAC = 0.132  # head height / total height (Nakamura fit)


def v3(v):
    return v[:3]


def eq(a, b, tol=0.01):
    return all(abs(a[i] - b[i]) < tol for i in range(3))


def find_neck(sections):
    """Center-chain walk: pelvis (vec4=origin) -> centered children."""
    pelvis = None
    for i, s in enumerate(sections):
        if eq(v3(s["vec4"]), (0, 0, 0)) and not eq(v3(s["vecs"][2]), (0, 0, 0)):
            pelvis = i
            break
    assert pelvis is not None, "no pelvis section"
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


def assemble(entry):
    # Explicit scales (see build_pose_render.py): auto-detect misreads
    # body 6604 as /4096. Bodies are /16, faces are /4096 — always.
    body = parse_file(os.path.join(MDL, f"file{entry['body_file']:05d}.bin"), scale=16.0)
    face = parse_file(os.path.join(MDL, f"file{entry['face_file']:05d}.bin"), scale=4096.0)
    cost = None
    if entry["costume_file"] is not None:
        cost = parse_file(os.path.join(MDL, f"file{entry['costume_file']:05d}.bin"), scale=16.0)
    chain = find_neck(body["sections"])
    neck_sec = chain[-1]
    neck = v3(body["sections"][neck_sec]["vecs"][2])
    # body height: neck -> feet (KoC2 y is DOWN: feet have max y)
    _, body_max_y = yrange(body["sections"])
    B = body_max_y - neck[1]
    fmin, fmax = yrange(face["sections"])
    F = fmax - fmin
    scale = (HEAD_FRAC / (1.0 - HEAD_FRAC)) * B / F
    # transform face into body space
    f2 = copy.deepcopy(face)
    for s in f2["sections"]:
        for p in s["packets"]:
            for v in p["verts"]:
                x, y, z = v["pos"]
                v["pos"] = (neck[0] + x * scale,
                            neck[1] + y * scale,
                            neck[2] + z * scale)
        s["vecs"] = [tuple([neck[i] + c * scale for i, c in enumerate(vec[:3])] + [vec[3]])
                     for vec in s["vecs"]]
        s["vec4"] = tuple([neck[i] + c * scale for i, c in enumerate(s["vec4"][:3])] + [s["vec4"][3]])
    sections = body["sections"] + (cost["sections"] if cost else []) + f2["sections"]
    merged = {"path": entry["roster_id"], "size": 0, "trailer": 0, "scale": 16.0,
              "sections": sections,
              "body_nsec": len(body["sections"]),
              "face_scale": scale, "neck": neck}
    return merged, {"neck_section": neck_sec, "chain": chain,
                    "face_scale": round(scale, 4), "body_height": round(B, 3),
                    "face_local_h": round(F, 3),
                    "head_h": round(F * scale, 3)}


def main():
    man = json.load(open("manifest.json"))
    report = {}
    for e in man:
        merged, stats = assemble(e)
        out = os.path.join(OUT, e["roster_id"] + ".obj")
        write_obj(merged, out)
        nv = sum(len(p["verts"]) for s in merged["sections"] for p in s["packets"])
        xs, ys, zs = [], [], []
        for s in merged["sections"]:
            for p in s["packets"]:
                for v in p["verts"]:
                    xs.append(v["pos"][0]); ys.append(v["pos"][1]); zs.append(v["pos"][2])
        stats.update({"obj": out, "obj_bytes": os.path.getsize(out), "verts": nv,
                      "sections": len(merged["sections"]),
                      "x": [round(min(xs), 2), round(max(xs), 2)],
                      "y": [round(min(ys), 2), round(max(ys), 2)],
                      "z": [round(min(zs), 2), round(max(zs), 2)],
                      "height": round(max(ys) - min(ys), 2),
                      "head_frac": round(stats["head_h"] / (max(ys) - min(ys)), 3)})
        report[e["roster_id"]] = stats
    json.dump(report, open("assembly_report.json", "w"), indent=1)
    scales = [s["face_scale"] for s in report.values()]
    heads = [s["head_frac"] for s in report.values()]
    print(f"assembled {len(report)} OBJs")
    print(f"face_scale range: {min(scales):.3f}–{max(scales):.3f}")
    print(f"head_frac range: {min(heads):.3f}–{max(heads):.3f} (target 0.132)")
    print(f"total OBJ size: {sum(s['obj_bytes'] for s in report.values()) / 1e6:.1f} MB")


if __name__ == "__main__":
    main()
