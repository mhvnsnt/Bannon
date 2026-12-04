#!/usr/bin/env node
/* CDP screenshot driver for the moveset creator v7 (full-screen preview
   + floating panels). Usage: node shot7.js — chrome must already be
   running with --remote-debugging-port=9222. Screenshots land in shots/.
   Waits for the real 2K arena + Bannon model before shooting editor views
   (polls window.arena2k / window.bannonModel — app.js is a classic
   script, so its top-level vars are window properties). */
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

async function shot(name, hash, actions, opts) {
  opts = opts || {};
  const t = await newTarget(BASE + hash);
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Emulation.setDeviceMetricsOverride", {
    width: 390, height: 844, deviceScaleFactor: 1, mobile: true,
  });
  await cdp.send("Page.enable");
  await cdp.send("Network.enable");
  await cdp.send("Network.setCacheDisabled", { cacheDisabled: true });
  await sleep(6000); // roster + library + wrestler file
  if (opts.arena) {
    await waitFor(cdp, "!!window.threeReady", 60000, "threeReady");
    await waitFor(cdp, "!!window.bannonModel", 120000, "bannonModel");
    await waitFor(cdp, "!!window.arena2k", 120000, "arena2k (real 2K19 arena)");
    await sleep(2000); // let the last textures land
  }
  for (const a of actions || []) {
    if (a.click) {
      const r = await cdp.eval(`(()=>{var el=document.querySelector(${JSON.stringify(a.click)}); if(!el) return 'MISSING'; el.click(); return 'OK';})()`);
      if (r === "MISSING") console.log("  !! click target missing:", a.click);
      await sleep(a.waitAfter || 3000);
    } else if (a.wait) {
      await sleep(a.wait);
    } else if (a.eval) {
      await cdp.eval(a.eval);
      await sleep(a.waitAfter || 1000);
    }
  }
  const s = await cdp.send("Page.captureScreenshot", { format: "png" });
  fs.writeFileSync(path.join(SHOTS, name), Buffer.from(s.data, "base64"));
  console.log("wrote", name);
  cdp.close();
  await closeTarget(t.id);
}

(async () => {
  const only = process.argv[2]; // optional: shoot just one (roster|moves|slots|finishers|browser)
  const all = !only;
  if (all || only === "roster") {
    await shot("v7-roster.png", "#v=roster", []);
    await shot("v7-roster-chono.png", "#v=roster", [{ click: '[data-action="roster-pick"][data-id="masahiro-chono"]' }]);
  }
  if (all || only === "moves") {
    await shot("v7-chono-moves.png", "#w=masahiro-chono&v=moves", [], { arena: true });
  }
  if (all || only === "slots") {
    await shot("v7-chono-ground.png", "#w=masahiro-chono&v=slots&cat=ground", [], { arena: true });
    await shot("v7-chono-front.png", "#w=masahiro-chono&v=slots&cat=standing&sub=front", [], { arena: true });
  }
  if (all || only === "finishers") {
    await shot("v7-chono-finishers.png", "#w=masahiro-chono&v=finishers", [], { arena: true });
  }
  if (all || only === "browser") {
    await shot("v7-browser.png", "#w=masahiro-chono&v=slots&cat=ground", [
      { click: '.slot-card[data-action="slot"]', waitAfter: 4000 },
    ], { arena: true });
  }
  console.log("all shots done");
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
