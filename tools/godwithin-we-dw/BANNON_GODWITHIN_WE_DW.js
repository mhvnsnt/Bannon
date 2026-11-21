// ============================================================================================
// BANNON_GODWITHIN_WE_DW — God Within: the WE v1.8.0 + Tekken 5 Devil Within foundation.
// ORIGINAL Bannon implementation. Nothing here is copied from the Wrestling Empire decompile or
// the Tekken 5 recomp — both are study/teardown references only (commercial code / no licence).
// What this brick does is wire the SYSTEMS those games proved, as Bannon's own code, on top of
// the modules that already ship: BANNON_GODWITHIN (roam spine), BANNON_LIFE (clock/needs/travel),
// BANNON_UNIVERSE (contracts/promos/rivalries), BANNON_LEGACY (training/meetings/court),
// BANNON_GODWITHIN_OPEN_WORLD (brawl/quest talk), BANNON_ENVIRONMENTS (places).
//
// Design references (facts, not code):
//   - Wrestling Empire v1.8.0 (MDickie): free-roam world builder, NPC schedules, contracts,
//     training stations, news/gossip, backstage rooms, vehicles, rentable houses.
//     Data: assets/data/godwithin/we-v180.json
//   - Tekken 5 Devil Within (PS2, 2005): 5-stage gauntlet, mob tables, Devil gauge transform,
//     combo Force, 7-aspect rank + gold formula, 40 Evil Symbol collectibles.
//     Data: assets/data/godwithin/devilwithin.json
//   - Full wiring map: docs/GOD_WITHIN_WE_DEVILWITHIN.md
//
// Kill switch: window.BANNON_GODWITHIN_WE_DW_ENABLED = false (brick loads but stays inert).
// Save: localStorage 'bannon_godwithin_v1' (gauge, form, gauntlet, symbols, houses, vehicles).
// ============================================================================================
window.BANNON_GODWITHIN_WE_DW = (function(){
  'use strict';
  var VERSION = '1.0.0';
  var KEY = 'bannon_godwithin_v1';
  function enabled(){ return window.BANNON_GODWITHIN_WE_DW_ENABLED !== false; }

  // ── helpers: never throw, never assume a module exists ──────────────────────────────────────
  function life(){ try{ return window.BANNON_LIFE || null; }catch(e){ return null; } }
  function uni(){ try{ return window.BANNON_UNIVERSE || null; }catch(e){ return null; } }
  function legacy(){ try{ return window.BANNON_LEGACY || null; }catch(e){ return null; } }
  function gw(){ try{ return window.BANNON_GODWITHIN || null; }catch(e){ return null; } }
  function ow(){ try{ return window.BANNON_GODWITHIN_OPEN_WORLD || null; }catch(e){ return null; } }
  function rpg(){ try{ return window.BANNON_RPG || null; }catch(e){ return null; } }
  function fightersList(){ try{ return (typeof fighters !== 'undefined') ? fighters : window.fighters; }catch(e){ return null; } }
  function me(){ try{ var L=life(); if(L && L.get) return (L.get().me || window.CAREER_ME || 'BANNON'); }catch(e){} return window.CAREER_ME || 'BANNON'; }
  function playerFighter(){ var fs=fightersList(); if(!fs) return null;
    for(var i=0;i<fs.length;i++){ if(fs[i] && fs[i].isPlayer && !fs[i]._lifeNpc) return fs[i]; }
    return fs[0] || null; }
  function inRoam(){ try{ return !!(window.__godWithinRoam || window.__universeRoam); }catch(e){ return false; } }
  function feed(msg, type){ try{ if(window.addEvent) window.addEvent(msg, type || 'godwithin'); }catch(e){} }
  function callout(msg){ try{ if(typeof announce === 'function') announce(msg); else feed(msg, 'godwithin'); }catch(e){ feed(msg, 'godwithin'); } }
  function clamp(v, a, b){ return Math.max(a, Math.min(b, v)); }

  // ── DATA (compact runtime tables; the full tables live in assets/data/godwithin/*.json) ─────
  // Devil Within stages: 4 sub-areas + boss room + save room each. Bannon env mapping is a v1
  // stand-in — real Devil Within geometry needs the Tekken 5 ISO (TK5DATA2), which is not in hand.
  var DW_STAGES = [
    { n:1, id:'lab_A', name:'Laboratory A', theme:'G Corp lab', boss:'Modified Gun Jack', bossId:'boss1', env:'ARENA', mobs:['Adam & Eve','JACK','JILL'] },
    { n:2, id:'lab_B', name:'Laboratory B', theme:'G Corp lab (child\'s room)', boss:'Clone-Heihachi', bossId:'boss2', env:'BACKSTAGE', mobs:['Adam & Eve','JACK','JILL','Duke','Regal'] },
    { n:3, id:'egy_A', name:'Egypt A', theme:'Aztec temple ruins', boss:'Ogre', bossId:'boss3', env:'CITY', mobs:['Adam & Eve','JACK','Duke','Bald Punk','Spike Punk','Brawler Punk','Higer','Karura','El Diablo'] },
    { n:4, id:'blu_A', name:'Blue Ruins A', theme:'Mystical grey/green ruins', boss:'Soul Sphere', bossId:'BossStage04', env:'JAIL', mobs:['Bald Punk','Spike Punk','Brawler Punk','Higer','Karura','El Diablo'], arenaBoss:true },
    { n:5, id:'blu_B', name:'Blue Ruins B', theme:'Same theme, harder', boss:'Ogre then True Ogre', bossId:'boss3+boss5', env:'GYM', mobs:['Bald Punk','Spike Punk','Brawler Punk','Higer','Karura','El Diablo'] }
  ];
  // Devil Within mobs: name -> {group, hp by level, fp by level, look}. HP/FP are the FAQ's numbers.
  var DW_MOBS = {
    'Adam & Eve':   { group:'Droids',         hp:[10,12,14,16], fp:[150,200,300,300], col:0xe8e8e8, accent:0x8899aa },
    'JACK':         { group:'JACKs',          hp:[14,17,20,23], fp:[150,200,300,300], col:0x1a1a22, accent:0xff77aa },
    'JILL':         { group:'JACKs',          hp:[10,12,13],    fp:[200,300,300],    col:0x222228, accent:0xcccccc },
    'Duke':         { group:'Super Soldiers', hp:[15,17],       fp:[200,300],         col:0x8a6a4a, accent:0xff2222 },
    'Regal':        { group:'Super Soldiers', hp:[20,23],       fp:[200,200],         col:0x6a5a4a, accent:0x886622 },
    'Bald Punk':    { group:'Ancients',       hp:[11,14,16],    fp:[400,400,500],     col:0x9a9a9a, accent:0xff6600 },
    'Spike Punk':   { group:'Ancients',       hp:[11,14,16],    fp:[400,400,500],     col:0x8a8aaa, accent:0xaa55ff },
    'Brawler Punk': { group:'Ancients',       hp:[17,21,24],    fp:[400,400,500],     col:0x7a5a5a, accent:0xff2222 },
    'Higer':        { group:'Ancients',       hp:[11,13],       fp:[400,500],         col:0xaaaaaa, accent:0xff2222 },
    'Karura':       { group:'Ancients',       hp:[17,20],       fp:[400,500],         col:0xaa9988, accent:0xff2222 },
    'El Diablo':    { group:'Ancients',       hp:[21,24],       fp:[500,500],         col:0x888888, accent:0xff2222 }
  };
  // Combo bonus: hits -> Force, paid when the combo ends (FAQ table).
  var DW_COMBO = [[5,10],[9,50],[20,150],[30,300],[40,600],[50,800],[60,1000],[70,1200],[80,1400],[90,1600],[100,1800]];
  // Rank multipliers: (Force + 5000) x multiplier = gold. Rows S..D, columns Easy..Very Hard.
  var DW_RANK_MULT = {
    S:{ Easy:2.4, Medium:3.4, Hard:4.0, 'Very Hard':4.6 },
    A:{ Easy:1.9, Medium:2.6, Hard:3.1, 'Very Hard':3.6 },
    B:{ Easy:1.5, Medium:2.0, Hard:2.4, 'Very Hard':2.8 },
    C:{ Easy:1.2, Medium:1.5, Hard:1.8, 'Very Hard':2.1 },
    D:{ Easy:1.0, Medium:1.2, Hard:1.4, 'Very Hard':1.6 }
  };
  // WE v1.8.0 contract clauses. The universe layer already wires salary/merchCut/creativeControl/
  // guaranteedWins/length/downside/signBonus — these are the REST of the WE clause set, added here
  // as negotiation options on top of it (HJMNFNHBABO.cs, study only).
  var WE_CLAUSES = [
    { id:'healthInsurance', name:'Health Insurance', desc:'The promotion covers medical costs from in-ring injury.' },
    { id:'noCompete', name:'No Compete', desc:'Cannot work for a rival promotion for a set period after leaving.' },
    { id:'ironClad', name:'Iron Clad', desc:'The contract cannot be broken or bought out early.' },
    { id:'enhancementTalent', name:'Enhancement Talent', desc:'Hired to lose — paid to put others over.' },
    { id:'favouredNations', name:'Favoured Nations', desc:'Pay and perks match the best deal anyone else on the roster has.' },
    { id:'immediateStart', name:'Immediate Start', desc:'Starts immediately, no waiting period.' },
    { id:'incentive', name:'Incentive', desc:'Bonuses for hitting targets (wins, titles, attendance).' },
    { id:'overtime', name:'Overtime', desc:'Extra pay for working beyond the contracted schedule.' },
    { id:'partTime', name:'Part Time', desc:'Works a reduced schedule — fewer dates, less pay.' },
    { id:'nepotism', name:'Nepotism', desc:'Family/friends get hired alongside the wrestler.' },
    { id:'winLossOnlyPay', name:'Win/loss-only pay', desc:'Pay only when booked to compete (or to win), no downside.' },
    { id:'championPromise', name:'Champion-booking promise', desc:'The promotion promises a title run as part of the deal.' }
  ];
  // WE gym stations (Manual): weights=strength, bag=skill, wall=agility, track=stamina.
  // Bannon's LEGACY stat names are strength/stamina/toughness/speed/charisma/technique, so
  // WE skill -> technique and WE agility -> speed. Each station drains health (WE rule).
  var WE_TRAINING = [
    { id:'weights', name:'Weights', weStat:'strength', stat:'strength', hours:2 },
    { id:'punchbag', name:'Punchbag', weStat:'skill', stat:'technique', hours:2 },
    { id:'wall', name:'Climbing wall', weStat:'agility', stat:'speed', hours:2 },
    { id:'track', name:'Track', weStat:'stamina', stat:'stamina', hours:2 }
  ];
  // WE v1.8.0 outside-world additions (Steam changelog, 19 Oct 2026) layered on the LIFE places.
  var WE_ZONES_V180 = [
    { id:'JUNCTION', name:'4-Way Junction', role:'STREET', note:'v1.8.0: the expanded outside world starts here.' },
    { id:'SUBURBS', name:'Suburbs', role:'STREET', note:'v1.8.0: houses in the suburbs.' },
    { id:'TRAILER_PARK', name:'Trailer Park', role:'STREET', note:'v1.8.0: rentable for less than a hotel.' }
  ];
  var WE_HOUSES = [
    { id:'house_suburbs', name:'Suburbs house', zone:'SUBURBS', rentPerWeek:60, note:'v1.8.0: rentable houses.' },
    { id:'house_trailer', name:'Trailer', zone:'TRAILER_PARK', rentPerWeek:35, note:'v1.8.0: cheaper than a hotel.' }
  ];
  var WE_VEHICLES = [
    { id:'bicycle', name:'Bicycle', timeMult:1.5, cost:0, note:'v1.8.0: free, slow.' },
    { id:'car', name:'Car', timeMult:0.6, cost:0, note:'v1.8.0: every type of car.' },
    { id:'van', name:'Van', timeMult:0.8, cost:0, note:'v1.8.0: the tour van.' }
  ];
  var PLANE_COST = 100; // v1.8.0: airport plane access $100.

  // ── PERSISTENCE (step 5) ────────────────────────────────────────────────────────────────────
  function freshState(){ return { v:1, gauge:0, form:'human', playthroughs:0, questsDone:[],
    symbols:[], gauntlet:{ unlocked:1, best:{}, clears:0 }, houses:[], vehicle:'bicycle',
    contracts:[], daemonHeat:0, camType:'mdickie' }; }
  var S = null;
  function load(){ if(S) return S;
    try{ var raw=window.localStorage && window.localStorage.getItem(KEY);
      if(raw){ var p=JSON.parse(raw); if(p && p.v===1){ S=p; return S; } } }catch(e){}
    S=freshState(); return S; }
  function save(){ try{ if(window.localStorage) window.localStorage.setItem(KEY, JSON.stringify(load())); }catch(e){} return S; }
  function resetSave(){ S=freshState(); save(); return S; }

  // ── DAEMON CORE (step 3) — the Devil gauge as the daemon-core template ─────────────────────
  // Fills from fighting and taking hits; full gauge transforms (1.5x damage, 2x Force, pushback
  // escape); health AND gauge drain while transformed; gauge resets per run. Devil Within §3.
  var GAUGE_MAX = 100;
  var _poll = null, _drain = null, _lastHp = null, _combatSince = 0;
  function gauge(){ return load().gauge; }
  function form(){ return load().form; }
  function gain(n, reason){ if(!enabled()) return gauge();
    var s=load(); var before=s.gauge; s.gauge=clamp(s.gauge+(n||0), 0, GAUGE_MAX);
    if(s.gauge>=GAUGE_MAX && before<GAUGE_MAX) feed('The daemon is ready — TRANSFORM. (Devil gauge full.)', 'godwithin');
    save(); return s.gauge; }
  function resetRun(){ var s=load(); s.gauge=0; if(s.form!=='human'){ s.form='human'; try{ window.BANNON_DAEMON_DMG_MULT=1; }catch(e){} } save(); }
  function transform(){ if(!enabled()) return { ok:false, reason:'disabled' };
    var s=load(); if(s.form==='daemon') return { ok:false, reason:'already transformed' };
    if(s.gauge<GAUGE_MAX) return { ok:false, reason:'gauge not full', gauge:s.gauge };
    s.form='daemon'; s.daemonHeat=(s.daemonHeat||0)+1; save();
    try{ window.BANNON_DAEMON_DMG_MULT=1.5; }catch(e){}
    // Transform-as-escape: push surrounding mobs away (Devil Within's transform pushback).
    var p=playerFighter(), pushed=0;
    if(p){ var fs=fightersList()||[];
      for(var i=0;i<fs.length;i++){ var f=fs[i]; if(!f || f===p) continue;
        var dx=(f.x||0)-p.x, dz=(f.z||0)-p.z, d=Math.hypot(dx,dz)||1;
        if(d<6){ var push=7/d; f.vx=(f.vx||0)+dx/d*push; f.vz=(f.vz||0)+dz/d*push; pushed++; } } }
    callout('THE DAEMON BREAKS THROUGH');
    feed('Daemon form: 1.5x damage, 2x Force — but health and gauge drain. Burn it on the boss.', 'godwithin');
    startDrain(); return { ok:true, pushed:pushed }; }
  function revert(){ var s=load(); if(s.form==='human') return { ok:false, reason:'already human' };
    s.form='human'; save(); try{ window.BANNON_DAEMON_DMG_MULT=1; }catch(e){} stopDrain();
    feed('Back to human form. The gauge keeps what is left of it.', 'godwithin'); return { ok:true }; }
  function startDrain(){ stopDrain();
    // Devil Within: health AND gauge drain slowly while transformed; Hellfire Blast drains faster.
    // Gauge drains here (ours); health drains only if the fighter exposes a writable hp field.
    _drain=setInterval(function(){ try{
      if(!enabled() || load().form!=='daemon'){ stopDrain(); return; }
      var s=load(); s.gauge=Math.max(0, s.gauge-2); // ~50s of daemon form on a full gauge
      var p=playerFighter();
      if(p){ var hpField=(typeof p.hp==='number')?'hp':(typeof p.health==='number')?'health':null;
        if(hpField){ var max=p.maxHp||p.maxHealth||100; p[hpField]=Math.max(1, p[hpField]-max*0.005); } }
      if(s.gauge<=0){ s.form='human'; try{ window.BANNON_DAEMON_DMG_MULT=1; }catch(e){} stopDrain();
        feed('The daemon fades — gauge empty.', 'godwithin'); }
      save(); }catch(e){} }, 1000); }
  function stopDrain(){ if(_drain){ clearInterval(_drain); _drain=null; } }
  // Gauge poller: fills the gauge from live combat without touching the combat loop.
  // - landing a KO on a hostile fighter: +20. - taking damage (hp drop): +8 per hit.
  // - standing in an active brawl (hostile near): +1 per tick. All read-only probes.
  function startPoller(){ if(_poll) return;
    _poll=setInterval(function(){ try{
      if(!enabled() || !inRoam()) return;
      var p=playerFighter(); if(!p) return;
      var hpField=(typeof p.hp==='number')?'hp':(typeof p.health==='number')?'health':null;
      if(hpField){ var hp=p[hpField];
        if(_lastHp!=null && hp<_lastHp) gain(8, 'took a hit');
        _lastHp=hp; }
      var fs=fightersList()||[], hostileNear=0;
      for(var i=0;i<fs.length;i++){ var f=fs[i]; if(!f || f===p) continue;
        var hostile=(f.opts&&f.opts.hostile)||f._dwMob||f._dwBoss;
        if(hostile){ var d=Math.hypot((f.x||0)-p.x,(f.z||0)-p.z); if(d<10) hostileNear++; } }
      if(hostileNear>0){ _combatSince++; gain(1, 'in combat'); }
      else _combatSince=0;
    }catch(e){} }, 500); }
  function stopPoller(){ if(_poll){ clearInterval(_poll); _poll=null; } _lastHp=null; }

  // ── HUB (step 1) — the canonical zone path + WE v1.8.0 outside world ────────────────────────
  // The LIFE exit graph already builds the world from roles; the hub is the GOD WITHIN path
  // through it: locker room -> arena -> parking lot -> street -> junction -> suburbs/trailer park.
  function hub(){ var L=life(); var places=[];
    try{ places=(L && L.places)?L.places():[]; }catch(e){}
    var byRole={}; places.forEach(function(p){ (byRole[p.role]=byRole[p.role]||[]).push(p); });
    function first(role){ return (byRole[role]||[])[0] || null; }
    var path=[
      { step:'locker room', place:first('BACKSTAGE') },
      { step:'arena', place:first('ARENA') },
      { step:'parking lot', place:first('PARKING') },
      { step:'street', place:first('STREET') },
      { step:'junction', place:first('JUNCTION') },
      { step:'suburbs', place:first('SUBURBS') },
      { step:'trailer park', place:first('TRAILER_PARK') }
    ];
    return { path:path, v180:WE_ZONES_V180, houses:WE_HOUSES, vehicles:WE_VEHICLES,
      note:'WE v1.8.0 zones resolve through BANNON_LIFE places when the world builder has them; ' +
           'missing roles fall back to the nearest STREET place.' }; }
  function goHub(id, opts){ var L=life(); if(!L || !L.goTo) return false;
    opts=opts||{};
    // Plane access costs $100 (WE v1.8.0) — the airport is a TRANSIT place.
    var p=null; try{ p=L.place?L.place(id):null; }catch(e){}
    if(p && p.role==='TRANSIT' && (opts.plane||/AIRPORT|PLANE/i.test(p.name||''))){
      try{ if(L.money && L.money()<PLANE_COST){ feed('Plane access is $'+PLANE_COST+'.', 'money'); return false; }
        if(L.spend) L.spend(PLANE_COST, 'Plane access'); }catch(e){} }
    // Vehicles change travel time (WE v1.8.0: cars/van/bicycle). LIFE.goTo takes opts.mins.
    var veh=WE_VEHICLES.filter(function(v){ return v.id===load().vehicle; })[0] || WE_VEHICLES[0];
    if(opts.mins==null){ var base=(p && p.role==='TRANSIT')?45:25; opts.mins=Math.round(base*veh.timeMult); }
    return L.goTo(id, opts); }
  function vehicles(){ return WE_VEHICLES.slice(); }
  function vehicle(){ return load().vehicle; }
  function setVehicle(id){ if(!WE_VEHICLES.some(function(v){ return v.id===id; })) return false;
    load().vehicle=id; save(); feed('Travelling by '+id+'.', 'godwithin'); return true; }
  function houses(){ return WE_HOUSES.slice(); }
  function rent(houseId){ var L=life(); if(!L) return { ok:false, reason:'no life module' };
    var h=WE_HOUSES.filter(function(x){ return x.id===houseId; })[0];
    if(!h) return { ok:false, reason:'no such house' };
    var s=load();
    if(s.houses.indexOf(houseId)>=0) return { ok:false, reason:'already rented' };
    try{ if(L.money && L.money()<h.rentPerWeek) return { ok:false, reason:'cannot afford rent', need:h.rentPerWeek };
      if(L.spend) L.spend(h.rentPerWeek, 'Rent: '+h.name); }catch(e){}
    s.houses.push(houseId); save();
    feed('Rented the '+h.name+' ($'+h.rentPerWeek+'/week). Cheaper than a hotel.', 'godwithin');
    return { ok:true, house:h }; }

  // ── POPULATED WORLD (step 2) — template dialogue + gossip + brawl teams ────────────────────
  // WE's dialogue engine (NEGAFEHECNL.cs) builds lines from LIVE data — names, belts, ratings,
  // contracts — not fixed scripts. Bannon already has BANNON_DIALOGUE + BANNON_STORY; this is
  // the roam-talk layer on top of them: every TALK line is filled from the universe right now.
  function uniFighter(name){ try{ var U=uni(); var u=U&&U.get&&U.get();
    return (u&&u.fighters&&u.fighters[name])||null; }catch(e){ return null; } }
  function templateLine(name){ var f=uniFighter(name);
    var promo=(f&&f.promo)||'the indies', title=(f&&f.title)||null;
    var ratingTxt=''; try{ var U=uni(); if(U&&U.rating&&f) ratingTxt='rated '+Math.round(U.rating(f)); }catch(e){}
    var heat=0; try{ var U2=uni(); if(U2&&U2.rivalry) heat=U2.rivalry(null, me(), name)||0; }catch(e){}
    var contract=''; try{ if(f&&f.contractWeeks!=null) contract=f.contractWeeks>0?('signed for '+f.contractWeeks+' more weeks'):('out of contract'); }catch(e){}
    var pool=[
      name+' is with '+promo+(title?(', holding the '+title):'')+'.',
      ratingTxt?('The bookers have '+name+' '+ratingTxt+'.'):('Nobody has '+name+' rated yet.'),
      heat>10?('You and '+name+' have real heat — '+heat+' on the rivalry board.'):('No history between you and '+name+' yet.'),
      contract?('Contract talk: '+name+' is '+contract+'.'):('Nobody knows what '+name+' is earning.')
    ];
    // WE news/gossip model (BFBKLJHKKGE.cs): the world talks about itself.
    var g=gossip(1)[0]; if(g) pool.push('Word around the locker room: '+g);
    return pool[Math.floor(Math.random()*pool.length)]; }
  function gossip(n){ n=n||3; var out=[];
    try{ var U=uni(); var u=U&&U.get&&U.get();
      if(u&&u.news&&u.news.length){ var news=u.news.slice(-12);
        for(var i=0;i<news.length && out.length<n;i++) out.push(news[news.length-1-i]); } }catch(e){}
    // Generated gossip from live rivalry data (WE's "A fight erupted backstage between" model).
    try{ var U2=uni(); if(U2&&U2.topFeuds){ var feuds=U2.topFeuds(null, 3);
      feuds.forEach(function(fd){ if(out.length<n && fd.pair&&fd.pair.length===2)
        out.push('A fight erupted backstage between '+fd.pair[0]+' and '+fd.pair[1]+' (heat '+fd.heat+').'); }); } }catch(e){}
    return out; }
  // Devil Within team rule: only figures of DIFFERENT teams can hit each other (player team 0).
  // Bannon's combat already skips _interferer/_eliminated bodies; this sets the team flags the
  // combat lane reads, and exposes canHit() so a hit-path guard can use it.
  function startBrawl(target){ if(!target) return false;
    var O=ow(); if(O&&O.initiateBrawl) O.initiateBrawl(target);
    var p=playerFighter(); if(p) p._dwTeam=0;
    target._dwTeam=1;
    // The target's allies join their team: same-promo, same-allegiance NPCs nearby.
    try{ var U=uni(); var fs=fightersList()||[];
      for(var i=0;i<fs.length;i++){ var f=fs[i]; if(!f||f===p||f===target||!f._lifeNpc) continue;
        var nm=(f.opts&&f.opts.name)||f.name; var tf=uniFighter(nm), uf=uniFighter((target.opts&&target.opts.name)||target.name);
        if(tf&&uf&&tf.promo===uf.promo&&tf.allegiance===uf.allegiance){ f._dwTeam=1; if(f.opts) f.opts.hostile=true; } } }catch(e){}
    // (The gauge gain lives in the initiateBrawl wrap — startBrawl calls the wrapped version,
    // so gaining here too would double-count.)
    return true; }
  function canHit(a, b){ if(!a||!b) return false;
    var ta=(a._dwTeam!=null)?a._dwTeam:0, tb=(b._dwTeam!=null)?b._dwTeam:0;
    return ta!==tb; }

  // ── BACKSTAGE AS SPACE (step 4) — rooms you walk into, props you use ───────────────────────
  // WE: Lockers, Punchbag, Announce Desk, Office. Bannon's LIFE_UI already gives place-aware
  // menu actions; these are the ROOM interactions — the gym stations train a real stat through
  // BANNON_LEGACY.train (per-stat, diminishing returns, injury risk) on top of LIFE.train's
  // time/energy/physical base, and the office runs a real meeting + contract offer.
  function rooms(){ var L=life(); var here=null; try{ here=L&&L.here?L.here():null; }catch(e){}
    var role=here?here.role:null;
    var out={ place:here?here.name:null, role:role, props:[] };
    if(role==='GYM'){ WE_TRAINING.forEach(function(t){ out.props.push({ id:t.id, room:'gym', name:t.name,
      desc:'Trains '+t.weStat+' (WE) / '+t.stat+' (Bannon). Drains health.' }); }); }
    if(role==='BACKSTAGE'){ out.props.push(
      { id:'lockers', room:'locker', name:'Lockers', desc:'Your gear and stock.' },
      { id:'punchbag', room:'locker', name:'Punchbag', desc:'Trains skill / technique. Drains health.' }); }
    if(role==='OFFICE'){ out.props.push(
      { id:'desk', room:'office', name:'Promoter desk', desc:'Meeting with the promoter — contracts live here.' },
      { id:'phone', room:'office', name:'Phone', desc:'Call a promoter about work.' }); }
    if(role==='ARENA'){ out.props.push(
      { id:'announce', room:'arena', name:'Announce desk', desc:'Sit at the desk. The show is yours to call.' }); }
    return out; }
  function interact(roomId, propId){ if(!enabled()) return { ok:false, reason:'disabled' };
    var L=life(); var who=me();
    // Gym stations: LIFE.train (time/energy/physical) + LEGACY.train (per-stat, WE mapping).
    var st=WE_TRAINING.filter(function(t){ return t.id===propId; })[0];
    if(st){ var here=null; try{ here=L&&L.here?L.here():null; }catch(e){}
      if(!here||(here.role!=='GYM'&&!(here.role==='BACKSTAGE'&&propId==='punchbag')))
        return { ok:false, reason:'no '+st.name+' here' };
      var base=false; try{ base=L.train?L.train(st.hours):false; }catch(e){}
      if(!base) return { ok:false, reason:'could not train here' };
      var r=null; try{ var Lg=legacy(); if(Lg&&Lg.train) r=Lg.train(who, st.stat); }catch(e){}
      // WE rule: training drains health and can weaken other stats — the health cost lands here.
      try{ var U=uni(); var u=U&&U.get&&U.get(); var f=u&&u.fighters&&u.fighters[who];
        if(f){ f.physical=Math.max(0,(f.physical!=null?f.physical:100)-2); if(U.save) U.save(u); } }catch(e){}
      if(r&&r.msg) feed(r.msg, 'godwithin');
      feed('Trained '+st.weStat+' at the '+st.name+' ('+st.hours+'h).', 'godwithin');
      return { ok:true, stat:st.stat, result:r }; }
    if(propId==='desk'||propId==='phone'){ // Office: a real meeting, then a contract offer.
      var m=null; try{ var Lg2=legacy(); if(Lg2&&Lg2.rollMeetings) m=Lg2.rollMeetings(); }catch(e){}
      var offer=contractOffer();
      if(offer&&offer.offer) feed('The promoter slides a contract across the desk. '+offer.summary, 'godwithin');
      return { ok:true, meeting:m, contract:offer }; }
    if(propId==='lockers'){ var stock=[]; try{ stock=L&&L.stock?L.stock():[]; }catch(e){}
      feed('Lockers: '+(stock.length?stock.map(function(s){ return s.name; }).join(', '):'just your gear.'), 'godwithin');
      return { ok:true, stock:stock }; }
    if(propId==='announce'){ feed('You take the announce desk. The crowd is yours.', 'godwithin'); return { ok:true }; }
    return { ok:false, reason:'no such prop' }; }
  // Contract offer in the world: the universe's negotiate() with the full WE clause set on top.
  function contractOffer(promoName){ var U=uni(); if(!U||!U.demands) return null;
    var who=me(); var d=null; try{ var uu=U.get&&U.get(); d=U.demands(uu, who); }catch(e){}
    if(!d) return null;
    var promo=promoName||(function(){ try{ var u=U.get&&U.get(); var f=u&&u.fighters&&u.fighters[who];
      return (f&&f.promo)||'Bannon Wrestling'; }catch(e){ return 'Bannon Wrestling'; } })();
    var clauses=WE_CLAUSES.slice(0, 3).map(function(c){ return c.name; }); // the promoter leads with three
    var summary='Offer from '+promo+': $'+(d.salary||0)+'/week, '+d.length+' weeks'+
      (d.creativeControl?', creative control':'')+', downside $'+(d.downside||0)+
      '. Clauses on the table: '+clauses.join(', ')+'.';
    return { promo:promo, demand:d, clauses:WE_CLAUSES, offer:{ salary:d.salary, merchCut:d.merchCut,
      creativeControl:d.creativeControl, guaranteedWins:d.guaranteedWins, length:d.length,
      signBonus:d.signBonus }, summary:summary }; }
  function signContract(promoName, offer){ var U=uni(); if(!U||!U.negotiate) return { ok:false, reason:'no universe' };
    var who=me(); var res=null;
    try{ res=U.negotiate(null, who, promoName, offer); }catch(e){ return { ok:false, reason:'negotiation failed' }; }
    if(res&&res.accept){ var s=load(); s.contracts.push({ promo:promoName, when:Date.now(), offer:offer }); save();
      feed(who+' SIGNED with '+promoName+'.', 'godwithin'); return { ok:true, result:res }; }
    return { ok:false, result:res }; }

  // ── THE GAUNTLET (Devil Within run) — 5 stages, mobs, boss, rank, rewards ──────────────────
  // Devil Within's structure, as Bannon's own mode: each stage is 4 sub-areas of mobs + a boss
  // room + a save room. Mobs spawn as Fighter bodies through the same path BANNON_LIFE uses
  // (new Fighter -> dressFighter -> fighters.push), wearing the DW mob colours from the FAQ's
  // appearance table. They are STAND-INS: real Devil Within models need the Tekken 5 ISO.
  // DW HP is tiny (10-24); Bannon's scale is ~100, so mob HP is DW HP x HP_SCALE (documented).
  var HP_SCALE = 5;
  var G = null; // live gauntlet run
  var _gauntletPoll = null;
  function stages(){ return DW_STAGES.map(function(s){ return { n:s.n, id:s.id, name:s.name,
    theme:s.theme, boss:s.boss, env:s.env, arenaBoss:!!s.arenaBoss }; }); }
  function gauntletState(){ return G ? { stage:G.stage.n, subArea:G.subArea, force:G.force,
    combo:G.combo, comboMax:G.comboMax, kos:G.kos, spawned:G.spawned, damageTaken:G.damageTaken,
    retries:G.retries, bossUp:!!G.bossUp, startedAt:G.startedAt } : null; }
  function spawnMob(name, level){ var fs=fightersList(); if(!fs) return null;
    var def=DW_MOBS[name]; if(!def) return null;
    var lv=clamp(level||1, 1, def.hp.length);
    try{
      var o={}; try{ if(typeof fighterOptsFor==='function') o=fighterOptsFor(name)||{}; }catch(e){}
      var f=new Fighter(false, { col:o.col||def.col, accent:o.accent||def.accent,
        skin:o.skin||0xc89878, name:name+' Lv'+lv, style:o.style||'brawler' });
      f._lookKey=name; f.isPlayer=false; f._dwMob={ name:name, level:lv, dwHp:def.hp[lv-1], fp:def.fp[lv-1] };
      f._dwTeam=1; f._interferer=false; f._eliminated=false;
      if(f.opts) f.opts.hostile=true;
      var a=Math.random()*Math.PI*2, r=5+Math.random()*8;
      f.x=Math.cos(a)*r; f.z=Math.sin(a)*r;
      if(typeof f.hp==='number'){ f.hp=def.hp[lv-1]*HP_SCALE; f.maxHp=f.hp; }
      else if(typeof f.health==='number'){ f.health=def.hp[lv-1]*HP_SCALE; f.maxHealth=f.health; }
      try{ if(f._autoZoneFromPosition) f._autoZoneFromPosition(); }catch(e){}
      fs.push(f);
      try{ if(typeof dressFighter==='function') dressFighter(f); }catch(e){}
      try{ if(typeof applyCharModels==='function') applyCharModels(); }catch(e){}
      return f;
    }catch(e){ return null; } }
  function spawnBoss(stage){ var fs=fightersList(); if(!fs) return null;
    // Stage 4's boss is an ARENA, not a character (Devil Within: no boss4). It is a wave round:
    // the gauntlet spawns extra mobs instead of a boss body. See startGauntlet's arenaBoss path.
    if(stage.arenaBoss) return null;
    try{
      var f=new Fighter(false, { col:0x331111, accent:0xff3300, skin:0x8a5a3a,
        name:stage.boss, style:'monster' });
      f._lookKey=stage.boss; f.isPlayer=false; f._dwBoss={ stage:stage.n, name:stage.boss };
      f._dwTeam=1; f._interferer=false; f._eliminated=false;
      if(f.opts) f.opts.hostile=true;
      f.x=0; f.z=-8;
      var bossHp=(120+stage.n*40)*HP_SCALE/5; // bosses are big: 160-320 Bannon HP
      if(typeof f.hp==='number'){ f.hp=bossHp; f.maxHp=bossHp; }
      else if(typeof f.health==='number'){ f.health=bossHp; f.maxHealth=bossHp; }
      try{ if(f._autoZoneFromPosition) f._autoZoneFromPosition(); }catch(e){}
      fs.push(f);
      try{ if(typeof dressFighter==='function') dressFighter(f); }catch(e){}
      return f;
    }catch(e){ return null; } }
  function startGauntlet(stageIdx, difficulty){ if(!enabled()) return { ok:false, reason:'disabled' };
    var s=load();
    stageIdx=stageIdx||1;
    if(stageIdx<1||stageIdx>5) return { ok:false, reason:'no such stage' };
    if(stageIdx>(s.gauntlet.unlocked||1)) return { ok:false, reason:'stage locked', unlocked:s.gauntlet.unlocked };
    var stage=DW_STAGES[stageIdx-1];
    difficulty=difficulty||'Medium';
    if(!DW_RANK_MULT.S[difficulty]) difficulty='Medium';
    endGauntlet(true);
    resetRun(); // Devil Within: the gauge empties after each stage — burn it on the boss.
    G={ stage:stage, difficulty:difficulty, subArea:1, force:0, combo:0, comboMax:0,
      kos:0, spawned:0, damageTaken:0, retries:0, bossUp:false, bossSpawned:false,
      startedAt:Date.now(), bossStartedAt:0, lastHitAt:0, mobsAlive:[] };
    // Travel to the stage's env (the v1 stage->env mapping; real DW geometry needs the ISO).
    try{ var L=life(); if(L&&L.places){ var pls=L.places();
      var dest=pls.filter(function(p){ return p.role===stage.env; })[0];
      if(dest&&L.goTo) L.goTo(dest.id); } }catch(e){}
    try{ window.matchActive=true; }catch(e){}
    spawnWave();
    feed('DEVIL WITHIN — Stage '+stage.n+': '+stage.name+'. '+stage.theme+'.', 'godwithin');
    callout('STAGE '+stage.n+' — '+stage.name.toUpperCase());
    startGauntletPoll();
    return { ok:true, stage:stage.n, name:stage.name, difficulty:difficulty }; }
  function spawnWave(){ if(!G) return 0;
    var stage=G.stage, count=0;
    if(G.subArea<=4){
      // A sub-area of mobs: 3 + stage number, level scales with stage + sub-area.
      var n=3+stage.n, lv=clamp(1+Math.floor((stage.n-1+G.subArea-1)/2), 1, 4);
      for(var i=0;i<n;i++){ var name=stage.mobs[Math.floor(Math.random()*stage.mobs.length)];
        var f=spawnMob(name, lv); if(f){ G.mobsAlive.push(f); G.spawned++; count++; } }
      feed('Sub-area '+G.subArea+'/4 — '+count+' hostiles.', 'godwithin');
    } else if(!G.bossSpawned){
      G.bossSpawned=true; G.bossUp=true; G.bossStartedAt=Date.now();
      if(stage.arenaBoss){
        // Soul Sphere: the arena itself is the boss — waves of Ancients + a survival count.
        var waves=4+stage.n;
        for(var k=0;k<waves;k++){ var mn=stage.mobs[Math.floor(Math.random()*stage.mobs.length)];
          var mf=spawnMob(mn, 3); if(mf){ G.mobsAlive.push(mf); G.spawned++; count++; } }
        feed('SOUL SPHERE — the arena itself turns on you. Destroy the waves.', 'godwithin');
      } else {
        var b=spawnBoss(stage); if(b){ G.mobsAlive.push(b); G.spawned++; count++; }
        feed('BOSS — '+stage.boss+'.', 'godwithin');
        callout('BOSS — '+stage.boss.toUpperCase());
      }
    }
    return count; }
  function startGauntletPoll(){ stopGauntletPoll();
    _gauntletPoll=setInterval(function(){ try{
      if(!G) { stopGauntletPoll(); return; }
      var p=playerFighter();
      // Track damage taken (read-only probe; Devil-form drain counts, per the FAQ).
      if(p){ var hf=(typeof p.hp==='number')?'hp':(typeof p.health==='number')?'health':null;
        if(hf){ if(G._lastHp!=null && p[hf]<G._lastHp) G.damageTaken+=(G._lastHp-p[hf]); G._lastHp=p[hf]; } }
      // Combo window: 2.5s between KOs keeps the chain (Devil Within: combos chain across mobs).
      if(G.combo>0 && Date.now()-G.lastHitAt>2500){
        var bonus=comboBonus(G.combo); if(bonus>0){ G.force+=bonus; feed('Combo x'+G.combo+' — +'+bonus+' Force.', 'godwithin'); }
        G.combo=0; }
      // Sweep the dead: a mob is down when its hp field hits 0 or it left the fighters list.
      var fs=fightersList()||[];
      var alive=[];
      for(var i=0;i<G.mobsAlive.length;i++){ var m=G.mobsAlive[i];
        var gone=fs.indexOf(m)<0;
        var dead=false;
        if(!gone){ if(typeof m.hp==='number'&&m.hp<=0) dead=true;
          else if(typeof m.health==='number'&&m.health<=0) dead=true;
          else if(m._eliminated&&m._dwMob) dead=true; }
        if(gone||dead){ onMobDown(m); } else alive.push(m); }
      G.mobsAlive=alive;
      if(G.mobsAlive.length===0){
        if(G.subArea<4){ G.subArea++; spawnWave(); }
        else if(!G.bossSpawned){ G.subArea=5; spawnWave(); }
        else { clearStage(); } }
    }catch(e){} }, 500); }
  function stopGauntletPoll(){ if(_gauntletPoll){ clearInterval(_gauntletPoll); _gauntletPoll=null; } }
  function onMobDown(m){ if(!G) return;
    G.kos++;
    G.combo++; G.comboMax=Math.max(G.comboMax, G.combo); G.lastHitAt=Date.now();
    var fp=150;
    if(m._dwMob) fp=m._dwMob.fp;
    else if(m._dwBoss) fp=1000;
    if(load().form==='daemon') fp*=2; // Devil Within: kill in Devil form for 2x Force.
    G.force+=fp;
    gain(20, 'KO'); // a KO fills the gauge hard — the daemon feeds on it.
    // Loot: gold + life items scale with enemy level (Devil Within §5).
    try{ var L=life(); if(L&&L.earn&&m._dwMob) L.earn(Math.round(m._dwMob.fp/10), 'Loot'); }catch(e){}
    if(m._dwBoss){ G.bossUp=false; } }
  function comboBonus(hits){ var b=0;
    for(var i=0;i<DW_COMBO.length;i++){ if(hits>=DW_COMBO[i][0]) b=DW_COMBO[i][1]; }
    return b; }
  function clearStage(){ if(!G) return null;
    var now=Date.now();
    var stats={ stage:G.stage.n, difficulty:G.difficulty, clearTimeSec:Math.round((now-G.startedAt)/1000),
      force:G.force, comboMax:G.comboMax, kos:G.kos, spawned:G.spawned,
      koRate:G.spawned>0?Math.round(100*G.kos/G.spawned):0, damageTaken:Math.round(G.damageTaken),
      bossTimeSec:G.bossStartedAt?Math.round((now-G.bossStartedAt)/1000):0, retries:G.retries };
    var res=rankRun(stats);
    var s=load();
    s.gauntlet.clears=(s.gauntlet.clears||0)+1;
    s.gauntlet.unlocked=Math.max(s.gauntlet.unlocked||1, Math.min(5, G.stage.n+1));
    var prev=s.gauntlet.best[G.stage.n];
    if(!prev||rankValue(res.overall)>rankValue(prev.overall)) s.gauntlet.best[G.stage.n]=res;
    if(G.stage.n===5){ s.playthroughs=(s.playthroughs||0)+1; // Evil Symbols appear on playthrough 2+
      feed('DEVIL WITHIN CLEARED. Playthrough '+(s.playthroughs)+'. Evil Symbols now appear.', 'godwithin'); }
    save();
    try{ var R=rpg(); if(R&&R.grantXP) R.grantXP(me(), 200*G.stage.n); }catch(e){}
    try{ var L=life(); if(L&&L.earn) L.earn(res.gold, 'Stage clear — rank '+res.overall); }catch(e){}
    callout('STAGE CLEAR — RANK '+res.overall);
    feed('Stage '+G.stage.n+' clear: '+res.overall+' rank. Force '+stats.force+' + 5,000 x '+res.multiplier+' = '+res.gold+' gold.', 'godwithin');
    var out={ stats:stats, rank:res };
    G=null; stopGauntletPoll();
    return out; }
  function endGauntlet(silent){ if(G&&!silent){ feed('Gauntlet abandoned at stage '+G.stage.n+'.', 'godwithin'); }
    // Despawn gauntlet mobs (leave LIFE NPCs alone).
    try{ var fs=fightersList()||[];
      for(var i=fs.length-1;i>=0;i--){ var f=fs[i];
        if(f&&(f._dwMob||f._dwBoss)){ try{ if(typeof scene!=='undefined'){ if(f.root) scene.remove(f.root); if(f.shadow) scene.remove(f.shadow); if(f.model) scene.remove(f.model); } }catch(e){} fs.splice(i,1); } } }catch(e){}
    G=null; stopGauntletPoll(); return true; }
  // ── RANK (Devil Within §6) — 7 aspects, each ranked, feeding an overall rank ───────────────
  // The FAQ does not publish per-stage S standards, so the aspect thresholds below are TUNABLE
  // Bannon defaults, labelled as such — the FORMULA ((Force + 5,000) x multiplier = gold) and the
  // multiplier table are the real Devil Within numbers. Each retry drops one overall rank.
  var RANK_ORDER=['D','C','B','A','S'];
  function rankValue(r){ return RANK_ORDER.indexOf(r); }
  function rankRun(stats){ stats=stats||{};
    var st=stats.stage||1, diff=stats.difficulty||'Medium';
    var timeS=240*st, forceS=8000+4000*(st-1);
    function aspect(v, s, a, b, c){ return v<=s?'S':v<=a?'A':v<=b?'B':v<=c?'C':'D'; }
    function aspectHi(v, s, a, b, c){ return v>=s?'S':v>=a?'A':v>=b?'B':v>=c?'C':'D'; }
    var r={};
    r.clearTime=aspect(stats.clearTimeSec||9999, timeS, timeS*1.5, timeS*2.25, timeS*3.25);
    r.force=aspectHi(stats.force||0, forceS, forceS*0.7, forceS*0.5, forceS*0.3);
    r.comboMax=aspectHi(stats.comboMax||0, 30, 20, 10, 5);
    r.koRate=aspectHi(stats.koRate||0, 100, 90, 75, 50);
    r.totalDamage=aspect(stats.damageTaken||0, 0, 10, 25, 50);
    r.bossBattle=aspect(stats.bossTimeSec||9999, 60, 90, 150, 240);
    r.retry=(stats.retries||0)===0?'S':'D';
    var sum=0, n=0;
    ['clearTime','force','comboMax','koRate','totalDamage','bossBattle'].forEach(function(k){ sum+=rankValue(r[k]); n++; });
    var overallIdx=Math.round(sum/n)-(stats.retries||0); // each retry drops one rank
    overallIdx=clamp(overallIdx, 0, 4);
    var overall=RANK_ORDER[overallIdx];
    var mult=(DW_RANK_MULT[overall]&&DW_RANK_MULT[overall][diff])||1;
    var gold=Math.round(((stats.force||0)+5000)*mult);
    return { aspects:r, overall:overall, multiplier:mult, gold:gold, difficulty:diff }; }
  function goldFor(force, rank, difficulty){ var mult=(DW_RANK_MULT[rank]&&DW_RANK_MULT[rank][difficulty])||1;
    return Math.round(((force||0)+5000)*mult); }

  // ── EVIL SYMBOLS (step 5) — 40 collectibles, 8 per stage, 2nd playthrough onward ───────────
  // The full 40-item table (character/item/costume/location) lives in devilwithin.json.
  // In the gauntlet each stage hides 8 symbols at fixed offsets around the stage env; walking
  // near one collects it. They only appear once you have cleared the gauntlet once (per DW).
  var SYMBOL_OFFSETS=[[8,8],[-8,8],[8,-8],[-8,-8],[12,0],[-12,0],[0,12],[0,-12]];
  var _symbolPoll=null;
  function evilSymbols(){ return { total:40, perStage:8, found:load().symbols.length,
    available:(load().playthroughs||0)>=1,
    note:'Full table in assets/data/godwithin/devilwithin.json (character/item/costume/location).' }; }
  function symbolsFound(){ return load().symbols.slice(); }
  function collectSymbol(id){ var s=load();
    if((s.playthroughs||0)<1) return { ok:false, reason:'symbols appear on the 2nd playthrough' };
    if(s.symbols.indexOf(id)>=0) return { ok:false, reason:'already found' };
    s.symbols.push(id); save();
    feed('EVIL SYMBOL found ('+s.symbols.length+'/40).', 'godwithin');
    return { ok:true, count:s.symbols.length }; }
  function startSymbolPoll(){ if(_symbolPoll) return;
    _symbolPoll=setInterval(function(){ try{
      if(!enabled()||!G||(load().playthroughs||0)<1) return;
      var p=playerFighter(); if(!p) return;
      for(var i=0;i<SYMBOL_OFFSETS.length;i++){
        var id='s'+G.stage.n+'-'+(i+1);
        if(load().symbols.indexOf(id)>=0) continue;
        var dx=p.x-SYMBOL_OFFSETS[i][0], dz=p.z-SYMBOL_OFFSETS[i][1];
        if(Math.hypot(dx,dz)<2.5) collectSymbol(id);
      } }catch(e){} }, 500); }
  function stopSymbolPoll(){ if(_symbolPoll){ clearInterval(_symbolPoll); _symbolPoll=null; } }

  // ── CAMERA (step 6) — camType: mdickie / follow / hardcam ────────────────────────────────
  // Bannon already ships the MDickie roam camera (updateRoamCamera: fixed three-quarter view,
  // follows only the player) and a broadcast override (CAM_CFG.mode='broadcast'). What was
  // missing was the SELECTOR — and the Devil Within third-person follow cam (behind the
  // player, yaw following travel, distance/height scaling — DW camera follows the player
  // figure; distance/height scale with body size). This adds both.
  var _followRaf=null, _lastHeading=null, _savedCamMode=null;
  function camType(){ return load().camType || 'mdickie'; }
  function setCamType(t){ if(['mdickie','follow','hardcam'].indexOf(t)<0) return false;
    load().camType=t; save();
    try{ if(typeof CAM_CFG!=='undefined'&&CAM_CFG){
      if(_savedCamMode===null) _savedCamMode=CAM_CFG.mode;
      CAM_CFG.mode=(t==='hardcam')?'broadcast':_savedCamMode; } }catch(e){}
    if(t==='follow') startFollowCam(); else stopFollowCam();
    feed('Camera: '+t+'.', 'godwithin'); return true; }
  function cam(){ try{ return (typeof camera!=='undefined')?camera:(window.camera||null); }catch(e){ return null; } }
  function startFollowCam(){ if(_followRaf) return;
    function frame(){ _followRaf=null;
      if(!enabled()||camType()!=='follow'||!inRoam()) return;
      try{ var c=cam(), p=playerFighter();
        if(c&&p){ var spd=Math.hypot(p.vx||0,p.vz||0);
          if(spd>0.05) _lastHeading=Math.atan2(p.vx,p.vz);
          var h=(_lastHeading!=null)?_lastHeading:Math.PI*0.5;
          // Devil Within's camera sits behind the player and looks where they are going.
          var dist=5.4+Math.min(2.2,spd*0.55), high=2.6+Math.min(0.5,spd*0.12);
          var cx=p.x-Math.sin(h)*dist, cz=p.z-Math.cos(h)*dist;
          c.position.set(cx, high, cz);
          c.lookAt(p.x+Math.sin(h)*1.4, 1.1, p.z+Math.cos(h)*1.4); }
      }catch(e){}
      // Re-register AFTER the main loop's camera work: our rAF was registered later, so it
      // runs after the engine's updateCamera each frame and the follow view wins the frame.
      _followRaf=requestAnimationFrame(frame); }
    _followRaf=requestAnimationFrame(frame); }
  function stopFollowCam(){ if(_followRaf){ try{ cancelAnimationFrame(_followRaf); }catch(e){} _followRaf=null; } }

  // ── PANEL — the in-game surface for the whole brick ──────────────────────────────────────
  var _panel=null;
  function panel(){ return _panel; }
  function togglePanel(){ if(_panel&&_panel.style.display!=='none'){ _panel.style.display='none'; return false; }
    renderPanel(); return true; }
  function renderPanel(){ try{
    if(!_panel){ _panel=document.createElement('div'); _panel.id='gwWeDwPanel';
      _panel.style.cssText='position:fixed;right:10px;bottom:86px;z-index:9999;width:264px;max-height:46vh;overflow:auto;'+
        'background:rgba(12,8,20,.92);border:1px solid #6a4ea5;border-radius:8px;padding:10px;color:#e8dcff;'+
        'font:11px system-ui,sans-serif;';
      document.body.appendChild(_panel); }
    _panel.style.display='block';
    var s=load(), g=gauntletState();
    var rm=rooms();
    var html='<div style="font-weight:bold;letter-spacing:1px;color:#ffd36a;">GOD WITHIN · WE + DEVIL WITHIN</div>';
    html+='<div style="margin-top:6px;">DAEMON '+Math.round(s.gauge)+'/100 '+(s.form==='daemon'?'(DAEMON FORM)':'')+'</div>';
    html+='<div style="background:#2a1a3a;height:8px;border-radius:4px;margin:3px 0;"><div style="background:#c9a3ff;height:8px;border-radius:4px;width:'+Math.round(s.gauge)+'%;"></div></div>';
    html+='<button data-wedw="transform" style="width:100%;margin:2px 0;padding:6px;background:#3a1a5a;color:#fff;border:1px solid #6a4ea5;border-radius:5px;cursor:pointer;">'+(s.form==='daemon'?'REVERT TO HUMAN':'TRANSFORM (needs full gauge)')+'</button>';
    html+='<div style="margin-top:6px;font-weight:bold;">ROOM — '+(rm.place||'—')+'</div>';
    if(!rm.props.length) html+='<div style="color:#9a8abb;">Nothing to use here.</div>';
    rm.props.forEach(function(pr){ html+='<button data-wedw="prop" data-prop="'+pr.id+'" data-room="'+pr.room+'" style="width:100%;margin:2px 0;padding:6px;background:#1a2432;color:#dce8ff;border:1px solid #3a5a7a;border-radius:5px;cursor:pointer;text-align:left;">'+pr.name+' — <span style="color:#9aabbb;">'+pr.desc+'</span></button>'; });
    html+='<div style="margin-top:6px;font-weight:bold;">GAUNTLET — DEVIL WITHIN</div>';
    if(g){ html+='<div>Stage '+g.stage+' · Sub-area '+g.subArea+' · Force '+g.force+' · KOs '+g.kos+'/'+g.spawned+' · Combo x'+g.combo+' (max x'+g.comboMax+')</div>';
      html+='<button data-wedw="endgauntlet" style="width:100%;margin:2px 0;padding:6px;background:#5a1a1a;color:#fff;border:1px solid #a55;border-radius:5px;cursor:pointer;">ABANDON GAUNTLET</button>'; }
    else { DW_STAGES.forEach(function(st){ var locked=st.n>(s.gauntlet.unlocked||1);
      html+='<button data-wedw="stage" data-stage="'+st.n+'" '+(locked?'disabled':'')+' style="width:100%;margin:2px 0;padding:6px;background:#1a2a1a;color:#dce8ff;border:1px solid #3a7a5a;border-radius:5px;cursor:pointer;text-align:left;">'+(locked?'🔒 ':'')+'Stage '+st.n+' — '+st.name+' ('+st.boss+')</button>'; }); }
    html+='<div style="margin-top:6px;">Evil Symbols: '+s.symbols.length+'/40'+((s.playthroughs||0)<1?' (clear the gauntlet once to reveal them)':'')+'</div>';
    html+='<div style="margin-top:6px;">Camera: <button data-wedw="cam" style="padding:4px 8px;background:#222;color:#ffd36a;border:1px solid #6a4ea5;border-radius:4px;cursor:pointer;">'+camType().toUpperCase()+' ▸</button> · Vehicle: '+s.vehicle+'</div>';
    html+='<div style="margin-top:6px;color:#9a8abb;">WE v1.8.0 + Devil Within foundation v'+VERSION+'. Data: assets/data/godwithin/.</div>';
    _panel.innerHTML=html;
    _panel.querySelectorAll('[data-wedw]').forEach(function(b){ b.addEventListener('click', function(){
      var k=b.getAttribute('data-wedw');
      try{
        if(k==='transform'){ if(form()==='daemon') revert(); else transform(); }
        else if(k==='prop'){ interact(b.getAttribute('data-room'), b.getAttribute('data-prop')); }
        else if(k==='stage'){ startGauntlet(parseInt(b.getAttribute('data-stage'),10), 'Medium'); }
        else if(k==='endgauntlet'){ endGauntlet(false); }
        else if(k==='cam'){ var order=['mdickie','follow','hardcam']; setCamType(order[(order.indexOf(camType())+1)%3]); }
      }catch(e){}
      setTimeout(renderPanel, 60);
    }); });
  }catch(e){} }

  // ── INIT — layer onto the shipped spine without touching its code ────────────────────────
  var _inited=false;
  function init(){ if(_inited) return; _inited=true;
    // Wrap GODWITHIN.start/stop: our pollers live and die with the roam.
    try{ var G0=gw();
      if(G0&&G0.start&&!G0.start._wedw){ var _start=G0.start;
        G0.start=function(){ var r=_start.apply(this, arguments);
          try{ startPoller(); startSymbolPoll(); addBannerButtons(); if(camType()==='follow') startFollowCam(); }catch(e){}
          return r; }; G0.start._wedw=true; }
      if(G0&&G0.stop&&!G0.stop._wedw){ var _stop=G0.stop;
        G0.stop=function(){ var r=_stop.apply(this, arguments);
          try{ stopPoller(); stopDrain(); stopGauntletPoll(); stopSymbolPoll(); stopFollowCam(); endGauntlet(true); if(_panel) _panel.style.display='none'; }catch(e){}
          return r; }; G0.stop._wedw=true; }
    }catch(e){}
    // Wrap OPEN_WORLD.startQuestTalk: the WE template-dialogue line rides along with the
    // static line — every TALK now also says something built from live universe data.
    try{ var O=ow();
      if(O&&O.startQuestTalk&&!O.startQuestTalk._wedw){ var _t=O.startQuestTalk;
        O.startQuestTalk=function(target){ var r=_t.apply(this, arguments);
          try{ if(target){ var nm=target.name||(target.opts&&target.opts.name)||'Stranger';
            feed(nm+': "'+templateLine(nm)+'"', 'dialogue'); } }catch(e){}
          return r; }; O.startQuestTalk._wedw=true; }
      // And the BRAWL button gets the Devil Within team rule.
      if(O&&O.initiateBrawl&&!O.initiateBrawl._wedw){ var _b=O.initiateBrawl;
        O.initiateBrawl=function(target){ var r=_b.apply(this, arguments);
          try{ if(target){ startBrawlTeams(target); } }catch(e){}
          return r; }; O.initiateBrawl._wedw=true; }
    }catch(e){}
    try{ console.log('%c[BANNON_GODWITHIN_WE_DW] v'+VERSION+' — WE v1.8.0 + Devil Within foundation loaded (kill switch: window.BANNON_GODWITHIN_WE_DW_ENABLED=false)','color:#c9a3ff'); }catch(e){} }
  function startBrawlTeams(target){ var p=playerFighter(); if(p) p._dwTeam=0;
    if(target) target._dwTeam=1; gain(5, 'brawl started'); }
  function addBannerButtons(){ try{
    var banner=document.getElementById('gwBanner'); if(!banner) return;
    if(document.getElementById('gwWeDwBtn')) return;
    var b=document.createElement('button'); b.id='gwWeDwBtn'; b.textContent='☰ WE/DW';
    b.style.cssText='margin-left:6px;padding:4px 8px;background:#1a0e22;color:#c9a3ff;border:1px solid #6a4ea5;border-radius:5px;cursor:pointer;font:bold 11px system-ui,sans-serif;';
    b.addEventListener('click', function(){ togglePanel(); });
    banner.appendChild(b);
    var c=document.createElement('button'); c.id='gwWeDwCamBtn'; c.textContent='CAM: '+camType().toUpperCase();
    c.style.cssText='margin-left:6px;padding:4px 8px;background:#1a0e22;color:#ffd36a;border:1px solid #6a4ea5;border-radius:5px;cursor:pointer;font:bold 11px system-ui,sans-serif;';
    c.addEventListener('click', function(){ var order=['mdickie','follow','hardcam'];
      setCamType(order[(order.indexOf(camType())+1)%3]); c.textContent='CAM: '+camType().toUpperCase(); });
    banner.appendChild(c);
  }catch(e){} }

  function status(){ var s=load();
    return { version:VERSION, enabled:enabled(), form:s.form, gauge:s.gauge,
      camType:camType(), vehicle:s.vehicle, houses:s.houses, symbols:s.symbols.length,
      playthroughs:s.playthroughs||0, gauntletUnlocked:s.gauntlet.unlocked,
      gauntletClears:s.gauntlet.clears||0, contracts:s.contracts.length,
      daemonHeat:s.daemonHeat||0, inRoam:inRoam(), gauntlet:gauntletState(),
      modules:{ life:!!life(), universe:!!uni(), legacy:!!legacy(), godwithin:!!gw(), openWorld:!!ow(), rpg:!!rpg() } }; }

  init();
  return { VERSION:VERSION, KEY:KEY, enabled:enabled, setEnabled:function(v){ window.BANNON_GODWITHIN_WE_DW_ENABLED=!!v; },
    save:save, load:load, state:load, resetSave:resetSave, status:status,
    gauge:gauge, form:form, gain:gain, transform:transform, revert:revert, resetRun:resetRun,
    hub:hub, goHub:goHub, vehicles:vehicles, vehicle:vehicle, setVehicle:setVehicle, houses:houses, rent:rent,
    templateLine:templateLine, gossip:gossip, startBrawl:startBrawl, canHit:canHit,
    rooms:rooms, interact:interact, contractOffer:contractOffer, signContract:signContract,
    stages:stages, startGauntlet:startGauntlet, gauntletState:gauntletState, endGauntlet:endGauntlet,
    rankRun:rankRun, goldFor:goldFor, comboBonus:comboBonus,
    evilSymbols:evilSymbols, symbolsFound:symbolsFound, collectSymbol:collectSymbol,
    camType:camType, setCamType:setCamType, panel:panel, togglePanel:togglePanel, renderPanel:renderPanel,
    data:{ stages:DW_STAGES, mobs:DW_MOBS, combo:DW_COMBO, rankMult:DW_RANK_MULT,
      clauses:WE_CLAUSES, training:WE_TRAINING, zonesV180:WE_ZONES_V180, houses:WE_HOUSES,
      vehicles:WE_VEHICLES, planeCost:PLANE_COST, hpScale:HP_SCALE } };
})();
