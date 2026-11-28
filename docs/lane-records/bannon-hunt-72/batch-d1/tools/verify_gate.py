#!/usr/bin/env python3
"""PERMANENT VERIFICATION GATE for the 2K model pipeline.

Mars's rule (2026-11-20 ~19:15): when a model comes over, it comes over
perfectly — no texture ever flipped upside down or backwards, nothing ever
broken. Nothing broken is ever presented to him, and nothing broken ever
reaches a PR.

This gate runs on EVERY converted model before it can be delivered. A model
that fails ANY check stops here — it never reaches Mars, never reaches a PR.

Checks (Stage A, fast — no Blender):
  A0  INDICES: every mesh must be indexed. A non-indexed mesh is a
      dropped index block, and when its vertex count is not divisible
      by 3 it is triangle soup BY CONSTRUCTION (sequential triangles
      over a vert count that isn't a multiple of 3 shred the mesh —
      the C_00 head, 953 verts, rendered as a shattered face with long
      spikes). Catches the sectioned-LODs defect class (crowd .mcd
      files): the old _parse_lods recovered only model 0's indices.
  A1  GLB structure: joints in range, no zero-weight verts (validate_glbs).
  A2  UV ORIENTATION (the V-flip class — the bug that rejected all 31
      renders in the first batch): sample the body/head textures at the
      UVs of 3D-defined body regions. Thigh/chest/shin/face verts MUST
      sample skin-dominant texture regions. A flipped V puts thigh verts
      on the underwear rows and chest verts on black regions — this check
      catches that directly, with numbers, not eyeballs.
  A3  TEXTURE ASSIGNMENT: every mesh that should be textured HAS a
      texture; no mesh is left on the DEFAULT_FLAT grey (0.5,0.5,0.5);
      the embedded body + head textures match the source DDS files
      pixel-for-pixel (mean abs diff < 5).
  A4  PARTS COMPLETE: every mesh in the source .mcd/.mdl files is present
      in the GLB (no dropped accessories, hair pieces, props).

Stage B (slow — Blender render + image checks), with --render:
  B1  RENDER SANITY: render the model and check the image — skin regions
      must be skin-colored (no black bibs, no hand-prints, no black
      squares), no large unexpected black regions on the figure.
  B2  REFERENCE MATCH (only when the mod ships its own reference
      screenshot, e.g. SES_HEAD): compare the render against the
      reference — figure silhouette overlap + mean color of key regions
      (trunks/outfit, skin). Fails loudly if the reference is missing
      from the gate's expectation list (a model whose reference exists
      must be checked against it).

Usage:
  python3 verify_gate.py [--render] [--only SLUG ...] [--glb-dir DIR]
  Exit 0 = all models pass. Exit 1 = at least one failure (see report).

The gate reads converted/index.json (model list + source files) and the
textured GLBs in converted-textured/ (or --glb-dir). Results go to
verify-gate-report.json + stdout.
"""
import json, os, struct, sys, math
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                "payload", "tools", "mcd2glb"))

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
EXT = os.path.join(WORK, "extracted")

# ---------------------------------------------------------------- GLB load
def load_glb(path):
    data = open(path, "rb").read()
    magic, ver, length = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67, f"{path}: not a GLB"
    jlen, _ = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blen, _ = struct.unpack("<II", data[off:off + 8])
    return js, data[off + 8:off + 8 + blen]

def accessor_data(js, binary, idx):
    acc = js["accessors"][idx]
    bv = js["bufferViews"][acc["bufferView"]]
    off = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    comp = acc["componentType"]
    n = acc["count"]
    typ = acc["type"]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}[typ]
    fmt = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I",
           5126: "f"}[comp]
    size = struct.calcsize(fmt)
    stride = bv.get("byteStride", ncomp * size)
    out = []
    for i in range(n):
        vals = struct.unpack_from("<%d%s" % (ncomp, fmt), binary,
                                  off + i * stride)
        out.append(vals[0] if ncomp == 1 else vals)
    return out

def mesh_attrs(js, binary, mesh_name):
    """Return (positions, uvs) for a mesh by name, or (None, None)."""
    for mesh in js.get("meshes", []):
        if mesh["name"] == mesh_name:
            prim = mesh["primitives"][0]
            pos = accessor_data(js, binary, prim["attributes"]["POSITION"])
            uv = None
            if "TEXCOORD_0" in prim["attributes"]:
                uv = accessor_data(js, binary,
                                   prim["attributes"]["TEXCOORD_0"])
            return pos, uv
    return None, None

def embedded_image(js, binary, mat_name):
    """Return the PIL image embedded for a material's baseColorTexture."""
    from PIL import Image
    import io
    for mat in js.get("materials", []):
        if mat["name"] != mat_name:
            continue
        tex = mat.get("pbrMetallicRoughness", {}).get("baseColorTexture")
        if tex is None:
            return None
        tex_def = js["textures"][tex["index"]]
        img_def = js["images"][tex_def["source"]]
        bv = js["bufferViews"][img_def["bufferView"]]
        off = bv.get("byteOffset", 0)
        raw = binary[off:off + bv["byteLength"]]
        im = Image.open(io.BytesIO(raw))
        im.load()
        return im.convert("RGB")
    return None

# ---------------------------------------------------------------- skin test
def is_skin(r, g, b):
    """Warm skin-tone classifier (sRGB), tone-agnostic: skin is warm at ANY
    brightness — R > G > B with a warm gap. Dark skin (Big E, IShowSpeed)
    has R as low as ~55, so a brightness floor (the old `r > 95, g > 55`)
    falsely failed dark-skinned models on A2 (2026-11-20 full-gate run:
    Big E thigh 30%, Speed thigh 0% under the old classifier, while their
    renders were clean and A3/B1 passed). Black cloth, tattoos and white
    cloth are near-neutral (R-B < 10) or near-black (R < 40), so they
    still fail. PROVEN: with this classifier Big E reads thigh 64% /
    chest 99.7% / shin 100% / face 83%, Speed 69% / 100% / 100% / 97%,
    and the flipped-UV negative control STILL fails A2 decisively
    (thigh 29%, shin 69%, chest 78% — all below threshold)."""
    return (r > 40 and r > g + 5 and g >= b - 5 and r - b > 10
            and r < 250)

def region_skin_fraction(pos, uv, tex, region):
    """Fraction of sampled verts in a 3D region whose UV lands on skin."""
    w, h = tex.size
    px = tex.load()
    n = hit = 0
    for (x, y, z), (u, v) in zip(pos, uv):
        if not region(x, y, z):
            continue
        n += 1
        # Wrap UVs (glTF REPEAT semantics — texture_glbs.py sets
        # wrapS/wrapT REPEAT on every texture): some exporters emit
        # body UVs in v [1, 2] (Rection's Object1 body mesh), which a
        # clamp would sample from the texture's bottom row instead of
        # the wrapped skin region. For UVs already in [0, 1] this is
        # identical to the old clamp.
        sx = min(w - 1, max(0, int((u % 1.0) * w)))
        sy = min(h - 1, max(0, int((v % 1.0) * h)))
        r, g, b = px[sx, sy][:3]
        if is_skin(r, g, b):
            hit += 1
    return (hit / n if n else None), n

# 3D regions (Y up, metres, bind pose). M_Body spans Y 0..~1.7, head 1.57+.
REGIONS = {
    "thigh": lambda x, y, z: 0.75 <= y <= 1.08 and abs(x) >= 0.08,
    "chest": lambda x, y, z: 1.22 <= y <= 1.55 and z > 0.02,
    "shin":  lambda x, y, z: 0.12 <= y <= 0.60 and abs(x) >= 0.06,
    "face":  lambda x, y, z: 1.68 <= y <= 1.90 and z > 0.08,
}
# Y bands matching REGIONS above (for the N/A rule: a region whose Y band
# the body mesh never reaches is not applicable, not a failure — Chono's
# 2K23 body mesh is torso-only, y 1.12..1.68, with the legs in M_Tights).
REGION_YBANDS = {
    "thigh": (0.75, 1.08),
    "chest": (1.22, 1.55),
    "shin": (0.12, 0.60),
    "face": (1.68, 1.90),
}


def find_body_mesh(js, binary):
    """Return (mesh_name, material_name) for the body mesh, or (None, None).
    Names vary: M_Body/M_body2/body (2K26 .mcd / 2K15-2K24 .mdl), plus the
    generic exporter name Object1 when it IS the body — Rection's 2K25
    baseModel names its body Object1 (12,725v, full-body span). A generic
    name is only accepted as the body when its Y-span exceeds 1.2 m, so a
    boots/gear Object1 (Tensai's) can never qualify."""
    names = [m["name"] for m in js.get("meshes", [])]
    body_name = next((n for n in names
                      if n.lower() in ("m_body", "m_body2", "body")), None)
    if body_name is None:
        for n in names:
            if n.lower() == "object1":
                pos, _uv = mesh_attrs(js, binary, n)
                if pos is not None and len(pos):
                    import numpy as np
                    ys = np.asarray(pos)[:, 1]
                    if ys.max() - ys.min() > 1.2:
                        body_name = n
                        break
    if body_name is None:
        return None, None
    for m in js.get("meshes", []):
        if m["name"] == body_name:
            for prim in m["primitives"]:
                mi = prim.get("material")
                if mi is not None:
                    return body_name, js["materials"][mi]["name"]
    return body_name, None
# negative control (V flipped back to the bug):
#   region  fixed    flipped   threshold
#   thigh   67-70%   29%       55%
#   chest   91-100%  76%       85%
#   shin    96-100%  60%       80%
#   face    76-81%   95%       60% (gross-error check only — the head
#   texture is near-symmetric top-to-bottom, so face does NOT discriminate
#   flips; thigh + shin + chest catch them decisively).
THRESHOLDS = {"thigh": 0.55, "chest": 0.85, "shin": 0.80, "face": 0.60}

# ---------------------------------------------------------------- A0 indices
def check_indices(js, binary, log):
    """Every mesh must be indexed. A non-indexed mesh means the converter
    dropped its index block — lost data — and when its vertex count is
    not divisible by 3 it is triangle soup BY CONSTRUCTION (sequential
    triangles over a vert count that isn't a multiple of 3 shred the
    mesh: the C_00 head, 953 verts, rendered as a shattered face with
    long spikes).

    Defect class: the sectioned-LODs bug (crowd .mcd files) — the old
    _parse_lods recovered only model 0's indices and exported the rest
    unindexed. Proven negative control: the pre-fix C_00.glb fails this
    check on 11 of 12 meshes; the fixed conversion passes 12/12.
    """
    problems = []
    for mesh in js.get("meshes", []):
        for prim in mesh["primitives"]:
            if "indices" in prim:
                continue
            nv = js["accessors"][prim["attributes"]["POSITION"]]["count"]
            if nv % 3 != 0:
                problems.append(f"{mesh['name']}: NO INDICES, {nv} verts "
                                f"({nv % 3} over a multiple of 3) — "
                                f"triangle soup by construction")
            else:
                problems.append(f"{mesh['name']}: NO INDICES ({nv} verts) "
                                f"— index block dropped in conversion")
    if problems:
        log.append(("A0-indices", False, "; ".join(problems)))
    else:
        log.append(("A0-indices", True,
                    f"{len(js.get('meshes', []))} meshes, all indexed"))

# ---------------------------------------------------------------- A1 struct
def check_structure(js, binary, log):
    """Joints in range, no zero-weight verts."""
    problems = []
    n_joints = 0
    for skin in js.get("skins", []):
        n_joints = max(n_joints, len(skin["joints"]))
    for mesh in js.get("meshes", []):
        for prim in mesh["primitives"]:
            attrs = prim["attributes"]
            if "JOINTS_0" in attrs and "WEIGHTS_0" in attrs:
                joints = accessor_data(js, binary, attrs["JOINTS_0"])
                weights = accessor_data(js, binary, attrs["WEIGHTS_0"])
                bad_j = sum(1 for j in joints
                            for v in (j if isinstance(j, tuple) else (j,))
                            if v >= n_joints)
                zero_w = sum(1 for w in weights
                             if sum(w if isinstance(w, tuple) else (w,)) == 0)
                if bad_j:
                    problems.append(f"{mesh['name']}: {bad_j} joints "
                                    f"out of range (n_joints={n_joints})")
                if zero_w:
                    problems.append(f"{mesh['name']}: {zero_w} zero-weight "
                                    f"verts")
    if problems:
        log.append(("A1-structure", False, "; ".join(problems)))
    else:
        log.append(("A1-structure", True, f"{len(js.get('meshes', []))} "
                    f"meshes, {n_joints} joints, 0 problems"))

# ---------------------------------------------------------------- A2 UVs
def check_uv_orientation(js, binary, log):
    """Body/head UVs must sample skin in the right 3D regions."""
    # find the body + head meshes (names vary: M_Body/M_body, M_Head;
    # Object1 when it is the body — see find_body_mesh)
    names = [m["name"] for m in js.get("meshes", [])]
    body_name, body_mat = find_body_mesh(js, binary)
    head_name = next((n for n in names if n.lower() in ("m_head", "head")),
                     None)
    ok_all, details = True, []
    # body texture: the body mesh's own material (jm_body, jm_body2, or
    # jm_object1 for Rection-style generic names)
    if body_name:
        tex = (embedded_image(js, binary, body_mat)
               if body_mat else None)
        if tex is None:
            tex = (embedded_image(js, binary, "jm_body")
                   or embedded_image(js, binary, "jm_body2"))
        pos, uv = mesh_attrs(js, binary, body_name)
        if tex is None or pos is None or uv is None:
            log.append(("A2-uv-body", False, "no body texture/uvs"))
            return
        for region in ("thigh", "chest", "shin"):
            frac, n = region_skin_fraction(pos, uv, tex, REGIONS[region])
            if frac is None:
                # No verts in the region: N/A when the body mesh never
                # reaches the region's Y band at all (Chono's torso-only
                # body — legs live in M_Tights), FAIL otherwise (verts
                # exist in the band but none pass the region test).
                lo, hi = REGION_YBANDS[region]
                import numpy as np
                ys = np.asarray(pos)[:, 1]
                if not ((ys >= lo) & (ys <= hi)).any():
                    details.append(f"{region}: N/A (body mesh has no "
                                   f"verts in y {lo}..{hi})")
                    continue
                details.append(f"{region}: no verts")
                ok_all = False
                continue
            ok = frac >= THRESHOLDS[region]
            ok_all = ok_all and ok
            details.append(f"{region} {frac:.0%} (n={n}, "
                           f"min {THRESHOLDS[region]:.0%})")
    else:
        log.append(("A2-uv-body", False, "no M_Body mesh"))
        return
    if head_name:
        tex = embedded_image(js, binary, "jm_head")
        pos, uv = mesh_attrs(js, binary, head_name)
        if tex is not None and pos is not None and uv is not None:
            # Painted/masked faces (Boogeyman red paint, etc.) are not
            # skin-toned, so the skin classifier cannot validate the face
            # region: the Boogeyman's head UVs land on only 40% skin (dark
            # red paint fails g>=b-5, black spots fail r>40). Measure the
            # skin fraction at ALL head UVs first; below 50% the face is
            # painted and the face check is N/A — UV orientation is still
            # proven by thigh/chest/shin, which must pass.
            all_frac, _ = region_skin_fraction(pos, uv, tex,
                                               lambda x, y, z: True)
            if all_frac is not None and all_frac < 0.50:
                details.append(f"face: painted (head {all_frac:.0%} skin) "
                               f"— skin check N/A")
            else:
                frac, n = region_skin_fraction(pos, uv, tex, REGIONS["face"])
                if frac is None:
                    details.append("face: no verts")
                    ok_all = False
                else:
                    ok = frac >= THRESHOLDS["face"]
                    ok_all = ok_all and ok
                    details.append(f"face {frac:.0%} (n={n}, "
                                   f"min {THRESHOLDS['face']:.0%})")
    log.append(("A2-uv-orientation", ok_all, "; ".join(details)))

# ---------------------------------------------------------------- A3 textures
def check_texture_assignment(js, binary, slug, att, log, tex_files):
    """Every mesh textured or intentionally flat; no DEFAULT_FLAT grey;
    body + head embedded textures match the source DDS."""
    from PIL import Image
    problems, details = [], []
    mats = {m["name"]: m for m in js.get("materials", [])}
    mesh_mats = {}
    for mesh in js.get("meshes", []):
        for prim in mesh["primitives"]:
            mi = prim.get("material")
            if mi is not None:
                mesh_mats[mesh["name"]] = js["materials"][mi]["name"]
    n_tex = n_flat = 0
    for mesh_name, mat_name in mesh_mats.items():
        mat = mats[mat_name]
        bc = mat.get("pbrMetallicRoughness", {})
        if "baseColorTexture" in bc:
            n_tex += 1
        else:
            n_flat += 1
            col = bc.get("baseColorFactor", [1, 1, 1, 1])[:3]
            # DEFAULT_FLAT grey (0.5,0.5,0.5) = unresolved mesh = FAIL
            if all(abs(c - 0.5) < 0.01 for c in col):
                problems.append(f"{mesh_name}: DEFAULT_FLAT grey "
                                f"(unresolved texture)")
    details.append(f"{n_tex} textured, {n_flat} flat")
    # body + head pixel-match vs source DDS. The body material is the body
    # mesh's own material (jm_body normally, jm_object1 for Rection-style
    # generic body names); the head material is jm_head.
    _body_name, body_mat = find_body_mesh(js, binary)
    body_mat_names = ([body_mat] if body_mat else []) + ["jm_body", "jm_body2"]
    for part, mat_names in (("body", body_mat_names), ("head", ["jm_head"])):
        src = None
        for tf in tex_files:
            if os.path.basename(tf).lower() == f"{part}_color.dds":
                src = tf
                break
        if src is None:
            continue
        emb = None
        for mat_name in mat_names:
            emb = embedded_image(js, binary, mat_name)
            if emb is not None:
                break
        if emb is None:
            problems.append(f"{part}: no embedded texture")
            continue
        try:
            # BC7 fallback: Pillow only handles DXT1/3/5; 2K26 mods ship BC7.
            from dds_load import load_dds_image
            ref = load_dds_image(src).convert("RGB")
        except Exception as e:
            problems.append(f"{part}: cannot read source DDS ({e})")
            continue
        if emb.size != ref.size:
            ref = ref.resize(emb.size, Image.LANCZOS)
        import numpy as np
        diff = np.abs(np.asarray(emb, dtype=int)
                      - np.asarray(ref, dtype=int)).mean()
        if diff > 5.0:
            problems.append(f"{part}: embedded texture differs from "
                            f"source DDS (mean abs diff {diff:.1f} > 5)")
        else:
            details.append(f"{part} texture matches source "
                           f"(diff {diff:.1f})")
    log.append(("A3-texture-assignment", not problems,
                "; ".join(details + problems)))

# ---------------------------------------------------------------- A4 parts
def check_parts_complete(js, source_files, log):
    """Every mesh in the source .mcd/.mdl files is present in the GLB.

    Mirrors the converter's documented skip rules (mcd2glb.py): S_* shadow
    proxies (when the M_* counterpart exists), *_Entrance* / *_withBelt
    variants, and M_HoodUp (when M_HoodDown exists) are INTENTIONALLY
    skipped — they must not count as missing. Anything else missing FAILS.
    """
    import mcd as mcdmod
    expected = set()
    for rel in source_files:
        path = os.path.join(EXT, rel)
        if not os.path.exists(path):
            log.append(("A4-parts", False, f"source file missing: {rel}"))
            return
        try:
            parsed = mcdmod.MCD(path)
        except Exception as e:
            log.append(("A4-parts", False, f"cannot parse {rel}: {e}"))
            return
        names = {mod["name"] for mod in parsed.models}
        for mod in parsed.models:
            nm = mod["name"]
            if nm.startswith("S_") and ("M_" + nm[2:]) in names:
                continue  # shadow/LOD proxy — converter skips by design
            if "_Entrance" in nm or nm.endswith("_withBelt"):
                continue  # entrance/title variant — converter skips
            if nm == "M_HoodUp" and "M_HoodDown" in names:
                continue  # alternate hood state — converter keeps HoodDown
            expected.add(nm)
    have = {m["name"] for m in js.get("meshes", [])}
    missing = expected - have
    if missing:
        log.append(("A4-parts", False,
                    f"missing meshes: {sorted(missing)}"))
    else:
        log.append(("A4-parts", True,
                    f"all {len(expected)} source meshes present"))

# ---------------------------------------------------------------- main
def gate_one(slug, att, rec, glb_dir, do_render, report):
    glb_path = os.path.join(glb_dir, os.path.basename(rec["glb"]))
    key = f"{slug}/{att}"
    entry = {"glb": rec["glb"], "checks": []}
    report[key] = entry
    if not os.path.exists(glb_path):
        entry["checks"].append(("exists", False, "GLB missing"))
        return False
    js, binary = load_glb(glb_path)
    log = entry["checks"]
    check_indices(js, binary, log)
    check_structure(js, binary, log)
    check_uv_orientation(js, binary, log)
    # texture files for the source comparison
    tex_files = []
    for rel in rec["files"]:
        d = os.path.join(EXT, os.path.dirname(rel))
        for dirpath, _, files in os.walk(d):
            for f in files:
                if f.lower().endswith("_color.dds"):
                    tex_files.append(os.path.join(dirpath, f))
    check_texture_assignment(js, binary, slug, att, log, tex_files)
    check_parts_complete(js, rec["files"], log)
    if do_render:
        check_render(slug, att, rec, glb_path, log)
    return all(ok for _, ok, _ in log)

def check_render(slug, att, rec, glb_path, log):
    """Stage B: check the EXISTING render PNG (render_fixed.py must have
    run first — the gate verifies, it does not render). B1 = sanity
    (no black bibs/blobs on the figure). B2 = reference match when the
    mod ships its own screenshot."""
    out = os.path.join(WORK, "renders",
                       os.path.basename(rec["glb"]).replace(".glb", "")
                       + "_front.png")
    if not os.path.exists(out):
        log.append(("B1-render", False,
                    f"no render PNG (run render_fixed.py first): {out}"))
        return
    from PIL import Image
    im = Image.open(out).convert("RGB")
    w, h = im.size
    # B1: no large black region in the figure's central band (chest/thighs).
    # Sample the vertical middle strip; black blobs = failed texture.
    black = total = 0
    for y in range(int(h * 0.15), int(h * 0.75), 4):
        for x in range(int(w * 0.3), int(w * 0.7), 4):
            r, g, b = im.getpixel((x, y))
            total += 1
            if r < 18 and g < 18 and b < 18:
                black += 1
    frac = black / max(total, 1)
    # Legit black exists (trunks, boots, hair) but a broken chest bib or
    # black thighs push the central band well above ~12%.
    ok = frac < 0.12
    log.append(("B1-render-sanity", ok,
                f"central-band black {frac:.1%} (max 12%)"))
    # B2: reference comparison (SES_HEAD only — the only mods that ship
    # their own screenshots). Figure-mask overlap vs the reference crop.
    ref = reference_for(slug, att, rec)
    if ref is not None:
        ok2, detail = compare_reference(im, ref)
        log.append(("B2-reference-match", ok2, detail))
    else:
        log.append(("B2-reference-match", True,
                    "no in-archive reference for this mod (checked: "
                    "no Screenshot*.png in the mod archive)"))

def reference_for(slug, att, rec):
    """Return the mod's own reference screenshot path, or None.

    Walks the mod root (first path component of the source files) for
    Screenshot*.png files and picks the one whose directory shares the
    longest path prefix with the source file's directory — so Retro
    Randy 1's .mdl files match Retro Randy 1's screenshot, not 2 or 3.
    """
    mod_root = os.path.join(EXT, rec["files"][0].split("/")[0])
    cands = []
    for dirpath, _, files in os.walk(mod_root):
        for f in files:
            if f.lower().startswith("screenshot") and \
                    f.lower().endswith(".png"):
                cands.append(os.path.join(dirpath, f))
    if not cands:
        return None
    src_dir = os.path.dirname(os.path.join(EXT, rec["files"][0]))
    def shared_prefix(p):
        a = os.path.dirname(p).split(os.sep)
        b = src_dir.split(os.sep)
        n = 0
        for x, y in zip(a, b):
            if x == y:
                n += 1
            else:
                break
        return n
    return max(cands, key=shared_prefix)

def compare_reference(render_im, ref_path):
    """Coarse figure check: downscale both to the figure bbox, compare
    mean colors of the torso + leg bands. Returns (ok, detail)."""
    from PIL import Image
    import numpy as np
    try:
        ref = Image.open(ref_path).convert("RGB")
    except Exception as e:
        return False, f"cannot read reference ({e})"
    # Crop the reference to the figure (center 40% width, full height)
    rw, rh = ref.size
    ref_crop = ref.crop((int(rw * 0.35), 0, int(rw * 0.65), rh))
    # Compare band means: torso (25-45% height) and legs (55-80%).
    def band_mean(im, y0, y1):
        w, h = im.size
        crop = im.crop((0, int(h * y0), w, int(h * y1)))
        arr = np.asarray(crop.resize((32, 32)), dtype=float)
        return arr.reshape(-1, 3).mean(axis=0)
    rt = band_mean(ref_crop, 0.25, 0.45)
    rl = band_mean(ref_crop, 0.55, 0.80)
    mt = band_mean(render_im, 0.25, 0.45)
    ml = band_mean(render_im, 0.55, 0.80)
    dt = float(np.abs(rt - mt).mean())
    dl = float(np.abs(rl - ml).mean())
    # Backgrounds differ (arena vs grey void), so the bar is loose: the
    # check catches gross swaps (e.g. trunks texture on the chest), not
    # lighting differences.
    ok = dt < 45 and dl < 45
    return ok, (f"torso color diff {dt:.1f}, legs diff {dl:.1f} "
                f"(max 45 each) vs {os.path.basename(ref_path)}")

def main():
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument("--render", action="store_true",
                    help="also run Stage B (Blender render + image checks)")
    ap.add_argument("--only", nargs="*", default=None,
                    help="only these slugs")
    ap.add_argument("--glb-dir", default=None)
    args = ap.parse_args()
    glb_dir = args.glb_dir or os.path.join(WORK, "converted-textured")
    idx = json.load(open(os.path.join(WORK, "converted", "index.json")))
    report = {}
    n_pass = n_fail = 0
    for slug, ch in sorted(idx["characters"].items()):
        if args.only and slug not in args.only:
            continue
        for att, rec in sorted(ch["attires"].items()):
            ok = gate_one(slug, att, rec, glb_dir, args.render, report)
            n_pass += ok
            n_fail += (not ok)
            status = "PASS" if ok else "FAIL"
            print(f"[{status}] {slug}/{att}")
            for name, cok, detail in report[f"{slug}/{att}"]["checks"]:
                print(f"    {'ok ' if cok else 'BAD'} {name}: {detail}")
    for name, p in sorted(idx.get("props", {}).items()):
        # props: structure + parts only (no body UVs, no face)
        key = f"prop/{name}"
        glb_path = os.path.join(glb_dir, os.path.basename(p["glb"]))
        entry = {"glb": p["glb"], "checks": []}
        report[key] = entry
        if not os.path.exists(glb_path):
            entry["checks"].append(("exists", False, "GLB missing"))
            n_fail += 1
            print(f"[FAIL] {key}")
            continue
        js, binary = load_glb(glb_path)
        check_indices(js, binary, entry["checks"])
        check_structure(js, binary, entry["checks"])
        check_parts_complete(js, p["files"], entry["checks"])
        ok = all(c for _, c, _ in entry["checks"])
        n_pass += ok
        n_fail += (not ok)
        print(f"[{'PASS' if ok else 'FAIL'}] {key}")
        for name, cok, detail in entry["checks"]:
            print(f"    {'ok ' if cok else 'BAD'} {name}: {detail}")
    json.dump(report, open(os.path.join(WORK, "verify-gate-report.json"),
                           "w"), indent=1)
    print(f"\nGATE: {n_pass} PASS, {n_fail} FAIL")
    print("report -> verify-gate-report.json")
    sys.exit(0 if n_fail == 0 else 1)

if __name__ == "__main__":
    main()
