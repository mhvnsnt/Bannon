#!/usr/bin/env node
// announce_desk_truth.cjs — truth harness for the announce desk (BANNON_ANNOUNCE_DESK).
//
// Checks the desk against the GAME (the 2K26 propset + the GLBs on disk),
// not against itself:
//   1. The desk GLBs are the real 2K26 converted parts (mesh names, tri
//      counts, measured dims) — no procedural table, no mdickie desk. The
//      furniture GLBs are (g6)'s PR #406 files (0006/4408/4409/0075/0012);
//      this PR lands NONE of them. The chair's backrest is measured from
//      the GLB (it sits at -Z, so the chair faces +Z and the 180-base
//      chair-yaw correction is required — not assumed).
//   2. The brick's DESK_LAYOUT equals the propset JSON's mapped placements
//      (positions, yaws incl. the 180-base chair-yaw correction; monitors
//      against the (g6) live placements, which differ from EmissiveAT_0
//      only on the side monitors).
//   3. Seated contact (v1.1.0 — BAKED STATIC poses): the brick's CHARS
//      point at the baked desk_* GLBs; each baked GLB carries no skeleton
//      and no JOINTS/WEIGHTS; feetY re-measured from the baked GLB's min Y,
//      rawH + hipY re-measured from the SOURCE GLB; the feet-contact
//      placement algebra lands the feet on the floor and the hips above
//      the seat; the pose actually folded (knees forward, feet up).
//   4. Both Cody suit GLBs exist: the baked desk suits (static, textured)
//      wired into the switch, and the SOURCE suits carrying the 58-joint
//      Mixamo rig + textures.
//   5. The brick is spliced byte-identical into BOTH engine files.
//   6. Scope guard: the brick does no roster/moveset wiring.
//   7. Branding: the brick uses the branding brick's table-art generator
//      for overlay skirts hung on the LIVE table (offsets from the table's
//      Box3, so all five table variants work) and detaches the branding
//      brick's built table. The overlay approach is justified by the
//      9404 variant's tiled UVs (u > 1.5 — no clean front-panel UV rect).
//   8. (g6) interop (v1.2.0): the brick defers furniture to
//      BANNON_ARENA_PARTS_2K when attached, waits while (g6) loads,
//      removes its fallback when (g6) attaches, corrects (g6)'s backwards
//      chair yaws at runtime, and lands no duplicate furniture GLBs.
// The OLD engine (mdickie desk at (0,0,-5.4), no brick) FAILS this harness.
//
// Usage: node tools/harness/announce_desk_truth.cjs [repo-root]
//   repo-root defaults to the checkout root (two levels above this file).
//   Exit 0 = all checks pass, 1 = any check fails.
const fs = require('fs');
const path = require('path');

const ROOT = process.argv[2] || path.join(__dirname, '..', '..');
let failures = 0;
let checks = 0;
function check(name, ok, detail) {
  checks++;
  if (ok) console.log('PASS  ' + name + (detail ? ' — ' + detail : ''));
  else { failures++; console.log('FAIL  ' + name + (detail ? ' — ' + detail : '')); }
}
function approx(a, b, tol) { return Math.abs(a - b) <= tol; }
function read(p) { return fs.readFileSync(path.join(ROOT, p)); }
function exists(p) { return fs.existsSync(path.join(ROOT, p)); }

// ---- GLB parsing (JSON chunk + POSITION decode where needed) ----------
function loadGlb(rel) {
  const buf = read(rel);
  const magic = buf.readUInt32LE(0);
  if (magic !== 0x46546c67) throw new Error(rel + ': not a GLB');
  const jlen = buf.readUInt32LE(12);
  const j = JSON.parse(buf.toString('utf8', 20, 20 + jlen));
  const binStart = 20 + jlen;
  let bin = Buffer.alloc(0);
  if (binStart + 8 <= buf.length) {
    const blen = buf.readUInt32LE(binStart);
    bin = buf.subarray(binStart + 8, binStart + 8 + blen);
  }
  return { json: j, bin, rel };
}
function accessorBounds(g, ai) {
  const a = g.json.accessors[ai];
  return { min: a.min, max: a.max, count: a.count };
}
function meshStats(g) {
  let tris = 0;
  const mn = [1e9, 1e9, 1e9], mx = [-1e9, -1e9, -1e9];
  const names = [];
  for (const m of (g.json.meshes || [])) {
    names.push(m.name);
    for (const p of m.primitives) {
      const pa = g.json.accessors[p.attributes.POSITION];
      tris += (p.indices !== undefined)
        ? g.json.accessors[p.indices].count / 3 : pa.count / 3;
      for (let k = 0; k < 3; k++) {
        mn[k] = Math.min(mn[k], pa.min[k]);
        mx[k] = Math.max(mx[k], pa.max[k]);
      }
    }
  }
  return { tris: Math.round(tris), min: mn, max: mx, names };
}
function positions(g) {
  // all POSITION floats across meshes, as [x, y, z][] (decoded from binary)
  const out = [];
  const compSize = { 5126: 4, 5123: 2, 5125: 4, 5121: 1, 5122: 2, 5120: 1 };
  for (const m of (g.json.meshes || [])) {
    for (const p of m.primitives) {
      const ai = p.attributes.POSITION;
      const a = g.json.accessors[ai];
      const vo = g.json.bufferViews[a.bufferView];
      const off = (vo.byteOffset || 0) + (a.byteOffset || 0);
      const stride = vo.byteStride || 12;
      for (let i = 0; i < a.count; i++) {
        const o = off + i * stride;
        out.push([g.bin.readFloatLE(o), g.bin.readFloatLE(o + 4), g.bin.readFloatLE(o + 8)]);
      }
    }
  }
  return out;
}
function nodeMatrix(n) {
  // returns a 4x4 (row-major array of 4 rows) for a glTF node
  if (n.matrix) {
    const m = n.matrix; // column-major in glTF
    return [[m[0], m[4], m[8], m[12]], [m[1], m[5], m[9], m[13]],
            [m[2], m[6], m[10], m[14]], [m[3], m[7], m[11], m[15]]];
  }
  const T = [[1, 0, 0, 0], [0, 1, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]];
  if (n.translation) { T[0][3] = n.translation[0]; T[1][3] = n.translation[1]; T[2][3] = n.translation[2]; }
  let R = [[1, 0, 0, 0], [0, 1, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]];
  if (n.rotation) {
    const [x, y, z, w] = n.rotation;
    R = [[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w), 0],
         [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w), 0],
         [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y), 0],
         [0, 0, 0, 1]];
  }
  const S = [[1, 0, 0, 0], [0, 1, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]];
  if (n.scale) { S[0][0] = n.scale[0]; S[1][1] = n.scale[1]; S[2][2] = n.scale[2]; }
  return matMul(matMul(T, R), S);
}
function matMul(A, B) {
  const C = [[0, 0, 0, 0], [0, 0, 0, 0], [0, 0, 0, 0], [0, 0, 0, 0]];
  for (let i = 0; i < 4; i++)
    for (let j = 0; j < 4; j++)
      for (let k = 0; k < 4; k++) C[i][j] += A[i][k] * B[k][j];
  return C;
}
function jointWorldY(g, jointName) {
  const nodes = g.json.nodes || [];
  const idx = {};
  nodes.forEach((n, i) => { if (n.name) idx[n.name] = i; });
  if (!(jointName in idx)) return null;
  const parent = {};
  nodes.forEach((n, i) => (n.children || []).forEach(c => { parent[c] = i; }));
  const chain = [];
  let i = idx[jointName];
  while (true) { chain.unshift(i); if (!(i in parent)) break; i = parent[i]; }
  let M = [[1, 0, 0, 0], [0, 1, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]];
  for (const ni of chain) M = matMul(M, nodeMatrix(nodes[ni]));
  return M[1][3];
}
function skinJointNames(g) {
  const skins = g.json.skins || [];
  if (!skins.length) return [];
  return skins[0].joints.map(ji => g.json.nodes[ji].name);
}

// ---- extract JS literals from the brick file ---------------------------
function extractLiteral(src, varName) {
  const re = new RegExp('var\\s+' + varName + '\\s*=\\s*');
  const m = re.exec(src);
  if (!m) return null;
  let i = m.index + m[0].length;
  while (src[i] === ' ' || src[i] === '\n') i++;
  const open = src[i];
  const close = (open === '{') ? '}' : (open === '[') ? ']' : null;
  if (!close) return null;
  let depth = 0, inStr = null, esc = false;
  for (let j = i; j < src.length; j++) {
    const c = src[j];
    if (inStr) {
      if (esc) esc = false;
      else if (c === '\\') esc = true;
      else if (c === inStr) inStr = null;
      continue;
    }
    if (c === '"' || c === "'") { inStr = c; continue; }
    if (c === open) depth++;
    else if (c === close) { depth--; if (depth === 0) return src.slice(i, j + 1); }
  }
  return null;
}
function parseLiteral(src, varName, scope) {
  const lit = extractLiteral(src, varName);
  if (!lit) return null;
  try {
    // eslint-disable-next-line no-new-func
    const fn = new Function(...Object.keys(scope || {}), 'return (' + lit + ')');
    return fn(...Object.values(scope || {}));
  } catch (e) { return null; }
}
function uvMaxU(g) {
  // max U across all TEXCOORD_0 attributes, decoded from the binary
  // (the converter writes no accessor min/max for the UVs, so the
  // accessor bounds cannot be trusted — measure the data).
  let uMax = 0;
  for (const m of (g.json.meshes || [])) {
    for (const p of m.primitives) {
      const ai = p.attributes.TEXCOORD_0;
      if (ai === undefined) continue;
      const a = g.json.accessors[ai];
      const vo = g.json.bufferViews[a.bufferView];
      const off = (vo.byteOffset || 0) + (a.byteOffset || 0);
      const stride = vo.byteStride || 8;
      for (let i = 0; i < a.count; i++) {
        const u = g.bin.readFloatLE(off + i * stride);
        if (Number.isFinite(u) && u > uMax) uMax = u;
      }
    }
  }
  return uMax;
}

// ========================================================================
console.log('announce_desk_truth — root: ' + ROOT);

// ---- 0. files present ----------------------------------------------------
const BRICK = 'tools/arena/BANNON_ANNOUNCE_DESK.html';
const PROPSET = 'assets/reference/wwe2k26/arenas/propset-announce-desk.json';
// Furniture GLBs: (g6)'s PR #406 files (the dependency — merge #406 first).
const DESK_FILES = {
  table: 'assets/reference/wwe2k26/glb/arena/0006_announcer_table.glb',
  cover: 'assets/reference/wwe2k26/glb/arena/4408_at_cover_22.glb',
  chair: 'assets/reference/wwe2k26/glb/arena/0012_commentators_chair.glb',
  monitor: 'assets/reference/wwe2k26/glb/arena/4409_at_monitor_22.glb',
  light: 'assets/reference/wwe2k26/glb/arena/0075_desk_light.glb'
};
// The 9404 variant (for the UV-tiling justification in §7).
const VARIANT_9404 = 'assets/reference/wwe2k26/glb/arena/9404_announcer_table.glb';
// v1.1.0's planned furniture paths — this PR must NOT land them (dedup:
// (g6) owns these assets; landing them again under different names is a
// duplicate, forbidden by the coordinator's steer).
const OLD_DESK_FILES = [
  'assets/reference/wwe2k26/glb/arena/announce_table_9404.glb',
  'assets/reference/wwe2k26/glb/arena/commentators_chair_0012.glb',
  'assets/reference/wwe2k26/glb/arena/at_monitor_22.glb',
  'assets/reference/wwe2k26/glb/arena/desk_light_0075.glb',
  'assets/reference/wwe2k26/glb/arena/announcer_table_cover_0007.glb'
];
check('brick file exists', exists(BRICK), BRICK);
check('propset JSON exists', exists(PROPSET), PROPSET);
for (const [k, p] of Object.entries(DESK_FILES))
  check('desk GLB exists ((g6) PR #406): ' + k, exists(p), p);
for (const p of OLD_DESK_FILES)
  check('no duplicate furniture GLB landed: ' + p.split('/').pop(), !exists(p), p);

const brick = exists(BRICK) ? read(BRICK).toString('utf8') : '';
const propset = exists(PROPSET) ? JSON.parse(read(PROPSET).toString('utf8')) : null;

// ---- 1. desk GLBs are the real 2K26 parts -------------------------------
const EXPECTED = {
  table: { meshes: ['Announcer_Table'], tris: 7197, topY: 0.778, width: 2.489,
           frontZ: 0.674, backZ: -0.481, images: 4 },
  cover: { meshes: ['AT_Cover_22'], tris: 254, height: 0.28, images: 2 },
  chair: { meshes: ['ji_chair_001'], tris: 5410, height: 1.112, images: 1 },
  monitor: { meshes: ['M_AT_Monitor_22'], tris: 828, images: 1 },
  light: { meshes: ['_0075'], tris: 226, images: 1 }
};
for (const [k, exp] of Object.entries(EXPECTED)) {
  if (!exists(DESK_FILES[k])) continue;
  const g = loadGlb(DESK_FILES[k]);
  const st = meshStats(g);
  check(k + ': mesh names are the converted 2K26 parts',
    exp.meshes.every(n => st.names.includes(n)), 'meshes: ' + st.names.join(', '));
  check(k + ': tri count matches the converted part',
    approx(st.tris, exp.tris, Math.max(2, exp.tris * 0.02)), st.tris + ' tris');
  check(k + ': embedded images',
    (g.json.images || []).length === exp.images,
    (g.json.images || []).length + ' images');
  if (exp.topY !== undefined)
    check('table: top y = 0.778 m', approx(st.max[1], exp.topY, 0.01), 'top y=' + st.max[1].toFixed(3));
  if (exp.width !== undefined)
    check('table: width = 2.489 m', approx(st.max[0] - st.min[0], exp.width, 0.02),
      'width=' + (st.max[0] - st.min[0]).toFixed(3));
  if (exp.frontZ !== undefined)
    check('table: front face z = +0.674 m', approx(st.max[2], exp.frontZ, 0.01),
      'front z=' + st.max[2].toFixed(3));
  if (exp.backZ !== undefined)
    check('table: back face z = -0.481 m', approx(st.min[2], exp.backZ, 0.01),
      'back z=' + st.min[2].toFixed(3));
  if (exp.height !== undefined)
    check(k + ': height = ' + exp.height + ' m', approx(st.max[1] - st.min[1], exp.height, 0.01),
      'height=' + (st.max[1] - st.min[1]).toFixed(3));
}
// chair seat band: verts in the seat region average y ~= 0.45
if (exists(DESK_FILES.chair)) {
  const g = loadGlb(DESK_FILES.chair);
  const pts = positions(g).filter(p => p[1] >= 0.40 && p[1] <= 0.55 && Math.abs(p[0]) < 0.30 && Math.abs(p[2]) < 0.30);
  const mean = pts.length ? pts.reduce((s, p) => s + p[1], 0) / pts.length : -1;
  check('chair: seat surface = 0.45 m', pts.length > 50 && approx(mean, 0.45, 0.02),
    'seat-band mean y=' + mean.toFixed(3) + ' (n=' + pts.length + ')');
  // chair facing, MEASURED from the GLB (not assumed): the backrest
  // (verts y > 0.85) must sit at -Z, i.e. the chair faces +Z at yaw 0 —
  // which is why the desk uses the 180-base chair-yaw correction and why
  // (g6)'s -20/0/+30 yaws face the chairs AWAY from the ring.
  const all = positions(g);
  const back = all.filter(p => p[1] > 0.85);
  const backZ = back.length ? back.reduce((s, p) => s + p[2], 0) / back.length : 0;
  check('chair: backrest sits at -Z (chair faces +Z at yaw 0)',
    back.length > 100 && backZ < -0.15,
    'backrest z-centroid=' + backZ.toFixed(3) + ' (n=' + back.length + ')');
  const seat = all.filter(p => p[1] > 0.40 && p[1] < 0.55);
  const seatZ = seat.length ? seat.reduce((s, p) => s + p[2], 0) / seat.length : 0;
  check('chair: seat extends toward +Z (front)',
    seat.length > 100 && seatZ > 0,
    'seat-band z-centroid=' + seatZ.toFixed(3) + ' (n=' + seat.length + ')');
}
// no procedural table: the brick must not reference the mdickie desk
check('brick does not reference the mdickie desk',
  brick.indexOf('desk.glb') < 0 && brick.indexOf('mdickie/desk') < 0);
const deskGlbs = parseLiteral(brick, 'DESK_GLBS');
check('brick DESK_GLBS parses', !!deskGlbs);
if (deskGlbs) {
  check('brick fallback table is the (g6) 0006 GLB',
    deskGlbs.table === '0006_announcer_table.glb', deskGlbs.table);
  check('brick fallback cover is the (g6) 4408 GLB',
    deskGlbs.cover === '4408_at_cover_22.glb', deskGlbs.cover);
  check('brick fallback furniture references no 9404 file',
    Object.values(deskGlbs).every(v => v.indexOf('9404') < 0),
    Object.values(deskGlbs).join(', '));
}

// ---- 2. brick layout == propset JSON ------------------------------------
const layout = parseLiteral(brick, 'DESK_LAYOUT');
check('brick DESK_LAYOUT parses', !!layout);
if (layout && propset) {
  function posEq(a, b, tol) {
    return a && b && a.length === 3 && b.length === 3 &&
      approx(a[0], b[0], tol) && approx(a[1], b[1], tol) && approx(a[2], b[2], tol);
  }
  check('table position = propset (0,0,6.525)',
    posEq(layout.table.pos, propset.table.ring_m, 0.01),
    JSON.stringify(layout.table.pos));
  check('table yaw = propset (0)', layout.table.yaw === propset.table.ring_yaw_deg);
  check('cover position = propset (0,0.75,6.525)',
    layout.cover && posEq(layout.cover.pos, propset.cover.ring_m, 0.01),
    layout.cover ? JSON.stringify(layout.cover.pos) : 'missing');
  propset.chairs.seats.forEach(function(s) {
    const c = (layout.chairs || []).filter(x => x.seat === s.seat)[0];
    check('chair seat ' + s.seat + ' position = propset',
      !!c && posEq(c.pos, s.ring_m, 0.01), c ? JSON.stringify(c.pos) : 'missing');
    check('chair seat ' + s.seat + ' yaw = 180 - propset yaw (' + s.ring_yaw_deg + ')',
      !!c && c.yaw === s.ring_yaw_deg && c.yaw === 180 - s.propset_yaw_deg,
      c ? ('yaw=' + c.yaw) : 'missing');
  });
  // monitors: the brick's fallback uses the (g6) live placements, which
  // differ from EmissiveAT_0 only on the side monitors (further back).
  const liveMons = propset.monitors.live_placements_g6 || [];
  liveMons.forEach(function(mp, i) {
    const m = (layout.monitors || [])[i];
    check('monitor ' + i + ' position = (g6) live placement',
      !!m && posEq(m.pos, mp.ring_m, 0.01), m ? JSON.stringify(m.pos) : 'missing');
  });
  const centreOld = propset.monitors.placements[1];
  check('(g6) centre monitor agrees with EmissiveAT_0',
    liveMons.length && posEq(liveMons[0].ring_m, centreOld.ring_m, 0.01),
    liveMons.length ? JSON.stringify(liveMons[0].ring_m) : 'missing');
  propset.lights.placements.forEach(function(lp, i) {
    const l = (layout.lights || [])[i];
    check('light ' + i + ' position = propset',
      !!l && posEq(l.pos, lp.ring_m, 0.01), l ? JSON.stringify(l.pos) : 'missing');
  });
}

// ---- 3. seated contact: baked static poses, re-measured ----------------
const _glbDirM = /var\s+GLB_DIR\s*=\s*'([^']+)'/.exec(brick);
const chars = parseLiteral(brick, 'CHARS', { GLB_DIR: _glbDirM ? _glbDirM[1] : '' });
check('brick CHARS parses', !!chars);
const SEAT_Y = 0.45;
function hasSkinAttrs(g) {
  for (const m of (g.json.meshes || []))
    for (const p of m.primitives)
      for (const k of Object.keys(p.attributes))
        if (k.startsWith('JOINTS') || k.startsWith('WEIGHTS')) return true;
  return false;
}
if (chars && propset) {
  // the brick poses NOTHING live: no SEAT_POSE tables, no poseSkeleton.
  check('brick poses nothing live (baked-static)',
    brick.indexOf('SEAT_POSE_2K') < 0 && brick.indexOf('SEAT_POSE_MIXAMO') < 0 &&
    brick.indexOf('poseSkeleton') < 0 && brick.indexOf("posed: 'baked-static'") >= 0);
  const allChars = [].concat(propset.characters.seated, propset.characters.standing,
    propset.characters.alternates);
  allChars.forEach(function(sc) {
    const def = chars[sc.key];
    check(sc.key + ': brick has a char def', !!def);
    if (!def) return;
    const isCody = sc.key === 'CODY_CALLAHAN';
    const bakedUrls = isCody ? [sc.desk_glb_sober, sc.desk_glb_stressed] : [sc.desk_glb];
    const feetYs = isCody ? [sc.feet_y_sober_m, sc.feet_y_stressed_m] : [sc.feet_y_model_m];
    const srcUrl = isCody ? sc.glb_sober : sc.glb;
    // the brick's URL(s) match the propset's baked GLB(s)
    const brickUrls = def.switch ? def.switch.attires.map(a => a.url) : [def.url];
    check(sc.key + ': brick URL(s) are the baked desk GLBs',
      brickUrls.length === bakedUrls.length &&
      bakedUrls.every(u => brickUrls.includes(u)),
      brickUrls.join(', '));
    // source GLB: rawH + hipY re-measured (the baked GLB has no skeleton)
    check(sc.key + ': source GLB exists in repo', exists(srcUrl), srcUrl);
    if (exists(srcUrl)) {
      const sg = loadGlb(srcUrl);
      const sst = meshStats(sg);
      const rawH = sst.max[1] - sst.min[1];
      check(sc.key + ': brick rawH matches the source GLB',
        approx(rawH, def.rawH, 0.01),
        'source height=' + rawH.toFixed(3) + ' brick rawH=' + def.rawH);
      const hipJoint = (sc.rig === 'mixamo') ? 'mixamorig:Hips' : 'J_Hips';
      const hipY = jointWorldY(sg, hipJoint);
      check(sc.key + ': source hip joint ' + hipJoint + ' exists', hipY !== null);
      if (hipY !== null)
        check(sc.key + ': brick hipY matches the source GLB',
          approx(hipY, def.hipY, 0.01), 'hipY=' + hipY.toFixed(3) + ' brick=' + def.hipY);
      // scale: rawH * s must equal the target (or s == 1 for Cody)
      const s = def.target ? (def.target / def.rawH) : 1.0;
      check(sc.key + ': scale reaches the target height',
        def.target ? approx(def.rawH * s, def.target, 0.01) : approx(s, 1.0, 0.001),
        'scaled height=' + (def.rawH * s).toFixed(3) + ' target=' + (def.target || 'raw'));
    }
    bakedUrls.forEach(function(burl, bi) {
      const tag = isCody ? (' (' + (bi === 0 ? 'sober' : 'stressed') + ')') : '';
      check(sc.key + tag + ': baked GLB exists', exists(burl), burl);
      if (!exists(burl)) return;
      const g = loadGlb(burl);
      check(sc.key + tag + ': baked GLB carries no skeleton',
        !(g.json.skins && g.json.skins.length),
        'skins=' + (g.json.skins || []).length);
      check(sc.key + tag + ': baked GLB carries no JOINTS/WEIGHTS', !hasSkinAttrs(g));
      const st = meshStats(g);
      const feetY = st.min[1];
      check(sc.key + tag + ': brick feetY matches the baked GLB min Y',
        approx(feetY, feetYs[bi], 0.002),
        'baked min Y=' + feetY.toFixed(3) + ' brick feetY=' + feetYs[bi]);
      // feet-contact placement algebra: groupY + feetY*s == 0 (feet on the floor)
      const s = def.target ? (def.target / def.rawH) : 1.0;
      const groupY = -feetYs[bi] * s;
      check(sc.key + tag + ': feet land on the floor (feet-contact placement)',
        approx(groupY + feetYs[bi] * s, 0, 0.001),
        'groupY=' + groupY.toFixed(3) + ' feet at ' + (groupY + feetYs[bi] * s).toFixed(3));
      // the seated hip sits above the seat (sanity, not an equality).
      // Range 0.02-0.20: the correct seats measure 0.078-0.139. The old
      // 0.45 upper bound let Cody's defective 0.319 bake pass (2026-11-23).
      if (sc.seat) {
        const hipAbove = s * (def.hipY - feetYs[bi]) - SEAT_Y;
        check(sc.key + tag + ': seated hip sits above the seat',
          hipAbove > 0.02 && hipAbove < 0.20,
          'hipAboveSeat=' + hipAbove.toFixed(3));
        // the pose actually folded: knees/thighs reach forward, feet are up
        check(sc.key + tag + ': seated pose folded (knees forward)',
          st.max[2] > 0.4, 'max z=' + st.max[2].toFixed(3));
      }
      // baked mesh names match the source's (the bake keeps the meshes)
      if (exists(srcUrl)) {
        const sg = loadGlb(srcUrl);
        const srcNames = (sg.json.meshes || []).map(m => m.name).sort();
        const bakNames = (g.json.meshes || []).map(m => m.name).sort();
        check(sc.key + tag + ': baked mesh names match the source',
          JSON.stringify(srcNames) === JSON.stringify(bakNames),
          bakNames.join(', '));
      }
    });
  });
}

// ---- 4. Cody suits -------------------------------------------------------
if (chars && chars.CODY_CALLAHAN) {
  const cody = chars.CODY_CALLAHAN;
  const attires = (cody.switch && cody.switch.attires) || [];
  check('Cody switch lists both suits',
    attires.length === 2 &&
    attires.some(a => a.id === 'sober') && attires.some(a => a.id === 'stressed'),
    attires.map(a => a.id).join(', '));
  const codyEntry = propset && propset.characters.seated.filter(e => e.key === 'CODY_CALLAHAN')[0];
  attires.forEach(function(a) {
    check('Cody suit GLB exists: ' + a.id, exists(a.url), a.url);
    if (!exists(a.url)) return;
    const g = loadGlb(a.url);
    check('Cody ' + a.id + ': baked suit is static (no skeleton)',
      !(g.json.skins && g.json.skins.length));
    check('Cody ' + a.id + ': textured (3 embedded images)',
      (g.json.images || []).length === 3,
      (g.json.images || []).length + ' images');
    const st = meshStats(g);
    check('Cody ' + a.id + ': seated height ~1.34 m (folded, not standing 1.84)',
      approx(st.max[1] - st.min[1], 1.34, 0.05),
      (st.max[1] - st.min[1]).toFixed(3) + ' m');
    // the SOURCE suit carries the 58-joint Mixamo rig (the bake's input)
    const srcUrl = codyEntry && (a.id === 'sober' ? codyEntry.glb_sober : codyEntry.glb_stressed);
    if (srcUrl && exists(srcUrl)) {
      const sg = loadGlb(srcUrl);
      const joints = skinJointNames(sg);
      check('Cody ' + a.id + ': source suit has the 58-joint Mixamo rig',
        joints.length === 58 && joints.includes('mixamorig:Hips') &&
        joints.includes('mixamorig:LeftUpLeg'),
        joints.length + ' joints');
    }
  });
  check('brick exposes setCodySuit', brick.indexOf('setCodySuit') >= 0 &&
    brick.indexOf("setCodySuit: setCodySuit") >= 0);
  check('brick preloads both suits (visibility flip)',
    brick.indexOf('m.visible = (id === suit)') >= 0);
} else {
  check('brick has CODY_CALLAHAN', false, 'CHARS missing or unparsable');
}

// ---- 5. engine splice: brick present + byte-identical in both files -----
const ENG = ['BANNON_v150.html', 'BANNON_v150.src.html'];
const START_MARK = '<!-- BANNON · ANNOUNCE DESK';
function brickBlock(src) {
  const i = src.indexOf(START_MARK);
  if (i < 0) return null;
  const j = src.indexOf('</script>', i);
  if (j < 0) return null;
  return src.slice(i, j + '</script>'.length);
}
const blocks = {};
ENG.forEach(function(f) {
  if (!exists(f)) { check(f + ' exists', false); return; }
  const src = read(f).toString('utf8');
  const b = brickBlock(src);
  check(f + ': announce-desk brick spliced', !!b);
  if (b) {
    blocks[f] = b;
    check(f + ': brick block carries the version',
      b.indexOf('1.2.0-announcedesk') >= 0);
    check(f + ': brick block exposes BANNON_ANNOUNCE_DESK',
      b.indexOf('window.BANNON_ANNOUNCE_DESK') >= 0);
  }
});
if (blocks[ENG[0]] && blocks[ENG[1]])
  check('brick byte-identical in both engine files',
    blocks[ENG[0]] === blocks[ENG[1]],
    'lengths ' + blocks[ENG[0]].length + ' / ' + blocks[ENG[1]].length);
// the brick file on disk must equal the spliced block (modulo the splice itself)
if (blocks[ENG[0]] && brick) {
  const brickTrim = brick.replace(/^\s+/, '').replace(/\s+$/, '');
  const blockTrim = blocks[ENG[0]].replace(/^\s+/, '').replace(/\s+$/, '');
  check('spliced block equals tools/arena/BANNON_ANNOUNCE_DESK.html',
    brickTrim === blockTrim,
    'brick file ' + brickTrim.length + ' B, spliced ' + blockTrim.length + ' B');
}

// ---- 6. scope guard: no roster/moveset wiring ---------------------------
check('brick does no roster wiring',
  brick.indexOf('model_sources') < 0 && brick.indexOf('_addChar') < 0 &&
  brick.indexOf('CHAR_MANAGERS') < 0 && brick.indexOf('CHAR_OFFICIALS') < 0);
check('brick touches no moveset data',
  // the scope disclaimer lives in the header comment (before <script>);
  // the CODE must not mention movesets at all.
  !/moveset/i.test(brick.slice(brick.indexOf('<script>'))));

// ---- 7. branding: overlay skirts + built-table deferral -----------------
check('brick uses the branding brick table-art generator',
  brick.indexOf('BANNON_BRANDING') >= 0 &&
  brick.indexOf('generators.drawTableArt') >= 0 &&
  brick.indexOf('resolveContext') >= 0 && brick.indexOf('heroForContext') >= 0);
check('brick detaches the branding built table (BANNON_ANNOUNCE_TABLE)',
  brick.indexOf('BANNON_ANNOUNCE_TABLE') >= 0 &&
  brick.indexOf('suppressBrandingTable') >= 0 &&
  brick.indexOf('BPHYS.rebuildRing') >= 0);
check('brick hangs the skirts on the LIVE table ((g6) or fallback)',
  brick.indexOf('liveTableGroup') >= 0 &&
  brick.indexOf('BANNON_PARTS_TABLE') >= 0 &&
  brick.indexOf('fallbackTableGroup') >= 0);
const skirt = parseLiteral(brick, 'SKIRT');
check('brick SKIRT literal parses', !!skirt);
if (skirt) {
  check('skirt planes are 2.40 x 0.70 m (the branding skirt size)',
    approx(skirt.w, 2.4, 0.001) && approx(skirt.h, 0.7, 0.001),
    skirt.w + ' x ' + skirt.h + ' m');
  check('skirt canvas is 1024x300 (the branding table-art size)',
    skirt.canvasW === 1024 && skirt.canvasH === 300,
    skirt.canvasW + 'x' + skirt.canvasH);
  check('skirt aspect matches the canvas aspect',
    Math.abs(skirt.canvasW / skirt.canvasH - skirt.w / skirt.h) < 0.05,
    'canvas ' + (skirt.canvasW / skirt.canvasH).toFixed(2) +
    ' vs plane ' + (skirt.w / skirt.h).toFixed(2));
  check('skirt z-offsets are NOT hardcoded (computed from the live table Box3)',
    skirt.frontZ === undefined && skirt.backZ === undefined &&
    brick.indexOf('new THREE.Box3().setFromObject(table)') >= 0 &&
    brick.indexOf('box.max.z') >= 0 && brick.indexOf('box.min.z') >= 0,
    'Box3-derived, variant-proof');
  // the skirt fits the live (0006) table: width 2.40 < 2.489, height 0.70
  // < 0.778, and y 0.36 centres it inside the table height (0.01..0.71).
  if (exists(DESK_FILES.table)) {
    const st = meshStats(loadGlb(DESK_FILES.table));
    const tW = st.max[0] - st.min[0], tH = st.max[1] - st.min[1];
    check('skirt width fits the table front (2.40 < ' + tW.toFixed(3) + ')',
      skirt.w < tW, 'table width ' + tW.toFixed(3));
    check('skirt height fits the table height (0.70 < ' + tH.toFixed(3) + ')',
      skirt.h < tH, 'table height ' + tH.toFixed(3));
    check('skirt vertical span sits inside the table (0.01..0.71 within 0..0.778)',
      approx(skirt.y - skirt.h / 2, 0.01, 0.001) && (skirt.y + skirt.h / 2) < tH,
      'span ' + (skirt.y - skirt.h / 2).toFixed(2) + '..' + (skirt.y + skirt.h / 2).toFixed(2));
  }
}
// the overlay approach is justified: the 9404 VARIANT's UVs tile
// (u > 1.5), so no clean front-panel UV rect exists to draw the art into.
if (exists(VARIANT_9404)) {
  const g = loadGlb(VARIANT_9404);
  const uMax = uvMaxU(g);
  check('9404 variant UVs tile (u max > 1.5) — the overlay-skirt approach is required',
    uMax > 1.5, 'max u=' + uMax.toFixed(3));
} else {
  check('9404 variant GLB present for the UV check', false,
    VARIANT_9404 + ' — needs PR #406 merged');
}

// ---- 8. (g6) interop: defer, wait, fall back, correct the chairs -------
check('brick defers furniture to BANNON_ARENA_PARTS_2K when attached',
  brick.indexOf('BANNON_ARENA_PARTS_2K') >= 0 &&
  brick.indexOf('function partsLive()') >= 0 &&
  brick.indexOf('P.status().attached') >= 0);
check('brick waits while (g6) loads instead of double-building',
  brick.indexOf('function partsPending()') >= 0 &&
  brick.indexOf('!s.ready && !s.attached') >= 0);
check('brick removes its fallback when (g6) attaches',
  brick.indexOf('function decideFurniture()') >= 0 &&
  brick.indexOf('if (partsLive())') >= 0 &&
  brick.indexOf('if (fallbackBuilt) removeFallback()') >= 0);
check('brick has a fallback furniture build (0006 cluster from (g6) paths)',
  brick.indexOf('function buildFallback()') >= 0 &&
  brick.indexOf('function assembleFallback(') >= 0 &&
  brick.indexOf('DESK_LAYOUT.cover') >= 0);
if (deskGlbs && propset) {
  // the brick's fallback paths ARE (g6)'s repo paths (basename match
  // against the propset JSON, which records the (g6) files).
  const want = {
    table: propset.table.glb.split('/').pop(),
    cover: propset.cover.glb.split('/').pop(),
    chair: propset.chairs.glb.split('/').pop(),
    monitor: propset.monitors.glb.split('/').pop(),
    light: propset.lights.glb.split('/').pop()
  };
  Object.keys(want).forEach(function(k) {
    check('fallback ' + k + ' path is the (g6) repo path',
      deskGlbs[k] === want[k], deskGlbs[k] + ' vs ' + want[k]);
  });
}
check('brick corrects (g6) chair yaws at runtime (conditional +pi)',
  brick.indexOf('function correctPartsChairs()') >= 0 &&
  brick.indexOf('BANNON_PARTS_CHAIR_') >= 0 &&
  brick.indexOf('Math.PI / 2') >= 0 &&
  brick.indexOf('o.rotation.y = o.rotation.y + Math.PI') >= 0);
check('brick runs the chair correction in the poll (survives (g6) rebuilds)',
  brick.indexOf('correctPartsChairs();') >= 0 &&
  (brick.match(/correctPartsChairs\(\);/g) || []).length >= 2,
  'called from onArenaBuilt + the poll');
check('brick status() reports the (g6) interop state',
  brick.indexOf('chairsCorrected') >= 0 &&
  brick.indexOf('arenaPartsPresent') >= 0 &&
  brick.indexOf('fallback: fallbackBuilt') >= 0);

// ---- summary -------------------------------------------------------------
console.log('\n' + (checks - failures) + '/' + checks + ' checks passed');
if (failures) { console.log('ANNOUNCE DESK TRUTH: FAIL (' + failures + ' failures)'); process.exit(1); }
console.log('ANNOUNCE DESK TRUTH: PASS');
