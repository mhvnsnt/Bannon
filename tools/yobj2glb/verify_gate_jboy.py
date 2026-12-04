#!/usr/bin/env python3
"""Verification gate driver for JBOY (2K19/2K20 YOBJ) models.

Same permanent gate as verify_gate.py (Mars's rule: nothing broken
reaches Mars or a PR), adapted for the JBOY pipeline's mesh/material
naming (subNN_yCS_* meshes, yCS_* materials, all_color/head/hair/color
textures) and multi-file sources (one .pac unpacks to a main YOBJ + a
hair YOBJ + a gear YOBJ).

Checks: A1 structure, A5 normals/winding, A6 torso-outward (shared
with the .mcd gate) + JBOY A2 (UV orientation by skin-region sampling
across all body meshes), A3 (texture assignment + embedded-vs-DDS
pixel match), A4 (all source sub-objects present as meshes), B1
(render sanity on the existing Cycles render).

Usage: python3 verify_gate_jboy.py [--render]
Exit 0 = all models pass. Exit 1 = at least one failure.
"""
import json
import os
import struct
import sys

WORK = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, WORK)
sys.path.insert(0, os.path.join(WORK, "tools", "jboy"))

from verify_gate import (  # noqa: E402
    load_glb, accessor_data, is_skin, region_skin_fraction,
    check_structure, check_normals_winding, check_crush,
    REGIONS, THRESHOLDS)

import yobj as yobjmod  # noqa: E402

JBOY = os.path.join(WORK, "jboy")
DDS_DIR = os.path.join(JBOY, "pac-out", "ch70602", "EMD ", "00070602",
                       "000A")
# Intentionally flat meshes (no texture in the source .pac; flat color
# is the correct treatment, NOT an unresolved texture).
INTENTIONAL_FLAT = {
    "gangrel_full": {"sub15_yCS_skin": "cmm_mouth not in .pac"},
    "gangrel_gear_full": {"sub15_yCS_skin": "cmm_mouth not in .pac"},
}
# Intentionally REMOVED meshes (proven redundant by a hide-test render;
# the mesh is dropped from the GLB, so A4 expects one fewer sub-object).
# {model name: {mesh name: reason}}
INTENTIONAL_REMOVED = {}

MODELS = {
    "gangrel_full": {
        "glb": os.path.join(JBOY, "gangrel_full.glb"),
        "sources": [
            os.path.join(WORK, "extracted", "Gangrel",
                         "gangrel_payload.bin"),
            os.path.join(JBOY, "pac-out", "ch70602", "EMD ", "00070602",
                         "2715.yobj"),
        ],
        "render": os.path.join(JBOY, "renders", "gangrel_full_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
    },
    "gangrel_gear": {
        "glb": os.path.join(JBOY, "gangrel_gear.glb"),
        "sources": [
            os.path.join(JBOY, "pac-out", "ch70602", "EMD ", "00070602",
                         "5610.yobj"),
        ],
        "render": os.path.join(JBOY, "renders", "gangrel_gear_front.png"),
        "body_tex": "color",
        "head_tex": None,  # outfit only, no head
    },
    "gangrel_gear_full": {
        "glb": os.path.join(JBOY, "gangrel_gear_full.glb"),
        "sources": [
            os.path.join(WORK, "extracted", "Gangrel",
                         "gangrel_payload.bin"),
            os.path.join(JBOY, "pac-out", "ch70602", "EMD ", "00070602",
                         "2715.yobj"),
            os.path.join(JBOY, "pac-out", "ch70602", "EMD ", "00070602",
                         "5610.yobj"),
        ],
        "render": os.path.join(JBOY, "renders",
                               "gangrel_gear_full_front.png"),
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


def mesh_texture_stem(js, mesh):
    """Texture stem a mesh's material uses, or None if flat."""
    prim = mesh["primitives"][0]
    mi = prim.get("material")
    if mi is None:
        return None
    mat = js["materials"][mi]
    bc = mat.get("pbrMetallicRoughness", {})
    tex = bc.get("baseColorTexture")
    if tex is None:
        return None
    tex_def = js["textures"][tex["index"]]
    return js["images"][tex_def["source"]].get("name")


def check_uv_orientation_jboy(js, binary, cfg, log):
    """A2: body/head UVs must sample skin in the right 3D regions.

    JBOY body parts are separate meshes (torso, arms, legs...), so
    sample across ALL meshes using the body texture, then the head
    texture for the face region."""
    ok_all, details = True, []
    body_tex = embedded_image_by_stem(js, binary, cfg["body_tex"])
    if body_tex is None:
        log.append(("A2-uv-body", False,
                    f"no embedded {cfg['body_tex']} texture"))
        return
    # Sample each region from its ANATOMICAL mesh(es) only: in the
    # T-pose the hand verts fall in the chest Y band, and hand UVs
    # legitimately sample finger creases + island edges (24% non-skin)
    # — pooling all body meshes into the chest region falsely fails
    # the gate (chest 81% vs the 85% bar, while the torso itself is
    # 100% skin). Torso/chest = sub01, legs = sub07/sub08, head =
    # sub00/sub16. Gear models have no skin: A2 checks the UVs land
    # on non-black texture regions instead (a flipped V would put
    # them on black).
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

    is_gear = cfg["head_tex"] is None
    if is_gear:
        # gear: pool all color-textured meshes, non-black check
        all_pos, all_uv = [], []
        for mesh in js.get("meshes", []):
            if mesh_texture_stem(js, mesh) != cfg["body_tex"]:
                continue
            prim = mesh["primitives"][0]
            if "TEXCOORD_0" not in prim["attributes"]:
                continue
            all_pos += accessor_data(js, binary,
                                     prim["attributes"]["POSITION"])
            all_uv += accessor_data(js, binary,
                                    prim["attributes"]["TEXCOORD_0"])
        # chest = shirt (white): must be non-black. Thigh/shin cover
        # blue pants + black boots, so only the chest discriminates
        # a flip for gear (boots are legitimately black).
        frac_nb = _nonblack_fraction(all_pos, all_uv, body_tex,
                                     REGIONS["chest"])
        ok = frac_nb is not None and frac_nb >= 0.85
        ok_all = ok_all and ok
        details.append(f"chest non-black "
                       f"{frac_nb:.0%}" if frac_nb is not None
                       else "chest: no verts")
        log.append(("A2-uv-orientation", ok_all, "; ".join(details)))
        return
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


def _nonblack_fraction(pos, uv, tex, region):
    w, h = tex.size
    px = tex.load()
    n = hit = 0
    for (x, y, z), (u, v) in zip(pos, uv):
        if not region(x, y, z):
            continue
        n += 1
        sx = min(w - 1, max(0, int((u % 1.0) * w)))
        sy = min(h - 1, max(0, int((v % 1.0) * h)))
        r, g, b = px[sx, sy][:3]
        if r > 15 or g > 15 or b > 15:
            hit += 1
    return (hit / n if n else None)


def check_texture_assignment_jboy(js, binary, name, log):
    """A3: every mesh textured or intentionally flat; no DEFAULT_FLAT
    grey; each embedded texture matches its source DDS."""
    from PIL import Image
    import numpy as np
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
        src = os.path.join(DDS_DIR, stem + ".dds")
        if not os.path.exists(src):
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
            problems.append(f"{stem}: embedded texture differs from "
                            f"source DDS (mean abs diff {diff:.1f} > 8)")
        else:
            details.append(f"{stem} matches source (diff {diff:.1f})")
    log.append(("A3-texture-assignment", not problems,
                "; ".join(details + problems)))


def check_parts_complete_jboy(js, cfg, log, name=None):
    """A4: every sub-object in the source .yobj files is present as a
    mesh in the GLB (matched by subNN_ prefix + count), except meshes
    listed in INTENTIONAL_REMOVED (proven redundant by a hide-test)."""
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
    removed = INTENTIONAL_REMOVED.get(name, {}) if name else {}
    expected -= len(removed)
    have = [m["name"] for m in js.get("meshes", [])]
    # mesh names are subNN_<shader>; the merged GLB has two sub00s
    # (body + hair) — count by prefix, not unique names.
    n_sub = sum(1 for n in have if n.startswith("sub"))
    if n_sub != expected:
        log.append(("A4-parts", False,
                    f"expected {expected} sub-object meshes, "
                    f"found {n_sub}: {have}"))
    else:
        note = (f" ({len(removed)} intentionally removed: "
                f"{sorted(removed)})" if removed else "")
        log.append(("A4-parts", True,
                    f"all {expected} source sub-objects present{note}"))


def check_render_jboy(cfg, log):
    """B1: the existing Cycles render must be sane (no large black
    region in the figure's central band). B2: JOEMASHUPS ships no
    reference screenshots, so no reference match (same as .mcd)."""
    out = cfg["render"]
    if not os.path.exists(out):
        log.append(("B1-render", False,
                    f"no render PNG (run render_fixed.py first): {out}"))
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
    log.append(("B2-reference-match", True,
                "no in-archive reference for this mod (JOEMASHUPS "
                "archives ship no screenshots)"))


def gate_one(name, cfg, do_render, report):
    entry = {"glb": cfg["glb"], "checks": []}
    report[name] = entry
    if not os.path.exists(cfg["glb"]):
        entry["checks"].append(("exists", False, "GLB missing"))
        return False
    js, binary = load_glb(cfg["glb"])
    log = entry["checks"]
    check_structure(js, binary, log)
    check_normals_winding(js, binary, log,
                          torso_names=("sub01_yCS_skin",))
    check_crush(js, binary, log)
    check_uv_orientation_jboy(js, binary, cfg, log)
    check_texture_assignment_jboy(js, binary, name, log)
    check_parts_complete_jboy(js, cfg, log, name)
    if do_render:
        check_render_jboy(cfg, log)
    return all(ok for _, ok, _ in log)


def main():
    import argparse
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
    json.dump(report, open(os.path.join(WORK, "verify-gate-jboy.json"),
                           "w"), indent=1)
    print(f"\nJBOY GATE: {n_pass} PASS, {n_fail} FAIL")
    print("report -> verify-gate-jboy.json")
    sys.exit(0 if n_fail == 0 else 1)


if __name__ == "__main__":
    main()
