#!/usr/bin/env python3
"""apply_head_texture.py — put a real 2K26 head texture on a crowd GLB.

Takes the PR #266 C_00 GLB (flat head) + the real C_00_h0_color/_nrm files
extracted from bakedfile01.cak (headerless raw BC blocks, CAK output)
and produces a GLB whose c_00_h0 material carries the real face.

  * _color is BC1 512x512 (full mip chain in file; mip 0 used), decoded
    with the ring lane's bc_decode.py.
  * _nrm is BC7 512x512 — NOT BC5 (the ring lane's BC5 proof is for
    ring normals; crowd head normals are BC7, proven 2026-11-21:
    BC1/BC3/BC5 all give noise, texconv BC7 gives a coherent face
    normal map on all 32 files). Decode it FIRST with texconv
    (DirectXTex, ships in AudienceLab_1.1.0.zip): wrap the raw file
    with tools/crowd/dds_wrap.py (DX10 BC7 header), run
    `texconv -f R8G8B8A8_UNORM -ft png`, then pass the PNG here.
    The G channel is flipped for glTF (DirectX -> OpenGL convention).
  * Geometry, skin, nodes, and the body material are untouched.

Usage:
  apply_head_texture.py <in.glb> <h0_color.dds> <out.glb> [--nrm <h0_nrm.png>]
"""
import json
import struct
import sys
import os
from io import BytesIO

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bc_decode import decode_bc1  # noqa: E402  (color only; _nrm is BC7, see above; vendored, see bc_decode.py)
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


def mip0_size(w, h, bpb):
    return (w // 4) * (h // 4) * bpb


def bc1_to_png(dds_path, w=512, h=512):
    raw = open(dds_path, 'rb').read()
    lvl0 = raw[:mip0_size(w, h, 8)]
    rgba = decode_bc1(lvl0, w, h)
    im = Image.fromarray(rgba, 'RGBA')
    # Drop alpha if fully opaque (face maps are opaque).
    if im.getchannel('A').getextrema() == (255, 255):
        im = im.convert('RGB')
    buf = BytesIO()
    im.save(buf, format='PNG', optimize=True)
    return buf.getvalue(), im.size, im.mode


def bc7png_to_png(png_path):
    """texconv-decoded BC7 normal map (RGBA PNG) -> RGB normal PNG for glTF.

    The crowd BC7 _nrm stores X in R, Y in G, and a NON-normal scalar in
    B (measured: B ~110 across the whole face front, where a real Z
    would be ~255 — B is flat-ish per material, likely AO/cavity).
    Using B as Z points the normals backward and blacks out the face
    in render (proven 2026-11-21). So Z is RECONSTRUCTED from X/Y
    (like decode_bc5 does) and B is discarded. G is flipped for glTF
    (DirectX -> OpenGL convention, same rule the ring lane proved
    for its BC5 normals)."""
    im = Image.open(png_path).convert('RGB')
    rgb = np.array(im).astype(np.float32)
    x = rgb[:, :, 0] / 255.0 * 2 - 1
    y = rgb[:, :, 1] / 255.0 * 2 - 1
    z = np.sqrt(np.clip(1 - x * x - y * y, 0, 1))
    g_flipped = 255 - rgb[:, :, 1]  # flip G: DirectX -> OpenGL/glTF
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
    if len(argv) < 4:
        print(__doc__)
        return 2
    in_glb, color_dds, out_glb = argv[1], argv[2], argv[3]
    nrm_dds = None
    if '--nrm' in argv:
        nrm_dds = argv[argv.index('--nrm') + 1]

    js, binary = load_glb(in_glb)

    png, size, mode = bc1_to_png(color_dds)
    print(f'head color {color_dds}: {size[0]}x{size[1]} {mode} -> PNG {len(png)} B')
    binary, color_tex = add_image(js, binary, png, 'c_00_h0_color')

    nrm_tex = None
    if nrm_dds:
        npng, nsize = bc7png_to_png(nrm_dds)
        print(f'head nrm {nrm_dds}: {nsize[0]}x{nsize[1]} (G flipped) -> PNG {len(npng)} B')
        binary, nrm_tex = add_image(js, binary, npng, 'c_00_h0_nrm')

    # Find the head material (name ends _h0) and give it the real textures.
    head_mat = None
    for m in js.get('materials', []):
        if m.get('name', '').endswith('_h0'):
            head_mat = m
            break
    assert head_mat is not None, 'no *_h0 material in GLB'
    pbr = head_mat.setdefault('pbrMetallicRoughness', {})
    pbr['baseColorFactor'] = [1, 1, 1, 1]
    pbr['baseColorTexture'] = {'index': color_tex}
    if nrm_tex is not None:
        head_mat['normalTexture'] = {'index': nrm_tex, 'scale': 1.0}
    print(f"material {head_mat['name']}: baseColorTexture={color_tex}"
          + (f' normalTexture={nrm_tex}' if nrm_tex is not None else ''))

    write_glb(out_glb, js, binary)
    print(f'wrote {out_glb} ({os.path.getsize(out_glb)} B)')
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
