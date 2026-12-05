// shoot-ps2.cjs — runs the PS-2 slot proof and screenshots it.
//
//   node proof/shoot-ps2.cjs [--batch smoke|albert1|albert2|astrid|uint16|hair|all]
//
// Serves the workdir over HTTP, loads proof/ps2-proof.html in headless
// Chromium (playwright-core + the cached chromium build), drives the
// slots (reset -> setPart -> bind shot -> pose -> posed shot), and
// screenshots each slot into renders/. Exit 0 = all slot ops returned
// ok === true.
//
// Both bricks are re-extracted from the workdir HTMLs on every run, so
// the proof always tests the current brick bytes.
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const RENDERS = path.join(WORKDIR, 'renders');
const PLAN = JSON.parse(fs.readFileSync(path.join(WORKDIR, 'donor_plan.json'), 'utf8'));

const MIME = {
  '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.glb': 'model/gltf-binary',
  '.css': 'text/css',
};

// Per-slot close-up camera (bind only). Face slots get the head camera;
// small body slots get a camera framed on the part mesh itself.
const CLOSEUP = {
  EYE: 'head', EYELASHE: 'head', TEETH: 'head', MAKE_UP: 'head',
  PIERCE: 'head', GLASSES: 'head', MASK: 'head', CAP_HATS: 'head',
  WRIST: 'part:M_R_Wrist', ELBOW_PADS: 'part:M_R_Elbowpad',
  KNEE_PADS: 'part:M_R_Kneepad', SOCKS: 'part:M_Socks', SHOES: 'part:M_Shoes',
  BELT: 'part:M_Belt', ARM_ACCESSORY: 'part:M_R_A_Acce',
  UPPER_ACCESSORY: 'part:M_U_Acce', BRASSIERE: 'part:M_Brassiere',
};

const ALBERT_SLOTS = ['ARM_ACCESSORY', 'BELT', 'BOTTOMS', 'CAP_HATS',
  'COMBINATION', 'ELBOW_PADS', 'EYE', 'EYELASHE', 'GLASSES', 'JACKETS',
  'KNEE_PADS', 'MAKE_UP', 'MASK', 'OUTFITS', 'PIERCE', 'SHOES', 'SOCKS',
  'TEETH', 'TIGHTS', 'TOPS', 'UNDERWEAR', 'UPPER_ACCESSORY', 'WRIST'];

function extractBricks() {
  for (const [html, js] of [['BANNON_CUSTOMIZE.html', 'brick.js'],
                            ['BANNON_BODY_MORPHS.html', 'bodymorphs.js']]) {
    const src = fs.readFileSync(path.join(WORKDIR, html), 'utf8');
    const m = src.match(/<script>([\s\S]*)<\/script>/);
    if (!m) throw new Error('no <script> in ' + html);
    fs.writeFileSync(path.join(WORKDIR, 'proof', js), m[1]);
    console.log('brick extracted: ' + html + ' -> ' + js + ' (' + m[1].length + ' bytes)');
  }
}

function findChromium() {
  const base = path.join(process.env.HOME, '.cache', 'ms-playwright');
  const cands = [];
  for (const d of fs.readdirSync(base).filter((x) => x.startsWith('chromium-') && !x.includes('headless')).sort().reverse()) {
    cands.push(path.join(base, d, 'chrome-linux64', 'chrome'));
    cands.push(path.join(base, d, 'chrome-linux', 'chrome'));
  }
  for (const c of cands) {
    if (fs.existsSync(c)) return c;
  }
  throw new Error('no chromium build found under ' + base);
}

function serve() {
  return new Promise((resolve) => {
    const server = http.createServer((req, res) => {
      try {
        const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
        const file = path.join(WORKDIR, urlPath);
        if (!file.startsWith(WORKDIR) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
          res.writeHead(404); res.end('not found: ' + urlPath); return;
        }
        res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
        fs.createReadStream(file).pipe(res);
      } catch (e) {
        res.writeHead(500); res.end(String(e));
      }
    });
    server.listen(0, '127.0.0.1', () => resolve(server));
  });
}

async function screenshotWithRetry(page, file, attempts = 3) {
  let lastErr;
  for (let i = 0; i < attempts; i++) {
    try {
      await page.screenshot({ path: file, timeout: 180000 });
      return;
    } catch (e) {
      lastErr = e;
      console.log('  screenshot attempt ' + (i + 1) + ' failed (' + String(e.message).split('\n')[0] + '), retrying...');
      await page.waitForTimeout(2000);
    }
  }
  throw lastErr;
}

function slug(s) { return s.toLowerCase().replace(/_/g, '-'); }

async function runSlot(page, slot, donorUrl, opts) {
  opts = opts || {};
  // opts.tag: filename suffix for re-proofs on a second target (avoids
  // overwriting the first target's renders).
  const tag = opts.tag ? '-' + opts.tag : '';
  const res = await page.evaluate(([s, d]) => window.ps2RunSlot(s, d), [slot, donorUrl]);
  const ok = res && res.ok === true;
  console.log(`slot ${slot}${tag}: ${ok ? 'OK' : 'FAIL'} ${JSON.stringify(res.result || res)} skin=${JSON.stringify(res.skin || [])}`);
  // opts.hide: hide the fighter's own covering garments (e.g. the
  // singlet) so a buried part shows fully.
  if (opts.hide) {
    for (const h of opts.hide) {
      const hr = await page.evaluate((n) => window.ps2HideMesh(n), h);
      console.log(`  hide ${h}: ${JSON.stringify(hr)}`);
    }
  }
  // Bind shots.
  await page.evaluate(() => window.ps2Camera('full'));
  await page.waitForTimeout(300);
  await screenshotWithRetry(page, path.join(RENDERS, `ps2-${slug(slot)}${tag}-bind-full.png`));
  if (CLOSEUP[slot]) {
    await page.evaluate((c) => window.ps2Camera(c), CLOSEUP[slot]);
    await page.waitForTimeout(300);
    await screenshotWithRetry(page, path.join(RENDERS, `ps2-${slug(slot)}${tag}-bind-close.png`));
  }
  // Posed shot (unless bind-only).
  if (!opts.bindOnly) {
    await page.evaluate(() => window.ps2Pose(true));
    await page.evaluate(() => window.ps2Camera('full'));
    await page.waitForTimeout(300);
    await screenshotWithRetry(page, path.join(RENDERS, `ps2-${slug(slot)}${tag}-posed-full.png`));
    await page.evaluate(() => window.ps2Pose(false));
  }
  return { slot, ok, res, tag: opts.tag || null };
}

(async () => {
  const batch = (process.argv.find((a) => a.startsWith('--batch=')) || '--batch=all').split('=')[1];
  extractBricks();
  fs.mkdirSync(RENDERS, { recursive: true });
  const server = await serve();
  const port = server.address().port;
  const url = 'http://127.0.0.1:' + port + '/proof/ps2-proof.html';
  console.log('serving ' + WORKDIR + ' at ' + url + ' (batch ' + batch + ')');

  const browser = await chromium.launch({
    executablePath: findChromium(),
    args: ['--no-sandbox', '--disable-gpu', '--use-gl=swiftshader'],
  });
  const page = await browser.newPage({ viewport: { width: 640, height: 800 } });
  page.on('console', (m) => { if (m.type() === 'error') console.log('[page:error] ' + m.text()); });
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));

  const results = [];
  let failures = 0;
  try {
    await page.goto(url, { waitUntil: 'load', timeout: 60000 });
    await page.waitForFunction(() => window.__ps2 && (window.__ps2.ready || window.__ps2.error),
      null, { timeout: 180000 });
    const boot = await page.evaluate(() => ({ ready: window.__ps2.ready, error: window.__ps2.error,
      log: window.__ps2.log, status: window.__ps2.status }));
    if (!boot.ready) {
      console.error('BOOT FAILED: ' + boot.error + '\nlog: ' + JSON.stringify(boot.log));
      process.exitCode = 2;
      return;
    }
    console.log('brick status: ' + JSON.stringify(boot.status));

    async function loadTarget(urlPath) {
      const r = await page.evaluate((u) => window.ps2LoadTarget(u), urlPath);
      console.log('target ' + urlPath + ': ' + JSON.stringify(r));
      if (!r.ok) failures++;
      return r;
    }

    if (batch === 'smoke') {
      // Smoke: MASK (head-fit fix), TIGHTS (body fit), HAIR via setPart.
      await loadTarget('assets/glb/target_albert.glb');
      for (const s of ['MASK', 'TIGHTS']) {
        const r = await runSlot(page, s, 'assets/glb/donor_' + s.toLowerCase() + '.glb');
        results.push(r); if (!r.ok) failures++;
      }
      const hr = await runSlot(page, 'HAIR', 'assets/glb/donor_hair_bret.glb');
      results.push({ slot: 'HAIR(setPart)', ok: hr.ok, res: hr.res });
      if (!hr.ok) failures++;
    }
    if (batch === 'albert1' || batch === 'all') {
      await loadTarget('assets/glb/target_albert.glb');
      const slots = batch === 'all' ? ALBERT_SLOTS : ALBERT_SLOTS.slice(0, 12);
      for (const s of slots) {
        const r = await runSlot(page, s, 'assets/glb/donor_' + s.toLowerCase() + '.glb');
        results.push(r); if (!r.ok) failures++;
      }
      if (batch === 'all') {
        // Capital-P elbow variant (M_R_ElbowPad only in this donor).
        const r = await runSlot(page, 'ELBOW_PADS', 'assets/glb/donor_elbow_capitalp.glb', { bindOnly: true, tag: 'capitalp' });
        results.push({ slot: 'ELBOW_PADS(capital-P)', ok: r.ok, res: r.res });
        if (!r.ok) failures++;
      }
    }
    if (batch === 'albert2') {
      await loadTarget('assets/glb/target_albert.glb');
      for (const s of ALBERT_SLOTS.slice(12)) {
        const r = await runSlot(page, s, 'assets/glb/donor_' + s.toLowerCase() + '.glb');
        results.push(r); if (!r.ok) failures++;
      }
      // Capital-P elbow variant (M_R_ElbowPad only in this donor).
      const r = await runSlot(page, 'ELBOW_PADS', 'assets/glb/donor_elbow_capitalp.glb', { bindOnly: true, tag: 'capitalp' });
      results.push({ slot: 'ELBOW_PADS(capital-P)', ok: r.ok, res: r.res });
      if (!r.ok) failures++;
    }
    if (batch === 'astrid' || batch === 'all') {
      await loadTarget('assets/glb/target_astrid.glb');
      const r = await runSlot(page, 'BRASSIERE', 'assets/glb/donor_brassiere.glb');
      results.push(r); if (!r.ok) failures++;
      // BELT re-proof: on Albert the belt is buried under his M_Outfit
      // singlet (push-out targets the body, not overlying garments);
      // Astrid's midriff is bare, so the belt shows.
      const rb = await runSlot(page, 'BELT', 'assets/glb/donor_belt.glb', { tag: 'astrid' });
      results.push({ slot: 'BELT(Astrid)', ok: rb.ok, res: rb.res });
      if (!rb.ok) failures++;
    }
    if (batch === 'reproof3') {
      // TOPS on Astrid: the per-axis fit scales torso garments by arm
      // span, not chest width, so even Cena's top sinks into Albert's
      // disproportionately broad chest. Astrid's narrower chest should
      // let the shirt read fully (her jacket is hidden first).
      await loadTarget('assets/glb/target_astrid.glb');
      const r1 = await runSlot(page, 'TOPS', 'assets/glb/donor_tops_cena.glb',
        { tag: 'astrid', hide: ['M_Jacket'] });
      results.push({ slot: 'TOPS(Astrid)', ok: r1.ok, res: r1.res });
      if (!r1.ok) failures++;
    }
    if (batch === 'reproof2') {
      // Size-matched donor re-proofs: the first-round TOPS/JACKETS/
      // SHOES donors (CM Punk) are much smaller than Albert, so their
      // chest/calf panels sink into him (the documented #306 per-axis
      // limit). Size-matched donors prove the slots cleanly; the
      // mismatch limit stays documented. SOCKS re-proves on Astrid
      // (smaller feet) with her shoes hidden.
      await loadTarget('assets/glb/target_albert.glb');
      const r1 = await runSlot(page, 'TOPS', 'assets/glb/donor_tops_cena.glb',
        { tag: 'cena', hide: ['M_Outfit'] });
      results.push({ slot: 'TOPS(Cena)', ok: r1.ok, res: r1.res });
      if (!r1.ok) failures++;
      const r2 = await runSlot(page, 'JACKETS', 'assets/glb/donor_jackets_bron.glb',
        { tag: 'bron', hide: ['M_Outfit'] });
      results.push({ slot: 'JACKETS(Bron)', ok: r2.ok, res: r2.res });
      if (!r2.ok) failures++;
      const r3 = await runSlot(page, 'SHOES', 'assets/glb/donor_shoes_bige.glb',
        { tag: 'bige' });
      results.push({ slot: 'SHOES(BigE)', ok: r3.ok, res: r3.res });
      if (!r3.ok) failures++;
      await loadTarget('assets/glb/target_astrid.glb');
      const r4 = await runSlot(page, 'SOCKS', 'assets/glb/donor_socks.glb',
        { tag: 'astrid', hide: ['M_Shoes'] });
      results.push({ slot: 'SOCKS(Astrid)', ok: r4.ok, res: r4.res });
      if (!r4.ok) failures++;
    }
    if (batch === 'reproof') {
      // Re-proof after the small-head-part push-out skip: the 4 face
      // slots (expect the parts to land on the face now), the large
      // head parts (regression: unchanged), HAIR setPart (regression),
      // and the singlet/boot-burial slots with the covering garment
      // hidden (the creator lets the user remove garments). Bounds
      // printed for the still-open body-part questions (SHOES tears,
      // UPPER_ACCESSORY fin).
      await loadTarget('assets/glb/target_albert.glb');
      for (const s of ['EYE', 'EYELASHE', 'MAKE_UP', 'TEETH', 'GLASSES', 'PIERCE']) {
        const r = await runSlot(page, s, 'assets/glb/donor_' + s.toLowerCase() + '.glb');
        const b = await page.evaluate(() => window.ps2MeshBounds());
        console.log('BOUNDS ' + s + ': ' + JSON.stringify(b));
        results.push(r); if (!r.ok) failures++;
      }
      for (const s of ['MASK', 'CAP_HATS']) {
        const r = await runSlot(page, s, 'assets/glb/donor_' + s.toLowerCase() + '.glb');
        results.push({ slot: s + '(regression)', ok: r.ok, res: r.res });
        if (!r.ok) failures++;
      }
      const hr = await runSlot(page, 'HAIR', 'assets/glb/donor_hair_bret.glb');
      results.push({ slot: 'HAIR(setPart,fix-regression)', ok: hr.ok, res: hr.res });
      if (!hr.ok) failures++;
      // Garment-burial re-proofs: hide the covering garment first.
      for (const [s, hide] of [['TOPS', 'M_Outfit'], ['JACKETS', 'M_Outfit'],
                               ['UNDERWEAR', 'M_Outfit'], ['SOCKS', 'M_Shoes']]) {
        const r = await runSlot(page, s, 'assets/glb/donor_' + s.toLowerCase() + '.glb',
          { tag: 'bare', hide: [hide] });
        results.push({ slot: s + '(bare)', ok: r.ok, res: r.res });
        if (!r.ok) failures++;
      }
      // Bounds only for the open body-part questions (no new renders).
      for (const s of ['SHOES', 'UPPER_ACCESSORY']) {
        const r = await page.evaluate(([ss, d]) => window.ps2RunSlot(ss, d),
          [s, 'assets/glb/donor_' + s.toLowerCase() + '.glb']);
        const b = await page.evaluate(() => window.ps2MeshBounds());
        console.log('BOUNDS ' + s + ': ' + JSON.stringify(b));
        results.push({ slot: s + '(bounds)', ok: !!(r && r.ok), res: r });
        if (!r || !r.ok) failures++;
      }
    }
    if (batch === 'diag2') {
      // Box3 diagnostic: what bounds does _fitTo actually see?
      await loadTarget('assets/glb/target_albert.glb');
      for (const d of ['assets/glb/donor_eyelashe.glb', 'assets/glb/donor_elbow_pads.glb']) {
        const b = await page.evaluate((u) => window.ps2HeadBoxes(u), d);
        console.log('BOXES ' + d + ': ' + JSON.stringify(b));
      }
    }
    if (batch === 'diag') {
      // Diagnostic: bind-vs-skinned bounds for the problem slots, to
      // separate a fit defect from a skeleton/IBM mismatch. Plus the
      // swapHair regression re-run (the hair batch's second target load
      // failed when another lane emptied rigged/ mid-run).
      await loadTarget('assets/glb/target_albert.glb');
      for (const s of ['EYELASHE', 'MAKE_UP', 'EYE', 'ELBOW_PADS', 'KNEE_PADS']) {
        const r = await runSlot(page, s, 'assets/glb/donor_' + s.toLowerCase() + '.glb', { bindOnly: true });
        const b = await page.evaluate(() => window.ps2MeshBounds());
        console.log('BOUNDS ' + s + ': ' + JSON.stringify(b));
        results.push(r); if (!r.ok) failures++;
      }
      await loadTarget('assets/glb/target_albert.glb');
      const r2 = await page.evaluate(() => window.ps2RunSwapHair('assets/glb/donor_hair_bret.glb'));
      console.log('swapHair (BODY_MORPHS v1.2.0): ' + JSON.stringify(r2));
      await page.evaluate(() => window.ps2Camera('full'));
      await page.waitForTimeout(300);
      await screenshotWithRetry(page, path.join(RENDERS, 'ps2-hair-swapHair-bind-full.png'));
      await page.evaluate(() => window.ps2Pose(true));
      await page.evaluate(() => window.ps2Camera('full'));
      await page.waitForTimeout(300);
      await screenshotWithRetry(page, path.join(RENDERS, 'ps2-hair-swapHair-posed-full.png'));
      await page.evaluate(() => window.ps2Pose(false));
      results.push({ slot: 'HAIR(swapHair)', ok: !!r2.ok, res: r2 });
      if (!r2.ok) failures++;
    }
    if (batch === 'hair' || batch === 'all') {
      // HAIR regression, both paths, on Albert (fresh target load: the
      // swapHair path hides the fighter's own hair outside CUSTOMIZE
      // state, so it runs last on its own target).
      await loadTarget('assets/glb/target_albert.glb');
      const r1 = await runSlot(page, 'HAIR', 'assets/glb/donor_hair_bret.glb');
      results.push({ slot: 'HAIR(setPart)', ok: r1.ok, res: r1.res });
      if (!r1.ok) failures++;
      await loadTarget('assets/glb/target_albert.glb');
      const r2 = await page.evaluate(() => window.ps2RunSwapHair('assets/glb/donor_hair_bret.glb'));
      console.log('swapHair (BODY_MORPHS): ' + JSON.stringify(r2));
      await page.evaluate(() => window.ps2Camera('full'));
      await page.waitForTimeout(300);
      await screenshotWithRetry(page, path.join(RENDERS, 'ps2-hair-swapHair-bind-full.png'));
      await page.evaluate(() => window.ps2Pose(true));
      await page.evaluate(() => window.ps2Camera('full'));
      await page.waitForTimeout(300);
      await screenshotWithRetry(page, path.join(RENDERS, 'ps2-hair-swapHair-posed-full.png'));
      await page.evaluate(() => window.ps2Pose(false));
      results.push({ slot: 'HAIR(swapHair)', ok: !!r2.ok, res: r2 });
      if (!r2.ok) failures++;
    }
    if (batch === 'uint16' || batch === 'all') {
      // Uint16 case: Animal's Uint8 hair onto Kelly Kelly (509 joints).
      // Bind only — Kelly's skeleton is mirrored, so posing is meaningless.
      await loadTarget('assets/glb/target_kelly.glb');
      const r1 = await page.evaluate(() => window.ps2RunSwapHair('assets/glb/donor_hair_animal.glb'));
      console.log('UINT16 swapHair (BODY_MORPHS): ' + JSON.stringify(r1));
      await page.evaluate(() => window.ps2Camera('head'));
      await page.waitForTimeout(300);
      await screenshotWithRetry(page, path.join(RENDERS, 'ps2-uint16-swapHair-bind-head.png'));
      results.push({ slot: 'UINT16(swapHair)', ok: !!r1.ok, res: r1 });
      if (!r1.ok) failures++;
      await loadTarget('assets/glb/target_kelly.glb');
      const r2 = await runSlot(page, 'HAIR', 'assets/glb/donor_hair_animal.glb', { bindOnly: true });
      results.push({ slot: 'UINT16(setPart)', ok: r2.ok, res: r2.res });
      if (!r2.ok) failures++;
    }

    fs.writeFileSync(path.join(RENDERS, 'ps2-results-' + batch + '.json'),
      JSON.stringify({ batch, failures, results }, null, 1));
    console.log('results: ' + results.map((r) => r.slot + '=' + (r.ok ? 'OK' : 'FAIL')).join(' '));
  } finally {
    await browser.close();
    server.close();
  }
  console.log(failures === 0 ? 'PS-2 PROOF PASSED (batch ' + batch + ')' : `PS-2 PROOF FAILED (${failures} ops failed)`);
  process.exitCode = failures === 0 ? 0 : 1;
})().catch((e) => { console.error('shooter crashed:', e); process.exit(2); });
