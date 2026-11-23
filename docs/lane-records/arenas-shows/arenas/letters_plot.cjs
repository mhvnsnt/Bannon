#!/usr/bin/env node
// letters_plot.cjs — which triangles sit in the letters region (x±24, y 8..12,
// z -40..-33), grouped by mesh, as an ASCII density plot? If some mesh's
// triangles form letter shapes there, it is the letters renderer (probe 8/9
// proved the letters are white geometry at sub00's position, NOT sub00 itself).
// Reads POSITION + index accessors from the GLB BIN chunk; applies node TRS.
const fs = require('fs');
const path = require('path');
const DIR = '/home/hatch/workspace/bannon-2k-arena-web/repo-files/assets/reference/wwe2k19/glb/arenas';
const FILES = ['arstadium00011.glb', 'arentrance00105.glb', 'arceilinglight00007.glb'];
function mat4Identity() { return [1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1]; }
function mat4Mul(a, b) { const o = new Array(16);
  for (let c = 0; c < 4; c++) for (let r = 0; r < 4; r++)
    o[c*4+r] = a[r]*b[c*4] + a[4+r]*b[c*4+1] + a[8+r]*b[c*4+2] + a[12+r]*b[c*4+3];
  return o; }
function mat4FromTRS(t, r, s) {
  const [x,y,z,w] = r || [0,0,0,1]; const [sx,sy,sz] = s || [1,1,1]; const [tx,ty,tz] = t || [0,0,0];
  const m = [1-2*(y*y+z*z), 2*(x*y+z*w), 2*(x*z-y*w), 0, 2*(x*y-z*w), 1-2*(x*x+z*z), 2*(y*z+x*w), 0,
    2*(x*z+y*w), 2*(y*z-x*w), 1-2*(x*x+y*y), 0, 0,0,0,1];
  for (let i = 0; i < 3; i++) { m[i]*=sx; m[4+i]*=sy; m[8+i]*=sz; }
  m[12]=tx; m[13]=ty; m[14]=tz; return m; }
function xform(m, p) { return [m[0]*p[0]+m[4]*p[1]+m[8]*p[2]+m[12], m[1]*p[0]+m[5]*p[1]+m[9]*p[2]+m[13], m[2]*p[0]+m[6]*p[1]+m[10]*p[2]+m[14]]; }

const RX = [-24, 24], RY = [8, 12], RZ = [-40, -33]; // letters region (GLB-local; group drops y by 0.85 at runtime)
for (const f of FILES) {
  const buf = fs.readFileSync(path.join(DIR, f));
  const jsonLen = buf.readUInt32LE(12);
  const json = JSON.parse(buf.toString('utf8', 20, 20 + jsonLen));
  const binOff = 20 + jsonLen + 8;
  const bin = buf.subarray(binOff);
  const nodeLocal = (json.nodes||[]).map(n => n.matrix ? n.matrix.slice() : mat4FromTRS(n.translation, n.rotation, n.scale));
  const childrenOf = new Map();
  (json.nodes||[]).forEach((n, i) => (n.children||[]).forEach(c => { if (!childrenOf.has(i)) childrenOf.set(i, []); childrenOf.get(i).push(c); }));
  const hasParent = new Set();
  childrenOf.forEach(list => list.forEach(c => hasParent.add(c)));
  const nodeWorld = new Array((json.nodes||[]).length).fill(null);
  const stack = (json.nodes||[]).map((_, i) => i).filter(i => !hasParent.has(i)).map(i => [i, mat4Identity()]);
  while (stack.length) { const [i, parent] = stack.pop(); const w = mat4Mul(parent, nodeLocal[i]); nodeWorld[i] = w; (childrenOf.get(i) || []).forEach(c => stack.push([c, w])); }
  function accData(ai) {
    const a = json.accessors[ai];
    const bv = json.bufferViews[a.bufferView];
    const off = (bv.byteOffset || 0) + (a.byteOffset || 0);
    const comp = a.componentType; // 5126 float, 5123 ushort, 5125 uint
    const ncomp = { SCALAR:1, VEC2:2, VEC3:3, VEC4:4 }[a.type];
    const stride = bv.byteStride || (ncomp * (comp === 5126 ? 4 : comp === 5123 ? 2 : 4));
    const out = [];
    for (let i = 0; i < a.count; i++) {
      const row = [];
      for (let k = 0; k < ncomp; k++) {
        const p = off + i * stride + k * (comp === 5126 ? 4 : comp === 5123 ? 2 : 4);
        row.push(comp === 5126 ? bin.readFloatLE(p) : comp === 5123 ? bin.readUInt16LE(p) : bin.readUInt32LE(p));
      }
      out.push(ncomp === 1 ? row[0] : row);
    }
    return out;
  }
  // per-mesh triangle centroids in the region
  const perMesh = new Map();
  (json.nodes||[]).forEach((n, ni) => {
    if (n.mesh == null) return;
    const mesh = json.meshes[n.mesh];
    const w = nodeWorld[ni];
    mesh.primitives.forEach(prim => {
      const pos = accData(prim.attributes.POSITION);
      const idx = prim.indices != null ? accData(prim.indices) : pos.map((_, i) => i);
      for (let t = 0; t + 2 < idx.length; t += 3) {
        const tri = [pos[idx[t]], pos[idx[t+1]], pos[idx[t+2]]].map(p => xform(w, p));
        const cx = (tri[0][0]+tri[1][0]+tri[2][0])/3, cy = (tri[0][1]+tri[1][1]+tri[2][1])/3, cz = (tri[0][2]+tri[1][2]+tri[2][2])/3;
        if (cx >= RX[0] && cx <= RX[1] && cy >= RY[0] && cy <= RY[1] && cz >= RZ[0] && cz <= RZ[1]) {
          const key = mesh.name || ('mesh' + n.mesh);
          if (!perMesh.has(key)) perMesh.set(key, []);
          perMesh.get(key).push([cx, cy]);
        }
      }
    });
  });
  console.log('\n===== ' + f + ' — triangles with centroid in letters region =====');
  if (!perMesh.size) { console.log('  (none)'); continue; }
  for (const [name, pts] of [...perMesh.entries()].sort((a, b) => b[1].length - a[1].length)) {
    console.log('  ' + name + ': ' + pts.length + ' tris');
    // ASCII plot: x -24..24 (96 cols), y 8..12 (16 rows, top = y 12)
    const W = 96, H = 16;
    const grid = Array.from({ length: H }, () => Array(W).fill(' '));
    for (const [x, y] of pts) {
      const c = Math.max(0, Math.min(W - 1, Math.floor((x - RX[0]) / (RX[1] - RX[0]) * W)));
      const r = Math.max(0, Math.min(H - 1, Math.floor((RY[1] - y) / (RY[1] - RY[0]) * H)));
      grid[r][c] = '#';
    }
    grid.forEach(row => console.log('    |' + row.join('') + '|'));
  }
}
console.log('\nDONE');
