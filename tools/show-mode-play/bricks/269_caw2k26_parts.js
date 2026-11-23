// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 269 of 274, 7593 chars, sha256 d435efae16bffa4f…
// DO NOT EDIT the body below; the harness loads it as-is.

/* BANNON_CAW2K26_PARTS v1.0.0 — runtime catalog over the decoded WWE 2K26 Create-A-Superstar
   parts (PR #224: 14,440 parts across 54 categories, decoded from the CAS jtables).
   The engine cannot fetch TypeScript, so this brick reads the generated runtime JSON
   assets/creation/wwe2k26-caw-parts.json (built by tools/decrypted-wiring/build_parts_json.py
   from #224's TS + #210's category table, applying #224's own itemId/display scheme).
   Call ensure() first; getters return null/[] until loaded. A missing file is a clean
   false, never a throw.

   NAMES: the jtables carry NO part names (ID-only, except 16 CASTextures slot names).
   Display falls back to "<Label> #<partId|recN>" until the SDB name pass resolves real
   names via the f13 hash. This brick defines the name interface and consumes it two ways:
   (1) registerNames(map) — a {f13hash: name} map (or {itemId: name}) registered at
   runtime by any loader; (2) assets/creation/wwe2k26-caw-part-names.json — the name-pass
   lane's output file, fetched best-effort (404 tolerated) at ensure() time. itemIds are
   STABLE and do not change when names land. This brick does NOT do the name join itself.

   PEER HOOK: when the 2K26 creation brick (PR #210) is present, this API attaches as
   window.BANNON_2K26_CREATION.parts (additive property — it does NOT touch
   window.BANNON_2K26_CREATION_EXT, which belongs to PR #174's creation extension).

   Kill switch: window.BANNON_CAW2K26_PARTS_ENABLED = false (brick loads but stays inert). */
window.BANNON_CAW2K26_PARTS = (function(){
  'use strict';
  var VERSION = '1.0.0';
  function enabled(){ return window.BANNON_CAW2K26_PARTS_ENABLED !== false; }

  var PATHS = {
    PARTS: 'assets/creation/wwe2k26-caw-parts.json',
    NAMES: 'assets/creation/wwe2k26-caw-part-names.json',
    CATALOG: 'assets/creation/wwe2k26-caw-catalog.json'
  };

  var data = null;            /* the parts JSON { _meta, parts[] } */
  var byItemId = null;        /* itemId -> part */
  var byHash = null;          /* f13 hash (lowercase hex) -> part */
  var byCategory = null;      /* category id -> part[] */
  var namesByHash = {};       /* f13 hash -> real name (name-pass interface) */
  var namesByItemId = {};     /* itemId -> real name */
  var namesLoaded = false;    /* true once the names file was attempted (hit or 404) */
  var catalog = null;         /* PR #210 catalog (section/view/target per category), best-effort */
  var loadPromise = null;

  function fetchJson(url){
    if(typeof fetch !== 'function') return Promise.resolve(null);
    return fetch(url).then(function(r){ if(!r || !r.ok) return null; return r.json(); })
      .catch(function(){ return null; });
  }
  function isHashKey(k){ return typeof k === 'string' && /^[0-9a-f]{16}$/i.test(k); }

  function index(){
    byItemId = {}; byHash = {}; byCategory = {};
    var parts = data.parts || [];
    for(var i = 0; i < parts.length; i++){
      var p = parts[i];
      if(p.itemId) byItemId[p.itemId] = p;
      if(p.hash) byHash[String(p.hash).toLowerCase()] = p;
      if(p.category){
        if(!byCategory[p.category]) byCategory[p.category] = [];
        byCategory[p.category].push(p);
      }
    }
  }

  /* Load the parts JSON (+ names file + catalog, best-effort). Returns Promise<boolean>. */
  function ensure(){
    if(!enabled()) return Promise.resolve(false);
    if(data) return Promise.resolve(true);
    if(loadPromise) return loadPromise;
    loadPromise = fetchJson(PATHS.PARTS).then(function(json){
      if(!json || !json.parts){ loadPromise = null; return false; }
      data = json;
      index();
      attachPeer();
      return Promise.all([
        fetchJson(PATHS.NAMES).then(function(n){
          namesLoaded = true;
          if(n) registerNames(n.names || n);
        }),
        fetchJson(PATHS.CATALOG).then(function(c){ if(c) catalog = c; })
      ]).then(function(){ return true; });
    });
    return loadPromise;
  }

  /* Attach to the creation brick when present (additive; safe to call twice). */
  function attachPeer(){
    try{
      if(window.BANNON_2K26_CREATION && !window.BANNON_2K26_CREATION.parts){
        window.BANNON_2K26_CREATION.parts = api;
      }
    }catch(e){}
  }

  /* Register real part names: {f13hash: name} and/or {itemId: name}. */
  function registerNames(map){
    if(!map) return 0;
    var n = 0;
    for(var k in map){
      if(!Object.prototype.hasOwnProperty.call(map, k)) continue;
      if(isHashKey(k)) namesByHash[k.toLowerCase()] = map[k];
      else namesByItemId[k] = map[k];
      n++;
    }
    return n;
  }

  /* Display name: registered real name wins, else the part's own name (fallback display). */
  function displayName(part){
    if(!part) return null;
    if(part.hash && namesByHash[String(part.hash).toLowerCase()]) return namesByHash[String(part.hash).toLowerCase()];
    if(part.itemId && namesByItemId[part.itemId]) return namesByItemId[part.itemId];
    return part.name || null;
  }

  function categories(){
    if(!data) return [];
    var counts = (data._meta && data._meta.counts_by_category) || {};
    return Object.keys(counts).sort().map(function(id){
      return { id: id, count: counts[id] };
    });
  }
  function partsByCategory(cat){
    if(!byCategory || !byCategory[cat]) return [];
    return byCategory[cat].slice();
  }
  function partByItemId(itemId){ return (byItemId && byItemId[itemId]) || null; }
  function partByHash(hash){
    if(!hash) return null;
    return (byHash && byHash[String(hash).toLowerCase()]) || null;
  }
  /* Substring search over itemId + display name, capped at 200 hits. */
  function search(q){
    if(!data || !q) return [];
    var needle = String(q).toLowerCase();
    var out = [];
    var parts = data.parts || [];
    for(var i = 0; i < parts.length && out.length < 200; i++){
      var p = parts[i];
      var hay = ((p.itemId || '') + ' ' + (displayName(p) || '')).toLowerCase();
      if(hay.indexOf(needle) !== -1) out.push(p);
    }
    return out;
  }
  /* Category placement from PR #210's catalog (section/view/target), or null. */
  function categoryPlacement(cat){
    if(!catalog || !catalog.jtables) return null;
    for(var i = 0; i < catalog.jtables.length; i++){
      if(catalog.jtables[i].category === cat) return catalog.jtables[i];
    }
    return null;
  }

  function status(){
    return {
      version: VERSION, enabled: enabled(),
      loaded: !!data, namesAttempted: namesLoaded, catalogLoaded: !!catalog,
      totalParts: data ? (data.parts || []).length : 0,
      categories: data ? Object.keys((data._meta && data._meta.counts_by_category) || {}).length : 0,
      namesRegistered: Object.keys(namesByHash).length + Object.keys(namesByItemId).length,
      creationBrick: !!(typeof window !== 'undefined' && window.BANNON_2K26_CREATION),
      peerAttached: !!(typeof window !== 'undefined' && window.BANNON_2K26_CREATION && window.BANNON_2K26_CREATION.parts)
    };
  }

  var api = {
    VERSION: VERSION, enabled: enabled, PATHS: PATHS,
    ensure: ensure, attachPeer: attachPeer,
    registerNames: registerNames, displayName: displayName,
    categories: categories, partsByCategory: partsByCategory,
    partByItemId: partByItemId, partByHash: partByHash,
    search: search, categoryPlacement: categoryPlacement,
    status: status
  };
  attachPeer();
  try{ if(window.console && window.console.log) console.log('%c[BANNON_CAW2K26_PARTS] v' + VERSION + ' — 2K26 CAS parts (lazy; BANNON_CAW2K26_PARTS.ensure())', 'color:#ffd23f'); }catch(e){}
  return api;
})();
// === BANNON_CAW2K26_PARTS — END ===
