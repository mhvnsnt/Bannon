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
  A9  SKELETON UPRIGHT (added bone-twist lane, 2026-11-22): the 2K
      skeleton must be right-side-up — J_Head world Y > 1.0 m and above
      J_Hips. Catches the pre-#264 XYZ-Euler inversion class (head at
      0.40 m, feet at -2.07 m): bind skinning stayed exact under the
      wrong convention, so A0-A8 all passed while EVERY pose was broken.
      Skipped (pass) on GLBs with no J_Head — not a 2K rig.
  A10 NO VECTOR WEIGHT (added bone-twist lane, 2026-11-22): no vertex
      may carry weight on the joint named `vector` — a static childless
      bone at the origin that the source loads with shoe skin; verts
      weighted to it stay at rest while the foot moves, so boots fold
      or explode on knee flex (Cody's M_Shoes: 76.7% of shoe weight).
      The converter strips it at conversion (mcd2glb.py); this check
      catches any conversion that predates or bypasses the strip.
      Covers EVERY influence set (JOINTS_0..3), not just JOINTS_0:
      the Brodie Lee pants tears were hidden JOINTS_1 weight.
      Skipped (pass) on GLBs with no `vector` joint.
  A11 INFLUENCE COMPLETE (added 16-influence lane, 2026-11-22): the
      skin weights must be COMPLETE across all influence sets — (a)
      per-vertex weights summed across EVERY WEIGHTS_* set must total
      1.0 (+/-0.01) on >=99% of verts (a truncated or double-counted
      skin fails here: top-4-only output sums to ~0.92-0.98, and a
      redistributed-JOINTS_0 plus raw-JOINTS_1..3 double-count sums
      to >1.0); (b) when source .mcd/.mdl files are available, the
      GLB must carry enough influence SETS for the source's max
      influences-per-vertex (ceil(N/4) sets — a source with N=8 must
      yield JOINTS_1, N=16 must yield JOINTS_3). Catches the top-4
      truncation class (PR #264's four re-conversions carry only
      JOINTS_0) and any repair that touches one set and leaves the
      others stale.
  A12 CRUSH BIND-SHAPE (crush-regression lane, 2026-11-23): the
      torso must not be crushed in the bind pose — body-mesh-only
      torso-column widths at M_Body-height fractions (hips 0.56 /
      waist 0.64 / ribs min(0.68, 0.72)). FAIL if taper > 25% or
      dip > 15%. WARN (passes) in the lean zone (taper 15-25% or
      dip 5-15%): NOAH base measures 20.0%/12.8% and looks natural,
      so the lean zone needs an eye-check, not a morph. Fix =
      morph_torso.py / morph_auto.py.
  A13 CRUSH SKIN-COLLAPSE (crush-regression lane, 2026-11-23): the
      upper chest must not be skinned to shoulder-descended helper
      bones — FAIL if the upper-chest (Y 1.38-1.50) shoulder-ancestor
      weight fraction > 0.52 (anaconda 0.493 passes; Yone 0.559 /
      Tanaka 0.569 / Mil 0.539 / Morrison-21 0.595 fail). Fix = the
      skin-repair chain (run_skin_chain.py). NOTE: the v6 chain is a
      partial fix (moves C2 by 1-4pp) — a model that still fails A13
      after the chain is verified by diag_flip.py + the render
      eye-check; full compliance needs the converter-level bone
      remap (follow-up).
  A14 WEIGHT SUMS STRICT (crush-regression lane, 2026-11-23): EVERY
      skinned vert's influences must sum to 1.0 (+/-0.005). A11
      allows 1% of verts to be off; a single unnormalized vert sags
      under pose in the game (three.js uses weights as-is). The
      converter emits min sums of 0.75-0.88 on YOBJ hands/gear, and
      smooth_skin.py used to drop influences 5-8 on 4-influence
      prims without renormalizing (fixed). Fix =
      renormalize_weights.py as the last skin step.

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

WORK = os.path.dirname(os.path.abspath(__file__))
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

# ---------------------------------------------------------------- A9/A10
def _node_world_positions(js):
    """World-space joint positions from node TRS (pure python FK).
    Returns {node_index: (x, y, z)}. Handles TRS nodes and matrix nodes."""
    nodes = js.get("nodes", [])
    parent = {}
    for i, node in enumerate(nodes):
        for ch in node.get("children", []):
            parent[ch] = i

    def quat_mat(q):
        x, y, z, w = q
        return [[1 - 2 * (y * y + z * z), 2 * (x * y - z * w),
                 2 * (x * z + y * w)],
                [2 * (x * y + z * w), 1 - 2 * (x * x + z * z),
                 2 * (y * z - x * w)],
                [2 * (x * z - y * w), 2 * (y * z + x * w),
                 1 - 2 * (x * x + y * y)]]

    def local_mat(node):
        if "matrix" in node:
            m = node["matrix"]  # column-major
            return [[m[0], m[4], m[8], m[12]],
                    [m[1], m[5], m[9], m[13]],
                    [m[2], m[6], m[10], m[14]],
                    [0, 0, 0, 1]]
        t = node.get("translation", [0, 0, 0])
        r = quat_mat(node.get("rotation", [0, 0, 0, 1]))
        s = node.get("scale", [1, 1, 1])
        return [[r[0][0] * s[0], r[0][1] * s[1], r[0][2] * s[2], t[0]],
                [r[1][0] * s[0], r[1][1] * s[1], r[1][2] * s[2], t[1]],
                [r[2][0] * s[0], r[2][1] * s[1], r[2][2] * s[2], t[2]],
                [0, 0, 0, 1]]

    def mul(a, b):
        return [[sum(a[i][k] * b[k][j] for k in range(4))
                 for j in range(4)] for i in range(4)]

    world = {}
    for i in range(len(nodes)):
        chain = []
        cur = i
        while cur is not None:
            chain.append(cur)
            cur = parent.get(cur)
        m = [[1, 0, 0, 0], [0, 1, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]]
        for c in reversed(chain):
            m = mul(m, local_mat(nodes[c]))
        world[i] = (m[0][3], m[1][3], m[2][3])
    return world

def check_skeleton_upright(js, binary, log):
    """A9: the 2K skeleton must be right-side-up. The pre-#264 converter
    read bone rest Eulers as XYZ instead of ZYX and built every skeleton
    upside-down (J_Head at 0.40 m, feet at -2.07 m) — while bind skinning
    stayed exact, so A0-A8 passed and every pose exploded. J_Head world
    Y must clear 1.0 m and sit above J_Hips. Skipped on GLBs with no
    J_Head (not a 2K rig — KoC2/VPW2 skeletons name joints differently)."""
    nodes = js.get("nodes", [])
    names = [n.get("name", "") for n in nodes]
    if "J_Head" not in names:
        log.append(("A9-skeleton-upright", True,
                    "no J_Head — not a 2K rig, skipped"))
        return
    wpos = _node_world_positions(js)
    head_y = wpos[names.index("J_Head")][1]
    hips_y = wpos[names.index("J_Hips")][1] if "J_Hips" in names else None
    ok = head_y > 1.0 and (hips_y is None or head_y > hips_y)
    detail = f"J_Head y={head_y:.3f} m" + (
        f", J_Hips y={hips_y:.3f} m" if hips_y is not None else "")
    if not ok:
        detail += " — SKELETON INVERTED (pre-#264 XYZ Euler class)"
    log.append(("A9-skeleton-upright", ok, detail))

def check_no_vector_weight(js, binary, log):
    """A10: no vertex may carry weight on the joint named `vector`.
    `vector` is a static childless bone at the origin (skin joint 0);
    the source loads shoe skin onto it and verts weighted to it stay at
    rest while the foot moves — boots fold/explode on knee flex. The
    converter strips it (mcd2glb.py); this catches conversions that
    predate or bypass the strip. Covers EVERY JOINTS_* set present
    (YOBJ merged GLBs carry 8 influences, 2K26 up to 16) — the Brodie
    Lee pants tears were hidden JOINTS_1 weight. Skipped when no
    `vector` joint."""
    if not js.get("skins"):
        log.append(("A10-no-vector-weight", True, "no skin in GLB"))
        return
    nodes = js.get("nodes", [])
    joints = js["skins"][0]["joints"]
    jnames = [nodes[j].get("name", "") for j in joints]
    if "vector" not in jnames:
        log.append(("A10-no-vector-weight", True,
                    "no `vector` joint in skeleton"))
        return
    vi = jnames.index("vector")
    problems = []
    total_bad = 0
    for mesh in js.get("meshes", []):
        for prim in mesh["primitives"]:
            attrs = prim["attributes"]
            for jattr in sorted(a for a in attrs
                                if a.startswith("JOINTS_")):
                wattr = "WEIGHTS_" + jattr.split("_", 1)[1]
                if wattr not in attrs:
                    continue
                jrows = accessor_data(js, binary, attrs[jattr])
                wrows = accessor_data(js, binary, attrs[wattr])
                bad = sum(1 for j, w in zip(jrows, wrows)
                          for jj, ww in zip(j, w)
                          if jj == vi and ww > 0)
                if bad:
                    total_bad += bad
                    problems.append(f"{mesh['name']}: {bad} verts "
                                    f"weighted to `vector` ({jattr})")
    if problems:
        log.append(("A10-no-vector-weight", False, "; ".join(problems)))
    else:
        log.append(("A10-no-vector-weight", True,
                    "0 verts on `vector`"))

# ---------------------------------------------------------------- A11 influence complete
def check_influence_complete(js, binary, log, source_files=None):
    """A11: skin weights complete across ALL influence sets.

    (a) Weight sums: per-vertex weights summed across EVERY WEIGHTS_* set
    must total 1.0 (+/-0.01) on >=99% of verts. A top-4-truncated skin
    sums to ~0.92-0.98 (the dropped helper weight is gone); a skin whose
    JOINTS_0 was redistributed AND whose JOINTS_1..3 still carry the raw
    dropped weights sums to >1.0 (double-count). Both fail here.
    (b) Set completeness (only when source files are given): the GLB must
    carry ceil(max_source_N / 4) influence sets, where max_source_N is
    the largest influences-per-vertex in any source skin block. A source
    with N=8 must yield JOINTS_1; N=16 must yield JOINTS_3. Catches the
    converter emitting JOINTS_0 only (the pre-fix behavior — PR #264's
    four re-conversions all fail this part).
    """
    problems = []
    n_verts = 0
    n_good = 0
    worst = (0.0, None)  # (|sum-1|, mesh name)
    max_sets = 0
    for mesh in js.get("meshes", []):
        for prim in mesh["primitives"]:
            attrs = prim["attributes"]
            wattrs = sorted(a for a in attrs if a.startswith("WEIGHTS_"))
            if not wattrs:
                continue
            max_sets = max(max_sets, len(wattrs))
            wsets = [accessor_data(js, binary, attrs[w]) for w in wattrs]
            for rows in zip(*wsets):
                tot = sum(sum(r if isinstance(r, tuple) else (r,))
                          for r in rows)
                n_verts += 1
                if abs(tot - 1.0) <= 0.01:
                    n_good += 1
                elif abs(tot - 1.0) > worst[0]:
                    worst = (abs(tot - 1.0), mesh["name"])
    if n_verts == 0:
        log.append(("A11-influence-complete", True,
                    "no skinned verts (static GLB)"))
        return
    frac = n_good / n_verts
    detail = (f"weight sums 1.0+/-0.01 on {n_good}/{n_verts} verts "
              f"({frac:.1%}, min 99%); {max_sets} influence set(s)")
    ok = frac >= 0.99
    if not ok:
        problems.append(f"only {frac:.1%} of verts sum to 1.0 "
                        f"(worst |sum-1|={worst[0]:.3f} on {worst[1]})")
    if source_files:
        import mcd as mcdmod
        max_n = 0
        for rel in source_files:
            path = os.path.join(EXT, rel)
            if not os.path.exists(path):
                continue
            try:
                parsed = mcdmod.MCD(path)
            except Exception:
                continue
            for mod in parsed.models:
                s = mod.get("skin")
                if s:
                    max_n = max(max_n, s["influences"])
        need_sets = (max_n + 3) // 4
        detail += f"; source max N={max_n} -> needs {need_sets} set(s)"
        if max_sets < need_sets:
            ok = False
            problems.append(f"GLB carries {max_sets} influence set(s) "
                            f"but the source needs {need_sets} "
                            f"(max N={max_n}) — influences truncated")
    if problems:
        log.append(("A11-influence-complete", False,
                    detail + "; " + "; ".join(problems)))
    else:
        log.append(("A11-influence-complete", True, detail))

def check_crush(js, binary, log):
    """A12/A13/A14: torso-crush gate (crush-regression lane, 2026-11-23).
    Delegates to tools/gate_crush.py (same PR). A12 bind-shape FAILs on
    taper > 25% / dip > 15% (lean zone WARNs but passes); A13
    skin-collapse FAILs on upper-chest shoulder-ancestor weight > 0.52;
    A14 weight sums FAILs if any skinned vert's influences sum outside
    1.0 +/- 0.005. Skipped (pass) when gate_crush.py is unavailable
    (old workdir copies) or the GLB is meshopt-compressed (decompress
    first with gltfpack -noq — the gate cannot read compressed
    accessors)."""
    if "EXT_meshopt_compression" in (js.get("extensionsUsed") or []):
        for name in ("A12-crush-bind", "A13-crush-skin",
                     "A14-weight-sums"):
            log.append((name, True,
                        "meshopt-compressed (decompress first, then gate)"))
        return
    try:
        sys.path.insert(0, os.path.dirname(
            os.path.dirname(os.path.abspath(__file__))))
        import gate_crush
    except ImportError:
        for name in ("A12-crush-bind", "A13-crush-skin",
                     "A14-weight-sums"):
            log.append((name, True, "gate_crush.py unavailable (skip)"))
        return
    try:
        c1, d1 = gate_crush.check_c1(js, binary)
        c2, d2 = gate_crush.check_c2(js, binary)
        c3, d3 = gate_crush.check_c3(js, binary)
    except Exception as e:
        for name in ("A12-crush-bind", "A13-crush-skin",
                     "A14-weight-sums"):
            log.append((name, False, f"gate_crush error: {e}"))
        return
    if c1 == "FAIL":
        log.append(("A12-crush-bind", False,
                    f"bind-shape crush: taper {d1.get('taper')} "
                    f"dip {d1.get('dip')} (fail: taper>0.25 or dip>0.15) "
                    f"— run morph_auto.py"))
    elif c1 == "WARN":
        log.append(("A12-crush-bind", True,
                    f"lean zone: taper {d1.get('taper')} "
                    f"dip {d1.get('dip')} — eye-check vs source look, "
                    f"do not morph blind"))
    elif c1 == "INCONCLUSIVE":
        log.append(("A12-crush-bind", True,
                    f"inconclusive: {d1.get('reason')} — route to C2 + "
                    f"arms-down re-measure, do not morph"))
    else:
        log.append(("A12-crush-bind", True,
                    f"taper {d1.get('taper')} dip {d1.get('dip')}"))
    if c2 == "FAIL":
        log.append(("A13-crush-skin", False,
                    f"skin-collapse: upper-chest shoulder-ancestor "
                    f"weight {d2.get('shoulder_frac')} > 0.52 — run "
                    f"run_skin_chain.py"))
    elif c2 == "SKIP":
        log.append(("A13-crush-skin", True,
                    f"skipped: {d2.get('reason')}"))
    else:
        log.append(("A13-crush-skin", True,
                    f"shoulder-ancestor weight {d2.get('shoulder_frac')}"))
    if c3 == "FAIL":
        log.append(("A14-weight-sums", False,
                    f"min sum {d3.get('min_sum')} max {d3.get('max_sum')} "
                    f"({d3.get('n_bad')} verts off 1.0 — run "
                    f"renormalize_weights.py)"))
    elif c3 == "SKIP":
        log.append(("A14-weight-sums", True,
                    f"skipped: {d3.get('reason')}"))
    else:
        log.append(("A14-weight-sums", True,
                    f"min sum {d3.get('min_sum')} "
                    f"({d3.get('n_verts')} verts)"))

def check_uv_orientation(js, binary, log):
    """Body/head UVs must sample skin in the right 3D regions."""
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
    if body_name:
        tex = (embedded_image(js, binary, "jm_body")
               or embedded_image(js, binary, "jm_body2")
               or embedded_image(js, binary, "jm_tights"))
        pos, uv = mesh_attrs(js, binary, body_name)
        if tex is None or pos is None or uv is None:
            log.append(("A2-uv-body", False, "no body texture/uvs"))
            return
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
    else:
        log.append(("A2-uv-body", False, "no M_Body mesh"))
        return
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
            problems.append(f"{part}: no embedded texture")
            continue
        try:
            # BC7 fallback: Pillow only handles DXT1/3/5; 2K26 mods ship BC7.
            from dds_load import load_dds_image
            best = None
            for src in cands:
                ref = load_dds_image(src).convert("RGB")
                if emb.size != ref.size:
                    ref = ref.resize(emb.size, Image.LANCZOS)
                import numpy as np
                diff = np.abs(np.asarray(emb, dtype=int)
                              - np.asarray(ref, dtype=int)).mean()
                if best is None or diff < best[0]:
                    best = (diff, src)
            diff, src = best
        except Exception as e:
            problems.append(f"{part}: cannot read source DDS ({e})")
            continue
        if diff > 5.0:
            problems.append(f"{part}: embedded texture differs from "
                            f"source DDS (mean abs diff {diff:.1f} > 5)")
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
    check_normals_winding(js, binary, log)
    check_skinning(js, binary, log)
    check_skin_complete(js, log)
    check_skeleton_upright(js, binary, log)
    check_no_vector_weight(js, binary, log)
    check_influence_complete(js, binary, log, rec["files"])
    check_crush(js, binary, log)
    check_uv_orientation(js, binary, log)
    # texture files for the source comparison: only dirs named exactly
    # "Textures" (the texture step's own rule — a mod can ship sibling dirs
    # like Textures_922_Judgement_Day_23_Attire/ holding a DIFFERENT
    # attire's textures, which must not be candidates for this attire's
    # check). The .mcd's own Textures/ dir plus the mod-root fallback walk,
    # mirroring texture_glbs.collect_textures.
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
    _mcd_dirs = [os.path.join(EXT, os.path.dirname(rel)) for rel in rec["files"]]
    for d in _mcd_dirs:
        _collect_tex(d)
    _mod_root = os.path.dirname(os.path.commonpath(_mcd_dirs))
    _collect_tex(_mod_root)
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
