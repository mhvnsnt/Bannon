#!/usr/bin/env python3
"""inflate_hawk_gear.py — repair buried gear on the Hawk RING variant.

PROBLEM (found by look-check 2026-11-22): the ring variant's elbowpads
(sub18/19) and kneepads (sub23/24) are INVISIBLE in renders. Numeric proof:
at the elbow, pad radius mean 0.049m vs arm-skin radius mean 0.066m — the
pads sit 17mm INSIDE the arm. At the knee, kneepad radius mean 0.049-0.051m
vs tights radius 0.080m — buried 30mm under the tights. The defect is in the
RAW 0000.yobj conversion (not the merge/repair): matt2282p's pads were built
for a thinner body than Hawk's. Precedent: Prince Albert TNA (wave3h, renders
fine) has pad radius 0.066 vs skin 0.063 — pads sit ~3mm PROUD.

FIX: radially inflate each buried gear mesh around its limb axis so it sits
~4mm proud of the reference surface (skin for elbowpads, tights for
kneepads), per-station along the limb (bin by X for arms, by Y for legs).
Shape/texture/UVs/skinning untouched; only POSITION values change, in place
(same byte length). Arm accessories (sub20/21) are already proud (0.058 vs
0.050) and are left alone; the entrance variant needs no repair (all its
gear renders).

OUTCOME — REVERTED 2026-11-22: BOTH inflation versions rendered ragged.
The per-station-offset version stair-stepped the surface; the uniform-scale
version (this file's final form) still rendered torn, with holes and
floating fragments. Root cause, proven by component analysis: the pad
meshes are OPEN SHELLS (C-shaped, not closed tubes) with DETACHED trim
bits (sub18/19: 3 components — main 463 verts + 23 + 20 at the ends;
sub23/24: 6 components). Inflating an open shell + loose bits just makes
the shredding visible. The shipped ring GLB is the PRE-INFLATION state
(buried pads, invisible, clean bare-armed render; the gate passes 7/7).
This script is kept as the record of the attempt — do NOT re-apply it
without first closing the shells / removing the trim bits.

Usage: python3 inflate_hawk_gear.py
Writes converted-textured/iron_tusk_hawk_nwa.glb in place (backs up the
pre-inflation file to staging/ first).
"""
import json, struct, sys, shutil, os
import numpy as np

sys.path.insert(0, os.path.join(os.path.dirname(__file__), 'tools', 'mcd2glb'))
from verify_gate import load_glb, accessor_data

WORK = os.path.dirname(os.path.abspath(__file__))
GLB = os.path.join(WORK, 'converted-textured', 'iron_tusk_hawk_nwa.glb')
BACKUP = os.path.join(WORK, 'staging', 'iron_tusk_hawk_nwa_pre_inflate.glb')

# (gear mesh, reference mesh, limb axis: 'x' for arms, 'y' for legs, lift in m)
REPAIRS = [
    ('sub18_yCS_gear', 'sub02_yCS_skin', 'x', 0.004),   # R elbowpad vs upper-arm skin
    ('sub19_yCS_gear', 'sub03_yCS_skin', 'x', 0.004),   # L elbowpad vs upper-arm skin
    ('sub23_yCS_gear', 'sub00_yCS_gear', 'y', 0.004),   # R kneepad vs tights (5606 mesh)
    ('sub24_yCS_gear', 'sub00_yCS_gear', 'y', 0.004),   # L kneepad vs tights
]

def bin_radius(ref, axis, lo, hi, bins=12):
    """Mean radial distance of ref verts from the limb axis, per station bin.
    Returns (bin_edges, bin_centers_yz_or_xz, bin_radii)."""
    ax = 0 if axis == 'x' else 1
    o1, o2 = (1, 2) if axis == 'x' else (0, 2)
    stations = ref[:, ax]
    edges = np.linspace(lo, hi, bins + 1)
    centers = np.zeros((bins, 2)); radii = np.zeros(bins); maxima = np.zeros(bins); counts = np.zeros(bins, int)
    for i in range(bins):
        sel = ref[(stations >= edges[i]) & (stations < edges[i + 1] if i < bins - 1 else stations <= edges[i + 1])]
        if len(sel) == 0:
            continue
        c = sel[:, [o1, o2]].mean(axis=0)
        r = np.sqrt(((sel[:, [o1, o2]] - c) ** 2).sum(axis=1))
        centers[i] = c; radii[i] = r.mean(); maxima[i] = r.max(); counts[i] = len(sel)
    # fill empty bins by nearest neighbour
    good = counts > 0
    for i in range(bins):
        if not good[i]:
            j = np.argmin(np.abs(np.where(good)[0] - i)) if good.any() else 0
            src = np.where(good)[0][j]
            centers[i] = centers[src]; radii[i] = radii[src]; maxima[i] = maxima[src]
    return edges, centers, radii, maxima

def main():
    os.makedirs(os.path.dirname(BACKUP), exist_ok=True)
    if not os.path.exists(BACKUP):
        shutil.copy2(GLB, BACKUP)
        print('backup ->', BACKUP)
    raw = bytearray(open(GLB, 'rb').read())
    jlen = struct.unpack_from('<I', raw, 12)[0]
    js = json.loads(raw[20:20 + jlen])
    bin_off = 20 + jlen + 8
    meshes = {}
    for mi, m in enumerate(js['meshes']):
        meshes.setdefault(m['name'], []).append((mi, m))
    binary = bytes(raw[bin_off:])

    def pos_of(name):
        mi, m = meshes[name][0]
        prim = m['primitives'][0]
        return np.array(accessor_data(js, binary, prim['attributes']['POSITION']), dtype=np.float64)

    def write_pos(name, newpos):
        mi, m = meshes[name][0]
        prim = m['primitives'][0]
        acc = js['accessors'][prim['attributes']['POSITION']]
        bv = js['bufferViews'][acc['bufferView']]
        off = bin_off + bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
        arr = np.asarray(newpos, dtype='<f4')
        raw[off:off + arr.nbytes] = arr.tobytes()
        acc['min'] = [round(float(x), 6) for x in arr.min(axis=0)]
        acc['max'] = [round(float(x), 6) for x in arr.max(axis=0)]

    for gear_name, ref_name, axis, lift in REPAIRS:
        gear = pos_of(gear_name)
        ref = pos_of(ref_name)
        # restrict ref to the gear's side of the body (same X sign for legs;
        # arms are already single-side meshes)
        if axis == 'y':
            side = np.sign(gear[:, 0].mean())
            ref = ref[np.sign(ref[:, 0]) == side]
        ax = 0 if axis == 'x' else 1
        o1, o2 = (1, 2) if axis == 'x' else (0, 2)
        lo, hi = gear[:, ax].min(), gear[:, ax].max()
        edges, centers, radii, maxima = bin_radius(ref, axis, lo, hi)
        new = gear.copy()
        # UNIFORM radial scale per mesh: the worst station sets one scale
        # for the whole mesh, so the pad's profile is preserved exactly
        # (the per-station-offset version stair-stepped the surface and
        # the pads rendered ragged/torn). Scale = max over stations of
        # (ref MAX radius + lift) / pad MAX radius at that station.
        scale = 1.0
        for b in range(len(radii)):
            sel = (gear[:, ax] >= edges[b]) & (gear[:, ax] < edges[b + 1] if b < len(radii) - 1 else gear[:, ax] <= edges[b + 1])
            if not sel.any():
                continue
            c = centers[b]
            pr = np.linalg.norm(gear[sel][:, [o1, o2]] - c, axis=1)
            if pr.max() > 1e-6:
                scale = max(scale, (maxima[b] + lift) / pr.max())
        scale = min(scale, 2.0)
        for vi, v in enumerate(gear):
            b = min(int((v[ax] - lo) / (hi - lo + 1e-9) * len(radii)), len(radii) - 1)
            c = centers[b]
            radial = v[[o1, o2]] - c
            new[vi, [o1, o2]] = c + radial * scale
        write_pos(gear_name, new)
        print(f'{gear_name}: verts={len(gear)} uniform radial scale={scale:.3f} '
              f'(outer -> ref max + {lift*1000:.0f}mm at worst station)')

    # rewrite JSON chunk (lengths unchanged — min/max strings may differ in
    # length, so rebuild the GLB container like recolor does)
    new_json = json.dumps(js, separators=(',', ':')).encode()
    pad = (-len(new_json)) % 4
    new_json += b' ' * pad
    bin_len = len(raw) - bin_off
    bin_pad = (-bin_len) % 4
    out = bytearray()
    out += struct.pack('<III', 0x46546C67, 2, 12 + 8 + len(new_json) + 8 + bin_len + bin_pad)
    out += struct.pack('<II', len(new_json), 0x4E4F534A) + new_json
    out += struct.pack('<II', bin_len + bin_pad, 0x004E4942) + raw[bin_off:] + b'\x00' * bin_pad
    open(GLB, 'wb').write(out)
    print('wrote', GLB, len(out), 'bytes')

if __name__ == '__main__':
    main()
