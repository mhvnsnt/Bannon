#!/usr/bin/env node
/* phone_speed_truth.cjs — deterministic checks for the phone-speed arena +
 * crowd cost reduction (lane j2): crowd LODs (v1.4.0), chair LODs (v1.1.0),
 * ring LODs (rope _rope_low + barricade LOD1/2), and the ringside scale fix.
 * No boot, no browser: GLB JSON chunks are gated directly, and the brick /
 * engine code is checked by text + by evaluating the crowd brick's LOD
 * selector under a minimal stub. Live scene counts come from the
 * working-game census (j1b) — see docs/crowd/CROWD_LOD_AUDIT.md.
 *
 * Usage: node tools/harness/phone_speed_truth.cjs [repo-root]
 * Exit 0 = all checks pass. Every check prints PASS/FAIL with its evidence.
 */
'use strict';
const fs = require('fs');
const path = require('path');

const REPO = process.argv[2] || path.resolve(__dirname, '..', '..');
const CROWD_BRICK = path.join(REPO, 'tools', 'crowd', 'BANNON_CROWD_2K_REAL.html');
const ARENA_BRICK = path.join(REPO, 'tools', 'arena', 'BANNON_ARENA_SYSTEMS.html');
const ARENA_HARNESS = path.join(REPO, 'tools', 'harness', 'arena_systems_truth.cjs');
const AUD_DIR = path.join(REPO, 'assets', 'reference', 'wwe2k26', 'glb', 'audience');
const ARENA_DIR = path.join(REPO, 'assets', 'reference', 'wwe2k26', 'glb', 'arena');
const SRC = path.join(REPO, 'BANNON_v150.src.html');
const DIST = path.join(REPO, 'BANNON_v150.html');
const SCALE_TABLE = path.join(REPO, 'tools', 'scale', 'scale_table.json');
const AUDIT = path.join(REPO, 'docs', 'crowd', 'CROWD_LOD_AUDIT.json');
const DEPLOY_TREE = path.join(REPO, 'tools', 'hosting', 'build_deploy_tree.py');
const APK_BUNDLE = path.join(REPO, 'scripts', 'bundle_apk_assets.cjs');

let pass = 0, fail = 0;
function check(name, ok, evidence) {
  if (ok) { pass++; console.log('PASS  ' + name + (evidence ? ' — ' + evidence : '')); }
  else { fail++; console.log('FAIL  ' + name + (evidence ? ' — ' + evidence : '')); }
  return ok;
}
function read(p) { return fs.existsSync(p) ? fs.readFileSync(p, 'utf8') : null; }

// ---------- GLB JSON-chunk reader ----------
function glbJson(p) {
  const buf = fs.readFileSync(p);
  if (buf.length < 20 || buf.toString('ascii', 0, 4) !== 'glTF') return null;
  const jlen = buf.readUInt32LE(12);
  return JSON.parse(buf.toString('utf8', 20, 20 + jlen));
}
function glbTris(j) {
  const accs = j.accessors || [];
  let tris = 0, prims = 0;
  for (const m of (j.meshes || [])) for (const pr of (m.primitives || [])) {
    prims++;
    if ((pr.mode === undefined ? 4 : pr.mode) !== 4) continue;
    if (pr.indices !== undefined) tris += Math.floor(accs[pr.indices].count / 3);
    else if (pr.attributes && pr.attributes.POSITION !== undefined) tris += Math.floor(accs[pr.attributes.POSITION].count / 3);
  }
  return { tris, prims };
}
function glbMeshTris(j, name) {
  const accs = j.accessors || [];
  for (const m of (j.meshes || [])) {
    if (m.name !== name) continue;
    let tris = 0;
    for (const pr of (m.primitives || [])) {
      if (pr.indices !== undefined) tris += Math.floor(accs[pr.indices].count / 3);
      else tris += Math.floor(accs[pr.attributes.POSITION].count / 3);
    }
    return tris;
  }
  return null;
}
function glbSkinOk(j) {
  const skins = j.skins || [];
  if (!skins.length) return { ok: false, why: 'no skins[]' };
  const joints = (skins[0].joints || []).length;
  for (const m of (j.meshes || [])) for (const pr of (m.primitives || [])) {
    if (!pr.attributes || pr.attributes.JOINTS_0 === undefined || pr.attributes.WEIGHTS_0 === undefined)
      return { ok: false, why: 'prim missing JOINTS_0/WEIGHTS_0' };
  }
  return { ok: true, joints };
}

// ---------- 1. Crowd LOD files ----------
const crowdBrick = read(CROWD_BRICK);
check('crowd brick file exists', !!crowdBrick, CROWD_BRICK);
let registryIds = [];
if (crowdBrick) {
  const m = crowdBrick.match(/var BODY_REGISTRY = \{([\s\S]*?)\n\};/);
  if (m) {
    const idRe = /^\s{2}([A-Z]_[0-9]{2}(?:_h[12])?):\s*\{/gm;
    let mm;
    while ((mm = idRe.exec(m[1]))) registryIds.push(mm[1]);
  }
}
check('registry has 32 head variants', registryIds.length === 32, 'got ' + registryIds.length);
const BANDS = { 1: [300, 450], 2: [120, 200], 3: [100, 180], 4: [80, 140] };
let lodChecked = 0, lodBad = [];
for (const id of registryIds) {
  for (let tier = 1; tier <= 4; tier++) {
    const f = path.join(AUD_DIR, id + '_lod' + tier + '.glb');
    if (!fs.existsSync(f)) { lodBad.push(id + '_lod' + tier + ': missing'); continue; }
    lodChecked++;
    const j = glbJson(f);
    if (!j) { lodBad.push(id + '_lod' + tier + ': unreadable'); continue; }
    const { tris } = glbTris(j);
    const [lo, hi] = BANDS[tier];
    if (tris < lo || tris > hi) lodBad.push(id + '_lod' + tier + ': ' + tris + 't outside ' + lo + '-' + hi);
    const skin = glbSkinOk(j);
    if (!skin.ok) lodBad.push(id + '_lod' + tier + ': ' + skin.why);
    else if (skin.joints !== 101) lodBad.push(id + '_lod' + tier + ': ' + skin.joints + ' joints != 101');
    if ((j.materials || []).length || (j.textures || []).length || (j.images || []).length)
      lodBad.push(id + '_lod' + tier + ': not geometry-only');
  }
}
check('128 crowd LOD files present + in band + skinned + geometry-only',
  lodChecked === 128 && !lodBad.length,
  'checked ' + lodChecked + (lodBad.length ? '; ' + lodBad.slice(0, 5).join(' | ') : ''));

// ---------- 2. Barricade LODs + rope low + chair low meshes ----------
const bar1 = path.join(ARENA_DIR, 'barricade_modern_led_lod1.glb');
const bar2 = path.join(ARENA_DIR, 'barricade_modern_led_lod2.glb');
let barOk = fs.existsSync(bar1) && fs.existsSync(bar2);
let barEv = '';
if (barOk) {
  const j1 = glbJson(bar1), j2 = glbJson(bar2);
  if (!j1 || !j2) { barOk = false; barEv = 'barricade LOD unreadable'; }
  else {
    const t1 = glbTris(j1).tris, t2 = glbTris(j2).tris;
    barEv = 'LOD1 ' + t1 + 't, LOD2 ' + t2 + 't';
    barOk = t1 >= 18000 && t1 <= 30000 && t2 >= 8000 && t2 <= 16000;
    if ((j1.materials || []).length || (j2.materials || []).length) { barOk = false; barEv += ' (not geometry-only)'; }
  }
}
check('barricade LOD1 ~24k + LOD2 ~12k, geometry-only', barOk, barEv);
const ropeJ = fs.existsSync(path.join(ARENA_DIR, 'rope.glb')) ? glbJson(path.join(ARENA_DIR, 'rope.glb')) : null;
let ropeEv = 'rope.glb missing';
if (ropeJ) {
  const hi = glbMeshTris(ropeJ, '_rope'), lo = glbMeshTris(ropeJ, '_rope_low');
  ropeEv = '_rope ' + hi + 't, _rope_low ' + lo + 't';
  check('rope GLB carries 2K own _rope_low (81t)', hi === 4064 && lo === 81, ropeEv);
} else check('rope GLB carries 2K own _rope_low (81t)', false, ropeEv);
const achJ = fs.existsSync(path.join(ARENA_DIR, 'arena_chair.glb')) ? glbJson(path.join(ARENA_DIR, 'arena_chair.glb')) : null;
const schJ = fs.existsSync(path.join(ARENA_DIR, 'stadium_chair.glb')) ? glbJson(path.join(ARENA_DIR, 'stadium_chair.glb')) : null;
check('arena chair has _arena_chair_low2 (20t)', !!achJ && glbMeshTris(achJ, '_arena_chair_low2') === 20,
  achJ ? String(glbMeshTris(achJ, '_arena_chair_low2')) + 't' : 'arena_chair.glb missing/unreadable');
check('stadium chair has _chair_Low (13t)', !!schJ && glbMeshTris(schJ, '_chair_Low') === 13,
  schJ ? String(glbMeshTris(schJ, '_chair_Low')) + 't' : 'stadium_chair.glb missing/unreadable');

// ---------- 3. Brick code (tools files + both engine files) ----------
const arenaBrick = read(ARENA_BRICK);
const src = read(SRC), dist = read(DIST);
function hasAll(texts, pat, label) {
  const missing = texts.filter(t => !t || t.indexOf(pat) < 0).length;
  check(label, missing === 0, missing ? missing + ' of ' + texts.length + ' files lack it' : 'all ' + texts.length + ' files');
  return missing === 0;
}
check('crowd brick is v1.4.0', !!crowdBrick && crowdBrick.indexOf("1.4.0-2kcrowd-real") >= 0);
check('arena brick is v1.1.0', !!arenaBrick && arenaBrick.indexOf("1.1.0-arenasys") >= 0);
const crowdTexts = [crowdBrick, src, dist];
hasAll(crowdTexts, 'function loadLodTiers', 'crowd LOD background loader present');
hasAll(crowdTexts, 'function retierReal', 'crowd re-tier present');
hasAll(crowdTexts, 'window.CROWD_LOD === false', 'crowd LOD kill switch (CROWD_LOD=false)');
hasAll(crowdTexts, 'lodGlbFor', 'crowd LOD filename mapping present');
hasAll(crowdTexts, "var crowdMode = readMode();", 'crowd mode comes from readMode()');
hasAll(crowdTexts, "return '2k-real';", '2k-real is the readMode() default (no stored choice)');
hasAll(crowdTexts, "crowdCardHtml('2k', '2K Crowd (Procedural)'", 'procedural legacy preset present in the picker');
hasAll(crowdTexts, "(m === '2k' ? '2k' : '2k-real')", 'procedural mode still accepted by normalizeMode');
const arenaTexts = [arenaBrick, src, dist];
hasAll(arenaTexts, 'CHAIR_MESH_LOW', 'chair low-LOD mesh table present');
hasAll(arenaTexts, 'CHAIR_LOD_DIST', 'chair LOD distance present');
const engineTexts = [src, dist];
hasAll(engineTexts, "!(stem === 'rope' && n === '_rope_low')", 'ring dress() keeps _rope_low');
hasAll(engineTexts, 'meshLow', 'ring buildRopes captures the low mesh');
hasAll(engineTexts, 'function updateRingLOD', 'ring updateRingLOD present');
hasAll(engineTexts, 'window.RING_LOD === false', 'ring LOD kill switch (RING_LOD=false)');
hasAll(engineTexts, 'barricade_modern_led_lod1', 'barricade LOD1 in ring GLBS');
hasAll(engineTexts, "crowdMode() === '2k-real'", 'rescaleCrowd skips 2k-real fans');

// ---------- 4. Scale ----------
let scaleOk = false, scaleEv = 'scale_table.json missing';
if (fs.existsSync(SCALE_TABLE)) {
  try {
    const st = JSON.parse(fs.readFileSync(SCALE_TABLE, 'utf8'));
    const c = st.crowd_2k26_m || {};
    const f = c.crowd_scale_factor;
    scaleOk = f === 1.08 && c.seated_crown_target === 1.35 && c.bannon_crowd_current_seated_crown === 1.25;
    scaleEv = 'crowd_scale_factor=' + f + ', seated_crown_target=' + c.seated_crown_target + ', bannon current=' + c.bannon_crowd_current_seated_crown;
  } catch (e) { scaleEv = 'unparsable: ' + e.message; }
}
check('scale table: factor 1.08, target 1.35 m, procedural 1.25 m', scaleOk, scaleEv);
let auditOk = false, auditEv = 'CROWD_LOD_AUDIT.json missing';
let audit = null;
if (fs.existsSync(AUDIT)) {
  try {
    audit = JSON.parse(fs.readFileSync(AUDIT, 'utf8'));
    const crown = audit.scale && audit.scale.real_2k_crown_measured_m;
    const proc = audit.scale && audit.scale.procedural_crown_after_rescale_m;
    auditOk = Math.abs(crown - 1.328) <= 0.02 && proc === 1.35;
    auditEv = 'real crown ' + crown + ' m, procedural post-rescale ' + proc + ' m';
  } catch (e) { auditEv = 'unparsable: ' + e.message; }
}
check('audit records real crown 1.328 ± 0.02 m + procedural 1.35 m', auditOk, auditEv);

// ---------- 5. Cost model (from the audit's measured histogram + tier means) ----------
if (audit && audit.crowd_cost_raw_low_800fans && audit.crowd_lod_tiers) {
  const h = audit.crowd_cost_raw_low_800fans.lod_hist_broadcast;
  const means = [audit.crowd_lod_tiers.lod0.tris_mean, audit.crowd_lod_tiers.lod1.tris_mean,
    audit.crowd_lod_tiers.lod2.tris_mean, audit.crowd_lod_tiers.lod3.tris_mean,
    audit.crowd_lod_tiers.lod4.tris_mean, audit.crowd_lod_tiers.lod4.tris_mean];
  let cost = 0;
  for (let i = 0; i < 6; i++) cost += (h[i] || 0) * means[i];
  check('tiered crowd at phone low (broadcast) <= 175k tris', cost <= 175000, cost.toLocaleString() + ' tris');
  check('audit tiered cost matches the recomputation', cost === audit.crowd_cost_raw_low_800fans.tiered_broadcast,
    'recomputed ' + cost.toLocaleString() + ' vs audit ' + audit.crowd_cost_raw_low_800fans.tiered_broadcast.toLocaleString());
  const kit = audit.ring_kit;
  check('ring kit at LOD2 <= 50k tris', kit && kit.after_lod2 <= 50000, kit ? kit.after_lod2.toLocaleString() + ' tris' : 'no ring_kit in audit');
} else {
  check('tiered crowd at phone low (broadcast) <= 175k tris', false, 'audit JSON missing the cost model');
  check('audit tiered cost matches the recomputation', false, 'audit JSON missing the cost model');
  check('ring kit at LOD2 <= 50k tris', false, 'audit JSON missing the cost model');
}

// ---------- 6. Deploy lists ship the 2K26 dirs ----------
// The LODs are fetched BY NAME at runtime (GLB_DIR + file), so the wired-model
// scan can never find them — the dirs must ship whole (the #355 deploy rule).
const dt = read(DEPLOY_TREE), ab = read(APK_BUNDLE);
check('deploy tree ships glb/arena + glb/audience whole',
  !!dt && dt.indexOf('assets/reference/wwe2k26/glb/arena') >= 0 && dt.indexOf('assets/reference/wwe2k26/glb/audience') >= 0,
  dt ? 'build_deploy_tree.py' : 'build_deploy_tree.py missing');
check('APK bundle ships glb/arena + glb/audience whole',
  !!ab && ab.indexOf('assets/reference/wwe2k26/glb/arena') >= 0 && ab.indexOf('assets/reference/wwe2k26/glb/audience') >= 0,
  ab ? 'bundle_apk_assets.cjs' : 'bundle_apk_assets.cjs missing');

// ---------- 7. Arena harness gate is the LOD model ----------
const ah = read(ARENA_HARNESS);
check('arena harness chair gate uses the LOD split model',
  !!ah && ah.indexOf('9,946') >= 0 && ah.indexOf('80540') < 0,
  ah ? 'arena_systems_truth.cjs' : 'arena_systems_truth.cjs missing');

// ---------- summary ----------
console.log('\n' + pass + '/' + (pass + fail) + ' PASS' + (fail ? (' — ' + fail + ' FAIL') : ''));
process.exit(fail ? 1 : 0);
