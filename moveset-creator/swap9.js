#!/usr/bin/env node
/* End-to-end verification for the v9 features pass (swap move, AI save,
   copy-from-superstar, persistence). Drives the real UI through CDP —
   clicks, not just function calls — and checks the data underneath.
   Usage: node swap9.js (chrome on 9223, server on 8933).
   Results print to stdout and land in shots/swap9-results.json.
   The test wrestler's edits are RESET at the end (clean profile). */
"use strict";
const fs = require("fs");
const path = require("path");
const BASE = "http://127.0.0.1:8933/index.html";
const SHOTS = path.join(__dirname, "shots");
const CHROME = "http://127.0.0.1:9223";
const W = "masahiro-chono";

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
const results = [];
function check(name, ok, detail) {
  results.push({ name, ok: !!ok, detail: detail || "" });
  console.log((ok ? "PASS" : "FAIL") + "  " + name + (detail ? " — " + detail : ""));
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
    try { if (await cdp.eval(expr)) { console.log("  ok:", label); return true; } } catch (e) {}
    await sleep(2000);
  }
  console.log("  TIMEOUT:", label);
  return false;
}

async function click(cdp, sel, waitMs) {
  const r = await cdp.eval(`(()=>{var el=document.querySelector(${JSON.stringify(sel)}); if(!el) return 'MISSING'; el.click(); return 'OK';})()`);
  await sleep(waitMs || 2000);
  return r;
}

(async () => {
  const t = await newTarget();
  const cdp = new CDP(t.webSocketDebuggerUrl);
  await cdp.connect();
  await cdp.send("Emulation.setDeviceMetricsOverride", { width: 390, height: 844, deviceScaleFactor: 1, mobile: true });
  await cdp.send("Page.enable");
  await cdp.send("Network.enable");
  await cdp.send("Network.setCacheDisabled", { cacheDisabled: true });
  await cdp.send("Page.navigate", { url: BASE + "#w=" + W + "&v=slots&cat=ground" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "page load");
  await waitFor(cdp, "window.LIB_READY && !!window.WRESTLERS && !!window.WRESTLERS['" + W + "']", 60000, "library + wrestler");
  await waitFor(cdp, "document.querySelectorAll('.slot-card').length > 0", 30000, "slot cards");
  await sleep(2000);

  /* Baseline: first two filled ground slots + an unslotted move. */
  const base = await cdp.eval(`(() => {
    const w = getWrestler('${W}');
    const gs = Object.keys(w.slots).map(Number).filter(s => SLOT_TO_CAT[s] === 'ground').sort((a,b)=>a-b);
    const filled = gs.filter(s => !!w.slots[String(s)]);
    return { s1: filled[0], m1: w.slots[String(filled[0])],
             s2: filled[1], m2: w.slots[String(filled[1])],
             unslotted: (w.unslotted || []).slice(0, 5) };
  })()`);
  console.log("baseline:", JSON.stringify(base));
  if (!base || base.s1 === undefined || base.s2 === undefined) {
    check("baseline (two filled ground slots)", false, JSON.stringify(base));
    throw new Error("no baseline");
  }

  /* TEST 1 — browser end-to-end: tap slot S1, pick another move, CONFIRM. */
  let openR = await click(cdp, '.slot-card[data-action="slot"][data-slot="' + base.s1 + '"]', 2000);
  if (!(await cdp.eval("!!browser"))) {
    /* Select-then-act: the first tap may only have highlighted the card. */
    openR = await click(cdp, '.slot-card[data-action="slot"][data-slot="' + base.s1 + '"]', 2000);
  }
  check("T1 browser opens for slot tap", openR === "OK" &&
    (await cdp.eval("!!browser && browser.kind === 'slot' && browser.slot === " + base.s1)), "open=" + openR);
  const rows = await cdp.eval(`(() => Array.from(document.querySelectorAll('.br-row')).slice(0, 12).map(el => el.dataset.id))()`);
  const pick = (rows || []).find(id => id && id !== base.m1);
  check("T1 browser lists other moves", !!pick, "rows=" + (rows || []).length + " pick=" + pick);
  if (pick) {
    await click(cdp, '.br-row[data-id="' + pick + '"]', 1500);
    const selOk = await cdp.eval("browser && browser.sel === " + JSON.stringify(pick));
    check("T1 row tap selects the move", !!selOk, "sel=" + pick);
    await click(cdp, "#br-confirm", 2500);
    const after = await cdp.eval(`(() => { const w = getWrestler('${W}');
      return { slot: w.slots['${base.s1}'], oldInUnslotted: (w.unslotted||[]).indexOf('${base.m1}') >= 0 }; })()`);
    check("T1 CONFIRM assigns the picked move", after && after.slot === pick, JSON.stringify(after));
    check("T1 old move went to unslotted", after && after.oldInUnslotted === true, JSON.stringify(after));
  }

  /* TEST 2 — swap-elsewhere: assign S2's move into S1, S2 gets S1's move. */
  const pre2 = await cdp.eval(`(() => { const w = getWrestler('${W}');
    return { m1: w.slots['${base.s1}'], m2: w.slots['${base.s2}'] }; })()`);
  await cdp.eval(`assignSlot(${base.s1}, '${pre2.m2}'); render();`);
  await sleep(1500);
  const post2 = await cdp.eval(`(() => { const w = getWrestler('${W}');
    return { s1: w.slots['${base.s1}'], s2: w.slots['${base.s2}'] }; })()`);
  check("T2 swap-elsewhere (S1 gets M2, S2 gets M1)",
    post2 && post2.s1 === pre2.m2 && post2.s2 === pre2.m1, JSON.stringify({ pre: pre2, post: post2 }));

  /* TEST 3 — clear: clear S1, move returns to unslotted. */
  const pre3 = await cdp.eval(`(() => getWrestler('${W}').slots['${base.s1}'])()`);
  await cdp.eval(`clearSlot(${base.s1}); render();`);
  await sleep(1500);
  const post3 = await cdp.eval(`(() => { const w = getWrestler('${W}');
    return { slot: w.slots['${base.s1}'] || null, inUnslotted: (w.unslotted||[]).indexOf('${pre3}') >= 0 }; })()`);
  check("T3 clear empties the slot + move to unslotted",
    post3 && post3.slot === null && post3.inUnslotted === true, JSON.stringify(post3));

  /* TEST 4 — persistence: localStorage holds the edits; reload keeps them. */
  const ls = await cdp.eval(`(() => { try { const e = JSON.parse(localStorage.getItem('bannon-moveset-v1') || '{}');
    return { hasW: !!e['${W}'], s1: e['${W}'] ? (e['${W}'].slots['${base.s1}'] || null) : null }; } catch (err) { return { err: String(err) }; } })()`);
  check("T4 edits saved to localStorage", ls && ls.hasW === true && ls.s1 === null, JSON.stringify(ls));
  await cdp.send("Page.navigate", { url: BASE + "#w=" + W + "&v=slots&cat=ground" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "reload");
  await waitFor(cdp, "window.LIB_READY && !!window.WRESTLERS['" + W + "']", 60000, "reload data");
  await sleep(2000);
  const reloaded = await cdp.eval(`(() => { const w = getWrestler('${W}');
    return { s1: w.slots['${base.s1}'] || null, s2: w.slots['${base.s2}'] }; })()`);
  check("T4 reload keeps the cleared slot + swapped S2",
    reloaded && reloaded.s1 === null && reloaded.s2 === pre2.m1, JSON.stringify(reloaded));

  /* TEST 5 — AI save: open the AI panel from a chip, cycle Priority, SAVE. */
  const aiSlot = base.s2; // filled (holds pre2.m1 after the swap)
  const aiOpen = await click(cdp, '.sc-ai[data-slot="' + aiSlot + '"]', 2500);
  const aiView = await cdp.eval("state.view === 'ai' && state.aiSlot === " + aiSlot);
  check("T5 AI chip opens the AI panel", aiOpen === "OK" && !!aiView, "open=" + aiOpen);
  await click(cdp, '[data-action="ai-next"][data-row="0"]', 1200);
  const draft = await cdp.eval("aiDraft && aiDraft.priority");
  /* ▶ moves to the NEXT item in AI_PRIORITY [Favorite, Preferred, Normal,
     Low, Very Low] — one ▶ from the Normal default lands on Low. (2K's own
     cycle order is undocumented; the app cycles the list in order.) */
  check("T5 cycling Priority changes the draft", draft === "Low", "draft.priority=" + draft);
  await click(cdp, '[data-action="ai-save"]', 2500);
  const aiSaved = await cdp.eval(`(() => { const e = JSON.parse(localStorage.getItem('bannon-moveset-v1') || '{}');
    const ai = e['${W}'] && e['${W}'].ai && e['${W}'].ai['${aiSlot}'];
    return ai ? ai.priority : null; })()`);
  check("T5 SAVE persists the AI priority", aiSaved === "Low", "saved=" + aiSaved);
  const aiSumShown = await cdp.eval("!!document.querySelector('.sc-ai-sum')");
  check("T5 slot card shows the AI summary line", !!aiSumShown);

  /* TEST 6 — copy-from-superstar: clone another wrestler's moveset. */
  await cdp.send("Page.navigate", { url: BASE + "#w=" + W + "&v=moves" });
  await waitFor(cdp, "document.readyState === 'complete'", 90000, "moves load");
  await waitFor(cdp, "window.LIB_READY", 60000, "moves data");
  await sleep(2000);
  const copyOpen = await click(cdp, '[data-action="copyfrom"]', 2500);
  const copyView = await cdp.eval("state.view === 'copyfrom'");
  check("T6 COPY row opens the copy view", copyOpen === "OK" && !!copyView, "open=" + copyOpen);
  const src = await cdp.eval(`(() => { const rows = Array.from(document.querySelectorAll('[data-action="copy-pick"]'));
    return rows.length ? rows[0].dataset.id : null; })()`);
  check("T6 copy picker lists other wrestlers", !!src && src !== W, "src=" + src);
  if (src) {
    await click(cdp, '[data-action="copy-pick"][data-id="' + src + '"]', 1500);
    const before = await cdp.eval(`getWrestler('${W}').slots['${base.s2}']`);
    await click(cdp, '[data-action="copy-confirm"]', 6000);
    const afterCopy = await cdp.eval(`(() => { const w = getWrestler('${W}');
      const s = getWrestler('${src}');
      return { view: state.view, s2: w.slots['${base.s2}'], srcS2: s ? s.slots['${base.s2}'] : null }; })()`);
    check("T6 confirm clones the source moveset + returns to MOVES",
      afterCopy && afterCopy.view === "moves" && afterCopy.s2 === afterCopy.srcS2,
      JSON.stringify({ before, after: afterCopy }));
  }

  /* RESET: wipe the test wrestler's edits, verify the base is back. */
  await cdp.eval(`delete edits['${W}']; saveEdits(); render();`);
  await sleep(1500);
  const reset = await cdp.eval(`(() => { const w = getWrestler('${W}');
    const e = JSON.parse(localStorage.getItem('bannon-moveset-v1') || '{}');
    return { hasEdits: !!e['${W}'], s1: w.slots['${base.s1}'], m1: '${base.m1}' }; })()`);
  check("RESET edits wiped, base moveset back",
    reset && !reset.hasEdits && reset.s1 === reset.m1, JSON.stringify(reset));

  fs.writeFileSync(path.join(SHOTS, "swap9-results.json"), JSON.stringify(results, null, 2));
  const fails = results.filter(r => !r.ok).length;
  console.log(fails === 0 ? "ALL SWAP TESTS PASSED" : fails + " TEST(S) FAILED");
  cdp.close();
  await closeTarget(t.id);
  process.exit(fails === 0 ? 0 : 1);
})().catch((e) => { console.error(e); process.exit(1); });
