'use strict';
/**
 * harness.cjs — node vm harness for the PPP + M-Hero physics pull-in (lane C2).
 *
 * Loads the 10 package modules in manifest order into a vm sandbox with
 * stubbed THREE / Rapier (0.14-shaped) / Jolt (1.1.1-shaped) / document,
 * then runs every module's selfTest plus behavioural checks:
 *   - install never throws; kill switches disable cleanly
 *   - no-op-when-absent (no Rapier / no Jolt / no THREE / no ACTIVERAGDOLL)
 *   - drive-gated M-Hero modules never touch bodies while drive is off
 *   - pure-core checks (XPBD convergence, twoBoneIK lengths, Moveset
 *     normalization of the real sample-brawler.json, FightCore determinism,
 *     FaceCore channels, jiggle chain detection on a stub skeleton)
 *   - contact-rig happy paths with the stub engines (Rapier + Jolt),
 *     including a synthetic cross-model contact event
 *   - M-Hero customize: real accessory manifests load + normalize through
 *     the fetch stub; attach via a stub GLTFLoader; face-paint failure paths
 *
 * Loads ONLY the authored package modules — never the staged sources and
 * never the bannon-upgrade repo. Run:  node tools/ppp-physics/harness.cjs
 * Exit 0 = all checks pass; exit 1 = any check fails (details on stdout).
 */
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const PKG = path.resolve(__dirname, '..', '..');
const MODULES_DIR = path.join(PKG, 'src', 'modules');
const MANIFEST = JSON.parse(fs.readFileSync(path.join(MODULES_DIR, 'manifest.json'), 'utf8'));
const MODULE_FILES = MANIFEST.modules.map(m => m.file).filter(f => f.startsWith('BANNON_PPP_') || f.startsWith('BANNON_MHERO_'));

/* ------------------------------------------------------------------ */
/* Results                                                             */
/* ------------------------------------------------------------------ */
let PASS = 0, FAIL = 0;
const failures = [];
function check(name, cond, extra) {
  if (cond) { PASS++; console.log('  PASS  ' + name); }
  else {
    FAIL++;
    failures.push(name);
    console.log('  FAIL  ' + name + (extra !== undefined ? '  :: ' + extra : ''));
  }
}
function section(title) { console.log('\n== ' + title + ' =='); }
function safe(fn) { try { return { ok: true, v: fn() }; } catch (e) { return { ok: false, e: e }; } }
/* Circular-safe stringify (contact metrics can carry bone/link refs). */
function J(x) {
  const seen = new Set();
  try {
    return JSON.stringify(x, (k, v) => {
      if (v && typeof v === 'object') {
        if (seen.has(v)) return '[circular]';
        seen.add(v);
        if (v.isBone || v.isObject3D) return '[Object3D ' + (v.name || '') + ']';
      }
      return v;
    });
  } catch (e) { return '[unstringifiable: ' + e.message + ']'; }
}

/* ------------------------------------------------------------------ */
/* THREE stub (r128-shaped, translation-only matrices)                 */
/* ------------------------------------------------------------------ */
class V3 {
  constructor(x, y, z) { this.x = x || 0; this.y = y || 0; this.z = z || 0; }
  set(x, y, z) { this.x = x; this.y = y; this.z = z; return this; }
  setScalar(s) { this.x = s; this.y = s; this.z = s; return this; }
  copy(v) { this.x = v.x; this.y = v.y; this.z = v.z; return this; }
  clone() { return new V3(this.x, this.y, this.z); }
  add(v) { this.x += v.x; this.y += v.y; this.z += v.z; return this; }
  sub(v) { this.x -= v.x; this.y -= v.y; this.z -= v.z; return this; }
  addVectors(a, b) { this.x = a.x + b.x; this.y = a.y + b.y; this.z = a.z + b.z; return this; }
  subVectors(a, b) { this.x = a.x - b.x; this.y = a.y - b.y; this.z = a.z - b.z; return this; }
  addScaledVector(v, s) { this.x += v.x * s; this.y += v.y * s; this.z += v.z * s; return this; }
  multiplyScalar(s) { this.x *= s; this.y *= s; this.z *= s; return this; }
  divideScalar(s) { return this.multiplyScalar(s !== 0 ? 1 / s : 0); }
  length() { return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z); }
  lengthSq() { return this.x * this.x + this.y * this.y + this.z * this.z; }
  normalize() { return this.divideScalar(this.length() || 1); }
  dot(v) { return this.x * v.x + this.y * v.y + this.z * v.z; }
  cross(v) { return this.crossVectors(this, v); }
  crossVectors(a, b) {
    const x = a.y * b.z - a.z * b.y, y = a.z * b.x - a.x * b.z, z = a.x * b.y - a.y * b.x;
    this.x = x; this.y = y; this.z = z; return this;
  }
  distanceTo(v) { const dx = this.x - v.x, dy = this.y - v.y, dz = this.z - v.z; return Math.sqrt(dx * dx + dy * dy + dz * dz); }
  distanceToSquared(v) { const dx = this.x - v.x, dy = this.y - v.y, dz = this.z - v.z; return dx * dx + dy * dy + dz * dz; }
  lerp(v, a) { this.x += (v.x - this.x) * a; this.y += (v.y - this.y) * a; this.z += (v.z - this.z) * a; return this; }
  lerpVectors(a, b, t) { this.copy(a).lerp(b, t); return this; }
  setFromMatrixPosition(m) { const e = m.elements; this.x = e[12]; this.y = e[13]; this.z = e[14]; return this; }
  setFromMatrixScale(m) { return this.set(1, 1, 1); }
  applyQuaternion(q) {
    const x = this.x, y = this.y, z = this.z, qx = q.x, qy = q.y, qz = q.z, qw = q.w;
    const ix = qw * x + qy * z - qz * y, iy = qw * y + qz * x - qx * z, iz = qw * z + qx * y - qy * x, iw = -qx * x - qy * y - qz * z;
    this.x = ix * qw + iw * -qx + iy * -qz - iz * -qy;
    this.y = iy * qw + iw * -qy + iz * -qx - ix * -qz;
    this.z = iz * qw + iw * -qz + ix * -qy - iy * -qx;
    return this;
  }
  applyMatrix4(m) {
    const e = m.elements, x = this.x, y = this.y, z = this.z;
    this.x = e[0] * x + e[4] * y + e[8] * z + e[12];
    this.y = e[1] * x + e[5] * y + e[9] * z + e[13];
    this.z = e[2] * x + e[6] * y + e[10] * z + e[14];
    return this;
  }
  transformDirection(m) { return this.applyMatrix4(m).normalize(); }
  fromBufferAttribute(a, i) { this.x = a.getX(i); this.y = a.getY(i); this.z = a.getZ(i); return this; }
  toArray(a, o) { a = a || []; o = o || 0; a[o] = this.x; a[o + 1] = this.y; a[o + 2] = this.z; return a; }
  equals(v) { return this.x === v.x && this.y === v.y && this.z === v.z; }
  angleTo(v) { const d = this.dot(v) / (this.length() * v.length() || 1); return Math.acos(Math.min(1, Math.max(-1, d))); }
}
class Quat {
  constructor(x, y, z, w) { this.x = x || 0; this.y = y || 0; this.z = z || 0; this.w = (w === undefined ? 1 : w); }
  set(x, y, z, w) { this.x = x; this.y = y; this.z = z; this.w = w; return this; }
  copy(q) { this.x = q.x; this.y = q.y; this.z = q.z; this.w = q.w; return this; }
  clone() { return new Quat(this.x, this.y, this.z, this.w); }
  invert() { this.x *= -1; this.y *= -1; this.z *= -1; return this; }
  multiply(q) {
    const x = this.x, y = this.y, z = this.z, w = this.w;
    this.x = w * q.x + x * q.w + y * q.z - z * q.y;
    this.y = w * q.y - x * q.z + y * q.w + z * q.x;
    this.z = w * q.z + x * q.y - y * q.x + z * q.w;
    this.w = w * q.w - x * q.x - y * q.y - z * q.z;
    return this;
  }
  premultiply(q) { return this.copy(new Quat().copy(q).multiply(this)); }
  setFromUnitVectors(vFrom, vTo) {
    let r = vFrom.dot(vTo) + 1;
    if (r < 0.000001) {
      r = 0;
      if (Math.abs(vFrom.x) > Math.abs(vFrom.z)) this.set(-vFrom.y, vFrom.x, 0, r);
      else this.set(0, -vFrom.z, vFrom.y, r);
    } else {
      const c = new V3().crossVectors(vFrom, vTo);
      this.set(c.x, c.y, c.z, r);
    }
    return this.normalize();
  }
  normalize() {
    const l = Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z + this.w * this.w) || 1;
    this.x /= l; this.y /= l; this.z /= l; this.w /= l; return this;
  }
  slerp(qb, t) {
    const x = this.x, y = this.y, z = this.z, w = this.w;
    let cosHalfTheta = w * qb.w + x * qb.x + y * qb.y + z * qb.z;
    let qx = qb.x, qy = qb.y, qz = qb.z, qw = qb.w;
    if (cosHalfTheta < 0) { qx = -qx; qy = -qy; qz = -qz; qw = -qw; cosHalfTheta = -cosHalfTheta; }
    if (cosHalfTheta >= 1.0) { return this; }
    const sq = 1 - cosHalfTheta * cosHalfTheta;
    if (sq <= 0.000001) { this.x = x + t * (qx - x); this.y = y + t * (qy - y); this.z = z + t * (qz - z); this.w = w + t * (qw - w); return this.normalize(); }
    const sinHalfTheta = Math.sqrt(sq), halfTheta = Math.atan2(sinHalfTheta, cosHalfTheta);
    const ratioA = Math.sin((1 - t) * halfTheta) / sinHalfTheta, ratioB = Math.sin(t * halfTheta) / sinHalfTheta;
    this.x = x * ratioA + qx * ratioB; this.y = y * ratioA + qy * ratioB; this.z = z * ratioA + qz * ratioB; this.w = w * ratioA + qw * ratioB;
    return this;
  }
  setFromRotationMatrix(m) { return this.set(0, 0, 0, 1); }
  setFromEuler(e) { return this.set(0, 0, 0, 1); }
  angleTo(q) { return 2 * Math.acos(Math.min(1, Math.abs(this.x * q.x + this.y * q.y + this.z * q.z + this.w * q.w))); }
}
class M4 {
  constructor() { this.elements = [1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]; }
  identity() { const e = this.elements; for (let i = 0; i < 16; i++) e[i] = (i % 5 === 0) ? 1 : 0; return this; }
  copy(m) { for (let i = 0; i < 16; i++) this.elements[i] = m.elements[i]; return this; }
  clone() { return new M4().copy(this); }
  setPosition(v) { this.elements[12] = v.x; this.elements[13] = v.y; this.elements[14] = v.z; return this; }
  makeRotationFromQuaternion(q) { return this.identity(); }
  makeTranslation(x, y, z) { this.identity(); this.elements[12] = x; this.elements[13] = y; this.elements[14] = z; return this; }
  multiply(m) {
    // translation-only multiply: rotations are identity in this stub
    const e = this.elements, f = m.elements;
    e[12] += f[12]; e[13] += f[13]; e[14] += f[14]; return this;
  }
  multiplyMatrices(a, b) { return this.copy(a).multiply(b); }
  invert() {
    // translation-only invert (rotations are identity in this stub)
    this.elements[12] = -this.elements[12]; this.elements[13] = -this.elements[13]; this.elements[14] = -this.elements[14]; return this;
  }
  decompose(p, q, s) { p.setFromMatrixPosition(this); q.set(0, 0, 0, 1); s.set(1, 1, 1); return this; }
  compose(p, q, s) { return this.identity().setPosition(p); }
}
class Euler {
  constructor(x, y, z) { this.x = x || 0; this.y = y || 0; this.z = z || 0; this.order = 'XYZ'; }
  set(x, y, z, o) { this.x = x; this.y = y; this.z = z; if (o) this.order = o; return this; }
  copy(e) { this.x = e.x; this.y = e.y; this.z = e.z; return this; }
  clone() { return new Euler(this.x, this.y, this.z); }
}
class FakeObject {
  constructor() {
    this.name = '';
    this.position = new V3(); this.quaternion = new Quat(); this.scale = new V3(1, 1, 1);
    this.rotation = new Euler();
    this.parent = null; this.children = [];
    this.userData = {};
    this.matrixWorld = new M4();
    this.visible = true;
    this.isObject3D = true;
  }
  add(o) { if (o.parent) o.parent.remove(o); o.parent = this; this.children.push(o); return this; }
  remove(o) { const i = this.children.indexOf(o); if (i >= 0) { this.children.splice(i, 1); o.parent = null; } return this; }
  traverse(cb) { cb(this); for (const c of this.children.slice()) c.traverse(cb); }
  updateMatrixWorld(force) {
    // world position = sum of ancestor positions (rotations ignored in stub)
    let wx = this.position.x, wy = this.position.y, wz = this.position.z, p = this.parent;
    while (p) { wx += p.position.x; wy += p.position.y; wz += p.position.z; p = p.parent; }
    this.matrixWorld.identity().setPosition(new V3(wx, wy, wz));
    for (const c of this.children) c.updateMatrixWorld(force);
    return this;
  }
  updateWorldMatrix() { return this.updateMatrixWorld(true); }
  getWorldPosition(target) { this.updateMatrixWorld(true); return (target || new V3()).setFromMatrixPosition(this.matrixWorld); }
  getWorldQuaternion(target) { return (target || new Quat()).set(0, 0, 0, 1); }
  getWorldScale(target) { return (target || new V3()).set(1, 1, 1); }
  worldToLocal(v) { const wp = this.getWorldPosition(new V3()); return v.sub(wp); }
  localToWorld(v) { const wp = this.getWorldPosition(new V3()); return v.add(wp); }
  lookAt() {}
  clone() { const c = new FakeObject(); c.name = this.name; c.position.copy(this.position); return c; }
}
class Bone extends FakeObject { constructor() { super(); this.isBone = true; } }
class Mesh extends FakeObject {
  constructor(geometry, material) { super(); this.isMesh = true; this.geometry = geometry || null; this.material = material || null; }
}
class SkinnedMesh extends Mesh {
  constructor(geometry, material) {
    super(geometry, material); this.isSkinnedMesh = true; this.skeleton = null;
    this.bindMatrix = new M4(); this.bindMatrixInverse = new M4();
  }
  bind(skeleton, bindMatrix) { this.skeleton = skeleton; if (bindMatrix) this.bindMatrix.copy(bindMatrix); }
  boneTransform(index, target) { return target; }
}
class BufferAttribute {
  constructor(array, itemSize) { this.array = array; this.itemSize = itemSize; this.count = array.length / itemSize; this.needsUpdate = false; }
  getX(i) { return this.array[i * this.itemSize]; }
  getY(i) { return this.array[i * this.itemSize + 1]; }
  getZ(i) { return this.array[i * this.itemSize + 2]; }
  getW(i) { return this.array[i * this.itemSize + 3]; }
  setX(i, v) { this.array[i * this.itemSize] = v; return this; }
  setXYZ(i, x, y, z) { const o = i * this.itemSize; this.array[o] = x; this.array[o + 1] = y; this.array[o + 2] = z; return this; }
  setXYZW(i, x, y, z, w) { const o = i * this.itemSize; this.array[o] = x; this.array[o + 1] = y; this.array[o + 2] = z; this.array[o + 3] = w; return this; }
  setUsage() { return this; }
}
class BufferGeometry {
  constructor() { this.attributes = {}; this.index = null; this.morphAttributes = {}; this.userData = {}; }
  setAttribute(name, attr) { this.attributes[name] = attr; return this; }
  getAttribute(name) { return this.attributes[name] || null; }
  setIndex(idx) { this.index = Array.isArray(idx) ? { array: idx, count: idx.length } : idx; return this; }
  getIndex() { return this.index; }
  computeVertexNormals() {}
  computeBoundingBox() {
    const p = this.attributes.position;
    this.boundingBox = { min: new V3(Infinity, Infinity, Infinity), max: new V3(-Infinity, -Infinity, -Infinity) };
    if (p) for (let i = 0; i < p.count; i++) {
      this.boundingBox.min.x = Math.min(this.boundingBox.min.x, p.getX(i));
      this.boundingBox.min.y = Math.min(this.boundingBox.min.y, p.getY(i));
      this.boundingBox.min.z = Math.min(this.boundingBox.min.z, p.getZ(i));
      this.boundingBox.max.x = Math.max(this.boundingBox.max.x, p.getX(i));
      this.boundingBox.max.y = Math.max(this.boundingBox.max.y, p.getY(i));
      this.boundingBox.max.z = Math.max(this.boundingBox.max.z, p.getZ(i));
    }
    return this;
  }
  computeBoundingSphere() {
    this.computeBoundingBox();
    const c = new V3().addVectors(this.boundingBox.min, this.boundingBox.max).multiplyScalar(0.5);
    this.boundingSphere = { center: c, radius: c.distanceTo(this.boundingBox.max) };
    return this;
  }
  dispose() {}
}
class Box3 {
  constructor() { this.min = new V3(Infinity, Infinity, Infinity); this.max = new V3(-Infinity, -Infinity, -Infinity); }
  setFromObject(obj) {
    const p = new V3();
    obj.traverse(o => { o.getWorldPosition(p); this.min.x = Math.min(this.min.x, p.x); this.min.y = Math.min(this.min.y, p.y); this.min.z = Math.min(this.min.z, p.z); this.max.x = Math.max(this.max.x, p.x); this.max.y = Math.max(this.max.y, p.y); this.max.z = Math.max(this.max.z, p.z); });
    if (!isFinite(this.min.x)) { this.min.set(-1, -1, -1); this.max.set(1, 1, 1); }
    return this;
  }
  containsPoint(p) { return p.x >= this.min.x && p.x <= this.max.x && p.y >= this.min.y && p.y <= this.max.y && p.z >= this.min.z && p.z <= this.max.z; }
  getCenter(t) { return (t || new V3()).addVectors(this.min, this.max).multiplyScalar(0.5); }
  getSize(t) { return (t || new V3()).subVectors(this.max, this.min); }
}
class Color {
  constructor(hex) { this.r = 1; this.g = 1; this.b = 1; if (typeof hex === 'number') this.setHex(hex); }
  setHex(h) { this.r = ((h >> 16) & 255) / 255; this.g = ((h >> 8) & 255) / 255; this.b = (h & 255) / 255; return this; }
  set(v) { if (typeof v === 'number') return this.setHex(v); return this; }
  clone() { const c = new Color(); c.r = this.r; c.g = this.g; c.b = this.b; return c; }
  offsetHSL() { return this; }
  getHexString() { return 'ffffff'; }
}
class Raycaster {
  constructor() { this.far = Infinity; this.near = 0; this.ray = { origin: new V3(), direction: new V3(0, 0, -1) }; this._hits = []; }
  set(o, d) { this.ray.origin.copy(o); this.ray.direction.copy(d).normalize(); return this; }
  intersectObject() { return this._hits.slice(); }
  intersectObjects() { return this._hits.slice(); }
}
function makeMaterial() {
  return {
    isMeshStandardMaterial: true, color: new Color(0xffffff), map: null, emissive: new Color(0x000000),
    transparent: false, opacity: 1, side: 0, needsUpdate: false, metalness: 0, roughness: 1,
    clone() { const m = makeMaterial(); m.color = this.color.clone(); return m; },
    dispose() {}
  };
}
function makeThree() {
  return {
    Vector3: V3, Quaternion: Quat, Matrix4: M4, Euler: Euler,
    Object3D: FakeObject, Bone: Bone, Mesh: Mesh, SkinnedMesh: SkinnedMesh,
    BufferAttribute: BufferAttribute, Float32BufferAttribute: class extends BufferAttribute {},
    BufferGeometry: BufferGeometry, Box3: Box3, Color: Color, Raycaster: Raycaster,
    MeshStandardMaterial: function () { return makeMaterial(); },
    MeshBasicMaterial: function () { return makeMaterial(); },
    CanvasTexture: function (canvas) { return { canvas: canvas, needsUpdate: false, colorSpace: null, anisotropy: 1 }; },
    AnimationClip: function (name, duration, tracks) { this.name = name; this.duration = duration; this.tracks = tracks || []; },
    NumberKeyframeTrack: function (name, times, values) { this.name = name; this.times = times; this.values = values; },
    QuaternionKeyframeTrack: function (name, times, values) { this.name = name; this.times = times; this.values = values; },
    VectorKeyframeTrack: function (name, times, values) { this.name = name; this.times = times; this.values = values; },
    sRGBEncoding: 3001, SRGBColorSpace: 'srgb', BackSide: 1, DoubleSide: 2, FrontSide: 0,
    AdditiveBlending: 2, NormalBlending: 1, LinearFilter: 1006, ClampToEdgeWrapping: 1001,
    REVISION: '128'
  };
}

/* A stub fighter skeleton: Mixamo-named bones, T-pose positions. */
function makeSkeleton(THREE, opts) {
  opts = opts || {};
  const bones = {};
  const defs = [
    ['Hips', null, [0, 0.95, 0]],
    ['Spine', 'Hips', [0, 0.15, 0]],
    ['Spine1', 'Spine', [0, 0.12, 0]],
    ['Spine2', 'Spine1', [0, 0.12, 0]],
    ['Neck', 'Spine2', [0, 0.10, 0]],
    ['Head', 'Neck', [0, 0.10, 0]],
    ['LeftShoulder', 'Spine2', [-0.18, 0.05, 0]],
    ['LeftArm', 'LeftShoulder', [-0.12, -0.05, 0]],
    ['LeftForeArm', 'LeftArm', [-0.28, 0, 0]],
    ['LeftHand', 'LeftForeArm', [-0.25, 0, 0]],
    ['RightShoulder', 'Spine2', [0.18, 0.05, 0]],
    ['RightArm', 'RightShoulder', [0.12, -0.05, 0]],
    ['RightForeArm', 'RightArm', [0.28, 0, 0]],
    ['RightHand', 'RightForeArm', [0.25, 0, 0]],
    ['LeftUpLeg', 'Hips', [-0.10, -0.05, 0]],
    ['LeftLeg', 'LeftUpLeg', [0, -0.40, 0]],
    ['LeftFoot', 'LeftLeg', [0, -0.40, 0]],
    ['LeftToeBase', 'LeftFoot', [0, -0.08, 0.05]],
    ['RightUpLeg', 'Hips', [0.10, -0.05, 0]],
    ['RightLeg', 'RightUpLeg', [0, -0.40, 0]],
    ['RightFoot', 'RightLeg', [0, -0.40, 0]],
    ['RightToeBase', 'RightFoot', [0, -0.08, 0.05]]
  ];
  if (opts.hair) {
    defs.push(['Hair1', 'Head', [0, 0.05, -0.02]], ['Hair2', 'Hair1', [0, 0.08, 0]], ['Hair3', 'Hair2', [0, 0.08, 0]]);
  }
  const root = new THREE.Object3D(); root.name = opts.name || 'FighterRoot';
  for (const [name, parent, pos] of defs) {
    const b = new THREE.Bone(); b.name = name;
    b.position.set(pos[0], pos[1], pos[2]);
    bones[name] = b;
    (parent ? bones[parent] : root).add(b);
  }
  root.updateMatrixWorld(true);
  root.userData.__bones = bones;
  return root;
}

/* ------------------------------------------------------------------ */
/* Rapier stub (0.14-shaped API surface the contact rig uses)          */
/* ------------------------------------------------------------------ */
function makeRapier() {
  let nextHandle = 1;
  const bodies = new Map(), colliders = new Map();
  class FakeDesc {
    constructor() { this.translation = { x: 0, y: 0, z: 0 }; this.rotation = { x: 0, y: 0, z: 0, w: 1 }; }
    setTranslation(x, y, z) { this.translation = { x, y, z }; return this; }
    setRotation(q) { this.rotation = { x: q.x, y: q.y, z: q.z, w: q.w }; return this; }
    setLinearDamping(v) { this.linDamp = v; return this; }
    setAngularDamping(v) { this.angDamp = v; return this; }
    setFriction(v) { this.friction = v; return this; }
    setRestitution(v) { this.restitution = v; return this; }
    setActiveEvents(v) { this.activeEvents = v; return this; }
    setCollisionGroups(v) { this.collisionGroups = v; return this; }
    setContactForceEventThreshold(v) { this.cfet = v; return this; }
    setDensity(v) { this.density = v; return this; }
    setSensor(v) { this.sensor = v; return this; }
  }
  class FakeBody {
    constructor(desc) {
      this.handle = nextHandle++;
      this.translation_ = { x: desc.translation.x, y: desc.translation.y, z: desc.translation.z };
      this.rotation_ = { x: desc.rotation.x, y: desc.rotation.y, z: desc.rotation.z, w: desc.rotation.w };
      this.linvel_ = { x: 0, y: 0, z: 0 };
      this.lockedTranslations = false; this.lockedRotations = false; this.gravityScale = 1;
      this.impulses = [];
    }
    lockTranslations(v) { this.lockedTranslations = v; }
    lockRotations(v) { this.lockedRotations = v; }
    setGravityScale(v, wake) { this.gravityScale = v; }
    setLinvel(v, wake) { this.linvel_ = { x: v.x, y: v.y, z: v.z }; }
    linvel() { return this.linvel_; }
    setTranslation(v, wake) { this.translation_ = { x: v.x, y: v.y, z: v.z }; }
    translation() { return this.translation_; }
    setRotation(q, wake) { this.rotation_ = { x: q.x, y: q.y, z: q.z, w: q.w }; }
    rotation() { return this.rotation_; }
    setNextKinematicTranslation(v) { this.translation_ = { x: v.x, y: v.y, z: v.z }; }
    setNextKinematicRotation(q) { this.rotation_ = { x: q.x, y: q.y, z: q.z, w: q.w }; }
    applyImpulse(v, wake) { this.impulses.push({ type: 'impulse', v }); }
    applyTorqueImpulse(v, wake) { this.impulses.push({ type: 'torque', v }); }
    applyImpulseAtPoint(v, p, wake) { this.impulses.push({ type: 'impulseAtPoint', v, p }); }
    userData = null;
  }
  class FakeCollider {
    constructor(desc, body) {
      this.handle = nextHandle++;
      this.desc = desc; this.body = body;
      this.collisionGroups = desc.collisionGroups || 0;
    }
    setCollisionGroups(v) { this.collisionGroups = v; }
    parent() { return this.body; }
  }
  class FakeWorld {
    constructor(gravity) {
      this.gravity = gravity;
      this.timestep = 1 / 60;
      this.joints = [];
      this.bodies = bodies; this.colliders = colliders;
    }
    createRigidBody(desc) { const b = new FakeBody(desc); bodies.set(b.handle, b); return b; }
    createCollider(desc, body) { const c = new FakeCollider(desc, body); colliders.set(c.handle, c); return c; }
    removeRigidBody(b, wake) { bodies.delete(b.handle); }
    removeCollider(c, wake) { colliders.delete(c.handle); }
    getRigidBody(handle) { return bodies.get(handle); }
    getCollider(handle) { return colliders.get(handle); }
    createImpulseJoint(params, a, b, wake) {
      const j = { params, bodyA: a, bodyB: b, handle: nextHandle++ };
      this.joints.push(j); return j;
    }
    removeImpulseJoint(j, wake) { const i = this.joints.indexOf(j); if (i >= 0) this.joints.splice(i, 1); }
    step(eq) { /* no physics in the stub — events are injected by the test */ }
    free() {}
  }
  class FakeEventQueue {
    constructor() { this.events = []; eventQueues.push(this); }
    drainCollisionEvents(cb) { for (const e of this.events.splice(0)) cb(e.h1, e.h2, e.started); }
    drainContactForceEvents() {}
  }
  const eventQueues = [];
  return {
    World: FakeWorld, EventQueue: FakeEventQueue,
    ColliderDesc: {
      cuboid: (hx, hy, hz) => { const d = new FakeDesc(); d.shape = 'cuboid'; d.halfExtents = { x: hx, y: hy, z: hz }; return d; },
      capsule: (hh, r) => { const d = new FakeDesc(); d.shape = 'capsule'; d.halfHeight = hh; d.radius = r; return d; },
      ball: (r) => { const d = new FakeDesc(); d.shape = 'ball'; d.radius = r; return d; }
    },
    RigidBodyDesc: {
      dynamic: () => { const d = new FakeDesc(); d.type = 'dynamic'; return d; },
      kinematicPositionBased: () => { const d = new FakeDesc(); d.type = 'kinematicPositionBased'; return d; },
      fixed: () => { const d = new FakeDesc(); d.type = 'fixed'; return d; }
    },
    JointData: {
      spherical: (a, b) => ({ type: 'spherical', anchorA: a, anchorB: b }),
      revolute: (a, axis) => ({ type: 'revolute', anchorA: a, axis }),
      fixed: (a, ar, b, br) => ({ type: 'fixed' })
    },
    ActiveEvents: { COLLISION_EVENTS: 1, CONTACT_FORCE_EVENTS: 2 },
    __bodies: bodies, __colliders: colliders, __eventQueues: eventQueues
  };
}

/* ------------------------------------------------------------------ */
/* Jolt stub (1.1.1-shaped API surface the Jolt rig uses)              */
/* ------------------------------------------------------------------ */
function makeJolt() {
  let nextSeq = 1;
  const bodyState = new Map(); // seq -> {pos:{x,y,z}, quat:{x,y,z,w}}
  let listener = null;
  class Vec3 {
    constructor(x, y, z) { this.x = x || 0; this.y = y || 0; this.z = z || 0; }
    Set(x, y, z) { this.x = x; this.y = y; this.z = z; return this; }
    GetX() { return this.x; } GetY() { return this.y; } GetZ() { return this.z; }
    SetX(v) { this.x = v; } SetY(v) { this.y = v; } SetZ(v) { this.z = v; }
  }
  class RVec3 extends Vec3 {}
  class Quat {
    constructor(x, y, z, w) { this.x = x || 0; this.y = y || 0; this.z = z || 0; this.w = (w === undefined ? 1 : w); }
    Set(x, y, z, w) { this.x = x; this.y = y; this.z = z; this.w = w; return this; }
    GetX() { return this.x; } GetY() { return this.y; } GetZ() { return this.z; } GetW() { return this.w; }
  }
  class BodyID {
    constructor(seq) { this.seq = seq; }
    GetIndex() { return this.seq & 0xffff; }
    GetIndexAndSequenceNumber() { return this.seq; }
    GetSequenceNumber() { return this.seq >> 16; }
  }
  class FakeBody {
    constructor(seq) { this.seq = seq; }
    GetID() { return new BodyID(this.seq); }
  }
  const bodyInterface = {
    CreateAndAddBody(bcs, activation) {
      const seq = nextSeq++;
      bodyState.set(seq, {
        pos: { x: bcs.pos.x, y: bcs.pos.y, z: bcs.pos.z },
        quat: { x: bcs.quat.x, y: bcs.quat.y, z: bcs.quat.z, w: bcs.quat.w },
        motionType: bcs.motionType, layer: bcs.layer
      });
      return new BodyID(seq);
    },
    RemoveBody(id) { bodyState.delete(id.seq); },
    DestroyBody(id) { bodyState.delete(id.seq); },
    GetPosition(id) { const s = bodyState.get(id.seq) || { pos: { x: 0, y: 0, z: 0 } }; return new Vec3(s.pos.x, s.pos.y, s.pos.z); },
    GetRotation(id) { const s = bodyState.get(id.seq) || { quat: { x: 0, y: 0, z: 0, w: 1 } }; return new Quat(s.quat.x, s.quat.y, s.quat.z, s.quat.w); },
    SetPositionAndRotation(id, pos, quat, activation) {
      const s = bodyState.get(id.seq); if (!s) return;
      s.pos = { x: pos.x, y: pos.y, z: pos.z }; s.quat = { x: quat.x, y: quat.y, z: quat.z, w: quat.w };
    }
  };
  const physicsSystem = {
    SetGravity(v) { this.gravity = v; },
    GetBodyInterface() { return bodyInterface; },
    SetContactListener(l) { listener = l; },
    Update() {}
  };
  class JoltInterface {
    constructor(settings) { this.settings = settings; }
    GetPhysicsSystem() { return physicsSystem; }
    Step(dt, steps) { /* events injected by the test via __injectContact */ }
  }
  class ShapeSettings {
    constructor() {}
    Create() { return { Get: () => ({ shape: this }) }; }
  }
  return {
    Vec3, RVec3, Quat, BodyID, Body: FakeBody,
    BroadPhaseLayer: class { constructor(v) { this.v = v; } },
    BroadPhaseLayerInterfaceTable: class {
      constructor() { this.map = {}; }
      MapObjectToBroadPhaseLayer(a, b) { this.map[a] = b; }
    },
    ObjectLayerPairFilterTable: class {
      constructor() { this.enabled = {}; }
      EnableCollision(a, b) { this.enabled[a + ':' + b] = true; }
    },
    ObjectVsBroadPhaseLayerFilterTable: class { constructor() {} },
    JoltSettings: class { constructor() {} },
    JoltInterface,
    ContactListenerJS: class { constructor() {} },
    BoxShapeSettings: class extends ShapeSettings { constructor(halfExtents) { super(); this.halfExtents = halfExtents; } },
    CapsuleShapeSettings: class extends ShapeSettings { constructor(hh, r) { super(); this.halfHeight = hh; this.radius = r; } },
    BodyCreationSettings: class {
      constructor(shape, pos, quat, motionType, layer) { this.shape = shape; this.pos = pos; this.quat = quat; this.motionType = motionType; this.layer = layer; }
      set_mAllowedDOFs(v) { this.allowedDOFs = v; }
      set_mAllowSleeping(v) { this.allowSleeping = v; }
    },
    SubShapeIDPair: class {
      constructor(h1, h2) { this.h1 = h1; this.h2 = h2; }
      GetBody1ID() { return new BodyID(this.h1); }
      GetBody2ID() { return new BodyID(this.h2); }
    },
    wrapPointer(ptr, Cls) { return ptr; },
    destroy() {},
    EMotionType_Static: 0, EMotionType_Kinematic: 1, EMotionType_Dynamic: 2,
    EActivation_DontActivate: 0, EActivation_Activate: 1,
    ValidateResult_AcceptAllContactsForThisBodyPair: 0,
    __bodyState: bodyState,
    __injectContact(h1, h2, started) {
      // Emulate the ContactListener callbacks the rig wires up.
      if (!listener) return;
      if (started && listener.OnContactAdded) listener.OnContactAdded(new FakeBody(h1), new FakeBody(h2));
      if (!started && listener.OnContactRemoved) listener.OnContactRemoved(new (this.SubShapeIDPair)(h1, h2));
    }
  };
}

/* ------------------------------------------------------------------ */
/* DOM / fetch / storage stubs                                         */
/* ------------------------------------------------------------------ */
function makeCanvas2D() {
  return {
    fillStyle: '', strokeStyle: '', globalAlpha: 1, globalCompositeOperation: 'source-over',
    lineWidth: 1, font: '', textAlign: '', textBaseline: '',
    fillRect() {}, strokeRect() {}, clearRect() {}, beginPath() {}, closePath() {},
    moveTo() {}, lineTo() {}, arc() {}, fill() {}, stroke() {}, save() {}, restore() {},
    translate() {}, rotate() {}, scale() {}, setTransform() {},
    drawImage() {}, getImageData() { return { data: new Uint8ClampedArray(4), width: 1, height: 1 }; },
    putImageData() {}, createRadialGradient() { return { addColorStop() {} }; },
    createLinearGradient() { return { addColorStop() {} }; },
    createPattern() { return null; }, measureText() { return { width: 0 }; },
    fillText() {}, strokeText() {}, clip() {}, setLineDash() {}
  };
}
function makeDOM() {
  const listeners = {};
  return {
    createElement(tag) {
      if (tag === 'canvas') {
        return {
          tagName: 'CANVAS', width: 0, height: 0, style: {},
          getContext(kind) { return kind === '2d' ? makeCanvas2D() : null; },
          toDataURL() { return 'data:image/png;base64,stub'; },
          addEventListener() {}, removeEventListener() {}
        };
      }
      if (tag === 'a') return { href: '', download: '', click() {}, style: {} };
      if (tag === 'img') return { style: {}, addEventListener() {} };
      return { tagName: tag.toUpperCase(), style: {}, addEventListener() {}, appendChild() {}, setAttribute() {} };
    },
    baseURI: 'http://localhost/',
    addEventListener(type, fn) { (listeners[type] = listeners[type] || []).push(fn); },
    removeEventListener() {},
    dispatchEvent() { return true; },
    body: { appendChild() {}, removeChild() {}, style: {} },
    documentElement: { style: {} },
    _listeners: listeners
  };
}
function makeFetch() {
  // Maps asset URLs to real files under the package so the customize
  // module loads the REAL M-Hero manifests through the fetch stub.
  return function fetchStub(url) {
    const u = String(url);
    const m = u.match(/assets\/(.+)$/);
    const local = m ? path.join(PKG, 'assets', m[1]) : null;
    if (local && fs.existsSync(local)) {
      const buf = fs.readFileSync(local);
      return Promise.resolve({
        ok: true, status: 200,
        json: () => Promise.resolve(JSON.parse(buf.toString('utf8'))),
        text: () => Promise.resolve(buf.toString('utf8')),
        arrayBuffer: () => Promise.resolve(buf.buffer.slice(buf.byteOffset, buf.byteOffset + buf.byteLength))
      });
    }
    return Promise.resolve({ ok: false, status: 404, json: () => Promise.reject(new Error('404')), text: () => Promise.resolve('') });
  };
}
function makeLocalStorage() {
  const map = new Map();
  return {
    getItem(k) { return map.has(k) ? map.get(k) : null; },
    setItem(k, v) { map.set(k, String(v)); },
    removeItem(k) { map.delete(k); },
    clear() { map.clear(); },
    _map: map
  };
}
class FakeImage {
  constructor() { this._src = ''; this.onload = null; this.onerror = null; this.width = 256; this.height = 256; }
  set src(v) {
    this._src = v;
    // Pattern PNGs do not exist (verified in the source repo) — the
    // painter must handle load failure. Fire onerror async.
    const self = this;
    setTimeout(() => { if (self.onerror) self.onerror(new Error('pattern missing: ' + v)); }, 0);
  }
  get src() { return this._src; }
}
class FakeCustomEvent {
  constructor(type, opts) { this.type = type; this.detail = (opts && opts.detail) || null; }
}

/* ------------------------------------------------------------------ */
/* Context builder + module loader                                     */
/* ------------------------------------------------------------------ */
function makeContext(opts) {
  opts = opts || {};
  const THREE = opts.noThree ? undefined : makeThree();
  const RAPIER = opts.noRapier ? undefined : makeRapier();
  const JOLT = opts.withJolt ? makeJolt() : undefined;
  const document = makeDOM();
  const events = [];
  const sandbox = {
    console: console,
    performance: performance,
    setTimeout: setTimeout, clearTimeout: clearTimeout,
    setInterval: setInterval, clearInterval: clearInterval,
    Promise: Promise, JSON: JSON, Math: Math, Object: Object, Array: Array,
    Map: Map, Set: Set, WeakMap: WeakMap, Error: Error, TypeError: TypeError,
    Uint8Array: Uint8Array, Uint16Array: Uint16Array, Uint32Array: Uint32Array,
    Float32Array: Float32Array, Float64Array: Float64Array, Uint8ClampedArray: Uint8ClampedArray,
    ArrayBuffer: ArrayBuffer, DataView: DataView,
    document: document,
    localStorage: makeLocalStorage(),
    fetch: makeFetch(),
    Image: FakeImage,
    CustomEvent: FakeCustomEvent,
    location: { href: 'http://localhost/', pathname: '/' },
    navigator: { userAgent: 'harness' },
    addEventListener(type, fn) { document.addEventListener(type, fn); },
    dispatchEvent(ev) { events.push(ev); return true; },
    _events: events
  };
  sandbox.window = sandbox;
  sandbox.self = sandbox;
  sandbox.globalThis = sandbox;
  if (THREE) { sandbox.THREE = THREE; }
  if (RAPIER) { sandbox.RAPIER = RAPIER; }
  if (JOLT) { sandbox.JOLT = JOLT; }
  if (opts.meshBVH) { sandbox.MeshBVHLib = opts.meshBVH; }
  if (opts.off) for (const k of Object.keys(opts.off)) sandbox['BANNON_' + k + '_OFF'] = opts.off[k];
  if (opts.activeRagdoll) {
    sandbox.BANNON_ACTIVERAGDOLL = {
      version: '1.0.0', world: RAPIER ? new RAPIER.World({ x: 0, y: -9.81, z: 0 }) : null,
      registerProp() { return { ok: true }; }, applyPropImpulse() { return { ok: true }; },
      balanceStep() { return { ok: true }; }, readGhost() { return null; },
      ikLeg() { return { ok: true }; }, dockReceiver() { return { ok: true }; },
      attachMotors() { return { ok: true }; }, selfTest() { return { pass: 1, fail: 0, total: 1, results: [] }; },
      enable() {}, disable() {}, statsSummary() { return {}; }
    };
  }
  if (opts.movement) {
    sandbox.BANNON_MOVEMENT = { version: '1.0.9', enabled: true, stats() { return {}; } };
  }
  if (opts.customize) {
    const providers = [];
    sandbox.BANNON_CUSTOMIZE = {
      version: '1.1.0',
      registerProvider(p) { providers.push(p); return { ok: true, id: p.id }; },
      _providers: providers
    };
  }
  const ctx = vm.createContext(sandbox);
  ctx.__harness = { THREE, RAPIER, JOLT, document, events };
  return ctx;
}

function loadModules(ctx, files) {
  files = files || MODULE_FILES;
  for (const f of files) {
    const code = fs.readFileSync(path.join(MODULES_DIR, f), 'utf8');
    const script = new vm.Script(code, { filename: f });
    script.runInContext(ctx);
  }
}

/* ------------------------------------------------------------------ */
/* Tests                                                               */
/* ------------------------------------------------------------------ */
const MODULE_GLOBALS = [
  'BANNON_PPP_RIG', 'BANNON_PPP_XPBD', 'BANNON_PPP_LOADERS', 'BANNON_PPP_CONTACT',
  'BANNON_PPP_CONTACT_JOLT', 'BANNON_PPP_BODY', 'BANNON_PPP_FIGHT', 'BANNON_PPP_ANIM',
  'BANNON_MHERO_PHYSICS', 'BANNON_MHERO_CUSTOMIZE'
];

function getMod(ctx, name) { return vm.runInContext('window.' + name, ctx); }

async function main() {
  /* ---------- main context: everything present ---------- */
  section('A. Install (THREE + Rapier + Jolt + ACTIVERAGDOLL + MOVEMENT + CUSTOMIZE)');
  const ctx = makeContext({ withJolt: true, activeRagdoll: true, movement: true, customize: true });
  const H = ctx.__harness;
  const loadErr = safe(() => loadModules(ctx));
  check('all 10 modules load without throwing', loadErr.ok, loadErr.e && loadErr.e.stack);
  for (const g of MODULE_GLOBALS) {
    const m = safe(() => getMod(ctx, g));
    check(g + ' installed', m.ok && !!m.v && m.v.version === '1.0.0', m.ok ? J(m.v && m.v.stats && m.v.stats()) : (m.e && m.e.message));
  }

  section('B. selfTest (every module, main context)');
  for (const g of MODULE_GLOBALS) {
    const r = safe(() => getMod(ctx, g).selfTest());
    const detail = r.ok ? r.v.results.filter(x => !x.pass).map(x => x.name + (x.error ? '(' + x.error + ')' : '')).join(', ') : (r.e && r.e.message);
    check(g + '.selfTest() 0 failures', r.ok && r.v.fail === 0, detail || ('pass ' + (r.v && r.v.pass) + '/' + (r.v && r.v.total)));
  }

  section('C. wire() reports hosts');
  const contactWire = getMod(ctx, 'BANNON_PPP_CONTACT').wire();
  check('CONTACT wire sees ACTIVERAGDOLL + MOVEMENT', contactWire.ok && contactWire.hosts.indexOf('BANNON_ACTIVERAGDOLL') >= 0 && contactWire.hosts.indexOf('BANNON_MOVEMENT') >= 0, J(contactWire.hosts));
  const custWire = getMod(ctx, 'BANNON_MHERO_CUSTOMIZE').wire();
  check('CUSTOMIZE wire registers providers with the engine', custWire.ok && custWire.providers && custWire.providers.length >= 3, J(custWire));
  const physWire = getMod(ctx, 'BANNON_MHERO_PHYSICS').wire();
  check('MHERO_PHYSICS wire reports drive unavailable (ragdoll owns it)', physWire.ok && physWire.driveAvailable === false, J(physWire));

  section('D. RIG — resolver + IK on a stub skeleton');
  const RIG = getMod(ctx, 'BANNON_PPP_RIG');
  const skel = makeSkeleton(H.THREE);
  const rf = RIG.resolveFighter(skel);
  const rfSummary = rf.ok ? 'bones=' + rf.count + ' keys=' + Object.keys(rf.bones || {}).join(',') : J(rf);
  check('resolveFighter ok', rf.ok === true, rfSummary);
  check('resolveFighter finds hips/head/hands', rf.ok && rf.bones && rf.bones.hips && rf.bones.head && rf.bones.leftHand && rf.bones.rightHand, rfSummary);
  const ik = RIG.twoBoneIK([0, 0, 0], [0, -0.4, 0], [0, -0.8, 0], [0.1, -0.75, 0], [0, -0.4, 0.1]);
  const d2 = (a, b) => Math.hypot(a[0] - b[0], a[1] - b[1], a[2] - b[2]);
  check('twoBoneIK preserves segment lengths', ik.ok && Math.abs(d2([0, 0, 0], ik.value.mid) - 0.4) < 1e-6 && Math.abs(d2(ik.value.mid, ik.value.end) - 0.4) < 1e-6, J(ik));
  const cls = RIG.classify('mixamorig:LeftArm');
  check('classify mixamorig:LeftArm -> leftUpperArm', cls.ok && cls.value === 'leftUpperArm', J(cls));
  check('classifyCanonical LeftIndex1 -> leftIndexProximal', RIG.HumanoidCore.classifyCanonical('LeftIndex1') === 'leftIndexProximal', String(RIG.HumanoidCore.classifyCanonical('LeftIndex1')));

  section('E. XPBD — solver + jiggle on a stub skeleton');
  const XPBD = getMod(ctx, 'BANNON_PPP_XPBD');
  const solver = XPBD.createSolver({ gravity: [0, 0, 0], substeps: 8 });
  const body = XPBD.createBody([0, 0, 0, 1, 0, 0]);
  check('createSolver/createBody return handles', solver.ok && body.ok && solver.value && body.value, J({ s: !!solver.value, b: !!body.value }));
  const XPBDCore = XPBD.XPBD;
  body.value.constraints.push(new XPBDCore.Distance(0, 1, 0.5, 0));
  solver.value.add(body.value);
  solver.value.step(1 / 60);
  const dx = body.value.x[3] - body.value.x[0], dy = body.value.x[4] - body.value.x[1], dz = body.value.x[5] - body.value.x[2];
  check('XPBD distance constraint converges to 0.5m', Math.abs(Math.hypot(dx, dy, dz) - 0.5) < 0.01, 'dist=' + Math.hypot(dx, dy, dz).toFixed(4));
  const hairSkel = makeSkeleton(H.THREE, { hair: true, name: 'HairFighter' });
  const chains = XPBD.detectChains(hairSkel);
  check('detectChains finds the hair chain', chains.ok && chains.chains.some(c => c.cat === 'hair'), J(chains));
  const jig = XPBD.createJiggle(hairSkel, {});
  check('createJiggle ok', jig.ok === true && jig.chains >= 1, J(jig));
  const stepped = XPBD.stepAll(1 / 60);
  check('stepAll steps live handles', stepped.ok && stepped.stepped >= 1, J(stepped));
  const kicked = XPBD.kickAll([0, 1.5, 0], [0, 0, 1], 1, 1);
  check('kickAll no-throw', kicked.ok === true, J(kicked));

  section('F. CONTACT (Rapier) — init, two models, synthetic contact');
  const CONTACT = getMod(ctx, 'BANNON_PPP_CONTACT');
  const probe = CONTACT.probeRapier();
  check('probeRapier ok on the 0.14-shaped stub', probe.ok === true, J(probe));
  const probeBVH = CONTACT.probeBVH();
  check('probeBVH reports three-mesh-bvh-missing', probeBVH.ok === false && probeBVH.reason === 'three-mesh-bvh-missing', J(probeBVH));
  const init = await CONTACT.init();
  check('init ok (engine Rapier)', init.ok === true && init.source === 'engine', J(init));
  const skelA = makeSkeleton(H.THREE, { name: 'FighterA' });
  const skelB = makeSkeleton(H.THREE, { name: 'FighterB' });
  skelB.position.set(0.5, 0, 0); skelB.updateMatrixWorld(true);
  const addA = CONTACT.addModel(skelA, 'toxin');
  const addB = CONTACT.addModel(skelB, 'locomotive');
  check('addModel toxin builds links', addA.ok === true && addA.linksBuilt >= 10, J(addA));
  check('addModel locomotive builds links', addB.ok === true && addB.linksBuilt >= 10, J(addB));
  const step0 = CONTACT.step(1 / 60);
  check('step ok with no contacts', step0.ok === true && step0.metrics && step0.metrics.contacts === 0, J(step0.metrics));
  // Synthetic cross-model contact: handL capsule of toxin vs head capsule of locomotive.
  const models = CONTACT.ContactRig.getModels();
  const linkA = models[0].links.find(l => l.slotB === 'handL') || models[0].links[0];
  const linkB = models[1].links.find(l => l.slotB === 'head') || models[1].links[0];
  let contactSeen = null;
  CONTACT.onContact(ev => { contactSeen = ev; });
  const queues = H.RAPIER.__eventQueues;
  check('event queue exists for injection', queues.length >= 1, 'queues=' + queues.length);
  queues[0].events.push({ h1: linkA.collider.handle, h2: linkB.collider.handle, started: true });
  const step1 = CONTACT.step(1 / 60);
  check('step reports the injected cross-model contact', step1.ok && step1.metrics.contacts >= 1, J(step1.metrics));
  check('onContact callback fired', contactSeen !== null, J(contactSeen));
  const fm = CONTACT.getFrameMetrics();
  check('getFrameMetrics ok', fm.ok === true && !!fm.metrics, J(fm));
  const report = CONTACT.buildReport();
  check('buildReport ok', report.ok === true, J(report).slice(0, 200));

  section('G. CONTACT_JOLT — init, two models, synthetic contact');
  const CJ = getMod(ctx, 'BANNON_PPP_CONTACT_JOLT');
  const jprobe = CJ.probeJolt();
  check('probeJolt ok on the 1.1.1-shaped stub', jprobe.ok === true, J(jprobe));
  const jinit = await CJ.init();
  check('init ok (engine Jolt)', jinit.ok === true, J(jinit));
  const jskelA = makeSkeleton(H.THREE, { name: 'JoltA' });
  const jskelB = makeSkeleton(H.THREE, { name: 'JoltB' });
  const jaddA = CJ.addModel(jskelA, 'toxin');
  const jaddB = CJ.addModel(jskelB, 'locomotive');
  check('Jolt addModel toxin builds links', jaddA.ok === true && jaddA.linksBuilt >= 10, J(jaddA));
  check('Jolt addModel locomotive builds links', jaddB.ok === true && jaddB.linksBuilt >= 10, J(jaddB));
  const jstep0 = CJ.step(1 / 60);
  check('Jolt step ok with no contacts', jstep0.ok === true && jstep0.metrics && jstep0.metrics.contacts === 0, J(jstep0));
  const jmodels = CJ.ContactRigJolt.getModels();
  check('Jolt has 2 models', jmodels.length === 2, 'models=' + jmodels.length);
  const jlinkA = jmodels[0] && (jmodels[0].links.find(l => l.slotB === 'handL') || jmodels[0].links[0]);
  const jlinkB = jmodels[1] && (jmodels[1].links.find(l => l.slotB === 'head') || jmodels[1].links[0]);
  let jContactSeen = null;
  CJ.onContact(ev => { jContactSeen = ev; });
  if (jlinkA && jlinkB) H.JOLT.__injectContact(jlinkA.handle, jlinkB.handle, true);
  const jstep1 = CJ.step(1 / 60);
  check('Jolt step reports the injected cross-model contact', jstep1.ok && jstep1.metrics.contacts >= 1, J(jstep1));
  check('Jolt onContact callback fired', jContactSeen !== null, J(jContactSeen));
  // Body shim: translation() reads through the BodyInterface.
  const shimPos = safe(() => jlinkA.body.translation());
  check('Jolt body shim translation() works', shimPos.ok && typeof shimPos.v.x === 'number', shimPos.e && shimPos.e.message);

  section('H. BODY — solver params + attach paths');
  const BODY = getMod(ctx, 'BANNON_PPP_BODY');
  const sp = BODY.solverParams({ stiffness: 0.45, damping: 0.55, mass: 1.0 });
  check('solverParams sane', sp.ok && sp.value && sp.value.retain > 0.8 && sp.value.retain < 1, J(sp));
  const attachNone = BODY.attach(makeSkeleton(H.THREE), null, {});
  check('attach without a SkinnedMesh is refused, not thrown', attachNone.ok === false && /no SkinnedMesh|attach-failed/.test(attachNone.reason || ''), J(attachNone));
  // Minimal skinned-mesh happy path: 8 verts, 2 tris, all weight on Spine2.
  const meshSkel = makeSkeleton(H.THREE, { name: 'MeshFighter' });
  const geo = new H.THREE.BufferGeometry();
  const pos = new Float32Array([0, 1.2, 0, 0.1, 1.2, 0, 0, 1.3, 0, 0.1, 1.3, 0, 0, 1.2, 0.1, 0.1, 1.2, 0.1, 0, 1.3, 0.1, 0.1, 1.3, 0.1]);
  geo.setAttribute('position', new H.THREE.BufferAttribute(pos, 3));
  geo.setAttribute('normal', new H.THREE.BufferAttribute(new Float32Array(24).fill(0), 3));
  const bones = [];
  meshSkel.traverse(o => { if (o.isBone) bones.push(o); });
  const spine2Idx = bones.findIndex(b => b.name === 'Spine2');
  const skinIndex = new Uint16Array(32);
  const skinWeight = new Float32Array(32);
  for (let i = 0; i < 8; i++) { skinIndex[i * 4] = spine2Idx; skinWeight[i * 4] = 1; }
  geo.setAttribute('skinIndex', new H.THREE.BufferAttribute(skinIndex, 4));
  geo.setAttribute('skinWeight', new H.THREE.BufferAttribute(skinWeight, 4));
  geo.setIndex([0, 1, 2, 1, 3, 2]);
  const mesh = new H.THREE.SkinnedMesh(geo, new H.THREE.MeshStandardMaterial());
  mesh.name = 'BodyMesh';
  mesh.bind({ bones: bones });
  meshSkel.add(mesh);
  meshSkel.updateMatrixWorld(true);
  const attachOk = BODY.attach(meshSkel, { zones: [{ zone: 'chest', source: ['Spine2'], behavior: 'soft' }], bone: { stiffness: 60, damping: 1.4, gravity: 1.0, sizes: {} } }, {});
  check('attach with a minimal skinned mesh + zone succeeds', attachOk.ok === true, J(attachOk));
  if (attachOk.ok) {
    const stepB = BODY.stepAll(1 / 60);
    check('BODY stepAll ok', stepB.ok === true, J(stepB));
    const poke = BODY.pokeAll([0, 1.25, 0], [0, 0, 1], 1);
    check('BODY pokeAll ok', poke.ok === true, J(poke));
  }
  const detachAll = BODY.detachAll();
  check('BODY detachAll ok', detachAll.ok === true, J(detachAll));

  section('I. FIGHT — real sample-brawler moveset + determinism');
  const FIGHT = getMod(ctx, 'BANNON_PPP_FIGHT');
  const brawler = JSON.parse(fs.readFileSync(path.join(PKG, 'assets', 'physics', 'ppp', 'movesets', 'sample-brawler.json'), 'utf8'));
  const loaded = FIGHT.loadMoveset(brawler);
  check('loadMoveset(sample-brawler.json) ok', loaded.ok === true, J(loaded));
  check('sample-brawler has 4 moves', loaded.ok && loaded.moves === 4, 'moves=' + (loaded && loaded.moves));
  const batch = FIGHT.batch(loaded.moveset, 'aggressive', 'defensive', 10, 7);
  check('batch aggregates 10 matches', batch.ok && batch.batch && (batch.batch.A + batch.batch.B + batch.batch.draw) === 10, J(batch));
  const m1 = FIGHT.loadMoveset(brawler);
  check('loadMoveset is repeatable', m1.ok === true, J(m1));

  section('J. ANIM — face mix + clip analysis');
  const ANIM = getMod(ctx, 'BANNON_PPP_ANIM');
  const mix = ANIM.mixExpression('Smile', 'aa', 1);
  check('mixExpression Smile+aa clamps + smiles', mix.ok && mix.value && mix.value.jawOpen <= 1 && mix.value.mouthSmileLeft > 0, J(mix));
  const resolved = ANIM.resolveMorph(['jawOpen', 'mouthSmileLeft', 'browInnerUp']);
  check('resolveMorph maps morph names to indices', resolved.ok && resolved.value && resolved.value.jawOpen === 0 && resolved.value.mouthSmileLeft === 1, J(resolved));
  const resolvedBad = ANIM.resolveMorph('jawOpen');
  check('resolveMorph refuses a bare string', resolvedBad.ok === false && resolvedBad.reason === 'morph-names-must-be-array', J(resolvedBad));
  const vis = ANIM.estimateViseme(new Array(64).fill(0), 16000);
  check('estimateViseme silence', vis.ok && vis.value && vis.value.viseme === 'sil', J(vis));
  const flatClip = { name: 't', duration: 1, tracks: [
    { name: 'hips.quaternion', getValueSize: () => 4, values: new Float32Array([0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 1]) },
    { name: 'arm.quaternion', getValueSize: () => 4, values: new Float32Array([0, 0, 0, 1, 0.5, 0, 0, 1, 0, 0, 0, 1]) }
  ] };
  const analyzed = ANIM.analyzeClip(flatClip);
  check('analyzeClip finds the moving arm, flat hips', analyzed.ok && analyzed.value && analyzed.value.moving.arm === true && analyzed.value.flat.hips === true, J(analyzed));

  section('K. MHERO_PHYSICS — slam joint + drive gate + measure-only step');
  const MP = getMod(ctx, 'BANNON_MHERO_PHYSICS');
  const world = new H.RAPIER.World({ x: 0, y: -9.81, z: 0 });
  const aw = MP.attachWorld(world, H.RAPIER);
  check('attachWorld ok', aw.ok === true, J(aw));
  const bA = world.createRigidBody(H.RAPIER.RigidBodyDesc.dynamic().setTranslation(0, 1, 0));
  const bB = world.createRigidBody(H.RAPIER.RigidBodyDesc.dynamic().setTranslation(0.5, 1, 0));
  const slam = MP.executeSlam(bA, bB);
  check('executeSlam creates a joint', slam.ok === true && world.joints.length === 1, J(slam) + ' joints=' + world.joints.length);
  const drive = MP.setDrive(true);
  check('setDrive(true) refused while ACTIVERAGDOLL is present', drive.ok === false && drive.reason === 'active-ragdoll-owns-drive', J(drive));
  const fb = { _imp: [], _tor: [], linvel: () => ({ x: 0.5, y: 0, z: 0 }), applyImpulse(f) { this._imp.push(f); }, applyTorqueImpulse(t) { this._tor.push(t); } };
  const fighter = { state: 'standing', bodies: { get(n) { return n === 'footL' ? fb : null; } }, com: { x: 0, y: 1, z: 0 }, support: { x: 0, z: 0 } };
  const sf = MP.stepFighter(fighter, 1 / 60);
  check('stepFighter measure-only: grip computed, nothing applied', sf.ok && sf.drive === false && fb._imp.length === 0 && sf.foot && sf.foot.gripForce !== null, J(sf));
  const st = MP.stats();
  check('stats reports slams counted', st.slams >= 1, J(st));

  section('L. CUSTOMIZE — real manifests, attach, face-paint failure paths');
  const CUST = getMod(ctx, 'BANNON_MHERO_CUSTOMIZE');
  const mans = await CUST.loadAccessoryManifests();
  check('loadAccessoryManifests loads the real manifests', mans.ok === true && mans.manifests === 29, J({ ok: mans.ok, manifests: mans.manifests }));
  const bySlot = await CUST.manifestsBySlot();
  check('manifests cover all 8 slots', bySlot.ok && Object.keys(bySlot.bySlot).length === 8, J(Object.keys(bySlot.bySlot || {})));
  check('gloves normalize to 4 assets, masks to 7', bySlot.bySlot.gloves.length === 4 && bySlot.bySlot.mask.length === 7, J({ gloves: bySlot.bySlot.gloves.length, mask: bySlot.bySlot.mask.length }));
  const picker = CUST.getPickerData();
  check('getPickerData: 12 patterns, 3 presets, 6 regions', picker.ok && picker.value.patterns.length === 12 && picker.value.presets.length === 3 && picker.value.regions.length === 6, J({ patterns: picker.value && picker.value.patterns.length, presets: picker.value && picker.value.presets.length, regions: picker.value && picker.value.regions.length }));
  // Stub GLTFLoader on THREE (the module reads THREE.GLTFLoader).
  H.THREE.GLTFLoader = class {
    load(url, onLoad) { const o = new H.THREE.Object3D(); o.name = 'acc:' + url; setTimeout(() => onLoad({ scene: o }), 0); }
  };
  const custSkel = makeSkeleton(H.THREE, { name: 'CustFighter' });
  const att = await CUST.attachAccessory(custSkel, 'street');
  check('attachAccessory street (glove pair) ok', att.ok === true && att.files === 2, J(att));
  let accCount = 0;
  custSkel.traverse(o => { if (o.name && o.name.indexOf('acc:') === 0) accCount++; });
  check('both glove objects parented under the skeleton', accCount === 2, 'found=' + accCount);
  const det = CUST.detachAllAccessories(custSkel);
  check('detachAllAccessories removes them', det.ok === true && det.detached === 2, J(det));
  const presets = CUST.listPresets();
  check('listPresets: cipher/onyx/echo', presets.ok && presets.value.length === 3, J(presets));
  const layers = CUST.parseLayers(JSON.stringify([{ pattern: 'stripes', color: '#ff0000', region: 'fullFace', opacity: 1 }, { pattern: 'grin', color: '#00ff00', region: 'forehead', opacity: 0.8 }]));
  check('parseLayers parses 2 layers', layers.ok && layers.value.length === 2, J(layers));
  const vbad = CUST.validateLayers([{ pattern: 'nope', color: '#fff', region: 'fullFace', opacity: 1 }]);
  check('validateLayers rejects an unknown pattern', vbad.ok === false && vbad.errors && vbad.errors.length >= 1, J(vbad));
  const paintNoProfile = await CUST.applyFacePaint(custSkel, 'nobody', 'cipher-grin');
  check('applyFacePaint refused without a face profile', paintNoProfile.ok === false && paintNoProfile.reason === 'no-face-profile', J(paintNoProfile));
  const paintNoMesh = await CUST.applyFacePaint(custSkel, 'cipher', 'cipher-grin');
  check('applyFacePaint refused without a body mesh', paintNoMesh.ok === false && paintNoMesh.reason === 'no-body-mesh', J(paintNoMesh));
  // Painter level: the pattern PNGs do not exist, so paint() must reject
  // with a load failure rather than hanging or throwing synchronously.
  const painter = new CUST.FacePaintPainter(256);
  let paintErr = null;
  try {
    await painter.paint([{ pattern: 'stripes', color: '#ff0000', region: 'fullFace' }], CUST.FACE_PATTERNS, 'assets/physics/mhero/facepaint/patterns/');
  } catch (e) { paintErr = e; }
  check('FacePaintPainter.paint rejects on a missing pattern PNG', paintErr !== null && /Failed to load face-paint pattern/.test(paintErr.message), paintErr && paintErr.message);
  const availCipher = CUST.facePaintAvailable('cipher');
  const availNobody = CUST.facePaintAvailable('nobody');
  check('facePaintAvailable: cipher has a profile, nobody does not', availCipher.ok && availCipher.value === true && availNobody.ok && availNobody.value === false, J({ cipher: availCipher, nobody: availNobody }));
  const build = { fighterId: 'harness-fighter', name: 'test', eyeColorId: 'amber', morphs: {}, facePaintLayers: [], accessories: {} };
  const saved = CUST.saveBuild(build);
  check('saveBuild ok', saved.ok === true && saved.fighterId === 'harness-fighter', J(saved));
  const loadedBuild = CUST.loadBuild('harness-fighter');
  check('loadBuild round-trips', loadedBuild.ok === true && loadedBuild.build.eyeColorId === 'amber', J(loadedBuild));
  const applied = await CUST.applyBuild(custSkel, {});
  check('applyBuild of an empty build ok', applied.ok === true, J(applied));
  const eye = CUST.applyEyeColor(custSkel, 'amber');
  check('applyEyeColor refused without an iris material', eye.ok === false && eye.reason === 'no-iris-material', J(eye));
  const caps = CUST.getFighterCapabilities(custSkel);
  check('getFighterCapabilities reports the skeleton truthfully', caps.ok === true && caps.value.accessories === true && caps.value.eyeColors === false && caps.value.facePaint === false, J(caps));

  section('M. LOADERS — engine-present fast paths');
  const LOAD = getMod(ctx, 'BANNON_PPP_LOADERS');
  const lr = await LOAD.loadRapier();
  check('loadRapier resolves from the engine', lr.ok === true && lr.source === 'engine', J(lr));
  const lj = await LOAD.loadJolt();
  check('loadJolt resolves from the engine', lj.ok === true && lj.source === 'engine', J(lj));
  const rv = LOAD.rapierVersion();
  check('rapierVersion no-throw', rv.ok === true && typeof rv.version === 'string', J(rv));
  check('rapierReady + joltReady true', LOAD.rapierReady() === true && LOAD.joltReady() === true, '');

  /* ---------- kill-switch context ---------- */
  section('N. Kill switches (all OFF before load)');
  const offCtx = makeContext({ withJolt: true, off: {
    PPP_RIG: true, PPP_XPBD: true, PPP_LOADERS: true, PPP_CONTACT: true,
    PPP_CONTACT_JOLT: true, PPP_BODY: true, PPP_FIGHT: true, PPP_ANIM: true,
    MHERO_PHYSICS: true, MHERO_CUSTOMIZE: true
  } });
  const offLoad = safe(() => loadModules(offCtx));
  check('modules load with all kill switches on', offLoad.ok, offLoad.e && offLoad.e.message);
  for (const g of MODULE_GLOBALS) {
    const m = getMod(offCtx, g);
    check(g + ' installs disabled', m.enabled === false, 'enabled=' + m.enabled);
  }
  // wire() is intentionally unguarded (read-only diagnostics), so the
  // kill-switch check uses a guarded op instead.
  check('disabled RIG op returns {ok:false, reason:disabled}', getMod(offCtx, 'BANNON_PPP_RIG').resolveFighter(null).reason === 'disabled', J(getMod(offCtx, 'BANNON_PPP_RIG').resolveFighter(null)));
  check('disabled CONTACT init returns disabled', (await getMod(offCtx, 'BANNON_PPP_CONTACT').init()).reason === 'disabled', '');
  const reEnable = getMod(offCtx, 'BANNON_PPP_RIG').enable();
  check('enable() re-enables at runtime', reEnable.ok === true && getMod(offCtx, 'BANNON_PPP_RIG').enabled === true, J(reEnable));

  /* ---------- absent-dependency contexts ---------- */
  section('O. No-op when absent (no Rapier, no Jolt)');
  const bareCtx = makeContext({ noRapier: true });
  safe(() => loadModules(bareCtx));
  const bareContact = getMod(bareCtx, 'BANNON_PPP_CONTACT');
  check('CONTACT probeRapier reports rapier-missing', bareContact.probeRapier().reason === 'rapier-missing', J(bareContact.probeRapier()));
  const bareInit = await bareContact.init();
  check('CONTACT init refused without Rapier', bareInit.ok === false && /rapier/.test(bareInit.reason || ''), J(bareInit));
  const bareJolt = getMod(bareCtx, 'BANNON_PPP_CONTACT_JOLT');
  check('CONTACT_JOLT probeJolt reports jolt-missing', bareJolt.probeJolt().reason === 'jolt-missing', J(bareJolt.probeJolt()));
  const bareLoad = getMod(bareCtx, 'BANNON_PPP_LOADERS');
  const bareLR = await bareLoad.loadRapier();
  check('loadRapier fails honestly without engine or vendor', bareLR.ok === false && /load-failed/.test(bareLR.reason || ''), J(bareLR));
  const bareLJ = await bareLoad.loadJolt();
  check('loadJolt fails honestly without engine or vendor', bareLJ.ok === false && /load-failed/.test(bareLJ.reason || ''), J(bareLJ));
  check('MHERO_PHYSICS drive allowed without ACTIVERAGDOLL', getMod(bareCtx, 'BANNON_MHERO_PHYSICS').setDrive(true).ok === true, J(getMod(bareCtx, 'BANNON_MHERO_PHYSICS').setDrive(true)));

  section('P. No THREE at all — THREE-gated ops refuse, pure cores survive');
  const noThreeCtx = makeContext({ noThree: true, noRapier: true });
  const noThreeLoad = safe(() => loadModules(noThreeCtx));
  check('modules load without THREE (no throw)', noThreeLoad.ok, noThreeLoad.e && noThreeLoad.e.stack);
  const ntBody = getMod(noThreeCtx, 'BANNON_PPP_BODY');
  check('BODY.attach without THREE reports three-missing', ntBody.attach({}, null, {}).reason === 'three-missing', J(ntBody.attach({}, null, {})));
  const ntXpbd = getMod(noThreeCtx, 'BANNON_PPP_XPBD');
  const ntSolver = ntXpbd.createSolver({ gravity: [0, 0, 0] });
  check('XPBD pure-math solver still works without THREE', ntSolver.ok === true && !!ntSolver.value, J(ntSolver));
  const ntRig = getMod(noThreeCtx, 'BANNON_PPP_RIG');
  const ntResolve = ntRig.resolveFighter({ isObject3D: true, traverse: function () {} });
  check('RIG resolveFighter on an empty root honestly finds 0 bones', ntResolve.ok === true && ntResolve.count === 0, J(ntResolve));
  const ntClassify = ntRig.classify('mixamorig:LeftArm');
  check('RIG classify (pure string logic) works without THREE', ntClassify.ok === true && ntClassify.value === 'leftUpperArm', J(ntClassify));

  /* ---------- summary ---------- */
  console.log('\n========================================');
  console.log('HARNESS RESULT: ' + PASS + ' passed, ' + FAIL + ' failed');
  if (failures.length) console.log('Failures:\n  - ' + failures.join('\n  - '));
  console.log('========================================');
  process.exit(FAIL ? 1 : 0);
}

main().catch(e => { console.error('HARNESS CRASHED:', e && e.stack || e); process.exit(2); });
