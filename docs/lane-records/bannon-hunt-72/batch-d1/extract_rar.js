// Extract RAR archive (v4/v5) via node-unrar-js, targetPath mode (proven batch-c pattern).
// Usage: node extract_rar.js <archive> <destdir>
const { createExtractorFromFile } = require("/home/hatch/workspace/bannon-gta-convert/node_modules/node-unrar-js");
const fs = require("fs");

(async () => {
  const [archive, dest] = process.argv.slice(2);
  fs.mkdirSync(dest, { recursive: true });
  const extractor = await createExtractorFromFile({ filepath: archive, targetPath: dest });
  const list = extractor.getFileList();
  const names = [...list.fileHeaders].map((h) => h.name);
  console.log(`${archive}: ${names.length} entries`);
  const res = extractor.extract();
  const files = [...res.files];
  console.log(`extracted ${files.length} files -> ${dest}`);
})().catch((e) => { console.error("EXTRACT FAILED:", e.message); process.exit(1); });
