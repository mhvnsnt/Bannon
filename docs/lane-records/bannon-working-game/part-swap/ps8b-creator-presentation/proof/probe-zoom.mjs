import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { chromium } from 'playwright';
const DIR = path.dirname(fileURLToPath(import.meta.url));
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.json': 'application/json', '.png': 'image/png', '.glb': 'model/gltf-binary' };
const server = http.createServer((req, res) => {
    const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
    const file = path.join(DIR, urlPath === '/' ? 'index.html' : urlPath);
    if (!file.startsWith(DIR) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) { res.writeHead(404); res.end('nf'); return; }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
    fs.createReadStream(file).pipe(res);
});
await new Promise((r) => server.listen(0, '127.0.0.1', r));
const port = server.address().port;
let browser;
try {
    browser = await chromium.launch();
} catch {
    browser = await chromium.launch({
        executablePath: path.join(process.env.HOME, '.cache/ms-playwright/chromium-1187/chrome-linux/chrome'),
    });
}
const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });
await page.goto(`http://127.0.0.1:${port}/`, { waitUntil: 'load', timeout: 120000 });
await page.waitForTimeout(15000);
const info = await page.evaluate(() => {
    const btn = [...document.querySelectorAll('button')].find((b) => b.textContent.trim() === 'FULL');
    if (!btn) return 'no FULL button';
    const div = btn.parentElement;
    const cs = getComputedStyle(div);
    const r = div.getBoundingClientRect();
    const parent = div.parentElement.getBoundingClientRect();
    return JSON.stringify({
        classes: div.className,
        rect: { left: Math.round(r.left), width: Math.round(r.width), bottom: Math.round(r.bottom) },
        parentRect: { left: Math.round(parent.left), width: Math.round(parent.width) },
        computedLeft: cs.left, computedTransform: cs.transform, computedBottom: cs.bottom,
    }, null, 1);
});
console.log(info);
await browser.close();
server.close();
