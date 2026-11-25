#!/usr/bin/env python3
"""Audit all 155 KoC2 head proportions (pure Python, no Blender).

For each wrestler, computes the OLD face scale (F = full y-range over
y<=0.6 verts, incl. the neck stub below the joint) and the NEW scale
(F' = top-of-head to neck JOINT = -min_y), plus the VISIBLE head fraction
(top-to-chin) each produces. Flags outliers (tall hair/horns inflating F',
masks, extreme scale changes).

The defect: F includes ~0.55 units of neck stub below the joint, so the
calibration's "13.2% head" counted neck as head; the visible head came out
~10-11% instead of 13.2%.
"""
import json
import os
import sys

sys.path.insert(0, "/home/hatch/workspace/nakamura-side-by-side/work/koc2-model")
from koc2_mdl_parse import parse_file  # noqa: E402

WORKDIR = "/home/hatch/workspace/creator-koc2-renders"
HEAD_FRAC = 0.132
K = HEAD_FRAC / (1.0 - HEAD_FRAC)  # 0.15207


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


def main():
    man = json.load(open(os.path.join(WORKDIR, "manifest.json")))
    bodies = {}
    rows = []
    for e in man:
        bf = e["body_file"]
        if bf not in bodies:
            body = parse_file(os.path.join(WORKDIR, "mdl", f"file{bf:05d}.bin"), scale=16.0)
            chain = find_neck(body["sections"])
            neck = v3(body["sections"][chain[-1]]["vecs"][2])
            bmax = max(v["pos"][1] for s in body["sections"] for p in s["packets"] for v in p["verts"])
            bodies[bf] = (bmax - neck[1], neck)
        B, neck = bodies[bf]
        face = parse_file(os.path.join(WORKDIR, "mdl", f"file{e['face_file']:05d}.bin"), scale=4096.0)
        ys = [v["pos"][1] for s in face["sections"] for p in s["packets"]
              for v in p["verts"] if v["pos"][1] <= 0.6]
        F_old = max(ys) - min(ys)
        F_new = -min(ys)  # top of head to neck joint (chin level)
        s_old = K * B / F_old
        s_new = K * B / F_new
        # visible head (top to chin~joint) as a fraction of total height
        vis_old = (F_new * s_old) / (B + F_new * s_old)
        vis_new = (F_new * s_new) / (B + F_new * s_new)
        # which section holds the top vert? (horn/hair spike check)
        top_sec, top_nv = None, 0
        max_sec_nv = 0
        for si, s in enumerate(face["sections"]):
            nv = sum(len(p["verts"]) for p in s["packets"])
            max_sec_nv = max(max_sec_nv, nv)
            sys_min = min((v["pos"][1] for p in s["packets"] for v in p["verts"]
                           if v["pos"][1] <= 0.6), default=None)
            if sys_min is not None and abs(sys_min - min(ys)) < 1e-9:
                top_sec, top_nv = si, nv
        rows.append({
            "roster_id": e["roster_id"], "face_file": e["face_file"],
            "body_file": bf, "B": round(B, 2), "F_old": round(F_old, 2),
            "F_new": round(F_new, 2), "s_old": round(s_old, 3),
            "s_new": round(s_new, 3), "ratio": round(s_new / s_old, 3),
            "vis_old": round(vis_old, 3), "vis_new": round(vis_new, 3),
            "top_sec": top_sec, "top_nv": top_nv, "max_sec_nv": max_sec_nv,
        })

    json.dump(rows, open(os.path.join(WORKDIR, "head_audit.json"), "w"), indent=1)
    n = len(rows)
    aff = [r for r in rows if r["vis_old"] < 0.12]
    print(f"wrestlers: {n}")
    print(f"visible head < 12% under OLD scale (affected): {len(aff)}")
    print(f"vis_old range: {min(r['vis_old'] for r in rows):.3f} .. "
          f"{max(r['vis_old'] for r in rows):.3f}  "
          f"mean {sum(r['vis_old'] for r in rows)/n:.3f}")
    print(f"vis_new range: {min(r['vis_new'] for r in rows):.3f} .. "
          f"{max(r['vis_new'] for r in rows):.3f}  "
          f"mean {sum(r['vis_new'] for r in rows)/n:.3f}")
    print(f"scale ratio new/old: {min(r['ratio'] for r in rows):.3f} .. "
          f"{max(r['ratio'] for r in rows):.3f}  "
          f"mean {sum(r['ratio'] for r in rows)/n:.3f}")
    print(f"F_new range: {min(r['F_new'] for r in rows):.2f} .. "
          f"{max(r['F_new'] for r in rows):.2f}")
    # outliers: top vert in a small section (<20% of the largest section)
    print("\n--- top vert in a SMALL section (possible horn/tall-hair spike) ---")
    for r in rows:
        if r["top_nv"] < 0.2 * r["max_sec_nv"]:
            print(f"  {r['roster_id']}: top_sec={r['top_sec']} nv={r['top_nv']} "
                  f"(max {r['max_sec_nv']}) F_new={r['F_new']} s_new={r['s_new']}")
    print("\n--- largest scale increases (most affected) ---")
    for r in sorted(rows, key=lambda r: -r["ratio"])[:12]:
        print(f"  {r['roster_id']}: {r['s_old']} -> {r['s_new']} (x{r['ratio']}) "
              f"vis {r['vis_old']} -> {r['vis_new']}")
    print("\n--- smallest scale increases (least affected) ---")
    for r in sorted(rows, key=lambda r: r["ratio"])[:8]:
        print(f"  {r['roster_id']}: {r['s_old']} -> {r['s_new']} (x{r['ratio']}) "
              f"vis {r['vis_old']} -> {r['vis_new']}")
    nak = [r for r in rows if r["roster_id"] == "shinsuke-nakamura"][0]
    print(f"\nNAKAMURA: {json.dumps(nak)}")


if __name__ == "__main__":
    main()
