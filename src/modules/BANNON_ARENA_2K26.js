/* ===== AI-Studio module: BANNON_ARENA_2K26 ===== */
// BANNON_ARENA_2K26 — the real WWE 2K26 arenas as the game's arenas.
// (2026-11-23, arena wiring lane — Phase 2 of the arena build program,
// Mars's order: build arenas/ring/shows from the 2K26 pieces, replacing
// the Three.js arena.)
//
// WHAT: replaces the 18 Bannon presets' 2K19 GLB sets (registered by
// BANNON_ARENAS_2K26 / #218) with the real 2K26 arena GLBs from
// assets/models/2k26/arena/ (PR #499 + the 39 shells, once textured).
// The base brick (BANNON_ARENA_2K) does the attaching — this module only
// rewrites its PRESETS table (dir + glbs + texmapUrl per preset), so the
// attach / fog / far-plane / hide-procedural / bakeStatic / crowd-bowl
// machinery all keeps working unchanged. Show -> arena selection needs no
// new code: applyArenaKey -> setArenaPreset -> attachPreset reads
// PRESETS[key], so a show's arenaKey lands on the 2K26 set automatically.
//
// SETS (v1 — the #499 set; the 39 slot in under the same keys):
//   arena2k26 — the complete arena in ONE GLB: shell (seats, hallways,
//     railings, fences) + floor (ground, carpet, stage, ramp) + tron
//     (titantron) + truss + curtain + stage walls. 153,332 tris raw.
//   arena2k26_lod — the phone LOD: Blender decimate 0.30 on meshes >=1000
//     tris, small meshes untouched. 60,493 tris, 5.2 MB, bounds + all 110
//     mesh/node names identical to the raw (the fallback-material dressing
//     keys off those names).
//   NOT ATTACHED in v1 — they would double the #260 ring kit, which already
//   places real 2K26 ring + barricades, and the kit ring is skinned +
//   physics-driven while the 2K26 rings are static:
//     ring2k26_cloth / ring2k26_led (full static rings, 81k/76k tris),
//     barricade2k26 (full ringside barricade, 49k tris).
//   arstadium00029 + arfloor00062 (the #499 copies of the 2K19 RAW set)
//   are NOT combined with arena2k26 — that would triple the bowl. They stay
//   as the 2K19 sets under the base brick's RAW_2K etc.
//
// LOD: phones (coarse pointer OR touch + mobile UA — the same test as the
// crowd brick's quality tier) get arena2k26_lod; desktops get the raw
// arena2k26. Override: localStorage 'bannon_arena_2k26_lod' =
// 'high' | 'phone' | 'auto' (default auto). setLod() re-registers +
// re-attaches the current preset.
//
// MAPPING: all 18 presets get the ARENA set in v1 (one complete 2K26
// arena exists in hand). Per-preset variety comes from the 39 once
// textured (fleetcenter_new shells, lighting rigs, walls, headers) —
// each preset's entry in buildEntries() is the drop-in point (dir +
// glbs + texmapUrl, data only, no code change).
//   SANDLOT_2K + NETFED_2K were procedural in #218 (set:null — no 2K19
//   base). They get the 2K26 ARENA set too in v1 (a real arena beats a
//   procedural backyard/warehouse; their true .cak geometry —
//   gm_construct / JCW Lunacy — is queued and slots in per-preset).
//   THE_PIT_2K was canvas-only in #218; same treatment.
//
// MATERIALS: the 2K26 GLBs are untextured (single white material), so the
// base brick's PBR fallback dresses them (dark bowl metal/fabric + lit
// screens, keyed off mesh-name patterns — tron_*/hdr_*/curt_*/seat*).
// When the arcade side lands textures + a texmap, the preset's texmapUrl
// points at it and the base brick applies the real textures (no code
// change). #218's per-show reskin does not match the 2K26 mesh names, so
// v1 screens carry the Bannon-branded fallback in the show's tron colour
// (correct branding, not per-show art — the reskin extension is queued).
//
// KAYKIT: the dungeon props (bannon_kaykit.js _props — walls, pillars,
// torches, banners, barrels) are hidden while a 2K26 set is current and
// re-shown on procedural presets. The props root is named 'KAYKIT_PROPS'
// (kaykit file change, this PR) and exposed as BANNON_KAYKIT._propsRoot.
// The props arrive late (after the fighters settle + the crowd types
// load), so a 1s poll does the hiding — a one-shot hide would miss them.
// Also fixed in the kaykit file: K.init's 2K-crowd delegation now includes
// '2k-real' (the default mode since 2026-11-22) — before, the delegation
// only fired for mode '2k', so the default mode loaded KayKit members +
// dungeon props alongside the real 2K26 crowd.
//
// KILL SWITCH: BANNON_ARENA_2K26.setEnabled(false) (localStorage
// 'bannon_arena_2k26') restores the #218 2K19 mappings (saved on first
// apply) and re-attaches the current preset. Status:
// BANNON_ARENA_2K26.status().
window.BANNON_ARENA_2K26 = (function(){
'use strict';
if (window.__arena2k26Loaded) return window.BANNON_ARENA_2K26 || {};
window.__arena2k26Loaded = true;

var VERSION = '1.0.0-arena-2k26';
var DIR_2K26 = 'assets/models/2k26/arena/';
var LS_ENABLED = 'bannon_arena_2k26';
var LS_LOD = 'bannon_arena_2k26_lod';

/* The 18 Bannon presets (same keys as BANNON_ARENAS_2K26 / #218). tron +
   fog are copied from #218's ARENAS/SETS_2K19 tables so the screen glow +
   fog match the preset's venue family. tron (not accent) is the PRESETS
   entry colour — P.accent only drives the screen/fallback dressing, and
   #218's mapTo2K19 uses A.tron for the same reason. */
var PRESET_META = {
  BUC_2K:      { tron:0xffcf33, fog:0.008 },
  BANNON_2K:   { tron:0xff7a1a, fog:0.008 },
  AWE_2K:      { tron:0xffcc33, fog:0.006 },
  JPCW_2K:     { tron:0x33ccff, fog:0.008 },
  NWC_2K:      { tron:0x22ff88, fog:0.006 },
  LUCHA_2K:    { tron:0xffd24a, fog:0.006 },
  RISING_2K:   { tron:0xffffff, fog:0.010 },
  MAPLE_2K:    { tron:0x16a085, fog:0.010 },
  IRONDOJO_2K: { tron:0x8895a5, fog:0.010 },
  SANDLOT_2K:  { tron:0x8a6a2a, fog:0.008 },
  OCTAGON_2K:  { tron:0x11cfff, fog:0.006 },
  LEGACY_2K:   { tron:0xd9b84a, fog:0.010 },
  NETFED_2K:   { tron:0x2980f0, fog:0.008 },
  PROVING_2K:  { tron:0x9aa7a8, fog:0.010 },
  STICKUP_2K:  { tron:0xff2222, fog:0.006 },
  HOLLYWOOD_2K:{ tron:0xffe08a, fog:0.006 },
  SHINOBI_2K:  { tron:0x39ff14, fog:0.006 },
  THE_PIT_2K:  { tron:0xff5a1a, fog:0.006 }
};
var MY_KEYS = Object.keys(PRESET_META);

/* ---------- LOD: phone gets the decimated shell, desktop the raw one ---------- */
function isPhone(){
  /* Same device test as the crowd brick's quality tier (coarse pointer OR
     touch + mobile UA) — one definition of "phone" across the arena. */
  try{ if (window.matchMedia && window.matchMedia('(pointer: coarse)').matches) return true; }catch(e){}
  try{ if ((navigator.maxTouchPoints || 0) > 0 && /Android|iPhone|iPad|Mobile/i.test(navigator.userAgent || '')) return true; }catch(e){}
  return false;
}
var lod = 'auto';
try{ var _l = window.localStorage.getItem(LS_LOD); if (_l === 'high' || _l === 'phone' || _l === 'auto') lod = _l; }catch(e){}
function arenaStem(){
  if (lod === 'high') return 'arena2k26';
  if (lod === 'phone') return 'arena2k26_lod';
  return isPhone() ? 'arena2k26_lod' : 'arena2k26';
}

/* ---------- state ---------- */
var enabled = true;
try{ enabled = (window.localStorage.getItem(LS_ENABLED) !== '0'); }catch(e){}
var originals = null;   // #218's entries, saved on first apply (kill-switch restore)
var applied = false;
var propsWereHidden = false;

function base(){ return window.BANNON_ARENA_2K || null; }

function buildEntries(){
  /* THE drop-in point for the textured 39: per preset, glbs + texmapUrl.
     v1: every preset gets the single complete 2K26 arena. When a preset's
     own shells land, its entry gains them here (data only):
       BUC_2K: { glbs:['fleetcenter_new__bakedfile01', ...],
                 texmapUrl: DIR_2K26 + 'texmap.json', ... } */
  var stem = arenaStem();
  var out = {};
  MY_KEYS.forEach(function(k){
    var m = PRESET_META[k];
    var nm = k;
    try{ if (window.ARENA_PRESETS && window.ARENA_PRESETS[k] && window.ARENA_PRESETS[k].name) nm = window.ARENA_PRESETS[k].name; }catch(e){}
    out[k] = { label: nm + ' — 2K26', glbs:[stem], dir: DIR_2K26, texmapUrl: null, accent: m.tron, fog: m.fog };
  });
  return out;
}

function apply(){
  var B = base();
  if (!B || !B.PRESETS) return false;
  if (!B.PRESETS.BUC_2K) return false;   // #218 hasn't registered yet — retry later
  if (!originals){
    originals = {};
    MY_KEYS.forEach(function(k){ if (B.PRESETS[k]) originals[k] = JSON.parse(JSON.stringify(B.PRESETS[k])); });
  }
  if (!enabled) return true;   // disabled: leave #218's entries in place
  var entries = buildEntries();
  MY_KEYS.forEach(function(k){ B.PRESETS[k] = entries[k]; });
  applied = true;
  return true;
}

function restore(){
  var B = base();
  if (!B || !B.PRESETS || !originals) return false;
  MY_KEYS.forEach(function(k){ if (originals[k]) B.PRESETS[k] = JSON.parse(JSON.stringify(originals[k])); });
  applied = false;
  return true;
}

/* The base brick + #218 parse AFTER this module (they are tail bricks), so
   the first apply runs on a retry timer — same pattern as #218's
   mapTo2K19 late-retry. The buildArena/setArenaPreset wraps below
   re-apply idempotently, so a preset switch always sees the 2K26 sets. */
var _tries = 0;
(function armApply(){
  _tries++;
  try{ if (apply()) return; }catch(e){}
  if (_tries < 60) setTimeout(armApply, 500);
})();

/* ---------- KayKit dungeon props: hidden under 2K26 sets, shown on procedural ---------- */
function kaykitPropsRoot(){
  try{
    var K = window.BANNON_KAYKIT;
    if (K && K._propsRoot) return K._propsRoot;
    if (typeof arenaGroup !== 'undefined' && arenaGroup){
      var found = null;
      arenaGroup.traverse(function(o){ if (!found && o.name === 'KAYKIT_PROPS') found = o; });
      return found;
    }
  }catch(e){}
  return null;
}
function updateKaykitProps(){
  try{
    var key = window.ARENA_PRESET;
    var is2k26 = !!(applied && enabled && MY_KEYS.indexOf(key) !== -1);
    if (!is2k26 && !propsWereHidden) return;   // nothing to do (no traverse)
    var r = kaykitPropsRoot();
    if (!r) return;
    if (is2k26){ if (r.visible){ r.visible = false; propsWereHidden = true; } }
    else { if (!r.visible){ r.visible = true; propsWereHidden = false; } }
  }catch(e){}
}
/* The props arrive late (after the fighters settle + the crowd types load),
   so a 1s poll does the hiding — a one-shot hide would miss them. Cheap:
   updateKaykitProps returns before traversing unless a 2K26 preset is
   current or props were hidden. */
setInterval(updateKaykitProps, 1000);

/* ---------- engine wraps (append-only: no engine code is edited) ---------- */
try{
  if (typeof window.buildArena === 'function' && !window.buildArena.__arena2k26){
    var _origBuildArena = window.buildArena;
    var _wrappedBA = function(){
      var r = _origBuildArena.apply(this, arguments);
      try{ apply(); }catch(e){}
      try{ updateKaykitProps(); }catch(e){}
      return r;
    };
    _wrappedBA.__arena2k26 = true;
    for (var _k in _origBuildArena){ if (Object.prototype.hasOwnProperty.call(_origBuildArena, _k)) _wrappedBA[_k] = _origBuildArena[_k]; }
    window.buildArena = _wrappedBA;
  }
}catch(e){}
try{
  if (typeof window.setArenaPreset === 'function' && !window.setArenaPreset.__arena2k26){
    var _origSetPreset = window.setArenaPreset;
    var _wrappedSP = function(name){
      try{ apply(); }catch(e){}
      var r = _origSetPreset.call(this, name);
      try{ updateKaykitProps(); }catch(e){}
      return r;
    };
    _wrappedSP.__arena2k26 = true;
    for (var _k2 in _origSetPreset){ if (Object.prototype.hasOwnProperty.call(_origSetPreset, _k2)) _wrappedSP[_k2] = _origSetPreset[_k2]; }
    window.setArenaPreset = _wrappedSP;
  }
}catch(e){}

function reattach(){
  try{
    var key = window.ARENA_PRESET;
    if (key && window.setArenaPreset) window.setArenaPreset(key);
  }catch(e){}
}
function setEnabled(v){
  enabled = !!v;
  try{ window.localStorage.setItem(LS_ENABLED, enabled ? '1' : '0'); }catch(e){}
  try{ if (enabled) apply(); else restore(); }catch(e){}
  reattach();
  return enabled;
}
function setLod(v){
  if (v !== 'high' && v !== 'phone' && v !== 'auto') return lod;
  lod = v;
  try{ window.localStorage.setItem(LS_LOD, lod); }catch(e){}
  try{ apply(); }catch(e){}
  reattach();
  return lod;
}
function status(){
  var B = base();
  var key = null; try{ key = window.ARENA_PRESET; }catch(e){}
  var cur = null;
  try{ if (B && B.PRESETS && key) cur = B.PRESETS[key] || null; }catch(e){}
  var pkh = false;
  try{ var r = kaykitPropsRoot(); pkh = !!(r && r.visible === false); }catch(e){}
  return { version: VERSION, enabled: enabled, lod: lod, isPhone: isPhone(),
    stem: arenaStem(), applied: applied, current: key,
    currentIs2K26: !!(cur && cur.dir === DIR_2K26),
    currentGlbs: cur ? (cur.glbs || []) : [],
    kaykitPropsHidden: pkh,
    presets: MY_KEYS.slice() };
}

try{
  if (window.MANIFESTO) window.MANIFESTO.register({ key:'arena.2k26', kind:'gameplay',
    summary:'the 18 Bannon arenas render on the real WWE 2K26 arena GLBs (assets/models/2k26/arena/) with a phone LOD; the #260 ring kit + #317 arena systems keep working; KayKit dungeon props are hidden under 2K26 sets',
    call:'window.BANNON_ARENA_2K26' });
}catch(e){}
try{ console.log('%c[BANNON_ARENA_2K26] live v' + VERSION + ' — 18 Bannon arenas on real 2K26 geometry (' + arenaStem() + ', LOD ' + lod + ')', 'color:#ff7a1a'); }catch(e){}

return { VERSION: VERSION, DIR_2K26: DIR_2K26, PRESET_META: PRESET_META,
  isPhone: isPhone, arenaStem: arenaStem, apply: apply, restore: restore,
  setEnabled: setEnabled, setLod: setLod, status: status,
  isEnabled: function(){ return enabled; }, getLod: function(){ return lod; } };
})();
