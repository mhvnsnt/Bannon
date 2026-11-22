// harness.cjs — node tests for the pull-nm-2k19 bricks (logic + data wiring).
// Loads BANNON_CUSTOMIZE_NM_2K19.html + BANNON_CLIPS_NM_2K19.html in a vm
// sandbox with a fake fetch backed by the local payload (data/) + stage
// files. No network, no browser. Run: node harness.cjs
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const WORK = path.dirname(__dirname);
const DATA = path.join(WORK, 'data');
const STAGE = path.join(WORK, 'stage');

// Map repo-relative fetch URLs to local files.
const FILEMAP = {
  'assets/creation/nm-2k19-caw-parts.json': 'data/assets/creation/nm-2k19-caw-parts.json',
  'assets/creation/nm-2k19-slots.json': 'data/assets/creation/nm-2k19-slots.json',
  'assets/creation/nomercy-mesh-pool-index.json': 'stage/bannon-assets_creation_nomercy-mesh-pool-index.json',
  'assets/creation/nm-default-costumes.json': 'data/assets/creation/nm-default-costumes.json',
  'assets/moves/nm/clips-manifest.json': 'data/assets/moves/nm/clips-manifest.json',
  'assets/moves/wmxix-clip-index.json': 'stage/bannon-assets_moves_wmxix-clip-index.json',
  'assets/moves/wmxix/clips.json': 'stage/bannon-assets_moves_wmxix_clips.json',
  'assets/moves/wmxix/ringmotion-moves-provisional.json': 'data/assets/moves/wmxix/ringmotion-moves-provisional.json',
  'assets/moves/2k19/motion-manifest.json': 'data/assets/moves/2k19/motion-manifest.json',
  'assets/moves/no-mercy/clips/NM_ANKLE_LOCK_P1.json': 'stage/assets_moves_no-mercy_clips_NM_ANKLE_LOCK_P1.json',
  'assets/moves/clips/AKI_ANGLE_SLAM_P1.json': 'stage/assets_moves_clips_AKI_ANGLE_SLAM_P1.json',
  'assets/moves/wmxix-samples/a001_0a.json': 'stage/src/western-heart/teardown/wmxix/animations/a001_0a.json',
  'assets/moves/wmxix-samples/testbed/anim_idle.json': 'data/assets/moves/wmxix-samples/testbed/anim_idle.json',
};

function fakeFetch(url){
  const rel = FILEMAP[url];
  if (!rel) return Promise.resolve({ ok: false, json: () => Promise.resolve(null) });
  try{
    const raw = fs.readFileSync(path.join(WORK, rel), 'utf8');
    return Promise.resolve({ ok: true, json: () => Promise.resolve(JSON.parse(raw)) });
  }catch(e){
    return Promise.resolve({ ok: false, json: () => Promise.resolve(null) });
  }
}

function loadBrick(sandbox, file){
  const html = fs.readFileSync(path.join(WORK, 'src', file), 'utf8');
  const m = html.match(/<script>([\s\S]*?)<\/script>/);
  if (!m) throw new Error('no <script> in ' + file);
  vm.runInContext(m[1], sandbox, { filename: file });
}

function makeSandbox(withEngine){
  const sandbox = {
    window: {}, console, setTimeout, clearTimeout,
    fetch: fakeFetch,
    requestIdleCallback: undefined,
  };
  sandbox.window.console = console;
  sandbox.window.fetch = fakeFetch;
  sandbox.window.setTimeout = setTimeout;
  vm.createContext(sandbox);
  // window === global in the sandbox (bricks use window.X and bare fetch)
  sandbox.window.window = sandbox.window;
  if (withEngine){
    // Minimal v1.1.0 engine stub: catalog + slots + loadData + registerProvider.
    const engine = {
      enabled: true, version: '1.1.0-stub',
      catalog: { parts: [
        { cat: 'BODY_TYPE', cas_id: 'cas_body_type_00000', name: 'Body Type 001' },
      ] },
      catalogSource: 'named',
      slots: { slots: { HAIR: { kind: 'mesh', meshes: ['M_Hair'], s: 'body', v: 'head', t: 'hair', status: 'mechanism' } } },
      _providers: {},
      loadData: function(){ return Promise.resolve({ ok: true }); },
      registerProvider: function(kind, provider){
        if (!kind || !provider) return false;
        (this._providers[kind] = this._providers[kind] || []).push(provider);
        return true;
      },
    };
    sandbox.window.BANNON_CUSTOMIZE = engine;
  }
  return sandbox;
}

let pass = 0, fail = 0;
function check(name, cond, extra){
  if (cond){ pass++; console.log('  PASS ' + name); }
  else { fail++; console.log('  FAIL ' + name + (extra ? ' :: ' + extra : '')); }
}

async function main(){
  console.log('== CUSTOMIZE brick: engine ABSENT (honest no-op) ==');
  {
    const sb = makeSandbox(false);
    loadBrick(sb, 'BANNON_CUSTOMIZE_NM_2K19.html');
    const B = sb.window.BANNON_CUSTOMIZE_NM_2K19;
    check('brick installs', !!B && B.VERSION === '1.0.0');
    check('status engine not-landed', B.status().engine === 'not-landed', JSON.stringify(B.status()));
    const ok = await B.ensure();
    check('ensure loads data without engine', ok === true);
    const st = B.status();
    check('catalog loaded (3043 parts)', st.counts.catalogParts === 3043, String(st.counts.catalogParts));
    check('slots loaded (32 cats)', st.counts.slotCategories === 32, String(st.counts.slotCategories));
    check('mesh pool loaded (3570)', st.counts.meshPoolEntries === 3570, String(st.counts.meshPoolEntries));
    check('providers NOT registered without engine', st.providersRegistered === false);
    check('catalog NOT merged without engine', st.catalogMerged === false);
    const hair = B.listParts('NM_HAIR', {});
    check('listParts NM_HAIR returns 4', hair.total === 4, String(hair.total));
    const found = B.searchParts('arm drag', 5);
    check('searchParts finds nothing for a move name (parts only)', found.length === 0);
    const ring = B.searchParts('ring attire', 5);
    check('searchParts finds NM ring attire options', ring.length > 0);
    const cats = B.listCategories();
    check('listCategories returns 32', cats.length === 32, String(cats.length));
    const costumes = await B.ensureCostumes();
    check('costumes load (260)', Array.isArray(costumes) && costumes.length === 260, String(costumes && costumes.length));
    check('costumeBySlot(0) returns attires', B.costumeBySlot(0).length > 0);
    check('applyCostume honest no-op', B.applyCostume().ok === false && B.applyCostume().reason === 'costume-not-appliable');
    const p = B.getPart('nm_ring_attire_000');
    check('getPart finds an NM part', !!p && p.cat === 'NM_RING_ATTIRE');
    check('getPart unknown -> null', B.getPart('nope') === null);
  }

  console.log('== CUSTOMIZE brick: engine PRESENT (merge + providers) ==');
  {
    const sb = makeSandbox(true);
    loadBrick(sb, 'BANNON_CUSTOMIZE_NM_2K19.html');
    const B = sb.window.BANNON_CUSTOMIZE_NM_2K19;
    const E = sb.window.BANNON_CUSTOMIZE;
    await B.ensure();
    // merge is async (loadData().then) — wait a tick
    await new Promise((r) => setTimeout(r, 50));
    const st = B.status();
    check('status engine landed', st.engine === 'landed');
    check('providers registered', st.providersRegistered === true);
    check('catalog merged', st.catalogMerged === true);
    check('2K26 part preserved + 3043 appended',
      E.catalog.parts.length === 3044 && E.catalog.parts[0].cas_id === 'cas_body_type_00000',
      String(E.catalog.parts.length));
    check('2K26 HAIR slot NOT overwritten',
      E.slots.slots.HAIR && E.slots.slots.HAIR.kind === 'mesh' && E.slots.slots.HAIR.status === 'mechanism');
    check('NM slot added', !!E.slots.slots.NM_RING_ATTIRE && E.slots.slots.NM_RING_ATTIRE.status === 'catalog-only');
    check('WMXIX slot added', !!E.slots.slots.WMXIX_FACE);
    check('K19 slot added', !!E.slots.slots.K19_TEXTURE);
    const partsProv = E._providers.parts[0];
    const items = partsProv.list();
    check('parts provider lists catalog + mesh pool (>6000)',
      items.length > 6000, String(items.length));
    const hairProv = E._providers.hair[0];
    const hairItems = hairProv.list();
    check('hair provider lists hair subset only',
      hairItems.length > 0 && hairItems.every((it) => it.cat === 'NM_HAIR' || it.cat === 'NM_FRONT_HAIR' || it.cat === 'NM_FACIAL_HAIR' || it.cat === 'WMXIX_HAIR' || (it.cat === 'K19_TEXTURE' && /hair|dye/.test(it.id))),
      String(hairItems.length));
    const r1 = partsProv.apply(null, 'nm_ring_attire_000');
    check('apply NM menu option -> no-geometry', r1.ok === false && r1.reason === 'no-geometry', JSON.stringify(r1));
    const r2 = partsProv.apply(null, 'wmxix_man_00000');
    check('apply WMXIX YMG part -> ymg-decode-pending', r2.ok === false && r2.reason === 'ymg-decode-pending', JSON.stringify(r2));
    const r3 = partsProv.apply(null, 'k19_head');
    check('apply 2K19 texture slot -> texture-only-no-mesh', r3.ok === false && r3.reason === 'texture-only-no-mesh', JSON.stringify(r3));
    const r4 = partsProv.apply(null, 'nm-mesh-1c');
    check('apply NM mesh -> obj-needs-glb-conversion', r4.ok === false && r4.reason === 'obj-needs-glb-conversion', JSON.stringify(r4));
    const r5 = partsProv.apply(null, 'does-not-exist');
    check('apply unknown -> no-such-part', r5.ok === false && r5.reason === 'no-such-part');
    // idempotent re-run: brick re-install is a no-op
    loadBrick(sb, 'BANNON_CUSTOMIZE_NM_2K19.html');
    check('brick re-run is idempotent', sb.window.BANNON_CUSTOMIZE_NM_2K19 === B);
    // second ensure does not double-merge
    await B.ensure();
    await new Promise((r) => setTimeout(r, 50));
    check('no double-merge on re-ensure', E.catalog.parts.length === 3044, String(E.catalog.parts.length));
  }

  console.log('== CUSTOMIZE brick: kill switch ==');
  {
    const sb = makeSandbox(true);
    sb.window.BANNON_CUSTOMIZE_NM_2K19_ENABLED = false;
    loadBrick(sb, 'BANNON_CUSTOMIZE_NM_2K19.html');
    const B = sb.window.BANNON_CUSTOMIZE_NM_2K19;
    check('disabled status', B.status().engine === 'disabled' && B.status().enabled === false);
    check('disabled ensure -> false', (await B.ensure()) === false);
  }

  console.log('== CLIPS brick ==');
  {
    const sb = makeSandbox(false);
    loadBrick(sb, 'BANNON_CLIPS_NM_2K19.html');
    const C = sb.window.BANNON_CLIPS_NM_2K19;
    check('brick installs', !!C && C.VERSION === '1.0.0');
    const ok = await C.ensure();
    check('ensure loads manifests', ok === true);
    const st = C.status();
    check('NM counts (5787/545)', st.nm && st.nm.clips === 5787 && st.nm.converted === 545, JSON.stringify(st.nm));
    check('NM pack pending', st.nmPackStatus === 'pending');
    check('WMXIX ring 170', st.wmxixRingClips === 170, String(st.wmxixRingClips));
    check('2K19 motions 1000', st.k19Motions === 1000, String(st.k19Motions));
    check('loadable samples 11', st.wmxixLoadableSamples === 11);
    // Arm Drag: moves-enriched anim_file_id 0x33a9 -> NM_33A9
    const armDrag = C.nmClipById('NM_33A9');
    check('nmClipById NM_33A9 (Arm Drag)', !!armDrag && armDrag.file_id === '0x33a9', JSON.stringify(armDrag && armDrag.file_id));
    check('Arm Drag clip carries move names',
      !!armDrag && armDrag.moves.some((m) => m.name === 'Arm Drag'));
    const byMove = C.nmClipsForMove('Arm Drag');
    check('nmClipsForMove Arm Drag finds clips', byMove.length >= 1, String(byMove.length));
    check('nmConverted returns 545', C.nmConverted().length === 545, String(C.nmConverted().length));
    check('nmUnconvertedCount 5242', C.nmUnconvertedCount() === 5242, String(C.nmUnconvertedCount()));
    const ankleRec = await C.loadClipAnim('NM_3FAC'); // NM_ANKLE_LOCK_P1
    check('loadClipAnim converted NM clip ok', ankleRec.ok === true && !!ankleRec.clip, ankleRec.reason || '');
    const seam = C.toBannonClip(ankleRec);
    check('toBannonClip converted NM -> ok', seam.ok === true);
    const akiRec = await C.loadClipAnim('NM_381C'); // AKI_ANGLE_SLAM_P1 (sibling lane)
    check('loadClipAnim sibling AKI clip ok', akiRec.ok === true && !!akiRec.clip, akiRec.reason || '');
    const unconv = C.nmClips().find((e) => !e.converted);
    const unconvRec = await C.loadClipAnim(unconv.clip_id);
    check('loadClipAnim unconverted -> not-converted', unconvRec.ok === false && unconvRec.reason === 'not-converted', unconvRec.reason || '');
    check('toBannonClip unconverted -> no-clip', C.toBannonClip(unconvRec).ok === false);
    // WMXIX ringmotion
    const ring = C.wmxixRingClipById('ML-A000-0A');
    check('wmxixRingClipById ML-A000-0A', !!ring && ring.source_file.indexOf('a000_0a.json') >= 0);
    const idleRec = await C.loadClipAnim('ML-A000-0A');
    check('loadClipAnim loadable WMXIX sample ok', idleRec.ok === true && !!idleRec.clip, idleRec.reason || '');
    check('toBannonClip WMXIX -> retarget-pending', C.toBannonClip(idleRec).reason === 'retarget-pending');
    const refRec = await C.loadClipAnim('ML-A');
    check('loadClipAnim non-sample ringmotion -> referenced-not-copied', refRec.ok === false && refRec.reason === 'referenced-not-copied', refRec.reason || '');
    const gp = await C.wmxixGameplayClipById('WMXIX_0101_00A');
    check('gameplay registry loads (1905)', !!gp && gp.motion_id === '0101', JSON.stringify(gp && gp.motion_id));
    const gpRec = await C.loadClipAnim('WMXIX_0101_00A');
    check('loadClipAnim gameplay -> referenced-not-copied', gpRec.ok === false && gpRec.reason === 'referenced-not-copied', gpRec.reason || '');
    const moves = await C.wmxixProvisionalMoves();
    check('provisional moves flagged', !!moves && moves.provisional === true && moves.moves.length === 169, String(moves && moves.moves.length));
    // 2K19
    const k19 = C.k19MotionById('C352');
    check('k19MotionById C352', !!k19 && k19.size_bytes === 17024, JSON.stringify(k19 && k19.size_bytes));
    const k19Rec = await C.loadClipAnim('C352');
    check('loadClipAnim 2K19 -> yanm-keyframes-pending', k19Rec.ok === false && k19Rec.reason === 'yanm-keyframes-pending', k19Rec.reason || '');
    const empty = C.k19Motions().find((e) => e.status === 'empty');
    const emptyRec = await C.loadClipAnim(empty.motion_id);
    check('loadClipAnim empty 2K19 -> empty-file', emptyRec.ok === false && emptyRec.reason === 'empty-file', emptyRec.reason || '');
    const nope = await C.loadClipAnim('NOPE_1234');
    check('loadClipAnim unknown -> no-such-clip', nope.ok === false && nope.reason === 'no-such-clip');
    check('wmxixLoadableFile maps testbed', C.wmxixLoadableFile('a000_0a') === 'assets/moves/wmxix-samples/testbed/anim_idle.json');
    check('wmxixLoadableFile unknown -> null', C.wmxixLoadableFile('zzz') === null);
  }

  console.log('== CLIPS brick: kill switch ==');
  {
    const sb = makeSandbox(false);
    sb.window.BANNON_CLIPS_NM_2K19_ENABLED = false;
    loadBrick(sb, 'BANNON_CLIPS_NM_2K19.html');
    const C = sb.window.BANNON_CLIPS_NM_2K19;
    check('disabled ensure -> false', (await C.ensure()) === false);
    check('disabled status', C.status().enabled === false);
  }

  console.log(`\n${pass} passed, ${fail} failed`);
  process.exit(fail ? 1 : 0);
}

main().catch((e) => { console.error('HARNESS CRASH', e); process.exit(2); });
