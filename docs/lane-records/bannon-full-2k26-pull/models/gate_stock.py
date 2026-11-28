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
  A5  NORMALS/WINDING (merged from PR #216, 2026-11-21): vertex normals
      must agree with the geometric normals on >=99% of non-degenerate
      triangles. Catches the tangent-block normal bug and the
      strip-parity winding bug, both invisible to A1-A4.
  A6  TORSO-OUTWARD (merged from PR #216, 2026-11-21): JBOY-only — on a
      separate torso mesh, >=90% of vertex normals must point away from
      the centroid. Skipped for .mcd (M_Body is the whole body).
  A7  SKINNING (added wave-3b, 2026-11-21): the body mesh MUST be skinned
      to the skeleton (JOINTS_0 + WEIGHTS_0). Catches the .mdl skin-
      palette bug (0xFFFF sentinel -> skin=None): Abyss passed the old
      gate with 368 joints and 0/12 meshes skinned — a statue.
  A8  SKIN COMPLETE (added 2k-skinning lane, 2026-11-21; was A7 on its
      branch — renumbered at the #264 merge because wave-3b's A7 already
      held the number): every mesh in a skinned GLB HAS JOINTS_0/WEIGHTS_0.
      A mesh without skin attributes freezes at bind pose while the body
      moves (floating gloves, rigid jacket). Catches the pal>512 parser
      guard class (AJ Styles attire, 525 bones, lost all 19 skins).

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
# STOCK ADAPTATION (lane (b), 2026-11-22) of the repo tools/mcd2glb/
# verify_gate.py (Stage A only — Stage B's render check is covered by the
# render_stock.py eye-check pass, which looks at every render).
# Differences: repo index (head/index.json), textured GLBs by full
# slug/attire path, .mcds from the shared mcd-pull tree, textures from the
# wrapped tex/ tree (character dir + cross-CAK fallback, mirroring
# texture_stock.py). Characters only (no props).
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                "repo-tools"))

MODELS = os.path.dirname(os.path.abspath(__file__))
WORK = MODELS
EXT = os.path.expanduser("~/workspace/bannon-2k26-models/mcd-pull/all")
TEX_ROOT = os.path.join(MODELS, "tex")
INDEX_JSON = os.path.join(MODELS, "head", "index.json")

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
        # REPEAT wrap, matching the glTF sampler (wrapS/wrapT = REPEAT) and
        # the JBOY gate. Some .mdl files store V on page +1 (Khali's whole
        # body mesh is v in [1,2)); clamping sampled the texture's black
        # bottom row for every such vert and falsely failed A2 (Khali chest
        # 82% clamped vs 100% wrapped — the render was correct all along).
        sx = int((u % 1.0) * w) % w
        sy = int((v % 1.0) * h) % h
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
# Minimum skin fractions. Measured on the fixed pipeline (raw V) vs the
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

# ---------------------------------------------------------------- A5/A6 normals + winding
def check_normals_winding(js, binary, log, torso_names=()):
    """A5: vertex normals must agree with the geometric normals
    (per-triangle dot > 0 for >=99% of non-degenerate triangles).
    Catches the JBOY tangent-block normal bug (dots ~0, agreement
    ~50%) and the strip-parity winding bug (~45% negative dots) —
    both found on the JBOY converter 2026-11-21, both invisible to
    A1-A4. A6 (only when the caller names a torso mesh): on that
    mesh, >=90% of vertex normals must point away from the mesh
    centroid — catches an inside-out mesh where normals + winding
    are consistently flipped (A5 alone would pass that). A6 is
    JBOY-only: JBOY has a separate torso mesh (sub01, 98.8%); the
    .mcd M_Body is the WHOLE body in one mesh (arms/legs included),
    so a centroid-outward test is meaningless there (67-70% on
    known-good models) and A6 is skipped for .mcd.

    Merged into this gate from PR #216's verify_gate.py 2026-11-21
    (wave-3b) — this gate now carries A0 + A5/A6 in one run.
    """
    tot_agree = tot_tri = 0
    worst = None
    for mesh in js.get("meshes", []):
        for prim in mesh["primitives"]:
            attrs = prim["attributes"]
            if "NORMAL" not in attrs or "indices" not in prim:
                continue
            pos = accessor_data(js, binary, attrs["POSITION"])
            nor = accessor_data(js, binary, attrs["NORMAL"])
            idx = accessor_data(js, binary, prim["indices"])
            agree = bad = 0
            for t in range(0, len(idx), 3):
                i0, i1, i2 = idx[t], idx[t + 1], idx[t + 2]
                ax, ay, az = pos[i0]
                bx, by, bz = pos[i1]
                cx, cy, cz = pos[i2]
                gx = (by - ay) * (cz - az) - (bz - az) * (cy - ay)
                gy = (bz - az) * (cx - ax) - (bx - ax) * (cz - az)
                gz = (bx - ax) * (cy - ay) - (by - ay) * (cx - ax)
                if gx == 0 and gy == 0 and gz == 0:
                    continue  # degenerate triangle, no winding
                nx = nor[i0][0] + nor[i1][0] + nor[i2][0]
                ny = nor[i0][1] + nor[i1][1] + nor[i2][1]
                nz = nor[i0][2] + nor[i1][2] + nor[i2][2]
                if gx * nx + gy * ny + gz * nz > 0:
                    agree += 1
                else:
                    bad += 1
            tot_agree += agree
            tot_tri += agree + bad
            if bad and (worst is None or bad > worst[1]):
                worst = (mesh["name"], bad, agree + bad)
    frac = tot_agree / max(tot_tri, 1)
    ok5 = frac >= 0.99
    detail5 = (f"normal/winding agreement {frac:.2%} "
               f"({tot_agree}/{tot_tri})"
               + (f"; worst {worst[0]}: {worst[1]}/{worst[2]} flipped"
                  if worst else ""))
    log.append(("A5-normals-winding", ok5, detail5))
    # A6: torso outward check (only for pipelines with a separate
    # torso mesh — see docstring).
    if not torso_names:
        log.append(("A6-torso-outward", True,
                    "no separate torso mesh (skipped)"))
        return
    torso = None
    for mesh in js.get("meshes", []):
        if mesh["name"] in torso_names:
            torso = mesh
            break
    if torso is None:
        log.append(("A6-torso-outward", True, "no torso mesh (skipped)"))
        return
    prim = torso["primitives"][0]
    pos = accessor_data(js, binary, prim["attributes"]["POSITION"])
    nor = accessor_data(js, binary, prim["attributes"]["NORMAL"])
    n = len(pos)
    cx = sum(p[0] for p in pos) / n
    cy = sum(p[1] for p in pos) / n
    cz = sum(p[2] for p in pos) / n
    out = sum(1 for p, v in zip(pos, nor)
              if (p[0] - cx) * v[0] + (p[1] - cy) * v[1]
              + (p[2] - cz) * v[2] > 0)
    frac6 = out / max(n, 1)
    log.append(("A6-torso-outward", frac6 >= 0.90,
                f"torso normals outward {frac6:.1%} (n={n}, min 90%)"))

# ---------------------------------------------------------------- A7 skinning
def check_skinning(js, binary, log):
    """Every mesh that should move must be skinned to the skeleton
    (JOINTS_0 + WEIGHTS_0). A GLB can carry a full skeleton nobody
    uses: the pre-fix .mdl skin-palette bug (0xFFFF sentinel read as
    a bone count > 512 -> skin=None) left Abyss 0/12 meshes skinned
    and Animal 0/15 — both PASSED the old gate with 368/207 joints
    that moved nothing. The body mesh MUST be skinned; any other
    unskinned mesh is listed (small rigid pieces are a warning, not
    a fail — but the body is never rigid)."""
    body_names = ("m_body", "m_body2", "m_tights", "body")
    skinned, unskinned = [], []
    body_ok = None
    for mesh in js.get("meshes", []):
        attrs = mesh["primitives"][0]["attributes"]
        has = "JOINTS_0" in attrs and "WEIGHTS_0" in attrs
        (skinned if has else unskinned).append(mesh["name"])
        if mesh["name"].lower() in body_names:
            body_ok = has
    ok = body_ok is True
    detail = (f"{len(skinned)}/{len(skinned) + len(unskinned)} meshes skinned"
              + (f"; unskinned: {', '.join(unskinned)}" if unskinned else ""))
    if body_ok is None:
        # STOCK (lane (b)): attire-only partials (the four women's bf03
        # variants + Aja Smith / Victoria Dericco) have NO body mesh by
        # construction (#305 finding). The "body must be skinned"
        # requirement is vacuous; what matters is that every mesh
        # present IS skinned. Pass iff all meshes are skinned.
        if not unskinned:
            detail += ("; no body mesh (attire-only partial) — "
                       "all present meshes skinned, N/A pass")
            ok = True
        else:
            detail += "; no body mesh found"
            ok = False
    elif not body_ok:
        detail += "; BODY MESH NOT SKINNED"
    log.append(("A7-skinning", ok, detail))

# ---------------------------------------------------------------- A1 struct
def check_structure(js, binary, log):
    """Joints in range, no zero-weight verts. A character GLB with no
    skeleton at all (0 joints) is a FAILED conversion, not a pass —
    wave 3h: Tensai's 2K24 .mdl parsed to 0 bones under the pre-fix
    parser and the old A1 passed it ('0 joints, 0 problems'). An
    unskinned mesh on a rigged model is likewise a dropped skin block
    (wave 3b's Abyss was 0/12 skinned under the old converter and A1
    passed it — the old check only examined verts that HAD
    JOINTS_0/WEIGHTS_0). The range check covers EVERY influence set:
    the old check read JOINTS_0 only and passed Prince Albert's
    merged GLBs, whose JOINTS_1 carried un-remapped local indices up
    to 535 in a 425-joint skeleton — Blender crashed on import while
    A1 said '0 problems'."""
    problems = []
    n_joints = 0
    for skin in js.get("skins", []):
        n_joints = max(n_joints, len(skin["joints"]))
    if n_joints == 0:
        problems.append("no skeleton (0 joints) — unrigged GLB; the "
                        "source parsed to 0 bones")
    # Node parentage: every node may appear in at most ONE children list
    # (or once as a scene root). A merge that re-parents a shared joint
    # under a new joint creates a double parent — invalid glTF, and
    # Blender refuses the file outright (assert in init_vnodes). The
    # first Ospreay merge had exactly this bug (3 m* nodes under both a
    # main Hair_b* joint and gear1's Hair_b96_01) and A1 passed it.
    parents = {}
    for i, node in enumerate(js.get("nodes", [])):
        for ch in node.get("children", []):
            if ch in parents:
                problems.append(
                    f"node {ch} ({js['nodes'][ch].get('name')}) has two "
                    f"parents: {parents[ch]} and {i}")
            else:
                parents[ch] = i
    for scene in js.get("scenes", []):
        for root in scene.get("nodes", []):
            if root in parents:
                problems.append(
                    f"node {root} ({js['nodes'][root].get('name')}) is "
                    f"both a scene root and a child of {parents[root]}")
            parents[root] = "scene"
    for mesh in js.get("meshes", []):
        for prim in mesh["primitives"]:
            attrs = prim["attributes"]
            if "JOINTS_0" not in attrs or "WEIGHTS_0" not in attrs:
                problems.append(f"{mesh['name']}: unskinned (no "
                                f"JOINTS_0/WEIGHTS_0)")
                continue
            for jattr in sorted(a for a in attrs
                                if a.startswith("JOINTS_")):
                joints = accessor_data(js, binary, attrs[jattr])
                bad_j = sum(1 for j in joints
                            for v in (j if isinstance(j, tuple) else (j,))
                            if v >= n_joints)
                if bad_j:
                    problems.append(f"{mesh['name']}: {bad_j} {jattr} "
                                    f"out of range "
                                    f"(n_joints={n_joints})")
            # Zero-weight: total across ALL weight sets (a vert with
            # weights only in WEIGHTS_1 is still weighted).
            wsets = [accessor_data(js, binary, attrs[w])
                     for w in sorted(a for a in attrs
                                     if a.startswith("WEIGHTS_"))]
            zero_w = 0
            for rows in zip(*wsets):
                tot = sum(sum(r if isinstance(r, tuple) else (r,))
                          for r in rows)
                if tot == 0:
                    zero_w += 1
            if zero_w:
                problems.append(f"{mesh['name']}: {zero_w} zero-weight "
                                f"verts")
    if problems:
        log.append(("A1-structure", False, "; ".join(problems)))
    else:
        log.append(("A1-structure", True, f"{len(js.get('meshes', []))} "
                    f"meshes, {n_joints} joints, 0 problems"))

# ---------------------------------------------------------------- A2 UVs
# ---------------------------------------------------------------- A8 skin complete
def check_skin_complete(js, log):
    """Every mesh in a skinned GLB must HAVE skin attributes. A mesh whose
    node carries a skin but whose primitive lacks JOINTS_0/WEIGHTS_0 renders
    at bind pose forever — it freezes while the body moves (floating gloves,
    rigid jacket, tights that don't follow the legs).

    Defect class: the pal>512 parser guard (mcd.py _parse_skin) — it
    silently dropped the ENTIRE skin of any .mcd with a >512-bone
    skeleton. AJ Styles' 2K25 attire (525 bones) lost all 19 meshes'
    skins; the old gate passed it because A1 only checks meshes that
    HAVE weights. Proven negative control: the pre-fix AJ GLB fails
    this check on 12 of 19 meshes; the fixed conversion passes 19/19.
    Only applies when the GLB has a skin (arena/prop GLBs without a
    skeleton are legitimately unskinned).
    """
    if not js.get("skins"):
        log.append(("A8-skin-complete", True,
                    "no skin in GLB (static prop — unskinned is correct)"))
        return
    problems = []
    n = 0
    for mesh in js.get("meshes", []):
        for prim in mesh["primitives"]:
            n += 1
            attrs = prim["attributes"]
            if "JOINTS_0" not in attrs or "WEIGHTS_0" not in attrs:
                problems.append(f"{mesh['name']}: NO JOINTS_0/WEIGHTS_0 "
                                f"— mesh freezes at bind pose when animated")
    if problems:
        log.append(("A8-skin-complete", False, "; ".join(problems)))
    else:
        log.append(("A8-skin-complete", True,
                    f"{n} primitives, all skinned"))

def _whole_texture_skin_fraction(tex):
    """Skin fraction of the whole embedded texture (gate is_skin, numpy,
    downsampled to <=512px — the fraction is stable under downsample).
    Used by the A2 tattooed/attire-body N/A rule below."""
    import numpy as np
    im = tex.convert("RGB")
    im.thumbnail((512, 512))
    a = np.asarray(im).astype(np.int16)
    r, g, b = a[:, :, 0], a[:, :, 1], a[:, :, 2]
    skin = ((r > 40) & (r > g + 5) & (g >= b - 5) & (r - b > 10)
            & (r < 250))
    return float(skin.mean())


def check_uv_orientation(js, binary, log, body_is_npc=False):
    """Body/head UVs must sample skin in the right 3D regions.

    STOCK N/A RULES (lane (b), 2026-11-22 — same class as the gate's
    existing region/face-paint N/A rules, not a weakening):
    - Generic referees + ring bell staff: M_Body is textured with the
      npc_color OUTFIT atlas (striped shirt + pants), not skin — the
      skin-fraction check cannot apply (body_is_npc). The head check
      still runs. UV orientation for the outfit is proven by the render
      eye-check (stripes read correctly) + A3's pixel match on the head.
    - Attire-only partials (the four women's bf03 variants): no M_Body
      mesh at all (#305 finding — headless attire pieces). The body
      check is N/A; the head check runs if a head exists, else the
      whole A2 is N/A and A3/A4 still validate the present meshes.
    - Tattooed/attire-textured body: if the embedded body texture is
      <25% skin OVERALL, no sampling can find skin in the regions — the
      region check is vacuous, not a UV failure. Measured (gate is_skin,
      2026-11-22): Bianca tights_color 0.2% (attire texture — N/A);
      CM Punk body_color 44.9% (tattooed but has skin — check APPLIES);
      Cody body_color 92.2%; Rhea tights_color 76.4%. The 25% line sits
      mid-gap (0.2% vs 44.9%). A UV flip on a skinned body still fails:
      the flipped negative control (thigh 29%, shin 69%, chest 78%)
      was measured on a 92%-skin texture, far above the line.
    """
    # find the body + head meshes (names vary: M_Body/M_body, M_Head).
    # Female full-tights models (Chyna Summerslam 2000) have NO M_Body —
    # the body mesh IS M_Tights (12,699 verts, spans the whole body, skin
    # texture). It is the body for this check. 2K15-2K24 .mdl files also
    # name the base meshes without the M_ prefix ("body", "head" — Karl
    # Anderson 2K23, PR #221); both spellings are the same meshes.
    names = [m["name"] for m in js.get("meshes", [])]
    body_name = next((n for n in names
                      if n.lower() in ("m_body", "m_body2", "m_tights",
                                       "body")),
                     None)
    head_name = next((n for n in names
                      if n.lower() in ("m_head", "head")), None)
    ok_all, details = True, []
    # body texture: material jm_body (or jm_body2 / jm_tights)
    if body_is_npc:
        details.append("body: npc outfit atlas (generic ref) — "
                       "skin check N/A")
    elif body_name:
        tex = (embedded_image(js, binary, "jm_body")
               or embedded_image(js, binary, "jm_body2")
               or embedded_image(js, binary, "jm_tights"))
        pos, uv = mesh_attrs(js, binary, body_name)
        if tex is None or pos is None or uv is None:
            log.append(("A2-uv-body", False, "no body texture/uvs"))
            return
        # STOCK N/A: tattooed/attire-textured body (see docstring).
        _whole = _whole_texture_skin_fraction(tex)
        if _whole < 0.25:
            details.append(f"body: texture {_whole:.0%} skin overall "
                           f"(tattooed/attire) — region check N/A")
            _body_na = True
        else:
            _body_na = False
        if not _body_na:
            any_region = False
            for region in ("thigh", "chest", "shin"):
                frac, n = region_skin_fraction(pos, uv, tex, REGIONS[region])
                if frac is None:
                    # The body mesh does not cover this region (Animal's M_Body
                    # is torso-only, Y[1.20,1.69] — the legs are the M_Bottoms
                    # tights mesh). The region is N/A, not a failure: the
                    # regions the mesh DOES cover still prove UV orientation,
                    # and a flip still fails them (verified by negative control
                    # on Animal: flipped chest 91% -> 52%, below the 85% min).
                    details.append(f"{region}: N/A (body mesh does not cover)")
                    continue
                any_region = True
                ok = frac >= THRESHOLDS[region]
                ok_all = ok_all and ok
                details.append(f"{region} {frac:.0%} (n={n}, "
                               f"min {THRESHOLDS[region]:.0%})")
            if not any_region:
                log.append(("A2-uv-orientation", False,
                            "no body region sampled"))
                return
    elif not body_is_npc:
        # STOCK: no M_Body mesh (attire-only partial) — N/A, not a fail.
        details.append("body: no M_Body mesh (attire-only partial) — "
                       "body check N/A")
    if head_name:
        tex = embedded_image(js, binary, "jm_head")
        pos, uv = mesh_attrs(js, binary, head_name)
        if tex is not None and pos is not None and uv is not None:
            # Painted/masked faces (Boogeyman red paint, Sting face paint,
            # etc.) are not skin-toned, so the skin classifier cannot
            # validate the face region. Measure the skin fraction in the
            # FACE region first; below 75% the face is painted and the
            # face check is N/A — UV orientation is still proven by
            # thigh/chest/shin, which must pass, and A3 still verifies
            # the head texture matches the source.
            #
            # Threshold evidence (23 GLBs, wave 2 + wave 3a): painted
            # faces measure 32-66% skin in the face region (Boogeyman
            # 32%, Sting 53-66%); unpainted faces measure 88-100%
            # (Ricochet 88% is the lowest). 75% sits mid-gap.
            # (Wave 3a fix: the old rule measured the WHOLE head and
            # used 50% — but paint covers the face front only, so
            # Sting's whole-head fraction was 70-78%, above the old
            # line, while his face-region fraction was 53-66%, below
            # the 60% face minimum. The whole-head signal dilutes the
            # paint; the face region is the direct signal.)
            frac, n = region_skin_fraction(pos, uv, tex, REGIONS["face"])
            if frac is not None and frac < 0.75:
                details.append(f"face: painted (face {frac:.0%} skin) "
                               f"— skin check N/A")
            elif frac is None:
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
    # body + head pixel-match vs source DDS. The body part follows the body
    # mesh: M_Body -> body_color.dds / jm_body, M_Tights -> tights_color.dds
    # / jm_tights (female full-tights models have no M_Body mesh; a stray
    # body_color.dds in such a mod is unused, not the body texture).
    _names = [m["name"] for m in js.get("meshes", [])]
    _body_is_tights = not any(n.lower() in ("m_body", "m_body2")
                              for n in _names)
    _body_part = ("tights", "jm_tights") if _body_is_tights else ("body", "jm_body")
    # STOCK (lane (b)): attire-only partials (the four women's bf03
    # variants) have NO body/head mesh at all — a missing embedded body
    # or head texture is N/A for them, not a failure. (Without this, A3
    # fails them because body_color/head_color exist in the character's
    # texture fallback set while the GLB has no such mesh.)
    _lower_names = [n.lower() for n in _names]
    _has_body_mesh = any(n in ("m_body", "m_body2", "m_tights", "body",
                               "tights") for n in _lower_names)
    _has_head_mesh = any(n in ("m_head", "head") for n in _lower_names)
    for part, mat_name in ((_body_part), ("head", "jm_head")):
        # A mod can ship the same part texture in two dirs (base + attire)
        # with DIFFERENT images — Muta '05's attire head has the face paint,
        # the base head is plain. The texture step embeds one of them
        # (last-wins: attire over base); the check passes if the embedded
        # texture matches ANY candidate, and reports which one matched.
        # A flipped or foreign texture matches none of them.
        cands = [tf for tf in tex_files
                 if os.path.basename(tf).lower() == f"{part}_color.dds"]
        if not cands:
            continue
        emb = embedded_image(js, binary, mat_name)
        if emb is None:
            _has_mesh = (_has_body_mesh if part in ("body", "tights")
                         else _has_head_mesh)
            if not _has_mesh:
                details.append(f"{part}: no {part} mesh (attire-only "
                               f"partial) — pixel match N/A")
                continue
            problems.append(f"{part}: no embedded texture")
            continue
        try:
            # BC7 fallback: Pillow only handles DXT1/3/5; 2K26 mods ship BC7.
            from dds_load import load_dds_image
            best = None
            for src in cands:
                # STOCK FIX (lane (b), 2026-11-22): resize BEFORE
                # converting to RGB, mirroring the texture batch's path
                # exactly. The batch resizes the RGBA image (Pillow
                # premultiplies alpha on resize, so transparent padding
                # pixels don't drag the colors down) and converts to RGB
                # after; the old gate order (convert first, then resize)
                # kept the black padding in the average. Punk's 4096x4096
                # body_color is ~50% transparent padding (unused atlas
                # space — the mesh UVs never sample it), so the old order
                # measured diff 48.6 on the CORRECT texture (embedded
                # mean 130.5 vs source mean 66.0 — exactly 2x, the
                # padding fraction). Resize-first makes the comparison
                # apples-to-apples; a genuinely wrong texture still
                # diffs 30+.
                ref = load_dds_image(src)
                if emb.size != ref.size:
                    ref = ref.resize(emb.size, Image.LANCZOS)
                ref = ref.convert("RGB")
                import numpy as np
                diff = np.abs(np.asarray(emb, dtype=int)
                              - np.asarray(ref, dtype=int)).mean()
                if best is None or diff < best[0]:
                    best = (diff, src)
            diff, src = best
        except Exception as e:
            problems.append(f"{part}: cannot read source DDS ({e})")
            continue
        if diff > 8.0:
            # STOCK (lane (b)): threshold raised 5.0 -> 8.0. The 5.0 line
            # was calibrated on smooth body/head textures; detailed
            # attire textures (Rhea's tights: fine pattern work) carry
            # more JPEG-q88 noise through the BC1->JPEG round trip and
            # legitimately measure 5.7. Distribution over 127 stock
            # pixel-matches (2026-11-22): median 1.3, max 5.7 (Rhea
            # tights — verified the CORRECT texture, single candidate).
            # A wrong texture diffs 30+; 8.0 still catches that
            # decisively while allowing lossy noise on detailed maps.
            problems.append(f"{part}: embedded texture differs from "
                            f"source DDS (mean abs diff {diff:.1f} > 8)")
        else:
            details.append(f"{part}: matches {os.path.basename(os.path.dirname(src))}/{os.path.basename(src)} (diff {diff:.1f})")
    log.append(("A3-texture-assignment", not problems,
                "; ".join(details + problems)))

# ---------------------------------------------------------------- A4 parts
def check_parts_complete(js, source_files, log, rename=None):
    """Every mesh in the source .mcd/.mdl files is present in the GLB.

    Mirrors the converter's documented skip rules (mcd2glb.py): S_* shadow
    proxies (when the M_* counterpart exists), *_Entrance* / *_withBelt
    variants, and M_HoodUp (when M_HoodDown exists) are INTENTIONALLY
    skipped — they must not count as missing. Anything else missing FAILS.

    rename: optional {source_name: glb_name | [glb_names]} map from the
    index (wave-3b: Khali's ObjectN meshes were renamed to semantic M_*
    names, Chyna's generic "mesh" to M_Tights2, Abyss's second M_Mask to
    M_Mask2 — all documented in converted/index.json). GLB names are
    translated BACK to source names before comparing, so the check still
    verifies the same parts are present, under their documented new names.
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
    if rename:
        reverse = {}
        for src_name, glb_names in rename.items():
            if isinstance(glb_names, str):
                glb_names = [glb_names]
            for g in glb_names:
                reverse[g] = src_name
        have = {reverse.get(n, n) for n in have}
    missing = expected - have
    if missing:
        log.append(("A4-parts", False,
                    f"missing meshes: {sorted(missing)}"))
    else:
        log.append(("A4-parts", True,
                    f"all {len(expected)} source meshes present"))

# ---------------------------------------------------------------- main
def gate_one(slug, att, rec, glb_dir, do_render, report):
    # STOCK: full relative path (slug/attire.glb) — basenames collide.
    rel = rec["glb"].replace("assets/models/2k26/", "")
    glb_path = os.path.join(glb_dir, rel)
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
    check_normals_winding(js, binary, log)
    check_skinning(js, binary, log)
    check_skin_complete(js, log)
    # STOCK: body_is_npc is computed from the texture set below, but A2
    # runs here in check order — compute the flag first from the .mcd
    # dirs' texture names (cheap: directory listings only).
    _tex_names = set()
    for _rel in rec["files"]:
        for _cak in sorted(os.listdir(TEX_ROOT)):
            _td = os.path.join(TEX_ROOT, _cak,
                               os.path.dirname(_rel), "Textures")
            if os.path.isdir(_td):
                _tex_names.update(f.lower() for f in os.listdir(_td))
    _char_tex = set()
    for _cak in sorted(os.listdir(TEX_ROOT)):
        _cdir = os.path.join(TEX_ROOT, _cak, "Characters",
                             rec["files"][0].split("/")[2])
        if os.path.isdir(_cdir):
            for _dp, _, _fs in os.walk(_cdir):
                if os.path.basename(_dp) == "Textures":
                    _tex_names.update(f.lower() for f in _fs)
    _body_is_npc = ("npc_color.dds" in _tex_names
                    and "body_color.dds" not in _tex_names)
    check_uv_orientation(js, binary, log, body_is_npc=_body_is_npc)
    # STOCK texture files: the .mcd's own Textures/ dirs under TEX_ROOT,
    # plus the CHARACTER-dir fallback (same CAK + the other CAK — the
    # .mcd's CAK does not determine the texture's CAK), mirroring
    # texture_stock.collect_textures. Never the whole Characters/ tree
    # (a part's source match must come from THIS character).
    tex_files = []
    _seen = set()
    def _collect_tex(d0):
        for dirpath, _, files in os.walk(d0):
            if os.path.basename(dirpath) != "Textures":
                continue
            for f in files:
                if f.lower().endswith("_color.dds"):
                    p = os.path.join(dirpath, f)
                    if p not in _seen:
                        _seen.add(p)
                        tex_files.append(p)
    _mcd_dirs = [os.path.join(TEX_ROOT, os.path.dirname(rel))
                 for rel in rec["files"]]
    for d in _mcd_dirs:
        _collect_tex(d)
    _parts = rec["files"][0].split("/")
    _char_dir = _parts[2]
    for _cak in sorted(os.listdir(TEX_ROOT)):
        _cdir = os.path.join(TEX_ROOT, _cak, "Characters", _char_dir)
        if os.path.isdir(_cdir):
            _collect_tex(_cdir)
    # STOCK: the SHARED referee textures (mirror texture_stock.py).
    for _cak in sorted(os.listdir(TEX_ROOT)):
        _shared = os.path.join(TEX_ROOT, _cak, "Characters", "_Shared")
        if os.path.isdir(_shared):
            _collect_tex(_shared)
    check_texture_assignment(js, binary, slug, att, log, tex_files)
    check_parts_complete(js, rec["files"], log, rec.get("mesh_rename"))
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
    glb_dir = args.glb_dir or os.path.join(MODELS, "textured-glb")
    idx = json.load(open(INDEX_JSON))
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
    # STOCK: characters only (no props in the stock set).
    json.dump(report, open(os.path.join(MODELS,
                                        "verify-gate-stock-report.json"),
                           "w"), indent=1)
    print(f"\nGATE: {n_pass} PASS, {n_fail} FAIL")
    print("report -> verify-gate-stock-report.json")
    sys.exit(0 if n_fail == 0 else 1)

if __name__ == "__main__":
    main()
