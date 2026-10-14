/**
 * Brutal-Fist intro-movie renderer (browser side).
 *
 * Everything that defines "the game look" is imported from the game repo:
 *   - ProceduralStage / StageConfig  (arena geometry + light rig)
 *   - clipFromBaked                   (baked quaternion clip -> AnimationClip)
 *   - restoreAuthoredTextures         (albedo fix for skinned re-exports)
 * The Node driver (render.mjs) calls window.__bf.* to set up a shot and pull
 * frames deterministically (frameloop="never"; nothing depends on wall time).
 */
import { createRoot } from 'react-dom/client';
import { Canvas, useThree } from '@react-three/fiber';
import * as THREE from 'three';
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader.js';
import { KTX2Loader } from 'three/examples/jsm/loaders/KTX2Loader.js';
import { MeshoptDecoder } from 'three/examples/jsm/libs/meshopt_decoder.module.js';
import { ProceduralStage } from '@game/components/ProceduralStage.tsx';
import { TrainingStage } from '@game/components/TrainingStage.tsx';
import { UrbanNightStage } from '@game/components/UrbanNightStage.tsx';
import { useState } from 'react';
import { resolveStageConfig } from '@game/engine/combat/StageConfig.ts';
import { clipFromBaked } from '@game/engine/retarget/BakedMotionBank.ts';
import { convertBannonEulerMotionClip } from '@game/engine/retarget/BannonEulerMotionAdapter.ts';
import { repairSkinWeights, reassignDistantWeights } from '@game/engine/pipeline/SkinWeightRepair.ts';
import { repairBindSpace } from '@game/engine/pipeline/BindSpaceRepair.ts';
import { restoreAuthoredTextures } from '@game/engine/pipeline/restoreAuthoredTextures.ts';
import { SHOTS, type ShotSpec, type FighterSpec, type StageKey } from './shots';

const _q = new URLSearchParams(location.search);
const W = Number(_q.get('w') || 1920), H = Number(_q.get('h') || 1080);
const TARGET_HEIGHT = 1.85; // characterNormalization.json _defaults.targetHeight
const RING_TOP = 0.08;      // WrestlingRing canvas top (ProceduralStage.tsx)

type Loaded = {
  spec: FighterSpec; root: THREE.Group; mixer?: THREE.AnimationMixer; action?: THREE.AnimationAction;
  clip?: THREE.AnimationClip; bound: number; tracks: number; bones: number; error?: string; hips?: THREE.Object3D;
  head?: THREE.Object3D;
};

const gltfCache = new Map<string, Promise<any>>();
const clipCache = new Map<string, Promise<THREE.AnimationClip | null>>();
const loader = new GLTFLoader();
loader.setMeshoptDecoder(MeshoptDecoder);
const ktx2 = new KTX2Loader().setTranscoderPath('/node_modules/three/examples/jsm/libs/basis/');
let ctx: { gl: THREE.WebGLRenderer; scene: THREE.Scene } | null = null;
const camera = new THREE.PerspectiveCamera(35, W / H, 0.05, 200);
const fightersGroup = new THREE.Group();
const extras = new THREE.Group();
let current: { shot: ShotSpec; fighters: Loaded[] } | null = null;
let canonHipsY = 1;

function loadGltf(file: string) {
  // Stick-Up kit: a model starting with '/' is an absolute dev-server URL (e.g. /@fs/... for the repaired rig).
  if (!gltfCache.has(file)) gltfCache.set(file, loader.loadAsync(file.startsWith('/') ? file : `/models/${file}`));
  return gltfCache.get(file)!;
}
// Clip sources:
//   NAME          -> game bake  public/motion/baked/NAME.json  (clipFromBaked)
//   bannon:NAME   -> owner's Bannon repo assets/moves/clips/NAME.json, converted with
//                    the game's live Euler path (convertBannonEulerMotionClip). Not baked:
//                    no hinge/limit corrections, no hips grounding track.
//   snap:NAME     -> motion_snapshot/NAME.json: Bannon-repo pairs BAKED by the game's own
//                    scripts/bake-fighter-animations.mjs (copied read-only from the canon-stages
//                    agent's uncommitted WIP in /workspace/vten-stages; sha256 in SHA256SUMS).
export const SNAP_CLIPS = '/@fs/workspace/intro-movie/render/motion_snapshot/';
export const BANNON_CLIPS = '/@fs/workspace/ref-repos/Bannon/assets/moves/clips/';
function loadClip(name: string) {
  if (name.startsWith('bannon:') && !clipCache.has(name)) clipCache.set(name, fetch(BANNON_CLIPS + name.slice(7) + '.json').then(async (r) => {
    if (!r.ok) throw new Error(`clip ${name}: HTTP ${r.status}`);
    const res = convertBannonEulerMotionClip(await r.json(), name.slice(7));
    for (const t of res.clip.tracks) t.name = t.name.replace(/:/g, ''); // GLTFLoader sanitizes 'mixamorig:Hips' -> 'mixamorigHips'
    return res.trackCount ? res.clip : null;
  }));
  if (name.startsWith('snap:') && !clipCache.has(name)) clipCache.set(name, fetch(SNAP_CLIPS + name.slice(5) + '.json').then(async (r) => {
    if (!r.ok) throw new Error(`clip ${name}: HTTP ${r.status}`);
    return clipFromBaked(await r.json());
  }));
  if (!clipCache.has(name)) clipCache.set(name, fetch(`/motion/baked/${name}.json`).then(async (r) => {
    if (!r.ok) throw new Error(`clip ${name}: HTTP ${r.status}`);
    return clipFromBaked(await r.json());
  }));
  return clipCache.get(name)!;
}

function findHips(root: THREE.Object3D) {
  let hips: THREE.Object3D | undefined, head: THREE.Object3D | undefined; let bones = 0;
  root.traverse((o: any) => {
    if (o.isBone) bones++;
    if (!hips && /hips$/i.test(o.name) && o.isBone) hips = o;
    if (!head && /head$/i.test(o.name) && o.isBone) head = o;
  });
  return { hips, head, bones };
}


// ── Stick-Up kit: render-time arm-weight reassignment (GLB untouched) ──────────────────────────
// Diagnosis (see PROOF.md): forearm/hand vertices that touch the hips in the A-pose bind are weighted to
// torso/leg bones, and torso-side vertices are partly weighted to the arm, so arm raises leave "ghost
// forearms" at the hips and stretch webs. Rule: a vertex whose nearest bind-pose bone segment is an arm
// segment but carries < 50% arm-chain weight is moved fully to that segment's bone; a vertex whose nearest
// segment is NOT an arm segment but carries > 50% arm weight is moved to its nearest segment.
function armFix(inner: THREE.Object3D) {
  let moved = 0;
  inner.traverse((o: any) => {
    if (!o.isSkinnedMesh) return;
    const sk = o.skeleton as THREE.Skeleton; const g = o.geometry as THREE.BufferGeometry;
    const bp = sk.boneInverses.map((bi) => new THREE.Vector3().setFromMatrixPosition(bi.clone().invert()));
    const byName = (n: string) => sk.bones.findIndex((b) => b.name.replace(/[:]/g, '').endsWith(n) && b.name.replace(/[:]/g, '').replace(/^mixamorig/, '') === n);
    const segs: { b: number; a: THREE.Vector3; c: THREE.Vector3; arm: string | null }[] = [];
    const add = (from: string, to: string, arm: string | null) => { const i = byName(from), j = byName(to); if (i >= 0 && j >= 0) segs.push({ b: i, a: bp[i], c: bp[j], arm }); };
    for (const S of ['Left', 'Right']) {
      add(S + 'Arm', S + 'ForeArm', S); add(S + 'ForeArm', S + 'Hand', S); add(S + 'Hand', S + 'HandMiddle1', S);
      add(S + 'Shoulder', S + 'Arm', null); add(S + 'UpLeg', S + 'Leg', null); add(S + 'Leg', S + 'Foot', null); add(S + 'Foot', S + 'ToeBase', null);
    }
    add('Hips', 'Spine', null); add('Spine', 'Spine1', null); add('Spine1', 'Spine2', null); add('Spine2', 'Neck', null); add('Neck', 'Head', null);
    const armBones: Record<string, Set<number>> = { Left: new Set(), Right: new Set() };
    for (const S of ['Left', 'Right']) sk.bones.forEach((b, k) => { const n = b.name.replace(/[:]/g, '').replace(/^mixamorig/, ''); if (n.startsWith(S + 'Arm') || n.startsWith(S + 'ForeArm') || n.startsWith(S + 'Hand')) armBones[S].add(k); });
    const P = g.attributes.position, SI = g.attributes.skinIndex, SW = g.attributes.skinWeight;
    const v = new THREE.Vector3(), ab = new THREE.Vector3(), ap = new THREE.Vector3();
    for (let i = 0; i < P.count; i++) {
      v.fromBufferAttribute(P, i).applyMatrix4(o.bindMatrix);
      let best = -1, bd = Infinity;
      segs.forEach((sg, k) => { ab.subVectors(sg.c, sg.a); ap.subVectors(v, sg.a); const t = Math.max(0, Math.min(1, ap.dot(ab) / Math.max(1e-9, ab.dot(ab)))); const d = ap.sub(ab.multiplyScalar(t)).length(); if (d < bd) { bd = d; best = k; } });
      const sg = segs[best];
      const armW: Record<string, number> = { Left: 0, Right: 0 };
      for (let c = 0; c < 4; c++) { const bi = SI.getComponent(i, c), w = SW.getComponent(i, c); for (const S of ['Left', 'Right']) if (armBones[S].has(bi)) armW[S] += w; }
      const tot = armW.Left + armW.Right;
      let target = -1;
      if (sg.arm && armW[sg.arm] < 0.5) target = sg.b;
      else if (!sg.arm && tot > 0.5) target = sg.b;
      if (target >= 0) { SI.setXYZW(i, target, 0, 0, 0); SW.setXYZW(i, 1, 0, 0, 0); moved++; }
    }
    SI.needsUpdate = true; SW.needsUpdate = true;
  });
  return moved;
}

async function buildFighter(spec: FighterSpec): Promise<Loaded> {
  const gltf = await loadGltf(spec.model);
  // Deep clone incl. skeleton binding.
  const { clone } = await import('three/examples/jsm/utils/SkeletonUtils.js');
  const inner = clone(gltf.scene) as THREE.Group;
  // Same load-time steps as the game's CharacterPipeline (STEP 2 - 2c):
  // albedo restore, skin-weight prune, distant-weight rebind, bind-space repair.
  inner.traverse((o: any) => { if (o.isSkinnedMesh) o.geometry = o.geometry.clone(); });
  restoreAuthoredTextures(inner, spec.model.startsWith('/') ? spec.model : `/models/${spec.model}`);
  const R = spec.repair ?? "skin"; // reassignDistantWeights builds a slab on BANNON_muscular_skinned (qa/AB_REPAIR.png)
  const repairs = {
    skin: R === 'all' || R === 'skin' ? repairSkinWeights(inner) : { repaired: 0 },
    distant: R === 'all' ? reassignDistantWeights(inner) : { reassigned: 0 },
    bind: R === 'all' || R === 'skin' ? repairBindSpace(inner) : { moved: 0 },
  } as any;
  (repairs as any).armFix = spec.armFix ? armFix(inner) : 0;
  inner.traverse((o: any) => {
    if (o.isMesh) {
      o.frustumCulled = false; o.castShadow = true;
      const mats = Array.isArray(o.material) ? o.material : [o.material];
      for (const m of mats) { if (m?.map) { m.map.anisotropy = 4; } }
    }
  });
  const root = new THREE.Group(); root.add(inner);
  const { hips, head, bones } = findHips(inner);
  // Floor + height normalization (same idea as the game's Box3 normalization).
  inner.updateMatrixWorld(true);
  const box = new THREE.Box3().setFromObject(inner, true);
  const h = Math.max(1e-3, box.max.y - box.min.y);
  const s = (TARGET_HEIGHT * (spec.scale ?? 1)) / h;
  inner.scale.setScalar(s);
  inner.position.set(-((box.min.x + box.max.x) / 2) * s, -box.min.y * s, -((box.min.z + box.max.z) / 2) * s);
  const out: Loaded = { spec, root, bound: 0, tracks: 0, bones, hips, head };
  (out as any).repairs = { skin: repairs.skin.repaired, distant: repairs.distant.reassigned, bindMoved: repairs.bind.moved, armFix: (repairs as any).armFix };
  // Bind-pose clearance between the lowest bone and the floor (sole thickness).
  inner.updateMatrixWorld(true);
  (out as any).footClear = minBoneY(inner) - 0;
  if (spec.clip) {
    try {
      const base = await loadClip(spec.clip);
      if (!base) throw new Error(`clip ${spec.clip}: no tracks`);
      const clip = base.clone();
      // Hips Y is authored on the canonical rig; rescale to this skeleton.
      const restY = (hips as any)?.position?.y ?? canonHipsY;
      const k = restY / canonHipsY;
      for (const t of clip.tracks) {
        if (t.name.endsWith('.position')) for (let i = 0; i < t.values.length; i++) t.values[i] *= k;
      }
      let bound = 0;
      for (const t of clip.tracks) { const n = t.name.split('.')[0]; if (inner.getObjectByName(n)) bound++; }
      out.bound = bound; out.tracks = clip.tracks.length;
      if (bound < Math.min(8, clip.tracks.length)) throw new Error(`clip ${spec.clip}: only ${bound}/${clip.tracks.length} tracks bind`);
      const mixer = new THREE.AnimationMixer(inner);
      const action = mixer.clipAction(clip);
      if (spec.loop) action.setLoop(THREE.LoopRepeat, Infinity); else { action.setLoop(THREE.LoopOnce, 1); action.clampWhenFinished = true; }
      action.play();
      out.mixer = mixer; out.action = action; out.clip = clip;
    } catch (e: any) { out.error = String(e?.message ?? e); }
  }
  // Re-floor after first pose so animated fighters stand on the canvas.
  return out;
}

// Measured body facing (from the arm roots) so a clip's own hip yaw can't
// point a fighter the wrong way. forward = (L - R) x up.
function bodyYaw(f: Loaded) {
  let L: THREE.Object3D | undefined, R: THREE.Object3D | undefined;
  f.root.traverse((o: any) => { if (o.isBone && /LeftArm$/.test(o.name)) L = o; if (o.isBone && /RightArm$/.test(o.name)) R = o; });
  if (!L || !R) return null;
  const a = worldOf(L), b = worldOf(R); const lr = a.sub(b);
  const fwd = new THREE.Vector3().crossVectors(new THREE.Vector3(0, 1, 0), lr); // empirically: (up x (L-R)) points out of the chest on these rigs
  return Math.atan2(fwd.x, fwd.z); // angle of forward in XZ (0 = +Z)
}

// ── Stick-Up kit: keyframed pose layer (owner OK'd hand-keyed taunts/finishers) ───────────────
// Applied on top of the base clip each frame, in the character's own frame (r = his right, u = up,
// f = forward, measured from his feet). aim: rotate a limb segment toward a direction (or his mouth);
// rot: rotate a bone about one of his axes. Root rotations (flips/falls) pivot around his hips.
const _pq1 = new THREE.Quaternion(), _pq2x = new THREE.Quaternion(), _ppq = new THREE.Quaternion();
const _pa = new THREE.Vector3(), _pb = new THREE.Vector3(), _pc = new THREE.Vector3();
function boneBy(root: THREE.Object3D, n: string) { let r: any; root.traverse((o: any) => { if (!r && o.isBone && o.name.replace(/[:]/g, '').replace(/^mixamorig/, '') === n) r = o; }); return r as THREE.Bone | undefined; }
function charFrame(f: Loaded) {
  const c = (f as any).__bones ?? ((f as any).__bones = {});
  const get = (n: string) => (c[n] ??= boneBy(f.root, n));
  const lf = worldOf(get('LeftFoot')), lt = worldOf(get('LeftToeBase')), rf = worldOf(get('RightFoot')), rt = worldOf(get('RightToeBase'));
  const fwd = lt.sub(lf).add(rt.sub(rf)); fwd.y = 0; if (fwd.lengthSq() < 1e-8) fwd.set(0, 0, 1); fwd.normalize();
  const up = new THREE.Vector3(0, 1, 0); const right = new THREE.Vector3().crossVectors(fwd, up).normalize();
  const la = worldOf(get('LeftArm')); const sideOfLeft = la.sub(worldOf(get('Hips'))).dot(right) > 0 ? 'R' : 'L'; // skeleton is L/R swapped on this GLB
  return { fwd, up, right, get, anat: (side: 'R' | 'L') => (side === sideOfLeft ? 'Left' : 'Right') };
}
function rotWorld(bone: THREE.Object3D, q: THREE.Quaternion) {
  bone.parent!.getWorldQuaternion(_ppq);
  _pq2x.copy(_ppq).invert().multiply(q).multiply(_ppq);
  bone.quaternion.premultiply(_pq2x); bone.updateMatrixWorld(true);
}
export type PoseKey = { aim?: { seg: string; dir: [number, number, number] | 'mouth' | 'chest'; w?: number }; rot?: { bone: string; axis: 'r' | 'u' | 'f'; deg: number } };
function applyPose(f: Loaded, keys: PoseKey[], fr: ReturnType<typeof charFrame>) {
  const ax = { r: fr.right, u: fr.up, f: fr.fwd };
  for (const k of keys) {
    if (k.rot) {
      let n = k.rot.bone; const m = /^(arm|fore|hand|leg|knee)([RL])$/.exec(n);
      if (m) n = fr.anat(m[2] as any) + ({ arm: 'Arm', fore: 'ForeArm', hand: 'Hand', leg: 'UpLeg', knee: 'Leg' } as any)[m[1]];
      const b = fr.get(n); if (!b || !k.rot.deg) continue;
      _pq1.setFromAxisAngle(ax[k.rot.axis], THREE.MathUtils.degToRad(k.rot.deg)); rotWorld(b, _pq1);
    }
    if (k.aim) {
      const m = /^(arm|fore|hand)([RL])$/.exec(k.aim.seg); if (!m) continue;
      const S = fr.anat(m[2] as any); const pair = ({ arm: ['Arm', 'ForeArm'], fore: ['ForeArm', 'Hand'], hand: ['Hand', 'HandMiddle1'] } as any)[m[1]];
      const b = fr.get(S + pair[0]), ch = fr.get(S + pair[1]); if (!b || !ch) continue;
      b.getWorldPosition(_pa); ch.getWorldPosition(_pb); const cur = _pb.sub(_pa).normalize();
      let tgt: THREE.Vector3;
      if (k.aim.dir === 'mouth' || k.aim.dir === 'chest') {
        const h = worldOf(fr.get('Head')); const sp = worldOf(fr.get('Spine2'));
        const p = k.aim.dir === 'mouth' ? h.addScaledVector(fr.fwd, 0.13).addScaledVector(fr.up, -0.03) : sp.addScaledVector(fr.fwd, 0.22);
        tgt = p.sub(_pa).normalize();
      } else { const d = k.aim.dir; tgt = _pc.set(0, 0, 0).addScaledVector(fr.right, d[0]).addScaledVector(fr.up, d[1]).addScaledVector(fr.fwd, d[2]).normalize(); }
      _pq1.setFromUnitVectors(cur, tgt); _pq2x.identity(); _pq2x.slerp(_pq1, Math.max(0, Math.min(1, k.aim.w ?? 1)));
      rotWorld(b, _pq2x.clone());
    }
  }
}

function place(f: Loaded, t: number) {
  const p = f.spec.posAt ? f.spec.posAt(t) : (f.spec.pos ?? [0, 0, 0]);
  f.root.position.set(p[0], RING_TOP + p[1], p[2]);
  f.root.rotation.set(0, (f.spec.yaw ?? 0) + ((f as any).yawFix ?? 0), 0);
  if (f.spec.pose) { // restore rest rotations so pose keys on un-animated bones never accumulate
    const rest = (f as any).__rest ?? ((f as any).__rest = (() => { const m: [THREE.Object3D, THREE.Quaternion][] = []; f.root.traverse((o: any) => { if (o.isBone) m.push([o, o.quaternion.clone()]); }); return m; })());
    for (const [o, q] of rest) o.quaternion.copy(q);
  }
  if (f.mixer && f.clip) {
    const raw = f.spec.clipTime ? f.spec.clipTime(t) : (f.spec.clipStart ?? 0) + t * (f.spec.clipRate ?? 1);
    const ct = f.spec.loop ? ((raw % f.clip.duration) + f.clip.duration) % f.clip.duration : Math.min(f.clip.duration - 1e-3, Math.max(0, raw));
    f.mixer.setTime(ct);
  }
  let fr: ReturnType<typeof charFrame> | null = null;
  if (f.spec.pose || f.spec.rootRot) { f.root.updateMatrixWorld(true); fr = charFrame(f); }
  if (f.spec.pose && fr) applyPose(f, f.spec.pose(t), fr);
  // Ground lock: keep the lowest bone at its bind-pose clearance above the
  // canvas (the game's floor lock does the same job per frame). Opt out with
  // ground:false for airborne beats.
  if (f.spec.ground !== false) {
    f.root.updateMatrixWorld(true);
    const lo = minBoneY(f.root) - f.root.position.y;
    const clear = Math.min((f as any).footClear ?? 0, 0.12);
    f.root.position.y = RING_TOP + p[1] + (clear - lo);
  }
  if (f.spec.rootRot && fr) {
    const r = f.spec.rootRot(t); const pv = r.pivot ?? 1.0;
    const q = new THREE.Quaternion().setFromAxisAngle(fr.right.clone().negate(), THREE.MathUtils.degToRad(r.pitch ?? 0)) // +pitch = forward
      .multiply(new THREE.Quaternion().setFromAxisAngle(fr.fwd, THREE.MathUtils.degToRad(r.roll ?? 0)))
      .multiply(new THREE.Quaternion().setFromAxisAngle(fr.up, THREE.MathUtils.degToRad(r.yaw ?? 0)));
    const pivot = f.root.position.clone().add(new THREE.Vector3(0, pv, 0));
    f.root.position.sub(pivot).applyQuaternion(q).add(pivot);
    f.root.quaternion.premultiply(q);
  }
}


// ── Stick-Up kit: render-time web cull ──────────────────────────────────────
// STICKUP(_repaired).glb has arm geometry fused to the torso sides (A-pose auto-skin), so arm raises
// stretch those triangles into "wings" (also visible in the repo's docs/rig_proof/STICKUP_repaired.png).
// Per frame we CPU-skin every vertex and drop triangles whose longest edge exceeds k x its bind length.
const _wa = new THREE.Vector3(), _wb = new THREE.Vector3();
function webCull(f: Loaded, k: number) {
  f.root.traverse((o: any) => {
    if (!o.isSkinnedMesh) return;
    const g = o.geometry as THREE.BufferGeometry;
    let st = (o as any).__web;
    if (!st) {
      const idx = g.index ? (g.index.array as ArrayLike<number>) : Array.from({ length: g.attributes.position.count }, (_, i) => i);
      const p = g.attributes.position; const n = idx.length / 3; const rest = new Float32Array(n);
      for (let t = 0; t < n; t++) { let m = 0; for (let e = 0; e < 3; e++) { _wa.fromBufferAttribute(p, idx[3 * t + e]); _wb.fromBufferAttribute(p, idx[3 * t + (e + 1) % 3]); m = Math.max(m, _wa.distanceTo(_wb)); } rest[t] = Math.max(m, 1e-6); }
      st = (o as any).__web = { idx: Uint32Array.from(idx as any), rest, sk: new Float32Array(p.count * 3), culled: 0 };
    }
    const p = g.attributes.position; const sk = st.sk as Float32Array;
    for (let i = 0; i < p.count; i++) { o.getVertexPosition(i, _wa); sk[3 * i] = _wa.x; sk[3 * i + 1] = _wa.y; sk[3 * i + 2] = _wa.z; }
    const out: number[] = []; const I = st.idx as Uint32Array; let culled = 0;
    for (let t = 0; t < st.rest.length; t++) {
      let m = 0;
      for (let e = 0; e < 3; e++) { const a = I[3 * t + e] * 3, b = I[3 * t + (e + 1) % 3] * 3; const dx = sk[a] - sk[b], dy = sk[a + 1] - sk[b + 1], dz = sk[a + 2] - sk[b + 2]; m = Math.max(m, Math.sqrt(dx * dx + dy * dy + dz * dz)); }
      if (m <= k * st.rest[t]) out.push(I[3 * t], I[3 * t + 1], I[3 * t + 2]); else culled++;
    }
    st.culled = culled;
    g.setIndex(out);
  });
}

const _v = new THREE.Vector3();
function minBoneY(root: THREE.Object3D) {
  let m = Infinity;
  root.traverse((o: any) => { if (o.isBone) { o.getWorldPosition(_v); if (_v.y < m) m = _v.y; } });
  return Number.isFinite(m) ? m : 0;
}
function worldOf(o?: THREE.Object3D) { const v = new THREE.Vector3(); o?.getWorldPosition(v); return v; }

function Stash() {
  const { gl, scene } = useThree();
  if (!ctx) {
    ctx = { gl, scene };
    ktx2.detectSupport(gl); loader.setKTX2Loader(ktx2);
    scene.add(fightersGroup); scene.add(extras);
    gl.shadowMap.enabled = true;
    (window as any).__bf.ready = true;
  }
  return null;
}

(window as any).__bf = {
  ready: false,
  shots: SHOTS.map((s) => ({ id: s.id, frames: s.frames, kind: s.kind })),
  async init() {
    const g = await loadGltf('BANNON_rigged.glb');
    const { hips } = findHips(g.scene); canonHipsY = (hips as any)?.position?.y ?? 1;
    return { canonHipsY };
  },
  async setup(id: string) {
    const shot = SHOTS.find((s) => s.id === id); if (!shot) throw new Error('no shot ' + id);
    fightersGroup.clear(); extras.clear();
    const fighters: Loaded[] = [];
    const report: any[] = [];
    for (const spec of shot.fighters ?? []) {
      try {
        const f = await buildFighter(spec);
        if (f.error && spec.clip && !spec.allowStaticOnClipFail) {
          report.push({ model: spec.model, clip: spec.clip, ok: false, error: f.error });
        } else report.push({ model: spec.model, clip: spec.clip ?? null, ok: true, bound: f.bound, tracks: f.tracks, bones: f.bones, repairs: (f as any).repairs, clipError: f.error ?? null });
        fighters.push(f); fightersGroup.add(f.root);
      } catch (e: any) {
        report.push({ model: spec.model, clip: spec.clip ?? null, ok: false, error: 'model: ' + String(e?.message ?? e) });
      }
    }
    for (const f of fighters) {
      if (!f.spec.faceTo) continue;
      const t0 = f.spec.faceAt ?? 0;
      (f as any).yawFix = 0; place(f, t0); f.root.updateMatrixWorld(true);
      const have = bodyYaw(f); if (have == null) continue;
      const p = f.spec.pos ?? [0, 0, 0];
      const want = Math.atan2(f.spec.faceTo[0] - p[0], f.spec.faceTo[2] - p[2]);
      (f as any).yawFix = want - have;
    }
    // Wait for async albedo restores (restoreAuthoredTextures uses TextureLoader.load).
    const maps: any[] = [];
    fightersGroup.traverse((o: any) => { if (o.isMesh) (Array.isArray(o.material) ? o.material : [o.material]).forEach((m: any) => m?.map && maps.push(m.map)); });
    for (let k = 0; k < 100 && maps.some((m) => !m.image || (m.image instanceof HTMLImageElement && !m.image.complete)); k++) await new Promise((r) => setTimeout(r, 50));
    await setStage(shot.stage ?? 'ring');
    shot.setupScene?.(extras, ctx!.scene);
    current = { shot, fighters };
    return report;
  },
  frame(i: number) {
    if (!current || !ctx) throw new Error('not set up');
    const { shot, fighters } = current;
    const u = shot.frames > 1 ? i / (shot.frames - 1) : 0;
    const t = shot.time ? shot.time(i) : i / 30;
    for (const f of fighters) place(f, t);
    fightersGroup.updateMatrixWorld(true);
    for (const f of fighters) if (f.spec.webCull) webCull(f, f.spec.webCull);
    const anchors = fighters.map((f) => {
      const r = f.root.position.clone();
      const top = TARGET_HEIGHT * (f.spec.scale ?? 1);
      return { hips: f.hips ? worldOf(f.hips) : r.clone().add(new THREE.Vector3(0, top * 0.53, 0)), head: f.head ? worldOf(f.head) : r.clone().add(new THREE.Vector3(0, top * 0.92, 0)), root: r };
    });
    for (const f of fighters) f.root.visible = f.spec.visible ? f.spec.visible(i) : true;
  // FX stand-in for "God Within" eye glow: two additive sprites in front of the
  // head bone, driven per frame. (No eyelid shape keys / eye bones exist.)
  for (const f of fighters) {
    if (!f.spec.eyeGlow) continue;
    let g = (f as any).glow as THREE.Sprite[] | undefined;
    if (!g) {
      const c = document.createElement('canvas'); c.width = c.height = 64; const x = c.getContext('2d')!;
      const gr = x.createRadialGradient(32, 32, 0, 32, 32, 32); gr.addColorStop(0, 'rgba(255,255,255,1)'); gr.addColorStop(0.25, 'rgba(255,230,120,0.95)'); gr.addColorStop(1, 'rgba(255,120,0,0)');
      x.fillStyle = gr; x.fillRect(0, 0, 64, 64);
      const tex = new THREE.CanvasTexture(c);
      g = [0, 1].map(() => new THREE.Sprite(new THREE.SpriteMaterial({ map: tex, blending: THREE.AdditiveBlending, depthWrite: false, depthTest: false, transparent: true })));
      g.forEach((sp) => extras.add(sp)); (f as any).glow = g;
    }
    const k = f.spec.eyeGlow(i); const yaw = bodyYaw(f) ?? 0; const h = worldOf(f.head);
    const fwd = new THREE.Vector3(Math.sin(yaw), 0, Math.cos(yaw)); const side = new THREE.Vector3(fwd.z, 0, -fwd.x);
    const o = f.spec.eyeOffset ?? [0.085, 0.035, 0.032];
    g.forEach((sp, j) => {
      sp.position.copy(h).addScaledVector(fwd, o[0]).add(new THREE.Vector3(0, o[1], 0)).addScaledVector(side, j ? o[2] : -o[2]);
      sp.scale.setScalar(0.02 + 0.07 * k); (sp.material as THREE.SpriteMaterial).opacity = k; sp.visible = k > 0.01;
    });
  }
  const cam = shot.camera(u, anchors, i);
    camera.fov = cam.fov ?? 35; camera.position.set(...cam.pos);
    camera.up.set(0, 1, 0); camera.lookAt(new THREE.Vector3(...cam.target));
    if (cam.roll) camera.rotateZ(cam.roll);
    camera.updateProjectionMatrix();
    shot.perFrame?.(u, extras, ctx.scene, i);
    const transparent = (shot.stage ?? 'ring') === 'none';
    if (transparent) { ctx.scene.background = null; ctx.gl.setClearColor(0x000000, 0); }
    ctx.gl.setSize(W, H, false);
    ctx.gl.render(ctx.scene, camera);
    return ctx.gl.domElement.toDataURL('image/png');
  },
};

let setStageState: ((k: StageKey) => void) | null = null;
async function setStage(k: StageKey) {
  setStageState?.(k);
  await new Promise((r) => setTimeout(r, 120)); // let React commit the stage tree
}

// Copied from CombatArena3D.tsx TrainingLighting (not exported there).
function TrainingLighting({ p1Color, p2Color }: { p1Color: string; p2Color: string }) {
  return (<>
    <ambientLight intensity={0.3} color="#c8d0e0" />
    <directionalLight position={[0, 8, 4]} intensity={2.5} color="#fff8f0" castShadow />
    <directionalLight position={[-5, 4, 3]} intensity={0.8} color="#a0b8ff" />
    <directionalLight position={[0, 5, -6]} intensity={1.0} color="#ffffff" />
    <spotLight position={[-3.8, 6, 2]} intensity={1.5} color={p1Color} angle={0.4} penumbra={0.6} distance={12} decay={2} />
    <spotLight position={[3.8, 6, 2]} intensity={1.5} color={p2Color} angle={0.4} penumbra={0.6} distance={12} decay={2} />
  </>);
}

function StageSwitch() {
  const [k, setK] = useState<StageKey>('ring');
  setStageState = setK;
  const P1 = '#4aa3ff', P2 = '#ff3b30';
  // Same background/fog choices as CombatArena3D for the game stages.
  if (k === 'none') return (<>
    {/* RGBA mode for background smash-cut comps: no stage, a shadow catcher only. */}
    <mesh rotation={[-Math.PI / 2, 0, 0]} position={[0, RING_TOP + 0.001, 0]} receiveShadow>
      <planeGeometry args={[40, 40]} /><shadowMaterial opacity={0.45} />
    </mesh>
    <ambientLight intensity={0.35} color="#c8d0e0" />
    <directionalLight position={[2, 6, 5]} intensity={2.4} color="#fff4e0" castShadow shadow-mapSize-width={2048} shadow-mapSize-height={2048} shadow-camera-left={-6} shadow-camera-right={6} shadow-camera-top={6} shadow-camera-bottom={-6} />
    <directionalLight position={[-4, 3, -6]} intensity={2.2} color="#7fb4ff" />
    <directionalLight position={[5, 2, -4]} intensity={1.6} color="#ff5a3c" />
  </>);
  if (k === 'training') return (<>
    <color attach="background" args={['#050508']} /><fog attach="fog" args={['#050508', 18, 40]} />
    <TrainingLighting p1Color={P1} p2Color={P2} /><TrainingStage p1Color={P1} p2Color={P2} />
  </>);
  if (k === 'urban') return (<>
    <color attach="background" args={['#030305']} /><fogExp2 attach="fog" args={['#050508', 0.028]} />
    <UrbanNightStage p1Color={P1} p2Color={P2} />
  </>);
  // 'arena' = Stick-Up kit: the game's wrestling_ring in a dark arena (titantron/ramp/LEDs added per shot).
  if (k === 'arena') return (<>
    <color attach="background" args={['#030104']} /><fog attach="fog" args={['#030104', 26, 60]} />
    <ProceduralStage stageId={'wrestling_ring' as any} p1Color={'#ff2d95'} p2Color={'#c0c8d8'} seed="intro" />
    <spotLight position={[0, 9, 2]} angle={0.5} penumbra={0.6} intensity={90} distance={30} color="#fff0f6" castShadow />
  </>);
  // 'void' = the wrestling_ring with blacked-out surroundings (BLOCKOUT stand-in
  // for the canon Void Ring; not a game stage).
  if (k === 'void') return (<>
    <color attach="background" args={['#000000']} /><fog attach="fog" args={['#000000', 9, 22]} />
    <ProceduralStage stageId={'wrestling_ring' as any} p1Color={P1} p2Color={P2} seed="intro" />
    <spotLight position={[0, 9, 2]} angle={0.5} penumbra={0.6} intensity={120} distance={30} color="#fff4e0" castShadow />
    <directionalLight position={[-4, 3, -6]} intensity={1.6} color="#7fb4ff" />
  </>);
  // Any other key is a real StageConfig id, rendered exactly the way
  // CombatArena3D's default branch does (ProceduralStage + stage bg/fog).
  const id = (k === 'ring' ? 'wrestling_ring' : k) as any;
  const cfg = resolveStageConfig(id);
  return (<>
    <color attach="background" args={[cfg.bgColor]} />
    <fog attach="fog" args={[cfg.bgColor, 28, 70]} />
    <ProceduralStage stageId={id} p1Color={P1} p2Color={P2} seed="intro" />
    <spotLight position={[0, 9, 2]} angle={0.5} penumbra={0.6} intensity={120} distance={30} color="#fff4e0" castShadow />
    <directionalLight position={[-4, 3, -6]} intensity={1.6} color="#7fb4ff" />
    <directionalLight position={[1, 2.5, 6]} intensity={1.1} color="#ffe6cc" />
  </>);
}

function App() {
  return (
    <Canvas frameloop="never" dpr={1} shadows
      gl={{ antialias: true, preserveDrawingBuffer: true, alpha: true, premultipliedAlpha: false }}
      style={{ width: W, height: H }}
      onCreated={({ gl }) => { gl.setPixelRatio(1); gl.setSize(W, H, false); gl.toneMapping = THREE.ACESFilmicToneMapping; gl.toneMappingExposure = 1.15; }}>
      <StageSwitch />
      <Stash />
    </Canvas>
  );
}
createRoot(document.getElementById('root')!).render(<App />);
