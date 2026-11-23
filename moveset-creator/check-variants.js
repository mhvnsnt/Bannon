#!/usr/bin/env node
/* Variants-pin coverage test: with the variants lane's 7 staged wrestler
   JSONs copied into app/data/wrestlers/ (local test only — the variants
   lane owns that PR), verify Nakamura's pinned Kinshasa moves are in the
   right slots, resolve in the library, and auto-play (pending chip +
   preview cache) when their slot card is tapped. */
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
let failures = 0;
function check(name, cond, extra) {
  console.log((cond ? "PASS" : "FAIL") + " " + name + (extra !== undefined ? " — " + extra : ""));
  if (!cond) failures++;
}
(async () => {
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Page.enable");
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 390, height: 844, deviceScaleFactor: 2, mobile: true });
  await cdp.send("Page.navigate", { url: BASE + "#w=shinsuke-nakamura&v=moves" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load");
  await sleep(6000);
  await waitFor(cdp, "window.threeReady", 60000, "threeReady");
  await waitFor(cdp, "!!window.bannonModel", 120000, "bannonModel");

  // 1. Pins are in the right slots (staged data).
  const s40 = await cdp.eval("getWrestler('shinsuke-nakamura').slots['40']");
  const s44 = await cdp.eval("getWrestler('shinsuke-nakamura').slots['44']");
  check("Nakamura slot 40 = Kinshasa 1", s40 === "2k26_kinshasa_1", "got " + s40);
  check("Nakamura slot 44 = Kinshasa '72", s44 === "2k26_kinshasa_72", "got " + s44);
  // 2. Pinned moves resolve in the library.
  const n40 = await cdp.eval("moveOf('2k26_kinshasa_1') ? moveOf('2k26_kinshasa_1').n : null");
  check("Kinshasa 1 resolves in library", n40 === "Kinshasa 1", "got " + n40);
  // 3. All 5 Kinshasa variants resolve.
  const k5 = await cdp.eval("['2k26_kinshasa_1','2k26_kinshasa_2','2k26_kinshasa_3','2k26_middle_rope_kinshasa','2k26_kinshasa_72'].map(function (id) { var m = moveOf(id); return m ? m.n : null; }).join('|')");
  check("all 5 Kinshasa variants resolve", (k5 || "").split("|").every(function (x) { return !!x; }), k5);
  // 4. Tap slot 40's card in its category view -> auto-play (pending chip).
  // SLOT_TO_CAT gives the v1 category (grapple_front), but the slots view
  // takes a 2K category + sub — find the (cat, sub) whose slot list holds 40.
  const loc40 = await cdp.eval("(() => { for (var i = 0; i < CATS_2K.length; i++) { var c = CATS_2K[i]; var subs = (c.subs || []).concat([null]); for (var j = 0; j < subs.length; j++) { var s = subs[j]; if (catSlots(c, s ? s.id : null).indexOf(40) >= 0) return { cat: c.id, sub: s ? s.id : null }; } } return null; })()");
  console.log("slot 40 location:", JSON.stringify(loc40));
  check("slot 40 has a slots-view location", !!loc40);
  const hash40 = "#w=shinsuke-nakamura&v=slots&cat=" + loc40.cat + (loc40.sub ? "&sub=" + loc40.sub : "");
  await cdp.send("Page.navigate", { url: BASE + hash40 });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load 2");
  await sleep(6000);
  await waitFor(cdp, "!!window.bannonModel", 120000, "bannonModel 2");
  const hasCard = await cdp.eval("!!document.querySelector('.slot-card[data-slot=\"40\"]')");
  check("slot 40 card is in the DOM", !!hasCard);
  if (hasCard) {
    // If slot 40 is already the default selection, tapping it would open
    // the browser (select-then-act) instead of auto-playing — move the
    // selection elsewhere first so slot 40's tap is a select + auto-play.
    const sel = await cdp.eval("state.slotSel");
    if (sel === 40) {
      await cdp.eval("var cards = document.querySelectorAll('.slot-card[data-action=\"slot\"]'); for (var i = 0; i < cards.length; i++) { if (cards[i].dataset.slot !== '40') { cards[i].click(); break; } }");
      await sleep(500);
    }
    await cdp.eval("document.querySelector('.slot-card[data-slot=\"40\"]').click()");
    await sleep(500);
    const st = await cdp.eval("(() => { var chip = document.getElementById('pv-chip'); return { chip: !!(chip && !chip.classList.contains('hidden')), text: chip ? chip.textContent : null, browser: !!window.browser, cached: (typeof previewCache !== 'undefined' && ('2k26_kinshasa_1' in previewCache)) }; })()");
    console.log("after slot-40 tap:", JSON.stringify(st));
    check("Kinshasa 1 auto-play attempted (in preview cache)", !!st.cached, JSON.stringify(st));
    check("pending chip shows for Kinshasa 1", !!st.chip && (st.text || "").indexOf("NO PREVIEW CLIP YET") === 0, st.text);
  }
  cdp.close();
  await closeTarget(t.id);
  console.log(failures === 0 ? "VARIANTS TEST: ALL PASS" : "VARIANTS TEST: " + failures + " FAILURES");
  process.exit(failures === 0 ? 0 : 1);
})().catch((e) => { console.error("FATAL:", e.message); process.exit(1); });
