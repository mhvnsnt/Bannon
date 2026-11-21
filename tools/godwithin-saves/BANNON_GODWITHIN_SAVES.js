// ============================================================================================
// BANNON_GODWITHIN_SAVES — God Within: per-character multi-slot saves + per-person storylines.
// ORIGINAL Bannon implementation. The save model is modelled on Skyrim/Bethesda saves
// (UESP Skyrim Mod: Save File Format + QUST/PACK/CELL/WRLD/NPC_ record docs + xEdit
// wbDefinitionsTES5.pas, all studied as format references — no Bethesda code is copied,
// and no Bethesda game files ship here). Full mapping: docs/GOD_WITHIN_SAVE_FORMAT.md.
//
// What this brick does:
//   - EXTENDS the PR #186 persistence (bannon_godwithin_v1, one global save) into the
//     Skyrim model: ONE SAVE FILE PER CHARACTER PER SLOT. Each roster/created person gets
//     their own God Within storyline, progression, and save files — the v1 key is
//     MIGRATED into the new system (imported into the active character's slot 0), never
//     deleted, never re-read as a second system.
//   - Each save is a full game snapshot: header (character/level/location/date/playtime,
//     like the .ess header), plugin list (which bricks were loaded), global state, quest
//     state (Skyrim QUST stages/objectives/aliases), world state (NPC positions/schedules,
//     relationships, visited places), and the change table (verbatim snapshots of the
//     module keys, the .ess changeForms equivalent — this is what a load restores).
//   - Storyline engine: QUST-modelled quests — stages (INDX), objectives (QOBJ),
//     aliases (ALST/ALLS), stage-entry gates (CTDA conditions), branching choices,
//     journal log. Seeded with five main storylines (assets/data/godwithin/storylines.json):
//     Marquis (default lead) + the four Numbered characters. Any roster member can own a
//     storyline — the engine is character-agnostic; the full-roster content is a follow-up.
//
// Slots: 10 manual slots per character (0-9) + 'auto' (autosave) + 'quick' (quicksave).
// Keys: bannon_godwithin_v2:index (the save list, like Skyrim's load menu grouped by
// character) + bannon_godwithin_v2:<charId>:slot<N> (one save file per slot).
// Kill switch: window.BANNON_GODWITHIN_SAVES_ENABLED = false (brick loads but stays inert).
// ============================================================================================
window.BANNON_GODWITHIN_SAVES = (function(){
  'use strict';
  var VERSION = '1.0.0';
  var MAGIC = 'BANNON_GODWITHIN_SAVE';
  var FORMAT = 2;
  var INDEX_KEY = 'bannon_godwithin_v2:index';
  var LEGACY_KEY = 'bannon_godwithin_v1'; // PR #186 single global save — migrated, not duplicated
  var MIGRATED_KEY = 'bannon_godwithin_v2:migrated';
  var MAX_SLOTS = 10;
  // Module keys snapshotted verbatim into every save (the changeForms equivalent).
  var MODULE_KEYS = ['bannon_universe_v1', 'bannon_life_v1', 'bannon_story_v1',
    'bannon_stats_v1', 'bannon_godwithin_v1'];
  function enabled(){ return window.BANNON_GODWITHIN_SAVES_ENABLED !== false; }

  // ── helpers: never throw, never assume a module exists ──────────────────────────────────────
  function life(){ try{ return window.BANNON_LIFE || null; }catch(e){ return null; } }
  function uni(){ try{ return window.BANNON_UNIVERSE || null; }catch(e){ return null; } }
  function legacy(){ try{ return window.BANNON_LEGACY || null; }catch(e){ return null; } }
  function gw(){ try{ return window.BANNON_GODWITHIN || null; }catch(e){ return null; } }
  function wedw(){ try{ return window.BANNON_GODWITHIN_WE_DW || null; }catch(e){ return null; } }
  function rpg(){ try{ return window.BANNON_RPG || null; }catch(e){ return null; } }
  function story(){ try{ return window.BANNON_STORY || null; }catch(e){ return null; } }
  function dialogue(){ try{ return window.BANNON_DIALOGUE || null; }catch(e){ return null; } }
  function lsGet(k){ try{ return window.localStorage ? window.localStorage.getItem(k) : null; }catch(e){ return null; } }
  function lsSet(k, v){ try{ if(window.localStorage) window.localStorage.setItem(k, v); return true; }catch(e){ return false; } }
  function lsRemove(k){ try{ if(window.localStorage) window.localStorage.removeItem(k); }catch(e){} }
  function feed(msg, type){ try{ if(window.addEvent) window.addEvent(msg, type || 'godwithin'); }catch(e){} }
  function clamp(v, a, b){ return Math.max(a, Math.min(b, v)); }
  function clone(o){ return JSON.parse(JSON.stringify(o)); }
  // FNV-1a 32-bit — the save checksum. Skyrim's .ess has no checksum; Bannon's saves live in
  // localStorage where anything can edit them, so a load refuses a doc whose checksum fails.
  function checksum(str){ var h=0x811c9dc5; for(var i=0;i<str.length;i++){ h^=str.charCodeAt(i); h=Math.imul(h, 0x01000193)>>>0; } return ('0000000'+h.toString(16)).slice(-8); }

  // ── CHARACTER IDENTITY ──────────────────────────────────────────────────────────────────────
  // Roster ids (roster.json) for the seeded characters; anything else slugifies from the name
  // (so any roster member or created character works — the engine is character-agnostic).
  var KNOWN_IDS = {
    'marquis':'marquis', 'bannon':'marquis',
    'perk spangled':'perk_spangled', 'stone core':'stone_core',
    'o. godd damme':'o_godd_damme', 'o godd damme':'o_godd_damme',
    'wildebeest':'wildebeest'
  };
  var KNOWN_NAMES = {
    'marquis':'Marquis', 'perk_spangled':'Perk Spangled', 'stone_core':'Stone Core',
    'o_godd_damme':'O. Godd Damme', 'wildebeest':'Wildebeest'
  };
  function slugify(name){ return String(name||'').toLowerCase().replace(/[^a-z0-9]+/g,'_').replace(/^_+|_+$/g,'') || 'unknown'; }
  function resolveCharId(nameOrId){
    if(!nameOrId) return null;
    var s=String(nameOrId).trim();
    if(KNOWN_IDS[s.toLowerCase()]) return KNOWN_IDS[s.toLowerCase()];
    if(KNOWN_NAMES[s]) return s; // already an id
    return slugify(s);
  }
  function charName(id){ return KNOWN_NAMES[id] || String(id||'').replace(/_/g,' ').replace(/\b\w/g, function(c){ return c.toUpperCase(); }); }
  // Who is playing right now? LIFE owns the answer (me), then CAREER_ME, then the player body.
  function currentPlayerName(){
    try{ var L=life(); if(L && L.get){ var g=L.get(); if(g && g.me) return g.me; } }catch(e){}
    try{ if(window.CAREER_ME) return window.CAREER_ME; }catch(e){}
    try{ var fs=window.fighters||[]; for(var i=0;i<fs.length;i++){ if(fs[i] && fs[i].isPlayer) return (fs[i].opts&&fs[i].opts.name)||fs[i].name||'BANNON'; } }catch(e){}
    return 'BANNON';
  }
  var _activeChar = null; // explicit override (the roster-select lane drives this)
  var _sessionStart = Date.now();
  var _basePlaytimeMin = 0; // minutes already banked on the loaded slot
  function activeChar(){ return _activeChar || resolveCharId(currentPlayerName()); }
  function setActiveChar(nameOrId, opts){
    var id=resolveCharId(nameOrId); if(!id) return null;
    opts=opts||{};
    // Switching characters autosaves the one you're leaving (Skyrim behaviour when you
    // quit to the menu: the game saves where you are before the next character loads).
    if(_activeChar && _activeChar!==id && opts.autosave!==false){ try{ autosave(_activeChar); }catch(e){} }
    _activeChar=id; _sessionStart=Date.now(); _basePlaytimeMin=0;
    return id;
  }
  function playtimeMin(){ return _basePlaytimeMin + Math.floor((Date.now()-_sessionStart)/60000); }

  // ── INDEX (the save list — Skyrim's load menu, grouped by character) ───────────────────────
  function freshIndex(){ return { v:2, saveCounter:0, chars:{}, lastActive:null }; }
  function loadIndex(){
    try{ var raw=lsGet(INDEX_KEY); if(raw){ var p=JSON.parse(raw); if(p && p.v===2 && p.chars) return p; } }catch(e){}
    return freshIndex();
  }
  function saveIndex(idx){ lsSet(INDEX_KEY, JSON.stringify(idx||loadIndex())); return idx; }
  function slotKey(charId, slot){ return 'bannon_godwithin_v2:'+charId+':slot'+slot; }
  function validSlot(slot){
    if(slot==='auto' || slot==='quick') return slot;
    var n=parseInt(slot, 10);
    if(isNaN(n) || n<0 || n>=MAX_SLOTS) return null;
    return String(n);
  }
  function slotMeta(doc){
    var h=doc.header||{};
    return { slot:doc.slot, saveNumber:h.saveNumber, charId:h.charId, charName:h.charName,
      level:h.level, location:h.locationName||h.location, gameDate:h.gameDate,
      playtimeMin:h.playtimeMin, filetime:h.filetime, storyline:storylineSummary(doc),
      size:doc._size||0 };
  }

  // ── STORYLINE DEFS (compact inline copy; canonical file: assets/data/godwithin/storylines.json)
  // The harness asserts this copy agrees with the JSON file on quest ids + stage indexes.
  // Full journal text lives in the JSON; the inline copy carries stage indexes, objectives,
  // gates, choices and completion flags — enough for the engine to run with zero fetch.
  var QUEST_DEFS = [
    { id:'mq_marquis_limbo', charId:'marquis', title:'Life in Limbo', type:'main',
      aliases:{ QuestGiver:'Marquis', Location:'ARENA', Rival:'Onyx' },
      stages:[
        { index:10, objectives:[{ id:'reach_arena', text:'Reach the arena', target:'ARENA' }] },
        { index:20, objectives:[{ id:'talk_crew', text:'Talk to three people in the world', count:3 }, { id:'ally_one', text:'Win one ally to your side' }] },
        { index:30, gates:[{ type:'wins', min:1 }], objectives:[{ id:'first_win', text:'Win your first match' }] },
        { index:40, objectives:[{ id:'choose_path', text:'Choose what Marquis becomes' }],
          choices:[{ id:'claim', text:'Claim the throne', nextStage:50 }, { id:'burn', text:'Burn it all down', nextStage:50 }, { id:'reject', text:'Reject the premise of the game', nextStage:50 }] },
        { index:50, gates:[{ type:'quest', questId:'mq_marquis_limbo', minStage:40 }], objectives:[{ id:'the_drop', text:'Follow Onyx down — survive the drop to the ring' }] },
        { index:60, completesQuest:true, objectives:[{ id:'beat_onyx', text:'Break the board — defeat Onyx, the Denial Grappler' }] }
      ] },
    { id:'mq_spangled_trial', charId:'perk_spangled', title:"The Olympian's Trial", type:'main',
      aliases:{ QuestGiver:'Perk Spangled', Location:'ARENA', Rival:'Marquis' },
      stages:[
        { index:10, gates:[{ type:'stat', stat:'technique', min:60 }], objectives:[{ id:'train_technique', text:'Train technique until it is undeniable', target:'GYM' }] },
        { index:20, objectives:[{ id:'trial_bouts', text:'Defend the gate — win three trial bouts', count:3 }] },
        { index:30, objectives:[{ id:'choose_path', text:"Choose the trial's path" }],
          choices:[{ id:'purity', text:'Purity — win clean, pure wrestling', nextStage:40 }, { id:'corruption', text:'Corruption — break him down by any means', nextStage:40 }] },
        { index:40, objectives:[{ id:'final_trial', text:'Pass the final trial — defeat the challenger' }] },
        { index:50, completesQuest:true, objectives:[{ id:'gold_standard', text:"The Olympian's trial is complete" }] }
      ] },
    { id:'mq_stonecore_break', charId:'stone_core', title:'Break the System', type:'main',
      aliases:{ QuestGiver:'Stone Core', Location:'OFFICE', Rival:'The Front Office' },
      stages:[
        { index:10, objectives:[{ id:'scripted_loss', text:'Win the match you were scripted to lose' }] },
        { index:20, objectives:[{ id:'survive_pushback', text:"Survive the office's pushback — win two stacked bouts", count:2 }] },
        { index:30, objectives:[{ id:'walk_beside', text:'Earn the one who walks beside you — defeat your rival, then stand with them' }] },
        { index:40, completesQuest:true, objectives:[{ id:'break_system', text:'Break the system' }] }
      ] },
    { id:'mq_damme_show', charId:'o_godd_damme', title:'The Whole Show', type:'main',
      aliases:{ QuestGiver:'O. Godd Damme', Location:'CITY', Rival:'Whoever Is Chasing' },
      stages:[
        { index:10, objectives:[{ id:'roam_three', text:'Show up in three places you were never booked', count:3 }] },
        { index:20, gates:[{ type:'stat', stat:'speed', min:60 }], objectives:[{ id:'catch_him', text:'Win the catch-him bout — pin the man who never stays still' }] },
        { index:30, objectives:[{ id:'side_bouts', text:'Fight three unscheduled side bouts', count:3 }] },
        { index:40, completesQuest:true, objectives:[{ id:'whole_show', text:'Be the Whole Show' }] }
      ] },
    { id:'mq_wildebeest_mirror', charId:'wildebeest', title:'The Mirror', type:'main',
      aliases:{ QuestGiver:'Wildebeest', Location:'ARENA', Rival:'Marquis' },
      stages:[
        { index:10, objectives:[{ id:'charge_three', text:'Charge through three opponents', count:3 }] },
        { index:20, gates:[{ type:'stat', stat:'strength', min:60 }], objectives:[{ id:'hold_wall', text:'Hold the wall — win two bouts as the wall', count:2 }] },
        { index:30, objectives:[{ id:'survive', text:'Last the full survival bout — do not fall' }] },
        { index:40, objectives:[{ id:'mirror_match', text:'Face the mirror — Marquis, Life Path 3' }] },
        { index:50, completesQuest:true, objectives:[{ id:'beast_mode', text:'Unleash Beast Mode and end it' }] }
      ] }
  ];
  var _questDefs = {}; // id -> def (seeded + registered)
  QUEST_DEFS.forEach(function(d){ _questDefs[d.id]=d; });
  function questDef(id){ return _questDefs[id] || null; }
  function registerQuest(def){
    if(!def || !def.id || !Array.isArray(def.stages) || !def.stages.length) return { ok:false, reason:'bad quest def' };
    _questDefs[def.id]=def; return { ok:true, id:def.id };
  }
  function questsFor(charId){
    var out=[]; Object.keys(_questDefs).forEach(function(id){ if(_questDefs[id].charId===charId) out.push(_questDefs[id]); });
    return out;
  }
  // The full journal text lives in storylines.json; fetch it when the browser can, so the
  // panel shows the real book lines. The engine never waits on it — defs above are enough.
  var _storyText = null; // questId -> stage index -> { log, logSource }
  function loadStoryText(){
    if(_storyText || typeof fetch!=='function') return;
    try{ fetch('assets/data/godwithin/storylines.json').then(function(r){ return r.json(); }).then(function(j){
      var m={}; (j.quests||[]).forEach(function(q){ m[q.id]={}; (q.stages||[]).forEach(function(s){ m[q.id][s.index]={ log:s.log, logSource:s.logSource||null }; }); });
      _storyText=m;
    }).catch(function(){}); }catch(e){}
  }

  // ── QUEST STATE (Skyrim QUST in Bannon form) ────────────────────────────────────────────────
  // Stored per character, inside the save doc's quests section AND in the live session state
  // (so quests progress between saves). Live state lives in _liveQuests; a save snapshots it.
  var _liveQuests = {}; // charId -> { questId -> quest state }
  function freshQuestState(def){ return { questId:def.id, charId:def.charId, stage:def.stages[0].index,
    stagesDone:[], objectivesDone:[], objectiveCounts:{}, choices:[], log:[], aliases:clone(def.aliases||{}),
    flags:{}, status:'active', startedAt:Date.now() }; }
  function liveQuest(charId, questId){ return (_liveQuests[charId]||{})[questId] || null; }
  function stageDef(def, index){ for(var i=0;i<def.stages.length;i++){ if(def.stages[i].index===index) return def.stages[i]; } return null; }
  function nextStageIndex(def, index){ var nxt=null; def.stages.forEach(function(s){ if(s.index>index && (nxt===null||s.index<nxt)) nxt=s.index; }); return nxt; }

  // Gates (Skyrim CTDA conditions on a stage). A gate whose data source is absent is treated
  // as MET with skipped:true — a gate you cannot check cannot block you (the full check runs
  // in the live game where every module exists; a missing module must never soft-lock a quest).
  function winsOf(name){
    try{ var U=uni(); var u=U&&U.get&&U.get(); var f=u&&u.fighters&&u.fighters[name];
      if(f && f.wins!=null) return f.wins; }catch(e){}
    return null;
  }
  function statOf(name, stat){
    try{ var U=uni(); var u=U&&U.get&&U.get(); var f=u&&u.fighters&&u.fighters[name];
      if(f && f.stats && f.stats[stat]!=null) return f.stats[stat]; }catch(e){}
    try{ var L=legacy(); if(L && L.stats){ var s=L.stats(name); if(s && s[stat]!=null) return s[stat]; } }catch(e){}
    return null;
  }
  function levelOf(name){
    try{ var R=rpg(); if(R){ if(typeof R.level==='function'){ var lv=R.level(name); if(lv!=null) return lv; }
      if(typeof R.get==='function'){ var g=R.get(name); if(g && g.level!=null) return g.level; } } }catch(e){}
    return null;
  }
  function rivalryOf(a, b){
    try{ var U=uni(); if(U && U.rivalry){ var u=U.get&&U.get(); return U.rivalry(u, a, b); } }catch(e){}
    return null;
  }
  function checkGate(charId, gate){
    var name=charName(charId);
    if(gate.type==='stat'){ var v=statOf(name, gate.stat); if(v==null) return { met:true, skipped:true, gate:gate };
      return { met:v>=(gate.min||0), value:v, gate:gate }; }
    if(gate.type==='wins'){ var w=winsOf(name); if(w==null) return { met:true, skipped:true, gate:gate };
      return { met:w>=(gate.min||0), value:w, gate:gate }; }
    if(gate.type==='level'){ var lv=levelOf(name); if(lv==null) return { met:true, skipped:true, gate:gate };
      return { met:lv>=(gate.min||0), value:lv, gate:gate }; }
    if(gate.type==='rivalry'){ var h=rivalryOf(name, gate.with); if(h==null) return { met:true, skipped:true, gate:gate };
      return { met:h>=(gate.min||0), value:h, gate:gate }; }
    if(gate.type==='quest'){ var q=liveQuest(charId, gate.questId);
      if(!q) return { met:false, reason:'quest not started', gate:gate };
      if(gate.status && q.status!==gate.status) return { met:false, reason:'quest status '+q.status, gate:gate };
      if(gate.minStage!=null && q.stage<gate.minStage) return { met:false, reason:'quest stage '+q.stage, gate:gate };
      return { met:true, gate:gate }; }
    return { met:false, reason:'unknown gate type '+gate.type, gate:gate };
  }
  function gatesMet(charId, gates){
    var res=(gates||[]).map(function(g){ return checkGate(charId, g); });
    return { met:res.every(function(r){ return r.met; }), checks:res };
  }
  function journalEntry(charId, questId, index){
    if(_storyText && _storyText[questId] && _storyText[questId][index]) return _storyText[questId][index].log;
    var def=questDef(questId); var st=def?stageDef(def, index):null;
    return st ? (st.log || (def.title+' — stage '+index)) : ('Stage '+index);
  }
  function startQuest(charId, questId){
    if(!enabled()) return { ok:false, reason:'disabled' };
    charId=resolveCharId(charId); var def=questDef(questId);
    if(!def) return { ok:false, reason:'no such quest' };
    if(def.charId && def.charId!==charId) return { ok:false, reason:'quest belongs to '+def.charId };
    _liveQuests[charId]=_liveQuests[charId]||{};
    if(_liveQuests[charId][questId]) return { ok:false, reason:'already started', state:_liveQuests[charId][questId] };
    var qs=freshQuestState(def);
    qs.log.push({ stage:qs.stage, text:journalEntry(charId, questId, qs.stage), at:Date.now() });
    _liveQuests[charId][questId]=qs;
    feed('New quest: '+def.title+' — '+qs.log[0].text, 'godwithin');
    return { ok:true, state:qs };
  }
  function questState(charId, questId){ charId=resolveCharId(charId); var q=liveQuest(charId, questId); return q?clone(q):null; }
  // A quest completes when its FINAL stage's objectives are all done — not on arrival at
  // the final stage (the finale still has to be played). Shared by advanceQuest (for a
  // final stage with no objectives) and completeObjective (the normal path).
  function finishQuest(charId, def, q){
    q.status='complete'; q.completedAt=Date.now();
    feed('Quest complete: '+def.title, 'godwithin');
    try{ var R=rpg(); if(R&&R.grantXP) R.grantXP(charName(charId), 500); }catch(e){}
  }
  function advanceQuest(charId, questId, toIndex){
    if(!enabled()) return { ok:false, reason:'disabled' };
    charId=resolveCharId(charId); var def=questDef(questId);
    var q=liveQuest(charId, questId);
    if(!def || !q) return { ok:false, reason:'quest not active' };
    if(q.status!=='active') return { ok:false, reason:'quest '+q.status };
    var target=(toIndex!=null)?toIndex:nextStageIndex(def, q.stage);
    if(target==null) return { ok:false, reason:'no next stage' };
    var sd=stageDef(def, target);
    if(!sd) return { ok:false, reason:'no such stage '+target };
    var g=gatesMet(charId, sd.gates||[]);
    if(!g.met) return { ok:false, reason:'gates not met', gates:g.checks };
    q.stagesDone.push(q.stage); q.stage=target;
    q.log.push({ stage:target, text:journalEntry(charId, questId, target), at:Date.now() });
    // A final stage with no objectives completes on arrival (nothing left to do there);
    // a final stage WITH objectives completes when they are done (see completeObjective).
    if(sd.completesQuest && !(sd.objectives||[]).length) finishQuest(charId, def, q);
    else feed(def.title+' — '+q.log[q.log.length-1].text, 'godwithin');
    return { ok:true, state:clone(q) };
  }
  function completeObjective(charId, questId, objectiveId, count){
    if(!enabled()) return { ok:false, reason:'disabled' };
    charId=resolveCharId(charId); var def=questDef(questId);
    var q=liveQuest(charId, questId);
    if(!def || !q) return { ok:false, reason:'quest not active' };
    if(q.status!=='active') return { ok:false, reason:'quest '+q.status };
    var sd=stageDef(def, q.stage); if(!sd) return { ok:false, reason:'no current stage' };
    var obj=null; (sd.objectives||[]).forEach(function(o){ if(o.id===objectiveId) obj=o; });
    if(!obj) return { ok:false, reason:'no such objective at this stage' };
    if(obj.count){ q.objectiveCounts[objectiveId]=(q.objectiveCounts[objectiveId]||0)+(count||1);
      if(q.objectiveCounts[objectiveId] < obj.count) return { ok:true, progress:q.objectiveCounts[objectiveId]+'/'+obj.count, state:clone(q) }; }
    if(q.objectivesDone.indexOf(objectiveId)<0) q.objectivesDone.push(objectiveId);
    // All objectives done: finish the quest if this is the final stage, otherwise advance
    // (unless the stage branches on a choice first — the choice drives the advance).
    var allDone=(sd.objectives||[]).every(function(o){ return q.objectivesDone.indexOf(o.id)>=0; });
    if(allDone && sd.completesQuest){ finishQuest(charId, def, q);
      return { ok:true, completed:true, state:clone(q) }; }
    if(allDone && !(sd.choices && sd.choices.length)){
      var adv=advanceQuest(charId, questId);
      return { ok:true, advanced:adv.ok, state:clone(liveQuest(charId, questId)), advance:adv };
    }
    return { ok:true, state:clone(q) };
  }
  function choose(charId, questId, choiceId){
    if(!enabled()) return { ok:false, reason:'disabled' };
    charId=resolveCharId(charId); var def=questDef(questId);
    var q=liveQuest(charId, questId);
    if(!def || !q) return { ok:false, reason:'quest not active' };
    var sd=stageDef(def, q.stage); if(!sd || !sd.choices) return { ok:false, reason:'no choice at this stage' };
    var ch=null; sd.choices.forEach(function(c){ if(c.id===choiceId) ch=c; });
    if(!ch) return { ok:false, reason:'no such choice' };
    q.choices.push({ stage:q.stage, choice:choiceId, text:ch.text, at:Date.now() });
    q.log.push({ stage:q.stage, text:'Chose: '+ch.text, at:Date.now(), choice:true });
    // Choosing completes the stage's choice objective, then advances to the branch target.
    (sd.objectives||[]).forEach(function(o){ if(q.objectivesDone.indexOf(o.id)<0) q.objectivesDone.push(o.id); });
    var adv=advanceQuest(charId, questId, ch.nextStage);
    return { ok:true, choice:ch, advance:adv, state:clone(liveQuest(charId, questId)) };
  }
  function currentObjectives(charId){
    charId=resolveCharId(charId); var out=[];
    var qs=_liveQuests[charId]||{};
    Object.keys(qs).forEach(function(qid){ var q=qs[qid]; if(q.status!=='active') return;
      var def=questDef(qid); var sd=def?stageDef(def, q.stage):null;
      (sd&&sd.objectives||[]).forEach(function(o){ out.push({ questId:qid, title:def.title, stage:q.stage,
        objective:o.id, text:o.text, done:q.objectivesDone.indexOf(o.id)>=0,
        progress:o.count?((q.objectiveCounts[o.id]||0)+'/'+o.count):null }); });
      if(sd&&sd.choices) out.push({ questId:qid, title:def.title, stage:q.stage, choice:true,
        choices:sd.choices.map(function(c){ return { id:c.id, text:c.text }; }) });
    });
    return out;
  }
  function journal(charId){
    charId=resolveCharId(charId); var out=[];
    var qs=_liveQuests[charId]||{};
    Object.keys(qs).forEach(function(qid){ var q=qs[qid]; var def=questDef(qid);
      (q.log||[]).forEach(function(e){ out.push({ questId:qid, title:def?def.title:qid, stage:e.stage, text:e.text, at:e.at, choice:!!e.choice }); }); });
    out.sort(function(a,b){ return (a.at||0)-(b.at||0); });
    return out;
  }
  function storylineProgress(charId){
    charId=resolveCharId(charId);
    var defs=questsFor(charId); if(!defs.length) return { quests:0, complete:0, percent:0 };
    var done=0; defs.forEach(function(d){ var q=liveQuest(charId, d.id); if(q && q.status==='complete') done++; });
    return { quests:defs.length, complete:done, percent:Math.round(100*done/defs.length) };
  }
  function storylineSummary(doc){
    var qs=(doc&&doc.quests)||{}; var ids=Object.keys(qs);
    if(!ids.length) return null;
    var done=ids.filter(function(id){ return qs[id].status==='complete'; }).length;
    var active=ids.filter(function(id){ return qs[id].status==='active'; });
    var cur=null;
    if(active.length){ var q=qs[active[0]]; var def=questDef(active[0]);
      cur={ questId:active[0], title:def?def.title:active[0], stage:q.stage }; }
    return { quests:ids.length, complete:done, current:cur };
  }

  // ── SNAPSHOT (building a save doc — the .ess file, in Bannon form) ──────────────────────────
  function herePlace(){ try{ var L=life(); if(L && L.here) return L.here(); }catch(e){} return null; }
  function gameDateString(){
    try{ var L=life(); var g=L&&L.get?L.get():null;
      var day=(g&&g.day!=null)?g.day:1;
      var clock=(L&&L.clock)?L.clock():'--:--';
      return 'Day '+day+' '+clock; }catch(e){ return 'Day 1'; }
  }
  function pluginsList(){
    var out=[{ name:'BANNON_GODWITHIN_SAVES', version:VERSION }];
    function probe(name, key){ try{ var m=window[key]; if(m) out.push({ name:name, version:m.VERSION||'?' }); }catch(e){} }
    probe('BANNON_GODWITHIN_WE_DW', 'BANNON_GODWITHIN_WE_DW');
    probe('BANNON_GODWITHIN', 'BANNON_GODWITHIN');
    probe('BANNON_GODWITHIN_OPEN_WORLD', 'BANNON_GODWITHIN_OPEN_WORLD');
    probe('BANNON_LIFE', 'BANNON_LIFE');
    probe('BANNON_UNIVERSE', 'BANNON_UNIVERSE');
    probe('BANNON_LEGACY', 'BANNON_LEGACY');
    probe('BANNON_RPG', 'BANNON_RPG');
    probe('BANNON_STORY', 'BANNON_STORY');
    return out;
  }
  function globalSnapshot(charId, name){
    var g={ money:null, day:null, clock:null, needs:null, stats:null, level:null, xp:null,
      wins:null, losses:null, titles:null, week:null, morale:null, physical:null };
    try{ var L=life(); if(L){ if(L.money) g.money=L.money();
      var lg=L.get?L.get():null; if(lg){ g.day=lg.day!=null?lg.day:null; }
      if(L.clock) g.clock=L.clock(); if(L.needs) g.needs=L.needs(); } }catch(e){}
    try{ var U=uni(); var u=U&&U.get&&U.get(); if(u){ g.week=u.week!=null?u.week:null;
      var f=u.fighters&&u.fighters[name]; if(f){ g.stats=f.stats||null; g.wins=f.wins!=null?f.wins:null;
        g.losses=f.losses!=null?f.losses:null; g.titles=f.title||null; g.morale=f.morale!=null?f.morale:null;
        g.physical=f.physical!=null?f.physical:null; } } }catch(e){}
    var lv=levelOf(name); if(lv!=null) g.level=lv;
    try{ var R=rpg(); if(R && typeof R.get==='function'){ var rg=R.get(name); if(rg && rg.xp!=null) g.xp=rg.xp; } }catch(e){}
    return g;
  }
  function worldSnapshot(charId, name){
    var w={ place:null, npcs:[], relationships:{}, rivalries:{}, visited:[], contracts:[] };
    var here=herePlace(); if(here) w.place={ id:here.id||null, name:here.name||null, role:here.role||null };
    // NPC positions + schedules: the PACK equivalent — where each NPC is now, and what
    // package (schedule block) the LIFE clock has them on. BANNON_LIFE.whereIs is the
    // schedule source; the fighter bodies are the positions.
    try{ var fs=window.fighters||[]; var L=life();
      fs.forEach(function(f){ if(!f || !f._lifeNpc) return;
        var nm=(f.opts&&f.opts.name)||f.name||'?';
        var pkg=null; try{ if(L && L.whereIs) pkg=L.whereIs(nm); }catch(e){}
        w.npcs.push({ name:nm, x:Math.round((f.x||0)*100)/100, z:Math.round((f.z||0)*100)/100,
          place:(pkg&&pkg.place)||(pkg&&pkg.id)||null, package:(pkg&&pkg.part)||(pkg&&pkg.name)||null }); });
    }catch(e){}
    try{ var S=story(); if(S){ if(typeof S.get==='function'){ var sg=S.get();
      if(sg){ w.relationships=sg.rel||sg.relationships||{}; } }
      else if(S.rel) w.relationships=S.rel; } }catch(e){}
    try{ var U=uni(); var u=U&&U.get&&U.get(); if(u){ w.rivalries=u.rivalries||{};
      var f=u.fighters&&u.fighters[name]; if(f && f.contractWeeks!=null) w.contracts.push({ promo:f.promo||null, weeks:f.contractWeeks }); } }catch(e){}
    try{ var L2=life(); var lg=L2&&L2.get?L2.get():null;
      if(lg && lg.visited) w.visited=lg.visited.slice();
      else if(lg && lg.diary){ (lg.diary||[]).forEach(function(d){ if(d && d.place && w.visited.indexOf(d.place)<0) w.visited.push(d.place); }); } }catch(e){}
    return w;
  }
  function buildSaveDoc(charId, slot, opts){
    opts=opts||{};
    var idx=loadIndex();
    var name=charName(charId);
    var here=herePlace();
    var g=globalSnapshot(charId, name);
    var saveNumber=(idx.saveCounter||0)+1;
    var doc={ magic:MAGIC, format:FORMAT, slot:slot, charId:charId,
      header:{ saveNumber:saveNumber, charId:charId, charName:name,
        level:g.level!=null?g.level:1,
        location:here?(here.id||null):null, locationName:here?(here.name||null):null,
        gameDate:gameDateString(), playtimeMin:playtimeMin(), filetime:Date.now(),
        shotWidth:0, shotHeight:0, screenshot:null },
      plugins:pluginsList(),
      global:g,
      quests:clone(_liveQuests[charId]||{}),
      world:worldSnapshot(charId, name),
      changes:{},
      checksum:null };
    // The change table: verbatim snapshots of the module keys. Flush the live modules first
    // so the snapshot is current (WE_DW keeps its state in memory until save() is called).
    try{ var W=wedw(); if(W && W.save) W.save(); }catch(e){}
    try{ var U=uni(); if(U && U.save){ var u=U.get&&U.get(); if(u) U.save(u); } }catch(e){}
    MODULE_KEYS.forEach(function(k){ doc.changes[k]=lsGet(k); });
    var body=JSON.stringify(doc);
    doc.checksum=checksum(body);
    doc._size=body.length+doc.checksum.length+16;
    return { doc:doc, idx:idx };
  }
  function verifyDoc(doc){
    if(!doc || doc.magic!==MAGIC || doc.format!==FORMAT) return { ok:false, reason:'not a God Within v2 save' };
    if(!doc.checksum) return { ok:false, reason:'no checksum' };
    var copy=clone(doc); var sum=copy.checksum; copy.checksum=null; delete copy._size;
    // _size is not part of the checksummed body (it was added after); the body is the doc
    // as built, with checksum null. Recompute over the same shape.
    var recomputed=checksum(JSON.stringify(copy));
    if(recomputed!==sum) return { ok:false, reason:'checksum mismatch — the save may be corrupt or hand-edited' };
    return { ok:true };
  }

  // ── SAVE / LOAD / DELETE ────────────────────────────────────────────────────────────────────
  function saveSlot(charId, slot, opts){
    if(!enabled()) return { ok:false, reason:'disabled' };
    charId=resolveCharId(charId||activeChar());
    slot=validSlot(slot==null?'0':slot);
    if(!charId || slot===null) return { ok:false, reason:'bad character or slot' };
    opts=opts||{};
    var built=buildSaveDoc(charId, slot, opts);
    var doc=built.doc, idx=built.idx;
    var json=JSON.stringify(doc);
    if(!lsSet(slotKey(charId, slot), json)) return { ok:false, reason:'localStorage write failed (quota?)' };
    idx.saveCounter=doc.header.saveNumber;
    idx.chars[charId]=idx.chars[charId]||{ name:charName(charId), slots:{} };
    idx.chars[charId].name=charName(charId);
    idx.chars[charId].slots[slot]=slotMeta(doc);
    idx.lastActive={ charId:charId, slot:slot };
    saveIndex(idx);
    feed('Saved — '+charName(charId)+' · slot '+slot+' · '+doc.header.locationName+' · '+doc.header.gameDate, 'godwithin');
    return { ok:true, charId:charId, slot:slot, saveNumber:doc.header.saveNumber, meta:idx.chars[charId].slots[slot] };
  }
  function readSlot(charId, slot){
    charId=resolveCharId(charId); slot=validSlot(slot);
    if(!charId || slot===null) return { ok:false, reason:'bad character or slot' };
    var raw=lsGet(slotKey(charId, slot));
    if(!raw) return { ok:false, reason:'empty slot' };
    var doc=null; try{ doc=JSON.parse(raw); }catch(e){ return { ok:false, reason:'save is not valid JSON' }; }
    var v=verifyDoc(doc);
    if(!v.ok) return { ok:false, reason:v.reason, doc:doc };
    return { ok:true, doc:doc };
  }
  function loadSlot(charId, slot, opts){
    if(!enabled()) return { ok:false, reason:'disabled' };
    charId=resolveCharId(charId||activeChar());
    slot=validSlot(slot==null?'0':slot);
    if(!charId || slot===null) return { ok:false, reason:'bad character or slot' };
    opts=opts||{};
    var r=readSlot(charId, slot);
    if(!r.ok) return r;
    var doc=r.doc;
    // Plugin check — Skyrim's "this save relies on content that is no longer present".
    var missing=[];
    (doc.plugins||[]).forEach(function(p){ if(p.name==='BANNON_GODWITHIN_SAVES') return;
      var key=p.name; var m=null; try{ m=window[key]; }catch(e){}
      if(!m) missing.push(p.name);
      else if(m.VERSION && p.version && p.version!=='?' && m.VERSION!==p.version) missing.push(p.name+' (was '+p.version+', now '+m.VERSION+')'); });
    if(missing.length && !opts.force) return { ok:false, reason:'missing or changed content: '+missing.join(', '), missing:missing, doc:doc };
    // Restore the change table: every module key goes back verbatim. A null entry means the
    // key did not exist at save time, so it is removed — the world is exactly as saved.
    Object.keys(doc.changes||{}).forEach(function(k){ var v=doc.changes[k];
      if(v==null) lsRemove(k); else lsSet(k, v); });
    // Restore the live quest state + playtime base, then reload the page so every module
    // re-reads its key fresh (Skyrim loads are a reload too — the engine state is rebuilt
    // from the file, not patched in place).
    _liveQuests[charId]=clone(doc.quests||{});
    _basePlaytimeMin=doc.header.playtimeMin||0; _sessionStart=Date.now();
    _activeChar=charId;
    var idx=loadIndex(); idx.lastActive={ charId:charId, slot:slot }; saveIndex(idx);
    var reloaded=false;
    if(opts.reload!==false){
      try{ if(typeof location!=='undefined' && location && location.reload){ location.reload(); reloaded=true; } }catch(e){}
    }
    feed('Loaded — '+doc.header.charName+' · slot '+slot+' · '+doc.header.locationName+' · '+doc.header.gameDate, 'godwithin');
    return { ok:true, charId:charId, slot:slot, doc:doc, reloaded:reloaded, missing:missing };
  }
  function deleteSlot(charId, slot){
    if(!enabled()) return { ok:false, reason:'disabled' };
    charId=resolveCharId(charId||activeChar());
    slot=validSlot(slot==null?'0':slot);
    if(!charId || slot===null) return { ok:false, reason:'bad character or slot' };
    if(!lsGet(slotKey(charId, slot))) return { ok:false, reason:'empty slot' };
    lsRemove(slotKey(charId, slot));
    var idx=loadIndex();
    if(idx.chars[charId] && idx.chars[charId].slots) delete idx.chars[charId].slots[slot];
    if(idx.chars[charId] && Object.keys(idx.chars[charId].slots||{}).length===0) delete idx.chars[charId];
    if(idx.lastActive && idx.lastActive.charId===charId && String(idx.lastActive.slot)===String(slot)) idx.lastActive=null;
    saveIndex(idx);
    feed('Deleted save — '+charName(charId)+' · slot '+slot, 'godwithin');
    return { ok:true, charId:charId, slot:slot };
  }
  function listSlots(charId){
    charId=resolveCharId(charId||activeChar());
    var idx=loadIndex();
    var c=idx.chars[charId];
    if(!c) return [];
    return Object.keys(c.slots||{}).map(function(s){ return c.slots[s]; }).sort(function(a,b){
      var order=function(x){ return x.slot==='auto'?98:(x.slot==='quick'?99:parseInt(x.slot,10)); };
      return order(a)-order(b); });
  }
  function listCharacters(){
    var idx=loadIndex();
    return Object.keys(idx.chars).map(function(id){ var c=idx.chars[id];
      return { charId:id, name:c.name, slots:Object.keys(c.slots||{}).length,
        storyline:storylineProgress(id) }; });
  }
  function autosave(charId){
    charId=resolveCharId(charId||activeChar());
    return saveSlot(charId, 'auto');
  }
  function quickSave(charId){ return saveSlot(resolveCharId(charId||activeChar()), 'quick'); }
  function quickLoad(charId){ return loadSlot(resolveCharId(charId||activeChar()), 'quick'); }

  // ── MIGRATION — the PR #186 single save becomes a v2 slot ───────────────────────────────────
  // Runs once, on first use: if bannon_godwithin_v1 exists and the active character has no v2
  // saves yet, the legacy state is imported into that character's slot 0 (the change table
  // carries the legacy key verbatim, so nothing is lost). The legacy key is left in place —
  // WE_DW still reads it until its own v2-aware update lands — and the migration flag stops
  // a second import.
  function migrateLegacy(charId){
    charId=resolveCharId(charId||activeChar());
    if(lsGet(MIGRATED_KEY)) return { ok:false, reason:'already migrated' };
    var legacyRaw=lsGet(LEGACY_KEY);
    if(!legacyRaw) return { ok:false, reason:'no legacy save' };
    var existing=listSlots(charId);
    if(existing.length) return { ok:false, reason:'character already has v2 saves' };
    var r=saveSlot(charId, '0');
    if(!r.ok) return r;
    lsSet(MIGRATED_KEY, JSON.stringify({ charId:charId, at:Date.now(), saveNumber:r.saveNumber }));
    feed('Your God Within save was moved to the new per-character system ('+charName(charId)+' · slot 0).', 'godwithin');
    return { ok:true, charId:charId, slot:'0', saveNumber:r.saveNumber };
  }

  // ── PANEL — save/load/delete + the journal, in the God Within banner ───────────────────────
  var _panel=null, _panelChar=null;
  function panel(){ return _panel; }
  function togglePanel(){ if(_panel&&_panel.style.display!=='none'){ _panel.style.display='none'; return false; }
    renderPanel(); return true; }
  function esc(s){ return String(s==null?'':s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;'); }
  function renderPanel(charId){
    try{
      if(!_panel){ _panel=document.createElement('div'); _panel.id='gwSavesPanel';
        _panel.style.cssText='position:fixed;right:10px;bottom:86px;z-index:9999;width:288px;max-height:52vh;overflow:auto;'+
          'background:rgba(10,10,18,.94);border:1px solid #6a4ea5;border-radius:8px;padding:10px;color:#e8dcff;'+
          'font:11px system-ui,sans-serif;';
        document.body.appendChild(_panel); }
      _panel.style.display='block';
      _panelChar=resolveCharId(charId||_panelChar||activeChar());
      var chars=listCharacters();
      var slots=listSlots(_panelChar);
      var prog=storylineProgress(_panelChar);
      var objs=currentObjectives(_panelChar);
      var html='<div style="font-weight:bold;letter-spacing:1px;color:#ffd36a;">GOD WITHIN · SAVES</div>';
      html+='<div style="margin-top:6px;">Character: <select data-sv="char" style="background:#1a1426;color:#e8dcff;border:1px solid #6a4ea5;border-radius:4px;padding:3px;">';
      var seen={}; chars.forEach(function(c){ seen[c.charId]=1;
        html+='<option value="'+esc(c.charId)+'"'+(c.charId===_panelChar?' selected':'')+'>'+esc(c.name)+' ('+c.slots+' saves)</option>'; });
      if(!seen[_panelChar]) html+='<option value="'+esc(_panelChar)+'" selected>'+esc(charName(_panelChar))+' (no saves yet)</option>';
      html+='</select></div>';
      html+='<div style="margin-top:4px;color:#9a8abb;">Storyline: '+prog.complete+'/'+prog.quests+' quests complete ('+prog.percent+'%)</div>';
      if(objs.length){ html+='<div style="margin-top:6px;font-weight:bold;">CURRENT OBJECTIVES</div>';
        objs.forEach(function(o){ if(o.choice){ html+='<div style="color:#ffd36a;">'+esc(o.title)+' — choose:</div>';
          o.choices.forEach(function(c){ html+='<button data-sv="choice" data-quest="'+esc(o.questId)+'" data-choice="'+esc(c.id)+'" style="width:100%;margin:2px 0;padding:5px;background:#2a1a3a;color:#ffd36a;border:1px solid #6a4ea5;border-radius:5px;cursor:pointer;text-align:left;">'+esc(c.text)+'</button>'; }); }
          else { html+='<div>'+(o.done?'✓ ':'○ ')+esc(o.title)+' — '+esc(o.text)+(o.progress?' ('+esc(o.progress)+')':'')+'</div>'; } }); }
      html+='<div style="margin-top:6px;font-weight:bold;">SAVE SLOTS — '+esc(charName(_panelChar))+'</div>';
      var slotIds=[]; for(var i=0;i<MAX_SLOTS;i++) slotIds.push(String(i)); slotIds.push('quick','auto');
      slotIds.forEach(function(s){
        var meta=null; slots.forEach(function(m){ if(String(m.slot)===s) meta=m; });
        if(meta){ html+='<div style="border:1px solid #3a2a5a;border-radius:5px;padding:5px;margin:3px 0;">'+
          '<div><b>Slot '+esc(s)+'</b> · Lv '+meta.level+' · '+esc(meta.location||'—')+'</div>'+
          '<div style="color:#9a8abb;">'+esc(meta.gameDate||'')+' · '+meta.playtimeMin+' min played · Save #'+meta.saveNumber+'</div>'+
          (meta.storyline&&meta.storyline.current?'<div style="color:#9a8abb;">'+esc(meta.storyline.current.title)+' — stage '+meta.storyline.current.stage+'</div>':'')+
          '<button data-sv="load" data-slot="'+esc(s)+'" style="padding:4px 10px;margin:3px 3px 0 0;background:#1a3a1a;color:#dce8ff;border:1px solid #3a7a5a;border-radius:4px;cursor:pointer;">LOAD</button>'+
          '<button data-sv="save" data-slot="'+esc(s)+'" style="padding:4px 10px;margin:3px 3px 0 0;background:#1a2432;color:#dce8ff;border:1px solid #3a5a7a;border-radius:4px;cursor:pointer;">OVERWRITE</button>'+
          '<button data-sv="delete" data-slot="'+esc(s)+'" style="padding:4px 10px;margin:3px 0 0 0;background:#3a1a1a;color:#ffcccc;border:1px solid #7a3a3a;border-radius:4px;cursor:pointer;">DELETE</button></div>'; }
        else { html+='<div style="border:1px dashed #3a2a5a;border-radius:5px;padding:5px;margin:3px 0;color:#9a8abb;">Slot '+esc(s)+' — empty '+
          '<button data-sv="save" data-slot="'+esc(s)+'" style="float:right;padding:3px 10px;background:#1a2432;color:#dce8ff;border:1px solid #3a5a7a;border-radius:4px;cursor:pointer;">SAVE HERE</button><div style="clear:both;"></div></div>'; }
      });
      html+='<div style="margin-top:6px;color:#9a8abb;">Saves v'+VERSION+' · per-character, Skyrim-style. Loading a save restarts the game from that save.</div>';
      _panel.innerHTML=html;
      var sel=_panel.querySelector('[data-sv="char"]');
      if(sel) sel.addEventListener('change', function(){ _panelChar=sel.value; renderPanel(_panelChar); });
      _panel.querySelectorAll('[data-sv]').forEach(function(b){
        if(b.tagName==='SELECT') return;
        b.addEventListener('click', function(){
          var k=b.getAttribute('data-sv');
          try{
            if(k==='save'){ saveSlot(_panelChar, b.getAttribute('data-slot')); }
            else if(k==='load'){ var okLoad=true;
              try{ if(typeof confirm==='function') okLoad=confirm('Load '+charName(_panelChar)+' slot '+b.getAttribute('data-slot')+'? Unsaved progress will be lost.'); }catch(e){}
              if(okLoad){ var lr=loadSlot(_panelChar, b.getAttribute('data-slot'));
                if(!lr.ok && lr.missing){ var force=false;
                  try{ if(typeof confirm==='function') force=confirm('This save needs content that is missing or changed:\n'+lr.missing.join('\n')+'\nLoad anyway?'); }catch(e){}
                  if(force) loadSlot(_panelChar, b.getAttribute('data-slot'), { force:true }); } } }
            else if(k==='delete'){ var okDel=true;
              try{ if(typeof confirm==='function') okDel=confirm('Delete '+charName(_panelChar)+' slot '+b.getAttribute('data-slot')+'? This cannot be undone.'); }catch(e){}
              if(okDel) deleteSlot(_panelChar, b.getAttribute('data-slot')); }
            else if(k==='choice'){ choose(_panelChar, b.getAttribute('data-quest'), b.getAttribute('data-choice')); }
          }catch(e){}
          setTimeout(function(){ renderPanel(_panelChar); }, 60);
        });
      });
    }catch(e){}
  }

  // ── INIT — layer onto the shipped spine without touching its code ────────────────────────
  var _inited=false;
  function init(){ if(_inited) return; _inited=true;
    try{ loadStoryText(); }catch(e){}
    // Autosave when a roam ends (Skyrim autosaves when you leave an area); migrate the
    // legacy save the first time a roam starts.
    try{ var G0=gw();
      if(G0&&G0.start&&!G0.start._gwsaves){ var _start=G0.start;
        G0.start=function(){ var r=_start.apply(this, arguments);
          try{ migrateLegacy(); addBannerButtons(); }catch(e){}
          return r; }; G0.start._gwsaves=true; }
      if(G0&&G0.stop&&!G0.stop._gwsaves){ var _stop=G0.stop;
        G0.stop=function(){ var r=_stop.apply(this, arguments);
          try{ autosave(); if(_panel) _panel.style.display='none'; }catch(e){}
          return r; }; G0.stop._gwsaves=true; }
    }catch(e){}
    try{ console.log('%c[BANNON_GODWITHIN_SAVES] v'+VERSION+' — per-character saves + storylines loaded (kill switch: window.BANNON_GODWITHIN_SAVES_ENABLED=false)','color:#c9a3ff'); }catch(e){} }
  function addBannerButtons(){ try{
    var banner=document.getElementById('gwBanner'); if(!banner) return;
    if(document.getElementById('gwSavesBtn')) return;
    var b=document.createElement('button'); b.id='gwSavesBtn'; b.textContent='☰ SAVES';
    b.style.cssText='margin-left:6px;padding:4px 8px;background:#1a0e22;color:#c9a3ff;border:1px solid #6a4ea5;border-radius:5px;cursor:pointer;font:bold 11px system-ui,sans-serif;';
    b.addEventListener('click', function(){ togglePanel(); });
    banner.appendChild(b);
    var q=document.createElement('button'); q.id='gwQuickSaveBtn'; q.textContent='QUICK SAVE';
    q.style.cssText='margin-left:6px;padding:4px 8px;background:#1a0e22;color:#ffd36a;border:1px solid #6a4ea5;border-radius:5px;cursor:pointer;font:bold 11px system-ui,sans-serif;';
    q.addEventListener('click', function(){ quickSave(); });
    banner.appendChild(q);
  }catch(e){} }

  function status(){ var idx=loadIndex();
    return { version:VERSION, format:FORMAT, enabled:enabled(), activeChar:activeChar(),
      characters:Object.keys(idx.chars).length, saveCounter:idx.saveCounter||0,
      lastActive:idx.lastActive, migrated:!!lsGet(MIGRATED_KEY),
      quests:Object.keys(_questDefs).length,
      modules:{ life:!!life(), universe:!!uni(), legacy:!!legacy(), godwithin:!!gw(), weDw:!!wedw(), rpg:!!rpg(), story:!!story() } }; }

  init();
  return { VERSION:VERSION, FORMAT:FORMAT, MAGIC:MAGIC, INDEX_KEY:INDEX_KEY, LEGACY_KEY:LEGACY_KEY, MAX_SLOTS:MAX_SLOTS,
    enabled:enabled, setEnabled:function(v){ window.BANNON_GODWITHIN_SAVES_ENABLED=!!v; },
    activeChar:activeChar, setActiveChar:setActiveChar, resolveCharId:resolveCharId, charName:charName,
    currentPlayerName:currentPlayerName, playtimeMin:playtimeMin,
    saveSlot:saveSlot, loadSlot:loadSlot, readSlot:readSlot, deleteSlot:deleteSlot,
    listSlots:listSlots, listCharacters:listCharacters, loadIndex:loadIndex,
    autosave:autosave, quickSave:quickSave, quickLoad:quickLoad,
    migrateLegacy:migrateLegacy, verifyDoc:verifyDoc,
    questDef:questDef, registerQuest:registerQuest, questsFor:questsFor,
    startQuest:startQuest, questState:questState, advanceQuest:advanceQuest,
    completeObjective:completeObjective, choose:choose, currentObjectives:currentObjectives,
    journal:journal, storylineProgress:storylineProgress, gatesMet:gatesMet, checkGate:checkGate,
    panel:panel, togglePanel:togglePanel, renderPanel:renderPanel,
    status:status, data:{ questDefs:QUEST_DEFS, moduleKeys:MODULE_KEYS } };
})();
