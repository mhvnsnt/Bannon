// probe5.mjs — hair-mesh state at each step: base -> setHair -> setColor.
// Answers which M_Hair is visible and what color it carries, with vertex
// counts to tell Nash's hair apart from Bret's copy (8,694 verts).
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
await page.evaluate(() => window.thumbLoadTarget('assets/models/2k26/kevin_nash/kevin_nash_default.glb'));
console.log('BASE: ' + JSON.stringify(await page.evaluate(() => window.thumbHairState())));
await page.evaluate(() => window.thumbHair('assets/models/2k26/bret_hart/bret_hart_1997.glb'));
console.log('AFTER setHair: ' + JSON.stringify(await page.evaluate(() => window.thumbHairState())));
await page.evaluate(() => window.thumbColor('HAIR', '#1a1a1a'));
console.log('AFTER setColor: ' + JSON.stringify(await page.evaluate(() => window.thumbHairState())));
await browser.close();
server.close();
console.log('done');
