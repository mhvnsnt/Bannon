#!/usr/bin/env node
// Coverage-lane in-game proof captures: the upgraded select screen (real baked
// portraits on the 11 originals' cards + filled P1/P2 plates) and two in-match
// frames (BANNON vs KAGE, ZEPHYR vs MORTUS — one legacy-vs-built, one built-vs-built).
// One boot per matchup (page.goto on an already-loaded page hangs).
//
// Usage: BANNON_CHROMIUM=... NODE_PATH=... BANNON_RAPIER_LOCAL=1 BANNON_NO_VIDEO=1
//   node tools/harness/capture_coverage.cjs [--port 8923]
// Frames land in visuals/ingame/.
const fs = require('fs');
const path = require('path');
const { bootGame, sleep, serve } = require('./harness_lib.cjs');

const ROOT = path.join(__dirname, '..', '..');
const OUT = path.join(ROOT, 'visuals', 'ingame');
const ORIGINALS = ['BANNON', 'VIPER', 'KAGE', 'BRUTUS', 'ZEPHYR', 'MORTUS',
                   'TITAN', 'GOLEM', 'RONIN', 'CAIN_ELIAS', 'ATLAS_VANCE'];

function arg(n, d) { const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i + 1] ? process.argv[i + 1] : d; }

async function cdpShot(page, file) {
  const cdp = await page.context().newCDPSession(page);
  const r = await cdp.send('Page.captureScreenshot', { format: 'png' });
  fs.writeFileSync(file, Buffer.from(r.data, 'base64'));
  console.log('SHOT', file, fs.statSync(file).size, 'bytes');
}

async function openSelect(g) {
  const { page, waitFor } = g;
  await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  const ok = await waitFor(async () => page.evaluate(() => {
    const s = document.getElementById('csStart'); return !!(s && s.offsetParent !== null);
  }), 60000, 'the character select screen');
  if (!ok) throw new Error('select screen never opened');
  await sleep(3000);
}

async function portraitCheck(page) {
  // Every original's card swatch should carry its baked portrait URL.
  return await page.evaluate((keys) => {
    const out = {};
    const cards = [...document.querySelectorAll('.csCard')];
    for (const k of keys) {
      const c = cards.find(d => (d.dataset.porname || '').toUpperCase() === k);
      if (!c) { out[k] = 'NO CARD'; continue; }
      const sw = c.querySelector('.swatch') || c;
      const bg = (sw.style && sw.style.backgroundImage) || '';
      out[k] = bg.includes('assets/portraits/' + k + '.png') ? 'BAKED'
        : bg ? ('OTHER: ' + bg.slice(0, 80)) : 'NO BG';
    }
    return out;
  }, ORIGINALS);
}

async function pickCard(g, plateId, name) {
  const { page } = g;
  await page.evaluate((pid) => { const pl = document.getElementById(pid); if (pl) pl.click(); }, plateId);
  await sleep(1500);
  return await page.evaluate((nm) => {
    const norm = (s) => String(s || '').toUpperCase().replace(/[^A-Z0-9]/g, '');
    const want = norm(nm);
    const cards = [...document.querySelectorAll('.csCard')];
    let c = cards.find(d => (d.dataset.porname || '').toUpperCase() === String(nm).toUpperCase());
    if (!c) c = cards.find(d => norm(d.dataset.porname) === want);
    if (!c) return false;
    try { c.scrollIntoView({ block: 'center' }); } catch (e) {}
    c.click();
    return true;
  }, name);
}

async function spawnInfo(page) {
  return await page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      return F.slice(0, 2).map(f => {
        try {
          const m = f.model || f.mesh || null;
          let h = null;
          if (m && m.getWorldPosition) {
            const THREE = window.THREE;
            const box = new THREE.Box3().setFromObject(m);
            const sz = new THREE.Vector3(); box.getSize(sz); h = +sz.y.toFixed(2);
          }
          return { name: (f.opts && f.opts.name) || f.name || '?', height: h,
                   modelUrl: (f.modelUrl || (f.opts && f.opts.modelUrl) || null) };
        } catch (e) { return { name: '?', error: String(e).slice(0, 100) }; }
      });
    } catch (e) { return []; }
  });
}

async function oneMatchup(port, p1, p2, tag) {
  const g = await bootGame({ port, outDir: OUT, vw: 1280, vh: 800 });
  const { page, waitFor, log } = g;
  try {
    await openSelect(g);
    if (tag === 'm1') {
      const chk = await portraitCheck(page);
      console.log('PORTRAIT CHECK (select cards):', JSON.stringify(chk, null, 1));
      await cdpShot(page, path.join(OUT, 'select_originals.png'));
    }
    const ok1 = await pickCard(g, 'csPlateP1', p1);
    const ok2 = await pickCard(g, 'csPlateP2', p2);
    console.log('picks:', p1, ok1, '|', p2, ok2);
    if (!ok1 || !ok2) throw new Error('card pick failed for ' + p1 + '/' + p2);
    await sleep(1500);
    if (tag === 'm1') await cdpShot(page, path.join(OUT, 'select_plates.png'));
    await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
    const live = await waitFor(async () => page.evaluate(() => {
      try { return new Function('return gameState')(); } catch (e) { return null; }
    }) === 'fight', 60000, 'FIGHT to start');
    if (!live) {
      await page.evaluate(([a, b]) => {
        window.MATCH_SETUP = { p1Name: a, p2Name: b, p1Control: 'YOU', p2Control: 'CPU' };
        try { new Function('return startFight')()(); } catch (e) {}
      }, [p1, p2]);
      await waitFor(async () => page.evaluate(() => {
        try { return new Function('return gameState')(); } catch (e) { return null; }
      }) === 'fight', 30000, 'startFight fallback');
    }
    await sleep(4000);
    console.log('SPAWN', tag, JSON.stringify(await spawnInfo(page)));
    await cdpShot(page, path.join(OUT, `match_${tag}_early.png`));
    await sleep(6000);
    await cdpShot(page, path.join(OUT, `match_${tag}_late.png`));
    console.log('MATCH DONE', p1, 'vs', p2);
  } finally {
    try { await g.browser.close(); } catch (e) {}
    try { g.srv.close(); } catch (e) {}
  }
}

(async () => {
  fs.mkdirSync(OUT, { recursive: true });
  const basePort = parseInt(arg('port', '8923'), 10);
  await oneMatchup(basePort, 'BANNON', 'KAGE', 'm1');
  await oneMatchup(basePort + 1, 'ZEPHYR', 'MORTUS', 'm2');
  console.log('CAPTURES DONE');
  process.exit(0);
})().catch((e) => { console.error('CAPTURE FAILED:', e); process.exit(1); });
