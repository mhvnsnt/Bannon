'use strict';
// WWE 2K22/2K23 (FDIR v8.3) CAK batch extractor — port from Nenkai's Bakery (CakeTool).
// Opens the CAK once, decrypts selected files (v8.3 per-file crypto), writes
// stored/RES!-raw files directly, and stages Oodle-compressed payloads as
// <final>.oodle + a manifest for the mingw oodle_batch.exe tool (one Wine run).
//
// Usage: node cak83_extract.js <bakedfileXX.cak> <filelist.txt> <outdir> <manifest.txt>
//   filelist.txt: one game path per line (e.g. Roster/CharProfileTable.roster.jsfb)

const fs = require('fs');
const path = require('path');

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
function crc32cHash(buf) {
  let crc = 0xFFFFFFFF;
  for (let i = 0; i < buf.length; i++) crc = (crc >>> 8) ^ crcTable[(crc ^ buf[i]) & 0xFF];
  return (crc ^ 0xFFFFFFFF) >>> 0;
}
function crc32cU64(seed, val) {
  let crc = seed >>> 0;
  for (let i = 0; i < 8; i++) {
    const b = Number((val >> BigInt(i * 8)) & 0xFFn);
    crc = (crc >>> 8) ^ crcTable[(crc ^ b) & 0xFF];
  }
  return crc >>> 0;
}

// ---------- ChaCha20 ----------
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

// ---------- MetroHashUnkCustomV9_1 ----------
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

// ---------- v8.3 key generation ----------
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
  for (let i = 0; i < 14; i++) {
    const nv = u32(table.readUInt32LE(i * 4) ^ seed);
    table.writeUInt32LE(nv, i * 4);
    seed = nv;
  }
  seed = table[52];
  for (let i = 56; i < 63; i++) { table[i] ^= seed; seed = table[i]; }
  const metroHash2 = metroHashUnkCustomV9_1(table, 0x3F, 0);
  return u32(metroHash2.readUInt32LE(0) ^ metroHash2.readUInt32LE(4) ^ metroHash2.readUInt32LE(8) ^ metroHash2.readUInt32LE(12));
}

// ---------- byte rotates / RotateCrypt ----------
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

// ---------- v8.3 per-file crypto (C# GetFileManglingKey + CryptFileDataAndCheck) ----------
function getFileManglingKeyV83(mainKey, entry) {
  const toHash = Buffer.alloc(24);
  toHash.writeBigUInt64LE(BigInt(mainKey >>> 0), 0);
  toHash.writeBigUInt64LE(BigInt(entry.compressedSize >>> 0), 8);
  toHash.writeBigUInt64LE(entry.dataOffset, 16);
  let val = 0xCBF29CE484222325n;
  const PRIME = 0x100000001B3n;
  for (let i = 0; i < 24; i++) {
    const sb = toHash[i] >= 128 ? BigInt(toHash[i] - 256) : BigInt(toHash[i]);
    val = u64((u64(sb) ^ val) * PRIME);
  }
  return Number((val & 0xFFFFFFFFn) ^ (val >> 32n)) >>> 0;
}
function cryptFileDataV83(data, fileKey) {
  const kb0 = fileKey & 0xFF, kb1 = (fileKey >>> 8) & 0xFF, kb2 = (fileKey >>> 16) & 0xFF, kb3 = (fileKey >>> 24) & 0xFF;
  const kbs = [kb0, kb1, kb2, kb3];
  for (let i = 0; i < data.length; i++) {
    const v = ror8(data[i], ((i - 1) % 8) ^ 0xD);
    data[i] = rol8((v ^ (((i - 1) + kbs[(i + 1) % 4]) & 0xFF)) & 0xFF, (i + 1) % 8);
  }
}

// ---------- CAK open ----------
function openCake(cakPath) {
  const fd = fs.openSync(cakPath, 'r');
  const readAt = (off, len) => {
    const b = Buffer.alloc(len);
    fs.readSync(fd, b, 0, len, Number(off));
    return b;
  };
  const head = readAt(0, 8);
  if (head.toString('ascii', 0, 4) !== 'FDIR') throw new Error('bad signature');
  const version = head.readUInt16LE(4);
  const major = version & 0xFF, minor = version >> 8;
  const flags = head.readUInt16LE(6);
  if (!(major === 8 && minor === 3)) throw new Error(`v8.3-only, got v${major}.${minor}`);
  const headerEncrypted = ((flags >> 14) & 1) === 1;
  const fileDataEncrypted = (flags >> 15) === 1;
  const fileName = cakPath.split('/').pop();
  const mainKey = generateCryptoKeyV83(fileName);
  const hdr = readAt(0, 0x58);
  if (headerEncrypted) rotateCrypt(hdr.subarray(8, 0x58), mainKey);
  const fileCount = hdr.readUInt32LE(8);
  const dirCount = hdr.readUInt32LE(12);
  const sections = [];
  for (let i = 0; i < 5; i++) {
    sections.push({ size: hdr.readUInt32LE(16 + i * 12), crc: hdr.readUInt32LE(20 + i * 12), offset: hdr.readUInt32LE(24 + i * 12) });
  }
  const secData = sections.map((s) => {
    const d = readAt(s.offset, s.size);
    if (headerEncrypted) {
      rotateCrypt(d, mainKey);
      if (crc32cHash(d) !== s.crc) throw new Error('section checksum mismatch');
    }
    return d;
  });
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
  const dirEntries = [];
  {
    const b = secData[3];
    let p = 0;
    for (let i = 0; i < dirCount; i++) {
      const pathStringOffset = b.readUInt32LE(p + 8);
      const subCount = b.readUInt16LE(p + 12);
      const fileCount2 = b.readUInt16LE(p + 16);
      p += 20 + (subCount + fileCount2) * 4;
      dirEntries.push({ pathStringOffset });
    }
  }
  const strings = new Map();
  {
    const b = secData[4];
    let p = 0;
    while (p < b.length) {
      const strOffset = p;
      const key = p >>> 0;
      const strLen = b[p++];
      const bytes = Buffer.from(b.subarray(p, p + strLen + 1));
      p += strLen + 1;
      const body = bytes.subarray(0, bytes.length - 1);
      if (headerEncrypted) rotateCrypt(body, key);
      strings.set(strOffset, body.toString('ascii'));
    }
  }
  const byPath = new Map();
  fileEntries.forEach((e) => {
    const dir = dirEntries[e.parentDirIndex];
    const dirName = dir ? (strings.get(dir.pathStringOffset) || '') : '';
    const fileName2 = strings.get(e.stringOffset) || '';
    const full = dirName ? `${dirName}/${fileName2}` : fileName2;
    byPath.set(full, e);
  });
  console.log(`open: ${fileCount} files, ${dirCount} dirs, key=0x${mainKey.toString(16)}, fileDataEncrypted=${fileDataEncrypted}`);
  return { fd, readAt, mainKey, fileDataEncrypted, byPath };
}

// ---------- main ----------
function main() {
  const [cakPath, listPath, outDir, manifestPath] = process.argv.slice(2);
  const wanted = fs.readFileSync(listPath, 'utf8').split('\n').map((s) => s.trim()).filter(Boolean);
  console.log(`wanted: ${wanted.length} files`);
  const cake = openCake(cakPath);
  const manifest = [];
  let done = 0, direct = 0, oodle = 0, missing = 0, crcFail = 0, empty = 0;
  const t0 = Date.now();
  for (const gamePath of wanted) {
    const entry = cake.byPath.get(gamePath);
    if (!entry) { missing++; console.log(`  MISSING: ${gamePath}`); continue; }
    const finalPath = path.join(outDir, gamePath);
    fs.mkdirSync(path.dirname(finalPath), { recursive: true });
    if (entry.compressedSize === 0) { fs.writeFileSync(finalPath, Buffer.alloc(0)); empty++; done++; continue; }
    let data = cake.readAt(entry.dataOffset, entry.compressedSize);
    if (cake.fileDataEncrypted) {
      const fileKey = getFileManglingKeyV83(cake.mainKey, entry);
      cryptFileDataV83(data, fileKey);
      if (crc32cHash(data) !== entry.crc) {
        crcFail++;
        console.log(`  CRC FAIL: ${gamePath} (got 0x${crc32cHash(data).toString(16)} want 0x${entry.crc.toString(16)})`);
        continue;
      }
    }
    // RES! resource?
    if (entry.compressedSize >= 4 && data.readUInt32LE(0) === 0x21534552) { // "RES!"
      const resComp = data.readUInt32LE(12);
      const resType = data.readUInt32LE(16);
      const resExp = data.readUInt32LE(20);
      const payload = data.subarray(0x18, 0x18 + resComp);
      if (resType === 0) {
        fs.writeFileSync(finalPath, payload);
        direct++;
      } else if (resType === 0x4C444F4F || resType === 0x214B524B) { // OODL / KRK!
        const stage = finalPath + '.oodle';
        fs.writeFileSync(stage, payload);
        manifest.push(`${stage}\t${finalPath}\t${resExp}`);
        oodle++;
      } else {
        console.log(`  UNKNOWN RES TYPE 0x${resType.toString(16)}: ${gamePath}`);
        crcFail++;
        continue;
      }
    } else if (entry.expandedSize === entry.compressedSize || entry.expandedSize === 0) {
      // Stored (or exp unknown, assume stored)
      fs.writeFileSync(finalPath, data);
      direct++;
    } else {
      const stage = finalPath + '.oodle';
      fs.writeFileSync(stage, data);
      manifest.push(`${stage}\t${finalPath}\t${entry.expandedSize}`);
      oodle++;
    }
    done++;
    if (done % 500 === 0) console.log(`  ...${done}/${wanted.length} (${((Date.now() - t0) / 1000).toFixed(0)}s)`);
  }
  fs.writeFileSync(manifestPath, manifest.join('\n') + (manifest.length ? '\n' : ''));
  console.log(`DONE in ${((Date.now() - t0) / 1000).toFixed(1)}s: extracted=${done} direct=${direct} oodle-staged=${oodle} empty=${empty} missing=${missing} crcfail=${crcFail}`);
  console.log(`manifest: ${manifestPath} (${manifest.length} entries)`);
  fs.closeSync(cake.fd);
}

main();
