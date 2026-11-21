#!/usr/bin/env python3
"""Build the standalone proof harness: extracts the 5 bricks' JS, writes the
dashboard harness page + the Playwright shoot script. The harness loads ONLY
this lane's own files + stubs (no repo content, no engine HTML).
"""
import os, re

HERE = os.path.dirname(os.path.abspath(__file__))
REPO_ROOT = os.path.dirname(os.path.dirname(HERE))
if os.path.isdir(os.path.join(REPO_ROOT, "assets")) and os.path.isdir(os.path.join(REPO_ROOT, "tools/bricks-2k26")):
    # Repo layout: this script lives in tools/2k26-everything-sweep/.
    BRICKDIR = os.path.join(REPO_ROOT, "tools/bricks-2k26")
    PROOF = os.path.join(HERE, "proof")
else:
    # Lane workdir layout.
    SWEEP = os.path.expanduser("~/workspace/bannon-2k26-everything/sweep")
    BRICKDIR = os.path.join(SWEEP, "payload/tools/bricks-2k26")
    PROOF = os.path.join(SWEEP, "proof")
JSDIR = os.path.join(PROOF, "js")
os.makedirs(JSDIR, exist_ok=True)

BRICKS = ["BANNON_2K26_ENTRANCE.html", "BANNON_2K26_CHAMPIONSHIPS.html",
          "BANNON_2K26_MATCHTYPES.html", "BANNON_2K26_CREATION_EXT.html",
          "BANNON_2K26_MODES.html"]
for b in BRICKS:
    html = open(os.path.join(BRICKDIR, b)).read()
    js = re.search(r"<script>(.*)</script>", html, re.S).group(1)
    open(os.path.join(JSDIR, b.replace(".html", ".js")), "w").write(js)
    print("  js:", b)

HARNESS = """<!DOCTYPE html>
<html><head><meta charset="utf-8"><title>2K26 Everything Sweep — Harness Proof</title>
<style>
body{background:#0d0d12;color:#eee;font-family:system-ui,sans-serif;margin:0;padding:24px}
h1{color:#ffd700;margin:0 0 4px} .sub{color:#aaa;margin:0 0 18px;font-size:14px}
.banner{background:#3a2f00;border:1px solid #c9a227;color:#ffe27a;padding:10px 14px;border-radius:8px;margin-bottom:18px;font-size:13px}
.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(300px,1fr));gap:14px}
.card{background:#181820;border:1px solid #333;border-radius:10px;padding:16px}
.card h2{margin:0 0 8px;color:#ffd700;font-size:18px}
.card p{margin:4px 0;color:#bbb;font-size:14px}
.card b{color:#fff}
button{margin-top:10px;padding:10px 16px;background:#c9a227;color:#000;border:0;border-radius:8px;font-weight:700;cursor:pointer}
.log{background:#111;padding:12px;border-radius:8px;font-family:monospace;font-size:12px;white-space:pre-wrap;color:#9f9;margin-top:18px}
</style></head><body>
<h1>2K26 EVERYTHING SWEEP — wired pieces</h1>
<p class="sub">Harness proof (standalone page, stubbed engine surfaces) — NOT in-game. In-game proof waits on the flag clearing + the bricks being appended to BANNON_v150.html.</p>
<div class="banner">HARNESS — NOT IN-GAME. The five bricks below run here against stubs with the engine's real method names (BANNON_ENTRANCE.play, BANNON_TRON.set, BANNON_JUKEBOX.playEntrance, BANNON_UNIVERSE.applyResult, BANNON_RULES.MATCH_TYPES). Counts are the real 2K26 data.</div>
<div class="grid">
<div class="card"><h2>Entrance — Create-An-Entrance</h2>
<p><b id="e-motions">–</b> CaeAdvanced motions · <b id="e-titan">–</b> titantrons · <b id="e-chase">–</b> light chases</p>
<p>Bianca Belair motion 6291: <b id="e-bianca">–</b></p>
<p>Demo: CM Punk assigned motion 6291; play() drives tron + jukebox.</p>
<button id="btn-entrance">Open entrance editor</button></div>
<div class="card"><h2>Championships — Create-A-Championship</h2>
<p><b id="c-belts">–</b> belts · <b id="c-geo">–</b> with geometry · <b id="c-logos">–</b> plate-logo groups</p>
<p>Champion of belt 100: <b id="c-champ">–</b></p>
<button id="btn-champ">Open championship editor</button></div>
<div class="card"><h2>Match Types + Rules</h2>
<p><b id="m-types">–</b> match types · <b id="m-wins">–</b> win conditions · <b id="m-rules">–</b> rule settings · <b id="m-mini">–</b> minigames</p>
<p>BANNON_RULES.MATCH_TYPES extended to <b id="m-ext">–</b> entries.</p>
<button id="btn-match">Open match creator</button></div>
<div class="card"><h2>Creation Suite Extended</h2>
<p><b id="x-sys">–</b> CAS-adjacent systems · <b id="x-ed">–</b> other editors · <b id="x-slots">–</b> CAW slots · <b id="x-img">–</b> image slots</p>
<p>Missing Bannon morph sliders: <b id="x-sliders">–</b></p>
<button id="btn-creation">Open creation hub</button></div>
<div class="card"><h2>Modes</h2>
<p><b id="o-uni">–</b> Universe actions · <b id="o-gm">–</b> MyGM tables · <b id="o-mr">–</b> MyRISE files · <b id="o-sh">–</b> Showcase files</p>
<p>Island: <b id="o-or">–</b> worlds · <b id="o-q">–</b> quests · <b id="o-dr">–</b> drills</p>
<button id="btn-modes">Open modes hub</button></div>
</div>
<div class="log" id="log"></div>
<script>
/* Stubbed engine surfaces — real method names from BANNON_v150.html. */
window.BANNON_ENTRANCE = { play: function(f){ log('ENTRANCE.play(' + (f.slug||f) + ')'); },
  victory: function(){}, runTimeline: function(){} };
window.BANNON_TRON = { set: function(l){ log('TRON.set(' + l + ')'); },
  entrance: function(f, o){ log('TRON.entrance motion=' + o.motionId + ' ' + o.seconds + 's'); },
  bind: function(){}, draw: function(){} };
window.BANNON_JUKEBOX = { playEntrance: function(f){ log('JUKEBOX.playEntrance(' + (f.slug||f) + ')'); },
  entranceFor: function(){ return null; }, cfg:{}, openManager:function(){},
  playVictory:function(){}, setMatchMusic:function(){}, setVolume:function(){} };
window.BANNON_ENTRANCE_EDITOR = { get: function(){ return null; }, open: function(){} };
window.BANNON_UNIVERSE = { applyResult: function(r){ log('UNIVERSE.applyResult belt=' + r.beltId + ' winner=' + r.winner); },
  rivalry: function(a,b,o){ log('UNIVERSE.rivalry ' + a + ' vs ' + b + ' via ' + o.via); },
  get: function(){ return {}; }, advanceWeek: function(){} };
window.BANNON_RULES = { MATCH_TYPES: [], accrue:function(){}, checkRopeBreak:function(){}, triggerRunIn:function(){} };
window.BANNON_CAREER = { PARTS:{}, ageWeek:function(){}, injure:function(){} };
window.BANNON_GODWITHIN = {}; window.BANNON_CARDS = {};
window.BANNON_UI = { showToast: function(m){ log('TOAST: ' + m); } };
function log(m){ document.getElementById('log').textContent += m + '\\n'; }
</script>
<script src="js/BANNON_2K26_ENTRANCE.js"></script>
<script src="js/BANNON_2K26_CHAMPIONSHIPS.js"></script>
<script src="js/BANNON_2K26_MATCHTYPES.js"></script>
<script src="js/BANNON_2K26_CREATION_EXT.js"></script>
<script src="js/BANNON_2K26_MODES.js"></script>
<script>
(function(){
  var E = window.BANNON_2K26_ENTRANCE, C = window.BANNON_2K26_CHAMPIONSHIPS,
      M = window.BANNON_2K26_MATCHTYPES, X = window.BANNON_2K26_CREATION_EXT,
      O = window.BANNON_2K26_MODES;
  var es = E.status(), cs = C.status(), ms = M.status(), xs = X.status(), os = O.status();
  document.getElementById('e-motions').textContent = es.motions;
  document.getElementById('e-titan').textContent = es.titantrons;
  document.getElementById('e-chase').textContent = es.chaseCount;
  var bianca = E.getMotion(6291);
  document.getElementById('e-bianca').textContent = bianca.seconds + 's, ' + bianca.body;
  document.getElementById('c-belts').textContent = cs.belts;
  document.getElementById('c-geo').textContent = cs.withGeometry;
  document.getElementById('c-logos').textContent = cs.logoGroups;
  C.setChampion(100, 'cody_rhodes');
  document.getElementById('c-champ').textContent = C.champion(100);
  document.getElementById('m-types').textContent = ms.types;
  document.getElementById('m-wins').textContent = ms.winConditions;
  document.getElementById('m-rules').textContent = ms.ruleSettings;
  document.getElementById('m-mini').textContent = ms.minigames;
  document.getElementById('m-ext').textContent = window.BANNON_RULES.MATCH_TYPES.length;
  document.getElementById('x-sys').textContent = xs.systems;
  document.getElementById('x-ed').textContent = xs.editors;
  document.getElementById('x-slots').textContent = xs.limits.caw_save_slots;
  document.getElementById('x-img').textContent = xs.limits.create_image_slots;
  document.getElementById('x-sliders').textContent = xs.missingSliders.join(', ');
  document.getElementById('o-uni').textContent = os.universeActions;
  document.getElementById('o-gm').textContent = os.mygmTables;
  document.getElementById('o-mr').textContent = os.myriseFiles;
  document.getElementById('o-sh').textContent = os.showcaseFiles;
  document.getElementById('o-or').textContent = os.orionWorlds;
  document.getElementById('o-q').textContent = os.orionQuests;
  document.getElementById('o-dr').textContent = os.drills;
  // Demo wiring: assign + play + title change + universe beat.
  E.assign({ slug: 'cm_punk', charId2k26: 312 }, 6291);
  window.BANNON_ENTRANCE.play({ slug: 'cm_punk', charId2k26: 312 });
  window.BANNON_UNIVERSE.applyResult({ beltId: 100, winner: 'cm_punk' });
  O.startUniverseAction('UNI_Action_0002_Ambush', 'CM Punk', 'Cody Rhodes');
  log('champion belt 100 now: ' + C.champion(100));
  log('MATCH_TYPES: ' + window.BANNON_RULES.MATCH_TYPES.map(function(t){ return t.id; }).slice(0, 8).join(', ') + ' ...');
  document.getElementById('btn-entrance').addEventListener('click', function(){ E.openEditor({ slug: 'cm_punk', charId2k26: 312 }); });
  document.getElementById('btn-champ').addEventListener('click', function(){ C.openEditor(100); });
  document.getElementById('btn-match').addEventListener('click', function(){ M.openCreator({}); });
  document.getElementById('btn-creation').addEventListener('click', function(){ X.openHub(); });
  document.getElementById('btn-modes').addEventListener('click', function(){ O.openHub(); });
  window.__HARNESS_READY = true;
})();
</script>
</body></html>
"""
open(os.path.join(PROOF, "harness.html"), "w").write(HARNESS)
print("  harness.html")

SHOOT = """// Screenshot the harness: dashboard + each brick's editor panel.
// Playwright from ~/workspace/.pw-tmp/node_modules/playwright (chromium-1255).
const { chromium } = require('/home/hatch/workspace/.pw-tmp/node_modules/playwright');
const path = require('path');
(async () => {
  const browser = await chromium.launch({ executablePath: '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome' });
  const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });
  const file = 'file://' + path.join(__dirname, 'harness.html');
  page.on('pageerror', e => console.log('PAGEERROR:', e.message));
  page.on('console', m => { if (m.type() === 'error') console.log('CONSOLE-ERROR:', m.text()); });
  await page.goto(file);
  await page.waitForFunction(() => window.__HARNESS_READY === true, null, { timeout: 15000 });
  await page.waitForTimeout(500);
  await page.screenshot({ path: path.join(__dirname, 'shot-dashboard.png') });
  console.log('shot dashboard');
  const shots = [
    ['btn-entrance', 'shot-entrance-editor.png'],
    ['btn-champ', 'shot-championship-editor.png'],
    ['btn-match', 'shot-match-creator.png'],
    ['btn-creation', 'shot-creation-hub.png'],
    ['btn-modes', 'shot-modes-hub.png'],
  ];
  for (const [btn, out] of shots) {
    await page.click('#' + btn);
    await page.waitForTimeout(600);
    await page.screenshot({ path: path.join(__dirname, out) });
    console.log('shot', out);
    // close the panel: press Escape won't work; click its Close button if present
    const closeBtn = await page.$('button#k26e-close, button#k26c-close, button#k26mt-close, button#k26ce-close, button#k26mo-close');
    if (closeBtn) await closeBtn.click();
    await page.waitForTimeout(300);
  }
  // phone viewport dashboard
  await page.setViewportSize({ width: 390, height: 844 });
  await page.waitForTimeout(400);
  await page.screenshot({ path: path.join(__dirname, 'shot-dashboard-phone.png') });
  console.log('shot phone');
  await browser.close();
  console.log('DONE');
})().catch(e => { console.error('SHOOT FAILED:', e); process.exit(1); });
"""
open(os.path.join(PROOF, "shoot.cjs"), "w").write(SHOOT)
print("  shoot.cjs")
