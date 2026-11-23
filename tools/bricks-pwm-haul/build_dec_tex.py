#!/usr/bin/env python3
"""Build *_dec_tex.glb: transplant the verified texture mapping from a
*_tex.glb onto its *_dec.glb sibling.

No invented data: every image byte, material, texture and sampler is copied
verbatim from the *_tex.glb built by the earlier texture lane; only the
geometry (decimated) comes from the *_dec.glb. Primitive material indices
are re-pointed using the tex GLB's own mesh->primitive->material map.
"""
import json, struct, sys, os, copy

GLB = '/home/hatch/workspace/bannon-weapons-glb/glb'

def read_glb(path):
    d = open(path, 'rb').read()
    assert d[:4] == b'glTF', path
    ln = struct.unpack('<I', d[12:16])[0]
    js = json.loads(d[20:20+ln])
    off = 20 + ln
    assert d[off+4:off+8] == b'BIN\x00', path
    bln = struct.unpack('<I', d[off:off+4])[0]
    return js, d[off+8:off+8+bln]

def write_glb(path, js, binbytes):
    jb = json.dumps(js, separators=(',', ':')).encode()
    jb += b' ' * (-len(jb) % 4)
    bb = binbytes + b'\x00' * (-len(binbytes) % 4)
    total = 12 + 8 + len(jb) + 8 + len(bb)
    out = b'glTF' + struct.pack('<II', 2, total)
    out += struct.pack('<I', len(jb)) + b'JSON' + jb
    out += struct.pack('<I', len(bb)) + b'BIN\x00' + bb
    open(path, 'wb').write(out)
    return len(out)

def tris_of(js, binbytes):
    total = 0
    for mesh in js.get('meshes', []):
        for prim in mesh['primitives']:
            acc = js['accessors'][prim['indices']]
            total += acc['count'] // 3
    return total

def build(base):
    dec_js, dec_bin = read_glb(f'{GLB}/{base}_dec.glb')
    tex_js, tex_bin = read_glb(f'{GLB}/{base}_tex.glb')
    assert not dec_js.get('images'), 'dec already textured?'
    new_js = copy.deepcopy(dec_js)
    new_bin = bytearray(dec_bin)
    # 1. samplers verbatim
    new_js['samplers'] = copy.deepcopy(tex_js.get('samplers', []))
    # 2. images: copy bytes + bufferViews, keep order so texture indices hold
    img_map = []
    for im in tex_js.get('images', []):
        bv = tex_js['bufferViews'][im['bufferView']]
        data = tex_bin[bv.get('byteOffset', 0): bv.get('byteOffset', 0) + bv['byteLength']]
        nbv = {'buffer': 0, 'byteOffset': len(new_bin), 'byteLength': len(data)}
        new_bin += data
        img_map.append(len(new_js.setdefault('bufferViews', [])))
        new_js['bufferViews'].append(nbv)
        new_js.setdefault('images', []).append(
            {'name': im.get('name'), 'mimeType': im.get('mimeType'),
             'bufferView': len(new_js['bufferViews']) - 1})
    # 3. textures verbatim (source indices refer to images in same order)
    new_js['textures'] = copy.deepcopy(tex_js.get('textures', []))
    # 4. materials: keep dec's [0]=2k26_default; append tex materials [1:]
    mat_map = {0: 0}
    for i, m in enumerate(tex_js.get('materials', [])):
        if i == 0:
            continue
        mat_map[i] = len(new_js.setdefault('materials', []))
        new_js['materials'].append(copy.deepcopy(m))
    # 5. re-point primitives using the tex GLB's own mesh/prim/material map
    tex_prim_mat = {}
    for mesh in tex_js.get('meshes', []):
        for pi, prim in enumerate(mesh['primitives']):
            tex_prim_mat[(mesh['name'], pi)] = prim.get('material', 0)
    for mesh in new_js.get('meshes', []):
        for pi, prim in enumerate(mesh['primitives']):
            old = tex_prim_mat[(mesh['name'], pi)]
            prim['material'] = mat_map[old]
    out = f'{GLB}/{base}_dec_tex.glb'
    size = write_glb(out, new_js, bytes(new_bin))
    # verify round-trip
    v_js, v_bin = read_glb(out)
    assert len(v_js.get('images', [])) == len(tex_js.get('images', [])), 'image count'
    for a, b in zip(v_js['images'], tex_js['images']):
        assert a['name'] == b['name'] and a['mimeType'] == b['mimeType']
        av = v_js['bufferViews'][a['bufferView']]
        bv = tex_js['bufferViews'][b['bufferView']]
        assert v_bin[av.get('byteOffset',0):av.get('byteOffset',0)+av['byteLength']] == \
               tex_bin[bv.get('byteOffset',0):bv.get('byteOffset',0)+bv['byteLength']], 'image bytes differ'
    assert tris_of(v_js, v_bin) == tris_of(dec_js, dec_bin), 'tris changed'
    print(f'{base}_dec_tex.glb  bytes={size}  tris={tris_of(v_js, v_bin)}  '
          f'images={len(v_js["images"])}  materials={[m.get("name") for m in v_js["materials"]]}')
    return out

if __name__ == '__main__':
    for base in ['0046_safety_cone', '4412_large_door']:
        build(base)
