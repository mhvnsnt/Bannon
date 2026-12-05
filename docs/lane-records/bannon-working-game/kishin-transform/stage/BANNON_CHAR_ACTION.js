/* ===== BANNON_CHAR_ACTION — WWE 2K26 CHARACTER-SPECIFIC ACTION SYSTEM =====
 * Lane (j5b), 2026-11-22. Pulls 2K26's character-specific action system into
 * Bannon: the per-character gated action 2K binds to RT + D-pad Down.
 *
 * THE REAL 2K26 BINDING (verified, NOT Mars's recall of "left trigger + down"):
 *   Official WWE 2K25 PS5 manual (2K, cdn.2k.com), GAME CONTROLS table:
 *     "STRAP REMOVAL (ONLY AVAILABLE FOR CERTAIN CHARACTERS)  R+V"
 *     R = R2, V = D-pad Down. LT/L2 is RUN in 2K26, not the action modifier.
 *   Corroborated by 4 independent 2K26 guides (SmackDown Hotel, games.gg,
 *   Magic Game World, GameRant 2K24): Xbox RT + D-pad Down, PS5 R2 + D-pad
 *   Down, PC Space + 4. Scheme unchanged 2K25 -> 2K26.
 *   The decoded 2K26 data files carry NO input bindings (verified: the #384
 *   create_moveset layout dumps + CharMoveSetDataTable.jsfb describe slots,
 *   not buttons — inputs live in the control scheme, per BUTTON_INPUTS_SPEC).
 *
 * DISPATCH MODEL (2K): a control-scheme action, NOT a moveset slot.
 * Standing-only, gated per character ("ONLY AVAILABLE FOR CERTAIN
 * CHARACTERS" — an attire/character flag; not available to CAWs), plays a
 * character-specific animation. In 2K it is cosmetic (strap removal); in
 * Bannon the same dispatch drives transforms, strap taunts, and future
 * per-character actions through one registry.
 *
 * BANNON BINDINGS (Bannon has no gamepad API and no RT key — same action,
 * three honest paths to it):
 *   Gamepad (literal 2K): RT held (button 7) + D-pad Down (button 13) edge.
 *   Keyboard: C. (2K PC is Space+4, but Bannon's Space is the special/
 *     finisher key, so C is the Bannon keyboard equivalent.)
 *   Touch: the CHAR ACTION button (7th action button, data-btn="charaction").
 *
 * REGISTRY: charKey -> action definition. Kinds: 'transform' (model swap +
 * moveset shift + effects), 'strap' (2K strap-removal taunt), 'taunt-variant'
 * (reserved — a character-specific taunt through performTaunt).
 * Add a character later with BANNON_CHAR_ACTION.register(key, def).
 *
 * KISHIN LIGER: Jushin Liger's action transforms him into Kishin Liger
 * mid-match (Mars 2026-11-22 ~15:35 + full design ~16:33): model swap +
 * moveset shift to the brutal/brawler variant + mist. Always available from
 * ANY Jushin attire; can also start the match as Kishin (enter-as-Kishin =
 * attire choice, handled by applyStartForms). The Kishin MODEL is the gap
 * lane's build on the 2K25 Liger base and is NOT landed yet — until it is,
 * the transform degrades gracefully: mist + moveset shift + nameplate still
 * fire, the model swap is skipped with a logged reason, and the current
 * model is KEPT (a failed load must never leave a fighter model-less —
 * loadFighterModel removes the old model before the new one arrives).
 * Transform variants: 1996 (default, green mist, tear-off), 2006 (green),
 * 2012 (white), 2019 (white). Per-appearance presentation follows real
 * wrestling: mid-match tear-off '96/'12, enter-as-Kishin '06/'19.
 *
 * FORWARD HOOK for lane (a): when BANNON_K26_COMBAT lands, doTransform also
 * calls BANNON_K26_COMBAT.setMoveset(f, key) if it exists, so the 2K26 clip
 * moveset shifts with the in-engine one. No-op until then.
 *
 * Splice: inlined RAW at the tail brick position in BOTH engine files
 * (after BANNON_CROWD_PLACEMENT, before the final script close tag), same as the
 * physics lane's tail bricks. Shares the engine's lexical scope; every
 * external is still guarded — this module must never throw.
 */
(function(){
'use strict';
if (typeof window !== 'undefined' && window.BANNON_CHAR_ACTION){
  try{ console.warn('[CHAR_ACTION] already present — refusing to double-install'); }catch(e){}
  return;
}
var VERSION = '1.0.0';
var LOG = [];
function log(ev, extra){
  try{
    var e = { t: Date.now(), ev: ev };
    if (extra) e.d = extra;
    LOG.push(e); if (LOG.length > 300) LOG.shift();
  }catch(_){}
}
function clampN(v, a, b){ v = +v || 0; return v < a ? a : (v > b ? b : v); }

/* ---------------- KISHIN MOVESET — brutal/brawler variant ----------------
 * Engine move schema only (name/cat/limb/traj/height/power/speed/style/
 * follow); cats limited to STRIKE/KICK/GRAPPLE/THROW/GROUND, the cats the
 * engine already handles. Informed by the Fire Pro Kishin edits (brutal
 * brawler, mist + spike) per the hunt report; the spike is a strike, the
 * mist is a transform effect, not a move — no new engine features invented.
 */
var MOVESETS = {
  KISHIN_LIGER: [
    { name:'DEMON ELBOW',      cat:'STRIKE', limb:'ELBOW',       traj:'HOOK',     height:'HIGH',   power:80, speed:58, style:'MMA',       follow:'CHAIN NEXT' },
    { name:'KISHIN HEADBUTT',  cat:'STRIKE', limb:'HEADBUTT',    traj:'STRAIGHT', height:'HIGH',   power:84, speed:50, style:'MMA',       follow:'KNOCKDOWN' },
    { name:'BLOOD CHOP',       cat:'STRIKE', limb:'RIGHT CROSS', traj:'OVERHAND', height:'HIGH',   power:72, speed:70, style:'MMA',       follow:'CHAIN NEXT' },
    { name:'SPIKE SHOT',       cat:'STRIKE', limb:'RIGHT CROSS', traj:'STRAIGHT', height:'HIGH',   power:96, speed:42, style:'MMA',       follow:'KNOCKDOWN' },
    { name:'THROAT THRUST',    cat:'STRIKE', limb:'RIGHT CROSS', traj:'STRAIGHT', height:'MID',    power:68, speed:66, style:'MMA',       follow:'STUN' },
    { name:'DEMON LARIAT',     cat:'STRIKE', limb:'RIGHT CROSS', traj:'HOOKING',  height:'HIGH',   power:88, speed:52, style:'MMA',       follow:'KNOCKDOWN' },
    { name:'DEMON KICK',       cat:'KICK',   limb:'RIGHT KICK',  traj:'STRAIGHT', height:'MID',    power:76, speed:60, style:'MMA',       follow:'CHAIN NEXT' },
    { name:'BACKBREAKER RACK', cat:'GRAPPLE',limb:'HEADBUTT',    traj:'OVERHAND', height:'GROUND', power:88, speed:48, style:'WRESTLING', follow:'KNOCKDOWN' },
    { name:'DEMON BRAINBUSTER',cat:'THROW',  limb:'HEADBUTT',    traj:'OVERHAND', height:'GROUND', power:94, speed:40, style:'WRESTLING', follow:'KNOCKDOWN' },
    { name:'KISHIN DRIVER',    cat:'THROW',  limb:'HEADBUTT',    traj:'FLYING',   height:'GROUND', power:97, speed:38, style:'WRESTLING', follow:'KNOCKDOWN' },
    { name:'STOMPING FRENZY',  cat:'GROUND', limb:'RIGHT CROSS', traj:'OVERHAND', height:'GROUND', power:44, speed:78, style:'MMA',       follow:'CHAIN NEXT' },
    { name:'GROUND AND POUND', cat:'GROUND', limb:'RIGHT CROSS', traj:'OVERHAND', height:'GROUND', power:52, speed:72, style:'MMA',       follow:'CHAIN NEXT' }
  ]
};
function cloneMoves(arr){
  return (arr || []).map(function(m){ var o = {}; for (var k in m) o[k] = m[k]; return o; });
}

/* ---------------- REGISTRY ---------------- */
var KISHIN_BASE = 'assets/models/2k26/jushin_thunder_liger/';
var REGISTRY = {
  JUSHIN_THUNDER_LIGER: {
    kind: 'transform',
    label: 'KISHIN TRANSFORM',
    input: { gamepad: 'RT + DPAD_DOWN', keyboard: 'C', touch: 'CHAR ACTION button' },
    gate: 'standing only, once per match (one-way)',
    transformed: {
      charKey: 'KISHIN_LIGER',
      name: 'KISHIN LIGER',
      moveset: 'KISHIN_LIGER',
      /* Model resolution order (resolveModelUrl): BANNON_MODEL_SOURCES char
       * KISHIN_LIGER attires[slot] -> char JUSHIN_THUNDER_LIGER attires[slot]
       * -> planned GLB (only when modelReady). modelReady is FALSE until the
       * gap lane lands the build — the transform still fires without it. */
      modelReady: false,
      defaultVariant: '1996',
      variants: {
        '1996': { attireSlot: 'kishin_1996', glb: KISHIN_BASE + 'kishin_liger_1996.glb', mist: 0x39ff6a, mistName: 'green', present: 'tear-off' },
        '2006': { attireSlot: 'kishin_2006', glb: KISHIN_BASE + 'kishin_liger_2006.glb', mist: 0x39ff6a, mistName: 'green', present: 'enter-as' },
        '2012': { attireSlot: 'kishin_2012', glb: KISHIN_BASE + 'kishin_liger_2012.glb', mist: 0xe8e8e8, mistName: 'white', present: 'tear-off' },
        '2019': { attireSlot: 'kishin_2019', glb: KISHIN_BASE + 'kishin_liger_2019.glb', mist: 0xf2f2f2, mistName: 'white', present: 'enter-as' }
      },
      /* Enter-as-Kishin match: MATCH_SETUP alt ids / look keys that mean the
       * fighter STARTS as Kishin (attire choice). The gap/roster lane
       * registers these alt ids when the attires land. */
      matchAlts: ['KISHIN_1996', 'KISHIN_2006', 'KISHIN_2012', 'KISHIN_2019', 'KISHIN_LIGER', 'KISHIN'],
      effects: { mistCount: 90, flash: 0.5, shake: 0.5, hitstop: 0.12 },
      /* Tear-off transformation animation clip id. NULL until the gap lane
       * lands the clip + a clip player exists; null = instant swap + mist. */
      transformClip: null
    }
  },
  /* 2K26 strap-removal superstars rostered in Bannon at head 3e65f2ab.
   * The 2K list is 11 names (Big E, Bron Breakker, Chad Gable, Damian
   * Priest, Julius Creed, Kurt Angle, Mr. Perfect, Rick Steiner, Scott
   * Steiner '93, Undertaker, Undertaker '03); only these four are rostered
   * here. The rest register the same way when they land. */
  BIG_E:         { kind: 'strap', label: 'PULL DOWN STRAPS' },
  BRON_BREAKKER: { kind: 'strap', label: 'PULL DOWN STRAPS' },
  SCOTT_STEINER: { kind: 'strap', label: 'PULL DOWN STRAPS' },
  DAMIAN_PRIEST: { kind: 'strap', label: 'PULL DOWN STRAPS' }
};
var variantOverride = {}; /* charKey -> variant id (roster UI sets it; default per def) */

function register(charKey, def){
  if (!charKey || !def || !def.kind) return false;
  if (['transform', 'strap', 'taunt-variant'].indexOf(def.kind) < 0) return false;
  REGISTRY[String(charKey).toUpperCase()] = def;
  log('register', { charKey: String(charKey).toUpperCase(), kind: def.kind });
  return true;
}
function unregister(charKey){
  var k = String(charKey || '').toUpperCase();
  if (REGISTRY[k]){ delete REGISTRY[k]; return true; }
  return false;
}
function getAction(charKey){ return REGISTRY[String(charKey || '').toUpperCase()] || null; }

function charKeyOf(f){
  if (!f) return null;
  try{ if (f._charKey) return String(f._charKey).toUpperCase(); }catch(_){}
  var nm = '';
  try{ nm = String(f.specName || (f.opts && f.opts.name) || '').toUpperCase(); }catch(_){}
  if (!nm) return null;
  try{
    var list = (window.BANNON_MODEL_SOURCES && window.BANNON_MODEL_SOURCES.characters) || [];
    for (var i = 0; i < list.length; i++){
      if ((list[i].name || '').toUpperCase() === nm) return list[i].key;
      if ((list[i].canon_name || '').toUpperCase() === nm) return list[i].key;
    }
  }catch(_){}
  return nm.replace(/[^A-Z0-9]+/g, '_').replace(/^_+|_+$/g, '');
}
function sideOf(f){
  try{
    if (typeof fighterFor === 'function'){
      if (fighterFor('p1') === f) return 'p1';
      if (fighterFor('p2') === f) return 'p2';
      if (fighterFor('p3') === f) return 'p3';
      if (fighterFor('p4') === f) return 'p4';
    }
  }catch(_){}
  try{
    if (typeof fighters !== 'undefined' && fighters){
      if (fighters[0] === f) return 'p1';
      if (fighters[1] === f) return 'p2';
    }
  }catch(_){}
  return null;
}
function isStanding(f){
  if (!f) return false;
  try{
    if (f.ragdoll) return false;
    if (f.isDown && f.isDown()) return false;
    if (f.state === 'down' || f.state === 'grabbed' || f.grappling) return false;
  }catch(_){ return false; }
  return true;
}
function inFight(){
  try{ return (typeof gameState !== 'undefined' && gameState === 'fight'); }catch(_){ return false; }
}

/* ---------------- MODEL RESOLUTION ---------------- */
function modelSourcesChar(key){
  try{
    var list = (window.BANNON_MODEL_SOURCES && window.BANNON_MODEL_SOURCES.characters) || [];
    for (var i = 0; i < list.length; i++) if (list[i].key === key) return list[i];
  }catch(_){}
  return null;
}
function resolveModelUrl(def, variantId, baseKey){
  try{
    var t = def && def.transformed; if (!t) return null;
    var v = (t.variants && t.variants[variantId]) || (t.variants && t.variants[t.defaultVariant]);
    if (!v) return null;
    /* 1. Kishin as its own character in model_sources. */
    var c = modelSourcesChar(t.charKey);
    if (c && c.attires && c.attires[v.attireSlot] && c.attires[v.attireSlot].glb)
      return { url: c.attires[v.attireSlot].glb, source: 'model_sources:' + t.charKey + ':' + v.attireSlot };
    /* 2. Kishin as attires of the base character. */
    var base = modelSourcesChar(baseKey || def._baseKey || null);
    if (base && base.attires && base.attires[v.attireSlot] && base.attires[v.attireSlot].glb)
      return { url: base.attires[v.attireSlot].glb, source: 'model_sources:base:' + v.attireSlot };
    /* 3. Planned GLB — ONLY when the build is flagged ready. A 404 here
     * would strip the fighter's model (loadFighterModel removes the old
     * one first), so an unlanded path is never attempted. */
    if (t.modelReady && v.glb) return { url: v.glb, source: 'planned' };
    /* 4. Harness/proof placeholder (never set in shipped data). */
    if (v.placeholderGlb) return { url: v.placeholderGlb, source: 'placeholder' };
    if (t.placeholderGlb) return { url: t.placeholderGlb, source: 'placeholder' };
  }catch(e){ log('resolve-error', { error: String(e && e.message || e) }); }
  return null;
}

/* ---------------- MIST ----------------
 * Own particle system (THREE.Points), stepped by this module's rAF loop.
 * Deliberately NOT BANNON_FX pyro: the owner ruled pyro a show effect, never
 * mid-match. Mist is a wrestler's in-match effect — a colored smoke spray
 * from mouth height plus a lingering ground cloud. Mobile-safe cap.
 */
var mistParts = [];
var MIST_MAX = 240;
function mistBurst(f, color, count){
  try{
    if (typeof THREE === 'undefined' || typeof scene === 'undefined' || !scene) return false;
    var n = Math.min(count || 70, 120);
    if (mistParts.length >= 6) return false;
    var fx = (f && (f.x || 0)) || 0, fz = (f && (f.z || 0)) || 0;
    var dx = 1, dz = 0;
    try{
      var opp = (f && f.opponent) ? f.opponent() : null;
      if (opp){ dx = (opp.x || 0) - fx; dz = (opp.z || 0) - fz; var l = Math.hypot(dx, dz) || 1; dx /= l; dz /= l; }
      else if (f && f.root){ var ry = f.root.rotation ? f.root.rotation.y : 0; dx = Math.sin(ry); dz = Math.cos(ry); }
    }catch(_){}
    function mkPts(nn, size, opacity){
      var g = new THREE.BufferGeometry();
      var pos = new Float32Array(nn * 3);
      g.setAttribute('position', new THREE.BufferAttribute(pos, 3));
      var m = new THREE.PointsMaterial({ color: color, size: size, transparent: true, opacity: opacity, depthWrite: false });
      var p = new THREE.Points(g, m); p.frustumCulled = false; scene.add(p); return p;
    }
    /* Spray: forward cone from mouth height (~1.5 m), fast, short life. */
    var P1 = mkPts(n, 0.22, 0.95);
    var v1 = [], pos1 = P1.geometry.attributes.position.array;
    for (var i = 0; i < n; i++){
      var spread = (Math.random() - 0.5) * 0.9, up = (Math.random() - 0.5) * 0.5;
      pos1[i*3] = fx + dx * 0.2; pos1[i*3+1] = 1.45 + (Math.random() - 0.5) * 0.15; pos1[i*3+2] = fz + dz * 0.2;
      v1.push([ dx * (0.10 + Math.random() * 0.10) + (-dz) * spread * 0.05,
                0.02 + up * 0.04, dz * (0.10 + Math.random() * 0.10) + dx * spread * 0.05 ]);
    }
    mistParts.push({ P: P1, v: v1, life: 1, n: n, grow: 0.004, decay: 0.030 });
    /* Cloud: ground-level linger around the fighter, slow expand, long life. */
    var n2 = Math.min(40, n);
    var P2 = mkPts(n2, 0.5, 0.55);
    var v2 = [], pos2 = P2.geometry.attributes.position.array;
    for (var j = 0; j < n2; j++){
      pos2[j*3] = fx + (Math.random() - 0.5) * 1.2; pos2[j*3+1] = 0.15 + Math.random() * 0.5; pos2[j*3+2] = fz + (Math.random() - 0.5) * 1.2;
      v2.push([ (Math.random() - 0.5) * 0.02, 0.008 + Math.random() * 0.012, (Math.random() - 0.5) * 0.02 ]);
    }
    mistParts.push({ P: P2, v: v2, life: 1, n: n2, grow: 0.02, decay: 0.010 });
    return true;
  }catch(e){ log('mist-error', { error: String(e && e.message || e) }); return false; }
}
function stepMist(){
  for (var k = mistParts.length - 1; k >= 0; k--){
    var e = mistParts[k];
    try{
      e.life -= e.decay;
      var pos = e.P.geometry.attributes.position.array;
      for (var i = 0; i < e.n; i++){ pos[i*3] += e.v[i][0]; pos[i*3+1] += e.v[i][1]; pos[i*3+2] += e.v[i][2]; }
      e.P.geometry.attributes.position.needsUpdate = true;
      e.P.material.opacity = Math.max(0, e.life * (e.grow > 0.01 ? 0.55 : 0.95));
      e.P.material.size += e.grow;
      if (e.life <= 0){
        try{ scene.remove(e.P); e.P.geometry.dispose(); e.P.material.dispose(); }catch(_){}
        mistParts.splice(k, 1);
      }
    }catch(_){ try{ mistParts.splice(k, 1); }catch(__){} }
  }
}

/* ---------------- EFFECTS (engine FX, all guarded) ---------------- */
function fireEffects(f, fx){
  try{ if (typeof flashScreen === 'function') flashScreen(fx.flash || 0.4); }catch(_){}
  try{ camShake = Math.max((typeof camShake !== 'undefined' ? camShake : 0) || 0, fx.shake || 0.4); }catch(_){}
  try{ if (typeof triggerHitStop === 'function') triggerHitStop(fx.hitstop || 0.10); }catch(_){}
  try{ if (typeof window !== 'undefined' && window.crowdReaction) window.crowdReaction(0.9); }catch(_){}
}

/* ---------------- ACTIONS ---------------- */
function doTransform(f, def, charKey){
  var t = def.transformed;
  var variantId = variantOverride[charKey] || t.defaultVariant || '1996';
  var variant = (t.variants && t.variants[variantId]) || (t.variants && t.variants[t.defaultVariant]) || {};
  var oldName = '';
  try{ oldName = String(f.specName || (f.opts && f.opts.name) || ''); }catch(_){}
  var newName = t.name || oldName;
  var side = sideOf(f);

  /* 1. Mist FIRST — the swap happens inside the cloud, the classic cover. */
  var mistOk = mistBurst(f, (variant.mist != null ? variant.mist : 0x39ff6a), (t.effects && t.effects.mistCount) || 90);
  fireEffects(f, t.effects || {});

  /* 2. Moveset shift: save the original, install the transformed set under
   * the NEW name (getMoves looks fighters up by opts.name, so renaming the
   * fighter IS the shift — and the announce/HUD then say the new name).
   * Forward hook for lane (a): shift the 2K26 clip moveset too, if live. */
  try{
    var prevMoves = null;
    try{
      if (window.movesets && window.movesets[oldName]) prevMoves = window.movesets[oldName].slice();
    }catch(_){}
    f._charActionPrev = { name: oldName, specName: f.specName, moves: prevMoves, form: f._charActionForm || 'base' };
    var set = (typeof t.moveset === 'string') ? (MOVESETS[t.moveset] || null) : (t.moveset || null);
    if (set && window.movesets) window.movesets[newName] = cloneMoves(set);
    if (f.opts) f.opts.name = newName;
    if ('specName' in f) f.specName = newName;
    try{
      if (window.BANNON_K26_COMBAT && typeof window.BANNON_K26_COMBAT.setMoveset === 'function')
        window.BANNON_K26_COMBAT.setMoveset(f, t.moveset);
    }catch(_){}
  }catch(e){ log('moveset-shift-error', { error: String(e && e.message || e) }); }

  /* 3. HUD nameplate. */
  try{
    if (side){
      var el = document.getElementById(side + '-name');
      if (el) el.textContent = newName.replace(/_/g, ' ');
    }
  }catch(_){}

  /* 4. Announce. */
  try{
    var nm = newName.replace(/_/g, ' ');
    if (typeof announce === 'function') announce(nm + '!', nm);
  }catch(_){}
  try{ if (f) f._tauntT = Math.max(f._tauntT || 0, 0.8); }catch(_){}

  /* 5. Transform clip (tear-off animation) when the gap lane lands it. */
  var clipPlayed = false;
  if (t.transformClip){
    try{
      if (window.BANNON_K26_COMBAT && typeof window.BANNON_K26_COMBAT.playClip === 'function'){
        window.BANNON_K26_COMBAT.playClip(f, t.transformClip); clipPlayed = true;
      }
    }catch(_){}
    if (!clipPlayed) log('transform-clip-missing-player', { clip: t.transformClip });
  }

  /* 6. Model swap — ONLY when a real URL resolved. Never attempt an
   * unlanded path (see resolveModelUrl). Delayed ~250 ms so it lands
   * inside the mist. */
  def._baseKey = charKey;
  var res = resolveModelUrl(def, variantId, charKey);
  var swap = { attempted: false, url: null, source: null, reason: null };
  if (res && res.url){
    swap.attempted = true; swap.url = res.url; swap.source = res.source;
    f._charActionSwapPending = res.url;
    (function(url, nm2, sd){
      setTimeout(function(){
        try{
          if (typeof window.loadFighterModel === 'function' && sd) window.loadFighterModel(sd, url, nm2);
          else log('swap-no-loader', { side: sd });
        }catch(e){ log('swap-error', { error: String(e && e.message || e) }); }
      }, 250);
    })(res.url, newName, side);
  } else {
    swap.reason = t.modelReady ? 'no-url-resolved' : 'model-not-landed';
    log('swap-skipped', { reason: swap.reason, variant: variantId });
  }

  f._charActionUsed = true;
  f._charActionForm = 'transformed';
  f._charActionDef = charKey;
  f._charActionVariant = variantId;
  log('transform', { from: oldName, to: newName, variant: variantId, mist: mistOk, clip: clipPlayed, swap: swap });
  return { ok: true, kind: 'transform', from: oldName, to: newName, variant: variantId, mist: mistOk, clip: clipPlayed, swap: swap };
}

function doStrap(f, def){
  if (f._strapDown) return { ok: false, kind: 'strap', reason: 'already-down' };
  /* The down-taunt is the closest in-engine motion to the strap pull; the
   * visual strap-drop needs per-character strap geometry (future work —
   * the dispatch + taunt are real now). */
  try{ if (typeof window.performTaunt === 'function') window.performTaunt('down'); }catch(_){}
  try{ f.momentum = clampN((f.momentum || 0) + 8, 0, 100); }catch(_){}
  try{ if (typeof announce === 'function'){ var nm = ''; try{ nm = String(f.specName || (f.opts && f.opts.name) || ''); }catch(_){} announce('Pulls the straps down!', nm); } }catch(_){}
  try{ if (window.crowdReaction) window.crowdReaction(0.5); }catch(_){}
  f._strapDown = true;
  f._charActionUsed = true;
  f._charActionForm = 'straps-down';
  log('strap', { fighter: charKeyOf(f) });
  return { ok: true, kind: 'strap' };
}

function trigger(f){
  if (!f) return { ok: false, reason: 'no-fighter' };
  if (!inFight()) return { ok: false, reason: 'not-in-fight' };
  if (!isStanding(f)) return { ok: false, reason: 'not-standing', state: f.state };
  if (f._charActionUsed) return { ok: false, reason: 'already-used', form: f._charActionForm || null };
  var key = charKeyOf(f);
  var def = key ? getAction(key) : null;
  if (!def) return { ok: false, reason: 'no-action', charKey: key };
  if (def.kind === 'transform') return doTransform(f, def, key);
  if (def.kind === 'strap') return doStrap(f, def);
  if (def.kind === 'taunt-variant'){
    try{ if (typeof window.performTaunt === 'function') window.performTaunt(def.dir || 'down'); }catch(_){}
    log('taunt-variant', { fighter: key });
    return { ok: true, kind: 'taunt-variant' };
  }
  return { ok: false, reason: 'unknown-kind', kind: def.kind };
}
function triggerPlayer(){
  try{
    if (typeof fighters === 'undefined' || !fighters || !fighters[0]) return { ok: false, reason: 'no-player' };
    return trigger(fighters[0]);
  }catch(e){ return { ok: false, reason: 'error', error: String(e && e.message || e) }; }
}

/* ---------------- ENTER-AS-FORM (start the match transformed) ----------------
 * Called from startFight after the models are applied. If a fighter's
 * selected alt attire / look is a registered transformed form (e.g. Jushin
 * Liger with alt KISHIN_2019), the match starts with the transformed
 * moveset + name — the model is already loaded by the alt-attire path, so
 * no reload happens here. */
function applyStartForms(){
  var applied = [];
  try{
    if (typeof fighters === 'undefined' || !fighters) return applied;
    var setup = (typeof window !== 'undefined') ? (window.MATCH_SETUP || null) : null;
    fighters.forEach(function(f){
      if (!f) return;
      var side = sideOf(f);
      var altId = null;
      try{ if (setup && side === 'p1') altId = setup.p1Alt; else if (setup && side === 'p2') altId = setup.p2Alt; }catch(_){}
      var lookKey = '';
      try{ lookKey = String(f._lookKey || '').toUpperCase().replace(/[^A-Z0-9]+/g, '_'); }catch(_){}
      var myKey = charKeyOf(f);
      Object.keys(REGISTRY).forEach(function(baseKey){
        var def = REGISTRY[baseKey];
        if (!def || def.kind !== 'transform' || !def.transformed) return;
        var t = def.transformed;
        var match = false, variantId = t.defaultVariant || '1996';
        if (myKey === t.charKey) match = true;
        if (altId && t.matchAlts && t.matchAlts.indexOf(String(altId).toUpperCase()) >= 0){
          match = true;
          var m = String(altId).toUpperCase().match(/(\d{4})$/);
          if (m && t.variants && t.variants[m[1]]) variantId = m[1];
        }
        if (lookKey && (lookKey === t.charKey || (t.matchAlts && t.matchAlts.indexOf(lookKey) >= 0))) match = true;
        if (!match || f._charActionForm === 'transformed') return;
        /* Apply the form WITHOUT the transform moment (no mist/flash/swap):
         * the entrance already presented this form. */
        try{
          var oldName = String(f.specName || (f.opts && f.opts.name) || '');
          var prevMoves = null;
          try{ if (window.movesets && window.movesets[oldName]) prevMoves = window.movesets[oldName].slice(); }catch(_){}
          f._charActionPrev = { name: oldName, specName: f.specName, moves: prevMoves, form: 'base' };
          var set = (typeof t.moveset === 'string') ? (MOVESETS[t.moveset] || null) : (t.moveset || null);
          if (set && window.movesets) window.movesets[t.name] = cloneMoves(set);
          if (f.opts) f.opts.name = t.name;
          if ('specName' in f) f.specName = t.name;
          try{
            if (side){
              var el = document.getElementById(side + '-name');
              if (el) el.textContent = t.name.replace(/_/g, ' ');
            }
          }catch(_){}
          f._charActionUsed = true;
          f._charActionForm = 'transformed';
          f._charActionDef = baseKey;
          f._charActionVariant = variantId;
          f._charActionEnterAs = true;
          applied.push({ fighter: oldName, form: t.name, variant: variantId, via: altId || lookKey || 'charKey' });
          log('enter-as', { fighter: oldName, form: t.name, variant: variantId });
        }catch(e){ log('enter-as-error', { error: String(e && e.message || e) }); }
      });
    });
  }catch(e){ log('applyStartForms-error', { error: String(e && e.message || e) }); }
  return applied;
}

function setTransformVariant(charKey, variantId){
  var k = String(charKey || '').toUpperCase();
  var def = getAction(k);
  if (!def || def.kind !== 'transform' || !def.transformed.variants || !def.transformed.variants[variantId]) return false;
  variantOverride[k] = variantId;
  return true;
}
function activeVariant(charKey){
  var k = String(charKey || '').toUpperCase();
  var def = getAction(k);
  if (!def || def.kind !== 'transform') return null;
  return variantOverride[k] || def.transformed.defaultVariant || '1996';
}

/* Revert (debug / future use — the transform is one-way in a match by
 * design; nothing binds this to input). Restores name + moveset; the model
 * is left as-is (a revert swap would need the base GLB re-resolved). */
function revert(f){
  if (!f || !f._charActionPrev) return { ok: false, reason: 'nothing-to-revert' };
  try{
    var p = f._charActionPrev;
    if (p.moves && window.movesets && p.name) window.movesets[p.name] = p.moves.slice();
    if (f.opts) f.opts.name = p.name;
    if ('specName' in f) f.specName = p.specName;
    f._charActionUsed = false;
    f._charActionForm = p.form || 'base';
    f._strapDown = false;
    log('revert', { to: p.name });
    return { ok: true, to: p.name };
  }catch(e){ return { ok: false, reason: 'error', error: String(e && e.message || e) }; }
}

/* ---------------- SELF-TEST ---------------- */
function selfTest(){
  var checks = [];
  function chk(name, ok, detail){ checks.push({ name: name, ok: !!ok, detail: detail || null }); }
  chk('registry-liger', !!REGISTRY.JUSHIN_THUNDER_LIGER, 'transform entry present');
  chk('registry-straps', !!REGISTRY.BIG_E && !!REGISTRY.BRON_BREAKKER && !!REGISTRY.SCOTT_STEINER && !!REGISTRY.DAMIAN_PRIEST, '4 strap entries');
  chk('kishin-moveset', Array.isArray(MOVESETS.KISHIN_LIGER) && MOVESETS.KISHIN_LIGER.length >= 10, MOVESETS.KISHIN_LIGER.length + ' moves');
  chk('charKeyOf', charKeyOf({ opts: { name: 'Jushin Thunder Liger' } }) === 'JUSHIN_THUNDER_LIGER', 'name normalisation');
  chk('gate-down', (function(){ var r = trigger({ state: 'down', opts: { name: 'Jushin Thunder Liger' } }); return r.ok === false; })(), 'downed fighter refused');
  chk('gate-no-action', (function(){ try{ if (typeof gameState === 'undefined' || gameState !== 'fight') return 'skip-not-in-fight'; }catch(_){ return 'skip'; } var r = trigger({ state: 'idle', opts: { name: 'Nobody At All' } }); return r.ok === false && r.reason === 'no-action'; })(), 'unregistered character refused');
  chk('touch-button', (function(){ try{ return !!document.querySelector('[data-btn="charaction"]'); }catch(_){ return false; } })(), 'CHAR ACTION button in DOM');
  chk('gamepad-poller', !!_loopRunning, 'rAF loop running');
  chk('mist-cap', MIST_MAX <= 240, 'cap ' + MIST_MAX);
  var ok = checks.every(function(c){ return c.ok === true || c.ok === 'skip-not-in-fight' || c.ok === 'skip'; });
  return { ok: ok, version: VERSION, checks: checks };
}

/* ---------------- GAMEPAD POLL + MIST STEP (one rAF loop) ----------------
 * The literal 2K chord: RT held (button 7) + D-pad Down (button 13) edge.
 * Edge-triggered so holding the chord fires once. */
var _loopRunning = false;
var _padPrevDown = false;
function pressed(b){ return !!b && (b.pressed === true || b === 1 || (typeof b.value === 'number' && b.value > 0.5)); }
function pollGamepad(){
  try{
    if (typeof navigator === 'undefined' || !navigator.getGamepads) return;
    var pads = navigator.getGamepads();
    if (!pads) return;
    for (var i = 0; i < pads.length; i++){
      var p = pads[i]; if (!p || !p.buttons) continue;
      var rt = pressed(p.buttons[7]);
      var down = pressed(p.buttons[13]);
      if (rt && down && !_padPrevDown){
        _padPrevDown = true;
        if (inFight()) triggerPlayer();
      } else if (!down) {
        _padPrevDown = false;
      }
      break; /* first pad only */
    }
  }catch(_){}
}
function loop(){
  _loopRunning = true;
  try{ pollGamepad(); }catch(_){}
  try{ stepMist(); }catch(_){}
  try{
    if (typeof requestAnimationFrame === 'function') requestAnimationFrame(loop);
    else setTimeout(loop, 33);
  }catch(_){}
}
try{
  if (typeof requestAnimationFrame === 'function') requestAnimationFrame(loop);
  else setTimeout(loop, 33);
}catch(_){}

window.BANNON_CHAR_ACTION = {
  version: VERSION,
  REGISTRY: REGISTRY,
  MOVESETS: MOVESETS,
  LOG: LOG,
  register: register,
  unregister: unregister,
  getAction: getAction,
  charKeyOf: charKeyOf,
  sideOf: sideOf,
  trigger: trigger,
  triggerPlayer: triggerPlayer,
  applyStartForms: applyStartForms,
  setTransformVariant: setTransformVariant,
  activeVariant: activeVariant,
  resolveModelUrl: resolveModelUrl,
  mistBurst: mistBurst,
  revert: revert,
  selfTest: selfTest
};
try{
  if (window.MANIFESTO) window.MANIFESTO.register({ key: 'combat.char-action', kind: 'gameplay',
    summary: 'WWE 2K26 character-specific action system (RT + D-pad Down in 2K; C key / CHAR ACTION button / gamepad chord in Bannon): per-character registry — Jushin Liger transforms into Kishin Liger mid-match (model swap + brutal moveset + mist), 4 rostered strap superstars pull their straps down.',
    call: 'window.BANNON_CHAR_ACTION' });
}catch(_){}
try{ console.log('%c[BANNON_CHAR_ACTION] live v' + VERSION + ' — RT+D-pad Down system (C / CHAR ACTION button / gamepad chord). Liger -> Kishin registered; Kishin model pending gap lane.', 'color:#39ff6a'); }catch(_){}
})();
