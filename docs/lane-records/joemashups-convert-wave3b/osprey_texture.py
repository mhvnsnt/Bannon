#!/usr/bin/env python3
"""Texture the Will Ospreay (2K19 FKR) JBOY GLBs, both colorways.

Same approach as tools/yobj2glb/jboy_texture.py (the Gangrel driver):
DDS -> JPEG q88 when opaque, PNG when the alpha channel is real; max
dimension 2048; base color only (normals/_mr are a follow-up).

Differences from the Gangrel driver (all from Ospreay's own files):
  * The texture map is decoded from OSPREAY's material param records
    (osprey_decode_params.py), not Gangrel's. The main map matches
    Gangrel's shape except meshes 14-15 are BOTH flat (cmm_mouth —
    a shared game texture, not in the .pac); Gangrel had only 15 flat.
  * Textures live in TWO texlibs per .pac: 000A (gear/eye/hair colors)
    and 000C (all_color, head, head_f). The driver searches both.
  * The hair DDS is named "Hair.dds" (capital H) while the texture
    table says "hair" — lookup is case-insensitive.
  * Two colorways: red&black (ch72502, the default) and white&purple
    (ch72512). The meshes are byte-identical between colorways; only
    the textures differ (head, Hair, tights, shoes, kneepads, elbowpad).
    all_color and eye are identical in both.
  * The entrance jackets (2718) differ per colorway (different meshes,
    same jacket.dds). Each jacket is textured from its own entrance
    .pac's texlibs.

Maps (mesh index -> DDS stem; None = FLAT mouth color):
  main:   0 head, 1-9 all_color, 10-11 eye, 12 eye_ov, 13 all_color,
          14-15 FLAT, 16 head
  hair:   0 hair
  gear1:  0 tights, 1 l_kneepad, 2 r_kneepad, 3 shoes
  gear2:  0 r_elbowpad
  jacket: 0 jacket, 1 head

Usage: python3 osprey_texture.py   (paths relative to the workdir)
Outputs into osprey-textured/.
"""
import io
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                "tools", "yobj2glb"))
from jboy_texture import read_glb, write_glb, FLAT_MOUTH  # noqa: E402
from PIL import Image  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
PAC = os.path.join(HERE, "osprey-pac-out")
RAW = os.path.join(HERE, "osprey-raw")
OUT = os.path.join(HERE, "osprey-textured")
MAX_DIM = 2048
JPEG_Q = 88

MAPS = {
    "main": {0: "head", 1: "all_color", 2: "all_color", 3: "all_color",
             4: "all_color", 5: "all_color", 6: "all_color", 7: "all_color",
             8: "all_color", 9: "all_color", 10: "eye", 11: "eye",
             12: "eye_ov", 13: "all_color", 14: None, 15: None, 16: "head"},
    "hair": {0: "hair"},
    "gear1": {0: "tights", 1: "l_kneepad", 2: "r_kneepad", 3: "shoes"},
    "gear2": {0: "r_elbowpad"},
    "jacket": {0: "jacket", 1: "head"},
}

# (raw glb, map key, out name, pac dir for textures)
JOBS = [
    ("main_raw.glb", "main", "main_rb.glb", "ch72502_red&black/EMD /00072502"),
    ("main_raw.glb", "main", "main_wp.glb", "ch72512_white&purple/EMD /00072512"),
    ("hair_raw.glb", "hair", "hair_rb.glb", "ch72502_red&black/EMD /00072502"),
    ("hair_raw.glb", "hair", "hair_wp.glb", "ch72512_white&purple/EMD /00072512"),
    ("gear1_raw.glb", "gear1", "gear1_rb.glb", "ch72502_red&black/EMD /00072502"),
    ("gear1_raw.glb", "gear1", "gear1_wp.glb", "ch72512_white&purple/EMD /00072512"),
    ("gear2_raw.glb", "gear2", "gear2_rb.glb", "ch72502_red&black/EMD /00072502"),
    ("gear2_raw.glb", "gear2", "gear2_wp.glb", "ch72512_white&purple/EMD /00072512"),
    ("jacket_rb_raw.glb", "jacket", "jacket_rb.glb",
     "ch72504red&black entrance/EMD /00072504"),
    ("jacket_wp_raw.glb", "jacket", "jacket_wp.glb",
     "ch72514 white purple entrance/EMD /00072514"),
]


def find_dds(stem, pac_dir):
    """Find <stem>.dds under a pac's 000A/ then 000C/, case-insensitive."""
    want = (stem + ".dds").lower()
    for sub in ("000A", "000C"):
        d = os.path.join(PAC, pac_dir, sub)
        if not os.path.isdir(d):
            continue
        for f in os.listdir(d):
            if f.lower() == want:
                return os.path.join(d, f)
    raise FileNotFoundError(f"{stem}.dds not in {pac_dir}/000A or 000C")


def convert_texture(stem, pac_dir):
    """DDS -> (bytes, mime, has_alpha). JPEG q88 if opaque, PNG if real alpha."""
    src = find_dds(stem, pac_dir)
    im = Image.open(src)
    if max(im.size) > MAX_DIM:
        im.thumbnail((MAX_DIM, MAX_DIM), Image.LANCZOS)
    alpha = False
    if im.mode in ("RGBA", "LA") or (im.mode == "P" and "transparency" in im.info):
        a = im.convert("RGBA").getchannel("A")
        lo, hi = a.getextrema()
        alpha = lo < 250  # real transparency only
    if alpha:
        out = io.BytesIO()
        im.convert("RGBA").save(out, "PNG", optimize=True)
        return out.getvalue(), "image/png", True
    out = io.BytesIO()
    im.convert("RGB").save(out, "JPEG", quality=JPEG_Q, optimize=True)
    return out.getvalue(), "image/jpeg", False


def texture_one(in_glb, mapping, out_glb, pac_dir):
    gltf, buf = read_glb(os.path.join(RAW, in_glb))
    images = {}
    for stem in sorted(set(v for v in mapping.values() if v)):
        data, mime, alpha = convert_texture(stem, pac_dir)
        off = len(buf)
        buf += data
        buf += b"\0" * (-len(buf) % 4)
        gltf.setdefault("bufferViews", []).append(
            {"buffer": 0, "byteOffset": off, "byteLength": len(data)})
        bvi = len(gltf["bufferViews"]) - 1
        gltf.setdefault("images", []).append(
            {"bufferView": bvi, "mimeType": mime, "name": stem})
        ii = len(gltf["images"]) - 1
        gltf.setdefault("textures", []).append({"source": ii, "sampler": 0})
        ti = len(gltf["textures"]) - 1
        images[stem] = (ti, alpha)
        print(f"  {stem}: {len(data)/1024:.0f} KB {mime}"
              f"{' ALPHA' if alpha else ''} -> texture {ti}")
    gltf.setdefault("samplers", []).append(
        {"magFilter": 9729, "minFilter": 9987,
         "wrapS": 10497, "wrapT": 10497})
    for mi, mesh in enumerate(gltf["meshes"]):
        prim = mesh["primitives"][0]
        mat = gltf["materials"][prim["material"]]
        stem = mapping.get(mi)
        pbr = mat.setdefault("pbrMetallicRoughness", {})
        if stem is None:
            pbr["baseColorFactor"] = list(FLAT_MOUTH)
            pbr.pop("baseColorTexture", None)
            print(f"  mesh {mi} {mesh.get('name')}: FLAT mouth "
                  f"(cmm_mouth not in .pac)")
        else:
            ti, alpha = images[stem]
            pbr["baseColorTexture"] = {"index": ti}
            pbr["baseColorFactor"] = [1.0, 1.0, 1.0, 1.0]
            if alpha:
                mat["alphaMode"] = "MASK"
                mat["alphaCutoff"] = 0.5
            print(f"  mesh {mi} {mesh.get('name')}: {stem}"
                  f"{' (alpha MASK)' if alpha else ''}")
        pbr["metallicFactor"] = 0.0
        pbr["roughnessFactor"] = 0.8
    gltf["buffers"][0]["byteLength"] = len(buf)
    out_path = os.path.join(OUT, out_glb)
    write_glb(out_path, gltf, buf)
    print(f"  -> {out_path} ({os.path.getsize(out_path):,} B)")


def main():
    os.makedirs(OUT, exist_ok=True)
    for in_glb, map_key, out_glb, pac_dir in JOBS:
        print(f"=== {in_glb} -> {out_glb} ({pac_dir}) ===")
        texture_one(in_glb, MAPS[map_key], out_glb, pac_dir)


if __name__ == "__main__":
    main()
