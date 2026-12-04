#!/usr/bin/env python3
"""transfer_rig.py — AUTOMATED RIGGING PIPELINE (Bannon).

Rigs an unrigged GLB automatically from a reference rig. No hand-rigging,
no hand-weight-painting, ever. Three tiers (Mars's standing order: pre-made
parts first, real files, never a substitute):

  Tier 1 — TWIN transfer (this file, mode `twin`):
    The target mesh has a rigged twin of the SAME model (same geometry).
    The rig (skeleton + skin weights + inverse bind matrices) is copied
    from the twin onto the target by NEAREST-SURFACE transfer: each target
    vertex takes the weights of the nearest twin vertex in the aligned
    frame, with a normal-alignment check (kills cross-gap errors in
    folded regions). The twins are the same body in the same pose —
    measured median nearest-vertex distance 1.90 mm on Cain a1 — but the
    vertices do NOT coincide exactly (the auto-rig pipeline re-tessellated
    the mesh), so exact position matching does not apply. The affine map
    S1->S3 is found by span-matched permutation + sign trial and verified
    by bounds (must agree within 2 mm) before any transfer.
    THREE SPACES (verified 2026-11-20): the twin's mesh lives in
    normalized rig space S1, its skeleton in joint space S2 (meters), the
    target mesh in baked space S3 (meters) — and S2 differs from S3 by an
    axis permutation. So the skeleton is moved, not copied verbatim: the
    Armature root carries the S2->S3 matrix, the mesh node its inverse,
    joint locals stay verbatim, and IBM_new = IBM_old @ P_map^-1.
    (The first version copied joints + IBMs verbatim and the pose test
    caught it: torn torso, spiking hair, figure floating 0.9 m.)
    TWISTED TWINS (found 2026-11-21, Vain a2/a3): the twin's mesh can be
    ROTATED against its own skeleton (a2 ~13 deg, a3 ~45 deg about Y —
    Tripo source damage, proven by joint-vs-weighted-centroid distances
    of 200-670 mm vs 50-100 mm on clean twins). No axis permutation fits
    the spans, so solve_twin_map raises and the transfer falls back to
    solve_twin_map_general (PCA init + similarity ICP). Worse, M = J x IBM
    does NOT relate the mesh frame to the skeleton frame when twisted, so
    S2S3 = P_map @ M^-1 would rotate the skeleton off the target mesh by
    the twist angle. The transfer therefore ALSO fits S2S3 independently
    (Kabsch from joint positions to per-joint weighted centroids on the
    target) and uses whichever agrees: exact when the two rotations agree
    within 2 deg (clean twin), Kabsch otherwise (twisted twin, loud
    warning). IBMs use the general formula IBM_new = IBM_old @ M^-1 @
    S2S3^-1, which reduces to IBM_old @ P_map^-1 for clean twins.
  Tier 2 — UNIVERSAL-RIG transfer (this file, mode `universal`):
    No twin exists. The target gets the 2K26 UNIVERSAL RIG (175-joint core,
    Mars ~18:17: "2K has one perfect universal rig/skeleton that goes to
    every one of their models, and all our models should be rigged up to
    it"). IMPLEMENTED 2026-11-21 (Sting/Toxin lane) — design, verified
    from the reference data before a line was written:
      * The 2K skeleton is a TEMPLATE: Cody Rhodes' and Titus O'Neil's
        joint world positions are IDENTICAL (all 175 core joints), and
        J x IBM = identity for every joint of both files. Per-character
        proportions live in the MESH, not the skeleton.
      * So the skeleton + IBMs are copied VERBATIM from the reference
        (Cody Rhodes default_attire.glb, male) — no S2S3 move, no IBM
        re-expression. The 2K skeleton frame is Y-DOWN (180 deg about X
        vs the mesh — ROTATION_FRAME.md); moving it upright would break
        the FK convention every 2K clip relies on. The transfer only
        supplies WEIGHTS, by nearest-surface from the reference mesh
        (same KD-tree + normal-alignment matcher as twin mode, k=5).
      * Precondition checked, not assumed: the reference's rest skin map
        M = J x IBM must be identity for every joint (< 1e-3), else the
        verbatim copy is invalid and the transfer aborts.
      * Gates are looser than twin mode (different person, different
        body): abort on median > 50 mm or p90 > 200 mm (wrong pose or
        scale); warn on median > 25 mm, p90 > 100 mm, bad normals > 10%.
        The real gates are downstream: validate_universal.py (V1-V11
        donor-relative — absolute V10/V11 FAIL BY DESIGN on 2K files
        because the Y-down joints sit far from their weighted centroids;
        Cody himself measures 1.45 m on J_Head), the numpy pose test
        (weights move the right regions, compared against the donor
        under the identical pose), and look-checked renders.
    Canonical references: male = Cody Rhodes default_attire.glb, female =
    Alexa Bliss default attire (strip Hair_b*/Ct_sim_* chains — female
    stripping is NOT implemented; universal raises for --sex female).
    See ~/workspace/bannon-2k26-rig-mechanics/UNIVERSAL_RIG.md and
    phase3/ROTATION_FRAME.md.
  Tier 3 — UniRig (NOT re-implemented — reuse tools/unirig/batch_rerig.py):
    No twin AND no usable reference. The hosted UniRig space predicts a
    28-joint skeleton + weights from the mesh alone (~20-25 min/model).
    Use only when Tiers 1-2 cannot apply.

USAGE (twin):
    python transfer_rig.py twin <unrigged_plain.glb> <twin_plain.glb> \\
        <twin_orig.glb> <out.glb>
  Inputs must be PLAIN GLBs (decoded with gltfpack -vpf -vtf -vnf; the
  originals are meshopt+quantized and Blender/gltf-transform cannot read
  them correctly — see TOOL.md). <twin_orig.glb> is the ORIGINAL rigged
  twin (meshopt file): ONLY its joint-node JSON (full float precision)
  is copied verbatim into the output. The inverse bind matrices come
  from the PLAIN twin — the original's IBM accessor is meshopt-compressed
  and cannot be copied verbatim (doing so silently wrote a 0-byte IBM;
  fixed 2026-11-20).

USAGE (universal):
    python transfer_rig.py universal <unrigged_plain.glb> \\
        <reference_2k26.glb> <out.glb> [--sex male|female]

OUTPUT: a rigged GLB (plain, no compression — re-compress with gltfpack -c (meshopt, no quantization — -cc requantizes and re-expresses the IBMs; see compress_roundtrip.py)
if a smaller file is wanted; the engine loads plain GLBs natively).
Animations are NOT copied (the twin's baked clip is incidental Tripo export
baggage; Bannon plays clips from assets/moves/clips/).

FAILURE POLICY (Mars's rule): if a transfer fails, report WHY (mesh
mismatch? bone-count mismatch? weight-transfer failure?) and what would fix
it. Never quietly hand-fix weights. Exit non-zero with the reason.
"""
import json
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942


# ---------------------------------------------------------------- GLB I/O
def read_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == GLB_MAGIC, f'{path}: not a GLB'
    jlen, jtype = struct.unpack('<II', data[12:20])
    assert jtype == CHUNK_JSON
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blob = b''
    if off < len(data):
        blen, btype = struct.unpack('<II', data[off:off + 8])
        assert btype == CHUNK_BIN
        blob = data[off + 8:off + 8 + blen]
    return js, blob


def write_glb(path, js, blob):
    jb = json.dumps(js, separators=(',', ':')).encode('utf-8')
    jb += b' ' * ((4 - len(jb) % 4) % 4)
    blob = blob + b'\x00' * ((4 - len(blob) % 4) % 4)
    total = 12 + 8 + len(jb) + 8 + len(blob)
    with open(path, 'wb') as f:
        f.write(struct.pack('<III', GLB_MAGIC, 2, total))
        f.write(struct.pack('<II', len(jb), CHUNK_JSON))
        f.write(jb)
        f.write(struct.pack('<II', len(blob), CHUNK_BIN))
        f.write(blob)


def acc_data(js, blob, acc_idx, dtype, comps):
    """Read an accessor's raw array (plain GLB only — no meshopt/quant)."""
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = (bv.get('byteOffset', 0) + acc.get('byteOffset', 0))
    n = acc['count'] * comps
    return np.frombuffer(blob, dtype=dtype, count=n, offset=off).reshape(-1, comps).copy()


def acc_bytes(js, blob, acc_idx):
    """Raw bytes of an accessor's data (for verbatim copies, e.g. IBM).

    PLAIN GLBs only — a meshopt-compressed accessor's bufferView holds
    COMPRESSED bytes at a DECOMPRESSED byteOffset, so a naive slice reads
    past the end of the blob and Python silently returns a SHORT bytes
    object (this silently produced a 0-byte IBM on 2026-11-20). Raises
    instead of ever returning short data.
    """
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    if 'extensions' in bv and 'EXT_meshopt_compression' in bv['extensions']:
        raise ValueError(
            f"acc_bytes: bufferView {acc['bufferView']} is meshopt-compressed — "
            f"read it from a DECODED (plain) file, never verbatim from the original.")
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    n = bv['byteLength']
    if off + n > len(blob):
        raise ValueError(
            f'acc_bytes: accessor {acc_idx} reads [{off}:{off + n}] '
            f'but blob is only {len(blob)} bytes — refusing a short read.')
    return blob[off:off + n]


# ------------------------------------------------------- affine map (twin)
# THREE SPACES (verified 2026-11-20 — see TOOL.md for the full derivation):
#   S1 = normalized rig space (the twin's mesh POSITIONs; Tripo normalized
#        the mesh to a unit cube before rigging).
#   S2 = joint space (the twin's skeleton lives here, in meters; the twin's
#        rest skinning J x IBM maps S1 -> S2 — measured: uniform scale +
#        translation, NO axis swap).
#   S3 = baked space (the unrigged target's mesh POSITIONs, meters — the
#        space the game loads).
# The transfer needs two maps:
#   P_map: S1 -> S3 (for the nearest-surface weight lookup), and
#   S2->S3 = P_map @ M^-1, where M = J x IBM (to move the skeleton into S3).
# The skeleton must NOT be copied verbatim into S3: the joints live in S2,
# and S2 differs from S3 by an axis permutation (Tripo's export mirrored an
# axis between the rigged twin and the unrigged mesh). Copying joints
# verbatim puts the pivots ~90 deg off the mesh — the 2026-11-20 pose test
# caught it (torn torso, spiking hair, figure floating 0.9 m). The fix:
# the Armature root node carries the S2->S3 matrix, the mesh node carries
# its inverse (mesh stays in S3), joint locals stay verbatim, and the IBMs
# are re-expressed for S3: IBM_new = IBM_old @ P_map^-1.
import itertools


def _span_match_permutations():
    """All 6 axis correspondences (rig axis -> target axis)."""
    return list(itertools.permutations(range(3)))


def solve_twin_map(p_rig, p_tgt, sample=5000, seed=0):
    """Find the affine map P_map: S1 (rig/normalized) -> S3 (baked target).

    Tries the span-matching axis permutations x 8 sign flips on a random
    sample of the rig vertices, scoring each by the p90 nearest-surface
    distance to the target (p90, not median — a mirrored map hides in the
    median of a near-symmetric body but inflates the tail). Scale = median
    span ratio for the permutation; translation from the centers. Returns
    (P_map_4x4, info dict). Raises unless the best map's bounds agree
    within 2 mm AND its p90 nearest distance is under 20 mm.

    Sample is 5000: the right map scores ~0.1 mm and wrong maps score cm,
    so 5k points discriminate decisively at 1/4 the cost of 20k (the trial
    is the transfer's bottleneck on a loaded VM).
    """
    from scipy.spatial import cKDTree
    rng = np.random.default_rng(seed)
    n = len(p_rig)
    idx = rng.choice(n, size=min(sample, n), replace=False)
    ps = p_rig[idx].astype(np.float64)
    r_min, r_max = p_rig.min(0), p_rig.max(0)
    t_min, t_max = p_tgt.min(0), p_tgt.max(0)
    r_span, t_span = r_max - r_min, t_max - t_min
    r_c, t_c = (r_min + r_max) / 2.0, (t_min + t_max) / 2.0
    tree = cKDTree(p_tgt.astype(np.float64))
    print(f'  map-solve: tree built ({len(p_tgt)} pts), trying span-matching perms...', flush=True)
    best = None
    tried = 0
    for perm in _span_match_permutations():
        ratios = np.array([t_span[perm[a]] / r_span[a] for a in range(3)])
        s = float(np.median(ratios))
        if ratios.max() / ratios.min() > 1.05:
            continue  # not a uniform scale — wrong permutation
        for signs in itertools.product([1.0, -1.0], repeat=3):
            # translation from centers: off[perm[a]] = t_c - signs*s*r_c
            off = np.empty(3)
            for a in range(3):
                off[perm[a]] = t_c[perm[a]] - signs[a] * s * r_c[a]
            mapped = np.empty_like(ps)
            for a in range(3):
                mapped[:, perm[a]] = signs[a] * s * ps[:, a] + off[perm[a]]
            d, _ = tree.query(mapped, k=1)
            p90 = float(np.percentile(d, 90))
            med = float(np.median(d))
            tried += 1
            print(f'    perm={perm} signs={signs} scale={s:.4f} p90={p90 * 1000:.2f} mm', flush=True)
            if best is None or p90 < best[0]:
                best = (p90, med, perm, signs, s, off)
    print(f'  map-solve: tried {tried} sign/perm combos', flush=True)
    if best is None:
        raise ValueError('no axis permutation gives a uniform scale — '
                         'the twin is probably NOT the same model.')
    p90, med, perm, signs, s, off = best
    # full 4x4 map (column-vector convention: v_tgt = P_map @ v_rig)
    P = np.zeros((4, 4))
    for a in range(3):
        P[perm[a], a] = signs[a] * s
    P[:3, 3] = off
    P[3, 3] = 1.0
    # bounds verification on the FULL point sets
    corners = np.array([[x, y, z] for x in (r_min[0], r_max[0])
                        for y in (r_min[1], r_max[1])
                        for z in (r_min[2], r_max[2])])
    mapped_c = (P[:3, :3] @ corners.T).T + P[:3, 3]
    err = max(float(np.abs(mapped_c.min(0) - t_min).max()),
              float(np.abs(mapped_c.max(0) - t_max).max()))
    info = {'perm': perm, 'signs': signs, 'scale': s, 'offset': off.tolist(),
            'sample_median_m': med, 'sample_p90_m': p90, 'bounds_err_m': err}
    if err > 0.002:
        raise ValueError(
            f'affine map bounds mismatch: {err:.4f} m > 2 mm '
            f'(perm {perm} signs {signs} scale {s:.6f}). '
            f'The twin is probably NOT the same model — aborting, not guessing.')
    if p90 > 0.02:
        raise ValueError(
            f'best map p90 nearest distance {p90 * 1000:.1f} mm > 20 mm — '
            f'the twin is probably NOT the same model/pose; aborting.')
    info['method'] = 'perm'
    return P, info


def kabsch_similarity(src, dst, weights=None):
    """Umeyama similarity fit: proper rotation (det +1) + uniform scale +
    translation mapping src -> dst. src/dst: (n,3). Returns 4x4."""
    src = np.asarray(src, dtype=np.float64)
    dst = np.asarray(dst, dtype=np.float64)
    n = len(src)
    w = np.ones(n) if weights is None else np.asarray(weights, dtype=np.float64)
    w = w / w.sum()
    cs = (src * w[:, None]).sum(0)
    cd = (dst * w[:, None]).sum(0)
    X = src - cs
    Y = dst - cd
    H = (X * w[:, None]).T @ Y
    U, S, Vt = np.linalg.svd(H)
    d = np.sign(np.linalg.det(Vt.T @ U.T))
    D = np.diag([1.0, 1.0, d])
    R = Vt.T @ D @ U.T
    var = float((w * (X ** 2).sum(1)).sum())
    s = float((S * np.diag(D)).sum() / var)
    M = np.eye(4)
    M[:3, :3] = s * R
    M[:3, 3] = cd - s * R @ cs
    return M


def pca_axes(p):
    """Principal axes of a point set: (center, eigenvalues desc,
    eigenvectors as (3,3) with columns = axes desc)."""
    c = p.mean(0)
    vals, vecs = np.linalg.eigh(np.cov((p - c).T))
    order = np.argsort(vals)[::-1]
    return c, vals[order], vecs[:, order]


def rotation_angle_deg(R1, R2):
    """Angle (deg) between two rotation matrices."""
    R = R1.T @ R2
    c = (np.trace(R) - 1.0) / 2.0
    return float(np.degrees(np.arccos(np.clip(c, -1.0, 1.0))))


def solve_twin_map_general(p_rig, p_tgt, sample=3000, seed=0):
    """General S1->S3 map for TWISTED twins: the twin's mesh is rotated
    against its own skeleton (Vain a2 ~13 deg, a3 ~45 deg about Y — Tripo
    source damage, proven by joint-vs-weighted-centroid distances), so no
    axis permutation fits the spans and solve_twin_map raises. This aligns
    by PCA (principal axes correspond by eigenvalue order: height > width
    > depth) over the 8 sign variants, then refines with similarity ICP.
    Same gates as the permutation version: bounds < 2 mm, sample p90
    < 20 mm, median < 5 mm. Returns (P_map, info) with method='general'.
    """
    from scipy.spatial import cKDTree
    rng = np.random.default_rng(seed)
    p_rig = p_rig.astype(np.float64)
    p_tgt = p_tgt.astype(np.float64)
    cr, vr, Er = pca_axes(p_rig)
    ct, vt, Et = pca_axes(p_tgt)
    ratio = np.sqrt(vt / vr)
    if ratio.max() / ratio.min() > 1.25:
        raise ValueError(
            f'PCA eigenvalue ratios disagree ({np.round(ratio, 3)}) — '
            f'the twin is probably NOT the same model.')
    s0 = float(np.median(ratio))
    tree = cKDTree(p_tgt)
    idx = rng.choice(len(p_rig), size=min(1000, len(p_rig)), replace=False)
    ps = p_rig[idx]
    best = None
    for signs in itertools.product([1.0, -1.0], repeat=3):
        R = Et @ np.diag(signs) @ Er.T
        if np.linalg.det(R) < 0:
            continue  # reflection — not a physical map
        t = ct - s0 * R @ cr
        mapped = (s0 * R @ ps.T).T + t
        d, _ = tree.query(mapped, k=1)
        p90 = float(np.percentile(d, 90))
        if best is None or p90 < best[0]:
            best = (p90, R, t)
    if best is None:
        raise ValueError('PCA init found no proper rotation — aborting.')
    p90_0, R0, t0 = best
    print(f'  general map: PCA init p90={p90_0 * 1000:.2f} mm scale={s0:.4f}', flush=True)
    P = np.eye(4)
    P[:3, :3] = s0 * R0
    P[:3, 3] = t0
    # ICP refine: similarity Kabsch on a sample, up to 15 iterations
    idx = rng.choice(len(p_rig), size=min(sample, len(p_rig)), replace=False)
    ps = p_rig[idx]
    prev_rms = None
    for it in range(15):
        mapped = (P[:3, :3] @ ps.T).T + P[:3, 3]
        d, nn = tree.query(mapped, k=1)
        rms = float(np.sqrt((d ** 2).mean()))
        K = kabsch_similarity(mapped, p_tgt[nn])
        P = K @ P
        print(f'  general map: ICP iter {it} rms={rms * 1000:.3f} mm', flush=True)
        if prev_rms is not None and abs(prev_rms - rms) < 1e-6:
            break
        prev_rms = rms
    # verify on a FRESH sample + full bounds. Bounds use the MAPPED MESH
    # POINTS (min/max over all mapped twin verts), NOT the bbox corners:
    # under a general rotation the twisted mesh's AABB corners are not mesh
    # points (the rotation inflates the AABB), so mapping the corners gives
    # a bogus 174 mm error on a mesh that ICP aligned to 0.03 mm RMS.
    idx = rng.choice(len(p_rig), size=min(5000, len(p_rig)), replace=False)
    ps = p_rig[idx]
    mapped = (P[:3, :3] @ ps.T).T + P[:3, 3]
    d, _ = tree.query(mapped, k=1)
    med, p90 = float(np.median(d)), float(np.percentile(d, 90))
    t_min, t_max = p_tgt.min(0), p_tgt.max(0)
    mapped_full = (P[:3, :3] @ p_rig.T).T + P[:3, 3]
    err = max(float(np.abs(mapped_full.min(0) - t_min).max()),
              float(np.abs(mapped_full.max(0) - t_max).max()))
    print(f'  general map: verify median={med * 1000:.2f} mm p90={p90 * 1000:.2f} mm '
          f'bounds_err={err * 1000:.2f} mm', flush=True)
    s = float(np.linalg.norm(P[:3, 0]))
    info = {'method': 'general', 'perm': None, 'signs': None, 'scale': s,
            'offset': P[:3, 3].tolist(), 'sample_median_m': med,
            'sample_p90_m': p90, 'bounds_err_m': err}
    if err > 0.002:
        raise ValueError(f'general map bounds mismatch: {err:.4f} m > 2 mm — aborting.')
    if p90 > 0.02:
        raise ValueError(f'general map p90 {p90 * 1000:.1f} mm > 20 mm — aborting.')
    if med > 0.005:
        raise ValueError(f'general map median {med * 1000:.1f} mm > 5 mm — aborting.')
    return P, info


def fit_skeleton_map(joint_pos_S2, centroids_S3, min_verts=1000):
    """Independent S2->S3 skeleton fit (for TWISTED twins): similarity
    Kabsch from the twin's joint positions (S2) to the per-joint weighted
    centroids on the target mesh (S3). joint_pos_S2 / centroids_S3 are
    dicts name -> (3,) + counts; joints with < min_verts weighted verts
    are excluded (noisy centroids). Returns (S2S3, used_names)."""
    names = [k for k in centroids_S3
             if centroids_S3[k][1] >= min_verts and k in joint_pos_S2]
    if len(names) < 8:
        raise ValueError(f'only {len(names)} joints usable for the skeleton fit — aborting.')
    src = np.stack([joint_pos_S2[k] for k in names])
    dst = np.stack([centroids_S3[k][0] for k in names])
    wts = np.array([centroids_S3[k][1] for k in names], dtype=np.float64)
    return kabsch_similarity(src, dst, weights=np.sqrt(wts)), names


def map_rig_to_world(p_rig, P):
    return (P[:3, :3] @ p_rig.T).T + P[:3, 3]


def map_normals_rig_to_world(n_rig, P):
    # normals go through the linear part only (orthogonal-ish: permutation
    # x uniform scale — direction preserved, renormalize to be safe)
    out = (P[:3, :3] @ n_rig.T).T
    return out / np.linalg.norm(out, axis=1, keepdims=True)


# ------------------------------------------------------------ mat4 helpers
def trs_matrix(node):
    """glTF node TRS (or matrix) -> 4x4 numpy matrix."""
    if 'matrix' in node:
        # glTF node matrices are column-major
        return np.array(node['matrix'], dtype=np.float64).reshape(4, 4).T
    t = np.array(node.get('translation', [0, 0, 0]), dtype=np.float64)
    x, y, z, w = node.get('rotation', [0, 0, 0, 1])
    R = np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                  [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                  [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
    s = np.array(node.get('scale', [1, 1, 1]), dtype=np.float64)
    M = np.eye(4)
    M[:3, :3] = R * s
    M[:3, 3] = t
    return M


def joint_world_matrices(js):
    """node index -> world 4x4 (full TRS chains from the scene roots)."""
    nodes = js['nodes']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    W = {}
    for i in range(len(nodes)):
        chain = []
        cur = i
        while cur is not None:
            chain.append(cur)
            cur = parent.get(cur)
        M = np.eye(4)
        for c in reversed(chain):
            M = M @ trs_matrix(nodes[c])
        W[i] = M
    return W


def read_ibm(js, blob):
    """Skin IBMs as (n,4,4) standard-orientation matrices (glTF MAT4
    accessors are COLUMN-major — transpose on read)."""
    acc = js['accessors'][js['skins'][0]['inverseBindMatrices']]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    raw = np.frombuffer(blob, dtype=np.float32, count=acc['count'] * 16,
                        offset=off).reshape(-1, 4, 4)
    return raw.transpose(0, 2, 1).copy()


def encode_ibm(mats):
    """(n,4,4) standard-orientation matrices -> glTF column-major bytes."""
    return mats.transpose(0, 2, 1).astype(np.float32).tobytes()


def flatten_colmajor(M):
    """4x4 matrix -> 16 floats in glTF column-major order (node 'matrix')."""
    return [float(v) for v in M.T.reshape(-1)]


def rest_skin_map(js, blob):
    """M = J x IBM (the S1->S2 map), measured from the twin's own data.
    Must be IDENTICAL for every joint (it is a property of the skin, not
    of any one joint) — verified, then joint 0's M is returned."""
    W = joint_world_matrices(js)
    IBM = read_ibm(js, blob)
    joints = js['skins'][0]['joints']
    Ms = np.stack([W[j] @ IBM[k] for k, j in enumerate(joints)])
    spread = float(np.abs(Ms - Ms[0]).max())
    if spread > 1e-3:
        raise ValueError(
            f'rest skin map JxIBM differs across joints by {spread:.4f} — '
            f'the twin skin is inconsistent; aborting, not guessing.')
    return Ms[0]


# ------------------------------------------------------------ grid matcher
def pack_keys(p, grid):
    q = np.round(p / grid).astype(np.int64) + 32768
    return q[:, 0] | (q[:, 1] << 16) | (q[:, 2] << 32)


def match_nearest_surface(p_tgt, n_tgt, p_ref, n_ref, k=5):
    """Nearest-surface weight transfer: for each target vertex, find the
    nearest reference vertices (KD-tree, k candidates) and pick the one
    whose NORMAL best aligns with the target's normal. Cross-gap errors
    (inner arm vs torso, fingers vs palm) have opposing normals, so the
    normal check kills them. Returns (ref_index, distance, normal_dot).
    Requires scipy (cKDTree)."""
    from scipy.spatial import cKDTree
    tree = cKDTree(p_ref.astype(np.float64))
    n = len(p_tgt)
    ref_idx = np.empty(n, dtype=np.int64)
    dist = np.empty(n, dtype=np.float64)
    ndot = np.empty(n, dtype=np.float64)
    for i in range(0, n, 100000):
        chunk = p_tgt[i:i + 100000].astype(np.float64)
        d, idx = tree.query(chunk, k=k)
        if k == 1:
            d = d[:, None]
            idx = idx[:, None]
        # normal alignment per candidate
        cn = n_ref[idx]  # (chunk, k, 3)
        tn = n_tgt[i:i + 100000][:, None, :]
        dots = (cn * tn).sum(-1)  # (chunk, k)
        best = dots.argmax(1)
        rows = np.arange(len(chunk))
        ref_idx[i:i + 100000] = idx[rows, best]
        dist[i:i + 100000] = d[rows, best]
        ndot[i:i + 100000] = dots[rows, best]
    return ref_idx, dist, ndot


# -------------------------------------------------------------- twin mode
def twin_transfer(unrigged_plain, twin_plain, twin_orig, out_path):
    ju, bu = read_glb(unrigged_plain)
    jr, br = read_glb(twin_plain)
    jo, bo = read_glb(twin_orig)
    mu = ju['meshes'][0]['primitives'][0]
    mr = jr['meshes'][0]['primitives'][0]
    p_tgt = acc_data(ju, bu, mu['attributes']['POSITION'], np.float32, 3)
    p_rig = acc_data(jr, br, mr['attributes']['POSITION'], np.float32, 3)
    print(f'target verts={len(p_tgt)} twin verts={len(p_rig)}')
    print(f'target bounds min {np.round(p_tgt.min(0), 4)} max {np.round(p_tgt.max(0), 4)}')
    print(f'twin bounds   min {np.round(p_rig.min(0), 4)} max {np.round(p_rig.max(0), 4)}')

    try:
        P_map, minfo = solve_twin_map(p_rig, p_tgt)
    except ValueError as e:
        print(f'permutation map failed ({e}); trying the general PCA+ICP map '
              f'(twisted twin?)...')
        P_map, minfo = solve_twin_map_general(p_rig, p_tgt)
    if minfo['method'] == 'perm':
        print(f"affine map S1->S3: perm={minfo['perm']} signs={minfo['signs']} "
              f"scale={minfo['scale']:.6f} bounds_err={minfo['bounds_err_m']:.6f} m "
              f"sample median={minfo['sample_median_m'] * 1000:.2f} mm "
              f"p90={minfo['sample_p90_m'] * 1000:.2f} mm")
    else:
        print(f"affine map S1->S3 [GENERAL PCA+ICP]: scale={minfo['scale']:.6f} "
              f"bounds_err={minfo['bounds_err_m']:.6f} m "
              f"sample median={minfo['sample_median_m'] * 1000:.2f} mm "
              f"p90={minfo['sample_p90_m'] * 1000:.2f} mm")
    p_rig_world = map_rig_to_world(p_rig, P_map)
    # twin bbox center in S1 (needed later for the twisted-twin S2S3 fit;
    # p_rig is deleted below for memory)
    twin_bbox_c = (p_rig.min(0) + p_rig.max(0)) / 2.0
    # normals go through the linear part only (permutation x uniform scale)
    n_tgt = acc_data(ju, bu, mu['attributes']['NORMAL'], np.float32, 3)
    n_rig = acc_data(jr, br, mr['attributes']['NORMAL'], np.float32, 3)
    n_rig_world = map_normals_rig_to_world(n_rig, P_map)
    del p_rig, n_rig

    ref_idx, dist, ndot = match_nearest_surface(p_tgt, n_tgt, p_rig_world,
                                                n_rig_world, k=5)
    med, p90, mx = np.median(dist), np.percentile(dist, 90), dist.max()
    bad_normal = int((ndot < 0.5).sum())
    print(f'nearest-surface transfer: median dist {med * 1000:.2f} mm, '
          f'p90 {p90 * 1000:.2f} mm, max {mx * 1000:.2f} mm; '
          f'verts with poor normal alignment (<0.5): {bad_normal}/{len(p_tgt)}')
    if med > 0.005:
        raise ValueError(
            f'median nearest-surface distance {med * 1000:.1f} mm > 5 mm — '
            f'the twin is NOT the same model/pose; aborting, not guessing.')
    if p90 > 0.02:
        print(f'WARNING: p90 distance {p90 * 1000:.1f} mm > 20 mm — '
              f'some regions differ; check the pose-test render closely.')

    # transfer weights (twin JOINTS_0/WEIGHTS_0 are UBYTE VEC4)
    joints = acc_data(jr, br, mr['attributes']['JOINTS_0'], np.uint8, 4)
    weights = acc_data(jr, br, mr['attributes']['WEIGHTS_0'], np.uint8, 4)
    new_joints = joints[ref_idx]
    new_weights = weights[ref_idx]
    wsum = new_weights.astype(np.int32).sum(1)
    print(f'transferred weights: row sums min={wsum.min()} max={wsum.max()} '
          f'(expect 255); max joint index={new_joints.max()}')
    if wsum.min() < 250 or wsum.max() > 255:
        raise ValueError(f'bad transferred weight sums: min {wsum.min()} max {wsum.max()}')

    # ---- build output: base = plain unrigged file; add rig from ORIGINAL twin
    n_joints = len(jo['skins'][0]['joints'])
    if int(new_joints.max()) >= n_joints:
        raise ValueError(f'joint index {new_joints.max()} >= skin joints {n_joints}')
    # ---- skeleton space fix (see the THREE SPACES note above) ----
    # M = J x IBM measured from the plain twin (S1->S2). For a CLEAN twin
    # the skeleton map is S2S3 = P_map @ M^-1 and the IBMs re-express as
    # IBM_old @ P_map^-1. For a TWISTED twin (mesh rotated vs its own
    # skeleton) M does NOT relate the mesh frame to the skeleton frame, so
    # S2S3 = P_map @ M^-1 would rotate the skeleton off the target mesh by
    # the twist angle. Instead fit S2S3 independently from the joint
    # positions (S2) to the per-joint weighted centroids on the target (S3)
    # and use the GENERAL IBM formula IBM_new = IBM_old @ M^-1 @ S2S3^-1
    # (which reduces to IBM_old @ P_map^-1 when S2S3 = P_map @ M^-1).
    # The two S2S3 candidates are compared: if their rotations agree within
    # 2 deg the twin is clean and the exact map is used; otherwise the twin
    # is twisted and the Kabsch fit is used (with a loud warning).
    M = rest_skin_map(jr, br)
    print(f'rest skin map M (JxIBM): scale={np.diag(M[:3, :3])} '
          f'trans={np.round(M[:3, 3], 4)} offdiag_max='
          f'{np.abs(M[:3, :3] - np.diag(np.diag(M[:3, :3]))).max():.6f}')
    S2S3_exact = P_map @ np.linalg.inv(M)
    # per-joint weighted centroids on the TARGET (transferred weights)
    W_twin = joint_world_matrices(jr)
    joints_twin = jr['skins'][0]['joints']
    joint_pos_S2 = {jr['nodes'][j].get('name'): W_twin[j][:3, 3]
                    for j in joints_twin}
    names_twin = [jr['nodes'][j].get('name') for j in joints_twin]
    p_tgt64 = p_tgt.astype(np.float64)
    centroids_S3 = {}
    for k, nm in enumerate(names_twin):
        m = (new_joints == k) & (new_weights > 0)
        rows = np.where(m.any(axis=1))[0]
        if len(rows):
            centroids_S3[nm] = (p_tgt64[rows].mean(0), len(rows))
    S2S3_kabsch_raw, kab_names = fit_skeleton_map(joint_pos_S2, centroids_S3)
    # HYBRID Kabsch S2S3: the raw Kabsch rotation is good (0.35 deg error
    # on clean a1) but its scale (+3.6%) and translation (30 mm) carry the
    # systematic segment-centroid bias. So take ONLY the rotation from
    # Kabsch; the scale is exact (s_p/s_m — the twist corrupts rotation,
    # not scale) and the translation comes from the bounding-box centers
    # (twin skinned-mesh bbox center in S2 -> target bbox center in S3 —
    # 1.8 mm error on clean a1, vs 34 mm from torso centroids).
    s_kb = float(np.linalg.norm(S2S3_kabsch_raw[:3, 0]))
    R_kb = S2S3_kabsch_raw[:3, :3] / s_kb
    s_p = float(np.linalg.norm(P_map[:3, 0]))
    s_m = float(np.linalg.norm(M[:3, 0]))
    s_hy = s_p / s_m
    C2 = (M[:3, :3] @ twin_bbox_c) + M[:3, 3]
    C3 = (p_tgt64.min(0) + p_tgt64.max(0)) / 2.0
    t_hy = C3 - s_hy * R_kb @ C2
    S2S3_kabsch = np.eye(4)
    S2S3_kabsch[:3, :3] = s_hy * R_kb
    S2S3_kabsch[:3, 3] = t_hy
    s_ex = float(np.linalg.norm(S2S3_exact[:3, 0]))
    R_ex = S2S3_exact[:3, :3] / s_ex
    twist_deg = rotation_angle_deg(R_ex, R_kb)
    if twist_deg < 2.0:
        S2S3, s2s3_method = S2S3_exact, 'exact'
        print(f'skeleton fit agrees with exact map (twist {twist_deg:.2f} deg '
              f'< 2 deg): twin is CLEAN, using exact S2S3')
    else:
        S2S3, s2s3_method = S2S3_kabsch, 'kabsch'
        print(f'TWISTED TWIN: exact-vs-Kabsch skeleton rotation differs by '
              f'{twist_deg:.1f} deg — the twin mesh is rotated against its '
              f'own skeleton. Using the independent hybrid S2S3 fit '
              f'(Kabsch rotation from {len(kab_names)} joints, scale '
              f'{s_hy:.4f} = s_p/s_m, bbox-center translation)')
    print(f'skeleton map S2->S3 (root matrix):\n{np.round(S2S3, 4).tolist()}')
    ibm_old = read_ibm(jr, br)
    ibm_new = ibm_old @ np.linalg.inv(M) @ np.linalg.inv(S2S3)
    ibm_bytes = encode_ibm(ibm_new)
    assert len(ibm_bytes) == n_joints * 64, (
        f'IBM bytes {len(ibm_bytes)} != {n_joints} joints * 64')
    blob = bytearray(bu)
    base_off = len(blob)

    def append(data):
        nonlocal blob
        while len(blob) % 4:
            blob.append(0)
        off = len(blob)
        blob += data
        return off

    j_off = append(new_joints.astype(np.uint8).tobytes())
    w_off = append(new_weights.astype(np.uint8).tobytes())
    ibm_off = append(ibm_bytes)

    n_bv = len(ju['bufferViews'])
    n_acc = len(ju['accessors'])
    ju['bufferViews'] += [
        {'buffer': 0, 'byteOffset': j_off, 'byteLength': int(new_joints.nbytes)},
        {'buffer': 0, 'byteOffset': w_off, 'byteLength': int(new_weights.nbytes)},
        {'buffer': 0, 'byteOffset': ibm_off, 'byteLength': len(ibm_bytes)},
    ]
    ju['accessors'] += [
        {'bufferView': n_bv, 'componentType': 5121, 'count': int(len(new_joints)),
         'type': 'VEC4', 'max': [int(new_joints.max())] * 4, 'min': [0, 0, 0, 0]},
        {'bufferView': n_bv + 1, 'componentType': 5121, 'count': int(len(new_weights)),
         'type': 'VEC4', 'normalized': True},
        {'bufferView': n_bv + 2, 'componentType': 5126, 'count': n_joints, 'type': 'MAT4'},
    ]
    mu['attributes']['JOINTS_0'] = n_acc
    mu['attributes']['WEIGHTS_0'] = n_acc + 1
    ju['buffers'][0]['byteLength'] = len(blob)

    # nodes: [0] mesh node (plain unrigged, + skin) then the twin's joint
    # nodes verbatim from the ORIGINAL file, then the Armature root.
    orig_nodes = jo['nodes']
    orig_joints = jo['skins'][0]['joints']
    # joint nodes are all nodes except the mesh node and the armature root
    mesh_node_idx = next(i for i, n in enumerate(orig_nodes) if 'mesh' in n)
    root_idx = next(i for i, n in enumerate(orig_nodes)
                    if 'mesh' not in n and i not in orig_joints)
    joint_nodes = [i for i in range(len(orig_nodes)) if i != mesh_node_idx and i != root_idx]
    assert sorted(joint_nodes) == sorted(orig_joints), 'joint node set != skin joints'
    remap = {old: 1 + k for k, old in enumerate(sorted(joint_nodes))}
    new_nodes = [dict(ju['nodes'][0])]
    new_nodes[0]['skin'] = 0
    if 'name' not in new_nodes[0]:
        new_nodes[0]['name'] = orig_nodes[mesh_node_idx].get('name', 'mesh')
    # mesh node carries the INVERSE skeleton map: its world matrix is
    # S2S3 @ inv(S2S3) = I, so the mesh stays in baked space S3 while the
    # joints (children of the root, no matrix of their own) move to S3.
    for key in ('translation', 'rotation', 'scale'):
        new_nodes[0].pop(key, None)
    new_nodes[0]['matrix'] = flatten_colmajor(np.linalg.inv(S2S3))
    for old in sorted(joint_nodes):
        node = json.loads(json.dumps(orig_nodes[old]))  # deep copy
        if 'children' in node:
            node['children'] = [remap[c] for c in node['children']]
        new_nodes.append(node)
    root_new = 1 + len(joint_nodes)
    root_node = json.loads(json.dumps(orig_nodes[root_idx]))
    root_node['children'] = [0 if c == mesh_node_idx else remap[c]
                             for c in orig_nodes[root_idx].get('children', [])]
    # Armature root carries the S2->S3 matrix: every joint's world matrix
    # is left-multiplied into baked space. (Joint locals stay verbatim.)
    for key in ('translation', 'rotation', 'scale'):
        root_node.pop(key, None)
    root_node['matrix'] = flatten_colmajor(S2S3)
    new_nodes.append(root_node)
    ju['nodes'] = new_nodes
    ju['skins'] = [{'name': jo['skins'][0].get('name', 'Armature'),
                    'inverseBindMatrices': n_acc + 2,
                    'joints': [remap[j] for j in orig_joints]}]
    ju['scenes'] = [{'name': 'Scene', 'nodes': [root_new]}]
    ju['scene'] = 0
    ju.pop('animations', None)
    write_glb(out_path, ju, bytes(blob))
    print(f'WROTE {out_path} ({len(blob) / 1048576:.1f} MB): '
          f'{len(new_nodes)} nodes, {n_joints} joints, {len(p_tgt)} verts')
    # map sidecar: the validator + skin test reuse the solved map instead of
    # re-running the ~8 min permutation trial (same inputs => same map)
    with open(out_path + '.map.json', 'w') as f:
        json.dump({'P_map': P_map.tolist(), 'method': minfo['method'],
                   'perm': list(minfo['perm']) if minfo['perm'] else None,
                   'signs': list(minfo['signs']) if minfo['signs'] else None,
                   'scale': minfo['scale'],
                   'offset': minfo['offset'],
                   'bounds_err_m': minfo['bounds_err_m'],
                   'twist_deg': twist_deg, 's2s3_method': s2s3_method,
                   'S2S3': S2S3.tolist()}, f, indent=1)
    return {'verts': int(len(p_tgt)), 'joints': n_joints,
            'median_dist_mm': float(med * 1000), 'p90_dist_mm': float(p90 * 1000),
            'max_dist_mm': float(mx * 1000), 'bad_normal': bad_normal,
            'map_method': minfo['method'],
            'map_perm': minfo['perm'], 'map_signs': minfo['signs'],
            'map_scale': minfo['scale'], 'map_err_m': minfo['bounds_err_m'],
            'twist_deg': twist_deg, 's2s3_method': s2s3_method,
            's2s3': S2S3.tolist()}


# ---------------------------------------------------------- universal mode
_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}


def acc_typed(js, blob, acc_idx):
    """Read an accessor with its OWN component type (no assumption)."""
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    dt = _COMP_DTYPES[acc['componentType']]
    n = acc['count'] * _COMP_N[acc['type']]
    return np.frombuffer(blob, dtype=dt, count=n, offset=off).reshape(
        -1, _COMP_N[acc['type']]).copy()


def iter_prims(js):
    """Yield (mesh_index, mesh_name, prim_index, primitive) for every primitive."""
    for mi, m in enumerate(js.get('meshes', [])):
        for pi, p in enumerate(m['primitives']):
            yield mi, m.get('name', f'mesh{mi}'), pi, p


def universal_transfer(unrigged_plain, reference_glb, out_path, sex='male'):
    """Tier-2 universal transfer (implemented 2026-11-21, Sting lane).

    Design (verified from the reference data, see the module docstring):
    the 2K skeleton is a template shared by every character (Cody ==
    Titus joint worlds exactly; J x IBM = identity for every joint), so
    the skeleton + IBMs copy VERBATIM from the reference and only the
    WEIGHTS transfer, by nearest-surface (KD-tree + normal alignment,
    k=5) from the reference mesh to the target mesh. Multi-mesh /
    multi-primitive aware (unlike twin mode's single-primitive path).
    The target's mesh data is untouched (same accessors/bufferViews).
    """
    if sex != 'male':
        raise NotImplementedError(
            'universal female: the Alexa Bliss reference carries Hair_b*/'
            'Ct_sim_* chains that must be stripped (and their weights '
            'reassigned) before the core can copy — not implemented. '
            'Strip the reference to the 175-joint core first.')
    ju, bu = read_glb(unrigged_plain)
    jr, br = read_glb(reference_glb)
    if ju.get('skins'):
        raise ValueError(f'{unrigged_plain}: already has a skin — refusing '
                         f'to re-rig a rigged file.')
    if not jr.get('skins'):
        raise ValueError(f'{reference_glb}: reference has no skin.')
    ref_skin = jr['skins'][0]
    ref_joints = list(ref_skin['joints'])
    n_joints = len(ref_joints)
    ref_names = [jr['nodes'][j].get('name') for j in ref_joints]
    print(f'reference {reference_glb}: {n_joints} joints '
          f'(first={ref_names[0]} last={ref_names[-1]})')

    # ---- precondition: rest skin map M = J x IBM is IDENTITY for every
    # joint. Only then is a verbatim skeleton+IBM copy valid (rest pose
    # stays identity whatever the target mesh is). rest_skin_map also
    # verifies M is identical across joints.
    M = rest_skin_map(jr, br)
    dev = float(np.abs(M - np.eye(4)).max())
    print(f'reference rest skin map JxIBM: max |M - I| = {dev:.6f}')
    if dev > 1e-3:
        raise ValueError(
            f'reference rest skin map is NOT identity (max dev {dev:.6f}) — '
            f'the skeleton frame differs from the mesh frame, so a verbatim '
            f'copy would be wrong. Universal mode only applies to 2K '
            f'references whose JxIBM is identity; aborting, not guessing.')

    # ---- gather the reference mesh (all primitives with skin data)
    ref_pos, ref_nrm, ref_jts, ref_wts = [], [], [], []
    for mi, mname, pi, p in iter_prims(jr):
        at = p['attributes']
        if 'JOINTS_0' not in at or 'WEIGHTS_0' not in at:
            print(f'  reference prim {mname}: no skin data — skipped from the tree')
            continue
        ref_pos.append(acc_typed(jr, br, at['POSITION']).astype(np.float64))
        ref_nrm.append(acc_typed(jr, br, at['NORMAL']).astype(np.float64)
                       if 'NORMAL' in at else
                       np.zeros((len(ref_pos[-1]), 3)))
        ref_jts.append(acc_typed(jr, br, at['JOINTS_0']).astype(np.int64))
        ref_wts.append(acc_typed(jr, br, at['WEIGHTS_0']).astype(np.float64))
    ref_pos = np.concatenate(ref_pos)
    ref_nrm = np.concatenate(ref_nrm)
    ref_jts = np.concatenate(ref_jts)
    ref_wts = np.concatenate(ref_wts)
    # normalize reference normals (defensive — the matcher uses dot products)
    nn = np.linalg.norm(ref_nrm, axis=1, keepdims=True)
    ref_nrm = np.where(nn > 1e-9, ref_nrm / np.maximum(nn, 1e-9), 0.0)
    wsum_ref = ref_wts.sum(1)
    print(f'reference mesh: {len(ref_pos)} verts, weight row sums '
          f'[{wsum_ref.min():.4f}, {wsum_ref.max():.4f}], '
          f'max joint index {int(ref_jts.max())}')
    if int(ref_jts.max()) >= n_joints:
        raise ValueError('reference weights reference a joint outside the skin')

    # ---- transfer weights, per target primitive
    per_prim = []  # (mesh_name, n_verts, median_mm, p90_mm, max_mm, bad_normal)
    new_skin_data = {}  # (mi, pi) -> (joints uint8 (n,4), weights float32 (n,4))
    all_dist, all_ndot = [], []
    for mi, mname, pi, p in iter_prims(ju):
        at = p['attributes']
        p_tgt = acc_typed(ju, bu, at['POSITION']).astype(np.float64)
        if 'NORMAL' in at:
            n_tgt = acc_typed(ju, bu, at['NORMAL']).astype(np.float64)
            nn = np.linalg.norm(n_tgt, axis=1, keepdims=True)
            n_tgt = np.where(nn > 1e-9, n_tgt / np.maximum(nn, 1e-9), 0.0)
            k = 5
        else:
            n_tgt = np.zeros((len(p_tgt), 3))
            k = 1
        ref_idx, dist, ndot = match_nearest_surface(
            p_tgt, n_tgt, ref_pos, ref_nrm, k=k)
        nj = ref_jts[ref_idx].astype(np.uint8)
        nw = ref_wts[ref_idx].astype(np.float32)
        new_skin_data[(mi, pi)] = (nj, nw)
        med, p90, mx = (float(np.median(dist)), float(np.percentile(dist, 90)),
                        float(dist.max()))
        bad = int((ndot < 0.5).sum()) if k > 1 else 0
        per_prim.append((mname, len(p_tgt), med * 1000, p90 * 1000,
                         mx * 1000, bad))
        all_dist.append(dist)
        all_ndot.append(ndot)
        print(f'  {mname}: {len(p_tgt)} verts median={med * 1000:.2f} mm '
              f'p90={p90 * 1000:.2f} mm max={mx * 1000:.2f} mm '
              f'bad_normal={bad}')
    all_dist = np.concatenate(all_dist)
    all_ndot = np.concatenate(all_ndot)
    gmed, gp90, gmax = (float(np.median(all_dist)),
                        float(np.percentile(all_dist, 90)),
                        float(all_dist.max()))
    gbad = int((all_ndot < 0.5).sum())
    gbad_frac = gbad / len(all_dist)
    print(f'TRANSFER (all {len(all_dist)} verts): median={gmed * 1000:.2f} mm '
          f'p90={gp90 * 1000:.2f} mm max={gmax * 1000:.2f} mm '
          f'bad_normal={gbad} ({100 * gbad_frac:.2f}%)')
    # gates: looser than twin mode (different person, different body) —
    # abort only on gross failure (wrong pose/scale), warn otherwise.
    if gmed > 0.05:
        raise ValueError(
            f'median nearest-surface distance {gmed * 1000:.1f} mm > 50 mm — '
            f'the reference is NOT the same pose/scale as the target; aborting.')
    if gp90 > 0.20:
        raise ValueError(
            f'p90 nearest-surface distance {gp90 * 1000:.1f} mm > 200 mm — '
            f'the reference does not cover the target mesh; aborting.')
    if gmed > 0.025:
        print(f'WARNING: median {gmed * 1000:.1f} mm > 25 mm — check the '
              f'pose-test render closely.')
    if gp90 > 0.10:
        print(f'WARNING: p90 {gp90 * 1000:.1f} mm > 100 mm — some regions '
              f'differ from the reference; check the pose-test render closely.')
    if gbad_frac > 0.10:
        print(f'WARNING: bad-normal fraction {100 * gbad_frac:.1f}% > 10% — '
              f'some verts matched across a gap; check the pose test.')
    # weight sanity on the transferred data (donor sums are 1.0; the copy
    # must preserve them)
    for (mi, pi), (nj, nw) in new_skin_data.items():
        ws = nw.astype(np.float64).sum(1)
        if ws.min() < 0.99 or ws.max() > 1.01:
            raise ValueError(
                f'transferred weight row sums out of [0.99, 1.01] on '
                f'prim {(mi, pi)}: [{ws.min():.4f}, {ws.max():.4f}]')
        if int(nj.max()) >= n_joints:
            raise ValueError('transferred joint index outside the skin')

    # ---- build output: base = unrigged file, mesh data untouched
    ibm_bytes = acc_bytes(jr, br, ref_skin['inverseBindMatrices'])
    assert len(ibm_bytes) == n_joints * 64, (
        f'IBM bytes {len(ibm_bytes)} != {n_joints} joints * 64')
    blob = bytearray(bu)

    def append(data):
        nonlocal blob
        while len(blob) % 4:
            blob.append(0)
        off = len(blob)
        blob += data
        return off

    n_bv = len(ju['bufferViews'])
    n_acc = len(ju['accessors'])
    # one JOINTS_0 + WEIGHTS_0 accessor pair per target primitive, then IBM
    acc_for_prim = {}
    for mi, mname, pi, p in iter_prims(ju):
        nj, nw = new_skin_data[(mi, pi)]
        j_off = append(nj.tobytes())
        w_off = append(nw.tobytes())
        ju['bufferViews'] += [
            {'buffer': 0, 'byteOffset': j_off,
             'byteLength': int(nj.nbytes)},
            {'buffer': 0, 'byteOffset': w_off,
             'byteLength': int(nw.nbytes)},
        ]
        ju['accessors'] += [
            {'bufferView': n_bv, 'componentType': 5121,
             'count': int(len(nj)), 'type': 'VEC4'},
            {'bufferView': n_bv + 1, 'componentType': 5126,
             'count': int(len(nw)), 'type': 'VEC4'},
        ]
        acc_for_prim[(mi, pi)] = (n_acc, n_acc + 1)
        n_bv += 2
        n_acc += 2
    ibm_off = append(ibm_bytes)
    ju['bufferViews'].append(
        {'buffer': 0, 'byteOffset': ibm_off, 'byteLength': len(ibm_bytes)})
    ibm_acc = n_acc
    ju['accessors'].append(
        {'bufferView': n_bv, 'componentType': 5126, 'count': n_joints,
         'type': 'MAT4'})
    for mi, mname, pi, p in iter_prims(ju):
        ja, wa = acc_for_prim[(mi, pi)]
        p['attributes']['JOINTS_0'] = ja
        p['attributes']['WEIGHTS_0'] = wa
    ju['buffers'][0]['byteLength'] = len(blob)

    # nodes: keep the target's nodes verbatim; append the reference's
    # joint nodes verbatim (deep copy, children remapped); the scene
    # root gains the joint subtree (vector + skeleton root) as children,
    # mirroring the reference's root layout.
    ref_joint_set = set(ref_joints)
    for j in ref_joints:
        for c in jr['nodes'][j].get('children', []):
            if c not in ref_joint_set:
                raise ValueError(
                    f'reference joint {jr["nodes"][j].get("name")} has a '
                    f'non-joint child (node {c}) — cannot copy verbatim.')
    base_nodes = len(ju['nodes'])
    remap = {old: base_nodes + k for k, old in enumerate(ref_joints)}
    for i, n in enumerate(ju['nodes']):
        if 'mesh' in n:
            n['skin'] = 0
    for old in ref_joints:
        node = json.loads(json.dumps(jr['nodes'][old]))  # deep copy
        if 'children' in node:
            node['children'] = [remap[c] for c in node['children']]
        ju['nodes'].append(node)
    # the reference's skeleton root + its root-level joint siblings
    # (e.g. 'vector') become children of the target's scene root
    skel_ref = ref_skin.get('skeleton')
    ref_root_children = []
    for si in jr.get('scenes', []):
        for rn in si.get('nodes', []):
            ref_root_children += [c for c in jr['nodes'][rn].get('children', [])
                                  if c in ref_joint_set]
    if skel_ref is not None and skel_ref not in ref_root_children:
        ref_root_children.append(skel_ref)
    scene0 = ju['scenes'][ju.get('scene', 0)]
    tgt_root = scene0['nodes'][0]
    ju['nodes'][tgt_root]['children'] = (
        [remap[c] for c in ref_root_children] +
        ju['nodes'][tgt_root].get('children', []))
    skin = {'inverseBindMatrices': ibm_acc,
            'joints': [remap[j] for j in ref_joints]}
    if skel_ref is not None:
        skin['skeleton'] = remap[skel_ref]
    if 'name' in ref_skin:
        skin['name'] = ref_skin['name']
    ju['skins'] = [skin]
    ju.pop('animations', None)
    write_glb(out_path, ju, bytes(blob))
    print(f'WROTE {out_path} ({len(blob) / 1048576:.1f} MB): '
          f'{len(ju["nodes"])} nodes, {n_joints} joints, '
          f'{len(all_dist)} verts')
    with open(out_path + '.map.json', 'w') as f:
        json.dump({'method': 'universal-verbatim',
                   'reference': reference_glb, 'sex': sex,
                   'joints': n_joints,
                   'rest_skin_map_max_dev': dev,
                   'median_dist_mm': gmed * 1000,
                   'p90_dist_mm': gp90 * 1000,
                   'max_dist_mm': gmax * 1000,
                   'bad_normal': gbad,
                   'bad_normal_frac': gbad_frac,
                   'per_prim': [{'mesh': m, 'verts': n, 'median_mm': a,
                                 'p90_mm': b, 'max_mm': c, 'bad_normal': d}
                                for (m, n, a, b, c, d) in per_prim]}, f, indent=1)
    return {'verts': int(len(all_dist)), 'joints': n_joints,
            'median_dist_mm': float(gmed * 1000),
            'p90_dist_mm': float(gp90 * 1000),
            'max_dist_mm': float(gmax * 1000), 'bad_normal': gbad,
            'map_method': 'universal-verbatim'}


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(2)
    mode = sys.argv[1]
    if mode == 'twin':
        args = [a for a in sys.argv[2:] if not a.startswith('--')]
        unrigged_plain, twin_plain, twin_orig, out_path = args
        twin_transfer(unrigged_plain, twin_plain, twin_orig, out_path)
    elif mode == 'universal':
        sex = 'male'
        args = [a for a in sys.argv[2:] if not a.startswith('--')]
        if '--sex' in sys.argv:
            sex = sys.argv[sys.argv.index('--sex') + 1]
        unrigged_plain, reference_glb, out_path = args
        universal_transfer(unrigged_plain, reference_glb, out_path, sex)
    elif mode == 'unirig':
        print('Tier 3 (UniRig hosted space) — reuse the existing tool, do not rebuild:')
        print('  HF_TOKEN=... python3 tools/unirig/batch_rerig.py --dropins <folder>')
        print('  (see tools/unirig/batch_rerig.py; ~20-25 min/model on ZeroGPU)')
        sys.exit(0)
    else:
        print(f'unknown mode: {mode}')
        sys.exit(2)


if __name__ == '__main__':
    main()
