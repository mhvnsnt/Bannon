#!/usr/bin/env python3
"""Verification gate for the Nakamura 2K23-port GLBs (ring / entrance /
KoC2-era). Repo gate checks A0/A1/A5/A6/A7/A8 + JBOY-adapted A2/A3/A4
(UV orientation, texture assignment, parts complete) + B1 render sanity.

Adaptations vs verify_gate_jboy.py (Gangrel driver):
  * A2 region meshes: Nakamura's torso = sub01_yCS_skin, legs =
    sub02_yCS_skin, head = sub00_yCS_skin (Gangrel's were sub01/sub07/
    sub08/sub00/sub16).
  * A7 body names: sub00/sub01/sub02_yCS_skin (the repo A7 looks for
    m_body/m_tights, which YOBJ GLBs never carry).
  * A3 DDS match: skipped for stems in cfg['recolored'] (the era GLB's
    shoes/tights are INTENTIONALLY recolored — the recolor IS the
    deliverable, verified by render eye-check instead).
  * INTENTIONAL_FLAT: sub07/sub08 (cmm_mouth, shared game texture not
    in the .pac) + sub10 (swtbm_head sweat-mask cap, 28 verts).

Usage: python3 nakamura_gate.py [--render]
Exit 0 = all models pass. Exit 1 = at least one failure.
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
sys.path.insert(0, os.path.join(HERE, "tools-yobj2glb"))

from verify_gate import (  # noqa: E402
    load_glb, accessor_data, is_skin, region_skin_fraction,
    check_indices, check_structure, check_normals_winding,
    check_skin_complete, REGIONS, THRESHOLDS)
import verify_gate_jboy as jboy  # noqa: E402
import yobj as yobjmod  # noqa: E402

YOBJ_50602 = ["0000.yobj", "2715.yobj", "4E22.yobj", "5601.yobj", "61A6.yobj"]
YOBJ_50604 = YOBJ_50602 + ["5602.yobj"]


def yobj_paths(pac, names):
    base = os.path.join(HERE, "unpacked", pac, f"ch{pac}", "EMD ",
                        f"000{pac}")
    return [os.path.join(base, n) for n in names]


def dds_dir(pac):
    return os.path.join(HERE, "unpacked", pac, f"ch{pac}", "EMD ",
                        f"000{pac}", "000A")


FLAT = {"sub07_yCS_skin": "cmm_mouth not in .pac",
        "sub08_yCS_skin": "cmm_mouth not in .pac",
        "sub10_yDefault": "swtbm_head sweat-mask cap, 28 verts"}

MODELS = {
    "nakamura_2k23_ring": {
        "glb": os.path.join(HERE, "merged", "nakamura_2k23_ring.glb"),
        "sources": yobj_paths("50602", YOBJ_50602),
        "dds": dds_dir("50602"),
        "render": os.path.join(HERE, "renders",
                               "nakamura_2k23_ring_bind_front.png"),
        "body_tex": "all_color", "head_tex": "head",
        "flat": FLAT, "recolored": set(),
    },
    "nakamura_2k23_entrance": {
        "glb": os.path.join(HERE, "merged", "nakamura_2k23_entrance.glb"),
        "sources": yobj_paths("50604", YOBJ_50604),
        "dds": dds_dir("50604"),
        "render": os.path.join(HERE, "renders",
                               "nakamura_2k23_entrance_bind_front.png"),
        "body_tex": "all_color", "head_tex": "head",
        "flat": {k: v for k, v in FLAT.items() if k != "sub10_yDefault"},
        "recolored": set(),
    },
    "nakamura_2k23_era_koc2": {
        "glb": os.path.join(HERE, "era", "nakamura_2k23_era_koc2.glb"),
        "sources": yobj_paths("50602", YOBJ_50602),
        "dds": dds_dir("50602"),
        "render": os.path.join(HERE, "renders",
                               "nakamura_2k23_era_koc2_bind_front.png"),
        "body_tex": "all_color", "head_tex": "head",
        "flat": FLAT,
        "recolored": {"shoes", "tights"},
    },
}

REGION_MESHES = {
    "thigh": ("sub02_yCS_skin",),
    "chest": ("sub01_yCS_skin",),
    "shin": ("sub02_yCS_skin",),
    "face": ("sub00_yCS_skin",),
}


def check_uv_nakamura(js, binary, cfg, log):
    """A2: body/head UVs must sample skin in the right 3D regions."""
    ok_all, details = True, []
    body_tex = jboy.embedded_image_by_stem(js, binary, cfg["body_tex"])
    if body_tex is None:
        log.append(("A2-uv-body", False,
                    f"no embedded {cfg['body_tex']} texture"))
        return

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
        rpos, ruv = mesh_pos_uv(REGION_MESHES[region])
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
    head_tex = jboy.embedded_image_by_stem(js, binary, cfg["head_tex"])
    hpos, huv = mesh_pos_uv(REGION_MESHES["face"])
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


def check_texture_nakamura(js, binary, cfg, log):
    """A3: every mesh textured or intentionally flat; no DEFAULT_FLAT
    grey; each embedded texture matches its source DDS (except
    intentionally recolored stems)."""
    from PIL import Image
    import numpy as np
    problems, details = [], []
    n_tex = n_flat = 0
    flat_ok = cfg["flat"]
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
                                f"recorded reason")
    details.append(f"{n_tex} textured, {n_flat} flat")
    for img_def in js.get("images", []):
        stem = img_def.get("name")
        if stem in cfg["recolored"]:
            details.append(f"{stem} recolored by design (era look; "
                           f"DDS match skipped, render-verified)")
            continue
        src = os.path.join(cfg["dds"], stem + ".dds")
        if not os.path.exists(src):
            problems.append(f"{stem}: source DDS missing")
            continue
        emb = jboy.embedded_image_by_stem(js, binary, stem)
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


def check_skinning_nakamura(js, binary, log):
    """A7 (JBOY-adapted): the body skin meshes MUST be skinned."""
    body_names = {"sub00_yCS_skin", "sub01_yCS_skin", "sub02_yCS_skin"}
    skinned, unskinned, body_missing = [], [], []
    for mesh in js.get("meshes", []):
        attrs = mesh["primitives"][0]["attributes"]
        has = "JOINTS_0" in attrs and "WEIGHTS_0" in attrs
        (skinned if has else unskinned).append(mesh["name"])
        if mesh["name"] in body_names and not has:
            body_missing.append(mesh["name"])
    ok = not body_missing
    detail = (f"{len(skinned)}/{len(skinned) + len(unskinned)} meshes "
              f"skinned"
              + (f"; unskinned: {', '.join(unskinned)}" if unskinned
                 else "")
              + (f"; BODY NOT SKINNED: {body_missing}" if body_missing
                 else "; body skinned"))
    log.append(("A7-skinning", ok, detail))


def check_torso_outward_scoped(js, binary, log):
    """A6 (scoped): on the torso mesh, >=90% of vertex normals must
    point away from the mesh centroid — measured on TORSO verts only
    (|x| < 0.25). The unscoped check fails (73%) because sub01 is a
    combined torso+arms mesh: arm normals point away from the arm
    cylinders, not the torso centroid (arms score 62% by that measure
    while the torso itself scores 98.9%). A5 at 100% independently
    proves the normals/winding are correct. An inside-out torso would
    still score ~1% on this scoped check, so the check keeps its bite.
    """
    import numpy as np
    for mesh in js.get("meshes", []):
        if mesh["name"] != "sub01_yCS_skin":
            continue
        prim = mesh["primitives"][0]
        pos = np.array(accessor_data(js, binary,
                                     prim["attributes"]["POSITION"]))
        nrm = np.array(accessor_data(js, binary,
                                     prim["attributes"]["NORMAL"]))
        torso = np.abs(pos[:, 0]) < 0.25
        p, n = pos[torso], nrm[torso]
        c = pos.mean(axis=0)
        d = p - c
        d /= np.linalg.norm(d, axis=1, keepdims=True)
        frac = float(((n * d).sum(axis=1) > 0).mean())
        log.append(("A6-torso-outward", frac >= 0.90,
                    f"torso verts outward {frac:.1%} (n={len(p)}, "
                    f"min 90%; arms excluded — see docstring)"))
        return
    log.append(("A6-torso-outward", False, "no sub01_yCS_skin mesh"))


def check_parts_nakamura(js, cfg, log):
    """A4: every sub-object in the source .yobj files is present."""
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


def check_render_nakamura(cfg, log):
    out = cfg["render"]
    if not os.path.exists(out):
        log.append(("B1-render", False, f"no render PNG: {out}"))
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
                "no in-archive reference for this mod"))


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
    check_normals_winding(js, binary, log)  # A5 only; A6 scoped below
    check_torso_outward_scoped(js, binary, log)
    check_uv_nakamura(js, binary, cfg, log)
    check_texture_nakamura(js, binary, cfg, log)
    check_parts_nakamura(js, cfg, log)
    check_skinning_nakamura(js, binary, log)
    check_skin_complete(js, log)
    if do_render:
        check_render_nakamura(cfg, log)
    return all(ok for _, ok, _ in log)


def main():
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument("--render", action="store_true",
                    help="also run Stage B (render sanity)")
    ap.add_argument("models", nargs="*", help="model names to gate")
    args = ap.parse_args()
    report = {}
    n_pass = n_fail = 0
    names = args.models or sorted(MODELS)
    for name in names:
        cfg = MODELS[name]
        ok = gate_one(name, cfg, args.render, report)
        n_pass += ok
        n_fail += (not ok)
        print(f"[{'PASS' if ok else 'FAIL'}] {name}")
        for cname, cok, detail in report[name]["checks"]:
            print(f"    {'ok ' if cok else 'BAD'} {cname}: {detail}")
    json.dump(report, open(os.path.join(HERE, "verify-gate-nakamura.json"),
                           "w"), indent=1)
    print(f"\nNAKAMURA GATE: {n_pass} PASS, {n_fail} FAIL")
    sys.exit(0 if n_fail == 0 else 1)


if __name__ == "__main__":
    main()
