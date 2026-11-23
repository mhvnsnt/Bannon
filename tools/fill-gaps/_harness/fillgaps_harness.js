/* Headless harness for BANNON_FILL_GAPS_WIRING (2026-11-22).
   Run: node fillgaps_harness.js — no browser, no repo, no decoder.
   Stubs stand in for the diving + comebacks bricks and the clip player.
   A refusal is a PASS when the test expects a refusal: the never-generic
   rule means "held, nothing played" is the correct outcome pre-decode. */
'use strict';
const W = require('./fillgaps_wiring.js');
let pass = 0, fail = 0;
function check(name, cond, extra) {
  if (cond) { pass++; console.log('PASS ' + name); }
  else { fail++; console.log('FAIL ' + name + (extra ? ' :: ' + extra : '')); }
}

/* 1. Resolver refuses an undecoded clip. */
const resolver = W.createClipResolver();
let r = resolver.resolve('coup_de_grace_2', {});
check('1 resolver refuses undecoded Coup De Grace', r.ok === false && /NOT decoded/.test(r.reason), JSON.stringify(r));

/* 2. registerDecoded refuses without exact-bit-consumption proof. */
r = resolver.registerDecoded('coup_de_grace_2', '45139a000', { frames: 345, tracks: 73, role: 'attacker', fkChecked: true, jsonHash: 'deadbeef' });
check('2 registerDecoded refuses without bit-consumption proof', r.ok === false, JSON.stringify(r));

/* 3. registerDecoded refuses on frame mismatch vs Adef. */
r = resolver.registerDecoded('coup_de_grace_2', '45139a000', { frames: 344, tracks: 73, role: 'attacker', fkChecked: true, bitConsumptionExact: true, jsonHash: 'deadbeef' });
check('3 registerDecoded refuses frame mismatch (344 vs Adef 345)', r.ok === false, JSON.stringify(r));

/* 4. registerDecoded refuses on track mismatch vs header. */
r = resolver.registerDecoded('coup_de_grace_2', '45139a000', { frames: 345, tracks: 64, role: 'attacker', fkChecked: true, bitConsumptionExact: true, jsonHash: 'deadbeef' });
check('4 registerDecoded refuses track mismatch (64 vs header 73)', r.ok === false, JSON.stringify(r));

/* 5. registerDecoded refuses a role not assigned by FK. */
r = resolver.registerDecoded('coup_de_grace_2', '45139a000', { frames: 345, tracks: 73, role: 'attacker', fkChecked: false, bitConsumptionExact: true, jsonHash: 'deadbeef' });
check('5 registerDecoded refuses without FK check', r.ok === false, JSON.stringify(r));

/* 6. Correct proof registers the attacker clip; resolve still refuses
      (no decoded receiver yet, needReceiver:true). */
r = resolver.registerDecoded('coup_de_grace_2', '45139a000', { frames: 345, tracks: 73, role: 'attacker', fkChecked: true, bitConsumptionExact: true, jsonHash: 'a1b2c3d4', impactFrame: 158 });
check('6 registerDecoded accepts correct proof', r.ok === true && r.jsonPath === 'assets/moves/2k26/clips-animit/a1b2c3d4.json', JSON.stringify(r));
r = resolver.resolve('coup_de_grace_2', { needReceiver: true });
check('7 resolve refuses with no decoded receiver (paired move)', r.ok === false && /receiver/.test(r.reason), JSON.stringify(r));
r = resolver.resolve('coup_de_grace_2', {});
check('8 resolve (attacker-only) ok after decode', r.ok === true && r.clipHash === '45139a000' && r.impactFrame === 158, JSON.stringify(r));

/* 9. Register a receiver, then the paired resolve passes. */
r = resolver.registerDecoded('coup_de_grace_2', '45139a040', { frames: 227, tracks: 26, role: 'receiver', fkChecked: true, bitConsumptionExact: true, jsonHash: 'e5f6a7b8' });
check('9 registerDecoded accepts receiver proof (227f/26 tracks)', r.ok === true, JSON.stringify(r));
r = resolver.resolve('coup_de_grace_2', { needReceiver: true });
check('10 paired resolve ok with attacker+receiver', r.ok === true && r.receiver && r.receiver.clipHash === '45139a040', JSON.stringify(r));

/* 11. wireCoupDeGrace gates on decode: fresh resolver -> refused. */
const fresh = W.createClipResolver();
const wg = W.wireCoupDeGrace(fresh, null);
check('11 wireCoupDeGrace refuses pre-decode (gate: decode)', wg.ok === false && wg.gate === 'decode' && wg.record.status === 'draft-gated-on-decode', JSON.stringify(wg));

/* 12. wireCoupDeGrace with decoded resolver + stub diving -> wired draft. */
const fakeDiving = {
  applyDecodedClips: function (m) { this.applied = m; return m; },
  resolveFinisher: function (fighter, spotId) {
    if (!fighter.finisherClipId) return { ok: false, reason: 'no clip', fallback: 'none' };
    return { ok: true, clipId: fighter.finisherClipId, archetype: 'super_stomp' };
  },
  selectTarget: function (f, opps) { return { ok: true, target: opps[0] }; },
  tableBreakCheck: function () { return { throughTable: false }; },
  impact: function (res, sel) { return { ok: true, attacker: res.attacker || 'A' }; },
  afterDiveWinCheck: function () { return { pinPrompt: true }; }
};
const wg2 = W.wireCoupDeGrace(resolver, fakeDiving);
check('12 wireCoupDeGrace wired-draft after decode', wg2.ok === true && wg2.record.status === 'wired-draft' && fakeDiving.applied && fakeDiving.applied.super_stomp === '45139a000', JSON.stringify(wg2));

/* 13. Tick hook pre-decode: trigger held, playClip NEVER called. */
let played = 0;
const hookPre = W.createPlayMatchHook({ diving: fakeDiving, comebacks: null, resolver: fresh, playClip: function () { played++; return { ok: true }; } });
const match = { matchType: 'singles', elapsedSec: 0, fighters: [{ id: 'A', finisherSlot: 'coup_de_grace', finisherClipId: '45139a000', down: false }, { id: 'B', down: true }] };
let t = hookPre.tick(match, 0.016, { triggers: [{ fighterId: 'A', spotId: 'top_rope', moveId: 'coup_de_grace_2' }] });
check('13 tick pre-decode holds trigger, plays nothing', played === 0 && t.events.length === 0 && t.refused.some(function (x) { return /NOT decoded/.test(x); }), JSON.stringify(t));

/* 14. Tick hook post-decode: plays once, records diving-finisher event. */
const hookPost = W.createPlayMatchHook({ diving: fakeDiving, comebacks: null, resolver: resolver, playClip: function () { played++; return { ok: true }; } });
t = hookPost.tick(match, 0.016, { triggers: [{ fighterId: 'A', spotId: 'top_rope', moveId: 'coup_de_grace_2' }] });
check('14 tick post-decode plays clip once + pin prompt', played === 1 && t.events.length === 1 && t.events[0].t === 'diving-finisher' && t.events[0].clipHash === '45139a000' && t.events[0].pinPrompt === true, JSON.stringify(t));

/* 15. Tick hook with no diving brick: held, no generic dive. */
const hookNoDive = W.createPlayMatchHook({ diving: null, comebacks: null, resolver: resolver, playClip: function () { played++; return { ok: true }; } });
t = hookNoDive.tick(match, 0.016, { triggers: [{ fighterId: 'A', spotId: 'top_rope', moveId: 'coup_de_grace_2' }] });
check('15 tick without diving brick holds trigger', played === 1 && t.refused.some(function (x) { return /resolveFinisher missing/.test(x); }), JSON.stringify(t));

/* 16. Gap registry covers every family in the brief. */
const need = ['middle_rope_bomaye', 'vpw2_dives', 'ladder_cage_cell_chamber_launches', 'rumble_chamber_wargames_entry', 'j_opponent_paired', 'runin_ref_clips', 'chain_hold_sub_pin_crawl_carry_weapon', 'idle_walk_run_loops'];
const have = W.GAP_REGISTRY.map(function (g) { return g.id; });
check('16 gap registry lists all 8 gap families', need.every(function (id) { return have.indexOf(id) >= 0; }), have.join(','));

/* 17. Status is honest: nothing live; the test resolver holds 2 decoded. */
const st = W.status(resolver);
check('17 status: live=false, 2 decoded on this resolver', st.live === false && st.clipsDecoded === 2 && st.clipsStaged === 24, JSON.stringify(st));
const st0 = W.status();
check('17b status with no resolver: 0 decoded', st0.clipsDecoded === 0, JSON.stringify(st0));

/* 18. Registry counts: 4 moves, 24 clips, 2 missing-clip notes. */
const moves = resolver.listMoves();
const total = moves.reduce(function (a, m) { return a + m.clips; }, 0);
check('18 registry: 4 moves / 24 clips', moves.length === 4 && total === 24, JSON.stringify(moves));

console.log('\n' + pass + '/' + (pass + fail) + ' PASS');
process.exit(fail ? 1 : 0);
