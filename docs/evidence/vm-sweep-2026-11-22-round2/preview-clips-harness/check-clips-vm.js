#!/usr/bin/env node
/* Preview-clip harness: proves tapping a covered move plays the clip on
   the 3D bodies (no pending chip), the bodies stay grounded, and an
   uncovered move still shows the honest pending chip.
   Usage: node check-clips.js [moveId ...]  (default: the two Germans)
   Needs: chrome on CDP 9223, app server on 8944 (app-copy/app). */
"use strict";
const fs = require("fs");
const BASE = "http://127.0.0.1/moveset/index.html";
const CHROME = "http://127.0.0.1:9226";
const SHOTS = "/home/ubuntu/preview-clips-harness/shots";
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
fs.mkdirSync(SHOTS, { recursive: true });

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
  async shot(name) {
    const r = await this.send("Page.captureScreenshot", { format: "png" });
    fs.writeFileSync(SHOTS + "/" + name, Buffer.from(r.data, "base64"));
    console.log("  shot:", name);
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
  return {
    chipVisible: !!(chip && !chip.classList.contains("hidden")),
    chipText: chip ? chip.textContent : null,
    previewMove: (typeof preview !== "undefined" && preview) ? preview.moveId : null,
    oppVisible: (typeof oppModel !== "undefined" && oppModel) ? oppModel.visible : null,
    cacheKeys: (typeof previewCache !== "undefined") ? Object.keys(previewCache) : null
  };
})()`;
/* World-space grounding check: bbox min.y of each body vs the mat top. */
const GROUND_EXPR = `(() => {
  function boxMinY(model) {
    if (!model || !model.visible) return null;
    var b = new THREE.Box3().setFromObject(model);
    return b.isEmpty() ? null : +b.min.y.toFixed(3);
  }
  function hipsY(model) {
    if (!model) return null;
    var h = null;
    model.traverse(function (o) { if (o.isBone && o.name === "mixamorigHips") h = o; });
    if (!h) return null;
    var v = new THREE.Vector3();
    h.getWorldPosition(v);
    return +v.y.toFixed(3);
  }
  return { matY: +matY().toFixed(3),
           attMinY: boxMinY(bannonModel), attHipsY: hipsY(bannonModel),
           oppMinY: boxMinY(oppModel), oppHipsY: hipsY(oppModel) };
})()`;

(async () => {
  const moves = process.argv.slice(2).length ? process.argv.slice(2)
    : ["koc2_german_suplex_hold", "vpw2_vpw2_german_suplex"];
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Page.enable");
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 390, height: 844, deviceScaleFactor: 2, mobile: true });
  await cdp.send("Page.navigate", { url: BASE + "#w=masahiro-chono&v=slots&cat=standing&sub=rear" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load");
  // A CDP-created tab starts HIDDEN: the app's animate loop returns early
  // on document.hidden and rAF never fires, so no clip ever plays.
  // Bring the tab to the front so the loop runs.
  await cdp.send("Page.bringToFront");
  await sleep(1000);
  console.log("  visibility:", await cdp.eval("document.visibilityState"));
  await sleep(5000);
  await waitFor(cdp, "window.threeReady", 90000, "threeReady");
  await waitFor(cdp, "window.bannonModel", 240000, "bannonModel");
  await sleep(2000);
  // Bone-name diagnostic: what does the loaded model actually call its bones?
  console.log("  bones:", JSON.stringify(await cdp.eval(`(() => {
    var names = [];
    bannonModel.traverse(function (o) { if (o.isBone) names.push(o.name); });
    return { count: names.length, first: names.slice(0, 8),
             hasHips: names.indexOf("mixamorigHips") >= 0 };
  })()`)));

  // Pose probe: the Hips bone's world position + one arm bone's quaternion.
  // If the clip is driving the skeleton these MUST change between samples.
  const POSE_EXPR = `(() => {
    function bone(model, name) {
      var found = null;
      model.traverse(function (o) { if (o.isBone && o.name === name) found = o; });
      return found;
    }
    var h = bone(bannonModel, "mixamorigHips");
    var a = bone(bannonModel, "mixamorigLeftArm");
    var hv = new THREE.Vector3(), aq = null;
    if (h) h.getWorldPosition(hv);
    if (a) aq = a.quaternion;
    var oh = oppModel ? bone(oppModel, "mixamorigHips") : null;
    var ov = new THREE.Vector3();
    if (oh) oh.getWorldPosition(ov);
    return { attHips: h ? [+hv.x.toFixed(2), +hv.y.toFixed(2), +hv.z.toFixed(2)] : null,
             attArmQ: aq ? [+aq.x.toFixed(2), +aq.y.toFixed(2), +aq.z.toFixed(2), +aq.w.toFixed(2)] : null,
             oppHips: oh ? [+ov.x.toFixed(2), +ov.y.toFixed(2), +ov.z.toFixed(2)] : null };
  })()`;
  for (const moveId of moves) {
    console.log("== " + moveId + " ==");
    await cdp.eval("startPreview(" + JSON.stringify(moveId) + ", {quiet:true})");
    // The opponent GLB loads async; wait for the preview to actually start.
    await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "preview started");
    await sleep(1200);
    console.log("  state:", JSON.stringify(await cdp.eval(STATE_EXPR)));
    console.log("  ground +1.2s:", JSON.stringify(await cdp.eval(GROUND_EXPR)));
    console.log("  pose +1.2s:", JSON.stringify(await cdp.eval(POSE_EXPR)));
    await cdp.shot(moveId + "-t12.png");
    await sleep(1300);
    console.log("  ground +2.5s:", JSON.stringify(await cdp.eval(GROUND_EXPR)));
    console.log("  pose +2.5s:", JSON.stringify(await cdp.eval(POSE_EXPR)));
    await cdp.shot(moveId + "-t25.png");
    await cdp.eval("stopPreview()");
    await sleep(500);
  }

  // Negative control: a move with no clip yet must show the pending chip.
  console.log("== negative control: 2k26_2k26_german_suplex_7 ==");
  await cdp.eval("startPreview('2k26_2k26_german_suplex_7', {quiet:true})");
  await sleep(800);
  console.log("  state:", JSON.stringify(await cdp.eval(STATE_EXPR)));
  await cdp.eval("stopPreview()");

  // UI tap test: v9.1 counts two CLICK events <300ms apart (isDoubleTap);
  // a 'dblclick' event does NOT trigger it. Two clicks open the browser.
  // The first click re-renders the DOM, so the second click must query
  // a FRESH element (the old node is detached by then).
  console.log("== UI tap test ==");
  await cdp.eval("document.querySelector('.slot-card[data-action=\"slot\"]').click()");
  await sleep(120);
  await cdp.eval("document.querySelector('.slot-card[data-action=\"slot\"]').click()");
  await sleep(2500);
  console.log("  browser open after double-click:", await cdp.eval("!!window.browser"));
  console.log("  browser open:", await cdp.eval("!!window.browser"));
  await cdp.eval("var s = document.getElementById('br-search'); s.value = 'german suplex hold'; s.dispatchEvent(new Event('input', {bubbles:true}));");
  await sleep(1500);
  const rowCount = await cdp.eval("document.querySelectorAll('.br-row[data-action=\"br-pick\"]').length");
  console.log("  rows after search:", rowCount);
  const rowText = await cdp.eval("document.querySelector('.br-row[data-action=\"br-pick\"]') ? document.querySelector('.br-row[data-action=\"br-pick\"]').textContent.slice(0, 80) : null");
  console.log("  first row:", JSON.stringify(rowText));
  // Click the covered move by data-id, not the first row: the search also
  // matches uncovered same-name variants (Deadlift German Suplex Hold is
  // ground-cat; this browser is STANDING/REAR = grapple_back).
  console.log("  target row found:", await cdp.eval("!!document.querySelector('.br-row[data-id=\"koc2_german_suplex_hold\"]')"));
  await cdp.eval("document.querySelector('.br-row[data-id=\"koc2_german_suplex_hold\"]') ? document.querySelector('.br-row[data-id=\"koc2_german_suplex_hold\"]').click() : null");
  await sleep(1200);
  console.log("  state after tap:", JSON.stringify(await cdp.eval(STATE_EXPR)));
  await cdp.shot("ui-tap-german.png");

  cdp.close();
  await closeTarget(t.id);
  process.exit(0);
})().catch((e) => { console.error("FATAL:", e.message); process.exit(1); });
