// BANNON_FRONTEND — frontend lane (2026-11-19, web-upgrade workstream 4).
//
// CANONICAL SOURCE: this file. Do NOT hand-edit the brick inside
// BANNON_v150.html / BANNON_v150.src.html — edit here and re-run
// tools/frontend/inject_frontend.py, which injects this brick into both files.
//
// What this brick does (all four pieces are additive; nothing existing moves):
//   1. MODEL PICKS — per-wrestler model choices in localStorage
//      (bannon_model_pick_<KEY>), the same shape as the moveset brick's
//      bannon_moveset_source_<KEY>. Restored at boot via assignCharModel
//      (the engine's own binding, which wins at spawn). assignCharModel is
//      wrapped so the per-key store stays in sync with CHAR_MODEL.
//   2. SELECT-SCREEN PICKERS — MODEL + MOVESET cyclers in the character
//      select footer, next to ATTIRE. Per wrestler, the player picks a MODEL
//      (which game's body) and a MOVESET (which game's moves) separately;
//      model from one game + moveset from another is fine. Defaults are the
//      upgraded bodies/sets; legacy options sit last and are labeled.
//   3. HUD BRIDGE — BANNON_HUD_BRIDGE posts live match state to the parent
//      frame (GameClient's HUD2K) and answers BANNON_HUD_REQUEST. It also
//      accepts picks from the parent (BANNON_SET_MODEL / BANNON_SET_MOVESET)
//      and arena sync (SYNC_ARENA). This is the engine's FIRST message
//      listener — GameClient's postMessage syncs previously went nowhere.
//   4. PROCEDURAL PICK — a stored 'PROCEDURAL' model pick is applied at
//      match start by a narrow startFight wrap (only when the slot has no
//      explicit attire — an explicit ATTIRE choice always wins).
//
// Presentation standard: this brick adds NO on-screen text during play.
// The two cyclers live on the select screen (a menu), and the HUD bridge
// sends data only — HUD2K renders it in GameClient, at the screen edges.
//
// MODEL vs ATTIRE (two axes, both real): MODEL is the persistent per-
// character body choice (stored, survives reload). ATTIRE is the per-match
// costume (session only, set on the select screen). At spawn the attire
// wins when one is explicitly chosen; otherwise the model pick shows. When
// the player picks a MODEL, the brick drives the ATTIRE cycler back to
// Default (real clicks, the same thing a player does by hand) so the pick
// is what the preview shows.
(function(){
  'use strict';
  if (typeof window === 'undefined') return;
  if (window.BANNON_FRONTEND) return;

  function key(n){ return String(n || '').toUpperCase().replace(/[^A-Z0-9]/g, '_'); }
  function lsGet(k){ try{ return window.localStorage.getItem(k); }catch(e){ return null; } }
  function lsSet(k, v){ try{ window.localStorage.setItem(k, v); }catch(e){} }
  var MODEL_KEY = function(k){ return 'bannon_model_pick_' + key(k); };

  // ── model options ──────────────────────────────────────────────────────────
  // Cycle order: DEFAULT (the upgraded default body) -> rigged source-game
  // models -> the legacy default (labeled) -> Retro (Procedural) last.
  // Statics are NEVER in-ring options (an unrigged body freezes in the
  // ring); they are listed with rigged:false so a picker UI can show them
  // grayed out, but the cycler skips them.
  function modelsFor(who){
    var k = key(who);
    var out = [];
    var def = null;
    try{ def = (typeof CHAR_MODEL_DEFAULTS !== 'undefined' && CHAR_MODEL_DEFAULTS[k]) || null; }catch(e){}
    var src = null;
    try{
      var list = (window.BANNON_MODEL_SOURCES && window.BANNON_MODEL_SOURCES.characters) || [];
      for (var i = 0; i < list.length; i++) if (key(list[i].key) === k){ src = list[i]; break; }
    }catch(e){}
    var defLabel = 'Default';
    if (src && !src.default_model){
      // Theory: no rigged model exists yet, so the default body is the
      // shared archetype base (archetypeBodyFor) — say so, don't hide it.
      defLabel = 'Default (base body — no rigged model yet)';
    } else if (src && src.default_model){
      var dm = null;
      (src.model_sources || []).forEach(function(m){ if (m.glb === src.default_model) dm = m; });
      if (dm) defLabel = 'Default · ' + (dm.game || '?') + ' · ' + (dm.attire || '');
    }
    out.push({ id:'DEFAULT', label:defLabel, url:null, rigged:true, legacy:false, isDefault:true });
    if (src){
      var defUrl = src.default_model || (def && def.url) || null;
      (src.model_sources || []).forEach(function(m){
        if (m.glb === defUrl) return; // the default is already option 1
        out.push({ id:'URL:' + m.glb, label:(m.game || '?') + ' · ' + (m.attire || m.glb),
                   url:m.glb, rigged:!!m.rigged, legacy:false, game:m.game || null,
                   status:m.status || null });
      });
      if (src.legacy_default && src.legacy_default.glb){
        var ll = src.legacy_default.label || 'Legacy';
        if (ll.indexOf('Legacy') < 0) ll += ' (Legacy)';
        out.push({ id:'URL:' + src.legacy_default.glb, label:ll,
                   url:src.legacy_default.glb, rigged:true, legacy:true });
      }
    }
    out.push({ id:'PROCEDURAL', label:'Retro (Procedural)', url:null, rigged:false,
               legacy:true, procedural:true });
    return out;
  }

  function modelOptionForPick(opts, pick){
    if (!pick || pick === 'DEFAULT') return opts[0];
    if (pick === 'PROCEDURAL'){
      for (var i = 0; i < opts.length; i++) if (opts[i].id === 'PROCEDURAL') return opts[i];
      return opts[0];
    }
    for (var j = 0; j < opts.length; j++) if (opts[j].url === pick) return opts[j];
    // a URL bound outside the picker (model lab, GameClient) — show it honestly
    var base = String(pick).split('/').pop().replace(/\.glb$/i, '').replace(/_/g, ' ');
    return { id:'URL:' + pick, label:'Custom · ' + base, url:pick, rigged:true, legacy:false };
  }

  // ── moveset options ────────────────────────────────────────────────────────
  // Cycle order: DEFAULT (the brick's default set) -> the other per-game
  // sources -> Classic (procedural) last. A wrestler with no registry entry
  // has one option: Default (the roster default + procedural moves).
  function sourceLabel(s){
    var L = { no_mercy:'No Mercy', tekken3:'Tekken 3', tekken5_dw:'Tekken 5 · Devil Within',
              tekken7:'Tekken 7', tekken8:'Tekken 8', western_heart:'Western Heart',
              bannon:'Bannon' };
    return L[s] || String(s).replace(/_/g, ' ');
  }
  function movesetsFor(who){
    var out = [{ id:'DEFAULT', label:'Default', classic:false, isDefault:true }];
    var MS = window.BANNON_MOVESET_SOURCES;
    if (!MS || !MS.loaded || !MS.loaded()) return out;
    var srcs = [];
    try{ srcs = MS.sourcesFor(who) || []; }catch(e){}
    var def = null;
    try{ def = MS.defaultMoveset ? MS.defaultMoveset(who) : null; }catch(e){}
    srcs.forEach(function(s){
      if (s === def) return; // the default is option 1
      out.push({ id:s, label:sourceLabel(s), classic:false });
    });
    if (def) out[0].label = 'Default · ' + sourceLabel(def);
    if (srcs.length) out.push({ id:'CLASSIC', label:'Classic (procedural)', classic:true });
    return out;
  }
  function movesetOptionFor(opts, mpick){
    var def = null;
    try{ var MS = window.BANNON_MOVESET_SOURCES; def = MS && MS.defaultMoveset ? MS.defaultMoveset(CS.charKey) : null; }catch(e){}
    if (!mpick || mpick === def) return opts[0];
    for (var i = 0; i < opts.length; i++) if (opts[i].id === mpick) return opts[i];
    return opts[0];
  }

  // ── model pick get/set ─────────────────────────────────────────────────────
  function modelPick(who){ return lsGet(MODEL_KEY(who)); } // null = never picked (default)
  function setModelPick(who, pick){
    var k = key(who);
    if (pick === 'PROCEDURAL'){ lsSet(MODEL_KEY(k), 'PROCEDURAL'); return true; }
    if (pick === 'DEFAULT' || pick == null){
      lsSet(MODEL_KEY(k), 'DEFAULT');
      try{ if (typeof assignCharModel === 'function') assignCharModel(k, null); }catch(e){}
      return true;
    }
    lsSet(MODEL_KEY(k), pick);
    try{ if (typeof assignCharModel === 'function') assignCharModel(k, pick, k); }catch(e){}
    return true;
  }

  // ── moveset pick get/set (thin wrappers over the moveset brick) ────────────
  function movesetPick(who){
    var MS = window.BANNON_MOVESET_SOURCES;
    if (!MS || !MS.activeMoveset) return null;
    try{ return MS.activeMoveset(who); }catch(e){ return null; }
  }
  function setMovesetPick(who, src){
    var MS = window.BANNON_MOVESET_SOURCES;
    if (!MS || !MS.setActiveMoveset) return false;
    if (src === 'DEFAULT'){
      var def = null;
      try{ def = MS.defaultMoveset ? MS.defaultMoveset(who) : null; }catch(e){}
      if (!def) return false;
      return MS.setActiveMoveset(who, def);
    }
    return MS.setActiveMoveset(who, src);
  }

  // ── assignCharModel wrapper: keep the per-key store in sync with CHAR_MODEL ─
  // Any binding made anywhere (model lab, GameClient, boot restore) lands in
  // bannon_model_pick_<KEY> too, so the two stores can never diverge.
  (function wrapAssign(){
    if (typeof assignCharModel !== 'function' || assignCharModel.__frontend) return;
    var orig = assignCharModel;
    var w = function(charKey, url, name){
      var r = orig.apply(this, arguments);
      try{
        if (!charKey) return r;
        if (url) lsSet(MODEL_KEY(charKey), url);
        else lsSet(MODEL_KEY(charKey), 'DEFAULT');
      }catch(e){}
      return r;
    };
    w.__frontend = true;
    window.assignCharModel = w;
  })();

  // ── boot restore: the player's per-wrestler model picks ────────────────────
  // Mirror of the moveset brick's restore. GLB picks re-bind through
  // assignCharModel; DEFAULT clears any stale binding; PROCEDURAL needs no
  // boot action (the startFight wrap applies it at match start).
  (function restoreModelPicks(){
    try{
      var keys = [];
      for (var i = 0; i < window.localStorage.length; i++){
        var k = window.localStorage.key(i);
        if (k && k.indexOf('bannon_model_pick_') === 0) keys.push(k);
      }
      keys.forEach(function(k){
        var who = k.slice('bannon_model_pick_'.length);
        var v = lsGet(k);
        if (!v || v === 'PROCEDURAL') return;
        if (v === 'DEFAULT'){
          try{ if (typeof assignCharModel === 'function') assignCharModel(who, null); }catch(e){}
          return;
        }
        try{ if (typeof assignCharModel === 'function') assignCharModel(who, v, who); }catch(e){}
      });
    }catch(e){}
  })();

  // ── startFight wrap: apply a stored PROCEDURAL pick ────────────────────────
  // The Retro body is an ATTIRE in the engine (p1Alt='PROCEDURAL' -> _forceProc),
  // so a stored pick has to reach MATCH_SETUP before spawn. Only fills a slot
  // with NO explicit attire — an explicit ATTIRE choice always wins. GLB picks
  // need no wrap: the CHAR_MODEL binding already wins at spawn.
  (function wrapStartFight(){
    if (typeof window.startFight !== 'function' || window.startFight.__frontend) return;
    var orig = window.startFight;
    var w = function(){
      try{
        var setup = window.MATCH_SETUP;
        if (setup){
          [['p1Name','p1Alt'],['p2Name','p2Alt']].forEach(function(pair){
            var nm = setup[pair[0]];
            if (!nm) return;
            if (setup[pair[1]] != null) return;
            if (lsGet(MODEL_KEY(nm)) === 'PROCEDURAL') setup[pair[1]] = 'PROCEDURAL';
          });
        }
      }catch(e){}
      return orig.apply(this, arguments);
    };
    w.__frontend = true;
    window.startFight = w;
  })();

  // ── select-screen MODEL + MOVESET cyclers ──────────────────────────────────
  // The select screen's `sel` is IIFE-local, so this brick reads the active
  // side/character off the DOM (the active plate carries .active; its .pnm
  // is the name) and re-renders on every plate mutation. When a p3/p4
  // multi-man slot is active neither plate is .active — the cyclers dim
  // and ignore clicks rather than edit the wrong wrestler (the per-character
  // pick still applies at spawn once set from p1/p2).
  var CS = { side:'p2', charKey:null };
  function activeSlot(){
    var p1 = document.getElementById('csPlateP1');
    var p2 = document.getElementById('csPlateP2');
    var side = null;
    if (p1 && p1.classList.contains('active')) side = 'p1';
    else if (p2 && p2.classList.contains('active')) side = 'p2';
    if (!side) return { side:null, key:null, name:'' };
    var plate = (side === 'p1') ? p1 : p2;
    var name = '';
    if (plate){ var nm = plate.querySelector('.pnm'); if (nm) name = nm.textContent || ''; }
    var k = key(name);
    try{
      var list = (window.ROSTER_ALL ? window.ROSTER_ALL() : []);
      for (var i = 0; i < list.length; i++){
        if (key(list[i].name) === k){ k = key(list[i].name); break; }
      }
    }catch(e){}
    return { side:side, key:k || null, name:name };
  }
  function renderCyclers(){
    var mEl = document.getElementById('csModel');
    var sEl = document.getElementById('csMoveset');
    if (!mEl || !sEl) return;
    // The v140 mocap brick pins a fixed LOAD MOCAP pill to the viewport's
    // bottom-left corner (z-index 99997) — exactly where the MODEL cycler,
    // first item of the footer's second row, lands. Push the MODEL opt right
    // of the pill's live edge (its width changes with load status), measured
    // every render so a late mocap load can't re-cover the cycler. The pill
    // itself is pre-existing engine UI — never moved or hidden.
    try{
      var pill = document.getElementById('mocapPill');
      var foot = document.getElementById('csFoot');
      if (pill && foot && mEl.parentNode){
        var pr = pill.getBoundingClientRect(), fr = foot.getBoundingClientRect();
        mEl.parentNode.style.marginLeft = Math.max(0, Math.ceil(pr.right - fr.left) + 9) + 'px';
      }
    }catch(e){}
    var slot = activeSlot();
    if (!slot.side || !slot.key){
      mEl.textContent = '—'; sEl.textContent = '—';
      mEl.classList.add('dim'); sEl.classList.add('dim');
      return;
    }
    CS.side = slot.side; CS.charKey = slot.key;
    var opts = modelsFor(slot.key);
    var cur = modelOptionForPick(opts, modelPick(slot.key));
    mEl.textContent = cur.label;
    mEl.classList.toggle('dim', opts.filter(function(o){ return o.isDefault || o.procedural || o.rigged; }).length <= 1);
    mEl.title = 'Model for ' + slot.name + ' — tap to cycle';
    var MS = window.BANNON_MOVESET_SOURCES;
    if (!MS || !MS.loaded || !MS.loaded()){
      sEl.textContent = 'Loading…'; sEl.classList.add('dim');
    } else {
      var mOpts = movesetsFor(slot.key);
      var mcur = movesetOptionFor(mOpts, movesetPick(slot.key));
      sEl.textContent = mcur.label;
      sEl.classList.toggle('dim', mOpts.length <= 1);
      sEl.title = 'Moveset for ' + slot.name + ' — tap to cycle';
    }
  }
  // drive the existing ATTIRE cycler to a label with real clicks — the same
  // thing a player does by hand. 0 clicks when it already shows the label
  // (the common case: the attire is already Default).
  function driveAttireTo(label){
    try{
      var el = document.getElementById('csAttire');
      if (!el) return;
      for (var i = 0; i < 12 && el.textContent !== label; i++) el.click();
    }catch(e){}
  }
  function applyModelChoice(next){
    if (next.id === 'PROCEDURAL'){
      setModelPick(CS.charKey, 'PROCEDURAL');
      driveAttireTo('Retro (Procedural)');
    } else if (next.isDefault){
      setModelPick(CS.charKey, 'DEFAULT');
      driveAttireTo('Default (Attire 1)');
    } else {
      setModelPick(CS.charKey, next.url);
      driveAttireTo('Default (Attire 1)');
    }
    renderCyclers();
  }
  function cycleModel(){
    if (!CS.charKey) return;
    var opts = modelsFor(CS.charKey);
    // the cycler only stops on RING-READY options — statics are display-only
    // and never an in-ring body.
    var ringReady = opts.filter(function(o){ return o.isDefault || o.procedural || o.rigged; });
    if (ringReady.length <= 1) return;
    var cur = modelOptionForPick(opts, modelPick(CS.charKey));
    var idx = 0;
    for (var i = 0; i < ringReady.length; i++) if (ringReady[i].id === cur.id){ idx = i; break; }
    applyModelChoice(ringReady[(idx + 1) % ringReady.length]);
  }
  function cycleMoveset(){
    if (!CS.charKey) return;
    var MS = window.BANNON_MOVESET_SOURCES;
    if (!MS || !MS.loaded || !MS.loaded()){ renderCyclers(); return; }
    var opts = movesetsFor(CS.charKey);
    if (opts.length <= 1) return;
    var cur = movesetOptionFor(opts, movesetPick(CS.charKey));
    var idx = 0;
    for (var i = 0; i < opts.length; i++) if (opts[i].id === cur.id){ idx = i; break; }
    setMovesetPick(CS.charKey, opts[(idx + 1) % opts.length].id);
    renderCyclers();
  }
  function installCyclers(){
    var foot = document.getElementById('csFoot');
    if (!foot) return false;
    if (document.getElementById('csModel')) return true; // already installed
    function mkOpt(label, id){
      var d = document.createElement('div');
      d.className = 'csOpt';
      d.innerHTML = '<div class="ol">' + label + '</div><div class="csCyc" id="' + id + '">Default</div>';
      return d;
    }
    var mOpt = mkOpt('MODEL', 'csModel');
    var sOpt = mkOpt('MOVESET', 'csMoveset');
    var startBtn = document.getElementById('csStart');
    if (startBtn && startBtn.parentNode === foot){
      foot.insertBefore(mOpt, startBtn);
      foot.insertBefore(sOpt, startBtn);
    } else {
      foot.appendChild(mOpt); foot.appendChild(sOpt);
    }
    document.getElementById('csModel').addEventListener('click', cycleModel);
    document.getElementById('csMoveset').addEventListener('click', cycleMoveset);
    return true;
  }
  function watchSelect(){
    if (!window.MutationObserver) return;
    var obs = new MutationObserver(function(){ renderCyclers(); });
    ['csPlateP1', 'csPlateP2', 'csAttire'].forEach(function(id){
      var el = document.getElementById(id);
      if (el) obs.observe(el, { childList:true, characterData:true, subtree:true, attributes:true });
    });
  }
  (function tryInstall(n){
    if (installCyclers()){ watchSelect(); renderCyclers(); return; }
    if (n < 40) setTimeout(function(){ tryInstall(n + 1); }, 500);
  })(0);
  // the moveset registry loads async; re-render once it lands (max 30s)
  (function pollRegistry(n){
    if (n > 30) return;
    var MS = window.BANNON_MOVESET_SOURCES;
    if (MS && MS.loaded && MS.loaded()){ renderCyclers(); return; }
    setTimeout(function(){ pollRegistry(n + 1); }, 1000);
  })(0);

  // ── HUD bridge ─────────────────────────────────────────────────────────────
  // Live match state for GameClient's HUD2K. Every field is read off the real
  // engine state — nothing is invented:
  //   vitality     hp / maxHp (the engine's regen-after-2s is already in hp)
  //   stamina      stamina / maxStamina
  //   specialMeter momentum 0..100 (a signature costs 50)
  //   finisherMeter _finBank 0..3 — the engine's OWN 3-stock bank (v154: a
  //                signature banks a finisher, max 3; spending one fires it)
  //   signatureReady momentum >= 50 (the engine's signature threshold)
  //   finisherReady  momentum >= 100 or a banked finisher (the engine's rule)
  //   limbDamage   the engine tracks NO per-limb damage percentages — only a
  //                dislocated limb (submission cranked past 0.85 pressure).
  //                A dislocated limb reads 100, everything else 0.
  //   paybackName  the fighter's loadout major payback (BANNON_PAYBACKS)
  //   paybackReady not fired this match AND momentum >= 55 (fire()'s floor)
  //   cooldownSeconds downTimer while down, else 0
  //   danger       false — no KO match type exists in the engine
  //   managers     [] — managers have no in-match vitality in the engine
  function fighterState(f, side){
    if (!f) return null;
    var maxHp = f.maxHp || 10000, maxSt = f.maxStamina || 100;
    var mom = f.momentum || 0;
    var bank = f._finBank || 0;
    var keyName = '';
    try{ keyName = key((f.opts && f.opts.name) || f.name || ''); }catch(e){}
    var limb = { head:0, torso:0, leftArm:0, rightArm:0, leftLeg:0, rightLeg:0 };
    try{
      var dl = f._limbDamage && f._limbDamage._dislocated;
      if (dl === 'armL') limb.leftArm = 100;
      else if (dl === 'armR') limb.rightArm = 100;
      else if (dl === 'legL') limb.leftLeg = 100;
      else if (dl === 'legR') limb.rightLeg = 100;
    }catch(e){}
    var pbName = '', pbReady = false;
    try{
      var PB = window.BANNON_PAYBACKS;
      if (PB && PB.loadoutOf){
        var lo = PB.loadoutOf(f) || {};
        if (lo.major && PB.byId){ var pb = PB.byId(lo.major); if (pb) pbName = pb.label || pb.id || ''; }
        var fired = false;
        if (PB.log){ var lg = PB.log() || []; for (var i = 0; i < lg.length; i++) if (lg[i] && lg[i].by === keyName){ fired = true; break; } }
        pbReady = !!lo.major && !fired && mom >= 55;
      }
      if (!pbName){
        var setup = window.MATCH_SETUP || {};
        pbName = (setup[side + 'Payback'] || '').split(' (')[0] || '';
      }
    }catch(e){}
    var down = false, cool = 0;
    try{
      down = !!(f.isDown && f.isDown());
      cool = down ? Math.max(0, f.downTimer || 0) : 0;
    }catch(e){}
    return {
      name: (f.opts && f.opts.name) || f.name || '',
      key: keyName,
      vitality: Math.max(0, Math.min(100, Math.round(100 * (f.hp || 0) / maxHp))),
      stamina: Math.max(0, Math.min(100, Math.round(100 * (f.stamina || 0) / maxSt))),
      specialMeter: Math.max(0, Math.min(100, Math.round(mom))),
      finisherMeter: Math.max(0, Math.min(3, bank)),
      signatureReady: mom >= 50,
      finisherReady: mom >= 100 || bank > 0,
      limbDamage: limb,
      paybackName: pbName,
      paybackReady: pbReady,
      cooldownSeconds: +cool.toFixed(1),
      danger: false,
      managers: []
    };
  }
  function getState(){
    var F = null;
    try{ F = (typeof fighters !== 'undefined') ? fighters : null; }catch(e){}
    var gs = null, rt = null, cr = null, p1r = null, p2r = null;
    try{ gs = (typeof gameState !== 'undefined') ? gameState : null; }catch(e){}
    try{ rt = (typeof roundTimer !== 'undefined') ? roundTimer : null; }catch(e){}
    try{ cr = (typeof currentRound !== 'undefined') ? currentRound : null; }catch(e){}
    try{ p1r = (typeof p1Rounds !== 'undefined') ? p1Rounds : null; }catch(e){}
    try{ p2r = (typeof p2Rounds !== 'undefined') ? p2Rounds : null; }catch(e){}
    return {
      v: 1, t: Date.now(), live: gs === 'fight',
      p1: (F && F[0]) ? fighterState(F[0], 'p1') : null,
      p2: (F && F[1]) ? fighterState(F[1], 'p2') : null,
      match: { state: gs, round: cr, p1Rounds: p1r, p2Rounds: p2r,
               clockSeconds: (rt === Infinity) ? null : rt }
    };
  }
  var lastSent = '', lastSentAt = 0, sent = 0;
  function sendNow(){
    if (typeof window === 'undefined' || window.parent === window) return false;
    var st;
    try{ st = getState(); }catch(e){ return false; }
    var s = '';
    try{ s = JSON.stringify(st); }catch(e){ return false; }
    var now = Date.now();
    // change-gated: an idle menu posts at most once a second
    if (s === lastSent && now - lastSentAt < 1000) return false;
    try{ window.parent.postMessage({ type:'BANNON_HUD', v:1, state:st }, '*'); }catch(e){ return false; }
    lastSent = s; lastSentAt = now; sent++;
    return true;
  }
  window.BANNON_HUD_BRIDGE = {
    getState: getState, sendNow: sendNow,
    stats: function(){ return { sent: sent, lastSentAt: lastSentAt, embedded: window.parent !== window }; }
  };
  try{ setInterval(function(){ try{ sendNow(); }catch(e){} }, 100); }catch(e){}

  // ── inbound messages from the parent frame (GameClient) ────────────────────
  window.addEventListener('message', function(ev){
    var d = ev && ev.data;
    if (!d || typeof d !== 'object' || typeof d.type !== 'string') return;
    try{
      if (d.type === 'BANNON_HUD_REQUEST'){ sendNow(); }
      else if (d.type === 'BANNON_SET_MODEL' && d.key){
        setModelPick(d.key, d.pick);
        try{ renderCyclers(); }catch(e){}
      }
      else if (d.type === 'BANNON_SET_MOVESET' && d.key){
        setMovesetPick(d.key, d.src);
        try{ renderCyclers(); }catch(e){}
      }
      else if (d.type === 'BANNON_START_MATCH' && d.p1 && d.p2){
        // GameClient's select screen drives the engine: set MATCH_SETUP and
        // ring the bell. Names are normalized to engine keys (uppercase).
        // The caller posts BANNON_SET_MODEL / BANNON_SET_MOVESET FIRST in
        // the same flush — postMessage preserves order, so startFight sees
        // the stored picks. No attire fields: the model pick IS the body,
        // and the startFight wrap applies a stored PROCEDURAL pick only
        // when the slot has no explicit attire.
        try{
          window.MATCH_SETUP = {
            p1Name: key(d.p1), p2Name: key(d.p2),
            p1Control: d.p1Control || 'YOU', p2Control: d.p2Control || 'CPU'
          };
          if (typeof window.startFight === 'function') window.startFight();
        }catch(e){}
      }
      else if (d.type === 'SYNC_ARENA' && d.payload && typeof d.payload === 'object'){
        // GameClient's arena sync (previously dead — the engine had no
        // message listener at all). Persist so the ring brick reads it at
        // boot, and apply the live-mappable fields now.
        try{ lsSet('customArena', JSON.stringify(d.payload)); }catch(e){}
        try{ if (d.payload.ringModel && window.BANNON_RING_GLB && window.BANNON_RING_GLB.setSource) window.BANNON_RING_GLB.setSource(d.payload.ringModel); }catch(e){}
        try{ if (typeof d.payload.ropePhysics === 'boolean' && window.BANNON_ROPES_RAPIER && window.BANNON_ROPES_RAPIER.setEnabled) window.BANNON_ROPES_RAPIER.setEnabled(d.payload.ropePhysics); }catch(e){}
      }
      // NOTE: SYNC_SUPERSTAR_DNA is deliberately NOT handled — the engine has
      // no consumer for it (nothing reads 'customSuperstar'), so storing it
      // would imply a sync that does not happen. That is a pre-existing gap.
    }catch(e){}
  });

  // ── public API ─────────────────────────────────────────────────────────────
  window.BANNON_FRONTEND = {
    modelsFor: modelsFor, movesetsFor: movesetsFor,
    modelPick: modelPick, setModelPick: setModelPick,
    movesetPick: movesetPick, setMovesetPick: setMovesetPick,
    renderCyclers: renderCyclers,
    status: function(){
      var picks = {};
      try{
        for (var i = 0; i < window.localStorage.length; i++){
          var k = window.localStorage.key(i);
          if (k && k.indexOf('bannon_model_pick_') === 0) picks[k.slice(18)] = lsGet(k);
        }
      }catch(e){}
      return { picks: picks, cyclers: !!document.getElementById('csModel'),
               hud: window.BANNON_HUD_BRIDGE ? window.BANNON_HUD_BRIDGE.stats() : null };
    }
  };
  try{ console.log('%c[BANNON_FRONTEND] live — model/moveset picks + select-screen cyclers + HUD bridge','color:#7CFC00'); }catch(e){}
})();
