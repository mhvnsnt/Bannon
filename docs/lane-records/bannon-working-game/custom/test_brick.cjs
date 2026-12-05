// test_brick.cjs — Node smoke test for BANNON_CUSTOM.js (load path + pure logic).
// Stubs the browser/engine globals the brick touches; asserts the hooks arm,
// the helpers behave, and the state machine transitions correctly. This does
// NOT prove in-browser behaviour (the VM playtest does that) — it catches
// reference errors and logic slips before the brick ever ships.
const fs = require('fs'), vm = require('vm'), assert = require('assert');

const brickSrc = fs.readFileSync(__dirname + '/stage/tools/retarget/bricks/BANNON_CUSTOM.js', 'utf8');

// ---- stubs ----
let now = 1000000;
const listeners = {};
const fakeEl = () => ({ style: {}, setAttribute(){}, querySelector(){ return null; },
  addEventListener(){}, getBoundingClientRect(){ return { left:0, top:0, width:100, height:100 }; } });
const jsEl = fakeEl(); jsEl.__customStick = false;

function mockFighter(name, isPlayer){
  return {
    name, isPlayer, state:'idle', ragdoll:false, hp:100, maxHp:100,
    stamina:100, maxStamina:100, momentum:0, rockedT:0, x:0, z:0,
    facing:0, dir:1, _deliverSelfHurt:0,
    isDown(){ return !!(this.ragdoll || this.state==='down' || this.state==='pinnedDown'); },
    opponent(){ return this._opp || null; },
    worldJoint(){ return { x:this.x, y:1.2, z:this.z }; },
    triggerKnockdown(){ this.ragdoll = true; },
    exitRagdollToGetup(){ this.ragdoll=false; this.state='getup'; this.stateTime=0; this.getupStage=0; },
    V: { pelvis:{ impulse(){} }, ftL:{ impulse(){} }, ftR:{ impulse(){} }, haL:{ impulse(){} }, haR:{ impulse(){} } },
  };
}
const p1 = mockFighter('P1', true), p2 = mockFighter('CPU', false);
p1._opp = p2; p2._opp = p1;

const registerHitCalls = [];
const TAUNTS19 = Array.from({length:19}, (_,i)=>({ clip:'TAUNT_'+i, label:'Taunt '+(i+1), crowd:i%2===0, impact:false, engine:'STRIKE_KICK' }));
const baseKit = { up:TAUNTS19[0], left:TAUNTS19[1], right:TAUNTS19[2], down:TAUNTS19[3] };

function Fighter(){}
Fighter.prototype.update = function(){};
Fighter.prototype.exitRagdollToGetup = function(){ this.ragdoll=false; this.state='getup'; this.stateTime=0; this.getupStage=0; };
Fighter.prototype.move2D = function(ix, iz){ this._lastMove = [ix, iz]; };

const sandbox = {
  console, setTimeout, clearTimeout,
  performance: { now: () => now },
  document: { body: { appendChild(){} }, getElementById: (id) => id==='joystick' ? jsEl : null,
              createElementNS: () => fakeEl() },
  THREE: { Vector3: class { set(){ return this; } project(){ return this; } } },
  Fighter,
  fighters: [p1, p2],
  window: null, // filled below (self-ref)
};
sandbox.window = sandbox;   // window === global in the sandbox
sandbox.window.BANNON_TAUNTS = {
  kitOf(f){ if (!f._tauntKit) f._tauntKit = Object.assign({}, baseKit); return f._tauntKit; },
  catalogue(){ return TAUNTS19.slice(); },
};
sandbox.window.performTaunt = function(dir){ sandbox._tauntCalled = dir; };
sandbox.window.__stunMash = function(f){ if (f && f.downTimer > 0){ f.downTimer = Math.max(0, f.downTimer - 0.14); return true; } return false; };
sandbox.window.registerHit = function(atk, move){ registerHitCalls.push([atk.name, move.name]); };
sandbox.window.heldBtns = {};
sandbox.window._runKeyHeld = false;
sandbox.window.addEventListener = function(){};
sandbox.self = sandbox;
vm.createContext(sandbox);
vm.runInContext(brickSrc, sandbox, { filename: 'BANNON_CUSTOM.js' });

const C = sandbox.window.BANNON_CUSTOM;
assert(C, 'BANNON_CUSTOM exported');
const st0 = C.stats();
assert.deepStrictEqual(Object.values(st0.hooks).every(Boolean), true, 'all hooks armed: ' + JSON.stringify(st0.hooks));

// ---- C8: __momGain ----
const mg = sandbox.window.__momGain;
assert.strictEqual(mg({ momentum: 0 }, 10), 15, 'below 50 -> 1.5x');
assert.strictEqual(mg({ momentum: 49 }, 10), 15, '49 -> 1.5x');
assert.strictEqual(mg({ momentum: 50 }, 10), 10, '50 -> 1x');
assert.strictEqual(mg({ momentum: 100 }, 10), 10, '100 -> 1x');
assert.strictEqual(mg({}, 4), 6, 'missing momentum -> treated as 0');

// ---- C3: kit5Of + taunt cycle ----
const k5 = C.kit5Of(p1);
for (const d of ['up','left','right','down']){
  assert.strictEqual(k5[d].length, 5, d + ' has 5 slots');
  assert.strictEqual(k5[d][0], baseKit[d], d + ' slot 1 is the existing kit entry');
  const clips = new Set(k5[d].map(e => e.clip));
  assert.strictEqual(clips.size, 5, d + ' slots are distinct within the direction');
}
// cycle: tap up 4x quickly -> indices 0,1,2,3; 5th wraps to 0
const seen = [];
for (let i=0;i<5;i++){ now += 100; sandbox.window.performTaunt('up'); seen.push(p1._tauntKit.up.clip); }
assert.strictEqual(new Set(seen.slice(0,4)).size, 4, '4 quick taps give 4 distinct taunts: ' + seen.join(','));
assert.strictEqual(seen[4], seen[0], '5th quick tap wraps to slot 1');
// LT + up -> slot 5
sandbox.window.heldBtns['run'] = true;
now += 100; sandbox.window.performTaunt('up');
assert.strictEqual(p1._tauntKit.up, k5.up[4], 'LT + up plays the 5th taunt');
sandbox.window.heldBtns['run'] = false;
// slow tap resets to slot 1
now += 5000; sandbox.window.performTaunt('up');
assert.strictEqual(p1._tauntKit.up, k5.up[0], 'tap after a gap returns to slot 1');

// ---- C9/C10: stun init + drain + LB rise ----
function runTick(f, dt){ Fighter.prototype.update.call(f, dt); }
p1.ragdoll = true; p1.state = 'hurt'; p1.hp = 80;
runTick(p1, 0.016);
assert(p1._customStun, 'knockdown initializes a stun');
assert(!p1._customStun.daze, 'plain knockdown is a stun, not a daze');
assert(p1._customStun.t > 0.8 && p1._customStun.t <= 4, 'stun duration in range: ' + p1._customStun.t);
const stunMax = p1._customStun.max;   // same hp/stam as the daze below, so the daze must be 2.2x this
// rise blocked while stunned
p1.exitRagdollToGetup = Fighter.prototype.exitRagdollToGetup; // use the wrapped prototype fn
Fighter.prototype.exitRagdollToGetup.call(p1);
assert(p1.ragdoll, 'rise blocked while stunned');
assert(!C.riseFromGround(p1), 'LB does nothing while stunned');
// mash shrinks the gauge
const before = p1._customStun.t;
sandbox.window.__stunMash(p1);
assert(p1._customStun.t < before, 'mash shrinks the stun clock');
// time drains it
for (let i=0;i<200;i++) runTick(p1, 0.05);
assert(p1._customStun.t <= 0, 'stun clock drains to zero over time');
// still down (LB wait): the auto-rise path is blocked for the player
Fighter.prototype.exitRagdollToGetup.call(p1);
assert(p1.ragdoll, 'player stays down after the gauge clears until LB');
// LB rises
assert(C.riseFromGround(p1), 'LB rises once clear');
assert(!p1.ragdoll && p1.state === 'getup', 'risen via getup');
// CPU rises on its own once clear
p2.ragdoll = true; p2.state = 'hurt'; p2.hp = 80;
runTick(p2, 0.016);
assert(p2._customStun, 'CPU knockdown initializes a stun');
for (let i=0;i<200;i++) runTick(p2, 0.05);
assert(p2._customStun.t <= 0, 'CPU stun clears');
Fighter.prototype.exitRagdollToGetup.call(p2);
assert(!p2.ragdoll, 'CPU rises on its own once clear');

// ---- C10: daze trigger + groggy ----
p1.ragdoll = false; p1.state = 'idle'; p1._customStun = null; p1._groggyT = 0;
p1.rockedT = 2.0; p1.ragdoll = true; p1.state = 'stun';
runTick(p1, 0.016);
assert(p1._customStun.daze, 'knockdown while rocked dazes');
assert(Math.abs(p1._customStun.max / stunMax - 2.2) < 0.01, 'daze is 2.2x the stun clock: ' + p1._customStun.max + ' vs ' + stunMax);
// drain + LB rise -> groggy
for (let i=0;i<400;i++) runTick(p1, 0.05);
assert(C.riseFromGround(p1), 'LB rises from a cleared daze');
runTick(p1, 0.016);   // the !down tick sets groggy
assert(p1._groggyT > 2.9, 'rising from a daze leaves you groggy for ~3s: ' + p1._groggyT);
// groggy slows move2D
Fighter.prototype.move2D.call(p1, 1, 0, 0.016);
assert.deepStrictEqual(p1._lastMove, [0.6, 0], 'groggy scales movement intent to 0.6x');

// ---- C11: ground fighting ----
p1.ragdoll = true; p1.state = 'hurt'; p1.hp = 80; p1._customStun = null; p1._groggyT = 0; p1.x = 0; p1.z = 0;
p2.ragdoll = false; p2.state = 'idle'; p2.x = 0.5; p2.z = 0;
runTick(p1, 0.016);
assert.strictEqual(C.groundFight(p1, 'jab'), 'mash', 'jab while stunned mashes');
// clear the stun, then fight
p1._customStun.t = 0;
registerHitCalls.length = 0;
assert.strictEqual(C.groundFight(p1, 'jab'), 'hit', 'jab from the ground hits in range');
assert.strictEqual(registerHitCalls.length, 1, 'ground strike goes through registerHit');
assert.strictEqual(registerHitCalls[0][1], 'UPPERCUT FROM THE MAT', 'ground jab move name');
now += 600;
assert.strictEqual(C.groundFight(p1, 'grab'), 'trip', 'grab from the ground trips');
assert(p2.ragdoll, 'the trip drops the opponent');
now += 600;
// out of range whiffs
p2.ragdoll = false; p2.state = 'idle'; p2.x = 5; p2.z = 0;
assert.strictEqual(C.groundFight(p1, 'kick'), 'whiff', 'ground strike out of range whiffs');
// gateDownButton
p1._customStun.t = 1.0;
assert.strictEqual(C.gateDownButton(p1, 'jab'), true, 'gate consumes the press while stunned');
p1._customStun.t = 0;
assert.strictEqual(C.gateDownButton(p1, 'jab'), false, 'gate falls through once clear');
p1.ragdoll = false; p1.state = 'idle';
assert.strictEqual(C.gateDownButton(p1, 'jab'), false, 'gate falls through when standing');

// ---- stats ----
const st1 = C.stats();
assert(st1.counts.stuns >= 2 && st1.counts.dazes >= 1, 'counts tracked: ' + JSON.stringify(st1.counts));
assert(st1.counts.groundStrikes >= 1 && st1.counts.groundTrips >= 1, 'ground counts tracked');
assert(st1.counts.lbRises >= 2, 'LB rises tracked');
assert(st1.live.length === 2, 'live roster reported');

console.log('BRICK SMOKE TEST: all assertions passed');
console.log('counts:', JSON.stringify(st1.counts));
console.log('lastTaunt:', st1.lastTaunt);
