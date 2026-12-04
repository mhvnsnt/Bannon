#!/usr/bin/env python3
"""dds_wrap.py — put a DDS header on a headerless raw BC file from a 2K26 CAK.

The CAK extraction writes headerless raw BC blocks (mip 0 first, full mip
chain). Microsoft's texconv (DirectXTex, ships in AudienceLab_1.1.0.zip)
needs a real .dds with a DX10 header to decode them. This writes a header
declaring ONE mip level (mip 0 only) + the mip-0 bytes — enough for texconv
to decode to PNG.

Crowd head normals are BC7 (proven 2026-11-21: BC1/BC3/BC5 all noise,
texconv BC7 coherent on all 32 files). Ring normals are BC5. Crowd/bodies
color maps are BC1. Pick the format for the file in hand.

Usage:
  dds_wrap.py <in.raw.dds> <out.dds> --format bc1|bc3|bc5|bc7 --w 512 --h 512
  texconv -f R8G8B8A8_UNORM -ft png <out.dds>   (run under Wine if needed)
"""
import argparse
import struct

FORMATS = {'bc1': 71, 'bc3': 77, 'bc5': 83, 'bc7': 98}
BPP = {'bc1': 8, 'bc3': 16, 'bc5': 16, 'bc7': 16}


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('src')
    ap.add_argument('dst')
    ap.add_argument('--format', choices=FORMATS, required=True)
    ap.add_argument('--w', type=int, required=True)
    ap.add_argument('--h', type=int, required=True)
    a = ap.parse_args()

    raw = open(a.src, 'rb').read()
    mip0_len = (a.w // 4) * (a.h // 4) * BPP[a.format]
    assert len(raw) >= mip0_len, f'{a.src} too small ({len(raw)} < {mip0_len})'
    mip0 = raw[:mip0_len]

    hdr = bytearray()
    hdr += b'DDS '
    hdr += struct.pack('<I', 124)       # dwSize
    hdr += struct.pack('<I', 0xA1007)   # flags: CAPS|HEIGHT|WIDTH|PF|MIPS|LINEARSIZE
    hdr += struct.pack('<I', a.h)
    hdr += struct.pack('<I', a.w)
    hdr += struct.pack('<I', len(mip0))
    hdr += struct.pack('<I', 0)         # depth
    hdr += struct.pack('<I', 1)         # mip count
    hdr += b'\x00' * 44                 # reserved1
    hdr += struct.pack('<I', 32)        # pixelformat size
    hdr += struct.pack('<I', 0x4)       # DDPF_FOURCC
    hdr += b'DX10'
    hdr += struct.pack('<5I', 0, 0, 0, 0, 0)
    hdr += struct.pack('<I', 0x1000)    # caps: TEXTURE
    hdr += struct.pack('<4I', 0, 0, 0, 0)
    assert len(hdr) == 128
    hdr += struct.pack('<5I', FORMATS[a.format], 3, 0, 1, 0)  # DX10 header
    open(a.dst, 'wb').write(bytes(hdr) + mip0)
    print(f'wrote {a.dst} ({len(hdr) + len(mip0)} B, {a.format} {a.w}x{a.h})')


if __name__ == '__main__':
    main()
