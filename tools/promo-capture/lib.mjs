// Bannon promo/proof capture: HUD-off, close scripted camera, foreground-occluder hiding,
// deterministic frame stepping. Capture tooling only — it reads engine globals, it never edits the engine.
import { chromium } from 'playwright';
import fs from 'node:fs';
import path from 'node:path';
const here = path.dirname(new URL(import.meta.url).pathname);
export async function launch({ width = 1280, height = 720, base = process.env.BANNON_URL || 'https://bannon.pages.dev/' } = {}) {
  const browser = await chromium.launch({ executablePath: process.env.CHROME || '/usr/bin/google-chrome',
    args: ['--use-gl=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'] });
  const page = await browser.newPage({ viewport: { width, height } });
  await page.addInitScript({ path: path.join(here, 'vclock.js') });
  const errors = []; page.on('pageerror', e => errors.push(String(e).slice(0, 200)));
  await page.goto(base, { timeout: 240000, waitUntil: 'domcontentloaded' });
  await page.waitForFunction(() => typeof startFight === 'function' && typeof fighters !== 'undefined', null, { timeout: 240000, polling: 2000 });
  await page.waitForTimeout(20000);
  return { browser, page, errors };
}
// Start a match with the engine's own MATCH_SETUP path (same as the select screen's FIGHT button).
export async function startMatch(page, p1Name, p2Name) {
  await page.evaluate(([a, b]) => { window.MATCH_SETUP = { p1Name: a, p2Name: b, p1Control: 'CPU', p2Control: 'CPU' }; startFight(); }, [p1Name, p2Name]);
  await page.waitForFunction(() => fighters && fighters.length >= 2 && fighters[0].root && fighters[1].root, null, { timeout: 240000, polling: 2000 });
  await page.waitForTimeout(15000);
}
// HUD off: hide every element that is not the game canvas or one of its ancestors.
export async function hudOff(page) {
  await page.evaluate(() => {
    const cv = document.getElementById('gameCanvas') || document.querySelector('canvas');
    const keep = new Set(); for (let e = cv; e; e = e.parentElement) keep.add(e);
    const st = document.createElement('style'); st.id = 'promo-capture-hudoff';
    st.textContent = '.promo-hidden{visibility:hidden!important;opacity:0!important;pointer-events:none!important}';
    document.head.appendChild(st);
    const hideTree = root => { for (const ch of root.children) { if (keep.has(ch)) hideTree(ch); else if (ch !== cv) ch.classList.add('promo-hidden'); } };
    hideTree(document.body);
    // later-added overlays (toasts, banners) get hidden too
    new MutationObserver(ms => { for (const m of ms) for (const n of m.addedNodes) if (n.nodeType === 1 && !keep.has(n) && n !== cv) n.classList.add('promo-hidden'); }).observe(document.body, { childList: true, subtree: true });
  });
}
// Camera: the engine's own FREECAM hook (window.FREECAM + window.freecamTarget, documented in-engine as the
// verification harness). Target = midpoint of the two wrestlers' chests (or one wrestler).
export async function begin(page) {
  await page.evaluate(() => {
    window.__promoCam = { focus: null };
    window.freecamTarget = () => ({ worldJoint: () => {
      const a = fighters[0].worldJoint('chest'), b = fighters[1].worldJoint('chest');
      const f = window.__promoCam.focus; if (f === 0) return a; if (f === 1) return b;
      return { x: (a.x + b.x) / 2, y: (a.y + b.y) / 2, z: (a.z + b.z) / 2 };
    } });
    window.FREECAM.on = true;
    window.__vclock.begin();
  });
}
export async function frame(page, shot = {}, dt = 1000 / 30) {
  return page.evaluate(([shot, dt]) => {
    const F = window.FREECAM; window.__promoCam.focus = shot.focus ?? null;
    const a = fighters[0].worldJoint('chest'), b = fighters[1].worldJoint('chest');
    const span = Math.hypot(a.x - b.x, a.z - b.z);
    F.dist = shot.dist ?? Math.max(2.2, span * 0.9 + 1.4); F.yaw = shot.yaw ?? 0.6; F.pitch = shot.pitch ?? 0.08;
    const f = shot.focus; const tg = f === 0 ? a : f === 1 ? b : { x: (a.x + b.x) / 2, y: (a.y + b.y) / 2, z: (a.z + b.z) / 2 };
    // place the target exactly (the engine's applyFreeCam only lerps toward it, which lags a walking wrestler)
    F.tx = tg.x; F.tz = tg.z; F.ty = shot.ty ?? (tg.y - 0.1);
    if (shot.fov && camera.fov !== shot.fov) { camera.fov = shot.fov; camera.updateProjectionMatrix(); }
    window.__vclock.step(dt);
    // Foreground occluders (chairs, tarps, props between lens and wrestlers): hide them for this capture.
    try {
      const T = camera.position.clone(); const tgt = new THREE.Vector3(F.tx, F.ty, F.tz);
      const dir = tgt.clone().sub(T); const len = dir.length(); dir.normalize();
      const ray = new THREE.Raycaster(T, dir, 0.05, Math.max(0.1, len - 0.9));
      const own = new Set(); fighters.forEach(f => f.root && f.root.traverse(o => own.add(o)));
      for (const h of ray.intersectObjects(scene.children, true)) { const o = h.object;
        const sz = new THREE.Box3().setFromObject(o).getSize(new THREE.Vector3());
        // props only (chairs, tarps, crates, ladders): small objects; ring parts, ropes, crowd and floor are large or named
        if (!own.has(o) && o.isMesh && Math.max(sz.x, sz.y, sz.z) < 2.0 && !/ring|mat|apron|rope|post|turnbuckle|floor|crowd/i.test(o.name + ' ' + (o.parent && o.parent.name))) {
          o.visible = false; (window.__promoHidden || (window.__promoHidden = [])).push(o.name || o.uuid); } }
    } catch (e) { }
    return { t: window.__vclock.now(), entrance: !!(window.__matchLive === false), p: fighters.map(f => ({ name: f.name || (f.opts && f.opts.name), hp: f.hp | 0, state: f.state, x: +(f.worldJoint('chest').x).toFixed(2), z: +(f.worldJoint('chest').z).toFixed(2) })) };
  }, [shot, dt]);
}
export function ensureDir(d) { fs.mkdirSync(d, { recursive: true }); return d; }
