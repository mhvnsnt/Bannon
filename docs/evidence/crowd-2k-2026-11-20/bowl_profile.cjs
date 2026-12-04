// Sample seating-surface meshes: radial profile r=sqrt(x^2+z^2) vs y, binned.
// Identifies the bowl's tier slope so crowd seats can sit ON the bowl surface.
const fs = require('fs');
const file = process.argv[2];
const namePat = process.argv[3] || '';
const buf = fs.readFileSync(file);
const dv = new DataView(buf.buffer, buf.byteOffset, buf.byteLength);
const jsonLen = dv.getUint32(12, true);
const json = JSON.parse(buf.toString('utf8', 20, 20 + jsonLen));
const binOff = 20 + jsonLen + 8;
const nodes = json.nodes || [];
const meshNode = {};
nodes.forEach((n, i) => { if (n.mesh !== undefined) meshNode[n.mesh] = n.name || ''; });
const accessors = json.accessors, bufferViews = json.bufferViews;
function readPositions(accIdx) {
  const acc = accessors[accIdx];
  const bv = bufferViews[acc.bufferView];
  const base = binOff + (bv.byteOffset || 0) + (acc.byteOffset || 0);
  const stride = bv.byteStride || 12;
  const out = [];
  for (let i = 0; i < acc.count; i++) {
    const o = base + i * stride;
    out.push([dv.getFloat32(o, true), dv.getFloat32(o + 4, true), dv.getFloat32(o + 8, true)]);
  }
  return out;
}
// bins: r in 2-unit steps; record min/max y per bin, and count
const bins = new Map();
let total = 0;
(json.meshes || []).forEach((m, mi) => {
  const nm = meshNode[mi] || '';
  if (namePat && !nm.includes(namePat)) return;
  (m.primitives || []).forEach(p => {
    const pts = readPositions(p.attributes.POSITION);
    for (const [x, y, z] of pts) {
      const r = Math.hypot(x, z);
      const b = Math.floor(r / 2) * 2;
      let e = bins.get(b);
      if (!e) { e = { n: 0, ymin: 1e9, ymax: -1e9, ysum: 0 }; bins.set(b, e); }
      e.n++; e.ymin = Math.min(e.ymin, y); e.ymax = Math.max(e.ymax, y); e.ysum += y;
      total++;
    }
  });
});
console.log('file:', file, 'pattern:', namePat || '(all)', 'verts sampled:', total);
const keys = [...bins.keys()].sort((a, b) => a - b);
for (const k of keys) {
  const e = bins.get(k);
  console.log(`r ${String(k).padStart(3)}-${String(k+2).padStart(3)} n=${String(e.n).padStart(6)} ymean=${(e.ysum/e.n).toFixed(2)} ymin=${e.ymin.toFixed(2)} ymax=${e.ymax.toFixed(2)}`);
}
