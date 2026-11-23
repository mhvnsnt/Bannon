// CDP screenshot driver (no playwright dependency): navigates to a
// render.html URL, polls document.title until it starts with READY,
// then captures a 1280x720 PNG. Usage:
//   node /tmp/shoot_cdp.mjs <baseUrl> <scene> <view> <out.png> [...]
// Each shot is a separate chrome invocation via one shared browser.
import { spawn } from 'node:child_process';
import fs from 'node:fs';

const CHROME = process.env.HOME + '/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome';
const PORT = 9333;
const jobs = [];
for (let i = 2; i < process.argv.length; i += 4) {
  jobs.push({ base: process.argv[i], scene: process.argv[i+1], view: process.argv[i+2], out: process.argv[i+3] });
}
if (!jobs.length) { console.error('no jobs'); process.exit(2); }

const chrome = spawn(CHROME, [
  '--headless=new', '--no-sandbox', '--disable-gpu-sandbox',
  '--use-angle=swiftshader', '--enable-unsafe-swiftshader',
  '--disable-dev-shm-usage', '--window-size=1280,720',
  `--remote-debugging-port=${PORT}`, '--user-data-dir=/tmp/chrome-cdp-profile',
  'about:blank',
], { stdio: 'ignore' });

const sleep = (ms) => new Promise(r => setTimeout(r, ms));
async function getWsUrl() {
  for (let i = 0; i < 50; i++) {
    try {
      const res = await fetch(`http://127.0.0.1:${PORT}/json/list`);
      const list = await res.json();
      const page = list.find(t => t.type === 'page');
      if (page) return page.webSocketDebuggerUrl;
    } catch (e) {}
    await sleep(500);
  }
  throw new Error('no CDP endpoint');
}

const ws = new WebSocket(await getWsUrl());
await new Promise((res, rej) => { ws.onopen = res; ws.onerror = rej; });
let id = 0;
const pending = new Map();
const events = [];
ws.onmessage = (ev) => {
  const m = JSON.parse(ev.data);
  if (m.id && pending.has(m.id)) { pending.get(m.id)(m); pending.delete(m.id); }
  else if (m.method) events.push(m);
};
function send(method, params = {}) {
  const mid = ++id;
  ws.send(JSON.stringify({ id: mid, method, params }));
  return new Promise((res) => pending.set(mid, res));
}
await send('Page.enable');
await send('Runtime.enable');

let failures = 0;
for (const job of jobs) {
  const url = `${job.base}/render.html?scene=${job.scene}&view=${job.view}`;
  await send('Page.navigate', { url });
  let title = '';
  const t0 = Date.now();
  while (Date.now() - t0 < 90000) {
    const r = await send('Runtime.evaluate', { expression: 'document.title', returnByValue: true });
    title = r?.result?.result?.value || '';
    if (title.startsWith('READY')) break;
    if (title.startsWith('ERROR')) break;
    await sleep(1000);
  }
  if (!title.startsWith('READY')) {
    console.log(`FAIL ${job.scene} ${job.view} title=${JSON.stringify(title)}`);
    failures++;
    continue;
  }
  const tris = await send('Runtime.evaluate', { expression: 'window.__tris', returnByValue: true });
  const shot = await send('Page.captureScreenshot', { format: 'png' });
  const buf = Buffer.from(shot.result.data, 'base64');
  fs.writeFileSync(job.out, buf);
  console.log(`SHOT ${job.scene} ${job.view} tris~${tris?.result?.result?.value} -> ${job.out} ${buf.length} bytes`);
}
ws.close();
chrome.kill();
process.exit(failures ? 1 : 0);
