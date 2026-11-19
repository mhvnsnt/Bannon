#!/usr/bin/env node
// entrance_flow_summary.cjs <sampler.json> — prints a compact event log from sampler.json: phase changes, zone/vis/hold changes, announcements, overlap
const T = require(require('path').resolve(process.argv[2]));
let prev = {};
const out = [];
for (const t of T){
  const key = [];
  const fs = t.f.slice(0,2);
  const s = fs.map(f => `${f.n}:${f.zone}${f.ent?'/'+f.ph:''}${f.hold?'/HELD':''}${f.vis===false?'/INVISIBLE':''}`).join(' | ');
  const line = `${t.gs} ${s} || ann="${t.ann}"${t.chips.skip?' [TAP TO SKIP]':''}`;
  if (line !== prev.line){ out.push(`t=${t.t.toFixed(1)} ` + line + '  pos ' + fs.map(f=>`${f.n}(${f.x},${f.z})`).join(' ')); prev.line = line; }
  if (fs.length===2){ const d = Math.hypot(fs[0].x-fs[1].x, fs[0].z-fs[1].z); if (d < 0.35 && !prev.ov){ out.push(`t=${t.t.toFixed(1)} !! OVERLAP d=${d.toFixed(2)} ` + fs.map(f=>`${f.n}(${f.x},${f.z},${f.zone},${f.vis===false?'inv':'vis'})`).join(' ')); prev.ov=1;} if (d>=0.35) prev.ov=0; }
  for (const f of fs){ const k=f.n; const p=prev[k]; if (p && Math.hypot(f.x-p.x,f.z-p.z)>1.2) out.push(`t=${t.t.toFixed(1)} !! JUMP ${k} (${p.x},${p.z})->(${f.x},${f.z}) zone ${f.zone} ${f.hold?'HELD':''}`); prev[k]={x:f.x,z:f.z}; }
}
console.log(out.join('\n'));
