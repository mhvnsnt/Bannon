#!/usr/bin/env node
/* ik_parity.cjs — proves the web build's JS IK mirror (assets/vendor/bannon_fabrik.js)
 * and the native C++ IK (bannon_ik.h) give the SAME numbers.
 *
 *   node tools/harness/ik_parity.cjs --bin <native build>/test_industry_pull
 *
 * Runs the two TRACE scenarios test_industry_pull.cpp prints (two-bone known answer
 * + FABRIK 3-segment chain) through the JS mirror and compares field by field
 * (float vs double: tolerance 2e-3 relative-or-absolute, same as lift_model_parity).
 * Exit 0 = parity, 1 = mismatch. Without --bin it runs the JS side only (JS-ONLY).
 */
const { execFileSync } = require('child_process');
const path = require('path');
const { solveTwoBone, solveFabrik } = require(path.join(__dirname, '..', '..', 'assets', 'vendor', 'bannon_fabrik.js'));

const arg = (n, d) => { const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i + 1] ? process.argv[i + 1] : d; };
const close = (a, b) => { const x = +a, y = +b; if (!isFinite(x) || !isFinite(y)) return String(a) === String(b); return Math.abs(x - y) <= 2e-3 * Math.max(1, Math.abs(x), Math.abs(y)); };
const closeVec = (a, b) => a.length === b.length && a.every((v, i) => close(v, b[i]));

const js = {};
{
  const r = solveTwoBone([0, 0, 0], [0, -1, 0], [0, -2, 0], [1, -1, 0], [0, 0, 1]);
  js.twobone = { mid: r.mid, end: r.end, reached: r.reached ? 1 : 0 };
}
{
  const pts = [[0, 0, 0], [0, -1, 0], [0, -2, 0], [0, -3, 0]];
  const f = solveFabrik(pts, [1, 1, 1], [1.5, 1, 0], [0, 0, 1], 20, 1e-3);
  js.fabrik = { iters: f.iters, err: f.endErr, p1: pts[1], p2: pts[2], end: pts[3] };
}

const report = { scenarios: {}, mismatches: [] };
const bin = arg('bin', null);
let native = {};
if (bin) {
  const out = execFileSync(bin, ['--trace']).toString();
  for (const line of out.split('\n')) {
    const m = line.match(/^TRACE (\S+) (.*)$/);
    if (!m) continue;
    const o = {};
    for (const kv of m[2].split(' ')) { const [k, v] = kv.split('='); o[k] = v; }
    native[m[1]] = o;
  }
}
const parseVec = (s) => String(s).split(',').map(Number);
if (native.twobone) {
  const n = native.twobone, j = js.twobone;
  if (!closeVec(j.mid, parseVec(n.mid))) report.mismatches.push('twobone.mid js=' + j.mid + ' native=' + n.mid);
  if (!closeVec(j.end, parseVec(n.end))) report.mismatches.push('twobone.end js=' + j.end + ' native=' + n.end);
  if (String(j.reached) !== String(n.reached)) report.mismatches.push('twobone.reached js=' + j.reached + ' native=' + n.reached);
}
if (native.fabrik) {
  const n = native.fabrik, j = js.fabrik;
  if (String(j.iters) !== String(n.iters)) report.mismatches.push('fabrik.iters js=' + j.iters + ' native=' + n.iters);
  if (!close(j.err, n.err)) report.mismatches.push('fabrik.err js=' + j.err + ' native=' + n.err);
  if (!closeVec(j.p1, parseVec(n.p1))) report.mismatches.push('fabrik.p1 js=' + j.p1 + ' native=' + n.p1);
  if (!closeVec(j.p2, parseVec(n.p2))) report.mismatches.push('fabrik.p2 js=' + j.p2 + ' native=' + n.p2);
  if (!closeVec(j.end, parseVec(n.end))) report.mismatches.push('fabrik.end js=' + j.end + ' native=' + n.end);
}
for (const id of Object.keys(js)) report.scenarios[id] = { js: js[id], native: native[id] || null };
report.verdict = (bin && report.mismatches.length === 0) ? 'PARITY' : (bin ? 'MISMATCH' : 'JS-ONLY (no --bin)');
console.log(JSON.stringify(report, null, 1));
process.exit(report.verdict === 'PARITY' ? 0 : 1);
