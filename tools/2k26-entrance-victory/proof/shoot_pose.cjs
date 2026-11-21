#!/usr/bin/env node
/* Pose-frame only: play Bianca's entrance, screenshot at t≈16.5s (pose beat). */
'use strict';
const fs = require('node:fs');
const path = require('node:path');
const { chromium } = require('playwright');
const OUT = path.join(__dirname, '..', 'repo-files', 'docs', '2k26-entrance-victory', 'img');
const HARNESS = 'file://' + path.join(__dirname, 'harness.html');
const CHROME = process.env.BANNON_CHROMIUM ||
  (process.env.HOME + '/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome');
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
(async () => {
  const browser = await chromium.launch({ executablePath: CHROME, args: ['--no-sandbox', '--disable-dev-shm-usage'] });
  const page = await browser.newPage({ viewport: { width: 412, height: 915 } });
  await page.goto(HARNESS, { waitUntil: 'load', timeout: 120000 });
  await page.waitForFunction(() => window.__proof && window.BANNON_2K26_ENTRANCE, null, { timeout: 60000 });
  await page.evaluate(() => window.__proof.playEntrance({ charId2k26: 753, name: 'Bianca Belair' }, { motionId: 6291 }));
  // poll until the player reports the pose beat (15.3s+), then shoot
  for (let i = 0; i < 40; i++) {
    const st = await page.evaluate(() => window.__proof.entranceState());
    if (st && st.beat === 'pose') break;
    await sleep(500);
  }
  const st = await page.evaluate(() => window.__proof.entranceState());
  console.log('pose state:', JSON.stringify(st));
  await page.screenshot({ path: path.join(OUT, 'shot-entrance-pose.png') });
  await browser.close();
  console.log('pose shot saved');
})().catch((e) => { console.error('FAILED:', e.message); process.exit(1); });
