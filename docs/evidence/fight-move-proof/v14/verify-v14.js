#!/usr/bin/env node
/* Lane C2 verify — v14 (_staging support). Runs ON the Oracle VM (local
   Chrome cannot reach the Oracle IP). Spawns VM Playwright Chromium
   (chromium-1200), drives http://127.0.0.1/moveset/ (nginx localhost),
   kills Chrome on exit.
   Usage (on VM): node verify-v14.js
   Needs /tmp/pair_4022.json (lane B paired move, 4022 Suplex 8).
   Shots -> /tmp/lane-c2-shots/ (scp back after the run). */
"use strict";
const fs = require("fs");
const { spawn } = require("child_process");
const BASE = "http://127.0.0.1/moveset/index.html";
const CHROME = "/home/ubuntu/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome";
/* Profile + shots on /dev/shm (RAM-backed): the VM disk was at 3.9 MB free
   and the 37 MB Chrome profile wedged the renderer mid-load on run 1.
   /dev/shm has 5.9 GB free. Cleaned after the run. */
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
      // 30 s send timeout: run 1 hung forever on a wedged renderer
      // (Runtime.evaluate never settled). waitFor catches rejections.
      const timer = setTimeout(() => {
        if (this.pending.has(id)) {
          this.pending.delete(id);
          rej(new Error("CDP timeout: " + method));
        }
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
/* Elapsed-driven probe timing (run 3): wall-clock sleeps drifted ~4 s
   over the 10 s clip in run 2 (waitFor polls every 2 s + probe/eval
   latency), so the "5 s" probe landed at elapsed 9.12. Poll the clip's
   own elapsed clock instead. The rendered pose lags elapsed by ~0.45 s
   (headless render lag), so callers wait for poseTime + 0.45. */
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
  var distXZ = (ah && oh) ? +Math.hypot(ah[0]-oh[0], ah[2]-oh[2]).toFixed(2) : null;
  return { view: state.view, practiceStaged: practiceStaged,
    preview: preview ? preview.moveId : null,
    elapsed: preview ? +((performance.now() - preview.start) / 1000).toFixed(2) : null,
    chip: (function(){ var c=document.getElementById("pv-chip"); return c && !c.classList.contains("hidden") ? c.textContent : null; })(),
    attHips: ah, oppHips: oh, hipsDist: dist, hipsDistXZ: distXZ,
    attArmQ: q(bannonModel, "mixamorigLeftArm"),
    attPos: bannonModel ? [+bannonModel.position.x.toFixed(3), +bannonModel.position.z.toFixed(3)] : null,
    attYaw: bannonModel ? +bannonModel.rotation.y.toFixed(3) : null,
    attQuat: bannonModel ? [+bannonModel.quaternion.x.toFixed(2), +bannonModel.quaternion.y.toFixed(2), +bannonModel.quaternion.z.toFixed(2), +bannonModel.quaternion.w.toFixed(2)] : null,
    oppPos: oppModel ? [+oppModel.position.x.toFixed(3), +oppModel.position.z.toFixed(3)] : null,
    oppYaw: oppModel ? +oppModel.rotation.y.toFixed(3) : null,
    oppVisible: oppModel ? oppModel.visible : null,
    bodyScale: bannonModel ? +bannonModel.scale.x.toFixed(3) : null,
    matY: +matY().toFixed(3), attMinY: boxMinY(bannonModel), oppMinY: boxMinY(oppModel) };
})()`;

(async () => {
  let pass = 0, fail = 0;
  const PAIR_FILE = "/tmp/pair_4022.json";
  const pairJson = fs.readFileSync(PAIR_FILE, "utf8");
  const pair = JSON.parse(pairJson);
  const STG = pair._staging.receiver; // { position: [0.3639, 0, -1.2176], yaw_deg: -0 }
  function check(name, ok, detail) {
    if (ok) { pass++; console.log("PASS  " + name); }
    else { fail++; console.log("FAIL  " + name + (detail ? " -- " + detail : "")); }
  }
  await startChrome();
  const t = await newTarget();
  let cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Page.enable");
  await cdp.send("Runtime.enable");
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 1280, height: 800, deviceScaleFactor: 1, mobile: false });
  await cdp.send("Page.navigate", { url: BASE + "#w=masahiro-chono&v=slots&cat=ground" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load");
  await cdp.send("Page.bringToFront");
  await sleep(1000);
  await waitFor(cdp, "window.threeReady", 90000, "threeReady");
  await waitFor(cdp, "typeof bannonModel !== 'undefined' && !!bannonModel", 120000, "bannonModel");
  await sleep(2000);

  const marker = await cdp.eval(`(function(){ var s=document.querySelector('script[src*="app.js"]'); return s ? s.getAttribute('src') : null; })()`);
  console.log("  app.js marker:", marker);
  check("v14 served", marker === "app.js?v=14", marker);

  console.log("== 1. non-practice regression: 2k26_2k26_german_suplex_7 ==");
  await cdp.eval(`startPreview("2k26_2k26_german_suplex_7", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "preview started");
  await sleep(1200);
  const np = await cdp.eval(PROBE_EXPR);
  console.log("  probe:", JSON.stringify(np));
  check("non-practice contact (hipsDist<=0.8)", np.hipsDist !== null && np.hipsDist <= 0.8, "hipsDist=" + np.hipsDist);
  check("non-practice grounded", np.attMinY === np.matY && np.oppMinY === np.matY, JSON.stringify({attMinY: np.attMinY, oppMinY: np.oppMinY, matY: np.matY}));
  await cdp.shot("v14-nonpractice.png");
  await cdp.eval("stopPreview()");
  await sleep(500);

  console.log("== 2. practice face-off AFTER a preview + body scale read ==");
  await cdp.eval(`go("practice-opts")`);
  await sleep(1500);
  await cdp.eval(`document.querySelector('[data-action="practice-start"]').click()`);
  await waitFor(cdp, "typeof practiceStaged !== 'undefined' && practiceStaged === true", 60000, "practice staged");
  await sleep(2500);
  const fo = await cdp.eval(PROBE_EXPR);
  console.log("  face-off:", JSON.stringify(fo));
  check("both bodies visible at face-off", fo.oppVisible === true, "oppVisible=" + fo.oppVisible);
  check("attacker at practice spot (1,0)", fo.attPos && Math.abs(fo.attPos[0] - 1) < 0.01 && Math.abs(fo.attPos[1]) < 0.01, JSON.stringify(fo.attPos));
  check("opponent at practice spot (-1,0)", fo.oppPos && Math.abs(fo.oppPos[0] + 1) < 0.01 && Math.abs(fo.oppPos[1]) < 0.01, JSON.stringify(fo.oppPos));
  const SCALE = fo.bodyScale;
  const REST_HIPS_Y = fo.attHips ? fo.attHips[1] : null;
  console.log("  bodyScale:", SCALE, " restHipsY:", REST_HIPS_Y);
  check("body scale read live (~1.23)", SCALE !== null && Math.abs(SCALE - 1.23) < 0.02, "scale=" + SCALE);
  const expRx = 0.5 + STG.position[0] * SCALE;
  const expRz = 1.0 + STG.position[2] * SCALE;
  const expDist = Math.hypot(STG.position[0], STG.position[2]) * SCALE;
  console.log("  expected receiver pos:", [+expRx.toFixed(3), +expRz.toFixed(3)], " expected spacing:", +expDist.toFixed(3));
  await cdp.shot("v14-practice-faceoff.png");

  console.log("== 3. THE PAIR: 4022 Suplex 8 (_staging) in practice play ==");
  // Zoom in for the contact eye-check (harness-only; CAM_MODEL.r is read
  // every frame by the animate loop). Restore after the pair section.
  await cdp.eval(`CAM_MODEL.r = 7; CAM_MODEL.lookY = 1.9; 'zoomed';`);
  await cdp.eval("previewCache['__pair_4022'] = " + pairJson + "; 'ok';");
  await cdp.eval(`startPreview("__pair_4022", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "pair preview started");
  await waitElapsed(cdp, 0.5, 30000, "pair elapsed 0.5");
  const p0 = await cdp.eval(PROBE_EXPR);
  console.log("  pair t0:", JSON.stringify(p0));
  check("pair: attacker at clip home (0.5,1)", p0.attPos && Math.abs(p0.attPos[0] - 0.5) < 0.01 && Math.abs(p0.attPos[1] - 1) < 0.01, JSON.stringify(p0.attPos));
  check("pair: receiver at _staging offset (scaled)", p0.oppPos && Math.abs(p0.oppPos[0] - expRx) < 0.03 && Math.abs(p0.oppPos[1] - expRz) < 0.03, JSON.stringify({oppPos: p0.oppPos, expected: [+expRx.toFixed(3), +expRz.toFixed(3)]}));
  check("pair: receiver yaw = staging yaw (0)", p0.oppYaw !== null && Math.abs(p0.oppYaw) < 0.02, "oppYaw=" + p0.oppYaw);
  check("pair: NOT the hardcoded spot (-0.5,-1)", p0.oppPos && (Math.abs(p0.oppPos[0] + 0.5) > 0.5 || Math.abs(p0.oppPos[1] + 1) > 0.5), JSON.stringify(p0.oppPos));
  // Spacing from MODEL positions (time-independent): hips drift with the
  // clip's early root motion, so a hips-based check at elapsed>0 misreads.
  const modelDist = (p0.attPos && p0.oppPos) ? +Math.hypot(p0.attPos[0] - p0.oppPos[0], p0.attPos[1] - p0.oppPos[1]).toFixed(3) : null;
  check("pair: face-off spacing = 1.27m x scale (~1.55)", modelDist !== null && Math.abs(modelDist - expDist) < 0.03, "modelDist=" + modelDist + " expected~" + expDist.toFixed(3));
  check("pair: both grounded at t0", p0.attMinY === p0.matY && p0.oppMinY === p0.matY, JSON.stringify({attMinY: p0.attMinY, oppMinY: p0.oppMinY, matY: p0.matY}));
  await cdp.shot("v14-pair-t0.png");
  await waitElapsed(cdp, 2.95, 30000, "pair elapsed 2.95 (grip pose ~2.5)");
  const p25 = await cdp.eval(PROBE_EXPR);
  console.log("  pair ~2.5s (grip):", JSON.stringify(p25));
  check("pair: poses advance (attacker hips move)", JSON.stringify(p0.attHips) !== JSON.stringify(p25.attHips), JSON.stringify({h0: p0.attHips, h25: p25.attHips}));
  check("pair: receiver pose advances", JSON.stringify(p0.oppHips) !== JSON.stringify(p25.oppHips), JSON.stringify({h0: p0.oppHips, h25: p25.oppHips}));
  await cdp.shot("v14-pair-t25.png");
  // Peak capture (run 4): the receiver's overhead moment is BRIEF — p.y
  // peaks 0.909 at 5.15 s and is back to 0.10 by 5.8 s (fine-curve fit
  // on the clip data; run 3's single probe at pose 5.7 missed it by
  // 0.5 s). Dense-sample across the whole lift window and keep the max
  // height / min gap; shoot the moment the pose goes overhead.
  await waitElapsed(cdp, 4.2, 30000, "pair elapsed 4.2 (peak window start)");
  let peakY = -Infinity, peakXZ = Infinity, peakProbe = null, peakShotTaken = false, peakGrounded = true;
  for (let i = 0; i < 40; i++) {
    const s = await cdp.eval(PROBE_EXPR);
    if (!s.preview) break;
    if (s.oppHips && s.oppHips[1] > peakY) { peakY = s.oppHips[1]; peakProbe = s; }
    if (s.hipsDistXZ !== null && s.hipsDistXZ < peakXZ) peakXZ = s.hipsDistXZ;
    if (s.attMinY !== s.matY) peakGrounded = false;
    if (!peakShotTaken && s.oppHips && REST_HIPS_Y !== null && (s.oppHips[1] - REST_HIPS_Y) > 0.7) {
      await cdp.shot("v14-pair-t5.png");
      peakShotTaken = true;
    }
    if (s.elapsed >= 6.8) break;
    await sleep(150);
  }
  console.log("  pair peak window:", JSON.stringify({peakY: peakY, peakXZ: peakXZ, peakElapsed: peakProbe && peakProbe.elapsed, peakShotTaken: peakShotTaken}));
  check("pair: receiver lifted overhead at ~5s (hips > rest+0.8)", REST_HIPS_Y !== null && (peakY - REST_HIPS_Y) > 0.8, "peakY=" + peakY + " rest=" + REST_HIPS_Y);
  check("pair: horizontal hips gap small at ~5s (over the shoulder)", peakXZ < 0.8, "minHipsDistXZ=" + peakXZ);
  check("pair: attacker stays grounded through the lift", peakGrounded, "attMinY left the mat during the peak window");
  if (!peakShotTaken) await cdp.shot("v14-pair-t5.png");
  // Higher camera for the landing/final shots: a flat body on the mat is
  // invisible from the low zoomed angle (run 2's t5 shot showed only the
  // standing attacker). Elevation 0.5 + lookY 1.4 looks down at the mat.
  await cdp.eval(`CAM_MODEL.r = 8.5; CAM_MODEL.lookX = 0.5; CAM_MODEL.lookY = 1.4; elevation = 0.5; 'mat-cam';`);
  await waitElapsed(cdp, 7.95, 30000, "pair elapsed 7.95 (landing pose ~7.5)");
  const p75 = await cdp.eval(PROBE_EXPR);
  console.log("  pair ~7.5s (landing):", JSON.stringify(p75));
  check("pair: receiver descending at ~7.5s (hips below rest)", p75.oppHips && REST_HIPS_Y !== null && p75.oppHips[1] < REST_HIPS_Y - 0.3, "oppHipsY=" + (p75.oppHips && p75.oppHips[1]) + " rest=" + REST_HIPS_Y);
  await cdp.shot("v14-pair-t75.png");
  await waitFor(cdp, "typeof preview !== 'undefined' && !preview", 30000, "pair clip ended");
  await sleep(500);
  const pEnd = await cdp.eval(PROBE_EXPR);
  console.log("  pair end:", JSON.stringify(pEnd));
  await cdp.shot("v14-pair-t10.png");
  check("pair: clip ends itself (loop:false)", pEnd.preview === null, "preview=" + pEnd.preview);
  check("pair: practice spots restored after end", pEnd.attPos && Math.abs(pEnd.attPos[0] - 1) < 0.01 && pEnd.oppPos && Math.abs(pEnd.oppPos[0] + 1) < 0.01, JSON.stringify({attPos: pEnd.attPos, oppPos: pEnd.oppPos}));
  check("pair: opponent stays visible after end (practice)", pEnd.oppVisible === true, "oppVisible=" + pEnd.oppVisible);
  // Final-pose checks need a probe BEFORE the clip ends (stopPreview
  // restores bind pose). Re-play; probe at elapsed 9.0 (pose ~8.6,
  // receiver already flat: p.y -0.93 at 8.6s vs -0.946 at 10.0s).
  // Run 3 waited for 9.5 and the clip ended between the wait and the
  // probe (preview null, face-off restored) — 9.0 leaves margin.
  await cdp.eval(`startPreview("__pair_4022", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "pair replay started");
  await waitElapsed(cdp, 9.0, 30000, "pair replay elapsed 9.0 (final pose ~8.6)");
  const pFin = await cdp.eval(PROBE_EXPR);
  console.log("  pair final pose (~8.6s):", JSON.stringify(pFin));
  await cdp.shot("v14-pair-final.png");
  check("pair: receiver flat on mat at end (hips ~ matY)", pFin.oppHips && Math.abs(pFin.oppHips[1] - pFin.matY) < 0.45, "oppHipsY=" + (pFin.oppHips && pFin.oppHips[1]) + " matY=" + pFin.matY);
  check("pair: attacker standing at end (hips high)", pFin.attHips && (pFin.attHips[1] - pFin.matY) > 0.8, "attHipsY=" + (pFin.attHips && pFin.attHips[1]) + " matY=" + pFin.matY);
  check("pair: receiver grounded at end (flat on mat)", pFin.oppMinY !== null && Math.abs(pFin.oppMinY - pFin.matY) < 0.05, "oppMinY=" + pFin.oppMinY + " matY=" + pFin.matY);
  await sleep(1200); // let it end + restore
  await cdp.eval(`CAM_MODEL.r = 12.0; CAM_MODEL.lookX = -1.1; CAM_MODEL.lookY = 2.3; elevation = 0.3; 'unzoomed';`);

  console.log("== 4. fallback regression: 2k26_vader_bomb (NO _staging) ==");
  await cdp.eval(`startPreview("2k26_vader_bomb", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "preview started");
  await sleep(800);
  const v1 = await cdp.eval(PROBE_EXPR);
  console.log("  vader early:", JSON.stringify(v1));
  check("fallback: attacker at clip home (0.5,1)", v1.attPos && Math.abs(v1.attPos[0] - 0.5) < 0.01 && Math.abs(v1.attPos[1] - 1) < 0.01, JSON.stringify(v1.attPos));
  check("fallback: receiver at hardcoded clip home (-0.5,-1)", v1.oppPos && Math.abs(v1.oppPos[0] + 0.5) < 0.01 && Math.abs(v1.oppPos[1] + 1) < 0.01, JSON.stringify(v1.oppPos));
  check("fallback: receiver yaw = baked theta_r (-1.107)", v1.oppYaw !== null && Math.abs(v1.oppYaw + 1.107) < 0.01, "oppYaw=" + v1.oppYaw);
  await cdp.shot("v14-practice-vader-early.png");
  await sleep(2200);
  const v2 = await cdp.eval(PROBE_EXPR);
  console.log("  vader mid:", JSON.stringify(v2));
  const moved = JSON.stringify(v1.attHips) !== JSON.stringify(v2.attHips) || JSON.stringify(v1.attArmQ) !== JSON.stringify(v2.attArmQ);
  check("fallback: attacker pose advances over time", moved, "");
  const oppMoved = JSON.stringify(v1.oppHips) !== JSON.stringify(v2.oppHips);
  check("fallback: receiver pose advances over time", oppMoved, "");
  check("fallback: mid-clip grounded", v2.attMinY === v2.matY && v2.oppMinY === v2.matY, JSON.stringify({attMinY: v2.attMinY, oppMinY: v2.oppMinY, matY: v2.matY}));
  await cdp.shot("v14-practice-vader-mid.png");
  await sleep(2200);
  await cdp.shot("v14-practice-vader-late.png");
  await cdp.eval("stopPreview()");
  await sleep(500);
  const rs = await cdp.eval(PROBE_EXPR);
  console.log("  after stop:", JSON.stringify(rs));
  check("fallback: stop restores attacker to practice spot (1,0)", rs.attPos && Math.abs(rs.attPos[0] - 1) < 0.01 && Math.abs(rs.attPos[1]) < 0.01, JSON.stringify(rs.attPos));
  check("fallback: stop restores opponent to practice spot (-1,0)", rs.oppPos && Math.abs(rs.oppPos[0] + 1) < 0.01 && Math.abs(rs.oppPos[1]) < 0.01, JSON.stringify(rs.oppPos));
  check("fallback: opponent stays visible after stop (practice)", rs.oppVisible === true, "oppVisible=" + rs.oppVisible);

  console.log("== 5. colon-form clip (lane-B contract form) plays ==");
  await cdp.eval(`(async () => {
    var c = await (await fetch("data/previews/2k26_vader_bomb.json")).json();
    var cc = JSON.parse(JSON.stringify(c));
    cc.performers.forEach(function (p) {
      var t2 = {};
      Object.keys(p.tracks).forEach(function (k) { t2["mixamorig:" + k.slice("mixamorig".length)] = p.tracks[k]; });
      p.tracks = t2;
    });
    previewCache["__colon_test"] = cc;
    return Object.keys(cc.performers[0].tracks).slice(0, 2);
  })()`);
  await cdp.eval(`startPreview("__colon_test", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "colon preview started");
  await sleep(1000);
  const c1 = await cdp.eval(PROBE_EXPR);
  console.log("  colon probe 1:", JSON.stringify({attArmQ: c1.attArmQ, attHips: c1.attHips, oppHips: c1.oppHips, preview: c1.preview}));
  await sleep(1500);
  const c2 = await cdp.eval(PROBE_EXPR);
  console.log("  colon probe 2:", JSON.stringify({attArmQ: c2.attArmQ, attHips: c2.attHips, oppHips: c2.oppHips}));
  const bindQ = [0.27, 0, 0, 0.96];
  const colonDrives = c1.attArmQ && (Math.abs(c1.attArmQ[0] - bindQ[0]) > 0.05 || Math.abs(c1.attArmQ[3] - bindQ[3]) > 0.05);
  check("colon-form clip drives bones (arm != bind)", colonDrives, JSON.stringify(c1.attArmQ));
  check("colon-form clip advances over time", JSON.stringify(c1.attArmQ) !== JSON.stringify(c2.attArmQ), "");
  await cdp.shot("v14-colon-form.png");
  await cdp.eval("stopPreview()");
  await sleep(500);

  console.log("== 6. UI tap: 2k26 trial row WITH a clip (abdullah-the-butcher) ==");
  await cdp.send("Page.navigate", { url: BASE + "#w=abdullah-the-butcher&v=practice-opts" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load (abdullah)");
  await cdp.send("Page.bringToFront");
  await sleep(1000);
  await waitFor(cdp, "window.threeReady", 90000, "threeReady (abdullah)");
  await waitFor(cdp, "typeof bannonModel !== 'undefined' && !!bannonModel", 120000, "bannonModel (abdullah)");
  await sleep(1500);
  await cdp.eval(`document.querySelector('[data-action="practice-start"]').click()`);
  await waitFor(cdp, "practiceStaged === true", 60000, "practice staged (abdullah)");
  await sleep(2000);
  const pick = await cdp.eval(`(async () => {
    var rows = document.querySelectorAll('[data-action="practice-try"]');
    for (var i = 0; i < rows.length; i++) {
      var id = rows[i].dataset.id || "";
      if (id.indexOf("2k26_") !== 0) continue;
      try { var r = await fetch("data/previews/" + id + ".json", { method: "HEAD" }); if (r.ok) return id; }
      catch (e) {}
    }
    return null;
  })()`);
  console.log("  picked 2k26 row with clip:", pick);
  check("a 2k26 trial row with a clip exists", !!pick, "none found");
  if (pick) {
    await cdp.eval(`(function(){ var rows = document.querySelectorAll('[data-action="practice-try"]'); for (var i = 0; i < rows.length; i++) { if (rows[i].dataset.id === "${pick}") { rows[i].click(); break; } } })()`);
    await sleep(2000);
    const tp = await cdp.eval(PROBE_EXPR);
    console.log("  after tap:", JSON.stringify({preview: tp.preview, chip: tp.chip, attArmQ: tp.attArmQ, attPos: tp.attPos, oppPos: tp.oppPos}));
    check("tap on 2k26 trial row starts its preview", tp.preview === pick, "preview=" + tp.preview);
    check("tap preview drives bones (arm != bind)", tp.attArmQ && Math.abs(tp.attArmQ[0] - 0.27) > 0.05, JSON.stringify(tp.attArmQ));
    check("tap preview uses clip-home staging", tp.attPos && Math.abs(tp.attPos[0] - 0.5) < 0.01 && Math.abs(tp.attPos[1] - 1) < 0.01, JSON.stringify(tp.attPos));
    await cdp.shot("v14-practice-tap-2k26.png");
    await cdp.eval("stopPreview()");
  }

  console.log("== 7. phone-size pass (390x844) ==");
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 390, height: 844, deviceScaleFactor: 2, mobile: true });
  await sleep(2000);
  await cdp.eval(`startPreview("2k26_vader_bomb", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "preview started");
  await sleep(2500);
  const ph = await cdp.eval(PROBE_EXPR);
  console.log("  phone probe:", JSON.stringify({preview: ph.preview, attPos: ph.attPos, oppPos: ph.oppPos, attHips: ph.attHips, oppHips: ph.oppHips}));
  check("phone: preview plays at 390x844", ph.preview === "2k26_vader_bomb", "preview=" + ph.preview);
  await cdp.shot("v14-phone-practice-vader.png");
  await cdp.eval("stopPreview()");

  console.log("== 8. RACE (pair): fresh page, pair preview while opp GLB loads ==");
  // Fresh renderer (new target): the old tab's memory cache served the GLB
  // instantly even with the disk cache cleared — a new renderer has none.
  const exceptionsBefore = cdp.exceptions.length;
  try { await closeTarget(t.id); } catch (e) {}
  cdp.close();
  await sleep(1500); // let Chrome settle after closing the old target
  // Run 2 FATAL'd here ("CDP socket closed") on the first new-target
  // connect — retry the setup twice before giving up on the section.
  let t2 = null, raceSetupOk = false;
  for (let attempt = 1; attempt <= 3 && !raceSetupOk; attempt++) {
    try {
      console.log("  race setup attempt " + attempt);
      t2 = await newTarget();
      cdp = new CDP(t2.webSocketDebuggerUrl);
      await cdp.connect();
      await cdp.send("Page.enable");
      await cdp.send("Runtime.enable");
      raceSetupOk = true;
    } catch (e) {
      console.log("  race setup attempt " + attempt + " failed: " + e.message);
      try { cdp.close(); } catch (_) {}
      if (t2) { try { await closeTarget(t2.id); } catch (_) {} }
      await sleep(2000);
    }
  }
  check("race: fresh target + CDP session established", raceSetupOk, raceSetupOk ? "" : "3 setup attempts failed");
  if (raceSetupOk) {
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 1280, height: 800, deviceScaleFactor: 1, mobile: false });
  await cdp.send("Network.enable");
  await cdp.send("Network.setCacheDisabled", { cacheDisabled: true });
  await cdp.send("Network.clearBrowserCache");
  await cdp.send("Page.navigate", { url: BASE + "#w=masahiro-chono&v=practice-opts" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load (race)");
  await cdp.send("Page.bringToFront");
  await sleep(1000);
  await waitFor(cdp, "window.threeReady", 90000, "threeReady (race)");
  await waitFor(cdp, "typeof bannonModel !== 'undefined' && !!bannonModel", 120000, "bannonModel (race)");
  await sleep(1000);
  await cdp.eval("previewCache['__pair_4022'] = " + pairJson + "; 'ok';");
  await cdp.send("Network.emulateNetworkConditions", { offline: false, latency: 100, downloadThroughput: 200 * 1024, uploadThroughput: 200 * 1024 });
  await cdp.eval(`document.querySelector('[data-action="practice-start"]').click()`);
  await waitFor(cdp, "practiceStaged === true", 60000, "practice staged (race)");
  // NO sleep: start the pair preview at once, while the opponent GLB is still in flight.
  const raceState = await cdp.eval(`({ oppLoaded: typeof oppModel !== 'undefined' && !!oppModel, oppLoading: oppLoading })`);
  console.log("  opp state at preview start:", JSON.stringify(raceState));
  check("race is live (opp GLB not yet loaded)", raceState.oppLoaded === false, JSON.stringify(raceState));
  await cdp.eval(`startPreview("__pair_4022", {quiet:true})`);
  // Two-performer begin() waits for the receiver GLB (~5s under throttle).
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 90000, "race pair preview started");
  const raceSamples = [];
  for (let i = 0; i < 8; i++) {
    await sleep(1300);
    const p = await cdp.eval(PROBE_EXPR);
    raceSamples.push(p);
    console.log("  race s" + i + ":", JSON.stringify({elapsed: p.elapsed, preview: p.preview, attQuat: p.attQuat, attHips: p.attHips, oppPos: p.oppPos, oppYaw: p.oppYaw, oppVisible: p.oppVisible, bodyScale: p.bodyScale}));
    if (i === 3) await cdp.shot("v14-race-mid.png");
  }
  await cdp.send("Network.emulateNetworkConditions", { offline: false, latency: 0, downloadThroughput: -1, uploadThroughput: -1 });
  const raceLive = raceSamples.filter((p) => p.preview);
  const rsScale = (raceLive[0] && raceLive[0].bodyScale) || SCALE;
  const rExpRx = 0.5 + STG.position[0] * rsScale;
  const rExpRz = 1.0 + STG.position[2] * rsScale;
  const yawOk = raceLive.every((p) => p.attQuat && Math.abs(p.attQuat[1]) < 0.05 && Math.abs(p.attQuat[3] - 1) < 0.05);
  check("race: attacker yaw stays 0 once the pair plays (re-stage works)", yawOk, JSON.stringify(raceLive.map((p) => p.attQuat)));
  const recvOk = raceLive.every((p) => p.oppPos && Math.abs(p.oppPos[0] - rExpRx) < 0.03 && Math.abs(p.oppPos[1] - rExpRz) < 0.03);
  check("race: receiver lands at _staging (not the practice spot)", recvOk, JSON.stringify(raceLive.map((p) => p.oppPos)) + " expected [" + rExpRx.toFixed(3) + "," + rExpRz.toFixed(3) + "]");
  const recvYawOk = raceLive.every((p) => p.oppYaw !== null && Math.abs(p.oppYaw) < 0.02);
  check("race: receiver yaw stays 0", recvYawOk, JSON.stringify(raceLive.map((p) => p.oppYaw)));
  const lastLive = raceLive[raceLive.length - 1];
  check("race: root travel follows the file (+x, not mirrored)", lastLive && lastLive.attHips && lastLive.attHips[0] > 1.0, "last hips=" + JSON.stringify(lastLive && lastLive.attHips));
  await sleep(3000);
  const raceEnd = await cdp.eval(`({ preview: preview ? preview.moveId : null, attPos: bannonModel ? [+bannonModel.position.x.toFixed(2), +bannonModel.position.z.toFixed(2)] : null, oppPos: oppModel ? [+oppModel.position.x.toFixed(2), +oppModel.position.z.toFixed(2)] : null, oppVisible: oppModel ? oppModel.visible : null })`);
  console.log("  race after end:", JSON.stringify(raceEnd));
  check("race: practice spots restored after clip end", raceEnd.attPos && Math.abs(raceEnd.attPos[0] - 1) < 0.01 && raceEnd.oppPos && Math.abs(raceEnd.oppPos[0] + 1) < 0.01, JSON.stringify(raceEnd));
  } // end if (raceSetupOk)

  const exceptionsTotal = exceptionsBefore + cdp.exceptions.length;
  console.log("== JS exceptions seen: " + exceptionsTotal + " ==");
  cdp.exceptions.slice(0, 5).forEach((e) => console.log("  EXC:", String(e).slice(0, 300)));
  check("zero uncaught JS exceptions", exceptionsTotal === 0, exceptionsTotal + " exceptions");
  console.log("RESULT: " + pass + " PASS, " + fail + " FAIL");
  cdp.close();
  await closeTarget(t.id);
  stopChrome();
  process.exit(fail ? 1 : 0);
})().catch((e) => { console.error("FATAL:", e.message); try { stopChrome(); } catch (_) {} process.exit(1); });
