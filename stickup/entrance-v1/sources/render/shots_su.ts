/** Stick-Up entrance kit — production ENG shots. Timing comes from ../../edl/edl.json (generated from the
 *  beat grid by edl/gen_edl.py), so swapping the beat file re-times every shot. Local time t is seconds from
 *  the shot's first frame; HIT(name) gives a beat time in the same local clock. */
import type { ShotSpec, V3, FighterSpec } from './shots';
import type { PoseKey } from './main';
import * as THREE from 'three';
import { lerp, ease, easeOut, easeIn, lv, orbit, add, clamp01, shake } from './camkit';
import EDL from '../../edl/edl.json';
export const REPAIRED = '/@fs/workspace/rig-repair/sources/bannon/assets/models/STICKUP_repaired.glb';
export const ORIGINAL = 'STICKUP.glb'; // /workspace/vten-main-audit/public/models/STICKUP.glb (same sha as Bannon main)
export const OPP = 'NPC_FINXSSE.glb'; // roster NPC (not a headliner) as the opponent
const TEX = '/@fs/workspace/game-kits/bannon-ottr/entrance/stick-up/build/tex/';
export const SU_SHOTS: ShotSpec[] = [];
const HANDLE = 6; // extra frames rendered after each shot (safety for re-timing rounding)
const shot = (id: string) => (EDL as any).shots.find((s: any) => s.id === id);
const hitT = (id: string, name: string, k = 0) => { const h = (EDL as any).hits[name]; const t = Array.isArray(h) ? h[k].t : h.t; return t - shot(id).t0; };
const beatsIn = (id: string) => { const s = shot(id); return ((EDL as any).beat_times as number[]).filter((t) => t >= s.t0 - 1e-6 && t < s.t1 + 0.5).map((t) => t - s.t0); };
const pulse = (t: number, beats: number[], decay = 0.12) => beats.reduce((v, b) => (t >= b ? Math.max(v, Math.exp(-(t - b) / decay)) : v), 0);
const win = (t: number, a: number, b: number, r = 0.15) => clamp01((t - a) / r) * clamp01((b - t) / r);
export function keyRig(x: THREE.Group, k = 1) {
  const key = new THREE.DirectionalLight('#ffe9f2', 2.2 * k); key.position.set(2.5, 3.5, 5); x.add(key);
  const fill = new THREE.DirectionalLight('#ff4fa3', 1.2 * k); fill.position.set(-4, 2, 2); x.add(fill);
  const rim = new THREE.DirectionalLight('#c9d6ff', 2.0 * k); rim.position.set(0, 4, -5); x.add(rim);
}
// ─────────────── arena dressing: titantron, ramp, LED pillars, moving spots ───────────────
const TRON_Z = -17, RAMP_Z0 = -15.5, RAMP_Z1 = -4.9;
let tronMat: THREE.MeshBasicMaterial | null = null; const texCache: Record<string, THREE.Texture> = {};
function tex(name: string) { if (!texCache[name]) { const t = new THREE.TextureLoader().load(TEX + name); t.colorSpace = THREE.SRGBColorSpace; texCache[name] = t; } return texCache[name]; }
tex('tron_emblem.png'); tex('tron_name.png'); // preload at page load so frame 0 never shows an empty screen
function arena(x: THREE.Group, tronTex = 'tron_emblem.png', light = 1) {
  tronMat = new THREE.MeshBasicMaterial({ map: tex(tronTex), toneMapped: false });
  const screen = new THREE.Mesh(new THREE.PlaneGeometry(14.2, 8), tronMat); screen.position.set(0, 5.2, TRON_Z); x.add(screen);
  const frame = new THREE.Mesh(new THREE.BoxGeometry(15, 8.8, 0.4), new THREE.MeshStandardMaterial({ color: '#0c0c10', metalness: 0.6, roughness: 0.4 })); frame.position.set(0, 5.2, TRON_Z - 0.25); x.add(frame);
  const led = new THREE.MeshBasicMaterial({ color: '#ff2d95', toneMapped: false });
  for (const sx of [-1, 1]) {
    const p = new THREE.Mesh(new THREE.BoxGeometry(0.5, 9, 0.5), led); p.position.set(sx * 8.2, 4.5, TRON_Z + 0.2); x.add(p);
    const strip = new THREE.Mesh(new THREE.BoxGeometry(0.06, 0.06, RAMP_Z1 - RAMP_Z0), led); strip.position.set(sx * 1.3, 0.1, (RAMP_Z0 + RAMP_Z1) / 2); x.add(strip);
  }
  const ramp = new THREE.Mesh(new THREE.BoxGeometry(2.6, 0.8, RAMP_Z1 - RAMP_Z0), new THREE.MeshStandardMaterial({ color: '#141218', roughness: 0.55, metalness: 0.2 }));
  ramp.position.set(0, 0.08 - 0.4, (RAMP_Z0 + RAMP_Z1) / 2); ramp.receiveShadow = true; x.add(ramp);
  const stage = new THREE.Mesh(new THREE.BoxGeometry(14, 0.8, 3), ramp.material); stage.position.set(0, 0.08 - 0.4, TRON_Z + 1.6); x.add(stage);
  const floor = new THREE.Mesh(new THREE.PlaneGeometry(80, 80), new THREE.MeshStandardMaterial({ color: '#060508', roughness: 0.9 })); floor.rotation.x = -Math.PI / 2; floor.position.y = -0.7; x.add(floor);
  // crowd barricade silhouettes + random camera-flash points
  const crowdMat = new THREE.MeshStandardMaterial({ color: '#0b0a0e', roughness: 1 });
  for (let k = 0; k < 120; k++) { const a = (k / 120) * Math.PI * 2; const r = 10 + (k * 37 % 5); const c = new THREE.Mesh(new THREE.CapsuleGeometry(0.22, 0.8, 3, 6), crowdMat);
    const px = Math.sin(a) * r, pz = Math.cos(a) * r; if (pz < -9 && Math.abs(px) < 6) continue; c.position.set(px, 0, pz); x.add(c); }
  const spots: THREE.SpotLight[] = [];
  for (const [i, c] of (['#ff2d95', '#ffffff', '#ff2d95', '#c9d6ff'] as const).entries()) {
    const s = new THREE.SpotLight(c, 160 * light, 40, 0.18, 0.5, 1.4); s.position.set(-6 + i * 4, 11, TRON_Z + 3); s.target.position.set(0, 0, -8); x.add(s, s.target); spots.push(s);
  }
  (x as any).__spots = spots;
  keyRig(x, light);
}
function arenaTick(x: THREE.Group, t: number, beats: number[], tronGain = 1) {
  const sp = (x as any).__spots as THREE.SpotLight[] | undefined;
  if (sp) sp.forEach((s, i) => { s.target.position.set(Math.sin(t * 1.3 + i * 1.7) * 6, 0, -8 + Math.cos(t * 0.9 + i) * 6); });
  if (tronMat) { const p = pulse(t, beats, 0.18); tronMat.color.setScalar(tronGain * (0.75 + 0.6 * p)); }
}
// ─────────────── pose keys (hand-keyed; owner approved keyframing missing taunts/finishers) ───────────────
type K = PoseKey[];
const FIGHTER: Partial<FighterSpec> = { model: REPAIRED, repair: 'skin', armFix: true, webCull: 2.2 };
const gunsPose = (w: number, pump: number): K => [   // finger guns: both arms forward at the crowd, pump on beats (hand POSE, no prop)
  { aim: { seg: 'armR', dir: [0.35, 0.05 + 0.25 * pump, 1], w } }, { aim: { seg: 'foreR', dir: [0.15, 0.15 + 0.3 * pump, 1], w } }, { aim: { seg: 'handR', dir: [0.1, 0.2 + 0.3 * pump, 1], w } },
  { aim: { seg: 'armL', dir: [-0.35, 0.05 + 0.25 * pump, 1], w } }, { aim: { seg: 'foreL', dir: [-0.15, 0.15 + 0.3 * pump, 1], w } }, { aim: { seg: 'handL', dir: [-0.1, 0.2 + 0.3 * pump, 1], w } },
  { rot: { bone: 'Head', axis: 'f', deg: 12 * w } }, { rot: { bone: 'Spine1', axis: 'r', deg: -6 * w * pump } }];
const crucifixPose = (w: number): K => [
  { aim: { seg: 'armR', dir: [1, 0.12, 0.05], w } }, { aim: { seg: 'foreR', dir: [1, 0.16, 0.0], w } }, { aim: { seg: 'handR', dir: [1, 0.18, 0], w } },
  { aim: { seg: 'armL', dir: [-1, 0.12, 0.05], w } }, { aim: { seg: 'foreL', dir: [-1, 0.16, 0.0], w } }, { aim: { seg: 'handL', dir: [-1, 0.18, 0], w } },
  { rot: { bone: 'Spine2', axis: 'r', deg: 10 * w } }, { rot: { bone: 'Neck', axis: 'r', deg: 18 * w } }, { rot: { bone: 'Head', axis: 'r', deg: 16 * w } }];
const kissPose = (toMouth: number, release: number): K => {  // right hand to mouth, then thrown out to the crowd
  const w = Math.max(toMouth, release);
  const k: K = [{ aim: { seg: 'armR', dir: [0.35, -0.1 + 0.9 * release, 0.75], w } }];
  if (release < 0.02) k.push({ aim: { seg: 'foreR', dir: 'mouth', w: toMouth } }, { rot: { bone: 'Head', axis: 'r', deg: -8 * toMouth } });
  else k.push({ aim: { seg: 'foreR', dir: [0.4, 0.5, 1], w: release } }, { aim: { seg: 'handR', dir: [0.4, 0.55, 1], w: release } }, { rot: { bone: 'Head', axis: 'r', deg: 10 * release } });
  return k;
};
const whipPose = (t: number, beats: number[], amp = 1): K => { // dread whip: head/neck snap down on each beat, flick back up
  const ph = beats.reduce((v, b) => (t >= b ? t - b : v), 9); const snap = ph < 9 ? Math.exp(-ph / 0.11) : 0; const nod = Math.sin(t * Math.PI * 2 * 1.1);
  return [{ rot: { bone: 'Spine1', axis: 'r', deg: -14 * amp * snap } }, { rot: { bone: 'Spine2', axis: 'r', deg: -12 * amp * snap } },
    { rot: { bone: 'Neck', axis: 'r', deg: (-32 * snap + 22 * (1 - snap)) * amp } }, { rot: { bone: 'Head', axis: 'r', deg: (-28 * snap + 18 * (1 - snap)) * amp } },
    { rot: { bone: 'Head', axis: 'f', deg: 14 * nod * amp } }];
};
// ─────────────── shots ───────────────
const S = (id: string, spec: Omit<ShotSpec, 'id' | 'frames' | 'kind'>) => { const s = shot(id); if (!s) throw new Error('EDL missing ' + id); SU_SHOTS.push({ id, frames: s.frames + HANDLE, kind: 'ENG', ...spec } as ShotSpec); };
const hp = (a: any): V3 => [a.hips.x, a.hips.y, a.hips.z]; const hd = (a: any): V3 => [a.head.x, a.head.y, a.head.z];
const TOP: V3 = [0, 0, -14.6];            // top of the ramp, in front of the titantron
const IN: V3 = [0, 0, 0.3];               // ring centre mark
// S1A cold open: titantron emblem, slow push from the ring
{ const id = 'SU_S1A_TRON'; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 0.6), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B, Math.min(1, i / 50)),
    camera: (u) => ({ pos: [lerp(-2.5, -0.8, ease(u)), lerp(2.2, 3.0, u), lerp(2.5, -4.5, ease(u))], target: [0, lerp(3.6, 4.6, u), TRON_Z], fov: 40 }) }); }
// S1B titantron name reveal (lower third composited in post)
{ const id = 'SU_S1B_NAME'; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_name.png', 0.6), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    camera: (u) => ({ pos: [lerp(1.6, 0.4, ease(u)), lerp(3.4, 4.4, u), lerp(-5.0, -8.5, ease(u))], target: [0, 5.2, TRON_Z], fov: 50, roll: lerp(0.03, -0.015, u) }) }); }
// S1C silhouette at the top of the ramp (graded to silhouette in post)
{ const id = 'SU_S1C_SIL'; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 0.35),
    perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B, 1.3),
    fighters: [{ ...FIGHTER, clip: 'GRAFSTANCE', loop: true, pos: TOP, faceTo: [0, 0, 0] } as FighterSpec],
    camera: (u, a) => ({ pos: [lerp(0.6, 0.2, u), lerp(0.7, 0.9, u), TOP[2] + lerp(6.0, 4.2, ease(u))], target: add(hp(a[0]), [0, 0.5, 0]), fov: 38 }) }); }
// walk: WALK (game bake, 0.9167 s cycle) down the ramp; speed ~ SHAZWALK's 1.016 m/s (stride_speed.json) - estimate
const WALK_V = 1.0; const W0 = shot('SU_S2A_WALK').t0;
const walkZ = (gt: number) => TOP[2] + 0.4 + WALK_V * Math.max(0, gt - W0);
const walkSpec = (id: string): FighterSpec => { const t0 = shot(id).t0; return { ...FIGHTER, clip: 'WALK', loop: true, clipStart: t0 - W0, pos: [0, 0, walkZ(t0)], posAt: (t) => [0, 0, walkZ(t0 + t)], faceTo: [0, 0, 10] } as FighterSpec; };
{ const id = 'SU_S2A_WALK'; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_name.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B), fighters: [walkSpec(id)],
    camera: (u, a) => { const h = hp(a[0]); return { pos: [lerp(0.9, 0.5, u), lerp(0.35, 0.55, u), h[2] + lerp(2.6, 2.2, u)], target: add(h, [0, lerp(0.35, 0.55, u), 0]), fov: 44 }; } }); }
{ const id = 'SU_S2B_SIDE'; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_name.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B), fighters: [walkSpec(id)],
    camera: (u, a) => { const h = hp(a[0]); return { pos: [h[0] + 3.4, 1.15, h[2] + lerp(-0.6, 0.6, u)], target: add(h, [0, 0.2, 0]), fov: 40 }; } }); }
{ const id = 'SU_S2C_BACK'; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_name.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B), fighters: [walkSpec(id)],
    camera: (u, a) => { const h = hp(a[0]); const hh = hd(a[0]); return { pos: [lerp(-0.7, 0.5, u), hh[1] + 0.15, h[2] - lerp(1.2, 1.5, u)], target: [hh[0], hh[1] - 0.1, hh[2] + 3], fov: 46 }; } }); }
{ const id = 'SU_S2D_CLOSE'; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_name.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [{ ...FIGHTER, clip: 'WALK', loop: true, clipStart: 0.3, pos: [0, 0, IN[2] - 1.0], posAt: (t) => [0, 0, IN[2] - 1.0 + Math.min(1.0, t * 0.8)], faceTo: [0, 0, 10] } as FighterSpec],
    camera: (u, a) => { const hh = hd(a[0]); return { pos: [hh[0] + lerp(-0.9, -0.5, u), hh[1] - 0.25, hh[2] + lerp(1.4, 1.1, u)], target: add(hh, [0, -0.32, 0]), fov: 40 }; } }); }
// taunts in the ring, facing the hard cam (+Z)
const tauntBase = (id: string, pose: (t: number) => K, clip = 'GRAFSTANCE'): FighterSpec => ({ ...FIGHTER, clip, loop: true, pos: IN, faceTo: [0, 0, 10], pose } as FighterSpec);
{ const id = 'SU_S3A_GUNS'; const B = beatsIn(id); const g0 = hitT(id, 'guns', 0);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_name.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [tauntBase(id, (t) => gunsPose(ease((t - (g0 - 0.35)) / 0.3), pulse(t, B.filter((b) => b >= g0 - 0.01), 0.16)))],
    camera: (u, a) => { const h = hp(a[0]); return { pos: [lerp(-1.6, -0.9, u), 1.25, IN[2] + lerp(2.6, 2.2, ease(u))], target: add(h, [0, 0.45, 0]), fov: 42 }; } }); }
{ const id = 'SU_S3B_CRUCIFIX'; const B = beatsIn(id); const c0 = hitT(id, 'crucifix');
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [tauntBase(id, (t) => crucifixPose(easeOut((t - (c0 - 0.25)) / 0.25)))],
    camera: (u, a) => { const h = hp(a[0]); return { pos: orbit([h[0], 0, h[2]], lerp(3.0, 2.6, u), lerp(-0.35, 0.3, ease(u)), lerp(0.35, 0.5, u)), target: add(h, [0, 0.55, 0]), fov: 46 }; } }); }
{ const id = 'SU_S3C_KISS'; const B = beatsIn(id); const k0 = hitT(id, 'kiss');
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_name.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [tauntBase(id, (t) => kissPose(t < k0 ? ease((t - 0.1) / 0.45) : 0, t >= k0 ? easeOut((t - k0) / 0.18) * (1 - 0.6 * ease((t - k0 - 0.9) / 0.6)) : 0))],
    camera: (u, a) => { const hh = hd(a[0]); return { pos: [hh[0] + lerp(0.9, 0.6, u), hh[1] - 0.1, hh[2] + lerp(1.8, 1.5, u)], target: add(hh, [0, -0.2, 0]), fov: 40 }; } }); }
{ const id = 'SU_S3D_WHIP'; const B = beatsIn(id); const W = ((EDL as any).hits.whip as any[]).map((h) => h.t - shot(id).t0);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [tauntBase(id, (t) => whipPose(t, W, 1.0))],
    camera: (u, a, i) => { const hh = hd(a[0]); const j = shake(i, 0.02); return { pos: add([hh[0] + lerp(-1.3, 1.3, u), hh[1] - 0.05, hh[2] + 1.9], j), target: add(hh, [0, -0.35, 0]), fov: 44 }; } }); }
// Twisted Faith: opponent (generic base wrestler) bent over at the ring centre
const OPP_POS: V3 = [0, 0, -0.55];
{ const id = 'SU_S4A_SHUFFLE'; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [{ ...FIGHTER, clip: 'DANCING_RUNNING_MAN', clipStart: 2.0, pos: IN, faceTo: [0, 0, -10] } as FighterSpec,
      { model: OPP, armFix: true, webCull: 2.2, clip: 'INJURED_HURTING_IDLE', loop: true, pos: [0, 0, -1.4], posAt: (t) => [0, 0, -1.4 + t * 0.4], faceTo: [0, 0, 10] }],
    camera: (u, a) => ({ pos: [lerp(2.6, 2.1, u), 1.0, lerp(0.8, -0.2, u)], target: [0, 1.0, -0.5], fov: 42 }) }); }
{ const id = 'SU_S4B_TF'; const T = shot(id).t1 - shot(id).t0; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [{ ...FIGHTER, clip: 'GRAFSTANCE', loop: true, pos: [0, 0, 0.15], faceTo: [0, 0, -10], ground: false,
        pose: (t) => { const lock = ease(t / 0.4); const drop = easeIn((t - (T - 0.45)) / 0.45);
          return [{ aim: { seg: 'armR', dir: [-0.2, 0.0, 1], w: lock } }, { aim: { seg: 'foreR', dir: [-1, 0.1, 0.4], w: lock } }, { aim: { seg: 'armL', dir: [-0.6, 0.2, 0.6], w: lock } },
            { rot: { bone: 'Spine1', axis: 'r', deg: -20 * lock } }, { rot: { bone: 'legR', axis: 'r', deg: -70 * drop } }, { rot: { bone: 'legL', axis: 'r', deg: -70 * drop } }]; },
        rootRot: (t) => { const tw = ease((t - 0.45) / (T - 0.9)); const drop = easeIn((t - (T - 0.45)) / 0.45); return { yaw: 200 * tw, pitch: -35 * drop, pivot: 0.9 }; },
        posAt: (t) => [0, -0.5 * easeIn((t - (T - 0.45)) / 0.45), 0.15] } as FighterSpec,
      { model: OPP, armFix: true, webCull: 2.2, clip: 'INJURED_HURTING_IDLE', loop: true, pos: OPP_POS, faceTo: [0, 0, 10], ground: false,
        pose: (t) => [{ rot: { bone: 'Spine', axis: 'r', deg: -35 } }, { rot: { bone: 'Spine1', axis: 'r', deg: -20 } }],
        rootRot: (t) => ({ pitch: 75 * easeIn((t - (T - 0.4)) / 0.4), pivot: 0.05 }) }],
    camera: (u, a) => ({ pos: orbit([0, 0, -0.2], lerp(3.2, 2.7, u), lerp(1.9, 1.2, ease(u)), lerp(1.3, 0.8, u)), target: [0, lerp(1.25, 0.8, u), -0.2], fov: 42 }) }); }
{ const id = 'SU_S4C_TFHIT'; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [{ ...FIGHTER, clip: 'GRAFSTANCE', loop: true, pos: [0, -0.5, 0.15], faceTo: [0, 0, -10], ground: false,
        pose: () => [{ rot: { bone: 'legR', axis: 'r', deg: -70 } }, { rot: { bone: 'legL', axis: 'r', deg: -70 } }, { aim: { seg: 'armR', dir: [0.6, -0.4, 0.2], w: 0.8 } }, { aim: { seg: 'armL', dir: [-0.6, -0.4, 0.2], w: 0.8 } }],
        rootRot: () => ({ yaw: 200, pitch: -35, pivot: 0.9 }) } as FighterSpec,
      { model: OPP, armFix: true, webCull: 2.2, clip: 'INJURED_HURTING_IDLE', pos: OPP_POS, faceTo: [0, 0, 10], ground: false, rootRot: () => ({ pitch: 88, pivot: 0.05 }) }],
    camera: (u, a, i) => { const j = shake(i, 0.06 * Math.exp(-i / 6)); return { pos: add([lerp(-1.4, -2.4, easeOut(u)), lerp(0.35, 0.9, u), lerp(1.5, 2.6, easeOut(u))], j), target: [0, 0.35, -0.3], fov: 44 }; } }); }
// turnbuckle climb + perch (corner at -X,-Z) and Swanton onto the opponent lying supine
const CORNER: V3 = [-3.62, 0, -3.62]; const DIAG: V3 = [Math.SQRT1_2, 0, Math.SQRT1_2]; const PERCH_Y = 1.32;
const LAND: V3 = [-1.55, 0, -1.55];
const oppSupine: FighterSpec = { model: OPP, armFix: true, webCull: 2.2, clip: 'INJURED_HURTING_IDLE', pos: [-1.35, 0.1, -1.75], faceTo: [-1.35 + 10, 0, -1.75], ground: false, rootRot: () => ({ pitch: -88, pivot: 0.05 }) };
{ const id = 'SU_S4D_CLIMB'; const T = shot(id).t1 - shot(id).t0; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [{ ...FIGHTER, clip: 'ZONE_CLIMB_A', clipTime: (t) => (t / T) * 3.4, pos: add(CORNER, [0.55, 0, 0.55]), faceTo: [-10, 0, -10],
        posAt: (t) => { const k = ease(t / T); return [CORNER[0] + 0.55 - 0.3 * k, PERCH_Y * k, CORNER[2] + 0.55 - 0.3 * k]; } } as FighterSpec, oppSupine],
    camera: (u, a) => { const h = hp(a[0]); return { pos: [h[0] + lerp(2.6, 2.2, u), lerp(0.9, 1.9, u), h[2] + lerp(1.2, 1.8, u)], target: add(h, [0, 0.3, 0]), fov: 44 }; } }); }
{ const id = 'SU_S4E_PERCH'; const B = beatsIn(id); const p0 = hitT(id, 'perch_arms');
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [{ ...FIGHTER, clip: 'GRAFSTANCE', loop: true, pos: add(CORNER, [0.25, PERCH_Y, 0.25]), faceTo: [10, 0, 10], pose: (t) => crucifixPose(easeOut((t - p0 + 0.1) / 0.25)) } as FighterSpec, oppSupine],
    camera: (u, a) => { const h = hp(a[0]); return { pos: [h[0] + lerp(1.7, 2.0, u), lerp(0.9, 0.7, u), h[2] + lerp(1.3, 1.0, u)], target: add(h, [0, 0.4, 0]), fov: 46 }; } }); }
{ const id = 'SU_S4F_AIR'; const T = shot(id).t1 - shot(id).t0; const B = beatsIn(id);
  const P0 = add(CORNER, [0.25, PERCH_Y, 0.25]);
  const path = (t: number): V3 => { const u = clamp01(t / T); const xz = lv(P0, LAND, ease(u)); return [xz[0], lerp(PERCH_Y, 0.18, u) + 4 * 0.9 * u * (1 - u), xz[2]]; };
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [{ ...FIGHTER, clip: 'GRAFSTANCE', loop: true, pos: P0, posAt: path, faceTo: [10, 0, 10], ground: false,
        pose: (t) => { const u = clamp01(t / T); const swan = win(u, 0.05, 0.62, 0.12); const tuck = ease((u - 0.6) / 0.3);
          return [...crucifixPose(swan), { rot: { bone: 'legR', axis: 'r', deg: -60 * tuck } }, { rot: { bone: 'legL', axis: 'r', deg: -60 * tuck } }, { rot: { bone: 'kneeR', axis: 'r', deg: 70 * tuck } }, { rot: { bone: 'kneeL', axis: 'r', deg: 70 * tuck } }]; },
        rootRot: (t) => ({ pitch: 268 * Math.pow(ease(clamp01(t / T)), 1.3), pivot: 1.0 }) } as FighterSpec, oppSupine],
    camera: (u, a) => { const h = hp(a[0]); return { pos: [lerp(-0.6, 0.2, u), lerp(2.2, 1.0, u), lerp(-0.2, 0.4, u)], target: add(h, [0, 0.0, 0]), fov: lerp(48, 54, u) }; } }); }
{ const id = 'SU_S4G_SWHIT'; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 1.0), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [{ ...FIGHTER, clip: 'GRAFSTANCE', pos: [LAND[0], 0.18, LAND[2]], faceTo: [10, 0, 10], ground: false,
        pose: () => [{ rot: { bone: 'legR', axis: 'r', deg: -55 } }, { rot: { bone: 'legL', axis: 'r', deg: -55 } }, { rot: { bone: 'kneeR', axis: 'r', deg: 40 } }, { rot: { bone: 'kneeL', axis: 'r', deg: 40 } }, { aim: { seg: 'armR', dir: [1, 0, -0.2], w: 0.9 } }, { aim: { seg: 'armL', dir: [-1, 0, -0.2], w: 0.9 } }],
        rootRot: () => ({ pitch: 268, pivot: 1.0 }) } as FighterSpec, oppSupine],
    camera: (u, a, i) => { const j = shake(i, 0.08 * Math.exp(-i / 7)); return { pos: add([LAND[0] + lerp(0.3, 0.6, u), lerp(3.4, 5.2, easeOut(u)), LAND[2] + lerp(0.9, 1.6, u)], j), target: [LAND[0] + 0.1, 0.2, LAND[2] - 0.1], fov: 46 }; } }); }
// wild-energy close-up: dread whip on every beat, tight
{ const id = 'SU_S5_CLOSE'; const B = beatsIn(id);
  S(id, { stage: 'arena', setupScene: (x) => arena(x, 'tron_emblem.png', 1.2), perFrame: (u, x, sc, i) => arenaTick(x, i / 30, B),
    fighters: [tauntBase(id, (t) => whipPose(t, B, 0.8))],
    camera: (u, a, i) => { const hh = hd(a[0]); return { pos: add([hh[0] + lerp(0.5, -0.4, ease(u)), hh[1] - 0.05, hh[2] + lerp(0.95, 0.75, u)], shake(i, 0.012)), target: add(hh, [0, -0.06, 0]), fov: 38 }; } }); }
// title-card stills (transparent): crucifix hero pose
for (const [id, fov, dist] of [['SU_CARD_STILL', 34, 3.3], ['SU_CARD_STILL_V', 40, 3.6]] as const)
  SU_SHOTS.push({ id, frames: 1, kind: 'ENG', stage: 'none', time: () => 0.6,
    fighters: [{ ...FIGHTER, clip: 'GRAFSTANCE', pos: [0, 0, 0], faceTo: [0.3, 0, 1], faceAt: 0.6, pose: () => crucifixPose(1) } as FighterSpec],
    camera: () => ({ pos: [0.5, 1.05, dist], target: [0, 1.0, 0], fov }) });
// Proof pair: ORIGINAL vs REPAIRED on the same crucifix taunt frame, identical load path (no kit fixes) + the kit's fixed render
for (const [id, model, fix] of [['PROOF_ORIG', ORIGINAL, false], ['PROOF_REP', REPAIRED, false], ['PROOF_REP_KITFIX', REPAIRED, true]] as const)
  SU_SHOTS.push({ id, frames: 1, kind: 'ENG', stage: 'ring', time: () => 0.6,
    fighters: [{ model, repair: 'skin', armFix: fix, webCull: fix ? 2.2 : undefined, clip: 'GRAFSTANCE', pos: [0, 0, 0], faceTo: [0, 0, 3], faceAt: 0.6, pose: () => crucifixPose(1) } as FighterSpec],
    setupScene: (x) => keyRig(x), camera: () => ({ pos: [0.9, 1.45, 2.6], target: [0, 1.25, 0], fov: 40 }) });
