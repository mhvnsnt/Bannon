
(function(){
'use strict';

/* ------------------------------------------------------------------ */
/* 0. Guards + provenance. A refused call is a result, not a crash.    */
/*    BANNON DESIGN values are Bannon's own tuning, documented here,  */
/*    never presented as 2K values.                                    */
/* ------------------------------------------------------------------ */
function refuse(reason){ return { ok:false, live:false, reason:reason }; }
function need(value, name){
  if (value === null || value === undefined)
    return 'blocked: ' + name + ' pending MatchCreatorTables.jsfb decode (Batch A1) — no value invented';
  return null;
}
/* BANNON DESIGN defaults — tunable per match via opts. */
var DESIGN = {
  comebackGainPerDamage: 0.55,  /* meter points per 1 damage taken */
  comebackTriggerHealth: 0.40,  /* ready only at/below 40% health */
  comebackBeats: 3,             /* 2K20 used 2-3 prompts; Bannon fixes 3 */
  comebackBeatWindowSec: 1.6,   /* per-beat prompt window */
  comebackPayoffSec: 12,        /* payoff buff duration */
  comebackDamageMult: 1.25,     /* payoff damage multiplier */
  comebackCooldownFailSec: 12,  /* after a failed/missed beat */
  comebackCooldownInterruptSec: 20, /* after a third-party interrupt */
  comebackCooldownSuccessSec: 30,   /* after a completed comeback */
  comebackMeterOnInterrupt: 0,  /* interrupt wipes the meter */
  comebackMeterOnFail: 25,      /* failed beat leaves 25 meter */
  momentumGainPerDamage: 0.35,  /* momentum per 1 damage dealt */
  momentumCrowdPop: 10,         /* momentum for a big-move crowd pop */
  momentumDecayPerSec: 1.5,     /* idle momentum decay */
  momentumOnFireAt: 80,         /* "on fire" threshold */
  momentumOnFireMult: 1.10,     /* on-fire damage multiplier */
  runInDangerHealth: 0.25,      /* ally "in danger" threshold */
  hotTagWindowSec: 8            /* tagged-in partner keeps instant-ready */
};

/* ------------------------------------------------------------------ */
/* 1. Comeback — state machine.                                        */
/*    States: idle -> ready -> sequence -> payoff -> cooldown -> idle  */
/*    interrupt/fail exit sequence -> cooldown (meter per DESIGN).     */
/*    Per-fighter state: { fighterId, meter 0..100, state, beats,      */
/*    beatIndex, targetId, payoffUntil, cooldownUntil, completed,      */
/*    interruptedBy, sequence }                                        */
/*    sequence: array of beats [{prompt, windowSec}] — the caller's    */
/*    moveset supplies the prompts (fighter's signature comeback       */
/*    sequence); if none supplied, generic prompts are used and the    */
/*    state records generic:true so the gap is visible, not hidden.    */
/* ------------------------------------------------------------------ */
function createComeback(fighterId, opts){
  opts = opts || {};
  return { ok:true, live:false, sim:true, comeback:{
    fighterId: fighterId, meter: 0, state: 'idle',
    beats: null, beatIndex: 0, targetId: null,
    payoffUntil: 0, cooldownUntil: 0,
    completed: 0, interrupted: 0, failed: 0,
    genericSequence: false, lastEvent: null
  }};
}
function comebackDamageTaken(cb, damage, nowSec, opts){
  /* Meter fills from damage TAKEN — the comeback is earned by being
     beaten down, exactly like the 2K prompt appearing at red health,
     except here it is a meter the player/AI can see coming. */
  opts = opts || {};
  var gain = (opts.gainPerDamage != null ? opts.gainPerDamage : DESIGN.comebackGainPerDamage);
  if (cb.state === 'sequence' || cb.state === 'payoff') return { ok:true, comeback:cb };
  cb.meter = Math.min(100, cb.meter + damage * gain);
  return { ok:true, comeback:cb, meter: cb.meter };
}
function comebackHealthCheck(cb, healthPct, nowSec, opts){
  /* READY = meter full AND health at/below trigger. A full meter at
     high health does NOT arm — no cheap comeback after one big spot
     while still healthy. Cooldown gates re-arming. */
  opts = opts || {};
  var trigger = (opts.triggerHealth != null ? opts.triggerHealth : DESIGN.comebackTriggerHealth);
  if (cb.state === 'cooldown' && nowSec < cb.cooldownUntil)
    return { ok:true, comeback:cb, ready:false, reason:'cooldown' };
  if (cb.state === 'cooldown' && nowSec >= cb.cooldownUntil) cb.state = 'idle';
  if (cb.state === 'idle' && cb.meter >= 100 && healthPct <= trigger) {
    cb.state = 'ready'; cb.lastEvent = 'ready';
    return { ok:true, comeback:cb, ready:true };
  }
  return { ok:true, comeback:cb, ready: cb.state === 'ready' };
}
function comebackStart(cb, targetId, sequence, nowSec, opts){
  /* Start the 2-3 beat mini-game. targetId = the aggressor (who dealt
     the most recent damage — caller supplies it; in multi-man the
     comeback fighter may pick any active aggressor, see §1b). */
  opts = opts || {};
  if (cb.state !== 'ready') return refuse('comeback not ready (state ' + cb.state + ')');
  if (!targetId) return refuse('comeback needs a target (aggressor)');
  var beats = sequence && sequence.length ? sequence.slice() : null;
  var nBeats = (opts.beats != null ? opts.beats : DESIGN.comebackBeats);
  if (!beats) {
    beats = [];
    var generic = ['strike', 'strike', 'signature'];
    for (var i = 0; i < nBeats; i++)
      beats.push({ prompt: generic[i] || 'strike',
        windowSec: (opts.beatWindowSec != null ? opts.beatWindowSec : DESIGN.comebackBeatWindowSec) });
    cb.genericSequence = true; /* GAP: fighter has no authored comeback sequence */
  }
  cb.beats = beats; cb.beatIndex = 0; cb.targetId = targetId;
  cb.state = 'sequence'; cb.lastEvent = 'sequence-start';
  cb.sequenceStartedAt = nowSec; cb.beatStartedAt = nowSec; /* reset: stale beatStartedAt from a prior sequence would false-fail beat 1 */
  return { ok:true, comeback:cb, beats: beats.length, target: targetId,
    note: cb.genericSequence ? 'generic sequence — fighter needs an authored comeback sequence (clip gap C-1)' : undefined };
}
function comebackBeat(cb, input, nowSec, opts){
  /* One prompt beat. input: {prompt} the player/AI entered.
     Correct + in-window -> next beat. Wrong/missed -> FAIL.
     The TARGET may answer a beat with input {prompt:'reversal'} on
     beat index >= 1: a successful target reversal ends the sequence
     as an interrupt credited to the target (see comebackInterrupt). */
  opts = opts || {};
  if (cb.state !== 'sequence') return refuse('no comeback sequence in progress');
  var beat = cb.beats[cb.beatIndex];
  if (!beat) return refuse('beat index out of range');
  if (input && input.prompt === 'reversal' && cb.beatIndex >= 1) {
    return comebackInterrupt(cb, cb.targetId, nowSec, opts, 'target-reversal');
  }
  var windowSec = beat.windowSec;
  var startedAt = cb.beatStartedAt || cb.sequenceStartedAt || nowSec;
  if (input && input.prompt === beat.prompt && (nowSec - startedAt) <= windowSec) {
    cb.beatIndex++;
    cb.beatStartedAt = nowSec;
    if (cb.beatIndex >= cb.beats.length) return comebackComplete(cb, nowSec, opts);
    return { ok:true, comeback:cb, beat: cb.beatIndex, remaining: cb.beats.length - cb.beatIndex };
  }
  /* Wrong prompt or window expired = failed beat. */
  cb.failed++;
  cb.meter = DESIGN.comebackMeterOnFail;
  cb.state = 'cooldown';
  cb.cooldownUntil = nowSec + (opts.cooldownFailSec != null ? opts.cooldownFailSec : DESIGN.comebackCooldownFailSec);
  cb.lastEvent = 'failed-beat';
  return { ok:true, comeback:cb, completed:false, reason:'beat failed (wrong prompt or window expired)', cooldownUntil: cb.cooldownUntil };
}
function comebackComplete(cb, nowSec, opts){
  opts = opts || {};
  cb.completed++;
  cb.state = 'payoff';
  cb.payoffUntil = nowSec + (opts.payoffSec != null ? opts.payoffSec : DESIGN.comebackPayoffSec);
  cb.cooldownUntil = cb.payoffUntil + (opts.cooldownSuccessSec != null ? opts.cooldownSuccessSec : DESIGN.comebackCooldownSuccessSec);
  cb.meter = 0;
  cb.lastEvent = 'payoff';
  return { ok:true, comeback:cb, completed:true,
    payoff:{ damageMult: (opts.damageMult != null ? opts.damageMult : DESIGN.comebackDamageMult),
      staminaRefill: true,
      finisherStockPlus: 1,
      until: cb.payoffUntil } };
}
function comebackInterrupt(cb, byId, nowSec, opts, how){
  /* A THIRD PARTY striking the comeback fighter mid-sequence, or the
     target landing a reversal beat, ends the sequence. This is the
     multi-man rule 2K never had to write (its Comeback Payback lived
     in 1v1): in Bannon a comeback is interruptible by anyone active
     except the comeback fighter. Interrupt wipes the meter — it is
     the hard counter, and the interrupter is recorded so the HUD /
     commentary can credit them. */
  opts = opts || {};
  if (cb.state !== 'sequence') return refuse('no comeback sequence to interrupt (state ' + cb.state + ')');
  cb.interrupted++;
  cb.meter = DESIGN.comebackMeterOnInterrupt;
  cb.state = 'cooldown';
  cb.cooldownUntil = nowSec + (opts.cooldownInterruptSec != null ? opts.cooldownInterruptSec : DESIGN.comebackCooldownInterruptSec);
  cb.lastEvent = 'interrupted-by-' + byId;
  return { ok:true, comeback:cb, completed:false, interruptedBy: byId, how: how || 'third-party-strike', cooldownUntil: cb.cooldownUntil };
}
function comebackTick(cb, nowSec){
  /* Payoff expiry -> cooldown; cooldown expiry -> idle. */
  if (cb.state === 'payoff' && nowSec >= cb.payoffUntil) cb.state = 'cooldown';
  if (cb.state === 'cooldown' && nowSec >= cb.cooldownUntil) cb.state = 'idle';
  return { ok:true, comeback:cb };
}
function comebackCanInterrupt(cb, byId, match){
  /* WHO can interrupt a sequence in multi-man. match: {active:[ids],
     comebackFighterId}. Rule: anyone ACTIVE except the comeback
     fighter. The sequence target interrupts only via a reversal beat
     (comebackBeat {prompt:'reversal'}), not by a plain strike — a
     plain strike from the target during THEIR OWN beat window is
     still an interrupt, because the target is active; the reversal
     path is the skillful one (no cooldown penalty to the target). */
  if (!cb || cb.state !== 'sequence') return { ok:true, can:false, reason:'no sequence in progress' };
  if (!match || !match.active) return { ok:true, can:true, note:'no match context — default allow (caller should pass match)' };
  if (byId === cb.fighterId) return { ok:true, can:false, reason:'cannot interrupt your own comeback' };
  if (match.active.indexOf(byId) < 0) return { ok:true, can:false, reason: byId + ' is not active' };
  return { ok:true, can:true, targetIsReversal: byId === cb.targetId };
}
function comebackEligibleInMatch(cb, matchType){
  /* Comebacks are allowed in EVERY match type — including Rumble /
     Chamber / WarGames — with one standing rule: a comeback does NOT
     protect against over-the-top elimination. The caller must still
     run overTheTopCheck during a sequence; if it fires, the sequence
     ends as an elimination, not an interrupt. No match type locks the
     comeback out (that lock-out is a 2K Payback-slot behaviour). */
  return { ok:true, eligible:true, matchType: matchType,
    note:'comeback does not block over-the-top elimination' };
}

/* ------------------------------------------------------------------ */
/* 2. Momentum — offensive meter. Separate from the comeback meter.    */
/* ------------------------------------------------------------------ */
function createMomentum(fighterId){
  return { ok:true, momentum:{ fighterId: fighterId, value: 0, onFire: false } };
}
function momentumGain(m, damageDealt, crowdPop, opts){
  opts = opts || {};
  var gain = damageDealt * (opts.gainPerDamage != null ? opts.gainPerDamage : DESIGN.momentumGainPerDamage);
  if (crowdPop) gain += DESIGN.momentumCrowdPop;
  m.value = Math.min(100, m.value + gain);
  m.onFire = m.value >= DESIGN.momentumOnFireAt;
  return { ok:true, momentum:m };
}
function momentumTick(m, dtSec, active){
  if (!active) m.value = Math.max(0, m.value - DESIGN.momentumDecayPerSec * dtSec);
  m.onFire = m.value >= DESIGN.momentumOnFireAt;
  return { ok:true, momentum:m };
}
function momentumDamageMult(m, comebackPayoffActive){
  var mult = m.onFire ? DESIGN.momentumOnFireMult : 1.0;
  if (comebackPayoffActive) mult *= DESIGN.comebackDamageMult;
  return { ok:true, mult: mult };
}

/* ------------------------------------------------------------------ */
/* 3. LiveMultiMan — live runner on engines.createMultiMan.            */
/*    config: { type, win ('first-fall'|'elimination'|'last-standing'  */
/*    |'object'), pinEnabled, subEnabled, overTopElim, maxActive,      */
/*    intervalSec (REQUIRED for queue skins), skin, teamAdvantage }    */
/*    A config that needs an entry queue and has intervalSec null      */
/*    REFUSES — the 2K26 EntranceInterval comes from the decode only.  */
/* ------------------------------------------------------------------ */
var MATCH_CONFIGS = {
  'triple-threat':   { roster: 3, live: 3, win: 'first-fall', pin: true, sub: true, overTop: false, tag: false },
  'fatal-4-way':     { roster: 4, live: 4, win: 'first-fall', pin: true, sub: true, overTop: false, tag: false },
  '6-way':           { roster: 6, live: 6, win: 'first-fall', pin: true, sub: true, overTop: false, tag: false },
  '8-way':           { roster: 8, live: 8, win: 'first-fall', pin: true, sub: true, overTop: false, tag: false },
  'battle-royal':    { roster: 8, live: 8, win: 'last-standing', pin: false, sub: false, overTop: true, tag: false },
  'royal-rumble-30': { roster: 30, live: 6, win: 'last-standing', pin: false, sub: false, overTop: true, tag: false, skin: 'rumble', starters: 2 },
  'elimination-chamber': { roster: 6, live: 6, win: 'elimination', pin: true, sub: true, overTop: false, tag: false, skin: 'chamber', starters: 2 },
  'wargames-3v3':    { roster: 6, live: 6, win: 'first-fall', pin: true, sub: true, overTop: false, tag: true, skin: 'wargames', starters: 2 },
  'wargames-4v4':    { roster: 8, live: 8, win: 'first-fall', pin: true, sub: true, overTop: false, tag: true, skin: 'wargames', starters: 2 },
  'gauntlet':        { roster: 8, live: 2, win: 'elimination', pin: true, sub: true, overTop: false, tag: false, skin: 'gauntlet', starters: 2 },
  'tornado-tag-2v2': { roster: 4, live: 4, win: 'first-fall', pin: true, sub: true, overTop: false, tag: true, tornado: true },
  'tornado-tag-3v3': { roster: 6, live: 6, win: 'first-fall', pin: true, sub: true, overTop: false, tag: true, tornado: true },
  'tag-3v3':         { roster: 6, live: 2, win: 'first-fall', pin: true, sub: true, overTop: false, tag: true },
  'tag-4v4':         { roster: 8, live: 2, win: 'first-fall', pin: true, sub: true, overTop: false, tag: true },
  'handicap-1v2':    { roster: 3, live: 3, win: 'first-fall', pin: true, sub: true, overTop: false, tag: true, handicap: true },
  'handicap-1v3':    { roster: 4, live: 4, win: 'first-fall', pin: true, sub: true, overTop: false, tag: true, handicap: true },
  'multi-man-lms':   { roster: 4, live: 4, win: 'last-standing', pin: false, sub: false, overTop: false, tag: false, lmsCountTo: null /* REQUIRED: pending decode */ }
};
function createLiveMatch(engines, fighters, config){
  if (!engines || !engines.createMultiMan) return refuse('BANNON_MATCH_ENGINES required — this brick extends it, it does not re-implement multi-man');
  config = config || {};
  var preset = MATCH_CONFIGS[config.type];
  if (!preset) return refuse('unknown match type ' + config.type + ' — see MATCH_CONFIGS');
  var cfg = {};
  Object.keys(preset).forEach(function(k){ cfg[k] = preset[k]; });
  Object.keys(config).forEach(function(k){ cfg[k] = config[k]; });
  if (cfg.type === 'multi-man-lms') {
    var blocked = need(cfg.lmsCountTo, 'LMS count (10-count value, pending decode)');
    if (blocked) return refuse(blocked);
  }
  var mode = cfg.tag ? 'tag' : 'ffa';
  var mm = engines.createMultiMan(fighters, mode, { maxActive: cfg.live, entryQueue: !!cfg.skin });
  if (!mm.ok) return mm;
  var queue = null;
  if (cfg.skin) {
    var qb = need(cfg.intervalSec, 'EntranceInterval for ' + cfg.skin);
    if (qb) return refuse(qb);
    var q = engines.createEntryQueue(fighters, cfg.skin, cfg.intervalSec,
      { starters: cfg.starters || 2, teamAdvantage: cfg.teamAdvantage || null });
    if (!q.ok) return q;
    queue = q.queue;
  }
  var match = {
    type: cfg.type, cfg: cfg, engines: engines,
    multiMan: mm.state, queue: queue,
    pins: [], subs: [], eliminationOrder: [],
    comebacks: {}, momentums: {},
    aggressor: {}, /* victimId -> last damager id */
    interference: [], refBlindUntil: 0,
    winner: null, done: false, elapsedSec: 0,
    events: []
  };
  fighters.forEach(function(f){
    match.comebacks[f.id] = createComeback(f.id).comeback;
    match.momentums[f.id] = createMomentum(f.id).momentum;
  });
  return { ok:true, live:false, sim:true, match: match,
    note:'SIM shape only until the live playMatch tick hook lands' };
}
function matchLog(match, event){
  match.events.push(event);
  if (match.events.length > 500) match.events.shift();
  return match.events.length;
}
function recordElimination(match, fighterId, byId, how){
  /* ONE elimination path for every match type: record order first,
     then delegate the roster mutation to engines.eliminate. The
     order log is the source of truth for "who eliminated whom, in
     what order" — Rumble/Chamber/Gauntlet all read it. */
  var res = match.engines.eliminate(match.multiMan, fighterId, how);
  if (!res.ok) return res;
  match.eliminationOrder.push({ order: match.eliminationOrder.length + 1,
    fighterId: fighterId, byId: byId || null, how: how || 'pin',
    atSec: match.elapsedSec });
  matchLog(match, { t:'elimination', fighter: fighterId, by: byId, how: how });
  if (res.winner) { match.winner = res.winner; match.done = true; }
  if (match.queue && match.queue.skin === 'rumble' && !match.done) {
    /* Rumble: elimination releases the next entrant immediately in
       the AKI model (next enters on elimination); the timed model
       releases on the interval via queueTick. Both are supported:
       queueEliminate handles the on-elimination release. */
    var qe = match.engines.queueEliminate(match.queue, fighterId, how);
    if (qe.ok && qe.entered) matchLog(match, { t:'entrant', fighter: qe.entered.id });
    if (qe.ok && qe.winner) { match.winner = qe.winner; match.done = true; }
  }
  return { ok:true, eliminationOrder: match.eliminationOrder, winner: match.winner, done: match.done };
}
function pinAttempt(match, attackerId, victimId){
  if (!match.cfg.pin) return refuse('pins disabled in ' + match.type);
  var legal = match.multiMan.legal;
  if (match.cfg.tag && !match.cfg.tornado && !legal[attackerId])
    return refuse(attackerId + ' is not the legal man');
  if (match.multiMan.active.findIndex(function(f){ return f.id === victimId; }) < 0)
    return refuse(victimId + ' is not active');
  var pin = { id: 'pin-' + match.pins.length + '-' + match.elapsedSec,
    attacker: attackerId, victim: victimId, count: 0, brokenBy: null, atSec: match.elapsedSec };
  match.pins.push(pin);
  matchLog(match, { t:'pin-attempt', pin: pin.id, attacker: attackerId, victim: victimId });
  return { ok:true, pin: pin };
}
function pinCountTick(match, pinId){
  var pin = null;
  match.pins.forEach(function(p){ if (p.id === pinId) pin = p; });
  if (!pin) return refuse('unknown pin ' + pinId);
  if (pin.brokenBy) return { ok:true, pin: pin, broken: true };
  pin.count++;
  matchLog(match, { t:'pin-count', pin: pin.id, count: pin.count });
  if (pin.count < 3) return { ok:true, pin: pin };
  /* Count of 3: resolve by win mode. First-fall ends the match;
     elimination removes the victim and the match continues. */
  if (match.cfg.win === 'first-fall') {
    match.winner = { fighterId: pin.attacker, by: 'pin', victim: pin.victim };
    match.done = true;
    return { ok:true, pin: pin, winner: match.winner, done: true };
  }
  if (match.cfg.win === 'elimination') {
    var el = recordElimination(match, pin.victim, pin.attacker, 'pin');
    return { ok:true, pin: pin, eliminated: pin.victim, winner: el.winner, done: el.done };
  }
  return refuse('pinfall cannot end a ' + match.cfg.win + ' match — resolve via recordElimination');
}
function pinBreakup(match, pinId, breakerId){
  /* ANY active fighter who is neither the attacker nor the victim
     can break up a pin — in multi-man the breakup is the whole game.
     The breaker must be active; the ref-blind window (manager
     distraction) does not stop a breakup, it only stops DQ calls. */
  var pin = null;
  match.pins.forEach(function(p){ if (p.id === pinId) pin = p; });
  if (!pin) return refuse('unknown pin ' + pinId);
  if (breakerId === pin.attacker || breakerId === pin.victim)
    return refuse('attacker/victim cannot break up their own pin');
  if (match.multiMan.active.findIndex(function(f){ return f.id === breakerId; }) < 0)
    return refuse(breakerId + ' is not active');
  pin.brokenBy = breakerId;
  matchLog(match, { t:'pin-breakup', pin: pin.id, by: breakerId, count: pin.count });
  return { ok:true, pin: pin };
}
function subAttempt(match, attackerId, victimId){
  if (!match.cfg.sub) return refuse('submissions disabled in ' + match.type);
  var sub = { id: 'sub-' + match.subs.length + '-' + match.elapsedSec,
    attacker: attackerId, victim: victimId, escape: 0, brokenBy: null };
  match.subs.push(sub);
  matchLog(match, { t:'sub-attempt', sub: sub.id, attacker: attackerId, victim: victimId });
  return { ok:true, sub: sub };
}
function subTick(match, subId, victimEscapeGain){
  /* Escape meter 0..100; a third-party strike breaks the hold
     (subBreak). Tap-out at escape 0 after the hold is locked —
     caller drives the meter; this function only resolves. */
  var sub = null;
  match.subs.forEach(function(s){ if (s.id === subId) sub = s; });
  if (!sub) return refuse('unknown sub ' + subId);
  if (sub.brokenBy) return { ok:true, sub: sub, broken: true };
  sub.escape = Math.max(0, Math.min(100, sub.escape + (victimEscapeGain || 0)));
  if (sub.escape >= 100) return { ok:true, sub: sub, escaped: true };
  return { ok:true, sub: sub };
}
function subBreak(match, subId, breakerId){
  var sub = null;
  match.subs.forEach(function(s){ if (s.id === subId) sub = s; });
  if (!sub) return refuse('unknown sub ' + subId);
  if (breakerId === sub.attacker || breakerId === sub.victim)
    return refuse('attacker/victim cannot break their own submission');
  sub.brokenBy = breakerId;
  matchLog(match, { t:'sub-break', sub: sub.id, by: breakerId });
  return { ok:true, sub: sub };
}
function subTapOut(match, subId){
  var sub = null;
  match.subs.forEach(function(s){ if (s.id === subId) sub = s; });
  if (!sub) return refuse('unknown sub ' + subId);
  if (match.cfg.win === 'first-fall') {
    match.winner = { fighterId: sub.attacker, by: 'submission', victim: sub.victim };
    match.done = true;
    return { ok:true, sub: sub, winner: match.winner, done: true };
  }
  if (match.cfg.win === 'elimination') {
    var el = recordElimination(match, sub.victim, sub.attacker, 'submission');
    return { ok:true, sub: sub, eliminated: sub.victim, winner: el.winner, done: el.done };
  }
  return refuse('submission cannot end a ' + match.cfg.win + ' match');
}
function overTopElimination(match, fighterId, position, ropeTopY){
  /* Delegates to engines.overTheTopCheck; on a hit, records the
     elimination (with order) instead of leaving it as a bare boolean.
     Apron-save: position.onApron === true means the fighter caught
     the apron — NOT eliminated (2K Rumble rule, televised rule). */
  if (!match.cfg.overTop) return refuse('over-the-top elimination is off in ' + match.type);
  if (position && position.onApron) return { ok:true, eliminated:false, reason:'apron save' };
  var chk = match.engines.overTheTopCheck(fighterId, position, ropeTopY);
  if (!chk.ok) return chk;
  if (!chk.eliminated) return { ok:true, eliminated:false };
  var byId = match.aggressor[fighterId] || null;
  return recordElimination(match, fighterId, byId, 'over-the-top');
}
function hotTag(match, outId, inId, nowSec){
  /* Tag + hot-tag comeback: a partner tagged in while their comeback
     meter is full is instantly READY (no health gate for the tag-in
     window) — the classic hot-tag pop. Window: 8s BANNON DESIGN. */
  var res = match.engines.tagIn(match.multiMan, outId, inId);
  if (!res.ok) return res;
  var cb = match.comebacks[inId];
  if (cb && cb.meter >= 100 && cb.state === 'idle') {
    cb.state = 'ready';
    cb.hotTagUntil = nowSec + DESIGN.hotTagWindowSec;
    matchLog(match, { t:'hot-tag-comeback-ready', fighter: inId });
  }
  return { ok:true, legal: res.legal, hotTagReady: !!(cb && cb.state === 'ready') };
}
function matchTick(match, dtSec, ctx){
  /* Per-tick driver. ctx: { positions, nowSec } — positions are
     {fighterId:{x,z,zone}} from the live engine; this brick never
     invents positions. Advances: clock, comeback cooldowns/payoffs,
     momentum decay, entry queue (timed releases). */
  ctx = ctx || {};
  match.elapsedSec += dtSec;
  var nowSec = ctx.nowSec != null ? ctx.nowSec : match.elapsedSec;
  Object.keys(match.comebacks).forEach(function(id){ comebackTick(match.comebacks[id], nowSec); });
  Object.keys(match.momentums).forEach(function(id){
    var active = match.multiMan.active.some(function(f){ return f.id === id; });
    momentumTick(match.momentums[id], dtSec, active);
  });
  if (match.queue) {
    var entered = match.engines.queueTick(match.queue, match.elapsedSec, function(next){
      matchLog(match, { t:'entrant', fighter: next.id });
    });
    /* queueTick's released list is the timed-release path; the
       on-elimination path lives in recordElimination. */
    if (entered && entered.length) {
      entered.forEach(function(n){
        if (match.multiMan.active.findIndex(function(f){ return f.id === n.id; }) < 0)
          match.multiMan.active.push(n);
      });
    }
    if (match.queue.done && match.multiMan.active.length === 1 && !match.done) {
      match.winner = match.multiMan.active[0]; match.done = true;
    }
  }
  return { ok:true, elapsedSec: match.elapsedSec, done: match.done, winner: match.winner };
}

/* ------------------------------------------------------------------ */
/* 4. AI targeting — weighted pick, no hard-coded "attack the player". */
/*    ctx: { positions:{id:{x,z}}, health:{id:0..1}, rivalries:        */
/*    {fighterId:[rivalIds]}, lastDamager:{victimId:attackerId} }      */
/*    Weights are BANNON DESIGN, overridable via opts.weights.        */
/* ------------------------------------------------------------------ */
function aiPickTarget(match, fighterId, ctx, opts){
  opts = opts || {};
  var w = opts.weights || {};
  var W_NEAREST = (w.nearest != null ? w.nearest : 30);
  var W_WEAKEST = (w.weakest != null ? w.weakest : 25);
  var W_AGGRESSOR = (w.aggressor != null ? w.aggressor : 20);
  var W_GRUDGE = (w.grudge != null ? w.grudge : 25);
  var W_LEGAL = (w.legal != null ? w.legal : 15);
  var P_PILEON = (w.pileOn != null ? w.pileOn : -20); /* per extra attacker already on them */
  var P_DOWN = (w.down != null ? w.down : -10);       /* don't farm a long-down body */
  ctx = ctx || {};
  var positions = ctx.positions || {};
  var health = ctx.health || {};
  var me = positions[fighterId] || { x: 0, z: 0 };
  var myTeam = null;
  match.multiMan.fighters.forEach(function(f){ if (f.id === fighterId) myTeam = f.team; });
  var scored = [];
  match.multiMan.active.forEach(function(f){
    if (f.id === fighterId) return;
    if (myTeam != null && f.team === myTeam) return; /* never target own team */
    var score = 0, why = [];
    var p = positions[f.id] || { x: 0, z: 0 };
    var d = Math.sqrt(Math.pow(p.x - me.x, 2) + Math.pow(p.z - me.z, 2));
    score += Math.max(0, W_NEAREST - d); if (d < 3) why.push('nearest');
    var hp = (health[f.id] != null ? health[f.id] : 1);
    score += (1 - hp) * W_WEAKEST; if (hp <= 0.35) why.push('weakest');
    if (ctx.lastDamager && ctx.lastDamager[fighterId] === f.id) { score += W_AGGRESSOR; why.push('aggressor'); }
    if (ctx.rivalries && ctx.rivalries[fighterId] && ctx.rivalries[fighterId].indexOf(f.id) >= 0) { score += W_GRUDGE; why.push('grudge'); }
    if (match.multiMan.legal && match.multiMan.legal[f.id]) { score += W_LEGAL; why.push('legal-man'); }
    var attackersOn = 0;
    if (ctx.targeting) Object.keys(ctx.targeting).forEach(function(a){
      if (a !== fighterId && ctx.targeting[a] === f.id) attackersOn++;
    });
    if (attackersOn >= 1) { score += P_PILEON * attackersOn; why.push('pile-on-avoid'); }
    if (ctx.downSince && ctx.downSince[f.id] && (match.elapsedSec - ctx.downSince[f.id]) > 5) { score += P_DOWN; why.push('long-down'); }
    scored.push({ id: f.id, score: score, why: why });
  });
  scored.sort(function(a, b){ return b.score - a.score; });
  return { ok:true, ranked: scored, pick: scored[0] || null };
}

/* ------------------------------------------------------------------ */
/* 5. Camera — focus director as pure logic. The caller owns the       */
/*    actual camera; this returns WHO to frame and WHEN to cut.        */
/* ------------------------------------------------------------------ */
function cameraFocus(match, lastEvent){
  /* Priority: (1) pin count 2+ / finisher / comeback payoff /
     elimination / entrant arrival — CUT to it. (2) Otherwise frame
     the centroid fight: the active fighter with the most recent
     damage event, plus their current target. In Rumble/Chamber the
     latest entrant gets a 3s focus window on arrival. */
  var focus = { focusIds: [], reason: 'idle', cut: false };
  if (!lastEvent) {
    var first = match.multiMan.active[0];
    if (first) focus.focusIds = [first.id];
    focus.reason = 'match-start';
    return { ok:true, focus: focus };
  }
  switch (lastEvent.t) {
    case 'pin-count':
      focus.focusIds = [lastEvent.attacker, lastEvent.victim];
      focus.reason = 'pin-count-' + lastEvent.count;
      focus.cut = lastEvent.count >= 2;
      break;
    case 'finisher':
    case 'comeback-payoff':
      focus.focusIds = [lastEvent.fighter];
      focus.reason = lastEvent.t;
      focus.cut = true;
      break;
    case 'elimination':
      focus.focusIds = [lastEvent.fighter];
      focus.reason = 'elimination';
      focus.cut = true;
      break;
    case 'entrant':
      focus.focusIds = [lastEvent.fighter];
      focus.reason = 'entrant-arrival';
      focus.cut = true;
      focus.holdSec = 3;
      break;
    case 'run-in':
      focus.focusIds = [lastEvent.entrant];
      focus.reason = 'run-in';
      focus.cut = true;
      break;
    default: {
      var a = match.aggressor[lastEvent.victim] || lastEvent.attacker;
      focus.focusIds = [lastEvent.victim, a].filter(function(x){ return !!x; });
      focus.reason = 'latest-action';
      focus.cut = false;
    }
  }
  return { ok:true, focus: focus };
}

/* ------------------------------------------------------------------ */
/* 6. Interference — run-ins, manager distraction, ref ejection.       */
/*    2K gates Run-In to 1v1 ONLY. Bannon does not: a run-in can      */
/*    happen in any match size. The run-in fighter is a NON-LEGAL     */
/*    interferer: they can attack, cannot win, cannot be pinned, and  */
/*    the ref can eject them once spotted.                             */
/* ------------------------------------------------------------------ */
function createRunInPool(opts){
  opts = opts || {};
  return { ok:true, pool:{
    allies: (opts.allies || []).slice(),
    rivals: (opts.rivals || []).slice(),
    managers: (opts.managers || []).slice(),
    used: []
  }};
}
function runInCheck(match, pool, trigger, opts){
  /* trigger: { allyInDangerId, healthPct, titleMatch, grudge, byId }
     Fires when: an ally is at/below danger health, OR a grudge/title
     trigger is set. One run-in per fighter per match (pool.used). */
  opts = opts || {};
  var danger = (opts.dangerHealth != null ? opts.dangerHealth : DESIGN.runInDangerHealth);
  if (match.done) return { ok:true, runIn:false, reason:'match over' };
  var entrant = null, purpose = null;
  if (trigger.allyInDangerId && trigger.healthPct != null && trigger.healthPct <= danger) {
    entrant = pool.allies[0] || null; purpose = 'save';
  } else if (trigger.grudge && pool.rivals.length) {
    entrant = pool.rivals[0]; purpose = 'attack';
  } else if (trigger.titleMatch && pool.allies.length && trigger.allyInDangerId) {
    entrant = pool.allies[0]; purpose = 'save-title';
  }
  if (!entrant) return { ok:true, runIn:false, reason:'no trigger / no one in the pool' };
  if (pool.used.indexOf(entrant) >= 0) return { ok:true, runIn:false, reason: entrant + ' already ran in once' };
  pool.used.push(entrant);
  match.interference.push({ entrant: entrant, purpose: purpose, atSec: match.elapsedSec, ejected: false });
  matchLog(match, { t:'run-in', entrant: entrant, purpose: purpose });
  return { ok:true, runIn:true, entrant: entrant, purpose: purpose,
    legal:false, note:'interferer cannot win or be pinned; ref may eject' };
}
function runInEject(match, entrant, spotted){
  /* Ref ejection: only once spotted. spotted=false = ref hasn't seen
     them yet, ejection fails (they stay). This is the counter-play
     to run-ins: keep the ref busy, or get caught. */
  var rec = null;
  match.interference.forEach(function(r){ if (r.entrant === entrant) rec = r; });
  if (!rec) return refuse(entrant + ' is not an active interferer');
  if (!spotted) return { ok:true, ejected:false, reason:'ref has not spotted the interference' };
  rec.ejected = true;
  matchLog(match, { t:'run-in-ejected', entrant: entrant });
  return { ok:true, ejected:true };
}
function managerDistract(match, managerId, nowSec, durationSec){
  /* Manager distraction: the ref is blind for durationSec. During
     the blind window DQ-risk moves (low blow, weapon, interference
     strikes) do not trigger a DQ — dqCheck() consults refBlindUntil.
     It does NOT stop pin breakups: a breakup is a wrestler's act,
     not the ref's. Duration is a BANNON DESIGN default (6s). */
  var dur = durationSec != null ? durationSec : 6;
  match.refBlindUntil = nowSec + dur;
  matchLog(match, { t:'manager-distract', manager: managerId, blindUntil: match.refBlindUntil });
  return { ok:true, refBlindUntil: match.refBlindUntil };
}
function dqCheck(match, fighterId, move, nowSec){
  /* DQ-risk moves: low-blow, weapon, outside-interference. If the
     ref is blind (manager distraction / run-in chaos) the DQ does
     not fire — it is recorded as unseen instead. DQ only exists in
     matches where the config enables it; most multi-man types in 2K
     run no-DQ by default, and Bannon follows: dqEnabled is a config
     flag, default false for multi-man. */
  var dqRisk = ['low-blow', 'weapon', 'outside-attack'].indexOf(move) >= 0;
  if (!dqRisk) return { ok:true, dq:false };
  if (!match.cfg.dqEnabled) return { ok:true, dq:false, reason:'no-DQ match' };
  if (nowSec < match.refBlindUntil) {
    matchLog(match, { t:'dq-unseen', fighter: fighterId, move: move });
    return { ok:true, dq:false, reason:'ref blind — DQ unseen' };
  }
  matchLog(match, { t:'dq', fighter: fighterId, move: move });
  return { ok:true, dq:true, fighter: fighterId };
}

/* ------------------------------------------------------------------ */
/* 7. Double-teams + team OMGs. Free-form first, named OMGs on top.   */
/*    Free-form: ANY two allied fighters adjacent to a victim can      */
/*    double-team — it is a system, not a fixed move list. Named      */
/*    OMGs are the finishers: Double Finisher (2 stocks), Triple      */
/*    Powerbomb (3 allies, Shield-style), Corner Stampede (2, victim  */
/*    cornered, continuous stomps — New Day Unicorn Stampede style).   */
/*    Finisher stocks are passed in by the caller (live engine owns    */
/*    stock); this brick only validates and returns the cost.          */
/* ------------------------------------------------------------------ */
var DOUBLE_TEAM_MOVES = {
  'free-form-double': { participants: 2, victimState: 'any', finisherEach: 0,
    desc: 'any two allies, both adjacent to the victim — generic double-team strike/grapple' },
  'double-finisher': { participants: 2, victimState: 'standing-or-down', finisherEach: 1,
    desc: 'finish two people at once / both partners hit their finisher on one victim (2K Double Finisher)' },
  'triple-powerbomb': { participants: 3, victimState: 'standing', finisherEach: 1,
    desc: 'powerbomb with the help of two allies (2K Triple Powerbomb 1/2, Shield-style)' },
  'corner-stampede': { participants: 2, victimState: 'corner', finisherEach: 0, durationSec: 6,
    desc: 'continuously stomp a cornered opponent (2K Unicorn Stampede, New Day-style)' },
  'double-team-suplex': { participants: 2, victimState: 'standing', finisherEach: 0,
    desc: 'paired suplex — needs J_Opponent paired clip (gap C-4)' }
};
function allies(match, aId, bId){
  var fa = null, fb = null;
  match.multiMan.fighters.forEach(function(f){ if (f.id === aId) fa = f; if (f.id === bId) fb = f; });
  if (!fa || !fb) return false;
  if (fa.team != null && fa.team === fb.team) return true;
  /* FFA temporary alliance: caller passes match.tempAlliances as
     [[idA, idB]] pairs; without one, FFA fighters are not allies. */
  if (match.tempAlliances) return match.tempAlliances.some(function(pair){
    return (pair[0] === aId && pair[1] === bId) || (pair[0] === bId && pair[1] === aId);
  });
  return false;
}
function freeFormDoubleTeam(match, aId, bId, victimId, ctx){
  /* Both allies, both active, both adjacent to the victim (positions
     from the caller — this brick never invents a distance), victim
     active. Returns the generic double-team; the caller picks the
     clip. In tag mode both must be on the same team; in Tornado both
     are legal by definition. */
  ctx = ctx || {};
  if (!allies(match, aId, bId)) return refuse(aId + ' and ' + bId + ' are not allies');
  var active = match.multiMan.active.map(function(f){ return f.id; });
  if (active.indexOf(aId) < 0 || active.indexOf(bId) < 0 || active.indexOf(victimId) < 0)
    return refuse('double-team needs all three fighters active');
  if (ctx.positions) {
    var pa = ctx.positions[aId], pb = ctx.positions[bId], pv = ctx.positions[victimId];
    if (!pa || !pb || !pv) return refuse('positions required for adjacency check');
    var da = Math.sqrt(Math.pow(pa.x - pv.x, 2) + Math.pow(pa.z - pv.z, 2));
    var db = Math.sqrt(Math.pow(pb.x - pv.x, 2) + Math.pow(pb.z - pv.z, 2));
    var reach = (ctx.reach != null ? ctx.reach : 2.0);
    if (da > reach || db > reach) return refuse('not adjacent to victim (reach ' + reach + 'm)');
  }
  matchLog(match, { t:'double-team', by: [aId, bId], victim: victimId, move: 'free-form-double' });
  return { ok:true, move: 'free-form-double', participants: [aId, bId], victim: victimId, cost: { finisherEach: 0 } };
}
function teamOmgAttempt(match, moveId, participantIds, victimId, stocks){
  /* stocks: {fighterId: finisherStock} from the live engine. Validates
     participant count, alliance, victim state (caller passes
     victimState), and that EACH participant can pay finisherEach.
     Returns the cost to deduct — the caller deducts it. */
  var move = DOUBLE_TEAM_MOVES[moveId];
  if (!move) return refuse('unknown team OMG ' + moveId);
  if (!participantIds || participantIds.length !== move.participants)
    return refuse(moveId + ' needs exactly ' + move.participants + ' participants');
  for (var i = 1; i < participantIds.length; i++)
    if (!allies(match, participantIds[0], participantIds[i]))
      return refuse('all OMG participants must be allies');
  stocks = stocks || {};
  for (var j = 0; j < participantIds.length; j++) {
    var s = stocks[participantIds[j]] || 0;
    if (s < move.finisherEach)
      return refuse(participantIds[j] + ' lacks the finisher stock for ' + moveId + ' (needs ' + move.finisherEach + ', has ' + s + ')');
  }
  var cost = {};
  participantIds.forEach(function(id){ cost[id] = move.finisherEach; });
  matchLog(match, { t:'team-omg', move: moveId, by: participantIds.slice(), victim: victimId });
  return { ok:true, move: moveId, participants: participantIds.slice(), victim: victimId,
    cost: cost, durationSec: move.durationSec || null };
}

/* ------------------------------------------------------------------ */
/* 8. Self-test — headless harness. Run with node (see lane report).   */
/* ------------------------------------------------------------------ */
function selfTest(){
  var lines = [], pass = 0, fail = 0;
  function check(name, cond, extra){
    if (cond) { pass++; lines.push('PASS ' + name); }
    else { fail++; lines.push('FAIL ' + name + (extra ? ' — ' + extra : '')); }
  }
  var E = (typeof window !== 'undefined' && window.BANNON_MATCH_ENGINES) ? window.BANNON_MATCH_ENGINES : null;
  if (!E) { try { E = require('/home/hatch/workspace/bannon-wiring-weapons-cages-mitb/BANNON_MATCH_ENGINES.js'); } catch (e) { E = null; } }
  if (!E) {
    /* Engines brick is an .html file; the harness extracts its <script>
       and evals it — see the lane report for the exact command. */
    return { pass: 0, fail: 1, lines: ['FAIL engines brick not loaded — run the harness from the lane report'] };
  }
  var fighters = [
    { id: 'A', team: null, name: 'A' }, { id: 'B', team: null, name: 'B' },
    { id: 'C', team: null, name: 'C' }, { id: 'D', team: null, name: 'D' }
  ];
  var lm = createLiveMatch(E, fighters, { type: 'fatal-4-way' });
  check('fatal-4-way creates', lm.ok === true, lm.reason);
  var m = lm.match;
  check('4 active, all legal in FFA', m.multiMan.active.length === 4 && m.multiMan.legal.A && m.multiMan.legal.D);
  /* Comeback: fill meter by taking damage, arm at low health. */
  var cb = m.comebacks.A;
  comebackDamageTaken(cb, 200, 0);
  check('meter fills from damage taken', cb.meter >= 100, 'meter=' + cb.meter);
  var hc = comebackHealthCheck(cb, 0.30, 0);
  check('ready at <=40% health + full meter', hc.ready === true && cb.state === 'ready');
  var st = comebackStart(cb, 'B', null, 0);
  check('sequence starts (generic — flagged)', st.ok === true && cb.genericSequence === true);
  var b1 = comebackBeat(cb, { prompt: 'strike' }, 0.5);
  check('beat 1 advances', b1.ok === true && cb.beatIndex === 1, JSON.stringify(b1));
  var intr = comebackInterrupt(cb, 'C', 1.0, {}, 'third-party-strike');
  check('third party interrupts sequence', intr.ok === true && cb.state === 'cooldown' && cb.meter === 0);
  check('interrupter recorded', cb.lastEvent === 'interrupted-by-C');
  var ci = comebackCanInterrupt(cb, 'D', { active: ['A', 'B', 'C', 'D'] });
  check('no interrupt when no sequence', ci.can === false);
  /* Re-earn after cooldown (the anti-2K point: not once-per-match). */
  comebackTick(cb, 25);
  check('cooldown expires -> idle', cb.state === 'idle');
  cb.meter = 100;
  comebackHealthCheck(cb, 0.25, 25);
  comebackStart(cb, 'B', [{ prompt: 'strike', windowSec: 1.6 }, { prompt: 'strike', windowSec: 1.6 }, { prompt: 'signature', windowSec: 1.6 }], 25);
  comebackBeat(cb, { prompt: 'strike' }, 25.5);
  comebackBeat(cb, { prompt: 'strike' }, 26.0);
  var fin = comebackBeat(cb, { prompt: 'signature' }, 26.5);
  check('full sequence completes -> payoff', fin.ok === true && fin.completed === true && cb.state === 'payoff');
  check('payoff grants +1 finisher stock', fin.payoff && fin.payoff.finisherStockPlus === 1);
  /* Pin + breakup in multi-man. */
  var pa = pinAttempt(m, 'B', 'A');
  check('pin attempt opens', pa.ok === true);
  pinCountTick(m, pa.pin.id);
  pinCountTick(m, pa.pin.id);
  var br = pinBreakup(m, pa.pin.id, 'C');
  check('third party breaks up pin', br.ok === true && pa.pin.brokenBy === 'C');
  var pc = pinCountTick(m, pa.pin.id);
  check('broken pin does not resolve', pc.broken === true && !m.done);
  /* First-fall win. */
  var pa2 = pinAttempt(m, 'B', 'D');
  pinCountTick(m, pa2.pin.id); pinCountTick(m, pa2.pin.id);
  var win = pinCountTick(m, pa2.pin.id);
  check('first-fall pin ends match', win.done === true && m.winner && m.winner.fighterId === 'B');
  /* Elimination order (fresh match, elimination win mode). */
  var lm2 = createLiveMatch(E, fighters, { type: 'elimination-chamber', intervalSec: 300 });
  check('chamber creates with decoded interval', lm2.ok === true, lm2.reason);
  var m2 = lm2.match;
  var el = recordElimination(m2, 'C', 'A', 'pin');
  check('elimination logged in order', el.ok === true && m2.eliminationOrder.length === 1 && m2.eliminationOrder[0].fighterId === 'C');
  /* Rumble refuses without an interval (2K26 value, not invented). */
  var lm3 = createLiveMatch(E, fighters, { type: 'royal-rumble-30' });
  check('rumble refuses without EntranceInterval', lm3.ok === false && /EntranceInterval/.test(lm3.reason || ''));
  /* AI targeting: weakest + nearest wins, own team excluded. */
  var tagFighters = [
    { id: 'A', team: 'red', name: 'A' }, { id: 'B', team: 'red', name: 'B' },
    { id: 'C', team: 'blue', name: 'C' }, { id: 'D', team: 'blue', name: 'D' }
  ];
  var lm4 = createLiveMatch(E, tagFighters, { type: 'tornado-tag-2v2' });
  var pick = aiPickTarget(lm4.match, 'A', {
    positions: { A: { x: 0, z: 0 }, C: { x: 1, z: 0 }, D: { x: 5, z: 5 } },
    health: { C: 0.2, D: 0.9 }
  });
  check('AI picks nearest+weakest enemy, never own team', pick.ok === true && pick.pick && pick.pick.id === 'C' && !pick.ranked.some(function(r){ return r.id === 'B'; }));
  /* Double-teams + team OMGs. */
  var dt = freeFormDoubleTeam(lm4.match, 'A', 'B', 'C', {
    positions: { A: { x: 0, z: 0 }, B: { x: 0.5, z: 0 }, C: { x: 1, z: 0 } } });
  check('free-form double-team validates', dt.ok === true);
  var omg = teamOmgAttempt(lm4.match, 'double-finisher', ['A', 'B'], 'C', { A: 1, B: 1 });
  check('double finisher costs 1 stock each', omg.ok === true && omg.cost.A === 1 && omg.cost.B === 1);
  var omgFail = teamOmgAttempt(lm4.match, 'double-finisher', ['A', 'B'], 'C', { A: 1, B: 0 });
  check('double finisher refused without stock', omgFail.ok === false);
  /* Run-ins are NOT 1v1-gated. */
  var pool = createRunInPool({ allies: ['E'], rivals: ['F'] }).pool;
  var ri = runInCheck(lm4.match, pool, { allyInDangerId: 'A', healthPct: 0.2 });
  check('run-in fires in a tag match (not 1v1-gated)', ri.ok === true && ri.runIn === true && ri.legal === false);
  var ej = runInEject(lm4.match, 'E', false);
  check('ejection fails while ref has not spotted', ej.ok === true && ej.ejected === false);
  var ej2 = runInEject(lm4.match, 'E', true);
  check('ejection succeeds once spotted', ej2.ok === true && ej2.ejected === true);
  /* Camera cuts on elimination, holds on entrant. */
  var cam = cameraFocus(m2, { t: 'elimination', fighter: 'C' });
  check('camera cuts on elimination', cam.ok === true && cam.focus.cut === true);
  return { pass: pass, fail: fail, lines: lines };
}

var API = {
  DESIGN: DESIGN,
  createComeback: createComeback, comebackDamageTaken: comebackDamageTaken,
  comebackHealthCheck: comebackHealthCheck, comebackStart: comebackStart,
  comebackBeat: comebackBeat, comebackComplete: comebackComplete,
  comebackInterrupt: comebackInterrupt, comebackTick: comebackTick,
  comebackCanInterrupt: comebackCanInterrupt, comebackEligibleInMatch: comebackEligibleInMatch,
  createMomentum: createMomentum, momentumGain: momentumGain,
  momentumTick: momentumTick, momentumDamageMult: momentumDamageMult,
  MATCH_CONFIGS: MATCH_CONFIGS, createLiveMatch: createLiveMatch,
  recordElimination: recordElimination,
  pinAttempt: pinAttempt, pinCountTick: pinCountTick, pinBreakup: pinBreakup,
  subAttempt: subAttempt, subTick: subTick, subBreak: subBreak, subTapOut: subTapOut,
  overTopElimination: overTopElimination, hotTag: hotTag, matchTick: matchTick,
  aiPickTarget: aiPickTarget, cameraFocus: cameraFocus,
  createRunInPool: createRunInPool, runInCheck: runInCheck,
  runInEject: runInEject, managerDistract: managerDistract, dqCheck: dqCheck,
  DOUBLE_TEAM_MOVES: DOUBLE_TEAM_MOVES,
  freeFormDoubleTeam: freeFormDoubleTeam, teamOmgAttempt: teamOmgAttempt,
  allies: allies, selfTest: selfTest
};
if (typeof window !== 'undefined') window.BANNON_COMEBACKS_MULTIMAN = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
