#!/usr/bin/env python3
"""Normalize 2K22/2K23 .mdl BONE chunks into the .mcd layout the converter reads.

PROBLEM (found 2026-11-21, wave-3b): mcd.py's _parse_bones assumes the 2K26
.mcd BONE layout: bone count at b+16, 33-byte records starting at b+20.
Two older .mdl variants differ:
  * 2K22 (Road Warrior Animal): count at b+8, 28-byte records
    [u16 idx][u16 parent][6f] starting at b+12. The parser reads n from
    b+16 = the first record's pos[0] float bits (904,335,381) and loops
    appending bone dicts until MemoryError / OOM-kill.
  * 2K23 (Abyss): count at b+12, 32-byte records
    [u16 idx][u16 parent][6f][u32] starting at b+20. The parser reads n=0
    from b+16 and silently emits a STATIC (unrigged) GLB.
  * 2K24 (Khali) already uses the .mcd layout and converts fine.

This script rewrites ONLY the BONE chunk of a workdir COPY into the .mcd
layout (count at b+16, 33-byte records
[u32 flags][u16 idx][u16 parent][6f][u8]). The converter itself is NOT
modified. The patched .mdl is a workdir intermediate — it does NOT land
in the repo (only the GLB lands). The permanent fix (teaching mcd.py the
2K22/2K23 BONE variants) is a converter follow-up, flagged in the PR body.

UPDATE 2026-11-21 (wave-3b, PR #221): #221's converter handles the 2K23
layout natively (count at b+12, 32B records) but NOT 2K22 (it reads the
count from b+12 = 0xFFFF0000 and OOMs) and NOT 2K24 (it reads b+12 = 0 and
silently drops the skeleton — Khali must stay on the old converter). This
script gained a --target v23 mode: it rewrites a 2K22 BONE chunk into the
2K23 layout (count at b+12, 32B records [u16 idx][i16 parent][6f][u32
flags]) so #221's converter — including its 0xFFFF skin-palette fix —
reads it natively. The .mcd target is kept for the old converter.

Usage: python3 normalize_mdl_bones.py [--target mcd|v23] <in.mdl> <out.mdl>
"""
import struct
import sys

def u32(d, o):
    return struct.unpack_from('<I', d, o)[0]

def u16(d, o):
    return struct.unpack_from('<H', d, o)[0]

def f32s(d, o, n=6):
    return struct.unpack_from('<%df' % n, d, o)


def detect(d, b):
    """Return (variant, n, rec_size, rec_start) or raise."""
    size = u32(d, b + 4)
    # 2K22: count at +8, 28B records at +12
    n = u32(d, b + 8)
    if 0 < n < 1000 and size - 4 == n * 28:
        if u16(d, b + 12) == 0 and u16(d, b + 14) == 0xFFFF:
            return ('2k22', n, 28, b + 12)
    # 2K23: count at +12, 32B records at +20
    n = u32(d, b + 12)
    if 0 < n < 1000 and size - 12 == n * 32:
        if u16(d, b + 20) == 0 and u16(d, b + 22) == 0xFFFF:
            return ('2k23', n, 32, b + 20)
    # .mcd layout: count at +16, 33B records at +20
    n = u32(d, b + 16)
    if 0 < n < 1000 and size >= 12 + 33 * n:
        if u16(d, b + 24) == 0 and u16(d, b + 26) == 0xFFFF:
            return ('mcd', n, 33, b + 20)
    raise ValueError('unrecognized BONE layout: size=%d +8=%d +12=%d +16=%d'
                     % (size, u32(d, b + 8), u32(d, b + 12), u32(d, b + 16)))


def main():
    args = sys.argv[1:]
    target = 'mcd'
    if args and args[0] == '--target':
        target = args[1]
        args = args[2:]
    assert target in ('mcd', 'v23'), 'target must be mcd or v23'
    src, dst = args[0], args[1]
    d = open(src, 'rb').read()
    assert d[:4] == b'MDL!', '%s is not a .mdl file' % src
    b = d.find(b'BONE')
    assert b != -1, 'no BONE chunk in %s' % src
    size = u32(d, b + 4)
    variant, n, rec, start = detect(d, b)
    print(f'{src}: BONE variant {variant}, {n} bones, {rec}B records')
    if variant == 'mcd':
        open(dst, 'wb').write(d)
        print('  already .mcd layout — copied unchanged')
        return
    if variant == '2k23' and target == 'v23':
        open(dst, 'wb').write(d)
        print('  already 2K23 layout — copied unchanged')
        return
    # Parse native records
    records = []
    for i in range(n):
        p = start + i * rec
        idx = u16(d, p)
        par = u16(d, p + 2)
        floats = f32s(d, p + 4)
        flags = u32(d, p + 28) if rec == 32 else 0
        if idx != i:
            print(f'  WARNING: record {i} has idx {idx} (expected {i})')
        records.append((idx, par, floats, flags))
    if target == 'v23':
        # 2K23 layout: [BONE][size][0x40000000][count@b+12][0@b+16]
        # [records@b+20, 32B: u16 idx][i16 parent][6f][u32 flags]].
        # size = 12 + 32*n (proven on Abyss: 12 + 199*32 = 6380).
        new_size = 12 + 32 * n
        chunk = bytearray()
        chunk += b'BONE'
        chunk += struct.pack('<I', new_size)
        chunk += struct.pack('<I', 0x40000000)  # matches real 2K23 files
        chunk += struct.pack('<I', n)
        chunk += struct.pack('<I', 0)
        for idx, par, floats, flags in records:
            chunk += struct.pack('<H', idx)
            chunk += struct.pack('<h', par if par != 0xFFFF else -1)
            chunk += struct.pack('<6f', *floats)
            chunk += struct.pack('<I', flags)
        assert len(chunk) == 8 + new_size
        out = d[:b] + bytes(chunk) + d[b + 8 + size:]
        open(dst, 'wb').write(out)
        print(f'  rewrote BONE chunk to 2K23 layout: {size} -> {new_size} B; '
              f'file {len(d)} -> {len(out)} B -> {dst}')
        return
    # Build the .mcd-layout chunk
    new_size = 12 + 33 * n
    chunk = bytearray()
    chunk += b'BONE'
    chunk += struct.pack('<I', new_size)
    chunk += struct.pack('<I', 0x40000000)  # matches .mcd convention
    chunk += struct.pack('<I', 0)
    chunk += struct.pack('<I', n)
    for idx, par, floats, flags in records:
        chunk += struct.pack('<I', flags)
        chunk += struct.pack('<H', idx)
        chunk += struct.pack('<H', par)
        chunk += struct.pack('<6f', *floats)
        chunk += b'\x00'
    assert len(chunk) == 8 + new_size
    out = d[:b] + bytes(chunk) + d[b + 8 + size:]
    open(dst, 'wb').write(out)
    print(f'  rewrote BONE chunk: {size} -> {new_size} B; '
          f'file {len(d)} -> {len(out)} B -> {dst}')


if __name__ == '__main__':
    main()
