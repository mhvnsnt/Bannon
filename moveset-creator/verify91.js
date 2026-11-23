#!/usr/bin/env node
/* v9.1 verification: practice facing, finisher RT+A, tap/double-tap behavior.
   Chrome must be running with --remote-debugging-port=9223;
   server on 8934 serving moveset-creator-v91/app/.
   Screenshots land in shots/ as v91-*.png. Exits non-zero on any FAIL. */
"use strict";
const fs = require("fs");
const path = require("path");
const BASE = "http://127.0.0.1:8934/index.html";
const SHOTS = path.join(__dirname, "shots");
const CHROME = "http://127.0.0.1:9223";

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
let FAILS = 0;
function check(label, ok, detail) {
  console.log((ok ? "  PASS: " : "  FAIL: ") + label + (detail !== undefined ? " — " + detail : ""));
  if (!ok) FAILS++;
}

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

async function waitFor(cdp, expr, timeoutMs, label) {
  const t0 = Date.now();
  while (Date.now() - t0 < timeoutMs) {
    try {
      if (await cdp.eval(expr)) { console.log("  ok:", label, Math.round((Date.now() - t0) / 1000) + "s"); return true; }
    } catch (e) {}
    await sleep(2000);
  }
  console.log("  TIMEOUT:", label);
  return false;
}

async function openTab(hash) {
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 390, height: 844, deviceScaleFactor: 1, mobile: true });
  await cdp.send("Page.enable");
  await cdp.send("Network.enable");
  await cdp.send("Network.setCacheDisabled", { cacheDisabled: true });
  await cdp.send("Page.navigate", { url: BASE + hash });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load");
  await sleep(6000);
  return { t, cdp };
}
async function waitArena(cdp) {
  await waitFor(cdp, "!!window.threeReady", 60000, "threeReady");
  await waitFor(cdp, "!!window.bannonModel", 120000, "bannonModel");
  await waitFor(cdp, "!!window.arena2k", 120000, "arena2k");
  await waitFor(cdp, "!!(window.ringGroup && window.ringGroup.children.length)", 120000, "ring2k26");
  await sleep(2000);
}
async function shot(cdp, name) {
  const t0 = Date.now();
  const s = await cdp.send("Page.captureScreenshot", { format: "png" });
  console.log("  capture took", Math.round((Date.now() - t0) / 1000) + "s");
  fs.mkdirSync(SHOTS, { recursive: true });
  fs.writeFileSync(path.join(SHOTS, name), Buffer.from(s.data, "base64"));
  console.log("wrote", name);
}
async function click(cdp, sel) {
  return cdp.eval(`(()=>{var el=document.querySelector(${JSON.stringify(sel)}); if(!el) return 'MISSING'; el.click(); return 'OK';})()`);
}
async function dblClick(cdp, sel) {
  const r1 = await click(cdp, sel);
  await sleep(120);
  const r2 = await click(cdp, sel);
  return r1 + "/" + r2;
}
const browserOpen = `!document.querySelector('#browser').classList.contains('hidden')`;
const chipText = `(()=>{var c=document.querySelector('#pv-chip'); return c && !c.classList.contains('hidden') ? c.textContent : '';})()`;
const toastText = `(()=>{var t=document.querySelector('#toast'); return t && !t.classList.contains('hidden') ? t.textContent : '';})()`;

async function testPractice() {
  console.log("\n== TEST 1: practice facing ==");
  const { t, cdp } = await openTab("#w=masahiro-chono&v=practice-opts");
  await waitArena(cdp);
  console.log("  click practice-start:", await click(cdp, '[data-action="practice-start"]'));
  await sleep(10000);
  await waitFor(cdp, "!!(window.oppModel && window.oppModel.visible)", 60000, "oppModel visible");
  await sleep(1000);
  const facing = JSON.parse(await cdp.eval(`(()=>{
    const fwd = (m) => { const v = new THREE.Vector3(1,0,0).applyQuaternion(m.quaternion); return [+v.x.toFixed(2), +v.y.toFixed(2), +v.z.toFixed(2)]; };
    return JSON.stringify({ bannon: fwd(bannonModel), bPos: [+bannonModel.position.x.toFixed(2), +bannonModel.position.z.toFixed(2)],
      opp: oppModel ? fwd(oppModel) : null, oPos: oppModel ? [+oppModel.position.x.toFixed(2), +oppModel.position.z.toFixed(2)] : null,
      oppVisible: oppModel ? oppModel.visible : null });
  })()`));
  console.log("  facing:", JSON.stringify(facing));
  check("bannon (right, x=+1) faces left (-X)", facing.bannon && Math.abs(facing.bannon[0] + 1) < 0.05 && Math.abs(facing.bannon[2]) < 0.05, "fwd=" + JSON.stringify(facing.bannon));
  check("opponent (left, x=-1) faces right (+X)", facing.opp && Math.abs(facing.opp[0] - 1) < 0.05 && Math.abs(facing.opp[2]) < 0.05, "fwd=" + JSON.stringify(facing.opp));
  check("opponent visible", facing.oppVisible === true);
  await shot(cdp, "v91-practice.png");
  // Practice double-tap: single tap is quiet (no toast), double-tap TRIES (toast shows).
  const rowSel = '.k2-row[data-action="practice-try"]';
  console.log("  single-tap trial row:", await click(cdp, rowSel));
  await sleep(1200);
  check("single tap on trial row: no toast (quiet auto-play)", (await cdp.eval(toastText)) === "", "toast=" + JSON.stringify(await cdp.eval(toastText)));
  console.log("  double-tap trial row:", await dblClick(cdp, rowSel));
  await sleep(800);
  const tt = await cdp.eval(toastText);
  check("double-tap on trial row: TRY toast shows", tt.indexOf("No preview clip yet") !== -1, "toast=" + JSON.stringify(tt));
  cdp.close();
  await closeTarget(t.id);
}

async function testFinishers() {
  console.log("\n== TEST 2: finisher RT+A ==");
  const { t, cdp } = await openTab("#w=masahiro-chono&v=finishers");
  await waitArena(cdp);
  const btns = JSON.parse(await cdp.eval(`JSON.stringify([...document.querySelectorAll('.fin-card .sc-btn')].map(e => e.textContent.trim()))`));
  console.log("  finisher buttons:", JSON.stringify(btns));
  check("9 finisher cards", btns.length === 9, "got " + btns.length);
  check("all finisher buttons read RT + A", btns.length === 9 && btns.every((b) => b === "RT + A"), JSON.stringify(btns));
  await shot(cdp, "v91-finishers.png");
  // Fin double-tap opens the browser for the card.
  console.log("  double-tap first fin card:", await dblClick(cdp, '.fin-card[data-action="fin-slot"]'));
  await sleep(1200);
  check("double-tap fin card opens browser", (await cdp.eval(browserOpen)) === true);
  cdp.close();
  await closeTarget(t.id);
}

async function testDoubleTap() {
  console.log("\n== TEST 3: tap = play, double-tap = select (slots + browser) ==");
  const { t, cdp } = await openTab("#w=masahiro-chono&v=slots&cat=ground");
  await waitArena(cdp);
  // Clean edits so the assign check is unambiguous (shared chrome profile).
  await cdp.eval(`localStorage.clear()`);
  await cdp.send("Page.navigate", { url: BASE + "#w=masahiro-chono&v=slots&cat=ground" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "reload");
  await sleep(6000);
  await waitArena(cdp);
  const cardSel = '.slot-card[data-action="slot"]';
  const slotInfo = JSON.parse(await cdp.eval(`(()=>{var el=document.querySelector(${JSON.stringify(cardSel)}); var s=el ? el.dataset.slot : null; return JSON.stringify({ slot: s, move: s ? getWrestler('masahiro-chono').slots[String(s)] : null });})()`));
  console.log("  first slot card:", JSON.stringify(slotInfo));
  // Single tap: plays (pending chip), browser stays closed.
  console.log("  single-tap slot card:", await click(cdp, cardSel));
  await sleep(1500);
  check("single tap: browser stays closed", (await cdp.eval(browserOpen)) === false);
  const chip = await cdp.eval(chipText);
  check("single tap: pending chip shows (played)", chip.indexOf("NO PREVIEW CLIP YET") !== -1, "chip=" + JSON.stringify(chip));
  // Double-tap: opens the browser for the card.
  console.log("  double-tap slot card:", await dblClick(cdp, cardSel));
  await sleep(1500);
  check("double-tap slot card opens browser", (await cdp.eval(browserOpen)) === true);
  // Pick a browser row that is NOT the slot's current move.
  const rows = JSON.parse(await cdp.eval(`JSON.stringify([...document.querySelectorAll('.br-row[data-action="br-pick"]')].slice(0, 12).map(e => e.dataset.id))`));
  console.log("  browser rows:", JSON.stringify(rows));
  const target = rows.find((id) => id !== "__none__" && id !== slotInfo.move);
  const target2 = rows.find((id) => id !== "__none__" && id !== slotInfo.move && id !== target);
  check("found two assignable rows", !!target && !!target2, target + " / " + target2);
  if (!target || !target2) { cdp.close(); await closeTarget(t.id); return; }
  // Single tap on a row: selects + plays, browser stays open.
  const rowSel1 = `.br-row[data-id="${target}"]`;
  console.log("  single-tap browser row:", await click(cdp, rowSel1));
  await sleep(1200);
  check("single tap row: browser stays open", (await cdp.eval(browserOpen)) === true);
  const selRow = await cdp.eval(`(()=>{var el=document.querySelector('.br-row.sel'); return el ? el.dataset.id : null;})()`);
  check("single tap row: row selected", selRow === target, "sel=" + selRow);
  // Double-tap a DIFFERENT row: assigns into the slot + browser closes.
  const rowSel2 = `.br-row[data-id="${target2}"]`;
  console.log("  double-tap browser row:", await dblClick(cdp, rowSel2));
  await sleep(1500);
  check("double-tap row: browser closed (assigned)", (await cdp.eval(browserOpen)) === false);
  const after = await cdp.eval(`getWrestler('masahiro-chono').slots[${JSON.stringify(String(slotInfo.slot))}]`);
  check("double-tap row: slot now holds the double-tapped move", after === target2, "slot=" + after + " want=" + target2);
  const tt = await cdp.eval(toastText);
  check("double-tap row: Saved toast shows", tt.indexOf("Saved") === 0, "toast=" + JSON.stringify(tt));
  cdp.close();
  await closeTarget(t.id);
}

(async () => {
  try {
    await testPractice();
    await testFinishers();
    await testDoubleTap();
  } catch (e) {
    console.log("ERROR:", e && e.stack || e);
    FAILS++;
  }
  console.log("\n" + (FAILS ? FAILS + " CHECK(S) FAILED" : "ALL CHECKS PASSED"));
  process.exit(FAILS ? 1 : 0);
})();
