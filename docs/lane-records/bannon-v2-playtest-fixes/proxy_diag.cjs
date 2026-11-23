// Proxy diagnostic: can Playwright Chromium reach the live v2 URL?
// Tests explicit proxy config (auth from env, never printed) vs no proxy.
// Usage: BANNON_CHROMIUM=... NODE_PATH=~/workspace/.pw-tmp/node_modules node proxy_diag.cjs
const { chromium } = require('playwright-core');
(async () => {
  const px = new URL(process.env.HTTP_PROXY || process.env.http_proxy || '');
  const proxyCfg = px.hostname ? {
    server: `${px.protocol}//${px.hostname}:${px.port}`,
    username: decodeURIComponent(px.username),
    password: decodeURIComponent(px.password),
  } : null;
  console.log('proxy host:', px.hostname || '(none)', 'port:', px.port || '(none)');

  // Test A: explicit proxy with auth
  try {
    const b = await chromium.launch({ executablePath: process.env.BANNON_CHROMIUM,
      args: ['--no-sandbox'], proxy: proxyCfg });
    const p = await b.newPage();
    try { const r = await p.goto('https://example.com', { timeout: 30000 });
      console.log('A example.com:', r.status()); } catch (e) { console.log('A example.com FAIL:', e.message.split('\n')[0]); }
    try { const r = await p.goto('http://132.145.194.139/bannon-v2/', { timeout: 60000 });
      console.log('A v2 index:', r.status()); } catch (e) { console.log('A v2 index FAIL:', e.message.split('\n')[0]); }
    try { const r = await p.goto('http://132.145.194.139/bannon-v2/BANNON_v150.html', { timeout: 60000 });
      console.log('A v2 v150:', r.status()); } catch (e) { console.log('A v2 v150 FAIL:', e.message.split('\n')[0]); }
    await b.close();
  } catch (e) { console.log('A LAUNCH FAIL:', e.message.split('\n')[0]); }

  // Test B: no proxy config at all (env only, Chromium default)
  try {
    const b = await chromium.launch({ executablePath: process.env.BANNON_CHROMIUM,
      args: ['--no-sandbox'] });
    const p = await b.newPage();
    try { const r = await p.goto('http://132.145.194.139/bannon-v2/', { timeout: 60000 });
      console.log('B v2 index (env proxy):', r.status()); } catch (e) { console.log('B v2 index FAIL:', e.message.split('\n')[0]); }
    await b.close();
  } catch (e) { console.log('B LAUNCH FAIL:', e.message.split('\n')[0]); }
  console.log('diag done');
  process.exit(0);
})().catch(e => { console.error('FATAL', e.message.split('\n')[0]); process.exit(1); });
