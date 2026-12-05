// gate-test.cjs — v1.0.8 regression test for the combat-live gate.
// Loads the brick in a node vm with a stubbed window and checks stats().gate
// under every signal combination. The gate is isMatchLive(): prefer
// __combatLive, fall back to __matchLive, then gameState, then fail open.
const fs = require('fs');
const vm = require('vm');
let src = fs.readFileSync('/home/hatch/workspace/bannon-movement/fix/BANNON_MOVEMENT.js', 'utf8');
src = src.replace(/^\s*<script[^>]*>\s*/, '').replace(/\s*<\/script>\s*$/, '');
const sandbox = {
  window: {}, console, setTimeout, clearTimeout, setInterval, clearInterval,
  Math, JSON, Object, Array, Number, isFinite, isNaN, parseFloat, parseInt,
  Error, TypeError, Date
};
sandbox.window.window = sandbox.window;
vm.createContext(sandbox);
vm.runInContext(src, sandbox, { filename: 'BANNON_MOVEMENT.js' });
const BM = sandbox.window.BANNON_MOVEMENT;
if (!BM) { console.error('BRICK DID NOT INSTALL IN VM'); process.exit(2); }
console.log('version:', BM.version);
const cases = [
  // [label, combatLive, matchLive, gameState, expectedGate]
  ['entrance: combat false, match true -> OFF', false, true, 'fight', false],
  ['after bell: combat true, match true -> ON', true, true, 'fight', true],
  ['menu, no combat signal -> OFF (matchLive fallback)', undefined, false, 'menu', false],
  ['BANNON_PHASE absent: no combat signal, match true -> ON', undefined, true, 'fight', true],
  ['no window flags, gameState fight -> ON (gameState fallback)', undefined, undefined, 'fight', true],
  ['no window flags, gameState menu -> OFF', undefined, undefined, 'menu', false],
  ['no signals at all -> ON (fail open)', undefined, undefined, undefined, true],
  ['pre-bell brawl: combat true, match true -> ON', true, true, 'fight', true],
  ['paused: combat false (PAUSED), match true -> OFF', false, true, 'pause', false],
];
let fail = 0;
for (const [label, cl, ml, gs, exp] of cases) {
  if (cl === undefined) delete sandbox.window.__combatLive; else sandbox.window.__combatLive = cl;
  if (ml === undefined) delete sandbox.window.__matchLive; else sandbox.window.__matchLive = ml;
  if (gs === undefined) delete sandbox.gameState; else sandbox.gameState = gs;
  const g = BM.stats().gate;
  const ok = g && g.gate === exp;
  console.log((ok ? 'PASS' : 'FAIL') + '  ' + label + '  [gate=' + (g && g.gate) + ']');
  if (!ok) fail++;
}
console.log('gate failures: ' + fail + ' (must be 0)');
process.exit(fail ? 1 : 0);
