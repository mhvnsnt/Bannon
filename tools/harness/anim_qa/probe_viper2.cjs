// probe.cjs — boot, start fight, run JS probes. node probe.cjs OUTJSON [SETS]
const {chromium}=require('playwright-core');const fs=require('fs');const sleep=ms=>new Promise(r=>setTimeout(r,ms));
const src=fs.readFileSync(__dirname+'/anim_qa.cjs','utf8'); const INIT=eval('('+src.slice(src.indexOf('function INIT'),src.indexOf('\nfunction SAMPLER')).trim()+')');
(async()=>{const b=await chromium.launch({executablePath:'/usr/bin/google-chrome',headless:true,args:['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']});
const p=await b.newPage({viewport:{width:480,height:360}}); await p.addInitScript(INIT,process.argv[3]||'');
const logs=[]; p.on('console',m=>{const t=m.text(); if(/CLIP|K26|clip/i.test(t)) logs.push(t.slice(0,200));});
await p.goto('http://127.0.0.1:8765/BANNON_v150.html',{waitUntil:'domcontentloaded',timeout:600000});
const ev=(fn,a)=>p.evaluate(fn,a).catch(e=>({ERR:e.message.slice(0,200)}));
const gs=()=>ev(()=>{try{return new Function('return gameState')()}catch(e){return null}});
for(let i=0;i<600&&(await gs())!=='menu';i++)await sleep(500); console.log(new Date().toISOString(),'menu',await gs());
await ev(a=>{window.__SEQ_SKIP_ALL=true;window.MATCH_SETUP={p1Name:a[0],p2Name:a[1],p1Control:'YOU',p2Control:'CPU'};startFight();},[process.env.P1||'STING',process.env.P2||'VIPER']);
for(let i=0;i<300&&(await gs())!=='fight';i++)await sleep(500); console.log(new Date().toISOString(),'fight',await gs());
for(let i=0;i<240;i++){const ok=await ev(()=>fighters.length>=2&&!!fighters[0].model&&!!fighters[1].model);if(ok===true)break;await sleep(500);}
console.log(new Date().toISOString(),'models'); await sleep(12000);
await ev(()=>{ window.__VT(true); });
const r=await ev(async()=>{
  const f=fighters[1], m=f.model; const pos=m.position; let _y=pos.y; const W={}; const rec=[]; let fr=0;
  Object.defineProperty(pos,'y',{get(){return _y;},set(v){ if(v<0.6 && _y>=0.6 || v<0.5){ const st=(new Error().stack||'').split('\n').slice(2,5).map(x=>x.trim().replace(/https?:\/\/[^ ]*\//,'')).join(' < '); W[st]=(W[st]||0)+1; } _y=v; },configurable:true});
  window.__hooks.push(()=>{ fr++; const J=f.J||{}; const pel=J.pelvis||J.hips||J.p; rec.push([fr,f.state,+_y.toFixed(3), pel&&pel.y!=null?+pel.y.toFixed(3):null, f.isPlayer, f.ragdoll, f._ai&&f._ai.mode, f.aiState||null, f.isDown&&f.isDown()]); });
  await new Promise(res=>setTimeout(res,90000));
  return {writers:Object.entries(W).sort((a,b)=>b[1]-a[1]).slice(0,15), Jkeys:Object.keys(f.J||{}).slice(0,30), rec:rec.filter((x,i)=>i%2===0).slice(0,200)};
});
fs.writeFileSync(process.argv[2],JSON.stringify(r,null,1)); console.log(JSON.stringify(r).slice(0,3000)); await b.close();})().catch(e=>{console.error(e);process.exit(1)});
