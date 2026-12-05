// probe.mjs — debug the Face-row click: load, click Face, dump state.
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
    const file = path.join(DIR, urlPath === '/' ? 'index.html' : urlPath);
    if (!file.startsWith(DIR) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
        res.writeHead(404); res.end('not found'); return;
    }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
    fs.createReadStream(file).pipe(res);
});
await new Promise((resolve) => server.listen(8766, '127.0.0.1', resolve));

let browser;
try {
    browser = await chromium.launch();
} catch {
    browser = await chromium.launch({
        executablePath: path.join(process.env.HOME, '.cache/ms-playwright/chromium-1187/chrome-linux/chrome'),
    });
}
const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });
page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));
page.on('console', (m) => { if (m.type() === 'error') console.log('[console:error] ' + m.text()); });
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

await page.goto('http://127.0.0.1:8766/');
await page.getByText('Create Your Superstar').first().waitFor({ timeout: 30000 });
await sleep(5000);
const faceRow = page.locator('button').filter({ has: page.locator('span', { hasText: /^Face$/ }) }).first();
console.log('face row count:', await page.locator('button').filter({ has: page.locator('span', { hasText: /^Face$/ }) }).count());
console.log('face row visible:', await faceRow.isVisible());
await faceRow.click({ timeout: 120000 });
console.log('clicked once');
await sleep(2000);
let text = (await page.locator('body').innerText()).split('\n').slice(0, 25).join(' | ');
console.log('after 1 click:', text);
await page.screenshot({ path: path.join(DIR, 'shots', 'DEBUG-after-1-click.png'), timeout: 120000 });
await faceRow.click({ timeout: 120000 }).catch((e) => console.log('2nd click failed: ' + e.message));
console.log('clicked twice');
await sleep(2000);
text = (await page.locator('body').innerText()).split('\n').slice(0, 25).join(' | ');
console.log('after 2 clicks:', text);
await page.screenshot({ path: path.join(DIR, 'shots', 'DEBUG-after-2-clicks.png'), timeout: 120000 });
await browser.close();
server.close();
console.log('done');
