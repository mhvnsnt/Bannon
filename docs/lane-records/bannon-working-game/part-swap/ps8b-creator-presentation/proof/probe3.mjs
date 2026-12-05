// probe3.mjs — what does setHair(Bret) actually do on the Bannon model?
// Loads BANNON_rigged.glb in the thumb page, runs the brick's setHair with
// Bret's donor GLB, and reports: the brick result, the M_Hair meshes present
// after (name + visible + vertex count + bounding box), and a screenshot.
import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { chromium } from 'playwright';

const DIR = path.dirname(fileURLToPath(import.meta.url));
const MIME = {
    '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css',
    '.json': 'application/json', '.png': 'image/png', '.glb': 'model/gltf-binary',
};
const server = http.createServer((req, res) => {
    const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
    const file = path.join(DIR, urlPath === '/' ? 'thumb-page.html' : urlPath);
    if (!file.startsWith(DIR) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
        res.writeHead(404); res.end('not found'); return;
    }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
    fs.createReadStream(file).pipe(res);
});
await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
const port = server.address().port;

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
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
await page.goto(`http://127.0.0.1:${port}/thumb-page.html`, { waitUntil: 'load', timeout: 60000 });
await page.waitForFunction(() => window.__thumb && (window.__thumb.ready || window.__thumb.error), null, { timeout: 120000 });
const target = await page.evaluate(() => window.thumbLoadTarget('assets/models/BANNON_rigged.glb'));
console.log('target Bannon: ' + JSON.stringify(target));
await page.waitForTimeout(1000);
await page.locator('canvas').screenshot({ path: path.join(DIR, 'shots', 'DEBUG-bannon-base.png'), timeout: 120000 });
console.log('base shot taken');
const r = await page.evaluate(() => window.thumbHair('assets/models/2k26/bret_hart/bret_hart_1997.glb'));
console.log('setHair result: ' + JSON.stringify(r));
await page.waitForTimeout(1000);
const meshes = await page.evaluate(() => window.thumbInspect());
console.log('meshes after setHair: ' + JSON.stringify(meshes, null, 1));
await page.locator('canvas').screenshot({ path: path.join(DIR, 'shots', 'DEBUG-bannon-bret-hair.png'), timeout: 120000 });
console.log('hair shot taken');
await browser.close();
server.close();
console.log('done');
