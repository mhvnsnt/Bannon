// List RAR archive contents (headers only, no extraction).
// Usage: node rar_list.js <file.rar> [file2.rar ...]
const { createExtractorFromFile } = require("/home/hatch/workspace/bannon-gta-convert/node_modules/node-unrar-js");

(async () => {
  for (const f of process.argv.slice(2)) {
    try {
      const extractor = await createExtractorFromFile({ filepath: f });
      const list = extractor.getFileList();
      const names = [...list.fileHeaders].map((h) => h.name);
      console.log(`=== ${f}: ${names.length} entries ===`);
      for (const n of names) {
        if (/\.(mcd|pac|mdl|yobj|dds|png|jmtl|mtls|ycl|txt)$/i.test(n)) console.log("  " + n);
      }
      const models = names.filter((n) => /\.(mcd|pac|mdl|yobj)$/i.test(n));
      console.log(`  MODELS: ${models.length > 0 ? models.join(", ") : "NONE"}`);
    } catch (e) {
      console.log(`=== ${f}: FAILED ${e.message} ===`);
    }
  }
})();
