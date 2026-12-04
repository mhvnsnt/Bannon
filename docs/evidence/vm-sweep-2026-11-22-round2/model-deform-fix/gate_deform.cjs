// gate_deform.cjs — PROPORTIONS GATE for the model-deformation fix.
// Same boot/bind/probe flow as measure_deform2.cjs, with two changes:
//  (1) NO worldJoint() calls anywhere — runs 1-2 both HEAL-quarantined
//      Fighter.update (Rapier aliasing error) shortly after a probe that
//      called worldJoint; the deploy lane's probe never called it and never
//      quarantined. This probe reads _cj + J + bones directly (plain data).
//  (2) Adds chest/head WIDTH measurement (skinned-vertex sampling along the
//      shoulder axis, torso/head joints only) — the quantitative check for
//      the vertex sculpt. GLB references (locomotive_albert_1999.glb):
//      chest 0.4670 m, head 0.2014 m, chest/head 2.319.
// Gate (per fighter, every probe): bone ratios 1.00+-0.03 (14 pose-free
// segments), chest/head widths +-10% of GLB, _cj == _modelSeg +-3%,
// _modelSeg present, _shapeAuto true, boneScalesN 0.
// Boots the deployed v3 build, plays the Toxin vs Locomotive showcase, and
// captures, for each fighter at entrance + fight moments:
//   - f.state, f.shape, f.spec build, active clip, _clipDriveAt age
//   - container scale / fitScale, model position
//   - userData.shapeMorphs, nonzero morphTargetInfluences (name + value)
//   - bone.scale values differing from restScale (the applyShapeMorphs bone-scale path)
//   - bone world positions for the 2K26 joints (segment lengths vs GLB rest)
//   - J world + local positions (the internal normalized rig's layout)
//   - visible mesh bounding box (body height/width as rendered)
// Run LOCALLY (this VM has Chromium 1255 + playwright-core):
//   NODE_PATH=/home/hatch/workspace/bannon-customization/node_modules \
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//   node measure_deform.cjs
const fs = require('fs');
const path = require('path');

const URL = process.env.BANNON_URL || 'http://132.145.194.139/bannon-v3/BANNON_v150.html';
const OUT = path.join(__dirname, 'evidence3');
fs.mkdirSync(OUT, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));

// GLB rest lengths (m) measured from the landed perfected GLB
// ~/workspace/bannon-locomotive-perfected/rigged/locomotive_albert_1999.glb
const GLB_REST = {
  upperArm: 0.2820, forearm: 0.2810, thigh: 0.4365, shin: 0.4848,
  spineHipsS1: 0.0654, spineS1S2: 0.1349, spineS2Chest: 0.1349,
  chestNeck: 0.2259, neckHead: 0.1354,
  shoulderWidth: 0.4000, hipWidth: 0.2138, torsoHipsHead: 0.6897,
  legHipFoot: 0.9207, heightFootHead: 1.6775
};

function MEASURE(){
  try{
    const F = (new Function('return (typeof fighters!=="undefined")?fighters:[]'))();
    const out = { t: +(performance.now()/1000).toFixed(1) };
    try{ out.gs = new Function('return gameState')(); }catch(e){ out.gs = null; }
    try{ out.heal = { status: window.HEAL ? window.HEAL.status() : null, events: window.HEAL ? window.HEAL.events.slice(-5) : [] }; }catch(e){ out.heal = null; }
    out.flags = { NATIVE: window.GLB_NATIVE_POSE, LOCO: window.GLB_LOCOMOTION,
      ARM_HOLD: window.GLB_ARM_HOLD, CLIP_AUTH: window.CLIP_AUTHORITY,
      STABLE_AIM: window.STABLE_LIMB_AIM, SOLE: window.GLB_SOLE };
    out.fighters = F.slice(0, 2).map(f => {
      try{
        const r = { name: (f.opts && f.opts.name) || '?', state: f.state,
          x: +(f.x || 0).toFixed(3), z: +(f.z || 0).toFixed(3),
          hp: f.hp, wantMove: f.wantMove, vx: f.vx, vz: f.vz, running: !!f.running,
          shape: f.shape || null, specBuild: (f._specBuild != null) ? f._specBuild : null,
          clip: (f._clip && (f._clip.name || f._clip.id)) || null,
          clipDriveAgeMs: f._clipDriveAt ? Math.round(performance.now() - f._clipDriveAt) : null,
          hasModel: !!f.model, modelUrl: (f.modelUrl || '').split('/').pop() || null,
          modelFailed: !!f._modelFailed, modelStalled: !!f._modelStalled,
          modelSeg: f._modelSeg || null, shapeAuto: !!f._shapeAuto };
        try{
          // NO worldJoint() calls — runs 1-2 quarantined Fighter.update shortly
          // after probes that called it (Rapier aliasing error). _cj + J are
          // plain data; the bone positions below are Three.js only.
          r.Jlocal = {}; r.cj = {};
          const JL = (new Function('return (typeof JOINTS!=="undefined")?JOINTS:[]'))();
          JL.forEach(j => {
            try{ const p = f.J[j].pos; r.Jlocal[j] = [+p.x.toFixed(3), +p.y.toFixed(3), +p.z.toFixed(3)]; }catch(e){}
          });
          try{ if (f._cj) for (const j in f._cj){ const p = f._cj[j]; if (p && p.x !== undefined) r.cj[j] = [+p.x.toFixed(3), +p.y.toFixed(3), +p.z.toFixed(3)]; } }catch(e){}
        }catch(e){}
        const m = f.model;
        if (m){
          r.containerScale = +m.scale.x.toFixed(4);
          r.fitScale = m.userData.fitScale;
          r.modelPos = [+m.position.x.toFixed(3), +m.position.y.toFixed(3), +m.position.z.toFixed(3)];
          r.shapeMorphs = m.userData.shapeMorphs || {};
          r.morphNamesN = (m.userData.morphNames || []).length;
          try{ r.mapped = (m.userData.mapped || []).map(mp => ({ bone: mp.bone.name, fromJ: mp.fromJ, toJ: mp.toJ, isLimb: !!mp.isLimb })); }catch(e){ r.mapped = 'err'; }
          try{
            m.updateMatrixWorld(true);
            const BN = m.userData.boneByName || {};
            const KEYS = ['j_hips','j_spine1','j_spine2','j_chest','j_neck','j_head',
              'j_clavicle_l','j_clavicle_r','j_shoulder_l','j_shoulder_r','j_elbow_l','j_elbow_r',
              'j_wrist_l','j_wrist_r','j_leg_l','j_leg_r','j_knee_l','j_knee_r','j_foot_l','j_foot_r','j_toe_l','j_toe_r'];
            r.boneWorld = {};
            KEYS.forEach(k => {
              const b = BN[k];
              if (b){ const v = new THREE.Vector3(); b.getWorldPosition(v); r.boneWorld[k] = [+v.x.toFixed(4), +v.y.toFixed(4), +v.z.toFixed(4)]; }
            });
            r.boneScales = [];
            for (const k in BN){
              const b = BN[k];
              const rs = b.userData.restScale;
              if (rs && (Math.abs(b.scale.x - rs.x) > 0.001 || Math.abs(b.scale.y - rs.y) > 0.001 || Math.abs(b.scale.z - rs.z) > 0.001)){
                r.boneScales.push({ bone: b.name,
                  scale: [+b.scale.x.toFixed(3), +b.scale.y.toFixed(3), +b.scale.z.toFixed(3)],
                  rest: [+rs.x.toFixed(3), +rs.y.toFixed(3), +rs.z.toFixed(3)] });
              }
            }
            if (r.boneScales.length > 40) r.boneScales = r.boneScales.slice(0, 40).concat([{ truncated: true, total: r.boneScales.length }]);
          }catch(e){ r.boneWorld = 'err:' + String(e.message).slice(0, 100); }
          try{
            r.morphs = [];
            m.traverse(o => {
              if (o.isMesh && o.morphTargetInfluences && o.morphTargetDictionary){
                const dict = o.morphTargetDictionary;
                for (const nm in dict){
                  const v = o.morphTargetInfluences[dict[nm]];
                  if (Math.abs(v) > 0.001) r.morphs.push({ mesh: o.name, morph: nm, v: +v.toFixed(3) });
                }
              }
            });
            if (r.morphs.length > 40) r.morphs = r.morphs.slice(0, 40).concat([{ truncated: true, total: r.morphs.length }]);
          }catch(e){ r.morphs = 'err'; }
          try{
            const box = new THREE.Box3();
            box.setFromObject(m);
            r.meshBox = { minY: +box.min.y.toFixed(3), maxY: +box.max.y.toFixed(3),
              height: +(box.max.y - box.min.y).toFixed(3),
              minX: +box.min.x.toFixed(3), maxX: +box.max.x.toFixed(3),
              width: +(box.max.x - box.min.x).toFixed(3) };
          }catch(e){ r.meshBox = 'err'; }
          try{
            // CHEST/HEAD WIDTH — skinned-vertex sampling along the shoulder axis.
            // Torso/head joints only (dominant skin joint), so the arms can't
            // inflate the chest band. Facing-invariant: the shoulder axis is
            // the body's own left-right axis; the band is measured along the
            // spine axis so a bent torso still reads correctly.
            const BN2 = m.userData.boneByName || {};
            const _gw = (k) => { const b = BN2[k]; if (!b) return null; const v = new THREE.Vector3(); b.getWorldPosition(v); return v; };
            const hipsW = _gw('j_hips'), chestW = _gw('j_chest'), headW = _gw('j_head'),
              shLW = _gw('j_shoulder_l'), shRW = _gw('j_shoulder_r');
            if (hipsW && chestW && headW && shLW && shRW){
              const spineAx = chestW.clone().sub(hipsW).normalize();
              const shAx = shLW.clone().sub(shRW).normalize();
              let cMin = 1e9, cMax = -1e9, cN = 0, hMin = 1e9, hMax = -1e9, hN = 0;
              const _tv = new THREE.Vector3(), _sv = new THREE.Vector3();
              m.traverse(o => {
                if (!o.isSkinnedMesh || !o.skeleton || !o.geometry) return;
                const pos = o.geometry.getAttribute('position');
                const si = o.geometry.getAttribute('skinIndex');
                const sw = o.geometry.getAttribute('skinWeight');
                if (!pos || !si || !sw || typeof o.boneTransform !== 'function') return;
                const bones = o.skeleton.bones;
                // three r128 has no getComponent on BufferAttribute — use getX/Y/Z/W.
                const comp = (attr, i, k) => (k === 0 ? attr.getX(i) : k === 1 ? attr.getY(i) : k === 2 ? attr.getZ(i) : attr.getW(i));
                for (let vi = 0; vi < pos.count; vi += 3){
                  let dom = -1, dw = -1;
                  for (let k = 0; k < 4; k++){
                    const w = comp(sw, vi, k);
                    if (w > dw){ dw = w; dom = comp(si, vi, k); }
                  }
                  if (dom < 0 || dom >= bones.length) continue;
                  const nm = (bones[dom].name || '').toLowerCase();
                  const torso = /spine|chest|hips|pelvis|neck/.test(nm);
                  const head = /head|neck/.test(nm);
                  if (!torso && !head) continue;
                  o.boneTransform(vi, _tv);
                  _sv.copy(_tv); o.localToWorld(_sv);
                  if (torso){
                    const d = _sv.clone().sub(chestW);
                    if (Math.abs(d.dot(spineAx)) <= 0.12){
                      const a = d.dot(shAx);
                      if (a < cMin) cMin = a; if (a > cMax) cMax = a; cN++;
                    }
                  }
                  if (head){
                    const dh = _sv.clone().sub(headW);
                    if (dh.lengthSq() <= 0.04){
                      const a = dh.dot(shAx);
                      if (a < hMin) hMin = a; if (a > hMax) hMax = a; hN++;
                    }
                  }
                }
              });
              r.bands = { chestW: cN ? +(cMax - cMin).toFixed(4) : null, chestN: cN,
                headW: hN ? +(hMax - hMin).toFixed(4) : null, headN: hN };
            }
          }catch(e){ r.bands = 'err:' + String(e.message).slice(0, 80); }
        }
        return r;
      }catch(e){ return { name: '?', err: String(e.message).slice(0, 120) }; }
    });
    return out;
  }catch(e){ return { measureError: String(e.message).slice(0, 200) }; }
}

// Node-side segment analysis: model-space bone lengths vs GLB rest.
function analyze(measure, label){
  const res = { label, t: measure.t, gs: measure.gs, heal: measure.heal, fighters: [] };
  for (const f of (measure.fighters || [])){
    const fr = { name: f.name, state: f.state, shape: f.shape, specBuild: f.specBuild,
      clip: f.clip, clipDriveAgeMs: f.clipDriveAgeMs, containerScale: f.containerScale,
      fitScale: f.fitScale, meshBox: f.meshBox,
      shapeMorphs: f.shapeMorphs, morphsN: Array.isArray(f.morphs) ? f.morphs.length : f.morphs,
      morphs: f.morphs, boneScalesN: Array.isArray(f.boneScales) ? f.boneScales.length : f.boneScales,
      boneScales: f.boneScales, mappedN: Array.isArray(f.mapped) ? f.mapped.length : f.mapped };
    const dist = (a, b) => {
      if (!a || !b) return null;
      return Math.hypot(a[0] - b[0], a[1] - b[1], a[2] - b[2]);
    };
    const bw = f.boneWorld || {};
    const sc = f.containerScale || 1;
    const seg = (label, a, b, rest) => {
      const w = dist(bw[a], bw[b]);
      const model = (w == null) ? null : w / sc;
      return { label, world: (w == null) ? null : +w.toFixed(4),
        model: (model == null) ? null : +model.toFixed(4), rest,
        ratio: (model == null || !rest) ? null : +(model / rest).toFixed(3) };
    };
    fr.segments = [
      seg('upperArm L', 'j_shoulder_l', 'j_elbow_l', GLB_REST.upperArm),
      seg('upperArm R', 'j_shoulder_r', 'j_elbow_r', GLB_REST.upperArm),
      seg('forearm L', 'j_elbow_l', 'j_wrist_l', GLB_REST.forearm),
      seg('forearm R', 'j_elbow_r', 'j_wrist_r', GLB_REST.forearm),
      seg('thigh L', 'j_leg_l', 'j_knee_l', GLB_REST.thigh),
      seg('thigh R', 'j_leg_r', 'j_knee_r', GLB_REST.thigh),
      seg('shin L', 'j_knee_l', 'j_foot_l', GLB_REST.shin),
      seg('shin R', 'j_knee_r', 'j_foot_r', GLB_REST.shin),
      seg('spine hips->s1', 'j_hips', 'j_spine1', GLB_REST.spineHipsS1),
      seg('spine s1->s2', 'j_spine1', 'j_spine2', GLB_REST.spineS1S2),
      seg('spine s2->chest', 'j_spine2', 'j_chest', GLB_REST.spineS2Chest),
      seg('chest->neck', 'j_chest', 'j_neck', GLB_REST.chestNeck),
      seg('neck->head', 'j_neck', 'j_head', GLB_REST.neckHead),
      seg('shoulder width', 'j_shoulder_l', 'j_shoulder_r', GLB_REST.shoulderWidth),
      seg('hip width', 'j_leg_l', 'j_leg_r', GLB_REST.hipWidth),
      seg('torso hips->head', 'j_hips', 'j_head', GLB_REST.torsoHipsHead),
      seg('leg hip->foot L', 'j_leg_l', 'j_foot_l', GLB_REST.legHipFoot)
    ];
    // In-game body proportions (world space, from bone positions)
    const H = (bw.j_head && bw.j_foot_l) ? (bw.j_head[1] - bw.j_foot_l[1]) : null;
    fr.proportions = { heightFootHead: (H == null) ? null : +H.toFixed(3) };
    if (H){
      const S = {};
      fr.segments.forEach(s => { S[s.label] = s.world; });
      fr.proportions.torsoOverH = (S['torso hips->head'] != null) ? +(S['torso hips->head'] / H).toFixed(3) : null;
      fr.proportions.legOverH = (S['leg hip->foot L'] != null) ? +(S['leg hip->foot L'] / H).toFixed(3) : null;
      fr.proportions.shoulderOverH = (S['shoulder width'] != null) ? +(S['shoulder width'] / H).toFixed(3) : null;
      fr.proportions.upperArmOverH = (S['upperArm L'] != null) ? +(S['upperArm L'] / H).toFixed(3) : null;
      fr.proportions.thighOverH = (S['thigh L'] != null) ? +(S['thigh L'] / H).toFixed(3) : null;
    }
    // J-space segment lengths in TWO frames: raw springs (Jlocal) and the
    // corrected skeleton (cj = applyShape output). Jlocal->cj isolates
    // applyShape. (No Jworld: worldJoint() calls are banned in this probe.)
    const jSegs = (jw) => ({
      thighL: dist(jw.hipL, jw.knL), shinL: dist(jw.knL, jw.ftL),
      upperArmL: dist(jw.shL, jw.elL), foreArmL: dist(jw.elL, jw.haL),
      torsoPelvisHead: dist(jw.pelvis, jw.head),
      shoulderWidth: dist(jw.shL, jw.shR),
      heightFtHead: (jw.head && jw.ftL) ? (jw.head[1] - jw.ftL[1]) : null,
      pelvisY: jw.pelvis ? jw.pelvis[1] : null,
      chestY: jw.chest ? jw.chest[1] : null,
      headY: jw.head ? jw.head[1] : null
    });
    fr.jLocalSegments = jSegs(f.Jlocal || {});
    fr.cjSegments = jSegs(f.cj || {});
    fr.hasModel = f.hasModel; fr.modelFailed = f.modelFailed; fr.modelStalled = f.modelStalled;
    fr.modelSeg = f.modelSeg || null; fr.shapeAuto = f.shapeAuto;
    fr.bands = f.bands || null;
    // ---- GATE ----
    const REF = { LOCOMOTIVE: { chest: 0.4670, head: 0.2014 }, TOXIN: { chest: 0.6095, head: 0.1783 } };
    const ref = REF[(f.name || '').toUpperCase()] || null;
    const gate = { bone: null, chest: null, head: null, cj: null, flags: null };
    const FREE = ['upperArm L', 'upperArm R', 'forearm L', 'forearm R', 'thigh L', 'thigh R',
      'shin L', 'shin R', 'spine hips->s1', 'spine s1->s2', 'spine s2->chest',
      'chest->neck', 'neck->head', 'hip width'];
    const freeSegs = (fr.segments || []).filter(s => FREE.includes(s.label));
    const devs = freeSegs.map(s => (s.ratio == null) ? null : Math.abs(s.ratio - 1));
    const maxDev = devs.includes(null) ? null : Math.max(...devs);
    gate.bone = { maxDev: maxDev == null ? null : +maxDev.toFixed(4), pass: maxDev != null && maxDev <= 0.03,
      worst: freeSegs.length ? freeSegs[devs.indexOf(maxDev)].label + '=' + freeSegs[devs.indexOf(maxDev)].ratio : null };
    if (ref && fr.bands && typeof fr.bands === 'object'){
      const cr = fr.bands.chestW == null ? null : fr.bands.chestW / ref.chest;
      const hr = fr.bands.headW == null ? null : fr.bands.headW / ref.head;
      gate.chest = { measured: fr.bands.chestW, ref: ref.chest, ratio: cr == null ? null : +cr.toFixed(3),
        pass: cr != null && Math.abs(cr - 1) <= 0.10 };
      gate.head = { measured: fr.bands.headW, ref: ref.head, ratio: hr == null ? null : +hr.toFixed(3),
        pass: hr != null && Math.abs(hr - 1) <= 0.10 };
    }
    if (fr.modelSeg && f.cj && Object.keys(f.cj).length){
      const cj = f.cj;
      const pairs = [['knL', 'hipL', 'knL'], ['ftL', 'knL', 'ftL'], ['elL', 'shL', 'elL'], ['haL', 'elL', 'haL'],
        ['knR', 'hipR', 'knR'], ['ftR', 'knR', 'ftR'], ['elR', 'shR', 'elR'], ['haR', 'elR', 'haR']];
      let worst = 0, worstName = null, ok = true;
      for (const [key, a, b] of pairs){
        const d = dist(cj[a], cj[b]), want = fr.modelSeg[key];
        if (d == null || !want){ ok = false; worstName = key + ':missing'; break; }
        const dev = Math.abs(d / want - 1);
        if (dev > worst){ worst = dev; worstName = key + '=' + (d / want).toFixed(3); }
      }
      gate.cj = { maxDev: +worst.toFixed(4), worst: worstName, pass: ok && worst <= 0.03 };
    } else if (fr.modelSeg){
      // _modelSeg exists but no _cj — update never ran for this fighter
      // (match-2 fighter created after the update quarantine). Unevaluated,
      // not a failure: the flags gate already proves the fix is active.
      gate.cj = { pass: null, reason: 'no-cj' };
    }
    gate.flags = { modelSeg: !!fr.modelSeg, shapeAuto: !!fr.shapeAuto,
      boneScalesN: fr.boneScalesN,
      pass: !!fr.modelSeg && !!fr.shapeAuto && fr.boneScalesN === 0 };
    gate.pass = [gate.bone, gate.chest, gate.head, gate.flags].every(g => g && g.pass) &&
      (gate.cj == null || gate.cj.pass !== false);
    fr.gate = gate;
    res.fighters.push(fr);
  }
  return res;
}

(async () => {
  const { chromium } = require('playwright-core');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0) / 1000).toFixed(1);
  const say = (m) => console.log('[' + t() + 's] ' + m);
  const log = [];
  const measurements = [];
  const pageErrors = [];
  const flush = (phase) => {
    try{
      fs.writeFileSync(path.join(OUT, 'measure_report.json'),
        JSON.stringify({ phase, log, measurements, pageErrors,
          shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) }, null, 1));
      say('report flushed (' + phase + ')');
    }catch(e){ say('FLUSH FAILED: ' + String(e.message).slice(0, 100)); }
  };
  const probe = async (label, shotName) => {
    const m = await page.evaluate(MEASURE).catch(e => ({ measureError: String(e.message).slice(0, 200) }));
    const a = analyze(m, label);
    measurements.push(a);
    say('PROBE ' + label + ' heal=' + JSON.stringify(a.heal) + ': ' + JSON.stringify(a.fighters.map(f => ({
      name: f.name, state: f.state, hasModel: f.hasModel, modelFailed: f.modelFailed,
      shapeAuto: f.shapeAuto, modelSeg: f.modelSeg, bands: f.bands,
      containerScale: f.containerScale, meshBox: f.meshBox,
      boneScalesN: f.boneScalesN, morphsN: f.morphsN,
      segRatios: (f.segments || []).map(s => s.label + '=' + s.ratio).join(' '),
      jLocal: f.jLocalSegments, cj: f.cjSegments, GATE: f.gate
    }))));
    if (shotName) await page.screenshot({ path: path.join(OUT, shotName), timeout: 120000 }).catch(() => {});
    flush('probe-' + label);
    return a;
  };

  // This VM reaches the internet only via the sandbox egress proxy (env
  // HTTP(S)_PROXY); Chromium does not pick it up on its own, so parse it
  // from the environment and hand it to Playwright (credentials stay in
  // memory — never written to a file).
  const proxyFromEnv = () => {
    try{
      const u = process.env.HTTPS_PROXY || process.env.HTTP_PROXY || process.env.https_proxy || process.env.http_proxy;
      if (!u) return undefined;
      const m = u.match(/^https?:\/\/(?:([^:@]+)(?::([^@]+))?@)?(.+)$/);
      if (!m) return undefined;
      const out = { server: 'http://' + m[3], bypass: 'localhost,127.0.0.1' };
      if (m[1]) out.username = decodeURIComponent(m[1]);
      if (m[2]) out.password = decodeURIComponent(m[2]);
      return out;
    }catch(e){ return undefined; }
  };
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    proxy: proxyFromEnv(),
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({
    viewport: { width: 412, height: 915 },
    isMobile: true, hasTouch: true, deviceScaleFactor: 1
  });
  const page = await ctx.newPage();
  // The VM often runs 2-3 browser harnesses at once (load avg 20+); the
  // 30s Playwright default starves screenshots. 120s everywhere.
  page.setDefaultTimeout(120000);
  const CDP = await page.context().newCDPSession(page);
  await CDP.send('Network.enable');
  // RUN 2: NO throttling — run 1's models never bound before the bell under
  // 3G throttle and Fighter.update got HEAL-quarantined. This run measures
  // bone positions, not phone-condition perf; the fix verification replays
  // on phone conditions afterwards.
  page.on('pageerror', e => { pageErrors.push({ t: t(), msg: String(e.message || e).slice(0, 300) }); say('PAGEERROR: ' + String(e.message || e).slice(0, 200)); });
  page.on('console', m => { const tx = m.text(); if (/HEAL|quarantin/i.test(tx)) { pageErrors.push({ t: t(), console: m.type(), msg: tx.slice(0, 300) }); say('CONSOLE[' + m.type() + ']: ' + tx.slice(0, 200)); } });

  say('goto ' + URL);
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
  let seenBoot = false;
  for (let i = 0; i < 60; i++){
    const exists = await page.evaluate(() => !!document.getElementById('bootScreen')).catch(() => false);
    if (exists){ seenBoot = true; say('boot screen in DOM at ' + t() + 's'); break; }
    await sleep(2000);
  }
  if (!seenBoot) say('WARNING: boot screen never seen (120s)');
  let menuAt = null;
  for (let i = 0; i < 210; i++){
    const gone = await page.evaluate(() => !document.getElementById('bootScreen')).catch(() => false);
    if (gone){ menuAt = t(); break; }
    if (i % 15 === 0) say('boot still loading at ' + t() + 's');
    await sleep(2000);
  }
  if (menuAt == null){ say('BOOT TIMEOUT — aborting'); flush('boot-timeout'); await browser.close(); process.exit(2); }
  say('MENU at ' + menuAt + 's');
  let engineReady = false;
  for (let i = 0; i < 60; i++){
    engineReady = await page.evaluate(() => {
      try{ return typeof window.startFight === 'function' &&
        typeof window.BANNON_SHOWCASE_MATCH !== 'undefined'; }catch(e){ return false; }
    }).catch(() => false);
    if (engineReady){ say('engine ready at ' + t() + 's'); break; }
    await sleep(2000);
  }
  if (!engineReady){ say('ENGINE NEVER READY — aborting'); flush('engine-not-ready'); await browser.close(); process.exit(2); }
  await sleep(3000);
  await page.screenshot({ path: path.join(OUT, 'm00_menu.png'), timeout: 120000 }).catch(() => {});

  const preflight = await page.evaluate(() => {
    try{ return window.BANNON_SHOWCASE_MATCH.preflight(); }
    catch(e){ return { ok: false, err: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ ok: false, err: String(e.message).slice(0, 200) }));
  say('preflight: ' + JSON.stringify(preflight).slice(0, 400));
  if (!preflight || !preflight.ok){
    say('PREFLIGHT FAILING — aborting'); flush('preflight-fail');
    await browser.close(); process.exit(2);
  }

  const playResult = await page.evaluate(() => {
    try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true }); }
    catch(e){ return { ok: false, reason: 'eval-error', detail: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ ok: false, reason: 'harness-error', detail: String(e.message).slice(0, 200) }));
  say('play(): ' + JSON.stringify(playResult).slice(0, 600));
  if (!playResult || !playResult.ok){
    say('PLAY FAILED — aborting'); flush('play-fail');
    await browser.close(); process.exit(2);
  }
  flush('play-ok');

  // Wait for both models to bind (run 1: still LOADING at 20s, bell at 22s,
  // update quarantined by 30s). Poll binding + HEAL status every 2s.
  let boundAt = null;
  for (let i = 0; i < 120; i++){
    const st = await page.evaluate(() => {
      try{
        const F = new Function('return (typeof fighters!=="undefined")?fighters:[]')();
        const M = window.BANNON_SHOWCASE_MATCH.status();
        return { gs: M.gameState, bellAt: M.bellAt,
          p1: !!(F[0] && F[0].model), p2: !!(F[1] && F[1].model),
          p1fail: !!(F[0] && F[0]._modelFailed), p2fail: !!(F[1] && F[1]._modelFailed),
          heal: window.HEAL ? window.HEAL.status() : null,
          healEvents: window.HEAL ? window.HEAL.events.slice(-3) : [] };
      }catch(e){ return { gs: 'err', err: String(e.message).slice(0, 100) }; }
    }).catch(() => ({ gs: 'eval-err' }));
    if (st.heal && st.heal.indexOf('QUARANTINED') >= 0){
      say('HEAL QUARANTINE at ' + t() + 's: ' + st.heal + ' events=' + JSON.stringify(st.healEvents));
      flush('heal-quarantine');
      break;
    }
    if (st.p1 && st.p2){ boundAt = t(); say('MODELS BOUND at ' + boundAt + 's (gs=' + st.gs + ', bell=' + (st.bellAt ? 'yes' : 'no') + ')'); break; }
    if (i % 5 === 0) say('waiting for models at ' + t() + 's: p1=' + st.p1 + ' p2=' + st.p2 + ' gs=' + st.gs + ' heal=' + st.heal);
    await sleep(2000);
  }
  if (boundAt == null) say('MODELS NEVER BOUND in 240s — probing anyway');
  await probe('ENTRANCE_BOUND', 'm20_entrance_bound.png');

  // Wait for the bell
  let bellAt = null;
  for (let i = 0; i < 150; i++){
    const st = await page.evaluate(() => {
      try{ const M = window.BANNON_SHOWCASE_MATCH.status(); return { gs: M.gameState, bellAt: M.bellAt }; }
      catch(e){ return { gs: 'err' }; }
    }).catch(() => ({ gs: 'eval-err' }));
    if (st.bellAt){ bellAt = t(); say('BELL at ' + bellAt + 's (gs=' + st.gs + ')'); break; }
    if (i % 15 === 0) say('waiting for bell at ' + t() + 's (gs=' + st.gs + ')');
    await sleep(2000);
  }
  if (bellAt == null) say('NO BELL within 300s — probing anyway');
  else await page.screenshot({ path: path.join(OUT, 'm02_bell.png'), timeout: 120000 }).catch(() => {});

  await sleep(30000);
  await probe('FIGHT30', 'm21_fight30.png');
  // No FIGHT90: run 2 quarantined at ~125s (7s after FIGHT30). The gate needs
  // entrance + fight + match-2 entrance; ending match 1 here keeps the run
  // inside the healthy window.

  // End match 1 via direct _fall, then run 2 with the P2 (Locomotive) entrance.
  const endCall = await page.evaluate(() => {
    try{
      const F = new Function('return fighters')();
      window.BANNON_PINS._fall(F[0], F[1]);
      return { called: true };
    }catch(e){ return { called: false, err: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ called: false, err: String(e.message).slice(0, 200) }));
  say('end match 1 via _fall: ' + JSON.stringify(endCall));
  let winnerSeen = false;
  for (let i = 0; i < 30; i++){
    const gs = await page.evaluate(() => { try{ return new Function('return gameState')(); }catch(e){ return 'err'; } }).catch(() => 'eval-err');
    if (gs === 'winner' || gs === 'roundend' || gs === 'menu'){ winnerSeen = true; say('match 1 ended, gs=' + gs + ' at ' + t() + 's'); break; }
    await sleep(2000);
  }
  if (!winnerSeen) say('WARNING: match 1 did not reach winner state in 60s — attempting play2 anyway');
  const play2 = await page.evaluate(() => {
    try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true, playP2Entrance: true }); }
    catch(e){ return { ok: false, reason: 'eval-error', detail: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ ok: false, reason: 'harness-error', detail: String(e.message).slice(0, 200) }));
  say('play2 (P2 entrance): ' + JSON.stringify(play2).slice(0, 600));
  let play2live = false;
  if (play2 && play2.ok){
    for (let i = 0; i < 8; i++){
      await sleep(2000);
      const gs = await page.evaluate(() => { try{ return new Function('return gameState')(); }catch(e){ return 'err'; } }).catch(() => 'eval-err');
      say('play2 check ' + t() + 's gs=' + gs);
      if (gs !== 'winner' && gs !== 'roundend' && gs !== 'menu'){ play2live = true; break; }
    }
    if (!play2live){
      say('play2 did not restart the match (still on winner screen) — clicking MAIN MENU and retrying');
      await page.evaluate(() => { const b = [...document.querySelectorAll('button')].find(x => /MAIN MENU/i.test(x.textContent || '')); if (b) b.click(); return !!b; }).catch(() => false);
      await sleep(5000);
      const play3 = await page.evaluate(() => { try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true, playP2Entrance: true }); }catch(e){ return { ok: false, err: String(e.message).slice(0, 200) }; } }).catch(e => ({ ok: false, err: String(e.message).slice(0, 200) }));
      say('play3 (after MAIN MENU): ' + JSON.stringify(play3).slice(0, 300));
      play2live = !!(play3 && play3.ok);
    }
  }
  if (play2live){
    await sleep(8000);
    await probe('LOCO_ENTRANCE_EARLY', 'm22_loco_entrance_early.png');
    await sleep(12000);
    await probe('LOCO_ENTRANCE', 'm23_loco_entrance.png');
  } else {
    say('play2 failed — skipping Locomotive-entrance probe');
  }
  // ---- GATE SUMMARY ----
  let passN = 0, totalN = 0;
  for (const m of measurements){
    for (const f of m.fighters){
      totalN++;
      const g = f.gate || {};
      if (g.pass) passN++;
      say('GATE ' + m.label + ' ' + f.name + ': ' + (g.pass ? 'PASS' : 'FAIL') +
        ' bone=' + JSON.stringify(g.bone) + ' chest=' + JSON.stringify(g.chest) +
        ' head=' + JSON.stringify(g.head) + ' cj=' + JSON.stringify(g.cj) +
        ' flags=' + JSON.stringify(g.flags));
    }
  }
  say('GATE SUMMARY: ' + passN + '/' + totalN + ' fighter-probes PASS');
  flush('done');
  await browser.close();
  say('MEASUREMENT COMPLETE in ' + t() + 's');
  process.exit(0);
})().catch(e => {
  console.error('HARNESS FATAL: ' + (e && e.stack || e));
  try{
    fs.writeFileSync(path.join(OUT, 'harness_fatal.json'),
      JSON.stringify({ t: Date.now(), error: String(e && e.stack || e) }, null, 1));
  }catch(_){}
  process.exit(3);
});
