// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 256 of 274, 50429 chars, sha256 96694215653063e6…
// DO NOT EDIT the body below; the harness loads it as-is.

(function(){
'use strict';
if (typeof THREE === 'undefined'){ try{ console.warn('[BANNON_CREATE_SHOW_2K26] THREE missing — brick inert'); }catch(e){} return; }

/* ---------- K2 look (same tokens as src/components/wwe2k/k2Theme.ts, PR #170) ---------- */
var K2 = { red:'#e31837', redDark:'#a8122a', redGlow:'rgba(227,24,55,0.55)',
  bg:'linear-gradient(180deg,#14141f 0%,#0a0a0f 55%,#050508 100%)',
  panel:'#14141d', panelDark:'#0d0d14', border:'rgba(255,255,255,0.08)',
  borderStrong:'rgba(255,255,255,0.12)', row:'#16161f', rowHover:'#1e1e2b',
  text:'#f5f5f7', muted:'#9a9aa8', faint:'#6b6b78',
  green:'#3fae5a', blue:'#2e9bd6', yellow:'#f5c518' };
var SEL_ROW = 'background:linear-gradient(90deg,#c8102e 0%,#e31837 45%,#b3122c 100%);' +
  'box-shadow:0 0 24px rgba(227,24,55,0.55), inset 0 1px 0 rgba(255,255,255,0.25), inset 0 -1px 0 rgba(0,0,0,0.35);' +
  'border:1px solid rgba(255,255,255,0.35);';

/* ---------- 1. K26 -> 2K19 GLB mapping ----------
   The 2K19 brick exposes its PRESETS table by reference (BANNON_ARENA_2K.PRESETS), so
   registering a K26 key there makes the 2K19 brick attach its GLB set + fog + far-plane
   handling for that key — same code path as RAW_2K etc. Mapping rule (by the profile's
   real fields): NXT template -> NXT set; show RAW -> RAW set; SMACKDOWN -> SD set;
   WRESTLEMANIA or PPV -> WrestleMania set (the big-show staging); MAIN EVENT / no show
   (JCW, GM Construct) -> no set, procedural arena fits them. Hex presets are never mapped. */
var SETS_2K19 = {
  RAW:  { glbs:['arstadium00029','arfloor00062'], accent:0xd21f2c, fog:0.008 },
  SD:   { glbs:['arstadium00022','arfloor00062'], accent:0x2b6cff, fog:0.008 },
  WM:   { glbs:['arstadium00011','arentrance00105','arceilinglight00007'], accent:0xffd24a, fog:0.006 },
  NXT:  { glbs:['arentrance00018','arfloor00062'], accent:0xffd400, fog:0.010 }
};
var SHOW_ACCENT = { RAW:0xd21f2c, SMACKDOWN:0x2b6cff, WRESTLEMANIA:0xffd24a, PPV:0x9966ff, 'MAIN EVENT':0x22aa66 };
function slugOf(name){ return String(name || 'ARENA').toUpperCase().replace(/[^A-Z0-9]+/g, '_').replace(/^_+|_+$/g, '').slice(0, 28); }
function accentForProfile(p){
  if (p.era === 'GOLDEN ERA') return 0xd9b84a;
  if (/JCW/.test(p.name)) return 0xaa1111;
  if (/GM CONSTRUCT|CONSTRUCT/.test(p.name)) return 0x88aa88;
  return SHOW_ACCENT[p.show] || 0xff7a1a;
}
function setForProfile(p){
  if (p.template === 'NXT') return 'NXT';
  if (p.show === 'RAW') return 'RAW';
  if (p.show === 'SMACKDOWN') return 'SD';
  if (p.show === 'WRESTLEMANIA' || p.show === 'PPV') return 'WM';
  return null;
}
var mapping = {};   // K26 preset key -> 2K19 set id (what got registered)
function mapK26To2K19(){
  try{
    var A2K = window.BANNON_ARENA_2K, CA = window.BANNON_CREATE_ARENA_2K26;
    if (!A2K || !A2K.PRESETS || !CA || !CA.PROFILES) return 0;
    var n = 0;
    CA.PROFILES.forEach(function(r){
      var p = CA.rowObj(r), key = 'K26_' + slugOf(p.name);
      var setId = setForProfile(p);
      if (!setId) return;
      var S = SETS_2K19[setId];
      if (A2K.PRESETS[key]) return;   // already mapped (or a real 2K19 key — never clobber)
      A2K.PRESETS[key] = { label: p.name + ' — 2K19 ' + setId + ' set',
        glbs: S.glbs.slice(), accent: accentForProfile(p), fog: S.fog };
      mapping[key] = setId; n++;
    });
    return n;
  }catch(e){ return 0; }
}
var mappedCount = mapK26To2K19();
if (!mappedCount){   // bricks load in file order, but be safe: one retry shortly after boot
  setTimeout(function(){ mappedCount = mapK26To2K19();
    try{ if (mappedCount) console.log('%c[BANNON_CREATE_SHOW_2K26] mapped ' + mappedCount + ' K26 arenas onto 2K19 geometry (late)', 'color:#e31837'); }catch(e){} }, 1500);
}
try{ if (mappedCount) console.log('%c[BANNON_CREATE_SHOW_2K26] mapped ' + mappedCount + ' K26 arenas onto 2K19 geometry', 'color:#e31837'); }catch(e){}

/* ---------- 2. show model + storage ---------- */
var LS_SHOWS = 'bannon_create_show_2k26_v1';
var LS_ACTIVE = 'bannon_create_show_2k26_active';
var LS_COMPAT = 'bannon_show_v1';   // React ShowCreator (PR #170) reads this — upsert a compat entry on save
var enabled = true;
try{ enabled = (window.localStorage.getItem('bannon_2k26_shows') !== '0'); }catch(e){}
/* Bannon brands appended (BANNON_SHOWS lane): the 16 BANNON_PROMOTIONS keys, so Bannon's
   own shows pick their real brand instead of CUSTOM. The 2K26 weekly-show list stays first. */
var BRANDS = ['RAW', 'SMACKDOWN', 'NXT', 'WCW NITRO', 'ECW', 'CUSTOM',
  'BUC', 'AWE', 'JPCW', 'NWC', 'LUCHA', 'RISING', 'MAPLE', 'IRONDOJO',
  'SANDLOT', 'OCTAGON', 'LEGACY', 'NETFED', 'PROVING', 'STICKUP', 'HOLLYWOOD', 'SHINOBI'];
var DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
var GRAPHICS = ['DEFAULT', 'RAW', 'SMACKDOWN', 'NXT', 'WRESTLEMANIA', 'MAIN EVENT', 'CUSTOM', 'BANNON'];
var MATCH_TYPES = ['Singles', 'Tag Team', 'Triple Threat', 'Fatal 4-Way', 'Elimination', 'Ladder', 'Cage', 'Last Man Standing', 'Royal Rumble'];
var BUILTIN_TITLES = ['BANNON Underground Championship', 'JPCW World Championship',
  'JPCW World Heavyweight Championship', 'JPCW Intercontinental Championship',
  'JPCW TV Championship', 'JPCW Tag Team Championship'];
function newId(){ return 'sh_' + Date.now().toString(36) + Math.random().toString(36).slice(2, 6); }
function blankShow(){
  return { id: newId(), name: 'NEW SHOW', brand: 'CUSTOM', day: 'FRIDAY', arenaKey: 'BUC',
    themeSong: 'bannon_theme', slogan: '', color1: '#e31837', color2: '#111111', graphics: 'DEFAULT',
    gm: '', participants: [], matchCount: 5,
    card: [], matchTable: { Singles: 3, 'Tag Team': 2, 'Triple Threat': 1, 'Fatal 4-Way': 1,
      Elimination: 1, Ladder: 1, Cage: 1, 'Last Man Standing': 1, 'Royal Rumble': 0 },
    titles: [], mitb: '', divisions: {}, powerRankings: [], updatedAt: Date.now() };
}
function loadShows(){ try{ var o = JSON.parse(window.localStorage.getItem(LS_SHOWS) || '{}'); return (o && typeof o === 'object') ? o : {}; }catch(e){ return {}; } }
function saveShows(o){ try{ window.localStorage.setItem(LS_SHOWS, JSON.stringify(o)); }catch(e){} }
function getActiveId(){ try{ return window.localStorage.getItem(LS_ACTIVE) || ''; }catch(e){ return ''; } }
function setActiveId(id){ try{ window.localStorage.setItem(LS_ACTIVE, id || ''); }catch(e){} }
function saveShow(s){
  s.updatedAt = Date.now();
  var all = loadShows(); all[s.id] = s; saveShows(all); setActiveId(s.id);
  /* compat: the React ShowCreator lists shows from bannon_show_v1 — mirror the essentials */
  try{
    var list = JSON.parse(window.localStorage.getItem(LS_COMPAT) || '[]');
    if (!Array.isArray(list)) list = [];
    var cid = '2k26-' + s.id, ex = null;
    list.forEach(function(x){ if (x && x.id === cid) ex = x; });
    var arenaName = arenaLabel(s.arenaKey);
    var entry = ex || { kind: 'show', id: cid };
    entry.name = s.name; entry.creator = 'You'; entry.tags = ['2k26', 'arena-show'];
    entry.updatedAt = s.updatedAt; entry.themeMusicId = s.themeSong;
    entry.locations = [arenaName]; entry.bumperMovies = [];
    entry.primaryColor = s.color1; entry.secondaryColor = s.color2;
    entry.logoGroupId = 'none'; entry.slogan = s.slogan || '';
    if (!ex) list.push(entry);
    window.localStorage.setItem(LS_COMPAT, JSON.stringify(list));
  }catch(e){}
  return s;
}
function deleteShow(id){
  var all = loadShows(); delete all[id]; saveShows(all);
  if (getActiveId() === id) setActiveId('');
  try{
    var list = JSON.parse(window.localStorage.getItem(LS_COMPAT) || '[]');
    if (Array.isArray(list)) window.localStorage.setItem(LS_COMPAT, JSON.stringify(list.filter(function(x){ return !x || x.id !== '2k26-' + id; })));
  }catch(e){}
}

/* ---------- 3. data sources: roster, titles, tracks, arenas ---------- */
var FALLBACK_ROSTER = ['BANNON', 'VIPER', 'STICK_UP', 'GOLEM', 'MAIME', 'FINXSSE'];
function rosterNames(){
  try{
    if (typeof window.ROSTER_ALL === 'function'){
      var rows = window.ROSTER_ALL() || [];
      var names = rows.map(function(r){ return r.name || r.label; }).filter(Boolean);
      if (names.length) return names;
    }
    if (window.BANNON_UNIVERSE && window.BANNON_UNIVERSE.get){
      var u = window.BANNON_UNIVERSE.get();
      if (u && u.fighters) return Object.keys(u.fighters);
    }
  }catch(e){}
  return FALLBACK_ROSTER.slice();
}
function rosterLabel(name){
  try{
    if (typeof window.ROSTER_ALL === 'function'){
      var rows = window.ROSTER_ALL() || [];
      for (var i = 0; i < rows.length; i++) if (rows[i].name === name) return rows[i].label || name;
    }
  }catch(e){}
  return name;
}
function titleList(){
  var out = [], seen = {};
  var add = function(t){ if (t && !seen[t]){ seen[t] = true; out.push(t); } };
  BUILTIN_TITLES.forEach(add);
  try{
    if (window.BANNON_UNIVERSE && window.BANNON_UNIVERSE.get){
      var u = window.BANNON_UNIVERSE.get();
      if (u && u.titles) Object.keys(u.titles).forEach(add);
    }
  }catch(e){}
  try{
    var customs = JSON.parse(window.localStorage.getItem('bannon_championship_v1') || '[]');
    if (Array.isArray(customs)) customs.forEach(function(c){ if (c && c.name) add(c.name); });
  }catch(e){}
  return out;
}
function trackList(){
  try{
    if (window.BANNON_JUKEBOX){
      if (typeof window.BANNON_JUKEBOX.list === 'function'){
        var l = window.BANNON_JUKEBOX.list();
        if (l && l.length) return l.map(function(t){ return { id: t.id, name: t.name || t.id }; });
      }
      if (window.BANNON_JUKEBOX.DEFAULT_TRACKS)
        return window.BANNON_JUKEBOX.DEFAULT_TRACKS.map(function(t){ return { id: t.id, name: t.name || t.id }; });
    }
  }catch(e){}
  return [{ id: 'bannon_theme', name: 'BANNON Theme' }];
}
function arenaOptions(){
  var groups = { 'WWE 2K26': [], 'WWE 2K19': [], 'BANNON': [] };
  try{
    var keys = Object.keys(window.ARENA_PRESETS || {});
    keys.forEach(function(k){
      var P = window.ARENA_PRESETS[k] || {};
      var label = P.name || k;
      if (k.indexOf('K26_') === 0 || k === 'FACE_CLUB_6' || k === 'SIXSIDED_BANNON') groups['WWE 2K26'].push({ key: k, label: label });
      else if (/_2K$/.test(k)) groups['WWE 2K19'].push({ key: k, label: label });
      else groups['BANNON'].push({ key: k, label: label });
    });
    /* 2K26 profiles not yet registered as presets (only 19 of 37 are pre-registered) */
    var CA = window.BANNON_CREATE_ARENA_2K26;
    if (CA && CA.PROFILES){
      var have = {};
      groups['WWE 2K26'].forEach(function(o){ have[o.key] = true; });
      CA.PROFILES.forEach(function(r){
        var p = CA.rowObj(r), key = 'K26_' + slugOf(p.name);
        if (!have[key]) groups['WWE 2K26'].push({ key: key, label: p.name + ' (WWE 2K26)', profile: p.name });
      });
    }
  }catch(e){}
  Object.keys(groups).forEach(function(g){ groups[g].sort(function(a, b){ return a.label < b.label ? -1 : 1; }); });
  return groups;
}
function arenaLabel(key){
  try{
    var P = (window.ARENA_PRESETS || {})[key];
    if (P) return P.name || key;
    var CA = window.BANNON_CREATE_ARENA_2K26;
    if (CA && CA.PROFILES){
      for (var i = 0; i < CA.PROFILES.length; i++){
        var p = CA.rowObj(CA.PROFILES[i]);
        if ('K26_' + slugOf(p.name) === key) return p.name + ' (WWE 2K26)';
      }
    }
  }catch(e){}
  return key || 'BUC';
}
function applyArenaKey(key){
  /* an unregistered 2K26 profile must be registered on demand first */
  try{
    if (!window.ARENA_PRESETS[key]){
      var CA = window.BANNON_CREATE_ARENA_2K26;
      if (CA && CA.PROFILES){
        for (var i = 0; i < CA.PROFILES.length; i++){
          var p = CA.rowObj(CA.PROFILES[i]);
          if ('K26_' + slugOf(p.name) === key){ CA.applyProfile(p.name); return key; }
        }
      }
    }
  }catch(e){}
  try{ if (window.setArenaPreset) window.setArenaPreset(key); }catch(e){}
  return key;
}

/* ---------- 4. .showprofile — BANNON-DEFINED format, modelled on .arenaprofile ----------
   Single-line CSV, ';' terminator, CRLF on export. Fields:
   [0] ShowProfileStart  [1] version  [2] name  [3] brand  [4] day  [5] arenaKey
   [6] themeSong  [7] slogan  [8] color1  [9] color2  [10] graphics  [11] gm
   [12] participants (|)  [13] card (| of type~a~b~title~main)  [14] titles (| of title=champion)
   [15] mitb  [16] divisions (| of title:n1+n2)  [17] matchTable (| of type=weight)
   [18] powerRankings (| of roster names, rank order — v1.1, 2026-11-20; older 18-field
   files still parse, rankings default to participant order)
   No real 2K .showprofile exists — 2K keeps shows in save data. This is Bannon's own
   portable show file, same shape as the decoded .arenaprofile. */
function escCSV(v){ return String(v == null ? '' : v).replace(/[,;|~=:+]/g, ' ').trim(); }
function writeShowProfile(s){
  var f = ['ShowProfileStart', '1', escCSV(s.name), escCSV(s.brand), escCSV(s.day),
    escCSV(s.arenaKey), escCSV(s.themeSong), escCSV(s.slogan), escCSV(s.color1),
    escCSV(s.color2), escCSV(s.graphics), escCSV(s.gm),
    (s.participants || []).map(escCSV).join('|'),
    (s.card || []).map(function(m){ return [escCSV(m.type), escCSV(m.a), escCSV(m.b), escCSV(m.title || ''), m.main ? '1' : '0'].join('~'); }).join('|'),
    (s.titles || []).map(function(t){ return escCSV(t.name) + '=' + escCSV(t.champion || ''); }).join('|'),
    escCSV(s.mitb || ''),
    Object.keys(s.divisions || {}).map(function(t){ return escCSV(t) + ':' + (s.divisions[t] || []).map(escCSV).join('+'); }).join('|'),
    Object.keys(s.matchTable || {}).map(function(t){ return escCSV(t) + '=' + (+s.matchTable[t] || 0); }).join('|'),
    (s.powerRankings || []).map(escCSV).join('|')];
  return f.join(',') + ';';
}
function parseShowProfile(text){
  var fields = String(text || '').trim().replace(/;$/, '').split(',');
  if (fields.length < 18) throw new Error('bad field count ' + fields.length + ' (need 18)');
  if (fields[0] !== 'ShowProfileStart') throw new Error('bad magic ' + fields[0]);
  var s = blankShow();
  s.name = fields[2] || 'NEW SHOW'; s.brand = fields[3] || 'CUSTOM'; s.day = fields[4] || 'FRIDAY';
  s.arenaKey = fields[5] || 'BUC'; s.themeSong = fields[6] || 'bannon_theme'; s.slogan = fields[7] || '';
  s.color1 = fields[8] || '#e31837'; s.color2 = fields[9] || '#111111'; s.graphics = fields[10] || 'DEFAULT';
  s.gm = fields[11] || '';
  s.participants = fields[12] ? fields[12].split('|').filter(Boolean) : [];
  s.card = fields[13] ? fields[13].split('|').filter(Boolean).map(function(m){
    var p = m.split('~');
    return { type: p[0] || 'Singles', a: p[1] || '', b: p[2] || '', title: p[3] || '', main: p[4] === '1' };
  }) : [];
  s.titles = fields[14] ? fields[14].split('|').filter(Boolean).map(function(t){
    var p = t.split('='); return { name: p[0] || '', champion: p[1] || '' };
  }) : [];
  s.mitb = fields[15] || '';
  s.divisions = {};
  if (fields[16]) fields[16].split('|').filter(Boolean).forEach(function(d){
    var p = d.split(':'); if (p[0]) s.divisions[p[0]] = p[1] ? p[1].split('+').filter(Boolean) : [];
  });
  if (fields[17]) fields[17].split('|').filter(Boolean).forEach(function(w){
    var p = w.split('='); if (p[0]) s.matchTable[p[0]] = +p[1] || 0;
  });
  /* [18] powerRankings — absent in pre-v1.1 files; default to participant order */
  s.powerRankings = fields[18] ? fields[18].split('|').filter(Boolean) : (s.participants || []).slice();
  s.matchCount = Math.max(1, s.card.length || 5);
  return s;
}

/* ---------- 5. run / sim — through the engine's real Universe + fight systems ---------- */
function toast(t){ try{ (window.toast || function(x){ if (window.announce) window.announce(x, ''); })(t); }catch(e){} }
function applyShow(s){
  applyArenaKey(s.arenaKey);
  setActiveId(s.id);
  try{ window.BANNON_ACTIVE_SHOW = s; }catch(e){}
  toast('Show: ' + s.name + ' — ' + arenaLabel(s.arenaKey));
  return s;
}
function runMatch(m){
  if (!m || !m.a || !m.b){ toast('Pick two wrestlers first.'); return false; }
  try{
    if (window.BANNON_UNIVERSE && window.BANNON_UNIVERSE.playMatch){
      window.BANNON_UNIVERSE.playMatch({ a: m.a, b: m.b, title: m.title || null });
      return true;
    }
    window.MATCH_SETUP = { p1Name: m.a, p2Name: m.b, p1Control: 'YOU', p2Control: 'CPU' };
    if (typeof window.startFight === 'function'){ window.startFight(); return true; }
  }catch(e){ toast('Could not start the match: ' + e.message); }
  return false;
}
function runShow(s){
  applyShow(s);
  closePanel();
  var m = (s.card || []).filter(function(x){ return x && x.a && x.b; })[0];
  if (m) setTimeout(function(){ runMatch(m); }, 600);
  else toast('No playable match on the card yet — add one in Match Card.');
  return s;
}
function simShow(s){
  var results = [];
  try{
    var U = window.BANNON_UNIVERSE, u = (U && U.get) ? U.get() : null;
    (s.card || []).forEach(function(m){
      if (!m || !m.a || !m.b) return;
      var winner = null, loser = null;
      if (u && u.fighters && u.fighters[m.a] && u.fighters[m.b] && U.simMatch){
        var r = U.simMatch(u, { a: m.a, b: m.b, title: m.title || null });
        if (r){ winner = r.winner; loser = r.loser; }
      }
      if (!winner){   // not in the universe (or no universe) — rank-weighted pick, still recorded
        winner = pickByRank(s, m.a, m.b); loser = (winner === m.a) ? m.b : m.a;
      }
      results.push({ match: m, winner: winner, loser: loser });
    });
    if (U && u && U.save) U.save(u);
  }catch(e){ toast('Sim failed: ' + e.message); }
  return results;
}
function applyTitlesToUniverse(s){
  try{
    var U = window.BANNON_UNIVERSE;
    if (!U || !U.get || !U.save){ toast('Universe system not found.'); return false; }
    var u = U.get();
    u.titles = u.titles || {};
    (s.titles || []).forEach(function(t){
      if (!t.name) return;
      if (t.champion){ u.titles[t.name] = t.champion;
        if (u.fighters && u.fighters[t.champion]) u.fighters[t.champion].title = t.name; }
      else delete u.titles[t.name];
    });
    U.save(u);
    toast('Titles applied to the Universe.');
    return true;
  }catch(e){ toast('Could not apply titles: ' + e.message); return false; }
}
function generateCard(s){
  var pool = rankedPool(s);
  if (pool.length < 2){ toast('Add at least 2 participants first.'); return s.card; }
  var types = [];
  Object.keys(s.matchTable || {}).forEach(function(t){
    var w = +s.matchTable[t] || 0;
    for (var i = 0; i < w; i++) types.push(t);
  });
  if (!types.length) types = ['Singles'];
  var used = {}, card = [], n = Math.max(1, Math.min(8, +s.matchCount || 5));
  var attempts = 0;
  while (card.length < n && attempts++ < 200){
    var a = pool[Math.floor(Math.random() * pool.length)], b = a, guard = 0;
    while (b === a && guard++ < 10) b = pool[Math.floor(Math.random() * pool.length)];
    if (b === a) continue;
    var type = types[Math.floor(Math.random() * types.length)];
    var key = [a, b].sort().join('|');
    if (used[key]) continue;
    used[key] = true;
    card.push({ type: type, a: a, b: b, title: '', main: false });
  }
  /* last match on the card is the main event — and defends the top title if there is one */
  if (card.length){
    card[card.length - 1].main = true;
    if (s.titles && s.titles.length) card[card.length - 1].title = s.titles[0].name;
  }
  s.card = card;
  return card;
}

/* ---------- power rankings (2K26: top-ranked get an attribute boost) ----------
   rankOf: 1-based rank, 0 = unranked. rankedPool weights card-generation picks
   toward the top 3 (rank 1 = 4x, rank 2 = 3x, rank 3 = 2x). pickByRank weights
   the sim the same way: the higher-ranked wrestler wins more often. */
function rankOf(s, name){
  var r = (s.powerRankings || []).indexOf(name);
  return r >= 0 ? r + 1 : 0;
}
function rankedPool(s){
  var ranks = s.powerRankings || [], out = [];
  (s.participants || []).forEach(function(n){
    var r = ranks.indexOf(n), copies = 1;
    if (r === 0) copies = 4; else if (r === 1) copies = 3; else if (r === 2) copies = 2;
    for (var i = 0; i < copies; i++) out.push(n);
  });
  return out.length ? out : (s.participants || []).slice();
}
function pickByRank(s, a, b){
  var ra = rankOf(s, a), rb = rankOf(s, b);
  var pA = 0.5;
  if (ra && rb) pA = 0.5 + 0.08 * Math.max(-5, Math.min(5, rb - ra));
  else if (ra) pA = 0.65;
  else if (rb) pA = 0.35;
  return (Math.random() < pA) ? a : b;
}
/* keep the ranking list in sync with the participant list: ranked names stay in
   order, unranked participants append at the bottom, removed names drop out. */
function syncRankings(s){
  var parts = s.participants || [], ranks = (s.powerRankings || []).filter(function(n){ return parts.indexOf(n) >= 0; });
  parts.forEach(function(n){ if (ranks.indexOf(n) < 0) ranks.push(n); });
  s.powerRankings = ranks;
  return ranks;
}

/* ---------- 6. the Create-A-Show panel (K2 look, right sheet — arena previews on the left) ---------- */
var panel = null, draft = null, section = 'details', partFilter = '', simResults = null;
var SECTIONS = [
  { id: 'details', label: 'Show Details', sub: 'Name, brand, day, arena' },
  { id: 'gm', label: 'General Manager', sub: 'Your GM' },
  { id: 'participants', label: 'Participants', sub: 'Who wrestles here' },
  { id: 'card', label: 'Match Card', sub: 'Book the show' },
  { id: 'table', label: 'Match Table', sub: 'Match-type mix' },
  { id: 'titles', label: 'Championships & MITB', sub: 'Titles on the line' },
  { id: 'divisions', label: 'Divisions', sub: 'Who chases what' },
  { id: 'rankings', label: 'Power Rankings', sub: 'Who\'s on top' },
  { id: 'saved', label: 'Saved', sub: 'Your shows' }
];
function el(tag, css, text){
  var d = document.createElement(tag);
  if (css) d.style.cssText = css;
  if (text != null) d.textContent = text;
  return d;
}
function buildPanel(){
  if (panel) return;
  panel = document.createElement('div');
  panel.style.cssText = 'position:fixed;top:0;right:0;bottom:0;width:720px;max-width:94vw;z-index:100001;' +
    'background:' + K2.bg + ';border-left:1px solid ' + K2.borderStrong + ';' +
    'padding:16px 18px;color:' + K2.text + ';font:13px sans-serif;overflow:auto;display:none;' +
    'box-shadow:-10px 0 40px #000c;';
  document.body.appendChild(panel);
}
function selRow(label, options, value, onChange){
  var wrap = el('div', 'display:flex;align-items:center;gap:8px;margin:5px 0;');
  wrap.appendChild(el('span', 'width:110px;color:' + K2.muted + ';letter-spacing:1px;flex:none;', label));
  var s = el('select', 'flex:1;background:' + K2.row + ';border:1px solid ' + K2.borderStrong + ';color:' + K2.text + ';padding:6px;border-radius:6px;min-width:0;');
  options.forEach(function(o){
    var op = document.createElement('option'); op.value = o.v; op.textContent = o.t; s.appendChild(op);
  });
  s.value = value;
  s.onchange = function(){ onChange(s.value); };
  wrap.appendChild(s);
  return wrap;
}
function textRow(label, value, onChange, placeholder){
  var wrap = el('div', 'display:flex;align-items:center;gap:8px;margin:5px 0;');
  wrap.appendChild(el('span', 'width:110px;color:' + K2.muted + ';letter-spacing:1px;flex:none;', label));
  var inp = el('input', 'flex:1;background:' + K2.row + ';border:1px solid ' + K2.borderStrong + ';color:' + K2.text + ';padding:6px;border-radius:6px;min-width:0;');
  inp.value = value || ''; inp.placeholder = placeholder || '';
  inp.oninput = function(){ onChange(inp.value); };
  wrap.appendChild(inp);
  return wrap;
}
function btn(label, bg, fn, flex){
  var b = el('button', 'background:' + bg + ';border:none;color:#fff;font:bold 12px sans-serif;padding:9px 12px;border-radius:7px;cursor:pointer;' + (flex ? 'flex:1;' : ''));
  b.textContent = label; b.onclick = fn;
  return b;
}
function sectionBox(title){
  var box = el('div', 'background:' + K2.panel + ';border:1px solid ' + K2.border + ';padding:10px;border-radius:8px;margin-bottom:10px;');
  box.appendChild(el('b', 'color:' + K2.text + ';letter-spacing:1px;', title));
  return box;
}
function showCardPreview(){
  var card = el('div', 'border-radius:8px;border:1px solid ' + K2.borderStrong + ';padding:12px;margin-bottom:10px;' +
    'background:linear-gradient(135deg,' + (draft.color1 || '#e31837') + ' 0%,' + (draft.color2 || '#111111') + ' 100%);');
  card.appendChild(el('div', 'font-size:10px;font-weight:700;letter-spacing:2px;color:rgba(255,255,255,0.7);', (draft.brand || 'CUSTOM') + ' · ' + (draft.day || 'FRIDAY')));
  card.appendChild(el('div', 'font-size:20px;font-weight:900;color:#fff;margin-top:2px;', draft.name || 'UNTITLED SHOW'));
  if (draft.slogan) card.appendChild(el('div', 'font-size:12px;font-style:italic;color:rgba(255,255,255,0.85);margin-top:2px;', '“' + draft.slogan + '”'));
  var meta = el('div', 'font-size:12px;color:rgba(255,255,255,0.85);margin-top:8px;line-height:1.7;');
  meta.appendChild(el('div', '', 'Arena: ' + arenaLabel(draft.arenaKey)));
  meta.appendChild(el('div', '', 'GM: ' + (draft.gm ? rosterLabel(draft.gm) : 'None') + '  ·  ' + (draft.participants || []).length + ' participants  ·  ' + (draft.card || []).length + ' matches'));
  card.appendChild(meta);
  return card;
}
function renderPanel(){
  buildPanel(); panel.innerHTML = '';
  if (!draft){
    var all = loadShows(), aid = getActiveId();
    draft = (aid && all[aid]) ? all[aid] : blankShow();
  }
  /* top bar */
  var h = el('div', 'display:flex;justify-content:space-between;align-items:flex-start;margin-bottom:10px;');
  var titleBox = el('div');
  titleBox.appendChild(el('div', 'font-size:11px;font-weight:900;letter-spacing:2.5px;', ''));
  titleBox.firstChild.innerHTML = '<span style="color:' + K2.red + ';">BANNON</span> <span style="color:' + K2.text + ';">CREATIONS</span> <span style="color:' + K2.faint + ';">/ SHOW</span>';
  titleBox.appendChild(el('div', 'color:' + K2.text + ';font-size:24px;font-weight:900;letter-spacing:1px;margin-top:4px;', 'CREATE-A-SHOW'));
  titleBox.appendChild(el('div', 'color:' + K2.muted + ';font-size:11px;letter-spacing:1px;margin-top:2px;', 'WWE 2K26 · UNIVERSE SHOW BUILDER'));
  h.appendChild(titleBox);
  var x = el('button', 'background:none;border:none;color:' + K2.text + ';font-size:20px;cursor:pointer;', '✕');
  x.onclick = closePanel; h.appendChild(x);
  panel.appendChild(h);
  panel.appendChild(showCardPreview());
  /* body: category list left, content right */
  var body = el('div', 'display:flex;gap:12px;align-items:flex-start;');
  var list = el('div', 'width:168px;flex:none;');
  SECTIONS.forEach(function(sec){
    var row = el('div', 'padding:8px 10px;border-radius:6px;cursor:pointer;margin-bottom:4px;' +
      (section === sec.id ? SEL_ROW : 'background:' + K2.row + ';border:1px solid ' + K2.border + ';'));
    row.appendChild(el('div', 'font-weight:700;font-size:12px;', sec.label));
    row.appendChild(el('div', 'font-size:11px;color:' + (section === sec.id ? 'rgba(255,255,255,0.8)' : K2.muted) + ';', sec.sub));
    row.onclick = function(){ section = sec.id; renderPanel(); };
    list.appendChild(row);
  });
  body.appendChild(list);
  var content = el('div', 'flex:1;min-width:0;');
  renderSection(content);
  body.appendChild(content);
  panel.appendChild(body);
  /* prompt bar */
  var prompts = el('div', 'display:flex;gap:16px;margin-top:14px;padding-top:10px;border-top:1px solid ' + K2.border + ';font-size:11px;font-weight:700;letter-spacing:1px;color:' + K2.muted + ';');
  [['A', K2.green, 'SAVE SHOW'], ['Y', K2.yellow, 'NEW SHOW'], ['X', K2.blue, 'RUN SHOW'], ['B', K2.red, 'BACK']].forEach(function(pr){
    var sp = el('span');
    sp.innerHTML = '<span style="display:inline-block;width:18px;height:18px;line-height:18px;text-align:center;border-radius:50%;background:' + pr[1] + ';color:#fff;margin-right:5px;">' + pr[0] + '</span>' + pr[2];
    prompts.appendChild(sp);
  });
  panel.appendChild(prompts);
  panel.style.display = 'block';
}
function renderSection(content){
  var box, row, i;
  if (section === 'details'){
    box = sectionBox('SHOW DETAILS');
    box.appendChild(textRow('SHOW NAME', draft.name, function(v){ draft.name = v.toUpperCase(); }, 'e.g. FRIDAY NIGHT BANNON'));
    box.appendChild(selRow('BRAND', BRANDS.map(function(b){ return { v: b, t: b }; }), draft.brand, function(v){ draft.brand = v; }));
    box.appendChild(selRow('DAY', DAYS.map(function(d){ return { v: d, t: d.charAt(0) + d.slice(1).toLowerCase() }; }), draft.day, function(v){ draft.day = v; }));
    /* arena picker, grouped like the 2K26 arena list */
    var aw = el('div', 'display:flex;align-items:center;gap:8px;margin:5px 0;');
    aw.appendChild(el('span', 'width:110px;color:' + K2.muted + ';letter-spacing:1px;flex:none;', 'ARENA'));
    var asel = el('select', 'flex:1;background:' + K2.row + ';border:1px solid ' + K2.borderStrong + ';color:' + K2.text + ';padding:6px;border-radius:6px;min-width:0;');
    var groups = arenaOptions();
    Object.keys(groups).forEach(function(g){
      var og = document.createElement('optgroup'); og.label = g + ' (' + groups[g].length + ')';
      groups[g].forEach(function(o){ var op = document.createElement('option'); op.value = o.key; op.textContent = o.label; og.appendChild(op); });
      asel.appendChild(og);
    });
    asel.value = draft.arenaKey;
    asel.onchange = function(){ draft.arenaKey = asel.value; applyArenaKey(draft.arenaKey); renderPanel(); };
    aw.appendChild(asel);
    box.appendChild(aw);
    box.appendChild(selRow('THEME SONG', trackList().map(function(t){ return { v: t.id, t: t.name }; }), draft.themeSong, function(v){ draft.themeSong = v; }));
    box.appendChild(textRow('SLOGAN', draft.slogan, function(v){ draft.slogan = v; }, 'The line under the name (optional)'));
    box.appendChild(selRow('GRAPHICS', GRAPHICS.map(function(g){ return { v: g, t: g }; }), draft.graphics, function(v){ draft.graphics = v; }));
    var c1 = el('div', 'display:flex;align-items:center;gap:8px;margin:5px 0;');
    c1.appendChild(el('span', 'width:110px;color:' + K2.muted + ';letter-spacing:1px;flex:none;', 'COLORS'));
    [ ['color1', draft.color1], ['color2', draft.color2] ].forEach(function(pair){
      var ci = el('input', 'flex:1;height:30px;background:' + K2.row + ';border:1px solid ' + K2.borderStrong + ';border-radius:6px;cursor:pointer;');
      ci.type = 'color'; ci.value = pair[1] || '#e31837';
      ci.oninput = (function(k){ return function(){ draft[k] = ci.value; renderPanel(); }; })(pair[0]);
      c1.appendChild(ci);
    });
    box.appendChild(c1);
    row = el('div', 'display:flex;gap:8px;margin-top:10px;');
    row.appendChild(btn('APPLY ARENA', K2.red, function(){ applyArenaKey(draft.arenaKey); toast('Arena: ' + arenaLabel(draft.arenaKey)); }, true));
    row.appendChild(btn('SAVE SHOW', K2.green, function(){ saveShow(draft); toast('Saved "' + draft.name + '".'); renderPanel(); }, true));
    box.appendChild(row);
    content.appendChild(box);
  } else if (section === 'gm'){
    box = sectionBox('GENERAL MANAGER');
    box.appendChild(el('p', 'color:' + K2.muted + ';margin:4px 0 10px;', 'The person who represents this show in the draft.'));
    var roster = rosterNames();
    var opts = [{ v: '', t: '(no GM)' }].concat(roster.map(function(n){ return { v: n, t: rosterLabel(n) }; }));
    box.appendChild(selRow('GM', opts, draft.gm || '', function(v){ draft.gm = v; renderPanel(); }));
    content.appendChild(box);
  } else if (section === 'participants'){
    box = sectionBox('PARTICIPANTS');
    box.appendChild(el('p', 'color:' + K2.muted + ';margin:4px 0 10px;', 'The superstars who compete on this show. ' + (draft.participants || []).length + ' signed.'));
    var filter = el('input', 'width:100%;background:' + K2.row + ';border:1px solid ' + K2.borderStrong + ';color:' + K2.text + ';padding:6px;border-radius:6px;margin-bottom:8px;box-sizing:border-box;');
    filter.value = partFilter; filter.placeholder = 'Filter roster…';
    filter.oninput = function(){ partFilter = filter.value; renderPanel(); };
    box.appendChild(filter);
    var listBox = el('div', 'max-height:320px;overflow:auto;');
    var names = rosterNames().filter(function(n){
      return !partFilter || rosterLabel(n).toLowerCase().indexOf(partFilter.toLowerCase()) >= 0;
    });
    names.forEach(function(n){
      var on = (draft.participants || []).indexOf(n) >= 0;
      var r = el('div', 'display:flex;align-items:center;gap:8px;padding:6px 8px;border-radius:6px;cursor:pointer;margin-bottom:2px;' +
        (on ? SEL_ROW : 'background:' + K2.row + ';border:1px solid ' + K2.border + ';'));
      var cb = el('span', 'width:16px;height:16px;border-radius:3px;border:1px solid ' + (on ? '#fff' : K2.muted) + ';text-align:center;line-height:16px;font-size:12px;flex:none;', on ? '✓' : '');
      r.appendChild(cb);
      r.appendChild(el('span', 'flex:1;', rosterLabel(n)));
      r.onclick = function(){
        var ix = draft.participants.indexOf(n);
        if (ix >= 0) draft.participants.splice(ix, 1); else draft.participants.push(n);
        renderPanel();
      };
      listBox.appendChild(r);
    });
    if (!names.length) listBox.appendChild(el('p', 'color:' + K2.faint + ';', 'No wrestlers match that filter.'));
    box.appendChild(listBox);
    row = el('div', 'display:flex;gap:8px;margin-top:10px;');
    row.appendChild(btn('CLEAR ALL', K2.panelDark, function(){ draft.participants = []; renderPanel(); }, true));
    box.appendChild(row);
    content.appendChild(box);
  } else if (section === 'card'){
    box = sectionBox('MATCH CARD');
    box.appendChild(el('p', 'color:' + K2.muted + ';margin:4px 0 10px;', 'Book the show — ' + (draft.card || []).length + ' matches. The last match is the main event.'));
    box.appendChild(selRow('MATCHES / SHOW', [1, 2, 3, 4, 5, 6, 7, 8].map(function(n){ return { v: String(n), t: String(n) + ' matches' }; }), String(draft.matchCount || 5), function(v){ draft.matchCount = +v; }));
    row = el('div', 'display:flex;gap:8px;margin:8px 0;');
    row.appendChild(btn('GENERATE CARD', K2.blue, function(){ generateCard(draft); renderPanel(); }, true));
    row.appendChild(btn('ADD MATCH', K2.panelDark, function(){
      draft.card.push({ type: 'Singles', a: (draft.participants[0] || ''), b: (draft.participants[1] || ''), title: '', main: false });
      renderPanel();
    }, true));
    box.appendChild(row);
    (draft.card || []).forEach(function(m, idx){
      var mbox = el('div', 'background:' + K2.panelDark + ';border:1px solid ' + K2.border + ';border-radius:6px;padding:8px;margin-bottom:8px;' + (m.main ? 'border-color:' + K2.red + ';' : ''));
      var mhead = el('div', 'display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;');
      mhead.appendChild(el('b', 'letter-spacing:1px;', (m.main ? 'MAIN EVENT · ' : 'MATCH ' + (idx + 1) + ' · ') + (m.type || 'Singles')));
      var del = el('button', 'background:none;border:none;color:#ff6a6a;cursor:pointer;font-size:16px;', '✕');
      del.onclick = function(){ draft.card.splice(idx, 1); renderPanel(); };
      mhead.appendChild(del);
      mbox.appendChild(mhead);
      mbox.appendChild(selRow('TYPE', MATCH_TYPES.map(function(t){ return { v: t, t: t }; }), m.type || 'Singles', function(v){ m.type = v; }));
      var popts = [{ v: '', t: '(pick)' }].concat((draft.participants || []).map(function(n){ return { v: n, t: rosterLabel(n) }; }));
      mbox.appendChild(selRow('WRESTLER 1', popts, m.a || '', function(v){ m.a = v; }));
      mbox.appendChild(selRow('WRESTLER 2', popts, m.b || '', function(v){ m.b = v; }));
      var topts = [{ v: '', t: '(no title)' }].concat((draft.titles || []).map(function(t){ return { v: t.name, t: t.name }; }));
      mbox.appendChild(selRow('TITLE', topts, m.title || '', function(v){ m.title = v; }));
      var mrow = el('div', 'display:flex;gap:8px;margin-top:8px;');
      var mainBtn = btn(m.main ? 'MAIN EVENT ✓' : 'MAKE MAIN EVENT', m.main ? K2.red : K2.panelDark, function(){
        draft.card.forEach(function(x){ x.main = false; }); m.main = true; renderPanel();
      }, true);
      mrow.appendChild(mainBtn);
      mrow.appendChild(btn('PLAY MATCH', K2.green, function(){ closePanel(); runMatch(m); }, true));
      mbox.appendChild(mrow);
      box.appendChild(mbox);
    });
    if (!(draft.card || []).length) box.appendChild(el('p', 'color:' + K2.faint + ';', 'No matches yet — generate a card or add one.'));
    row = el('div', 'display:flex;gap:8px;margin-top:10px;');
    row.appendChild(btn('RUN SHOW', K2.red, function(){ runShow(draft); }, true));
    row.appendChild(btn('SIM SHOW', K2.blue, function(){ simResults = simShow(draft); renderPanel(); }, true));
    box.appendChild(row);
    if (simResults && simResults.length){
      var res = el('div', 'margin-top:10px;background:' + K2.panelDark + ';border:1px solid ' + K2.border + ';border-radius:6px;padding:8px;');
      res.appendChild(el('b', 'letter-spacing:1px;', 'SIM RESULTS'));
      simResults.forEach(function(r){
        res.appendChild(el('div', 'margin-top:4px;color:' + K2.muted + ';', rosterLabel(r.winner) + ' beat ' + rosterLabel(r.loser) + (r.match.title ? ' — ' + r.match.title : '')));
      });
      box.appendChild(res);
    }
    content.appendChild(box);
  } else if (section === 'table'){
    box = sectionBox('MATCH TABLE');
    box.appendChild(el('p', 'color:' + K2.muted + ';margin:4px 0 10px;', 'How often each match type shows up when a card is generated. 0 = never.'));
    MATCH_TYPES.forEach(function(t){
      var w = el('div', 'display:flex;align-items:center;gap:8px;margin:5px 0;');
      w.appendChild(el('span', 'width:150px;color:' + K2.text + ';flex:none;', t));
      [0, 1, 2, 3, 4, 5].forEach(function(n){
        var b = el('button', 'width:28px;height:28px;border-radius:5px;border:1px solid ' + K2.borderStrong + ';cursor:pointer;font:bold 12px sans-serif;' +
          ((+draft.matchTable[t] || 0) === n ? 'background:' + K2.red + ';color:#fff;' : 'background:' + K2.row + ';color:' + K2.muted + ';'), String(n));
        b.onclick = function(){ draft.matchTable[t] = n; renderPanel(); };
        w.appendChild(b);
      });
      box.appendChild(w);
    });
    content.appendChild(box);
  } else if (section === 'titles'){
    box = sectionBox('CHAMPIONSHIPS & MITB');
    box.appendChild(el('p', 'color:' + K2.muted + ';margin:4px 0 10px;', 'The titles this show\'s roster competes for — and who holds them.'));
    (draft.titles || []).forEach(function(t, idx){
      var trow = el('div', 'display:flex;gap:8px;align-items:center;margin:5px 0;');
      var tsel = el('select', 'flex:2;background:' + K2.row + ';border:1px solid ' + K2.borderStrong + ';color:' + K2.text + ';padding:6px;border-radius:6px;min-width:0;');
      titleList().forEach(function(tn){ var op = document.createElement('option'); op.value = tn; op.textContent = tn; tsel.appendChild(op); });
      if (t.name && titleList().indexOf(t.name) < 0){ var op0 = document.createElement('option'); op0.value = t.name; op0.textContent = t.name; tsel.appendChild(op0); }
      tsel.value = t.name || '';
      tsel.onchange = function(){ t.name = tsel.value; };
      trow.appendChild(tsel);
      var csel = el('select', 'flex:1;background:' + K2.row + ';border:1px solid ' + K2.borderStrong + ';color:' + K2.text + ';padding:6px;border-radius:6px;min-width:0;');
      [{ v: '', t: '(vacant)' }].concat((draft.participants || []).map(function(n){ return { v: n, t: rosterLabel(n) }; })).forEach(function(o){
        var op = document.createElement('option'); op.value = o.v; op.textContent = o.t; csel.appendChild(op);
      });
      csel.value = t.champion || '';
      csel.onchange = function(){ t.champion = csel.value; };
      trow.appendChild(csel);
      var tdel = el('button', 'background:none;border:none;color:#ff6a6a;cursor:pointer;font-size:16px;flex:none;', '✕');
      tdel.onclick = function(){ draft.titles.splice(idx, 1); renderPanel(); };
      trow.appendChild(tdel);
      box.appendChild(trow);
    });
    row = el('div', 'display:flex;gap:8px;margin:8px 0;');
    row.appendChild(btn('ADD TITLE', K2.panelDark, function(){ draft.titles.push({ name: titleList()[0] || '', champion: '' }); renderPanel(); }, true));
    row.appendChild(btn('APPLY TO UNIVERSE', K2.green, function(){ applyTitlesToUniverse(draft); }, true));
    box.appendChild(row);
    var mopts = [{ v: '', t: '(no MITB holder)' }].concat((draft.participants || []).map(function(n){ return { v: n, t: rosterLabel(n) }; }));
    box.appendChild(selRow('MITB HOLDER', mopts, draft.mitb || '', function(v){ draft.mitb = v; }));
    content.appendChild(box);
  } else if (section === 'divisions'){
    box = sectionBox('DIVISIONS');
    box.appendChild(el('p', 'color:' + K2.muted + ';margin:4px 0 10px;', 'Each championship has its own division — pick which superstars chase which title.'));
    if (!(draft.titles || []).length) box.appendChild(el('p', 'color:' + K2.faint + ';', 'Add a title in Championships & MITB first.'));
    (draft.titles || []).forEach(function(t){
      if (!t.name) return;
      var dbox = el('div', 'background:' + K2.panelDark + ';border:1px solid ' + K2.border + ';border-radius:6px;padding:8px;margin-bottom:8px;');
      dbox.appendChild(el('b', 'letter-spacing:1px;', t.name));
      var members = draft.divisions[t.name] || [];
      var chips = el('div', 'display:flex;flex-wrap:wrap;gap:6px;margin-top:8px;');
      (draft.participants || []).forEach(function(n){
        var on = members.indexOf(n) >= 0;
        var chip = el('span', 'padding:5px 9px;border-radius:12px;cursor:pointer;font-size:12px;' +
          (on ? 'background:' + K2.red + ';color:#fff;' : 'background:' + K2.row + ';color:' + K2.muted + ';border:1px solid ' + K2.borderStrong + ';'), rosterLabel(n));
        chip.onclick = function(){
          var list = draft.divisions[t.name] || (draft.divisions[t.name] = []);
          var ix = list.indexOf(n);
          if (ix >= 0) list.splice(ix, 1); else list.push(n);
          renderPanel();
        };
        chips.appendChild(chip);
      });
      if (!(draft.participants || []).length) chips.appendChild(el('span', 'color:' + K2.faint + ';font-size:12px;', 'No participants yet.'));
      dbox.appendChild(chips);
      box.appendChild(dbox);
    });
    content.appendChild(box);
  } else if (section === 'rankings'){
    box = sectionBox('POWER RANKINGS');
    box.appendChild(el('p', 'color:' + K2.muted + ';margin:4px 0 10px;', 'How everyone is ranked on this show — the top 3 get a boost in sims and show up more on generated cards.'));
    var ranks = syncRankings(draft);
    if (!ranks.length) box.appendChild(el('p', 'color:' + K2.faint + ';', 'No participants yet — sign some first.'));
    ranks.forEach(function(n, idx){
      var rrow = el('div', 'display:flex;gap:8px;align-items:center;margin:4px 0;background:' + (idx < 3 ? K2.panelDark : K2.row) + ';padding:8px;border-radius:6px;' + (idx === 0 ? 'border:1px solid ' + K2.red + ';' : 'border:1px solid ' + K2.border + ';'));
      rrow.appendChild(el('b', 'width:28px;text-align:center;color:' + (idx < 3 ? K2.red : K2.muted) + ';font-size:15px;flex:none;', '#' + (idx + 1)));
      rrow.appendChild(el('span', 'flex:1;font-weight:' + (idx < 3 ? '700' : '400') + ';', rosterLabel(n)));
      if (idx < 3) rrow.appendChild(el('span', 'font-size:11px;color:' + K2.yellow + ';', 'BOOST'));
      var up = el('button', 'background:' + K2.row + ';border:1px solid ' + K2.borderStrong + ';color:' + K2.text + ';width:28px;height:28px;border-radius:5px;cursor:pointer;font-size:14px;', '▲');
      up.disabled = idx === 0; up.style.opacity = idx === 0 ? '0.3' : '1';
      up.onclick = function(){ var t = ranks[idx - 1]; ranks[idx - 1] = ranks[idx]; ranks[idx] = t; draft.powerRankings = ranks; renderPanel(); };
      rrow.appendChild(up);
      var dn = el('button', 'background:' + K2.row + ';border:1px solid ' + K2.borderStrong + ';color:' + K2.text + ';width:28px;height:28px;border-radius:5px;cursor:pointer;font-size:14px;', '▼');
      dn.disabled = idx === ranks.length - 1; dn.style.opacity = idx === ranks.length - 1 ? '0.3' : '1';
      dn.onclick = function(){ var t = ranks[idx + 1]; ranks[idx + 1] = ranks[idx]; ranks[idx] = t; draft.powerRankings = ranks; renderPanel(); };
      rrow.appendChild(dn);
      box.appendChild(rrow);
    });
    row = el('div', 'display:flex;gap:8px;margin-top:10px;');
    row.appendChild(btn('RESET TO SIGNING ORDER', K2.panelDark, function(){ draft.powerRankings = (draft.participants || []).slice(); renderPanel(); }, true));
    box.appendChild(row);
    content.appendChild(box);
  } else if (section === 'saved'){
    box = sectionBox('SAVED SHOWS');
    row = el('div', 'display:flex;gap:8px;margin:8px 0;');
    row.appendChild(btn('SAVE THIS SHOW', K2.green, function(){ saveShow(draft); toast('Saved "' + draft.name + '".'); renderPanel(); }, true));
    row.appendChild(btn('NEW SHOW', K2.yellow, function(){ draft = blankShow(); simResults = null; renderPanel(); }, true));
    box.appendChild(row);
    row = el('div', 'display:flex;gap:8px;margin:8px 0;');
    var exBtn = btn('EXPORT .showprofile', K2.panelDark, function(){
      var csv = writeShowProfile(draft);
      var blob = new Blob([csv + '\r\n'], { type: 'text/plain' });
      var a = document.createElement('a'); a.href = URL.createObjectURL(blob);
      a.download = (draft.name || 'SHOW').replace(/[^A-Z0-9]+/gi, '_') + '.showprofile';
      document.body.appendChild(a); a.click(); a.remove();
      setTimeout(function(){ URL.revokeObjectURL(a.href); }, 5000);
    }, true);
    exBtn.style.border = '1px solid ' + K2.blue; exBtn.style.color = '#a8d8f0';
    row.appendChild(exBtn);
    var imBtn = btn('IMPORT .showprofile', K2.panelDark, function(){ fileInput.click(); }, true);
    imBtn.style.border = '1px solid ' + K2.blue; imBtn.style.color = '#a8d8f0';
    row.appendChild(imBtn);
    var fileInput = document.createElement('input'); fileInput.type = 'file'; fileInput.accept = '.showprofile,.txt'; fileInput.style.display = 'none';
    fileInput.onchange = function(){
      var f = fileInput.files && fileInput.files[0]; if (!f) return;
      var rd = new FileReader();
      rd.onload = function(){ try{
        draft = parseShowProfile(rd.result);
        saveShow(draft); applyShow(draft); simResults = null; renderPanel();
        toast('Imported: ' + draft.name);
      }catch(err){ toast('Import failed: ' + err.message); } };
      rd.readAsText(f); fileInput.value = '';
    };
    row.appendChild(fileInput);
    box.appendChild(row);
    var all = loadShows(), names = Object.keys(all);
    names.sort(function(a, b){ return (all[b].updatedAt || 0) - (all[a].updatedAt || 0); });
    if (!names.length) box.appendChild(el('p', 'color:' + K2.faint + ';margin-top:8px;', 'No saved shows yet — build one and save it here.'));
    names.forEach(function(id){
      var s = all[id];
      var srow = el('div', 'display:flex;gap:8px;align-items:center;margin:4px 0;background:' + K2.panelDark + ';padding:8px;border-radius:6px;' + (id === getActiveId() ? 'border:1px solid ' + K2.red + ';' : ''));
      var lbl = el('span', 'flex:1;min-width:0;', '');
      lbl.appendChild(el('div', 'font-weight:700;', s.name || 'UNTITLED'));
      lbl.appendChild(el('div', 'font-size:11px;color:' + K2.muted + ';', (s.brand || '') + ' · ' + arenaLabel(s.arenaKey) + ' · ' + (s.card || []).length + ' matches'));
      srow.appendChild(lbl);
      var ld = btn('LOAD', K2.panelDark, function(){ draft = JSON.parse(JSON.stringify(s)); simResults = null; section = 'details'; renderPanel(); });
      ld.style.border = '1px solid ' + K2.green; ld.style.color = K2.green;
      srow.appendChild(ld);
      var rn = btn('RUN', K2.red, function(){ runShow(s); });
      srow.appendChild(rn);
      var dl = el('button', 'background:none;border:none;color:#ff6a6a;cursor:pointer;font-size:16px;', '✕');
      dl.onclick = function(){ deleteShow(id); if (draft && draft.id === id) draft = blankShow(); renderPanel(); };
      srow.appendChild(dl);
      box.appendChild(srow);
    });
    content.appendChild(box);
  }
}
function openPanel(){ if (!enabled) return; renderPanel(); }
function closePanel(){ if (panel) panel.style.display = 'none'; }

/* ---------- floating entry button ---------- */
var fab = null;
try{
  fab = document.createElement('button');
  fab.textContent = 'CREATE-A-SHOW';
  fab.style.cssText = 'position:fixed;right:12px;bottom:64px;z-index:99999;background:#0a0a0ff0;border:1px solid #e31837;' +
    'color:#f5f5f7;font:bold 12px sans-serif;letter-spacing:1px;padding:10px 14px;border-radius:8px;cursor:pointer;box-shadow:0 4px 16px #000a, 0 0 12px rgba(227,24,55,0.35);';
  fab.onclick = function(){ if (panel && panel.style.display === 'block') closePanel(); else openPanel(); };
  document.body.appendChild(fab);
  if (!enabled) fab.style.display = 'none';
}catch(e){}

/* ---------- public API ---------- */
window.BANNON_CREATE_SHOW_2K26 = {
  SETS_2K19: SETS_2K19, mapping: mapping, mappedCount: function(){ return Object.keys(mapping).length; },
  mapK26To2K19: mapK26To2K19, setForProfile: setForProfile,
  blankShow: blankShow, loadShows: loadShows, saveShow: saveShow, deleteShow: deleteShow,
  parseShowProfile: parseShowProfile, writeShowProfile: writeShowProfile,
  rosterNames: rosterNames, titleList: titleList, trackList: trackList, arenaOptions: arenaOptions,
  applyShow: applyShow, runShow: runShow, runMatch: runMatch, simShow: simShow,
  generateCard: generateCard, applyTitlesToUniverse: applyTitlesToUniverse,
  rankOf: rankOf, rankedPool: rankedPool, syncRankings: syncRankings, pickByRank: pickByRank,
  open: openPanel, close: closePanel,
  isEnabled: function(){ return enabled; },
  setEnabled: function(v){
    enabled = !!v;
    try{ window.localStorage.setItem('bannon_2k26_shows', enabled ? '1' : '0'); }catch(e){}
    try{ if (fab) fab.style.display = enabled ? '' : 'none'; }catch(e){}
    if (!enabled) closePanel();
  },
  status: function(){
    return { enabled: enabled, shows: Object.keys(loadShows()).length, active: getActiveId(),
      mapped2K19: Object.keys(mapping).length, mapping: mapping,
      arenaBrick: !!window.BANNON_CREATE_ARENA_2K26, arena2KBrick: !!window.BANNON_ARENA_2K,
      roster: rosterNames().length, titles: titleList().length,
      panelOpen: !!(panel && panel.style.display === 'block') };
  }
};
try{ console.log('%c[BANNON_CREATE_SHOW_2K26] live — Create-A-Show (2K26 structure) + ' + Object.keys(mapping).length + ' K26 arenas on 2K19 geometry', 'color:#e31837'); }catch(e){}
})();
