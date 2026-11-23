#!/bin/bash
# READ-ONLY probe 2: try to LIST the GameDrive partial bakedfile90.cak.
# No writes to disk (node reads from stdin; output goes to stdout only).
BF90="/data/2k/downloads/2k26/WWE 2K26/bakedfile90.cak"
echo "===== A. cak-list.js on partial bf90 (reader=cak = cak-reader.js, the v9.9 path) ====="
timeout 180 node /data/2k/tools/cak-list.js "$BF90" cak 2>&1 | head -60
echo "exit=${PIPESTATUS[0]}"
echo
echo "===== B. Targeted search: Nakamura / 630 / .mcd / Characters folders in bf90 ====="
timeout 240 node <<'NODEEOF' 2>&1
const mod = require("/data/2k/tools/cak-src/cak-foundry/cak-foundry/electron/cak-reader.js");
const target = "/data/2k/downloads/2k26/WWE 2K26/bakedfile90.cak";
(async () => {
  const arc = await mod.openArchive(target);
  console.log("archive:", arc.archiveName, "| key:", arc.key, "| files:", arc.files.length);
  const files = arc.files;
  const mcd = files.filter(f => (f.name || "").endsWith(".mcd"));
  console.log(".mcd files:", mcd.length);
  const nak = files.filter(f => /630_|nakamura/i.test(f.name || ""));
  console.log("Nakamura/630 entries:", nak.length);
  for (const f of nak.slice(0, 40)) console.log("  NAK:", f.name, "| expanded:", f.expandedSize, "| extractable:", f.extractable);
  const chars = new Set();
  for (const f of files) { const n = f.name || ""; if (n.startsWith("Characters/")) chars.add(n.split("/")[1]); }
  const cl = [...chars].sort();
  console.log("Characters/ folders:", cl.length);
  console.log(cl.join(", "));
  const tops = {};
  for (const f of files) { const t = (f.name || "").split("/")[0]; tops[t] = (tops[t] || 0) + 1; }
  console.log("top-level dirs:", JSON.stringify(tops));
  const unresolved = files.filter(f => f.nameResolved === false).length;
  console.log("unresolved names:", unresolved);
  // Nakamura .mcd specifically
  const nakMcd = mcd.filter(f => /630_/i.test(f.name || ""));
  console.log("Nakamura .mcd files:", nakMcd.length);
  for (const f of nakMcd) console.log("  NAK-MCD:", f.name, "| id:", f.id, "| expanded:", f.expandedSize, "| offset:", f.offset, "| extractable:", f.extractable);
})().catch(e => { console.error("ERROR:", e && e.stack || e); process.exit(1); });
NODEEOF
echo "exit=$?"
echo
echo "===== C. How does cak-reader.js locate the file table? (trust check for partial file) ====="
grep -n -i "directory\|tableOffset\|stringTable\|header" /data/2k/tools/cak-src/cak-foundry/cak-foundry/electron/cak-reader.js | head -30
echo "===== DONE ====="
