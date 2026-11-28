// Verify a completed batch extraction against its manifest (ground truth = files on disk).
// usage: node cak-verify.js <reqDir>
const fs = require("fs");
const path = require("path");
const dir = process.argv[2];
const m = JSON.parse(fs.readFileSync(path.join(dir, "manifest.json"), "utf8"));
let ok = 0, missing = 0, wrongSize = 0, helperFail = 0;
const problems = [];
for (const b of m.batches) {
  const log = path.join(dir, b.req.replace(".json", ".log"));
  if (fs.existsSync(log)) {
    const txt = fs.readFileSync(log, "utf8");
    const line = txt.split(/\r?\n/).find((l) => l.startsWith("{\"results\""));
    if (line) { try { const r = JSON.parse(line); for (const item of r.results) if (!item.Ok) { helperFail++; problems.push("HELPER-FAIL id=" + item.Id + " " + item.Error); } } catch (e) { problems.push("UNPARSEABLE log " + b.req); } }
    else problems.push("NO-JSON in log " + b.req + " :: " + txt.slice(0, 200).replace(/\n/g, " "));
  } else { problems.push("NO LOG " + b.req); }
  for (const e of b.entries) {
    const full = path.join(m.outLinux, ...e.relativePath.split("/"));
    if (!fs.existsSync(full)) { missing++; if (problems.length < 15) problems.push("MISSING " + e.relativePath); continue; }
    const sz = fs.statSync(full).size;
    if (sz !== e.expandedSize) { wrongSize++; if (problems.length < 15) problems.push("SIZE " + e.relativePath + " got " + sz + " want " + e.expandedSize); continue; }
    ok++;
  }
}
console.log("VERIFY", m.cak, "->", m.outLinux);
console.log("ok:", ok, "| missing:", missing, "| wrong-size:", wrongSize, "| helper-reported-fail:", helperFail, "| expected:", m.totalFiles);
for (const p of problems.slice(0, 15)) console.log("  ", p);
