#!/usr/bin/env node
/* Lane C2 torso probe — resolve sitting-vs-flat at the pair's final pose.
   Samples receiver (oppModel) + attacker (bannonModel) Hips/Head world
   positions ~2.5x/s through the whole 4022 clip and logs the head-hips
   vector: flat => head y ~= hips y (dy ~ 0, horizontal ~0.5 m);
   sitting => head ~0.5 m ABOVE hips (dy ~ 0.5, horizontal ~ 0).
   Also one screenshot at elapsed ~9.9 (last frame before restore).
   Runs ON the Oracle VM. Needs /tmp/pair_4022.json.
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
// Torso probe: Hips + Head world pos for both performers, plus clip time.
// Head-hips vector discriminates flat (dy~0, horiz~0.5) from sitting (dy~0.5, horiz~0).
const TORSO = `(() => {
  function bone(m, n) { var f = null; if (m) m.traverse(function (o) { if (o.isBone && o.name === n) f = o; }); return f; }
  function wp(m, n) { var b = bone(m, n); if (!b) return null; var v = new THREE.Vector3(); b.getWorldPosition(v); return [+v.x.toFixed(2), +v.y.toFixed(2), +v.z.toFixed(2)]; }
  function vec(a, b) { if (!a || !b) return null; var dx = b[0]-a[0], dy = b[1]-a[1], dz = b[2]-a[2]; return { dy: +dy.toFixed(2), horiz: +Math.hypot(dx, dz).toFixed(2), len: +Math.hypot(dx, dy, dz).toFixed(2) }; }
  var ah = wp(bannonModel, "mixamorigHips"), ahd = wp(bannonModel, "mixamorigHead");
  var oh = wp(oppModel, "mixamorigHips"), ohd = wp(oppModel, "mixamorigHead");
  return { elapsed: preview ? +((performance.now() - preview.start) / 1000).toFixed(2) : null,
    preview: preview ? preview.moveId : null,
    attHips: ah, attHead: ahd, attVec: vec(ah, ahd),
    oppHips: oh, oppHead: ohd, oppVec: vec(oh, ohd),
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
  await cdp.eval(`CAM_MODEL.r = 8.5; CAM_MODEL.lookX = -0.5; CAM_MODEL.lookY = 1.4; elevation = 0.5; 'mat-cam2';`);
  await cdp.eval("previewCache['__pair_4022'] = " + pairJson + "; 'ok';");
  await cdp.eval(`startPreview("__pair_4022", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "pair preview started");
  // Sample the torso vector ~2.5x/s until the clip ends (elapsed ~10.4).
  console.log("  elapsed | oppHips.y | oppHead.y | oppVec(dy,horiz,len) | attVec(dy,horiz,len)");
  let shotTaken = false;
  const t0 = Date.now();
  while (Date.now() - t0 < 30000) {
    let p;
    try { p = await cdp.eval(TORSO); } catch (e) { console.log("  probe err:", e.message); break; }
    if (!p || p.preview === null) { console.log("  clip ended (preview null)"); break; }
    const ov = p.oppVec, av = p.attVec;
    console.log(`  ${String(p.elapsed).padStart(6)} | ${String(p.oppHips ? p.oppHips[1] : "?").padStart(7)} | ${String(p.oppHead ? p.oppHead[1] : "?").padStart(7)} | opp dy=${ov ? ov.dy : "?"} hz=${ov ? ov.horiz : "?"} len=${ov ? ov.len : "?"} | att dy=${av ? av.dy : "?"} hz=${av ? av.horiz : "?"} len=${av ? av.len : "?"}`);
    if (!shotTaken && p.elapsed >= 9.9) { shotTaken = true; await cdp.shot("v14-torso-final.png"); }
    await sleep(400);
  }
  const fin = await cdp.eval(TORSO);
  console.log("  final probe:", JSON.stringify(fin));
  cdp.close();
  stopChrome();
  console.log("TORSO DONE");
  process.exit(0);
})().catch((e) => { console.error("FATAL:", e.message); try { stopChrome(); } catch (_) {} process.exit(1); });
