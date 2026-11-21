'use strict';
// WWE 2K22 (FDIR v8.3) CAK lister — fresh port from Nenkai's Bakery (CakeTool) C# source:
//   Crypto/CakeCryptor.cs, Hashing/MetroHash.cs, Hashing/CRC32C.cs, Crypto/ChaCha20.cs,
//   CakeRegistryFile.cs, CakeFileEntry.cs, CakeDirInfo.cs, CakeEntryLookup.cs
// (The Aurora Foundry's cak-v83-crypto.js port has TWO bugs: generateCryptoKeyV83
//  mutates a copy of the key table instead of the table itself, and its MetroHash
//  tail cases read past the input / use 4-byte CRCs where C# uses 8-byte CRCs.
//  This script does NOT use it.)
//
// Usage: node cak83_list.js <bakedfileXX.cak> <out.json>

const fs = require('fs');

const u32 = (v) => v >>> 0;
const u64 = (v) => BigInt.asUintN(64, v);

// ---------- CRC32C ----------
const CRC32C_POLY = 0x82F63B78;
const crcTable = (() => {
  const t = new Uint32Array(256);
  for (let i = 0; i < 256; i++) {
    let c = i;
    for (let j = 0; j < 8; j++) c = (c & 1) ? (c >>> 1) ^ CRC32C_POLY : c >>> 1;
    t[i] = c;
  }
  return t;
})();

// C# CRC32C.Hash: init ~0, byte-wise, final ~crc
function crc32cHash(buf) {
  let crc = 0xFFFFFFFF;
  for (let i = 0; i < buf.length; i++) crc = (crc >>> 8) ^ crcTable[(crc ^ buf[i]) & 0xFF];
  return (crc ^ 0xFFFFFFFF) >>> 0;
}

// .NET BitOperations.Crc32C(uint crc, uint data): raw 4-byte step, no init/final xor
function crc32cU32(seed, val) {
  let crc = seed >>> 0;
  for (let i = 0; i < 4; i++) {
    crc = (crc >>> 8) ^ crcTable[(crc ^ ((val >>> (i * 8)) & 0xFF)) & 0xFF];
  }
  return crc >>> 0;
}

// .NET BitOperations.Crc32C(uint crc, ulong data): raw 8-byte step (LE bytes)
function crc32cU64(seed, val) {
  let crc = seed >>> 0;
  for (let i = 0; i < 8; i++) {
    const b = Number((val >> BigInt(i * 8)) & 0xFFn);
    crc = (crc >>> 8) ^ crcTable[(crc ^ b) & 0xFF];
  }
  return crc >>> 0;
}

// ---------- ChaCha20 (RFC 7539 layout; C# default sigma "expand 32-byte k") ----------
function quarterRound(s, a, b, c, d) {
  s[a] = u32(s[a] + s[b]); s[d] ^= s[a]; s[d] = ((s[d] << 16) | (s[d] >>> 16)) >>> 0;
  s[c] = u32(s[c] + s[d]); s[b] ^= s[c]; s[b] = ((s[b] << 12) | (s[b] >>> 20)) >>> 0;
  s[a] = u32(s[a] + s[b]); s[d] ^= s[a]; s[d] = ((s[d] << 8) | (s[d] >>> 24)) >>> 0;
  s[c] = u32(s[c] + s[d]); s[b] ^= s[c]; s[b] = ((s[b] << 7) | (s[b] >>> 25)) >>> 0;
}
function chacha20Block(key, counter, nonce) {
  const sigma = [0x61707865, 0x3320646e, 0x79622d32, 0x6b206574];
  const state = new Uint32Array(16);
  for (let i = 0; i < 4; i++) state[i] = sigma[i];
  for (let i = 0; i < 8; i++) state[4 + i] = key.readUInt32LE(i * 4);
  state[12] = counter;
  state[13] = nonce.readUInt32LE(0); state[14] = nonce.readUInt32LE(4); state[15] = nonce.readUInt32LE(8);
  const w = new Uint32Array(state);
  for (let i = 0; i < 10; i++) {
    quarterRound(w, 0, 4, 8, 12); quarterRound(w, 1, 5, 9, 13);
    quarterRound(w, 2, 6, 10, 14); quarterRound(w, 3, 7, 11, 15);
    quarterRound(w, 0, 5, 10, 15); quarterRound(w, 1, 6, 11, 12);
    quarterRound(w, 2, 7, 8, 13); quarterRound(w, 3, 4, 9, 14);
  }
  const out = Buffer.alloc(64);
  for (let i = 0; i < 16; i++) out.writeUInt32LE(u32(w[i] + state[i]), i * 4);
  return out;
}
function chacha20Crypt(data, key, iv) {
  let blockCount = 0, offset = 0;
  while (offset < data.length) {
    const block = chacha20Block(key, blockCount, iv);
    const len = Math.min(64, data.length - offset);
    for (let i = 0; i < len; i++) data[offset + i] ^= block[i];
    offset += len; blockCount++;
  }
}

// ---------- MetroHashUnkCustomV9_1 (fresh port from C# MetroHash.cs) ----------
function metroHashUnkCustomV9_1(key, len, seed) {
  const k0 = 0x63516654n, k1 = 0x68576D5An, k2 = 0x482B4D62n, k3 = 0x51655468n;
  const rotr64 = (v, n) => u64((v >> BigInt(n)) | (v << BigInt(64 - n)));
  const readU64 = (off) => u64(BigInt(key.readUInt32LE(off)) | (BigInt(key.readUInt32LE(off + 4)) << 32n));
  const v = [0n, 0n, 0n, 0n];
  const s = BigInt(seed >>> 0), L = BigInt(len);
  v[0] = u64(((s - k0) * k3) + L);
  v[1] = u64(((s + k1) * k2) + L);
  let ptr = 0;
  if (len >= 32) {
    v[2] = u64(((s + k0) * k2) + L);
    v[3] = u64(((s - k1) * k3) + L);
    do {
      v[0] ^= BigInt(crc32cU64(Number(v[0] & 0xFFFFFFFFn), readU64(ptr))); ptr += 8;
      v[1] ^= BigInt(crc32cU64(Number(v[1] & 0xFFFFFFFFn), readU64(ptr))); ptr += 8;
      v[2] ^= BigInt(crc32cU64(Number(v[2] & 0xFFFFFFFFn), readU64(ptr))); ptr += 8;
      v[3] ^= BigInt(crc32cU64(Number(v[3] & 0xFFFFFFFFn), readU64(ptr))); ptr += 8;
    } while (len - ptr >= 32);
    v[2] ^= u64(rotr64(u64(u64((v[0] + v[3]) * k0) + v[1]), 34) * k1);
    v[3] ^= u64(rotr64(u64(u64((v[1] + v[2]) * k1) + v[0]), 37) * k0);
    v[0] ^= u64(rotr64(u64(u64((v[0] + v[2]) * k0) + v[3]), 34) * k1);
    v[1] ^= u64(rotr64(u64(u64((v[1] + v[3]) * k1) + v[2]), 37) * k0);
  }
  if (len - ptr >= 16) {
    v[0] = u64(v[0] + u64(readU64(ptr) * k2)); ptr += 8; v[0] = u64(rotr64(v[0], 34) * k3);
    v[1] = u64(v[1] + u64(readU64(ptr) * k2)); ptr += 8; v[1] = u64(rotr64(v[1], 34) * k3);
    v[0] ^= u64(rotr64(u64(u64(v[0] * k2) + v[1]), 30) * k1);
    v[1] ^= u64(rotr64(u64(u64(v[1] * k3) + v[0]), 30) * k0);
  }
  if (len - ptr >= 8) {
    v[0] = u64(v[0] + u64(readU64(ptr) * k2)); ptr += 8; v[0] = u64(rotr64(v[0], 36) * k3);
    v[0] ^= u64(rotr64(u64(u64(v[0] * k2) + v[1]), 23) * k1);
  }
  if (len - ptr >= 4) {
    v[1] ^= BigInt(crc32cU64(Number(v[0] & 0xFFFFFFFFn), BigInt(key.readUInt32LE(ptr)))); ptr += 4;
    v[1] ^= u64(rotr64(u64(u64(v[1] * k3) + v[0]), 19) * k0);
  }
  if (len - ptr >= 2) {
    v[0] ^= BigInt(crc32cU64(Number(v[1] & 0xFFFFFFFFn), BigInt(key.readUInt16LE(ptr)))); ptr += 2;
    v[0] ^= u64(rotr64(u64(u64(v[0] * k2) + v[1]), 13) * k1);
  }
  if (len - ptr >= 1) {
    v[1] ^= BigInt(crc32cU64(Number(v[0] & 0xFFFFFFFFn), BigInt(key[ptr]))); ptr += 1;
    v[1] ^= u64(rotr64(u64(u64(v[1] * k3) + v[0]), 17) * k0);
  }
  v[0] = u64(v[0] + rotr64(u64(u64(v[0] * k0) + v[1]), 11));
  v[1] = u64(v[1] + rotr64(u64(u64(v[1] * k1) + v[0]), 26));
  v[0] = u64(v[0] + rotr64(u64(u64(v[0] * k0) + v[1]), 11));
  v[1] = u64(v[1] + rotr64(u64(u64(v[1] * k1) + v[0]), 26));
  const out = Buffer.alloc(16);
  out.writeUInt32LE(Number(v[0] & 0xFFFFFFFFn), 0);
  out.writeUInt32LE(Number(v[0] >> 32n), 4);
  out.writeUInt32LE(Number(v[1] & 0xFFFFFFFFn), 8);
  out.writeUInt32LE(Number(v[1] >> 32n), 12);
  return out;
}

// ---------- v8.3 key generation (C# GenerateCryptoKeyV8_3) ----------
const CHACHA_KEY_V8 = Buffer.alloc(32, 0);
Buffer.from('r-v4WVyWOprRr7Qw9kN0myq5KCXGaaf', 'ascii').copy(CHACHA_KEY_V8);
const CHACHA_IV_V8 = Buffer.alloc(12, 0);
Buffer.from('xTKmfw_', 'ascii').copy(CHACHA_IV_V8, 4);

function createInitialKeyTableV83(nameSeed, length) {
  const k = Buffer.alloc(length);
  let seedIndex = 0, incDirection = 1;
  for (let i = 0; i < length; i++) {
    k[i] = nameSeed.charCodeAt(seedIndex);
    seedIndex += incDirection;
    if (seedIndex === nameSeed.length - 1 || seedIndex === 0) incDirection = -incDirection;
  }
  k[length - 1] = 0;
  return k;
}

function generateCryptoKeyV83(fileName) {
  const nameSeed = `${fileName.toLowerCase()}0803`;
  const table = createInitialKeyTableV83(nameSeed, 0x40);
  chacha20Crypt(table.subarray(0, 0x3F), CHACHA_KEY_V8, CHACHA_IV_V8);
  const metroHash = metroHashUnkCustomV9_1(table, 0x3F, 0);
  let seed = metroHash.readUInt32LE(0) ^ metroHash.readUInt32LE(4) ^ metroHash.readUInt32LE(8) ^ metroHash.readUInt32LE(12);
  // C# mutates the table IN PLACE via a uint view — write back!
  for (let i = 0; i < 14; i++) {
    const nv = u32(table.readUInt32LE(i * 4) ^ seed);
    table.writeUInt32LE(nv, i * 4);
    seed = nv;
  }
  seed = table[52];
  for (let i = 56; i < 63; i++) {
    table[i] ^= seed;
    seed = table[i];
  }
  const metroHash2 = metroHashUnkCustomV9_1(table, 0x3F, 0);
  return u32(metroHash2.readUInt32LE(0) ^ metroHash2.readUInt32LE(4) ^ metroHash2.readUInt32LE(8) ^ metroHash2.readUInt32LE(12));
}

// ---------- RotateCrypt (C# CakeCryptor.RotateCrypt) ----------
function ror8(val, n) { n = ((n % 8) + 8) % 8; return ((val >>> n) | (val << (8 - n))) & 0xFF; }
function rol8(val, n) { n = ((n % 8) + 8) % 8; return ((val << n) | (val >>> (8 - n))) & 0xFF; }
function rotateCrypt(data, key) {
  const keyBytes = Buffer.alloc(4);
  keyBytes.writeUInt32LE(key >>> 0, 0);
  for (let i = 0; i < data.length; i++) {
    const rotated = ror8(data[i], (i - 1) ^ 5);
    data[i] = rol8((rotated ^ (i + keyBytes[(i + 1) % 4] - 1)) & 0xFF, i + 1);
  }
}

// ---------- CAK open (C# CakeRegistryFile.OpenInternal + ReadSections) ----------
function openCake(path) {
  const fd = fs.openSync(path, 'r');
  const fileSize = fs.fstatSync(fd).size;
  const readAt = (off, len) => {
    const b = Buffer.alloc(len);
    fs.readSync(fd, b, 0, len, off);
    return b;
  };
  const head = readAt(0, 8);
  if (head.toString('ascii', 0, 4) !== 'FDIR') throw new Error('bad signature: ' + head.toString('ascii', 0, 4));
  const version = head.readUInt16LE(4);
  const major = version & 0xFF, minor = version >> 8;
  const flags = head.readUInt16LE(6);
  console.log(`FDIR v${major}.${minor} flags=0x${flags.toString(16)} size=${fileSize}`);
  if (!(major === 8 && minor === 3)) throw new Error(`this script is v8.3-only, got v${major}.${minor}`);
  const type = flags & 0x3FFF;
  const headerEncrypted = ((flags >> 14) & 1) === 1;
  const fileDataEncrypted = (flags >> 15) === 1;
  console.log(`type=${type} headerEncrypted=${headerEncrypted} fileDataEncrypted=${fileDataEncrypted}`);
  const fileName = path.split('/').pop();
  const mainKey = generateCryptoKeyV83(fileName);
  console.log(`mainCryptoKey=0x${mainKey.toString(16).padStart(8, '0')}`);

  const hdr = readAt(0, 0x58);
  if (headerEncrypted) rotateCrypt(hdr.subarray(8, 0x58), mainKey);
  const fileCount = hdr.readUInt32LE(8);
  const dirCount = hdr.readUInt32LE(12);
  const sections = [];
  for (let i = 0; i < 5; i++) {
    sections.push({
      size: hdr.readUInt32LE(16 + i * 12),
      crc: hdr.readUInt32LE(20 + i * 12),
      offset: hdr.readUInt32LE(24 + i * 12),
    });
  }
  const pad1 = hdr.readUInt32LE(76), pad2 = hdr.readUInt32LE(80);
  const totalTocSize = hdr.readUInt32LE(84);
  console.log(`files=${fileCount} dirs=${dirCount} pad1=${pad1} pad2=${pad2} totalTocSize=${totalTocSize} (0x${totalTocSize.toString(16)})`);
  const secNames = ['dirLookup', 'fileLookup', 'fileInfo', 'dirInfo', 'stringTable'];
  sections.forEach((s, i) => console.log(`  section[${i}] ${secNames[i]}: size=${s.size} crc=0x${s.crc.toString(16).padStart(8, '0')} offset=${s.offset} (0x${s.offset.toString(16)})`));

  // Decrypt + CRC-check each section
  const secData = sections.map((s, i) => {
    const d = readAt(s.offset, s.size);
    if (headerEncrypted) {
      rotateCrypt(d, mainKey);
      const crc = crc32cHash(d);
      const ok = crc === s.crc;
      console.log(`  section[${i}] ${secNames[i]}: crc32c=0x${crc.toString(16).padStart(8, '0')} expected=0x${s.crc.toString(16).padStart(8, '0')} ${ok ? 'OK' : 'MISMATCH'}`);
      if (!ok) throw new Error(`section ${secNames[i]} checksum mismatch — wrong key?`);
    }
    return d;
  });

  // Parse lookups (12 bytes: hash u64, bitflags u32) — only needed for hash search; skip storing
  // Parse file entries (v8.3: 32 bytes)
  const fileEntries = [];
  {
    const b = secData[2];
    for (let i = 0; i < fileCount; i++) {
      const o = i * 32;
      fileEntries.push({
        stringOffset: b.readUInt32LE(o),
        parentDirIndex: b.readUInt32LE(o + 4),
        crc: b.readUInt32LE(o + 8),
        compressedSize: b.readUInt32LE(o + 12),
        dataOffset: b.readBigUInt64LE(o + 16),
        resourceType: b.readUInt32LE(o + 24),
        expandedSize: b.readUInt32LE(o + 28),
      });
    }
  }
  // Parse dir entries (20 bytes fixed + indices)
  const dirEntries = [];
  {
    const b = secData[3];
    let p = 0;
    for (let i = 0; i < dirCount; i++) {
      const hash = b.readBigUInt64LE(p);
      const pathStringOffset = b.readUInt32LE(p + 8);
      const subCount = b.readUInt16LE(p + 12);
      const fileCount2 = b.readUInt16LE(p + 16);
      p += 20;
      const subs = [], files = [];
      for (let j = 0; j < subCount; j++) { subs.push(b.readUInt32LE(p)); p += 4; }
      for (let j = 0; j < fileCount2; j++) { files.push(b.readUInt32LE(p)); p += 4; }
      dirEntries.push({ hash, pathStringOffset, subs, files });
    }
  }
  // Parse string table (scrambled strings)
  const strings = new Map();
  {
    const b = secData[4];
    let p = 0;
    while (p < b.length) {
      const strOffset = p;
      const key = p >>> 0; // position BEFORE reading the length byte
      const strLen = b[p++];
      const bytes = Buffer.from(b.subarray(p, p + strLen + 1));
      p += strLen + 1;
      const body = bytes.subarray(0, bytes.length - 1);
      if (headerEncrypted) rotateCrypt(body, key);
      strings.set(strOffset, body.toString('ascii'));
    }
  }
  fs.closeSync(fd);
  return { fileCount, dirCount, totalTocSize, sections, fileEntries, dirEntries, strings, mainKey, fileDataEncrypted };
}

function main() {
  const cakPath = process.argv[2];
  const outPath = process.argv[3];
  const cake = openCake(cakPath);
  const paths = cake.fileEntries.map((e, i) => {
    const dir = cake.dirEntries[e.parentDirIndex];
    const dirName = dir ? (cake.strings.get(dir.pathStringOffset) || '') : '';
    const fileName = cake.strings.get(e.stringOffset) || '';
    const full = dirName ? `${dirName}/${fileName}` : fileName;
    return {
      i, path: full,
      comp: e.compressedSize, exp: e.expandedSize,
      dataOffset: e.dataOffset.toString(),
      resType: '0x' + e.resourceType.toString(16).padStart(8, '0'),
      crc: '0x' + e.crc.toString(16).padStart(8, '0'),
    };
  });
  // Top-level directory histogram
  const top = {};
  for (const p of paths) {
    const t = p.path.split('/')[0] || '(root)';
    top[t] = (top[t] || 0) + 1;
  }
  console.log('\nTop-level dirs:');
  for (const [k, v] of Object.entries(top).sort((a, b) => b[1] - a[1])) console.log(`  ${k}: ${v}`);
  const roster = paths.filter((p) => /roster/i.test(p.path));
  const chars = paths.filter((p) => /^characters\//i.test(p.path));
  const arena = paths.filter((p) => /arena|ring|stage/i.test(p.path));
  console.log(`\nroster-ish paths: ${roster.length}, characters/: ${chars.length}, arena/ring/stage-ish: ${arena.length}`);
  console.log('\nFirst 30 paths:');
  paths.slice(0, 30).forEach((p) => console.log(`  ${p.path} (comp=${p.comp} exp=${p.exp} ${p.resType})`));
  if (outPath) {
    fs.writeFileSync(outPath, JSON.stringify({ cak: cakPath, fileCount: cake.fileCount, dirCount: cake.dirCount, mainKey: '0x' + cake.mainKey.toString(16), fileDataEncrypted: cake.fileDataEncrypted, paths }, null, 1));
    console.log(`\nFull listing (${paths.length} files) -> ${outPath}`);
  }
}

main();
