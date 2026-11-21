// Screenshot proof for the 2K26-boltin-creation brick: opens the harness at a
// phone viewport (412x915) and captures the CAS hub + one screen per creation
// area (unlock, CAS menu, body morph, face, hair, attire, other games,
// creators).
// Usage (from the repo root):
//   NODE_PATH=/home/hatch/workspace/bannon-2k-wireup/harness/node_modules \
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//   node tools/2k26-boltin-creation/shoot.cjs [harness.html] [outdir]
// Defaults: tools/2k26-boltin-creation/harness.html, docs/2k26-boltin-creation/img/
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');

const REPO = path.dirname(path.dirname(__dirname));
const HARNESS = process.argv[2] || path.join(REPO, 'tools/2k26-boltin-creation/harness.html');
const OUT = process.argv[3] || path.join(REPO, 'docs/2k26-boltin-creation/img');
fs.mkdirSync(OUT, { recursive: true });

const SHOTS = [
  { name: 'creation-hub', run: () => window.BANNON_2K26_CREATION.openHub() },
  { name: 'creation-unlock', run: () => window.BANNON_2K26_CREATION.openScreen('unlock') },
  { name: 'creation-cas', run: () => window.BANNON_2K26_CREATION.openScreen('cas') },
  { name: 'creation-body', run: () => window.BANNON_2K26_CREATION.openScreen('body') },
  { name: 'creation-face', run: () => window.BANNON_2K26_CREATION.openScreen('face') },
  { name: 'creation-hair', run: () => window.BANNON_2K26_CREATION.openScreen('hair') },
  { name: 'creation-attire', run: () => window.BANNON_2K26_CREATION.openScreen('attire') },
  { name: 'creation-othergames', run: () => window.BANNON_2K26_CREATION.openScreen('othergames') },
  { name: 'creation-creators', run: () => window.BANNON_2K26_CREATION.openScreen('creators') },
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
  await page.waitForFunction(() => window.BANNON_2K26_CREATION, null, { timeout: 60000 });
  console.log('brick loaded');
  for (const shot of SHOTS) {
    await page.evaluate(() => { try { window.BANNON_2K26_CREATION.close(); } catch (e) {} });
    await page.evaluate(shot.run);
    await page.waitForTimeout(700);
    const file = path.join(OUT, shot.name + '.png');
    await page.screenshot({ path: file });
    console.log('shot: ' + file + ' (' + fs.statSync(file).size + ' bytes)');
  }
  console.log(errors.length ? ('ERRORS:\n' + errors.join('\n')) : 'no page errors');
  await browser.close();
})().catch((e) => { console.error('SHOOT FAILED:', e.message); process.exit(1); });
