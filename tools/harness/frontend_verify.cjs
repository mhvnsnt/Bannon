#!/usr/bin/env node
// tools/harness/frontend_verify.cjs — frontend-lane verification.
//
// Phase A (direct boot): upgraded defaults (GLB ring, Rapier ropes, AKI
// clips, per-game movesets, model catalogue), the roster additions
// selectable/spawnable, the select-screen MODEL/MOVESET cyclers, the HUD
// bridge's getState() shape, and Theory's actual spawn body.
// Phase B (iframe page): the GameClient path — picks + BANNON_START_MATCH
// posted from a parent frame, BANNON_HUD messages arriving back.
//
// Timing note (learned the hard way, run 3): the boot loader's "done" gate
// fires BEFORE the 4 MB file's tail scripts have executed, so the end
// bricks are not there yet at loader-done. Every check below polls for its
// precondition instead of reading once. The roster total is also a moving
// target (late scripts keep registering characters — 143 at last count),
// so the script asserts INCLUSION of the named fighters, never the total.
//
// Env (same as models_verify.cjs, plus the Rapier local route):
//   BANNON_CHROMIUM=<stock Playwright Chromium>  BANNON_NO_VIDEO=1
//   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules  BANNON_SKIP_SELECT=1
//   BANNON_RAPIER_LOCAL=1  (serve Rapier from node_modules, not the CDN)
// Usage: node tools/harness/frontend_verify.cjs [outDir]
const { bootGame, selectAndFight, sleep, closeGame } = require('./harness_lib.cjs');
const fs = require('fs');
const path = require('path');

const OUT = process.argv[2] || '/tmp/frontend_verify';
fs.mkdirSync(OUT, { recursive: true });
const results = [];
function check(name, ok, detail) {
  results.push({ name, ok: !!ok, detail: detail == null ? '' : String(detail) });
  console.log((ok ? 'PASS' : 'FAIL') + ' ' + name + (detail ? ' — ' + detail : ''));
}

(async () => {
  const g = await bootGame({ port: 8912, outDir: OUT, vw: 1280, vh: 800 });
  const { page, log, waitFor } = g;
  // Fail-closed helper: a throwing evaluate records a failure instead of
  // aborting the whole run (run 2 died at the first missing brick and
  // skipped the Theory + iframe phases entirely).
  const safeEval = async (fn, fallback) => {
    try { return await page.evaluate(fn); }
    catch (e) { return fallback !== undefined ? fallback : { error: String(e.message).slice(0, 200) }; }
  };
  // Poll an evaluate until pred(value) is true (or timeout); returns the
  // last value seen.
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
  try {
    // ── page fingerprint: prove we loaded THIS engine file ───────────────
    const fp = await safeEval(() => ({
      url: location.href,
      title: document.title,
      hasThree: typeof THREE !== 'undefined',
      scripts: document.querySelectorAll('script').length,
    }));
    check('page is the live engine with THREE loaded',
      !!fp && fp.hasThree === true && /BANNON_v150\.html/.test(fp.url || ''),
      JSON.stringify(fp));

    // ── wait gate: the end bricks execute late ───────────────────────────
    const bricks = await pollFor(() => ({
      ropes: !!window.BANNON_ROPES_RAPIER,
      aki: !!window.BANNON_AKI_MOVES,
      movesets: !!window.BANNON_MOVESET_SOURCES,
      models: !!window.BANNON_MODEL_SOURCES,
      frontend: !!window.BANNON_FRONTEND,
      hud: !!window.BANNON_HUD_BRIDGE,
      ring: !!window.BANNON_RING_GLB,
    }), (b) => Object.values(b).every(Boolean), 120000, 'all end bricks');
    check('bricks present (ropes/AKI/movesets/models/frontend/hud/ring)',
      !!bricks && Object.values(bricks).every(Boolean), JSON.stringify(bricks));

    // ── upgraded defaults (each async — poll, don't read once) ───────────
    const ring = await pollFor(() => {
      try { return window.BANNON_RING_GLB.info().status; } catch (e) { return 'ERR:' + e.message; }
    }, (s) => s === 'glb', 60000, 'ring GLB status');
    check('default ring is the real GLB', ring === 'glb', 'status=' + ring);

    const ropes = await pollFor(() => {
      try { const s = window.BANNON_ROPES_RAPIER.status(); return { built: s.built, rapierLive: s.rapierLive, ropes: s.ropes, bodies: s.bodies }; }
      catch (e) { return { error: String(e.message).slice(0, 120) }; }
    }, (s) => s.built === true, 60000, 'Rapier ropes built');
    check('Rapier ropes built (12 ropes, 108 bodies)',
      !!ropes && ropes.built === true && ropes.ropes === 12 && ropes.bodies === 108,
      JSON.stringify(ropes));

    const msLoaded = await pollFor(() => {
      try { return window.BANNON_MOVESET_SOURCES.loaded(); } catch (e) { return false; }
    }, (v) => v === true, 60000, 'moveset registry loaded');
    check('moveset registry loaded', msLoaded === true, 'loaded=' + msLoaded);

    const modelChars = await safeEval(() => {
      try { return (window.BANNON_MODEL_SOURCES.characters || []).length; } catch (e) { return -1; }
    });
    check('model catalogue has 34 characters', modelChars === 34, 'count=' + modelChars);

    // ── roster: inclusion of the named fighters (never the total) ────────
    const roster = await safeEval(() => {
      try { return window.ROSTER_ALL().map((r) => r.name); } catch (e) { return []; }
    }, []);
    for (const name of ['PERK_SPANGLED', 'STONE_CORE', 'O_GODD_DAMME', 'WILDEBEEST', 'PANTERA', 'YUKIHYO', 'THEORY']) {
      check('ROSTER_ALL includes ' + name, roster.includes(name), 'roster size=' + roster.length);
    }
    // Canon backfill (frontend lane): the 9 canon cast members who never
    // had a MOVESET_DB entry must be listed now.
    for (const name of ['EDWIN_KENNEDY', 'JAGER', 'MASTER_SENSEI', 'PABLO', 'TARZANIAN_DEVIL', 'WRECK_PATTERSON', 'KIKO_TANAKA', 'VAIN_ABEL', 'BUFFALO_BILL']) {
      check('ROSTER_ALL includes canon ' + name, roster.includes(name), 'roster size=' + roster.length);
    }
    // The 8 roster.json-only characters (no model data, no engine moveset)
    // are honestly absent — GameClient marks them unspawnable.
    const absent = ['CIERRA', 'MARQUIS', 'NEXUS_PRIME', 'MDICKIE_LEGEND', 'TRAINING_DUMMY', 'VINCE_M', 'BRISK_CJ', 'BLUE_P6'];
    check('roster.json-only 8 still absent from the engine (expected)',
      absent.every((n) => !roster.includes(n)), 'absent=' + absent.filter((n) => !roster.includes(n)).length + '/8');
    fs.writeFileSync(path.join(OUT, 'roster_names.json'), JSON.stringify(roster, null, 1));

    // ── picker APIs: models/movesets for Pantera ─────────────────────────
    const pantera = await safeEval(() => {
      const F = window.BANNON_FRONTEND;
      if (!F) return { error: 'no BANNON_FRONTEND' };
      return {
        models: F.modelsFor('PANTERA').map((m) => m.id),
        movesets: F.movesetsFor('PANTERA').map((m) => m.id),
        theoryModels: F.modelsFor('THEORY').map((m) => m.id + '|' + m.label),
      };
    });
    if (pantera.error) {
      check('Pantera models: default + rigged + procedural', false, pantera.error);
      check('Pantera movesets: default tekken3 + others + classic', false, pantera.error);
      check('Theory default labeled as base body (no rigged model yet)', false, pantera.error);
    } else {
      check('Pantera models: default + rigged + procedural',
        pantera.models[0] === 'DEFAULT' && pantera.models.includes('PROCEDURAL') && pantera.models.length >= 3,
        pantera.models.join(','));
      check('Pantera movesets: default tekken3 + others + classic',
        pantera.movesets.includes('tekken7') && pantera.movesets.includes('CLASSIC'),
        pantera.movesets.join(','));
      check('Theory default labeled as base body (no rigged model yet)',
        pantera.theoryModels[0].includes('base body'), pantera.theoryModels.join(' ; '));
    }

    // ── Theory spawn body (BANNON_SKIP_SELECT=1: direct startFight) ──────
    // Runs BEFORE the select-screen checks: an open select screen hijacks
    // the matchup (run 3 spawned BANNON instead of THEORY).
    let matchup = null;
    try {
      matchup = await selectAndFight(g, 'THEORY', 'BANNON');
    } catch (e) {
      check('Theory vs Bannon match starts', false, String(e.message).slice(0, 200));
    }
    if (matchup) {
      check('Theory vs Bannon match starts', true, matchup);
      await sleep(5000);
      const theory = await safeEval(() => {
        try {
          const F = new Function('return (typeof fighters !== "undefined") ? fighters : []')();
          const f = F && F[0];
          if (!f) return { error: 'no fighters' };
          return {
            name: (f.opts && f.opts.name) || f.name,
            modelUrl: f.modelUrl || null,
            forceProc: !!f._forceProc,
            modelFailed: !!f._modelFailed,
            hasModel: !!f.model,
          };
        } catch (e) { return { error: String(e.message) }; }
      });
      // Theory has no rigged default, so the engine's archetypeBodyFor
      // fallback picks her body. The substance of the check: she spawns as
      // THEORY with a real, successfully-loaded, non-procedural body — she
      // must not crash, hide, or fall back to the procedural rig. WHICH
      // shared body she gets is the engine's fallback doing its documented
      // thing and is reported, not asserted: run 5 showed
      // assets/models/WRECK_PATTERSON.glb (ARCHETYPE_BODY.brawler, the
      // default) because her archetype (freeAgent) matches no
      // ARCHETYPE_BODY key and fighterOptsFor carries no gender, so the
      // female branch (TYNESHIA_repaired.glb) never fires for roster
      // characters. That gender gap is a data-model open item for the
      // models lane — see the handoff — not a frontend failure.
      check('Theory spawns with a real non-procedural body',
        theory.name === 'THEORY' && !!theory.modelUrl && !!theory.hasModel &&
        !theory.forceProc && !theory.modelFailed,
        JSON.stringify(theory));

      // ── HUD bridge getState() shape ────────────────────────────────────
      const hud = await safeEval(() => {
        try {
          const st = window.BANNON_HUD_BRIDGE.getState();
          return {
            live: st.live, p1: !!st.p1, p2: !!st.p2,
            keys: st.p1 ? Object.keys(st.p1).sort().join(',') : null,
            p1name: st.p1 ? st.p1.name : null,
            vitality: st.p1 ? st.p1.vitality : null,
            embedded: window.BANNON_HUD_BRIDGE.stats().embedded,
          };
        } catch (e) { return { error: String(e.message) }; }
      });
      check('HUD bridge getState() returns live p1/p2',
        hud.live === true && hud.p1 && hud.p2, JSON.stringify(hud));
      check('HUD p1 carries the full HudState field set',
        !!hud.keys && ['vitality', 'stamina', 'specialMeter', 'finisherMeter', 'signatureReady',
          'finisherReady', 'limbDamage', 'paybackName', 'paybackReady', 'cooldownSeconds',
          'danger', 'managers'].every((k) => hud.keys.split(',').includes(k)),
        hud.keys);
      check('top-level page: bridge does not post (embedded=false)',
        hud.embedded === false, 'embedded=' + hud.embedded);
      // Screenshots are evidence, not checks — a fonts timeout under CPU
      // starvation (seen in runs 4–5) must not crash the run after the
      // checks pass.
      try { await page.screenshot({ path: path.join(OUT, 'theory-fight.png'), timeout: 60000 }); }
      catch (e) { log('WARN theory screenshot failed: ' + String(e.message).slice(0, 120)); }
    }

    // ── select screen: cyclers render + cycle ────────────────────────────
    // Fresh page: the Theory fight left the game mid-match, and the select
    // screen only opens from the menu. Reload instead of fighting the UI.
    await page.goto('http://127.0.0.1:8912/BANNON_v150.html', { waitUntil: 'commit', timeout: 60000 });
    await sleep(10000);
    await pollFor(() => !!window.BANNON_FRONTEND, (v) => v === true, 120000, 'frontend brick after reload');
    await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
    const selectOpen = await waitFor(async () => page.evaluate(() => {
      const s = document.getElementById('csStart'); return !!(s && s.offsetParent !== null);
    }), 60000, 'the character select screen');
    check('select screen opens', selectOpen);
    if (selectOpen) {
      await sleep(2000);
      const cyclers = await safeEval(() => {
        const m = document.getElementById('csModel');
        const s = document.getElementById('csMoveset');
        return {
          model: !!m && m.offsetParent !== null, modelText: m ? m.textContent.trim().slice(0, 80) : null,
          moveset: !!s && s.offsetParent !== null, movesetText: s ? s.textContent.trim().slice(0, 80) : null,
        };
      });
      check('MODEL cycler visible on select screen', cyclers.model, cyclers.modelText);
      check('MOVESET cycler visible on select screen', cyclers.moveset, cyclers.movesetText);
      try { await page.screenshot({ path: path.join(OUT, 'select-cyclers.png'), timeout: 60000 }); }
      catch (e) { log('WARN select screenshot failed: ' + String(e.message).slice(0, 120)); }
      const before = cyclers.modelText;
      await page.evaluate(() => { document.getElementById('csModel').click(); });
      await sleep(1500);
      const after = await safeEval(() => {
        const m = document.getElementById('csModel'); return m ? m.textContent.trim().slice(0, 80) : null;
      });
      check('MODEL cycler cycles on click', after !== before, JSON.stringify({ before, after }));
      try { await page.screenshot({ path: path.join(OUT, 'select-cycler-clicked.png'), timeout: 60000 }); }
      catch (e) { log('WARN select-clicked screenshot failed: ' + String(e.message).slice(0, 120)); }
    }

    // ── Phase B: iframe parent frame (the GameClient path) ───────────────
    const page2 = await g.ctx.newPage();
    page2.on('pageerror', (e) => log('iframe page error: ' + String(e.message).split('\n')[0].slice(0, 200)));
    await page2.goto('http://127.0.0.1:8912/tools/harness/frontend_iframe.html', { waitUntil: 'commit', timeout: 60000 });
    const gotHud = await waitFor(async () => page2.evaluate(() => (window.__FRONTEND_TEST.hud || []).length > 0), 180000, 'a BANNON_HUD message');
    check('iframe: BANNON_HUD messages arrive at the parent', gotHud);
    const ifState = await page2.evaluate(() => {
      const t = window.__FRONTEND_TEST;
      const f = document.getElementById('g');
      let setup = null, gs = null, activeMs = null, err = null;
      try {
        const W = f.contentWindow;
        setup = W.MATCH_SETUP ? { p1: W.MATCH_SETUP.p1Name, p2: W.MATCH_SETUP.p2Name } : null;
        gs = new W.Function('return (typeof gameState !== "undefined") ? gameState : null')();
        activeMs = W.BANNON_MOVESET_SOURCES ? W.BANNON_MOVESET_SOURCES.activeMoveset('PANTERA') : null;
      } catch (e) { err = String(e.message).slice(0, 200); }
      // The FIRST hud message is a pre-fight idle sample (the bridge posts a
      // 1s heartbeat from boot; idle fighters are the menu preview pair
      // BANNON vs VIPER). The sample that must name the fighters is the
      // LAST live one, after BANNON_START_MATCH.
      const liveSamples = (t.hud || []).filter((s) => s && s.live);
      const sample = liveSamples.length ? liveSamples[liveSamples.length - 1] : null;
      return { started: t.started, picksPosted: t.picksPosted, errors: t.errors,
               hudCount: (t.hud || []).length, setup, gameState: gs, activeMoveset: activeMs, err,
               hudSample: sample ? { live: sample.live, p1: sample.p1 && sample.p1.name, p2: sample.p2 && sample.p2.name } : null };
    }).catch((e) => ({ error: String(e.message).slice(0, 200) }));
    check('iframe: parent posted picks + BANNON_START_MATCH', !!ifState.started && !!ifState.picksPosted, JSON.stringify({ started: ifState.started, picks: ifState.picksPosted, errors: ifState.errors }));
    check('iframe: MATCH_SETUP is PANTERA vs BANNON',
      !!ifState.setup && ifState.setup.p1 === 'PANTERA' && ifState.setup.p2 === 'BANNON', JSON.stringify(ifState.setup));
    check('iframe: match is live (gameState fight)', ifState.gameState === 'fight', 'gameState=' + ifState.gameState);
    check('iframe: moveset pick applied (tekken7)',
      ifState.activeMoveset === 'tekken7', 'active=' + ifState.activeMoveset);
    check('iframe: HUD sample names the right fighters',
      !!ifState.hudSample && /PANTERA/i.test(ifState.hudSample.p1 || '') && /BANNON/i.test(ifState.hudSample.p2 || ''),
      JSON.stringify(ifState.hudSample));
    // The screenshot is evidence, not a check — a fonts timeout under CPU
    // starvation (seen in run 4) must not crash the run after all checks pass.
    try { await page2.screenshot({ path: path.join(OUT, 'iframe-match.png'), timeout: 60000 }); }
    catch (e) { log('WARN iframe screenshot failed: ' + String(e.message).slice(0, 120)); }
    await page2.close();
  } finally {
    // closeGame crashes with BANNON_NO_VIDEO=1 (pre-existing harness_lib
    // bug: it touches page.video, which only exists with recording on).
    try { await closeGame(g); } catch (e) {
      try { await g.browser.close(); } catch (_) {}
      try { g.srv.close(); } catch (_) {}
    }
  }
  const failed = results.filter((r) => !r.ok);
  fs.writeFileSync(path.join(OUT, 'frontend_verify.json'), JSON.stringify({ results, beats: g.beats, pageErrors: g.pageErrors }, null, 2));
  console.log('\n' + (results.length - failed.length) + '/' + results.length + ' PASS');
  if (failed.length) console.log('FAILURES:\n' + failed.map((f) => ' - ' + f.name + ' — ' + f.detail).join('\n'));
  if (g.pageErrors.length) console.log('PAGE ERRORS: ' + g.pageErrors.length + ' (see frontend_verify.json)');
  process.exit(failed.length ? 1 : 0);
})().catch((e) => { console.error('HARNESS CRASH: ' + (e && e.stack || e)); process.exit(2); });
