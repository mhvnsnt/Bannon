#!/usr/bin/env node
/* Post-fix verification for the creator 2K26 ring. One page load, canvas
   dumps (CDP Page.captureScreenshot hangs under this load — canvas reads
   are reliable). Shoots: default view, high wide, corner closeup, LED
   variant, legacy variant. */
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
  while (Date.now() - t0 < 120000) {
    if (await ev("window.ringGroup && ringGroup.children.length >= 2 && !!window.bannonModel && !!window.arena2k")) break;
    await sleep(2000);
  }
  await sleep(3000);
  const dump = async (name) => {
    await sleep(1200);
    const dataUrl = await ev("renderer.render(scene, camera); renderer.domElement.toDataURL('image/png')");
    if (!dataUrl || !dataUrl.startsWith("data:image/png;base64,")) throw new Error("canvas read failed for " + name);
    fs.writeFileSync(path.join(SHOTS, name), Buffer.from(dataUrl.split(",")[1], "base64"));
    console.log("wrote", name);
  };
  const diag = async () => console.log("  diag:", await ev("JSON.stringify({style: ringStyle, children: ringGroup.children.length, matY: matY(), bannonY: bannonModel.position.y})"));
  await diag();
  await dump("fix-default.png");
  // High wide: see the whole ring + barricade layout.
  await ev("azimuth=0.12; elevation=1.4; CAM_MODEL.r=16; CAM_MODEL.lookX=0; CAM_MODEL.lookY=0;");
  await dump("fix-high.png");
  // Corner closeup: front-right corner post / turnbuckle / rope junction.
  await ev("azimuth=0.785; elevation=0.35; CAM_MODEL.r=6; CAM_MODEL.lookX=2.0; CAM_MODEL.lookY=1.5;");
  await dump("fix-corner.png");
  // Back to home, then LED variant.
  await ev("resetCamera();");
  await ev("document.getElementById('ring-style').click();");
  await sleep(6000);
  await diag();
  await dump("fix-led.png");
  // Legacy variant.
  await ev("document.getElementById('ring-style').click();");
  await sleep(6000);
  await diag();
  await dump("fix-legacy.png");
  ws.close();
  await fetch(CHROME + "/json/close/" + t.id).catch(() => {});
  console.log("done");
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
