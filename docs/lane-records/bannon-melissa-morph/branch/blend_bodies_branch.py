#!/usr/bin/env python3
"""Cross-model body blend: bake a donor body's vertex deltas onto a base GLB
as a real glTF morph target (blend shape).

Why this works: WWE 2K female in-game models share one base body topology.
Stephanie McMahon's M_Body and Chyna's M_Tights are both 12,699 verts with
matching vertex order (mean per-vertex distance 5.4mm, UVs 95.8% identical,
84.8% of triangles shared). So the delta between the two real bodies IS a
morph — no hand-built third model, no invented geometry.

v2: the body delta is TRANSFERRED to every other body-worn mesh in the base
GLB (outfit, pads, shoes, nails) by nearest-body-vertex lookup with a
distance falloff, so the outfit follows the morphed body instead of the
body breaking through it. Head-group meshes (head, hair, eyes, teeth,
tongue, eyelashes) are excluded — the face stays the base model's.

v3: the transfer adds a small CLEARANCE push (default 4mm) along the body
normal at the nearest body vertex, so the fabric sits outside the grown
skin instead of the skin poking through it at high weights (nearest-vertex
lookup alone underestimates the bulge directly under a fabric vertex).
Nails are excluded from clearance (they sit glued on the fingertips).

Usage:
  python3 blend_bodies.py <base.glb> <donor.glb> <base_mesh> <donor_mesh> <out.glb>
      [--target-name Body_Chyna] [--weight 0.5] [--bake-static <baked.glb>]
      [--no-transfer] [--smooth N] [--clearance MM]

- Verifies shared topology (equal vertex counts + correspondence check)
  and REFUSES to blend if the meshes don't correspond.
- Smooths the delta field over the mesh graph (--smooth N Laplacian
  passes, default 2) so triangulation-mismatch spikes don't shade as
  dark dents at high weights.
- Adds POSITION + NORMAL delta targets, mesh weights, targetNames — the
  SAME target name on every transferred mesh, so the engine's
  name-matched morph path (applyShapeMorphs) drives them together.
- Optionally also writes a baked static blend at --weight for render fallback.

Part of the BANNON_BODY_MORPHS unlock (muse/body-morph-unlock).
"""
import json, struct, sys, os
import numpy as np
from scipy.spatial import cKDTree

CT_F32 = 5126
CT_U16 = 5123
CT_U32 = 5125

# Meshes that must NOT follow the body morph: the whole head group.
# (The face stays the base model's — Mars ordered a BODY morph.)
EXCLUDE_SUBSTRINGS = ('head', 'hair', 'eye', 'tongue', 'teeth', 'mouth',
                      'eyelash', 'caruncle', 'eyebrow', 'brow')
# Transfer falloff: full body delta within FULL_DIST of the body surface,
# fading linearly to zero at FADE_DIST. Body-worn meshes should follow the
# body nearly fully — a loose collar or a standoff hip panel still hangs off
# the body, so a tight falloff lets the grown body break through the fabric
# at high weights. The fade only guards truly distant geometry (a held
# object, a cape tip); the outfit's farthest vertex is 67mm out.
FULL_DIST = 0.05
FADE_DIST = 0.30
# Skip a transfer target when its biggest delta is below this (dead weight).
MIN_DELTA = 0.0001
# Default fabric clearance (m): the outward push along the body normal that
# keeps transferred cloth outside the grown skin at high morph weights.
DEFAULT_CLEARANCE = 0.004

def load_glb(path):
    data = open(path, 'rb').read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, f"{path}: not a GLB"
    clen, ctype = struct.unpack('<II', data[12:20])
    j = json.loads(data[20:20+clen])
    boff = 20 + clen
    blen, btype = struct.unpack('<II', data[boff:boff+8])
    bin_data = bytearray(data[boff+8:boff+8+blen])
    return j, bin_data

def acc_array(j, bin_data, idx):
    a = j['accessors'][idx]
    bv = j['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    n = a['count']
    ncomp = {'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4}[a['type']]
    dt = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8}[a['componentType']]
    return np.frombuffer(bin_data, dtype=dt, count=n*ncomp, offset=off).reshape(n, ncomp).copy()

def mesh_prim(j, name):
    m = next((x for x in j['meshes'] if x['name'] == name), None)
    assert m is not None, f"mesh {name} not found"
    return m, m['primitives'][0]

def compute_normals(pos, idx):
    """Per-vertex normals from positions + triangle indices (float32)."""
    idx = idx.reshape(-1, 3)
    n = np.zeros_like(pos, dtype=np.float64)
    v0 = pos[idx[:, 0]]; v1 = pos[idx[:, 1]]; v2 = pos[idx[:, 2]]
    fn = np.cross(v1 - v0, v2 - v0)
    np.add.at(n, idx[:, 0], fn); np.add.at(n, idx[:, 1], fn); np.add.at(n, idx[:, 2], fn)
    l = np.linalg.norm(n, axis=1, keepdims=True)
    l[l == 0] = 1.0
    return (n / l).astype(np.float32)

def align4(n):
    return (n + 3) & ~3

def append_f32_array(j, bin_data, arr):
    """Append a float32 (N,3) array to the BIN chunk; return (accessor idx)."""
    arr = np.ascontiguousarray(arr, dtype=np.float32)
    raw = arr.tobytes()
    off = align4(len(bin_data))
    bin_data.extend(b'\x00' * (off - len(bin_data)))
    bin_data.extend(raw)
    bv_idx = len(j.setdefault('bufferViews', []))
    j['bufferViews'].append({'buffer': 0, 'byteOffset': off, 'byteLength': len(raw)})
    acc_idx = len(j.setdefault('accessors', []))
    j['accessors'].append({
        'bufferView': bv_idx, 'componentType': CT_F32, 'count': arr.shape[0],
        'type': 'VEC3',
        'min': [float(x) for x in arr.min(axis=0)],
        'max': [float(x) for x in arr.max(axis=0)],
    })
    return acc_idx

def write_glb(j, bin_data, path):
    jb = json.dumps(j, separators=(',', ':')).encode('utf-8')
    jb += b' ' * (align4(len(jb)) - len(jb))
    bin_pad = align4(len(bin_data)) - len(bin_data)
    bin_data = bytes(bin_data) + b'\x00' * bin_pad
    total = 12 + 8 + len(jb) + 8 + len(bin_data)
    with open(path, 'wb') as f:
        f.write(struct.pack('<III', 0x46546C67, 2, total))
        f.write(struct.pack('<II', len(jb), 0x4E4F534A))
        f.write(jb)
        f.write(struct.pack('<II', len(bin_data), 0x004E4942))
        f.write(bin_data)

def excluded_mesh(name):
    low = name.lower()
    return any(s in low for s in EXCLUDE_SUBSTRINGS)

def laplacian_smooth(field, idx, passes=2, lam=0.5):
    """Smooth a per-vertex (N,3) field over the mesh graph.

    The donor-minus-base delta is rough where the two meshes' triangulations
    differ (15% of triangles): neighbouring vertices can disagree by
    millimetres, which shades as tiny dark dents at high morph weights.
    Two gentle Laplacian passes take the spikes out without moving the
    overall shape (max change is reported by the caller).
    """
    idx = idx.reshape(-1, 3)
    edges = np.concatenate([idx[:, [0, 1]], idx[:, [1, 2]], idx[:, [2, 0]]])
    n = field.shape[0]
    out = field.astype(np.float64)
    for _ in range(passes):
        acc = np.zeros_like(out)
        cnt = np.zeros(n, dtype=np.float64)
        np.add.at(acc, edges[:, 0], out[edges[:, 1]])
        np.add.at(acc, edges[:, 1], out[edges[:, 0]])
        np.add.at(cnt, edges[:, 0], 1.0)
        np.add.at(cnt, edges[:, 1], 1.0)
        mean = acc / np.maximum(cnt, 1.0)[:, None]
        out = (1.0 - lam) * out + lam * mean
    return out.astype(np.float32)

def transfer_deltas(tree, pos_delta, nrm_delta, bnorm, mesh_pos, clearance=0.0):
    """Nearest-body-vertex delta transfer with distance falloff + clearance.

    Each mesh vertex takes the delta of its nearest body vertex (scaled by
    the falloff), plus a clearance push along that body vertex's outward
    normal so the fabric ends up OUTSIDE the grown skin. The clearance is
    NOT falloff-scaled: where the falloff bites, the fabric moves less and
    breakthrough risk is highest.

    Returns (pos_delta_out, nrm_delta_out, mean_dist_mm, frac_full).
    """
    dist, idx = tree.query(mesh_pos, workers=-1)
    scale = np.clip((FADE_DIST - dist) / (FADE_DIST - FULL_DIST), 0.0, 1.0)
    scale = np.where(dist <= FULL_DIST, 1.0, scale).astype(np.float32)
    tpos = (pos_delta[idx] * scale[:, None]).astype(np.float32)
    if clearance:
        tpos = (tpos + clearance * bnorm[idx]).astype(np.float32)
    tnrm = (nrm_delta[idx] * scale[:, None]).astype(np.float32)
    return tpos, tnrm, float(dist.mean() * 1000), float((scale >= 0.999).mean())

def overwrite_attr(j, bin_data, prim, attr, arr):
    a = j['accessors'][prim['attributes'][attr]]
    bv = j['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    bin_data[off:off+arr.nbytes] = arr.tobytes()
    a['min'] = [float(x) for x in arr.min(axis=0)]
    a['max'] = [float(x) for x in arr.max(axis=0)]

def main():
    argv = sys.argv[1:]
    if len(argv) < 5:
        print(__doc__); sys.exit(2)
    base_path, donor_path, base_mesh, donor_mesh, out_path = argv[:5]
    target_name = 'Body_Chyna'
    weight = 0.5
    bake_path = None
    do_transfer = True
    smooth_passes = 2
    clearance = DEFAULT_CLEARANCE
    i = 5
    while i < len(argv):
        if argv[i] == '--target-name': target_name = argv[i+1]; i += 2
        elif argv[i] == '--weight': weight = float(argv[i+1]); i += 2
        elif argv[i] == '--bake-static': bake_path = argv[i+1]; i += 2
        elif argv[i] == '--no-transfer': do_transfer = False; i += 1
        elif argv[i] == '--smooth': smooth_passes = int(argv[i+1]); i += 2
        elif argv[i] == '--clearance': clearance = float(argv[i+1]) / 1000.0; i += 2
        else: i += 1

    bj, bbin = load_glb(base_path)
    dj, dbin = load_glb(donor_path)
    bm, bprim = mesh_prim(bj, base_mesh)
    dm, dprim = mesh_prim(dj, donor_mesh)

    bpos = acc_array(bj, bbin, bprim['attributes']['POSITION']).astype(np.float32)
    dpos = acc_array(dj, dbin, dprim['attributes']['POSITION']).astype(np.float32)
    assert bpos.shape == dpos.shape, f"vertex count mismatch: base {bpos.shape} donor {dpos.shape}"
    dist = np.linalg.norm(bpos - dpos, axis=1)
    print(f"topology check: {bpos.shape[0]} verts, mean dist {dist.mean()*1000:.1f}mm, "
          f"median {np.median(dist)*1000:.1f}mm, max {dist.max()*1000:.1f}mm")
    assert dist.mean() < 0.10, "meshes do not correspond (mean distance too large) — refusing to blend"
    assert np.median(dist) < 0.05, "meshes do not correspond (median distance too large) — refusing to blend"

    # indices (base triangulation is kept)
    bidx = acc_array(bj, bbin, bprim['indices'])
    bnorm = acc_array(bj, bbin, bprim['attributes']['NORMAL']).astype(np.float32) \
        if 'NORMAL' in bprim['attributes'] else compute_normals(bpos, bidx)
    # donor normals: use the donor's STORED normals (same vertex grid, so
    # vertex i's stored normal is the right target normal for vertex i).
    # Computing normals from triangles instead would mix authored smooth
    # normals with face-averaged ones and inflate the delta.
    dnorm = acc_array(dj, dbin, dprim['attributes']['NORMAL']).astype(np.float32) \
        if 'NORMAL' in dprim['attributes'] else compute_normals(dpos, bidx)

    pos_delta = (dpos - bpos).astype(np.float32)
    nrm_delta = (dnorm - bnorm).astype(np.float32)
    print(f"pos delta: max |d| {np.abs(pos_delta).max()*1000:.1f}mm; "
          f"normal delta: max |d| {np.abs(nrm_delta).max():.3f}")
    if smooth_passes > 0:
        raw = pos_delta.copy()
        pos_delta = laplacian_smooth(pos_delta, bidx, passes=smooth_passes)
        nrm_delta = laplacian_smooth(nrm_delta, bidx, passes=smooth_passes)
        print(f"smoothed delta ({smooth_passes} passes): max change "
              f"{np.abs(pos_delta - raw).max()*1000:.1f}mm, "
              f"new max |d| {np.abs(pos_delta).max()*1000:.1f}mm")

    # --- body target ---
    p_acc = append_f32_array(bj, bbin, pos_delta)
    n_acc = append_f32_array(bj, bbin, nrm_delta)
    bprim.setdefault('targets', []).append({'POSITION': p_acc, 'NORMAL': n_acc})
    bm['weights'] = [weight]
    bm.setdefault('extras', {})['targetNames'] = [target_name]
    print(f"target '{target_name}' on {base_mesh}, default weight {weight}")

    # --- outfit transfer ---
    # mesh name -> list of (prim_index, transferred pos delta, transferred nrm delta)
    transfers = {}
    if do_transfer:
        tree = cKDTree(bpos)
        for m in bj['meshes']:
            if m['name'] == base_mesh:
                continue
            if excluded_mesh(m['name']):
                print(f"  skip (head group): {m['name']}")
                continue
            for pi, pr in enumerate(m['primitives']):
                if 'POSITION' not in pr['attributes']:
                    continue
                mpos = acc_array(bj, bbin, pr['attributes']['POSITION']).astype(np.float32)
                # nails sit glued on the fingertips — no clearance push
                mesh_clearance = 0.0 if 'nail' in m['name'].lower() else clearance
                tpos, tnrm, mean_mm, frac_full = transfer_deltas(
                    tree, pos_delta, nrm_delta, bnorm, mpos, mesh_clearance)
                mx = float(np.abs(tpos).max())
                if mx < MIN_DELTA:
                    print(f"  skip (no delta): {m['name']} prim{pi}")
                    continue
                pa = append_f32_array(bj, bbin, tpos)
                na = append_f32_array(bj, bbin, tnrm)
                pr.setdefault('targets', []).append({'POSITION': pa, 'NORMAL': na})
                m['weights'] = [weight]
                m.setdefault('extras', {})['targetNames'] = [target_name]
                transfers.setdefault(m['name'], []).append((pi, tpos, tnrm))
                print(f"  transfer {m['name']} prim{pi}: {mpos.shape[0]} verts, "
                      f"mean body dist {mean_mm:.1f}mm, {frac_full*100:.0f}% full, max |d| {mx*1000:.1f}mm")
    write_glb(bj, bbin, out_path)
    print(f"wrote {out_path} ({os.path.getsize(out_path)} bytes)")

    if bake_path:
        # static bake at --weight: body + every transferred mesh
        bj2, bbin2 = load_glb(base_path)
        bm2, bp2 = mesh_prim(bj2, base_mesh)
        baked_pos = (bpos + weight * pos_delta).astype(np.float32)
        baked_nrm = compute_normals(baked_pos, bidx)
        overwrite_attr(bj2, bbin2, bp2, 'POSITION', baked_pos)
        overwrite_attr(bj2, bbin2, bp2, 'NORMAL', baked_nrm)
        for mname, plist in transfers.items():
            m2 = next(x for x in bj2['meshes'] if x['name'] == mname)
            for pi, tpos, _tnrm in plist:
                pr2 = m2['primitives'][pi]
                mpos = acc_array(bj2, bbin2, pr2['attributes']['POSITION']).astype(np.float32)
                midx = acc_array(bj2, bbin2, pr2['indices'])
                b2pos = (mpos + weight * tpos).astype(np.float32)
                b2nrm = compute_normals(b2pos, midx)
                overwrite_attr(bj2, bbin2, pr2, 'POSITION', b2pos)
                overwrite_attr(bj2, bbin2, pr2, 'NORMAL', b2nrm)
        write_glb(bj2, bbin2, bake_path)
        print(f"wrote baked static blend {bake_path} ({os.path.getsize(bake_path)} bytes) at weight {weight}")

if __name__ == '__main__':
    main()
