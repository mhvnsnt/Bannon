#!/usr/bin/env node
/* ==========================================================================
   WH pull-in harness — loads the 13 BANNON_WH_* modules in a vm sandbox
   with a fake THREE, a mock Rapier world, and a mock engine surface, then
   runs every module's selfTest() plus deeper integration tests (wrap
   chaining, kill switches, the {ok,reason} contract, advisory vs
   authoritative Chrono taps, props/ragdoll against mock Rapier, baked
   collision loading, attachFighter).

   Node, no dependencies. Run from anywhere:
     node tools/wh-physics/harness.cjs
   Exit 0 = all checks green. Any failure prints the failing check with
   its detail and exits 1.
   ========================================================================== */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const MODULES_DIR = path.join(__dirname, '..', '..', 'src', 'modules');
/* Manifest order (dependency order — see src/modules/manifest-patch.json). */
const ORDER = [
  'BANNON_WH_COLLISION.js',
  'BANNON_WH_CLOTH_XPBD.js',
  'BANNON_WH_CLOTH_HAIR.js',
  'BANNON_WH_HAIR_STRANDS.js',
  'BANNON_WH_HAIR_SPRING.js',
  'BANNON_WH_SPRINGBONES.js',
  'BANNON_WH_CAPE.js',
  'BANNON_WH_JIGGLE.js',
  'BANNON_CHRONOGRAPPLE.js',
  'BANNON_WH_GRABHOLD.js',
  'BANNON_WH_RAGDOLL.js',
  'BANNON_WH_PROPS.js',
  'BANNON_WH_PHYSICS.js'
];
const NS = [
  'BANNON_WH_COLLISION', 'BANNON_WH_CLOTH_XPBD', 'BANNON_WH_CLOTH_HAIR',
  'BANNON_WH_HAIR_STRANDS', 'BANNON_WH_HAIR_SPRING', 'BANNON_WH_SPRINGBONES',
  'BANNON_WH_CAPE', 'BANNON_WH_JIGGLE', 'BANNON_CHRONOGRAPPLE',
  'BANNON_WH_GRABHOLD', 'BANNON_WH_RAGDOLL', 'BANNON_WH_PROPS',
  'BANNON_WH_PHYSICS'
];

const results = [];
function chk(group, name, ok, detail) {
  results.push({ group, name, ok: !!ok, detail: detail || '' });
  if (!ok) console.log('  FAIL [' + group + '] ' + name + (detail ? ' — ' + detail : ''));
}

/* ------------------------------------------------------------------ */
/* FakeTHREE — real vector/quaternion/matrix math, minimal scene graph */
/* ------------------------------------------------------------------ */
class Vec3 {
  constructor(x, y, z) { this.x = x || 0; this.y = y || 0; this.z = z || 0; }
  set(x, y, z) { this.x = x; this.y = y; this.z = z; return this; }
  copy(v) { this.x = v.x; this.y = v.y; this.z = v.z; return this; }
  clone() { return new Vec3(this.x, this.y, this.z); }
  add(v) { this.x += v.x; this.y += v.y; this.z += v.z; return this; }
  sub(v) { this.x -= v.x; this.y -= v.y; this.z -= v.z; return this; }
  negate() { this.x = -this.x; this.y = -this.y; this.z = -this.z; return this; }
  setScalar(s) { this.x = s; this.y = s; this.z = s; return this; }
  multiply(v) { this.x *= v.x; this.y *= v.y; this.z *= v.z; return this; }
  clampLength(min, max) { const l = this.length(); if (l > max) return this.setLength(max); if (l < min && l > 0) return this.setLength(min); return this; }
  angleTo(v) { const d = Math.min(1, Math.max(-1, this.dot(v) / ((this.length() * v.length()) || 1))); return Math.acos(d); }
  addScaledVector(v, s) { this.x += v.x * s; this.y += v.y * s; this.z += v.z * s; return this; }
  multiplyScalar(s) { this.x *= s; this.y *= s; this.z *= s; return this; }
  divideScalar(s) { return this.multiplyScalar(s !== 0 ? 1 / s : 0); }
  dot(v) { return this.x * v.x + this.y * v.y + this.z * v.z; }
  cross(v) {
    const x = this.y * v.z - this.z * v.y, y = this.z * v.x - this.x * v.z, z = this.x * v.y - this.y * v.x;
    return this.set(x, y, z);
  }
  crossVectors(a, b) {
    return this.set(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x);
  }
  lengthSq() { return this.x * this.x + this.y * this.y + this.z * this.z; }
  length() { return Math.sqrt(this.lengthSq()); }
  normalize() { return this.divideScalar(this.length() || 1); }
  distanceTo(v) { return Math.sqrt((this.x - v.x) ** 2 + (this.y - v.y) ** 2 + (this.z - v.z) ** 2); }
  lerp(v, a) { this.x += (v.x - this.x) * a; this.y += (v.y - this.y) * a; this.z += (v.z - this.z) * a; return this; }
  setLength(l) { return this.normalize().multiplyScalar(l); }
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
    const w = 1 / (e[3] * x + e[7] * y + e[11] * z + e[15] || 1);
    this.x = (e[0] * x + e[4] * y + e[8] * z + e[12]) * w;
    this.y = (e[1] * x + e[5] * y + e[9] * z + e[13]) * w;
    this.z = (e[2] * x + e[6] * y + e[10] * z + e[14]) * w;
    return this;
  }
  setFromMatrixPosition(m) { const e = m.elements; return this.set(e[12], e[13], e[14]); }
  equals(v) { return this.x === v.x && this.y === v.y && this.z === v.z; }
  toArray(a, o) { a = a || []; o = o || 0; a[o] = this.x; a[o + 1] = this.y; a[o + 2] = this.z; return a; }
  fromArray(a, o) { o = o || 0; return this.set(a[o], a[o + 1], a[o + 2]); }
}
class Quaternion {
  constructor(x, y, z, w) { this.x = x || 0; this.y = y || 0; this.z = z || 0; this.w = (w !== undefined) ? w : 1; }
  set(x, y, z, w) { this.x = x; this.y = y; this.z = z; this.w = w; return this; }
  copy(q) { this.x = q.x; this.y = q.y; this.z = q.z; this.w = q.w; return this; }
  clone() { return new Quaternion(this.x, this.y, this.z, this.w); }
  multiply(q) {
    const x = this.x, y = this.y, z = this.z, w = this.w;
    this.x = w * q.x + x * q.w + y * q.z - z * q.y;
    this.y = w * q.y - x * q.z + y * q.w + z * q.x;
    this.z = w * q.z + x * q.y - y * q.x + z * q.w;
    this.w = w * q.w - x * q.x - y * q.y - z * q.z;
    return this;
  }
  premultiply(q) { return this.copy(new Quaternion(q.x, q.y, q.z, q.w).multiply(this)); }
  invert() { const l = this.x * this.x + this.y * this.y + this.z * this.z + this.w * this.w || 1; this.x /= -l; this.y /= -l; this.z /= -l; this.w /= l; return this; }
  normalize() { const l = Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z + this.w * this.w) || 1; this.x /= l; this.y /= l; this.z /= l; this.w /= l; return this; }
  length() { return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z + this.w * this.w); }
  setFromUnitVectors(vFrom, vTo) {
    let r = vFrom.dot(vTo) + 1;
    if (r < 1e-8) {
      r = 0;
      if (Math.abs(vFrom.x) > Math.abs(vFrom.z)) this.set(-vFrom.y, vFrom.x, 0, r);
      else this.set(0, -vFrom.z, vFrom.y, r);
    } else {
      const c = new Vec3().crossVectors(vFrom, vTo);
      this.set(c.x, c.y, c.z, r);
    }
    return this.normalize();
  }
  setFromEuler(e) {
    const c1 = Math.cos(e.x / 2), c2 = Math.cos(e.y / 2), c3 = Math.cos(e.z / 2);
    const s1 = Math.sin(e.x / 2), s2 = Math.sin(e.y / 2), s3 = Math.sin(e.z / 2);
    const order = e.order || 'XYZ';
    if (order === 'XYZ') {
      this.x = s1 * c2 * c3 + c1 * s2 * s3; this.y = c1 * s2 * c3 - s1 * c3 * s3;
      this.z = c1 * c2 * s3 + s1 * s2 * c3; this.w = c1 * c2 * c3 - s1 * s2 * s3;
    } else { this.x = s1; this.y = s2; this.z = s3; this.w = c1 * c2 * c3; }
    return this;
  }
  setFromRotationMatrix(m) {
    const te = m.elements, m11 = te[0], m12 = te[4], m13 = te[8], m21 = te[1], m22 = te[5], m23 = te[9], m31 = te[2], m32 = te[6], m33 = te[10];
    const trace = m11 + m22 + m33;
    if (trace > 0) {
      const s = 0.5 / Math.sqrt(trace + 1);
      this.w = 0.25 / s; this.x = (m32 - m23) * s; this.y = (m13 - m31) * s; this.z = (m21 - m12) * s;
    } else if (m11 > m22 && m11 > m33) {
      const s = 2 * Math.sqrt(1 + m11 - m22 - m33);
      this.w = (m32 - m23) / s; this.x = 0.25 * s; this.y = (m12 + m21) / s; this.z = (m13 + m31) / s;
    } else if (m22 > m33) {
      const s = 2 * Math.sqrt(1 + m22 - m11 - m33);
      this.w = (m13 - m31) / s; this.x = (m12 + m21) / s; this.y = 0.25 * s; this.z = (m23 + m32) / s;
    } else {
      const s = 2 * Math.sqrt(1 + m33 - m11 - m22);
      this.w = (m21 - m12) / s; this.x = (m13 + m31) / s; this.y = (m23 + m32) / s; this.z = 0.25 * s;
    }
    return this;
  }
  slerp(qb, t) {
    if (t === 0) return this;
    if (t === 1) return this.copy(qb);
    const x = this.x, y = this.y, z = this.z, w = this.w;
    let cosHalfTheta = w * qb.w + x * qb.x + y * qb.y + z * qb.z;
    let qx = qb.x, qy = qb.y, qz = qb.z, qw = qb.w;
    if (cosHalfTheta < 0) { qw = -qw; qx = -qx; qy = -qy; qz = -qz; cosHalfTheta = -cosHalfTheta; }
    if (cosHalfTheta >= 1) { this.w = w; this.x = x; this.y = y; this.z = z; return this; }
    const sqSinHalfTheta = 1 - cosHalfTheta * cosHalfTheta;
    if (sqSinHalfTheta <= 1e-8) {
      const s = 1 - t;
      this.w = s * w + t * qw; this.x = s * x + t * qx; this.y = s * y + t * qy; this.z = s * z + t * qz;
      return this.normalize();
    }
    const sinHalfTheta = Math.sqrt(sqSinHalfTheta);
    const halfTheta = Math.atan2(sinHalfTheta, cosHalfTheta);
    const ratioA = Math.sin((1 - t) * halfTheta) / sinHalfTheta, ratioB = Math.sin(t * halfTheta) / sinHalfTheta;
    this.w = w * ratioA + qw * ratioB; this.x = x * ratioA + qx * ratioB;
    this.y = y * ratioA + qy * ratioB; this.z = z * ratioA + qz * ratioB;
    return this;
  }
  angleTo(q) { const d = Math.min(1, Math.abs(this.x * q.x + this.y * q.y + this.z * q.z + this.w * q.w)); return 2 * Math.acos(d); }
}
class Euler {
  constructor(x, y, z, order) { this.x = x || 0; this.y = y || 0; this.z = z || 0; this.order = order || 'XYZ'; }
  set(x, y, z, order) { this.x = x; this.y = y; this.z = z; if (order) this.order = order; if (this._onChange) this._onChange(); return this; }
  copy(e) { this.x = e.x; this.y = e.y; this.z = e.z; this.order = e.order; if (this._onChange) this._onChange(); return this; }
  clone() { return new Euler(this.x, this.y, this.z, this.order); }
}
class Matrix4 {
  constructor() { this.elements = [1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]; }
  identity() { this.elements = [1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]; return this; }
  copy(m) { this.elements = m.elements.slice(); return this; }
  clone() { return new Matrix4().copy(this); }
  multiply(m) { return this.multiplyMatrices(this, m); }
  multiplyMatrices(a, b) {
    const ae = a.elements, be = b.elements, te = this.elements;
    const a11 = ae[0], a12 = ae[4], a13 = ae[8], a14 = ae[12];
    const a21 = ae[1], a22 = ae[5], a23 = ae[9], a24 = ae[13];
    const a31 = ae[2], a32 = ae[6], a33 = ae[10], a34 = ae[14];
    const a41 = ae[3], a42 = ae[7], a43 = ae[11], a44 = ae[15];
    const b11 = be[0], b12 = be[4], b13 = be[8], b14 = be[12];
    const b21 = be[1], b22 = be[5], b23 = be[9], b24 = be[13];
    const b31 = be[2], b32 = be[6], b33 = be[10], b34 = be[14];
    const b41 = be[3], b42 = be[7], b43 = be[11], b44 = be[15];
    te[0] = a11 * b11 + a12 * b21 + a13 * b31 + a14 * b41;
    te[4] = a11 * b12 + a12 * b22 + a13 * b32 + a14 * b42;
    te[8] = a11 * b13 + a12 * b23 + a13 * b33 + a14 * b43;
    te[12] = a11 * b14 + a12 * b24 + a13 * b34 + a14 * b44;
    te[1] = a21 * b11 + a22 * b21 + a23 * b31 + a24 * b41;
    te[5] = a21 * b12 + a22 * b22 + a23 * b32 + a24 * b42;
    te[9] = a21 * b13 + a22 * b23 + a23 * b33 + a24 * b43;
    te[13] = a21 * b14 + a22 * b24 + a23 * b34 + a24 * b44;
    te[2] = a31 * b11 + a32 * b21 + a33 * b31 + a34 * b41;
    te[6] = a31 * b12 + a32 * b22 + a33 * b32 + a34 * b42;
    te[10] = a31 * b13 + a32 * b23 + a33 * b33 + a34 * b43;
    te[14] = a31 * b14 + a32 * b24 + a33 * b34 + a34 * b44;
    te[3] = a41 * b11 + a42 * b21 + a43 * b31 + a44 * b41;
    te[7] = a41 * b12 + a42 * b22 + a43 * b32 + a44 * b42;
    te[11] = a41 * b13 + a42 * b23 + a43 * b33 + a44 * b43;
    te[15] = a41 * b14 + a42 * b24 + a43 * b34 + a44 * b44;
    return this;
  }
  compose(position, quaternion, scale) {
    const te = this.elements;
    const x = quaternion.x, y = quaternion.y, z = quaternion.z, w = quaternion.w;
    const x2 = x + x, y2 = y + y, z2 = z + z;
    const xx = x * x2, xy = x * y2, xz = x * z2, yy = y * y2, yz = y * z2, zz = z * z2, wx = w * x2, wy = w * y2, wz = w * z2;
    const sx = scale.x, sy = scale.y, sz = scale.z;
    te[0] = (1 - (yy + zz)) * sx; te[1] = (xy + wz) * sx; te[2] = (xz - wy) * sx; te[3] = 0;
    te[4] = (xy - wz) * sy; te[5] = (1 - (xx + zz)) * sy; te[6] = (yz + wx) * sy; te[7] = 0;
    te[8] = (xz + wy) * sz; te[9] = (yz - wx) * sz; te[10] = (1 - (xx + yy)) * sz; te[11] = 0;
    te[12] = position.x; te[13] = position.y; te[14] = position.z; te[15] = 1;
    return this;
  }
  makeRotationFromQuaternion(q) {
    const te = this.elements;
    const x = q.x, y = q.y, z = q.z, w = q.w;
    const x2 = x + x, y2 = y + y, z2 = z + z;
    const xx = x * x2, xy = x * y2, xz = x * z2, yy = y * y2, yz = y * z2, zz = z * z2, wx = w * x2, wy = w * y2, wz = w * z2;
    te[0] = 1 - (yy + zz); te[1] = xy + wz; te[2] = xz - wy; te[3] = 0;
    te[4] = xy - wz; te[5] = 1 - (xx + zz); te[6] = yz + wx; te[7] = 0;
    te[8] = xz + wy; te[9] = yz - wx; te[10] = 1 - (xx + yy); te[11] = 0;
    te[12] = 0; te[13] = 0; te[14] = 0; te[15] = 1;
    return this;
  }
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
    if (det === 0) return this.identity();
    const detInv = 1 / det;
    te[0] = t11 * detInv; te[1] = (n24 * n33 * n41 - n23 * n34 * n41 - n24 * n31 * n43 + n21 * n34 * n43 + n23 * n31 * n44 - n21 * n33 * n44) * detInv;
    te[2] = (n22 * n34 * n41 - n24 * n32 * n41 + n24 * n31 * n42 - n21 * n34 * n42 - n22 * n31 * n44 + n21 * n32 * n44) * detInv;
    te[3] = (n23 * n32 * n41 - n22 * n33 * n41 - n23 * n31 * n42 + n21 * n33 * n42 + n22 * n31 * n43 - n21 * n32 * n43) * detInv;
    te[4] = t12 * detInv; te[5] = (n13 * n34 * n41 - n14 * n33 * n41 + n14 * n31 * n43 - n11 * n34 * n43 - n13 * n31 * n44 + n11 * n33 * n44) * detInv;
    te[6] = (n14 * n32 * n41 - n12 * n34 * n41 - n14 * n31 * n42 + n11 * n34 * n42 + n12 * n31 * n44 - n11 * n32 * n44) * detInv;
    te[7] = (n12 * n33 * n41 - n13 * n32 * n41 + n13 * n31 * n42 - n11 * n33 * n42 - n12 * n31 * n43 + n11 * n32 * n43) * detInv;
    te[8] = t13 * detInv; te[9] = (n14 * n23 * n41 - n13 * n24 * n41 - n14 * n21 * n43 + n11 * n24 * n43 + n13 * n21 * n44 - n11 * n23 * n44) * detInv;
    te[10] = (n12 * n24 * n41 - n14 * n22 * n41 + n14 * n21 * n42 - n11 * n24 * n42 - n12 * n21 * n44 + n11 * n22 * n44) * detInv;
    te[11] = (n13 * n22 * n41 - n12 * n23 * n41 - n13 * n21 * n42 + n11 * n23 * n42 + n12 * n21 * n43 - n11 * n22 * n43) * detInv;
    te[12] = t14 * detInv; te[13] = (n13 * n24 * n31 - n14 * n23 * n31 + n14 * n21 * n33 - n11 * n24 * n33 - n13 * n21 * n34 + n11 * n23 * n34) * detInv;
    te[14] = (n14 * n22 * n31 - n12 * n24 * n31 - n14 * n21 * n32 + n11 * n24 * n32 + n12 * n21 * n34 - n11 * n22 * n34) * detInv;
    te[15] = (n12 * n23 * n31 - n13 * n22 * n31 + n13 * n21 * n32 - n11 * n23 * n32 - n12 * n21 * n33 + n11 * n22 * n33) * detInv;
    return this;
  }
  decompose(position, quaternion, scale) {
    const te = this.elements;
    let sx = new Vec3(te[0], te[1], te[2]).length();
    const sy = new Vec3(te[4], te[5], te[6]).length();
    const sz = new Vec3(te[8], te[9], te[10]).length();
    const det = this.determinant();
    if (det < 0) sx = -sx;
    position.set(te[12], te[13], te[14]);
    const m = this.clone();
    const invSX = 1 / (sx || 1), invSY = 1 / (sy || 1), invSZ = 1 / (sz || 1);
    m.elements[0] *= invSX; m.elements[1] *= invSX; m.elements[2] *= invSX;
    m.elements[4] *= invSY; m.elements[5] *= invSY; m.elements[6] *= invSY;
    m.elements[8] *= invSZ; m.elements[9] *= invSZ; m.elements[10] *= invSZ;
    quaternion.setFromRotationMatrix(m);
    scale.set(sx, sy, sz);
    return this;
  }
  determinant() {
    const te = this.elements;
    const n11 = te[0], n12 = te[4], n13 = te[8], n14 = te[12];
    const n21 = te[1], n22 = te[5], n23 = te[9], n24 = te[13];
    const n31 = te[2], n32 = te[6], n33 = te[10], n34 = te[14];
    const n41 = te[3], n42 = te[7], n43 = te[11], n44 = te[15];
    return n41 * (+n14 * n23 * n32 - n13 * n24 * n32 - n14 * n22 * n33 + n12 * n24 * n33 + n13 * n22 * n34 - n12 * n23 * n34) +
      n42 * (+n11 * n23 * n34 - n11 * n24 * n33 + n14 * n21 * n33 - n13 * n21 * n34 + n13 * n24 * n31 - n14 * n23 * n31) +
      n43 * (+n11 * n24 * n32 - n11 * n22 * n34 - n14 * n21 * n32 + n12 * n21 * n34 + n14 * n22 * n31 - n12 * n24 * n31) +
      n44 * (-n13 * n22 * n31 - n11 * n23 * n32 + n11 * n22 * n33 + n13 * n21 * n32 - n12 * n21 * n33 + n12 * n23 * n31);
  }
  lookAt(eye, target, up) {
    const z = new Vec3().copy(eye).sub(target).normalize();
    if (z.lengthSq() === 0) z.z = 1;
    const x = new Vec3().crossVectors(up, z).normalize();
    if (x.lengthSq() === 0) { if (Math.abs(up.z) === 1) z.x += 0.0001; else z.z += 0.0001; z.normalize(); x.crossVectors(up, z).normalize(); }
    const y = new Vec3().crossVectors(z, x);
    const te = this.elements;
    te[0] = x.x; te[4] = y.x; te[8] = z.x;
    te[1] = x.y; te[5] = y.y; te[9] = z.y;
    te[2] = x.z; te[6] = y.z; te[10] = z.z;
    return this;
  }
  setPosition(x, y, z) {
    const te = this.elements;
    if (x && typeof x === 'object') { te[12] = x.x; te[13] = x.y; te[14] = x.z; }
    else { te[12] = x; te[13] = y; te[14] = z; }
    return this;
  }
}
class Object3D {
  constructor() {
    this.name = '';
    this.position = new Vec3();
    this.quaternion = new Quaternion();
    this.scale = new Vec3(1, 1, 1);
    this.rotation = new Euler();
    const self = this;
    this.rotation._onChange = function () { self.quaternion.setFromEuler(self.rotation); };
    this.matrix = new Matrix4();
    this.matrixWorld = new Matrix4();
    this.matrixAutoUpdate = true;
    this.children = [];
    this.parent = null;
    this.userData = {};
    this.visible = true;
    this.isBone = false;
    this.isMesh = false;
    this.isSkinnedMesh = false;
  }
  add(o) { if (o.parent) o.parent.remove(o); o.parent = this; this.children.push(o); return this; }
  remove(o) { const i = this.children.indexOf(o); if (i !== -1) { this.children.splice(i, 1); o.parent = null; } return this; }
  traverse(cb) { cb(this); for (const c of this.children.slice()) c.traverse(cb); }
  traverseVisible(cb) { if (!this.visible) return; cb(this); for (const c of this.children.slice()) c.traverseVisible(cb); }
  updateMatrix() { this.matrix.compose(this.position, this.quaternion, this.scale); }
  updateMatrixWorld(force) {
    if (this.matrixAutoUpdate) this.updateMatrix();
    if (this.parent) this.matrixWorld.multiplyMatrices(this.parent.matrixWorld, this.matrix);
    else this.matrixWorld.copy(this.matrix);
    for (const c of this.children) c.updateMatrixWorld(force);
  }
  updateWorldMatrix(updateParents, updateChildren) {
    if (updateParents && this.parent) this.parent.updateWorldMatrix(true, false);
    if (this.matrixAutoUpdate) this.updateMatrix();
    if (this.parent) this.matrixWorld.multiplyMatrices(this.parent.matrixWorld, this.matrix);
    else this.matrixWorld.copy(this.matrix);
    if (updateChildren) for (const c of this.children) c.updateWorldMatrix(false, true);
  }
  getWorldPosition(target) {
    target = target || new Vec3();
    this.updateWorldMatrix(true, false);
    return target.setFromMatrixPosition(this.matrixWorld);
  }
  getWorldQuaternion(target) {
    target = target || new Quaternion();
    this.updateWorldMatrix(true, false);
    const p = new Vec3(), s = new Vec3();
    this.matrixWorld.decompose(p, target, s);
    return target;
  }
  getWorldDirection(target) {
    target = target || new Vec3();
    this.updateWorldMatrix(true, false);
    const e = this.matrixWorld.elements;
    return target.set(e[8], e[9], e[10]).normalize();
  }
  worldToLocal(v) {
    this.updateWorldMatrix(true, false);
    return v.applyMatrix4(new Matrix4().copy(this.matrixWorld).invert());
  }
  localToWorld(v) {
    this.updateWorldMatrix(true, false);
    return v.applyMatrix4(this.matrixWorld);
  }
  getObjectByName(name) {
    if (this.name === name) return this;
    for (const c of this.children) { const f = c.getObjectByName(name); if (f) return f; }
    return undefined;
  }
  lookAt() { return this; }
}
class Bone extends Object3D { constructor() { super(); this.isBone = true; } }
class BufferAttribute {
  constructor(array, itemSize) { this.array = array; this.itemSize = itemSize; this.count = array.length / itemSize; }
  getX(i) { return this.array[i * this.itemSize]; }
  getY(i) { return this.array[i * this.itemSize + 1]; }
  getZ(i) { return this.array[i * this.itemSize + 2]; }
  getW(i) { return this.array[i * this.itemSize + 3]; }
  setXYZ(i, x, y, z) { this.array[i * 3] = x; this.array[i * 3 + 1] = y; this.array[i * 3 + 2] = z; return this; }
  setXYZW(i, x, y, z, w) { const o = i * this.itemSize; this.array[o] = x; this.array[o + 1] = y; this.array[o + 2] = z; this.array[o + 3] = w; return this; }
}
class FakeGeometry {
  constructor(kind, size) {
    this.kind = kind || 'box';
    this.size = size || [0.7, 0.7, 0.7];
    this.attributes = {};
    this.boundingBox = null;
  }
  computeBoundingBox() {
    const s = this.size;
    this.boundingBox = {
      min: new Vec3(-s[0] / 2, -s[1] / 2, -s[2] / 2),
      max: new Vec3(s[0] / 2, s[1] / 2, s[2] / 2),
      getSize: function (t) { t.x = s[0]; t.y = s[1]; t.z = s[2]; return t; }
    };
    return this;
  }
  getAttribute(name) { return this.attributes[name] || null; }
  setAttribute(name, attr) { this.attributes[name] = attr; return this; }
  dispose() {}
}
class Mesh extends Object3D {
  constructor(geometry, material) {
    super();
    this.isMesh = true;
    this.geometry = geometry || new FakeGeometry();
    this.material = material || {};
    this.castShadow = false;
  }
}
class SkinnedMesh extends Mesh {
  constructor(geometry, material) {
    super(geometry, material);
    this.isSkinnedMesh = true;
    this.skeleton = null;
  }
}
const FakeTHREE = {
  Vector3: Vec3, Quaternion, Matrix4, Euler,
  Object3D, Bone, Mesh, SkinnedMesh,
  BufferAttribute,
  BoxGeometry: function (w, h, d) { return new FakeGeometry('box', [w || 0.7, h || 0.7, d || 0.7]); },
  CylinderGeometry: function (rt, rb, h) { return new FakeGeometry('cylinder', [(rt || 0.32) * 2, h || 0.9, (rt || 0.32) * 2]); },
  SphereGeometry: function (r) { return new FakeGeometry('sphere', [(r || 0.28) * 2, (r || 0.28) * 2, (r || 0.28) * 2]); },
  MeshStandardMaterial: function (o) { return Object.assign({ color: 0, roughness: 0.85, dispose: function () {} }, o || {}); },
  MeshBasicMaterial: function (o) { return Object.assign({ color: 0, transparent: true, opacity: 0.95, dispose: function () {} }, o || {}); },
  DoubleSide: 2, FrontSide: 0
};

/* ------------------------------------------------------------------ */
/* FakeRapier — records bodies/colliders/joints; no physics            */
/* ------------------------------------------------------------------ */
function makeFakeRapier() {
  const world = {
    bodies: [], colliders: [], joints: [], stepCount: 0,
    step() { this.stepCount++; },
    createRigidBody(desc) {
      const b = {
        _t: { x: desc._t[0], y: desc._t[1], z: desc._t[2] },
        _q: desc._q || { x: 0, y: 0, z: 0, w: 1 },
        _imp: null, _lin: null, _ang: null, _desc: desc,
        translation() { return this._t; },
        rotation() { return this._q; },
        applyImpulse(imp, wake) { this._imp = imp; this._wake = wake; },
        setLinvel(v, wake) { this._lin = v; },
        setAngvel(v, wake) { this._ang = v; },
        setTranslation(t, wake) { this._t = { x: t.x, y: t.y, z: t.z }; },
        userData: null
      };
      this.bodies.push(b);
      return b;
    },
    createCollider(desc, body) { const c = { desc, body }; this.colliders.push(c); return c; },
    createImpulseJoint(jd, a, b, wake) { const j = { jd, a, b }; this.joints.push(j); return j; },
    removeRigidBody(b) { const i = this.bodies.indexOf(b); if (i !== -1) this.bodies.splice(i, 1); }
  };
  const RAPIER = {
    World: function () { return world; },
    RigidBodyDesc: {
      dynamic() {
        const d = { _t: [0, 0, 0], _q: { x: 0, y: 0, z: 0, w: 1 } };
        d.setTranslation = function (x, y, z) { d._t = [x, y, z]; return d; };
        d.setRotation = function (q) { d._q = q; return d; };
        d.setLinearDamping = function (v) { d._ld = v; return d; };
        d.setAngularDamping = function (v) { d._ad = v; return d; };
        return d;
      }
    },
    ColliderDesc: {
      ball(r) { const c = { _kind: 'ball', _r: r, _d: 0 }; c.setDensity = function (v) { c._d = v; return c; }; c.setRestitution = function () { return c; }; c.setTranslation = function () { return c; }; return c; },
      cuboid(hx, hy, hz) { const c = { _kind: 'cuboid', _h: [hx, hy, hz], _d: 0 }; c.setDensity = function (v) { c._d = v; return c; }; c.setRestitution = function () { return c; }; c.setTranslation = function () { return c; }; return c; },
      capsule(h, r) { const c = { _kind: 'capsule', _h: h, _r: r, _d: 0 }; c.setDensity = function (v) { c._d = v; return c; }; c.setRestitution = function () { return c; }; c.setTranslation = function () { return c; }; return c; }
    },
    JointData: { spherical(a1, a2) { return { a1, a2 }; } }
  };
  return { RAPIER, world };
}

/* ------------------------------------------------------------------ */
/* Mock engine surface + baked-collision fetch stub                    */
/* ------------------------------------------------------------------ */
function makeSdfBin() {
  // 21^3 grid, origin (-0.5,-0.5,-0.5), voxel 0.05, quant 0.001:
  // signed distance to a sphere of radius 0.3 at the origin, Int16 LE.
  const nx = 21, ny = 21, nz = 21, voxel = 0.05, quant = 0.001, origin = [-0.5, -0.5, -0.5];
  const buf = new ArrayBuffer(nx * ny * nz * 2);
  const view = new DataView(buf);
  let k = 0;
  for (let iz = 0; iz < nz; iz++) for (let iy = 0; iy < ny; iy++) for (let ix = 0; ix < nx; ix++) {
    const x = origin[0] + ix * voxel, y = origin[1] + iy * voxel, z = origin[2] + iz * voxel;
    const d = Math.sqrt(x * x + y * y + z * z) - 0.3;
    view.setInt16(k * 2, Math.max(-32767, Math.min(32767, Math.round(d / quant))), true);
    k++;
  }
  return buf;
}
function makeFetchStub() {
  const sdfBin = makeSdfBin();
  const manifest = {
    format: 'wh-collision/v1', character: 'testchar',
    capsules: [{ boneA: 'spine', boneB: 'chest', radius: 0.12 }],
    spheres: [{ bone: 'head', radius: 0.09 }],
    sdf: { file: 'testchar-body.sdf.bin', header: 'testchar-body.sdf.json', margin: 0.004, friction: 0.35 }
  };
  const header = { origin: [-0.5, -0.5, -0.5], voxel: 0.05, dims: [21, 21, 21], quant: 0.001, frame: 'bind-world' };
  return function fetchStub(url) {
    const u = String(url);
    if (u.endsWith('testchar-collision.json')) {
      return Promise.resolve({ ok: true, status: 200, json: async () => JSON.parse(JSON.stringify(manifest)) });
    }
    if (u.endsWith('testchar-body.sdf.json')) {
      return Promise.resolve({ ok: true, status: 200, json: async () => JSON.parse(JSON.stringify(header)) });
    }
    if (u.endsWith('testchar-body.sdf.bin')) {
      return Promise.resolve({ ok: true, status: 200, arrayBuffer: async () => sdfBin.slice(0) });
    }
    return Promise.resolve({ ok: false, status: 404, json: async () => ({}), arrayBuffer: async () => new ArrayBuffer(0) });
  };
}
function makeMockEngine() {
  const calls = { clothUpdates: 0, submissions: [], announces: [], meterTicks: 0 };
  const meterEl = {
    _subTick: null, _subActive: false,
    classList: { add() {}, remove() {} }
  };
  const documentStub = {
    getElementById(id) { return id === 'subMeter' ? meterEl : null; },
    createElement() { return { style: {}, getContext: () => null }; }
  };
  const BANNON_CLOTH = {
    update(dt) { calls.clothUpdates++; }
  };
  function Fighter(opts) {
    opts = opts || {};
    this.opts = opts;
    this.name = opts.name || 'Fighter';
    this.hp = 100; this.stamina = 100;
    this.state = 'idle'; this.x = 0; this.y = 0; this.z = 0; this.facing = 0;
    this.grappling = false; this.grabTarget = null; this.grappleStage = 0; this.grapplePos = null;
    this._opp = null;
    this.model = null;
  }
  Fighter.prototype.animJoint = function (name) {
    if (name === 'pelvis') return { x: this.x, y: 1.0, z: this.z };
    return { x: this.x, y: 1.5, z: this.z };
  };
  Fighter.prototype.forward = function () { return { x: Math.sin(this.facing), y: 0, z: Math.cos(this.facing) }; };
  Fighter.prototype.startGrab = function () {
    if (!this._opp) return false;
    this.grabTarget = this._opp; this.grappling = true; this._opp.grabbedBy = this;
    this.state = 'grab'; this.grappleStage = 1;
    return true;
  };
  Fighter.prototype.startGroundLift = function () {
    if (!this._opp) return false;
    this.grabTarget = this._opp; this.grappling = true;
    this.state = 'grab'; this.grappleStage = 1;
    return true;
  };
  function _v77StartSubmission(attacker, victim, type) {
    calls.submissions.push({ attacker: attacker && attacker.name, victim: victim && victim.name, type });
    meterEl._subActive = true;
    meterEl._subTick = setInterval(function () { calls.meterTicks++; }, 20);
    return { ok: true };
  }
  return {
    calls, meterEl, documentStub, BANNON_CLOTH, Fighter, _v77StartSubmission,
    announce(msg, who) { calls.announces.push({ msg, who }); }
  };
}

/* Fake fighter model: skinned mesh with head + hair chain + breast
   chains, plus whCloth-tagged cloth and hair objects. */
function makeFakeFighterModel() {
  const root = new Object3D();
  root.name = 'root';
  const pelvis = new Bone(); pelvis.name = 'pelvis'; pelvis.position.set(0, 1.0, 0);
  const spine = new Bone(); spine.name = 'spine'; spine.position.set(0, 0.15, 0);
  const chest = new Bone(); chest.name = 'chest'; chest.position.set(0, 0.2, 0);
  const neck = new Bone(); neck.name = 'neck'; neck.position.set(0, 0.25, 0);
  const head = new Bone(); head.name = 'head'; head.position.set(0, 0.15, 0);
  const hair1 = new Bone(); hair1.name = 'hair_01'; hair1.position.set(0, 0.05, -0.08);
  const hair2 = new Bone(); hair2.name = 'hair_02'; hair2.position.set(0, -0.08, -0.02);
  const breastL = new Bone(); breastL.name = 'breast_L'; breastL.position.set(-0.12, 0.05, 0.1);
  const breastR = new Bone(); breastR.name = 'breast_R'; breastR.position.set(0.12, 0.05, 0.1);
  // Jiggle looks up exact capitalized names (CHAIN_DEFAULTS); springbones
  // matches case-insensitively, so these also add spring chains.
  const BreastL = new Bone(); BreastL.name = 'Breast_L'; BreastL.position.set(-0.12, -0.02, 0.1);
  const ButtL = new Bone(); ButtL.name = 'Butt_L'; ButtL.position.set(-0.08, -0.05, -0.1);
  root.add(pelvis);
  pelvis.add(spine); spine.add(chest); chest.add(neck); neck.add(head);
  head.add(hair1); hair1.add(hair2);
  chest.add(breastL); chest.add(breastR); chest.add(BreastL);
  pelvis.add(ButtL);
  const bones = [pelvis, spine, chest, neck, head, hair1, hair2, breastL, breastR, BreastL, ButtL];
  const geo = new FakeGeometry('box', [0.5, 1.7, 0.3]);
  // skinIndex: mark the hair bones (indices 5, 6) as used by some vertices.
  const skinIndex = new BufferAttribute(new Float32Array([5, 6, 4, 0, 5, 0, 0, 0, 6, 0, 0, 0, 4, 0, 0, 0]), 4);
  geo.setAttribute('skinIndex', skinIndex);
  const mesh = new SkinnedMesh(geo, {});
  mesh.name = 'body';
  mesh.skeleton = { bones, boneInverses: bones.map(() => new Matrix4()) };
  root.add(mesh);
  const capeObj = new Mesh(new FakeGeometry('box', [0.5, 0.7, 0.05]), {});
  capeObj.name = 'cape';
  capeObj.userData.whCloth = { kind: 'cloth', cols: 4, rows: 5, width: 0.5, height: 0.7 };
  root.add(capeObj);
  const hairObj = new Mesh(new FakeGeometry('box', [0.1, 0.3, 0.1]), {});
  hairObj.name = 'hairpiece';
  hairObj.userData.whCloth = { kind: 'hair', strands: [{ segments: 6, segLen: 0.05 }], rootBone: 'head' };
  root.add(hairObj);
  root.updateMatrixWorld(true);
  return { root, bones: { pelvis, spine, chest, neck, head, hair1, hair2, breastL, breastR, BreastL, ButtL }, mesh };
}

/* ------------------------------------------------------------------ */
/* Sandbox builder                                                     */
/* ------------------------------------------------------------------ */
function buildSandbox(seed) {
  seed = seed || {};
  const { RAPIER, world } = makeFakeRapier();
  const eng = makeMockEngine();
  const fakeScene = {
    _added: [],
    add(m) { this._added.push(m); },
    remove(m) { const i = this._added.indexOf(m); if (i !== -1) this._added.splice(i, 1); },
    traverse(cb) { for (const m of this._added.slice()) m.traverse(cb); }
  };
  const sandbox = {
    console,
    setTimeout, clearTimeout, setInterval, clearInterval,
    performance: { now: () => Date.now() },
    localStorage: { _m: {}, getItem(k) { return this._m[k] || null; }, setItem(k, v) { this._m[k] = String(v); }, removeItem(k) { delete this._m[k]; } },
    document: eng.documentStub,
    fetch: makeFetchStub(),
    THREE: FakeTHREE,
    RAPIER,
    RAPIER_READY: true,
    REAL_PHYS: true,
    __bpw: world,
    BPHYS: { ready: () => true, world: () => world },
    BANNON_CLOTH: eng.BANNON_CLOTH,
    Fighter: eng.Fighter,
    _v77StartSubmission: eng._v77StartSubmission,
    announce: eng.announce,
    MATCH_SETUP: { matchType: 'SINGLES' },
    scene: fakeScene
  };
  sandbox.window = sandbox;
  sandbox.globalThis = sandbox;
  for (const k of Object.keys(seed)) sandbox[k] = seed[k];
  const ctx = vm.createContext(sandbox);
  const loadErrors = [];
  for (const file of ORDER) {
    const code = fs.readFileSync(path.join(MODULES_DIR, file), 'utf8');
    try {
      vm.runInContext(code, ctx, { filename: file });
    } catch (e) {
      loadErrors.push({ file, error: String(e && e.stack || e) });
    }
  }
  return { sandbox, ctx, eng, world, RAPIER, fakeScene, loadErrors };
}

/* ------------------------------------------------------------------ */
/* Test groups                                                         */
/* ------------------------------------------------------------------ */
const sandboxes = []; // for interval cleanup
function track(sb) { sandboxes.push(sb); return sb; }

function groupLoad(sb) {
  chk('load', 'all 13 modules load without throwing', sb.loadErrors.length === 0,
    sb.loadErrors.map(e => e.file + ': ' + e.error.split('\n')[0]).join(' | '));
  for (const name of NS) {
    chk('load', name + ' namespace present', !!sb.sandbox[name]);
    chk('load', name + ' enabled', sb.sandbox[name] && sb.sandbox[name].enabled === true);
  }
  // Dependency order: cloth-hair hard-depends on XPBD, hair modules read
  // the collision module at load — all must have seen their deps.
  chk('load', 'cloth-hair saw XPBD (not stubbed)', sb.sandbox.BANNON_WH_CLOTH_HAIR && sb.sandbox.BANNON_WH_CLOTH_HAIR.enabled === true);
  chk('load', 'hair-strands collision flag is on', sb.sandbox.BANNON_WH_HAIR_STRANDS && sb.sandbox.BANNON_WH_HAIR_STRANDS.collisionOk === true);
  chk('load', 'hair-spring collision flag is on', sb.sandbox.BANNON_WH_HAIR_SPRING && sb.sandbox.BANNON_WH_HAIR_SPRING.collisionOk === true);
  chk('load', 'XPBD self-collision is on', sb.sandbox.BANNON_WH_CLOTH_XPBD && sb.sandbox.BANNON_WH_CLOTH_XPBD.selfCollisionOk === true);
}

function groupSelfTests(sb) {
  let totalPass = 0, totalFail = 0, total = 0;
  for (const name of NS) {
    const m = sb.sandbox[name];
    if (!m || typeof m.selfTest !== 'function') { chk('selftest', name + ' has selfTest', false, 'missing'); continue; }
    let r;
    try { r = m.selfTest(); } catch (e) { chk('selftest', name + ' selfTest runs', false, String(e && e.message || e)); continue; }
    totalPass += r.pass || 0; totalFail += r.fail || 0; total += r.total || 0;
    chk('selftest', name + ' selfTest green', r.fail === 0,
      r.fail ? JSON.stringify(r.results.filter(x => !x.ok)) : (r.pass + '/' + r.total));
  }
  console.log('  [selftest] aggregate: ' + totalPass + ' pass / ' + totalFail + ' fail / ' + total + ' total');
}

function groupWraps(sb) {
  const W = sb.sandbox, HUB = W.BANNON_WH_PHYSICS, GH = W.BANNON_WH_GRABHOLD, CH = W.BANNON_CHRONOGRAPPLE;
  chk('wraps', 'cloth wrap installed at load', !!(W.BANNON_CLOTH.update && W.BANNON_CLOTH.update.__whPhysics));
  chk('wraps', 'grab wrap installed at load', !!(W.Fighter.prototype.startGrab && W.Fighter.prototype.startGrab.__whPhysics));
  chk('wraps', 'submission wrap installed at load', !!(W._v77StartSubmission && W._v77StartSubmission.__chronograpple));
  // Cloth wrap: original runs, then the hub steps registered systems.
  const fake = { steps: 0, step() { this.steps++; } };
  HUB.register(fake, 'cloth');
  const c0 = sb.eng.calls.clothUpdates;
  W.BANNON_CLOTH.update(1 / 60);
  chk('wraps', 'wrapped cloth update runs the original', sb.eng.calls.clothUpdates === c0 + 1);
  chk('wraps', 'wrapped cloth update runs the hub step', fake.steps === 1, 'steps=' + fake.steps);
  HUB.unregister(fake);
  // Grab wrap: startGrab seeds a GrabHold pair.
  const atk = new W.Fighter({ name: 'A' }), vic = new W.Fighter({ name: 'V' });
  atk._opp = vic; vic._opp = atk;
  const g = atk.startGrab();
  chk('wraps', 'wrapped startGrab still returns true', g === true);
  const gs = GH.state();
  chk('wraps', 'wrapped startGrab seeds a grabhold pair', gs.ok && gs.pairs.length === 1, JSON.stringify(gs));
  GH.reset();
  atk.grappling = false; atk.grabTarget = null;
  // Submission wrap: original runs, Chrono chain starts in parallel.
  const s0 = sb.eng.calls.submissions.length;
  W._v77StartSubmission(atk, vic, 'ARM');
  chk('wraps', 'wrapped _v77StartSubmission runs the original', sb.eng.calls.submissions.length === s0 + 1);
  const cst = CH.state();
  chk('wraps', 'wrapped _v77StartSubmission starts a Chrono chain', !!(cst && cst.active), JSON.stringify(cst && cst.active));
  CH.reset();
  if (sb.eng.meterEl._subTick) { clearInterval(sb.eng.meterEl._subTick); sb.eng.meterEl._subTick = null; sb.eng.meterEl._subActive = false; }
}

function groupContract(sb) {
  const W = sb.sandbox;
  const calls = [
    ['BANNON_CHRONOGRAPPLE', 'startFor', [null, null]],
    ['BANNON_WH_GRABHOLD', 'onGrab', [null, null]],
    ['BANNON_WH_GRABHOLD', 'releaseThrow', [{}]],
    ['BANNON_WH_RAGDOLL', 'triggerFor', [null, 'ko']],
    ['BANNON_WH_RAGDOLL', 'triggerFor', [{}, 'idle']],
    ['BANNON_WH_RAGDOLL', 'release', [{}]],
    ['BANNON_WH_PROPS', 'addProp', [null]],
    ['BANNON_WH_PROPS', 'blast', [{ x: 0, y: 0, z: 0 }]],
    ['BANNON_WH_PHYSICS', 'attachFighter', [null]],
    ['BANNON_WH_PHYSICS', 'register', [{}]],
    ['BANNON_WH_PHYSICS', 'loadCollisionData', ['']]
  ];
  for (const [ns, fn, args] of calls) {
    let r, threw = null;
    try { r = W[ns][fn].apply(W[ns], args); } catch (e) { threw = e; }
    if (r && typeof r.then === 'function') {
      // async contract: must resolve to {ok:false, reason} without rejecting
      r.then(function (v) {
        chk('contract', ns + '.' + fn + ' resolves {ok:false, reason}', v && v.ok === false && typeof v.reason === 'string', JSON.stringify(v));
      }).catch(function (e) {
        chk('contract', ns + '.' + fn + ' does not reject', false, String(e && e.message || e));
      });
      continue;
    }
    chk('contract', ns + '.' + fn + ' never throws', threw === null, threw ? String(threw && threw.message || threw) : '');
    chk('contract', ns + '.' + fn + ' returns {ok:false, reason}', r && r.ok === false && typeof r.reason === 'string' && r.reason.length > 0, JSON.stringify(r));
  }
  // escape / getServoTargets are idle-tolerant by design: escape with no
  // chain is a no-op success, getServoTargets with no chain is null.
  const CH = W.BANNON_CHRONOGRAPPLE;
  CH.reset();
  const escIdle = CH.escape(null);
  chk('contract', 'escape with no chain is an idle no-op', escIdle && escIdle.ok === true && escIdle.idle === true, JSON.stringify(escIdle));
  chk('contract', 'getServoTargets with no chain is null', CH.getServoTargets() === null);
  const atkC = new W.Fighter({ name: 'A' }), vicC = new W.Fighter({ name: 'V' });
  const started = CH.startFor(atkC, vicC, 'ARM');
  chk('contract', 'startFor opens a chain for the active checks', started && started.ok === true, JSON.stringify(started));
  const servo = CH.getServoTargets();
  chk('contract', 'getServoTargets with an active chain returns targets', servo !== null && typeof servo === 'object', JSON.stringify(servo && Object.keys(servo)));
  const escActive = CH.escape(0.5);
  chk('contract', 'escape with an active chain steps it', escActive && escActive.ok === true, JSON.stringify(escActive && { ok: escActive.ok, event: escActive.event }));
  CH.reset();
  // disable/enable round-trip on a module
  const GH = W.BANNON_WH_GRABHOLD;
  GH.disable();
  const d = GH.onGrab({}, {});
  chk('contract', 'disabled module refuses work honestly', d && d.ok === false && d.reason === 'disabled', JSON.stringify(d));
  GH.enable();
  chk('contract', 'enable restores the module', GH.enabled === true);
}

function groupChronoAdvisory(sb) {
  const W = sb.sandbox, CH = W.BANNON_CHRONOGRAPPLE;
  const atk = new W.Fighter({ name: 'A' }), vic = new W.Fighter({ name: 'V' });
  vic.stamina = 0; vic.hp = 100;
  let tapSeen = false;
  CH.onEvent(function (ev) { if (ev && ev.type === 'tap') tapSeen = true; });
  W._v77StartSubmission(atk, vic, 'ARM');
  let tapped = false;
  for (let i = 0; i < 2000; i++) {
    const r = CH.stepActive(1 / 120);
    if (r && r.event === 'tap') { tapped = true; break; }
    if (r && !r.ok && r.reason === 'no-active-chain') break;
  }
  chk('chrono', 'advisory chain taps with a gassed victim', tapped && tapSeen, 'tapped=' + tapped + ' event=' + tapSeen);
  chk('chrono', 'advisory tap does NOT change hp', vic.hp === 100, 'hp=' + vic.hp);
  chk('chrono', 'advisory tap leaves the engine meter running', sb.eng.meterEl._subActive === true && sb.eng.meterEl._subTick !== null);
  chk('chrono', 'advisory tap announces nothing', sb.eng.calls.announces.length === 0, JSON.stringify(sb.eng.calls.announces));
  if (sb.eng.meterEl._subTick) { clearInterval(sb.eng.meterEl._subTick); sb.eng.meterEl._subTick = null; sb.eng.meterEl._subActive = false; }
  CH.reset();
}

function groupChronoAuthoritative() {
  const sb = track(buildSandbox({
    BANNON_CHRONOGRAPPLE_CFG: { authoritative: true },
    MATCH_SETUP: { matchType: 'SUBMISSION' }
  }));
  const W = sb.sandbox, CH = W.BANNON_CHRONOGRAPPLE;
  chk('chrono-auth', 'authoritative sandbox loads', sb.loadErrors.length === 0);
  const atk = new W.Fighter({ name: 'A' }), vic = new W.Fighter({ name: 'V' });
  vic.stamina = 0; vic.hp = 100;
  W._v77StartSubmission(atk, vic, 'ARM');
  let tapped = false;
  for (let i = 0; i < 2000; i++) {
    const r = CH.stepActive(1 / 120);
    if (r && r.event === 'tap') { tapped = true; break; }
    if (r && !r.ok && r.reason === 'no-active-chain') break;
  }
  chk('chrono-auth', 'authoritative chain taps', tapped);
  chk('chrono-auth', 'authoritative tap ends the match (hp 0)', vic.hp === 0, 'hp=' + vic.hp);
  chk('chrono-auth', 'authoritative tap announces TAP OUT',
    sb.eng.calls.announces.some(a => a.msg === 'TAP OUT'), JSON.stringify(sb.eng.calls.announces));
  chk('chrono-auth', 'authoritative tap stops the engine meter',
    sb.eng.meterEl._subTick === null && sb.eng.meterEl._subActive === false);
  if (sb.eng.meterEl._subTick) { clearInterval(sb.eng.meterEl._subTick); sb.eng.meterEl._subTick = null; }
}

function groupPropsRagdoll(sb) {
  const W = sb.sandbox, PR = W.BANNON_WH_PROPS, RG = W.BANNON_WH_RAGDOLL;
  const init = PR.init(W.scene);
  chk('props', 'props init binds the shared world', init && init.ok === true, JSON.stringify(init));
  const mesh = new W.THREE.Mesh(new W.THREE.BoxGeometry(0.7, 0.7, 0.7), {});
  mesh.position.set(1, 0.5, 0);
  const b0 = sb.world.bodies.length;
  const ap = PR.addProp(mesh, { mass: 3, shape: 'box' });
  chk('props', 'addProp creates a body', ap && ap.ok === true && sb.world.bodies.length === b0 + 1, JSON.stringify(ap && ap.ok));
  const blast = PR.blast({ x: 0.5, y: 0.5, z: 0 }, { radius: 2.2, power: 6 }); // 0.5 m off the prop (a blast AT it has zero direction and is skipped by design)
  chk('props', 'blast hits the prop in radius', blast && blast.ok && blast.hit === 1, JSON.stringify(blast));
  const deb = PR.debris({ x: 0, y: 1, z: 0 }, { count: 3, life: 0.01 });
  chk('props', 'debris spawns 3 bodies', deb && deb.ok && deb.count === 3, JSON.stringify(deb));
  PR.step(0.2);
  chk('props', 'step expires short-lived debris', PR.status().bodies === 0, 'bodies=' + PR.status().bodies);
  const root = new W.THREE.Object3D();
  root.position.set(0, 1, 0);
  const tum = PR.koTumble(root, { power: 7, up: 4 });
  chk('props', 'koTumble returns a proxy', tum && tum.ok === true, JSON.stringify(tum && tum.ok));
  for (let s = 0; s < 70; s++) PR.step(1 / 30);
  chk('props', 'KO proxy expires after its life', PR.status().bodies === 0, 'bodies=' + PR.status().bodies);
  chk('props', 'props never steps the shared world', sb.world.stepCount === 0, 'worldSteps=' + sb.world.stepCount);
  // Ragdoll against the same mock world
  const f = new W.Fighter({ name: 'KO' });
  const rb0 = sb.world.bodies.length;
  const trig = RG.triggerFor(f, 'ko');
  chk('ragdoll', 'triggerFor builds on a law event', trig && trig.ok === true && trig.trigger === 'ko', JSON.stringify(trig && (trig.ok ? trig.trigger : trig.reason)));
  chk('ragdoll', 'triggerFor creates 6 bodies + 5 joints',
    sb.world.bodies.length === rb0 + 6 && sb.world.joints.length >= 5,
    'bodies=' + (sb.world.bodies.length - rb0) + ' joints=' + sb.world.joints.length);
  const rel = RG.release(f);
  chk('ragdoll', 'release removes the bodies', rel && rel.ok === true && sb.world.bodies.length === rb0, 'bodies=' + sb.world.bodies.length);
  const f2 = new W.Fighter({ name: 'AR' });
  f2._ar = { byName: {} };
  const dec = RG.triggerFor(f2, 'ko');
  chk('ragdoll', 'triggerFor declines while the engine AR owns the body',
    dec && dec.ok === false && dec.reason === 'active-ragdoll-live', JSON.stringify(dec));
}

async function groupCollision(sb) {
  const W = sb.sandbox, HUB = W.BANNON_WH_PHYSICS;
  const loaded = await HUB.loadCollisionData('testchar');
  chk('collision', 'loadCollisionData fetches the baked set', loaded && loaded.ok === true && loaded.capsules === 1 && loaded.spheres === 1, JSON.stringify(loaded));
  const rec = HUB.collisionData('testchar');
  chk('collision', 'collisionData returns the cached set', !!rec && !!rec.sdf);
  if (rec && rec.sdf) {
    const inside = rec.sdf.sample(0, 0, 0);
    const outside = rec.sdf.sample(0.45, 0, 0);
    chk('collision', 'SDF sample is negative inside the sphere', Math.abs(inside - (-0.3)) < 0.01, 'sample(0,0,0)=' + inside);
    chk('collision', 'SDF sample is positive outside the sphere', Math.abs(outside - 0.15) < 0.01, 'sample(0.45,0,0)=' + outside);
  }
  const cached = await HUB.loadCollisionData('testchar');
  chk('collision', 'second load is cached', cached && cached.ok === true && cached.cached === true, JSON.stringify(cached));
  const missing = await HUB.loadCollisionData('nobody');
  chk('collision', 'missing character fails as no-baked-data', missing && missing.ok === false && missing.reason === 'no-baked-data', JSON.stringify(missing));
}

function groupAttach(sb) {
  const W = sb.sandbox, HUB = W.BANNON_WH_PHYSICS;
  const model = makeFakeFighterModel();
  const fighter = { model: model.root, stamina: 100, hp: 100, opts: { name: 'Test' } };
  const att = HUB.attachFighter(fighter);
  chk('attach', 'attachFighter returns ok', att && att.ok === true, JSON.stringify(att));
  chk('attach', 'cloth systems registered (sheet + hair chain)', att && att.cloth === 2, 'cloth=' + (att && att.cloth));
  chk('attach', 'hair-spring attached (hair_01 chain found)', att && att.hairSpring === true, JSON.stringify(att));
  chk('attach', 'springbones found the 4 jiggle chains', att && att.springbones === 4, 'chains=' + (att && att.springbones));
  // Jiggle is explicit, not auto-attached — drive it by hand.
  const JG = W.BANNON_WH_JIGGLE;
  const rig = JG.fromMesh(model.mesh, 'female');
  chk('attach', 'jiggle fromMesh finds Breast_L + Butt_L', rig && rig.ok === true && rig.chains === 2, JSON.stringify(rig && { ok: rig.ok, chains: rig.chains }));
  if (rig && rig.ok) HUB.register(rig.rig, 'spring');
  let stepped = 0, errors = [];
  for (let i = 0; i < 5; i++) {
    const out = HUB.step(1 / 60);
    if (out && out.ok) stepped++;
    if (out && out.errors && out.errors.length) errors = errors.concat(out.errors);
  }
  chk('attach', 'hub steps the attached systems 5 frames without errors',
    stepped === 5 && errors.length === 0, 'stepped=' + stepped + ' errors=' + JSON.stringify(errors));
  const st = HUB.status();
  chk('attach', 'hub registries hold the attached systems',
    st.registries.cloth >= 2 && st.registries.springs >= 3,
    'cloth=' + st.registries.cloth + ' springs=' + st.registries.springs);
}

function groupHubDisable(sb) {
  const W = sb.sandbox, HUB = W.BANNON_WH_PHYSICS;
  const fake = { steps: 0, step() { this.steps++; } };
  HUB.register(fake, 'cloth');
  HUB.disable();
  const d = HUB.step(1 / 60);
  chk('hub-disable', 'disabled hub refuses step', d && d.ok === false && d.reason === 'disabled', JSON.stringify(d));
  const c0 = sb.eng.calls.clothUpdates;
  W.BANNON_CLOTH.update(1 / 60);
  chk('hub-disable', 'cloth wrap still runs the original while disabled', sb.eng.calls.clothUpdates === c0 + 1);
  chk('hub-disable', 'cloth wrap skips the hub step while disabled', fake.steps === 0, 'steps=' + fake.steps);
  HUB.enable();
  const e = HUB.step(1 / 60);
  chk('hub-disable', 'enable restores stepping', e && e.ok === true && fake.steps === 1, 'steps=' + fake.steps);
  HUB.unregister(fake);
}

function groupKillSwitches() {
  // Master off: hub stubs, engine untouched.
  const sb1 = track(buildSandbox({ BANNON_WH_PHYSICS_OFF: true }));
  chk('killswitch', 'master OFF stubs the hub', sb1.sandbox.BANNON_WH_PHYSICS && sb1.sandbox.BANNON_WH_PHYSICS.enabled === false && sb1.sandbox.BANNON_WH_PHYSICS.reason === 'off-at-load');
  chk('killswitch', 'master OFF leaves BANNON_CLOTH unwrapped',
    !(sb1.sandbox.BANNON_CLOTH.update && sb1.sandbox.BANNON_CLOTH.update.__whPhysics));
  chk('killswitch', 'master OFF leaves other modules live',
    sb1.sandbox.BANNON_WH_COLLISION && sb1.sandbox.BANNON_WH_COLLISION.enabled === true);
  // GrabHold off: stub, grab wrap no-ops, startGrab still works.
  const sb2 = track(buildSandbox({ BANNON_WH_GRABHOLD_OFF: true }));
  chk('killswitch', 'GRABHOLD OFF stubs the module', sb2.sandbox.BANNON_WH_GRABHOLD && sb2.sandbox.BANNON_WH_GRABHOLD.enabled === false);
  const atk = new sb2.sandbox.Fighter({ name: 'A' }), vic = new sb2.sandbox.Fighter({ name: 'V' });
  atk._opp = vic;
  let threw = null, g = false;
  try { g = atk.startGrab(); } catch (e) { threw = e; }
  chk('killswitch', 'startGrab still works with GrabHold off', threw === null && g === true, threw ? String(threw.message) : '');
  chk('killswitch', 'hub reports GrabHold present-but-disabled',
    sb2.sandbox.BANNON_WH_PHYSICS.status().modules.BANNON_WH_GRABHOLD.enabled === false);
  // XPBD off: cloth-hair hard-deps on it and must stub too.
  const sb3 = track(buildSandbox({ BANNON_WH_CLOTH_XPBD_OFF: true }));
  chk('killswitch', 'XPBD OFF stubs XPBD', sb3.sandbox.BANNON_WH_CLOTH_XPBD && sb3.sandbox.BANNON_WH_CLOTH_XPBD.enabled === false);
  chk('killswitch', 'XPBD OFF cascades to cloth-hair (hard dep)',
    sb3.sandbox.BANNON_WH_CLOTH_HAIR && sb3.sandbox.BANNON_WH_CLOTH_HAIR.enabled === false,
    'clothHair enabled=' + (sb3.sandbox.BANNON_WH_CLOTH_HAIR && sb3.sandbox.BANNON_WH_CLOTH_HAIR.enabled));
}

/* ------------------------------------------------------------------ */
/* Runner                                                              */
/* ------------------------------------------------------------------ */
async function main() {
  console.log('WH pull-in harness — ' + ORDER.length + ' modules, manifest order');
  const sb = track(buildSandbox());
  groupLoad(sb);
  groupSelfTests(sb);
  groupWraps(sb);
  groupContract(sb);
  groupChronoAdvisory(sb);
  groupChronoAuthoritative();
  groupPropsRagdoll(sb);
  await groupCollision(sb);
  groupAttach(sb);
  groupHubDisable(sb);
  groupKillSwitches();
  // Flush the async contract checks (they resolve on the microtask queue).
  await new Promise(r => setImmediate(r));
  await new Promise(r => setImmediate(r));
  // Cleanup: stop any mock engine-meter intervals so the process exits.
  for (const s of sandboxes) {
    try { if (s.eng.meterEl._subTick) clearInterval(s.eng.meterEl._subTick); } catch (e) {}
  }
  const pass = results.filter(r => r.ok).length;
  const fail = results.filter(r => !r.ok);
  console.log('');
  console.log('== HARNESS RESULT: ' + pass + ' pass / ' + fail.length + ' fail / ' + results.length + ' total ==');
  if (fail.length) {
    for (const f of fail) console.log('  FAIL [' + f.group + '] ' + f.name + (f.detail ? ' — ' + f.detail : ''));
    process.exitCode = 1;
  } else {
    console.log('ALL GREEN');
  }
}
if (require.main === module) {
  main().catch(function (e) {
    console.error('HARNESS CRASHED: ' + (e && e.stack || e));
    process.exitCode = 1;
  });
}

module.exports = { buildSandbox, makeFakeFighterModel, makeFakeRapier, makeMockEngine, FakeTHREE, ORDER, NS };
