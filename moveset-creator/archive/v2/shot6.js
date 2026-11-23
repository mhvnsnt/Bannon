#!/usr/bin/env node
/* CDP screenshot driver for the moveset creator (v6 layout verification).
   Usage: node shot5.js  — chrome must already be running with
   --remote-debugging-port=9222. Screenshots land in shots/.
   Supports scroll + click actions (the plain --screenshot flag can't). */
"use strict";
const fs = require("fs");
const path = require("path");
const BASE = "http://127.0.0.1:8931/index.html";
const SHOTS = path.join(__dirname, "shots");
const CHROME = "http://127.0.0.1:9222";

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function newTarget(url) {
  const res = await fetch(CHROME + "/json/new?" + encodeURIComponent(url), { method: "PUT" });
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
    });
  }
  send(method, params) {
    const id = ++this.id;
    return new Promise((res, rej) => {
      this.pending.set(id, { res, rej });
      this.ws.send(JSON.stringify({ id, method, params: params || {} }));
    });
  }
  close() { this.ws.close(); }
}

async function shot(name, hash, actions) {
  const t = await newTarget(BASE + hash);
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Emulation.setDeviceMetricsOverride", {
    width: 390, height: 844, deviceScaleFactor: 1, mobile: true,
  });
  await cdp.send("Page.enable");
  await sleep(9000); // roster + library + wrestler file + three.js + ring GLB
  for (const a of actions || []) {
    if (a.scroll !== undefined) {
      await cdp.send("Runtime.evaluate", { expression: `window.scrollTo(0, ${a.scroll})` });
      await sleep(1200);
    } else if (a.click) {
      await cdp.send("Runtime.evaluate", {
        expression: `(()=>{var el=document.querySelector(${JSON.stringify(a.click)}); if(!el) return 'MISSING'; el.click(); return 'OK';})()`,
        returnByValue: true,
      }).then((r) => { if (r && r.result && r.result.value === "MISSING") console.log("  !! click target missing:", a.click); });
      await sleep(3000); // let the GLB load / view settle
    } else if (a.wait) {
      await sleep(a.wait);
    }
  }
  const shot = await cdp.send("Page.captureScreenshot", { format: "png" });
  fs.writeFileSync(path.join(SHOTS, name), Buffer.from(shot.data, "base64"));
  console.log("wrote", name);
  cdp.close();
  await closeTarget(t.id);
}

(async () => {
  await shot("v6-roster.png", "#v=roster", []);
  await shot("v6-roster-detail.png", "#v=roster", [{ click: '[data-action="roster-pick"][data-id="masahiro-chono"]' }]);
  await shot("v6-chono-moves.png", "#w=masahiro-chono&v=moves", []);
  await shot("v6-chono-moves-scrolled.png", "#w=masahiro-chono&v=moves", [{ scroll: 500 }]);
  await shot("v6-chono-ground.png", "#w=masahiro-chono&v=slots&cat=ground", []);
  await shot("v6-chono-finishers.png", "#w=masahiro-chono&v=finishers", []);
  await shot("v6-chono-signatures.png", "#w=masahiro-chono&v=signatures", []);
  await shot("v6-chono-bannon.png", "#w=masahiro-chono&v=moves", [{ click: '[data-action="show-bannon"]' }, { wait: 60000 }]); // Bannon GLB takes 25-60s to arrive under SwiftShader; the 3s click wait + 60s covers it
  console.log("all shots done");
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
