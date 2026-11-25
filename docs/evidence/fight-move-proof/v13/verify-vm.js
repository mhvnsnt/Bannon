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
  check("v11 served", marker === "app.js?v=11", marker);

  console.log("== 1. non-practice regression: 2k26_2k26_german_suplex_7 ==");
  await cdp.eval(`startPreview("2k26_2k26_german_suplex_7", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "preview started");
  await sleep(1200);
  const np = await cdp.eval(PROBE_EXPR);
  console.log("  probe:", JSON.stringify(np));
  check("non-practice contact (hipsDist<=0.8)", np.hipsDist !== null && np.hipsDist <= 0.8, "hipsDist=" + np.hipsDist);
  check("non-practice grounded", np.attMinY === np.matY && np.oppMinY === np.matY, JSON.stringify({attMinY: np.attMinY, oppMinY: np.oppMinY, matY: np.matY}));
  await cdp.shot("v11-nonpractice.png");
  await cdp.eval("stopPreview()");
  await sleep(500);

  console.log("== 2. practice face-off AFTER a preview (flag-order fix) ==");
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
  await cdp.shot("v11-practice-faceoff.png");

  console.log("== 3. practice preview: 2k26_vader_bomb (6.53s, two performers) ==");
  await cdp.eval(`startPreview("2k26_vader_bomb", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "preview started");
  await sleep(800);
  const p1 = await cdp.eval(PROBE_EXPR);
  console.log("  probe early:", JSON.stringify(p1));
  check("practice preview stages attacker at clip home (0.5,1)", p1.attPos && Math.abs(p1.attPos[0] - 0.5) < 0.01 && Math.abs(p1.attPos[1] - 1) < 0.01, JSON.stringify(p1.attPos));
  check("practice preview stages receiver at clip home (-0.5,-1)", p1.oppPos && Math.abs(p1.oppPos[0] + 0.5) < 0.01 && Math.abs(p1.oppPos[1] + 1) < 0.01, JSON.stringify(p1.oppPos));
  check("receiver yaw = baked theta_r (-1.107)", p1.oppYaw !== null && Math.abs(p1.oppYaw + 1.107) < 0.01, "oppYaw=" + p1.oppYaw);
  await cdp.shot("v11-practice-vader-early.png");
  await sleep(2200);
  const p2 = await cdp.eval(PROBE_EXPR);
  console.log("  probe mid:", JSON.stringify(p2));
  const moved = JSON.stringify(p1.attHips) !== JSON.stringify(p2.attHips) || JSON.stringify(p1.attArmQ) !== JSON.stringify(p2.attArmQ);
  check("attacker pose advances over time", moved, JSON.stringify({hips1: p1.attHips, hips2: p2.attHips}));
  const oppMoved = JSON.stringify(p1.oppHips) !== JSON.stringify(p2.oppHips);
  check("receiver pose advances over time", oppMoved, JSON.stringify({hips1: p1.oppHips, hips2: p2.oppHips}));
  check("mid-clip grounded", p2.attMinY === p2.matY && p2.oppMinY === p2.matY, JSON.stringify({attMinY: p2.attMinY, oppMinY: p2.oppMinY, matY: p2.matY}));
  await cdp.shot("v11-practice-vader-mid.png");
  await sleep(2200);
  const p3 = await cdp.eval(PROBE_EXPR);
  console.log("  probe late:", JSON.stringify(p3));
  await cdp.shot("v11-practice-vader-late.png");
  await cdp.eval("stopPreview()");
  await sleep(500);
  const rs = await cdp.eval(PROBE_EXPR);
  console.log("  after stop:", JSON.stringify(rs));
  check("stop restores attacker to practice spot (1,0)", rs.attPos && Math.abs(rs.attPos[0] - 1) < 0.01 && Math.abs(rs.attPos[1]) < 0.01, JSON.stringify(rs.attPos));
  check("stop restores opponent to practice spot (-1,0)", rs.oppPos && Math.abs(rs.oppPos[0] + 1) < 0.01 && Math.abs(rs.oppPos[1]) < 0.01, JSON.stringify(rs.oppPos));
  check("opponent stays visible after stop (practice)", rs.oppVisible === true, "oppVisible=" + rs.oppVisible);

  console.log("== 4. colon-form clip (lane-B contract form) plays ==");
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
  await cdp.shot("v11-colon-form.png");
  await cdp.eval("stopPreview()");
  await sleep(500);

  console.log("== 5. UI tap: first 2k26 trial row ==");
  const tapped = await cdp.eval(`(() => {
    var rows = document.querySelectorAll('[data-action="practice-try"]');
    for (var i = 0; i < rows.length; i++) {
      if ((rows[i].dataset.id || "").indexOf("2k26_") === 0) { rows[i].click(); return rows[i].dataset.id; }
    }
    return null;
  })()`);
  console.log("  tapped row:", tapped);
  await sleep(2000);
  const tp = await cdp.eval(PROBE_EXPR);
  console.log("  after tap:", JSON.stringify({preview: tp.preview, chip: tp.chip, attArmQ: tp.attArmQ}));
  check("tap on 2k26 trial row starts its preview", tp.preview === tapped, "preview=" + tp.preview);
  await cdp.shot("v11-practice-tap-2k26.png");
  await cdp.eval("stopPreview()");

  console.log("== 6. phone-size pass (390x844) ==");
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 390, height: 844, deviceScaleFactor: 2, mobile: true });
  await sleep(2000);
  await cdp.eval(`startPreview("2k26_vader_bomb", {quiet:true})`);
  await waitFor(cdp, "typeof preview !== 'undefined' && !!preview", 60000, "preview started");
  await sleep(2500);
  const ph = await cdp.eval(PROBE_EXPR);
  console.log("  phone probe:", JSON.stringify({preview: ph.preview, attPos: ph.attPos, oppPos: ph.oppPos, attHips: ph.attHips, oppHips: ph.oppHips}));
  await cdp.shot("v11-phone-practice-vader.png");
  await cdp.eval("stopPreview()");

  console.log("== JS exceptions seen: " + cdp.exceptions.length + " ==");
  cdp.exceptions.slice(0, 5).forEach((e) => console.log("  EXC:", String(e).slice(0, 300)));
  console.log("RESULT: " + pass + " PASS, " + fail + " FAIL");
  cdp.close();
  await closeTarget(t.id);
  stopChrome();
  process.exit(fail ? 1 : 0);
})().catch((e) => { console.error("FATAL:", e.message); try { stopChrome(); } catch (_) {} process.exit(1); });
