#!/usr/bin/env python3
"""Build the Black Tiger GLB from the grafted raw GLB.

Steps:
  1. Remove the orphaned M_Hair mesh + detached node (hair was replaced by
     the DIMMA mask; swap_part.py detaches but leaves the mesh behind).
  2. Paint the red scorpion tights: clean red base + a black scorpion with
     a gold outline on each front thigh (UV-probed centres:
     L (u .604, v .279), R (u .393, v .288); image y = v*H, no flip —
     verified against the Eddie render where flames sit on the thighs).
  3. Recolour shoes + wrist tape to black (Black Tiger look).
  4. Texture pass: mask meshes take the DIMMA mask.dds; everything else
     takes the Eddie 2K26 textures (via texture_eddie.texture_glb).
  5. Strip joint-0 `vector` skin weight (strip_vector_weights.py).

Usage: python3 make_black_tiger22.py
Writes converted/black_tiger.glb + renders/tights_scorpion.png (proof).
"""
import json
import os
import struct
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageOps

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dds_load import load_dds_image  # noqa: E402
import texture_eddie22 as texture_eddie  # noqa: E402

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
EDDIE = os.path.join(
    os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
    "donors", "pwm6343",
    "118_Eddie_Guerrero_2018_Zeyrox", "_mods", "Characters",
    "118_Eddie_Guerrero_2018")
MASK_DDS = os.path.join(
    WORK, "donors", "dimma_extracted", "ch11802", "EMD ",
    "00011802", "000A", "mask.dds")
RAW = os.path.join(WORK, "converted", "black_tiger_2k22_raw.glb")
CLEAN = os.path.join(WORK, "converted", "black_tiger_2k22_clean.glb")
TEXTURED = os.path.join(WORK, "converted", "black_tiger_2k22_textured.glb")
FINAL = os.path.join(WORK, "converted", "black_tiger_2k22.glb")

GOLD = (212, 175, 55)
BLACK = (13, 13, 13)


# ---------------------------------------------------------------- GLB io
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


def write_glb(path, js, bin_data):
    j = json.dumps(js, separators=(",", ":")).encode()
    j += b" " * (-len(j) % 4)
    b = bin_data + b"\x00" * (-len(bin_data) % 4)
    total = 12 + 8 + len(j) + 8 + len(b)
    with open(path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(j), 0x4E4F534A))
        f.write(j)
        f.write(struct.pack("<II", len(b), 0x004E4942))
        f.write(b)


def remove_orphan_hair(js, bin_data):
    """Remove the detached M_Hair mesh + node, remapping indices."""
    # find nodes reachable from the scenes
    reachable = set()
    stack = []
    for sc in js.get("scenes", []):
        stack.extend(sc.get("nodes", []))
    while stack:
        ni = stack.pop()
        if ni in reachable:
            continue
        reachable.add(ni)
        stack.extend(js["nodes"][ni].get("children", []))
    hair_nodes = [ni for ni, n in enumerate(js["nodes"])
                  if n.get("mesh") is not None
                  and js["meshes"][n["mesh"]]["name"] == "M_Hair"]
    assert len(hair_nodes) == 1, f"expected 1 M_Hair node, got {hair_nodes}"
    hn = hair_nodes[0]
    assert hn not in reachable, "M_Hair node is still reachable — not orphaned"
    hair_mesh = js["nodes"][hn]["mesh"]
    # no skin joint may reference the removed node
    for sk in js.get("skins", []):
        assert hn not in sk["joints"], "M_Hair node is a skin joint?!"
        assert max(sk["joints"]) < hn, "skin joints above removed node — remap needed"
    # remap node indices > hn down by one
    def remap_node(i):
        return i - 1 if i > hn else i
    for n in js["nodes"]:
        if "children" in n:
            n["children"] = [remap_node(c) for c in n["children"]]
    for sc in js.get("scenes", []):
        sc["nodes"] = [remap_node(i) for i in sc.get("nodes", [])]
    del js["nodes"][hn]
    # remap mesh indices > hair_mesh down by one
    for n in js["nodes"]:
        if n.get("mesh") is not None and n["mesh"] > hair_mesh:
            n["mesh"] -= 1
    del js["meshes"][hair_mesh]
    print(f"  removed orphan M_Hair (mesh {hair_mesh}, node {hn}); "
          f"{len(js['meshes'])} meshes, {len(js['nodes'])} nodes left")
    return js, bin_data


# ---------------------------------------------------------------- scorpion
def draw_scorpion(draw, cx, cy, w, h, outline, fill):
    """Stylised scorpion, tail up, claws down. (cx,cy) = centre.
    Drawn twice: gold at 1.12x, then black on top — the gold peeks out
    as an outline."""
    for (ww, col) in ((w * 1.12, outline), (w, fill)):
        _scorpion_once(draw, cx, cy, ww, col)


def _scorpion_once(draw, cx, cy, w, col):
    S = w / 460.0  # local units: canvas 460 wide x 560 tall
    ox, oy = cx - 230 * S, cy - 280 * S

    def pt(x, y):
        return (ox + x * S, oy + y * S)

    def ell(x0, y0, x1, y1):
        draw.ellipse([pt(x0, y0), pt(x1, y1)], fill=col)

    def poly(points):
        draw.polygon([pt(x, y) for x, y in points], fill=col)

    def line(points, width):
        draw.line([pt(x, y) for x, y in points], fill=col,
                  width=max(1, int(width * S)), joint="curve")

    # tail: arcing segments from body top, curving right then up
    tail = [(230, 250), (255, 195), (295, 150), (335, 120),
            (360, 90), (370, 55)]
    radii = [34, 30, 26, 22, 18, 14]
    for (x, y), r in zip(tail, radii):
        ell(x - r, y - r, x + r, y + r)
    # stinger
    poly([(370, 55), (352, 18), (392, 30)])
    # abdomen (segmented): stacked ellipses
    for y, r in [(285, 46), (325, 50), (365, 46)]:
        ell(230 - r, y - 26, 230 + r, y + 26)
    # cephalothorax
    ell(178, 385, 282, 455)
    # claws: arms + pincers, left and right
    for sgn in (-1, 1):
        ax = 230 + sgn * 52
        line([(ax, 420), (230 + sgn * 105, 465),
              (230 + sgn * 130, 515)], 16)
        # palm
        ell(230 + sgn * 130 - 26, 500, 230 + sgn * 130 + 26, 548)
        # pincer fingers
        poly([(230 + sgn * 130 - 14, 545), (230 + sgn * 130 - 30, 585),
              (230 + sgn * 130 - 2, 560)])
        poly([(230 + sgn * 130 + 14, 545), (230 + sgn * 130 + 30, 585),
              (230 + sgn * 130 + 2, 560)])
    # legs: 4 per side, bent
    for sgn in (-1, 1):
        for i, y in enumerate((300, 335, 370, 405)):
            x0 = 230 + sgn * 42
            line([(x0, y), (230 + sgn * (95 + i * 6), y + 12),
                  (230 + sgn * (120 + i * 8), y + 42)], 10)


def paint_tights():
    im = load_dds_image(os.path.join(
        EDDIE, "118_Alt_Attire_2005", "Textures", "tights_color.dds")).convert("RGBA")
    W, H = im.size
    arr = np.array(im.convert("RGB")).astype(int)
    # base red = mode of the red pixels
    # Fixed Black Tiger red — the 2K22 SS05 tights are NOT red, so the
    # base colour is painted, not sampled (verified: WM20 red (222,29,49)
    # reads as the Black Tiger II red in the render).
    base_red = (222, 29, 49)
    print(f"  tights base red (fixed): {base_red}")
    out = Image.new("RGBA", (W, H), base_red + (255,))
    d = ImageDraw.Draw(out)
    # scorpions on the front thighs (UV-probed centres, image y = v*H)
    for (u, v) in [(0.604, 0.279), (0.393, 0.288)]:
        cx, cy = int(u * W), int(v * H)
        draw_scorpion(d, cx, cy, 430, 540, GOLD, BLACK)
        print(f"  scorpion at ({cx}, {cy})")
    out.convert("RGB").save(os.path.join(WORK, "renders", "tights_scorpion.png"))
    return out.convert("RGB")


def darken(path, factor):
    im = load_dds_image(path).convert("RGB")
    a = np.array(im).astype(float) * factor
    return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))


def main():
    print("1. orphan cleanup")
    js, bin_data = read_glb(RAW)
    js, bin_data = remove_orphan_hair(js, bin_data)
    write_glb(CLEAN, js, bin_data)
    print(f"  wrote {CLEAN} ({os.path.getsize(CLEAN)} bytes)")

    print("2. paint scorpion tights + black shoes/tape")
    tights_img = paint_tights()
    shoes_img = darken(os.path.join(EDDIE, "118_Alt_Attire_2005", "Textures",
                                   "shoes_color.dds"), 0.16)
    lacc_img = darken(os.path.join(EDDIE, "118_Alt_Attire_2005", "Textures",
                                   "l_a_acce_color.dds"), 0.12)
    racc_img = darken(os.path.join(EDDIE, "118_Alt_Attire_2005", "Textures",
                                   "r_a_acce_color.dds"), 0.12)

    print("3. texture pass")
    overrides = {
        "tights": (tights_img, None),
        "shoes": (shoes_img, None),
        "l_a_acce": (lacc_img, None),
        "r_a_acce": (racc_img, None),
        "sub00_ycs_trans": (MASK_DDS, None),
        "sub01_ycs_trans": (MASK_DDS, None),
    }
    log = texture_eddie.texture_glb(CLEAN, TEXTURED, tex_overrides=overrides)
    print(json.dumps(log, indent=1))

    print("4. strip vector weights")
    import subprocess
    r = subprocess.run(
        [sys.executable,
         "/home/hatch/workspace/bannon-idle-rig-fix/tools/strip_vector_weights.py",
         TEXTURED, FINAL], capture_output=True, text=True)
    print(r.stdout[-3000:])
    if r.returncode != 0:
        print(r.stderr[-2000:])
        raise SystemExit("strip_vector_weights failed")
    print(f"FINAL: {FINAL} ({os.path.getsize(FINAL)} bytes)")


if __name__ == "__main__":
    main()
