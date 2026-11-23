#!/usr/bin/env node
// Replica of the engine's bind-time bone mapping (BANNON_v150.html, bind path
// ~L17038-17055 + __normBoneKey L16446 + __buildBoneNorm L16499 + _XCONV
// L16494), run against a 2K GLB's joint names. Proves the 2K mapping in
// BONE_MAP_EXACT maps 19 bones on a real 2K-rig model (before the fix it
// mapped ZERO — the model held bind pose as a frozen statue).
// Usage: node bind_replica.cjs <glb> [<glb> ...]
const fs = require('fs');

const BONE_MAP_EXACT = [
  [['J_Clavicle_L','mixamorigLeftShoulder','LeftShoulder','shoulder_l','clavicle_l','L_Clavicle'],   'chest','shL'],
  [['J_Clavicle_R','mixamorigRightShoulder','RightShoulder','shoulder_r','clavicle_r','R_Clavicle'], 'chest','shR'],
  [['mixamorigLeftArm','LeftArm','upperarm_l','UpperArm_L','J_Shoulder_L'],     'shL','elL'],
  [['mixamorigRightArm','RightArm','upperarm_r','UpperArm_R','J_Shoulder_R'],   'shR','elR'],
  [['mixamorigLeftForeArm','LeftForeArm','lowerarm_l','ForeArm_L','J_Elbow_L'],   'elL','haL'],
  [['mixamorigRightForeArm','RightForeArm','lowerarm_r','ForeArm_R','J_Elbow_R'], 'elR','haR'],
  [['mixamorigLeftHand','LeftHand','hand_l','Hand_L','J_Wrist_L'],   'wrL','haL'],
  [['mixamorigRightHand','RightHand','hand_r','Hand_R','J_Wrist_R'], 'wrR','haR'],
  [['mixamorigLeftUpLeg','LeftUpLeg','thigh_l','UpLeg_L','J_Leg_L'],   'hipL','knL'],
  [['mixamorigRightUpLeg','RightUpLeg','thigh_r','UpLeg_R','J_Leg_R'], 'hipR','knR'],
  [['mixamorigLeftLeg','LeftLeg','calf_l','Leg_L','J_Knee_L'],   'knL','ftL'],
  [['mixamorigRightLeg','RightLeg','calf_r','Leg_R','J_Knee_R'], 'knR','ftR'],
  [['mixamorigLeftFoot','LeftFoot','foot_l','Foot_L','J_Foot_L'],   'ankL','ftL'],
  [['mixamorigRightFoot','RightFoot','foot_r','Foot_R','J_Foot_R'], 'ankR','ftR'],
  [['mixamorigSpine','Spine','spine_01','J_Spine1'],   'pelvis','spineMid'],
  [['mixamorigSpine1','Spine1','spine_02','J_Spine2'], 'spineLow','chest'],
  [['mixamorigSpine2','Spine2','spine_03','Chest','J_Chest'], 'spineMid','chest'],
  [['mixamorigNeck','Neck','neck_01','J_Neck'],      'chest','head'],
  [['mixamorigHead','Head','head_01','J_Head'],      'neck','head']
];
const BONE_MAP = [
  ['leftarm','shL','elL'], ['leftforearm','elL','haL'],
  ['rightarm','shR','elR'], ['rightforearm','elR','haR'],
  ['leftupleg','hipL','knL'], ['leftleg','knL','ftL'],
  ['rightupleg','hipR','knR'], ['rightleg','knR','ftR'],
  ['spine2','pelvis','chest'], ['spine1','pelvis','chest'], ['spine','pelvis','chest'],
  ['neck','chest','head'],
  ['upper_arm.l','shL','elL'],['upperarm.l','shL','elL'],['upperarm_l','shL','elL'],['l_upperarm','shL','elL'],
  ['forearm.l','elL','haL'],['forearm_l','elL','haL'],['l_forearm','elL','haL'],['lowerarm.l','elL','haL'],
  ['upper_arm.r','shR','elR'],['upperarm.r','shR','elR'],['upperarm_r','shR','elR'],['r_upperarm','shR','elR'],
  ['forearm.r','elR','haR'],['forearm_r','elR','haR'],['r_forearm','elR','haR'],['lowerarm.r','elR','haR'],
  ['thigh.l','hipL','knL'],['thigh_l','hipL','knL'],['upperleg.l','hipL','knL'],['upper_leg.l','hipL','knL'],['l_thigh','hipL','knL'],
  ['shin.l','knL','ftL'],['shin_l','knL','ftL'],['calf.l','knL','ftL'],['lowerleg.l','knL','ftL'],['lower_leg.l','knL','ftL'],
  ['thigh.r','hipR','knR'],['thigh_r','hipR','knR'],['upperleg.r','hipR','knR'],['upper_leg.r','hipR','knR'],['r_thigh','hipR','knR'],
  ['shin.r','knR','ftR'],['shin_r','knR','ftR'],['calf.r','knR','ftR'],['lowerleg.r','knR','ftR'],['lower_leg.r','knR','ftR']
];
const _XCONV = { chest:'spine2', pelvis:'hips', spinelow:'spine', spinemid:'spine1',
  shl:'leftarm', shr:'rightarm', ell:'leftforearm', elr:'rightforearm',
  hal:'lefthand', har:'righthand', clavl:'leftshoulder', clavr:'rightshoulder',
  hipl:'leftupleg', hipr:'rightupleg', knl:'leftleg', knr:'rightleg',
  ftl:'leftfoot', ftr:'rightfoot' };

function normBoneKey(n){ return String(n==null?'':n).toLowerCase().replace(/^mixamorig\d+/,'mixamorig').replace(/[^a-z0-9]/g,''); }
function buildBoneNorm(bones){
  const NX = {}, ALIAS = {};
  for (const k in bones){
    const nk = normBoneKey(k);
    if (!NX[nk]) NX[nk] = bones[k];
    const st = nk.replace(/^(mixamorig|bip0?1|armature|root|rig|j|c|def|org|mch)/,'');
    if (st && st !== nk && !ALIAS[st]) ALIAS[st] = bones[k];
  }
  for (const k in ALIAS){ if (!NX[k]) NX[k] = ALIAS[k]; }
  for (const k in _XCONV){ if (!NX[k] && NX[_XCONV[k]]) NX[k] = NX[_XCONV[k]]; }
  return NX;
}

function testGlb(path){
  const buf = fs.readFileSync(path);
  const jlen = buf.readUInt32LE(12);
  const js = JSON.parse(buf.subarray(20, 20 + jlen).toString('utf8'));
  // bones dict: lowercased node name -> node name (three.js keys by lowercase
  // name; values are the Bone objects — here the name stands in for the bone).
  const bones = {};
  const skin = js.skins[0];
  for (const j of skin.joints){
    const nm = js.nodes[j].name;
    bones[nm.toLowerCase()] = nm;
  }
  const mapped = [];
  const taken = new Set();
  const nrm = buildBoneNorm(bones);
  // PASS 1 — exact normalised names
  const pass1 = [];
  for (const [cands, fromJ, toJ] of BONE_MAP_EXACT){
    let b = null, used = null;
    for (const cn of cands){
      const hit = nrm[normBoneKey(cn)];
      if (hit && !taken.has(hit)){ b = hit; used = cn; break; }
    }
    if (b){ taken.add(b); mapped.push({bone:b, fromJ, toJ}); pass1.push(`${fromJ}->${toJ} = ${b} (via ${used})`); }
    else pass1.push(`${fromJ}->${toJ} = MISS`);
  }
  // PASS 2 — substring table
  const pass2 = [];
  for (const [tok, fromJ, toJ] of BONE_MAP){
    let b = null;
    for (const nm in bones){ if (nm.startsWith('h_')) continue; if (nm.includes(tok) && !taken.has(bones[nm])){ b = bones[nm]; break; } }
    if (b){ taken.add(b); mapped.push({bone:b, fromJ, toJ}); pass2.push(`${fromJ}->${toJ} = ${b} (token ${tok})`); }
  }
  console.log(`\n== ${path} ==`);
  console.log(`joints: ${skin.joints.length}, mapped total: ${mapped.length} (pass1: ${pass1.filter(x=>!x.includes('MISS')).length}/19, pass2 added ${pass2.length})`);
  for (const line of pass1) console.log('  P1 ' + line);
  for (const line of pass2) console.log('  P2 ' + line);
  return mapped.length;
}

let ok = true;
for (const p of process.argv.slice(2)){
  const n = testGlb(p);
  if (n !== 19){ console.log(`  !! expected 19 mapped, got ${n}`); ok = false; }
}
process.exit(ok ? 0 : 1);
