// capture_roster.cjs — phone-viewport (412x915) verification of the God Within roster picker
// against the REAL game: staged BANNON_v150.src.html (brick injected) served from the local
// clone tree (assets + node_modules resolve from ~/workspace/bannon-upgrade).
// Flow: boot to menu -> tap GOD WITHIN -> picker opens (screenshot) -> scroll to CAWs
// (screenshot) -> tap VIPER -> detail bar (screenshot) -> BEGIN -> roam starts AS VIPER
// (assert CAREER_ME / MATCH_SETUP / fighter) -> WHO AM I switch -> RONIN -> verify switch.
// Run: NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome node capture_roster.cjs
// Output: evidence/ (screenshots + capture_report.json). Exits 0 only if every check passes.
const http = require('http');
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');

const HOME = process.env.HOME;
const WD = __dirname;
const CLONE = path.join(HOME, 'workspace/bannon-upgrade');
const STAGED = path.join(WD, 'stage-land/BANNON_v150.html');
const STAGED_URL = '/BANNON_v150.html';
const OUT = path.join(WD, 'evidence');
const PORT = 8947;
fs.mkdirSync(OUT, { recursive: true });

const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.mjs': 'text/javascript', '.json': 'application/json',
  '.glb': 'model/gltf-binary', '.gltf': 'model/gltf+json', '.fbx': 'application/octet-stream', '.bin': 'application/octet-stream',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.jpeg': 'image/jpeg', '.webp': 'image/webp', '.ktx2': 'image/ktx2',
  '.mp3': 'audio/mpeg', '.wav': 'audio/wav', '.ogg': 'audio/ogg', '.css': 'text/css', '.svg': 'image/svg+xml',
  '.txt': 'text/plain', '.wasm': 'application/wasm' };
function serve(port) {
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = STAGED_URL;
    // The staged (brick-injected) HTML wins over the clone's copy.
    const f = (p === STAGED_URL) ? STAGED : path.join(CLONE, p);
    if (!f.startsWith(CLONE) && f !== STAGED) { res.writeHead(403); return res.end('forbidden'); }
    if (!fs.existsSync(f) || fs.statSync(f).isDirectory()) { res.writeHead(404); return res.end('not found'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
      'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise((r) => srv.listen(port, () => r(srv)));
}
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

const report = { checks: [], errors: [], failedReqs: [] };
function check(cond, label, extra) {
  report.checks.push({ label, pass: !!cond, extra: extra !== undefined ? JSON.stringify(extra).slice(0, 500) : undefined });
  console.log((cond ? '  PASS ' : '  FAIL ') + label + (extra !== undefined ? ' — ' + JSON.stringify(extra).slice(0, 300) : ''));
}

async function main() {
  const srv = await serve(PORT);
  const T0 = Date.now();
  const t = () => +((Date.now() - T0) / 1000).toFixed(1);
  const say = (m) => console.log('[' + t() + 's] ' + m);

  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
      '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
      '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048'],
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
  const page = await ctx.newPage();
  const CDP = await page.context().newCDPSession(page);
  page.on('pageerror', (e) => report.errors.push({ t: t(), msg: String(e.message).split('\n')[0].slice(0, 300) }));
  page.on('requestfailed', (r) => report.failedReqs.push({ t: t(), url: r.url().slice(-100), err: (r.failure() || {}).errorText || '' }));

  // Rapier from the local package (sandboxed Chromium has no internet).
  const rapierDir = path.join(CLONE, 'node_modules/@dimforge/rapier3d-compat');
  const esFile = path.join(rapierDir, 'rapier.es.js');
  const wasmFile = path.join(rapierDir, 'rapier_wasm3d_bg.wasm');
  if (fs.existsSync(esFile) && fs.existsSync(wasmFile)) {
    await page.route('https://esm.sh/@dimforge/rapier3d-compat@0.14.0', async (route) => {
      await route.fulfill({ contentType: 'text/javascript', body: fs.readFileSync(esFile) });
    });
    await page.route('**/rapier_wasm3d_bg.wasm', async (route) => {
      await route.fulfill({ contentType: 'application/wasm', body: fs.readFileSync(wasmFile) });
    });
  }

  // Seed 2 test CAWs before the game boots (so the CAW section shows saved + empty slots).
  await page.addInitScript(() => {
    try {
      localStorage.setItem('bannon_caw_list', JSON.stringify(['TEST CAW ONE', 'TEST CAW TWO']));
      localStorage.setItem('bannon_caw_TEST CAW ONE', JSON.stringify({ spec: { col: 0x112233 }, shape: {} }));
      localStorage.setItem('bannon_caw_TEST CAW TWO', JSON.stringify({ spec: {}, shape: {} }));
    } catch (e) {}
  });

  const shot = async (name) => {
    for (let a = 0; a < 3; a++) {
      try {
        const { data } = await Promise.race([
          CDP.send('Page.captureScreenshot', { format: 'png' }),
          new Promise((_, rej) => setTimeout(() => rej(new Error('cdp timeout')), 90000)),
        ]);
        fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
        return true;
      } catch (e) { await sleep(2000); }
    }
    say('SHOT FAILED 3x ' + name); return false;
  };
  const probe = async (fn, label) => {
    try {
      return await Promise.race([
        page.evaluate(fn),
        new Promise((_, rej) => setTimeout(() => rej(new Error('PROBE_TIMEOUT_60s')), 60000)),
      ]);
    } catch (e) { return { probeTimeout: true, label }; }
  };
  // In-page waits: the predicate runs in the page (rAF polling) instead of a round-trip
  // per check — under this VM's load a round-trip evaluate can take ~60s, so polling
  // evaluates mostly time out and queue up behind each other.
  const waitFor = async (fn, timeoutMs, label) => {
    try {
      await page.waitForFunction(fn, { timeout: timeoutMs });
      return true;
    } catch (e) { say('WAIT TIMEOUT (' + label + ', ' + timeoutMs + 'ms)'); return false; }
  };

  say('goto staged build (phone 412x915)');
  await page.goto(`http://127.0.0.1:${PORT}${STAGED_URL}`, { waitUntil: 'commit', timeout: 120000 });

  // ── PHASE 1: boot until the brick itself has loaded ───────────────────────────────
  // The game parses ~239 inline scripts; on this saturated VM the last one (our brick,
  // injected before </html>) lands ~60s after gameState first reads 'menu'. Wait for the
  // brick, not the menu — gameState lies about parse completion.
  const brickLoaded = await waitFor(() => !!window.BANNON_GODWITHIN_ROSTER_SELECT, 600000, 'brick load');
  const menuAt = brickLoaded ? t() : null;
  if (menuAt) say('BRICK loaded at ' + menuAt + 's');
  check(!!menuAt, 'game booted with the picker brick loaded');
  // The play-mode menu is hidden until PLAY is tapped (btnPlay unhides #pm).
  await page.evaluate(() => { const b = document.getElementById('btnPlay'); if (b) b.click(); });
  await sleep(1500);
  const pmVisible = await probe(() => !!(document.getElementById('pmGodWithin') && document.getElementById('pmGodWithin').offsetParent), 'pm');
  check(pmVisible === true, 'GOD WITHIN button visible after PLAY tap');
  await shot('01-menu.png');

  const st0 = await probe(() => window.BANNON_GODWITHIN_ROSTER_SELECT.status(), 'status');
  console.log('status:', JSON.stringify(st0));
  check(st0 && st0.version === '1.0.0' && st0.enabled === true, 'brick status v1.0.0 + enabled', st0);
  check(st0 && st0.roster > 100, 'roster count > 100 (whole roster)', st0 && st0.roster);
  check(st0 && st0.caws === 2 && st0.cawSlots === 200 && st0.cawFree === 198, 'CAW slots: 2 saved / 200 total / 198 free', st0);
  check(st0 && st0.modules.godWithinWrapped && st0.modules.startFightWrapped, 'start + startFight wrapped', st0 && st0.modules);

  // ── PHASE 2: GOD WITHIN -> picker opens ────────────────────────────────────────────
  say('tapping GOD WITHIN');
  await page.evaluate(() => { const b = document.getElementById('pmGodWithin'); if (b) b.click(); });
  const pickerAt = await waitFor(() => !!(document.getElementById('gwRosterPick') && document.getElementById('gwRosterPick').classList.contains('show')), 90000, 'picker open') ? t() : null;
  check(!!pickerAt, 'picker opened on GOD WITHIN tap (start intercepted)');
  const counts = await probe(() => ({
    rosterCards: document.querySelectorAll('#gwRpGrids [data-pick]').length,
    cawCards: document.querySelectorAll('#gwRpGrids [data-kind="caw"]').length,
    emptyTiles: document.querySelectorAll('#gwRpGrids [data-create]').length,
    roam: !!window.__godWithinRoam,
  }), 'counts');
  console.log('picker counts:', JSON.stringify(counts));
  check(counts && counts.rosterCards > 100, 'roster cards rendered (>100)', counts && counts.rosterCards);
  check(counts && counts.cawCards === 2, '2 saved CAW cards rendered', counts && counts.cawCards);
  check(counts && counts.emptyTiles === 198, '198 empty-slot create tiles rendered', counts && counts.emptyTiles);
  check(counts && counts.roam === false, 'roam NOT started while the picker is up');
  await shot('02-picker-top.png');

  // Scroll to the CAW section.
  await page.evaluate(() => { const s = document.getElementById('gwRpScroll'); if (s) s.scrollTop = s.scrollHeight; });
  await sleep(1200);
  await shot('03-picker-caw.png');
  await page.evaluate(() => { const s = document.getElementById('gwRpScroll'); if (s) s.scrollTop = 0; });
  await sleep(600);

  // ── PHASE 3: pick VIPER -> detail bar -> BEGIN ─────────────────────────────────────
  say('picking VIPER');
  const tapped = await page.evaluate(() => {
    const el = document.querySelector('#gwRpGrids [data-pick="VIPER"]');
    if (!el) return false;
    el.scrollIntoView({ block: 'center' });
    el.click();
    return true;
  });
  check(tapped === true, 'VIPER card found + tapped');
  await sleep(800);
  const detail = await probe(() => ({
    beginVisible: !!(document.getElementById('gwRpBegin') && document.getElementById('gwRpBegin').offsetParent),
    beginText: (document.getElementById('gwRpBegin') || {}).textContent || '',
  }), 'detail');
  check(detail && detail.beginVisible && /VIPER/.test(detail.beginText), 'detail bar shows BE VIPER button', detail);
  await shot('04-picker-detail-viper.png');

  say('tapping BEGIN as VIPER');
  await page.evaluate(() => { const b = document.getElementById('gwRpBegin'); if (b) b.click(); });
  const roamAt = await waitFor(() => !!window.__godWithinRoam && !!(document.getElementById('gwBanner') && document.getElementById('gwBanner').style.display !== 'none'), 180000, 'roam start') ? t() : null;
  check(!!roamAt, 'God Within roam started after BEGIN');
  const asViper = await probe(() => ({
    careerMe: window.CAREER_ME,
    p1Name: window.MATCH_SETUP && window.MATCH_SETUP.p1Name,
    p2Name: window.MATCH_SETUP && window.MATCH_SETUP.p2Name,
    f0name: (typeof fighters !== 'undefined' && fighters[0] && fighters[0].opts && fighters[0].opts.name) || null,
    f0hp: (typeof fighters !== 'undefined' && fighters[0]) ? fighters[0].maxHp : null,
    isPlayer: (typeof fighters !== 'undefined' && fighters[0]) ? !!fighters[0].isPlayer : null,
    switchBtn: !!document.getElementById('gwRosterSwitchBtn'),
    pickerOpen: window.BANNON_GODWITHIN_ROSTER_SELECT.isOpen(),
  }), 'asViper');
  console.log('as VIPER:', JSON.stringify(asViper));
  check(asViper && asViper.careerMe === 'VIPER', 'CAREER_ME is VIPER', asViper);
  check(asViper && asViper.p1Name === 'VIPER', 'MATCH_SETUP.p1Name is VIPER', asViper);
  check(asViper && asViper.f0name === 'VIPER' && asViper.isPlayer === true, 'player fighter IS VIPER', asViper);
  check(asViper && asViper.switchBtn === true, 'WHO AM I switch button on the banner', asViper);
  check(asViper && asViper.pickerOpen === false, 'picker closed in roam', asViper);
  await sleep(2000);
  await shot('05-roam-as-viper.png');

  // ── PHASE 4: switch mid-roam to RONIN ──────────────────────────────────────────────
  say('switching via WHO AM I -> RONIN');
  await page.evaluate(() => { const b = document.getElementById('gwRosterSwitchBtn'); if (b) b.click(); });
  await sleep(1200);
  const reopened = await probe(() => window.BANNON_GODWITHIN_ROSTER_SELECT.isOpen(), 'reopen');
  check(reopened === true, 'picker reopened from the banner switch button');
  await shot('06-picker-switch.png');
  const tapped2 = await page.evaluate(() => {
    const el = document.querySelector('#gwRpGrids [data-pick="RONIN"]');
    if (!el) return false;
    el.scrollIntoView({ block: 'center' });
    el.click();
    return true;
  });
  check(tapped2 === true, 'RONIN card found + tapped');
  await sleep(800);
  await page.evaluate(() => { const b = document.getElementById('gwRpBegin'); if (b) b.click(); });
  await sleep(3000);
  const asRonin = await probe(() => ({
    careerMe: window.CAREER_ME,
    p1Name: window.MATCH_SETUP && window.MATCH_SETUP.p1Name,
    f0name: (typeof fighters !== 'undefined' && fighters[0] && fighters[0].opts && fighters[0].opts.name) || null,
    roam: !!window.__godWithinRoam,
    last: window.BANNON_GODWITHIN_ROSTER_SELECT.state().lastPersona,
  }), 'asRonin');
  console.log('as RONIN:', JSON.stringify(asRonin));
  check(asRonin && asRonin.careerMe === 'RONIN' && asRonin.p1Name === 'RONIN' && asRonin.f0name === 'RONIN',
    'switched mid-roam: now RONIN everywhere', asRonin);
  check(asRonin && asRonin.last && asRonin.last.key === 'RONIN', 'lastPersona persisted as RONIN', asRonin && asRonin.last);
  await shot('07-roam-as-ronin.png');

  const nFail = report.checks.filter((c) => !c.pass).length;
  report.pageErrors = report.errors;
  report.summary = { passed: report.checks.filter((c) => c.pass).length, failed: nFail, total: report.checks.length };
  fs.writeFileSync(path.join(OUT, 'capture_report.json'), JSON.stringify(report, null, 2));
  console.log('\n' + report.summary.passed + ' passed, ' + nFail + ' failed (of ' + report.checks.length + ')');
  if (report.errors.length) console.log('page errors: ' + JSON.stringify(report.errors.slice(0, 5)));
  await browser.close();
  srv.close();
  process.exit(nFail > 0 ? 1 : 0);
}

main().catch((e) => { console.error('CAPTURE ERROR', e); process.exit(2); });
