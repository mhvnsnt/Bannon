#!/usr/bin/env python3
"""Generate tools/shows/BANNON_BOOK_SHOWS.html from
data/bannon_book_shows.json — the brick embeds the JSON data verbatim,
so the two cannot drift (the harness re-checks independently).

Usage: python3 build_brick.py
  Reads build/data/bannon_book_shows.json (repo-relative: data/...),
  writes build/tools/shows/BANNON_BOOK_SHOWS.html.
"""
import json
from pathlib import Path

# repo root: in the repo the script is tools/shows/build_brick.py (two
# levels up); in the lane workdir it is build/tools/shows/build_brick.py
# (three levels up). Pick the ancestor that holds data/bannon_book_shows.json.
_SCRIPT = Path(__file__).resolve()
WORKDIR = None
for _cand in (_SCRIPT.parent.parent, _SCRIPT.parent.parent.parent):
    if (_cand / "data" / "bannon_book_shows.json").exists():
        WORKDIR = _cand
        break
assert WORKDIR is not None, "data/bannon_book_shows.json not found above " + str(_SCRIPT)
DATA = WORKDIR / "data" / "bannon_book_shows.json"
OUT = WORKDIR / "tools" / "shows" / "BANNON_BOOK_SHOWS.html"

data = json.loads(DATA.read_text())
payload = {"version": data["version"], "shows": data["shows"],
           "promotions": data["promotions"]}
DATA_JS = json.dumps(payload, indent=2, sort_keys=True)

TEMPLATE = r"""<!-- ============================================================================================
     BANNON_BOOK_SHOWS — a finished arena + show for EVERY show in the books
     ─────────────────────────────────────────────────────────────────────────
     The 7 weekly shows of the Off the Top Rope universe (Book 5), each with
     its finished arena: arena preset + ring branding (apron art, tron art,
     barricade strip, ropes/covers/mat/LED in the show's colours) + crowd
     layout + lighting + stage + ramp. One call applies the whole package:
     BANNON_BOOK_SHOWS.applyShow('bannon_nwc').

     THIS BRICK IS GENERATED from data/bannon_book_shows.json by
     tools/shows/build_brick.py — edit the JSON, regenerate, never edit
     the embedded data by hand. The harness (tools/harness/
     book_shows_truth.cjs) asserts the embedded data == the JSON.

     BUILT ON (loads after all of these; degrades gracefully if any is
     absent — each subsystem is skipped with a console warning, never a
     throw):
       - BANNON_SHOWS (PR #214): the 7 shows' names/colours/cards.
         The live shows table wins for name + colours when it exists.
       - ARENA_PRESETS / BANNON_ARENAS_2K26 (PR #218/#266): the arena
         preset per show (2K19 set, venue, mood, ramp/barricade).
       - BANNON_RING_ASSEMBLY (PR #312): ring branding + _CM colours.
         setShow() does the apron/tron/strip/ropes/covers/mat/LED.
       - BANNON_CROWD_2K: per-show crowd defs (bowl + scale) are
         REGISTERED into CROWD_DEFS here and applied via setDef().
         The def is also written to window.BANNON_ARENA_2K.def, the
         hook the crowd brick's detectDef() reads — so the show's
         crowd survives every later arena build.
       - BANNON_ARENA_SYSTEMS (PR #317): the ceiling rig, fixtures
         and seating. This brick does NOT touch its geometry or its
         retune — it only COLOURS the lights per show (spot, moving
         spots, crowd fill, ambient). If it is absent, the colour
         pass still runs on the engine's own lights.

     RESOLUTION (same order as the ring assembly brick):
       explicit show (applyShow) → explicit promotion (applyPromotion)
       → the shows brick's active show → Monday Night NWC.
     A promotion's colours apply when no show is active (exhibition in
     that promotion's arena): AWE gold #ffcc33, JPCW cyan, NWC green.
     applyShow('none') restores the real 2K textures + the stock crowd
     def + the stock light colours.

     The real 2K textures are NEVER hand-edited: branding is a canvas
     texture swapped onto the real mesh at runtime (PR #312), and
     'none' restores them untouched. Bannon show branding from the
     books, NEVER fake WWE 2K labels.
     Kill switch: BANNON_BOOK_SHOWS.setEnabled(false)
     (localStorage 'bannon_book_shows_enabled').
     ============================================================================================ -->
<script>
(function(){
'use strict';

/* ── 0. The data: the 7 finished show arenas ────────────────────────
   GENERATED from data/bannon_book_shows.json — do not hand-edit. */
var DATA = @@DATA@@;
var BOOK_SHOWS = DATA.shows;
var PROMOTIONS = DATA.promotions;

/* ── 1. State ─────────────────────────────────────────────────────── */
var LS_SHOW = 'bannon_book_show';
var LS_PROMO = 'bannon_book_promotion';
var LS_ENABLED = 'bannon_book_shows_enabled';
var showId = 'auto';   /* 'auto' | a show id | 'none' */
var promoKey = null;   /* an arena preset key, e.g. 'AWE_2K' */
var enabled = true;
var appliedShow = null;   /* the show id last fully applied */
var appliedKind = null;   /* 'show' | 'promotion' | 'none' */
var lastCounts = null;
try {
  var ss = localStorage.getItem(LS_SHOW);
  if (ss) showId = ss;
  var pp = localStorage.getItem(LS_PROMO);
  if (pp) promoKey = pp;
  enabled = (localStorage.getItem(LS_ENABLED) !== '0');
} catch (e) {}

/* ── helpers ──────────────────────────────────────────────────────── */
function clone(o){ return JSON.parse(JSON.stringify(o)); }
function hexInt(h){ return parseInt(String(h).replace('#', ''), 16); }
function hexStr(n){ return '#' + (n >>> 0).toString(16).padStart(6, '0'); }
function parseHex(h){
  var s = String(h).replace('#', '');
  if (s.length === 3) s = s[0] + s[0] + s[1] + s[1] + s[2] + s[2];
  var n = parseInt(s, 16);
  return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
}
function shade(hex, amt){
  var c = parseHex(hex);
  function f(v){ return Math.max(0, Math.min(255, Math.round(v * (1 + amt)))); }
  return 'rgb(' + f(c[0]) + ',' + f(c[1]) + ',' + f(c[2]) + ')';
}
function showById(id){
  for (var i = 0; i < BOOK_SHOWS.length; i++) if (BOOK_SHOWS[i].id === id) return BOOK_SHOWS[i];
  return null;
}
/* the live shows brick wins for name + colours when it exists (same
   rule as the ring assembly brick) — the book data here is the
   fallback, and the harness checks the two agree */
function liveShowName(id){
  try {
    var S = window.BANNON_SHOWS;
    if (S && Array.isArray(S.SHOWS)){
      for (var i = 0; i < S.SHOWS.length; i++) if (S.SHOWS[i].id === id) return S.SHOWS[i];
    }
  } catch (e) {}
  return null;
}
function activeShowId(){
  try {
    var a = window.localStorage.getItem('bannon_create_show_2k26_active');
    if (a && showById(a)) return a;
  } catch (e) {}
  return 'bannon_nwc';
}
function resolveShowId(){
  if (showId === 'none') return 'none';
  if (showId && showId !== 'auto') return showById(showId) ? showId : 'bannon_nwc';
  if (promoKey) return null;   /* promotion mode: no show */
  return activeShowId();
}

/* ── 2. Crowd defs ──────────────────────────────────────────────────
   The crowd brick's CROWD_DEFS has 4 defs (RAW / SMACKDOWN /
   WRESTLEMANIA / GENERIC_2K). Each book show gets its own def — the
   bowl of its arena's 2K19 set at that set's scale — registered into
   the live defs object (exposed as BANNON_CROWD_2K._debug.defs) and
   applied with setDef(). The def id is ALSO written to
   window.BANNON_ARENA_2K.def, which the crowd brick's detectDef()
   reads on every arena build — without that, onArenaBuilt() would
   reset the def to RAW on the next build. */
function crowdDefs(){
  var out = {};
  BOOK_SHOWS.forEach(function(s){
    out[s.crowd.def] = { bowl: s.crowd.bowl, bowlScale: s.crowd.bowlScale,
      palette: s.crowd.palette, signSet: s.crowd.signSet };
  });
  return out;
}
function registerCrowdDefs(){
  var n = 0;
  try {
    var C = window.BANNON_CROWD_2K;
    if (!C || !C._debug || !C._debug.defs) return 0;
    var defs = crowdDefs();
    Object.keys(defs).forEach(function(k){
      if (!C._debug.defs[k]){ C._debug.defs[k] = defs[k]; n++; }
    });
  } catch (e) {}
  return n;
}
function applyCrowdDef(defId){
  var ok = false;
  try {
    var C = window.BANNON_CROWD_2K;
    if (!C) return false;
    registerCrowdDefs();
    /* the detectDef hook: the crowd brick reads A.def first */
    try {
      var A = window.BANNON_ARENA_2K;
      if (A){
        if (defId) A.def = defId;
        else delete A.def;
      }
    } catch (e) {}
    if (defId && C._debug && C._debug.defs && C._debug.defs[defId]){
      if (typeof C.setDef === 'function') C.setDef(defId);
      ok = true;
    } else if (!defId && typeof C.setDef === 'function'){
      /* 'none': back to the crowd brick's own fallback */
      C.setDef('RAW');
      ok = true;
    }
  } catch (e) {}
  return ok;
}
/* the base crowd def for an arena set (promotion / exhibition mode):
   the same bowls the crowd brick's own defs use */
function baseDefForSet(set){
  if (set === 'WM') return 'WRESTLEMANIA';
  if (set === 'SD') return 'SMACKDOWN';
  return 'RAW';
}

/* ── 3. Lighting colour pass ────────────────────────────────────────
   Colours ONLY — the arena-systems brick owns the rig geometry, the
   fixture aims and the retune (positions / angles / intensities).
   This pass finds the same lights by the same type+position rules
   (the arena-systems originals, __arenaSysOrig, are honoured so a
   retuned spot at y=10.5 is still recognised as the overhead spot)
   and tints their COLOUR per show. Originals are saved under this
   brick's own userData key, never the arena-systems key. */
function arenaGroup(){
  try {
    if (typeof arenaGroup !== 'undefined' && arenaGroup) return arenaGroup;
    return window.arenaGroup || null;
  } catch (e) { return null; }
}
function saveOrig(o, key, value){
  if (!o.userData) o.userData = {};
  if (o.userData[key] === undefined) o.userData[key] = value;
}
function origOf(o){
  return (o.userData && o.userData.__arenaSysOrig) || null;
}
function applyLighting(lighting){
  var counts = { spot: 0, moving: 0, crowdFill: 0, ambient: 0 };
  var ag = arenaGroup();
  if (!ag || !lighting) return counts;
  var spotHex = hexInt(lighting.spot || '#ffffff');
  var washHex = hexInt(lighting.wash || '#ffffff');
  var ambHex = hexInt(lighting.ambient || '#111111');
  var movingHex = (lighting.moving || []).map(hexInt);
  try {
    ag.traverse(function(o){
      if (!o.isLight) return;
      var orig = origOf(o);
      var py = orig ? orig.py : o.position.y;
      var pz = orig ? orig.pz : o.position.z;
      /* overhead spot: above y=12 before any retune */
      if (o.isSpotLight && py > 12){
        saveOrig(o, '__bookShowsColor', o.color ? o.color.getHex() : 0xffffff);
        saveOrig(o, '__bookShowsIntensity', o.intensity);
        if (o.color) o.color.setHex(spotHex);
        if (typeof lighting.spotIntensity === 'number') o.intensity = lighting.spotIntensity;
        if (o.userData.__perfBaseInt !== undefined) o.userData.__perfBaseInt = o.intensity;
        counts.spot++;
      }
      /* crowd fill: the PointLight behind the stage */
      else if (o.isPointLight && pz < -8 && py < 6){
        saveOrig(o, '__bookShowsColor', o.color ? o.color.getHex() : 0xffffff);
        saveOrig(o, '__bookShowsIntensity', o.intensity);
        if (o.color) o.color.setHex(washHex);
        if (typeof lighting.crowdFill === 'number') o.intensity = lighting.crowdFill;
        if (o.userData.__perfBaseInt !== undefined) o.userData.__perfBaseInt = o.intensity;
        counts.crowdFill++;
      }
    });
  } catch (e) {}
  /* moving spots: colour each head from the show's moving list */
  try {
    var ML = window.__arenaMovingLights || [];
    for (var i = 0; i < ML.length; i++){
      var m = ML[i];
      if (!m || !m.light || !m.light.color || !movingHex.length) continue;
      saveOrig(m.light, '__bookShowsColor', m.light.color.getHex());
      m.light.color.setHex(movingHex[i % movingHex.length]);
      counts.moving++;
    }
  } catch (e) {}
  /* ambient: tint the colour (intensity stays the mood system's) */
  try {
    var amb = window.__arenaAmbient;
    if (amb && amb.color){
      saveOrig(amb, '__bookShowsColor', amb.color.getHex());
      amb.color.setHex(ambHex);
      counts.ambient++;
    }
  } catch (e) {}
  return counts;
}
function restoreLighting(){
  var ag = arenaGroup();
  if (ag){
    try {
      ag.traverse(function(o){
        if (!o.isLight || !o.userData) return;
        if (o.userData.__bookShowsColor !== undefined && o.color)
          o.color.setHex(o.userData.__bookShowsColor);
        if (o.userData.__bookShowsIntensity !== undefined){
          o.intensity = o.userData.__bookShowsIntensity;
          if (o.userData.__perfBaseInt !== undefined)
            o.userData.__perfBaseInt = o.userData.__bookShowsIntensity;
        }
      });
    } catch (e) {}
  }
  try {
    var ML = window.__arenaMovingLights || [];
    ML.forEach(function(m){
      if (m && m.light && m.light.userData &&
          m.light.userData.__bookShowsColor !== undefined && m.light.color)
        m.light.color.setHex(m.light.userData.__bookShowsColor);
    });
  } catch (e) {}
  try {
    var amb = window.__arenaAmbient;
    if (amb && amb.userData && amb.userData.__bookShowsColor !== undefined && amb.color)
      amb.color.setHex(amb.userData.__bookShowsColor);
  } catch (e) {}
}

/* ── 4. Apply a show / a promotion ────────────────────────────────── */
function applyShowPackage(s){
  var counts = { arena: 0, ring: 0, apron: 0, crowd: 0, lighting: null };
  /* arena preset — triggers buildArena, which re-runs this brick's
     buildArena wrap (re-applies crowd + lighting, idempotent) */
  try {
    if (typeof window.setArenaPreset === 'function' &&
        window.ARENA_PRESETS && window.ARENA_PRESETS[s.arena.arenaKey]){
      window.setArenaPreset(s.arena.arenaKey);
      counts.arena = 1;
    }
  } catch (e) {}
  /* ring branding + colours (PR #312 does the work) */
  try {
    var RA = window.BANNON_RING_ASSEMBLY;
    if (RA && typeof RA.setShow === 'function'){
      if (RA.setShow(s.id)) counts.ring = 1;
    }
  } catch (e) {}
  /* apron + posts variant (the 2K brick; the assembly brick's wrap
     re-brands after every setter) */
  try {
    var R2 = window.BANNON_RING_2K;
    if (R2 && typeof R2.setApron === 'function'){
      R2.setApron(s.ring.apron);
      counts.apron = 1;
    }
    if (R2 && typeof R2.setPosts === 'function') R2.setPosts(s.ring.posts || 'led');
  } catch (e) {}
  /* crowd layout */
  try {
    if (applyCrowdDef(s.crowd.def)) counts.crowd = 1;
  } catch (e) {}
  /* lighting colours */
  try { counts.lighting = applyLighting(s.lighting); } catch (e) {}
  return counts;
}
function applyPromotionPackage(key, p){
  var counts = { arena: 0, ring: 0, apron: 0, crowd: 0, lighting: null };
  var preset = null;
  try { preset = (window.ARENA_PRESETS || {})[key]; } catch (e) {}
  try {
    if (preset && typeof window.setArenaPreset === 'function'){
      window.setArenaPreset(key);
      counts.arena = 1;
    }
  } catch (e) {}
  try {
    var RA = window.BANNON_RING_ASSEMBLY;
    if (RA && typeof RA.setPromotion === 'function'){
      if (RA.setPromotion(key)) counts.ring = 1;
    }
  } catch (e) {}
  /* exhibition crowd: the base def for the arena's set */
  try {
    var set = (preset && preset._bannon && preset._bannon.set2k19) || null;
    if (applyCrowdDef(baseDefForSet(set))) counts.crowd = 1;
  } catch (e) {}
  /* exhibition lighting: the promotion's colours, ambient darkened to 8% */
  try {
    var amb = '#111111';
    try {
      var c = parseHex(p.color1);
      amb = '#' + c.map(function(v){
        return ('0' + Math.round(v * 0.08).toString(16)).slice(-2);
      }).join('');
    } catch (e2) {}
    counts.lighting = applyLighting({ spot: '#ffffff', spotIntensity: 1.0,
      wash: p.color1, moving: [p.color1], ambient: amb, crowdFill: 0.12 });
  } catch (e) {}
  return counts;
}
function apply(){
  if (!enabled) return false;
  var id = resolveShowId();
  if (id === 'none'){
    try {
      var RA = window.BANNON_RING_ASSEMBLY;
      if (RA && typeof RA.setShow === 'function') RA.setShow('none');
    } catch (e) {}
    try { applyCrowdDef(null); } catch (e) {}
    try { restoreLighting(); } catch (e) {}
    appliedShow = null;
    appliedKind = 'none';
    lastCounts = null;
    return true;
  }
  if (id){
    var s = showById(id);
    if (!s) return false;
    lastCounts = applyShowPackage(s);
    appliedShow = id;
    appliedKind = 'show';
    return true;
  }
  /* promotion mode */
  var p = promoKey ? PROMOTIONS[promoKey.replace(/_2K$/, '')] : null;
  if (p){
    lastCounts = applyPromotionPackage(promoKey, p);
    appliedShow = null;
    appliedKind = 'promotion';
    return true;
  }
  return false;
}

function applyShow(id){
  if (id === null || id === undefined) id = 'auto';
  if (id !== 'auto' && id !== 'none' && !showById(id)){
    try { console.warn('[BOOK_SHOWS] unknown show: ' + id); } catch (e) {}
    return false;
  }
  showId = id;
  if (id !== 'auto') promoKey = null;
  try {
    localStorage.setItem(LS_SHOW, id);
    if (id !== 'auto') localStorage.removeItem(LS_PROMO);
  } catch (e) {}
  try { apply(); } catch (e) {}
  return true;
}
function applyPromotion(key){
  if (key === null || key === undefined) key = null;
  var brand = key ? key.replace(/_2K$/, '') : null;
  if (key !== null && !PROMOTIONS[brand]){
    try { console.warn('[BOOK_SHOWS] unknown promotion: ' + key); } catch (e) {}
    return false;
  }
  promoKey = key;
  showId = 'auto';
  try {
    if (key) localStorage.setItem(LS_PROMO, key);
    else localStorage.removeItem(LS_PROMO);
    localStorage.setItem(LS_SHOW, 'auto');
  } catch (e) {}
  try { apply(); } catch (e) {}
  return true;
}

/* ── 5. Wiring ────────────────────────────────────────────────────── */
/* buildArena, outermost wrap — this brick loads LAST, so its wrap is
   outermost by construction (the harness checks the order in the
   engine files). Every arena build re-applies the show's crowd def
   (the crowd brick's onArenaBuilt resets it) + lighting colours. */
var _buildArena = (typeof buildArena === 'function') ? buildArena : null;
if (typeof window !== 'undefined'){
  window.buildArena = function(){
    var r = _buildArena ? _buildArena.apply(this, arguments) : undefined;
    try { apply(); } catch (e) {
      if (window.console) console.warn('[BOOK_SHOWS] buildArena wrap:', e);
    }
    return r;
  };
}
/* first-load fallback: the arena may not be built yet when this brick
   loads — retry briefly until apply() lands, then stop. Self-clearing. */
var _retryN = 0, _retryTimer = null;
function retryApply(){
  if (apply()){
    if (_retryTimer){ clearInterval(_retryTimer); _retryTimer = null; }
    return;
  }
  if (++_retryN > 20 && _retryTimer){ clearInterval(_retryTimer); _retryTimer = null; }
}
try { _retryTimer = setInterval(retryApply, 500); } catch (e) {}

/* ── 6. Public API + init ─────────────────────────────────────────── */
function status(){
  var ctx = null;
  try {
    var RA = window.BANNON_RING_ASSEMBLY;
    if (RA && typeof RA.resolveContext === 'function') ctx = RA.resolveContext();
  } catch (e) {}
  var crowd = null;
  try {
    var C = window.BANNON_CROWD_2K;
    if (C && typeof C.status === 'function') crowd = C.status().def;
  } catch (e) {}
  return { enabled: enabled, show: showId, promotion: promoKey,
    appliedShow: appliedShow, appliedKind: appliedKind,
    activeShow: resolveShowId(), context: ctx, crowdDef: crowd,
    counts: lastCounts,
    shows: BOOK_SHOWS.map(function(s){ return s.id; }),
    arenas: BOOK_SHOWS.map(function(s){ return s.arena.arenaKey; }) };
}
function setEnabled(v){
  enabled = !!v;
  try { localStorage.setItem(LS_ENABLED, enabled ? '1' : '0'); } catch (e) {}
  if (!enabled){
    try { restoreLighting(); } catch (e) {}
    try { applyCrowdDef(null); } catch (e) {}
  } else {
    try { apply(); } catch (e) {}
  }
  return enabled;
}

if (typeof window !== 'undefined'){
  window.BANNON_BOOK_SHOWS = {
    applyShow: applyShow, applyPromotion: applyPromotion, apply: apply,
    setEnabled: setEnabled, isEnabled: function(){ return enabled; },
    list: function(){ return clone(BOOK_SHOWS); },
    get: function(id){ var s = showById(id); return s ? clone(s) : null; },
    promotions: function(){ return clone(PROMOTIONS); },
    crowdDefs: crowdDefs, registerCrowdDefs: registerCrowdDefs,
    applyLighting: applyLighting, restoreLighting: restoreLighting,
    resolveShowId: resolveShowId, status: status,
    BOOK_SHOWS: BOOK_SHOWS, PROMOTIONS: PROMOTIONS, version: DATA.version
  };
  try {
    if (window.MANIFESTO) window.MANIFESTO.register({ key: 'shows.book', kind: 'gameplay',
      summary: 'a finished arena + show for every show in the books (7 weekly shows: arena preset + ring branding + crowd layout + lighting + stage + ramp, one call per show; promotion colours when no show is active)',
      call: 'window.BANNON_BOOK_SHOWS' });
  } catch (e) {}
  try { console.log('%c[BANNON_BOOK_SHOWS] live — 7 finished show arenas (BANNON_BOOK_SHOWS.applyShow / applyPromotion)', 'color:#ffcf33'); } catch (e) {}
}
})();
</script>
"""

brick = TEMPLATE.replace("@@DATA@@", DATA_JS)
OUT.parent.mkdir(parents=True, exist_ok=True)
OUT.write_text(brick)
print(f"wrote {OUT} ({len(brick)} bytes, data {len(DATA_JS)} bytes)")
