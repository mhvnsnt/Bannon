#!/usr/bin/env python3
"""True bind-pose mesh extents of a GLB (no engine, no sculpt, no bone scale).
Reads every POSITION accessor's min/max from the GLB JSON chunk and unions them.
Usage: python3 glb_bbox.py <file.glb> [containerScale]
"""
import json, struct, sys

path = sys.argv[1]
cs = float(sys.argv[2]) if len(sys.argv) > 2 else 1.0
with open(path, 'rb') as fh:
    data = fh.read()
magic, version, length = struct.unpack('<III', data[:12])
assert magic == 0x46546C67, 'not a GLB'
clen, ctype = struct.unpack('<II', data[12:20])
assert ctype == 0x4E4F534A, 'no JSON chunk'
gltf = json.loads(data[20:20 + clen])
mn = [float('inf')] * 3
mx = [float('-inf')] * 3
n = 0
for mesh in gltf.get('meshes', []):
    for prim in mesh.get('primitives', []):
        ai = prim['attributes']['POSITION']
        acc = gltf['accessors'][ai]
        lo, hi = acc['min'], acc['max']
        for i in range(3):
            mn[i] = min(mn[i], lo[i])
            mx[i] = max(mx[i], hi[i])
        n += 1
print('%s: %d POSITION accessors' % (path.split('/')[-1], n))
print('model units: min=%s max=%s' % (['%.4f' % v for v in mn], ['%.4f' % v for v in mx]))
ext = [mx[i] - mn[i] for i in range(3)]
print('model extents: X(width)=%.4f Y(height)=%.4f Z(depth)=%.4f' % tuple(ext))
print('at containerScale %.4f: width=%.4f height=%.4f depth=%.4f' % (cs, ext[0]*cs, ext[1]*cs, ext[2]*cs))
print('width/height ratio: %.3f' % (ext[0]/ext[1]))
