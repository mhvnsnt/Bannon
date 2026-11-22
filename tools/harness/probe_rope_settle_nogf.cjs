#!/usr/bin/env node
// probe_rope_settle.cjs — redeploy lane diagnostic v4 (VM-local scratch).
// Samples the playtest rope metric every 10 s across a 150 s fight to tell
// a TRANSIENT tangle (spike + recover) from SYSTEMATICALLY broken ropes.
const fs = require("fs");
const path = require("path");
const { selectAndFight, sleep } = require("./harness_lib.cjs");
const DEPLOY_URL = process.env.BANNON_DEPLOY_URL || "http://132.145.194.139/bannon/BANNON_v150.html";
const OUT = "/home/ubuntu/bannon-playtest/probe-rope-settle-nogf.json";
const T0 = Date.now();
const t = () => +((Date.now() - T0) / 1000).toFixed(1);
const ROPE_METRICS_FN = () => {
  const RP = window.BANNON_ROPES_RAPIER;
  if (!RP || !RP.built) return { built: false };
  let worst = null;
  for (let i = 0; i < RP.ropes.length; i++) {
    const r = RP.ropes[i];
    let maxAdjY = 0, maxDisp = 0;
    for (let j = 0; j < r.chain.nodes.length; j++) {
      const tb = r.bodies[j].translation();
      const rest = r.chain.nodes[j];
      maxDisp = Math.max(maxDisp, Math.hypot(tb.x - rest.bx, tb.y - rest.by, tb.z - rest.bz));
      if (j > 0) { const p = r.bodies[j - 1].translation(); maxAdjY = Math.max(maxAdjY, Math.abs(tb.y - p.y)); }
    }
    if (!worst || maxAdjY > worst.maxAdjY) worst = { rope: i, maxAdjY: +maxAdjY.toFixed(3), maxDisp: +maxDisp.toFixed(3) };
  }
  return { built: true, worst };
};
(async () => {
  const { chromium } = require("playwright");
  const chromiumPath = process.env.BANNON_CHROMIUM ||
    path.join(process.env.HOME, ".cache/ms-playwright/chromium-1255/chrome-linux64/chrome");
  const browser = await chromium.launch({ executablePath: fs.existsSync(chromiumPath) ? chromiumPath : undefined,
    args: ["--use-gl=angle", "--use-angle=swiftshader", "--no-sandbox",
      "--autoplay-policy=no-user-gesture-required", "--disable-dev-shm-usage",
      "--js-flags=--max-old-space-size=2048",
      "--disable-features=HttpsFirstMode,HttpsFirstBalancedMode,HttpsUpgrades",
      "--ignore-certificate-errors"] });
  const ctx = await browser.newContext({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 1, hasTouch: true, isMobile: true });
  const page = await ctx.newPage();
  await page.addInitScript(() => { window.PROC_CEILING_MS = 300000; window.PROC_STALL_MS = 30000; window.GAMEFEEL_DI06 = false; });
  let pwErrors = 0;
  page.on("pageerror", () => { pwErrors++; });
  const safeEval = async (fn, fallback) => {
    try { return await Promise.race([page.evaluate(fn), new Promise((_, rej) => setTimeout(() => rej(new Error("eval timeout")), 20000))]); }
    catch (e) { return fallback; } };
  console.log("booting " + DEPLOY_URL);
  await page.goto(DEPLOY_URL, { waitUntil: "commit", timeout: 90000 });
  await sleep(5000);
  const end = Date.now() + 300000;
  while (Date.now() < end) {
    const done = await safeEval(() => {
      const el = document.getElementById("bootScreen") || document.getElementById("loadScreen") ||
        document.querySelector(".boot, #boot, #splash");
      const vis = el && el.offsetParent !== null;
      const txt = document.body ? document.body.innerText : "";
      return !vis && !/loading move clips|loading\s+\d+%/i.test(txt);
    }, false);
    if (done) break;
    await sleep(1000);
  }
  const g = { page, log: (m) => console.log("  [" + t() + "s] " + m), waitFor: async (pred, ms) => {
    const e = Date.now() + ms; while (Date.now() < e) { if (await pred()) return true; await sleep(500); } return false; } };
  console.log(`[${t()}s] starting fight PANTERA vs BANNON`);
  try { await Promise.race([selectAndFight(g, "PANTERA", "BANNON"), sleep(180000).then(() => null)]); }
  catch (e) { console.log("selectAndFight threw: " + String(e.message).slice(0, 200)); }
  const samples = [];
  for (let i = 0; i < 15; i++) {
    const m = await safeEval(ROPE_METRICS_FN, { built: false });
    const st = await safeEval(() => { try {
      const F = new Function("return (typeof fighters!==\"undefined\")?fighters:[]")();
      return (F || []).slice(0, 2).map((x) => x ? x.state + "@" + (x.pos ? x.pos.x.toFixed(1) + "," + x.pos.z.toFixed(1) : "?") : null);
    } catch (e) { return null; } }, null);
    samples.push({ t: t(), rope: m, fighters: st, pageErrors: pwErrors });
    console.log(`[${t()}s] rope=${JSON.stringify(m.worst || m)} fighters=${JSON.stringify(st)} pageErrors=${pwErrors}`);
    await sleep(10000);
  }
  fs.writeFileSync(OUT, JSON.stringify({ url: DEPLOY_URL, samples }, null, 1));
  console.log("report: " + OUT);
  await browser.close();
})().catch((e) => { console.error("PROBE FATAL: " + (e && e.stack || e)); process.exit(2); });
