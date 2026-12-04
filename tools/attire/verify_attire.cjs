// verify_attire.cjs — lane (j4c) verification for the BANNON_ATTIRE brick.
//   1. Syntax sweep: every <script> block of both STAGED engine files must
//      pass node --check (combat-lane pattern).
//   2. Math tests: the brick is loaded in a vm sandbox with REAL three
//      r128 (the engine's version) against a synthetic 2K26-style skeleton
//      built from the measured Sting rest data. Tests:
//        T1 twist: 60 deg forearm twist -> tw01 ~20 deg, tw02 ~40 deg.
//        T2 twist: pure flexion (non-twist axis) -> ~0 deg on tw joints.
//        T3 twist: 30 deg head twist -> H_Neck_tw ~15 deg.
//        T4 spring chain: segment lengths preserved; joints lag the parent.
//        T5 jiggle: driven nonzero under fast parent rotation, decays at rest.
//        T6 attire: TOXIN resolves STING jacket; remove hides + props; restore.
// Usage: node verify_attire.cjs [--sweep-only|--math-only]
// Exit 0 only when every enabled check passes.
const fs = require('fs');
const path = require('path');
const vm = require('vm');
const { execFileSync } = require('child_process');
const os = require('os');

const HERE = __dirname;
const WORK = path.join(HERE, '..');
const STAGE = path.join(WORK, 'stage');
const BRICK = path.join(HERE, 'BANNON_ATTIRE.js');
const THREE = require(path.join(HERE, '.three-test/node_modules/three/build/three.js'));

const onlySweep = process.argv.includes('--sweep-only');
const onlyMath = process.argv.includes('--math-only');
let failures = 0;
function check(name, ok, detail) {
  console.log((ok ? 'PASS' : 'FAIL') + ' ' + name + (detail !== undefined ? ' — ' + detail : ''));
  if (!ok) failures++;
}

/* ------------------------------------------------------------------ sweep */
/* In-process syntax check via vm.Script (compiles without executing) —
 * the per-block `node --check` spawn version took >3 min for 630 blocks
 * and died twice in daemon restarts. Results are appended to the sweep
 * log incrementally so a restart loses at most the current file. */
const SWEEP_LOG = path.join(WORK, 'evidence', 'sweep.log');
function sweepLog(line) {
  fs.mkdirSync(path.dirname(SWEEP_LOG), { recursive: true });
  fs.appendFileSync(SWEEP_LOG, line + '\n');
  console.log(line);
}
function sweepFile(file) {
  const text = fs.readFileSync(file, 'utf8');
  const re = /<script\b[^>]*>([\s\S]*?)<\/script>/gi;
  let m, total = 0, failed = 0, skipped = 0;
  const failures = [];
  const tmp = fs.mkdtempSync(path.join(os.tmpdir(), 'attire-mod-'));
  let modN = 0;
  while ((m = re.exec(text)) !== null) {
    const tag = m[0].slice(0, m[0].indexOf('>') + 1);
    if (/\bsrc\s*=/.test(tag)) { skipped++; continue; }
    const body = m[1];
    if (!body.trim()) { skipped++; continue; }
    total++;
    /* <script type="module"> allows top-level await — vm.Script (classic)
     * would false-fail it, so module blocks get node --check as .mjs. */
    if (/type\s*=\s*["']module["']/.test(tag)) {
      modN++;
      const f = path.join(tmp, 'mod' + modN + '.mjs');
      fs.writeFileSync(f, body);
      try { execFileSync('node', ['--check', f], { stdio: 'pipe' }); }
      catch (e) { failed++; failures.push('block #' + total + ' [module]: ' + String(e.stderr || e.message).split('\n')[0]); }
      continue;
    }
    try { new vm.Script(body, { filename: path.basename(file) + '#block' + total }); }
    catch (e) {
      failed++;
      failures.push('block #' + total + ': ' + String(e.message).split('\n')[0]);
    }
  }
  fs.rmSync(tmp, { recursive: true, force: true });
  failures.forEach((f) => sweepLog('  FAIL ' + path.basename(file) + ' ' + f));
  return { total, failed, skipped };
}

/* ------------------------------------------------------------- math setup */
function makeBone(name, pos) {
  const b = new THREE.Bone();
  b.name = name;
  if (pos) b.position.set(pos[0], pos[1], pos[2]);
  return b;
}
function buildSkeleton() {
  // Measured Sting rest data (bannon-sting-rig/out/sting_havoc89_rigged.glb).
  const root = new THREE.Group(); root.name = 'model-root';
  const hips = makeBone('J_Hips', [0, 1.0, 0]);
  const chest = makeBone('J_Chest', [0.3, 0, 0]);
  const neck = makeBone('J_Neck', [0.226, 0, 0]);
  const head = makeBone('J_Head', [0.135, 0, 0]);
  const neckTw = makeBone('H_Neck_tw', [0.067, 0, 0]);
  const clavL = makeBone('J_Clavicle_L', [0.1, 0.05, 0]);
  const shL = makeBone('J_Shoulder_L', [0.19, 0, 0]);
  const elL = makeBone('J_Elbow_L', [0.282, 0, 0]);
  const wrL = makeBone('J_Wrist_L', [0.281, 0, 0]);
  const tw01 = makeBone('H_Elbow_L_tw01', [0.097, 0, 0]);
  const tw02 = makeBone('H_Elbow_L_tw02', [0.192, 0, 0]);
  const pecJig = makeBone('H_Pec_Jig_L', [0.06, 0.088, -0.125]);
  // Hair chain hanging from the head: 3 joints, 0.09 m links.
  const h1 = makeBone('Hair_b01', [0, -0.09, 0]);
  const h2 = makeBone('Hair_b02', [0, -0.09, 0]);
  const h3 = makeBone('Hair_b03', [0, -0.09, 0]);
  root.add(hips);
  hips.add(chest);
  chest.add(neck); chest.add(clavL); chest.add(pecJig);
  neck.add(head); neck.add(neckTw);
  head.add(h1); h1.add(h2); h2.add(h3);
  clavL.add(shL); shL.add(elL); elL.add(wrL); elL.add(tw01); elL.add(tw02);
  root.updateMatrixWorld(true);
  return { root, hips, chest, neck, head, neckTw, clavL, shL, elL, wrL, tw01, tw02, pecJig, h1, h2, h3 };
}
function makeMesh(name) {
  // Minimal SkinnedMesh stand-in: the brick only needs name/visible/geometry/material.
  const m = new THREE.Mesh(new THREE.BufferGeometry(), new THREE.MeshBasicMaterial());
  m.name = name;
  return m;
}
function quatAngleDeg(q) {
  const w = Math.min(1, Math.abs(q.w));
  return 2 * Math.acos(w) * 180 / Math.PI;
}

function loadBrick() {
  const sandbox = {
    console, THREE,
    window: {},
    document: {
      readyState: 'complete',
      getElementById: () => null,
      createElement: () => ({ style: {}, addEventListener() {}, classList: { add() {}, remove() {} } }),
      addEventListener() {},
    },
    performance: { now: () => Date.now() },
    requestAnimationFrame: () => 0,
    setTimeout, clearTimeout,
    Fighter: { prototype: { update: function () {} } },
    _bindFighterGltf: function () {},
    _loopStep: function () {},
    fighters: [],
    scene: new THREE.Scene(),
    gameState: 'fight',
  };
  sandbox.window = sandbox; // window === global in the sandbox
  sandbox.window.scene = sandbox.scene;
  sandbox.window.addEventListener = () => {};
  vm.createContext(sandbox);
  const code = fs.readFileSync(BRICK, 'utf8');
  vm.runInContext(code, sandbox, { filename: 'BANNON_ATTIRE.js' });
  return sandbox;
}

/* ------------------------------------------------------------------- main */
if (!onlyMath) {
  for (const f of ['BANNON_v150.html', 'BANNON_v150.src.html']) {
    const r = sweepFile(path.join(STAGE, f));
    check('sweep ' + f, r.failed === 0, r.total + ' blocks, ' + r.failed + ' failed, ' + r.skipped + ' skipped');
  }
  // Brick appears exactly once per staged file (one <script> block).
  for (const f of ['BANNON_v150.html', 'BANNON_v150.src.html']) {
    const text = fs.readFileSync(path.join(STAGE, f), 'utf8');
    const n = (text.match(/window\.BANNON_ATTIRE = \{/g) || []).length;
    check('brick-once ' + f, n === 1, 'BANNON_ATTIRE assignments: ' + n);
  }
}

if (!onlySweep) {
  const sb = loadBrick();
  check('brick loads', !!sb.BANNON_ATTIRE && sb.BANNON_ATTIRE.version === '1.0.1',
    'version=' + (sb.BANNON_ATTIRE && sb.BANNON_ATTIRE.version));
  check('namespaces', !!sb.BANNON_SPRING && !!sb.BANNON_TWIST, 'SPRING + TWIST exposed');

  const S = buildSkeleton();
  const fighter = {
    isPlayer: true, x: -1, z: 0, opts: { name: 'TOXIN' },
    model: S.root,
  };
  // Garment meshes (as children of the model root, like GLTF skinned meshes).
  ['M_Body', 'M_Tights', 'M_Shoes', 'M_Head', 'M_Hair', 'M_Jacket', 'M_U_Acce', 'M_R_A_Acce']
    .forEach((nm) => S.root.add(makeMesh(nm)));
  S.root.updateMatrixWorld(true);
  sb.fighters = [fighter];

  /* T6 attire (scan first — twist/spring scans share the fighter). */
  const scanned = sb.BANNON_ATTIRE.scan(fighter);
  const parts = sb.BANNON_ATTIRE.listParts(fighter);
  check('T6a registry', parts.length === 1 && parts[0].id === 'jacket',
    'parts=' + JSON.stringify(parts.map((p) => p.id)));
  check('T6b jacket meshes', parts[0] && parts[0].meshes.length === 3,
    'meshes=' + (parts[0] && parts[0].meshes.join(',')));
  const rm = sb.BANNON_ATTIRE.remove(fighter, 'jacket');
  const jacketMeshes = ['M_Jacket', 'M_U_Acce', 'M_R_A_Acce'].map(
    (nm) => S.root.getObjectByName(nm));
  const underMeshes = ['M_Body', 'M_Tights', 'M_Shoes', 'M_Head', 'M_Hair'].map(
    (nm) => S.root.getObjectByName(nm));
  check('T6c remove ok', rm.ok === true && rm.part === 'jacket', JSON.stringify(rm));
  check('T6d jacket hidden', jacketMeshes.every((m) => m.visible === false));
  check('T6e under-attire intact', underMeshes.every((m) => m.visible === true));
  check('T6f prop spawned', sb.BANNON_ATTIRE.props().length === 1,
    'props=' + JSON.stringify(sb.BANNON_ATTIRE.props()));
  // Prop physics: 2 s of loop steps must land it on the floor (y ~= 0.03, rest).
  for (let i = 0; i < 120; i++) sb._loopStep(i * 16, 1 / 60, true);
  const propAfter = sb.BANNON_ATTIRE.props()[0];
  check('T6f2 prop lands', propAfter && propAfter.rest === true && Math.abs(propAfter.y - 0.03) < 0.01,
    'prop=' + JSON.stringify(propAfter));
  const rs = sb.BANNON_ATTIRE.restore(fighter, 'jacket');
  check('T6g restore', rs.ok === true && jacketMeshes.every((m) => m.visible === true) &&
    sb.BANNON_ATTIRE.props().length === 0, JSON.stringify(rs));
  const act = sb.BANNON_ATTIRE.tryCharacterAction(fighter);
  check('T6h character action', act.ok === true && act.part === 'jacket',
    'tryCharacterAction removes the jacket: ' + JSON.stringify(act));
  sb.BANNON_ATTIRE.restore(fighter, 'jacket');

  /* T1 twist: 60 deg forearm twist about the elbow->wrist axis (+X). */
  S.root.updateMatrixWorld(true);
  sb.BANNON_TWIST.scan(fighter);
  const q60 = new THREE.Quaternion().setFromAxisAngle(new THREE.Vector3(1, 0, 0), Math.PI / 3);
  S.wrL.quaternion.copy(q60); // wrist rotated 60 deg about local X in elbow space
  S.root.updateMatrixWorld(true);
  sb.BANNON_TWIST.update(fighter);
  const a01 = quatAngleDeg(S.tw01.quaternion);
  const a02 = quatAngleDeg(S.tw02.quaternion);
  check('T1 twist distribution', Math.abs(a01 - 20) < 1.5 && Math.abs(a02 - 40) < 1.5,
    'tw01=' + a01.toFixed(2) + 'deg (want 20), tw02=' + a02.toFixed(2) + 'deg (want 40)');

  /* T2 twist: pure flexion about Z (non-twist axis) -> ~0 on tw joints. */
  S.tw01.quaternion.identity(); S.tw02.quaternion.identity();
  const qFlex = new THREE.Quaternion().setFromAxisAngle(new THREE.Vector3(0, 0, 1), Math.PI / 3);
  S.wrL.quaternion.copy(qFlex);
  S.root.updateMatrixWorld(true);
  sb.BANNON_TWIST.update(fighter);
  const f01 = quatAngleDeg(S.tw01.quaternion);
  const f02 = quatAngleDeg(S.tw02.quaternion);
  check('T2 flexion is not twist', f01 < 1.0 && f02 < 1.0,
    'tw01=' + f01.toFixed(2) + 'deg, tw02=' + f02.toFixed(2) + 'deg (want ~0)');

  /* T3 neck: 30 deg head twist -> H_Neck_tw ~15 deg. */
  S.wrL.quaternion.identity();
  const q30 = new THREE.Quaternion().setFromAxisAngle(new THREE.Vector3(1, 0, 0), Math.PI / 6);
  S.head.quaternion.copy(q30);
  S.root.updateMatrixWorld(true);
  sb.BANNON_TWIST.update(fighter);
  const aNeck = quatAngleDeg(S.neckTw.quaternion);
  check('T3 neck twist', Math.abs(aNeck - 15) < 1.5, 'H_Neck_tw=' + aNeck.toFixed(2) + 'deg (want 15)');
  S.head.quaternion.identity();

  /* T7 watchdog: simulate a runtime hook replacing Fighter.prototype.update
   * WITHOUT chaining (the EXERT Phase 7 pattern, worst case) — the update
   * wrapper is gone, so postPose must still run via the _loopStep watchdog. */
  S.tw01.quaternion.identity(); S.tw02.quaternion.identity();
  S.wrL.quaternion.copy(q60);
  S.root.updateMatrixWorld(true);
  delete fighter._attirePostPoseFrame;
  sb.Fighter.prototype.update = function () {}; // clobber: fresh fn, no postPose
  sb._loopStep(0, 1 / 60, true); // wrapped loop -> watchdog runs postPose
  const w01 = quatAngleDeg(S.tw01.quaternion);
  const w02 = quatAngleDeg(S.tw02.quaternion);
  check('T7 watchdog postPose', Math.abs(w01 - 20) < 1.5 && Math.abs(w02 - 40) < 1.5,
    'tw01=' + w01.toFixed(2) + 'deg (want 20), tw02=' + w02.toFixed(2) + 'deg (want 40)');
  // T7b: twist is absolute — repeated watchdog frames must not accumulate.
  const w01b = quatAngleDeg(S.tw01.quaternion);
  sb._loopStep(16, 1 / 60, true);
  sb._loopStep(32, 1 / 60, true);
  check('T7b watchdog stable', Math.abs(quatAngleDeg(S.tw01.quaternion) - w01b) < 0.01,
    'tw01=' + quatAngleDeg(S.tw01.quaternion).toFixed(2) + 'deg across 2 more loop steps');
  S.wrL.quaternion.identity(); S.tw01.quaternion.identity(); S.tw02.quaternion.identity();

  /* T4 spring chain: parent swings, joints lag + lengths hold. */
  sb.BANNON_SPRING.scan(fighter);
  const nChains = fighter._spring.chains.length;
  const nJig = fighter._spring.jiggles.length;
  check('T4a chains detected', nChains === 1 && fighter._spring.chains[0].joints.length === 3,
    'chains=' + nChains + ', joints=' + (fighter._spring.chains[0] && fighter._spring.chains[0].joints.length));
  check('T4b jiggle detected', nJig === 1, 'jiggles=' + nJig);
  // Swing the head side to side for 1 s, then measure lag + segment lengths.
  // Lag is measured against the RIGID tip position recorded BEFORE the
  // spring step (after aiming, the bones track the sim, so a post-step
  // read would show ~0 by construction).
  let maxLag = 0;
  for (let i = 0; i < 60; i++) {
    const t = i / 60;
    S.head.position.x = 0.135 + Math.sin(t * Math.PI * 4) * 0.12;
    S.root.updateMatrixWorld(true);
    const rigid = new THREE.Vector3();
    S.h3.getWorldPosition(rigid);
    sb.BANNON_SPRING.update(fighter, 1 / 60);
    const sim = fighter._spring.chains[0].joints[2].pos;
    maxLag = Math.max(maxLag, sim.distanceTo(rigid));
  }
  const joints = fighter._spring.chains[0].joints;
  let maxLenErr = 0;
  for (let i = 1; i < joints.length; i++) {
    const d = joints[i].pos.distanceTo(joints[i - 1].pos);
    maxLenErr = Math.max(maxLenErr, Math.abs(d - joints[i].restLen));
  }
  check('T4c chain lags parent', maxLag > 0.01, 'max tip lag=' + (maxLag * 100).toFixed(1) + ' cm');
  check('T4d segment lengths hold', maxLenErr < 0.002, 'max length err=' + (maxLenErr * 1000).toFixed(2) + ' mm');

  /* T5 jiggle: fast parent rotation drives it, then it decays at rest. */
  S.head.position.x = 0.135;
  S.root.updateMatrixWorld(true);
  let maxOff = 0;
  for (let i = 0; i < 30; i++) {
    S.chest.quaternion.setFromAxisAngle(new THREE.Vector3(0, 1, 0), Math.sin(i * 0.9) * 0.5);
    S.root.updateMatrixWorld(true);
    sb.BANNON_SPRING.update(fighter, 1 / 60);
    maxOff = Math.max(maxOff, fighter._spring.jiggles[0].off.length());
  }
  S.chest.quaternion.identity();
  S.root.updateMatrixWorld(true);
  for (let i = 0; i < 120; i++) sb.BANNON_SPRING.update(fighter, 1 / 60);
  const restOff = fighter._spring.jiggles[0].off.length();
  check('T5a jiggle driven', maxOff > 0.005, 'max offset=' + (maxOff * 180 / Math.PI).toFixed(2) + ' deg');
  check('T5b jiggle settles', restOff < 0.005, 'rest offset=' + (restOff * 180 / Math.PI).toFixed(3) + ' deg');

  /* Status API smoke test. */
  const st = sb.BANNON_ATTIRE.status();
  check('status API', st && st.fighters.length === 1 && st.fighters[0].key === 'TOXIN',
    JSON.stringify(st.fighters[0]));
}

console.log(failures === 0 ? '\nALL CHECKS PASS' : '\n' + failures + ' CHECK(S) FAILED');
process.exit(failures === 0 ? 0 : 1);
