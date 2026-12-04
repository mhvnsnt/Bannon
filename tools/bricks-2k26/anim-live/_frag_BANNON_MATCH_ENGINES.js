
(function(){
'use strict';

/* ------------------------------------------------------------------ */
/* 0. Guards. A refused call is a result, not a crash.                 */
/* ------------------------------------------------------------------ */
function refuse(reason){ return { ok:false, live:false, reason:reason }; }
function need(value, name){
  if (value === null || value === undefined)
    return 'blocked: ' + name + ' pending MatchCreatorTables.jsfb decode (Batch A1) — no value invented';
  return null;
}

/* ------------------------------------------------------------------ */
/* 1. MultiMan — roster / active set / legal-man / elimination.        */
/*    fighters: [{id, team|null, name}]. mode: 'tag' | 'ffa'.          */
/*    AKI reference: 4 in ring max; Bannon proves 4, then 8, then 30. */
/* ------------------------------------------------------------------ */
function createMultiMan(fighters, mode, opts){
  opts = opts || {};
  var maxActive = opts.maxActive;
  var blocked = need(maxActive, 'maxActive (live multi-man cap — prove 4 first)');
  if (blocked) return refuse(blocked);
  if (!fighters || fighters.length < 2) return refuse('need at least 2 fighters');
  if (fighters.length > maxActive && !opts.entryQueue)
    return refuse('roster ' + fighters.length + ' exceeds live cap ' + maxActive + ' without an entry queue — use EntryQueue');
  var state = {
    mode: mode, fighters: fighters.slice(),
    active: fighters.slice(0, maxActive),
    waiting: fighters.slice(maxActive),
    eliminated: [], legal: {}, /* fighterId -> true (tag mode: one legal man per team) */
    winner: null
  };
  if (mode === 'tag') {
    var seenTeams = {};
    fighters.forEach(function(f){
      if (f.team != null && !seenTeams[f.team]) { seenTeams[f.team] = true; state.legal[f.id] = true; }
    });
  } else {
    fighters.forEach(function(f){ state.legal[f.id] = true; });
  }
  return { ok:true, live:false, sim:true, state:state,
    note:'SIM shape only until the live playMatch tick hook lands' };
}
function tagIn(state, outId, inId){
  if (state.mode !== 'tag') return refuse('tagIn is tag-mode only');
  if (!state.legal[outId]) return refuse(outId + ' is not the legal man');
  var partner = null;
  state.fighters.forEach(function(f){ if (f.id === inId) partner = f; });
  if (!partner) return refuse('unknown fighter ' + inId);
  var outF = null;
  state.fighters.forEach(function(f){ if (f.id === outId) outF = f; });
  if (!outF || outF.team !== partner.team) return refuse('tag must be to the same team');
  state.legal[outId] = false; state.legal[inId] = true;
  return { ok:true, legal: state.legal };
}
function eliminate(state, fighterId, how){
  var i = state.active.findIndex(function(f){ return f.id === fighterId; });
  if (i < 0) return refuse(fighterId + ' is not active');
  var f = state.active.splice(i, 1)[0];
  state.eliminated.push({ fighter:f, how:how || 'pin' });
  delete state.legal[fighterId];
  if (state.mode === 'ffa' && state.active.length === 1) state.winner = state.active[0];
  if (state.mode === 'tag') {
    var teamLeft = state.active.some(function(a){ return a.team === f.team; });
    if (!teamLeft) {
      var other = state.active[0];
      state.winner = other ? { team: other.team } : null;
    }
  }
  return { ok:true, eliminated:f.id, winner: state.winner };
}

/* ------------------------------------------------------------------ */
/* 2. EntryQueue — one machine, four skins.                            */
/*    skin: 'rumble' | 'chamber' | 'wargames' | 'gauntlet'.            */
/*    intervalSec: REQUIRED (decoded EntranceInterval). No default.    */
/*    AKI Rumble: 4 in ring, next enters on elimination; FPW Timed    */
/*    Battle Royal: 2 start, timed entries. Values are the other       */
/*    games' — the 2K26 interval comes from the decode only.           */
/* ------------------------------------------------------------------ */
function createEntryQueue(roster, skin, intervalSec, opts){
  var blocked = need(intervalSec, 'EntranceInterval');
  if (blocked) return refuse(blocked);
  if (!roster || roster.length < 2) return refuse('need at least 2 entrants');
  opts = opts || {};
  var starters = skin === 'chamber' ? 2 : (opts.starters || 2);
  var q = {
    skin: skin, intervalSec: intervalSec,
    active: roster.slice(0, starters),
    waiting: roster.slice(starters),
    eliminated: [], entered: starters,
    persistent: skin === 'gauntlet' ? roster[0] : null,
    teamAdvantage: skin === 'wargames' ? (opts.teamAdvantage || null) : null,
    done: false
  };
  if (skin === 'wargames' && q.teamAdvantage === null)
    return refuse('blocked: TeamAdvantage (who enters first) pending MatchCreatorTables decode');
  return { ok:true, live:false, sim:true, queue:q };
}
function queueTick(q, elapsedSec, onEnter){
  /* Returns entrants released by the interval. The caller owns the
     clock; this function only decides WHO enters and WHEN. */
  if (q.done || !q.waiting.length) return [];
  var due = Math.floor(elapsedSec / q.intervalSec);
  var released = [];
  while (q.entered < q.active.length + q.waiting.length && released.length < due && q.waiting.length) {
    var next = q.waiting.shift();
    q.active.push(next); q.entered++; released.push(next);
    if (onEnter) onEnter(next, q);
  }
  return released;
}
function queueEliminate(q, fighterId, how){
  var i = q.active.findIndex(function(f){ return f.id === fighterId; });
  if (i < 0) return refuse(fighterId + ' is not active');
  var f = q.active.splice(i, 1)[0];
  q.eliminated.push({ fighter:f, how:how || 'over-the-top' });
  if (q.skin === 'gauntlet' && q.persistent && q.persistent.id === fighterId) {
    q.done = true;
    return { ok:true, winner: q.active[0] || null, gauntletOver:true };
  }
  if (q.skin === 'rumble' && q.waiting.length) {
    var next = q.waiting.shift();
    q.active.push(next); q.entered++;
    return { ok:true, eliminated:f.id, entered:next };
  }
  if (q.active.length === 1 && !q.waiting.length) {
    q.done = true;
    return { ok:true, eliminated:f.id, winner:q.active[0] };
  }
  return { ok:true, eliminated:f.id };
}

/* ------------------------------------------------------------------ */
/* 3. ObjectWin — grab / trap / break, parameterised by prop.         */
/*    Grab: TNA Ultimate X timing-meter is the design reference       */
/*    (opponent can pull you down mid-meter); AKI ladder is the       */
/*    carry -> place -> climb -> grab loop.                            */
/* ------------------------------------------------------------------ */
function grabAttempt(state, fighterId, opts){
  opts = opts || {};
  /* state: { ladderPlaced, climber, meter: 0..1, interrupted } */
  if (!state.ladderPlaced) return refuse('ladder not placed');
  if (state.climber && state.climber !== fighterId) return refuse('ladder occupied by ' + state.climber);
  if (state.interrupted) return { ok:false, grabbed:false, reason:'pulled down mid-meter (Ultimate X interrupt)' };
  var meter = (state.meter || 0) + (opts.meterGain || 0);
  if (meter >= 1) return { ok:true, grabbed:true, winner:fighterId, win:'GrabHangingObject' };
  return { ok:true, grabbed:false, meter:meter, climber:fighterId };
}
function trapAttempt(state, fighterId, prop){
  /* prop: 'ambulance' | 'casket' | 'dumpster' — one TrapInObject
     check, three props. state: { inside, lidClosed }. */
  if (!state.inside) return refuse('opponent not inside the ' + prop);
  if (!state.lidClosed) return { ok:true, trapped:false, reason:'lid/doors open — close to win' };
  return { ok:true, trapped:true, winner:fighterId, win:'TrapInObject', prop:prop };
}
function breakAttempt(state, fighterId){
  /* state: { tableSet, throughTable }. TableBreak: put through = win. */
  if (!state.tableSet) return refuse('no table set up');
  if (!state.throughTable) return { ok:true, broken:false, reason:'table intact' };
  return { ok:true, broken:true, winner:fighterId, win:'TableBreak' };
}

/* ------------------------------------------------------------------ */
/* 4. WinChecks — toggles on the Singles base. AKI implements First    */
/*    Blood / LMS / Submission as rules toggles, not engines; FPW      */
/*    implements win condition as a rules-screen pick. Copy that.      */
/* ------------------------------------------------------------------ */
function lmsCount(state, downFighterId, countTo){
  var blocked = need(countTo, 'LMS count (10-count value, pending decode)');
  if (blocked) return refuse(blocked);
  var count = (state.counts && state.counts[downFighterId]) || 0;
  count++;
  state.counts = state.counts || {}; state.counts[downFighterId] = count;
  if (count >= countTo) return { ok:true, winner: state.standing, win:'LastManStanding', count:count };
  return { ok:true, win:null, count:count };
}
function ironManScore(state, fallWinnerId, durationSec){
  var blocked = need(durationSec, 'Iron Man duration (pending decode)');
  if (blocked) return refuse(blocked);
  state.falls = state.falls || {}; state.durationSec = durationSec;
  state.falls[fallWinnerId] = (state.falls[fallWinnerId] || 0) + 1;
  /* Native law ironManFallReset() exists in the engine, not JS-wired:
     the caller resets positions after a fall; this only scores. */
  return { ok:true, falls: state.falls, note:'reset positions via ironManFallReset() after each fall' };
}
function ironManWinner(state, elapsedSec){
  if (elapsedSec < (state.durationSec || 0)) return { ok:true, win:null, falls: state.falls || {} };
  var best = null, bestFalls = -1, tie = false;
  Object.keys(state.falls || {}).forEach(function(id){
    if (state.falls[id] > bestFalls) { best = id; bestFalls = state.falls[id]; tie = false; }
    else if (state.falls[id] === bestFalls) tie = true;
  });
  return { ok:true, win: tie ? null : best, falls: state.falls || {}, tie:tie, winCondition:'Ironman' };
}
function firstBloodCheck(bloodEvent){
  /* bloodEvent: { fighterId, attributed } from the engine's
     __spawnBlood attribution. The check is live; the source is the
     engine's existing bleed state — no separate blood system built. */
  if (!bloodEvent || !bloodEvent.attributed) return { ok:true, win:null };
  return { ok:true, win:bloodEvent.fighterId, winCondition:'FirstBlood' };
}
function finisherGate(move, isFinisher){
  /* Finisher Match: only a finisher can win — pin/sub by a
     non-finisher does not count (DJ FFNY Blazin-meter gating is the
     design reference). */
  if (!isFinisher) return { ok:true, counts:false, reason:'non-finisher cannot win a Finisher Match' };
  return { ok:true, counts:true, move:move };
}
function overTheTopCheck(fighterId, position, ropeTopY){
  /* position: { y, outsideRing }. Rope-top elimination: a fighter
     whose body crosses the top rope and lands outside is out. */
  if (position && position.y > ropeTopY && position.outsideRing)
    return { ok:true, eliminated:true, fighter:fighterId, how:'over-the-top' };
  return { ok:true, eliminated:false };
}
function threeStagesPlaylist(stageTypes){
  /* 3 Stages of Hell = a 3-match playlist with the in-between report
     HUD (UI_3SoH_InBetweenMatchReport). Stage list itself is pending
     the decode — do not assume which 3 stages. */
  if (!stageTypes || stageTypes.length !== 3)
    return refuse('blocked: stage list pending MatchCreatorTables decode (do not assume the 3 stages)');
  return { ok:true, stages: stageTypes.slice(), current: 0 };
}

/* ------------------------------------------------------------------ */
/* 5. NoRing — Underground / FCA roaming zones. DJ FFNY is the         */
/*    Underground design wholesale (crowd as boundary, crowd           */
/*    shove/hold, KO/sub-only win). Pin-valid zones come from the      */
/*    caller (Bannon roaming zones); the ring is not the boundary.     */
/* ------------------------------------------------------------------ */
function pinZoneCheck(zoneId, pinValidZones){
  if (!pinValidZones || !pinValidZones.length)
    return refuse('blocked: pin-valid zones not defined for this arena');
  return { ok:true, pinValid: pinValidZones.indexOf(zoneId) >= 0, zone:zoneId };
}

window.BANNON_MATCH_ENGINES = {
  createMultiMan: createMultiMan, tagIn: tagIn, eliminate: eliminate,
  createEntryQueue: createEntryQueue, queueTick: queueTick, queueEliminate: queueEliminate,
  grabAttempt: grabAttempt, trapAttempt: trapAttempt, breakAttempt: breakAttempt,
  lmsCount: lmsCount, ironManScore: ironManScore, ironManWinner: ironManWinner,
  firstBloodCheck: firstBloodCheck, finisherGate: finisherGate,
  overTheTopCheck: overTheTopCheck, threeStagesPlaylist: threeStagesPlaylist,
  pinZoneCheck: pinZoneCheck
};
})();
