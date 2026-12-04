#!/usr/bin/env node
/* Pink-floor isolation: shoot the creator, then hide the barricade meshes,
   then hide the mattress meshes, shooting after each step. Decisive test
   for which part of the 2K26 barricade GLB renders pink. */
"use strict";
const fs = require("fs");
const path = require("path");
const BASE = "http://127.0.0.1:8931/index.html#w=masahiro-chono&v=moves";
const SHOTS = path.join(__dirname, "shots");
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
    if (await ev("window.ringGroup && ringGroup.children.length >= 2 && !!window.bannonModel")) break;
    await sleep(2000);
  }
  await sleep(3000);
  const snap = async (name) => {
    await sleep(1500);
    /* CDP Page.captureScreenshot hangs under this load; read the WebGL
       canvas directly instead — a synchronous render + toDataURL in
       one eval works even without preserveDrawingBuffer. */
    const dataUrl = await ev("renderer.render(scene, camera); renderer.domElement.toDataURL('image/png')");
    if (!dataUrl || !dataUrl.startsWith("data:image/png;base64,")) throw new Error("canvas read failed for " + name);
    fs.writeFileSync(path.join(SHOTS, name), Buffer.from(dataUrl.split(",")[1], "base64"));
    console.log("wrote", name);
  };
  await snap("pink-baseline.png");
  await ev(`ringGroup.traverse(function(o){if(o.isMesh&&(o.name.indexOf('barricade_')===0||o.name.indexOf('mattress_')===0)) o.visible=false;})`);
  await snap("pink-nobarricade.png");
  await ev(`ringGroup.traverse(function(o){if(o.isMesh&&(o.name.indexOf('barricade_')===0||o.name.indexOf('mattress_')===0)) o.visible=true;})`);
  await ev(`ringGroup.traverse(function(o){if(o.isMesh&&o.name.indexOf('mattress_')===0) o.visible=false;})`);
  await snap("pink-nomattress.png");
  await ev(`ringGroup.traverse(function(o){if(o.isMesh&&o.name.indexOf('mattress_')===0) o.visible=true;})`);
  await ev(`ringGroup.traverse(function(o){if(o.isMesh&&o.name.indexOf('barricade_')===0&&o.name.indexOf('Straight')<0) o.visible=false;})`);
  await snap("pink-noled.png");
  ws.close();
  await fetch(CHROME + "/json/close/" + t.id).catch(() => {});
  console.log("done");
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
