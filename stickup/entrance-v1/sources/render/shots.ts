import { SU_SHOTS } from './shots_su';
import { SU_PROBES } from './shots_su_probes';
import * as THREE from 'three';
export type V3 = [number, number, number];
export type FighterSpec = {
  /** load-time repairs: all (game default) | skin (no distant rebind) | none */
  repair?: "all" | "skin" | "none";
  model: string; clip?: string; pos?: V3; yaw?: number; scale?: number;
  clipStart?: number; clipRate?: number; clipTime?: (t: number) => number; allowStaticOnClipFail?: boolean; ground?: boolean;
  /** World point to face at time faceAt (yaw auto-corrected from the posed body). */
  faceTo?: V3; faceAt?: number; visible?: (i: number) => boolean;
  posAt?: (t: number) => V3; loop?: boolean;
  /** Stick-Up kit: hide triangles whose longest edge stretches > webCull x its bind length (fused arm/torso webbing). Render-time only; GLB untouched. */
  webCull?: number;
  /** Stick-Up kit: render-time arm-weight reassignment (see main.tsx armFix). */
  armFix?: boolean;
  pose?: (t: number) => import('./main').PoseKey[];
  rootRot?: (t: number) => { pitch?: number; roll?: number; yaw?: number; pivot?: number }; eyeGlow?: (i: number) => number; eyeOffset?: V3;
};
export type Anchor = { hips: THREE.Vector3; head: THREE.Vector3; root: THREE.Vector3 };
export type Cam = { pos: V3; target: V3; fov?: number; roll?: number };
export type StageKey = 'arena' | 'ring' | 'void' | 'training' | 'urban' | 'none' | 'dojo' | 'wrestling_ring' | 'mma_octagon' | 'steel_cage' | 'industrial' | 'ghetto_streets' | 'junkyard' | 'sky_crane' | 'spike_pit' | 'acid_pit' | 'grinder_pit' | 'gang_brawl' | 'subway';
export type ShotSpec = {
  stage?: StageKey;
  id: string; frames: number; kind: 'ENG'; fighters?: FighterSpec[];
  time?: (i: number) => number;
  camera: (u: number, a: Anchor[], i: number) => Cam;
  setupScene?: (extras: THREE.Group, scene: THREE.Scene) => void;
  perFrame?: (u: number, extras: THREE.Group, scene: THREE.Scene, i: number) => void;
};
export const SHOTS: ShotSpec[] = [
  { id: 'TEST', frames: 4, kind: 'ENG',
    fighters: [{ model: 'BANNON_rigged.glb', clip: 'IDLE', pos: [-1, 0, 0], yaw: 0 }, { model: 'KOBRA.glb', clip: 'IDLE', pos: [1, 0, 0], yaw: 0 }],
    camera: (u) => ({ pos: [Math.sin(u * 3) * 5, 1.6, Math.cos(u * 3) * 5], target: [0, 1, 0], fov: 40 }) },
];

SHOTS.push(...SU_SHOTS, ...SU_PROBES);
