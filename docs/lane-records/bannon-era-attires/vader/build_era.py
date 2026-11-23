#!/usr/bin/env python3
"""build_era.py — build the VPW2-era (2000) Vader attire GLB from the
Breezus 2K26 Vader RAW '12 GLB (the_cubist_vader_raw_12.glb).

VPW2 Vader look (eye-checked vs assets/reference/vpw2/hidden-25/renders/vader.png):
  NO MASK — bare head, blond hair, scowling face
  BARE chest/belly (no singlet)
  BLACK high-waisted trunks
  Black knee bands; RED lace-up boots

Transfer onto the modern 2K26 model (rig/skeleton untouched):
  1. Hide M_Mask node  -> bare head (Vader's own face texture underneath)
  2. Hide M_Outfit node -> bare chest + legs (M_Body skin) + M_Underwear briefs
  3. Recolor M_Underwear texture: red side panels/patches -> black (pure black trunks)
  4. M_Shoes kept as-is: already red lace-ups (VPW2 match)
  5. M_R/L_A_Acce kept as-is: black wrist tape (reads as tape, not anachronistic)
  6. Rename root node 'The Cubist (Vader RAW 12)' -> 'Vader (VPW2 2000)'

Known gap: the 2K26 head texture is bald (skin-toned scalp, no hair mesh) —
the VPW2 blond hair does not transfer. Noted in WORKLOG + PR body; the
face/gear read is what the gate checks.

Geometry/skin bytes are untouched (only node mesh refs + one image change),
so the base GLB's 8/8 gate pass carries over modulo the re-run below.

Usage: python3 build_era.py <in.glb> <out.glb>
"""
import io
import json
import struct
import sys

import numpy as np
from PIL import Image

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942


def load_glb(path):
    data = open(path, 'rb').read()
    assert data[:4] == b'glTF', 'not a GLB'
    jlen = struct.unpack('<I', data[12:16])[0]
    js = json.loads(data[20:20 + jlen])
    blen = struct.unpack('<I', data[20 + jlen:24 + jlen])[0]
    binary = data[20 + jlen + 8: 20 + jlen + 8 + blen]
    return js, binary


def recolor_underwear_black(jpg_bytes):
    """Paint the underwear texture's red regions pure black (VPW2 trunks)."""
    im = Image.open(io.BytesIO(jpg_bytes)).convert('RGB')
    a = np.asarray(im).astype(np.int16)
    red = (a[:, :, 0] > 100) & ((a[:, :, 0] - a[:, :, 1]) > 60) & \
        ((a[:, :, 0] - a[:, :, 2]) > 60)
    # 1px dilation to eat JPEG fringe at red/black boundaries
    dil = red.copy()
    dil[1:, :] |= red[:-1, :]
    dil[:-1, :] |= red[1:, :]
    dil[:, 1:] |= red[:, :-1]
    dil[:, :-1] |= red[:, 1:]
    n = int(dil.sum())
    a[dil] = (0, 0, 0)
    out = io.BytesIO()
    Image.fromarray(a.astype(np.uint8)).save(out, 'JPEG', quality=92)
    return out.getvalue(), n, int(red.sum())


def main():
    in_path, out_path = sys.argv[1], sys.argv[2]
    js, binary = load_glb(in_path)

    # 1+2. Hide M_Mask and M_Outfit nodes (drop their mesh ref; node stays
    # as an empty transform — no index shifts anywhere).
    mesh_idx = {m['name']: i for i, m in enumerate(js['meshes'])}
    hidden = []
    for name in ('M_Mask', 'M_Outfit'):
        mi = mesh_idx[name]
        for node in js['nodes']:
            if node.get('mesh') == mi:
                del node['mesh']
                hidden.append((name, node.get('name')))
    print('hidden nodes:', hidden)
    assert len(hidden) == 2, 'expected exactly 2 hidden nodes, got %s' % hidden

    # 6. Rename root node.
    for node in js['nodes']:
        if node.get('name') == 'The Cubist (Vader RAW 12)':
            node['name'] = 'Vader (VPW2 2000)'
            print('renamed root node')

    # 3. Recolor underwear texture (image named underwear_color).
    img_idx = None
    for i, img in enumerate(js['images']):
        if img.get('name') == 'underwear_color':
            img_idx = i
            break
    assert img_idx is not None, 'underwear_color image not found'
    img = js['images'][img_idx]
    bv = js['bufferViews'][img['bufferView']]
    off = bv.get('byteOffset', 0)
    old_jpg = binary[off:off + bv['byteLength']]
    new_jpg, n_black, n_red = recolor_underwear_black(old_jpg)
    print('underwear recolor: red px %d, blacked (dilated) %d, %d -> %d bytes'
          % (n_red, n_black, len(old_jpg), len(new_jpg)))

    # 4. Rebuild BIN: copy every bufferView in order with 4-byte alignment,
    #    swapping in the new underwear JPEG. Accessors reference bufferViews
    #    by index, so only byteOffsets change.
    new_bin = bytearray()
    for bi, bview in enumerate(js['bufferViews']):
        boff = bview.get('byteOffset', 0)
        blen = bview['byteLength']
        chunk = new_jpg if bi == img['bufferView'] else binary[boff:boff + blen]
        while len(new_bin) % 4:
            new_bin.append(0)
        bview['byteOffset'] = len(new_bin)
        bview['byteLength'] = len(chunk)
        new_bin.extend(chunk)
    while len(new_bin) % 4:
        new_bin.append(0)
    js['buffers'][0]['byteLength'] = len(new_bin)

    # 5. Write GLB.
    jbytes = json.dumps(js, separators=(',', ':')).encode('utf-8')
    while len(jbytes) % 4:
        jbytes += b' '
    total = 12 + 8 + len(jbytes) + 8 + len(new_bin)
    with open(out_path, 'wb') as f:
        f.write(struct.pack('<III', GLB_MAGIC, 2, total))
        f.write(struct.pack('<II', len(jbytes), CHUNK_JSON))
        f.write(jbytes)
        f.write(struct.pack('<II', len(new_bin), CHUNK_BIN))
        f.write(bytes(new_bin))
    print('wrote %s (%d bytes)' % (out_path, total))


if __name__ == '__main__':
    main()
