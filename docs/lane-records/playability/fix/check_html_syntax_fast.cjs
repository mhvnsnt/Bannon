// check_html_syntax_fast.cjs — syntax-check every inline <script> block in a Bannon
// HTML file IN ONE node process (vm.Script / vm.SourceTextModule), instead of one
// `node --check` process per block (that took >400s and got SIGTERM'd).
// Usage: node --experimental-vm-modules check_html_syntax_fast.cjs <file.html> [...]
const fs = require('fs');
const vm = require('vm');

let totalFail = 0;
for (const file of process.argv.slice(2)) {
  const html = fs.readFileSync(file, 'utf8');
  const re = /<script([^>]*)>([\s\S]*?)<\/script>/g;
  let m, checked = 0, skipped = 0, fails = 0;
  while ((m = re.exec(html)) !== null) {
    const attrs = m[1], body = m[2];
    if (/src\s*=/.test(attrs)) { skipped++; continue; }
    const tm = /type\s*=\s*["']([^"']+)["']/.exec(attrs);
    const type = tm ? tm[1] : 'text/javascript';
    if (type !== 'text/javascript' && type !== 'module' && type !== 'text/module' && type !== '') { skipped++; continue; }
    if (!body.trim()) { skipped++; continue; }
    checked++;
    try {
      if (type === 'module' || type === 'text/module') {
        new vm.SourceTextModule(body, { identifier: file + '#block' + checked });
      } else {
        new vm.Script(body, { filename: file + '#block' + checked });
      }
    } catch (e) {
      fails++;
      const lineNo = html.slice(0, m.index).split('\n').length;
      console.log(`FAIL ${file} block ${checked} (near line ${lineNo}): ${String(e.message).slice(0, 300)}`);
    }
  }
  console.log(`${file}: ${checked} blocks checked, ${skipped} skipped, ${fails} failures`);
  totalFail += fails;
}
console.log(totalFail === 0 ? 'OK — all script blocks pass' : `${totalFail} FAILURES`);
process.exit(totalFail ? 1 : 0);
