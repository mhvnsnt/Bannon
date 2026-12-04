/* PULLED — mhvnsnt/Brutal-Fist @ v10 (snapshot; v10==v11==v12), src/engine/retarget/FightingMotionSources.ts
 * Fetched 2026-11-21 (pull lane F, move retargeting).
 * License fact: source is mhvnsnt/Brutal-Fist (Mars's own org repo); no separate license file was recorded at fetch.
 * Status: self-contained (imports only three + files pulled alongside it)
 * Changes from upstream: none — verbatim
 * Part of the Bannon retarget pull — see docs/RETARGET-PULL.md.
 * Landing: copy package/animation_bridge/ onto the repo's animation_bridge/.
 */
/**
 * External fighting-game motion sources available to Brutal Fist.
 *
 * These are source banks, not replacement character rigs. Imported clips keep
 * their source names and are retargeted onto the native Bannon skeleton by the
 * existing AnimationRetargeter/bind-relative pipeline.
 */
export const FIGHTING_MOTION_SOURCES = [
  {
    id: 'tekken3-recompiled',
    repository: 'mhvnsnt/BrutalfistbaseofTekken3Recompiled',
    kind: 'tekken',
    romSourceManifest: 'config/tekken3-local-source.json',
    romSourceEnv: 'TEKKEN3_SOURCE_DIR',
  },
  {
    id: 'schwarzer-blitz',
    repository: 'mhvnsnt/SchwarzerblitzEngine',
    kind: 'schwarzer-blitz',
  },
] as const;

export type FightingMotionSourceId = (typeof FIGHTING_MOTION_SOURCES)[number]['id'];

export const FIGHTING_MOTION_CATEGORIES = [
  'idle',
  'stance',
  'walk',
  'run',
  'dash',
  'backdash',
  'crouch',
  'sidestep',
  'jump',
  'punch',
  'kick',
  'guard',
  'parry',
  'hit',
  'knockdown',
  'getup',
  'throw',
  'grapple',
  'special',
  'intro',
  'victory',
  'defeat',
] as const;

export type FightingMotionCategory = (typeof FIGHTING_MOTION_CATEGORIES)[number];
