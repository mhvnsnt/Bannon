#!/usr/bin/env node
/* lift_model_parity.cjs — proves the web build's BANNON_LIFTPHYS model and the native C++ lift model
 * (bannon_solvers.h / bannon_grapple.h / bannon_weapon.h) give the SAME numbers.
 *
 *   node tools/harness/lift_model_parity.cjs --bin <native build>/test_combat
 *
 * 1. Extracts the model from BANNON_v150.html (between the BANNON_LIFTPHYS_MODEL markers) and checks the
 *    BANNON_v150.src.html copy is byte-identical.
 * 2. Runs the six scenarios test_combat.cpp traces (clean / struggle / stall / crash / collapse / dropped)
 *    plus one botchRelease, at the native fixed step 1/120.
 * 3. Runs `test_combat --trace` and compares field by field (float vs double: tolerance 2e-3 relative-or-absolute;
 *    the failure TIME may land up to 2 fixed steps apart, because float and double cross a threshold a step apart).
 * Exit 0 = parity, 1 = mismatch.
 */
const fs = require('fs'), path = require('path'), { execFileSync } = require('child_process');
const ROOT = path.dirname(path.dirname(__dirname));
const arg = (n, d) => { const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i + 1] ? process.argv[i + 1] : d; };
const B = '// == BANNON_LIFTPHYS_MODEL_BEGIN ==', E = '// == BANNON_LIFTPHYS_MODEL_END ==';
function block(file){ const s = fs.readFileSync(path.join(ROOT, file), 'utf8'); const i = s.indexOf(B), j = s.indexOf(E); if (i < 0 || j < 0) throw new Error('model markers missing in ' + file); return s.slice(i, j + E.length); }
const live = block('BANNON_v150.html'), src = block('BANNON_v150.src.html');
const same = live === src;
const M = new Function(live + '\nreturn LIFTPHYS_MODEL;')();
const sr = (mA, mV, str) => mA * (0.55 + 0.9 * str) / mV;
const SC = [ ['clean',110,80,0.8,1.0,0.2,0.0,2.5], ['struggle',100,125,0.6,1.0,0.2,0.0,4.0], ['stall',90,180,0.6,1.0,0.5,0.0,4.0],
             ['crash',120,110,0.75,1.0,1.0,0.0,4.0], ['collapse',100,100,0.6,0.4,0.0,0.2,5.0], ['dropped',100,120,0.6,1.0,0.1,0.2,5.0] ];
const js = {};
for (const [id, mA, mV, str, st, res, mf, secs] of SC){
  const inp = { massA:mA, massV:mV, strengthRatio:sr(mA,mV,str), stam01:st, resist01:res, liftDur:0.7 };
  const m = { MA:0, MR:1 - mf, MF:mf }, s = M.sim(); const n = Math.round(secs / M.K.DT);
  for (let i = 0; i < n; i++){ if (!M.step(s, m, inp, M.K.DT)) break; }
  js[id] = { outcome:M.NAMES[s.outcome], t:s.t, h:s.h, maxL:s.maxL, maxTeeter:s.maxTeeter, MF:m.MF, th:s.th, ph:s.ph };
}
const b = M.botchRelease(M.BOTCH.CRASH, 1, 0.1, 0.8, 0.02, 0.1, 1, 1.4);
js.botch_crash = { vel:b.victimVel.join(','), knock:b.lifterKnock, dir:b.lifterDir, vdmg:b.victimDmg, ldmg:b.lifterDmg, stam:b.staminaCost };
const bin = arg('bin', null);
const report = { srcCopyIdentical: same, scenarios: {}, mismatches: [] };
let native = {};
if (bin){
  const out = execFileSync(bin, ['--trace']).toString();
  for (const line of out.split('\n')){ const m = line.match(/^TRACE (\S+) (.*)$/); if (!m) continue; const o = {}; for (const kv of m[2].split(' ')){ const [k, v] = kv.split('='); o[k] = v; } native[m[1]] = o; }
}
const close = (a, b) => { const x = +a, y = +b; if (!isFinite(x) || !isFinite(y)) return String(a) === String(b); return Math.abs(x - y) <= 2e-3 * Math.max(1, Math.abs(x), Math.abs(y)); };
for (const id of Object.keys(js)){
  const j = js[id], n = native[id] || null; const row = { js:{}, native:n };
  for (const k of Object.keys(j)){
    const jv = typeof j[k] === 'number' ? +j[k].toFixed(4) : j[k]; row.js[k] = jv;
    if (n){
      if (k === 'vel'){ const a = String(j[k]).split(',').map(Number), c = n[k].split(',').map(Number); if (!a.every((v, i) => close(v, c[i]))) report.mismatches.push(id + '.' + k); }
      else if (k === 't' ? Math.abs(jv - +n[k]) > 2 * M.K.DT + 1e-6 : !close(jv, n[k])) report.mismatches.push(id + '.' + k + ' js=' + jv + ' native=' + n[k]);
    }
  }
  report.scenarios[id] = row;
}
report.verdict = (same && bin && report.mismatches.length === 0) ? 'PARITY' : (bin ? 'MISMATCH' : 'JS-ONLY (no --bin)');
console.log(JSON.stringify(report, null, 1));
process.exit(report.verdict === 'PARITY' ? 0 : 1);
