#!/usr/bin/env python3
"""PS2 YOBJ (.ymp) -> GLB converter for Wrestle Kingdom 1/2.

Reads the YOBJ embedded in a .ymp inside a DATA.DIP archive directly
from the DIP (the YOBJ + material table + RTX3 texture blob extend
past the .ymp's DIP table size into the following bytes, so the DIP
is the unit of read, not the extracted file).

Format (reverse-engineered 2026-11-22 from WK1 DATA.DIP, building on
xMcacutt/Yukes-YOBJ-Format-Documentation):
  - Pre-header (0x10): DUMY + pad + 'YOBJ' + u32 POF0 offset.
    All YOBJ pointers are relative to base = DUMY + 0x10.
  - Header (0x40): mesh/bone/material counts + pointers (LE u32).
  - Mesh descriptor (0x40): submesh count, hashed ptr, face ptr,
    object idx, vertex ptr, skin ptr, skin-vec count (@+0x24 --
    NOT a face count: total skin-section Vector4fs incl. headers),
    vertex count, origin (4 floats).
  - Hashed records (0x20 each, (vert_ptr-hash_ptr)/0x20 of them):
    (vert_count, bone_count, vert_buf_off, normal_buf_off,
    bone0..bone3 | -1). Each covers vert_count consecutive verts.
  - Vertex buffer: [ptr line][header line ..count,0x6c][verts xyzw].
    Normals follow: [header line][normals xyz0].
  - Skin buffers (skin_ptr..face_ptr): [header ..b0,b1,count,0x6c]
    [count Vector4f weights]. Weights are a single stream assigned
    to multi-bone (bone_count>=2) verts in hashed-record order;
    single-bone verts are 100% that bone (no weight entry).
  - Submesh descriptor (0xD0): material idx @+0x28, strip count
    @+0xC4, strip desc ptr @+0xC8, strip data ptr @+0xCC.
  - Strip descriptor (0x10): (3, 3, entry_count, data_ptr).
    Strip entries: WK1 0x20 bytes (U, V, 1.0, vert_idx @+0xC,
    1,1,1,1); WK2 0x10 bytes (U, V, vert_idx @+0x8, W). Entry size
    is auto-detected per submesh from the gap between consecutive
    strip data_ptrs: (dp[k+1]-dp[k]-0x20)/nent[k]. Triangle strips,
    alternating winding; end marker 0x00000017.
  - Bones (0x50): name[16], local pos XYZW @+0x10, Euler XYZ
    radians @+0x20, parent s32 @+0x30 (-1 = root).
  - Material names / object names: 0x10 each, after bones.
  - POF0 section at pof0_ptr (encrypted texture paths).
  - Material table after POF0 (padded to 0x800): u32 count +
    0x10 header + count x (name[16], 'txc', size u32, offset u32,
    0 u32). Texture offsets are into the RTX3 blob that follows.
  - RTX3 texture records are contiguous [64B header][pixels][CLUT]
    from the RTX3 magic. Table offsets are cumulative record sizes
    plus the first texture's offset, so header_start = RTX3 +
    (table_offset - first_table_offset) (WK1 first offset 0x270,
    WK2 0x250). Header u32[7]: 0x14 = 4-bit, 0x13 = 8-bit.
    u32[8] = (dimA<<16)|dimB (width/height order resolved by
    vertical-smoothness test). u32[9] = pixel byte length. CLUT (16
    or 256 RGBA entries, as-stored order) follows the pixels.
    4-bit: low nibble first, row-major. Record size = 64 + pixels +
    CLUT == table size.
  - Material table: WK1 aligns it to 0x800 after POF0; WK2 places
    it immediately after POF0. Both: u32 count + 0x10 header +
    count x 0x20 records. Some YOBJ materials have no texture.

Coordinate map (same as the 2K19 converter): file (x,y,z) ->
glTF (x,-y,-z) x 0.01. In WK1 file space the head is at y~-159
and the feet at y~0, so -y puts the head up.

Usage:
  yobj_ps2.py DATA.DIP <relpath-in-dip> <out.glb>
  yobj_ps2.py DATA.DIP @0x<dip-offset-of-DUMY> <out.glb>
    (raw-DIP-offset mode: for YOBJs that live in a neighbouring
    table slot, e.g. inside all.tex / col.pac, not in their own
    .ymp bytes -- drive from dumy_scan.py output)
  Textures are decoded from the RTX3 blob and embedded as PNGs.
  --no-tex skips texture embedding (placeholder materials).
"""
import argparse
import io
import json
import math
import struct
import sys

sys.path.insert(0, '.')
from dip_extract import parse_table
from PIL import Image

SCALE = 0.01


# ---------------------------------------------------------------- math
def to_gltf_pos(p):
    return (p[0] * SCALE, -p[1] * SCALE, -p[2] * SCALE)


def to_gltf_dir(v):
    x, y, z = v[0], -v[1], -v[2]
    n = math.sqrt(x * x + y * y + z * z)
    if n == 0:
        return (0.0, 0.0, 0.0)
    return (x / n, y / n, z / n)


def mat_to_gltf(m):
    c = (1.0, -1.0, -1.0)
    return [[c[i] * m[i][j] * c[j] for j in range(3)] for i in range(3)]


def mat_to_quat(m):
    tr = m[0][0] + m[1][1] + m[2][2]
    if tr > 0:
        s = math.sqrt(tr + 1.0) * 2
        return ((m[2][1] - m[1][2]) / s, (m[0][2] - m[2][0]) / s,
                (m[1][0] - m[0][1]) / s, 0.25 * s)
    if m[0][0] > m[1][1] and m[0][0] > m[2][2]:
        s = math.sqrt(1.0 + m[0][0] - m[1][1] - m[2][2]) * 2
        return (0.25 * s, (m[0][1] + m[1][0]) / s,
                (m[0][2] + m[2][0]) / s, (m[2][1] - m[1][2]) / s)
    if m[1][1] > m[2][2]:
        s = math.sqrt(1.0 + m[1][1] - m[0][0] - m[2][2]) * 2
        return ((m[0][1] + m[1][0]) / s, 0.25 * s,
                (m[1][2] + m[2][1]) / s, (m[0][2] - m[2][0]) / s)
    s = math.sqrt(1.0 + m[2][2] - m[0][0] - m[1][1]) * 2
    return ((m[0][2] + m[2][0]) / s, (m[1][2] + m[2][1]) / s,
            0.25 * s, (m[1][0] - m[0][1]) / s)


def euler_xyz_mat(rx, ry, rz):
    cx, sx = math.cos(rx), math.sin(rx)
    cy, sy = math.cos(ry), math.sin(ry)
    cz, sz = math.cos(rz), math.sin(rz)
    rxm = [[1, 0, 0], [0, cx, -sx], [0, sx, cx]]
    rym = [[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]
    rzm = [[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]

    def mm(a, b):
        return [[sum(a[i][k] * b[k][j] for k in range(3))
                 for j in range(3)] for i in range(3)]

    return mm(rzm, mm(rym, rxm))


def mm3(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3))
             for j in range(3)] for i in range(3)]


def mv3(m, v):
    return tuple(sum(m[i][k] * v[k] for k in range(3)) for i in range(3))


def invert_rt(rot, pos):
    rt = [[rot[j][i] for j in range(3)] for i in range(3)]
    tp = tuple(-sum(rt[i][k] * pos[k] for k in range(3))
               for i in range(3))
    return [rt[0][0], rt[1][0], rt[2][0], 0.0,
            rt[0][1], rt[1][1], rt[2][1], 0.0,
            rt[0][2], rt[1][2], rt[2][2], 0.0,
            tp[0], tp[1], tp[2], 1.0]


# ---------------------------------------------------------------- GLB
class GlbBuilder:
    def __init__(self):
        self.buf = bytearray()
        self.accessors = []
        self.buffer_views = []

    def add_data(self, data, target=None):
        while len(self.buf) % 4:
            self.buf.append(0)
        off = len(self.buf)
        self.buf += data
        bv = {"buffer": 0, "byteOffset": off, "byteLength": len(data)}
        if target is not None:
            bv["target"] = target
        self.buffer_views.append(bv)
        return len(self.buffer_views) - 1

    def add_accessor(self, bv, component_type, count, type_, min_=None,
                     max_=None):
        acc = {"bufferView": bv, "componentType": component_type,
               "count": count, "type": type_}
        if min_ is not None:
            acc["min"] = min_
            acc["max"] = max_
        self.accessors.append(acc)
        return len(self.accessors) - 1

    def vec3(self, items, target=34962):
        data = struct.pack(f"<{len(items) * 3}f",
                           *[c for v in items for c in v])
        bv = self.add_data(data, target)
        mn = [min(v[i] for v in items) for i in range(3)]
        mx = [max(v[i] for v in items) for i in range(3)]
        return self.add_accessor(bv, 5126, len(items), "VEC3", mn, mx)

    def vec2(self, items, target=34962):
        data = struct.pack(f"<{len(items) * 2}f",
                           *[c for v in items for c in v])
        bv = self.add_data(data, target)
        mn = [min(v[i] for v in items) for i in range(2)]
        mx = [max(v[i] for v in items) for i in range(2)]
        return self.add_accessor(bv, 5126, len(items), "VEC2", mn, mx)

    def uvec4(self, items, target=34962):
        data = struct.pack(f"<{len(items) * 4}H",
                           *[c for v in items for c in v])
        bv = self.add_data(data, target)
        return self.add_accessor(bv, 5123, len(items), "VEC4")

    def vec4f(self, items, target=34962):
        data = struct.pack(f"<{len(items) * 4}f",
                           *[c for v in items for c in v])
        bv = self.add_data(data, target)
        return self.add_accessor(bv, 5126, len(items), "VEC4")

    def indices(self, faces):
        flat = [i for tri in faces for i in tri]
        if flat and max(flat) < 65536:
            data = struct.pack(f"<{len(flat)}H", *flat)
            bv = self.add_data(data, 34963)
            return self.add_accessor(bv, 5123, len(flat), "SCALAR")
        data = struct.pack(f"<{len(flat)}I", *flat)
        bv = self.add_data(data, 34963)
        return self.add_accessor(bv, 5125, len(flat), "SCALAR")

    def mat4s(self, mats):
        data = struct.pack(f"<{len(mats) * 16}f",
                           *[c for m in mats for c in m])
        bv = self.add_data(data)
        return self.add_accessor(bv, 5126, len(mats), "MAT4")


# ---------------------------------------------------------------- parse
class YOBJ:
    def __init__(self, dip_bytes, base):
        d = dip_bytes
        self.d = d
        self.base = base
        self.mesh_c, self.bone_c, self.mat_c = struct.unpack_from(
            '<3I', d, base + 0x10)
        (self.mesh_ptr, self.bone_ptr, self.matn_ptr,
         self.objn_ptr) = struct.unpack_from('<4I', d, base + 0x1C)
        self.obj_c = struct.unpack_from('<I', d, base + 0x2C)[0]
        self.pof0_ptr = struct.unpack_from('<I', d, base + 0x04)[0]
        self.bones = []
        for i in range(self.bone_c):
            o = base + self.bone_ptr + i * 0x50
            name = d[o:o + 16].split(b'\x00')[0]
            try:
                name = name.decode('ascii')
            except UnicodeDecodeError:
                name = name.decode('shift_jis', 'replace')
            pos = struct.unpack_from('<4f', d, o + 0x10)[:3]
            rot = struct.unpack_from('<3f', d, o + 0x20)
            parent = struct.unpack_from('<i', d, o + 0x30)[0]
            self.bones.append({'name': name, 'pos': pos, 'rot': rot,
                               'parent': parent})
        self.mat_names = []
        for i in range(self.mat_c):
            o = base + self.matn_ptr + i * 0x10
            self.mat_names.append(
                d[o:o + 16].split(b'\x00')[0].decode('ascii', 'replace'))
        self.obj_names = []
        for i in range(self.obj_c):
            o = base + self.objn_ptr + i * 0x10
            raw = d[o:o + 16].split(b'\x00')[0]
            try:
                self.obj_names.append(raw.decode('ascii'))
            except UnicodeDecodeError:
                self.obj_names.append(raw.decode('shift_jis', 'replace'))
        self.strip_entry_size = self.detect_strip_entry_size()

    def detect_strip_entry_size(self):
        """Strip entry size is a property of the file: WK1 0x20
        (idx @+0xC), WK2 0x10 (idx @+0x8). Detect from the gap
        between the first two strips' data_ptrs of the first
        multi-strip submesh found (each strip block is a 0x20 header
        + nent entries). Returns (entry_size, idx_offset)."""
        d = self.d
        base = self.base
        for mi in range(self.mesh_c):
            md = self.mesh_desc(mi)
            for s in range(md['sub']):
                sd = base + md['face_ptr'] + s * 0xD0
                strip_c = struct.unpack_from('<I', d, sd + 0xC4)[0]
                if strip_c < 2:
                    continue
                strip_desc_p = struct.unpack_from('<I', d, sd + 0xC8)[0]
                sp0 = base + strip_desc_p
                sp1 = base + strip_desc_p + 0x10
                n0 = struct.unpack_from('<I', d, sp0 + 8)[0]
                dp0 = struct.unpack_from('<I', d, sp0 + 12)[0]
                dp1 = struct.unpack_from('<I', d, sp1 + 12)[0]
                if n0 > 0 and (dp1 - dp0 - 0x20) % n0 == 0:
                    cand = (dp1 - dp0 - 0x20) // n0
                    if cand == 0x10:
                        return (0x10, 0x8)
                    if cand == 0x20:
                        return (0x20, 0xC)
        return (0x20, 0xC)

    def mesh_desc(self, mi):
        d = self.d
        md = self.base + self.mesh_ptr + mi * 0x40
        vals = struct.unpack_from('<11I', d, md)
        origin = struct.unpack_from('<4f', d, md + 0x30)
        return {'sub': vals[1], 'hash_ptr': vals[2], 'face_ptr': vals[3],
                'obj': vals[4], 'vert_ptr': vals[6], 'skin_ptr': vals[7],
                'skin_vecs': vals[9], 'verts': vals[10], 'origin': origin}

    def parse_mesh(self, mi):
        """Returns dict with verts/normals (file coords), per-vertex
        skin [(bone, weight)...], and per-submesh triangle lists
        (indices into the mesh vertex list + per-corner UVs)."""
        d = self.d
        base = self.base
        md = self.mesh_desc(mi)
        nverts = md['verts']
        # --- vertices ---
        vp = base + md['vert_ptr']
        verts = [struct.unpack_from('<4f', d, vp + 0x20 + i * 0x10)[:3]
                 for i in range(nverts)]
        # --- normals (header line after verts, then xyz0 quads) ---
        np_ = vp + 0x20 + nverts * 0x10 + 0x10
        normals = [struct.unpack_from('<4f', d, np_ + i * 0x10)[:3]
                   for i in range(nverts)]
        # --- hashed skin records ---
        nrec = (md['vert_ptr'] - md['hash_ptr']) // 0x20
        records = []
        vbase = vp + 0x20  # file offset of vertex 0
        for r in range(nrec):
            rec = struct.unpack_from('<8I', d,
                                     base + md['hash_ptr'] + r * 0x20)
            cnt, nb, coff, doff = rec[0], rec[1], rec[2], rec[3]
            bones = [b for b in rec[4:8] if b != 0xFFFFFFFF]
            vstart = (base + coff - vbase) // 0x10
            records.append({'count': cnt, 'nbones': nb, 'vstart': vstart,
                            'bones': bones})
        # --- skin weight stream (concatenated buffers) ---
        weights = []
        p = md['skin_ptr']
        while p < md['face_ptr']:
            cnt = d[base + p + 0xE]
            cmd = d[base + p + 0xF]
            assert cmd == 0x6C, f'mesh {mi} skin cmd {cmd:#x} != 0x6c'
            for i in range(cnt):
                weights.append(struct.unpack_from(
                    '<4f', d, base + p + 0x10 + i * 0x10))
            p += 0x10 + cnt * 0x10
        assert p == md['face_ptr'], (f'mesh {mi} skin walk ended '
                                     f'{p:#x} != face_ptr {md["face_ptr"]:#x}')
        # --- assign weights to verts ---
        skin = [None] * nverts
        wi = 0
        for rec in records:
            if rec['nbones'] == 1:
                for v in range(rec['vstart'],
                               rec['vstart'] + rec['count']):
                    skin[v] = [(rec['bones'][0], 1.0)]
            else:
                assert len(rec['bones']) == rec['nbones'], (
                    f'mesh {mi} record bone count mismatch')
                for v in range(rec['vstart'],
                               rec['vstart'] + rec['count']):
                    w = weights[wi]
                    wi += 1
                    skin[v] = [(b, w[j])
                               for j, b in enumerate(rec['bones'])
                               if w[j] != 0.0]
        assert wi == len(weights), (f'mesh {mi} consumed {wi} of '
                                    f'{len(weights)} weights')
        assert all(s is not None for s in skin), f'mesh {mi} unskinned verts'
        # --- submeshes / strips ---
        subs = []
        for s in range(md['sub']):
            sd = base + md['face_ptr'] + s * 0xD0
            mat_idx = struct.unpack_from('<I', d, sd + 0x28)[0]
            strip_c = struct.unpack_from('<I', d, sd + 0xC4)[0]
            strip_desc_p = struct.unpack_from('<I', d, sd + 0xC8)[0]
            # Strip entry size: WK1 0x20, WK2 0x10. It is a property
            # of the FILE, detected once per YOBJ (see
            # YOBJ.detect_strip_entry_size) — single-strip submeshes
            # cannot self-detect and must use the file-level value.
            ent_size, idx_off = self.strip_entry_size
            tris = []  # (i0, i1, i2, uv0, uv1, uv2)
            for k in range(strip_c):
                sp = base + strip_desc_p + k * 0x10
                fvc, _u, nent, dp = struct.unpack_from('<4I', d, sp)
                entries = []
                for e in range(nent):
                    uu, vv = struct.unpack_from(
                        '<2f', d, base + dp + e * ent_size)
                    vi = struct.unpack_from(
                        '<I', d, base + dp + e * ent_size + idx_off)[0]
                    entries.append((vi, uu, vv))
                for t in range(nent - 2):
                    a, b, c = entries[t], entries[t + 1], entries[t + 2]
                    if t % 2 == 0:
                        tris.append((a, b, c))
                    else:
                        tris.append((a, c, b))
            subs.append({'mat': mat_idx, 'tris': tris})
        return {'verts': verts, 'normals': normals, 'skin': skin,
                'subs': subs, 'obj': md['obj'], 'origin': md['origin']}


def find_ymp(dip_bytes, target):
    hdr, data_start, records = parse_table(dip_bytes)
    files = [(i, r) for i, r in sorted(records.items()) if r[0] == 255]
    off = data_start
    for i, (a, b, name, full) in files:
        size = b * 32
        rel = full[len('root/'):] if full.startswith('root/') else full
        if rel == target:
            return off, size
        off += size
    raise ValueError(f'{target} not in DIP')


def parse_material_table(dip_bytes, yobj):
    """Material table sits after the POF0 section. WK1 aligns it to
    the next 0x800 boundary; WK2 places it immediately after POF0.
    Layout (both): u32 count + 0x10 header + count x 0x20 records
    (name[16], 'txc', tex_size u32, tex_offset u32, 0). Some YOBJ
    materials have no texture (no 'txc' record) — those are skipped.
    Returns list of (name, tex_size, tex_offset) and the RTX3 offset
    (first byte after the last record)."""
    d = dip_bytes
    base = yobj.base
    pof = base + yobj.pof0_ptr
    assert d[pof:pof + 4] == b'POF0', 'POF0 magic missing'
    pof_len = struct.unpack_from('<I', d, pof + 4)[0]
    pof_end = pof + 8 + pof_len
    candidates = [(pof_end + 0x7FF) & ~0x7FF, pof_end]
    for mt in candidates:
        cnt = struct.unpack_from('<I', d, mt)[0]
        if not (0 < cnt <= 64):
            continue
        p = mt + 0x10
        if d[p + 16:p + 20] != b'txc\x00':
            continue
        mats = []
        for i in range(cnt):
            if d[p + 16:p + 20] == b'txc\x00':
                name = d[p:p + 16].split(b'\x00')[0].decode(
                    'ascii', 'replace')
                size, off = struct.unpack_from('<2I', d, p + 20)
                mats.append((name, size, off))
            p += 0x20
        if mats:
            return mats, p  # p = RTX3 blob start
    raise AssertionError('material table not found (no txc record at '
                         'either candidate offset)')


def _rtx3_decode_pixels(raw, w, h, bpp, off):
    idx = [[0] * w for _ in range(h)]
    if bpp == 8:
        for y in range(h):
            for x in range(w):
                idx[y][x] = raw[off + y * w + x]
    else:
        for i in range(w * h):
            b = raw[off + i // 2]
            v = (b & 0xF) if i % 2 == 0 else (b >> 4)
            idx[i // w][i % w] = v
    return idx


def _rtx3_smoothness(idx, w, h):
    tot, n = 0, 0
    for y in range(h - 1):
        for x in range(w):
            tot += abs(idx[y][x] - idx[y + 1][x])
            n += 1
    return tot / max(n, 1)


def decode_rtx3_textures(dip_bytes, mat_table, rtx_off):
    """Decode every RTX3 texture to PNG bytes. Returns
    {name: (png_bytes, w, h)}."""
    d = dip_bytes
    out = {}
    # Table offsets are cumulative record sizes plus the first
    # texture's offset (WK1 0x270, WK2 0x250) — the bias is the first
    # record's offset, so header_start = blob + (off - first_off).
    first_off = mat_table[0][2] if mat_table else 0
    for name, size, toff in mat_table:
        hstart = rtx_off + toff - first_off
        hdr = d[hstart:hstart + 64]
        if hdr[:4] != b'RTX3':
            print(f'  tex {name}: header magic not RTX3, skipped')
            continue
        u32 = struct.unpack_from('<16I', hdr, 0)
        bpp = 8 if u32[7] == 0x13 else 4
        dim_a, dim_b = (u32[8] >> 16) & 0xFFFF, u32[8] & 0xFFFF
        plen = u32[9]
        pstart = hstart + 64
        nclut = 256 if bpp == 8 else 16
        clut = [struct.unpack_from('<4B', d, pstart + plen + i * 4)
                for i in range(nclut)]
        best = None
        for (w, h) in [(dim_a, dim_b), (dim_b, dim_a)]:
            if w * h * bpp // 8 != plen:
                continue
            idx = _rtx3_decode_pixels(d, w, h, bpp, pstart)
            s = _rtx3_smoothness(idx, w, h)
            if best is None or s < best[0]:
                best = (s, w, h, idx)
        if best is None:
            print(f'  tex {name}: no dims fit plen={plen:#x}, skipped')
            continue
        s, w, h, idx = best
        img = Image.new('RGB', (w, h))
        px = img.load()
        for y in range(h):
            for x in range(w):
                c = clut[idx[y][x]]
                px[x, y] = (c[0], c[1], c[2])
        buf = io.BytesIO()
        img.save(buf, 'PNG')
        out[name] = (buf.getvalue(), w, h)
    return out


def build_gltf(yobj, meshes, mat_table, textures=None):
    b = GlbBuilder()
    gltf = {'asset': {'version': '2.0', 'generator': 'yobj_ps2.py'},
            'scene': 0, 'scenes': [{'nodes': [0]}],
            'nodes': [], 'meshes': [], 'materials': [], 'skins': [],
            'accessors': b.accessors, 'bufferViews': b.buffer_views,
            'buffers': [{'byteLength': 0}]}
    # --- textures (embedded PNGs) ---
    tex_index = {}
    if textures:
        gltf['images'] = []
        gltf['textures'] = []
        for name, (png, w, h) in textures.items():
            bv = b.add_data(png)
            gltf['images'].append({'bufferView': bv,
                                   'mimeType': 'image/png',
                                   'name': name})
            gltf['textures'].append({'source': len(gltf['images']) - 1})
            tex_index[name] = len(gltf['textures']) - 1
    # --- skeleton: FK world transforms (glTF frame) ---
    nb = len(yobj.bones)
    local_rot, local_pos = [], []
    for bone in yobj.bones:
        r = mat_to_gltf(euler_xyz_mat(*bone['rot']))
        local_rot.append(r)
        local_pos.append(to_gltf_pos(bone['pos']))
    world_rot, world_pos = [None] * nb, [None] * nb

    def fk(i):
        if world_rot[i] is not None:
            return
        par = yobj.bones[i]['parent']
        if par < 0:
            world_rot[i] = local_rot[i]
            world_pos[i] = local_pos[i]
        else:
            fk(par)
            world_rot[i] = mm3(world_rot[par], local_rot[i])
            rp = mv3(world_rot[par], local_pos[i])
            world_pos[i] = tuple(world_pos[par][k] + rp[k]
                                 for k in range(3))
    for i in range(nb):
        fk(i)
    ibms = [invert_rt(world_rot[i], world_pos[i]) for i in range(nb)]
    ibm_acc = b.mat4s(ibms)
    # --- nodes: 0 = armature root, 1..nb = joints ---
    gltf['nodes'].append({'name': 'Armature', 'children': [1]})
    for i, bone in enumerate(yobj.bones):
        par = bone['parent']
        node = {'name': bone['name'],
                'translation': list(local_pos[i]),
                'rotation': list(mat_to_quat(local_rot[i]))}
        children = [1 + j for j, b2 in enumerate(yobj.bones)
                    if b2['parent'] == i]
        if children:
            node['children'] = children
        gltf['nodes'].append(node)
    joint_nodes = list(range(1, nb + 1))
    gltf['skins'].append({'inverseBindMatrices': ibm_acc,
                          'joints': joint_nodes, 'skeleton': 1})
    # --- materials (baseColorTexture from the RTX3 blob) ---
    for name in yobj.mat_names:
        mat = {'name': name}
        if name in tex_index:
            mat['pbrMetallicRoughness'] = {
                'baseColorTexture': {'index': tex_index[name]},
                'metallicFactor': 0.0, 'roughnessFactor': 0.9}
        gltf['materials'].append(mat)
    # --- meshes: one glTF mesh per YOBJ mesh, one primitive per submesh ---
    mesh_nodes = []
    total_tris = 0
    for mi, m in enumerate(meshes):
        pos_g = [to_gltf_pos(v) for v in m['verts']]
        nor_g = [to_gltf_dir(v) for v in m['normals']]
        prims = []
        for sub in m['subs']:
            # SKIP the 'blood' overlay mesh (l2 gate finding): WK2 YOBJs
            # carry an untextured 'blood' face plate (the in-game
            # bleeding overlay, hidden until bloodied). Emitting it as
            # an opaque mesh renders a flat white plate occluding the
            # textured face beneath. The material stays in the list
            # (unused) so material indices stay aligned.
            if yobj.mat_names[sub['mat']] == 'blood':
                continue
            # UV expansion: (vert, U, V) -> new index
            vmap = {}
            p_out, n_out, uv_out, j_out, w_out = [], [], [], [], []
            tris = []
            for (a, bb, c) in sub['tris']:
                tri = []
                for (vi, uu, vv) in (a, bb, c):
                    key = (vi, uu, vv)
                    if key not in vmap:
                        vmap[key] = len(p_out)
                        p_out.append(pos_g[vi])
                        n_out.append(nor_g[vi])
                        uv_out.append((uu, vv))
                        sk = m['skin'][vi]
                        joints = [s[0] for s in sk] + [0] * (4 - len(sk))
                        wts = [s[1] for s in sk] + [0.0] * (4 - len(sk))
                        j_out.append(tuple(joints[:4]))
                        w_out.append(tuple(wts[:4]))
                    tri.append(vmap[key])
                # winding check: flip if geometric normal opposes
                # the vertex normals
                p0, p1, p2 = (p_out[tri[0]], p_out[tri[1]],
                              p_out[tri[2]])
                e1 = tuple(p1[k] - p0[k] for k in range(3))
                e2 = tuple(p2[k] - p0[k] for k in range(3))
                gn = (e1[1] * e2[2] - e1[2] * e2[1],
                      e1[2] * e2[0] - e1[0] * e2[2],
                      e1[0] * e2[1] - e1[1] * e2[0])
                an = tuple(sum(n_out[tri[t]][k] for t in range(3))
                           for k in range(3))
                if sum(gn[k] * an[k] for k in range(3)) < 0:
                    tri = [tri[0], tri[2], tri[1]]
                tris.append(tuple(tri))
            if not tris:
                continue
            total_tris += len(tris)
            prim = {
                'attributes': {
                    'POSITION': b.vec3(p_out),
                    'NORMAL': b.vec3(n_out),
                    'TEXCOORD_0': b.vec2(uv_out),
                    'JOINTS_0': b.uvec4(j_out),
                    'WEIGHTS_0': b.vec4f(w_out),
                },
                'indices': b.indices(tris),
                'material': sub['mat'],
            }
            prims.append(prim)
        if not prims:
            continue
        midx = len(gltf['meshes'])
        gltf['meshes'].append({'name': f'mesh_{mi:02d}',
                               'primitives': prims,
                               'extras': {'yobj_object':
                                          yobj.obj_names[m['obj']]}})
        nidx = len(gltf['nodes'])
        gltf['nodes'].append({'name': f'mesh_{mi:02d}', 'mesh': midx,
                              'skin': 0})
        mesh_nodes.append(nidx)
    gltf['scenes'][0]['nodes'] = [0] + mesh_nodes
    gltf['buffers'][0]['byteLength'] = len(b.buf)
    return gltf, b, total_tris


def write_glb(gltf, b, out_path):
    js = json.dumps(gltf, separators=(',', ':')).encode('utf-8')
    while len(js) % 4:
        js += b' '
    bin_ = bytes(b.buf)
    while len(bin_) % 4:
        bin_ += b'\x00'
    total = 12 + 8 + len(js) + 8 + len(bin_)
    with open(out_path, 'wb') as f:
        f.write(struct.pack('<4sII', b'glTF', 2, total))
        f.write(struct.pack('<2I', len(js), 0x4E4F534A))
        f.write(js)
        f.write(struct.pack('<2I', len(bin_), 0x004E4942))
        f.write(bin_)


def convert(dip_path, target, out_path, no_tex=False):
    with open(dip_path, 'rb') as f:
        d = f.read()
    if target.startswith('@'):
        # raw DIP offset of the DUMY magic (dumy_scan.py output)
        dumy_off = int(target[1:], 0)
        assert d[dumy_off:dumy_off + 4] == b'DUMY', (
            f'{target}: no DUMY at that DIP offset')
        base = dumy_off + 0x10
        label = target
    else:
        off, size = find_ymp(d, target)
        ymp = d[off:off + size]
        dy = ymp.find(b'DUMY')
        if dy < 0:
            raise ValueError(f'{target}: no DUMY/YOBJ in extracted bytes')
        base = off + dy + 0x10
        label = target
    yobj = YOBJ(d, base)
    print(f'{label}: meshes={yobj.mesh_c} bones={yobj.bone_c} '
          f'mats={yobj.mat_c} objs={yobj.obj_names}')
    meshes = []
    for mi in range(yobj.mesh_c):
        m = yobj.parse_mesh(mi)
        meshes.append(m)
        ntris = sum(len(s['tris']) for s in m['subs'])
        print(f'  mesh {mi:02d}: {len(m["verts"])} verts, '
              f'{ntris} tris, {len(m["subs"])} submeshes')
    textures = None
    try:
        mat_table, rtx_off = parse_material_table(d, yobj)
        print(f'  material table: {len(mat_table)} mats, '
              f'RTX3 @{rtx_off:#x} ({d[rtx_off:rtx_off + 4]})')
        if not no_tex:
            textures = decode_rtx3_textures(d, mat_table, rtx_off)
            print(f'  decoded {len(textures)} RTX3 textures')
    except AssertionError as e:
        print(f'  material table parse failed: {e}')
        mat_table = []
    # A10 check: any weight on bone 0 ('null')?
    null_w = 0
    for m in meshes:
        for sk in m['skin']:
            for bone_i, w in sk:
                if bone_i == 0 and w != 0.0:
                    null_w += 1
    print(f'  bone-0 (null) weighted slots: {null_w}')
    gltf, b, total_tris = build_gltf(yobj, meshes, mat_table, textures)
    write_glb(gltf, b, out_path)
    print(f'  wrote {out_path}: {total_tris} tris, '
          f'{len(gltf["meshes"])} meshes, {len(yobj.bones)} joints')
    return total_tris


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('dip')
    ap.add_argument('ymp')
    ap.add_argument('out')
    ap.add_argument('--no-tex', action='store_true')
    args = ap.parse_args()
    convert(args.dip, args.ymp, args.out, no_tex=args.no_tex)


if __name__ == '__main__':
    main()
