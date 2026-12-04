#!/usr/bin/env node
/* fix_skin_complete.cjs — EVERY PRIMITIVE OF A SKINNED MESH MUST CARRY JOINTS_0 + WEIGHTS_0.
 *
 *   node tools/model_diag/fix_skin_complete.cjs <in.glb> [out.glb]     repair (default: in place)
 *   node tools/model_diag/fix_skin_complete.cjs --sweep <dir> [--apply]   classify (and repair) every .glb
 *
 * THE DEFECT (PR #264 named the class "A7 SKIN COMPLETE"): a mesh whose node has a skin, where one of its
 * primitives has no JOINTS_0/WEIGHTS_0. The glTF 2.0 spec requires them on every primitive of a skinned
 * mesh. three.js r128's GLTFLoader builds a SkinnedMesh for every primitive and reads
 * `geometry.attributes.skinWeight.normalized` — undefined.normalized — so the WHOLE FILE fails to load.
 * MEASURED 2026-11-22: assets/reference/wwe2k26/glb/arena/ring_mat.glb carries a second primitive
 * (GI_Mat: POSITION/NORMAL/TEXCOORD_0 only) and every match logged "[RING_2K] essential GLB missing:
 * ring_mat — staying procedural". The real 2K26 ring kit never appeared; the procedural ring did.
 *
 * THE REPAIR: give each weightless primitive the skin weights of the NEAREST vertex of a complete primitive
 * on the same skin (Blender Data Transfer, nearest vertex) — clothing then follows the body it sits on, and
 * an overlay layer (ring_mat's GI_Mat) follows the mat it overlays. With no donor it binds to the skin's root
 * joint. New accessors are appended to the BIN chunk; nothing existing is moved or rewritten, so every
 * other primitive's bytes are untouched. Re-read after writing: every skinned primitive must be complete.
 */
'use strict';
const fs = require('fs'), path = require('path');
function readGlb(file){
  const buf = fs.readFileSync(file);
  if (buf.readUInt32LE(0) !== 0x46546c67) throw new Error('not a GLB');
  let off = 12, json = null, bin = null;
  while (off < buf.length){ const len = buf.readUInt32LE(off), type = buf.readUInt32LE(off + 4); const c = buf.subarray(off + 8, off + 8 + len);
    if (type === 0x4e4f534a) json = JSON.parse(c.toString('utf8')); else if (type === 0x004e4942) bin = Buffer.from(c); off += 8 + len; }
  return { json, bin };
}
function writeGlb(file, json, bin){
  let js = Buffer.from(JSON.stringify(json), 'utf8'); js = Buffer.concat([js, Buffer.alloc((4 - js.length % 4) % 4, 0x20)]);
  const bpad = bin ? (4 - bin.length % 4) % 4 : 0;
  const total = 12 + 8 + js.length + (bin ? 8 + bin.length + bpad : 0);
  const h = Buffer.alloc(12); h.writeUInt32LE(0x46546c67, 0); h.writeUInt32LE(2, 4); h.writeUInt32LE(total, 8);
  const jh = Buffer.alloc(8); jh.writeUInt32LE(js.length, 0); jh.writeUInt32LE(0x4e4f534a, 4);
  const parts = [h, jh, js];
  if (bin){ const bh = Buffer.alloc(8); bh.writeUInt32LE(bin.length + bpad, 0); bh.writeUInt32LE(0x004e4942, 4); parts.push(bh, bin, Buffer.alloc(bpad, 0)); }
  fs.writeFileSync(file, Buffer.concat(parts));
}
function incomplete(G){
  const out = [];
  (G.nodes || []).forEach((n, ni) => {
    if (n.mesh === undefined || n.skin === undefined) return;
    const m = G.meshes[n.mesh];
    m.primitives.forEach((p, pi) => { if (!p.attributes.JOINTS_0 || !p.attributes.WEIGHTS_0) out.push({ node: ni, mesh: n.mesh, prim: pi, name: m.name, skin: n.skin }); });
  });
  // a mesh can be referenced by several nodes; repair each primitive once
  const seen = new Set(); return out.filter(x => { const k = x.mesh + ':' + x.prim; if (seen.has(k)) return false; seen.add(k); return true; });
}
function classify(file){
  let g; try { g = readGlb(file); } catch (e) { return { file, verdict: 'UNREADABLE', why: e.message }; }
  const G = g.json;
  if ((G.extensionsUsed || []).some(e => /meshopt|draco/i.test(e))) return { file, verdict: 'COMPRESSED' };
  if (!G.skins || !G.skins.length) return { file, verdict: 'NO_SKIN' };
  const bad = incomplete(G);
  return bad.length ? { file, verdict: 'INCOMPLETE', bad, g } : { file, verdict: 'COMPLETE' };
}
// ── accessor reading (float or normalized/unnormalized integer) ──────────────────────────────
function readAcc(G, bin, i){
  const a = G.accessors[i], bv = G.bufferViews[a.bufferView];
  const n = { SCALAR: 1, VEC2: 2, VEC3: 3, VEC4: 4 }[a.type];
  if (!bv) return { n, count: a.count, data: new Float64Array(a.count * n) };
  if ((bv.buffer || 0) !== 0) throw new Error('accessor ' + i + ' lives in buffer ' + bv.buffer + ', not the GLB BIN chunk');
  const sz = { 5126: 4, 5125: 4, 5123: 2, 5122: 2, 5121: 1, 5120: 1 }[a.componentType];
  const stride = bv.byteStride || n * sz, base = (bv.byteOffset || 0) + (a.byteOffset || 0);
  const rd = { 5126: o => bin.readFloatLE(o), 5125: o => bin.readUInt32LE(o), 5123: o => bin.readUInt16LE(o), 5122: o => bin.readInt16LE(o), 5121: o => bin.readUInt8(o), 5120: o => bin.readInt8(o) }[a.componentType];
  const den = a.normalized ? { 5123: 65535, 5122: 32767, 5121: 255, 5120: 127 }[a.componentType] || 1 : 1;
  const out = new Float64Array(a.count * n);
  for (let k = 0; k < a.count; k++) for (let c = 0; c < n; c++) out[k * n + c] = rd(base + k * stride + c * sz) / den;
  return { n, count: a.count, data: out };
}
const isIdentity = nd => !nd.matrix && !nd.rotation && !nd.scale && !(nd.translation && nd.translation.some(v => Math.abs(v) > 1e-6));
function repair(file, out){
  const c = classify(file); if (c.verdict !== 'INCOMPLETE'){ delete c.g; return c; }
  const { json: G } = c.g; let bin = c.g.bin || Buffer.alloc(0);
  const chunks = [bin]; let len = bin.length;
  const pushView = (buf) => { const pad = (4 - len % 4) % 4; if (pad){ chunks.push(Buffer.alloc(pad)); len += pad; }
    G.bufferViews.push({ buffer: 0, byteOffset: len, byteLength: buf.length }); chunks.push(buf); len += buf.length; return G.bufferViews.length - 1; };
  const how = [];
  for (const b of c.bad){
    const p = G.meshes[b.mesh].primitives[b.prim];
    const P = readAcc(G, bin, p.attributes.POSITION);
    // DONORS: every COMPLETE primitive bound to the same skin, in the same (identity) mesh frame.
    const donors = [];
    (G.nodes || []).forEach(nd => { if (nd.skin !== b.skin || nd.mesh === undefined || !isIdentity(nd)) return;
      G.meshes[nd.mesh].primitives.forEach(q => { if (q.attributes.JOINTS_0 !== undefined && q.attributes.WEIGHTS_0 !== undefined)
        donors.push({ P: readAcc(G, bin, q.attributes.POSITION), J: readAcc(G, bin, q.attributes.JOINTS_0), W: readAcc(G, bin, q.attributes.WEIGHTS_0) }); }); });
    const selfOk = isIdentity(G.nodes[b.node]);
    const J = Buffer.alloc(P.count * 8, 0), Wt = Buffer.alloc(P.count * 16, 0);
    let maxD = 0, sumD = 0;
    if (donors.length && selfOk){
      // NEAREST DONOR VERTEX — Blender's Data Transfer "nearest vertex", on a uniform hash grid.
      const CELL = 0.05, grid = new Map(), key = (x, y, z) => x + ',' + y + ',' + z;
      donors.forEach((d, di) => { for (let k = 0; k < d.P.count; k++){ const x = Math.floor(d.P.data[k*3]/CELL), y = Math.floor(d.P.data[k*3+1]/CELL), z = Math.floor(d.P.data[k*3+2]/CELL);
        const kk = key(x, y, z); let arr = grid.get(kk); if (!arr) grid.set(kk, arr = []); arr.push(di, k); } });
      for (let i = 0; i < P.count; i++){
        const px = P.data[i*3], py = P.data[i*3+1], pz = P.data[i*3+2];
        const cx = Math.floor(px/CELL), cy = Math.floor(py/CELL), cz = Math.floor(pz/CELL);
        let best = Infinity, bd = -1, bk = -1;
        for (let r = 0; r < 40 && bd < 0; r++){                       // grow the search shell until something is found
          for (let dx = -r; dx <= r; dx++) for (let dy = -r; dy <= r; dy++) for (let dz = -r; dz <= r; dz++){
            if (Math.max(Math.abs(dx), Math.abs(dy), Math.abs(dz)) !== r) continue;
            const arr = grid.get(key(cx+dx, cy+dy, cz+dz)); if (!arr) continue;
            for (let t = 0; t < arr.length; t += 2){ const d = donors[arr[t]], k = arr[t+1];
              const ex = d.P.data[k*3]-px, ey = d.P.data[k*3+1]-py, ez = d.P.data[k*3+2]-pz, dd = ex*ex+ey*ey+ez*ez;
              if (dd < best){ best = dd; bd = arr[t]; bk = k; } } }
          if (bd >= 0){ // one more shell so a closer point just across a cell boundary is not missed
            const r2 = r + 1; for (let dx = -r2; dx <= r2; dx++) for (let dy = -r2; dy <= r2; dy++) for (let dz = -r2; dz <= r2; dz++){
              if (Math.max(Math.abs(dx), Math.abs(dy), Math.abs(dz)) !== r2) continue; const arr = grid.get(key(cx+dx, cy+dy, cz+dz)); if (!arr) continue;
              for (let t = 0; t < arr.length; t += 2){ const d = donors[arr[t]], k = arr[t+1];
                const ex = d.P.data[k*3]-px, ey = d.P.data[k*3+1]-py, ez = d.P.data[k*3+2]-pz, dd = ex*ex+ey*ey+ez*ez;
                if (dd < best){ best = dd; bd = arr[t]; bk = k; } } } }
        }
        if (bd < 0){ J.writeUInt16LE(0, i*8); Wt.writeFloatLE(1, i*16); continue; }
        const d = donors[bd]; let ws = 0;
        for (let c2 = 0; c2 < 4; c2++){ J.writeUInt16LE(Math.round(d.J.data[bk*4+c2]), i*8 + c2*2); const wv = d.W.data[bk*4+c2]; Wt.writeFloatLE(wv, i*16 + c2*4); ws += wv; }
        if (ws > 0 && Math.abs(ws - 1) > 1e-4) for (let c2 = 0; c2 < 4; c2++) Wt.writeFloatLE(Wt.readFloatLE(i*16 + c2*4) / ws, i*16 + c2*4);
        const dist = Math.sqrt(best); maxD = Math.max(maxD, dist); sumD += dist;
      }
      how.push(b.name + '#' + b.prim + ' nearest-vertex from ' + donors.length + ' donor primitive(s), mean ' + (100*sumD/P.count).toFixed(2) + ' cm, max ' + (100*maxD).toFixed(1) + ' cm');
    } else {
      for (let i = 0; i < P.count; i++) Wt.writeFloatLE(1, i*16);  // no donor: the skin's root joint (a static layer)
      how.push(b.name + '#' + b.prim + ' bound to the skin root joint (no donor primitive in the same frame)');
    }
    const jv = pushView(J), wv = pushView(Wt);
    G.accessors.push({ bufferView: jv, componentType: 5123, count: P.count, type: 'VEC4' }); p.attributes.JOINTS_0 = G.accessors.length - 1;
    G.accessors.push({ bufferView: wv, componentType: 5126, count: P.count, type: 'VEC4' }); p.attributes.WEIGHTS_0 = G.accessors.length - 1;
  }
  bin = Buffer.concat(chunks); G.buffers = G.buffers && G.buffers.length ? G.buffers : [{}]; G.buffers[0].byteLength = bin.length;
  G.asset = G.asset || {}; G.asset.extras = Object.assign({}, G.asset.extras, { bannon_skin_complete: 'weightless primitives of skinned meshes given nearest-vertex skin weights by tools/model_diag/fix_skin_complete.cjs' });
  writeGlb(out || file, G, bin);
  const v = classify(out || file); delete v.g;
  return { file, verdict: v.verdict === 'COMPLETE' ? 'REPAIRED' : 'WRITE_FAILED', how };
}
function walk(dir, out){ for (const e of fs.readdirSync(dir, { withFileTypes: true })){ const p = path.join(dir, e.name);
  if (e.isDirectory()) walk(p, out); else if (e.name.toLowerCase().endsWith('.glb')) out.push(p); } return out; }
const a = process.argv.slice(2);
if (!a.length){ console.error('usage: fix_skin_complete.cjs <in.glb> [out.glb] | --sweep <dir> [--apply]'); process.exit(2); }
if (a[0] === '--sweep'){
  const tally = {};
  for (const f of walk(a[1], [])){ let r; try { r = a.includes('--apply') ? repair(f) : classify(f); } catch (e) { r = { file: f, verdict: 'ERROR', why: String(e.message).slice(0, 160) }; } delete r.g;
    tally[r.verdict] = (tally[r.verdict] || 0) + 1;
    if (r.verdict !== 'COMPLETE' && r.verdict !== 'NO_SKIN') console.log(r.verdict.padEnd(12), path.relative(process.cwd(), f), r.bad ? r.bad.map(b => b.name + '#' + b.prim).join(',') : (r.how || []).join(' ; '), r.why || ''); }
  console.log('TALLY', JSON.stringify(tally)); process.exit(0);
}
const r = repair(a[0], a[1]); delete r.g; console.log(JSON.stringify(r)); process.exit(/REPAIRED|COMPLETE|NO_SKIN/.test(r.verdict) ? 0 : 1);
