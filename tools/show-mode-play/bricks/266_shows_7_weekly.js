// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 266 of 274, 19469 chars, sha256 95d45690e5988857…
// DO NOT EDIT the body below; the harness loads it as-is.

(function(){
'use strict';
var CS = window.BANNON_CREATE_SHOW_2K26;
if (!CS){ try{ console.warn('[BANNON_SHOWS] Create-A-Show brick missing — shows inert'); }catch(e){} return; }

var LS_SEED = 'bannon_shows_seed';
var LS_TITLES = 'bannon_shows_titles_applied_v1';
var enabled = true;
try{ enabled = (window.localStorage.getItem(LS_SEED) !== '0'); }catch(e){}

/* ---------- the 7 shows (Book 5, Level 99) ---------- */
var SHOWS = [
  { id:'bannon_nwc', name:'MONDAY NIGHT NWC', brand:'NWC', day:'MONDAY', arenaKey:'NWC_2K',
    themeSong:'dx', slogan:'They fight for honor. We fight for equity.',
    color1:'#7a3ad0', color2:'#22ff88', graphics:'BANNON', gm:'CASSIAN_THORNE',
    participants:['FINXSSE','CASSIAN_THORNE','VIPER','ZEPHYR','GOLEM','TITAN','BRUTUS','KAGE'],
    matchCount:5,
    card:[
      {type:'Singles', a:'VIPER', b:'KAGE', title:'', main:false},
      {type:'Singles', a:'GOLEM', b:'BRUTUS', title:'', main:false},
      {type:'Ladder', a:'ZEPHYR', b:'TITAN', title:'', main:false},
      {type:'Last Man Standing', a:'CASSIAN_THORNE', b:'VIPER', title:'', main:false},
      {type:'Singles', a:'FINXSSE', b:'GOLEM', title:'NWC World', main:true}
    ],
    matchTable:{Singles:3, 'Tag Team':2, 'Triple Threat':0, 'Fatal 4-Way':0, Elimination:1, Ladder:2, Cage:1, 'Last Man Standing':2, 'Royal Rumble':0},
    titles:[{name:'NWC World', champion:'FINXSSE'}, {name:'NWC EVP Championship', champion:'FINXSSE'}],
    mitb:'VIPER',
    divisions:{'NWC World':['FINXSSE','CASSIAN_THORNE','TITAN','GOLEM','VIPER'],
      'NWC EVP Championship':['FINXSSE','ZEPHYR','KAGE','VIPER','BRUTUS']},
    powerRankings:['FINXSSE','CASSIAN_THORNE','TITAN','VIPER','GOLEM','ZEPHYR','KAGE','BRUTUS'] },
  { id:'bannon_slaughterhouse', name:'WEDNESDAY NIGHT SLAUGHTERHOUSE', brand:'STICKUP', day:'WEDNESDAY', arenaKey:'STICKUP_2K',
    themeSong:'cult', slogan:'Blood for the Martyr.',
    color1:'#ff2222', color2:'#1e1e1e', graphics:'BANNON', gm:'STICK_UP',
    participants:['STICK_UP','CAIN_ELIAS','SOMBRA_NEGRA','MORTUS','GOLEM','TITAN','BRUTUS','VIPER'],
    matchCount:5,
    card:[
      {type:'Singles', a:'MORTUS', b:'VIPER', title:'', main:false},
      {type:'Singles', a:'SOMBRA_NEGRA', b:'BRUTUS', title:'', main:false},
      {type:'Cage', a:'CAIN_ELIAS', b:'TITAN', title:'Blood Tithe Championship', main:false},
      {type:'Last Man Standing', a:'GOLEM', b:'MORTUS', title:'', main:false},
      {type:'Last Man Standing', a:'STICK_UP', b:'GOLEM', title:'STICKUP World', main:true}
    ],
    matchTable:{Singles:2, 'Tag Team':1, 'Triple Threat':0, 'Fatal 4-Way':0, Elimination:2, Ladder:1, Cage:2, 'Last Man Standing':3, 'Royal Rumble':0},
    titles:[{name:'STICKUP World', champion:'STICK_UP'}, {name:'Blood Tithe Championship', champion:'CAIN_ELIAS'}],
    mitb:'SOMBRA_NEGRA',
    divisions:{'STICKUP World':['STICK_UP','CAIN_ELIAS','GOLEM','TITAN','MORTUS'],
      'Blood Tithe Championship':['CAIN_ELIAS','MORTUS','SOMBRA_NEGRA','BRUTUS','VIPER']},
    powerRankings:['STICK_UP','CAIN_ELIAS','GOLEM','TITAN','MORTUS','SOMBRA_NEGRA','BRUTUS','VIPER'] },
  { id:'bannon_jpcw', name:'FRIDAY NIGHT JPCW', brand:'JPCW', day:'FRIDAY', arenaKey:'JPCW_2K',
    themeSong:'mars_japanese_denim', slogan:'We are the bone-breakers. We are the architects of pain.',
    color1:'#2c3e78', color2:'#33ccff', graphics:'BANNON', gm:'RONIN',
    participants:['RONIN','KAGE','ATLAS_VANCE','RED_CLOUD','ZEPHYR','TITAN','GOLEM','BRUTUS'],
    matchCount:5,
    card:[
      {type:'Singles', a:'ZEPHYR', b:'KAGE', title:'', main:false},
      {type:'Singles', a:'ATLAS_VANCE', b:'RED_CLOUD', title:'', main:false},
      {type:'Singles', a:'GOLEM', b:'BRUTUS', title:'', main:false},
      {type:'Singles', a:'ATLAS_VANCE', b:'TITAN', title:'JPCW Intercontinental Championship', main:false},
      {type:'Singles', a:'RONIN', b:'GOLEM', title:'JPCW World', main:true}
    ],
    matchTable:{Singles:4, 'Tag Team':2, 'Triple Threat':0, 'Fatal 4-Way':0, Elimination:1, Ladder:0, Cage:1, 'Last Man Standing':1, 'Royal Rumble':0},
    titles:[{name:'JPCW World', champion:'RONIN'}, {name:'JPCW Intercontinental Championship', champion:'ATLAS_VANCE'}],
    mitb:'KAGE',
    divisions:{'JPCW World':['RONIN','TITAN','GOLEM','ATLAS_VANCE','BRUTUS'],
      'JPCW Intercontinental Championship':['ATLAS_VANCE','KAGE','ZEPHYR','RED_CLOUD','TITAN']},
    powerRankings:['RONIN','ATLAS_VANCE','TITAN','GOLEM','KAGE','RED_CLOUD','ZEPHYR','BRUTUS'] },
  { id:'bannon_level99', name:'SATURDAY NIGHT LEVEL 99', brand:'SHINOBI', day:'SATURDAY', arenaKey:'SHINOBI_2K',
    themeSong:'dbz', slogan:'I am the meta. I am the frame rate.',
    color1:'#39ff14', color2:'#0a0a0a', graphics:'BANNON', gm:'KAGE',
    participants:['KAGE','TITAN','ZEPHYR','FINXSSE','VIPER','SOMBRA_NEGRA','GOLEM','BANNON'],
    matchCount:5,
    card:[
      {type:'Singles', a:'VIPER', b:'SOMBRA_NEGRA', title:'', main:false},
      {type:'Singles', a:'FINXSSE', b:'GOLEM', title:'', main:false},
      {type:'Ladder', a:'ZEPHYR', b:'VIPER', title:'Level 99 Championship', main:false},
      {type:'Singles', a:'TITAN', b:'BANNON', title:'', main:false},
      {type:'Cage', a:'KAGE', b:'TITAN', title:'SHINOBI World', main:true}
    ],
    matchTable:{Singles:3, 'Tag Team':1, 'Triple Threat':0, 'Fatal 4-Way':0, Elimination:1, Ladder:2, Cage:1, 'Last Man Standing':1, 'Royal Rumble':0},
    titles:[{name:'SHINOBI World', champion:'KAGE'}, {name:'Level 99 Championship', champion:'ZEPHYR'}],
    mitb:'FINXSSE',
    divisions:{'SHINOBI World':['KAGE','TITAN','BANNON','GOLEM','VIPER'],
      'Level 99 Championship':['ZEPHYR','FINXSSE','VIPER','SOMBRA_NEGRA','GOLEM']},
    powerRankings:['KAGE','TITAN','BANNON','ZEPHYR','FINXSSE','VIPER','GOLEM','SOMBRA_NEGRA'] },
  { id:'bannon_core', name:'SUNDAY NIGHT CORE UNLOCKED', brand:'BUC', day:'SUNDAY', arenaKey:'BANNON_2K',
    themeSong:'sickness', slogan:"You can't delete the root directory.",
    color1:'#ffcf33', color2:'#111111', graphics:'BANNON', gm:'MAIME',
    participants:['MAIME','KARMA','BANNON','SOLARIS_JUSTICE','QUEEN_TYNESHIA','ATLAS_VANCE','RED_CLOUD','RONIN'],
    matchCount:5,
    card:[
      {type:'Singles', a:'KARMA', b:'QUEEN_TYNESHIA', title:'', main:false},
      {type:'Singles', a:'ATLAS_VANCE', b:'RED_CLOUD', title:'', main:false},
      {type:'Singles', a:'SOLARIS_JUSTICE', b:'RONIN', title:'', main:false},
      {type:'Cage', a:'BANNON', b:'ATLAS_VANCE', title:'Core Unlocked Championship', main:false},
      {type:'Last Man Standing', a:'MAIME', b:'SOLARIS_JUSTICE', title:'BUC World', main:true}
    ],
    matchTable:{Singles:3, 'Tag Team':2, 'Triple Threat':0, 'Fatal 4-Way':0, Elimination:1, Ladder:1, Cage:2, 'Last Man Standing':1, 'Royal Rumble':0},
    titles:[{name:'BUC World', champion:'MAIME'}, {name:'Core Unlocked Championship', champion:'BANNON'}],
    mitb:'KARMA',
    divisions:{'BUC World':['MAIME','BANNON','SOLARIS_JUSTICE','QUEEN_TYNESHIA','RONIN'],
      'Core Unlocked Championship':['BANNON','ATLAS_VANCE','RED_CLOUD','KARMA','RONIN']},
    powerRankings:['MAIME','BANNON','SOLARIS_JUSTICE','QUEEN_TYNESHIA','ATLAS_VANCE','RONIN','KARMA','RED_CLOUD'] },
  { id:'bannon_iron', name:'MONDAY NIGHT IRON', brand:'IRONDOJO', day:'MONDAY', arenaKey:'IRONDOJO_2K',
    themeSong:'ceo_mindset', slogan:"We don't fight for ratings. We fight for rations.",
    color1:'#8895a5', color2:'#34495e', graphics:'BANNON', gm:'BRUTUS',
    participants:['BRUTUS','TITAN','GOLEM','CAIN_ELIAS','MORTUS','VIPER','KAGE','CASSIAN_THORNE'],
    matchCount:5,
    card:[
      {type:'Singles', a:'VIPER', b:'KAGE', title:'', main:false},
      {type:'Singles', a:'MORTUS', b:'CASSIAN_THORNE', title:'', main:false},
      {type:'Cage', a:'TITAN', b:'CAIN_ELIAS', title:'Iron Directorate Championship', main:false},
      {type:'Last Man Standing', a:'GOLEM', b:'MORTUS', title:'', main:false},
      {type:'Last Man Standing', a:'BRUTUS', b:'TITAN', title:'IRONDOJO World', main:true}
    ],
    matchTable:{Singles:2, 'Tag Team':1, 'Triple Threat':0, 'Fatal 4-Way':0, Elimination:1, Ladder:1, Cage:2, 'Last Man Standing':3, 'Royal Rumble':0},
    titles:[{name:'IRONDOJO World', champion:'BRUTUS'}, {name:'Iron Directorate Championship', champion:'TITAN'}],
    mitb:'CAIN_ELIAS',
    divisions:{'IRONDOJO World':['BRUTUS','TITAN','GOLEM','CAIN_ELIAS','MORTUS'],
      'Iron Directorate Championship':['TITAN','CAIN_ELIAS','GOLEM','VIPER','KAGE']},
    powerRankings:['BRUTUS','TITAN','CAIN_ELIAS','GOLEM','MORTUS','VIPER','KAGE','CASSIAN_THORNE'] },
  { id:'bannon_vogue', name:'WEDNESDAY NIGHT VOGUE', brand:'HOLLYWOOD', day:'WEDNESDAY', arenaKey:'HOLLYWOOD_2K',
    themeSong:'jeans', slogan:"Tonight we don't wrestle. We perform.",
    color1:'#d4af37', color2:'#111111', graphics:'BANNON', gm:'QUEEN_TYNESHIA',
    participants:['QUEEN_TYNESHIA','STICK_UP','CASSIAN_THORNE','SOMBRA_NEGRA','ZEPHYR','FINXSSE','KARMA','VIPER'],
    matchCount:5,
    card:[
      {type:'Singles', a:'ZEPHYR', b:'FINXSSE', title:'', main:false},
      {type:'Singles', a:'KARMA', b:'VIPER', title:'', main:false},
      {type:'Singles', a:'CASSIAN_THORNE', b:'SOMBRA_NEGRA', title:'Gallery Championship', main:false},
      {type:'Ladder', a:'STICK_UP', b:'ZEPHYR', title:'', main:false},
      {type:'Cage', a:'QUEEN_TYNESHIA', b:'STICK_UP', title:'HOLLYWOOD World', main:true}
    ],
    matchTable:{Singles:3, 'Tag Team':2, 'Triple Threat':0, 'Fatal 4-Way':0, Elimination:1, Ladder:1, Cage:1, 'Last Man Standing':1, 'Royal Rumble':0},
    titles:[{name:'HOLLYWOOD World', champion:'QUEEN_TYNESHIA'}, {name:'Gallery Championship', champion:'CASSIAN_THORNE'}],
    mitb:'STICK_UP',
    divisions:{'HOLLYWOOD World':['QUEEN_TYNESHIA','STICK_UP','CASSIAN_THORNE','FINXSSE','ZEPHYR'],
      'Gallery Championship':['CASSIAN_THORNE','SOMBRA_NEGRA','KARMA','VIPER','FINXSSE']},
    powerRankings:['QUEEN_TYNESHIA','CASSIAN_THORNE','STICK_UP','FINXSSE','ZEPHYR','SOMBRA_NEGRA','KARMA','VIPER'] }
];

/* ---------- logo registry cross-ref (PR #208) ----------
   The logos lane owns the images (assets/images/bannon_show_images.json,
   73 slots, 2K26-style 5-digit family blocks). Each show points at its
   brand's slots here — NO logo entries are duplicated into this brick.
   logoSlots() returns the slot IDs always; when the registry is loaded
   (window.BANNON_IMAGES, PR #208) it also resolves the file paths.
   Floor/wall exist only for the v1 flagships (BUC, SHINOBI, STICKUP). */
var LOGO_SLOTS = {
  bannon_nwc:            { brand:'NWC',       logo:20015, apron:20115, titantron:20215 },
  bannon_slaughterhouse: { brand:'STICKUP',   logo:20025, apron:20125, titantron:20225, floor:20315, wall:20415 },
  bannon_jpcw:           { brand:'JPCW',      logo:20014, apron:20114, titantron:20214 },
  bannon_level99:        { brand:'SHINOBI',   logo:20027, apron:20127, titantron:20227, floor:20314, wall:20414 },
  bannon_core:           { brand:'BUC',       logo:20011, apron:20111, titantron:20211, floor:20311, wall:20411 },
  bannon_iron:           { brand:'IRONDOJO',  logo:20019, apron:20119, titantron:20219 },
  bannon_vogue:          { brand:'HOLLYWOOD', logo:20026, apron:20126, titantron:20226 }
};
function logoSlots(showId){
  var e = LOGO_SLOTS[showId];
  if (!e) return null;
  var out = { showId: showId, brand: e.brand, registry: false,
    slots: { logo: e.logo, apron: e.apron, titantron: e.titantron },
    paths: { logo: null, apron: null, titantron: null } };
  if (e.floor != null){ out.slots.floor = e.floor; out.paths.floor = null; }
  if (e.wall != null){ out.slots.wall = e.wall; out.paths.wall = null; }
  try{
    var IM = (typeof window !== 'undefined') ? window.BANNON_IMAGES : null;
    if (IM && typeof IM.get === 'function'){
      out.registry = true;
      Object.keys(out.slots).forEach(function(surf){
        var rec = IM.get(out.slots[surf]);
        if (rec && rec.path) out.paths[surf] = rec.path;
      });
    }
  }catch(err){}
  return out;
}

/* ---------- validation (fail loud in the console, never ship a broken show) ---------- */
function validate(){
  var problems = [];
  var roster = {};
  try{ (CS.rosterNames() || []).forEach(function(n){ roster[n] = true; }); }catch(e){}
  var tracks = {};
  try{ (CS.trackList() || []).forEach(function(t){ tracks[t.id] = true; }); }catch(e){}
  SHOWS.forEach(function(s){
    if (!roster[s.gm]) problems.push(s.id + ': GM ' + s.gm + ' not on the roster');
    if (!tracks[s.themeSong]) problems.push(s.id + ': theme song ' + s.themeSong + ' not in the jukebox');
    (s.participants || []).forEach(function(n){ if (!roster[n]) problems.push(s.id + ': participant ' + n + ' not on the roster'); });
    (s.card || []).forEach(function(m, i){
      if (!roster[m.a] || !roster[m.b]) problems.push(s.id + ': card match ' + (i + 1) + ' has a non-roster wrestler');
      if ((s.participants || []).indexOf(m.a) < 0 || (s.participants || []).indexOf(m.b) < 0)
        problems.push(s.id + ': card match ' + (i + 1) + ' uses someone outside the show');
      if (m.title && !(s.titles || []).some(function(t){ return t.name === m.title; }))
        problems.push(s.id + ': card match ' + (i + 1) + ' defends a title the show does not have (' + m.title + ')');
    });
    if ((s.card || []).filter(function(m){ return m.main; }).length !== 1)
      problems.push(s.id + ': must have exactly one main event');
    (s.titles || []).forEach(function(t){
      if (t.champion && (s.participants || []).indexOf(t.champion) < 0)
        problems.push(s.id + ': champion ' + t.champion + ' is not a participant');
    });
    if (s.mitb && (s.participants || []).indexOf(s.mitb) < 0)
      problems.push(s.id + ': MITB holder ' + s.mitb + ' is not a participant');
    Object.keys(s.divisions || {}).forEach(function(t){
      if (!(s.titles || []).some(function(x){ return x.name === t; }))
        problems.push(s.id + ': division for a title the show does not have (' + t + ')');
      (s.divisions[t] || []).forEach(function(n){
        if ((s.participants || []).indexOf(n) < 0) problems.push(s.id + ': division ' + t + ' has non-participant ' + n);
      });
    });
    var pr = s.powerRankings || [];
    if (pr.length !== (s.participants || []).length)
      problems.push(s.id + ': power rankings must list every participant exactly once');
    pr.forEach(function(n){ if ((s.participants || []).indexOf(n) < 0) problems.push(s.id + ': ranking has non-participant ' + n); });
    /* logo registry cross-ref (PR #208): every show needs an entry, the
       brand must match, and each slot must sit in its 2K26 family block */
    var lg = LOGO_SLOTS[s.id];
    if (!lg) problems.push(s.id + ': no logo registry entry');
    else {
      if (lg.brand !== s.brand) problems.push(s.id + ': logo entry brand ' + lg.brand + ' != show brand ' + s.brand);
      if (!(lg.logo >= 20011 && lg.logo <= 20027)) problems.push(s.id + ': logo slot ' + lg.logo + ' outside the logo family');
      if (!(lg.apron >= 20111 && lg.apron <= 20127)) problems.push(s.id + ': apron slot ' + lg.apron + ' outside the apron family');
      if (!(lg.titantron >= 20211 && lg.titantron <= 20227)) problems.push(s.id + ': titantron slot ' + lg.titantron + ' outside the titantron family');
      if (lg.floor != null && !(lg.floor >= 20311 && lg.floor <= 20327)) problems.push(s.id + ': floor slot ' + lg.floor + ' outside the floor family');
      if (lg.wall != null && !(lg.wall >= 20411 && lg.wall <= 20427)) problems.push(s.id + ': wall slot ' + lg.wall + ' outside the wall family');
    }
  });
  return problems;
}

/* ---------- seed + titles ---------- */
function clone(o){ return JSON.parse(JSON.stringify(o)); }
function seed(){
  if (!enabled) return { seeded: [], skipped: SHOWS.map(function(s){ return s.id; }) };
  var problems = validate();
  if (problems.length){
    try{ console.error('[BANNON_SHOWS] seed REFUSED — invalid show data:\n' + problems.join('\n')); }catch(e){}
    return { seeded: [], skipped: [], problems: problems };
  }
  var all = {};
  try{ all = CS.loadShows() || {}; }catch(e){}
  var byName = {};
  Object.keys(all).forEach(function(k){ var n = (all[k] && all[k].name || '').toUpperCase(); if (n) byName[n] = true; });
  var hadActive = false;
  try{ hadActive = !!window.localStorage.getItem('bannon_create_show_2k26_active'); }catch(e){}
  var seeded = [], skipped = [];
  SHOWS.forEach(function(s){
    if (all[s.id] || byName[s.name.toUpperCase()]){ skipped.push(s.id); return; }
    var copy = clone(s); copy.updatedAt = Date.now();
    try{ CS.saveShow(copy); seeded.push(s.id); }catch(e){ skipped.push(s.id); }
  });
  /* first run: Monday Night NWC is the active show. saveShow() makes each
     saved show active in turn, so re-assert NWC AFTER the loop — only when
     nothing was active before seeding (never steal the player's active show). */
  try{
    if (seeded.length && !hadActive)
      window.localStorage.setItem('bannon_create_show_2k26_active', 'bannon_nwc');
  }catch(e){}
  if (seeded.length) applyTitles();
  return { seeded: seeded, skipped: skipped };
}
/* write every show's champions into the Universe — ONCE, fresh universe only */
function applyTitles(){
  try{
    if (window.localStorage.getItem(LS_TITLES) === '1') return { applied: false, reason: 'already applied' };
    var U = window.BANNON_UNIVERSE;
    if (!U || !U.get || !U.save) return { applied: false, reason: 'no universe' };
    var u = U.get();
    if (!u || u.week !== 1 || (u.history && u.history.length))
      return { applied: false, reason: 'universe already in progress — apply per show from the creator' };
    u.titles = u.titles || {};
    SHOWS.forEach(function(s){
      (s.titles || []).forEach(function(t){
        if (!t.name || !t.champion) return;
        u.titles[t.name] = t.champion;
        /* a fighter's .title is a single display field — a double champ
           (FINXSSE: NWC World + NWC EVP) shows the World title, which is
           listed first in every show's titles array, so only set it once */
        if (u.fighters && u.fighters[t.champion] && !u.fighters[t.champion].title)
          u.fighters[t.champion].title = t.name;
      });
    });
    U.save(u);
    window.localStorage.setItem(LS_TITLES, '1');
    return { applied: true };
  }catch(e){ return { applied: false, reason: String(e && e.message || e) }; }
}

/* ---------- public API ---------- */
window.BANNON_SHOWS = {
  SHOWS: SHOWS,
  list: function(){ return clone(SHOWS); },
  get: function(id){ var f = null; SHOWS.forEach(function(s){ if (s.id === id) f = s; }); return f ? clone(f) : null; },
  validate: validate, seed: seed, applyTitles: applyTitles, logoSlots: logoSlots,
  profiles: function(){
    var out = {};
    SHOWS.forEach(function(s){ try{ out[s.id] = CS.writeShowProfile(clone(s)); }catch(e){} });
    return out;
  },
  isEnabled: function(){ return enabled; },
  setEnabled: function(v){
    enabled = !!v;
    try{ window.localStorage.setItem(LS_SEED, enabled ? '1' : '0'); }catch(e){}
  },
  status: function(){
    var saved = {};
    try{ saved = CS.loadShows() || {}; }catch(e){}
    return { enabled: enabled, defined: SHOWS.length,
      seeded: SHOWS.filter(function(s){ return !!saved[s.id]; }).map(function(s){ return s.id; }),
      problems: validate() };
  }
};
var res = seed();
try{ console.log('%c[BANNON_SHOWS] live — ' + SHOWS.length + ' Bannon shows (seeded ' + (res.seeded || []).length + ', skipped ' + (res.skipped || []).length + ')', 'color:#ffcf33'); }catch(e){}
})();
