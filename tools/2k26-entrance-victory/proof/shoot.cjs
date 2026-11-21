#!/usr/bin/env node
/* Proof shoot: entrance + victory playing at phone viewport (412x915).
 * Full Chrome (headless shell crashed twice — use chromium-1255 full build).
 * Usage: NODE_PATH=/home/hatch/workspace/bannon-2k-wireup/harness/node_modules \
 *   node shoot.cjs [outdir]
 */
'use strict';
const fs = require('node:fs');
const path = require('node:path');
const { chromium } = require('playwright');

const OUT = process.argv[2] || path.join(__dirname, '..', 'repo-files', 'docs', '2k26-entrance-victory', 'img');
fs.mkdirSync(OUT, { recursive: true });
const HARNESS = 'file://' + path.join(__dirname, 'harness.html');
const CHROME = process.env.BANNON_CHROMIUM ||
  (process.env.HOME + '/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome');

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

(async () => {
  const browser = await chromium.launch({
    executablePath: CHROME,
    args: ['--no-sandbox', '--disable-dev-shm-usage', '--force-device-scale-factor=1'],
  });
  const page = await browser.newPage({ viewport: { width: 412, height: 915 } });
  const errors = [];
  page.on('pageerror', (e) => errors.push('pageerror: ' + e.message));
  page.on('console', (m) => { if (m.type() === 'error') errors.push('console: ' + m.text()); });
  await page.goto(HARNESS, { waitUntil: 'load', timeout: 120000 });
  await page.waitForFunction(() => window.__proof && window.BANNON_2K26_ENTRANCE && window.BANNON_2K26_VICTORY, null, { timeout: 60000 });
  const status = await page.evaluate(() => window.__proof.status());
  console.log('STATUS', JSON.stringify(status));

  // --- ENTRANCE: Bianca Belair, motion 6291 (18.0s, the one named motion) ---
  const started = await page.evaluate(() => window.__proof.playEntrance(
    { charId2k26: 753, name: 'Bianca Belair' }, { motionId: 6291 }));
  console.log('entrance started:', started);
  await sleep(2000);
  console.log('state@2s:', JSON.stringify(await page.evaluate(() => window.__proof.entranceState())));
  await page.screenshot({ path: path.join(OUT, 'shot-entrance-walkout.png') });
  await sleep(5000); // t≈7-9s real — ring-in, mid camera cuts, pyro fired
  console.log('state@ringin:', JSON.stringify(await page.evaluate(() => window.__proof.entranceState())));
  await page.screenshot({ path: path.join(OUT, 'shot-entrance-ringin.png') });
  await sleep(5000); // t≈12-15s real — pose beat starts 15.3s; screenshot overhead pushes into it
  console.log('state@pose:', JSON.stringify(await page.evaluate(() => window.__proof.entranceState())));
  await page.screenshot({ path: path.join(OUT, 'shot-entrance-pose.png') });
  await sleep(4000); // let it finish (18s)
  await page.evaluate(() => window.__proof.stopAll());

  // --- VICTORY: wrestler 5, face motion 7000 (15.5s real duration) ---
  const vstarted = await page.evaluate(() => window.__proof.playVictory(
    { wrestlerId: 5, name: 'Wrestler 5' }, {}));
  console.log('victory started:', vstarted);
  await sleep(1500);
  console.log('victory state@start:', JSON.stringify(await page.evaluate(() => window.__proof.victoryState())));
  await page.screenshot({ path: path.join(OUT, 'shot-victory-start.png') });
  await sleep(4000); // t≈6-8s real — mid-scene, pyro fired
  console.log('victory state@mid:', JSON.stringify(await page.evaluate(() => window.__proof.victoryState())));
  await page.screenshot({ path: path.join(OUT, 'shot-victory-mid.png') });
  await page.evaluate(() => window.__proof.stopAll());

  // --- EDITORS ---
  await page.evaluate(() => window.__proof.openEntranceEditor({ charId2k26: 753, name: 'Bianca Belair' }));
  await sleep(800);
  await page.screenshot({ path: path.join(OUT, 'shot-entrance-editor.png') });
  await page.evaluate(() => { const p = document.getElementById('k26-entrance-editor'); if (p) p.remove(); });
  await page.evaluate(() => window.__proof.openVictoryEditor({ wrestlerId: 5, name: 'Wrestler 5' }));
  await sleep(800);
  await page.screenshot({ path: path.join(OUT, 'shot-victory-editor.png') });

  // --- GENERATIVE ---
  const genE = await page.evaluate(() => window.__proof.composeEntrance({ mood: 'monster', seed: 'proof-1' }));
  const genV = await page.evaluate(() => window.__proof.composeVictory({ title: true, seed: 'proof-1' }));
  console.log('GENERATED entrance:', JSON.stringify({ name: genE.name, motionId: genE.motionId, seconds: genE.seconds, camera: genE.camera.length, pyro: genE.pyro.length, chase: genE.lighting.chase }));
  console.log('GENERATED victory:', JSON.stringify({ name: genV.name, seconds: genV.seconds, camera: genV.camera.length, pyro: genV.pyro.length }));

  console.log('ERRORS:', errors.length ? errors : 'none');
  await browser.close();
  console.log('shots in', OUT);
})().catch((e) => { console.error('SHOOT FAILED:', e.message); process.exit(1); });
