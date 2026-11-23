#!/usr/bin/env python3
"""UV probe for Black Tiger I + III paints.

Reads the clean grafted GLB (prior lane) + dimma mask GLB, extracts
POSITION + TEXCOORD_0 per mesh, and reports the UV centres needed:
- tights: waist-front, shin-front (L/R), outer-thigh (L/R)
- body: torso UV bounds, front-chest centre (for the singlet + chevron)
- mask: forehead centre (for the gold star on I)
Also reports the original l/r_a_acce + shoes texture mean colours.
"""
import json
import os
import struct
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dds_load import load_dds_image  # noqa: E402

PRIOR = "/home/hatch/workspace/bannon-era-attires/black-tiger"
CLEAN = os.path.join(PRIOR, "converted", "black_tiger_2k22_clean.glb")
MASKGLB = os.path.join(PRIOR, "converted", "dimma_mask.glb")
EDDIE = os.path.join(PRIOR, "donors", "pwm6343",
                     "118_Eddie_Guerrero_2018_Zeyrox", "_mods", "Characters",
                     "118_Eddie_Guerrero_2018")
ATT_TEX = os.path.join(EDDIE, "118_Alt_Attire_2005", "Textures")
BASE_TEX = os.path.join(EDDIE, "BaseModel", "Textures")


def read_glb(path):
    data = open(path, "rb").read()
    magic, version, _t = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67 and version == 2, path
    jlen, _jt = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    bin_data = b""
    if off < len(data):
        blen, _bt = struct.unpack("<II", data[off:off + 8])
        bin_data = data[off + 8:off + 8 + blen]
    return js, bin_data


def accessor_data(js, bin_data, idx):
    acc = js["accessors"][idx]
    bv = js["bufferViews"][acc["bufferView"]]
    off = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    comp = {5120: ("b", 1), 5121: ("B", 1), 5122: ("h", 2),
            5123: ("H", 2), 5125: ("I", 4), 5126: ("f", 4)}[acc["componentType"]]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[acc["type"]]
    dt = np.dtype(comp[0])
    stride = bv.get("byteStride")
    count = acc["count"]
    if stride and stride != comp[1] * ncomp:
        arr = np.zeros((count, ncomp), dtype=np.float32)
        for i in range(count):
            arr[i] = np.frombuffer(bin_data, dtype=dt,
                                   count=ncomp, offset=off + i * stride)
        return arr
    return np.frombuffer(bin_data, dtype=dt,
                         count=count * ncomp, offset=off).reshape(count, ncomp).astype(np.float32)


def mesh_pos_uv(js, bin_data, mesh_name):
    for mesh in js["meshes"]:
        if mesh["name"] == mesh_name:
            prim = mesh["primitives"][0]
            pos = accessor_data(js, bin_data, prim["attributes"]["POSITION"])
            uv = accessor_data(js, bin_data, prim["attributes"]["TEXCOORD_0"])
            return pos, uv
    raise KeyError(mesh_name)


def centre(pos, uv, sel, label):
    if sel.sum() == 0:
        print(f"  {label}: NO VERTS")
        return None
    u, v = uv[sel].mean(axis=0)
    print(f"  {label}: n={int(sel.sum())} uv=({u:.3f},{v:.3f}) "
          f"u_range=({uv[sel,0].min():.3f},{uv[sel,0].max():.3f}) "
          f"v_range=({uv[sel,1].min():.3f},{uv[sel,1].max():.3f})")
    return (float(u), float(v))


def main():
    js, bin_data = read_glb(CLEAN)
    print("meshes:", [m["name"] for m in js["meshes"]])
    print("nodes with mesh:", sum(1 for n in js["nodes"] if n.get("mesh") is not None))

    print("\n== TIGHTS ==")
    pos, uv = mesh_pos_uv(js, bin_data, "M_Tights")
    print(f"  bounds x[{pos[:,0].min():.2f},{pos[:,0].max():.2f}] "
          f"y[{pos[:,1].min():.2f},{pos[:,1].max():.2f}] "
          f"z[{pos[:,2].min():.2f},{pos[:,2].max():.2f}]")
    # waist front: high y, front z, near centre x
    centre(pos, uv, (pos[:, 1] > 0.98) & (pos[:, 2] > 0.08) & (np.abs(pos[:, 0]) < 0.05), "waist-front")
    centre(pos, uv, (pos[:, 1] > 0.98) & (pos[:, 2] > 0.08), "waist-front-wide")
    # shin front L/R
    for sgn, nm in ((-1, "L"), (1, "R")):
        m = (pos[:, 1] > 0.30) & (pos[:, 1] < 0.50) & (pos[:, 2] > 0.03) & (np.sign(pos[:, 0]) == sgn)
        centre(pos, uv, m, f"shin-front-{nm}")
    # outer thigh L/R
    for sgn, nm in ((-1, "L"), (1, "R")):
        m = (pos[:, 1] > 0.75) & (pos[:, 1] < 0.95) & (np.abs(pos[:, 0]) > 0.13) & (np.sign(pos[:, 0]) == sgn)
        centre(pos, uv, m, f"outer-thigh-{nm}")
    # thigh front (verify known centres)
    for sgn, nm in ((-1, "L"), (1, "R")):
        m = (pos[:, 1] > 0.62) & (pos[:, 1] < 0.85) & (pos[:, 2] > 0.05) & (np.sign(pos[:, 0]) == sgn)
        centre(pos, uv, m, f"thigh-front-{nm}")
    # hip side / waist side for belt band
    centre(pos, uv, (pos[:, 1] > 1.0) & (pos[:, 1] < 1.08), "waist-band-all")

    print("\n== BODY ==")
    pos, uv = mesh_pos_uv(js, bin_data, "M_Body")
    print(f"  bounds x[{pos[:,0].min():.2f},{pos[:,0].max():.2f}] "
          f"y[{pos[:,1].min():.2f},{pos[:,1].max():.2f}] "
          f"z[{pos[:,2].min():.2f},{pos[:,2].max():.2f}]")
    torso = (pos[:, 1] > 0.95) & (pos[:, 1] < 1.50) & (np.abs(pos[:, 0]) < 0.30)
    print(f"  torso verts: {int(torso.sum())} uv u[{uv[torso,0].min():.3f},{uv[torso,0].max():.3f}] "
          f"v[{uv[torso,1].min():.3f},{uv[torso,1].max():.3f}]")
    centre(pos, uv, (pos[:, 1] > 1.25) & (pos[:, 1] < 1.38) & (pos[:, 2] > 0.10) & (np.abs(pos[:, 0]) < 0.06), "chest-front")
    centre(pos, uv, (pos[:, 1] > 1.05) & (pos[:, 1] < 1.20) & (pos[:, 2] > 0.10) & (np.abs(pos[:, 0]) < 0.06), "belly-front")
    centre(pos, uv, (pos[:, 1] > 1.25) & (pos[:, 1] < 1.38) & (pos[:, 2] < -0.08) & (np.abs(pos[:, 0]) < 0.06), "back-upper")
    centre(pos, uv, (pos[:, 1] > 1.42) & (pos[:, 1] < 1.52) & (np.abs(pos[:, 0]) < 0.10), "shoulder-top")
    # arm check: where do arms sit in uv?
    arm = (np.abs(pos[:, 0]) > 0.30) & (pos[:, 1] > 1.0) & (pos[:, 1] < 1.45)
    print(f"  arm verts: {int(arm.sum())} uv u[{uv[arm,0].min():.3f},{uv[arm,0].max():.3f}] "
          f"v[{uv[arm,1].min():.3f},{uv[arm,1].max():.3f}]" if arm.sum() else "  arm verts: 0")

    print("\n== MASK (dimma) ==")
    mjs, mbin = read_glb(MASKGLB)
    print("  mask meshes:", [m["name"] for m in mjs["meshes"]])
    for mn in [m["name"] for m in mjs["meshes"]]:
        pos, uv = mesh_pos_uv(mjs, mbin, mn)
        print(f"  {mn}: bounds x[{pos[:,0].min():.2f},{pos[:,0].max():.2f}] "
              f"y[{pos[:,1].min():.2f},{pos[:,1].max():.2f}] "
              f"z[{pos[:,2].min():.2f},{pos[:,2].max():.2f}]")
        # forehead: high y, front z, near centre x
        ymax = pos[:, 1].max()
        centre(pos, uv, (pos[:, 1] > ymax - 0.10) & (pos[:, 2] > 0.02) & (np.abs(pos[:, 0]) < 0.03), f"{mn} forehead-top")
        centre(pos, uv, (pos[:, 1] > ymax - 0.16) & (pos[:, 1] < ymax - 0.06) & (pos[:, 2] > 0.02) & (np.abs(pos[:, 0]) < 0.03), f"{mn} forehead-mid")

    print("\n== TEXTURE MEANS ==")
    for name, path in [("l_a_acce", os.path.join(ATT_TEX, "l_a_acce_color.dds")),
                       ("r_a_acce", os.path.join(ATT_TEX, "r_a_acce_color.dds")),
                       ("shoes", os.path.join(ATT_TEX, "shoes_color.dds")),
                       ("tights", os.path.join(ATT_TEX, "tights_color.dds")),
                       ("body", os.path.join(BASE_TEX, "body_color.dds"))]:
        im = load_dds_image(path).convert("RGB")
        a = np.array(im).astype(float)
        print(f"  {name}: {im.size} mean=({a[...,0].mean():.0f},{a[...,1].mean():.0f},{a[...,2].mean():.0f})")
    mask_dds = os.path.join(PRIOR, "donors", "dimma_extracted", "ch11802",
                            "EMD ", "00011802", "000A", "mask.dds")
    im = load_dds_image(mask_dds).convert("RGB")
    a = np.array(im).astype(float)
    print(f"  mask: {im.size} mean=({a[...,0].mean():.0f},{a[...,1].mean():.0f},{a[...,2].mean():.0f})")


if __name__ == "__main__":
    main()
