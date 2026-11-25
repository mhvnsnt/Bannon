#!/usr/bin/env python3
"""Structural survey of Def Jam FFNY (PS2) .orl files.

READ-ONLY. Tokenizes the byte stream after the EAGL header, counts opcode
patterns, and checks for the payload signatures the vyanhursky codec docs
describe (float32 descriptor triples, u16 time arrays). Goal: determine
whether a full animation conversion is possible from the .orl files alone,
or whether the payload lives in the (not-on-disk) .ord files.
"""
import struct, sys, collections, math

def analyze(path):
    d = open(path, 'rb').read()
    print(f"== {path} ({len(d)} bytes) ==")
    print("magic:", d[:2].hex(), "hdr u16s:", struct.unpack_from('<3H', d, 2))
    # header strings region: printable runs in first 0x70 bytes
    head = d[:0x70]
    print("header ascii:", ''.join(chr(b) if 32 <= b < 127 else '.' for b in head))
    body = d[0x60:]
    # opcode histogram: first byte of each 3-byte group is NOT assumed;
    # instead count all byte values and all 2-byte prefixes
    c1 = collections.Counter(body)
    print("top bytes:", [(f"{b:02x}", n) for b, n in c1.most_common(8)])
    c2 = collections.Counter(zip(body, body[1:]))
    print("top 2-byte prefixes:", [(f"{a:02x}{b:02x}", n) for (a, b), n in c2.most_common(8)])
    # count 11 07 triplets vs other bytes
    n1107 = sum(1 for i in range(len(body)-2) if body[i] == 0x11 and body[i+1] == 0x07)
    print(f"'11 07' occurrences: {n1107} ({100*n1107/max(1,len(body)):.1f}% of body bytes if triplets: {100*3*n1107/len(body):.1f}%)")
    # find runs of consecutive 11 07 VV triplets and the bytes that break them
    runs = []
    i = 0
    while i < len(body) - 2:
        if body[i] == 0x11 and body[i+1] == 0x07:
            j = i
            n = 0
            while j < len(body) - 2 and body[j] == 0x11 and body[j+1] == 0x07:
                j += 3; n += 1
            runs.append((i, n))
            i = j
        else:
            i += 1
    runs.sort(key=lambda r: -r[1])
    print(f"11 07 runs: {len(runs)}; longest: {runs[:5]}")
    # bytes between runs (structure markers)
    markers = collections.Counter()
    for k in range(len(runs)-1):
        pass
    # scan for float32 triples that look like type13 descriptors:
    # count 4-byte LE floats in plausible ranges (-10..10, nonzero) in body
    nfloat = 0
    for off in range(0, len(body)-4):
        v = struct.unpack_from('<f', body, off)[0]
        if v != 0.0 and math.isfinite(v) and abs(v) < 100.0:
            nfloat += 1
    print(f"plausible float32 values at any offset: {nfloat} (of {len(body)} offsets)")
    # check tail: last 64 bytes
    print("tail:", d[-32:].hex())
    print()

for p in sys.argv[1:]:
    analyze(p)
