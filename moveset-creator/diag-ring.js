#!/usr/bin/env node
/* One-shot CDP diag: dump every mesh in the creator's ringGroup with its
   name + material color/emissive, to find why the floor reads pink. */
"use strict";
const BASE = "http://127.0.0.1:8931/index.html#w=masahiro-chono&v=moves";
const CHROME = "http://127.0.0.1:9222";
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

(async () => {
  const res = await fetch(CHROME + "/json/new?" + encodeURIComponent(BASE), { method: "PUT" });
  const t = await res.json();
  const ws = new WebSocket(t.webSocketDebuggerUrl);
  await new Promise((resolve, reject) => { ws.onopen = resolve; ws.onerror = reject; });
  let id = 0;
  const pending = new Map();
  ws.onmessage = (ev) => {
    const m = JSON.parse(ev.data);
    if (m.id && pending.has(m.id)) {
      const { res: r } = pending.get(m.id);
      pending.delete(m.id);
      r(m.result);
    }
  };
  const send = (method, params) => new Promise((res) => {
    const i = ++id;
    pending.set(i, { res });
    ws.send(JSON.stringify({ id: i, method, params: params || {} }));
  });
  const ev = async (expr) => {
    const r = await send("Runtime.evaluate", { expression: expr, returnByValue: true });
    return r && r.result ? r.result.value : undefined;
  };
  await send("Emulation.setDeviceMetricsOverride", { width: 390, height: 844, deviceScaleFactor: 1, mobile: true });
  await send("Page.enable");
  await send("Network.enable");
  await send("Network.setCacheDisabled", { cacheDisabled: true });
  await sleep(8000);
  const t0 = Date.now();
  while (Date.now() - t0 < 90000) {
    if (await ev("window.ringGroup && ringGroup.children.length >= 2")) break;
    await sleep(2000);
  }
  await sleep(2000);
  const dump = await ev(`(()=>{var out=[];
    ringGroup.traverse(function(o){if(!o.isMesh) return;
      var m=o.material||{};
      var c=m.color?('#'+m.color.getHexString()):null;
      var e=m.emissive?('#'+m.emissive.getHexString()):null;
      out.push(o.name+' | color='+c+' emissive='+e+' ei='+(m.emissiveIntensity)+' type='+(m.type||'?'));
    });
    return out.join('\\n');})()`);
  console.log(dump);
  // scene lights, for the pink question
  const lights = await ev(`(()=>{var out=[];
    scene.traverse(function(o){if(o.isLight) out.push(o.type+' #'+(o.color?o.color.getHexString():'?')+' i='+o.intensity+' @'+[o.position.x,o.position.y,o.position.z].map(function(v){return Math.round(v*10)/10;}).join(','));
    });
    return out.join('\\n');})()`);
  console.log("--- lights ---");
  console.log(lights);
  ws.close();
  await fetch(CHROME + "/json/close/" + t.id).catch(() => {});
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
