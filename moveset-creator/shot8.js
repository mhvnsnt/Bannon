#!/usr/bin/env node
/* CDP screenshot driver for the moveset creator v8 (tightened panels +
   smaller text). Usage: node shot8.js — chrome must already be running
   with --remote-debugging-port=9222, server on 8931 serving app/.
   Screenshots land in shots/ as v8-*.png; geometry (panel rects as %
   of the 390x844 viewport + truncation scan) lands in shots/v8-measure.json.
   Waits for the real 2K arena + Bannon model before shooting editor views
   (polls window.arena2k / window.bannonModel). */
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

/* Measure every panel/header/footer/row rect as % of the 390x844 viewport,
   plus which row names truncate (scrollWidth > clientWidth). */
const MEASURE_EXPR = `(() => {
  const W = 390, H = 844;
  const out = {};
  const sels = ["#hdr", ".fp-moves", ".fp-sub", ".fp-slots-sub", ".fp-slots",
    ".fp-slots-wide", ".fp-fin", ".fp-roster", ".fp-detail", "#ftr",
    ".br-head", "#br-search", "#br-list", "#br-compare", ".br-foot",
    "#br-alpha", ".rb-render", ".rb-mono"];
  sels.forEach((s) => {
    const el = document.querySelector(s);
    if (!el) return;
    const r = el.getBoundingClientRect();
    out[s] = {
      x: +(r.left / W * 100).toFixed(1), y: +(r.top / H * 100).toFixed(1),
      w: +(r.width / W * 100).toFixed(1), h: +(r.height / H * 100).toFixed(1),
      px: [Math.round(r.left), Math.round(r.top), Math.round(r.width), Math.round(r.height)]
    };
  });
  const row = document.querySelector(".k2-row");
  if (row) { const r = row.getBoundingClientRect(); out[".k2-row:first"] = { h_px: Math.round(r.height), h_pct: +(r.height / H * 100).toFixed(2) }; }
  const card = document.querySelector(".slot-card");
  if (card) { const r = card.getBoundingClientRect(); out[".slot-card:first"] = { h_px: Math.round(r.height), h_pct: +(r.height / H * 100).toFixed(2) }; }
  const brow = document.querySelector(".br-row");
  if (brow) { const r = brow.getBoundingClientRect(); out[".br-row:first"] = { h_px: Math.round(r.height), h_pct: +(r.height / H * 100).toFixed(2) }; }
  const trunc = [];
  document.querySelectorAll(".k2-row .row-name, .br-row .br-name").forEach((el) => {
    if (el.scrollWidth > el.clientWidth + 1) trunc.push(el.textContent.trim());
  });
  out["truncated_names"] = trunc;
  const vis = { k2rows: document.querySelectorAll(".k2-row").length,
    slotcards: document.querySelectorAll(".slot-card").length,
    brrows: document.querySelectorAll(".br-row").length };
  out["counts"] = vis;
  return out;
})()`;

const MEASURED = {};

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
    // The 2K26 ring loads separately (loadRing, no ready flag) — poll
    // the group itself so we never shoot an empty floor. Ring lane
    // owns loadRing; this wait only observes ringGroup.children.
    await waitFor(cdp, "!!(window.ringGroup && window.ringGroup.children.length)", 120000, "ring2k26");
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
  try {
    MEASURED[name] = await cdp.eval(MEASURE_EXPR);
  } catch (e) { console.log("  !! measure failed:", e.message); }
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
    await shot("v8-roster.png", "#v=roster", []);
    await shot("v8-roster-chono.png", "#v=roster", [{ click: '[data-action="roster-pick"][data-id="masahiro-chono"]' }]);
  }
  if (all || only === "moves") {
    await shot("v8-chono-moves.png", "#w=masahiro-chono&v=moves", [], { arena: true });
  }
  if (all || only === "slots") {
    await shot("v8-chono-ground.png", "#w=masahiro-chono&v=slots&cat=ground", [], { arena: true });
    await shot("v8-chono-front.png", "#w=masahiro-chono&v=slots&cat=standing&sub=front", [], { arena: true });
  }
  if (all || only === "finishers") {
    await shot("v8-chono-finishers.png", "#w=masahiro-chono&v=finishers", [], { arena: true });
  }
  if (all || only === "browser") {
    await shot("v8-browser.png", "#w=masahiro-chono&v=slots&cat=ground", [
      { click: '.slot-card[data-action="slot"]', waitAfter: 4000 },
    ], { arena: true });
  }
  fs.writeFileSync(path.join(SHOTS, "v8-measure.json"), JSON.stringify(MEASURED, null, 2));
  console.log("wrote v8-measure.json");
  console.log("all shots done");
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
