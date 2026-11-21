#!/usr/bin/env node
// probe_spawn_cycle.cjs — redeploy lane diagnostic v3 (VM-local scratch).
// Boots the DEPLOYED game once, then cycles 4 different fighters vs BANNON
// (like the playtest spawn checks) with in-page stack capture, to test the
// hypothesis that the Rapier aliasing errors fire on spawn/bind bursts.
const fs = require("fs");
const path = require("path");
const { selectAndFight, sleep } = require("./harness_lib.cjs");
const DEPLOY_URL = process.env.BANNON_DEPLOY_URL || "http://132.145.194.139/bannon/BANNON_v150.html";
const OUT = "/home/ubuntu/bannon-playtest/probe-spawn-cycle.json";
const T0 = Date.now();
const t = () => +((Date.now() - T0) / 1000).toFixed(1);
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
  await page.addInitScript(() => {
    window.PROC_CEILING_MS = 300000; window.PROC_STALL_MS = 30000;
    window.__ERRSTACKS = []; window.__ERRCOUNT = 0;
    const cap = (src, err) => { window.__ERRCOUNT++;
      if (window.__ERRSTACKS.length < 8) window.__ERRSTACKS.push({ src, t: Math.round(performance.now()),
        msg: String((err && err.message) || err).slice(0, 200),
        stack: String((err && err.stack) || "").slice(0, 3000) }); };
    window.addEventListener("error", (e) => cap("error", e.error || e.message));
    window.addEventListener("unhandledrejection", (e) => cap("rejection", e.reason));
  });
  let pwErrors = 0;
  page.on("pageerror", () => { pwErrors++; });
  const safeEval = async (fn, fallback) => {
    try { return await Promise.race([page.evaluate(fn), new Promise((_, rej) => setTimeout(() => rej(new Error("eval timeout")), 20000))]); }
    catch (e) { return fallback; } };
  const readErrs = async (phase) => {
    const s = await safeEval(() => ({ count: window.__ERRCOUNT || 0, stacks: window.__ERRSTACKS || [] }), null);
    console.log(`[${t()}s] ${phase}: in-page=${s ? s.count : "?"} playwright=${pwErrors}`);
    return s; };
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
  await readErrs("AFTER-BOOT");
  const g = { page, log: (m) => console.log("  [" + t() + "s] " + m), waitFor: async (pred, ms) => {
    const e = Date.now() + ms; while (Date.now() < e) { if (await pred()) return true; await sleep(500); } return false; } };
  const cycle = [];
  for (const key of ["WILDEBEEST", "PERK_SPANGLED", "STONE_CORE", "THEORY"]) {
    console.log(`[${t()}s] spawn cycle: ${key} vs BANNON`);
    try { await Promise.race([selectAndFight(g, key, "BANNON"), sleep(180000).then(() => null)]); }
    catch (e) { console.log("selectAndFight threw: " + String(e.message).slice(0, 200)); }
    await sleep(15000);
    const s = await readErrs("AFTER-" + key);
    cycle.push({ key, count: s ? s.count : null });
  }
  const final = await safeEval(() => ({ count: window.__ERRCOUNT || 0, stacks: window.__ERRSTACKS || [] }), null);
  fs.writeFileSync(OUT, JSON.stringify({ url: DEPLOY_URL, playwrightErrors: pwErrors, cycle, final }, null, 1));
  console.log("TOTAL in-page=" + (final ? final.count : "?") + " playwright=" + pwErrors + " report: " + OUT);
  await browser.close();
})().catch((e) => { console.error("PROBE FATAL: " + (e && e.stack || e)); process.exit(2); });
