#!/usr/bin/env node
/* k26_play_truth.cjs — DOES A NATIVE 2K26 CLIP PLAY ON A 2K BODY IN THE ENGINE THE WAY IT DOES OFFLINE.
 *   node tools/harness/k26_play_truth.cjs [--p1 STING] [--clip 17926A6CD2694320] [--out dir]
 * Starts a real match, freezes the CPU's decisions (the engine's own !isPlayer AI gate is not touched; the
 * fighters are simply placed far apart so nothing interrupts), plays the clip through BANNON_K26.play, and
 * samples J_Root / J_Hips / J_Head / J_Foot world heights through the clip, plus close frames. The offline
 * reference for the same clip comes from forward kinematics on the GLB (the numbers in the handoff).
 */
'use strict';
const fs = require('fs'), path = require('path'), http = require('http'); const { chromium } = require('playwright');
const ROOT = path.dirname(path.dirname(__dirname)); const argv = process.argv.slice(2);
const str = (f, d) => { const i = argv.indexOf('--' + f); return i >= 0 ? argv[i + 1] : d; };
const OUT = path.resolve(str('out', path.join(ROOT, 'dist/playtest/k26play'))); const sleep = ms => new Promise(r => setTimeout(r, ms));
const srv = http.createServer((q, r) => { let p = decodeURIComponent(q.url.split('?')[0]); if (p === '/') p = '/BANNON_v150.html'; const f = path.join(ROOT, p);
  if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ r.writeHead(404); return r.end(); } r.writeHead(200); fs.createReadStream(f).pipe(r); });
srv.listen(0, async () => {
  const port = srv.address().port; fs.mkdirSync(OUT, { recursive: true });
  const exe = process.env.BANNON_CHROMIUM || (fs.existsSync('/opt/pw-browsers/chromium-1194/chrome-linux/chrome') ? '/opt/pw-browsers/chromium-1194/chrome-linux/chrome' : undefined);
  const b = await chromium.launch({ executablePath: exe, args: ['--use-gl=swiftshader'] }); const pg = await b.newPage({ viewport: { width: 900, height: 600 } });
  const errs = []; pg.on('pageerror', e => errs.push(String(e.message).slice(0, 160)));
  await pg.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'domcontentloaded' });
  const gs = () => pg.evaluate(() => { try { return new Function('return gameState')(); } catch (e) { return null; } }).catch(() => null);
  for (let i = 0; i < 300 && (await gs()) !== 'menu'; i++) await sleep(400);
  await pg.evaluate(a => { window.__SEQ_SKIP_ALL = true; window.MATCH_SETUP = { p1Name: a, p2Name: 'LOCOMOTIVE', p1Control: 'YOU', p2Control: 'CPU' }; startFight(); }, str('p1', 'STING'));
  for (let i = 0; i < 90 && (await gs()) !== 'fight'; i++) await sleep(400);
  await pg.evaluate(() => { try { window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip && window.BANNON_WALKOUT.skip(); } catch (e) {} });
  for (let i = 0; i < 80; i++){ if (await pg.evaluate(() => { const F = new Function('return fighters')(); return F[0] && F[0].model && F[0].model.userData.rig2k; })) break; await sleep(500); }
  await sleep(3000);
  const clip = str('clip', '17926A6CD2694320');
  const started = await pg.evaluate(c => { const F = new Function('return fighters')(); const f = F[0];
    if (F[1]){ F[1].x = 3.5; F[1].z = 3.5; }                       // keep the opponent out of the way
    return window.BANNON_K26.play(f, c).then(ok => ok); }, clip);
  const samples = [];
  for (let k = 0; k < 10; k++){
    await sleep(260);
    samples.push(await pg.evaluate(() => { const F = new Function('return fighters')(); const f = F[0], m = f.model; m.updateMatrixWorld(true);
      const g = n => { let b = null; m.traverse(o => { if (!b && o.isBone && o.name === n) b = o; }); if (!b) return null; const v = new THREE.Vector3().setFromMatrixPosition(b.matrixWorld); return +v.y.toFixed(3); };
      const P = f._k26; return { t: P ? +P.t.toFixed(2) : null, w: P ? +P.w.toFixed(2) : null, root: g('J_Root'), hips: g('J_Hips'), head: g('J_Head'), footL: g('J_Foot_L'), footR: g('J_Foot_R'), state: f.state }; }));
    if (k === 2 || k === 5){ await pg.evaluate(() => { const F = new Function('return fighters')(); const f = F[0];
        window.__camShot = { px: f.x + 2.3, py: 1.25, pz: f.z + 2.3, lx: f.x, ly: 0.95, lz: f.z, speed: 40, w: 1 }; });
      await sleep(350); await pg.screenshot({ path: path.join(OUT, 'k26_' + k + '.png') }); }
  }
  const st = await pg.evaluate(() => window.BANNON_K26.stats());
  const rep = { clip, started, stats: st, samples, pageErrors: errs.length, firstErrors: errs.slice(0, 3) };
  fs.writeFileSync(path.join(OUT, 'k26_play_truth.json'), JSON.stringify(rep, null, 1)); console.log(JSON.stringify(rep, null, 1));
  await b.close(); srv.close();
});
