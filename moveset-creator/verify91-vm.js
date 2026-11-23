#!/usr/bin/env node
/* v9.1 LIVE verification (VM-side, loopback): practice facing + finisher RT+A on the deployed
   site (http://132.145.194.139/moveset/). Same checks as the local run,
   against the live bytes. Screenshots land in shots/ as v91-live-*.png. */
"use strict";
const fs = require("fs");
const path = require("path");
const BASE = "http://127.0.0.1/moveset/index.html";
const SHOTS = path.join(__dirname, "shots");
const CHROME = "http://127.0.0.1:9224";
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
  await waitFor(cdp, "document.readyState === 'complete'", 120000, "page load");
  await sleep(6000);
  return { t, cdp };
}
async function waitArena(cdp) {
  await waitFor(cdp, "!!window.threeReady", 60000, "threeReady");
  await waitFor(cdp, "!!window.bannonModel", 120000, "bannonModel");
  await waitFor(cdp, "!!window.arena2k", 120000, "arena2k");
  await waitFor(cdp, "!!(window.ringGroup && window.ringGroup.children.length)", 120000, "ring2k26");
  await sleep(2000);
}
async function shot(cdp, name) {
  const t0 = Date.now();
  const s = await cdp.send("Page.captureScreenshot", { format: "png" });
  console.log("  capture took", Math.round((Date.now() - t0) / 1000) + "s");
  fs.mkdirSync(SHOTS, { recursive: true });
  fs.writeFileSync(path.join(SHOTS, name), Buffer.from(s.data, "base64"));
  console.log("wrote", name);
}
async function click(cdp, sel) {
  return cdp.eval(`(()=>{var el=document.querySelector(${JSON.stringify(sel)}); if(!el) return 'MISSING'; el.click(); return 'OK';})()`);
}

(async () => {
  try {
    console.log("\n== LIVE: practice facing ==");
    let { t, cdp } = await openTab("#w=masahiro-chono&v=practice-opts");
    // Confirm the live bytes are v9.1 (faceTarget + isDoubleTap exist).
    const v91 = await cdp.eval(`typeof faceTarget === 'function' && typeof isDoubleTap === 'function'`);
    check("live app.js is v9.1 (faceTarget + isDoubleTap present)", v91 === true);
    await waitArena(cdp);
    console.log("  click practice-start:", await click(cdp, '[data-action="practice-start"]'));
    await sleep(10000);
    await waitFor(cdp, "!!(window.oppModel && window.oppModel.visible)", 60000, "oppModel visible");
    await sleep(1000);
    const facing = JSON.parse(await cdp.eval(`(()=>{
      const fwd = (m) => { const v = new THREE.Vector3(1,0,0).applyQuaternion(m.quaternion); return [+v.x.toFixed(2), +v.y.toFixed(2), +v.z.toFixed(2)]; };
      return JSON.stringify({ bannon: fwd(bannonModel), opp: oppModel ? fwd(oppModel) : null });
    })()`));
    console.log("  facing:", JSON.stringify(facing));
    check("LIVE bannon faces left (-X)", facing.bannon && Math.abs(facing.bannon[0] + 1) < 0.05, "fwd=" + JSON.stringify(facing.bannon));
    check("LIVE opponent faces right (+X)", facing.opp && Math.abs(facing.opp[0] - 1) < 0.05, "fwd=" + JSON.stringify(facing.opp));
    await shot(cdp, "v91-live-practice.png");
    cdp.close();
    await closeTarget(t.id);

    console.log("\n== LIVE: finisher RT+A ==");
    ({ t, cdp } = await openTab("#w=masahiro-chono&v=finishers"));
    await waitArena(cdp);
    const btns = JSON.parse(await cdp.eval(`JSON.stringify([...document.querySelectorAll('.fin-card .sc-btn')].map(e => e.textContent.trim()))`));
    console.log("  finisher buttons:", JSON.stringify(btns));
    check("LIVE all 9 finisher buttons read RT + A", btns.length === 9 && btns.every((b) => b === "RT + A"), JSON.stringify(btns));
    await shot(cdp, "v91-live-finishers.png");
    cdp.close();
    await closeTarget(t.id);
  } catch (e) {
    console.log("ERROR:", e && e.stack || e);
    FAILS++;
  }
  console.log("\n" + (FAILS ? FAILS + " CHECK(S) FAILED" : "ALL CHECKS PASSED"));
  process.exit(FAILS ? 1 : 0);
})();
