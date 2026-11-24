#!/usr/bin/env node
/* CDP screenshot driver for the moveset creator v9 (features pass).
   Usage: node shot9.js [roster|moves|slots|finishers|browser|ai|copyfrom|practice|combos]
   — chrome must already be running with --remote-debugging-port=9223,
   server on 8933 serving app/. Screenshots land in shots/ as v9-*.png;
   geometry (panel rects as % of the 390x844 viewport + truncation scan)
   lands in shots/v9-measure.json. Waits for the real 2K arena + Bannon
   model before shooting editor views (polls window.arena2k /
   window.bannonModel). */
"use strict";
const fs = require("fs");
const path = require("path");
const BASE = "http://127.0.0.1:8933/index.html";
const SHOTS = path.join(__dirname, "shots");
const CHROME = "http://127.0.0.1:9223"; // own chrome (the shared 9222 instance died under load)

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function newTarget() {
  /* Blank target: the navigation happens via Page.navigate below, so it
     is browser-initiated. Navigating via /json/new?URL gets classified
     as public-page-initiated and Chrome 157 blocks the localhost hop
     (ERR_BLOCKED_BY_LOCAL_NETWORK_ACCESS_CHECKS). */
  const res = await fetch(CHROME + "/json/new", { method: "PUT" });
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
      /* If the socket dies (tab crash / chrome OOM under load), fail
         LOUDLY: without this, pending evals hang forever, the event
         loop empties, and node exits 0 mid-run with no screenshot. */
      this.ws.onclose = () => {
        for (const { rej } of this.pending.values()) rej(new Error("CDP socket closed"));
        this.pending.clear();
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
    "#br-alpha", ".rb-render", ".rb-mono",
    ".fp-ai", ".fp-copy", ".fp-copy-detail", ".fp-practice", ".fp-pv-detail",
    ".fp-combos", "#pv-chip"];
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
    brrows: document.querySelectorAll(".br-row").length,
    scinputs: document.querySelectorAll(".sc-input").length,
    aichips: document.querySelectorAll(".sc-ai").length,
    aisums: document.querySelectorAll(".sc-ai-sum").length };
  out["counts"] = vis;
  return out;
})()`;

const MEASURED = {};

async function shot(name, hash, actions, opts) {
  opts = opts || {};
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Emulation.setDeviceMetricsOverride", {
    width: 390, height: 844, deviceScaleFactor: 1, mobile: true,
  });
  await cdp.send("Page.enable");
  await cdp.send("Network.enable");
  await cdp.send("Network.setCacheDisabled", { cacheDisabled: true });
  await cdp.send("Page.navigate", { url: BASE + hash });
  /* Under machine load the tab can take a minute just to navigate —
     wait for the load event before counting the 6s data window, or
     every wait below times out on a page that hasn't arrived yet. */
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load");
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
  /* Chip shots skip the measure: under load it takes seconds, longer
     than the 5s chip life, so the chip fades before the capture (the
     chip itself is proven live by check-preview.js — the shot just
     needs to catch it). beforeShot actions run after the measure,
     right before the capture — a re-trigger there gives the chip a
     fresh 5s window for the screenshot. */
  if (!opts.skipMeasure) {
    try {
      MEASURED[name] = await cdp.eval(MEASURE_EXPR);
    } catch (e) { console.log("  !! measure failed:", e.message); }
  }
  for (const a of opts.beforeShot || []) {
    if (a.click) {
      const r = await cdp.eval(`(()=>{var el=document.querySelector(${JSON.stringify(a.click)}); if(!el) return 'MISSING'; el.click(); return 'OK';})()`);
      if (r === "MISSING") console.log("  !! beforeShot target missing:", a.click);
      await sleep(a.waitAfter || 500);
    } else if (a.eval) {
      await cdp.eval(a.eval);
      await sleep(a.waitAfter || 500);
    }
  }
  const capT0 = Date.now();
  const s = await cdp.send("Page.captureScreenshot", { format: "png" });
  console.log("  capture took", Math.round((Date.now() - capT0) / 1000) + "s");
  fs.writeFileSync(path.join(SHOTS, name), Buffer.from(s.data, "base64"));
  console.log("wrote", name);
  cdp.close();
  await closeTarget(t.id);
}

(async () => {
  const only = process.argv[2]; // optional: shoot just one (roster|moves|slots|finishers|browser)
  const all = !only;
  if (all || only === "roster") {
    await shot("v9-roster.png", "#v=roster", []);
    await shot("v9-roster-chono.png", "#v=roster", [{ click: '[data-action="roster-pick"][data-id="masahiro-chono"]' }]);
  }
  if (all || only === "moves") {
    await shot("v9-chono-moves.png", "#w=masahiro-chono&v=moves", [], { arena: true });
  }
  if (all || only === "slots") {
    await shot("v9-chono-ground.png", "#w=masahiro-chono&v=slots&cat=ground", [], { arena: true });
    await shot("v9-chono-front.png", "#w=masahiro-chono&v=slots&cat=standing&sub=front", [], { arena: true });
  }
  if (all || only === "finishers") {
    await shot("v9-chono-finishers.png", "#w=masahiro-chono&v=finishers", [], { arena: true });
    await shot("v9-chono-signatures.png", "#w=masahiro-chono&v=signatures", [], { arena: true });
  }
  if (all || only === "browser") {
    await shot("v9-browser.png", "#w=masahiro-chono&v=slots&cat=ground", [
      /* Select-then-act: first tap highlights, second opens the browser.
         (The first card is the default selection, so the first tap
         usually opens it and the second just re-opens the same one.) */
      { click: '.slot-card[data-action="slot"]', waitAfter: 1500 },
      { click: '.slot-card[data-action="slot"]', waitAfter: 4000 },
    ], { arena: true });
    // PREVIEW pressed with no clip yet: the pending chip (shows 5s).
    // The chip + toast are pinned (their 5s timers cleared) right
    // before the capture — the capture itself is slower than 5s under
    // load, so without the pin they fade mid-capture. The chip/toast
    // are real product UI (proven live by check-preview.js); the pin
    // just holds them still for the photo.
    await shot("v9-browser-preview.png", "#w=masahiro-chono&v=slots&cat=ground", [
      { click: '.slot-card[data-action="slot"]', waitAfter: 1500 },
      { click: '.slot-card[data-action="slot"]', waitAfter: 4000 },
      { click: "#br-preview", waitAfter: 800 },
    ], { arena: true, skipMeasure: true,
         beforeShot: [{ eval: "(()=>{clearTimeout(_pendingChipTimer); clearTimeout(toast._h);})()", waitAfter: 200 }] });
  }
  if (all || only === "ai") {
    await shot("v9-ai.png", "#w=masahiro-chono&v=slots&cat=ground", [
      { click: ".sc-ai", waitAfter: 3000 },
    ], { arena: true });
  }
  if (all || only === "copyfrom") {
    await shot("v9-copyfrom.png", "#w=masahiro-chono&v=moves", [
      { click: '[data-action="copyfrom"]', waitAfter: 3000 },
    ], { arena: true });
  }
  if (all || only === "practice") {
    await shot("v9-practice-opts.png", "#w=masahiro-chono&v=moves", [
      { click: '[data-action="practice"]', waitAfter: 3000 },
    ], { arena: true });
    await shot("v9-practice.png", "#w=masahiro-chono&v=practice-opts", [
      { click: '[data-action="practice-start"]', waitAfter: 10000 },
    ], { arena: true });
  }
  if (all || only === "combos") {
    await shot("v9-combos.png", "#w=masahiro-chono&v=combos", [], { arena: true });
  }
  if (all || only === "autoplay") {
    // Auto-play proof 1: tapping a browser row plays the move — with no
    // clip yet, the pending chip shows (quiet: no toast on auto-play).
    // The chip is pinned before the capture (see browser-preview note).
    await shot("v9-browser-autoplay.png", "#w=masahiro-chono&v=slots&cat=ground", [
      { click: '.slot-card[data-action="slot"]', waitAfter: 1500 },
      { click: '.slot-card[data-action="slot"]', waitAfter: 4000 },
      { click: '.br-row[data-action="br-pick"]', waitAfter: 800 },
    ], { arena: true, skipMeasure: true,
         beforeShot: [{ eval: "(()=>{clearTimeout(_pendingChipTimer);})()", waitAfter: 200 }] });
    // Auto-play proof 2: tapping a slot card selects it AND plays its
    // move — the second card (not the default-selected first) is tapped.
    // The chip is pinned before the capture (see browser-preview note).
    await shot("v9-slots-autoplay.png", "#w=masahiro-chono&v=slots&cat=ground", [
      { eval: "(()=>{document.querySelectorAll('.slot-card[data-action=\"slot\"]')[1].click();})()", waitAfter: 800 },
    ], { arena: true, skipMeasure: true,
         beforeShot: [{ eval: "(()=>{clearTimeout(_pendingChipTimer);})()", waitAfter: 200 }] });
  }
  /* Merge into the existing measure file (each group run adds its shots)
     instead of overwriting — the full run spans several invocations. */
  const mPath = path.join(SHOTS, "v9-measure.json");
  let prev = {};
  try { prev = JSON.parse(fs.readFileSync(mPath, "utf8")); } catch (e) {}
  fs.writeFileSync(mPath, JSON.stringify(Object.assign(prev, MEASURED), null, 2));
  console.log("wrote v9-measure.json");
  console.log("all shots done");
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
