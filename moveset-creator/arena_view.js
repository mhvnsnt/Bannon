#!/usr/bin/env node
/* Arena state check: loads the moves page, waits for the real 2K19
   arena + a long texture settle, then screenshots (1) the normal
   framing and (2) a high wide view so we can see what the arena
   actually looks like textured, and where the LED screens are. */
"use strict";
const BASE = "http://127.0.0.1:8931/index.html#w=masahiro-chono&v=moves";
const CHROME = "http://127.0.0.1:9222";
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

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
  async eval(expr) {
    const r = await this.send("Runtime.evaluate", { expression: expr, returnByValue: true });
    return r && r.result ? r.result.value : undefined;
  }
  close() { this.ws.close(); }
}

(async () => {
  const res = await fetch(CHROME + "/json/new?" + encodeURIComponent(BASE), { method: "PUT" });
  const t = await res.json();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 390, height: 844, deviceScaleFactor: 1, mobile: true });
  await cdp.send("Page.enable");
  const waitFor = async (expr, label, secs) => {
    const t0 = Date.now();
    while ((Date.now() - t0) / 1000 < secs) {
      if (await cdp.eval(expr)) { console.log("  ok:", label, Math.round((Date.now() - t0) / 1000) + "s"); return true; }
      await sleep(2000);
    }
    console.log("  TIMEOUT:", label);
    return false;
  };
  await waitFor("!!window.threeReady", "threeReady", 60);
  await waitFor("!!window.bannonModel", "bannonModel", 120);
  await waitFor("!!window.arena2k", "arena2k", 120);
  console.log("  settling 20s for textures…");
  await sleep(20000);
  const shot = async (name) => {
    const s = await cdp.send("Page.captureScreenshot", { format: "png" });
    require("fs").writeFileSync("shots/" + name, Buffer.from(s.data, "base64"));
    console.log("wrote", name);
  };
  await shot("v7-arena-settled.png");
  // high wide view: override the camera home, then reset
  await cdp.eval("CAM_HOME.az=0; CAM_HOME.el=0.55; CAM_HOME.r=30; CAM_HOME.lookX=0; CAM_HOME.lookY=6; CAM_MODEL.az=0; CAM_MODEL.el=0.55; CAM_MODEL.r=30; CAM_MODEL.lookX=0; CAM_MODEL.lookY=6; resetCamera();");
  await sleep(2000);
  await shot("v7-arena-wide.png");
  cdp.close();
  await fetch(CHROME + "/json/close/" + t.id).catch(() => {});
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
