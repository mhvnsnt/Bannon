#!/usr/bin/env node
/* book_shows_truth.cjs — the executable proof for the book-shows lane.
   Checks the 7 finished show arenas against the sources of truth already
   in the engine files (no DOM needed — pure data checks + splice checks).

   Usage: node book_shows_truth.cjs [--engine <dir>] [--build <dir>]
     --engine: dir holding BANNON_v150.html + BANNON_v150.src.html
               (default: ../staging, relative to the harness in the repo:
               tools/harness/ -> repo root)
     --build:  dir holding data/bannon_book_shows.json +
               tools/shows/BANNON_BOOK_SHOWS.html (default: repo root)

   Checks:
     1. JSON loads: version 1, 7 shows, 3 promotions.
     2. Names + colours + arenaKey verbatim vs the BANNON_SHOWS brick
        (PR #214) in the engine file.
     3. arenaKey exists in the ARENAS table (PR #218/#266); set2k19 +
        glbs match the arenas brick's SETS_2K19 mapping; venue/mood/bg/
        ramp/barricade/barricadeStyle match the preset; k26 slot+key match.
     4. Ring: apron/posts in the 2K brick's enums; the 5 _CM slots all
        present with valid hex; tron == the preset's tron colour.
     5. Crowd: def unique per show; bowl is a real BOWL_PROFILE;
        bowlScale in (0,1]; signs 4 per show, non-empty.
     6. Lighting: all colours valid hex; moving non-empty; crowdFill
        == the arena-systems tuned value (0.12).
     7. Logos: slot IDs match the shows brick's LOGO_SLOTS and sit in
        their 2K26 family blocks.
     8. The brick's embedded DATA == the JSON (shows + promotions +
        version), so they cannot drift.
     9. Splice (when the engine files have the brick): the brick is
        present exactly once in each file, byte-identical in both,
        AFTER the shows + arenas + ring-assembly bricks, and the rest
        of each file is unchanged vs the staged base.
    10. Append-only vs the staged base (lane workdir only).
    11. The creator-format defs (data/show-arena/*.showarena.json,
        bannon.show-arena.v1): format + id, the show model verbatim
        vs the shows brick, and every shared field agreeing with
        data/bannon_book_shows.json + the ARENAS table.
*/
'use strict';
const fs = require('fs');
const path = require('path');

const args = process.argv.slice(2);
function argVal(name, def){
  const i = args.indexOf(name);
  return (i >= 0 && args[i + 1]) ? args[i + 1] : def;
}
const HERE = __dirname;
/* in the repo: tools/harness/book_shows_truth.cjs -> root is ../.. ;
   in the lane workdir: build/tools/harness/ -> build/ is ../.. */
const ROOT = argVal('--build', path.resolve(HERE, '..', '..'));
const ENGINE = argVal('--engine', path.resolve(HERE, '..', '..', '..', 'staging'));
const BASE = argVal('--base', ENGINE); /* base copies live next to the spliced files */

let pass = 0, fail = 0;
const failures = [];
function check(name, ok, detail){
  if (ok){ pass++; }
  else { fail++; failures.push(name + (detail ? ' — ' + detail : '')); console.log('FAIL ' + name + (detail ? ' — ' + detail : '')); }
}
function eq(a, b){ return JSON.stringify(a) === JSON.stringify(b); }
function isHex(s){ return typeof s === 'string' && /^#[0-9a-fA-F]{6}$/.test(s); }
function hexOf(n){ return '#' + (n >>> 0).toString(16).padStart(6, '0'); }

/* extract a JS literal (array/object) starting at a marker, by balancing
   brackets — the engine bricks are JS, not JSON (unquoted keys). */
function extractLiteral(src, marker){
  const i = src.indexOf(marker);
  if (i < 0) return null;
  let j = src.indexOf('=', i) + 1;
  while (src[j] === ' ' || src[j] === '\n') j++;
  const open = src[j];
  const close = open === '[' ? ']' : (open === '{' ? '}' : null);
  if (!close) return null;
  let depth = 0, k = j, inStr = null, esc = false;
  for (; k < src.length; k++){
    const c = src[k];
    if (inStr){
      if (esc) esc = false;
      else if (c === '\\') esc = true;
      else if (c === inStr) inStr = null;
      continue;
    }
    if (c === '"' || c === "'") inStr = c;
    else if (c === open) depth++;
    else if (c === close){ depth--; if (depth === 0){ k++; break; } }
  }
  const text = src.slice(j, k);
  try { return (new Function('return (' + text + ')'))(); }
  catch (e){ return { __parseError: String(e && e.message || e), __text: text.slice(0, 200) }; }
}
function sectionAfter(src, commentMarker){
  const i = src.indexOf(commentMarker);
  return i < 0 ? null : src.slice(i);
}

/* ---------- load inputs ---------- */
const jsonPath = path.join(ROOT, 'data', 'bannon_book_shows.json');
const brickPath = path.join(ROOT, 'tools', 'shows', 'BANNON_BOOK_SHOWS.html');
const srcPath = path.join(ENGINE, 'BANNON_v150.src.html');
const distPath = path.join(ENGINE, 'BANNON_v150.html');
check('json file exists', fs.existsSync(jsonPath), jsonPath);
check('brick file exists', fs.existsSync(brickPath), brickPath);
check('src engine file exists', fs.existsSync(srcPath), srcPath);
check('dist engine file exists', fs.existsSync(distPath), distPath);
if (fail) { console.log('\n' + pass + ' passed, ' + fail + ' failed'); process.exit(1); }

const DATA = JSON.parse(fs.readFileSync(jsonPath, 'utf8'));
const brick = fs.readFileSync(brickPath, 'utf8');
const src = fs.readFileSync(srcPath, 'utf8');
const dist = fs.readFileSync(distPath, 'utf8');

/* ---------- 1. JSON shape ---------- */
check('json version is 1', DATA.version === 1, 'got ' + DATA.version);
check('json has 7 shows', Array.isArray(DATA.shows) && DATA.shows.length === 7,
  'got ' + (DATA.shows && DATA.shows.length));
check('json has 3 promotions', DATA.promotions && Object.keys(DATA.promotions).length === 3);
check('promotion AWE gold #ffcc33', DATA.promotions.AWE && DATA.promotions.AWE.color1 === '#ffcc33');
check('promotion JPCW cyan', DATA.promotions.JPCW && DATA.promotions.JPCW.color1 === '#33ccff');
check('promotion NWC green', DATA.promotions.NWC && DATA.promotions.NWC.color1 === '#22ff88');
const ids = DATA.shows.map(s => s.id);
check('show ids unique', new Set(ids).size === 7);
check('show ids are the 7 book shows',
  eq(ids.slice().sort(), ['bannon_core','bannon_iron','bannon_jpcw','bannon_level99','bannon_nwc','bannon_slaughterhouse','bannon_vogue']));

/* ---------- 2. verbatim vs the shows brick (PR #214) ---------- */
const showsSection = sectionAfter(src, 'BANNON_SHOWS — Bannon\'s OWN weekly shows');
check('shows brick found in src', !!showsSection);
const SHOWS = showsSection ? extractLiteral(showsSection, 'var SHOWS = [') : null;
check('shows brick SHOWS parses', SHOWS && Array.isArray(SHOWS) && SHOWS.length === 7,
  SHOWS && SHOWS.__parseError || ('got ' + (SHOWS && SHOWS.length)));
const LOGO_SLOTS = showsSection ? extractLiteral(showsSection, 'var LOGO_SLOTS = {') : null;
check('shows brick LOGO_SLOTS parses', LOGO_SLOTS && typeof LOGO_SLOTS === 'object' && !LOGO_SLOTS.__parseError,
  LOGO_SLOTS && LOGO_SLOTS.__parseError || '');
if (SHOWS && Array.isArray(SHOWS)){
  DATA.shows.forEach(s => {
    const live = SHOWS.find(x => x.id === s.id);
    check(s.id + ': in the shows brick', !!live);
    if (!live) return;
    check(s.id + ': name verbatim', s.name === live.name, s.name + ' vs ' + live.name);
    check(s.id + ': brand verbatim', s.brand === live.brand);
    check(s.id + ': day verbatim', s.day === live.day);
    check(s.id + ': color1 verbatim', s.colors.color1 === live.color1, s.colors.color1 + ' vs ' + live.color1);
    check(s.id + ': color2 verbatim', s.colors.color2 === live.color2, s.colors.color2 + ' vs ' + live.color2);
    check(s.id + ': arenaKey verbatim', s.arena.arenaKey === live.arenaKey, s.arena.arenaKey + ' vs ' + live.arenaKey);
    check(s.id + ': slogan verbatim', s.slogan === live.slogan);
  });
}

/* ---------- 3. arena preset agreement (PR #218/#266) ---------- */
const arenasSection = sectionAfter(src, 'BANNON · ARENAS 2K26');
check('arenas brick found in src', !!arenasSection);
const ARENAS = arenasSection ? extractLiteral(arenasSection, 'var ARENAS = {') : null;
check('arenas brick ARENAS parses', ARENAS && typeof ARENAS === 'object' && !ARENAS.__parseError,
  ARENAS && ARENAS.__parseError || '');
const SETS = arenasSection ? extractLiteral(arenasSection, 'var SETS_2K19 = {') : null;
check('arenas brick SETS_2K19 parses', SETS && typeof SETS === 'object' && !SETS.__parseError,
  SETS && SETS.__parseError || '');
if (ARENAS && SETS){
  DATA.shows.forEach(s => {
    const A = ARENAS[s.arena.arenaKey];
    check(s.id + ': arena preset exists', !!A, s.arena.arenaKey);
    if (!A) return;
    check(s.id + ': set2k19 matches preset', s.arena.set2k19 === A.set, s.arena.set2k19 + ' vs ' + A.set);
    check(s.id + ': glbs match SETS_2K19', eq(s.arena.glbs, SETS[A.set].glbs),
      JSON.stringify(s.arena.glbs) + ' vs ' + JSON.stringify(SETS[A.set].glbs));
    check(s.id + ': venue matches preset', s.arena.venue === A.venue);
    check(s.id + ': mood matches preset', s.arena.mood === A.mood);
    check(s.id + ': bg matches preset', s.arena.bg === hexOf(A.bg), s.arena.bg + ' vs ' + hexOf(A.bg));
    check(s.id + ': ramp matches preset', s.arena.ramp === hexOf(A.ramp));
    check(s.id + ': barricade matches preset', s.arena.barricade === hexOf(A.barricade));
    check(s.id + ': barricadeStyle matches preset', s.arena.barricadeStyle === A.barricadeStyle);
    check(s.id + ': k26 name matches preset', s.arena.k26.name === A.k26.name);
    check(s.id + ': k26 slot matches preset', s.arena.k26.slot === A.k26.slot);
    check(s.id + ': k26 key matches preset', s.arena.k26.key === A.k26.key);
    check(s.id + ': tron == preset tron', s.ring.tron === hexOf(A.tron), s.ring.tron + ' vs ' + hexOf(A.tron));
    check(s.id + ': stage set == preset set', s.stage.set === A.set);
    const ent = s.stage.entranceGlb;
    const wantEnt = (A.set === 'WM') ? 'arentrance00105' : (A.set === 'NXT' ? 'arentrance00018' : null);
    check(s.id + ': entranceGlb matches set', ent === wantEnt, String(ent) + ' vs ' + String(wantEnt));
    check(s.id + ': stage rampColor == preset ramp', s.stage.rampColor === hexOf(A.ramp));
  });
}

/* ---------- 4. ring ---------- */
const CM_KEYS = ['Rope_CM', 'Turnbuckle_CM', 'CornerPost_CM', 'Apron_CM', 'RingMat_CM'];
DATA.shows.forEach(s => {
  check(s.id + ': apron in {led,fabric,fabric_sd}',
    ['led', 'fabric', 'fabric_sd'].indexOf(s.ring.apron) >= 0, s.ring.apron);
  check(s.id + ': posts in {led,classic}', ['led', 'classic'].indexOf(s.ring.posts) >= 0);
  CM_KEYS.forEach(k => {
    check(s.id + ': ' + k + ' present + hex', isHex(s.ring.cm[k]), String(s.ring.cm[k]));
  });
  check(s.id + ': Rope_CM == color1', s.ring.cm.Rope_CM === s.colors.color1);
  check(s.id + ': Apron_CM == color1', s.ring.cm.Apron_CM === s.colors.color1);
  check(s.id + ': RingMat_CM == color1', s.ring.cm.RingMat_CM === s.colors.color1);
  check(s.id + ': Turnbuckle_CM == color1', s.ring.cm.Turnbuckle_CM === s.colors.color1);
  check(s.id + ': CornerPost_CM == tron', s.ring.cm.CornerPost_CM === s.ring.tron);
  check(s.id + ': matTint 0.75', s.ring.matTint === 0.75);
  check(s.id + ': tron is hex', isHex(s.ring.tron));
});

/* ---------- 5. crowd ---------- */
const BOWLS = ['arstadium00029', 'arstadium00022', 'arstadium00011'];
const defs = DATA.shows.map(s => s.crowd.def);
check('crowd defs unique', new Set(defs).size === 7, defs.join(','));
DATA.shows.forEach(s => {
  check(s.id + ': crowd bowl is a real BOWL_PROFILE', BOWLS.indexOf(s.crowd.bowl) >= 0, s.crowd.bowl);
  check(s.id + ': crowd bowlScale in (0,1]', s.crowd.bowlScale > 0 && s.crowd.bowlScale <= 1);
  check(s.id + ': crowd bowl matches arena set',
    (s.arena.set2k19 === 'WM' && s.crowd.bowl === 'arstadium00011') ||
    (s.arena.set2k19 === 'SD' && s.crowd.bowl === 'arstadium00022') ||
    ((s.arena.set2k19 === 'RAW' || s.arena.set2k19 === 'NXT') && s.crowd.bowl === 'arstadium00029'),
    s.arena.set2k19 + ' -> ' + s.crowd.bowl);
  check(s.id + ': crowd bowlScale matches the crowd brick def',
    (s.crowd.bowl === 'arstadium00011' && s.crowd.bowlScale === 0.50) ||
    (s.crowd.bowl !== 'arstadium00011' && s.crowd.bowlScale === 0.65));
  check(s.id + ': crowd def == brand', s.crowd.def === s.brand, s.crowd.def + ' vs ' + s.brand);
  check(s.id + ': 4 signs', Array.isArray(s.crowd.signs) && s.crowd.signs.length === 4);
  check(s.id + ': signs non-empty',
    Array.isArray(s.crowd.signs) && s.crowd.signs.every(t => typeof t === 'string' && t.trim().length > 0));
  check(s.id + ': quality in {low,medium,high}', ['low', 'medium', 'high'].indexOf(s.crowd.quality) >= 0);
});

/* ---------- 6. lighting ---------- */
DATA.shows.forEach(s => {
  const L = s.lighting;
  ['spot', 'wash', 'ambient', 'rigLens'].forEach(k => {
    check(s.id + ': lighting.' + k + ' is hex', isHex(L[k]), String(L[k]));
  });
  check(s.id + ': lighting.moving non-empty, all hex',
    Array.isArray(L.moving) && L.moving.length > 0 && L.moving.every(isHex));
  check(s.id + ': lighting.moving[0] == color1 or color2',
    L.moving[0] === s.colors.color1 || L.moving[0] === s.colors.color2);
  check(s.id + ': lighting.wash == color1', L.wash === s.colors.color1);
  check(s.id + ': lighting.spotIntensity 1.0', L.spotIntensity === 1.0);
  check(s.id + ': lighting.crowdFill == arena-systems tune 0.12', L.crowdFill === 0.12);
});

/* ---------- 7. logos ---------- */
if (LOGO_SLOTS){
  DATA.shows.forEach(s => {
    const lg = LOGO_SLOTS[s.id];
    check(s.id + ': logo entry in the shows brick', !!lg);
    if (!lg) return;
    check(s.id + ': logo slot matches', s.logos.logo === lg.logo);
    check(s.id + ': apron slot matches', s.logos.apron === lg.apron);
    check(s.id + ': titantron slot matches', s.logos.titantron === lg.titantron);
    if (lg.floor != null) check(s.id + ': floor slot matches', s.logos.floor === lg.floor);
    if (lg.wall != null) check(s.id + ': wall slot matches', s.logos.wall === lg.wall);
    check(s.id + ': logo slot in 20011-20027', s.logos.logo >= 20011 && s.logos.logo <= 20027);
    check(s.id + ': apron slot in 20111-20127', s.logos.apron >= 20111 && s.logos.apron <= 20127);
    check(s.id + ': titantron slot in 20211-20227', s.logos.titantron >= 20211 && s.logos.titantron <= 20227);
  });
}

/* ---------- 8. brick data == JSON ---------- */
const brickData = extractLiteral(brick, 'var DATA = {');
check('brick DATA parses', brickData && typeof brickData === 'object' && !brickData.__parseError,
  brickData && brickData.__parseError || '');
if (brickData && !brickData.__parseError){
  check('brick DATA.version == json', brickData.version === DATA.version);
  check('brick DATA.shows == json shows', eq(brickData.shows, DATA.shows));
  check('brick DATA.promotions == json promotions', eq(brickData.promotions, DATA.promotions));
}
check('brick exposes applyShow', brick.indexOf('applyShow: applyShow') >= 0);
check('brick exposes applyPromotion', brick.indexOf('applyPromotion: applyPromotion') >= 0);
check('brick exposes status', brick.indexOf('status: status') >= 0);
check('brick registers MANIFESTO shows.book', brick.indexOf("key: 'shows.book'") >= 0);
check('brick has kill switch', brick.indexOf('bannon_book_shows_enabled') >= 0);
check('brick reads __arenaSysOrig but saves its own __bookShowsColor',
  brick.indexOf('__arenaSysOrig') >= 0 && brick.indexOf('__bookShowsColor') >= 0);
check('brick never calls BANNON_ARENA_SYSTEMS (degrades if PR #317 is absent)',
  brick.indexOf('window.BANNON_ARENA_SYSTEMS') < 0);

/* ---------- 9. splice checks (only when the brick is in the engine files) ---------- */
const MARKER = 'BANNON_BOOK_SHOWS — a finished arena + show for EVERY show in the books';
[src, dist].forEach((text, fi) => {
  const name = fi === 0 ? 'src' : 'dist';
  const count = text.split(MARKER).length - 1;
  check(name + ': book-shows brick present exactly once', count === 1, 'found ' + count);
  if (count !== 1) return;
  const iBook = text.indexOf(MARKER);
  const iShows = text.indexOf('BANNON_SHOWS — Bannon\'s OWN weekly shows');
  const iArenas = text.indexOf('BANNON · ARENAS 2K26');
  const iRing = text.indexOf('BANNON_RING_ASSEMBLY — the ring, assembled the way WWE 2K26');
  check(name + ': book-shows brick after the shows brick', iBook > iShows);
  check(name + ': book-shows brick after the arenas brick', iBook > iArenas);
  check(name + ': book-shows brick after the ring-assembly brick', iBook > iRing);
  /* byte-identical brick region in both files */
  const j = text.indexOf('</script>', iBook) + '</script>'.length;
  const region = text.slice(iBook, j);
  if (fi === 0) global.__srcRegion = region;
  else check('brick region byte-identical in src + dist', region === global.__srcRegion);
  check(name + ': brick region matches BANNON_BOOK_SHOWS.html',
    region === brick.slice(brick.indexOf(MARKER), brick.indexOf('</script>', brick.indexOf(MARKER)) + '</script>'.length));
});

/* ---------- 10. append-only vs the staged base ---------- */
['BANNON_v150.html', 'BANNON_v150.src.html'].forEach(f => {
  const baseFile = path.join(BASE, 'base_' + f);
  if (!fs.existsSync(baseFile)) return; /* base copies only exist in the lane workdir */
  const base = fs.readFileSync(baseFile, 'utf8');
  const now = fs.readFileSync(path.join(ENGINE, f), 'utf8');
  check(f + ': spliced file starts with the base bytes', now.startsWith(base));
  check(f + ': only the brick was appended', now.length - base.length > 0 &&
    now.slice(base.length).indexOf(MARKER) >= 0);
});

/* ---------- 11. creator-format defs (bannon.show-arena.v1) ---------- */
const TRON_JPG = { stickup: 1, shinobi: 1, buc: 1 };
const BASE_DEF = { WM: 'WRESTLEMANIA', SD: 'SMACKDOWN', RAW: 'RAW', NXT: 'RAW' };
const PYRO_ENUM = ['NONE', 'STAGE', 'RINGPOST', 'FULL'];
DATA.shows.forEach(s => {
  const p = path.join(ROOT, 'data', 'show-arena', s.id + '.showarena.json');
  check(s.id + ': showarena file exists', fs.existsSync(p), p);
  if (!fs.existsSync(p)) return;
  let def;
  try { def = JSON.parse(fs.readFileSync(p, 'utf8')); }
  catch (e){ check(s.id + ': showarena parses', false, String(e)); return; }
  check(s.id + ': showarena format is bannon.show-arena.v1', def.format === 'bannon.show-arena.v1');
  check(s.id + ': showarena id == show.id', def.id === s.id && def.show.id === s.id);
  /* the show model verbatim vs the shows brick */
  const live = SHOWS && SHOWS.find(x => x.id === s.id);
  if (live) check(s.id + ': showarena show == shows brick', eq(def.show, live));
  check(s.id + ': showarena arena.key == arenaKey', def.arena.key === s.arena.arenaKey);
  check(s.id + ': showarena show.arenaKey == arena.key', def.show.arenaKey === def.arena.key);
  check(s.id + ': showarena arena.base == key', def.arena.base === def.arena.key);
  check(s.id + ': showarena ringShape rect', def.arena.ringShape === 'rect');
  const A = ARENAS && ARENAS[s.arena.arenaKey];
  if (A){
    check(s.id + ': showarena name == preset name', def.arena.name === A.name);
    check(s.id + ': showarena template == k26 template', def.arena.template === A.k26.template);
    check(s.id + ': showarena venueSize == k26 venue', def.arena.venueSize === A.k26.venue);
    check(s.id + ': showarena venue == preset venue', def.arena.venue === A.venue);
    check(s.id + ': showarena accent == preset accent', def.arena.colors.accent === hexOf(A.accent));
    check(s.id + ': showarena tron == preset tron', def.arena.colors.tron === hexOf(A.tron));
    check(s.id + ': showarena barricade == preset', def.arena.colors.barricade === hexOf(A.barricade));
    check(s.id + ': showarena ramp == preset ramp', def.arena.colors.ramp === hexOf(A.ramp));
    check(s.id + ': showarena mood == preset mood', def.arena.lighting.mood === A.mood);
  }
  check(s.id + ': showarena apron == json ring.apron', def.arena.parts.apron === s.ring.apron);
  check(s.id + ': showarena posts == json ring.posts', def.arena.parts.posts === s.ring.posts);
  check(s.id + ': showarena barricade full_a (PR #312)', def.arena.parts.barricade === 'full_a');
  check(s.id + ': showarena stairs true', def.arena.parts.stairs === true);
  check(s.id + ': showarena titantron 2k26', def.arena.parts.titantron === '2k26');
  check(s.id + ': showarena rope/turnbuckle/mat null (follow color1)',
    def.arena.colors.rope === null && def.arena.colors.turnbuckle === null && def.arena.colors.mat === null);
  check(s.id + ': showarena postGlow == json tron', def.arena.colors.postGlow === s.ring.tron);
  check(s.id + ': showarena stage.set == json set', def.arena.stage.set === s.arena.set2k19);
  check(s.id + ': showarena stage.rampColor == json ramp', def.arena.stage.rampColor === s.arena.ramp);
  check(s.id + ': showarena stage.tronArt show', def.arena.stage.tronArt === 'show');
  check(s.id + ': showarena pyro in enum', PYRO_ENUM.indexOf(def.arena.stage.pyro) >= 0);
  check(s.id + ': showarena lightshow null (default sweep)', def.arena.stage.lightshow === null);
  check(s.id + ': showarena lighting.rig 2k26', def.arena.lighting.rig === '2k26');
  check(s.id + ': showarena crowd.def == base def for set',
    def.arena.crowd.def === BASE_DEF[s.arena.set2k19], def.arena.crowd.def + ' vs ' + BASE_DEF[s.arena.set2k19]);
  check(s.id + ': showarena crowd.mode 2k', def.arena.crowd.mode === '2k');
  check(s.id + ': showarena crowd.quality == json', def.arena.crowd.quality === s.crowd.quality);
  check(s.id + ': showarena crowd.heat in [0,1]',
    typeof def.arena.crowd.heat === 'number' && def.arena.crowd.heat >= 0 && def.arena.crowd.heat <= 1);
  check(s.id + ': showarena crowd.bowlScale == json', def.arena.crowd.bowlScale === s.crowd.bowlScale);
  check(s.id + ': showarena announce tables front', def.arena.announce.tables === 'front');
  const dir = s.brand.toLowerCase();
  check(s.id + ': showarena branding.logo path',
    def.arena.branding.logo === 'assets/images/shows/' + dir + '/logo.png');
  check(s.id + ': showarena branding.apron path',
    def.arena.branding.apron === 'assets/images/shows/' + dir + '/apron.png');
  check(s.id + ': showarena branding.titantron path + ext',
    def.arena.branding.titantron === 'assets/images/shows/' + dir + '/titantron.' + (TRON_JPG[dir] ? 'jpg' : 'png'));
  const wantFW = (s.logos.floor != null && s.logos.wall != null);
  check(s.id + ': showarena branding.floor matches logos',
    wantFW ? def.arena.branding.floor === 'assets/images/shows/' + dir + '/floor.png'
           : def.arena.branding.floor === null);
  check(s.id + ': showarena branding.wall matches logos',
    wantFW ? def.arena.branding.wall === 'assets/images/shows/' + dir + '/wall.png'
           : def.arena.branding.wall === null);
});


console.log('\n' + pass + ' passed, ' + fail + ' failed');
if (fail){
  console.log('failures:');
  failures.forEach(f => console.log('  - ' + f));
  process.exit(1);
}
