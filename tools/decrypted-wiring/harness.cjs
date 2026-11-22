#!/usr/bin/env node
/* tools/decrypted-wiring/harness.cjs — verification for the decrypted-wiring bricks.
 *
 * Loads the four bricks (tools/bricks-2k26/BANNON_*.html) in a Node vm sandbox
 * with a fetch stub backed by an OVERLAY directory holding the dependency PRs'
 * data files (NOT committed — the wiring PR carries bricks + generated JSONs
 * only, no copies of other PRs' data). Default overlay: <repo>/../overlay
 * (the bannon-decrypted-wiring workdir layout); override with --overlay <dir>
 * or the DECRYPTED_OVERLAY env var.
 *
 * The overlay must hold (paths mirror the repo):
 *   pr227/assets/data/wwe2k26-sdb/{ENG,ENG_Orion}.strings.json + _manifest.json
 *   pr197/assets/modes/wwe2k26-mygm-stars.json
 *   pr210/assets/creation/wwe2k26-caw-catalog.json
 *   pr224/caw2k26-parts.ts.counts.json
 *   pr231/assets/moves/2k26/{move-clip-linkage,nonmove-motion-clips}.json
 *   pr231/assets/moves/2k26/clips-animit/{clips-manifest.json + sample clips}
 *   pr226/assets/data/godwithin/{island.json + island/*.json}
 * The repo's own generated files (assets/creation/wwe2k26-caw-parts.json,
 * assets/moves/2k26/clip-joint-hashes.json) are read from the working tree.
 *
 * Run from the repo root:  node tools/decrypted-wiring/harness.cjs
 * Exit 0 = all checks pass; exit 1 = any check fails. Every check prints its
 * measured values — no PASS without numbers.
 */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const REPO = path.resolve(__dirname, '..', '..');
const argv = process.argv.slice(2);
let OVERLAY = process.env.DECRYPTED_OVERLAY || path.resolve(REPO, '..', 'overlay');
for (let i = 0; i < argv.length; i++) {
  if (argv[i] === '--overlay' && argv[i + 1]) OVERLAY = path.resolve(argv[i + 1]);
}

let passed = 0, failed = 0;
const failures = [];
function check(name, ok, detail) {
  if (ok) { passed++; console.log(`  PASS ${name} — ${detail}`); }
  else { failed++; failures.push(name); console.log(`  FAIL ${name} — ${detail}`); }
}
function section(name) { console.log(`\n== ${name} ==`); }

function readJson(file) {
  try { return JSON.parse(fs.readFileSync(file, 'utf8')); } catch (e) { return null; }
}

/* Map a fetch URL to a local file (overlay or repo tree). null = 404. */
function resolveFetch(url, opts) {
  opts = opts || {};
  const map = {
    'assets/data/wwe2k26-sdb/ENG.strings.json': 'pr227/assets/data/wwe2k26-sdb/ENG.strings.json',
    'assets/data/wwe2k26-sdb/ENG_Orion.strings.json': 'pr227/assets/data/wwe2k26-sdb/ENG_Orion.strings.json',
    'assets/data/wwe2k26-sdb/_manifest.json': 'pr227/assets/data/wwe2k26-sdb/_manifest.json',
    'assets/modes/wwe2k26-mygm-stars.json': opts.noMygm ? null : 'pr197/assets/modes/wwe2k26-mygm-stars.json',
    'assets/creation/wwe2k26-caw-parts.json': 'REPO:assets/creation/wwe2k26-caw-parts.json',
    'assets/creation/wwe2k26-caw-part-names.json': null, /* not landed yet — 404 is the test */
    'assets/creation/wwe2k26-caw-catalog.json': 'pr210/assets/creation/wwe2k26-caw-catalog.json',
    'assets/moves/2k26/move-clip-linkage.json': 'pr231/assets/moves/2k26/move-clip-linkage.json',
    'assets/moves/2k26/nonmove-motion-clips.json': 'pr231/assets/moves/2k26/nonmove-motion-clips.json',
    'assets/moves/2k26/clips-animit/clips-manifest.json': 'pr231/assets/moves/2k26/clips-animit/clips-manifest.json',
    'assets/moves/2k26/clip-joint-hashes.json': 'REPO:assets/moves/2k26/clip-joint-hashes.json',
    'assets/data/godwithin/island.json': 'pr226/assets/data/godwithin/island.json',
    'assets/data/godwithin/island/characters.json': 'pr226/assets/data/godwithin/island/characters.json',
    'assets/data/godwithin/island/locations.json': 'pr226/assets/data/godwithin/island/locations.json',
    'assets/data/godwithin/island/quests-dcs.json': 'pr226/assets/data/godwithin/island/quests-dcs.json',
    'assets/data/godwithin/island/registries.json': 'pr226/assets/data/godwithin/island/registries.json',
    'assets/data/godwithin/island/rewards-matches.json': 'pr226/assets/data/godwithin/island/rewards-matches.json',
    'assets/data/godwithin/island/public-guide.json': 'pr226/assets/data/godwithin/island/public-guide.json',
  };
  if (Object.prototype.hasOwnProperty.call(map, url)) {
    const target = map[url];
    if (!target) return null;
    if (target.startsWith('REPO:')) return path.join(REPO, target.slice(5));
    return path.join(OVERLAY, target);
  }
  /* Any other clips-animit file: present in the overlay only if sampled. */
  if (url.startsWith('assets/moves/2k26/clips-animit/')) {
    return path.join(OVERLAY, 'pr231', url);
  }
  return null;
}

function makeFetch(opts) {
  opts = opts || {};
  return function fetchStub(url) {
    if (opts.all404) return Promise.resolve({ ok: false, status: 404, json: () => Promise.reject(new Error('404')) });
    const file = resolveFetch(String(url), opts);
    if (!file || !fs.existsSync(file)) {
      return Promise.resolve({ ok: false, status: 404, json: () => Promise.reject(new Error('404')) });
    }
    return Promise.resolve({
      ok: true, status: 200,
      json: () => Promise.resolve(readJson(file)),
    });
  };
}

/* Load brick files' <script> bodies into a fresh vm context. Returns the window. */
function loadBricks(names, opts) {
  opts = opts || {};
  const sandbox = {
    console,
    fetch: makeFetch(opts),
    setTimeout, clearTimeout,
  };
  sandbox.window = sandbox;
  sandbox.globalThis = sandbox;
  const ctx = vm.createContext(sandbox);
  /* Pre-stub peer bricks when requested (before the wiring bricks eval). */
  if (opts.stubCreation) { ctx.BANNON_2K26_CREATION = {}; }
  if (opts.stubIsland) {
    ctx.BANNON_GODWITHIN_ISLAND = {
      data: {
        quests: [
          { id: '5A', file: 'Orion/Quests/Story_5A.jsfb', series: 'intro', faction: null },
          { id: '101A', file: 'Orion/Quests/Story_101A.jsfb', series: '101', faction: 'anarchy' },
        ],
        npcs: [
          { name: 'Becky Lynch', file: 'Orion/GameObjects/OrionPlayerBeckyLynch.jsfb' },
          { name: 'MyCAS', file: 'Orion/GameObjects/OrionPlayerCas.jsfb' },
        ],
      },
    };
  }
  for (const name of names) {
    const file = path.join(REPO, 'tools', 'bricks-2k26', name);
    const html = fs.readFileSync(file, 'utf8');
    const m = html.match(/<script>([\s\S]*?)<\/script>/);
    if (!m) throw new Error(`no <script> block in ${name}`);
    vm.runInContext(m[1], ctx, { filename: name });
  }
  return ctx;
}

async function main() {
  console.log(`decrypted-wiring harness — repo ${REPO}\n  overlay ${OVERLAY}`);
  if (!fs.existsSync(OVERLAY)) {
    console.log('OVERLAY MISSING — the harness needs the dependency PR files. See the header.');
    process.exit(2);
  }

  /* ---- SDB (full data) ---- */
  section('SDB brick (PR #227 + PR #197 star_phrases)');
  {
    const W = loadBricks(['BANNON_SDB2K26.html']);
    const sdb = W.BANNON_SDB2K26;
    check('brick exports', !!sdb && sdb.VERSION === '1.0.0', `version ${sdb && sdb.VERSION}`);
    check('get before load is null', sdb.get(1347023978) === null, 'no eager load');
    const ok = await sdb.ensureAll();
    check('ensureAll', ok === true, 'ENG + manifest + starPhrases loaded');
    const st = sdb.status();
    check('ENG string count', st.engStrings === 112310, `${st.engStrings} strings`);
    check('manifest counts', st.counts && st.counts.ENG === 112310 && st.counts.ENG_Orion === 6679,
      `ENG ${st.counts && st.counts.ENG}, ENG_Orion ${st.counts && st.counts.ENG_Orion}`);
    check('starPhrases source is PR #197', st.starSource && st.starSource.indexOf('#197') !== -1, st.starSource);
    check('StarPhrases rows', st.starPhrases === 63, `${st.starPhrases} rows`);
    const t = await sdb.selfTest();
    check('selfTest (4 known IDs + 63/63)', t.ok === true,
      t.checks.map((c) => `${c.id}:${c.ok ? 'ok' : 'BAD got=' + c.got}`).join(' '));
    const p100 = await sdb.phrase(100);
    check('phrase(100) Rock', p100 === 'Finally The Rock has come back to your phone.', JSON.stringify(p100));
    const p611 = await sdb.phrase(611);
    check('phrase(611) Becky', p611 === 'The Man has arrived.', JSON.stringify(p611));
    const p109 = await sdb.phrase(109);
    check('phrase(109) Hogan', p109 === 'Well lemme tell ya something, dude!', JSON.stringify(p109));
    const p232 = await sdb.phrases(232);
    check('phrases(232) has six', p232.length === 6, `${p232.length} phrases`);
    check('missing id is null', sdb.get(1) === null, 'id 1 not in ENG');
    const orionOk = await sdb.ensure('ENG_ORION');
    check('Orion loads', orionOk === true, `${sdb.status().orionStrings} strings`);
    check('Orion dialogue line', sdb.getOrion(881253) === '...do I have to wrestle to learn what that trial is?',
      JSON.stringify(sdb.getOrion(881253)));
  }

  /* ---- SDB fallback (PR #197 file absent) ---- */
  section('SDB brick fallback (no mygm-stars file)');
  {
    const W = loadBricks(['BANNON_SDB2K26.html'], { noMygm: true });
    const sdb = W.BANNON_SDB2K26;
    await sdb.ensureAll();
    const st = sdb.status();
    check('fallback source', st.starSource === 'embedded fallback (verified 63/63)', st.starSource);
    const p100 = await sdb.phrase(100);
    check('phrase(100) via fallback', p100 === 'Finally The Rock has come back to your phone.', JSON.stringify(p100));
    const t = await sdb.selfTest();
    check('selfTest via fallback', t.ok === true, '63/63 through the embedded table');
  }

  /* ---- CAW parts ---- */
  section('CAW parts brick (PR #224 + this PR\'s runtime JSON)');
  {
    const W = loadBricks(['BANNON_CAW2K26_PARTS.html'], { stubCreation: true });
    const parts = W.BANNON_CAW2K26_PARTS;
    const ok = await parts.ensure();
    check('ensure', ok === true, 'parts JSON loaded');
    const st = parts.status();
    check('total parts', st.totalParts === 14440, `${st.totalParts}`);
    check('categories', st.categories === 54, `${st.categories}`);
    check('names file 404 tolerated', st.namesAttempted === true && st.namesRegistered === 0,
      'attempted, 0 registered (file not landed yet)');
    check('catalog loaded', st.catalogLoaded === true, 'PR #210 catalog read');
    check('peer attached to creation brick', st.peerAttached === true, 'BANNON_2K26_CREATION.parts set');
    /* Per-category counts vs the #224 counts file (ground truth). */
    const countsFile = path.join(OVERLAY, 'pr224', 'caw2k26-parts.ts.counts.json');
    const counts = readJson(countsFile);
    let countMismatch = [];
    if (counts) {
      for (const cat of parts.categories()) {
        const expect = counts[cat.id] && counts[cat.id].records;
        if (expect !== cat.count) countMismatch.push(`${cat.id}: got ${cat.count} want ${expect}`);
      }
    }
    check('per-category counts match #224', counts !== null && countMismatch.length === 0,
      counts ? `${parts.categories().length}/54 categories match` : 'counts file missing');
    if (countMismatch.length) console.log('    mismatches: ' + countMismatch.slice(0, 5).join('; '));
    const hair = parts.partsByCategory('HAIR');
    check('HAIR parts', hair.length === 734, `${hair.length} parts`);
    const shoes = parts.partsByCategory('SHOES');
    check('SHOES parts', shoes.length === 1713, `${shoes.length} parts`);
    const sample = hair[0];
    const byHash = parts.partByHash(sample.hash);
    check('partByHash round-trip', byHash !== null && byHash.itemId === sample.itemId,
      `${sample.hash} -> ${byHash && byHash.itemId}`);
    const byId = parts.partByItemId(sample.itemId);
    check('partByItemId', byId !== null && byId.itemId === sample.itemId, sample.itemId);
    const n = parts.registerNames({ [sample.hash]: 'Test Real Name', [sample.itemId]: 'Test By Item' });
    check('registerNames', n === 2, `${n} names registered`);
    check('displayName prefers real name', parts.displayName(sample) === 'Test Real Name',
      JSON.stringify(parts.displayName(sample)));
    const hits = parts.search('hair_2k26');
    check('search by itemId prefix', hits.length > 0 && hits.length <= 200, `${hits.length} hits (capped 200)`);
    const place = parts.categoryPlacement('HAIR');
    check('categoryPlacement(HAIR)', place !== null && place.bannonSection === 'face' && place.bannonView === 'hair',
      place ? `section=${place.bannonSection} view=${place.bannonView}` : 'null');
    check('missing category is []', parts.partsByCategory('NOPE').length === 0, 'empty, not throw');
  }

  /* ---- Clips ---- */
  section('Clips brick (PR #231 + this PR\'s joint hashes)');
  {
    const W = loadBricks(['BANNON_CLIPS2K26.html']);
    const clips = W.BANNON_CLIPS2K26;
    const ok = await clips.ensure();
    check('ensure', ok === true, 'manifest + joint hashes loaded');
    const st = clips.status();
    check('landed clips', st.landedClips === 97, `${st.landedClips} (manifest)`);
    check('landed motions', st.landedMotions === 26, `${st.landedMotions}`);
    check('total bytes', st.totalBytes === 71066320, `${st.totalBytes}`);
    check('joint names', st.jointNames === 175, `${st.jointNames}`);
    check('trackName(H_Foot_R hash)', clips.trackName('04DEE0B5368ABC91') === 'H_Foot_R',
      clips.trackName('04DEE0B5368ABC91'));
    check('trackName unknown is null', clips.trackName('4914E7A0F409752C') === null,
      'prop/IK hash has no joint (expected)');
    const m23 = clips.clipsForMotion(23);
    check('clipsForMotion(23)', m23.length >= 1, `${m23.length} ground-reversal clips`);
    const entry = clips.clipByHash('5CD13FDCA555CD75');
    check('clipByHash', entry !== null && entry.motion_id === 23,
      entry ? `motion ${entry.motion_id} ${entry.move_name}` : 'null');
    const mc = await clips.moveClips(24);
    check('moveClips(24)', mc !== null && mc.landedCount >= 1,
      mc ? `${mc.clips.length} linked clips, ${mc.landedCount} landed` : 'null');
    /* Motion 23 (Ground Reversal) is a SYSTEM motion, not a CAM move: it lives
       in nonmove-motion-clips.json, not the move linkage. */
    const mc23 = await clips.moveClips(23);
    check('moveClips(23) is null (system motion)', mc23 === null, 'ground reversal 23 is not a CAM move');
    const nm23 = await clips.nonmoveClips(23);
    check('nonmoveClips(23)', nm23 !== null, nm23 ? JSON.stringify(nm23).slice(0, 120) : 'null');
    check('linkage moves', clips.status().linkageMoves === 8167, `${clips.status().linkageMoves}`);
    const mcMissing = await clips.moveClips(999999);
    check('moveClips unknown move is null', mcMissing === null, 'no throw');
    /* Load + validate the 3 sampled clips. */
    for (const hash of ['05F95E44A08C8A1B', '07367460054423B8', 'FE26CC6000052564']) {
      const rec = await clips.loadClipAnim(hash);
      const pct = rec.tracks.total ? (100 * rec.tracks.named / rec.tracks.total) : 0;
      check(`loadClipAnim ${hash}`,
        rec.ok === true && rec.finite === true && pct >= 95 && rec.tracks.unnamed.length <= 1,
        `${rec.move_name} frames=${rec.frames} tracks=${rec.tracks.named}/${rec.tracks.total} named (${pct.toFixed(1)}%) unnamed=${rec.tracks.unnamed.length}`);
    }
    const seam = clips.toBannonClip(null);
    check('toBannonClip seam', seam.ok === false && seam.reason === 'retarget-pending', seam.reason);
  }

  /* ---- Island content + patches ---- */
  section('Island content brick (PR #226 + #196 patch application)');
  {
    const W = loadBricks(['BANNON_ISLAND_CONTENT.html', 'BANNON_SDB2K26.html'], { stubIsland: true });
    const isl = W.BANNON_ISLAND_CONTENT;
    const ok = await isl.ensure();
    check('ensure', ok === true, 'island.json + island/*.json loaded');
    const st = isl.status();
    check('all 6 island files loaded', st.filesLoaded.length === 6 && st.filesMissing.length === 0,
      st.filesLoaded.join(', '));
    check('stories', st.stories === 16, `${st.stories}`);
    check('characters', st.characters === 40, `${st.characters}`);
    check('counts named_characters', st.counts && st.counts.named_characters === 32,
      `32 Play_-named (of 40 entries)`);
    check('counts dcs_play_lines', st.counts && st.counts.dcs_play_lines === 3021,
      `${st.counts && st.counts.dcs_play_lines}`);
    const q101 = isl.quest('101A');
    check('101A faction is tradition', q101 !== null && q101.faction === 'tradition',
      q101 ? `faction=${q101.faction}` : 'null');
    const punk = isl.character('312');
    check('character(312) CM Punk', punk !== null && punk.name === 'CM Punk', punk ? punk.name : 'null');
    check('character(2000) is the player', isl.character('2000') !== null && isl.character('2000').name.indexOf('Player') === 0,
      isl.character('2000') ? isl.character('2000').name : 'null');
    check('island brick detected', st.islandBrick === true, 'stub #196 brick present');
    /* Patches onto the stub #196 brick. */
    const rep1 = isl.applyPatches();
    const npcCount = W.BANNON_GODWITHIN_ISLAND.data.npcs.length;
    const q101Live = W.BANNON_GODWITHIN_ISLAND.data.quests.find((q) => q.id === '101A');
    check('patch: 101A faction corrected', q101Live.faction === 'tradition',
      `live table now ${q101Live.faction}`);
    check('patch: 101A evidence attached', typeof q101Live.factionEvidence === 'string',
      (q101Live.factionEvidence || '').slice(0, 40));
    check('patch: DCS metadata attached', q101Live.dcs && q101Live.dcs.play_lines === 180,
      q101Live.dcs ? `play_lines=${q101Live.dcs.play_lines}` : 'missing');
    /* 40 characters - 1 player (2000) - 1 Becky dup - 1 Dolores Hex dup = 37. */
    check('patch: NPCs extended', npcCount === 2 + 37, `${npcCount} NPCs (2 stub + 37 decoded)`);
    check('patch report', rep1.applied.length === 4,
      `applied: ${rep1.applied.join('; ')}`);
    check('patch report NPC count', rep1.applied.indexOf('npcs-extended-+37') !== -1, 'npcs-extended-+37');
    const rep2 = isl.applyPatches();
    check('patches idempotent', rep2.applied.length === 0, `second run applied ${rep2.applied.length}`);
    /* Dialogue via the co-loaded SDB brick. */
    const dlg = await isl.dialogue(881253);
    check('dialogue(881253) via SDB brick', dlg.ok === true && dlg.text === '...do I have to wrestle to learn what that trial is?',
      JSON.stringify(dlg.text));
    const dlgMissing = await isl.dialogue(1);
    check('dialogue unknown id', dlgMissing.ok === false && dlgMissing.reason === 'id-not-found', dlgMissing.reason);
  }

  /* ---- Island without the #196 brick ---- */
  section('Island brick without #196 present');
  {
    const W = loadBricks(['BANNON_ISLAND_CONTENT.html']);
    const isl = W.BANNON_ISLAND_CONTENT;
    await isl.ensure();
    const rep = isl.applyPatches();
    check('applyPatches reports island-brick-missing',
      rep.applied.length === 0 && rep.skipped.indexOf('island-brick-missing') !== -1,
      rep.skipped.join(', '));
    const dlg = await isl.dialogue(881253);
    check('dialogue without SDB brick', dlg.ok === false && dlg.reason === 'sdb-brick-missing', dlg.reason);
  }

  /* ---- Missing-data run: every fetch 404s ---- */
  section('Missing-data run (all fetches 404)');
  {
    const W = loadBricks(
      ['BANNON_SDB2K26.html', 'BANNON_CAW2K26_PARTS.html', 'BANNON_CLIPS2K26.html', 'BANNON_ISLAND_CONTENT.html'],
      { all404: true });
    let threw = null;
    try {
      const sdbOk = await W.BANNON_SDB2K26.ensureAll();
      const partsOk = await W.BANNON_CAW2K26_PARTS.ensure();
      const clipsOk = await W.BANNON_CLIPS2K26.ensure();
      const islOk = await W.BANNON_ISLAND_CONTENT.ensure();
      check('SDB ensureAll false', sdbOk === false, 'clean false');
      check('parts ensure false', partsOk === false, 'clean false');
      check('clips ensure false', clipsOk === false, 'clean false');
      check('island ensure false', islOk === false, 'clean false');
      check('SDB get null', W.BANNON_SDB2K26.get(1347023978) === null, 'null, not throw');
      check('parts categories []', W.BANNON_CAW2K26_PARTS.categories().length === 0, 'empty, not throw');
      check('clips landed []', W.BANNON_CLIPS2K26.landedClips().length === 0, 'empty, not throw');
      check('island stories []', W.BANNON_ISLAND_CONTENT.stories().length === 0, 'empty, not throw');
      const rep = W.BANNON_ISLAND_CONTENT.applyPatches();
      check('island patches skip cleanly', rep.applied.length === 0, rep.skipped.join(', '));
    } catch (e) { threw = e; }
    check('no exceptions on missing data', threw === null, threw ? String(threw) : 'none thrown');
  }

  /* ---- Kill switches ---- */
  section('Kill switches');
  {
    const W = loadBricks(['BANNON_SDB2K26.html', 'BANNON_CAW2K26_PARTS.html', 'BANNON_CLIPS2K26.html', 'BANNON_ISLAND_CONTENT.html']);
    W.BANNON_SDB2K26_ENABLED = false;
    W.BANNON_CAW2K26_PARTS_ENABLED = false;
    W.BANNON_CLIPS2K26_ENABLED = false;
    W.BANNON_ISLAND_CONTENT_ENABLED = false;
    const results = await Promise.all([
      W.BANNON_SDB2K26.ensureAll(),
      W.BANNON_CAW2K26_PARTS.ensure(),
      W.BANNON_CLIPS2K26.ensure(),
      W.BANNON_ISLAND_CONTENT.ensure(),
    ]);
    check('all four stay inert when disabled', results.every((r) => r === false),
      `ensure results: ${results.join(', ')}`);
  }

  console.log(`\n${passed} passed, ${failed} failed.`);
  if (failed) { console.log('failures: ' + failures.join(', ')); process.exit(1); }
}

main().catch((e) => { console.error('HARNESS CRASH:', e); process.exit(1); });
