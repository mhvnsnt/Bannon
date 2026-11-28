// Build batched AuroraCakHelper extraction requests from a CAK catalog (headless).
// usage: node cak-extract-plan.js <cakLinux> <outLinux> <selectionJson> <reqDirLinux> <budgetBytes> [oodleLinux]
const mod = require("/data/2k/tools/cak-src/cak-foundry/cak-foundry/electron/cak-reader.js");
const fs = require("fs");
const path = require("path");
const toWin = (p) => "Z:" + p.replace(/\//g, "\\");
async function main() {
  const [cak, outLinux, selPath, reqDir, budgetStr, oodleLinux] = process.argv.slice(2);
  const budget = Number(budgetStr || 0);
  const oodle = oodleLinux || "/data/2k/tools/wine-tools/oo2core_9_win64.dll";
  const sel = JSON.parse(fs.readFileSync(selPath, "utf8"));
  const arc = await mod.openArchive(cak);
  console.log("archive:", arc.archiveName, "| key:", arc.key, typeof arc.key, "| keyRecovered:", arc.keyRecovered, "| files:", arc.files.length);
  const files = arc.files;
  const picked = new Map();
  const byPrefix = (p) => files.filter((f) => f.name.startsWith(p));
  for (const p of sel.prefixes || []) { const m = byPrefix(p); console.log("prefix " + p + ": " + m.length + " files"); for (const f of m) picked.set(f.id, f); }
  for (const name of sel.files || []) { const f = files.find((x) => x.name === name); if (f) picked.set(f.id, f); else console.log("MISSING exact file:", name); }
  for (const s of sel.samples || []) { const c = byPrefix(s.prefix).sort((a, b) => a.name.localeCompare(b.name)).slice(0, s.count); console.log("sample " + s.prefix + " x" + s.count + ": " + c.length + " files"); for (const f of c) picked.set(f.id, f); }
  const allPicked = [...picked.values()].sort((a, b) => a.id - b.id);
  const skipped = allPicked.filter((f) => f.extractable === false);
  if (skipped.length) console.log("SKIPPED non-extractable:", skipped.length, "files (external references)");
  const list = allPicked.filter((f) => f.extractable !== false);
  const total = list.reduce((s, f) => s + f.expandedSize, 0);
  console.log("PICKED:", list.length, "files, total expanded:", total, "bytes =", (total / 1e6).toFixed(1), "MB");
  if (budget && total > budget) { console.error("OVER BUDGET:", total, ">", budget); process.exit(2); }
  fs.mkdirSync(reqDir, { recursive: true });
  fs.mkdirSync(outLinux, { recursive: true });
  const BATCH = 500;
  const batches = [];
  for (let i = 0; i < list.length; i += BATCH) {
    const batch = list.slice(i, i + BATCH);
    const req = {
      archivePath: toWin(cak),
      oodlePath: toWin(oodle),
      outputRoot: toWin(outLinux),
      archiveKey: arc.key,
      overwrite: true,
      entries: batch.map((f) => ({ id: f.id, offset: Number(f.offset), storedSize: f.storedSize, expandedSize: f.expandedSize, compressed: f.compressed, protected: f.protected, relativePath: f.name, chunks: f.chunks })),
    };
    const name = "req-" + String(batches.length).padStart(3, "0") + ".json";
    fs.writeFileSync(path.join(reqDir, name), JSON.stringify(req));
    batches.push({ req: name, count: batch.length, bytes: batch.reduce((s, f) => s + f.expandedSize, 0), entries: batch.map((f) => ({ id: f.id, relativePath: f.name, expandedSize: f.expandedSize })) });
  }
  fs.writeFileSync(path.join(reqDir, "manifest.json"), JSON.stringify({ cak, archiveKey: arc.key, outLinux, totalFiles: list.length, totalBytes: total, batches }, null, 1));
  const helperWin = "Z:\\data\\2k\\tools\\cak-helper-bin\\AuroraCakHelper.exe";
  const lines = ["#!/bin/bash", "export WINEDEBUG=-all", "export WINEPREFIX=/home/ubuntu/.wine"];
  for (const b of batches) {
    const reqWin = toWin(path.join(reqDir, b.req));
    const log = path.join(reqDir, b.req.replace(".json", ".log"));
    lines.push("timeout -k 10 1500 wine \"" + helperWin + "\" \"" + reqWin + "\" > \"" + log + "\" 2>&1");
    lines.push("echo \"batch " + b.req + " exit: $?\" >> \"" + log + "\"");
  }
  lines.push("echo DONE > \"" + path.join(reqDir, "DONE") + "\"");
  fs.writeFileSync(path.join(reqDir, "run-batches.sh"), lines.join("\n") + "\n");
  fs.chmodSync(path.join(reqDir, "run-batches.sh"), 0o755);
  console.log("batches:", batches.length, "| reqDir:", reqDir);
  for (const b of batches) console.log("  " + b.req, b.count, "files,", (b.bytes / 1e6).toFixed(1), "MB");
}
main().catch((e) => { console.error("ERROR:", (e && e.stack) || e); process.exit(1); });
