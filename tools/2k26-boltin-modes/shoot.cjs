// Screenshot proof for the 2K26-boltin-modes bricks: opens the harness at a
// phone viewport (412x915) and captures the modes hub + one screen per mode
// + the settings and HUD panels.
// Usage (from the repo root):
//   NODE_PATH=/home/hatch/workspace/bannon-2k-wireup/harness/node_modules \
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//   node tools/2k26-boltin-modes/shoot.cjs [harness.html] [outdir]
// Defaults: tools/2k26-boltin-modes/harness.html, docs/2k26-boltin-modes/img/
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');

const REPO = path.dirname(path.dirname(__dirname));
const HARNESS = process.argv[2] || path.join(REPO, 'tools/2k26-boltin-modes/harness.html');
const OUT = process.argv[3] || path.join(REPO, 'docs/2k26-boltin-modes/img');
fs.mkdirSync(OUT, { recursive: true });

const SHOTS = [
  { name: 'modes-hub', run: () => window.BANNON_2K26_MODE_SCREENS.openHub() },
  { name: 'mode-universe', run: () => window.BANNON_2K26_MODE_SCREENS.openScreen('universe') },
  { name: 'mode-promoter', run: () => window.BANNON_2K26_MODE_SCREENS.openScreen('promoter') },
  { name: 'mode-rise', run: () => window.BANNON_2K26_MODE_SCREENS.openScreen('rise') },
  { name: 'mode-history', run: () => window.BANNON_2K26_MODE_SCREENS.openScreen('history') },
  { name: 'mode-tournament', run: () => window.BANNON_2K26_MODE_SCREENS.openScreen('tournament') },
  { name: 'mode-training', run: () => window.BANNON_2K26_MODE_SCREENS.openScreen('training') },
  { name: 'mode-promo', run: () => window.BANNON_2K26_MODE_SCREENS.openScreen('promo') },
  { name: 'mode-stables', run: () => window.BANNON_2K26_MODE_SCREENS.openScreen('stables') },
  { name: 'mode-godwithin', run: () => window.BANNON_2K26_MODE_SCREENS.openScreen('godwithin') },
  { name: 'mode-settings', run: () => window.BANNON_2K26_SETTINGS.openPanel() },
  { name: 'mode-huds', run: () => window.BANNON_2K26_HUDS.openPanel() },
];

(async () => {
  const executablePath = process.env.BANNON_CHROMIUM || undefined;
  const browser = await chromium.launch({
    executablePath,
    args: ['--no-sandbox', '--disable-dev-shm-usage', '--disable-gpu'],
  });
  const page = await browser.newPage({ viewport: { width: 412, height: 915 } });
  const errors = [];
  page.on('pageerror', (e) => errors.push('pageerror: ' + e.message));
  page.on('console', (m) => { if (m.type() === 'error') errors.push('console: ' + m.text()); });
  await page.goto('file://' + HARNESS, { waitUntil: 'load', timeout: 120000 });
  await page.waitForFunction(() => window.BANNON_2K26_MODE_SCREENS && window.BANNON_2K26_SETTINGS && window.BANNON_2K26_HUDS, null, { timeout: 60000 });
  console.log('bricks loaded');
  for (const shot of SHOTS) {
    await page.evaluate(() => {
      try { window.BANNON_2K26_MODE_SCREENS.close(); } catch (e) {}
      try { window.BANNON_2K26_SETTINGS.close(); } catch (e) {}
      try { window.BANNON_2K26_HUDS.close(); } catch (e) {}
    });
    await page.evaluate(shot.run);
    await page.waitForTimeout(700);
    const file = path.join(OUT, shot.name + '.png');
    await page.screenshot({ path: file });
    console.log('shot: ' + file + ' (' + fs.statSync(file).size + ' bytes)');
    // Second, scrolled shot for the long settings panel (shows sliders below the fold).
    if (shot.name === 'mode-settings') {
      await page.evaluate(() => { const el = document.getElementById('k26-settings'); if (el) el.scrollTop = 900; });
      await page.waitForTimeout(400);
      const file2 = path.join(OUT, 'mode-settings-2.png');
      await page.screenshot({ path: file2 });
      console.log('shot: ' + file2 + ' (' + fs.statSync(file2).size + ' bytes)');
    }
  }
  console.log(errors.length ? ('ERRORS:\n' + errors.join('\n')) : 'no page errors');
  await browser.close();
})().catch((e) => { console.error('SHOOT FAILED:', e.message); process.exit(1); });
