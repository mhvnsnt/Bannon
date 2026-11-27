#!/usr/bin/env node
/* anim_qa.cjs — play a Bannon match with REAL keyboard input (CDP key events) on a VIRTUAL 30 fps clock,
 * sample every fighter's skeleton every frame, and flag model/animation defects.
 *   node anim_qa.cjs --base http://127.0.0.1:8765 --p1 STING --p2 VIPER --out DIR [--entrance] [--cam follow|broadcast]
 *        [--every 2] [--scenario full|walk|grapple] [--set "K=V;K2=V2"]  (window flags set before boot, e.g. BANNON_ANIMFIX=false)
 * VIRTUAL CLOCK: performance.now() and rAF timestamps advance exactly 1/30 s per rendered frame once the match is
 * live, so a slow software-GL box still plays the game at its real pace, frame by frame (no substep jumps). */
'use strict';
const fs=require('fs'),path=require('path');
let chromium; try{({chromium}=require('playwright-core'));}catch(e){({chromium}=require('playwright'));}
const argv=process.argv.slice(2); const str=(f,d)=>{const i=argv.indexOf('--'+f);return i>=0?argv[i+1]:d}; const has=f=>argv.includes('--'+f);
const BASE=str('base','http://127.0.0.1:8765'), OUT=path.resolve(str('out','anim_qa_out')), P1=str('p1','STING'), P2=str('p2','VIPER');
const EVERY=+str('every','2'), CAM=str('cam','follow'), SCEN=str('scenario','full'), SETS=str('set','');
const sleep=ms=>new Promise(r=>setTimeout(r,ms));
fs.mkdirSync(path.join(OUT,'frames'),{recursive:true});

function INIT(sets){
  // flags
  (sets||'').split(';').filter(Boolean).forEach(kv=>{const i=kv.indexOf('=');const k=kv.slice(0,i),v=kv.slice(i+1);window[k]=(v==='false'?false:v==='true'?true:isNaN(+v)?v:+v);});
  const rNow=performance.now.bind(performance), rRAF=window.requestAnimationFrame.bind(window), rCAF=window.cancelAnimationFrame.bind(window);
  let vOn=false, vt=0; window.__vframe=0; window.__VT=function(on){ if(on&&!vOn){vt=rNow();} vOn=on; };
  performance.now=function(){return vOn?vt:rNow();};
  let q=new Map(), id=1; window.requestAnimationFrame=function(cb){const i=id++;q.set(i,cb);return i;}; window.cancelAnimationFrame=function(i){q.delete(i);};
  window.__hooks=[]; window.__hold=false;
  function pump(){ rRAF(function(ts){ if(window.__hold){pump();return;} if(vOn){vt+=1000/30;window.__vframe++;} const t=vOn?vt:ts; const cur=q; q=new Map();
      cur.forEach(function(cb){try{cb(t);}catch(e){console.error('rafcb',e&&e.message);}});
      for(const h of window.__hooks){try{h(t);}catch(e){}} pump(); }); }
  pump();
}

function SAMPLER(opt){
  const V=()=>new THREE.Vector3(); const tmp=V(), tmp2=V(); const D=new THREE.Vector3(0,-1,0);
  window.__S=[]; window.__IMG=[]; window.__ev=[];
  const prevQ=new Map(), prevHip=[null,null,null], prevState=[null,null,null];
  function skel(m){ if(m.userData.__qa) return m.userData.__qa; const B={},S=[]; m.traverse(o=>{if(o.isBone)B[o.name]=o; if(o.isSkinnedMesh)S.push(o);});
    const pick=(...res)=>{for(const re of res){const k=Object.keys(B).find(n=>re.test(n)); if(k) return B[k];} return null;};
    let body=S[0]; S.forEach(s=>{if(s.geometry.attributes.position.count>(body.geometry.attributes.position.count))body=s;});
    const r={B,S,body, hips:pick(/^J_Hips$/,/hips$/i,/pelvis/i), head:pick(/^J_Head$/,/head$/i),
      fL:pick(/^J_Foot_L$/,/LeftFoot$/i,/foot.?l$/i,/l.?foot/i), fR:pick(/^J_Foot_R$/,/RightFoot$/i,/foot.?r$/i,/r.?foot/i),
      tL:pick(/^J_Toe_L$/,/^J_Ball_L$/,/LeftToeBase$/i,/toe.?l$/i), tR:pick(/^J_Toe_R$/,/^J_Ball_R$/,/RightToeBase$/i,/toe.?r$/i),
      uaL:pick(/^J_Bicep_L$/,/^J_UpperArm_L$/,/^J_Shoulder_L$/,/LeftArm$/i,/upperarm.?l/i), faL:pick(/^J_Elbow_L$/,/LeftForeArm$/i,/forearm.?l/i,/lowerarm.?l/i),
      uaR:pick(/^J_Bicep_R$/,/^J_UpperArm_R$/,/^J_Shoulder_R$/,/RightArm$/i,/upperarm.?r/i), faR:pick(/^J_Elbow_R$/,/RightForeArm$/i,/forearm.?r/i,/lowerarm.?r/i),
      handR:pick(/^J_Wrist_R$/,/RightHand$/i,/hand.?r$/i), handL:pick(/^J_Wrist_L$/,/LeftHand$/i,/hand.?l$/i),
      big:Object.values(B).filter(b=>!/finger|thumb|index|middle|ring|pinky|face|eye|jaw|lip|brow|cheek|tongue|nose|H_|_tw|twist|cam|opponent|dock|origin|hair|cloth|tassel|fringe/i.test(b.name)) };
    m.userData.__qa=r; return r; }
  function wp(b){ return b? tmp.setFromMatrixPosition(b.matrixWorld).toArray().map(x=>+x.toFixed(3)) : null; }
  function armAngle(ua,fa){ if(!ua||!fa) return null; const a=V().setFromMatrixPosition(ua.matrixWorld), b=V().setFromMatrixPosition(fa.matrixWorld); const d=b.sub(a).normalize(); return +(Math.acos(Math.max(-1,Math.min(1,d.dot(D))))*57.3).toFixed(1); }
  function lowest(body){ if(!body) return null; const pos=body.geometry.attributes.position, step=Math.max(1,Math.floor(pos.count/500)); let lo=1e9,hi=-1e9; const v=V();
    for(let i=0;i<pos.count;i+=step){ v.fromBufferAttribute(pos,i); body.boneTransform? body.boneTransform(i,v): (body.applyBoneTransform&&body.applyBoneTransform(i,v)); v.applyMatrix4(body.matrixWorld); if(v.y<lo)lo=v.y; if(v.y>hi)hi=v.y; } return [+lo.toFixed(3),+hi.toFixed(3)]; }
  function procVisible(f){ let n=0; try{ const g=f.root||f.group||f.mesh; if(g&&g.traverse){ g.traverse(o=>{ if(o.isMesh&&o.visible){ let p=o,vis=true; while(p){ if(!p.visible){vis=false;break;} p=p.parent;} if(vis) n++; } }); } }catch(e){} return n; }
  window.__hooks.push(function(){
    const F=new Function('return typeof fighters!=="undefined"?fighters:[]')(); if(!F||!F.length) return;
    const fr=window.__vframe; const rec={fr, gs:(function(){try{return new Function('return gameState')()}catch(e){return null}})(), f:[]};
    const floorY=(typeof RING!=='undefined'&&RING.floorY!=null)?RING.floorY:0; rec.floorY=+floorY.toFixed(3);
    F.slice(0,2).forEach((f,i)=>{ const m=f.model; const o={st:f.state,x:+f.x.toFixed(3),z:+f.z.toFixed(3),y:+(f.y||0).toFixed(3),fc:+(f.facing||0).toFixed(3),zy:+(f.zoneY||0).toFixed(3),zone:f.zone,gst:f.grappleStage,rag:!!f.ragdoll,
        k26:f._k26?(f._k26.hash+'@'+f._k26.t.toFixed(2)+'w'+f._k26.w.toFixed(2)):null, cd:!!(f._clipDriveAt&&(performance.now()-f._clipDriveAt)<120), hp:Math.round(f.hp), afx:(function(){try{const M=window.BANNON_ANIMFIX&&window.BANNON_ANIMFIX.mode(f);return M?(M.kind+':'+M.hash.slice(0,6)+'@'+M.t.toFixed(2)+'w'+M.w.toFixed(2)+'r'+(+M.rate||0).toFixed(2)+(M.prev?'<'+M.prev.slice(0,6):'')):null}catch(e){return null}})(), k26p:!!f._k26Play, mx:(f._mx&&f._mx.P&&!f._mx.P.out)?(f._mx.P.role+'w'+f._mx.w.toFixed(2)):null};
      if(prevState[i]!==f.state){ window.__ev.push({fr,i,from:prevState[i],to:f.state}); prevState[i]=f.state; }
      if(!m){ o.noModel=true; o.proc=procVisible(f); rec.f.push(o); return; }
      m.updateMatrixWorld(true); const K=skel(m); o.url=m.userData.url||f.modelUrl; o.rig2k=!!m.userData.rig2k; o.sc=+m.scale.y.toFixed(4); o.vis=m.visible; o.proc=procVisible(f);
      o.mp=[+m.position.x.toFixed(3),+m.position.y.toFixed(3),+m.position.z.toFixed(3)];
      o.hips=wp(K.hips); o.head=wp(K.head); o.fL=wp(K.fL); o.fR=wp(K.fR); o.tL=wp(K.tL); o.tR=wp(K.tR); o.hR=wp(K.handR); o.hL=wp(K.handL);
      o.armL=armAngle(K.uaL,K.faL); o.armR=armAngle(K.uaR,K.faR);
      if(fr%3===0) o.lohi=lowest(K.body);
      // pop: largest local rotation change since last frame among major bones
      let mx=0,mb=null; for(const b of K.big){ const p=prevQ.get(b.uuid); const q=b.quaternion; if(p){ const d=Math.abs(p[0]*q.x+p[1]*q.y+p[2]*q.z+p[3]*q.w); const ang=2*Math.acos(Math.min(1,d))*57.3; if(ang>mx){mx=ang;mb=b.name;} } prevQ.set(b.uuid,[q.x,q.y,q.z,q.w]); }
      o.pop=+mx.toFixed(1); o.popB=mb;
      rec.f.push(o); });
    window.__S.push(rec);
    if(window.__camHold){}
    else if(window.__camP1 && F[0]){ const a=F[0]; const fy=(a.zoneY||0)+(typeof RING!=='undefined'?RING.floorY||0:0); window.__camShot={px:a.x+0.5, py:fy+3.9, pz:a.z+1.9, lx:a.x, ly:fy+0.2, lz:a.z, speed:60, w:1}; }
    else if(opt.cam==='follow' && F[0] && F[1]){ const a=F[0],b=F[1]; const cx=(a.x+b.x)/2, cz=(a.z+b.z)/2; const dx=b.x-a.x, dz=b.z-a.z; const L=Math.hypot(dx,dz)||1; const nx=-dz/L, nz=dx/L; const dist=Math.max(3.6,L*1.3+2.2);
      const fy=(a.zoneY||0)+(typeof RING!=='undefined'?RING.floorY||0:0); window.__camShot={px:cx+nx*dist, py:fy+1.5, pz:cz+nz*dist, lx:cx, ly:fy+0.95, lz:cz, speed:60, w:1}; }
    if(window.__capOn && fr%opt.every===0){ try{ const c=document.getElementById('gameCanvas'); window.__IMG.push([fr,c.toDataURL('image/jpeg',0.72)]); }catch(e){} }
  });
}

(async()=>{
  const browser=await chromium.launch({executablePath:process.env.CHROME||'/usr/bin/google-chrome',headless:true,
    args:['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist','--autoplay-policy=no-user-gesture-required']});
  const page=await browser.newPage({viewport:{width:+str('w','960'),height:+str('h','540')}});
  const errs=[]; page.on('pageerror',e=>errs.push(String(e.message).slice(0,240)));
  await page.addInitScript(INIT,SETS);
  const t0=Date.now(); const T=()=>((Date.now()-t0)/1000).toFixed(0)+'s';
  await page.goto(BASE+'/BANNON_v150.html',{waitUntil:'domcontentloaded',timeout:600000});
  const ev=(fn,a)=>page.evaluate(fn,a).catch(e=>{console.log('EVALERR',String(e.message).slice(0,200));return null;});
  const propBB=()=>ev(()=>{try{const out=[];(fighters||[]).forEach((f,i)=>{const P=f&&f._attire&&f._attire.parts;for(const k in (P||{})){const pr=P[k]&&P[k].prop;if(pr&&pr.group){const b=new THREE.Box3(),v=new THREE.Vector3();pr.group.updateMatrixWorld(true);pr.group.traverse(o=>{if(o.isMesh&&o.geometry&&o.geometry.attributes.position){const a=o.geometry.attributes.position;for(let j=0;j<a.count;j++){v.fromBufferAttribute(a,j).applyMatrix4(o.matrixWorld);b.expandByPoint(v);}}});out.push({f:i,part:k,rest:!!pr.rest,minY:+b.min.y.toFixed(3),maxY:+b.max.y.toFixed(3),x:+pr.group.position.x.toFixed(2),z:+pr.group.position.z.toFixed(2)});}}});return out;}catch(e){return String(e)}});
  const gs=()=>ev(()=>{try{return new Function('return gameState')()}catch(e){return null}});
  for(let i=0;i<600&&(await gs())!=='menu';i++) await sleep(500);
  console.log(T(),'menu');
  await ev(a=>{ if(!a.ent) window.__SEQ_SKIP_ALL=true; window.MATCH_SETUP={p1Name:a.p1,p2Name:a.p2,p1Control:'YOU',p2Control:a.cpu?'CPU':'CPU'}; startFight(); },{p1:P1,p2:P2,ent:has('entrance')});
  console.log(T(),'startFight called');
  for(let i=0;i<300&&(await gs())!=='fight';i++) await sleep(500);
  console.log(T(),'state',await gs());
  for(let i=0;i<240;i++){ const ok=await ev(()=>{const F=new Function('return typeof fighters!=="undefined"?fighters:[]')();return F.length>=2&&!!F[0].model&&!!F[1].model;}); if(ok)break; await sleep(500); }
  console.log(T(),'models bound');
  await ev(o=>{ (new Function('o', '('+o.src+')(o)'))(o); },{src:SAMPLER.toString(),cam:CAM,every:EVERY});
  // hold P2 still for clean measurement unless --cpu
  if(!has('cpu')) await ev(()=>{ const F=fighters; if(F[1]){ F[1].updateAI=function(){}; F[1]._qaNoAI=true; } });
  await ev(()=>{window.__VT(true);});
  const frame=()=>ev(()=>window.__vframe);
  async function waitF(n){ const s=await frame(); while((await frame())<s+n) await sleep(30); }
  let imgN=0; async function flush(){ const imgs=await ev(()=>{const a=window.__IMG;window.__IMG=[];return a;})||[]; for(const [fr,u] of imgs){ fs.writeFileSync(path.join(OUT,'frames',String(fr).padStart(5,'0')+'.jpg'),Buffer.from(u.split(',')[1],'base64')); imgN++; } }
  // incremental: every mark rewrites OUT/samples.partial.json (samples so far + marks), so a killed run still leaves data
  const marks=[]; async function mark(name){ marks.push({name,fr:await frame()}); console.log(T(),'mark',name,marks[marks.length-1].fr);
    try{ const S0=await ev(()=>window.__S); fs.writeFileSync(path.join(OUT,'samples.partial.json'),JSON.stringify({p1:P1,p2:P2,sets:SETS,marks,S:S0||[]})); }catch(e){} }
  async function hold(keys,n){ for(const k of keys) await page.keyboard.down(k); await waitF(n); for(const k of keys.slice().reverse()) await page.keyboard.up(k); }
  async function tap(k,after){ await page.keyboard.down(k); await waitF(2); await page.keyboard.up(k); await waitF(after||30); await flush(); }
  const rel=()=>ev(()=>{const a=fighters[0],b=fighters[1];return {dx:b.x-a.x,dz:b.z-a.z,d:Math.hypot(b.x-a.x,b.z-a.z),s0:a.state,s1:b.state,g:a.grappleStage};});
  // key -> world direction calibration
  const dirs={};
  async function calib(){ for(const k of ['d','a','w','s']){ const a=await ev(()=>({x:fighters[0].x,z:fighters[0].z})); await hold([k],10); const b=await ev(()=>({x:fighters[0].x,z:fighters[0].z})); const L=Math.hypot(b.x-a.x,b.z-a.z)||1e-6; dirs[k]=[(b.x-a.x)/L,(b.z-a.z)/L,L]; await waitF(6);} }
  async function approach(target,maxF){ const end=(await frame())+(maxF||150); while((await frame())<end){ const r=await rel(); if(r.d<=target) return r; let best=null,bs=-2; for(const k in dirs){ const s=dirs[k][0]*r.dx/r.d+dirs[k][1]*r.dz/r.d; if(s>bs){bs=s;best=k;} } await hold([best],4); } return rel(); }
  await ev(()=>{window.__capOn=true;});
  await mark('idle'); await waitF(75); await flush();
  await mark('calib'); await calib(); await flush();
  if(SCEN==='gear'){
    await mark('idle'); await waitF(20); await flush();
    await mark('gear_shiftg'); await page.keyboard.down('Shift'); await tap('G',60); await page.keyboard.up('Shift'); await waitF(90); await flush();
    console.log('PROPBB shiftg',JSON.stringify(await propBB()));
    await ev(()=>{const P=fighters[0]._attire&&fighters[0]._attire.parts;for(const k in (P||{})){const pr=P[k].prop;if(pr&&pr.group){const p=pr.group.position;window.__camShot={px:p.x+1.2,py:p.y+1.6,pz:p.z+1.6,lx:p.x,ly:p.y+0.05,lz:p.z,speed:60,w:1};window.__camHold=true;}}});
    await mark('jacket_on_mat'); await waitF(30); await flush();
  } else if(SCEN==='kd'){
    await mark('idle'); await waitF(30); await flush();
    await ev(()=>{window.__camP1=true;});
    await ev(()=>{window.__camP1=true;});
    for(let kd=1;kd<=2;kd++){ await mark('knockdown'+kd); await ev(d=>{const f=fighters[0]; try{ f.x=0; f.z=0; if(fighters[1]){fighters[1].x=1.7; fighters[1].z=0.9;} f.vx=d*0.35; f.crumpleToRagdoll(d); }catch(e){ try{f.goRagdoll();}catch(_){} }},kd===1?1:-1); await waitF(200); await flush(); }
    await ev(()=>{window.__camP1=false;});
  } else if(SCEN==='r4'){
    // round 4 short pass (box under heavy load): locomotion, strikes on a still Viper (his hurt reactions), one
    // knockdown + get-up, then the grapple / pin / rebound / climb section below
    await mark('walk_d'); await hold(['d'],30); await flush(); await waitF(10);
    await mark('run'); await hold(['r','a'],30); await flush(); await waitF(20); await flush();
    await mark('approach1'); await approach(1.0,150); await flush();
    await mark('jab'); await tap('j',30); await mark('cross'); await tap('k',34); await mark('jab2'); await tap('j',30); await mark('kick'); await tap('l',40);
    await ev(()=>{window.__camP1=true;});
    await mark('knockdown1'); await ev(()=>{const f=fighters[0]; try{ f.x=0; f.z=0; if(fighters[1]){fighters[1].x=1.7; fighters[1].z=0.9;} f.vx=0.35; f.crumpleToRagdoll(1); }catch(e){ try{f.goRagdoll();}catch(_){} }}); await waitF(200); await flush();
    await ev(()=>{window.__camP1=false;});
  } else if(SCEN==='core'||SCEN==='core2'){
    await mark('walk_d'); await hold(['d'],36); await flush(); await waitF(12);
    await mark('walk_a'); await hold(['a'],36); await flush(); await waitF(12);
    await mark('run'); await hold(['r','a'],36); await flush(); await waitF(24); await flush();
    await mark('approach1'); await approach(1.15,150); await flush();
    await mark('jab'); await tap('j',36);
    await mark('block'); await hold(['f'],24); await flush(); await waitF(12);
    await mark('gear_g'); await tap('g',24);
    const gA=await ev(()=>window.BANNON_ATTIRE&&BANNON_ATTIRE.status()); console.log('gear after G',JSON.stringify(gA&&gA.fighters&&gA.fighters[0]&&gA.fighters[0].parts));
    await mark('gear_shiftg'); await page.keyboard.down('Shift'); await tap('G',45); await page.keyboard.up('Shift'); await waitF(45); await flush();
    const gB=await ev(()=>({props:window.BANNON_ATTIRE&&BANNON_ATTIRE.props(),afx:window.BANNON_ANIMFIX&&BANNON_ANIMFIX.stats()})); console.log('gear after Shift+G',JSON.stringify(gB).slice(0,500)); console.log('PROPBB shiftg',JSON.stringify(await propBB()));
    for(let kd=1;kd<=2;kd++){ await mark('knockdown'+kd); await ev(d=>{const f=fighters[0]; try{ f.x=0; f.z=0; if(fighters[1]){fighters[1].x=1.7; fighters[1].z=0.9;} f.vx=d*0.35; f.crumpleToRagdoll(d); }catch(e){ try{f.goRagdoll();}catch(_){} }},kd===1?1:-1); await waitF(230); await flush(); }
    await ev(()=>{window.__camP1=false;});
    console.log('PROPBB postkd',JSON.stringify(await propBB()));
    if(SCEN==='core'){ await mark('end'); await flush(); }
  } else if(SCEN!=='grapple'){
    await mark('walk_d'); await hold(['d'],45); await flush(); await waitF(15);
    await mark('walk_a'); await hold(['a'],45); await flush(); await waitF(15);
    await mark('walk_w'); await hold(['w'],30); await flush(); await waitF(10);
    await mark('walk_s'); await hold(['s'],30); await flush(); await waitF(20);
    await mark('turn_circle'); for(const k of ['d','w','a','s']) await hold([k],12); await flush(); await waitF(20);
    await mark('run'); await hold(['r','a'],40); await flush(); await waitF(30); await flush();
    await mark('approach1'); await approach(1.15,200); await flush();
    await mark('jab'); await tap('j',40);
    await mark('cross'); await tap('k',45);
    await mark('kick'); await tap('l',50);
    await mark('special'); await tap(' ',60);
    await mark('block'); await hold(['f'],30); await flush(); await waitF(15);
    await mark('gear_g'); await tap('g',30);
    const gearA=await ev(()=>window.BANNON_ATTIRE&&BANNON_ATTIRE.status()); console.log('gear after G',JSON.stringify(gearA&&gearA.fighters&&gearA.fighters[0]&&gearA.fighters[0].parts));
    await mark('gear_shiftg'); await page.keyboard.down('Shift'); await tap('G',60); await page.keyboard.up('Shift'); await waitF(60); await flush();
    const gearB=await ev(()=>({st:window.BANNON_ATTIRE&&BANNON_ATTIRE.status(),props:window.BANNON_ATTIRE&&BANNON_ATTIRE.props()})); console.log('gear after Shift+G',JSON.stringify(gearB).slice(0,400));
    for(let kd=1;kd<=2;kd++){ await mark('knockdown'+kd); await ev(d=>{const f=fighters[0]; try{ f.x=0; f.z=0; if(fighters[1]){fighters[1].x=1.7; fighters[1].z=0.9;} f.vx=d*0.35; f.crumpleToRagdoll(d); }catch(e){ try{f.goRagdoll();}catch(_){} }},kd===1?1:-1); await waitF(260); await flush(); }
  }
  if(SCEN!=='core'&&SCEN!=='kd'&&SCEN!=='gear'){
  // GRAPPLE VERIFY (round 3): the CPU is HELD STILL (its updateAI is a no-op) and parked 1.1 m in front of P1, so
  // grab -> deliver -> pin are exercised every run instead of depending on where the AI wanders.
  const freeze=on=>ev(o=>{const v=fighters[1]; if(o){ if(!v.__aiSave) v.__aiSave=v.updateAI; v.updateAI=function(){}; v.vx=0; v.vz=0; } else if(v.__aiSave){ v.updateAI=v.__aiSave; v.__aiSave=null; }},on);
  const park=d=>ev(dd=>{const a=fighters[0],v=fighters[1]; a.x=Math.max(-1.5,Math.min(1.5,a.x)); a.z=Math.max(-1.2,Math.min(1.2,a.z)); v.x=a.x+dd; v.z=a.z; v.vx=0; v.vz=0; if(!/down|falling/.test(v.state)){ v.state='idle'; v.stateTime=0; } return {a:[a.x,a.z],v:[v.x,v.z]};},d);
  await freeze(true);
  await mark('approach2'); console.log('park',JSON.stringify(await park(1.1))); await waitF(10); await approach(0.9,120); await flush();
  await mark('grab'); let gOk=false;
  for(let tr=0;tr<4&&!gOk;tr++){ if(tr){ await park(1.0); await waitF(6); await approach(0.85,90); } await tap('g',12); gOk=await ev(()=>fighters[0].state==='grab'); }
  const r1=await rel(); console.log('after grab',gOk,JSON.stringify(r1));
  // grapple input (engine: GRAB cycles lockup -> lift -> carry; from carry an attack key delivers: SPECIAL = signature,
  // KICK = drop, JAB = toss). Tab is the ZONE button, which exits the hold — the round-2 script pressed it by mistake.
  // round 4: the engine's REAL player path (playerAttack, grappling branch): at lockup (stage 1) an ATTACK key picks the
  // GRAPPLE_MATRIX position -> stage 2 (lift, gated by _liftMinT); once the lift has played, an attack key enters the
  // carry (stage 3) and delivers on the same press: SPECIAL = the position's signature slam. GRAB at lockup only toggles
  // front/rear (that is why round 3's "g g" never advanced the stage).
  const gtrace=[]; const gsnap=async tag=>{ const o=await ev(()=>{const a=fighters[0],v=fighters[1];return {fr:window.__vframe,s0:a.state,g:a.grappleStage,pos:a.grapplePos,lift:+(a._liftMinT||0).toFixed(2),s1:v.state,rag1:!!v.ragdoll};}); o.tag=tag; gtrace.push(o); console.log('grapple',JSON.stringify(o)); return o; };
  await mark('deliver_zone'); if(gOk){ await waitF(18); await gsnap('lockup'); await tap('k',2); await gsnap('after_pick');
    // CROSS at lockup = CHOKESLAM (the attacker stays on his feet, so he can cover); poll the lift every frame and press
    // SPECIAL the moment _liftMinT is spent, before the engine's own timed carry -> deliver fallback fires
    for(let w=0;w<120;w++){ const L=await ev(()=>fighters[0].grappleStage===2?(fighters[0]._liftMinT||0):-1); if(L<=0) break; await waitF(1); }
    await gsnap('lift_done'); await tap(' ',2); await gsnap('after_deliver_press'); }
  for(let w=0;w<60;w++){ const o=await gsnap('watch'); if(o.s1==='down'&&!/down|falling|getup/.test(o.s0)) break; if(o.s1==='getup'||o.s1==='idle'&&w>10) break; await waitF(3); await flush(); }
  console.log('GTRACE',JSON.stringify(gtrace.filter(o=>o.tag!=='watch').concat(gtrace.filter(o=>o.tag==='watch').slice(-1))));
  const dl=await ev(()=>({s0:fighters[0].state,s1:fighters[1].state})); console.log('after deliver',JSON.stringify(dl));
  await mark('after_deliver'); await waitF(2);
  // round 4: wait for the receiver to SETTLE ('down' — a settled ragdoll now reads down), then stand P1 0.7 m from it
  await mark('approach3'); let dnF=-1; for(let w=0;w<40;w++){ const st=await ev(()=>fighters[1].state); if(st==='down'){ dnF=await frame(); break; } if(st==='getup'||st==='idle') break; await waitF(4); }
  { const dn=await ev(()=>{const a=fighters[0],v=fighters[1]; if(v.state!=='down') return v.state; const px=v.ragdoll&&v.V?v.V.pelvis.pos.x:v.x, pz=v.ragdoll&&v.V?v.V.pelvis.pos.z:v.z; v.x=px; v.z=pz; a.x=px-0.7; a.z=pz; a.vx=0; a.vz=0; a.facing=a.facing; return 'down';}); console.log('pin setup',dn,'down at',dnF); } await waitF(4); await flush();
  await mark('pin_zone'); { const st=await ev(()=>fighters[1].state); let pinned=false;
    for(let tr=0;tr<3&&!pinned&&st==='down';tr++){ await page.keyboard.down('s'); await tap('Tab',6); await page.keyboard.up('s'); await waitF(4); pinned=await ev(()=>fighters[0].state==='pinCover'); }
    const pinInfo=await ev(()=>({s0:fighters[0].state,s1:fighters[1].state,meter:!!(document.getElementById('subMeter')&&document.getElementById('subMeter')._subActive)})); console.log('pin info',JSON.stringify(pinInfo));
    console.log('pin',pinned,'opp was',st); }
  await waitF(110); await flush();
  await mark('getup_watch'); await waitF(120); await flush();
  await freeze(false);
  // round 4: rope rebound (run into the ropes on the real run input) and a turnbuckle climb (engine startClimb at the
  // nearest corner, the same call the UP-at-corner input makes) so the stripped-root-motion bindings are exercised
  if(SCEN==='core2'||SCEN==='full'||SCEN==='r4'){
    await freeze(true);
    const kx=Object.keys(dirs).sort((p,q)=>dirs[q][0]-dirs[p][0])[0];
    await mark('rebound'); await ev(()=>{const a=fighters[0],v=fighters[1]; a.x=0.5; a.z=0; a.vx=0; a.vz=0; v.x=-2.2; v.z=1.6; if(!a.ragdoll){a.state='idle';a.stateTime=0;}});
    let rb=false; for(let i=0;i<14&&!rb;i++){ await hold(['r',kx],4); rb=await ev(()=>fighters[0].reboundT>0); } await waitF(30); await flush(); console.log('rebound triggered',rb);
    await mark('climb'); const cl=await ev(()=>{const a=fighters[0]; const c=(typeof RING_CORNERS!=='undefined')?RING_CORNERS[0]:null; if(!c) return 'no corners'; a.x=c.x*0.82; a.z=c.z*0.82; a.vx=0; a.vz=0; a.state='idle'; a.stateTime=0; const ok=a.startClimb(a.nearestCorner()||c,'top'); return {ok,st:a.state};}); console.log('climb',JSON.stringify(cl)); await waitF(70); await flush();
    const cl2=await ev(()=>({st:fighters[0].state,zy:fighters[0].zoneY})); console.log('climb after',JSON.stringify(cl2));
    await freeze(false);
  }
  if(SCEN==='full'){ await mark('grab2'); await approach(1.0,150); await tap('g',45); await waitF(40); await mark('whip_tab_dir'); await page.keyboard.down('d'); await tap('Tab',10); await page.keyboard.up('d'); await waitF(120); await flush(); }
  console.log('PROPBB end',JSON.stringify(await propBB())); await mark('end'); await flush();
  }
  const S=await ev(()=>window.__S), E=await ev(()=>window.__ev);
  const info=await ev(()=>({clipGz:window.__CLIP_GZ, k26Resident:(function(){try{return Object.keys(STUDIO.clips).filter(k=>/^K26_/.test(k)).length}catch(e){return null}})(), combat:window.BANNON_K26_COMBAT&&BANNON_K26_COMBAT.stats&&BANNON_K26_COMBAT.stats(), afx:window.BANNON_ANIMFIX&&BANNON_ANIMFIX.stats(), stateclip:(function(){try{return {byClip:BANNON_STATECLIP.stats().byClip, p2:BANNON_STATECLIP.clipFor(fighters[1],'IDLE'), p1:BANNON_STATECLIP.clipFor(fighters[0],'IDLE')}}catch(e){return String(e)}})(), k26:window.BANNON_K26&&BANNON_K26.stats(), names:fighters.slice(0,2).map(f=>f.name), bones:fighters.slice(0,2).map(f=>f.model&&f.model.userData.__qa?Object.keys(f.model.userData.__qa.B).length:0)}));
  fs.writeFileSync(path.join(OUT,'samples.json'),JSON.stringify({p1:P1,p2:P2,sets:SETS,marks,events:E,dirs,info,errs:errs.slice(0,40),nErr:errs.length,S}));
  await page.screenshot({path:path.join(OUT,'final_page.png')});
  console.log(T(),'done frames',S&&S.length,'imgs',imgN,'errs',errs.length);
  await browser.close();
})().catch(e=>{console.error(e);process.exit(1);});
