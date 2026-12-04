"""GTA V ped (.ydd + .ytd) -> textured, skinned GLB converter.

Built on fivefury 0.5.1 (pure-Python RAGE toolkit) + Pillow.

Key facts established by probe/probe2/probe3 (2026-11-21):
- The Kanye .ydd carries a 4-byte trailing checksum after its deflate
  stream; fivefury rejects trailing data, so we trim the unused tail
  (verified: decompressed size == header total size) before parsing.
- A ped .ydd holds 6 component drawables (head/hair/uppr/lowr/hand/feet);
  the 98-bone skeleton lives on the head drawable; every mesh is skinned
  and mesh.bone_ids is the identity map, so blend indices are direct
  skeleton indices and weights sum to 1.0.
- Meshes are genuinely indexed (indices are NOT arange even when
  len(indices) == vertex_count). UV channel 0 is real; channel 1 (where
  present) is denormal garbage.
- Materials name their textures via params: DiffuseSampler / BumpSampler /
  SpecSampler. Textures extract from the .ytd as DDS (BC1/BC3/A8R8G8B8);
  Pillow reads all three; we embed diffuse + normal as PNG.
- GTA is Z-up; glTF is Y-up. Rotation R = -90 deg about X:
  (x, y, z) -> (x, z, -y). Applied to positions, normals, tangents, and
  baked into the ROOT bone's local TRS only (child bones unchanged);
  inverse bind matrices are computed from the rotated hierarchy.
- UVs are used as-is (DirectX convention == glTF convention, same as the
  .mcd pipeline proved); verified visually in the Blender render.

Usage:
  ./venv/bin/python convert_ydd_glb.py <ydd> <ytd> <out.glb> [--report <json>]
"""
import json
import math
import struct
import sys
import zlib
from pathlib import Path

import numpy as np
from PIL import Image

from fivefury import Ydd, read_ytd
from fivefury.resource import read_rsc7_header

# --- coordinate frame: GTA Z-up -> glTF Y-up, R = rotX(-90 deg) ---------
# (x, y, z) -> (x, z, -y)
R_MAT = np.array([[1.0, 0.0, 0.0],
                  [0.0, 0.0, 1.0],
                  [0.0, -1.0, 0.0]], dtype=np.float64)
# quaternion (x, y, z, w) for rotX(-90 deg)
R_QUAT = np.array([-math.sin(math.pi / 4), 0.0, 0.0, math.cos(math.pi / 4)])


def quat_mul(a, b):
    """Hamilton product a (x) b: apply b first, then a. Quats as (x,y,z,w)."""
    ax, ay, az, aw = a
    bx, by, bz, bw = b
    return np.array([
        aw * bx + ax * bw + ay * bz - az * by,
        aw * by - ax * bz + ay * bw + az * bx,
        aw * bz + ax * by - ay * bx + az * bw,
        aw * bw - ax * bx - ay * by - az * bz,
    ])


def quat_to_mat(q):
    x, y, z, w = q
    return np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)],
    ])


def trs_to_mat(t, q, s):
    m = np.eye(4)
    m[:3, :3] = quat_to_mat(q) * np.asarray(s, dtype=np.float64)
    m[:3, 3] = t
    return m


def load_ydd_tolerant(path):
    """Parse a .ydd, tolerating a trailing checksum after the deflate stream."""
    data = open(path, "rb").read()
    d = zlib.decompressobj(wbits=-15)
    out = d.decompress(data[16:]) + d.flush()
    trimmed = 0
    if d.unused_data:
        h = read_rsc7_header(data)
        assert len(out) == h.total_size, (
            f"decompressed {len(out)} != declared total {h.total_size}")
        trimmed = len(d.unused_data)
        data = data[: len(data) - trimmed]
    return Ydd.from_bytes(data), trimmed


def material_textures(material):
    """Return {param_name: texture_name} for the texture params of a material."""
    out = {}
    for p in material.parameters:
        try:
            if getattr(p, "is_texture", False) and getattr(p, "texture_name", None):
                out[p.name] = p.texture_name
        except Exception:
            pass
    return out


class GltfBuilder:
    def __init__(self):
        self.bin = bytearray()
        self.buffer_views = []
        self.accessors = []
        self.meshes = []
        self.nodes = []
        self.skins = []
        self.materials = []
        self.textures = []
        self.images = []
        self.scenes = [{"nodes": []}]

    def add_blob(self, data: bytes):
        """Append bytes to the binary buffer (4-byte aligned); return view index."""
        while len(self.bin) % 4:
            self.bin.append(0)
        offset = len(self.bin)
        self.bin += data
        self.buffer_views.append(
            {"buffer": 0, "byteOffset": offset, "byteLength": len(data)})
        return len(self.buffer_views) - 1

    def add_accessor(self, view, component_type, count, type_, min_=None, max_=None):
        acc = {"bufferView": view, "componentType": component_type,
               "count": count, "type": type_}
        if min_ is not None:
            acc["min"] = min_
            acc["max"] = max_
        self.accessors.append(acc)
        return len(self.accessors) - 1

    def add_array(self, arr, component_type, type_):
        """Add a numpy array as one bufferView + accessor. Returns accessor index."""
        arr = np.ascontiguousarray(arr)
        view = self.add_blob(arr.tobytes())
        if type_ in ("SCALAR", "VEC2", "VEC3", "VEC4"):
            mn = arr.min(axis=0).tolist()
            mx = arr.max(axis=0).tolist()
            if type_ == "SCALAR":
                mn, mx = [float(arr.min())], [float(arr.max())]
        else:
            mn = mx = None
        return self.add_accessor(view, component_type, int(arr.shape[0]), type_, mn, mx)

    def add_image(self, name, png_bytes):
        view = self.add_blob(png_bytes)
        self.images.append({"name": name, "bufferView": view,
                            "mimeType": "image/png"})
        return len(self.images) - 1

    def add_texture(self, image_idx):
        self.textures.append({"source": image_idx})
        return len(self.textures) - 1

    def to_gltf(self):
        return {
            "asset": {"version": "2.0",
                      "generator": "bannon-gta-convert convert_ydd_glb.py (fivefury 0.5.1)"},
            "scene": 0,
            "scenes": self.scenes,
            "nodes": self.nodes,
            "meshes": self.meshes,
            "skins": self.skins,
            "materials": self.materials,
            "textures": self.textures,
            "images": self.images,
            "accessors": self.accessors,
            "bufferViews": self.buffer_views,
            "buffers": [{"byteLength": len(self.bin)}],
        }


def convert(ydd_path, ytd_path, out_path, tex_dir, report_path=None):
    ydd, trimmed = load_ydd_tolerant(ydd_path)
    ytd = read_ytd(ytd_path)
    tex_dir = Path(tex_dir)
    tex_dir.mkdir(parents=True, exist_ok=True)
    extracted = {Path(p).stem: Path(p) for p in ytd.extract(str(tex_dir))}

    drawables = list(ydd.iter_drawables())
    # Merge each drawable's embedded textures (for head parts the .ytd holds
    # only the diffuse; normal/spec/wrinkle maps live embedded in the .ydd).
    # Extracted to a separate subdir so an embedded copy can never overwrite
    # the .ytd copy on disk; the .ytd copy wins on a name conflict.
    emb_dir = tex_dir / "embedded"
    for entry in drawables:
        emb = entry.drawable.embedded_textures
        if emb is None:
            continue
        try:
            emb_dir.mkdir(parents=True, exist_ok=True)
            for p in emb.extract(str(emb_dir)):
                stem = Path(p).stem
                if stem not in extracted:
                    extracted[stem] = Path(p)
        except Exception as ex:
            print(f"warning: embedded texture extract failed for "
                  f"{entry.name}: {ex}")
    # The skeleton lives on the head drawable (the one with has_skeleton).
    skel_drawable = next(e.drawable for e in drawables if e.drawable.has_skeleton)
    skel = skel_drawable.skeleton
    n_bones = skel.bone_count
    bones = list(skel.bones)

    # --- skeleton: local TRS, root baked with the frame rotation ---------
    local_mats = []
    for i, b in enumerate(bones):
        t = np.array([b.translation.x, b.translation.y, b.translation.z], dtype=np.float64)
        q = np.array([b.rotation.x, b.rotation.y, b.rotation.z, b.rotation.w], dtype=np.float64)
        s = np.array([b.scale.x, b.scale.y, b.scale.z], dtype=np.float64)
        if b.parent_index == -1:
            t = R_MAT @ t
            q = quat_mul(R_QUAT, q)
        local_mats.append(trs_to_mat(t, q, s))
    # world matrices + inverse bind matrices in the rotated frame
    world_mats = []
    for i, b in enumerate(bones):
        if b.parent_index == -1:
            world_mats.append(local_mats[i])
        else:
            world_mats.append(world_mats[b.parent_index] @ local_mats[i])
    ibms = np.stack([np.linalg.inv(w) for w in world_mats]).astype(np.float32)

    b = GltfBuilder()

    # --- textures / materials, one per component drawable ----------------
    png_cache = {}

    def png_for(tex_name):
        if tex_name in png_cache:
            return png_cache[tex_name]
        dds = extracted[tex_name]
        im = Image.open(dds)
        im.load()
        im = im.convert("RGBA")
        if max(im.size) <= 8:
            # <=8px textures are placeholder stubs the mod ships in place
            # of a real map (e.g. the Jay-Z head's embedded normal map is a
            # 4x4 ATI2 stub decoding to flat (128,128,0) — tangent-space
            # (0,0,-1), normals pointing INTO the mesh, which blacks the
            # whole head out in any PBR renderer). Skip the slot; the
            # mesh's own vertex normals carry the lighting instead.
            print(f"warning: {tex_name} is a {im.size[0]}x{im.size[1]} "
                  f"stub texture - skipping this slot")
            png_cache[tex_name] = None
            return None
        tmp = tex_dir / f"{tex_name}.png"
        im.save(tmp)
        png_cache[tex_name] = tmp.read_bytes()
        return png_cache[tex_name]

    report = {"ydd": str(ydd_path), "ytd": str(ytd_path),
              "trailing_bytes_trimmed": trimmed,
              "bones": n_bones, "components": []}

    # joint nodes first (indices 0..n_bones-1)
    for i, bone in enumerate(bones):
        t = np.array([bone.translation.x, bone.translation.y, bone.translation.z])
        q = np.array([bone.rotation.x, bone.rotation.y, bone.rotation.z, bone.rotation.w])
        s = np.array([bone.scale.x, bone.scale.y, bone.scale.z])
        if bone.parent_index == -1:
            t = R_MAT @ t
            q = quat_mul(R_QUAT, q)
        node = {"name": bone.name,
                "translation": [float(x) for x in t],
                "rotation": [float(x) for x in q],
                "scale": [float(x) for x in s]}
        children = [j for j, bj in enumerate(bones) if bj.parent_index == i]
        if children:
            node["children"] = children
        b.nodes.append(node)
    root_joint = next(i for i, bone in enumerate(bones) if bone.parent_index == -1)

    # inverse bind matrices accessor (MAT4, column-major in glTF)
    ibm_view = b.add_blob(np.ascontiguousarray(ibms.transpose(0, 2, 1)).tobytes())
    ibm_acc = b.add_accessor(ibm_view, 5126, n_bones, "MAT4")

    mesh_node_indices = []
    total_verts = total_tris = 0
    for entry in drawables:
        dr = entry.drawable
        mat = dr.materials[0]
        tex = material_textures(mat)
        diffuse = tex.get("DiffuseSampler")
        normal = tex.get("BumpSampler")
        comp_name = (diffuse or entry.name).split("_diff_")[0].split("_")[0]
        # material (diffuse_used / normal_used record what was actually
        # embedded — a stub texture is skipped, so the report must not
        # claim it landed)
        diffuse_used = normal_used = None
        mat_def = {"name": f"{comp_name}",
                   "pbrMetallicRoughness": {"metallicFactor": 0.0,
                                            "roughnessFactor": 0.9}}
        if diffuse and diffuse in extracted:
            png = png_for(diffuse)
            if png is not None:
                diffuse_used = diffuse
                img = b.add_image(diffuse, png)
                mat_def["pbrMetallicRoughness"]["baseColorTexture"] = {
                    "index": b.add_texture(img)}
        if normal and normal in extracted:
            png = png_for(normal)
            if png is not None:
                normal_used = normal
                img = b.add_image(normal, png)
                mat_def["normalTexture"] = {"index": b.add_texture(img)}
        if "hair" in comp_name or "cutout" in (mat.shader_name or ""):
            mat_def["alphaMode"] = "MASK"
            mat_def["alphaCutoff"] = 0.5
        mat_idx = len(b.materials)
        b.materials.append(mat_def)

        primitives = []
        comp_verts = comp_tris = 0
        for mesh in dr.meshes:
            pos = np.asarray(mesh.positions, dtype=np.float64)
            nrm = np.asarray(mesh.normals, dtype=np.float64)
            idx = np.asarray(mesh.indices, dtype=np.uint32)
            tc = np.asarray(mesh.texcoords, dtype=np.float64)[0]
            bi = np.asarray(mesh.blend_indices)
            bw = np.asarray(mesh.blend_weights, dtype=np.float32)
            # bone_ids must be identity (verified in probe3); assert per mesh
            bids = np.asarray(mesh.bone_ids)
            assert bids.shape == (n_bones,) and (bids == np.arange(n_bones)).all(), \
                f"{entry.name}: bone_ids not identity"
            assert idx.max() < len(pos), f"{entry.name}: index out of range"
            assert bi.max() < n_bones, f"{entry.name}: blend index out of range"
            assert pos.shape[0] == nrm.shape[0] == tc.shape[0] == bi.shape[0] == bw.shape[0]
            assert idx.shape[0] % 3 == 0, f"{entry.name}: index count not a multiple of 3"

            # frame rotation
            pos_r = (R_MAT @ pos.T).T.astype(np.float32)
            nrm_r = (R_MAT @ nrm.T).T
            nrm_r = (nrm_r / np.linalg.norm(nrm_r, axis=1, keepdims=True)).astype(np.float32)
            assert np.isfinite(pos_r).all() and np.isfinite(nrm_r).all()

            attrs = {
                "POSITION": b.add_array(pos_r, 5126, "VEC3"),
                "NORMAL": b.add_array(nrm_r, 5126, "VEC3"),
                "TEXCOORD_0": b.add_array(tc.astype(np.float32), 5126, "VEC2"),
                "JOINTS_0": b.add_array(bi.astype(np.uint8), 5121, "VEC4"),
                "WEIGHTS_0": b.add_array(bw, 5126, "VEC4"),
            }
            if mesh.tangents is not None:
                tan = np.asarray(mesh.tangents, dtype=np.float64)
                tan_r = np.empty_like(tan)
                tan_r[:, :3] = (R_MAT @ tan[:, :3].T).T
                tan_r[:, 3] = tan[:, 3]
                attrs["TANGENT"] = b.add_array(tan_r.astype(np.float32), 5126, "VEC4")
            prim = {"attributes": attrs,
                    "indices": b.add_array(idx, 5125, "SCALAR"),
                    "material": mat_idx}
            primitives.append(prim)
            comp_verts += len(pos_r)
            comp_tris += len(idx) // 3
        b.meshes.append({"name": comp_name, "primitives": primitives})
        mesh_idx = len(b.meshes) - 1
        node_idx = len(b.nodes)
        b.nodes.append({"name": f"{comp_name}_mesh", "mesh": mesh_idx,
                        "skin": 0})
        mesh_node_indices.append(node_idx)
        total_verts += comp_verts
        total_tris += comp_tris
        report["components"].append({
            "drawable": entry.name, "component": comp_name,
            "shader": mat.shader_name, "diffuse": diffuse_used,
            "normal": normal_used,
            "diffuse_named": diffuse, "normal_named": normal,
            "meshes": len(dr.meshes), "vertices": comp_verts,
            "triangles": comp_tris})

    b.skins.append({"inverseBindMatrices": ibm_acc,
                    "skeleton": root_joint,
                    "joints": list(range(n_bones)),
                    "name": "GTA_PED"})
    b.scenes[0]["nodes"] = [root_joint] + mesh_node_indices

    gltf = b.to_gltf()
    # --- write GLB ---
    json_bytes = json.dumps(gltf, separators=(",", ":")).encode("utf-8")
    while len(json_bytes) % 4:
        json_bytes += b" "
    bin_bytes = bytes(b.bin)
    while len(bin_bytes) % 4:
        bin_bytes += b"\x00"
    total = 12 + 8 + len(json_bytes) + 8 + len(bin_bytes)
    with open(out_path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(json_bytes), 0x4E4F534A))
        f.write(json_bytes)
        f.write(struct.pack("<II", len(bin_bytes), 0x004E4942))
        f.write(bin_bytes)
    report["output"] = str(out_path)
    report["output_bytes"] = Path(out_path).stat().st_size
    report["total_vertices"] = total_verts
    report["total_triangles"] = total_tris
    report["total_meshes"] = sum(c["meshes"] for c in report["components"])
    report["images"] = len(b.images)
    if report_path:
        json.dump(report, open(report_path, "w"), indent=1)
    print(json.dumps(report, indent=1))
    return report


if __name__ == "__main__":
    import argparse

    ap = argparse.ArgumentParser()
    ap.add_argument("ydd")
    ap.add_argument("ytd")
    ap.add_argument("out")
    ap.add_argument("--tex-dir", default="tmp/tex")
    ap.add_argument("--report", default=None)
    args = ap.parse_args()
    convert(args.ydd, args.ytd, args.out, args.tex_dir, args.report)
