// PSP diagnostic 2: is the game EXECUTING behind the black screen?
// Counts retro_run calls (the core's per-frame function) over 10s and
// inspects the virtual FS for PPSSPP activity.
const puppeteer = require('puppeteer');
const fs = require('fs');
const OUT = '/dev/shm/ps2shots';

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
  const errs = [];
  page.on('pageerror', (e) => errs.push(e.message));

  await page.goto('http://localhost/play-psp-test.html?game=tekken6&autostart=1', { waitUntil: 'domcontentloaded', timeout: 60000 });
  console.log('loaded, waiting 30s for boot...');
  await new Promise((r) => setTimeout(r, 30000));

  const probe = await page.evaluate(async () => {
    const out = {};
    const gm = window.EJS_emulator && window.EJS_emulator.gameManager;
    out.hasGM = !!gm;
    if (gm) {
      out.fnKeys = gm.functions ? Object.keys(gm.functions) : null;
      // Count retro_run calls for 10s by wrapping the Module export.
      const M = gm.Module;
      out.moduleKeys = M ? Object.keys(M).filter((k) => /retro|run|frame/i.test(k)) : null;
      try {
        const orig = M._retro_run || M.retro_run;
        out.retroRunType = typeof orig;
        if (typeof orig === 'function') {
          let n = 0;
          const wrapped = function () { n++; return orig.apply(this, arguments); };
          if (M._retro_run) M._retro_run = wrapped; else M.retro_run = wrapped;
          await new Promise((r) => setTimeout(r, 10000));
          out.retroRunCalls10s = n;
          if (M._retro_run) M._retro_run = orig; else M.retro_run = orig;
        }
      } catch (e) { out.wrapErr = e.message; }
      // Virtual FS: is PPSSPP writing anything (memstick, config)?
      try {
        const FS = gm.FS;
        const ls = (p) => { try { return FS.readdir(p); } catch (e) { return 'ERR:' + e.message.slice(0, 60); } };
        out.fsRoot = ls('/');
        out.fsHome = ls('/home/web_user');
        out.fsConfig = ls('/home/web_user/.config/ppsspp');
        out.fsMemstick = ls('/home/web_user/.config/ppsspp/PSP');
      } catch (e) { out.fsErr = e.message; }
      // WebGL context state on the game canvas.
      try {
        const c = document.querySelector('#game canvas');
        const gl = c && (c.getContext('webgl2') || c.getContext('webgl'));
        out.gl = gl ? { version: gl.getParameter(gl.VERSION), renderer: gl.getParameter(gl.RENDERER), error: gl.getError() } : null;
        out.canvasSize = c ? [c.width, c.height] : null;
      } catch (e) { out.glErr = e.message; }
    }
    return out;
  }).catch((e) => ({ evalErr: e.message }));
  console.log(JSON.stringify(probe, null, 2));
  console.log('pageerrors: ' + JSON.stringify(errs));
  await browser.close();
  console.log('DONE');
})().catch((e) => { console.error('FATAL ' + e.stack); process.exit(1); });
