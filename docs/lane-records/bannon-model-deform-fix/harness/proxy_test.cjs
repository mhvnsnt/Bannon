// Minimal diagnostic: can local Chromium reach anything through the sandbox proxy?
const { chromium } = require('playwright-core');
(async () => {
  const u = process.env.HTTPS_PROXY || process.env.HTTP_PROXY;
  const m = u && u.match(/^https?:\/\/(?:([^:@]+)(?::([^@]+))?@)?(.+)$/);
  const proxy = m ? { server: 'http://' + m[3],
    username: m[1] ? decodeURIComponent(m[1]) : undefined,
    password: m[2] ? decodeURIComponent(m[2]) : undefined } : undefined;
  console.log('proxy server:', proxy && proxy.server, '| user:', proxy && proxy.username);
  const b = await chromium.launch({
    executablePath: process.env.HOME + '/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome',
    proxy,
    args: ['--no-sandbox']
  });
  const p = await b.newPage();
  try{
    const r = await p.goto('https://example.com', { timeout: 30000 });
    console.log('example.com:', r.status());
  }catch(e){ console.log('example.com FAIL:', String(e.message).split('\n')[0]); }
  try{
    const r = await p.goto('http://132.145.194.139/bannon-v3/BANNON_v150.html',
      { timeout: 30000, waitUntil: 'commit' });
    console.log('v3:', r.status());
  }catch(e){ console.log('v3 FAIL:', String(e.message).split('\n')[0]); }
  await b.close();
})().catch(e => { console.error('FATAL:', e); process.exit(1); });
