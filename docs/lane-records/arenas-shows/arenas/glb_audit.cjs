#!/usr/bin/env node
// glb_audit.cjs — static audit of the 3 WM GLBs: world bboxes (node TRS composed),
// every material's EVERY texture slot, morph targets, skins. Finds what sits in the
// letters region (x ±24, y 9-11.5, z -38..-34) and what uses the WWE textures in ANY slot.
const fs = require('fs');
const path = require('path');
const DIR = '/home/hatch/workspace/bannon-2k-arena-web/repo-files/assets/reference/wwe2k19/glb/arenas';
const FILES = ['arstadium00011.glb', 'arentrance00105.glb', 'arceilinglight00007.glb'];

// minimal mat4 (column-major) helpers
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
  // apply scale (columns)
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
function bboxTransform(m, mn, mx) {
  const corners = [];
  for (let i = 0; i < 8; i++) corners.push([i&1?mx[0]:mn[0], i&2?mx[1]:mn[1], i&4?mx[2]:mn[2]]);
  const out = [[Infinity,Infinity,Infinity], [-Infinity,-Infinity,-Infinity]];
  for (const c of corners) { const p = xformPoint(m, c);
    for (let a = 0; a < 3; a++) { out[0][a]=Math.min(out[0][a],p[a]); out[1][a]=Math.max(out[1][a],p[a]); } }
  return out;
}

for (const f of FILES) {
  const buf = fs.readFileSync(path.join(DIR, f));
  const jsonLen = buf.readUInt32LE(12);
  const json = JSON.parse(buf.toString('utf8', 20, 20 + jsonLen));
  const imgs = (json.images || []).map(im => (im.uri || im.name || ('buf'+(im.bufferView??''))).split('/').pop());
  const texImg = (json.textures || []).map(t => imgs[t.source] || ('?src'+t.source));
  const slotTex = (slot) => slot && slot.index != null ? texImg[slot.index] : null;
  console.log('\n===== ' + f + ' =====');
  console.log('images:', json.images ? json.images.length : 0, 'materials:', (json.materials||[]).length,
    'meshes:', (json.meshes||[]).length, 'nodes:', (json.nodes||[]).length, 'skins:', (json.skins||[]).length,
    'accessors:', (json.accessors||[]).length);
  // materials: every slot
  console.log('--- MATERIALS (all texture slots) ---');
  (json.materials || []).forEach((m, i) => {
    const pbr = m.pbrMetallicRoughness || {};
    const slots = {
      base: slotTex(pbr.baseColorTexture),
      mr: slotTex(pbr.metallicRoughnessTexture),
      normal: slotTex(m.normalTexture),
      occ: slotTex(m.occlusionTexture),
      emissive: slotTex(m.emissiveTexture),
    };
    const interesting = Object.values(slots).some(v => v && /letter|wmlogo|wm31|movie/i.test(v));
    const line = '#' + i + ' ' + (m.name || '?') + ' alpha=' + (m.alphaMode||'OPAQUE') +
      ' dbl=' + (!!m.doubleSided) + ' emissiveFac=' + JSON.stringify(m.emissiveFactor||null) +
      ' base=' + slots.base + ' mr=' + slots.mr + ' nrm=' + slots.normal + ' occ=' + slots.occ + ' emi=' + slots.emissive;
    if (interesting) console.log('  * ' + line);
  });
  // node world matrices
  const nodeWorld = new Array((json.nodes||[]).length).fill(null);
  const nodeLocal = (json.nodes||[]).map(n => n.matrix ? n.matrix.slice() : mat4FromTRS(n.translation, n.rotation, n.scale));
  const childrenOf = new Map();
  (json.nodes||[]).forEach((n, i) => (n.children||[]).forEach(c => { if (!childrenOf.has(i)) childrenOf.set(i, []); childrenOf.get(i).push(c); }));
  const hasParent = new Set();
  childrenOf.forEach(list => list.forEach(c => hasParent.add(c)));
  const roots = (json.nodes||[]).map((_, i) => i).filter(i => !hasParent.has(i));
  const stack = roots.map(i => [i, mat4Identity()]);
  while (stack.length) {
    const [i, parent] = stack.pop();
    const w = mat4Mul(parent, nodeLocal[i]);
    nodeWorld[i] = w;
    (childrenOf.get(i) || []).forEach(c => stack.push([c, w]));
  }
  // accessor bboxes (POSITION min/max)
  const accMinMax = (ai) => { const a = json.accessors[ai]; return (a && a.min && a.max) ? [a.min, a.max] : null; };
  // meshes: world bbox per node-instance, morphs, skin
  console.log('--- MESHES in/near letters region (world x±24, y 8..13, z -52..-30) + all yModelMovie + all 0000_* ---');
  const skinNodes = new Set((json.nodes||[]).map((n,i)=>n.skin!=null?i:-1).filter(i=>i>=0));
  (json.nodes||[]).forEach((n, ni) => {
    if (n.mesh == null) return;
    const mesh = json.meshes[n.mesh];
    const w = nodeWorld[ni];
    mesh.primitives.forEach((prim, pi) => {
      const mm = accMinMax(prim.attributes.POSITION);
      if (!mm) return;
      const [mn, mx] = bboxTransform(w, mm[0], mm[1]);
      const inRegion = !(mx[0] < -24 || mn[0] > 24 || mx[1] < 8 || mn[1] > 13 || mx[2] < -52 || mn[2] > -30);
      const isInteresting = inRegion || /yModelMovie/.test(mesh.name||'') || /^0000_/.test(mesh.name||'') || (prim.targets && prim.targets.length);
      if (!isInteresting) return;
      const mat = prim.material != null ? json.materials[prim.material] : null;
      const pbr = (mat && mat.pbrMetallicRoughness) || {};
      console.log('  ' + (mesh.name||('mesh'+n.mesh)) + ' prim' + pi +
        ' node=' + (n.name||ni) + (n.skin!=null?' SKINNED':'') +
        ' morphs=' + ((prim.targets||[]).length) +
        ' tris=' + (prim.indices!=null ? Math.floor(json.accessors[prim.indices].count/3) : Math.floor(json.accessors[prim.attributes.POSITION].count/3)) +
        ' mat=' + (mat ? (mat.name||('#'+prim.material)) : 'none') +
        ' base=' + slotTex(pbr.baseColorTexture) + ' emi=' + slotTex(mat?mat.emissiveTexture:null) +
        ' nrm=' + slotTex(mat?mat.normalTexture:null) +
        ' bbox=[' + mn.map(v=>v.toFixed(1)) + ']..[' + mx.map(v=>v.toFixed(1)) + ']' +
        (inRegion?'  <<< IN REGION':''));
    });
  });
  // any mesh with morph targets at all
  let morphCount = 0;
  (json.meshes||[]).forEach(m => (m.primitives||[]).forEach(p => { if (p.targets && p.targets.length) morphCount++; }));
  console.log('--- primitives with morph targets:', morphCount, '---');
}
console.log('\nDONE');
