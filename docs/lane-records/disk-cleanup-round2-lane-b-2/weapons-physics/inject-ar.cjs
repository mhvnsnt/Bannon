// inject-ar.cjs — inject BANNON_MOVEMENT v1.0.9 + BANNON_ACTIVERAGDOLL v1.0.0
// into the physics lane's test overlay (test-root/). Strips any existing
// MOVEMENT brick (v1.0.8) and any existing ACTIVERAGDOLL brick first, then
// inserts both fresh bricks before the final </html> in both HTML files.
// OVERLAY ONLY: the repo placement is src/modules/ via build_web.cjs; the
// <script> wrappers here are added at inject time for the append pattern.
// Usage: node inject-ar.cjs [dir]   (default: ./test-root)
const fs = require('fs');
const path = require('path');
const dir = process.argv[2] || path.join(__dirname, 'test-root');
const mv = fs.readFileSync(path.join(__dirname, 'payload/src/modules/BANNON_MOVEMENT.js'), 'utf8').trimEnd();
const ar = fs.readFileSync(path.join(__dirname, 'payload/src/modules/BANNON_ACTIVERAGDOLL.js'), 'utf8').trimEnd();
if (!mv.startsWith('// === BANNON_MOVEMENT — BEGIN ===')) { console.error('FATAL: movement brick missing BEGIN marker'); process.exit(2); }
if (!mv.endsWith('// === BANNON_MOVEMENT — END ===')) { console.error('FATAL: movement brick missing END marker'); process.exit(2); }
const mvWrapped = '<script>\n' + mv + '\n</script>';
const arWrapped = '<script>\n// === BANNON_ACTIVERAGDOLL — BEGIN ===\n' + ar + '\n// === BANNON_ACTIVERAGDOLL — END ===\n</script>';
const stripMV = /<script>\n\/\/ === BANNON_MOVEMENT — BEGIN ===[\s\S]*?\/\/ === BANNON_MOVEMENT — END ===\n<\/script>\n?/g;
const stripAR = /<script>\n\/\/ === BANNON_ACTIVERAGDOLL — BEGIN ===[\s\S]*?\/\/ === BANNON_ACTIVERAGDOLL — END ===\n<\/script>\n?/g;
const files = ['BANNON_v150.html', 'BANNON_v150.src.html'];
for (const f of files) {
  const p = path.join(dir, f);
  let html = fs.readFileSync(p, 'utf8');
  const beforeMV = (html.match(stripMV) || []).length;
  const beforeAR = (html.match(stripAR) || []).length;
  html = html.replace(stripMV, '').replace(stripAR, '');
  const idx = html.lastIndexOf('</html>');
  if (idx < 0) { console.error('FATAL: no </html> in ' + f); process.exit(2); }
  html = html.slice(0, idx) + mvWrapped + '\n' + arWrapped + '\n' + html.slice(idx);
  fs.writeFileSync(p, html);
  const afterMV = (html.match(stripMV) || []).length;
  const afterAR = (html.match(stripAR) || []).length;
  console.log(f + ': stripped MV ' + beforeMV + ' / AR ' + beforeAR + ', now MV ' + afterMV + ' / AR ' + afterAR + ', ' + html.length + ' chars, endsWith </html>: ' + html.trimEnd().endsWith('</html>'));
  if (afterMV !== 1 || afterAR !== 1) { console.error('FATAL: brick count wrong in ' + f); process.exit(2); }
}
console.log('OK: both bricks injected exactly once in both files.');
