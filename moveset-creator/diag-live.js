#!/usr/bin/env node
/* Diagnose why the live page doesn't init in headless Chrome. */
"use strict";
const CHROME = "http://127.0.0.1:9223";
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
async function newTarget() {
  const res = await fetch(CHROME + "/json/new", { method: "PUT" });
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
        if (m.method === "Log.entryAdded") console.log("  CONSOLE:", m.params.entry.text);
        if (m.method === "Network.loadingFailed") console.log("  NETFAIL:", m.params.errorText, m.params.type);
        if (m.method === "Network.responseReceived" && m.params.response.status >= 400)
          console.log("  HTTP", m.params.response.status, m.params.response.url);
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
    return r && r.result ? r.result.value : undefined;
  }
  close() { this.ws.close(); }
}
(async () => {
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Page.enable");
  await cdp.send("Network.enable");
  await cdp.send("Log.enable");
  await cdp.send("Network.setCacheDisabled", { cacheDisabled: true });
  await cdp.send("Page.navigate", { url: "http://132.145.194.139/moveset/index.html#w=masahiro-chono&v=finishers" });
  await sleep(15000);
  console.log("url:", await cdp.eval(`location.href`));
  console.log("title:", await cdp.eval(`document.title`));
  console.log("body chars:", await cdp.eval(`document.body ? document.body.innerHTML.length : 'NO BODY'`));
  console.log("body start:", await cdp.eval(`document.body ? document.body.innerHTML.slice(0, 300) : ''`));
  console.log("scripts:", await cdp.eval(`JSON.stringify([...document.querySelectorAll('script')].map(s => s.src || '(inline)'))`));
  console.log("faceTarget:", await cdp.eval(`typeof faceTarget`));
  console.log("resource timing:", await cdp.eval(`JSON.stringify(performance.getEntriesByType('resource').map(r => r.name.split('/').pop() + ':' + (r.responseEnd > 0 ? 'ok' : 'FAIL')))`));
  cdp.close();
  await closeTarget(t.id);
  process.exit(0);
})().catch((e) => { console.log("ERROR:", e && e.stack || e); process.exit(1); });
