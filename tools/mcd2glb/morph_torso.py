#!/usr/bin/env python3
"""morph_torso.py — torso-shape correction for crushed GLBs (numpy, no Blender).

The crush: the source game meshes carry a steep torso taper (lower ribs
narrower than the waist, chest pinched) that the converter faithfully
preserves. This morph widens the chest/upper torso to a natural athletic
V-taper — the same KIND of deformation 2K's own body-morph system applies
(chest/shoulders widened, waist preserved, smooth falloff). It is a shape
correction to the bind-pose mesh, not a scale: every vertex moves by a
height- and lateral-dependent amount, the skeleton/skin/UVs/textures are
untouched, and the result is verified by re-measurement.

Method (glTF coords: Y-up, X=width, Z=depth):
  h = (y - y_feet) / H_body  (fraction of M_Body height, 0=feet, 1=neck)
  height_factor(h): 0 below the hips, ramping to 1.0 at the chest,
                    fading back to 0 at the neck (control points below).
  lateral_factor(x): 1 at the centreline, fading to 0 at |x| >= 0.30 m
                     (torso only — arms/hands untouched, no seam because
                     the fade is smooth).
  x' = x * (1 + peak * hf * lf)
  z' = z * (1 + 0.5 * peak * hf * lf)   (depth widens half as much)
Normals are recomputed from the morphed triangles; POSITION accessor
min/max are updated. No structural change to the GLB.

Usage: python3 morph_torso.py <in.glb> <out.glb> [--peak 0.16]
"""
import json, struct, sys, math
import numpy as np

DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}

# height control points: (h, factor). Peak widening at the chest (0.72-0.76);
# waist (0.64) gets only ~30% of peak so the natural taper is kept.
HEIGHT_CURVE = [
    (0.00, 0.00), (0.55, 0.00), (0.60, 0.15), (0.64, 0.30),
    (0.68, 0.70), (0.72, 1.00), (0.76, 1.00), (0.80, 0.95),
    (0.85, 0.60), (0.90, 0.25), (0.95, 0.00), (1.00, 0.00),
]
LAT_FULL = 0.15   # |x| below this: full effect
LAT_ZERO = 0.30   # |x| above this: no scale effect
ARM_ZERO = 0.50   # |x| above this: no arm-seam offset either
# Arm-seam preservation (2026-11-22, Nakamura): the scale widening stops
# at |x|=0.30, but the torso edge moves outward ~2.5 cm — without moving
# the upper arms with it, the torso-arm seam stretches open into a visible
# armpit hole in the idle pose (the era build already had small gaps from
# the jacket removal; the morph widened them). Fix: translate the upper
# arm verts (|x| 0.30-0.50) outward by the torso edge's own displacement,
# fading to zero at the elbow, so the seam stays closed. A translation,
# not a scale — it does not lengthen the arm (X is the arm's length axis
# in T-pose). The shoulder joints stay put; the 2.5 cm shoulder offset is
# the correct broader-shoulder read for a wider chest.


def smoothstep(a, b, x):
    if x <= a:
        return 0.0
    if x >= b:
        return 1.0
    t = (x - a) / (b - a)
    return t * t * (3 - 2 * t)


def height_factor(h):
    if h <= HEIGHT_CURVE[0][0]:
        return HEIGHT_CURVE[0][1]
    for (h0, f0), (h1, f1) in zip(HEIGHT_CURVE, HEIGHT_CURVE[1:]):
        if h <= h1:
            t = smoothstep(h0, h1, h)
            return f0 + (f1 - f0) * t
    return HEIGHT_CURVE[-1][1]


def lateral_factor(x):
    ax = abs(x)
    if ax <= LAT_FULL:
        return 1.0
    if ax >= LAT_ZERO:
        return 0.0
    t = (ax - LAT_FULL) / (LAT_ZERO - LAT_FULL)
    return 1.0 - (t * t * (3 - 2 * t))


def load_glb(path):
    data = open(path, "rb").read()
    magic, ver, _l = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67 and ver == 2, path
    jlen, _jt = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    bin_data = bytearray()
    if off < len(data):
        blen, _bt = struct.unpack("<II", data[off:off + 8])
        bin_data = bytearray(data[off + 8:off + 8 + blen])
    return js, bin_data


def write_glb(path, js, bin_data):
    j = json.dumps(js, separators=(",", ":")).encode()
    j += b" " * (-len(j) % 4)
    b = bytes(bin_data) + b"\x00" * (-len(bin_data) % 4)
    total = 12 + 8 + len(j) + 8 + len(b)
    with open(path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(j), 0x4E4F534A))
        f.write(j)
        f.write(struct.pack("<II", len(b), 0x004E4942))
        f.write(b)


def acc_view(js, bin_data, idx):
    """Return (array, write_back_fn) for a VEC3 float32 accessor.
    Handles non-strided accessors (what mcd2glb/swap_part produce).
    Raises on strided accessors — the caller must handle those."""
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    assert bv.get("byteStride") in (None, 12), \
        f"accessor {idx}: strided ({bv.get('byteStride')}) — unsupported"
    assert a["componentType"] == 5126 and a["type"] == "VEC3", \
        f"accessor {idx}: not VEC3 float32"
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"]
    arr = np.frombuffer(bin_data, dtype=np.float32,
                        count=n * 3, offset=off).reshape(n, 3).copy()

    def write_back(new):
        # Byte-slice safety (AGENTS.md 2026-11-23): slice-assign ONLY
        # with a RHS whose length EXACTLY equals the slice length.
        # The old form `bin_data[off:off+new.nbytes] =
        # new.astype(np.float32).tobytes()` is a latent bomb: if `new`
        # is ever float64, nbytes is 2x the float32 payload and the
        # slice assignment SHRINKS the buffer, shifting every later
        # bufferView (jean_martin.glb lost 39,456 bytes this way).
        # Compute the bytes first, assert the length, then assign.
        raw = np.ascontiguousarray(new, dtype=np.float32).tobytes()
        assert len(raw) == n * 12, (
            f"byte length mismatch: {len(raw)} != {n * 12} "
            f"(accessor {idx}) — refusing to write")
        bin_data[off:off + len(raw)] = raw
    return arr, write_back


def recompute_normals(pos, idx):
    """Per-vertex normals from triangles (area-weighted, normalized)."""
    nrm = np.zeros_like(pos, dtype=np.float64)
    idx = idx.reshape(-1, 3)
    tris = pos[idx]  # (T,3,3)
    e1 = tris[:, 1] - tris[:, 0]
    e2 = tris[:, 2] - tris[:, 0]
    fn = np.cross(e1, e2)  # area-weighted face normals
    np.add.at(nrm, idx[:, 0], fn)
    np.add.at(nrm, idx[:, 1], fn)
    np.add.at(nrm, idx[:, 2], fn)
    lens = np.linalg.norm(nrm, axis=1, keepdims=True)
    lens[lens == 0] = 1.0
    return (nrm / lens).astype(np.float32)


def main():
    argv = sys.argv[1:]
    in_path, out_path = argv[0], argv[1]
    peak = 0.16
    if "--peak" in argv:
        peak = float(argv[argv.index("--peak") + 1])
    js, bin_data = load_glb(in_path)
    # Height reference: feet-to-NECK Y range (glTF Y-up). The morph curve
    # is calibrated to that span — using feet-to-head-top would push the
    # chest peak into the shoulders and widen the jaw.
    y_override = None
    if "--y-range" in argv:
        i = argv.index("--y-range")
        y_override = (float(argv[i + 1]), float(argv[i + 2]))
    if y_override:
        y_feet, y_neck = y_override
        print(f"  height ref: explicit Y [{y_feet:.3f}, {y_neck:.3f}]")
    else:
        body_mesh = next((m for m in js["meshes"]
                          if m["name"] == "M_Body"), None)
        if body_mesh is not None:
            bpos, _ = acc_view(
                js, bin_data,
                body_mesh["primitives"][0]["attributes"]["POSITION"])
            y_feet, y_neck = (float(bpos[:, 1].min()),
                              float(bpos[:, 1].max()))
        else:
            # No M_Body (e.g. 2K19 YOBJ splits: sub*_skin). Use the union
            # of meshes whose top is below the global top minus 0.15 m —
            # that excludes head/hair/eyes and keeps torso+legs+gear.
            all_max = -1e9
            mesh_pos = []
            for m in js["meshes"]:
                p, _ = acc_view(js, bin_data,
                                m["primitives"][0]["attributes"]["POSITION"])
                mesh_pos.append(p)
                all_max = max(all_max, float(p[:, 1].max()))
            # Keep body meshes: top below the global top (excludes hair/
            # head-top) AND bottom below the head line (excludes mouth/
            # eye/head-detail meshes that sit entirely in the head).
            ys = np.concatenate([
                p[:, 1] for p in mesh_pos
                if float(p[:, 1].max()) < all_max - 0.15
                and float(p[:, 1].min()) < all_max - 0.45])
            y_feet, y_neck = float(ys.min()), float(ys.max())
    H = y_neck - y_feet
    print(f"  height ref: M_Body Y [{y_feet:.3f}, {y_neck:.3f}] H={H:.3f} "
          f"peak={peak}")
    # Vectorized factor tables over height (101 steps) for speed.
    hs = np.linspace(0, 1, 101)
    hf_table = np.array([height_factor(float(h)) for h in hs])

    def hf_of(h):
        return np.interp(h, hs, hf_table)

    # Torso half-width per height band (for the arm-seam offset): max |x|
    # of torso verts (|x| < LAT_ZERO, h < 0.95) across all meshes.
    hw = np.zeros(101)
    cnt = np.zeros(101, dtype=int)
    for mesh in js["meshes"]:
        for pr in mesh["primitives"]:
            if "POSITION" not in pr["attributes"]:
                continue
            p, _ = acc_view(js, bin_data, pr["attributes"]["POSITION"])
            hh = (p[:, 1] - y_feet) / H
            sel = (np.abs(p[:, 0]) < LAT_ZERO) & (hh > 0.0) & (hh < 0.95)
            if not sel.any():
                continue
            bi = np.clip((hh[sel] * 100).astype(int), 0, 100)
            np.maximum.at(hw, bi, np.abs(p[sel, 0]))
            np.add.at(cnt, bi, 1)
    # fill empty bands by interpolation
    have = cnt > 0
    if have.sum() >= 2:
        hw = np.interp(hs, hs[have], hw[have])
    print(f"  torso half-width at chest (h=0.72): {hw[72]:.3f} m")

    def edge_disp(h):
        """Torso edge X displacement at height fraction h."""
        hw_h = np.interp(h, hs, hw)
        lf = np.array([lateral_factor(float(v)) for v in np.atleast_1d(hw_h)])
        return hw_h * peak * hf_of(h) * lf

    moved_total = 0
    max_move = 0.0
    for mesh in js["meshes"]:
        for pr in mesh["primitives"]:
            attrs = pr["attributes"]
            if "POSITION" not in attrs:
                continue
            pos, wb_pos = acc_view(js, bin_data, attrs["POSITION"])
            h = (pos[:, 1] - y_feet) / H
            hf = hf_of(np.clip(h, 0, 1))
            ax = np.abs(pos[:, 0])
            lf = np.ones_like(ax)
            mid = (ax > LAT_FULL) & (ax < LAT_ZERO)
            t = (ax[mid] - LAT_FULL) / (LAT_ZERO - LAT_FULL)
            lf[mid] = 1.0 - (t * t * (3 - 2 * t))
            lf[ax >= LAT_ZERO] = 0.0
            f = peak * hf * lf
            new = pos.copy()
            new[:, 0] = pos[:, 0] * (1.0 + f)
            new[:, 2] = pos[:, 2] * (1.0 + 0.5 * f)
            # arm-seam offset: upper-arm verts move outward with the torso
            # edge so the armpit seam stays closed (see ARM_ZERO note).
            arm = (ax > LAT_ZERO) & (ax < ARM_ZERO)
            if arm.any():
                t = (ax[arm] - LAT_ZERO) / (ARM_ZERO - LAT_ZERO)
                fade = 1.0 - (t * t * (3 - 2 * t))
                ed = edge_disp(np.clip(h[arm], 0, 1))
                new[arm, 0] = pos[arm, 0] + np.sign(pos[arm, 0]) * ed * fade
                new[arm, 2] = pos[arm, 2] * (
                    1.0 + 0.5 * peak * hf[arm] * fade)
            moved = np.abs(new - pos).max(axis=1)
            moved_total += int((moved > 1e-6).sum())
            max_move = max(max_move, float(moved.max()))
            wb_pos(new)
            # update POSITION accessor min/max
            acc = js["accessors"][attrs["POSITION"]]
            acc["min"] = [round(float(v), 6) for v in new.min(axis=0)]
            acc["max"] = [round(float(v), 6) for v in new.max(axis=0)]
            # Recompute normals ONLY if this mesh actually moved. Unmoved
            # meshes keep their authored normals: the DIMMA mask has
            # mixed winding that its stored normals compensate for, and
            # a blind recompute from winding flips 756/4684 of its tris
            # (gate A5 99.65% -> 98.75%, below the 99% threshold).
            n_moved_here = int((moved > 1e-6).sum())
            if n_moved_here and "NORMAL" in attrs and "indices" in pr:
                ia = js["accessors"][pr["indices"]]
                ibv = js["bufferViews"][ia["bufferView"]]
                ioff = ibv.get("byteOffset", 0) + ia.get("byteOffset", 0)
                idt = DT[ia["componentType"]]
                idx = np.frombuffer(bin_data, dtype=idt,
                                    count=ia["count"], offset=ioff).astype(np.int64)
                nrm = recompute_normals(new.astype(np.float64), idx)
                _, wb_nrm = acc_view(js, bin_data, attrs["NORMAL"])
                wb_nrm(nrm)
    write_glb(out_path, js, bin_data)
    print(f"  morphed {moved_total} verts, max move {max_move*100:.1f} cm")
    print(f"wrote {out_path} ({len(bin_data)} bytes bin)")


if __name__ == "__main__":
    main()
