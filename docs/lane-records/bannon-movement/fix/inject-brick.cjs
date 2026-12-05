// inject-brick.cjs — (re)inject BANNON_MOVEMENT.js into the two HTML files of
// a directory (test-root overlay or the landing worktree). Strips any existing
// MOVEMENT brick first (by its BEGIN/END markers), then inserts the fresh
// brick before the final </html>. Verifies: brick present exactly once in
// each file, byte-identical between the two, file still ends with </html>.
// Usage: node inject-brick.cjs <dir>   (default: test-root)
const fs = require('fs');
const path = require('path');
const dir = process.argv[2] || '/home/hatch/workspace/bannon-movement/fix/test-root';
const brick = fs.readFileSync('/home/hatch/workspace/bannon-movement/fix/BANNON_MOVEMENT.js', 'utf8');
const BEGIN = '<script>\n// === BANNON_MOVEMENT — BEGIN ===';
const END = '// === BANNON_MOVEMENT — END ===\n</script>';
if (!brick.startsWith(BEGIN) || !brick.trimEnd().endsWith(END)) {
  console.error('FATAL: brick file does not start/end with the expected markers');
  process.exit(2);
}
const stripRe = /<script>\n\/\/ === BANNON_MOVEMENT — BEGIN ===[\s\S]*?\/\/ === BANNON_MOVEMENT — END ===\n<\/script>\n?/g;
const files = ['BANNON_v150.html', 'BANNON_v150.src.html'];
const injected = [];
for (const f of files) {
  const p = path.join(dir, f);
  let html = fs.readFileSync(p, 'utf8');
  const before = (html.match(stripRe) || []).length;
  html = html.replace(stripRe, '');
  const idx = html.lastIndexOf('</html>');
  if (idx < 0) { console.error('FATAL: no </html> in ' + f); process.exit(2); }
  html = html.slice(0, idx) + brick + '\n' + html.slice(idx);
  fs.writeFileSync(p, html);
  const after = (html.match(stripRe) || []).length;
  console.log(f + ': stripped ' + before + ' old brick(s), now ' + after + ' brick(s), ' + html.length + ' chars, endsWith </html>: ' + html.trimEnd().endsWith('</html>'));
  injected.push(html.slice(html.indexOf(BEGIN), html.indexOf(END) + END.length));
}
if (injected[0] !== injected[1]) { console.error('FATAL: brick bytes differ between the two files'); process.exit(2); }
if (injected[0] !== brick.trimEnd()) { console.error('FATAL: injected brick differs from canonical file'); process.exit(2); }
console.log('OK: brick byte-identical in both files, exactly once each.');
