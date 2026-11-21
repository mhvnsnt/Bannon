// ============================================================================================
// BANNON_ROAM_COMBAT — God Within: free-roam combat (MDickie style).
// ORIGINAL Bannon implementation. Nothing here is copied from the Wrestling Empire decompile,
// the Tekken 5 recomp, or any other commercial source — all of those are study/teardown
// references only. What this brick does is wire the SYSTEMS those games proved, as Bannon's
// own code, as a STATE LAYER over the combat that already ships: the strike/grapple/physics
// do the fighting; this brick decides WHO fights, WHEN it starts and ends, and WHAT HAPPENS
// AROUND it. In-match combat is never replaced and never re-tuned — roam combat EXTENDS it
// into the world (Mars ~18:30, layer-don't-replace).
//
// The rule, in one line: in the Island you CANNOT fight while walking around. In God Within
// you CAN. Attack any NPC, get challenged, grab a weapon off the ground, watch the crowd
// gather, finish it outside the ring — or take it to the ring as a real match.
//
// Design references (facts, not code):
//   - Wrestling Empire v1.8.0 (MDickie): backstage brawls, confrontation -> brawl OR ring
//     showdown, 21 weapons lying around the world, "A fight erupted backstage between X and Y".
//   - Hard Time (MDickie, 2007): weapons as world objects (proximity pickup, throwable,
//     scarring), fights have consequences (Crimes/CourtCase).
//   - Urban Reign: street brawling, multi-attacker fights, the environment as part of the
//     fight. Its converted motion pool is the roam move pool once Mars picks the subset (D3)
//     and the names (D5) — this brick does NOT pick them.
//   - Bethesda (Skyrim): NPC AI Data — Aggression 0-3, Confidence 0-4, Morality — drives
//     flee / watch / join / call for help. PACK schedules: a fight interrupts an NPC's day
//     only if they are close enough to see it.
//   - Tekken 5 Devil Within: mob fights, teams (only different teams can hit each other),
//     the same combat system for everyone (shared input path).
//   - WWE 2K26: the grapple/strike/move systems (the combat foundation), count-out rules,
//     hardcore falls-count-anywhere.
//   - Full mix: docs/ROAM_COMBAT_MIX.md. Runtime tables: assets/data/godwithin/roam-combat.json
//
// Wires onto (all optional, all feature-detected — the brick works on the pristine base):
//   BANNON_GODWITHIN (roam spine), BANNON_GODWITHIN_OPEN_WORLD (initiateBrawl),
//   BANNON_GODWITHIN_WE_DW (teams + daemon gauge, PR #199 v1.1.0 — richer when present),
//   BANNON_GODWITHIN_ISLAND (held props as weapons, PR #196 — read via heldProp/propDamage),
//   BANNON_LIFE (NPCs, travel, places), BANNON_UNIVERSE (rivalries, momentum),
//   BANNON_STORY (relationships), BANNON_RPG (XP), BANNON_ITEMS (weapons),
//   BANNON_RULES (run-ins), window.applyDamage (the strike path), Fighter.prototype.opponent.
//
// DAEMON MULTIPLIER OWNERSHIP (PR #199, WE_DW v1.1.0): that brick's transform() sets the
// player's powerMultiplier to base x 1.5, and the engine's hit path already multiplies by
// powerMultiplier (applyDamage ~11229) — the 1.5x lands with no help from this wrap. This
// brick's flag read (window.BANNON_DAEMON_DMG_MULT) is ONLY the fallback for WE_DW v1.0.0,
// which set the flag but never applied it; with v1.1.0 present (detected by its public
// applyDaemonMult) the flag read is skipped, so the mult applies exactly once, never 2.25x.
//
// Kill switch: window.BANNON_ROAM_COMBAT_ENABLED = false (brick loads but stays inert).
// Save: localStorage 'bannon_roamcombat_v1' (brawl history, wins/losses, heat).
// ============================================================================================
window.BANNON_ROAM_COMBAT = (function(){
  'use strict';
  var VERSION = '1.0.0';
  var KEY = 'bannon_roamcombat_v1';
  function enabled(){ return window.BANNON_ROAM_COMBAT_ENABLED !== false; }

  // ── helpers: never throw, never assume a module exists ──────────────────────────────────────
  function life(){ try{ return window.BANNON_LIFE || null; }catch(e){ return null; } }
  function uni(){ try{ return window.BANNON_UNIVERSE || null; }catch(e){ return null; } }
  function story(){ try{ return window.BANNON_STORY || null; }catch(e){ return null; } }
  function rpg(){ try{ return window.BANNON_RPG || null; }catch(e){ return null; } }
  function gw(){ try{ return window.BANNON_GODWITHIN || null; }catch(e){ return null; } }
  function ow(){ try{ return window.BANNON_GODWITHIN_OPEN_WORLD || null; }catch(e){ return null; } }
  function wedw(){ try{ return window.BANNON_GODWITHIN_WE_DW || null; }catch(e){ return null; } }
  function island(){ try{ return window.BANNON_GODWITHIN_ISLAND || null; }catch(e){ return null; } }
  function items(){ try{ return window.BANNON_ITEMS || null; }catch(e){ return null; } }
  function rules(){ try{ return window.BANNON_RULES || null; }catch(e){ return null; } }
  function fightersList(){ try{ return (typeof fighters !== 'undefined') ? fighters : window.fighters; }catch(e){ return null; } }
  function me(){ try{ var L=life(); if(L && L.get) return (L.get().me || window.CAREER_ME || 'BANNON'); }catch(e){} return window.CAREER_ME || 'BANNON'; }
  function playerFighter(){ var fs=fightersList(); if(!fs) return null;
    for(var i=0;i<fs.length;i++){ if(fs[i] && fs[i].isPlayer && !fs[i]._lifeNpc) return fs[i]; }
    return fs[0] || null; }
  function inRoam(){ try{ return !!(window.__godWithinRoam || window.__universeRoam); }catch(e){ return false; } }
  function feed(msg, type){ try{ if(window.addEvent) window.addEvent(msg, type || 'godwithin'); }catch(e){} }
  function callout(msg, sub){ try{ if(typeof announce === 'function') announce(msg, sub); else feed(msg, 'godwithin'); }catch(e){ feed(msg, 'godwithin'); } }
  function clamp(v, a, b){ return Math.max(a, Math.min(b, v)); }
  function nameOf(f){ try{ return ((f.opts&&f.opts.name)||f.name||'').toString(); }catch(e){ return 'SOMEONE'; } }
  function dist(a, b){ return Math.hypot((a.x||0)-(b.x||0), (a.z||0)-(b.z||0)); }
  function hpOf(f){ if(!f) return 0; if(typeof f.hp==='number') return f.hp; if(typeof f.health==='number') return f.health; return 0; }
  function maxHpOf(f){ if(!f) return 100; return f.maxHp||f.maxHealth||100; }
  function isDown(f){ if(!f) return true; if(hpOf(f)<=0) return true; if(f.state==='down') return true; return false; }
  function isGone(f, fs){ return !f || fs.indexOf(f)<0 || f._eliminated; }
  // The team contract, shared with the WE_DW brick (PR #186): fighter._dwTeam, 0 = player
  // side, 1 = enemy side. Unflagged fighters are neutral (not in a brawl). Setting it twice
  // is idempotent, so both bricks can set it and neither breaks the other.
  function teamOf(f){ return (f && f._dwTeam!=null) ? f._dwTeam : null; }
  function zoneRole(){ try{ var L=life(); if(L && L.here){ var h=L.here(); if(h && h.role) return String(h.role).toUpperCase(); } }catch(e){}
    try{ if(window.CURRENT_ENV) return String(window.CURRENT_ENV).toUpperCase(); }catch(e){}
    return 'STREET'; }
  function uniFighter(name){ try{ var U=uni(); var u=U&&U.get&&U.get();
    return (u&&u.fighters&&u.fighters[name])||null; }catch(e){ return null; } }
  function relBetween(a, b){ try{ var S=story(); if(S&&S.rel) return S.rel(a,b)||0; }catch(e){}
    try{ var U=uni(); if(U&&U.rivalry){ var h=U.rivalry(null,a,b)||0; return -h; } }catch(e){} return 0; }

  // ── DATA (compact runtime tables; the full sourced tables live in roam-combat.json) ─────────
  // WE v1.8.0 weapon names (GDFKEAMIOAG.cs) -> Bannon physics types (BANNON_ITEMS.WEAPONS).
  var WE_WEAPON_MAP = { 'Barbed Bat':'bat','Baseball Bat':'bat','Beer Bottle':'bat','Brick':'monitor',
    'Cane':'bat','Chair':'chair','Cricket Bat':'bat','Crowbar':'bat','Folded Chair':'chair',
    'Guitar':'bat','Hammer':'monitor','Hockey Stick':'bat','Ladder Piece':'ladder','Milk Bottle':'bat',
    'Nightstick':'bat','Pipe':'bat','Shovel':'ladder','Table Leg':'bat','Table Piece':'table',
    'Tablet':'monitor','Water Bottle':'bat' };
  var ONE_SHOT = { 'Beer Bottle':1,'Milk Bottle':1,'Water Bottle':1,'Brick':1 };
  // What lies around each zone: [name, dx, dz] from the zone centre. MDickie style — weapons
  // are world objects you walk up to, not inventory items. Deterministic per zone.
  var ZONE_WEAPONS = {
    ARENA:[['Chair',4.5,3.0],['Chair',-4.5,3.0],['Table Piece',0,6.0]],
    BACKSTAGE:[['Chair',3.0,-2.0],['Baseball Bat',-3.5,2.5],['Beer Bottle',2.0,4.0]],
    STREET:[['Brick',3.0,3.0],['Beer Bottle',-4.0,-2.0],['Hockey Stick',6.0,-3.0]],
    PARKING:[['Crowbar',5.0,0],['Brick',-5.0,4.0],['Pipe',0,-6.0]],
    CITY:[['Guitar',5.0,5.0],['Milk Bottle',-5.0,0]],
    GYM:[['Cane',2.5,2.5],['Water Bottle',-2.5,2.5]],
    JAIL:[['Shovel',4.0,-4.0],['Table Leg',-3.0,3.0]],
    OFFICE:[['Tablet',1.5,1.5],['Hammer',-2.0,2.0]]
  };
  var ZONES = { ARENA:{crowd:1.0,flee:14}, BACKSTAGE:{crowd:0.3,flee:12}, STREET:{crowd:0.7,flee:18},
    PARKING:{crowd:0.5,flee:16}, CITY:{crowd:0.6,flee:18}, GYM:{crowd:0.4,flee:12},
    JAIL:{crowd:0.4,flee:12}, OFFICE:{crowd:0.2,flee:10}, HOUSE:{crowd:0.1,flee:10} };
  function zoneCfg(){ return ZONES[zoneRole()] || {crowd:0.5,flee:14}; }
  var REACTION_RADIUS = 12;    // NPCs only react to a fight they can see (Bethesda: schedule
  var WATCH_DISTANCE = 3.5;    // interrupted only in range). Watchers gather at ringside.
  var PICKUP_RANGE = 2.5;      // walk up to a weapon to take it (Hard Time WeaponProximity).
  var COUNT_TICKS = 20;        // the 10-count: 20 poller ticks at 500ms.
  var BRAWL_MAX_TICKS = 600;   // 5 minutes, then a draw if both sides still stand.
  var CALL_HELP_TICKS = 16;    // 8s for a call for help to resolve.
  var TICK_MS = 500;

  // ── PERSISTENCE ─────────────────────────────────────────────────────────────────────────────
  function freshState(){ return { v:1, wins:0, losses:0, draws:0, escalated:0, heat:0,
    brawls:[], weaponsCarried:[] }; }
  var S = null;
  function load(){ if(S) return S;
    try{ var raw=window.localStorage && window.localStorage.getItem(KEY);
      if(raw){ var p=JSON.parse(raw); if(p && p.v===1){ S=p; return S; } } }catch(e){}
    S=freshState(); return S; }
  function save(){ try{ if(window.localStorage) window.localStorage.setItem(KEY, JSON.stringify(load())); }catch(e){} return S; }
  function resetSave(){ S=freshState(); save(); return S; }
  function recordBrawl(entry){ var s=load(); s.brawls.push(entry);
    if(s.brawls.length>50) s.brawls=s.brawls.slice(-50); save(); }

  // ── NPC REACTIONS (Bethesda AI Data + MDickie relationships) ────────────────────────────────
  // The derivation: Bannon's universe records do not carry Bethesda's aggression/confidence/
  // morality fields yet, so the brick derives them from what the records DO have — and uses
  // explicit aggression/confidence/morality fields when a record has them.
  function deriveAI(name, f){ var rec=uniFighter(name)||{};
    var agg = (rec.aggression!=null) ? rec.aggression : null;
    var conf = (rec.confidence!=null) ? rec.confidence : null;
    var mor = (rec.morality!=null) ? rec.morality : null;
    if(agg==null){ var st=String((rec.style||rec.archetype||'')).toLowerCase();
      agg = /brawler|monster|hardcore|powerhouse/.test(st) ? 2 : 1;
      try{ var U=uni(); if(U&&U.rivalry){ var h=U.rivalry(null, me(), name)||0; if(h>=10) agg=Math.min(3, agg+1); } }catch(e){} }
    if(conf==null){ var rating=70; try{ var U2=uni(); if(U2&&U2.rating&&rec) rating=U2.rating(rec)||70; }catch(e){}
      conf = rating>=80?3 : rating>=60?2 : rating>=40?1 : 0;
      if((rec.momentum||0)>=70) conf=Math.min(4, conf+1);
      if(f && hpOf(f)<maxHpOf(f)*0.3) conf=Math.max(0, conf-1); }
    if(mor==null){ var al=String(rec.allegiance||'').toLowerCase();
      mor = (al==='face') ? 'high' : (al==='heel' ? 'low' : 'low');
      if(/security|referee|promoter|staff|guard/i.test(String(rec.role||'')+' '+String(rec.style||''))) mor='high'; }
    return { aggression:clamp(agg,0,3), confidence:clamp(conf,0,4), morality:mor,
      isStaff:/security|referee|promoter|staff|guard/i.test(String(rec.role||'')+' '+String(rec.style||'')) }; }
  // The reaction decision. Pure: same inputs, same output — the harness tests it directly.
  // ctx: {dist, relToPlayer, relToTarget, allyOfA, allyOfB, rivalOfA, rivalOfB, hpFrac}
  function decideReaction(ai, ctx){
    if(!ctx || ctx.dist>REACTION_RADIUS) return { action:'ignore' };
    if(ai.confidence===0) return { action:'flee' };              // a coward runs even for an ally
    if(ai.isStaff) return { action:'call', why:'staff' };        // staff fetch authority / break it up
    if(ai.morality==='high' && !ctx.allyOfA && !ctx.allyOfB && ai.aggression<2)
      return { action:'call', why:'good samaritan' };            // a face with no stake fetches help
    if(ai.aggression>=3){                                        // frenzied: attacks anyone hostile
      var side = ctx.rivalOfA ? 1 : ctx.rivalOfB ? 0 : (ctx.relToPlayer>=0 ? 0 : 1);
      return { action:'join', side:side, why:'frenzied' }; }
    if(ctx.allyOfA && ai.aggression>=1) return { action:'join', side:0, why:'ally' };
    if(ctx.allyOfB && ai.aggression>=1) return { action:'join', side:1, why:'ally' };
    if(ctx.rivalOfA && ai.aggression>=1) return { action:'join', side:1, why:'rivalry' };
    if(ctx.rivalOfB && ai.aggression>=1) return { action:'join', side:0, why:'rivalry' };
    if(ai.confidence===1) return (ctx.dist<4) ? { action:'flee', why:'too close' } : { action:'watch', why:'cautious' };
    if(ai.confidence>=3 && (ctx.allyOfA||ctx.allyOfB)) return { action:'join', side:ctx.allyOfA?0:1, why:'brave ally' };
    return { action:'watch', why:'spectator' }; }
  function isAlly(npcName, sideNames){ var S2=story();
    for(var i=0;i<sideNames.length;i++){ var n=sideNames[i];
      if(n===npcName) continue;
      var r=relBetween(npcName, n);
      if(r>15) return true;
      var a=uniFighter(npcName), b=uniFighter(n);
      if(a&&b&&a.promo&&a.promo===b.promo&&a.allegiance&&a.allegiance===b.allegiance) return true; }
    return false; }
  function isRival(npcName, sideNames){ for(var i=0;i<sideNames.length;i++){
      if(relBetween(npcName, sideNames[i])<-15) return true; } return false; }

  // ── THE BRAWL — one live fight at a time (v1 scope) ─────────────────────────────────────────
  // B: { id, startedAt, zone, center:{x,z}, sideA:[fighters], sideB:[fighters],
  //      primary, down:{name->ticks}, fled:[names], surrendered:[names], watchers:[fighters],
  //      callers:[{f, ticks, why}], ticks, status:'active'|'finished', finish, winnerSide }
  var B = null, _poll = null, _inStart = false, _seq = 0;
  var _worldWeapons = [];   // spawned world weapons for this zone visit
  var _worldWeaponsZone = null;
  var _flights = [];        // thrown weapons in flight: {w, from, to, ticksLeft, thrower}
  function brawl(){ return B; }
  function sideNames(side){ return (B?B[side]:[]).map(function(f){ return nameOf(f); }); }
  function standing(side){ var fs=fightersList()||[];
    return (B?B[side]:[]).filter(function(f){ return !isGone(f, fs) && !isDown(f)
      && B.fled.indexOf(nameOf(f))<0 && B.surrendered.indexOf(nameOf(f))<0
      && !(B.down[nameOf(f)]>=COUNT_TICKS); }); }
  // inFight: still in the brawl even if down — a downed man beats the count and comes back,
  // so his side is NOT finished until he is COUNTED OUT (or fled / surrendered / gone).
  // The finish checks use inFight, not standing — otherwise the 10-count could never run.
  function inFight(side){ var fs=fightersList()||[];
    return (B?B[side]:[]).filter(function(f){ return !isGone(f, fs)
      && B.fled.indexOf(nameOf(f))<0 && B.surrendered.indexOf(nameOf(f))<0
      && !(B.down[nameOf(f)]>=COUNT_TICKS); }); }
  function inBrawl(f){ if(!B||!f) return false;
    return B.sideA.indexOf(f)>=0 || B.sideB.indexOf(f)>=0; }
  function wake(f, team){ if(!f) return;
    f._dwTeam=team; f._challenged=true;                 // _challenged wakes the roam AI (the
    try{ if(f.opts) f.opts.hostile=true; }catch(e){}    // spine's own flag — the sanctioned wake-up)
    try{ if(f.state==='down' && hpOf(f)>0) f.state='idle'; }catch(e){} }
  function sleepFighter(f){ if(!f) return;
    if(!f._dwMob && !f._dwBoss) f._dwTeam=null;         // never clear a gauntlet mob's team
    f._challenged=false;
    try{ if(f.opts) f.opts.hostile=false; }catch(e){} }
  function startFight(target, opts){ opts=opts||{};
    if(!enabled()) return { ok:false, reason:'disabled' };
    if(!target) return { ok:false, reason:'no target' };
    if(!inRoam()) return { ok:false, reason:'not roaming' };
    if(target._dwMob || target._dwBoss) return { ok:false, reason:'gauntlet fighter' };
    if(isDown(target)) return { ok:false, reason:'target already down' };
    if(B && B.status==='active'){
      if(B.primary===target) return { ok:false, reason:'already fighting them' };
      return { ok:false, reason:'a brawl is already going' }; }
    // The OPEN_WORLD brawl entry does the engine-level unlock (matchActive, hostile, idle).
    // Call the ORIGINAL (pre-wrap) version under the re-entrancy guard so the wrap's tail
    // does not run twice — beginBrawl IS the tail.
    _inStart=true;
    try{ if(_origInitiateBrawl) _origInitiateBrawl(target);
      else { try{ window.matchActive=true; }catch(e){}
        try{ if(target.opts) target.opts.hostile=true; }catch(e){}
        try{ target.state='idle'; }catch(e){} } }catch(e){}
    _inStart=false;
    return beginBrawl(target, opts); }
  function beginBrawl(target, opts){ opts=opts||{};
    var p=playerFighter(); if(!p) return { ok:false, reason:'no player fighter' };
    _seq++;
    var fs=fightersList()||[];
    var cx=((p.x||0)+(target.x||0))/2, cz=((p.z||0)+(target.z||0))/2;
    B={ id:_seq, startedAt:Date.now(), zone:zoneRole(), center:{x:cx,z:cz},
      sideA:[], sideB:[], primary:target, down:{}, fled:[], surrendered:[], watchers:[],
      callers:[], ticks:0, status:'active', finish:null, winnerSide:null,
      via:opts.via||'brawl', challenged:!!opts.challenged };
    wake(p, 0); B.sideA.push(p);
    wake(target, 1); B.sideB.push(target);
    // Allies join: same-promo + same-allegiance NPCs nearby (the WE_DW startBrawl rule,
    // replicated here so it works with or without that brick).
    for(var i=0;i<fs.length;i++){ var f=fs[i];
      if(!f||f===p||f===target||isDown(f)||f._dwMob||f._dwBoss) continue;
      if(dist(f, B.center)>REACTION_RADIUS) continue;
      var nm=nameOf(f);
      var aSide=null;
      if(isAlly(nm, [nameOf(target)])) aSide=1;
      else if(isAlly(nm, [nameOf(p)])) aSide=0;
      if(aSide!=null){ var ai=deriveAI(nm, f);
        if(ai.aggression>=1){ wake(f, aSide); (aSide===0?B.sideA:B.sideB).push(f);
          feed(nm+' jumps in for '+(aSide===1?nameOf(target):nameOf(p))+'!', 'godwithin'); } } }
    rollReactions();           // everyone else nearby: flee / watch / join / call for help
    spawnZoneWeapons();        // the world has weapons in it — they are there to be used
    feed('A brawl breaks out in the '+String(B.zone).toLowerCase().replace(/_/g,' ')+'!', 'godwithin');
    callout('A BRAWL BREAKS OUT', nameOf(p)+' vs '+nameOf(target));
    crowdReact(0.5, 'brawl starts');
    try{ var s=load(); s.heat=(s.heat||0)+1; save(); }catch(e){}
    try{ var W=wedw(); if(W&&W.gain) W.gain(5, 'brawl started'); }catch(e){}
    startPoller();
    return { ok:true, brawl:summary() }; }
  function rollReactions(){ if(!B) return;
    var fs=fightersList()||[];
    var namesA=sideNames('sideA'), namesB=sideNames('sideB');
    for(var i=0;i<fs.length;i++){ var f=fs[i];
      if(!f||inBrawl(f)||f._dwMob||f._dwBoss) continue;
      if(f._rcReacted===B.id) continue;                 // each NPC reacts once per brawl
      var d=dist(f, B.center);
      if(d>REACTION_RADIUS) continue;
      var nm=nameOf(f);
      var ai=deriveAI(nm, f);
      var ctx={ dist:d, relToPlayer:relBetween(nm, nameOf(playerFighter())),
        relToTarget:relBetween(nm, nameOf(B.primary)),
        allyOfA:isAlly(nm, namesA), allyOfB:isAlly(nm, namesB),
        rivalOfA:isRival(nm, namesA), rivalOfB:isRival(nm, namesB),
        hpFrac:hpOf(f)/maxHpOf(f) };
      var r=decideReaction(ai, ctx);
      f._rcReacted=B.id; f._rcReaction=r.action;
      if(r.action==='flee'){ feed(nm+' runs for it!', 'godwithin'); }
      else if(r.action==='watch'){ B.watchers.push(f);
        feed(nm+' stops to watch the fight.', 'godwithin'); }
      else if(r.action==='join'){ wake(f, r.side); (r.side===0?B.sideA:B.sideB).push(f);
        feed(nm+' joins the brawl! ('+(r.why||'in it')+')', 'godwithin'); }
      else if(r.action==='call'){ B.callers.push({ f:f, ticks:0, why:r.why||'call' });
        feed(nm+' runs for help!', 'godwithin'); } } }
  function startPoller(){ if(_poll) return;
    _poll=setInterval(function(){ try{ tick(); }catch(e){} }, TICK_MS); }
  function stopPoller(){ if(_poll){ clearInterval(_poll); _poll=null; } }
  // tick() is the whole state machine, exposed so the harness can drive it deterministically.
  // The poller runs for the whole roam (started on GODWITHIN.start): with a live brawl it
  // runs the fight machine; without one it only rolls rival challenges.
  function tick(){
    var fs=fightersList()||[];
    // ── thrown weapons in flight ── (resolve even with no brawl live: a thrown bottle
    // lands whether or not a fight is already going — and landing one on an NPC starts
    // the brawl through the first-hit rule in the applyDamage wrap)
    for(var fi=_flights.length-1;fi>=0;fi--){ var fl=_flights[fi]; fl.ticksLeft--;
      if(fl.ticksLeft<=0){ _flights.splice(fi,1);
        var hit=null, bd=2.0;
        for(var k=0;k<fs.length;k++){ var cand=fs[k];
          if(!cand||cand===fl.thrower||isDown(cand)) continue;
          var d=Math.hypot((cand.x||0)-fl.to.x,(cand.z||0)-fl.to.z);
          if(d<bd){ bd=d; hit=cand; } }
        if(hit){ try{ if(typeof applyDamage==='function')
          applyDamage(hit, (fl.w.damage||12), fl.thrower, { power:fl.w.damage||12, height:'MID', traj:'THROW', limb:'' }, false); }catch(e){}
          feed('The '+fl.w.label+' hits '+nameOf(hit)+'!', 'godwithin'); }
        fl.w.state='idle'; fl.w.x=fl.to.x; fl.w.z=fl.to.z; _worldWeapons.push(fl.w); } }
    if(!B || B.status!=='active'){ maybeChallenge(); return; }
    B.ticks++;
    var cfg=zoneCfg();
    // ── the 10-count on every downed fighter ──
    var sides=['sideA','sideB'];
    for(var s=0;s<2;s++){ var side=sides[s];
      for(var j=0;j<B[side].length;j++){ var f=B[side][j];
        if(isGone(f, fs)) continue;
        var nm=nameOf(f);
        if(isDown(f) && B.fled.indexOf(nm)<0 && B.surrendered.indexOf(nm)<0){
          B.down[nm]=(B.down[nm]||0)+1;
          var count=Math.ceil(B.down[nm]/2);   // one count per second (2 ticks)
          if(B.down[nm]%2===0 && count<=10) feed(nm+' is down... '+count+'!', 'godwithin');
          if(B.down[nm]===2) crowdReact(0.7, 'count starts');
          if(B.down[nm]>=COUNT_TICKS){ feed(nm+' is COUNTED OUT!', 'godwithin');
            crowdReact(0.9, 'counted out'); }
        } else if(B.down[nm]){ if(hpOf(f)>0){ delete B.down[nm];
          feed(nm+' beats the count!', 'godwithin'); crowdReact(0.85, 'comeback'); } } } }
    // ── flee check: past the zone flee radius, you ran away (the roam count-out) ──
    for(var s2=0;s2<2;s2++){ var side2=sides[s2];
      for(var j2=0;j2<B[side2].length;j2++){ var f2=B[side2][j2];
        if(isGone(f2, fs)||isDown(f2)) continue;
        var nm2=nameOf(f2);
        if(B.fled.indexOf(nm2)>=0||B.surrendered.indexOf(nm2)>=0) continue;
        if(dist(f2, B.center)>cfg.flee){ B.fled.push(nm2); sleepFighter(f2);
          feed(nm2+' fled the fight!', 'godwithin'); } } }
    // ── surrender: beaten AND broken-hearted ──
    for(var s3=0;s3<2;s3++){ var side3=sides[s3];
      for(var j3=0;j3<B[side3].length;j3++){ var f3=B[side3][j3];
        if(isGone(f3, fs)||isDown(f3)||f3.isPlayer) continue;
        var nm3=nameOf(f3);
        if(B.fled.indexOf(nm3)>=0||B.surrendered.indexOf(nm3)>=0) continue;
        if(hpOf(f3)<=maxHpOf(f3)*0.25 && deriveAI(nm3, f3).confidence<=1){
          B.surrendered.push(nm3); sleepFighter(f3);
          try{ f3.state='idle'; }catch(e){}
          feed(nm3+' gives up!', 'godwithin'); } } }
    // ── calls for help resolve ──
    for(var c=B.callers.length-1;c>=0;c--){ var cl=B.callers[c]; cl.ticks++;
      if(cl.ticks<CALL_HELP_TICKS) continue;
      B.callers.splice(c,1);
      if(isGone(cl.f, fs)||isDown(cl.f)) continue;
      if(cl.why==='staff'){ feed(nameOf(cl.f)+' brought security — the brawl is BROKEN UP!', 'godwithin');
        finishBrawl('BROKEN_UP', null); return; }
      // A good samaritan fetches an ally of the victim — if one is in the world, they run in.
      var victim=B.primary;
      var runner=null;
      try{ var R=rules(); if(R&&R.triggerRunIn) runner=R.triggerRunIn(nameOf(victim), true); }catch(e){}
      var inWorld=null;
      if(runner){ for(var ri=0;ri<fs.length;ri++){ if(nameOf(fs[ri])===runner && !inBrawl(fs[ri]) && !isDown(fs[ri])){ inWorld=fs[ri]; break; } } }
      if(inWorld){ wake(inWorld, 1); B.sideB.push(inWorld);
        feed(nameOf(inWorld)+' runs in for '+nameOf(victim)+'!', 'godwithin'); }
      else feed(nameOf(cl.f)+' ran for help — nobody came.', 'godwithin'); }
    // ── newcomers wander in: roll their reactions too ──
    rollReactions();
    // ── steer the crowd: fleeing NPCs run, watchers gather at ringside ──
    steerCrowd();
    // ── a rival may challenge the player while roaming (see maybeChallenge) ──
    maybeChallenge();
    // ── finish checks (inFight, not standing — a downed man can still beat the count) ──
    var aUp=inFight('sideA').length, bUp=inFight('sideB').length;
    if(aUp===0 && bUp===0){ finishBrawl('DRAW', null); return; }
    if(aUp===0 || bUp===0){
      var emptySide=aUp===0?'sideA':'sideB', winSide=aUp===0?1:0;
      var members=B[emptySide];
      var allFled=members.length>0 && members.every(function(f){ return B.fled.indexOf(nameOf(f))>=0 || isGone(f, fs); });
      var anySurr=members.some(function(f){ return B.surrendered.indexOf(nameOf(f))>=0; });
      finishBrawl(allFled?'FLEE':anySurr?'SURRENDER':'KO_10_COUNT', winSide); return; }
    if(B.ticks>=BRAWL_MAX_TICKS){ finishBrawl('DRAW', null); return; }
    // keep the panel honest while it is open
    if(_panel && _panel.style.display!=='none') renderPanel(); }
  function steerCrowd(){ if(!B) return;
    var fs=fightersList()||[];
    for(var i=0;i<fs.length;i++){ var f=fs[i]; if(!f||isDown(f)) continue;
      var nm=nameOf(f);
      if(f._rcReaction==='flee' || B.fled.indexOf(nm)>=0){
        var dx=(f.x||0)-B.center.x, dz=(f.z||0)-B.center.z, d=Math.hypot(dx,dz)||1;
        f.vx=(f.vx||0)+dx/d*0.35; f.vz=(f.vz||0)+dz/d*0.35;   // run away from the fight
        try{ if(f.state==='idle') f.state='walk'; }catch(e){} }
      else if(B.watchers.indexOf(f)>=0){ var wd=dist(f, B.center);
        if(wd>WATCH_DISTANCE+1.5){ var ux=(B.center.x-(f.x||0))/wd, uz=(B.center.z-(f.z||0))/wd;
          f.vx=(f.vx||0)+ux*0.2; f.vz=(f.vz||0)+uz*0.2;        // drift in to ringside
          try{ if(f.state==='idle') f.state='walk'; }catch(e){} }
        else if(wd<WATCH_DISTANCE-1){ var vx2=((f.x||0)-B.center.x)/wd, vz2=((f.z||0)-B.center.z)/wd;
          f.vx=(f.vx||0)+vx2*0.15; f.vz=(f.vz||0)+vz2*0.15; }  // too close — back off a step
        try{ if(f.state==='walk' && wd<=WATCH_DISTANCE+1.5) f.state='idle'; }catch(e){} } } }
  function finishBrawl(reason, winnerSide){ if(!B || B.status!=='active') return null;
    B.status='finished'; B.finish=reason; B.winnerSide=winnerSide;
    var loserSide=(winnerSide==null)?null:(winnerSide===0?1:0);
    var winners=winnerSide==null?[]:B[winnerSide===0?'sideA':'sideB'];
    var losers=loserSide==null?[]:B[loserSide===0?'sideA':'sideB'];
    var p=playerFighter();
    var playerWon=(winnerSide!=null && winners.indexOf(p)>=0);
    var playerLost=(winnerSide!=null && losers.indexOf(p)>=0);
    // Everyone goes back to passive roam: the fight is over, the world calms down.
    ['sideA','sideB'].forEach(function(sd){ B[sd].forEach(function(f){ sleepFighter(f);
      try{ if(f._rcWeapon) dropWeapon(f); }catch(e){} }); });
    B.watchers.forEach(function(f){ f._rcReaction=null; });
    B.callers=[];
    // ── aftermath (MDickie Aftermath.bb + Promos.bb ChangeRelationship, via the modules) ──
    try{ var U=uni(); var u=U&&U.get&&U.get();
      if(u){ var loserName=losers.length?nameOf(losers[0]):null;
        var winnerName=winners.length?nameOf(winners[0]):null;
        if(winnerName&&loserName&&winnerName!==loserName){
          u.rivalries=u.rivalries||{};
          var key=[winnerName,loserName].sort().join('::');
          u.rivalries[key]=(u.rivalries[key]||0)+10;
          u.news=u.news||[];
          u.news.push('A fight erupted backstage between '+winnerName+' and '+loserName+'.');
          if(u.fighters){ if(u.fighters[winnerName]) u.fighters[winnerName].momentum=
              Math.min(100,(u.fighters[winnerName].momentum||50)+8);
            if(u.fighters[loserName]){ u.fighters[loserName].momentum=
              Math.max(0,(u.fighters[loserName].momentum||50)-8);
              u.fighters[loserName].physical=Math.max(0,(u.fighters[loserName].physical||100)-15); } }
          if(U.save) U.save(u); }
        var S2=story();
        if(S2&&S2.changeRel&&winnerName&&loserName) S2.changeRel(winnerName, loserName, -1); } }catch(e){}
    try{ var R2=rpg(); if(R2&&R2.grantXP){ if(playerWon) R2.grantXP(me(), 50); else if(playerLost) R2.grantXP(me(), 15); } }catch(e){}
    try{ var W2=wedw(); if(W2&&W2.gain&&playerWon) W2.gain(20, 'brawl won'); }catch(e){}
    var s=load();
    if(playerWon) s.wins++; else if(playerLost) s.losses++; else s.draws++;
    recordBrawl({ when:Date.now(), vs:nameOf(B.primary), zone:B.zone, result:playerWon?'WIN':playerLost?'LOSS':'DRAW',
      finish:reason, via:B.via });
    var resultText = reason==='DRAW' ? 'DRAW — nobody left standing, nobody wins.'
      : reason==='BROKEN_UP' ? 'BROKEN UP — security ended it.'
      : reason==='ESCALATED' ? 'TAKEN TO THE RING.'
      : (playerWon?'YOU WIN THE BRAWL':playerLost?'YOU LOSE THE BRAWL':'BRAWL OVER');
    feed(resultText+' ('+reason.replace(/_/g,' ')+')', 'godwithin');
    callout(resultText);
    if(reason==='KO_10_COUNT') crowdReact(0.9, 'finish');
    // The poller lives with the roam, not the brawl — it keeps running (challenges roll on).
    var out=summary(); B=null; _flights=[];
    if(_panel && _panel.style.display!=='none') renderPanel();
    return out; }
  function summary(){ if(!B) return null;
    return { id:B.id, status:B.status, zone:B.zone, ticks:B.ticks,
      sideA:sideNames('sideA'), sideB:sideNames('sideB'),
      standingA:standing('sideA').map(nameOf), standingB:standing('sideB').map(nameOf),
      down:B.down, fled:B.fled.slice(), surrendered:B.surrendered.slice(),
      watchers:B.watchers.map(nameOf), callers:B.callers.map(function(c){ return nameOf(c.f); }),
      finish:B.finish, winnerSide:B.winnerSide, via:B.via }; }

  // ── WEAPONS FROM THE WORLD ──────────────────────────────────────────────────────────────────
  // MDickie: weapons are world objects — they lie around, you walk up and take one, you can
  // throw one, they break. Bannon already ships the physics (BANNON_ITEMS: spawn/pickup/
  // swing/drop + the 5-type catalog); this brick places the WE-named weapons in the world
  // and routes weapon damage through applyDamage (so the daemon multiplier, the team guard,
  // body-part damage and blood all still work — the in-match swingWeapon path is untouched).
  // There is no separate "weapon swing" button: you strike normally while holding a weapon
  // and the hit-path wrap adds the weapon's damage. That is the layer rule in action.
  function spawnZoneWeapons(){ var role=zoneRole();
    if(_worldWeaponsZone===role && _worldWeapons.length) return _worldWeapons;
    _worldWeapons=[]; _worldWeaponsZone=role;
    var I=items(); if(!I||!I.spawnWeapon) return _worldWeapons;
    var table=ZONE_WEAPONS[role]||[];
    for(var i=0;i<table.length;i++){ var row=table[i];
      var type=WE_WEAPON_MAP[row[0]]||'bat';
      try{ var w=I.spawnWeapon(type, row[1], row[2]);
        if(w){ w.label=row[0]; if(ONE_SHOT[row[0]]) w.durability=1; _worldWeapons.push(w); } }catch(e){} }
    return _worldWeapons; }
  function weaponsHere(){ spawnZoneWeapons(); return _worldWeapons.slice(); }
  function weaponsNear(f, range){ spawnZoneWeapons();
    var out=[]; range=range||PICKUP_RANGE;
    for(var i=0;i<_worldWeapons.length;i++){ var w=_worldWeapons[i];
      if(w.state!=='idle') continue;
      if(Math.hypot((w.x||0)-(f.x||0),(w.z||0)-(f.z||0))<=range) out.push(w); }
    return out; }
  function pickupWeapon(f, w){ if(!f||!w) return { ok:false, reason:'no weapon' };
    if(f.heldWeapon||f._rcWeapon) return { ok:false, reason:'already holding one' };
    var d=Math.hypot((w.x||0)-(f.x||0),(w.z||0)-(f.z||0));
    if(d>PICKUP_RANGE) return { ok:false, reason:'too far', dist:Math.round(d*10)/10 };
    var I=items();
    var ok=false;
    try{ if(I&&I.pickupWeapon) ok=I.pickupWeapon(f, w); }catch(e){}
    if(!ok){ // BANNON_ITEMS absent or refused: hold it directly (same fields, same shape).
      w.state='held'; f.heldWeapon=w; ok=true; }
    if(ok){ f._rcWeapon=w;
      var idx=_worldWeapons.indexOf(w); if(idx>=0) _worldWeapons.splice(idx,1);
      feed(nameOf(f)+' picks up the '+w.label+'!', 'godwithin');
      return { ok:true, weapon:w.label }; }
    return { ok:false, reason:'pickup failed' }; }
  function dropWeapon(f){ if(!f||(!f.heldWeapon&&!f._rcWeapon)) return false;
    var w=f.heldWeapon||f._rcWeapon;
    var I=items();
    try{ if(I&&I.dropWeapon) I.dropWeapon(f); }catch(e){}
    f.heldWeapon=null; f._rcWeapon=null;
    if(w){ w.state='idle'; w.x=f.x||0; w.z=f.z||0;
      if(_worldWeapons.indexOf(w)<0) _worldWeapons.push(w); }
    return true; }
  function throwWeapon(f, target){ if(!f) return { ok:false, reason:'no fighter' };
    var w=f.heldWeapon||f._rcWeapon;
    if(!w) return { ok:false, reason:'not holding a weapon' };
    var to=target?{x:target.x||0,z:target.z||0}:{x:(f.x||0)+3,z:f.z||0};
    f.heldWeapon=null; f._rcWeapon=null;
    _flights.push({ w:w, from:{x:f.x||0,z:f.z||0}, to:to, ticksLeft:1, thrower:f });
    feed(nameOf(f)+' throws the '+w.label+'!', 'godwithin');
    return { ok:true, weapon:w.label }; }
  // ── ISLAND HELD PROPS (PR #196) ──────────────────────────────────────────────────────────
  // The Island brick holds the player's prop in ITS save (single-player state, so this is
  // player-only by construction) and exposes heldProp() / propDamage() for this lane to
  // read. A held Island weapon prop adds its damage to strikes through the same hit-path
  // wrap as a BANNON_ITEMS weapon — the Island rule (no fighting while walking around the
  // Island) is kept; the prop is still a weapon when you CAN fight, in God Within roam.
  // One weapon at a time: a held BANNON_ITEMS weapon wins; the Island prop is the fallback
  // when the hands are otherwise empty. Island props have no durability in the Island
  // brick, so they don't break — the bonus is flat. Non-weapon props (Apple, Phone, ...)
  // return null from propDamage and add nothing. Fully feature-detected: no Island brick,
  // no bonus, no crash.
  function islandHeld(){ try{ var I=island();
      if(!I || typeof I.heldProp!=='function' || typeof I.propDamage!=='function') return null;
      var id=I.heldProp(); if(!id) return null;
      var d=I.propDamage(id);
      if(typeof d!=='number' || d<=0) return null;
      var name=id;
      try{ if(typeof I.props==='function'){ var ps=I.props();
        for(var i=0;i<ps.length;i++){ if(ps[i] && ps[i].id===id && ps[i].name){ name=ps[i].name; break; } } } }catch(e){}
      return { id:id, name:name, damage:d };
    }catch(e){ return null; } }
  function islandPropBonus(attacker){ if(!attacker || !attacker.isPlayer) return 0;
    var p=islandHeld(); return p ? p.damage : 0; }
  // The weapon's extra damage on a strike, and the durability tick. Called from the
  // applyDamage wrap (the only place a weapon hit lands through the central path).
  function weaponHitBonus(attacker){ var w=attacker&&(attacker.heldWeapon||attacker._rcWeapon);
    if(!w) return islandPropBonus(attacker);   // no Bannon weapon in hand — an Island prop counts
    var bonus=(w.damage||12);
    w.durability=(w.durability==null)?3:w.durability-1;
    if(w.durability<=0){ try{ if(attacker) { attacker.heldWeapon=null; attacker._rcWeapon=null; } }catch(e){}
      feed('The '+w.label+' shattered on impact!', 'items'); }
    return bonus; }

  // ── CROWD ───────────────────────────────────────────────────────────────────────────────────
  // MDickie Pop(): the crowd reacts to MOMENTS, not to damage ticks. The engine already has
  // the API — window.crowdReaction(intensity) — so this brick calls it, scaled by the zone
  // (an arena crowd pops; nobody watches at home). The visible crowd is the WATCH-reaction
  // NPCs gathering at ringside — they ARE the crowd in the world.
  function crowdReact(intensity, reason){ var scaled=intensity*(zoneCfg().crowd||0.5);
    try{ if(window.crowdReaction && scaled>0.05) window.crowdReaction(Math.min(1, scaled)); }catch(e){}
    if(intensity>=0.7) feed('The crowd roars! ('+(reason||'big moment')+')', 'godwithin'); }

  // ── ESCALATE / FLEE / SURRENDER ─────────────────────────────────────────────────────────────
  // WE Manual: a confrontation ends in "a backstage brawl or a public showdown in the ring".
  // Escalation is the second half — the brawl becomes a booked match, hardcore stipulation
  // (it started as a brawl, so falls count anywhere), and the damage carries over: both men
  // start the match already beaten up. The match decides the aftermath, not the brawl.
  function escalateToMatch(){ if(!B || B.status!=='active') return { ok:false, reason:'no live brawl' };
    var p=playerFighter(), t=B.primary;
    if(!p||!t) return { ok:false, reason:'fighters gone' };
    var hpP=hpOf(p), hpT=hpOf(t);
    var pName=nameOf(p), tName=nameOf(t);
    // End the brawl WITHOUT the KO aftermath — the match decides it.
    var brawlZone=B.zone;
    ['sideA','sideB'].forEach(function(sd){ B[sd].forEach(function(f){ sleepFighter(f); }); });
    B.status='finished'; B.finish='ESCALATED'; B.winnerSide=null;
    stopPoller();
    try{ var s=load(); s.escalated=(s.escalated||0)+1;
      recordBrawl({ when:Date.now(), vs:tName, zone:brawlZone, result:'ESCALATED', finish:'ESCALATED', via:B.via }); }catch(e){}
    B=null; _flights=[];
    // Travel to the arena, then start the showdown as a real match.
    try{ var L=life();
      if(L&&L.places){ var pls=L.places();
        var dest=pls.filter(function(x){ return x.role==='ARENA'; })[0];
        if(dest&&L.goTo) L.goTo(dest.id); } }catch(e){}
    try{ window.MATCH_SETUP={ p1Name:pName, p2Name:tName, p1Control:'YOU', p2Control:'AI', type:'HARDCORE' }; }catch(e){}
    // NOTE: window.startFight, not bare startFight — this brick's own startFight(target)
    // (the brawl starter) shadows the engine's global in this scope; calling the bare
    // name here would no-op with no target and no match would ever start.
    if(typeof window.startFight==='function'){ try{ window.startFight(); }catch(e){ return { ok:false, reason:'startFight failed' }; } }
    else return { ok:false, reason:'no startFight' };
    // Damage carries over: both men start the match at their brawl-end hp (never below 1 —
    // a counted-out man does not start a match dead; the count already ended the brawl).
    try{ var fs=fightersList()||[];
      for(var i=0;i<fs.length;i++){ var f=fs[i];
        if(f&&nameOf(f)===pName){ if(typeof f.hp==='number'){ f.hp=clamp(hpP,1,maxHpOf(f)); } }
        if(f&&nameOf(f)===tName){ if(typeof f.hp==='number'){ f.hp=clamp(hpT,1,maxHpOf(f)); } } } }catch(e){}
    feed('The brawl becomes a MATCH — '+pName+' vs '+tName+', hardcore, damage carried over.', 'godwithin');
    callout('TAKEN TO THE RING', pName+' vs '+tName+' — HARDCORE');
    return { ok:true, match:{ p1:pName, p2:tName, type:'HARDCORE', hpCarried:{ p1:hpP, p2:hpT } } }; }
  function flee(){ if(!B || B.status!=='active') return { ok:false, reason:'no live brawl' };
    var p=playerFighter(); if(!p) return { ok:false, reason:'no player fighter' };
    var nm=nameOf(p);
    if(B.fled.indexOf(nm)<0) B.fled.push(nm);
    sleepFighter(p);
    feed(nm+' runs from the brawl!', 'godwithin');
    // If allies are still in the fight, the brawl goes on without you — tick() finishes it
    // when a side empties. If you were alone, it ends right now.
    if(inFight('sideA').length===0){ return finishBrawl('FLEE', 1); }
    return { ok:true, left:true, brawl:summary() }; }
  function surrender(){ if(!B || B.status!=='active') return { ok:false, reason:'no live brawl' };
    var p=playerFighter(); if(!p) return { ok:false, reason:'no player fighter' };
    B.surrendered.push(nameOf(p));
    sleepFighter(p);
    feed(nameOf(p)+' gives up!', 'godwithin');
    return finishBrawl('SURRENDER', 1); }

  // ── BEING CHALLENGED (the reverse of CHALLENGE) ─────────────────────────────────────────────
  // A rival with real heat and real aggression does not wait to be challenged — they come to
  // you. When one is close in roam, the FIGHT button becomes the answer: press it to accept,
  // walk away to decline. No new UI: the challenge is a feed line + the button label.
  var _challenger=null;
  function challenger(){ return _challenger; }
  function maybeChallenge(){ if(B) { _challenger=null; return; }
    if(!inRoam()) { _challenger=null; return; }
    var p=playerFighter(); if(!p) return;
    var fs=fightersList()||[];
    var best=null, bestHeat=0;
    for(var i=0;i<fs.length;i++){ var f=fs[i];
      if(!f||f===p||f._dwMob||f._dwBoss||isDown(f)) continue;
      if(dist(f, p)>2.4) continue;
      var nm=nameOf(f);
      var heat=0; try{ var U=uni(); if(U&&U.rivalry) heat=U.rivalry(null, me(), nm)||0; }catch(e){}
      var ai=deriveAI(nm, f);
      if(heat>=10 && ai.aggression>=2 && heat>bestHeat){ best=f; bestHeat=heat; } }
    if(best && best!==_challenger){ _challenger=best;
      feed(nameOf(best)+' is in your face — they want a fight! (FIGHT to accept, walk away to decline.)', 'godwithin');
      refreshFightButton(); }
    else if(!best && _challenger){ _challenger=null; refreshFightButton(); } }

  // ── HIT-PATH WIRING (the combat lane's owed work) ───────────────────────────────────────────
  // PR #186 limit #2 was "the 1.5x daemon damage is a flag, not a patched hit path — the
  // combat lane needs to read it in the strike path." PR #199 (WE_DW v1.1.0) resolved it
  // first, and better: transform() sets the player's powerMultiplier to base x 1.5 and the
  // engine's hit path already multiplies by powerMultiplier — so the 1.5x lands with no
  // combat code touched, and this wrap must NOT multiply by the flag on top (that would
  // double it to 2.25x). The flag read below is ONLY the fallback for WE_DW v1.0.0, which
  // set the flag but never applied it — detected by the absence of WE_DW's public
  // applyDaemonMult. The wrap is gated so hard that in-match combat cannot tell it is there:
  //   - the daemon fallback only applies when the flag is set AND the attacker is the player
  //     AND WE_DW v1.1.0 is not present to own the multiplier;
  //   - the team guard ONLY runs while a roam brawl is live (in a booked match every fighter
  //     is unflagged, so an unguarded canHit would block ALL in-match damage);
  //   - the weapon bonus only applies when the attacker is actually holding a weapon
  //     (BANNON_ITEMS weapon, or an Island held prop for the player);
  //   - first-hit-starts-brawl only fires in roam, with no brawl live, on an NPC target.
  var _origApplyDamage=null, _origOpponent=null, _origInitiateBrawl=null;
  function wrapApplyDamage(){ if(_origApplyDamage) return;
    if(typeof window.applyDamage!=='function') return;
    _origApplyDamage=window.applyDamage;
    window.applyDamage=function(opp, dmg, attacker, move, forceDown){
      if(!enabled()) return _origApplyDamage.call(this, opp, dmg, attacker, move, forceDown);
      move=move||{ power:50 };
      // TEAM GUARD (roam brawls only): same-team hits do not land. Devil Within's rule —
      // only figures of DIFFERENT teams can hit each other.
      if(B && B.status==='active' && opp && attacker){
        var ta=teamOf(attacker), tb=teamOf(opp);
        if(ta!=null && tb!=null && ta===tb) return; }
      var d=dmg;
      // DAEMON MULTIPLIER — exactly once. WE_DW v1.1.0 (PR #199) OWNS it: transform() sets
      // the player's powerMultiplier to base x 1.5 and the engine's hit path multiplies by
      // powerMultiplier, so the 1.5x is already in the damage by the time _origApplyDamage
      // runs. Only when v1.1.0 is NOT present (no public applyDaemonMult — i.e. v1.0.0,
      // which set the flag but never applied it) does this wrap apply the flag itself.
      // Applying the flag on top of v1.1.0 would double the mult to 2.25x.
      try{ var mult=window.BANNON_DAEMON_DMG_MULT;
        var W3=wedw();
        var wedwOwnsMult=!!(W3 && typeof W3.applyDaemonMult==='function');
        if(!wedwOwnsMult && attacker && attacker.isPlayer && typeof mult==='number' && mult!==1) d=d*mult; }catch(e){}
      // WEAPON BONUS: a strike while holding a weapon hits with the weapon too
      // (BANNON_ITEMS weapon, or an Island held prop for the player).
      try{ if(attacker) d=d+weaponHitBonus(attacker); }catch(e){}
      var hpBefore=hpOf(opp);
      _origApplyDamage.call(this, opp, d, attacker, move, forceDown);
      // FIRST HIT STARTS THE FIGHT (MDickie): walk up and punch someone in roam and you are
      // in a brawl — no menu, no button. The punch lands first, then the brawl begins.
      if(!B && inRoam() && attacker && attacker.isPlayer && opp && !opp.isPlayer
          && !opp._dwMob && !opp._dwBoss && !isDown(opp)){
        try{ startFight(opp, { via:'punch' }); }catch(e){} }
      // A KO feeds the daemon gauge (WE_DW's rule: +20 on a KO).
      if(B && opp && hpBefore>0 && hpOf(opp)<=0 && attacker && attacker.isPlayer){
        try{ var W=wedw(); if(W&&W.gain) W.gain(20, 'KO'); }catch(e){}
        crowdReact(0.6, 'knockdown'); }
      // Big shots pop the crowd — in a brawl only (in-match, the engine already pops it).
      if(B && move.power>70) crowdReact(0.6, 'big shot'); };
    window.applyDamage._rc=true; }
  // opponent(): in a booked match it is fighters[0] <-> fighters[1]. In a roam brawl with N
  // fighters that is wrong for everyone — the player can only ever hit fighters[1], and an
  // ally NPC's "opponent" is always the player. During a live brawl, and ONLY then, every
  // participant's opponent is their NEAREST ENEMY-TEAM fighter. That one override fixes
  // player targeting AND multi-attacker AI targeting (updateAI strikes opponent()).
  function wrapOpponent(){ if(_origOpponent) return;
    if(typeof Fighter==='undefined' || !Fighter.prototype || !Fighter.prototype.opponent) return;
    _origOpponent=Fighter.prototype.opponent;
    Fighter.prototype.opponent=function(){
      if(B && B.status==='active' && inBrawl(this)){
        var fs=fightersList()||[];
        var myTeam=teamOf(this), best=null, bd=Infinity;
        for(var i=0;i<fs.length;i++){ var f=fs[i];
          if(!f||f===this||isDown(f)||isGone(f, fs)) continue;
          var t=teamOf(f);
          if(t==null||t===myTeam) continue;
          var d=dist(this, f);
          if(d<bd){ bd=d; best=f; } }
        if(best) return best; }
      return _origOpponent.call(this); };
    Fighter.prototype.opponent._rc=true; }
  function wrapInitiateBrawl(){ var O=ow(); if(!O||!O.initiateBrawl||_origInitiateBrawl) return;
    _origInitiateBrawl=O.initiateBrawl;
    O.initiateBrawl=function(target){
      var r=_origInitiateBrawl.apply(this, arguments);
      // startFight() calls the original under the guard and runs beginBrawl itself — this
      // tail only fires for callers that came straight here (the BRAWL button, WE_DW's
      // startBrawl). Chain-safe with WE_DW's own wrap: both call through.
      if(!_inStart && target && enabled() && inRoam() && (!B || B.status!=='active')){
        try{ beginBrawl(target, { via:'brawl' }); }catch(e){} }
      return r; };
    O.initiateBrawl._rc=true; }

  // ── UI ──────────────────────────────────────────────────────────────────────────────────────
  // The FIGHT button is APPENDED to the interact box — never innerHTML-replaced (OPEN_WORLD
  // already replaced the box once; wiping it again would kill the TALK/BRAWL buttons).
  // Presentation standard: no full-screen text, no centre-screen callouts. Brawl start and
  // finish go through announce() (the small broadcast lower-third); everything else is the
  // event feed. Buttons and the panel are UI, not on-screen callouts.
  var _panel=null, _panelPoll=null;
  function refreshFightButton(){ try{
    var b=document.getElementById('gwFightBtn'); if(!b) return;
    b.textContent=_challenger?('FIGHT! ('+nameOf(_challenger).replace(/_/g,' ')+' WANTS YOU)'):'FIGHT';
    b.style.background=_challenger?'#7a1a1a':'';
  }catch(e){} }
  function addFightButton(){ try{
    var box=document.getElementById('gwInteract'); if(!box) return;
    if(document.getElementById('gwFightBtn')){ refreshFightButton(); return; }
    var b=document.createElement('button'); b.id='gwFightBtn'; b.textContent='FIGHT';
    b.title='Start a fight with the nearest person — anywhere, MDickie style';
    b.addEventListener('click', function(){
      try{ var G=gw(); var t=G&&G.nearestNPC?G.nearestNPC():null;
        if(!t){ var p=playerFighter(), fs=fightersList()||[], bd=2.4;
          for(var i=0;i<fs.length;i++){ if(fs[i]!==p&&fs[i]&&!isDown(fs[i])){ var d=dist(fs[i],p); if(d<bd){ bd=d; t=fs[i]; } } } }
        if(t) startFight(t, { via:'fight-button' });
        else feed('Nobody close enough to fight.', 'godwithin'); }catch(e){}
      box.style.display='none'; });
    // OPEN_WORLD put the buttons in a flex row; append to it if it exists, else to the box.
    var row=box.querySelector('div[style*="flex"]');
    if(row) row.appendChild(b); else box.appendChild(b);
    refreshFightButton();
  }catch(e){} }
  function addBannerButton(){ try{
    var banner=document.getElementById('gwBanner'); if(!banner) return;
    if(document.getElementById('gwRoamCombatBtn')) return;
    var b=document.createElement('button'); b.id='gwRoamCombatBtn'; b.textContent='⚔ ROAM FIGHT';
    b.style.cssText='margin-left:6px;padding:4px 8px;background:#1a0e22;color:#ff9a9a;border:1px solid #a54a4a;border-radius:5px;cursor:pointer;font:bold 11px system-ui,sans-serif;';
    b.addEventListener('click', function(){ togglePanel(); });
    banner.appendChild(b);
  }catch(e){} }
  function togglePanel(){ if(_panel&&_panel.style.display!=='none'){ _panel.style.display='none'; return false; }
    renderPanel(); return true; }
  function renderPanel(){ try{
    if(!_panel){ _panel=document.createElement('div'); _panel.id='gwRoamCombatPanel';
      _panel.style.cssText='position:fixed;right:10px;bottom:86px;z-index:9999;width:264px;max-height:46vh;overflow:auto;'+
        'background:rgba(20,8,8,.92);border:1px solid #a54a4a;border-radius:8px;padding:10px;color:#ffdcdc;'+
        'font:11px system-ui,sans-serif;';
      document.body.appendChild(_panel); }
    _panel.style.display='block';
    var s=load(), sm=summary(), p=playerFighter();
    var held=p&&(p.heldWeapon||p._rcWeapon);
    var islHeld=!held?islandHeld():null;
    var html='<div style="font-weight:bold;letter-spacing:1px;color:#ff9a6a;">ROAM COMBAT · GOD WITHIN</div>';
    html+='<div style="margin-top:4px;">Record: '+s.wins+'W – '+s.losses+'L – '+s.draws+'D · Escalated: '+(s.escalated||0)+' · Heat: '+(s.heat||0)+'</div>';
    if(sm){ html+='<div style="margin-top:6px;font-weight:bold;">BRAWL — '+sm.zone+' ('+Math.floor(sm.ticks/2)+'s)</div>';
      html+='<div>YOU: '+sm.standingA.join(', ')+'</div>';
      html+='<div>THEM: '+sm.standingB.join(', ')+'</div>';
      var downs=Object.keys(sm.down);
      if(downs.length) html+='<div style="color:#ffcc66;">DOWN: '+downs.map(function(n){ return n+' '+Math.ceil(sm.down[n]/2); }).join(', ')+'</div>';
      if(sm.fled.length) html+='<div>FLED: '+sm.fled.join(', ')+'</div>';
      if(sm.watchers.length) html+='<div style="color:#9aabbb;">Watching: '+sm.watchers.join(', ')+'</div>';
      html+='<button data-rc="escalate" style="width:100%;margin:4px 0 2px;padding:6px;background:#5a1a1a;color:#fff;border:1px solid #a55;border-radius:5px;cursor:pointer;">TAKE IT TO THE RING (HARDCORE MATCH)</button>';
      html+='<button data-rc="flee" style="width:100%;margin:2px 0;padding:6px;background:#222;color:#ffdcdc;border:1px solid #666;border-radius:5px;cursor:pointer;">FLEE</button>';
      html+='<button data-rc="surrender" style="width:100%;margin:2px 0;padding:6px;background:#222;color:#ffdcdc;border:1px solid #666;border-radius:5px;cursor:pointer;">GIVE UP</button>';
    } else { html+='<div style="margin-top:6px;color:#9aabbb;">No brawl going. Walk up to anyone and hit FIGHT — or just punch them.</div>';
      if(_challenger) html+='<div style="margin-top:4px;color:#ffcc66;">'+nameOf(_challenger)+' wants a fight!</div>'; }
    html+='<div style="margin-top:6px;">Weapon: '+(held?held.label:(islHeld?islHeld.name+' (Island)':'none'))+'</div>';
    if(!held && !islHeld){ var near=p?weaponsNear(p, 6):[];
      if(near.length) html+='<button data-rc="pickup" style="width:100%;margin:2px 0;padding:6px;background:#1a2a1a;color:#dce8ff;border:1px solid #3a7a5a;border-radius:5px;cursor:pointer;">PICK UP '+near[0].label.toUpperCase()+'</button>';
      else html+='<div style="color:#9aabbb;">No weapon within reach.</div>'; }
    else if(held) { html+='<button data-rc="drop" style="width:100%;margin:2px 0;padding:6px;background:#222;color:#dce8ff;border:1px solid #666;border-radius:5px;cursor:pointer;">DROP '+held.label.toUpperCase()+'</button>';
      html+='<button data-rc="throw" style="width:100%;margin:2px 0;padding:6px;background:#222;color:#dce8ff;border:1px solid #666;border-radius:5px;cursor:pointer;">THROW '+held.label.toUpperCase()+'</button>'; }
    else { html+='<button data-rc="drop-island" style="width:100%;margin:2px 0;padding:6px;background:#222;color:#dce8ff;border:1px solid #666;border-radius:5px;cursor:pointer;">DROP '+islHeld.name.toUpperCase()+' (ISLAND)</button>'; }
    html+='<div style="margin-top:6px;color:#9a8abb;">Free-roam combat v'+VERSION+'. Mix: docs/ROAM_COMBAT_MIX.md</div>';
    _panel.innerHTML=html;
    _panel.querySelectorAll('[data-rc]').forEach(function(btn){ btn.addEventListener('click', function(){
      var k=btn.getAttribute('data-rc');
      try{
        if(k==='escalate') escalateToMatch();
        else if(k==='flee') flee();
        else if(k==='surrender') surrender();
        else if(k==='pickup'){ var pp=playerFighter(); var nw=pp?weaponsNear(pp, PICKUP_RANGE):[];
          if(nw.length) pickupWeapon(pp, nw[0]); else feed('Walk closer to the weapon first.', 'godwithin'); }
        else if(k==='drop'){ var dp=playerFighter(); if(dp) dropWeapon(dp); }
        else if(k==='drop-island'){ try{ var I3=island(); if(I3&&I3.dropProp) I3.dropProp(); }catch(e){} }
        else if(k==='throw'){ var tp=playerFighter(); var tgt=B?B.primary:null;
          if(tp) throwWeapon(tp, tgt); }
      }catch(e){}
      setTimeout(renderPanel, 60);
    }); });
  }catch(e){} }

  // ── INIT — layer onto the shipped spine without touching its code ────────────────────────
  var _inited=false;
  function init(){ if(_inited) return; _inited=true;
    wrapApplyDamage();
    wrapOpponent();
    wrapInitiateBrawl();
    // The roam start/stop wraps: our pollers + UI live and die with the roam. Chain-safe
    // with WE_DW's wraps (each calls the previous version through).
    try{ var G0=gw();
      if(G0&&G0.start&&!G0.start._rc){ var _start=G0.start;
        G0.start=function(){ var r=_start.apply(this, arguments);
          try{ startPoller(); addFightButton(); addBannerButton(); spawnZoneWeapons(); }catch(e){}
          return r; }; G0.start._rc=true; }
      if(G0&&G0.stop&&!G0.stop._rc){ var _stop=G0.stop;
        G0.stop=function(){ var r=_stop.apply(this, arguments);
          try{ if(B) finishBrawl('DRAW', null); stopPoller(); _challenger=null;
            if(_panel) _panel.style.display='none'; }catch(e){}
          return r; }; G0.stop._rc=true; }
    }catch(e){}
    // If the game is already roaming when this brick loads, wire the UI now.
    try{ if(inRoam()){ addFightButton(); addBannerButton(); spawnZoneWeapons(); } }catch(e){}
    try{ console.log('%c[BANNON_ROAM_COMBAT] v'+VERSION+' — free-roam combat loaded (kill switch: window.BANNON_ROAM_COMBAT_ENABLED=false)','color:#ff9a9a'); }catch(e){} }
  function status(){ var s=load();
    return { version:VERSION, enabled:enabled(), inRoam:inRoam(), brawl:summary(),
      record:{ wins:s.wins, losses:s.losses, draws:s.draws, escalated:s.escalated||0, heat:s.heat||0 },
      challenger:_challenger?nameOf(_challenger):null, zone:zoneRole(),
      worldWeapons:_worldWeapons.map(function(w){ return w.label; }),
      modules:{ life:!!life(), universe:!!uni(), story:!!story(), rpg:!!rpg(), godwithin:!!gw(),
        openWorld:!!ow(), weDw:!!wedw(), island:!!island(), items:!!items(), rules:!!rules(),
        applyDamageWrapped:!!_origApplyDamage, opponentWrapped:!!_origOpponent } }; }

  init();
  return { VERSION:VERSION, KEY:KEY, enabled:enabled, setEnabled:function(v){ window.BANNON_ROAM_COMBAT_ENABLED=!!v; },
    save:save, load:load, state:load, resetSave:resetSave, status:status,
    startFight:startFight, beginBrawl:beginBrawl, brawl:brawl, summary:summary, tick:tick,
    finishBrawl:finishBrawl, escalateToMatch:escalateToMatch, flee:flee, surrender:surrender,
    challenger:challenger, maybeChallenge:maybeChallenge,
    deriveAI:deriveAI, decideReaction:decideReaction,
    weaponsHere:weaponsHere, weaponsNear:weaponsNear, pickupWeapon:pickupWeapon,
    dropWeapon:dropWeapon, throwWeapon:throwWeapon, spawnZoneWeapons:spawnZoneWeapons,
    islandHeld:islandHeld, islandPropBonus:islandPropBonus, weaponHitBonus:weaponHitBonus,
    crowdReact:crowdReact, teamOf:teamOf,
    togglePanel:togglePanel, renderPanel:renderPanel, addFightButton:addFightButton,
    data:{ weapons:WE_WEAPON_MAP, oneShot:ONE_SHOT, zoneWeapons:ZONE_WEAPONS, zones:ZONES,
      reactionRadius:REACTION_RADIUS, watchDistance:WATCH_DISTANCE, pickupRange:PICKUP_RANGE,
      countTicks:COUNT_TICKS, brawlMaxTicks:BRAWL_MAX_TICKS, callHelpTicks:CALL_HELP_TICKS } };
})();
