#!/usr/bin/env python3
"""texture_crowd_body.py — texture one converted 2K26 Audience body GLB.

Generalizes the two proven crowd-lane tools into one per-body step:
  * texture_glb.py (#266): per-mesh material split matching the .mtls slots,
    COLOR_0 (region-ID tint) stripped, body _b0_color decoded + embedded.
  * apply_head_texture.py (#283): head _h?_color (BC1) + _h?_nrm (BC7,
    texconv-decoded PNG; B channel DISCARDED, Z reconstructed from X/Y,
    G flipped for glTF — using B as Z blacks out the face).

The .mcd carries EVERY head variant as its own MESH (b0 + h0 + h1 + h2 for
men); convert with mcd2glb.py --keep to put ONE head mesh per GLB. The
head mesh keeps its variant name (C0_M_00_h1) and the head MATERIAL takes
the matching .mtls slot name (m_00_h1). The factory keys the head off the
mesh name (/_h[012]/), so variants just work.

Inputs are headerless raw BC blocks from bakedfile01.cak (mip 0 first):
  * _b0_color: BC1 1024x1024 (mip0 524,288 B)
  * _h?_color: BC1 512x512 (mip0 131,072 B)
  * _h?_nrm: texconv-decoded PNG (wrap the raw BC7 with tools/crowd/
    dds_wrap.py first, then `texconv -f R8G8B8A8_UNORM -ft png`).

Usage:
  texture_crowd_body.py <in.glb> <PREFIX> <b0_color.dds> <h0|h1|h2>
                          <h_color.dds> <out.glb> [--nrm <h_nrm.png>]
  PREFIX is the body code, e.g. M_00 (material names are lowercased).
"""
import json
import struct
import sys
import os
from io import BytesIO

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bc_decode import decode_bc1  # noqa: E402 (vendored ring-lane decoder)
from PIL import Image  # noqa: E402
import numpy as np  # noqa: E402


def pad4(n):
    return (4 - (n % 4)) % 4


def load_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, version, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, 'not a GLB'
    jlen = struct.unpack('<I', data[12:16])[0]
    assert struct.unpack('<I', data[16:20])[0] == 0x4E4F534A, 'no JSON chunk'
    js = json.loads(data[20:20 + jlen])
    bin_start = 20 + jlen
    if bin_start + 8 <= len(data):
        blen = struct.unpack('<I', data[bin_start:bin_start + 4])[0]
        assert struct.unpack('<I', data[bin_start + 4:bin_start + 8])[0] == 0x004E4942
        binary = data[bin_start + 8:bin_start + 8 + blen]
    else:
        binary = b''
    return js, binary


def write_glb(path, js, binary):
    jbytes = json.dumps(js, separators=(',', ':')).encode('utf-8')
    jbytes += b' ' * pad4(len(jbytes))
    binary = binary + b'\x00' * pad4(len(binary))
    total = 12 + 8 + len(jbytes) + 8 + len(binary)
    with open(path, 'wb') as f:
        f.write(struct.pack('<III', 0x46546C67, 2, total))
        f.write(struct.pack('<II', len(jbytes), 0x4E4F534A))
        f.write(jbytes)
        f.write(struct.pack('<II', len(binary), 0x004E4942))
        f.write(binary)


def bc1_to_png(dds_path, w, h):
    raw = open(dds_path, 'rb').read()
    lvl0 = raw[:(w // 4) * (h // 4) * 8]
    rgba = decode_bc1(lvl0, w, h)
    im = Image.fromarray(rgba, 'RGBA')
    if im.getchannel('A').getextrema() == (255, 255):
        im = im.convert('RGB')
    buf = BytesIO()
    im.save(buf, format='PNG', optimize=True)
    return buf.getvalue(), im.size, im.mode


def bc7png_to_png(png_path):
    """texconv-decoded BC7 normal map -> RGB normal PNG for glTF.

    The crowd BC7 _nrm stores X in R, Y in G, and a NON-normal scalar in
    B (measured ~110 across the face front — likely AO/cavity). Using B
    as Z points the normals backward and blacks out the face (proven
    2026-11-21). Z is RECONSTRUCTED from X/Y; B is discarded. G is
    flipped for glTF (DirectX -> OpenGL convention)."""
    im = Image.open(png_path).convert('RGB')
    rgb = np.array(im).astype(np.float32)
    x = rgb[:, :, 0] / 255.0 * 2 - 1
    y = rgb[:, :, 1] / 255.0 * 2 - 1
    z = np.sqrt(np.clip(1 - x * x - y * y, 0, 1))
    g_flipped = 255 - rgb[:, :, 1]
    out_rgb = np.stack([rgb[:, :, 0], g_flipped, z * 255], axis=-1)
    out = Image.fromarray(out_rgb.astype(np.uint8), 'RGB')
    buf = BytesIO()
    out.save(buf, format='PNG', optimize=True)
    return buf.getvalue(), out.size


def add_image(js, binary, png_bytes, name):
    bin_off = len(binary)
    binary = binary + png_bytes + b'\x00' * pad4(len(png_bytes))
    js.setdefault('bufferViews', [])
    bv = len(js['bufferViews'])
    js['bufferViews'].append({'buffer': 0, 'byteOffset': bin_off,
                              'byteLength': len(png_bytes)})
    js.setdefault('images', [])
    img_idx = len(js['images'])
    js['images'].append({'bufferView': bv, 'mimeType': 'image/png',
                         'name': name})
    js.setdefault('samplers', [])
    if not js['samplers']:
        js['samplers'].append({'magFilter': 9729, 'minFilter': 9987,
                               'wrapS': 10497, 'wrapT': 10497})
    js.setdefault('textures', [])
    tex_idx = len(js['textures'])
    js['textures'].append({'sampler': 0, 'source': img_idx})
    return binary, tex_idx


def main(argv):
    if len(argv) < 7:
        print(__doc__)
        return 2
    in_glb, prefix, b0_dds, hv, h_dds, out_glb = argv[1:7]
    nrm_png = None
    if '--nrm' in argv:
        nrm_png = argv[argv.index('--nrm') + 1]
    pre = prefix.lower()
    assert hv in ('h0', 'h1', 'h2'), 'variant must be h0|h1|h2'

    js, binary = load_glb(in_glb)

    # Body color (BC1 1024x1024).
    png, size, mode = bc1_to_png(b0_dds, 1024, 1024)
    print(f'  body {b0_dds}: {size[0]}x{size[1]} {mode} -> PNG {len(png)} B')
    binary, b0_tex = add_image(js, binary, png, f'{pre}_b0_color')

    # Head color (BC1 512x512).
    png, size, mode = bc1_to_png(h_dds, 512, 512)
    print(f'  head {h_dds}: {size[0]}x{size[1]} {mode} -> PNG {len(png)} B')
    binary, h_tex = add_image(js, binary, png, f'{pre}_{hv}_color')

    # Head normal (texconv BC7 PNG -> Z-reconstructed, G-flipped).
    nrm_tex = None
    if nrm_png:
        npng, nsize = bc7png_to_png(nrm_png)
        print(f'  nrm {nrm_png}: {nsize[0]}x{nsize[1]} (Z recon, G flip) -> PNG {len(npng)} B')
        binary, nrm_tex = add_image(js, binary, npng, f'{pre}_{hv}_nrm')

    # Per-mesh materials, matching the .mtls slot names.
    js['materials'] = [
        {'name': f'{pre}_b0',
         'pbrMetallicRoughness': {
             'baseColorFactor': [1, 1, 1, 1],
             'baseColorTexture': {'index': b0_tex},
             'metallicFactor': 0.0, 'roughnessFactor': 0.8}},
        {'name': f'{pre}_{hv}',
         'pbrMetallicRoughness': {
             'baseColorFactor': [1, 1, 1, 1],
             'baseColorTexture': {'index': h_tex},
             'metallicFactor': 0.0, 'roughnessFactor': 0.8}},
    ]
    if nrm_tex is not None:
        js['materials'][1]['normalTexture'] = {'index': nrm_tex, 'scale': 1.0}

    # Assign materials + strip COLOR_0 (region-ID tint, not colour).
    # The head mesh must be the REQUESTED variant — never put h1 textures
    # on an h0 mesh (wrong UVs/face shape).
    stripped = 0
    for mesh in js.get('meshes', []):
        name = mesh.get('name', '')
        if name.endswith('_b0'):
            mat = 0
        elif name.endswith('_' + hv):
            mat = 1
        else:
            raise SystemExit(f'unexpected mesh name {name!r} — '
                             f'expected *_b0 (body) or *_{hv} (head)')
        for prim in mesh['primitives']:
            prim['material'] = mat
            if 'COLOR_0' in prim.get('attributes', {}):
                del prim['attributes']['COLOR_0']
                stripped += 1
    print(f'  stripped COLOR_0 from {stripped} primitives; '
          f'materials: {pre}_b0 (textured) + {pre}_{hv} (textured'
          + (', normal)' if nrm_tex is not None else ')'))

    write_glb(out_glb, js, binary)
    print(f'  wrote {out_glb} ({os.path.getsize(out_glb)} B)')
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
