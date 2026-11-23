#!/usr/bin/env node
/* PS-2 Uint16 test: BANNON_BODY_MORPHS.swapPart skin remap.
//
// Loads the brick's <script> in a vm with a stubbed THREE (r128-style:
// BufferAttribute has NO getComponent/setComponent) and a synthetic
// 300-bone target + a Uint8-skinned donor hair mesh, then checks:
//   1. swapPart resolves a mesh (the old getComponent/setComponent code
//      throws on r128 and the brick resolves null);
//   2. the remapped skinIndex is a Uint16Array (not the original Uint8);
//   3. target indices >= 256 survive the remap (276 stays 276, not
//      wrapped to 20; 295 stays 295, not 39);
//   4. a small-index remap leaves a Uint8 array alone (no gratuitous
//      upgrade);
//   5. the J_Head fallback still applies for unmapped donor bones.
//
// Mirrors the real case: Animal's hair (Uint8 JOINTS_0) onto Kelly Kelly
// (509 joints) remaps 706 entries to indices >= 256 (Hair_b11 @276,
// Hair_b13 @295). The browser proof (ps2-proof.js, UINT16 stage) shows
// the same on real GLBs.
//
// Usage: node test_uint16.cjs   (exit 0 = all pass)
 */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const BRICK = path.join(__dirname, '..', '..', 'BANNON_BODY_MORPHS.html');
const src = fs.readFileSync(BRICK, 'utf8');
const m = src.match(/<script>([\s\S]*)<\/script>/);
if (!m) { console.error('FAIL: no <script> block in brick'); process.exit(1); }

let failures = 0;
function check(name, cond, extra) {
  if (cond) console.log('  PASS ' + name);
  else { failures++; console.log('  FAIL ' + name + (extra ? ' — ' + extra : '')); }
}

// --- stub THREE (r128-style: no getComponent/setComponent) ---
let donorMeshToServe = null;
class FakeBufferAttribute {
  constructor(array, itemSize) {
    this.array = array; this.itemSize = itemSize;
    this.count = array.length / itemSize; this.needsUpdate = false;
  }
  // NOTE: deliberately NO getComponent/setComponent (three r128).
}
const THREEStub = {
  BufferAttribute: FakeBufferAttribute,
  GLTFLoader: class {
    load(url, onLoad) { onLoad({ scene: { traverse(fn) { if (donorMeshToServe) fn(donorMeshToServe); } } }); }
  },
};

const sandbox = { console, Promise, Uint8Array, Uint16Array, THREE: THREEStub };
sandbox.window = sandbox;
vm.createContext(sandbox);
vm.runInContext(m[1], sandbox);
const B = sandbox.BANNON_BODY_MORPHS;
if (!B) { console.error('FAIL: brick did not install BANNON_BODY_MORPHS'); process.exit(1); }
console.log('brick loaded v' + B.version);

// --- synthetic skeletons ---
// Target: 300 bones; J_Head @5, Hair_b11 @276, Hair_b13 @295.
function targetBones() {
  const bones = [];
  for (let i = 0; i < 300; i++) bones.push({ name: 'J_Bone_' + i });
  bones[0] = { name: 'J_Root' };
  bones[5] = { name: 'J_Head' };
  bones[276] = { name: 'Hair_b11' };
  bones[295] = { name: 'Hair_b13' };
  return bones;
}
// Donor: 4 bones; J_Head @0, Hair_b11 @1, Hair_b13 @2, Hair_unknown @3.
const donorBones = [{ name: 'J_Head' }, { name: 'Hair_b11' }, { name: 'Hair_b13' }, { name: 'Hair_zzz' }];

function fakeTarget() {
  const skinned = {
    isMesh: true, isSkinnedMesh: true, name: 'M_Body',
    skeleton: { bones: targetBones() },
    bindMatrix: { copy() {} }, bindMatrixInverse: { copy() {} },
  };
  const added = [];
  const model = {
    userData: {},
    traverse(fn) { fn(skinned); },
    add(o) { added.push(o); },
    _added: added,
  };
  return { model, name: 'Target' };
}

function fakeDonorHair(values) {
  // values: flat Uint8 JOINTS_0 entries (4 per vertex).
  const attr = new FakeBufferAttribute(new Uint8Array(values), 4);
  const geometry = {
    attributes: { skinIndex: attr },
    setAttribute(name, a) { this.attributes[name] = a; },
  };
  return {
    isMesh: true, isSkinnedMesh: true, name: 'M_Hair',
    skeleton: { bones: donorBones },
    geometry,
    bindMatrix: { copy() {} }, bindMatrixInverse: { copy() {} },
  };
}

(async () => {
  console.log('1. swapPart resolves on r128-style THREE (no getComponent/setComponent)');
  {
    // 2 verts: v0 weighted to Hair_b11 (donor idx 1) + J_Head (0);
    // v1 weighted to Hair_b13 (donor idx 2) + Hair_zzz (3, unmapped).
    donorMeshToServe = fakeDonorHair([1, 0, 0, 0, 2, 3, 0, 0]);
    const f = fakeTarget();
    const mesh = await B.swapPart(f, 'fake://animal.glb', 'M_Hair');
    check('swapPart resolves a mesh (old code resolves null on r128)', !!mesh);
    if (mesh) {
      const arr = mesh.geometry.attributes.skinIndex.array;
      check('skinIndex upgraded to Uint16Array', arr instanceof Uint16Array,
        arr && arr.constructor.name);
      check('Hair_b11 remaps to 276 (not wrapped to 20)', arr[0] === 276, 'got ' + arr[0]);
      check('Hair_b13 remaps to 295 (not wrapped to 39)', arr[4] === 295, 'got ' + arr[4]);
      check('J_Head remaps to 5', arr[1] === 5, 'got ' + arr[1]);
      check('unmapped donor bone falls back to J_Head (5)', arr[5] === 5, 'got ' + arr[5]);
      check('mesh attached to the target model', f.model._added.indexOf(mesh) >= 0);
    }
  }

  console.log('2. Small-index remap leaves a Uint8 array alone');
  {
    donorMeshToServe = fakeDonorHair([0, 0, 0, 0, 0, 0, 0, 0]);
    const f = fakeTarget();
    const mesh = await B.swapPart(f, 'fake://small.glb', 'M_Hair');
    check('swapPart resolves', !!mesh);
    if (mesh) {
      const arr = mesh.geometry.attributes.skinIndex.array;
      check('skinIndex stays Uint8Array', arr instanceof Uint8Array,
        arr && arr.constructor.name);
      check('all entries remapped to J_Head (5)',
        arr[0] === 5 && arr[4] === 5, 'got ' + arr[0] + ',' + arr[4]);
    }
  }

  console.log(failures === 0 ? 'UINT16 TEST PASSED' : `UINT16 TEST FAILED (${failures})`);
  process.exit(failures === 0 ? 0 : 1);
})().catch((e) => { console.error('test crashed:', e); process.exit(2); });
