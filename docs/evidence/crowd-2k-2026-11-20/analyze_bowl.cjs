// Analyze stadium GLB: per-mesh POSITION bounds, to find seating tiers.
const fs = require('fs');
const file = process.argv[2];
const buf = fs.readFileSync(file);
const dv = new DataView(buf.buffer, buf.byteOffset, buf.byteLength);
const magic = dv.getUint32(0, true);
if (magic !== 0x46546C67) { console.error('not glb'); process.exit(1); }
const jsonLen = dv.getUint32(12, true);
const json = JSON.parse(buf.toString('utf8', 20, 20 + jsonLen));
const meshes = json.meshes || [];
const accessors = json.accessors || [];
const nodes = json.nodes || [];
// node name lookup by mesh index
const meshNode = {};
nodes.forEach((n, i) => { if (n.mesh !== undefined) meshNode[n.mesh] = n.name || ('node' + i); });
const rows = [];
meshes.forEach((m, mi) => {
  (m.primitives || []).forEach((p, pi) => {
    const acc = accessors[p.attributes.POSITION];
    if (!acc || !acc.min || !acc.max) return;
    const mn = acc.min, mx = acc.max;
    rows.push({
      mesh: mi, prim: pi, name: meshNode[mi] || (m.name || ''),
      min: mn.map(v => +v.toFixed(2)), max: mx.map(v => +v.toFixed(2)),
      size: [+(mx[0]-mn[0]).toFixed(2), +(mx[1]-mn[1]).toFixed(2), +(mx[2]-mn[2]).toFixed(2)],
      count: acc.count
    });
  });
});
// Sort by min Y (height) — seating tiers rise with Y.
rows.sort((a, b) => a.min[1] - b.min[1]);
console.log('file:', file, 'meshes:', meshes.length, 'prims:', rows.length);
console.log('overall bounds min', JSON.stringify(json.scenes ? '' : ''), '');
// Print compact table: name, y-range, xz-size, count
for (const r of rows) {
  console.log(`${String(r.mesh).padStart(3)}/${r.prim} ${(r.name||'').slice(0,40).padEnd(40)} y[${r.min[1]},${r.max[1]}] x[${r.min[0]},${r.max[0]}] z[${r.min[2]},${r.max[2]}] n=${r.count}`);
}
