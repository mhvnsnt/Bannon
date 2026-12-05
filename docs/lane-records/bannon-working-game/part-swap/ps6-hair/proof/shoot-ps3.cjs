// shoot-ps3.cjs — runs the PS-3 slot proof and screenshots it.
//
//   node proof/shoot-ps3.cjs [--batch smoke|limb|morph|morph05|sculpt|hair|all]
//
// Serves the workdir over HTTP, loads proof/ps3-proof.html in headless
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
  const res = await page.evaluate(([s, d]) => window.ps3RunSlot(s, d), [slot, donorUrl]);
  const ok = res && res.ok === true;
  console.log(`slot ${slot}${tag}: ${ok ? 'OK' : 'FAIL'} ${JSON.stringify(res.result || res)} skin=${JSON.stringify(res.skin || [])}`);
  // opts.hide: hide the fighter's own covering garments (e.g. the
  // singlet) so a buried part shows fully.
  if (opts.hide) {
    for (const h of opts.hide) {
      const hr = await page.evaluate((n) => window.ps3HideMesh(n), h);
      console.log(`  hide ${h}: ${JSON.stringify(hr)}`);
    }
  }
  // Bind shots.
  await page.evaluate(() => window.ps3Camera('full'));
  await page.waitForTimeout(300);
  await screenshotWithRetry(page, path.join(RENDERS, `ps3-${slug(slot)}${tag}-bind-full.png`));
  if (CLOSEUP[slot]) {
    await page.evaluate((c) => window.ps3Camera(c), CLOSEUP[slot]);
    await page.waitForTimeout(300);
    await screenshotWithRetry(page, path.join(RENDERS, `ps3-${slug(slot)}${tag}-bind-close.png`));
  }
  // Posed shot (unless bind-only).
  if (!opts.bindOnly) {
    await page.evaluate(() => window.ps3Pose(true));
    await page.evaluate(() => window.ps3Camera('full'));
    await page.waitForTimeout(300);
    await screenshotWithRetry(page, path.join(RENDERS, `ps3-${slug(slot)}${tag}-posed-full.png`));
    await page.evaluate(() => window.ps3Pose(false));
  }
  return { slot, ok, res, tag: opts.tag || null };
}

(async () => {
  const batch = (process.argv.find((a) => a.startsWith('--batch=')) || '--batch=all').split('=')[1];
  extractBricks();
  fs.mkdirSync(RENDERS, { recursive: true });
  const server = await serve();
  const port = server.address().port;
  const url = 'http://127.0.0.1:' + port + '/proof/ps3-proof.html';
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
    await page.waitForFunction(() => window.__ps3 && (window.__ps3.ready || window.__ps3.error),
      null, { timeout: 180000 });
    const boot = await page.evaluate(() => ({ ready: window.__ps3.ready, error: window.__ps3.error,
      log: window.__ps3.log, status: window.__ps3.status }));
    if (!boot.ready) {
      console.error('BOOT FAILED: ' + boot.error + '\nlog: ' + JSON.stringify(boot.log));
      process.exitCode = 2;
      return;
    }
    console.log('brick status: ' + JSON.stringify(boot.status));

    async function loadTarget(urlPath) {
      const r = await page.evaluate((u) => window.ps3LoadTarget(u), urlPath);
      console.log('target ' + urlPath + ': ' + JSON.stringify(r));
      if (!r.ok) failures++;
      return r;
    }

    // ---- PS-3 helpers ----
    async function meshBounds(tag) {
      const b = await page.evaluate(() => window.ps3MeshBounds());
      console.log('BOUNDS ' + tag + ': ' + JSON.stringify(b));
      return b;
    }
    async function bodyBounds(tag) {
      const b = await page.evaluate(() => window.ps3BodyBounds());
      console.log('BODYBOUNDS ' + tag + ': ' + JSON.stringify(b));
      return b;
    }
    // Morph variant of runSlot: swap onto a morphed target (reset ->
    // set morph -> setPart), same screenshots + bounds as runSlot.
    async function runSlotMorph(pageArg, slot, donorUrl, targetName, weight, opts) {
      opts = opts || {};
      const tag = opts.tag ? '-' + opts.tag : '';
      const res = await pageArg.evaluate(([s, d, t, w]) => window.ps3RunSlotMorph(s, d, t, w),
        [slot, donorUrl, targetName, weight]);
      const ok = res && res.ok === true;
      console.log(`slot ${slot}${tag} (morph ${targetName}@${weight}): ${ok ? 'OK' : 'FAIL'} ${JSON.stringify(res.result || res)} skin=${JSON.stringify(res.skin || [])}`);
      if (opts.hide) {
        for (const h of opts.hide) {
          const hr = await pageArg.evaluate((n) => window.ps3HideMesh(n), h);
          console.log(`  hide ${h}: ${JSON.stringify(hr)}`);
        }
      }
      await pageArg.evaluate(() => window.ps3Camera('full'));
      await pageArg.waitForTimeout(300);
      await screenshotWithRetry(pageArg, path.join(RENDERS, `ps3-${slug(slot)}${tag}-bind-full.png`));
      if (CLOSEUP[slot]) {
        await pageArg.evaluate((c) => window.ps3Camera(c), CLOSEUP[slot]);
        await pageArg.waitForTimeout(300);
        await screenshotWithRetry(pageArg, path.join(RENDERS, `ps3-${slug(slot)}${tag}-bind-close.png`));
      }
      if (!opts.bindOnly) {
        await pageArg.evaluate(() => window.ps3Pose(true));
        await pageArg.evaluate(() => window.ps3Camera('full'));
        await pageArg.waitForTimeout(300);
        await screenshotWithRetry(pageArg, path.join(RENDERS, `ps3-${slug(slot)}${tag}-posed-full.png`));
        await pageArg.evaluate(() => window.ps3Pose(false));
      }
      return { slot, ok, res, tag: opts.tag || null };
    }

    if (batch === 'smoke') {
      // Smoke: the limb path (ELBOW_PADS) + a body-fit regression
      // (TIGHTS) on Albert.
      await loadTarget('assets/glb/target_albert.glb');
      const r1 = await runSlot(page, 'ELBOW_PADS', 'assets/glb/donor_elbow_pads.glb');
      await meshBounds('ELBOW_PADS-smoke');
      results.push(r1); if (!r1.ok) failures++;
      const r2 = await runSlot(page, 'TIGHTS', 'assets/glb/donor_tights.glb');
      results.push(r2); if (!r2.ok) failures++;
    }
    if (batch === 'limb' || batch === 'all') {
      // L1: ELBOW_PADS (both donors) + KNEE_PADS on Albert, bind +
      // posed + close-ups. The decisive numbers are the fitted pads'
      // y/z-centres vs the target joints (J_Elbow_R y 1.48 / z 0.00,
      // J_Knee_R y 0.58 / z 0.01 on Albert) — PS-2 buried them ~2cm
      // back and ~1cm high.
      await loadTarget('assets/glb/target_albert.glb');
      for (const [s, d, tag] of [
        ['ELBOW_PADS', 'assets/glb/donor_elbow_pads.glb', null],
        ['ELBOW_PADS', 'assets/glb/donor_elbow_capitalp.glb', 'capitalp'],
        ['KNEE_PADS', 'assets/glb/donor_knee_pads.glb', null],
      ]) {
        const r = await runSlot(page, s, d, tag ? { tag } : {});
        await meshBounds(s + (tag ? '-' + tag : ''));
        results.push({ slot: s + (tag ? '(' + tag + ')' : ''), ok: r.ok, res: r.res });
        if (!r.ok) failures++;
      }
    }
    if (batch === 'morph' || batch === 'all') {
      // M1: Tensai blend target (Sting->Tensai, Body_Tensai delta
      // ±6.9cm — decisive). First the re-fit LOOP: swap TIGHTS at
      // weight 0, set the morph to 1.0, re-apply — the re-swap must
      // re-fit against the morphed bounds (bounds printed before and
      // after). Then swap-onto-morphed for the morph-sensitive slots.
      await loadTarget('assets/glb/target_tensai_blend.glb');
      const mt = await page.evaluate(() => window.ps3MorphTargets());
      console.log('MORPHTARGETS tensai: ' + JSON.stringify(mt.map((m) => m.mesh + ':' + m.targets.join(','))));
      // The blend GLB ships with Body_Tensai at 0.5 — zero it first
      // so the loop test runs a clean 0 -> 1.0 (and the w0 fits
      // exercise the _refBox weight-0 path: manual base bounds, NOT
      // the Box3 morph-union box).
      const z0 = await page.evaluate(() => window.ps3SetMorphAll('Body_Tensai', 0));
      console.log('setMorph Body_Tensai@0: ' + JSON.stringify(z0));
      await bodyBounds('tensai-w0');
      // Loop test.
      const lr = await page.evaluate(([s, d]) => window.ps3RunSlot(s, d),
        ['TIGHTS', 'assets/glb/donor_tights.glb']);
      console.log('loop TIGHTS@w0: ' + JSON.stringify(lr.result || lr));
      await meshBounds('TIGHTS-w0');
      const sm = await page.evaluate(() => window.ps3SetMorphAll('Body_Tensai', 1.0));
      console.log('setMorph Body_Tensai@1.0: ' + JSON.stringify(sm));
      await bodyBounds('tensai-w1');
      const ra = await page.evaluate(() => window.ps3Reapply());
      console.log('reapply: ' + JSON.stringify(ra));
      await meshBounds('TIGHTS-w1-reapplied');
      results.push({ slot: 'TIGHTS(loop)', ok: !!(lr && lr.ok && ra && ra.ok), res: { loop: lr, reapply: ra } });
      if (!lr || !lr.ok || !ra || !ra.ok) failures++;
      // Loop renders (bind full + posed full, after reapply).
      await page.evaluate(() => window.ps3Camera('full'));
      await page.waitForTimeout(300);
      await screenshotWithRetry(page, path.join(RENDERS, 'ps3-tights-tensai-w1-bind-full.png'));
      await page.evaluate(() => window.ps3Pose(true));
      await page.evaluate(() => window.ps3Camera('full'));
      await page.waitForTimeout(300);
      await screenshotWithRetry(page, path.join(RENDERS, 'ps3-tights-tensai-w1-posed-full.png'));
      await page.evaluate(() => window.ps3Pose(false));
      // Swap-onto-morphed slots (each resets, then sets the morph,
      // then swaps — the fit reads morphed bounds).
      for (const s of ['TOPS', 'JACKETS', 'OUTFITS', 'BOTTOMS', 'UNDERWEAR',
                       'BELT', 'ELBOW_PADS', 'KNEE_PADS', 'HAIR']) {
        const donor = s === 'HAIR' ? 'assets/glb/donor_hair_bret.glb'
          : 'assets/glb/donor_' + s.toLowerCase() + '.glb';
        const r = await runSlotMorph(page, s, donor, 'Body_Tensai', 1.0, { tag: 'tensai' });
        await meshBounds(s + '-tensai-w1');
        results.push({ slot: s + '(tensai-w1)', ok: r.ok, res: r.res });
        if (!r.ok) failures++;
      }
    }
    if (batch === 'morph05' || batch === 'all') {
      // M1b: partial morph (0.5) — the fit must track a half-weight
      // blend, not just the full one. Two slots suffice.
      await loadTarget('assets/glb/target_tensai_blend.glb');
      await bodyBounds('tensai-w0');
      for (const s of ['TIGHTS', 'JACKETS']) {
        const r = await runSlotMorph(page, s, 'assets/glb/donor_' + s.toLowerCase() + '.glb',
          'Body_Tensai', 0.5, { tag: 'tensai-w05' });
        await meshBounds(s + '-tensai-w05');
        results.push({ slot: s + '(tensai-w0.5)', ok: r.ok, res: r.res });
        if (!r.ok) failures++;
      }
    }
    if (batch === 'bron') {
      // M1c: JACKETS from the Bron Breakker donor (spiked leather
      // jacket — PS-2 proved it fully visible on Albert) onto the
      // morphed Tensai target. The CM Punk donor's chest panels sink
      // into the morphed chest (the known #306 limit: the fit scales
      // by arm span, not chest width); Bron's full jacket is the
      // clean morph visual for the slot.
      await loadTarget('assets/glb/target_tensai_blend.glb');
      const r = await runSlotMorph(page, 'JACKETS', 'assets/glb/donor_jackets_bron.glb',
        'Body_Tensai', 1.0, { tag: 'bron-tensai' });
      await meshBounds('JACKETS-bron-tensai-w1');
      results.push({ slot: 'JACKETS(bron-tensai-w1)', ok: r.ok, res: r.res });
      if (!r.ok) failures++;
    }
    if (batch === 'sculpt' || batch === 'all') {
      // M2: Albert + SCULPT preset (broad: shoulders/chest/arms up,
      // muscularity 0.7) via the real BANNON_SCULPT module. The fit
      // reads sculpted positions directly (CPU edits), so the slots
      // must land on the SCULPTED body. 6 representative slots.
      await loadTarget('assets/glb/target_albert.glb');
      await bodyBounds('albert-unsculpted');
      const sc = await page.evaluate(() => window.ps3Sculpt(
        { shoulders: 1.3, chest: 1.25, arms: 1.3, muscularity: 0.7 }));
      console.log('sculpt: ' + JSON.stringify(sc));
      await bodyBounds('albert-sculpted');
      for (const s of ['TIGHTS', 'TOPS', 'JACKETS', 'ELBOW_PADS', 'KNEE_PADS', 'HAIR']) {
        const donor = s === 'HAIR' ? 'assets/glb/donor_hair_bret.glb'
          : 'assets/glb/donor_' + s.toLowerCase() + '.glb';
        const r = await runSlot(page, s, donor, { tag: 'sculpt' });
        await meshBounds(s + '-sculpt');
        results.push({ slot: s + '(sculpt)', ok: r.ok, res: r.res });
        if (!r.ok) failures++;
      }
    }
    if (batch === 'hair' || batch === 'all') {
      // R: HAIR regression, both paths, on Albert (unchanged from
      // PS-2 — the fit changes must not regress hair).
      await loadTarget('assets/glb/target_albert.glb');
      const r1 = await runSlot(page, 'HAIR', 'assets/glb/donor_hair_bret.glb');
      results.push({ slot: 'HAIR(setPart)', ok: r1.ok, res: r1.res });
      if (!r1.ok) failures++;
      await loadTarget('assets/glb/target_albert.glb');
      const r2 = await page.evaluate(() => window.ps3RunSwapHair('assets/glb/donor_hair_bret.glb'));
      console.log('swapHair (BODY_MORPHS): ' + JSON.stringify(r2));
      await page.evaluate(() => window.ps3Camera('full'));
      await page.waitForTimeout(300);
      await screenshotWithRetry(page, path.join(RENDERS, 'ps3-hair-swapHair-bind-full.png'));
      await page.evaluate(() => window.ps3Pose(true));
      await page.evaluate(() => window.ps3Camera('full'));
      await page.waitForTimeout(300);
      await screenshotWithRetry(page, path.join(RENDERS, 'ps3-hair-swapHair-posed-full.png'));
      await page.evaluate(() => window.ps3Pose(false));
      results.push({ slot: 'HAIR(swapHair)', ok: !!r2.ok, res: r2 });
      if (!r2.ok) failures++;
    }

    fs.writeFileSync(path.join(RENDERS, 'ps3-results-' + batch + '.json'),
      JSON.stringify({ batch, failures, results }, null, 1));
    console.log('results: ' + results.map((r) => r.slot + '=' + (r.ok ? 'OK' : 'FAIL')).join(' '));
  } finally {
    await browser.close();
    server.close();
  }
  console.log(failures === 0 ? 'PS-3 PROOF PASSED (batch ' + batch + ')' : `PS-3 PROOF FAILED (${failures} ops failed)`);
  process.exitCode = failures === 0 ? 0 : 1;
})().catch((e) => { console.error('shooter crashed:', e); process.exit(2); });
