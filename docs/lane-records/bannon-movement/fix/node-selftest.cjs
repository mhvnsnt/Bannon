// node-selftest.cjs — run BANNON_MOVEMENT.selfTest() in a node vm with a
// stubbed window (no engine). The 11 math/AF checks + 3 arVPos checks must
// PASS; the 8 wrap checks FAIL as expected (no engine in node).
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
const st = BM.selfTest();
let mathFail = 0, wrapFail = 0;
for (const c of st.checks) {
  const isWrap = /wrapped|update wrap|proxied/.test(c.name);
  console.log((c.ok ? 'PASS' : 'FAIL') + '  ' + c.name + (c.detail ? '  [' + c.detail + ']' : ''));
  if (!c.ok && isWrap) wrapFail++;
  if (!c.ok && !isWrap) mathFail++;
}
console.log('math/AF/arVPos failures: ' + mathFail + ' (must be 0); wrap failures: ' + wrapFail + ' (expected 8 in node)');
process.exit(mathFail ? 1 : 0);
