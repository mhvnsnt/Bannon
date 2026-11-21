// screenshot.mjs — renders each harness screen in headless Chrome and saves a PNG.
// Usage: npm run dev (in another shell) then: node screenshot.mjs
// Screens list is filled in at assembly time.
import { chromium } from 'playwright';
import fs from 'node:fs';

const CHROME = '/home/hatch/workspace/bannon-2k-wireup/harness/browsers/chrome-headless-shell-linux64/chrome-headless-shell';
const BASE = 'http://127.0.0.1:5173';

const SCREENS = (process.env.SCREENS || '').split(',').filter(Boolean);

if (SCREENS.length === 0) {
  console.error('Set SCREENS env var, e.g. SCREENS=moveset,caw,attire node screenshot.mjs');
  process.exit(1);
}

fs.mkdirSync('shots', { recursive: true });
const browser = await chromium.launch({ executablePath: CHROME, args: ['--no-sandbox', '--disable-gpu'] });
const page = await browser.newPage({ viewport: { width: 1280, height: 720 } });
for (const s of SCREENS) {
  await page.goto(`${BASE}/#/${s}`, { waitUntil: 'networkidle' });
  await page.waitForTimeout(600);
  await page.screenshot({ path: `shots/${s}.png` });
  console.log(`shot shots/${s}.png`);
}
await browser.close();
