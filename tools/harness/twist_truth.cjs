#!/usr/bin/env node
/* twist_truth.cjs — DO THE FOREARM TWIST HELPERS TURN BY THE WRIST'S REAL ROLL, OR BY ITS BIND OFFSET?
 *
 *   node tools/harness/twist_truth.cjs --url http://132.145.194.139/bannon/BANNON_v150.html
 *   node tools/harness/twist_truth.cjs --url <live> --swap path/to/BANNON_v150.html   # test a build against live assets
 *   node tools/harness/twist_truth.cjs ... --control     # same build, window.TWIST_REST_RELATIVE = false
 *   node tools/harness/twist_truth.cjs ... --shot out.png
 *
 * BANNON_TWIST drives every H_*_tw* helper with a fraction of the twist its limb child carries about the
 * segment axis. The 2K26 template's wrist BIND rotation already rolls 90 deg about the forearm axis, so
 * a reader that takes the child's raw rotation turns that built-in offset into a 30/60 deg wring with
 * the arm hanging still. This measures, per helper, per frame:
 *   helperDeg  — how far the helper is turned from its own rest (what the skin shows)
 *   wantDeg    — frac x the roll the wrist has gained SINCE BIND, computed here independently from the
 *                skeleton's inverse bind matrices (never from the brick's own numbers: a check that reuses
 *                the code under test always agrees with it)
 * and the error between them. --swap serves a local build in place of the hosted HTML so a fix is
 * measured against the exact assets the phone loads.
 */
const { chromium } = require('playwright');
const fs = require('fs');
const arg = (n, d) => { const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i + 1] ? process.argv[i + 1] : d; };
const has = n => process.argv.indexOf('--' + n) > 0;
const sleep = ms => new Promise(r => setTimeout(r, ms));

(async () => {
  const URL = arg('url', 'http://132.145.194.139/bannon/BANNON_v150.html');
  const SWAP = arg('swap', null);
  const relay = await require('./http_relay.cjs').start({});
  const browser = await chromium.launch({ proxy: { server: relay.url, bypass: '127.0.0.1,localhost' },
    args: ['--use-gl=swiftshader', '--no-sandbox', '--ssl-version-max=tls1.2'] });
  const page = await browser.newPage({ viewport: { width: 412, height: 915 } });
  const errors = [];
  page.on('pageerror', e => errors.push(String(e.message).slice(0, 140)));
  if (SWAP) await page.route('**/BANNON_v150.html', r => r.fulfill({ status: 200, contentType: 'text/html', body: fs.readFileSync(SWAP) }));
  if (has('control')) await page.addInitScript(() => { window.TWIST_REST_RELATIVE = false; });
  await page.goto(URL, { waitUntil: 'domcontentloaded', timeout: 180000 });
  const gs = () => page.evaluate(() => { try { return new Function('return gameState')(); } catch (e) { return null; } }).catch(() => null);
  for (let i = 0; i < 400 && (await gs()) !== 'menu'; i++) await sleep(300);
  await page.evaluate(a => { window.__SEQ_SKIP_ALL = true; window.MATCH_SETUP = { p1Name: a[0], p2Name: a[1], p1Control: 'YOU', p2Control: 'CPU' }; startFight(); },
    [arg('p1', 'STING'), arg('p2', 'LOCOMOTIVE')]);
  // wait for a 2K body with scanned twist targets
  let ready = false;
  for (let i = 0; i < 200 && !ready; i++){
    ready = await page.evaluate(() => { try { const F = new Function('return fighters')() || []; const p = F.find(f => f && f.isPlayer) || F[0];
      return !!(p && p.model && p.model.userData.rig2k && p._twist && p._twist.targets.length); } catch (e) { return false; } });
    if (!ready) await sleep(300);
  }
  if (!ready){ console.log(JSON.stringify({ blocker: 'no 2K body with twist targets', errors })); await browser.close(); relay.close && relay.close(); process.exit(2); }
  // freeze the AI and hold the player still so the arms are in the idle clip, then sample
  await page.evaluate(() => { try { const FP = new Function('return Fighter')(); const o = FP.prototype.updateAI;
      FP.prototype.updateAI = function(){ if (!this.isPlayer) return; return o.apply(this, arguments); }; } catch (e) {} });
  await sleep(2500);
  const res = await page.evaluate(async (N) => {
    const F = new Function('return fighters')() || []; const p = F.find(f => f && f.isPlayer) || F[0];
    const T = p._twist.targets, m = p.model;
    const bindWorld = b => { let M = null; m.traverse(o => { if (M || !o.isSkinnedMesh || !o.skeleton) return; const i = o.skeleton.bones.indexOf(b); if (i >= 0) M = o.skeleton.boneInverses[i].clone().invert(); }); return M; };
    const rel = T.map(t => { const Mp = bindWorld(t.parent), Mc = bindWorld(t.child); const q = new THREE.Quaternion();
      Mp.clone().invert().multiply(Mc).decompose(new THREE.Vector3(), q, new THREE.Vector3()); return q.invert(); });
    const twistAbout = (q, ax) => { const d = ax.x * q.x + ax.y * q.y + ax.z * q.z; let tw = q.w; const n = Math.hypot(ax.x * d, ax.y * d, ax.z * d, tw) || 1; tw /= n;
      let a = 2 * Math.acos(Math.min(1, Math.abs(tw))) * 57.2958; return d < 0 ? -a : a; };
    const acc = T.map(t => ({ name: t.name, frac: +t.frac.toFixed(3), helper: 0, want: 0, err: 0, n: 0 }));
    for (let k = 0; k < N; k++){
      await new Promise(r => requestAnimationFrame(r));
      T.forEach((t, i) => {
        const qP = t.parent.getWorldQuaternion(new THREE.Quaternion()), qC = t.child.getWorldQuaternion(new THREE.Quaternion());
        const qr = qP.clone().invert().multiply(qC).multiply(rel[i]);
        const ax = t.parent.worldToLocal(t.child.getWorldPosition(new THREE.Vector3())).normalize();
        const want = twistAbout(qr, ax) * t.frac;
        // helper's own turn from rest, about the same axis expressed in its rest frame
        const hq = t.rest.clone().invert().multiply(t.bone.quaternion);
        const axh = ax.clone().applyQuaternion(t.rest.clone().invert()).normalize();
        const helper = twistAbout(hq, axh);
        const a = acc[i]; a.helper += Math.abs(helper); a.want += Math.abs(want); a.err += Math.abs(helper - want); a.n++;
      });
    }
    return { state: p.state, clip: (window.BANNON_ANIMFIX && window.BANNON_ANIMFIX.mode(p)) || null,
      helpers: acc.map(a => ({ name: a.name, frac: a.frac, helperDeg: +(a.helper / a.n).toFixed(1), wantDeg: +(a.want / a.n).toFixed(1), errDeg: +(a.err / a.n).toFixed(1) })) };
  }, parseInt(arg('frames', '90'), 10));
  if (arg('shot', null)){
    await page.evaluate(() => { try { const F = new Function('return fighters')() || []; const p = F.find(f => f && f.isPlayer) || F[0];
      let el = null; p.model.traverse(o => { if (o.isBone && /^j_elbow_r$/i.test(o.name)) el = o; });
      // BANNON_BROADCAST fades any __camShot it did not publish back to weight 0 every frame (it owns the
      // entrance shots), so a one-off assignment never reaches the lens. Re-assert it every frame.
      (function hold(){ try { const w = el.getWorldPosition(new THREE.Vector3());
        window.__camShot = { px: w.x + 0.55, py: w.y + 0.15, pz: w.z + 0.55, lx: w.x, ly: w.y - 0.05, lz: w.z, w: 1, speed: 30 }; } catch (e) {}
        requestAnimationFrame(hold); })(); } catch (e) {} });
    await sleep(1800);
    await page.screenshot({ path: arg('shot') });
  }
  console.log(JSON.stringify({ build: SWAP ? 'swap:' + SWAP.split('/').pop() : 'live', control: has('control'), ...res, errors }, null, 1));
  await browser.close(); try { relay.close && relay.close(); } catch (e) {}
  process.exit(0);
})();
