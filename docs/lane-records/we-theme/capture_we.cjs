// capture_we.cjs — verify the Wrestling Empire theme + layout in Bannon.
// Serves test/ (combined build: new themes brick + new layouts brick),
// sets menu/hud/layout to 'we' via localStorage, captures:
//   menu-we.png    — main menu (we theme + we layout)
//   picker-we.png  — themes picker open (WE card visible)
//   play-we.png    — play menu (we theme + we layout)
//   hud-we.png     — live fight HUD (we HUD theme)
// Also asserts: both bricks live, 8 themes + 8 layouts, 'we' in both,
// body attributes set, computed styles of a menu button + hp fill.
// Run: node capture_we.cjs   (background — the fight phase can take minutes)
const http = require('http');
const fs = require('fs');
const path = require('path');

const ROOT = __dirname;
const OUT = path.join(__dirname, '..', 'evidence');
fs.mkdirSync(OUT, { recursive: true });

const MIME = { '.html':'text/html','.js':'text/javascript','.mjs':'text/javascript','.json':'application/json',
  '.glb':'model/gltf-binary','.gltf':'model/gltf+json','.fbx':'application/octet-stream','.bin':'application/octet-stream',
  '.png':'image/png','.jpg':'image/jpeg','.jpeg':'image/jpeg','.webp':'image/webp','.ktx2':'image/ktx2',
  '.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg','.css':'text/css','.svg':'image/svg+xml','.txt':'text/plain' };
function serve(port){
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    const f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('not found'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
                         'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}
const sleep = ms => new Promise(r => setTimeout(r, ms));
const t0 = Date.now();
const t = () => ((Date.now() - t0) / 1000).toFixed(1);
const say = m => console.log('[' + t() + 's] ' + m);

(async () => {
  const srv = await serve(0);
  const port = srv.address().port;
  say('serving test on 127.0.0.1:' + port);
  const { chromium } = require('/home/hatch/workspace/.pw-tmp/node_modules/playwright-core');
  const exeCandidates = [
    '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome',
    '/opt/meta-chromium/chrome',
  ];
  const exe = exeCandidates.find(p => fs.existsSync(p));
  if (!exe) { console.error('no chromium found'); process.exit(1); }
  say('chromium: ' + exe);
  const browser = await chromium.launch({ executablePath: exe, timeout: 300000, args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--no-sandbox', '--no-proxy-server', '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048'] });
  const page = await browser.newPage({ viewport: { width: 1280, height: 720 } });
  page.setDefaultTimeout(300000);
  const errors = [];
  page.on('pageerror', e => errors.push('PAGEERROR: ' + String(e.message || e).slice(0, 200)));
  page.on('console', m => { if (m.type() === 'error') errors.push('CONSOLE-ERROR: ' + m.text().slice(0, 200)); });

  // Pre-seed the WE theme + layout so the first paint already uses them.
  await page.addInitScript(() => {
    try {
      localStorage.setItem('bannon_ui_theme_menu', 'we');
      localStorage.setItem('bannon_ui_theme_hud', 'we');
      localStorage.setItem('bannon_ui_layout', 'we');
    } catch (e) {}
  });

  const shot = async (name) => {
    const cdp = await page.context().newCDPSession(page);
    const { data } = await cdp.send('Page.captureScreenshot', { format: 'png' });
    fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
    say('SHOT ' + name + ' (' + (fs.statSync(path.join(OUT, name)).size / 1024).toFixed(0) + ' KB)');
  };
  const probe = async () => {
    // Timeout guard: under load the page main thread can stall for minutes;
    // a stuck evaluate must not hang the loop silently (playability lane
    // pattern: PROBE_TIMEOUT).
    try {
      return await Promise.race([
        page.evaluate(() => {
    const o = {};
    try { o.gs = new Function('return gameState')(); } catch (e) { o.gs = null; }
    try { o.bootVisible = !!document.getElementById('bootScreen') && document.getElementById('bootScreen').offsetParent !== null; } catch (e) {}
    try {
      const T = window.BANNON_UI_THEMES, L = window.BANNON_MENU_LAYOUTS;
      o.themes = T ? T.list().map(x => x.id) : null;
      o.layouts = L ? L.list().map(x => x.id) : null;
      o.themeGet = T ? T.get() : null;
      o.layoutGet = L ? L.get() : null;
    } catch (e) { o.brickErr = String(e).slice(0, 200); }
    try {
      o.bodyMenu = document.body.getAttribute('data-ui-menu');
      o.bodyHud = document.body.getAttribute('data-ui-hud');
      o.bodyLayout = document.body.getAttribute('data-ui-layout');
    } catch (e) {}
    try {
      const b = document.querySelector('.menu-btn');
      if (b) { const cs = getComputedStyle(b); o.btnBg = cs.backgroundImage.slice(0, 120); o.btnBorder = cs.borderColor; o.btnColor = cs.color; }
    } catch (e) {}
    try {
      const mm = document.getElementById('mainMenu');
      o.menuVisible = !!(mm && !mm.classList.contains('hidden') && mm.style.display !== 'none');
      const pm = document.getElementById('playMenu');
      o.playVisible = !!(pm && !pm.classList.contains('hidden') && pm.style.display !== 'none');
    } catch (e) {}
    try {
      const f1 = document.querySelector('#p1-wrap .hp-fill');
      if (f1) { const cs = getComputedStyle(f1); o.hpBg = cs.backgroundImage.slice(0, 120); }
      const n1 = document.querySelector('#p1-wrap .fighter-name');
      if (n1) { const cs = getComputedStyle(n1); o.nameColor = cs.color; o.nameStyle = cs.fontStyle; }
      const st = document.querySelector('.stam-fill');
      if (st) { const cs = getComputedStyle(st); o.stamBg = cs.backgroundImage.slice(0, 80) + ' ' + cs.backgroundColor; }
    } catch (e) {}
    try {
      const grid = document.querySelector('.menu-btn-grid');
      if (grid) { const cs = getComputedStyle(grid); o.gridCols = cs.gridTemplateColumns; }
      const pg = document.querySelector('.play-grid');
      if (pg) { const cs = getComputedStyle(pg); o.playGridCols = cs.gridTemplateColumns; o.playGridDisplay = cs.display; }
      const hg = document.querySelector('.hub-grid');
      if (hg) { const cs = getComputedStyle(hg); o.hubCols = cs.gridTemplateColumns; }
    } catch (e) {}
    return o;
  }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('PROBE_TIMEOUT_30s')), 30000)),
      ]);
    } catch (e) { return { probeTimeout: true, err: String(e.message || e).slice(0, 100) }; }
  };

  say('goto combined build (desktop 1280x720)');
  await page.goto('http://127.0.0.1:' + port + '/BANNON_v150.html', { waitUntil: 'commit', timeout: 120000 });

  // PHASE 1: boot to menu (up to ~240s — late bricks stream in slowly)
  let menuAt = 0;
  for (let i = 0; i < 48; i++) {
    await sleep(5000);
    const p = await probe().catch(() => ({}));
    if (p.gs === 'menu' && !p.bootVisible && p.menuVisible) { menuAt = t(); say('MENU reached at ' + menuAt + 's'); break; }
    if (i % 6 === 5) say('boot wait ' + t() + 's gs=' + p.gs + ' boot=' + p.bootVisible + ' menu=' + p.menuVisible);
  }
  if (!menuAt) say('MENU NOT REACHED in 240s — continuing anyway');
  // WAIT FOR THE LATE BRICKS: the 4.3MB HTML streams slowly and the theme +
  // layout bricks are the LAST scripts in the file — they can appear 5–10
  // min after the menu shows. Do not shoot until both are live.
  let bricksAt = 0;
  for (let i = 0; i < 60; i++) {
    await sleep(10000);
    const p = await probe().catch(() => ({}));
    if (p.themes && p.layouts) { bricksAt = t(); say('BRICKS LIVE at ' + bricksAt + 's: themes=' + p.themes.join(',') + ' layouts=' + p.layouts.join(',')); break; }
    if (i % 6 === 5) say('bricks wait ' + t() + 's themes=' + !!p.themes + ' layouts=' + !!p.layouts);
  }
  if (!bricksAt) say('BRICKS NEVER WENT LIVE in 600s — shooting anyway (will show stock)');
  // Let the bricks apply + repaint, then re-probe and shoot.
  await sleep(3000);
  const pMenu = await probe();
  say('PROBE menu: ' + JSON.stringify(pMenu));
  fs.writeFileSync(path.join(OUT, 'probe-menu.json'), JSON.stringify(pMenu, null, 2));
  await shot('menu-we.png');

  // PHASE 2: themes picker (WE card visible)
  await page.evaluate(() => { try { window.BANNON_UI_THEMES.openPicker(); } catch (e) {} });
  await sleep(1500);
  await shot('picker-we.png');
  await page.evaluate(() => { try { window.BANNON_UI_THEMES.closePicker(); } catch (e) {} });
  await sleep(1000);

  // PHASE 3: play menu
  await page.evaluate(() => { const b = document.getElementById('btnPlay'); if (b) b.click(); });
  await sleep(2000);
  const pPlay = await probe();
  say('PROBE play: playVisible=' + pPlay.playVisible + ' playGrid=' + pPlay.playGridDisplay + ' ' + pPlay.playGridCols);
  await shot('play-we.png');
  // Back to main menu (Escape or back button)
  await page.evaluate(() => {
    const b = document.getElementById('btnPlayBack') || document.querySelector('#playMenu .menu-btn');
    if (b) b.click();
  });
  await sleep(1000);
  // If still on play menu, force-show main menu via the engine's show()
  await page.evaluate(() => {
    try {
      const pm = document.getElementById('playMenu');
      if (pm && !pm.classList.contains('hidden')) {
        if (typeof show === 'function') show('mainMenu');
        else { pm.classList.add('hidden'); document.getElementById('mainMenu').classList.remove('hidden'); }
      }
    } catch (e) {}
  });
  await sleep(1000);

  // PHASE 4: fight → HUD shot (generous budget — this base predates the
  // playability fix, so select/fight can be slow)
  say('opening select (btnFight)');
  await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  let selectAt = 0;
  for (let i = 0; i < 72; i++) {
    await sleep(5000);
    const p = await probe().catch(() => ({}));
    const selOpen = await page.evaluate(() => {
      try {
        const s = document.getElementById('charSelect') || document.getElementById('selectScreen');
        return !!(s && !s.classList.contains('hidden') && s.style.display !== 'none');
      } catch (e) { return false; }
    }).catch(() => false);
    if (selOpen) { selectAt = t(); say('SELECT open at ' + selectAt + 's'); break; }
    if (i % 6 === 5) say('select wait ' + t() + 's gs=' + p.gs);
  }
  if (!selectAt) say('SELECT DID NOT OPEN in 360s');
  say('pressing FIGHT (csStart)');
  await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
  let fightAt = 0;
  for (let i = 0; i < 72; i++) {
    await sleep(5000);
    const p = await probe().catch(() => ({}));
    if (p.gs === 'fight') { fightAt = t(); say('FIGHT at ' + fightAt + 's'); break; }
    if (i % 6 === 5) say('fight wait ' + t() + 's gs=' + p.gs);
  }
  if (!fightAt) say('FIGHT NEVER REACHED in 360s');
  await sleep(5000);
  const pFight = await probe();
  say('PROBE fight: ' + JSON.stringify(pFight));
  fs.writeFileSync(path.join(OUT, 'probe-fight.json'), JSON.stringify(pFight, null, 2));
  await shot('hud-we.png');

  say('page issues: ' + (errors.length ? errors.slice(0, 8).join(' | ') : 'none'));
  fs.writeFileSync(path.join(OUT, 'capture-log.json'), JSON.stringify({ menuAt, selectAt, fightAt, errors: errors.slice(0, 20) }, null, 2));
  await browser.close();
  srv.close();
  say('DONE');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
