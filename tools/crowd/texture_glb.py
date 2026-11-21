#!/usr/bin/env python3
"""texture_glb.py — re-run the TEXTURING step on a converted 2K26 crowd GLB.

The mcd->glb converter collapses every mesh onto ONE material
(`2k26_default`) and keeps the .mcd COLOR_0 channel, which is a region-ID
tint (orange shirt / green arms / blue pants / pink feet on C_00) — NOT a
real colour. A colour map multiplied by it would come out tinted nonsense.

This tool does the per-mesh material split the .mtls files describe:

  * mesh *_b0 (body) -> material `<body>_b0`, baseColorTexture = the
    `<body>_b0_color` .dds decoded to PNG and embedded in the GLB.
  * mesh *_h0 (head) -> material `<body>_h0`, FLAT baseColorFactor
    (skin-tone placeholder). No head texture exists anywhere in hand, so
    the head is honestly flat — this is documented, not hidden.
  * COLOR_0 is stripped from every primitive (the texture is the colour
    source now; the region tints would corrupt it).

Usage:
  texture_glb.py <in.glb> <body_b0_color.dds> <out.glb> [--head-rgb R G B]

The .dds must be a DXT1/DXT3/DXT5 colour map (Pillow decodes it). The
output GLB keeps the original geometry, skin and nodes byte-identical;
only the JSON chunk changes plus the appended PNG bufferView.
"""
import json
import struct
import sys
from io import BytesIO

from PIL import Image


def pad4(n):
    return (4 - (n % 4)) % 4


def load_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, version, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, 'not a GLB'
    jlen = struct.unpack('<I', data[12:16])[0]
    jtype = struct.unpack('<I', data[16:20])[0]
    assert jtype == 0x4E4F534A, 'first chunk is not JSON'
    js = json.loads(data[20:20 + jlen])
    bin_start = 20 + jlen
    if bin_start + 8 <= len(data):
        blen = struct.unpack('<I', data[bin_start:bin_start + 4])[0]
        btype = struct.unpack('<I', data[bin_start + 4:bin_start + 8])[0]
        assert btype == 0x004E4942, 'second chunk is not BIN'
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


def dds_to_png_bytes(dds_path):
    """Decode a DXT .dds colour map to PNG bytes (RGB; alpha dropped only
    when the map is fully opaque)."""
    im = Image.open(dds_path)
    im.load()
    if im.mode == 'RGBA':
        alpha = im.getchannel('A')
        mn, mx = alpha.getextrema()
        if mn == 255 and mx == 255:
            im = im.convert('RGB')
        else:
            # Keep alpha only if it actually varies; DXT1 1-bit alpha on a
            # body map is almost always opaque.
            im = im.convert('RGBA')
    elif im.mode != 'RGB':
        im = im.convert('RGB')
    buf = BytesIO()
    im.save(buf, format='PNG', optimize=True)
    return buf.getvalue(), im.size, im.mode


def main(argv):
    if len(argv) < 4:
        print(__doc__)
        return 2
    in_glb, dds_path, out_glb = argv[1], argv[2], argv[3]
    head_rgb = [0.80, 0.62, 0.50]  # flat mid skin tone, placeholder only
    if '--head-rgb' in argv:
        i = argv.index('--head-rgb')
        head_rgb = [float(x) for x in argv[i + 1:i + 4]]

    js, binary = load_glb(in_glb)
    png, size, mode = dds_to_png_bytes(dds_path)
    print(f'DDS {dds_path}: {size[0]}x{size[1]} {mode} -> PNG {len(png)} B')

    # Append PNG to the BIN chunk; add bufferView + image + sampler + texture.
    bin_off = len(binary)
    binary = binary + png + b'\x00' * pad4(len(png))
    js.setdefault('bufferViews', [])
    img_bv = len(js['bufferViews'])
    js['bufferViews'].append({'buffer': 0, 'byteOffset': bin_off,
                              'byteLength': len(png)})
    js.setdefault('images', [])
    js['images'].append({'bufferView': img_bv, 'mimeType': 'image/png',
                         'name': 'c_00_b0_color'})
    js.setdefault('samplers', [])
    js['samplers'].append({'magFilter': 9729, 'minFilter': 9987,
                           'wrapS': 10497, 'wrapT': 10497})
    js.setdefault('textures', [])
    js['textures'].append({'sampler': 0, 'source': len(js['images']) - 1})

    # Per-mesh materials, matching the .mtls slot names.
    js['materials'] = [
        {'name': 'c_00_b0',
         'pbrMetallicRoughness': {
             'baseColorFactor': [1, 1, 1, 1],
             'baseColorTexture': {'index': 0},
             'metallicFactor': 0.0, 'roughnessFactor': 0.8}},
        {'name': 'c_00_h0',
         'pbrMetallicRoughness': {
             'baseColorFactor': head_rgb + [1],
             'metallicFactor': 0.0, 'roughnessFactor': 0.8}},
    ]

    # Assign materials + strip COLOR_0 (region-ID tint, not colour).
    stripped = 0
    for mesh in js.get('meshes', []):
        name = mesh.get('name', '')
        if name.endswith('_b0'):
            mat = 0
        elif name.endswith('_h0'):
            mat = 1
        else:
            raise SystemExit(f'unexpected mesh name {name!r} — '
                             'expected *_b0 (body) or *_h0 (head)')
        for prim in mesh['primitives']:
            prim['material'] = mat
            if 'COLOR_0' in prim.get('attributes', {}):
                del prim['attributes']['COLOR_0']
                stripped += 1
    print(f'stripped COLOR_0 from {stripped} primitives; '
          f'materials: c_00_b0 (textured) + c_00_h0 (flat)')

    write_glb(out_glb, js, binary)
    print(f'wrote {out_glb}')
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
