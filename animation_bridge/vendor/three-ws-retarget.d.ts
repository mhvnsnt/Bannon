/* Hand-written minimal declarations for the vendored @three-ws/retarget
 * 0.1.2 dist (./three-ws-retarget.mjs). The npm package ships no types
 * (its package.json has no "types" field), so these were written from the
 * dist's own export list + function bodies (2026-11-21, pull lane F).
 * Only the exports the Bannon TS bridge uses are typed precisely; the
 * rest are declared loosely. If you upgrade the vendored dist, re-check
 * these against the new export list.
 */
import type * as THREE from 'three';

export declare const CANONICAL_BONES: readonly string[];
export declare const CANONICAL_REST: Readonly<Record<string, readonly [number, number, number, number]>>;
export declare const CANONICAL_REST_WORLD: Readonly<Record<string, THREE.Quaternion>>;
export declare const MIN_COVERAGE: number;

export declare function canonicalizeBoneName(name: string): string | null;

export interface RetargetResult {
  clip: THREE.AnimationClip | null;
  matched: number;
  total: number;
  coverage: number;
  dropped: string[];
  hipScale: number;
  face: number;
}

export interface RetargetClipOptions {
  hipScale?: number;
  hipOffsetY?: number;
  minCoverage?: number;
  scaleHips?: boolean;
  targetRest?: Map<string, THREE.Quaternion>;
  targetWorldRest?: Map<string, THREE.Quaternion>;
  hipsParentWorldQuat?: THREE.Quaternion;
  morphTargets?: unknown;
}

export declare function retargetClip(
  clip: THREE.AnimationClip,
  canonicalToNode: Map<string, THREE.Object3D>,
  opts?: RetargetClipOptions,
): RetargetResult;

export declare function retargetClipToRig(
  clip: THREE.AnimationClip,
  rig: {
    resetPose?: () => void;
    getNode?: (name: string) => THREE.Object3D | undefined;
    [key: string]: unknown;
  },
  opts?: RetargetClipOptions,
): RetargetResult;

export declare function retargetClipToObject(
  clip: THREE.AnimationClip,
  root: THREE.Object3D,
  opts?: RetargetClipOptions,
): RetargetResult;

export declare function parseClipJSON(json: unknown, name?: string): THREE.AnimationClip;
export declare function scaleClipSpeed(clip: THREE.AnimationClip, factor: number): THREE.AnimationClip;
export declare function clipHipBaselineY(clip: THREE.AnimationClip): number;
export declare function hipRestHeight(rig: unknown): number;
export declare function hipRestLocalHeight(rig: unknown): number;
export declare function hipsParentWorldQuat(root: THREE.Object3D): THREE.Quaternion;
export declare function measureHipsTiltDeg(root: THREE.Object3D): number;
export declare function canonicalNodeMapFromObject(root: THREE.Object3D): Map<string, THREE.Object3D>;
export declare function canonicalNodeMapFromRig(rig: unknown): Map<string, THREE.Object3D>;
export declare function canonicalRestMapFromObject(root: THREE.Object3D): Map<string, THREE.Quaternion>;
export declare function canonicalRestMapFromRig(rig: unknown): Map<string, THREE.Quaternion>;
export declare function canonicalWorldRestMapFromObject(root: THREE.Object3D): Map<string, THREE.Quaternion>;
export declare function canonicalWorldRestMapFromRig(rig: unknown): Map<string, THREE.Quaternion>;
export declare function canonicalizeArmatureOrientation(root: THREE.Object3D): void;
export declare function canonicalizeGLBBones(root: THREE.Object3D): void;
export declare function canonicalizeJointNodes(root: THREE.Object3D): void;

/** Crossfading animation runtime from the three.ws package. Loosely typed:
 * the Bannon bridge does not use it (the live game has its own mixer);
 * declared so the vendored module's full export surface type-checks. */
export declare class AnimationManager {
  constructor(...args: any[]);
  [key: string]: any;
}
