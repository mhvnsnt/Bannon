// shoot-ps6.cjs — runs the PS-6 hair-chain proof and screenshots it.
//
//   node proof/shoot-ps6.cjs [--batch chain|swaphair|samename|fallback|reswap|all]
//
// Serves the workdir over HTTP, loads proof/ps6-proof.html in headless
// Chromium (playwright-core + the cached chromium build), drives the
// chain-copy cases, asserts the skeleton/chain state, and screenshots
// each case into renders/. Exit 0 = all ops ok and all assertions pass.
//
// Both bricks are re-extracted from the workdir HTMLs on every run, so
// the proof always tests the current brick bytes.
//
// Cases:
//   chain    — Melissa M_Hair (Chyna-class chain, ~190 bones) -> Albert
//              (chain-less 175-joint target): chain copied, hair bends.
//   swaphair — same donor via BANNON_BODY_MORPHS.swapHair.
//   samename — Melissa -> Astrid (same-named but SHORTER chain):
//             partial copy (only the bones Astrid lacks).
//   fallback — Pablo v2 bob (100% J_Head) -> Albert: J_Head fallback.
//   reswap   — Melissa then Bret onto Albert: first chain removed.
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const RENDERS = path.join(WORKDIR, 'renders');

const MELISSA = 'assets/glb/target_melissa_blend.glb';
const BRET = 'assets/glb/donor_hair_bret.glb';
const PABLO_BOB = 'proof-assets/pablo_goldust_blackreign_v2.glb';
const ALBERT = 'assets/glb/target_albert.glb';
const ASTRID = 'assets/glb/target_astrid.glb';

const MIME = {
  '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.glb': 'model/gltf-binary',
  '.css': 'text/css',
};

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

(async () => {
  const batch = (process.argv.find((a) => a.startsWith('--batch=')) || '--batch=all').split('=')[1];
  extractBricks();
  fs.mkdirSync(RENDERS, { recursive: true });
  const server = await serve();
  const port = server.address().port;
  const url = 'http://127.0.0.1:' + port + '/proof/ps6-proof.html';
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
  function assert(cond, label, extra) {
    if (cond) console.log('  ASSERT PASS ' + label);
    else {
      console.log('  ASSERT FAIL ' + label + (extra !== undefined ? ' — ' + JSON.stringify(extra) : ''));
      failures++;
    }
  }
  async function shot(cam, file) {
    await page.evaluate((c) => window.ps3Camera(c), cam);
    await page.waitForTimeout(300);
    await screenshotWithRetry(page, path.join(RENDERS, file));
  }
  async function loadTarget(urlPath) {
    const r = await page.evaluate((u) => window.ps3LoadTarget(u), urlPath);
    console.log('target ' + urlPath + ': ' + JSON.stringify(r));
    if (!r.ok) failures++;
    return r;
  }
  async function chainReport(tag) {
    const c = await page.evaluate(() => window.ps6ChainReport());
    console.log('CHAIN ' + tag + ': ' + JSON.stringify(c));
    return c;
  }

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

    if (batch === 'chain' || batch === 'all') {
      console.log('== chain: Melissa M_Hair -> Albert (setPart) ==');
      await loadTarget(ALBERT);
      const res = await page.evaluate(([s, d]) => window.ps3RunSlot(s, d), ['HAIR', MELISSA]);
      const nCopied = res.result && res.result.chainCopied ? res.result.chainCopied.length : -1;
      console.log('setPart HAIR: ok=' + res.ok + ' chainCopied=' + nCopied +
        ' fallback=' + (res.result && res.result.chainFallback) +
        ' frame=' + (res.result && res.result.chainFrame) +
        ' skin=' + JSON.stringify(res.skin || []));
      assert(res.ok === true, 'chain: setPart ok', res.result);
      assert(nCopied >= 150, 'chain: >=150 bones copied (Chyna-class)', nCopied);
      assert(res.result.chainFallback === null, 'chain: no fallback', res.result.chainFallback);
      assert(res.result.chainFrame === 'flipped',
        'chain: frame flipped (Melissa is a raw-converted donor)', res.result.chainFrame);
      const c = await chainReport('melissa->albert');
      assert(c.bones === 175 + nCopied, 'chain: bones 175 + copied', c.bones);
      assert(c.boneInverses === c.bones, 'chain: boneInverses match bones', c.boneInverses);
      assert(c.dupNames.length === 0, 'chain: no duplicate bone names', c.dupNames);
      assert(c.hair && c.hair.weightedOnCopied > 1000,
        'chain: hair weights bind to copied indices', c.hair);
      assert(c.hair && c.hair.arrayType === 'Uint16Array',
        'chain: JOINTS_0 upgraded to Uint16', c.hair && c.hair.arrayType);
      assert(c.chain && c.chain.baseCount === 175, 'chain: baseCount 175', c.chain);
      await shot('full', 'ps6-chain-bind-full.png');
      await shot('head', 'ps6-chain-bind-head.png');
      await shot('hair-side', 'ps6-chain-bind-hairside.png');
      await shot('hair-back', 'ps6-chain-bind-hairback.png');
      // Probe candidate locks, bend the most visible one.
      const probe = await page.evaluate(
        (bones) => window.ps6ProbeBend(bones, 'x', 0.5),
        ['Hair_b00', 'Hair_b05', 'Hair_b11', 'Hair_b17', 'Hair_b23']);
      console.log('bend probe: ' + JSON.stringify(probe));
      const winner = probe[0] && probe[0].maxMoveM ? probe[0].bone : 'Hair_b00';
      const bend = await page.evaluate(([b, a, r]) => window.ps6HairBend(b, a, r),
        [winner, 'x', 0.6]);
      console.log('bend ' + winner + ': ' + JSON.stringify(bend));
      assert(bend.ok === true, 'chain: bend ok', bend);
      assert(bend.moved5mm > 0, 'chain: hair verts move >5mm on a chain bend', bend);
      assert(bend.maxMoveM > 0.02, 'chain: max hair displacement >2cm', bend);
      await shot('head', 'ps6-chain-bent-head.png');
      await shot('hair-side', 'ps6-chain-bent-hairside.png');
      await page.evaluate(() => window.ps6Unbend());
      // Whole-mane swing: bend every chain root — the visible
      // non-rigid proof (a single lock's bend is real but small on
      // camera). Head + back views, then the posed shot with the mane
      // swung.
      const roots = await page.evaluate(([a, r]) => window.ps6HairBendRoots(a, r), ['x', 0.5]);
      console.log('roots bend: ' + JSON.stringify(roots));
      assert(roots.ok === true, 'chain: roots bend ok', roots);
      assert(roots.moved5mm > 50, 'chain: whole mane moves on a roots bend', roots);
      assert(roots.maxMoveM > 0.05, 'chain: roots-bend max displacement >5cm', roots);
      await shot('head', 'ps6-chain-bent-roots-head.png');
      await shot('hair-side', 'ps6-chain-bent-roots-hairside.png');
      await shot('hair-back', 'ps6-chain-bent-roots-hairback.png');
      await page.evaluate(() => window.ps3Pose(true));
      await shot('full', 'ps6-chain-posed-bent-full.png');
      await page.evaluate(() => window.ps3Pose(false));
      await page.evaluate(() => window.ps6Unbend());
      results.push({ case: 'chain', ok: res.ok === true, copied: nCopied, bend, roots });
    }

    if (batch === 'swaphair' || batch === 'all') {
      console.log('== swaphair: Melissa M_Hair -> Albert (BODY_MORPHS.swapHair) ==');
      await loadTarget(ALBERT);
      const res = await page.evaluate((d) => window.ps6SwapHairChain(d), MELISSA);
      const nCopied = res.psChain && res.psChain.copied ? res.psChain.copied.length : -1;
      console.log('swapHair: ok=' + res.ok + ' chainCopied=' + nCopied +
        ' fallback=' + (res.psChain && res.psChain.fallback) +
        ' frame=' + (res.psChain && res.psChain.frame));
      assert(res.ok === true, 'swaphair: swapHair ok', res);
      assert(nCopied >= 150, 'swaphair: >=150 bones copied', nCopied);
      assert(res.psChain && res.psChain.fallback === null, 'swaphair: no fallback', res.psChain);
      assert(res.psChain && res.psChain.frame === 'flipped', 'swaphair: frame flipped', res.psChain);
      assert(res.chain.bones === 175 + nCopied, 'swaphair: bones 175 + copied', res.chain.bones);
      await shot('head', 'ps6-swaphair-bind-head.png');
      const probe = await page.evaluate(
        (bones) => window.ps6ProbeBend(bones, 'x', 0.5),
        ['Hair_b00', 'Hair_b05', 'Hair_b11', 'Hair_b17', 'Hair_b23']);
      console.log('bend probe: ' + JSON.stringify(probe));
      const winner = probe[0] && probe[0].maxMoveM ? probe[0].bone : 'Hair_b00';
      const bend = await page.evaluate(([b, a, r]) => window.ps6HairBend(b, a, r),
        [winner, 'x', 0.6]);
      console.log('bend ' + winner + ': ' + JSON.stringify(bend));
      assert(bend.ok === true && bend.moved5mm > 0, 'swaphair: hair bends', bend);
      await shot('head', 'ps6-swaphair-bent-head.png');
      await page.evaluate(() => window.ps6Unbend());
      results.push({ case: 'swaphair', ok: res.ok === true, copied: nCopied, bend });
    }

    // CASE samename: Melissa hair onto Astrid, who HAS same-named
    // chain bones — but NOT the same chains: Astrid's are shorter
    // (her chains stop at Hair_b19 and lack Melissa's deep segments).
    // The copy is per-bone, so it copies ONLY what Astrid lacks (45
    // bones: Hair_b20..b24 + the deep _04.._10 segments) and the
    // shared 142 bind to Astrid's OWN chain bones. Expect a PARTIAL
    // copy, not no copy: copied > 0 and < 187, no duplicates, bones
    // 344 + copied, and hair weights landing on BOTH own-chain and
    // copied indices.
    if (batch === 'samename' || batch === 'all') {
      console.log('== samename: Melissa M_Hair -> Astrid (setPart) ==');
      await loadTarget(ASTRID);
      const res = await page.evaluate(([s, d]) => window.ps3RunSlot(s, d), ['HAIR', MELISSA]);
      const nCopied = res.result && res.result.chainCopied ? res.result.chainCopied.length : -1;
      console.log('setPart HAIR: ok=' + res.ok + ' chainCopied=' + nCopied +
        ' fallback=' + (res.result && res.result.chainFallback));
      assert(res.ok === true, 'samename: setPart ok', res.result);
      assert(nCopied > 0 && nCopied < 187,
        'samename: PARTIAL copy — only the bones Astrid lacks', nCopied);
      assert(res.result.chainFallback === null, 'samename: no fallback (a copy happened)',
        res.result.chainFallback);
      const c = await chainReport('melissa->astrid');
      assert(c.bones === 344 + nCopied, 'samename: bones 344 + copied', c.bones);
      assert(c.dupNames.length === 0, 'samename: no duplicate bone names', c.dupNames);
      assert(c.hair.weightedOnCopied > 0 &&
        c.hair.weightedOnCopied < c.hair.weightedEntries,
        'samename: hair weights land on BOTH own-chain and copied indices', c.hair);
      await shot('head', 'ps6-samename-bind-head.png');
      await shot('hair-back', 'ps6-samename-bind-hairback.png');
      results.push({ case: 'samename', ok: res.ok === true, copied: nCopied });
    }

    if (batch === 'fallback' || batch === 'all') {
      console.log('== fallback: Pablo v2 bob -> Albert (setPart) ==');
      await loadTarget(ALBERT);
      const res = await page.evaluate(([s, d]) => window.ps3RunSlot(s, d), ['HAIR', PABLO_BOB]);
      console.log('setPart HAIR: ok=' + res.ok + ' chainCopied=' +
        JSON.stringify(res.result && res.result.chainCopied) +
        ' fallback=' + (res.result && res.result.chainFallback) +
        ' skin=' + JSON.stringify(res.skin || []));
      assert(res.ok === true, 'fallback: setPart ok', res.result);
      assert(res.result.chainCopied.length === 0, 'fallback: no copy', res.result.chainCopied);
      assert(res.result.chainFallback === 'no-chain', 'fallback: fallback no-chain',
        res.result.chainFallback);
      const c = await chainReport('pablo-bob->albert');
      assert(c.bones === 175, 'fallback: bone count unchanged (175)', c.bones);
      assert(c.hairBones === 0, 'fallback: no hair bones in skeleton', c.hairBones);
      await shot('head', 'ps6-fallback-bind-head.png');
      results.push({ case: 'fallback', ok: res.ok === true });
    }

    if (batch === 'reswap' || batch === 'all') {
      console.log('== reswap: Melissa then Bret onto Albert (setPart, no reset) ==');
      await loadTarget(ALBERT);
      const r1 = await page.evaluate(([s, d]) => window.ps3RunSlot(s, d), ['HAIR', MELISSA]);
      const n1 = r1.result && r1.result.chainCopied ? r1.result.chainCopied.length : -1;
      const c1 = await chainReport('reswap-first');
      console.log('first swap: copied=' + n1 + ' bones=' + c1.bones);
      assert(r1.ok === true && n1 >= 150, 'reswap: first swap copies the chain', { n1 });
      const r2 = await page.evaluate(([s, d]) => window.ps6SetPartDirect(s, d), ['HAIR', BRET]);
      const n2 = r2.result && r2.result.chainCopied ? r2.result.chainCopied.length : -1;
      const c2 = await chainReport('reswap-second');
      const hm = await page.evaluate(() => window.ps6HairMeshes());
      console.log('second swap: copied=' + n2 + ' bones=' + c2.bones +
        ' hairMeshes=' + JSON.stringify(hm));
      assert(r2.ok === true, 'reswap: second swap ok', r2.result);
      assert(n2 >= 100, 'reswap: second swap copies Bret chain', n2);
      assert(c2.bones === 175 + n2,
        'reswap: bones 175 + second chain (first chain removed)', c2.bones);
      assert(c2.dupNames.length === 0, 'reswap: no duplicate bone names', c2.dupNames);
      assert(hm.visible === 1 && hm.total === 1, 'reswap: exactly one M_Hair mesh', hm);
      await shot('head', 'ps6-reswap-bind-head.png');
      results.push({ case: 'reswap', ok: r2.ok === true, first: n1, second: n2 });
    }

    fs.writeFileSync(path.join(RENDERS, 'ps6-results-' + batch + '.json'),
      JSON.stringify({ batch, failures, results }, null, 1));
    console.log('results: ' + results.map((r) => r.case + '=' + (r.ok ? 'OK' : 'FAIL')).join(' '));
  } finally {
    await browser.close();
    server.close();
  }
  console.log(failures === 0 ? 'PS-6 PROOF PASSED (batch ' + batch + ')' : `PS-6 PROOF FAILED (${failures} failures)`);
  process.exitCode = failures === 0 ? 0 : 1;
})().catch((e) => { console.error('shooter crashed:', e); process.exit(2); });
