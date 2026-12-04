#!/usr/bin/env node
// vert_plot.cjs — front-view filled-triangle coverage maps for suspect meshes.
// Renders each mesh's triangles (world XY) to a PPM, converted to PNG by caller.
// Control: 0000_sub00 must show WRESTLEMANIA letterforms.
// Usage: node vert_plot.cjs <glb> <meshName...>  (writes <meshName>.ppm in cwd)
const fs = require('fs');
const path = require('path');
const DIR = '/home/hatch/workspace/bannon-2k-arena-web/repo-files/assets/reference/wwe2k19/glb/arenas';
function mat4Identity() { return [1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1]; }
function mat4Mul(a, b) {
  const o = new Array(16);
  for (let c = 0; c < 4; c++) for (let r = 0; r < 4; r++) {
    o[c*4+r] = a[r]*b[c*4] + a[4+r]*b[c*4+1] + a[8+r]*b[c*4+2] + a[12+r]*b[c*4+3];
  }
  return o;
}
function mat4FromTRS(t, r, s) {
  const [x,y,z,w] = r || [0,0,0,1];
  const [sx,sy,sz] = s || [1,1,1];
  const [tx,ty,tz] = t || [0,0,0];
  const m = [
    1-2*(y*y+z*z), 2*(x*y+z*w), 2*(x*z-y*w), 0,
    2*(x*y-z*w), 1-2*(x*x+z*z), 2*(y*z+x*w), 0,
    2*(x*z+y*w), 2*(y*z-x*w), 1-2*(x*x+y*y), 0,
    0,0,0,1];
  for (let i = 0; i < 3; i++) { m[i]*=sx; m[4+i]*=sy; m[8+i]*=sz; }
  m[12]=tx; m[13]=ty; m[14]=tz;
  return m;
}
function xformPoint(m, p) {
  return [
    m[0]*p[0]+m[4]*p[1]+m[8]*p[2]+m[12],
    m[1]*p[0]+m[5]*p[1]+m[9]*p[2]+m[13],
    m[2]*p[0]+m[6]*p[1]+m[10]*p[2]+m[14]];
}
const glbFile = process.argv[2];
const wanted = new Set(process.argv.slice(3));
const buf = fs.readFileSync(path.join(DIR, glbFile));
const jsonLen = buf.readUInt32LE(12);
const json = JSON.parse(buf.toString('utf8', 20, 20 + jsonLen));
const binStart = 20 + jsonLen + 8;
const bin = buf.subarray(binStart);
function readAccessor(ai) {
  const a = json.accessors[ai];
  const bv = json.bufferViews[a.bufferView];
  const off = (bv.byteOffset || 0) + (a.byteOffset || 0);
  const stride = bv.byteStride || 0;
  const compSize = { 5120: 1, 5121: 1, 5122: 2, 5123: 2, 5125: 4, 5126: 4 }[a.componentType];
  const nComp = { SCALAR: 1, VEC2: 2, VEC3: 3, VEC4: 4, MAT4: 16 }[a.type];
  const step = stride || compSize * nComp;
  const out = [];
  for (let i = 0; i < a.count; i++) {
    const p = off + i * step;
    const v = [];
    for (let c = 0; c < nComp; c++) {
      const q = p + c * compSize;
      if (a.componentType === 5126) v.push(bin.readFloatLE(q));
      else if (a.componentType === 5123) v.push(bin.readUInt16LE(q));
      else if (a.componentType === 5125) v.push(bin.readUInt32LE(q));
      else if (a.componentType === 5121) v.push(bin.readUInt8(q));
      else if (a.componentType === 5122) v.push(bin.readInt16LE(q));
      else if (a.componentType === 5120) v.push(bin.readInt8(q));
    }
    out.push(nComp === 1 ? v[0] : v);
  }
  return out;
}
// node world matrices
const nodeWorld = new Array((json.nodes || []).length).fill(null);
const nodeLocal = (json.nodes || []).map(n => n.matrix ? n.matrix.slice() : mat4FromTRS(n.translation, n.rotation, n.scale));
const childrenOf = new Map();
(json.nodes || []).forEach((n, i) => (n.children || []).forEach(c => { if (!childrenOf.has(i)) childrenOf.set(i, []); childrenOf.get(i).push(c); }));
const hasParent = new Set();
childrenOf.forEach(list => list.forEach(c => hasParent.add(c)));
const roots = (json.nodes || []).map((_, i) => i).filter(i => !hasParent.has(i));
const stack = roots.map(i => [i, mat4Identity()]);
while (stack.length) {
  const [i, parent] = stack.pop();
  const w = mat4Mul(parent, nodeLocal[i]);
  nodeWorld[i] = w;
  (childrenOf.get(i) || []).forEach(c => stack.push([c, w]));
}
// rasterizer: front view, x in [-70,70], y in [0,30], 20 px/m
const X0 = -70, X1 = 70, Y0 = 0, Y1 = 30, S = 20;
const W = Math.round((X1 - X0) * S), H = Math.round((Y1 - Y0) * S);
function px(x) { return Math.round((x - X0) * S); }
function py(y) { return H - 1 - Math.round((y - Y0) * S); }
function fillTri(img, a, b, c) {
  const minX = Math.max(0, Math.min(a[0], b[0], c[0])), maxX = Math.min(W - 1, Math.max(a[0], b[0], c[0]));
  const minY = Math.max(0, Math.min(a[1], b[1], c[1])), maxY = Math.min(H - 1, Math.max(a[1], b[1], c[1]));
  const d = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1]);
  if (Math.abs(d) < 1e-9) return;
  for (let y = minY; y <= maxY; y++) for (let x = minX; x <= maxX; x++) {
    const w0 = ((b[1] - c[1]) * (x - c[0]) + (c[0] - b[0]) * (y - c[1])) / d;
    const w1 = ((c[1] - a[1]) * (x - c[0]) + (a[0] - c[0]) * (y - c[1])) / d;
    const w2 = 1 - w0 - w1;
    if (w0 >= 0 && w1 >= 0 && w2 >= 0) img[y * W + x] = 255;
  }
}
(json.nodes || []).forEach((n, ni) => {
  if (n.mesh == null) return;
  const mesh = json.meshes[n.mesh];
  if (!wanted.has(mesh.name)) return;
  const w = nodeWorld[ni];
  const img = new Uint8Array(W * H);
  let tris = 0, verts = 0;
  mesh.primitives.forEach(prim => {
    const pos = readAccessor(prim.attributes.POSITION);
    verts += pos.length;
    const wp = pos.map(p => xformPoint(w, p));
    const idx = prim.indices != null ? readAccessor(prim.indices) : pos.map((_, i) => i);
    for (let i = 0; i + 2 < idx.length; i += 3) {
      const a = wp[idx[i]], b = wp[idx[i + 1]], c = wp[idx[i + 2]];
      // skip triangles entirely outside the header z-band? No — plot all, front view.
      fillTri(img, [px(a[0]), py(a[1])], [px(b[0]), py(b[1])], [px(c[0]), py(c[1])]);
      tris++;
    }
  });
  // write PPM (P6)
  const rgb = Buffer.alloc(W * H * 3);
  for (let i = 0; i < W * H; i++) { const v = img[i]; rgb[i * 3] = v; rgb[i * 3 + 1] = v; rgb[i * 3 + 2] = v; }
  const header = Buffer.from(`P6\n${W} ${H}\n255\n`);
  fs.writeFileSync(mesh.name + '.ppm', Buffer.concat([header, rgb]));
  const covered = img.reduce((s, v) => s + (v ? 1 : 0), 0);
  console.log(mesh.name + ': verts=' + verts + ' tris=' + tris + ' coverage=' + (100 * covered / (W * H)).toFixed(2) + '%');
});
console.log('DONE');
