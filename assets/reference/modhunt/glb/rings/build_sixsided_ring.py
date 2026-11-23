#!/usr/bin/env python3
"""Build Bannon's six-sided (hexagonal) ring as a GLB.

Original procedural geometry (mod-content-hunt lane, 2026-11-19), built from
published real-world dimensions of the TNA-style hexagonal ring:
- 18 ft corner-to-corner inside the ropes (TNA used an 18 ft ring vs WWE's
  20 ft; Wikipedia "Wrestling ring"), i.e. 9 ft (274.3 cm) per side.
- Mat 40 in (101.6 cm) above the floor; apron extends 12 in (30.5 cm)
  beyond the ropes; 3 ropes at 20/38/56 in; 6 posts, 6 in dia, 60 in
  above the mat - the same heights Bannon already uses for four-sided rings
  (BannonArenaDefinition.h defaults).
- Hexagon oriented flat-top: two sides face hardcam/stage (flat sides at
  +/-Z), corners at 0/60/120/180/240/300 deg. Ring centred at origin,
  Y-up, metres - the same convention as the A1 2K19 arena GLBs.

Meshes: mat (hex prism top), skirt (hex prism sides), posts (6 cylinders),
ropes (3 tiers x 6 sides, thin cylinders), turnbuckle pads (6 boxes),
steel steps (3 boxes). Untextured PBR colours (Bannon orange accent),
same as the A1 GLBs.
"""
import json
import math
import struct

import numpy as np

OUT = "sixsided_ring.glb"

# --- dimensions (metres) ---
SIDE = 2.7432            # 9 ft per side (18 ft corner-to-corner)
APRON = 0.3048           # 12 in apron beyond the ropes
MAT_H = 1.016            # 40 in mat height
SKIRT_H = 0.95           # skirt from floor to just under the mat top
MAT_THICK = 0.10         # mat slab thickness
ROPE_H = [0.508, 0.965, 1.422]   # 20/38/56 in above the mat
ROPE_R = 0.016           # rope radius (3.2 cm dia)
POST_R = 0.076           # post radius (15.2 cm dia)
POST_H = 1.52            # 60 in above the mat
PAD = 0.22               # turnbuckle pad box size

# Hexagon corners: flat-top orientation (flat sides face +/-Z, i.e. stage/hardcam).
# Corner angles at 0, 60, ... 300 deg measured from +X in XZ plane.
def hex_corners(radius):
    return [(radius * math.cos(math.radians(60 * i)),
             radius * math.sin(math.radians(60 * i))) for i in range(6)]

# Regular hexagon: side length == circumradius.
ROPE_R_HEX = SIDE                    # ropes run corner to corner
OUTER_R = SIDE + APRON / math.cos(math.radians(30))  # apron extends 30.5cm past ropes (apothem-based)
INNER = hex_corners(ROPE_R_HEX)
OUTER = hex_corners(OUTER_R)

# ---------------------------------------------------------------- mesh helpers
class Mesh:
    def __init__(self, name, mat):
        self.name = name
        self.mat = mat
        self.pos = []
        self.nrm = []
        self.idx = []

    def add_tri(self, a, b, c):
        base = len(self.pos)
        for p in (a, b, c):
            self.pos.append(p)
        # flat normal
        u = np.array(b) - np.array(a)
        v = np.array(c) - np.array(a)
        n = np.cross(u, v)
        ln = np.linalg.norm(n)
        n = n / ln if ln else np.array([0.0, 1.0, 0.0])
        for _ in range(3):
            self.nrm.append(tuple(n))
        self.idx += [base, base + 1, base + 2]

    def add_quad(self, a, b, c, d):
        self.add_tri(a, b, c)
        self.add_tri(a, c, d)

    def add_box(self, cx, cy, cz, sx, sy, sz, yaw=0.0):
        hx, hy, hz = sx / 2, sy / 2, sz / 2
        cs, sn = math.cos(yaw), math.sin(yaw)
        def t(x, y, z):
            rx = x * cs - z * sn
            rz = x * sn + z * cs
            return (cx + rx, cy + y, cz + rz)
        v = [t(-hx, -hy, -hz), t(hx, -hy, -hz), t(hx, -hy, hz), t(-hx, -hy, hz),
             t(-hx, hy, -hz), t(hx, hy, -hz), t(hx, hy, hz), t(-hx, hy, hz)]
        self.add_quad(v[0], v[1], v[2], v[3])  # bottom
        self.add_quad(v[4], v[7], v[6], v[5])  # top
        self.add_quad(v[0], v[4], v[5], v[1])  # -z
        self.add_quad(v[1], v[5], v[6], v[2])  # +x
        self.add_quad(v[2], v[6], v[7], v[3])  # +z
        self.add_quad(v[3], v[7], v[4], v[0])  # -x

    def add_cylinder(self, p0, p1, r, seg=10):
        """Cylinder between two points (Y-up), with caps."""
        p0, p1 = np.array(p0, float), np.array(p1, float)
        axis = p1 - p0
        ln = np.linalg.norm(axis)
        axis /= ln
        # orthonormal basis
        up = np.array([0.0, 1.0, 0.0]) if abs(axis[1]) < 0.9 else np.array([1.0, 0.0, 0.0])
        e1 = np.cross(axis, up); e1 /= np.linalg.norm(e1)
        e2 = np.cross(axis, e1)
        ring0, ring1 = [], []
        for i in range(seg):
            a = 2 * math.pi * i / seg
            d = e1 * math.cos(a) * r + e2 * math.sin(a) * r
            ring0.append(tuple(p0 + d))
            ring1.append(tuple(p1 + d))
        for i in range(seg):
            j = (i + 1) % seg
            self.add_quad(ring0[i], ring0[j], ring1[j], ring1[i])
        # caps (fan around centre points)
        c0, c1 = tuple(p0), tuple(p1)
        for i in range(seg):
            j = (i + 1) % seg
            self.add_tri(c0, ring0[j], ring0[i])
            self.add_tri(c1, ring1[i], ring1[j])

    def add_prism(self, corners, y0, y1, cap_top=True, cap_bottom=True):
        """Vertical prism from a 2D polygon (XZ), y0..y1."""
        n = len(corners)
        top = [(x, y1, z) for x, z in corners]
        bot = [(x, y0, z) for x, z in corners]
        for i in range(n):
            j = (i + 1) % n
            self.add_quad(bot[i], bot[j], top[j], top[i])
        if cap_top:
            c = (0.0, y1, 0.0)
            for i in range(n):
                j = (i + 1) % n
                self.add_tri(c, top[j], top[i])
        if cap_bottom:
            c = (0.0, y0, 0.0)
            for i in range(n):
                j = (i + 1) % n
                self.add_tri(c, bot[i], bot[j])

# ---------------------------------------------------------------- build meshes
# Mat slab: hexagon prism, top at MAT_H.
mat = Mesh("mat", 0)
mat.add_prism(OUTER, MAT_H - MAT_THICK, MAT_H)
# Skirt: hexagon prism from floor to under the mat.
skirt = Mesh("skirt", 1)
skirt.add_prism(OUTER, 0.0, MAT_H - MAT_THICK, cap_top=False, cap_bottom=False)
# Posts: 6 cylinders at the rope-hexagon corners, from mat to POST_H above.
posts = Mesh("posts", 2)
for (x, z) in INNER:
    posts.add_cylinder((x, MAT_H, z), (x, MAT_H + POST_H, z), POST_R, seg=12)
# Turnbuckle pads: boxes at each post, centred on the middle rope height.
pads = Mesh("turnbuckle_pads", 3)
for (x, z) in INNER:
    yaw = math.atan2(x, z)
    pads.add_box(x, MAT_H + ROPE_H[1], z, PAD, PAD * 1.4, PAD * 0.7, yaw=yaw)
# Ropes: 3 tiers, 6 sides each, between adjacent posts.
ropes = Mesh("ropes", 3)
for h in ROPE_H:
    for i in range(6):
        a = INNER[i]
        b = INNER[(i + 1) % 6]
        ropes.add_cylinder((a[0], MAT_H + h, a[1]), (b[0], MAT_H + h, b[1]), ROPE_R, seg=6)
# Steel steps: 3 steps on the hardcam side (flat side at -Z... place at +X flat side).
steps = Mesh("steel_steps", 2)
# Flat side midpoints: side 0 is between corners 0 and 1 (angle 30 deg).
mx = (INNER[0][0] + INNER[1][0]) / 2
mz = (INNER[0][1] + INNER[1][1]) / 2
# Outward direction for that side:
ox, oz = mx / math.hypot(mx, mz), mz / math.hypot(mx, mz)
# Steps ascend TOWARD the ring: the tallest step sits nearest the apron
# (the 2K stairs GLB has its tall end toward the ring centre). The old
# order put the 0.30 m step nearest the apron and the 0.90 m step
# farthest out — a staircase climbing away from the ring. Same fix
# applies to ~/workspace/bannon-rings-6-8/build_rings.py, which copied
# this order into all five six/eight-sided GLBs: rebuild them after.
for k, (w, hh) in enumerate([(0.5, 0.90), (0.7, 0.60), (0.9, 0.30)]):
    d = OUTER_R + 0.35 + k * 0.28
    steps.add_box(ox * d, hh / 2, oz * d, w, hh, 0.28, yaw=math.atan2(ox, oz))

meshes = [mat, skirt, posts, pads, ropes, steps]

# ---------------------------------------------------------------- GLB writer
MATERIALS = [
    {"name": "mat_canvas", "pbrMetallicRoughness": {"baseColorFactor": [0.16, 0.13, 0.11, 1.0], "metallicFactor": 0.0, "roughnessFactor": 0.9}},
    {"name": "skirt", "pbrMetallicRoughness": {"baseColorFactor": [0.12, 0.12, 0.14, 1.0], "metallicFactor": 0.0, "roughnessFactor": 0.85}},
    {"name": "steel", "pbrMetallicRoughness": {"baseColorFactor": [0.55, 0.56, 0.60, 1.0], "metallicFactor": 0.9, "roughnessFactor": 0.35}},
    {"name": "bannon_orange", "pbrMetallicRoughness": {"baseColorFactor": [1.0, 0.48, 0.10, 1.0], "metallicFactor": 0.0, "roughnessFactor": 0.6}},
]

def build_glb(meshes, out_path):
    bin_data = bytearray()
    buffer_views = []
    accessors = []
    gltf_meshes = []
    nodes = []
    for mi, m in enumerate(meshes):
        pos = np.array(m.pos, dtype="<f4")
        nrm = np.array(m.nrm, dtype="<f4")
        idx = np.array(m.idx, dtype="<I")
        # POSITION
        off = len(bin_data)
        bin_data += pos.tobytes()
        buffer_views.append({"buffer": 0, "byteOffset": off, "byteLength": len(pos.tobytes())})
        accessors.append({"bufferView": len(buffer_views) - 1, "componentType": 5126,
                          "count": len(pos), "type": "VEC3",
                          "min": pos.min(axis=0).tolist(), "max": pos.max(axis=0).tolist()})
        pos_acc = len(accessors) - 1
        # NORMAL
        off = len(bin_data)
        bin_data += nrm.tobytes()
        buffer_views.append({"buffer": 0, "byteOffset": off, "byteLength": len(nrm.tobytes())})
        accessors.append({"bufferView": len(buffer_views) - 1, "componentType": 5126,
                          "count": len(nrm), "type": "VEC3"})
        nrm_acc = len(accessors) - 1
        # INDICES
        off = len(bin_data)
        bin_data += idx.tobytes()
        buffer_views.append({"buffer": 0, "byteOffset": off, "byteLength": len(idx.tobytes())})
        accessors.append({"bufferView": len(buffer_views) - 1, "componentType": 5125,
                          "count": len(idx), "type": "SCALAR"})
        idx_acc = len(accessors) - 1
        gltf_meshes.append({"name": m.name, "primitives": [{
            "attributes": {"POSITION": pos_acc, "NORMAL": nrm_acc},
            "indices": idx_acc, "material": m.mat, "mode": 4}]})
        nodes.append({"mesh": mi, "name": m.name})
    # pad BIN to 4 bytes
    while len(bin_data) % 4:
        bin_data += b"\x00"
    gltf = {
        "asset": {"version": "2.0", "generator": "bannon-mod-content-hunt build_sixsided_ring.py"},
        "scene": 0,
        "scenes": [{"nodes": list(range(len(nodes)))}],
        "nodes": nodes,
        "meshes": gltf_meshes,
        "materials": MATERIALS,
        "accessors": accessors,
        "bufferViews": buffer_views,
        "buffers": [{"byteLength": len(bin_data)}],
    }
    json_bytes = json.dumps(gltf, separators=(",", ":")).encode()
    while len(json_bytes) % 4:
        json_bytes += b" "
    total = 12 + 8 + len(json_bytes) + 8 + len(bin_data)
    with open(out_path, "wb") as f:
        f.write(b"glTF" + struct.pack("<II", 2, total))
        f.write(struct.pack("<II", len(json_bytes), 0x4E4F534A))
        f.write(json_bytes)
        f.write(struct.pack("<II", len(bin_data), 0x004E4942))
        f.write(bin_data)
    nv = sum(len(m.pos) for m in meshes)
    nt = sum(len(m.idx) // 3 for m in meshes)
    print(f"wrote {out_path}: {len(meshes)} meshes, {nv} verts, {nt} tris, {total} bytes")
    for m in meshes:
        print(f"  {m.name}: {len(m.pos)} verts, {len(m.idx)//3} tris")

if __name__ == "__main__":
    build_glb(meshes, OUT)
