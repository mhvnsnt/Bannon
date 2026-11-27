// probe.cjs — boot, start fight, run JS probes. node probe.cjs OUTJSON [SETS]
const {chromium}=require('playwright-core');const fs=require('fs');const sleep=ms=>new Promise(r=>setTimeout(r,ms));
const src=fs.readFileSync(__dirname+'/anim_qa.cjs','utf8'); const INIT=eval('('+src.slice(src.indexOf('function INIT'),src.indexOf('\nfunction SAMPLER')).trim()+')');
(async()=>{const b=await chromium.launch({executablePath:'/usr/bin/google-chrome',headless:true,args:['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']});
const p=await b.newPage({viewport:{width:480,height:360}}); await p.addInitScript(INIT,process.argv[3]||'');
const logs=[]; p.on('console',m=>{const t=m.text(); if(/CLIP|K26|clip/i.test(t)) logs.push(t.slice(0,200));});
await p.goto('http://127.0.0.1:8765/BANNON_v150.html',{waitUntil:'domcontentloaded',timeout:600000});
const ev=(fn,a)=>p.evaluate(fn,a).catch(e=>({ERR:e.message.slice(0,200)}));
const gs=()=>ev(()=>{try{return new Function('return gameState')()}catch(e){return null}});
for(let i=0;i<600&&(await gs())!=='menu';i++)await sleep(500);
await ev(a=>{window.__SEQ_SKIP_ALL=true;window.MATCH_SETUP={p1Name:a[0],p2Name:a[1],p1Control:'YOU',p2Control:'CPU'};startFight();},[process.env.P1||'STING',process.env.P2||'VIPER']);
for(let i=0;i<300&&(await gs())!=='fight';i++)await sleep(500);
for(let i=0;i<240;i++){const ok=await ev(()=>fighters.length>=2&&!!fighters[0].model&&!!fighters[1].model);if(ok===true)break;await sleep(500);}
await sleep(15000);
await ev(()=>{ window.__VT(true); });
const r=await ev(async()=>{
  const f=fighters[1], m=f.model; let fa=null; m.traverse(o=>{ if(o.isBone&&/RightForeArm$/.test(o.name)) fa=o; });
  const q=fa.quaternion, orig=q._onChangeCallback; const W={}; let frame=0, seq=[];
  q._onChange(function(){ try{ const st=(new Error().stack||'').split('\n').slice(2,6).map(x=>x.trim().replace(/https?:\/\/[^ ]*\//,'')).join(' < '); W[st]=(W[st]||0)+1; seq.push(frame+':'+st.slice(0,80)+' | '+[q.x,q.y,q.z,q.w].map(v=>v.toFixed(2)).join(',')); }catch(e){} orig&&orig(); });
  const um=window.updateFighterModel; 
  const per=[]; window.__hooks.push(()=>{ frame++; per.push([frame, f.state, [q.x,q.y,q.z,q.w].map(v=>+v.toFixed(3)), +m.position.y.toFixed(3)]); });
  await new Promise(res=>setTimeout(res,6000));
  return {writers:Object.entries(W).sort((a,b)=>b[1]-a[1]).slice(0,25), per:per.slice(0,40), seq:seq.slice(0,120)};
});
r.logs=logs.slice(0,40); fs.writeFileSync(process.argv[2],JSON.stringify(r,null,1)); console.log(JSON.stringify(r).slice(0,3000)); await b.close();})().catch(e=>{console.error(e);process.exit(1)});
