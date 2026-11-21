#!/usr/bin/env python3
"""Test candidate PS2 GS PSMT8 unswizzles on KoC2 file 15974 (128x128, 8-bit indexed).

Candidates:
 0 identity (linear)
 1 lane's 4-way deinterleave into quadrants
 2 full GS swizzle, column-major columns (byte = (x%16)*4 + (y%4))
 3 full GS swizzle, row-major columns (byte = (y%4)*16 + (x%16))
 4 block-only swizzle (32x16 blocks, linear inside)
 5 full GS swizzle with the 4x4 sub-block twist (PCSX2-style column order)

Metric: mean abs diff between horizontally+vertically adjacent index values.
Lower = smoother = more likely correct.
"""
import struct, statistics

def smooth(idx, w, h):
    d = []
    for y in range(h):
        row = y * w
        for x in range(w - 1):
            d.append(abs(idx[row + x] - idx[row + x + 1]))
    for y in range(h - 1):
        for x in range(w):
            d.append(abs(idx[y * w + x] - idx[(y + 1) * w + x]))
    return statistics.mean(d)

def unswizzle(data, w, h, variant):
    out = bytearray(w * h)
    if variant == 0:
        return bytes(data[:w * h])
    if variant == 1:
        # lane's version: stream k = bytes k mod 4 -> quadrant k
        # (quadrant order: 0=TL,1=TR,2=BL,3=BR, each 64x64)
        streams = [data[k::4] for k in range(4)]
        for q in range(4):
            ox = (q % 2) * 64
            oy = (q // 2) * 64
            s = streams[q]
            for y in range(64):
                for x in range(64):
                    out[(oy + y) * w + ox + x] = s[y * 64 + x]
        return bytes(out)
    # GS layout for PSMT8: page 128x64, block 32x16, column 16x4
    PW, PH, BW, BH, CW, CH = 128, 64, 32, 16, 16, 4
    for y in range(h):
        for x in range(w):
            page = (y // PH) * (w // PW) + (x // PW)
            by, bx = y % PH, x % PW
            block = (by // BH) * (PW // BW) + (bx // BW)
            cy, cx = by % BH, bx % BW
            col = (cy // CH) * (BW // CW) + (cx // CW)
            py, px = cy % CH, cx % CW
            if variant == 2:
                within = px * CH + py
            elif variant == 3:
                within = py * CW + px
            elif variant == 4:
                within = py * BW + px  # linear inside block (ignore columns)
                col = 0
            elif variant == 5:
                # PCSX2-style: within a column, pixels are ordered in 4x4
                # sub-blocks: (px//4, py) pairs... try (py*4 + px//4)*4 + px%4
                within = (py * 4 + px // 4) * 4 + (px % 4)
            else:
                raise ValueError(variant)
            off = (page * PW * PH + block * BW * BH + col * CW * CH + within)
            out[y * w + x] = data[off]
    return bytes(out)

def main():
    d = open('/home/hatch/workspace/grok-declined-items/lane-koc2/extract/kc2fire001/file15974.bin', 'rb').read()
    (total, clut_sz, img_sz, hdr_sz, nclut, pf, mm, ct, it, w, h) = struct.unpack_from('<IIIHHBBBBHH', d, 0x80)
    body = 0x80 + hdr_sz
    img = d[body + clut_sz: body + clut_sz + img_sz]
    print(f"image {w}x{h} {img_sz} bytes, unique indices: {len(set(img))}")
    for v in range(6):
        u = unswizzle(img, w, h, v)
        print(f"variant {v}: smoothness={smooth(u, w, h):.2f}")

if __name__ == '__main__':
    main()
