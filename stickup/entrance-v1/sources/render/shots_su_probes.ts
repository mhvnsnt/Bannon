/** Stick-Up kit QA probes (clip previews + repair A/B). Not part of the cut. */
import type { ShotSpec, V3 } from './shots';
import * as THREE from 'three';
import { REPAIRED, ORIGINAL, keyRig } from './shots_su';
export const SU_PROBES: ShotSpec[] = [];
const SU_SHOTS = SU_PROBES;
// clip -> duration (s) for probe sampling
export const PROBE: Record<string, number> = {
  SHAZWALK: 0.9167, LOCO_STRUT: 2.9, WALK: 0.9167, LOCO_LIGHT: 2.2, LOCO_STALK: 2.35,
  TAUNT_ARMS_WIDE: 3.6, SPINNINGARMSSPREAD: 6.6667, JOHNSONWINPOSE: 2.6667,
  TAUNT_POINT: 3.1, TAUNT_CALLOUT: 3.25, RAINTRIGGER: 6, TAUNT_KOFIKINGSTON: 6, TAU_GAMEOVER: 4,
  TAU_DIVA: 5, TAU_GENERALFEMALE: 5, TAUNT: 6.5, TAUNT2: 6.3333,
  TAU_HEADCRACK: 5, RAPIDCHESTBEATING: 3,
  ZONE_CLIMB_A: 3.55, ZONE_CLIMB_B: 4.3, ZONE_PERCH_POSE: 3.45, ZONE_MIDROPE_POSE: 3.85,
  ASSISTEDCUTTER: 12, CODERED: 10, DDT: 5.7333, ASSISTEDDIVSENTON: 12, ZONE_DROP_A: 1.6, ZONE_DROP_B: 2.2, ZONE_DROP_C: 2.2,
  TAUNT_FLEX: 3.6, GRAFSTANCE: 1.58,
  TIGERWINPOSE: 3.0833, TIGERINTROPOSE: 3.75, TIGERINTROPOSE2: 3.75, JOHNSONINTROPOSE: 3.75, JOHNSONINTROPOSE2: 3.75, JOHNSONINTROPOSE3: 3.7083,
  HOUSE_DANCING: 21.3667, DANCING_RUNNING_MAN: 10.8333, BIG_JUMP: 2.3667, GRAFINTRO: 3.0417, ZONE_OVER_TOP_IN: 1.55, DANCING: 8.1,
  UAL2_vendor_quaternius_ual_2_Unreal_Godot_UAL2_Standard_Consume: 1.3333, UAL2_vendor_quaternius_ual_2_Unreal_Godot_UAL2_Standard_Yes: 2.5,
  UAL1_vendor_quaternius_ual_1_Godot_AnimationLibrary_Godot_Standard_Pistol_Aim_Neutral: 0.1667,
  UAL1_vendor_quaternius_ual_1_Godot_AnimationLibrary_Godot_Standard_Walk_Formal_Loop: 1.3333,
};
// dashes are not valid in TS object keys above; map back to file names
const fileOf = (k: string) => k.replace('quaternius_ual_', 'quaternius-ual-').replace('Unreal_Godot', 'Unreal-Godot');
const NPF = 8;
for (const c of Object.keys(PROBE)) SU_SHOTS.push({ id: 'SUP_' + c, frames: NPF, kind: 'ENG', stage: 'ring',
  time: (i) => (0.03 + 0.94 * i / (NPF - 1)) * PROBE[c],
  fighters: [{ model: REPAIRED, clip: fileOf(c), pos: [0, 0, 0], faceTo: [0, 0, 3], faceAt: 0.05 }],
  camera: (u, a) => ({ pos: [a[0].hips.x + 1.2, a[0].hips.y + 0.35, a[0].hips.z + 3.0], target: [a[0].hips.x, a[0].hips.y + 0.1, a[0].hips.z], fov: 45 }) });
// Repair-mode A/B probes: which load path gives clean arms/shoulders.
export const AB_CLIPS: [string, number][] = [['JOHNSONINTROPOSE', 2.8], ['DANCING', 2.0], ['TAUNT_ARMS_WIDE', 1.8], ['TAUNT_POINT', 1.5]];
for (const [mname, model] of [['REP', REPAIRED], ['ORIG', ORIGINAL]] as const)
  for (const rep of ['none', 'skin', 'all'] as const)
    SU_SHOTS.push({ id: `SUAB_${mname}_${rep}`, frames: AB_CLIPS.length, kind: 'ENG', stage: 'ring',
      time: (i) => AB_CLIPS[i][1],
      fighters: AB_CLIPS.map(([c], k) => ({ model, repair: rep, clip: c, pos: [0, 0, 0] as V3, faceTo: [0, 0, 3] as V3, faceAt: 0.05, visible: (i: number) => i === k })),
      setupScene: (x) => keyRig(x),
      camera: () => ({ pos: [1.0, 1.4, 3.4], target: [0, 1.05, 0], fov: 42 }) });
function _unused_keyRig(x: THREE.Group, k = 1) {
  const key = new THREE.DirectionalLight('#ffe9f2', 2.2 * k); key.position.set(2.5, 3.5, 5); x.add(key);
  const fill = new THREE.DirectionalLight('#ff4fa3', 1.2 * k); fill.position.set(-4, 2, 2); x.add(fill);
  const rim = new THREE.DirectionalLight('#c9d6ff', 2.0 * k); rim.position.set(0, 4, -5); x.add(rim);
}
for (const k of [1.8, 2.2, 2.8, 3.5])
  SU_SHOTS.push({ id: `SUAB_REP_cull${String(k).replace('.', 'p')}`, frames: AB_CLIPS.length, kind: 'ENG', stage: 'ring',
    time: (i) => AB_CLIPS[i][1],
    fighters: AB_CLIPS.map(([c], j) => ({ model: REPAIRED, repair: 'skin' as const, webCull: k, clip: c, pos: [0, 0, 0] as V3, faceTo: [0, 0, 3] as V3, faceAt: 0.05, visible: (i: number) => i === j })),
    setupScene: (x) => keyRig(x),
    camera: () => ({ pos: [1.0, 1.4, 3.4], target: [0, 1.05, 0], fov: 42 }) });
for (const cull of [0, 2.2])
  SU_SHOTS.push({ id: `SUAB_REP_armfix_c${String(cull).replace('.', 'p')}`, frames: AB_CLIPS.length, kind: 'ENG', stage: 'ring',
    time: (i) => AB_CLIPS[i][1],
    fighters: AB_CLIPS.map(([c], j) => ({ model: REPAIRED, repair: 'skin' as const, armFix: true, webCull: cull || undefined, clip: c, pos: [0, 0, 0] as V3, faceTo: [0, 0, 3] as V3, faceAt: 0.05, visible: (i: number) => i === j })),
    setupScene: (x) => keyRig(x),
    camera: () => ({ pos: [1.0, 1.4, 3.4], target: [0, 1.05, 0], fov: 42 }) });
