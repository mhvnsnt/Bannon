// shoot-ps9.cjs — runs the PS-9 swap-gate browser proof (Stage C) and
// screenshots it.
//
//   node proof/shoot-ps9.cjs [--batch smoke|slots|hair|morph|kelly|all]
//
// Serves the workdir over HTTP, loads proof/ps9-proof.html in headless
// Chromium (playwright-core + the cached chromium build), drives the
// slots (reset -> setPart -> bind shot -> pose -> posed shots +
// part bbox + raycast), and screenshots each slot into renders/.
// Writes renders/shoot-ps9-results.json, which verify_swap_gate.py
// ingests as Stage C (S3/S4a/S4c). Exit 0 = all slot ops returned
// ok === true.
//
// Both bricks are re-extracted from the base HTMLs on every run, so
// the proof always tests the current brick bytes (v1.5.0 CUSTOMIZE).
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const RENDERS = path.join(WORKDIR, 'renders');
const PLAN = JSON.parse(fs.readFileSync(
  path.join(WORKDIR, 'repo', 'tools', 'mcd2glb', 'swap_gate_pool.json'), 'utf8'));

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
  HAIR: 'head',
  WRIST: 'part:M_R_Wrist', ELBOW_PADS: 'part:M_R_Elbowpad',
  KNEE_PADS: 'part:M_R_Kneepad', SOCKS: 'part:M_Socks', SHOES: 'part:M_Shoes',
  BELT: 'part:M_Belt', ARM_ACCESSORY: 'part:M_R_A_Acce',
  UPPER_ACCESSORY: 'part:M_U_Acce', BRASSIERE: 'part:M_Brassiere',
};

const RAYCAST_SLOTS = new Set(Object.keys(PLAN.slots).filter(
  (s) => PLAN.slots[s].stage_c_raycast));

function extractBricks() {
  for (const [html, js] of [['BANNON_CUSTOMIZE.html', 'brick.js'],
                            ['BANNON_BODY_MORPHS.html', 'bodymorphs.js']]) {
    const src = fs.readFileSync(path.join(WORKDIR, 'base', html), 'utf8');
    const m = src.match(/<script>([\s\S]*)<\/script>/);
    if (!m) throw new Error('no <script> in base/' + html);
    fs.writeFileSync(path.join(WORKDIR, 'proof', js), m[1]);
    console.log('brick extracted: base/' + html + ' -> proof/' + js + ' (' + m[1].length + ' bytes)');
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
function glbUrl(poolFile) { return 'assets/glb/' + poolFile; }

async function runSlot(page, slot, donorUrl, opts) {
  opts = opts || {};
  const tag = opts.tag ? '-' + opts.tag : '';
  const res = await page.evaluate(([s, d]) => window.ps3RunSlot(s, d), [slot, donorUrl]);
  const ok = res && res.ok === true;
  const r = res.result || {};
  console.log(`slot ${slot}${tag}: ${ok ? 'OK' : 'FAIL'} meshes=${JSON.stringify(r.meshes || [])} chainCopied=${(r.chainCopied || []).length} chainFallback=${r.chainFallback || null} skin=${JSON.stringify(res.skin || [])}`);
  if (opts.hide) {
    for (const h of opts.hide) {
      const hr = await page.evaluate((n) => window.ps3HideMesh(n), h);
      console.log(`  hide ${h}: ${JSON.stringify(hr)}`);
    }
  }
  // Bind shots.
  await page.evaluate(() => window.ps3Camera('full'));
  await page.waitForTimeout(300);
  await screenshotWithRetry(page, path.join(RENDERS, `ps9-${slug(slot)}${tag}-bind-full.png`));
  if (CLOSEUP[slot]) {
    await page.evaluate((c) => window.ps3Camera(c), CLOSEUP[slot]);
    await page.waitForTimeout(300);
    await screenshotWithRetry(page, path.join(RENDERS, `ps9-${slug(slot)}${tag}-bind-close.png`));
  }
  // Posed shots (unless bind-only). The part bbox is measured on the
  // posed front camera, right before its screenshot, so it matches
  // the S4a measurement image exactly.
  let partBox = null, raycast = null;
  let posedShot = null;
  if (!opts.bindOnly) {
    await page.evaluate(() => window.ps3Pose(true));
    await page.evaluate(() => window.ps3Camera('full'));
    await page.waitForTimeout(300);
    partBox = await page.evaluate(() => window.ps9PartBox());
    posedShot = `ps9-${slug(slot)}${tag}-posed-full.png`;
    await screenshotWithRetry(page, path.join(RENDERS, posedShot));
    if (RAYCAST_SLOTS.has(slot) && !opts.skipRaycast) {
      const t0 = Date.now();
      // Brute-force: the triangle grid under-reports reverse-ray
      // hits by ~2 verts (TIGHTS calibration case); with the S4c
      // bar at 0, a 2-vert miss is a false PASS. Brute force costs
      // ~236 ms per slot.
      raycast = await page.evaluate(() => { window.ps9RaycastBrute = true; return window.ps9Raycast(); });
      console.log(`  raycast ${slot}: ${JSON.stringify(raycast)} (${Date.now() - t0} ms)`);
    }
    await page.evaluate(() => window.ps3Camera('tq'));
    await page.waitForTimeout(300);
    await screenshotWithRetry(page, path.join(RENDERS, `ps9-${slug(slot)}${tag}-posed-tq.png`));
    await page.evaluate(() => window.ps3Pose(false));
  }
  return { slot, ok, tag: opts.tag || null,
    entry: { target: opts.target || null, ok,
      meshes: r.meshes || [], hidden: r.hidden || [],
      chainCopied: (r.chainCopied || []).length,
      chainCopiedNames: (r.chainCopied || []).slice(0, 8),
      chainFallback: r.chainFallback || null,
      chainFrame: r.chainFrame || null,
      skin: res.skin || [], partScreenBox: partBox,
      screenshot: posedShot, raycast } };
}

(async () => {
  const batch = (process.argv.find((a) => a.startsWith('--batch=')) || '--batch=all').split('=')[1];
  extractBricks();
  fs.mkdirSync(RENDERS, { recursive: true });
  const server = await serve();
  const port = server.address().port;
  const url = 'http://127.0.0.1:' + port + '/proof/ps9-proof.html';
  console.log('serving ' + WORKDIR + ' at ' + url + ' (batch ' + batch + ')');

  const browser = await chromium.launch({
    executablePath: findChromium(),
    args: ['--no-sandbox', '--disable-gpu', '--use-gl=swiftshader'],
  });
  const page = await browser.newPage({ viewport: { width: 640, height: 800 } });
  page.on('console', (m) => { if (m.type() === 'error') console.log('[page:error] ' + m.text()); });
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));

  const out = { batch, slots: {}, variants: {}, morph: {} };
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

    async function loadTarget(targetName) {
      const urlPath = glbUrl(PLAN.targets[targetName].file);
      const r = await page.evaluate((u) => window.ps3LoadTarget(u), urlPath);
      console.log('target ' + targetName + ' (' + urlPath + '): ' + JSON.stringify(r));
      if (!r.ok) failures++;
      return r;
    }

    if (batch === 'smoke') {
      await loadTarget('Albert');
      const r1 = await runSlot(page, 'TIGHTS', glbUrl(PLAN.slots.TIGHTS.donor_file), { target: 'Albert' });
      out.slots.TIGHTS = r1.entry; if (!r1.ok) failures++;
      const r2 = await runSlot(page, 'HAIR', glbUrl(PLAN.slots.HAIR.donor_file), { target: 'Albert' });
      out.slots.HAIR = r2.entry; if (!r2.ok) failures++;
    }

    if (batch === 'slots' || batch === 'all') {
      // All 25 mesh slots on their plan targets (Albert; Astrid for
      // BRASSIERE). HAIR's primary donor is the Melissa blend.
      await loadTarget('Albert');
      for (const slot of Object.keys(PLAN.slots).sort()) {
        const entry = PLAN.slots[slot];
        if (entry.target !== 'Albert') continue;
        const r = await runSlot(page, slot, glbUrl(entry.donor_file), { target: 'Albert' });
        out.slots[slot] = r.entry; if (!r.ok) failures++;
      }
      await loadTarget('Astrid');
      for (const slot of Object.keys(PLAN.slots).sort()) {
        const entry = PLAN.slots[slot];
        if (entry.target !== 'Astrid') continue;
        const r = await runSlot(page, slot, glbUrl(entry.donor_file), { target: 'Astrid' });
        out.slots[slot] = r.entry; if (!r.ok) failures++;
      }
    }

    if (batch === 'hair' || batch === 'all') {
      // S3: HAIR chain bend tests on Albert.
      // (a) Melissa (chain donor): probe, single-lock bend, roots bend.
      await loadTarget('Albert');
      const hm = await runSlot(page, 'HAIR', glbUrl(PLAN.slots.HAIR.donor_file), { target: 'Albert', tag: 'melissa', skipRaycast: true });
      out.variants['HAIR Melissa (chain)'] = hm.entry; if (!hm.ok) failures++;
      const chain = await page.evaluate(() => window.ps6ChainReport());
      console.log('chain report (Melissa): ' + JSON.stringify(chain));
      const probe = await page.evaluate(
        (bones) => window.ps6ProbeBend(bones, 'x', 0.5),
        ['Hair_b00', 'Hair_b05', 'Hair_b11', 'Hair_b17', 'Hair_b23']);
      console.log('probe: ' + JSON.stringify(probe));
      const winner = probe && probe[0] && probe[0].bone;
      let bend = null, roots = null;
      if (winner) {
        bend = await page.evaluate(([b, a, r]) => window.ps6HairBend(b, a, r), [winner, 'x', 0.6]);
        console.log('single-lock bend (' + winner + '): ' + JSON.stringify(bend));
        await page.evaluate(() => window.ps3Camera('hair-side'));
        await page.waitForTimeout(300);
        await screenshotWithRetry(page, path.join(RENDERS, 'ps9-hair-melissa-bent-hairside.png'));
        await page.evaluate(() => window.ps6Unbend());
        roots = await page.evaluate(([a, r]) => window.ps6HairBendRoots(a, r), ['x', 0.5]);
        console.log('roots bend: ' + JSON.stringify(roots));
        await page.evaluate(() => window.ps3Camera('hair-side'));
        await page.waitForTimeout(300);
        await screenshotWithRetry(page, path.join(RENDERS, 'ps9-hair-melissa-bent-roots-hairside.png'));
        await page.evaluate(() => window.ps3Camera('hair-back'));
        await page.waitForTimeout(300);
        await screenshotWithRetry(page, path.join(RENDERS, 'ps9-hair-melissa-bent-roots-hairback.png'));
        await page.evaluate(() => window.ps6Unbend());
      }
      // The gate's S3 reads slots.HAIR.bend — attach it to the
      // primary HAIR entry (the slots batch wrote it; if this batch
      // runs alone, the variant entry carries it too).
      const bendEntry = { single: bend, roots, probe, chain };
      if (out.slots.HAIR) out.slots.HAIR.bend = bendEntry;
      out.variants['HAIR Melissa (chain)'].bend = bendEntry;
      // (b) Pablo bob (fallback donor): chainFallback, no chain.
      const hp = await runSlot(page, 'HAIR', glbUrl(PLAN.variants['HAIR fallback (Pablo bob)'].donor_file),
        { target: 'Albert', tag: 'pablo-bob', skipRaycast: true });
      out.variants['HAIR fallback (Pablo bob)'] = hp.entry; if (!hp.ok) failures++;
      // (c) Bret 1997 regression.
      const hb = await runSlot(page, 'HAIR', glbUrl(PLAN.variants['HAIR regression (Bret 1997)'].donor_file),
        { target: 'Albert', tag: 'bret', skipRaycast: true });
      out.variants['HAIR regression (Bret 1997)'] = hb.entry; if (!hb.ok) failures++;
    }

    if (batch === 'morph' || batch === 'all') {
      // Tensai morph spot batch (the PS-3 hardest cases): swap onto
      // the morphed target (Body_Tensai@1.0).
      await loadTarget('Tensai');
      await page.evaluate(() => window.ps3SetMorphAll('Body_Tensai', 0));
      for (const s of ['TIGHTS', 'KNEE_PADS', 'JACKETS']) {
        const donor = glbUrl(PLAN.slots[s].donor_file);
        const res = await page.evaluate(([sl, d, t, w]) => window.ps3RunSlotMorph(sl, d, t, w),
          [s, donor, 'Body_Tensai', 1.0]);
        const ok = res && res.ok === true;
        const r = res.result || {};
        console.log(`morph ${s} (Body_Tensai@1.0): ${ok ? 'OK' : 'FAIL'} meshes=${JSON.stringify(r.meshes || [])} skin=${JSON.stringify(res.skin || [])}`);
        await page.evaluate(() => window.ps3Camera('full'));
        await page.waitForTimeout(300);
        await screenshotWithRetry(page, path.join(RENDERS, `ps9-${slug(s)}-tensai-bind-full.png`));
        await page.evaluate(() => window.ps3Pose(true));
        await page.evaluate(() => window.ps3Camera('full'));
        await page.waitForTimeout(300);
        const partBox = await page.evaluate(() => window.ps9PartBox());
        const posedShot = `ps9-${slug(s)}-tensai-posed-full.png`;
        await screenshotWithRetry(page, path.join(RENDERS, posedShot));
        let raycast = null;
        if (RAYCAST_SLOTS.has(s)) {
          raycast = await page.evaluate(() => { window.ps9RaycastBrute = true; return window.ps9Raycast(); });
          console.log(`  raycast ${s} (morphed): ${JSON.stringify(raycast)}`);
        }
        await page.evaluate(() => window.ps3Camera('tq'));
        await page.waitForTimeout(300);
        await screenshotWithRetry(page, path.join(RENDERS, `ps9-${slug(s)}-tensai-posed-tq.png`));
        await page.evaluate(() => window.ps3Pose(false));
        out.morph[s] = { target: 'Tensai', morph: 'Body_Tensai@1.0', ok,
          meshes: r.meshes || [], skin: res.skin || [],
          partScreenBox: partBox, screenshot: posedShot, raycast };
        if (!ok) failures++;
      }
    }

    if (batch === 'kelly' || batch === 'all') {
      // Uint16 HAIR (Animal -> Kelly, bind-only: Kelly is mirrored).
      await loadTarget('Kelly');
      const r = await runSlot(page, 'HAIR',
        glbUrl(PLAN.variants['HAIR Uint16 (Animal -> Kelly)'].donor_file),
        { target: 'Kelly', tag: 'uint16-kelly', bindOnly: true, skipRaycast: true });
      out.variants['HAIR Uint16 (Animal -> Kelly)'] = r.entry; if (!r.ok) failures++;
    }

    fs.writeFileSync(path.join(RENDERS, 'shoot-ps9-results-' + batch + '.json'),
      JSON.stringify(out, null, 1));
    console.log('slots: ' + Object.keys(out.slots).map((s) => s + '=' + (out.slots[s].ok ? 'OK' : 'FAIL')).join(' '));
  } finally {
    await browser.close();
    server.close();
  }
  console.log(failures === 0 ? 'PS-9 PROOF PASSED (batch ' + batch + ')' : `PS-9 PROOF FAILED (${failures} ops failed)`);
  process.exitCode = failures === 0 ? 0 : 1;
})().catch((e) => { console.error('shooter crashed:', e); process.exit(2); });
