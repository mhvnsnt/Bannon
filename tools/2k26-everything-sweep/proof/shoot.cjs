// Screenshot the harness: dashboard + each brick's editor panel.
// Playwright from ~/workspace/.pw-tmp/node_modules/playwright (chromium-1255).
const { chromium } = require('/home/hatch/workspace/.pw-tmp/node_modules/playwright');
const path = require('path');
(async () => {
  const browser = await chromium.launch({ executablePath: '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome' });
  const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });
  const file = 'file://' + path.join(__dirname, 'harness.html');
  page.on('pageerror', e => console.log('PAGEERROR:', e.message));
  page.on('console', m => { if (m.type() === 'error') console.log('CONSOLE-ERROR:', m.text()); });
  await page.goto(file);
  await page.waitForFunction(() => window.__HARNESS_READY === true, null, { timeout: 15000 });
  await page.waitForTimeout(500);
  await page.screenshot({ path: path.join(__dirname, 'shot-dashboard.png') });
  console.log('shot dashboard');
  const shots = [
    ['btn-entrance', 'shot-entrance-editor.png'],
    ['btn-champ', 'shot-championship-editor.png'],
    ['btn-match', 'shot-match-creator.png'],
    ['btn-creation', 'shot-creation-hub.png'],
    ['btn-modes', 'shot-modes-hub.png'],
  ];
  for (const [btn, out] of shots) {
    await page.click('#' + btn);
    await page.waitForTimeout(600);
    await page.screenshot({ path: path.join(__dirname, out) });
    console.log('shot', out);
    // close the panel: press Escape won't work; click its Close button if present
    const closeBtn = await page.$('button#k26e-close, button#k26c-close, button#k26mt-close, button#k26ce-close, button#k26mo-close');
    if (closeBtn) await closeBtn.click();
    await page.waitForTimeout(300);
  }
  // phone viewport dashboard
  await page.setViewportSize({ width: 390, height: 844 });
  await page.waitForTimeout(400);
  await page.screenshot({ path: path.join(__dirname, 'shot-dashboard-phone.png') });
  console.log('shot phone');
  await browser.close();
  console.log('DONE');
})().catch(e => { console.error('SHOOT FAILED:', e); process.exit(1); });
