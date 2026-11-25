#!/usr/bin/env node
/* One-off scene diagnostic: what are the camera, Bannon, ring and arena
   actually doing in the live page? Prints world positions + bounding
   boxes + the screen projection of Bannon's head. */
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
  await cdp.send("Network.enable");
  await cdp.send("Network.setCacheDisabled", { cacheDisabled: true });
  // wait for the 3D to settle
  for (let i = 0; i < 60; i++) {
    const ok = await cdp.eval("!!(window.bannonModel && window.arena2k)");
    if (ok) break;
    await sleep(2000);
  }
  await sleep(3000);
  const info = await cdp.eval(`(()=>{ 
    const out = {};
    out.camPos = camera.position.toArray().map(n=>+n.toFixed(2));
    out.camFov = camera.fov; out.camAspect = +camera.aspect.toFixed(3); out.camFar = camera.far;
    out.azimuth = +azimuth.toFixed(3); out.elevation = +elevation.toFixed(3);
    out.camHome = camHome();
    out.ringMode = ringMode;
    if (bannonModel) {
      const b = new THREE.Box3().setFromObject(bannonModel);
      out.bannonPos = bannonModel.position.toArray().map(n=>+n.toFixed(2));
      out.bannonScale = bannonModel.scale.toArray().map(n=>+n.toFixed(3));
      out.bannonBoxMin = b.min.toArray().map(n=>+n.toFixed(2));
      out.bannonBoxMax = b.max.toArray().map(n=>+n.toFixed(2));
      const head = new THREE.Vector3((b.min.x+b.max.x)/2, b.max.y, (b.min.z+b.max.z)/2);
      const ndc = head.clone().project(camera);
      out.bannonHeadNDC = [ +ndc.x.toFixed(3), +ndc.y.toFixed(3) ];
      out.bannonHeadScreenPct = [ +((ndc.x+1)/2*100).toFixed(1), +((1-ndc.y)/2*100).toFixed(1) ];
      const feet = new THREE.Vector3((b.min.x+b.max.x)/2, b.min.y, (b.min.z+b.max.z)/2);
      const ndcF = feet.clone().project(camera);
      out.bannonFeetScreenPct = [ +((ndcF.x+1)/2*100).toFixed(1), +((1-ndcF.y)/2*100).toFixed(1) ];
    } else out.bannonModel = null;
    if (ringGroup && ringGroup.children.length) {
      const rb = new THREE.Box3().setFromObject(ringGroup);
      out.ringBoxMin = rb.min.toArray().map(n=>+n.toFixed(2));
      out.ringBoxMax = rb.max.toArray().map(n=>+n.toFixed(2));
    }
    if (arena2k) {
      const ab = new THREE.Box3().setFromObject(arena2k);
      out.arena2kBoxMin = ab.min.toArray().map(n=>+n.toFixed(1));
      out.arena2kBoxMax = ab.max.toArray().map(n=>+n.toFixed(1));
      out.arena2kVisible = arena2k.visible;
      out.arena2kChildren = arena2k.children.length;
    } else out.arena2k = null;
    out.procArenaVisible = procArena ? procArena.visible : null;
    out.fog = scene.fog ? { near: scene.fog.near, far: scene.fog.far } : null;
    out.elSize = [document.getElementById('ring').clientWidth, document.getElementById('ring').clientHeight];
    return out;
  })()`);
  console.log(JSON.stringify(info, null, 1));
  cdp.close();
  await fetch(CHROME + "/json/close/" + t.id).catch(() => {});
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
