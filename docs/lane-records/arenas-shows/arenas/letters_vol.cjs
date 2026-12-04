#!/usr/bin/env node
// letters_vol.cjs — for every mesh in the 3 WM GLBs, count triangles whose centroid
// lies in the letters volume (x ±25, y 8.5..12, z -39..-33) + z-range of those tris.
// Enumerates EVERY mesh with geometry at the letters — incl. the bright-white renderer.
const fs = require('fs');
const path = require('path');
const DIR = '/home/hatch/workspace/bannon-2k-arena-web/repo-files/assets/reference/wwe2k19/glb/arenas';
const FILES = ['arstadium00011.glb', 'arentrance00105.glb', 'arceilinglight00007.glb'];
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
for (const f of FILES) {
  const buf = fs.readFileSync(path.join(DIR, f));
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
  console.log('\n===== ' + f + ' =====');
  (json.nodes || []).forEach((n, ni) => {
    if (n.mesh == null) return;
    const mesh = json.meshes[n.mesh];
    const w = nodeWorld[ni];
    let inVol = 0, total = 0, zMin = Infinity, zMax = -Infinity;
    mesh.primitives.forEach(prim => {
      const pos = readAccessor(prim.attributes.POSITION);
      const wp = pos.map(p => xformPoint(w, p));
      const idx = prim.indices != null ? readAccessor(prim.indices) : pos.map((_, i) => i);
      for (let i = 0; i + 2 < idx.length; i += 3) {
        total++;
        const a = wp[idx[i]], b = wp[idx[i + 1]], c = wp[idx[i + 2]];
        const cx = (a[0] + b[0] + c[0]) / 3, cy = (a[1] + b[1] + c[1]) / 3, cz = (a[2] + b[2] + c[2]) / 3;
        if (cx >= -25 && cx <= 25 && cy >= 8.5 && cy <= 12 && cz >= -39 && cz <= -33) {
          inVol++;
          zMin = Math.min(zMin, cz); zMax = Math.max(zMax, cz);
        }
      }
    });
    if (inVol > 0) console.log('  ' + mesh.name + ' inVol=' + inVol + '/' + total + ' z=[' + zMin.toFixed(1) + '..' + zMax.toFixed(1) + ']' + (n.skin != null ? ' SKINNED' : ''));
  });
}
console.log('\nDONE');
