// probe2.mjs — reproduce the goBack failure: hair panel -> donor pick ->
// beard pick -> color -> Back, logging timestamps + the post-Back state.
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
await new Promise((resolve) => server.listen(8767, '127.0.0.1', resolve));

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
const t0 = Date.now();
const log = (m) => console.log(`[+${((Date.now() - t0) / 1000).toFixed(1)}s] ${m}`);
// Is the main thread responsive? A trivial evaluate with a short timeout.
async function responsive() {
    const start = Date.now();
    try {
        await page.evaluate(() => 1 + 1, { timeout: 10000 });
        return `${Date.now() - start}ms`;
    } catch {
        return `BLOCKED >${Date.now() - start}ms`;
    }
}

await page.goto('http://127.0.0.1:8767/');
await page.getByText('Create Your Superstar').first().waitFor({ timeout: 30000 });
await sleep(4000);
log('menu up, responsive: ' + await responsive());
const row = (label) => page.locator('button').filter({ has: page.locator('span', { hasText: new RegExp(`^${label}$`) }) }).first();
await row('Face').click({ timeout: 120000, force: true, noWaitAfter: true });
await page.getByText('Hair & Facial Hair').first().waitFor({ timeout: 60000 });
log('face screen up, responsive: ' + await responsive());
await row('Hair & Facial Hair').click({ timeout: 120000, force: true, noWaitAfter: true });
await sleep(2000);
// K2 lists need two taps: first selects, second opens.
if (!(await page.getByText('Hair Style').first().isVisible().catch(() => false))) {
    await row('Hair & Facial Hair').click({ timeout: 120000, force: true, noWaitAfter: true });
}
await page.getByText('Hair Style').first().waitFor({ timeout: 60000 });
await sleep(1500);
log('hair panel up, responsive: ' + await responsive());
await page.locator('button[title="hair_donor_bret_hart"]').click({ timeout: 120000, force: true, noWaitAfter: true });
log('bret tile clicked');
await sleep(5000);
log('after donor pick, responsive: ' + await responsive());
await page.evaluate(() => {
    const el = [...document.querySelectorAll('*')].find((e) => e.children.length === 0 && e.textContent.trim() === 'Beard Styles');
    if (el) el.scrollIntoView({ block: 'start' });
});
await page.getByText('Full Beard', { exact: true }).first().click({ timeout: 120000, force: true, noWaitAfter: true });
log('full beard tile clicked');
await sleep(1000);
await page.locator('input[type="color"]').last().fill('#8a8378');
log('beard color filled');
await sleep(5000);
log('after beard+color, responsive: ' + await responsive());
// The caption text, if any (setHair failure note would be here).
const caption = await page.evaluate(() => {
    const el = [...document.querySelectorAll('div')].find((d) => d.className.includes('bg-neutral-950/80') && d.textContent.length > 0 && d.textContent.length < 300);
    return el ? el.textContent : '(no caption)';
}).catch(() => '(evaluate failed)');
log('preview caption: ' + caption);
await page.getByRole('button', { name: 'Back' }).last().click({ timeout: 120000, force: true, noWaitAfter: true });
log('back clicked');
await sleep(5000);
log('after back, responsive: ' + await responsive());
const text = await page.locator('body').innerText({ timeout: 15000 }).catch(() => '(body unreadable)');
log('body after back: ' + text.split('\n').slice(0, 20).join(' | '));
await page.screenshot({ path: path.join(DIR, 'shots', 'DEBUG-probe2-after-back.png'), timeout: 120000 }).catch((e) => log('screenshot failed: ' + e.message));
await browser.close();
server.close();
log('done');
