// PSP diagnostic: why is Tekken 6 black? Captures ALL console output,
// page errors, failed requests, and EJS internal state for 90s.
const puppeteer = require('puppeteer');
const fs = require('fs');
const OUT = '/dev/shm/ps2shots';
fs.mkdirSync(OUT, { recursive: true });

(async () => {
  const browser = await puppeteer.launch({
    headless: 'new',
    args: [
      '--no-sandbox',
      '--disable-dev-shm-usage',
      '--use-angle=swiftshader',
      '--enable-unsafe-swiftshader',
      '--autoplay-policy=no-user-gesture-required',
      '--window-size=900,700',
    ],
  });
  const page = await browser.newPage();
  await page.setViewport({ width: 900, height: 700 });
  const lines = [];
  page.on('console', (m) => lines.push('[' + m.type() + '] ' + m.text().slice(0, 400)));
  page.on('pageerror', (e) => lines.push('[pageerror] ' + e.message));
  page.on('requestfailed', (r) => lines.push('[reqfail] ' + r.url().slice(0, 150) + ' :: ' + (r.failure() || {}).errorText));
  page.on('response', (r) => { if (r.status() >= 400) lines.push('[http' + r.status() + '] ' + r.url().slice(0, 150)); });

  await page.goto('http://localhost/play-psp-test.html?game=tekken6&autostart=1', { waitUntil: 'domcontentloaded', timeout: 60000 });
  console.log('loaded, watching 90s...');
  for (let i = 0; i < 6; i++) {
    await new Promise((r) => setTimeout(r, 15000));
    const st = await page.evaluate(() => {
      const g = document.getElementById('game');
      const emu = window.EJS_emulator;
      let gm = null;
      try { gm = emu && emu.gameManager ? Object.keys(emu.gameManager).slice(0, 20) : null; } catch (e) { gm = 'err:' + e.message; }
      return {
        emu: !!emu,
        gameManagerKeys: gm,
        gameHTMLlen: g ? g.innerHTML.length : -1,
        gameText: g ? g.innerText.slice(0, 200) : '',
        canvasCount: document.querySelectorAll('#game canvas').length,
        status: document.getElementById('status') ? document.getElementById('status').textContent : '',
      };
    }).catch((e) => ({ evalErr: e.message }));
    console.log('t=' + ((i + 1) * 15) + 's ' + JSON.stringify(st));
  }
  await page.screenshot({ path: OUT + '/psp-diag.png' });
  fs.writeFileSync(OUT + '/psp-diag.json', JSON.stringify({ lines }, null, 2));
  console.log('=== CONSOLE (' + lines.length + ' lines) ===');
  lines.forEach((l) => console.log(l.slice(0, 300)));
  await browser.close();
  console.log('DONE');
})().catch((e) => { console.error('FATAL ' + e.stack); process.exit(1); });
