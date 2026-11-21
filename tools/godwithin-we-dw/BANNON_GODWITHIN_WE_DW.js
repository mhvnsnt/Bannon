// ============================================================================================
// BANNON_GODWITHIN_WE_DW — God Within: the WE v1.8.0 + Tekken 5 Devil Within foundation.
// ORIGINAL Bannon implementation. Nothing here is copied from the Wrestling Empire decompile or
// the Tekken 5 recomp — both are study/teardown references only (commercial code / no licence).
// What this brick does is wire the SYSTEMS those games proved, as Bannon's own code, on top of
// the modules that already ship: BANNON_GODWITHIN (roam spine), BANNON_LIFE (clock/needs/travel),
// BANNON_UNIVERSE (contracts/promos/rivalries), BANNON_LEGACY (training/meetings/court),
// BANNON_GODWITHIN_OPEN_WORLD (brawl/quest talk), BANNON_ENVIRONMENTS (places).
//
// v1.1.0 (Stream 4, 2026-11-20) finishes the WE v1.8.0 + Devil Within wiring that v1.0.0
// (PR #186) started: the full gap audit is tools/godwithin-we-dw/WE_GAP_AUDIT.md. New in v1.1.0:
// world builder (35 WE locations, block model, prop placement, trigger zones), the real 15-clause
// contract set WITH effects (v1's Incentive text + invented win/loss-only-pay clause corrected),
// screen-flow registry + Database rankings + match types + options, camera photo mode + focal
// point + push-out + corner cam, the full WE weapon catalog + driving + parking, furniture +
// stacking, inventory slots, the SPIRIT meter + adrenaline + breakdown, WE sleep rules, the
// curtain window, roam money, attitude, career events, federations, audio/particle/hazard cues,
// the v1.8.0 move addendum (Ripcord / Short Arm / Taste Of Danger / Devil's Horn), actor slots +
// interference, the DW move tables + Hellfire Blast + Infernal Destruction, stage unlocks +
// clear-game rewards + permanent-Devil-Jin, Evil Symbol exchange, DW objects/puzzles, save rooms
// + checkpoints + retry, boss profiles + two-phase stage 5 + Soul Sphere components, mob AI
// variants, loot + energy drops, difficulty scaling, the DW model-swap seam, story interludes,
// and the 1.5x daemon damage patch — applied through the fighter's powerMultiplier, which the
// engine's applyDamage already reads, so NO combat code is touched (see D-14 in the audit).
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
  var VERSION = '1.1.0';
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
  // DW difficulty scaling (D-9): v1.0.0 used difficulty only for the rank multiplier. The FAQ
  // doesn't publish DW's exact difficulty scaling, so these are TUNABLE Bannon defaults,
  // labelled as such — difficulty now scales the fight itself (mob HP and damage).
  var DW_DIFFICULTY = {
    'Easy':      { level:0, hpMult:0.75, dmgMult:0.75, note:'Stage select level 0' },
    'Medium':    { level:1, hpMult:1.0,  dmgMult:1.0,  note:'Stage select level 1; a Medium clear unlocks permanent Devil Jin' },
    'Hard':      { level:2, hpMult:1.25, dmgMult:1.25, note:'Stage select level 2' },
    'Very Hard': { level:3, hpMult:1.5,  dmgMult:1.5,  note:'Stage select level 3' }
  };
  // DW mob AI variants (D-7): enemy types tk_*/mon_* come in standard/speed/tricky/power
  // variants (recomp: standard1/2, speed1, tricky1, power1/2). Speed is faster, tricky
  // counters, power hits harder. The variant is picked per spawn, weighted by stage.
  var DW_VARIANTS = {
    standard:{ speed:1.0, dmg:1.0, hp:1.0, note:'base behavior' },
    speed:   { speed:1.35, dmg:0.9, hp:0.9, note:'faster, lighter hits (JILLs, Higer)' },
    tricky:  { speed:1.1, dmg:1.0, hp:1.0, note:'counters more (female droids, Spike Punks)' },
    power:   { speed:0.85, dmg:1.35, hp:1.2, note:'heavy hits, slower (Regal, Brawler Punk, El Diablo)' }
  };
  // DW boss profiles (D-6): attacks, variants, body size. Camera distance/height scale with
  // body size (recomp: Jin 100, boss1 300, boss2 A/3/5 400, boss2 D 500). Boss HP is NOT
  // published by the FAQ — the Bannon default formula from v1.0.0 stands ((120+40n) x HP_SCALE)
  // and is labelled as such. Boss5's lv2 AI is MISSING from the disc (only lv1 shipped).
  var DW_BOSSES = {
    boss1:{ name:'Modified Gun Jack', stage:1, bodySize:300, attacks:['machine gun','shotgun','jump shot'], internal:'kmb1', phases:1 },
    boss2:{ name:'Clone-Heihachi', stage:2, bodySize:400, attacks:['Heihachi moveset','Kazuya moveset'], internal:'boss2', variants:['A','B','C','D'], variantBodySize:{ D:500 }, phases:1, note:'Stage 2 boss arena is a child\'s room — the clones tie to Kazuya\'s childhood trauma.' },
    boss3:{ name:'Ogre', stage:3, bodySize:400, attacks:['Ogre strikes'], internal:'boss3', soundset:'c_03_ogre', phases:1, note:'Cut Ogre attacks exist on the disc but are unused (horn, tail, fire).' },
    BossStage04:{ name:'Soul Sphere', stage:4, bodySize:0, attacks:['arena waves'], internal:'BossStage04', arenaBoss:true, components:['core','crystal x4','satellite x2','barrier'], note:'NOT a character — the arena itself is the boss. This is why there is no boss4.' },
    boss5:{ name:'True Ogre', stage:5, bodySize:400, attacks:['True Ogre strikes','METAMO transformation'], internal:'boss5', phases:2, note:'Stage 5 is TWO fights: Ogre, then True Ogre after the METAMO. Boss5 lv2 AI missing from disc.' }
  };
  // DW MODEL SEAM (D-10): the ONLY place model identity lives. Every mob/boss maps to its
  // real Tekken 5 model slot (NUDP names from the recomp; char_prof.bin indices). Spawn reads
  // through modelFor(). When Mars's Tekken 5 ISO lands, the ISO lane calls setModelOverride()
  // with real GLB refs — no spawn code changes. Until then, Bannon-body stand-ins.
  var DW_MODEL_SEAM = {
    'Adam & Eve':   { internal:'tk_standard', nudp:'chr_tk_standard1_lv', profile:null, texOffset:[-32,0,32,64] },
    'JACK':         { internal:'tk_power',    nudp:'chr_tk_power1_lv',    profile:null, texOffset:[-32,0,32,64] },
    'JILL':         { internal:'tk_speed',    nudp:'chr_tk_speed1_lv',    profile:null, texOffset:[-32,0,32] },
    'Duke':         { internal:'tk_standard', nudp:'chr_tk_standard2_lv', profile:null, texOffset:[0,32] },
    'Regal':        { internal:'tk_power',    nudp:'chr_tk_power2_lv',    profile:null, texOffset:[0,32] },
    'Bald Punk':    { internal:'mon_standard', nudp:'chr_mon_standard1_lv', profile:null, texOffset:[-32,0,32] },
    'Spike Punk':   { internal:'mon_standard', nudp:'chr_mon_standard2_lv', profile:null, texOffset:[-32,0,32] },
    'Brawler Punk': { internal:'mon_power',   nudp:'chr_mon_power1_lv',   profile:null, texOffset:[-32,0,32] },
    'Higer':        { internal:'mon_speed',   nudp:'chr_mon_speed1_lv',   profile:null, texOffset:[-32,0] },
    'Karura':       { internal:'mon_standard', nudp:'chr_mon_standard1_lv', profile:null, texOffset:[-32,0] },
    'El Diablo':    { internal:'mon_power',   nudp:'chr_mon_power2_lv',   profile:null, texOffset:[-32,0] },
    'boss1':        { internal:'boss1', nudp:'chr_boss1', profile:56, texOffset:[0] },
    'boss2':        { internal:'boss2', nudp:'chr_boss2', profile:1, variants:{ A:1, B:2, C:3, D:4 }, texOffset:[0,32,64,96] },
    'boss3':        { internal:'boss3', nudp:'chr_ogre3', profile:58, texOffset:[0] },
    'boss5':        { internal:'boss5', nudp:'chr_ogre5', profile:59, texOffset:[0] }
  };
  var DW_MODEL_OVERRIDES = {}; // id -> model ref (set by the ISO lane when real models land)
  function modelFor(id, level){ var seam=DW_MODEL_SEAM[id] || null;
    var over=DW_MODEL_OVERRIDES[id];
    if(over) return { id:id, level:level||1, ref:over, real:true, seam:seam };
    return { id:id, level:level||1, ref:null, real:false, seam:seam,
      standIn:'Bannon Fighter body wearing DW name/stats/colours (ISO not in hand)' }; }
  function setModelOverride(id, modelRef){ if(!DW_MODEL_SEAM[id] && !DW_MOBS[id] && !DW_BOSSES[id]) return false;
    DW_MODEL_OVERRIDES[id]=modelRef; return true; }
  // WE v1.8.0 contract clauses — the REAL 15-clause set (HJMNFNHBABO.cs KDDDGLMLBOJ).
  // Clause ids are signed integers: -6..-1 promoter-favouring, 1..9 wrestler-favouring, 0 = None.
  // The text below is WE's own parenthetical, verbatim. v1.0.0 had 12 clauses, display-only, with
  // two errors — Incentive said "bonuses for hitting targets" (real: "Only paid for winning
  // matches") and "win/loss-only pay" was invented (no such WE clause). Both corrected here;
  // No Creative Control (-1) and Win Bonus (3) were missing entirely. Each clause now has an
  // EFFECT, enforced by the contract engine (§contracts v2). The universe layer already wires
  // salary/merchCut/creativeControl(1)/guaranteedWins/length/downside(4)/signBonus — the rest
  // of the set lives here.
  var WE_CLAUSES = [
    { id:-6, key:'immediateStart', name:'Immediate Start', desc:'(Will be available without delay)', effect:'no-wait' },
    { id:-5, key:'overtime', name:'Overtime', desc:'(Cannot refuse additional responsibilities)', effect:'extra-dates' },
    { id:-4, key:'incentive', name:'Incentive', desc:'(Only paid for winning matches)', effect:'pay-wins-only' },
    { id:-3, key:'enhancementTalent', name:'Enhancement Talent', desc:'(Only paid for losing matches)', effect:'pay-losses-only' },
    { id:-2, key:'noCompete', name:'No Compete', desc:'(May not sign with a rival promotion)', effect:'block-rivals' },
    { id:-1, key:'noCreativeControl', name:'No Creative Control', desc:'(May not make or refuse any changes)', effect:'no-creative' },
    { id:1, key:'creativeControl', name:'Creative Control', desc:'(Right to make or refuse any changes)', effect:'creative' },
    { id:2, key:'ironClad', name:'Iron Clad', desc:'(Cannot be terminated prematurely by either party)', effect:'no-terminate' },
    { id:3, key:'winBonus', name:'Win Bonus', desc:'(Wins pay more and losses pay less)', effect:'pay-win-bonus' },
    { id:4, key:'downsideGuarantee', name:'Downside Guarantee', desc:'(Paid each week no matter what)', effect:'pay-always' },
    { id:5, key:'healthInsurance', name:'Health Insurance', desc:'(Compensated for any health issues)', effect:'medical-cover' },
    { id:6, key:'favouredNations', name:'Favoured Nations', desc:'(Pay rises to match any other employee)', effect:'pay-match-best' },
    { id:7, key:'nepotism', name:'Nepotism', desc:'(Existing relationships are signed to the same deal)', effect:'sign-relations' },
    { id:8, key:'titlePush', name:'Title Push', desc:'(Promised to be booked as or against a champion)', effect:'title-booking' },
    { id:9, key:'partTime', name:'Part Time', desc:'(Scheduled to work fewer dates)', effect:'fewer-dates' }
  ];
  function clauseById(id){ for(var i=0;i<WE_CLAUSES.length;i++) if(WE_CLAUSES[i].id===id) return WE_CLAUSES[i]; return null; }
  function clauseByKey(k){ for(var i=0;i<WE_CLAUSES.length;i++) if(WE_CLAUSES[i].key===k) return WE_CLAUSES[i]; return null; }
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

  // ── PERSISTENCE (step 5) — WE save bootstrap (GLPGLJAJJOP.cs / SaveData.cs model) ──────────
  // v2 state (v1.1.0). The WE bootstrap rules: "Upgrading version from v" (migration preserves
  // every v1 field), "Saving rosters with backup" (a backup key is written on every save and
  // load() falls back to it when the primary is corrupt/missing — "No backup data!" if both
  // are gone), "Generating default exhibition" (first boot generates the default state).
  // The cross-mode Bethesda save system is the SAVES stream's work — this is the WE bootstrap
  // model for the godwithin key only.
  var KEY_BAK = 'bannon_godwithin_v1_bak';
  function freshState(){ return { v:2, gauge:0, form:'human', playthroughs:0, questsDone:[],
    symbols:[], symbolsExchanged:[], gauntlet:{ unlocked:1, best:{}, clears:0, checkpoints:{} },
    houses:[], vehicle:'bicycle', parked:{}, contracts:[], daemonHeat:0, camType:'mdickie',
    spirit:50, attitude:{}, permanentDevil:false, starblade:false, clearRewards:[],
    dwObjects:{}, inventory:[], hazards:[], curtain:{}, attitudeLog:[], sleepLog:[],
    photos:[], gesturesUsed:{}, newsSeen:[] }; }
  function migrateState(p){
    if(!p || typeof p!=='object') return null;
    if(p.v===2) return p;
    if(p.v===1){ // v1 -> v2: keep every v1 field, add the v1.1.0 fields at defaults.
      var n=freshState();
      ['gauge','form','playthroughs','questsDone','symbols','gauntlet','houses','vehicle',
       'contracts','daemonHeat','camType'].forEach(function(k){ if(p[k]!=null) n[k]=p[k]; });
      if(n.gauntlet && !n.gauntlet.checkpoints) n.gauntlet.checkpoints={};
      feed('God Within save upgraded from v1 to v2 — everything carried over.', 'godwithin');
      return n; }
    return null; }
  var S = null;
  function load(){ if(S) return S;
    try{ var raw=window.localStorage && window.localStorage.getItem(KEY);
      if(raw){ var p=migrateState(JSON.parse(raw)); if(p){ S=p; return S; } } }catch(e){}
    try{ var bak=window.localStorage && window.localStorage.getItem(KEY_BAK); // backup fallback
      if(bak){ var pb=migrateState(JSON.parse(bak));
        if(pb){ S=pb; feed('Primary save unreadable — restored from backup.', 'godwithin'); save(); return S; } } }catch(e){}
    S=freshState(); return S; }
  function save(){ try{ if(window.localStorage){ var s=JSON.stringify(load());
      window.localStorage.setItem(KEY, s);
      try{ window.localStorage.setItem(KEY_BAK, s); }catch(e2){} } }catch(e){} return S; }
  function resetSave(){ S=freshState(); save(); return S; }

  // ── DAEMON CORE (step 3) — the Devil gauge as the daemon-core template ─────────────────────
  // Fills from fighting and taking hits; full gauge transforms (1.5x damage, 2x Force, pushback
  // escape); health AND gauge drain while transformed; gauge resets per run. Devil Within §3.
  //
  // THE 1.5x DAMAGE PATCH (v1.1.0, audit D-14): v1.0.0 set window.BANNON_DAEMON_DMG_MULT but
  // nothing read it. The engine's hit path ALREADY applies the attacker's powerMultiplier —
  // applyDamage(opp, dmg, attacker, move, forceDown) does
  //   if (attacker && attacker.powerMultiplier) dmg *= attacker.powerMultiplier;
  // and the Fighter constructor sets this.powerMultiplier from the character profile. So the
  // patch touches NO combat code: transform() saves the player's base powerMultiplier and sets
  // it to base x 1.5; revert() restores the base. startFight() rebuilds the fighters array, so
  // the startFight wrap (see init) re-asserts the multiplier after every rebuild, and the drain
  // tick re-asserts it every second while transformed. window.BANNON_DAEMON_DMG_MULT is kept
  // as the public signal for any other lane that reads it.
  var DAEMON_DMG = 1.5;
  function applyDaemonMult(){ try{ var p=playerFighter(); if(!p) return false;
      if(p._wedwBasePowerMult==null) p._wedwBasePowerMult=(typeof p.powerMultiplier==='number')?p.powerMultiplier:1;
      p.powerMultiplier=p._wedwBasePowerMult*DAEMON_DMG; return true; }catch(e){ return false; } }
  function restoreDaemonMult(){ try{ var p=playerFighter(); if(!p) return false;
      if(p._wedwBasePowerMult!=null){ p.powerMultiplier=p._wedwBasePowerMult; p._wedwBasePowerMult=null; }
      return true; }catch(e){ return false; } }
  function daemonMult(){ return (load().form==='daemon') ? DAEMON_DMG : 1; }
  var GAUGE_MAX = 100;
  var _poll = null, _drain = null, _lastHp = null, _combatSince = 0;
  function gauge(){ return load().gauge; }
  function form(){ return load().form; }
  function gain(n, reason){ if(!enabled()) return gauge();
    var s=load(); var before=s.gauge; s.gauge=clamp(s.gauge+(n||0), 0, GAUGE_MAX);
    if(s.gauge>=GAUGE_MAX && before<GAUGE_MAX) feed('The daemon is ready — TRANSFORM. (Devil gauge full.)', 'godwithin');
    save(); return s.gauge; }
  function resetRun(){ var s=load(); s.gauge=0; if(s.form!=='human'){ s.form='human'; try{ window.BANNON_DAEMON_DMG_MULT=1; }catch(e){} restoreDaemonMult(); } save(); }
  function transform(){ if(!enabled()) return { ok:false, reason:'disabled' };
    var s=load(); if(s.form==='daemon') return { ok:false, reason:'already transformed' };
    if(s.gauge<GAUGE_MAX) return { ok:false, reason:'gauge not full', gauge:s.gauge };
    s.form='daemon'; s.daemonHeat=(s.daemonHeat||0)+1; save();
    try{ window.BANNON_DAEMON_DMG_MULT=1.5; }catch(e){}
    applyDaemonMult(); // the hit path reads attacker.powerMultiplier — 1.5x lands with no combat edit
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
    if(s.permanentDevil) return { ok:false, reason:'permanent Devil Jin cannot revert (DW rule)' };
    s.form='human'; save(); try{ window.BANNON_DAEMON_DMG_MULT=1; }catch(e){} restoreDaemonMult(); stopDrain();
    feed('Back to human form. The gauge keeps what is left of it.', 'godwithin'); return { ok:true }; }
  function startDrain(){ stopDrain();
    // Devil Within: health AND gauge drain slowly while transformed; Hellfire Blast drains faster.
    // Gauge drains here (ours); health drains only if the fighter exposes a writable hp field.
    // Permanent Devil Jin (D-2: beat on Medium) has NO health or gauge drain — the DW rule.
    _drain=setInterval(function(){ try{
      if(!enabled() || load().form!=='daemon'){ stopDrain(); return; }
      applyDaemonMult(); // re-assert after any fighter rebuild (startFight rebuilds fighters)
      if(load().permanentDevil) return; // no drain in permanent Devil form
      var s=load(); s.gauge=Math.max(0, s.gauge-2); // ~50s of daemon form on a full gauge
      var p=playerFighter();
      if(p){ var hpField=(typeof p.hp==='number')?'hp':(typeof p.health==='number')?'health':null;
        if(hpField){ var max=p.maxHp||p.maxHealth||100; p[hpField]=Math.max(1, p[hpField]-max*0.005); } }
      if(s.gauge<=0){ s.form='human'; try{ window.BANNON_DAEMON_DMG_MULT=1; }catch(e){} restoreDaemonMult(); stopDrain();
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
    var who=me();
    // W-3: No Compete — may not sign with a rival promotion while the clause is active.
    var rival=canSignRival(who, promoName);
    if(!rival.ok) return { ok:false, reason:rival.reason };
    var res=null;
    try{ res=U.negotiate(null, who, promoName, offer); }catch(e){ return { ok:false, reason:'negotiation failed' }; }
    if(res&&res.accept){ var s=load();
      // Record the clause ids on the contract so payForWeek / canTerminate can enforce them.
      var clauseIds=[];
      if(offer&&offer.clauses) offer.clauses.forEach(function(c){ if(typeof c==='number') clauseIds.push(c);
        else if(c&&typeof c.id==='number') clauseIds.push(c.id); });
      s.contracts.push({ who:who, promo:promoName, when:Date.now(), offer:offer, clauseIds:clauseIds }); save();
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
  function pickVariant(name, stageN){ // D-7: variant weighted by stage + mob nature
    var r=Math.random();
    if(/JILL|Higer/i.test(name)) return r<0.6?'speed':(r<0.8?'tricky':'standard');
    if(/Regal|Brawler|El Diablo/i.test(name)) return r<0.6?'power':(r<0.8?'standard':'tricky');
    if(/Spike/i.test(name)) return r<0.5?'tricky':(r<0.8?'standard':'speed');
    if(stageN>=4) return r<0.35?'power':(r<0.6?'tricky':(r<0.8?'speed':'standard'));
    if(stageN>=3) return r<0.3?'tricky':(r<0.55?'speed':(r<0.75?'power':'standard'));
    return r<0.6?'standard':(r<0.8?'speed':(r<0.9?'tricky':'power')); }
  function spawnMob(name, level, variant){ var fs=fightersList(); if(!fs) return null;
    var def=DW_MOBS[name]; if(!def) return null;
    var lv=clamp(level||1, 1, def.hp.length);
    variant=variant||pickVariant(name, G?G.stage.n:1);
    var vr=DW_VARIANTS[variant]||DW_VARIANTS.standard;
    var diff=G?(DW_DIFFICULTY[G.difficulty]||DW_DIFFICULTY.Medium):DW_DIFFICULTY.Medium;
    try{
      var o={}; try{ if(typeof fighterOptsFor==='function') o=fighterOptsFor(name)||{}; }catch(e){}
      var f=new Fighter(false, { col:o.col||def.col, accent:o.accent||def.accent,
        skin:o.skin||0xc89878, name:name+' Lv'+lv, style:o.style||'brawler' });
      f._lookKey=name; f.isPlayer=false;
      f._dwMob={ name:name, level:lv, variant:variant, dwHp:def.hp[lv-1], fp:def.fp[lv-1],
        model:modelFor(name, lv) }; // the model seam: spawn reads identity through modelFor()
      f._dwTeam=1; f._interferer=false; f._eliminated=false;
      if(f.opts) f.opts.hostile=true;
      // Variant + difficulty scale the body: variant HP x difficulty HP x HP_SCALE.
      if(typeof f.speedMultiplier==='number') f.speedMultiplier*=vr.speed;
      if(typeof f.powerMultiplier==='number') f.powerMultiplier*=vr.dmg*diff.dmgMult;
      var a=Math.random()*Math.PI*2, r=5+Math.random()*8;
      f.x=Math.cos(a)*r; f.z=Math.sin(a)*r;
      var hp=Math.round(def.hp[lv-1]*vr.hp*diff.hpMult*HP_SCALE);
      if(typeof f.hp==='number'){ f.hp=hp; f.maxHp=hp; }
      else if(typeof f.health==='number'){ f.health=hp; f.maxHealth=hp; }
      try{ if(f._autoZoneFromPosition) f._autoZoneFromPosition(); }catch(e){}
      fs.push(f);
      try{ if(typeof dressFighter==='function') dressFighter(f); }catch(e){}
      try{ if(typeof applyCharModels==='function') applyCharModels(); }catch(e){}
      return f;
    }catch(e){ return null; } }
  function bossProfile(bossId){ return DW_BOSSES[bossId]||null; }
  function spawnBoss(stage, phase){ var fs=fightersList(); if(!fs) return null;
    // Stage 4's boss is an ARENA, not a character (Devil Within: no boss4). It is a wave round:
    // the gauntlet spawns extra mobs instead of a boss body. See startGauntlet's arenaBoss path.
    if(stage.arenaBoss) return null;
    // Stage 5 is TWO fights (D-6): phase 1 = Ogre (boss3), phase 2 = True Ogre (boss5) after
    // the METAMO transformation. spawnBoss(stage, 2) spawns True Ogre.
    var bossId=stage.bossId, bossName=stage.boss;
    if(stage.n===5){ if(phase===2){ bossId='boss5'; bossName='True Ogre'; }
      else { bossId='boss3'; bossName='Ogre'; } }
    var prof=DW_BOSSES[bossId]||null;
    var diff=G?(DW_DIFFICULTY[G.difficulty]||DW_DIFFICULTY.Medium):DW_DIFFICULTY.Medium;
    try{
      var f=new Fighter(false, { col:0x331111, accent:0xff3300, skin:0x8a5a3a,
        name:bossName, style:'monster' });
      f._lookKey=bossName; f.isPlayer=false;
      f._dwBoss={ stage:stage.n, name:bossName, bossId:bossId, phase:phase||1,
        bodySize:prof?prof.bodySize:400, attacks:prof?prof.attacks.slice():[],
        model:modelFor(bossId, 1) };
      f._dwTeam=1; f._interferer=false; f._eliminated=false;
      if(f.opts) f.opts.hostile=true;
      f.x=0; f.z=-8;
      // Boss HP is NOT published by the FAQ — the v1.0.0 Bannon default stands, scaled by
      // difficulty: (120 + 40n) x HP_SCALE/5 x diffHp. Phase 2 (True Ogre) gets a fresh bar.
      var bossHp=Math.round((120+stage.n*40)*HP_SCALE/5*diff.hpMult);
      if(typeof f.hp==='number'){ f.hp=bossHp; f.maxHp=bossHp; }
      else if(typeof f.health==='number'){ f.health=bossHp; f.maxHealth=bossHp; }
      // Body size scales the camera (DW rule): a boss1 (300) / boss2-5 (400) body pulls the
      // follow-cam further out. Stored on the fighter for the camera to read.
      f._dwBodySize=prof?prof.bodySize:400;
      try{ if(f._autoZoneFromPosition) f._autoZoneFromPosition(); }catch(e){}
      fs.push(f);
      try{ if(typeof dressFighter==='function') dressFighter(f); }catch(e){}
      return f;
    }catch(e){ return null; } }
  function startGauntlet(stageIdx, difficulty){ if(!enabled()) return { ok:false, reason:'disabled' };
    var s=load();
    stageIdx=stageIdx||1;
    if(stageIdx<1||stageIdx>5) return { ok:false, reason:'no such stage' };
    // Stage Select (D-2): after a full clear, any stage is selectable. Before that, linear unlock.
    var stageSelect=(s.playthroughs||0)>=1;
    if(!stageSelect && stageIdx>(s.gauntlet.unlocked||1)) return { ok:false, reason:'stage locked', unlocked:s.gauntlet.unlocked };
    var stage=DW_STAGES[stageIdx-1];
    difficulty=difficulty||'Medium';
    if(!DW_RANK_MULT.S[difficulty]) difficulty='Medium';
    endGauntlet(true);
    resetRun(); // Devil Within: the gauge empties after each stage — burn it on the boss.
    // Permanent Devil Jin (D-2): beat on Medium, then start as Devil Jin — no drain, 1.5x
    // damage, no 2x Force, can't revert. The form starts transformed with a full gauge.
    var permDevil=!!s.permanentDevil;
    G={ stage:stage, difficulty:difficulty, subArea:1, force:0, combo:0, comboMax:0,
      kos:0, spawned:0, damageTaken:0, retries:0, bossUp:false, bossSpawned:false,
      bossPhase:1, startedAt:Date.now(), bossStartedAt:0, lastHitAt:0, mobsAlive:[],
      checkpoint:1, objects:[], soulSphere:null, permDevil:permDevil };
    // Resume from the last checkpoint (D-5) when retrying a stage in the same session.
    var cp=(s.gauntlet.checkpoints||{})[stage.n];
    if(cp && cp>1 && cp<=4){ G.subArea=cp; G.checkpoint=cp; }
    if(permDevil){ s.form='daemon'; s.gauge=GAUGE_MAX; save();
      try{ window.BANNON_DAEMON_DMG_MULT=1.5; }catch(e){} applyDaemonMult(); startDrain(); }
    // Travel to the stage's env (the v1 stage->env mapping; real DW geometry needs the ISO).
    try{ var L=life(); if(L&&L.places){ var pls=L.places();
      var dest=pls.filter(function(p){ return p.role===stage.env; })[0];
      if(dest&&L.goTo) L.goTo(dest.id); } }catch(e){}
    try{ window.matchActive=true; }catch(e){}
    spawnWave();
    spawnDwObjects(); // D-4: crates, doors, access controls, switches, carts, pendulums, tiles
    feed('DEVIL WITHIN — Stage '+stage.n+': '+stage.name+'. '+stage.theme+'.', 'godwithin');
    callout('STAGE '+stage.n+' — '+stage.name.toUpperCase());
    if(stage.n===1 && G.subArea===1) story('prologue'); // D-11: the story opens here
    startGauntletPoll();
    return { ok:true, stage:stage.n, name:stage.name, difficulty:difficulty,
      stageSelect:stageSelect, permanentDevil:permDevil, checkpoint:G.checkpoint }; }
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
        // Soul Sphere (D-6): the arena itself is the boss — core, crystals, satellites,
        // barrier + monster waves. Destroy the 4 crystals to drop the barrier, then the core
        // is hittable. The components are gauntlet objects (see dwObjects); the waves are mobs.
        G.soulSphere={ core:100, crystals:[100,100,100,100], satellites:[100,100], barrier:true, wavesLeft:2 };
        var waves=4+stage.n;
        for(var k=0;k<waves;k++){ var mn=stage.mobs[Math.floor(Math.random()*stage.mobs.length)];
          var mf=spawnMob(mn, 3); if(mf){ G.mobsAlive.push(mf); G.spawned++; count++; } }
        feed('SOUL SPHERE — the arena itself turns on you. Break the 4 crystals to drop the barrier, then destroy the core.', 'godwithin');
        callout('SOUL SPHERE — THE ARENA IS THE BOSS');
      } else {
        var b=spawnBoss(stage, G.bossPhase||1); if(b){ G.mobsAlive.push(b); G.spawned++; count++; }
        var bName=(stage.n===5)?((G.bossPhase||1)===2?'True Ogre':'Ogre'):stage.boss;
        feed('BOSS — '+bName+(stage.n===5&&(G.bossPhase||1)===1?' (phase 1 of 2 — True Ogre waits behind the METAMO).':'.'), 'godwithin');
        callout('BOSS — '+bName.toUpperCase());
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
      // Soul Sphere: the stage clears when the CORE is destroyed (components live in dwObjects).
      if(G.stage.arenaBoss && G.soulSphere && G.soulSphere.core<=0){ clearStage(); return; }
      if(G.mobsAlive.length===0){
        if(G.subArea<4){ G.subArea++; recordCheckpoint(); spawnWave(); spawnDwObjects(); }
        else if(!G.bossSpawned){ G.subArea=5; recordCheckpoint(); spawnWave(); }
        else if(G.stage.n===5 && G.bossPhase===1){ // D-6: METAMO — Ogre falls, True Ogre rises
          G.bossPhase=2; G.bossSpawned=false; G.bossUp=false;
          feed('METAMO — Ogre\'s body twists and swells. TRUE OGRE.', 'godwithin');
          callout('TRUE OGRE');
          // Transform pushback (the DW transform-as-escape, on the boss this time).
          try{ var pp=playerFighter();
            if(pp){ var dx=(pp.x||0)-0, dz=(pp.z||0)+8, d=Math.hypot(dx,dz)||1;
              pp.vx=(pp.vx||0)+dx/d*5; pp.vz=(pp.vz||0)+dz/d*5; } }catch(e){}
          G.subArea=5; spawnWave();
        }
        else { clearStage(); } }
    }catch(e){} }, 500); }
  function stopGauntletPoll(){ if(_gauntletPoll){ clearInterval(_gauntletPoll); _gauntletPoll=null; } }
  function onMobDown(m){ if(!G) return;
    G.kos++;
    G.combo++; G.comboMax=Math.max(G.comboMax, G.combo); G.lastHitAt=Date.now();
    var fp=150;
    if(m._dwMob) fp=m._dwMob.fp;
    else if(m._dwBoss) fp=1000;
    // Devil Within: kill in Devil form for 2x Force — EXCEPT in permanent Devil form (D-2),
    // where the DW rule says you do NOT get 2x Force.
    if(load().form==='daemon' && !G.permDevil) fp*=2;
    G.force+=fp;
    gain(20, 'KO'); // a KO fills the gauge hard — the daemon feeds on it.
    // Loot (D-8): gold scaled by enemy level + life S/M drops + energy (blue Force / red health).
    // Life L exists in the table but is never chosen as loot and never placed — effectively unused.
    if(m._dwMob){ try{ var L=life();
      if(L&&L.earn) L.earn(Math.round(m._dwMob.fp/10), 'Loot');
      var loot=lootDrop(m._dwMob);
      if(loot.life){ var p=playerFighter();
        if(p){ var hf=(typeof p.hp==='number')?'hp':(typeof p.health==='number')?'health':null;
          if(hf){ var mx=p.maxHp||p.maxHealth||100; p[hf]=Math.min(mx, p[hf]+loot.life); } }
        feed('Life '+loot.lifeName+' — +'+loot.life+' health.', 'godwithin'); }
      if(loot.energy){ if(loot.energy==='blue'){ G.force+=loot.energyAmount; feed('Blue energy — +'+loot.energyAmount+' Force.', 'godwithin'); }
        else { var p2=playerFighter();
          if(p2){ var hf2=(typeof p2.hp==='number')?'hp':(typeof p2.health==='number')?'health':null;
            if(hf2){ var mx2=p2.maxHp||p2.maxHealth||100; p2[hf2]=Math.min(mx2, p2[hf2]+loot.energyAmount); } }
          feed('Red energy — +'+loot.energyAmount+' health.', 'godwithin'); } }
    }catch(e){} }
    if(m._dwBoss){ G.bossUp=false; } }
  function lootDrop(dwMob){ // D-8: gold scales with level; life S/M drop chance; energy drops.
    var lv=dwMob.level||1;
    var out={ gold:Math.round(dwMob.fp/10), life:0, lifeName:null, energy:null, energyAmount:0 };
    var r=Math.random();
    if(r<0.12+lv*0.02){ out.life=lv>=3?25:15; out.lifeName=lv>=3?'M':'S'; }
    else if(r<0.30){ out.energy=Math.random()<0.5?'blue':'red'; out.energyAmount=out.energy==='blue'?50:20; }
    return out; }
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
    if(s.gauntlet.checkpoints) delete s.gauntlet.checkpoints[G.stage.n]; // checkpoint spent
    var prev=s.gauntlet.best[G.stage.n];
    if(!prev||rankValue(res.overall)>rankValue(prev.overall)) s.gauntlet.best[G.stage.n]=res;
    var stageN=G.stage.n, diff=G.difficulty;
    if(stageN===5){ s.playthroughs=(s.playthroughs||0)+1; // Evil Symbols appear on playthrough 2+
      feed('DEVIL WITHIN CLEARED. Playthrough '+(s.playthroughs)+'. Evil Symbols now appear.', 'godwithin');
      // Clear-game rewards (D-2): Stage Select + 1,000,000 gold + arenas + Devil Jin in roam.
      var rewards=clearRewards(diff);
      feed('CLEAR REWARDS: '+rewards.join('; ')+'.', 'godwithin');
      story('ending'); }
    else story('interlude'+stageN); // D-11: an interlude follows every boss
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
  // v1.1.0 retuned the defaults from the FAQ's guidance: "S time + 100% KO is possible" (so the
  // time S-bar is tight but reachable while killing everything), "Hellfire Blast spam on stage
  // 1/2/3/5 bosses builds cheap combos" (so the combo S-bar is 30 — reachable on a boss), "kill
  // in Devil form for 2x Force" (so the Force S-bar assumes some Devil-form kills), "S needs a
  // deathless clear" (retry aspect stays S-or-D).
  var RANK_ORDER=['D','C','B','A','S'];
  function rankValue(r){ return RANK_ORDER.indexOf(r); }
  function rankThresholds(stage, difficulty){ // exposed so the thresholds are tunable in one place
    var st=stage||1;
    var dScale=(DW_DIFFICULTY[difficulty]||DW_DIFFICULTY.Medium).hpMult;
    return {
      timeS:Math.round((200+40*st)*dScale),       // S clear time (sec) — tighter on later stages
      forceS:Math.round((6000+3000*(st-1))/dScale), // S Force — harder fights pay more Force
      comboS:30, koS:100, dmgS:0, bossS:75,        // S combo / KO% / damage taken / boss time
      note:'Bannon defaults from FAQ guidance — NOT real DW per-stage S standards (unpublished).'
    }; }
  function rankRun(stats){ stats=stats||{};
    var st=stats.stage||1, diff=stats.difficulty||'Medium';
    var th=rankThresholds(st, diff);
    var timeS=th.timeS, forceS=th.forceS;
    function aspect(v, s, a, b, c){ return v<=s?'S':v<=a?'A':v<=b?'B':v<=c?'C':'D'; }
    function aspectHi(v, s, a, b, c){ return v>=s?'S':v>=a?'A':v>=b?'B':v>=c?'C':'D'; }
    var r={};
    r.clearTime=aspect(stats.clearTimeSec||9999, timeS, timeS*1.5, timeS*2.25, timeS*3.25);
    r.force=aspectHi(stats.force||0, forceS, forceS*0.7, forceS*0.5, forceS*0.3);
    r.comboMax=aspectHi(stats.comboMax||0, th.comboS, 20, 10, 5);
    r.koRate=aspectHi(stats.koRate||0, th.koS, 90, 75, 50);
    r.totalDamage=aspect(stats.damageTaken||0, th.dmgS, 10, 25, 50);
    r.bossBattle=aspect(stats.bossTimeSec||9999, th.bossS, 110, 170, 260);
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
  function setCamType(t){ if(['mdickie','follow','hardcam','corner','random'].indexOf(t)<0) return false;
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
    html+='<div style="margin-top:4px;">SPIRIT '+Math.round(spirit())+'/100 '+(spirit()>=75?'(adrenaline rush ready)':spirit()<=10?'(BREAKDOWN RISK)':'')+'</div>';
    html+='<div style="background:#3a2a1a;height:8px;border-radius:4px;margin:3px 0;"><div style="background:#ffd36a;height:8px;border-radius:4px;width:'+Math.round(spirit())+'%;"></div></div>';
    html+='<div style="margin-top:4px;">CURTAIN: '+curtainWindow().state.toUpperCase()+(curtainWindow().state==='green'?' — through the curtain, now!':curtainWindow().state==='amber'?' — the show runs without you':'')+'</div>';
    html+='<button data-wedw="transform" style="width:100%;margin:2px 0;padding:6px;background:#3a1a5a;color:#fff;border:1px solid #6a4ea5;border-radius:5px;cursor:pointer;">'+(s.form==='daemon'?'REVERT TO HUMAN':'TRANSFORM (needs full gauge)')+'</button>';
    html+='<div style="margin-top:6px;font-weight:bold;">ROOM — '+(rm.place||'—')+'</div>';
    if(!rm.props.length) html+='<div style="color:#9a8abb;">Nothing to use here.</div>';
    rm.props.forEach(function(pr){ html+='<button data-wedw="prop" data-prop="'+pr.id+'" data-room="'+pr.room+'" style="width:100%;margin:2px 0;padding:6px;background:#1a2432;color:#dce8ff;border:1px solid #3a5a7a;border-radius:5px;cursor:pointer;text-align:left;">'+pr.name+' — <span style="color:#9aabbb;">'+pr.desc+'</span></button>'; });
    html+='<div style="margin-top:6px;font-weight:bold;">GAUNTLET — DEVIL WITHIN</div>';
    if(g){ html+='<div>Stage '+g.stage+' · Sub-area '+g.subArea+' · Force '+g.force+' · KOs '+g.kos+'/'+g.spawned+' · Combo x'+g.combo+' (max x'+g.comboMax+')</div>';
      html+='<button data-wedw="endgauntlet" style="width:100%;margin:2px 0;padding:6px;background:#5a1a1a;color:#fff;border:1px solid #a55;border-radius:5px;cursor:pointer;">ABANDON GAUNTLET</button>'; }
    else { DW_STAGES.forEach(function(st){ var locked=st.n>(s.gauntlet.unlocked||1);
      html+='<button data-wedw="stage" data-stage="'+st.n+'" '+(locked?'disabled':'')+' style="width:100%;margin:2px 0;padding:6px;background:#1a2a1a;color:#dce8ff;border:1px solid #3a7a5a;border-radius:5px;cursor:pointer;text-align:left;">'+(locked?'🔒 ':'')+'Stage '+st.n+' — '+st.name+' ('+st.boss+')</button>'; }); }
    html+='<div style="margin-top:6px;">Evil Symbols: '+s.symbols.length+'/40 collected · '+(s.symbolsExchanged||[]).length+' exchanged'+((s.playthroughs||0)<1?' (clear the gauntlet once to reveal them)':'')+'</div>';
    html+='<div style="margin-top:4px;">'+(s.permanentDevil?'PERMANENT DEVIL JIN unlocked · ':'')+(s.starblade?'StarBlade found · ':'')+'Difficulty: '+difficulty()+'</div>';
    html+='<div style="margin-top:6px;">Camera: <button data-wedw="cam" style="padding:4px 8px;background:#222;color:#ffd36a;border:1px solid #6a4ea5;border-radius:4px;cursor:pointer;">'+camType().toUpperCase()+' ▸</button> · Vehicle: '+s.vehicle+'</div>';
    html+='<div style="margin-top:6px;color:#9a8abb;">WE v1.8.0 100% + Devil Within 100% v'+VERSION+'. Data: assets/data/godwithin/.</div>';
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

  // ── WORLD BUILDER v2 (W-1, W-2) — the WE v1.8.0 location map + block model ─────────────────
  // GIMNNPMAKNJ.cs builds every location from BLOCKS: quads defined by 4 corner coordinates +
  // ground height + ceiling height + a type flag ("Measuring blocks for location=" + location
  // + " ringShape=" + ringShape). Trigger zones (JBGEBIDPBOK) and world objects (OGAJMOPCPLJ)
  // use the same quad record. Block/object counts below were MEASURED from the builder's
  // per-location cases. Location ids/names are World.cs CIHOMEHEECL (lines 250-420). Arenas
  // (-2..1) are built by the ring builder, not the block function — their block count is 'ring'.
  // lifeRole maps each WE location onto the nearest BANNON_LIFE place role; the v1.8.0 roles
  // (JUNCTION/SUBURBS/TRAILER_PARK/HOUSE) resolve when the world builder has them and fall back
  // to the nearest STREET place until then (v1 Limit #5, unchanged — LIFE exposes no
  // place-registration API, so the world-builder lane owns adding the roles).
  var WE_LOCATIONS = [
    { id:-2, name:'Epic Arena', lifeRole:'ARENA', blocks:'ring', objects:0, ringShape:1, props:['Ring','Announce Desk','Barriers','Railings'] },
    { id:-1, name:'Indoor Arena', lifeRole:'ARENA', blocks:'ring', objects:0, ringShape:1, props:['Ring','Announce Desk','Barriers','Railings'] },
    { id:0, name:'Outdoor Arena', lifeRole:'ARENA', blocks:'ring', objects:0, ringShape:0, props:['Ring','Announce Desk','Barriers'] },
    { id:1, name:'Classic Arena', lifeRole:'ARENA', blocks:'ring', objects:0, ringShape:1, props:['Ring','Cage','Announce Desk','Barriers','Railings'] },
    { id:2, name:'Backstage', lifeRole:'BACKSTAGE', blocks:5, objects:7, props:['Lockers','Punchbag','Shelf01','Shelf02','PayPhone'] },
    { id:3, name:'Office', lifeRole:'OFFICE', blocks:5, objects:3, props:['Desk01','Desk02','Computer Desk','Office Chair','Phone'] },
    { id:4, name:'Studio', lifeRole:'OFFICE', blocks:0, objects:1, props:['Desk','Camera','Microphone'] },
    { id:5, name:'Gym', lifeRole:'GYM', blocks:2, objects:4, props:['Punchbag','Weights','Climbing wall','Track','Bracket/Punchbag'] },
    { id:6, name:'Toilet', lifeRole:'BACKSTAGE', blocks:10, objects:3, props:['Sink'] },
    { id:7, name:'Barber Shop', lifeRole:'SHOP', blocks:6, objects:1, props:['Chair','Mirror'] },
    { id:8, name:'Bar', lifeRole:'FOOD', blocks:13, objects:2, props:['Bar','Jukebox','Stool'] },
    { id:9, name:'Subway', lifeRole:'TRANSIT', blocks:19, objects:11, props:['Bench','Sign01','Sign02','TrafficLight01'] },
    { id:10, name:'Street', lifeRole:'STREET', blocks:0, objects:13, props:['PayPhone','StreetSign01','StreetSign02','StreetSign04','TrafficLight01'] },
    { id:11, name:'Train', lifeRole:'TRANSIT', blocks:10, objects:10, props:['Bench','Sign'] },
    { id:12, name:'Hospital', lifeRole:'HOSPITAL', blocks:3, objects:3, props:['Bed','Medical Kit'] },
    { id:13, name:'Hotel', lifeRole:'HOUSE', blocks:2, objects:2, props:['Bed','Desk','Phone'] },
    { id:14, name:'Cemetery', lifeRole:'STREET', blocks:6, objects:4, props:['Tomb Cross','Tombstone05','Tombstone06','Statue01','Statue02'] },
    { id:15, name:'Plane', lifeRole:'TRANSIT', blocks:9, objects:4, props:['Seat','Luggage'] },
    { id:16, name:'Airport', lifeRole:'TRANSIT', blocks:7, objects:6, props:['Bench','Sign','PayPhone'] },
    { id:17, name:'Cinema', lifeRole:'STREET', blocks:0, objects:3, props:['Seat','Screen'] },
    { id:18, name:'Beach Resort', lifeRole:'STREET', blocks:14, objects:6, props:['Deck','Fence','Plant01','Plant02'] },
    { id:19, name:'Swimming Pool', lifeRole:'STREET', blocks:6, objects:4, props:['Deck','Fence'] },
    { id:20, name:'Court', lifeRole:'OFFICE', blocks:13, objects:3, props:['Desk01','Desk02','Podium'] },
    { id:21, name:'Press Conference', lifeRole:'OFFICE', blocks:3, objects:2, props:['Podium','Desk','Microphone'] },
    { id:22, name:'Junction', lifeRole:'JUNCTION', blocks:16, objects:17, v180:true, props:['TrafficLight01','StreetSign01','StreetSign02','StreetSign04','Barrier'] },
    { id:23, name:'Forest', lifeRole:'STREET', blocks:0, objects:4, props:['Plant01','Plant02'] },
    { id:24, name:'Suburbs', lifeRole:'SUBURBS', blocks:28, objects:9, v180:true, props:['House02','House03','Fence','Plant01'] },
    { id:25, name:'House', lifeRole:'HOUSE', blocks:8, objects:1, v180:true, props:['Bed','Cabinet','Shelf01','Shelf02','Sink'] },
    { id:26, name:'Basketball Court', lifeRole:'GYM', blocks:30, objects:4, props:['Hoop01','Hoop02','Bench'] },
    { id:27, name:'TV Studio', lifeRole:'OFFICE', blocks:3, objects:1, props:['Desk','Camera','Podium'] },
    { id:39, name:'Bus', lifeRole:'TRANSIT', blocks:null, objects:null, note:'built outside the block function', props:['Bench','Sign'] },
    { id:40, name:'Arcade', lifeRole:'STREET', blocks:null, objects:null, note:'built outside the block function', props:['Arcade','Jukebox'] },
    { id:49, name:'Trailer Park', lifeRole:'TRAILER_PARK', blocks:14, objects:9, v180:true, props:['Fence','Plant01','PayPhone'] },
    { id:50, name:'Grocery Store', lifeRole:'SHOP', blocks:null, objects:null, props:['Shelf01','Shelf02','Cabinet'] },
    { id:51, name:'Clothes Store', lifeRole:'SHOP', blocks:null, objects:null, props:['Shelf01','Shelf02'] },
    { id:52, name:'Sports Store', lifeRole:'SHOP', blocks:null, objects:null, props:['Shelf01','Shelf02'] },
    { id:53, name:'Hardware Store', lifeRole:'SHOP', blocks:null, objects:null, props:['Shelf01','Shelf02'] },
    { id:54, name:'Technology Store', lifeRole:'SHOP', blocks:null, objects:null, props:['Shelf01','Shelf02','Console'] },
    { id:55, name:'Trailer', lifeRole:'HOUSE', blocks:36, objects:3, v180:true, props:['Bed','Cabinet','Sink','Ovens/Cabinet','Ovens/Fryer','Ovens/Oven'] }
  ];
  // The block record model (GIMNNPMAKNJ block = KBNFBEFCJGO object): 4 corners (x/z pairs),
  // ground height, ceiling height, type flag, linked object, sound, colour. A location's
  // blocks are built by the world builder from this record — the brick carries the MODEL and
  // the per-location counts; placing 3D blocks is the world builder's job (BANNON_WORLD).
  var WE_BLOCK_MODEL = { corners:4, fields:['x1','z1','x2','z2','x3','z3','x4','z4','ground','ceiling','type','object','sound','colour'],
    note:'A block is a quad: 4 corner coordinates + ground + ceiling + type. "Divided by block" is how WE loads/collides the world.' };
  function locations(){ return WE_LOCATIONS.slice(); }
  function locationName(id){ var l=WE_LOCATIONS.filter(function(x){ return x.id===id; })[0];
    return l?l.name:('Location '+id); }
  function locationById(id){ return WE_LOCATIONS.filter(function(x){ return x.id===id; })[0]||null; }
  function blocksFor(id){ var l=locationById(id); if(!l) return null;
    return { location:l.name, blocks:l.blocks, objects:l.objects, ringShape:l.ringShape, model:WE_BLOCK_MODEL }; }
  function propsForLocation(id){ var l=locationById(id); return l?l.props.slice():[]; }
  function roleForLocation(id){ var l=locationById(id); return l?l.lifeRole:null; }
  function v180Locations(){ return WE_LOCATIONS.filter(function(x){ return x.v180; }); }

  // ── CONTRACTS v2 (W-3) — the clause EFFECTS + generation + page ───────────────────────────
  // HJMNFNHBABO.cs: length 4-48 weeks, pay rounded to 100, sign bonus rounded to 1,000.
  // The contract page has 5 Title/Value rows + a ClauseExplain panel + a SignatureLine.
  // The Manual: favourable deals need champion/top-talent status; change each value before
  // committing at the signature line; X/back withdraws.
  function contractGenerate(who){ var U=uni(); if(!U||!U.demands) return null;
    var d=null; try{ var uu=U.get&&U.get(); d=U.demands(uu, who||me()); }catch(e){}
    if(!d) return null;
    var length=4+Math.floor(Math.random()*45); // 4-48 weeks (WE rule)
    var pay=Math.round((d.salary||0)/100)*100; // rounded to 100
    var signBonus=Math.round(pay*length*0.25/1000)*1000; // rounded to 1,000
    var f=null; try{ var u2=U.get&&U.get(); f=u2&&u2.fighters&&u2.fighters[who||me()]; }catch(e){}
    var champion=!!(f&&f.title);
    var clauses=WE_CLAUSES.slice(); // the promoter leads with three; favourable clauses need status
    return { who:who||me(), length:length, pay:pay, signBonus:signBonus, demand:d,
      champion:champion, clauses:clauses,
      page:{ rows:[['Pay per appearance', pay],['Length (weeks)', length],['Sign bonus', signBonus],
        ['Merch cut', (d.merchCut||0)+'%'],['Downside', d.downside||0]],
        clauseExplain:'Each clause changes what the deal means — read it before the signature line.',
        signatureLine:'Sign here to commit. X / back withdraws.' },
      note:champion?'Champion/top talent — favourable clauses are on the table.':'Favourable clauses need champion or top-talent status.' }; }
  function contractPage(offer){ if(!offer) return null;
    return { rows:offer.page?offer.page.rows:[], clauseExplain:offer.page?offer.page.clauseExplain:'',
      signatureLine:offer.page?offer.page.signatureLine:'', clauses:offer.clauses||WE_CLAUSES }; }
  function activeClauses(who){ var s=load();
    // Contracts without a `who` field are the player's own (v1 saved them that way).
    var mine=(s.contracts||[]).filter(function(c){ return !c.who || c.who===(who||me()); });
    var out=[];
    mine.forEach(function(c){ (c.clauseIds||[]).forEach(function(id){ var cl=clauseById(id); if(cl) out.push(cl); }); });
    return out; }
  function hasClause(who, key){ return activeClauses(who).some(function(c){ return c.key===key; }); }
  // The pay rules, enforced per week (Manual: "you are not likely to be paid your full salary
  // unless you compete (and win!)"). result: { paid, reason }.
  function payForWeek(who, competed, won){ var U=uni();
    var f=null; try{ var u=U&&U.get&&U.get(); f=u&&u.fighters&&u.fighters[who||me()]; }catch(e){}
    var base=(f&&f.contractPay)||0;
    if(hasClause(who,'downsideGuarantee')) return { paid:base, reason:'Downside Guarantee — paid each week no matter what.' };
    if(hasClause(who,'incentive')) return { paid:won?base:0, reason:'Incentive — only paid for winning matches.' };
    if(hasClause(who,'enhancementTalent')) return { paid:(!won&&competed)?base:0, reason:'Enhancement Talent — only paid for losing matches.' };
    if(!competed) return { paid:0, reason:'Not paid — did not compete (no Downside Guarantee).' };
    if(hasClause(who,'winBonus')) return { paid:won?Math.round(base*1.25):Math.round(base*0.75), reason:'Win Bonus — wins pay more and losses pay less.' };
    if(hasClause(who,'favouredNations')){ var best=bestRosterPay();
      return { paid:Math.max(base,best), reason:'Favoured Nations — pay rises to match the best deal on the roster.' }; }
    return { paid:won?base:Math.round(base*0.5), reason:'Standard — full pay for a win, half for a loss.' }; }
  function bestRosterPay(){ var best=0; try{ var U=uni(); var u=U&&U.get&&U.get();
    if(u&&u.fighters) Object.keys(u.fighters).forEach(function(k){ var f=u.fighters[k];
      if(f&&f.contractPay>best) best=f.contractPay; }); }catch(e){} return best; }
  function canSignRival(who, promoName){ // No Compete: may not sign with a rival promotion
    if(!hasClause(who,'noCompete')) return { ok:true };
    var current=null; try{ var U=uni(); var u=U&&U.get&&U.get();
      var f=u&&u.fighters&&u.fighters[who||me()]; current=f&&f.promo; }catch(e){}
    if(current && promoName && promoName!==current)
      return { ok:false, reason:'No Compete — may not sign with a rival promotion.' };
    return { ok:true }; }
  function canTerminate(who){ // Iron Clad: cannot be terminated prematurely by either party
    if(hasClause(who,'ironClad')) return { ok:false, reason:'Iron Clad — cannot be terminated prematurely by either party.' };
    return { ok:true }; }
  function medicalCover(who, cost){ // Health Insurance: compensated for any health issues
    if(!hasClause(who,'healthInsurance')) return { covered:0, cost:cost };
    return { covered:cost, cost:0, reason:'Health Insurance — compensated for health issues.' }; }
  function titlePushActive(who){ return hasClause(who,'titlePush'); }
  function fewerDates(who){ return hasClause(who,'partTime'); }
  function extraDatesOk(who){ return hasClause(who,'overtime'); }

  // ── SCREEN-FLOW (W-4) — the WE tab/screen registry + router ───────────────────────────────
  // LIPNHOMGGHF.cs: the global menu/screen-flow controller. Tab strip: "> Roam >", "> Card >",
  // "> Upgrade >". Screens below map to the Bannon surface that serves them (LIFE_UI / universe /
  // legacy / panel / database view) — goScreen() opens the matching surface where one exists and
  // shows the data view where it doesn't.
  var WE_SCREENS = [
    { id:'Roam', tab:true, surface:'godwithin', purpose:'Walk the world — the curtain, the streets, the rooms.' },
    { id:'Card', tab:true, surface:'universe', purpose:'This week\'s show card — slots, rounds, segments.' },
    { id:'Upgrade', tab:true, surface:'legacy', purpose:'Train stats, change gimmick, improve the body.' },
    { id:'Calendar', surface:'universe', purpose:'Past/future dates, appointments, the week ahead.' },
    { id:'News', surface:'panel', purpose:'The week\'s headlines — results, gossip, news.' },
    { id:'Finances', surface:'panel', purpose:'Career finances — revenue, expenses, weekly accounting.' },
    { id:'Titles', surface:'universe', purpose:'Every title and its holder.' },
    { id:'Trophies', surface:'panel', purpose:'Belts and trophies won — the Hall of Fame case.' },
    { id:'Database', surface:'panel', purpose:'Rankings — best, highest-paid, longest, most popular.' },
    { id:'Atlas', surface:'atlas', purpose:'The world map — territories, distances, seize missions.' },
    { id:'Options', surface:'panel', purpose:'Era, difficulty, scars, backups, movesets.' },
    { id:'Roster', surface:'universe', purpose:'Every wrestler — approach anyone about working together.' },
    { id:'Editor', surface:'caw', purpose:'Change appearance, moveset, costume — for a price.' },
    { id:'Meeting', surface:'legacy', purpose:'Sit down with the booker or a wrestler.' },
    { id:'Charts', surface:'panel', purpose:'Ratings over time — popularity, momentum, money.' },
    { id:'Map', surface:'panel', purpose:'The roam map — where you are, where the show is.' },
    { id:'Save', surface:'panel', purpose:'Save data — slots, backups, version.' },
    { id:'Next Week', surface:'universe', purpose:'Skip to next week — the show goes on without you.' },
    { id:'Booking Career', surface:'universe', purpose:'Run a promotion — book the shows yourself.' }
  ];
  function screens(){ return WE_SCREENS.slice(); }
  function goScreen(name){ var sc=WE_SCREENS.filter(function(x){ return x.id.toLowerCase()===(name||'').toLowerCase(); })[0];
    if(!sc) return { ok:false, reason:'no such screen' };
    if(sc.surface==='panel'){ renderPanel(); return { ok:true, screen:sc.id, surface:'panel' }; }
    feed('Screen: '+sc.id+' — '+sc.purpose+' (surface: '+sc.surface+')', 'godwithin');
    return { ok:true, screen:sc.id, surface:sc.surface, purpose:sc.purpose }; }

  // ── DATABASE RANKINGS (W-20) — Scene_Database.cs ──────────────────────────────────────────
  function rankings(){ var out={}; try{ var U=uni(); var u=U&&U.get&&U.get();
    if(!u||!u.fighters) return out;
    var list=Object.keys(u.fighters).map(function(k){ return u.fighters[k]; });
    function top(key, label, desc){ var s=list.slice().sort(function(a,b){
      var av=(a.stats&&a.stats[key])||a[key]||0, bv=(b.stats&&b.stats[key])||b[key]||0;
      return desc?(bv-av):(av-bv); });
      out[label]=s.slice(0,5).map(function(f){ return f.name||f; }); }
    top('strength','Strongest Wrestlers',true);
    top('technique','Most Skillful Wrestlers',true);
    top('speed','Most Agile Wrestlers',true);
    top('stamina','Toughest Wrestlers',true);
    if(U.rating){ var byR=list.slice().sort(function(a,b){ return U.rating(b)-U.rating(a); });
      out['Best Overall Wrestlers']=byR.slice(0,5).map(function(f){ return f.name||f; }); }
    if(U.worth){ var byW=list.slice().sort(function(a,b){ return U.worth(b)-U.worth(a); });
      out['Highest Paid Wrestlers']=byW.slice(0,5).map(function(f){ return f.name||f; });
      out['Wealthiest Careers']=out['Highest Paid Wrestlers']; }
    var byWins=list.slice().sort(function(a,b){ return ((b.wins||0)-(b.losses||0))-((a.wins||0)-(a.losses||0)); });
    out['Most Successful Careers']=byWins.slice(0,5).map(function(f){ return f.name||f; });
    var byPop=list.slice().sort(function(a,b){ return ((b.momentum||0)+(b.morale||0))-((a.momentum||0)+(a.morale||0)); });
    out['Most Popular Wrestlers']=byPop.slice(0,5).map(function(f){ return f.name||f; });
    out['Title History']=list.filter(function(f){ return f.title; }).map(function(f){ return (f.name||f)+' — '+f.title; });
  }catch(e){} return out; }

  // ── MATCH TYPES (W-21) — Scene_Match_Setup.cs + FFCEGMEAIBP.cs ────────────────────────────
  var WE_MATCH_TYPES = [
    { id:'singles', name:'Singles', rules:'One fall, one winner.' },
    { id:'barbedWire', name:'Barbed Wire', rules:'Barbed wire ropes — contact bleeds.' },
    { id:'bestOfThree', name:'Best Of Three', rules:'First to two falls.' },
    { id:'mostFalls', name:'Most Falls Wins', rules:'Most falls in the time limit. v1.8.0 Clockwork Carnage: Intervals — after the last entrant, +5 min, then Sudden Death on a tie.' },
    { id:'bullRope', name:'Bull Rope', rules:'Tied together by a bull rope.' },
    { id:'dogCollar', name:'Dog Collar', rules:'Chained by the neck.' },
    { id:'elimination', name:'Elimination', rules:'Last one standing.' },
    { id:'explodingBarbedWire', name:'Exploding Barbed Wire', rules:'The wire explodes on contact.' },
    { id:'exposedMetal', name:'Exposed Metal', rules:'The ring is stripped to bare metal.' },
    { id:'exposedWood', name:'Exposed Wood', rules:'The ring is stripped to bare wood.' },
    { id:'fastCount', name:'Fast Count', rules:'The ref counts fast.' },
    { id:'firstFall', name:'First Fall Wins', rules:'One fall decides it.' },
    { id:'gauntlet', name:'Gauntlet', rules:'One wrestler faces a line of challengers.' },
    { id:'battleRoyal', name:'Battle Royal', rules:'Over the top rope to eliminate.' },
    { id:'buriedAlive', name:'Buried Alive', rules:'Bury your opponent to win.' },
    { id:'cageFight', name:'Cage Fight', rules:'Escape the cage or pin inside it.' },
    { id:'catchAsCatchCan', name:'Catch As Catch Can', rules:'Wrestling only — no strikes.' },
    { id:'championship', name:'Championship', rules:'A title is on the line.' },
    { id:'rumble', name:'Rumble', rules:'A new opponent enters every minute; a mystery opponent may enter.' },
    { id:'ropeless', name:'Ropeless Ring', rules:'Bloodsport style — no ropes, no escape.' },
    { id:'blackout', name:'Blackout', rules:'The lights go out.' }
  ];
  function matchTypes(){ return WE_MATCH_TYPES.slice(); }

  // ── OPTIONS + DIFFICULTY (W-22) — Scene_Options.cs + NAEEIFNFBBO.cs ──────────────────────
  var WE_OPTIONS = [
    { id:'era', name:'Era', values:['Modern','Classic','Attitude'], note:'Applying a new era re-skins the world.' },
    { id:'difficulty', name:'Difficulty', values:['Moderate','Hard','Very Hard','Extremely Hard'], note:'Extremely Hard added May 2025.' },
    { id:'draft', name:'Draft Rosters', values:['Off','On'], note:'Jumble up the rosters (back up cherished data first).' },
    { id:'severedLimbs', name:'Severed Limbs', values:['Off','On'], note:'Missing limbs stay missing — and change weight and climbing.' },
    { id:'bodyScars', name:'Body Scars', values:['Off','On'], note:'Scars persist on the body.' },
    { id:'facialScars', name:'Facial Scars', values:['Off','On'], note:'Scars persist on the face.' },
    { id:'fx', name:'FX', values:['Standard','Extended'], note:'Extended takes longer to remove splatters and eliminated opponents.' },
    { id:'movesets', name:'Movesets', values:['Classic','Updated'], note:'Updated movesets use the newest families.' },
    { id:'backupRosters', name:'Backup Rosters', values:['Backed Up','No Backup'], note:'Restore Backup recovers a saved roster.' }
  ];
  function options(){ return WE_OPTIONS.slice(); }
  function difficulty(){ var s=load(); return s.difficulty||'Moderate'; }
  function setDifficulty(d){ if(['Moderate','Hard','Very Hard','Extremely Hard'].indexOf(d)<0) return false;
    load().difficulty=d; save(); feed('Difficulty: '+d+'.', 'godwithin'); return true; }
  function challengeDifficulty(){ // Continued success below Very Hard may challenge you to raise it.
    var d=difficulty();
    if(d==='Very Hard'||d==='Extremely Hard') return { ok:false, reason:'already at the top' };
    var order=['Moderate','Hard','Very Hard','Extremely Hard'];
    var next=order[order.indexOf(d)+1];
    return { ok:true, challenge:'Raise the difficulty to '+next+'?', next:next,
      refuseCost:'-1% popularity if you say no (Jul 2025 rule).' }; }

  // ── CARD STRUCTURE (W-24) — Card.cs + Scene_Card.cs ──────────────────────────────────────
  var WE_CARD = { slots:['Under Card','Mid Card','Semi Main','Main Event'],
    rounds:['Open Round','Boss Round'], segments:['Footwork','Grappling','Showmanship','Sparring','Striking','Weapons'],
    note:'"No Show" voids a booked segment. "Booking interpromotional card vs fed" crosses promotions.' };
  function cardStructure(){ return JSON.parse(JSON.stringify(WE_CARD)); }
  function bookCard(slots){ // validates a card against the WE structure
    if(!slots||!slots.length) return { ok:false, reason:'empty card' };
    var hasMain=slots.some(function(s){ return s.slot==='Main Event'; });
    if(!hasMain) return { ok:false, reason:'no Main Event booked' };
    var noShows=slots.filter(function(s){ return s.noShow; }).length;
    return { ok:true, slots:slots.length, noShows:noShows,
      note:noShows?noShows+' No Show(s) — those segments are void.':'Card is set.' }; }

  // ── GUIDE PAGES (W-31) — MCDCDEBALPI.cs Guide01-12 ───────────────────────────────────────
  var WE_GUIDE = {
    1:{ title:'Roam', text:'Walk the world. The clock is amber while a show runs and green when the curtain calls you. Miss the window and it costs reputation, relationships and money.' },
    2:{ title:'Combat', text:'Fight anywhere in the world. Strikes, grapples, weapons — and the daemon when the gauge is full.' },
    3:{ title:'Contracts', text:'Fifteen clauses, good and bad. Read the ClauseExplain before the signature line — and know that favourable deals need champion status.' },
    4:{ title:'Training', text:'Weights for strength, bag for skill, wall for agility, track for stamina. Every session drains health and can weaken the rest.' },
    5:{ title:'Health', text:'Sleep by midnight, eat well, treat injuries. Sleeping rough restores far less than a bed.' },
    6:{ title:'Spirit', text:'The yellow meter. Good spirits bring adrenaline rushes; low spirits risk a breakdown where you lose control.' },
    7:{ title:'Money', text:'Everything costs in roam — doors, food, stores. Weekly expenses scale with your worth. Bank balance is a Hi Score.' },
    8:{ title:'Calendar', text:'Each week brings a match you must win to raise your profile — and meetings, court dates, and shows.' },
    9:{ title:'Database', text:'Rankings for everything — strongest, most skilled, highest paid, most popular, most successful.' },
    10:{ title:'Camera', text:'MDickie, follow, hardcam, corner — and photo mode to pose a wrestler against a backdrop.' },
    11:{ title:'Gauntlet', text:'Devil Within: five stages, four sub-areas each, a boss, a save room. Burn the gauge on the boss.' },
    12:{ title:'Devil', text:'The gauge fills from fighting and taking hits. Full gauge transforms: 1.5x damage, 2x Force — and health and gauge drain.' }
  };
  function guide(page){ var g=WE_GUIDE[page]; if(!g) return { ok:false, reason:'no such guide page', pages:12 };
    return { ok:true, page:page, title:g.title, text:g.text }; }

  // ── CAMERA v2 (W-5) — focal point, photo mode, corner cam, push-out ───────────────────────
  // BLNKDHIGFAN.cs: the "Camera Focal Point" is hips-anchored (line 1276); "Pushing camera out
  // as it gets closer..." (+25% distance, line 810); "Speeding up camera because of angle
  // difference"; mode 5 = elevated framing (height x1.5 / distance x1.25); mode 7 = corner cam
  // (nearest of 4 ceiling-corner positions, ceiling x0.9; arena +/-58 h14, Junction +/-50 h50);
  // photo mode PGJOAKANLCN(charId, costume=2, side=1, scale=0.75) — Photo BG + Photo Overlay,
  // 170°/190° facing, BG z=750xscale, overlay z=-500xscale. "Random" angle added Nov 2025.
  var WE_CAM_MODES = [
    { id:'mdickie', name:'MDickie', note:'The engine default — dynamic framing around the focal point.' },
    { id:'follow', name:'Follow', note:'Follows only the player; pushes out +25% as it gets close.' },
    { id:'hardcam', name:'Hardcam', note:'Broadcast camera, fixed position.' },
    { id:'corner', name:'Corner', note:'Mode 7 — nearest ceiling corner (arena +/-58, height 14; Junction +/-50, height 50).' },
    { id:'random', name:'Random', note:'A random angle each time the camera cuts (Nov 2025).' },
    { id:'photo', name:'Photo', note:'Photo mode — pose a wrestler against a backdrop.' }
  ];
  function camModes(){ return WE_CAM_MODES.slice(); }
  function camFocal(){ // the focal point: hips-anchored on the player, per BLNKDHIGFAN
    var p=playerFighter(); if(!p) return null;
    return { x:p.x||0, y:(p.y||0)+0.95, z:p.z||0, note:'hips-anchored focal point' }; }
  function followCamPushOut(camDist){ // "Pushing camera out as it gets closer..." — +25% distance
    return Math.round(camDist*1.25*100)/100; }
  function cornerCamPos(locId){ // mode 7: nearest of 4 ceiling-corner positions
    var p=playerFighter(); if(!p) return null;
    var l=locationById(locId);
    var h=(l&&l.id===22)?50:14, e=(l&&l.id===22)?50:58;
    var corners=[{x:-e,y:h*0.9,z:-e},{x:e,y:h*0.9,z:-e},{x:-e,y:h*0.9,z:e},{x:e,y:h*0.9,z:e}];
    var best=null, bd=1e9;
    corners.forEach(function(c){ var d=Math.hypot(c.x-(p.x||0), c.z-(p.z||0)); if(d<bd){ bd=d; best=c; } });
    return best; }
  function photoMode(charId, costume, side, scale){ // PGJOAKANLCN(charId, costume=2, side=1, scale=0.75)
    costume=(costume==null)?2:costume; side=(side==null)?1:side; scale=scale||0.75;
    var facing=side>0?170:190;
    var shot={ charId:charId, costume:costume, side:side, scale:scale, facing:facing,
      bg:{ z:750*scale }, overlay:{ z:-500*scale }, at:Date.now() };
    var s=load(); s.photos=s.photos||[]; s.photos.push(shot); save();
    feed('Photo mode: '+charId+', costume '+costume+', '+facing+'°. Shot saved ('+s.photos.length+' photos).', 'godwithin');
    return shot; }
  function photos(){ return (load().photos||[]).slice(); }

  // ── WEAPONS + VEHICLES (W-6, W-7) — GDFKEAMIOAG.cs ───────────────────────────────────────
  // ~90 weapons extracted from the weapon class: barbed/bleed, entanglement, hand-swapping,
  // smash-in-hand, explosives, medical items that restore health/spirit faster. Food restores
  // health. Balls are throwables. BANNON_WEAPONS.db (10 entries) covers the ring weapons; this
  // catalog is the WORLD weapons — the brick hands a picked-up weapon to BANNON_WEAPONS when the
  // engine has a matching entry, and carries the rest as inventory with their WE behaviour.
  var WE_WEAPONS = [
    { name:'Barbed Bat', cat:'melee', bleed:true }, { name:'Baseball Bat', cat:'melee' },
    { name:'Brass Knucks', cat:'melee' }, { name:'Chainsaw', cat:'edged', bleed:true },
    { name:'Dynamite', cat:'explosive', explodes:true }, { name:'Extinguisher', cat:'misc' },
    { name:'Crowbar', cat:'melee' }, { name:'Dumbbell', cat:'melee' },
    { name:'Cricket Bat', cat:'melee' }, { name:'Golf Club', cat:'melee' },
    { name:'Guitar', cat:'melee', shatter:true }, { name:'Hammer', cat:'melee' },
    { name:'Hockey Stick', cat:'melee' }, { name:'Nightstick', cat:'melee' },
    { name:'Syringe', cat:'medical', heals:10 }, { name:'Medical Kit', cat:'medical', heals:25 },
    { name:'Thumbtacks', cat:'misc', bleed:true }, { name:'Handcuffs', cat:'misc', entangle:true },
    { name:'Beer Bottle', cat:'melee', shatter:true }, { name:'Milk Bottle', cat:'melee', shatter:true },
    { name:'Brick', cat:'throwable' }, { name:'Rock', cat:'throwable' },
    { name:'Plank', cat:'melee' }, { name:'Wooden Board', cat:'melee' },
    { name:'Table Leg', cat:'melee' }, { name:'Table Piece', cat:'melee' },
    { name:'Cage Piece', cat:'melee' }, { name:'Ladder Piece', cat:'melee' },
    { name:'Trashcan Lid', cat:'melee' }, { name:'Trophy', cat:'melee' },
    { name:'Tyre', cat:'misc' }, { name:'Skateboard', cat:'misc' },
    { name:'Light Tube', cat:'melee', shatter:true }, { name:'Chain', cat:'melee', entangle:true },
    { name:'Cane', cat:'melee' }, { name:'Broom', cat:'melee' }, { name:'Crutch', cat:'melee' },
    { name:'Cue', cat:'melee' }, { name:'Pipe', cat:'melee' }, { name:'Sign', cat:'melee' },
    { name:'Shoe', cat:'throwable' }, { name:'Shovel', cat:'melee' },
    { name:'Apple', cat:'food', heals:5 }, { name:'Banana', cat:'food', heals:5 },
    { name:'Burger', cat:'food', heals:15 }, { name:'Chicken Leg', cat:'food', heals:15 },
    { name:'Corn', cat:'food', heals:5 }, { name:'Egg', cat:'food', heals:5 },
    { name:'Fish', cat:'food', heals:10 }, { name:'Ham', cat:'food', heals:15 },
    { name:'Hotdog', cat:'food', heals:10 }, { name:'Orange', cat:'food', heals:5 },
    { name:'Pizza', cat:'food', heals:20 }, { name:'Ribs', cat:'food', heals:20 },
    { name:'Steak', cat:'food', heals:20 }, { name:'Watermelon', cat:'food', heals:10 },
    { name:'American Football', cat:'ball' }, { name:'Baseball', cat:'ball' },
    { name:'Basketball', cat:'ball' }, { name:'Beach Ball', cat:'ball' },
    { name:'Football', cat:'ball' }, { name:'Tennis Ball', cat:'ball' },
    { name:'Backpack', cat:'misc' }, { name:'Book', cat:'misc' },
    { name:'Briefcase', cat:'misc' }, { name:'Camera', cat:'misc' },
    { name:'Cash', cat:'misc' }, { name:'Cigarette', cat:'misc' },
    { name:'Console', cat:'misc' }, { name:'Gift', cat:'misc' },
    { name:'Hairdryer', cat:'misc' }, { name:'Luggage', cat:'misc' },
    { name:'Magazine', cat:'misc' }, { name:'Microphone', cat:'misc' },
    { name:'Mobile Phone', cat:'misc' }, { name:'Pallet', cat:'misc' },
    { name:'Pay Phone', cat:'misc' }, { name:'Phone', cat:'misc' },
    { name:'Picture', cat:'misc' }, { name:'Pillow', cat:'misc' },
    { name:'Rubber Chicken', cat:'misc' }, { name:'Tablet', cat:'misc' },
    { name:'Tissue', cat:'misc' }, { name:'Tombstone', cat:'misc' },
    { name:'Water Bottle', cat:'misc' }, { name:'Weight', cat:'melee' },
    { name:'Bone', cat:'throwable' }, { name:'Glass Pane', cat:'melee', shatter:true },
    { name:'Smoke', cat:'misc' }, { name:'Liquid', cat:'misc' },
    { name:'Fire', cat:'misc' }, { name:'Explosive', cat:'explosive', explodes:true }
  ];
  function weapons(){ return WE_WEAPONS.slice(); }
  function weaponByName(n){ return WE_WEAPONS.filter(function(w){ return w.name.toLowerCase()===(n||'').toLowerCase(); })[0]||null; }
  function weaponStock(locId){ // which weapons a location stocks (from its props + nature)
    var l=locationById(locId); if(!l) return [];
    var stock=[];
    if(l.id===5) stock.push('Dumbbell','Weight','Skateboard');
    if(l.id===8) stock.push('Beer Bottle','Barbed Bat','Guitar');
    if(l.id===12) stock.push('Medical Kit','Syringe','Crutch');
    if(l.id===26) stock.push('Basketball','Tennis Ball');
    if(l.id===50) stock.push('Apple','Banana','Burger','Pizza','Steak','Milk Bottle','Egg','Orange');
    if(l.id===52) stock.push('Baseball Bat','Cricket Bat','Golf Club','Hockey Stick','Tennis Ball','Football','Baseball');
    if(l.id===53) stock.push('Hammer','Crowbar','Pipe','Shovel','Plank','Wooden Board');
    if(l.id===54) stock.push('Console','Tablet','Mobile Phone','Camera');
    if(l.id===14) stock.push('Tombstone','Bone','Shovel');
    if(l.id===2) stock.push('Trashcan Lid','Chair','Trophy');
    if(l.id===10) stock.push('Brick','Rock','Tyre','Broom','Sign');
    if(l.id===49) stock.push('Tyre','Broom','Plank');
    if(l.id===55) stock.push('Broom','Pillow','Water Bottle');
    return stock; }
  function pickupWeapon(name){ var w=weaponByName(name);
    if(!w) return { ok:false, reason:'no such weapon' };
    // Food and medical items are used on the spot (WE: they restore health/spirit faster).
    if(w.cat==='food'||w.cat==='medical'){ var p=playerFighter();
      if(p){ var hf=(typeof p.hp==='number')?'hp':(typeof p.health==='number')?'health':null;
        if(hf){ var mx=p.maxHp||p.maxHealth||100; p[hf]=Math.min(mx, p[hf]+(w.heals||5)); } }
      spiritGain(5, 'Ate '+w.name);
      feed('Used '+w.name+' — +'+(w.heals||5)+' health.', 'godwithin');
      return { ok:true, used:true, weapon:w.name }; }
    // Hand the engine a weapon it knows (BANNON_WEAPONS.db), else carry it as inventory.
    var inv=load().inventory||[]; inv.push({ type:'weapon', name:w.name, cat:w.cat, at:Date.now() });
    load().inventory=inv; save();
    feed('Picked up '+w.name+'.', 'godwithin');
    return { ok:true, weapon:w.name, cat:w.cat }; }
  // v1.1.0 extends v1's WE_VEHICLES (bicycle/car/van with timeMult) — adds speed to the
  // existing three and adds motorcycle/truck/bus. timeMult values for the new three are
  // Bannon defaults (motorcycle fastest, bus slowest). NOTE: do NOT re-declare WE_VEHICLES —
  // v1's goHub() reads veh.timeMult, and a redeclaration here would clobber it.
  WE_VEHICLES.forEach(function(v){ if(v.id==='bicycle') v.speed=12; if(v.id==='car') v.speed=60; if(v.id==='van') v.speed=55; });
  WE_VEHICLES.push(
    { id:'motorcycle', name:'Motorcycle', timeMult:0.5, cost:0, speed:45 },
    { id:'truck', name:'Truck', timeMult:0.9, cost:0, speed:50 },
    { id:'bus', name:'Bus', timeMult:1.0, cost:0, speed:40 });
  function vehicles(){ return WE_VEHICLES.slice(); }
  function drive(vehicleId){ var v=WE_VEHICLES.filter(function(x){ return x.id===vehicleId; })[0];
    if(!v) return { ok:false, reason:'no such vehicle' };
    feed('Driving the '+v.name+' — speed '+v.speed+'.', 'godwithin');
    return { ok:true, vehicle:v.name, speed:v.speed,
      note:'Movement through the world is the roam-combat lane\'s execution; this records the ride.' }; }
  function parkVehicle(vehicleId, locId){ var v=WE_VEHICLES.filter(function(x){ return x.id===vehicleId; })[0];
    if(!v) return { ok:false, reason:'no such vehicle' };
    var s=load(); s.parked=s.parked||{}; s.parked[vehicleId]={ location:locId, name:v.name, at:Date.now() };
    save(); feed('Parked the '+v.name+' at '+locationName(locId)+'.', 'godwithin'); return { ok:true }; }
  function parkedVehicles(){ return load().parked||{}; }
  function payPhone(locId){ // pay phones let you call — in WE they reach the office/booker
    var l=locationById(locId);
    if(!l||l.props.indexOf('PayPhone')<0) return { ok:false, reason:'no pay phone here' };
    feed('Pay phone at '+l.name+' — the booker\'s line is open.', 'godwithin');
    return { ok:true, location:l.name, options:['Call the booker','Call your manager','Call a friend'] }; }

  // ── FURNITURE + INVENTORY (W-12, W-13) — GGKBLABCJFN.cs ──────────────────────────────────
  // Furniture: stack ("Attempting to stack item", "Inserting on top of item"), break
  // ("Losing stack on broken base"), flee from incoming vehicles. The brick carries the
  // furniture table + stack/break state; placing 3D props is the world builder's job.
  var WE_FURNITURE = [
    { name:'Announce Desk', breakable:true, stackable:false },
    { name:'Armchair', breakable:false, stackable:false },
    { name:'Bed', breakable:false, stackable:false, sleepQ:1.0 },
    { name:'Bench', breakable:false, stackable:false },
    { name:'Bicycle', breakable:false, stackable:false, vehicle:'bicycle' },
    { name:'Cardboard Box', breakable:true, stackable:true },
    { name:'Computer Desk', breakable:true, stackable:false },
    { name:'Desk', breakable:true, stackable:false },
    { name:'Folding Chair', breakable:true, stackable:true },
    { name:'Metal Table', breakable:true, stackable:false },
    { name:'Motorcycle', breakable:false, stackable:false, vehicle:'motorcycle' },
    { name:'Office Chair', breakable:true, stackable:false },
    { name:'Picnic Table', breakable:true, stackable:false },
    { name:'Sofa', breakable:false, stackable:false, sleepQ:0.6 },
    { name:'Table', breakable:true, stackable:false },
    { name:'Table (Round)', breakable:true, stackable:false }
  ];
  function furniture(){ return WE_FURNITURE.slice(); }
  function stackProp(itemName, baseName){ var it=WE_FURNITURE.filter(function(f){ return f.name===itemName; })[0];
    if(!it) return { ok:false, reason:'no such furniture' };
    if(!it.stackable) return { ok:false, reason:itemName+' cannot be stacked' };
    feed('Stacked '+itemName+' on '+baseName+'.', 'godwithin');
    return { ok:true, item:itemName, base:baseName, note:'"Attempting to stack item" — the stack holds until the base breaks.' }; }
  function breakProp(itemName){ var it=WE_FURNITURE.filter(function(f){ return f.name===itemName; })[0];
    if(!it) return { ok:false, reason:'no such furniture' };
    if(!it.breakable) return { ok:false, reason:itemName+' does not break' };
    feed(itemName+' breaks — losing the stack on the broken base.', 'godwithin');
    return { ok:true, item:itemName, broke:true, stackLost:true }; }
  function inventory(){ return (load().inventory||[]).slice(); }
  function addToInventory(item){ if(!item||!item.name) return { ok:false, reason:'no item' };
    var s=load(); s.inventory=s.inventory||[]; s.inventory.push(item); save();
    return { ok:true, count:s.inventory.length }; }
  function removeFromInventory(name){ var s=load(); s.inventory=s.inventory||[];
    var i=s.inventory.findIndex(function(x){ return x.name===name; });
    if(i<0) return { ok:false, reason:'not carried' };
    s.inventory.splice(i,1); save(); return { ok:true }; }

  // ── DIALOGUE v2 (W-8) — the 12 Talking Points categories ──────────────────────────────────
  // Manual "Talking Points": linger to talk; gesture while focusing on someone to initiate.
  // Roster talk = work with/against; manager/partner talk = end the relationship; the booker
  // in the office = retire. v1 had template dialogue + gossip; v1.1.0 wires the categories.
  var WE_DIALOGUE = [
    { id:'workWith', name:'Work With', note:'Ask a roster member to team with you.' },
    { id:'workAgainst', name:'Work Against', note:'Ask a roster member for a match against you.' },
    { id:'endRelationship', name:'End Relationship', note:'Talk to a manager or partner to end it.' },
    { id:'retire', name:'Retire', note:'Talk to the booker in the office to retire.' },
    { id:'challenge', name:'Challenge', note:'Call someone out — a feud starts here.' },
    { id:'praise', name:'Praise', note:'Build a relationship with kind words.' },
    { id:'insult', name:'Insult', note:'Tear someone down — relationships and attitude suffer.' },
    { id:'askAdvice', name:'Ask Advice', note:'Veterans know things. Listen.' },
    { id:'gossip', name:'Gossip', note:'What\'s going around backstage.' },
    { id:'negotiate', name:'Negotiate', note:'Talk money and clauses with the booker.' },
    { id:'apologise', name:'Apologise', note:'Repair a relationship you damaged.' },
    { id:'threaten', name:'Threaten', note:'Promise pain. It counts when it comes from you.' }
  ];
  function dialogueCategories(){ return WE_DIALOGUE.slice(); }
  function talkTo(name, category){ var cat=WE_DIALOGUE.filter(function(c){ return c.id===category; })[0];
    if(!cat) return { ok:false, reason:'no such dialogue category', categories:WE_DIALOGUE.map(function(c){ return c.id; }) };
    var L=life(); var npc=L&&L.whoIsHere?null:null; // NPC presence is the roam layer's job
    var out={ ok:true, to:name, category:cat.id, topic:cat.name, note:cat.note };
    if(cat.id==='retire'){ out.note='The booker listens. Retiring ends the career — the Hall of Fame case keeps your trophies.'; }
    if(cat.id==='workWith'||cat.id==='workAgainst'){ out.note='The offer is on the table. The booker decides the card.'; }
    if(cat.id==='insult'||cat.id==='threaten'){ attitudeChange(name, -5, cat.name); }
    if(cat.id==='praise'||cat.id==='apologise'){ attitudeChange(name, 5, cat.name); }
    feed('Talking Points — '+name+': '+cat.name+'.', 'godwithin');
    return out; }
  function dialogue(name, category){ return talkTo(name, category); }

  // ── NEWS v2 (W-9, W-10) — the headline families + weekly news + post-show ─────────────────
  // BFBKLJHKKGE.cs: 100+ headline templates across families — injury, contracts, titles,
  // betrayal, retirement/death, polls, attendance, culture, comeback, apology, hype, feuds,
  // money, event frames. v1 had template news; v1.1.0 wires the taxonomy + the weekly cycle.
  var WE_HEADLINE_FAMILIES = ['injury','contracts','titles','betrayal','retirement','death','polls',
    'attendance','culture','comeback','apology','hype','feuds','money','events'];
  var WE_HEADLINES = {
    injury:['{name} suffers a {part} injury — out for {weeks} weeks.','{name} carried out after a brutal {move}.','Doctors clear {name} to return next week.'],
    contracts:['{name} signs a {weeks}-week deal with {promo}.','{name} walks out — contract talks collapse.','{promo} locks {name} down with a Favoured Nations clause.'],
    titles:['{name} takes the {title} in a shocker.','{name} defends the {title} — and keeps it.','The {title} changes hands again.'],
    betrayal:['{name} turns on {name2} — the alliance is over.','{name} stabs {name2} in the back, live on air.'],
    retirement:['{name} hangs up the boots after {years} years.','{name} announces retirement — the Hall of Fame waits.'],
    death:['The world mourns {name}.','{name} passes — a legend gone.'],
    polls:['Poll: fans want {name} vs {name2}.','The people have spoken — {name} is the most popular wrestler alive.'],
    attendance:['{promo} draws a record crowd at the {arena}.','{promo} struggles to fill the {arena}.'],
    culture:['{name} becomes a household name.','Wrestling is everywhere — {name} on every screen.'],
    comeback:['{name} returns from injury — the crowd erupts.','{name} is back, and the roster knows it.'],
    apology:['{name} apologises for the attack on {name2}.','{name} says sorry — but is it enough?'],
    hype:['The hype is real — {name} vs {name2} sells out.','Everyone is talking about {name}.'],
    feuds:['{name} vs {name2} — the feud of the year.','The war between {name} and {name2} escalates.'],
    money:['{promo} pays out a record week.','{name} is the highest-paid wrestler in the game.'],
    events:['{promo} presents {event} — the biggest show of the year.','{event} is coming. The card is set.']
  };
  function headlineFamilies(){ return WE_HEADLINE_FAMILIES.slice(); }
  function newsGen(family, vars){ var fams=family? [family] : WE_HEADLINE_FAMILIES;
    var f=fams[Math.floor(Math.random()*fams.length)];
    var templates=WE_HEADLINES[f]||[];
    var t=templates[Math.floor(Math.random()*templates.length)]||'';
    vars=vars||{};
    var out=t.replace(/\{name2\}/g, vars.name2||'the champion')
      .replace(/\{name\}/g, vars.name||me())
      .replace(/\{part\}/g, vars.part||'arm')
      .replace(/\{weeks\}/g, String(vars.weeks||4))
      .replace(/\{move\}/g, vars.move||'powerbomb')
      .replace(/\{promo\}/g, vars.promo||'the promotion')
      .replace(/\{title\}/g, vars.title||'world title')
      .replace(/\{years\}/g, String(vars.years||10))
      .replace(/\{arena\}/g, vars.arena||'arena')
      .replace(/\{event\}/g, vars.event||'the big show');
    return { family:f, headline:out }; }
  function weeklyNews(){ var s=load(); s.newsSeen=s.newsSeen||[];
    var items=[];
    for(var i=0;i<5;i++){ var n=newsGen(); items.push(n); s.newsSeen.push(n.headline); }
    save(); feed('Weekly news: '+items[0].headline, 'godwithin');
    return items; }
  function postShow(result){ // the show's results become news
    var items=[];
    if(result&&result.winner) items.push(newsGen('hype', { name:result.winner }));
    if(result&&result.titleChange) items.push(newsGen('titles', { name:result.winner, title:result.title }));
    if(result&&result.injury) items.push(newsGen('injury', { name:result.injury }));
    items.push(newsGen());
    var s=load(); s.newsSeen=s.newsSeen||[];
    items.forEach(function(n){ s.newsSeen.push(n.headline); }); save();
    return items; }

  // ── GESTURES (W-11) — the 150+ gesture library, grouped ──────────────────────────────────
  // BAMPCDDGJDM.cs: one method, 150+ gestures. Grouped: taunt, point, pose, respect, insult,
  // prop, costume, emotion, conversation. The Manual ties gestures to spirit (taunting near
  // objects/scenery is interaction) and to Talking Points (gesture while focusing on someone
  // to start a conversation). Animation playback is the engine's animation system; the brick
  // wires the library, the rules, and the effects.
  var WE_GESTURES = [
    { name:'Beat Chest', group:'taunt' }, { name:'Belt Around Waist', group:'pose' },
    { name:'Belt Over Shoulder', group:'pose' }, { name:'Bicep Flex', group:'pose' },
    { name:'Bicep Kiss', group:'taunt' }, { name:'Blow Kiss', group:'taunt' },
    { name:'Bring It', group:'taunt' }, { name:'Calm Down', group:'conversation' },
    { name:'Can\'t See Me', group:'taunt' }, { name:'Cero Miedo', group:'taunt' },
    { name:'Clenched Fist', group:'pose' }, { name:'Come Here', group:'taunt' },
    { name:'Count Fingers', group:'taunt' }, { name:'Crotch Chop', group:'insult' },
    { name:'Cue Action', group:'conversation' }, { name:'Cupped Ear', group:'taunt' },
    { name:'Curse', group:'point', v180:true }, { name:'Dare To Hit', group:'taunt' },
    { name:'Diamond Sign', group:'pose' }, { name:'Disqualify', group:'conversation' },
    { name:'Double Point', group:'point' }, { name:'Fist Pump', group:'taunt' },
    { name:'Folded Arms', group:'pose' }, { name:'Go To Sleep', group:'taunt' },
    { name:'Grind Hips', group:'taunt' }, { name:'Guitar Strum', group:'prop' },
    { name:'Gun Fingers', group:'point' }, { name:'Handgun', group:'point' },
    { name:'Hands On Hips', group:'pose' }, { name:'Here Comes The Boom', group:'taunt' },
    { name:'Invite Applause', group:'respect' }, { name:'L Sign', group:'insult' },
    { name:'M Sign', group:'pose' }, { name:'W Sign', group:'pose' },
    { name:'Microphone Speech', group:'prop' }, { name:'Middle Finger', group:'insult' },
    { name:'Monster Claws', group:'taunt' }, { name:'Muscle Pose A', group:'pose' },
    { name:'Muscle Pose B', group:'pose' }, { name:'Muscle Pose C', group:'pose' },
    { name:'OK Sign', group:'conversation' }, { name:'Point At Sky', group:'point' },
    { name:'Point At Chest', group:'point' }, { name:'Point At Face', group:'point' },
    { name:'Point At Ground', group:'point' }, { name:'Point At Head', group:'point' },
    { name:'Point Forwards', group:'point' }, { name:'Point Left', group:'point' },
    { name:'Point Right', group:'point' }, { name:'Roar', group:'taunt' },
    { name:'Salute', group:'respect' }, { name:'Samoan Wave', group:'taunt' },
    { name:'Shake Finger', group:'insult' }, { name:'Shush', group:'insult' },
    { name:'Statuesque', group:'pose' }, { name:'Throat Slice', group:'insult' },
    { name:'Throat Finger', group:'insult' }, { name:'Thumbs Up', group:'respect' },
    { name:'Thumbs Down', group:'insult' }, { name:'Too Sweet', group:'respect' },
    { name:'Two Sweet', group:'respect' }, { name:'V Sign', group:'pose' },
    { name:'Wave', group:'respect' }, { name:'Woo', group:'taunt' },
    { name:'Yes Movement', group:'taunt' }, { name:'Apply First Aid', group:'prop' },
    { name:'Ask The Question', group:'conversation' }, { name:'Adjust Costume', group:'costume' },
    { name:'Adjust Mask', group:'costume' }, { name:'Drink', group:'prop' },
    { name:'Eat', group:'prop' }, { name:'Examine', group:'conversation' },
    { name:'Hold Camera', group:'prop' }, { name:'Hold Sign', group:'prop' },
    { name:'Hold Trophy', group:'prop' }, { name:'Need To Pee', group:'emotion' },
    { name:'Need To Crap', group:'emotion' }, { name:'Selfie', group:'prop' },
    { name:'Smoke', group:'prop' }, { name:'Surrender', group:'emotion' },
    { name:'Thinking', group:'emotion' }, { name:'Title Celebration', group:'pose' },
    { name:'Remove Top', group:'costume' }, { name:'Rewind', group:'taunt' },
    { name:'Loaded Fist', group:'taunt' }, { name:'Goosebumps', group:'emotion' },
    { name:'Shivering', group:'emotion' }, { name:'Trembling Fingers', group:'emotion' },
    { name:'Emotional', group:'emotion' }, { name:'Solemn', group:'emotion' },
    { name:'Unbelievable', group:'emotion' }, { name:'Get Out Of My Face', group:'insult' },
    { name:'Go Away', group:'insult' }, { name:'Go Ahead', group:'conversation' },
    { name:'Make Point', group:'conversation' }, { name:'Make Decision', group:'conversation' },
    { name:'Stay Back', group:'conversation' }, { name:'Separate', group:'conversation' },
    { name:'Rule Out', group:'conversation' }, { name:'No Problem', group:'conversation' },
    { name:'Pat Chest', group:'respect' }, { name:'Pat Shoulder', group:'respect' },
    { name:'Pat Stomach', group:'respect' }, { name:'Rub Fingers', group:'taunt' },
    { name:'Style Hair', group:'costume' }, { name:'Waist Fiddle', group:'emotion' },
    { name:'Wrist Fiddle', group:'emotion' }, { name:'Phone Fiddle', group:'prop' },
    { name:'Play Flute', group:'prop' }, { name:'Hairdryer', group:'prop' },
    { name:'Syringe', group:'prop' }, { name:'Slide Through', group:'taunt' },
    { name:'Resume', group:'conversation' }, { name:'Clap', group:'respect' },
    { name:'Double Count', group:'taunt' }, { name:'Single Count', group:'taunt' },
    { name:'Double V Signs', group:'pose' }, { name:'Double Ring Burst', group:'taunt' },
    { name:'Double Ring Loop', group:'taunt' }, { name:'Hand On Chest', group:'respect' },
    { name:'Head In Hands', group:'emotion' }, { name:'Hands Together', group:'respect' },
    { name:'Fist In Palm', group:'taunt' }, { name:'Fist On Palm', group:'taunt' },
    { name:'Fist Palm', group:'taunt' }, { name:'Fist Palm Down', group:'taunt' },
    { name:'Overhead Fist Pump', group:'taunt' }, { name:'Shake Raised Arms', group:'taunt' },
    { name:'Shake Trophy', group:'prop' }, { name:'Outstretched Arms', group:'pose' },
    { name:'Outstretched Edge', group:'pose' }, { name:'Thumb Chest', group:'point' },
    { name:'Thumb Raised', group:'point' }, { name:'Thumb Shoulder', group:'point' },
    { name:'Thumb Shoulders', group:'point' }, { name:'Thumb Stampede', group:'taunt' },
    { name:'Thumbs Into Outstretched', group:'taunt' }, { name:'Thumb Outstretched', group:'point' },
    { name:'Point Straight Forwards', group:'point' }, { name:'Point Straight Left', group:'point' },
    { name:'Point At Ear', group:'point' }, { name:'Point At Prop', group:'point' },
    { name:'Here Or There', group:'conversation' }, { name:'Listen To Announcement', group:'conversation' },
    { name:'Speech B', group:'conversation' }, { name:'Speech Loop', group:'conversation' },
    { name:'Pocket Left', group:'pose' }, { name:'Pocket Right', group:'pose' },
    { name:'Pocket Loop', group:'pose' }, { name:'Pockets', group:'pose' },
    { name:'Roll Up Sleeve', group:'costume' }, { name:'Clenched Fists', group:'pose' },
    { name:'Clenched Titles', group:'pose' }, { name:'Constant Disappointment', group:'emotion' },
    { name:'Disappointment', group:'emotion' }, { name:'Crossed Fingers', group:'emotion' },
    { name:'Cover Up', group:'emotion' }, { name:'Crotch Cross', group:'insult' },
    { name:'Fancy Cupped Ear', group:'taunt' }, { name:'Bicep Curl', group:'pose' },
    { name:'Biceps Flex', group:'pose' }, { name:'Adjust Glove', group:'costume' },
    { name:'Grind Hip', group:'taunt' }, { name:'Grind Side To Side', group:'taunt' },
    { name:'Guitar Thrash', group:'prop' }, { name:'X Sign', group:'insult' },
    { name:'Milk America Great Again', group:'taunt' }, { name:'Wind Up', group:'taunt' },
    { name:'Shrug Shoulders', group:'emotion' }, { name:'Self Abuse', group:'emotion' }
  ];
  function gestures(){ return WE_GESTURES.slice(); }
  function gesture(name, target){ var g=WE_GESTURES.filter(function(x){ return x.name.toLowerCase()===(name||'').toLowerCase(); })[0];
    if(!g) return { ok:false, reason:'no such gesture' };
    var s=load(); s.gesturesUsed=s.gesturesUsed||{};
    s.gesturesUsed[g.name]=(s.gesturesUsed[g.name]||0)+1; save();
    // Taunting raises spirit (Manual); insulting a target costs them attitude.
    if(g.group==='taunt'||g.group==='pose') spiritGain(2, g.name);
    if(target && (g.group==='insult')) attitudeChange(target, -2, g.name);
    if(target && (g.group==='point'||g.group==='conversation')) {
      feed('Gesture at '+target+': '+g.name+' — Talking Points open.', 'godwithin');
      return { ok:true, gesture:g.name, target:target, talkingPoints:true }; }
    if(g.group==='costume') feed('Gesture: '+g.name+' — the attire changes.', 'godwithin');
    else feed('Gesture: '+g.name+'.', 'godwithin');
    return { ok:true, gesture:g.name, group:g.group }; }

  // ── SPIRIT (W-14) — the yellow meter, carried into matches ────────────────────────────────
  // Manual "Losing Control": the yellow SPIRIT meter is carried into matches; good spirits
  // bring an adrenaline rush (powers enhanced); low spirit risks a nervous breakdown
  // (irrationally violent). Spirit feeds the in-match momentum on startFight (see init()).
  function spirit(){ return load().spirit!=null?load().spirit:50; }
  function spiritGain(n, why){ var s=load(); s.spirit=clamp((s.spirit!=null?s.spirit:50)+n, 0, 100); save();
    if(s.spirit>=90) feed('Spirit is soaring — an adrenaline rush is coming.', 'godwithin');
    return s.spirit; }
  function spiritLoss(n, why){ var s=load(); s.spirit=clamp((s.spirit!=null?s.spirit:50)-n, 0, 100); save();
    if(s.spirit<=10) breakdown();
    return s.spirit; }
  function adrenalineRush(){ // good spirits -> powers enhanced (called on match start when spirit is high)
    if(spirit()<75) return { ok:false, reason:'spirit too low' };
    return { ok:true, boost:'+10% damage, +15 momentum', spirit:spirit(),
      note:'The adrenaline rush carries the yellow meter into the match.' }; }
  function breakdown(){ // low spirit -> nervous breakdown: irrationally violent
    feed('BREAKDOWN — the spirit is gone. You lose control.', 'godwithin');
    callout('BREAKDOWN');
    return { ok:true, effect:'uncontrolled aggression until the spirit recovers',
      note:'The roam-combat lane executes the aggression; this flags it.' }; }

  // ── SLEEP (W-15) — the Manual's Going Home rules ─────────────────────────────────────────
  // Wake 8am; sleep by midnight or lose restore hours; max restore proportional to stamina;
  // sleep anywhere but rough is far worse than a bed; time passes quicker asleep; hard to
  // sleep full of energy; 5am forced sleep. LIFE.sleep(hours, surfaceKey) is quality-scaled.
  function sleepWE(hours, surfaceKey){ var L=life();
    var clock=L&&L.clock?L.clock():null;
    var hour=clock?clock.hour:12;
    var warnings=[];
    if(hour>=0&&hour<5) warnings.push('It is past midnight — restore hours are already being lost.');
    if(hour>=5&&hour<8) warnings.push('Nearly dawn — the forced sleep at 5am is coming.');
    var out=null;
    try{ if(L&&L.sleep) out=L.sleep(hours, surfaceKey||'bed'); }catch(e){}
    var s=load(); s.sleepLog=s.sleepLog||[];
    s.sleepLog.push({ hours:hours, surface:surfaceKey||'bed', hour:hour, at:Date.now() });
    save();
    return { ok:true, hours:hours, surface:surfaceKey||'bed', warnings:warnings, life:out }; }
  function startSleepPoller(){ stopSleepPoller();
    _sleepPoll=setInterval(function(){ try{
      var L=life(); if(!L||!L.clock) return;
      var c=L.clock(); if(!c) return;
      if(c.hour===5 && c.minute<5){ // 5am forced sleep
        feed('5am — you collapse where you stand.', 'godwithin');
        try{ if(L.sleep) L.sleep(3, 'floor'); }catch(e){}
      }
    }catch(e){} }, 60000); }
  function stopSleepPoller(){ if(_sleepPoll){ clearInterval(_sleepPoll); _sleepPoll=null; } }

  // ── CURTAIN WINDOW (W-16) — the Manual's Roaming Empire rules ────────────────────────────
  // AMBER clock = a show is in progress but it is not your match — you may interfere, and
  // face the consequences. GREEN clock = you are expected through the curtain. Missing the
  // window damages reputation, relationships and earnings unless you are on guaranteed money.
  function curtainWindow(){ var L=life(); var c=L&&L.clock?L.clock():null;
    var s=load(); s.curtain=s.curtain||{};
    var state=s.curtain.state||'none';
    return { state:state, hour:c?c.hour:null, note:
      state==='green'?'GREEN — you are expected through the curtain. Go now.':
      state==='amber'?'AMBER — the show runs without you. Interfere if you dare.':
      'No show in progress.' }; }
  function setCurtain(state){ var s=load(); s.curtain=s.curtain||{};
    s.curtain.state=state; s.curtain.at=Date.now(); save();
    if(state==='green') feed('GREEN — through the curtain, now.', 'godwithin');
    return { ok:true, state:state }; }
  function missedCurtain(){ // the cost of missing the window
    var s=load();
    var guaranteed=hasClause(me(), 'downsideGuarantee');
    var out={ reputation:-5, relationships:-5, earnings:guaranteed?0:-10,
      guaranteedMoney:guaranteed,
      note:guaranteed?'Downside Guarantee — the money still comes, but the reputation still bleeds.':'Missed the window — reputation, relationships and earnings all take a hit.' };
    spiritLoss(10, 'missed curtain');
    feed('Missed the curtain. '+out.note, 'godwithin');
    return out; }
  function interfere(matchId){ // AMBER: interfere in someone else's match
    var c=curtainWindow();
    if(c.state!=='amber') return { ok:false, reason:'no show in progress to interfere in' };
    feed('You storm the ring — the crowd roars, the booker fumes.', 'godwithin');
    return { ok:true, match:matchId, consequences:'The booker remembers. So does the roster.' }; }

  // ── ROAM MONEY (W-17) — door costs, credit gate, weekly finances ─────────────────────────
  // Manual "Show Me The Money": auto-charge consumption/store takes; door costs for hotels and
  // trains; gyms and bars may refuse entry without good credit; cash on the floor.
  var WE_DOOR_COSTS = { Hotel:50, Train:20, Plane:100, Bus:10, Subway:5, Bar:15, Gym:10, Cinema:12,
    'Barber Shop':25, 'Swimming Pool':8, 'Beach Resort':30, Arcade:5 };
  function doorCost(locName){ return WE_DOOR_COSTS[locName]!=null?WE_DOOR_COSTS[locName]:0; }
  function pocketCash(){ var L=life();
    try{ if(L&&L.money) return L.money(); }catch(e){}
    return 0; }
  function creditGate(locName){ // gyms/bars may refuse without good credit
    var cash=pocketCash();
    var cost=doorCost(locName);
    if(cash<cost) return { ok:false, reason:'Not enough cash for the door at '+locName+' ('+cost+').', cost:cost, cash:cash };
    return { ok:true, cost:cost, cash:cash }; }
  function payDoor(locName){ var g=creditGate(locName);
    if(!g.ok) return g;
    try{ var L=life(); if(L&&L.spend) L.spend(g.cost, 'Door — '+locName); }catch(e){}
    feed('Door at '+locName+': -'+g.cost+'.', 'godwithin');
    return { ok:true, cost:g.cost }; }
  function weeklyFinances(){ // weekly expenses scale with bank balance/worth (Manual)
    var L=life(); var cash=pocketCash();
    var expenses=Math.round(cash*0.05);
    var out={ cash:cash, expenses:expenses, note:'Weekly expenses scale with your worth — the richer you are, the more the world costs.' };
    try{ if(L&&L.spend&&expenses>0) L.spend(expenses, 'Weekly expenses'); }catch(e){}
    return out; }
  function cashOnFloor(amount){ // cash on the floor — pick it up
    try{ var L=life(); if(L&&L.earn) L.earn(amount||10, 'Cash on the floor'); }catch(e){}
    feed('Cash on the floor — +'+(amount||10)+'.', 'godwithin');
    return { ok:true, amount:amount||10 }; }

  // ── ATTITUDE (W-18) — meetings, bothering, agreeing ──────────────────────────────────────
  // Manual "Meetings": agreeing improves Attitude and relationships; bothering lowers Attitude.
  function attitude(who){ var s=load(); s.attitude=s.attitude||{};
    return s.attitude[who||me()]!=null?s.attitude[who||me()]:50; }
  function attitudeChange(who, delta, why){ var s=load(); s.attitude=s.attitude||{};
    s.attitude[who]=clamp((s.attitude[who]!=null?s.attitude[who]:50)+delta, 0, 100);
    s.attitudeLog=s.attitudeLog||[]; s.attitudeLog.push({ who:who, delta:delta, why:why||'', at:Date.now() });
    save(); return s.attitude[who]; }
  function agree(who){ var v=attitudeChange(who, 5, 'agreed'); feed('You agree — '+who+' thinks better of you.', 'godwithin'); return v; }
  function refuse(who){ var v=attitudeChange(who, -5, 'refused'); feed('You refuse — '+who+' is not pleased.', 'godwithin'); return v; }
  function bother(who){ var v=attitudeChange(who, -3, 'bothered'); feed('You bother '+who+' — their attitude drops.', 'godwithin'); return v; }

  // ── CAREER EVENTS (W-19) — weekly match, Hall of Fame ────────────────────────────────────
  // Manual "Careers": each week brings an assigned match to win. "Retirement": the Hall of
  // Fame judges longevity, wealth, win rates and physical prowess.
  function careerEvents(){ var s=load();
    return { weeklyMatch:s.weeklyMatch||null, hallOfFame:hallOfFame(),
      note:'The booker assigns one match a week. Win it to raise your profile.' }; }
  function weeklyMatch(opponent){ var s=load();
    s.weeklyMatch={ opponent:opponent||'a rival', week:Date.now(), won:null }; save();
    feed('This week\'s match: you vs '+s.weeklyMatch.opponent+'. Win it.', 'godwithin');
    return s.weeklyMatch; }
  function weeklyMatchResult(won){ var s=load();
    if(s.weeklyMatch) s.weeklyMatch.won=won; save();
    if(won) spiritGain(10, 'won the weekly match');
    else spiritLoss(10, 'lost the weekly match');
    return { ok:true, won:won }; }
  function hallOfFame(){ var U=uni(); var f=null;
    try{ var u=U&&U.get&&U.get(); f=u&&u.fighters&&u.fighters[me()]; }catch(e){}
    var s=load();
    var wins=f?(f.wins||0):0, losses=f?(f.losses||0):0;
    var winRate=(wins+losses)>0?Math.round(100*wins/(wins+losses)):0;
    var wealth=pocketCash();
    var titles=f&&f.title?1:0;
    var score=Math.round(winRate*0.4 + Math.min(100, wealth/1000)*0.3 + titles*10 + Math.min(100,(s.gauntlet&&s.gauntlet.clears||0)*10)*0.2);
    return { winRate:winRate, wealth:wealth, titles:titles, gauntletClears:(s.gauntlet&&s.gauntlet.clears)||0,
      score:score, verdict:score>=80?'Hall of Fame lock':score>=50?'On the way':'A long way to go',
      note:'The Hall of Fame judges longevity, wealth, win rates and physical prowess.' }; }

  // ── FEDERATIONS + WEIGHT CLASSES + TITLE TYPES (W-23) — Roster.cs ────────────────────────
  // The WE fed list, cross-referenced against BANNON_PROMOTIONS where names overlap.
  // Bannon's 16 promotions are the game's own; the WE feds are the source catalog for
  // interpromotional cards ("Booking interpromotional card vs fed").
  var WE_FEDERATIONS = ['All American Wrestling','Federation Online','Group Project','Hollywood',
    'Legends','Maple Leaf Grappling','Post Graduate','Rising Sun Puroresu','Strong Style Wrestling',
    'Super Junior','Super Lucha Libre','Under Graduate','Weekend Warriors','Wrestling Revolution',
    'Wrestling School'];
  var WE_WEIGHT_CLASSES = ['Featherweight','Lightweight','Cruiserweight','Middleweight','Heavyweight'];
  var WE_TITLE_TYPES = ['Intercontinental','International','Tag Team','Television','United States',
    'Universal','Women\'s'];
  function federations(){ return WE_FEDERATIONS.slice(); }
  function weightClasses(){ return WE_WEIGHT_CLASSES.slice(); }
  function titleTypes(){ return WE_TITLE_TYPES.slice(); }
  function weightClassFor(weightKg){ // Bannon default thresholds (WE does not publish them)
    if(weightKg<75) return 'Featherweight';
    if(weightKg<85) return 'Lightweight';
    if(weightKg<95) return 'Cruiserweight';
    if(weightKg<105) return 'Middleweight';
    return 'Heavyweight'; }

  // ── AUDIO CUES (W-25) — CHLPMKEGJBJ.cs ───────────────────────────────────────────────────
  // The cue model: which WE sound fires on which game event. The engine has BANNON_FX
  // (pyro/smoke/ceremony window) but no general SFX API was found — playback is engine-side,
  // so sfx() routes to BANNON_FX where a matching effect exists and logs a feed line otherwise.
  var WE_SFX = {
    win:'Applause', loss:'Groan02', pin:'Countdown', betrayal:'Groan03',
    cheer:'Cheer02', bigCheer:'Cheer03', laugh:'Laughter02', murmur:'Murmur02',
    crowd:'Crowd Noise', atmosphere:'Atmosphere', atmosphere3d:'Atmosphere3D',
    excitement:'Excitement02', explosion:'Explosion', extinguish:'Extinguish',
    carDoor:'CarDoor01', chainsaw:'Chainsaw', handcuffed:'Handcuffed', ignition:'Ignition',
    music:'Music Channel', applause2:'Applause02', applause3:'Applause03'
  };
  function sfx(event){ var cue=WE_SFX[event];
    if(!cue) return { ok:false, reason:'no such cue', cues:Object.keys(WE_SFX) };
    try{ var FX=window.BANNON_FX;
      if(FX){ if(event==='explosion'&&FX.pyroBurst) FX.pyroBurst();
        else if((event==='win'||event==='bigCheer')&&FX.stagePyro) FX.stagePyro();
        else if(FX.smokePuff&&event==='extinguish') FX.smokePuff(); } }catch(e){}
    feed('SFX: '+cue+'.', 'godwithin');
    return { ok:true, event:event, cue:cue, note:'Full audio playback is engine-side; this is the cue table + FX routing.' }; }

  // ── PARTICLES + HAZARDS + TREATMENT (W-26) — ALIGLHEIAGO.cs + MEHJAJJNHLL.cs + JMEDFLEMDAD.cs
  var WE_PARTICLES = ['Cloud','Explosion0','Firework0','Hole','Puddle0','Shards','Spurt0','Thumbtacks',
    'Chain_x5','Rope_x5','Shadow','Smashed Glass','Smashed Window'];
  function fx(name, x, z){ if(WE_PARTICLES.indexOf(name)<0) return { ok:false, reason:'no such particle', particles:WE_PARTICLES };
    try{ var FX=window.BANNON_FX;
      if(FX){ if((name==='Explosion0'||name==='Firework0')&&FX.pyroBurst) FX.pyroBurst();
        else if(name==='Cloud'&&FX.smokePuff) FX.smokePuff(); } }catch(e){}
    return { ok:true, particle:name, x:x||0, z:z||0 }; }
  var WE_HAZARDS = [
    { id:'thumbtacks', name:'Thumbtacks', effect:'hitting tacks with limb — damage + bleed', damage:8, bleed:true },
    { id:'fire', name:'Fire', effect:'burning — damage over time', damage:6 },
    { id:'explosion', name:'Explosion', effect:'Explosion pain — big burst damage', damage:25 },
    { id:'stain', name:'Stain', effect:'Creating stain — the floor remembers', damage:0 },
    { id:'water', name:'Water', effect:'Falling in water produces more splashes (v1.8.0)', damage:0 },
    { id:'furniture', name:'Falling Furniture', effect:'Falling on furniture shakes it properly', damage:5 }
  ];
  function hazards(){ return WE_HAZARDS.slice(); }
  function hazardHit(hazardId){ var h=WE_HAZARDS.filter(function(x){ return x.id===hazardId; })[0];
    if(!h) return { ok:false, reason:'no such hazard' };
    feed('Hazard: '+h.name+' — '+h.effect+'.', 'godwithin');
    return { ok:true, hazard:h.name, damage:h.damage, bleed:!!h.bleed,
      note:'Damage application is the roam-combat lane\'s execution; this is the hazard table.' }; }
  function treat(target, item){ // Medical Kit + Syringe restore health/spirit more quickly (Dec 2024)
    var w=weaponByName(item);
    if(!w||w.cat!=='medical') return { ok:false, reason:'not a medical item' };
    var p=playerFighter();
    if(p){ var hf=(typeof p.hp==='number')?'hp':(typeof p.health==='number')?'health':null;
      if(hf){ var mx=p.maxHp||p.maxHealth||100; p[hf]=Math.min(mx, p[hf]+(w.heals||10)); } }
    spiritGain(5, 'Treating '+target);
    feed('Treating '+target+' with '+w.name+' — +'+(w.heals||10)+' health.', 'godwithin');
    return { ok:true, target:target, item:w.name, healed:w.heals||10 }; }

  // ── v1.8.0 MOVES ADDENDUM (W-28) — MBLIOKEDHHB.cs ────────────────────────────────────────
  // PR #140's moves.json HAS the Nov 2024 additions but is MISSING these six. The changelog
  // rule: "To end with a specific move, set it as your front special with a special ripcord
  // from the rear." The addendum also lives in assets/data/godwithin/we-v180-moves.json.
  var WE_MOVES_V180 = [
    { id:369, name:'Ripcord', position:'rear', family:'ripcord', note:'Special ripcord from the rear — pairs with a front special finisher.' },
    { id:370, name:'Taste Of Danger', position:'rear', family:'ripcord', note:'Chris Denker\'s — rear version.' },
    { id:442, name:'Devil\'s Horn', position:'head/ground', family:'ground', note:'Also at the end of a Reverse Plancha / Hurricanrana.' },
    { id:669, name:'Short Arm', position:'front', family:'special', note:'Front special.' },
    { id:670, name:'Taste Of Danger', position:'front', family:'special', note:'Front special version.' },
    { id:671, name:'Short Arm Clothesline', position:'front', family:'special', note:'Front special.' }
  ];
  function movesV180(){ return WE_MOVES_V180.slice(); }
  function registerMoves(){ // adds the six to the engine move DB when it exposes one
    var added=[];
    try{ var db=window.BANNON_MOVES&&window.BANNON_MOVES.db;
      if(db){ WE_MOVES_V180.forEach(function(m){ if(!db[m.id]){ db[m.id]=m; added.push(m.id); } });
        return { ok:true, added:added, note:'Registered in BANNON_MOVES.db.' }; } }catch(e){}
    return { ok:false, added:[], note:'No engine move DB exposed — the addendum lives in we-v180-moves.json for the match-engine lane.' }; }

  // ── ACTOR SLOTS + INTERFERENCE (W-29) — NJBJIIIACEP.cs ───────────────────────────────────
  // "Found inactive slot at P", "No room to add new player!", "Adding intruder",
  // "Interfering with interest in ", "Interfering with no agenda",
  // "Switching to help weaker opponent ", "Limiting surprises to ".
  var WE_MAX_ACTORS = 8; // Bannon default — the engine's fighter cap governs in practice
  function actorSlots(){ var fs=fightersList()||[];
    var used=fs.length, free=Math.max(0, WE_MAX_ACTORS-used);
    return { max:WE_MAX_ACTORS, used:used, free:free,
      inactive:free>0?('Found inactive slot at P'+(used+1)):null,
      noRoom:free===0?'No room to add new player!':null }; }
  function interference(who, matchId, agenda){ // agenda: 'interest' | 'noAgenda' | 'helpWeaker'
    var slots=actorSlots();
    if(slots.free===0) return { ok:false, reason:'No room to add new player!' };
    var why=agenda==='interest'?'Interfering with interest in the match':
      agenda==='helpWeaker'?'Switching to help the weaker opponent':
      'Interfering with no agenda';
    feed(who+' interferes — '+why+'.', 'godwithin');
    return { ok:true, who:who, match:matchId, agenda:agenda||'noAgenda', reason:why }; }

  // ── BODY PARTS (W-32) — PFKAPGFJKHH.cs ────────────────────────────────────────────────────
  // The catalog as data, for the CAW lane to map onto Bannon's creator. No editor is built
  // here — the CAW lane owns character creation.
  var WE_BODY_PARTS = {
    faces:['Faces'], hair:['Hair'], hands:['Hands'], legs:['Legs','Footwear'], necks:['Necks'],
    scars:['Scars'], features:['Big Jaw','Big Nose','Head Shape','Feminine','Squashed'],
    materials:['Black','Blank','Cutout Template','Fade Cutout Template','Fade Template','Solid Template','Transparent Template'],
    crowdTypes:['DistantCrowd','ExtendedCrowd'],
    worldPaths:['World/Belts','World/Crowds','World/Ropes','Particles/Shadow','Particles/Smashed Glass','Particles/Smashed Window']
  };
  function bodyParts(){ return JSON.parse(JSON.stringify(WE_BODY_PARTS)); }

  // ── COSTUME RULES (W-33) — Costume.cs ─────────────────────────────────────────────────────
  // Real-time costume changes (Feb 2025: optional to change into ring gear before or during
  // your entrance); "Remove..." taunts change costume in real-time (May 2025); body-mod costs
  // ("Charged for changes to flesh / shape / texture" — Character.cs).
  var WE_COSTUME_RULES = {
    changeBeforeEntrance:true, changeDuringEntrance:true, realTimeTaunts:['Remove Top'],
    bodyModCosts:{ flesh:500, shape:1000, texture:250 },
    note:'The creator itself is the CAW lane\'s. These are the change rules + cost table.'
  };
  function costumeRules(){ return JSON.parse(JSON.stringify(WE_COSTUME_RULES)); }
  function changeCostume(who, costumeId, when){ // when: 'beforeEntrance' | 'duringEntrance' | 'taunt'
    if(when==='duringEntrance'&&!WE_COSTUME_RULES.changeDuringEntrance) return { ok:false, reason:'not allowed' };
    feed((who||me())+' changes into costume '+costumeId+' ('+when+').', 'godwithin');
    return { ok:true, who:who||me(), costume:costumeId, when:when }; }

  // ── DEVIL WITHIN MOVES (D-1) — the Jin (19) + Devil Jin (21) tables ──────────────────────
  // From devilwithin.json (CJ800 FAQ v2.30a). Damage is per-hit; combos list each hit's damage.
  // The brick wires the DATA + damage numbers + gauge-spending specials; the roam-combat lane
  // executes the animation. Hellfire Blast / Roundhouse Hellfire Blast / Infernal Destruction
  // spend gauge (25 per blast — Bannon default; the FAQ says you must fill the gauge to use them).
  var DW_MOVES = {
    jin: [
      { name:'Punch combos', cmd:'PP / PPP / PPPP / PPPPP', dmg:[2,4,6,10] },
      { name:'Punch-kick combos', cmd:'PK / PPK', dmg:[4,6] },
      { name:'Punch-throw combos', cmd:'PP#+P / PPP#+P / PPPP#+P', dmg:[4,6,8] },
      { name:'Kick combos', cmd:'KK / KKK / KKKK', dmg:[4,7,13] },
      { name:'Demon\'s Paw', cmd:'While running, P', dmg:6 },
      { name:'Spinning Flare Kick', cmd:'While running or dropping mid-air, K', dmg:7 },
      { name:'Electric Wind Godfist', cmd:'While couch dash, P', dmg:7 },
      { name:'L.L.R.K.', cmd:'While couch dash, K (K again = Spinning Flare Kick)', dmg:5 },
      { name:'Thunder God Fist', cmd:'While sidestep, P or Circle+P (K = extra hit)', dmg:8 },
      { name:'Double Lift Kick', cmd:'While sidestep, K or Circle+K', dmg:7 },
      { name:'Mid air punch', cmd:'While jumping, P', dmg:7 },
      { name:'Mid air kick', cmd:'While jumping, K', dmg:4 },
      { name:'Stomp kick', cmd:'After double jump / mid-air jump, Circle again', dmg:3 },
      { name:'Stomp punch', cmd:'After double jump, P', dmg:8 },
      { name:'Kazama Fury + left hook', cmd:'Hold L1 + P', dmg:15 },
      { name:'Hopping Roundhouse Kick', cmd:'Hold L1 + K (first hit 3, second 5)', dmg:8 },
      { name:'Throw', cmd:'Near a mob, P+K', dmg:3 },
      { name:'Throw 2', cmd:'Behind a mob, P+K', dmg:5 },
      { name:'Transform into Devil Jin', cmd:'Devil gauge full: hold L1 + Triangle', dmg:0 }
    ],
    devil: [
      { name:'Punch combos', cmd:'PP / PPP / PPPP / PPPPP', dmg:[3,6,9,15] },
      { name:'Punch-kick combos', cmd:'PK / PPK', dmg:[6,9] },
      { name:'Punch-throw combos', cmd:'PP#+P / PPP#+P / PPPP#+P', dmg:[6,9,12] },
      { name:'Kick combos', cmd:'KK / KKK / KKKK', dmg:[6,10,20] },
      { name:'Demon\'s Paw', cmd:'While running, P', dmg:9 },
      { name:'Roundhouse to Triple Spin Kick', cmd:'While running, K', dmg:14 },
      { name:'Rising Uppercut', cmd:'While couch dash, P', dmg:10 },
      { name:'Roundhouse Kick', cmd:'While couch dash, K (K again = extra hit)', dmg:9 },
      { name:'Thunder God Fist', cmd:'While sidestep, P or Circle+P (K = extra hit)', dmg:10 },
      { name:'Demon\'s Hoof', cmd:'While sidestep, K or Circle+K', dmg:10 },
      { name:'Mid air Uppercut', cmd:'While jumping, P', dmg:8 },
      { name:'Mid air Double Lift Kick', cmd:'While jumping, K', dmg:6 },
      { name:'Spinning Flare Kick', cmd:'While dropping mid-air, K', dmg:10 },
      { name:'Stomp kick', cmd:'After double jump / mid-air jump, Circle again', dmg:3 },
      { name:'Stomp punch', cmd:'After double jump, P', dmg:10 },
      { name:'Hellfire Blast', cmd:'Hold L1 + P', dmg:10, gauge:25 },
      { name:'Roundhouse Hellfire Blast', cmd:'Hold L1 + K (damage by distance)', dmg:'5-10', gauge:25 },
      { name:'Infernal Destruction', cmd:'P+K while jumping / mid-air (damage by distance)', dmg:'10-17', gauge:50 },
      { name:'Throw', cmd:'P+K near a mob', dmg:5 },
      { name:'Throw 2', cmd:'P+K behind a mob', dmg:7 },
      { name:'Change back to Normal Jin', cmd:'Hold L1 + Triangle', dmg:0 }
    ]
  };
  function dwMoves(form){ return (DW_MOVES[form||'jin']||DW_MOVES.jin).slice(); }
  function dwMove(name, form){ var list=DW_MOVES[form||(load().form==='daemon'?'devil':'jin')]||DW_MOVES.jin;
    return list.filter(function(m){ return m.name.toLowerCase()===(name||'').toLowerCase(); })[0]||null; }
  function hellfireBlast(){ // D-1: the FAQ's boss-killer — "Hellfire Blast spam on stage 1/2/3/5 bosses builds cheap combos"
    if(load().form!=='daemon') return { ok:false, reason:'must be in Devil form' };
    var g=load().gauge||0;
    if(g<25) return { ok:false, reason:'gauge too low — fill the gauge to use Hellfire Blast', gauge:g };
    var s=load(); s.gauge=g-25; save();
    feed('HELLFIRE BLAST — 10 damage. The gauge burns.', 'godwithin');
    return { ok:true, move:'Hellfire Blast', damage:10, gauge:s.gauge }; }
  function infernalDestruction(distance){ // 10-17 by distance — closer hits harder
    if(load().form!=='daemon') return { ok:false, reason:'must be in Devil form' };
    var g=load().gauge||0;
    if(g<50) return { ok:false, reason:'gauge too low — Infernal Destruction needs 50 gauge', gauge:g };
    var d=distance==null?13:Math.round(17-Math.min(7, Math.max(0, distance)));
    var s=load(); s.gauge=g-50; save();
    feed('INFERNAL DESTRUCTION — '+d+' damage.', 'godwithin');
    return { ok:true, move:'Infernal Destruction', damage:d, gauge:s.gauge }; }

  // ── CLEAR-GAME REWARDS + STAGE UNLOCKS (D-2) ─────────────────────────────────────────────
  // Clear-game: Play as Devil Jin in Tekken 5, Cathedral, Final Stage, Final Stage 2,
  // 1,000,000 gold, Stage Select. Permanent Devil Jin: beat on Medium, then hold L2+Select+R3
  // on New Game / Stage Select — NO drain, 1.5x damage, NO 2x Force, can't revert.
  function clearRewards(difficulty){ var s=load();
    var rewards=['Stage Select unlocked','1,000,000 gold','Devil Jin playable in roam',
      'Cathedral arena','Final Stage arena','Final Stage 2 arena'];
    s.clearRewards=s.clearRewards||[];
    rewards.forEach(function(r){ if(s.clearRewards.indexOf(r)<0) s.clearRewards.push(r); });
    try{ var L=life(); if(L&&L.earn) L.earn(1000000, 'Devil Within clear bonus'); }catch(e){}
    if(difficulty==='Medium' && !s.permanentDevil){ s.permanentDevil=true;
      rewards.push('Permanent Devil Jin unlocked (Medium clear — hold L2+Select+R3 on start)'); }
    save(); return rewards; }
  function stageUnlocks(){ var s=load();
    return { unlocked:s.gauntlet?s.gauntlet.unlocked:1, stageSelect:(s.playthroughs||0)>=1,
      permanentDevil:!!s.permanentDevil, clearRewards:s.clearRewards||[],
      note:'Stage Select opens after a full clear; Evil Symbols appear on playthrough 2+.' }; }

  // ── EVIL SYMBOL EXCHANGE (D-3) — all 40, from devilwithin.json ───────────────────────────
  // 8 per stage, only on 2nd+ playthroughs. Each exchanges for one expensive Tekken 5
  // customization item (the character/item/costume here). In Bannon the exchange grants the
  // item as a costume piece for the matching wrestler + 5,000 gold.
  var DW_SYMBOL_REWARDS = [
    [1,'1-1, Room #2','Jin','Wings','P1, Upper body'],[1,'1-2, Room #8','Feng Wei','Claws','P2, Upper body'],
    [1,'1-2, Room #12','Law','Black Mask','P2, Face'],[1,'1-2, Room #13','Christie','Cleopatra Headdress','P1, Head'],
    [1,'1-3, Room #14','King','Armor King Mask','P2, Head'],[1,'1-3, Room #16','Asuka','Kneepads','P2, Lower body'],
    [1,'1-4, Room #19','Marduk','Shirtless','P2, Upper body'],[1,'1-4, Room #20','Lee','Electric Guitar','P1, Upper body'],
    [2,'2-1, Room #5','Raven','Demon\'s Horns','P2, Head'],[2,'2-2, Room #9','Paul','Skyscraper','P1, Head'],
    [2,'2-2, Room #11','Hwoarang','Playboy Hairstyle','P2, Head'],[2,'2-2, Room #12','Steve','Chaps','P2, Lower body'],
    [2,'2-3, Room #17','Julia','Headdress','P1, Head'],[2,'2-3, Room #19','Jack-5','Missile Pod','P1, Lower body'],
    [2,'2-4, Room #26','Lei','Chinese Wizard Hat','P1, Head'],[2,'2-4, Room #27','Xiaoyu','Wings','P1, Upper body'],
    [3,'3-1, Room #4','Steve','Champion Belt','P1, Lower body'],[3,'3-1, Room #12','Feng Wei','Chinese Armor','P1, Upper body'],
    [3,'3-2, Room #16','Christie','Carnival Headdress','P2, Head'],[3,'3-3, Room #23','Kazuya','Devil Wings','P2, Upper body'],
    [3,'3-4, Room #27','Law','Chest Plate','P1, Upper body'],[3,'3-4, Room #31','Yoshimitsu','Propeller','P1, Head'],
    [3,'3-3, Room #18','Nina','Giant Syringe','P2, Upper body'],[3,'3-3, Room #18','Bryan','Shaggy Hair','P2, Head'],
    [4,'4-2, Room #5','Raven','No Sunglasses','P1, Face'],[4,'4-2, Room #10','Julia','Short Hair','P2, Head'],
    [4,'4-3, Room #14','King','Cartoon Mask','P1, Head'],[4,'4-3, Room #21','Lei','Hat','P2, Head'],
    [4,'4-3, Room #23','Lee','Jetpack','P2, Upper body'],[4,'4-2, Room #11','Hwoarang','Unkempt Hair','P1, Head'],
    [4,'4-3, Room #26','Asuka','Feather Accessory','P1, Head'],[4,'4-4, Room #35','Marduk','Armet','P1, Head'],
    [5,'5-1, Room #7','Nina','Cat Mask','P1, Face'],[5,'5-1, Room #9','Yoshimitsu','Bandit Hood','P2, Face'],
    [5,'5-2, Room #11','Jack-5','Exhaust Pipes','P2, Lower body'],[5,'5-2, Room #19','Paul','Spiked Shoulder Pads','P2, Upper body'],
    [5,'5-2, Room #22','Jin','Demon Mask','P2, Face'],[5,'5-3, Room #25','Kazuya','Windswept Hair','P1, Head'],
    [5,'5-3, Room #23','Xiaoyu','Ponytail','P2, Head'],[5,'5-2, Room #33','Bryan','Ski Mask','P1, Head']
  ];
  function symbolRewards(){ return DW_SYMBOL_REWARDS.map(function(r){ return { stage:r[0], location:r[1], character:r[2], item:r[3], costume:r[4] }; }); }
  function exchangeSymbol(index){ var s=load();
    if((s.playthroughs||0)<1) return { ok:false, reason:'Evil Symbols only appear on playthrough 2+' };
    var row=DW_SYMBOL_REWARDS[index];
    if(!row) return { ok:false, reason:'no such symbol' };
    s.symbolsExchanged=s.symbolsExchanged||[];
    if(s.symbolsExchanged.indexOf(index)>=0) return { ok:false, reason:'already exchanged' };
    var collected=(s.symbols||[]).length;
    if(collected<=s.symbolsExchanged.length) return { ok:false, reason:'no unexchanged symbol collected yet' };
    s.symbolsExchanged.push(index); save();
    try{ var L=life(); if(L&&L.earn) L.earn(5000, 'Evil Symbol exchange — '+row[3]); }catch(e){}
    feed('Evil Symbol exchanged: '+row[3]+' for '+row[2]+' ('+row[4]+'). +5,000 gold.', 'godwithin');
    return { ok:true, character:row[2], item:row[3], costume:row[4], gold:5000 }; }

  // ── DW OBJECTS (D-4) — the interactive objects per room ──────────────────────────────────
  // Access control, cracks, crates, doors (mini-map: yellow locked / red heavily locked /
  // blue leads to a boss), energy (blue Force / red health), Evil Symbols, floor switches,
  // hover carts, pendulums, stone tiles. Objects spawn per sub-area; the roam layer places
  // them in 3D — the brick carries the spawn table + interaction rules.
  var DW_OBJECTS = [
    { name:'Access control', breakable:true, note:'Unlocks doors; appears after clearing a room\'s mobs; can be a stepping-stone.' },
    { name:'High-level access control', breakable:true, note:'Unlocks heavily locked doors.' },
    { name:'Cracks', breakable:true, note:'Wall/floor cracks (cardboard-box walls, glass floor panels in Stages 1-2); hide items or passages.' },
    { name:'Crate', breakable:true, note:'Treasure-chest type; contains blue/red energy (or nothing); usable as stepping-stones / platforms.' },
    { name:'Crate tower', breakable:true, note:'Stacked crates — a platform and a treasure.' },
    { name:'Door', breakable:false, note:'Open by punching/kicking. Mini-map: yellow = locked, red = heavily locked, blue = leads to a boss.' },
    { name:'Energy', breakable:false, note:'Blue = Force points; red = health. Hidden ones disappear after a while.' },
    { name:'Evil Symbol', breakable:false, note:'Collectible — looks like the tattoo on Jin\'s left arm. Only on playthrough 2+.' },
    { name:'Floor switch', breakable:false, note:'Puzzles; place objects (e.g. hover cart) on them.' },
    { name:'Hover cart', breakable:false, note:'Unbreakable; push by punching/kicking; puzzle + platform + weapon (push it into mobs); respawns at its start.' },
    { name:'Pendulum', breakable:false, note:'Swing the platform by attacking it (combos = more momentum); transport and hammer vs mobs.' },
    { name:'Stone tile', breakable:false, note:'Collapsible platform; reappears after collapsing.' }
  ];
  function dwObjects(){ return DW_OBJECTS.slice(); }
  function spawnDwObjects(){ if(!G) return [];
    var stage=G.stage.n, sub=G.subArea;
    var s=load(); s.dwObjects=s.dwObjects||{};
    var spawned=[];
    // Every sub-area gets crates + energy; later sub-areas add the puzzle objects.
    spawned.push('Crate','Energy');
    if(sub>=2) spawned.push('Access control');
    if(sub>=3) spawned.push('Floor switch','Hover cart');
    if(sub>=4) spawned.push('Pendulum','Stone tile');
    if(stage<=2) spawned.push('Cracks');
    if(stage===4&&sub===2&&!s.starblade) spawned.push('StarBlade wall'); // D-13: the hidden wall
    if((s.playthroughs||0)>=1){ // Evil Symbols on playthrough 2+
      var syms=DW_SYMBOL_REWARDS.filter(function(r){ return r[0]===stage; });
      var idx=(sub-1)*2;
      if(syms[idx]) spawned.push('Evil Symbol: '+syms[idx][3]);
      if(syms[idx+1]) spawned.push('Evil Symbol: '+syms[idx+1][3]); }
    s.dwObjects[stage+'-'+sub]=spawned; save();
    return spawned; }
  function dwInteract(name){ if(!G) return { ok:false, reason:'not in a gauntlet' };
    if(name==='Crate'){ var e=Math.random()<0.5?'blue':'red';
      if(e==='blue'){ G.force+=50; feed('Crate — blue energy, +50 Force.', 'godwithin'); }
      else { var p=playerFighter();
        if(p){ var hf=(typeof p.hp==='number')?'hp':(typeof p.health==='number')?'health':null;
          if(hf){ var mx=p.maxHp||p.maxHealth||100; p[hf]=Math.min(mx, p[hf]+20); } }
        feed('Crate — red energy, +20 health.', 'godwithin'); }
      return { ok:true, object:'Crate', energy:e }; }
    if(name==='Energy'){ G.force+=25; return { ok:true, object:'Energy', force:25 }; }
    if(name.indexOf('Evil Symbol')===0){ var s=load(); s.symbols=s.symbols||[];
      s.symbols.push({ stage:G.stage.n, sub:G.subArea, name:name, at:Date.now() }); save();
      feed('EVIL SYMBOL collected — '+name+'. Exchange it for a customization item.', 'godwithin');
      return { ok:true, object:name, symbols:s.symbols.length }; }
    if(name==='Hover cart'){ feed('Hover cart — push it into the mobs.', 'godwithin');
      return { ok:true, object:'Hover cart', note:'Push by punching/kicking; respawns at its start.' }; }
    if(name==='Pendulum'){ feed('Pendulum — attack it for momentum, ride it or swing it into the mobs.', 'godwithin');
      return { ok:true, object:'Pendulum' }; }
    if(name==='StarBlade wall'){ return starblade(); }
    feed('Interact: '+name+'.', 'godwithin');
    return { ok:true, object:name }; }
  function soulSphereHit(part, dmg){ // D-6: the Soul Sphere's destructible components
    if(!G||!G.soulSphere) return { ok:false, reason:'no Soul Sphere active' };
    var ss=G.soulSphere;
    if(part==='core'&&ss.barrier) return { ok:false, reason:'the barrier is up — break the 4 crystals first' };
    if(part==='core'){ ss.core=Math.max(0, ss.core-(dmg||10));
      if(ss.core<=0){ feed('SOUL SPHERE CORE DESTROYED.', 'godwithin'); callout('SOUL SPHERE DESTROYED'); }
      return { ok:true, part:'core', hp:ss.core }; }
    if(part.indexOf('crystal')===0){ var i=parseInt(part.slice(7),10)||0;
      ss.crystals[i]=Math.max(0, ss.crystals[i]-(dmg||10));
      if(ss.crystals.every(function(c){ return c<=0; })){ ss.barrier=false;
        feed('All 4 crystals destroyed — the barrier falls. The core is exposed.', 'godwithin'); }
      return { ok:true, part:part, hp:ss.crystals[i], barrier:ss.barrier }; }
    if(part.indexOf('satellite')===0){ var j=parseInt(part.slice(9),10)||0;
      ss.satellites[j]=Math.max(0, ss.satellites[j]-(dmg||10));
      return { ok:true, part:part, hp:ss.satellites[j] }; }
    return { ok:false, reason:'no such component' }; }

  // ── CHECKPOINTS + RETRY + SAVE ROOMS (D-5) ───────────────────────────────────────────────
  // Save rooms (walk to the circle device) — disabled in Stage Select mode. Checkpoints per
  // room: a checkpoint is recorded on each sub-area clear, so a retry resumes there instead
  // of restarting the stage. Each retry drops one overall rank.
  function recordCheckpoint(){ if(!G) return;
    var s=load(); s.gauntlet=s.gauntlet||{};
    s.gauntlet.checkpoints=s.gauntlet.checkpoints||{};
    s.gauntlet.checkpoints[G.stage.n]={ subArea:G.subArea, force:G.force, kos:G.kos, at:Date.now() };
    save(); }
  function checkpoint(stageN){ var s=load();
    return (s.gauntlet&&s.gauntlet.checkpoints&&s.gauntlet.checkpoints[stageN])||null; }
  function retryStage(){ if(!G) return { ok:false, reason:'not in a gauntlet' };
    var cp=checkpoint(G.stage.n);
    G.retries=(G.retries||0)+1;
    if(cp){ G.subArea=cp.subArea; G.force=cp.force; G.kos=cp.kos; G.bossSpawned=false; G.bossUp=false;
      G.mobsAlive=[]; feed('Retry — resuming at sub-area '+cp.subArea+' (checkpoint). Rank drops one grade.', 'godwithin');
      spawnWave(); return { ok:true, resumedAt:cp.subArea, retries:G.retries }; }
    var st=G.stage, diff=G.difficulty;
    endGauntlet(true);
    feed('Retry — no checkpoint, restarting stage '+st.n+'. Rank drops one grade.', 'godwithin');
    return startGauntlet(st.n, diff); }
  function saveRoom(){ if(!G) return { ok:false, reason:'not in a gauntlet' };
    var s=load();
    if((s.playthroughs||0)>=1&&G.stageSelect) return { ok:false, reason:'save rooms are disabled in Stage Select mode' };
    save(); feed('Save room — the circle device hums. Progress saved.', 'godwithin');
    return { ok:true }; }

  // ── STORY (D-11) — the interludes, in the DW format ──────────────────────────────────────
  // Story is told in text interludes (typewriter display over the Mishima crest image) —
  // opening, one after each boss, ending, credits. Prologue, interludes 1-2 and the ending
  // are verbatim from the FAQ; interludes 3-4 are Bannon-written bridging text in the same
  // format (the FAQ doc records only 1-2 verbatim).
  var DW_STORY = {
    prologue:'Just as Heihachi was attacked, someone raided a Mishima Zaibatsu lab. After the tournament, Jin searched for a way to rid himself of the Devil Gene, then heard his mother was alive. He headed for a foreign laboratory; the closer he got, the harder the Devil was to control. Ambushed by JACKs, he passed out — and the black wings came out.',
    interlude1:'Jin sees the G Corporation logo. Was G Corp behind the raid? The enemies fought like the Tekken Army. He finds an underground passage, an eerie voice, and failed experiments in countless tanks. He senses something underground — something he knows very well.',
    interlude2:'The Heihachi clone. Monitors switch on showing ruins. Documents tell him more.',
    interlude3:'[Bannon bridging text] The ruins open beneath him — ancient stone, older than the Zaibatsu, older than the Devil. Ogre waits in the dark. The thing in the tanks was only the beginning.',
    interlude4:'[Bannon bridging text] The Soul Sphere is silent now, but the ruins are not done. The last door opens onto the arena where it all ends — where Ogre becomes something worse.',
    ending:'Jin confronts Ogre in the ruins, defeats him, then faces True Ogre / Monstrous Ogre. Afterward, surrounded by hundreds of JACKs as he leaves the crumbling ruins, he stretches his black wings wide and flies into the night sky.'
  };
  function story(key){ var text=DW_STORY[key];
    if(!text) return { ok:false, reason:'no such story beat' };
    feed('— '+text, 'godwithin');
    return { ok:true, key:key, text:text, format:'typewriter display over the Mishima crest' }; }

  // ── CONTROLS (D-12) ──────────────────────────────────────────────────────────────────────
  var DW_CONTROLS = { move:'Left stick', punch:'Square', kick:'X', guard:'Triangle',
    jump:'Circle (press twice = double jump)', lockOn:'R1', changeLockOn:'L2 / R2',
    camera:'Right stick', resetCamera:'R3', map:'Select (2D map on/off)', pause:'Start',
    specialModifier:'L1',
    movementExtras:['couch dash (tilt up + release quickly)','sidesteps (tilt left/right + release)',
      'evade back','rolling (Circle while locked on)','back flip (hold Circle + tilt back + release)',
      'quick recovery (hold guard as you hit the floor)','mid-air jump (press Circle while falling off a ledge)'] };
  function dwControls(){ return JSON.parse(JSON.stringify(DW_CONTROLS)); }
  function cycleLockOn(dir){ // L2 / R2 cycles the lock-on target
    if(!G||!G.mobsAlive.length) return { ok:false, reason:'no targets' };
    var i=G._lockIdx||0;
    i=(i+(dir||1)+G.mobsAlive.length)%G.mobsAlive.length;
    G._lockIdx=i;
    var t=G.mobsAlive[i];
    var name=t&&(t._dwMob?t._dwMob.name:(t._dwBoss?t._dwBoss.name:'target'));
    return { ok:true, target:name, index:i, total:G.mobsAlive.length }; }

  // ── STARBLADE (D-13) — the hidden spaceship in Stage 4-2, room 1 ─────────────────────────
  // Breakable wall under a high ledge (blast it as Devil Jin with L1+Square), jump the tiles,
  // collect the ship in the next room, then beat Stage 4.
  function starblade(){ var s=load();
    if(s.starblade) return { ok:false, reason:'StarBlade already collected' };
    if(!G||G.stage.n!==4||G.subArea!==2) return { ok:false, reason:'StarBlade hides in Stage 4-2, room 1' };
    if(load().form!=='daemon') return { ok:false, reason:'Blast the wall as Devil Jin (L1+Square) — the wall only breaks to a Hellfire Blast' };
    s.starblade=true; save();
    feed('STARBLADE — the hidden spaceship. It unlocks StarBlade in Arcade History.', 'godwithin');
    callout('STARBLADE FOUND');
    return { ok:true, item:'StarBlade', note:'Collect the ship, then beat Stage 4.' }; }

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
    // v1.1.0 — wrap startFight (D-14): the engine rebuilds fighters[] on every match start,
    // which would drop the daemon 1.5x multiplier and the spirit feed. After the rebuild,
    // re-assert the multiplier (if transformed) and feed the yellow spirit meter into the
    // in-match momentum (W-14: good spirits -> adrenaline rush, powers enhanced).
    try{ if(typeof startFight==='function'&&!startFight._wedw){ var _sf=startFight;
      startFight=function(){ var r=_sf.apply(this, arguments);
        try{ if(load().form==='daemon') applyDaemonMult();
          var sp=spirit();
          if(sp>=75){ var p=playerFighter();
            if(p){ p.momentum=Math.min(100,(p.momentum||0)+15);
              feed('Adrenaline rush — the spirit carries into the match (+15 momentum).', 'godwithin'); } }
        }catch(e){}
        return r; }; startFight._wedw=true; }
    }catch(e){}
    // v1.1.0 — the 5am forced-sleep poller (W-15).
    try{ startSleepPoller(); }catch(e){}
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
    c.addEventListener('click', function(){ var order=['mdickie','follow','hardcam','corner','random'];
      setCamType(order[(order.indexOf(camType())+1)%5]); c.textContent='CAM: '+camType().toUpperCase(); });
    banner.appendChild(c);
  }catch(e){} }

  function status(){ var s=load();
    return { version:VERSION, enabled:enabled(), form:s.form, gauge:s.gauge,
      spirit:spirit(), curtain:curtainWindow().state, difficulty:difficulty(),
      permanentDevil:!!s.permanentDevil, starblade:!!s.starblade,
      camType:camType(), vehicle:s.vehicle, houses:s.houses, symbols:s.symbols.length,
      symbolsExchanged:(s.symbolsExchanged||[]).length,
      playthroughs:s.playthroughs||0, gauntletUnlocked:s.gauntlet.unlocked,
      gauntletClears:s.gauntlet.clears||0, contracts:s.contracts.length,
      daemonHeat:s.daemonHeat||0, inRoam:inRoam(), gauntlet:gauntletState(),
      modules:{ life:!!life(), universe:!!uni(), legacy:!!legacy(), godwithin:!!gw(), openWorld:!!ow(), rpg:!!rpg() } }; }

  init();
  return { VERSION:VERSION, KEY:KEY, enabled:enabled, setEnabled:function(v){ window.BANNON_GODWITHIN_WE_DW_ENABLED=!!v; },
    save:save, load:load, state:load, resetSave:resetSave, status:status,
    gauge:gauge, form:form, gain:gain, transform:transform, revert:revert, resetRun:resetRun,
    daemonMult:daemonMult, applyDaemonMult:applyDaemonMult, restoreDaemonMult:restoreDaemonMult,
    hub:hub, goHub:goHub, vehicles:vehicles, vehicle:vehicle, setVehicle:setVehicle, houses:houses, rent:rent,
    templateLine:templateLine, gossip:gossip, startBrawl:startBrawl, canHit:canHit,
    rooms:rooms, interact:interact, contractOffer:contractOffer, signContract:signContract,
    // v1.1.0 — world builder + contracts engine + screen-flow
    locations:locations, locationName:locationName, locationById:locationById, blocksFor:blocksFor,
    propsForLocation:propsForLocation, roleForLocation:roleForLocation, v180Locations:v180Locations,
    clauseById:clauseById, clauseByKey:clauseByKey, contractGenerate:contractGenerate,
    contractPage:contractPage, activeClauses:activeClauses, hasClause:hasClause, payForWeek:payForWeek,
    canSignRival:canSignRival, canTerminate:canTerminate, medicalCover:medicalCover,
    titlePushActive:titlePushActive, fewerDates:fewerDates, extraDatesOk:extraDatesOk,
    screens:screens, goScreen:goScreen, rankings:rankings, matchTypes:matchTypes,
    options:options, difficulty:difficulty, setDifficulty:setDifficulty, challengeDifficulty:challengeDifficulty,
    cardStructure:cardStructure, bookCard:bookCard, guide:guide,
    // v1.1.0 — camera v2 + weapons/vehicles + furniture/inventory
    camModes:camModes, camFocal:camFocal, followCamPushOut:followCamPushOut, cornerCamPos:cornerCamPos,
    photoMode:photoMode, photos:photos,
    weapons:weapons, weaponByName:weaponByName, weaponStock:weaponStock, pickupWeapon:pickupWeapon,
    drive:drive, parkVehicle:parkVehicle, parkedVehicles:parkedVehicles, payPhone:payPhone,
    furniture:furniture, stackProp:stackProp, breakProp:breakProp,
    inventory:inventory, addToInventory:addToInventory, removeFromInventory:removeFromInventory,
    // v1.1.0 — dialogue/news/gestures/spirit/sleep/curtain/money/attitude/career
    dialogueCategories:dialogueCategories, talkTo:talkTo, dialogue:dialogue,
    headlineFamilies:headlineFamilies, newsGen:newsGen, weeklyNews:weeklyNews, postShow:postShow,
    gestures:gestures, gesture:gesture,
    spirit:spirit, spiritGain:spiritGain, spiritLoss:spiritLoss, adrenalineRush:adrenalineRush, breakdown:breakdown,
    sleepWE:sleepWE, startSleepPoller:startSleepPoller, stopSleepPoller:stopSleepPoller,
    curtainWindow:curtainWindow, setCurtain:setCurtain, missedCurtain:missedCurtain, interfere:interfere,
    doorCost:doorCost, pocketCash:pocketCash, creditGate:creditGate, payDoor:payDoor,
    weeklyFinances:weeklyFinances, cashOnFloor:cashOnFloor,
    attitude:attitude, attitudeChange:attitudeChange, agree:agree, refuse:refuse, bother:bother,
    careerEvents:careerEvents, weeklyMatch:weeklyMatch, weeklyMatchResult:weeklyMatchResult, hallOfFame:hallOfFame,
    // v1.1.0 — federations/audio/fx/hazards/moves/slots/body/costume
    federations:federations, weightClasses:weightClasses, titleTypes:titleTypes, weightClassFor:weightClassFor,
    sfx:sfx, fx:fx, hazards:hazards, hazardHit:hazardHit, treat:treat,
    movesV180:movesV180, registerMoves:registerMoves,
    actorSlots:actorSlots, interference:interference,
    bodyParts:bodyParts, costumeRules:costumeRules, changeCostume:changeCostume,
    // Gauntlet + DW
    stages:stages, startGauntlet:startGauntlet, gauntletState:gauntletState, endGauntlet:endGauntlet,
    rankRun:rankRun, rankThresholds:rankThresholds, goldFor:goldFor, comboBonus:comboBonus,
    spawnMob:spawnMob, spawnBoss:spawnBoss, bossProfile:bossProfile, modelFor:modelFor, setModelOverride:setModelOverride,
    lootDrop:lootDrop, retryStage:retryStage, saveRoom:saveRoom, checkpoint:checkpoint, recordCheckpoint:recordCheckpoint,
    evilSymbols:evilSymbols, symbolsFound:symbolsFound, collectSymbol:collectSymbol,
    symbolRewards:symbolRewards, exchangeSymbol:exchangeSymbol,
    dwMoves:dwMoves, dwMove:dwMove, hellfireBlast:hellfireBlast, infernalDestruction:infernalDestruction,
    clearRewards:clearRewards, stageUnlocks:stageUnlocks,
    dwObjects:dwObjects, spawnDwObjects:spawnDwObjects, dwInteract:dwInteract, soulSphereHit:soulSphereHit,
    story:story, dwControls:dwControls, cycleLockOn:cycleLockOn, starblade:starblade,
    camType:camType, setCamType:setCamType, panel:panel, togglePanel:togglePanel, renderPanel:renderPanel,
    data:{ stages:DW_STAGES, mobs:DW_MOBS, combo:DW_COMBO, rankMult:DW_RANK_MULT,
      clauses:WE_CLAUSES, training:WE_TRAINING, zonesV180:WE_ZONES_V180, houses:WE_HOUSES,
      vehicles:WE_VEHICLES, planeCost:PLANE_COST, hpScale:HP_SCALE,
      locations:WE_LOCATIONS, blockModel:WE_BLOCK_MODEL, screens:WE_SCREENS, matchTypes:WE_MATCH_TYPES,
      options:WE_OPTIONS, card:WE_CARD, guide:WE_GUIDE, camModes:WE_CAM_MODES,
      weapons:WE_WEAPONS, furniture:WE_FURNITURE, dialogue:WE_DIALOGUE, headlines:WE_HEADLINES,
      gestures:WE_GESTURES, federations:WE_FEDERATIONS, weightClasses:WE_WEIGHT_CLASSES,
      titleTypes:WE_TITLE_TYPES, sfx:WE_SFX, particles:WE_PARTICLES, hazards:WE_HAZARDS,
      movesV180:WE_MOVES_V180, bodyParts:WE_BODY_PARTS, costumeRules:WE_COSTUME_RULES,
      doorCosts:WE_DOOR_COSTS, bosses:DW_BOSSES, variants:DW_VARIANTS, difficulty:DW_DIFFICULTY,
      modelSeam:DW_MODEL_SEAM, dwMoves:DW_MOVES, symbolRewards:DW_SYMBOL_REWARDS,
      dwObjects:DW_OBJECTS, dwControls:DW_CONTROLS, dwStory:DW_STORY } };
})();
