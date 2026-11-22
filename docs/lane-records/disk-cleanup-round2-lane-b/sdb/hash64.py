"""Pure-python 64-bit hash functions for the SDB name-pass join tests."""
import struct, zlib, hashlib

MASK = 0xFFFFFFFFFFFFFFFF

def _rotl(x, r):
    return ((x << r) | (x >> (64 - r))) & MASK

def fnv1a64(b):
    h = 0xcbf29ce484222325
    for c in b:
        h ^= c
        h = (h * 0x100000001b3) & MASK
    return h

def fnv1_64(b):
    h = 0xcbf29ce484222325
    for c in b:
        h = (h * 0x100000001b3) & MASK
        h ^= c
    return h

def djb2_64(b):
    h = 5381
    for c in b:
        h = ((h * 33) + c) & MASK
    return h

def sdbm_64(b):
    h = 0
    for c in b:
        h = (c + (h << 6) + (h << 16) - h) & MASK
    return h

# --- xxHash64 (seed 0) ---
_P1 = 11400714785074694791
_P2 = 14029467366897019727
_P3 = 1609587929392839161
_P4 = 9650029242287828579
_P5 = 2870177450012600261

def _xx_round(acc, val):
    acc = (acc + val * _P2) & MASK
    acc = _rotl(acc, 31)
    return (acc * _P1) & MASK

def _xx_merge(acc, val):
    val = _xx_round(0, val)
    acc ^= val
    return ((acc * _P1) + _P4) & MASK

def xxhash64(b, seed=0):
    n = len(b)
    p = 0
    if n >= 32:
        v1 = (seed + _P1 + _P2) & MASK
        v2 = (seed + _P2) & MASK
        v3 = seed & MASK
        v4 = (seed - _P1) & MASK
        while p + 32 <= n:
            v1 = _xx_round(v1, struct.unpack_from('<Q', b, p)[0]); p += 8
            v2 = _xx_round(v2, struct.unpack_from('<Q', b, p)[0]); p += 8
            v3 = _xx_round(v3, struct.unpack_from('<Q', b, p)[0]); p += 8
            v4 = _xx_round(v4, struct.unpack_from('<Q', b, p)[0]); p += 8
        h = (_rotl(v1, 1) + _rotl(v2, 7) + _rotl(v3, 12) + _rotl(v4, 18)) & MASK
        h = _xx_merge(h, v1); h = _xx_merge(h, v2); h = _xx_merge(h, v3); h = _xx_merge(h, v4)
    else:
        h = (seed + _P5) & MASK
    h = (h + n) & MASK
    while p + 8 <= n:
        k = _xx_round(0, struct.unpack_from('<Q', b, p)[0])
        h ^= k
        h = (_rotl(h, 27) * _P1 + _P4) & MASK
        p += 8
    if p + 4 <= n:
        h ^= (struct.unpack_from('<I', b, p)[0] * _P1) & MASK
        h = (_rotl(h, 23) * _P2 + _P3) & MASK
        p += 4
    while p < n:
        h ^= (b[p] * _P5) & MASK
        h = (_rotl(h, 11) * _P1) & MASK
        p += 1
    h ^= h >> 33; h = (h * _P2) & MASK
    h ^= h >> 29; h = (h * _P3) & MASK
    h ^= h >> 32
    return h

# --- MurmurHash3 x64 128-bit (seed 0), returns (h1, h2) ---
_C1 = 0x87c37b91114253d5
_C2 = 0x4cf5ad432745937f

def _fmix64(k):
    k ^= k >> 33; k = (k * 0xff51afd7ed558ccd) & MASK
    k ^= k >> 33; k = (k * 0xc4ceb9fe1a85ec53) & MASK
    k ^= k >> 33
    return k

def murmur3_x64_128(b, seed=0):
    n = len(b)
    h1 = seed & MASK
    h2 = seed & MASK
    nblocks = n // 16
    for i in range(nblocks):
        k1, k2 = struct.unpack_from('<QQ', b, i * 16)
        k1 = (k1 * _C1) & MASK; k1 = _rotl(k1, 31); k1 = (k1 * _C2) & MASK
        h1 ^= k1
        h1 = _rotl(h1, 27); h1 = (h1 + h2) & MASK; h1 = (h1 * 5 + 0x52dce729) & MASK
        k2 = (k2 * _C2) & MASK; k2 = _rotl(k2, 33); k2 = (k2 * _C1) & MASK
        h2 ^= k2
        h2 = _rotl(h2, 31); h2 = (h2 + h1) & MASK; h2 = (h2 * 5 + 0x38495ab5) & MASK
    tail = b[nblocks * 16:]
    k1 = 0; k2 = 0
    # tail is little-endian partial
    for i, c in enumerate(tail):
        if i < 8:
            k1 |= c << (8 * i)
        else:
            k2 |= c << (8 * (i - 8))
    if len(tail) > 8:
        k2 = (k2 * _C2) & MASK; k2 = _rotl(k2, 33); k2 = (k2 * _C1) & MASK
        h2 ^= k2
    if len(tail) > 0:
        k1 = (k1 * _C1) & MASK; k1 = _rotl(k1, 31); k1 = (k1 * _C2) & MASK
        h1 ^= k1
    h1 ^= n; h2 ^= n
    h1 = (h1 + h2) & MASK; h2 = (h2 + h1) & MASK
    h1 = _fmix64(h1); h2 = _fmix64(h2)
    h1 = (h1 + h2) & MASK; h2 = (h2 + h1) & MASK
    return h1, h2

# --- CRC64 (table-driven, reflected) ---
def _make_crc64_table(poly_reflected):
    tbl = []
    for i in range(256):
        crc = i
        for _ in range(8):
            crc = (crc >> 1) ^ poly_reflected if crc & 1 else crc >> 1
        tbl.append(crc)
    return tbl

_TBL_ECMA = _make_crc64_table(0xC96C5795D7870F42)   # CRC-64/XZ poly 0x42F0E1EBA9EA3693 reflected
_TBL_JONES = _make_crc64_table(0xAD93D23594C935A9)  # CRC-64/Jones poly 0xAD93D23594C935A9 reflected

def _crc64(b, tbl, init, xorout):
    crc = init
    for c in b:
        crc = tbl[(crc ^ c) & 0xFF] ^ (crc >> 8)
    return crc ^ xorout

def crc64_xz(b):      # init ~0, xorout ~0
    return _crc64(b, _TBL_ECMA, MASK, MASK)

def crc64_jones(b):   # init 0, xorout 0
    return _crc64(b, _TBL_JONES, 0, 0)

def md5_le64(b):
    return int.from_bytes(hashlib.md5(b).digest()[:8], 'little')

def md5_be64(b):
    return int.from_bytes(hashlib.md5(b).digest()[:8], 'big')

def sha1_le64(b):
    return int.from_bytes(hashlib.sha1(b).digest()[:8], 'little')

def sha256_le64(b):
    return int.from_bytes(hashlib.sha256(b).digest()[:8], 'little')

ALL_FUNCS = {
    'fnv1a64': fnv1a64, 'fnv1_64': fnv1_64, 'djb2_64': djb2_64, 'sdbm_64': sdbm_64,
    'xxhash64': xxhash64, 'murmur_h1': lambda b: murmur3_x64_128(b)[0],
    'murmur_h2': lambda b: murmur3_x64_128(b)[1],
    'crc64_xz': crc64_xz, 'crc64_jones': crc64_jones,
    'md5_le64': md5_le64, 'md5_be64': md5_be64, 'sha1_le64': sha1_le64, 'sha256_le64': sha256_le64,
}

if __name__ == '__main__':
    # self-checks against known vectors
    assert xxhash64(b'') == 0xef46db3751d8e999, hex(xxhash64(b''))
    assert xxhash64(b'hello') == 0x26c7827d889f6da3, hex(xxhash64(b'hello'))
    assert murmur3_x64_128(b'')[0] == 0, hex(murmur3_x64_128(b'')[0])
    h1, h2 = murmur3_x64_128(b'hello')
    assert (h1, h2) == (0xcbd8a7b341bd9b02, 0x5b1e906a48ae1d19), (hex(h1), hex(h2))
    assert crc64_xz(b'123456789') == 0x995dc9bbdf1939fa, hex(crc64_xz(b'123456789'))
    assert fnv1a64(b'') == 0xcbf29ce484222325
    assert fnv1a64(b'hello') == 0xa430d84680aabd0b, hex(fnv1a64(b'hello'))
    print('all hash self-checks pass')
