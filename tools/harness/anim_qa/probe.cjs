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
await sleep(20000);
const r=await ev(()=>{const S=(typeof STUDIO!=='undefined')?STUDIO:null; const keys=S&&S.clips?Object.keys(S.clips):[];
 return {CLIP_GZ:window.__CLIP_GZ, nClips:keys.length, k26:keys.filter(k=>/^K26_/.test(k)).length, sample:keys.slice(0,15),
  combat:window.BANNON_K26_COMBAT&&window.BANNON_K26_COMBAT.stats&&window.BANNON_K26_COMBAT.stats(), k26stats:window.BANNON_K26&&BANNON_K26.stats()};});
r.logs=logs.slice(0,40); fs.writeFileSync(process.argv[2],JSON.stringify(r,null,1)); console.log(JSON.stringify(r).slice(0,3000)); await b.close();})().catch(e=>{console.error(e);process.exit(1)});
