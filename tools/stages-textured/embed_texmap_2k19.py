#!/usr/bin/env python3
"""Embed the 2K19 texmap PNGs into the 7 grey 2K19 arena GLBs (+ arledapron05).

Join: texmap-full.json (local copy of repo assets/reference/wwe2k19/textures/
texmap.json) is keyed [glb-stem][mesh-name] -> {map, normalMap, emissiveMap}
or {procedural: screen}. GLB mesh names match texmap keys exactly; every mesh
has its own material (verified: 0 shared-material uses, 0 multi-primitive
meshes across all 8 files), so materials are edited in place, no cloning.

Rules:
- map -> pbrMetallicRoughness.baseColorTexture
- normalMap -> normalTexture
- emissiveMap -> emissiveTexture + emissiveFactor [1,1,1]
- {procedural: screen} entries (yModelMovie video screens) are left alone:
  the Bannon loader consumes a procedural screen for these; no static PNG.
- Meshes with no texmap entry keep their PBR fallback (recorded, not greyed
  further); UVs are untouched (NaN/extreme-UV meshes keep the documented
  fallback behaviour -- repair is a separate step).
- One shared sampler: LINEAR/LINEAR, wrapS/wrapT REPEAT (UVs tile hugely).
- Images deduped by PNG filename; original BIN bytes preserved verbatim
  (new image bytes appended, 4-byte aligned).

Inputs (read-only): ~/workspace/bannon-actual-arenas/glb/*.glb,
  ~/workspace/bannon-actual-arenas/arledapron05.glb,
  ~/workspace/bannon-stages-textured/texmap-full.json,
  ~/workspace/bannon-stages-textured/textures-2k19/*.png
Outputs: ~/workspace/bannon-stages-textured/glb-arena-textured/<stem>.glb
  + embed-report.json
"""
import json, os, struct, sys

BASE = os.path.expanduser('~/workspace')
TEXDIR = os.path.join(BASE, 'bannon-stages-textured/textures-2k19')
OUTDIR = os.path.join(BASE, 'bannon-stages-textured/glb-arena-textured')
TM = json.load(open(os.path.join(BASE, 'bannon-stages-textured/texmap-full.json')))['map']

FILES = [
    (os.path.join(BASE, 'bannon-actual-arenas/glb/arstadium00029.glb'), 'arstadium00029'),
    (os.path.join(BASE, 'bannon-actual-arenas/glb/arstadium00022.glb'), 'arstadium00022'),
    (os.path.join(BASE, 'bannon-actual-arenas/glb/arstadium00011.glb'), 'arstadium00011'),
    (os.path.join(BASE, 'bannon-actual-arenas/glb/arentrance00105.glb'), 'arentrance00105'),
    (os.path.join(BASE, 'bannon-actual-arenas/glb/arentrance00018.glb'), 'arentrance00018'),
    (os.path.join(BASE, 'bannon-actual-arenas/glb/arfloor00062.glb'), 'arfloor00062'),
    (os.path.join(BASE, 'bannon-actual-arenas/glb/arceilinglight00007.glb'), 'arceilinglight00007'),
    (os.path.join(BASE, 'bannon-actual-arenas/arledapron05.glb'), 'arledapron05'),
]

def read_glb(path):
    d = open(path, 'rb').read()
    assert d[:4] == b'glTF', path
    ver, total = struct.unpack('<II', d[4:12])
    assert ver == 2, path
    off = 12
    j = b = None
    while off < len(d):
        clen, ctype = struct.unpack('<II', d[off:off + 8])
        chunk = d[off + 8:off + 8 + clen]
        if ctype == 0x4E4F534A:
            j = json.loads(chunk)
        elif ctype == 0x004E4942:
            b = chunk
        off += 8 + clen
    return j, (b or b'')

def write_glb(path, j, b):
    jb = json.dumps(j, separators=(',', ':')).encode()
    jb += b' ' * (-len(jb) % 4)
    b = b + b'\x00' * (-len(b) % 4)
    total = 12 + 8 + len(jb) + 8 + len(b)
    out = bytearray()
    out += b'glTF' + struct.pack('<II', 2, total)
    out += struct.pack('<II', len(jb), 0x4E4F534A) + jb
    out += struct.pack('<II', len(b), 0x004E4942) + b
    open(path, 'wb').write(bytes(out))

def main():
    os.makedirs(OUTDIR, exist_ok=True)
    report = {}
    for src, stem in FILES:
        g, bin_data = read_glb(src)
        entries = TM[stem]
        bin_new = bytearray(bin_data)
        g.setdefault('bufferViews', [])
        g.setdefault('images', [])
        g.setdefault('textures', [])
        g.setdefault('samplers', [])
        # one shared REPEAT sampler
        g['samplers'].append({'magFilter': 9729, 'minFilter': 9729,
                              'wrapS': 10497, 'wrapT': 10497})
        sampler_idx = len(g['samplers']) - 1
        img_by_file, tex_by_file = {}, {}
        def texture_for(fname):
            if fname in tex_by_file:
                return tex_by_file[fname]
            png = open(os.path.join(TEXDIR, fname), 'rb').read()
            off = len(bin_new)
            pad = (-off) % 4
            bin_new.extend(b'\x00' * pad)
            off = len(bin_new)
            bin_new.extend(png)
            bv = {'buffer': 0, 'byteOffset': off, 'byteLength': len(png)}
            g['bufferViews'].append(bv)
            g['images'].append({'bufferView': len(g['bufferViews']) - 1,
                                'mimeType': 'image/png', 'name': fname})
            g['textures'].append({'sampler': sampler_idx,
                                  'source': len(g['images']) - 1})
            tex_by_file[fname] = len(g['textures']) - 1
            return tex_by_file[fname]
        stats = {'meshes': 0, 'textured': 0, 'procedural': 0,
                 'unmapped': 0, 'images_embedded': 0, 'unmapped_meshes': [],
                 'procedural_meshes': []}
        for mesh in g['meshes']:
            stats['meshes'] += 1
            name = mesh.get('name')
            entry = entries.get(name)
            if entry is None:
                stats['unmapped'] += 1
                stats['unmapped_meshes'].append(name)
                continue
            if isinstance(entry, dict) and 'procedural' in entry:
                stats['procedural'] += 1
                stats['procedural_meshes'].append(name)
                continue
            mat_idx = mesh['primitives'][0]['material']
            mat = g['materials'][mat_idx]
            pbr = mat.setdefault('pbrMetallicRoughness', {})
            if entry.get('map'):
                pbr['baseColorTexture'] = {'index': texture_for(entry['map'])}
            if entry.get('normalMap'):
                mat['normalTexture'] = {'index': texture_for(entry['normalMap'])}
            if entry.get('emissiveMap'):
                mat['emissiveTexture'] = {'index': texture_for(entry['emissiveMap'])}
                mat['emissiveFactor'] = [1.0, 1.0, 1.0]
            stats['textured'] += 1
        stats['images_embedded'] = len(g['images'])
        stats['textures'] = len(g['textures'])
        stats['in_bytes'] = os.path.getsize(src)
        out = os.path.join(OUTDIR, stem + '.glb')
        write_glb(out, g, bytes(bin_new))
        stats['out_bytes'] = os.path.getsize(out)
        stats['out'] = out
        report[stem] = stats
        print(f"{stem}: meshes={stats['meshes']} textured={stats['textured']} "
              f"procedural={stats['procedural']} unmapped={stats['unmapped']} "
              f"images={stats['images_embedded']} {stats['in_bytes']} -> {stats['out_bytes']} B")
    json.dump(report, open(os.path.join(OUTDIR, 'embed-report.json'), 'w'), indent=2)
    print('report:', os.path.join(OUTDIR, 'embed-report.json'))

if __name__ == '__main__':
    main()
