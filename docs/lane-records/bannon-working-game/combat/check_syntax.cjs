const fs = require('fs'), vm = require('vm');
for (const f of process.argv.slice(2)) {
  const s = fs.readFileSync(f, 'utf8');
  const blocks = [...s.matchAll(/<script(?![^>]*\bsrc=)([^>]*)>([\s\S]*?)<\/script>/g)];
  let errs = 0, mod = 0;
  for (const [, attrs, code] of blocks) {
    if (/type=["']module["']/.test(attrs)) { mod++; continue; }
    try { new vm.Script(code, { filename: f }); } catch (e) { errs++; console.log(f, 'ERR', e.message.slice(0, 120)); }
  }
  console.log(f, 'blocks=' + blocks.length, 'module-skipped=' + mod, 'errors=' + errs);
}
