#!/usr/bin/env python3
"""KoC2 MVS LZSS decompressor — reverse-engineered from SLPM_656.02 0x28A338.

Format (verified against the ELF disassembly):
  * Stream of flag bytes; each flag byte governs 8 tokens, LSB-first.
  * Bit = 1 -> literal byte (1 byte from src).
  * Bit = 0 -> match: 2-byte LE code; offset = code & 0xFFF,
    length = (code >> 12) + 2. Offset 0 = end of stream.
  * 4 KB sliding window; offsets are 1-based positions within the
    current 4 KB window (offset o -> dst[window*0x1000 + o - 1]);
    offsets >= current write position refer to the previous window.
  * Copy is byte-by-byte forward (overlapping matches work).
"""
import sys


def decompress(src: bytes, limit: int = 0x10000) -> bytes:
    dst = bytearray()
    a3 = 0  # src index
    t5 = src[0]
    a3 = 1
    t4 = 1  # flag bit mask
    t0 = 1  # 1-based write position within window
    t1 = -1  # window base - 1 (relative to dst start)
    # stack[0] is always 0 at match time (see analysis); code = u16 LE.
    while True:
        bit = t5 & t4
        if bit:
            # literal
            dst.append(src[a3])
            a3 += 1
            t0 += 1
        else:
            # match
            a1 = src[a3]
            a3 += 1
            a0 = src[a3]
            a3 += 1
            code = a1 | (a0 << 8)
            off = code & 0xFFF
            length = (code >> 12) + 2
            if off == 0:
                break
            # source position: window base + off - 1, previous window if
            # off >= current position
            if t0 < off:
                src_pos = t1 + off - 0x1000
            else:
                src_pos = t1 + off
            for _ in range(length):
                dst.append(dst[src_pos])
                src_pos += 1
                t0 += 1
        # advance flag bit
        t4 = (t4 << 1) & 0xFF
        if t4 == 0:
            t5 = src[a3]
            a3 += 1
            t4 = 1
        # window wrap
        if t0 >= 0x1001:
            t0 -= 0x1000
            t1 += 0x1000
        if len(dst) > limit:
            raise ValueError("decompressed size exceeds limit")
    return bytes(dst)


if __name__ == "__main__":
    import os

    mvs_dir = "/home/hatch/workspace/grok-declined-items/lane-koc2/extract/kc2firemvs"
    for name in sys.argv[1:]:
        path = os.path.join(mvs_dir, name)
        src = open(path, "rb").read()
        out = decompress(src)
        print(f"{name}: compressed {len(src)} -> decompressed {len(out)}")
        print(f"  head: {out[:64].hex(' ')}")
