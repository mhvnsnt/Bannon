// Bannon HUD-off capture: node capture.mjs <outDir> <P1> <P2> [frames]
import { launch, startMatch, hudOff, begin, frame, ensureDir } from './lib.mjs';
import fs from 'node:fs';
const [, , OUT = '/workspace/focus-nov27/bannon-cap', P1 = 'STICK_UP', P2 = 'BANNON', N = '90'] = process.argv;
ensureDir(OUT);
const { browser, page, errors } = await launch({ width: +(process.env.W || 1280), height: +(process.env.H || 720) });
await startMatch(page, P1, P2); await hudOff(page); await begin(page);
// Entrance first (the engine runs its own entrance on match start): follow the entrant, then the in-ring two-shots.
const SHOTS = [{ id: 'entrance_follow', focus: 0, dist: 3.2, yaw: 0.5, pitch: 0.1 }, { id: 'entrance_close', focus: 0, dist: 1.9, yaw: -0.4, pitch: 0.05 },
  { id: 'two_shot', yaw: 0.55, pitch: 0.06 }, { id: 'low_side', yaw: 1.4, pitch: -0.02 }];
const log = [];
for (const s of SHOTS) { ensureDir(`${OUT}/${s.id}`);
  for (let i = 0; i < +N / SHOTS.length; i++) { const r = await frame(page, s); if (i % 10 === 0) log.push({ shot: s.id, i, ...r });
    await page.screenshot({ path: `${OUT}/${s.id}/f${String(i).padStart(4, '0')}.jpg`, type: 'jpeg', quality: 90 }); } }
const hidden = await page.evaluate(() => [...new Set(window.__promoHidden || [])].slice(0, 40));
fs.writeFileSync(`${OUT}/capture-log.json`, JSON.stringify({ P1, P2, log, hidden, errors }, null, 1));
console.log(JSON.stringify({ hidden, last: log.at(-1), errors: errors.slice(0, 5) }));
await browser.close();
