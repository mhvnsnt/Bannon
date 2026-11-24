#!/usr/bin/env node
/* Diagnose why the proxied Chrome (CDP 9225) can't load the live site.
   Navigates to a URL, reports Page.navigate's errorText, location,
   title, DOM length, and any Network loadingFailed events.
   Usage: node diag-live.js <url> */
"use strict";
const CHROME = "http://127.0.0.1:" + (process.env.CDP_PORT || "9225");
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
async function newTarget() {
  const res = await fetch(CHROME + "/json/new", { method: "PUT" });
  return res.json();
}
class CDP {
  constructor(wsUrl) { this.wsUrl = wsUrl; this.id = 0; this.pending = new Map(); this.events = []; }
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
        } else if (m.method) { this.events.push(m); }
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
  const url = process.argv[2] || "http://132.145.194.139/moveset/index.html";
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Page.enable");
  await cdp.send("Network.enable");
  const nav = await cdp.send("Page.navigate", { url });
  console.log("navigate result:", JSON.stringify(nav));
  await sleep(8000);
  console.log("location:", await cdp.eval("location.href"));
  console.log("title:", JSON.stringify(await cdp.eval("document.title")));
  console.log("readyState:", await cdp.eval("document.readyState"));
  console.log("dom length:", await cdp.eval("document.documentElement.outerHTML.length"));
  console.log("dom head:", JSON.stringify((await cdp.eval("document.documentElement.outerHTML")) || "").slice(0, 300));
  const fails = cdp.events.filter((e) => e.method === "Network.loadingFailed");
  console.log("loadingFailed events:", fails.length);
  for (const f of fails.slice(0, 10)) console.log("  FAIL:", JSON.stringify(f.params));
  const resps = cdp.events.filter((e) => e.method === "Network.responseReceived");
  console.log("responses:", resps.length);
  for (const r of resps.slice(0, 10)) console.log("  RESP:", r.params.response.status, r.params.response.url.slice(0, 120));
  cdp.close();
  process.exit(0);
})().catch((e) => { console.error("DIAG ERROR:", e.message); process.exit(1); });
