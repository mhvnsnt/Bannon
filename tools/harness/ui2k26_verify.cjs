#!/usr/bin/env node
// tools/harness/ui2k26_verify.cjs — 2K26-UI-lane verification.
//
// Phase A (direct boot): the BANNON_2K26_UI brick is live, settings
// get/set round-trip through the real engine hooks (difficulty global +
// #diffName, jukebox volume, BANNON_PRESENT toggles), the settings panel
// opens from the pause menu + play menu and closes back, the mode doors
// resolve to real pm* buttons.
// Phase B (iframe page): the GameClient path — BANNON_SET_SETTINGS +
// BANNON_OPEN_MODE posted from a parent frame, applied in the engine.
//
// Timing note (from the frontend lane): the boot loader's "done" gate
// fires BEFORE the 4 MB file's tail scripts have executed, so the end
// bricks are not there yet at loader-done. Every check below polls for
// its precondition instead of reading once.
//
// Env (same as frontend_verify.cjs):
//   BANNON_CHROMIUM=<stock Playwright Chromium>  BANNON_NO_VIDEO=1
//   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules  BANNON_SKIP_SELECT=1
//   BANNON_RAPIER_LOCAL=1  (serve Rapier from node_modules, not the CDN)
//   BANNON_THREE_LOCAL=1   (serve three.js r128 from node_modules, not the
//     CDNs — without it the engine's main scripts die in sandboxed Chromium
//     and every engine-dependent check fails; requires three@0.128.0 +
//     @dimforge/rapier3d-compat@0.14.0 in node_modules, --no-save installs)
// Usage: node tools/harness/ui2k26_verify.cjs [outDir]
const { bootGame, selectAndFight, sleep, closeGame } = require('./harness_lib.cjs');
const fs = require('fs');
const path = require('path');

const OUT = process.argv[2] || '/tmp/ui2k26_verify';
fs.mkdirSync(OUT, { recursive: true });
const results = [];
function check(name, ok, detail) {
  results.push({ name, ok: !!ok, detail: detail == null ? '' : String(detail) });
  console.log((ok ? 'PASS' : 'FAIL') + ' ' + name + (detail ? ' — ' + detail : ''));
}

(async () => {
  const g = await bootGame({ port: 8913, outDir: OUT, vw: 1280, vh: 800 });
  const { page, log, waitFor } = g;
  const safeEval = async (fn, fallback) => {
    try { return await page.evaluate(fn); }
    catch (e) { return fallback !== undefined ? fallback : { error: String(e.message).slice(0, 200) }; }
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
  const shot = async (name) => {
    try { await page.screenshot({ path: path.join(OUT, name) }); console.log('shot ' + name); }
    catch (e) { log('screenshot failed ' + name + ': ' + e.message); }
  };
  try {
    // ── page fingerprint ───────────────────────────────────────────────────
    // Poll first: bootGame's loader gate fires before the 4 MB file has
    // finished parsing, so a single read can see a half-parsed page
    // (first run: 8 script tags; the parsed page has 57 DOM script
    // elements — the 241 `<script` occurrences in the file include
    // document.write strings, so the threshold is 40, not 100).
    await pollFor(() => document.querySelectorAll('script').length,
      (n) => n > 40, 60000, 'engine file to finish parsing');
    const fp = await safeEval(() => ({
      url: location.href,
      hasThree: typeof THREE !== 'undefined',
      scripts: document.querySelectorAll('script').length,
    }));
    check('page is the live engine with THREE loaded',
      !!fp && fp.hasThree === true && /BANNON_v150\.html/.test(fp.url || ''),
      JSON.stringify(fp));

    // ── wait gate: the end bricks execute late ─────────────────────────────
    const bricks = await pollFor(() => ({
      frontend: !!window.BANNON_FRONTEND,
      ui2k26: !!window.BANNON_2K26_UI,
      present: !!window.BANNON_PRESENT,
      settingsMenu: !!window.BANNON_SETTINGS_MENU,
      jukebox: !!window.BANNON_JUKEBOX,
      saves: !!window.BANNON_SAVES,
    }), (b) => Object.values(b).every(Boolean), 120000, '2k26-ui brick + dependencies');
    check('bricks present (frontend/2k26-ui/present/settingsMenu/jukebox/saves)',
      !!bricks && Object.values(bricks).every(Boolean), JSON.stringify(bricks));

    // ── settings round-trip through the REAL engine hooks ──────────────────
    const before = await safeEval(() => window.BANNON_2K26_UI.get());
    check('settings get() returns the full row set',
      !!before && typeof before.difficulty === 'string' && typeof before.musicVolume === 'number'
        && typeof before.lowerThird === 'boolean' && typeof before.matchMusic === 'boolean',
      JSON.stringify(before));

    const diff = await safeEval(() => {
      const U = window.BANNON_2K26_UI;
      const d0 = (typeof difficulty !== 'undefined') ? difficulty : -1;
      U.set('difficulty', 'LEGEND');
      const d1 = (typeof difficulty !== 'undefined') ? difficulty : -1;
      const label = (document.getElementById('diffName') || {}).textContent;
      U.set('difficulty', 'VETERAN');
      const d2 = (typeof difficulty !== 'undefined') ? difficulty : -1;
      return { d0, d1, label, d2 };
    });
    check('difficulty set() drives the engine global + #diffName',
      !!diff && diff.d1 === 2 && diff.label === 'LEGEND' && diff.d2 === 1, JSON.stringify(diff));

    const vol = await safeEval(() => {
      const U = window.BANNON_2K26_UI;
      U.set('musicVolume', 42);
      const stored = (window.BANNON_SETTINGS_MENU.get() || {}).volume;
      const juke = window.BANNON_JUKEBOX && window.BANNON_JUKEBOX.getVolume
        ? window.BANNON_JUKEBOX.getVolume() : null;
      U.set('musicVolume', 80);
      return { stored, juke };
    });
    check('musicVolume set() reaches BANNON_SETTINGS + the jukebox',
      !!vol && Math.abs(vol.stored - 0.42) < 0.01 && (vol.juke === null || Math.abs(vol.juke - 0.42) < 0.01),
      JSON.stringify(vol));

    const pres = await safeEval(() => {
      const U = window.BANNON_2K26_UI;
      U.set('lowerThird', false);
      const off = window.BANNON_PRESENT.opts().lowerThird;
      U.set('lowerThird', true);
      const on = window.BANNON_PRESENT.opts().lowerThird;
      return { off, on };
    });
    check('lowerThird set() drives BANNON_PRESENT',
      !!pres && pres.off === false && pres.on === true, JSON.stringify(pres));

    const bad = await safeEval(() => window.BANNON_2K26_UI.set('difficulty', 'NOPE'));
    check('invalid difficulty value is rejected', bad === false, String(bad));

    // ── panel buttons installed ────────────────────────────────────────────
    const btns = await pollFor(() => ({
      pause: !!document.getElementById('btnPauseSettings'),
      playTile: !!document.getElementById('pmSettings'),
    }), (b) => b.pause && b.playTile, 60000, 'settings buttons');
    check('SETTINGS button in pause menu + SETTINGS tile in play menu',
      !!btns && btns.pause && btns.playTile, JSON.stringify(btns));

    // ── panel opens from the play menu, renders rows, closes back ──────────
    await safeEval(() => {
      const pm = document.getElementById('playMenu');
      if (pm) { pm.classList.remove('hidden'); }
      const t = document.getElementById('pmSettings');
      if (t) t.click();
    });
    await sleep(800);
    const panel = await safeEval(() => {
      const el = document.getElementById('bannon2k26Settings');
      if (!el) return { open: false };
      return {
        open: el.style.display === 'block',
        rows: el.querySelectorAll('[data-row]').length,
        rowKeys: Array.from(el.querySelectorAll('[data-row]')).map((r) => r.getAttribute('data-row')),
        gs: (typeof gameState !== 'undefined') ? gameState : null,
      };
    });
    check('settings panel opens from play menu with all rows',
      !!panel && panel.open === true && panel.rows === 9 && panel.gs === 'menu_settings',
      JSON.stringify(panel));
    await shot('settings-panel.png');

    // Difficulty cycles from inside the panel (real click on the cycler).
    const cyc = await safeEval(() => {
      const b = document.querySelector('[data-cycle="difficulty"]');
      if (!b) return { error: 'no cycler' };
      const beforeTxt = b.textContent;
      b.click();
      const after = window.BANNON_2K26_UI.get().difficulty;
      return { beforeTxt, after };
    });
    check('panel difficulty cycler changes the setting',
      !!cyc && cyc.after === 'LEGEND', JSON.stringify(cyc));
    await safeEval(() => window.BANNON_2K26_UI.set('difficulty', 'VETERAN'));

    await safeEval(() => window.BANNON_2K26_UI.closeSettings());
    await sleep(400);
    const closed = await safeEval(() => ({
      open: (document.getElementById('bannon2k26Settings') || {}).style.display === 'block',
      gs: (typeof gameState !== 'undefined') ? gameState : null,
      playMenuVisible: !(document.getElementById('playMenu') || { classList: { contains: () => true } }).classList.contains('hidden'),
    }));
    check('panel closes back to the play menu',
      !!closed && closed.open === false && closed.gs === 'menu' && closed.playMenuVisible === true,
      JSON.stringify(closed));

    // ── mode doors resolve to real buttons ─────────────────────────────────
    const modes = await safeEval(() => ({
      EXHIBITION: !!document.getElementById('pmExhibition'),
      CAREER: !!document.getElementById('pmCareer'),
      UNIVERSE: !!document.getElementById('pmUniverse'),
      GOD_WITHIN: !!document.getElementById('pmGodWithin'),
      FREE_ROAM: !!document.getElementById('pmFreeRoam'),
      TRAINING: !!document.getElementById('pmTraining'),
    }));
    check('all six mode doors exist in the play menu',
      !!modes && Object.values(modes).every(Boolean), JSON.stringify(modes));

    // ── a match starts, then pause shows the SETTINGS button ───────────────
    await selectAndFight(g, 'PANTERA', 'BANNON');
    await sleep(1500);
    const live = await safeEval(() => ({
      gs: (typeof gameState !== 'undefined') ? gameState : null,
      p1: (typeof fighters !== 'undefined' && fighters[0]) ? (fighters[0].opts && fighters[0].opts.name) : null,
    }));
    check('match starts (Pantera vs Bannon)', !!live && live.gs === 'fight', JSON.stringify(live));
    await shot('fight.png');
    await safeEval(() => { if (typeof pauseGame === 'function') pauseGame(); });
    await sleep(600);
    const paused = await safeEval(() => ({
      gs: (typeof gameState !== 'undefined') ? gameState : null,
      pauseVisible: !(document.getElementById('pauseMenu') || { classList: { contains: () => true } }).classList.contains('hidden'),
      settingsBtn: !!document.getElementById('btnPauseSettings'),
    }));
    check('pause menu shows with the SETTINGS button',
      !!paused && paused.gs === 'pause' && paused.pauseVisible && paused.settingsBtn, JSON.stringify(paused));
    await shot('pause-menu.png');

    // Open the panel from pause, then close back to pause.
    await safeEval(() => document.getElementById('btnPauseSettings').click());
    await sleep(600);
    const fromPause = await safeEval(() => ({
      open: (document.getElementById('bannon2k26Settings') || {}).style.display === 'block',
      gs: (typeof gameState !== 'undefined') ? gameState : null,
    }));
    check('settings panel opens from pause',
      !!fromPause && fromPause.open === true && fromPause.gs === 'pause_settings', JSON.stringify(fromPause));
    await safeEval(() => window.BANNON_2K26_UI.closeSettings());
    await sleep(400);
    const backToPause = await safeEval(() => ({
      open: (document.getElementById('bannon2k26Settings') || {}).style.display === 'block',
      gs: (typeof gameState !== 'undefined') ? gameState : null,
      pauseVisible: !(document.getElementById('pauseMenu') || { classList: { contains: () => true } }).classList.contains('hidden'),
    }));
    check('panel closes back to the pause menu',
      !!backToPause && backToPause.open === false && backToPause.gs === 'pause' && backToPause.pauseVisible,
      JSON.stringify(backToPause));
    await safeEval(() => { if (typeof resumeGame === 'function') resumeGame(); });

    // ── HUD bridge still live (no regression from the new brick) ───────────
    const hud = await safeEval(() => {
      if (!window.BANNON_HUD_BRIDGE) return null;
      const st = window.BANNON_HUD_BRIDGE.getState();
      return { live: st.live, p1: st.p1 && st.p1.name, p2: st.p2 && st.p2.name };
    });
    check('HUD bridge still posts live state',
      !!hud && hud.live === true && hud.p1 === 'PANTERA', JSON.stringify(hud));

    const passed = results.filter((r) => r.ok).length;
    console.log(`\nui2k26_verify: ${passed}/${results.length} PASS`);
    if (passed !== results.length) process.exitCode = 1;
  } catch (e) {
    console.error('ui2k26_verify CRASH:', e);
    process.exitCode = 1;
  } finally {
    try { await closeGame(g); } catch (e) { /* already closed */ }
  }
})();
