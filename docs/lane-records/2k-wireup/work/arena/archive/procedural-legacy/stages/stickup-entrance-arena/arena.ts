// ARCHIVED COPY — REFERENCE ONLY. Bannon's old procedural content, kept so it can always be revisited.
// Original repo path: stages/stickup-entrance-arena/arena.ts
// Archived 2026-11-18 into archive/procedural-legacy/ (see README.md there). Do not import this copy into the game.
// NOTE: one character fixed vs the original — the original doc comment contains 'render*/', which
// closes the comment early and breaks parsing. The copy says 'render/' instead. Nothing else changed.

/** STICK UP entrance arena: reusable stage dressing, lifted unchanged from the v1/v2 entrance kit
 *  (game-kits/bannon-ottr/entrance/stick-up/build/render/src/shots_su.ts). It covers the titantron, frame, LED pillars,
 *  ramp, stage deck, floor, a crowd silhouette ring, 4 moving spots and the key/fill/rim rig.
 *  The ring itself comes from the game's ProceduralStage 'arena' preset (brutalfistgrokversionten
 *  src/.../ProceduralStage), which the kit loads with stage:'arena'.
 *  Usage: import { arena, arenaTick, setArenaTexRoot } from './arena';
 *         setArenaTexRoot('<url of this folder>/'); arena(group, 'tron_emblem.png', 1);
 *         each frame: arenaTick(group, seconds, beatTimes, gain); */
import * as THREE from 'three';
let TEX = './';
export function setArenaTexRoot(url: string) { TEX = url; }
const pulse = (t: number, beats: number[], decay = 0.12) => beats.reduce((v, b) => (t >= b ? Math.max(v, Math.exp(-(t - b) / decay)) : v), 0);
export function keyRig(x: THREE.Group, k = 1) {
  const key = new THREE.DirectionalLight('#ffe9f2', 2.2 * k); key.position.set(2.5, 3.5, 5); x.add(key);
  const fill = new THREE.DirectionalLight('#ff4fa3', 1.2 * k); fill.position.set(-4, 2, 2); x.add(fill);
  const rim = new THREE.DirectionalLight('#c9d6ff', 2.0 * k); rim.position.set(0, 4, -5); x.add(rim);
}
// ─────────────── arena dressing: titantron, ramp, LED pillars, moving spots ───────────────
export const TRON_Z = -17, RAMP_Z0 = -15.5, RAMP_Z1 = -4.9;
let tronMat: THREE.MeshBasicMaterial | null = null; const texCache: Record<string, THREE.Texture> = {};
function tex(name: string) { if (!texCache[name]) { const t = new THREE.TextureLoader().load(TEX + name); t.colorSpace = THREE.SRGBColorSpace; texCache[name] = t; } return texCache[name]; }
export function arena(x: THREE.Group, tronTex = 'tron_emblem.png', light = 1) {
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
export function arenaTick(x: THREE.Group, t: number, beats: number[], tronGain = 1) {
  const sp = (x as any).__spots as THREE.SpotLight[] | undefined;
  if (sp) sp.forEach((s, i) => { s.target.position.set(Math.sin(t * 1.3 + i * 1.7) * 6, 0, -8 + Math.cos(t * 0.9 + i) * 6); });
  if (tronMat) { const p = pulse(t, beats, 0.18); tronMat.color.setScalar(tronGain * (0.75 + 0.6 * p)); }
}
