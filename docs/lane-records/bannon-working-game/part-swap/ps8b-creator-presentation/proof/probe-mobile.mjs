// probe-mobile.mjs — verify the two mobile fixes (stacked header, zoom
// buttons bottom-left) at 412x915 without re-running the whole proof.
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
const page = await browser.newPage({ viewport: { width: 412, height: 915 } });
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
async function waitForText(text, budgetMs = 180000) {
    const start = Date.now();
    while (Date.now() - start < budgetMs) {
        const found = await page.evaluate((t) => {
            return [...document.querySelectorAll('*')].some((e) => e.children.length === 0 && (e.textContent || '').trim() === t);
        }, text).catch(() => false);
        if (found) return true;
        await sleep(15000);
    }
    return false;
}
const row = (label) => page.locator('button').filter({ has: page.locator('span', { hasText: new RegExp(`^${label.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}$`) }) }).first();
async function openRow(label, expectText) {
    await row(label).click({ timeout: 120000, force: true, noWaitAfter: true });
    await sleep(3000);
    if (await waitForText(expectText, 60000)) return;
    if ((await row(label).count()) > 0) await row(label).click({ timeout: 120000, force: true, noWaitAfter: true });
    if (!(await waitForText(expectText, 180000))) throw new Error(`openRow(${label}): '${expectText}' missing`);
}

await page.goto(`http://127.0.0.1:${port}/`, { waitUntil: 'load', timeout: 120000 });
if (!(await waitForText('Create Your Superstar'))) throw new Error('menu never loaded');
await sleep(5000);
// Header check: is the wrestler name fully inside the viewport?
const header = await page.evaluate(() => {
    const el = [...document.querySelectorAll('div')].find((d) => d.textContent.trim() === 'John Bannon');
    if (!el) return 'name not found';
    const r = el.getBoundingClientRect();
    return `name right=${Math.round(r.right)} viewport=412 fits=${r.right <= 412}`;
});
console.log('header: ' + header);
// Zoom buttons check: are FULL/HEAD visible (not covered by the logger)?
const zoom = await page.evaluate(() => {
    const btns = [...document.querySelectorAll('button')].filter((b) => b.textContent.trim() === 'FULL' || b.textContent.trim() === 'HEAD');
    return btns.map((b) => {
        const r = b.getBoundingClientRect();
        const top = document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2);
        return `${b.textContent.trim()} at (${Math.round(r.left)},${Math.round(r.top)}) covered=${!(top === b || b.contains(top))}`;
    }).join(' | ');
});
console.log('zoom: ' + zoom);
const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
console.log('overflow: ' + overflow + 'px');
await page.screenshot({ path: path.join(DIR, 'shots', 'FIX-m01-menu-mobile.png'), timeout: 120000 });
await openRow('Face', 'Hair & Facial Hair');
await openRow('Hair & Facial Hair', 'Hair Style');
await sleep(2000);
await page.screenshot({ path: path.join(DIR, 'shots', 'FIX-m02-hair-mobile.png'), timeout: 120000 });
await page.evaluate(() => {
    const el = [...document.querySelectorAll('*')].find((e) => e.children.length === 0 && e.textContent.trim() === 'Beard Styles');
    if (el) el.scrollIntoView({ block: 'start' });
});
await sleep(1000);
await page.screenshot({ path: path.join(DIR, 'shots', 'FIX-m03-facial-hair-mobile.png'), timeout: 120000 });
await browser.close();
server.close();
console.log('done');
