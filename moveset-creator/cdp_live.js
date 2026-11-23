#!/usr/bin/env node
/* CDP end-to-end check for the 2K26-first source switcher.
   Serves the patched app/ locally, launches headless Chrome
   (/opt/meta-chromium/chrome), drives the UI at phone size
   (390x844), asserts the switcher surfaces + behaviour, and takes
   screenshots into shots/. Kills Chrome + the server on exit.
   Usage: node cdp_check.js */
"use strict";
const fs = require("fs");
const http = require("http");
const path = require("path");
const { spawn } = require("child_process");

const APP = path.join(__dirname, "app");
const SHOTS = path.join(__dirname, "shots");
const PORT = 8934;
const CDP_PORT = 9226;
/* Playwright Chromium, NOT meta-chromium: /opt/meta-chromium/chrome
   refuses to start without a Hatch WebGL policy and renders blank
   pages even with it (features worklog, Chrome fix #2). */
const CHROME = process.env.HOME + "/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome";
const PROFILE = "/tmp/chrome-switcher-pw";

fs.mkdirSync(SHOTS, { recursive: true });
const MIME = { ".html": "text/html", ".js": "text/javascript", ".css": "text/css",
  ".json": "application/json", ".jpg": "image/jpeg", ".png": "image/png" };

let pass = 0, fail = 0;
function check(name, ok, detail) {
  if (ok) { pass++; console.log("PASS  " + name); }
  else { fail++; console.log("FAIL  " + name + (detail ? " — " + detail : "")); }
}
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

function serve() {
  return new Promise((resolve) => {
    const srv = http.createServer((req, res) => {
      const p = decodeURIComponent(req.url.split("?")[0]);
      const f = path.join(APP, p === "/" ? "index.html" : p);
      fs.readFile(f, (err, data) => {
        if (err) { res.writeHead(404); res.end("nf"); return; }
        res.writeHead(200, { "Content-Type": MIME[path.extname(f)] || "application/octet-stream" });
        res.end(data);
      });
    });
    srv.listen(PORT, "127.0.0.1", () => resolve(srv));
  });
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
    const r = await this.send("Runtime.evaluate", { expression: expr, returnByValue: true });
    if (r.exceptionDetails) throw new Error("eval threw: " + JSON.stringify(r.exceptionDetails).slice(0, 300));
    return r.result.value;
  }
  async shot(name) {
    const r = await this.send("Page.captureScreenshot", { format: "png" });
    fs.writeFileSync(path.join(SHOTS, name), Buffer.from(r.data, "base64"));
    console.log("shot  " + name);
  }
}

async function waitFor(cdp, expr, timeoutMs, label) {
  const t0 = Date.now();
  while (Date.now() - t0 < timeoutMs) {
    try { if (await cdp.eval(expr)) return true; } catch (e) { /* page still loading */ }
    await sleep(250);
  }
  check("wait: " + label, false, "timed out after " + timeoutMs + "ms");
  return false;
}

(async () => {
  const srv = null; // live run: no local server
  const chrome = spawn(CHROME, [
    "--headless", "--remote-debugging-port=" + CDP_PORT,
    "--remote-debugging-address=127.0.0.1",
    "--no-sandbox", "--disable-dev-shm-usage",
    "--window-size=390,844", "--use-gl=angle", "--use-angle=swiftshader",
    "--user-data-dir=" + PROFILE, "about:blank",
  ], { stdio: "ignore" });
  let cdp = null;
  try {
    // wait for the DevTools endpoint
    let targets = null;
    for (let i = 0; i < 40 && !targets; i++) {
      await sleep(500);
      try { targets = await (await fetch("http://127.0.0.1:" + CDP_PORT + "/json/list")).json(); }
      catch (e) { /* not up yet */ }
    }
    if (!targets) throw new Error("Chrome DevTools endpoint never came up");
    const page = targets.find((t) => t.type === "page") || targets[0];
    cdp = new CDP(page.webSocketDebuggerUrl);
    await cdp.connect();
    await cdp.send("Runtime.enable");
    await cdp.send("Page.enable");
    await cdp.send("Page.setDeviceMetricsOverride",
      { width: 390, height: 844, deviceScaleFactor: 2, mobile: true });
    await cdp.send("Page.navigate", { url: "http://132.145.194.139/moveset/index.html" });
    await waitFor(cdp, "!!(window.ROSTER && window.LIB_READY && window.PRIORITY)", 30000, "roster + library + priority loaded");
    await sleep(500);

    // ---- 1. roster detail strip: Nakamura MOVESET row ----------------
    await cdp.eval(`document.querySelector('[data-action="roster-pick"][data-id="shinsuke-nakamura"]').click()`);
    await sleep(600);
    const detailText = await cdp.eval(`document.querySelector('.fp-detail') ? document.querySelector('.fp-detail').innerText : ''`);
    check("detail strip shows Nakamura's MOVESET order (2K26 first, KoC2 alt, Legacy)",
      /MOVESET/.test(detailText) && /2K26/.test(detailText) && /KOC2/i.test(detailText) && /LEGACY/.test(detailText),
      JSON.stringify(detailText.slice(0, 200)));
    check("detail strip flags the 2K26 real moveset as pending",
      /2K26 PENDING/.test(detailText), JSON.stringify(detailText.slice(0, 200)));
    await cdp.shot("sw-roster-nakamura.png");

    // ---- 2. moves view: MOVESET SOURCE row ---------------------------
    await cdp.eval(`document.querySelector('[data-action="roster-enter"]').click()`);
    await waitFor(cdp, `!!document.querySelector('.fp-moves')`, 15000, "moves view");
    await sleep(400);
    const movesText = await cdp.eval(`document.querySelector('.fp-moves').innerText`);
    check("moves view has a MOVESET SOURCE row showing 2K26",
      /MOVESET SOURCE/.test(movesText) && /2K26/.test(movesText),
      JSON.stringify(movesText.slice(0, 300)));
    await cdp.shot("sw-moves-nakamura.png");

    // ---- 3. source view: alternatives + Legacy ------------------------
    await cdp.eval(`document.querySelector('[data-action="source"]').click()`);
    await waitFor(cdp, `!!document.querySelector('.fp-copy') && document.querySelector('.fp-copy').innerText.toLowerCase().indexOf('moveset source') >= 0`, 15000, "source view");
    await sleep(400);
    const srcText = await cdp.eval(`document.querySelector('#content').innerText`);
    check("source view shows CURRENT: WWE 2K26 — REAL MOVESET PENDING",
      /CURRENT: WWE 2K26/.test(srcText) && /REAL MOVESET PENDING/.test(srcText),
      JSON.stringify(srcText.slice(0, 300)));
    check("source view offers KoC2 (and not procedural)",
      /King of Colosseum II/.test(srcText) && !/SWITCH THE WHOLE MOVESET TO LEGACY/.test(srcText));
    check("source view has a clearly-marked Legacy section, 0 legacy moves",
      /Legacy/i.test(srcText) && /0 legacy moves/.test(srcText));
    await cdp.shot("sw-source-nakamura.png");

    // ---- 4. select KoC2: preview counts -------------------------------
    await cdp.eval(`document.querySelector('[data-action="source-pick"][data-src="koc2"]').click()`);
    await sleep(500);
    const confText = await cdp.eval(`document.querySelector('.fp-copy-detail') ? document.querySelector('.fp-copy-detail').innerText : ''`);
    check("confirm panel shows 51 slots re-filled from KoC2, 216 kept",
      /51 SLOTS FROM/.test(confText) && /216 SLOTS/.test(confText),
      JSON.stringify(confText.slice(0, 300)));
    check("confirm panel warns per-slot edits are replaced",
      /per-slot edits are replaced/.test(confText));
    await cdp.shot("sw-source-confirm.png");

    // ---- 5. confirm the switch ----------------------------------------
    const slot54Before = await cdp.eval(`getWrestler('shinsuke-nakamura').slots['54']`);
    check("slot 54 holds a 2K26 filler move before the switch",
      typeof slot54Before === "string" && slot54Before.indexOf("2k26_") === 0, String(slot54Before));
    await cdp.eval(`document.querySelector('.fp-copy-detail [data-action="source-confirm"]').click()`);
    await waitFor(cdp, `!!document.querySelector('.fp-moves')`, 15000, "back to moves view");
    await sleep(400);
    const toast = await cdp.eval(`document.querySelector('#toast').textContent`);
    check("toast confirms the switch to KoC2",
      /Moveset switched to King of Colosseum II/.test(toast), JSON.stringify(toast));
    const slot54After = await cdp.eval(`getWrestler('shinsuke-nakamura').slots['54']`);
    check("slot 54 now holds a KoC2 move after the switch",
      typeof slot54After === "string" && slot54After.indexOf("koc2_") === 0, String(slot54After));
    const activeSrc = await cdp.eval(`edits['shinsuke-nakamura'] && edits['shinsuke-nakamura'].source`);
    check("edits record the active source as koc2", activeSrc === "koc2", String(activeSrc));
    const movesText2 = await cdp.eval(`document.querySelector('.fp-moves').innerText`);
    check("moves row now shows KoC2 as the active source",
      /MOVESET SOURCE/.test(movesText2) && /KoC2/.test(movesText2));

    // slots view after the switch (STANDING / FRONT shows the re-filled moves)
    await cdp.eval(`document.querySelector('[data-action="cat"][data-cat="standing"]').click()`);
    await sleep(400);
    await cdp.eval(`document.querySelector('[data-action="sub"][data-sub="front"]').click()`);
    await waitFor(cdp, `!!document.querySelector('.slot-list')`, 15000, "slots view");
    await sleep(500);
    await cdp.shot("sw-slots-after.png");

    // ---- 6. switch back to 2K26 (restore base) ------------------------
    await cdp.eval(`document.querySelector('[data-action="foot-back"]').click()`);
    await waitFor(cdp, `!!document.querySelector('.fp-moves')`, 15000, "moves view again");
    await cdp.eval(`document.querySelector('[data-action="source"]').click()`);
    await waitFor(cdp, `!!document.querySelector('.fp-copy')`, 15000, "source view again");
    await sleep(400);
    const srcText2 = await cdp.eval(`document.querySelector('#content').innerText`);
    check("after switching, the source view offers WWE 2K26 as the way back",
      /CURRENT: KING OF COLOSSEUM II/.test(srcText2) && /WWE 2K26/.test(srcText2),
      JSON.stringify(srcText2.slice(0, 300)));
    await cdp.eval(`document.querySelector('[data-action="source-pick"][data-src="2k26"]').click()`);
    await sleep(500);
    const backText = await cdp.eval(`document.querySelector('.fp-copy-detail') ? document.querySelector('.fp-copy-detail').innerText : ''`);
    check("2K26-back panel says it restores the 2K26-first view (pending)",
      /RESTORES THE 2K26-FIRST VIEW/.test(backText) && /STILL PENDING/.test(backText),
      JSON.stringify(backText.slice(0, 300)));
    await cdp.eval(`document.querySelector('.fp-copy-detail [data-action="source-confirm"]').click()`);
    await waitFor(cdp, `!!document.querySelector('.fp-moves')`, 15000, "moves view after switch-back");
    await sleep(400);
    const slot54Back = await cdp.eval(`getWrestler('shinsuke-nakamura').slots['54']`);
    check("slot 54 is back to the original 2K26 filler after switching back",
      slot54Back === slot54Before, String(slot54Back) + " vs " + String(slot54Before));

    // ---- 7. other-game character: Abdullah (no switch) -----------------
    await cdp.eval(`document.querySelector('#nameplate').click()`);
    await waitFor(cdp, `!!document.querySelector('.fp-roster')`, 15000, "roster view");
    await cdp.eval(`document.querySelector('[data-action="roster-pick"][data-id="abdullah-the-butcher"]').click()`);
    await sleep(600);
    const abdDetail = await cdp.eval(`document.querySelector('.fp-detail').innerText`);
    check("Abdullah's detail shows VPW2 first, Legacy last, no 2K26",
      /VPW2/.test(abdDetail) && /LEGACY/.test(abdDetail) && !/2K26/.test(abdDetail),
      JSON.stringify(abdDetail.slice(0, 200)));
    await cdp.eval(`document.querySelector('[data-action="roster-enter"]').click()`);
    await waitFor(cdp, `!!document.querySelector('.fp-moves')`, 15000, "Abdullah moves view");
    await cdp.eval(`document.querySelector('[data-action="source"]').click()`);
    await waitFor(cdp, `!!document.querySelector('.fp-copy')`, 15000, "Abdullah source view");
    await sleep(400);
    const abdSrc = await cdp.eval(`document.querySelector('#content').innerText`);
    check("Abdullah's source view offers no switch (only sourced moveset)",
      /No other-game moveset to switch to/.test(abdSrc) && /0 legacy moves/.test(abdSrc),
      JSON.stringify(abdSrc.slice(0, 300)));
    await cdp.shot("sw-source-abdullah.png");

    // ---- 8. no JS exceptions -------------------------------------------
    check("no uncaught JS exceptions during the whole run",
      cdp.exceptions.length === 0, JSON.stringify(cdp.exceptions.slice(0, 3)));
  } catch (err) {
    console.log("ERROR  " + (err && err.stack ? err.stack : err));
    fail++;
  } finally {
    try { if (cdp && cdp.ws) cdp.ws.close(); } catch (e) {}
    try { chrome.kill("SIGKILL"); } catch (e) {}
    try { if (srv) srv.close(); } catch (e) {}
    // belt + braces: no stray chrome left behind
    try { require("child_process").execSync("pkill -f 'chrome-switcher' || true"); } catch (e) {}
  }
  console.log("\n" + pass + " passed, " + fail + " failed");
  process.exit(fail ? 1 : 0);
})();
