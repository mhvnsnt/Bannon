#!/usr/bin/env node
/* CDP screenshot driver for the CREATOR 2K RING verification.
   Usage: node shot-ring.js [moves|led|legacy|all]
   Chrome must already be running with --remote-debugging-port=9222 and the
   local server on 127.0.0.1:8931 serving app/.
   Shoots the creator with the real 2K26 ring (default cloth), the LED
   variant, and the legacy procedural ring, phone + desktop widths, and
   logs ring diagnostics (style, group children, mesh counts, errors). */
"use strict";
const fs = require("fs");
const path = require("path");
const BASE = "http://127.0.0.1:8931/index.html";
const SHOTS = path.join(__dirname, "shots");
const CHROME = "http://127.0.0.1:9222";

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function newTarget(url) {
  const res = await fetch(CHROME + "/json/new?" + encodeURIComponent(url), { method: "PUT" });
  return res.json();
}
async function closeTarget(id) {
  await fetch(CHROME + "/json/close/" + id).catch(() => {});
}

class CDP {
  constructor(wsUrl) { this.wsUrl = wsUrl; this.id = 0; this.pending = new Map(); }
  connect() {
    return new Promise((resolve, reject) => {
      this.ws = new WebSocket(this.wsUrl);
      this.ws.onopen = resolve;
      this.ws.onerror = reject;
      this.ws.onmessage = (ev) => {
        const m = JSON.parse(ev.data);
        if (m.id && this.pending.has(m.id)) {
          const { res, rej } = this.pending.get(m.id);
          this.pending.delete(m.id);
          m.error ? rej(new Error(JSON.stringify(m.error))) : res(m.result);
        }
      };
    });
  }
  send(method, params) {
    const id = ++this.id;
    return new Promise((res, rej) => {
      this.pending.set(id, { res, rej });
      this.ws.send(JSON.stringify({ id, method, params: params || {} }));
    });
  }
  async eval(expr) {
    const r = await this.send("Runtime.evaluate", { expression: expr, returnByValue: true });
    return r && r.result ? r.result.value : undefined;
  }
  close() { this.ws.close(); }
}

async function waitFor(cdp, expr, timeoutMs, label) {
  const t0 = Date.now();
  while (Date.now() - t0 < timeoutMs) {
    try {
      if (await cdp.eval(expr)) { console.log("  ok:", label, Math.round((Date.now() - t0) / 1000) + "s"); return true; }
    } catch (e) {}
    await sleep(2000);
  }
  console.log("  TIMEOUT:", label);
  return false;
}

async function ringDiag(cdp) {
  return cdp.eval(`(()=>{var d={}; d.style=window.ringStyle;
    d.children=window.ringGroup?ringGroup.children.length:0;
    var meshes=0,tris=0;
    if(window.ringGroup) ringGroup.traverse(function(o){if(o.isMesh){meshes++; if(o.geometry&&o.geometry.index) tris+=o.geometry.index.count/3;}});
    d.meshes=meshes; d.tris=Math.round(tris);
    d.bannonY=window.bannonModel?bannonModel.position.y:null;
    d.matY=window.matY?matY():null;
    d.button=document.getElementById('ring-style')?document.getElementById('ring-style').textContent:null;
    return JSON.stringify(d);})()`);
}

async function shot(name, hash, opts) {
  opts = opts || {};
  const w = opts.width || 390, h = opts.height || 844;
  const t = await newTarget(BASE + hash);
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Emulation.setDeviceMetricsOverride", {
    width: w, height: h, deviceScaleFactor: 1, mobile: w < 600,
  });
  await cdp.send("Page.enable");
  await cdp.send("Network.enable");
  await cdp.send("Network.setCacheDisabled", { cacheDisabled: true });
  await cdp.send("Runtime.enable");
  const errors = [];
  cdp.ws.addEventListener("message", (ev) => {
    try {
      const m = JSON.parse(ev.data);
      if (m.method === "Runtime.exceptionThrown") errors.push((m.params.exceptionDetails.exception || {}).description || "exception");
      if (m.method === "Runtime.consoleAPICalled" && m.params.type === "error") errors.push(m.params.args.map((a) => a.value || a.description).join(" "));
    } catch (e) {}
  });
  await sleep(6000); // roster + library + wrestler file
  await waitFor(cdp, "!!window.threeReady", 60000, "threeReady");
  await waitFor(cdp, "!!window.bannonModel", 120000, "bannonModel");
  await waitFor(cdp, "!!window.arena2k", 120000, "arena2k (real 2K19 arena)");
  await waitFor(cdp, "window.ringGroup && ringGroup.children.length >= 2", 60000, "ring+barricade loaded");
  await sleep(2000);
  for (const a of opts.actions || []) {
    if (a.click) {
      const r = await cdp.eval(`(()=>{var el=document.querySelector(${JSON.stringify(a.click)}); if(!el) return 'MISSING'; el.click(); return 'OK';})()`);
      if (r === "MISSING") console.log("  !! click target missing:", a.click);
      await sleep(a.waitAfter || 4000);
    } else if (a.wait) {
      await sleep(a.wait);
    } else if (a.eval) {
      await cdp.eval(a.eval);
      await sleep(a.waitAfter || 1000);
    }
  }
  console.log("  diag:", await ringDiag(cdp));
  if (errors.length) console.log("  JS ERRORS:", errors.slice(0, 5));
  const s = await Promise.race([
    cdp.send("Page.captureScreenshot", { format: "png" }),
    sleep(90000).then(() => { throw new Error("screenshot timeout 90s"); }),
  ]);
  fs.writeFileSync(path.join(SHOTS, name), Buffer.from(s.data, "base64"));
  console.log("wrote", name);
  cdp.close();
  await closeTarget(t.id);
}

(async () => {
  const only = process.argv[2] || "all";
  if (only === "all" || only === "moves") {
    // Default 2K26 cloth ring, phone + desktop.
    await shot("ring2k26-creator-phone.png", "#w=masahiro-chono&v=moves", {});
    await shot("ring2k26-creator-wide.png", "#w=masahiro-chono&v=moves", { width: 1024, height: 640 });
  }
  if (only === "wide") {
    await shot("ring2k26-creator-wide.png", "#w=masahiro-chono&v=moves", { width: 1024, height: 640 });
  }
  if (only === "all" || only === "led") {
    // One tap on RING -> 2K26 LED variant.
    await shot("ring2k26led-creator-wide.png", "#w=masahiro-chono&v=moves", {
      width: 1024, height: 640,
      actions: [{ click: "#ring-style", waitAfter: 6000 }],
    });
  }
  if (only === "all" || only === "legacy") {
    // Two taps -> legacy procedural ring.
    await shot("ring-legacy-creator-wide.png", "#w=masahiro-chono&v=moves", {
      width: 1024, height: 640,
      actions: [{ click: "#ring-style", waitAfter: 6000 }, { click: "#ring-style", waitAfter: 6000 }],
    });
  }
  console.log("all ring shots done");
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
