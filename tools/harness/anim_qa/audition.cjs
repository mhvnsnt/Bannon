// audition.cjs — play listed 2K26 clips on fighter 0 (a 2K body) in a live match and capture frames. node audition.cjs OUT HASH[:label] ...
const {chromium}=require('playwright-core');const fs=require('fs'),path=require('path');
const src=fs.readFileSync(__dirname+'/anim_qa.cjs','utf8'); const INIT=eval('('+src.slice(src.indexOf('function INIT'),src.indexOf('\nfunction SAMPLER')).trim()+')');
const sleep=ms=>new Promise(r=>setTimeout(r,ms));
const OUT=process.argv[2]; const clips=process.argv.slice(3); fs.mkdirSync(OUT,{recursive:true});
(async()=>{const b=await chromium.launch({executablePath:'/usr/bin/google-chrome',headless:true,args:['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']});
const p=await b.newPage({viewport:{width:640,height:480}}); await p.addInitScript(INIT,process.env.SETS||'');
await p.goto('http://127.0.0.1:8765/BANNON_v150.html',{waitUntil:'domcontentloaded',timeout:600000});
const ev=(fn,a)=>p.evaluate(fn,a).catch(e=>{console.log('ERR',e.message.slice(0,150));return null});
const gs=()=>ev(()=>{try{return new Function('return gameState')()}catch(e){return null}});
for(let i=0;i<600&&(await gs())!=='menu';i++)await sleep(500);
await ev(a=>{window.__SEQ_SKIP_ALL=true;window.MATCH_SETUP={p1Name:a[0],p2Name:a[1],p1Control:'YOU',p2Control:'CPU'};startFight();},[process.env.P1||'STING',process.env.P2||'VIPER']);
for(let i=0;i<300&&(await gs())!=='fight';i++)await sleep(500);
for(let i=0;i<240;i++){const ok=await ev(()=>fighters.length>=2&&!!fighters[0].model&&!!fighters[1].model);if(ok)break;await sleep(500);}
await ev(()=>{fighters[1].updateAI=function(){}; window.K26_AUTO=false; const f=fighters[0]; f.x=0; f.z=0; fighters[1].x=3.5; fighters[1].z=2.5; window.__VT(true);
  window.__hooks.push(function(){ const f=fighters[0]; window.__camShot={px:f.x+0.2,py:(RING.floorY||0)+1.2,pz:f.z+3.6,lx:f.x,ly:(RING.floorY||0)+0.9,lz:f.z,speed:80,w:1}; if(window.__wantShot){window.__wantShot=0; try{window.__shot=document.getElementById('gameCanvas').toDataURL('image/jpeg',0.75);}catch(e){}} }); });
const frame=()=>ev(()=>window.__vframe); async function waitF(n){const s=await frame();while((await frame())<s+n)await sleep(25);}
const meta=[];
for(const c of clips){ const [h,label]=c.split(':'); 
  const ok=await ev(h=>BANNON_K26.load(h).then(()=>{const f=fighters[0]; f._k26=null; return BANNON_K26.play(f,h,{loop:true,instant:true}).then(r=>({r,dur:f._k26?f._k26.clip.frames/(f._k26.clip.fps||60):0}));}).catch(e=>({err:String(e)})),h);
  console.log(h,label,JSON.stringify(ok)); if(!ok||!ok.dur){meta.push({h,label,err:ok&&ok.err});continue;}
  const n=6; const step=Math.max(2,Math.floor(ok.dur*30/n)); const shots=[];
  for(let k=0;k<n;k++){ await waitF(k===0?3:step); await ev(()=>{window.__shot=null;window.__wantShot=1;}); await waitF(2); const d=await ev(()=>{const f=fighters[0];const g=n=>{let b=null;f.model.traverse(o=>{if(o.name===n)b=o});if(!b)return null;const v=new THREE.Vector3();b.getWorldPosition(v);return [+v.x.toFixed(3),+v.y.toFixed(3),+v.z.toFixed(3)]};return {u:window.__shot,t:f._k26?f._k26.t:null,st:f.state,hips:g('J_Hips'),head:g('J_Head'),fL:g('J_Foot_L'),fR:g('J_Foot_R'),neck:g('J_Neck'),x:f.x,z:f.z,fc:f.facing};}); if(d&&d.u){const fn=path.join(OUT,`${label||h}_${k}.jpg`);fs.writeFileSync(fn,Buffer.from(d.u.split(',')[1],'base64'));delete d.u; shots.push(Object.assign({fn},d));} }
  meta.push({h,label,dur:ok.dur,shots});
  await ev(()=>{const f=fighters[0]; if(f._k26) f._k26=null;});
}
fs.writeFileSync(path.join(OUT,'meta.json'),JSON.stringify(meta,null,1)); await b.close();})().catch(e=>{console.error(e);process.exit(1)});
