#!/usr/bin/env node
/* v9.1 re-test: fin + sig double-tap with IN-PAGE timing.
   The first run's fin double-tap failed; slot/browser/practice double-taps
   passed with the same code path, so the suspect is CDP round-trip latency
   pushing the two clicks past the 300ms window. This script dispatches
   both clicks inside ONE eval with an in-page setTimeout(100), so the gap
   is ~100ms in page time regardless of harness latency. */
"use strict";
const BASE = "http://127.0.0.1:8934/index.html";
const CHROME = "http://127.0.0.1:9223";
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
let FAILS = 0;
function check(label, ok, detail) {
  console.log((ok ? "  PASS: " : "  FAIL: ") + label + (detail !== undefined ? " — " + detail : ""));
  if (!ok) FAILS++;
}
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
    try {
      if (await cdp.eval(expr)) { console.log("  ok:", label, Math.round((Date.now() - t0) / 1000) + "s"); return true; }
    } catch (e) {}
    await sleep(2000);
  }
  console.log("  TIMEOUT:", label);
  return false;
}
async function openTab(hash) {
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 390, height: 844, deviceScaleFactor: 1, mobile: true });
  await cdp.send("Page.enable");
  await cdp.send("Network.enable");
  await cdp.send("Network.setCacheDisabled", { cacheDisabled: true });
  await cdp.send("Page.navigate", { url: BASE + hash });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load");
  await sleep(6000);
  await waitFor(cdp, "!!window.LIB_READY", 60000, "LIB_READY");
  return { t, cdp };
}
const browserOpen = `!document.querySelector('#browser').classList.contains('hidden')`;
/* Double-tap dispatched inside ONE eval: the 100ms gap is measured in
   page time, immune to CDP latency. Re-queries the element for the
   second click (the first click re-renders the view). */
async function dblClickInPage(cdp, sel) {
  return cdp.eval(`(()=>{var s=${JSON.stringify(sel)}; var el=document.querySelector(s); if(!el) return 'MISSING'; el.click(); setTimeout(function(){var el2=document.querySelector(s); if(el2) el2.click();}, 100); return 'OK';})()`);
}
async function click(cdp, sel) {
  return cdp.eval(`(()=>{var el=document.querySelector(${JSON.stringify(sel)}); if(!el) return 'MISSING'; el.click(); return 'OK';})()`);
}

(async () => {
  try {
    console.log("\n== RE-TEST: fin double-tap (in-page timing) ==");
    let { t, cdp } = await openTab("#w=masahiro-chono&v=finishers");
    console.log("  single-tap fin card:", await click(cdp, '.fin-card[data-action="fin-slot"]'));
    await sleep(1200);
    check("single tap fin card: browser stays closed", (await cdp.eval(browserOpen)) === false);
    console.log("  in-page double-tap fin card:", await dblClickInPage(cdp, '.fin-card[data-action="fin-slot"]'));
    await sleep(1500);
    check("double-tap fin card opens browser", (await cdp.eval(browserOpen)) === true);
    const finKind = await cdp.eval(`browser ? browser.kind + ':' + browser.finId : null`);
    check("browser opened for the finisher", finKind === "fin:inring1", "browser=" + finKind);
    cdp.close();
    await closeTarget(t.id);

    console.log("\n== RE-TEST: sig double-tap (in-page timing) ==");
    ({ t, cdp } = await openTab("#w=masahiro-chono&v=signatures"));
    console.log("  single-tap sig card:", await click(cdp, '.fin-card[data-action="sig-slot"]'));
    await sleep(1200);
    check("single tap sig card: browser stays closed", (await cdp.eval(browserOpen)) === false);
    console.log("  in-page double-tap sig card:", await dblClickInPage(cdp, '.fin-card[data-action="sig-slot"]'));
    await sleep(1500);
    check("double-tap sig card opens browser", (await cdp.eval(browserOpen)) === true);
    const sigKind = await cdp.eval(`browser ? browser.kind + ':' + browser.sigIdx : null`);
    check("browser opened for the signature", sigKind === "sig:0", "browser=" + sigKind);
    cdp.close();
    await closeTarget(t.id);
  } catch (e) {
    console.log("ERROR:", e && e.stack || e);
    FAILS++;
  }
  console.log("\n" + (FAILS ? FAILS + " CHECK(S) FAILED" : "ALL CHECKS PASSED"));
  process.exit(FAILS ? 1 : 0);
})();
