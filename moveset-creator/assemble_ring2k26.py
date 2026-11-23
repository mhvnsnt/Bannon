#!/usr/bin/env python3
"""Assemble the REAL 2K26 ring from the converted 2K26 arena GLBs
(~/workspace/bannon-2k26-models/converted/arena/, mcd2glb output from
WWE 2K26 bakedfile01.cak) into one static creator asset.

Why bake: the source GLBs are per-part TEMPLATES in 2K26 world coords
(one post at one corner, one rope run at the origin, one apron side at
the origin). The game clones them into place; we bake the same clones
into vertices so the creator loads ONE file with no runtime placement
logic and no skins (bind pose == final pose: every joint's
JointWorld x IBM composes to identity, verified — so raw POSITIONs
are the final positions; the skins only matter for in-game mat/rope
deformation, which the static creator preview doesn't need).

Parts (all 2K26, bakedfile01):
  ring_mat        _ring_mat only (GI_Mat is a lightmap duplicate)
  corner_post     _ar_post, rotated about Y to all 4 corners
  rope            _rope only (_rope_low is the LOD), 4 sides x 3 heights
  turnbuckle      4 corners x 3 heights
  turnbuckle_cover 4 corners x 3 heights
  apron01         M_apron_01 only (GI duplicate dropped), 4 sides
  led_apron       _LED_Apron + _movie_810 (one screen plane; the other
                  two coplanar planes would z-fight), 4 sides
  barricade_modern_led  whole file, as-is (world coords)
  floor_mattress  whole file, as-is (world coords)

Rope heights above the mat [0.45, 0.90, 1.35] m: the midpoint of the
two real-game sources in hand (Def Jam Vendetta arena.json
[0.40, 0.88, 1.36]; TNA dims [0.508, 0.965, 1.422]) and WWE's real
~[0.51, 0.91, 1.32]. Mat top is 1.07 m, so floor heights are
[1.52, 1.97, 2.42]; the post top is 2.47, so the top rope sits 5 cm
below it. Verified visually against real 2K26 RAW screenshots.

Outputs (app/arena/glb/):
  ring2k26_cloth.glb  ring + cloth apron (apron01)
  ring2k26_led.glb    ring + LED apron (led_apron)
  barricade2k26.glb   LED barricade + floor mattress (shared)
"""
import json
import math
import os
import struct

import numpy as np

SRC = "/home/hatch/workspace/bannon-2k26-models/converted/arena"
OUT = "/home/hatch/workspace/moveset-creator-v2/app/arena/glb"

MAT_TOP = 1.07            # ring_mat top (centre 0.97 + half-thickness 0.10)
ROPE_ABOVE_MAT = [0.45, 0.90, 1.35]
ROPE_H = [MAT_TOP + h for h in ROPE_ABOVE_MAT]   # [1.52, 1.97, 2.42]
ROPE_LINE = 2.68          # turnbuckle line (ropes attach at turnbuckles)
POST_XZ = 2.94            # corner post centre
APRON_AT = 3.03           # apron panel centre (matches led_apron placement)

# mesh allow-lists per source file: (mesh name) -> output mesh name
KEEP = {
    "ring_mat__bakedfile01.glb": {"_ring_mat": "ring_mat"},
    "corner_post__bakedfile01.glb": {"_ar_post": "corner_post"},
    "rope__bakedfile01.glb": {"_rope": "rope"},
    "turnbuckle__bakedfile01.glb": {"_turnbuckle": "turnbuckle"},
    "turnbuckle_cover__bakedfile01.glb": {"_tb_cover": "turnbuckle_cover"},
    "apron01__bakedfile01.glb": {"M_apron_01": "apron"},
    "led_apron__bakedfile01.glb": {"_LED_Apron": "led_apron", "_movie_810": "led_screen"},
}


def read_glb(path):
    with open(path, "rb") as f:
        data = f.read()
    magic, ver, _length = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67, path
    jlen, _jt = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    blen, _bt = struct.unpack("<II", data[20 + jlen:28 + jlen])
    binn = data[28 + jlen:28 + jlen + blen]
    return js, binn


def acc_array(js, binn, ai):
    """Decode an accessor to a numpy array (float32 positions/normals/uvs,
    uint32 indices)."""
    a = js["accessors"][ai]
    bv = js["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"]
    comp = a["componentType"]
    typ = a["type"]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}[typ]
    dt = {5120: np.int8, 5121: np.uint8, 5122: np.int16, 5123: np.uint16,
          5125: np.uint32, 5126: np.float32}[comp]
    arr = np.frombuffer(binn, dtype=dt, count=n * ncomp, offset=off)
    if ncomp > 1:
        arr = arr.reshape(n, ncomp)
    return arr


def extract_mesh(js, binn, mesh_name):
    """Return (positions, normals, uvs-or-None, indices) for one mesh
    (first primitive; these files have one primitive per mesh)."""
    for m in js["meshes"]:
        if m.get("name") != mesh_name:
            continue
        prim = m["primitives"][0]
        pos = acc_array(js, binn, prim["attributes"]["POSITION"]).astype(np.float64)
        nrm = acc_array(js, binn, prim["attributes"]["NORMAL"]).astype(np.float64)
        uv = None
        if "TEXCOORD_0" in prim["attributes"]:
            uv = acc_array(js, binn, prim["attributes"]["TEXCOORD_0"]).astype(np.float32)
        idx = acc_array(js, binn, prim["indices"]).astype(np.uint32)
        return pos, nrm, uv, idx
    raise KeyError(mesh_name)


def rot_y(deg):
    r = math.radians(deg)
    c, s = math.cos(r), math.sin(r)
    # glTF Y-up, right-handed: (x,z) -> (x c + z s, -x s + z c)
    return np.array([[c, 0.0, s], [0.0, 1.0, 0.0], [-s, 0.0, c]])


def planar_uv(pos):
    """Replace a screen mesh's atlas UVs with planar 0..1 UVs from its
    final vertex positions. 2K26 screen meshes carry texture-atlas UVs
    (led_screen spans 0..4, the titantron -1.75..1.75) — our canvas
    textures would tile/clamp into unreadable strips. A screen is a
    flat rectangle: u follows its longest axis, v the middle one."""
    spans = pos.max(axis=0) - pos.min(axis=0)
    order = np.argsort(spans)[::-1]  # longest, middle, ~0 (normal)
    u_ax, v_ax = int(order[0]), int(order[1])
    u = (pos[:, u_ax] - pos[:, u_ax].min()) / max(spans[u_ax], 1e-6)
    v = (pos[:, v_ax] - pos[:, v_ax].min()) / max(spans[v_ax], 1e-6)
    return np.stack([u, v], axis=1).astype(np.float32)


def xform(pos, nrm, R, t):
    return pos @ R.T + np.asarray(t, dtype=np.float64), nrm @ R.T


class Assembler:
    def __init__(self):
        self.meshes = []  # (name, pos, nrm, uv, idx)

    def add(self, name, pos, nrm, uv, idx):
        self.meshes.append((name, pos, nrm, uv, idx))

    def add_part(self, fname, mesh_name, out_name, R, t, planar=False):
        js, binn = read_glb(os.path.join(SRC, fname))
        pos, nrm, uv, idx = extract_mesh(js, binn, mesh_name)
        pos, nrm = xform(pos, nrm, R, t)
        if planar:
            uv = planar_uv(pos)
        self.add(out_name, pos, nrm, uv, idx)

    def add_whole_file(self, fname, prefix=""):
        js, binn = read_glb(os.path.join(SRC, fname))
        for m in js["meshes"]:
            name = m.get("name", "mesh")
            pos, nrm, uv, idx = extract_mesh(js, binn, name)
            self.add(prefix + name, pos, nrm, uv, idx)

    def write(self, path):
        # One buffer, one bufferView+accessor per attribute per mesh.
        bin_chunks = []
        buffer_views = []
        accessors = []
        meshes_json = []
        offset = 0

        def push(arr, target):
            nonlocal offset
            b = arr.tobytes()
            if offset % 4:
                pad = 4 - (offset % 4)
                bin_chunks.append(b"\x00" * pad)
                offset += pad
            bin_chunks.append(b)
            buffer_views.append({"buffer": 0, "byteOffset": offset,
                                 "byteLength": len(b), "target": target})
            bvi = len(buffer_views) - 1
            offset += len(b)
            return bvi

        for name, pos, nrm, uv, idx in self.meshes:
            pos32 = pos.astype(np.float32)
            nrm32 = nrm.astype(np.float32)
            idx32 = idx.astype(np.uint32)
            attrs = {}
            bvi = push(pos32, 34962)
            accessors.append({"bufferView": bvi, "componentType": 5126,
                              "count": len(pos32), "type": "VEC3",
                              "min": pos32.min(axis=0).tolist(),
                              "max": pos32.max(axis=0).tolist()})
            attrs["POSITION"] = len(accessors) - 1
            bvi = push(nrm32, 34962)
            accessors.append({"bufferView": bvi, "componentType": 5126,
                              "count": len(nrm32), "type": "VEC3",
                              "min": nrm32.min(axis=0).tolist(),
                              "max": nrm32.max(axis=0).tolist()})
            attrs["NORMAL"] = len(accessors) - 1
            if uv is not None:
                bvi = push(uv, 34962)
                accessors.append({"bufferView": bvi, "componentType": 5126,
                                  "count": len(uv), "type": "VEC2",
                                  "min": uv.min(axis=0).tolist(),
                                  "max": uv.max(axis=0).tolist()})
                attrs["TEXCOORD_0"] = len(accessors) - 1
            bvi = push(idx32, 34963)
            accessors.append({"bufferView": bvi, "componentType": 5125,
                              "count": len(idx32), "type": "SCALAR",
                              "min": [int(idx32.min())],
                              "max": [int(idx32.max())]})
            meshes_json.append({"name": name, "primitives": [{
                "attributes": attrs, "indices": len(accessors) - 1,
                "material": 0}]})
        nodes = [{"mesh": i, "name": m["name"]} for i, m in enumerate(meshes_json)]
        js = {
            "asset": {"version": "2.0", "generator": "assemble_ring2k26.py"},
            "scene": 0,
            "scenes": [{"nodes": list(range(len(nodes)))}],
            "nodes": nodes,
            "meshes": meshes_json,
            "materials": [{"name": "2k26_default", "pbrMetallicRoughness": {
                "baseColorFactor": [1, 1, 1, 1], "metallicFactor": 0.0,
                "roughnessFactor": 0.8}}],
            "accessors": accessors,
            "bufferViews": buffer_views,
            "buffers": [{"byteLength": offset}],
        }
        jbytes = json.dumps(js, separators=(",", ":")).encode()
        jbytes += b" " * ((4 - len(jbytes) % 4) % 4)
        bbytes = b"".join(bin_chunks)
        bbytes += b"\x00" * ((4 - len(bbytes) % 4) % 4)
        total = 12 + 8 + len(jbytes) + 8 + len(bbytes)
        with open(path, "wb") as f:
            f.write(struct.pack("<III", 0x46546C67, 2, total))
            f.write(struct.pack("<II", len(jbytes), 0x4E4F534A))
            f.write(jbytes)
            f.write(struct.pack("<II", len(bbytes), 0x004E4942))
            f.write(bbytes)
        tris = sum(len(idx) // 3 for _, _, _, _, idx in self.meshes)
        verts = sum(len(pos) for _, pos, _, _, _ in self.meshes)
        print(f"wrote {path}: {len(self.meshes)} meshes, {verts} verts, "
              f"{tris} tris, {os.path.getsize(path)//1024} KB")


I3 = np.eye(3)


def build_ring(apron_kind):
    """apron_kind: 'cloth' (apron01) or 'led' (led_apron)."""
    a = Assembler()
    # mat, as-is (world coords, ring at origin)
    a.add_part("ring_mat__bakedfile01.glb", "_ring_mat", "ring_mat", I3, (0, 0, 0))
    # posts / turnbuckles / covers: rotate the single-corner part about Y
    # to all 4 corners (rotation also turns the facing correctly).
    for deg in (0, 90, 180, 270):
        R = rot_y(deg)
        a.add_part("corner_post__bakedfile01.glb", "_ar_post",
                   f"corner_post_{deg}", R, (0, 0, 0))
        for hi, h in enumerate(ROPE_H):
            a.add_part("turnbuckle__bakedfile01.glb", "_turnbuckle",
                       f"turnbuckle_{deg}_{hi}", R, (0, h, 0))
            a.add_part("turnbuckle_cover__bakedfile01.glb", "_tb_cover",
                       f"turnbuckle_cover_{deg}_{hi}", R, (0, h, 0))
    # ropes: 4 sides x 3 heights. The template runs along X at y=0.
    for h in ROPE_H:
        a.add_part("rope__bakedfile01.glb", "_rope", f"rope_f_{h}", I3, (0, h, ROPE_LINE))
        a.add_part("rope__bakedfile01.glb", "_rope", f"rope_b_{h}", I3, (0, h, -ROPE_LINE))
        a.add_part("rope__bakedfile01.glb", "_rope", f"rope_r_{h}", rot_y(90), (ROPE_LINE, h, 0))
        a.add_part("rope__bakedfile01.glb", "_rope", f"rope_l_{h}", rot_y(90), (-ROPE_LINE, h, 0))
    # apron
    if apron_kind == "cloth":
        # template spans X at the origin; rotate + push out to each side
        a.add_part("apron01__bakedfile01.glb", "M_apron_01", "apron_f",
                   I3, (0, 0, APRON_AT))
        a.add_part("apron01__bakedfile01.glb", "M_apron_01", "apron_b",
                   rot_y(180), (0, 0, -APRON_AT))
        a.add_part("apron01__bakedfile01.glb", "M_apron_01", "apron_r",
                   rot_y(90), (APRON_AT, 0, 0))
        a.add_part("apron01__bakedfile01.glb", "M_apron_01", "apron_l",
                   rot_y(270), (-APRON_AT, 0, 0))
    else:
        # led_apron is world-placed at x=-3.03; rotate about Y to the
        # other three sides (0=left, 90=front, 180=right, 270=back).
        for deg, side in ((0, "l"), (90, "f"), (180, "r"), (270, "b")):
            R = rot_y(deg)
            a.add_part("led_apron__bakedfile01.glb", "_LED_Apron",
                       f"led_apron_{side}", R, (0, 0, 0))
            a.add_part("led_apron__bakedfile01.glb", "_movie_810",
                       f"led_screen_{side}", R, (0, 0, 0), planar=True)
    return a


def main():
    os.makedirs(OUT, exist_ok=True)
    build_ring("cloth").write(os.path.join(OUT, "ring2k26_cloth.glb"))
    build_ring("led").write(os.path.join(OUT, "ring2k26_led.glb"))
    b = Assembler()
    b.add_whole_file("barricade_modern_led__bakedfile01.glb", "barricade_")
    b.add_whole_file("floor_mattress__bakedfile01.glb", "mattress_")
    b.write(os.path.join(OUT, "barricade2k26.glb"))


if __name__ == "__main__":
    main()
