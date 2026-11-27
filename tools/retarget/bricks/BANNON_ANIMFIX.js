/* BANNON_ANIMFIX v1.0.0 — 2K26 BASE MOTION: RIGHT CLIP, RIGHT TIME, NO POPS (2026-11-27, BannonBot lane)
   Owner [pt41u]: "getting all the models perfected and moving ... looking like how WWE 2K26 models move,
   the animations all working from the right correct places ... we have to have their base perfected ...
   without all those bugs and glitches".
   MEASURED BEFORE THIS BRICK (headless Chrome, real keyboard input, virtual 30 fps clock, Sting 2K body vs
   Viper; evidence docs/evidence/model_anim_fix_2026-11-27/):
   1. BANNON_K26.auto asked for a held stance with play(f, STANCE, {loop:true, speed:0}); play() stores
      `opts.speed || 1`, so 0 became 1 and the "stance" LOOPED the whole 2K26 'Reach - Chop' attack clip.
      A 2K body chopped through idle, walk, block, stumble, flinch, rope grab, vault, pin cover, apron,
      turnbuckle climb and perch (head 1.06-1.49 m: a permanent crouch).
   2. Every clip change faded from the PROCEDURAL pose (the bones the puppet wrote that frame), not from the
      clip that was playing: a 0.12 s flash through the crushed puppet pose at each transition.
   3. While a clip owned a 2K body the model container still followed the procedural PELVIS (0.17-0.54 m
      off the fighter's ground position): in-place 2K clips slid with the puppet's sway (planted foot slid in
      144 of 187 locomotion frames).
   4. Key G both grabbed AND stripped the player's gear (BANNON_ATTIRE key handler), and the stripped garment
      spawned in BIND pose 1.15 m above where it already was (geometry is model-space), then stood upright
      on the mat as a floating T-pose jacket.
   5. The .json.jgz clip loader switched itself off for the session on the FIRST missing .jgz, so every clip
      that ships ONLY as .jgz (all 150 K26_* 2K26 strike/grapple clips) was never fetched again.
   WHAT THIS BRICK DOES (additive; every original stays in place; window.ANIMFIX = false restores the old path):
   - Owns a 2K body only in calm/locomotion/get-up states and hands EVERY other state to the engine and the
     clip bricks (K26_COMBAT, mocap, paired moves) — those states are not overridden by a looping attack.
   - Idle = a real 2K26 idle loop; walk / jog / run = real 2K26 locomotion clips, playback rate matched to
     the fighter's measured ground speed (feet plant), phase carried across walk<->jog<->run.
   - Two-slot crossfade: the outgoing CLIP keeps playing under the incoming one (no puppet flash).
   - Get-up = a real 2K26 get-up clip, chosen face-up / face-down from the ragdoll, progress-locked to the
     engine's own get-up stages (finishes the instant the engine stands him up), yaw-aligned to how he lay.
   - Model container sits on the fighter's ground position while a clip owns the body.
   - G = grab only; Shift+G and the GEAR button remove gear; the garment drops in its POSED shape, lies flat.
   - .jgz loader: a missing .jgz is remembered per clip instead of disabling .jgz for the whole session.
   Non-2K bodies are untouched by v1.0.0 (their Mixamo retarget set is a separate handoff item). */
(function(){
  'use strict';
  if (window.BANNON_ANIMFIX) return;
  var VERSION = '1.0.0';
  var CFG = {
    idle:  ['A55F81B6E80E4928'],
    stance:'17926A6CD2694320',
    walk:  { hash: '697799C1C6C0F01C', speed: 1.50 },
    jog:   { hash: '5650ECD59002AE53', speed: 2.85 },
    run:   { hash: '5650F2D59002B885', speed: 4.86 },
    getupUp:   ['6F090B371DC57850'],
    getupDown: ['A00B7C4868167529'],
    fade: 0.20, fadeLoco: 0.25, fadeOut: 0.18,
    walkMin: 0.25, jogMin: 2.1, runMin: 3.6
  };
  var ST = { frames: 0, plays: 0, handoffs: 0, getups: 0, lastErr: null, mode: [null, null], gzMiss: 0, gearKeys: 0, propsFixed: 0 };
  var OWN = { idle:1, ready:1, walk:1, block:1, guard:1, getup:1 };
  var SKIP = /^(J_Opponent|J_Dock|J_anim_origin|J_Cam)/;
  var K = function(){ return window.BANNON_K26; };
  var cache = {};
  function on(){ return window.ANIMFIX !== false; }
  function g(name){ try { return new Function('return typeof ' + name + '!=="undefined"?' + name + ':undefined')(); } catch (e) { return undefined; } }
  function load(h){ if (cache[h]) return Promise.resolve(cache[h]); var k = K(); if (!k || !k.load) return Promise.reject(new Error('no BANNON_K26'));
    return k.load(h).then(function(c){ cache[h] = c; return c; }); }
  function bind(model, clip){
    var byHash = model.userData.__k26hash, fnv = K().fnv64;
    if (!byHash){ byHash = {}; model.traverse(function(o){ if (o.isBone && o.name){ byHash[fnv(o.name)] = o;
      if (!o.userData.__k26restP) o.userData.__k26restP = o.position.clone(); } }); model.userData.__k26hash = byHash; }
    var tr = [];
    clip.bones.forEach(function(t){ var b = byHash[t.hash]; if (!b || SKIP.test(b.name)) return; tr.push({ bone: b, q: t.q, t: t.t, root: b.name === 'J_Root', hips: b.name === 'J_Hips' }); });
    return tr;
  }
  function mk(f, h, o){ var c = cache[h]; if (!c) return null; o = o || {};
    if (!f.model.userData.__afxBind) f.model.userData.__afxBind = {};
    var tr = f.model.userData.__afxBind[h] || (f.model.userData.__afxBind[h] = bind(f.model, c));
    return { hash: h, clip: c, tracks: tr, dur: c.frames / (c.fps || 60), t: o.t || 0, rate: o.rate == null ? 1 : o.rate, loop: o.loop !== false,
             w: o.instant ? 1 : 0, fade: o.fade || CFG.fade, out: false, kind: o.kind || 'loop', lock: o.lock || null }; }
  var _q0 = new THREE.Quaternion(), _q1 = new THREE.Quaternion();
  function conv(q, out){ return out.set(q[1], -q[2], -q[3], q[0]); }
  function sample(P, w){
    var fps = P.clip.fps || 60, fr = Math.max(0, Math.min(P.clip.frames - 1, P.t * fps)), i0 = Math.floor(fr), i1 = Math.min(P.clip.frames - 1, i0 + 1), a = fr - i0;
    if (P.loop && i1 === i0 && P.clip.frames > 1){ i1 = 0; }
    for (var k = 0; k < P.tracks.length; k++){
      var T = P.tracks[k], b = T.bone, qa = T.q[Math.min(i0, T.q.length - 1)], qb = T.q[Math.min(i1, T.q.length - 1)];
      conv(qa, _q0); conv(qb, _q1); _q0.slerp(_q1, a); if (w >= 0.999) b.quaternion.copy(_q0); else b.quaternion.slerp(_q0, w);
      var rp = b.userData.__k26restP;
      if (rp && T.t && T.t.length){
        var ta = T.t[Math.min(i0, T.t.length - 1)], tb = T.t[Math.min(i1, T.t.length - 1)];
        var x = (ta[0] + (tb[0] - ta[0]) * a) * 0.01, y = -(ta[1] + (tb[1] - ta[1]) * a) * 0.01, z = -(ta[2] + (tb[2] - ta[2]) * a) * 0.01;
        if (T.root){ x = 0; z = 0; }
        var tx = rp.x + x, ty = rp.y + y, tz = rp.z + z;
        if (w >= 0.999) b.position.set(tx, ty, tz); else b.position.set(b.position.x + (tx - b.position.x) * w, b.position.y + (ty - b.position.y) * w, b.position.z + (tz - b.position.z) * w);
      }
    }
  }
  function advance(P, dt){
    if (P.lock) { P.t = Math.max(0, Math.min(P.dur, P.lock() * P.dur)); }
    else { P.t += dt * P.rate; if (P.loop){ P.t = ((P.t % P.dur) + P.dur) % P.dur; } else if (P.t >= P.dur){ P.t = P.dur; } }
    var fd = P.fade || CFG.fade;
    P.w = P.out ? Math.max(0, P.w - dt / CFG.fadeOut) : Math.min(1, P.w + dt / fd);
  }
  // ── state → desired clip ──────────────────────────────────────────────────
  function groundSpeed(f, dt){ var A = f._afx; var x = f.x || 0, z = f.z || 0;
    if (A.px == null){ A.px = x; A.pz = z; A.spd = 0; return 0; }
    if (dt <= 0) return A.spd || 0;
    var dx = x - A.px, dz = z - A.pz; A.px = x; A.pz = z; var v = Math.hypot(dx, dz) / dt; if (v > 12) v = 0;   // teleport, not motion
    A.spd = A.spd == null ? v : A.spd + (v - A.spd) * Math.min(1, dt * 10); A.vx = dx; A.vz = dz; return A.spd; }
  function getupProgress(f){
    var D = g('GETUP_DUR') || [0.6, 0.7, 0.85, 0.65, 0.5], n = D.length, s = Math.max(0, Math.min(n - 1, f.getupStage | 0));
    var p = (s + Math.max(0, Math.min(1, (f.stateTime || 0) / (D[s] || 0.5)))) / n; return Math.max(0, Math.min(1, p)); }
  function lyingFaceUp(f){
    // ragdoll chest normal (shoulder line x spine), calibrated against the same body standing and facing the opponent
    var R = f._afx.rag; if (!R) return null;
    var n = cross(sub(R.shR, R.shL), sub(R.head, R.pel)); var s = f._afx.normSign || 1; return (n[1] * s) > 0; }
  function sub(a, b){ return [a.x - b.x, a.y - b.y, a.z - b.z]; }
  function cross(a, b){ return [a[1]*b[2] - a[2]*b[1], a[2]*b[0] - a[0]*b[2], a[0]*b[1] - a[1]*b[0]]; }
  function want(f, dt){
    var st = f.state, A = f._afx, spd = groundSpeed(f, dt);
    if (f.ragdoll || !OWN[st]) return null;
    if (st === 'getup'){ var up = A.getupFace; if (up == null){ up = lyingFaceUp(f); if (up == null) up = false; A.getupFace = up; }
      var list = up ? CFG.getupUp : CFG.getupDown; return { hash: list[0], kind: 'getup', loop: false, instant: true, lock: function(){ return getupProgress(f); } }; }
    A.getupFace = null;
    if (st === 'block' || st === 'guard') return { hash: CFG.stance, kind: 'stance', rate: 0, fade: CFG.fade };
    if (spd > CFG.walkMin || st === 'walk'){
      if (spd <= CFG.walkMin) return { hash: CFG.idle[0], kind: 'idle', rate: 1, fade: CFG.fadeLoco };
      var L = spd >= CFG.runMin ? CFG.run : spd >= CFG.jogMin ? CFG.jog : CFG.walk;
      var dir = 1; try { var m = f.model, fw = new THREE.Vector3(); m.getWorldDirection(fw); var d = (A.vx * fw.x + A.vz * fw.z) / (Math.hypot(A.vx, A.vz) || 1); dir = d < -0.35 ? -1 : 1; A.dirDot = d; } catch (e) {}
      return { hash: L.hash, kind: 'loco', rate: dir * Math.max(0.55, Math.min(1.6, spd / L.speed)), fade: CFG.fadeLoco }; }
    return { hash: CFG.idle[0], kind: 'idle', rate: 1, fade: CFG.fadeLoco };
  }
  function drive(f, dt){
    var A = f._afx || (f._afx = { cur: null, prev: null });
    // calibration of the chest-normal sign while standing (for face-up / face-down at get-up)
    try { if (f.V && f.V.pelvis && f.V.shL && f.V.shR && f.V.head){
      if (f.ragdoll || f.state === 'down' || f.state === 'falling'){ A.rag = { pel: f.V.pelvis.pos.clone(), head: f.V.head.pos.clone(), shL: f.V.shL.pos.clone(), shR: f.V.shR.pos.clone() }; }
      else if (f.state === 'idle' && f.opponent){ var o = f.opponent(); if (o){ var n = cross(sub(f.V.shR.pos, f.V.shL.pos), sub(f.V.head.pos, f.V.pelvis.pos)); var fx = o.x - f.x, fz = o.z - f.z; var d = n[0] * fx + n[2] * fz; if (Math.abs(d) > 1e-4) A.normSign = d > 0 ? 1 : -1; } } } } catch (e) {}
    var W = want(f, dt);
    if (W && !cache[W.hash]){ if (!A.loading || A.loading !== W.hash){ A.loading = W.hash; load(W.hash).then(function(){ A.loading = null; }, function(e){ A.loading = null; ST.lastErr = String(e && e.message || e).slice(0, 140); }); } W = null; }
    if (!W){ if (A.cur && !A.cur.out){ A.cur.out = true; ST.handoffs++; } if (A.prev && !A.prev.out) A.prev.out = true; }
    else if (!A.cur || A.cur.hash !== W.hash || A.cur.out || A.cur.kind !== W.kind){
      var ph = 0; if (A.cur && A.cur.kind === 'loco' && W.kind === 'loco' && A.cur.dur) ph = A.cur.t / A.cur.dur;
      var P = mk(f, W.hash, { rate: W.rate, loop: W.loop, instant: W.instant, fade: W.fade, kind: W.kind, lock: W.lock });
      if (P){ P.t = ph * P.dur; if (W.kind === 'stance') P.t = 0; if (A.cur && !A.cur.out && A.cur.w > 0.05) A.prev = A.cur; else A.prev = null; A.cur = P; ST.plays++; if (W.kind === 'getup') ST.getups++; }
    } else { A.cur.rate = W.rate == null ? A.cur.rate : W.rate; }
    if (A.cur) advance(A.cur, dt); if (A.prev) advance(A.prev, dt);
    var any = (A.cur && A.cur.w > 0) || (A.prev && A.prev.w > 0);
    // when the incoming clip is fully in, the outgoing clip is retired
    if (A.prev && A.cur && A.cur.w >= 1) A.prev = null;
    if (A.prev && A.prev.out && A.prev.w <= 0) A.prev = null;
    if (A.cur && A.cur.out && A.cur.w <= 0){ restoreRest(A.cur); A.cur = null; }
    return any;
  }
  function restoreRest(P){ for (var j = 0; j < P.tracks.length; j++){ var b = P.tracks[j].bone; if (b.userData.__k26restP) b.position.copy(b.userData.__k26restP); } }
  function apply(f){
    var A = f._afx, m = f.model; if (!A || !m) return;
    var Wp = A.prev ? A.prev.w : 0, Wc = A.cur ? A.cur.w : 0;
    if (A.prev && Wp > 0) sample(A.prev, A.cur && !A.cur.out ? 1 : Wp);
    if (A.cur && Wc > 0) sample(A.cur, Wc);
    var W = Math.max(Wc, A.cur && !A.cur.out && A.prev ? 1 : Wp);
    if (W <= 0) return;
    // the model stands on the fighter's ground position while a 2K clip owns the body (2K: J_Root = placement)
    var floorY = (g('RING') && g('RING').floorY != null) ? g('RING').floorY : 0, zy = (f._smoothZoneY != null ? f._smoothZoneY : (f.zoneY || 0));
    m.position.x += ((f.x || 0) - m.position.x) * W; m.position.z += ((f.z || 0) - m.position.z) * W; m.position.y += (floorY + zy - m.position.y) * W;
    if (A.cur && A.cur.kind === 'getup') alignGetup(f, A.cur);
    m.updateMatrixWorld(true);
  }
  // get-up: the first clip frame is aligned to where/how the ragdoll lay, then eased back to the engine's placement
  var _v0 = null, _v1 = null;
  function alignGetup(f, P){
    var m = f.model; _v0 = _v0 || new THREE.Vector3(); _v1 = _v1 || new THREE.Vector3();
    var hips = null, head = null; for (var i = 0; i < P.tracks.length; i++){ if (P.tracks[i].hips) hips = P.tracks[i].bone; if (P.tracks[i].bone.name === 'J_Head') head = P.tracks[i].bone; }
    if (!hips) return;
    var p = P.lock ? P.lock() : 0, e = p * p * (3 - 2 * p);
    if (!P.align){ m.updateMatrixWorld(true); hips.getWorldPosition(_v0); var R = f._afx.rag;
      var yaw = 0; if (R && head){ head.getWorldPosition(_v1); var cy = Math.atan2(_v1.x - _v0.x, _v1.z - _v0.z), ry = Math.atan2(R.head.x - R.pel.x, R.head.z - R.pel.z); yaw = ry - cy; while (yaw > Math.PI) yaw -= 2 * Math.PI; while (yaw < -Math.PI) yaw += 2 * Math.PI; }
      P.align = { dx: (f.x || 0) - _v0.x, dz: (f.z || 0) - _v0.z, yaw: yaw }; }
    var k = 1 - e; m.rotation.y += P.align.yaw * k; m.updateMatrixWorld(true);
    if (k > 0){ hips.getWorldPosition(_v0); var tx = (f.x || 0) + (m.position.x - _v0.x), tz = (f.z || 0) + (m.position.z - _v0.z); m.position.x += (tx - m.position.x) * k; m.position.z += (tz - m.position.z) * k; }
  }
  // ── install: outermost updateFighterModel wrapper ─────────────────────────
  var _last = new WeakMap();
  function step(f){
    if (!on() || !f || !f.model || !f.model.userData.rig2k) { if (f && f._afx && (f._afx.cur || f._afx.prev)){ f._afx.cur = null; f._afx.prev = null; } return; }
    var now = performance.now(), lt = _last.get(f); _last.set(f, now); var dt = lt ? Math.min(0.1, Math.max(0, (now - lt) / 1000)) : 0;
    if (f._k26 && !f._k26.__afx){ f._k26.out = true; }       // the old auto layer's looping chop is retired
    if (drive(f, dt)) apply(f);
    ST.frames++;
    try { var i = (g('fighters') || []).indexOf(f); if (i >= 0 && i < 2) ST.mode[i] = f._afx.cur ? (f._afx.cur.kind + ':' + f._afx.cur.hash + (f._afx.cur.out ? ':out' : '')) : null; } catch (e) {}
  }
  (function arm(n){
    if (typeof window.updateFighterModel === 'function' && window.updateFighterModel.__k26 && !window.updateFighterModel.__animfix){
      window.K26_AUTO = (window.ANIMFIX === false) ? window.K26_AUTO : false;
      var o = window.updateFighterModel;
      var w = function(f){ var r = o.apply(this, arguments); try { step(f); fixProps(f); } catch (e){ ST.lastErr = String((e && e.message) || e).slice(0, 160); } return r; };
      w.__animfix = 1; w.__k26 = 1; window.updateFighterModel = w; return;
    }
    if ((n || 0) > 240) return; setTimeout(function(){ arm((n || 0) + 1); }, 250);
  })(0);
  // ── speed:0 means held, in BANNON_K26.play too (the original stores `opts.speed || 1`) ─
  (function fixPlay(n){ var k = K(); if (k && k.play && !k.play.__afx){ var op = k.play; k.play = function(f, h, opts){ var p = op.apply(this, arguments);
      if (opts && opts.speed === 0) p = p.then(function(r){ try { if (f && f._k26) f._k26.speed = 0; } catch (e) {} return r; }); return p; }; k.play.__afx = 1; return; }
    if ((n || 0) < 120) setTimeout(function(){ fixPlay((n || 0) + 1); }, 250); })(0);
  // preload
  setTimeout(function(){ [CFG.idle[0], CFG.stance, CFG.walk.hash, CFG.jog.hash, CFG.run.hash, CFG.getupUp[0], CFG.getupDown[0]].forEach(function(h){ load(h).catch(function(){}); }); }, 1500);
  // ── .jgz loader: remember a miss PER CLIP instead of switching .jgz off for the session ─
  (function fixGz(n){ var cf = window.__clipJsonFetch; if (typeof cf === 'function' && !cf.__afx){ var miss = {};
      var w = function(key, cdn){ var k = String(key); if (window.ANIMFIX !== false && !miss[k] && window.__CLIP_GZ === false) window.__CLIP_GZ = undefined;
        var wasMiss = miss[k]; if (wasMiss) window.__CLIP_GZ = false;
        return cf.apply(this, arguments).then(function(j){ if (window.__CLIP_GZ === false && !wasMiss){ miss[k] = 1; ST.gzMiss++; } return j; }); };
      w.__afx = 1; window.__clipJsonFetch = w; return; }
    if ((n || 0) < 120) setTimeout(function(){ fixGz((n || 0) + 1); }, 250); })(0);
  // ── G = grab only; Shift+G = gear (the GEAR button is unchanged) ─────────
  function player(){ var F = g('fighters') || []; for (var i = 0; i < F.length; i++){ if (F[i] && F[i].isPlayer) return F[i]; } return F[0] || null; }
  var _stash = null;
  window.addEventListener('keydown', function(e){
    if (!on() || !e || (e.key !== 'g' && e.key !== 'G')) return;
    if (/input|textarea/i.test((e.target && e.target.tagName) || '')) return;
    if (g('gameState') !== 'fight') return;
    var p = player(); ST.gearKeys++;
    if (e.shiftKey){ e.stopImmediatePropagation(); try { e.preventDefault(); } catch (_) {}
      try { if (window.BANNON_ATTIRE) window.BANNON_ATTIRE.tryCharacterAction(p); } catch (_) {} return; }
    if (p && p._attire && p._attire.parts){ _stash = { f: p, parts: p._attire.parts }; p._attire.parts = {}; setTimeout(unstash, 0); }
  }, true);
  function unstash(){ if (_stash){ try { _stash.f._attire.parts = _stash.parts; } catch (e) {} _stash = null; } }
  window.addEventListener('keydown', function(){ unstash(); });   // bubble, registered after BANNON_ATTIRE's own handler
  // ── removed garment: posed shape, correct height, lies flat ──────────────
  function fixProps(f){
    if (!on() || !f || !f._attire || !f._attire.parts) return;
    var parts = f._attire.parts; for (var id in parts){ var pt = parts[id], pr = pt && pt.prop; if (!pr || !pr.group) continue;
      if (!pr.__afx){ pr.__afx = 1; try { bakePosed(f, pt, pr); ST.propsFixed++; } catch (e) { ST.lastErr = 'prop:' + String(e && e.message || e).slice(0, 120); } }
      if (pr.rest && !pr.__laid){ pr.__laid = 1; try { layFlat(pr); } catch (e) {} } }
  }
  function bakePosed(f, part, pr){
    var m = f.model; m.updateMatrixWorld(true); var inv = new THREE.Matrix4().copy(m.matrixWorld).invert ? new THREE.Matrix4().copy(m.matrixWorld).invert() : new THREE.Matrix4().getInverse(m.matrixWorld);
    var kids = pr.group.children.slice(); kids.forEach(function(c){ pr.group.remove(c); });
    part.meshes.forEach(function(sm){
      var geo = sm.geometry, pos = geo.attributes.position, out = new Float32Array(pos.count * 3), v = new THREE.Vector3(), M = new THREE.Matrix4().multiplyMatrices(inv, sm.matrixWorld);
      for (var i = 0; i < pos.count; i++){ v.fromBufferAttribute(pos, i); if (sm.isSkinnedMesh){ if (sm.boneTransform) sm.boneTransform(i, v); else if (sm.applyBoneTransform) sm.applyBoneTransform(i, v); } v.applyMatrix4(M); out[i*3] = v.x; out[i*3+1] = v.y; out[i*3+2] = v.z; }
      var ng = new THREE.BufferGeometry(); ng.setAttribute('position', new THREE.BufferAttribute(out, 3)); if (geo.attributes.uv) ng.setAttribute('uv', geo.attributes.uv); if (geo.index) ng.setIndex(geo.index); ng.computeVertexNormals();
      var mats = Array.isArray(sm.material) ? sm.material.map(function(x){ var c = x.clone(); c.skinning = false; return c; }) : (function(){ var c = sm.material.clone(); c.skinning = false; return c; })();
      if (geo.groups && geo.groups.length) geo.groups.forEach(function(gp){ ng.addGroup(gp.start, gp.count, gp.materialIndex); });
      var mesh = new THREE.Mesh(ng, mats); mesh.castShadow = !!sm.castShadow; pr.group.add(mesh); });
    // the posed geometry is model-space, so the group takes the model transform with NO extra lift
    var p = new THREE.Vector3(), q = new THREE.Quaternion(), s = new THREE.Vector3(); m.matrixWorld.decompose(p, q, s); pr.group.position.copy(p); pr.group.quaternion.copy(q); pr.group.scale.copy(s);
    // the attire physics lands the group's ORIGIN on the mat; carry the garment's lowest point instead
    var bb = new THREE.Box3().setFromObject(pr.group); pr.__lift = p.y - bb.min.y;
  }
  function layFlat(pr){
    var gp = pr.group; gp.rotation.x = -Math.PI / 2; gp.updateMatrixWorld(true);
    var bb = new THREE.Box3().setFromObject(gp); var fy = (g('RING') && g('RING').floorY != null ? g('RING').floorY : 0);
    var mat = (Math.abs(gp.position.x) < 3.5 && Math.abs(gp.position.z) < 3.5) ? fy : fy - 0.83; gp.position.y += (mat + 0.02) - bb.min.y; }
  window.BANNON_ANIMFIX = { version: VERSION, config: CFG, stats: function(){ return JSON.parse(JSON.stringify(ST)); },
    mode: function(f){ return f && f._afx && f._afx.cur ? { kind: f._afx.cur.kind, hash: f._afx.cur.hash, t: f._afx.cur.t, w: f._afx.cur.w, rate: f._afx.cur.rate, prev: f._afx.prev ? f._afx.prev.hash : null } : null; } };
  try { console.log('%c[BANNON_ANIMFIX] v' + VERSION + ' live — 2K26 idle/loco/get-up on 2K bodies, clip crossfade, G=grab only (Shift+G gear)', 'color:#7CFC00'); } catch (e) {}
})();
