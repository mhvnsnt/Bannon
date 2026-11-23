#!/usr/bin/env node
/* Verification for the creator 2K26 ARENA (FleetCenter) + ring.
   One page load, canvas dumps (CDP Page.captureScreenshot hangs under
   this load). The dump sets the camera position directly before each
   render: rAF doesn't run in a backgrounded CDP tab, so camera vars
   set by eval otherwise never take effect (that bug made fix-high /
   fix-corner identical to fix-default in the last run).
   Shoots: default, high wide, corner closeup, LED variant, legacy. */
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
  while (Date.now() - t0 < 150000) {
    if (await ev("window.ringGroup && ringGroup.children.length >= 2 && !!window.bannonModel && !!window.arena2k")) break;
    await sleep(2000);
  }
  await sleep(3000);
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
  await diag();
  /* Normalize the ring to 2k26: the shared Chrome profile may persist
     a stored style (a prior run ended on legacy). Click until 2k26. */
  for (let i = 0; i < 2; i++) {
    if (await ev("window.ringStyle") === "2k26") break;
    await ev("document.getElementById('ring-style').click();");
    await sleep(6000);
  }
  console.log("  ring now:", await ev("window.ringStyle"));
  await home();
  await dump("arena26-default.png");
  // High wide: the whole bowl + stage + titantron.
  await ev("azimuth=0.12; elevation=1.35; CAM_MODEL.r=30; CAM_MODEL.lookX=0; CAM_MODEL.lookY=6;");
  await dump("arena26-high.png");
  // Stage view: turn around to face the titantron/stage (-z).
  await ev("azimuth=3.14; elevation=0.35; CAM_MODEL.r=20; CAM_MODEL.lookX=0; CAM_MODEL.lookY=5;");
  await dump("arena26-stage.png");
  // Corner closeup: front-right post / turnbuckle / rope junction.
  await ev("azimuth=0.785; elevation=0.35; CAM_MODEL.r=6; CAM_MODEL.lookX=2.0; CAM_MODEL.lookY=1.5;");
  await dump("arena26-corner.png");
  // LED variant at home.
  await home();
  await ev("document.getElementById('ring-style').click();");
  await sleep(6000);
  await diag();
  await dump("arena26-led.png");
  // Legacy ring at home.
  await ev("document.getElementById('ring-style').click();");
  await sleep(6000);
  await diag();
  await dump("arena26-legacy.png");
  ws.close();
  await fetch(CHROME + "/json/close/" + t.id).catch(() => {});
  console.log("done");
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
