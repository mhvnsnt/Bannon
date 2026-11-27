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
console.log(new Date().toISOString(),'models'); await sleep(8000);
const HASHES=require('fs').readFileSync(process.env.HASHES,'utf8').split(/\s+/).filter(Boolean);
await ev(()=>{ window.__hold=true; });
const r=await ev(async(H)=>{
  const f=fighters.find(x=>x.model&&x.model.userData.rig2k); if(!f) return {err:'no rig2k fighter'};
  const m=f.model, K=window.BANNON_K26; const pick=re=>{let b=null;m.traverse(o=>{if(!b&&o.isBone&&re.test(o.name))b=o;});return b;};
  const J={root:pick(/^J_Root$/),hips:pick(/^J_Hips$/),head:pick(/^J_Head$/),chest:pick(/^J_(Chest|Spine2)$/),hL:pick(/^J_(Hand|Wrist)_L$/),hR:pick(/^J_(Hand|Wrist)_R$/),fL:pick(/^J_(Foot|Ankle)_L$/),fR:pick(/^J_(Foot|Ankle)_R$/),tL:pick(/^J_(Toe|Ball)[A-Za-z0-9]*_L$/),tR:pick(/^J_(Toe|Ball)[A-Za-z0-9]*_R$/)};
  const names={}; for(const k in J) names[k]=J[k]&&J[k].name;
  const byHash={}; m.traverse(o=>{ if(o.isBone&&o.name){ byHash[K.fnv64(o.name)]=o; if(!o.userData.__k26restP) o.userData.__k26restP=o.position.clone(); if(!o.userData.__rq) o.userData.__rq=o.quaternion.clone(); } });
  const inv=new THREE.Matrix4(), v=new THREE.Vector3(), q=new THREE.Quaternion(); const out={names, clips:{}};
  const SK=/^(J_Opponent|J_Dock|J_anim_origin|J_Cam)/;
  for(const h of H){
    try{
      const c=await K.load(h); const N=c.frames, S=[];
      for(const o of Object.values(byHash)){ o.position.copy(o.userData.__k26restP); o.quaternion.copy(o.userData.__rq); }
      const T=c.bones.map(t=>({b:byHash[t.hash],t})).filter(x=>x.b&&!SK.test(x.b.name));
      const NS=12;
      for(let s=0;s<NS;s++){ const i=Math.round(s*(N-1)/(NS-1));
        for(const {b,t} of T){ const a=t.q[Math.min(i,t.q.length-1)]; if(a) b.quaternion.set(a[1],-a[2],-a[3],a[0]); const rp=b.userData.__k26restP;
          if(t.t&&t.t.length){ const p=t.t[Math.min(i,t.t.length-1)]; b.position.set(rp.x+p[0]*0.01, rp.y-p[1]*0.01, rp.z-p[2]*0.01); } }
        m.updateMatrixWorld(true); inv.copy(m.matrixWorld).invert(); const fr={};
        for(const k in J){ if(J[k]){ J[k].getWorldPosition(v); v.applyMatrix4(inv); v.multiplyScalar(m.scale.y||1); fr[k]=[+v.x.toFixed(3),+v.y.toFixed(3),+v.z.toFixed(3)]; } }
        S.push(fr); }
      out.clips[h]={mid:c.motion_id,frames:N,fps:c.fps,src:c.source_file,S};
    }catch(e){ out.clips[h]={err:String(e&&e.message||e).slice(0,100)}; }
  }
  return out;
},HASHES);
fs.writeFileSync(process.argv[2],JSON.stringify(r,null,1)); console.log(JSON.stringify(r).slice(0,3000)); await b.close();})().catch(e=>{console.error(e);process.exit(1)});
