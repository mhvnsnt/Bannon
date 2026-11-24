#!/usr/bin/env python3
"""diag_skin_exposed_ray.py -- count skin verts exposed THROUGH a garment
in the 2K26 idle pose, using a proper ray test.

THE TEST: for each front-surface skin vert in the Y band, cast a ray
along the vert's OWN POSED NORMAL (Moller-Trumbore ray-triangle
intersection against the posed garment mesh). A hit within --max-dist
means the garment covers that skin vert; no hit means the skin is
exposed -- it pokes through the garment in the idle.

WHY THIS, NOT THE CENTROID TEST: diag_skin_exposed.py (centroid
version) asks "is there a garment triangle CENTROID in front of this
skin vert". On COARSE garments it FALSE-FLAGS: JEAN's tights triangles
average 26 mm at the knee (max 91 mm), so centroids sit >8 mm from
covered verts and the test reported 126/824 exposed when the real
count was 15/570. Centroids lie; rays don't. This script SUPERSEDES
the centroid version for coarse garments (and agrees with it on fine
ones). Two more traps, both baked in here:
  - restrict to FRONT-surface verts (posed z > 0.05): a +z ray from a
    silhouette-edge vert grazes the surface and false-flags (the
    plain +z ray test reported 135 'exposed', ALL at z ~= 0).
  - skip the centreline (|x| <= 0.03): inner-thigh verts face each
    other, not outward; their rays hit the other leg.

TIGHTEN vs INFLATE: the count alone does not say which fix to use.
For the exposed verts this script also measures the nearest garment
distance and prints a recommendation:
  - garment FAR from the skin at the exposed verts (mean > 8 mm):
    STANDOFF problem -- the skin bulges past a garment that sits too
    far off it. Fix: tighten_garment.py (pull the garment toward the
    skin). JEAN's knee patches were this class first (16 mm standoff).
  - garment CLOSE (mean <= 8 mm) but skin still exposed: CHORD
    problem -- a flat coarse facet spans the convex body curve, its
    corners on the skin, its middle cutting inside, and the skin
    bulges through the facet middle. No hole, no seam split, no flip,
    weights correct. Fix: inflate_garment.py (push the garment verts
    ~5 mm outward along the skin normal so the flat facets clear the
    curve). JEAN post-tighten: 15/570 exposed, all chord class;
    post-inflate: 0/570.
  Diagnose FIRST, then pick the fix -- tightening makes chord-effect
  patches WORSE in theory (it pulls the chord tighter across the
  curve). (JEAN's tighten still shrank the patches because the
  dominant defect there was standoff, not chord.)

Self-contained: no imports from find_spikes/clip_fk. Poses the GLB
with the 2K26 idle pose (tools/mcd2glb/idle_pose_2k26.json) via
forward kinematics. Skinning is REST-RELATIVE -- S[k] = W_posed[k] @
inv(W_rest[k]) -- NOT the textbook W @ IBM: the retarget rewrites
the node rest transforms without recomputing the inverse bind
matrices, so W_rest @ IBM is nowhere near identity on retargeted
GLBs (mean error 1.95 on JEAN; knee verts posed to Y 2.39 m under
the IBM formula). Blender skins rest-relative too, which is why its
renders are fine on the same files. The centroid diag_skin_exposed.py
uses the IBM formula -- one more reason it is superseded. Only
JOINTS_0/WEIGHTS_0 are used (retargeted GLBs are set-0-only).

PS-9 REFACTOR (2026-11-23): the pose + ray machinery is now
importable -- pose_glb() and count_exposed() -- so the swap gate
(tools/mcd2glb/verify_swap_gate.py, S4c) can run the same test on
swapped parts by MESH NAME instead of material index. main() is
behavior-identical to before the refactor: same prints, same exit
codes (0 clean, 1 exposed, 2 no garment / no skin verts in band).

Usage:
  diag_skin_exposed_ray.py <glb> [--garment-mat 19]
      [--skin-mats 6,7,8] [--ylo 0.55] [--yhi 0.85]
      [--max-dist 0.05] [--pose PATH]
Exit code: 0 if no skin verts exposed, 1 if any exposed.
"""
import argparse
import json
import os
import struct
import sys

import numpy as np

_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}


def read_glb(path):
    raw = open(path, 'rb').read()
    jlen = struct.unpack('<I', raw[12:16])[0]
    js = json.loads(raw[20:20 + jlen])
    off = 20 + jlen
    blen = struct.unpack('<I', raw[off:off + 4])[0]
    blob = raw[off + 8:off + 8 + blen]
    return js, blob


def acc_data(js, blob, idx):
    a = js['accessors'][idx]
    bv = js['bufferViews'][a['bufferView']]
    o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    dt = _COMP_DTYPES[a['componentType']]
    n = _COMP_N[a['type']]
    return np.frombuffer(blob, dtype=dt, count=a['count'] * n,
                         offset=o).reshape(-1, n).copy()


def quat_mat(q):
    """glTF [x,y,z,w] -> 3x3 rotation matrix (node rest rotations)."""
    x, y, z, w = q
    return np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def quat_mat_wxyz(q):
    """[w,x,y,z] -> 3x3 rotation matrix (idle_pose_2k26.json stores its
    quaternions w-first, unlike glTF's x-first node rotations -- feeding
    a w-first quat into the x-first converter mangles the pose: the
    legs posed to Y 2.39 m in the first version of this script)."""
    w, x, y, z = q
    return np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - w * z), 2 * (x * z + w * y)],
        [2 * (x * y + w * z), 1 - 2 * (x * x + z * z), 2 * (y * z - w * x)],
        [2 * (x * z - w * y), 2 * (y * z + w * x), 1 - 2 * (x * x + y * y)]])


def node_local(n):
    m = np.eye(4)
    if 'matrix' in n:
        return np.array(n['matrix'], dtype=np.float64).reshape(4, 4).T
    t = n.get('translation', [0, 0, 0])
    r = n.get('rotation', [0, 0, 0, 1])
    s = n.get('scale', [1, 1, 1])
    m[:3, :3] = quat_mat(r) * np.array(s)
    m[:3, 3] = t
    return m


def find_pose(explicit):
    if explicit:
        return explicit
    here = os.path.dirname(os.path.abspath(__file__))
    cands = [
        os.path.join(here, '..', 'mcd2glb', 'idle_pose_2k26.json'),
        os.path.join('tools', 'mcd2glb', 'idle_pose_2k26.json'),
        os.path.join(here, 'idle_pose_2k26.json'),
    ]
    for c in cands:
        if os.path.exists(c):
            return c
    raise FileNotFoundError(
        "idle_pose_2k26.json not found; pass --pose PATH")


def posed_normals(pos, tris):
    """Area-weighted per-vert normals from posed triangles."""
    nrm = np.zeros_like(pos)
    a, b, c = pos[tris[:, 0]], pos[tris[:, 1]], pos[tris[:, 2]]
    fn = np.cross(b - a, c - a)
    np.add.at(nrm, tris[:, 0], fn)
    np.add.at(nrm, tris[:, 1], fn)
    np.add.at(nrm, tris[:, 2], fn)
    ln = np.linalg.norm(nrm, axis=1, keepdims=True)
    return nrm / np.where(ln > 0, ln, 1)


def compute_skin_matrices(js, pose):
    """FK-pose the skeleton and return the rest-relative skin matrices.

    S[k] = W_posed[joint k] @ inv(W_rest[joint k]) -- rest-relative,
    NOT W @ IBM (see the module docstring for why IBM is wrong on
    retargeted GLBs). Returns (S, joints): S is (len(joints), 4, 4),
    joints is the skin's joint node-index list.
    """
    nodes = js['nodes']
    name_of = {i: n.get('name') for i, n in enumerate(nodes)}
    skin = js['skins'][0]
    joints = skin['joints']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    rest_local = {i: node_local(nodes[i]) for i in range(len(nodes))}
    pose_R = {}
    for name, b in pose['bones'].items():
        q = b['q'][0] if isinstance(b['q'][0], list) else b['q']
        pose_R[name] = quat_mat_wxyz(np.array(q, dtype=np.float64))
    W_rest, W_posed = {}, {}
    order = []
    stack = [i for i in range(len(nodes)) if i not in parent]
    while stack:
        n = stack.pop()
        order.append(n)
        stack.extend(nodes[n].get('children', []))
    for n in order:
        M = rest_local[n].copy()
        p = parent.get(n)
        W_rest[n] = (W_rest[p] @ M) if p is not None and p in W_rest else M
        Mp = M.copy()
        nm = name_of[n]
        if nm in pose_R:
            Mp[:3, :3] = Mp[:3, :3] @ pose_R[nm]
        W_posed[n] = (W_posed[p] @ Mp) if p is not None and p in W_posed else Mp
    S = np.zeros((len(joints), 4, 4))
    for k, jn in enumerate(joints):
        S[k] = W_posed[jn] @ np.linalg.inv(W_rest[jn])
    return S, joints


def skin_prim(js, blob, S, p):
    """Pose one primitive's POSITIONs with rest-relative skinning.

    JOINTS_0/WEIGHTS_0 only (retargeted GLBs are set-0-only). An
    unskinned primitive (no JOINTS_0) returns its bind positions --
    it freezes at bind pose, which is exactly what three.js shows.
    """
    at = p['attributes']
    pos = acc_data(js, blob, at['POSITION']).astype(np.float64)
    if 'JOINTS_0' not in at or 'WEIGHTS_0' not in at:
        return pos
    J0 = acc_data(js, blob, at['JOINTS_0'])
    W0 = acc_data(js, blob, at['WEIGHTS_0']).astype(np.float64)
    v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
    out = np.zeros((len(pos), 3))
    for c in range(4):
        w = W0[:, c]
        mm = S[J0[:, c]]
        out += w[:, None] * (v4[:, None, :] @ mm.transpose(0, 2, 1))[:, 0, :3]
    return out


def prim_tris(js, blob, p):
    """Index triples of one primitive (uint16 or uint32)."""
    it = js['accessors'][p['indices']]['componentType']
    idt = np.uint16 if it == 5123 else np.uint32
    return acc_data(js, blob, p['indices']).astype(idt).ravel().reshape(-1, 3)


def pose_glb(path, pose_path=None, mesh_names=None):
    """Load a GLB and FK-pose it with the 2K26 idle pose.

    Returns (js, blob, posed) where posed maps mesh name -> list of
    (prim_index, posed_positions, tris) for every primitive of that
    mesh. With mesh_names given, only those meshes are posed (the
    rest are skipped); without it, every mesh is posed. Unskinned
    prims return bind positions (see skin_prim). The pose is the
    real 2K26 idle (frame 1355/1361 of Entrance 8407) unless
    pose_path overrides it.
    """
    pose = json.load(open(find_pose(pose_path)))
    js, blob = read_glb(path)
    S, _joints = compute_skin_matrices(js, pose)
    posed = {}
    for m in js.get('meshes', []):
        name = m.get('name')
        if mesh_names is not None and name not in mesh_names:
            continue
        prims = []
        for pi, p in enumerate(m['primitives']):
            prims.append((pi, skin_prim(js, blob, S, p),
                          prim_tris(js, blob, p)))
        posed[name] = prims
    return js, blob, posed


def count_exposed(skin_pos, skin_nrm, garment_pos, garment_tris,
                  ylo, yhi, max_dist=0.05, near_mask=None):
    """Ray-test skin verts against the garment; return the result dict.

    skin_pos / skin_nrm: posed skin positions and outward normals
    (area-weighted, from posed_normals -- do NOT re-orient them; see
    the module docstring). garment_pos / garment_tris: the posed
    garment. Only front-surface skin verts (posed z > 0.05) off the
    centreline (|x| > 0.03) inside ylo < y < yhi are tested. With
    near_mask given (a boolean mask over the skin verts), only the
    masked verts are tested -- the swap gate uses it to exclude skin
    the part was never meant to cover (e.g. the arms under a TIGHTS
    Y band), keeping the ray test to genuine poke-through candidates.

    Returns {'tested': int, 'exposed': int, 'cluster': {...} or None,
    'mean_d_mm': float or None, 'diagnosis': 'STANDOFF' | 'CHORD' |
    None}. diagnosis is None when exposed == 0. tested == 0 means
    the band held no testable skin verts (the CLI reports that as
    exit 2, not a pass).
    """
    sel = ((skin_pos[:, 1] > ylo) & (skin_pos[:, 1] < yhi)
           & (skin_pos[:, 2] > 0.05) & (np.abs(skin_pos[:, 0]) > 0.03))
    if near_mask is not None:
        sel &= near_mask
    sv = skin_pos[sel]
    nv = skin_nrm[sel]
    if len(sv) == 0:
        return {'tested': 0, 'exposed': 0, 'cluster': None,
                'mean_d_mm': None, 'diagnosis': None}
    A = garment_pos[garment_tris[:, 0]]
    B = garment_pos[garment_tris[:, 1]]
    C = garment_pos[garment_tris[:, 2]]
    EPS = 1e-9
    hit = np.zeros(len(sv), dtype=bool)
    for i in range(0, len(sv), 100):
        org = sv[i:i + 100] + nv[i:i + 100] * 0.001  # 1 mm epsilon
        d = nv[i:i + 100]
        chunk_hit = np.zeros(len(org), dtype=bool)
        for s in range(0, len(A), 256):
            a, b, c = A[s:s + 256], B[s:s + 256], C[s:s + 256]
            e1, e2 = b - a, c - a
            # Moller-Trumbore, double-sided (no backface cull: the
            # garment may carry either winding)
            pvec = np.cross(d[:, None, :], e2[None, :, :])
            det = np.einsum('nkj,nkj->nk', e1[None, :, :], pvec)
            ok = np.abs(det) > EPS
            inv = np.where(ok, 1.0 / np.where(ok, det, 1), 0)
            tvec = org[:, None, :] - a[None, :, :]
            u = np.einsum('nkj,nkj->nk', tvec, pvec) * inv
            qvec = np.cross(tvec, e1[None, :, :])
            v = np.einsum('nkj,nkj->nk', d[:, None, :], qvec) * inv
            t = np.einsum('nkj,nkj->nk', e2[None, :, :], qvec) * inv
            good = ok & (u >= 0) & (v >= 0) & (u + v <= 1) \
                & (t > 0) & (t <= max_dist)
            chunk_hit |= good.any(axis=1)
        hit[i:i + 100] = chunk_hit
    exposed = int((~hit).sum())
    if exposed == 0:
        return {'tested': len(sv), 'exposed': 0, 'cluster': None,
                'mean_d_mm': None, 'diagnosis': None}
    ev = sv[~hit]
    cluster = {'y': (float(ev[:, 1].min()), float(ev[:, 1].max())),
               'x': (float(ev[:, 0].min()), float(ev[:, 0].max())),
               'z': (float(ev[:, 2].min()), float(ev[:, 2].max()))}
    dmin = np.full(len(ev), 1e9)
    for s in range(0, len(garment_pos), 512):
        g = garment_pos[s:s + 512]
        d = np.linalg.norm(ev[:, None, :] - g[None, :, :], axis=2)
        dmin = np.minimum(dmin, d.min(axis=1))
    mean_d = float(dmin.mean())
    return {'tested': len(sv), 'exposed': exposed, 'cluster': cluster,
            'mean_d_mm': mean_d * 1000.0,
            'diagnosis': 'STANDOFF' if mean_d > 0.008 else 'CHORD'}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('glb')
    ap.add_argument('--garment-mat', type=int, default=19)
    ap.add_argument('--skin-mats', default='6,7,8',
                    help='ALL skin mats covering the garment span '
                         '(legs alone left JEAN\'s waistband 218 mm '
                         'from any skin tri; adding pelvis 6 fixed it)')
    ap.add_argument('--ylo', type=float, default=0.55)
    ap.add_argument('--yhi', type=float, default=0.85)
    ap.add_argument('--max-dist', type=float, default=0.05,
                    help='ray length in metres (garment must be '
                         'within this of the skin to count as cover)')
    ap.add_argument('--pose', default=None)
    args = ap.parse_args()
    skin_mats = [int(x) for x in args.skin_mats.split(',')]

    js, blob, posed = pose_glb(args.glb, args.pose)
    garment_idle, garment_tris = None, None
    skin_idle, skin_nrm = [], []
    for m in js['meshes']:
        for pi, p in enumerate(m['primitives']):
            pos, tris = posed[m['name']][pi][1], posed[m['name']][pi][2]
            if p.get('material') == args.garment_mat:
                garment_idle = pos
                garment_tris = tris
            elif p.get('material') in skin_mats:
                skin_idle.append(pos)
                skin_nrm.append(posed_normals(pos, tris))
    if garment_idle is None:
        print(f"no prim with material {args.garment_mat}")
        return 2
    skin_idle = np.vstack(skin_idle)
    skin_nrm = np.vstack(skin_nrm)

    res = count_exposed(skin_idle, skin_nrm, garment_idle, garment_tris,
                        args.ylo, args.yhi, args.max_dist)
    if res['tested'] == 0:
        print(f"no front-surface skin verts in y {args.ylo}-{args.yhi} "
              f"(skin mats {skin_mats}) -- check the band / mats")
        return 2
    print(f"testing {res['tested']} front-surface skin verts "
          f"(y {args.ylo}-{args.yhi}, garment mat {args.garment_mat}, "
          f"skin mats {skin_mats})")
    print(f"EXPOSED: {res['exposed']} of {res['tested']} skin verts have "
          f"no garment triangle on their normal ray "
          f"(max {args.max_dist * 1000:.0f} mm)")
    if res['exposed']:
        cl = res['cluster']
        print(f"  cluster: y {cl['y'][0]:.2f}-{cl['y'][1]:.2f}, "
              f"x {cl['x'][0]:+.2f}..{cl['x'][1]:+.2f}, "
              f"z {cl['z'][0]:.2f}-{cl['z'][1]:.2f}")
        print(f"  mean nearest garment distance at exposed verts: "
              f"{res['mean_d_mm']:.1f} mm")
        if res['diagnosis'] == 'STANDOFF':
            print("  DIAGNOSIS: STANDOFF -- garment sits too far off "
                  "the skin; the skin bulges past it. "
                  "Fix: tighten_garment.py")
        else:
            print("  DIAGNOSIS: CHORD -- garment is close but the skin "
                  "bulges through flat coarse facets. "
                  "Fix: inflate_garment.py (do NOT tighten)")
        return 1
    print("  no exposure -- garment covers the skin in the idle")
    return 0


if __name__ == '__main__':
    sys.exit(main())
