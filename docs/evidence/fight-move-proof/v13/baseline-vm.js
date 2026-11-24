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
  const MOVE = process.argv[2] || "2k26_2k26_german_suplex_7";
  await startChrome();
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Page.enable");
  await cdp.send("Runtime.enable");
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 1280, height: 800, deviceScaleFactor: 1, mobile: false });
  await cdp.send("Page.navigate", { url: BASE + "#w=masahiro-chono&v=slots&cat=ground" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load");
  await cdp.send("Page.bringToFront");
  await sleep(1000);
  console.log("  visibility:", await cdp.eval("document.visibilityState"));
  await sleep(5000);
  await waitFor(cdp, "window.threeReady", 90000, "threeReady");
  await waitFor(cdp, "typeof bannonModel !== 'undefined' && !!bannonModel", 240000, "bannonModel");
  await sleep(2000);

  console.log("== bone-name diagnostic (loaded model) ==");
  console.log("  bones:", JSON.stringify(await cdp.eval(`(() => {
    var names = [];
    bannonModel.traverse(function (o) { if (o.isBone) names.push(o.name); });
    return { count: names.length, first: names.slice(0, 6),
             hasHipsNoColon: names.indexOf("mixamorigHips") >= 0,
             hasHipsColon: names.indexOf("mixamorig:Hips") >= 0 };
  })()`)));
  console.log("  app.js marker:", await cdp.eval(`(function(){ var s=document.querySelector('script[src*="app.js"]'); return s ? s.getAttribute('src') : null; })()`));

  console.log("== NON-practice baseline: " + MOVE + " ==");
  console.log("  clip meta:", JSON.stringify(await cdp.eval(
    `fetch("data/previews/${MOVE}.json").then(r=>r.json()).then(d=>({duration:d.duration,fps:d.fps,performers:d.performers.map(p=>p.role),tracks:Object.keys(d.performers[0].tracks).length}))`)));
  await cdp.eval(`startPreview("${MOVE}", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "preview started");
  await sleep(1200);
  console.log("  probe +1.2s:", JSON.stringify(await cdp.eval(PROBE_EXPR)));
  await cdp.shot("nonpractice-t12.png");
  await sleep(1300);
  console.log("  probe +2.5s:", JSON.stringify(await cdp.eval(PROBE_EXPR)));
  await cdp.shot("nonpractice-t25.png");
  await cdp.eval("stopPreview()");
  await sleep(500);

  console.log("== PRACTICE baseline ==");
  await cdp.eval(`go("practice-opts")`);
  await sleep(1500);
  console.log("  practice-opts rows:", await cdp.eval(`document.querySelectorAll('[data-action="practice-opp"]').length`));
  await cdp.eval(`document.querySelector('[data-action="practice-start"]').click()`);
  await waitFor(cdp, "typeof practiceStaged !== 'undefined' && practiceStaged === true", 60000, "practice staged");
  await sleep(2500);
  console.log("  face-off:", JSON.stringify(await cdp.eval(PROBE_EXPR)));
  await cdp.shot("practice-faceoff.png");
  console.log("  trial rows:", JSON.stringify(await cdp.eval(`(() => {
    var rows = document.querySelectorAll('[data-action="practice-try"]');
    var ids = []; for (var i = 0; i < rows.length; i++) ids.push(rows[i].dataset.id);
    return ids;
  })()`)));

  console.log("== PRACTICE preview (direct startPreview): " + MOVE + " ==");
  await cdp.eval(`startPreview("${MOVE}", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "preview started");
  await sleep(1200);
  console.log("  probe +1.2s:", JSON.stringify(await cdp.eval(PROBE_EXPR)));
  await cdp.shot("practice-t12.png");
  await sleep(1300);
  console.log("  probe +2.5s:", JSON.stringify(await cdp.eval(PROBE_EXPR)));
  await cdp.shot("practice-t25.png");
  await cdp.eval("stopPreview()");
  await sleep(500);
  console.log("  after stop:", JSON.stringify(await cdp.eval(PROBE_EXPR)));

  console.log("== PRACTICE UI tap test (first trial row) ==");
  await cdp.eval(`(function(){ var r=document.querySelector('[data-action="practice-try"]'); if(r) r.click(); })()`);
  await sleep(2000);
  console.log("  after tap:", JSON.stringify(await cdp.eval(PROBE_EXPR)));
  await cdp.shot("practice-tap.png");
  await cdp.eval("stopPreview()");

  console.log("== JS exceptions seen: " + cdp.exceptions.length + " ==");
  cdp.exceptions.slice(0, 5).forEach((e) => console.log("  EXC:", String(e).slice(0, 300)));
  cdp.close();
  await closeTarget(t.id);
  stopChrome();
  process.exit(0);
})().catch((e) => { console.error("FATAL:", e.message); try { stopChrome(); } catch (_) {} process.exit(1); });
