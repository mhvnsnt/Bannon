#!/usr/bin/env python3
"""Patch a GLB's JSON chunk (e.g. drop a stale extensionsRequired entry) and
rebuild the file with correct lengths. BIN chunk copied verbatim.
Usage: patch_glb_header.py <in.glb> <out.glb> <json-path-to-remove>
Example: patch_glb_header.py a.glb b.glb extensionsRequired:EXT_meshopt_compression
"""
import json, struct, sys

def main():
    src, dst, patch = sys.argv[1], sys.argv[2], sys.argv[3]
    key, _, value = patch.partition(':')
    data = open(src, 'rb').read()
    magic, version, _length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, 'bad magic'
    clen, ctype = struct.unpack('<II', data[12:20])
    assert ctype == 0x4E4F534A, 'bad JSON chunk type'
    g = json.loads(data[20:20 + clen])
    bin_off = 20 + clen
    bin_chunk = data[bin_off:]  # BIN chunk header + data, verbatim
    if key in g and isinstance(g[key], list) and value in g[key]:
        g[key] = [v for v in g[key] if v != value]
        print(f'removed {value!r} from {key}; now {g[key]}')
    else:
        print(f'no change: {key}={g.get(key)}')
        return
    new_json = json.dumps(g, separators=(',', ':')).encode('utf-8')
    # pad JSON with spaces to 4-byte alignment
    pad = (-len(new_json)) % 4
    new_json += b' ' * pad
    total = 12 + 8 + len(new_json) + len(bin_chunk)
    out = struct.pack('<III', magic, version, total)
    out += struct.pack('<II', len(new_json), 0x4E4F534A)
    out += new_json
    out += bin_chunk
    open(dst, 'wb').write(out)
    print(f'wrote {dst} ({len(out):,}B, was {len(data):,}B)')

if __name__ == '__main__':
    main()
