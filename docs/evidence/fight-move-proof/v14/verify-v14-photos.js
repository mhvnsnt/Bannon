#!/usr/bin/env node
/* Lane C2 photo run — re-shoot the two pair moments whose run-4 shots
   missed framing: the ~5 s inversion (run-4 t5 caught the follow-through,
   receiver off-frame) and the final flat pose (run-4 final hid the
   receiver behind the practice panel). Photo-only: no gates, just shots
   + confirming probes. Runs ON the Oracle VM. Needs /tmp/pair_4022.json.
   Shots -> /dev/shm/lane-c2-shots/ */
"use strict";
const fs = require("fs");
const { spawn } = require("child_process");
const BASE = "http://127.0.0.1/moveset/index.html";
const CHROME = "/home/ubuntu/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome";
const PROFILE = "/dev/shm/chrome-lane-c2";
const CDP_PORT = 9229;
const CHROME_URL = "http://127.0.0.1:" + CDP_PORT;
const SHOTS = "/dev/shm/lane-c2-shots";
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
fs.mkdirSync(SHOTS, { recursive: true });

let chromeProc = null;
async function startChrome() {
  chromeProc = spawn(CHROME, ["--headless", "--no-sandbox", "--disable-dev-shm-usage",
    "--disable-gpu", "--remote-debugging-port=" + CDP_PORT, "--user-data-dir=" + PROFILE,
    "--use-gl=angle", "--use-angle=swiftshader", "--mute-audio",
    "--disk-cache-size=1048576", "--media-cache-size=1048576",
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
      const timer = setTimeout(() => {
        if (this.pending.has(id)) { this.pending.delete(id); rej(new Error("CDP timeout: " + method)); }
      }, 30000);
      this.pending.set(id, { res: (v) => { clearTimeout(timer); res(v); }, rej: (e) => { clearTimeout(timer); rej(e); } });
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
async function waitElapsed(cdp, target, timeoutMs, label) {
  const t0 = Date.now();
  while (Date.now() - t0 < timeoutMs) {
    try {
      const e = await cdp.eval("preview ? (performance.now() - preview.start) / 1000 : null");
      if (e !== null && e >= target) { console.log("  ok:", label, "elapsed=" + e.toFixed(2)); return true; }
      if (e === null) { console.log("  ENDED before:", label); return false; }
    } catch (e) {}
    await sleep(250);
  }
  console.log("  TIMEOUT:", label);
  return false;
}
const PROBE = `(() => {
  function bone(m, n) { var f = null; if (m) m.traverse(function (o) { if (o.isBone && o.name === n) f = o; }); return f; }
  function wp(m, n) { var b = bone(m, n); if (!b) return null; var v = new THREE.Vector3(); b.getWorldPosition(v); return [+v.x.toFixed(2), +v.y.toFixed(2), +v.z.toFixed(2)]; }
  return { elapsed: preview ? +((performance.now() - preview.start) / 1000).toFixed(2) : null,
    preview: preview ? preview.moveId : null,
    attHips: wp(bannonModel, "mixamorigHips"), oppHips: wp(oppModel, "mixamorigHips"),
    oppPos: oppModel ? [+oppModel.position.x.toFixed(2), +oppModel.position.z.toFixed(2)] : null,
    matY: +matY().toFixed(2) };
})()`;

(async () => {
  const pairJson = fs.readFileSync("/tmp/pair_4022.json", "utf8");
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
  await cdp.eval(`document.querySelector('[data-action="practice-start"]').click()`);
  await waitFor(cdp, "practiceStaged === true", 60000, "practice staged");
  await sleep(2500);
  // Zoomed camera for the peak burst (proven framing for the inversion).
  await cdp.eval(`CAM_MODEL.r = 7; CAM_MODEL.lookY = 1.9; 'zoomed';`);
  await cdp.eval("previewCache['__pair_4022'] = " + pairJson + "; 'ok';");
  await cdp.eval(`startPreview("__pair_4022", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "pair preview started");
  // Peak burst: screenshot capture lags the trigger by 0-1.5 s in this
  // setup, so bracket the inversion with 4 triggers.
  for (const [target, name] of [[4.4, "v14-peak-a.png"], [4.9, "v14-peak-b.png"], [5.4, "v14-peak-c.png"], [5.9, "v14-peak-d.png"]]) {
    await waitElapsed(cdp, target, 30000, "elapsed " + target);
    await cdp.shot(name);
  }
  const pk = await cdp.eval(PROBE);
  console.log("  after peak burst:", JSON.stringify(pk));
  // Final camera: mat-cam but lookX -0.5 (run 4's lookX 0.5 put the
  // receiver at x~0.7 behind the practice panel; -0.5 shifts the view
  // so both bodies clear it).
  await cdp.eval(`CAM_MODEL.r = 8.5; CAM_MODEL.lookX = -0.5; CAM_MODEL.lookY = 1.4; elevation = 0.5; 'mat-cam2';`);
  for (const [target, name] of [[8.2, "v14-final-a.png"], [8.6, "v14-final-b.png"], [9.0, "v14-final-c.png"]]) {
    await waitElapsed(cdp, target, 30000, "elapsed " + target);
    await cdp.shot(name);
  }
  const fin = await cdp.eval(PROBE);
  console.log("  final probe:", JSON.stringify(fin));
  await waitFor(cdp, "typeof preview !== 'undefined' && !preview", 30000, "clip ended");
  cdp.close();
  stopChrome();
  console.log("PHOTOS DONE");
  process.exit(0);
})().catch((e) => { console.error("FATAL:", e.message); try { stopChrome(); } catch (_) {} process.exit(1); });
