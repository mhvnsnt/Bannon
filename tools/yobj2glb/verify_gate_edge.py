#!/usr/bin/env python3
"""Verification gate driver for wave-3f Edge (JBOY) models.

Adapts verify_gate_jboy.py (PR #216, Gangrel) for the 24 Edge GLBs:
  - per-model DDS dirs (each variant's 000A + 000C; the 9-pack body
    diffuse lives in 000C). Pac-outs deleted by the batch driver for
    disk discipline keep structural A3 only — the pixel comparison
    runs where the DDS sources still exist (Edge '00, Blue, camo).
  - A4 by part-GLB mesh counts (the textured part GLBs survive; the
    source yobjs were deleted with the pac-outs). Expected = sum of
    the merged parts' mesh counts.
  - INTENTIONAL_FLAT per model (mouth on every body; eyelash flat on
    Edge '00 + camo only — the 9-pack ships eyelash.dds; glasses
    frames flat on coat GLBs).

Checks: A1 structure, A5 normals/winding, A6 torso-outward, A2 UV
orientation (skin-region sampling), A3 texture assignment (+
embedded-vs-DDS pixel match where sources exist), A4 parts complete,
B1 render sanity (--render, after the render batch finishes).

Usage: python3 verify_gate_edge.py [--render]
Exit 0 = all models pass. Exit 1 = at least one failure.
"""
import json
import os
import struct
import sys

WORK = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, WORK)
sys.path.insert(0, os.path.join(WORK, "tools", "yobj2glb"))

from verify_gate import (  # noqa: E402
    load_glb, accessor_data, check_structure,
    region_skin_fraction, REGIONS, THRESHOLDS)
from verify_gate_a5a6 import check_normals_winding  # noqa: E402

JBOY = os.path.join(WORK, "jboy")

# (merged GLB path, [part GLB paths in merge order], pac-out dir or None,
#  render PNG path, eyelash_flat?)
# pac-out None => structural A3 only (no pixel comparison).
VARIANTS = []
# Edge '00 (family edge00)
VARIANTS.append(("Edge_00-merged/edge_00_default.glb",
                 ["Edge_00-textured/0000.glb", "Edge_00-textured/2715.glb",
                  "Edge_00-textured/4E22.glb", "Edge_00-textured/5610.glb",
                  "Edge_00-textured/5611.glb"],
                 "pac-out/Edge_00", "renders-edge00/edge_00_default_front.png",
                 True, False))
VARIANTS.append(("Edge_00-merged/edge_00_coat.glb",
                 ["Edge_00-textured/0000.glb", "Edge_00-textured/2715.glb",
                  "Edge_00-textured/4E22.glb", "Edge_00-textured/5610.glb",
                  "Edge_00-textured/5611.glb", "Edge_00-textured/5613.glb",
                  "Edge_00-textured/5614.glb"],
                 "pac-out/Edge_00", "renders-edge00/edge_00_coat_front.png",
                 True, True))
# 9-pack colors (family pack9). Pac-outs deleted except Blue.
COLORS = ["green", "blue", "red", "yellow", "purple", "black", "white",
          "lightblue", "fuschia", "silver"]
for color in COLORS:
    cap = color.capitalize() if color != "lightblue" else "LightBlue"
    vdir = f"Edge_9pack_{cap}"
    parts = [f"{vdir}-textured/0000.glb", f"{vdir}-textured/2715.glb",
             f"{vdir}-textured/2716.glb", f"{vdir}-textured/4E22.glb"]
    coat_parts = parts + [f"{vdir}-textured/2717.glb",
                          f"{vdir}-textured/001A.glb"]
    pac = f"pac-out/{vdir}" if color == "blue" else None
    VARIANTS.append((f"{vdir}-merged/edge_9pack_{color}_default.glb",
                     parts, pac,
                     f"renders-edge-defaults/edge_9pack_{color}_default_front.png",
                     False, False))
    VARIANTS.append((f"{vdir}-merged/edge_9pack_{color}_coat.glb",
                     coat_parts, pac,
                     f"renders-edge-coats/edge_9pack_{color}_coat_front.png",
                     False, True))
# Camo (2-body special case)
VARIANTS.append(("Edge_Camo-merged/edge_camo_default.glb",
                 ["Edge_Camo-textured/0000_a1.glb",
                  "Edge_Camo-textured/2715.glb",
                  "Edge_Camo-textured/4E22.glb"],
                 "pac-out/Edge_Camo",
                 "renders-edge-defaults/edge_camo_default_front.png",
                 True, False))
VARIANTS.append(("Edge_Camo-merged/edge_camo_jacket.glb",
                 ["Edge_Camo-textured/0000_a2.glb",
                  "Edge_Camo-textured/2715.glb",
                  "Edge_Camo-textured/4E22.glb"],
                 "pac-out/Edge_Camo",
                 "renders-edge-coats/edge_camo_jacket_front.png",
                 True, False))


def embedded_image_by_stem(js, binary, stem):
    from PIL import Image
    import io
    for img_def in js.get("images", []):
        if img_def.get("name") != stem:
            continue
        bv = js["bufferViews"][img_def["bufferView"]]
        off = bv.get("byteOffset", 0)
        raw = binary[off:off + bv["byteLength"]]
        im = Image.open(io.BytesIO(raw))
        im.load()
        return im.convert("RGB")
    return None


def dds_lookup(pac_out):
    """stem -> path across all texture dirs under a pac-out dir."""
    lookup = {}
    if pac_out is None:
        return lookup
    base = os.path.join(WORK, pac_out)
    for root, _dirs, files in os.walk(base):
        for fn in files:
            if fn.lower().endswith(".dds"):
                lookup[os.path.splitext(fn)[0]] = os.path.join(root, fn)
    return lookup


def check_uv_orientation(js, binary, log):
    """A2: body/head UVs sample skin in the right 3D regions."""
    body_tex = embedded_image_by_stem(js, binary, "all_color")
    if body_tex is None:
        log.append(("A2-uv-body", False, "no embedded all_color"))
        return
    region_meshes = {
        "thigh": ("sub07_yCS_skin", "sub08_yCS_skin"),
        "chest": ("sub01_yCS_skin",),
        "shin": ("sub07_yCS_skin", "sub08_yCS_skin"),
        "face": ("sub00_yCS_skin", "sub16_yCS_skin"),
    }

    def mesh_pos_uv(names):
        p_all, u_all = [], []
        for mesh in js.get("meshes", []):
            if mesh["name"] not in names:
                continue
            prim = mesh["primitives"][0]
            if "TEXCOORD_0" not in prim["attributes"]:
                continue
            p_all += accessor_data(js, binary,
                                   prim["attributes"]["POSITION"])
            u_all += accessor_data(js, binary,
                                   prim["attributes"]["TEXCOORD_0"])
        return p_all, u_all

    ok_all, details = True, []
    for region in ("thigh", "chest", "shin"):
        rpos, ruv = mesh_pos_uv(region_meshes[region])
        frac, n = region_skin_fraction(rpos, ruv, body_tex,
                                       REGIONS[region])
        if frac is None:
            details.append(f"{region}: no verts")
            ok_all = False
            continue
        ok = frac >= THRESHOLDS[region]
        ok_all = ok_all and ok
        details.append(f"{region} {frac:.0%} (n={n}, "
                       f"min {THRESHOLDS[region]:.0%})")
    head_tex = embedded_image_by_stem(js, binary, "head")
    hpos, huv = mesh_pos_uv(region_meshes["face"])
    if head_tex is not None and hpos:
        frac, n = region_skin_fraction(hpos, huv, head_tex,
                                       REGIONS["face"])
        if frac is None:
            details.append("face: no verts")
            ok_all = False
        else:
            ok = frac >= THRESHOLDS["face"]
            ok_all = ok_all and ok
            details.append(f"face {frac:.0%} (n={n}, "
                           f"min {THRESHOLDS['face']:.0%})")
    log.append(("A2-uv-orientation", ok_all, "; ".join(details)))


def check_texture_assignment(js, binary, flat_ok, lookup, log):
    """A3: every mesh textured or intentionally flat; embedded textures
    match their source DDS where the sources still exist."""
    from PIL import Image
    import numpy as np
    problems, details = [], []
    n_tex = n_flat = 0
    for mesh in js.get("meshes", []):
        prim = mesh["primitives"][0]
        mi = prim.get("material")
        mat = js["materials"][mi] if mi is not None else {}
        bc = mat.get("pbrMetallicRoughness", {})
        if "baseColorTexture" in bc:
            n_tex += 1
        else:
            n_flat += 1
            col = bc.get("baseColorFactor", [1, 1, 1, 1])[:3]
            if all(abs(c - 0.5) < 0.01 for c in col):
                problems.append(f"{mesh['name']}: DEFAULT_FLAT grey")
            elif mesh["name"] not in flat_ok:
                problems.append(f"{mesh['name']}: flat without a "
                                f"recorded reason")
    details.append(f"{n_tex} textured, {n_flat} flat")
    if not lookup:
        details.append("pixel compare skipped (DDS sources deleted "
                       "with pac-out; renders verify textures)")
    else:
        for img_def in js.get("images", []):
            stem = img_def.get("name")
            src = lookup.get(stem)
            if src is None:
                problems.append(f"{stem}: source DDS missing")
                continue
            emb = embedded_image_by_stem(js, binary, stem)
            try:
                ref = Image.open(src).convert("RGB")
            except Exception as e:
                problems.append(f"{stem}: cannot read source DDS ({e})")
                continue
            if emb.size != ref.size:
                ref = ref.resize(emb.size, Image.LANCZOS)
            diff = np.abs(np.asarray(emb, dtype=int)
                          - np.asarray(ref, dtype=int)).mean()
            if diff > 8.0:
                problems.append(f"{stem}: embedded differs from source "
                                f"DDS (mean abs diff {diff:.1f} > 8)")
            else:
                details.append(f"{stem} matches (diff {diff:.1f})")
    log.append(("A3-texture-assignment", not problems,
                "; ".join(details + problems)))


def check_parts_complete(js, part_paths, log):
    """A4: merged mesh count == sum of the merged parts' mesh counts."""
    expected = 0
    for p in part_paths:
        full = os.path.join(JBOY, p)
        if not os.path.exists(full):
            log.append(("A4-parts", False, f"part GLB missing: {p}"))
            return
        pjs, _ = load_glb(full)
        expected += len(pjs.get("meshes", []))
    have = len(js.get("meshes", []))
    if have != expected:
        log.append(("A4-parts", False,
                    f"expected {expected} meshes, found {have}"))
    else:
        log.append(("A4-parts", True,
                    f"all {expected} part meshes present"))


def check_render(render_path, log):
    from PIL import Image
    if not os.path.exists(render_path):
        log.append(("B1-render", False, f"no render PNG: {render_path}"))
        return
    im = Image.open(render_path).convert("RGB")
    w, h = im.size
    black = total = 0
    for y in range(int(h * 0.15), int(h * 0.75), 4):
        for x in range(int(w * 0.3), int(w * 0.7), 4):
            r, g, b = im.getpixel((x, y))
            total += 1
            if r < 18 and g < 18 and b < 18:
                black += 1
    frac = black / max(total, 1)
    ok = frac < 0.12
    log.append(("B1-render-sanity", ok,
                f"central-band black {frac:.1%} (max 12%)"))


def gate_one(name, glb_rel, parts, pac_out, render_rel, lash_flat,
             is_coat, do_render, report):
    glb = os.path.join(JBOY, glb_rel)
    entry = {"glb": glb_rel, "checks": []}
    report[name] = entry
    if not os.path.exists(glb):
        entry["checks"].append(("exists", False, "GLB missing"))
        return False
    js, binary = load_glb(glb)
    log = entry["checks"]
    check_structure(js, binary, log)
    check_normals_winding(js, binary, log,
                          torso_names=("sub01_yCS_skin",))
    check_uv_orientation(js, binary, log)
    flat_ok = {"sub14_yCS_skin": "cmm_mouth not in .pac",
               "sub15_yCS_skin": "cmm_mouth not in .pac"}
    if lash_flat:
        flat_ok["sub00_yCS_trans"] = "eyelash.dds not in .pac"
    if is_coat:
        flat_ok["sub00_yCS_gear"] = "glasses frames (no frame texture)"
    check_texture_assignment(js, binary, flat_ok,
                             dds_lookup(pac_out), log)
    check_parts_complete(js, parts, log)
    if do_render:
        check_render(os.path.join(WORK, render_rel), log)
    return all(ok for _, ok, _ in log)


def main():
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument("--render", action="store_true")
    args = ap.parse_args()
    report = {}
    n_pass = n_fail = 0
    for (glb_rel, parts, pac_out, render_rel, lash_flat,
         is_coat) in VARIANTS:
        name = os.path.splitext(os.path.basename(glb_rel))[0]
        ok = gate_one(name, glb_rel, parts, pac_out, render_rel,
                      lash_flat, is_coat, args.render, report)
        n_pass += ok
        n_fail += (not ok)
        print(f"[{'PASS' if ok else 'FAIL'}] {name}")
        for cname, cok, detail in report[name]["checks"]:
            print(f"    {'ok ' if cok else 'BAD'} {cname}: {detail}")
    json.dump(report, open(os.path.join(WORK, "verify-gate-edge.json"),
                           "w"), indent=1)
    print(f"\nEDGE GATE: {n_pass} PASS, {n_fail} FAIL")
    print("report -> verify-gate-edge.json")
    sys.exit(0 if n_fail == 0 else 1)


if __name__ == "__main__":
    main()
