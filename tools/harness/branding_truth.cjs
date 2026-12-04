#!/usr/bin/env node
/* branding_truth.cjs — truth harness for BANNON_BRANDING.
   The executable proof that no commercial mark survives on a branded
   surface: it loads the 2K + assembly + branding bricks in one vm,
   runs every canvas generator for every show (with and without the
   hero art loaded), checks the drawn text carries no banned mark,
   verifies the hero images exist and are sized right, cross-checks
   every branded surface mesh against the real arena GLBs, and checks
   the engine files carry the branding brick byte-identical and in
   the right order.
   Run: node tools/harness/branding_truth.cjs [--root <dir>]
        [--arena-dir <dir>]
   Defaults: root = the repo root (two levels up from this file),
   arena dir = <root>/assets/reference/wwe2k26/glb/arena. */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

let pass = 0, fail = 0, skipped = 0;
const fails = [];
function ok(cond, name, extra){
  if (cond){ pass++; }
  else { fail++; fails.push(name + (extra !== undefined ? ' — ' + extra : '')); console.log('FAIL ' + name + (extra !== undefined ? ' — ' + extra : '')); }
}
function skip(name){ skipped++; console.log('SKIP ' + name); }

/* ── args ── */
const args = process.argv.slice(2);
function argVal(name, def){
  const i = args.indexOf(name);
  return (i >= 0 && args[i + 1]) ? args[i + 1] : def;
}
const ROOT = path.resolve(argVal('--root', path.join(__dirname, '..', '..')));
const ARENA_DIR = path.resolve(argVal('--arena-dir', path.join(ROOT, 'assets', 'reference', 'wwe2k26', 'glb', 'arena')));
const BRANDING_DIR = path.join(ROOT, 'assets', 'branding');
const RING2K = path.join(ROOT, 'tools', 'ring', 'BANNON_RING_2K.html');
const ASSEMBLY = path.join(ROOT, 'tools', 'ring', 'BANNON_RING_ASSEMBLY.html');
const BRANDING = path.join(ROOT, 'tools', 'branding', 'BANNON_BRANDING.html');
const BOOK_SHOWS_JSON = path.join(ROOT, 'data', 'bannon_book_shows.json');
const ENG_A = path.join(ROOT, 'BANNON_v150.html');
const ENG_B = path.join(ROOT, 'BANNON_v150.src.html');

/* ── the recording canvas: a 2D context stub that records every
      draw call, so the harness can run the REAL generators and
      inspect what they draw (text, hero images) without pixels ── */
function recordingContext(){
  const calls = { fillText: [], drawImage: [], fillRect: 0 };
  const grad = { addColorStop: function(){} };
  return {
    fillStyle: '', strokeStyle: '', font: '', textAlign: '', textBaseline: '',
    globalAlpha: 1, lineWidth: 1,
    fillRect: function(){ calls.fillRect++; },
    fillText: function(t){ calls.fillText.push(String(t)); },
    strokeText: function(){},   /* outlinedText strokes the same string fillText records */
    measureText: function(t){ return { width: String(t).length * 10 }; },
    drawImage: function(img){ calls.drawImage.push((img && img.__key) || 'img'); },
    createLinearGradient: function(){ return grad; },
    createRadialGradient: function(){ return grad; },
    save: function(){}, restore: function(){},
    beginPath: function(){}, moveTo: function(){}, lineTo: function(){},
    closePath: function(){}, fill: function(){}, stroke: function(){},
    arc: function(){},
    _calls: calls
  };
}
function recordingCanvas(w, h){
  const c = { width: w || 0, height: h || 0, _ctx: null,
    getContext: function(){ if (!c._ctx) c._ctx = recordingContext(); return c._ctx; } };
  return c;
}
const FAKE_ART = { __key: 'art', width: 1024, height: 341 };
const FAKE_EMBLEM = { __key: 'emblem', width: 512, height: 512 };

/* ── load all three bricks in one vm (2K, assembly, branding — the
      same order as the engine files) ── */
function loadBricks(){
  const store = {};
  const sandbox = {
    window: {},
    console: console,
    setInterval: function(){ return 0; },   /* no timers in the harness */
    clearInterval: function(){},
    document: { createElement: function(tag){
                  if (tag === 'canvas') return recordingCanvas();
                  return { style: {}, setAttribute: function(){}, appendChild: function(){} };
                },
                getElementById: function(){ return null; } },
    localStorage: {
      getItem: function(k){ return (k in store) ? store[k] : null; },
      setItem: function(k, v){ store[k] = String(v); },
      removeItem: function(k){ delete store[k]; }
    }
  };
  sandbox.window.localStorage = sandbox.localStorage;
  sandbox.window.console = console;
  vm.createContext(sandbox);
  for (const f of [RING2K, ASSEMBLY, BRANDING]){
    const html = fs.readFileSync(f, 'utf8');
    const m = html.match(/<script>([\s\S]*)<\/script>/);
    if (!m) throw new Error('no <script> in ' + f);
    vm.runInContext(m[1], sandbox, { filename: f });
  }
  return sandbox;
}
let SB = null, ASM = null, R2 = null, BR = null;
try {
  SB = loadBricks();
  ASM = SB.window.BANNON_RING_ASSEMBLY;
  R2 = SB.window.BANNON_RING_2K;
  BR = SB.window.BANNON_BRANDING;
  ok(!!ASM, 'assembly brick loads and exposes BANNON_RING_ASSEMBLY');
  ok(!!R2, '2K brick loads and exposes BANNON_RING_2K');
  ok(!!BR, 'branding brick loads and exposes BANNON_BRANDING');
} catch (e){
  ok(false, 'bricks load in the harness vm', String(e && e.stack || e));
  console.log('\nbranding_truth: ' + pass + ' passed, ' + fail + ' failed');
  process.exit(1);
}

/* ── 0. The branding API is complete ── */
ok(typeof BR.apply === 'function', 'BANNON_BRANDING.apply exists');
ok(typeof BR.restore === 'function', 'BANNON_BRANDING.restore exists');
ok(typeof BR.resolveContext === 'function', 'BANNON_BRANDING.resolveContext exists');
ok(typeof BR.heroForContext === 'function', 'BANNON_BRANDING.heroForContext exists');
ok(typeof BR.status === 'function', 'BANNON_BRANDING.status exists');
ok(typeof BR._injectHero === 'function', 'BANNON_BRANDING._injectHero exists (headless seam)');
const GEN = BR.generators;
['drawHeroApron', 'drawHeroScreen', 'drawHeroStrip', 'drawPostStrip',
 'drawPostWrap', 'drawTableArt', 'drawCoverFit', 'drawContain',
 'fitFont', 'shade', 'outlinedText', 'makeCanvas'].forEach(function(g){
  ok(GEN && typeof GEN[g] === 'function', 'generator exposed: ' + g);
});
ok(BR.HERO_FILES && Object.keys(BR.HERO_FILES).length === 12,
  '12 hero images in HERO_FILES', 'got ' + Object.keys(BR.HERO_FILES || {}).length);
ok(BR.SURFACES && BR.SURFACES.length === 7,
  '7 branded surfaces in SURFACES', 'got ' + (BR.SURFACES || []).length);
const SURFACE_NAMES = ['apron-fabric', 'apron-led', 'titantron', 'barricade-strip',
  'post-led-strip', 'post-classic', 'announce-table'];
SURFACE_NAMES.forEach(function(s){
  ok(BR.SURFACES.some(function(x){ return x.surface === s; }), 'surface listed: ' + s);
});
ok(BR.REPLACED_MARKS && BR.REPLACED_MARKS.length === 3,
  '3 replaced commercial marks in REPLACED_MARKS', 'got ' + (BR.REPLACED_MARKS || []).length);
ok(BR.TABLE && typeof BR.TABLE.x === 'number' && typeof BR.TABLE.z === 'number',
  'TABLE placement constants exist');

/* ── 1. Hero images: present, valid PNGs, sized for their surfaces ── */
const EXPECTED_PNG = {
  emblem_awe: [512, 512], emblem_jpcw: [512, 512], emblem_nwc: [512, 512],
  show_bannon_nwc: [1024, 341], show_bannon_slaughterhouse: [1024, 512],
  show_bannon_jpcw: [1024, 341], show_bannon_level99: [1024, 341],
  show_bannon_core: [1024, 341], show_bannon_iron: [1024, 341],
  show_bannon_vogue: [1024, 341],
  keyart_bannon_arena: [1024, 576], keyart_bannon_champion: [1024, 576]
};
function pngSize(file){
  const b = fs.readFileSync(file);
  if (b.length < 24) return null;
  if (b[0] !== 0x89 || b[1] !== 0x50 || b[2] !== 0x4e || b[3] !== 0x47) return null;
  return { w: b.readUInt32BE(16), h: b.readUInt32BE(20), bytes: b.length };
}
let heroTotal = 0;
Object.keys(BR.HERO_FILES).forEach(function(key){
  const f = path.join(BRANDING_DIR, BR.HERO_FILES[key]);
  ok(fs.existsSync(f), 'hero image exists: ' + BR.HERO_FILES[key]);
  if (!fs.existsSync(f)) return;
  const s = pngSize(f);
  ok(!!s, 'hero image is a valid PNG: ' + BR.HERO_FILES[key]);
  if (!s) return;
  const exp = EXPECTED_PNG[key];
  ok(exp && s.w === exp[0] && s.h === exp[1],
    'hero image is sized for its surface: ' + BR.HERO_FILES[key] + ' ' + exp[0] + 'x' + exp[1],
    'got ' + s.w + 'x' + s.h);
  ok(s.bytes <= 1024 * 1024, 'hero image is under the 1 MB cap: ' + BR.HERO_FILES[key],
    Math.round(s.bytes / 1024) + ' KB');
  heroTotal += s.bytes;
});
ok(heroTotal <= 8 * 1024 * 1024, 'all hero images together are under 8 MB',
  Math.round(heroTotal / 1024) + ' KB');

/* ── 2. Every branded surface mesh exists in the real arena GLBs ── */
function glbMeshNames(file){
  const buf = fs.readFileSync(file);
  const jsonLen = buf.readUInt32LE(12);
  const json = JSON.parse(buf.toString('utf8', 20, 20 + jsonLen));
  return (json.meshes || []).map(function(m){ return m.name; });
}
const MESH_IN_GLB = [
  ['M_apron_01', 'apron01.glb'], ['M_apron_01', 'apron01_sd2024.glb'],
  ['_movie_810', 'led_apron.glb'], ['_movie_811', 'led_apron.glb'],
  ['_movie_823_Titan', 'titantron.glb'],
  ['_movie_842_Barricade', 'barricade_full_a.glb'],
  ['_movie_842_Barricade', 'barricade_full_b.glb'],
  ['_movie_817', 'led_corner_post.glb'], ['_movie_818', 'led_corner_post.glb'],
  ['_ar_post', 'corner_post.glb'],
  ['_tb_cover', 'turnbuckle_cover.glb']
];
MESH_IN_GLB.forEach(function(pair){
  const mesh = pair[0], glb = pair[1];
  const f = path.join(ARENA_DIR, glb);
  if (!fs.existsSync(f)){ skip(glb + ' missing — mesh check skipped for ' + mesh); return; }
  let names = null;
  try { names = glbMeshNames(f); } catch (e){ ok(false, glb + ' parses', String(e)); return; }
  ok(names.indexOf(mesh) !== -1, 'mesh ' + mesh + ' exists in ' + glb);
});
/* the announce table is BUILT, not in a GLB — its placement is checked in §7 */

/* ── 3. Every generator runs for every show, with and without heroes ──
   The core proof: under EACH of the 7 shows, EVERY branded surface
   gets Bannon art drawn for it — and while the heroes are still
   loading, the same generators still brand (text + colour only). */
const DENY = ['WWE', '205 LIVE', '205 Live', 'SMACKDOWN', 'SmackDown',
  'SNICKERS', 'Snickers', 'MINUTE MAID', 'Minute Maid',
  'WRESTLEMANIA', 'WrestleMania', 'MONDAY NIGHT RAW', 'Monday Night Raw',
  'NXT', '2K'];
function textHasDeny(text){
  for (let i = 0; i < DENY.length; i++){
    if (String(text).indexOf(DENY[i]) !== -1) return DENY[i];
  }
  return null;
}
const SHOWS = ASM.SHOWS;
ok(Array.isArray(SHOWS) && SHOWS.length === 7, '7 weekly shows in the assembly table', 'got ' + SHOWS.length);
let allDrawnText = [];
SHOWS.forEach(function(s){
  ASM.setShow(s.id);
  const ctx = ASM.resolveContext();
  ok(ctx.kind === 'show' && ctx.showId === s.id,
    'show ' + s.id + ' resolves to its own context', 'got ' + ctx.kind + '/' + ctx.showId);
  const heroFull = { art: FAKE_ART, emblem: FAKE_EMBLEM };
  const heroNone = { art: null, emblem: null };
  /* with heroes: art + emblem are drawn on the art surfaces */
  const runs = [
    ['drawHeroApron', [recordingCanvas(2048, 384), ctx, heroFull], true],
    ['drawHeroApron', [recordingCanvas(2048, 384), ctx, heroFull, [105, 368]], true],
    ['drawHeroScreen', [recordingCanvas(1024, 512), ctx, heroFull], true],
    ['drawHeroStrip', [recordingCanvas(1024, 128), ctx, heroFull], true],
    ['drawPostStrip', [recordingCanvas(128, 256), ctx], false],
    ['drawPostWrap', [recordingCanvas(512, 512), ctx], false],
    ['drawTableArt', [recordingCanvas(1024, 300), ctx, heroFull], true]
  ];
  runs.forEach(function(run){
    const name = run[0], argsArr = run[1], wantsArt = run[2];
    let err = null;
    try { GEN[name].apply(null, argsArr); } catch (e){ err = e; }
    ok(!err, name + ' runs for ' + s.id + ' (heroes loaded)', err && String(err));
    if (err) return;
    const calls = argsArr[0].getContext('2d')._calls;
    calls.fillText.forEach(function(t){ allDrawnText.push(t); });
    if (wantsArt){
      ok(calls.drawImage.length > 0,
        name + ' draws hero art for ' + s.id, 'drawImage calls: ' + calls.drawImage.length);
    }
    ok(calls.fillRect > 0, name + ' paints its canvas for ' + s.id);
  });
  /* without heroes (still loading): no throw, no drawImage, text still drawn */
  const runsNone = [
    ['drawHeroApron', [recordingCanvas(2048, 384), ctx, heroNone]],
    ['drawHeroScreen', [recordingCanvas(1024, 512), ctx, heroNone]],
    ['drawHeroStrip', [recordingCanvas(1024, 128), ctx, heroNone]],
    ['drawTableArt', [recordingCanvas(1024, 300), ctx, heroNone]]
  ];
  runsNone.forEach(function(run){
    const name = run[0], argsArr = run[1];
    let err = null;
    try { GEN[name].apply(null, argsArr); } catch (e){ err = e; }
    ok(!err, name + ' runs for ' + s.id + ' (heroes still loading)', err && String(err));
    if (err) return;
    const calls = argsArr[0].getContext('2d')._calls;
    ok(calls.drawImage.length === 0,
      name + ' draws no hero art before it loads (' + s.id + ')');
    ok(calls.fillText.length > 0,
      name + ' still draws its text before heroes load (' + s.id + ')');
    calls.fillText.forEach(function(t){ allDrawnText.push(t); });
  });
});
/* the show name + slogan are actually drawn (not just the wordmark) */
SHOWS.forEach(function(s){
  ok(allDrawnText.indexOf(s.name) !== -1, 'the show name is drawn: ' + s.name);
  if (s.slogan) ok(allDrawnText.indexOf(s.slogan) !== -1, 'the slogan is drawn: ' + s.slogan);
});
ok(allDrawnText.indexOf('B A N N O N') !== -1, 'the BANNON wordmark is drawn');
ASM.setShow('auto');

/* heroForContext: the right art + emblem per context (heroes injected) */
Object.keys(BR.HERO_FILES).forEach(function(k){
  ok(BR._injectHero(k, { __key: k, width: 512, height: 512 }) === true,
    '_injectHero accepts ' + k);
});
ok(BR._injectHero('no_such_hero', {}) === false, '_injectHero rejects an unknown key');
SHOWS.forEach(function(s){
  ASM.setShow(s.id);
  const ctx = ASM.resolveContext();
  const h = BR.heroForContext(ctx);
  ok(!!h.art, 'show ' + s.id + ' resolves its show art');
  if (h.art) ok(h.art.__key === 'show_' + s.id, 'show ' + s.id + ' resolves the RIGHT show art', 'got ' + h.art.__key);
  const wantEmblem = (s.brand === 'NWC' || s.brand === 'JPCW');
  ok(wantEmblem ? !!h.emblem : !h.emblem,
    'show ' + s.id + (wantEmblem ? ' resolves its promotion emblem' : ' has no emblem (no promotion emblem exists for ' + s.brand + ')'));
});
ASM.setShow('auto');
ASM.setPromotion('AWE_2K');
(function(){
  const ctx = ASM.resolveContext();
  const h = BR.heroForContext(ctx);
  ok(ctx.kind === 'promotion', 'AWE promotion context resolves');
  ok(!!h.art && h.art.__key === 'keyart_bannon_champion', 'promotion context uses the champion key art');
  ok(!!h.emblem && h.emblem.__key === 'emblem_awe', 'AWE promotion resolves the eagle emblem');
})();
ASM.setPromotion(null);
SB.window.ARENA_PRESET = undefined;
(function(){
  const ctx = ASM.resolveContext();
  const h = BR.heroForContext(ctx);
  ok(ctx.kind === 'default', 'no show, no arena -> BANNON default context');
  ok(!!h.art && h.art.__key === 'keyart_bannon_arena', 'default context uses the arena key art');
  ok(!h.emblem, 'default context has no emblem');
})();
ok(BR.status().heroes.loaded === 12, 'status() reports all 12 heroes loaded after injection');

/* ── 4. No banned mark in anything drawn or in the show data ── */
let brandingText = '';
SHOWS.forEach(function(s){ brandingText += '\n' + s.name + '\n' + s.slogan + '\n' + s.brand; });
DENY.forEach(function(d){
  ok(brandingText.indexOf(d) === -1, 'no banned mark in show branding: ' + d);
});
const drawnBad = [];
allDrawnText.forEach(function(t){
  const d = textHasDeny(t);
  if (d) drawnBad.push(t + ' (contains ' + d + ')');
});
ok(drawnBad.length === 0, 'no banned mark in any text the generators draw',
  drawnBad.slice(0, 3).join('; '));
ok(allDrawnText.length > 50, 'the generators drew a meaningful amount of text',
  'drew ' + allDrawnText.length + ' strings');

/* ── 5. Every replaced mark's mesh is covered by a branded surface ── */
const asmSrc = fs.readFileSync(ASSEMBLY, 'utf8');
BR.REPLACED_MARKS.forEach(function(m){
  if (m.surface.indexOf('assembly brick') !== -1){
    /* the turnbuckle cover: the assembly brick owns the replacement */
    ok(asmSrc.indexOf("n === '_tb_cover'") !== -1,
      'the assembly brick still targets _tb_cover (WWE cover logo replacement)');
    ok(asmSrc.indexOf('coverMat') !== -1,
      'the assembly brick still swaps cover art onto _tb_cover');
  } else {
    const surf = BR.SURFACES.find(function(x){ return x.surface === m.surface; });
    ok(!!surf, 'replaced mark "' + m.mark + '" maps to a known surface: ' + m.surface);
    if (surf) ok(surf.meshes.indexOf(m.mesh) !== -1,
      'replaced mark "' + m.mark + '" mesh ' + m.mesh + ' is in surface ' + m.surface);
  }
});

/* ── 6. Engine files: the branding brick, byte-identical, right order ── */
(function(){
  if (!fs.existsSync(ENG_A) || !fs.existsSync(ENG_B)){
    skip('engine files not present at this root — brick-region checks skipped');
    return;
  }
  const a = fs.readFileSync(ENG_A, 'utf8');
  const b = fs.readFileSync(ENG_B, 'utf8');
  function region(text, marker){
    const mi = text.indexOf(marker);
    if (mi === -1) return null;
    const i = text.lastIndexOf('<!--', mi);
    if (i === -1) return null;
    const j = text.indexOf('</script>', mi);
    if (j === -1) return null;
    return text.slice(i, j + '</script>'.length);
  }
  const mBr = 'BANNON_BRANDING — Bannon-universe artwork on every arena surface';
  const mAsm = 'BANNON_RING_ASSEMBLY — the ring, assembled the way WWE 2K26';
  const rba = region(a, mBr), rbb = region(b, mBr);
  ok(!!rba && !!rbb, 'branding brick region present in both engine files');
  if (rba && rbb) ok(rba === rbb, 'branding brick region is byte-identical between the engine files');
  if (rba) ok(a.indexOf(mAsm) < a.indexOf(mBr), 'branding brick loads AFTER the assembly brick (BANNON_v150.html)');
  if (rbb) ok(b.indexOf(mAsm) < b.indexOf(mBr), 'branding brick loads AFTER the assembly brick (BANNON_v150.src.html)');
  const fBr = fs.readFileSync(BRANDING, 'utf8');
  const fRegion = fBr.slice(fBr.indexOf('<!--'), fBr.indexOf('</script>') + '</script>'.length);
  if (rba) ok(rba === fRegion, 'engine branding region matches tools/branding/BANNON_BRANDING.html');
})();

/* ── 7. The announce table: derived placement, built + removed ── */
(function(){
  const T = BR.TABLE;
  ok(T.z > 8.802, 'table sits OUTSIDE the barricade line (front z 8.802)', 'z=' + T.z);
  ok(T.z + T.d / 2 < 10.3, 'table clears the hard camera (z ~10.3)', 'back edge z=' + (T.z + T.d / 2));
  ok(Math.abs(T.x) >= 2.5, 'table is off the ring-centre sightline', 'x=' + T.x);
  ok(T.w > 0 && T.h > 0 && T.d > 0, 'table has positive dimensions');
  const src = fs.readFileSync(BRANDING, 'utf8');
  ok(/function buildTable\(\)/.test(src), 'buildTable exists in the branding brick');
  ['BANNON_ANNOUNCE_TABLE', 'BANNON_TABLE_TOP', 'BANNON_TABLE_SKIRT_FRONT',
   'BANNON_TABLE_SKIRT_BACK', 'BANNON_TABLE_END_L', 'BANNON_TABLE_END_R'
  ].forEach(function(n){
    ok(src.indexOf("'" + n + "'") !== -1, 'table part named in the brick: ' + n);
  });
  ok(/function restore\(kit\)\{[\s\S]*?removeTable\(\)/.test(src),
    'restore() removes the announce table (none = pure 2K arena)');
  ok(/counts\.table = ensureTable\(kit, tableMat\)/.test(src),
    'apply() builds/skins the announce table under a branded show');
  ok(/rebuildRingPhysics\(\)/.test(src), 'table presence changes re-run BPHYS.rebuildRing');
})();

/* ── 8. Context resolution matches the assembly brick exactly ── */
(function(){
  SB.window.ARENA_PRESET = undefined;
  ASM.setShow('auto'); ASM.setPromotion(null);
  let a = ASM.resolveContext(), b = BR.resolveContext();
  ok(a.kind === b.kind && b.kind === 'default', 'default context matches the assembly brick');
  SB.window.ARENA_PRESET = 'NWC_2K';
  a = ASM.resolveContext(); b = BR.resolveContext();
  ok(a.kind === b.kind && a.showId === b.showId && b.showId === 'bannon_nwc',
    'NWC_2K arena -> MONDAY NIGHT NWC in both bricks');
  ok(a.color1 === b.color1 && a.color2 === b.color2, 'NWC colours match between bricks');
  ASM.setShow('bannon_jpcw');
  a = ASM.resolveContext(); b = BR.resolveContext();
  ok(a.showId === b.showId && b.showId === 'bannon_jpcw', 'explicit show matches between bricks');
  ASM.setShow('auto');
  ASM.setPromotion('AWE_2K');
  a = ASM.resolveContext(); b = BR.resolveContext();
  ok(a.kind === b.kind && a.promoKey === b.promoKey && b.promoKey === 'AWE_2K',
    'explicit promotion matches between bricks');
  ASM.setPromotion(null);
  ASM.setShow('none');
  a = ASM.resolveContext(); b = BR.resolveContext();
  ok(a.kind === b.kind && b.kind === 'none', 'setShow(none) -> none in both bricks');
  ASM.setShow('auto');
  SB.window.ARENA_PRESET = undefined;
})();

/* ── 9. The book-shows JSON matches the assembly table (when present) ── */
(function(){
  if (!fs.existsSync(BOOK_SHOWS_JSON)){ skip('data/bannon_book_shows.json not present — JSON check skipped'); return; }
  let data = null;
  try { data = JSON.parse(fs.readFileSync(BOOK_SHOWS_JSON, 'utf8')); }
  catch (e){ ok(false, 'data/bannon_book_shows.json parses', String(e)); return; }
  ok(Array.isArray(data.shows) && data.shows.length === 7, 'book-shows JSON has 7 shows');
  (data.shows || []).forEach(function(s){
    const live = SHOWS.find(function(x){ return x.id === s.id; });
    ok(!!live, 'JSON show ' + s.id + ' exists in the assembly table');
    if (!live) return;
    ok(live.name === s.name && live.brand === s.brand && live.day === s.day &&
       live.arenaKey === s.arena.arenaKey && live.slogan === s.slogan &&
       live.color1 === s.colors.color1 && live.color2 === s.colors.color2,
      'JSON show ' + s.id + ' matches the assembly table (name/brand/day/arenaKey/slogan/colours)');
  });
})();

/* ── 10. apply() assigns canvas art to every surface mesh ── */
(function(){
  const src = fs.readFileSync(BRANDING, 'utf8');
  const m = src.match(/function apply\(\)\{[\s\S]*?\n\}/);
  ok(!!m, 'apply() exists in the branding brick');
  if (!m) return;
  const body = m[0];
  const EXPECTED = [
    ["M_apron_01", "m.map = apronFabricTex"],
    ["_movie_823_Titan", "o.material = screenMat"],
    ["_movie_810", "o.material = apronScreenMat"],
    ["_movie_811", "o.material = apronScreenMat"],
    ["_movie_842_Barricade", "o.material = stripMat"],
    ["_movie_817", "o.material = postStripMat"],
    ["_movie_818", "o.material = postStripMat"],
    ["_ar_post", "m.map = postWrapTex"]
  ];
  EXPECTED.forEach(function(pair){
    ok(body.indexOf(pair[0]) !== -1, 'apply() handles mesh ' + pair[0]);
    ok(body.indexOf(pair[1]) !== -1, 'apply() assigns canvas art (' + pair[1] + ')');
  });
  /* the fabric apron uses the banded canvas, the LED screens the full one */
  ok(/drawHeroApron\(apronFabricC,\s*ctx,\s*hero,\s*band\)/.test(body),
    'the fabric apron canvas is drawn with the band');
  ok(/drawHeroApron\(apronC,\s*ctx,\s*hero\)/.test(body),
    'the LED screens keep the full apron canvas');
  /* originals are saved before every swap, under the assembly brick's keys */
  ok(body.indexOf("saveMatOrig(m, '_origMap', m.map)") !== -1,
    'map swaps save the real 2K map under _origMap first');
  ok(body.indexOf("saveMeshOrig(o, '_origMat', o.material)") !== -1,
    'material swaps save the real 2K material under _origMat first');
  /* setShow('none') restores — apply() routes 'none' to restore() */
  ok(/if \(ctx\.kind === 'none'\)\{\s*restore\(kit\)/.test(body),
    "apply() routes the 'none' context to restore()");
})();

/* ── 10b. The barricade-strip UV remap (functional test) ──
   The strip's native UVs are per-segment slices (measured from
   barricade_full_a.glb) — text drawn on them smears into horizontal
   streaks. remapStripUV box-projects them from the mesh's own
   bounds. This runs the REAL function on a fake strip mesh (side
   section + front section, top + bottom verts) and checks the
   remapped UVs. */
(function(){
  ok(typeof BR.remapStripUV === 'function', 'BANNON_BRANDING.remapStripUV is exposed');
  function fakeStripMesh(verts){
    const pos = { count: verts.length,
      getX: function(i){ return verts[i][0]; },
      getY: function(i){ return verts[i][1]; },
      getZ: function(i){ return verts[i][2]; } };
    const uvs = verts.map(function(){ return [0.5, 0.5]; });  /* garbage in */
    const uv = { count: verts.length, needsUpdate: false,
      setXY: function(i, u, v){ uvs[i] = [u, v]; } };
    return { mesh: { geometry: { attributes: { position: pos, uv: uv } } },
             uvs: uvs, uvAttr: uv };
  }
  /* ring-space verts mimicking the real strip: the right side runs
     along Z at X≈6.05, the front runs along X at Z≈8.6, height 0..1 */
  const V = [
    [6.05, 0.01, -8.0], [6.05, 1.05, -8.0],
    [6.05, 0.01, 0.0], [6.05, 1.05, 0.0],
    [6.05, 0.01, 8.0], [6.05, 1.05, 8.0],
    [-3.0, 0.01, 8.6], [-3.0, 1.05, 8.6],
    [3.0, 0.01, 8.6], [3.0, 1.05, 8.6]
  ];
  const f = fakeStripMesh(V);
  let err = null, ret = false;
  try { ret = BR.remapStripUV(f.mesh); } catch (e){ err = e; }
  ok(!err && ret === true, 'remapStripUV runs on a strip-like mesh', err && String(err));
  if (err || !ret) return;
  ok(f.uvAttr.needsUpdate === true, 'remapStripUV marks the UV attribute for update');
  const U = f.uvs;
  /* v tracks height: bottom verts v=0, top verts v=1 */
  let vOk = true;
  for (let i = 0; i < V.length; i++){
    const expectV = (V[i][1] < 0.5) ? 0 : 1;
    if (Math.abs(U[i][1] - expectV) > 1e-6) vOk = false;
    if (!(U[i][1] >= 0 && U[i][1] <= 1)) vOk = false;
  }
  ok(vOk, 'remapped v tracks height (bottom 0, top 1, all in range)');
  /* u on the side section increases with Z (verts 0,2,4 are the
     bottom of the side at Z -8, 0, 8) */
  ok(U[0][0] < U[2][0] && U[2][0] < U[4][0],
    'side-section u increases along the strip (with Z)',
    'u: ' + U[0][0].toFixed(2) + ', ' + U[2][0].toFixed(2) + ', ' + U[4][0].toFixed(2));
  /* u on the front section increases with X (verts 6,8 at X -3, 3) */
  ok(U[6][0] < U[8][0],
    'front-section u increases along the strip (with X)',
    'u: ' + U[6][0].toFixed(2) + ', ' + U[8][0].toFixed(2));
  /* u is finite and non-negative everywhere; the side spans ~2 tiles */
  let uOk = true;
  U.forEach(function(p){ if (!isFinite(p[0]) || p[0] < 0) uOk = false; });
  ok(uOk, 'all remapped u values are finite and non-negative');
  ok(U[4][0] - U[0][0] > 1.5 && U[4][0] - U[0][0] < 2.5,
    'the 16 m side section spans ~2 tiles (tile = 8.32 m)',
    'span: ' + (U[4][0] - U[0][0]).toFixed(2));
  /* idempotent: a second run produces the same UVs */
  const before = JSON.stringify(U);
  BR.remapStripUV(f.mesh);
  ok(JSON.stringify(f.uvs) === before, 'remapStripUV is idempotent');
  /* degenerate inputs return false, never throw */
  ok(BR.remapStripUV(null) === false, 'remapStripUV(null) returns false');
  ok(BR.remapStripUV({}) === false, 'remapStripUV({}) returns false');
  ok(BR.remapStripUV({ geometry: {} }) === false, 'remapStripUV with no attributes returns false');
  /* apply() actually calls the remap for the strip mesh */
  const src = fs.readFileSync(BRANDING, 'utf8');
  ok(/n === '_movie_842_Barricade'\)\{\s*saveMeshOrig\(o, '_origMat', o\.material\);\s*remapStripUV\(o\);/.test(src),
    "apply() remaps the strip UVs before assigning the strip material");
  ok(/stripTex\.wrapS = THREE\.RepeatWrapping/.test(src),
    'the strip texture repeats along the strip (wrapS)');
})();

/* ── summary ── */
console.log('\nbranding_truth: ' + pass + ' passed, ' + fail + ' failed' +
  (skipped ? ', ' + skipped + ' skipped' : ''));
if (fails.length){ console.log('failures:\n' + fails.map(f => '  - ' + f).join('\n')); }
process.exit(fail ? 1 : 0);
