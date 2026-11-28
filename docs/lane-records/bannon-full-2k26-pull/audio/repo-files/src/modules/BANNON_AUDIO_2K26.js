/* ===== BANNON_AUDIO_2K26 — real WWE 2K26 audio in the game ===== */
/* Lane (d) AUDIO, full 2K26 pull, 2026-11-22. First real samples in the game:
   the engine had zero audio samples before this (only an oscillator synth +
   the jukebox's owner-music tracks). Clips decoded from the 2K26 FitGirl
   repack fg-03 sound banks with vgmstream (Wwise Vorbis .wem -> .ogg).
   - crowd beds: 3 heat tiers (quiet/med/loud), crossfaded by live match heat
   - crowd pops: swell-and-fade reactions, fired from crowdReaction()
   - hit sounds: tiered by move power/limb, fired from registerHit()
   - entrance themes: real 2K26 themes registered into BANNON_JUKEBOX +
     the missing playEntrance()/entranceFor() APIs the callers already use
   Everything is lazy/guarded: no engine system is required, a missing
   jukebox/hook/clip degrades to silence, never a boot failure. No visuals,
   no on-screen text (presentation standard). Clips stream from
   assets/audio/2k26/ (same CDN pattern as the jukebox tracks). */
window.BANNON_AUDIO_2K26 = (function(){
  'use strict';
  var W = window;
  if (W.BANNON_AUDIO_2K26) return W.BANNON_AUDIO_2K26; // install-once
  var NS = {};

  /* ---------------- config ---------------- */
  var A = 'assets/audio/2k26/';
  var CDN = (W.MODEL_CDN_BASE || 'https://raw.githubusercontent.com/mhvnsnt/Bannon/main/');
  function resolveAudioUrl(rel){
    if (!rel || /^(https?:|blob:|data:|idb:)/.test(rel)) return rel;
    try { if (typeof location !== 'undefined' && location.protocol === 'file:') return CDN + rel; } catch (e) {}
    return (W.BANNON_AUDIO_CDN) ? CDN + rel : rel;
  }
  // v1 clip set (13 clips, 0.74 MB) — decoded from fg-03 sound/crowds_1.pck
  // and the sfx banks. Source wem ids + features: assets/audio/2k26/clips-manifest.json
  var CLIPS = {
    bed_quiet: A + 'bed_quiet.ogg',   // crowd murmur, quiet (wem 1011416557)
    bed_med:   A + 'bed_med.ogg',     // crowd murmur, medium (wem 492814031)
    bed_loud:  A + 'bed_loud.ogg',    // crowd murmur, loud (wem 153353181)
    pop_small: A + 'pop_small.ogg',   // crowd swell, small (wem 28013131)
    pop_med:   A + 'pop_med.ogg',     // crowd swell, medium (wem 360943639)
    pop_big:   A + 'pop_big.ogg',     // crowd swell, big (wem 293969023)
    hit_light: [A + 'hit_light_1.ogg', A + 'hit_light_2.ogg'],
    hit_med:   [A + 'hit_med_1.ogg', A + 'hit_med_2.ogg'],
    hit_heavy: [A + 'hit_heavy_1.ogg', A + 'hit_heavy_2.ogg', A + 'hit_heavy_3.ogg']
  };
  // Entrance themes (2K26 music bank probe, batch 3). Each entry:
  // {id, name, url, artist, assign:[CHAR_KEY,...]} — assign maps the theme
  // to specific superstars via jukebox assignEntrance(); unassigned themes
  // join the entrance pool (random pick). Populated when the music probe lands.
  var THEMES = [
    { id: '2k26_theme_01', name: '2K26 Entrance Theme 01 (wem 453703603)', url: A + 'theme_2k26_01.ogg', artist: 'WWE 2K26', assign: [] },
    { id: '2k26_theme_02', name: '2K26 Entrance Theme 02 (wem 719657592)', url: A + 'theme_2k26_02.ogg', artist: 'WWE 2K26', assign: [] },
    { id: '2k26_theme_03', name: '2K26 Entrance Theme 03 (wem 566670010)', url: A + 'theme_2k26_03.ogg', artist: 'WWE 2K26', assign: [] },
    { id: '2k26_theme_04', name: '2K26 Entrance Theme 04 (wem 949456788)', url: A + 'theme_2k26_04.ogg', artist: 'WWE 2K26', assign: [] },
    { id: '2k26_theme_05', name: '2K26 Entrance Theme 05 (wem 655118620)', url: A + 'theme_2k26_05.ogg', artist: 'WWE 2K26', assign: [] },
    { id: '2k26_theme_06', name: '2K26 Entrance Theme 06 (wem 1070482653)', url: A + 'theme_2k26_06.ogg', artist: 'WWE 2K26', assign: [] },
    { id: '2k26_theme_07', name: '2K26 Entrance Theme 07 (wem 494504571)', url: A + 'theme_2k26_07.ogg', artist: 'WWE 2K26', assign: [] },
    { id: '2k26_theme_08', name: '2K26 Entrance Theme 08 (wem 838755165)', url: A + 'theme_2k26_08.ogg', artist: 'WWE 2K26', assign: [] },
    { id: '2k26_theme_09', name: '2K26 Entrance Theme 09 (wem 1021446560)', url: A + 'theme_2k26_09.ogg', artist: 'WWE 2K26', assign: [] },
    { id: '2k26_theme_10', name: '2K26 Entrance Theme 10 (wem 839200418)', url: A + 'theme_2k26_10.ogg', artist: 'WWE 2K26', assign: [] },
  ];

  /* ---------------- state ---------------- */
  var state = {
    enabled: true, unlocked: false, heat: 0, hitHeat: 0,
    entranceUntil: 0, lastTick: 0,
    played: { hits: 0, pops: 0, beds: 0 },
    failed: [],            // urls that errored (404s etc) — browser verification reads this
    hooks: { registerHit: false, crowdReaction: false, declareWinner: false, jukebox: false },
    themesRegistered: 0
  };
  try { var v = localStorage.getItem('bannon_audio2k_vol'); if (v !== null) NS._vol = Math.max(0, Math.min(1, parseFloat(v))); } catch (e) {}
  NS._vol = (typeof NS._vol === 'number' && isFinite(NS._vol)) ? NS._vol : 0.7;
  try { if (localStorage.getItem('bannon_audio2k_enabled') === '0') state.enabled = false; } catch (e) {}
  function log(){ try { console.log.apply(console, ['[Audio2K]'].concat([].slice.call(arguments))); } catch (e) {} }

  /* ---------------- audio elements ---------------- */
  var AudioCtor = (typeof Audio === 'function') ? Audio : null;
  function makeEl(url, loop){
    if (!AudioCtor) return null;
    var el = new AudioCtor();
    el.preload = 'auto';
    if (loop) el.loop = true;
    el.src = resolveAudioUrl(url);
    el.volume = 0;
    try { el.addEventListener('error', function(){ if (state.failed.indexOf(url) < 0) state.failed.push(url); }); } catch (e) {}
    return el;
  }
  // beds: one looping element per tier, volumes crossfaded by heat
  var beds = { quiet: null, med: null, loud: null };
  function bedEls(){
    if (!beds.quiet) beds.quiet = makeEl(CLIPS.bed_quiet, true);
    if (!beds.med)   beds.med   = makeEl(CLIPS.bed_med, true);
    if (!beds.loud)  beds.loud  = makeEl(CLIPS.bed_loud, true);
    return beds;
  }
  // one-shot pools (round-robin so overlaps never cut each other off)
  function makePool(urls, size){
    var els = [];
    for (var i = 0; i < size; i++) els.push(makeEl(urls[i % urls.length], false));
    return { els: els, i: 0, urls: urls };
  }
  var hitPool = null, popPool = null;
  function playOne(pool, url, vol, rate){
    if (!pool) return false;
    var el = pool.els[pool.i % pool.els.length]; pool.i++;
    if (!el) return false;
    try {
      var src = resolveAudioUrl(url);
      if (el.src !== src) el.src = src;
      el.volume = Math.max(0, Math.min(1, vol * NS._vol));
      el.playbackRate = rate || 1;
      el.currentTime = 0;
      var p = el.play();
      if (p && p.catch) p.catch(function(){});
      return true;
    } catch (e) { return false; }
  }
  function pick(arr){ return arr[Math.floor(Math.random() * arr.length)]; }
  function jitter(base, amt){ return base * (1 - amt + Math.random() * 2 * amt); }

  /* ---------------- heat ---------------- */
  function clamp01(x){ return Math.max(0, Math.min(1, x)); }
  function smoothstep(a, b, x){ var t = clamp01((x - a) / (b - a)); return t * t * (3 - 2 * t); }
  function gameStateNow(){
    try { return (typeof gameState !== 'undefined') ? gameState : W.gameState; } catch (e) { return undefined; }
  }
  function computeHeat(){
    var h = 0;
    try { h = Math.max(h, W.__crowdHype || 0); } catch (e) {}
    try { if (W.Crowd && typeof W.Crowd.momentum === 'number') h = Math.max(h, clamp01((W.Crowd.momentum - 50) / 100) * 1.2); } catch (e) {}
    h = Math.max(h, state.hitHeat);
    return clamp01(h);
  }
  function bedTargets(heat){
    return {
      quiet: 1 - smoothstep(0.15, 0.45, heat),
      med:   smoothstep(0.15, 0.45, heat) * (1 - smoothstep(0.55, 0.85, heat)),
      loud:  smoothstep(0.55, 0.85, heat)
    };
  }

  /* ---------------- tick (beds follow heat + game state) ---------------- */
  function tick(){
    var now = Date.now();
    var dt = state.lastTick ? (now - state.lastTick) / 1000 : 0.15;
    state.lastTick = now;
    if (!state.enabled || !state.unlocked || !AudioCtor) return;
    // hit-heat decays (~0.1/s)
    state.hitHeat = Math.max(0, state.hitHeat - dt * 0.1);
    var target = computeHeat();
    state.heat += (target - state.heat) * Math.min(1, dt * 3); // smooth, no jumps
    var gs = gameStateNow();
    var inEntrance = now < state.entranceUntil;
    var active = (gs === 'fight') || inEntrance;
    var duck = inEntrance && gs !== 'fight' ? 0.35 : 1; // duck beds under entrance themes
    var tg = bedTargets(state.heat);
    var b = bedEls();
    ['quiet', 'med', 'loud'].forEach(function(k){
      var el = b[k]; if (!el) return;
      var goal = active ? tg[k] * NS._vol * duck : 0;
      var cur = el.volume;
      var step = dt * 0.6; // ~1.5s full fade
      var next = (goal > cur) ? Math.min(goal, cur + step) : Math.max(goal, cur - step);
      el.volume = next;
      try {
        if (next > 0.005 && el.paused) { var p = el.play(); if (p && p.catch) p.catch(function(){}); state.played.beds++; }
        else if (next <= 0.005 && !el.paused) el.pause();
      } catch (e) {}
    });
  }
  setInterval(function(){ try { tick(); } catch (e) {} }, 150);

  /* ---------------- gesture unlock ---------------- */
  function unlock(){ if (state.unlocked) return; state.unlocked = true; }
  ['pointerdown', 'touchstart', 'keydown'].forEach(function(ev){
    try { W.addEventListener(ev, unlock, { passive: true }); } catch (e) {}
  });

  /* ---------------- hits (registerHit wrap) ---------------- */
  function hitTier(move){
    var power = (move && typeof move.power === 'number') ? move.power : 50;
    var cat = move ? String(move.cat || '') : '';
    if (cat === 'THROW' || cat === 'GRAPPLE' || cat === 'FINISHER') return 'hit_heavy';
    if (power < 35) return 'hit_light';
    if (power < 70) return 'hit_med';
    return 'hit_heavy';
  }
  function onHitConnected(move){
    if (!state.enabled || !state.unlocked || !AudioCtor) return;
    if (!hitPool) hitPool = makePool(CLIPS.hit_heavy.concat(CLIPS.hit_med, CLIPS.hit_light), 4);
    var tier = hitTier(move);
    var power = (move && typeof move.power === 'number') ? move.power : 50;
    var vol = 0.55 + 0.45 * clamp01(power / 100);
    if (playOne(hitPool, pick(CLIPS[tier]), vol, jitter(1, 0.08))) state.played.hits++;
    state.hitHeat = Math.min(1, state.hitHeat + 0.18 + 0.2 * clamp01(power / 100));
  }
  try {
    if (typeof W.registerHit === 'function' && !W.registerHit.__audio2k){
      var _rh = W.registerHit;
      W.registerHit = function(attacker, move){
        var before = false;
        try { before = !!(attacker && attacker.hitConnected); } catch (e) {}
        var r = _rh.apply(this, arguments);
        try {
          var after = !!(attacker && attacker.hitConnected);
          if (!before && after) onHitConnected(move);
        } catch (e) {}
        return r;
      };
      W.registerHit.__audio2k = 1;
      state.hooks.registerHit = true;
    }
  } catch (e) {}

  /* ---------------- crowd pops (crowdReaction wrap) ---------------- */
  function playPop(intensity){
    if (!state.enabled || !state.unlocked || !AudioCtor) return;
    if (!popPool) popPool = makePool([CLIPS.pop_small, CLIPS.pop_med, CLIPS.pop_big], 2);
    var url = intensity < 0.5 ? CLIPS.pop_small : (intensity < 0.8 ? CLIPS.pop_med : CLIPS.pop_big);
    var vol = 0.45 + 0.55 * clamp01(intensity);
    if (playOne(popPool, url, vol, jitter(1, 0.05))) state.played.pops++;
    state.hitHeat = Math.min(1, state.hitHeat + 0.3 * clamp01(intensity));
  }
  try {
    if (typeof W.crowdReaction === 'function' && !W.crowdReaction.__audio2k){
      var _cr = W.crowdReaction;
      W.crowdReaction = function(intensity){
        var r = _cr.apply(this, arguments);
        try { if (typeof intensity === 'number' && intensity > 0.3) playPop(intensity); } catch (e) {}
        return r;
      };
      W.crowdReaction.__audio2k = 1;
      state.hooks.crowdReaction = true;
    }
  } catch (e) {}

  /* ---------------- winner pop (declareWinner wrap) ---------------- */
  try {
    if (typeof W.declareWinner === 'function' && !W.declareWinner.__audio2k){
      var _dw = W.declareWinner;
      W.declareWinner = function(w){
        var r = _dw.apply(this, arguments);
        try { state.hitHeat = 1; playPop(1); } catch (e) {}
        return r;
      };
      W.declareWinner.__audio2k = 1;
      state.hooks.declareWinner = true;
    }
  } catch (e) {}

  /* ---------------- jukebox attach (deferred: the jukebox IIFE runs after this module) ---------------- */
  function attachJukebox(){
    var jb = W.BANNON_JUKEBOX;
    if (!jb || state.hooks.jukebox) return !!state.hooks.jukebox;
    try {
      // FIX: callers already use playEntrance()/entranceFor() (Universe shell,
      // playEntrance/entranceOf) but the jukebox never exposed them, so
      // entrance themes silently never played. Add both.
      if (typeof jb.playEntrance !== 'function' && typeof jb.entrance === 'function'){
        jb.playEntrance = function(k){ return jb.entrance(k); };
      }
      if (typeof jb.entranceFor !== 'function'){
        jb.entranceFor = function(k){
          try {
            var cfg = (typeof jb.cfg === 'function') ? jb.cfg() : {};
            var id = cfg && cfg.entrance ? cfg.entrance[k] : null;
            if (id && typeof jb.trackById === 'function' && jb.trackById(id)) return id;
            if (typeof jb.pool === 'function'){
              var p = jb.pool('entrance');
              if (p && p.length) return p[0].id;
            }
          } catch (e) {}
          return null;
        };
      }
      // register 2K26 themes into the live DEFAULT_TRACKS array (the jukebox
      // builds its pools from it on every call, so pushed tracks join at once)
      if (THEMES.length && Array.isArray(jb.DEFAULT_TRACKS) && typeof jb.assignEntrance === 'function'){
        THEMES.forEach(function(t){
          var exists = jb.DEFAULT_TRACKS.some(function(x){ return x.id === t.id; });
          if (!exists){
            jb.DEFAULT_TRACKS.push({ id: t.id, name: t.name, url: t.url, cat: ['entrance', 'victory'], artist: t.artist || 'WWE 2K26' });
            state.themesRegistered++;
          }
          (t.assign || []).forEach(function(ck){ try { jb.assignEntrance(ck, t.id); } catch (e) {} });
        });
      }
      // duck the beds while an entrance theme plays
      if (typeof jb.entrance === 'function' && !jb.entrance.__audio2k){
        var _ent = jb.entrance;
        jb.entrance = function(k){
          state.entranceUntil = Date.now() + 30000;
          return _ent.apply(this, arguments);
        };
        jb.entrance.__audio2k = 1;
        // keep the alias pointing at the wrapped entrance
        if (jb.playEntrance) jb.playEntrance = function(k){ return jb.entrance(k); };
      }
      state.hooks.jukebox = true;
      log('jukebox attached; themes registered:', state.themesRegistered);
      return true;
    } catch (e) { return false; }
  }
  var _jbTries = 0;
  var _jbTimer = setInterval(function(){
    try {
      if (attachJukebox() || ++_jbTries > 120){ clearInterval(_jbTimer); } // 60s max
    } catch (e) { clearInterval(_jbTimer); }
  }, 500);

  /* ---------------- public API ---------------- */
  NS.setVolume = function(v){ NS._vol = Math.max(0, Math.min(1, v)); try { localStorage.setItem('bannon_audio2k_vol', String(NS._vol)); } catch (e) {} return NS._vol; };
  NS.setEnabled = function(on){
    state.enabled = !!on;
    try { localStorage.setItem('bannon_audio2k_enabled', state.enabled ? '1' : '0'); } catch (e) {}
    if (!state.enabled){ ['quiet', 'med', 'loud'].forEach(function(k){ try { if (beds[k] && !beds[k].paused) beds[k].pause(); } catch (e) {} }); }
    return state.enabled;
  };
  NS.heat = function(){ return state.heat; };
  NS.stats = function(){
    return { enabled: state.enabled, unlocked: state.unlocked, heat: +state.heat.toFixed(3),
      gameState: gameStateNow(), hooks: state.hooks, played: state.played,
      failed: state.failed.slice(), themesRegistered: state.themesRegistered, volume: NS._vol };
  };
  NS.playPop = playPop;               // manual trigger (verification)
  NS.playHit = function(tier){ onHitConnected({ power: tier === 'hit_heavy' ? 90 : tier === 'hit_med' ? 55 : 20, cat: '' }); };
  NS._clips = CLIPS;
  NS._themes = THEMES;
  log('loaded (v1: 3 beds, 3 pops, 7 hits; 10 2K26 themes)');
  return NS;
})();

