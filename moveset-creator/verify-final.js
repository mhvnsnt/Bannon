#!/usr/bin/env node
/* FINAL verification for the creator 2K26 ring + arena (FleetCenter).
   Same canvas-dump harness as verify-uv.js, with one change: the page
   is RELOADED before the legacy step. Runs 3 and 4 both died after the
   legacy diag — the tab was exhausted after 3 dumps + 2 ring switches
   (each switch loads a ~2.6MB GLB + barricade; the backgrounded tab
   never GCs). A reload gives the legacy dump a fresh tab.
   Shoots: default, LED, legacy (high is already current from run 4). */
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
  const waitGates = async () => {
    await sleep(8000);
    const t0 = Date.now();
    while (Date.now() - t0 < 150000) {
      if (await ev("window.ringGroup && ringGroup.children.length >= 2 && !!window.bannonModel && !!window.arena2k")) break;
      await sleep(2000);
    }
    await sleep(3000);
  };
  const dump = async (name) => {
    await sleep(1200);
    const dataUrl = await ev(`(()=>{var h=camHome(); var r=h.r;
      camera.position.set(Math.sin(azimuth)*r, 1.05+Math.sin(elevation)*3.2, Math.cos(azimuth)*r);
      camera.lookAt(h.lookX||0, h.lookY, 0);
      renderer.render(scene, camera);
      return renderer.domElement.toDataURL('image/png');})()`);
    if (!dataUrl || !dataUrl.startsWith("data:image/png;base64,")) throw new Error("canvas read failed for " + name);
    fs.writeFileSync(path.join(SHOTS, name), Buffer.from(dataUrl.split(",")[1], "base64"));
    console.log("wrote", name);
  };
  const diag = async () => console.log("  diag:", await ev(`(()=>{var d={ring: ringStyle, ringChildren: ringGroup.children.length,
    arena26: !!window.arena2k26, arena2k: arena2k ? arena2k.name : null, procHidden: procArena ? !procArena.visible : null};
    var am=0, atris=0;
    if (window.arena2k26) arena2k26.traverse(function(o){if(o.isMesh){am++; if(o.geometry&&o.geometry.index) atris+=o.geometry.index.count/3;}});
    d.arenaMeshes=am; d.arenaTris=Math.round(atris);
    return JSON.stringify(d);})()`));
  const home = async () => ev("resetCamera(); CAM_MODEL.r=12.0; CAM_MODEL.lookX=-1.1; CAM_MODEL.lookY=2.3;");
  const clickTo = async (style) => {
    for (let i = 0; i < 3; i++) {
      if (await ev("window.ringStyle") === style) return;
      await ev("document.getElementById('ring-style').click();");
      await sleep(6000);
    }
  };
  await waitGates();
  await diag();
  await clickTo("2k26");
  console.log("  ring now:", await ev("window.ringStyle"));
  await home();
  await dump("arena26-default.png");
  // LED variant at home.
  await clickTo("2k26led");
  await diag();
  await dump("arena26-led.png");
  // RELOAD for a fresh tab, then legacy.
  console.log("  reloading for legacy...");
  await send("Page.navigate", { url: BASE });
  await waitGates();
  await clickTo("legacy");
  await diag();
  await home();
  await dump("arena26-legacy.png");
  ws.close();
  await fetch(CHROME + "/json/close/" + t.id).catch(() => {});
  console.log("done");
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
