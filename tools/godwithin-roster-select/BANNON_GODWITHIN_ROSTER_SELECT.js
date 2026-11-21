// ============================================================================================
// BANNON_GODWITHIN_ROSTER_SELECT — God Within: pick ANYBODY to be.
// At God Within start the player picks who to be — the WHOLE roster (ROSTER_ALL) plus ALL
// created-character slots (the 2K26 official limit of 200 CAW slots; empty slots are
// create-new entries). Picking a person starts God Within AS that person: their model, their
// stats, their storyline hook. The per-person storyline CONTENT is a later stream's job; this
// brick is the picker + the handoff of the chosen character into God Within state.
//
// How the handoff works (read before touching it):
//   1. The picker intercepts BANNON_GODWITHIN.start (the GOD WITHIN menu button's target).
//      With no persona chosen yet it opens the picker instead of starting; picking calls
//      beginAs(), which sets window.CAREER_ME + window.__godWithinPersona and re-enters
//      start() through the pass-through flag, so every other start wrapper (WE/DW's
//      pollers, LIFE's start) still runs, in whatever order the bricks loaded.
//   2. The God Within spine hard-codes its player as 'BANNON' (MATCH_SETUP.p1Name) — it
//      cannot be told who to be. So this brick ALSO wraps window.startFight: on a God
//      Within roam start (window.__godWithinRoam true, a pending persona, not a preview
//      build) it rewrites MATCH_SETUP.p1Name to the persona BEFORE fighters are built,
//      so the player fighter gets the persona's MOVESET_DB profile, fighterOptsFor look,
//      GLB model (applyCharModels) and attire (dressFighter) through the normal engine
//      path — no post-hoc re-skin. The rival slot (p2Name) is rewritten to the persona's
//      top universe rival when the universe has one. A CAW persona gets its stored
//      spec/shape applied to the player fighter after the build (the CAW editor's own
//      load pattern: shape, then applyFighterSpec).
//   3. The handoff is observable: window.CAREER_ME, window.__godWithinPersona (pending,
//      consumed by the startFight intercept), the saved lastPersona, and a
//      'bannon:godwithin:persona' CustomEvent carrying the persona (Stream 3 listens
//      for the per-person storyline). storylineHook(persona) is the hook descriptor.
//
// Reuses, never rebuilds: ROSTER_ALL (roster data), bannon_caw_list / bannon_caw_<name>
// (created-character storage), BANNON_PORTRAITS (in-game GLB-render portraits, same
// data-porbg + IntersectionObserver pattern as the pre-fight character select — which
// this brick does NOT touch), the CAW creator (#cawBtn) for empty slots.
//
// Kill switch: window.BANNON_GODWITHIN_ROSTER_SELECT_ENABLED = false (brick loads but
// stays inert: God Within starts exactly as before, as BANNON).
// Save: localStorage 'bannon_godwithin_roster_v1' (last persona + recent picks only).
// Phone-first: 412x915 viewport, thumb-scrollable grid, big touch targets, character
// images dominant (in-game model renders, never real-life photos).
// ============================================================================================
window.BANNON_GODWITHIN_ROSTER_SELECT = (function(){
  'use strict';
  var VERSION = '1.0.0';
  var KEY = 'bannon_godwithin_roster_v1';
  var MAX_CAW_SLOTS = 200; // 2K26 official CAW limit (PR #174 sweep)
  var CAW_LIST_KEY = 'bannon_caw_list';
  var CAW_PREFIX = 'bannon_caw_';
  function enabled(){ return window.BANNON_GODWITHIN_ROSTER_SELECT_ENABLED !== false; }

  // ── helpers: never throw, never assume a module exists ──────────────────────────────────────
  function gw(){ try{ return window.BANNON_GODWITHIN || null; }catch(e){ return null; } }
  function uni(){ try{ return window.BANNON_UNIVERSE || null; }catch(e){ return null; } }
  function fightersList(){ try{ return (typeof fighters !== 'undefined') ? fighters : window.fighters; }catch(e){ return null; } }
  function playerFighter(){ var fs=fightersList(); if(!fs) return null;
    for(var i=0;i<fs.length;i++){ if(fs[i] && fs[i].isPlayer) return fs[i]; }
    return fs[0] || null; }
  function feed(msg, type){ try{ if(window.addEvent) window.addEvent(msg, type || 'godwithin'); }catch(e){} }
  function toast(msg){ try{ if(window.toast) window.toast(msg); }catch(e){} }
  function hx(n){ return '#'+('000000'+((n||0)>>>0).toString(16)).slice(-6); }
  function esc(s){ return String(s==null?'':s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;'); }
  function porKey(name){ return String(name||'').toUpperCase().replace(/[^A-Z0-9_]/g,'_'); }

  // ── ROSTER + CAWS (read-only views over the existing stores) ────────────────────────────────
  function rosterList(){ try{ return (typeof window.ROSTER_ALL === 'function') ? (window.ROSTER_ALL() || []) : []; }catch(e){ return []; } }
  function cawNames(){ try{ var l=JSON.parse(window.localStorage.getItem(CAW_LIST_KEY) || '[]');
    return Array.isArray(l) ? l.filter(function(n){ return typeof n === 'string' && n; }) : []; }catch(e){ return []; } }
  function loadCaw(name){ try{ var raw=window.localStorage.getItem(CAW_PREFIX + name);
    if(!raw) return null; var d=JSON.parse(raw); return (d && typeof d === 'object') ? d : null; }catch(e){ return null; } }
  function cawList(){ return cawNames().map(function(n){ var d=loadCaw(n) || {};
    return { name:n, spec:d.spec||{}, shape:d.shape||{} }; }); }
  function slots(){ var used=cawNames().length;
    return { total:MAX_CAW_SLOTS, used:used, free:Math.max(0, MAX_CAW_SLOTS-used) }; }
  // The full pick list, in display order: the whole roster, then every created slot
  // (saved CAWs first, then one create-new entry per empty slot).
  function entries(){ var r=rosterList(), c=cawList(), s=slots();
    var out={ roster:r, caws:c, emptyCount:s.free, total:r.length + MAX_CAW_SLOTS };
    return out; }

  // ── PERSONA — one pickable person, roster / forged / created ────────────────────────────────
  function personaFor(key, kindHint){ if(!key) return null;
    var k=String(key);
    // Roster first (exact key, then case-insensitive — ROSTER_ALL keys are MOVESET_DB keys).
    var list=rosterList();
    for(var i=0;i<list.length;i++){ var e=list[i];
      if(e && (e.name===k || String(e.name).toUpperCase()===k.toUpperCase())){
        return { key:e.name, name:e.label||e.name, kind:e.forged?'forged':'roster',
          entry:e, stats:e.stats||null }; } }
    // Created characters (name-keyed storage; match the stored name, case-insensitively).
    var cs=cawList();
    for(var j=0;j<cs.length;j++){ if(String(cs[j].name).toUpperCase()===k.toUpperCase()){
      return { key:cs[j].name, name:cs[j].name, kind:'caw', entry:cs[j], stats:null }; } }
    return null; }
  function rivalOf(key){ try{ var U=uni(); if(!U || !U.rivalsOf || !U.get) return null;
    var u=U.get(); var rv=U.rivalsOf(u, key)||[];
    return (rv[0] && rv[0]!==key) ? rv[0] : null; }catch(e){ return null; } }
  // The storyline hook for a persona — the descriptor Stream 3 builds the per-person
  // storyline from. No storyline content lives here; this is the handoff shape.
  function storylineHook(persona){ if(!persona) return null;
    var e=persona.entry||{};
    var hook={ hookId:persona.kind+':'+persona.key, key:persona.key, kind:persona.kind,
      name:persona.name, faction:'Created', archetype:'freeAgent', canon:false, bio:'',
      rival:rivalOf(persona.key) };
    if(persona.kind!=='caw'){ hook.faction=e.faction||'Unaligned'; hook.archetype=e.archetype||'freeAgent';
      hook.canon=!!e.canon; hook.bio=e.bio||''; }
    else { hook.bio='A created wrestler. Their God Within story starts here.'; }
    return hook; }
  function fallbackStats(){ try{ var db=window.MOVESET_DB && window.MOVESET_DB.BANNON;
    if(db) return { hp:db.maxHp, stamina:db.stamina, chin:db.chin,
      speed:Math.round((db.speedMultiplier||1)*100), power:Math.round((db.powerMultiplier||1)*100) }; }catch(e){}
    return null; }

  // ── PERSISTENCE (last persona + recent picks only) ──────────────────────────────────────────
  function freshState(){ return { v:1, lastPersona:null, recent:[] }; }
  var S=null;
  function load(){ if(S) return S;
    try{ var raw=window.localStorage && window.localStorage.getItem(KEY);
      if(raw){ var p=JSON.parse(raw); if(p && p.v===1){ S=p; return S; } } }catch(e){}
    S=freshState(); return S; }
  function save(){ try{ if(window.localStorage) window.localStorage.setItem(KEY, JSON.stringify(load())); }catch(e){} return S; }
  function resetSave(){ S=freshState(); save(); return S; }
  function remember(persona){ var s=load();
    var rec={ key:persona.key, name:persona.name, kind:persona.kind, when:Date.now() };
    s.lastPersona=rec;
    s.recent=[rec].concat((s.recent||[]).filter(function(r){ return r.key!==rec.key; })).slice(0,5);
    save(); }
  function current(){ try{ if(window.__godWithinPersona) return window.__godWithinPersona; }catch(e){}
    var lp=load().lastPersona; return lp ? personaFor(lp.key) : null; }

  // ── PICKER UI (phone-first overlay; the pre-fight select is untouched) ──────────────────────
  var _root=null, _detail=null, _gridWrap=null, _search=null, _open=false, _mode='start',
      _selected=null, _filter='', _cardObs=null;
  var HIDE_IDS=['moveLibToggle','fbxImpToggle','topRightBtns','cawBtn','kb-hints','hud','mobileControls'];
  function setHud(disp){ HIDE_IDS.forEach(function(id){ var e=null;
    try{ e=document.getElementById(id); }catch(err){} if(e) e.style.display=disp; }); }
  function statBar(n, v, max){ var p=Math.max(4, Math.min(100, Math.round((v||0)/max*100)));
    return '<div style="display:flex;align-items:center;gap:6px;margin:2px 0;font-size:9px;color:#9a8abb;">'+
      '<span style="width:34px;letter-spacing:1px;">'+n+'</span>'+
      '<span style="flex:1;height:5px;background:#241a2e;border-radius:3px;overflow:hidden;">'+
      '<i style="display:block;height:100%;width:'+p+'%;background:linear-gradient(90deg,#ff5a2a,#ffb000);"></i></span></div>'; }
  function cardHTML(c, kind){ var key=porKey(c.name);
    var grad='linear-gradient(135deg,'+hx(c.col)+','+hx(c.accent)+')';
    var uri=null; try{ uri=window.BANNON_PORTRAITS?window.BANNON_PORTRAITS.get(c.name,0):null; }catch(e){}
    var tag=(kind==='caw')?'CAW':(c.forged?'FORGED':(c.canon?'CANON':''));
    var sel=(_selected && _selected.key===c.name);
    return '<div class="gwRpCard'+(sel?' gwRpSel':'')+'" data-pick="'+esc(c.name)+'" data-kind="'+kind+'"'+
      ' style="border-color:'+(sel?'#ffb000':'#3a2c44')+'">'+
      '<div class="gwRpSwatch" data-porbg="'+key+'" data-porgrad="'+grad+'"'+
      ' style="background-image:'+(uri?('url('+uri+'),'):'')+grad+'"></div>'+
      '<div class="gwRpNm">'+esc(String(c.name).replace(/_/g,' '))+'</div>'+
      '<div class="gwRpFc">'+esc(c.faction||(kind==='caw'?'Created':''))+'</div>'+
      (tag?'<div class="gwRpTag">'+tag+'</div>':'')+'</div>'; }
  function renderGrids(){ if(!_gridWrap) return;
    var ent=entries(), f=_filter.trim().toLowerCase();
    function match(c){ if(!f) return true;
      return String(c.name).toLowerCase().indexOf(f)>=0 ||
        String(c.faction||'').toLowerCase().indexOf(f)>=0 ||
        String(c.label||'').toLowerCase().indexOf(f)>=0; }
    var roster=ent.roster.filter(match);
    var caws=ent.caws.filter(function(c){ return match({ name:c.name, faction:'Created' }); });
    var h='<div class="gwRpSec">THE ROSTER · '+ent.roster.length+(f?' · '+roster.length+' match':'')+'</div><div class="gwRpGrid">';
    roster.forEach(function(c){ h+=cardHTML(c, c.forged?'forged':'roster'); });
    h+='</div>';
    var s=slots();
    h+='<div class="gwRpSec">CREATED CHARACTERS · '+s.used+' / '+MAX_CAW_SLOTS+
      (f?' · '+caws.length+' match':'')+'</div><div class="gwRpGrid">';
    caws.forEach(function(c){ var col=((c.spec&&c.spec.col)!=null)?c.spec.col:0x6a4ea5;
      var acc=((c.spec&&c.spec.accent)!=null)?c.spec.accent:0x2ad4c4;
      h+=cardHTML({ name:c.name, col:col, accent:acc, faction:'Created' }, 'caw'); });
    h+='</div>';
    if(!f){ // empty slots are create-new entries — one per free slot, compact tiles
      h+='<div class="gwRpSec">EMPTY SLOTS · '+s.free+' — TAP TO CREATE</div><div class="gwRpTiles">';
      for(var i=0;i<s.free;i++){ var n=s.used+i+1;
        h+='<div class="gwRpTile" data-create="'+n+'"><b>+ CREATE</b><span>SLOT '+n+'</span></div>'; }
      h+='</div>'; }
    h+='<div style="height:14px"></div>';
    _gridWrap.innerHTML=h;
    observeCards();
  }
  function observeCards(){ try{
    if(!window.IntersectionObserver || !window.BANNON_PORTRAITS || !BANNON_PORTRAITS.prioritise) return;
    if(!_cardObs) _cardObs=new IntersectionObserver(function(entries){ var names=[];
      entries.forEach(function(en){ if(en.isIntersecting && en.target.dataset && en.target.dataset.porname) names.push(en.target.dataset.porname); });
      if(names.length) BANNON_PORTRAITS.prioritise(names, 1);
    }, { root:_gridWrap, rootMargin:'220px' });
    _cardObs.disconnect();
    var cards=_gridWrap.querySelectorAll('[data-pick]');
    Array.prototype.forEach.call(cards, function(el){ el.dataset.porname=el.getAttribute('data-pick'); _cardObs.observe(el); });
  }catch(e){} }
  function renderDetail(){ if(!_detail) return;
    var p=_selected;
    if(!p){ _detail.style.display='none'; _detail.innerHTML=''; return; }
    var hook=storylineHook(p);
    var st=p.stats || (p.kind==='caw' ? fallbackStats() : null);
    var key=porKey(p.key), grad='linear-gradient(135deg,'+hx((p.entry&&p.entry.col)||0x6a4ea5)+','+hx((p.entry&&p.entry.accent)||0x2ad4c4)+')';
    var uri=null; try{ uri=window.BANNON_PORTRAITS?window.BANNON_PORTRAITS.get(p.key,2):null; }catch(e){}
    var h='<div style="display:flex;gap:10px;align-items:flex-start;">'+
      '<div data-porbg="'+key+'" data-porgrad="'+grad+'" style="flex:0 0 56px;width:56px;height:64px;border-radius:6px;border:1px solid #3a2c44;background-size:cover;background-position:center top;background-image:'+(uri?('url('+uri+'),'):'')+grad+'"></div>'+
      '<div style="flex:1;min-width:0;"><div style="font-size:17px;font-weight:bold;letter-spacing:1px;color:#fff;line-height:1.1;">'+esc(p.name.replace(/_/g,' '))+'</div>'+
      '<div style="font-size:10px;color:#c9a3ff;margin-top:2px;">'+esc(hook.faction)+' · '+esc(hook.archetype)+(hook.canon?' · CANON':'')+(p.kind==='caw'?' · CREATED':'')+'</div>'+
      '<div style="font-size:10px;color:#9a8abb;margin-top:3px;">'+esc(hook.bio||'')+
      (hook.rival?' <span style="color:#ff8a6a;">Rival: '+esc(hook.rival.replace(/_/g,' '))+'</span>':'')+'</div></div></div>';
    if(st) h+='<div style="margin-top:8px;">'+statBar('PWR',st.power,150)+statBar('SPD',st.speed,130)+
      statBar('CHIN',st.chin,130)+statBar('HP',st.hp,150)+
      (p.kind==='caw'?'<div style="font-size:9px;color:#9a8abb;margin-top:2px;">Standard profile — created characters fight on the base stats until their story grows them.</div>':'')+'</div>';
    h+='<button id="gwRpBegin" style="width:100%;margin-top:10px;padding:14px;border:none;border-radius:8px;'+
      'font:bold 16px system-ui,sans-serif;letter-spacing:2px;color:#1a0e06;cursor:pointer;'+
      'background:linear-gradient(90deg,#ffb000,#ff7a2a);">BE '+esc(p.name.replace(/_/g,' '))+' ▶</button>';
    _detail.innerHTML=h; _detail.style.display='block';
    var b=document.getElementById('gwRpBegin');
    if(b) b.addEventListener('click', function(){ beginAs(p); });
  }
  function renderLastPlayed(){ var lp=load().lastPersona; var el=null;
    try{ el=document.getElementById('gwRpLast'); }catch(e){}
    if(!el) return;
    if(!lp || !personaFor(lp.key)){ el.style.display='none'; el.innerHTML=''; return; }
    el.style.display='block';
    el.innerHTML='<span style="color:#ffd36a;">LAST TIME YOU WERE <b>'+esc(lp.name.replace(/_/g,' '))+'</b></span>'+
      '<button id="gwRpContinue" style="margin-left:auto;padding:9px 14px;border:none;border-radius:6px;'+
      'font:bold 12px system-ui,sans-serif;letter-spacing:1px;color:#1a0e06;cursor:pointer;'+
      'background:linear-gradient(90deg,#ffb000,#ff7a2a);">CONTINUE ▶</button>';
    var c=document.getElementById('gwRpContinue');
    if(c) c.addEventListener('click', function(){ beginAs(lp.key); });
  }
  function buildOverlay(){ if(_root) return _root;
    var css=document.createElement('style');
    css.textContent=[
      '#gwRosterPick{position:fixed;inset:0;z-index:99995;display:none;flex-direction:column;background:rgba(8,5,12,.97);font-family:system-ui,sans-serif;color:#e8d8c0}',
      '#gwRosterPick.show{display:flex}',
      '#gwRpHead{padding:12px 14px 8px;border-bottom:1px solid #3a2a40}',
      '#gwRpHead .t{font-size:20px;font-weight:bold;letter-spacing:3px;color:#ffb000}',
      '#gwRpHead .s{font-size:11px;color:#9a8abb;margin-top:2px}',
      '#gwRpSearch{width:100%;margin-top:10px;padding:11px 12px;font-size:16px;color:#fff;background:#1a1226;border:1px solid #543a5a;border-radius:8px;box-sizing:border-box}',
      '#gwRpLast{display:none;align-items:center;gap:8px;padding:10px 14px;background:#2a1a08;border-bottom:1px solid #6a4a1a;font-size:12px}',
      '#gwRpScroll{flex:1;overflow-y:auto;-webkit-overflow-scrolling:touch;overscroll-behavior:contain}',
      '.gwRpSec{padding:12px 14px 4px;font-size:11px;letter-spacing:2px;color:#c9a3ff;font-weight:bold}',
      '.gwRpGrid{display:grid;grid-template-columns:repeat(3,1fr);gap:8px;padding:6px 12px}',
      '.gwRpCard{position:relative;border:1px solid #3a2c44;border-radius:10px;padding:6px;cursor:pointer;background:linear-gradient(160deg,#1e1626,#140e1c);min-height:132px}',
      '.gwRpCard.gwRpSel{border-color:#ffb000!important;box-shadow:0 0 14px #ffb00055}',
      '.gwRpSwatch{width:100%;height:96px;border-radius:6px;background-size:cover;background-position:center top;margin-bottom:5px}',
      '.gwRpNm{font-size:11px;font-weight:bold;color:#fff;line-height:1.1;word-break:break-word}',
      '.gwRpFc{font-size:9px;color:#9a8abb;margin-top:2px}',
      '.gwRpTag{position:absolute;top:4px;right:4px;font-size:7px;padding:2px 4px;border-radius:3px;background:rgba(0,0,0,.65);color:#ffb000;letter-spacing:1px}',
      '.gwRpTiles{display:grid;grid-template-columns:repeat(4,1fr);gap:6px;padding:6px 12px}',
      '.gwRpTile{display:flex;flex-direction:column;align-items:center;justify-content:center;height:46px;border:1px dashed #543a5a;border-radius:8px;cursor:pointer;color:#c9a3ff;background:#140e1c}',
      '.gwRpTile b{font-size:10px;letter-spacing:1px}.gwRpTile span{font-size:8px;color:#9a8abb;margin-top:1px}',
      '#gwRpDetail{display:none;border-top:1px solid #6a4ea5;background:#140e1c;padding:10px 12px calc(env(safe-area-inset-bottom,0px) + 12px)}',
      '#gwRpClose{position:absolute;top:10px;right:12px;padding:8px 12px;background:rgba(12,8,18,.85);color:#a98;border:1px solid #543;border-radius:6px;cursor:pointer;font-size:12px}'
    ].join('\n');
    document.head.appendChild(css);
    var root=document.createElement('div'); root.id='gwRosterPick';
    root.innerHTML=
      '<div id="gwRpHead"><div class="t">👁 WHO ARE YOU?</div>'+
      '<div class="s">Pick anyone to be in God Within — the whole roster, or one of your created characters.</div>'+
      '<input id="gwRpSearch" type="search" placeholder="Search the roster…" autocomplete="off">'+
      '<button id="gwRpClose">✕ BACK</button></div>'+
      '<div id="gwRpLast"></div>'+
      '<div id="gwRpScroll"><div id="gwRpGrids"></div></div>'+
      '<div id="gwRpDetail"></div>';
    document.body.appendChild(root);
    _root=root;
    _gridWrap=document.getElementById('gwRpGrids');
    _detail=document.getElementById('gwRpDetail');
    _search=document.getElementById('gwRpSearch');
    // One delegated listener for the whole grid (the grid HTML is rebuilt on filter).
    root.addEventListener('click', function(ev){ var t=ev.target;
      try{
        var pick=t.closest?t.closest('[data-pick]'):null;
        if(pick){ select(pick.getAttribute('data-pick'), pick.getAttribute('data-kind')); return; }
        var mk=t.closest?t.closest('[data-create]'):null;
        if(mk){ openCreator(); return; }
      }catch(e){}
    });
    _search.addEventListener('input', function(){ _filter=_search.value||''; renderGrids(); });
    _search.addEventListener('keydown', function(ev){ if(ev.key==='Escape'){ close(true); } });
    document.getElementById('gwRpClose').addEventListener('click', function(){ close(true); });
    document.addEventListener('keydown', function(ev){ if(ev.key==='Escape' && _open) close(true); });
    return root;
  }
  function open(mode){ if(!enabled()) return false;
    _mode=(mode==='switch')?'switch':'start';
    try{ buildOverlay(); }catch(e){ return false; }
    _open=true; _filter=''; _selected=null;
    try{ if(_search) _search.value=''; }catch(e){}
    setHud('none');
    renderLastPlayed(); renderGrids(); renderDetail();
    _root.classList.add('show');
    try{ var sc=document.getElementById('gwRpScroll'); if(sc) sc.scrollTop=0; }catch(e){}
    return true; }
  function close(cancelled){ if(!_root) return false;
    _open=false;
    try{ _root.classList.remove('show'); }catch(e){}
    setHud('');
    // Cancelled at the door: put the menu back (the GOD WITHIN button hid it).
    // A switch-cancel just drops back into the roam that is already running.
    if(cancelled && _mode==='start'){ var G=gw();
      var active=false; try{ active=G&&G.isActive?!!G.isActive():false; }catch(e){}
      if(!active){ try{ if(typeof show==='function') show('mainMenu'); }catch(e){} } }
    return true; }
  function isOpen(){ return _open; }
  function select(key, kind){ var p=personaFor(key, kind);
    if(!p) return null; _selected=p; renderGrids(); renderDetail(); return p; }
  function openCreator(){ close(false);
    // Same door as the pre-fight select's CREATE button.
    var cb=null; try{ cb=document.getElementById('cawBtn'); }catch(e){}
    if(cb){ try{ cb.style.display=''; cb.click(); }catch(e){} }
    else toast('Create-a-wrestler is not available right now.');
    return true; }

  // ── HANDOFF — start God Within AS the chosen person ────────────────────────────────────────
  var _passThrough=false;
  function beginAs(keyOrPersona){ var p=(keyOrPersona && typeof keyOrPersona==='object')
      ? keyOrPersona : personaFor(keyOrPersona);
    if(!p) return { ok:false, reason:'no such person' };
    var G=gw(); if(!G || !G.start) return { ok:false, reason:'god within not loaded' };
    var persona={ key:p.key, name:p.name, kind:p.kind, stats:p.stats||null, hook:storylineHook(p) };
    try{ window.CAREER_ME=p.key; }catch(e){}           // LIFE / story / universe read this
    try{ window.__godWithinPersona=persona; }catch(e){} // the startFight intercept consumes this
    remember(p);
    try{ window.dispatchEvent(new CustomEvent('bannon:godwithin:persona', { detail:persona })); }catch(e){}
    feed('You are '+p.name.replace(/_/g,' ')+' now. God Within begins.', 'godwithin');
    var wasActive=false; try{ wasActive=G.isActive?!!G.isActive():false; }catch(e){}
    close(false);
    if(wasActive){ try{ G.stop(); }catch(e){} } // switch: end the old life before the new one
    _passThrough=true;
    try{ G.start(); }catch(e){ _passThrough=false; return { ok:false, reason:'start failed' }; }
    return { ok:true, persona:persona }; }

  // ── WRAPS — layer onto the shipped spine without touching its code ──────────────────────────
  function addBannerButton(){ try{
    var banner=document.getElementById('gwBanner'); if(!banner) return;
    if(document.getElementById('gwRosterSwitchBtn')) return;
    var b=document.createElement('button'); b.id='gwRosterSwitchBtn'; b.textContent='👤 WHO AM I';
    b.style.cssText='margin-left:6px;padding:4px 8px;background:#1a0e22;color:#ffd36a;border:1px solid #6a4ea5;border-radius:5px;cursor:pointer;font:bold 11px system-ui,sans-serif;';
    b.addEventListener('click', function(){ open('switch'); });
    banner.appendChild(b);
  }catch(e){} }
  function afterStart(){ try{ addBannerButton(); }catch(e){} }
  function wrapGodWithinStart(){ var G=gw(); if(!G || !G.start || G.start._gwRosterSelect) return false;
    var _orig=G.start;
    G.start=function(){ if(!enabled()) return _orig.apply(this, arguments);
      if(_passThrough){ _passThrough=false; var r=_orig.apply(this, arguments); afterStart(); return r; }
      var active=false; try{ active=G.isActive?!!G.isActive():false; }catch(e){}
      if(active){ var r2=_orig.apply(this, arguments); afterStart(); return r2; }
      open('start'); // no persona chosen for this entry — pick first, start on pick
      return false; };
    G.start._gwRosterSelect=true; return true; }
  function applyCawToFighter(persona){ var f=playerFighter(); if(!f) return false;
    var d=loadCaw(persona.key); if(!d) return false;
    try{ if(d.shape) f.shape=Object.assign({}, f.shape||{}, d.shape); }catch(e){}
    try{ if(window.applyFighterSpec) window.applyFighterSpec(f, d.spec||{}); }catch(e){}
    try{ if(typeof dressFighter==='function') dressFighter(f); }catch(e){}
    return true; }
  function wrapStartFight(){ if(typeof window.startFight!=='function' || window.startFight._gwRosterSelect) return false;
    var _orig=window.startFight;
    window.startFight=function(){ var persona=null, isGwEntry=false;
      try{
        // Only a God Within roam entry: the spine sets __godWithinRoam BEFORE this call,
        // the picker set a pending persona, and this is not a select-screen preview build.
        // Career / free roam set __godWithinRoam=false and never set a persona — untouched.
        persona=window.__godWithinPersona||null;
        isGwEntry=enabled() && !!persona && window.__godWithinRoam===true && !window.__PREVIEW_BUILD;
        if(isGwEntry && window.MATCH_SETUP){
          window.MATCH_SETUP.p1Name=persona.key; // the fighter is built AS the persona
          var rv=rivalOf(persona.key);           // …against THEIR rival, not BANNON's
          if(rv) window.MATCH_SETUP.p2Name=rv;
        }
      }catch(e){ isGwEntry=false; }
      var r=_orig.apply(this, arguments);
      try{ if(isGwEntry){
        window.__godWithinPersona=null; // single-use: consumed by this entry's build
        if(persona.kind==='caw') applyCawToFighter(persona);
      } }catch(e){}
      return r; };
    window.startFight._gwRosterSelect=true; return true; }

  // ── INIT ────────────────────────────────────────────────────────────────────────────────────
  var _inited=false;
  function init(){ if(_inited) return; _inited=true;
    wrapGodWithinStart(); wrapStartFight();
    // The spine loads before this brick (injected last), but retry once if it is late.
    if(!gw() || typeof window.startFight!=='function'){
      setTimeout(function(){ wrapGodWithinStart(); wrapStartFight(); }, 500); }
    try{ console.log('%c[BANNON_GODWITHIN_ROSTER_SELECT] v'+VERSION+' — pick anybody to be in God Within (kill switch: window.BANNON_GODWITHIN_ROSTER_SELECT_ENABLED=false)','color:#ffd36a'); }catch(e){} }
  function status(){ var s=slots();
    return { version:VERSION, enabled:enabled(), open:_open, mode:_mode,
      roster:rosterList().length, caws:s.used, cawSlots:s.total, cawFree:s.free,
      lastPersona:load().lastPersona, current:current(),
      modules:{ godwithin:!!gw(), universe:!!uni(),
        portraits:!!(window.BANNON_PORTRAITS), startFightWrapped:!!(window.startFight&&window.startFight._gwRosterSelect),
        godWithinWrapped:!!(gw()&&gw().start&&gw().start._gwRosterSelect) } }; }

  init();
  return { VERSION:VERSION, KEY:KEY, MAX_CAW_SLOTS:MAX_CAW_SLOTS,
    enabled:enabled, setEnabled:function(v){ window.BANNON_GODWITHIN_ROSTER_SELECT_ENABLED=!!v; },
    save:save, load:load, state:load, resetSave:resetSave, status:status,
    roster:rosterList, caws:cawList, slots:slots, entries:entries,
    personaFor:personaFor, storylineHook:storylineHook, rivalOf:rivalOf, current:current,
    open:open, close:close, isOpen:isOpen, select:select, beginAs:beginAs, openCreator:openCreator,
    applyCawToFighter:applyCawToFighter };
})();
