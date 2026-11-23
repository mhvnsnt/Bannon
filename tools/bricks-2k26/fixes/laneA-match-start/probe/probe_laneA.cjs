// Probe lane A: spliced engine (audit + lane A), procedural bodies.
// Proves in a real page load:
//  (a) bell settle — at the 'bannon:bell' instant both men are at (±1.5, 0),
//      zone RING, state idle, root y 0, facing each other.
//  (c) clock — with MATCH_RULES.time = 90 the #timer ticks down after the bell
//      (finite limit), and stays '∞' under the default INF rules is by design.
//  (b) pin guard — startPin on a standing victim is refused (meter never
//      activates); on a down victim it is allowed; moving the attacker 3 m
//      away stalls the count so the pin cannot complete (victim hp > 0 and
//      gameState still 'fight' after 6 s, past the ~4.5 s a 3-count takes).
// Run: node probe_laneA.cjs   (exit 0 = all runtime assertions pass)
const { chromium } = require('/home/hatch/workspace/bannon-list5-opt/phone-play/node_modules/playwright');
const http = require('http'), fs = require('fs'), path = require('path');
const ENGINE = '/home/hatch/workspace/bannon-playtest-fixes-staging/A-match-start/BANNON_v150.laneA.html';
const OUT = '/home/hatch/workspace/bannon-playtest-fixes-staging/A-match-start/probe';
const sleep = ms => new Promise(r => setTimeout(r, ms));
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json', '.glb': 'model/gltf-binary', '.png': 'image/png', '.jpg': 'image/jpeg', '.css': 'text/css' };
const log = (...a) => { const s = a.join(' '); console.log(s); fs.appendFileSync(OUT + '/probe_laneA.log', s + '\n'); };
let failures = 0, passes = 0;
function check(name, cond, detail) {
  console.log((cond ? 'PASS' : 'FAIL') + ' ' + name + (detail != null ? ' — ' + detail : ''));
  if (cond) passes++; else failures++;
}
(async () => {
  fs.writeFileSync(OUT + '/probe_laneA.log', '');
  const VENDOR = OUT + '/vendor';
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/' || p === '/index.html') { res.writeHead(200, { 'Content-Type': 'text/html' }); return fs.createReadStream(ENGINE).pipe(res); }
    const f = path.join(VENDOR, p);
    if (p.startsWith('/assets/') && fs.existsSync(f) && fs.statSync(f).isFile()) {
      res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream' });
      return fs.createReadStream(f).pipe(res);
    }
    res.writeHead(404); res.end('nf');
  });
  await new Promise(r => srv.listen(8899, '127.0.0.1', r));
  const browser = await chromium.launch({ headless: true, args: ['--enable-unsafe-swiftshader', '--use-angle=swiftshader', '--no-sandbox', '--disable-dev-shm-usage', '--autoplay-policy=no-user-gesture-required', '--js-flags=--max-old-space-size=3072'] });
  const ctx = await browser.newContext({ viewport: { width: 320, height: 200 } });
  const page = await ctx.newPage();
  const errors = [];
  page.on('pageerror', e => errors.push('PAGEERROR: ' + String(e).slice(0, 200)));
  await page.route('**/*', route => {
    const u = route.request().url();
    if (u.startsWith('http://127.0.0.1:8899')) return route.continue();
    return route.abort();
  });
  const t0 = Date.now();
  const wall = () => +((Date.now() - t0) / 1000).toFixed(1);
  await page.goto('http://127.0.0.1:8899/index.html', { waitUntil: 'commit', timeout: 120000 });
  let ready = false;
  for (let i = 0; i < 40; i++) {
    await sleep(10000);
    const st = await page.evaluate(() => { try { return { ph: !!window.BANNON_PHASE, seq: !!window.BANNON_ENTRANCE_SEQ, wo: !!window.BANNON_WALKOUT, laneA: !!window.__laneA, sf: typeof startFight, gs: (function () { try { return gameState; } catch (e) { return 'TDZ'; } })() }; } catch (e) { return { err: String(e).slice(0, 100) }; } });
    log(wall(), 'BOOT', JSON.stringify(st));
    if (st.ph && st.seq && st.wo && st.laneA) { ready = true; break; }
  }
  if (!ready) { log('BOOT INCOMPLETE — modules never appeared'); await browser.close(); srv.close(); process.exit(2); }
  // Finite clock for the (c) proof + procedural bodies + a bell-instant snapshot.
  await page.evaluate(() => {
    try {
      window.MATCH_SETUP = { p1Name: 'BANNON', p2Name: 'VIPER', p1Alt: 'PROCEDURAL', p2Alt: 'PROCEDURAL' };
      if (window.MATCH_RULES) window.MATCH_RULES.time = 90;
      (fighters || []).forEach(f => { f._forceProc = true; });
      window.__probeBellSnapshot = null;
      window.addEventListener('bannon:bell', () => {
        try {
          window.__probeBellSnapshot = (fighters || []).map(f => ({
            n: (f.opts && f.opts.name) || '?', x: +(f.x || 0).toFixed(2), z: +(f.z || 0).toFixed(2),
            zone: f.zone, state: f.state, entering: !!f._entering,
            facing: +(f.facing || 0).toFixed(2), rootY: f.root ? +f.root.position.y.toFixed(2) : null,
          }));
        } catch (e) { window.__probeBellSnapshot = { err: String(e) }; }
      });
    } catch (e) { window.__prepErr = String(e); }
  });
  await page.evaluate(() => { try { startFight(); } catch (e) { window.__sfErr = String(e); } });
  log(wall(), 'startFight called (MATCH_RULES.time=90)');
  const probe = () => page.evaluate(() => { try {
    const F = (typeof fighters !== 'undefined' ? fighters : []);
    const el = id => { const e = document.getElementById(id); return e ? e.textContent : null; };
    return {
      gs: (function () { try { return gameState; } catch (e) { return 'TDZ'; } })(),
      official: window.__officialMatch,
      phase: window.BANNON_PHASE ? window.BANNON_PHASE.state() : 'ABSENT',
      timer: el('timer'),
      roundTimer: (function () { try { return String(roundTimer); } catch (e) { return 'TDZ'; } })(),
      bellSnap: window.__probeBellSnapshot || null,
      laneA: window.__laneA ? { settledAt: window.__laneA.settledAt, settled: window.__laneA.settled, forced: window.__laneA.forced, pinRefusals: window.__laneA.pinRefusals } : null,
      fighters: F.map(f => ({ n: (f.opts && f.opts.name) || '?', x: +(f.x || 0).toFixed(2), z: +(f.z || 0).toFixed(2), zone: f.zone, state: f.state, entering: !!f._entering, rootY: (f.root ? +f.root.position.y.toFixed(2) : null), hp: f.hp })),
      sfErr: window.__sfErr || null, prepErr: window.__prepErr || null,
    };
  } catch (e) { return { err: String(e).slice(0, 300) }; } });
  let officialAt = null, timerSamples = [];
  for (let i = 0; i < 48; i++) {
    await sleep(5000);
    let p;
    try { p = await probe(); } catch (e) { log(wall(), 'PROBE ERR', String(e).slice(0, 150)); continue; }
    log(wall(), JSON.stringify(p));
    if (p.official === true && officialAt === null) { officialAt = wall(); log(wall(), '*** OFFICIAL MATCH LIVE ***'); }
    if (officialAt !== null && p.timer !== null && p.timer !== '∞') timerSamples.push(+p.timer);
    if (officialAt !== null && timerSamples.length >= 3) break;
  }
  check('bell rang (official match)', officialAt !== null, officialAt === null ? 'never official' : 'at ' + officialAt + 's');
  // (a) bell-instant snapshot
  const snap = await page.evaluate(() => window.__probeBellSnapshot);
  if (snap && !snap.err && snap.length >= 2) {
    const [a, b] = snap;
    check('bell settle: both at home spots (±1.5, 0)', a.x === -1.5 && b.x === 1.5 && a.z === 0 && b.z === 0, JSON.stringify(snap));
    check('bell settle: both zone RING, state idle', a.zone === 'RING' && b.zone === 'RING' && a.state === 'idle' && b.state === 'idle', JSON.stringify(snap));
    check('bell settle: both root y 0, facing each other', a.rootY === 0 && b.rootY === 0 && Math.abs(a.facing - 0) < 0.01 && Math.abs(b.facing - Math.PI) < 0.01, JSON.stringify(snap));
    check('bell settle: nobody still entering', a.entering === false && b.entering === false, JSON.stringify(snap));
  } else {
    check('bell snapshot captured', false, JSON.stringify(snap));
  }
  // (c) clock ticks down after the bell under a finite limit
  check('clock samples collected after bell', timerSamples.length >= 3, JSON.stringify(timerSamples));
  if (timerSamples.length >= 2) {
    const decreasing = timerSamples.every((v, i) => i === 0 || v < timerSamples[i - 1]);
    check('clock ticks down after the bell (90 -> down)', decreasing && timerSamples[0] <= 90, JSON.stringify(timerSamples));
  }
  // (b) pin guard, in-page
  const pinTest = await page.evaluate(async () => {
    const sleep = ms => new Promise(r => setTimeout(r, ms));
    const out = {};
    try {
      const F = fighters, p1 = F[0], p2 = F[1];
      const meter = document.getElementById('subMeter');
      // force p2 standing idle at home (settle = engine's own stance, no hp touch)
      window.__laneA.settleFighter(p2, 1.5);
      p2.state = 'idle'; p2.stateTime = 0;
      const refusalsBefore = window.__laneA.pinRefusals || 0;
      window.startPin(p1, p2);
      out.refusedStanding = (p2.state === 'idle') && !(meter && meter._subActive) && (window.__laneA.pinRefusals === refusalsBefore + 1);
      out.refusals = window.__laneA.pinRefusals;
      // allow path: victim down, attacker covering
      p2.state = 'down'; p2.stateTime = 0;
      try { if (typeof p2.posePinnedDown === 'function') p2.posePinnedDown(0); } catch (e) {}
      p1.x = p2.x; p1.z = p2.z; p1.state = 'idle';
      window.startPin(p1, p2);
      out.allowedDown = !!(meter && meter._subActive) && p2.state === 'pinnedDown';
      out.meterActiveAfterAllow = !!(meter && meter._subActive);
      // stall: walk the attacker 3 m away, wait past a full 3-count (~4.5 s)
      p1.x = p2.x + 3; p1.z = p2.z;
      await sleep(6000);
      out.hpAfterStall = p2.hp;
      out.meterStillActive = !!(meter && meter._subActive);
      out.gameStateAfterStall = (function () { try { return gameState; } catch (e) { return '?'; } })();
      out.stalledNoFinish = (p2.hp > 0) && out.gameStateAfterStall === 'fight';
    } catch (e) { out.err = String(e).slice(0, 300); }
    return out;
  });
  log(wall(), 'PIN TEST ' + JSON.stringify(pinTest));
  check('pin refused on standing victim', pinTest.refusedStanding === true, JSON.stringify(pinTest));
  check('pin allowed on down victim', pinTest.allowedDown === true, JSON.stringify(pinTest));
  check('count stalls: no finish 6 s after attacker walks 3 m away', pinTest.stalledNoFinish === true, JSON.stringify(pinTest));
  log('ERRORS:', JSON.stringify(errors.slice(0, 10)));
  log('LANEA PROBE: ' + passes + ' passed, ' + failures + ' failed');
  await browser.close(); srv.close();
  process.exit(failures ? 1 : 0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
