// probe4.mjs — why is Bret's hair GRAY (not near-black) on Nash?
// Loads the Nash GLB in the thumb page, runs setHair(Bret) + setColor
// ('HAIR', '#1a1a1a') exactly as the preview does, and reports the brick
// results + the M_Hair material state + a head screenshot.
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
await page.goto(`http://127.0.0.1:${port}/thumb-page.html`, { waitUntil: 'load', timeout: 60000 });
await page.waitForFunction(() => window.__thumb && (window.__thumb.ready || window.__thumb.error), null, { timeout: 120000 });
const target = await page.evaluate(() => window.thumbLoadTarget('assets/models/2k26/kevin_nash/kevin_nash_default.glb'));
console.log('target Nash: ' + JSON.stringify(target));
await page.waitForTimeout(1000);
await page.locator('canvas').screenshot({ path: path.join(DIR, 'shots', 'DEBUG-nash-base.png'), timeout: 120000 });
console.log('nash base shot taken');
const r = await page.evaluate(() => window.thumbHair('assets/models/2k26/bret_hart/bret_hart_1997.glb'));
console.log('setHair result: ' + JSON.stringify(r));
await page.waitForTimeout(1000);
await page.locator('canvas').screenshot({ path: path.join(DIR, 'shots', 'DEBUG-nash-bret-hair.png'), timeout: 120000 });
console.log('nash+bret shot taken');
const c = await page.evaluate(() => window.thumbColor('HAIR', '#1a1a1a'));
console.log('setColor result: ' + JSON.stringify(c));
await page.waitForTimeout(1000);
await page.locator('canvas').screenshot({ path: path.join(DIR, 'shots', 'DEBUG-nash-bret-hair-black.png'), timeout: 120000 });
console.log('nash+bret+black shot taken');
await browser.close();
server.close();
console.log('done');
