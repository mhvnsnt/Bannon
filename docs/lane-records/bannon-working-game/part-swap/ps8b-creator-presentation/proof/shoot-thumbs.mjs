// shoot-thumbs.mjs — renders one thumbnail per donor hair (PS-8b).
//
//   node proof/shoot-thumbs.mjs [--limit N] [--only key1,key2]
//
// Serves proof/ over HTTP, loads thumb-page.html (vendored three r128 +
// the CUSTOMIZE v1.5.0 brick), loads the neutral Albert target once, then
// per donor: reset + setHair(donor GLB) -> head camera -> screenshot the
// 256x256 canvas into proof/assets/creation/thumbs/hair/<key>.png.
//
// Only donors that landed on disk (download_log.json) are attempted.
// Results go to proof/assets/creation/thumbs/results.json. Exit 0 = every
// attempted donor rendered; a failed setHair is recorded, not fatal (the
// gallery is generated from the rendered subset).
import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { chromium } from 'playwright';

const DIR = path.dirname(fileURLToPath(import.meta.url));
const WORK = path.resolve(DIR, '..');
const THUMBS = path.join(DIR, 'assets', 'creation', 'thumbs', 'hair');
fs.mkdirSync(THUMBS, { recursive: true });

const MIME = {
    '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
    '.png': 'image/png', '.jpg': 'image/jpeg', '.glb': 'model/gltf-binary',
    '.css': 'text/css',
};
const server = http.createServer((req, res) => {
    try {
        const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
        const file = path.join(DIR, urlPath === '/' ? 'thumb-page.html' : urlPath);
        if (!file.startsWith(DIR) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
            res.writeHead(404); res.end('not found: ' + urlPath); return;
        }
        res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
        fs.createReadStream(file).pipe(res);
    } catch (e) {
        res.writeHead(500); res.end(String(e));
    }
});
await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
const port = server.address().port;

const picks = JSON.parse(fs.readFileSync(path.join(WORK, 'donor_hair_picks.json'), 'utf8'));
const log = JSON.parse(fs.readFileSync(path.join(WORK, 'download_log.json'), 'utf8'));
const landed = new Set(Object.keys(log.ok ?? {}));
const args = process.argv.slice(2);
const limitArg = args.find((a) => a.startsWith('--limit='))?.split('=')[1];
const onlyArg = args.find((a) => a.startsWith('--only='))?.split('=')[1];
const onlySet = onlyArg ? new Set(onlyArg.split(',')) : null;
let donors = Object.entries(picks)
    .filter(([, e]) => landed.has(e.glb))
    .map(([key, e]) => ({ key, glb: e.glb }))
    .sort((a, b) => a.key.localeCompare(b.key));
if (onlySet) donors = donors.filter((d) => onlySet.has(d.key));
if (limitArg) donors = donors.slice(0, Number(limitArg));
console.log(`donors to render: ${donors.length}`);

let browser;
try {
    browser = await chromium.launch();
} catch {
    browser = await chromium.launch({
        executablePath: path.join(process.env.HOME, '.cache/ms-playwright/chromium-1187/chrome-linux/chrome'),
    });
}
const page = await browser.newPage({ viewport: { width: 256, height: 256 } });
page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));
page.on('console', (m) => { if (m.type() === 'error') console.log('[page:error] ' + m.text()); });

const results = {};
let failures = 0;
try {
    await page.goto(`http://127.0.0.1:${port}/thumb-page.html`, { waitUntil: 'load', timeout: 60000 });
    await page.waitForFunction(() => window.__thumb && (window.__thumb.ready || window.__thumb.error),
        null, { timeout: 120000 });
    const boot = await page.evaluate(() => ({ ready: window.__thumb.ready, error: window.__thumb.error }));
    if (!boot.ready) {
        console.error('BOOT FAILED: ' + boot.error);
        process.exitCode = 2;
    } else {
        const target = await page.evaluate(() => window.thumbLoadTarget('assets/glb-target-albert.glb'));
        console.log('target Albert: ' + JSON.stringify(target));
        if (!target.ok) {
            console.error('TARGET FAILED');
            process.exitCode = 2;
        } else {
            for (const [i, d] of donors.entries()) {
                const out = path.join(THUMBS, `${d.key}.png`);
                if (fs.existsSync(out) && fs.statSync(out).size > 0) {
                    console.log(`[${i + 1}/${donors.length}] SKIP (on disk) ${d.key}`);
                    results[d.key] = { ok: true, skipped: true };
                    continue;
                }
                let r;
                try {
                    r = await page.evaluate((u) => window.thumbHair(u), d.glb);
                } catch (e) {
                    console.log(`[${i + 1}/${donors.length}] FAIL ${d.key}: evaluate threw: ${e.message}`);
                    results[d.key] = { ok: false, result: 'evaluate-threw: ' + e.message };
                    failures++;
                    continue;
                }
                await page.waitForTimeout(300);
                if (r && r.ok) {
                    try {
                        await page.locator('canvas').screenshot({ path: out, timeout: 120000 });
                    } catch (e) {
                        console.log(`[${i + 1}/${donors.length}] FAIL ${d.key}: screenshot timed out under load`);
                        results[d.key] = { ok: false, result: 'screenshot-timeout' };
                        failures++;
                        continue;
                    }
                    const sz = fs.statSync(out).size;
                    console.log(`[${i + 1}/${donors.length}] OK ${d.key} (${sz}B)`);
                    results[d.key] = { ok: true, bytes: sz };
                } else {
                    console.log(`[${i + 1}/${donors.length}] FAIL ${d.key}: ${JSON.stringify(r?.result ?? r)}`);
                    results[d.key] = { ok: false, result: r?.result ?? r };
                    failures++;
                }
            }
        }
    }
} finally {
    await browser.close();
    server.close();
}
fs.writeFileSync(path.join(THUMBS, '..', 'results.json'), JSON.stringify({ failures, results }, null, 1));
const okCount = Object.values(results).filter((r) => r.ok).length;
console.log(`\nthumbs: ${okCount} ok, ${failures} failed`);
process.exitCode = failures === 0 ? 0 : 1;
