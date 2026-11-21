#!/usr/bin/env node
// show_capture.cjs — verify Bannon's 7 shows + screenshot each in the 2K26 Create-A-Show
// creator. Serves a repo root, boots the game headless (Playwright + SwiftShader,
// same pattern as tools/harness/arena_catalog_capture.cjs), then:
//   1. waits for BANNON_CREATE_SHOW_2K26 + BANNON_SHOWS (the bricks load AFTER
//      gameState 'menu' — the brick wait is the real gate, up to 600 s),
//   2. checks BANNON_SHOWS.status() (zero validation problems, all 7 seeded),
//   3. checks the 14 titles landed in a fresh BANNON_UNIVERSE,
//   4. round-trips every show through writeShowProfile/parseShowProfile,
//   5. sims Monday Night NWC through the Universe sim,
//   6. writes assets/shows/*.showprofile FROM THE LIVE BRICK (never hand-written),
//   7. screenshots each show in the creator: Show Details + Match Card
//      (+ a scrolled card shot when the card overflows the panel).
//   node tools/harness/show_capture.cjs [--root <dir>] [--out <shotsDir>]
//        [--profiles <profilesDir>] [--port <n>]
// Defaults: --root = the repo root holding this script; --out = docs/shows/img;
// --profiles = assets/shows (under --root). Pass --root at a capture copy to
// capture against a tree that also carries the arenas lane's *_2K brick.
const path = require('path');
const fs = require('fs');
const http = require('http');

const arg = (n, d) => { const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i + 1] ? process.argv[i + 1] : d; };
const ROOT = path.resolve(arg('root', path.join(__dirname, '..', '..')));
const OUT = path.resolve(arg('out', path.join(ROOT, 'docs', 'shows', 'img')));
const PROFILES = path.resolve(arg('profiles', path.join(ROOT, 'assets', 'shows')));
const PORT = +(arg('port', '8957'));
fs.mkdirSync(OUT, { recursive: true });
fs.mkdirSync(PROFILES, { recursive: true });

const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.glb': 'model/gltf-binary', '.png': 'image/png', '.jpg': 'image/jpeg', '.jpeg': 'image/jpeg',
  '.mp3': 'audio/mpeg', '.ogg': 'audio/ogg', '.css': 'text/css', '.svg': 'image/svg+xml',
  '.txt': 'text/plain', '.showprofile': 'text/plain', '.wasm': 'application/wasm' };
function serve(port) {
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    const f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()) { res.writeHead(404); return res.end('not found'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
      'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}
const sleep = ms => new Promise(r => setTimeout(r, ms));
const G = (page, e) => page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) }));

(async () => {
  const { chromium } = require(process.env.PW || 'playwright');
  const srv = await serve(PORT);
  // The pinned playwright (1.55) expects chromium-1187, which is not in the
  // cache; the cache holds chromium-1255 (full build). Point at it explicitly.
  const launchOpts = { headless: true,
    // --single-process: one process instead of ~8 (browser+GPU+renderers+
    // utilities) — saves several hundred MB on a VM where the OOM killer has
    // already taken two runs. The rAF throttle (below) keeps SwiftShader cheap.
    args: ['--single-process', '--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--no-proxy-server',
      '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
      '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048'] };
  const chromeArg = arg('chrome', process.env.CHROME || '');
  const chrome1255 = path.join(process.env.HOME || '/home/hatch', '.cache/ms-playwright/chromium-1255/chrome-linux64/chrome');
  if (chromeArg && fs.existsSync(chromeArg)) launchOpts.executablePath = chromeArg;
  else if (fs.existsSync(chrome1255)) launchOpts.executablePath = chrome1255;
  const browser = await chromium.launch(launchOpts);
  const ctx = await browser.newContext({ viewport: { width: 800, height: 600 } }); // small for boot/checks (less SwiftShader work); resized to 1280x1000 for shots
  const page = await ctx.newPage();
  // Throttle the render loop to ~2 fps: the 3D ring re-renders every frame via
  // rAF, and SwiftShader at 60 fps OOM-kills the run under VM memory pressure
  // (run 3 died with 3 OOM kills). The creator panel is DOM — it needs the
  // engine booted, not 60 fps. The loop still runs, so boot proceeds.
  await page.addInitScript(() => {
    window.requestAnimationFrame = cb => setTimeout(() => { try { cb(performance.now()); } catch (e) {} }, 500);
    window.cancelAnimationFrame = id => clearTimeout(id);
  });
  const pageErrors = [], consoleErrors = [];
  page.on('pageerror', e => pageErrors.push(String(e.message).split('\n')[0].slice(0, 200)));
  page.on('console', m => { if (m.type() === 'error') consoleErrors.push(String(m.text()).slice(0, 200)); });
  const report = { root: ROOT, checks: {}, shots: [], pageErrors, consoleErrors: consoleErrors.slice(0, 20) };

  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 300000 }); // 300 s: under VM load even the navigation handshake can take minutes
  // Two-stage boot wait (the 4.4 MB page parses for minutes under VM load, and
  // gameState 'menu' arrives BEFORE the bricks exist — poll for each in turn).
  // Stage 1: menu (up to 600 s).
  const t0 = Date.now();
  let lastMin = -1;
  const logMin = (tag, extra) => {
    const m = Math.floor((Date.now() - t0) / 60000);
    if (m !== lastMin) { lastMin = m; console.log('[boot] ' + Math.floor((Date.now() - t0) / 1000) + 's ' + tag + (extra || '')); }
  };
  const mend = Date.now() + 600000;
  let menu = false, deadErrs = 0;
  while (Date.now() < mend) {
    const g = await G(page, 'typeof gameState!=="undefined" ? gameState : null');
    if (g && g.__err && /closed/.test(g.__err)) { if (++deadErrs >= 3) { console.log('[boot] browser died during menu wait'); break; } }
    else deadErrs = 0;
    if (g === 'menu') { menu = true; break; }
    logMin('waiting for menu, gameState=' + JSON.stringify(g));
    await sleep(5000);
  }
  console.log('[boot] menu:', menu, 'after', Math.floor((Date.now() - t0) / 1000) + 's');
  // Stage 2: bricks (up to 1800 s — PR #188's own harness measured
  // DOMContentLoaded at 554 s and caps its boot wait at 1800 s; the bricks sit
  // at byte 4.32M of a 4.4 MB page).
  const bend = Date.now() + 1800000;
  let ready = false, lastB = null;
  deadErrs = 0;
  while (Date.now() < bend) {
    const b = await G(page, '({cs:typeof window.BANNON_CREATE_SHOW_2K26, bs:typeof window.BANNON_SHOWS, gs:typeof gameState!=="undefined" ? gameState : null})');
    lastB = b;
    if (b && b.__err && /closed/.test(b.__err)) { if (++deadErrs >= 3) { console.log('[boot] browser died during brick wait'); break; } }
    else deadErrs = 0;
    if (b && b.cs === 'object' && b.bs === 'object') { ready = true; break; }
    logMin('waiting for bricks: ' + JSON.stringify(b));
    await sleep(5000);
  }
  console.log('[boot] bricks:', ready, 'after', Math.floor((Date.now() - t0) / 1000) + 's', JSON.stringify(lastB));
  report.checks.bricksReady = ready;
  report.checks.menuReady = menu;
  if (!ready) {
    report.checks.fatal = 'bricks never loaded';
    fs.writeFileSync(path.join(OUT, 'show_capture.json'), JSON.stringify(report, null, 1));
    console.log('BRICKS NEVER LOADED — manifest written, exiting 1');
    await ctx.close(); await browser.close(); srv.close();
    process.exit(1);
  }
  await sleep(3000);

  // ---- 1. seed status ----
  const status = await G(page, 'window.BANNON_SHOWS.status()');
  report.checks.status = status;
  console.log('[status]', JSON.stringify(status));

  // ---- 2. universe titles (fresh universe: all 14 champions applied) ----
  const uniTitles = await G(page, '(function(){ var U=window.BANNON_UNIVERSE; if(!U) return null; var u=U.get(); return { week:u.week, history:u.history.length, titles:u.titles }; })()');
  const expectedTitles = {};
  (await G(page, 'window.BANNON_SHOWS.list()')).forEach(s => (s.titles || []).forEach(t => { expectedTitles[t.name] = t.champion; }));
  const titleMismatches = [];
  Object.keys(expectedTitles).forEach(t => {
    if (!uniTitles || !uniTitles.titles || uniTitles.titles[t] !== expectedTitles[t])
      titleMismatches.push(t + ' expected ' + expectedTitles[t] + ' got ' + (uniTitles && uniTitles.titles ? uniTitles.titles[t] : 'no-universe'));
  });
  report.checks.universeTitles = { week: uniTitles && uniTitles.week, mismatches: titleMismatches };
  console.log('[universe] week', uniTitles && uniTitles.week, 'title mismatches:', titleMismatches.length, titleMismatches.join('; '));

  // ---- 3. .showprofile round-trip (write -> parse -> compare, ignoring id/updatedAt) ----
  const rt = await G(page, `(function(){
    var CS = window.BANNON_CREATE_SHOW_2K26, out = [];
    window.BANNON_SHOWS.list().forEach(function(s){
      var csv = CS.writeShowProfile(s);
      var back = CS.parseShowProfile(csv);
      var a = JSON.parse(JSON.stringify(s)); delete a.id; delete a.updatedAt;
      var b = JSON.parse(JSON.stringify(back)); delete b.id; delete b.updatedAt;
      // parseShowProfile derives matchCount from the card; blankShow defaults differ — compare on the card
      b.matchCount = a.matchCount;
      out.push({ id: s.id, equal: JSON.stringify(a) === JSON.stringify(b),
        fields: csv.split(',').length, csvLen: csv.length });
    });
    return out;
  })()`);
  report.checks.roundTrip = rt;
  console.log('[roundtrip]', JSON.stringify(rt));

  // ---- 4. sim Monday Night NWC through the Universe sim ----
  const sim = await G(page, `(function(){
    var CS = window.BANNON_CREATE_SHOW_2K26;
    var all = CS.loadShows(), s = all['bannon_nwc'];
    if (!s) return { error: 'nwc not saved' };
    var res = CS.simShow(s);
    return res.map(function(r){ return { a: r.match.a, b: r.match.b, winner: r.winner, title: r.match.title || '' }; });
  })()`);
  report.checks.simNWC = sim;
  console.log('[sim nwc]', JSON.stringify(sim));

  // ---- 5. .showprofile files FROM THE LIVE BRICK ----
  const profiles = await G(page, 'window.BANNON_SHOWS.profiles()');
  const profileFiles = [];
  Object.keys(profiles || {}).forEach(id => {
    const f = path.join(PROFILES, id.replace(/^bannon_/, '') + '.showprofile');
    fs.writeFileSync(f, profiles[id] + '\r\n');
    profileFiles.push({ id, file: f, bytes: profiles[id].length });
  });
  report.checks.profileFiles = profileFiles;
  console.log('[profiles]', profileFiles.map(p => p.id + ' ' + p.bytes + 'B').join(', '));

  // ---- 6. screenshots: details + card per show ----
  const shows = await G(page, 'window.BANNON_SHOWS.list().map(function(s){ return { id: s.id, name: s.name }; })');
  async function panelEl() {
    return page.evaluate(() => {
      const els = [...document.querySelectorAll('div')];
      const p = els.find(d => (d.style.zIndex === '100001'));
      return !!p;
    });
  }
  async function clickSection(label) {
    return page.evaluate((lbl) => {
      const rows = [...document.querySelectorAll('div')].filter(d =>
        d.style.cursor === 'pointer' && d.textContent.indexOf(lbl) === 0);
      if (!rows.length) return false;
      rows[0].click();
      return true;
    }, label);
  }
  async function loadShowByName(name) {
    // Saved section -> the LOAD button whose PARENT ROW holds this show's name.
    // (Matching by ancestor textContent is wrong: the panel container holds
    // every name, so it would always click the first row's LOAD button.)
    await clickSection('Saved');
    await sleep(800);
    return page.evaluate((nm) => {
      const btns = [...document.querySelectorAll('button')].filter(b => b.textContent === 'LOAD');
      for (const b of btns) {
        const row = b.parentElement;
        if (row && row.textContent.indexOf(nm) >= 0) { b.click(); return true; }
      }
      return false;
    }, name);
  }
  // the draft's name, read back from the details section's name input
  async function draftName() {
    return page.evaluate(() => {
      const p = [...document.querySelectorAll('div')].find(d => d.style.zIndex === '100001');
      if (!p) return null;
      const inp = p.querySelector('input');
      return inp ? inp.value : null;
    });
  }
  async function snap(name) {
    const f = path.join(OUT, name + '.png');
    await page.screenshot({ path: f, timeout: 120000 }).catch(e => console.log('shot fail', name, String(e).slice(0, 100)));
    const ok = fs.existsSync(f) ? fs.statSync(f).size : 0;
    report.shots.push({ name, file: f, bytes: ok });
    console.log('[shot]', name, ok + 'B');
    return ok;
  }
  // full-size viewport for the shots (panel is 720 px wide + arena visible left)
  await page.setViewportSize({ width: 1280, height: 1000 });
  await sleep(1000);
  await page.evaluate(() => { try{ window.BANNON_CREATE_SHOW_2K26.open(); }catch(e){} });
  await sleep(1500);
  report.checks.panelOpened = await panelEl();
  for (const s of shows) {
    const loaded = await loadShowByName(s.name);
    if (!loaded) { console.log('[shot] could not LOAD', s.name); report.shots.push({ name: s.id, error: 'load failed' }); continue; }
    await sleep(800);
    await clickSection('Show Details');
    await sleep(800);
    const dn = await draftName();
    if (dn !== s.name) { console.log('[shot] DRAFT MISMATCH for', s.name, '— panel shows:', JSON.stringify(dn)); report.shots.push({ name: s.id, error: 'draft mismatch: ' + dn }); continue; }
    await snap('show_' + s.id.replace(/^bannon_/, '') + '_details');
    await clickSection('Match Card');
    await sleep(800);
    await snap('show_' + s.id.replace(/^bannon_/, '') + '_card');
    // scrolled card shot when the card overflows the panel
    const overflow = await page.evaluate(() => {
      const p = [...document.querySelectorAll('div')].find(d => d.style.zIndex === '100001');
      if (!p) return false;
      const over = p.scrollHeight > p.clientHeight + 40;
      if (over) p.scrollTop = p.scrollHeight;
      return over;
    });
    if (overflow) { await sleep(600); await snap('show_' + s.id.replace(/^bannon_/, '') + '_card_bottom'); }
  }

  fs.writeFileSync(path.join(OUT, 'show_capture.json'), JSON.stringify(report, null, 1));
  await ctx.close();
  await browser.close();
  srv.close();
  console.log('DONE — manifest:', path.join(OUT, 'show_capture.json'));
})().catch(e => { console.error('FATAL', e); process.exit(1); });
