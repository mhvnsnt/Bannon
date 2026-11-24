#!/usr/bin/env node
/* Lane C baseline — VM variant. Runs ON the Oracle VM (local Chrome cannot
   reach the Oracle IP; the switcher lane proved the VM path with cdp_vm.js).
   Spawns VM Playwright Chromium (chromium-1200, the proven binary), drives
   http://127.0.0.1/moveset/ (nginx localhost), kills Chrome on exit.
   Usage (on VM): node baseline-vm.js
   Shots -> /tmp/lane-proof-shots/ (scp back after the run). */
"use strict";
const fs = require("fs");
const { spawn } = require("child_process");
const BASE = "http://127.0.0.1/moveset/index.html";
const CHROME = "/home/ubuntu/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome";
const PROFILE = "/tmp/chrome-lane-proof";
const CDP_PORT = 9229;
const CHROME_URL = "http://127.0.0.1:" + CDP_PORT;
const SHOTS = "/tmp/lane-proof-shots";
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
fs.mkdirSync(SHOTS, { recursive: true });

let chromeProc = null;
async function startChrome() {
  chromeProc = spawn(CHROME, ["--headless", "--no-sandbox", "--disable-dev-shm-usage",
    "--disable-gpu", "--remote-debugging-port=" + CDP_PORT, "--user-data-dir=" + PROFILE,
    "--use-gl=angle", "--use-angle=swiftshader", "--mute-audio",
    "--window-size=1280,800", "about:blank"],
    { detached: true, stdio: "ignore" });
  chromeProc.unref();
  const t0 = Date.now();
  while (Date.now() - t0 < 60000) {
    try {
      const r = await fetch(CHROME_URL + "/json/version");
      if (r.ok) { console.log("  chrome up on " + CDP_PORT); return; }
    } catch (e) {}
    await sleep(1000);
  }
  throw new Error("chrome did not come up on " + CDP_PORT);
}
function stopChrome() {
  try { if (chromeProc) process.kill(-chromeProc.pid, "SIGKILL"); } catch (e) {}
  try { if (chromeProc) chromeProc.kill("SIGKILL"); } catch (e) {}
}

async function newTarget() {
  const res = await fetch(CHROME_URL + "/json/new", { method: "PUT" });
  return res.json();
}
async function closeTarget(id) {
  await fetch(CHROME_URL + "/json/close/" + id).catch(() => {});
}
class CDP {
  constructor(wsUrl) { this.wsUrl = wsUrl; this.id = 0; this.pending = new Map(); this.exceptions = []; }
  connect() {
    return new Promise((resolve, reject) => {
      this.ws = new WebSocket(this.wsUrl);
      this.ws.onopen = resolve;
      this.ws.onerror = reject;
      this.ws.onmessage = (ev) => {
        const m = JSON.parse(ev.data);
        if (m.method === "Runtime.exceptionThrown") {
          this.exceptions.push(m.params.exceptionDetails.text ||
            (m.params.exceptionDetails.exception && m.params.exceptionDetails.exception.description) || "exc");
        }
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
    const r = await this.send("Runtime.evaluate", { expression: expr, returnByValue: true, awaitPromise: true });
    if (r && r.exceptionDetails) throw new Error("eval: " + JSON.stringify((r.exceptionDetails.exception && r.exceptionDetails.exception.description) || r.exceptionDetails.text));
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

const PROBE_EXPR = `(() => {
  function bone(model, name) {
    var found = null;
    if (model) model.traverse(function (o) { if (o.isBone && o.name === name) found = o; });
    return found;
  }
  function wp(model, name) {
    var b = bone(model, name);
    if (!b) return null;
    var v = new THREE.Vector3(); b.getWorldPosition(v);
    return [+v.x.toFixed(2), +v.y.toFixed(2), +v.z.toFixed(2)];
  }
  function q(model, name) {
    var b = bone(model, name);
    return b ? [+b.quaternion.x.toFixed(2), +b.quaternion.y.toFixed(2), +b.quaternion.z.toFixed(2), +b.quaternion.w.toFixed(2)] : null;
  }
  function boxMinY(model) {
    if (!model || !model.visible) return null;
    var b = new THREE.Box3().setFromObject(model);
    return b.isEmpty() ? null : +b.min.y.toFixed(3);
  }
  var ah = wp(bannonModel, "mixamorigHips"), oh = wp(oppModel, "mixamorigHips");
  var dist = (ah && oh) ? +Math.hypot(ah[0]-oh[0], ah[1]-oh[1], ah[2]-oh[2]).toFixed(2) : null;
  return { view: state.view, practiceStaged: practiceStaged,
    preview: preview ? preview.moveId : null,
    chip: (function(){ var c=document.getElementById("pv-chip"); return c && !c.classList.contains("hidden") ? c.textContent : null; })(),
    attHips: ah, oppHips: oh, hipsDist: dist,
    attArmQ: q(bannonModel, "mixamorigLeftArm"),
    attPos: bannonModel ? [+bannonModel.position.x.toFixed(2), +bannonModel.position.z.toFixed(2)] : null,
    attYaw: bannonModel ? +bannonModel.rotation.y.toFixed(3) : null,
    oppPos: oppModel ? [+oppModel.position.x.toFixed(2), +oppModel.position.z.toFixed(2)] : null,
    oppYaw: oppModel ? +oppModel.rotation.y.toFixed(3) : null,
    oppVisible: oppModel ? oppModel.visible : null,
    matY: +matY().toFixed(3), attMinY: boxMinY(bannonModel), oppMinY: boxMinY(oppModel) };
})()`;

(async () => {
  let pass = 0, fail = 0;
  function check(name, ok, detail) {
    if (ok) { pass++; console.log("PASS  " + name); }
    else { fail++; console.log("FAIL  " + name + (detail ? " -- " + detail : "")); }
  }
  await startChrome();
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  try {
    await cdp.send("Page.enable");
    await cdp.send("Runtime.enable");
    await cdp.send("Network.enable");
    await cdp.send("Emulation.setDeviceMetricsOverride", { width: 1280, height: 800, deviceScaleFactor: 1, mobile: false });
    // defeat the HTTP cache so the opponent GLB really comes over the wire
    await cdp.send("Network.setCacheDisabled", { cacheDisabled: true });
    await cdp.send("Network.clearBrowserCache");
    const clipJson = fs.readFileSync("/tmp/animit_4022.json", "utf8");
    await cdp.send("Page.navigate", { url: BASE + "#w=masahiro-chono&v=practice-opts" });
    await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load");
    await cdp.send("Page.bringToFront");
    await sleep(1000);
    await waitFor(cdp, "window.threeReady", 90000, "threeReady");
    await waitFor(cdp, "typeof bannonModel !== 'undefined' && !!bannonModel", 120000, "bannonModel");
    await sleep(1000);
    await cdp.eval("previewCache['__animit_4022'] = " + clipJson + "; 'ok';");
    // slow the wire: 1MB GLB at 200KB/s arrives ~5s in — MID-preview.
    await cdp.send("Network.emulateNetworkConditions", { offline: false, latency: 100, downloadThroughput: 200 * 1024, uploadThroughput: 200 * 1024 });
    await cdp.eval(`document.querySelector('[data-action="practice-start"]').click()`);
    await waitFor(cdp, "practiceStaged === true", 60000, "practice staged");
    const raceState = await cdp.eval(`({ oppLoaded: typeof oppModel !== 'undefined' && !!oppModel, oppLoading: oppLoading })`);
    console.log("  opp state at preview start:", JSON.stringify(raceState));
    check("race is live (opp GLB still in flight)", raceState.oppLoaded === false, JSON.stringify(raceState));
    await cdp.eval(`startPreview("__animit_4022", {quiet:true})`);
    await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "race preview started");
    const samples = [];
    for (let i = 0; i < 9; i++) {
      await sleep(1200);
      const p = await cdp.eval(`(() => {
        function bone(m, name) { var f = null; if (m) m.traverse(function (o) { if (o.isBone && o.name === name) f = o; }); return f; }
        var h = bone(bannonModel, "mixamorigHips");
        var v = new THREE.Vector3(); h.getWorldPosition(v);
        var q = bannonModel.quaternion;
        return { elapsed: preview ? +((performance.now() - preview.start) / 1000).toFixed(2) : null,
                 preview: preview ? preview.moveId : null,
                 attHips: [+v.x.toFixed(2), +v.y.toFixed(2), +v.z.toFixed(2)],
                 attQuat: [+q.x.toFixed(2), +q.y.toFixed(2), +q.z.toFixed(2), +q.w.toFixed(2)],
                 oppVisible: oppModel ? oppModel.visible : null,
                 oppPos: oppModel ? [+oppModel.position.x.toFixed(2), +oppModel.position.z.toFixed(2)] : null };
      })()`);
      samples.push(p);
      console.log("  race s" + i + ":", JSON.stringify(p));
      if (i === 4) await cdp.shot("v13-race2-mid.png");
    }
    await cdp.send("Network.emulateNetworkConditions", { offline: false, latency: 0, downloadThroughput: -1, uploadThroughput: -1 });
    const live = samples.filter((p) => p.preview);
    const oppArrivedMidPlay = live.some((p) => p.oppVisible === true);
    check("opponent GLB arrived mid-preview (race actually fired)", oppArrivedMidPlay, JSON.stringify(samples.map((p) => [p.elapsed, p.oppVisible])));
    const yawOk = live.every((p) => p.attQuat && Math.abs(p.attQuat[1]) < 0.05 && Math.abs(p.attQuat[3] - 1) < 0.05);
    check("attacker yaw stays 0 while the preview plays (never re-faced)", yawOk, JSON.stringify(live.map((p) => p.attQuat)));
    const lastLive = live[live.length - 1];
    check("root travel follows the file (+x, not mirrored)", lastLive && lastLive.attHips && lastLive.attHips[0] > 1.0, "last hips=" + JSON.stringify(lastLive && lastLive.attHips));
    await sleep(3000);
    const end = await cdp.eval(`({ preview: preview ? preview.moveId : null, attPos: bannonModel ? [+bannonModel.position.x.toFixed(2), +bannonModel.position.z.toFixed(2)] : null, oppPos: oppModel ? [+oppModel.position.x.toFixed(2), +oppModel.position.z.toFixed(2)] : null, oppVisible: oppModel ? oppModel.visible : null })`);
    console.log("  after end:", JSON.stringify(end));
    check("practice spots restored after clip end", end.attPos && Math.abs(end.attPos[0] - 1) < 0.01 && end.oppPos && Math.abs(end.oppPos[0] + 1) < 0.01, JSON.stringify(end));
    console.log("== JS exceptions seen: " + cdp.exceptions.length + " ==");
    check("zero uncaught JS exceptions", cdp.exceptions.length === 0, JSON.stringify(cdp.exceptions.slice(0, 3)));
    console.log("RESULT: " + pass + " PASS, " + fail + " FAIL");
    process.exitCode = fail ? 1 : 0;
  } finally {
    try { await closeTarget(t.id); } catch (e) {}
    cdp.close();
    stopChrome();
  }
})().catch((e) => { console.error("FATAL", e); stopChrome(); process.exit(2); });
