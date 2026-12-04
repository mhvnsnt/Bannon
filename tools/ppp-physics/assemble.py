#!/usr/bin/env python3
"""Assemble the Bannon PPP + M-Hero pull-in modules from staged sources.

Reproducibility record for the pull-ppp-physics lane (Phase 2, C2).
Inputs : ../staging/ppp/lab-core/*.js  (fetched via GitHub API, never cloned)
Outputs: ../../package/src/modules/BANNON_PPP_*.js

Each module = hand-written Bannon shell (kill switch, {ok,reason} contract,
selfTest, wiring) + the PPP core file(s) VERBATIM except ONE mechanical
adaptation: the UMD root expression `typeof self !== 'undefined' ? self : this`
is replaced with the module-local sandbox `__pppRoot`, so PPP globals never
leak onto window (and never collide with the western-heart physics lane).
The script asserts the replacement count per file (exactly 1) and records
SHA-256 of every source file in SOURCES.md.

Extra adaptations (all marked ADAPT in the output):
- squishyfx.js: `window.JiggleEngine` (2x) -> `__pppJiggle()` (the Jiggle
  core lives in BANNON_PPP_XPBD, not on window).
- Loaders are hand-written (not verbatim): vendor paths re-pointed to
  assets/vendor/ and load() resolves immediately when the engine already
  has window.RAPIER / window.JOLT.
- M-Hero modules are hand-written TS->JS ports (see package directly).

Run: python3 assemble.py  (from this directory)
"""
import hashlib
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
WORKDIR = HERE  # pull-ppp-physics/ (assemble.py lives here)
STAGING = os.path.join(WORKDIR, "staging", "ppp", "lab-core")
PKG = os.path.join(WORKDIR, "package", "src", "modules")

ROOT_EXPR = "typeof self !== 'undefined' ? self : this"

SOURCES = {}  # filename -> sha256


def load_core(name, patches=()):
    """Read a staged PPP core, apply the mechanical root replacement + any
    listed (old, new, expected_count) patches, return the adapted text."""
    path = os.path.join(STAGING, name)
    with open(path, "r", encoding="utf-8") as f:
        text = f.read()
    sha = hashlib.sha256(text.encode("utf-8")).hexdigest()
    SOURCES[name] = sha
    n = text.count(ROOT_EXPR)
    assert n == 1, "%s: expected exactly 1 UMD root expr, found %d" % (name, n)
    text = text.replace(ROOT_EXPR, "__pppRoot")
    for old, new, count in patches:
        c = text.count(old)
        assert c == count, "%s: patch %r expected %d, found %d" % (name, old, count, c)
        text = text.replace(old, new)
    header = (
        "\n/* ================= CORE (verbatim except the UMD root line) ===============\n"
        " * Source: mhvnsnt/physics-playground-pwa lab/core/%s\n"
        " * SHA-256 of the staged source: %s\n"
        " * Adaptation: the UMD root expression is `__pppRoot` (this module's\n"
        " * sandbox) instead of `self`, so no PPP global leaks onto window.\n"
        " * The core is load-guarded: a missing THREE/Rapier at load time\n"
        " * records an error instead of aborting the page's script block.\n"
        " * ========================================================================== */\n" % (name, sha)
    )
    return (header + "(function(){ try{\n" + text
            + "\n}catch(e){ __coreError('" + name + "', e); } })();\n")


def write_module(filename, text):
    path = os.path.join(PKG, filename)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)
    print("wrote %s (%d bytes)" % (filename, len(text.encode("utf-8"))))


# ---------------------------------------------------------------------------
# Shared shell helpers (injected into every module shell as JS text)
# ---------------------------------------------------------------------------
SHELL_UTILS = r"""
// ---- shell utils (never-throw {ok, reason} contract) ----
var ST = { installed: false, errors: [], calls: 0, wired: [] };
try{ if (typeof __coreErrors !== 'undefined' && __coreErrors.length) ST.errors = __coreErrors.slice(); }catch(_){}
function noteErr(e){ try{ ST.errors.push(String((e && e.message) || e)); if (ST.errors.length > 20) ST.errors.shift(); }catch(_){} }
function fail(reason){ return { ok: false, reason: reason }; }
function guard(fn, reason){
  ST.calls++;
  if (!API.enabled) return fail('disabled');
  try{
    var r = fn();
    if (r && typeof r === 'object' && ('ok' in r)) return r;
    return { ok: true, value: r };
  }catch(e){ noteErr(e); return fail(reason || ('threw: ' + ((e && e.message) || e))); }
}
function stats(){ return { version: API.version, enabled: API.enabled, installed: ST.installed,
  calls: ST.calls, wired: ST.wired.slice(), errors: ST.errors.slice() }; }
function disable(){ API.enabled = false; return { ok: true, enabled: false }; }
function enable(){ API.enabled = true; return { ok: true, enabled: true }; }
function selfTestBase(checks){
  var R = [], pass = 0;
  checks.forEach(function(c){
    var ok = false, err = null;
    try{ ok = !!c.fn(); }catch(e){ err = (e && e.message) || String(e); }
    if (ok) pass++;
    R.push({ name: c.name, pass: ok, error: err });
  });
  return { pass: pass, fail: R.length - pass, total: R.length, results: R, version: API.version };
}
"""

SHELL_HEAD_TMPL = r"""// ===== %s — %s =====
// Pulled from mhvnsnt/physics-playground-pwa (lab/core) into Bannon by the
// pull-in coordinator, Phase 2 lane C2 (2026-11-22). PPP development stays
// PAUSED per Mars 2026-11-20: this pulls systems OUT of PPP only; nothing
// is pushed back to PPP.
// %s
//
// BRICK PATTERN: append-only, idempotent install, kill switches, never-throws
// {ok, reason} contract. This module LAYERS on top of BANNON_MOVEMENT /
// BANNON_ACTIVERAGDOLL (PR #273) and the live engine — it never replaces the
// movement core and never double-drives a body. Every op degrades honestly
// when its dependency is absent (see wire()).
// KILL SWITCH: window.%s_OFF = true before load installs it disabled;
// at runtime: window.%s.disable() / .enable(). Tuning: window.%s_CFG.
// Diagnostics: .stats(), .selfTest(), .wire().
(function(){
'use strict';
if (typeof window === 'undefined') return; // browser-only brick
if (window.%s) return; // idempotent — never double-install
var OFF = window.%s_OFF === true;
var CFG = window.%s_CFG || {};
// --- sandbox root: the PPP cores think this is `self`. Nothing they export
// leaks onto window; cross-core deps resolve here via live getters. ---
var __pppRoot = {};
function __def(name, fn){ try{ Object.defineProperty(__pppRoot, name, { configurable: true, enumerable: true, get: fn }); }catch(e){} }
// Load-time core errors are buffered here (ST is defined in the shell tail,
// after the cores) and merged into ST.errors at install.
var __coreErrors = [];
function __coreError(n, e){ try{ __coreErrors.push(n + ': ' + ((e && e.message) || e)); }catch(_){} }
function __three(){ try{ if (typeof THREE !== 'undefined' && THREE) return THREE; }catch(e){} return window.THREE || null; }
function __rapier(){ try{ if (typeof RAPIER !== 'undefined' && RAPIER) return RAPIER; }catch(e){} return window.RAPIER || null; }
function __jolt(){ try{ if (typeof JOLT !== 'undefined' && JOLT) return JOLT; }catch(e){} return window.JOLT || null; }
"""


# ---------------------------------------------------------------------------
# 1. BANNON_PPP_RIG — RigCore + HumanoidCore
# ---------------------------------------------------------------------------
def build_rig():
    head = SHELL_HEAD_TMPL % (
        "BANNON_PPP_RIG", "rig + humanoid cores",
        "Sources: lab/core/rig.js (semantic bone analysis + two-bone IK +\n"
        "// FABRIK) + lab/core/humanoid.js (VRM humanoid bone set + resolver +\n"
        "// expression presets). Pure math except HumanoidCore.resolve(), which\n"
        "// walks a three.js object tree. No engine dependency.",
        "BANNON_PPP_RIG", "BANNON_PPP_RIG", "BANNON_PPP_RIG",
        "BANNON_PPP_RIG", "BANNON_PPP_RIG", "BANNON_PPP_RIG",
    )
    cores = load_core("rig.js") + load_core("humanoid.js")
    tail = r"""
var RigCore = __pppRoot.RigCore || null;
var HumanoidCore = __pppRoot.HumanoidCore || null;
var API = { version: '1.0.0', enabled: !OFF, cfg: CFG, RigCore: RigCore, HumanoidCore: HumanoidCore };
""" + SHELL_UTILS + r"""
// ---- Bannon-facing wrappers (never-throw) ----
API.classify = function(name){ return guard(function(){ if (!RigCore) return fail('rig-core-missing'); return RigCore.classify(name); }); };
API.analyze = function(names){ return guard(function(){ if (!RigCore) return fail('rig-core-missing'); if (!names || !names.length) return fail('no-names'); return RigCore.analyze(names); }); };
API.resolve = function(rootObj){ return guard(function(){ if (!HumanoidCore) return fail('humanoid-core-missing'); if (!rootObj) return fail('no-root'); return HumanoidCore.resolve(rootObj); }); };
API.twoBoneIK = function(a, b, c, t, pole){ return guard(function(){ if (!RigCore) return fail('rig-core-missing'); return RigCore.twoBoneIK(a, b, c, t, pole); }); };
API.fabrik = function(pts, lens, target, pole, iters){ return guard(function(){ if (!RigCore) return fail('rig-core-missing'); return RigCore.fabrik(pts, lens, target, pole, iters); }); };
API.mirrorName = function(canon){ return guard(function(){ if (!HumanoidCore) return fail('humanoid-core-missing'); return HumanoidCore.mirrorName(canon); }); };
// Resolve a Bannon fighter's model root to canonical bones (used by the
// contact rig + jiggle layers). Accepts a fighter (f.modelRoot / f.group /
// f.root) or a bare Object3D.
API.resolveFighter = function(f){
  return guard(function(){
    if (!HumanoidCore) return fail('humanoid-core-missing');
    var root = null;
    if (f && f.isObject3D) root = f;
    else if (f) root = f.modelRoot || f.group || f.root || f.model || null;
    if (!root) return fail('no-model-root');
    var m = HumanoidCore.resolve(root);
    return { ok: true, bones: m, count: Object.keys(m).length };
  });
};
API.wire = function(){
  var hosts = [];
  try{ if (window.BANNON_MOVEMENT) hosts.push('BANNON_MOVEMENT'); }catch(e){}
  try{ if (window.BANNON_ACTIVERAGDOLL) hosts.push('BANNON_ACTIVERAGDOLL'); }catch(e){}
  try{ if (window.BPHYS) hosts.push('BPHYS'); }catch(e){}
  ST.wired = hosts.slice();
  // The rig core needs no host: it is pure analysis. Hosts are reported so
  // the coordinator can see what this brick runs alongside.
  return { ok: true, rigCore: !!RigCore, humanoidCore: !!HumanoidCore, hosts: hosts };
};
API.selfTest = function(){
  return selfTestBase([
    { name: 'rig-core-loaded', fn: function(){ return !!RigCore; } },
    { name: 'humanoid-core-loaded', fn: function(){ return !!HumanoidCore; } },
    { name: 'classify-mixamo-arm', fn: function(){ return RigCore.classify('mixamorig:LeftArm') === 'leftUpperArm'; } },
    { name: 'classify-def-leg', fn: function(){ return RigCore.classify('DEF-thigh.L') === 'leftUpperLeg'; } },
    { name: 'classify-hips', fn: function(){ return RigCore.classify('Hips') === 'hips'; } },
    { name: 'analyze-maps-roles', fn: function(){ var m = RigCore.analyze(['Hips','Spine','mixamorig:LeftArm','mixamorig:RightLeg']); return m.hips === 'Hips' && m.leftUpperArm === 'mixamorig:LeftArm'; } },
    { name: 'two-bone-ik-preserves-lengths', fn: function(){
        var r = RigCore.twoBoneIK([0,0,0],[0,-0.4,0],[0,-0.8,0],[0.1,-0.75,0],[0,-0.4,0.1]);
        function d(a,b){ return Math.sqrt((a[0]-b[0])*(a[0]-b[0])+(a[1]-b[1])*(a[1]-b[1])+(a[2]-b[2])*(a[2]-b[2])); }
        return Math.abs(d([0,0,0], r.mid) - 0.4) < 1e-6 && Math.abs(d(r.mid, r.end) - 0.4) < 1e-6; } },
    { name: 'fabrik-reaches-target', fn: function(){
        var p = RigCore.fabrik([[0,0,0],[0,-0.4,0],[0,-0.8,0]],[0.4,0.4],[0.3,-0.6,0],null,20);
        var dx = p[2][0]-0.3, dy = p[2][1]+0.6, dz = p[2][2];
        return Math.sqrt(dx*dx+dy*dy+dz*dz) < 1e-3; } },
    { name: 'humanoid-bone-table', fn: function(){ return HumanoidCore.BONES.indexOf('hips') >= 0 && HumanoidCore.BONES.indexOf('leftIndexDistal') >= 0; } },
    { name: 'mirror-name', fn: function(){ return HumanoidCore.mirrorName('leftUpperArm') === 'rightUpperArm'; } },
    { name: 'classify-canonical-finger', fn: function(){ return HumanoidCore.classifyCanonical('LeftIndex1') === 'leftIndexProximal'; } },
    { name: 'classify-canonical-finger-mixamo-hand-form-unmapped', fn: function(){
        // Upstream PPP behaviour (verbatim core): the Hand-prefixed Mixamo
        // finger form normalizes to 'handindex1', which the finger regex
        // does not match — it returns null rather than a wrong answer.
        return HumanoidCore.classifyCanonical('mixamorig:LeftHandIndex1') === null; } }
  ]);
};
API.stats = stats; API.disable = disable; API.enable = enable;
window.BANNON_PPP_RIG = API;
ST.installed = true;
API.wire();
})();
"""
    write_module("BANNON_PPP_RIG.js", head + cores + tail)


# ---------------------------------------------------------------------------
# 2. BANNON_PPP_XPBD — XPBD solver + JiggleEngine (Verlet bone chains)
# ---------------------------------------------------------------------------
def build_xpbd():
    head = SHELL_HEAD_TMPL % (
        "BANNON_PPP_XPBD", "XPBD soft-body solver + jiggle engine",
        "Sources: lab/core/xpbd.js (XPBD: Distance/Volume/ShapeMatch\n"
        "// constraints + substepped solver, three.js-agnostic) +\n"
        "// lab/core/jiggle-engine.js (Verlet rope chains: hair, skirt, belly,\n"
        "// thigh, ...). The jiggle engine drives BONES only — it never touches\n"
        "// Rapier bodies, so it cannot double-drive the ragdoll. Spring-fit\n"
        "// presets live in assets/physics/ppp/mocap/spring-fit-v*.json.",
        "BANNON_PPP_XPBD", "BANNON_PPP_XPBD", "BANNON_PPP_XPBD",
        "BANNON_PPP_XPBD", "BANNON_PPP_XPBD", "BANNON_PPP_XPBD",
    )
    cores = load_core("xpbd.js") + load_core("jiggle-engine.js")
    tail = r"""
var XPBD = __pppRoot.XPBD || null;
var Jiggle = __pppRoot.JiggleEngine || null;
var API = { version: '1.0.0', enabled: !OFF, cfg: CFG, XPBD: XPBD, Jiggle: Jiggle };
""" + SHELL_UTILS + r"""
var _jiggleHandles = [];
// Create a jiggle sim on a model root. THREE is resolved at call time so a
// late-loading three.js still works. Returns {ok, handle} — the handle is
// the upstream JiggleEngine object ({step, kickAt, impulse, chains, ...}).
API.createJiggle = function(root, opts){
  return guard(function(){
    if (!Jiggle) return fail('jiggle-core-missing');
    var T = __three();
    if (!T) return fail('three-missing');
    if (!root) return fail('no-root');
    var h = Jiggle.create(T, root, opts || {});
    _jiggleHandles.push(h);
    return { ok: true, handle: h, chains: h.chains.length,
      chainIds: h.chains.map(function(c){ return c.id; }) };
  });
};
API.detectChains = function(root){
  return guard(function(){
    if (!Jiggle) return fail('jiggle-core-missing');
    if (!root) return fail('no-root');
    var found = Jiggle.detectChains(root);
    return { ok: true, chains: found.map(function(f){ return { cat: f.cat.id, bones: f.bones.length }; }) };
  });
};
// Step every live jiggle handle (the match loop calls this once per frame;
// a no-op when nothing is attached). Never throws, never drives physics.
API.stepAll = function(dt){
  return guard(function(){
    var n = 0;
    _jiggleHandles.forEach(function(h){ try{ h.step(dt); n++; }catch(e){ noteErr(e); } });
    return { ok: true, stepped: n };
  });
};
API.kickAll = function(point, dir, power, radius){
  return guard(function(){
    var n = 0;
    _jiggleHandles.forEach(function(h){ try{ if (h.kickAt) h.kickAt(point, dir, power, radius); n++; }catch(e){ noteErr(e); } });
    return { ok: true, kicked: n };
  });
};
// XPBD: build a soft-body world. Pure math — no THREE needed.
API.createBody = function(positions, invMass){
  return guard(function(){
    if (!XPBD) return fail('xpbd-core-missing');
    return new XPBD.Body(positions, invMass);
  });
};
API.createSolver = function(opts){
  return guard(function(){
    if (!XPBD) return fail('xpbd-core-missing');
    return new XPBD.Solver(opts || {});
  });
};
API.wire = function(){
  var hosts = [];
  try{ if (window.BANNON_PPP_BODY) hosts.push('BANNON_PPP_BODY'); }catch(e){}
  try{ if (window.BANNON_PPP_RIG) hosts.push('BANNON_PPP_RIG'); }catch(e){}
  ST.wired = hosts.slice();
  return { ok: true, xpbd: !!XPBD, jiggle: !!Jiggle, three: !!__three(), hosts: hosts };
};
API.selfTest = function(){
  return selfTestBase([
    { name: 'xpbd-core-loaded', fn: function(){ return !!XPBD; } },
    { name: 'jiggle-core-loaded', fn: function(){ return !!Jiggle; } },
    { name: 'xpbd-distance-converges', fn: function(){
        var b = new XPBD.Body([0,0,0, 1,0,0]);
        b.constraints.push(new XPBD.Distance(0, 1, 0.5, 0));
        var s = new XPBD.Solver({ gravity: [0,0,0], substeps: 8 });
        s.add(b); s.step(1/60);
        var dx = b.x[3]-b.x[0], dy = b.x[4]-b.x[1], dz = b.x[5]-b.x[2];
        return Math.abs(Math.sqrt(dx*dx+dy*dy+dz*dz) - 0.5) < 0.01; } },
    { name: 'xpbd-volume-keeps-sign', fn: function(){
        var b = new XPBD.Body([0,0,0, 1,0,0, 0,1,0, 0,0,1]);
        var rest = XPBD.Volume.rest6(b.rest, 0, 1, 2, 3);
        return rest !== 0 && isFinite(rest); } },
    { name: 'xpbd-shape-match-restores', fn: function(){
        var b = new XPBD.Body([0,0,0, 1,0,0]);
        b.constraints.push(new XPBD.ShapeMatch([0,1], 1.0));
        b.p[3] = 2; // pull particle 1 away
        b.constraints[0].solve(b, 1/60);
        return Math.abs(b.p[3] - 1.5) < 0.01; } },
    { name: 'jiggle-cats-present', fn: function(){ return Jiggle.CATS.some(function(c){ return c.id === 'hair'; }) && Jiggle.CATS.some(function(c){ return c.id === 'skirt'; }); } },
    { name: 'jiggle-defaults', fn: function(){ return Jiggle.DEFAULTS.stiffness === 60 && Jiggle.DEFAULTS.damping === 1.4; } },
    { name: 'create-jiggle-no-three-no-throw', fn: function(){
        var r = API.createJiggle(null, {});
        return r && r.ok === false && !!r.reason; } }
  ]);
};
API.stats = stats; API.disable = disable; API.enable = enable;
window.BANNON_PPP_XPBD = API;
ST.installed = true;
API.wire();
})();
"""
    write_module("BANNON_PPP_XPBD.js", head + cores + tail)

# ---------------------------------------------------------------------------
# 3. BANNON_PPP_LOADERS — Jolt + Rapier lazy loaders (hand-written adaptation)
# ---------------------------------------------------------------------------
def build_loaders():
    head = SHELL_HEAD_TMPL % (
        "BANNON_PPP_LOADERS", "Jolt + Rapier lazy loaders",
        "Adapted from lab/core/jolt-loader.js + lab/core/rapier-loader.js\n"
        "// (same lazy-load-on-first-use pattern, same single-flight promise).\n"
        "// ADAPTATIONS vs PPP: (1) vendor paths re-pointed to Bannon's\n"
        "// assets/vendor/ tree; (2) load() resolves IMMEDIATELY with the\n"
        "// engine's already-loaded window.RAPIER / window.JOLT instead of\n"
        "// re-fetching — Bannon loads Rapier 0.14.0 from esm.sh at boot, so\n"
        "// the vendor file is only a fallback; (3) load failures resolve to\n"
        "// {ok:false, reason} instead of a bare rejection, so callers can\n"
        "// degrade honestly. The Jolt vendor file (~3.2 MB WASM) is NOT in\n"
        "// this PR — the Jolt loader reports 'vendor-missing' until it lands.",
        "BANNON_PPP_LOADERS", "BANNON_PPP_LOADERS", "BANNON_PPP_LOADERS",
        "BANNON_PPP_LOADERS", "BANNON_PPP_LOADERS", "BANNON_PPP_LOADERS",
    )
    body = r"""
// Vendor locations (relative to the page). The Rapier vendor file is a
// FALLBACK ONLY — the live engine already loads Rapier 0.14.0 from esm.sh,
// so loadRapier() normally resolves from window.RAPIER without fetching.
var VENDOR = {
  rapier: (CFG.rapierUrl || 'assets/vendor/rapier/rapier.mjs'),
  jolt: (CFG.joltUrl || 'assets/vendor/jolt/jolt-physics.wasm-compat.js')
};
var _rapierP = null, _joltP = null;
function resolveUrl(rel){
  try{ return new URL(rel, (typeof document !== 'undefined' && document.baseURI) || location.href).href; }
  catch(e){ return rel; }
}
function loadRapier(){
  if (__rapier()) return Promise.resolve({ ok: true, rapier: __rapier(), source: 'engine' });
  if (_rapierP) return _rapierP;
  _rapierP = (function(){
    var url = resolveUrl(VENDOR.rapier);
    var p;
    try{ p = Promise.resolve().then(function(){ return import(url); }); }
    catch(e){ _rapierP = null; return Promise.resolve({ ok: false, reason: 'import-unsupported: ' + (e && e.message) }); }
    return p.then(function(m){
      var R = m.default || m;
      return Promise.resolve(R.init()).then(function(){
        try{ window.RAPIER = R; }catch(e){}
        return { ok: true, rapier: R, source: 'vendor' };
      });
    }).catch(function(e){
      _rapierP = null;
      return { ok: false, reason: 'rapier-load-failed: ' + ((e && e.message) || e) };
    });
  })();
  return _rapierP;
}
function loadJolt(){
  if (__jolt()) return Promise.resolve({ ok: true, jolt: __jolt(), source: 'engine' });
  if (_joltP) return _joltP;
  _joltP = (function(){
    var url = resolveUrl(VENDOR.jolt);
    var p;
    try{ p = Promise.resolve().then(function(){ return import(url); }); }
    catch(e){ _joltP = null; return Promise.resolve({ ok: false, reason: 'import-unsupported: ' + (e && e.message) }); }
    return p.then(function(m){
      var factory = m.default || m;
      return Promise.resolve(factory()).then(function(J){
        try{ window.JOLT = J; }catch(e){}
        return { ok: true, jolt: J, source: 'vendor' };
      });
    }).catch(function(e){
      _joltP = null;
      return { ok: false, reason: 'jolt-load-failed: ' + ((e && e.message) || e) };
    });
  })();
  return _joltP;
}
var API = { version: '1.0.0', enabled: !OFF, cfg: CFG, vendor: VENDOR };
""" + SHELL_UTILS + r"""
API.loadRapier = function(){ if (!API.enabled) return Promise.resolve(fail('disabled')); ST.calls++; return loadRapier(); };
API.loadJolt = function(){ if (!API.enabled) return Promise.resolve(fail('disabled')); ST.calls++; return loadJolt(); };
API.rapierReady = function(){ return !!__rapier(); };
API.joltReady = function(){ return !!__jolt(); };
API.rapierVersion = function(){
  return guard(function(){
    var R = __rapier();
    if (!R) return fail('rapier-missing');
    return { ok: true, version: R.version || R.VERSION || 'unknown',
      hasWorld: typeof R.World === 'function',
      hasEventQueue: typeof R.EventQueue === 'function',
      hasJointData: !!(R.JointData && R.JointData.spherical) };
  });
};
API.wire = function(){
  var hosts = [];
  try{ if (window.BANNON_PPP_CONTACT) hosts.push('BANNON_PPP_CONTACT'); }catch(e){}
  try{ if (window.BANNON_PPP_CONTACT_JOLT) hosts.push('BANNON_PPP_CONTACT_JOLT'); }catch(e){}
  ST.wired = hosts.slice();
  return { ok: true, rapierReady: !!__rapier(), joltReady: !!__jolt(), hosts: hosts };
};
API.selfTest = function(){
  return selfTestBase([
    { name: 'rapier-loader-present', fn: function(){ return typeof API.loadRapier === 'function'; } },
    { name: 'jolt-loader-present', fn: function(){ return typeof API.loadJolt === 'function'; } },
    { name: 'vendor-paths-bannon', fn: function(){ return VENDOR.rapier.indexOf('assets/vendor/') === 0 && VENDOR.jolt.indexOf('assets/vendor/') === 0; } },
    { name: 'ready-flags-are-boolean', fn: function(){ return typeof API.rapierReady() === 'boolean' && typeof API.joltReady() === 'boolean'; } },
    { name: 'rapier-version-no-throw', fn: function(){ var r = API.rapierVersion(); return r && typeof r.ok === 'boolean'; } }
  ]);
};
API.stats = stats; API.disable = disable; API.enable = enable;
window.BANNON_PPP_LOADERS = API;
ST.installed = true;
API.wire();
})();
"""
    write_module("BANNON_PPP_LOADERS.js", head + body)


# ---------------------------------------------------------------------------
# 4. BANNON_PPP_CONTACT — ContactRig (Rapier) + ContactBVH (mesh-level)
# ---------------------------------------------------------------------------
def build_contact():
    head = SHELL_HEAD_TMPL % (
        "BANNON_PPP_CONTACT", "Rapier contact rig + mesh-level BVH truth",
        "Sources: lab/core/contact-rig.js (shared Rapier world, two-body\n"
        "// capsule contact: compound capsule colliders PARENTED TO BONES —\n"
        "// kinematic bodies re-posed from bone world transforms every frame;\n"
        "// the animation drives the physics, never the reverse) +\n"
        "// lab/core/contact-bvh.js (three-mesh-bvh shapecast between two\n"
        "// models' NATIVE skinned meshes for exact per-frame penetration\n"
        "// depth + contact point cloud).\n"
        "//\n"
        "// ADDITIVE ONLY: this rig MEASURES contact (events, depths, gaps).\n"
        "// It never writes a force into the match ragdoll. The deformation\n"
        "// layer (BANNON_PPP_BODY) consumes its events; the match engine\n"
        "// consumes its metrics. Safe to run alongside BANNON_ACTIVERAGDOLL.\n"
        "//\n"
        "// VERSION NOTE: PPP wrote this against Rapier 0.21.0; Bannon loads\n"
        "// Rapier 0.14.0 (esm.sh). The shell PROBES the Rapier API surface\n"
        "// at wire() time (World, EventQueue, JointData, ColliderDesc,\n"
        "// RigidBodyDesc, ActiveEvents) and reports 'rapier-api-mismatch'\n"
        "// instead of assuming. ContactBVH needs three-mesh-bvh, which is\n"
        "// NOT vendored in Bannon yet — it reports 'three-mesh-bvh-missing'\n"
        "// until then (PPP verified 0.7.8 on three r147; Bannon is r128, so\n"
        "// the vendored version needs a fresh r128 check before it lands).",
        "BANNON_PPP_CONTACT", "BANNON_PPP_CONTACT", "BANNON_PPP_CONTACT",
        "BANNON_PPP_CONTACT", "BANNON_PPP_CONTACT", "BANNON_PPP_CONTACT",
    )
    head += (
        "__def('THREE', __three);\n"
        "__def('HumanoidCore', function(){ return (window.BANNON_PPP_RIG && window.BANNON_PPP_RIG.HumanoidCore) || null; });\n"
        "__def('RapierLoader', function(){ return null; });\n"
        "__def('RAPIER', __rapier);\n"
        "__def('MeshBVHLib', function(){ return window.MeshBVHLib || null; });\n"
    )
    cores = load_core("contact-rig.js") + load_core("contact-bvh.js")
    tail = r"""
var ContactRig = __pppRoot.ContactRig || null;
var ContactBVH = __pppRoot.ContactBVH || null;
var API = { version: '1.0.0', enabled: !OFF, cfg: CFG, ContactRig: ContactRig, ContactBVH: ContactBVH };
""" + SHELL_UTILS + r"""
var _worldReady = false;
// Probe the Rapier API surface this rig actually calls. Bannon ships
// 0.14.0; PPP wrote against 0.21.0 — the probe, not the version string,
// decides whether the rig can run.
API.probeRapier = function(){
  return guard(function(){
    var R = __rapier();
    if (!R) return fail('rapier-missing');
    var need = {
      World: typeof R.World === 'function',
      EventQueue: typeof R.EventQueue === 'function',
      ColliderDesc: !!(R.ColliderDesc && R.ColliderDesc.cuboid && R.ColliderDesc.capsule),
      RigidBodyDesc: !!(R.RigidBodyDesc && R.RigidBodyDesc.dynamic && R.RigidBodyDesc.kinematicPositionBased),
      ActiveEvents: !!(R.ActiveEvents && (R.ActiveEvents.COLLISION_EVENTS !== undefined || R.ActiveEvents.CONTACT_EVENTS !== undefined))
    };
    var missing = Object.keys(need).filter(function(k){ return !need[k]; });
    if (missing.length) return { ok: false, reason: 'rapier-api-mismatch', missing: missing, need: need };
    return { ok: true, need: need };
  });
};
API.probeBVH = function(){
  return guard(function(){
    if (!ContactBVH) return fail('contact-bvh-core-missing');
    var lib = window.MeshBVHLib || null;
    if (!lib || !lib.MeshBVH) return fail('three-mesh-bvh-missing');
    if (!__three()) return fail('three-missing');
    return { ok: true };
  });
};
// Create the shared contact world. Uses the engine's Rapier when present;
// falls back to the lazy loader (vendor file) otherwise.
API.init = function(){
  if (!API.enabled) return Promise.resolve(fail('disabled'));
  ST.calls++;
  if (!ContactRig) return Promise.resolve(fail('contact-rig-core-missing'));
  var probe = API.probeRapier();
  if (probe.ok) {
    try{ ContactRig.createWorld(__rapier(), {}); _worldReady = true; return Promise.resolve({ ok: true, source: 'engine' }); }
    catch(e){ noteErr(e); return Promise.resolve(fail('create-world-threw: ' + ((e && e.message) || e))); }
  }
  var L = window.BANNON_PPP_LOADERS;
  if (!L) return Promise.resolve(fail('rapier-missing'));
  return L.loadRapier().then(function(r){
    if (!r || !r.ok) return fail((r && r.reason) || 'rapier-load-failed');
    var p2 = API.probeRapier();
    if (!p2.ok) return fail(p2.reason || 'rapier-api-mismatch');
    try{ ContactRig.createWorld(r.rapier, {}); _worldReady = true; return { ok: true, source: r.source || 'vendor' }; }
    catch(e){ noteErr(e); return fail('create-world-threw: ' + ((e && e.message) || e)); }
  });
};
API.addModel = function(rootObj, name){
  return guard(function(){
    if (!ContactRig) return fail('contact-rig-core-missing');
    if (!_worldReady) return fail('world-not-initialized');
    if (!rootObj) return fail('no-root');
    var m = ContactRig.addModel(rootObj, name);
    return { ok: true, model: m.name, linksBuilt: m.links.length,
      linksMissing: m.report.filter(function(r){ return !r.ok; }).length,
      resolver: m.resolver, boneCount: m.boneCount };
  });
};
API.removeModel = function(model){
  return guard(function(){
    if (!ContactRig) return fail('contact-rig-core-missing');
    ContactRig.removeModel(model);
    return { ok: true };
  });
};
API.step = function(dt){
  return guard(function(){
    if (!ContactRig) return fail('contact-rig-core-missing');
    if (!_worldReady) return fail('world-not-initialized');
    var m = ContactRig.step(dt == null ? 1/60 : dt);
    return m ? { ok: true, metrics: m } : fail('step-no-world');
  });
};
API.onContact = function(fn){
  return guard(function(){
    if (!ContactRig) return fail('contact-rig-core-missing');
    return ContactRig.onContact(fn);
  });
};
API.getFrameMetrics = function(){
  return guard(function(){
    if (!ContactRig) return fail('contact-rig-core-missing');
    var m = ContactRig.getFrameMetrics();
    return m ? { ok: true, metrics: m } : fail('no-frames-yet');
  });
};
API.buildReport = function(){
  return guard(function(){
    if (!ContactRig) return fail('contact-rig-core-missing');
    return ContactRig.buildReport();
  });
};
API.destroy = function(){
  return guard(function(){
    if (ContactRig) { try{ ContactRig.destroy(); }catch(e){ noteErr(e); } }
    _worldReady = false;
    return { ok: true };
  });
};
API.wire = function(){
  var hosts = [];
  try{ if (window.BANNON_MOVEMENT) hosts.push('BANNON_MOVEMENT'); }catch(e){}
  try{ if (window.BANNON_ACTIVERAGDOLL) hosts.push('BANNON_ACTIVERAGDOLL'); }catch(e){}
  try{ if (window.BPHYS) hosts.push('BPHYS'); }catch(e){}
  try{ if (window.BANNON_PPP_BODY) hosts.push('BANNON_PPP_BODY'); }catch(e){}
  ST.wired = hosts.slice();
  var probe = null;
  try{ probe = API.probeRapier(); }catch(e){ probe = fail('probe-threw'); }
  return { ok: true, contactRig: !!ContactRig, contactBVH: !!ContactBVH,
    worldReady: _worldReady, rapier: probe, bvh: (function(){ try{ return API.probeBVH(); }catch(e){ return fail('probe-threw'); } })(),
    hosts: hosts };
};
API.selfTest = function(){
  return selfTestBase([
    { name: 'contact-rig-loaded', fn: function(){ return !!ContactRig; } },
    { name: 'contact-bvh-loaded', fn: function(){ return !!ContactBVH; } },
    { name: 'links-table-16', fn: function(){ return ContactRig.LINKS && ContactRig.LINKS.length === 16; } },
    { name: 'probe-no-throw', fn: function(){ var r = API.probeRapier(); return r && typeof r.ok === 'boolean'; } },
    { name: 'probe-bvh-no-throw', fn: function(){ var r = API.probeBVH(); return r && typeof r.ok === 'boolean'; } },
    { name: 'add-model-before-init-refused', fn: function(){ var r = API.addModel(null, 'x'); return r && r.ok === false && (r.reason === 'world-not-initialized' || r.reason === 'no-root'); } },
    { name: 'step-before-init-refused', fn: function(){ var r = API.step(1/60); return r && r.ok === false && r.reason === 'world-not-initialized'; } }
  ]);
};
API.stats = stats; API.disable = disable; API.enable = enable;
window.BANNON_PPP_CONTACT = API;
ST.installed = true;
API.wire();
})();
"""
    write_module("BANNON_PPP_CONTACT.js", head + cores + tail)

# ---------------------------------------------------------------------------
# 5. BANNON_PPP_CONTACT_JOLT — ContactRigJolt (Jolt twin of the contact rig)
# ---------------------------------------------------------------------------
def build_contact_jolt():
    head = SHELL_HEAD_TMPL % (
        "BANNON_PPP_CONTACT_JOLT", "Jolt contact rig (twin of the Rapier rig)",
        "Source: lab/core/contact-rig-jolt.js — the SAME rig as\n"
        "// contact-rig.js with ONLY the engine calls swapped (Jolt 1.1.1),\n"
        "// so the head-to-head harness runs the identical harness on both\n"
        "// engines with the same phases and metrics. Everything\n"
        "// engine-independent (resolveSlots, deriveLinkDefs, measureRadius,\n"
        "// analytic capsuleGap / segSegDist, the metrics schema, the build\n"
        "// report) is verbatim from the Rapier rig.\n"
        "//\n"
        "// Jolt is NOT loaded by Bannon today: this module reports\n"
        "// 'jolt-missing' until the Jolt vendor file lands in\n"
        "// assets/vendor/jolt/ (see BANNON_PPP_LOADERS). It never falls back\n"
        "// to Rapier — a Jolt rig on a Rapier world would be a lie.",
        "BANNON_PPP_CONTACT_JOLT", "BANNON_PPP_CONTACT_JOLT", "BANNON_PPP_CONTACT_JOLT",
        "BANNON_PPP_CONTACT_JOLT", "BANNON_PPP_CONTACT_JOLT", "BANNON_PPP_CONTACT_JOLT",
    )
    head += (
        "__def('THREE', __three);\n"
        "__def('HumanoidCore', function(){ return (window.BANNON_PPP_RIG && window.BANNON_PPP_RIG.HumanoidCore) || null; });\n"
        "__def('JoltLoader', function(){ return null; });\n"
        "__def('JOLT', __jolt);\n"
    )
    cores = load_core("contact-rig-jolt.js")
    tail = r"""
var ContactRigJolt = __pppRoot.ContactRigJolt || null;
var API = { version: '1.0.0', enabled: !OFF, cfg: CFG, ContactRigJolt: ContactRigJolt };
""" + SHELL_UTILS + r"""
var _worldReady = false;
// Probe the Jolt API surface this rig calls. The rig needs the Jolt
// 1.1.1 shape (PhysicsSystem, BodyInterface, shape settings); the probe
// checks the entry points the core actually touches.
API.probeJolt = function(){
  return guard(function(){
    var J = __jolt();
    if (!J) return fail('jolt-missing');
    // Entry points the Jolt rig actually calls (Jolt 1.1.1 shape — see
    // contact-rig-jolt.js createWorld/addModel/step).
    var need = {
      JoltInterface: typeof J.JoltInterface === 'function',
      JoltSettings: typeof J.JoltSettings === 'function',
      BroadPhaseLayerInterfaceTable: typeof J.BroadPhaseLayerInterfaceTable === 'function',
      ObjectLayerPairFilterTable: typeof J.ObjectLayerPairFilterTable === 'function',
      BodyCreationSettings: typeof J.BodyCreationSettings === 'function',
      CapsuleShapeSettings: typeof J.CapsuleShapeSettings === 'function',
      ContactListenerJS: typeof J.ContactListenerJS === 'function',
      Vec3: typeof J.Vec3 === 'function',
      RVec3: typeof J.RVec3 === 'function',
      Quat: typeof J.Quat === 'function',
      EMotionType_Static: J.EMotionType_Static !== undefined,
      EActivation_Activate: J.EActivation_Activate !== undefined
    };
    var missing = Object.keys(need).filter(function(k){ return !need[k]; });
    if (missing.length) return { ok: false, reason: 'jolt-api-mismatch', missing: missing, need: need };
    return { ok: true, need: need };
  });
};
API.init = function(){
  if (!API.enabled) return Promise.resolve(fail('disabled'));
  ST.calls++;
  if (!ContactRigJolt) return Promise.resolve(fail('contact-rig-jolt-core-missing'));
  var probe = API.probeJolt();
  if (probe.ok) {
    try{ ContactRigJolt.createWorld(__jolt(), {}); _worldReady = true; return Promise.resolve({ ok: true, source: 'engine' }); }
    catch(e){ noteErr(e); return Promise.resolve(fail('create-world-threw: ' + ((e && e.message) || e))); }
  }
  var L = window.BANNON_PPP_LOADERS;
  if (!L) return Promise.resolve(fail('jolt-missing'));
  return L.loadJolt().then(function(r){
    if (!r || !r.ok) return fail((r && r.reason) || 'jolt-load-failed');
    var p2 = API.probeJolt();
    if (!p2.ok) return fail(p2.reason || 'jolt-api-mismatch');
    try{ ContactRigJolt.createWorld(r.jolt, {}); _worldReady = true; return Promise.resolve({ ok: true, source: r.source || 'vendor' }); }
    catch(e){ noteErr(e); return Promise.resolve(fail('create-world-threw: ' + ((e && e.message) || e))); }
  });
};
API.addModel = function(rootObj, name){
  return guard(function(){
    if (!ContactRigJolt) return fail('contact-rig-jolt-core-missing');
    if (!_worldReady) return fail('world-not-initialized');
    if (!rootObj) return fail('no-root');
    var m = ContactRigJolt.addModel(rootObj, name);
    return { ok: true, model: m.name, linksBuilt: m.links.length,
      linksMissing: m.report.filter(function(r){ return !r.ok; }).length,
      resolver: m.resolver, boneCount: m.boneCount };
  });
};
API.step = function(dt){
  return guard(function(){
    if (!ContactRigJolt) return fail('contact-rig-jolt-core-missing');
    if (!_worldReady) return fail('world-not-initialized');
    var m = ContactRigJolt.step(dt == null ? 1/60 : dt);
    return m ? { ok: true, metrics: m } : fail('step-no-world');
  });
};
API.onContact = function(fn){
  return guard(function(){
    if (!ContactRigJolt) return fail('contact-rig-jolt-core-missing');
    return ContactRigJolt.onContact(fn);
  });
};
API.getFrameMetrics = function(){
  return guard(function(){
    if (!ContactRigJolt) return fail('contact-rig-jolt-core-missing');
    var m = ContactRigJolt.getFrameMetrics();
    return m ? { ok: true, metrics: m } : fail('no-frames-yet');
  });
};
API.buildReport = function(){
  return guard(function(){
    if (!ContactRigJolt) return fail('contact-rig-jolt-core-missing');
    return ContactRigJolt.buildReport();
  });
};
API.destroy = function(){
  return guard(function(){
    if (ContactRigJolt) { try{ ContactRigJolt.destroy(); }catch(e){ noteErr(e); } }
    _worldReady = false;
    return { ok: true };
  });
};
API.wire = function(){
  var hosts = [];
  try{ if (window.BANNON_PPP_CONTACT) hosts.push('BANNON_PPP_CONTACT'); }catch(e){}
  try{ if (window.BANNON_PPP_LOADERS) hosts.push('BANNON_PPP_LOADERS'); }catch(e){}
  ST.wired = hosts.slice();
  var probe = null;
  try{ probe = API.probeJolt(); }catch(e){ probe = fail('probe-threw'); }
  return { ok: true, contactRigJolt: !!ContactRigJolt, worldReady: _worldReady, jolt: probe, hosts: hosts };
};
API.selfTest = function(){
  return selfTestBase([
    { name: 'contact-rig-jolt-loaded', fn: function(){ return !!ContactRigJolt; } },
    { name: 'links-table-16', fn: function(){ return ContactRigJolt.LINKS && ContactRigJolt.LINKS.length === 16; } },
    { name: 'probe-no-throw', fn: function(){ var r = API.probeJolt(); return r && typeof r.ok === 'boolean'; } },
    { name: 'probe-reports-jolt-missing-without-jolt', fn: function(){
        if (__jolt()) return true; // Jolt present: probe may pass; not this test's case
        var r = API.probeJolt();
        return r && r.ok === false && r.reason === 'jolt-missing'; } },
    { name: 'step-before-init-refused', fn: function(){ var r = API.step(1/60); return r && r.ok === false && r.reason === 'world-not-initialized'; } }
  ]);
};
API.stats = stats; API.disable = disable; API.enable = enable;
window.BANNON_PPP_CONTACT_JOLT = API;
ST.installed = true;
API.wire();
})();
"""
    write_module("BANNON_PPP_CONTACT_JOLT.js", head + cores + tail)


# ---------------------------------------------------------------------------
# 6. BANNON_PPP_BODY — BodyPhysics + SquishyFX (the always-on body layer)
# ---------------------------------------------------------------------------
def build_body():
    head = SHELL_HEAD_TMPL % (
        "BANNON_PPP_BODY", "always-on body physics (SquishyFX + jiggle + XPBD skin)",
        "Sources: lab/core/body-physics.js (ONE always-on body-physics\n"
        "// layer: poke = deform, run = jiggle, step = ripple, contact =\n"
        "// collision — it COMPOSES the systems, it is not a second solver)\n"
        "// + lab/core/squishyfx.js (clean-room port of the OBSERVABLE\n"
        "// behavior of SquishyFX v3.49 Fat Jiggle + Ripple + Slap Wave;\n"
        "// the paid add-on was NOT bought/downloaded/cracked — see the\n"
        "// core header).\n"
        "//\n"
        "// VISUAL-ONLY: this layer deforms MESHES (vertex displacement +\n"
        "// bone-chain jiggle). It never writes a force into the match\n"
        "// ragdoll, so it cannot double-drive BANNON_ACTIVERAGDOLL.\n"
        "// FSMP (the GPL-3.0 hdtSMP64 port) is NOT pulled: BodyPhysics\n"
        "// degrades honestly (status.fsmp = unavailable) without it.\n"
        "// ADAPT: squishyfx.js's `window.JiggleEngine` refs (2x) read the\n"
        "// Jiggle core from window.BANNON_PPP_XPBD instead.",
        "BANNON_PPP_BODY", "BANNON_PPP_BODY", "BANNON_PPP_BODY",
        "BANNON_PPP_BODY", "BANNON_PPP_BODY", "BANNON_PPP_BODY",
    )
    head += (
        "function __pppJiggle(){ try{ var X = window.BANNON_PPP_XPBD; return (X && X.Jiggle) || null; }catch(e){ return null; } }\n"
    )
    cores = load_core("squishyfx.js", patches=[
        ("window.JiggleEngine", "__pppJiggle()", 2),
    ]) + load_core("body-physics.js")
    tail = r"""
var SquishyFX = __pppRoot.SquishyFX || null;
var BodyPhysics = __pppRoot.BodyPhysics || null;
var API = { version: '1.0.0', enabled: !OFF, cfg: CFG, SquishyFX: SquishyFX, BodyPhysics: BodyPhysics };
""" + SHELL_UTILS + r"""
var _handles = [];
// Attach the always-on body layer to a model root. preset is the PPP
// preset shape ({zones, bone:{stiffness,damping,gravity,sizes}, ...});
// when omitted, a conservative default (soft jiggle, no FSMP) applies.
API.attach = function(root, preset, opts){
  return guard(function(){
    if (!BodyPhysics) return fail('body-physics-core-missing');
    if (!SquishyFX) return fail('squishyfx-core-missing');
    var T = __three();
    if (!T) return fail('three-missing');
    if (!root) return fail('no-root');
    var o = opts || {};
    o.squishyfxModule = SquishyFX; // the opts channel — no window.SquishyFX needed
    var p = preset || { zones: [], bone: { stiffness: 60, damping: 1.4, gravity: 1.0, sizes: {} } };
    var h = BodyPhysics.attach(T, root, p, o);
    if (!h || !h.ok) return fail('attach-failed: ' + ((h && h.error) || 'unknown'));
    _handles.push(h);
    return { ok: true, handle: h, status: h.status, zones: (h.status && h.status.zones) || [] };
  });
};
API.stepAll = function(dt){
  return guard(function(){
    var n = 0;
    _handles.forEach(function(h){ try{ if (h.step) h.step(dt); n++; }catch(e){ noteErr(e); } });
    return { ok: true, stepped: n };
  });
};
API.pokeAll = function(point, dir, force){
  return guard(function(){
    var n = 0, res = [];
    _handles.forEach(function(h){
      try{ if (h.poke) { res.push(h.poke(point, dir, force)); n++; } }catch(e){ noteErr(e); }
    });
    return { ok: true, poked: n, results: res };
  });
};
API.detachAll = function(){
  return guard(function(){
    _handles.forEach(function(h){ try{ if (h.detach) h.detach(); }catch(e){ noteErr(e); } });
    var n = _handles.length; _handles = [];
    return { ok: true, detached: n };
  });
};
API.solverParams = function(zone){
  return guard(function(){
    if (!SquishyFX) return fail('squishyfx-core-missing');
    return SquishyFX.solverParams(zone || {});
  });
};
API.wire = function(){
  var hosts = [];
  try{ if (window.BANNON_PPP_XPBD) hosts.push('BANNON_PPP_XPBD'); }catch(e){}
  try{ if (window.BANNON_PPP_CONTACT) hosts.push('BANNON_PPP_CONTACT'); }catch(e){}
  try{ if (window.BANNON_MOVEMENT) hosts.push('BANNON_MOVEMENT'); }catch(e){}
  ST.wired = hosts.slice();
  return { ok: true, bodyPhysics: !!BodyPhysics, squishyfx: !!SquishyFX,
    jiggle: !!__pppJiggle(), three: !!__three(), fsmp: false, hosts: hosts };
};
API.selfTest = function(){
  return selfTestBase([
    { name: 'body-physics-loaded', fn: function(){ return !!BodyPhysics; } },
    { name: 'squishyfx-loaded', fn: function(){ return !!SquishyFX; } },
    { name: 'body-physics-version', fn: function(){ return BodyPhysics.VERSION && BodyPhysics.VERSION.indexOf('body-physics/') === 0; } },
    { name: 'squishyfx-version', fn: function(){ return SquishyFX.VERSION && SquishyFX.VERSION.indexOf('squishyfx-native/') === 0; } },
    { name: 'solver-params-sane', fn: function(){
        var p = SquishyFX.solverParams({ stiffness: 0.45, damping: 0.55, mass: 1.0 });
        return p.retain > 0.8 && p.retain < 1 && p.springK > 0 && p.iters >= 1; } },
    { name: 'preset-behaviors-present', fn: function(){ return !!SquishyFX.PRESET_BEHAVIORS && Object.keys(SquishyFX.PRESET_BEHAVIORS).length > 0; } },
    { name: 'attach-no-root-refused', fn: function(){ var r = API.attach(null, null, {}); return r && r.ok === false && !!r.reason; } }
  ]);
};
API.stats = stats; API.disable = disable; API.enable = enable;
window.BANNON_PPP_BODY = API;
ST.installed = true;
API.wire();
})();
"""
    write_module("BANNON_PPP_BODY.js", head + cores + tail)

# ---------------------------------------------------------------------------
# 7. BANNON_PPP_FIGHT — Moveset core + FightCore (deterministic fight sim + AI)
# ---------------------------------------------------------------------------
def build_fight():
    head = SHELL_HEAD_TMPL % (
        "BANNON_PPP_FIGHT", "moveset timelines + deterministic fight AI",
        "Sources: lab/core/moveset.js (normalizes seconds- or frame-based\n"
        "// move data into 60fps frame timelines; phaseAt / advantage) +\n"
        "// lab/core/fight-ai.js (deterministic 1-D fight sim, 60 Hz, with a\n"
        "// utility-scored AI state machine + tunable personalities:\n"
        "// balanced / aggressive / defensive / random).\n"
        "//\n"
        "// DATA, NOT A DRIVER: this module never steps the live match. The\n"
        "// CPU AI consults suggestMove() for its next decision; the sim\n"
        "// (Match/batch) is a headless balance lab — run 10,000 matches in\n"
        "// milliseconds to tune a moveset before it ever reaches the ring.\n"
        "// Sample data: assets/physics/ppp/movesets/sample-brawler.json\n"
        "// (original test data). The Tekken-derived PPP movesets were NOT\n"
        "// shipped — see docs/physics/PPP-MHERO-PULLIN.md.",
        "BANNON_PPP_FIGHT", "BANNON_PPP_FIGHT", "BANNON_PPP_FIGHT",
        "BANNON_PPP_FIGHT", "BANNON_PPP_FIGHT", "BANNON_PPP_FIGHT",
    )
    cores = load_core("moveset.js") + load_core("fight-ai.js")
    tail = r"""
var Moveset = __pppRoot.Moveset || null;
var FightCore = __pppRoot.FightCore || null;
var API = { version: '1.0.0', enabled: !OFF, cfg: CFG, Moveset: Moveset, FightCore: FightCore };
""" + SHELL_UTILS + r"""
// Normalize a moveset JSON (PPP shape: {name, moves:{id:{dmg,startupF,...}}}
// or Bannon rows mapped by the caller) into frame timelines.
API.loadMoveset = function(json){
  return guard(function(){
    if (!Moveset) return fail('moveset-core-missing');
    if (!json) return fail('no-moveset-json');
    var ms = Moveset.load(json);
    return { ok: true, name: ms.name, moves: ms.moves.length, moveset: ms };
  });
};
// Map a Bannon move row ({dmg/startup/active/recovery in seconds, or
// frame fields}) to a normalized move. Bannon rows use seconds; the core
// converts at 60fps.
API.normalizeMove = function(id, move){
  return guard(function(){
    if (!Moveset) return fail('moveset-core-missing');
    if (!move) return fail('no-move');
    return Moveset.normalizeMove(id, move);
  });
};
API.phaseAt = function(move, frame){
  return guard(function(){
    if (!Moveset) return fail('moveset-core-missing');
    if (!move) return fail('no-move');
    return Moveset.phaseAt(move, frame);
  });
};
API.advantage = function(move, onBlock){
  return guard(function(){
    if (!Moveset) return fail('moveset-core-missing');
    if (!move) return fail('no-move');
    return Moveset.advantage(move, !!onBlock);
  });
};
// One AI decision: given a normalized moveset, the two fighters' 1-D
// state and a style, return the move the utility AI would pick (or a
// walk/idle/block intent). The live CPU calls this; the sim never runs
// the live match.
API.suggestMove = function(moveset, me, op, style){
  return guard(function(){
    if (!FightCore || !Moveset) return fail('fight-core-missing');
    if (!moveset || !moveset.moves || !moveset.moves.length) return fail('no-moves');
    var m = new FightCore.Match({ moves: moveset.moves, styleA: style || 'balanced', styleB: style || 'balanced', seed: 7 });
    var a = m.a, b = m.b;
    if (me) { if (typeof me.x === 'number') a.x = me.x; if (typeof me.hp === 'number') a.hp = me.hp; }
    if (op) { if (typeof op.x === 'number') b.x = op.x; if (typeof op.hp === 'number') b.hp = op.hp; }
    m.decide(a, b);
    if (a.state === 'attack' && a.move) return { ok: true, intent: 'attack', move: a.move.id, name: a.move.name };
    return { ok: true, intent: a.state, move: null };
  });
};
// Headless balance lab: n seeded matches between two styles.
API.batch = function(moveset, styleA, styleB, n, seed){
  return guard(function(){
    if (!FightCore) return fail('fight-core-missing');
    if (!moveset || !moveset.moves || !moveset.moves.length) return fail('no-moves');
    var res = FightCore.batch(moveset.moves, styleA || 'balanced', styleB || 'balanced', n || 100, seed || 7);
    return { ok: true, batch: res };
  });
};
API.wire = function(){
  var hosts = [];
  try{ if (window.BANNON_MOVEMENT) hosts.push('BANNON_MOVEMENT'); }catch(e){}
  ST.wired = hosts.slice();
  return { ok: true, moveset: !!Moveset, fightCore: !!FightCore, hosts: hosts };
};
API.selfTest = function(){
  var SAMPLE = { name: 't', moves: {
    jab: { name: 'Jab', dmg: 5, startupF: 10, activeF: 2, recoveryF: 12, hitstunF: 18, blockstunF: 13, props: ['high'] },
    sweep: { name: 'Low Sweep', dmg: 12, startupF: 18, activeF: 4, recoveryF: 28, hitstunF: 40, blockstunF: 8, props: ['low', 'knockdown'] }
  } };
  return selfTestBase([
    { name: 'moveset-core-loaded', fn: function(){ return !!Moveset; } },
    { name: 'fight-core-loaded', fn: function(){ return !!FightCore; } },
    { name: 'normalize-frames', fn: function(){ var m = Moveset.normalizeMove('jab', SAMPLE.moves.jab); return m.total === 24 && m.damage === 5; } },
    { name: 'normalize-seconds', fn: function(){ var m = Moveset.normalizeMove('g', { name: 'G', dmg: 30, startup: 0.2, active: 0.05, recovery: 0.6, props: ['throw'] }); return m.startup === 12 && m.total === 51; } },
    { name: 'phase-at', fn: function(){ var m = Moveset.normalizeMove('jab', SAMPLE.moves.jab); return Moveset.phaseAt(m, 0) === 'startup' && Moveset.phaseAt(m, 10) === 'active' && Moveset.phaseAt(m, 12) === 'recovery' && Moveset.phaseAt(m, 24) === 'done'; } },
    { name: 'advantage', fn: function(){ var m = Moveset.normalizeMove('jab', SAMPLE.moves.jab); return Moveset.advantage(m, false) === 18 - 1 - 12; } },
    { name: 'match-deterministic', fn: function(){
        var ms = Moveset.load(SAMPLE);
        var m1 = new FightCore.Match({ moves: ms.moves, seed: 7 }).run();
        var m2 = new FightCore.Match({ moves: ms.moves, seed: 7 }).run();
        return m1.winner === m2.winner && m1.frame === m2.frame; } },
    { name: 'batch-aggregates', fn: function(){
        var ms = Moveset.load(SAMPLE);
        var r = FightCore.batch(ms.moves, 'aggressive', 'defensive', 10, 7);
        return r.A + r.B + r.draw === 10 && r.frames > 0; } },
    { name: 'suggest-move-no-throw', fn: function(){ var ms = Moveset.load(SAMPLE); var r = API.suggestMove(ms, {x:0,hp:100}, {x:0.5,hp:100}, 'balanced'); return r && r.ok === true && !!r.intent; } }
  ]);
};
API.stats = stats; API.disable = disable; API.enable = enable;
window.BANNON_PPP_FIGHT = API;
ST.installed = true;
API.wire();
})();
"""
    write_module("BANNON_PPP_FIGHT.js", head + cores + tail)


# ---------------------------------------------------------------------------
# 8. BANNON_PPP_ANIM — AnimStack + FaceCore + ModelPrep + ModelRestore +
#    Capture + ViewerCamera
# ---------------------------------------------------------------------------
def build_anim():
    head = SHELL_HEAD_TMPL % (
        "BANNON_PPP_ANIM", "layered animation + face + model QA + capture + camera",
        "Sources: lab/core/anim-stack.js (Unreal AnimGraph-style layered\n"
        "// animation on three.js AnimationMixer: measured per-track variance\n"
        "// -> base layer + masked layers composed into one real clip) +\n"
        "// lab/core/face.js (ARKit-52 channels, viseme recipes, morph-name\n"
        "// resolution, formant-band audio->viseme estimator) +\n"
        "// lab/core/model-prep.js (env/fixMaterials/realClips/IdlePose) +\n"
        "// lab/core/model-restore.js (automatic model-restore pipeline:\n"
        "// weights, bind pose, culling, morphs, bone map, deformation\n"
        "// check) + lab/core/capture.js (canvas -> WebM/MP4 + PNG stills)\n"
        "// + lab/core/viewer-camera.js (Prisma/WWE-CAS/OrbitControls camera\n"
        "// grammar: orbit/pan/dolly + part presets).\n"
        "//\n"
        "// UTILITIES, NOT DRIVERS: nothing here steps the match. The creator\n"
        "// and the model pipeline call these; the match loop does not.",
        "BANNON_PPP_ANIM", "BANNON_PPP_ANIM", "BANNON_PPP_ANIM",
        "BANNON_PPP_ANIM", "BANNON_PPP_ANIM", "BANNON_PPP_ANIM",
    )
    head += (
        "__def('THREE', __three);\n"
        "__def('RigCore', function(){ return (window.BANNON_PPP_RIG && window.BANNON_PPP_RIG.RigCore) || null; });\n"
    )
    cores = (load_core("anim-stack.js") + load_core("face.js")
             + load_core("model-prep.js") + load_core("model-restore.js")
             + load_core("capture.js") + load_core("viewer-camera.js"))
    tail = r"""
var AnimStack = __pppRoot.AnimStack || null;
var FaceCore = __pppRoot.FaceCore || null;
var ModelPrep = __pppRoot.ModelPrep || null;
var ModelRestore = __pppRoot.ModelRestore || null;
var Capture = __pppRoot.Capture || null;
var ViewerCamera = __pppRoot.ViewerCamera || null;
var API = { version: '1.0.0', enabled: !OFF, cfg: CFG,
  AnimStack: AnimStack, FaceCore: FaceCore, ModelPrep: ModelPrep,
  ModelRestore: ModelRestore, Capture: Capture, ViewerCamera: ViewerCamera };
""" + SHELL_UTILS + r"""
// Give ModelRestore the RigCore it wants (its useRigCore injection channel).
try{
  if (ModelRestore && ModelRestore.useRigCore && window.BANNON_PPP_RIG && window.BANNON_PPP_RIG.RigCore)
    ModelRestore.useRigCore(window.BANNON_PPP_RIG.RigCore);
}catch(e){ noteErr(e); }
// --- animation layering ---
API.analyzeClip = function(clip){
  return guard(function(){
    if (!AnimStack) return fail('anim-stack-core-missing');
    if (!clip) return fail('no-clip');
    return AnimStack.analyze(clip);
  });
};
API.buildLayered = function(clips){
  return guard(function(){
    if (!AnimStack) return fail('anim-stack-core-missing');
    if (!clips || !clips.length) return fail('no-clips');
    if (!__three()) return fail('three-missing');
    return AnimStack.build(clips);
  });
};
API.anyArmMotion = function(clips){
  return guard(function(){
    if (!AnimStack) return fail('anim-stack-core-missing');
    if (!clips) return fail('no-clips');
    return AnimStack.anyArmMotion(clips);
  });
};
// --- face ---
API.resolveMorph = function(morphNames){
  return guard(function(){
    if (!FaceCore) return fail('face-core-missing');
    // FaceCore.resolve takes the model's morph-target NAME LIST (array)
    // and returns a channel -> morph-index map; a single name is not valid.
    if (!Array.isArray(morphNames)) return fail('morph-names-must-be-array');
    return FaceCore.resolve(morphNames);
  });
};
API.mixExpression = function(expression, viseme, level){
  return guard(function(){
    if (!FaceCore) return fail('face-core-missing');
    return FaceCore.mix(expression, viseme, level);
  });
};
API.estimateViseme = function(mags, sr, gate){
  return guard(function(){
    if (!FaceCore) return fail('face-core-missing');
    if (!mags) return fail('no-spectrum');
    return FaceCore.estimate(mags, sr, gate);
  });
};
// --- model QA ---
API.fixMaterials = function(obj){
  return guard(function(){
    if (!ModelPrep) return fail('model-prep-core-missing');
    if (!obj) return fail('no-object');
    ModelPrep.fixMaterials(obj);
    return { ok: true };
  });
};
API.realClips = function(obj){
  return guard(function(){
    if (!ModelPrep) return fail('model-prep-core-missing');
    if (!obj) return fail('no-object');
    return ModelPrep.realClips(obj);
  });
};
API.restoreModel = function(obj, opts){
  return guard(function(){
    if (!ModelRestore) return fail('model-restore-core-missing');
    if (!obj) return fail('no-object');
    var o = opts || {};
    if (!o.ModelPrep && ModelPrep) o.ModelPrep = ModelPrep;
    return ModelRestore.restore(obj, o);
  });
};
API.checkDeformation = function(obj){
  return guard(function(){
    if (!ModelRestore) return fail('model-restore-core-missing');
    if (!obj) return fail('no-object');
    return ModelRestore.checkDeformation(obj);
  });
};
// --- capture + camera ---
API.captureStart = function(canvas, opts){
  return guard(function(){
    if (!Capture) return fail('capture-core-missing');
    if (!canvas) return fail('no-canvas');
    return Capture.start(canvas, opts || {});
  });
};
API.createCamera = function(){
  return guard(function(){
    if (!ViewerCamera) return fail('viewer-camera-core-missing');
    return ViewerCamera.create();
  });
};
API.wire = function(){
  var hosts = [];
  try{ if (window.BANNON_PPP_RIG) hosts.push('BANNON_PPP_RIG'); }catch(e){}
  try{ if (window.BANNON_CUSTOMIZE) hosts.push('BANNON_CUSTOMIZE'); }catch(e){}
  ST.wired = hosts.slice();
  return { ok: true, animStack: !!AnimStack, faceCore: !!FaceCore,
    modelPrep: !!ModelPrep, modelRestore: !!ModelRestore, capture: !!Capture,
    viewerCamera: !!ViewerCamera, three: !!__three(), hosts: hosts };
};
API.selfTest = function(){
  return selfTestBase([
    { name: 'anim-stack-loaded', fn: function(){ return !!AnimStack; } },
    { name: 'face-core-loaded', fn: function(){ return !!FaceCore; } },
    { name: 'model-prep-loaded', fn: function(){ return !!ModelPrep; } },
    { name: 'model-restore-loaded', fn: function(){ return !!ModelRestore; } },
    { name: 'capture-loaded', fn: function(){ return !!Capture; } },
    { name: 'viewer-camera-loaded', fn: function(){ return !!ViewerCamera; } },
    { name: 'arkit-52', fn: function(){ return FaceCore.ARKIT && FaceCore.ARKIT.length === 52; } },
    { name: 'face-resolve-jaw', fn: function(){ return FaceCore.resolve(['jawOpen', 'mouthSmileLeft']).jawOpen === 0; } },
    { name: 'face-mix-clamps', fn: function(){ var w = FaceCore.mix('Smile', 'aa', 1); return w.jawOpen <= 1 && w.mouthSmileLeft > 0; } },
    { name: 'viseme-silence', fn: function(){ var r = FaceCore.estimate(new Array(64).fill(0), 16000); return r.viseme === 'sil'; } },
    { name: 'anim-analyze-flat-track', fn: function(){
        var clip = { name: 't', duration: 1, tracks: [
          { name: 'hips.quaternion', getValueSize: function(){ return 4; }, values: new Float32Array([0,0,0,1, 0,0,0,1, 0,0,0,1]) },
          { name: 'arm.quaternion', getValueSize: function(){ return 4; }, values: new Float32Array([0,0,0,1, 0.5,0,0,1, 0,0,0,1]) }
        ] };
        var a = AnimStack.analyze(clip);
        return a.moving.arm === true && !a.moving.hips && a.flat.hips === true; } },
    { name: 'camera-create-no-throw', fn: function(){ var c = ViewerCamera.create(); return !!c && typeof c.applyPreset === 'function'; } },
    { name: 'camera-unknown-preset-honest', fn: function(){ var c = ViewerCamera.create(); var r = c.applyPreset('nope'); return r && r.ok === false && r.reason === 'unknown-preset'; } }
  ]);
};
API.stats = stats; API.disable = disable; API.enable = enable;
window.BANNON_PPP_ANIM = API;
ST.installed = true;
API.wire();
})();
"""
    write_module("BANNON_PPP_ANIM.js", head + cores + tail)

# ---------------------------------------------------------------------------
# main
# ---------------------------------------------------------------------------
def main():
    build_rig()
    build_xpbd()
    build_loaders()
    build_contact()
    build_contact_jolt()
    build_body()
    build_fight()
    build_anim()
    # SOURCES.md — SHA-256 record for verification
    lines = ["# PPP core sources — SHA-256 (staged copies)\n",
             "Staged from mhvnsnt/physics-playground-pwa via GitHub API\n",
             "(contents endpoint, no clone) on 2026-11-22. Verify with:\n",
             "  sha256sum staging/ppp/lab-core/<file>\n", ""]
    for name in sorted(SOURCES):
        lines.append("- lab/core/%s  sha256:%s" % (name, SOURCES[name]))
    lines.append("")
    lines.append("M-Hero sources (hand-ported TS->JS, see module headers):")
    lines.append("- mhvnsnt/M-Hero-Simulator- src/physics/*.ts (6 files)")
    lines.append("- mhvnsnt/M-Hero-Simulator- src/customization/customizer/*.ts")
    lines.append("- mhvnsnt/M-Hero-Simulator- src/customization/facepaint/*.ts")
    lines.append("- mhvnsnt/M-Hero-Simulator- src/customization/mhero-adapter.ts")
    lines.append("")
    src_path = os.path.join(WORKDIR, "package", "tools", "ppp-physics", "SOURCES.md")
    os.makedirs(os.path.dirname(src_path), exist_ok=True)
    with open(src_path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))
    print("wrote tools/ppp-physics/SOURCES.md")


if __name__ == "__main__":
    main()
