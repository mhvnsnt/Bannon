#!/usr/bin/env node
// Node driver: starts the Vite server, opens headless Chrome, renders shots
// frame-by-frame to renders/<SHOT>/f_00000.png, then encodes each shot to mp4.
// Usage: node render.mjs [--shots S4,S5a] [--no-encode] [--chrome /usr/bin/google-chrome]
import { createServer } from 'vite';
import { chromium } from 'playwright-core';
import fs from 'node:fs';
import path from 'node:path';
import { execFileSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
const args = process.argv.slice(2);
const opt = (k, d) => { const i = args.indexOf(k); return i >= 0 ? args[i + 1] : d; };
const only = opt('--shots', null)?.split(',');
const OUT = path.resolve(opt('--out', path.join(here, '..', 'renders')));
const chromePath = opt('--chrome', '/usr/bin/google-chrome');
const encode = !args.includes('--no-encode');
const VW = Number(opt('--w', 1920)), VH = Number(opt('--h', 1080));
const EVERY = Number(opt('--every', 1)); // QA: render every Nth frame only (Stick-Up kit)

const server = await createServer({ configFile: path.join(here, 'vite.config.mjs') });
await server.listen();
const url = server.resolvedUrls?.local?.[0] ?? `http://localhost:${server.config.server.port}/`;
const browser = await chromium.launch({ executablePath: chromePath, headless: true,
  args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', `--window-size=${VW},${VH}`] });
const page = await browser.newPage({ viewport: { width: VW, height: VH } });
const logs = [];
page.on('console', (m) => { logs.push(`[${m.type()}] ${m.text()}`); });
page.on('pageerror', (e) => logs.push(`[pageerror] ${e.message}`));
await page.goto(url + `?w=${VW}&h=${VH}`);
try { await page.waitForFunction(() => window.__bf?.ready === true, null, { timeout: 120000 }); }
catch (e) { console.error(logs.join('\n')); throw e; }
console.log('init', await page.evaluate(() => window.__bf.init()));
const shots = await page.evaluate(() => window.__bf.shots);
const report = {};
for (const s of shots) {
  if (only && !only.includes(s.id)) continue;
  const t0 = Date.now();
  const setup = await page.evaluate((id) => window.__bf.setup(id), s.id);
  const dir = path.join(OUT, s.id); fs.rmSync(dir, { recursive: true, force: true }); fs.mkdirSync(dir, { recursive: true });
  for (let i = 0; i < s.frames; i += EVERY) {
    const data = await page.evaluate((i) => window.__bf.frame(i), i);
    fs.writeFileSync(path.join(dir, `f_${String(i).padStart(5, '0')}.png`), Buffer.from(data.split(',')[1], 'base64'));
  }
  let mp4 = null;
  if (encode) {
    mp4 = path.join(OUT, `${s.id}.mp4`);
    execFileSync('ffmpeg', ['-y', '-loglevel', 'error', '-framerate', '30', '-i', path.join(dir, 'f_%05d.png'),
      '-c:v', 'libx264', '-preset', 'medium', '-crf', '16', '-pix_fmt', 'yuv420p', mp4]);
  }
  report[s.id] = { frames: s.frames, setup, seconds: (Date.now() - t0) / 1000, mp4 };
  console.log(s.id, JSON.stringify(report[s.id]));
}
const rp = path.join(OUT, 'render_report.json');
const prev = fs.existsSync(rp) ? JSON.parse(fs.readFileSync(rp, 'utf8')) : {};
fs.writeFileSync(rp, JSON.stringify({ ...prev, ...report }, null, 2));
fs.writeFileSync(path.join(OUT, 'browser_console.log'), logs.join('\n'));
await browser.close(); await server.close();
