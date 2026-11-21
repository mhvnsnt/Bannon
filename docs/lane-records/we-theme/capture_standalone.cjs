// Standalone WE capture: fast (no 3D engine), real DOM + real CSS + real bricks.
// Outputs evidence/menu-we.png, picker-we.png, play-we.png, hud-we.png (STAGED).
const fs = require('fs');
const path = require('path');
const { chromium } = require('/home/hatch/workspace/.pw-tmp/node_modules/playwright-core');

const W = '/home/hatch/workspace/bannon-we-theme';
const T0 = Date.now();
const log = (...a) => console.log('[' + ((Date.now() - T0) / 1000).toFixed(1) + 's]', ...a);

(async () => {
  const browser = await chromium.launch({
    executablePath: fs.existsSync('/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome')
      ? '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome' : '/opt/meta-chromium/chrome',
    args: ['--no-sandbox', '--disable-gpu', '--use-gl=swiftshader', '--disable-dev-shm-usage']
  });
  const page = await browser.newPage({ viewport: { width: 1280, height: 720 } });
  const errors = [];
  page.on('pageerror', e => errors.push('PAGEERROR: ' + e.message));
  page.on('console', m => { if (m.type() === 'error') errors.push('CONSOLE: ' + m.text()); });

  await page.goto('file://' + path.join(W, 'test/standalone.html'), { waitUntil: 'load', timeout: 60000 });
  log('loaded');

  // Bricks apply synchronously at load; verify.
  const probe = await page.evaluate(() => {
    const t = window.BANNON_UI_THEMES, l = window.BANNON_MENU_LAYOUTS;
    const btn = document.querySelector('#mainMenu .menu-btn');
    const cs = btn ? getComputedStyle(btn) : null;
    const hp = document.getElementById('p1-hp');
    const hpCs = hp ? getComputedStyle(hp) : null;
    const nm = document.getElementById('p1-name');
    const nmCs = nm ? getComputedStyle(nm) : null;
    const mm = document.getElementById('mainMenu');
    return {
      themes: t ? t.status() : null, layouts: l ? l.status() : null,
      bodyMenu: document.body.getAttribute('data-ui-menu'),
      bodyHud: document.body.getAttribute('data-ui-hud'),
      bodyLayout: document.body.getAttribute('data-ui-layout'),
      btnBg: cs ? cs.backgroundImage.slice(0, 80) : null,
      btnBorder: cs ? cs.borderColor + ' ' + cs.borderWidth : null,
      btnColor: cs ? cs.color : null,
      btnFont: cs ? cs.fontFamily : null,
      menuBg: mm ? getComputedStyle(mm).backgroundImage.slice(0, 100) : null,
      hpBg: hpCs ? hpCs.backgroundImage.slice(0, 80) : null,
      nameColor: nmCs ? nmCs.color : null, nameStyle: nmCs ? nmCs.fontStyle : null,
      gridCols: (() => { const g = document.querySelector('#mainMenu .menu-btn-grid'); return g ? getComputedStyle(g).gridTemplateColumns : null; })(),
      playGrid: (() => { const g = document.querySelector('#playMenu .play-grid'); return g ? getComputedStyle(g).display + ' / ' + getComputedStyle(g).gridTemplateColumns : null; })()
    };
  });
  console.log('PROBE:', JSON.stringify(probe, null, 1));
  fs.writeFileSync(path.join(W, 'evidence/standalone-probe.json'), JSON.stringify(probe, null, 1));

  const cdp = await page.context().newCDPSession(page);
  const shot = async (name) => {
    const r = await cdp.send('Page.captureScreenshot', { format: 'png' });
    fs.writeFileSync(path.join(W, 'evidence', name), Buffer.from(r.data, 'base64'));
    log('shot', name);
  };

  // 1. Main menu (visible by default).
  await page.evaluate(() => window.__show('mainMenu'));
  await page.waitForTimeout(800);
  await shot('menu-we.png');

  // 2. Theme picker (shows all 8 theme cards incl. WE).
  await page.evaluate(() => window.BANNON_UI_THEMES.openPicker());
  await page.waitForTimeout(800);
  await shot('picker-we.png');
  await page.evaluate(() => window.BANNON_UI_THEMES.closePicker());

  // 3. Play menu (2x2 mode grid — the WE layout signature).
  await page.evaluate(() => window.__show('playMenu'));
  await page.waitForTimeout(800);
  await shot('play-we.png');

  // 4. Staged HUD (bar widths set by hand, dark backdrop — NOT a live fight).
  await page.evaluate(() => window.__stageHud());
  await page.waitForTimeout(800);
  await shot('hud-we.png');

  console.log('ERRORS:', errors.length ? errors : 'none');
  await browser.close();
  log('done');
})().catch(e => { console.error('FATAL', e); process.exit(1); });
