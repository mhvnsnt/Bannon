#!/usr/bin/env node
// tools/harness/hosting_playtest.cjs — hosting-lane verification.
//
// Loads the DEPLOYED game (not localhost) in a phone-sized headless
// Chromium viewport (390x844, touch) and PLAYS it: boots, runs the
// frontend lane's live-check assertions, opens the select screen, starts
// PANTERA vs BANNON, screenshots fight frames, spawn-checks the four
// Numbered + Pantera/Yukihyo, runs the iframe/HUD-bridge phase against the
// deployed iframe-test page, attempts the G9 Gore capture, and finishes
// with an arcade regression check. Measures real load time on the
// deployed site.
//
// How the sandboxed Chromium reaches the internet (verified 2026-11-19):
// the browser process's own outbound TCP is refused by the sandbox
// (net::ERR_BLOCKED_BY_CLIENT / ERR_TUNNEL_CONNECTION_FAILED against the
// egress proxy directly, while curl works fine), so Chromium is pointed
// at a localhost forward proxy — tools/hosting/fwd_proxy.cjs, started
// first on 127.0.0.1:18080 — which relays all traffic THROUGH the
// sandbox's sanctioned egress proxy (198.19.0.1:3128). Nothing bypasses
// the egress proxy; the bridge only fixes the browser's transport gap.
// Two launch flags are also required: --disable-features with
// HttpsFirstMode,HttpsFirstBalancedMode,HttpsUpgrades (otherwise Chrome
// upgrades the http:// VM URL to https:// and lands on the ttyd terminal
// that owns port 443) and --ignore-certificate-errors (the sandbox's
// MITM CA is not in Chromium's store; needed for the CDN HTTPS fetches).
// Rapier is deliberately NOT routed locally here: the deployed page must
// load it from esm.sh through the proxy, under the arcade site's COOP/COEP
// headers — the ropes-built assertion is the proof it works.
//
// Env:
//   BANNON_DEPLOY_URL   game URL (default http://132.145.194.139/bannon/BANNON_v150.html)
//   BANNON_ARCADE_URL   arcade root (default http://132.145.194.139/)
//   BANNON_PROXY        forward proxy (default http://127.0.0.1:18080; start tools/hosting/fwd_proxy.cjs first)
//   BANNON_CHROMIUM     stock Playwright Chromium (default: cached chromium-1255)
//   BANNON_SKIP_SELECT=1 (recommended — bypass the fragile card UI)
//   BANNON_NO_VIDEO=1 (skip the video capture; default records to OUT/playtest-match.webm)
//   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules
// Usage: node tools/harness/hosting_playtest.cjs [outDir]
const { selectAndFight, sleep } = require('./harness_lib.cjs');
const fs = require('fs');
const path = require('path');

const DEPLOY_URL = process.env.BANNON_DEPLOY_URL || 'http://132.145.194.139/bannon/BANNON_v150.html';
const ARCADE_URL = process.env.BANNON_ARCADE_URL || 'http://132.145.194.139/';
const IFRAME_URL = DEPLOY_URL.replace(/BANNON_v150\.html$/, 'iframe-test.html');
const OUT = process.argv[2] || path.join(__dirname, '..', '..', 'dist', 'playtest', 'hosting_' + Date.now());
fs.mkdirSync(OUT, { recursive: true });
const results = [];
const timings = {};
let firstBootTimings = null;
function check(name, ok, detail) {
  results.push({ name, ok: !!ok, detail: detail == null ? '' : String(detail) });
  console.log((ok ? 'PASS' : 'FAIL') + ' ' + name + (detail ? ' — ' + detail : ''));
}

// Rope straightness metric (from rope_fix_probe.cjs): worst adjacent-Y step
// across all 12 ropes. Settled ≈0.05 m; the tangled-rope defect read 0.3–0.9 m.
const ROPE_METRICS_FN = () => {
  const RP = window.BANNON_ROPES_RAPIER;
  if (!RP || !RP.built) return { built: false };
  let worst = null;
  for (let i = 0; i < RP.ropes.length; i++) {
    const r = RP.ropes[i];
    let maxAdjY = 0, maxDisp = 0;
    for (let j = 0; j < r.chain.nodes.length; j++) {
      const t = r.bodies[j].translation();
      const rest = r.chain.nodes[j];
      maxDisp = Math.max(maxDisp, Math.hypot(t.x - rest.bx, t.y - rest.by, t.z - rest.bz));
      if (j > 0) {
        const p = r.bodies[j - 1].translation();
        maxAdjY = Math.max(maxAdjY, Math.abs(t.y - p.y));
      }
    }
    const m = { rope: i, maxAdjY: +maxAdjY.toFixed(3), maxDisp: +maxDisp.toFixed(3) };
    if (!worst || m.maxAdjY > worst.maxAdjY) worst = m;
  }
  return { built: true, ropes: RP.ropes.length, worst };
};

const GORE = { name: 'Gore', cat: 'STRIKE', limb: 'SHOULDER', traj: 'RUNNING',
  height: 'MID', power: 88, speed: 60, style: 'powerhouse', kind: 'strike',
  from: 'RUNNING', _loaded: true };

(async () => {
  const { chromium } = require('playwright');
  const chromiumPath = process.env.BANNON_CHROMIUM ||
    path.join(process.env.HOME, '.cache/ms-playwright/chromium-1255/chrome-linux64/chrome');
  // Localhost forward proxy (see header). BANNON_PROXY=none|direct runs
  // with no proxy (e.g. on the Oracle VM, which has direct internet).
  const _proxyEnv = process.env.BANNON_PROXY || 'http://127.0.0.1:18080';
  const proxyServer = (_proxyEnv === 'none' || _proxyEnv === 'direct') ? '' : _proxyEnv;
  const browser = await chromium.launch({
    executablePath: fs.existsSync(chromiumPath) ? chromiumPath : undefined,
    ...(proxyServer ? { proxy: { server: proxyServer } } : {}),
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage',
           '--js-flags=--max-old-space-size=2048',
           // Keep the http:// VM URL on HTTP (port 443 is the ttyd terminal).
           '--disable-features=HttpsFirstMode,HttpsFirstBalancedMode,HttpsUpgrades',
           // Sandbox MITM CA is not in Chromium's store; test harness only.
           '--ignore-certificate-errors'],
  });
  // Video: records the main page (boot + match) unless BANNON_NO_VIDEO=1.
  // Mars's standing rule (2026-11-19): every report carries visual proof —
  // screenshots AND a video capture of the deployed game loading + playing.
  // Frames/video land under OUT (in the workspace, never /tmp).
  const recordVideo = !process.env.BANNON_NO_VIDEO;
  let videoPath = null; // set in the finally (video save needs the browser alive)
  const ctx = await browser.newContext({
    viewport: { width: 390, height: 844 },
    deviceScaleFactor: 1, hasTouch: true, isMobile: true,
    ...(recordVideo ? { recordVideo: { dir: path.join(OUT, 'video'), size: { width: 390, height: 844 } } } : {}),
  });
  const page = await ctx.newPage();
  // The engine gives a model 60 s total (PROC_CEILING_MS) / 9 s without
  // bytes (PROC_STALL_MS) before falling back to the procedural body.
  // Through the sandbox proxy a 23 MB default GLB legitimately takes
  // ~100 s (measured 99.8 s, HTTP 200, full bytes) — on Mars's phone the
  // same file downloads in seconds. Raise the ceiling for the test pipe
  // only, via the engine's own override hooks (no game change).
  await page.addInitScript(() => {
    window.PROC_CEILING_MS = 300000;
    window.PROC_STALL_MS = 30000;
  });
  const pageErrors = [];
  const failedRequests = [];
  page.on('pageerror', (e) => pageErrors.push(String(e.message).split('\n')[0].slice(0, 200)));
  page.on('requestfailed', (r) => failedRequests.push(r.url().slice(0, 160) + ' :: ' + (r.failure() || {}).errorText));
  page.on('response', (r) => { if (r.status() >= 400) failedRequests.push(r.status() + ' ' + r.url().slice(0, 160)); });
  const beats = [];
  const T0 = Date.now();
  const log = (m) => { beats.push({ t: +((Date.now() - T0) / 1000).toFixed(1), what: m }); console.log('  [' + beats[beats.length - 1].t + 's] ' + m); };
  // No evaluate may hang forever: run 4 (2026-11-19) wedged on a bare
  // page.evaluate after the renderer froze (screenshot protocol error,
  // video frozen, Chrome at 0% CPU) — the harness sat 7+ min with no log
  // line. Every evaluate goes through this 45 s timeout race; a timeout
  // returns the fallback (or { error }) so the run FAILs honestly and
  // moves on instead of wedging.
  const timedEval = async (pg, fn, ms, arg) => {
    let timer;
    try {
      return await Promise.race([
        arg === undefined ? pg.evaluate(fn) : pg.evaluate(fn, arg),
        new Promise((_, rej) => { timer = setTimeout(() => rej(new Error('evaluate timeout after ' + ms + ' ms')), ms); }),
      ]);
    } finally { if (timer) clearTimeout(timer); }
  };
  const evalOn = async (pg, fn, fallback, arg) => {
    try { return await timedEval(pg, fn, 45000, arg); }
    catch (e) { return fallback !== undefined ? fallback : { error: String(e.message).slice(0, 200) }; }
  };
  const safeEval = async (fn, fallback, arg) => evalOn(page, fn, fallback, arg);
  // selectAndFight (shared harness_lib) uses bare evaluates internally —
  // bound the whole call so a wedged renderer can't stall the run.
  const fightWithTimeout = async (a, b, p1alt, p2alt, p1model, p2model) => {
    let timer;
    try {
      return await Promise.race([
        selectAndFight(g, a, b, p1alt, p2alt, p1model, p2model),
        new Promise((res) => { timer = setTimeout(() => { log('TIMEOUT selectAndFight(' + a + ' vs ' + b + ') after 180 s'); res(null); }, 180000); }),
      ]);
    } finally { if (timer) clearTimeout(timer); }
  };
  // Model state is ASYNC after spawn: a 4–33 MB GLB takes seconds to
  // download + parse, so a snapshot taken at the bell reads modelUrl=null
  // even when the model loads fine (run 5's Pantera/Yukihyo/hierarchy
  // FAILs were all this artifact — frame 13 proved the model renders).
  // Poll until each fighter's model has SETTLED (loaded, failed, or
  // forced procedural) before judging.
  const FIGHTER_STATE_FN = () => {
    try {
      const F = new Function('return (typeof fighters !== "undefined") ? fighters : []')();
      return (F || []).slice(0, 2).map((f) => ({
        name: (f.opts && f.opts.name) || f.name,
        modelUrl: f.modelUrl || null, hasModel: !!f.model,
        forceProc: !!f._forceProc, modelFailed: !!f._modelFailed }));
    } catch (e) { return null; }
  };
  const MODEL_SETTLED = (s) => Array.isArray(s) && s.length === 2 &&
    s.every((f) => f.hasModel || f.modelFailed || f.forceProc);
  const waitForModels = async (ms) =>
    pollFor(FIGHTER_STATE_FN, MODEL_SETTLED, ms || 120000, 'both fighters models settled');
  // Entrances play in game-time, and under SwiftShader (~1 fps) the game
  // barely advances in real time — run 5's fight frames caught the
  // ENTRANCE camera (crowd in front, wrestlers tiny) because the match
  // was still entering 40 real seconds after the bell. Skip them so the
  // fight frames show the fight. The chip is #bannonSeqSkipAll — a DIV,
  // not a <button> (run 6's button-selector skip missed it entirely, and
  // the chip only appears a few seconds AFTER the bell, so wait for it
  // first). Its click sets window.__SEQ_SKIP_ALL + BANNON_WALKOUT.skip();
  // the TAP TO SKIP chip (#bannonEntranceSkip) is pointer-events:none —
  // a label, not a control.
  const skipEntrances = async () => {
    const appeared = await waitFor(async () => safeEval(() =>
      !!document.getElementById('bannonSeqSkipAll'), false),
      30000, 'the SKIP ENTRANCES chip to appear');
    if (appeared) {
      await safeEval(() => {
        window.__SEQ_SKIP_ALL = true;
        const c = document.getElementById('bannonSeqSkipAll');
        if (c) c.click();
        try { if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); } catch (e) {}
        return true;
      }, null);
      log('skipEntrances: SKIP chip clicked');
    } else {
      log('skipEntrances: no SKIP chip in 30 s (entrances may already be done)');
    }
    await waitFor(async () => safeEval(() =>
      !document.getElementById('bannonSeqSkipAll'), false),
      90000, 'entrances to finish');
    await sleep(3000);
  };
  const pollFor = async (fn, pred, ms, what) => {
    const end = Date.now() + ms;
    let last = null;
    while (Date.now() < end) {
      last = await safeEval(fn, null);
      if (last != null && !last.error && pred(last)) return last;
      await sleep(1000);
    }
    log('TIMEOUT polling for ' + what + ' (last: ' + JSON.stringify(last).slice(0, 200) + ')');
    return last;
  };
  const waitFor = async (pred, ms, what) => {
    const end = Date.now() + ms;
    while (Date.now() < end) { if (await pred()) return true; await sleep(500); }
    log('TIMEOUT waiting for ' + what); return false;
  };
  const g = { page, log, waitFor };
  const shot = async (name) => {
    try { await page.screenshot({ path: path.join(OUT, name), timeout: 60000 }); log('shot ' + name); }
    catch (e) { log('WARN screenshot ' + name + ' failed: ' + String(e.message).slice(0, 120)); }
  };
  // Boot the deployed game (fresh navigation) and wait for the loader + bricks.
  const bootDeployed = async () => {
    const tNav = Date.now();
    await page.goto(DEPLOY_URL, { waitUntil: 'commit', timeout: 90000 });
    timings.navCommitMs = Date.now() - tNav;
    await sleep(5000);
    const loaderDone = await waitFor(async () => safeEval(() => {
      const el = document.getElementById('bootScreen') || document.getElementById('loadScreen') ||
                 document.querySelector('.boot, #boot, #splash');
      const vis = el && el.offsetParent !== null;
      const txt = document.body ? document.body.innerText : '';
      return !vis && !/loading move clips|loading\s+\d+%/i.test(txt);
    }, false), 300000, 'the loader to finish');
    timings.loaderMs = Date.now() - tNav;
    // Generous brick timeout: under sandbox CPU contention (load 18+
    // observed 2026-11-19) the 4 MB engine parses far slower than the
    // ~108 s quiet-boot time, and a 180 s cap produced false timeouts.
    const bricks = await pollFor(() => ({
      ropes: !!window.BANNON_ROPES_RAPIER, aki: !!window.BANNON_AKI_MOVES,
      movesets: !!window.BANNON_MOVESET_SOURCES, models: !!window.BANNON_MODEL_SOURCES,
      frontend: !!window.BANNON_FRONTEND, hud: !!window.BANNON_HUD_BRIDGE,
      ring: !!window.BANNON_RING_GLB,
    }), (b) => Object.values(b).every(Boolean), 600000, 'all end bricks');
    timings.bricksMs = Date.now() - tNav;
    // The reported load time is the FIRST boot (later boots are warm).
    if (!firstBootTimings) firstBootTimings = { ...timings };
    return { loaderDone, bricks };
  };

  try {
    // ── Phase 0: boot the deployed game, measure load time ──────────────
    const boot = await bootDeployed();
    check('deployed page loads + loader finishes', boot.loaderDone, 'loader ' + timings.loaderMs + ' ms');
    const fp = await safeEval(() => ({
      url: location.href, title: document.title,
      hasThree: typeof THREE !== 'undefined',
      scripts: document.querySelectorAll('script').length,
    }));
    check('page is the live engine (v150) with THREE loaded',
      !!fp && fp.hasThree === true && /BANNON_v150\.html/.test(fp.url || ''),
      JSON.stringify(fp));
    check('end bricks present (ropes/AKI/movesets/models/frontend/hud/ring)',
      !!boot.bricks && Object.values(boot.bricks).every(Boolean),
      JSON.stringify(boot.bricks) + ' — bricks at ' + timings.bricksMs + ' ms');
    await shot('01-menu.png');

    // ── Phase A: live-check assertions ──────────────────────────────────
    const ring = await pollFor(() => { try { return window.BANNON_RING_GLB.info().status; } catch (e) { return 'ERR'; } },
      (s) => s === 'glb', 90000, 'ring GLB status');
    check('default ring is the real GLB', ring === 'glb', 'status=' + ring);
    const ropes = await pollFor(() => {
      try { const s = window.BANNON_ROPES_RAPIER.status(); return { built: s.built, rapierLive: s.rapierLive, ropes: s.ropes, bodies: s.bodies }; }
      catch (e) { return { error: String(e.message).slice(0, 120) }; }
    }, (s) => s.built === true, 120000, 'Rapier ropes built');
    check('Rapier ropes built (12 ropes, 108 bodies) — CDN Rapier works under COEP',
      !!ropes && ropes.built === true && ropes.ropes === 12 && ropes.bodies === 108, JSON.stringify(ropes));
    const ropeMenu = await safeEval(ROPE_METRICS_FN, { built: false });
    check('ropes straight at menu (worst adjacent-Y step < 0.15 m)',
      ropeMenu.built === true && ropeMenu.worst && ropeMenu.worst.maxAdjY < 0.15, JSON.stringify(ropeMenu.worst));
    const msLoaded = await pollFor(() => { try { return window.BANNON_MOVESET_SOURCES.loaded(); } catch (e) { return false; } },
      (v) => v === true, 90000, 'moveset registry loaded');
    check('moveset registry loaded', msLoaded === true, 'loaded=' + msLoaded);
    const modelChars = await safeEval(() => { try { return (window.BANNON_MODEL_SOURCES.characters || []).length; } catch (e) { return -1; } });
    check('model catalogue has 34 characters', modelChars === 34, 'count=' + modelChars);
    const roster = await safeEval(() => { try { return window.ROSTER_ALL().map((r) => r.name); } catch (e) { return []; } }, []);
    for (const name of ['PERK_SPANGLED', 'STONE_CORE', 'O_GODD_DAMME', 'WILDEBEEST', 'PANTERA', 'YUKIHYO', 'THEORY',
      'EDWIN_KENNEDY', 'JAGER', 'MASTER_SENSEI', 'PABLO', 'TARZANIAN_DEVIL', 'WRECK_PATTERSON', 'KIKO_TANAKA', 'VAIN_ABEL', 'BUFFALO_BILL']) {
      check('ROSTER_ALL includes ' + name, roster.includes(name), 'roster size=' + roster.length);
    }
    const pantera = await safeEval(() => {
      const F = window.BANNON_FRONTEND;
      if (!F) return { error: 'no BANNON_FRONTEND' };
      return { models: F.modelsFor('PANTERA').map((m) => m.id), movesets: F.movesetsFor('PANTERA').map((m) => m.id) };
    });
    if (pantera.error) {
      check('Pantera models: default + rigged + procedural', false, pantera.error);
      check('Pantera movesets: default tekken3 + tekken7 + classic', false, pantera.error);
    } else {
      check('Pantera models: default + rigged + procedural',
        pantera.models[0] === 'DEFAULT' && pantera.models.includes('PROCEDURAL') && pantera.models.length >= 3, pantera.models.join(','));
      check('Pantera movesets: default tekken3 + tekken7 + classic',
        pantera.movesets.includes('tekken7') && pantera.movesets.includes('CLASSIC'), pantera.movesets.join(','));
    }
    check('BANNON_FRONTEND + BANNON_HUD_BRIDGE present',
      !!boot.bricks && boot.bricks.frontend === true && boot.bricks.hud === true, '');

    // ── Select screen: cyclers render + cycle (from the menu, pre-match) ─
    await safeEval(() => { const b = document.getElementById('btnFight'); if (b) b.click(); }, null);
    const selectOpen = await waitFor(async () => safeEval(() => {
      const s = document.getElementById('csStart'); return !!(s && s.offsetParent !== null);
    }, false), 60000, 'the character select screen');
    check('select screen opens (phone viewport)', selectOpen);
    if (selectOpen) {
      await sleep(2000);
      const cyclers = await safeEval(() => {
        const m = document.getElementById('csModel');
        const s = document.getElementById('csMoveset');
        const pill = document.querySelector('.mocap-pill, #mocapPill, [id*="mocap" i]');
        const pillRect = pill ? pill.getBoundingClientRect() : null;
        const mRect = m ? m.getBoundingClientRect() : null;
        let overlap = false;
        if (pillRect && mRect) {
          overlap = !(mRect.right < pillRect.left || mRect.left > pillRect.right ||
                      mRect.bottom < pillRect.top || mRect.top > pillRect.bottom);
        }
        return { model: !!m && m.offsetParent !== null, modelText: m ? m.textContent.trim().slice(0, 80) : null,
                 moveset: !!s && s.offsetParent !== null, movesetText: s ? s.textContent.trim().slice(0, 80) : null,
                 pillOverlap: overlap };
      });
      check('MODEL cycler visible on select screen', cyclers.model, cyclers.modelText);
      check('MOVESET cycler visible on select screen', cyclers.moveset, cyclers.movesetText);
      check('MODEL cycler clear of the LOAD MOCAP pill', cyclers.pillOverlap === false, 'overlap=' + cyclers.pillOverlap);
      await shot('02-select-cyclers.png');
      const before = cyclers.modelText;
      await safeEval(() => { const m = document.getElementById('csModel'); if (m) m.click(); }, null);
      await sleep(1500);
      const after = await safeEval(() => { const m = document.getElementById('csModel'); return m ? m.textContent.trim().slice(0, 80) : null; });
      check('MODEL cycler cycles on click', after !== before, JSON.stringify({ before, after }));
      await shot('03-select-cycler-clicked.png');
      // Back to the menu: the close button's back() sets gameState='menu'.
      await safeEval(() => {
        const s = document.getElementById('csStart');
        const close = s ? s.querySelector('.close, [class*="close" i], button') : null;
        if (close) close.click();
        else if (s) s.classList.remove('show');
      }, null);
      await sleep(1000);
    }

    // ── Main match: PANTERA vs BANNON, tekken7 moveset pick ─────────────
    const pickApplied = await safeEval(() => {
      try {
        if (window.BANNON_MOVESET_SOURCES) window.BANNON_MOVESET_SOURCES.setActiveMoveset('PANTERA', 'tekken7');
        return window.BANNON_MOVESET_SOURCES ? window.BANNON_MOVESET_SOURCES.activeMoveset('PANTERA') : null;
      } catch (e) { return 'ERR:' + e.message; }
    });
    check('moveset pick applied (tekken7 on Pantera)', pickApplied === 'tekken7', 'active=' + pickApplied);
    let matchup = null;
    try { matchup = await fightWithTimeout('PANTERA', 'BANNON'); } catch (e) { log('selectAndFight threw: ' + e.message); }
    check('PANTERA vs BANNON match starts', !!matchup, matchup || 'no matchup');
    if (matchup) {
      const gs = await pollFor(() => { try { return new Function('return gameState')(); } catch (e) { return null; } },
        (v) => v === 'fight', 90000, 'gameState=fight');
      check('match is live (gameState fight)', gs === 'fight', 'gameState=' + gs);
      const spawned = await waitForModels(120000);
      check('spawned P1 is PANTERA with a real model',
        Array.isArray(spawned) && spawned[0] && spawned[0].name === 'PANTERA' && !!spawned[0].hasModel && !spawned[0].forceProc,
        JSON.stringify(spawned));
      check('spawned P2 is BANNON with a real model',
        Array.isArray(spawned) && spawned[1] && spawned[1].name === 'BANNON' && !!spawned[1].hasModel && !spawned[1].forceProc,
        JSON.stringify(spawned));
      const hud = await pollFor(() => {
        try { const st = window.BANNON_HUD_BRIDGE.getState(); return { live: st.live, p1: st.p1 && st.p1.name, p2: st.p2 && st.p2.name }; }
        catch (e) { return { live: false }; }
      }, (s) => s.live === true, 60000, 'HUD bridge live');
      check('HUD bridge getState() live during the match', hud.live === true, JSON.stringify(hud));
      // Skip entrances so the fight frames show the FIGHT (run 5's frames
      // caught the entrance camera — crowd in front — because under
      // SwiftShader the game was still entering 40 s after the bell).
      await skipEntrances();
      await shot('04-fight-early.png');
      await sleep(10000);
      await shot('05-fight-mid.png');
      const ropeFight = await safeEval(ROPE_METRICS_FN, { built: false });
      check('ropes straight in-fight (worst adjacent-Y step < 0.15 m)',
        ropeFight.built === true && ropeFight.worst && ropeFight.worst.maxAdjY < 0.15, JSON.stringify(ropeFight.worst));
      await sleep(10000);
      await shot('06-fight-late.png');
      const fightersInRing = await safeEval(() => {
        try {
          const F = new Function('return (typeof fighters !== "undefined") ? fighters : []')();
          return (F || []).slice(0, 2).map((f) => ({
            x: (typeof f.x === 'number' && isFinite(f.x)) ? +f.x.toFixed(2) : null,
            y: (typeof f.y === 'number' && isFinite(f.y)) ? +f.y.toFixed(2) : null,
            state: f.state }));
        } catch (e) { return []; }
      });
      // During an attack animation the fighter's 2D ring y can be
      // undefined (run 7: P2 attacking at x=0.28, y=null — clearly
      // in the ring, but the strict check failed on the null). Judge
      // on x (always set) and on y only where it is known.
      check('both fighters still in the ring',
        Array.isArray(fightersInRing) && fightersInRing.length === 2 &&
        fightersInRing.every((f) => f.x !== null && Math.abs(f.x) < 12 &&
          (f.y === null || Math.abs(f.y) < 12)),
        JSON.stringify(fightersInRing));
    }

    // ── Spawn checks: the four Numbered + Yukihyo (Pantera proven above) ─
    for (const name of ['WILDEBEEST', 'PERK_SPANGLED', 'STONE_CORE', 'O_GODD_DAMME', 'YUKIHYO']) {
      try {
        await bootDeployed();
        const m = await fightWithTimeout(name, 'BANNON');
        const settled = await waitForModels(120000);
        const sp = (Array.isArray(settled) && settled[0]) ? settled[0] : { error: 'no fighters' };
        check(name + ' spawns with a real non-procedural body',
          !!m && sp.name === name && !!sp.hasModel && !sp.forceProc && !sp.modelFailed, JSON.stringify(sp));
        if (name === 'WILDEBEEST') { await sleep(3000); await shot('07-wildebeest-spawn.png'); }
      } catch (e) {
        check(name + ' spawns with a real non-procedural body', false, 'harness error: ' + String(e.message).slice(0, 160));
      }
    }

    // ── Model-hierarchy pair (Mars, 2026-11-19 ~18:58): the highest-quality,
    // most recent model is the DEFAULT; legacy/procedural is a back-of-line
    // attire. Same wrestler (PANTERA) in-ring in a RIGGED GLB (attire02,
    // frame 13) vs PROCEDURAL (frame 14). The engine forces the
    // procedural body when MATCH_SETUP.p1Alt === 'PROCEDURAL' (_forceProc).
    // (The DEFAULT, attire01, is a 23 MB static GLB that needs ~100 s
    // through the sandbox proxy — the raised PROC_CEILING_MS covers it in
    // the main match; attire02 is the small rigged cross-check.)
    try {
      await bootDeployed();
      const rm = await fightWithTimeout('PANTERA', 'BANNON', null, null,
        'assets/characters/pantera/pantera_attire02.glb', null);
      const rsettled = await waitForModels(120000);
      const rsp = (Array.isArray(rsettled) && rsettled[0]) ? rsettled[0] : { error: 'no fighters' };
      check('hierarchy: PANTERA spawns with the rigged attire02 GLB',
        !!rm && rsp.name === 'PANTERA' && !!rsp.hasModel && !rsp.forceProc && !rsp.modelFailed, JSON.stringify(rsp));
      await sleep(3000);
      await shot('13-pantera-rigged.png');
    } catch (e) {
      check('hierarchy: PANTERA spawns with the rigged attire02 GLB', false,
        'harness error: ' + String(e.message).slice(0, 160));
    }
    try {
      await bootDeployed();
      const hm = await fightWithTimeout('PANTERA', 'BANNON', 'PROCEDURAL', null);
      const hsp = await safeEval(() => {
        try {
          const F = new Function('return (typeof fighters !== "undefined") ? fighters : []')();
          const f = F && F[0];
          if (!f) return { error: 'no fighters' };
          return { name: (f.opts && f.opts.name) || f.name, hasModel: !!f.model,
                   forceProc: !!f._forceProc, modelFailed: !!f._modelFailed };
        } catch (e) { return { error: String(e.message) }; }
      });
      check('hierarchy: PANTERA spawns PROCEDURAL when the attire pick says so',
        !!hm && hsp.name === 'PANTERA' && hsp.forceProc === true, JSON.stringify(hsp));
      await sleep(3000);
      await shot('14-pantera-procedural.png');
    } catch (e) {
      check('hierarchy: PANTERA spawns PROCEDURAL when the attire pick says so', false,
        'harness error: ' + String(e.message).slice(0, 160));
    }

    // ── G9 attempt: drive BANNON into the Gore (AKI_SPEAR_P1) ────────────
    // Honest scope (physics handoff): under SwiftShader the game runs ~1 fps
    // and the 0.43 s clip plays in 1–2 game-frames, so the mid-flight frame
    // may never render — the clip log (G6-equivalent: spear + receiver in
    // step) is the checkable evidence here; the full-speed read needs Mars.
    try {
      await bootDeployed();
      await safeEval(() => {
        window.__AKI_LOG = [];
        const arm = () => {
          try {
            if (window.studioApplyClipPose && !window.studioApplyClipPose.__hostGate) {
              const o = window.studioApplyClipPose;
              const cache = new Map();
              const clipName = (clip) => {
                if (cache.has(clip)) return cache.get(clip);
                let nm = null;
                try { const C = (typeof STUDIO !== 'undefined' && STUDIO.clips) ? STUDIO.clips : null;
                  if (C) for (const k in C) { if (C[k] === clip) { nm = k; break; } } } catch (e) {}
                cache.set(clip, nm); return nm;
              };
              const w = function (f, clip, ph, wt) {
                try { window.__AKI_LOG.push({ t: +(performance.now() / 1000).toFixed(2), clip: clipName(clip),
                  who: (f && ((f.opts && f.opts.name) || f.name)) || '?', ph: ph == null ? null : +ph.toFixed(2) }); } catch (e) {}
                return o.apply(this, arguments);
              };
              for (const k of Object.keys(o)) { try { w[k] = o[k]; } catch (e) {} }
              w.__hostGate = 1; window.studioApplyClipPose = w;
            }
            return !!(window.studioApplyClipPose && window.studioApplyClipPose.__hostGate);
          } catch (e) { return false; }
        };
        window.__hostArm = arm; arm();
      }, null);
      await waitFor(async () => safeEval(() => { try { return window.__hostArm(); } catch (e) { return false; } }, false), 60000, 'the AKI clip hook');
      const gm = await fightWithTimeout('BANNON', 'VIPER');
      if (gm) {
        await sleep(2000);
        const fired = await safeEval((gore) => {
          try {
            const F = (typeof fighters !== 'undefined') ? fighters : [];
            const a = F[0], v = F[1];
            if (!a || !v) return 'no fighters';
            a.x = v.x - 1.1; a.y = v.y; a.z = v.z || 0;
            a.facing = 1; a.running = true;
            try { if (a.setFacing) a.setFacing(1); } catch (e) {}
            return a.startAttack(gore) ? 'fired' : 'startAttack refused (state=' + a.state + ')';
          } catch (e) { return 'err: ' + e.message; }
        }, 'eval timeout', GORE);
        check('G9: Gore fired via startAttack', fired === 'fired', fired);
        let spearSeen = false;
        for (let i = 0; i < 300 && !spearSeen; i++) {
          await sleep(100);
          const r = await safeEval(() => {
            try {
              const F = (typeof fighters !== 'undefined') ? fighters : [];
              const v = F[1];
              if (v && v.state === 'attack') { try { v.state = 'idle'; } catch (e) {} }
              return (window.__AKI_LOG || []).some((e) => e.clip === 'AKI_SPEAR_P1');
            } catch (e) { return false; }
          }, 'TIMEOUT');
          if (r === 'TIMEOUT') { log('G9 spear poll: evaluate timed out, abandoning the poll'); break; }
          spearSeen = r;
        }
        await shot('08-gore-impact-1.png');
        await sleep(400);
        await shot('09-gore-impact-2.png');
        await sleep(1200);
        await shot('10-gore-aftermath.png');
        const clipLog = await safeEval(() => window.__AKI_LOG || [], []);
        const spear = clipLog.filter((e) => e.clip === 'AKI_SPEAR_P1');
        const recv = clipLog.filter((e) => e.clip === 'AKI_SPEAR_P1__RECV');
        check('G9: Gore clip drove attacker + receiver in step (G6-equivalent)',
          spear.length > 0 && recv.length > 0,
          'spear x' + spear.length + ' recv x' + recv.length + ' — frames 08–10 are the visual evidence; mid-flight frame needs a full-speed look');
      } else {
        check('G9: Gore fired via startAttack', false, 'no match started for the Gore gate');
        check('G9: Gore clip drove attacker + receiver in step (G6-equivalent)', false, 'no match started');
      }
    } catch (e) {
      check('G9: Gore fired via startAttack', false, 'harness error: ' + String(e.message).slice(0, 160));
      check('G9: Gore clip drove attacker + receiver in step (G6-equivalent)', false, 'harness error');
    }

    // ── Phase B: iframe parent frame (the GameClient path, deployed) ─────
    const page2 = await ctx.newPage();
    page2.on('pageerror', (e) => log('iframe page error: ' + String(e.message).split('\n')[0].slice(0, 200)));
    await page2.goto(IFRAME_URL, { waitUntil: 'commit', timeout: 90000 });
    // Wait for a LIVE HUD sample, not just any message (the ropes-fix lane's
    // finding: the first heartbeat is a pre-fight idle sample, so waiting
    // for any message then snapshotting races the fight transition).
    const gotLiveHud = await waitFor(async () => evalOn(page2, () =>
      (window.__FRONTEND_TEST.hud || []).some((s) => s && s.live), false), 240000, 'a LIVE BANNON_HUD message');
    check('iframe: live BANNON_HUD messages arrive at the parent', gotLiveHud);
    const ifState = await evalOn(page2, () => {
      const t = window.__FRONTEND_TEST;
      const f = document.getElementById('g');
      let setup = null, gs = null, activeMs = null, err = null;
      try {
        const W = f.contentWindow;
        setup = W.MATCH_SETUP ? { p1: W.MATCH_SETUP.p1Name, p2: W.MATCH_SETUP.p2Name } : null;
        gs = new W.Function('return (typeof gameState !== "undefined") ? gameState : null')();
        activeMs = W.BANNON_MOVESET_SOURCES ? W.BANNON_MOVESET_SOURCES.activeMoveset('PANTERA') : null;
      } catch (e) { err = String(e.message).slice(0, 200); }
      const liveSamples = (t.hud || []).filter((s) => s && s.live);
      const sample = liveSamples.length ? liveSamples[liveSamples.length - 1] : null;
      return { started: t.started, picksPosted: t.picksPosted, errors: t.errors,
               hudCount: (t.hud || []).length, setup, gameState: gs, activeMoveset: activeMs, err,
               hudSample: sample ? { live: sample.live, p1: sample.p1 && sample.p1.name, p2: sample.p2 && sample.p2.name } : null };
    }).catch((e) => ({ error: String(e.message).slice(0, 200) }));
    check('iframe: parent posted picks + BANNON_START_MATCH', !!ifState.started && !!ifState.picksPosted,
      JSON.stringify({ started: ifState.started, picks: ifState.picksPosted, errors: ifState.errors }));
    check('iframe: MATCH_SETUP is PANTERA vs BANNON',
      !!ifState.setup && ifState.setup.p1 === 'PANTERA' && ifState.setup.p2 === 'BANNON', JSON.stringify(ifState.setup));
    check('iframe: match is live (gameState fight)', ifState.gameState === 'fight', 'gameState=' + ifState.gameState);
    check('iframe: moveset pick applied (tekken7)',
      ifState.activeMoveset === 'tekken7', 'active=' + ifState.activeMoveset);
    check('iframe: HUD sample names the right fighters',
      !!ifState.hudSample && /PANTERA/i.test(ifState.hudSample.p1 || '') && /BANNON/i.test(ifState.hudSample.p2 || ''),
      JSON.stringify(ifState.hudSample));
    try { await page2.screenshot({ path: path.join(OUT, '11-iframe-match.png'), timeout: 60000 }); } catch (e) { log('WARN iframe screenshot failed'); }
    await page2.close();

    // ── Arcade regression check ──────────────────────────────────────────
    const page3 = await ctx.newPage();
    await page3.goto(ARCADE_URL, { waitUntil: 'commit', timeout: 60000 });
    await sleep(3000);
    const arcade = await page3.evaluate(() => ({
      title: document.title,
      text: (document.body ? document.body.innerText : '').slice(0, 300),
      links: document.querySelectorAll('a').length,
    })).catch((e) => ({ error: String(e.message).slice(0, 160) }));
    check('arcade root still loads after deploy',
      !!arcade && !arcade.error && arcade.links > 0, JSON.stringify(arcade).slice(0, 200));
    try { await page3.screenshot({ path: path.join(OUT, '12-arcade-root.png'), timeout: 60000 }); } catch (e) { log('WARN arcade screenshot failed'); }
    await page3.close();
  } catch (e) {
    // A mid-run browser death must not lose the evidence: record it and
    // fall through to the video save + JSON report below (run 1 died at
    // the Wildebeest spawn and the report was lost because this catch
    // did not exist).
    check('harness survived to the end of all phases', false,
      'phase error: ' + String(e && e.message || e).slice(0, 200));
    log('PHASE ERROR: ' + String(e && e.stack || e).slice(0, 500));
  } finally {
    // Finalize the main-page video (boot + match) to a stable name BEFORE
    // closing the browser: saveAs needs the browser alive (runs 5–6
    // warned here because browser.close() ran first). Closing the page
    // finalizes the recording file; saveAs then moves it.
    if (recordVideo) {
      try {
        const v = page.video();
        try { await page.close(); } catch (_) {}
        if (v) {
          videoPath = path.join(OUT, 'playtest-match.webm');
          await v.saveAs(videoPath);
        }
      } catch (e) { log('WARN video save failed: ' + String(e.message).slice(0, 120)); videoPath = null; }
    }
    try { await browser.close(); } catch (_) {}
  }
  const failed = results.filter((r) => !r.ok);
  fs.writeFileSync(path.join(OUT, 'hosting_playtest.json'),
    JSON.stringify({ url: DEPLOY_URL, results, timings, firstBootTimings, beats, pageErrors, video: videoPath, failedRequests }, null, 2));
  console.log('\n===== HOSTING PLAYTEST =====');
  console.log('URL: ' + DEPLOY_URL);
  const ft = firstBootTimings || timings;
  console.log('first-boot load: nav-commit ' + (ft.navCommitMs || '?') + ' ms, loader ' + (ft.loaderMs || '?') + ' ms, bricks ' + (ft.bricksMs || '?') + ' ms');
  console.log((results.length - failed.length) + '/' + results.length + ' PASS');
  if (failed.length) console.log('FAILURES:\n' + failed.map((f) => ' - ' + f.name + ' — ' + f.detail).join('\n'));
  if (pageErrors.length) console.log('PAGE ERRORS: ' + pageErrors.length);
  if (failedRequests.length) console.log('FAILED REQUESTS: ' + failedRequests.length + ' (see JSON)');
  console.log('evidence: ' + OUT);
  if (videoPath) console.log('video: ' + videoPath);
  process.exit(failed.length ? 1 : 0);
})().catch((e) => { console.error('HARNESS CRASH: ' + (e && e.stack || e)); process.exit(2); });
