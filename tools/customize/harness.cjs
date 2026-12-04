// harness.cjs — node tests for the BANNON_CUSTOMIZE brick (logic + data
// wiring, with stubbed THREE/document/fetch). The browser proof
// (proof/proof.html + proof/shoot.cjs) covers the real GLB paths (part
// swap, texture compositing, face paint) that need a real renderer.
//
// Run: node tools/customize/harness.cjs
// Exit 0 = all checks pass.
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const WORKDIR = path.resolve(__dirname, '..', '..');

// ---- load the brick's <script> ----
const html = fs.readFileSync(path.join(WORKDIR, 'BANNON_CUSTOMIZE.html'), 'utf8');
const m = html.match(/<script>([\s\S]*)<\/script>/);
if (!m) { console.error('no <script> in BANNON_CUSTOMIZE.html'); process.exit(2); }
const script = m[1];

// ---- fetch stub: serve the REAL data files ----
const FILE_MAP = {
  'assets/creation/wwe2k26-customize-slots.json': path.join(WORKDIR, 'wwe2k26-customize-slots.json'),
  'assets/creation/wwe2k26-part-donors.json': path.join(WORKDIR, 'wwe2k26-part-donors.json'),
  'assets/creation/face-paint/registry.json': path.join(WORKDIR, 'face-paint-registry.json'),
  'assets/creation/wwe2k26-caw-parts.named.json':
    path.join(process.env.HOME, 'workspace/bannon-sdb-namepass/wwe2k26-caw-parts.named.json'),
  'assets/creation/wwe2k26-caw-parts.json':
    path.join(process.env.HOME, 'workspace/bannon-decrypted-wiring/repo/assets/creation/wwe2k26-caw-parts.json'),
};
function fakeFetch(url) {
  const file = FILE_MAP[url];
  if (!file || !fs.existsSync(file)) return Promise.resolve({ ok: false });
  return Promise.resolve({
    ok: true,
    json: () => Promise.resolve(JSON.parse(fs.readFileSync(file, 'utf8'))),
  });
}

// ---- Image stub: always fails (tests the image-load-failed paths) ----
class FakeImage {
  constructor() { this._src = ''; }
  set src(v) {
    this._src = v;
    setTimeout(() => { if (this.onerror) this.onerror(new Error('stub')); }, 0);
  }
  get src() { return this._src; }
}

// ---- localStorage stub ----
const store = new Map();
const fakeLocalStorage = {
  getItem: (k) => (store.has(k) ? store.get(k) : null),
  setItem: (k, v) => { store.set(k, String(v)); },
  removeItem: (k) => { store.delete(k); },
};

// ---- fake fighter meshes (for color/state tests) ----
function fakeMaterial(hex) {
  const mat = {
    color: {
      hex,
      setHex(h) { this.hex = h; },
      getHex() { return this.hex; },
    },
    clone() { return fakeMaterial(this.color.hex); },
  };
  return mat;
}
function fakeMesh(name, hex = 0xffffff) {
  return { name, isMesh: true, visible: true, userData: {}, material: fakeMaterial(hex),
    updateWorldMatrix() {}, worldToLocal(v) { return v; } };
}
function fakeScale() {
  return {
    _s: 1, x: 1, y: 1, z: 1,
    multiplyScalar(r) { this._s *= r; this.x *= r; this.y *= r; this.z *= r; },
    set(x, y, z) { this.x = x; this.y = y; this.z = z; },
    copy(v) { this.x = v.x; this.y = v.y; this.z = v.z; },
    clone() { return { x: this.x, y: this.y, z: this.z }; },
  };
}
function fakeFighter(meshNames) {
  const meshes = meshNames.map((n) => fakeMesh(n));
  return {
    name: 'Test Fighter',
    model: {
      traverse(cb) { meshes.forEach(cb); },
      _meshes: meshes,
      scale: fakeScale(),
      userData: {},
    },
    modelUrl: 'fake://fighter.glb',
  };
}
// Fighter with bones (for weight tests) + a morph-capable head mesh.
function fakeBone(name) {
  return { name, isBone: true, userData: {}, scale: fakeScale() };
}
function fakeFighterFull(meshNames, boneNames, morphDict) {
  const f = fakeFighter(meshNames);
  const bones = (boneNames || []).map(fakeBone);
  const all = f.model._meshes.concat(bones);
  f.model.traverse = (cb) => { all.forEach(cb); };
  f.model._bones = bones;
  if (morphDict) {
    const head = f.model._meshes.find((m) => m.name === 'M_Head');
    if (head) {
      head.morphTargetDictionary = morphDict;
      head.morphTargetInfluences = Object.keys(morphDict).map(() => 0);
    }
    f.model.userData.morphMap = {};
    Object.keys(morphDict).forEach((k) => { f.model.userData.morphMap[k] = true; });
    f.model.userData.morphNames = Object.keys(morphDict);
  }
  return f;
}

// ---- PS-2 stubs: synthetic skinned meshes for setPart fit checks ----
// Position attribute stub (getX/getY/getZ/setXYZ/count), enough for the
// brick's Box3/_fitTo/_pushOutOfBody math.
function fakePosAttr(pts) {
  const arr = pts.slice();
  return {
    count: arr.length / 3, needsUpdate: false,
    getX(i) { return arr[i * 3]; },
    getY(i) { return arr[i * 3 + 1]; },
    getZ(i) { return arr[i * 3 + 2]; },
    setXYZ(i, x, y, z) { arr[i * 3] = x; arr[i * 3 + 1] = y; arr[i * 3 + 2] = z; },
    _arr: arr,
  };
}
// Box corners around a centre (for head/body reference meshes).
function boxPts(cx, cy, cz, sx, sy, sz) {
  const out = [];
  for (const dx of [-1, 1]) for (const dy of [-1, 1]) for (const dz of [-1, 1])
    out.push(cx + dx * sx / 2, cy + dy * sy / 2, cz + dz * sz / 2);
  return out;
}
function fakeSkinnedMesh(name, pts, boneNames, skinValues) {
  const geo = {
    attributes: {
      position: fakePosAttr(pts),
      skinIndex: { array: new Uint8Array(skinValues), count: skinValues.length / 4, needsUpdate: false },
    },
    setAttribute(n, a) { this.attributes[n] = a; },
    computeBoundingSphere() {},
  };
  return { name, isMesh: true, isSkinnedMesh: true, visible: true,
    geometry: geo, skeleton: { bones: boneNames.map((n) => ({ name: n })) },
    bindMatrix: { copy() {} }, bindMatrixInverse: { copy() {} },
    castShadow: false, receiveShadow: false };
}
// The last donor mesh served by the stub GLTFLoader (for inspection).
let ps2Served = null;
// Synthetic donor scenes for the PS-2 fit/Uint16 checks. Donor head
// centre y=1.765, donor body centre y=0.845.
function ps2DonorScene(url) {
  const donorBones = ['J_Head', 'Hair_b11', 'J_Hips'];
  const head = fakeSkinnedMesh('M_Head', boxPts(0, 1.765, 0.02, 0.28, 0.39, 0.24),
    donorBones, [0, 0, 0, 0]);
  const body = fakeSkinnedMesh('M_Body', boxPts(0, 0.845, 0.02, 1.72, 1.69, 0.37),
    donorBones, [2, 2, 2, 2]);
  let part = null;
  if (url.indexOf('donor-mask') >= 0) {
    part = fakeSkinnedMesh('M_Mask', [0, 1.75, 0.10, -0.08, 1.85, 0.05, 0.08, 1.85, 0.05, 0, 1.95, 0.0],
      donorBones, [0, 0, 0, 0]);
  } else if (url.indexOf('donor-tights') >= 0) {
    part = fakeSkinnedMesh('M_Tights', [-0.1, 0.9, 0.1, 0.1, 0.9, 0.1, -0.1, 1.1, 0.05, 0.1, 1.1, 0.05],
      donorBones, [2, 2, 2, 2]);
  } else if (url.indexOf('donor-hair-u16') >= 0) {
    // Hair weighted to donor bone 1 (Hair_b11) — the target carries
    // Hair_b11 at index 276, so the remap must upgrade to Uint16.
    part = fakeSkinnedMesh('M_Hair', [0, 1.8, 0.0, 0, 1.9, 0.0],
      donorBones, [1, 0, 0, 0, 1, 1, 0, 0]);
  } else if (url.indexOf('donor-lash') >= 0) {
    // Small head part (lash-like): ~0.1m across vs the 0.4m head —
    // ratio < 0.4, so _fitTo must SKIP the push-out (which would
    // otherwise shove it centimetres outward, 2x its own size).
    part = fakeSkinnedMesh('M_transB_eyelash',
      [-0.05, 1.83, 0.13, 0.05, 1.83, 0.13, -0.04, 1.84, 0.14, 0.04, 1.84, 0.14],
      donorBones, [0, 0, 0, 0]);
  } else if (url.indexOf('donor-elbowpad-small') >= 0) {
    // PS-3: UNDERSIZED elbow pad (0.10 x 0.10 x 0.06) for the limb
    // push-out test — its corners sit at r~0.06 from the elbow axis
    // after the anchor, inside the r=0.09 test arm, so the push-out
    // must move them out to ~0.098. (Checked before donor-elbowpad:
    // this URL contains that substring.)
    const pb = ['J_Root', 'J_Hips', 'J_Elbow_R', 'H_Hip_R_OS1', 'J_Knee_R'];
    const skin = [];
    for (let vi = 0; vi < 8; vi++) skin.push(2, 2, 2, 2);
    part = fakeSkinnedMesh('M_R_Elbowpad',
      boxPts(-0.48, 1.48, 0.0, 0.10, 0.10, 0.06), pb, skin);
  } else if (url.indexOf('donor-elbowpad') >= 0) {
    // PS-3: elbow pad at the donor elbow, weighted to J_Elbow_R.
    // Donor body z-centre is 0.02; the pad sits at z=0. The target's
    // J_Elbow_R sits at z=0.06 (see the PS-3 target setup), so the
    // limb fit must shift the pad's z-centre to 0.06, not the
    // body-fit z (~-0.002).
    const pb = ['J_Root', 'J_Hips', 'J_Elbow_R', 'H_Hip_R_OS1', 'J_Knee_R'];
    const skin = [];
    for (let vi = 0; vi < 8; vi++) skin.push(2, 2, 2, 2);
    part = fakeSkinnedMesh('M_R_Elbowpad',
      boxPts(-0.48, 1.48, 0.0, 0.12, 0.18, 0.10), pb, skin);
  } else if (url.indexOf('donor-kneepad-orphan') >= 0) {
    // PS-3: pad weighted to a bone index that does not exist in the
    // donor skeleton — the limb anchor must no-op (no crash, no
    // shift) and the part keeps the body-centre fit.
    const pb = ['J_Root', 'J_Hips', 'J_Elbow_R', 'H_Hip_R_OS1', 'J_Knee_R'];
    const skin = [];
    for (let vi = 0; vi < 8; vi++) skin.push(9, 9, 9, 9);
    part = fakeSkinnedMesh('M_R_Elbowpad',
      boxPts(-0.48, 1.48, 0.0, 0.12, 0.18, 0.10), pb, skin);
  } else if (url.indexOf('donor-kneepad-chain') >= 0) {
    // PS-3: a dangling chain (not a pad) — the limb treatment must
    // SKIP it entirely (name contains 'chain'), keeping the PS-2
    // body fit. (Checked before donor-kneepad: substring.)
    const pb = ['J_Root', 'J_Hips', 'J_Elbow_R', 'H_Hip_R_OS1', 'J_Knee_R'];
    const skin = [];
    for (let vi = 0; vi < 8; vi++) skin.push(4, 4, 4, 4);
    part = fakeSkinnedMesh('M_L_Kneepad_Chain',
      boxPts(0.143, 0.57, 0.01, 0.10, 0.25, 0.06), pb, skin);
  } else if (url.indexOf('donor-kneepad') >= 0) {
    // PS-3: knee pad weighted DOMINANTLY to the hip helper
    // H_Hip_R_OS1 (6/8 verts, like the real CM Punk pad where the hip
    // helper outranks J_Knee_R) — the anchor must still pick J_Knee_R
    // by proximity to the fitted mesh centre. The hip helper sits at
    // z=-0.01, the knee at z=0.05: a 6cm difference, decisive.
    const pb = ['J_Root', 'J_Hips', 'J_Elbow_R', 'H_Hip_R_OS1', 'J_Knee_R'];
    const skin = [];
    for (let vi = 0; vi < 8; vi++) { const b = vi < 6 ? 3 : 4; skin.push(b, b, b, b); }
    part = fakeSkinnedMesh('M_R_Kneepad',
      boxPts(-0.143, 0.57, 0.01, 0.14, 0.20, 0.09), pb, skin);
  } else return null;
  ps2Served = part;
  const meshes = [head, body, part];
  return { scene: { traverse(fn) { meshes.forEach(fn); } } };
}
// Target fighter with head/body reference meshes (head centre y=1.80,
// body centre y=0.90 — deliberately offset from the donor's, so the fit
// visibly moves the part) and a skeleton with the named bones.
function ps2TargetFighter(boneNames) {
  const head = fakeSkinnedMesh('M_Head', boxPts(0, 1.80, 0.02, 0.30, 0.40, 0.25),
    boneNames, [0, 0, 0, 0]);
  const body = fakeSkinnedMesh('M_Body', boxPts(0, 0.90, 0.02, 1.80, 1.70, 0.40),
    boneNames, [0, 0, 0, 0]);
  const bones = boneNames.map((n) => ({ name: n, isBone: true }));
  const all = [head, body].concat(bones);
  const f = {
    name: 'PS2 Target',
    model: {
      traverse(cb) { all.forEach(cb); },
      _meshes: [head, body],
      scale: fakeScale(),
      userData: {},
      add(o) { o.parent = f.model; f.model._meshes.push(o); all.push(o); },
      remove(o) { const i = f.model._meshes.indexOf(o); if (i >= 0) f.model._meshes.splice(i, 1); },
    },
    modelUrl: 'fake://ps2-target.glb',
  };
  return f;
}
function meshCentreY(mesh) {
  const p = mesh.geometry.attributes.position;
  let s = 0;
  for (let i = 0; i < p.count; i++) s += p.getY(i);
  return s / p.count;
}
// Bounds centre (min/max midpoint) of a mesh — the convention _fitTo
// and _anchorLimb use.
function meshBoxCentre(mesh) {
  const p = mesh.geometry.attributes.position;
  let mnx = Infinity, mny = Infinity, mnz = Infinity;
  let mxx = -Infinity, mxy = -Infinity, mxz = -Infinity;
  for (let i = 0; i < p.count; i++) {
    const x = p.getX(i), y = p.getY(i), z = p.getZ(i);
    if (x < mnx) mnx = x; if (x > mxx) mxx = x;
    if (y < mny) mny = y; if (y > mxy) mxy = y;
    if (z < mnz) mnz = z; if (z > mxz) mxz = z;
  }
  return { x: (mnx + mxx) / 2, y: (mny + mxy) / 2, z: (mnz + mxz) / 2 };
}

// ---- sandbox ----
const sandbox = {
  console,
  setTimeout, clearTimeout, Promise, JSON, WeakMap, WeakSet, Map, Set,
  fetch: fakeFetch,
  Image: FakeImage,
  document: {
    createElement: () => ({
      width: 0, height: 0,
      getContext: () => ({
        drawImage() {}, save() {}, restore() {}, translate() {}, rotate() {},
        globalAlpha: 1,
      }),
    }),
  },
  window: null,
  THREE: undefined,
};
sandbox.window = sandbox;
sandbox.localStorage = fakeLocalStorage;
vm.createContext(sandbox);
vm.runInContext(script, sandbox);

const B = sandbox.window.BANNON_CUSTOMIZE;

let passed = 0, failed = 0;
const failures = [];
function check(name, cond, extra) {
  if (cond) { passed++; console.log('  PASS ' + name); }
  else {
    failed++;
    failures.push(name);
    console.log('  FAIL ' + name + (extra !== undefined ? ' — ' + JSON.stringify(extra) : ''));
  }
}

(async () => {
  console.log('== brick loads ==');
  check('brick registered', !!B);
  check('version set', B && B.version === '1.6.0', B && B.version);
  check('enabled by default', B && B.enabled === true);
  check('kill switch blocks setColor', (() => {
    B.enabled = false;
    const r = B.setColor(fakeFighter(['M_Tights']), 'M_Tights', 0xff0000);
    B.enabled = true;
    return r.ok === false && r.reason === 'disabled';
  })());

  console.log('== loadData (real files) ==');
  const status = await B.loadData();
  check('loadData resolves', !!status);
  check('catalog source is named', B.catalogSource === 'named', B.catalogSource);
  check('catalog has 14,440 parts', B.catalog && B.catalog.parts.length === 14440,
    B.catalog && B.catalog.parts.length);
  check('slots loaded (54 categories)', B.slots && Object.keys(B.slots.slots).length === 54,
    B.slots && Object.keys(B.slots.slots).length);
  check('donors loaded (50 mesh names)', B.donors && Object.keys(B.donors.donors).length === 50,
    B.donors && Object.keys(B.donors.donors).length);
  check('paint registry loaded (32 designs)', B.paintDesigns && B.paintDesigns.designs.length === 32,
    B.paintDesigns && B.paintDesigns.designs.length);
  check('loadData is cached (same promise)', B.loadData() === B._dataPromise);

  console.log('== catalog queries ==');
  const cats = B.listCategories();
  check('listCategories returns 54', cats.length === 54, cats.length);
  const tights = cats.find((c) => c.cat === 'TIGHTS');
  check('TIGHTS category: mesh kind, 612 parts',
    tights && tights.kind === 'mesh' && tights.partCount === 612, tights);
  const facePaintCat = cats.find((c) => c.cat === 'FACE_PAINT');
  check('FACE_PAINT category: texture kind, 270 parts',
    facePaintCat && facePaintCat.kind === 'texture' && facePaintCat.partCount === 270, facePaintCat);
  const page = B.listParts('HAIR', { limit: 5 });
  check('listParts HAIR: total 734, page 5', page.total === 734 && page.parts.length === 5, page);
  check('listParts respects offset', B.listParts('HAIR', { offset: 10, limit: 3 }).parts.length === 3);
  const found = B.searchParts('Hair 015', 5);
  check('searchParts finds "Hair 015"', found.length >= 1 && found[0].name === 'Hair 015', found[0]);
  // NOTE: the SDB display number is NOT the cas_id number — "Hair 015"
  // is cas_hair_01047. Display names are not unique either (two "Hair 015"
  // records exist, one verified, one not).
  const part = B.getPart('cas_hair_01047');
  check('getPart by cas_id', part && part.name === 'Hair 015', part);
  check('getPart unknown returns null', B.getPart('cas_nope_99999') === null);
  const slot = B.slotFor('TIGHTS');
  check('slotFor TIGHTS lists M_Tights', slot && slot.meshes && slot.meshes.includes('M_Tights'), slot);
  check('slotFor unknown returns null', B.slotFor('NOPE') === null);
  const donors = B.donorsFor('M_Tights');
  check('donorsFor M_Tights non-empty', donors.length > 0, donors.length);
  check('donorsFor unknown empty', B.donorsFor('M_Nope').length === 0);
  const verified = B.donorsFor('M_Tights', { verifiedOnly: true });
  check('donorsFor verifiedOnly filters', verified.length <= donors.length &&
    verified.every((d) => d.verified_on_web_upgrade));
  const paints = B.listPaintDesigns();
  check('listPaintDesigns returns 32', paints.length === 32, paints.length);
  check('paint design vpw2_02 present', paints.some((p) => p.id === 'vpw2_02'));

  console.log('== colors (stubbed fighter) ==');
  const f = fakeFighter(['M_Tights', 'M_Body', 'M_Head']);
  check('meshesOn lists 3', B.meshesOn(f).length === 3, B.meshesOn(f));
  const col = B.setColor(f, 'M_Tights', 0xff00ff);
  check('setColor by mesh name ok', col.ok === true && col.meshes[0] === 'M_Tights', col);
  check('color applied to the mesh',
    f.model._meshes[0].material.color.getHex() === 0xff00ff);
  check('other meshes untouched', f.model._meshes[1].material.color.getHex() === 0xffffff);
  check('setColor by category ok', B.setColor(f, 'TIGHTS', '#00ff00').ok === true);
  check('setColor bad color rejected', B.setColor(f, 'M_Tights', 'not-a-color').ok === false);
  check('setColor unknown slot rejected', B.setColor(f, 'M_Nope', 0xff0000).ok === false);
  check('setColor category with no mesh on model rejected',
    B.setColor(fakeFighter(['M_Body']), 'TIGHTS', 0xff0000).ok === false);
  const reset = B.resetColor(f, 'M_Tights');
  check('resetColor ok', reset.ok === true);
  check('color restored after reset', f.model._meshes[0].material.color.getHex() === 0xffffff);

  console.log('== hidden swapped-out meshes (proof re-run 2026-11-22) ==');
  // After a part swap, the fighter's own mesh (hidden) and the donor mesh
  // (visible) share a name. Ops must hit the VISIBLE mesh only — a logo
  // landed on the hidden singlet's texture before this fix (ok:true,
  // nothing visible).
  const fSwap = fakeFighter(['M_Outfit', 'M_Outfit']);
  const origOutfit = fSwap.model._meshes[0];
  const donorOutfit = fSwap.model._meshes[1];
  origOutfit.visible = false; // swapped out, hidden by setPart
  check('_findMeshes skips hidden meshes by default',
    B._findMeshes(fSwap, ['M_Outfit']).length === 1 &&
    B._findMeshes(fSwap, ['M_Outfit'])[0] === donorOutfit);
  check('_findMeshes includeHidden returns both',
    B._findMeshes(fSwap, ['M_Outfit'], true).length === 2);
  const colSwap = B.setColor(fSwap, 'M_Outfit', 0x112233);
  check('setColor tints only the visible donor mesh',
    colSwap.ok === true &&
    donorOutfit.material.color.getHex() === 0x112233 &&
    origOutfit.material.color.getHex() === 0xffffff);
  // Pre-swap tint on the original: tint while visible, hide, reset must
  // restore the hidden original too (or the tint reappears on removePart).
  const fSwap2 = fakeFighter(['M_Outfit']);
  B.setColor(fSwap2, 'M_Outfit', 0x445566);
  fSwap2.model._meshes[0].visible = false;
  B.resetColor(fSwap2, 'M_Outfit');
  check('resetColor restores a hidden pre-swap tint',
    fSwap2.model._meshes[0].material.color.getHex() === 0xffffff);

  console.log('== state / save / load ==');
  const f2 = fakeFighter(['M_Tights']);
  B.setColor(f2, 'M_Tights', 0x123456);
  const st = B.getCustomization(f2);
  check('getCustomization is a deep copy',
    st && st.colors.M_Tights === 0x123456 && st !== f2._customize, st);
  check('getCustomization is JSON-safe', (() => {
    try { JSON.parse(JSON.stringify(st)); return true; } catch (e) { return false; }
  })());
  check('saveCustomization writes localStorage', B.saveCustomization('LOCOMOTIVE', f2) === true);
  const loaded = B.loadCustomization('locomotive');
  check('loadCustomization reads back (case-insensitive key)',
    loaded && loaded.colors.M_Tights === 0x123456, loaded);
  check('loadCustomization unknown key null', B.loadCustomization('NOPE') === null);

  console.log('== part-swap failure paths (no THREE) ==');
  const noLoader = await B.setPart(fakeFighter(['M_Tights']), 'TIGHTS', 'fake://donor.glb');
  check('setPart without THREE.GLTFLoader -> no-loader', noLoader.reason === 'no-loader', noLoader);
  const badArgs = await B.setPart(null, 'TIGHTS', 'fake://donor.glb');
  check('setPart null fighter -> bad-args', badArgs.reason === 'bad-args', badArgs);
  const notMesh = await B.setPart(fakeFighter(['M_Head']), 'FACE_PAINT', 'fake://donor.glb');
  check('setPart texture category -> not-a-mesh-category', notMesh.reason === 'not-a-mesh-category', notMesh);
  check('removePart with no part -> no-such-part',
    B.removePart(fakeFighter(['M_Tights']), 'TIGHTS').reason === 'no-such-part');

  console.log('== paint / logo failure paths (stubbed Image) ==');
  const paintFail = await B.setFacePaint(fakeFighter(['M_Head']), 'vpw2_02');
  check('setFacePaint with failing image -> paint-load-failed',
    paintFail.reason === 'paint-load-failed', paintFail);
  const logoFail = await B.addLogo(fakeFighter(['M_Tights']), 'M_Tights', 'fake://logo.png');
  check('addLogo with failing image -> image-load-failed',
    logoFail.reason === 'image-load-failed', logoFail);
  check('getFacePaint null when no paint', B.getFacePaint(fakeFighter(['M_Head'])) === null);
  check('setPaintOpacity with no paint -> no-paint',
    B.setPaintOpacity(fakeFighter(['M_Head']), 0.5).reason === 'no-paint');
  check('clearFacePaint with no paint -> no-paint',
    B.clearFacePaint(fakeFighter(['M_Head'])).reason === 'no-paint');

  console.log('== beards (PS-7) ==');
  check('beardStyles has 4 styles',
    B.beardStyles && Object.keys(B.beardStyles).length === 4, B.beardStyles && Object.keys(B.beardStyles));
  check('beard style rects are valid UV boxes', (() => {
    return Object.values(B.beardStyles).every((s) =>
      s.file && s.file.endsWith('.png') && s.label && s.rect &&
      s.rect.u0 >= 0 && s.rect.u0 < s.rect.u1 && s.rect.u1 <= 1 &&
      s.rect.v0 >= 0 && s.rect.v0 < s.rect.v1 && s.rect.v1 <= 1);
  })(), B.beardStyles);
  check('listBeardStyles returns 4 with labels',
    B.listBeardStyles().length === 4 &&
    B.listBeardStyles().every((s) => s.id && s.name && s.file && s.rect), B.listBeardStyles());
  check('beardNaturalTint is a valid hex color',
    B._parseHexColor(B.beardNaturalTint) !== null, B.beardNaturalTint);
  check('_parseHexColor parses #rrggbb, #rgb, rejects junk', (() => {
    const a = B._parseHexColor('#808080');
    const b = B._parseHexColor('#fff');
    return a && Math.abs(a[0] - 128 / 255) < 1e-9 &&
      b && b[0] === 1 && b[1] === 1 && b[2] === 1 &&
      B._parseHexColor('nope') === null && B._parseHexColor(null) === null;
  })());
  check('_tintImageData tints by relative luminance, keeps alpha', (() => {
    // lum 0.25 grey + #808080 tint -> half the tint (64), alpha untouched.
    const d1 = new Uint8ClampedArray([64, 64, 64, 200]);
    B._tintImageData(d1, '#808080');
    // lum 0.5 grey + #ff0000 -> full red (clamped), green/blue zero.
    const d2 = new Uint8ClampedArray([128, 128, 128, 255]);
    B._tintImageData(d2, '#ff0000');
    // lum 0.5 grey + #808080 -> the tint itself (within rounding).
    const d3 = new Uint8ClampedArray([128, 128, 128, 255]);
    B._tintImageData(d3, '#808080');
    return d1[0] === 64 && d1[3] === 200 &&
      d2[0] === 255 && d2[1] === 0 && d2[2] === 0 &&
      Math.abs(d3[0] - 128) <= 1 && d3[3] === 255;
  })());
  const beardBadArgs = await B.addBeard(fakeFighter(['M_Head']), null);
  check('addBeard null style -> bad-args', beardBadArgs.reason === 'bad-args', beardBadArgs);
  const beardBadColor = await B.addBeard(fakeFighter(['M_Head']), 'full', { color: 'nope' });
  check('addBeard invalid color -> bad-args', beardBadColor.reason === 'bad-args', beardBadColor);
  const beardFail = await B.addBeard(fakeFighter(['M_Head']), 'full');
  check('addBeard with failing image -> beard-load-failed',
    beardFail.reason === 'beard-load-failed', beardFail);
  check('getBeard null when no beard', B.getBeard(fakeFighter(['M_Head'])) === null);
  check('removeBeard with no beard -> no-beard',
    B.removeBeard(fakeFighter(['M_Head'])).reason === 'no-beard');
  check('_layersForMesh orders beard under paint under logos', (() => {
    const f = fakeFighter(['M_Head']);
    const st = B._state(f);
    const beardImg = { tag: 'beard' }, paintImg = { tag: 'paint' }, logoImg = { tag: 'logo' };
    st.beard = { style: 'full', _image: beardImg, _rect: { u0: 0.2, v0: 0.4, u1: 0.8, v1: 0.75 }, opacity: 1 };
    st.facePaint = { paintId: 'x', _image: paintImg, _rect: { u0: 0.25, v0: 0.25, u1: 0.75, v1: 0.75 }, opacity: 1 };
    st.logos.M_Head = [{ _image: logoImg, u: 0.5, v: 0.5, w: 0.1, h: 0.1 }];
    const layers = B._layersForMesh(f, 'M_Head');
    return layers.length === 3 && layers[0].image === beardImg &&
      layers[1].image === paintImg && layers[2].image === logoImg;
  })());
  check('getBeard returns public fields only (no _image/_rect)', (() => {
    const f = fakeFighter(['M_Head']);
    B._state(f).beard = { style: 'goatee', color: '#8a8378', url: 'x.png', opacity: 0.9,
      _image: {}, _rect: { u0: 0, v0: 0, u1: 1, v1: 1 } };
    const g = B.getBeard(f);
    return g && g.style === 'goatee' && g.color === '#8a8378' &&
      !('_image' in g) && !('_rect' in g);
  })());
  check('removeBeard clears the beard', (() => {
    const f = fakeFighter(['M_Head']);
    B._state(f).beard = { style: 'full', _image: {}, _rect: {} };
    const r = B.removeBeard(f);
    return r.ok === true && B.getBeard(f) === null;
  })());
  check('applyCustomization round-trips beard state (images stripped)', await (async () => {
    const f = fakeFighter(['M_Head']);
    await B.applyCustomization(f, {
      parts: {}, colors: {}, logos: {}, facePaint: null,
      beard: { style: 'full', color: '#8a8378', url: 'assets/creation/beards/beard_full_punk.png', opacity: 0.9 },
    });
    const st = B._state(f);
    // Re-apply fails the image load under the stub, but the state
    // survives with _image/_rect stripped (no crash, no leak).
    return st.beard && st.beard.style === 'full' && st.beard.color === '#8a8378' &&
      !st.beard._image && !st.beard._rect;
  })());
  check('reset clears the beard', (() => {
    const f = fakeFighter(['M_Head']);
    B._state(f).beard = { style: 'full', _image: {}, _rect: {} };
    B.reset(f);
    return B.getBeard(f) === null;
  })());
  check('_restoreCombinations restores a hidden card', (() => {
    const f = fakeFighter(['M_Head', 'M_Combinations']);
    const combo = f.model._meshes.find((m) => m.name === 'M_Combinations');
    combo.visible = false;
    B._state(f).beard = { style: 'full', _hidCombinations: true };
    const r = B._restoreCombinations(f);
    return r === true && combo.visible === true;
  })());
  check('_restoreCombinations no-ops without the flag', (() => {
    const f = fakeFighter(['M_Head', 'M_Combinations']);
    const combo = f.model._meshes.find((m) => m.name === 'M_Combinations');
    combo.visible = false;
    B._state(f).beard = { style: 'full' };
    const r = B._restoreCombinations(f);
    return r === false && combo.visible === false;
  })());
  check('removeBeard restores the hidden card', (() => {
    const f = fakeFighter(['M_Head', 'M_Combinations']);
    const combo = f.model._meshes.find((m) => m.name === 'M_Combinations');
    combo.visible = false;
    B._state(f).beard = { style: 'full', _hidCombinations: true };
    const r = B.removeBeard(f);
    return r.ok === true && combo.visible === true && B.getBeard(f) === null;
  })());
  check('reset restores the hidden card', (() => {
    const f = fakeFighter(['M_Head', 'M_Combinations']);
    const combo = f.model._meshes.find((m) => m.name === 'M_Combinations');
    combo.visible = false;
    B._state(f).beard = { style: 'full', _hidCombinations: true };
    B.reset(f);
    return combo.visible === true && B.getBeard(f) === null;
  })());

  console.log('== attires (no model sources loaded) ==');
  check('listAttires empty without BANNON_MODEL_SOURCES', B.listAttires('LOCOMOTIVE').length === 0);
  const fAtt = fakeFighter(['M_Body']);
  const att = B.setAttire(fAtt, 'LOCOMOTIVE', 'assets/models/x.glb');
  check('setAttire with direct URL ok, not loaded (no engine)', att.ok === true && att.loaded === false, att);
  check('setAttire recorded in state',
    B.getCustomization(fAtt).attire && B.getCustomization(fAtt).attire.glb === 'assets/models/x.glb',
    B.getCustomization(fAtt));

  console.log('== applyShapeMorphs wrap ==');
  sandbox.window.applyShapeMorphs = function () { sandbox.window.__origCalled = true; };
  vm.runInContext(script, sandbox); // re-run: brick is idempotent (returns early)...
  check('brick re-run is idempotent', sandbox.window.BANNON_CUSTOMIZE === B);
  // ...so test the wrap on a fresh context instead
  const sb2 = {
    console, setTimeout, clearTimeout, Promise, JSON, WeakMap, WeakSet, Map, Set,
    fetch: fakeFetch, Image: FakeImage,
    document: sandbox.document,
    window: null, THREE: undefined,
  };
  sb2.window = sb2;
  sb2.localStorage = fakeLocalStorage;
  let origCalls = 0;
  sb2.window.applyShapeMorphs = function () { origCalls++; };
  vm.createContext(sb2);
  vm.runInContext(script, sb2);
  const B2 = sb2.window.BANNON_CUSTOMIZE;
  check('wrap installed (marker)', sb2.window.applyShapeMorphs.__customize === true);
  const f3 = fakeFighter(['M_Tights']);
  sb2.window.applyShapeMorphs(f3);
  check('wrap calls the original', origCalls === 1, origCalls);
  check('wrap with no customize state is a no-op (no crash)', true);

  console.log('== name / keys / regions / providers (no engine) ==');
  const fN = fakeFighter(['M_Body']);
  check('setName ok', B.setName(fN, '  New Name  ').name === 'New Name' && fN.name === 'New Name');
  check('getName returns the edit', B.getName(fN) === 'New Name');
  check('setName rejects empty', B.setName(fN, '   ').reason === 'bad-name');
  check('setName truncates to 40 chars', B.setName(fN, 'x'.repeat(50)).name.length === 40);
  check('reset restores the original name', (() => {
    B.reset(fN);
    return fN.name === 'Test Fighter' && B.getCustomization(fN).name === null;
  })(), fN.name);
  check('listFaceKeys returns 18', B.listFaceKeys().length === 18, B.listFaceKeys().length);
  check('face key faceJawW maps to Jaw_Width',
    B.listFaceKeys().find((k) => k.key === 'faceJawW').morph === 'Jaw_Width');
  check('listBodyKeys returns 22 (18 + 4 proportions)', B.listBodyKeys().length === 22,
    B.listBodyKeys().length);
  check('body key muscularity is a 0..1 slider',
    B.listBodyKeys().find((k) => k.key === 'muscularity').slider01 === true);
  check('listBodyRegions builtin returns 12, none live',
    B.listBodyRegions().length === 12 &&
    B.listBodyRegions().every((r) => r.liveGeometry === false && r.source === 'builtin'));
  check('setBodyBlend without #268 -> body-morphs-not-loaded',
    B.setBodyBlend(fN, 'Body_Chyna', 0.5).reason === 'body-morphs-not-loaded');
  check('registerProvider ok', B.registerProvider('face', { name: 'testprov' }) === true);
  check('status reports providers', B.status().providers.face === 1, B.status().providers);

  console.log('== v1.1 engine-stub context (THREE + DNA bridge + #268 stub) ==');
  // Fresh context with a stubbed engine: Box3, DNA_TO_MORPH, a bridge
  // applyShapeMorphs, __targetHeightFor + fighterFor, BANNON_BODY_MORPHS.
  const sb3 = {
    console, setTimeout, clearTimeout, Promise, JSON, WeakMap, WeakSet, Map, Set,
    Uint8Array, Uint16Array, // the brick's instanceof/new use these (same realm as the stubs)
    fetch: fakeFetch, Image: FakeImage,
    document: sandbox.document,
    window: null,
    THREE: {
      Box3: class {
        setFromObject(o) {
          if (o.geometry && o.geometry.attributes && o.geometry.attributes.position) {
            const p = o.geometry.attributes.position;
            let x0 = Infinity, y0 = Infinity, z0 = Infinity;
            let x1 = -Infinity, y1 = -Infinity, z1 = -Infinity;
            for (let i = 0; i < p.count; i++) {
              const x = p.getX(i), y = p.getY(i), z = p.getZ(i);
              if (x < x0) x0 = x; if (x > x1) x1 = x;
              if (y < y0) y0 = y; if (y > y1) y1 = y;
              if (z < z0) z0 = z; if (z > z1) z1 = z;
            }
            this.min = { x: x0, y: y0, z: z0 };
            this.max = { x: x1, y: y1, z: z1 };
          } else {
            // Model height 1.8m at scale 1 (the stub scale tracks _s).
            this.max = { y: 1.8 * (o.scale ? o.scale._s : 1) };
            this.min = { y: 0 };
          }
          return this;
        }
        getSize(t) {
          t.x = (this.max.x || 0) - (this.min.x || 0);
          t.y = (this.max.y || 0) - (this.min.y || 0);
          t.z = (this.max.z || 0) - (this.min.z || 0);
          return t;
        }
        getCenter(t) {
          t.x = ((this.max.x || 0) + (this.min.x || 0)) / 2;
          t.y = ((this.max.y || 0) + (this.min.y || 0)) / 2;
          t.z = ((this.max.z || 0) + (this.min.z || 0)) / 2;
          return t;
        }
      },
      Vector3: class {
        constructor(x = 0, y = 0, z = 0) { this.x = x; this.y = y; this.z = z; }
        clone() { return new this.constructor(this.x, this.y, this.z); }
        copy(v) { this.x = v.x; this.y = v.y; this.z = v.z; return this; }
        sub(v) { this.x -= v.x; this.y -= v.y; this.z -= v.z; return this; }
        lengthSq() { return this.x * this.x + this.y * this.y + this.z * this.z; }
        normalize() {
          const l = Math.sqrt(this.lengthSq()) || 1;
          this.x /= l; this.y /= l; this.z /= l; return this;
        }
        distanceTo(v) {
          const dx = this.x - v.x, dy = this.y - v.y, dz = this.z - v.z;
          return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
      },
      Matrix4: class {
        // PS-3: minimal Matrix4 (copy/invert/getInverse) so
        // _jointBindPos can invert boneInverses. The invert is the
        // standard adjugate/determinant 4x4 inversion (column-major),
        // verified standalone: |M x M^-1 - I| < 1e-12 over 30 random
        // matrices (see /tmp/m4test.js).
        constructor() { this.elements = [1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]; }
        copy(m) { for (let i = 0; i < 16; i++) this.elements[i] = m.elements[i]; return this; }
        // PS-6: faithful three set() — row-major args stored
        // column-major (the old stub stored args verbatim, which
        // misplaces the translation: set() with a translation put it
        // at elements[7] instead of [13]).
        set(n11, n12, n13, n14, n21, n22, n23, n24, n31, n32, n33, n34, n41, n42, n43, n44) {
          const te = this.elements;
          te[0] = n11; te[4] = n12; te[8] = n13; te[12] = n14;
          te[1] = n21; te[5] = n22; te[9] = n23; te[13] = n24;
          te[2] = n31; te[6] = n32; te[10] = n33; te[14] = n34;
          te[3] = n41; te[7] = n42; te[11] = n43; te[15] = n44;
          return this;
        }
        // PS-6: column-major 4x4 multiply (this = this x m), for the
        // flipped-frame IBM conjugation (IBM_t = IBM_d x F).
        multiply(m) {
          const ae = this.elements, be = m.elements, te = new Array(16);
          for (let c = 0; c < 4; c++) {
            for (let r = 0; r < 4; r++) {
              let s = 0;
              for (let k = 0; k < 4; k++) s += ae[k * 4 + r] * be[c * 4 + k];
              te[c * 4 + r] = s;
            }
          }
          for (let i = 0; i < 16; i++) this.elements[i] = te[i];
          return this;
        }
        getInverse(m) { return this.copy(m).invert(); }
        invert() {
          const te = this.elements, me = te.slice();
          const n11 = me[0], n21 = me[1], n31 = me[2], n41 = me[3];
          const n12 = me[4], n22 = me[5], n32 = me[6], n42 = me[7];
          const n13 = me[8], n23 = me[9], n33 = me[10], n43 = me[11];
          const n14 = me[12], n24 = me[13], n34 = me[14], n44 = me[15];
          const t11 = n23 * n34 * n42 - n24 * n33 * n42 + n24 * n32 * n43 - n22 * n34 * n43 - n23 * n32 * n44 + n22 * n33 * n44;
          const t12 = n14 * n33 * n42 - n13 * n34 * n42 - n14 * n32 * n43 + n12 * n34 * n43 + n13 * n32 * n44 - n12 * n33 * n44;
          const t13 = n13 * n24 * n42 - n14 * n23 * n42 + n14 * n22 * n43 - n12 * n24 * n43 - n13 * n22 * n44 + n12 * n23 * n44;
          const t14 = n14 * n23 * n32 - n13 * n24 * n32 - n14 * n22 * n33 + n12 * n24 * n33 + n13 * n22 * n34 - n12 * n23 * n34;
          const det = n11 * t11 + n21 * t12 + n31 * t13 + n41 * t14;
          if (det === 0) return this.set(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
          const d = 1 / det;
          te[0] = t11 * d;
          te[1] = (n24 * n33 * n41 - n23 * n34 * n41 - n24 * n31 * n43 + n21 * n34 * n43 + n23 * n31 * n44 - n21 * n33 * n44) * d;
          te[2] = (n22 * n34 * n41 - n24 * n32 * n41 + n24 * n31 * n42 - n21 * n34 * n42 - n22 * n31 * n44 + n21 * n32 * n44) * d;
          te[3] = (n23 * n32 * n41 - n22 * n33 * n41 - n23 * n31 * n42 + n21 * n33 * n42 + n22 * n31 * n43 - n21 * n32 * n43) * d;
          te[4] = t12 * d;
          te[5] = (n13 * n34 * n41 - n14 * n33 * n41 + n14 * n31 * n43 - n11 * n34 * n43 - n13 * n31 * n44 + n11 * n33 * n44) * d;
          te[6] = (n14 * n32 * n41 - n12 * n34 * n41 - n14 * n31 * n42 + n11 * n34 * n42 + n12 * n31 * n44 - n11 * n32 * n44) * d;
          te[7] = (n12 * n33 * n41 - n13 * n32 * n41 + n13 * n31 * n42 - n11 * n33 * n42 - n12 * n31 * n43 + n11 * n32 * n43) * d;
          te[8] = t13 * d;
          te[9] = (n14 * n23 * n41 - n13 * n24 * n41 - n14 * n21 * n43 + n11 * n24 * n43 + n13 * n21 * n44 - n11 * n23 * n44) * d;
          te[10] = (n12 * n24 * n41 - n14 * n22 * n41 + n14 * n21 * n42 - n11 * n24 * n42 - n12 * n21 * n44 + n11 * n22 * n44) * d;
          te[11] = (n13 * n22 * n41 - n12 * n23 * n41 - n13 * n21 * n42 + n11 * n23 * n42 + n12 * n21 * n43 - n11 * n22 * n43) * d;
          te[12] = t14 * d;
          te[13] = (n13 * n24 * n31 - n14 * n23 * n31 + n14 * n21 * n33 - n11 * n24 * n33 - n13 * n21 * n34 + n11 * n23 * n34) * d;
          te[14] = (n14 * n22 * n31 - n12 * n24 * n31 - n14 * n21 * n32 + n11 * n24 * n32 + n12 * n21 * n34 - n11 * n22 * n34) * d;
          te[15] = (n12 * n23 * n31 - n13 * n22 * n31 + n13 * n21 * n32 - n11 * n23 * n32 - n12 * n21 * n33 + n11 * n22 * n33) * d;
          return this;
        }
      },
      Raycaster: class {
        constructor(origin, direction) { this.origin = origin; this.direction = direction; this.far = Infinity; }
        intersectObject(mesh) { return mesh.__rayHits || []; }
      },
      BufferAttribute: class {
        constructor(array, itemSize) {
          this.array = array; this.itemSize = itemSize;
          this.count = array.length / itemSize; this.needsUpdate = false;
        }
      },
      // PS-6: minimal Quaternion + Bone so _copyHairChain can run in
      // the sandbox (new THREE.Bone, position/quaternion/scale copy,
      // parent add/remove). sb3 is fully initialized by the time any
      // Bone is constructed, so the constructor's sb3.THREE lookups
      // are safe.
      Quaternion: class {
        constructor(x = 0, y = 0, z = 0, w = 1) { this.x = x; this.y = y; this.z = z; this.w = w; }
        copy(q) { this.x = q.x; this.y = q.y; this.z = q.z; this.w = q.w; return this; }
        clone() { return new this.constructor(this.x, this.y, this.z, this.w); }
      },
      Bone: class {
        constructor() {
          this.name = ''; this.isBone = true; this.parent = null; this.children = [];
          this.position = new sb3.THREE.Vector3();
          this.quaternion = new sb3.THREE.Quaternion();
          this.scale = fakeScale();
          this.userData = {};
          // PS-6: identity world matrix (the stub never updates it),
          // so the IBM recompute in _copyHairChain step 6 writes the
          // identity — the inverse of the stub's world bind.
          this.matrixWorld = new sb3.THREE.Matrix4();
        }
        add(child) { child.parent = this; this.children.push(child); return this; }
        remove(child) {
          const i = this.children.indexOf(child);
          if (i >= 0) { this.children.splice(i, 1); child.parent = null; }
          return this;
        }
      },
      GLTFLoader: class {
        load(url, onLoad, onProgress, onError) {
          // 'empty' URLs load an empty scene (donor-has-no-such-mesh);
          // PS-6 donor URLs load synthetic chained-hair scenes;
          // PS-2 donor URLs load synthetic donor scenes (fit checks);
          // everything else fails to load (donor-load-failed).
          if (String(url).indexOf('empty') >= 0) onLoad({ scene: { traverse() {} } });
          else if (String(url).indexOf('donor-') >= 0) onLoad(ps6DonorScene(String(url)) || ps2DonorScene(String(url)));
          else if (onError) onError(new Error('stub load failed'));
        }
      },
    },
  };
  sb3.window = sb3;
  sb3.localStorage = fakeLocalStorage;
  sb3.window.DNA_TO_MORPH = {
    faceJawW: 'Jaw_Width', chest: 'Chest_Size', muscularity: 'Body_Muscular',
    bodyFat: 'Body_Gut', waist: 'Waist_Size',
  };
  sb3.window.applyShapeMorphs = function (f) {
    // Simulate the engine DNA bridge: shape keys -> shapeMorphs for
    // morphs the model actually carries.
    const ud = f.model && f.model.userData;
    if (!ud) return;
    const out = {};
    if (ud.morphMap) {
      const map = sb3.window.DNA_TO_MORPH || {};
      for (const k in (f.shape || {})) {
        const morph = map[k];
        if (!morph || !ud.morphMap[morph]) continue;
        const v = +f.shape[k];
        out[morph] = Math.max(0, Math.min(1,
          (k === 'muscularity' || k === 'bodyFat' || k === 'fem') ? v : v - 1));
      }
    }
    ud.shapeMorphs = out;
  };
  const blendCalls = [];
  sb3.window.BANNON_BODY_MORPHS = {
    enabled: true,
    regions: { Chest: { dnaKey: 'chest', liveGeometry: false } },
    presetFor: () => null,
    setBlend(f, target, weight) { blendCalls.push({ target, weight }); return true; },
  };
  const fH = fakeFighterFull(['M_Body', 'M_Head'], ['J_Chest', 'J_Hips', 'J_Head'],
    { Jaw_Width: 0, Chest_Size: 1, Body_Chyna: 2 });
  sb3.fighterFor = (side) => (side === 'p1' ? fH : null);
  sb3.window.__targetHeightFor = () => 1.78;
  vm.createContext(sb3);
  vm.runInContext(script, sb3);
  const B3 = sb3.window.BANNON_CUSTOMIZE;
  check('sb3 brick loaded', !!B3);
  check('height hook installed at load',
    sb3.window.__targetHeightFor.__customize === true);
  check('getHeight falls back to engine target 1.78',
    B3.getHeight(fH).heightM === 1.78 && B3.getHeight(fH).source === 'engine', B3.getHeight(fH));
  const hSet = B3.setHeight(fH, 2.0);
  check('setHeight ok, rescales the model',
    hSet.ok === true && hSet.scaled === true && Math.abs(fH.model.scale._s - 2.0 / 1.8) < 1e-9, hSet);
  check('height hook returns the override for p1',
    sb3.window.__targetHeightFor('p1') === 2.0);
  check('height hook passes p2 through to the engine',
    sb3.window.__targetHeightFor('p2') === 1.78);
  check('setHeight clamps to 2.5', B3.setHeight(fH, 5).heightM === 2.5);
  // NOTE: the stub's engine target (1.78) and measured height (1.8) differ
  // on purpose — reset restores the TARGET, so the scale lands at
  // 1.78/1.8, not 1. (In the real engine bind scales measured == target.)
  check('resetHeight restores 1.78',
    B3.resetHeight(fH).heightM === 1.78 &&
    Math.abs(fH.model.scale._s - 1.78 / 1.8) < 1e-9 &&
    B3.getHeight(fH).source === 'engine', fH.model.scale._s);
  // Weight = the hips bone ONLY (the scale flows down the chain; a second
  // bone in the same chain compounds — measured 1.80x chest for
  // chest+hips, 3.24x for all four spine bones). The fake bones have no
  // matrixWorld, so _axisScaleFor takes the (F,1,F) fallback path.
  const wSet = B3.setWeight(fH, 144, 100);
  check('setWeight ok, factor sqrt(1.44)=1.2, hips bone only',
    wSet.ok === true && Math.abs(wSet.factor - 1.2) < 1e-9 &&
    wSet.bones.length === 1 && wSet.bones[0] === 'J_Hips', wSet);
  check('weight scales the hips bone x/z (fallback axes)',
    fH.model._bones[1].scale.x === 1.2 && fH.model._bones[1].scale.z === 1.2 &&
    fH.model._bones[1].scale.y === 1);
  check('weight writes boneOverrides',
    fH.model.userData.boneOverrides.jhips &&
    fH.model.userData.boneOverrides.jhips.sx === 1.2);
  check('setWeight twice does not compound',
    B3.setWeight(fH, 144, 100).ok === true && fH.model._bones[1].scale.x === 1.2);
  check('getWeight reads back', B3.getWeight(fH).kg === 144);
  check('resetWeight restores rest scale + clears overrides', (() => {
    B3.resetWeight(fH);
    return fH.model._bones[1].scale.x === 1 &&
      !fH.model.userData.boneOverrides.jhips && B3.getWeight(fH) === null;
  })());
  // Orientation-aware axes: a 2K26 spine bone (local X points DOWN, local
  // Y to world width, local Z to world depth) takes (1,F,F); an identity
  // (Mixamo-style) bone takes (F,1,F). Matrix4 elements are column-major.
  check('axisScaleFor: 2K26 spine bone -> (1,F,F)', (() => {
    const s = B3._axisScaleFor({
      updateWorldMatrix() {},
      matrixWorld: { elements: [0, -1, 0, 0, -1, 0, 0, 0, 0, 0, -1, 0, 0, 0, 0, 1] },
    }, 1.34);
    return s.sx === 1 && s.sy === 1.34 && s.sz === 1.34;
  })());
  check('axisScaleFor: identity bone -> (F,1,F)', (() => {
    const s = B3._axisScaleFor({
      updateWorldMatrix() {},
      matrixWorld: { elements: [1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1] },
    }, 1.34);
    return s.sx === 1.34 && s.sy === 1 && s.sz === 1.34;
  })());
  check('setWeight with no bones -> no-width-bones',
    B3.setWeight(fakeFighter(['M_Body']), 120).reason === 'no-width-bones');
  const sc1 = B3.setFaceSculpt(fH, 'faceJawW', 1.5);
  check('setFaceSculpt matches Jaw_Width',
    sc1.ok === true && sc1.applied === true && sc1.matched.includes('Jaw_Width'), sc1);
  check('sculpt writes f.shape', fH.shape.faceJawW === 1.5);
  const sc2 = B3.setBodySculpt(fH, 'muscularity', 0.7);
  check('setBodySculpt with no matching target reports honestly',
    sc2.ok === true && sc2.applied === false && sc2.reason === 'no-matching-target', sc2);
  check('setFaceSculpt unknown key rejected',
    B3.setFaceSculpt(fH, 'faceNope', 1.5).reason === 'no-such-key');
  const sc3 = B3.setFaceSculpt(fakeFighter(['M_Head']), 'faceJawW', 1.5);
  check('sculpt on a model with no morph targets reports no-morph-targets',
    sc3.ok === true && sc3.applied === false && sc3.reason === 'no-morph-targets', sc3);
  check('listMorphs finds the GLB targets',
    B3.listMorphs(fH).map((m) => m.name).join(',') === 'Body_Chyna,Chest_Size,Jaw_Width',
    B3.listMorphs(fH));
  const fm1 = B3.setFaceMorph(fH, 'Jaw_Width', 0.6);
  check('setFaceMorph known target ok',
    fm1.ok === true && fH.model.userData.morphStore.Jaw_Width === 0.6, fm1);
  check('setFaceMorph unknown target rejected',
    B3.setFaceMorph(fH, 'Nope_Morph', 0.5).reason === 'no-such-morph');
  check('getFaceMorph reads back', B3.getFaceMorph(fH, 'Jaw_Width') === 0.6);
  check('listBodyBlends finds Body_Chyna',
    B3.listBodyBlends(fH).some((b) => b.target === 'Body_Chyna'));
  check('listBodyRegions delegates to #268 stub',
    B3.listBodyRegions().some((r) => r.region === 'Chest' && r.source === 'body-morphs'));
  const bl1 = B3.setBodyBlend(fH, 'Body_Chyna', 0.75);
  check('setBodyBlend delegates to #268',
    bl1.ok === true && bl1.via === 'body-morphs' && blendCalls.length === 1, bl1);
  B3.registerProvider('face', {
    name: 'prov',
    list: () => [{ id: 'Prov_Morph', label: 'Provided morph' }],
    apply: (f, id, v) => (id === 'Prov_Morph' ? { ok: true, via: 'prov' } : { ok: false }),
  });
  check('listMorphs includes provider entries',
    B3.listMorphs(fH).some((m) => m.name === 'Prov_Morph' && m.source === 'provider:prov'));
  check('setFaceMorph falls through to the provider',
    B3.setFaceMorph(fH, 'Prov_Morph', 0.5).via === 'provider');
  // uvAtPoint is raycast-first: the nearest vertex can sit on a
  // different part of the mesh (the 2026-11-22 proof bug — an aim in
  // front of Bret's tights resolved to an inner-thigh vertex, then a
  // chest-strap vertex). The stub mesh's nearest vertex is at UV
  // (0.9, 0.9) but its raycast hits (0.3, 0.3): the raycast must win.
  const uvMesh = fakeMesh('M_Outfit');
  uvMesh.raycast = function () {}; // mark as a raycastable mesh
  uvMesh.geometry = {
    attributes: {
      position: { count: 2,
        getX: (i) => [0, 0.5][i], getY: (i) => [1.2, 1.2][i], getZ: (i) => [0.2, 0.2][i] },
      uv: { count: 2,
        getX: (i) => [0.9, 0.1][i], getY: (i) => [0.9, 0.1][i] },
    },
  };
  uvMesh.__rayHits = [{ uv: { x: 0.3, y: 0.3 } }];
  const fUV = fakeFighter(['M_Outfit']);
  fUV.model._meshes[0] = uvMesh;
  const uvHit = B3.uvAtPoint(fUV, 'M_Outfit', { x: 0, y: 1.2, z: 0.7 });
  check('uvAtPoint prefers the raycast hit over the nearest vertex',
    uvHit && Math.abs(uvHit.u - 0.3) < 1e-9 && Math.abs(uvHit.v - 0.3) < 1e-9, uvHit);
  uvMesh.__rayHits = [];
  const uvFb = B3.uvAtPoint(fUV, 'M_Outfit', { x: 0, y: 1.2, z: 0.7 });
  check('uvAtPoint falls back to nearest vertex on raycast miss',
    uvFb && Math.abs(uvFb.u - 0.9) < 1e-9 && Math.abs(uvFb.v - 0.9) < 1e-9, uvFb);
  // _fitTo band push-out: a donor vertex inside the target body's waist
  // is pushed out past the surface; a vertex already outside is left
  // alone. (The 2026-11-22 proof bug: Bret's tights' waistband sat
  // INSIDE Albert's gut, hiding the waistband logo under the body's
  // painted briefs.) The donor and target bboxes match exactly, so the
  // uniform-fit step is identity and only the push-out moves anything.
  function geomFromVerts(verts) {
    const v = verts.map((p) => p.slice());
    return {
      attributes: {
        position: {
          count: v.length,
          getX: (i) => v[i][0],
          getY: (i) => v[i][1],
          getZ: (i) => v[i][2],
          setXYZ: (i, x, y, z) => { v[i][0] = x; v[i][1] = y; v[i][2] = z; },
          needsUpdate: false,
        },
      },
      computeBoundingSphere() {},
    };
  }
  const fitBody = { geometry: geomFromVerts([
    [-0.2, 0.5, 0], [0.2, 0.5, 0], [0, 0.5, 0.2], [0, 0.5, -0.1], // waist band (50%)
    [-0.1, 0, 0], [0.1, 0, 0], [0, 0, 0.1], [0, 0, -0.1],          // lower band (0%)
    [-0.2, 1.0, 0], [0.2, 1.0, 0], [0, 1.0, 0.2], [0, 1.0, -0.1], // upper band (100%)
  ]) };
  const fitDonor = { geometry: geomFromVerts([
    [0, 0.5, 0.05],   // A: inside the waist (body front z=0.2) -> pushed out
    [0, 0, 0.15],     // B: outside the lower band (body front z=0.1) -> untouched
    [0, 1.0, 0.05],   // C: inside the upper band -> NOT pushed (neck cap: yFrac 1.0 > 0.92)
    [-0.2, 0.25, 0.2],// D/E: fill the donor bbox to match the target's
    [0.2, 0.75, -0.1],
  ]) };
  B3._fitTo(fitDonor, fitBody, fitBody, false);
  const dpos = fitDonor.geometry.attributes.position;
  // The uncapped push for A would be 16cm, so the 15cm safety cap binds
  // here: A lands at the surface (z=0.2) rather than past it. The
  // browser proof verifies real clearance (the waistband fix needs ~9cm).
  check('_fitTo pushes an inside waist vertex out to the body surface',
    dpos.getZ(0) > 0.19, dpos.getZ(0));
  check('_fitTo leaves an outside vertex alone',
    dpos.getZ(1) === 0.15, dpos.getZ(1));
  // v1.6.0 (PS-9-fix): the old 70% shoulder cutoff is gone — chest
  // bands push via the torso-cluster profile now. What C tests is the
  // neck cap: vertices above 92% of the body's height never push (the
  // neck cross-section is neck + traps, not one ellipse).
  check('_fitTo skips vertices above the neck cap (92% height)',
    dpos.getZ(2) === 0.05, dpos.getZ(2));
  // Heads have no shoulder cutoff: the same vertex IS pushed when the
  // target is a head.
  const fitHeadDonor = { geometry: geomFromVerts([[0, 1.0, 0.05]]) };
  B3._pushOutOfBody(fitHeadDonor, fitBody, true);
  check('_pushOutOfBody applies to the whole head (no cutoff)',
    fitHeadDonor.geometry.attributes.position.getZ(0) > 0.19,
    fitHeadDonor.geometry.attributes.position.getZ(0));
  // v1.6.0 (PS-9-fix) chest cluster: the T-pose bind puts arm verts in
  // every chest band (x to +-0.8 here); the torso-cluster profile must
  // exclude them (rx stays the torso's 0.2, not the arm span) AND the
  // chest band must push at all (the old 70% cutoff skipped it).
  const chestBody = { geometry: geomFromVerts([
    [-0.1, 0, 0], [0.1, 0, 0], [0, 0, 0.1], [0, 0, -0.1],
    [-0.2, 0.5, 0], [0.2, 0.5, 0], [0, 0.5, 0.2], [0, 0.5, -0.1],
    [-0.2, 0.65, 0], [0.2, 0.65, 0], [0, 0.65, 0.18], [0, 0.65, -0.1],
    [-0.2, 0.8, 0], [0.2, 0.8, 0], [0, 0.8, 0.15], [0, 0.8, -0.1],
    [-0.12, 0.8, 0.12], [0.12, 0.8, 0.12], [-0.12, 0.8, -0.08], [0.12, 0.8, -0.08],
    [-0.8, 0.8, 0.1], [0.8, 0.8, 0.1], // arms (T-pose contamination)
    [-0.2, 1.0, 0], [0.2, 1.0, 0], [0, 1.0, 0.2], [0, 1.0, -0.1],
  ]) };
  // (The chest band needs 8+ torso verts: the cluster pass zeroes
  // sparse bands, and a 4-vert stub band would fill from below instead.)
  const chestDonor = { geometry: geomFromVerts([
    [0.15, 0.8, 0],  // X: inside the chest in +x; cluster rx 0.2 -> x ~0.214
    [0, 0.8, 0.05],  // Z: inside the chest front; cluster rzF -> z > 0.16
  ]) };
  B3._pushOutOfBody(chestDonor, chestBody, false, null, null, 0.005);
  const cpos = chestDonor.geometry.attributes.position;
  // Radial target ~0.202 (the sparse stub's empty-bin interpolation
  // dilutes it a little below the ellipse's 0.218); arms-included
  // would cap at 0.30, no push stays 0.15.
  check('_pushOutOfBody chest cluster excludes the arm span (rx stays torso)',
    cpos.getX(0) > 0.19 && cpos.getX(0) < 0.22, cpos.getX(0));
  check('_pushOutOfBody pushes chest-band verts (no 70% cutoff)',
    cpos.getZ(1) > 0.16, cpos.getZ(1));
  // v1.6.0 (PS-9-fix) adaptive cluster cap: when the chest is much
  // wider than the waist (a barrel-chested morph: waist rx 0.15, chest
  // torso to 0.25, arms at 0.8), the cap extends to the torso's own
  // edge instead of stopping at 1.3x the waist (0.195). A vertex at
  // x 0.22 is inside the extended cluster (rx 0.25) and pushes to
  // ~0.269; under the fixed cap it would sit outside the 0.195
  // ellipse and never push (the Tensai chest burst).
  const wideBody = { geometry: geomFromVerts([
    [-0.1, 0, 0], [0.1, 0, 0], [0, 0, 0.1], [0, 0, -0.1],
    [-0.15, 0.5, 0], [0.15, 0.5, 0], [0, 0.5, 0.15], [0, 0.5, -0.08],
    [-0.15, 0.65, 0], [0.15, 0.65, 0], [0, 0.65, 0.15], [0, 0.65, -0.08],
    [-0.06, 0.8, 0], [0.06, 0.8, 0], [-0.12, 0.8, 0], [0.12, 0.8, 0],
    [-0.15, 0.8, 0], [0.15, 0.8, 0], [-0.18, 0.8, 0], [0.18, 0.8, 0],
    [-0.21, 0.8, 0], [0.21, 0.8, 0], [-0.24, 0.8, 0], [0.24, 0.8, 0],
    [-0.25, 0.8, 0], [0.25, 0.8, 0], [0, 0.8, 0.18], [0, 0.8, -0.1],
    [-0.8, 0.8, 0.1], [0.8, 0.8, 0.1],
    [-0.15, 1.0, 0], [0.15, 1.0, 0], [0, 1.0, 0.15], [0, 1.0, -0.08],
  ]) };
  const wideDonor = { geometry: geomFromVerts([[0.22, 0.8, 0]]) };
  B3._pushOutOfBody(wideDonor, wideBody, false, null, null, 0.005);
  // Radial target ~0.255 (sparse-stub interpolation dilutes it below
  // the ellipse's 0.269); without the extension the vert never
  // pushes and stays at 0.22.
  check('_pushOutOfBody extends the cluster cap to a wide chest',
    wideDonor.geometry.attributes.position.getX(0) > 0.25,
    wideDonor.geometry.attributes.position.getX(0));
  // v1.6.0 (PS-9-fix) radial chest profile: a boxy chest
  // cross-section (corners at (+-0.2, +-0.15)) has an ellipse
  // undershoot of ~60 mm at the diagonals — the ellipse would push
  // a diagonal vertex to r 0.197, still inside the corner (r 0.25).
  // The radial profile measures the true surface: the same vertex
  // pushes past r 0.22.
  const boxyBody = { geometry: geomFromVerts([
    [-0.1, 0, 0], [0.1, 0, 0], [0, 0, 0.1], [0, 0, -0.1],
    [-0.2, 0.5, 0], [0.2, 0.5, 0], [0, 0.5, 0.15], [0, 0.5, -0.1],
    [-0.2, 0.65, 0], [0.2, 0.65, 0], [0, 0.65, 0.15], [0, 0.65, -0.1],
    [0.2, 0.8, 0.15], [-0.2, 0.8, 0.15], [0.2, 0.8, -0.15], [-0.2, 0.8, -0.15],
    [0.2, 0.8, 0], [-0.2, 0.8, 0], [0, 0.8, 0.15], [0, 0.8, -0.15],
    [0.1, 0.8, 0.15], [-0.1, 0.8, 0.15], [0.1, 0.8, -0.15], [-0.1, 0.8, -0.15],
    [0.2, 0.8, 0.075], [-0.2, 0.8, 0.075], [0.2, 0.8, -0.075], [-0.2, 0.8, -0.075],
    [-0.8, 0.8, 0.1], [0.8, 0.8, 0.1],
    [-0.2, 1.0, 0], [0.2, 1.0, 0], [0, 1.0, 0.15], [0, 1.0, -0.1],
  ]) };
  const boxyDonor = { geometry: geomFromVerts([[0.158, 0.8, 0.1056]]) };
  B3._pushOutOfBody(boxyDonor, boxyBody, false, null, null, 0.005);
  const bpos = boxyDonor.geometry.attributes.position;
  const boxyR = Math.hypot(bpos.getX(0), bpos.getZ(0));
  check('_pushOutOfBody radial profile reaches a boxy chest corner',
    boxyR > 0.22, boxyR);
  // v1.6.0 (PS-9-fix) shoulder guard, fail-safe: with no skeleton the
  // shoulder joints cannot resolve, so nothing pushes above 85%.
  const shoulderDonor = { geometry: geomFromVerts([[0, 0.9, 0.05]]) };
  B3._pushOutOfBody(shoulderDonor, fitBody, false, null, null, 0.005);
  check('_pushOutOfBody skips the shoulder zone without resolved joints',
    shoulderDonor.geometry.attributes.position.getZ(0) === 0.05,
    shoulderDonor.geometry.attributes.position.getZ(0));
  // v1.6.0 (PS-9-fix) shoulder small-push allowance: above 85%, an
  // inboard vert pushes when the push it needs is small (<=30mm, a
  // clearance fix — a jacket's upper chest on a morphed target) and
  // stays put when it needs a relocation (>30mm — a strap in a
  // hollow). The stub body carries a fake skeleton (shoulders at
  // x +-0.2 via matrixWorld, the _jointBindPos fallback path).
  function shoulderSkeleton() {
    function bone(name, x, y, z) {
      return { name: name, matrixWorld: { elements: [1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, x, y, z, 1] } };
    }
    return { bones: [bone('J_Shoulder_L', -0.2, 1.5, 0), bone('J_Shoulder_R', 0.2, 1.5, 0)] };
  }
  const guardBody = { geometry: chestBody.geometry, skeleton: shoulderSkeleton() };
  const guardDonor = { geometry: geomFromVerts([
    [0.13, 0.88, 0.10], // small push (~17mm) -> allowed, r -> ~0.172
    [0.05, 0.88, 0.02], // large push (~143mm) -> blocked, unmoved
  ]) };
  B3._pushOutOfBody(guardDonor, guardBody, false, null, null, 0.005);
  const gpos = guardDonor.geometry.attributes.position;
  const guardR = Math.hypot(gpos.getX(0), gpos.getZ(0) - 0.01625);
  check('_pushOutOfBody allows a small inboard push above 85%',
    guardR > 0.17, guardR);
  check('_pushOutOfBody blocks a relocation-scale inboard push above 85%',
    gpos.getX(1) === 0.05 && gpos.getZ(1) === 0.02, [gpos.getX(1), gpos.getZ(1)]);
  // v1.6.0 (PS-9-fix) slot-aware guard: with guardSmall false (a broad
  // panel — JACKETS), the same relocation-scale vert pushes freely to
  // the radial surface (~0.193). The distance cannot separate straps
  // from panels (their push histograms overlap), so the guard is by
  // slot, not by distance.
  const guardDonor2 = { geometry: geomFromVerts([[0.05, 0.88, 0.02]]) };
  B3._pushOutOfBody(guardDonor2, guardBody, false, null, null, 0.005, false);
  const gpos2 = guardDonor2.geometry.attributes.position;
  const guardR2 = Math.hypot(gpos2.getX(0), gpos2.getZ(0) - 0.01625);
  check('_pushOutOfBody pushes freely above 85% for broad panels (guardSmall false)',
    guardR2 > 0.18, guardR2);
  // v1.6.0 (PS-9-fix) per-leg push-out: a vertex inside its own leg's
  // ellipse is pushed out of that leg (two-column bands are no longer
  // skipped); an axial vertex (boot sole) is left alone.
  const legBody = { geometry: geomFromVerts([
    [-0.2, 0.25, 0], [-0.1, 0.25, 0], [-0.15, 0.25, 0.05], [-0.15, 0.25, -0.05],
    [0.2, 0.25, 0], [0.1, 0.25, 0], [0.15, 0.25, 0.05], [0.15, 0.25, -0.05],
    [-0.2, 0.5, 0], [0.2, 0.5, 0], [0, 0.5, 0.2], [0, 0.5, -0.1], [0, 0.5, 0],
    [-0.2, 1.0, 0], [0.2, 1.0, 0], [0, 1.0, 0.2], [0, 1.0, -0.1], [0, 1.0, 0],
  ]) };
  const legDonor = { geometry: geomFromVerts([
    [-0.13, 0.25, 0.02], // inside the left leg -> pushed out past r 0.055
    [-0.15, 0.25, 0.005],// axial (r 0.005) -> skipped
  ]) };
  B3._pushOutOfBody(legDonor, legBody, false, null, null, 0.008);
  const lpos = legDonor.geometry.attributes.position;
  const legR = Math.hypot(lpos.getX(0) - (-0.15), lpos.getZ(0) - 0);
  check('_pushOutOfBody pushes a vertex out of its own leg ellipse',
    legR > 0.055 && lpos.getX(0) < 0, { r: legR, x: lpos.getX(0) });
  check('_pushOutOfBody skips axial leg verts (soles)',
    lpos.getX(1) === -0.15 && lpos.getZ(1) === 0.005, [lpos.getX(1), lpos.getZ(1)]);
  // v1.6.0 (PS-9-fix) garment-aware profile: a vertex outside the body
  // ellipse but inside an under-layer garment's extent is pushed out
  // past the GARMENT (a jacket clearing the singlet under it).
  const singletMesh = { geometry: geomFromVerts([
    [-0.25, 0.5, 0], [0.25, 0.5, 0], [0, 0.5, 0.25], [0, 0.5, -0.12],
  ]) };
  const garmentDonor = { geometry: geomFromVerts([[0.22, 0.5, 0]]) };
  B3._pushOutOfBody(garmentDonor, fitBody, false, null, [singletMesh], 0.005);
  // Without the garment pass the vertex (r 0.221 vs body er 0.198) stays
  // at x 0.22; with it the profile expands to the singlet and it lands
  // at x ~0.258.
  check('_pushOutOfBody expands the profile to under-layer garments',
    garmentDonor.geometry.attributes.position.getX(0) > 0.25,
    garmentDonor.geometry.attributes.position.getX(0));
  // Parts/hair provider fall-through: when the built-in donor path
  // yields nothing, providers get their chance (the pull-in lane's
  // interface — v1.1.0 registered parts/hair providers but no op
  // consulted them).
  const fP = fakeFighter(['M_Outfit', 'M_Body']);
  fP.model._meshes[1].isSkinnedMesh = true;
  fP.model._meshes[1].skeleton = { bones: [] };
  fP.model.add = (o) => { o.parent = fP.model; fP.model._meshes.push(o); };
  fP.model.remove = (o) => { const i = fP.model._meshes.indexOf(o); if (i >= 0) fP.model._meshes.splice(i, 1); };
  B3.registerProvider('parts', {
    name: 'test-parts',
    list: () => [{ id: 'test:cape', label: 'Test Cape', cat: 'OUTFITS' }],
    apply: (f, id) => {
      if (id !== 'M_Outfit:fake://missing.glb') return { ok: false };
      f.model.add(fakeMesh('M_Outfit'));
      return { ok: true };
    },
  });
  B3.registerProvider('hair', {
    name: 'test-hair',
    list: () => [{ id: 'test:mohawk', label: 'Test Mohawk', cat: 'HAIR' }],
    apply: (f, id) => {
      if (id.indexOf('HAIR:') !== 0) return { ok: false };
      f.model.add(fakeMesh('M_Hair'));
      return { ok: true };
    },
  });
  const pp1 = await B3.setPart(fP, 'M_Outfit', 'fake://missing.glb');
  check('setPart falls through to a parts provider on donor-load-failed',
    pp1.ok === true && pp1.via === 'provider' && pp1.provider === 'test-parts', pp1);
  check('provider part is recorded in state with kind + id',
    fP._customize.parts.M_Outfit &&
    fP._customize.parts.M_Outfit.provider === 'test-parts' &&
    fP._customize.parts.M_Outfit.kind === 'parts' &&
    fP._customize.parts.M_Outfit.id === 'M_Outfit:fake://missing.glb',
    fP._customize.parts.M_Outfit);
  check('provider part hides the fighter\'s own slot mesh',
    fP.model._meshes[0].visible === false);
  const ppRem = B3.removePart(fP, 'M_Outfit');
  check('removePart removes a provider part and restores the own mesh',
    ppRem.ok === true && ppRem.removed.length === 1 &&
    fP.model._meshes[0].visible === true && !fP._customize.parts.M_Outfit, ppRem);
  const pp2 = await B3.setPart(fP, 'M_Outfit', 'fake://other.glb');
  check('setPart returns the original failure when no provider handles it',
    pp2.ok === false && pp2.reason === 'donor-load-failed', pp2);
  const pp3 = await B3.setPart(fP, 'M_Outfit', 'fake://empty.glb');
  check('donor-has-no-such-mesh also falls through (and fails cleanly here)',
    pp3.ok === false && pp3.reason === 'donor-has-no-such-mesh', pp3);
  const fH2 = fakeFighter(['M_Body']);
  fH2.model._meshes[0].isSkinnedMesh = true;
  fH2.model._meshes[0].skeleton = { bones: [] };
  fH2.model.add = (o) => { o.parent = fH2.model; fH2.model._meshes.push(o); };
  fH2.model.remove = (o) => { const i = fH2.model._meshes.indexOf(o); if (i >= 0) fH2.model._meshes.splice(i, 1); };
  const ppHair = await B3.setHair(fH2, 'fake://hair.glb');
  check('setHair falls through to a hair provider (hair before parts)',
    ppHair.ok === true && ppHair.via === 'provider' && ppHair.provider === 'test-hair' &&
    ppHair.kind === 'hair', ppHair);
  const lp = B3.listParts('OUTFITS', {});
  check('listParts includes provider parts',
    lp.parts.some((p) => p.id === 'test:cape' && p.source === 'provider:test-parts'), lp.parts);
  const fP2 = fakeFighter(['M_Outfit', 'M_Body']);
  fP2.model._meshes[1].isSkinnedMesh = true;
  fP2.model._meshes[1].skeleton = { bones: [] };
  fP2.model.add = (o) => { o.parent = fP2.model; fP2.model._meshes.push(o); };
  fP2.model.remove = (o) => { const i = fP2.model._meshes.indexOf(o); if (i >= 0) fP2.model._meshes.splice(i, 1); };
  await B3.applyCustomization(fP2, { parts: { M_Outfit: {
    provider: 'test-parts', kind: 'parts', id: 'M_Outfit:fake://missing.glb',
    meshes: ['M_Outfit'], hidden: ['M_Outfit'] } } });
  check('applyCustomization re-applies a provider part',
    fP2.model._meshes.length === 3 && fP2.model._meshes[0].visible === false &&
    fP2._customize.parts.M_Outfit.provider === 'test-parts',
    { n: fP2.model._meshes.length, ownVisible: fP2.model._meshes[0].visible });
  // Full round-trip: apply a saved state, then reset.
  const fR = fakeFighterFull(['M_Body', 'M_Head'], ['J_Chest', 'J_Hips'],
    { Jaw_Width: 0, Chest_Size: 1 });
  fR.name = 'Original';
  await B3.applyCustomization(fR, {
    name: 'Renamed', heightM: 1.9, weightKg: 121, weightBaseKg: 100,
    face: { sculpt: { faceJawW: 1.4 }, morphs: { Jaw_Width: 0.3 } },
    body: { sculpt: { chest: 1.2 }, blend: null },
    parts: {}, colors: {}, logos: {}, facePaint: null, attire: null,
  });
  check('applyCustomization restores the name', fR.name === 'Renamed', fR.name);
  check('applyCustomization restores the height',
    B3.getHeight(fR).heightM === 1.9, B3.getHeight(fR));
  check('applyCustomization restores the weight',
    B3.getWeight(fR).kg === 121 && Math.abs(fR.model._bones[1].scale.x - 1.1) < 1e-9);
  check('applyCustomization restores sculpt + morphs',
    fR.shape.faceJawW === 1.4 && fR.shape.chest === 1.2 &&
    fR.model.userData.morphStore.Jaw_Width === 0.3);
  check('round-tripped state is JSON-safe', (() => {
    try { JSON.parse(JSON.stringify(B3.getCustomization(fR))); return true; } catch (e) { return false; }
  })());
  check('reset restores everything', (() => {
    B3.reset(fR);
    const st = B3.getCustomization(fR);
    return fR.name === 'Original' && st.name === null && st.heightM === null &&
      st.weightKg === null && !fR.shape.faceJawW && !fR.shape.chest &&
      fR.model._bones[1].scale.x === 1;
  })());

  console.log('== PS-2 slot fit + Uint16 (setPart) ==');
  // The sb3 brick hasn't loaded data yet — load it (slots + donors).
  await B3.loadData();
  // The slot map carries fit per slot; every mesh slot must have one.
  {
    const slots = B3.slots && B3.slots.slots;
    const meshSlots = Object.keys(slots || {}).filter((k) => slots[k].kind === 'mesh');
    const missingFit = meshSlots.filter((k) => slots[k].fit !== 'head' && slots[k].fit !== 'body' && slots[k].fit !== 'limb');
    check('all 25 mesh slots carry a fit field', meshSlots.length === 25 && missingFit.length === 0,
      'mesh=' + meshSlots.length + ' missing=' + JSON.stringify(missingFit));
    check('MASK/MAKE_UP/CAP_HATS/PIERCE fit head',
      ['MASK', 'MAKE_UP', 'CAP_HATS', 'PIERCE'].every((k) => slots[k].fit === 'head'));
    check('TIGHTS/TOPS/SHOES fit body',
      ['TIGHTS', 'TOPS', 'SHOES'].every((k) => slots[k].fit === 'body'));
  }
  // MASK (head slot) fits to the head ref: the donor mask's centre Y
  // lands in the head region (~1.80), not the body region (~0.90).
  {
    const f = ps2TargetFighter(['J_Root', 'J_Hips', 'J_Head']);
    const r = await B3.setPart(f, 'MASK', 'fake://donor-mask.glb');
    const cy = ps2Served ? meshCentreY(ps2Served) : -1;
    check('setPart MASK ok', r.ok === true, r);
    check('MASK fits to the head (centre Y ~1.80, not ~0.90)',
      cy > 1.5 && cy < 2.1, 'centreY=' + cy.toFixed(3));
  }
  // TIGHTS (body slot) fits to the body ref.
  {
    const f = ps2TargetFighter(['J_Root', 'J_Hips', 'J_Head']);
    const r = await B3.setPart(f, 'TIGHTS', 'fake://donor-tights.glb');
    const cy = ps2Served ? meshCentreY(ps2Served) : -1;
    check('setPart TIGHTS ok', r.ok === true, r);
    check('TIGHTS fits to the body (centre Y ~0.95, not ~1.80)',
      cy > 0.5 && cy < 1.2, 'centreY=' + cy.toFixed(3));
  }
  // Mesh-name call (no slot spec) falls back to the extended regex.
  {
    const f = ps2TargetFighter(['J_Root', 'J_Hips', 'J_Head']);
    const r = await B3.setPart(f, 'M_Mask', 'fake://donor-mask.glb');
    const cy = ps2Served ? meshCentreY(ps2Served) : -1;
    check('setPart M_Mask (mesh name) fits to the head',
      r.ok === true && cy > 1.5 && cy < 2.1, 'centreY=' + cy.toFixed(3));
  }
  // Small head parts skip the push-out (PS-2 fix): a lash-sized part
  // keeps its fitted x-range instead of being shoved ~2x wider.
  {
    const f = ps2TargetFighter(['J_Root', 'J_Hips', 'J_Head']);
    const r = await B3.setPart(f, 'EYELASHE', 'fake://donor-lash.glb');
    let xr = -1;
    if (ps2Served) {
      const p = ps2Served.geometry.attributes.position;
      let mn = 1e9, mx = -1e9;
      for (let i = 0; i < p.count; i++) { mn = Math.min(mn, p.getX(i)); mx = Math.max(mx, p.getX(i)); }
      xr = mx - mn;
    }
    check('small head part skips the push-out (lash x-range stays ~0.11)',
      r.ok === true && xr > 0.08 && xr < 0.16, 'xRange=' + xr.toFixed(3));
  }
  // setPart Uint16: donor hair (Uint8) weighted to Hair_b11 remaps onto
  // a 300-bone target where Hair_b11 sits at index 276 — the upgrade
  // must happen BEFORE the write, or 276 wraps to 20 (PS-2 finding).
  {
    const bones = [];
    for (let i = 0; i < 300; i++) bones.push('J_Bone_' + i);
    bones[0] = 'J_Root'; bones[5] = 'J_Head'; bones[276] = 'Hair_b11';
    const f = ps2TargetFighter(bones);
    const r = await B3.setPart(f, 'HAIR', 'fake://donor-hair-u16.glb');
    check('setPart HAIR (Uint16 case) ok', r.ok === true, r);
    if (ps2Served) {
      const arr = ps2Served.geometry.attributes.skinIndex.array;
      check('skinIndex upgraded to Uint16Array', arr instanceof Uint16Array,
        arr && arr.constructor.name);
      check('Hair_b11 remaps to 276 (not wrapped to 20)', arr[0] === 276, 'got ' + arr[0]);
    } else {
      check('donor mesh served', false);
    }
  }

  console.log('== PS-3 limb fit + morph-aware fit ==');
  // Slots: the two pad slots now carry fit 'limb'.
  {
    const slots = B3.slots && B3.slots.slots;
    check('ELBOW_PADS/KNEE_PADS fit limb',
      slots && slots.ELBOW_PADS.fit === 'limb' && slots.KNEE_PADS.fit === 'limb',
      slots && [slots.ELBOW_PADS.fit, slots.KNEE_PADS.fit].join(','));
  }
  // PS-3 target: limb bones + boneInverses placing the joints at
  // canonical positions (elbow z=0.06, knee z=0.05, hip helper
  // z=-0.01 — deliberately off the body z-centre 0.02, so the anchor
  // visibly moves the pad).
  function ps3TargetWithJoints() {
    const f = ps2TargetFighter(['J_Root', 'J_Hips', 'J_Elbow_R', 'H_Hip_R_OS1', 'J_Knee_R']);
    const body = f.model._meshes.find((m) => m.name === 'M_Body');
    const M4 = sb3.THREE.Matrix4;
    const ibm = (x, y, z) => {
      const m = new M4();
      m.elements[12] = -x; m.elements[13] = -y; m.elements[14] = -z;
      return m;
    };
    body.skeleton.boneInverses = [
      ibm(0, 0, 0), ibm(0, 1.087, 0), ibm(-0.47, 1.48, 0.06),
      ibm(-0.10, 1.02, -0.01), ibm(-0.145, 0.58, 0.05),
    ];
    return f;
  }
  // ELBOW_PADS: y/z-centre lands on J_Elbow_R (1.48 / 0.06), not the
  // body-fit centre (1.539 / ~-0.002); x keeps the body fit (-0.502).
  {
    const f = ps3TargetWithJoints();
    const r = await B3.setPart(f, 'ELBOW_PADS', 'fake://donor-elbowpad.glb');
    const c = ps2Served ? meshBoxCentre(ps2Served) : null;
    check('setPart ELBOW_PADS ok', r.ok === true, r);
    check('elbow pad y/z-centre anchors to the elbow joint (1.48 / 0.06)',
      c && Math.abs(c.y - 1.48) < 0.005 && Math.abs(c.z - 0.06) < 0.005,
      c && ('y=' + c.y.toFixed(3) + ' z=' + c.z.toFixed(3)));
    check('elbow pad x keeps the body fit (y/z-only anchor)',
      c && Math.abs(c.x + 0.502) < 0.005, c && ('x=' + c.x.toFixed(3)));
  }
  // KNEE_PADS: the hip helper dominates the weights (6/8 verts) but
  // the anchor must pick J_Knee_R by proximity — y/z lands on the knee
  // (0.58 / 0.05), not the hip helper (1.02 / -0.01).
  {
    const f = ps3TargetWithJoints();
    const r = await B3.setPart(f, 'KNEE_PADS', 'fake://donor-kneepad.glb');
    const c = ps2Served ? meshBoxCentre(ps2Served) : null;
    check('setPart KNEE_PADS ok', r.ok === true, r);
    check('knee pad anchors to J_Knee_R (y 0.58, z 0.05), not the hip helper',
      c && Math.abs(c.y - 0.58) < 0.005 && Math.abs(c.z - 0.05) < 0.005,
      c && ('y=' + c.y.toFixed(3) + ' z=' + c.z.toFixed(3)));
  }
  // Mesh-name call (no slot spec): M_R_Elbowpad matches the limb
  // regex fallback and gets the joint anchor too.
  {
    const f = ps3TargetWithJoints();
    const r = await B3.setPart(f, 'M_R_Elbowpad', 'fake://donor-elbowpad.glb');
    const c = ps2Served ? meshBoxCentre(ps2Served) : null;
    check('M_R_Elbowpad (mesh name) gets the limb anchor',
      r.ok === true && c && Math.abs(c.y - 1.48) < 0.005 && Math.abs(c.z - 0.06) < 0.005,
      c && ('y=' + c.y.toFixed(3) + ' z=' + c.z.toFixed(3)));
  }
  // Orphan weights (no resolvable joint): no crash, no shift — the
  // part keeps the body-centre fit (y ~1.539, z ~-0.002, not the
  // joint 1.48 / 0.06).
  {
    const f = ps3TargetWithJoints();
    const r = await B3.setPart(f, 'ELBOW_PADS', 'fake://donor-kneepad-orphan.glb');
    const c = ps2Served ? meshBoxCentre(ps2Served) : null;
    check('orphan-weighted pad keeps the body fit (no anchor, no crash)',
      r.ok === true && c && Math.abs(c.y - 1.539) < 0.005 && c.z < 0.02,
      c && ('y=' + c.y.toFixed(3) + ' z=' + c.z.toFixed(3)));
  }
  // Limb push-out: a pad SMALLER than the target arm must be pushed
  // out to just past the arm surface, station by station — the arm
  // cylinder (r=0.09 around the elbow joint) vs a pad whose corners
  // sit at r~0.06 from the elbow axis after the anchor. Target
  // radius: 0.09*1.03+0.012 = 0.1047 (the limb clearance is 3% +
  // 12mm — the ellipse undershoots a boxy cross-section by up to
  // 8mm at the diagonals). The axial (x) coordinates must be
  // untouched.
  {
    const f = ps3TargetWithJoints();
    const body = f.model._meshes.find((m) => m.name === 'M_Body');
    // Arm cylinder: rings at 4 x-stations around the elbow joint
    // (y 1.48, z 0.06), radius 0.09 — added to the body's box corners
    // (which still dominate the Box3, so the fit scale is unchanged).
    const pts = boxPts(0, 0.90, 0.02, 1.80, 1.70, 0.40);
    for (const rx of [-0.44, -0.48, -0.52, -0.56]) {
      for (let k = 0; k < 8; k++) {
        const th = k * Math.PI / 4;
        pts.push(rx, 1.48 + 0.09 * Math.cos(th), 0.06 + 0.09 * Math.sin(th));
      }
    }
    body.geometry.attributes.position = fakePosAttr(pts);
    body.geometry.attributes.skinIndex = {
      array: new Uint8Array(pts.length / 3 * 4), count: pts.length / 3, needsUpdate: false,
    };
    const r = await B3.setPart(f, 'ELBOW_PADS', 'fake://donor-elbowpad-small.glb');
    let minR = Infinity, maxR = -Infinity, minX = Infinity, maxX = -Infinity;
    if (ps2Served) {
      const p = ps2Served.geometry.attributes.position;
      for (let i = 0; i < p.count; i++) {
        const dy = p.getY(i) - 1.48, dz = p.getZ(i) - 0.06;
        const rr = Math.sqrt(dy * dy + dz * dz);
        if (rr < minR) minR = rr;
        if (rr > maxR) maxR = rr;
        if (p.getX(i) < minX) minX = p.getX(i);
        if (p.getX(i) > maxX) maxX = p.getX(i);
      }
    }
    check('limb push-out moves an undersized pad out to the arm surface (r~0.105)',
      r.ok === true && minR > 0.102 && maxR < 0.107,
      'minR=' + minR.toFixed(3) + ' maxR=' + maxR.toFixed(3));
    check('limb push-out leaves the axial coordinates untouched',
      minX > -0.560 && minX < -0.550 && maxX > -0.455 && maxX < -0.445,
      'x=' + minX.toFixed(3) + '..' + maxX.toFixed(3));
  }
  // Morphed limb push-out (morph batch regression): the station
  // profiles must be built from the MORPHED limb, not the base — the
  // base arm here is r=0.06 and the morph grows it to r=0.09; the
  // undersized pad must land at r~0.105 (0.09*1.03+0.012), not the
  // base 0.074. Before the fix the pad was pushed out only to the
  // base surface and the morphed leg swallowed it (kneepads rendered
  // as white fragments inside the Tensai leg). The 3cm radial growth
  // is Tensai-scale; the 8cm push cap is not hit (gap 0.045).
  {
    const f = ps3TargetWithJoints();
    const body = f.model._meshes.find((m) => m.name === 'M_Body');
    const pts = boxPts(0, 0.90, 0.02, 1.80, 1.70, 0.40);
    const dpts = [];
    for (let i = 0; i < pts.length; i++) dpts.push(0);
    for (const rx of [-0.44, -0.48, -0.52, -0.56]) {
      for (let k = 0; k < 8; k++) {
        const th = k * Math.PI / 4;
        pts.push(rx, 1.48 + 0.06 * Math.cos(th), 0.06 + 0.06 * Math.sin(th));
        dpts.push(0, 0.03 * Math.cos(th), 0.03 * Math.sin(th));
      }
    }
    body.geometry.attributes.position = fakePosAttr(pts);
    body.geometry.attributes.skinIndex = {
      array: new Uint8Array(pts.length / 3 * 4), count: pts.length / 3, needsUpdate: false,
    };
    body.geometry.morphAttributes = { position: [fakePosAttr(dpts)] };
    body.morphTargetInfluences = [1];
    const r = await B3.setPart(f, 'ELBOW_PADS', 'fake://donor-elbowpad-small.glb');
    let minR = Infinity, maxR = -Infinity;
    if (ps2Served) {
      const p = ps2Served.geometry.attributes.position;
      for (let i = 0; i < p.count; i++) {
        const dy = p.getY(i) - 1.48, dz = p.getZ(i) - 0.06;
        const rr = Math.sqrt(dy * dy + dz * dz);
        if (rr < minR) minR = rr;
        if (rr > maxR) maxR = rr;
      }
    }
    check('morphed limb push-out reaches the MORPHED arm surface (r~0.105), not the base (0.074)',
      r.ok === true && minR > 0.102 && maxR < 0.107,
      'minR=' + minR.toFixed(3) + ' maxR=' + maxR.toFixed(3));
  }
  // Knee two-leg regression (limb batch): with a second leg present,
  // the station profiles must NOT include the other leg's verts — the
  // first cut's 0.25m cutoff let the other inner thigh in, bloated
  // the ellipse ~2x, and exploded both kneepads across the midline.
  // Two leg cylinders (r=0.09 at x -0.145 / +0.145); the R kneepad
  // must hug ITS leg (r~0.105 from (-0.145, 0.05)) and never cross
  // x=0.
  {
    const f = ps3TargetWithJoints();
    const body = f.model._meshes.find((m) => m.name === 'M_Body');
    const pts = boxPts(0, 0.90, 0.02, 1.80, 1.70, 0.40);
    for (const cx of [-0.145, 0.145]) {
      for (const ry of [0.50, 0.58, 0.66]) {
        for (let k = 0; k < 8; k++) {
          const th = k * Math.PI / 4;
          pts.push(cx + 0.09 * Math.cos(th), ry, 0.05 + 0.09 * Math.sin(th));
        }
      }
    }
    body.geometry.attributes.position = fakePosAttr(pts);
    body.geometry.attributes.skinIndex = {
      array: new Uint8Array(pts.length / 3 * 4), count: pts.length / 3, needsUpdate: false,
    };
    const r = await B3.setPart(f, 'KNEE_PADS', 'fake://donor-kneepad.glb');
    let minR = Infinity, maxR = -Infinity, maxX = -Infinity, minX = Infinity;
    if (ps2Served) {
      const p = ps2Served.geometry.attributes.position;
      for (let i = 0; i < p.count; i++) {
        const dx = p.getX(i) + 0.145, dz = p.getZ(i) - 0.05;
        const rr = Math.sqrt(dx * dx + dz * dz);
        if (rr < minR) minR = rr;
        if (rr > maxR) maxR = rr;
        if (p.getX(i) > maxX) maxX = p.getX(i);
        if (p.getX(i) < minX) minX = p.getX(i);
      }
    }
    check('knee push-out hugs its own leg (r~0.105 from the R knee)',
      r.ok === true && minR > 0.102 && maxR < 0.107,
      'minR=' + minR.toFixed(3) + ' maxR=' + maxR.toFixed(3));
    check('knee push-out never crosses the midline (no other-leg contamination)',
      maxX < 0 && minX > -0.26, 'x=' + minX.toFixed(3) + '..' + maxX.toFixed(3));
  }
  // Chain skip: a dangling chain keeps the body fit (y ~0.623,
  // z ~0.009) — NOT anchored to the joint (0.58 / 0.05).
  {
    const f = ps3TargetWithJoints();
    const r = await B3.setPart(f, 'KNEE_PADS', 'fake://donor-kneepad-chain.glb');
    const c = ps2Served ? meshBoxCentre(ps2Served) : null;
    check('chain mesh skips the limb treatment (keeps the body fit)',
      r.ok === true && c && Math.abs(c.y - 0.623) < 0.005 && Math.abs(c.z - 0.009) < 0.005,
      c && ('y=' + c.y.toFixed(3) + ' z=' + c.z.toFixed(3)));
  }
  // Garment-aware limb profile (morph batch): the target wears tights
  // whose surface sits 24mm outside the body at the knee (Tensai
  // measurement) — the kneepad must clear the TIGHTS (r~0.129), not
  // just the body (r~0.105), or it renders as fragments inside them.
  // The other leg's tights must not contaminate (same-side filter).
  {
    const f = ps3TargetWithJoints();
    const body = f.model._meshes.find((m) => m.name === 'M_Body');
    const pts = boxPts(0, 0.90, 0.02, 1.80, 1.70, 0.40);
    const tightsPts = [];
    for (const cx of [-0.145, 0.145]) {
      for (const ry of [0.50, 0.58, 0.66]) {
        for (let k = 0; k < 8; k++) {
          const th = k * Math.PI / 4;
          pts.push(cx + 0.09 * Math.cos(th), ry, 0.05 + 0.09 * Math.sin(th));
          tightsPts.push(cx + 0.114 * Math.cos(th), ry, 0.05 + 0.114 * Math.sin(th));
        }
      }
    }
    body.geometry.attributes.position = fakePosAttr(pts);
    body.geometry.attributes.skinIndex = {
      array: new Uint8Array(pts.length / 3 * 4), count: pts.length / 3, needsUpdate: false,
    };
    f.model.add({ name: 'M_Tights', isMesh: true,
      geometry: { attributes: { position: fakePosAttr(tightsPts) } } });
    const r = await B3.setPart(f, 'KNEE_PADS', 'fake://donor-kneepad.glb');
    let minR = Infinity, maxR = -Infinity, maxX = -Infinity;
    if (ps2Served) {
      const p = ps2Served.geometry.attributes.position;
      for (let i = 0; i < p.count; i++) {
        const dx = p.getX(i) + 0.145, dz = p.getZ(i) - 0.05;
        const rr = Math.sqrt(dx * dx + dz * dz);
        if (rr < minR) minR = rr;
        if (rr > maxR) maxR = rr;
        if (p.getX(i) > maxX) maxX = p.getX(i);
      }
    }
    check('knee pad clears the TIGHTS surface (r~0.129), not just the body (0.105)',
      r.ok === true && minR > 0.126 && maxR < 0.133,
      'minR=' + minR.toFixed(3) + ' maxR=' + maxR.toFixed(3));
    check('garment profile never crosses the midline (other-leg tights excluded)',
      maxX < 0, 'maxX=' + maxX.toFixed(3));
  }
  // Outer-layer exclusion: a jacket sleeve hugging the arm (r=0.115,
  // 2.5cm off the body — the Tensai measurement) must NOT enter the
  // profile — the elbow pad belongs UNDER the jacket, so it stays at
  // the body surface (r~0.105). If the jacket were profiled the pad
  // would land at ~0.130 and pop out over the sleeve.
  {
    const f = ps3TargetWithJoints();
    const body = f.model._meshes.find((m) => m.name === 'M_Body');
    const pts = boxPts(0, 0.90, 0.02, 1.80, 1.70, 0.40);
    const jacketPts = [];
    for (const rx of [-0.44, -0.48, -0.52, -0.56]) {
      for (let k = 0; k < 8; k++) {
        const th = k * Math.PI / 4;
        pts.push(rx, 1.48 + 0.09 * Math.cos(th), 0.06 + 0.09 * Math.sin(th));
        jacketPts.push(rx, 1.48 + 0.115 * Math.cos(th), 0.06 + 0.115 * Math.sin(th));
      }
    }
    body.geometry.attributes.position = fakePosAttr(pts);
    body.geometry.attributes.skinIndex = {
      array: new Uint8Array(pts.length / 3 * 4), count: pts.length / 3, needsUpdate: false,
    };
    f.model.add({ name: 'M_Jacket', isMesh: true,
      geometry: { attributes: { position: fakePosAttr(jacketPts) } } });
    const r = await B3.setPart(f, 'ELBOW_PADS', 'fake://donor-elbowpad-small.glb');
    let minR = Infinity, maxR = -Infinity;
    if (ps2Served) {
      const p = ps2Served.geometry.attributes.position;
      for (let i = 0; i < p.count; i++) {
        const dy = p.getY(i) - 1.48, dz = p.getZ(i) - 0.06;
        const rr = Math.sqrt(dy * dy + dz * dz);
        if (rr < minR) minR = rr;
        if (rr > maxR) maxR = rr;
      }
    }
    check('jacket sleeve excluded from the limb profile (pad stays at the body surface r~0.105)',
      r.ok === true && minR > 0.102 && maxR < 0.107,
      'minR=' + minR.toFixed(3) + ' maxR=' + maxR.toFixed(3));
  }
  // _meshSlotFor reverse lookup (mesh-kind slots only).
  {
    check('_meshSlotFor maps M_Tights to TIGHTS (not the texture slot)',
      B3._meshSlotFor('M_Tights') === 'TIGHTS', B3._meshSlotFor('M_Tights'));
    check('_meshSlotFor maps M_Jacket to JACKETS',
      B3._meshSlotFor('M_Jacket') === 'JACKETS', B3._meshSlotFor('M_Jacket'));
    check('_meshSlotFor returns null for M_Body (no mesh slot)',
      B3._meshSlotFor('M_Body') === null, B3._meshSlotFor('M_Body'));
    check('_meshSlotFor returns null for an unknown mesh',
      B3._meshSlotFor('M_Nope') === null, B3._meshSlotFor('M_Nope'));
  }
  // _morphedPositions unit tests.
  {
    const base = fakePosAttr([0, 0, 0, 1, 0, 0]);
    const delta = fakePosAttr([0.1, 0, 0, 0.1, 0, 0]);
    const mk = (infl, morphs) => ({
      geometry: { attributes: { position: base }, morphAttributes: morphs },
      morphTargetInfluences: infl,
    });
    const mp1 = B3._morphedPositions(mk([1], { position: [delta] }));
    check('_morphedPositions evaluates base + delta at influence 1',
      mp1 && Math.abs(mp1.getX(0) - 0.1) < 1e-6 && Math.abs(mp1.getX(1) - 1.1) < 1e-6,
      mp1 && ('x0=' + mp1.getX(0) + ' x1=' + mp1.getX(1)));
    const mpH = B3._morphedPositions(mk([0.5], { position: [delta] }));
    check('_morphedPositions scales by influence 0.5',
      mpH && Math.abs(mpH.getX(0) - 0.05) < 1e-6, mpH && mpH.getX(0));
    check('_morphedPositions null at influence 0',
      B3._morphedPositions(mk([0], { position: [delta] })) === null);
    check('_morphedPositions null with no morphAttributes',
      B3._morphedPositions(mk([1], undefined)) === null);
    check('_morphedPositions null with no influences',
      B3._morphedPositions(mk(undefined, { position: [delta] })) === null);
  }
  // Morph-aware fit: the target body's morph shifts every vertex +0.20
  // in x. At influence 1 the fitted elbow pad's x-centre must follow
  // the MORPHED body centre (-0.302), not the base centre (-0.502);
  // at influence 0 it must match the base fit exactly.
  {
    const mkMorphTarget = (infl) => {
      const f = ps2TargetFighter(['J_Root', 'J_Hips', 'J_Elbow_R']);
      const body = f.model._meshes.find((m) => m.name === 'M_Body');
      const base = body.geometry.attributes.position;
      const dpts = [];
      for (let i = 0; i < base.count; i++) dpts.push(0.20, 0, 0);
      body.geometry.morphAttributes = { position: [fakePosAttr(dpts)] };
      body.morphTargetInfluences = [infl];
      return f;
    };
    const f1 = mkMorphTarget(1);
    const r1 = await B3.setPart(f1, 'ELBOW_PADS', 'fake://donor-elbowpad.glb');
    const c1 = ps2Served ? meshBoxCentre(ps2Served) : null;
    check('morphed target: pad follows the morphed body centre (-0.302)',
      r1.ok === true && c1 && Math.abs(c1.x + 0.302) < 0.005,
      c1 && 'x=' + c1.x.toFixed(3));
    const f0 = mkMorphTarget(0);
    const r0 = await B3.setPart(f0, 'ELBOW_PADS', 'fake://donor-elbowpad.glb');
    const c0 = ps2Served ? meshBoxCentre(ps2Served) : null;
    check('unmorphed target: pad matches the base fit (-0.502)',
      r0.ok === true && c0 && Math.abs(c0.x + 0.502) < 0.005,
      c0 && 'x=' + c0.x.toFixed(3));
  }

  // ---- PS-6 builders (function declarations, hoisted — the
  // GLTFLoader stub above calls ps6DonorScene) ----
  function ps6Bone(name, parent) {
    const b = new sb3.THREE.Bone();
    b.name = name;
    if (parent) parent.add(b);
    return b;
  }
  // Synthetic chained-hair donor scenes. Donor skeleton: J_Root(0)
  // J_Hips(1) J_Head(2) J_Hair(3) J_Hair_b(4) Hair_b00(5)
  // Hair_b00_00(6) Hair_b01(7) J_Neck(8) — J_Head at donor index 2,
  // deliberately NOT the target's index 4, so the remap is
  // discriminating. J_Neck carries the flip-verification bind.
  // Returns null for non-PS-6 URLs (the loader falls through to
  // ps2DonorScene).
  function ps6DonorScene(url) {
    // ONLY the PS-6 URLs — 'donor-hair-u16' belongs to the PS-2 Uint16
    // test (a bare 'donor-hair-' prefix match hijacked it and broke
    // those two checks).
    if (!/donor-hair-(chain|headonly|mirrored|weird)/.test(url)) return null;
    const M4 = sb3.THREE.Matrix4;
    const ibm = (x, y, z) => {
      const m = new M4();
      m.elements[12] = -x; m.elements[13] = -y; m.elements[14] = -z;
      return m;
    };
    const root = ps6Bone('J_Root', null);
    const hips = ps6Bone('J_Hips', root);
    const head = ps6Bone('J_Head', hips);
    const neck = ps6Bone('J_Neck', hips);
    const jhair = ps6Bone('J_Hair', head);
    const jhairb = ps6Bone('J_Hair_b', jhair);
    const b00 = ps6Bone('Hair_b00', jhairb);
    const b0000 = ps6Bone('Hair_b00_00', b00);
    const b01 = ps6Bone('Hair_b01', jhairb);
    const donorBones = [root, hips, head, jhair, jhairb, b00, b0000, b01, neck];
    // Head/neck binds per variant (x=0, as in the real files — the
    // flip maps x -> -x, so a nonzero x would break the verification
    // for the wrong reason). Target head (0, 1.60, 0), neck
    // (0, 1.47, 0). Mirrored: C = 0.40 + 1.60 = 2.00, neck
    // (0, 0.53, 0) maps to (0, 1.47, 0). Weird: fits neither frame.
    const mirrored = url.indexOf('mirrored') >= 0;
    const weird = url.indexOf('weird') >= 0;
    const headBind = mirrored ? [0, 0.40, 0] : weird ? [0.3, 1.0, 0.2] : [0, 1.60, 0];
    const neckBind = mirrored ? [0, 0.53, 0] : weird ? [0, 1.0, 0] : [0, 1.47, 0];
    const inverses = donorBones.map((b, i) =>
      (i === 2 ? ibm(headBind[0], headBind[1], headBind[2])
        : i === 8 ? ibm(neckBind[0], neckBind[1], neckBind[2]) : ibm(0, 0, 0)));
    const dhead = fakeSkinnedMesh('M_Head', boxPts(0, 1.765, 0.02, 0.28, 0.39, 0.24),
      ['J_Head'], [0, 0, 0, 0]);
    const dbody = fakeSkinnedMesh('M_Body', boxPts(0, 0.845, 0.02, 1.72, 1.69, 0.37),
      ['J_Hips'], [0, 0, 0, 0]);
    let part;
    const hairPts = boxPts(0, 1.85, 0.02, 0.30, 0.30, 0.26);
    if (url.indexOf('headonly') >= 0) {
      // Chain-less hair: 100% J_Head (donor index 2). The donor HAS
      // chain bones, but the hair weights none of them.
      const skin = [];
      for (let vi = 0; vi < 8; vi++) skin.push(2, 2, 2, 2);
      part = fakeSkinnedMesh('M_Hair', hairPts, donorBones.map((b) => b.name), skin);
      const w = [];
      for (let vi = 0; vi < 8; vi++) w.push(1, 0, 0, 0);
      part.geometry.attributes.skinWeight = { array: new Float32Array(w), count: 8, needsUpdate: false };
    } else {
      // Chained hair: 8 verts with explicit weights. J_Hair/J_Hair_b
      // carry ZERO direct weight — they must still be copied via the
      // ancestor walk.
      const skin = [
        2, 0, 0, 0, // v0 J_Head
        5, 2, 0, 0, // v1 Hair_b00 + J_Head
        6, 5, 0, 0, // v2 Hair_b00_00 + Hair_b00
        7, 0, 0, 0, // v3 Hair_b01
        2, 0, 0, 0, // v4 J_Head
        5, 0, 0, 0, // v5 Hair_b00
        3, 0, 0, 0, // v6 J_Hair, zero weight
        4, 0, 0, 0, // v7 J_Hair_b, zero weight
      ];
      const w = [
        1, 0, 0, 0,
        0.7, 0.3, 0, 0,
        0.8, 0.2, 0, 0,
        1, 0, 0, 0,
        1, 0, 0, 0,
        1, 0, 0, 0,
        0, 0, 0, 0,
        0, 0, 0, 0,
      ];
      part = fakeSkinnedMesh('M_Hair', hairPts, donorBones.map((b) => b.name), skin);
      part.geometry.attributes.skinWeight = { array: new Float32Array(w), count: 8, needsUpdate: false };
    }
    part.skeleton = { bones: donorBones, boneInverses: inverses };
    ps2Served = part;
    const meshes = [dhead, dbody, part];
    return { scene: { traverse(fn) { meshes.forEach(fn); } } };
  }
  // PS-6 target: core J_Root J_Hips J_Spine J_Neck J_Head (J_Head at
  // index 4), one shared bone-object set between the skeleton and the
  // traverse, and an instrumented skeleton on M_Head (the first
  // skinned mesh — targetSkinned). withChain adds same-named chain
  // bones (the Astrid/Kelly case: no copy needed).
  function ps6TargetFighter(withChain) {
    const names = ['J_Root', 'J_Hips', 'J_Spine', 'J_Neck', 'J_Head'];
    if (withChain) names.push('J_Hair', 'J_Hair_b', 'Hair_b00', 'Hair_b01', 'Hair_b00_00');
    const bones = [];
    let parent = null;
    const byName = {};
    names.forEach((n) => {
      const p = n === 'J_Hair' ? byName.J_Head : parent;
      const b = ps6Bone(n, p);
      bones.push(b); byName[n] = b;
      parent = b;
    });
    const head = fakeSkinnedMesh('M_Head', boxPts(0, 1.80, 0.02, 0.30, 0.40, 0.25),
      names, [0, 0, 0, 0]);
    const body = fakeSkinnedMesh('M_Body', boxPts(0, 0.90, 0.02, 1.80, 1.70, 0.40),
      names, [0, 0, 0, 0]);
    const M4 = sb3.THREE.Matrix4;
    const ibm = (x, y, z) => {
      const m = new M4();
      m.elements[12] = -x; m.elements[13] = -y; m.elements[14] = -z;
      return m;
    };
    const inverses = bones.map((b) =>
      (b.name === 'J_Head' ? ibm(0, 1.60, 0)
        : b.name === 'J_Neck' ? ibm(0, 1.47, 0) : ibm(0, 0, 0)));
    const skel = {
      bones, boneInverses: inverses,
      boneTexture: { disposed: false, dispose() { this.disposed = true; } },
      initCalls: 0,
      init() { this.initCalls++; },
    };
    head.skeleton = skel;
    const all = [head, body].concat(bones);
    const f = {
      name: 'PS6 Target',
      model: {
        traverse(cb) { all.forEach(cb); },
        _meshes: [head, body],
        scale: fakeScale(),
        userData: {},
        add(o) { o.parent = f.model; f.model._meshes.push(o); all.push(o); },
        remove(o) { const i = f.model._meshes.indexOf(o); if (i >= 0) f.model._meshes.splice(i, 1); },
      },
      modelUrl: 'fake://ps6-target.glb',
    };
    f.model._skeleton = skel;
    f.model._bones = bones;
    return f;
  }

  console.log('== PS-6 hair-chain copy ==');
  // Chain copy: chained donor (5 chain bones incl. the zero-weight
  // J_Hair/J_Hair_b anchors) onto a chain-less target. Copied
  // indices: J_Hair 5, J_Hair_b 6, Hair_b00 7, Hair_b01 8,
  // Hair_b00_00 9 (depth order, parents first).
  {
    const f = ps6TargetFighter(false);
    const skel = f.model._skeleton;
    const tex = skel.boneTexture;
    const r = await B3.setPart(f, 'HAIR', 'fake://donor-hair-chain.glb');
    check('setPart HAIR (chained donor) ok', r.ok === true, r);
    check('chainCopied lists all 5 chain bones',
      r.chainCopied && r.chainCopied.length === 5 &&
      ['J_Hair', 'J_Hair_b', 'Hair_b00', 'Hair_b00_00', 'Hair_b01']
        .every((n) => r.chainCopied.indexOf(n) >= 0), r.chainCopied);
    check('chainFallback null on a copy', r.chainFallback === null, r.chainFallback);
    check('chain frame canonical', r.chainFrame === 'canonical', r.chainFrame);
    check('skeleton grew 5 -> 10', skel.bones.length === 10, skel.bones.length);
    check('boneInverses grew 5 -> 10', skel.boneInverses.length === 10, skel.boneInverses.length);
    // The copied IBM is RECOMPUTED from the copied bone's world bind
    // (step 6) — identity here, since the stub's matrixWorlds are
    // identity. The sharp check (IBM == inverse of a real world bind)
    // is the browser proof's Astrid render, not the stub.
    check('canonical frame: copied IBM recomputed from the world bind (identity in the stub)',
      skel.boneInverses[5] && skel.boneInverses[5].elements[0] === 1 &&
      skel.boneInverses[5].elements[5] === 1 && skel.boneInverses[5].elements[13] === 0,
      skel.boneInverses[5] && skel.boneInverses[5].elements);
    const byName = {};
    skel.bones.forEach((b) => { byName[b.name] = b; });
    check('copied J_Hair parents to the TARGET J_Head object',
      byName.J_Hair && byName.J_Hair.parent === byName.J_Head);
    check('copied Hair_b00 parents to copied J_Hair_b',
      byName.Hair_b00 && byName.Hair_b00.parent === byName.J_Hair_b);
    check('copied Hair_b00_00 parents to copied Hair_b00',
      byName.Hair_b00_00 && byName.Hair_b00_00.parent === byName.Hair_b00);
    check('boneTexture disposed + nulled',
      tex.disposed === true && skel.boneTexture === null,
      'disposed=' + tex.disposed + ' texture=' + skel.boneTexture);
    check('skeleton.init called', skel.initCalls >= 1, skel.initCalls);
    const si = ps2Served ? ps2Served.geometry.attributes.skinIndex.array : null;
    check('remap binds hair to the COPIED chain (v1 Hair_b00 -> 7, v2 Hair_b00_00 -> 9, v3 Hair_b01 -> 8)',
      si && si[4] === 7 && si[8] === 9 && si[9] === 7 && si[12] === 8,
      si && ('v1=' + si[4] + ' v2=' + si[8] + ',' + si[9] + ' v3=' + si[12]));
    check('remap binds J_Head weights to the target J_Head (2 -> 4)',
      si && si[0] === 4 && si[5] === 4, si && ('v0=' + si[0] + ' v1s1=' + si[5]));
    check('zero-weight J_Hair/J_Hair_b still remap to the copied chain (3 -> 5, 4 -> 6)',
      si && si[24] === 5 && si[28] === 6, si && ('v6=' + si[24] + ' v7=' + si[28]));
    check('chain tracked on userData with baseCount 5',
      f.model.userData._psHairChain &&
      f.model.userData._psHairChain.baseCount === 5 &&
      f.model.userData._psHairChain.bones.length === 5,
      f.model.userData._psHairChain);
  }
  // Same-name target (Astrid/Kelly case): the chain names already
  // resolve — no copy, no bone-count change, remap hits the target's
  // own chain bones.
  {
    const f = ps6TargetFighter(true);
    const skel = f.model._skeleton;
    const r = await B3.setPart(f, 'HAIR', 'fake://donor-hair-chain.glb');
    check('same-name target: setPart ok', r.ok === true, r);
    check('same-name target: no copy (chainCopied empty)',
      r.chainCopied && r.chainCopied.length === 0, r.chainCopied);
    check('same-name target: fallback no-chain', r.chainFallback === 'no-chain', r.chainFallback);
    check('same-name target: bone count unchanged (10)', skel.bones.length === 10, skel.bones.length);
    const si = ps2Served ? ps2Served.geometry.attributes.skinIndex.array : null;
    check('same-name target: hair remaps to the target OWN chain bones (v1 -> 7)',
      si && si[4] === 7, si && ('v1=' + si[4]));
  }
  // Chain-less donor (bob/buzz): J_Head fallback, no copy.
  {
    const f = ps6TargetFighter(false);
    const skel = f.model._skeleton;
    const r = await B3.setPart(f, 'HAIR', 'fake://donor-hair-headonly.glb');
    check('chain-less donor: setPart ok', r.ok === true, r);
    check('chain-less donor: fallback no-chain', r.chainFallback === 'no-chain', r.chainFallback);
    check('chain-less donor: bone count unchanged (5)', skel.bones.length === 5, skel.bones.length);
    const si = ps2Served ? ps2Served.geometry.attributes.skinIndex.array : null;
    check('chain-less donor: hair remaps to J_Head (2 -> 4)',
      si && si[0] === 4, si && ('v0=' + si[0]));
  }
  // Flipped-frame donor (raw-converted mirrored skeleton): the chain
  // IS copied — the frame check verifies the flip (donor head bind
  // (0, 0.40, 0), target (0, 1.60, 0) -> C = 2.00, neck verified)
  // and each copied bone's IBM is recomputed from its world bind.
  {
    const f = ps6TargetFighter(false);
    const skel = f.model._skeleton;
    const r = await B3.setPart(f, 'HAIR', 'fake://donor-hair-mirrored.glb');
    check('flipped donor: setPart ok', r.ok === true, r);
    check('flipped donor: chain copied (5 bones)',
      r.chainCopied && r.chainCopied.length === 5, r.chainCopied);
    check('flipped donor: frame flipped', r.chainFrame === 'flipped', r.chainFrame);
    check('flipped donor: no fallback', r.chainFallback === null, r.chainFallback);
    check('flipped donor: bones 5 -> 10', skel.bones.length === 10, skel.bones.length);
    const ibm = skel.boneInverses[5]; // copied J_Hair
    check('flipped donor: copied IBM recomputed from the world bind (identity in the stub)',
      ibm && ibm.elements[0] === 1 && ibm.elements[5] === 1 &&
      ibm.elements[10] === 1 && ibm.elements[13] === 0,
      ibm && ibm.elements);
    const si = ps2Served ? ps2Served.geometry.attributes.skinIndex.array : null;
    check('flipped donor: hair remaps to the copied chain (v1 -> 7)',
      si && si[4] === 7, si && ('v1=' + si[4]));
  }
  // Neither-frame donor: the flip verification fails, so the swap
  // still succeeds but the chain is NOT copied — the hair falls back
  // to J_Head exactly as before PS-6.
  {
    const f = ps6TargetFighter(false);
    const skel = f.model._skeleton;
    const r = await B3.setPart(f, 'HAIR', 'fake://donor-hair-weird.glb');
    check('neither-frame donor: setPart still ok (fallback, not failure)', r.ok === true, r);
    check('neither-frame donor: fallback non-canonical-donor',
      r.chainFallback === 'non-canonical-donor', r.chainFallback);
    check('neither-frame donor: bone count unchanged (5)', skel.bones.length === 5, skel.bones.length);
    const si = ps2Served ? ps2Served.geometry.attributes.skinIndex.array : null;
    check('neither-frame donor: chain weights fall back to J_Head (v1 -> 4)',
      si && si[4] === 4, si && ('v1=' + si[4]));
  }
  // Re-swap idempotency: the first chain comes out before the second
  // goes in — no stacking, no duplicate names, one M_Hair.
  {
    const f = ps6TargetFighter(false);
    const skel = f.model._skeleton;
    await B3.setPart(f, 'HAIR', 'fake://donor-hair-chain.glb');
    const r = await B3.setPart(f, 'HAIR', 'fake://donor-hair-chain.glb');
    check('re-swap: ok', r.ok === true, r);
    check('re-swap: bone count back to 10, not 15', skel.bones.length === 10, skel.bones.length);
    const names = skel.bones.map((b) => b.name);
    check('re-swap: no duplicate bone names',
      new Set(names).size === names.length, names);
    const hairs = f.model._meshes.filter((m) => m.name === 'M_Hair');
    check('re-swap: exactly one M_Hair mesh on the model', hairs.length === 1, hairs.length);
  }
  // removePart takes the chain with it.
  {
    const f = ps6TargetFighter(false);
    const skel = f.model._skeleton;
    await B3.setPart(f, 'HAIR', 'fake://donor-hair-chain.glb');
    const rr = B3.removePart(f, 'HAIR');
    check('removePart HAIR ok', rr.ok === true, rr);
    check('removePart takes the chain with it (bones back to 5)',
      skel.bones.length === 5, skel.bones.length);
    check('removePart clears the chain record', !f.model.userData._psHairChain);
  }
  // Non-hair swaps are untouched by the chain copy.
  {
    const f = ps6TargetFighter(false);
    const skel = f.model._skeleton;
    const r = await B3.setPart(f, 'TIGHTS', 'fake://donor-tights.glb');
    check('non-hair swap ok', r.ok === true, r);
    check('non-hair swap: chainCopied empty, chainFallback null',
      r.chainCopied && r.chainCopied.length === 0 && r.chainFallback === null, r);
    check('non-hair swap: bone count unchanged (5)', skel.bones.length === 5, skel.bones.length);
  }
  // Tail-mismatch safety: when something else appended a bone after
  // the chain, removePart must NOT truncate (that would corrupt live
  // skin indices) — the chain stays, and the record is kept.
  {
    const f = ps6TargetFighter(false);
    const skel = f.model._skeleton;
    await B3.setPart(f, 'HAIR', 'fake://donor-hair-chain.glb');
    skel.bones.push(ps6Bone('J_Stray', null));
    skel.boneInverses.push(new sb3.THREE.Matrix4());
    B3.removePart(f, 'HAIR');
    check('tail mismatch: chain left in place (bones stay 11)',
      skel.bones.length === 11, skel.bones.length);
    check('tail mismatch: chain record kept', !!f.model.userData._psHairChain);
  }
  // _bindPosFromInverse unit tests.
  {
    const f = ps6TargetFighter(false);
    const skel = f.model._skeleton;
    const p = B3._bindPosFromInverse(skel, 4);
    check('_bindPosFromInverse reads J_Head bind (0, 1.60, 0)',
      p && Math.abs(p[0]) < 1e-6 && Math.abs(p[1] - 1.60) < 1e-6 && Math.abs(p[2]) < 1e-6, p);
    check('_bindPosFromInverse null without boneInverses',
      B3._bindPosFromInverse({ bones: [] }, 0) === null);
  }

  console.log('== status ==');
  const s = B.status();
  check('status reports named catalog', s.catalog === 'named', s.catalog);
  check('status reports hooks', s.hooks && s.hooks.three === false && s.hooks.gltfLoader === false, s.hooks);
  check('status reports height hook absent in main sandbox', s.hooks.targetHeight === false);

  console.log('\n' + passed + ' passed, ' + failed + ' failed');
  if (failed) { console.log('failures: ' + failures.join(', ')); process.exit(1); }
})().catch((e) => { console.error('harness crashed:', e); process.exit(2); });
