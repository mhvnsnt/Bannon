#!/usr/bin/env python3
"""Build six-sided and eight-sided wrestling rings as GLBs.

Generalisation of Bannon's build_sixsided_ring.py
(assets/reference/modhunt/glb/rings/build_sixsided_ring.py, SHA 6f445e4f,
mod-content-hunt lane 2026-11-19) to N sides, with colour variants.

Dimensions (metres), Y-up, ring centred at origin:
- 6-sided: TNA/AAA dimensions from the repo script — 18 ft (5.486 m)
  corner-to-corner inside the ropes, i.e. 9 ft (2.7432 m) per side;
  mat 40 in (1.016 m) above the floor; apron 12 in (0.3048 m) beyond
  the ropes; 3 ropes at 20/38/56 in; posts 6 in dia, 60 in above mat.
  Flat-top hexagon: corners at 0/60/.../300 deg, flat sides at +/-Z.
- 8-sided: UFC-octagon diameter, 30 ft (9.144 m) corner-to-corner,
  side = 9.144 * sin(pi/8) = 3.499 m. Same mat/rope/post heights as
  the 6-sided ring (Bannon 2K26 scale: mat top 1.067 m — the 6-sided
  script uses 1.016 m; the 8-sided build uses the 2K26 1.067 m so it
  matches the live ring kit).

Variants:
- sixsided_aaa:    the AAA mod look from the Oct 2026 footage — bright
  yellow mat (BARDAHL branding in the video), turquoise ropes.
- sixsided_impact: the IMPACT mod look — dark mat, blue ropes.
- sixsided_bannon: the repo script's own look — Bannon orange accent.
- eightsided_ring: roped eight-sided ring (OCTAGON / IRONDOJO slot).
- eightsided_cage: same octagon, chain-link fence panels instead of
  ropes (UFC-style octagon cage, OCTAGON's book house form).

No mod file was downloaded for the 2K26 six-sided mod: it is
ChucketCharls64's, Patreon early access ($5/mo starting, Discord
#early-access-mods), no public download found 2026-11-22. These GLBs
are Bannon-built geometry to the mod's published dimensions and the
footage's colours, labelled as such — not the mod's files.
The Def Jam Vendetta recomp's real six-sided ring (GPL-3.0,
standard/arenas/THE FACE CLUB SIX SIDES/model.arena + arena.json)
is the other real source in hand; its parameters (6 sides, rope
distance 35 dm, mat height 10.5 dm, rope heights 24.1/19.3/14.5 dm)
agree with the TNA dimensions used here.
"""
import json
import math
import struct

import numpy as np

OUT_DIR = "/home/hatch/workspace/bannon-rings-6-8/glb"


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
            return (cx + x * cs - z * sn, cy + y, cz + x * sn + z * cs)

        v = [t(-hx, -hy, -hz), t(hx, -hy, -hz), t(hx, -hy, hz), t(-hx, -hy, hz),
             t(-hx, hy, -hz), t(hx, hy, -hz), t(hx, hy, hz), t(-hx, hy, hz)]
        self.add_quad(v[0], v[1], v[2], v[3])
        self.add_quad(v[4], v[7], v[6], v[5])
        self.add_quad(v[0], v[4], v[5], v[1])
        self.add_quad(v[1], v[5], v[6], v[2])
        self.add_quad(v[2], v[6], v[7], v[3])
        self.add_quad(v[3], v[7], v[4], v[0])

    def add_cylinder(self, p0, p1, r, seg=10):
        p0, p1 = np.array(p0, float), np.array(p1, float)
        axis = p1 - p0
        ln = np.linalg.norm(axis)
        axis /= ln
        up = np.array([0.0, 1.0, 0.0]) if abs(axis[1]) < 0.9 else np.array([1.0, 0.0, 0.0])
        e1 = np.cross(axis, up)
        e1 /= np.linalg.norm(e1)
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
        c0, c1 = tuple(p0), tuple(p1)
        for i in range(seg):
            j = (i + 1) % seg
            self.add_tri(c0, ring0[j], ring0[i])
            self.add_tri(c1, ring1[i], ring1[j])

    def add_prism(self, corners, y0, y1, cap_top=True, cap_bottom=True):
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


def mat_factor(rgb):
    return [c / 255.0 for c in rgb] + [1.0]


def build_ring(n_sides, side, mat_h, colours, cage=False):
    """colours: dict mat, skirt, steel, rope, pad (RGB tuples)."""
    rope_h = [0.508, 0.965, 1.422]          # 20/38/56 in above the mat
    rope_r = 0.016
    post_r = 0.076
    post_h = 1.52                            # 60 in above the mat
    apron = 0.3048                           # 12 in beyond the ropes
    skirt_h = mat_h - 0.10
    # Regular polygon: side = 2 * R * sin(pi/n)
    rope_r_hex = side / (2 * math.sin(math.pi / n_sides))
    outer_r = rope_r_hex + apron / math.cos(math.pi / n_sides)

    def corners(radius):
        return [(radius * math.cos(2 * math.pi * i / n_sides),
                 radius * math.sin(2 * math.pi * i / n_sides))
                for i in range(n_sides)]

    inner = corners(rope_r_hex)
    outer = corners(outer_r)
    mat = Mesh("mat", 0)
    mat.add_prism(outer, mat_h - 0.10, mat_h)
    skirt = Mesh("skirt", 1)
    skirt.add_prism(outer, 0.0, skirt_h, cap_top=False, cap_bottom=False)
    posts = Mesh("posts", 2)
    for (x, z) in inner:
        posts.add_cylinder((x, mat_h, z), (x, mat_h + post_h, z), post_r, seg=12)
    pads = Mesh("turnbuckle_pads", 4)
    covers = Mesh("turnbuckle_covers", 4)
    # 2K26 has 3 pads per post (12 total), one at each rope height: a flat
    # square plate 0.427 x 0.09 x 0.427 centred on the post, so the post
    # passes through it and the rope ends terminate inside it. Square, so
    # yaw cannot mis-face it. Plus a cover box 0.249 x 0.231 x 0.253 at
    # each height, also centred on the post, enclosing the rope junction.
    # (Was: ONE 0.22 x 0.308 x 0.154 box per post at the middle height
    # only, yawed atan2(x,z) — the top and bottom ropes passed through
    # bare air at every post, and the pad's thin axis faced 45 deg off
    # on diagonal corners. See bannon-ringkit-turnbuckle-fix.md.)
    for (x, z) in inner:
        for h in rope_h:
            pads.add_box(x, mat_h + h, z, 0.427, 0.09, 0.427)
            covers.add_box(x, mat_h + h, z, 0.249, 0.231, 0.253)
    if cage:
        fence = Mesh("cage_fence", 5)
        for i in range(n_sides):
            a, b = inner[i], inner[(i + 1) % n_sides]
            mx, mz = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
            length = math.hypot(b[0] - a[0], b[1] - a[1])
            # box length axis is local +X, which yaw maps to (cos yaw, sin yaw)
            # in XZ — so yaw must be atan2(dz, dx) of the side direction.
            yaw = math.atan2(b[1] - a[1], b[0] - a[0])
            # fence panel: 2.4 m high, thin, centred on the side
            fence.add_box(mx, mat_h + 1.2, mz, length, 2.4, 0.04, yaw=yaw)
        meshes = [mat, skirt, posts, pads, covers, fence]
    else:
        ropes = Mesh("ropes", 3)
        for h in rope_h:
            for i in range(n_sides):
                a, b = inner[i], inner[(i + 1) % n_sides]
                ropes.add_cylinder((a[0], mat_h + h, a[1]),
                                   (b[0], mat_h + h, b[1]), rope_r, seg=6)
        meshes = [mat, skirt, posts, ropes, pads, covers]
    # Steel steps: 3 steps on the hardcam side (first flat side).
    # First step's inner edge touches the mat edge (apothem), so the
    # steps read as attached to the ring, not floating beside it.
    steps = Mesh("steel_steps", 2)
    mx = (inner[0][0] + inner[1][0]) / 2
    mz = (inner[0][1] + inner[1][1]) / 2
    ox, oz = mx / math.hypot(mx, mz), mz / math.hypot(mx, mz)
    apothem = outer_r * math.cos(math.pi / n_sides)
    # Tall end toward the ring: nearest step is the top tread (0.90 m),
    # farthest is the bottom tread (0.30 m). Was inverted before this fix.
    for k, (w, hh) in enumerate([(0.5, 0.90), (0.7, 0.60), (0.9, 0.30)]):
        d = apothem + 0.14 + k * 0.28
        # local +Z maps to (-sin yaw, cos yaw): yaw = atan2(-ox, oz)
        # puts the box depth along the outward direction, width along the side.
        steps.add_box(ox * d, hh / 2, oz * d, w, hh, 0.28,
                      yaw=math.atan2(-ox, oz))
    meshes.append(steps)
    materials = [
        {"name": "mat_canvas", "pbrMetallicRoughness":
            {"baseColorFactor": mat_factor(colours["mat"]), "metallicFactor": 0.0, "roughnessFactor": 0.9}},
        {"name": "skirt", "pbrMetallicRoughness":
            {"baseColorFactor": mat_factor(colours["skirt"]), "metallicFactor": 0.0, "roughnessFactor": 0.85}},
        {"name": "steel", "pbrMetallicRoughness":
            {"baseColorFactor": [0.55, 0.56, 0.60, 1.0], "metallicFactor": 0.9, "roughnessFactor": 0.35}},
        {"name": "rope", "pbrMetallicRoughness":
            {"baseColorFactor": mat_factor(colours["rope"]), "metallicFactor": 0.0, "roughnessFactor": 0.6}},
        {"name": "pad", "pbrMetallicRoughness":
            {"baseColorFactor": mat_factor(colours["pad"]), "metallicFactor": 0.0, "roughnessFactor": 0.6}},
        {"name": "fence", "alphaMode": "BLEND", "pbrMetallicRoughness":
            {"baseColorFactor": [0.15, 0.15, 0.16, 0.45], "metallicFactor": 0.7, "roughnessFactor": 0.5}},
    ]
    return meshes, materials


def build_glb(meshes, materials, out_path, generator):
    bin_data = bytearray()
    buffer_views, accessors, gltf_meshes, nodes = [], [], [], []
    for mi, m in enumerate(meshes):
        pos = np.array(m.pos, dtype="<f4")
        nrm = np.array(m.nrm, dtype="<f4")
        idx = np.array(m.idx, dtype="<I")
        # Planar UVs, 0-1 over the mesh bbox on each face's dominant plane:
        # mat top / skirt get usable canvas UVs (mat/apron art); ropes and
        # posts get a planar projection, not a wrap.
        mn, mx = pos.min(axis=0), pos.max(axis=0)
        span = np.where(mx - mn > 1e-6, mx - mn, 1.0)
        uv = np.zeros((len(pos), 2), dtype="<f4")
        for i in range(len(pos)):
            ax = int(np.argmax(np.abs(nrm[i])))
            if ax == 1:
                uv[i] = ((pos[i][0] - mn[0]) / span[0], (pos[i][2] - mn[2]) / span[2])
            elif ax == 0:
                uv[i] = ((pos[i][2] - mn[2]) / span[2], (pos[i][1] - mn[1]) / span[1])
            else:
                uv[i] = ((pos[i][0] - mn[0]) / span[0], (pos[i][1] - mn[1]) / span[1])
        for arr, ctype, typ, extra in (
                (pos, 5126, "VEC3", {"min": pos.min(axis=0).tolist(), "max": pos.max(axis=0).tolist()}),
                (nrm, 5126, "VEC3", {}),
                (uv, 5126, "VEC2", {}),
                (idx, 5125, "SCALAR", {})):
            off = len(bin_data)
            bin_data += arr.tobytes()
            buffer_views.append({"buffer": 0, "byteOffset": off, "byteLength": len(arr.tobytes())})
            acc = {"bufferView": len(buffer_views) - 1, "componentType": ctype,
                   "count": len(arr), "type": typ}
            acc.update(extra)
            accessors.append(acc)
        gltf_meshes.append({"name": m.name, "primitives": [{
            "attributes": {"POSITION": len(accessors) - 4, "NORMAL": len(accessors) - 3,
                           "TEXCOORD_0": len(accessors) - 2},
            "indices": len(accessors) - 1, "material": m.mat, "mode": 4}]})
        nodes.append({"mesh": mi, "name": m.name})
    while len(bin_data) % 4:
        bin_data += b"\x00"
    gltf = {"asset": {"version": "2.0", "generator": generator},
            "scene": 0, "scenes": [{"nodes": list(range(len(nodes)))}],
            "nodes": nodes, "meshes": gltf_meshes, "materials": materials,
            "accessors": accessors, "bufferViews": buffer_views,
            "buffers": [{"byteLength": len(bin_data)}]}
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
    nt = sum(len(m.idx) // 3 for m in meshes)
    nv = sum(len(m.pos) for m in meshes)
    print(f"wrote {out_path}: {len(meshes)} meshes, {nv} verts, {nt} tris, {total} bytes")
    for m in meshes:
        print(f"  {m.name}: {len(m.pos)} verts, {len(m.idx)//3} tris")
    return nt


if __name__ == "__main__":
    import os
    os.makedirs(OUT_DIR, exist_ok=True)
    GEN = "bannon-rings-6-8 build_rings.py (generalised from build_sixsided_ring.py)"
    # 6-sided, TNA/AAA dimensions: 18 ft corner-to-corner, 2.7432 m/side, mat 1.016 m
    six_aaa = {"mat": (245, 196, 0), "skirt": (20, 20, 22),      # AAA yellow mat
               "rope": (0, 184, 169), "pad": (245, 196, 0)}      # turquoise ropes
    six_impact = {"mat": (16, 24, 48), "skirt": (10, 14, 28),    # IMPACT dark mat
                  "rope": (30, 90, 168), "pad": (30, 90, 168)}  # blue ropes
    six_bannon = {"mat": (41, 33, 28), "skirt": (31, 31, 36),    # repo script colours
                  "rope": (255, 122, 26), "pad": (255, 122, 26)}
    # 8-sided, UFC-octagon diameter 9.144 m corner-to-corner, side 3.499 m, mat 1.067 m (2K26 scale)
    eight = {"mat": (38, 40, 44), "skirt": (18, 18, 20),
             "rope": (200, 30, 30), "pad": (200, 30, 30)}
    for name, n, side, mh, col, cage in [
            ("sixsided_aaa", 6, 2.7432, 1.016, six_aaa, False),
            ("sixsided_impact", 6, 2.7432, 1.016, six_impact, False),
            ("sixsided_bannon", 6, 2.7432, 1.016, six_bannon, False),
            ("eightsided_ring", 8, 3.499, 1.067, eight, False),
            ("eightsided_cage", 8, 3.499, 1.067, eight, True)]:
        meshes, materials = build_ring(n, side, mh, col, cage=cage)
        build_glb(meshes, materials, f"{OUT_DIR}/{name}.glb", GEN)
