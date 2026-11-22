#!/usr/bin/env python3
"""Verification gate for the Tatanka JBOY models (Red Cloud, Batch C).

Adapted from wave 3h's verify_gate_jboy.py (Gangrel-hardcoded) with
Batch C paths + the shared checks imported from our convert-mcd gate.
Checks: A0 indices, A1 structure, A5 normals/winding, A6 torso-outward
(sub01), A7 skin-complete, JBOY A2 (UV orientation by skin-region
sampling on the anatomical meshes), A3 (texture assignment +
embedded-vs-DDS pixel match, BC7-safe via dds_load), A4 (all source
sub-objects present), B1 render sanity (--render only).

Usage: python3 verify_gate_tatanka.py [--render]
Exit 0 = all models pass. Exit 1 = at least one failure.
"""
import argparse
import json
import os
import struct
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
BATCHC = os.path.dirname(HERE)
sys.path.insert(0, os.path.join(BATCHC, "convert-mcd"))
sys.path.insert(0, os.path.join(BATCHC, "convert-mcd", "tools"))
sys.path.insert(0, os.path.expanduser(
    "~/workspace/joemashups-convert-wave3h/tools/yobj2glb"))

from verify_gate import (  # noqa: E402
    load_glb, accessor_data, region_skin_fraction,
    check_indices, check_structure, check_normals_winding,
    check_skin_complete, REGIONS, THRESHOLDS)
import yobj as yobjmod  # noqa: E402
from dds_load import load_dds_image  # noqa: E402

PAC_OUT = os.path.join(HERE, "pac-out")

INTENTIONAL_FLAT = {
    "red_cloud_tatanka_2k19": {
        "sub14_yCS_skin": "cmm_mouth not in .pac",
        "sub15_yCS_skin": "cmm_mouth not in .pac",
    },
    # 22504 alt: sub14/15 bind all_color (no cmm_mouth meshes) — no
    # intentional flats.
    "red_cloud_tatanka_2k19_alt": {},
}

MODELS = {
    "red_cloud_tatanka_2k19": {
        "glb": os.path.join(HERE, "converted-textured",
                            "red_cloud_tatanka_2k19.glb"),
        "sources": [
            os.path.join(PAC_OUT, "tatanka_22502", "ch22502", "EMD ",
                         "00022502", "0000.yobj"),
            os.path.join(PAC_OUT, "tatanka_22502", "ch22502", "EMD ",
                         "00022502", "2715.yobj"),
        ],
        "dds_dir": os.path.join(PAC_OUT, "tatanka_22502", "ch22502",
                                "EMD ", "00022502", "000A"),
        "render": os.path.join(HERE, "renders",
                               "red_cloud_tatanka_2k19_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
    },
    "red_cloud_tatanka_2k19_alt": {
        "glb": os.path.join(HERE, "converted-textured",
                            "red_cloud_tatanka_2k19_alt.glb"),
        "sources": [
            os.path.join(PAC_OUT, "tatanka_22504", "ch22504", "EMD ",
                         "00022504", "0000.yobj"),
            os.path.join(PAC_OUT, "tatanka_22504", "ch22504", "EMD ",
                         "00022504", "2715.yobj"),
        ],
        "dds_dir": os.path.join(PAC_OUT, "tatanka_22504", "ch22504",
                                "EMD ", "00022504", "000A"),
        "render": os.path.join(HERE, "renders",
                               "red_cloud_tatanka_2k19_alt_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
    },
}


def embedded_image_by_stem(js, binary, stem):
    """Return the PIL image embedded under the given texture stem."""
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


def check_uv_orientation_jboy(js, binary, cfg, log):
    """A2: body/head UVs must sample skin in the right 3D regions."""
    ok_all, details = True, []
    body_tex = embedded_image_by_stem(js, binary, cfg["body_tex"])
    if body_tex is None:
        log.append(("A2-uv-body", False,
                    f"no embedded {cfg['body_tex']} texture"))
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
    if cfg["head_tex"]:
        head_tex = embedded_image_by_stem(js, binary, cfg["head_tex"])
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


def check_texture_assignment_jboy(js, binary, name, cfg, log):
    """A3: every mesh textured or intentionally flat; no DEFAULT_FLAT
    grey; each embedded texture matches its source DDS."""
    import numpy as np
    from PIL import Image
    problems, details = [], []
    n_tex = n_flat = 0
    flat_ok = INTENTIONAL_FLAT.get(name, {})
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
                problems.append(f"{mesh['name']}: DEFAULT_FLAT grey "
                                f"(unresolved texture)")
            elif mesh["name"] not in flat_ok:
                problems.append(f"{mesh['name']}: flat without a "
                                f"recorded reason (add to "
                                f"INTENTIONAL_FLAT or texture it)")
    details.append(f"{n_tex} textured, {n_flat} flat")
    # embedded-vs-DDS pixel match (JPEG q88 + resize: allow diff < 8)
    for img_def in js.get("images", []):
        stem = img_def.get("name")
        src = os.path.join(cfg["dds_dir"], stem + ".dds")
        if not os.path.exists(src):
            problems.append(f"{stem}: source DDS missing")
            continue
        emb = embedded_image_by_stem(js, binary, stem)
        try:
            ref = load_dds_image(src).convert("RGB")
        except Exception as e:
            problems.append(f"{stem}: cannot read source DDS ({e})")
            continue
        if emb.size != ref.size:
            ref = ref.resize(emb.size, Image.LANCZOS)
        diff = np.abs(np.asarray(emb, dtype=int)
                      - np.asarray(ref, dtype=int)).mean()
        if diff > 8.0:
            problems.append(f"{stem}: embedded texture differs from "
                            f"source DDS (mean abs diff {diff:.1f} > 8)")
        else:
            details.append(f"{stem} matches source (diff {diff:.1f})")
    log.append(("A3-texture-assignment", not problems,
                "; ".join(details + problems)))


def check_parts_complete_jboy(js, cfg, log):
    """A4: every sub-object in the source .yobj files is present as a
    mesh in the GLB (matched by subNN_ prefix + count)."""
    expected = 0
    for src in cfg["sources"]:
        if not os.path.exists(src):
            log.append(("A4-parts", False, f"source missing: {src}"))
            return
        try:
            y = yobjmod.load(src)
        except Exception as e:
            log.append(("A4-parts", False, f"cannot parse {src}: {e}"))
            return
        expected += len(y.subobjects)
    have = [m["name"] for m in js.get("meshes", [])]
    n_sub = sum(1 for n in have if n.startswith("sub"))
    if n_sub != expected:
        log.append(("A4-parts", False,
                    f"expected {expected} sub-object meshes, "
                    f"found {n_sub}: {have}"))
    else:
        log.append(("A4-parts", True,
                    f"all {expected} source sub-objects present"))


def check_render_jboy(cfg, log):
    """B1: the existing Cycles render must be sane (no large black
    region in the figure's central band)."""
    out = cfg["render"]
    if not os.path.exists(out):
        log.append(("B1-render", False,
                    f"no render PNG: {out}"))
        return
    from PIL import Image
    im = Image.open(out).convert("RGB")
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


def gate_one(name, cfg, do_render, report):
    entry = {"glb": cfg["glb"], "checks": []}
    report[name] = entry
    if not os.path.exists(cfg["glb"]):
        entry["checks"].append(("exists", False, "GLB missing"))
        return False
    js, binary = load_glb(cfg["glb"])
    log = entry["checks"]
    check_indices(js, binary, log)
    check_structure(js, binary, log)
    check_normals_winding(js, binary, log,
                          torso_names=("sub01_yCS_skin",))
    check_skin_complete(js, log)
    check_uv_orientation_jboy(js, binary, cfg, log)
    check_texture_assignment_jboy(js, binary, name, cfg, log)
    check_parts_complete_jboy(js, cfg, log)
    if do_render:
        check_render_jboy(cfg, log)
    return all(ok for _, ok, _ in log)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--render", action="store_true",
                    help="also run Stage B (render sanity)")
    args = ap.parse_args()
    report = {}
    n_pass = n_fail = 0
    for name, cfg in sorted(MODELS.items()):
        ok = gate_one(name, cfg, args.render, report)
        n_pass += ok
        n_fail += (not ok)
        print(f"[{'PASS' if ok else 'FAIL'}] {name}")
        for cname, cok, detail in report[name]["checks"]:
            print(f"    {'ok ' if cok else 'BAD'} {cname}: {detail}")
    json.dump(report, open(os.path.join(HERE, "verify-gate-jboy.json"),
                           "w"), indent=1)
    print(f"\nJBOY GATE: {n_pass} PASS, {n_fail} FAIL")
    print("report -> verify-gate-jboy.json")
    sys.exit(0 if n_fail == 0 else 1)


if __name__ == "__main__":
    main()
