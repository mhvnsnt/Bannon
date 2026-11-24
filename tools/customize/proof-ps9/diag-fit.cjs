// diag-fit.cjs — PS-9-fix diagnosis: for named slots, swap onto the plan
// target, run ps9FitDiag (bind-space: garment vs body band profile,
// per-leg profile, cover-mesh test), then pose + run the S4c raycast
// and shoot posed-full + posed-tq renders.
//
//   node proof/diag-fit.cjs BRASSIERE OUTFITS TOPS SHOES JACKETS [--morph]
//
// --morph adds the Tensai Body_Tensai@1.0 spot for JACKETS (and TIGHTS
// as a control). Output: work/diag-fit-<tag>.json + renders/ps9fix-*.
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const RENDERS = path.join(WORKDIR, 'renders');
const PLAN = JSON.parse(fs.readFileSync(
  path.join(WORKDIR, 'repo', 'tools', 'mcd2glb', 'swap_gate_pool.json'), 'utf8'));
const MIME = { '.html': 'text/html', '.js': 'text/javascript',
  '.json': 'application/json', '.png': 'image/png', '.glb': 'model/gltf-binary' };

function findChromium() {
  const base = path.join(process.env.HOME, '.cache', 'ms-playwright');
  for (const d of fs.readdirSync(base).filter((x) => x.startsWith('chromium-') && !x.includes('headless')).sort().reverse()) {
    for (const c of [path.join(base, d, 'chrome-linux64', 'chrome'), path.join(base, d, 'chrome-linux', 'chrome')]) {
      if (fs.existsSync(c)) return c;
    }
  }
  throw new Error('no chromium');
}
function slug(s) { return s.toLowerCase().replace(/_/g, '-'); }
function glbUrl(f) { return 'assets/glb/' + f; }
async function screenshotWithRetry(page, file, attempts = 3) {
  let lastErr;
  for (let i = 0; i < attempts; i++) {
    try { await page.screenshot({ path: file, timeout: 180000 }); return; }
    catch (e) { lastErr = e; console.log('  screenshot attempt ' + (i + 1) + ' failed, retrying...'); await page.waitForTimeout(2000); }
  }
  throw lastErr;
}
function saveOut(out, morph) {
  // Merge into the accumulating file so per-slot runs (kept short
  // because long Playwright runs get SIGTERM'd) combine into one record.
  const file = path.join(WORKDIR, 'work', 'diag-fit-' + (morph ? 'morph' : 'base') + '.json');
  let merged = { slots: {}, morph: {} };
  try { merged = JSON.parse(fs.readFileSync(file, 'utf8')); } catch (e) { /* first write */ }
  Object.assign(merged.slots, out.slots);
  Object.assign(merged.morph, out.morph);
  fs.writeFileSync(file, JSON.stringify(merged, null, 1));
}

const args = process.argv.slice(2).filter((a) => !a.startsWith('--'));
const morph = process.argv.includes('--morph') || process.argv.includes('--morph-only');
const morphOnly = process.argv.includes('--morph-only');
const SLOTS = morphOnly ? [] : (args.length ? args : ['BRASSIERE', 'OUTFITS', 'TOPS', 'SHOES', 'JACKETS']);
const COVER = { JACKETS: 'M_Outfit' }; // Albert's singlet under the jacket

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
extractBricks();

(async () => {
  const server = http.createServer((req, res) => {
    try {
      const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
      const file = path.join(WORKDIR, urlPath);
      if (!file.startsWith(WORKDIR) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
        res.writeHead(404); res.end('nf'); return;
      }
      res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
      fs.createReadStream(file).pipe(res);
    } catch (e) { res.writeHead(500); res.end(String(e)); }
  });
  await new Promise((r) => server.listen(0, '127.0.0.1', r));
  const port = server.address().port;
  const browser = await chromium.launch({ executablePath: findChromium(),
    args: ['--no-sandbox', '--disable-gpu', '--use-gl=swiftshader'] });
  const page = await browser.newPage({ viewport: { width: 640, height: 800 } });
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));
  const out = { slots: {}, morph: {} };
  let loaded = null;
  async function loadTarget(name) {
    if (loaded === name) return;
    const r = await page.evaluate((u) => window.ps3LoadTarget(u), glbUrl(PLAN.targets[name].file));
    console.log('target ' + name + ': ' + JSON.stringify(r));
    loaded = name;
  }
  try {
    await page.goto('http://127.0.0.1:' + port + '/proof/ps9-proof.html', { waitUntil: 'load', timeout: 60000 });
    await page.waitForFunction(() => window.__ps3 && (window.__ps3.ready || window.__ps3.error), null, { timeout: 180000 });
    const boot = await page.evaluate(() => window.__ps3.status);
    console.log('brick version: ' + (boot && boot.version));
    for (const slot of SLOTS) {
      const entry = PLAN.slots[slot];
      if (!entry) { console.log('unknown slot ' + slot); continue; }
      await loadTarget(entry.target);
      const res = await page.evaluate(([s, d]) => window.ps3RunSlot(s, d), [slot, glbUrl(entry.donor_file)]);
      console.log('slot ' + slot + ' on ' + entry.target + ': ok=' + (res && res.ok));
      const diag = await page.evaluate(([c, s]) => window.ps9FitDiag(c, s), [COVER[slot] || null, slot]);
      const bounds = await page.evaluate(() => window.ps3MeshBounds());
      await page.evaluate(() => window.ps3Pose(true));
      await page.evaluate(() => window.ps3Camera('full'));
      await page.waitForTimeout(300);
      await screenshotWithRetry(page, path.join(RENDERS, `ps9fix-${slug(slot)}-posed-full.png`));
      let raycast = null;
      if (entry.stage_c_raycast) {
        raycast = await page.evaluate(() => { window.ps9RaycastBrute = true; return window.ps9Raycast(); });
        const rc = raycast || {};
        console.log('  raycast ' + slot + ': exposed ' + rc.exposed + '/' + rc.tested +
          ' ' + (rc.diagnosis || '-') + ' mean_d ' + rc.mean_d_mm +
          ' samples ' + JSON.stringify((rc.samples || []).map((s) => [s.p, s.d])));
      }
      await page.evaluate(() => window.ps3Camera('tq'));
      await page.waitForTimeout(300);
      await screenshotWithRetry(page, path.join(RENDERS, `ps9fix-${slug(slot)}-posed-tq.png`));
      await page.evaluate(() => window.ps3Pose(false));
      out.slots[slot] = { target: entry.target, ok: !!(res && res.ok), diag, bounds, raycast };
      saveOut(out, morph);
      console.log('  diag ' + slot + ': ' + JSON.stringify(diag).slice(0, 600));
    }
    if (morph) {
      await loadTarget('Tensai');
      await page.evaluate(() => window.ps3SetMorphAll('Body_Tensai', 0));
      for (const s of ['JACKETS', 'TIGHTS']) {
        const donor = glbUrl(PLAN.slots[s].donor_file);
        const res = await page.evaluate(([sl, d, t, w]) => window.ps3RunSlotMorph(sl, d, t, w),
          [s, donor, 'Body_Tensai', 1.0]);
        console.log('morph ' + s + ' Tensai@1.0: ok=' + (res && res.ok));
        const diag = await page.evaluate(([c, s]) => window.ps9FitDiag(c, s), [COVER[s] || null, s]);
        await page.evaluate(() => window.ps3Pose(true));
        await page.evaluate(() => window.ps3Camera('full'));
        await page.waitForTimeout(300);
        await screenshotWithRetry(page, path.join(RENDERS, `ps9fix-${slug(s)}-tensai-posed-full.png`));
        const raycast = await page.evaluate(() => { window.ps9RaycastBrute = true; return window.ps9Raycast(); });
        const rc = raycast || {};
        console.log('  raycast ' + s + ' (morphed): exposed ' + rc.exposed + '/' + rc.tested +
          ' ' + (rc.diagnosis || '-') + ' mean_d ' + rc.mean_d_mm +
          ' samples ' + JSON.stringify((rc.samples || []).map((sm) => [sm.p, sm.d])));
        await page.evaluate(() => window.ps3Camera('tq'));
        await page.waitForTimeout(300);
        await screenshotWithRetry(page, path.join(RENDERS, `ps9fix-${slug(s)}-tensai-posed-tq.png`));
        await page.evaluate(() => window.ps3Pose(false));
        out.morph[s] = { diag, raycast };
        saveOut(out, true);
      }
    }
    const tag = 'diag-fit-' + (morph ? 'morph' : 'base');
    saveOut(out, morph);
    console.log('wrote work/' + tag + '.json');
  } finally {
    await browser.close();
    server.close();
  }
})().catch((e) => { console.error('diag crashed:', e); process.exit(2); });
