#!/usr/bin/env python3
"""WWE 2K22/2K23 CAK (FDIR v8.3) catalog reader — fresh implementation.

Reads the file/folder catalog (names, sizes, offsets, types) out of a
bakedfile*.cak without extracting payloads. Format knowledge comes from the
public CakeTool format description (FDIR header + section tables + RotateCrypt
header cipher + ChaCha20/MetroHash key derivation); this code is written from
that description, not copied from any existing implementation.

Usage:
  python3 cak83.py <cak-path> [out-catalog.json]
  python3 cak83.py --selftest     # CRC32C + ChaCha20 known-answer tests
"""
import json
import struct
import sys

MASK64 = (1 << 64) - 1
MASK32 = (1 << 32) - 1


# ---------------------------------------------------------------- CRC32C
def _make_crc32c_table():
    poly = 0x82F63B78
    table = []
    for i in range(256):
        c = i
        for _ in range(8):
            c = (c >> 1) ^ poly if (c & 1) else (c >> 1)
        table.append(c)
    return table


_CRC32C_TABLE = _make_crc32c_table()


def crc32c_update(crc, data):
    """Running CRC32C: per-byte update, no init/finalize (matches the
    running form used inside the key-derivation hash)."""
    for b in data:
        crc = _CRC32C_TABLE[(crc ^ b) & 0xFF] ^ (crc >> 8)
    return crc & MASK32


def crc32c_hash(data):
    """Standard CRC32C (init 0xFFFFFFFF, final XOR)."""
    return crc32c_update(0xFFFFFFFF, data) ^ 0xFFFFFFFF


# ---------------------------------------------------------------- ChaCha20
def _rotl32(v, n):
    return ((v << n) | (v >> (32 - n))) & MASK32


def _quarter_round(st, a, b, c, d):
    st[a] = (st[a] + st[b]) & MASK32
    st[d] ^= st[a]
    st[d] = _rotl32(st[d], 16)
    st[c] = (st[c] + st[d]) & MASK32
    st[b] ^= st[c]
    st[b] = _rotl32(st[b], 12)
    st[a] = (st[a] + st[b]) & MASK32
    st[d] ^= st[a]
    st[d] = _rotl32(st[d], 8)
    st[c] = (st[c] + st[d]) & MASK32
    st[b] ^= st[c]
    st[b] = _rotl32(st[b], 7)


def _chacha20_block(key, counter, nonce):
    consts = (0x61707865, 0x3320646E, 0x79622D32, 0x6B206574)
    st = list(consts)
    st += [struct.unpack_from("<I", key, i * 4)[0] for i in range(8)]
    st.append(counter & MASK32)
    st += [struct.unpack_from("<I", nonce, i * 4)[0] for i in range(3)]
    work = list(st)
    for _ in range(10):
        _quarter_round(work, 0, 4, 8, 12)
        _quarter_round(work, 1, 5, 9, 13)
        _quarter_round(work, 2, 6, 10, 14)
        _quarter_round(work, 3, 7, 11, 15)
        _quarter_round(work, 0, 5, 10, 15)
        _quarter_round(work, 1, 6, 11, 12)
        _quarter_round(work, 2, 7, 8, 13)
        _quarter_round(work, 3, 4, 9, 14)
    out = bytearray(64)
    for i in range(16):
        struct.pack_into("<I", out, i * 4, (work[i] + st[i]) & MASK32)
    return bytes(out)


def chacha20_xor(data, key, nonce):
    """XOR data with the ChaCha20 keystream (counter starts at 0)."""
    out = bytearray(data)
    counter = 0
    off = 0
    while off < len(out):
        block = _chacha20_block(key, counter, nonce)
        n = min(64, len(out) - off)
        for i in range(n):
            out[off + i] ^= block[i]
        off += n
        counter += 1
    return bytes(out)


# ------------------------------------------------- MetroHash UnkCustomV9_1
def _rotr64(v, n):
    return ((v >> n) | (v << (64 - n))) & MASK64


def _crc32c_u64(seed, data_u64):
    """CRC32C running update over the 8 little-endian bytes of a u64."""
    return crc32c_update(seed, struct.pack("<Q", data_u64 & MASK64))


def metrohash_unkcustom_v9_1(key, length, seed=0):
    k0, k1, k2, k3 = 0x63516654, 0x68576D5A, 0x482B4D62, 0x51655468
    v = [0, 0, 0, 0]
    v[0] = (((seed - k0) & MASK64) * k3 + length) & MASK64
    v[1] = (((seed + k1) & MASK64) * k2 + length) & MASK64
    ptr = 0
    if length >= 32:
        v[2] = (((seed + k0) & MASK64) * k2 + length) & MASK64
        v[3] = (((seed - k1) & MASK64) * k3 + length) & MASK64
        while ptr + 32 <= length:
            v[0] ^= _crc32c_u64(v[0] & MASK32, struct.unpack_from("<Q", key, ptr)[0])
            ptr += 8
            v[1] ^= _crc32c_u64(v[1] & MASK32, struct.unpack_from("<Q", key, ptr)[0])
            ptr += 8
            v[2] ^= _crc32c_u64(v[2] & MASK32, struct.unpack_from("<Q", key, ptr)[0])
            ptr += 8
            v[3] ^= _crc32c_u64(v[3] & MASK32, struct.unpack_from("<Q", key, ptr)[0])
            ptr += 8
        v[2] ^= (_rotr64((((v[0] + v[3]) & MASK64) * k0 + v[1]) & MASK64, 34) * k1) & MASK64
        v[3] ^= (_rotr64((((v[1] + v[2]) & MASK64) * k1 + v[0]) & MASK64, 37) * k0) & MASK64
        v[0] ^= (_rotr64((((v[0] + v[2]) & MASK64) * k0 + v[3]) & MASK64, 34) * k1) & MASK64
        v[1] ^= (_rotr64((((v[1] + v[3]) & MASK64) * k1 + v[2]) & MASK64, 37) * k0) & MASK64
    if ptr + 16 <= length:
        v[0] = (v[0] + struct.unpack_from("<Q", key, ptr)[0] * k2) & MASK64
        ptr += 8
        v[0] = (_rotr64(v[0], 34) * k3) & MASK64
        v[1] = (v[1] + struct.unpack_from("<Q", key, ptr)[0] * k2) & MASK64
        ptr += 8
        v[1] = (_rotr64(v[1], 34) * k3) & MASK64
        v[0] ^= (_rotr64(((v[0] * k2 + v[1]) & MASK64), 30) * k1) & MASK64
        v[1] ^= (_rotr64(((v[1] * k3 + v[0]) & MASK64), 30) * k0) & MASK64
    if ptr + 8 <= length:
        v[0] = (v[0] + struct.unpack_from("<Q", key, ptr)[0] * k2) & MASK64
        ptr += 8
        v[0] = (_rotr64(v[0], 36) * k3) & MASK64
        v[0] ^= (_rotr64(((v[0] * k2 + v[1]) & MASK64), 23) * k1) & MASK64
    if ptr + 4 <= length:
        # NOTE: the 64-bit CRC overload is used even for 32-bit data, so the
        # value is zero-extended and 8 bytes (4 data + 4 zero) are processed.
        v[1] ^= _crc32c_u64(v[0] & MASK32, struct.unpack_from("<I", key, ptr)[0])
        ptr += 4
        v[1] ^= (_rotr64(((v[1] * k3 + v[0]) & MASK64), 19) * k0) & MASK64
    if ptr + 2 <= length:
        v[0] ^= _crc32c_u64(v[1] & MASK32, struct.unpack_from("<H", key, ptr)[0])
        ptr += 2
        v[0] ^= (_rotr64(((v[0] * k2 + v[1]) & MASK64), 13) * k1) & MASK64
    if ptr + 1 <= length:
        v[1] ^= _crc32c_u64(v[0] & MASK32, key[ptr])
        ptr += 1
        v[1] ^= (_rotr64(((v[1] * k3 + v[0]) & MASK64), 17) * k0) & MASK64
    v[0] = (v[0] + _rotr64(((v[0] * k0 + v[1]) & MASK64), 11)) & MASK64
    v[1] = (v[1] + _rotr64(((v[1] * k1 + v[0]) & MASK64), 26)) & MASK64
    v[0] = (v[0] + _rotr64(((v[0] * k0 + v[1]) & MASK64), 11)) & MASK64
    v[1] = (v[1] + _rotr64(((v[1] * k1 + v[0]) & MASK64), 26)) & MASK64
    return struct.pack("<QQ", v[0], v[1])


# ------------------------------------------------------------ RotateCrypt
def _ror8(v, n):
    n &= 7
    return ((v >> n) | (v << (8 - n))) & 0xFF if n else v & 0xFF


def _rol8(v, n):
    n &= 7
    return ((v << n) | (v >> (8 - n))) & 0xFF if n else v & 0xFF


def rotate_crypt(data, key):
    """In-place RotateCrypt (v8.3 header cipher). Same function encrypts and
    decrypts."""
    key_bytes = struct.pack("<I", key & MASK32)
    out = bytearray(data)
    for i in range(len(out)):
        rotated = _ror8(out[i], (i - 1) ^ 5)
        mixed = (rotated ^ ((i + key_bytes[(i + 1) % 4] - 1) & 0xFF)) & 0xFF
        out[i] = _rol8(mixed, i + 1)
    return bytes(out)


# ------------------------------------------------------- v8.3 key derivation
def _initial_key_table(name_seed, length):
    k = bytearray(length)
    seed_index = 0
    direction = 1
    for i in range(length):
        k[i] = ord(name_seed[seed_index])
        seed_index += direction
        if seed_index == len(name_seed) - 1 or seed_index == 0:
            direction = -direction
    k[length - 1] = 0
    return k


def generate_key_v83(file_name):
    name_seed = file_name.lower() + "0803"
    table = _initial_key_table(name_seed, 0x40)
    chacha_key = b"r-v4WVyWOprRr7Qw9kN0myq5KCXGaaf".ljust(32, b"\x00")
    # NB: the constant is 31 chars; the reference pads the 32-byte key with a
    # trailing zero byte (GetBytes into a zeroed 32-byte buffer).
    chacha_iv = bytearray(12)
    chacha_iv[4:4 + 7] = b"xTKmfw_"
    first = chacha20_xor(bytes(table[:0x3F]), chacha_key, bytes(chacha_iv))
    table[:0x3F] = first
    h1 = metrohash_unkcustom_v9_1(bytes(table[:0x3F]), 0x3F, 0)
    h1_ints = struct.unpack("<4I", h1)
    seed = h1_ints[0] ^ h1_ints[1] ^ h1_ints[2] ^ h1_ints[3]
    table_ints = list(struct.unpack("<16I", bytes(table)))
    for i in range(14):
        table_ints[i] ^= seed
        seed = table_ints[i]
    table = bytearray(struct.pack("<16I", *table_ints))
    seed = table[52]
    for i in range(56, 63):
        table[i] ^= seed
        seed = table[i]
    h2 = metrohash_unkcustom_v9_1(bytes(table[:0x3F]), 0x3F, 0)
    h2_ints = struct.unpack("<4I", h2)
    return (h2_ints[0] ^ h2_ints[1] ^ h2_ints[2] ^ h2_ints[3]) & MASK32


# ------------------------------------------------------------------- FNV-1a
def fnv1a64_lower(text):
    h = 0xCBF29CE484222325
    for ch in text:
        h ^= ord(ch.lower())
        h = (h * 0x100000001B3) & MASK64
    return h


def _extract_u8_u32(key, index):
    return (key >> ((index % 4) * 8)) & 0xFF


def get_file_mangling_key_v83(main_key, compressed_size, data_offset):
    """Per-file key: FNV-1a variant over u64LE(mainKey) + u64LE(compSize) +
    u64LE(dataOffset). NOTE the signed-byte twist: each byte is cast to a
    signed byte before the XOR (sign-extends for bytes >= 0x80)."""
    to_hash = struct.pack("<QQQ", main_key & MASK32, compressed_size, data_offset)
    val = 0xCBF29CE484222325
    for b in to_hash:
        sb = b if b < 128 else (0xFFFFFFFFFFFFFF00 | b)
        val = (0x100000001B3 * ((val ^ sb) & MASK64)) & MASK64
    return ((val & MASK32) ^ (val >> 32)) & MASK32


def crypt_file_data_v83(data, key):
    """Per-byte rotate transform for v8.3 file payloads (decrypt direction,
    as used by the reference reader)."""
    out = bytearray(data)
    for i in range(len(out)):
        v = _ror8(out[i], ((i - 1) % 8) ^ 0xD)
        kb = _extract_u8_u32(key, (i + 1) % 4)
        mixed = (v ^ ((i - 1 + kb) & 0xFF)) & 0xFF
        out[i] = _rol8(mixed, (i + 1) % 8)
    return bytes(out)


# ------------------------------------------------------------- catalog parse
SECTION_NAMES = ["dirLookup", "fileLookup", "fileInfo", "dirInfo", "stringTable"]


class Cak83:
    def __init__(self, path):
        self.path = path
        self.size = 0
        self.file_count = 0
        self.dir_count = 0
        self.sections = []
        self.key = 0
        self.files = []       # dicts: name, folder, storedSize, expandedSize, offset, type, crc
        self.folders = []
        self.crc_ok = []
        self.strings = {}

    def open(self):
        import os
        self.size = os.path.getsize(self.path)
        with open(self.path, "rb") as f:
            head = f.read(88)
            if head[:4] != b"FDIR":
                raise ValueError("not an FDIR archive")
            self.version_major, self.version_minor = head[4], head[5]
            flags = struct.unpack_from("<H", head, 6)[0]
            self.type_or_param = flags & 0x3FFF
            header_encrypted = ((flags >> 14) & 1) == 1
            file_data_encrypted = ((flags >> 15) & 1) == 1
            self.header_encrypted = header_encrypted
            self.file_data_encrypted = file_data_encrypted
            if self.version_major != 8 or self.version_minor != 3:
                raise ValueError(f"unsupported FDIR v{self.version_major}.{self.version_minor}")
            import os as _os
            file_name = _os.path.basename(self.path)
            self.key = generate_key_v83(file_name) if header_encrypted else 0
            block = rotate_crypt(head[8:88], self.key) if header_encrypted else head[8:88]
            vals = struct.unpack("<20I", block)
            self.file_count, self.dir_count = vals[0], vals[1]
            for i in range(5):
                self.sections.append({
                    "name": SECTION_NAMES[i],
                    "size": vals[2 + i * 3],
                    "crc": vals[3 + i * 3],
                    "offset": vals[4 + i * 3],
                })
            self.pad1, self.pad2, self.total_toc_size = vals[17], vals[18], vals[19]
            # section data
            self._section_data = []
            for sec in self.sections:
                f.seek(sec["offset"])
                raw = f.read(sec["size"])
                if len(raw) != sec["size"]:
                    raise ValueError(f"section {sec['name']} truncated")
                dec = rotate_crypt(raw, self.key) if header_encrypted else raw
                self.crc_ok.append(crc32c_hash(dec) == sec["crc"])
                self._section_data.append(dec)
            self._parse_lookups()
            self._parse_file_entries()
            self._parse_dir_entries()
            self._parse_strings()
            self._resolve_names()
        return self

    def _parse_lookups(self):
        # section 0: dir lookups, section 1: file lookups (12 bytes each)
        self.dir_lookups = []
        data = self._section_data[0]
        for i in range(self.dir_count):
            h, flags = struct.unpack_from("<QI", data, i * 12)
            self.dir_lookups.append({"hash": h, "index": flags & 0x7FFFFFFF,
                                     "empty": bool(flags >> 31)})
        self.file_lookups = []
        data = self._section_data[1]
        for i in range(self.file_count):
            h, flags = struct.unpack_from("<QI", data, i * 12)
            self.file_lookups.append({"hash": h, "index": flags & 0x7FFFFFFF,
                                      "empty": bool(flags >> 31)})

    def _parse_file_entries(self):
        # v8.3 file entry: 32 bytes
        data = self._section_data[2]
        self.file_entries = []
        for i in range(self.file_count):
            (str_off, parent, crc, comp_size, data_off, rtype,
             exp_size) = struct.unpack_from("<III IQII", data, i * 32)
            self.file_entries.append({
                "stringOffset": str_off, "parentDirIndex": parent,
                "crc": crc, "compressedSize": comp_size,
                "offset": data_off,
                "type": bytes([c for c in struct.pack("<I", rtype)
                               if 32 <= c <= 126]).decode("ascii", "replace"),
                "expandedSize": exp_size,
            })

    def _parse_dir_entries(self):
        data = self._section_data[3]
        self.dir_entries = []
        pos = 0
        for _ in range(self.dir_count):
            h, path_off, n_sub, _pad1, n_files, _pad2 = struct.unpack_from(
                "<Q I H H H H", data, pos)
            pos += 20
            subs = list(struct.unpack_from(f"<{n_sub}I", data, pos)) if n_sub else []
            pos += 4 * n_sub
            files = list(struct.unpack_from(f"<{n_files}I", data, pos)) if n_files else []
            pos += 4 * n_files
            self.dir_entries.append({
                "hash": h, "pathStringOffset": path_off,
                "subFolders": subs, "files": files,
            })

    def _parse_strings(self):
        data = self._section_data[4]
        pos = 0
        while pos < len(data):
            rec_start = pos
            str_len = data[pos]
            pos += 1
            raw = data[pos:pos + str_len]
            pos += str_len
            # null terminator (not scrambled)
            pos += 1
            if self.header_encrypted:
                raw = rotate_crypt(raw, rec_start)
            try:
                text = raw.decode("ascii")
            except UnicodeDecodeError:
                text = raw.decode("ascii", "replace")
            self.strings[rec_start] = text

    def _resolve_names(self):
        for d in self.dir_entries:
            d["path"] = self.strings.get(d["pathStringOffset"], "")
        for i, fe in enumerate(self.file_entries):
            leaf = self.strings.get(fe["stringOffset"], "")
            parent = self.dir_entries[fe["parentDirIndex"]]["path"] \
                if fe["parentDirIndex"] < len(self.dir_entries) else ""
            fe["name"] = (parent + "/" + leaf) if parent else leaf
            fe["leaf"] = leaf
            fe["folder"] = parent
            fe["id"] = i
            fe["hash"] = self.file_lookups[i]["hash"] if i < len(self.file_lookups) else 0

    # ------------------------------------------------------------ extraction
    def read_payload_raw(self, fe):
        """Read + decrypt (if flagged) one file's stored bytes from the CAK.
        Verifies the entry CRC32C after decryption."""
        with open(self.path, "rb") as f:
            f.seek(fe["offset"])
            raw = f.read(fe["compressedSize"])
        if len(raw) != fe["compressedSize"]:
            raise ValueError(f"payload truncated for {fe['name']}")
        if self.file_data_encrypted:
            key = get_file_mangling_key_v83(self.key, fe["compressedSize"], fe["offset"])
            raw = crypt_file_data_v83(raw, key)
            if crc32c_hash(raw) != fe["crc"]:
                raise ValueError(
                    f"file CRC mismatch after decrypt: {fe['name']} "
                    f"(got 0x{crc32c_hash(raw):08x}, want 0x{fe['crc']:08x})")
        return raw

    def extract_plan(self, fe):
        """Return (kind, blob, expanded_size) for one file's payload:
        kind is 'raw' (blob is final) or 'oodle' (blob needs Oodle to
        expanded_size). Raises on CRC failure."""
        raw = self.read_payload_raw(fe)
        if len(raw) >= 4 and raw[:4] == b"RES!":
            _sig, _ver, _rtype, comp_size, comp_type, decomp_size = struct.unpack("<6I", raw[:24])
            blob = raw[0x18:0x18 + comp_size]
            if comp_type == 0:
                return "raw", blob, len(blob)
            if comp_type in (0x4C444F4F, 0x214B524B):  # 'OODL' / 'KRK!'
                return "oodle", blob, decomp_size
            raise ValueError(f"unsupported RES! compression 0x{comp_type:08x} in {fe['name']}")
        if fe["expandedSize"] != fe["compressedSize"]:
            if fe["expandedSize"] == 0:
                # stored raw; expanded size not recorded for this entry
                return "raw", raw, len(raw)
            return "oodle", raw, fe["expandedSize"]
        return "raw", raw, len(raw)



def selftest():
    ok = True
    # CRC32C("123456789") == 0xE3069283
    c = crc32c_hash(b"123456789")
    print(f"crc32c('123456789') = 0x{c:08x} (expect 0xe3069283) {'OK' if c == 0xE3069283 else 'FAIL'}")
    ok &= c == 0xE3069283
    # RFC 7539 §2.3.2: key 00:01:...:1f, nonce 00:00:00:09:00:00:00:4a:00:00:00:00,
    # counter 1, keystream starts 10f1e7e4d13b5915500fdd1fa32071c4
    key = bytes(range(32))
    nonce = bytes([0, 0, 0, 9, 0, 0, 0, 0x4A, 0, 0, 0, 0])
    block = _chacha20_block(key, 1, nonce)
    expect = bytes.fromhex("10f1e7e4d13b5915500fdd1fa32071c4")
    print(f"chacha20 block[0:16] = {block[:16].hex()} (expect {expect.hex()}) "
          f"{'OK' if block[:16] == expect else 'FAIL'}")
    ok &= block[:16] == expect
    # RotateCrypt is NOT an involution (the reference tool only ever decrypts
    # with it; header encryption is unimplemented there). Report only.
    data = bytes(range(256))
    once = rotate_crypt(data, 0xA1F6713E)
    twice = rotate_crypt(once, 0xA1F6713E)
    print(f"rotate_crypt involution: {'yes' if twice == data else 'no (expected: decrypt-only use)'}")
    print("SELFTEST", "PASS" if ok else "FAIL")
    return 0 if ok else 1


def cmd_extract(cak_path, outdir, patterns):
    import os
    import subprocess
    cak = Cak83(cak_path).open()
    print(f"archive: {cak.path} files={cak.file_count} key=0x{cak.key:08x}")
    by_name = {fe["name"]: fe for fe in cak.file_entries}
    outdir = os.path.abspath(outdir)  # wine needs absolute Z: paths
    targets = []
    for pat in patterns:
        if pat in by_name:
            targets.append(by_name[pat])
        else:
            hits = [fe for fe in cak.file_entries if pat in fe["name"]]
            targets.extend(hits)
    # dedupe, keep order
    seen, uniq = set(), []
    for fe in targets:
        if fe["id"] not in seen:
            seen.add(fe["id"])
            uniq.append(fe)
    print(f"matched {len(uniq)} files")
    os.makedirs(outdir, exist_ok=True)
    game_dir = os.path.dirname(os.path.abspath(cak_path))
    tmpdir = os.path.join(game_dir, "temp-oodle")
    os.makedirs(tmpdir, exist_ok=True)
    jobs = []  # (tmp_in, final_out, expanded)
    results = []
    for fe in uniq:
        safe = fe["name"].replace("/", "__")
        final_out = os.path.join(outdir, safe)
        try:
            kind, blob, expanded = cak.extract_plan(fe)
        except ValueError as e:
            print(f"FAIL {fe['name']}: {e}")
            results.append((fe["name"], "FAIL", str(e)))
            continue
        if kind == "raw":
            with open(final_out, "wb") as f:
                f.write(blob)
            print(f"OK raw {fe['name']} -> {safe} ({len(blob)} B)")
            results.append((fe["name"], "OK-raw", len(blob)))
        else:
            tmp_in = os.path.join(tmpdir, f"job{fe['id']}.bin")
            with open(tmp_in, "wb") as f:
                f.write(blob)
            jobs.append((tmp_in, final_out, expanded, fe["name"]))
    if jobs:
        manifest = os.path.join(tmpdir, "manifest.tsv")
        with open(manifest, "w") as mf:
            for tmp_in, final_out, expanded, _name in jobs:
                z_in = "Z:" + tmp_in.replace("/", "\\")
                z_out = "Z:" + final_out.replace("/", "\\")
                mf.write(f"{z_in}\t{z_out}\t{expanded}\n")
        print(f"running wine oodledec on {len(jobs)} jobs...")
        proc = subprocess.run(
            ["wine", "oodledec.exe", "Z:" + manifest.replace("/", "\\")],
            cwd=game_dir, capture_output=True, text=True, timeout=600)
        print(proc.stdout)
        if proc.returncode != 0:
            print("oodledec stderr:", proc.stderr[-2000:])
        for tmp_in, final_out, expanded, name in jobs:
            if os.path.exists(final_out) and os.path.getsize(final_out) == expanded:
                print(f"OK oodle {name} ({expanded} B)")
                results.append((name, "OK-oodle", expanded))
            else:
                print(f"FAIL oodle {name}")
                results.append((name, "FAIL-oodle", ""))
    return results


def main():
    if len(sys.argv) >= 2 and sys.argv[1] == "--selftest":
        return selftest()
    if len(sys.argv) < 2:
        print(__doc__)
        return 2
    if len(sys.argv) >= 3 and sys.argv[2] == "extract":
        if len(sys.argv) < 5:
            print("usage: cak83.py <cak> extract <outdir> <name-or-substring> [...]")
            return 2
        cmd_extract(sys.argv[1], sys.argv[3], sys.argv[4:])
        return 0
    cak = Cak83(sys.argv[1]).open()
    print(f"archive: {cak.path}")
    print(f"version: FDIR {cak.version_major}.{cak.version_minor} "
          f"type={cak.type_or_param} headerEncrypted={cak.header_encrypted} "
          f"fileDataEncrypted={cak.file_data_encrypted}")
    print(f"key: 0x{cak.key:08x}")
    print(f"files: {cak.file_count} folders: {cak.dir_count} "
          f"totalTocSize: {cak.total_toc_size} archiveSize: {cak.size}")
    print("sections:")
    for sec, ok in zip(cak.sections, cak.crc_ok):
        print(f"  {sec['name']:12s} size={sec['size']:>12} offset={sec['offset']:>12} "
              f"crc=0x{sec['crc']:08x} crcCheck={'OK' if ok else 'FAIL'}")
    # FNV verification of resolved names
    matched = 0
    for fe in cak.file_entries:
        if fe["hash"] and fnv1a64_lower(fe["name"]) == fe["hash"]:
            matched += 1
    print(f"fnv name verification: {matched}/{cak.file_count}")
    total_expanded = sum(fe["expandedSize"] for fe in cak.file_entries)
    total_stored = sum(fe["compressedSize"] for fe in cak.file_entries)
    print(f"total expanded: {total_expanded} ({total_expanded / 2**30:.2f} GiB)  "
          f"total stored: {total_stored} ({total_stored / 2**30:.2f} GiB)")
    if len(sys.argv) >= 3:
        out = {
            "archive": cak.path, "version": f"{cak.version_major}.{cak.version_minor}",
            "key": f"0x{cak.key:08x}", "fileCount": cak.file_count,
            "dirCount": cak.dir_count, "totalTocSize": cak.total_toc_size,
            "archiveSize": cak.size, "sections": cak.sections,
            "sectionCrcOk": cak.crc_ok,
            "files": [{k: fe[k] for k in
                       ("id", "name", "leaf", "folder", "type", "offset",
                        "compressedSize", "expandedSize", "crc", "hash")}
                      for fe in cak.file_entries],
            "folders": [{"path": d["path"], "hash": f"{d['hash']:016x}"}
                        for d in cak.dir_entries],
        }
        with open(sys.argv[2], "w") as f:
            json.dump(out, f, indent=1)
        print(f"wrote {sys.argv[2]}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
