#!/usr/bin/env python3
"""Check GLB internal consistency, meshopt-aware (v2).

v1 bug (2026-11-22): compared every bufferView against buffer 0 (the BIN
chunk). Meshopt-compressed GLBs carry a second, virtual buffer holding the
DECOMPRESSED layout, so their bufferViews legitimately extend past the BIN —
v1 falsely flagged 4 valid meshopt files as truncated.

v2 rules:
- Each bufferView is checked against ITS OWN buffer's declared byteLength.
- Buffer 0 (no URI) must match the BIN chunk length; a buffer with no URI and
  index > 0 is virtual (filled by a decoder) — its byteLength is taken as
  declared, and bufferViews against it are range-checked against it.
- A bufferView with EXT_meshopt_compression: its byteLength is the DECOMPRESSED
  size (checked against its own buffer); the extension's byteOffset+byteLength
  (the COMPRESSED bytes) are checked against the extension's buffer.
- Accessors are checked against their bufferView's (decompressed) byteLength.
- extensionsRequired entries must also appear in extensionsUsed (spec rule).
Usage: check_glb_valid.py <glb> [<glb> ...]
"""
import json, struct, sys, os

COMP_SIZE = {5120: 1, 5121: 1, 5122: 2, 5123: 2, 5125: 4, 5126: 4}
TYPE_COUNT = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT2': 4, 'MAT3': 9, 'MAT4': 16}

def check(path):
    with open(path, 'rb') as f:
        data = f.read()
    size = len(data)
    magic, version, length = struct.unpack('<III', data[:12])
    problems = []
    if magic != 0x46546C67:
        return path, ['bad magic']
    if length != size:
        problems.append(f'header length {length} != file size {size}')
    clen, ctype = struct.unpack('<II', data[12:20])
    g = json.loads(data[20:20+clen])
    # BIN chunk header sits right after JSON chunk (padded to 4)
    bin_off = 20 + clen
    bin_len = 0
    if bin_off + 8 <= size:
        blen, btype = struct.unpack('<II', data[bin_off:bin_off+8])
        if btype == 0x004E4942:
            bin_len = blen
    bufs = g.get('buffers', [])
    buf_lens = []
    for bi, b in enumerate(bufs):
        declared = b.get('byteLength', 0)
        if bi == 0 and 'uri' not in b and declared != bin_len:
            problems.append(f'buffer 0 byteLength {declared} != BIN chunk {bin_len}')
        buf_lens.append(declared)
    # extensionsRequired must be a subset of extensionsUsed (glTF spec)
    used = set(g.get('extensionsUsed') or [])
    for ext in (g.get('extensionsRequired') or []):
        if ext not in used:
            problems.append(f'extensionsRequired {ext} not in extensionsUsed')
    for i, bv in enumerate(g.get('bufferViews', [])):
        bi = bv.get('buffer', 0)
        if bi >= len(buf_lens):
            problems.append(f'bufferView {i} references missing buffer {bi}')
            continue
        end = bv.get('byteOffset', 0) + bv.get('byteLength', 0)
        if end > buf_lens[bi]:
            problems.append(f'bufferView {i} overruns buffer {bi} by {end - buf_lens[bi]}B '
                            f'(offset {bv.get("byteOffset", 0)} + len {bv.get("byteLength", 0)} > {buf_lens[bi]})')
        ext = (bv.get('extensions') or {}).get('EXT_meshopt_compression')
        if ext is not None:
            ebi = ext.get('buffer', 0)
            if ebi >= len(buf_lens):
                problems.append(f'bufferView {i} meshopt ext references missing buffer {ebi}')
            else:
                eend = ext.get('byteOffset', 0) + ext.get('byteLength', 0)
                if eend > buf_lens[ebi]:
                    problems.append(f'bufferView {i} meshopt bytes overrun buffer {ebi} by {eend - buf_lens[ebi]}B')
    # accessor -> bufferView checks (bufferView byteLength is the decompressed size)
    bvs = g.get('bufferViews', [])
    for i, acc in enumerate(g.get('accessors', [])):
        bvi = acc.get('bufferView')
        if bvi is None:
            continue
        if bvi >= len(bvs):
            problems.append(f'accessor {i} references missing bufferView {bvi}')
            continue
        bv = bvs[bvi]
        elem = COMP_SIZE.get(acc['componentType'], 4) * TYPE_COUNT.get(acc['type'], 1)
        need = acc.get('byteOffset', 0) + acc['count'] * elem
        if need > bv.get('byteLength', 0):
            problems.append(f'accessor {i} ({acc["type"]} x{acc["count"]}) overruns bufferView {bvi} '
                            f'by {need - bv.get("byteLength", 0)}B')
    return path, problems

if __name__ == '__main__':
    for path in sys.argv[1:]:
        try:
            p, problems = check(path)
            if problems:
                print(f'INVALID {os.path.basename(p)} ({os.path.getsize(p):,}B):')
                for pr in problems:
                    print(f'    {pr}')
            else:
                print(f'VALID   {os.path.basename(p)} ({os.path.getsize(p):,}B)')
        except Exception as e:
            print(f'{path}: ERROR {e}')
