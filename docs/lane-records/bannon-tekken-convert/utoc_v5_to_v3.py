#!/usr/bin/env python3
"""Rewrite a UE5.2 (TOC v5, PerfectHashWithOverflow) .utoc as TOC v3.

Why: umodel's IoStore reader (stock master AND spiritovod's T8 build) only
understands the UE4.27-era TOC layout (v<=3). The ONLY v5 difference that
matters to the reader is the perfect-hash map section (seeds + overflow
indices, i32 each) inserted between the chunk offsets and the compression
blocks. The hash map is purely a lookup accelerator: the chunk IDs, offsets,
compression blocks, methods, directory index and chunk data are IDENTICAL
between v3 and v5. Stripping the hash map bytes and setting the version byte
to 3 makes the container readable by the old parser without touching any
chunk data (the .ucas is untouched).

Layout (verified empirically from our .utoc, 57363 bytes):
  header 144 | chunk IDs 39x12=468 | offsets 39x10=390 | hash map 20x4=80 |
  compression blocks 4436x12=53232 | methods 1x32 | directory index 1730 |
  meta 39x33=1287. Total = 57363. (umodel never reads the meta section.)

Usage: python3 utoc_v5_to_v3.py <in.utoc> <out.utoc>
"""
import struct
import sys

src, dst = sys.argv[1], sys.argv[2]
d = bytearray(open(src, 'rb').read())

assert d[0:16] == b'-==--==--==--==-', 'bad TOC magic'
version = d[16]
assert version >= 4, f'not a v4+ container (version={version})'
header_size, entry_count, block_count, block_size = struct.unpack('<IIII', d[20:36])
name_count, name_len, comp_block_size, dir_index_size, part_count = struct.unpack('<IIIII', d[36:56])
seeds = struct.unpack('<I', d[84:88])[0]
overflow = struct.unpack('<I', d[96:100])[0] if version >= 5 else 0
print(f'version={version} entries={entry_count} blocks={block_count} '
      f'dir_index={dir_index_size} seeds={seeds} overflow={overflow}')

# Offsets of each section (v4+ layout).
ids_off = header_size
offs_off = ids_off + entry_count * 12          # FIoChunkId = 12 bytes
hash_off = offs_off + entry_count * 10         # FIoOffsetAndLength = 10 bytes
hash_len = (seeds + overflow) * 4
blocks_off = hash_off + hash_len

# Sanity: the compression method name right after the blocks must be readable.
methods_off = blocks_off + block_count * block_size
methods = bytes(d[methods_off:methods_off + name_len]).rstrip(b'\x00')
print(f'hash map at {hash_off} ({hash_len} bytes); methods at {methods_off}: {methods}')
assert methods in (b'Oodle', b'Zlib', b'Gzip', b'LZ4', b'Zstd'), f'unexpected method {methods}'

# Build the v3 file: everything except the hash map; version byte -> 3.
out = bytearray(d[:hash_off] + d[blocks_off:])
out[16] = 3
# Zero the v4+ hash-count fields (reserved/pad in v3).
out[84:88] = b'\x00\x00\x00\x00'
out[96:100] = b'\x00\x00\x00\x00'
open(dst, 'wb').write(out)
print(f'wrote {dst}: {len(d)} -> {len(out)} bytes (stripped {hash_len} hash-map bytes)')
