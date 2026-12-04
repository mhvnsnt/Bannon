#!/usr/bin/env node
// Render SVG logo sources to 512x512 transparent PNGs via headless Chromium.
// Usage: node render_svg.cjs [svgDir] [outDir]
const fs = require('fs');
const path = require('path');
const { chromium } = require('/home/hatch/workspace/bannon-2k-wireup/harness/node_modules/playwright');

const svgDir = process.argv[2] || path.join(__dirname, 'src');
const outDir = process.argv[3] || path.join(__dirname, 'gen');
fs.mkdirSync(outDir, { recursive: true });

(async () => {
  const browser = await chromium.launch({ headless: true, args: ['--no-sandbox', '--disable-dev-shm-usage'] });
  const page = await browser.newPage({ viewport: { width: 512, height: 512 }, deviceScaleFactor: 2 });
  const files = fs.readdirSync(svgDir).filter(f => f.endsWith('.svg')).sort();
  for (const f of files) {
    const svg = fs.readFileSync(path.join(svgDir, f), 'utf8');
    await page.setContent(`<html><body style="margin:0;padding:0;background:transparent">${svg}</body></html>`);
    await page.waitForTimeout(150);
    const out = path.join(outDir, f.replace(/\.svg$/, '.png'));
    await page.screenshot({ path: out, omitBackground: true });
    console.log('rendered', out, fs.statSync(out).size, 'bytes');
  }
  await browser.close();
  console.log('done', files.length);
})().catch(e => { console.error(e); process.exit(1); });
