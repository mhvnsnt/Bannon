// Small camera / timing kit shared by the shot lists.
import type { V3 } from './shots';
export const lerp = (a: number, b: number, u: number) => a + (b - a) * u;
export const clamp01 = (u: number) => Math.max(0, Math.min(1, u));
export const ease = (u: number) => { u = clamp01(u); return u * u * (3 - 2 * u); };
export const easeOut = (u: number) => 1 - Math.pow(1 - clamp01(u), 3);
export const easeIn = (u: number) => Math.pow(clamp01(u), 3);
export const lv = (a: V3, b: V3, u: number): V3 => [lerp(a[0], b[0], u), lerp(a[1], b[1], u), lerp(a[2], b[2], u)];
/** Orbit around a center: angle 0 = +Z (towards default audience side). */
export const orbit = (c: V3, r: number, ang: number, y: number): V3 => [c[0] + Math.sin(ang) * r, y, c[2] + Math.cos(ang) * r];
/** Speed-ramp time warp: speed(i) is playback speed at output frame i. Returns seconds of clip time. */
export function warp(speed: (i: number) => number) {
  const cache: number[] = [0];
  return (i: number) => { for (let k = cache.length; k <= i; k++) cache[k] = cache[k - 1] + speed(k - 1) / 30; return cache[i]; };
}
/** Deterministic handheld jitter. */
export function shake(i: number, amp: number, seed = 1): V3 {
  const n = (k: number) => Math.sin(i * 12.9898 * k + seed * 78.233) * 43758.5453 % 1;
  return [n(1.1) * amp, n(2.3) * amp, n(3.7) * amp * 0.5];
}
export const add = (a: V3, b: V3): V3 => [a[0] + b[0], a[1] + b[1], a[2] + b[2]];
