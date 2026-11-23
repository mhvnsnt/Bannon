// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 265 of 274, 16361 chars, sha256 6a26d958d951dbad…
// DO NOT EDIT the body below; the harness loads it as-is.

(function(){
'use strict';
if (typeof THREE === 'undefined' || !THREE.GLTFLoader){ try{ console.warn('[BANNON_ARENA_2K] THREE/GLTFLoader missing — brick inert'); }catch(e){} return; }

/* ---------- paths + constants ---------- */
var BASE = 'assets/reference/wwe2k19/';
var GLB_DIR = BASE + 'glb/arenas/';
var TEX_DIR = BASE + 'textures/';
var TEXMAP_URL = TEX_DIR + 'texmap.json';
var FLOOR_DROP = 0.85;      // 2K arena floor is y=0; Bannon's arena floor is y=-DECK_H (-0.85)
var FOG_PROC = 0.04;        // engine default FogExp2 density (buildArena)
var FAR_PROC = 100;         // engine default camera far
var FAR_2K = 400;           // WM bowl reaches ~140 m from the ring

/* ---------- presets: GLB sets per arena (ring at origin in every GLB, metres, Y-up) ---------- */
var PRESETS = {
  RAW_2K:          { label:'RAW — 2K19',          glbs:['arstadium00029','arfloor00062'],                          accent:0xd21f2c, fog:0.008 },
  SMACKDOWN_2K:    { label:'SMACKDOWN — 2K19',    glbs:['arstadium00022','arfloor00062'],                          accent:0x2b6cff, fog:0.008 },
  WRESTLEMANIA_2K: { label:'WRESTLEMANIA — 2K19', glbs:['arstadium00011','arentrance00105','arceilinglight00007'], accent:0xffd24a, fog:0.006 },
  NXT_2K:          { label:'NXT TAKEOVER — 2K19', glbs:['arentrance00018','arfloor00062'],                          accent:0xffd400, fog:0.010 }
};

/* ---------- register the presets with the engine's own tables (least invasive route) ---------- */
try{
  window.ARENA_PRESETS = window.ARENA_PRESETS || {};
  var _add = function(k, v){ if (!window.ARENA_PRESETS[k]) window.ARENA_PRESETS[k] = v; };
  _add('RAW_2K',          { name:'Raw (WWE 2K19)',         accent:0xd21f2c, tron:0xd21f2c, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'RAW 2K',         barricadeStyle:'broadcast', venue:'arena' });
  _add('SMACKDOWN_2K',    { name:'SmackDown (WWE 2K19)',   accent:0x2b6cff, tron:0x2b6cff, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'SMACKDOWN 2K',   barricadeStyle:'broadcast', venue:'arena' });
  _add('WRESTLEMANIA_2K', { name:'WrestleMania (WWE 2K19)',accent:0xffd24a, tron:0xffd24a, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'WRESTLEMANIA 2K', barricadeStyle:'broadcast', venue:'stadium' });
  _add('NXT_2K',          { name:'NXT TakeOver (WWE 2K19)',accent:0xffd400, tron:0xffd400, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'NXT 2K',         barricadeStyle:'broadcast', venue:'arena' });
  window.PROMO_VIBES = window.PROMO_VIBES || {};
  var _vib = function(k, v){ if (!window.PROMO_VIBES[k]) window.PROMO_VIBES[k] = v; };
  _vib('RAW_2K',          { tagline:'RED BRAND',    mood:'arena',    bg:0x0a0508 });
  _vib('SMACKDOWN_2K',    { tagline:'BLUE BRAND',   mood:'arena',    bg:0x05080e });
  _vib('WRESTLEMANIA_2K', { tagline:'THE SHOWCASE', mood:'festival', bg:0x0a0810 });
  _vib('NXT_2K',          { tagline:'TAKEOVER',     mood:'arena',    bg:0x0a0a04 });
}catch(e){}

/* ---------- state ---------- */
var enabled = true;
try{ enabled = (window.localStorage.getItem('bannon_2k_arena') !== '0'); }catch(e){}
var texmap = null, texmapLoading = false, texmapQueue = [];
var glbCache = {};    // stem -> {state:'loading'|'ready'|'error', scene?, cbs[]}
var texCache = {};    // png name -> THREE.Texture
var screenTexCache = {};
var currentKey = null, currentGroup = null, attachToken = 0;
var pendingStageChildren = [], pendingFloor = null;

/* ---------- texture map (sidecar JSON: mesh name -> {map, emissiveMap, normalMap} / procedural) ---------- */
function ensureTexmap(cb){
  if (texmap){ cb(); return; }
  texmapQueue.push(cb);
  if (texmapLoading) return;
  texmapLoading = true;
  var done = function(j){ texmap = j || {map:{}}; texmapLoading = false;
    var q = texmapQueue; texmapQueue = []; q.forEach(function(f){ try{ f(); }catch(e){} }); };
  try{
    fetch(TEXMAP_URL).then(function(r){ return r.json(); }).then(done).catch(function(e){
      try{ console.warn('[BANNON_ARENA_2K] texmap fetch failed — PBR fallback only', e); }catch(_){} done(null); });
  }catch(e){ done(null); }
}
function loadTex(name, srgb){
  if (texCache[name]) return texCache[name];
  var t = new THREE.TextureLoader().load(TEX_DIR + name);
  if (srgb && THREE.sRGBEncoding !== undefined) t.encoding = THREE.sRGBEncoding;
  t.anisotropy = 4;
  texCache[name] = t;
  return t;
}
/* Bannon-branded screen for the 2K movie/LED surfaces (yModelMovie = video screens: no static
   texture exists in the pack, so the loader draws our own — never a dead black panel). */
function screenTexture(accent){
  var key = 's' + (accent >>> 0).toString(16);
  if (screenTexCache[key]) return screenTexCache[key];
  var c = document.createElement('canvas'); c.width = 512; c.height = 256;
  var g = c.getContext('2d');
  var ac = '#' + ('000000' + (accent >>> 0).toString(16)).slice(-6);
  g.fillStyle = '#04050a'; g.fillRect(0, 0, 512, 256);
  var grd = g.createRadialGradient(256, 128, 20, 256, 128, 320);
  grd.addColorStop(0, ac); grd.addColorStop(1, '#04050a');
  g.globalAlpha = 0.4; g.fillStyle = grd; g.fillRect(0, 0, 512, 256); g.globalAlpha = 1;
  g.strokeStyle = ac; g.lineWidth = 6; g.globalAlpha = 0.8; g.strokeRect(6, 6, 500, 244); g.globalAlpha = 1;
  g.font = 'bold 84px Arial Black, sans-serif'; g.textAlign = 'center'; g.textBaseline = 'middle';
  g.fillStyle = ac; g.shadowColor = ac; g.shadowBlur = 30;
  g.fillText('BANNON', 256, 118); g.shadowBlur = 0;
  g.font = 'bold 26px Arial, sans-serif'; g.fillStyle = '#e8e8ee'; g.globalAlpha = 0.85;
  g.fillText('2K ARENA', 256, 186); g.globalAlpha = 1;
  var t = new THREE.CanvasTexture(c);
  if (THREE.sRGBEncoding !== undefined) t.encoding = THREE.sRGBEncoding;
  t.anisotropy = 4;
  screenTexCache[key] = t;
  return t;
}
/* PBR fallback for unmapped meshes (5.6% of tris: speakers, roof, sky, monitor frames).
   Nothing renders flat gray: dark bowl metal/fabric + lit screens. */
function fallbackMaterial(meshName, shader, accent){
  var n = (meshName || '').toLowerCase();
  var m = new THREE.MeshStandardMaterial({ side:THREE.DoubleSide, roughness:0.85, metalness:0.1 });
  if (/screen|monita|movie|led|tron|score|display/.test(n)){
    var st = screenTexture(accent);
    m.map = st; m.emissive = new THREE.Color(0xffffff); m.emissiveMap = st; m.emissiveIntensity = 0.9;
    m.roughness = 0.6; m.metalness = 0.0;
  } else if (shader === 'yIllumination'){
    m.color.setHex(0x0a0a0c); m.emissive.setHex(0xfff2cc); m.emissiveIntensity = 0.8;
  } else if (/truss|speaker|pipe|tube|frame|rig/.test(n)){
    m.color.setHex(0x17181c); m.metalness = 0.7; m.roughness = 0.5;
  } else if (/seat|chair/.test(n)){
    m.color.setHex(0x4a1218); m.roughness = 0.95;
  } else if (/curtain/.test(n)){
    m.color.setHex(0x141018); m.roughness = 1.0;
  } else if (/sky/.test(n)){
    m.color.setHex(0x05070e); m.roughness = 1.0; m.metalness = 0.0;
  } else {
    m.color.setHex(0x232028);
  }
  return m;
}
function applyMaterials(group, pac, accent){
  var pm = (texmap && texmap.map && texmap.map[pac]) || {};
  group.traverse(function(o){
    if (!o.isMesh) return;
    o.castShadow = false; o.receiveShadow = true;
    var e = pm[o.name];
    var shader = (o.name || '').split('_').pop() || '';
    if (e && e.procedural === 'screen'){
      var st = screenTexture(accent);
      o.material = new THREE.MeshStandardMaterial({ map:st, emissive:0xffffff, emissiveMap:st,
        emissiveIntensity:1.0, roughness:0.6, metalness:0.0, side:THREE.DoubleSide });
      return;
    }
    if (e && (e.map || e.emissiveMap)){
      var mat = new THREE.MeshStandardMaterial({ side:THREE.DoubleSide, roughness:0.85, metalness:0.05 });
      if (e.map) mat.map = loadTex(e.map, true);
      if (e.normalMap) mat.normalMap = loadTex(e.normalMap, false);
      if (e.emissiveMap){
        mat.emissiveMap = loadTex(e.emissiveMap, true);
        mat.emissive = new THREE.Color(0xffffff); mat.emissiveIntensity = 1.1;
      }
      o.material = mat;
      return;
    }
    o.material = fallbackMaterial(o.name, shader, accent);
  });
}

/* ---------- GLB loading (cached per stem; the dressed scene is re-parented on rebuild) ---------- */
function failGLB(stem){
  var rec = glbCache[stem] || { cbs:[] };
  glbCache[stem] = { state:'error' };
  (rec.cbs || []).forEach(function(f){ try{ f(null); }catch(e){} });
}
function loadGLB(stem, cb){
  var c = glbCache[stem];
  if (c){
    if (c.state === 'ready'){ cb(c.scene); return; }
    if (c.state === 'error'){ cb(null); return; }
    c.cbs.push(cb); return;
  }
  glbCache[stem] = { state:'loading', cbs:[cb] };
  var loader;
  try{ loader = new THREE.GLTFLoader(); }catch(e){ failGLB(stem); return; }
  loader.load(GLB_DIR + stem + '.glb', function(gltf){
    var rec = glbCache[stem];
    glbCache[stem] = { state:'ready', scene:gltf.scene };
    (rec.cbs || []).forEach(function(f){ try{ f(gltf.scene); }catch(e){} });
  }, undefined, function(){
    try{ console.warn('[BANNON_ARENA_2K] GLB failed to load: ' + stem); }catch(_){}
    failGLB(stem);
  });
}

/* ---------- fog + far plane (the bowl is 100m+ across; engine defaults hide it) ---------- */
function setFogFar(on){
  try{
    if (typeof scene !== 'undefined' && scene && scene.fog && scene.fog.isFogExp2){
      var P = PRESETS[window.ARENA_PRESET];
      scene.fog.density = on ? ((P && P.fog) || 0.008) : FOG_PROC;
    }
  }catch(e){}
  try{
    if (typeof camera !== 'undefined' && camera){
      camera.far = on ? FAR_2K : FAR_PROC;
      camera.updateProjectionMatrix();
    }
  }catch(e){}
}

/* ---------- procedural-stage hiding (runs only once the 2K set is attached — no black gap) ---------- */
function isStageVisual(o){
  if (!o || o.isLight) return false;
  if (o.isGroup){
    // the stage Group is the only group holding the 11 x 1.1 x 4.2 stage deck
    var found = false;
    try{ o.traverse(function(c){
      if (c.isMesh && c.geometry && c.geometry.parameters &&
          c.geometry.parameters.width === 11 && c.geometry.parameters.height === 1.1 &&
          c.geometry.parameters.depth === 4.2) found = true;
    }); }catch(e){}
    return found;
  }
  if (!o.isMesh || !o.geometry || !o.geometry.parameters) return false;
  var p = o.geometry.parameters, t = o.geometry.type;
  if (t === 'BoxGeometry' && p.width === 15 && p.height === 0.4 && p.depth === 0.4) return true; // truss bars
  if (t === 'CylinderGeometry' && p.radiusTop === 0.18 && p.height === 0.5) return true;          // light cans
  if (t === 'CylinderGeometry' && p.radiusTop === 0.03 && p.height === 2.4) return true;          // hung-tron cables
  if (t === 'CylinderGeometry' && p.radiusTop === 0.16 && p.height === 0.55) return true;         // moving-light housings
  return false;
}
function hideProcedural(){
  pendingStageChildren.forEach(function(o){ try{ o.visible = false; }catch(e){} });
  if (pendingFloor){ try{ pendingFloor.visible = false; }catch(e){} }
  try{ if (window.__hungTron) window.__hungTron.visible = false; }catch(e){}
  try{ (window.__arenaMovingLights || []).forEach(function(m){ if (m.housing) m.housing.visible = false; }); }catch(e){}
}

/* ---------- preset attach ---------- */
function attachPreset(key){
  var P = PRESETS[key];
  if (!P) return;
  var token = ++attachToken;
  ensureTexmap(function(){
    if (token !== attachToken || window.ARENA_PRESET !== key) return;
    var group = new THREE.Group();
    group.name = 'BANNON_2K_' + key;
    group.position.y = -FLOOR_DROP;
    var pending = P.glbs.length, failed = 0;
    if (!pending){ finishAttach(key, group, token, 0); return; }
    P.glbs.forEach(function(stem){
      loadGLB(stem, function(scn){
        if (token !== attachToken) return;
        if (!scn){ failed++; }
        else{
          if (!scn.userData._bannon2kDressed){
            applyMaterials(scn, stem, P.accent);
            scn.userData._bannon2kDressed = true;
          }
          group.add(scn);
        }
        if (--pending === 0) finishAttach(key, group, token, failed);
      });
    });
  });
}
function finishAttach(key, group, token, failed){
  if (token !== attachToken || window.ARENA_PRESET !== key) return;
  if (failed > 0){
    try{ console.warn('[BANNON_ARENA_2K] ' + failed + ' GLB(s) failed for ' + key + ' — keeping procedural arena'); }catch(e){}
    setFogFar(false);
    return;
  }
  try{
    if (typeof arenaGroup !== 'undefined' && arenaGroup){
      hideProcedural();
      arenaGroup.add(group);
      currentKey = key; currentGroup = group;
      setFogFar(true);
      try{ console.log('%c[BANNON_ARENA_2K] ' + key + ' attached — ' + PRESETS[key].glbs.join(' + '), 'color:#ff7a1a'); }catch(e){}
    }
  }catch(e){ try{ console.warn('[BANNON_ARENA_2K] attach failed', e); }catch(_){} }
}

/* ---------- engine wraps (append-only: no engine code is edited) ---------- */
if (typeof window.buildArenaStage === 'function'){
  var _origStage = window.buildArenaStage;
  window.buildArenaStage = function(group, accentCol, cold){
    var before = 0;
    try{ before = group.children.length; }catch(e){}
    var r = _origStage.call(this, group, accentCol, cold);
    try{
      pendingStageChildren = [];
      for (var i = before; i < group.children.length; i++){
        if (isStageVisual(group.children[i])) pendingStageChildren.push(group.children[i]);
      }
    }catch(e){}
    return r;
  };
}
if (typeof window.buildArena === 'function'){
  var _origBuildArena = window.buildArena;
  window.buildArena = function(){
    var r = _origBuildArena.apply(this, arguments);
    try{
      pendingFloor = null;
      if (typeof arenaGroup !== 'undefined' && arenaGroup){
        arenaGroup.children.forEach(function(o){
          if (o.isMesh && o.geometry && o.geometry.type === 'PlaneGeometry' &&
              o.geometry.parameters && o.geometry.parameters.width === 26 &&
              o.geometry.parameters.height === 20){ pendingFloor = o; }
        });
      }
      var key = window.ARENA_PRESET;
      if (enabled && PRESETS[key]){ setFogFar(true); attachPreset(key); }
      else { setFogFar(false); currentKey = null; currentGroup = null; }
    }catch(e){ try{ console.warn('[BANNON_ARENA_2K] buildArena wrap', e); }catch(_){} }
    return r;
  };
}
if (typeof window.setArenaPreset === 'function'){
  var _origSetPreset = window.setArenaPreset;
  window.setArenaPreset = function(name){
    if (!enabled && PRESETS[name]) name = 'BUC';   // kill switch: 2K presets fall back to BUC
    return _origSetPreset.call(this, name);
  };
}

/* ---------- public API ---------- */
window.BANNON_ARENA_2K = {
  PRESETS: PRESETS,
  is2K: function(k){ return !!PRESETS[k || window.ARENA_PRESET]; },
  isEnabled: function(){ return enabled; },
  setEnabled: function(v){
    enabled = !!v;
    try{ window.localStorage.setItem('bannon_2k_arena', enabled ? '1' : '0'); }catch(e){}
    if (!enabled && PRESETS[window.ARENA_PRESET]){ try{ window.setArenaPreset('BUC'); }catch(e){} }
    else if (enabled && PRESETS[window.ARENA_PRESET]){ try{ window.setArenaPreset(window.ARENA_PRESET); }catch(e){} }
  },
  status: function(){
    var key = window.ARENA_PRESET, P = PRESETS[key];
    if (!P) return { preset:key, is2K:false, ready:false, enabled:enabled };
    var states = {};
    P.glbs.forEach(function(s){ states[s] = glbCache[s] ? glbCache[s].state : 'pending'; });
    var ready = P.glbs.every(function(s){ return glbCache[s] && glbCache[s].state === 'ready'; }) &&
      !!(currentGroup && currentKey === key);
    return { preset:key, is2K:true, ready:ready, enabled:enabled,
      attached:!!(currentGroup && currentKey === key), states:states, texmap:!!texmap };
  },
  getBowlTransform: function(){
    if (!currentGroup) return null;
    try{ currentGroup.updateMatrixWorld(true); return currentGroup.matrixWorld.clone(); }
    catch(e){ return null; }
  }
};
// Bowl-transform contract (PR #177 open item): the crowd brick adopts the
// bowl matrix from bowlObject / getBowlTransform(). Live getter — always
// the currently attached group (or null). The -90 deg rotation is NOT applied:
// the SmackDown bowl shot proved the 2K stage is at -Z at rotation 0.
Object.defineProperty(window.BANNON_ARENA_2K, 'bowlObject', { get: function(){ return currentGroup; } });
try{ console.log('%c[BANNON_ARENA_2K] live — RAW_2K / SMACKDOWN_2K / WRESTLEMANIA_2K / NXT_2K (WWE 2K19 geometry + textures)', 'color:#ff7a1a'); }catch(e){}
})();
