"""Texture the 2K26 ring-kit GLBs with the real CAK-extracted textures.

Adapted from the boltin lane's texture_glbs.py approach (embed JPEG/PNG as
glTF images/textures/materials, strip COLOR_0), with two arena differences:
  1. The CAK .dds files are HEADERLESS raw BC blocks — decoded by bc_decode.py
     (dims/format inferred from file size; _nrm are BC5, proven by render).
  2. Mesh->material comes from the .mcd LOD-footer material index (u16[3],
     proven: value ranges match the MTL! counts on all 13 multi-mat files)
     cross-checked against mesh names + the .mtls material tables
     (parse_mtls.py). The .mcd material order is a per-file permutation of
     the .mtls order — the MAP below records the resolved assignment.

Normal maps: BC5 decoded with B reconstructed; the G channel is FLIPPED
(255-G) because 2K stores DirectX (Y-down) normals and glTF wants OpenGL
(Y-up). Normals are embedded as PNG (lossless — JPEG would corrupt them).
Color maps: JPEG q88, max dim 2048 (nothing exceeds it). Emissive: JPEG.

Missing (recorded, not faked): rin_pos00c88de552_nrm, turnbuckleb46b8d93_nrm,
654e37cd_nrm (GI-proxy mats) — those materials get no normalTexture.
Floor mattress: the source .mtls carries NO textures at all (76-byte file,
single material ar_dm_02, no maps) — flat dark fill, recorded as such.
"""
import io, json, os, struct, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bc_decode import decode_bc1, decode_bc3, decode_bc5
from decode_all import infer
from PIL import Image
import numpy as np

RING = os.path.expanduser("~/workspace/bannon-2k-arena-program/ring")
SRC = os.path.expanduser("~/workspace/bannon-2k26-models/converted/arena")
TEX = os.path.join(RING, "textures")
OUT = os.path.join(RING, "converted-textured", "arena")
os.makedirs(OUT, exist_ok=True)
JPEG_Q = 88
MAX_DIM = 2048

# texture name -> path under TEX (searched by filename; duplicates resolved
# by the per-GLB TEXDIR below)
TEX_INDEX = {}
for root, _, fs in os.walk(TEX):
    for f in fs:
        if f.endswith(".dds"):
            TEX_INDEX.setdefault(f[:-4], os.path.join(root, f))


def find_tex(name, texdir=None):
    """Find a texture by base name, preferring the GLB's own Textures dir."""
    if texdir:
        p = os.path.join(TEX, texdir, name + ".dds")
        if os.path.exists(p):
            return p
    return TEX_INDEX.get(name)


# ------------------------------------------------------------------- decode
def decode_rgba(path):
    inf, _ = infer(path)
    if inf is None:
        raise ValueError(f"cannot infer format for {path}")
    fmt, w, h = inf
    bpb = 8 if fmt == "BC1" else 16
    raw = open(path, "rb").read()
    lvl0 = raw[:(w // 4) * (h // 4) * bpb]
    fn = {"BC1": decode_bc1, "BC3": decode_bc3, "BC5": decode_bc5}[fmt]
    return fn(lvl0, w, h), fmt


def convert_color(path):
    rgba, _ = decode_rgba(path)
    im = Image.fromarray(rgba)
    if max(im.size) > MAX_DIM:
        im.thumbnail((MAX_DIM, MAX_DIM), Image.LANCZOS)
        rgba = np.array(im)
    has_alpha = bool((rgba[..., 3] < 250).any())
    buf = io.BytesIO()
    if has_alpha:
        Image.fromarray(rgba).save(buf, "PNG", optimize=True)
        return buf.getvalue(), "image/png", True
    Image.fromarray(rgba[..., :3]).save(buf, "JPEG", quality=JPEG_Q,
                                         optimize=True)
    return buf.getvalue(), "image/jpeg", False


def convert_normal(path):
    """BC5 -> RGB normal, G flipped for glTF (DirectX Y-down -> OpenGL Y-up)."""
    rgba, fmt = decode_rgba(path)
    assert fmt == "BC5", f"{path} is {fmt}, expected BC5"
    rgb = rgba[..., :3].copy()
    rgb[..., 1] = 255 - rgb[..., 1]
    im = Image.fromarray(rgb)
    if max(im.size) > MAX_DIM:
        im.thumbnail((MAX_DIM, MAX_DIM), Image.LANCZOS)
    buf = io.BytesIO()
    im.save(buf, "PNG", optimize=True)
    return buf.getvalue(), "image/png"


# ------------------------------------------------------------------- GLB io
def read_glb(path):
    data = open(path, "rb").read()
    magic, version, total = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67 and version == 2, path
    jlen, jtype = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    bin_data = b""
    if off < len(data):
        blen, btype = struct.unpack("<II", data[off:off + 8])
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


# ------------------------------------------------- mesh -> material mapping
# material key -> (color, nrm, emissive) texture base names (None = missing)
BARRICADE_T = ["_Barricade_i", "_Barricade_i1", "polySurface43",
               "polySurface45", "polySurface19", "polySurface47"]
BARRICADE_CURVED = ["group10", "polySurface17", "polySurface53",
                    "polySurface27", "polySurface12", "polySurface11",
                    "polySurface21"]
# every other barricade mesh (Straight_* + polySurface52/31/58) -> Straight

JOBS = {
    # glb: (texdir, {mesh_name: (color, nrm, emissive)}, default_mat)
    "ring_mat__bakedfile01.glb": ("Global/Ring_Mat/Textures", {
        "_ring_mat": ("ring_mat_color", "ring_mat_nrm", None),
        "GI_Mat": ("ring_mat_GI_color", "ring_mat_nrm", None),
    }, None),
    "rope__bakedfile01.glb": ("Global/Rope/Textures", {
        "_rope": ("rope_color", "rope02e16366_nrm", None),
        "_rope_low": ("rope_color", "rope02e16366_nrm", None),
    }, None),
    "apron01__bakedfile01.glb": ("Global/Apron/Textures", {
        "M_apron_01": ("apron_01_color", "apron_01_nrm", None),
        "M_apron_GI_Bake": ("apron_01_GI_color", "apron_01_nrm", None),
    }, None),
    "apron01__bakedfile03.glb": ("Global/Apron/Textures", {
        "M_apron_01": ("apron_01_color", "apron_01_nrm", None),
        "M_apron_GI_Bake": ("apron_01_GI_color", "apron_01_nrm", None),
    }, None),
    "corner_post__bakedfile01.glb": ("Global/Corner_Post/Textures", {
        "_ar_post": ("rin_pos00_color", None, None),  # nrm missing in CAK
    }, None),
    "turnbuckle__bakedfile01.glb": ("Global/Turnbuckle/Textures", {
        "_turnbuckle": ("turnbuckle_color", None, None),  # nrm missing
    }, None),
    "turnbuckle_cover__bakedfile01.glb": ("Global/Turnbuckle/Textures", {
        "_tb_cover": ("tb_cover_color", "tb_cover_nrm", None),
    }, None),
    "barricade_modern_led__bakedfile01.glb": (
        "Commonness/Barricade/Modern_LED/Textures", {}, "barricade"),
    "barricade_modern_led_full_a__bakedfile01.glb": (
        "Commonness/Barricade/Modern_LED_Full_A/Textures", {
            "_movie_842_Barricade": ("LED_Bulb_01_color",
                                     "LED_Bulb_0176d02104_nrm",
                                     "LED_Bulb_01_emissive"),
        }, None),
    "barricade_modern_led_full_b__bakedfile01.glb": (
        "Commonness/Barricade/Modern_LED_Full_B/Textures", {
            "_movie_842_Barricade": ("LED_Bulb_01_color",
                                     "LED_Bulb_019af3b19e_nrm",
                                     "LED_Bulb_01_emissive"),
        }, None),
    "arena_chair__bakedfile01.glb": ("Global/Arena_Chair/Textures", {}, (
        "PChair01_color", "PChair016fdfee98_nrm", None)),
    "stadium_chair__bakedfile01.glb": ("Global/Stadium_Chair/Textures", {}, (
        "sta_chair_color", "sta_chaircb244e8e_nrm", None)),
    "floor__bakedfile01.glb": ("Commonness/Floor/00128_Raw_2024/Textures", {
        "GI_Proxy": (None, None, "LED_Bake_Proxy_emissive"),  # GI mat, no color
        "Stage": ("ent_st01_color", "ent_st01_nrm", None),
        "Ramp_metal1": ("Diamond_Plate_color", "Diamond_Plate119ba698_nrm",
                        None),
    }, ("ent_st01_color", "Wall_Painted_Blfc38feb8_nrm", None)),  # ground/carpet
    "floor_mattress__bakedfile01.glb": (None, {}, "flat_mattress"),
    "titantron__bakedfile01.glb": (
        "Commonness/Titantron/00128_RAW_2024/Textures", {
            "Titantron_Mesh": ("Metal_Painted_Black_color",
                               "Metal_Painted_B5e50eff1_nrm", None),
            "_movie_823_Titan": ("Stage_Tron_01_color",
                                 "Stage_Tron_4x4b2abeb5b_nrm",
                                 "LED_Bulb_01_emissive"),
            "GI_Proxy": (None, None, "LED_Bake_Proxy_emissive"),
            "_caa_scroll": ("caa_ptn_1_color", None, None),
        }, None),
    "led_apron__bakedfile01.glb": ("Commonness/LED_Apron/CAA/Textures", {
        "_LED_Apron": ("LED_display_color", "flat5020025d_nrm", None),
        "_movie_810": ("LED_Bulb_01_color", "LED_Bulb_0110e78928_nrm",
                       "LED_Bulb_01_emissive"),
        "_movie_811": ("LED_Bulb_01_color", "LED_Bulb_0110e78928_nrm",
                       "LED_Bulb_01_emissive"),
        "_caa_scroll": ("caa_ptn_1_color", None, None),
    }, None),
    "led_corner_post__bakedfile01.glb": (
        "Commonness/LED_Corner_Post/CAA/Textures", {
            "_movie_817": ("LED_Bulb_01_color", "LED_Bulb_01_nrm",
                           "LED_Bulb_01_emissive"),
            "_movie_818": ("LED_Bulb_01_color", "LED_Bulb_01_nrm",
                           "LED_Bulb_01_emissive"),
            "LED_Corner_Post": ("LED_post_color", "LED_post_nrm", None),
            "_caa_scroll": ("caa_ptn_1_color", None, None),
        }, None),
}

FLAT_MATTRESS = (0.09, 0.09, 0.10)  # no texture in source; dark padding


def barricade_mat(mesh_name):
    if mesh_name in BARRICADE_T:
        return ("T_BarricadeA1_color", "T_BarricadeA1e869d40f_nrm", None)
    if mesh_name in BARRICADE_CURVED:
        return ("Curved_Barricade_B_color", "Curved_Barricadc71adb20_nrm",
                None)
    return ("Straight_Barricade_B_color", "Straight_Barric82cb642a_nrm",
            None)


def texture_glb(glb_name, log):
    texdir, meshmap, default = JOBS[glb_name]
    src = os.path.join(SRC, glb_name)
    dst = os.path.join(OUT, glb_name)
    js, bin_data = read_glb(src)
    new_bin = bytearray(bin_data)
    buffer_views = js.setdefault("bufferViews", [])
    images = js.setdefault("images", [])
    textures = js.setdefault("textures", [])
    samplers = js.setdefault("samplers", [])
    if not samplers:
        samplers.append({"magFilter": 9729, "minFilter": 9987,
                         "wrapS": 10497, "wrapT": 10497})
    img_cache = {}  # (path, kind) -> texture index

    def texture_index(name, kind):
        """kind: 'color' | 'nrm' | 'emissive'."""
        path = find_tex(name, texdir)
        if path is None:
            log.setdefault("missing", []).append(name)
            return None
        key = (path, kind)
        if key in img_cache:
            return img_cache[key]
        if kind == "nrm":
            data, mime = convert_normal(path)
        else:
            data, mime, _ = convert_color(path)
        pad = (-len(new_bin)) % 4
        new_bin.extend(b"\x00" * pad)
        offset = len(new_bin)
        new_bin.extend(data)
        bv = len(buffer_views)
        buffer_views.append({"buffer": 0, "byteOffset": offset,
                             "byteLength": len(data)})
        img = len(images)
        images.append({"bufferView": bv, "mimeType": mime,
                       "name": name})
        tex = len(textures)
        textures.append({"sampler": 0, "source": img})
        img_cache[key] = tex
        log.setdefault("embedded", []).append((name, kind, len(data)))
        return tex

    mat_cache = {}
    materials = []

    def material_for(spec, mesh_name):
        if spec == "flat_mattress":
            key = ("flat", FLAT_MATTRESS)
            if key in mat_cache:
                return mat_cache[key]
            materials.append({"name": "2k26_mattress_flat",
                              "pbrMetallicRoughness": {
                                  "baseColorFactor": [FLAT_MATTRESS[0],
                                                      FLAT_MATTRESS[1],
                                                      FLAT_MATTRESS[2], 1],
                                  "metallicFactor": 0.0,
                                  "roughnessFactor": 0.95}})
            mat_cache[key] = len(materials) - 1
            return mat_cache[key]
        color, nrm, emis = spec
        key = spec
        if key in mat_cache:
            return mat_cache[key]
        pbr = {"baseColorFactor": [1, 1, 1, 1],
               "metallicFactor": 0.0, "roughnessFactor": 0.8}
        mat = {"name": "2k26_" + (color or emis or "flat"),
               "pbrMetallicRoughness": pbr}
        if color:
            ti = texture_index(color, "color")
            if ti is not None:
                pbr["baseColorTexture"] = {"index": ti}
        if nrm:
            ti = texture_index(nrm, "nrm")
            if ti is not None:
                mat["normalTexture"] = {"index": ti}
        if emis:
            ti = texture_index(emis, "emissive")
            if ti is not None:
                mat["emissiveTexture"] = {"index": ti}
                mat["emissiveFactor"] = [1, 1, 1]
        materials.append(mat)
        mat_cache[key] = len(materials) - 1
        return mat_cache[key]

    stripped = 0
    for mesh in js.get("meshes", []):
        name = mesh["name"]
        if default == "barricade":
            spec = barricade_mat(name)
        elif default == "flat_mattress":
            spec = "flat_mattress"
        elif name in meshmap:
            spec = meshmap[name]
        elif isinstance(default, tuple):
            spec = default
        else:
            log.setdefault("unmapped", []).append(name)
            spec = "flat_mattress"
        mi = material_for(spec, name)
        for prim in mesh["primitives"]:
            prim["material"] = mi
            if "COLOR_0" in prim["attributes"]:
                del prim["attributes"]["COLOR_0"]
                stripped += 1
    log["color0_stripped"] = stripped
    log["materials"] = len(materials)
    js["materials"] = materials
    js["buffers"][0]["byteLength"] = len(new_bin)
    write_glb(dst, js, bytes(new_bin))
    log["out_bytes"] = os.path.getsize(dst)
    log["in_bytes"] = os.path.getsize(src)
    return dst


def main():
    report = {"glbs": {}}
    for glb_name in sorted(JOBS):
        log = {}
        try:
            texture_glb(glb_name, log)
            print(f"OK {glb_name}: {log['materials']} mats, "
                  f"{len(log.get('embedded', []))} tex, "
                  f"missing={log.get('missing', [])} "
                  f"{log['in_bytes']//1024}K -> {log['out_bytes']//1024}K")
        except Exception as e:
            import traceback
            traceback.print_exc()
            print(f"FAIL {glb_name}: {e}")
            log["error"] = str(e)
        report["glbs"][glb_name] = log
    json.dump(report, open(os.path.join(RING, "texture-report.json"), "w"),
              indent=1)
    print("report ->", os.path.join(RING, "texture-report.json"))


if __name__ == "__main__":
    main()
