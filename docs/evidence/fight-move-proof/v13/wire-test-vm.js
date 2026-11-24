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
  const CLIP_FILE = "/tmp/animit_4022.json";
  const clipJson = fs.readFileSync(CLIP_FILE, "utf8");
  console.log("  clip bytes:", clipJson.length);
  await startChrome();
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Page.enable");
  await cdp.send("Runtime.enable");
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 1280, height: 800, deviceScaleFactor: 1, mobile: false });
  await cdp.send("Page.navigate", { url: BASE + "#w=masahiro-chono&v=practice-opts" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load");
  await cdp.send("Page.bringToFront");
  await sleep(1000);
  await waitFor(cdp, "window.threeReady", 90000, "threeReady");
  await waitFor(cdp, "typeof bannonModel !== 'undefined' && !!bannonModel", 120000, "bannonModel");
  await sleep(1500);
  const marker = await cdp.eval(`(function(){ var s=document.querySelector('script[src*="app.js"]'); return s ? s.getAttribute('src') : null; })()`);
  console.log("  app.js marker:", marker);
  check("v12 served", marker === "app.js?v=12", marker);
  await cdp.eval(`document.querySelector('[data-action="practice-start"]').click()`);
  await waitFor(cdp, "practiceStaged === true", 60000, "practice staged");
  await sleep(2000);
  const fo = await cdp.eval(PROBE_EXPR);
  check("face-off: both bodies visible", fo.oppVisible === true, "oppVisible=" + fo.oppVisible);

  console.log("== inject lane-B retargeted clip (motion 4022 Suplex 8, attacker) ==");
  await cdp.eval("previewCache['__animit_4022'] = " + clipJson + "; 'injected ' + Object.keys(previewCache['__animit_4022'].performers[0].tracks).length + ' tracks';");
  console.log("  injected:", JSON.stringify(await cdp.eval(`({ move: previewCache['__animit_4022'].move, duration: previewCache['__animit_4022'].duration, performers: previewCache['__animit_4022'].performers.map(function (p) { return p.role; }), sampleKeys: Object.keys(previewCache['__animit_4022'].performers[0].tracks).slice(0, 3) })`)));
  await cdp.eval(`startPreview("__animit_4022", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "retargeted preview started");
  const samples = [];
  for (let i = 0; i < 5; i++) {
    await sleep(i === 0 ? 900 : 1900);
    const p = await cdp.eval(`(() => {
      function bone(m, name) { var f = null; if (m) m.traverse(function (o) { if (o.isBone && o.name === name) f = o; }); return f; }
      function wp(m, name) { var b = bone(m, name); if (!b) return null; var v = new THREE.Vector3(); b.getWorldPosition(v); return [+v.x.toFixed(2), +v.y.toFixed(2), +v.z.toFixed(2)]; }
      function qq(m, name) { var b = bone(m, name); return b ? [+b.quaternion.x.toFixed(2), +b.quaternion.y.toFixed(2), +b.quaternion.z.toFixed(2), +b.quaternion.w.toFixed(2)] : null; }
      function boxMinY(model) { if (!model || !model.visible) return null; var b = new THREE.Box3().setFromObject(model); return b.isEmpty() ? null : +b.min.y.toFixed(3); }
      return { elapsed: preview ? +((performance.now() - preview.start) / 1000).toFixed(2) : null,
               preview: preview ? preview.moveId : null,
               attHips: wp(bannonModel, "mixamorigHips"), attArmQ: qq(bannonModel, "mixamorigLeftArm"),
               attSpineQ: qq(bannonModel, "mixamorigSpine2"),
               attPos: bannonModel ? [+bannonModel.position.x.toFixed(2), +bannonModel.position.z.toFixed(2)] : null,
               matY: +matY().toFixed(3), attMinY: boxMinY(bannonModel) };
    })()`);
    samples.push(p);
    console.log("  s" + i + ":", JSON.stringify(p));
    if (i === 0) await cdp.shot("animit4022-t1.png");
    if (i === 2) await cdp.shot("animit4022-t5.png");
    if (i === 4) await cdp.shot("animit4022-t9.png");
  }
  const bindQ = [0.27, 0, 0, 0.96];
  const drives = samples[0] && samples[0].attArmQ && (Math.abs(samples[0].attArmQ[0] - bindQ[0]) > 0.05 || Math.abs(samples[0].attArmQ[3] - bindQ[3]) > 0.05);
  check("retargeted clip drives bones (arm != bind)", drives, JSON.stringify(samples[0] && samples[0].attArmQ));
  const hipsMoved = samples.some((p, i) => i > 0 && p.attHips && samples[0].attHips && (Math.abs(p.attHips[0] - samples[0].attHips[0]) > 0.1 || Math.abs(p.attHips[1] - samples[0].attHips[1]) > 0.1));
  check("retargeted hips travel over the clip", hipsMoved, JSON.stringify(samples.map((p) => p.attHips)));
  const spineMoves = samples.some((p, i) => i > 0 && p.attSpineQ && samples[0].attSpineQ && JSON.stringify(p.attSpineQ) !== JSON.stringify(samples[0].attSpineQ));
  check("spine segment moves independently", spineMoves, "");
  const grounded = samples.every((p) => p.attMinY === null || Math.abs(p.attMinY - p.matY) < 0.35);
  check("attacker stays near the mat (minY within 0.35 of matY)", grounded, JSON.stringify(samples.map((p) => p.attMinY)));
  const clipHome = samples[0] && samples[0].attPos && Math.abs(samples[0].attPos[0] - 0.5) < 0.01 && Math.abs(samples[0].attPos[1] - 1) < 0.01;
  check("practice preview uses clip-home staging", clipHome, JSON.stringify(samples[0] && samples[0].attPos));
  // loop:false — after 10s the preview ends itself and restores the bind pose.
  await sleep(2500);
  const end = await cdp.eval(`({ preview: preview ? preview.moveId : null, chip: (function(){ var c=document.getElementById("pv-chip"); return c && !c.classList.contains("hidden") ? c.textContent : null; })(), attPos: bannonModel ? [+bannonModel.position.x.toFixed(2), +bannonModel.position.z.toFixed(2)] : null })`);
  console.log("  after end:", JSON.stringify(end));
  check("loop:false clip ends itself (preview null)", end.preview === null, "preview=" + end.preview);
  check("practice spot restored after clip end", end.attPos && Math.abs(end.attPos[0] - 1) < 0.01 && Math.abs(end.attPos[1]) < 0.01, JSON.stringify(end.attPos));
  console.log("== JS exceptions seen: " + cdp.exceptions.length + " ==");
  cdp.exceptions.slice(0, 5).forEach((e) => console.log("  EXC:", String(e).slice(0, 300)));
  check("zero uncaught JS exceptions", cdp.exceptions.length === 0, cdp.exceptions.length + " exceptions");
  console.log("RESULT: " + pass + " PASS, " + fail + " FAIL");
  cdp.close();
  await closeTarget(t.id);
  stopChrome();
  process.exit(fail ? 1 : 0);
})().catch((e) => { console.error("FATAL:", e.message); try { stopChrome(); } catch (_) {} process.exit(1); });
