#!/usr/bin/env node
/* twist_rest.cjs — how far would a raw-rotation twist driver wring each H_*_tw* helper AT REST?
 *
 *   node tools/model_diag/twist_rest.cjs <file.glb>            # one model
 *   node tools/model_diag/twist_rest.cjs --sweep <dir>         # every .glb under a folder (2K bodies)
 *
 * BANNON_TWIST turns each twist helper by a fraction (tw01 1/3, tw02 2/3, plain _tw 1/2) of the twist its
 * limb child carries about the parent->child axis. The child's BIND rotation is part of that rotation,
 * so any roll it already has at bind is a twist the limb is NOT doing. On the 2K26 template the wrist
 * binds with a 90 deg roll about the forearm (J_Wrist_L [-0.707,0,0,0.707]): a raw reader wrings the
 * forearm helpers 30/60 deg with the arm hanging still. BANNON_TWIST now subtracts the bind rotation
 * (2026-12-06); this tool shows the size of the offset straight from the GLB node TRS, no engine.
 * Reads the GLB JSON chunk only (works on meshopt-compressed files; no decode needed).
 */
const fs = require('fs'), path = require('path');
function measure(f){
  const b = fs.readFileSync(f);
  if (b.readUInt32LE(0) !== 0x46546C67) return { file: f, err: 'not a GLB' };
  const J = JSON.parse(b.slice(20, 20 + b.readUInt32LE(12)).toString());
  const N = J.nodes || [], parent = {};
  N.forEach((n, i) => (n.children || []).forEach(c => { parent[c] = i; }));
  const out = [];
  N.forEach((n, i) => {
    if (!/_tw\d*$/.test(n.name || '')) return;
    const P = parent[i]; if (P == null) return;
    const kid = (N[P].children || []).map(c => N[c]).find(c => c && /^J_/.test(c.name || '') && !/^J_(Cam|Dock|Opponent|FootIK|anim_origin)/.test(c.name));
    if (!kid) return;
    const [x, y, z, w] = kid.rotation || [0, 0, 0, 1];
    let [ax, ay, az] = kid.translation || [0, 0, 0]; const L = Math.hypot(ax, ay, az); if (L < 1e-9) return;
    ax /= L; ay /= L; az /= L;
    const d = ax * x + ay * y + az * z, nn = Math.hypot(ax * d, ay * d, az * d, w) || 1;
    let deg = 2 * Math.acos(Math.min(1, Math.abs(w / nn))) * 57.2958; if (d < 0) deg = -deg;
    const m = (n.name.match(/_tw(\d+)$/) || [])[1]; const k = m ? parseInt(m, 10) : 0;
    const frac = k === 1 ? 1 / 3 : k === 2 ? 2 / 3 : 0.5;
    out.push({ helper: n.name, child: kid.name, bindRollDeg: +deg.toFixed(1), rawDriverWringDeg: +(deg * frac).toFixed(1) });
  });
  return { file: f, helpers: out };
}
const a = process.argv.slice(2);
if (a[0] === '--sweep'){
  const files = []; (function walk(d){ for (const e of fs.readdirSync(d, { withFileTypes: true })){ const p = path.join(d, e.name);
    if (e.isDirectory()) walk(p); else if (/\.glb$/i.test(e.name)) files.push(p); } })(a[1] || '.');
  let withOffset = 0;
  for (const f of files){ try { const r = measure(f); const off = (r.helpers || []).filter(h => Math.abs(h.rawDriverWringDeg) > 5);
    if (off.length){ withOffset++; console.log(f + '  ' + off.map(h => h.helper + ' ' + h.rawDriverWringDeg).join(', ')); } } catch (e) {} }
  console.log(withOffset + ' / ' + files.length + ' GLBs carry a bind roll a raw twist driver would wring');
} else console.log(JSON.stringify(measure(a[0]), null, 1));
