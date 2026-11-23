#!/usr/bin/env node
/* Lightweight preview diagnostic: does the pending chip + toast actually
   fire when PREVIEW is pressed / a row is tapped? Reads DOM state via CDP
   immediately after the action (no screenshot — the screenshot itself is
   slow enough under load to outlast the 5s chip). */
"use strict";
const BASE = "http://127.0.0.1:8933/index.html";
const CHROME = "http://127.0.0.1:9223";
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function newTarget() {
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
    try { if (await cdp.eval(expr)) { console.log("  ok:", label, Math.round((Date.now() - t0) / 1000) + "s"); return true; } } catch (e) {}
    await sleep(2000);
  }
  console.log("  TIMEOUT:", label);
  return false;
}
const STATE_EXPR = `(() => {
  var chip = document.getElementById("pv-chip");
  var toast = document.getElementById("toast");
  return {
    chipVisible: !!(chip && !chip.classList.contains("hidden")),
    chipText: chip ? chip.textContent : null,
    toastVisible: !!(toast && !toast.classList.contains("hidden")),
    toastText: toast ? toast.textContent : null,
    browserSel: (typeof browser !== "undefined" && browser) ? browser.sel : null,
    preview: (typeof preview !== "undefined" && preview) ? preview.moveId : null,
    cacheKeys: (typeof previewCache !== "undefined") ? Object.keys(previewCache) : null
  };
})()`;

(async () => {
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Page.enable");
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 390, height: 844, deviceScaleFactor: 2, mobile: true });
  await cdp.send("Page.navigate", { url: BASE + "#w=masahiro-chono&v=slots&cat=ground" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load");
  await sleep(6000);
  await waitFor(cdp, "window.threeReady", 90000, "threeReady");
  await waitFor(cdp, "window.bannonModel", 90000, "bannonModel");

  // Open the browser (double-click: select-then-act).
  await cdp.eval("document.querySelector('.slot-card[data-action=\"slot\"]').click()");
  await sleep(1500);
  await cdp.eval("if (!window.browser) document.querySelector('.slot-card[data-action=\"slot\"]').click()");
  await sleep(3000);
  console.log("browser open:", await cdp.eval("!!window.browser"));

  // TEST 1: explicit PREVIEW press.
  await cdp.eval("document.getElementById('br-preview').click()");
  await sleep(500);
  console.log("T1 explicit PREVIEW +0.5s:", JSON.stringify(await cdp.eval(STATE_EXPR)));
  await sleep(2000);
  console.log("T1 explicit PREVIEW +2.5s:", JSON.stringify(await cdp.eval(STATE_EXPR)));

  // TEST 2: auto-play — tap a different browser row (quiet: chip, no toast).
  await cdp.eval("document.querySelectorAll('.br-row[data-action=\"br-pick\"]')[1].click()");
  await sleep(500);
  console.log("T2 row tap auto-play +0.5s:", JSON.stringify(await cdp.eval(STATE_EXPR)));
  await sleep(2000);
  console.log("T2 row tap auto-play +2.5s:", JSON.stringify(await cdp.eval(STATE_EXPR)));

  // TEST 3: close browser, tap a non-selected slot card (auto-play).
  await cdp.eval("document.querySelector('[data-action=\"br-close\"], #br-close') ? document.querySelector('[data-action=\"br-close\"], #br-close').click() : null");
  await sleep(1000);
  console.log("browser closed:", await cdp.eval("!window.browser"));
  await cdp.eval("document.querySelectorAll('.slot-card[data-action=\"slot\"]')[2].click()");
  await sleep(500);
  console.log("T3 slot tap auto-play +0.5s:", JSON.stringify(await cdp.eval(STATE_EXPR)));

  cdp.close();
  await closeTarget(t.id);
  process.exit(0);
})().catch((e) => { console.error("FATAL:", e.message); process.exit(1); });
