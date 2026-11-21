'use strict';
// Catalog every .adefs file in the extracted 2K26 subsets using Aurora's
// adefs-payload parser. zlib payloads decode in-process; Oodle payloads go
// through AuroraCakHelper.exe under Wine (same Z: path pattern as
// cak-extract-plan.js). Output: compact JSON with state names + clip names.
// Usage: node adefs-catalog.js <root-dir> <out.json> [--zlib-only]
const fs = require('node:fs');
const path = require('node:path');
const cp = require('node:child_process');
const os = require('node:os');
const TOOLS = '/data/2k/tools/animation-toolchain-src/animation-toolchain/animation/tools';
const zlibContainer = require(path.join(TOOLS, 'adefs-container'));
const { parsePayload } = require(path.join(TOOLS, 'adefs-payload'));

const HELPER_WIN = 'Z:\\data\\2k\\tools\\cak-helper-bin\\AuroraCakHelper.exe';
const OODLE_LINUX = '/data/2k/tools/cak-helper-bin/oo2core_9_win64.dll';
const toWin = (p) => 'Z:' + p.replace(/\//g, '\\');

function walk(dir, out) {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) walk(p, out);
    else if (e.isFile() && e.name.endsWith('.adefs')) out.push(p);
  }
  return out;
}

function decodeOodle(raw, sizes) {
  const workRoot = fs.mkdtempSync(path.join(os.tmpdir(), 'adefs-'));
  try {
    const archivePath = path.join(workRoot, 'wrapped.adefs');
    fs.writeFileSync(archivePath, raw);
    const req = {
      archivePath: toWin(archivePath), oodlePath: toWin(OODLE_LINUX),
      outputRoot: toWin(workRoot), archiveKey: 0, overwrite: false,
      entries: [{ id: 0, offset: 24, storedSize: sizes.compressedBytes,
        expandedSize: sizes.expandedBytes, compressed: true, protected: false,
        relativePath: 'payload.bin' }],
    };
    const reqPath = path.join(workRoot, 'request.json');
    fs.writeFileSync(reqPath, JSON.stringify(req));
    const env = { ...process.env, WINEDEBUG: '-all', WINEPREFIX: '/home/ubuntu/.wine' };
    const res = cp.spawnSync('wine', [HELPER_WIN, toWin(reqPath)],
      { encoding: 'utf8', timeout: 120000, maxBuffer: 4 * 1024 * 1024, env });
    if (res.error) throw new Error(`wine spawn failed: ${res.error.message}`);
    if (res.status !== 0) throw new Error(`helper exit ${res.status}: ${(res.stderr || res.stdout || '').slice(0, 500)}`);
    let report;
    try { report = JSON.parse(res.stdout); } catch { throw new Error(`helper bad JSON: ${res.stdout.slice(0, 300)}`); }
    if (report.results?.length !== 1 || !report.results[0].Ok) throw new Error('helper decode not verified');
    const payload = fs.readFileSync(path.join(workRoot, 'payload.bin'));
    if (payload.length !== sizes.expandedBytes) throw new Error('payload length mismatch');
    return payload;
  } finally {
    fs.rmSync(workRoot, { recursive: true, force: true });
  }
}

const root = process.argv[2];
const outFile = process.argv[3];
const zlibOnly = process.argv.includes('--zlib-only');
const files = walk(root, []).sort();
const catalog = { root, generatedAt: new Date().toISOString(), files: [], errors: [] };
let nZlib = 0, nOodle = 0, nSkipped = 0;
for (const file of files) {
  const rel = path.relative(root, file);
  try {
    const raw = fs.readFileSync(file);
    if (raw.length < 24 || raw.toString('ascii', 0, 4) !== '_rev' || raw.readUInt32LE(4) !== 6) {
      throw new Error('bad adefs wrapper');
    }
    const sizes = { compressedBytes: raw.readUInt32LE(12), expandedBytes: raw.readUInt32LE(20) };
    let payload, codec;
    if (raw[24] === 0x78) { codec = 'zlib'; nZlib++; payload = zlibContainer.decode(raw).payload; }
    else if (zlibOnly) { nSkipped++; catalog.files.push({ file: rel, codec: 'oodle', skipped: true }); continue; }
    else { codec = 'oodle'; nOodle++; payload = decodeOodle(raw, sizes); }
    const model = parsePayload(payload);
    catalog.files.push({
      file: rel, codec, containerBytes: raw.length, payloadBytes: payload.length,
      argumentCount: model.arguments.length,
      arguments: model.arguments.filter((a) => a.type === 4).map((a) => ({ guid: a.guid, value: a.value })),
      definitions: model.definitions.map((d) => ({
        states: d.states.map((s) => ({
          name: s.fields['3746237326'] ?? null,
          clips: [s.node['3196319741'] ?? null, s.node['2654933132'] ?? null],
          nodeU64: s.node['3746237326'] ?? null,
          nodeEndFrame: s.node['2027243719'] ?? null,
          syncGlobal: s.syncGlobal,
          events: s.events.length,
        })),
      })),
      strings: model.strings.map((s) => s.value),
    });
  } catch (error) {
    catalog.errors.push({ file: rel, error: error.message });
  }
}
catalog.fileCount = catalog.files.length;
catalog.zlib = nZlib; catalog.oodle = nOodle; catalog.skipped = nSkipped;
fs.writeFileSync(outFile, JSON.stringify(catalog));
console.log(JSON.stringify({ files: catalog.fileCount, zlib: nZlib, oodle: nOodle,
  skipped: nSkipped, errors: catalog.errors.length, bytes: fs.statSync(outFile).size }, null, 1));
if (catalog.errors.length) console.log('ERRORS:', JSON.stringify(catalog.errors.slice(0, 10), null, 1));
