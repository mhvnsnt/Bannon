#!/usr/bin/env python3
"""Texture the six/eight-sided stand-in rings + bannon_ring from real 2K26
textures. Written fresh for this lane (2026-11-22). Pure-stdlib GLB edit:
- appends texture bytes to BIN (never moves existing data)
- adds bufferView/image/texture/sampler entries (REPEAT wrap)
- sets baseColorTexture (+ normalTexture where a matching _nrm exists)
- splits shared materials where two meshes need different textures
- remaps pad/cover UVs in place to the correct region of the source atlas
Face Club GLBs are NOT rebuilt here: they were already textured by the
parallel lane and are verified byte-identical to their .textured copies.
"""
import json, struct, os, hashlib, copy, sys

TEXDIR = os.path.expanduser("~/workspace/bannon-stages-textured/textures-2k26")
SRC = os.path.expanduser("~/workspace/bannon-rings-6-8/glb")
BANNON_SRC = os.path.expanduser("~/workspace/bannon-actual-arenas/glb")
OUT = os.path.expanduser("~/workspace/bannon-stages-textured/glb-textured")
os.makedirs(OUT, exist_ok=True)

# texture files (verified by eye this lane)
MAT   = "2k26_ring_mat__ring_mat_color.jpg"
MAT_N = "2k26_ring_mat__ring_mat_nrm.png"
APRON = "2k26_apron01__apron_01_color.jpg"
APRON_N = "2k26_apron01__apron_01_nrm.png"
ROPE  = "2k26_rope__rope_color.jpg"
ROPE_N = "2k26_rope__rope02e16366_nrm.png"
POST  = "2k26_corner_post__rin_pos00_color.jpg"   # 2K26 corner-post texture
PAD   = "2k26_turnbuckle__turnbuckle_color.jpg"   # atlas: red stripe = pad face
COVER = "2k26_turnbuckle_cover__tb_cover_color.jpg"
COVER_N = "2k26_turnbuckle_cover__tb_cover_nrm.png"

MIME = {".jpg": "image/jpeg", ".jpeg": "image/jpeg", ".png": "image/png"}

def align4(n):
    return (n + 3) & ~3

def load_glb(path):
    d = open(path, "rb").read()
    assert d[:4] == b"glTF"
    ln = struct.unpack("<I", d[12:16])[0]
    j = json.loads(d[20:20 + ln])
    off = 20 + ln
    bln = struct.unpack("<I", d[off:off + 4])[0]
    assert d[off + 4:off + 8] == b"BIN\x00"
    return j, bytearray(d[off + 8:off + 8 + bln])

def save_glb(path, j, bin_data):
    # keep the declared buffer length in sync with the appended image bytes
    # (three.js tolerates a stale value, but strict loaders reject
    # bufferViews that extend past buffers[0].byteLength)
    j.setdefault("buffers", [{"byteLength": 0}])
    j["buffers"][0]["byteLength"] = len(bin_data)
    jb = json.dumps(j, separators=(",", ":")).encode()
    jb += b" " * (align4(len(jb)) - len(jb))
    total = 12 + 8 + len(jb) + 8 + len(bin_data)
    out = struct.pack("<III", 0x46546C67, 2, total)
    out += struct.pack("<II", len(jb), 0x4E4F534A) + jb
    out += struct.pack("<II", len(bin_data), 0x004E4942) + bytes(bin_data)
    open(path, "wb").write(out)
    return len(out)

class Embedder:
    def __init__(self, j, bin_data):
        self.j = j
        self.bin = bin_data
        self.j.setdefault("images", [])
        self.j.setdefault("textures", [])
        self.j.setdefault("samplers", [])
        self.img_index = {}
        # one REPEAT sampler shared by all
        self.sampler = len(self.j["samplers"])
        self.j["samplers"].append({"wrapS": 10497, "wrapT": 10497})

    def add_image(self, fname):
        if fname in self.img_index:
            return self.img_index[fname]
        data = open(os.path.join(TEXDIR, fname), "rb").read()
        off = align4(len(self.bin))
        self.bin.extend(b"\x00" * (off - len(self.bin)))
        self.bin.extend(data)
        if len(self.bin) % 4:
            self.bin.extend(b"\x00" * (4 - len(self.bin) % 4))
        bv = {"buffer": 0, "byteOffset": off, "byteLength": len(data)}
        self.j.setdefault("bufferViews", []).append(bv)
        bvi = len(self.j["bufferViews"]) - 1
        img = {"name": fname, "mimeType": MIME[os.path.splitext(fname)[1].lower()],
               "bufferView": bvi}
        self.j["images"].append(img)
        ii = len(self.j["images"]) - 1
        tex = {"sampler": self.sampler, "source": ii}
        self.j["textures"].append(tex)
        ti = len(self.j["textures"]) - 1
        self.img_index[fname] = (ii, ti)
        return self.img_index[fname]

    def set_tex(self, mat_idx, fname, normal_fname=None, factor=None):
        _, ti = self.add_image(fname)
        m = self.j["materials"][mat_idx]
        pbr = m.setdefault("pbrMetallicRoughness", {})
        pbr["baseColorTexture"] = {"index": ti}
        if factor is not None:
            pbr["baseColorFactor"] = factor
        if normal_fname:
            _, nti = self.add_image(normal_fname)
            m["normalTexture"] = {"index": nti}

    def clone_material(self, mat_idx, new_name):
        m = copy.deepcopy(self.j["materials"][mat_idx])
        m["name"] = new_name
        self.j["materials"].append(m)
        return len(self.j["materials"]) - 1

    def mat_index(self, name):
        for i, m in enumerate(self.j["materials"]):
            if m.get("name") == name:
                return i
        raise KeyError(name)

    def mesh_prim(self, mesh_name):
        for mesh in self.j["meshes"]:
            if mesh.get("name") == mesh_name:
                return mesh["primitives"][0]
        raise KeyError(mesh_name)

    def remap_uv(self, mesh_name, u0, u1, v0, v1):
        """Map a mesh's TEXCOORD_0 (float32, in place) into [u0,u1]x[v0,v1]."""
        pr = self.mesh_prim(mesh_name)
        ai = pr["attributes"]["TEXCOORD_0"]
        a = self.j["accessors"][ai]
        assert a["componentType"] == 5126 and a["type"] == "VEC2"
        bv = self.j["bufferViews"][a["bufferView"]]
        base = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
        stride = bv.get("byteStride", 8)
        for k in range(a["count"]):
            o = base + k * stride
            u, v = struct.unpack_from("<2f", self.bin, o)
            struct.pack_into("<2f", self.bin, o,
                             u0 + (u1 - u0) * u, v0 + (v1 - v0) * v)

def norm_tint(f):
    """Brand flat colour -> tint whose brightest channel is 1.0, so the
    near-grey mat texture keeps its detail while the brand hue survives."""
    m = max(f[:3])
    return [round(c / m, 4) for c in f[:3]] + [1.0]

def texture_standin(src_path, out_name, mat_tint):
    j, bin_data = load_glb(src_path)
    e = Embedder(j, bin_data)
    # mat: 2K26 ring mat + normal, brand tint on the near-grey canvas
    e.set_tex(e.mat_index("mat_canvas"), MAT, factor=mat_tint)
    # skirt = apron
    e.set_tex(e.mat_index("skirt"), APRON, factor=[1, 1, 1, 1])
    # ropes: red 2K26 rope + normal
    if any(m.get("name") == "rope" for m in j["materials"]):
        e.set_tex(e.mat_index("rope"), ROPE, factor=[1, 1, 1, 1])
    # posts: split shared 'steel' (posts vs steps); posts get the 2K26
    # corner-post texture, steps keep the bare steel PBR.
    steel = e.mat_index("steel")
    post_mat = e.clone_material(steel, "steel_post_textured")
    e.set_tex(post_mat, POST, factor=[1, 1, 1, 1])
    e.mesh_prim("posts")["material"] = post_mat
    # pads: split shared 'pad'; pads -> red stripe of turnbuckle atlas,
    # covers -> plain black region of the tb-cover atlas (no WWE logo).
    pad = e.mat_index("pad")
    cover_mat = e.clone_material(pad, "pad_cover_textured")
    e.set_tex(pad, PAD, factor=[1, 1, 1, 1])
    e.set_tex(cover_mat, COVER, factor=[1, 1, 1, 1])
    e.mesh_prim("turnbuckle_covers")["material"] = cover_mat
    # UV remaps (glTF v: flipY in three.js, so v=1 is image top;
    # red stripe spans image x 0.47-0.66, full height)
    e.remap_uv("turnbuckle_pads", 0.48, 0.65, 0.08, 0.92)
    e.remap_uv("turnbuckle_covers", 0.55, 0.75, 0.55, 0.75)
    # cage fence: keep metal PBR fallback (no texture) - per task
    out = os.path.join(OUT, out_name)
    n = save_glb(out, j, bin_data)
    print(f"WROTE {out} {n} bytes images={len(j['images'])} mats={len(j['materials'])}")
    return out

def texture_bannon_ring(src_path, out_name):
    j, bin_data = load_glb(src_path)
    e = Embedder(j, bin_data)
    # mat Plane -> ring mat (normalised warm tint from its dark-brown factor)
    e.set_tex(e.mat_index("mat_canvas"), MAT,
              factor=norm_tint([0.173, 0.141, 0.125]))
    # apron + skirt boxes -> 205 Live apron
    e.set_tex(e.mat_index("apron_dark"), APRON, factor=[1, 1, 1, 1])
    e.set_tex(e.mat_index("skirt_dark"), APRON, factor=[1, 1, 1, 1])
    # ropes (torus + boxes + cones on accent_rope) -> red 2K26 rope
    e.set_tex(e.mat_index("accent_rope"), ROPE, factor=[1, 1, 1, 1])
    # pads -> red stripe of turnbuckle atlas, UVs remapped
    e.set_tex(e.mat_index("accent_pad"), PAD, factor=[1, 1, 1, 1])
    for mesh in j["meshes"]:
        if mesh["primitives"][0].get("material") == e.mat_index("accent_pad"):
            e.remap_uv(mesh["name"], 0.48, 0.65, 0.08, 0.92)
    # deck_steel / chrome / steel_steps: keep bare metal PBR (no texture)
    out = os.path.join(OUT, out_name)
    n = save_glb(out, j, bin_data)
    print(f"WROTE {out} {n} bytes images={len(j['images'])} mats={len(j['materials'])}")
    return out

if __name__ == "__main__":
    # original flat colours, from the GLBs themselves
    texture_standin(os.path.join(SRC, "sixsided_aaa.glb"), "sixsided_aaa.glb",
                    norm_tint([0.9607843137254902, 0.7686274509803922, 0.0]))
    texture_standin(os.path.join(SRC, "sixsided_impact.glb"), "sixsided_impact.glb",
                    norm_tint([0.06274509803921569, 0.09411764705882353, 0.18823529411764706]))
    texture_standin(os.path.join(SRC, "sixsided_bannon.glb"), "sixsided_bannon.glb",
                    norm_tint([0.1607843137254902, 0.12941176470588237, 0.10980392156862745]))
    texture_standin(os.path.join(SRC, "eightsided_ring.glb"), "eightsided_ring.glb",
                    norm_tint([0.14901960784313725, 0.1568627450980392, 0.17254901960784313]))
    texture_standin(os.path.join(SRC, "eightsided_cage.glb"), "eightsided_cage.glb",
                    norm_tint([0.14901960784313725, 0.1568627450980392, 0.17254901960784313]))
    texture_bannon_ring(os.path.join(BANNON_SRC, "bannon_ring.glb"), "bannon_ring.glb")
