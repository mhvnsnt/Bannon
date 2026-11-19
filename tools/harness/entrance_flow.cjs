#!/usr/bin/env node
/* entrance_flow.cjs — PLAY THE ENTRANCES AND WRITE DOWN WHAT HAPPENS (2026-11-19).
 *
 *   node tools/harness/entrance_flow.cjs <outDir>
 *   SELECT_SEC=3 node tools/harness/entrance_flow.cjs <outDir>   # press FIGHT while the preview walk is still going
 *   WITNESS=1    node tools/harness/entrance_flow.cjs <outDir>   # fixed high wide FREECAM for the match half
 *
 * Owner: "during the character select, they be making their entrance and doing their thing, and then
 * when you start the game, it kinda skips the entrances or does them wrong ... You have to look and
 * play the game and test it and see what I'm talking about."
 *
 * Boots BANNON_v150.html through harness_lib (same verified boot path as every other harness tool),
 * opens the real character select with the default pick (BANNON vs VIPER), films the select-screen
 * preview, presses the real FIGHT button and films the match start through the bell. Writes:
 *   NNNN_select.jpg / NNNN_match.jpg   CDP screenshots (page.screenshot hangs on fonts in the sandbox)
 *   telemetry.json                     per-screenshot state: every fighter's x/z/zone/phase/held/visible,
 *                                      BANNON_WALKOUT + BANNON_ENTRANCE_SEQ stats, announcer text, camera
 *   sampler.json                       the same state sampled in-page every 150 ms (independent of shots)
 * Summarise with tools/harness/entrance_flow_summary.cjs <outDir>/sampler.json.
 * Set BANNON_CHROMIUM to the browser (system Chrome works; add SwiftShader flags if WebGL fails).
 */
const path = require('path'), fs = require('fs');
const H = require('./harness_lib.cjs');
const ROOT = H.ROOT, OUT = path.resolve(process.argv[2] || path.join(ROOT, 'out', 'entrance_flow'));
const sleep = H.sleep;
const TELE = () => {
  const g = n => { try { return new Function('return typeof '+n+'!=="undefined"?'+n+':null')(); } catch(e){ return null; } };
  const F = (g('fighters') || []).filter(Boolean);
  const cam = g('camera');
  const vis = f => { try { if (f.model) return !!f.model.visible; if (f.root) return !!f.root.visible; } catch(e){} return null; };
  const el = id => { const e = document.getElementById(id); return !!(e && e.offsetParent !== null); };
  const W = window.BANNON_WALKOUT, S = window.BANNON_ENTRANCE_SEQ;
  return {
    t: +(performance.now()/1000).toFixed(2), gs: g('gameState'), preview: !!window.__PREVIEW_BUILD,
    f: F.map(f => ({ n: (f.opts && f.opts.name) || '?', x: +(+f.x||0).toFixed(2), z: +(+f.z||0).toFixed(2),
      zone: f.zone, zy: f.zoneY, ry: f.root ? +f.root.position.y.toFixed(2) : null, st: f.state,
      ent: !!f._entering, ph: f._entryPhase || null, hold: !!f.__seqHold, vis: vis(f) })),
    walk: W ? W.stats() : null, seq: S ? S.stats() : null,
    ann: (document.getElementById('announce-text')||{}).textContent || '',
    cam: cam ? [cam.position.x, cam.position.y, cam.position.z].map(v => +v.toFixed(1)) : null,
    chips: { skip: el('bannonEntranceSkip'), skipAll: el('bannonSeqSkipAll'), show: el('showBanner'), select: el('csStart') }
  };
};
(async () => {
  fs.mkdirSync(OUT, { recursive: true });
  const g = await H.bootGame({ outDir: OUT, vw: 960, vh: 540, port: +(process.env.PORT||8931) });
  const { page, log } = g;
  const cdp = await page.context().newCDPSession(page);
  const tele = [];
  let n = 0;
  const shot = async (tag) => {
    try {
      const r = await cdp.send('Page.captureScreenshot', { format: 'jpeg', quality: 70 });
      const fn = path.join(OUT, String(n).padStart(4,'0') + '_' + tag + '.jpg'); n++;
      fs.writeFileSync(fn, Buffer.from(r.data, 'base64'));
      const t = await page.evaluate(TELE); t.frame = path.basename(fn); tele.push(t);
      return t;
    } catch(e){ log('shot fail ' + e.message); }
  };
  const recordFor = async (sec, tag, every) => {
    const end = Date.now() + sec*1000;
    while (Date.now() < end){ await shot(tag); await sleep(every || 400); }
  };
  // select screen
  await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  await g.waitFor(async () => page.evaluate(() => { const s = document.getElementById('csStart'); return !!(s && s.offsetParent !== null); }), 60000, 'select');
  log('select open');
  await page.evaluate((src) => { const fn = eval('(' + src + ')'); window.__entLog = []; setInterval(() => { try { const t = fn(); window.__entLog.push(t); } catch(e){} }, 150); }, TELE.toString());
  await recordFor(+(process.env.SELECT_SEC || 14), 'select', 500);
  // start match
  await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
  log('start pressed');
  if (process.env.WITNESS === '1'){
    // WITNESS CAMERA: a fixed high wide shot (FREECAM) that sees the stage, the ramp and the ring at once,
    // so where each wrestler is (and whether he is visible) can be judged from the image itself.
    await page.evaluate(() => { try{ const F = window.FREECAM; F.on = true; F.yaw = 0.42; F.pitch = 0.62; F.dist = 15.5; F.tx = 0; F.ty = 0.6; F.tz = -4.2;
      window.__witness = setInterval(() => { try{ F.tx = 0; F.tz = -4.2; F.ty = 0.6; }catch(e){} }, 30); }catch(e){} });
  }
  await recordFor(+(process.env.MATCH_SEC || 34), 'match', 350);
  try { fs.writeFileSync(path.join(OUT, 'sampler.json'), JSON.stringify(await page.evaluate(() => window.__entLog), null, 0)); } catch(e){ log('sampler fail'); }
  fs.writeFileSync(path.join(OUT, 'telemetry.json'), JSON.stringify(tele, null, 1));
  fs.writeFileSync(path.join(OUT, 'beats.json'), JSON.stringify({ beats: g.beats, pageErrors: g.pageErrors }, null, 1));
  await g.ctx.close(); await g.browser.close(); g.srv.close();
  console.log('frames', n);
})().catch(e => { console.error(e); process.exit(1); });
