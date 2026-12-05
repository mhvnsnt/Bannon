// Debug probe: where do the two goBacks from the Head & Face panel land?
import { chromium } from 'playwright';

const browser = await chromium.launch().catch(() =>
    chromium.launch({ executablePath: `${process.env.HOME}/.cache/ms-playwright/chromium-1187/chrome-linux/chrome` }),
);
const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
function escapeRegExp(s) { return s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'); }
function rowButton(label) {
    return page.locator('button').filter({ has: page.locator('span', { hasText: new RegExp(`^${escapeRegExp(label)}$`) }) }).first();
}
async function openRow(label, expectText) {
    const row = rowButton(label);
    await row.click();
    await sleep(300);
    const appeared = expectText ? await page.getByText(expectText).first().isVisible().catch(() => false) : false;
    if (!appeared && (await row.count()) > 0) { await row.click(); await sleep(300); }
    if (expectText) await page.getByText(expectText).first().waitFor({ timeout: 10000 });
}
async function dump(tag) {
    const title = await page.locator('h1, h2').first().textContent().catch(() => '?');
    const text = (await page.locator('body').innerText()).split('\n').slice(0, 12).join(' | ');
    console.log(`${tag} :: h=${title} :: ${text}`);
}
await page.goto('http://127.0.0.1:8765/');
await page.getByText('Create Your Superstar').first().waitFor({ timeout: 30000 });
await openRow('Face', 'Hair & Facial Hair');
await openRow('Head & Face', 'Head Shape');
await dump('in Head & Face panel');
await page.screenshot({ path: '/tmp/probe-face-full.png', fullPage: true });
console.log('fullPage shot taken');
await dump('after fullPage shot');
const backs = page.getByRole('button', { name: 'Back' });
console.log('Back buttons:', await backs.count());
for (let i = 0; i < await backs.count(); i++) {
    console.log('  back', i, JSON.stringify((await backs.nth(i).textContent())?.trim()));
}
await backs.first().click();
await sleep(500);
await dump('after 1st Back');
await page.getByRole('button', { name: 'Back' }).first().click();
await sleep(500);
await dump('after 2nd Back');
await browser.close();
