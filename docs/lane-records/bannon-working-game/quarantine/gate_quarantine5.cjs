// gate_quarantine4.cjs — RUN 4. Same flow as gate_quarantine.cjs (run 3),
// with the evidence-preservation fixes run 3's analysis demanded:
//  * throw/step/callee buckets capped at 5000, not 300 (run 3's final
//    report kept only the LAST 300 throws — the onset records were shifted
//    out by the flood; the first step/callee throws survived only because
//    those buckets stayed under cap).
//  * lifecycle events: stepGrapple throttled to 1 per 2s (it fires every
//    frame and drowned the rare buildAR/dropAR/linkGrab events in run 3),
//    cap raised to 5000, getQ returns all of them (was last 60).
//  * flush() ALSO writes a per-phase file (quarantine_report_<phase>.json)
//    so the quarantined-m2 flush is never overwritten by later flushes.
//  * ALL console messages captured (run 3 kept only HEAL/quarantine matches;
//    a swallowed trap warning from BPHYS.step would have been invisible).
//  * periodic STATE_PROBE every 30s during the fight: per-fighter animJoint
//    pelvis/head, AR pelvis body translation, AR/KD body counts, world
//    body/collider/joint counts — catches a rig flying off-map, NaN/huge
//    anim targets, or body-count growth BEFORE onset.
//  * first-throw immediate flush: the moment throws.length first goes >0,
//    the full Q snapshot is written to first_throw.json at once.
//
// Serves a local copy of the c1ad11da engine (== live build generation:
// d82585d2 + #336 audio; blob sha verified 1d351ad5...) from
// ./local-bannon-v3 on 127.0.0.1:8001, plays the Toxin vs Locomotive
// showcase under phone conditions (412x915, mobile, CPU throttled 4x).
//
// Instrumentation (installed in-page after engine-ready, before play):
//  * Every RAPIER.RigidBody/Collider/ImpulseJoint/World prototype method is
//    wrapped try/catch: on throw it records {class, method, handle, msg,
//    stack, fighter snapshot} and rethrows (HEAL still sees the throw).
//  * BPHYS lifecycle methods (buildAR/dropAR/buildKD/dropKD/linkGrab/unlink/
//    launchSlam/stepGrapple/physStrike/visceralImpact/rebuildRing) log every
//    call with a timestamp + record throws.
//  * Fighter.update callees (stepAR, updateActiveRagdoll, updateAerial,
//    updateRagdoll, updateProcedural, applyMesh, applyShape, updateWobble,
//    updateZone, updateShadow, updateAura, poseGetup, updateAI) wrapped
//    try/catch + rethrow (callee attribution for throws outside HEAL's own
//    wrappers).
//  * Fighter.update itself gets a call COUNTER (proves the loop keeps
//    calling it after quarantine — the skip is inside HEAL).
//  * The live world instance (__bpw).step is wrapped to record step throws
//    with stacks (BPHYS.step already catches them; this adds the stack).
//  * RAPIER.World constructor wrapped to count world creations + stacks.
//  * Wraps are re-installed every 30s (idempotent) in case a brick
//    reassigns a prototype method wholesale after install.
//
// On quarantine: screenshots + frozen-state sampling (stateTime/x/z/
// meshBox/bone positions at +0/+5/+10/+20/+30s), then a HEAL.restore
// test (does update resume? does it re-quarantine, and how fast?).
// If match 1 never quarantines, match 2 is played the same way.
//
// Run: NODE_PATH=/home/hatch/workspace/bannon-customization/node_modules \
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//   node gate_quarantine.cjs
const fs = require('fs');
const path = require('path');
const http = require('http');

const DIR = __dirname;
const ROOT = path.join(DIR, 'local-bannon-v3');
const OUT = path.join(DIR, 'evidence');
fs.mkdirSync(OUT, { recursive: true });
const PORT = 8001;
// BANNON_URL override: on the Oracle VM the deployed build is served by
// nginx at http://127.0.0.1/bannon-v3/BANNON_v150.html — no local server then.
const USE_LOCAL_SERVER = !process.env.BANNON_URL;
const URL = process.env.BANNON_URL || ('http://127.0.0.1:' + PORT + '/BANNON_v150.html');
const sleep = ms => new Promise(r => setTimeout(r, ms));

// ---- tiny static server (no separate process to manage) ----
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.glb': 'model/gltf-binary', '.png': 'image/png', '.jpg': 'image/jpeg', '.css': 'text/css',
  '.wasm': 'application/wasm', '.bin': 'application/octet-stream' };
const server = http.createServer((req, res) => {
  try{
    const p = decodeURIComponent(req.url.split('?')[0]);
    const f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || !fs.statSync(f).isFile()){
      res.writeHead(404); res.end('not found'); return;
    }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f)] || 'application/octet-stream' });
    fs.createReadStream(f).pipe(res);
  }catch(e){ res.writeHead(500); res.end('err'); }
});

// ---- in-page instrumentation (installed via page.evaluate) ----
function INSTALL_Q(){
  if (window.__Q && window.__Q.installed) return { reinstalled: true, already: true };
  var Q = window.__Q = window.__Q || { throws: [], events: [], calleeThrows: [], stepThrows: [],
    worldCreates: [], updateCalls: 0, stepARCalls: 0, installed: Date.now() };
  Q.installed = Q.installed || Date.now();

  Q.snap = function(){
    try{
      var s = { t: +(performance.now()/1000).toFixed(2) };
      try{ s.gs = new Function('return gameState')(); }catch(e){ s.gs = null; }
      try{ s.heal = window.HEAL ? window.HEAL.status() : null; }catch(e){}
      try{ s.stepErrs = window.__rapierStepErrs || 0; }catch(e){}
      try{
        var w = window.__bpw;
        if (w){
          s.world = {};
          try{ s.world.bodies = w.bodies.len(); }catch(e){}
          try{ s.world.colliders = w.colliders.len(); }catch(e){}
          try{ s.world.joints = w.impulseJoints.len(); }catch(e){}
        }
      }catch(e){}
      try{
        var F = new Function('return (typeof fighters!=="undefined")?fighters:[]')();
        s.fighters = F.slice(0, 2).map(function(f){
          return { name: (f.opts && f.opts.name) || '?', state: f.state,
            stateTime: +(f.stateTime||0).toFixed(3),
            x: +(f.x||0).toFixed(3), z: +(f.z||0).toFixed(3),
            hp: f.hp, ragdoll: !!f.ragdoll, grappling: !!f.grappling,
            grabbedBy: !!f.grabbedBy, grabTarget: !!f.grabTarget,
            grabHang: f._grabHang||0, zone: f.zone||null,
            arBodies: (f._ar && f._ar.bodies) ? f._ar.bodies.length : 0,
            rkBodies: (f._rk && f._rk.bodies) ? f._rk.bodies.length : 0,
            down: f.isDown ? !!f.isDown() : null };
        });
      }catch(e){ s.fighters = 'err'; }
      return s;
    }catch(e){ return { snapErr: String(e.message).slice(0,80) }; }
  };

  function recordThrow(bucket, rec){
    try{
      rec.snap = Q.snap();
      Q[bucket].push(rec);
      if (Q[bucket].length > 5000) Q[bucket].splice(0, Q[bucket].length - 5000);
    }catch(e){}
  }

  // --- Rapier prototype patch (generic: every method on the 4 classes) ---
  function patchRapier(){
    var R = window.RAPIER; if (!R) return { ok: false, reason: 'no-RAPIER' };
    var classes = { RigidBody: R.RigidBody, Collider: R.Collider,
      ImpulseJoint: R.ImpulseJoint, World: R.World };
    var patched = {}, total = 0;
    Object.keys(classes).forEach(function(clsName){
      var C = classes[clsName]; if (!C || !C.prototype) { patched[clsName] = 'no-proto'; return; }
      var n = 0;
      Object.getOwnPropertyNames(C.prototype).forEach(function(m){
        if (m === 'constructor') return;
        // Use the DESCRIPTOR, never read the value off the prototype:
        // reading an accessor (e.g. Collider.prototype.shape) invokes the
        // getter with `this` = the prototype, which throws inside
        // ensureShapeIsCached (this.colliderSet is undefined) — run 3
        // recorded exactly that throw twice, an instrumentation artifact,
        // not an engine defect. Skip accessors entirely.
        var desc;
        try{ desc = Object.getOwnPropertyDescriptor(C.prototype, m); }catch(e){ return; }
        if (!desc || typeof desc.value !== 'function') return;
        var orig = desc.value;
        if (orig.__qpatched) return;
        (function(orig, clsName, m){
          var w = function(){
            try{ return orig.apply(this, arguments); }
            catch(e){
              var h = null;
              try{ h = this.handle; }catch(_){}
              recordThrow('throws', { t: +(performance.now()/1000).toFixed(3),
                cls: clsName, method: m, handle: h,
                msg: String((e && e.message) || e).slice(0, 200),
                stack: String((e && e.stack) || '').slice(0, 2000) });
              throw e;
            }
          };
          w.__qpatched = true;
          try{ C.prototype[m] = w; n++; }catch(e){}
        })(orig, clsName, m);
      });
      patched[clsName] = n; total += n;
    });
    // World constructor wrapper: count world creations + who created them.
    if (R.World && !R.World.__qpatched){
      var OrigWorld = R.World;
      var WW = function(){
        var inst = new OrigWorld(...arguments);
        try{
          Q.worldCreates.push({ t: +(performance.now()/1000).toFixed(3),
            stack: String(new Error('world-created').stack || '').slice(0, 1200) });
        }catch(e){}
        return inst;
      };
      WW.__qpatched = true;
      try{ window.RAPIER.World = WW; R.World = WW; patched.WorldCtor = 'wrapped'; }catch(e){ patched.WorldCtor = 'wrap-failed'; }
    }
    Q.rapierPatched = true;
    return { ok: true, patched: patched, total: total };
  }

  // --- callee wrap (try/catch + rethrow, callee attribution) ---
  function wrapCallee(obj, name, label){
    if (!obj) return false;
    var orig = obj[name];
    if (typeof orig !== 'function' || orig.__qpatched) return false;
    var w = function(){
      try{ return orig.apply(this, arguments); }
      catch(e){
        var fn = null;
        try{ fn = (this && this.opts && this.opts.name) || (this && this.name) || null; }catch(_){}
        recordThrow('calleeThrows', { t: +(performance.now()/1000).toFixed(3),
          callee: label, fighter: fn, msg: String((e && e.message) || e).slice(0, 200),
          stack: String((e && e.stack) || '').slice(0, 2000) });
        throw e;
      }
    };
    w.__qpatched = true;
    try{ obj[name] = w; return true; }catch(e){ return false; }
  }

  // --- BPHYS lifecycle call logging (rare events only) ---
  var _lastGrappleLog = 0; // RUN 4: stepGrapple throttle timestamp
  function wrapLifecycle(name){
    if (!window.BPHYS) return false;
    var orig = window.BPHYS[name];
    if (typeof orig !== 'function' || orig.__qpatched) return false;
    var w = function(){
      var a0 = null;
      try{ a0 = (arguments[0] && arguments[0].opts && arguments[0].opts.name) || null; }catch(e){}
      try{
        // RUN 4: stepGrapple fires every frame and drowned the rare events
        // in run 3 (all 60 surviving events were stepGrapple). Throttle it
        // to 1 per 2s; rare lifecycle calls (buildAR/dropAR/linkGrab/...)
        // are always logged.
        var _now = performance.now();
        if (name !== 'stepGrapple' || !_lastGrappleLog || (_now - _lastGrappleLog) > 2000){
          if (name === 'stepGrapple') _lastGrappleLog = _now;
          Q.events.push({ t: +(performance.now()/1000).toFixed(3), call: name, fighter: a0,
            snap: (name === 'buildAR' || name === 'dropAR' || name === 'buildKD' ||
                   name === 'dropKD' || name === 'linkGrab' || name === 'unlink') ? Q.snap() : null });
        }
        if (Q.events.length > 5000) Q.events.splice(0, Q.events.length - 5000);
      }catch(e){}
      try{ return orig.apply(this, arguments); }
      catch(e){
        recordThrow('calleeThrows', { t: +(performance.now()/1000).toFixed(3),
          callee: 'BPHYS.' + name, fighter: a0, msg: String((e && e.message) || e).slice(0, 200),
          stack: String((e && e.stack) || '').slice(0, 2000) });
        throw e;
      }
    };
    w.__qpatched = true;
    try{ window.BPHYS[name] = w; return true; }catch(e){ return false; }
  }

  function installAll(){
    var res = { rapier: null, callees: {}, lifecycle: {}, updateCounter: false, worldStep: false };
    try{ res.rapier = patchRapier(); }catch(e){ res.rapier = { ok: false, err: String(e.message).slice(0,100) }; }
    try{
      var F = (typeof Fighter !== 'undefined') ? Fighter.prototype : null;
      if (F){
        ['updateRagdoll','updateProcedural','applyMesh','applyShape','updateWobble',
         'updateZone','updateAerial','updateActiveRagdoll','updateShadow','updateAura',
         'poseGetup','updateAI'].forEach(function(m){
          res.callees[m] = wrapCallee(F, m, 'Fighter.' + m);
        });
        // update itself: counter only (HEAL's inner wrapper swallows throws;
        // the counter proves the loop keeps calling it after quarantine).
        if (F.update && !F.update.__qcounter){
          var _ou = F.update;
          var wu = function(){ Q.updateCalls++; return _ou.apply(this, arguments); };
          wu.__qcounter = true; wu.__qpatched = true;
          try{ F.update = wu; res.updateCounter = true; }catch(e){}
        }
      }
    }catch(e){ res.calleeErr = String(e.message).slice(0,100); }
    try{
      if (window.BPHYS){
        ['buildAR','dropAR','buildKD','dropKD','syncKD','stepGrapple','linkGrab',
         'unlink','launchSlam','physStrike','visceralImpact','rebuildRing','fitToRing'
        ].forEach(function(m){ res.lifecycle[m] = wrapLifecycle(m); });
        // stepAR: counter + throw record (called every frame; no per-call log).
        if (window.BPHYS.stepAR && !window.BPHYS.stepAR.__qpatched){
          var _sa = window.BPHYS.stepAR;
          var ws = function(){
            Q.stepARCalls++;
            try{ return _sa.apply(this, arguments); }
            catch(e){
              recordThrow('calleeThrows', { t: +(performance.now()/1000).toFixed(3),
                callee: 'BPHYS.stepAR', fighter: (arguments[0] && arguments[0].opts && arguments[0].opts.name) || null,
                msg: String((e && e.message) || e).slice(0, 200),
                stack: String((e && e.stack) || '').slice(0, 2000) });
              throw e;
            }
          };
          ws.__qpatched = true;
          try{ window.BPHYS.stepAR = ws; res.lifecycle.stepAR = true; }catch(e){}
        }
        // BPHYS.step: throw record (it already catches world.step throws).
        if (window.BPHYS.step && !window.BPHYS.step.__qpatched){
          var _st = window.BPHYS.step;
          var wst = function(){
            try{ return _st.apply(this, arguments); }
            catch(e){
              recordThrow('calleeThrows', { t: +(performance.now()/1000).toFixed(3),
                callee: 'BPHYS.step', msg: String((e && e.message) || e).slice(0, 200),
                stack: String((e && e.stack) || '').slice(0, 2000) });
              throw e;
            }
          };
          wst.__qpatched = true;
          try{ window.BPHYS.step = wst; res.lifecycle.step = true; }catch(e){}
        }
      }
    }catch(e){ res.lifecycleErr = String(e.message).slice(0,100); }
    // live world instance step wrapper (above the ropes wrapper).
    try{
      var w = window.__bpw;
      if (w && !w.__qwrapped && typeof w.step === 'function'){
        var _ws = w.step;
        var ww = function(){
          try{ return _ws.apply(this, arguments); }
          catch(e){
            recordThrow('stepThrows', { t: +(performance.now()/1000).toFixed(3),
              msg: String((e && e.message) || e).slice(0, 200),
              stack: String((e && e.stack) || '').slice(0, 2000) });
            throw e;
          }
        };
        w.step = ww; w.__qwrapped = true; res.worldStep = true;
      }
    }catch(e){}
    Q.installResults = Q.installResults || [];
    Q.installResults.push(res);
    return res;
  }
  window.__Q.installAll = installAll;
  window.__Q.patchRapier = patchRapier;
  var first = installAll();
  return { installed: true, first: first };
}

function FROZEN_SAMPLE(){
  try{
    var out = { t: +(performance.now()/1000).toFixed(2) };
    try{ out.gs = new Function('return gameState')(); }catch(e){}
    try{ out.heal = window.HEAL ? window.HEAL.status() : null; }catch(e){}
    try{ out.updateCalls = window.__Q ? window.__Q.updateCalls : null; }catch(e){}
    try{ out.stepARCalls = window.__Q ? window.__Q.stepARCalls : null; }catch(e){}
    try{ out.stepErrs = window.__rapierStepErrs || 0; }catch(e){}
    var F = new Function('return (typeof fighters!=="undefined")?fighters:[]')();
    out.fighters = F.slice(0, 2).map(function(f){
      var r = { name: (f.opts && f.opts.name) || '?', state: f.state,
        stateTime: +(f.stateTime||0).toFixed(4),
        x: +(f.x||0).toFixed(4), z: +(f.z||0).toFixed(4),
        hp: f.hp, stamina: +(f.stamina||0).toFixed(2) };
      try{
        if (f.model){
          f.model.updateMatrixWorld(true);
          var box = new THREE.Box3();
          box.setFromObject(f.model);
          r.meshBox = { minX: +box.min.x.toFixed(3), maxX: +box.max.x.toFixed(3),
            minY: +box.min.y.toFixed(3), maxY: +box.max.y.toFixed(3) };
          var BN = f.model.userData.boneByName || {};
          var b = BN.j_hips;
          if (b){ var v = new THREE.Vector3(); b.getWorldPosition(v);
            r.hips = [+v.x.toFixed(4), +v.y.toFixed(4), +v.z.toFixed(4)]; }
          var hb = BN.j_head;
          if (hb){ var v2 = new THREE.Vector3(); hb.getWorldPosition(v2);
            r.head = [+v2.x.toFixed(4), +v2.y.toFixed(4), +v2.z.toFixed(4)]; }
        }
      }catch(e){ r.meshErr = String(e.message).slice(0, 60); }
      try{
        if (f._ar && f._ar.byName && f._ar.byName.pelvis){
          var p = f._ar.byName.pelvis.translation();
          r.arPelvis = [+p.x.toFixed(3), +p.y.toFixed(3), +p.z.toFixed(3)];
        }
      }catch(e){ r.arErr = String(e.message).slice(0, 60); }
      return r;
    });
    return out;
  }catch(e){ return { sampleErr: String(e.message).slice(0, 120) }; }
}

// RUN 4: periodic state probe — catches a rig flying off-map, NaN/huge anim
// targets, or body-count growth BEFORE onset. Cheap + safe: world len() is
// JS-side bookkeeping (works even after the wasm borrow poisons), the AR
// pelvis read is try/caught (it throws the aliasing error once poisoned,
// which itself is a signal).
function STATE_PROBE(){
  try{
    var out = { t: +(performance.now()/1000).toFixed(2) };
    try{ out.gs = new Function('return gameState')(); }catch(e){}
    try{ out.heal = window.HEAL ? window.HEAL.status() : null; }catch(e){}
    try{ out.stepErrs = window.__rapierStepErrs || 0; }catch(e){}
    try{ out.updateCalls = window.__Q ? window.__Q.updateCalls : null; }catch(e){}
    try{ out.stepARCalls = window.__Q ? window.__Q.stepARCalls : null; }catch(e){}
    try{
      var w = window.__bpw;
      if (w){
        out.world = {};
        try{ out.world.bodies = w.bodies.len(); }catch(e){}
        try{ out.world.colliders = w.colliders.len(); }catch(e){}
        try{ out.world.joints = w.impulseJoints.len(); }catch(e){}
      }
    }catch(e){}
    var F = new Function('return (typeof fighters!=="undefined")?fighters:[]')();
    out.fighters = F.slice(0, 2).map(function(f){
      var r = { name: (f.opts && f.opts.name) || '?', state: f.state,
        stateTime: +(f.stateTime||0).toFixed(3),
        x: +(f.x||0).toFixed(3), z: +(f.z||0).toFixed(3),
        hp: f.hp, ragdoll: !!f.ragdoll, grappling: !!f.grappling,
        grabbedBy: !!f.grabbedBy, grabTarget: !!f.grabTarget,
        arBodies: (f._ar && f._ar.bodies) ? f._ar.bodies.length : 0,
        rkBodies: (f._rk && f._rk.bodies) ? f._rk.bodies.length : 0 };
      try{
        if (typeof f.animJoint === 'function'){
          var ap = f.animJoint('pelvis');
          var ah = f.animJoint('head');
          r.animPelvis = [+ap.x.toFixed(3), +ap.y.toFixed(3), +ap.z.toFixed(3)];
          r.animHead = [+ah.x.toFixed(3), +ah.y.toFixed(3), +ah.z.toFixed(3)];
          r.animFinite = isFinite(ap.x) && isFinite(ap.y) && isFinite(ap.z) &&
            isFinite(ah.x) && isFinite(ah.y) && isFinite(ah.z);
        }
      }catch(e){ r.animErr = String(e.message).slice(0, 60); }
      try{
        if (f._ar && f._ar.byName && f._ar.byName.pelvis){
          var p = f._ar.byName.pelvis.translation();
          r.arPelvis = [+p.x.toFixed(3), +p.y.toFixed(3), +p.z.toFixed(3)];
          var pv = f._ar.byName.pelvis.linvel();
          r.arPelvisVel = [+pv.x.toFixed(2), +pv.y.toFixed(2), +pv.z.toFixed(2)];
        }
      }catch(e){ r.arErr = String(e.message).slice(0, 60); }
      try{
        if (f._arV && f._arV.pelvis && f._arV.pelvis.pos){
          var vp = f._arV.pelvis.pos;
          r.arVpelvis = [+vp.x.toFixed(3), +vp.y.toFixed(3), +vp.z.toFixed(3)];
        }
      }catch(e){}
      return r;
    });
    return out;
  }catch(e){ return { probeErr: String(e.message).slice(0, 120) }; }
}

// RUN 5: AR-rig handle probe — buildAR is a closure-local function, so the
// BPHYS-object lifecycle wrapper NEVER sees internal re-anchors (stepAR ->
// buildAR bypasses it; run 4 logged ZERO buildAR events). A re-anchor
// replaces all 11 bodies, so the pelvis/torso handles change. Polling the
// handles every 2s detects re-anchors (teleport / stuck) with 2s resolution.
// .handle is a plain property read (no wasm call) — safe even when poisoned.
function HANDLE_PROBE(){
  try{
    var F = new Function('return (typeof fighters!=="undefined")?fighters:[]')();
    return { t: +(performance.now()/1000).toFixed(2),
      handles: F.slice(0, 2).map(function(f){
        var r = { name: (f.opts && f.opts.name) || '?' };
        try{ r.pelvis = (f._ar && f._ar.byName && f._ar.byName.pelvis) ? f._ar.byName.pelvis.handle : null; }catch(e){ r.pelvis = 'err'; }
        try{ r.torso = (f._ar && f._ar.byName && f._ar.byName.torso) ? f._ar.byName.torso.handle : null; }catch(e){ r.torso = 'err'; }
        try{ r.rkPelvis = (f._rk && f._rk.byName && f._rk.byName.pelvis) ? f._rk.byName.pelvis.handle : null; }catch(e){ r.rkPelvis = 'err'; }
        return r;
      }) };
  }catch(e){ return { probeErr: String(e.message).slice(0, 100) }; }
}

(async () => {
  const { chromium } = require('playwright-core');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0) / 1000).toFixed(1);
  const say = (m) => console.log('[' + t() + 's] ' + m);
  const log = [];
  const samples = [];
  const pageErrors = [];
  const periodic = [];   // RUN 4: 30s state probes during the fight
  const consoleLog = []; // RUN 4: ALL console messages (capped, last 1000)
  const reanchors = [];  // RUN 5: AR-rig rebuilds detected via handle changes
  let qSnapshot = null;

  if (USE_LOCAL_SERVER){
    await new Promise(res => server.listen(PORT, '127.0.0.1', res));
    say('static server on 127.0.0.1:' + PORT + ' serving ' + ROOT);
  } else {
    say('using deployed URL ' + URL + ' (no local server)');
  }

  const flush = (phase) => {
    try{
      const body = JSON.stringify({ phase, t: t(), log, samples, pageErrors, periodic, consoleLog, reanchors, qSnapshot,
        shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) }, null, 1);
      fs.writeFileSync(path.join(OUT, 'quarantine_report.json'), body);
      // RUN 4: per-phase file so the quarantined-m2 flush (with onset data)
      // is never overwritten by later flushes.
      fs.writeFileSync(path.join(OUT, 'quarantine_report_' + phase.replace(/[^A-Za-z0-9_-]/g, '_') + '.json'), body);
      say('report flushed (' + phase + ')');
    }catch(e){ say('FLUSH FAILED: ' + String(e.message).slice(0, 100)); }
  };

  const proxyFromEnv = () => {
    try{
      const u = process.env.HTTPS_PROXY || process.env.HTTP_PROXY || process.env.https_proxy || process.env.http_proxy;
      if (!u) return undefined;
      const m = u.match(/^https?:\/\/(?:([^:@]+)(?::([^@]+))?@)?(.+)$/);
      if (!m) return undefined;
      const out = { server: 'http://' + m[3], bypass: 'localhost,127.0.0.1' };
      if (m[1]) out.username = decodeURIComponent(m[1]);
      if (m[2]) out.password = decodeURIComponent(m[2]);
      return out;
    }catch(e){ return undefined; }
  };
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    proxy: proxyFromEnv(),
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({
    viewport: { width: 412, height: 915 },
    isMobile: true, hasTouch: true, deviceScaleFactor: 1
  });
  const page = await ctx.newPage();
  page.setDefaultTimeout(120000);
  const CDP = await page.context().newCDPSession(page);
  await CDP.send('Network.enable');
  // Phone conditions: CPU throttling simulates a phone CPU, but on this
  // 1.5-CPU VM 4x throttle made boot take 461s and engine-ready never
  // arrived (run 1 killed). The quarantine reproduced 3x UNTHROTTLED on
  // the Oracle VM, so throttling is not part of the trigger; default OFF
  // here, enable with CPU_THROTTLE=4 for a confirmation run.
  const cpuThrottle = parseInt(process.env.CPU_THROTTLE || '0', 10);
  if (cpuThrottle > 0){
    try{ await CDP.send('Emulation.setCPUThrottlingRate', { rate: cpuThrottle }); say('CPU throttling ' + cpuThrottle + 'x on'); }
    catch(e){ say('CPU throttle failed: ' + String(e.message).slice(0, 80)); }
  } else { say('CPU throttling OFF (env CPU_THROTTLE=0)'); }

  page.on('pageerror', e => { pageErrors.push({ t: t(), msg: String(e.message || e).slice(0, 300) }); say('PAGEERROR: ' + String(e.message || e).slice(0, 200)); });
  page.on('console', m => { const tx = m.text();
    // RUN 4: keep ALL console messages (last 1000) — run 3 kept only
    // HEAL/quarantine matches, so a swallowed trap warning would be invisible.
    consoleLog.push({ t: t(), type: m.type(), msg: tx.slice(0, 300) });
    if (consoleLog.length > 1000) consoleLog.splice(0, consoleLog.length - 1000);
    if (/HEAL|quarantin|recursive use|rapierStepErr|world\.step threw/i.test(tx)) { pageErrors.push({ t: t(), console: m.type(), msg: tx.slice(0, 300) }); say('CONSOLE[' + m.type() + ']: ' + tx.slice(0, 200)); } });

  const shot = async (name) => {
    await page.screenshot({ path: path.join(OUT, name), timeout: 120000 }).catch(() => say('shot ' + name + ' failed (guarded)'));
  };
  const getQ = async () => {
    return await page.evaluate(() => {
      try{
        const Q = window.__Q || {};
        return { throws: Q.throws || [], events: (Q.events || []).slice(-5000),
          calleeThrows: Q.calleeThrows || [], stepThrows: Q.stepThrows || [],
          worldCreates: Q.worldCreates || [], updateCalls: Q.updateCalls || 0,
          stepARCalls: Q.stepARCalls || 0, rapierPatched: !!Q.rapierPatched,
          installResults: Q.installResults || [] };
      }catch(e){ return { qErr: String(e.message).slice(0, 100) }; }
    }).catch(() => ({ qErr: 'eval-failed' }));
  };
  const getHeal = async () => {
    return await page.evaluate(() => {
      try{ return { status: window.HEAL ? window.HEAL.status() : null,
        events: window.HEAL ? window.HEAL.events.slice(-5) : [],
        stepErrs: window.__rapierStepErrs || 0 }; }
      catch(e){ return { status: 'err' }; }
    }).catch(() => ({ status: 'eval-err' }));
  };
  const reinstall = async () => {
    return await page.evaluate(() => {
      try{ return window.__Q && window.__Q.installAll ? window.__Q.installAll() : { noQ: true }; }
      catch(e){ return { err: String(e.message).slice(0, 100) }; }
    }).catch(() => ({ err: 'eval-failed' }));
  };

  say('goto ' + URL);
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
  let seenBoot = false;
  for (let i = 0; i < 90; i++){
    const exists = await page.evaluate(() => !!document.getElementById('bootScreen')).catch(() => false);
    if (exists){ seenBoot = true; say('boot screen in DOM at ' + t() + 's'); break; }
    await sleep(2000);
  }
  if (!seenBoot) say('WARNING: boot screen never seen (180s)');
  let menuAt = null;
  for (let i = 0; i < 300; i++){
    const gone = await page.evaluate(() => !document.getElementById('bootScreen')).catch(() => false);
    if (gone){ menuAt = t(); break; }
    if (i % 15 === 0) say('boot still loading at ' + t() + 's');
    await sleep(2000);
  }
  if (menuAt == null){ say('BOOT TIMEOUT — aborting'); flush('boot-timeout'); await browser.close(); if (USE_LOCAL_SERVER) server.close(); process.exit(2); }
  say('MENU at ' + menuAt + 's');
  let engineReady = false;
  for (let i = 0; i < 90; i++){
    engineReady = await page.evaluate(() => {
      try{ return typeof window.startFight === 'function' &&
        typeof window.BANNON_SHOWCASE_MATCH !== 'undefined' &&
        typeof window.RAPIER !== 'undefined' && !!window.RAPIER_READY &&
        typeof Fighter !== 'undefined' && !!window.BPHYS; }catch(e){ return false; }
    }).catch(() => false);
    if (engineReady){ say('engine ready (incl. RAPIER) at ' + t() + 's'); break; }
    await sleep(2000);
  }
  if (!engineReady){ say('ENGINE NEVER READY — aborting'); flush('engine-not-ready'); await browser.close(); if (USE_LOCAL_SERVER) server.close(); process.exit(2); }
  await sleep(3000);
  await shot('m00_menu.png');

  // ---- install instrumentation ----
  const inst = await page.evaluate(INSTALL_Q).catch(e => ({ installErr: String(e.message).slice(0, 200) }));
  say('instrumentation installed: ' + JSON.stringify(inst).slice(0, 1200));
  log.push({ t: t(), install: inst });
  flush('instrumented');

  const preflight = await page.evaluate(() => {
    try{ return window.BANNON_SHOWCASE_MATCH.preflight(); }
    catch(e){ return { ok: false, err: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ ok: false, err: String(e.message).slice(0, 200) }));
  say('preflight: ' + JSON.stringify(preflight).slice(0, 400));
  if (!preflight || !preflight.ok){
    say('PREFLIGHT FAILING — aborting'); flush('preflight-fail');
    await browser.close(); if (USE_LOCAL_SERVER) server.close(); process.exit(2);
  }

  // ---- match runner: plays one showcase match, watches for quarantine ----
  // Returns { quarantined: bool, quarantinedAt: t|null }.
  const runMatch = async (matchNo, playOpts) => {
    const playResult = await page.evaluate((opts) => {
      try{ return window.BANNON_SHOWCASE_MATCH.play(opts); }
      catch(e){ return { ok: false, reason: 'eval-error', detail: String(e.message).slice(0, 200) }; }
    }, playOpts).catch(e => ({ ok: false, reason: 'harness-error', detail: String(e.message).slice(0, 200) }));
    say('match ' + matchNo + ' play(): ' + JSON.stringify(playResult).slice(0, 300));
    if (!playResult || !playResult.ok){ say('PLAY FAILED match ' + matchNo); return { quarantined: false, playFailed: true }; }

    // wait for bell (max 300s), polling HEAL + reinstalling wraps
    let bellAt = null;
    let quarantinedAt = null;
    let lastReinstall = Date.now();
    for (let i = 0; i < 150; i++){
      const st = await page.evaluate(() => {
        try{ const M = window.BANNON_SHOWCASE_MATCH.status();
          return { gs: M.gameState, bellAt: M.bellAt,
            heal: window.HEAL ? window.HEAL.status() : null }; }
        catch(e){ return { gs: 'err' }; }
      }).catch(() => ({ gs: 'eval-err' }));
      if (st.heal && st.heal.indexOf('QUARANTINED') >= 0 && quarantinedAt == null){
        quarantinedAt = t();
        say('QUARANTINE (pre-bell!) match ' + matchNo + ' at ' + quarantinedAt + 's: ' + st.heal);
      }
      if (Date.now() - lastReinstall > 30000){ lastReinstall = Date.now(); await reinstall(); }
      if (st.bellAt){ bellAt = t(); say('match ' + matchNo + ' BELL at ' + bellAt + 's (gs=' + st.gs + ')'); break; }
      if (i % 15 === 0) say('match ' + matchNo + ' waiting for bell at ' + t() + 's (gs=' + st.gs + ', heal=' + st.heal + ')');
      await sleep(2000);
    }
    if (bellAt == null) say('match ' + matchNo + ': NO BELL within 300s — watching anyway');
    else await shot('m' + matchNo + '1_bell.png');
    // RUN 4: baseline state probe right after the bell.
    try{
      const pb = await page.evaluate(STATE_PROBE).catch(() => null);
      if (pb) { periodic.push({ match: matchNo, when: 'bell', ...pb }); say('PROBE bell: ' + JSON.stringify(pb).slice(0, 400)); }
    }catch(e){}
    // RUN 5: baseline AR handles right after the bell.
    let prevHandles = null;
    try{
      const hb = await page.evaluate(HANDLE_PROBE).catch(() => null);
      if (hb && hb.handles) { prevHandles = hb.handles; say('HANDLES bell: ' + JSON.stringify(hb.handles)); }
    }catch(e){}

    // fight watch: up to 300s after the bell, poll every 2s
    const watchStart = Date.now();
    let lastShot = 0;
    let firstThrowFlushed = false;
    while (Date.now() - watchStart < 300000){
      const h = await getHeal();
      const q = await getQ();
      // RUN 5: AR handle check — a pelvis/torso handle change means buildAR
      // rebuilt the rig (teleport / stuck re-anchor), invisible otherwise.
      try{
        const hp = await page.evaluate(HANDLE_PROBE).catch(() => null);
        if (hp && hp.handles && prevHandles){
          hp.handles.forEach((hh, i) => {
            const pv = prevHandles[i];
            if (!pv) return;
            if (hh.pelvis !== pv.pelvis || hh.torso !== pv.torso){
              const rec = { t: t(), gameT: hp.t, match: matchNo, fighter: hh.name,
                pelvis: pv.pelvis + ' -> ' + hh.pelvis, torso: pv.torso + ' -> ' + hh.torso,
                rkPelvis: pv.rkPelvis + ' -> ' + hh.rkPelvis, heal: h.status, stepErrs: h.stepErrs };
              reanchors.push(rec);
              say('RE-ANCHOR match ' + matchNo + ' ' + hh.name + ': pelvis ' + rec.pelvis + ' torso ' + rec.torso + ' (heal=' + h.status + ')');
            }
          });
          prevHandles = hp.handles;
        } else if (hp && hp.handles && !prevHandles) prevHandles = hp.handles;
      }catch(e){}
      if (q.throws && q.throws.length){
        const n = q.throws.length;
        if (!runMatch._lastThrowN || n !== runMatch._lastThrowN){
          runMatch._lastThrowN = n;
          const last = q.throws[n - 1];
          say('RAPIER THROW #' + n + ': ' + last.cls + '.' + last.method +
            ' handle=' + last.handle + ' msg=' + String(last.msg).slice(0, 100));
        }
        // RUN 4: the moment the first throw appears, freeze the full Q
        // snapshot to its own file at once — onset evidence, flood-proof.
        if (!firstThrowFlushed){
          firstThrowFlushed = true;
          try{
            fs.writeFileSync(path.join(OUT, 'first_throw.json'),
              JSON.stringify({ t: t(), match: matchNo, heal: h.status, q }, null, 1));
            say('first_throw.json written (' + n + ' throws)');
          }catch(e){ say('first_throw write failed: ' + String(e.message).slice(0, 80)); }
        }
      }
      if (h.status && h.status.indexOf('QUARANTINED') >= 0 && quarantinedAt == null){
        quarantinedAt = t();
        say('QUARANTINE match ' + matchNo + ' at ' + quarantinedAt + 's: ' + h.status +
          ' stepErrs=' + h.stepErrs);
        qSnapshot = q;
        await shot('m' + matchNo + '2_quarantine.png');
        flush('quarantined-m' + matchNo);
        break;
      }
      if (Date.now() - lastReinstall > 30000){ lastReinstall = Date.now(); await reinstall(); }
      const elapsed = (Date.now() - watchStart) / 1000;
      if (elapsed > 15 && lastShot === 0){ lastShot = 1; await shot('m' + matchNo + '3_fight15.png'); }
      const bucket = Math.floor(elapsed / 30);
      if (bucket !== runMatch._lastLogBucket){
        runMatch._lastLogBucket = bucket;
        say('match ' + matchNo + ' fight +' + Math.floor(elapsed) + 's: heal=' + h.status +
          ' stepErrs=' + h.stepErrs + ' rapierThrows=' + (q.throws ? q.throws.length : '?') +
          ' updateCalls=' + q.updateCalls);
        // RUN 4: periodic state probe on the same 30s cadence.
        try{
          const p = await page.evaluate(STATE_PROBE).catch(() => null);
          if (p) { periodic.push({ match: matchNo, when: 'fight+' + Math.floor(elapsed) + 's', ...p }); say('PROBE +' + Math.floor(elapsed) + 's: ' + JSON.stringify(p).slice(0, 400)); }
        }catch(e){}
      }
      await sleep(2000);
    }
    if (quarantinedAt == null){
      say('match ' + matchNo + ': NO QUARANTINE in 300s of fight watch');
      qSnapshot = await getQ();
      flush('no-quarantine-m' + matchNo);
    }
    return { quarantined: quarantinedAt != null, quarantinedAt, bellAt };
  };

  // ---- post-quarantine observation + restore test ----
  const observeQuarantine = async (matchNo) => {
    say('--- post-quarantine observation (match ' + matchNo + ') ---');
    const q0 = await getQ();
    say('throws recorded: ' + (q0.throws ? q0.throws.length : '?') +
      ' calleeThrows: ' + (q0.calleeThrows ? q0.calleeThrows.length : '?') +
      ' stepThrows: ' + (q0.stepThrows ? q0.stepThrows.length : '?') +
      ' worldCreates: ' + (q0.worldCreates ? q0.worldCreates.length : '?'));
    if (q0.throws && q0.throws.length){
      const first = q0.throws[0];
      say('FIRST RAPIER THROW: ' + first.cls + '.' + first.method + ' handle=' + first.handle +
        ' t=' + first.t + ' msg=' + first.msg);
      say('FIRST THROW STACK: ' + String(first.stack).slice(0, 1500));
      say('FIRST THROW SNAP: ' + JSON.stringify(first.snap).slice(0, 800));
    }
    if (q0.calleeThrows && q0.calleeThrows.length){
      const c0 = q0.calleeThrows[0];
      say('FIRST CALLEE THROW: ' + c0.callee + ' fighter=' + c0.fighter + ' t=' + c0.t + ' msg=' + c0.msg);
      say('FIRST CALLEE STACK: ' + String(c0.stack).slice(0, 1500));
    }
    // frozen-state sampling at +0/+5/+10/+20/+30s
    for (const [waitS, shotName] of [[0, null], [5, null], [10, 'm' + matchNo + '4_q10s.png'], [10, null], [10, 'm' + matchNo + '5_q30s.png']]){
      if (waitS) await sleep(waitS * 1000);
      const s = await page.evaluate(FROZEN_SAMPLE).catch(() => ({ sampleErr: 'eval-failed' }));
      samples.push({ phase: 'quarantined', match: matchNo, ...s });
      say('FROZEN SAMPLE t=' + (s.t || '?') + ': ' + JSON.stringify(s.fighters || s).slice(0, 600));
      if (shotName) await shot(shotName);
    }
    flush('quarantine-observed-m' + matchNo);

    // ---- HEAL.restore test ----
    say('--- HEAL.restore("update") test ---');
    const preRestore = await page.evaluate(FROZEN_SAMPLE).catch(() => ({}));
    const restoreRes = await page.evaluate(() => {
      try{ return { res: window.HEAL.restore('update'), status: window.HEAL.status() }; }
      catch(e){ return { err: String(e.message).slice(0, 100) }; }
    }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    say('restore: ' + JSON.stringify(restoreRes));
    await shot('m' + matchNo + '6_restored.png');
    // watch 45s: does update resume (stateTime advances)? does it re-quarantine?
    let reQuarantinedAt = null;
    for (let i = 0; i < 23; i++){
      await sleep(2000);
      const h = await getHeal();
      if (h.status && h.status.indexOf('QUARANTINED') >= 0){
        reQuarantinedAt = t();
        say('RE-QUARANTINED at +' + (i * 2 + 2) + 's after restore: ' + h.status);
        break;
      }
      if (i === 7 || i === 22){
        const s = await page.evaluate(FROZEN_SAMPLE).catch(() => ({}));
        samples.push({ phase: 'restored', match: matchNo, ...s });
        say('RESTORED SAMPLE +' + (i * 2 + 2) + 's: ' + JSON.stringify(s.fighters || s).slice(0, 600));
      }
    }
    await shot('m' + matchNo + '7_restore45s.png');
    qSnapshot = await getQ();
    log.push({ t: t(), restore: restoreRes, reQuarantinedAt, preRestore });
    say('restore test done: reQuarantinedAt=' + reQuarantinedAt);
    flush('restore-tested-m' + matchNo);
    return { reQuarantinedAt };
  };

  const endMatch = async () => {
    const r = await page.evaluate(() => {
      try{
        const F = new Function('return fighters')();
        window.BANNON_PINS._fall(F[0], F[1]);
        return { called: true };
      }catch(e){ return { called: false, err: String(e.message).slice(0, 200) }; }
    }).catch(e => ({ called: false, err: String(e.message).slice(0, 200) }));
    say('end match via _fall: ' + JSON.stringify(r));
    for (let i = 0; i < 30; i++){
      const gs = await page.evaluate(() => { try{ return new Function('return gameState')(); }catch(e){ return 'err'; } }).catch(() => 'eval-err');
      if (gs === 'winner' || gs === 'roundend' || gs === 'menu'){ say('match ended, gs=' + gs + ' at ' + t() + 's'); return true; }
      await sleep(2000);
    }
    say('WARNING: match did not reach winner state in 60s');
    return false;
  };
  const backToMenu = async () => {
    await page.evaluate(() => {
      const b = [...document.querySelectorAll('button')].find(x => /MAIN MENU/i.test(x.textContent || ''));
      if (b) b.click(); return !!b;
    }).catch(() => false);
    await sleep(5000);
  };

  // ---- run ----
  const m1 = await runMatch(1, { demo: true });
  let result = { m1 };
  if (m1.quarantined){
    result.observe1 = await observeQuarantine(1);
  } else if (!m1.playFailed){
    await endMatch();
    await backToMenu();
    const m2 = await runMatch(2, { demo: true, playP2Entrance: true });
    result.m2 = m2;
    if (m2.quarantined) result.observe2 = await observeQuarantine(2);
    else if (!m2.playFailed) await endMatch();
  }

  qSnapshot = await getQ();
  // final summary of throws (first 5 + counts by method)
  if (qSnapshot && qSnapshot.throws){
    const byMethod = {};
    for (const th of qSnapshot.throws){
      const k = th.cls + '.' + th.method;
      byMethod[k] = (byMethod[k] || 0) + 1;
    }
    say('THROW COUNTS BY METHOD: ' + JSON.stringify(byMethod));
    say('TOTAL RAPIER THROWS: ' + qSnapshot.throws.length);
    say('TOTAL CALLEE THROWS: ' + (qSnapshot.calleeThrows ? qSnapshot.calleeThrows.length : 0));
    say('TOTAL STEP THROWS: ' + (qSnapshot.stepThrows ? qSnapshot.stepThrows.length : 0));
    say('WORLD CREATES: ' + (qSnapshot.worldCreates ? qSnapshot.worldCreates.length : 0));
    say('UPDATE CALLS: ' + qSnapshot.updateCalls + ' STEPAR CALLS: ' + qSnapshot.stepARCalls);
  }
  log.push({ t: t(), result });
  flush('done');
  await browser.close();
  if (USE_LOCAL_SERVER) server.close();
  say('QUARANTINE HARNESS COMPLETE in ' + t() + 's');
  process.exit(0);
})().catch(e => {
  console.error('HARNESS FATAL: ' + (e && e.stack || e));
  try{
    fs.writeFileSync(path.join(OUT, 'harness_fatal.json'),
      JSON.stringify({ t: Date.now(), error: String(e && e.stack || e) }, null, 1));
  }catch(_){}
  try{ if (USE_LOCAL_SERVER) server.close(); }catch(_){}
  process.exit(3);
});
