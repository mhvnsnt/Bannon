// Probe: which requests fail in the harness page?
import { chromium } from 'playwright';

const browser = await chromium.launch().catch(() =>
    chromium.launch({ executablePath: `${process.env.HOME}/.cache/ms-playwright/chromium-1187/chrome-linux/chrome` }),
);
const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });
page.on('requestfailed', (r) => console.log('FAILED', r.url(), '—', r.failure()?.errorText));
page.on('response', (r) => { if (r.status() >= 400) console.log('HTTP', r.status(), r.url()); });
await page.goto('http://127.0.0.1:8765/');
await page.getByText('Create Your Superstar').first().waitFor({ timeout: 30000 });
await new Promise((r) => setTimeout(r, 3000));
await browser.close();
console.log('probe done');
