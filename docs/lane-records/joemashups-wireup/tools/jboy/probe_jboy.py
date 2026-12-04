#!/usr/bin/env python3
"""JBOY (2K19/2K20 Yuke's 3D Object) structure probe for Gangrel's ch70602.pac payload.

Parses the header, mesh-name table, bone table, texture table, and the
26 material records (184 bytes each) — and maps every data offset so the
vertex/index/skin streams can be identified.
"""
import struct, sys

PATH = '/home/hatch/workspace/joemashups-wireup/extracted/Gangrel/gangrel_payload.bin'
d = open(PATH, 'rb').read()
N = len(d)

def u32(o): return struct.unpack('>I', d[o:o+4])[0]
def f32(o): return struct.unpack('>f', d[o:o+4])[0]
def cstr(o, n): return d[o:o+n].split(b'\x00')[0].decode('ascii', 'replace')

print(f'file size: {N} (0x{N:x})')
print(f'magic: {d[:4]}')
print(f'end/pof0 offset field: {u32(4)} (0x{u32(4):x}); POF0 found at {d.find(b"POF0")}')
print(f'field+0x08: {u32(8)}')
print(f'field+0x10: {u32(0x10)}')
print(f'field+0x14: {u32(0x14)}')
mesh_count = u32(0x18)
mesh_hdr_ofs = u32(0x1c)
bone_count = u32(0x20)
tex_count = u32(0x24)
bone_ofs = u32(0x28)
tex_ofs = u32(0x2c)
meshname_ofs = u32(0x30)
field_34 = u32(0x34)
print(f'mesh_count={mesh_count} mesh_hdr_ofs={mesh_hdr_ofs} (0x{mesh_hdr_ofs:x})')
print(f'bone_count={bone_count} tex_count={tex_count}')
print(f'bone_ofs={bone_ofs} (0x{bone_ofs:x}) tex_ofs={tex_ofs} (0x{tex_ofs:x}) meshname_ofs={meshname_ofs} (0x{meshname_ofs:x}) field_34={field_34}')
print(f'field+0x48: {u32(0x48)}  field+0x4c: {u32(0x4c)} (0x{u32(0x4c):x})')
print(f'bone table end check: {bone_ofs} + {bone_count}*80 = {bone_ofs + bone_count*80} vs tex_ofs {tex_ofs}')
print(f'tex table end check: {tex_ofs}+8 + {tex_count}*16 = {tex_ofs+8+tex_count*16} vs meshname_ofs {meshname_ofs}')
print(f'meshname table end: {meshname_ofs} + {mesh_count}*32 = {meshname_ofs + mesh_count*32} vs field_34-area {u32(0x4c)}')

print('\n=== mesh names ===')
meshes = []
for i in range(mesh_count):
    off = meshname_ofs + i*32
    name = cstr(off+8, 16)
    v0, v1 = u32(off+24), u32(off+28)
    meshes.append(name)
    print(f'  {i:2d}: {name:20s} v0={v0} v1={v1}')

print('\n=== bones (first 20 + last 5) ===')
for i in list(range(20)) + list(range(bone_count-5, bone_count)):
    off = bone_ofs + i*80
    name = cstr(off+8, 16)
    parent = struct.unpack('>i', d[off+48:off+52])[0]
    print(f'  bone {i:3d}: {name:20s} parent={parent}')

print('\n=== textures (all) ===')
texnames = []
for i in range(tex_count):
    off = tex_ofs + 8 + i*16
    name = cstr(off, 16)
    texnames.append(name)
    print(f'  tex {i:2d}: {name!r}')

print('\n=== 0x50 block ===')
for o in range(0x50, 0xb4, 4):
    print(f'  0x{o:04x}: {u32(o)} (0x{u32(o):08x})')

print('\n=== material records (184B each from 0xB4) ===')
recs = []
o = 0xb4
for r in range(26):
    base = o + r*184
    f0 = u32(base+0x00)
    f1 = u32(base+0x04)
    f2 = u32(base+0x08)
    f3 = u32(base+0x0c)
    o1 = u32(base+0x10); o2 = u32(base+0x14); o3 = u32(base+0x18)
    midx = u32(base+0x1c)
    shader = cstr(base+0x20, 8)
    f28 = u32(base+0x28); f2c = u32(base+0x2c)
    f30 = u32(base+0x30); f34 = u32(base+0x34); f38 = u32(base+0x38)
    o4 = u32(base+0x3c); o5 = u32(base+0x40)
    nv = u32(base+0x44); stride = u32(base+0x48)
    bs = [f32(base+0x4c+j*4) for j in range(4)]
    f5c = u32(base+0x5c); f60 = u32(base+0x60); f64 = u32(base+0x64)
    nff = sum(1 for j in range(0x68, 0xb8, 4) if u32(base+j) == 0xffffffff)
    recs.append(dict(base=base, f0=f0, midx=midx, shader=shader, nv=nv, stride=stride,
                     offs=[o1, o2, o3, o4, o5], f2=f2, f3=f3, f34=f34, f38=f38, bs=bs, f5c=f5c))
    mname = meshes[midx] if midx < len(meshes) else f'??{midx}'
    print(f'  rec {r:2d} @0x{base:05x}: f0={f0} f1={f1} f2={f2} f3={f3} mesh={midx}({mname}) shader={shader} '
          f'f30={f30} f34={f34} f38={f38} nv={nv} stride={stride} f5c={f5c} f60={f60} f64={f64} ff={nff}')
    print(f'      offs: {[hex(x) for x in (o1,o2,o3,o4,o5)]} bsphere={[round(x,2) for x in bs]}')

print('\n=== offset map (sorted data offsets across all records) ===')
alloffs = sorted({x for r in recs for x in r['offs'] if x})
for x in alloffs:
    print(f'  0x{x:08x} ({x})')
print(f'\nrecord table ends at 0x{o + 26*184:05x}; first data offset 0x{alloffs[0]:08x}; gap = {alloffs[0] - (o+26*184)} bytes')
print(f'last data offset 0x{alloffs[-1]:08x}; bone table at 0x{bone_ofs:08x}; gap = {bone_ofs - alloffs[-1]} bytes')
