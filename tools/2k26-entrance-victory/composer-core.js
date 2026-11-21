/* BANNON 2K26 entrance/victory COMPOSER core (UMD — browser + Node).
 *
 * Generates NEW entrances/victories from real 2K26 parts. Generated entries
 * are NEW creations — they never replace a real 2K26 entrance/victory
 * (procedural-last: real assets first, generated only where no real asset
 * exists or the user asks for something new).
 *
 * Inputs (all optional except the part tables):
 *   composeEntrance({ motionId, mood, titantron, chase, pyro, music,
 *                     duration, seed, mocapClip })
 *   composeVictory({ victoryFace, victoryHeel, title, crowd, pyro, seed })
 * Moods: hero | monster | showman | dark | champion | mitb.
 * Seed: any string — same seed + same inputs = same output (reproducible).
 *
 * Motion sources, in priority order:
 *   1. Real 2K26 CaeAdvanced motions (the 80 decoded motions, by id).
 *   2. Mocap-kit clips (assets/moves/fbx_move_map.json — user-ingested
 *      .fbx/.bvh/.glb walk/pose/taunt clips; see tools/mocap/ingest.cjs).
 *      A mocap clip is used only when its map entry exists; the composer
 *      never invents a clip name.
 *   3. Procedural staging (beats + camera + pyro timing) — always marked
 *      `placement: 'procedural'` on every cue it creates.
 */
(function (root, factory) {
  if (typeof module === 'object' && module.exports) module.exports = factory();
  else root.BANNON_2K26_COMPOSER_CORE = factory();
})(typeof self !== 'undefined' ? self : this, function () {
  'use strict';

  var SHOTS = ['Wide Shot', 'Close-Up', 'Low Angle', 'Crane Sweep',
    'Ringside Cam', 'Hard Cam', 'Stage Cam', 'Crowd Cam'];
  var MOODS = {
    hero:     { shots: ['Wide Shot', 'Close-Up', 'Crane Sweep', 'Crowd Cam'], pyro: ['Fireworks', 'Confetti'], light: 'Sweep' },
    monster:  { shots: ['Low Angle', 'Close-Up', 'Hard Cam', 'Stage Cam'], pyro: ['Fire Burst', 'Flame Jets', 'Smoke'], light: 'Strobe' },
    showman:  { shots: ['Crane Sweep', 'Ringside Cam', 'Close-Up', 'Crowd Cam'], pyro: ['Sparks', 'Fireworks', 'CO2 Blast'], light: 'Pulse' },
    dark:     { shots: ['Low Angle', 'Hard Cam', 'Close-Up', 'Stage Cam'], pyro: ['Smoke', 'Fire Burst'], light: 'Static' },
    champion: { shots: ['Wide Shot', 'Crane Sweep', 'Close-Up', 'Hard Cam'], pyro: ['Fireworks', 'Fire Burst', 'Confetti'], light: 'Sweep' },
    mitb:     { shots: ['Close-Up', 'Ringside Cam', 'Crane Sweep', 'Crowd Cam'], pyro: ['Sparks', 'Fireworks'], light: 'Pulse' },
  };

  function hashSeed(str) {
    var h = 2166136261;
    str = String(str == null ? 'bannon' : str);
    for (var i = 0; i < str.length; i++) { h ^= str.charCodeAt(i); h = Math.imul(h, 16777619); }
    return h >>> 0;
  }
  function rng(seed) {
    var s = hashSeed(seed);
    return function () { s = (Math.imul(s, 1664525) + 1013904223) >>> 0; return s / 4294967296; };
  }
  function pick(rand, arr) { return arr[Math.floor(rand() * arr.length) % arr.length]; }

  /* Procedural camera cuts: N cuts across `seconds`, first at 0.
     Returns [{t, shot, placement:'procedural'}]. Used ONLY where no real
     camera keyframes exist (which is everywhere until .clips are decoded). */
  function cameraCuts(seconds, count, mood, seed) {
    var rand = rng(seed + '|cam');
    var shots = (MOODS[mood] || MOODS.hero).shots;
    var cuts = [];
    var n = Math.max(1, count | 0);
    for (var i = 0; i < n; i++) {
      var t = n === 1 ? 0 : +(seconds * i / n).toFixed(1);
      cuts.push({ t: t, shot: shots[i % shots.length], placement: 'procedural' });
    }
    return cuts;
  }

  function beats(seconds) {
    return [
      { name: 'walkout', start: 0, end: +(seconds * 0.60).toFixed(1) },
      { name: 'ringin', start: +(seconds * 0.60).toFixed(1), end: +(seconds * 0.85).toFixed(1) },
      { name: 'pose', start: +(seconds * 0.85).toFixed(1), end: seconds },
    ];
  }

  function pyroCues(seconds, count, mood, seed) {
    var rand = rng(seed + '|pyro');
    var effects = (MOODS[mood] || MOODS.hero).pyro;
    var cues = [];
    for (var i = 0; i < count; i++) {
      cues.push({ t: +((seconds * (i + 0.5)) / count).toFixed(1),
        effect: pick(rand, effects), placement: 'procedural' });
    }
    return cues;
  }

  /* Compose a NEW entrance. `parts` supplies the real tables:
     { motions:[{id,seconds,body,named,camCuts,rEvents}], chases:[n],
       pyroGroups:[charId], titantrons:{charId:{name}} } */
  function composeEntrance(opts, parts) {
    opts = opts || {};
    parts = parts || {};
    var rand = rng(opts.seed || 'entrance');
    var mood = MOODS[opts.mood] ? opts.mood : 'hero';
    var motion = null;
    if (opts.motionId && parts.motions) {
      for (var i = 0; i < parts.motions.length; i++) {
        if (parts.motions[i].id === opts.motionId) { motion = parts.motions[i]; break; }
      }
    }
    if (!motion && parts.motions && parts.motions.length) {
      motion = parts.motions[Math.floor(rand() * parts.motions.length)];
    }
    var seconds = opts.duration || (motion ? motion.seconds : 20);
    var mocap = null;
    if (opts.mocapClip) mocap = { clip: opts.mocapClip, source: 'mocap-kit' };
    var chase = opts.chase;
    if (chase == null && parts.chases && parts.chases.length) {
      chase = parts.chases[Math.floor(rand() * parts.chases.length)];
    }
    var pyroCount = motion ? Math.max(1, motion.rEvents || 2) : 3;
    return {
      kind: 'entrance', generated: true, generatedAt: Date.now(),
      name: opts.name || ('Generated Entrance ' + (opts.seed || '')),
      mood: mood,
      motionId: motion ? motion.id : null,
      motionNamed: motion ? (motion.named || null) : null,
      bodyClip: motion ? motion.body : null,
      mocap: mocap,
      seconds: seconds,
      beats: beats(seconds),
      camera: cameraCuts(seconds, motion ? Math.max(1, motion.camCuts || 4) : 4, mood, opts.seed || 'entrance'),
      pyro: pyroCues(seconds, pyroCount, mood, opts.seed || 'entrance'),
      lighting: { chase: chase == null ? null : chase, pattern: (MOODS[mood] || MOODS.hero).light },
      titantron: opts.titantron || null,
      music: opts.music || null,
      seed: opts.seed || null,
    };
  }

  /* Compose a NEW victory scene. */
  function composeVictory(opts, parts) {
    opts = opts || {};
    parts = parts || {};
    var rand = rng(opts.seed || 'victory');
    var mood = opts.title ? 'champion' : (MOODS[opts.mood] ? opts.mood : 'hero');
    var seconds = opts.duration || 15;
    return {
      kind: 'victory', generated: true, generatedAt: Date.now(),
      name: opts.name || ('Generated Victory ' + (opts.seed || '')),
      mood: mood,
      sceneType: opts.sceneType || 'singles',
      victoryFace: opts.victoryFace || null,
      victoryHeel: opts.victoryHeel || null,
      title: !!opts.title,
      crowd: opts.crowd || 'cheer',
      crowdIntensity: opts.crowdIntensity == null ? 80 : opts.crowdIntensity,
      seconds: seconds,
      camera: cameraCuts(seconds, 4, mood, opts.seed || 'victory'),
      pyro: opts.pyro === false ? [] : pyroCues(seconds, 3, mood, opts.seed || 'victory'),
      music: opts.music || null,
      seed: opts.seed || null,
    };
  }

  return {
    SHOTS: SHOTS, MOODS: Object.keys(MOODS),
    cameraCuts: cameraCuts, beats: beats, pyroCues: pyroCues,
    composeEntrance: composeEntrance, composeVictory: composeVictory,
  };
});
