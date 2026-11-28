"""Wire the extracted 2K26 mod textures INTO the converted GLBs.

Why: tools/mcd2glb emits ONE white material (2k26_default) for every mesh and
drops all textures, so the GLBs render as grey clay. The textures ARE in the
mod archives (Textures/*.DDS, one *_color per part). This script embeds them
as glTF images/textures/materials, one material per part, mapped by name.

Also strips COLOR_0 from every primitive: the .mcd COLOR attribute is a
GREYSCALE region mask / AO (R=G=B=A, mean ~0.67 on the body, ~0.01 on hair),
not a colour. Left in, glTF multiplies it into the base colour and darkens
or blackens the model.

Texture conversion: DDS -> JPEG q88 (opaque) or PNG (real alpha, e.g.
eyelash), max dimension 2048. Normal maps (_nrm) are NOT wired yet (follow-up
pass: they are DXT5nm and need a channel swizzle + B reconstruction).

Usage: python3 texture_glbs.py  (paths hardcoded to this workdir)
Writes textured GLBs to converted-textured/ + a report to texture-report.json
"""
import json, os, re, struct, sys

from PIL import Image

WORK = os.path.expanduser("~/workspace/bannon-hunt-72/batch-c/convert-mcd")
EXTRACTED = os.path.expanduser("~/workspace/bannon-hunt-72/batch-c/extracted")
CONVERTED = os.path.join(WORK, "converted")
OUTDIR = os.path.join(WORK, "converted-textured")
MAX_DIM = 2048
JPEG_Q = 88

# Hair has no colour texture (only flow/rai maps); the colour lives in the
# binary .jmtl material tint. Per-wrestler hair colours from their real look.
HAIR_COLOR = {
    "pac": (0.07, 0.05, 0.04), "test": (0.12, 0.09, 0.07),
    "randy_orton": (0.35, 0.27, 0.16), "edge": (0.50, 0.38, 0.22),
    "big_e": (0.05, 0.04, 0.035), "el_grande_americano": (0.05, 0.04, 0.035),
    "kelly_kelly": (0.82, 0.66, 0.38), "bron_breakker": (0.14, 0.10, 0.07),
    "torrie_wilson": (0.68, 0.52, 0.30), "nic_nemeth": (0.09, 0.07, 0.05),
    "roman_reigns": (0.05, 0.04, 0.035), "cm_punk": (0.12, 0.09, 0.07),
    "kendal_grey": (0.28, 0.19, 0.11), "austin_theory": (0.15, 0.11, 0.08),
    "logan_paul": (0.55, 0.42, 0.24), "john_cena": (0.38, 0.29, 0.17),
    "rusev": (0.25, 0.17, 0.10), "ishowspeed": (0.04, 0.03, 0.03),
    "finn_balor": (0.13, 0.10, 0.07),
    # Wave 2 (2026-11-21): Scott Hall (dark brown, nWo-era Razor look),
    # Boogeyman (bald — fallback only, no hair mesh expected),
    # Ricochet (black, PWG era).
    "scott_hall": (0.09, 0.07, 0.05), "boogeyman": (0.05, 0.04, 0.035),
    "ricochet": (0.05, 0.04, 0.035),
    # Wave 3c (2026-11-21, 2k-skinning lane): the wave-3c GLBs shipped
    # with these colours but the table never had the entries — any
    # re-texture fell back to near-black (0.08,0.06,0.05) and Flair came
    # out dark-haired. Values match the shipped wave-3c GLBs + the real
    # looks (Flair blond, AJ/Miz dark brown, Anderson dark brown).
    "ric_flair": (0.82, 0.66, 0.38), "aj_styles": (0.12, 0.09, 0.07),
    "the_miz": (0.12, 0.09, 0.07), "karl_anderson": (0.09, 0.07, 0.05),
    # Batch A (2026-11-21, convert-mcd lane): Vince McMahon '98
    # salt-and-pepper; Captain Unity / D'Lo Brown bald + black goatee;
    # X-Kid / Syxx dark brown-black.
    "vince_m": (0.30, 0.27, 0.24), "captain_unity": (0.04, 0.03, 0.03),
    "x_kid": (0.09, 0.07, 0.05),
    # Batch C (2026-11-21, hunt-72 lane): Marquis/Kushida black; Solaris/
    # Komander masked (fallback only); Brisk CJ/Lio Rush black; Cierra/
    # Statlander '21 dark brown-black; Nexus Prime/Nanao robot (mid-brown
    # guess — verify in render); Blue P6/Keith Lee bald (fallback only);
    # Cassian/Danielson dark brown.
    "marquis": (0.05, 0.04, 0.035), "solaris_justice": (0.05, 0.04, 0.035),
    "brisk_cj": (0.05, 0.04, 0.035), "cierra": (0.09, 0.07, 0.05),
    "nexus_prime": (0.15, 0.11, 0.08), "blue_p6": (0.04, 0.03, 0.03),
    "cassian_thorne": (0.12, 0.09, 0.07),
}
# Per-(slug, attire) hair overrides — same wrestler, different era, different
# hair. Retro Orton (SES_HEAD 2K15 port, 2004-06) has short DARK brown hair;
# the slug-level randy_orton colour is Rated RKO's lighter brown.
HAIR_COLOR_ATTIRE = {
    # Batch A: 1980s announcer Vince still dark brown (pre-grey).
    ("vince_m", "1980s_announcer"): (0.12, 0.09, 0.07),
    ("randy_orton", "retro"): (0.09, 0.07, 0.05),
    ("randy_orton", "retro_tee"): (0.09, 0.07, 0.05),
    ("randy_orton", "retro_polo"): (0.09, 0.07, 0.05),
}
# Parts that carry the wrestler's hair colour (verified by mesh bounds):
# joe = head-height hair piece (Orton Rated RKO, Test); object0 = Test's
# front-of-head hair/beard; h_acce = Test's back-of-head hair piece;
# mesh = Kelly Kelly's long hair tail down her back. Plus any part starting
# with "hair" (hair2, hair_alpha, hair_cs, hair_cs_nohat).
# combinations = the FACIAL-HAIR mesh (beard/mustache shell on the lower
# face, Y 1.65-1.84, verified by bounds on all 14 GLBs that have it).
# It used to get FLAT_COLOR grey (0.16,0.16,0.17), which renders as a LIGHT
# GREY beard — Mars's "wrong beard color" defect (Austin Theory's full grey
# beard, 2026-11-20). Facial hair matches the head hair colour, so it takes
# the wrestler's HAIR_COLOR like every other hair part.
HAIR_PARTS = {"joe", "object0", "h_acce", "mesh", "combinations"}
# Part name -> texture base name (before "_color"), where 2K's spelling
# differs between the mesh and the texture file.
TEXTURE_ALIASES = {"nail": "nails", "undwear": "underwear",
    # Wave 3c (2026-11-21): AJ Styles' jacket is split into three meshes
    # (M_Jacket / M_Jacket_noHood / M_HoodUp) that all use the ONE "jacket"
    # material in the .mtls — jacket_color.DDS covers all three.
    "jacket_nohood": "jacket", "hoodup": "jacket",
    # Karl Anderson 2K23 .mdl: the eyeball mesh is "eye_r" (not M_EYE);
    # its texture is eye_color.DDS. eye_overlay is the cornea shell over
    # the front of the eyeball (same UVs) — it takes the same texture, or
    # its opaque grey hides the iris entirely.
    "eye_r": "eye", "eye_overlay": "eye"}
# Batch C (2026-11-21): Lio Rush WK17 2K22 (dwebb199) ships generic
# ObjectN part names — the name mapping cannot resolve them, so they are
# mapped per-slug from mesh BOUNDS + UV-probe evidence (probe_object_uvs.py;
# Vraw orientation confirmed: Object9 samples 87% skin on body_color):
#   object9  torso+arms, Y 1.06-1.68, X +/-0.86 -> body
#   object0  head, Y 1.56-1.97, 2.9% black on head_color -> head
#            (NOT Test's object0 hair — bounds prove it is the head here)
#   object16 eyeball, dark-on-eye 46%/80% (iris) -> eye
#   object12 caruncle, 95.9% skin on head_color -> head
#   object11 eyelash by elimination (578v ~ Ricochet lash 458v; no lash
#            texture in the mod) -> flat eyelash dark; RENDER ARBITRATES
#   object13 mouthbag (352v = Ricochet M_MouthBag exactly) -> flat dark red
#   object18 inner-mouth strip (Z 0.02-0.04, inside the mouth) -> flat dark red
#   object20 left wrist (+X anchor), object19 right wrist (-X)
# Values: ("tex", stem) looks up stem+"_color" in tex_files;
# ("flat", (r,g,b)) takes the flat colour.
PART_OVERRIDES = {
    ("brisk_cj", "object9"): ("tex", "body"),
    ("brisk_cj", "object0"): ("tex", "head"),
    ("brisk_cj", "object16"): ("tex", "eye"),
    ("brisk_cj", "object12"): ("tex", "head"),
    ("brisk_cj", "object11"): ("flat", (0.05, 0.04, 0.04)),
    ("brisk_cj", "object13"): ("flat", (0.25, 0.08, 0.10)),
    ("brisk_cj", "object18"): ("flat", (0.25, 0.08, 0.10)),
    ("brisk_cj", "object20"): ("tex", "l_a_acce"),
    ("brisk_cj", "object19"): ("tex", "r_wrist"),
}
FLAT_COLOR = {
    "teeth": (0.95, 0.95, 0.92), "tongue": (0.45, 0.15, 0.18),
    "mouthbag": (0.25, 0.08, 0.10),
    "eye": (0.95, 0.95, 0.95), "eyelash": (0.05, 0.04, 0.04),
    # eyeshadow: the M_transB_eyeshadow mesh has no source texture in some
    # mods (Ricochet PWG ships eyelash_color only) — dark makeup, not
    # unresolved. Was DEFAULT_FLAT grey, which the gate rightly fails.
    "eyeshadow": (0.10, 0.08, 0.08),
    # s_belt: Ric Flair's Clash '95 robe tie — a real mesh (69 verts, the
    # vertical tie strip down the robe front) with NO texture in the source
    # (no belt material in the .mtls, no belt_color.DDS). The robe is black
    # (jacket_color dominant color) and the tie reads black in the render,
    # so the belt takes the robe's near-black, not DEFAULT_FLAT grey.
    "s_belt": (0.08, 0.08, 0.08),
}
# NOTE: "combinations" was here at (0.16, 0.16, 0.17) grey — WRONG, it is
# the facial-hair mesh. Moved to HAIR_PARTS 2026-11-20 (see above).
DEFAULT_FLAT = (0.5, 0.5, 0.5)

# ---------------------------------------------------------------- DDS -> img
_tex_cache = {}  # abspath -> (bytes, mime, has_alpha)


def convert_texture(path):
    if path in _tex_cache:
        return _tex_cache[path]
    # BC7 fallback: Pillow only handles DXT1/3/5; 2K26 mods ship BC7.
    # dds_load tries Pillow first, then FFmpeg (verified correct).
    from dds_load import load_dds_image
    im = load_dds_image(path)
    if max(im.size) > MAX_DIM:
        im = im.resize((max(1, im.width * MAX_DIM // max(im.size)),
                        max(1, im.height * MAX_DIM // max(im.size))),
                       Image.LANCZOS)
    has_alpha = False
    if im.mode in ("RGBA", "LA") or (im.mode == "P" and "transparency" in im.info):
        a = im.convert("RGBA").split()[3]
        mn, mx = a.getextrema()
        has_alpha = mn < 250
    import io
    buf = io.BytesIO()
    if has_alpha:
        im.convert("RGBA").save(buf, "PNG", optimize=True)
        mime = "image/png"
    else:
        im.convert("RGB").save(buf, "JPEG", quality=JPEG_Q, optimize=True)
        mime = "image/jpeg"
    out = (buf.getvalue(), mime, has_alpha)
    _tex_cache[path] = out
    return out


# ---------------------------------------------------------------- GLB io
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


# ---------------------------------------------------------------- mapping
def norm_mesh(name):
    n = name.lower()
    if n.startswith("m_"):
        n = n[2:]
    if n.startswith("transb_"):
        n = n[7:]
    if n.endswith("_strapsdown"):
        n = n[: -len("_strapsdown")]
    return n


def find_color_texture(part, tex_files):
    """tex_files: {lowercase_name_without_ext: abspath}. Returns abspath or None.
    Tries, in order: direct match, trailing-digit strip (l_a_acce8 ->
    l_a_acce), alias table, caruncle -> head, substring (towel ->
    cena_towel_color)."""
    if part + "_color" in tex_files:
        return tex_files[part + "_color"]
    stripped = re.sub(r"\d+$", "", part)
    if stripped != part and stripped + "_color" in tex_files:
        return tex_files[stripped + "_color"]
    alias = TEXTURE_ALIASES.get(part)
    if alias and alias + "_color" in tex_files:
        return tex_files[alias + "_color"]
    if part.endswith("_caruncle") and "head_color" in tex_files:
        return tex_files["head_color"]
    for name, path in tex_files.items():
        if name.endswith("_color") and part in name:
            return path
    return None


def collect_textures(mcd_files):
    """mcd_files: list of .mcd paths relative to EXTRACTED. Returns
    (own, all): own = {lower_name_noext: abspath} for every .dds in each
    .mcd's own Textures/ dir; all = own plus every other Textures/ dir under
    the same mod root (fallback — e.g. Cena's SNME attire needs
    cena_towel_color from the towel prop's dir). Among the .mcd dirs the
    LAST file wins (later files are more specific: base -> default attire
    -> outfit — matches the converter's last-wins mesh override, so an
    outfit's own outfit_color beats the default attire's). The mod-root
    fallback never shadows a .mcd dir (first-wins there)."""
    own, all_tex = {}, {}

    def scan(d, target, last_wins=False):
        if not os.path.isdir(d):
            return
        for fn in os.listdir(d):
            if fn.lower().endswith(".dds"):
                k = fn.rsplit(".", 1)[0].lower()
                if last_wins:
                    target[k] = os.path.join(d, fn)
                else:
                    target.setdefault(k, os.path.join(d, fn))

    for rel in mcd_files:
        d = os.path.join(EXTRACTED, os.path.dirname(rel), "Textures")
        scan(d, own, last_wins=True)
        scan(d, all_tex, last_wins=True)
    # Mod root = first path component of the first .mcd (e.g. John_Cena_SNME).
    root = os.path.join(EXTRACTED, mcd_files[0].split("/")[0])
    for dirpath, _dirs, _files in os.walk(root):
        if os.path.basename(dirpath) == "Textures":
            scan(dirpath, all_tex)
    return own, all_tex


# ---------------------------------------------------------------- main
def texture_glb(slug, glb_rel, mcd_files, log):
    src = os.path.join(CONVERTED, os.path.basename(glb_rel))
    dst = os.path.join(OUTDIR, os.path.basename(glb_rel))
    js, bin_data = read_glb(src)
    own_tex, tex_files = collect_textures(mcd_files)
    log["textures_available"] = sorted(tex_files)

    new_bin = bytearray(bin_data)
    buffer_views = js.setdefault("bufferViews", [])
    images = js.setdefault("images", [])
    textures = js.setdefault("textures", [])
    samplers = js.setdefault("samplers", [])
    if not samplers:
        samplers.append({"magFilter": 9729, "minFilter": 9987,
                         "wrapS": 10497, "wrapT": 10497})

    mat_cache = {}   # key -> material index
    materials = []
    img_cache = {}   # texture abspath -> texture index

    def texture_index(abspath, part):
        if abspath in img_cache:
            return img_cache[abspath]
        data, mime, has_alpha = convert_texture(abspath)
        pad = (-len(new_bin)) % 4
        new_bin.extend(b"\x00" * pad)
        offset = len(new_bin)
        new_bin.extend(data)
        bv = len(buffer_views)
        buffer_views.append({"buffer": 0, "byteOffset": offset,
                             "byteLength": len(data)})
        img = len(images)
        images.append({"bufferView": bv, "mimeType": mime,
                       "name": part + "_color"})
        tex = len(textures)
        textures.append({"sampler": 0, "source": img})
        img_cache[abspath] = tex
        return tex

    def material_for_key(key):
        """key: ('tex', abspath, part) or ('flat', color, part)."""
        if key in mat_cache:
            return mat_cache[key]
        if key[0] == "tex":
            _, tex_path, part = key
            tex = texture_index(tex_path, part)
            mat = {"name": "jm_" + part,
                   "pbrMetallicRoughness": {
                       "baseColorFactor": [1, 1, 1, 1],
                       "baseColorTexture": {"index": tex},
                       "metallicFactor": 0.0, "roughnessFactor": 0.8}}
            if convert_texture(tex_path)[2]:
                mat["alphaMode"] = "MASK"
                mat["alphaCutoff"] = 0.5
            materials.append(mat)
            log.setdefault("textured", []).append(
                (part, os.path.basename(tex_path)))
        else:
            _, color, part = key
            materials.append({"name": "jm_" + part + "_flat",
                              "pbrMetallicRoughness": {
                                  "baseColorFactor": [color[0], color[1],
                                                      color[2], 1],
                                  "metallicFactor": 0.0,
                                  "roughnessFactor": 0.8}})
            log.setdefault("flat", []).append((part, list(color)))
        mat_cache[key] = len(materials) - 1
        return mat_cache[key]

    # Phase 1: resolve every mesh to a texture or a flat colour.
    resolved = {}   # mesh name -> key
    used_tex = set()
    unresolved = []  # (mesh name, part)
    for mesh in js.get("meshes", []):
        part = norm_mesh(mesh["name"])
        ov = PART_OVERRIDES.get((slug, part))
        if ov is not None:
            if ov[0] == "tex":
                tex_path = tex_files.get(ov[1] + "_color")
                assert tex_path is not None, \
                    f"override {slug}/{part} -> {ov[1]}_color not in tex_files"
                resolved[mesh["name"]] = ("tex", tex_path, part)
                used_tex.add(tex_path)
            else:
                resolved[mesh["name"]] = ("flat", ov[1], part)
            continue
        tex_path = find_color_texture(part, tex_files)
        if tex_path is not None:
            resolved[mesh["name"]] = ("tex", tex_path, part)
            used_tex.add(tex_path)
        elif part.startswith("hair") or part in HAIR_PARTS:
            resolved[mesh["name"]] = (
                "flat", HAIR_COLOR_ATTIRE.get((slug, log.get("attire")),
                        HAIR_COLOR.get(slug, (0.08, 0.06, 0.05))), part)
        elif part in FLAT_COLOR:
            resolved[mesh["name"]] = ("flat", FLAT_COLOR[part], part)
        else:
            unresolved.append((mesh["name"], part))
    # Phase 2: 1:1 elimination — exactly one unresolved mesh and exactly one
    # unused colour texture left means they belong together (e.g. Kendal
    # Grey's l_a_acce mesh + nails_color; the Cena towel prop's 6385 mesh +
    # cena_towel_color). Prefer the .mcd's OWN textures, so a mod-root
    # fallback texture never blocks the pairing.
    unused_own = [p for n, p in own_tex.items()
                  if n.endswith("_color") and p not in used_tex]
    unused = [p for n, p in tex_files.items()
              if n.endswith("_color") and p not in used_tex]
    candidates = unused_own if len(unused_own) == 1 else unused
    if len(unresolved) == 1 and len(candidates) == 1:
        mesh_name, part = unresolved[0]
        resolved[mesh_name] = ("tex", candidates[0], part)
        used_tex.add(candidates[0])
        log.setdefault("eliminated", []).append(
            (part, os.path.basename(candidates[0])))
        unresolved = []
    for mesh_name, part in unresolved:
        resolved[mesh_name] = ("flat", DEFAULT_FLAT, part)
        log.setdefault("unresolved_grey", []).append(part)

    stripped = 0
    for mesh in js.get("meshes", []):
        mi = material_for_key(resolved[mesh["name"]])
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
    os.makedirs(OUTDIR, exist_ok=True)
    idx = json.load(open(os.path.join(CONVERTED, "index.json")))
    report = {"glbs": {}, "warnings": []}
    jobs = []
    for slug, ch in sorted(idx["characters"].items()):
        for att, a in sorted(ch["attires"].items()):
            jobs.append((slug, att, a["glb"], a["files"]))
    for name, p in sorted(idx.get("props", {}).items()):
        jobs.append(("john_cena", name, p["glb"], p["files"]))
    for slug, att, glb_rel, files in jobs:
        log = {"slug": slug, "attire": att}
        try:
            texture_glb(slug, glb_rel, files, log)
            print(f"OK {slug}/{att}: {log['materials']} materials, "
                  f"{len(log.get('textured', []))} textured, "
                  f"{len(log.get('flat', []))} flat, "
                  f"{log['in_bytes']//1024}K -> {log['out_bytes']//1024}K")
        except Exception as e:
            print(f"FAIL {slug}/{att}: {e}")
            log["error"] = str(e)
        report["glbs"][os.path.basename(glb_rel)] = log
    json.dump(report, open(os.path.join(WORK, "texture-report.json"), "w"),
              indent=1)
    print("report ->", os.path.join(WORK, "texture-report.json"))


if __name__ == "__main__":
    main()
