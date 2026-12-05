#!/usr/bin/env python3
"""PS-1: identify the CAK catalog hash function from (name, hash) pairs.

Key evidence: Chest_00000.jsfb and Chest_10000.jsfb are byte-identical but
have DIFFERENT catalog hashes -> the hash is a function of the NAME/path
(or a random per-entry id), NOT of content.
"""
import gzip, json, hashlib, struct, zlib

d = json.load(gzip.open('/home/hatch/workspace/bannon-fitgirl-unpack/catalogs/bakedfile01-catalog.json.gz', 'rt'))
pairs = [(e['name'], e['hash']) for e in d if e.get('name') and e.get('hash')][:2000]
print(f"testing on {len(pairs)} (name, hash) pairs")

MASK = (1 << 64) - 1
FNV_OFFSET = 0xcbf29ce484222325
FNV_PRIME = 0x100000001b3

def fnv1a(data: bytes) -> int:
    h = FNV_OFFSET
    for b in data:
        h ^= b
        h = (h * FNV_PRIME) & MASK
    return h

def fnv1(data: bytes) -> int:
    h = FNV_OFFSET
    for b in data:
        h = (h * FNV_PRIME) & MASK
        h ^= b
    return h

def djb2(data: bytes) -> int:
    h = 5381
    for b in data:
        h = ((h * 33) + b) & MASK
    return h

def djb2_xor(data: bytes) -> int:
    h = 5381
    for b in data:
        h = ((h * 33) ^ b) & MASK
    return h

# CRC64 ECMA-182 (poly 0xC96C5795D7870F42 reflected 0x42F0E1EBA9EA3693) + XZ variant
def _make_crc64(poly_reflected):
    table = []
    for i in range(256):
        crc = i
        for _ in range(8):
            crc = (crc >> 1) ^ (poly_reflected if crc & 1 else 0)
        table.append(crc)
    return table
CRC64_ECMA_T = _make_crc64(0xC96C5795D7870F42)
CRC64_XZ_T = _make_crc64(0x42F0E1EBA9EA3693)
def crc64_ecma(data):
    crc = MASK
    for b in data:
        crc = CRC64_ECMA_T[(crc ^ b) & 0xFF] ^ (crc >> 8)
    return crc ^ MASK
def crc64_xz(data):
    crc = MASK
    for b in data:
        crc = CRC64_XZ_T[(crc ^ b) & 0xFF] ^ (crc >> 8)
    return crc ^ MASK

def md5_le8(data): return struct.unpack('<Q', hashlib.md5(data).digest()[:8])[0]
def md5_be8(data): return struct.unpack('>Q', hashlib.md5(data).digest()[:8])[0]
def md5_last_le8(data): return struct.unpack('<Q', hashlib.md5(data).digest()[8:])[0]
def sha1_le8(data): return struct.unpack('<Q', hashlib.sha1(data).digest()[:8])[0]
def sha1_be8(data): return struct.unpack('>Q', hashlib.sha1(data).digest()[:8])[0]
def sha256_le8(data): return struct.unpack('<Q', hashlib.sha256(data).digest()[:8])[0]

FUNCS = {'fnv1a': fnv1a, 'fnv1': fnv1, 'djb2': djb2, 'djb2_xor': djb2_xor,
         'crc64_ecma': crc64_ecma, 'crc64_xz': crc64_xz,
         'md5_le8': md5_le8, 'md5_be8': md5_be8, 'md5_last_le8': md5_last_le8,
         'sha1_le8': sha1_le8, 'sha1_be8': sha1_be8, 'sha256_le8': sha256_le8}

def variants(name):
    v = {
        'as-is': name,
        'lower': name.lower(),
        'upper': name.upper(),
        'backslash': name.replace('/', '\\'),
        'backslash-lower': name.replace('/', '\\').lower(),
        'no-ext': name.rsplit('.', 1)[0],
        'leaf': name.split('/')[-1],
        'leaf-lower': name.split('/')[-1].lower(),
        'leaf-noext': name.split('/')[-1].rsplit('.', 1)[0],
        'nul-term': name + '\x00',
        'lower-nul': name.lower() + '\x00',
    }
    return v

# test on first 5 pairs across all funcs x variants; then confirm winners on all
test_pairs = pairs[:5]
winners = []
for fname, fn in FUNCS.items():
    for vname in variants(test_pairs[0][0]):
        ok = True
        for name, h in test_pairs:
            hv = fn(variants(name)[vname].encode('utf-8'))
            if f'{hv:016x}' != h and f'{hv:016x}' != bytes.fromhex(h)[::-1].hex():
                ok = False
                break
        if ok:
            winners.append((fname, vname))
            print(f"MATCH on 5 pairs: {fname} x {vname}")
if not winners:
    print("no (function, variant) matched all 5 test pairs")
    # show one example for eyeballing
    name, h = pairs[0]
    print(f"example: {name!r} -> catalog {h}")
    for fname, fn in FUNCS.items():
        print(f"  {fname}(as-is) = {fn(name.encode()):016x}   (lower) = {fn(name.lower().encode()):016x}")
else:
    for fname, vname in winners:
        n_ok = 0
        for name, h in pairs:
            hv = FUNCS[fname](variants(name)[vname].encode('utf-8'))
            if f'{hv:016x}' == h or f'{hv:016x}' == bytes.fromhex(h)[::-1].hex():
                n_ok += 1
        print(f"CONFIRM {fname} x {vname}: {n_ok}/{len(pairs)}")
